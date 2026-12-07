package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.Arrays;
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

    /** Day 7, the six in their seats. */
    static GameTestSequence day7(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        var l=f.level(P);
        return UntilEveningPeopleTests.inside(h,f,c,prefix)
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),3))
            .thenWaitUntil(()->{for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)h.assertTrue(UntilEveningPeopleTests.placed(f,w),"in their seats: "+w);});
    }
    /** Food and warmth for each of the six set at once. */
    static void strong(net.minecraft.core.BlockPos b,int who,int food){LowryBox.need(b,who,food);LowryHours.warmth(b,who,LowryCamp.MAX);}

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
}
