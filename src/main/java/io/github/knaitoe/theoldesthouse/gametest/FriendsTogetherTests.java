package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.830: five stories written to be played with friends. Their own pages say that whoever comes in together shares one place, and what each of them can do there for
 * the others; the House's door had given every reader a place of their own, so that nobody ever met there. Four go into one place now, a fifth into another, and whoever
 * steps out finds their way back to their friends.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_together") @PrefixGameTestTemplate(false)
public final class FriendsTogetherTests {
    private FriendsTogetherTests(){}
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);SceneInstances.clear();SceneInstances.fixtureCap(1);return active;}
    private static void close(){if(active!=null){active.close();active=null;}SceneInstances.fixtureCap(null);SceneInstances.clear();}
    private static String name(ServerPlayer p){return p.getGameProfile().getName();}

    /** In at the story's door, as the door itself brings a reader; the copy it opened onto, or -1 where it did not open. */
    static int comeIn(LiteraryTests.Fixture f,ServerPlayer p,LabyrinthPlace place){
        var in=SceneInstances.enter(p,place);if(in.door()==null)return -1;var b=SceneInstances.base(p.server,place,in.copy());
        p.stopRiding();p.teleportTo(f.level(place),b.getX()+.5,b.getY(),b.getZ()-3,180,0);p.hasChangedDimension();p.setNoGravity(true);p.setDeltaMovement(Vec3.ZERO);
        f.data().visit(p.getUUID(),place);LabyrinthDoors.scenesArrived(p,place,in.door());return in.copy();
    }
    /** So many go into one place, one more into another; one of them who has gone back out to the House comes back to the others. */
    private static void share(GameTestHelper h,LabyrinthPlace place,int party){
        var f=fixture(h);var l=f.level(place);f.chunks.hold(l,IndianLakeRooms.bounds(f.base(place),place));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),place+": its ground is loaded"))
            .thenExecute(()->{
                h.assertTrue(LabyrinthBuilder.buildOne(h.getLevel().getServer(),place),place+": the House builds it");f.built.add(place);
                for(int i=0;i<=party;i++)f.players.add(NativeTestPlayers.survival(h,"friend"+i));
                var into=new ArrayList<Integer>();for(int i=0;i<party;i++)into.add(comeIn(f,f.players.get(i),place));
                h.assertTrue(into.stream().allMatch(k->k==0),place+": "+party+" who come in together are in one place; they were sent to "+into);
                var more=SceneInstances.enter(f.players.get(party),place);h.assertTrue(more.copy()!=0,place+": one more goes to another place: "+more);
                f.leave(f.players.get(1));
            })
            .thenIdle(5)
            .thenExecute(()->h.assertTrue(comeIn(f,f.players.get(1),place)==0,place+": one of them who stepped out comes back to the others"))
            .thenSucceed();
    }
    @GameTest(template="empty",batch="friends_pool0830",timeoutTicks=2400) public static void fourCloseOnePoolTogether(GameTestHelper h){share(h,LabyrinthPlace.LAST_SWIMMER,4);}
    @AfterBatch(batch="friends_pool0830") public static void poolDone(ServerLevel l){close();}
    /** One of the four who goes out for a moment is still one of them: nobody else is given their place at the strap. */
    @GameTest(template="empty",batch="friends_place0830",timeoutTicks=2400) public static void whoeverStepsOutOfThePoolHasTheirPlaceKept(GameTestHelper h){
        var place=LabyrinthPlace.LAST_SWIMMER;var f=fixture(h);var l=f.level(place);var server=h.getLevel().getServer();f.chunks.hold(l,IndianLakeRooms.bounds(f.base(place),place));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"its ground is loaded"))
            .thenExecute(()->{h.assertTrue(LabyrinthBuilder.buildOne(server,place),"the House builds it");f.built.add(place);for(int i=0;i<5;i++)f.players.add(NativeTestPlayers.survival(h,"place"+i));
                for(int i=0;i<4;i++){var p=f.players.get(i);h.assertTrue(comeIn(f,p,place)==0,"four go in together");var b=f.base(place);p.moveTo(b.getX()+.5,b.getY(),b.getZ()-10.5,180,0);}})
            .thenWaitUntil(()->h.assertTrue(LastSwimmer.tick(f.base(place))>5,"the pool is closing"))
            .thenExecute(()->f.leave(f.players.get(1))).thenIdle(10)
            .thenExecute(()->{h.assertTrue(SceneInstances.enter(f.players.get(4),place).copy()!=0,"nobody is given the place of one who has only stepped out");
                h.assertTrue(comeIn(f,f.players.get(1),place)==0,"and they come back to it");}).thenIdle(1)
            .thenSucceed();
    }
    @AfterBatch(batch="friends_place0830") public static void placeDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="friends_tower0830",timeoutTicks=2400) public static void fourKeepOneWatchTogether(GameTestHelper h){share(h,LabyrinthPlace.WHISTLERS,4);}
    @AfterBatch(batch="friends_tower0830") public static void towerDone(ServerLevel l){close();}
    /** A night that has been kept to its end, or lost with the glass, is over until the tower stands empty: whoever comes then is given a watch of their own, and not the end of somebody else's. */
    @GameTest(template="empty",batch="friends_watch0830",timeoutTicks=2400) public static void aWatchThatIsOverTakesNobodyNew(GameTestHelper h){
        var place=LabyrinthPlace.WHISTLERS;var f=fixture(h);var l=f.level(place);var server=h.getLevel().getServer();f.chunks.hold(l,IndianLakeRooms.bounds(f.base(place),place));
        java.util.function.BiConsumer<Integer,Boolean> night=(step,over)->{var t=LookoutNight.tower(server,f.base(place));t.putInt("Step",step);t.putBoolean("Over",over);f.data().setStateEntry(LookoutNight.STATE,Long.toString(f.base(place).asLong()),t);};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"its ground is loaded"))
            .thenExecute(()->{h.assertTrue(LabyrinthBuilder.buildOne(server,place),"the House builds it");f.built.add(place);for(int i=0;i<4;i++)f.players.add(NativeTestPlayers.survival(h,"watch"+i));
                h.assertTrue(comeIn(f,f.players.get(0),place)==0,"somebody goes up to keep their first night");})
            .thenWaitUntil(()->h.assertTrue(LookoutNight.tower(server,f.base(place)).getInt("Night")==1,"it is their first"))
            .thenExecute(()->{
                night.accept(3,false);h.assertTrue(comeIn(f,f.players.get(1),place)==0,"a friend who comes in the middle of it keeps it with them");
                night.accept(3,true);h.assertTrue(SceneInstances.enter(f.players.get(2),place).copy()!=0,"one who comes when the glass has gone is given another tower");
                night.accept(10,false);h.assertTrue(SceneInstances.enter(f.players.get(3),place).copy()!=0,"and one who comes when it has been kept to its end too");
                f.leave(f.players.get(0));f.leave(f.players.get(1));})
            .thenWaitUntil(()->h.assertTrue(LookoutNight.tower(server,f.base(place)).getInt("Night")==0,"when everyone has left it the tower is set for the next night"))
            .thenExecute(()->h.assertTrue(comeIn(f,f.players.get(1),place)==0,"and is there for whoever comes")).thenIdle(1)
            .thenSucceed();
    }
    @AfterBatch(batch="friends_watch0830") public static void watchDone(ServerLevel l){close();}
    /** A friend at the door had been shown the way open behind whoever went through, and came out in another copy of the story, with nobody in it. */
    @GameTest(template="empty",batch="friends_door0830",timeoutTicks=2400) public static void nobodyIsShownTheWayIntoAStoryThatIsOver(GameTestHelper h){
        var place=LabyrinthPlace.WHISTLERS;var hall=LabyrinthPlace.STRAIGHT_HALL;var f=fixture(h);var server=h.getLevel().getServer();
        f.chunks.hold(f.level(place),IndianLakeRooms.bounds(f.base(place),place));f.chunks.hold(f.level(hall),IndianLakeRooms.bounds(f.base(hall),hall));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"their ground is loaded"))
            .thenExecute(()->{h.assertTrue(LabyrinthBuilder.buildOne(server,place),"the House builds it");f.built.add(place);LabyrinthHalls.build(f.in,f.base(hall),hall);LabyrinthBuilder.registerDoors(f.data(),hall,f.base(hall));f.built.add(hall);
                for(int i=0;i<2;i++)f.players.add(NativeTestPlayers.survival(h,"door"+i));h.assertTrue(comeIn(f,f.players.get(0),place)==0,"somebody goes up to keep their first night");})
            .thenWaitUntil(()->h.assertTrue(LookoutNight.tower(server,f.base(place)).getInt("Night")==1,"it is their first"))
            .thenExecute(()->{
                var lead=f.players.get(0);var friend=f.players.get(1);var far=f.data().door(hall.id()+"/far");var front=far.lower.relative(far.facing);
                friend.teleportTo(f.in,front.getX()+.5,front.getY(),front.getZ()+.5,180,0);friend.hasChangedDimension();
                GroupCrossings.forget();GroupCrossings.crossed(lead,far,place);
                var open=GroupCrossings.cue(friend);h.assertTrue(open!=null&&open.contains("still open"),"while it goes on the way is open behind them: "+open);
                var t=LookoutNight.tower(server,f.base(place));t.putInt("Step",3);t.putBoolean("Over",true);f.data().setStateEntry(LookoutNight.STATE,Long.toString(f.base(place).asLong()),t);
                var over=GroupCrossings.cue(friend);h.assertTrue(over!=null&&!over.contains("still open")&&over.contains("too late")&&over.contains("door0"),"when the glass has gone it is too late to follow them: "+over);
                GroupCrossings.before(friend,far);h.assertTrue(GroupCrossings.owed(friend.getUUID()).stream().anyMatch(s->s.contains("too late")),"and coming through after, they are told why their door leads elsewhere: "+GroupCrossings.owed(friend.getUUID()));
                GroupCrossings.forget();})
            .thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="friends_door0830") public static void doorDone(ServerLevel l){GroupCrossings.forget();close();}
    @GameTest(template="empty",batch="friends_trail0830",timeoutTicks=2400) public static void fourWalkOneTrailTogether(GameTestHelper h){share(h,LabyrinthPlace.POLAROID_TRAIL,4);}
    @AfterBatch(batch="friends_trail0830") public static void trailDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="friends_shop0830",timeoutTicks=2400) public static void fourAreInOneShopTogether(GameTestHelper h){share(h,LabyrinthPlace.WORK_PRINT,4);}
    @AfterBatch(batch="friends_shop0830") public static void shopDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="friends_ledger0830",timeoutTicks=2400) public static void fourClimbOneStairTogether(GameTestHelper h){share(h,LabyrinthPlace.WINCHESTER,4);}
    @AfterBatch(batch="friends_ledger0830") public static void ledgerDone(ServerLevel l){close();}
}
