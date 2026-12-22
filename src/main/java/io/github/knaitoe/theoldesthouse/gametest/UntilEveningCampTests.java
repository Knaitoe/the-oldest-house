package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.788, Until Evening, the camp, part 1 (docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md): the reader's camp of
 * six simulated through the day. Its rules as plain arithmetic (LowryCamp); the hours that step them (LowryHours); the count; the ration
 * set by a reader.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningCampTests {
    private UntilEveningCampTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_camp_falls") public static void falls(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_skipped") public static void skipped(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_any_hour") public static void anyHour(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_found") public static void found(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_body") public static void body(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_floors") public static void floors(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_old_save") public static void oldSave(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_kept") public static void kept(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_burns_down") public static void burnsDown(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_cold_comes") public static void coldComes(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_cold_kills") public static void coldKills(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_nineteen") public static void nineteen(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_painting") public static void painting(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_stage") public static void stage(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_regard") public static void regard(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_count_handed") public static void countHanded(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_count_says") public static void countSays(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_count_any") public static void countAny(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_ration_panel") public static void rationPanel(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_ration_set") public static void rationSet(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_ration_odile") public static void rationOdile(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_ration_hungriest") public static void rationHungriest(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_ration_first") public static void rationFirst(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_ration_refused") public static void rationRefused(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_ration_table") public static void rationTable(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_early_night") public static void earlyNight(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_cause") public static void cause(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_nightfall") public static void nightfall(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_count_later") public static void countLater(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_old_fire") public static void oldFire(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_nothing") public static void nothing(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_snow") public static void snowAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_camp_ro_starves") public static void roStarvesAfter(ServerLevel l){UntilEveningTests.close();}

    /** {@code n} dawns, each morning's ration set out as Odile would (LowryRation). */
    static void dawns(LiteraryTests.Fixture f,int n){for(int i=0;i<n;i++){UntilEvening.dawnNow(f.level(P),f.base(P));LowryRation.setOut(f.level(P),f.base(P));}}
    /** The stay's run as saved, by the copy. */
    static net.minecraft.nbt.CompoundTag saved(LiteraryTests.Fixture f){return LabyrinthData.get(f.level(P).getServer()).state("until_evening_ride").getCompound(Long.toString(f.base(P).asLong()));}
    /** The copy let go from memory and brought back by the reader, as when everyone left and one came back. */
    static void again(LiteraryTests.Fixture f,ServerPlayer p){
        var b=f.base(P);UntilEvening.forget(f.level(P),b);var own=f.own(p,P);UntilEvening.arrive(p,b,own);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
    }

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
        var none=LowryCamp.judge(new int[]{1,1,1,1,1,1,0});h.assertTrue(none[6]==LowryCamp.SHORT&&none[0]==0,"nothing at all is short: "+java.util.Arrays.toString(none));
        h.assertTrue(java.util.Arrays.equals(LowryCamp.even(5,4,2),new int[]{2,2,1,0}),"even shares while the box lasts");
        h.succeed();
    }

    // ------------------------------------------------------------------------------------------------ Task 2: the hours
    /** Food falls through the day, not only at dawn: Odile, who gives her share away and so eats nothing at midday, is down a day's fall
     * for each of days 1 to 3 on the morning of day 4, one less by midday, and one less again by night. */
    @GameTest(template="empty",batch="until_evening_camp_falls",timeoutTicks=4000)
    public static void foodFallsThroughTheDay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"campfalls")
            .thenExecute(()->{dawns(f,2);var b=f.base(P);
                h.assertTrue(LowryBox.need(b,LowryPeople.ODILE)==16-3*LowryCamp.DAY_FALL,"three days down on day 4: "+LowryBox.need(b,LowryPeople.ODILE));
                UntilEvening.skip(l,b,2*LowryHours.QUARTER);})
            .thenWaitUntil(()->h.assertTrue(LowryBox.need(f.base(P),LowryPeople.ODILE)==16-3*LowryCamp.DAY_FALL-1,"one less by midday: "+LowryBox.need(f.base(P),LowryPeople.ODILE)))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),2*LowryHours.QUARTER))
            .thenWaitUntil(()->h.assertTrue(LowryBox.need(f.base(P),LowryPeople.ODILE)==16-4*LowryCamp.DAY_FALL,"and again by night: "+LowryBox.need(f.base(P),LowryPeople.ODILE)))
            .thenSucceed();
    }
    /** The days the board skips pass at the dawn: from day 7 into day 10, day 7's fall and days 8 and 9's. */
    @GameTest(template="empty",batch="until_evening_camp_skipped",timeoutTicks=4000)
    public static void theSkippedDaysPassAtDawn(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"campskipped")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,3);for(int w=0;w<6;w++){LowryBox.need(b,w,20);h.assertTrue(LowryBox.share(b,w).isEmpty(),"nothing in the lap: "+w);}
                dawns(f,1);h.assertTrue(UntilEvening.day(b)==4,"day 10");
                for(int w=0;w<6;w++)h.assertTrue(LowryBox.need(b,w)==20-3*LowryCamp.DAY_FALL,LowryTexts.NAMES[w]+" three days down: "+LowryBox.need(b,w));})
            .thenSucceed();
    }
    /** Odile at the edge of nothing on day 10: as midday's fall takes her there she says her last words where she sits, and a little
     * after is still, dead of hunger, and her body stays in her seat. */
    @GameTest(template="empty",batch="until_evening_camp_any_hour",timeoutTicks=4000)
    public static void deathComesAtAnyHourAndLeavesABody(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"campanyhour")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,4);LowryBox.need(b,LowryPeople.ODILE,1);UntilEvening.skip(l,b,2*LowryHours.QUARTER);})
            .thenWaitUntil(()->h.assertTrue(LowryHours.dying(f.base(P),LowryPeople.ODILE),"dying"))
            .thenExecute(()->{var a=LowryPeople.find(l,f.base(P),LowryPeople.ODILE);
                h.assertTrue(a!=null&&a.saidWithin(LowryTexts.LAST_WORDS[LowryPeople.ODILE],100),"her last words");
                h.assertFalse(LowryDeaths.gone(f.base(P),LowryPeople.ODILE),"not yet gone");})
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.ODILE),"gone"))
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.ODILE)==LowryDeaths.HUNGER&&LowryDeaths.diedOn(b,LowryPeople.ODILE)==4,"of hunger, on day 10");
                h.assertTrue(LowryHours.body(b,LowryPeople.ODILE),"a body");})
            .thenWaitUntil(()->{var a=LowryPeople.find(l,f.base(P),LowryPeople.ODILE);
                h.assertTrue(a!=null&&a.gesture()==LowryPeople.DEAD,"still in her seat: "+(a==null?"none":a.gesture()));
                var spot=LowryPeople.spot(UntilEvening.people(f.base(P)),LowryPeople.ODILE);
                h.assertTrue(spot!=null&&spot.gesture()==LowryPeople.DEAD&&a.position().distanceToSqr(spot.at().add(f.base(P).getX(),f.base(P).getY(),f.base(P).getZ()))<.01,"where she sat");})
            .thenSucceed();
    }
    /** Mrs. Tran at the edge of nothing as day 10 ends dies in the night, and is found in the morning: gone on day 14 with a body, and
     * the morning's death line said. */
    @GameTest(template="empty",batch="until_evening_camp_found",timeoutTicks=4000)
    public static void aDeathInTheNightIsFoundInTheMorning(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var line=new String[1];
        UntilEveningPeopleTests.inside(h,f,c,"campfound")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,4);LowryBox.need(b,LowryPeople.TRAN,1);dawns(f,1);
                h.assertTrue(LowryDeaths.gone(b,LowryPeople.TRAN)&&LowryDeaths.diedOn(b,LowryPeople.TRAN)==5,"found on day 14");
                h.assertTrue(LowryHours.body(b,LowryPeople.TRAN),"a body");
                line[0]=LowryTexts.died(LowryPeople.TRAN);h.assertTrue(line[0]!=null,"a line for her");})
            .thenIdle(LowryPeople.TALK_GAP+40)
            .thenExecute(()->{boolean said=false;for(int by:new int[]{LowryPeople.ODILE,LowryPeople.WALT}){var a=LowryPeople.find(l,f.base(P),by);if(a!=null&&a.saidWithin(line[0],200))said=true;}
                h.assertTrue(said,"said in the morning: "+line[0]);})
            .thenSucceed();
    }
    /** A body does not answer: the reader is told it does not move, and it says nothing of its day. */
    @GameTest(template="empty",batch="until_evening_camp_body",timeoutTicks=4000)
    public static void aBodyDoesNotAnswer(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"campbody")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,4);LowryBox.need(b,LowryPeople.DANIEL,1);dawns(f,1);h.assertTrue(LowryHours.body(b,LowryPeople.DANIEL),"a body");})
            .thenWaitUntil(()->{var a=LowryPeople.find(l,f.base(P),LowryPeople.DANIEL);h.assertTrue(a!=null&&a.gesture()==LowryPeople.DEAD,"still");})
            .thenExecute(()->{NativeTestPlayers.messages(c[0]);var a=UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.DANIEL);
                c[0].connection.resumeFlushing();var told=NativeTestPlayers.messages(c[0]);
                h.assertTrue(told.contains(LowryTexts.still(LowryPeople.DANIEL)),"told he does not move: "+told);
                for(var line:LowryWords.pool(LowryPeople.DANIEL,LowryWords.Stretch.HUNGER,"general"))h.assertFalse(a.saidWithin(LowryWords.text(line),40),"no line of his");})
            .thenSucceed();
    }
    /** Benny and Walt at nothing of food and warmth never fall to nothing, and neither of them dies of it. */
    @GameTest(template="empty",batch="until_evening_camp_floors",timeoutTicks=4000)
    public static void bennyAndWaltNeverFallToNothing(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"campfloors")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,4);
                for(int i=0;i<2;i++){for(int w:new int[]{LowryPeople.BENNY,LowryPeople.WALT}){LowryBox.need(b,w,0);LowryHours.warmth(b,w,0);}dawns(f,1);}
                for(int w:new int[]{LowryPeople.BENNY,LowryPeople.WALT}){
                    h.assertFalse(LowryDeaths.gone(b,w),LowryTexts.NAMES[w]+" lives");
                    h.assertTrue(LowryBox.need(b,w)>=1&&LowryHours.warmth(b,w)>=1,LowryTexts.NAMES[w]+" above nothing: "+LowryBox.need(b,w)+", "+LowryHours.warmth(b,w));}})
            .thenSucceed();
    }
    /** Lets the copy go from memory (which saves it) and then takes the camp's keys out of what was saved, as a stay saved before
     * 0.4.788 would have it. */
    static void asBefore(ServerLevel l,net.minecraft.core.BlockPos b){
        UntilEvening.forget(l,b);
        var all=LabyrinthData.get(l.getServer()).state("until_evening_ride");var t=all.getCompound(Long.toString(b.asLong()));
        for(var k:new String[]{"Warmth","Heat","Rationed","Quarter","Stage","Dying","Bodies","Stilled","DyingOf"})t.remove(k);
        all.put(Long.toString(b.asLong()),t);LabyrinthData.get(l.getServer()).setState("until_evening_ride",all);
    }
    /** A stay saved before the camp was simulated, its keys missing, comes back with warmth full, no fire lit and no second ration. */
    @GameTest(template="empty",batch="until_evening_camp_old_save",timeoutTicks=4000)
    public static void aStaySavedBeforeKeepsItsMorning(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"campoldsave")
            .thenExecute(()->{var b=f.base(P);dawns(f,2);
                asBefore(l,b);var own=f.own(c[0],P);UntilEvening.arrive(c[0],b,own);LiteraryVignettes.save(f.data(),c[0].getUUID(),P,own);
                h.assertTrue(UntilEvening.running(b)&&UntilEvening.day(b)==2,"back on day 4");
                for(int w=0;w<6;w++)h.assertTrue(LowryHours.warmth(b,w)==LowryCamp.MAX,"warm: "+w);
                h.assertTrue(LowryFire.heat(b)==-1,"no fire lit");
                h.assertFalse(LowryRation.due(b),"no second ration for a morning the old dawn set out");})
            .thenSucceed();
    }
    /** The camp is kept with the stay: a copy let go from memory mid-day comes back with the quarter it had reached, the dying still
     * dying, the bodies where they were, and warmth as it was. */
    @GameTest(template="empty",batch="until_evening_camp_kept",timeoutTicks=4000)
    public static void theCampIsKeptWhenTheCopyIsForgotten(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var q=new int[1];
        UntilEveningPeopleTests.inside(h,f,c,"campkept")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,4);LowryBox.need(b,LowryPeople.TRAN,1);UntilEvening.skip(l,b,2*LowryHours.QUARTER);})
            .thenWaitUntil(()->h.assertTrue(LowryHours.body(f.base(P),LowryPeople.TRAN),"Mrs. Tran's body"))
            .thenExecute(()->{var b=f.base(P);LowryBox.need(b,LowryPeople.ODILE,1);UntilEvening.skip(l,b,2*LowryHours.QUARTER);})
            .thenWaitUntil(()->h.assertTrue(LowryHours.dying(f.base(P),LowryPeople.ODILE),"Odile dying"))
            .thenExecute(()->{var b=f.base(P);LowryHours.warmth(b,LowryPeople.RO,9);q[0]=LowryHours.quarter(b);h.assertTrue(q[0]==4,"the day's quarters passed: "+q[0]);
                again(f,c[0]);
                h.assertTrue(LowryHours.quarter(b)==q[0],"the same quarter: "+LowryHours.quarter(b));
                h.assertTrue(LowryHours.body(b,LowryPeople.TRAN)&&LowryDeaths.gone(b,LowryPeople.TRAN),"her body kept");
                h.assertTrue(LowryHours.dying(b,LowryPeople.ODILE)&&!LowryDeaths.gone(b,LowryPeople.ODILE),"still dying");
                h.assertTrue(LowryHours.warmth(b,LowryPeople.RO)==9,"Ro's warmth: "+LowryHours.warmth(b,LowryPeople.RO));})
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.ODILE)&&LowryHours.body(f.base(P),LowryPeople.ODILE),"and she dies after"))
            .thenSucceed();
    }

    /** The camp lights its bin as the power goes, and it burns down a quarter at a time: embers, then out; what is burned lights it again. */
    @GameTest(template="empty",batch="until_evening_camp_burns_down",timeoutTicks=4000)
    public static void theFireBurnsDown(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningFireTests.toSeventeen(h,f,c,"burns_down")
            .thenIdle(25)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryFire.heat(b)==2&&bin(f)==2,"embers on the morning of day 17: "+LowryFire.heat(b)+", "+bin(f));
                UntilEveningFireTests.holding(c[0],new net.minecraft.world.item.ItemStack(LowryRegistry.PAPERBACK.get()));
                h.assertTrue(UntilEveningFireTests.use(f,c[0],UntilEveningFireTests.ours(f)),"burned");
                h.assertTrue(LowryFire.heat(b)==4&&bin(f)==1,"lit: "+LowryFire.heat(b)+", "+bin(f));
                UntilEvening.skip(f.level(P),b,2*LowryHours.QUARTER);})
            .thenIdle(25)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryFire.heat(b)==2&&bin(f)==2,"embers again: "+LowryFire.heat(b)+", "+bin(f));
                UntilEvening.skip(f.level(P),b,2*LowryHours.QUARTER);})
            .thenIdle(25)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryFire.heat(b)==0&&bin(f)==0,"out: "+LowryFire.heat(b)+", "+bin(f));
                UntilEveningFireTests.holding(c[0],new net.minecraft.world.item.ItemStack(LowryRegistry.PAPERBACK.get()));
                h.assertTrue(UntilEveningFireTests.use(f,c[0],UntilEveningFireTests.ours(f)),"burned in the cold bin");
                h.assertTrue(LowryFire.heat(b)==2&&bin(f)==2,"lit again: "+LowryFire.heat(b)+", "+bin(f));})
            .thenSucceed();
    }
    /** Away from the fire the six grow cold a quarter at a time, and a thing burned warms them again. */
    @GameTest(template="empty",batch="until_evening_camp_cold_comes",timeoutTicks=4000)
    public static void theColdComesAwayFromTheFire(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningFireTests.toSeventeen(h,f,c,"cold_comes")
            .thenExecute(()->{var b=f.base(P);LowryFire.heat(b,0);for(int w=0;w<6;w++)LowryHours.warmth(b,w,LowryCamp.MAX);
                UntilEvening.skip(f.level(P),b,LowryHours.QUARTER);})
            .thenIdle(3)
            .thenExecute(()->{var b=f.base(P);
                for(int w=0;w<6;w++)h.assertTrue(LowryHours.warmth(b,w)==LowryCamp.MAX-LowryCamp.COLD_FALL,"colder: "+LowryHours.warmth(b,w));
                UntilEveningFireTests.holding(c[0],new net.minecraft.world.item.ItemStack(LowryRegistry.PAPERBACK.get()));
                h.assertTrue(UntilEveningFireTests.use(f,c[0],UntilEveningFireTests.ours(f)),"burned");
                UntilEvening.skip(f.level(P),b,LowryHours.QUARTER);})
            .thenIdle(3)
            .thenExecute(()->{var b=f.base(P);
                for(int w=0;w<6;w++)h.assertTrue(LowryHours.warmth(b,w)==LowryCamp.MAX,"warm again: "+LowryHours.warmth(b,w));
                h.assertTrue(LowryFire.heat(b)==LowryCamp.HEAT_PER-1,"burning down: "+LowryFire.heat(b));})
            .thenSucceed();
    }
    /** The cold kills as hunger does: at nothing, one of the six is dying, and still a little after. */
    @GameTest(template="empty",batch="until_evening_camp_cold_kills",timeoutTicks=4000)
    public static void theColdCanKill(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningFireTests.toSeventeen(h,f,c,"cold_kills")
            .thenExecute(()->{var b=f.base(P);LowryFire.heat(b,0);LowryHours.warmth(b,LowryPeople.TRAN,4);LowryBox.need(b,LowryPeople.TRAN,20);
                UntilEvening.skip(f.level(P),b,LowryHours.QUARTER);})
            .thenIdle(3)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryHours.dying(b,LowryPeople.TRAN)&&!LowryDeaths.gone(b,LowryPeople.TRAN),"dying");})
            .thenIdle(LowryHours.STILL+5)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryDeaths.gone(b,LowryPeople.TRAN)&&LowryDeaths.cause(b,LowryPeople.TRAN)==LowryDeaths.COLD&&LowryHours.body(b,LowryPeople.TRAN),
                    "gone of the cold, and her body left: "+LowryDeaths.cause(b,LowryPeople.TRAN));})
            .thenSucceed();
    }
    /** Day 19 runs no hours: nobody's food or warmth moves, nobody dies of either, and Benny's fire burns whatever it was given. */
    @GameTest(template="empty",batch="until_evening_camp_nineteen",timeoutTicks=4000)
    public static void dayNineteenRunsNoHours(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningFireTests.toSeventeen(h,f,c,"nineteen")
            .thenExecute(()->{var b=f.base(P);LowryFire.heat(b,40);UntilEvening.dawnNow(f.level(P),b);
                h.assertTrue(UntilEvening.day(b)==7,"day 19");if(c[0].isSleeping())c[0].stopSleeping();
                LowryFire.heat(b,0);
                for(int w:new int[]{LowryPeople.ODILE,LowryPeople.TRAN}){LowryBox.need(b,w,1);LowryHours.warmth(b,w,1);}
                UntilEvening.skip(f.level(P),b,3*LowryHours.QUARTER);})
            .thenIdle(25)
            .thenExecute(()->{var b=f.base(P);
                for(int w:new int[]{LowryPeople.ODILE,LowryPeople.TRAN})
                    h.assertTrue(LowryBox.need(b,w)==1&&LowryHours.warmth(b,w)==1&&!LowryHours.dying(b,w)&&!LowryDeaths.gone(b,w),
                        LowryTexts.NAMES[w]+" as they were: "+LowryBox.need(b,w)+", "+LowryHours.warmth(b,w));
                h.assertTrue(bin(f)==1,"Benny's fire: "+bin(f));})
            .thenSucceed();
    }
    /** The reader's camp's bin's stage. */
    static int bin(LiteraryTests.Fixture f){return LowryBlock.stage(f.level(P).getBlockState(UntilEveningFireTests.ours(f)));}

    /** How each of the six is shows in their painting, changed only while nobody looks: their own when well, thinner when hungry, thin
     * when weak or worse. */
    @GameTest(template="empty",batch="until_evening_camp_painting",timeoutTicks=4000)
    public static void thePaintingFollowsHowTheyAre(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"painting")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,4);LowryBox.need(b,LowryPeople.DANIEL,20);LowryBox.need(b,LowryPeople.WALT,5);away(f,c[0]);})
            .thenIdle(40)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(painted(f,LowryPeople.DANIEL)==0,"Daniel well, in his own: "+painted(f,LowryPeople.DANIEL));
                h.assertTrue(painted(f,LowryPeople.WALT)==2,"Walt weak, thin: "+painted(f,LowryPeople.WALT));
                UntilEvening.toDay(l,b,2);LowryBox.need(b,LowryPeople.DANIEL,8);away(f,c[0]);})
            .thenIdle(40)
            .thenExecute(()->h.assertTrue(painted(f,LowryPeople.DANIEL)==1,"Daniel hungry, thinner: "+painted(f,LowryPeople.DANIEL)))
            .thenSucceed();
    }
    /** The reader in the aisle, facing the bay doors, the waiting room at their back. */
    static void away(LiteraryTests.Fixture f,ServerPlayer p){var b=f.base(P);if(p.isSleeping())p.stopSleeping();p.teleportTo(f.level(P),b.getX()+4.5,b.getY(),b.getZ()-158.5,java.util.Set.of(),0,0);}
    /** Which painting one of them is in (their actor's marks' low two bits), or -1 if they are not there. */
    static int painted(LiteraryTests.Fixture f,int who){var a=LowryPeople.find(f.level(P),f.base(P),who);return a==null?-1:a.marks()&3;}
    /** The camp's stage: a fed camp is held two below the day's highest, a starved one is at it. */
    @GameTest(template="empty",batch="until_evening_camp_stage",timeoutTicks=4000)
    public static void aFedCampIsLowerThanAStarvedOne(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"stage")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(f.level(P),b,5);
                for(int w=0;w<6;w++)LowryBox.need(b,w,20);
                h.assertTrue(LowryHours.stage(b)==2,"a fed camp on day 14: "+LowryHours.stage(b));
                for(int w=0;w<6;w++)LowryBox.need(b,w,2);
                var box=LowryBox.box(b);if(box!=null)box.clearContent();
                h.assertTrue(LowryHours.stage(b)==4,"a starved one: "+LowryHours.stage(b));})
            .thenSucceed();
    }
    /** Each of the six holds each reader apart: fed by one, robbed by the other. */
    @GameTest(template="empty",batch="until_evening_camp_regard",timeoutTicks=4000)
    public static void regardForEachReaderApart(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"regard")
            .thenExecute(()->UntilEveningBoxTests.toDayFour(f))
            .thenExecute(()->{var b=f.base(P);var a=c[0];var o=c[1];
                a.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,UntilEveningBoxTests.lent(f,a,LowryThings.Food.CRACKERS,0));
                UntilEveningPeopleTests.talkTo(f,a,LowryPeople.DANIEL);
                h.assertTrue(LowryRegard.of(b,a.getUUID(),LowryPeople.DANIEL)==LowryCamp.GIVEN,"fed: "+LowryRegard.of(b,a.getUUID(),LowryPeople.DANIEL));
                h.assertTrue(LowryRegard.of(b,o.getUUID(),LowryPeople.DANIEL)==0,"not by the other: "+LowryRegard.of(b,o.getUUID(),LowryPeople.DANIEL));
                h.assertFalse(LowryBox.share(b,LowryPeople.BENNY).isEmpty(),"Benny has his share");
                o.setShiftKeyDown(true);UntilEveningPeopleTests.talkTo(f,o,LowryPeople.BENNY);o.setShiftKeyDown(false);
                h.assertTrue(LowryRegard.of(b,o.getUUID(),LowryPeople.BENNY)==LowryCamp.ROBBED,"robbed: "+LowryRegard.of(b,o.getUUID(),LowryPeople.BENNY));
                h.assertTrue(LowryRegard.of(b,a.getUUID(),LowryPeople.BENNY)==0,"not by the one who fed Daniel");})
            .thenSucceed();
    }

    /** On day 2 Odile hands the count to the reader nearest her, once. */
    @GameTest(template="empty",batch="until_evening_camp_count_handed",timeoutTicks=4000)
    public static void odileHandsOverTheCount(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"count")
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(f.level(P),b);h.assertTrue(UntilEvening.day(b)==1,"day 2");for(var p:c)if(p.isSleeping())p.stopSleeping();})
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.ODILE),"Odile in her seat"))
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);var o=LowryPeople.find(l,b,LowryPeople.ODILE);
                c[0].teleportTo(l,o.getX()+(o.getX()-b.getX()<0?1:-1),o.getY(),o.getZ(),java.util.Set.of(),0,0);
                c[1].teleportTo(l,b.getX()+14.5,b.getY(),b.getZ()-158.5,java.util.Set.of(),0,0);
                UntilEvening.skip(l,b,LowryCount.AT);})
            .thenWaitUntil(()->h.assertTrue(LowryCount.handed(f.base(P)),"handed"))
            .thenExecute(()->{var o=LowryPeople.find(f.level(P),f.base(P),LowryPeople.ODILE);
                h.assertTrue(counts(c[0])==1&&counts(c[1])==0,"to the nearer reader: "+counts(c[0])+", "+counts(c[1]));
                h.assertTrue(o!=null&&o.saidWithin(LowryTexts.COUNT_HANDED,100),"Odile said so");})
            .thenIdle(40)
            .thenExecute(()->h.assertTrue(counts(c[0])==1&&counts(c[1])==0,"only once: "+counts(c[0])+", "+counts(c[1])))
            .thenSucceed();
    }
    /** How many counts a reader carries. */
    static int counts(ServerPlayer p){return UntilEveningTradeTests.count(p,LowryRegistry.COUNT.get());}
    /** The page the count opens on, as text, read by {@code p} from what they hold. */
    static String page(ServerPlayer p){
        LowryCount.read(p,net.minecraft.world.InteractionHand.MAIN_HAND);
        var book=p.getMainHandItem().get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT);
        if(book==null)return "";var out=new StringBuilder();for(var pg:book.pages())out.append(pg.raw().getString()).append('\n');return out.toString();
    }
    /** The count says how each of the six is, who is gone and on what day, and what is in the box. */
    @GameTest(template="empty",batch="until_evening_camp_count_says",timeoutTicks=4000)
    public static void theCountSaysHowTheyAre(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"count_says")
            .thenExecute(()->{var b=f.base(P);dawns(f,3);LowryBox.need(b,LowryPeople.ODILE,0);dawns(f,1);if(c[0].isSleeping())c[0].stopSleeping();
                h.assertTrue(LowryDeaths.diedOn(b,LowryPeople.ODILE)==4,"Odile gone on day 10: "+LowryDeaths.diedOn(b,LowryPeople.ODILE));
                LowryBox.need(b,LowryPeople.WALT,5);UntilEveningTheftTests.topUp(f,c[0],6);
                c[0].setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(LowryRegistry.COUNT.get()));
                var text=page(c[0]);
                h.assertTrue(text.contains("Walt - weak"),"Walt weak: "+text);
                h.assertTrue(text.contains("Odile - gone, day 10"),"Odile gone: "+text);
                h.assertTrue(text.contains("In Odile's hand to day 10. In yours after."),"whose hand: "+text);
                h.assertTrue(text.contains("In the box:"),"the box: "+text);})
            .thenSucceed();
    }
    /** The count passes from hand to hand: dropped by one reader and picked up by the other, it opens for them, the same. */
    @GameTest(template="empty",batch="until_evening_camp_count_any",timeoutTicks=4000)
    public static void anyReaderCanReadIt(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var first=new String[1];
        UntilEveningPeopleTests.insideAll(h,f,c,"count_any")
            .thenExecute(()->{var p=c[0];var d=f.data();var own=f.own(p,P);
                p.getInventory().selected=0;p.getInventory().setItem(0,net.minecraft.world.item.ItemStack.EMPTY);
                LowryThings.lend(p,new net.minecraft.world.item.ItemStack(LowryRegistry.COUNT.get()),own.getLong("LowryRun"),own);LiteraryVignettes.save(d,p.getUUID(),P,own);
                int slot=-1;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(LowryRegistry.COUNT.get()))slot=i;
                h.assertTrue(slot>=0,"the count in hand");if(slot!=0){inv.setItem(0,inv.getItem(slot));inv.setItem(slot,net.minecraft.world.item.ItemStack.EMPTY);}
                first[0]=page(p);
                // Dropped as a reader drops a thing, and touched by the other, as a walk over it would.
                var l=f.level(P);var item=new net.minecraft.world.entity.item.ItemEntity(l,p.getX(),p.getY(),p.getZ(),inv.getItem(0).copy());inv.setItem(0,net.minecraft.world.item.ItemStack.EMPTY);
                var toss=new net.neoforged.neoforge.event.entity.item.ItemTossEvent(item,p);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(toss);
                h.assertFalse(toss.isCanceled(),"the count can be set down");
                l.addFreshEntity(item);item.setNoPickUpDelay();c[1].teleportTo(l,p.getX(),p.getY(),p.getZ(),java.util.Set.of(),0,0);item.playerTouch(c[1]);})
            .thenWaitUntil(()->h.assertTrue(counts(c[1])==1&&counts(c[0])==0,"picked up by the other: "+counts(c[1])+", "+counts(c[0])))
            .thenExecute(()->{var p=c[1];var inv=p.getInventory();
                for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(LowryRegistry.COUNT.get())){var s=inv.getItem(i);inv.setItem(i,net.minecraft.world.item.ItemStack.EMPTY);p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,s);break;}
                var text=page(p);
                h.assertTrue(!first[0].isEmpty()&&text.equals(first[0]),"the same page: "+text+" / "+first[0]);})
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ Task 6: the ration
    /** Two dawns into day 4, with nobody setting the ration. */
    static void toFour(LiteraryTests.Fixture f,ServerPlayer... c){
        var l=f.level(P);UntilEvening.dawnNow(l,f.base(P));UntilEvening.dawnNow(l,f.base(P));for(var p:c)if(p.isSleeping())p.stopSleeping();
    }
    /** On day 4 a hand on the camp's box is shown the ration, and nothing opens; once it is set, the box opens as before. */
    @GameTest(template="empty",batch="until_evening_camp_ration_panel",timeoutTicks=4000)
    public static void theBoxOpensThePanelInTheMorning(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"ration_panel")
            .thenExecute(()->{toFour(f,c);var p=c[0];var b=f.base(P);var at=UntilEveningBoxTests.box(f);
                h.assertTrue(UntilEvening.day(b)==2&&LowryRation.due(b),"due on day 4");
                p.teleportTo(f.level(P),at.getX()+1.5,at.getY(),at.getZ()+.5,java.util.Set.of(),90,30);
                h.assertTrue(UntilEveningBoxTests.open(f,p),"the hand taken");
                h.assertTrue(p.containerMenu==p.inventoryMenu,"the ration, not the box");
                LowryRation.setOut(f.level(P),b);h.assertFalse(LowryRation.due(b),"set out");
                h.assertTrue(UntilEveningBoxTests.open(f,p)&&p.containerMenu!=p.inventoryMenu,"the box opens as before");
                p.closeContainer();})
            .thenSucceed();
    }
    /** The reader sets the ration as they will: three to the boy, one to his mother, two for themselves and nothing to anyone else. Each
     * takes it as it was given. */
    @GameTest(template="empty",batch="until_evening_camp_ration_set",timeoutTicks=4000)
    public static void theReaderSetsTheRation(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"ration_set")
            .thenExecute(()->{toFour(f,c);var p=c[0];var b=f.base(P);var box=LowryBox.box(b);
                int was=LowryBox.count(box),had=UntilEveningBoxTests.held(p),me=LowryRation.id(b,p.getUUID());
                h.assertTrue(me==100,"the reader's row: "+me);
                LowryRation.set(p,2,new int[]{LowryPeople.DANIEL,LowryPeople.TRAN,me},new int[]{3,1,2});
                h.assertTrue(UntilEveningBoxTests.things(f,LowryPeople.DANIEL)==3&&UntilEveningBoxTests.things(f,LowryPeople.TRAN)==1,"Daniel three, Mrs. Tran one: "+UntilEveningBoxTests.things(f,LowryPeople.DANIEL)+", "+UntilEveningBoxTests.things(f,LowryPeople.TRAN));
                h.assertTrue(UntilEveningBoxTests.held(p)==had+2,"two in the reader's hands: "+had+" to "+UntilEveningBoxTests.held(p));
                h.assertTrue(LowryBox.count(box)==was-6,"six from the box: "+was+" to "+LowryBox.count(box));
                h.assertTrue(LowryRegard.of(b,p.getUUID(),LowryPeople.DANIEL)==LowryCamp.MORE,"the boy given more: "+LowryRegard.of(b,p.getUUID(),LowryPeople.DANIEL));
                h.assertTrue(LowryRegard.of(b,p.getUUID(),LowryPeople.WALT)==LowryCamp.SHORT,"Walt left short: "+LowryRegard.of(b,p.getUUID(),LowryPeople.WALT));
                h.assertFalse(LowryRation.due(b),"set");
                again(f,p);h.assertFalse(LowryRation.due(b),"still set when the copy comes back");})
            .thenSucceed();
    }
    /** Nobody sets it: a sixth of the way into the day Odile does, as she always has, and tells the reader where theirs is. */
    @GameTest(template="empty",batch="until_evening_camp_ration_odile",timeoutTicks=4000)
    public static void odileSetsItIfNobodyDoes(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"ration_odile")
            .thenExecute(()->{UntilEveningQuartersTests.told(c[0]);toFour(f,c);
                var told=UntilEveningQuartersTests.told(c[0]);h.assertTrue(told.contains(LowryTexts.RATION_DUE),"told it is to be shared out: "+told);
                h.assertTrue(UntilEveningBoxTests.held(c[0])==0&&UntilEveningBoxTests.things(f,LowryPeople.DANIEL)==0,"nothing set out at the dawn");
                UntilEvening.skip(f.level(P),f.base(P),LowryRation.BY);})
            .thenWaitUntil(()->h.assertFalse(LowryRation.due(f.base(P)),"set out"))
            .thenExecute(()->{
                for(int w:new int[]{LowryPeople.DANIEL,LowryPeople.TRAN,LowryPeople.BENNY,LowryPeople.RO})h.assertTrue(UntilEveningBoxTests.things(f,w)==2,"two for "+w+": "+UntilEveningBoxTests.things(f,w));
                h.assertTrue(UntilEveningBoxTests.things(f,LowryPeople.WALT)==4,"four for Walt: "+UntilEveningBoxTests.things(f,LowryPeople.WALT));
                h.assertTrue(UntilEveningBoxTests.things(f,LowryPeople.ODILE)==0,"none for Odile");
                h.assertTrue(UntilEveningBoxTests.held(c[0])==2,"two in the reader's hands: "+UntilEveningBoxTests.held(c[0]));
                var told=UntilEveningQuartersTests.told(c[0]);h.assertTrue(told.contains(LowryTexts.SHARE),"told where it is: "+told);
                var box=LowryBox.box(f.base(P));h.assertTrue(box!=null&&LowryBox.count(box)==26,"twenty-six left: "+(box==null?"none":LowryBox.count(box)));})
            .thenSucceed();
    }
    /** Without Odile, nobody setting it: the hungriest take what there is, one each in turn, and the readers get nothing. */
    @GameTest(template="empty",batch="until_evening_camp_ration_hungriest",timeoutTicks=4000)
    public static void withoutOdileTheHungriestTake(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var had=new int[1];
        UntilEveningPeopleTests.inside(h,f,c,"ration_hungriest")
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);
                UntilEvening.dawnNow(l,b);LowryBox.need(b,LowryPeople.ODILE,0);UntilEvening.dawnNow(l,b);if(c[0].isSleeping())c[0].stopSleeping();
                h.assertTrue(UntilEvening.day(b)==2&&LowryDeaths.gone(b,LowryPeople.ODILE),"Odile gone on day 4");
                for(int w=0;w<6;w++)LowryBox.need(b,w,12);LowryBox.need(b,LowryPeople.DANIEL,3);LowryBox.need(b,LowryPeople.RO,9);
                var box=LowryBox.box(b);while(LowryBox.count(box)>3)LowryBox.take(box);
                var told=UntilEveningQuartersTests.told(c[0]);h.assertTrue(told.contains(LowryTexts.RATION_DUE_LEFT)&&!told.contains(LowryTexts.RATION_DUE),"told, without her name: "+told);
                had[0]=UntilEveningBoxTests.held(c[0]);UntilEvening.skip(l,b,LowryRation.BY);})
            .thenWaitUntil(()->h.assertFalse(LowryRation.due(f.base(P)),"set out"))
            .thenExecute(()->{
                for(int w:new int[]{LowryPeople.DANIEL,LowryPeople.RO,LowryPeople.WALT})h.assertTrue(UntilEveningBoxTests.things(f,w)==1,"one for "+w+": "+UntilEveningBoxTests.things(f,w));
                for(int w:new int[]{LowryPeople.TRAN,LowryPeople.BENNY,LowryPeople.ODILE})h.assertTrue(UntilEveningBoxTests.things(f,w)==0,"none for "+w+": "+UntilEveningBoxTests.things(f,w));
                h.assertTrue(UntilEveningBoxTests.held(c[0])==had[0],"none for the reader");
                h.assertTrue(LowryBox.count(LowryBox.box(f.base(P)))==0,"the box empty");})
            .thenSucceed();
    }
    /** Two readers set it: only the first is kept; the second is told it is already out. A set for yesterday is refused. */
    @GameTest(template="empty",batch="until_evening_camp_ration_first",timeoutTicks=4000)
    public static void onlyTheFirstSetsIt(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"ration_first")
            .thenExecute(()->{toFour(f,c);var b=f.base(P);var box=LowryBox.box(b);int was=LowryBox.count(box);
                UntilEveningQuartersTests.told(c[1]);
                LowryRation.set(c[1],1,new int[]{LowryPeople.DANIEL},new int[]{1});
                h.assertTrue(UntilEveningQuartersTests.told(c[1]).contains(LowryTexts.RATION_SET),"yesterday's refused");
                h.assertTrue(LowryBox.count(box)==was&&LowryRation.due(b),"nothing taken, still due");
                LowryRation.set(c[0],2,new int[]{LowryPeople.DANIEL},new int[]{2});
                LowryRation.set(c[1],2,new int[]{LowryPeople.TRAN},new int[]{2});
                h.assertTrue(UntilEveningQuartersTests.told(c[1]).contains(LowryTexts.RATION_SET),"the second told it is out");
                h.assertTrue(LowryBox.count(box)==was-2,"only the first's taken: "+was+" to "+LowryBox.count(box));
                h.assertTrue(UntilEveningBoxTests.things(f,LowryPeople.DANIEL)==2&&UntilEveningBoxTests.things(f,LowryPeople.TRAN)==0,"the first's shares");})
            .thenSucceed();
    }
    /** A ration the box cannot fill, a share below nothing, one person twice or a row that is not there: each refused whole. */
    @GameTest(template="empty",batch="until_evening_camp_ration_refused",timeoutTicks=4000)
    public static void aRationTheBoxCannotFillIsRefused(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"ration_refused")
            .thenExecute(()->{toFour(f,c);var p=c[0];var b=f.base(P);var box=LowryBox.box(b);int was=LowryBox.count(box);
                int[][][] sets={{{LowryPeople.DANIEL},{was+1}},{{LowryPeople.DANIEL,LowryPeople.TRAN},{-1,2}},{{LowryPeople.DANIEL,LowryPeople.DANIEL},{1,1}},{{99},{1}}};
                for(var s:sets){UntilEveningQuartersTests.told(p);LowryRation.set(p,2,s[0],s[1]);
                    h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.RATION_WRONG),"refused: "+java.util.Arrays.toString(s[0])+" "+java.util.Arrays.toString(s[1]));
                    h.assertTrue(LowryBox.count(box)==was&&UntilEveningBoxTests.things(f,LowryPeople.DANIEL)==0&&LowryRation.due(b),"nothing taken");}})
            .thenSucceed();
    }
    /** A reader at Rudd's table has no row in the ration, and a set naming them is refused. */
    @GameTest(template="empty",batch="until_evening_camp_ration_table",timeoutTicks=4000)
    public static void aReaderAtTheTableHasNoRow(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"ration_table")
            .thenExecute(()->{toFour(f,c);var b=f.base(P);LowryStaff.seat(b,c[1].getUUID());
                int mine=LowryRation.id(b,c[0].getUUID()),theirs=LowryRation.id(b,c[1].getUUID());
                var ids=java.util.Arrays.stream(LowryRation.ids(f.level(P),b)).boxed().toList();
                h.assertTrue(ids.contains(mine)&&!ids.contains(theirs)&&theirs>=100,"a row for the one not at the table only: "+ids+", "+mine+", "+theirs);
                UntilEveningQuartersTests.told(c[0]);LowryRation.set(c[0],2,new int[]{theirs},new int[]{1});
                h.assertTrue(UntilEveningQuartersTests.told(c[0]).contains(LowryTexts.RATION_WRONG),"refused");
                h.assertTrue(LowryRation.due(b),"still due");})
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ the final review of part 1
    /** Readers who lie down before midday end the day early, and it is the same day as one played out: the camp eats at its midday,
     * before the second quarter's fall, and Mrs. Tran, fed from her lap, lives to the morning. */
    @GameTest(template="empty",batch="until_evening_camp_early_night",timeoutTicks=4000)
    public static void anEarlyNightKeepsTheMidday(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"campearlynight")
            .thenExecute(()->{var b=f.base(P);toFour(f,c);LowryBox.need(b,LowryPeople.TRAN,2);
                LowryRation.set(c[0],UntilEvening.day(b),new int[]{LowryPeople.TRAN},new int[]{4});
                h.assertFalse(LowryBox.share(b,LowryPeople.TRAN).isEmpty(),"in her lap");
                UntilEvening.dawnNow(l,b);
                h.assertFalse(LowryDeaths.gone(b,LowryPeople.TRAN)||LowryHours.body(b,LowryPeople.TRAN),"alive in the morning");
                h.assertTrue(LowryBox.need(b,LowryPeople.TRAN)>0,"fed: "+LowryBox.need(b,LowryPeople.TRAN));})
            .thenSucceed();
    }
    /** One who reaches nothing dies of what gave out first, though they are fed in their last words; and the account says it was in the
     * day, not in the night before. */
    @GameTest(template="empty",batch="until_evening_camp_cause",timeoutTicks=4000)
    public static void theCauseIsWhatGaveOutFirst(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"campcause")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,4);LowryBox.need(b,LowryPeople.ODILE,1);UntilEvening.skip(l,b,2*LowryHours.QUARTER);})
            .thenWaitUntil(()->h.assertTrue(LowryHours.dying(f.base(P),LowryPeople.ODILE),"dying"))
            .thenExecute(()->LowryBox.need(f.base(P),LowryPeople.ODILE,12))
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.ODILE),"gone"))
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.ODILE)==LowryDeaths.HUNGER,"of hunger: "+LowryDeaths.cause(b,LowryPeople.ODILE));
                var g=LowryAccount.camp(b).getIntArray(Integer.toString(LowryPeople.ODILE));
                // 0.4.799: a fourth number, where they lie; they died in their seat and lie there.
                h.assertTrue(g.length==4&&g[0]==4&&g[1]==LowryDeaths.HUNGER&&g[2]==1&&g[3]==LowryScenes.SEAT,"recorded as in the day: "+java.util.Arrays.toString(g));})
            .thenSucceed();
    }
    /** The account: a death in the waking day is on its day; one found in the morning, in the night before it. */
    @GameTest(template="empty",batch="until_evening_camp_account_day",timeoutTicks=200)
    public static void theAccountSaysWhenInTheDay(GameTestHelper h){
        var own=new net.minecraft.nbt.CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"ate_at_lowry");
        var camp=new net.minecraft.nbt.CompoundTag();camp.putIntArray(Integer.toString(LowryPeople.ODILE),new int[]{4,LowryDeaths.HUNGER,1});
        camp.putIntArray(Integer.toString(LowryPeople.TRAN),new int[]{5,LowryDeaths.COLD});own.put("Camp",camp);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("Odile starved on day 10."),"in the day: "+all);
        h.assertTrue(all.contains("The cold took Mrs. Tran in the night before day 14."),"in the night: "+all);
        h.succeed();
    }
    /** One still in their last words when the night comes is still as it comes, on the day they spoke, and is not found again in the
     * morning. */
    @GameTest(template="empty",batch="until_evening_camp_nightfall",timeoutTicks=4000)
    public static void lastWordsAtNightfallEndThatDay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"campnightfall")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,4);LowryBox.need(b,LowryPeople.ODILE,1);UntilEvening.skip(l,b,2*LowryHours.QUARTER);})
            .thenWaitUntil(()->h.assertTrue(LowryHours.dying(f.base(P),LowryPeople.ODILE),"dying"))
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(l,b);
                h.assertTrue(LowryDeaths.gone(b,LowryPeople.ODILE)&&LowryDeaths.diedOn(b,LowryPeople.ODILE)==4,"on day 10: "+LowryDeaths.diedOn(b,LowryPeople.ODILE));})
            .thenSucceed();
    }
    /** A day 2 that passes without Odile giving the count over (the readers lay down at once) is not the end of it: she gives it on the
     * next waking day. */
    @GameTest(template="empty",batch="until_evening_camp_count_later",timeoutTicks=4000)
    public static void theCountWaitsForAWakingDay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"countlater")
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(f.level(P),b);UntilEvening.dawnNow(f.level(P),b);
                h.assertTrue(UntilEvening.day(b)==2&&!LowryCount.handed(b),"day 4, not handed");if(c[0].isSleeping())c[0].stopSleeping();})
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.ODILE),"Odile in her seat"))
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);var o=LowryPeople.find(l,b,LowryPeople.ODILE);
                c[0].teleportTo(l,o.getX()+(o.getX()-b.getX()<0?1:-1),o.getY(),o.getZ(),java.util.Set.of(),0,0);
                UntilEvening.skip(l,b,LowryCount.AT);})
            .thenWaitUntil(()->h.assertTrue(LowryCount.handed(f.base(P)),"handed"))
            .thenExecute(()->h.assertTrue(counts(c[0])==1,"to the reader: "+counts(c[0])))
            .thenSucceed();
    }
    /** A stay saved before 0.4.788 after the power went comes back with its fire lit, not cold. */
    @GameTest(template="empty",batch="until_evening_camp_old_fire",timeoutTicks=4000)
    public static void anOldStayAfterThePowerKeepsItsFire(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningFireTests.toSeventeen(h,f,c,"campoldfire")
            .thenExecute(()->{var b=f.base(P);
                h.assertFalse(LowryFire.power(b),"the power gone");
                asBefore(l,b);var own=f.own(c[0],P);UntilEvening.arrive(c[0],b,own);LiteraryVignettes.save(f.data(),c[0].getUUID(),P,own);
                h.assertTrue(UntilEvening.running(b)&&UntilEvening.day(b)==6,"back on day 17");
                h.assertTrue(LowryFire.heat(b)>0,"the fire lit: "+LowryFire.heat(b));})
            .thenSucceed();
    }
    /** A ration that gives the six nothing at all, from a box with something in it, leaves each of them short. */
    @GameTest(template="empty",batch="until_evening_camp_nothing",timeoutTicks=4000)
    public static void givingTheCampNothingLeavesThemShort(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"campnothing")
            .thenExecute(()->{var b=f.base(P);toFour(f,c);
                LowryRation.set(c[0],UntilEvening.day(b),new int[0],new int[0]);
                h.assertFalse(LowryRation.due(b),"set, as nothing");
                for(int w=0;w<6;w++)h.assertTrue(LowryRegard.of(b,c[0].getUUID(),w)==LowryCamp.SHORT,"short: "+w+" "+LowryRegard.of(b,c[0].getUUID(),w));})
            .thenSucceed();
    }

    /** 0.4.826: two readers, one out in the snow as Odile sets out the morning's ration: the one inside has their share, and nothing comes to
     * the one outside, nor is anything said to them of it. */
    @GameTest(template="empty",batch="until_evening_camp_snow",timeoutTicks=6000)
    public static void noShareOutInTheSnow(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var l=f.level(P);
        UntilEveningPeopleTests.insideAll(h,f,c,"campsnow")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),2))
            .thenWaitUntil(()->h.assertTrue(LowryBox.box(f.base(P))!=null,"the box"))
            .thenExecute(()->UntilEveningStaffTests.at(f,c[0],-20.5,-195.5))
            .thenWaitUntil(()->h.assertTrue(LowrySnow.in(f.base(P),c[0].getUUID()),"one of them in the snow"))
            .thenExecute(()->{NativeTestPlayers.flush(c[0]);NativeTestPlayers.messages(c[0]);UntilEvening.skip(l,f.base(P),LowryRation.BY-UntilEvening.dayTime(f.base(P)));})
            .thenWaitUntil(()->h.assertTrue(UntilEveningBoxTests.held(c[1])>0,"the share of the one inside"))
            .thenExecute(()->{h.assertTrue(UntilEveningBoxTests.held(c[0])==0,"a share in the hands of the one out in the snow: "+UntilEveningBoxTests.held(c[0]));
                NativeTestPlayers.flush(c[0]);var told=NativeTestPlayers.messages(c[0]);h.assertFalse(told.toString().contains(LowryTexts.SHARE),"told of it out there: "+told);})
            .thenSucceed();
    }

    /** 0.4.826: Ro, who has stolen for himself since day 7, starves as anyone would: at nothing by day he says his last words, and dies. */
    @GameTest(template="empty",batch="until_evening_camp_ro_starves",timeoutTicks=4000)
    public static void roCanStarve(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);int ro=LowryPeople.RO;
        UntilEveningPeopleTests.inside(h,f,c,"campro")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),4))
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,ro),"in his chair"))
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.allStrong(b);LowryTheft.doneToday(b);LowryRation.done(b);UntilEveningCarryTests.strong(b,ro,1);UntilEvening.skip(l,b,LowryHours.QUARTER*2);})
            .thenIdle(3)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryHours.dying(b,ro)||LowryDeaths.gone(b,ro),"with nothing left in him, he goes on at the edge of death: food "+LowryBox.need(b,ro));
                var a=LowryPeople.find(l,b,ro);h.assertTrue(a!=null&&a.saidWithin(LowryTexts.LAST_WORDS[ro],60),"his last words");})
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.cause(f.base(P),ro)==LowryDeaths.HUNGER,"dead of hunger"))
            .thenSucceed();
    }
}
