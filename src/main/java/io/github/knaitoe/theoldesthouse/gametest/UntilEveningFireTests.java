package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.journal.JournalPage;
import io.github.knaitoe.theoldesthouse.journal.Journals;
import io.github.knaitoe.theoldesthouse.journal.TornPages;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.776, Until Evening, part 6 (docs/UNTIL_EVENING_0_4_776.md): the power goes in the night after day 14, and every light with it. On
 * day 17 a bin burns at each camp; the reader's camp's burns what it is given that will burn, a journal's torn page among them, which is
 * gone for good. With too little burned, the cold before day 19 takes the camp's weakest. 0.4.788: the camp's bin burns down a quarter at a
 * time, and what is burned in it keeps the six warm (LowryHours).
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningFireTests {
    private UntilEveningFireTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_fire_power") public static void power(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_fire_bins") public static void bins(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_fire_burns") public static void burns(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_fire_page") public static void page(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_fire_cold") public static void cold(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_fire_warm") public static void warm(ServerLevel l){UntilEveningTests.close();}

    /** The four camps' bins (Ashby's first), from the copy's base. */
    static final BlockPos[] BINS={new BlockPos(-12,0,-173),new BlockPos(12,0,-161),new BlockPos(1,0,-174),new BlockPos(-11,0,-162)};
    static BlockPos ours(LiteraryTests.Fixture f){return f.base(P).offset(BINS[0]);}
    static boolean use(LiteraryTests.Fixture f,ServerPlayer p,BlockPos at){return UntilEvening.use(p,at,f.level(P).getBlockState(at));}
    /** The stay brought to day 17 by the dawn out of day 14. */
    static GameTestSequence toSeventeen(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String name){
        return UntilEveningPeopleTests.inside(h,f,c,name)
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),5))
            .thenIdle(25)
            .thenExecute(()->UntilEvening.dawnNow(f.level(P),f.base(P)))
            .thenIdle(2)
            .thenExecute(()->{h.assertTrue(UntilEvening.day(f.base(P))==6,"day 17");if(c[0].isSleeping())c[0].stopSleeping();});
    }
    static void holding(ServerPlayer p,ItemStack s){p.setItemInHand(InteractionHand.MAIN_HAND,s);}

    /** In the night after day 14 the power goes: every ceiling light in the copy is unlit and gives no light. */
    @GameTest(template="empty",batch="until_evening_fire_power",timeoutTicks=4000)
    public static void thePowerGoes(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"power")
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);UntilEvening.toDay(l,b,5);UntilEvening.skip(l,b,UntilEvening.DAY_LENGTH);})
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];h.assertTrue(LowryFire.power(f.base(P)),"the power on");
                h.assertTrue(use(f,p,UntilEvening.ownChair(f.base(P),p.getUUID())),"lying down");})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.night(f.base(P)),"the night"))
            .thenExecute(()->{
                var l=f.level(P);var b=f.base(P);h.assertFalse(LowryFire.power(b),"the power gone");
                for(var at:LowrySite.LIGHTS){var s=l.getBlockState(b.offset(at));
                    h.assertTrue(LowryBlock.is(s,LowryBlock.Kind.CEILING_LIGHT)&&LowryBlock.stage(s)==1&&s.getLightEmission(l,b.offset(at))==0,"unlit at "+at);}
                // The final review of part 6: the kettle and the microphone as the power has them.
                var p=c[0];UntilEveningQuartersTests.told(p);
                h.assertTrue(UntilEveningStaffTests.use(f,p,b.offset(-18,0,-170))&&UntilEveningStaffTests.use(f,p,b.offset(LowrySite.SOURCE.east())),"the kettle and the microphone");
                var told=UntilEveningQuartersTests.told(p);
                h.assertTrue(told.contains(LowryTexts.KETTLE_COLD)&&told.contains(LowryTexts.MIC_OFF),"cold, and its light off: "+told);})
            .thenSucceed();
    }

    /** At the dawn into day 17 a bin stands lit at each camp, and the reader's camp's has five slats in it; 0.4.788: lit as the power
     * went, two days before, it is down to embers. */
    @GameTest(template="empty",batch="until_evening_fire_bins",timeoutTicks=4000)
    public static void binsOnSeventeen(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        toSeventeen(h,f,c,"bins")
            .thenExecute(()->{
                var l=f.level(P);var b=f.base(P);
                for(int i=0;i<BINS.length;i++){var at=BINS[i];var s=l.getBlockState(b.offset(at));int stage=i==0?2:1,light=i==0?6:14;
                    h.assertTrue(LowryBlock.is(s,LowryBlock.Kind.BIN)&&LowryBlock.stage(s)==stage&&s.getLightEmission(l,b.offset(at))==light,"a bin at "+at+": "+s);}
                h.assertTrue(LowryFire.fuel(b)==5,"five slats: "+LowryFire.fuel(b));})
            .thenSucceed();
    }

    /** A paperback burns in the reader's camp's bin; a cracker does not. */
    @GameTest(template="empty",batch="until_evening_fire_burns",timeoutTicks=4000)
    public static void whatBurns(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        toSeventeen(h,f,c,"burns")
            .thenExecute(()->{
                var p=c[0];var b=f.base(P);
                holding(p,new ItemStack(LowryRegistry.PAPERBACK.get()));
                h.assertTrue(use(f,p,ours(f)),"the hand taken");
                h.assertTrue(LowryFire.fuel(b)==6&&f.own(p,P).getCompound("Burned").getInt("paperback")==1,"the paperback burned: "+LowryFire.fuel(b));
                h.assertTrue(p.getMainHandItem().isEmpty(),"used up");
                holding(p,LowryThings.food(LowryThings.Food.CRACKERS,1));UntilEveningQuartersTests.told(p);
                h.assertTrue(use(f,p,ours(f)),"the hand taken");
                h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.BIN_NO),"that won't burn");
                h.assertTrue(LowryFire.fuel(b)==6&&!p.getMainHandItem().isEmpty(),"nothing burned");})
            .thenSucceed();
    }

    /** A torn journal page burned in the bin is gone for good: out of the world, not back in its stub, which stays torn. */
    @GameTest(template="empty",batch="until_evening_fire_page",timeoutTicks=4000)
    public static void aPageBurnsForGood(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        toSeventeen(h,f,c,"page")
            .thenExecute(()->{
                var p=c[0];var data=Journals.get(p.server);p.getInventory().add(data.issue(p));
                data.put(p.getUUID(),3,JournalPage.load(JournalTests.page("The lights went out tonight.")));
                h.assertTrue(TornPages.tear(p,3)==TornPages.Tear.TEARING,"torn out");})
            .thenWaitUntil(()->h.assertTrue(JournalTests.tornCount(c[0])==1,"the page in hand"))
            .thenExecute(()->{
                var p=c[0];var data=Journals.get(p.server);var id=p.getUUID();
                holding(p,JournalTests.tornIn(p,3));
                h.assertTrue(use(f,p,ours(f)),"the hand taken");
                h.assertTrue(TornPages.where(p.server,id,3)==null,"nowhere");
                h.assertTrue(data.torn(id,3)&&data.page(id,3).text().isEmpty(),"the stub torn, the page blank");
                h.assertFalse(TornPages.reclaim(p,3),"not taken back");
                h.assertTrue(f.own(p,P).getCompound("Burned").getInt("page")==1&&LowryFire.fuel(f.base(P))==6,"burned");})
            .thenSucceed();
    }

    /** With only the camp's own slats burned, the cold before day 19 takes the weakest of the camp, and leaves them where they fell; Ro and
     * Benny live. 0.4.788: day 17 ends at twelve warmth, and day 18 takes sixteen (LowryHours). */
    @GameTest(template="empty",batch="until_evening_fire_cold",timeoutTicks=4000)
    public static void theCold(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        toSeventeen(h,f,c,"cold")
            .thenExecute(()->{
                var b=f.base(P);h.assertTrue(LowryFire.fuel(b)==5,"five slats");
                for(int w=0;w<6;w++)LowryBox.need(b,w,20);
                UntilEvening.dawnNow(f.level(P),b);
                for(int w:new int[]{LowryPeople.DANIEL,LowryPeople.TRAN,LowryPeople.ODILE})
                    h.assertTrue(LowryDeaths.gone(b,w)&&LowryDeaths.cause(b,w)==LowryDeaths.COLD&&LowryHours.body(b,w),LowryTexts.NAMES[w]+" gone in the cold: "+LowryDeaths.cause(b,w));
                for(int w:new int[]{LowryPeople.RO,LowryPeople.BENNY})
                    h.assertTrue(!LowryDeaths.gone(b,w)&&LowryHours.warmth(b,w)==1,LowryTexts.NAMES[w]+" lives: "+LowryHours.warmth(b,w));})
            .thenSucceed();
    }
    /** 0.4.788: three things burned on day 17 keep the bin lit through day 18, and the six warm. */
    @GameTest(template="empty",batch="until_evening_fire_warm",timeoutTicks=4000)
    public static void enoughBurnedKeepsThemWarm(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        toSeventeen(h,f,c,"warm")
            .thenExecute(()->{
                var p=c[0];var b=f.base(P);
                for(int i=0;i<3;i++){holding(p,new ItemStack(LowryRegistry.PAPERBACK.get()));h.assertTrue(use(f,p,ours(f)),"burned");}
                h.assertTrue(LowryFire.fuel(b)==8,"three burned: "+LowryFire.fuel(b));
                UntilEvening.dawnNow(f.level(P),b);
                for(int w=0;w<6;w++)h.assertTrue(LowryHours.warmth(b,w)==LowryCamp.MAX,LowryTexts.NAMES[w]+" warm: "+LowryHours.warmth(b,w));
                for(int w:new int[]{LowryPeople.DANIEL,LowryPeople.TRAN,LowryPeople.ODILE})h.assertFalse(LowryDeaths.gone(b,w),LowryTexts.NAMES[w]+" lives");})
            .thenSucceed();
    }
}
