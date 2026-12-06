package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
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
    @AfterBatch(batch="until_evening_last_taken") public static void taken(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_stand") public static void stand(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_one") public static void one(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_table") public static void table(ServerLevel l){UntilEveningTests.close();}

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

    /** Day 19, a little before Rudd comes out. */
    static void nearlyRudd(LiteraryTests.Fixture f){UntilEvening.skip(f.level(P),f.base(P),LowryLast.RUDD_OUT-40);}
    /** A reader standing in front of Lyle's seat, between him and the aisle. */
    static void byLyle(LiteraryTests.Fixture f,ServerPlayer p,double dx){UntilEveningStaffTests.at(f,p,7.3+dx,-172.6);}

    /** Nobody stands in front of Lyle: Rudd comes out for him, and Lyle goes with them through the staff door, taken; Ro lives. */
    @GameTest(template="empty",batch="until_evening_last_taken",timeoutTicks=6000)
    public static void lyleTakenWithoutAStand(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        var t=new long[2];
        onNineteen(h,f,c,"taken")
            .thenExecute(()->{UntilEveningStaffTests.byTheDoor(f,c[0]);nearlyRudd(f);t[0]=f.level(P).getGameTime();})
            // He walks there, through the door and round the rows, well within the step's limit.
            .thenWaitUntil(()->{var rudd=LowryPeople.find(f.level(P),f.base(P),LowryPeople.RUDD);var b=f.base(P);
                h.assertTrue(rudd!=null&&rudd.position().distanceTo(new net.minecraft.world.phys.Vec3(b.getX()+7.3,b.getY(),b.getZ()-171.2))<.5,"Rudd before Lyle");})
            .thenExecute(()->h.assertTrue(f.level(P).getGameTime()-t[0]<800,"walked there: "+(f.level(P).getGameTime()-t[0])))
            .thenWaitUntil(()->h.assertTrue(LowryLast.stand(f.base(P))==2,"no stand"))
            .thenExecute(()->t[1]=f.level(P).getGameTime())
            .thenExecute(()->{var rudd=LowryPeople.find(f.level(P),f.base(P),LowryPeople.RUDD);h.assertTrue(rudd!=null&&rudd.saidWithin(LowryTexts.RUDD_LYLE,400),"come on, son");})
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.LYLE),"Lyle gone"))
            .thenExecute(()->h.assertTrue(f.level(P).getGameTime()-t[1]<800,"walked back: "+(f.level(P).getGameTime()-t[1])))
            .thenIdle(5)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.LYLE)==LowryDeaths.TAKEN,"taken");
                h.assertFalse(LowryDeaths.gone(b,LowryPeople.RO),"Ro lives");
                h.assertFalse(UntilEveningStaffTests.open(f),"the door shut behind them");
                h.assertTrue(f.own(c[0],P).getInt("Stood")==0,"never stood");})
            .thenSucceed();
    }

    /** A reader stands in front of Lyle as Rudd reaches him: they are beaten down, Ro is taken in Lyle's place, and Lyle sits back down. */
    @GameTest(template="empty",batch="until_evening_last_stand",timeoutTicks=6000)
    public static void theStandCostsRo(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        var t=new long[1];
        onNineteen(h,f,c,"stand")
            .thenExecute(()->{byLyle(f,c[0],0);nearlyRudd(f);})
            .thenWaitUntil(()->h.assertTrue(LowryLast.stand(f.base(P))==1,"a stand"))
            .thenExecute(()->{h.assertTrue(f.own(c[0],P).getInt("Stood")==1,"stood");t[0]=f.level(P).getGameTime();})
            .thenWaitUntil(()->h.assertTrue(c[0].isSleeping(),"beaten down across their chair"))
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.RO),"Ro gone"))
            // Ro walks over, is beaten down, and is walked back, each step well within its limit.
            .thenExecute(()->h.assertTrue(f.level(P).getGameTime()-t[0]<1200,"walked: "+(f.level(P).getGameTime()-t[0])))
            .thenIdle(20)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.RO)==LowryDeaths.TAKEN,"Ro taken");
                h.assertFalse(LowryDeaths.gone(b,LowryPeople.LYLE),"Lyle left");
                h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.LYLE),"in his seat");
                h.assertTrue(LowryLast.stand(b)==1,"still a stand");})
            .thenSucceed();
    }

    /** Two readers, one in front of Lyle: one stand is enough; the other reader stood for nothing and is left alone. */
    @GameTest(template="empty",batch="until_evening_last_one",timeoutTicks=6000)
    public static void oneStandIsEnough(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"one")
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);UntilEvening.toDay(l,b,6);UntilEvening.dawnNow(l,b);})
            .thenIdle(2)
            .thenExecute(()->{byLyle(f,c[0],0);UntilEveningStaffTests.byTheDoor(f,c[1]);nearlyRudd(f);})
            .thenWaitUntil(()->h.assertTrue(LowryLast.stand(f.base(P))==1,"a stand"))
            .thenExecute(()->{h.assertTrue(f.own(c[1],P).getInt("Stood")==0&&!c[1].isSleeping(),"the other neither stood nor was beaten");})
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.RO),"Ro gone"))
            .thenExecute(()->h.assertFalse(LowryDeaths.gone(f.base(P),LowryPeople.LYLE),"Lyle saved"))
            .thenSucceed();
    }

    /** A reader at Rudd's table, out of the break room, stands in front of Lyle and saves him. */
    @GameTest(template="empty",batch="until_evening_last_table",timeoutTicks=6000)
    public static void theTableCanStand(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"table",5)
            .thenWaitUntil(()->h.assertTrue(LowryBox.box(f.base(P))!=null&&LowryBox.box(f.base(P),LowryPeople.Camp.CORLISS)!=null,"the boxes"))
            .thenExecute(()->{var p=c[0];var l=f.level(P);var b=f.base(P);UntilEveningStaffTests.tookMore(f,p);
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.RUDD);h.assertTrue(Talk.choose(p,"Bring the box"),"brought");Talk.close(p);
                UntilEvening.toDay(l,b,6);UntilEvening.dawnNow(l,b);})
            .thenIdle(2)
            .thenExecute(()->{h.assertTrue(LowryStaff.atTable(f.base(P),c[0].getUUID()),"at the table");byLyle(f,c[0],0);nearlyRudd(f);})
            .thenWaitUntil(()->h.assertTrue(LowryLast.stand(f.base(P))==1,"a stand"))
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.RO),"Ro gone"))
            .thenExecute(()->h.assertFalse(LowryDeaths.gone(f.base(P),LowryPeople.LYLE),"Lyle saved"))
            .thenSucceed();
    }
}
