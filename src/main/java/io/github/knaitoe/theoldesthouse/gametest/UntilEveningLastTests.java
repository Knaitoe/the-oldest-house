package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.777, Until Evening, part 7 (docs/UNTIL_EVENING_0_4_777.md): day 19. At its dawn the quiet camp is gone, the poor camp is down to
 * Lyle, the staff door is shut with smoke under it, and behind it the break room holds what the fed camp has been doing, never named.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningLastTests {
    private UntilEveningLastTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_last_quiet") public static void quiet(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_poor") public static void poor(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_door") public static void door(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_behind") public static void behind(ServerLevel l){UntilEveningTests.close();}

    /** The stay on day 17, and then the dawn into day 19. */
    static GameTestSequence onNineteen(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String name){
        return UntilEveningStaffTests.onDay(h,f,c,name,6).thenExecute(()->{UntilEvening.dawnNow(f.level(P),f.base(P));h.assertTrue(UntilEvening.day(f.base(P))==7,"day 19");}).thenIdle(2);
    }
    static int stage(LiteraryTests.Fixture f,BlockPos at){return LowryBlock.stage(f.level(P).getBlockState(f.base(P).offset(at)));}

    /** At the dawn into day 19 the quiet camp is gone, and their bin is cold while the reader's camp's burns. */
    @GameTest(template="empty",batch="until_evening_last_quiet",timeoutTicks=4000)
    public static void theQuietCampIsGone(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onNineteen(h,f,c,"quiet")
            .thenExecute(()->{
                var b=f.base(P);
                for(int w:new int[]{LowryPeople.ADA,LowryPeople.GANNETT_A,LowryPeople.GANNETT_C,LowryPeople.GANNETT_D})
                    h.assertTrue(LowryDeaths.gone(b,w)&&LowryDeaths.cause(b,w)==LowryDeaths.TAKEN&&LowryDeaths.diedOn(b,w)==7,"gone: "+w);
                h.assertTrue(stage(f,UntilEveningFireTests.BINS[3])==0,"their bin cold");
                h.assertTrue(stage(f,UntilEveningFireTests.BINS[0])==1,"ours lit");})
            .thenSucceed();
    }

    /** Gil and Marnie, living on day 17, are gone at the dawn into day 19; Lyle is left in his seat. */
    @GameTest(template="empty",batch="until_evening_last_poor",timeoutTicks=4000)
    public static void thePoorCampIsLyle(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"poor",6)
            .thenExecute(()->{
                var b=f.base(P);h.assertFalse(LowryDeaths.gone(b,LowryPeople.GIL)||LowryDeaths.gone(b,LowryPeople.MARNIE),"living on day 17");
                UntilEvening.dawnNow(f.level(P),b);
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.GIL)==LowryDeaths.TAKEN,"Gil taken");
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.MARNIE)==LowryDeaths.CUT,"Marnie down the cut");
                h.assertFalse(LowryDeaths.gone(b,LowryPeople.LYLE),"Lyle left");})
            .thenIdle(20)
            .thenExecute(()->{var lyle=LowryPeople.find(f.level(P),f.base(P),LowryPeople.LYLE);h.assertTrue(lyle!=null,"Lyle in his seat");})
            .thenSucceed();
    }

    /** On day 19 the staff door is shut fast to the waiting room, and opens from inside. */
    @GameTest(template="empty",batch="until_evening_last_door",timeoutTicks=4000)
    public static void theDoorShutAndSmoking(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onNineteen(h,f,c,"door")
            .thenIdle(30)
            .thenExecute(()->{
                var p=c[0];h.assertFalse(UntilEveningStaffTests.open(f),"shut");
                UntilEveningStaffTests.byTheDoor(f,p);
                h.assertTrue(UntilEveningStaffTests.handOnDoor(f,p)&&!UntilEveningStaffTests.open(f),"shut fast");
                h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.SHUT_FAST),"told so");
                UntilEveningStaffTests.inside(f,p);
                h.assertTrue(UntilEveningStaffTests.handOnDoor(f,p)&&UntilEveningStaffTests.open(f),"open from inside");})
            .thenWaitUntil(()->h.assertFalse(UntilEveningStaffTests.open(f),"shut again"))
            .thenSucceed();
    }

    /** Behind the door on day 19: the grill, the stockpot, the coats and shoes, and the couch made up as a bed. */
    @GameTest(template="empty",batch="until_evening_last_behind",timeoutTicks=4000)
    public static void behindTheDoor(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onNineteen(h,f,c,"behind")
            .thenExecute(()->{
                var p=c[0];var b=f.base(P);UntilEveningStaffTests.inside(f,p);
                h.assertTrue(stage(f,LowrySite.COUCH)==1,"the couch made up");
                record Fit(BlockPos at,String line){}
                for(var fit:new Fit[]{new Fit(LowrySite.GRILL,LowryTexts.GRILL),new Fit(LowrySite.STOCKPOT,LowryTexts.STOCKPOT),
                        new Fit(LowrySite.COAT_PILE,LowryTexts.COAT_PILE),new Fit(LowrySite.COUCH,LowryTexts.COUCH_BED)}){
                    h.assertTrue(UntilEveningStaffTests.use(f,p,b.offset(fit.at())),"a hand on "+fit.line());
                    h.assertTrue(UntilEveningQuartersTests.told(p).contains(fit.line()),"told: "+fit.line());
                }})
            .thenSucceed();
    }
}
