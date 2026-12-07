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
            .thenExecute(()->{var b=f.base(P);var own=UntilEvening.ownChair(b,c[0].getUUID());UntilEvening.use(c[0],own,l.getBlockState(own));
                h.assertTrue(c[0].isSleeping(),"the reader lies down");})
            .thenExecuteFor(UntilEvening.SETTLE+60,()->{var b=f.base(P);if(LowryScenes.scenes(b)>0)h.assertFalse(UntilEvening.night(b),"no night while she is carried");})
            .thenExecute(()->h.assertTrue(LowryScenes.scenes(f.base(P))>0&&!UntilEvening.night(f.base(P)),"still carried, still day"))
            .thenWaitUntil(()->h.assertTrue(LowryScenes.scenes(f.base(P))==0,"laid"))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.night(f.base(P))||UntilEvening.day(f.base(P))==4,"then the night"))
            .thenSucceed();
    }

    /** At the dawn into day 19 Walt dies, and his body lies on the back room's floor, as he asked. */
    @GameTest(template="empty",batch="until_evening_carry_walt",timeoutTicks=4000)
    public static void waltInTheBackRoom(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"carrywalt")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,UntilEvening.LAST-1);allStrong(b);UntilEvening.dawnNow(l,b);
                h.assertTrue(UntilEvening.day(b)==UntilEvening.LAST,"day 19");
                h.assertTrue(LowryDeaths.gone(b,LowryPeople.WALT)&&LowryScenes.lies(b,LowryPeople.WALT)==LowryScenes.WASHROOM,"Walt dead, laid in the back room");})
            .thenWaitUntil(()->h.assertTrue(back(l,f.base(P),LowryPeople.WALT),"on its floor"))
            .thenSucceed();
    }
}
