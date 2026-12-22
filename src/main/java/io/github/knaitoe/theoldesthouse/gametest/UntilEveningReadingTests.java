package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 0.4.798, Until Evening, the camp, part 9: reading (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-9.md). */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening")
@PrefixGameTestTemplate(false)
public final class UntilEveningReadingTests {
    private UntilEveningReadingTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_reading_shelf") public static void shelf(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_reading_lost") public static void lostAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_reading_hand") public static void hand(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_reading_count") public static void count(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_reading_given") public static void given(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_reading_lap") public static void lap(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_reading_list") public static void list(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_reading_crossed") public static void crossed(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_reading_fresh") public static void fresh(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_reading_ruth") public static void ruthAfter(ServerLevel l){UntilEveningTests.close();}

    /** Every page of a held paper, as plain text. */
    static List<String> pages(ItemStack s){
        var out=new ArrayList<String>();var c=s.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if(c!=null)for(var p:c.pages())out.add(p.raw().getString());
        return out;
    }
    static String text(ItemStack s){return String.join("\n",pages(s));}
    /** The paperbacks a reader holds, in their inventory's order. */
    static List<ItemStack> paperbacks(ServerPlayer p){
        var out=new ArrayList<ItemStack>();var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(LowryRegistry.PAPERBACK.get()))out.add(inv.getItem(i));
        return out;
    }
    /** Uses what the reader holds in their main hand, as a right click in the air. */
    static void useHeld(ServerPlayer p){p.getMainHandItem().use(p.serverLevel(),p,InteractionHand.MAIN_HAND);}
    /** Whether a component, or any part of it, reading {@code name} is struck through. */
    static boolean struck(Component c,String name){
        if(c.getString().equals(name)&&c.getStyle().isStrikethrough())return true;
        for(var s:c.getSiblings())if(struck(s,name))return true;
        return false;
    }
    static boolean struckOnList(ItemStack list,String name){
        var c=list.get(DataComponents.WRITTEN_BOOK_CONTENT);if(c==null)return false;
        for(var p:c.pages())if(struck(p.raw(),name))return true;
        return false;
    }

    // ------------------------------------------------------------------------------------------------ Task 1: the paperbacks
    /** Six hands on the break room's shelf: the six titles in order, each with a name inside its cover; a seventh finds it empty. */
    @GameTest(template="empty",batch="until_evening_reading_shelf",timeoutTicks=4000)
    public static void sixOnTheShelf(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"readshelf",2)
            .thenExecute(()->{var p=c[0];var b=f.base(P);UntilEveningStaffTests.inside(f,p);
                for(int i=0;i<LowryReading.TITLES;i++)h.assertTrue(UntilEveningStaffTests.use(f,p,b.offset(-25,0,-170)),"a hand on the shelf: "+i);
                var got=paperbacks(p);h.assertTrue(got.size()==LowryReading.TITLES,"six: "+got.size());
                for(int i=0;i<got.size();i++){var s=got.get(i);
                    h.assertTrue(LowryReading.title(s)==i,"in order: "+i+" is "+LowryReading.title(s));
                    h.assertTrue(pages(s).getFirst().contains("Inside the cover")&&pages(s).size()>=4,"a name inside, and pages: "+i);
                    h.assertTrue(LowryThings.lent(s),"lent, as before: "+i);}
                UntilEveningStaffTests.use(f,p,b.offset(-25,0,-170));
                h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.SHELF_EMPTY)&&paperbacks(p).size()==LowryReading.TITLES,"then empty");})
            .thenSucceed();
    }
    /** One in each other camp: Ada's hymns, Benny's crosswords, a Corliss passenger's romance, and Lyle's western to trade. */
    @GameTest(template="empty",batch="until_evening_reading_pure",timeoutTicks=200)
    public static void oneInEachCamp(GameTestHelper h){
        var ada=LowryPockets.pocket(LowryPeople.ADA);
        h.assertTrue(LowryReading.title(ada)==LowryReading.HYMNS&&text(ada).contains(LowryReading.ADA_INSIDE),"Ada's hymns");
        var benny=LowryPockets.pocket(LowryPeople.BENNY);
        h.assertTrue(LowryReading.title(benny)==LowryReading.CROSSWORDS&&text(benny).contains(LowryReading.BENNY_INSIDE),"Benny's crosswords");
        h.assertTrue(text(benny).contains("JOURNEY")&&text(benny).contains("_____"),"half done");
        var corliss=LowryPockets.pocket(LowryPeople.CORLISS_A);
        h.assertTrue(LowryReading.title(corliss)==LowryReading.NURSE&&text(corliss).contains(LowryReading.CORLISS_INSIDE),"a Corliss romance");
        var lyle=LowryTrade.goods(LowryPeople.LYLE);
        h.assertTrue(LowryReading.title(lyle)==LowryReading.WESTERN&&text(lyle).contains(LowryReading.LYLE_INSIDE),"Lyle's western");
        h.succeed();
    }
    /** A paperback used in hand inside the stay opens on a lectern view, and the stay keeps that it was read. */
    @GameTest(template="empty",batch="until_evening_reading_hand",timeoutTicks=4000)
    public static void aPaperbackReads(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"readhand",2)
            .thenExecute(()->{var p=c[0];p.setItemInHand(InteractionHand.MAIN_HAND,LowryReading.paperback(LowryReading.SPY,"Nobody"));useHeld(p);
                h.assertTrue(p.containerMenu instanceof LecternMenu,"open: "+p.containerMenu);
                h.assertTrue((f.own(p,P).getInt("Read")&LowryReading.book(LowryReading.SPY))!=0,"read: "+f.own(p,P).getInt("Read"));})
            .thenSucceed();
    }
    /** The count in hand opens on a lectern view (0.4.776's opened nothing: the vanilla call opens only written books). */
    @GameTest(template="empty",batch="until_evening_reading_count",timeoutTicks=4000)
    public static void theCountOpens(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"readcount",2)
            .thenExecute(()->{var p=c[0];p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(LowryRegistry.COUNT.get()));LowryCount.read(p,InteractionHand.MAIN_HAND);
                h.assertTrue(p.containerMenu instanceof LecternMenu,"open: "+p.containerMenu);
                h.assertTrue((f.own(p,P).getInt("Read")&LowryReading.COUNT)!=0,"read");})
            .thenSucceed();
    }
    /** Outside a stay, a paperback still opens, and no stay's record is touched. */
    @GameTest(template="empty",batch="until_evening_reading_outside",timeoutTicks=200)
    public static void readOutsideRecordsNothing(GameTestHelper h){
        var p=h.makeMockServerPlayerInLevel();
        p.setItemInHand(InteractionHand.MAIN_HAND,LowryReading.paperback(LowryReading.BIRDS,"Nobody"));useHeld(p);
        h.assertTrue(p.containerMenu instanceof LecternMenu,"open: "+p.containerMenu);
        var own=LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),P);
        h.assertTrue(own.getInt("Read")==0,"nothing kept: "+own.getInt("Read"));
        p.closeContainer();p.server.getPlayerList().remove(p);
        h.succeed();
    }
    /** 0.4.799, part 10: Walt's letter kept, finished in a stay and used at home: it opens, and no stay's record is touched. */
    @GameTest(template="empty",batch="until_evening_reading_outside",timeoutTicks=200)
    public static void theLetterOpensAtHome(GameTestHelper h){
        var p=h.makeMockServerPlayerInLevel();
        var s=new ItemStack(LowryRegistry.LETTER.get());
        net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,s,t->{t.putLong("LowryLetterRun",7L);t.putBoolean("Finished",true);});
        s.set(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT,LowryReading.letterBook(LowryReading.letter(6,true,false)).get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT));
        h.assertTrue(LowryLetter.finished(s),"a finished letter");
        p.setItemInHand(InteractionHand.MAIN_HAND,s);useHeld(p);
        h.assertTrue(p.containerMenu instanceof LecternMenu,"open: "+p.containerMenu);
        var own=LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),P);
        h.assertTrue(own.getInt("Read")==0,"nothing kept: "+own.getInt("Read"));
        p.closeContainer();p.server.getPlayerList().remove(p);
        h.succeed();
    }
    /** What a reader read belongs to the stay, and is forgotten on a new ride. */
    @GameTest(template="empty",batch="until_evening_reading_pure",timeoutTicks=200)
    public static void anOldStayHasReadNothing(GameTestHelper h){h.assertTrue(UntilEvening.stays("Read"),"Read is a stay's");h.succeed();}
    /** Every paper's title fits the book's limit, every page fits a page, and none says the story's rule aloud. */
    @GameTest(template="empty",batch="until_evening_reading_pure",timeoutTicks=200)
    public static void thePapersAreShortAndNew(GameTestHelper h){
        var papers=new ArrayList<ItemStack>();
        for(int t=0;t<LowryReading.TITLES;t++)papers.add(LowryReading.paperback(t,LowryReading.shelfInside(t)));
        papers.add(LowryReading.letterBook(LowryReading.letter(6,true,false)));
        papers.add(LowryReading.letterBook(LowryReading.letter(6,false,true)));
        for(var s:papers){
            var c=s.get(DataComponents.WRITTEN_BOOK_CONTENT);h.assertTrue(c!=null&&c.title().raw().length()<=32,"a title: "+(c==null?null:c.title().raw()));
            for(var page:pages(s)){h.assertTrue(page.length()<=256,"a page too long: "+page);h.assertFalse(page.toLowerCase().contains("always lives"),"the rule: "+page);}
        }
        h.succeed();
    }

    // ------------------------------------------------------------------------------------------------ Task 2: Walt's letter
    /** A part for each waking day, the last on day 17 his leave; unfinished it breaks off; with the boy gone it asks nothing for him. */
    @GameTest(template="empty",batch="until_evening_reading_pure",timeoutTicks=200)
    public static void theLetterByDay(GameTestHelper h){
        h.assertTrue(LowryReading.letter(0,true,false).size()==1,"day 1");
        h.assertTrue(LowryReading.letter(2,true,false).size()==3,"day 4");
        var done=LowryReading.letter(6,true,false);h.assertTrue(done.size()==7&&done.getLast().contains("use me")&&done.getLast().contains("Dad"),"day 17: "+done.getLast());
        var broken=LowryReading.letter(6,false,false);h.assertTrue(broken.size()==7&&!broken.getLast().contains("Dad")&&broken.getLast().endsWith("was"),"breaks off: "+broken.getLast());
        var alone=LowryReading.letter(6,true,true);h.assertFalse(alone.getLast().contains("the boy"),"no boy: "+alone.getLast());
        h.assertTrue(done.getLast().contains("the boy"),"the boy: "+done.getLast());
        h.succeed();
    }
    /** On day 17, "I will": the letter has its pages, and opens in hand. */
    @GameTest(template="empty",batch="until_evening_reading_given",timeoutTicks=4000)
    public static void waltGivesAReadableLetter(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"readgiven",6)
            .thenExecute(()->{var p=c[0];UntilEveningLetterTests.willTakeIt(h,f,p);var s=UntilEveningLetterTests.letter(p);
                h.assertTrue(pages(s).size()>=7&&text(s).contains("Dear "+LowryReading.DAUGHTER),"pages: "+pages(s).size());
                h.assertTrue(text(s).contains("Day seventeen"),"to day 17");
                Talk.close(p);p.setItemInHand(InteractionHand.MAIN_HAND,s.copy());useHeld(p);
                h.assertTrue(p.containerMenu instanceof LecternMenu,"open: "+p.containerMenu);
                h.assertTrue((f.own(p,P).getInt("Read")&LowryReading.LETTER)!=0,"read");})
            .thenSucceed();
    }
    /** Day 10, Walt dozing and nobody looking: a stoop takes his letter from his lap, the reader's to keep, written to day 10; on day 17 he
     * asks nobody; a second stoop takes his coat. */
    @GameTest(template="empty",batch="until_evening_reading_lap",timeoutTicks=5000)
    public static void takenFromHisLap(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"readlap",2)
            .thenExecute(()->{var p=c[0];var b=f.base(P);LowryTheft.lap(b,LowryPeople.WALT,0);LowryPeople.find(f.level(P),b,LowryPeople.WALT).gesture(LowryPeople.DOZE);
                UntilEveningRobTests.stoop(f,p,LowryPeople.WALT);
                var s=UntilEveningLetterTests.letter(p);h.assertTrue(!s.isEmpty()&&!LowryThings.lent(s),"his letter, theirs: "+s);
                h.assertTrue(f.own(p,P).getInt("Letter")==2&&p.getUUID().equals(LowryLetter.holder(b)),"taken");
                h.assertTrue(text(s).contains("Day ten")&&!text(s).contains("Day fourteen"),"written to day 10: "+text(s));
                LowryPeople.find(f.level(P),b,LowryPeople.WALT).gesture(LowryPeople.DOZE);UntilEveningRobTests.stoop(f,p,LowryPeople.WALT);
                h.assertTrue(UntilEveningRobTests.held(p,LowryThings.Keep.COAT.item())==1,"then his coat");})
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),6))
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];UntilEveningPeopleTests.talkTo(f,p,LowryPeople.WALT);
                h.assertFalse(Talk.replies(p).contains("I will"),"he does not ask: "+Talk.replies(p));})
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ Task 3: the passenger list
    /** The list names everyone off the coaches, the reader among them. */
    @GameTest(template="empty",batch="until_evening_reading_list",timeoutTicks=4000)
    public static void theListNamesEveryone(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"readlist",2)
            .thenExecute(()->{var p=c[0];var t=text(LowryReading.list(p.server,f.base(P)));
                for(var n:new String[]{"Walt","Odile","Benny","Ro","Mrs. Tran","Daniel","Rudd","Dena","Cope","Gil","Marnie","Lyle","Ada","Lonnie"})
                    h.assertTrue(t.contains(n),"named: "+n);
                h.assertTrue(t.contains(p.getGameProfile().getName()),"the reader: "+p.getGameProfile().getName());})
            .thenSucceed();
    }
    /** A death crosses a name off: Walt's struck through, Odile's not. */
    @GameTest(template="empty",batch="until_evening_reading_crossed",timeoutTicks=4000)
    public static void theDeadAreCrossedOff(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"readcrossed",3)
            .thenExecute(()->{var p=c[0];var b=f.base(P);LowryDeaths.fall(b,LowryPeople.WALT,LowryDeaths.HUNGER);
                var s=LowryReading.list(p.server,b);
                h.assertTrue(struckOnList(s,"Walt"),"Walt crossed off");h.assertFalse(struckOnList(s,"Odile"),"Odile not");})
            .thenSucceed();
    }
    /** The list opened, a death, the list opened again: the second look shows the death (the house keeps a paper's first look). */
    @GameTest(template="empty",batch="until_evening_reading_fresh",timeoutTicks=4000)
    public static void theListIsWrittenFresh(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"readfresh",3)
            .thenExecute(()->{var p=c[0];var b=f.base(P);UntilEveningStaffTests.at(f,p,-20.5,-177.5);var desk=b.offset(LowrySite.SOURCE);
                LowryReading.openList(p,desk);
                h.assertTrue(p.containerMenu instanceof LiteraryVignettes.Pages pages&&!struckOnList(pages.original(),"Walt"),"Walt alive");
                p.closeContainer();LowryDeaths.fall(b,LowryPeople.WALT,LowryDeaths.HUNGER);
                LowryReading.openList(p,desk);
                h.assertTrue(p.containerMenu instanceof LiteraryVignettes.Pages pages&&struckOnList(pages.original(),"Walt"),"then crossed off");
                h.assertTrue((f.own(p,P).getInt("Read")&LowryReading.LIST)!=0,"read");})
            .thenSucceed();
    }

    /** The final review of 0.4.798: a reader the camp ate, or who walked into the snow, is crossed off the list, not left off it. */
    @GameTest(template="empty",batch="until_evening_reading_lost",timeoutTicks=4000)
    public static void aLostReaderIsCrossedOff(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"readlost",3)
            .thenExecute(()->{var p=c[0];var b=f.base(P);var n=p.getGameProfile().getName();
                var before=LowryReading.list(p.server,b);var c0=before.get(DataComponents.WRITTEN_BOOK_CONTENT);
                h.assertTrue(c0!=null&&c0.pages().stream().anyMatch(q->q.raw().getString().contains(n))&&!struckOnList(before,n),"on the list");
                UntilEvening.lose(b,p);
                var s=LowryReading.list(p.server,b);h.assertTrue(struckOnList(s,n),"crossed off: "+n);})
            .thenSucceed();
    }
    /** 0.4.826: Ruth, whom Gannett's camp carried out to the cut and Ada answers for, is on the passenger list by her name, and crossed off it. */
    @GameTest(template="empty",batch="until_evening_reading_ruth",timeoutTicks=4000)
    public static void ruthIsOnTheList(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"readruth",3)
            .thenExecute(()->UntilEvening.dawnNow(f.level(P),f.base(P)))
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];var b=f.base(P);h.assertTrue(LowryDeaths.gone(b,LowryPeople.GANNETT_B),"Ruth has died");
                var list=LowryReading.list(p.server,b);h.assertTrue(text(list).contains("Ruth"),"on the list by her name: "+text(list));h.assertTrue(struckOnList(list,"Ruth Fogle"),"and crossed off");})
            .thenSucceed();
    }
    /** 0.4.826: a name written with its own period inside a paperback's cover ends there, with no second one after it. */
    @GameTest(template="empty",batch="until_evening_reading_pure",timeoutTicks=200)
    public static void onePeriodAfterAName(GameTestHelper h){
        var first=pages(LowryTrade.goods(LowryPeople.LYLE)).get(0);
        h.assertTrue(first.contains(LowryReading.LYLE_INSIDE),"Lyle's name inside the cover: "+first);h.assertFalse(first.contains(".."),"one period after it: "+first);
        h.assertTrue(pages(LowryReading.paperback(LowryReading.BIRDS,LowryReading.BENNY_INSIDE)).get(0).contains("in pen: "+LowryReading.BENNY_INSIDE+"."),"and one after a name without");
        h.succeed();
    }
}
