package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.794, Until Evening, the camp, part 5 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-5.md): a living one. At stage
 * 4, toward evening, the camp settles on one of its own: the thief caught today, else the failing one the rest think least of; never the
 * boy, Benny, or Walt before his night. Asked, one who gives leave is held still; one who refuses is held down by two and killed by a
 * third with a slat. A stand by a reader the camp thinks well of stops it. On day 19 with Ro gone, Rudd takes the strongest left.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningPickTests {
    private UntilEveningPickTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_pick_disliked") public static void dislikedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_pick_thief") public static void thiefAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_pick_never") public static void neverAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_pick_below") public static void belowAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_pick_held") public static void heldAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_pick_pinned") public static void pinnedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_pick_stand") public static void standAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_pick_boy") public static void boyAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_pick_nineteen") public static void nineteenAfter(ServerLevel l){UntilEveningTests.close();}

    /** Day 14 (from day 10 by its dawn), the six fed and warm, the stage set; {@code failing} of them failing. */
    static GameTestSequence day14(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix,int stage,int... failing){
        var l=f.level(P);
        return UntilEveningStealTests.day10(h,f,c,prefix,2)
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(l,b);UntilEveningCarryTests.allStrong(b);LowryRation.done(b);
                h.assertTrue(UntilEvening.day(b)==5,"day 14: "+UntilEvening.day(b));LowryHours.stage(b,stage);
                for(int w:failing)UntilEveningCarryTests.strong(b,w,2);});
    }
    static int gesture(LiteraryTests.Fixture f,int who){return UntilEveningSceneTests.gesture(f.level(P),f.base(P),who);}

    /** Odile and Ro failing, and the rest think less of Ro: Ro is settled on, and unseen, killed. */
    @GameTest(template="empty",batch="until_evening_pick_disliked",timeoutTicks=4000)
    public static void theMostDislikedFailing(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day14(h,f,c,"pickdisliked",4,LowryPeople.ODILE,LowryPeople.RO)
            .thenExecute(()->{var b=f.base(P);for(int w=0;w<6;w++)LowryPick.think(b,w,LowryPeople.RO,-5);
                UntilEveningSceneTests.facingTheBayDoor(f,c[0]);LowryPick.now(b);})
            .thenWaitUntil(()->h.assertTrue(LowryPick.picked(f.base(P))==LowryPeople.RO,"Ro settled on: "+LowryPick.picked(f.base(P))))
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.RO),"Ro dead"))
            .thenExecute(()->h.assertTrue(LowryDeaths.cause(f.base(P),LowryPeople.RO)==LowryDeaths.KILLED,"killed: "+LowryDeaths.cause(f.base(P),LowryPeople.RO)))
            .thenSucceed();
    }

    /** Mrs. Tran caught stealing today, Ro failing: the thief first. */
    @GameTest(template="empty",batch="until_evening_pick_thief",timeoutTicks=4000)
    public static void theThiefFirst(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day14(h,f,c,"pickthief",4,LowryPeople.RO)
            .thenExecute(()->{var b=f.base(P);LowryPick.caught(b,LowryPeople.TRAN);UntilEveningSceneTests.facingTheBayDoor(f,c[0]);LowryPick.now(b);})
            .thenWaitUntil(()->h.assertTrue(LowryPick.picked(f.base(P))==LowryPeople.TRAN,"the thief: "+LowryPick.picked(f.base(P))))
            .thenSucceed();
    }

    /** Only the boy and Benny failing: nobody. */
    @GameTest(template="empty",batch="until_evening_pick_never",timeoutTicks=3000)
    public static void neverTheBoyNorBenny(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day14(h,f,c,"picknever",4,LowryPeople.DANIEL,LowryPeople.BENNY)
            .thenExecute(()->LowryPick.now(f.base(P)))
            .thenIdle(40)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryPick.picked(b)==-1,"nobody: "+LowryPick.picked(b));h.assertTrue(LowryPick.settled(b),"the day's choice made");})
            .thenSucceed();
    }

    /** At stage 3, Ro failing: nobody. */
    @GameTest(template="empty",batch="until_evening_pick_below",timeoutTicks=3000)
    public static void noneBelowStageFour(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day14(h,f,c,"pickbelow",3,LowryPeople.RO)
            .thenExecute(()->LowryPick.now(f.base(P)))
            .thenIdle(40)
            .thenExecute(()->h.assertTrue(LowryPick.picked(f.base(P))==-1,"nobody below stage 4: "+LowryPick.picked(f.base(P))))
            .thenSucceed();
    }

    /** Odile failing, her leave given, watched: Ro holds her, no blow falls, and she dies. */
    @GameTest(template="empty",batch="until_evening_pick_held",timeoutTicks=4000)
    public static void heldWhenGiven(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int[] blows={0};
        day14(h,f,c,"pickheld",4,LowryPeople.ODILE)
            .thenExecute(()->{var b=f.base(P);LowryCarry.leave(b,LowryPeople.ODILE,LowryCarry.GIVEN);UntilEveningSceneTests.watching(f,c[0]);LowryPick.now(b);})
            .thenWaitUntil(()->h.assertTrue(gesture(f,LowryPeople.RO)==LowryPeople.PIN&&gesture(f,LowryPeople.ODILE)==LowryPeople.PINNED,"Ro holds her: "+gesture(f,LowryPeople.RO)))
            .thenExecute(()->blows[0]=LowryBeat.beating(f.base(P),0)[2])
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.ODILE),"she dies"))
            .thenExecute(()->{var b=f.base(P);h.assertTrue(blows[0]==0,"no blow");h.assertTrue(LowryDeaths.cause(b,LowryPeople.ODILE)==LowryDeaths.KILLED,"killed");})
            .thenSucceed();
    }

    /** Odile failing, her leave refused, watched: Ro and Mrs. Tran hold her down, Benny strikes with a slat, and she dies of the blows. */
    @GameTest(template="empty",batch="until_evening_pick_pinned",timeoutTicks=4000)
    public static void pinnedWhenRefused(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day14(h,f,c,"pickpinned",4,LowryPeople.ODILE)
            .thenExecute(()->{var b=f.base(P);LowryCarry.leave(b,LowryPeople.ODILE,LowryCarry.REFUSED);UntilEveningSceneTests.watching(f,c[0]);LowryPick.now(b);})
            .thenWaitUntil(()->h.assertTrue(gesture(f,LowryPeople.BENNY)==LowryPeople.SLAT,"Benny with the slat: "+gesture(f,LowryPeople.BENNY)))
            .thenExecute(()->{h.assertTrue(gesture(f,LowryPeople.RO)==LowryPeople.PIN&&gesture(f,LowryPeople.TRAN)==LowryPeople.PIN,"two hold her: "+gesture(f,LowryPeople.RO)+" "+gesture(f,LowryPeople.TRAN));
                h.assertTrue(gesture(f,LowryPeople.ODILE)==LowryPeople.PINNED,"held down");})
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.ODILE),"she dies"))
            .thenExecute(()->h.assertTrue(LowryDeaths.cause(f.base(P),LowryPeople.ODILE)==LowryDeaths.KILLED,"killed"))
            .thenSucceed();
    }

    /** The six think well of the reader; their hand on Benny as he strikes stops it: Ro lives, and nobody else is settled on that day. */
    @GameTest(template="empty",batch="until_evening_pick_stand",timeoutTicks=4000)
    public static void aStandStopsIt(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day14(h,f,c,"pickstand",4,LowryPeople.RO)
            .thenExecute(()->{var b=f.base(P);for(int w=0;w<6;w++)LowryRegard.set(b,c[0].getUUID(),w,6);UntilEveningSceneTests.watching(f,c[0]);LowryPick.now(b);})
            .thenWaitUntil(()->h.assertTrue(gesture(f,LowryPeople.BENNY)==LowryPeople.SLAT,"Benny with the slat"))
            .thenExecute(()->UntilEveningLeaveTests.ask(f,c[0],LowryPeople.BENNY))
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0,"over"))
            .thenExecute(()->{var b=f.base(P);h.assertFalse(LowryDeaths.gone(b,LowryPeople.RO),"Ro lives");
                UntilEveningCarryTests.strong(b,LowryPeople.ODILE,2);LowryPick.now(b);})
            .thenIdle(40)
            .thenExecute(()->h.assertTrue(LowryPick.picked(f.base(P))==LowryPeople.RO&&LowryBeat.beatings(f.base(P))==0,"nobody else that day"))
            .thenSucceed();
    }

    /** While the blows fall, the boy in his seat hides his face. */
    @GameTest(template="empty",batch="until_evening_pick_boy",timeoutTicks=4000)
    public static void theBoyHidesHisFace(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day14(h,f,c,"pickboy",4,LowryPeople.ODILE)
            .thenExecute(()->{var b=f.base(P);LowryCarry.leave(b,LowryPeople.ODILE,LowryCarry.REFUSED);UntilEveningSceneTests.watching(f,c[0]);LowryPick.now(b);})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))>0&&LowryBeat.beating(f.base(P),0)[2]>0,"a blow"))
            .thenIdle(25)
            .thenExecute(()->h.assertTrue(gesture(f,LowryPeople.DANIEL)==LowryPeople.SHIVER,"his face in his arms: "+gesture(f,LowryPeople.DANIEL)))
            .thenSucceed();
    }

    /** Day 19 with Ro dead: a reader stands for Lyle, and Rudd takes Mrs. Tran, the strongest left but Walt and Benny. */
    @GameTest(template="empty",batch="until_evening_pick_nineteen",timeoutTicks=6000)
    public static void day19WithoutRo(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningLastTests.onNineteen(h,f,c,"picknineteen")
            .thenExecute(()->{var b=f.base(P);LowryDeaths.fall(b,LowryPeople.RO,LowryDeaths.HUNGER);
                UntilEveningCarryTests.strong(b,LowryPeople.TRAN,18);UntilEveningCarryTests.strong(b,LowryPeople.ODILE,5);
                UntilEveningLastTests.byLyle(f,c[0],0);UntilEveningLastTests.nearlyRudd(f);})
            .thenWaitUntil(()->h.assertTrue(LowryLast.stand(f.base(P))==1,"a stand"))
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.TRAN),"Mrs. Tran gone"))
            .thenIdle(20)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryDeaths.cause(b,LowryPeople.TRAN)==LowryDeaths.TAKEN,"taken");
                h.assertFalse(LowryDeaths.gone(b,LowryPeople.LYLE),"Lyle left");})
            .thenSucceed();
    }
}
