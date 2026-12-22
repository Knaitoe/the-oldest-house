package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.776, Until Evening, part 6 (docs/UNTIL_EVENING_0_4_776.md): from day 10 people die. The reader's camp dies of its hunger, each at
 * nothing; Benny never does; Walt goes in the night after day 17 whatever the reader does. Of the other camps, Ruth goes in the cold
 * before day 10, Gil after day 10 if he was beaten and nobody fed him. The dead are gone at a dawn, and someone says so.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningDeathTests {
    private UntilEveningDeathTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_death_odile") public static void odile(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_death_fed") public static void fed(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_death_boy") public static void boy(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_death_live") public static void live(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_death_walt") public static void walt(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_death_share") public static void share(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_death_ruth") public static void ruth(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_death_gil_fed") public static void gilFed(ServerLevel l){UntilEveningTests.close();}

    /** {@code n} dawns, each morning's ration set out as it would be with nobody setting it (LowryRation). */
    static void dawns(LiteraryTests.Fixture f,int n){for(int i=0;i<n;i++){UntilEvening.dawnNow(f.level(P),f.base(P));LowryRation.setOut(f.level(P),f.base(P));}}
    static boolean gone(LiteraryTests.Fixture f,int who){return LowryDeaths.gone(f.base(P),who);}
    /** The reader puts {@code n} crackers of the terminal's into {@code who}'s hand, one at a time. */
    static void give(LiteraryTests.Fixture f,ServerPlayer p,int who,int n){
        if(p.isSleeping())p.stopSleeping();
        for(int i=0;i<n;i++){p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,UntilEveningBoxTests.lent(f,p,LowryThings.Food.CRACKERS,0));UntilEveningPeopleTests.talkTo(f,p,who);}
    }

    /** Nobody feeds Odile, who gives her own share to Walt: at the dawn into day 10 she is found dead of hunger in her seat, and Walt says
     * so first. */
    @GameTest(template="empty",batch="until_evening_death_odile",timeoutTicks=4000)
    public static void odileGoesFirstIfNobodyFeedsHer(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var line=new String[1];
        UntilEveningPeopleTests.inside(h,f,c,"odile")
            .thenExecute(()->{
                dawns(f,3);var b=f.base(P);h.assertFalse(gone(f,LowryPeople.ODILE),"alive on day 7");
                dawns(f,1);
                h.assertTrue(gone(f,LowryPeople.ODILE),"gone on day 10");
                h.assertTrue(LowryDeaths.diedOn(b,LowryPeople.ODILE)==4&&LowryDeaths.cause(b,LowryPeople.ODILE)==LowryDeaths.HUNGER,"day 10, of hunger");
                // 0.4.788: her body stays where she sat (LowryHours).
                h.assertTrue(LowryHours.body(b,LowryPeople.ODILE),"her body stays");
                var spot=LowryPeople.spot(UntilEvening.people(b),LowryPeople.ODILE);h.assertTrue(spot!=null&&spot.gesture()==LowryPeople.DEAD,"still, in her seat");
                line[0]=LowryTexts.died(LowryPeople.ODILE);h.assertTrue(line[0]!=null,"a line for her");
                // The final review of part 6: no line names her that is not held to whether she lives (0.4.796: the pools' tags).
                for(int who=0;who<=LowryPeople.CLERK;who++)for(var st:LowryWords.Stretch.values())for(var k:LowryWords.POOLS)for(var said:LowryWords.pool(who,st,k))
                    h.assertFalse(who!=LowryPeople.ODILE&&LowryWords.text(said).contains("Odile")&&!said.contains("[+Odile]")&&!said.contains("[-Odile]"),who+" "+st+" "+k+": "+said);})
            .thenIdle(LowryPeople.TALK_GAP+40)
            .thenExecute(()->{var walt=LowryPeople.find(f.level(P),f.base(P),LowryPeople.WALT);h.assertTrue(walt!=null&&walt.saidWithin(line[0],100),"Walt says so: "+line[0]);})
            .thenSucceed();
    }

    /** Three things given to Odile on each of days 4 and 7 keep her alive into day 10. */
    @GameTest(template="empty",batch="until_evening_death_fed",timeoutTicks=4000)
    public static void feedingKeepsHer(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"fedodile")
            .thenExecute(()->{
                dawns(f,2);give(f,c[0],LowryPeople.ODILE,3);
                dawns(f,1);give(f,c[0],LowryPeople.ODILE,3);
                dawns(f,1);
                h.assertFalse(gone(f,LowryPeople.ODILE),"alive on day 10: gauge "+LowryBox.need(f.base(P),LowryPeople.ODILE));
                h.assertTrue(LowryPeople.find(f.level(P),f.base(P),LowryPeople.ODILE)!=null,"in her seat");})
            .thenSucceed();
    }

    /** The boy at nothing at the dawn into day 14 is gone, and his mother says so. */
    @GameTest(template="empty",batch="until_evening_death_boy",timeoutTicks=4000)
    public static void theBoyCanDie(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"boy")
            .thenExecute(()->{
                var b=f.base(P);dawns(f,4);h.assertFalse(gone(f,LowryPeople.DANIEL),"alive on day 10");
                LowryBox.need(b,LowryPeople.DANIEL,0);LowryBox.need(b,LowryPeople.TRAN,20);
                dawns(f,1);
                h.assertTrue(gone(f,LowryPeople.DANIEL)&&LowryDeaths.diedOn(b,LowryPeople.DANIEL)==5,"gone on day 14");
                h.assertFalse(gone(f,LowryPeople.TRAN),"his mother lives");})
            .thenIdle(LowryPeople.TALK_GAP+40)
            .thenExecute(()->{var tran=LowryPeople.find(f.level(P),f.base(P),LowryPeople.TRAN);
                h.assertTrue(tran!=null&&tran.saidWithin(LowryTexts.died(LowryPeople.DANIEL),100),"Mrs. Tran says so");})
            .thenSucceed();
    }

    /** Benny at nothing through three dawns from day 10 is still in his seat on day 19; 0.4.826: Ro, at nothing with him, does not see the
     * first of them. */
    @GameTest(template="empty",batch="until_evening_death_live",timeoutTicks=4000)
    public static void bennyLives(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"live")
            .thenExecute(()->{
                var b=f.base(P);dawns(f,4);
                for(int i=0;i<3;i++){LowryBox.need(b,LowryPeople.RO,0);LowryBox.need(b,LowryPeople.BENNY,0);dawns(f,1);}
                int who=LowryPeople.BENNY;h.assertTrue(UntilEvening.day(b)==UntilEvening.LAST,"day 19");
                h.assertFalse(gone(f,who),"Benny lives");
                h.assertTrue(LowryBox.need(b,who)>=1,"Benny never below one: "+LowryBox.need(b,who));
                h.assertTrue(UntilEveningPeopleTests.placed(f,who),"Benny in his seat");
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.RO)==LowryDeaths.HUNGER&&LowryDeaths.diedOn(b,LowryPeople.RO)==5,"Ro dead of hunger at the first dawn: "+LowryDeaths.cause(b,LowryPeople.RO)+", day "+LowryDeaths.diedOn(b,LowryPeople.RO));})
            .thenSucceed();
    }

    /** Walt at nothing lives through the dawn into day 17, and is gone at the dawn into day 19, of his sickness. */
    @GameTest(template="empty",batch="until_evening_death_walt",timeoutTicks=4000)
    public static void waltDiesAfterSeventeen(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"walt")
            .thenExecute(()->{
                var b=f.base(P);
                for(int i=0;i<6;i++){LowryBox.need(b,LowryPeople.WALT,0);dawns(f,1);}
                h.assertTrue(UntilEvening.day(b)==6&&!gone(f,LowryPeople.WALT),"alive on day 17");
                dawns(f,1);
                h.assertTrue(gone(f,LowryPeople.WALT)&&LowryDeaths.diedOn(b,LowryPeople.WALT)==7&&LowryDeaths.cause(b,LowryPeople.WALT)==LowryDeaths.SICK,"gone on day 19, sick");})
            .thenSucceed();
    }

    /** With Odile gone, the morning's shares leave her lap empty, and Walt has his own share only. */
    @GameTest(template="empty",batch="until_evening_death_share",timeoutTicks=4000)
    public static void theDeadHaveNoShare(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"share")
            .thenExecute(()->{
                var b=f.base(P);dawns(f,4);h.assertTrue(gone(f,LowryPeople.ODILE),"Odile gone");
                UntilEveningTheftTests.topUp(f,c[0],12);
                UntilEveningQuartersTests.told(c[0]);
                // 0.4.788: fed, so the boy lives to the next morning through the hours between (LowryHours).
                LowryBox.need(b,LowryPeople.DANIEL,LowryCamp.MAX);
                int had=UntilEveningBoxTests.held(c[0]);
                dawns(f,1);
                // The final review of part 6: the morning's word does not name her once she is gone. 0.4.788: without her, a ration nobody
                // sets is taken by the hungriest, and the reader has none (LowryRation).
                var told=UntilEveningQuartersTests.told(c[0]);
                h.assertTrue(told.contains(LowryTexts.RATION_DUE_LEFT)&&!told.contains(LowryTexts.RATION_DUE),"the ration, without her name: "+told);
                h.assertTrue(LowryBox.share(b,LowryPeople.ODILE).isEmpty(),"nothing in her lap");
                h.assertTrue(LowryBox.share(b,LowryPeople.WALT).size()==1,"Walt has one share: "+LowryBox.share(b,LowryPeople.WALT).size());
                h.assertTrue(LowryBox.share(b,LowryPeople.DANIEL).size()==1,"the boy has his");
                h.assertTrue(UntilEveningBoxTests.held(c[0])==had,"none for the reader: "+had+" to "+UntilEveningBoxTests.held(c[0]));})
            .thenSucceed();
    }

    /** Ruth is gone in the cold at the dawn into day 10, and Gil, beaten and fed nothing, at the dawn into day 14. */
    @GameTest(template="empty",batch="until_evening_death_ruth",timeoutTicks=4000)
    public static void ruthAndGil(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"ruth")
            .thenExecute(()->{
                var b=f.base(P);dawns(f,4);
                h.assertTrue(gone(f,LowryPeople.GANNETT_B)&&LowryDeaths.diedOn(b,LowryPeople.GANNETT_B)==4&&LowryDeaths.cause(b,LowryPeople.GANNETT_B)==LowryDeaths.COLD,"Ruth, in the cold");
                h.assertTrue(LowryWatch.gilHurt(b)==1&&LowryTrade.given(b,LowryPeople.GIL)==0,"Gil beaten and unfed");
                h.assertFalse(gone(f,LowryPeople.GIL),"Gil alive on day 10");
                dawns(f,1);
                h.assertTrue(gone(f,LowryPeople.GIL)&&LowryDeaths.diedOn(b,LowryPeople.GIL)==5,"Gil gone on day 14");})
            .thenSucceed();
    }

    /** Given one thing to eat, beaten Gil lives past day 14. */
    @GameTest(template="empty",batch="until_evening_death_gil_fed",timeoutTicks=4000)
    public static void gilFedLives(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"gilfed")
            .thenExecute(()->{
                var b=f.base(P);dawns(f,4);give(f,c[0],LowryPeople.GIL,1);
                h.assertTrue(LowryTrade.given(b,LowryPeople.GIL)==1,"one thing given");
                dawns(f,1);
                h.assertFalse(gone(f,LowryPeople.GIL),"Gil lives");})
            .thenSucceed();
    }
}
