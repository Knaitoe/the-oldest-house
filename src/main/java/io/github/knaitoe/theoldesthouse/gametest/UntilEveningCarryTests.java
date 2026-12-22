package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.791, Until Evening, the camp, part 3 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-3.md): the dead carried. Leave,
 * where a body goes and who carries it; the morning carry; the other camps' dead as the script has them.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningCarryTests {
    private UntilEveningCarryTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_carry_strongest") public static void strongest(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_mother") public static void mother(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_walt_leave") public static void waltLeave(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_morning") public static void morningAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_day") public static void dayAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_stage_four") public static void stageFourAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_boy") public static void boyAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_drag") public static void dragAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_nobody") public static void nobodyAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_two") public static void twoAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_falling") public static void fallingAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_night") public static void nightAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_walt") public static void waltAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_ruth") public static void ruthAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_ruth_unwatched") public static void ruthUnwatchedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_places") public static void placesAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_old") public static void oldAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_gil") public static void gilAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_ada") public static void adaAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_ada_night") public static void adaNightAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_beaten_down") public static void beatenDownAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_carry_gannett_down") public static void gannettDownAfter(ServerLevel l){UntilEveningTests.close();}

    /** Day 7, the six in their seats. */
    static GameTestSequence day7(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        var l=f.level(P);
        return UntilEveningPeopleTests.inside(h,f,c,prefix)
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),3))
            .thenWaitUntil(()->{for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)h.assertTrue(UntilEveningPeopleTests.placed(f,w),"in their seats: "+w);});
    }
    /** Food and warmth for each of the six set at once. */
    static void strong(net.minecraft.core.BlockPos b,int who,int food){LowryBox.need(b,who,food);LowryHours.warmth(b,who,LowryCamp.MAX);}
    /** Each of the six living fed and warm, so that nobody fails while a test waits. */
    static void allStrong(BlockPos b){for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)if(!LowryDeaths.gone(b,w))strong(b,w,18);}
    /** Whether one of the six's body lies out in the cut, on the ground. */
    static boolean out(ServerLevel l,BlockPos b,int who){
        var at=UntilEveningSceneTests.at(l,b,who);
        return LowryScenes.lies(b,who)==LowryScenes.OUT&&LowryScenes.scenes(b)==0&&at!=null&&at.z<LowrySite.FRONT_LEAF.getZ()-2&&UntilEveningSceneTests.gesture(l,b,who)==LowryPeople.FLOOR;
    }
    /** Whether one of the six's body lies on the back room's floor. */
    static boolean back(ServerLevel l,BlockPos b,int who){
        var at=UntilEveningSceneTests.at(l,b,who);
        return LowryScenes.lies(b,who)==LowryScenes.WASHROOM&&at!=null&&UntilEveningSceneTests.inBackRoom(at)&&UntilEveningSceneTests.gesture(l,b,who)==LowryPeople.FLOOR;
    }
    static boolean inSeat(BlockPos b,int who){return LowryDeaths.gone(b,who)&&LowryScenes.lies(b,who)==LowryScenes.SEAT;}
    /** The scene queued or under way for one body, as LowryScenes.scene gives it, or empty. */
    static int[] sceneOf(BlockPos b,int body){for(int i=0;i<Math.max(0,LowryScenes.scenes(b));i++){var sc=LowryScenes.scene(b,i);if(sc.length>0&&sc[1]==body)return sc;}return new int[0];}

    /** Where a body goes: the boy always out, Walt always the back room, and the rest by the stage and their leave. */
    @GameTest(template="empty",batch="until_evening_carry_where")
    public static void whereByStageAndLeave(GameTestHelper h){
        int out=LowryScenes.OUT,back=LowryScenes.WASHROOM;
        for(int stage=0;stage<=4;stage++)for(int leave=LowryCarry.NONE;leave<=LowryCarry.REFUSED;leave++){
            h.assertTrue(LowryCarry.where(LowryPeople.DANIEL,stage,leave)==out,"the boy out: "+stage+"/"+leave);
            h.assertTrue(LowryCarry.where(LowryPeople.WALT,stage,leave)==back,"Walt to the back room: "+stage+"/"+leave);
        }
        h.assertTrue(LowryCarry.where(LowryPeople.ODILE,2,LowryCarry.GIVEN)==out,"below stage 3, out");
        h.assertTrue(LowryCarry.where(LowryPeople.ODILE,3,LowryCarry.GIVEN)==back,"at 3, by her leave, the back room");
        h.assertTrue(LowryCarry.where(LowryPeople.ODILE,3,LowryCarry.NONE)==out&&LowryCarry.where(LowryPeople.ODILE,3,LowryCarry.REFUSED)==out,"at 3 without it, out");
        h.assertTrue(LowryCarry.where(LowryPeople.ODILE,4,LowryCarry.NONE)==back&&LowryCarry.where(LowryPeople.ODILE,4,LowryCarry.REFUSED)==back,"at 4, the back room whatever she said");
        h.succeed();
    }

    /** The two strongest carry, the stronger at the feet; the weak still count, the dying never, nor Walt or the boy. */
    @GameTest(template="empty",batch="until_evening_carry_strongest",timeoutTicks=3000)
    public static void theStrongestCarry(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day7(h,f,c,"carrystrongest")
            .thenExecute(()->{var b=f.base(P);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);
                strong(b,LowryPeople.BENNY,15);strong(b,LowryPeople.RO,10);strong(b,LowryPeople.TRAN,18);strong(b,LowryPeople.WALT,20);strong(b,LowryPeople.DANIEL,20);
                h.assertTrue(Arrays.equals(LowryCarry.bearers(b,LowryPeople.ODILE),new int[]{LowryPeople.TRAN,LowryPeople.BENNY}),"Mrs. Tran and Benny: "+Arrays.toString(LowryCarry.bearers(b,LowryPeople.ODILE)));
                strong(b,LowryPeople.TRAN,4);strong(b,LowryPeople.RO,0);
                h.assertTrue(Arrays.equals(LowryCarry.bearers(b,LowryPeople.ODILE),new int[]{LowryPeople.BENNY,LowryPeople.TRAN}),"weak still counts, dying never: "+Arrays.toString(LowryCarry.bearers(b,LowryPeople.ODILE)));
                strong(b,LowryPeople.BENNY,2);
                h.assertTrue(Arrays.equals(LowryCarry.bearers(b,LowryPeople.ODILE),new int[]{LowryPeople.TRAN}),"one alone, never Walt or the boy: "+Arrays.toString(LowryCarry.bearers(b,LowryPeople.ODILE)));})
            .thenSucceed();
    }

    /** The boy is carried by his mother; with her gone, by Odile; with both gone, by the strongest able. */
    @GameTest(template="empty",batch="until_evening_carry_mother",timeoutTicks=3000)
    public static void hisMotherCarriesTheBoy(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day7(h,f,c,"carrymother")
            .thenExecute(()->{var b=f.base(P);LowryDeaths.fall(b,LowryPeople.DANIEL,LowryDeaths.HUNGER);
                for(int w=LowryPeople.WALT;w<LowryPeople.DANIEL;w++)strong(b,w,15);strong(b,LowryPeople.RO,18);
                h.assertTrue(Arrays.equals(LowryCarry.bearers(b,LowryPeople.DANIEL),new int[]{LowryPeople.TRAN}),"his mother");
                LowryDeaths.fall(b,LowryPeople.TRAN,LowryDeaths.HUNGER);
                h.assertTrue(Arrays.equals(LowryCarry.bearers(b,LowryPeople.DANIEL),new int[]{LowryPeople.ODILE}),"Odile");
                LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);
                h.assertTrue(Arrays.equals(LowryCarry.bearers(b,LowryPeople.DANIEL),new int[]{LowryPeople.RO}),"the strongest: "+Arrays.toString(LowryCarry.bearers(b,LowryPeople.DANIEL)));})
            .thenSucceed();
    }

    /** On day 17 Walt's leave is given as he says it, and kept when the copy is brought back from memory. */
    @GameTest(template="empty",batch="until_evening_carry_walt_leave",timeoutTicks=3000)
    public static void waltGivesHisLeave(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"carrywaltleave")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,6);h.assertTrue(LowryCarry.leave(b,LowryPeople.WALT)==LowryCarry.NONE,"not yet");UntilEvening.skip(l,b,1780);})
            .thenWaitUntil(()->h.assertTrue(LowryCarry.leave(f.base(P),LowryPeople.WALT)==LowryCarry.GIVEN,"given as he says it"))
            .thenExecute(()->{UntilEveningCampTests.again(f,c[0]);var b=f.base(P);
                h.assertTrue(LowryCarry.leave(b,LowryPeople.WALT)==LowryCarry.GIVEN&&LowryCarry.leave(b,LowryPeople.ODILE)==LowryCarry.NONE,"kept, and nobody else's");})
            .thenSucceed();
    }

    /** One who died in the night is in their seat at the dawn; the camp carries them once it is {@link LowryCarry#CARRY_AT} into the day,
     * unwatched done at once, out to the cut. */
    @GameTest(template="empty",batch="until_evening_carry_morning",timeoutTicks=4000)
    public static void theDeadAreCarriedInTheMorning(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        day7(h,f,c,"carrymorning")
            .thenExecute(()->{var b=f.base(P);allStrong(b);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);UntilEvening.dawnNow(l,b);allStrong(b);
                h.assertTrue(UntilEvening.day(b)==4,"day 10: "+UntilEvening.day(b));
                h.assertTrue(inSeat(b,LowryPeople.ODILE),"in her seat at the dawn");
                h.assertTrue(LowryCarry.where(b,LowryPeople.ODILE)==LowryScenes.OUT,"out, at stage "+LowryHours.stage(b));})
            .thenIdle(20)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(inSeat(b,LowryPeople.ODILE)&&LowryScenes.scenes(b)==0,"nobody carries her before the morning's carry");
                UntilEveningSceneTests.facingTheBayDoor(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(out(l,f.base(P),LowryPeople.ODILE),"in the cut"))
            .thenSucceed();
    }

    /** One who dies after the morning's carry stays in their seat through the evening, and is carried the next morning. */
    @GameTest(template="empty",batch="until_evening_carry_day",timeoutTicks=4000)
    public static void aDeathInTheDayWaitsForMorning(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        day7(h,f,c,"carryday")
            .thenExecute(()->{var b=f.base(P);allStrong(b);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenIdle(3)
            .thenExecute(()->{var b=f.base(P);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);UntilEveningSceneTests.facingTheBayDoor(f,c[0]);})
            .thenIdle(20)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(inSeat(b,LowryPeople.ODILE)&&LowryScenes.scenes(b)==0,"in her seat after the morning's carry");
                UntilEvening.skip(l,b,UntilEvening.DAY_LENGTH);})
            .thenIdle(20)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(UntilEvening.evening(b)&&!UntilEvening.night(b),"the evening");
                h.assertTrue(inSeat(b,LowryPeople.ODILE),"in her seat at evening");
                allStrong(b);UntilEvening.dawnNow(l,b);allStrong(b);UntilEveningSceneTests.facingTheBayDoor(f,c[0]);
                h.assertTrue(inSeat(b,LowryPeople.ODILE),"in her seat at the dawn");UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(out(l,f.base(P),LowryPeople.ODILE),"carried the next morning"))
            .thenSucceed();
    }

    /** At stage 4, one of the six who never gave their leave goes to the back room all the same. */
    @GameTest(template="empty",batch="until_evening_carry_stage_four",timeoutTicks=4000)
    public static void atStageFourToTheBackRoom(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        day7(h,f,c,"carrystagefour")
            .thenExecute(()->{var b=f.base(P);allStrong(b);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);UntilEvening.dawnNow(l,b);allStrong(b);
                LowryHours.stage(b,4);h.assertTrue(LowryCarry.leave(b,LowryPeople.ODILE)==LowryCarry.NONE,"she never gave it");
                UntilEveningSceneTests.facingTheBayDoor(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(back(l,f.base(P),LowryPeople.ODILE),"on the back room's floor"))
            .thenSucceed();
    }

    /** The boy is carried in his mother's arms. */
    @GameTest(template="empty",batch="until_evening_carry_boy",timeoutTicks=6000)
    public static void theBoyInHisMothersArms(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        day7(h,f,c,"carryboy")
            .thenExecute(()->{var b=f.base(P);allStrong(b);LowryDeaths.fall(b,LowryPeople.DANIEL,LowryDeaths.HUNGER);
                UntilEveningSceneTests.watching(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.started(f.base(P))==1,"begun"))
            .thenExecute(()->{var sc=LowryScenes.scene(f.base(P),0);
                h.assertTrue(sc.length>0&&sc[0]==LowryScenes.Kind.CRADLE.ordinal()&&sc[1]==LowryPeople.DANIEL&&sc[2]==LowryPeople.TRAN&&sc[4]==LowryScenes.OUT,
                    "in Mrs. Tran's arms, out: "+Arrays.toString(sc));})
            .thenWaitUntil(()->h.assertTrue(out(l,f.base(P),LowryPeople.DANIEL),"laid in the cut"))
            .thenSucceed();
    }

    /** With one able, they drag the body alone. */
    @GameTest(template="empty",batch="until_evening_carry_drag",timeoutTicks=6000)
    public static void oneAloneDrags(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        day7(h,f,c,"carrydrag")
            .thenExecute(()->{var b=f.base(P);allStrong(b);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);
                strong(b,LowryPeople.RO,2);strong(b,LowryPeople.TRAN,2);
                UntilEveningSceneTests.watching(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.started(f.base(P))==1,"begun"))
            .thenExecute(()->{var sc=LowryScenes.scene(f.base(P),0);
                h.assertTrue(sc.length>0&&sc[0]==LowryScenes.Kind.DRAG.ordinal()&&sc[2]==LowryPeople.BENNY&&sc[3]<0,"Benny drags her: "+Arrays.toString(sc));})
            .thenWaitUntil(()->h.assertTrue(out(l,f.base(P),LowryPeople.ODILE),"laid in the cut"))
            .thenSucceed();
    }

    /** With nobody able, the body stays where it is; the next morning, with someone able, it is carried. */
    @GameTest(template="empty",batch="until_evening_carry_nobody",timeoutTicks=4000)
    public static void nobodyToCarry(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        day7(h,f,c,"carrynobody")
            .thenExecute(()->{var b=f.base(P);allStrong(b);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);
                for(int w:new int[]{LowryPeople.BENNY,LowryPeople.RO,LowryPeople.TRAN})strong(b,w,2);
                h.assertTrue(LowryCarry.bearers(b,LowryPeople.ODILE).length==0,"nobody able");
                UntilEveningSceneTests.facingTheBayDoor(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenIdle(40)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(inSeat(b,LowryPeople.ODILE)&&LowryScenes.scenes(b)==0,"no scene; in her seat");
                allStrong(b);UntilEvening.dawnNow(l,b);allStrong(b);UntilEveningSceneTests.facingTheBayDoor(f,c[0]);
                h.assertTrue(inSeat(b,LowryPeople.ODILE),"still in her seat the next day");UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(out(l,f.base(P),LowryPeople.ODILE),"carried once someone is able"))
            .thenSucceed();
    }

    /** Two bodies one morning, with the same two to carry them: both queued, the older death first (then by seat), the second begun only
     * once the first is done. */
    @GameTest(template="empty",batch="until_evening_carry_two",timeoutTicks=9000)
    public static void twoBodiesOneMorning(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        day7(h,f,c,"carrytwo")
            .thenExecute(()->{var b=f.base(P);allStrong(b);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);LowryDeaths.fall(b,LowryPeople.RO,LowryDeaths.HUNGER);
                UntilEveningSceneTests.watching(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.started(f.base(P))>=1,"begun"))
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryScenes.scenes(b)==2,"both queued: "+LowryScenes.scenes(b));
                h.assertTrue(LowryScenes.started(b)==1,"one at a time: "+LowryScenes.started(b));
                h.assertTrue(LowryScenes.scene(b,0)[1]==LowryPeople.ODILE&&LowryScenes.scene(b,1)[1]==LowryPeople.RO,"Odile first, then Ro");})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))<=1,"the first done"))
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryScenes.lies(b,LowryPeople.ODILE)==LowryScenes.OUT,"Odile laid");
                h.assertTrue(LowryScenes.scenes(b)==1&&LowryScenes.lies(b,LowryPeople.RO)==LowryScenes.SEAT,"Ro still to come");})
            .thenWaitUntil(()->h.assertTrue(out(l,f.base(P),LowryPeople.RO)&&out(l,f.base(P),LowryPeople.ODILE),"both laid out"))
            .thenSucceed();
    }

    /** A bearer who begins dying under way ends the carry: the body at once where it was going. */
    @GameTest(template="empty",batch="until_evening_carry_falling",timeoutTicks=6000)
    public static void aBearerFallingEndsTheScene(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        day7(h,f,c,"carryfalling")
            .thenExecute(()->{var b=f.base(P);allStrong(b);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);
                strong(b,LowryPeople.BENNY,18);strong(b,LowryPeople.TRAN,15);strong(b,LowryPeople.RO,10);
                UntilEveningSceneTests.watching(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))==LowryScenes.CARRY,"carrying"))
            .thenExecute(()->{var b=f.base(P);var sc=LowryScenes.scene(b,0);
                h.assertTrue(sc[0]==LowryScenes.Kind.CARRY.ordinal()&&sc[2]==LowryPeople.TRAN&&sc[3]==LowryPeople.BENNY,"Benny at the feet, Mrs. Tran at the head: "+Arrays.toString(sc));
                LowryHours.dyingNow(b,LowryPeople.TRAN);})
            .thenIdle(3)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryScenes.scenes(b)==0&&LowryScenes.lies(b,LowryPeople.ODILE)==LowryScenes.OUT,"at once in her place");})
            .thenWaitUntil(()->h.assertTrue(out(l,f.base(P),LowryPeople.ODILE),"lying in the cut"))
            .thenSucceed();
    }

    /** A carry under way holds the night off: the reader lies down, and the day ends only once the body is laid. */
    @GameTest(template="empty",batch="until_evening_carry_night",timeoutTicks=6000)
    public static void theNightWaitsForACarry(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        day7(h,f,c,"carrynight")
            .thenExecute(()->{var b=f.base(P);allStrong(b);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);
                UntilEveningSceneTests.watching(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.started(f.base(P))==1,"begun"))
            // 0.4.813: late in the day, with nothing left to come but the carry already under way, so lying down sleeps (LowryDay).
            .thenExecute(()->{var b=f.base(P);UntilEveningTests.late(l,b);var own=UntilEvening.ownChair(b,c[0].getUUID());UntilEvening.use(c[0],own,l.getBlockState(own));
                h.assertTrue(c[0].isSleeping(),"the reader lies down");})
            .thenExecuteFor(UntilEvening.SETTLE+60,()->{var b=f.base(P);if(LowryScenes.scenes(b)>0)h.assertFalse(UntilEvening.night(b),"no night while she is carried");})
            .thenExecute(()->h.assertTrue(LowryScenes.scenes(f.base(P))>0&&!UntilEvening.night(f.base(P)),"still carried, still day"))
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))==0,"laid"))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.night(f.base(P))||UntilEvening.day(f.base(P))==4,"then the night"))
            .thenSucceed();
    }

    /** At the dawn into day 19 Walt dies, and his body lies on the back room's floor, as he asked. 0.4.794: cut there in the night, for
     * the plates (LowryMeal), and blood beside him. */
    @GameTest(template="empty",batch="until_evening_carry_walt",timeoutTicks=4000)
    public static void waltInTheBackRoom(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"carrywalt")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,UntilEvening.LAST-1);allStrong(b);UntilEvening.dawnNow(l,b);
                h.assertTrue(UntilEvening.day(b)==UntilEvening.LAST,"day 19");
                h.assertTrue(LowryDeaths.gone(b,LowryPeople.WALT)&&LowryScenes.lies(b,LowryPeople.WALT)==LowryScenes.WASHROOM,"Walt dead, laid in the back room");})
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryScenes.wasCut(b,LowryPeople.WALT),"cut");h.assertTrue(LowryScenes.bloodCount(b)>0,"blood");})
            .thenWaitUntil(()->{var at=UntilEveningSceneTests.at(l,f.base(P),LowryPeople.WALT);
                h.assertTrue(at!=null&&UntilEveningSceneTests.inBackRoom(at)&&UntilEveningSceneTests.gesture(l,f.base(P),LowryPeople.WALT)==LowryPeople.CUT,"on its floor, cut");})
            .thenSucceed();
    }

    /** Day 10: the dawn has Ruth dead in her seat, and the six fed and warm. */
    static GameTestSequence day10(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        var l=f.level(P);
        return day7(h,f,c,prefix)
            .thenExecute(()->{var b=f.base(P);allStrong(b);UntilEvening.dawnNow(l,b);allStrong(b);
                h.assertTrue(UntilEvening.day(b)==4&&LowryDeaths.gone(b,LowryPeople.GANNETT_B),"day 10, Ruth gone");
                var spot=LowryPeople.spot(UntilEvening.people(b),LowryPeople.GANNETT_B);
                h.assertTrue(spot!=null&&spot.gesture()==LowryPeople.DEAD,"slumped in her seat: "+spot);
                h.assertFalse(LowryScenes.moved(b,LowryPeople.GANNETT_B),"not moved");});
    }
    /** Whether one of the other camps' dead lies at their place, on the ground. */
    static boolean atPlace(ServerLevel l,BlockPos b,int who){
        var at=UntilEveningSceneTests.at(l,b,who);var rest=LowryScenes.restOf(who);
        return LowryScenes.moved(b,who)&&at!=null&&rest!=null&&at.distanceTo(rest.at())<.1&&UntilEveningSceneTests.gesture(l,b,who)==LowryPeople.FLOOR;
    }

    /** Watched, Ruth is carried out on day 10 by a Gannett man and Ada; she lies at her place in the cut, and is still there on day 14. */
    @GameTest(template="empty",batch="until_evening_carry_ruth",timeoutTicks=6000)
    public static void ruthIsCarriedOut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        day10(h,f,c,"carryruth")
            .thenExecute(()->{UntilEveningSceneTests.watching(f,c[0]);UntilEvening.skip(l,f.base(P),LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->{var sc=sceneOf(f.base(P),LowryPeople.GANNETT_B);h.assertTrue(sc.length>0&&sc[5]>=0,"begun");})
            .thenExecute(()->{var sc=sceneOf(f.base(P),LowryPeople.GANNETT_B);
                h.assertTrue(sc[0]==LowryScenes.Kind.CARRY.ordinal()&&sc[1]==LowryPeople.GANNETT_B&&sc[2]==LowryPeople.ADA&&sc[3]==LowryPeople.GANNETT_C&&sc[4]==LowryScenes.OUT,
                    "a Gannett man at her feet, Ada at her head, out: "+Arrays.toString(sc));})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))==0&&atPlace(l,f.base(P),LowryPeople.GANNETT_B),"in the cut"))
            .thenExecute(()->{var b=f.base(P);var rest=LowryScenes.restOf(LowryPeople.GANNETT_B);
                h.assertTrue(rest.at().distanceTo(new net.minecraft.world.phys.Vec3(-5.5,0,-195.5))<.01,"her place: "+rest.at());
                allStrong(b);UntilEvening.dawnNow(l,b);
                var spot=LowryPeople.spot(UntilEvening.people(b),LowryPeople.GANNETT_B);
                h.assertTrue(UntilEvening.day(b)==5&&spot!=null&&spot.gesture()==LowryPeople.FLOOR&&spot.at().distanceTo(rest.at())<.01,"still there on day 14: "+spot);})
            .thenSucceed();
    }

    /** Unwatched, Ruth's carry simply happens: she is at her place at once, and nobody else has moved. */
    @GameTest(template="empty",batch="until_evening_carry_ruth_unwatched",timeoutTicks=4000)
    public static void ruthUnwatched(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        day10(h,f,c,"carryruthunwatched")
            .thenExecute(()->{UntilEveningSceneTests.facingTheBayDoor(f,c[0]);UntilEvening.skip(l,f.base(P),LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.moved(f.base(P),LowryPeople.GANNETT_B),"moved"))
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryScenes.scenes(b)==0,"no scene under way");
                h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.ADA)&&UntilEveningPeopleTests.placed(f,LowryPeople.GANNETT_C),"nobody moved");})
            .thenWaitUntil(()->h.assertTrue(atPlace(l,f.base(P),LowryPeople.GANNETT_B),"lying in the cut"))
            .thenSucceed();
    }

    /** Each of the other camps' dead has a place clear to lie in, and none is one of the six's. */
    @GameTest(template="empty",batch="until_evening_carry_places",timeoutTicks=3000)
    public static void theirPlacesAreClear(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"carryplaces")
            .thenExecute(()->{var b=f.base(P);
                for(int w:new int[]{LowryPeople.GANNETT_B,LowryPeople.GIL,LowryPeople.ADA}){
                    var rest=LowryScenes.restOf(w);h.assertTrue(rest!=null&&rest.gesture()==LowryPeople.FLOOR,"a place: "+w);
                    var cell=BlockPos.containing(rest.at());
                    h.assertTrue(l.getBlockState(b.offset(cell)).isAir()&&l.getBlockState(b.offset(cell).above()).isAir(),"clear: "+w+" at "+cell);
                    for(int where:new int[]{LowryScenes.WASHROOM,LowryScenes.OUT})for(int slot=0;slot<8;slot++)
                        h.assertTrue(BlockPos.containing(LowryScenes.restAt(where,slot).at()).distManhattan(cell)>0,"not one of the six's: "+w);
                }})
            .thenSucceed();
    }

    /** A stay saved before 0.4.791 comes back with no leave but Walt's, nothing moved, and the morning's carry still to come; a body
     * already laid stays where it is. */
    @GameTest(template="empty",batch="until_evening_carry_old",timeoutTicks=4000)
    public static void anOldStayCarriesOn(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        day7(h,f,c,"carryold")
            .thenExecute(()->{var b=f.base(P);allStrong(b);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);LowryScenes.lay(b,LowryPeople.ODILE,LowryScenes.OUT);
                UntilEvening.dawnNow(l,b);allStrong(b);
                UntilEvening.forget(l,b);
                var all=LabyrinthData.get(l.getServer()).state("until_evening_ride");var t=all.getCompound(Long.toString(b.asLong()));
                for(var k:new String[]{"Leaves","CarriedDay","Moved"})t.remove(k);t.putInt("Leave",1);
                all.put(Long.toString(b.asLong()),t);LabyrinthData.get(l.getServer()).setState("until_evening_ride",all);
                var own=f.own(c[0],P);UntilEvening.arrive(c[0],b,own);LiteraryVignettes.save(f.data(),c[0].getUUID(),P,own);
                h.assertTrue(UntilEvening.running(b)&&UntilEvening.day(b)==4,"back on day 10");
                h.assertTrue(LowryCarry.leave(b,LowryPeople.WALT)==LowryCarry.GIVEN,"Walt's leave");
                for(int w=LowryPeople.ODILE;w<=LowryPeople.DANIEL;w++)h.assertTrue(LowryCarry.leave(b,w)==LowryCarry.NONE,"nobody else's: "+w);
                h.assertFalse(LowryScenes.moved(b,LowryPeople.GANNETT_B),"Ruth not moved");
                h.assertTrue(LowryScenes.lies(b,LowryPeople.ODILE)==LowryScenes.OUT,"Odile still out");
                UntilEveningSceneTests.facingTheBayDoor(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(atPlace(l,f.base(P),LowryPeople.GANNETT_B),"Ruth carried out"))
            .thenExecute(()->h.assertTrue(out(l,f.base(P),LowryPeople.ODILE),"Odile where she was laid"))
            .thenSucceed();
    }

    /** Beaten and unfed, Gil is dead at the dawn into day 14; watched, Cope and Dena carry him through the staff door, Marnie and Lyle
     * reaching after him as far as the doorway and no further; he lies on the break room's floor, and they go back to their seats. */
    @GameTest(template="empty",batch="until_evening_carry_gil",timeoutTicks=8000)
    public static void gilIsCarriedThroughTheStaffDoor(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);boolean[] reached=new boolean[2],through={false};
        int[] after={LowryPeople.MARNIE,LowryPeople.LYLE};
        day7(h,f,c,"carrygil")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,4);LowryWatch.gilHurt(b,1);allStrong(b);UntilEvening.dawnNow(l,b);allStrong(b);
                h.assertTrue(UntilEvening.day(b)==5&&LowryDeaths.gone(b,LowryPeople.GIL),"day 14, Gil gone");
                var spot=LowryPeople.spot(UntilEvening.people(b),LowryPeople.GIL);
                h.assertTrue(spot!=null&&spot.gesture()==LowryPeople.DEAD,"slumped in his seat: "+spot);
                UntilEveningSceneTests.watching(f,c[0]);UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->{var sc=sceneOf(f.base(P),LowryPeople.GIL);h.assertTrue(sc.length>0&&sc[5]>=0,"begun");})
            .thenExecute(()->{var sc=sceneOf(f.base(P),LowryPeople.GIL);
                h.assertTrue(sc[0]==LowryScenes.Kind.CARRY.ordinal()&&sc[2]==LowryPeople.DENA&&sc[3]==LowryPeople.COPE&&sc[4]==LowryScenes.BREAK,
                    "Cope at his feet, Dena at his head, to the break room: "+Arrays.toString(sc));})
            .thenWaitUntil(()->{var b=f.base(P);
                for(int i=0;i<2;i++){if(UntilEveningSceneTests.gesture(l,b,after[i])==LowryPeople.REACH)reached[i]=true;
                    var at=UntilEveningSceneTests.at(l,b,after[i]);if(at!=null&&at.x<-15.05)through[0]=true;}
                h.assertTrue(sceneOf(b,LowryPeople.GIL).length==0&&atPlace(l,b,LowryPeople.GIL),"on the break room's floor");})
            .thenExecute(()->{h.assertTrue(reached[0]&&reached[1],"Marnie and Lyle reached after him");h.assertFalse(through[0],"they stopped short of the door");
                h.assertTrue(LowrySite.BREAK_ROOM.isInside(BlockPos.containing(LowryScenes.restOf(LowryPeople.GIL).at())),"in the break room");})
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.MARNIE)&&UntilEveningPeopleTests.placed(f,LowryPeople.LYLE),"back in their seats"))
            .thenSucceed();
    }

    /** On day 17 Ada dies in the afternoon, slumped in her chair; later Gannett's carry her to their corner. */
    @GameTest(template="empty",batch="until_evening_carry_ada",timeoutTicks=6000)
    public static void adaDiesInTheAfternoon(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"carryada")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,LowryLetter.ON);allStrong(b);UntilEveningSceneTests.facingTheBayDoor(f,c[0]);
                UntilEvening.skip(l,b,LowryDeaths.ADA_DIES_AT-20);})
            .thenIdle(5)
            .thenExecute(()->h.assertFalse(LowryDeaths.gone(f.base(P),LowryPeople.ADA),"not yet"))
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.ADA),"gone"))
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.ADA)==LowryDeaths.SICK&&LowryDeaths.diedOn(b,LowryPeople.ADA)==LowryLetter.ON,"sick, on day 17");
                var spot=LowryPeople.spot(UntilEvening.people(b),LowryPeople.ADA);
                h.assertTrue(spot!=null&&spot.gesture()==LowryPeople.DEAD,"slumped in her chair: "+spot);
                h.assertFalse(LowryScenes.moved(b,LowryPeople.ADA),"left there for now");
                UntilEvening.skip(l,b,LowryCarry.ADA_CARRY_AT-LowryDeaths.ADA_DIES_AT);})
            .thenWaitUntil(()->h.assertTrue(atPlace(l,f.base(P),LowryPeople.ADA),"in Gannett's corner"))
            .thenSucceed();
    }

    /** A night that comes before Ada's hour: she is gone and in her corner by the dawn, and day 19 does not show her. */
    @GameTest(template="empty",batch="until_evening_carry_ada_night",timeoutTicks=4000)
    public static void adaBeforeTheNight(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"carryadanight")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,LowryLetter.ON);allStrong(b);UntilEvening.nightNow(l,b);
                h.assertTrue(LowryDeaths.gone(b,LowryPeople.ADA)&&LowryDeaths.cause(b,LowryPeople.ADA)==LowryDeaths.SICK,"gone in the night");
                h.assertTrue(LowryScenes.moved(b,LowryPeople.ADA),"in her corner");
                UntilEvening.dawnNow(l,b);
                h.assertTrue(UntilEvening.day(b)==UntilEvening.LAST&&LowryPeople.spot(UntilEvening.people(b),LowryPeople.ADA)==null,"day 19 does not show her");})
            .thenSucceed();
    }

    /** 0.4.826: one beaten down until the dawn carries nobody: the strongest of those on their feet do. */
    @GameTest(template="empty",batch="until_evening_carry_beaten_down",timeoutTicks=3000)
    public static void theBeatenDownDoNotCarry(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day7(h,f,c,"carrydown")
            .thenExecute(()->{var b=f.base(P);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);strong(b,LowryPeople.BENNY,20);strong(b,LowryPeople.RO,12);strong(b,LowryPeople.TRAN,10);
                h.assertTrue(Arrays.equals(LowryCarry.bearers(b,LowryPeople.ODILE),new int[]{LowryPeople.BENNY,LowryPeople.RO}),"Benny and Ro: "+Arrays.toString(LowryCarry.bearers(b,LowryPeople.ODILE)));
                h.assertTrue(LowryBeat.beat(b,LowryPeople.BENNY,new int[]{LowryPeople.RO},false),"beaten");})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.downed(f.base(P),LowryPeople.BENNY),"Benny down"))
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(Arrays.equals(LowryCarry.bearers(b,LowryPeople.ODILE),new int[]{LowryPeople.RO,LowryPeople.TRAN}),"not Benny, beaten down: "+Arrays.toString(LowryCarry.bearers(b,LowryPeople.ODILE)));})
            .thenSucceed();
    }

    /** 0.4.826: nor do the other camps' people, struck down by a reader: on day 17, the man who would carry Ada and cut her beaten down, he
     * lies where he is until the dawn, and she is carried and cut by the others. */
    @GameTest(template="empty",batch="until_evening_carry_gannett_down",timeoutTicks=5000)
    public static void struckDownTheyDoNotCarryTheirDead(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);int gc=LowryPeople.GANNETT_C;var up=new int[]{-1};
        var s=UntilEveningPeopleTests.inside(h,f,c,"carrygannett")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,6);allStrong(b);LowryTheft.doneToday(b);LowryHours.stage(b,0);})
            .thenIdle(2)
            .thenExecute(()->{var at=LowryBlows.frontOf(gc);UntilEveningStaffTests.at(f,c[0],at.x,at.z);LowryHunger.gauge(c[0],16);});
        s=UntilEveningBlowsTests.blows(s,f,c,gc,LowryBlows.DOWN_AT);
        s.thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBlows.down(b,gc)&&UntilEveningPickTests.gesture(f,gc)==LowryPeople.DOWN,"the man down");})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0,"Cope done with them"))
            .thenExecute(()->{var b=f.base(P);UntilEvening.skip(l,b,LowryCarry.ADA_CARRY_AT-UntilEvening.dayTime(b));
                UntilEveningWatchTests.lookAt(f,c[0],LowryBlows.frontOf(gc));})
            .thenWaitUntil(()->{int g=UntilEveningPickTests.gesture(f,gc);if(g!=LowryPeople.DOWN)up[0]=g;h.assertTrue(LowryScenes.moved(f.base(P),LowryPeople.ADA)&&LowryScenes.scenes(f.base(P))==0,"Ada in the corner");})
            .thenExecute(()->{h.assertTrue(up[0]<0,"beaten down, he got up to carry her: gesture "+up[0]);UntilEvening.skip(l,f.base(P),LowryGannett.ADA_CUT_AT-UntilEvening.dayTime(f.base(P)));})
            .thenWaitUntil(()->{int g=UntilEveningPickTests.gesture(f,gc);if(g!=LowryPeople.DOWN)up[0]=g;h.assertTrue(LowryMeal.adaCut(f.base(P)),"Ada cut");})
            .thenExecute(()->h.assertTrue(up[0]<0,"beaten down, he got up to cut her: gesture "+up[0]))
            .thenSucceed();
    }
}
