package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.SeatEntity;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.792, Until Evening, the bus and the first night (docs/superpowers/plans/2026-12-07-until-evening-the-bus-and-the-first-night.md):
 * whoever a reader sits beside on the coach talks to them, unasked, in their own way.
 * <ul>
 * <li>Beside means the other seat of the pair; a reader on the aisle with nobody beside them has whoever sits across the aisle.</li>
 * <li>Walt, Ro and Mrs. Tran keep to themselves: one line, and no more. Odile says a little: her few lines, spaced out. Benny talks on
 * and on, a line every {@link #RAMBLE_EVERY} ticks, his first line once and the rest round again, as long as the reader stays. So does
 * Lonnie, sat down by a reader alone (LowryLonnie).</li>
 * <li>The first line comes {@link #FIRST_AFTER} ticks after the reader sits. Standing up stops it; sitting down again goes on from where it
 * was. Each reader is talked to alone, and only on the ride in.</li>
 * <li>0.4.796: on the ride in and on the road out they talk among themselves too, aloud ({@link #among}).</li>
 * </ul>
 */
public final class LowryBusTalk {
    private LowryBusTalk(){}
    /** How each talks: not at all, one line, a few spaced out, on and on. */
    public static final int NONE=-1,QUIET=0,LITTLE=1,RAMBLE=2;
    /** Ticks from sitting down to the first line; between Odile's; between Benny's. */
    public static final int FIRST_AFTER=30,LITTLE_EVERY=400,RAMBLE_EVERY=140;

    /** How one of the coach talks to the reader beside them. */
    public static int way(int who){
        return switch(who){
            case LowryPeople.WALT,LowryPeople.RO,LowryPeople.TRAN->QUIET;
            case LowryPeople.ODILE->LITTLE;
            case LowryPeople.BENNY,LowryPeople.LONNIE->RAMBLE;
            default->NONE;
        };
    }
    /** Their lines to a reader beside them, or null. */
    static @Nullable String[] lines(int who){return who==LowryPeople.LONNIE?LowryTexts.LONNIE_BESIDE:who>=0&&who<LowryTexts.SEATMATE.length?LowryTexts.SEATMATE[who]:null;}
    /** Which of {@code count} lines the {@code n}th said is: each in turn, then round again from the second (the first is an opening). */
    public static int index(int n,int count){return count<=1?0:n<count?n:1+(n-1)%(count-1);}

    /** The seat beside a coach seat: the other of its pair, the one seat next to it either way. */
    static @Nullable BlockPos pair(ServerLevel l,BlockPos seat){
        for(var d:new Direction[]{Direction.EAST,Direction.WEST})if(LowryBlock.is(l.getBlockState(seat.relative(d)),LowryBlock.Kind.SEAT))return seat.relative(d);
        return null;
    }
    /** Who of Lowry sits in a seat, living, or null. */
    static @Nullable LiteraryActor in(ServerLevel l,UntilEvening.Run r,BlockPos seat){
        for(var a:l.getEntitiesOfClass(LiteraryActor.class,new AABB(seat),LowryPeople::is))
            if(a.isAlive()&&a.blockPosition().equals(seat)&&!LowryDeaths.gone(r,LowryPeople.who(a)))return a;
        return null;
    }
    /** Who sits beside a reader in a coach seat: in the other seat of the pair, or, on the aisle with that seat empty, across the aisle. */
    static @Nullable LiteraryActor mate(ServerLevel l,UntilEvening.Run r,BlockPos seat){
        var pair=pair(l,seat);if(pair==null)return null;
        var a=in(l,r,pair);if(a!=null)return a;
        // On the aisle: the pair is on the window side, and across the aisle is two along the other way.
        var across=seat.offset(seat.subtract(pair).multiply(2));
        return LowryBlock.is(l.getBlockState(across),LowryBlock.Kind.SEAT)?in(l,r,across):null;
    }

    /** One tick: each reader sat on the coach on the ride in hears whoever is beside them, when it is time. */
    static void tick(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        among(l,r);
        if(r.bayDown||r.leg==LowryRide.Leg.OUT){r.bus.clear();return;}
        for(var p:in){
            var id=p.getUUID();
            var seat=p.getVehicle() instanceof SeatEntity s&&LowryBlock.is(l.getBlockState(s.support()),LowryBlock.Kind.SEAT)?s.support():null;
            var a=seat==null?null:mate(l,r,seat);int who=a==null?-1:LowryPeople.who(a);
            var lines=lines(who);
            if(a==null||way(who)==NONE||lines==null||LowryPeople.asleep(a.gesture())){r.bus.remove(id);continue;}
            var at=r.bus.get(id);
            if(at==null||at[0]!=who){at=new long[]{who,r.now+FIRST_AFTER};r.bus.put(id,at);}
            if(r.now<at[1])continue;
            var said=r.busSaid.computeIfAbsent(id,k->new int[LowryPeople.CAST]);int n=said[who];
            int way=way(who);
            if(way==QUIET&&n>=1||way==LITTLE&&n>=lines.length){at[1]=Long.MAX_VALUE;continue;}
            var line=lines[index(n,lines.length)];said[who]=n+1;
            a.sayTo(p,LowryTexts.NAMES[who],line);a.speaks(line);
            at[1]=r.now+(way==RAMBLE?RAMBLE_EVERY:LITTLE_EVERY);
        }
    }

    /** For tests: how many lines one of the coach has said to a reader sat beside them, this ride. */
    public static int said(BlockPos b,UUID reader,int who){
        var r=UntilEvening.run(b);if(r==null||who<0||who>=LowryPeople.CAST)return 0;
        var said=r.busSaid.get(reader);return said==null?0:said[who];
    }

    // ------------------------------------------------------------------------------------------------ 0.4.796: among themselves
    /** Ticks from the coach moving off to the first exchange among them; from the end of one to the next; between the lines of one. */
    public static final int EXCHANGE_FIRST=200,EXCHANGE_EVERY=600,LINE_EVERY=60;
    /** One of Lowry loaded, living and awake, by who; or null. */
    static @Nullable LiteraryActor aboard(LiteraryActor[] by,UntilEvening.Run r,int who){
        var a=who>=0&&who<by.length?by[who]:null;
        return a!=null&&a.isAlive()&&LowryPeople.up(r,a,who)?a:null;
    }
    /**
     * 0.4.796 (LowryWords): on the ride in, to the kiosk and on from it, the six talk among themselves aloud, and on the road out the
     * living do. An exchange comes {@link #EXCHANGE_FIRST} ticks after the coach moves off and {@link #EXCHANGE_EVERY} after the last one
     * ended, its lines {@link #LINE_EVERY} apart, each exchange in turn and round again. One whose speakers are not all there, living and
     * awake is passed over; one whose next speaker is no longer is broken off. Whoever is near enough hears it.
     */
    static void among(ServerLevel l,UntilEvening.Run r){
        boolean out=r.leg==LowryRide.Leg.OUT;
        if(!out&&r.leg!=LowryRide.Leg.TO_KIOSK&&r.leg!=LowryRide.Leg.TO_LOWRY){r.talkLeg=null;r.talkLine=-1;return;}
        if(r.talkLeg!=r.leg){r.talkLeg=r.leg;r.talkAt=r.now+EXCHANGE_FIRST;r.talkLine=-1;}
        if(r.now<r.talkAt)return;
        var by=LowryPeople.all(l,r.base);
        if(r.talkLine<0){
            int n=LowryWords.exchange(out,out?r.talkOutN:r.talkN,w->aboard(by,r,w)!=null,LowryWords.alive(r));
            if(n<0){r.talkAt=r.now+EXCHANGE_EVERY;return;}
            r.talkEx=n;r.talkLine=0;if(out)r.talkOutN=n+1;else r.talkN=n+1;
        }
        var ex=LowryWords.exchanges(out).get(r.talkEx);
        var x=r.talkLine<ex.length?ex[r.talkLine]:null;var a=x==null?null:aboard(by,r,x.who());
        if(x==null||a==null){r.talkLine=-1;r.talkAt=r.now+EXCHANGE_EVERY;return;}
        var t=LowryWords.text(x.text());a.say(LowryTexts.NAMES[x.who()],t);a.speaks(t,LINE_EVERY-2);
        r.talkLine++;
        if(r.talkLine>=ex.length){r.talkLine=-1;r.talkAt=r.now+EXCHANGE_EVERY;}else r.talkAt=r.now+LINE_EVERY;
    }
}
