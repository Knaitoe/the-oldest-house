package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.788, Until Evening, the camp, part 1 (docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md): the reader's camp of
 * six simulated through the day. Its rules as plain arithmetic (LowryCamp); the hours that step them (LowryHours); the count; the ration
 * set by a reader.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningCampTests {
    private UntilEveningCampTests(){}

    /** A day's fall comes a quarter at a time, never rising, and adds to the day's whole: half by midday, the rest by night. */
    @GameTest(template="empty",batch="until_evening_camp_sums")
    public static void aDaysFallComesByTheQuarter(GameTestHelper h){
        int sum=0;for(int q=1;q<=LowryCamp.QUARTERS;q++){h.assertTrue(LowryCamp.fall(q)>=0,"never rises: "+q);sum+=LowryCamp.fall(q);}
        h.assertTrue(sum==LowryCamp.DAY_FALL,"a day's fall in all: "+sum);
        h.assertTrue(LowryCamp.fall(1)==0&&LowryCamp.fall(2)==1&&LowryCamp.fall(3)==0&&LowryCamp.fall(4)==1,"half at midday, half by night");
        h.succeed();
    }
    /** How each of them is comes from the lower of food and warmth; the count's word and the painting follow it. */
    @GameTest(template="empty",batch="until_evening_camp_sums")
    public static void howTheyAreIsTheLowerOfFoodAndWarmth(GameTestHelper h){
        h.assertTrue(LowryCamp.state(13,20)==LowryCamp.WELL&&LowryCamp.state(12,20)==LowryCamp.HUNGRY,"well above twelve");
        h.assertTrue(LowryCamp.state(20,7)==LowryCamp.HUNGRY&&LowryCamp.state(20,6)==LowryCamp.WEAK,"the cold counts the same");
        h.assertTrue(LowryCamp.state(3,9)==LowryCamp.WEAK&&LowryCamp.state(2,9)==LowryCamp.FAILING&&LowryCamp.state(9,0)==LowryCamp.DYING,"failing, dying");
        h.assertTrue(LowryCamp.word(10,20).equals("hungry")&&LowryCamp.word(20,10).equals("cold")&&LowryCamp.word(4,20).equals("weak")
            &&LowryCamp.word(1,20).equals("bad")&&LowryCamp.word(16,20).equals("fine"),"the count's words");
        h.assertTrue(LowryCamp.thin(LowryCamp.WELL)==0&&LowryCamp.thin(LowryCamp.HUNGRY)==1&&LowryCamp.thin(LowryCamp.WEAK)==2&&LowryCamp.thin(LowryCamp.DYING)==2,"the paintings");
        h.succeed();
    }
    /** Warmth is full while the power is on; after, it rises by a lit fire and falls away from one. */
    @GameTest(template="empty",batch="until_evening_camp_sums")
    public static void warmthHoldsUntilThePowerGoes(GameTestHelper h){
        h.assertTrue(LowryCamp.warm(5,true,false)==LowryCamp.MAX,"full while the power is on");
        h.assertTrue(LowryCamp.warm(10,false,true)==14&&LowryCamp.warm(19,false,true)==LowryCamp.MAX,"up by a lit fire");
        h.assertTrue(LowryCamp.warm(10,false,false)==6&&LowryCamp.warm(3,false,false)==0,"down away from one");
        h.succeed();
    }
    /** The camp's stage: how hungry and cold they are, a little lower while the box holds something, and held by the day. */
    @GameTest(template="empty",batch="until_evening_camp_sums")
    public static void theStageIsHeldByTheDay(GameTestHelper h){
        h.assertTrue(LowryCamp.stage(0,0,new int[]{0,0,0})==0,"nothing above waiting on day 1, however starved");
        h.assertTrue(LowryCamp.stage(5,40,new int[]{20,20,20,20,20,20})==2,"a fed camp on day 14 stays two down");
        h.assertTrue(LowryCamp.stage(5,0,new int[]{2,1,3})==4,"a starved one is past it on day 14");
        h.assertTrue(LowryCamp.stage(3,0,new int[]{8,8})==2&&LowryCamp.stage(3,2,new int[]{8,8})==1,"food in the box holds it one lower");
        h.assertTrue(LowryCamp.stage(4,0,new int[0])==3,"nobody living: the day's");
        h.succeed();
    }
    /** Regard is held to ten either way; a ration is judged against its mean; the panel starts from even shares. */
    @GameTest(template="empty",batch="until_evening_camp_sums")
    public static void regardAndAFairRation(GameTestHelper h){
        h.assertTrue(LowryCamp.regard(9,LowryCamp.GIVEN)==10&&LowryCamp.regard(-8,LowryCamp.ROBBED)==-10,"held to ten either way");
        var j=LowryCamp.judge(new int[]{2,2,0,4});
        h.assertTrue(j[0]==0&&j[1]==0&&j[2]==LowryCamp.SHORT&&j[3]==LowryCamp.MORE,"short and more against the mean: "+java.util.Arrays.toString(j));
        h.assertTrue(java.util.Arrays.equals(LowryCamp.even(5,4,2),new int[]{2,2,1,0}),"even shares while the box lasts");
        h.succeed();
    }
}
