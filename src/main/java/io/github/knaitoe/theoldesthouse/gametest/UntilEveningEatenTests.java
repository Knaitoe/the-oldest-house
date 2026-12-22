package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.794, Until Evening, the camp, part 5 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-5.md): eaten at Lowry. At
 * stage 4 the camp settles on a reader before its own: one caught stealing today, one who killed one of the camp, or one the six think
 * least of. Asked on the panel, they give their leave or refuse; either way they are held on the floor and killed, and the House takes
 * them back to the hall. The next meal hands the other readers a piece of them, by name. One who leaves is passed over; a stand stops it.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningEatenTests {
    private UntilEveningEatenTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_eaten_caught") public static void caughtAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_two") public static void twoAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_disliked") public static void dislikedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_ends") public static void endsAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_given") public static void givenAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_offered") public static void offeredAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_left") public static void leftAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_stand") public static void standAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_lie") public static void lieAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_caught_down") public static void caughtDownAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_nineteen") public static void nineteenAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_seventeen") public static void seventeenAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_said_no") public static void saidNoAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_got_up") public static void gotUpAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_floor") public static void floorAfter(ServerLevel l){UntilEveningTests.close();}

    /** Day 14 with two readers inside, the six fed and warm, the camp at stage 4, the readers facing the bay door. */
    static GameTestSequence day14two(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        var l=f.level(P);
        return UntilEveningPeopleTests.insideAll(h,f,c,prefix)
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),4))
            .thenWaitUntil(()->h.assertTrue(UntilEveningStealTests.box(f)>=0,"the box set out"))
            .thenWaitUntil(()->{for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)h.assertTrue(UntilEveningPeopleTests.placed(f,w),"in their seats: "+w);})
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(l,b);UntilEveningCarryTests.allStrong(b);LowryRation.done(b);LowryHours.stage(b,4);
                for(var p:c)UntilEveningSceneTests.facingTheBayDoor(f,p);});
    }
    /** Every one of the six thinks {@code v} of the reader. */
    static void thought(LiteraryTests.Fixture f,ServerPlayer p,int v){for(int w=0;w<6;w++)LowryRegard.set(f.base(P),p.getUUID(),w,v);}
    static boolean picked(LiteraryTests.Fixture f,ServerPlayer p){return p.getUUID().equals(LowryPick.pickedReader(f.base(P)));}

    /** Caught stealing from the camp today, at stage 4: the reader is settled on. */
    @GameTest(template="empty",batch="until_evening_eaten_caught",timeoutTicks=4000)
    public static void caughtTodayIsPicked(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPickTests.day14(h,f,c,"eatencaught",4)
            .thenExecute(()->{var b=f.base(P);var own=f.own(c[0],P);own.putInt("CaughtDay",UntilEvening.day(b));LiteraryVignettes.save(f.data(),c[0].getUUID(),P,own);LowryPick.now(b);})
            .thenWaitUntil(()->h.assertTrue(picked(f,c[0]),"settled on"))
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryPick.KEY),"asked"))
            .thenSucceed();
    }

    /** Every one of the six thinks -8 of the reader: the reader is settled on, before Ro, failing. */
    @GameTest(template="empty",batch="until_evening_eaten_disliked",timeoutTicks=4000)
    public static void dislikedIsPicked(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPickTests.day14(h,f,c,"eatendisliked",4,LowryPeople.RO)
            .thenExecute(()->{thought(f,c[0],-8);LowryPick.now(f.base(P));})
            .thenWaitUntil(()->h.assertTrue(picked(f,c[0]),"settled on"))
            .thenExecute(()->h.assertTrue(LowryPick.picked(f.base(P))==-1,"none of the six"))
            .thenSucceed();
    }

    /** They refuse: held down and killed; the House takes them to the hall, the food bar as it was, eaten at Lowry, the story finished, the
     * stub theirs. */
    @GameTest(template="empty",batch="until_evening_eaten_ends",timeoutTicks=6000)
    public static void eatenEnds(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var back=new Vec3[1];var bar=new int[1];
        UntilEveningPickTests.day14(h,f,c,"eatenends",4)
            .thenExecute(()->{var p=c[0];thought(f,p,-8);back[0]=UntilEveningTests.sendable(f,p);bar[0]=f.own(p,P).getCompound(LowryHunger.FOOD).getInt("foodLevel");
                LowryPick.now(f.base(P));})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryPick.KEY),"asked"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.PICK_REFUSE))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenIdle(25)
            .thenExecute(()->{var p=c[0];var own=f.own(p,P);
                h.assertFalse(LiteraryVignettes.inside(p,P),"out of the place");
                h.assertTrue(own.getString(LowryOut.ENDING).equals(LowryPick.EATEN),"eaten at Lowry: "+own.getString(LowryOut.ENDING));
                h.assertTrue(own.getBoolean("Completed")&&own.getInt("EatenLeave")==2,"finished, without leave: "+own.getInt("EatenLeave"));
                h.assertTrue(p.getFoodData().getFoodLevel()==bar[0],"the food bar as it was: "+p.getFoodData().getFoodLevel()+" "+bar[0]);
                h.assertTrue(UntilEveningOutTests.count(p,LowryRegistry.STUB.get(),false)==1&&!UntilEveningOutTests.anyLent(p),"the stub, nothing lent");
                h.assertFalse(UntilEvening.onRoll(f.base(P),p.getUUID()),"off the roll");})
            .thenSucceed();
    }

    /** They give their leave: held still, and the account and the Witness line say they said yes. */
    @GameTest(template="empty",batch="until_evening_eaten_given",timeoutTicks=6000)
    public static void givenLeaveIsWritten(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var back=new Vec3[1];
        UntilEveningPickTests.day14(h,f,c,"eatengiven",4)
            .thenExecute(()->{thought(f,c[0],-8);back[0]=UntilEveningTests.sendable(f,c[0]);LowryPick.now(f.base(P));})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryPick.KEY),"asked"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.PICK_GIVE))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenExecute(()->{var own=f.own(c[0],P);var all=String.join("\n",LowryAccount.lines(own));
                h.assertTrue(own.getInt("EatenLeave")==1,"with leave");
                h.assertTrue(all.contains("I gave it"),"the account: "+all);
                h.assertTrue(LowryAccount.witness(own,"").contains("I was eaten at Lowry Transfer. I said they could."),"the Witness line: "+LowryAccount.witness(own,""));})
            .thenSucceed();
    }

    /** One reader eaten: at the next afternoon's meal the other is handed a piece of them, by name. */
    @GameTest(template="empty",batch="until_evening_eaten_offered",timeoutTicks=8000)
    public static void othersOfferedTheirMeat(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new Vec3[1];
        day14two(h,f,c,"eatenoffered")
            .thenExecute(()->{thought(f,c[0],-8);back[0]=UntilEveningTests.sendable(f,c[0]);LowryPick.now(f.base(P));})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryPick.KEY),"asked"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.PICK_GIVE))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(f.level(P),b);UntilEveningCarryTests.allStrong(b);LowryRation.done(b);UntilEvening.skip(f.level(P),b,LowryMeal.CUT_AT);})
            .thenWaitUntil(()->h.assertTrue(held(c[1],c[0].getGameProfile().getName()),"a piece of the first, by name"))
            .thenSucceed();
    }
    static boolean held(ServerPlayer p,String name){
        var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(LowryMeal.meat(inv.getItem(i))&&name.equals(LowryMeal.ofReader(inv.getItem(i))))return true;return false;
    }

    /** The reader settled on leaves the copy: passed over, the camp settles on Ro, failing, that day. */
    @GameTest(template="empty",batch="until_evening_eaten_left",timeoutTicks=4000)
    public static void loggedOutPassedOver(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPickTests.day14(h,f,c,"eatenleft",4,LowryPeople.RO)
            .thenExecute(()->{thought(f,c[0],-8);LowryPick.now(f.base(P));})
            .thenWaitUntil(()->h.assertTrue(picked(f,c[0]),"settled on"))
            .thenExecute(()->{var p=c[0];var b=f.base(P);Talk.close(p);p.teleportTo(f.level(P),b.getX()+2000.5,b.getY()+2,b.getZ()+.5,java.util.Set.of(),0,0);})
            .thenExecute(()->h.assertFalse(LiteraryVignettes.inside(c[0],P),"out of the copy"))
            .thenWaitUntil(()->h.assertTrue(LowryPick.picked(f.base(P))==LowryPeople.RO,"Ro instead: "+LowryPick.picked(f.base(P))))
            .thenSucceed();
    }

    /** The second reader, thought well of, stands as Benny strikes the first: it stops, and the first lives, still in the stay. */
    @GameTest(template="empty",batch="until_evening_eaten_stand",timeoutTicks=6000)
    public static void aStandForAReader(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        day14two(h,f,c,"eatenstand")
            .thenExecute(()->{thought(f,c[0],-8);thought(f,c[1],6);UntilEveningSceneTests.watching(f,c[1]);LowryPick.now(f.base(P));})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryPick.KEY),"asked"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.PICK_REFUSE))
            .thenWaitUntil(()->h.assertTrue(UntilEveningPickTests.gesture(f,LowryPeople.BENNY)==LowryPeople.SLAT,"Benny with the slat"))
            .thenExecute(()->UntilEveningPeopleTests.talkTo(f,c[1],LowryPeople.BENNY))
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0,"over"))
            .thenIdle(20)
            .thenExecute(()->{var p=c[0];var own=f.own(p,P);
                h.assertTrue(LiteraryVignettes.inside(p,P)&&UntilEvening.onRoll(f.base(P),p.getUUID()),"still in the stay");
                h.assertFalse(own.contains(LowryOut.ENDING),"no ending");})
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ the final review of part 5
    /** A reader who lies down early on a day a killing is due does not end the day: the camp settles on Ro first, still on day 14. */
    @GameTest(template="empty",batch="until_evening_eaten_lie",timeoutTicks=6000)
    public static void lyingDownWaitsForTheKilling(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPickTests.day14(h,f,c,"eatenlie",4,LowryPeople.RO)
            // 0.4.813: the midday meal comes and goes first (it feeds everyone and sets the camp's stage again), and
            // the camp is kept at stage 4, with Ro failing, after it.
            // The day's theft past with nothing taken: caught at it, Ro could be beaten to death before any settling.
            .thenExecute(()->{LowryTheft.doneToday(f.base(P));UntilEvening.skip(f.level(P),f.base(P),LowryBox.EAT_AT-UntilEvening.dayTime(f.base(P)));})
            .thenIdle(5)
            .thenExecute(()->{LowryHours.stage(f.base(P),4);UntilEveningCarryTests.strong(f.base(P),LowryPeople.RO,2);})
            // Lying across their chair since the dawn is not lying down: up, and down again. 0.4.813: with the settling still to come,
            // lying down brings it on, and the reader is up for it (LowryDay).
            .thenExecute(()->{c[0].stopSleepInBed(true,true);h.assertTrue(UntilEveningDaysTests.use(f,c[0],-14,-169)&&!c[0].isSleeping(),"lying down brings it on");
                // The hours gone by in a moment wear on everyone as hours do; the camp as it was set, for the settling.
                var b=f.base(P);UntilEveningCarryTests.allStrong(b);UntilEveningCarryTests.strong(b,LowryPeople.RO,2);LowryHours.stage(b,4);
                // Up for it, the reader could be the one settled on (LowryPick.readerFor) were the camp to think little of them; it does not.
                thought(f,c[0],6);})
            // Kept so every tick until the camp settles: food can reach Ro in the day (a share, a theft) and lift him out of failing.
            .thenWaitUntil(()->{var b=f.base(P);
                if(LowryPick.picked(b)<0&&UntilEvening.day(b)==5){UntilEveningCarryTests.allStrong(b);UntilEveningCarryTests.strong(b,LowryPeople.RO,2);LowryHours.stage(b,4);thought(f,c[0],6);}
                if(!c[0].isSleeping()&&LowryPick.picked(b)<0&&h.getTick()%30==0)UntilEveningDaysTests.use(f,c[0],-14,-169);
                h.assertTrue(LowryPick.picked(f.base(P))==LowryPeople.RO||UntilEvening.day(f.base(P))!=5,"settled on, or the night");})
            .thenExecute(()->h.assertTrue(UntilEvening.day(f.base(P))==5&&LowryPick.picked(f.base(P))==LowryPeople.RO,"Ro settled on before the night: day "+UntilEvening.day(f.base(P))))
            .thenSucceed();
    }

    /** Caught stealing at stage 4 and held down for it: still settled on that day. */
    @GameTest(template="empty",batch="until_evening_eaten_caught_down",timeoutTicks=4000)
    public static void caughtAndHeldDownIsPicked(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPickTests.day14(h,f,c,"eatencaughtdown",4)
            .thenExecute(()->{var b=f.base(P);LowryTheft.caught(b,c[0],LowryPeople.ODILE);
                h.assertTrue(LowryBox.down(b,c[0].getUUID())&&f.own(c[0],P).getInt("CaughtDay")==UntilEvening.day(b),"caught and held down");LowryPick.now(b);})
            .thenWaitUntil(()->h.assertTrue(picked(f,c[0]),"settled on"))
            .thenSucceed();
    }

    /** No killing on day 19, whatever the stage. */
    @GameTest(template="empty",batch="until_evening_eaten_nineteen",timeoutTicks=6000)
    public static void noKillingOnTheLastDay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPickTests.day14(h,f,c,"eatennineteen",4)
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(l,b);UntilEveningCarryTests.allStrong(b);UntilEvening.dawnNow(l,b);UntilEveningCarryTests.allStrong(b);
                h.assertTrue(UntilEvening.day(b)==UntilEvening.LAST,"day 19: "+UntilEvening.day(b));
                LowryHours.stage(b,4);UntilEveningCarryTests.strong(b,LowryPeople.RO,2);thought(f,c[0],-8);LowryPick.now(b);})
            .thenIdle(100)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryPick.picked(b)==-1&&LowryPick.pickedReader(b)==null,"nobody settled on: "+LowryPick.picked(b));})
            .thenSucceed();
    }

    /** A reader eaten on day 17 is handed round on day 19's afternoon, by name. */
    @GameTest(template="empty",batch="until_evening_eaten_seventeen",timeoutTicks=9000)
    public static void eatenOnSeventeenHandedRound(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new Vec3[1];var l=f.level(P);
        day14two(h,f,c,"eatenseventeen")
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(l,b);UntilEveningCarryTests.allStrong(b);LowryRation.done(b);LowryHours.stage(b,4);
                h.assertTrue(UntilEvening.day(b)==6,"day 17: "+UntilEvening.day(b));
                thought(f,c[0],-8);back[0]=UntilEveningTests.sendable(f,c[0]);LowryPick.now(b);})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryPick.KEY),"asked"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.PICK_REFUSE))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(l,b);UntilEveningCarryTests.allStrong(b);
                h.assertTrue(UntilEvening.day(b)==UntilEvening.LAST,"day 19: "+UntilEvening.day(b));UntilEvening.skip(l,b,LowryMeal.CUT_AT);})
            .thenWaitUntil(()->h.assertTrue(held(c[1],c[0].getGameProfile().getName()),"a piece of the first, by name"))
            .thenExecute(()->h.assertTrue(f.own(c[1],P).getCompound("Handed").contains(c[0].getGameProfile().getName()),"handed round, kept"))
            .thenSucceed();
    }

    /** A reader who refused, eaten: Odile, not eating, says they said no. */
    @GameTest(template="empty",batch="until_evening_eaten_said_no",timeoutTicks=8000)
    public static void odileKnowsTheyRefused(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new Vec3[1];var name=new String[1];
        day14two(h,f,c,"eatensaidno")
            .thenExecute(()->{thought(f,c[0],-8);back[0]=UntilEveningTests.sendable(f,c[0]);name[0]=c[0].getGameProfile().getName();LowryPick.now(f.base(P));})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryPick.KEY),"asked"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.PICK_REFUSE))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(f.level(P),b);UntilEveningCarryTests.allStrong(b);LowryRation.done(b);UntilEvening.skip(f.level(P),b,LowryMeal.CUT_AT);})
            .thenWaitUntil(()->h.assertTrue(held(c[1],name[0]),"handed round"))
            .thenExecute(()->{var odile=LowryPeople.find(f.level(P),f.base(P),LowryPeople.ODILE);
                h.assertTrue(odile!=null&&odile.saidWithin(LowryTexts.meatOdileNo(name[0],true),400),"she says they said no");
                h.assertFalse(odile.saidWithin(LowryTexts.meatOdileNo(name[0],false),400),"not that nobody asked");})
            .thenSucceed();
    }

    /** A reader who gave their leave, eaten: Odile eats of them, as of any who gave it, and says neither that they said no nor that
     * nobody asked. */
    @GameTest(template="empty",batch="until_evening_eaten_gave",timeoutTicks=8000)
    public static void odileEatsOfOneWhoGave(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new Vec3[1];var name=new String[1];
        day14two(h,f,c,"eatengave")
            .thenExecute(()->{thought(f,c[0],-8);back[0]=UntilEveningTests.sendable(f,c[0]);name[0]=c[0].getGameProfile().getName();LowryPick.now(f.base(P));})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryPick.KEY),"asked"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.PICK_GIVE))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            // The meal served at once, with Odile's need emptied first, so that what she ate is what this meal gave her.
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(f.level(P),b);UntilEveningCarryTests.allStrong(b);LowryRation.done(b);
                LowryBox.need(b,LowryPeople.ODILE,0);LowryMeal.serveReader(f.level(P),b);
                h.assertTrue(LowryBox.need(b,LowryPeople.ODILE)==LowryMeal.MEAT,"Odile eats of one who gave their leave: "+LowryBox.need(b,LowryPeople.ODILE));})
            .thenWaitUntil(()->h.assertTrue(held(c[1],name[0]),"handed round"))
            .thenExecute(()->{var odile=LowryPeople.find(f.level(P),f.base(P),LowryPeople.ODILE);
                h.assertTrue(odile!=null,"Odile is here");
                h.assertFalse(odile.saidWithin(LowryTexts.meatOdileNo(name[0],true),400)||odile.saidWithin(LowryTexts.meatOdileNo(name[0],false),400),"and says no line against it");})
            .thenSucceed();
    }

    /** Pure: eating any of the dead is eating at Lowry; the account says the pieces were handed round only if they were, and whether the
     * reader ate theirs or put it down. */
    @GameTest(template="empty",batch="until_evening_eaten_pure",timeoutTicks=200)
    public static void eatingIsWrittenTruly(GameTestHelper h){
        var none=new net.minecraft.nbt.CompoundTag();h.assertTrue(LowryOut.ending(none).equals("went_out_hungry"),"nothing eaten");
        var six=new net.minecraft.nbt.CompoundTag();six.putInt("AteOf",1<<LowryPeople.ODILE);h.assertTrue(LowryOut.ending(six).equals("ate_at_lowry"),"ate of Odile");
        var reader=new net.minecraft.nbt.CompoundTag();reader.putInt("AteReader",1);h.assertTrue(LowryOut.ending(reader).equals("ate_at_lowry"),"ate of a reader");
        var own=new net.minecraft.nbt.CompoundTag();own.putLong("Committed",1);var ate=new net.minecraft.nbt.CompoundTag();ate.putInt("Sam",6);own.put("Eaten",ate);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("On day 6 the camp settled on Sam")&&!all.contains("handed round"),"not handed round: "+all);
        var handed=new net.minecraft.nbt.CompoundTag();handed.putInt("Sam",7);own.put("Handed",handed);own.putInt("RefusedReader",1);
        all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("handed round pieces of Sam")&&all.contains("I did not eat mine.")&&!all.contains("I ate mine."),"handed round, and put down: "+all);
        h.succeed();
    }

    /** 0.4.799, part 10: two readers the camp settled on, the second before the first one's meal: each meal comes, in the order they
     * died, and a save keeps the queue. */
    @GameTest(template="empty",batch="until_evening_eaten_two",timeoutTicks=3000)
    public static void twoReadersEatenBothMeals(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"eatentwo")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(l,b,3);int d=UntilEvening.day(b);
                LowryPick.queueEaten(b,"Ann",d-1,true);LowryPick.queueEaten(b,"Bo",d,false);
                h.assertTrue("Ann".equals(LowryMeal.nextReader(b)),"Ann first: "+LowryMeal.nextReader(b));
                UntilEvening.forget(l,b);var own=f.own(c[0],P);UntilEvening.arrive(c[0],b,own);LiteraryVignettes.save(f.data(),c[0].getUUID(),P,own);
                h.assertTrue(UntilEvening.running(b)&&"Ann".equals(LowryMeal.nextReader(b)),"kept over a save: "+LowryMeal.nextReader(b));
                LowryMeal.serveReader(l,b);
                h.assertTrue("Bo".equals(LowryMeal.nextReader(b)),"then Bo: "+LowryMeal.nextReader(b));
                LowryMeal.serveReader(l,b);
                h.assertTrue("Bo".equals(LowryMeal.nextReader(b)),"Bo's not before the next day: "+LowryMeal.nextReader(b));})
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ 0.4.826: held down, then settled on
    /** The last dark a reader's screen was told of since the last look, or null. */
    static io.github.knaitoe.theoldesthouse.network.HouseFadePayload lastFade(ServerPlayer p){
        NativeTestPlayers.flush(p);io.github.knaitoe.theoldesthouse.network.HouseFadePayload last=null;
        for(var x:NativeTestPlayers.packets(p))
            if(x instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket k&&k.payload() instanceof io.github.knaitoe.theoldesthouse.network.HouseFadePayload fade)last=fade;
        return last;
    }

    /** 0.4.826: held down in the dark for stealing and settled on the same day, a reader is got up to be asked, the dark gone from them,
     * and left up while the camp waits for their answer. */
    @GameTest(template="empty",batch="until_evening_eaten_got_up",timeoutTicks=4000)
    public static void heldDownIsGotUpToBeAsked(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPickTests.day14(h,f,c,"eatengotup",4)
            .thenExecute(()->{var b=f.base(P);LowryTheft.caught(b,c[0],LowryPeople.ODILE);
                h.assertTrue(LowryBox.down(b,c[0].getUUID())&&c[0].isSleeping(),"held down in the dark");lastFade(c[0]);LowryPick.now(b);})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryPick.KEY),"asked"))
            .thenIdle(3)
            .thenExecute(()->{h.assertFalse(c[0].isSleeping(),"laid down again as they are asked");
                var fade=lastFade(c[0]);h.assertTrue(fade!=null&&fade.hold()==0,"the dark gone from them: "+fade);})
            .thenExecuteFor(40,()->h.assertFalse(c[0].isSleeping(),"laid down again while they are asked"))
            .thenSucceed();
    }

    /** 0.4.826: held down for stealing, settled on, and refusing: held on the floor while the blows fall, never back across their chair. */
    @GameTest(template="empty",batch="until_evening_eaten_floor",timeoutTicks=6000)
    public static void heldDownIsKilledOnTheFloor(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPickTests.day14(h,f,c,"eatenfloor",4)
            .thenExecute(()->{var b=f.base(P);LowryTheft.caught(b,c[0],LowryPeople.ODILE);LowryPick.now(b);})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryPick.KEY),"asked"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.PICK_REFUSE))
            .thenWaitUntil(()->h.assertTrue(UntilEveningBeatTests.falling(f.base(P),1),"the blows falling"))
            .thenExecuteFor(20,()->{var b=f.base(P);var p=c[0];var floor=new Vec3(b.getX()-9.5,b.getY(),UntilEvening.ownChair(b,p.getUUID()).getZ()+.5);
                h.assertTrue(!p.isSleeping()&&p.position().distanceTo(floor)<.3,"thrown back across their chair: "+(p.isSleeping()?"lying there":"")+" "+p.position().distanceTo(floor)+" from the floor they are held on");})
            .thenSucceed();
    }
}
