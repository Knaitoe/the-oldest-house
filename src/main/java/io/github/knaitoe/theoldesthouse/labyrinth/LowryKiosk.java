package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/**
 * 0.4.792, Until Evening, the bus and the first night (docs/superpowers/plans/2026-12-07-until-evening-the-bus-and-the-first-night.md):
 * the clerk at the last stop, spoken to. Her panel sells what the rack does, one thing a reader and a ride (UntilEvening.sell), and
 * answers what a reader asks about Lowry, the road and the buses, as often as they ask.
 */
public final class LowryKiosk {
    private LowryKiosk(){}
    static final String KEY="lowry_clerk";
    private static final LowryThings.Purchase[] GOODS={LowryThings.Purchase.COFFEE,LowryThings.Purchase.CANDY,LowryThings.Purchase.NOTHING};

    /** A reader speaks to the clerk: she says her line, in turn as before, and the panel opens. */
    static void talk(ServerPlayer p,LiteraryActor a,BlockPos b,CompoundTag own){
        var name=LowryTexts.NAMES[LowryPeople.CLERK];
        // 0.4.796: from her own pool, in turn (LowryWords); her old lines if the stay is not running.
        var s=UntilEvening.people(b);var line=s==null?"":LowryWords.say(UntilEvening.run(b),s,LowryPeople.CLERK,p,own);
        if(line.isEmpty()){String key="Heard"+LowryPeople.CLERK+"D0";int heard=own.getInt(key);own.putInt(key,heard+1);line=LowryTexts.CLERK[Math.floorMod(heard,LowryTexts.CLERK.length)];}
        Talk.begin(p,KEY,name);Talk.line(p,name,line);a.sayTo(p,name,line);a.speaks(line);
        menu(p,a,b);
    }
    /** What a reader can say to her now: her goods until they have bought, the three questions, and goodbye. */
    private static void menu(ServerPlayer p,LiteraryActor a,BlockPos b){
        var replies=new ArrayList<Talk.Reply>();
        if(!UntilEvening.bought(p))for(int i=0;i<GOODS.length;i++){var what=GOODS[i];replies.add(Talk.reply(LowryTexts.CLERK_BUY[i],q->buy(q,a,b,what)));}
        replies.add(Talk.reply(LowryTexts.ASK_LOWRY,q->answer(q,a,b,LowryTexts.CLERK_LOWRY)));
        replies.add(Talk.reply(LowryTexts.ASK_ROAD,q->answer(q,a,b,LowryTexts.CLERK_ROAD)));
        replies.add(Talk.reply(LowryTexts.ASK_BUSES,q->answer(q,a,b,LowryTexts.CLERK_BUSES)));
        replies.add(Talk.reply(LowryTexts.CLERK_BYE,q->{say(q,a,LowryTexts.CLERK_GOODBYE);Talk.end(q);}));
        Talk.ask(p,replies);
    }
    private static void say(ServerPlayer p,LiteraryActor a,String line){
        var name=LowryTexts.NAMES[LowryPeople.CLERK];Talk.line(p,name,line);if(a.isAlive()){a.sayTo(p,name,line);a.speaks(line);}
    }
    private static void answer(ServerPlayer p,LiteraryActor a,BlockPos b,String line){say(p,a,line);menu(p,a,b);}
    /** The sale rung up at the register, as at the rack; she says what it is. */
    private static void buy(ServerPlayer p,LiteraryActor a,BlockPos b,LowryThings.Purchase what){
        if(UntilEvening.sell(p,b,b.offset(LowrySite.KIOSK_REGISTER),what))say(p,a,LowryTexts.CLERK_SOLD[what.ordinal()]);
        menu(p,a,b);
    }
}
