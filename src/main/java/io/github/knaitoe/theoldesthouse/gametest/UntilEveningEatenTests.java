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
    @AfterBatch(batch="until_evening_eaten_disliked") public static void dislikedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_ends") public static void endsAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_given") public static void givenAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_offered") public static void offeredAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_left") public static void leftAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_eaten_stand") public static void standAfter(ServerLevel l){UntilEveningTests.close();}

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
}
