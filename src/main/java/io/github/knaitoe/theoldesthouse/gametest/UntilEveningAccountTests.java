package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.778, Until Evening, part 8 (docs/UNTIL_EVENING_0_4_778.md): the account, in the reader's hands as the coach's door opens on the
 * hall, written from what was recorded; Until Evening as a Witness source, resolved by riding out and not by walking the cut; the
 * House dealing it once.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningAccountTests {
    private UntilEveningAccountTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_account_hands") public static void hands(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_account_room") public static void room(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_account_once") public static void once(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_account_cut") public static void cut(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_account_lines") public static void lines(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_account_note") public static void note(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_account_note_once") public static void noteOnce(ServerLevel l){UntilEveningTests.close();}

    /** The accounts a reader carries. */
    /** Whether the House would deal the story to this reader as their record stands, once it has taken them deep enough: from 0.4.778
     * it is dealt from depth 10, and a test reader has no depth of their own. */
    static boolean dealtDeep(LiteraryTests.Fixture f,ServerPlayer p){
        var deep=new LabyrinthData();var id=p.getUUID();
        for(int i=1;i<=UntilEvening.DEPTH;i++)deep.pushReturn(id,new LabyrinthData.Waypoint(io.github.knaitoe.theoldesthouse.house.HouseDimensions.INTERIOR,new Vec3(i,64,0),0F,true));
        deep.setStateEntry(WitnessAccount.STATE,id.toString(),f.data().stateEntry(WitnessAccount.STATE,id.toString()));LiteraryVignettes.save(deep,id,P,f.own(p,P));
        return UntilEvening.dealable(deep,id)&&LiteraryVignettes.canDeal(deep,id,P);
    }
    static int accounts(ServerPlayer p){
        int n=0;var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){var c=inv.getItem(i).get(DataComponents.WRITTEN_BOOK_CONTENT);if(c!=null&&c.title().raw().equals("The account: Lowry Transfer"))n++;}
        return n;
    }
    static String firstPage(ServerPlayer p){
        var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){var c=inv.getItem(i).get(DataComponents.WRITTEN_BOOK_CONTENT);if(c!=null&&c.title().raw().equals("The account: Lowry Transfer"))return c.pages().getFirst().raw().getString();}
        return "";
    }
    /** The plate from Benny, eaten. */
    static void eatThePlate(LiteraryTests.Fixture f,ServerPlayer p){
        UntilEveningPeopleTests.talkTo(f,p,LowryPeople.BENNY);UntilEveningLastTests.holdThePlate(p);
        var s=p.getMainHandItem();var was=s.copy();var left=s.finishUsingItem(f.level(P),p);p.setItemInHand(InteractionHand.MAIN_HAND,left);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish(p,was,0,left));
    }

    /** Out to the hall: the account in their hands, opening "One night at Lowry Transfer."; the Witness line; the story finished. */
    @GameTest(template="empty",batch="until_evening_account_hands",timeoutTicks=20000)
    public static void theAccountInTheirHands(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var back=new Vec3[1];
        UntilEveningOutTests.onNineteen(h,f,c,"hands")
            .thenWaitUntil(()->h.assertTrue(LowryLast.bennyAtBin(f.base(P)),"Benny by the bin"))
            .thenExecute(()->{eatThePlate(f,c[0]);back[0]=UntilEveningTests.sendable(f,c[0]);
                h.assertTrue(dealtDeep(f,c[0]),"dealt while unfinished");})
            .thenWaitUntil(()->h.assertTrue(LowryLast.doorsOpen(f.base(P)),"the doors"))
            .thenExecute(()->UntilEveningOutTests.aboardB(f,c[0],0))
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"the offer"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.TAKE_IT))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenIdle(25)
            .thenExecute(()->{var p=c[0];var own=f.own(p,P);
                h.assertTrue(accounts(p)==1,"the account: "+accounts(p));
                h.assertTrue(firstPage(p).startsWith("One night at Lowry Transfer."),"its opening: "+firstPage(p));
                h.assertTrue(own.getBoolean("Completed")&&own.getString("Outcome").equals("ate_at_lowry"),"finished, ate at Lowry: "+own.getString("Outcome"));
                h.assertTrue(own.contains("OutDay"),"the day they rode out, kept for afterwards");
                h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.UNTIL_EVENING),"the Witness line");
                h.assertFalse(dealtDeep(f,p),"never dealt again");})
            .thenSucceed();
    }

    /** With no room in their inventory, the account is owed, and is in their hands at the hall once there is room. */
    @GameTest(template="empty",batch="until_evening_account_room",timeoutTicks=20000)
    public static void theAccountWaitsForRoom(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var back=new Vec3[1];
        UntilEveningOutTests.atTheDoors(h,f,c,"room")
            .thenExecute(()->{var p=c[0];back[0]=UntilEveningTests.sendable(f,p);
                var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)inv.setItem(i,new ItemStack(Items.COBBLESTONE,64));
                UntilEveningOutTests.aboardB(f,p,0);})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"the offer"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.LEAVE_IT))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenIdle(25)
            .thenExecute(()->{var p=c[0];
                h.assertTrue(accounts(p)==0&&f.own(p,P).getBoolean("AccountOwed"),"owed: "+accounts(p));
                p.getInventory().setItem(0,ItemStack.EMPTY);})
            .thenIdle(20)
            .thenExecute(()->{var p=c[0];
                h.assertTrue(accounts(p)==1,"given: "+accounts(p));
                h.assertFalse(f.own(p,P).getBoolean("AccountOwed"),"no longer owed");})
            .thenSucceed();
    }

    /** An owed account is not given to a reader lying dead, whose inventory would not go with them: it waits until they are alive. */
    @GameTest(template="empty",batch="until_evening_account_dead",timeoutTicks=200)
    public static void anOwedAccountWaitsForTheLiving(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"until_evening_owed_dead");var d=LabyrinthData.get(h.getLevel().getServer());var id=p.getUUID();
        var own=LiteraryVignettes.personal(d,id,P);own.putLong("Committed",1);own.putString("Kiosk","COFFEE");own.putString(LowryOut.ENDING,"went_out_hungry");
        own.putBoolean("AccountOwed",true);LiteraryVignettes.save(d,id,P,own);
        p.setHealth(0);
        h.startSequence().thenIdle(12)
            .thenExecute(()->{h.assertTrue(accounts(p)==0&&LiteraryVignettes.personal(d,id,P).getBoolean("AccountOwed"),"not given to the dead: "+accounts(p));p.setHealth(20);})
            .thenIdle(12)
            .thenExecute(()->{h.assertTrue(accounts(p)==1&&!LiteraryVignettes.personal(d,id,P).getBoolean("AccountOwed"),"given once they are alive: "+accounts(p));NativeTestPlayers.remove(p);})
            .thenSucceed();
    }

    /** The bus out handling a reader twice gives one account. */
    @GameTest(template="empty",batch="until_evening_account_once",timeoutTicks=8000)
    public static void oneAccountOnly(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"once")
            .thenExecute(()->{var p=c[0];var own=f.own(p,P);own.putString(LowryOut.ENDING,"went_out_hungry");
                LowryAccount.complete(p,own);LowryAccount.complete(p,own);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
                h.assertTrue(accounts(p)==1,"one account: "+accounts(p));})
            .thenSucceed();
    }

    /** Walking the cut: no Witness line, not finished, and the House still deals it. */
    @GameTest(template="empty",batch="until_evening_account_cut",timeoutTicks=8000)
    public static void theCutResolvesNothing(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var back=new Vec3[1];
        UntilEveningPeopleTests.inside(h,f,c,"cut")
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),1))
            .thenIdle(2)
            .thenExecute(()->{back[0]=UntilEveningTests.sendable(f,c[0]);UntilEveningStaffTests.at(f,c[0],-20.5,-195.5);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenIdle(25)
            .thenExecute(()->{var p=c[0];var own=f.own(p,P);
                h.assertTrue(own.getString(LowryOut.ENDING).equals(LowryOut.WALKED),"walked the cut");
                h.assertFalse(own.getBoolean("Completed")||own.getBoolean("Ready")||own.contains("Outcome"),"nothing resolved: "+own.getAllKeys());
                h.assertFalse(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.UNTIL_EVENING),"no Witness line");
                h.assertTrue(accounts(p)==0,"no account");
                h.assertTrue(dealtDeep(f,p),"dealt again");})
            .thenSucceed();
    }

    /** The account says whom, from the record: the plate, the board and the receipt side by side, and the bar last. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void theAccountSaysWhom(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString("Kiosk","COFFEE");own.putInt("Plate",1);own.putInt("AtePlate",1);
        own.putString(LowryOut.ENDING,"ate_at_lowry");own.putInt("TookCandy",1);own.putLong("ReceiptDay",40);
        var lines=LowryAccount.lines(own);var all=String.join("\n",lines);
        h.assertTrue(lines.getFirst().equals("One night at Lowry Transfer."),"opens: "+lines.getFirst());
        h.assertTrue(all.contains("Benny brought me a plate from the fire. He said it was Walt, and that Walt said yes. I ate it."),"the plate: "+all);
        h.assertTrue(all.contains("The board over the bay said 19.")&&all.contains("My receipt from the last stop says 02/10, 11:52 PM."),"side by side: "+all);
        h.assertTrue(lines.getLast().endsWith("I took it."),"the bar last: "+lines.getLast());
        h.succeed();
    }
    /** Rudd's table, and what was eaten there never named. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void theTableIsNeverNamed(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putInt("Table",5);own.putInt("AteAtTable",1);own.putString(LowryOut.ENDING,"ate_at_lowry");
        var all=String.join("\n",LowryAccount.lines(own));
        h.assertTrue(all.contains("On day 14 Rudd gave me a chair at his table in the staff room, and I ate there. Nobody said what it was."),"the table: "+all);
        for(var word:List.of("meat","flesh","body","bodies"))h.assertFalse(java.util.regex.Pattern.compile("\\b"+word+"\\b").matcher(all.toLowerCase(java.util.Locale.ROOT)).find(),"never named: "+word);
        h.succeed();
    }
    /** Decision 10: out hungry, having eaten nobody and fed every one of the six, has a line of its own. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void fedEverybody(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString(LowryOut.ENDING,"went_out_hungry");
        var fed=new CompoundTag();for(int i=0;i<6;i++)fed.putInt(Integer.toString(i),1);own.put("Fed",fed);
        var line="Each of the six I sat with had food from my hands at least once. I went out hungry.";
        h.assertTrue(LowryAccount.lines(own).contains(line),"fed everybody: "+LowryAccount.lines(own));
        fed.remove("5");own.put("Fed",fed);
        h.assertTrue(!LowryAccount.lines(own).contains(line)&&LowryAccount.lines(own).contains("I went out hungry."),"not everybody: "+LowryAccount.lines(own));
        h.succeed();
    }

    /** How far into its leg the ride is, for this reader. */
    static long legTicks(LiteraryTests.Fixture f,ServerPlayer p){return f.level(P).getGameTime()-UntilEvening.ride(f.base(P),p).legStart();}
    static boolean noteOpen(ServerPlayer p){
        if(!(p.containerMenu instanceof LiteraryVignettes.Pages pages))return false;var c=pages.original().get(DataComponents.WRITTEN_BOOK_CONTENT);
        return c!=null&&c.title().raw().equals("A note on the door");
    }

    /** A reader who has never read it: the note opens as they come aboard, and the first leg's clock stands until it is read. */
    @GameTest(template="empty",batch="until_evening_account_note",timeoutTicks=3000)
    public static void aNoteBeforeTheBus(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var start=new long[1];
        UntilEveningTests.riding(h,f,c,"unread",false)
            .thenExecute(()->{h.assertTrue(noteOpen(c[0]),"the note is open as they come aboard: "+c[0].containerMenu);start[0]=legTicks(f,c[0]);})
            .thenIdle(100)
            .thenExecute(()->{long t=legTicks(f,c[0]);h.assertTrue(Math.abs(t-start[0])<=1,"the first leg's clock stands while it is unread: "+start[0]+" then "+t);
                h.assertTrue(UntilEvening.leg(f.base(P))==LowryRide.Leg.TO_KIOSK,"still on the first leg");
                h.assertTrue(UntilEveningQuartersTests.told(c[0]).contains(LowryTexts.NOTE_WAITS),"told why the coach waits");
                c[0].closeContainer();UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.WALT);h.assertTrue(noteOpen(c[0]),"put away unread, a hand on anyone aboard gives it again: "+c[0].containerMenu);
                UntilEveningTests.noted(f,c[0]);start[0]=legTicks(f,c[0]);})
            .thenIdle(40)
            .thenExecute(()->{long t=legTicks(f,c[0]);h.assertTrue(t-start[0]>=39,"and runs once it is read: "+start[0]+" then "+t);})
            .thenSucceed();
    }
    /** Read once, never shown again: a second arrival opens nothing. */
    @GameTest(template="empty",batch="until_evening_account_note_once",timeoutTicks=3000)
    public static void readOnce(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningTests.riding(h,f,c,"once")
            .thenExecute(()->{var p=c[0];var own=f.own(p,P);UntilEvening.arrive(p,f.base(P),own);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
                h.assertTrue(p.containerMenu==p.inventoryMenu,"nothing opens on a second arrival: "+p.containerMenu);})
            .thenSucceed();
    }

    /** 0.4.778: the account names a reader of the party who walked the cut, and the board's day. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void theAccountNamesThem(GameTestHelper h){
        var own=new CompoundTag();own.putLong("Committed",1);own.putString("Kiosk","COFFEE");own.putString(LowryOut.ENDING,"went_out_hungry");
        var went=new CompoundTag();went.putInt("Ana",10);own.put("WentDown",went);
        var lines=LowryAccount.lines(own);
        h.assertTrue(lines.contains("Ana walked down the cut on day 10, and did not come back."),"named: "+lines);
        h.succeed();
    }
    /** 0.4.778: the Witness line names who rode out together. */
    @GameTest(template="empty",batch="until_evening_account_lines",timeoutTicks=200)
    public static void rodeOutTogether(GameTestHelper h){
        var scene=SharedVignettes.together(P);
        h.assertTrue(scene!=null,"a coda for riding out together");
        String line=scene.coda("ate_at_lowry",List.of("Ana"),List.of("Ben"));
        h.assertTrue(line.equals("Ana and Ben rode out on the coach with me."),"together: "+line);
        h.succeed();
    }
}
