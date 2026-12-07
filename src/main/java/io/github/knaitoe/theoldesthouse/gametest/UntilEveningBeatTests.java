package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.793, Until Evening, the camp, part 4 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-4.md): a beating. Played out
 * where a reader can see it and otherwise done at once; down until the dawn, or dead where they fell; a stand that holds or fails, by
 * one reader or two together; a hand that joins in; never at once with a carry; finished by the night and by a stay brought back.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningBeatTests {
    private UntilEveningBeatTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_beat_watched") public static void watchedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_beat_join_once") public static void joinOnceAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_beat_unwatched") public static void unwatchedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_beat_dawn") public static void dawnAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_beat_kill") public static void killAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_beat_holds") public static void holdsAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_beat_fails") public static void failsAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_beat_two") public static void twoAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_beat_join") public static void joinAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_beat_carry") public static void carryAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_beat_night") public static void nightAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_beat_saved") public static void savedAfter(ServerLevel l){UntilEveningTests.close();}

    static final int[] BY={LowryPeople.BENNY,LowryPeople.TRAN};
    /** Day 7, the six in their seats, fed and warm, and the reader in the middle of the room looking at them. */
    static GameTestSequence watched(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        return UntilEveningCarryTests.day7(h,f,c,prefix).thenExecute(()->{UntilEveningCarryTests.allStrong(f.base(P));UntilEveningSceneTests.watching(f,c[0]);});
    }
    static Vec3 fell(BlockPos b,int who){return LowryBeat.fellAt(who).at().add(b.getX(),b.getY(),b.getZ());}
    static LiteraryActor actor(LiteraryTests.Fixture f,int who){return LowryPeople.find(f.level(P),f.base(P),who);}
    /** Whether the first beating's blows are falling, at least {@code n} of them. */
    static boolean falling(BlockPos b,int n){var v=LowryBeat.beating(b,0);return v.length>0&&v[1]==LowryBeat.BLOWING&&v[2]>=n;}
    static boolean inSeat(LiteraryTests.Fixture f,int who){return UntilEveningPeopleTests.placed(f,who);}

    /** Watched: Ro pulled down on the floor in front of his chair, Benny over him striking; when it is done Ro is left down and hurt, and
     * Benny is back in his seat. */
    @GameTest(template="empty",batch="until_evening_beat_watched",timeoutTicks=3000)
    public static void aBeatingWatched(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        watched(h,f,c,"beatwatched")
            .thenExecute(()->h.assertTrue(LowryBeat.beat(f.base(P),LowryPeople.RO,BY,false),"queued"))
            .thenWaitUntil(()->h.assertTrue(falling(f.base(P),1),"the blows falling"))
            .thenExecute(()->{var b=f.base(P);var ro=actor(f,LowryPeople.RO);var benny=actor(f,LowryPeople.BENNY);
                h.assertTrue(ro.gesture()==LowryPeople.DOWN&&ro.position().distanceTo(fell(b,LowryPeople.RO))<.3,"Ro down where he fell: "+ro.position().subtract(Vec3.atLowerCornerOf(b)));
                h.assertTrue(benny.gesture()==LowryPeople.STRIKE&&benny.position().distanceTo(fell(b,LowryPeople.RO))<2,"Benny over him, striking: "+benny.gesture());})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0,"done"))
            .thenWaitUntil(()->h.assertTrue(inSeat(f,LowryPeople.BENNY),"Benny back in his seat"))
            .thenExecute(()->{var b=f.base(P);var ro=actor(f,LowryPeople.RO);
                h.assertTrue(LowryBeat.downed(b,LowryPeople.RO),"Ro down");
                h.assertTrue(ro.gesture()==LowryPeople.DOWN&&ro.position().distanceTo(fell(b,LowryPeople.RO))<.3,"still where he fell");
                h.assertTrue(LowryBox.need(b,LowryPeople.RO)==18-LowryBeat.HURT,"and hurt: "+LowryBox.need(b,LowryPeople.RO));})
            .thenSucceed();
    }

    /** Unwatched, it is done at once. */
    @GameTest(template="empty",batch="until_evening_beat_unwatched",timeoutTicks=3000)
    public static void aBeatingUnwatched(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        watched(h,f,c,"beatunwatched")
            .thenExecute(()->{UntilEveningSceneTests.facingTheBayDoor(f,c[0]);h.assertTrue(LowryBeat.beat(f.base(P),LowryPeople.RO,BY,false),"queued");})
            .thenIdle(2)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBeat.beatings(b)==0,"done at once: "+LowryBeat.beatings(b));
                h.assertTrue(LowryBeat.downed(b,LowryPeople.RO),"Ro down");})
            .thenWaitUntil(()->{var ro=actor(f,LowryPeople.RO);h.assertTrue(ro.gesture()==LowryPeople.DOWN&&ro.position().distanceTo(fell(f.base(P),LowryPeople.RO))<.3,"where he fell, once nobody looks");})
            .thenSucceed();
    }

    /** The downed are up again at the dawn. */
    @GameTest(template="empty",batch="until_evening_beat_dawn",timeoutTicks=3000)
    public static void downUntilTheDawn(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        watched(h,f,c,"beatdawn")
            .thenExecute(()->{UntilEveningSceneTests.facingTheBayDoor(f,c[0]);LowryBeat.beat(f.base(P),LowryPeople.RO,BY,false);})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.downed(f.base(P),LowryPeople.RO),"down"))
            .thenExecute(()->{UntilEvening.dawnNow(l,f.base(P));UntilEveningCarryTests.allStrong(f.base(P));h.assertFalse(LowryBeat.downed(f.base(P),LowryPeople.RO),"up at the dawn");})
            .thenWaitUntil(()->h.assertTrue(inSeat(f,LowryPeople.RO),"in his seat"))
            .thenSucceed();
    }

    /** A killing: Ro weak, beaten to death; he lies where he fell, and the next morning he is carried from there. */
    @GameTest(template="empty",batch="until_evening_beat_kill",timeoutTicks=5000)
    public static void aKillingBeating(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        watched(h,f,c,"beatkill")
            .thenExecute(()->{var b=f.base(P);UntilEveningSceneTests.facingTheBayDoor(f,c[0]);UntilEveningCarryTests.strong(b,LowryPeople.RO,4);
                h.assertTrue(LowryBeat.beat(b,LowryPeople.RO,BY,true),"queued");})
            .thenIdle(2)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryDeaths.gone(b,LowryPeople.RO)&&LowryDeaths.cause(b,LowryPeople.RO)==LowryDeaths.BEATEN,"beaten to death: "+LowryDeaths.cause(b,LowryPeople.RO));
                h.assertTrue(LowryBeat.fell(b,LowryPeople.RO),"where he fell");})
            .thenWaitUntil(()->{var ro=actor(f,LowryPeople.RO);h.assertTrue(ro.gesture()==LowryPeople.FLOOR&&ro.position().distanceTo(fell(f.base(P),LowryPeople.RO))<.3,"on the floor there: "+ro.gesture());})
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(l,b);UntilEveningCarryTests.allStrong(b);UntilEveningSceneTests.watching(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->{var v=UntilEveningCarryTests.sceneOf(f.base(P),LowryPeople.RO);h.assertTrue(v.length>0&&v[5]>=LowryScenes.LIFT,"lifted");})
            .thenExecute(()->{var a=UntilEveningSceneTests.at(l,f.base(P),LowryPeople.RO);
                h.assertTrue(a!=null&&Math.abs(a.x-LowryBeat.fellAt(LowryPeople.RO).at().x)<2.5,"from where he fell: "+a);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningCarryTests.out(l,f.base(P),LowryPeople.RO)||UntilEveningCarryTests.back(l,f.base(P),LowryPeople.RO),"carried"))
            .thenSucceed();
    }

    /** A stand by a reader the camp thinks well of holds: the blows stop, and Ro is not left down. */
    @GameTest(template="empty",batch="until_evening_beat_holds",timeoutTicks=3000)
    public static void aStandThatHolds(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var fallen=new int[1];
        watched(h,f,c,"beatholds")
            .thenExecute(()->{var b=f.base(P);for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)LowryRegard.set(b,c[0].getUUID(),w,6);LowryBeat.beat(b,LowryPeople.RO,BY,false);})
            .thenWaitUntil(()->h.assertTrue(falling(f.base(P),1),"the blows falling"))
            .thenExecute(()->{var b=f.base(P);UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.BENNY);fallen[0]=LowryBeat.beating(b,0)[2];
                h.assertTrue(LowryBeat.beating(b,0)[3]==1,"stopped");h.assertTrue(f.own(c[0],P).getInt("Stood")==1,"the stand kept");})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0,"done"))
            .thenExecute(()->{var b=f.base(P);h.assertFalse(LowryBeat.downed(b,LowryPeople.RO),"not left down");
                h.assertTrue(LowryBox.need(b,LowryPeople.RO)==(fallen[0]>0?18-LowryBeat.HURT:18),"hurt only by what fell: "+LowryBox.need(b,LowryPeople.RO));})
            .thenWaitUntil(()->h.assertTrue(inSeat(f,LowryPeople.RO),"Ro back in his seat"))
            .thenSucceed();
    }

    /** A stand by a reader the camp thinks nothing of fails: the reader is beaten down, and the beating goes on. */
    @GameTest(template="empty",batch="until_evening_beat_fails",timeoutTicks=3000)
    public static void aStandThatFails(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        watched(h,f,c,"beatfails")
            .thenExecute(()->{LowryHunger.gauge(c[0],10);LowryBeat.beat(f.base(P),LowryPeople.RO,BY,false);})
            .thenWaitUntil(()->h.assertTrue(falling(f.base(P),1),"the blows falling"))
            .thenExecute(()->{var b=f.base(P);UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.TRAN);
                h.assertTrue(LowryBeat.beating(b,0)[3]==0,"not stopped");
                h.assertTrue(LowryHunger.gauge(c[0])==10-LowryBeat.BEATEN_DOWN,"beaten down: "+LowryHunger.gauge(c[0]));
                h.assertTrue(f.own(c[0],P).getInt("Stood")==1,"the stand kept");})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.downed(f.base(P),LowryPeople.RO),"Ro left down all the same"))
            .thenSucceed();
    }

    /** Two readers, one thought 3 of and one 0: either alone fails; together they hold (3, and one for the other). */
    @GameTest(template="empty",batch="until_evening_beat_two",timeoutTicks=4000)
    public static void twoStandTogether(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var l=f.level(P);
        UntilEveningPeopleTests.insideAll(h,f,c,"beattwo")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),3))
            .thenWaitUntil(()->{for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)h.assertTrue(UntilEveningPeopleTests.placed(f,w),"in their seats: "+w);})
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.allStrong(b);UntilEveningSceneTests.watching(f,c[0]);UntilEveningSceneTests.watching(f,c[1]);
                for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)LowryRegard.set(b,c[0].getUUID(),w,3);
                h.assertFalse(LowryBeat.holds(b,BY,new java.util.UUID[]{c[0].getUUID()}),"3 alone fails");
                h.assertFalse(LowryBeat.holds(b,BY,new java.util.UUID[]{c[1].getUUID()}),"0 alone fails");
                h.assertTrue(LowryBeat.holds(b,BY,new java.util.UUID[]{c[0].getUUID(),c[1].getUUID()}),"together, 3 and one more");
                LowryHunger.gauge(c[0],10);LowryBeat.beat(b,LowryPeople.RO,BY,false);})
            .thenWaitUntil(()->h.assertTrue(falling(f.base(P),1),"the blows falling"))
            .thenExecute(()->{var b=f.base(P);UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.BENNY);
                h.assertTrue(LowryBeat.beating(b,0)[3]==0&&LowryHunger.gauge(c[0])==10-LowryBeat.BEATEN_DOWN,"the first alone is beaten down");
                UntilEveningPeopleTests.talkTo(f,c[1],LowryPeople.TRAN);
                h.assertTrue(LowryBeat.beating(b,0)[3]==1,"the second with them: stopped");})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0,"done"))
            .thenExecute(()->h.assertFalse(LowryBeat.downed(f.base(P),LowryPeople.RO),"not left down"))
            .thenSucceed();
    }

    /** A hand on Ro while the blows fall joins in: one more blow at once, and Ro thinks the less of the reader. */
    @GameTest(template="empty",batch="until_evening_beat_join",timeoutTicks=3000)
    public static void joining(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        watched(h,f,c,"beatjoin")
            .thenExecute(()->LowryBeat.beat(f.base(P),LowryPeople.RO,BY,false))
            .thenWaitUntil(()->h.assertTrue(falling(f.base(P),1),"the blows falling"))
            .thenExecute(()->{var b=f.base(P);int was=LowryBeat.beating(b,0)[2];int thought=LowryRegard.of(b,c[0].getUUID(),LowryPeople.RO);
                UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.RO);
                h.assertTrue(LowryBeat.beating(b,0)[2]==was+1,"one more blow: "+LowryBeat.beating(b,0)[2]);
                h.assertTrue(f.own(c[0],P).getInt("Joined")==1,"kept");
                h.assertTrue(LowryRegard.of(b,c[0].getUUID(),LowryPeople.RO)==thought-3,"Ro thinks less of them: "+LowryRegard.of(b,c[0].getUUID(),LowryPeople.RO));})
            .thenSucceed();
    }

    /** A beating does not begin while one of its strikers is carrying the dead, and begins after. */
    @GameTest(template="empty",batch="until_evening_beat_carry",timeoutTicks=5000)
    public static void aBeatingWaitsForACarry(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        watched(h,f,c,"beatcarry")
            .thenExecute(()->{var b=f.base(P);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);
                h.assertTrue(LowryScenes.carry(b,LowryPeople.ODILE,LowryPeople.TRAN,LowryPeople.BENNY,LowryScenes.OUT),"the carry");
                h.assertTrue(LowryBeat.beat(b,LowryPeople.RO,BY,false),"the beating");})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.started(f.base(P))==1,"the carry under way"))
            .thenExecute(()->h.assertTrue(LowryBeat.beating(f.base(P),0)[1]==-1,"the beating waits"))
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))==0,"the carry done"))
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0||LowryBeat.beating(f.base(P),0)[1]>=0,"then the beating begins"))
            .thenSucceed();
    }

    /** The night finishes a beating under way. */
    @GameTest(template="empty",batch="until_evening_beat_night",timeoutTicks=3000)
    public static void theNightFinishesABeating(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        watched(h,f,c,"beatnight")
            .thenExecute(()->LowryBeat.beat(f.base(P),LowryPeople.RO,BY,false))
            .thenWaitUntil(()->h.assertTrue(falling(f.base(P),1),"the blows falling"))
            .thenExecute(()->{var b=f.base(P);UntilEvening.nightNow(l,b);
                h.assertTrue(LowryBeat.beatings(b)==0,"finished");h.assertTrue(LowryBeat.downed(b,LowryPeople.RO),"Ro down");})
            .thenSucceed();
    }

    /** A stay let go mid-beating and brought back has its outcome at once. */
    @GameTest(template="empty",batch="until_evening_beat_saved",timeoutTicks=3000)
    public static void aBeatingSavedAndBack(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        watched(h,f,c,"beatsaved")
            .thenExecute(()->LowryBeat.beat(f.base(P),LowryPeople.RO,BY,false))
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beating(f.base(P),0)[1]>=0,"under way"))
            .thenExecute(()->{var b=f.base(P);UntilEvening.forget(l,b);
                var own=f.own(c[0],P);UntilEvening.arrive(c[0],b,own);LiteraryVignettes.save(f.data(),c[0].getUUID(),P,own);
                h.assertTrue(UntilEvening.running(b),"back");
                h.assertTrue(LowryBeat.beatings(b)==0,"no beating left: "+LowryBeat.beatings(b));h.assertTrue(LowryBeat.downed(b,LowryPeople.RO),"Ro down");})
            .thenSucceed();
    }

    /** 0.4.799, part 10: a reader's hands on one beating, more than once, are one joining in the account's record. */
    @GameTest(template="empty",batch="until_evening_beat_join_once",timeoutTicks=3000)
    public static void oneJoinOneEntry(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        watched(h,f,c,"beatjoinonce")
            .thenExecute(()->LowryBeat.beat(f.base(P),LowryPeople.RO,BY,false))
            .thenWaitUntil(()->h.assertTrue(falling(f.base(P),1),"the blows falling"))
            .thenExecute(()->{var b=f.base(P);UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.RO);UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.RO);
                var own=f.own(c[0],P);var stands=own.getList("Stands",net.minecraft.nbt.Tag.TAG_COMPOUND);
                h.assertTrue(own.getInt("Joined")>=1,"joined: "+own.getInt("Joined"));
                h.assertTrue(stands.size()==1&&stands.getCompound(0).getInt("Did")==1&&stands.getCompound(0).getString("Who").equals("Ro")
                    &&stands.getCompound(0).getInt("Day")==UntilEvening.BOARD[UntilEvening.day(b)],"one entry: "+stands);})
            .thenSucceed();
    }
}
