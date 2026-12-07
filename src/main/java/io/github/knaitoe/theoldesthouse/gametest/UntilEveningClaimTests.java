package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.794, Until Evening, the camp, part 5 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-5.md): the dead without leave,
 * and Corliss's claim. At stage 4 a body that never gave its leave is argued over before it is first cut, and cut anyway; from day 14 a
 * body the six cannot carry between two is Corliss's, carried through the staff door by Cope and Dena, and never eaten by the six.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningClaimTests {
    private UntilEveningClaimTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_claim_argue") public static void argueAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_claim_noargue") public static void noArgueAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_claim_object") public static void objectAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_claim_corliss") public static void corlissAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_claim_carry") public static void carryAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_claim_before") public static void beforeAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_claim_stand") public static void standAfter(ServerLevel l){UntilEveningTests.close();}

    /** Day 10 at stage 4, Ro dead with his leave refused and lying in the back room, the morning's ration counted as set. */
    static GameTestSequence roInTheBackRoom(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        return UntilEveningStealTests.day10(h,f,c,prefix,4)
            .thenExecute(()->{var b=f.base(P);LowryRation.done(b);LowryDeaths.fall(b,LowryPeople.RO,LowryDeaths.HUNGER);
                LowryCarry.leave(b,LowryPeople.RO,LowryCarry.REFUSED);LowryScenes.lay(b,LowryPeople.RO,LowryScenes.WASHROOM);})
            .thenIdle(25);
    }
    /** Day 14 (from day 10 by its dawn, the staff door broken in), Odile dead in her seat; {@code weak} of the six failing, the rest fed. */
    static GameTestSequence odileOnDay14(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix,int... weak){
        var l=f.level(P);
        return UntilEveningStealTests.day10(h,f,c,prefix,2)
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(l,b);UntilEveningCarryTests.allStrong(b);
                h.assertTrue(UntilEvening.day(b)==5,"day 14: "+UntilEvening.day(b));
                LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);for(int w:weak)UntilEveningCarryTests.strong(b,w,2);});
    }
    static boolean inBreakRoom(ServerLevel l,BlockPos b,int who){
        var at=UntilEveningSceneTests.at(l,b,who);return at!=null&&LowrySite.BREAK_ROOM.isInside(BlockPos.containing(at));
    }

    /** At stage 4, Ro, who refused, is argued over by Odile before he is first cut; she thinks less of Benny for it; he is cut anyway. */
    @GameTest(template="empty",batch="until_evening_claim_argue",timeoutTicks=6000)
    public static void theyArgueFirst(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int[] before=new int[1];
        roInTheBackRoom(h,f,c,"claimargue")
            .thenExecute(()->{var b=f.base(P);before[0]=LowryBeat.among(b,LowryPeople.ODILE,LowryPeople.BENNY);
                h.assertTrue(LowryMeal.body(b)==LowryPeople.RO,"Ro, at stage 4: "+LowryMeal.body(b));LowryMeal.now(b);})
            .thenWaitUntil(()->h.assertFalse(LowryMeal.underWay(f.base(P)),"the meal over"))
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryMeal.argued(b,LowryPeople.RO),"argued over");
                int now=LowryBeat.among(b,LowryPeople.ODILE,LowryPeople.BENNY);
                h.assertTrue(now==Math.max(-10,before[0]+LowryMeal.OBJECTED),"Odile thinks less of Benny: "+before[0]+" to "+now);
                h.assertTrue(LowryScenes.wasCut(b,LowryPeople.RO),"cut anyway");})
            .thenSucceed();
    }

    /** With Odile and Mrs. Tran gone, nobody objects: the meal goes on without the argument. */
    @GameTest(template="empty",batch="until_evening_claim_noargue",timeoutTicks=6000)
    public static void noObjectorNoArgument(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        roInTheBackRoom(h,f,c,"claimnoargue")
            .thenExecute(()->{var b=f.base(P);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);LowryDeaths.fall(b,LowryPeople.TRAN,LowryDeaths.HUNGER);
                LowryMeal.now(b);})
            .thenWaitUntil(()->h.assertFalse(LowryMeal.underWay(f.base(P)),"the meal over"))
            .thenExecute(()->{var b=f.base(P);h.assertFalse(LowryMeal.argued(b,LowryPeople.RO),"no argument");h.assertTrue(LowryScenes.wasCut(b,LowryPeople.RO),"cut");})
            .thenSucceed();
    }

    /** A reader's hand on Benny while they argue objects too: own Objected, and Benny thinks less of them. */
    @GameTest(template="empty",batch="until_evening_claim_object",timeoutTicks=6000)
    public static void aReaderObjects(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int[] before=new int[1];
        roInTheBackRoom(h,f,c,"claimobject")
            .thenExecute(()->{var b=f.base(P);var benny=UntilEveningWatchTests.actor(f,LowryPeople.BENNY);
                UntilEveningWatchTests.lookAt(f,c[0],benny.position().subtract(b.getX(),b.getY(),b.getZ()));before[0]=LowryRegard.of(b,c[0].getUUID(),LowryPeople.BENNY);LowryMeal.now(b);})
            .thenWaitUntil(()->h.assertTrue(LowryMeal.beat(f.base(P))==LowryMeal.ARGUE,"they argue"))
            .thenExecute(()->{var b=f.base(P);var p=c[0];UntilEveningLeaveTests.ask(f,p,LowryPeople.BENNY);
                h.assertTrue(f.own(p,P).getInt("Objected")==1,"own Objected");
                int now=LowryRegard.of(b,p.getUUID(),LowryPeople.BENNY);
                h.assertTrue(now==Math.max(-10,before[0]+LowryMeal.OBJECTED),"Benny thinks less of them: "+before[0]+" to "+now);})
            .thenSucceed();
    }

    /** Day 14, only Benny able: Odile is Corliss's, carried to the break room, and never eaten by the six. */
    @GameTest(template="empty",batch="until_evening_claim_corliss",timeoutTicks=6000)
    public static void corlissClaim(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        odileOnDay14(h,f,c,"claimcorliss",LowryPeople.RO,LowryPeople.TRAN)
            .thenExecute(()->{var b=f.base(P);UntilEveningSceneTests.facingTheBayDoor(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(LowryCarry.claimed(f.base(P),LowryPeople.ODILE),"Corliss's"))
            .thenWaitUntil(()->h.assertTrue(inBreakRoom(l,f.base(P),LowryPeople.ODILE),"in the break room"))
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryScenes.lies(b,LowryPeople.ODILE)==LowryScenes.BREAK,"lies there");
                LowryHours.stage(b,4);h.assertTrue(LowryMeal.body(b)==-1,"not the six's to eat: "+LowryMeal.body(b));})
            .thenSucceed();
    }

    /** Day 14, Benny and Ro able: they carry Odile themselves, where the stage says. */
    @GameTest(template="empty",batch="until_evening_claim_carry",timeoutTicks=6000)
    public static void noClaimWhenTheyCanCarry(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);int[] where=new int[1];
        odileOnDay14(h,f,c,"claimcarry")
            .thenExecute(()->{var b=f.base(P);where[0]=LowryCarry.where(b,LowryPeople.ODILE);UntilEveningSceneTests.facingTheBayDoor(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.lies(f.base(P),LowryPeople.ODILE)==where[0],"where the stage says: "+LowryScenes.lies(f.base(P),LowryPeople.ODILE)))
            .thenExecute(()->h.assertFalse(LowryCarry.claimed(f.base(P),LowryPeople.ODILE),"not Corliss's"))
            .thenSucceed();
    }

    /** Day 10, only Benny able: no claim before day 14; he drags her himself. */
    @GameTest(template="empty",batch="until_evening_claim_before",timeoutTicks=6000)
    public static void noClaimBeforeDay14(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);int[] where=new int[1];
        UntilEveningCarryTests.day7(h,f,c,"claimbefore")
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.allStrong(b);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);UntilEvening.dawnNow(l,b);
                UntilEveningCarryTests.allStrong(b);UntilEveningCarryTests.strong(b,LowryPeople.RO,2);UntilEveningCarryTests.strong(b,LowryPeople.TRAN,2);
                h.assertTrue(UntilEvening.day(b)==4,"day 10");where[0]=LowryCarry.where(b,LowryPeople.ODILE);
                UntilEveningSceneTests.facingTheBayDoor(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.lies(f.base(P),LowryPeople.ODILE)==where[0],"where the stage says: "+LowryScenes.lies(f.base(P),LowryPeople.ODILE)))
            .thenExecute(()->h.assertFalse(LowryCarry.claimed(f.base(P),LowryPeople.ODILE),"no claim before day 14"))
            .thenSucceed();
    }

    /** A reader's hand on Cope as Corliss carry her: put down hard, own StoodCorliss, and she still reaches the break room. */
    @GameTest(template="empty",batch="until_evening_claim_stand",timeoutTicks=8000)
    public static void standingInTheirWay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        odileOnDay14(h,f,c,"claimstand",LowryPeople.RO,LowryPeople.TRAN)
            .thenExecute(()->{var b=f.base(P);UntilEveningSceneTests.watching(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->{var sc=UntilEveningCarryTests.sceneOf(f.base(P),LowryPeople.ODILE);h.assertTrue(sc.length>0&&sc[5]==LowryScenes.CARRY,"Corliss carrying her");})
            .thenExecute(()->{var p=c[0];LowryHunger.gauge(p,10);UntilEveningLeaveTests.ask(f,p,LowryPeople.COPE);
                h.assertTrue(f.own(p,P).getInt("StoodCorliss")==1,"own StoodCorliss: "+f.own(p,P).getInt("StoodCorliss"));
                h.assertTrue(LowryHunger.gauge(p)==10-LowryBeat.BEATEN_DOWN,"put down hard: "+LowryHunger.gauge(p));})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.lies(f.base(P),LowryPeople.ODILE)==LowryScenes.BREAK,"still to the break room"))
            .thenSucceed();
    }

    /** What a reader did in the camp is the stay's: a new ride forgets it (UntilEvening.forget). */
    @GameTest(template="empty",batch="until_evening_claim_forget",timeoutTicks=100)
    public static void aNewRideForgetsTheCamp(GameTestHelper h){
        for(var k:new String[]{"Joined","Robbed","CaughtDay","CoatGiven","Punished","SawTheft","Shoved","Stripped","AskedLeave","LeaveGiven","LeaveRefused",
                "AteOf","RefusedOf","Objected","StoodCorliss"})
            h.assertTrue(UntilEvening.stays(k),"forgotten on a new ride: "+k);
        h.succeed();
    }
}
