package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.794, Until Evening, the camp, part 5, Task 6: the other camps eat. On day 17 Gannett's crowd cut Ada in their corner and eat of
 * her, all but one; that night Corliss come out of the staff door for Gannett's crowd; and on day 19 the last of them is on the break
 * room's table, with meat on the grill.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningTheirsTests {
    private UntilEveningTheirsTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_theirs_ada") public static void ada(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_theirs_refuse") public static void refuse(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_theirs_night") public static void night(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_theirs_last") public static void last(ServerLevel l){UntilEveningTests.close();}

    /** Ada's corner, from the base: where she lies. */
    static final BlockPos CORNER=BlockPos.containing(LowryScenes.restOf(LowryPeople.ADA).at());

    /** Day 17 past the cutting's hour, nobody looking: Ada is cut where she lies, and there is blood in the corner. */
    @GameTest(template="empty",batch="until_evening_theirs_ada",timeoutTicks=4000)
    public static void adaCutOnDay17(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"theirsada")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,LowryLetter.ON);UntilEveningCarryTests.allStrong(b);UntilEveningSceneTests.facingTheBayDoor(f,c[0]);
                h.assertFalse(LowryMeal.adaCut(b),"not yet");
                UntilEvening.skip(l,b,LowryGannett.ADA_CUT_AT);})
            .thenWaitUntil(()->h.assertTrue(LowryMeal.adaCut(f.base(P)),"Ada cut"))
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryBlock.is(l.getBlockState(b.offset(CORNER)),LowryBlock.Kind.BLOOD),"blood in the corner");
                var spot=LowryPeople.spot(UntilEvening.people(b),LowryPeople.ADA);
                h.assertTrue(spot!=null&&spot.gesture()==LowryPeople.CUT,"she lies cut: "+spot);})
            .thenSucceed();
    }

    /** Watched: Gannett's crowd eat of her in their seats, and one will not. */
    @GameTest(template="empty",batch="until_evening_theirs_refuse",timeoutTicks=5000)
    public static void oneWillNotEat(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var ate=new boolean[1];
        UntilEveningPeopleTests.inside(h,f,c,"theirsrefuse")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,LowryLetter.ON);UntilEveningCarryTests.allStrong(b);
                UntilEvening.skip(l,b,LowryCarry.ADA_CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.moved(f.base(P),LowryPeople.ADA),"in her corner"))
            .thenExecute(()->{var b=f.base(P);
                // Standing behind Gannett's rows, looking along them toward the corner.
                UntilEveningStaffTests.at(f,c[0],-9.5,-158.5);
                UntilEvening.skip(l,b,LowryGannett.ADA_CUT_AT-UntilEvening.dayTime(b)+1);})
            .thenWaitUntil(()->{var b=f.base(P);
                var cc=LowryPeople.find(l,b,LowryPeople.GANNETT_C);if(cc!=null&&cc.gesture()==LowryPeople.EAT)ate[0]=true;
                var a=LowryPeople.find(l,b,LowryPeople.GANNETT_A);
                h.assertTrue(a!=null&&a.saidWithin(LowryTexts.ADA_NOT_EAT,40),"the one who will not says so");})
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryMeal.adaCut(b),"Ada cut");h.assertTrue(ate[0],"the man who cut her seen eating");
                var a=LowryPeople.find(l,b,LowryPeople.GANNETT_A);h.assertTrue(a!=null&&a.gesture()!=LowryPeople.EAT,"not eating");})
            .thenSucceed();
    }

    /** A watcher on the night of day 17: Cope and Dena come for Gannett's crowd; the one who will not go is killed at his chair, and the
     * other two are walked through the staff door. */
    @GameTest(template="empty",batch="until_evening_theirs_night",timeoutTicks=6000)
    public static void corlissComeForGannett(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"theirsnight")
            .thenExecute(()->{UntilEveningWatchTests.evening(f,LowryLetter.ON);UntilEveningCarryTests.allStrong(f.base(P));})
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];LowryHunger.gauge(p,16);
                h.assertTrue(UntilEveningWatchTests.use(f,p,UntilEveningWatchTests.endChair(f))&&LowryWatch.watching(f.base(P),p.getUUID()),"on watch");})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.night(f.base(P)),"the night"))
            .thenWaitUntil(()->{var b=f.base(P);h.assertTrue(UntilEvening.night(b),"still night");
                h.assertTrue(LowryDeaths.gone(b,LowryPeople.GANNETT_D),"the one who would not go");})
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.GANNETT_D)==LowryDeaths.KILLED,"killed");
                var spot=LowryPeople.spot(UntilEvening.people(b),LowryPeople.GANNETT_D);
                h.assertTrue(spot!=null&&spot.gesture()==LowryPeople.FLOOR,"on the floor at his chair: "+spot);
                h.assertFalse(LowryDeaths.gone(b,LowryPeople.GANNETT_C),"the others not yet gone");})
            .thenWaitUntil(()->{var b=f.base(P);h.assertTrue(UntilEvening.night(b),"still night");
                for(int w:new int[]{LowryPeople.GANNETT_A,LowryPeople.GANNETT_C})
                    h.assertTrue(LowryDeaths.gone(b,w)&&LowryDeaths.cause(b,w)==LowryDeaths.TAKEN,"taken through the door: "+w);})
            .thenWaitUntil(()->h.assertFalse(LowryGannett.underWay(f.base(P)),"Cope and Dena back behind the door"))
            .thenSucceed();
    }

    /** Day 19 behind the staff door: the last of Gannett's crowd cut on the table, Dena at it, and meat on the grill. */
    @GameTest(template="empty",batch="until_evening_theirs_last",timeoutTicks=4000)
    public static void day19BreakRoom(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningLastTests.onNineteen(h,f,c,"theirslast")
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.GANNETT_D)==LowryDeaths.KILLED,"killed, not taken");
                for(var at:new BlockPos[]{LowrySite.TABLE,LowrySite.TABLE.east()})h.assertTrue(LowryBlock.is(l.getBlockState(b.offset(at)),LowryBlock.Kind.KIOSK_COUNTER),"the table");
                h.assertTrue(UntilEveningLastTests.stage(f,LowrySite.GRILL)==1,"meat on the grill");
                // Looking away, so that they are set where day 19 has them.
                UntilEveningSceneTests.facingTheBayDoor(f,c[0]);})
            .thenWaitUntil(()->{var b=f.base(P);
                var d=LowryPeople.find(l,b,LowryPeople.GANNETT_D);
                h.assertTrue(d!=null&&d.gesture()==LowryPeople.CUT,"his body cut");
                var top=net.minecraft.world.phys.Vec3.atBottomCenterOf(b.offset(LowrySite.TABLE)).add(.5,1,0);
                h.assertTrue(d.position().distanceTo(top)<.6,"on the table: "+d.position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(b)));
                var dena=LowryPeople.find(l,b,LowryPeople.DENA);
                h.assertTrue(dena!=null&&dena.gesture()==LowryPeople.COOK&&dena.position().distanceTo(top)<1.8,"Dena at the table");})
            .thenSucceed();
    }
}
