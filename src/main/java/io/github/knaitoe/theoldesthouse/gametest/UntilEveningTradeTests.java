package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.775, Until Evening, part 5 (docs/UNTIL_EVENING_0_4_775.md): trading with Sumner Falls, the poor camp, from day 2 (Gil's coat,
 * Marnie's cigarettes, Lyle's paperback, each once, for a bad bargain or a good one), and Ro's cards, which Ro always wins.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningTradeTests {
    private UntilEveningTradeTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_trade_gil") public static void gil(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_trade_lyle") public static void lyle(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_trade_once") public static void once(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_trade_short") public static void shortOfIt(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_trade_cards") public static void cards(ServerLevel l){UntilEveningTests.close();}

    /** Nothing in the reader's main hand, so a hand on a person is not a gift. */
    static void emptyHand(ServerPlayer p){
        var inv=p.getInventory();var s=inv.getSelected();if(s.isEmpty())return;
        for(int i=inv.items.size()-1;i>=9;i--)if(inv.getItem(i).isEmpty()){inv.setItem(i,s);inv.setItem(inv.selected,ItemStack.EMPTY);return;}
    }
    /** Something lent to the reader in their run, kept out of their hand. */
    static void lend(LiteraryTests.Fixture f,ServerPlayer p,ItemStack s){
        var own=f.own(p,P);LowryThings.lend(p,s,own.getLong("LowryRun"),own);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);emptyHand(p);
    }
    static int count(ServerPlayer p,Item item){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(item)&&LowryThings.lent(s))n+=s.getCount();}return n;}
    static GameTestSequence dayTwo(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String name){
        return UntilEveningPeopleTests.inside(h,f,c,name).thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),1)).thenIdle(2);
    }

    /** On day 2, Gil offers his coat for something to eat. One cracker of three is a bad bargain, and he takes it. */
    @GameTest(template="empty",batch="until_evening_trade_gil",timeoutTicks=4000)
    public static void aBadBargainForGil(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        dayTwo(h,f,c,"gil")
            .thenExecute(()->{
                var p=c[0];lend(f,p,LowryThings.food(LowryThings.Food.CRACKERS,3));
                var gil=UntilEveningPeopleTests.talkTo(f,p,LowryPeople.GIL);h.assertTrue(gil!=null,"Gil");
                h.assertTrue(Talk.replies(p).contains("Give one thing")&&Talk.replies(p).contains("Give three things"),"the coat offered: "+Talk.replies(p));
                h.assertTrue(gil.saidWithin(LowryTexts.TRADE_LINE[0],40),"Gil's offer");
                h.assertTrue(Talk.choose(p,"Give one thing"),"one thing");
                h.assertTrue(UntilEveningBoxTests.held(p,LowryThings.Food.CRACKERS)==2,"two crackers left: "+UntilEveningBoxTests.held(p,LowryThings.Food.CRACKERS));
                h.assertTrue(count(p,LowryRegistry.COAT.get())==1,"a lent coat");
                h.assertTrue(f.own(p,P).getCompound("Traded").getInt(Integer.toString(LowryPeople.GIL))==1,"a bad bargain");
                h.assertTrue(gil.saidWithin("That's fair.",40),"Gil says so");
                h.assertTrue(LowryTrade.given(f.base(P),LowryPeople.GIL)==1,"one thing given to Gil");
                // 0.4.786 (owner: "let the player actually wear the coat too"): used from the hand, the coat goes on, and it is still the
                // lent coat that comes back.
                int slot=-1;for(int i=0;i<9;i++)if(p.getInventory().getItem(i).is(LowryRegistry.COAT.get()))slot=i;
                if(slot<0){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(LowryRegistry.COAT.get())){var s=inv.getItem(i);inv.setItem(i,inv.getItem(0));inv.setItem(0,s);slot=0;break;}}
                p.getInventory().selected=slot;
                p.getMainHandItem().use(f.level(P),p,net.minecraft.world.InteractionHand.MAIN_HAND);
                h.assertTrue(p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(LowryRegistry.COAT.get()),"the coat is worn: "+p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST));
                h.assertTrue(count(p,LowryRegistry.COAT.get())==1,"and still the lent coat");})
            .thenSucceed();
    }

    /** Lyle offers his paperback for quarters, for the phone. Four of six is a good bargain. */
    @GameTest(template="empty",batch="until_evening_trade_lyle",timeoutTicks=4000)
    public static void aGoodOneForLyle(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        dayTwo(h,f,c,"lyle")
            .thenExecute(()->{
                var p=c[0];UntilEveningQuartersTests.quarters(f,p,6);emptyHand(p);
                var lyle=UntilEveningPeopleTests.talkTo(f,p,LowryPeople.LYLE);h.assertTrue(lyle!=null,"Lyle");
                h.assertTrue(Talk.choose(p,"Give four quarters"),"four quarters: "+Talk.replies(p));
                h.assertTrue(UntilEveningQuartersTests.quarters(p)==2,"two left: "+UntilEveningQuartersTests.quarters(p));
                h.assertTrue(count(p,LowryRegistry.PAPERBACK.get())==1,"a lent paperback");
                h.assertTrue(f.own(p,P).getCompound("Traded").getInt(Integer.toString(LowryPeople.LYLE))==2,"a good bargain");
                h.assertTrue(lyle.saidWithin("Four? Thanks!",40),"Lyle says so");})
            .thenSucceed();
    }

    /** Once Gil has traded, a hand on him is talk, as before. */
    @GameTest(template="empty",batch="until_evening_trade_once",timeoutTicks=4000)
    public static void onlyOnce(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        dayTwo(h,f,c,"once")
            .thenExecute(()->{
                var p=c[0];lend(f,p,LowryThings.food(LowryThings.Food.CRACKERS,3));
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.GIL);h.assertTrue(Talk.choose(p,"Give one thing"),"traded");
                Talk.close(p);var gil=UntilEveningPeopleTests.talkTo(f,p,LowryPeople.GIL);
                h.assertFalse(Talk.replies(p).contains("Give one thing"),"no second offer: "+Talk.replies(p));
                h.assertTrue(count(p,LowryRegistry.COAT.get())==1&&UntilEveningBoxTests.held(p,LowryThings.Food.CRACKERS)==2,"nothing more changes hands");
                h.assertTrue(f.own(p,P).getCompound("Words").contains("L"+LowryPeople.GIL),"his own talk, as before");})
            .thenSucceed();
    }

    /** With nothing to eat, a bargain for food is refused, and nothing changes hands. */
    @GameTest(template="empty",batch="until_evening_trade_short",timeoutTicks=4000)
    public static void shortOfIt(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        dayTwo(h,f,c,"short")
            .thenExecute(()->{
                var p=c[0];emptyHand(p);UntilEveningQuartersTests.told(p);
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.GIL);
                h.assertTrue(Talk.choose(p,"Give one thing"),"one thing: "+Talk.replies(p));
                h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.TRADE_SHORT),"told");
                h.assertTrue(count(p,LowryRegistry.COAT.get())==0,"no coat");
                h.assertFalse(f.own(p,P).getCompound("Traded").contains(Integer.toString(LowryPeople.GIL)),"no trade");})
            .thenSucceed();
    }

    /** Ro, at his cards, cuts the reader for their candy bar after his day's line, and wins. Once a day. */
    @GameTest(template="empty",batch="until_evening_trade_cards",timeoutTicks=4000)
    public static void roAlwaysWins(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        dayTwo(h,f,c,"cards")
            .thenExecute(()->{
                var p=c[0];lend(f,p,LowryThings.food(LowryThings.Food.CANDY,1));
                var ro=LowryPeople.find(f.level(P),f.base(P),LowryPeople.RO);h.assertTrue(ro!=null&&ro.gesture()==LowryPeople.CARDS,"Ro at his cards");
                int was=LowryBox.need(f.base(P),LowryPeople.RO);
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.RO);
                h.assertTrue(f.own(p,P).getCompound("Words").contains("L"+LowryPeople.RO),"his own line first");
                h.assertTrue(Talk.replies(p).contains("Cut")&&Talk.replies(p).contains("Not now"),"the cut offered: "+Talk.replies(p));
                h.assertTrue(Talk.choose(p,"Cut"),"cut");
                h.assertTrue(UntilEveningBoxTests.held(p,LowryThings.Food.CANDY)==0,"the candy bar gone");
                h.assertTrue(LowryBox.need(f.base(P),LowryPeople.RO)==was+2,"Ro eats it: "+was+" to "+LowryBox.need(f.base(P),LowryPeople.RO));
                h.assertTrue(f.own(p,P).getInt("LostAtCards")==1,"lost at cards");
                h.assertTrue(ro.saidWithin(LowryTexts.CARDS_WON,40),"Ro says so");
                lend(f,p,LowryThings.food(LowryThings.Food.CANDY,1));Talk.close(p);
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.RO);
                h.assertFalse(Talk.replies(p).contains("Cut"),"no second cut that day: "+Talk.replies(p));})
            .thenSucceed();
    }
}
