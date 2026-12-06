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
     * lent; anyone after finds it empty. From day 2, and before the doors are down, the drawer is locked. (0.4.776: a hand it has nothing for
     * finds the staff door's key first, once, until day 10.) */
    static boolean shutter(ServerPlayer p,UntilEvening.Run r){
        if(!r.bayDown){tell(p,LowryTexts.DRAWER_SHUT);return true;}
        // 0.4.776: a hand the drawer has nothing for finds the staff door's key on its hook, until day 10 (LowryStaff).
        if(r.day>0||r.drawer){if(LowryStaff.key(p,r))return true;tell(p,r.day>0?LowryTexts.DRAWER_SHUT:LowryTexts.DRAWER_EMPTY);return true;}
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
    /** What a call costs, in quarters, by day index (days 1 to 17), and how deep the line's static is (lowry.line_1 to _4). */
    public static final int[] CALL={1,2,3,4,4,4,4},DEPTH={1,1,2,3,3,4,4};
    static final String PHONE_KEY="lowry_phone";
    /** A hand on a phone. The second is dead. The first takes a call a day per reader on days 1 to 17, once the bay doors are down, at
     * the day's price in lent quarters: the coins drop, the line hisses, and the voice says what it says to that call of the stay. */
    static boolean phone(ServerPlayer p,UntilEvening.Run r,int which){
        if(which!=0){tell(p,LowryTexts.DEAD_PHONE);return true;}
        if(!r.bayDown)return false;
        if(r.day>=CALL.length){tell(p,LowryTexts.DEAD_PHONE);return true;}
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        String today="CalledD"+r.day;if(own.getBoolean(today)){tell(p,LowryTexts.CALLED);return true;}
        int cost=CALL[r.day];
        if(!LowryThings.spend(p,LowryRegistry.QUARTER.get(),r.id,cost)){tell(p,LowryTexts.callShort(cost));return true;}
        int calls=own.getInt("Calls"),call=Math.min(calls,LowryTexts.REPLY.length-1);
        own.putInt("Calls",calls+1);own.putBoolean(today,true);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        var at=r.base.offset(LowrySite.PHONES.get(0));var l=p.serverLevel();
        l.playSound(null,at,LowryRegistry.COIN.get(),SoundSource.BLOCKS,.8F,1F);
        l.playSound(null,at,LowryRegistry.LINE[DEPTH[r.day]-1].get(),SoundSource.BLOCKS,.5F,1F);
        Talk.begin(p,PHONE_KEY,LowryTexts.VOICE_WHO);
        for(var line:LowryTexts.VOICE[call])Talk.line(p,LowryTexts.VOICE_WHO,line);
        Talk.ask(p,Talk.reply(LowryTexts.REPLY[call],q->Talk.line(q,LowryTexts.VOICE_WHO,LowryTexts.ANSWER[call])));
        return true;
    }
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
