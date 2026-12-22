package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.799, Until Evening, the camp, part 10 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-10.md): more than one reader.
 * One reader going through another's pockets while they doze; only Lowry's own things; once a day; the camp seeing it and telling the
 * one robbed; Walt's letter changing hands; Walt asking another reader when the first can't; and the account's lines for both.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningReadersTests {
    private UntilEveningReadersTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_readers_dozing") public static void dozingAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_readers_ours") public static void oursAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_readers_awake") public static void awakeAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_readers_seen") public static void seenAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_readers_once") public static void onceAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_readers_letter") public static void letterAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_readers_walt") public static void waltAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_readers_walt_gone") public static void waltGoneAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_readers_cost") public static void costAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_readers_caught") public static void caughtAfter(ServerLevel l){UntilEveningTests.close();}

    /** Two readers in on day 10, the six in their seats and strong, the stage held at 2. */
    static GameTestSequence two(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        var l=f.level(P);
        return UntilEveningPeopleTests.insideAll(h,f,c,prefix)
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),4))
            .thenWaitUntil(()->{for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)h.assertTrue(UntilEveningPeopleTests.placed(f,w),"in their seats: "+w);})
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.allStrong(b);LowryHours.stage(b,2);});
    }
    /** p beside q, everyone turned away, q down where they lie. */
    static void besideDozing(LiteraryTests.Fixture f,ServerPlayer p,ServerPlayer q){
        var l=f.level(P);var b=f.base(P);LowryBlows.putDown(b,q);
        p.teleportTo(l,q.getX()+1,q.getY(),q.getZ(),java.util.Set.of(),90,0);UntilEveningBoxTests.turn(f,p,-1);
    }
    static int held(ServerPlayer p,Item item){
        int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(item))n+=s.getCount();}return n;
    }
    static boolean names(ListTag list,String key,String name){for(int i=0;i<list.size();i++)if(list.getCompound(i).getString(key).equals(name))return true;return false;}

    /** q down and nobody looking: p takes q's quarter, not the book q brought in; p's record says whom; q is told nothing. */
    @GameTest(template="empty",batch="until_evening_readers_dozing",timeoutTicks=4000)
    public static void robbingADozingReader(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        two(h,f,c,"readersdozing")
            .thenExecute(()->{var b=f.base(P);var p=c[0];var q=c[1];
                q.getInventory().add(new ItemStack(Items.WRITTEN_BOOK));LowryReaders.lendFor(b,q,LowryThings.quarters(1));
                besideDozing(f,p,q);
                h.assertTrue(LowryReaders.rob(p,q,b),"the hand taken");
                h.assertTrue(held(p,LowryRegistry.QUARTER.get())==1&&held(q,LowryRegistry.QUARTER.get())==0,"the quarter moved");
                h.assertTrue(held(q,Items.WRITTEN_BOOK)==1&&held(p,Items.WRITTEN_BOOK)==0,"the book stays");
                h.assertTrue(names(f.own(p,P).getList("RobbedReaders",10),"Name",q.getGameProfile().getName()),"whom: "+f.own(p,P));
                h.assertFalse(f.own(q,P).contains("RobbedBy"),"q not told");})
            .thenSucceed();
    }
    /** q carries only a book brought in: nothing of Lowry's, nothing taken. */
    @GameTest(template="empty",batch="until_evening_readers_ours",timeoutTicks=4000)
    public static void onlyLowrysThings(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        two(h,f,c,"readersours")
            .thenExecute(()->{var p=c[0];var q=c[1];q.getInventory().clearContent();q.getInventory().add(new ItemStack(Items.WRITTEN_BOOK));
                besideDozing(f,p,q);LowryReaders.rob(p,q,f.base(P));
                h.assertTrue(held(q,Items.WRITTEN_BOOK)==1&&held(p,Items.WRITTEN_BOOK)==0,"the book stays");
                h.assertFalse(f.own(p,P).contains("RobbedReaders"),"nothing taken");})
            .thenSucceed();
    }
    /** q awake: nothing taken. */
    @GameTest(template="empty",batch="until_evening_readers_awake",timeoutTicks=4000)
    public static void awakeIsNotRobbed(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        two(h,f,c,"readersawake")
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);var p=c[0];var q=c[1];LowryReaders.lendFor(b,q,LowryThings.quarters(1));
                p.teleportTo(l,q.getX()+1,q.getY(),q.getZ(),java.util.Set.of(),90,0);UntilEveningBoxTests.turn(f,p,-1);
                h.assertFalse(LowryReaders.rob(p,q,b),"not taken");
                h.assertTrue(held(q,LowryRegistry.QUARTER.get())==1&&held(p,LowryRegistry.QUARTER.get())==0,"the quarter stays");})
            .thenSucceed();
    }
    /** Ro awake and facing p: p is seen, nothing is taken, and Ro tells q, whose record names p. */
    @GameTest(template="empty",batch="until_evening_readers_seen",timeoutTicks=4000)
    public static void seenByTheCamp(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        two(h,f,c,"readersseen")
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);var p=c[0];var q=c[1];LowryReaders.lendFor(b,q,LowryThings.quarters(1));
                LowryBlows.putDown(b,q);var ro=LowryPeople.find(l,b,LowryPeople.RO);
                p.teleportTo(l,ro.getX()+1.5,ro.getY(),ro.getZ(),java.util.Set.of(),90,0);UntilEveningBoxTests.turn(f,p,LowryPeople.RO);
                h.assertTrue(LowryReaders.rob(p,q,b),"the hand taken");
                h.assertTrue(held(q,LowryRegistry.QUARTER.get())==1&&held(p,LowryRegistry.QUARTER.get())==0,"nothing taken");
                h.assertTrue(f.own(p,P).getInt("SeenTaking")>0,"seen");
                var by=f.own(q,P).getList("RobbedBy",10);
                h.assertTrue(names(by,"Name",p.getGameProfile().getName())&&names(by,"Seer","Ro"),"told by Ro: "+by);})
            .thenSucceed();
    }
    /** A second try the same day takes nothing; the next day it takes again. */
    @GameTest(template="empty",batch="until_evening_readers_once",timeoutTicks=4000)
    public static void oncePerDay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        two(h,f,c,"readersonce")
            .thenExecute(()->{var b=f.base(P);var p=c[0];var q=c[1];LowryReaders.lendFor(b,q,LowryThings.quarters(3));
                besideDozing(f,p,q);LowryReaders.rob(p,q,b);LowryReaders.rob(p,q,b);
                h.assertTrue(held(p,LowryRegistry.QUARTER.get())==1,"one a day: "+held(p,LowryRegistry.QUARTER.get()));
                UntilEvening.toDay(f.level(P),b,5);})
            .thenIdle(2)
            .thenExecute(()->{var b=f.base(P);var p=c[0];var q=c[1];UntilEveningCarryTests.allStrong(b);besideDozing(f,p,q);LowryReaders.rob(p,q,b);
                h.assertTrue(held(p,LowryRegistry.QUARTER.get())==2,"the next day: "+held(p,LowryRegistry.QUARTER.get()));})
            .thenSucceed();
    }
    /** q holds Walt's letter: robbed, it is p's, and p is the one who has it. */
    @GameTest(template="empty",batch="until_evening_readers_letter",timeoutTicks=4000)
    public static void theLetterChangesHands(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        two(h,f,c,"readersletter")
            .thenExecute(()->{var b=f.base(P);var p=c[0];var q=c[1];LowryReaders.lendFor(b,q,LowryThings.quarters(1));LowryReaders.letterFor(b,q);
                besideDozing(f,p,q);LowryReaders.rob(p,q,b);
                h.assertTrue(!UntilEveningLetterTests.letter(p).isEmpty()&&UntilEveningLetterTests.letter(q).isEmpty(),"the letter first");
                h.assertTrue(held(q,LowryRegistry.QUARTER.get())==1,"only the letter");
                h.assertTrue(p.getUUID().equals(LowryLetter.holder(b)),"p has it");
                h.assertTrue(f.own(p,P).getInt("Letter")==3,"Letter 3: "+f.own(p,P).getInt("Letter"));})
            .thenSucceed();
    }
    /** Day 17: the first reader asked says "I can't", and Walt asks the second; he does not ask the first again. */
    @GameTest(template="empty",batch="until_evening_readers_walt",timeoutTicks=4000)
    public static void waltAsksAnother(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"readerswalt")
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),6))
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];var q=c[1];
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.WALT);h.assertTrue(Talk.choose(p,"I can't"),"I can't");Talk.close(p);
                UntilEveningPeopleTests.talkTo(f,q,LowryPeople.WALT);h.assertTrue(Talk.replies(q).contains("I will"),"the other is asked: "+Talk.replies(q));
                Talk.close(q);UntilEveningPeopleTests.talkTo(f,p,LowryPeople.WALT);h.assertFalse(Talk.replies(p).contains("I will"),"not asked again: "+Talk.replies(p));})
            .thenSucceed();
    }
    /** Day 17: the first reader asked leaves without answering, and Walt asks the second. */
    @GameTest(template="empty",batch="until_evening_readers_walt_gone",timeoutTicks=4000)
    public static void waltAsksAnotherWhenTheFirstLeaves(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"readerswaltgone")
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),6))
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];var q=c[1];
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.WALT);h.assertTrue(Talk.replies(p).contains("I will"),"asked");
                p.server.getPlayerList().remove(p);
                UntilEveningPeopleTests.talkTo(f,q,LowryPeople.WALT);h.assertTrue(Talk.replies(q).contains("I will"),"the other is asked: "+Talk.replies(q));})
            .thenSucceed();
    }
    /** Pure: the robber's line and the robbed one's. */
    @GameTest(template="empty",batch="until_evening_readers_lines",timeoutTicks=200)
    public static void robbedLines(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");
        var robbed=new ListTag();var t=new CompoundTag();t.putInt("Day",10);t.putString("Name","Bo");t.putString("Thing","a quarter");robbed.add(t);own.put("RobbedReaders",robbed);
        var by=new ListTag();var u=new CompoundTag();u.putInt("Day",14);u.putString("Name","Ann");u.putString("Seer","Ro");by.add(u);own.put("RobbedBy",by);
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("I went through Bo's pockets while they slept, and took a quarter."),"robbed: "+all);
        h.assertTrue(all.contains("Ro told me Ann had been in my pockets while I slept."),"told: "+all);
        h.succeed();
    }
    /** 0.4.826: Ro sees the hand in the pocket at stage 2: beaten, and the beating costs them. */
    @GameTest(template="empty",batch="until_evening_readers_cost",timeoutTicks=4000)
    public static void theBeatingCostsThem(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        two(h,f,c,"readerscost")
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);var p=c[0];var q=c[1];LowryReaders.lendFor(b,q,LowryThings.quarters(1));LowryHunger.gauge(p,12);
                LowryBlows.putDown(b,q);var ro=LowryPeople.find(l,b,LowryPeople.RO);
                p.teleportTo(l,ro.getX()+1.5,ro.getY(),ro.getZ(),java.util.Set.of(),90,0);UntilEveningBoxTests.turn(f,p,LowryPeople.RO);
                h.assertTrue(LowryReaders.rob(p,q,b),"the hand taken");
                h.assertTrue(f.own(p,P).getInt("Punished")==1&&LowryBox.down(b,p.getUUID()),"beaten: "+f.own(p,P));
                h.assertTrue(LowryHunger.gauge(p)==12-LowryBeat.HURT,"the beating costs them: "+LowryHunger.gauge(p));})
            .thenSucceed();
    }
    /** 0.4.826: seen at it by another camp: caught, and their record says so. */
    @GameTest(template="empty",batch="until_evening_readers_caught",timeoutTicks=4000)
    public static void caughtByAnotherCamp(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        two(h,f,c,"readerscaught")
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);var p=c[0];var q=c[1];LowryReaders.lendFor(b,q,LowryThings.quarters(1));
                LowryBlows.putDown(b,q);var rudd=LowryPeople.find(l,b,LowryPeople.RUDD);
                p.teleportTo(l,rudd.getX()+1.5,rudd.getY(),rudd.getZ(),java.util.Set.of(),90,0);UntilEveningBoxTests.turn(f,p,LowryPeople.RUDD);
                h.assertTrue(LowryPeople.seenBy(l,b,p)==LowryPeople.RUDD,"Rudd sees: "+LowryPeople.seenBy(l,b,p));
                h.assertTrue(LowryReaders.rob(p,q,b),"the hand taken");
                h.assertTrue(held(p,LowryRegistry.QUARTER.get())==0&&LowryBox.down(b,p.getUUID()),"nothing taken, and beaten down");
                h.assertTrue(f.own(p,P).getInt("Caught")==1,"their record has it: "+f.own(p,P).getInt("Caught"));})
            .thenSucceed();
    }
}
