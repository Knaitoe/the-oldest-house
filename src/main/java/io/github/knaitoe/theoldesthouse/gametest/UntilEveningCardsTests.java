package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.network.CardActionPayload;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;

/** 0.4.797, Until Evening, the camp, part 8: cards with Lowry's dealers (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-8.md). */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningCardsTests {
    private UntilEveningCardsTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    /** The six of a camp (LowryBox.SIX). */
    private static final int SIX=6;
    @AfterBatch(batch="until_evening_cards_bus") public static void bus(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_day4") public static void day4(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_pays") public static void pays(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_walk") public static void walk(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_gone") public static void gone(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_weak") public static void weak(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_call1") public static void call1(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_call2") public static void call2(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_watch") public static void watch(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_lyle") public static void lyle(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_rudd") public static void rudd(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_rudd_paid") public static void ruddPaid(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_rudd_no") public static void ruddNo(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_pack") public static void pack(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_theirs") public static void theirs(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_pass") public static void pass(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_watchcall") public static void watchCall(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_dead") public static void dead(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_down") public static void down(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_rudd_left") public static void ruddLeft(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_across") public static void acrossAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_not_today") public static void notToday(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_ride") public static void rideAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_lyle_down") public static void lyleDownAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_cards_rudd_sleeps") public static void ruddSleepsAfter(ServerLevel l){UntilEveningTests.close();}

    /** Stakes the reader's {@code label} at their table, the third card forced to {@code out}. */
    static void stake(GameTestHelper h,CardTables.Table t,ServerPlayer p,String label,int out){
        var v=CardTables.view(t,p);int i=v.stakes().indexOf(label);h.assertTrue(v.mine()&&i>=0,"may stake "+label+": "+v.stakes());
        // A five and a ten, so the outcome forced can come: a two and an ace leave no card outside.
        t.a=InBetween.card(5,0);t.b=InBetween.card(10,1);t.force=out;CardTables.act(p,new CardActionPayload(t.id,CardTables.STAKE,i));
    }
    static void again(CardTables.Table t,ServerPlayer p){CardTables.act(p,new CardActionPayload(t.id,CardTables.AGAIN,0));}
    static int quarters(ServerPlayer p){return UntilEveningOutTests.count(p,LowryRegistry.QUARTER.get(),true);}
    static void lend(LiteraryTests.Fixture f,ServerPlayer p,ItemStack s){UntilEveningTradeTests.lend(f,p,s);}
    /** Takes {@code n} lent quarters from the reader's inventory, as if spent at the machine. */
    static void spend(ServerPlayer p,int n){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize()&&n>0;i++){var s=inv.getItem(i);if(s.is(LowryRegistry.QUARTER.get())){int k=Math.min(n,s.getCount());s.shrink(k);n-=k;}}}
    /** Day 4 in the waiting room, the reader by Ro, the dealer's own hands off so one hand is seen alone. */
    static GameTestSequence dayFour(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        return UntilEveningPeopleTests.inside(h,f,c,prefix)
            .thenExecute(()->{UntilEvening.toDay(f.level(P),f.base(P),2);UntilEveningCarryTests.allStrong(f.base(P));})
            .thenIdle(2)
            .thenExecute(()->{var ro=LowryPeople.find(f.level(P),f.base(P),LowryPeople.RO);c[0].teleportTo(f.level(P),ro.getX()+1,ro.getY(),ro.getZ(),java.util.Set.of(),0,0);});
    }

    // ------------------------------------------------------------------------------------------------ Task 2: Ro, and the stakes
    /** On the ride to the kiosk Ro deals the reader in: ten shells, a shell won, a shell lost. */
    @GameTest(template="empty",batch="until_evening_cards_bus",timeoutTicks=3000)
    public static void roDealsOnTheBus(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningTests.riding(h,f,c,"cardsbus")
            .thenExecute(()->{var p=c[0];
                var t=LowryCards.sit(p,f.base(P),LowryPeople.RO);h.assertTrue(t!=null&&CardTables.at(p.getUUID())==t,"Ro deals on the bus");
                h.assertTrue(f.own(p,P).getInt("Shells")==LowryCards.SHELLS_FROM_RO,"ten shells from Ro: "+f.own(p,P).getInt("Shells"));
                h.assertTrue(CardTables.view(t,p).shells()==LowryCards.SHELLS_FROM_RO,"the shells shown: "+CardTables.view(t,p).shells());
                h.assertTrue(CardTables.view(t,p).stakes().stream().noneMatch(s->s.contains("eat")||s.contains("quarter")),"only shells on the bus: "+CardTables.view(t,p).stakes());
                t.dealerPlays=false;
                stake(h,t,p,"Stake a shell",InBetween.WIN);h.assertTrue(f.own(p,P).getInt("Shells")==LowryCards.SHELLS_FROM_RO+1,"a shell won: "+f.own(p,P).getInt("Shells"));
                again(t,p);stake(h,t,p,"Stake a shell",InBetween.LOSE);h.assertTrue(f.own(p,P).getInt("Shells")==LowryCards.SHELLS_FROM_RO,"a shell lost: "+f.own(p,P).getInt("Shells"));
                again(t,p);stake(h,t,p,"Stake three shells",InBetween.POST);h.assertTrue(f.own(p,P).getInt("Shells")==LowryCards.SHELLS_FROM_RO-6,"the post costs double: "+f.own(p,P).getInt("Shells"));
                h.assertTrue(f.own(p,P).getList("Hands",10).size()==3,"each hand kept: "+f.own(p,P).getList("Hands",10));})
            .thenSucceed();
    }

    /** Day 4: something to eat, a quarter, the coat, the cigarettes; never shells. */
    @GameTest(template="empty",batch="until_evening_cards_day4",timeoutTicks=4000)
    public static void stakesByTheDay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        dayFour(h,f,c,"cardsday4")
            .thenExecute(()->{var p=c[0];
                lend(f,p,LowryThings.food(LowryThings.Food.CANDY,1));lend(f,p,LowryThings.quarters(1));
                lend(f,p,LowryThings.keep(LowryThings.Keep.COAT));lend(f,p,LowryThings.keep(LowryThings.Keep.CIGARETTES));
                var t=LowryCards.sit(p,f.base(P),LowryPeople.RO);h.assertTrue(t!=null,"Ro deals on day 4");
                var s=CardTables.view(t,p).stakes();
                h.assertTrue(s.contains("Stake something to eat")&&s.contains("Stake a quarter")&&s.contains("Stake the coat")&&s.contains("Stake the cigarettes"),"the day's stakes: "+s);
                h.assertTrue(s.stream().noneMatch(x->x.contains("shell")),"no shells: "+s);})
            .thenSucceed();
    }

    /** A win on a quarter: one more quarter. A loss on something to eat: Ro eats it. */
    @GameTest(template="empty",batch="until_evening_cards_pays",timeoutTicks=4000)
    public static void aWinPaysInKind(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        dayFour(h,f,c,"cardspays")
            .thenExecute(()->{var p=c[0];
                lend(f,p,LowryThings.quarters(1));lend(f,p,LowryThings.food(LowryThings.Food.CANDY,1));
                var t=LowryCards.sit(p,f.base(P),LowryPeople.RO);t.dealerPlays=false;
                stake(h,t,p,"Stake a quarter",InBetween.WIN);h.assertTrue(quarters(p)==2,"a quarter won: "+quarters(p));
                int was=LowryBox.need(f.base(P),LowryPeople.RO);
                again(t,p);stake(h,t,p,"Stake something to eat",InBetween.LOSE);
                h.assertTrue(UntilEveningBoxTests.held(p,LowryThings.Food.CANDY)==0,"the candy bar gone");
                h.assertTrue(LowryBox.need(f.base(P),LowryPeople.RO)>was,"Ro eats it");})
            .thenSucceed();
    }

    /** Two cards up, the reader walks seven blocks off: the table closes, nothing has moved, Ro is free. */
    @GameTest(template="empty",batch="until_evening_cards_walk",timeoutTicks=4000)
    public static void walkingOffVoidsTheHand(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var t=new CardTables.Table[1];
        dayFour(h,f,c,"cardswalk")
            .thenExecute(()->{var p=c[0];lend(f,p,LowryThings.quarters(1));t[0]=LowryCards.sit(p,f.base(P),LowryPeople.RO);
                h.assertTrue(CardTables.view(t[0],p).mine(),"two cards up");p.teleportTo(f.level(P),p.getX()+7,p.getY(),p.getZ(),java.util.Set.of(),0,0);})
            .thenWaitUntil(()->h.assertTrue(CardTables.at(c[0].getUUID())==null,"got up"))
            .thenExecute(()->{var p=c[0];h.assertFalse(CardTables.open(t[0]),"the table closed");h.assertTrue(quarters(p)==1,"nothing moved: "+quarters(p));
                h.assertTrue(f.own(p,P).getList("Hands",10).isEmpty(),"no hand played");
                h.assertFalse(p.getInventory().contains(new ItemStack(LowryRegistry.CARDS.get())),"no pack for a hand not played");})
            .thenSucceed();
    }

    /** The quarter spent before the stake is turned: lost, and nothing more is taken. */
    @GameTest(template="empty",batch="until_evening_cards_gone",timeoutTicks=4000)
    public static void aStakeGoneIsNotTaken(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        dayFour(h,f,c,"cardsgone")
            .thenExecute(()->{var p=c[0];
                lend(f,p,LowryThings.quarters(1));lend(f,p,LowryThings.food(LowryThings.Food.CANDY,1));
                var t=LowryCards.sit(p,f.base(P),LowryPeople.RO);t.dealerPlays=false;
                var v=CardTables.view(t,p);int i=v.stakes().indexOf("Stake a quarter");h.assertTrue(i>=0,"a quarter offered");
                spend(p,1);
                t.a=InBetween.card(5,0);t.b=InBetween.card(10,1);t.force=InBetween.LOSE;CardTables.act(p,new CardActionPayload(t.id,CardTables.STAKE,i));
                h.assertTrue(quarters(p)==0&&UntilEveningBoxTests.held(p,LowryThings.Food.CANDY)==1,"nothing else taken");
                if(t.phase==CardTables.SHOWN)again(t,p);lend(f,p,LowryThings.quarters(1));
                var w=CardTables.view(t,p);int k=w.stakes().indexOf("Stake a quarter");h.assertTrue(k>=0,"a quarter offered again");
                spend(p,1);t.a=InBetween.card(5,0);t.b=InBetween.card(10,1);t.force=InBetween.WIN;CardTables.act(p,new CardActionPayload(t.id,CardTables.STAKE,k));
                h.assertTrue(quarters(p)==0,"a stake gone wins nothing: "+quarters(p));})
            .thenSucceed();
    }
    // ------------------------------------------------------------------------------------------------ Task 3: Ro's dealing, Lyle and Rudd
    /** Day 4 by {@code who}, everyone strong and the box set out. */
    static GameTestSequence by(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix,int day,int who){
        return UntilEveningPeopleTests.inside(h,f,c,prefix)
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),day))
            .thenWaitUntil(()->h.assertTrue(UntilEveningStealTests.box(f)>=0,"the box set out"))
            .thenExecute(()->{UntilEveningCarryTests.allStrong(f.base(P));var a=LowryPeople.find(f.level(P),f.base(P),who);h.assertTrue(a!=null,"there: "+who);
                for(var p:c)p.teleportTo(f.level(P),a.getX()+1,a.getY(),a.getZ(),java.util.Set.of(),0,0);});
    }
    /** {@code n} hands on a quarter, each lost by the reader, Ro's own hands after. */
    static void lose(GameTestHelper h,CardTables.Table t,ServerPlayer p,int n){for(int i=0;i<n;i++){if(i>0)again(t,p);stake(h,t,p,"Stake a quarter",InBetween.LOSE);}}
    static int saw(LiteraryTests.Fixture f,ServerPlayer p){return f.own(p,P).getInt("SawRoDeal");}

    /** Ro weak deals himself nine or more between and the third between them: he takes a quarter on each of his own hands. */
    @GameTest(template="empty",batch="until_evening_cards_weak",timeoutTicks=4000)
    public static void roDealsHimselfASpreadWhenWeak(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        by(h,f,c,"cardsweak",2,LowryPeople.RO)
            .thenExecute(()->{var p=c[0];UntilEveningCarryTests.strong(f.base(P),LowryPeople.RO,5);lend(f,p,LowryThings.quarters(6));
                var t=LowryCards.sit(p,f.base(P),LowryPeople.RO);lose(h,t,p,2);
                h.assertTrue(quarters(p)==2,"two lost, two taken by his own: "+quarters(p));h.assertTrue(saw(f,p)==2,"two seen: "+saw(f,p));
                h.assertTrue(t.said.contains("He takes a quarter"),"he wins his own: "+t.said);
                h.assertFalse(CardTables.view(t,p).canCall(),"not yet to be called");})
            .thenSucceed();
    }
    /** Called at stage 1: he laughs, gives back the last quarter he took, and deals fair. */
    @GameTest(template="empty",batch="until_evening_cards_call1",timeoutTicks=4000)
    public static void callingRoAtStageOne(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        by(h,f,c,"cardscall1",2,LowryPeople.RO)
            .thenExecute(()->{var p=c[0];var b=f.base(P);UntilEveningCarryTests.strong(b,LowryPeople.RO,5);LowryHours.stage(b,1);lend(f,p,LowryThings.quarters(8));
                var t=LowryCards.sit(p,b,LowryPeople.RO);lose(h,t,p,3);h.assertTrue(quarters(p)==2,"six gone: "+quarters(p));
                h.assertTrue(CardTables.view(t,p).canCall(),"three seen, may call");
                CardTables.act(p,new CardActionPayload(t.id,CardTables.CALL,0));
                h.assertTrue(t.said.startsWith(LowryCards.RO_CAUGHT),"he laughs: "+t.said);h.assertTrue(quarters(p)==3,"one back: "+quarters(p));
                h.assertTrue(CardTables.open(t),"the table still open");
                again(t,p);stake(h,t,p,"Stake a quarter",InBetween.LOSE);h.assertTrue(saw(f,p)==3,"fair now: "+saw(f,p));})
            .thenSucceed();
    }
    /** Called at stage 2: he hits the reader, the six think less of them, the table closes, and he will not deal to them today. */
    @GameTest(template="empty",batch="until_evening_cards_call2",timeoutTicks=4000)
    public static void callingRoAtStageTwo(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        by(h,f,c,"cardscall2",2,LowryPeople.RO)
            .thenExecute(()->{var p=c[0];var b=f.base(P);UntilEveningCarryTests.strong(b,LowryPeople.RO,5);LowryHours.stage(b,2);lend(f,p,LowryThings.quarters(8));
                var t=LowryCards.sit(p,b,LowryPeople.RO);lose(h,t,p,3);LowryHunger.gauge(p,16);int[] was=new int[SIX];
                for(int w=0;w<SIX;w++)was[w]=LowryRegard.of(b,p.getUUID(),w);
                CardTables.act(p,new CardActionPayload(t.id,CardTables.CALL,0));
                h.assertFalse(CardTables.open(t),"the table closed");h.assertTrue(LowryHunger.gauge(p)==16-1,"hit: "+LowryHunger.gauge(p));
                for(int w=0;w<SIX;w++)h.assertTrue(LowryRegard.of(b,p.getUUID(),w)==was[w]-1,"less of them: "+w);
                h.assertTrue(LowryCards.sit(p,b,LowryPeople.RO)==null,"no more today");})
            .thenSucceed();
    }
    /** A second reader watches: told who is playing, and three of Ro's hands seen within six blocks let them call it too. */
    @GameTest(template="empty",batch="until_evening_cards_watch",timeoutTicks=5000)
    public static void aSecondReaderWatches(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"cardswatch")
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),2))
            .thenWaitUntil(()->h.assertTrue(UntilEveningStealTests.box(f)>=0,"the box set out"))
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.allStrong(b);UntilEveningCarryTests.strong(b,LowryPeople.RO,5);
                var ro=LowryPeople.find(f.level(P),b,LowryPeople.RO);for(int i=0;i<2;i++)c[i].teleportTo(f.level(P),ro.getX()+1,ro.getY(),ro.getZ()+i,java.util.Set.of(),0,0);
                var p=c[0];var q=c[1];lend(f,p,LowryThings.quarters(8));
                var t=LowryCards.sit(p,b,LowryPeople.RO);String before=CardTables.view(t,p).said();var u=LowryCards.sit(q,b,LowryPeople.RO);h.assertTrue(t==u,"one table");
                h.assertTrue(CardTables.view(t,p).said().equals(before),"the seat's line kept: "+CardTables.view(t,p).said());
                h.assertTrue(t.watchers.contains(q.getUUID()),"watching");h.assertTrue(CardTables.view(t,q).said().contains(p.getGameProfile().getName()),"told who plays: "+CardTables.view(t,q).said());
                h.assertFalse(CardTables.view(t,q).mine(),"not theirs to stake");
                lose(h,t,p,3);h.assertTrue(saw(f,q)==3,"seen from beside: "+saw(f,q));h.assertTrue(CardTables.view(t,q).canCall(),"they may call");})
            .thenSucceed();
    }
    /** Lyle deals on day 7 only, and pays a quarter from his own two. */
    @GameTest(template="empty",batch="until_evening_cards_lyle",timeoutTicks=5000)
    public static void lyleOnDaySeven(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        by(h,f,c,"cardslyle",3,LowryPeople.LYLE)
            .thenExecute(()->{var p=c[0];lend(f,p,LowryThings.quarters(1));
                var t=LowryCards.sit(p,f.base(P),LowryPeople.LYLE);h.assertTrue(t!=null,"Lyle deals on day 7");t.dealerPlays=false;
                stake(h,t,p,"Stake a quarter",InBetween.WIN);h.assertTrue(quarters(p)==2,"a quarter from Lyle: "+quarters(p));
                CardTables.leave(t,p.getUUID());})
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),4))
            .thenIdle(2)
            .thenExecute(()->h.assertTrue(LowryCards.sit(c[0],f.base(P),LowryPeople.LYLE)==null,"not on day 10"))
            .thenSucceed();
    }
    /** Rudd lets the reader win his first two hands on a quarter, then asks for the camp's box. */
    static GameTestSequence ruddAsks(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix,CardTables.Table[] t){
        return by(h,f,c,prefix,2,LowryPeople.RUDD)
            .thenExecute(()->{var p=c[0];lend(f,p,LowryThings.quarters(1));
                t[0]=LowryCards.sit(p,f.base(P),LowryPeople.RUDD);h.assertTrue(t[0]!=null,"Rudd deals");t[0].dealerPlays=false;
                for(int i=0;i<LowryCards.RUDD_LETS;i++){if(i>0)again(t[0],p);var v=CardTables.view(t[0],p);int k=v.stakes().indexOf("Stake a quarter");
                    h.assertTrue(k>=0,"a quarter: "+v.stakes());CardTables.act(p,new CardActionPayload(t[0].id,CardTables.STAKE,k));}
                h.assertTrue(quarters(p)==1+LowryCards.RUDD_LETS,"won both: "+quarters(p));
                again(t[0],p);h.assertTrue(t[0].said.equals(LowryCards.RUDD_ASK),"he asks: "+t[0].said);
                h.assertTrue(CardTables.view(t[0],p).stakes().equals(java.util.List.of("Stake the camp's box")),"the box: "+CardTables.view(t[0],p).stakes());});
    }
    @GameTest(template="empty",batch="until_evening_cards_rudd",timeoutTicks=5000)
    public static void ruddLetsThemWinThenAsks(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var t=new CardTables.Table[1];
        ruddAsks(h,f,c,"cardsrudd",t)
            .thenExecute(()->{var p=c[0];CardTables.act(p,new CardActionPayload(t[0].id,CardTables.PASS,0));
                h.assertFalse(CardTables.open(t[0]),"suit yourself, and the table closed");h.assertTrue(LowryCards.sit(p,f.base(P),LowryPeople.RUDD)==null,"no more today");
                h.assertTrue(packFrom(p,"Rudd"),"his pack all the same");
                h.assertTrue(UntilEveningStealTests.box(f)>0,"the box still theirs");})
            .thenSucceed();
    }
    /** The box staked is lost; paid, it goes to Corliss and the reader has no seat. */
    @GameTest(template="empty",batch="until_evening_cards_rudd_paid",timeoutTicks=5000)
    public static void payingRuddLosesTheBox(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var t=new CardTables.Table[1];var had=new int[2];
        ruddAsks(h,f,c,"cardsruddpaid",t)
            .thenExecute(()->{var p=c[0];had[0]=UntilEveningStealTests.box(f);had[1]=UntilEveningTheftTests.count(f,LowryPeople.Camp.CORLISS);
                stake(h,t[0],p,"Stake the camp's box",-1);h.assertFalse(CardTables.open(t[0]),"the hand lost");
                h.assertTrue(t[0].closedWith.contains("Outside")||t[0].closedWith.contains("post"),"the hand shown: "+t[0].closedWith);
                h.assertTrue(Talk.waiting(p,LowryCards.RUDD_KEY),"Rudd wants it brought");Talk.choose(p,LowryCards.PAY_UP);
                h.assertTrue(UntilEveningStealTests.box(f)==0,"the box empty");
                h.assertTrue(UntilEveningTheftTests.count(f,LowryPeople.Camp.CORLISS)==had[1]+had[0],"in Corliss's: "+UntilEveningTheftTests.count(f,LowryPeople.Camp.CORLISS));
                h.assertTrue(f.own(p,P).getInt("RuddBox")==1,"paid");h.assertFalse(f.own(p,P).contains("Table"),"no seat at his table");})
            .thenSucceed();
    }
    /** Refused, Cope beats the reader down, and the box goes all the same. */
    @GameTest(template="empty",batch="until_evening_cards_rudd_no",timeoutTicks=5000)
    public static void refusingRuddBringsCope(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var t=new CardTables.Table[1];
        ruddAsks(h,f,c,"cardsruddno",t)
            .thenExecute(()->{var p=c[0];stake(h,t[0],p,"Stake the camp's box",-1);Talk.choose(p,LowryTexts.NO);
                h.assertTrue(UntilEveningStealTests.box(f)==0,"the box gone all the same");h.assertTrue(f.own(p,P).getInt("RuddBox")==2,"refused");
                h.assertTrue(LowryBeat.beatings(f.base(P))==1,"Cope comes: "+LowryBeat.beatings(f.base(P)));})
            .thenSucceed();
    }
    /** A stay begun before 0.4.797, or a new ride: the cards are forgotten with the stay. */
    @GameTest(template="empty",batch="until_evening_cards_pure",timeoutTicks=200)
    public static void anOldStayHasNotPlayed(GameTestHelper h){
        for(var k:new String[]{"Shells","Hands","PackFrom","CalledRo","RoRefused","SawRoDeal","RuddAsked","RuddWon","RuddNo","RuddBox","Purse"})
            h.assertTrue(UntilEvening.stays(k),"forgotten on a new ride: "+k);
        h.succeed();
    }

    // ------------------------------------------------------------------------------------------------ Task 4: the pack
    static boolean packFrom(ServerPlayer p,String who){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(LowryRegistry.CARDS.get())&&PackOfCards.signer(s).equals(who))return true;}return false;}
    /** The pack the reader holds, signed or not; null for none. */
    static ItemStack pack(ServerPlayer p){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(LowryRegistry.CARDS.get()))return inv.getItem(i);return null;}
    static int packs(ServerPlayer p){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(LowryRegistry.CARDS.get()))n++;return n;}
    /** One hand with Ro, getting up: his pack, signed; a second game gives none. */
    @GameTest(template="empty",batch="until_evening_cards_pack",timeoutTicks=4000)
    public static void theFirstGameGivesThePack(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        dayFour(h,f,c,"cardspack")
            .thenExecute(()->{var p=c[0];lend(f,p,LowryThings.quarters(2));
                var t=LowryCards.sit(p,f.base(P),LowryPeople.RO);t.dealerPlays=false;stake(h,t,p,"Stake a quarter",InBetween.WIN);
                CardTables.act(p,new CardActionPayload(t.id,CardTables.LEAVE,0));h.assertFalse(CardTables.open(t),"got up");
                h.assertTrue(packFrom(p,"Ro"),"Ro's pack");h.assertTrue(f.own(p,P).getString("PackFrom").equals("Ro"),"kept who gave it");
                var s=pack(p);h.assertTrue(s!=null,"a pack held");
                h.assertFalse(LowryThings.lent(s),"not lent");
                var lore=s.get(net.minecraft.core.component.DataComponents.LORE);
                h.assertTrue(lore!=null&&lore.lines().get(1).getString().equals(LowryCards.INSCRIPTION[0]),"signed inside the lid");
                var u=LowryCards.sit(p,f.base(P),LowryPeople.RO);u.dealerPlays=false;stake(h,u,p,"Stake a quarter",InBetween.LOSE);
                CardTables.act(p,new CardActionPayload(u.id,CardTables.LEAVE,0));h.assertTrue(packs(p)==1,"one pack only: "+packs(p));})
            .thenSucceed();
    }
    /** The pack is the reader's: still theirs after they walk out into the snow and the stay forgets them. */
    @GameTest(template="empty",batch="until_evening_cards_theirs",timeoutTicks=6000)
    public static void thePackIsTheirs(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var back=new net.minecraft.world.phys.Vec3[1];
        dayFour(h,f,c,"cardstheirs")
            .thenExecute(()->{var p=c[0];back[0]=UntilEveningTests.sendable(f,p);lend(f,p,LowryThings.quarters(1));
                var t=LowryCards.sit(p,f.base(P),LowryPeople.RO);t.dealerPlays=false;stake(h,t,p,"Stake a quarter",InBetween.LOSE);CardTables.leave(t,p.getUUID());
                h.assertTrue(packFrom(p,"Ro"),"Ro's pack");UntilEveningStaffTests.at(f,p,-20.5,-195.5);})
            .thenWaitUntil(()->h.assertTrue(LowrySnow.in(f.base(P),c[0].getUUID()),"in the snow"))
            .thenExecuteFor(260,()->UntilEveningSnowTests.step(c[0],-1,0))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenExecute(()->h.assertTrue(packFrom(c[0],"Ro"),"still theirs"))
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ 0.4.798: the final review of part 8
    /** A pass turns no hand of the dealer's; a reader left with nothing of what they staked plays against no hand of his either. */
    @GameTest(template="empty",batch="until_evening_cards_pass",timeoutTicks=4000)
    public static void aPassDealsNoHand(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        dayFour(h,f,c,"cardspass")
            .thenExecute(()->{var p=c[0];lend(f,p,LowryThings.quarters(1));
                var t=LowryCards.sit(p,f.base(P),LowryPeople.RO);t.dealerPlays=false;stake(h,t,p,"Stake a quarter",InBetween.WIN);h.assertTrue(quarters(p)==2,"won one");
                t.dealerPlays=true;again(t,p);CardTables.act(p,new CardActionPayload(t.id,CardTables.PASS,0));
                h.assertTrue(t.said.equals("You pass."),"no hand of his: "+t.said);h.assertTrue(quarters(p)==2,"nothing moved: "+quarters(p));
                again(t,p);stake(h,t,p,"Stake a quarter",InBetween.POST);h.assertTrue(quarters(p)==0,"the post took both: "+quarters(p));
                h.assertFalse(t.said.contains("deals himself"),"nothing left to play against: "+t.said);})
            .thenSucceed();
    }
    /** A watcher calls Ro: what he took goes back to the reader he took it from, and he deals that reader fair. */
    @GameTest(template="empty",batch="until_evening_cards_watchcall",timeoutTicks=5000)
    public static void aWatcherCallsForTheSeat(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"cardswatchcall")
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),2))
            .thenWaitUntil(()->h.assertTrue(UntilEveningStealTests.box(f)>=0,"the box set out"))
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.allStrong(b);UntilEveningCarryTests.strong(b,LowryPeople.RO,5);LowryHours.stage(b,1);
                var ro=LowryPeople.find(f.level(P),b,LowryPeople.RO);for(int i=0;i<2;i++)c[i].teleportTo(f.level(P),ro.getX()+1,ro.getY(),ro.getZ()+i,java.util.Set.of(),0,0);
                var p=c[0];var q=c[1];lend(f,p,LowryThings.quarters(8));
                var t=LowryCards.sit(p,b,LowryPeople.RO);LowryCards.sit(q,b,LowryPeople.RO);lose(h,t,p,3);h.assertTrue(quarters(p)==2,"six gone: "+quarters(p));
                h.assertTrue(CardTables.view(t,q).canCall(),"the watcher may call");
                CardTables.act(q,new CardActionPayload(t.id,CardTables.CALL,0));
                h.assertTrue(quarters(p)==3&&quarters(q)==0,"back to the one he took it from: "+quarters(p)+" "+quarters(q));
                h.assertTrue(f.own(p,P).getInt("CalledRo")!=0,"called for them too");
                again(t,p);stake(h,t,p,"Stake a quarter",InBetween.LOSE);h.assertTrue(saw(f,p)==3,"fair to them now: "+saw(f,p));})
            .thenSucceed();
    }
    /** A reader who dies at the table is given no pack. */
    @GameTest(template="empty",batch="until_evening_cards_dead",timeoutTicks=4000)
    public static void noPackForTheDead(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        dayFour(h,f,c,"cardsdead")
            .thenExecute(()->{var p=c[0];lend(f,p,LowryThings.quarters(1));
                var t=LowryCards.sit(p,f.base(P),LowryPeople.RO);t.dealerPlays=false;stake(h,t,p,"Stake a quarter",InBetween.WIN);
                p.setHealth(0);CardTables.tick(p.server);p.setHealth(20);
                h.assertFalse(CardTables.open(t),"the table closed");h.assertTrue(packs(p)==0,"no pack: "+packs(p));h.assertFalse(f.own(p,P).contains("PackFrom"),"none given");})
            .thenSucceed();
    }
    /** A reader put down by another's blows is got up from the table. */
    @GameTest(template="empty",batch="until_evening_cards_down",timeoutTicks=4000)
    public static void putDownGetsThemUp(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        dayFour(h,f,c,"cardsdown")
            .thenExecute(()->{var p=c[0];lend(f,p,LowryThings.quarters(1));
                var t=LowryCards.sit(p,f.base(P),LowryPeople.RO);LowryBlows.putDown(f.base(P),p);CardTables.tick(p.server);
                h.assertTrue(CardTables.at(p.getUUID())==null&&!CardTables.open(t),"got up");})
            .thenSucceed();
    }
    /** Rudd's prompt left without an answer is a no: the box goes, and Cope comes. */
    @GameTest(template="empty",batch="until_evening_cards_rudd_left",timeoutTicks=5000)
    public static void leavingRuddsPromptIsNo(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var t=new CardTables.Table[1];
        ruddAsks(h,f,c,"cardsruddleft",t)
            .thenExecute(()->{var p=c[0];stake(h,t[0],p,"Stake the camp's box",-1);h.assertTrue(Talk.waiting(p,LowryCards.RUDD_KEY),"asked to bring it");Talk.close(p);})
            .thenWaitUntil(()->h.assertTrue(f.own(c[0],P).getInt("RuddBox")==2,"refused: "+f.own(c[0],P).getInt("RuddBox")))
            .thenExecute(()->{h.assertTrue(UntilEveningStealTests.box(f)==0,"the box gone");h.assertTrue(LowryBeat.beatings(f.base(P))==1,"Cope comes: "+LowryBeat.beatings(f.base(P)));})
            .thenSucceed();
    }
    /** What a dealer pays, in words. */
    @GameTest(template="empty",batch="until_evening_cards_pure",timeoutTicks=200)
    public static void dealersSayWhatTheyPay(GameTestHelper h){
        h.assertTrue(LowryCards.thing(LowryThings.food(LowryThings.Food.CANDY,1)).equals("a candy bar"),"a candy bar");
        h.assertTrue(LowryCards.thing(LowryThings.food(LowryThings.Food.NUTS,1)).equals("a bag of peanuts"),"peanuts");
        h.assertTrue(LowryCards.thing(LowryThings.food(LowryThings.Food.CRACKERS,1)).equals("a pack of crackers"),"crackers");
        h.assertTrue(LowryCards.thing(LowryThings.food(LowryThings.Food.SODA,1)).equals("a soda"),"a soda");
        h.assertTrue(LowryCards.and(java.util.List.of("a candy bar","a bag of peanuts","a soda")).equals("a candy bar, a bag of peanuts and a soda"),"in a list");
        h.assertTrue(LowryCards.paid(java.util.List.of("a quarter","a bag of peanuts","a quarter","a bag of peanuts")).equals("two quarters and two bags of peanuts"),"counted");
        h.succeed();
    }
    // ------------------------------------------------------------------------------------------------ 0.4.826: when there is a game to be had
    /** Ro weak lies across his chair by day, the cards still out: he offers his game, cheats at it, is seen, and may be called on it. */
    @GameTest(template="empty",batch="until_evening_cards_across",timeoutTicks=5000)
    public static void roDealsLyingAcrossHisChair(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        by(h,f,c,"cardsacross",2,LowryPeople.RO)
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.strong(b,LowryPeople.RO,5);LowryHours.stage(b,1);lend(f,c[0],LowryThings.quarters(8));UntilEveningSceneTests.facingTheBayDoor(f,c[0]);})
            .thenWaitUntil(()->h.assertTrue(LowryPeople.find(f.level(P),f.base(P),LowryPeople.RO).gesture()==LowryPeople.ACROSS,"lying across his chair"))
            .thenExecute(()->{var p=c[0];UntilEveningPeopleTests.talkTo(f,p,LowryPeople.RO);
                h.assertTrue(Talk.replies(p).contains(LowryCards.DEAL_ME_IN),"he offers a game: "+Talk.replies(p));
                Talk.choose(p,LowryCards.DEAL_ME_IN);var t=CardTables.at(p.getUUID());h.assertTrue(t!=null,"dealt in");
                lose(h,t,p,3);h.assertTrue(saw(f,p)==3,"his third palmed card seen: "+saw(f,p));})
            .thenIdle(40)
            .thenExecute(()->{var p=c[0];var t=CardTables.at(p.getUUID());h.assertTrue(t!=null&&CardTables.open(t),"the game goes on");h.assertTrue(CardTables.view(t,p).canCall(),"and may be called");})
            .thenSucceed();
    }
    /** Called at stage two he throws the cards in for the day: asked again that day he cuts for food, and offers no game to be told "Not today" to. */
    @GameTest(template="empty",batch="until_evening_cards_not_today",timeoutTicks=5000)
    public static void noGameOfferedAfterHeThrowsThemIn(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        by(h,f,c,"cardsnottoday",2,LowryPeople.RO)
            .thenExecute(()->{var p=c[0];var b=f.base(P);UntilEveningCarryTests.strong(b,LowryPeople.RO,5);LowryHours.stage(b,2);lend(f,p,LowryThings.quarters(8));lend(f,p,LowryThings.food(LowryThings.Food.CANDY,1));LowryHunger.gauge(p,16);
                var t=LowryCards.sit(p,b,LowryPeople.RO);lose(h,t,p,3);CardTables.act(p,new CardActionPayload(t.id,CardTables.CALL,0));h.assertFalse(CardTables.open(t),"the cards thrown in");
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.RO);var may=Talk.replies(p);
                h.assertTrue(may.contains(LowryTexts.CUT),"he still cuts for food: "+may);h.assertFalse(may.contains(LowryCards.DEAL_ME_IN),"no game offered that he would refuse: "+may);})
            .thenSucceed();
    }
    /** A game begun on the ride in goes with the coach: out to the kiosk's bay and on to the road again, the same cards; at Lowry everyone gets off, and it ends. */
    @GameTest(template="empty",batch="until_evening_cards_ride",timeoutTicks=5000)
    public static void theGameRidesWithThem(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var t=new CardTables.Table[1];var l=f.level(P);
        UntilEveningTests.riding(h,f,c,"cardsride")
            .thenExecute(()->{var p=c[0];t[0]=LowryCards.sit(p,f.base(P),LowryPeople.RO);h.assertTrue(t[0]!=null,"Ro deals on the bus");t[0].dealerPlays=false;
                stake(h,t[0],p,"Stake a shell",InBetween.WIN);UntilEvening.skip(l,f.base(P),LowryRide.TO_KIOSK_TICKS);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.leg(f)==LowryRide.Leg.AT_KIOSK,"at the kiosk"))
            .thenIdle(12)
            .thenExecute(()->{h.assertTrue(CardTables.open(t[0]),"still dealt in at the kiosk");h.assertTrue(packs(c[0])==0,"and his pack still his");UntilEvening.skip(l,f.base(P),LowryRide.KIOSK_MIN_TICKS);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.leg(f)==LowryRide.Leg.TO_LOWRY,"on to Lowry"))
            .thenIdle(12)
            .thenExecute(()->{h.assertTrue(CardTables.open(t[0]),"still dealt in on the road again");h.assertTrue(packs(c[0])==0,"his pack still his");
                again(t[0],c[0]);stake(h,t[0],c[0],"Stake a shell",InBetween.WIN);h.assertTrue(f.own(c[0],P).getInt("Shells")==LowryCards.SHELLS_FROM_RO+2,"and a second hand won: "+f.own(c[0],P).getInt("Shells"));
                UntilEvening.skip(l,f.base(P),LowryRide.TO_LOWRY_TICKS);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.leg(f)==LowryRide.Leg.AT_BAY,"at Lowry"))
            .thenIdle(12)
            .thenExecute(()->{h.assertFalse(CardTables.open(t[0]),"over at Lowry");h.assertTrue(packs(c[0])==1,"and the pack theirs: "+packs(c[0]));})
            .thenSucceed();
    }
    /** Lyle put down by the reader deals nobody in from the floor. */
    @GameTest(template="empty",batch="until_evening_cards_lyle_down",timeoutTicks=4000)
    public static void lyleDownDealsNobodyIn(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        var s=UntilEveningBlowsTests.nearOther(h,f,c,"cardslyledown",LowryPeople.LYLE)
            .thenExecute(()->{h.assertTrue(LowryCards.sit(c[0],f.base(P),LowryPeople.LYLE)!=null,"a game to be had of him");CardTables.act(c[0],new CardActionPayload(CardTables.at(c[0].getUUID()).id,CardTables.LEAVE,0));});
        UntilEveningBlowsTests.blows(s,f,c,LowryPeople.LYLE,LowryBlows.DOWN_AT)
            .thenExecute(()->{var p=c[0];var b=f.base(P);h.assertTrue(LowryBlows.down(b,LowryPeople.LYLE),"down");
                h.assertTrue(LowryCards.sit(p,b,LowryPeople.LYLE)==null,"no game from the floor");
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.LYLE);h.assertFalse(Talk.replies(p).contains(LowryCards.DEAL_ME_IN),"none offered: "+Talk.replies(p));})
            .thenSucceed();
    }
    /** Rudd's game ends when he sleeps. */
    @GameTest(template="empty",batch="until_evening_cards_rudd_sleeps",timeoutTicks=4000)
    public static void ruddAsleepDealsNobody(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var t=new CardTables.Table[1];
        by(h,f,c,"cardsruddsleeps",2,LowryPeople.RUDD)
            .thenExecute(()->{var p=c[0];var b=f.base(P);UntilEveningSceneTests.facingTheBayDoor(f,p);lend(f,p,LowryThings.quarters(1));
                t[0]=LowryCards.sit(p,b,LowryPeople.RUDD);h.assertTrue(t[0]!=null,"Rudd deals");UntilEvening.skip(f.level(P),b,UntilEvening.DAY_LENGTH-UntilEvening.dayTime(b)+10);})
            .thenWaitUntil(()->h.assertTrue(LowryPeople.asleep(LowryPeople.find(f.level(P),f.base(P),LowryPeople.RUDD).gesture()),"Rudd asleep"))
            .thenIdle(10)
            .thenExecute(()->{h.assertFalse(CardTables.open(t[0]),"the cards away");h.assertTrue(LowryCards.sit(c[0],f.base(P),LowryPeople.RUDD)==null,"and nobody dealt in");})
            .thenSucceed();
    }
}
