package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.journal.Journals;
import io.github.knaitoe.theoldesthouse.journal.OwnHand;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.776, Until Evening, part 6 (docs/UNTIL_EVENING_0_4_776.md): a journal page begun in a stay is headed with the terminal and the
 * board's day. On day 17 Walt asks one reader to see his letter to his daughter gets to her; it is finished if anyone ever fed him. He
 * gives his leave aloud that day, and Ada hers; the readers awake and near enough hear it. The letter burns like anything else.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningLetterTests {
    private UntilEveningLetterTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_letter_journal") public static void journal(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_letter_walt") public static void walt(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_letter_fed") public static void fed(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_letter_unfed") public static void unfed(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_letter_leave") public static void leave(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_letter_no_boy") public static void noBoy(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_letter_ada") public static void ada(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_letter_burns") public static void burns(ServerLevel l){UntilEveningTests.close();}

    /** Walt's letter on the reader, or empty. */
    static ItemStack letter(ServerPlayer p){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(LowryRegistry.LETTER.get()))return inv.getItem(i);return ItemStack.EMPTY;}
    /** A hand on Walt on day 17, and "I will". */
    static void willTakeIt(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){
        UntilEveningPeopleTests.talkTo(f,p,LowryPeople.WALT);
        h.assertTrue(Talk.replies(p).contains("I will")&&Talk.replies(p).contains("I can't"),"Walt asks: "+Talk.replies(p));
        h.assertTrue(Talk.choose(p,"I will"),"I will");
    }

    /** On day 7 a line written in the reader's own hand begins a page headed "Lowry Transfer", day 7. */
    @GameTest(template="empty",batch="until_evening_letter_journal",timeoutTicks=4000)
    public static void headedWithTheBoardsDay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"journal",3)
            .thenExecute(()->{
                var p=c[0];var data=Journals.get(p.server);p.getInventory().add(data.issue(p));
                int page=OwnHand.write(p,"Day seven. Still here.");h.assertTrue(page>0,"written");
                var written=data.page(p.getUUID(),page);
                h.assertTrue(written.begun().equals("Lowry Transfer")&&written.day()==7,"headed: "+written.begun()+", day "+written.day());})
            .thenSucceed();
    }

    /** On day 17 Walt asks the first reader to see his letter delivered: "I will" gives them the letter, theirs to keep; he asks nobody
     * else. */
    @GameTest(template="empty",batch="until_evening_letter_walt",timeoutTicks=4000)
    public static void waltsLetter(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"walt")
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),6))
            .thenIdle(2)
            .thenExecute(()->{
                var p=c[0];var q=c[1];willTakeIt(h,f,p);
                var s=letter(p);h.assertTrue(!s.isEmpty()&&!LowryThings.lent(s),"a letter, not lent");
                h.assertTrue(f.own(p,P).getInt("Letter")==1&&p.getUUID().equals(LowryLetter.holder(f.base(P))),"given it");
                var walt=LowryPeople.find(f.level(P),f.base(P),LowryPeople.WALT);h.assertTrue(walt!=null&&walt.saidWithin(LowryTexts.LETTER_THANKS,20),"thank you");
                Talk.close(p);UntilEveningPeopleTests.talkTo(f,q,LowryPeople.WALT);
                h.assertFalse(Talk.replies(q).contains("I will"),"the other is not asked: "+Talk.replies(q));})
            .thenSucceed();
    }

    /** Fed once on day 4, Walt finishes his letter. */
    @GameTest(template="empty",batch="until_evening_letter_fed",timeoutTicks=4000)
    public static void finishedIfFed(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"fed",2)
            .thenExecute(()->{
                var p=c[0];UntilEveningDeathTests.give(f,p,LowryPeople.WALT,1);h.assertTrue(LowryTrade.given(f.base(P),LowryPeople.WALT)==1,"fed");
                UntilEvening.toDay(f.level(P),f.base(P),6);})
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];willTakeIt(h,f,p);h.assertTrue(LowryLetter.finished(letter(p)),"finished");})
            .thenSucceed();
    }

    /** Never fed, he does not. */
    @GameTest(template="empty",batch="until_evening_letter_unfed",timeoutTicks=4000)
    public static void unfinishedIfNot(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"unfed",6)
            .thenExecute(()->{var p=c[0];willTakeIt(h,f,p);var s=letter(p);h.assertTrue(!s.isEmpty()&&!LowryLetter.finished(s),"unfinished");})
            .thenSucceed();
    }

    /** At 1800 into day 17 Walt gives his leave aloud: a reader near him hears it; a reader lying down does not. */
    @GameTest(template="empty",batch="until_evening_letter_leave",timeoutTicks=4000)
    public static void theLeave(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"leave")
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);UntilEvening.toDay(l,b,6);UntilEvening.skip(l,b,1780);})
            .thenIdle(2)
            .thenExecute(()->{
                var p=c[0];var q=c[1];var b=f.base(P);
                UntilEveningStaffTests.at(f,p,-10.5,-168.5);
                // 0.4.813: lying down now would bring the leave on with them up for it (LowryDay), so the other is still asleep from the night.
                if(!q.isSleeping())q.startSleeping(UntilEvening.ownChair(b,q.getUUID()));
                h.assertTrue(q.isSleeping(),"the other lying down");
                h.assertTrue(f.own(p,P).getInt("HeardLeave")==0,"not yet");})
            .thenWaitUntil(()->h.assertTrue(f.own(c[0],P).getInt("HeardLeave")==1,"heard"))
            .thenExecute(()->{
                h.assertTrue(f.own(c[1],P).getInt("HeardLeave")==0,"not heard asleep");
                var walt=LowryPeople.find(f.level(P),f.base(P),LowryPeople.WALT);h.assertTrue(walt!=null&&walt.saidWithin(LowryTexts.LEAVE,40),"said aloud");})
            .thenSucceed();
    }

    /** With the boy gone, Walt's leave does not ask the camp to feed him. */
    @GameTest(template="empty",batch="until_evening_letter_no_boy",timeoutTicks=4000)
    public static void theLeaveWithoutTheBoy(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"noboy")
            .thenExecute(()->{
                var l=f.level(P);var b=f.base(P);UntilEveningDeathTests.dawns(f,4);
                LowryBox.need(b,LowryPeople.DANIEL,0);LowryBox.need(b,LowryPeople.TRAN,20);UntilEveningDeathTests.dawns(f,2);
                h.assertTrue(LowryDeaths.gone(b,LowryPeople.DANIEL)&&!LowryDeaths.gone(b,LowryPeople.WALT),"the boy gone, Walt here");
                UntilEvening.skip(l,b,1780);})
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];if(p.isSleeping())p.stopSleeping();UntilEveningStaffTests.at(f,p,-10.5,-168.5);})
            .thenWaitUntil(()->h.assertTrue(f.own(c[0],P).getInt("HeardLeave")==1,"heard"))
            .thenExecute(()->{var walt=LowryPeople.find(f.level(P),f.base(P),LowryPeople.WALT);
                h.assertTrue(walt!=null&&walt.saidWithin(LowryTexts.LEAVE_ALONE,40)&&!walt.saidWithin(LowryTexts.LEAVE,40),"no word of the boy");})
            .thenSucceed();
    }

    /** At 2400 Ada asks the same of hers: a reader near her hears it. */
    @GameTest(template="empty",batch="until_evening_letter_ada",timeoutTicks=4000)
    public static void adaAsks(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"ada")
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);UntilEvening.toDay(l,b,6);UntilEvening.skip(l,b,2380);})
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];var ada=LowryPeople.find(f.level(P),f.base(P),LowryPeople.ADA);
                if(p.isSleeping())p.stopSleeping();p.teleportTo(f.level(P),ada.getX()+1,ada.getY(),ada.getZ(),java.util.Set.of(),90,0);})
            .thenWaitUntil(()->h.assertTrue(f.own(c[0],P).getInt("HeardAda")==1,"heard Ada"))
            .thenSucceed();
    }

    /** The letter burns in the reader's camp's bin like anything else. */
    @GameTest(template="empty",batch="until_evening_letter_burns",timeoutTicks=4000)
    public static void theLetterBurns(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningFireTests.toSeventeen(h,f,c,"letterburns")
            .thenExecute(()->{
                var p=c[0];willTakeIt(h,f,p);Talk.close(p);
                var s=letter(p).copy();p.getInventory().clearOrCountMatchingItems(x->x.is(LowryRegistry.LETTER.get()),-1,p.inventoryMenu.getCraftSlots());
                p.setItemInHand(InteractionHand.MAIN_HAND,s);
                h.assertTrue(UntilEveningFireTests.use(f,p,UntilEveningFireTests.ours(f)),"the hand taken");
                h.assertTrue(letter(p).isEmpty(),"gone");
                h.assertTrue(f.own(p,P).getCompound("Burned").getInt("letter")==1,"burned");})
            .thenSucceed();
    }
}
