package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.814, Off Season (docs/OFF_SEASON_0_4_814.md, from docs/design/specs/2026-12-12-off-season-design.md): the guesthouse built
 * whole, a room to each reader; someone else in the room all evening, always behind; the one night's order (called, gone, bare, the milk,
 * or it feeds); the view from above, five seconds and then out of the story; the whistle into the sea and the bill on the hall table; one
 * reader shaking the other awake.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration")
@PrefixGameTestTemplate(false)
public final class OffSeasonTests {
    private OffSeasonTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.OFF_SEASON;
    private static final int NIGHT=OffSeason.WAKE+20,VIEW=OffSeason.DECIDE+OffSeason.WATCH+OffSeason.FADE_OUT+30;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    private static AABB box(LiteraryTests.Fixture f){var b=f.base(P);return new AABB(b.getX()+GuestSite.WEST,b.getY()+GuestSite.BOTTOM,b.getZ()+GuestSite.NORTH,b.getX()+GuestSite.EAST+1,b.getY()+GuestSite.TOP+1,b.getZ()+GuestSite.SOUTH+1);}
    private static BlockState at(LiteraryTests.Fixture f,BlockPos rel){return f.level(P).getBlockState(f.base(P).offset(rel));}
    private static int stage(LiteraryTests.Fixture f,BlockPos rel){var s=at(f,rel);return OffSeasonBlock.is(s)?s.getValue(OffSeasonBlock.STAGE):-1;}
    private static GuestSite.Room room(LiteraryTests.Fixture f,ServerPlayer p){return OffSeason.room(f.own(p,P));}
    private static String text(ItemStack book){return String.join(" ",book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(pg->pg.raw().getString()).toList());}
    private static void built(GameTestHelper h,LiteraryTests.Fixture f,java.util.function.UnaryOperator<GameTestSequence> then){
        var l=f.level(P);
        then.apply(h.startSequence().thenExecute(()->f.chunks.hold(l,box(f))).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
            .thenExecute(()->f.build(P))).thenSucceed();
    }
    /** Into the reader's own bed, rested enough to sleep. */
    private static void toBed(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){
        OffSeason.edit(p,o->o.putInt("Awake",OffSeason.AWAKE));
        f.click(p,P,room(f,p).bed());h.assertTrue(p.isSleeping()&&f.own(p,P).getInt("Lying")>0,"in bed");
    }
    /** Standing in the middle of room A, facing the window (north) or the door (south). */
    private static void stand(LiteraryTests.Fixture f,ServerPlayer p,boolean toWindow){f.at(p,P,-5.5,0,-13.5);p.setYRot(toWindow?180:0);p.setYHeadRot(p.getYRot());p.setXRot(0);}
    /** The held item used, as the game sends it after a block click that did not answer on the reader's side. */
    private static void use(ServerPlayer p){NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickItem(p,InteractionHand.MAIN_HAND));}
    private static void nextSign(ServerPlayer p,int signs){OffSeason.edit(p,o->{o.putInt("Signs",signs);o.putInt("SignClock",(signs==0?OffSeason.FIRST_SIGN:OffSeason.SIGN_GAP)-1);});}

    @AfterBatch(batch="off_season_wired") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="off_season_built") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="off_season_milk") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="off_season_fed") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="off_season_whistle") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="off_season_called") public static void done5(ServerLevel l){close();}
    @AfterBatch(batch="off_season_bare") public static void done6(ServerLevel l){close();}
    @AfterBatch(batch="off_season_two") public static void done7(ServerLevel l){close();}
    @AfterBatch(batch="off_season_presence") public static void done8(ServerLevel l){close();}
    @AfterBatch(batch="off_season_nothing") public static void done9(ServerLevel l){close();}
    @AfterBatch(batch="off_season_touch") public static void done10(ServerLevel l){close();}
    @AfterBatch(batch="off_season_rooms") public static void done11(ServerLevel l){close();}
    @AfterBatch(batch="off_season_early") public static void done12(ServerLevel l){close();}
    @AfterBatch(batch="off_season_astride") public static void done13(ServerLevel l){close();}
    @AfterBatch(batch="off_season_bedside") public static void done14(ServerLevel l){close();}
    @AfterBatch(batch="off_season_return") public static void done15(ServerLevel l){close();}
    @AfterBatch(batch="off_season_tired") public static void done16(ServerLevel l){close();}
    @AfterBatch(batch="off_season_materials") public static void done17(ServerLevel l){close();}

    /** The place, its diary and its bill, its door, its party and the depth it is dealt from; the night's order. */
    @GameTest(template="empty",batch="off_season_wired",timeoutTicks=400)
    public static void placeIsWiredAndTheNightHasItsOrder(GameTestHelper h){
        fixture(h);
        h.assertTrue(LabyrinthPlace.byId("off_season")==P&&LiteraryRooms.isLiterary(P)&&P.kind()==LabyrinthPlace.Kind.ONE_SHOT&&P.slot()==275,"a one-shot story");
        h.assertTrue(LiteraryRooms.source(P).equals(GuestSite.SOURCE)&&LiteraryRooms.ending(P).equals(GuestSite.ENDING),"the diary and the bill on the hall tables");
        var diary=text(LiteraryTexts.source(P));h.assertTrue(diary.contains("whistle")&&diary.contains("looking down at myself asleep"),"the diary: "+diary);
        h.assertTrue(!LiteraryTexts.hint(P).toLowerCase(Locale.ROOT).contains("whistle"),"a hint that does not name the whistle");
        var d=new LabyrinthData();var id=UUID.randomUUID();
        for(int i=0;i<5;i++)d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i*8,64,0),0F,true));
        h.assertFalse(OffSeason.dealable(d,id)||LiteraryVignettes.canDeal(d,id,P),"not dealt at depth five");
        d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(200,64,0),0F,true));
        h.assertTrue(OffSeason.dealable(d,id),"dealt from depth six");
        h.assertTrue(WitnessAccount.Story.of("off_season")==WitnessAccount.Story.OFF_SEASON&&WitnessAccount.Story.OFF_SEASON.kind.equals("survival"),"a Witness source");
        h.assertTrue(DoorBleed.own(P)==DoorBleed.OFF_SEASON&&SceneInstances.copyable(P),"its own door, and a house to every party");
        var o=new CompoundTag();o.putInt("Milk",OffSeason.FULL);
        h.assertTrue(OffSeason.night(o)==OffSeason.MILKED,"the milk, when nothing else");
        o.putBoolean("Stripped",true);h.assertTrue(OffSeason.night(o)==OffSeason.STRIPPED,"the bare bed before the milk");
        o.putBoolean("Thrown",true);h.assertTrue(OffSeason.night(o)==OffSeason.QUIET,"the whistle gone before the bed");
        o.putBoolean("Called",true);h.assertTrue(OffSeason.night(o)==OffSeason.FEEDS,"called, before everything");
        h.assertTrue(OffSeason.night(new CompoundTag())==OffSeason.FEEDS,"nothing in its way, it feeds");
        h.succeed();
    }

    /** The hall, the corridor, the two rooms furnished, Mrs. Penrose; the first reader in the left room with a full glass of milk. */
    @GameTest(template="empty",batch="off_season_built",timeoutTicks=2400)
    public static void theHouseIsBuiltAndTheReaderHasARoom(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var p=f.player("off_built",P);var own=f.own(p,P);
            h.assertTrue(own.getInt("Room")==0&&own.getInt("Milk")==OffSeason.FULL,"the left room, and milk by the bed");
            for(var r:GuestSite.ROOMS){
                h.assertTrue(OffSeasonBlock.is(at(f,r.bed()),OffSeasonBlock.Kind.BED)&&OffSeasonBlock.is(at(f,r.spare()),OffSeasonBlock.Kind.BED),"two beds in room "+r.n());
                h.assertTrue(stage(f,r.spare())==0&&stage(f,r.spareFoot())==1,"the spare bed made up in room "+r.n());
                h.assertTrue(OffSeasonBlock.is(at(f,r.dresser()),OffSeasonBlock.Kind.DRESSER)&&OffSeasonBlock.is(at(f,r.washstand()),OffSeasonBlock.Kind.WASHSTAND),"dresser and washstand in room "+r.n());
                for(var w:r.window())h.assertTrue(OffSeasonBlock.is(at(f,w),OffSeasonBlock.Kind.WINDOW),"a sash window at "+w);
            }
            h.assertTrue(stage(f,GuestSite.ROOMS.get(0).nightstand())==OffSeason.FULL,"the glass on the nightstand");
            h.assertTrue(OffSeasonBlock.is(at(f,GuestSite.SOURCE),OffSeasonBlock.Kind.HALL_TABLE)&&stage(f,GuestSite.ENDING)==0,"the diary out, no bill yet");
            h.assertTrue(OffSeason.landlady(f.level(P),f.base(P))!=null,"Mrs. Penrose in the hall");
            for(var r:GuestSite.ROOMS)h.assertTrue(at(f,r.doorway()).is((r.n()==0?OffSeasonRegistry.DOOR_1:OffSeasonRegistry.DOOR_2).get())&&GuestSite.open(f.level(P),f.base(P),r),"an open door to room "+r.n());
            for(var c:List.of(new BlockPos(-2,1,0),new BlockPos(2,1,0),new BlockPos(0,-1,0)))h.assertFalse(at(f,c).is(Blocks.BLACK_CONCRETE),"the hall's front wall and doorstep are the house's own at "+c);
            var q=f.player("off_built2",P);h.assertTrue(f.own(q,P).getInt("Room")==1,"the second reader across the corridor");
        }));
    }

    /**
     * The glass is knocked over behind the reader's back; asked, Mrs. Penrose brings another, and that one is drunk in the night instead
     * of the reader. They wake rested to an empty glass, and the bill is on the hall table.
     */
    @GameTest(template="empty",batch="off_season_milk",timeoutTicks=2400)
    public static void theMilkSavesTheNightIfItIsReplaced(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_milk",P);stand(f,p[0],false);nextSign(p[0],1);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);var r=room(f,p[0]);
                h.assertTrue(own.getBoolean("Spilt")&&own.getInt("Milk")==OffSeason.SPILT&&stage(f,r.nightstand())==OffSeason.SPILT,"knocked over behind them");
                var a=OffSeason.landlady(f.level(P),f.base(P));OffSeason.edit(p[0],o->{OffSeason.talk(p[0],a,o);OffSeason.talk(p[0],a,o);});
                h.assertTrue(a.speaking()>0,"Mrs. Penrose answers in the hall");
                h.assertTrue(f.own(p[0],P).getInt("Milk")==OffSeason.FULL&&stage(f,r.nightstand())==OffSeason.FULL,"Mrs. Penrose brings another");
                toBed(h,f,p[0]);h.assertTrue(f.own(p[0],P).getInt("Milk")==OffSeason.FULL,"the second glass is not knocked over");}).thenIdle(NIGHT)
            .thenExecute(()->{var own=f.own(p[0],P);
                h.assertTrue(!p[0].isSleeping()&&own.getInt("Fed")==0&&own.getBoolean("MilkSaved"),"a quiet night, the milk drunk");
                h.assertTrue(own.getInt("Milk")==OffSeason.EMPTY&&stage(f,room(f,p[0]).nightstand())==OffSeason.EMPTY,"an empty glass");
                h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(OffSeasonTexts.NEVER)&&stage(f,GuestSite.ENDING)==2,"the bill on the hall table");
                h.assertTrue(at(f,room(f,p[0]).window().get(0).north()).is(Blocks.LIGHT),"morning outside the window");
                h.assertFalse(OffSeason.lieDown(p[0],f.base(P),room(f,p[0]),own),"no more nights");}));
    }

    /** A reader who goes straight to bed hears the glass go over in the dark, and it feeds. */
    @GameTest(template="empty",batch="off_season_nothing",timeoutTicks=2400)
    public static void aReaderWhoDoesNothingIsFedOn(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_nothing",P);toBed(h,f,p[0]);
                h.assertTrue(f.own(p[0],P).getInt("Milk")==OffSeason.SPILT&&stage(f,room(f,p[0]).nightstand())==OffSeason.SPILT,"over it goes, as the dark comes in");}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->h.assertTrue(OffSeason.watching(f.own(p[0],P)),"and it feeds: up by the ceiling, looking down")));
    }

    /** With nothing in its way it feeds: the reader is up by the ceiling looking down at themselves, then out of the story. */
    @GameTest(template="empty",batch="off_season_fed",timeoutTicks=4000)
    public static void itFeedsAndTheReaderWatchesThemselvesSleep(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_fed",P);f.click(p[0],P,room(f,p[0]).nightstand());
                h.assertTrue(f.own(p[0],P).getInt("Milk")==OffSeason.EMPTY,"the reader drank the milk themselves");toBed(h,f,p[0]);}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->{var own=f.own(p[0],P);var a=OffSeason.figure(f.level(P),f.base(P),room(f,p[0]));
                h.assertTrue(OffSeason.watching(own)&&p[0].isSleeping(),"up by the ceiling, the body still in the bed");
                h.assertTrue(a!=null&&a.gesture()==OffSeason.ASTRIDE&&!a.isInvisible(),"the thing on their chest");
                h.assertTrue(a.getY()>f.base(P).getY()+.3&&Math.abs(a.getZ()-(f.base(P).getZ()+room(f,p[0]).bed().getZ()+1.05))<.1,"astride the sleeper");})
            .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getBoolean("Saw"),"put out of the story"))
            .thenExecute(()->{var own=f.own(p[0],P);
                h.assertTrue(!own.getBoolean("Ready")&&own.getInt("Fed")==0&&own.getInt("Milk")==OffSeason.FULL,"put out, and the stay begun again");
                h.assertTrue(!p[0].isSleeping()&&stage(f,room(f,p[0]).nightstand())==OffSeason.FULL,"up again, and a fresh glass by the bed");
                h.assertTrue(OffSeason.figure(f.level(P),f.base(P),GuestSite.ROOMS.get(0))==null,"it is gone from the room");}));
    }

    /** The whistle out of the drawer and into the sea: a quiet night whatever else, and the bill on the hall table. */
    @GameTest(template="empty",batch="off_season_whistle",timeoutTicks=2400)
    public static void theWhistleThrownIntoTheSeaEndsIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_throw",P);var r=room(f,p[0]);
                f.click(p[0],P,r.dresser());h.assertTrue(p[0].getInventory().contains(new ItemStack(OffSeasonRegistry.WHISTLE.get()))&&stage(f,r.dresser())==1,"the whistle from the drawer");
                f.click(p[0],P,r.dresser());h.assertTrue(p[0].getInventory().countItem(OffSeasonRegistry.WHISTLE.get())==1,"only one");
                var inv=p[0].getInventory();int slot=inv.findSlotMatchingItem(new ItemStack(OffSeasonRegistry.WHISTLE.get()));var w=inv.getItem(slot);inv.setItem(slot,ItemStack.EMPTY);p[0].setItemInHand(InteractionHand.MAIN_HAND,w);
                f.click(p[0],P,r.window().get(1));
                h.assertTrue(f.own(p[0],P).getBoolean("Thrown")&&p[0].getMainHandItem().isEmpty(),"out of the window");
                h.assertTrue(stage(f,r.window().get(1))==1&&stage(f,r.window().get(4))==3&&stage(f,r.window().get(0))==0,"its lower sash pushed up");
                OffSeason.edit(p[0],o->o.putInt("Milk",OffSeason.EMPTY));toBed(h,f,p[0]);}).thenIdle(NIGHT)
            .thenExecute(()->{var own=f.own(p[0],P);
                h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(OffSeasonTexts.THREW)&&own.getInt("Fed")==0,"threw it into the sea: "+own.getString("Outcome"));
                h.assertTrue(stage(f,GuestSite.ENDING)==2,"the bill on the hall table");
                for(var c:GuestSite.WET)h.assertTrue(OffSeasonBlock.is(at(f,c),OffSeasonBlock.Kind.WET_SAND),"wet sand on the boards in the morning at "+c);
                var account=text(LiteraryTexts.ending("off_throw",P,own));h.assertTrue(account.contains("sea"),"the account: "+account);}));
    }

    /** Blown in the house, it is called: it sits on the spare bed until looked at, and that night it feeds whatever is on the nightstand. */
    @GameTest(template="empty",batch="off_season_called",timeoutTicks=2400)
    public static void blowingTheWhistleCallsIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_called",P);var r=room(f,p[0]);f.at(p[0],P,r.doorway().getX()+.5,0,r.doorway().getZ()-1.5);
                p[0].setYRot(0);p[0].setXRot(0);OffSeason.blow(p[0]);
                h.assertTrue(f.own(p[0],P).getBoolean("Called")&&f.own(p[0],P).getBoolean("Blew"),"called");}).thenIdle(3)
            .thenExecute(()->{var a=OffSeason.figure(f.level(P),f.base(P),room(f,p[0]));h.assertTrue(a!=null&&a.gesture()==OffSeason.PERCH,"on the edge of the spare bed");
                f.look(p[0],a.blockPosition().above());}).thenIdle(20)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("CalledSeen")&&OffSeason.figure(f.level(P),f.base(P),room(f,p[0]))==null,"looked at, nobody there");
                h.assertTrue(f.own(p[0],P).getInt("Milk")==OffSeason.FULL,"the milk still there");toBed(h,f,p[0]);}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getInt("Fed")==1&&OffSeason.watching(own)&&!own.getBoolean("MilkSaved"),"it fed, the milk no use");}));
    }

    /** The spare bed stripped to the ticking: it has nowhere to lie, and the night is quiet without the milk. */
    @GameTest(template="empty",batch="off_season_bare",timeoutTicks=2400)
    public static void theSpareBedStrippedKeepsItOff(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_bare",P);var r=room(f,p[0]);OffSeason.edit(p[0],o->o.putInt("Milk",OffSeason.EMPTY));
                f.click(p[0],P,r.spare());h.assertTrue(f.own(p[0],P).getBoolean("Stripped")&&stage(f,r.spare())==2&&stage(f,r.spareFoot())==3,"bare ticking");
                toBed(h,f,p[0]);}).thenIdle(NIGHT)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getInt("Fed")==0&&own.getBoolean("StrippedNight")&&own.getBoolean("Ready")&&own.getString("Outcome").equals(OffSeasonTexts.NEVER),"a quiet night: "+own);
                h.assertTrue(stage(f,room(f,p[0]).spare())==0,"in the morning the spare bed is made up again");}));
    }

    /** Two readers, a room each; one shakes the other out of the view from above, and the sleeper is spared. */
    @GameTest(template="empty",batch="off_season_two",timeoutTicks=3000)
    public static void oneReaderShakesTheOtherAwake(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_sleeper",P);p[1]=f.player("off_friend",P);
                h.assertTrue(room(f,p[0]).n()!=room(f,p[1]).n(),"a room each");
                OffSeason.edit(p[0],o->o.putInt("Milk",OffSeason.EMPTY));toBed(h,f,p[0]);
                h.assertFalse(OffSeason.shake(p[0],p[1]),"nobody to wake in the other room");}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->{h.assertTrue(OffSeason.watching(f.own(p[0],P)),"watching from above");
                h.assertTrue(OffSeason.shake(p[1],p[0]),"shaken");}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);var r=room(f,p[0]);
                h.assertTrue(!own.getBoolean("Saw")&&!OffSeason.watching(own)&&!p[0].isSleeping()&&own.getInt("Fed")==0,"spared, and awake in their room");
                h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(OffSeasonTexts.WOKEN),"woken in time: "+own.getString("Outcome"));
                h.assertTrue(OffSeasonBlock.is(at(f,r.sheet()),OffSeasonBlock.Kind.SHEET)&&stage(f,r.spare())==2,"the spare bed's sheet on the floor");
                h.assertTrue(own.getString("WokenBy").equals("off_friend")&&f.own(p[1],P).getString("Woke").equals("off_sleeper"),"each remembers it");
                h.assertTrue(OffSeason.figure(f.level(P),f.base(P),r)==null,"it is gone");
                h.assertFalse(f.own(p[1],P).getBoolean("Ready"),"the one who woke them has their own night still to come");}));
    }

    /**
     * Someone else in the room all evening, and only ever behind the reader: footsteps from the door, the glass knocked over, the door
     * swinging to, the spare bed creaking, somebody sitting on it who is gone when looked at. Nothing happens where the reader is looking.
     */
    @GameTest(template="empty",batch="off_season_presence",timeoutTicks=2400)
    public static void someoneElseIsInTheRoomAlwaysBehind(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_presence",P);stand(f,p[0],true);nextSign(p[0],0);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getInt("Signs")==1&&own.getInt("Steps")>0,"footsteps from the door behind them");}).thenIdle(OffSeason.STEP_TICKS+2)
            .thenExecute(()->{stand(f,p[0],true);nextSign(p[0],1);}).thenIdle(5)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getInt("Signs")==1&&f.own(p[0],P).getInt("Milk")==OffSeason.FULL,"nothing at the nightstand while they face it");
                stand(f,p[0],false);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getInt("Signs")==2&&f.own(p[0],P).getInt("Milk")==OffSeason.SPILT,"the glass knocked over behind them");
                OffSeason.edit(p[0],o->o.putInt("SignClock",OffSeason.SIGN_GAP-1));}).thenIdle(5)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getInt("Signs")==2&&GuestSite.open(f.level(P),f.base(P),room(f,p[0])),"nothing at the door while they watch it");
                stand(f,p[0],true);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getInt("Signs")==3&&!GuestSite.open(f.level(P),f.base(P),room(f,p[0])),"the door swings to behind them");
                stand(f,p[0],false);nextSign(p[0],3);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getInt("Signs")==4,"the spare bed creaks behind them");nextSign(p[0],4);}).thenIdle(3)
            .thenExecute(()->{var a=OffSeason.figure(f.level(P),f.base(P),room(f,p[0]));
                h.assertTrue(a!=null&&a.gesture()==OffSeason.PERCH&&f.own(p[0],P).getInt("Glimpse")>0,"somebody on the edge of the spare bed behind them");
                f.look(p[0],a.blockPosition().above());}).thenIdle(3)
            .thenExecute(()->h.assertTrue(OffSeason.figure(f.level(P),f.base(P),room(f,p[0]))==null&&f.own(p[0],P).getInt("Glimpse")==0,"turned round, nobody there")));
    }

    /** A hand on the spare bed with the whistle held strips the bed and does not also blow the whistle; blown on its own, it calls. */
    @GameTest(template="empty",batch="off_season_touch",timeoutTicks=2400)
    public static void aHandOnAFittingDoesNotBlowTheWhistle(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_touch",P);var r=room(f,p[0]);
                p[0].setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(OffSeasonRegistry.WHISTLE.get()));
                f.click(p[0],P,r.spare());use(p[0]);
                h.assertTrue(f.own(p[0],P).getBoolean("Stripped")&&!f.own(p[0],P).getBoolean("Called"),"the spare bed stripped, the whistle not blown");}).thenIdle(5)
            .thenExecute(()->{use(p[0]);h.assertTrue(f.own(p[0],P).getBoolean("Called"),"blown on its own, it is called");}));
    }

    /** A room kept from an earlier stay goes to whoever is in it now: two readers never share a room. */
    @GameTest(template="empty",batch="off_season_rooms",timeoutTicks=2400)
    public static void aStaleRoomGoesToWhoeverIsInIt(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{var a=f.player("off_stale_a",P);var c=f.player("off_stale_b",P);
            h.assertTrue(f.own(a,P).getInt("Room")==0&&f.own(c,P).getInt("Room")==1,"a room each");
            OffSeason.edit(c,o->o.putInt("Room",0));f.arrive(c,P);
            h.assertTrue(f.own(c,P).getInt("Room")==1,"room A is taken, so the second reader is across the corridor again");
            OffSeason.edit(a,o->o.putInt("Room",1));OffSeason.edit(c,o->o.putInt("Room",1));f.arrive(a,P);f.arrive(c,P);
            h.assertTrue(f.own(a,P).getInt("Room")!=f.own(c,P).getInt("Room"),"both stale on the same room, and still a room each");}));
    }

    /** Shaken before the night is decided: awake again with no night had, nothing in the room as if it had come, and bed still to go to. */
    @GameTest(template="empty",batch="off_season_early",timeoutTicks=2400)
    public static void aShakeBeforeTheNightIsDecidedOnlyWakesThem(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_early_sleeper",P);p[1]=f.player("off_early_friend",P);
                OffSeason.edit(p[0],o->o.putInt("Milk",OffSeason.EMPTY));toBed(h,f,p[0]);
                h.assertTrue(OffSeason.shake(p[1],p[0]),"shaken");
                var own=f.own(p[0],P);var r=room(f,p[0]);
                h.assertTrue(!own.getBoolean("Ready")&&own.getInt("Lying")==0&&own.getString("WokenBy").isEmpty()&&!p[0].isSleeping(),"awake, and no night had: "+own);
                h.assertTrue(stage(f,r.spare())==0&&!OffSeasonBlock.is(at(f,r.sheet()),OffSeasonBlock.Kind.SHEET),"the spare bed as it was");
                h.assertTrue(f.own(p[1],P).getString("Woke").isEmpty(),"nothing was sitting on them");}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(!OffSeason.watching(own)&&!own.getBoolean("Ready"),"the night never came");
                toBed(h,f,p[0]);}));
    }

    /**
     * A hand on the thing astride a sleeper shakes the sleeper. A reader who blew the whistle and then threw it, shaken out of the view
     * from above, was woken in time: the account does not also say that nothing came.
     */
    @GameTest(template="empty",batch="off_season_astride",timeoutTicks=3000)
    public static void aHandOnTheThingWakesTheSleeperUnderIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_astride_sleeper",P);p[1]=f.player("off_astride_friend",P);
                OffSeason.edit(p[0],o->{o.putInt("Milk",OffSeason.EMPTY);o.putBoolean("Called",true);o.putBoolean("CalledSeen",true);o.putBoolean("Blew",true);o.putBoolean("Thrown",true);});
                toBed(h,f,p[0]);}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->{h.assertTrue(OffSeason.watching(f.own(p[0],P)),"called, so it feeds");
                var a=OffSeason.figure(f.level(P),f.base(P),room(f,p[0]));h.assertTrue(a!=null&&a.gesture()==OffSeason.ASTRIDE,"the thing on their chest");
                var e=new PlayerInteractEvent.EntityInteract(p[1],InteractionHand.MAIN_HAND,a);NeoForge.EVENT_BUS.post(e);
                h.assertTrue(e.isCanceled(),"a hand on it is taken");}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);
                h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(OffSeasonTexts.WOKEN)&&!own.getBoolean("Saw"),"woken in time: "+own.getString("Outcome"));
                h.assertTrue(f.own(p[1],P).getString("Woke").equals("off_astride_sleeper"),"the friend remembers it");
                var account=text(LiteraryTexts.ending("off_astride_sleeper",P,own));h.assertFalse(account.contains("nothing came"),"the account: "+account);}));
    }

    /** A hand on the bed somebody is asleep in, from another room's reader, shakes them out of the view from above. */
    @GameTest(template="empty",batch="off_season_bedside",timeoutTicks=3000)
    public static void aHandOnTheSleepersBedWakesThem(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_bed_sleeper",P);p[1]=f.player("off_bed_friend",P);
                OffSeason.edit(p[0],o->o.putInt("Milk",OffSeason.EMPTY));toBed(h,f,p[0]);}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->{h.assertTrue(OffSeason.watching(f.own(p[0],P)),"watching from above");f.click(p[1],P,room(f,p[0]).bedFoot());}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);
                h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(OffSeasonTexts.WOKEN)&&!p[0].isSleeping(),"woken in time: "+own.getString("Outcome"));
                h.assertTrue(f.own(p[1],P).getString("Woke").equals("off_bed_sleeper"),"the friend remembers it");}));
    }

    /** A reader who comes back into the house in the middle of the view from above has that night dropped, and is not put out. */
    @GameTest(template="empty",batch="off_season_return",timeoutTicks=3000)
    public static void theNightIsDroppedForAReaderWhoComesBackFromIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_return",P);OffSeason.edit(p[0],o->o.putInt("Milk",OffSeason.EMPTY));toBed(h,f,p[0]);}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->{h.assertTrue(OffSeason.watching(f.own(p[0],P)),"watching from above");f.arrive(p[0],P);
                var own=f.own(p[0],P);h.assertTrue(!OffSeason.watching(own)&&own.getInt("Lying")==0&&own.getInt("Fed")==0&&!p[0].isSleeping(),"the night dropped: "+own);}).thenIdle(OffSeason.WATCH+OffSeason.FADE_OUT+10)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(!own.getBoolean("Saw")&&!OffSeason.watching(own),"not put out of the story");}));
    }

    /** Straight in and straight to bed: not tired yet. Time counts only in the reader's own room. */
    @GameTest(template="empty",batch="off_season_tired",timeoutTicks=2400)
    public static void aReaderCannotSleepTheMomentTheyArrive(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->p[0]=f.player("off_tired",P)).thenIdle(10)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getInt("Awake")==0,"the hall does not count");
                f.click(p[0],P,room(f,p[0]).bed());h.assertTrue(!p[0].isSleeping()&&f.own(p[0],P).getInt("Lying")==0,"not tired yet");
                stand(f,p[0],true);}).thenIdle(10)
            .thenExecute(()->h.assertTrue(f.own(p[0],P).getInt("Awake")>=5,"time in their own room counts")));
    }

    /**
     * Gull House in its own materials: paper over a dado, lino in the hall, the runner down the corridor, the ceiling; its own numbered
     * doors, sash windows, pendants, front and back doors; the sea line, the surf and the sea wall. Nothing of the Cold Room's and none of
     * the stand-ins are left anywhere in the house.
     */
    @GameTest(template="empty",batch="off_season_materials",timeoutTicks=2400)
    public static void theHouseIsBuiltOfItsOwnMaterials(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var l=f.level(P);var b=f.base(P);
            java.util.function.BiPredicate<BlockPos,String> is=(c,m)->at(f,c).is(OffSeasonRegistry.material(m));
            h.assertTrue(is.test(new BlockPos(0,-1,-3),"lino")&&is.test(new BlockPos(0,-1,-8),"runner")&&is.test(new BlockPos(0,-1,-7),"boards")&&is.test(new BlockPos(-5,-1,-13),"boards"),"lino in the hall, the runner down the corridor, boards in the rooms");
            h.assertTrue(is.test(new BlockPos(-10,1,-13),"paper")&&is.test(new BlockPos(-4,1,-3),"hall_paper")&&is.test(new BlockPos(-2,1,0),"hall_paper")&&is.test(new BlockPos(-4,0,-3),"dado")&&is.test(new BlockPos(0,3,-3),"ceiling"),"paper over a dado, the hall's paper on the front wall, the ceiling");
            h.assertTrue(is.test(new BlockPos(0,-1,GuestSite.NORTH),"horizon")&&is.test(new BlockPos(0,-4,-25),"surf")&&is.test(new BlockPos(0,-3,-17),"sea_wall")&&is.test(new BlockPos(0,-4,-18),"shingle"),"the sea line, the surf, the sea wall and the shingle");
            for(int x:new int[]{GuestSite.WEST,GuestSite.EAST})for(int z=GuestSite.NORTH;z<=-26;z++)h.assertTrue(is.test(new BlockPos(x,-1,z),"horizon")&&is.test(new BlockPos(x,-3,z),"far_sea"),"the sea line goes on round the side at "+x+" "+z);
            for(var r:GuestSite.ROOMS){
                h.assertTrue(at(f,r.doorway()).is((r.n()==0?OffSeasonRegistry.DOOR_1:OffSeasonRegistry.DOOR_2).get())&&at(f,r.doorway().above()).is((r.n()==0?OffSeasonRegistry.DOOR_1:OffSeasonRegistry.DOOR_2).get()),"room "+r.n()+"'s own numbered door");
                for(var w:r.window())h.assertTrue(OffSeasonBlock.is(at(f,w),OffSeasonBlock.Kind.WINDOW)&&stage(f,w)==(w.getY()==1?0:2),"a sash shut at "+w);
                h.assertTrue(OffSeasonBlock.is(at(f,r.washstand().above()),OffSeasonBlock.Kind.MIRROR),"a mirror over the washstand in room "+r.n());
            }
            for(var c:List.of(new BlockPos(0,2,-3),new BlockPos(-6,2,-8),new BlockPos(6,2,-8)))h.assertTrue(OffSeasonBlock.is(at(f,c),OffSeasonBlock.Kind.PENDANT)&&at(f,c).getLightEmission(l,b.offset(c))==12,"a pendant lit at "+c);
            h.assertTrue(OffSeasonBlock.is(at(f,new BlockPos(-3,0,-6)),OffSeasonBlock.Kind.WARDROBE)&&stage(f,new BlockPos(-3,1,-6))==1&&OffSeasonBlock.is(at(f,new BlockPos(-3,0,-5)),OffSeasonBlock.Kind.CHAIR)&&at(f,new BlockPos(0,0,1)).is(OffSeasonRegistry.FRONT_DOOR.get()),"the linen press and a chair in the hall, where three steps had gone up into the ceiling, and the front door");
            h.assertTrue((f.data().door(OnwardDoors.id(P))!=null||OnwardDoors.install(l,b,P))&&at(f,GuestSite.ONWARD).is(OffSeasonRegistry.BACK_DOOR.get()),"the back door is the way on");
            var borrowed=new HashSet<net.minecraft.world.level.block.Block>(List.of(Blocks.GLASS_PANE,Blocks.LANTERN,Blocks.SPRUCE_DOOR,Blocks.STONE_BRICKS,Blocks.SAND,ColdRegistry.TREADS.get(),ColdRegistry.FITTING.get()));
            for(var m:ColdRegistry.MATERIAL_NAMES)borrowed.add(ColdRegistry.material(m));
            for(var c:BlockPos.betweenClosed(b.offset(GuestSite.WEST,GuestSite.BOTTOM,GuestSite.NORTH),b.offset(GuestSite.EAST,GuestSite.TOP,GuestSite.SOUTH)))
                if(borrowed.contains(l.getBlockState(c).getBlock()))h.fail("borrowed at "+c.subtract(b)+": "+l.getBlockState(c));
        }));
    }

    @AfterBatch(batch="off_season_struck") public static void done18(ServerLevel l){close();}
    @AfterBatch(batch="off_season_struck_perched") public static void done19(ServerLevel l){close();}
    @AfterBatch(batch="off_season_one_landlady") public static void done20(ServerLevel l){close();}
    @AfterBatch(batch="off_season_morning_lines") public static void done21(ServerLevel l){close();}
    @AfterBatch(batch="off_season_sleeper_gone") public static void done22(ServerLevel l){close();}
    @AfterBatch(batch="off_season_caller_gone") public static void done23(ServerLevel l){close();}
    @AfterBatch(batch="off_season_same_room") public static void done24(ServerLevel l){close();}
    @AfterBatch(batch="off_season_company") public static void done25(ServerLevel l){close();}
    @AfterBatch(batch="off_season_struck_awake") public static void done26(ServerLevel l){close();}

    /** What a reader has been shown since the last look, chat and action bar; the held-back packets let out first. */
    private static List<String> shown(ServerPlayer p){p.connection.resumeFlushing();return NativeTestPlayers.messages(p);}

    /** 0.4.826. What a friend does first is strike it: a blow on the thing astride a sleeper wakes the sleeper as a hand does, and is no blow on a person. */
    @GameTest(template="empty",batch="off_season_struck",timeoutTicks=3000)
    public static void aBlowOnTheThingWakesTheSleeperUnderIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_struck_sleeper",P);p[1]=f.player("off_struck_friend",P);
                OffSeason.edit(p[0],o->o.putInt("Milk",OffSeason.EMPTY));toBed(h,f,p[0]);}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->{h.assertTrue(OffSeason.watching(f.own(p[0],P)),"watching from above");
                var a=OffSeason.figure(f.level(P),f.base(P),room(f,p[0]));h.assertTrue(a!=null&&a.gesture()==OffSeason.ASTRIDE,"the thing on their chest");
                p[1].moveTo(a.position().add(0,0,1.5));shown(p[1]);p[1].attack(a);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);var friend=f.own(p[1],P);var heard=shown(p[1]);
                h.assertTrue(friend.getInt("FriendlyStrikes127")==0,"told off for striking it: "+heard);
                h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(OffSeasonTexts.WOKEN)&&!p[0].isSleeping()&&own.getString("WokenBy").equals("off_struck_friend"),"woken in time: "+own.getString("Outcome"));
                h.assertTrue(friend.getString("Woke").equals("off_struck_sleeper")&&heard.contains(OffSeasonTexts.WOKE_THEM),"the friend remembers it: "+heard);
                h.assertTrue(OffSeason.figure(f.level(P),f.base(P),room(f,p[0]))==null,"it is gone");}));
    }

    /** 0.4.826. Struck where it sits on the edge of the spare bed, it is not there; nor is that a blow on a person. */
    @GameTest(template="empty",batch="off_season_struck_perched",timeoutTicks=2400)
    public static void aBlowOnItWhereItSitsFindsNobody(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_perched_caller",P);p[1]=f.player("off_perched_friend",P);var r=room(f,p[0]);f.at(p[0],P,r.doorway().getX()+.5,0,r.doorway().getZ()-1.5);
                p[0].setYRot(0);p[0].setXRot(0);OffSeason.blow(p[0]);}).thenIdle(3)
            .thenExecute(()->{var a=OffSeason.figure(f.level(P),f.base(P),room(f,p[0]));h.assertTrue(a!=null&&a.gesture()==OffSeason.PERCH,"on the edge of the spare bed");
                p[1].moveTo(a.position().add(0,0,1.5));shown(p[1]);p[1].attack(a);}).thenIdle(3)
            .thenExecute(()->{var heard=shown(p[1]);h.assertTrue(f.own(p[1],P).getInt("FriendlyStrikes127")==0,"told off for striking it: "+heard);
                h.assertTrue(OffSeason.figure(f.level(P),f.base(P),room(f,p[0]))==null&&f.own(p[0],P).getBoolean("CalledSeen"),"nobody there");
                h.assertTrue(heard.contains(OffSeasonTexts.CALLED_SEEN),"nobody, for the one who struck: "+heard);}));
    }

    /** 0.4.826. A blow on the friend asleep under it wakes them, as a hand does. */
    @GameTest(template="empty",batch="off_season_struck_awake",timeoutTicks=2400)
    public static void aBlowOnTheSleeperWakesThem(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_awake_sleeper",P);p[1]=f.player("off_awake_friend",P);
                OffSeason.edit(p[0],o->o.putInt("Milk",OffSeason.EMPTY));toBed(h,f,p[0]);}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->{h.assertTrue(OffSeason.watching(f.own(p[0],P)),"watching from above");p[1].moveTo(p[0].position().add(0,0,1.5));p[1].attack(p[0]);}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(OffSeasonTexts.WOKEN)&&!p[0].isSleeping(),"woken in time: "+own.getString("Outcome"));
                h.assertTrue(p[0].getHealth()==p[0].getMaxHealth()&&f.own(p[1],P).getString("Woke").equals("off_awake_sleeper"),"and not hurt by it: "+p[0].getHealth());}));
    }

    /** 0.4.826. A reader back in a house whose ground had been let go finds the one Mrs. Penrose, not the saved one and another made on the way in. */
    @GameTest(template="empty",batch="off_season_one_landlady",timeoutTicks=6000)
    public static void aHouseReadInAgainHasOneMrsPenrose(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var id=UUID.randomUUID();
        java.util.function.IntSupplier landladies=()->f.level(P).getEntitiesOfClass(LiteraryActor.class,box(f),a->OffSeason.is(a)&&a.phase()==OffSeason.LANDLADY).size();
        java.util.function.BooleanSupplier hall=()->f.level(P).areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(f.base(P).offset(GuestSite.LANDLADY)));
        built(h,f,s->s.thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"off_let_go",id);f.players.add(p[0]);f.arrive(p[0],P);}).thenIdle(25)
            .thenExecute(()->{h.assertTrue(landladies.getAsInt()==1,"Mrs. Penrose in the hall");f.leave(p[0]);f.players.remove(p[0]);NativeTestPlayers.remove(p[0]);f.chunks.close();})
            .thenWaitUntil(()->{java.util.concurrent.locks.LockSupport.parkNanos(2_000_000);h.assertFalse(hall.getAsBoolean(),"the house let go");})
            .thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"off_let_go",id);f.players.add(p[0]);f.arrive(p[0],P);f.chunks.hold(f.level(P),box(f));})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&hall.getAsBoolean(),"the house read in again")).thenIdle(45)
            .thenExecute(()->h.assertTrue(landladies.getAsInt()==1,"one Mrs. Penrose in the hall: "+landladies.getAsInt())));
    }

    /** 0.4.826. After a quiet night the morning's own line is there to be read, and the bill's comes after it, not over it. */
    @GameTest(template="empty",batch="off_season_morning_lines",timeoutTicks=3000)
    public static void theMorningsLineIsNotLostUnderTheBills(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};int[] n={0,-1,-1};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_morning",P);var r=room(f,p[0]);f.click(p[0],P,r.nightstand());f.click(p[0],P,r.spare());h.assertTrue(f.own(p[0],P).getBoolean("Stripped"),"the spare bed bare");toBed(h,f,p[0]);})
            .thenExecuteFor(NIGHT+Dialogue.noticed(OffSeasonTexts.STRIPPED_QUIET)+40,()->{n[0]++;for(var m:shown(p[0])){if(m.equals(OffSeasonTexts.STRIPPED_QUIET)&&n[1]<0)n[1]=n[0];if(m.equals(OffSeasonTexts.BILL)&&n[2]<0)n[2]=n[0];}})
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("Ready")&&n[1]>0&&n[2]>0,"a quiet night, the morning's line and the bill's: "+n[1]+" "+n[2]);
                h.assertTrue(n[2]-n[1]>=Dialogue.noticed(OffSeasonTexts.STRIPPED_QUIET),"the bill's line comes over the morning's after "+(n[2]-n[1])+" ticks");}));
    }

    /** 0.4.826. The sleeper gone from the house in the middle of the view from above: it does not stay bent over an empty bed for the friend who is still there. */
    @GameTest(template="empty",batch="off_season_sleeper_gone",timeoutTicks=3000)
    public static void itIsGoneWhenTheSleeperIs(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};GuestSite.Room[] r={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_gone_sleeper",P);p[1]=f.player("off_gone_friend",P);r[0]=room(f,p[0]);
                OffSeason.edit(p[0],o->o.putInt("Milk",OffSeason.EMPTY));toBed(h,f,p[0]);shown(p[1]);}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->{var a=OffSeason.figure(f.level(P),f.base(P),r[0]);h.assertTrue(a!=null&&a.gesture()==OffSeason.ASTRIDE,"the thing on their chest");
                h.assertTrue(shown(p[1]).contains(OffSeasonTexts.WATCH_HEARD),"heard from out in the hall");f.players.remove(p[0]);NativeTestPlayers.remove(p[0]);}).thenIdle(5)
            .thenExecute(()->h.assertTrue(OffSeason.figure(f.level(P),f.base(P),r[0])==null,"nothing kneels on an empty bed")));
    }

    /** 0.4.826. Nor does it go on sitting in the room of a reader who called it and went out of the house. */
    @GameTest(template="empty",batch="off_season_caller_gone",timeoutTicks=2400)
    public static void itIsGoneWhenTheReaderWhoCalledItIs(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};GuestSite.Room[] r={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_gone_caller",P);p[1]=f.player("off_gone_other",P);r[0]=room(f,p[0]);f.at(p[0],P,r[0].doorway().getX()+.5,0,r[0].doorway().getZ()-1.5);
                p[0].setYRot(0);p[0].setXRot(0);OffSeason.blow(p[0]);}).thenIdle(3)
            .thenExecute(()->{h.assertTrue(OffSeason.figure(f.level(P),f.base(P),r[0])!=null,"on the edge of the spare bed");f.leave(p[0]);}).thenIdle(5)
            .thenExecute(()->h.assertTrue(OffSeason.figure(f.level(P),f.base(P),r[0])==null,"nobody sits in an empty room")));
    }

    /** 0.4.826. A reader who logged off in their room, and comes back to find a friend given it, has the other one, as they left theirs. */
    @GameTest(template="empty",batch="off_season_same_room",timeoutTicks=2400)
    public static void aReaderBackInTheHouseIsNotInTheirFriendsRoom(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};var id=UUID.randomUUID();
        built(h,f,s->s.thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"off_room_first",id);f.players.add(p[0]);f.arrive(p[0],P);
                f.click(p[0],P,room(f,p[0]).spare());h.assertTrue(f.own(p[0],P).getInt("Room")==0&&f.own(p[0],P).getBoolean("Stripped"),"the left room, its spare bed bare");
                f.players.remove(p[0]);NativeTestPlayers.remove(p[0]);p[1]=f.player("off_room_second",P);h.assertTrue(f.own(p[1],P).getInt("Room")==0,"the friend given the left room, with nobody in it");
                p[0]=NativeTestPlayers.survival(h,"off_room_first",id);f.players.add(p[0]);}).thenIdle(5)
            .thenExecute(()->{var mine=room(f,p[0]);var theirs=room(f,p[1]);h.assertTrue(LiteraryVignettes.inside(p[0],P),"back in the house");
                h.assertTrue(mine.n()!=theirs.n(),"a room each: "+mine.n()+" and "+theirs.n());
                h.assertTrue(stage(f,mine.spare())==2&&stage(f,theirs.spare())==0,"their spare bed bare, as they left it, and the friend's made up");}));
    }

    /** 0.4.826. With a friend in the house the account does not call the reader its only guest, and a friend standing by the sleeper hears no bed in "the other room". */
    @GameTest(template="empty",batch="off_season_company",timeoutTicks=3000)
    public static void aReaderWithAFriendInTheHouseIsNotTheOnlyGuest(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};var said=new ArrayList<String>();
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_company_sleeper",P);p[1]=f.player("off_company_friend",P);
                OffSeason.edit(p[0],o->o.putInt("Milk",OffSeason.EMPTY));toBed(h,f,p[0]);stand(f,p[1],true);shown(p[0]);shown(p[1]);}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->{h.assertTrue(OffSeason.watching(f.own(p[0],P)),"watching from above");said.addAll(shown(p[1]));f.click(p[1],P,room(f,p[0]).bedFoot());}).thenIdle(3)
            .thenExecute(()->{var told=new ArrayList<String>();for(var q:p)told.add(text(LiteraryTexts.ending(q.getGameProfile().getName(),P,f.own(q,P))));
                h.assertTrue(told.stream().noneMatch(a->a.contains("the only guest"))&&!said.contains(OffSeasonTexts.WATCH_HEARD),"two of them in the house, one standing by the other's bed: heard "+said+"; told "+told);
                var alone=new CompoundTag();alone.putString("Outcome",OffSeasonTexts.NEVER);h.assertTrue(text(LiteraryTexts.ending("off_alone",P,alone)).contains("the only guest"),"a reader on their own was");}));
    }
}
