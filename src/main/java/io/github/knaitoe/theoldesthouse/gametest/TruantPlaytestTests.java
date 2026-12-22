package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseExperience;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.800, the owner's playtest notes on Johnny Truant: he knows of the people in some places ("Truant should have special reactions to
 * key npcs -- the mother, holloway, etc"), and his place is never empty for a reader alone ("Seems to be a truant map, but truant isn't
 * present?"): a lost body is made again, and none of his places is dealt while he is with somebody else.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class TruantPlaytestTests {
    private TruantPlaytestTests(){}
    private static LiteraryTests.Fixture active;
    private static void done(){
        Talk.clearAll();
        if(active!=null){for(var place:TruantPlaces.PLACES)for(var a:active.in.getEntitiesOfClass(LiteraryActor.class,TruantTests.room(active.base(place),place)))a.discard();active.close();active=null;}
        Truant.fresh();Truant.apart();Truant.force(null);
    }
    @AfterBatch(batch="truant_lost_away") public static void doneAway(ServerLevel l){done();}
    @AfterBatch(batch="truant_lost_here") public static void doneHere(ServerLevel l){done();}
    @AfterBatch(batch="truant_elsewhere") public static void doneElsewhere(ServerLevel l){done();}
    private static void hold(LiteraryTests.Fixture f,LabyrinthPlace place){var slot=LabyrinthPlaces.slotBounds(f.origin,place);f.chunks.hold(f.in,new AABB(slot.minX(),slot.minY(),slot.minZ(),slot.maxX()+1,slot.maxY()+1,slot.maxZ()+1));}
    private static void deepest(LiteraryTests.Fixture f,ServerPlayer p,int depth){var d=f.data();var exp=HouseExperience.record(d,p.getUUID());exp.putInt("Deepest",depth);HouseExperience.save(d,p.getUUID(),exp);}
    private static void stand(ServerPlayer p,ServerLevel l,BlockPos b,double x,double z){p.teleportTo(l,b.getX()+x,b.getY(),b.getZ()+z,180,0);p.setNoGravity(true);p.setDeltaMovement(0,0,0);}
    private static int truants(ServerLevel l,BlockPos b,LabyrinthPlace place){return l.getEntitiesOfClass(LiteraryActor.class,TruantTests.room(b,place),a->a.isAlive()&&Truant.isTruant(a)).size();}

    // ------------------------------------------------------------------ the people he knows of
    /** Told of Holloway's camp, he asks after Holloway; of the Mother's den, after what she kept; of anywhere else, as before. */
    @GameTest(template="empty",batch="truant_people")
    public static void heAsksAfterThePeople(GameTestHelper h){
        var camp=TruantTexts.follow("holloway_camp");
        h.assertTrue(TruantTexts.heard("holloway_camp").contains("Holloway")&&camp.question().contains("fire")&&camp.answers()[2].equals("He's dead."),
            "Holloway's camp: he asks after Holloway's fire: "+TruantTexts.heard("holloway_camp")+" / "+camp.question());
        h.assertTrue(TruantTexts.follow("mother_of_strays").question().contains("keep"),"the Mother's den: what she kept");
        h.assertTrue(TruantTexts.follow("wheel").question().contains("mother"),"the wheel: the last room, her mother's");
        h.assertTrue(TruantTexts.follow("masque").question().contains("black room"),"the seven rooms: the black room");
        var plain=TruantTexts.follow("winter_lake");
        h.assertTrue(!plain.question().contains("fire")&&!TruantTexts.heard("winter_lake").contains("Holloway"),"anywhere else is asked about as it was");
        var own=new CompoundTag();var told=new ListTag();told.add(StringTag.valueOf("holloway_camp"));own.put("Told",told);var answers=new CompoundTag();answers.putInt("holloway_camp",2);own.put("Answers",answers);
        var page=TruantTexts.page(own);
        h.assertTrue(page!=null&&page.lines().get(0).contains("Holloway is dead"),"his papers keep what the reader said of Holloway: "+(page==null?null:page.lines()));
        h.succeed();
    }
    /** The first time he talks with a reader who has been where one of them is, he says so: once each, one a talk, not the place they are about to tell. */
    @GameTest(template="empty",batch="truant_people")
    public static void heRemarksOnceEach(GameTestHelper h){
        var met=Set.of("holloway_camp","wheel");var own=new CompoundTag();
        var first=TruantTexts.remark(own,met,false,"");var second=TruantTexts.remark(own,met,false,"");
        h.assertTrue(first!=null&&first.contains("Holloway"),"Holloway first: "+first);
        h.assertTrue(second!=null&&second.contains("wheel"),"then the wheel: "+second);
        h.assertTrue(TruantTexts.remark(own,met,false,"")==null,"and nothing more");
        var other=new CompoundTag();
        var skip=TruantTexts.remark(other,met,true,"holloway_camp");
        h.assertTrue(skip!=null&&skip.contains("wheel"),"not the place they are about to tell: "+skip);
        var gone=TruantTexts.remark(other,met,true,"");
        h.assertTrue(gone!=null&&gone.contains("dead"),"Holloway dead, he says so: "+gone);
        h.assertTrue(TruantTexts.remark(new CompoundTag(),Set.of(),false,"")==null,"nothing to a reader who has met none of them");
        h.succeed();
    }

    // ------------------------------------------------------------------ never an empty place to a reader alone
    /** His body lost while he was at the door: a reader alone at his lamp still finds him there. */
    @GameTest(template="empty",batch="truant_lost_away",timeoutTicks=2400)
    public static void aLostBodyIsMadeAgain(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var l=f.in;var server=l.getServer();var lamp=f.base(TruantPlaces.LAMP);
        hold(f,TruantPlaces.LAMP);hold(f,TruantPlaces.DOOR);
        var a=NativeTestPlayers.survival(h,"lost_reader");f.players.add(a);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"his lamp and his door are resident"))
            .thenExecute(()->{
                Truant.fresh();Truant.apart();
                for(var place:java.util.List.of(TruantPlaces.LAMP,TruantPlaces.DOOR)){TruantPlaces.build(l,f.base(place),place);LabyrinthBuilder.registerDoors(f.data(),place,f.base(place));}
                deepest(f,a,25);Truant.lose(server,TruantPlaces.DOOR);
                stand(a,l,lamp,.5,-2.5);
            })
            .thenWaitUntil(()->h.assertTrue(Truant.at(server)==TruantPlaces.LAMP&&truants(l,lamp,TruantPlaces.LAMP)==1,"he is at the lamp: "+Truant.debug(server)))
            .thenSucceed();
    }
    /** His body lost in the very place a reader comes into: he is made there. */
    @GameTest(template="empty",batch="truant_lost_here",timeoutTicks=2400)
    public static void aBodyLostHereIsMadeAgain(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var l=f.in;var server=l.getServer();var lamp=f.base(TruantPlaces.LAMP);
        hold(f,TruantPlaces.LAMP);
        var a=NativeTestPlayers.survival(h,"lost_here_reader");f.players.add(a);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"his lamp is resident"))
            .thenExecute(()->{
                Truant.fresh();Truant.apart();
                TruantPlaces.build(l,lamp,TruantPlaces.LAMP);LabyrinthBuilder.registerDoors(f.data(),TruantPlaces.LAMP,lamp);
                deepest(f,a,25);Truant.lose(server,TruantPlaces.LAMP);
                stand(a,l,lamp,.5,-2.5);
            })
            .thenWaitUntil(()->h.assertTrue(truants(l,lamp,TruantPlaces.LAMP)==1,"he is at the lamp: "+Truant.debug(server)))
            .thenSucceed();
    }
    /** While he is with one reader, none of his places is dealt to another; the one with him is dealt them as before. */
    @GameTest(template="empty",batch="truant_elsewhere",timeoutTicks=2400)
    public static void noEmptyPlaceIsDealt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var l=f.in;var server=l.getServer();var lamp=f.base(TruantPlaces.LAMP);
        hold(f,TruantPlaces.LAMP);
        var a=NativeTestPlayers.survival(h,"with_him_reader");f.players.add(a);var other=UUID.randomUUID();
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"his lamp is resident"))
            .thenExecute(()->{
                Truant.fresh();Truant.apart();
                TruantPlaces.build(l,lamp,TruantPlaces.LAMP);LabyrinthBuilder.registerDoors(f.data(),TruantPlaces.LAMP,lamp);
                deepest(f,a,25);
                h.assertTrue(TruantPlaces.weight(f.data(),other,8)==TruantPlaces.WEIGHT,"with nobody, his places are dealt");
                stand(a,l,lamp,.5,-2.5);
            })
            .thenWaitUntil(()->h.assertTrue(Truant.withSomeone()&&Truant.at(server)==TruantPlaces.LAMP,"he is with the reader at the lamp"))
            .thenExecute(()->{
                h.assertTrue(TruantPlaces.weight(f.data(),other,8)==0,"not to anyone else while he is");
                h.assertTrue(TruantPlaces.weight(f.data(),a.getUUID(),8)==TruantPlaces.WEIGHT,"the reader with him is dealt them as before");
            })
            .thenSucceed();
    }
}
