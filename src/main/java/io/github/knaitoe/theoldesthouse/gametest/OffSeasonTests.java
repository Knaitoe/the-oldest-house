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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.814, Off Season (docs/OFF_SEASON_0_4_814.md, from docs/superpowers/specs/2026-12-12-off-season-design.md): the guesthouse built
 * whole, a room to each reader; the night's order (called, gone, bare, the milk, or it feeds); the first feeding's weight and the second's
 * view from above, five seconds and then out of the story; the whistle into the sea and the bill on the hall table; the spare bed made up
 * again; one reader shaking the other awake.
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
    /** Somewhere in the corridor, out of their room. */
    private static void corridor(LiteraryTests.Fixture f,ServerPlayer p){f.at(p,P,.5,0,-7.5);}

    @AfterBatch(batch="off_season_wired") public static void done0(ServerLevel l){close();}
    @AfterBatch(batch="off_season_built") public static void done1(ServerLevel l){close();}
    @AfterBatch(batch="off_season_milk") public static void done2(ServerLevel l){close();}
    @AfterBatch(batch="off_season_fed") public static void done3(ServerLevel l){close();}
    @AfterBatch(batch="off_season_whistle") public static void done4(ServerLevel l){close();}
    @AfterBatch(batch="off_season_called") public static void done5(ServerLevel l){close();}
    @AfterBatch(batch="off_season_bare") public static void done6(ServerLevel l){close();}
    @AfterBatch(batch="off_season_two") public static void done7(ServerLevel l){close();}
    @AfterBatch(batch="off_season_season") public static void done8(ServerLevel l){close();}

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
    @GameTest(template="empty",batch="off_season_built",timeoutTicks=2000)
    public static void theHouseIsBuiltAndTheReaderHasARoom(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var p=f.player("off_built",P);var own=f.own(p,P);
            h.assertTrue(own.getInt("Room")==0&&own.getInt("Milk")==OffSeason.FULL,"the left room, and milk by the bed");
            for(var r:GuestSite.ROOMS){
                h.assertTrue(OffSeasonBlock.is(at(f,r.bed()),OffSeasonBlock.Kind.BED)&&OffSeasonBlock.is(at(f,r.spare()),OffSeasonBlock.Kind.BED),"two beds in room "+r.n());
                h.assertTrue(stage(f,r.spare())==0&&stage(f,r.spareFoot())==1,"the spare bed made up in room "+r.n());
                h.assertTrue(OffSeasonBlock.is(at(f,r.dresser()),OffSeasonBlock.Kind.DRESSER)&&OffSeasonBlock.is(at(f,r.washstand()),OffSeasonBlock.Kind.WASHSTAND),"dresser and washstand in room "+r.n());
                for(var w:r.window())h.assertTrue(at(f,w).is(net.minecraft.world.level.block.Blocks.GLASS_PANE),"glass in the window at "+w);
            }
            h.assertTrue(stage(f,GuestSite.ROOMS.get(0).nightstand())==OffSeason.FULL,"the glass on the nightstand");
            h.assertTrue(OffSeasonBlock.is(at(f,GuestSite.SOURCE),OffSeasonBlock.Kind.HALL_TABLE)&&stage(f,GuestSite.ENDING)==0,"the diary out, no bill yet");
            h.assertTrue(OffSeason.landlady(f.level(P),f.base(P))!=null,"Mrs. Penrose in the hall");
            var q=f.player("off_built2",P);h.assertTrue(f.own(q,P).getInt("Room")==1,"the second reader across the corridor");
        }));
    }

    /** The first night the milk on the nightstand is drunk instead; the reader wakes rested to an empty glass. */
    @GameTest(template="empty",batch="off_season_milk",timeoutTicks=2000)
    public static void theMilkSavesTheFirstNight(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_milk",P);toBed(h,f,p[0]);}).thenIdle(NIGHT)
            .thenExecute(()->{var own=f.own(p[0],P);
                h.assertTrue(!p[0].isSleeping()&&own.getInt("Night")==1&&own.getInt("Fed")==0&&own.getBoolean("MilkSaved"),"a quiet night, the milk drunk");
                h.assertTrue(own.getInt("Milk")==OffSeason.EMPTY&&stage(f,room(f,p[0]).nightstand())==OffSeason.EMPTY,"an empty glass");
                h.assertTrue(p[0].getMaxHealth()==20,"rested");}));
    }

    /** With nothing in its way it feeds: the reader wakes two hearts short; the second time is the view from above, and then out. */
    @GameTest(template="empty",batch="off_season_fed",timeoutTicks=4000)
    public static void itFeedsAndTheSecondTimeTheReaderWatches(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_fed",P);OffSeason.edit(p[0],o->o.putInt("Milk",OffSeason.EMPTY));toBed(h,f,p[0]);}).thenIdle(NIGHT)
            .thenExecute(()->{var own=f.own(p[0],P);var r=room(f,p[0]);
                h.assertTrue(own.getInt("Fed")==1&&p[0].getMaxHealth()==16,"heavy: "+p[0].getMaxHealth());
                h.assertTrue(OffSeasonBlock.is(at(f,r.sheet()),OffSeasonBlock.Kind.SHEET)&&stage(f,r.spare())==2,"the spare bed's sheet on the floor");
                toBed(h,f,p[0]);}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->{var own=f.own(p[0],P);var a=OffSeason.figure(f.level(P),f.base(P),room(f,p[0]));
                h.assertTrue(OffSeason.watching(own)&&p[0].isSleeping(),"up by the ceiling, the body still in the bed");
                h.assertTrue(a!=null&&a.gesture()==OffSeason.ASTRIDE&&!a.isInvisible(),"the thing on their chest");
                h.assertTrue(a.getY()>f.base(P).getY()+.3&&Math.abs(a.getZ()-(f.base(P).getZ()+room(f,p[0]).bed().getZ()+1.05))<.1,"astride the sleeper");})
            .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getBoolean("Saw"),"put out of the story"))
            .thenExecute(()->{var own=f.own(p[0],P);
                h.assertTrue(!own.getBoolean("Ready")&&own.getInt("Fed")==0&&own.getInt("Night")==0&&own.getInt("Milk")==OffSeason.FULL,"put out, and the stay begun again");
                h.assertTrue(!p[0].isSleeping()&&p[0].getMaxHealth()==20,"up again, the weight off them");
                h.assertTrue(OffSeason.figure(f.level(P),f.base(P),GuestSite.ROOMS.get(0))==null,"it is gone from the room");}));
    }

    /** The whistle out of the drawer and into the sea: the next quiet night ends it, and the bill is on the hall table. */
    @GameTest(template="empty",batch="off_season_whistle",timeoutTicks=2000)
    public static void theWhistleThrownIntoTheSeaEndsIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_throw",P);var r=room(f,p[0]);
                f.click(p[0],P,r.dresser());h.assertTrue(p[0].getInventory().contains(new ItemStack(OffSeasonRegistry.WHISTLE.get()))&&stage(f,r.dresser())==1,"the whistle from the drawer");
                f.click(p[0],P,r.dresser());h.assertTrue(p[0].getInventory().countItem(OffSeasonRegistry.WHISTLE.get())==1,"only one");
                var inv=p[0].getInventory();int slot=inv.findSlotMatchingItem(new ItemStack(OffSeasonRegistry.WHISTLE.get()));var w=inv.getItem(slot);inv.setItem(slot,ItemStack.EMPTY);p[0].setItemInHand(InteractionHand.MAIN_HAND,w);
                f.click(p[0],P,r.window().get(1));
                h.assertTrue(f.own(p[0],P).getBoolean("Thrown")&&p[0].getMainHandItem().isEmpty(),"out of the window");
                OffSeason.edit(p[0],o->o.putInt("Milk",OffSeason.EMPTY));toBed(h,f,p[0]);}).thenIdle(NIGHT)
            .thenExecute(()->{var own=f.own(p[0],P);
                h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(OffSeasonTexts.THREW)&&own.getInt("Fed")==0,"threw it into the sea: "+own.getString("Outcome"));
                h.assertTrue(stage(f,GuestSite.ENDING)==2,"the bill on the hall table");
                var account=text(LiteraryTexts.ending("off_throw",P,own));h.assertTrue(account.contains("sea"),"the account: "+account);}));
    }

    /** Blown in the house, it is called: it sits on the spare bed until looked at, and that night it feeds whatever is on the nightstand. */
    @GameTest(template="empty",batch="off_season_called",timeoutTicks=2000)
    public static void blowingTheWhistleCallsIt(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_called",P);var r=room(f,p[0]);f.at(p[0],P,r.doorway().getX()+.5,0,r.doorway().getZ()-1.5);
                p[0].setYRot(0);p[0].setXRot(0);OffSeason.blow(p[0]);
                h.assertTrue(f.own(p[0],P).getBoolean("Called")&&f.own(p[0],P).getBoolean("Blew"),"called");}).thenIdle(3)
            .thenExecute(()->{var a=OffSeason.figure(f.level(P),f.base(P),room(f,p[0]));h.assertTrue(a!=null&&a.gesture()==OffSeason.PERCH,"on the edge of the spare bed");
                f.look(p[0],a.blockPosition().above());}).thenIdle(20)
            .thenExecute(()->{h.assertTrue(f.own(p[0],P).getBoolean("CalledSeen")&&OffSeason.figure(f.level(P),f.base(P),room(f,p[0]))==null,"looked at, nobody there");
                h.assertTrue(f.own(p[0],P).getInt("Milk")==OffSeason.FULL,"the milk still there");toBed(h,f,p[0]);}).thenIdle(NIGHT)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getInt("Fed")==1&&!own.getBoolean("MilkSaved")&&!own.getBoolean("Called"),"it fed, the milk no use, and the call spent");}));
    }

    /** The spare bed stripped: a quiet night; made up again while the reader is out of the room, or in the dark if they never left. */
    @GameTest(template="empty",batch="off_season_bare",timeoutTicks=3000)
    public static void theSpareBedStrippedAndMadeAgain(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_bare",P);var r=room(f,p[0]);OffSeason.edit(p[0],o->o.putInt("Milk",OffSeason.EMPTY));
                f.click(p[0],P,r.spare());h.assertTrue(f.own(p[0],P).getBoolean("Stripped")&&stage(f,r.spare())==2&&stage(f,r.spareFoot())==3,"bare ticking");
                toBed(h,f,p[0]);}).thenIdle(NIGHT)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getInt("Fed")==0&&own.getBoolean("StrippedNight")&&own.getBoolean("Remake"),"a quiet night: "+own);
                corridor(f,p[0]);}).thenIdle(OffSeason.REMAKE+10)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(!own.getBoolean("Stripped")&&stage(f,room(f,p[0]).spare())==0,"made up again behind them");
                f.click(p[0],P,room(f,p[0]).spare());OffSeason.edit(p[0],o->o.putBoolean("Remake",true));toBed(h,f,p[0]);}).thenIdle(NIGHT)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getInt("Fed")==1,"never out of the room: made up in the dark, and it fed");}));
    }

    /** Two readers, a room each; one shakes the other out of the view from above, and the sleeper is spared. */
    @GameTest(template="empty",batch="off_season_two",timeoutTicks=3000)
    public static void oneReaderShakesTheOtherAwake(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null,null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_sleeper",P);p[1]=f.player("off_friend",P);
                h.assertTrue(room(f,p[0]).n()!=room(f,p[1]).n(),"a room each");
                OffSeason.edit(p[0],o->{o.putInt("Milk",OffSeason.EMPTY);o.putInt("Fed",1);});toBed(h,f,p[0]);
                h.assertFalse(OffSeason.shake(p[0],p[1]),"nobody to wake in the other room");}).thenIdle(OffSeason.DECIDE+10)
            .thenExecute(()->{h.assertTrue(OffSeason.watching(f.own(p[0],P)),"watching from above");
                h.assertTrue(OffSeason.shake(p[1],p[0]),"shaken");}).thenIdle(3)
            .thenExecute(()->{var own=f.own(p[0],P);
                h.assertTrue(!own.getBoolean("Saw")&&!OffSeason.watching(own)&&!p[0].isSleeping()&&own.getInt("Fed")==1,"spared, and awake in their room");
                h.assertTrue(own.getString("WokenBy").equals("off_friend")&&f.own(p[1],P).getString("Woke").equals("off_sleeper"),"each remembers it");
                h.assertTrue(OffSeason.figure(f.level(P),f.base(P),room(f,p[0]))==null,"it is gone");}));
    }

    /** Three nights however they go: on the third morning the season is out, and the bill is left. */
    @GameTest(template="empty",batch="off_season_season",timeoutTicks=4000)
    public static void theThirdMorningEndsTheStay(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        built(h,f,s->s.thenExecute(()->{p[0]=f.player("off_season",P);OffSeason.edit(p[0],o->o.putInt("Night",2));toBed(h,f,p[0]);}).thenIdle(NIGHT)
            .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals(OffSeasonTexts.NEVER),"never let it feed: "+own.getString("Outcome"));
                h.assertTrue(stage(f,GuestSite.ENDING)==2,"the bill");
                h.assertFalse(OffSeason.lieDown(p[0],f.base(P),room(f,p[0]),own),"no more nights");}));
    }
}
