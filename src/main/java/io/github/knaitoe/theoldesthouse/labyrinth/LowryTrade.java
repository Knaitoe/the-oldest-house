package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * 0.4.775, Until Evening, part 5 (docs/UNTIL_EVENING_0_4_775.md): trading with Sumner Falls, the poor camp, and Ro's cards.
 *
 * From day 2, a hand on Gil, Marnie or Lyle while they are in the place has them offer what they have, once a day until a trade is
 * made: Gil his coat and Marnie her cigarettes for something to eat, Lyle his paperback for quarters. Each takes a bad bargain or a
 * good one. Own "Traded", by who, is 1 for a bad bargain and 2 for a good one; what they are given to eat counts in own "Fed" and in
 * {@code Run.given}.
 *
 * From day 2, while Ro holds his cards, once a day, a reader with the terminal's food on them is cut for one thing of it after Ro's
 * line. Ro always wins, and eats it.
 */
public final class LowryTrade {
    private LowryTrade(){}
    /** A trader: who, what they offer, whether they want quarters, and the two prices. */
    record Offer(int who,LowryThings.Keep item,boolean quarters,int bad,int good){}
    static final Offer[] OFFERS={
        new Offer(LowryPeople.GIL,LowryThings.Keep.COAT,false,1,3),
        new Offer(LowryPeople.MARNIE,LowryThings.Keep.CIGARETTES,false,1,2),
        new Offer(LowryPeople.LYLE,LowryThings.Keep.PAPERBACK,true,1,4)};
    static final String TRADE_KEY="lowry_trade",CARDS_KEY="lowry_cards";

    /** For tests and part 6: how many things to eat one of Lowry's people has been given, or 0. */
    public static int given(BlockPos b,int who){var r=UntilEvening.run(b);return r==null||who<0||who>=r.given.length?0:r.given[who];}

    /** What a trader gives: Lyle's paperback is his western (0.4.798, LowryReading); the rest are as named. Empty for one who trades
     * nothing. */
    public static net.minecraft.world.item.ItemStack goods(int who){
        int i=offer(who);if(i<0)return net.minecraft.world.item.ItemStack.EMPTY;var k=OFFERS[i].item;
        return k==LowryThings.Keep.PAPERBACK?LowryReading.paperback(LowryReading.WESTERN,LowryReading.LYLE_INSIDE):LowryThings.keep(k);
    }
    static int offer(int who){for(int i=0;i<OFFERS.length;i++)if(OFFERS[i].who==who)return i;return -1;}
    /** A hand on one of Sumner Falls's three, from day 2: their offer and the panel, once a day until a trade is made. True when made. */
    static boolean trade(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        int who=LowryPeople.who(a),i=offer(who);
        if(i<0||!r.bayDown||r.day<1||r.day>=UntilEvening.LAST)return false;
        var k=Integer.toString(who);if(own.getCompound("Traded").contains(k))return false;
        // 0.4.797: what Sumner Falls lost to this reader at Lyle's cards is not theirs to trade.
        if(LowryCards.goneAtCards(own,OFFERS[i].item()))return false;
        var offered=own.getCompound("Offered");if(offered.getInt(k)==r.day+1)return false;
        offered.putInt(k,r.day+1);own.put("Offered",offered);
        var o=OFFERS[i];var name=LowryTexts.NAMES[who];var line=LowryTexts.TRADE_LINE[i];
        a.sayTo(p,name,line);a.speaks(line);
        Talk.begin(p,TRADE_KEY,name);Talk.line(p,name,line);
        Talk.ask(p,Talk.act(LowryTexts.TRADE_BAD[i],q->deal(q,a,r,o,i,false)),Talk.act(LowryTexts.TRADE_GOOD[i],q->deal(q,a,r,o,i,true)),Talk.act(LowryTexts.NOT_NOW,q->{}));
        return true;
    }
    /** A bargain chosen: the price taken from what the reader carries, or nothing if they have less; the thing lent; the answer. */
    static void deal(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,Offer o,int i,boolean good){
        if(UntilEvening.run(r.base)!=r)return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        var k=Integer.toString(o.who);var traded=own.getCompound("Traded");if(traded.contains(k))return;
        int n=good?o.good:o.bad;
        if(o.quarters){if(!LowryThings.spend(p,LowryRegistry.QUARTER.get(),r.id,n)){short_(p);return;}}
        else{
            if(LowryThings.takeFood(p,r.id,n).isEmpty()){short_(p);return;}
            r.given[o.who]+=n;var fed=own.getCompound("Fed");fed.putInt(k,fed.getInt(k)+n);own.put("Fed",fed);
        }
        traded.putInt(k,good?2:1);own.put("Traded",traded);
        LowryThings.lend(p,goods(o.who),r.id,own);
        LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);UntilEvening.save(p.serverLevel(),r);
        var name=LowryTexts.NAMES[o.who];var line=good?LowryTexts.TRADE_THANKS[i]:LowryTexts.TRADE_FAIR[i];
        Talk.line(p,name,line);if(a.isAlive()){a.sayTo(p,name,line);a.speaks(line);}
    }
    private static void short_(ServerPlayer p){p.displayClientMessage(Component.literal(LowryTexts.TRADE_SHORT),true);}

    /** After Ro's line ({@code said}), from day 2, while he has his cards out, once a day, when the reader has the terminal's food on them:
     * the cut. True when the panel opened. */
    static boolean cards(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own,String said){
        if(LowryPeople.who(a)!=LowryPeople.RO||!LowryCards.cardsOut(r,a)||!r.bayDown||r.day<1||r.day>=UntilEvening.LAST)return false;
        String today="CardsD"+r.day;if(own.getBoolean(today)||LowryThings.food(p,r.id)<=0)return false;
        own.putBoolean(today,true);
        var name=LowryTexts.NAMES[LowryPeople.RO];
        Talk.begin(p,CARDS_KEY,name);if(!said.isEmpty())Talk.line(p,name,said);Talk.line(p,name,LowryTexts.CARDS);
        a.speaks(said.isEmpty()?LowryTexts.CARDS:said+" "+LowryTexts.CARDS);
        // 0.4.797: the game itself beside the cut (LowryCards); 0.4.826: not on a day he has thrown the cards in on them.
        if(LowryCards.deals(r,LowryPeople.RO,a)&&!LowryCards.refused(r,own,LowryPeople.RO))Talk.ask(p,Talk.act(LowryTexts.CUT,q->cut(q,a,r)),Talk.act(LowryCards.DEAL_ME_IN,q->LowryCards.sit(q,a,r)),Talk.act(LowryTexts.NOT_NOW,q->{}));
        else Talk.ask(p,Talk.act(LowryTexts.CUT,q->cut(q,a,r)),Talk.act(LowryTexts.NOT_NOW,q->{}));
        return true;
    }
    /** The cut: one thing to eat goes to Ro, who eats it. */
    static void cut(ServerPlayer p,LiteraryActor a,UntilEvening.Run r){
        if(UntilEvening.run(r.base)!=r)return;
        var lost=LowryThings.takeFood(p,r.id,1);if(lost.isEmpty())return;
        var food=lost.get(0).get(DataComponents.FOOD);
        r.need[LowryPeople.RO]=Math.min(LowryHunger.MAX,r.need[LowryPeople.RO]+(food==null?0:food.nutrition()));
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        own.putInt("LostAtCards",own.getInt("LostAtCards")+1);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        UntilEvening.save(p.serverLevel(),r);
        var name=LowryTexts.NAMES[LowryPeople.RO];Talk.line(p,name,LowryTexts.CARDS_WON);
        if(a.isAlive()){a.sayTo(p,name,LowryTexts.CARDS_WON);a.speaks(LowryTexts.CARDS_WON);}
    }
}
