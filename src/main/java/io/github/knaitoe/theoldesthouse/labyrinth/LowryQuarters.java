package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

/**
 * 0.4.775, Until Evening, part 5 (docs/UNTIL_EVENING_0_4_775.md): the reader's quarters at Lowry. The roll in the ticket window's cash
 * drawer on day 1, and the snack machines on days 1 and 2, two quarters a thing, out of that machine's own stock.
 */
public final class LowryQuarters {
    private LowryQuarters(){}
    /** The roll in the cash drawer. */
    public static final int ROLL=40;
    /** What a thing from a machine costs. */
    public static final int PRICE=2;
    /** For tests: how many of a kind a machine holds, or -1 when the copy is not running. */
    public static int stock(BlockPos b,int machine,LowryThings.Food kind){
        var r=UntilEvening.run(b);return r==null||machine<0||machine>=r.stock.length?-1:r.stock[machine][kind.ordinal()];
    }
    static void tell(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line),true);}
    /** A hand on the ticket window's shutter: on day 1, once the bay doors are down, the first reader finds the roll in the cash drawer,
     * lent; anyone after finds it empty. From day 2, and before the doors are down, the drawer is locked. */
    static boolean shutter(ServerPlayer p,UntilEvening.Run r){
        if(!r.bayDown||r.day>0){tell(p,LowryTexts.DRAWER_SHUT);return true;}
        if(r.drawer){tell(p,LowryTexts.DRAWER_EMPTY);return true;}
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        r.drawer=true;LowryThings.lend(p,LowryThings.quarters(ROLL),r.id,own);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        UntilEvening.save(p.serverLevel(),r);
        p.serverLevel().playSound(null,r.base.offset(LowrySite.SHUTTER),LowryRegistry.COIN.get(),SoundSource.BLOCKS,.6F,1.2F);
        tell(p,LowryTexts.DRAWER);return true;
    }
    /** A hand on the counter bell rings it. Nobody comes. */
    static boolean bell(ServerPlayer p,UntilEvening.Run r){
        p.serverLevel().playSound(null,r.base.offset(LowrySite.BELL),LowryRegistry.KIOSK_BELL.get(),SoundSource.BLOCKS,1F,1F);return true;
    }
    /** A hand on a machine: on days 1 and 2, once the bay doors are down, the panel offers each kind still in it for two quarters; from
     * day 4 it has been broken open. */
    static boolean machine(ServerPlayer p,UntilEvening.Run r,int machine){
        if(!r.bayDown)return false;
        if(r.day>=2){tell(p,LowryTexts.MACHINE_EMPTY);return true;}
        Talk.begin(p,KEY,LowryTexts.MACHINE_WHO);Talk.line(p,LowryTexts.MACHINE_WHO,LowryTexts.MACHINE);
        var replies=new ArrayList<Talk.Reply>();
        for(var kind:LowryThings.Food.values())if(r.stock[machine][kind.ordinal()]>0)replies.add(Talk.act(kind.label(),q->buy(q,r,machine,kind)));
        replies.add(Talk.act("Nothing",q->{}));
        Talk.ask(p,replies);return true;
    }
    static final String KEY="lowry_machine";
    /** Two lent quarters for one of a kind, out of that machine; nothing spent when the reader is short, the machine is out of it, or the
     * day has moved on since the panel opened. */
    static void buy(ServerPlayer p,UntilEvening.Run r,int machine,LowryThings.Food kind){
        if(UntilEvening.run(r.base)!=r||r.day>=2){Talk.line(p,LowryTexts.MACHINE_WHO,LowryTexts.MACHINE_EMPTY);return;}
        if(r.stock[machine][kind.ordinal()]<=0)return;
        if(!LowryThings.spend(p,LowryRegistry.QUARTER.get(),r.id,PRICE)){Talk.line(p,LowryTexts.MACHINE_WHO,LowryTexts.MACHINE_SHORT);return;}
        r.stock[machine][kind.ordinal()]--;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        LowryThings.lend(p,LowryThings.food(kind,1),r.id,own);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        UntilEvening.save(p.serverLevel(),r);
        p.serverLevel().playSound(null,r.base.offset(LowrySite.MACHINES.get(machine)),LowryRegistry.VEND.get(),SoundSource.BLOCKS,1F,1F);
    }
}
