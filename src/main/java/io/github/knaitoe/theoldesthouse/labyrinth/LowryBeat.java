package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.793, Until Evening, the camp, part 4 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-4.md): a beating.
 * <ul>
 * <li>Queued on the run beside the scenes that carry the dead (LowryScenes), and never at once with one: a beating does not begin while
 * one of its people is in a carry under way, and a carry does not begin while one of its people is in a beating.</li>
 * <li>Seen by any reader (one of its people, or where it happens), it is played out: the one beaten is pulled down on the floor where it
 * happens, those beating them come to their places over them and those near to theirs, the blows fall one every {@link #BLOW_EVERY}
 * ticks, and then those who beat them go back to their seats. Unseen, its outcome simply happens.</li>
 * <li>The outcome: one of the six beaten to death lies where they fell, until the morning's carry ({@code fell}); one of the six beaten
 * down lies there hurt until the dawn ({@code downed}), a little hungrier ({@link #HURT}).</li>
 * <li>While the blows fall, a hand on one of those beating or near stands in front of it. A stand by readers the camp thinks well enough
 * of holds (the highest regard among those standing, and one for each other reader standing with them, at least {@link #STAND_AT});
 * otherwise each who stood is beaten down and it goes on. A hand on the one beaten joins in: one more blow, at once.</li>
 * <li>The night finishes every beating, and so does a stay brought back from memory.</li>
 * <li>Two are the other camps' own, set by the day ({@link #scripts}): on the morning of day 4 Cope beats Gil by Corliss's machine, Rudd,
 * Dena and Marnie by, and any stand stops it; on day 7 two of Gannett's beat the first of Sumner Falls's in front of their front row, and
 * no stand stops it. Neither kills.</li>
 * </ul>
 * Daniel is never beaten and never strikes; Walt and Odile never strike. Benny is never beaten to death, nor is Walt before the night
 * after day 17, nor any of the other camps' named people.
 * <p>0.4.794: two more ways, for the one the camp settles on (LowryPick). Held down ({@link #PIN}): two hold them on the floor and a third
 * strikes with a slat until they are dead. Held still ({@link #HOLD}), when they gave their leave: one holds them on the floor, no blow
 * falls, and after {@link #HELD_FOR} they are dead. Either is a death of its own (LowryDeaths.KILLED). While the blows of any beating of
 * the six fall, the boy in his seat hides his face in his arms.
 * <p>0.4.794: the one held may be a reader the camp settled on (LowryPick): set on the floor in front of their chair and held there,
 * lying, while it plays; always played out, since they are there to see it; never saved, so a stay brought back has let them be. One
 * who leaves the copy under way is passed over. Killed, the House takes them (LowryPick.eaten).
 */
public final class LowryBeat {
    private LowryBeat(){}
    /** Whether a stand stops it: always (Gil's), by the camp's regard for those standing (the six's), or never (the other camps'). */
    public enum Policy{STOPS,REGARD,NEVER}
    /** Ticks between blows; the blows of a beating, and of one that kills; the food it costs one beaten down; the regard a stand needs;
     * the food a reader beaten down for a stand loses. */
    public static final int BLOW_EVERY=15,BLOWS=8,KILL_BLOWS=14,HURT=3,STAND_AT=4,BEATEN_DOWN=2;
    /** A beating's beats, in order. */
    public static final int GATHER=0,BLOWING=1,BACK=2,DONE=3;
    /** 0.4.795: the blows on a reader beaten down for a blow on another camp (LowryBlows). */
    public static final int DOWN_BLOWS=3;
    /** 0.4.794: a beating's way (Beating.mode): beaten, held down and struck with a slat, or held still; and how long one is held still. */
    public static final int BEATEN=0,PIN=1,HOLD=2,HELD_FOR=120;
    /** 0.4.794: a beating's {@code victim} when the one held is a reader (Beating.reader). */
    static final int READER=-2;
    /** How long a walk to their place, or home, may run before they are set at its end. */
    static final int LEG_LONGEST=400;
    /** How far from the one beaten those beating them stand, and those near. */
    static final double OVER=1,NEAR=2;
    /** How much the one beaten thinks less of a reader who joins in. */
    static final int JOINED=-3;
    /** The other camps' two beatings, as {@code Run.scripted} bits and a beating's {@code script}: Gil's, and the Sumner man's. */
    public static final int GIL=1,SUMNER=2;
    /** Gil's: the day index (day 4) and ticks into it; its blows, as the night had them (LowryWatch.FIRST_BLOW to LAST_BLOW), and the blows
     * at which Rudd and Marnie speak, as the night's marks had them; where Marnie stands, reaching. */
    public static final int GIL_DAY=2,GIL_AT=200;
    static final int GIL_BLOWS=(LowryWatch.LAST_BLOW-LowryWatch.FIRST_BLOW)/BLOW_EVERY+1,
        RUDD_BLOW=(LowryWatch.RUDD_LINE-LowryWatch.FIRST_BLOW)/BLOW_EVERY+1,MARNIE_BLOW=(LowryWatch.MARNIE_LINE-LowryWatch.FIRST_BLOW)/BLOW_EVERY+1;
    static final Vec3 MARNIE_AT=new Vec3(13.5,0,-170.5);
    /** The Sumner man's: the day index (day 7) and ticks into it; where he is down, facing north; where the two beating him stand, north
     * and south of him, and the woman whose candy bar it was, behind. */
    public static final int SUMNER_DAY=3,SUMNER_AT=2000;
    public static final Vec3 SUMNER_DOWN=new Vec3(-5.5,0,-165.5);
    static final Vec3[] SUMNER_MARKS={new Vec3(-5.5,0,-166.6),new Vec3(-5.5,0,-164.4),new Vec3(-5.5,0,-163.2)};

    static final class Beating {
        final int victim;final int[] by,near;final Vec3 at;final float yaw;final boolean kill;final int blows;final Policy policy;
        int beat=-1,fallen;boolean stopped,settled;long legAt,blowAt;
        /** Where each of {@link #movers()} goes, which way they face there, and whether they are there; and whether each is home. */
        Vec3[] marks;float[] faces;boolean[] there,home;
        /** The readers who stood in front of it; for Gil's, those who saw a blow fall. */
        final Set<UUID> stood=new LinkedHashSet<>(),saw=new LinkedHashSet<>();
        /** One of the other camps' own ({@link #GIL}, {@link #SUMNER}), or 0; and its people's places, set, or null to be worked out. */
        int script;@Nullable Vec3[] fixed;
        /** 0.4.794: {@link #BEATEN}, {@link #PIN} or {@link #HOLD}; the reader held, if it is one, and their leave (1 given, 2 not). */
        int mode;@Nullable UUID reader;int leave;
        /** 0.4.799: the readers whose joining or stand the account has (own Stands), once each; not kept over a save. */
        final Set<UUID> recorded=new LinkedHashSet<>();
        Beating(int victim,int[] by,int[] near,Vec3 at,float yaw,boolean kill,int blows,Policy policy){
            this.victim=victim;this.by=by;this.near=near;this.at=at;this.yaw=yaw;this.kill=kill;this.blows=blows;this.policy=policy;
        }
        /** Those who walk to it and back: those beating, then those near. */
        int[] movers(){var out=Arrays.copyOf(by,by.length+near.length);System.arraycopy(near,0,out,by.length,near.length);return out;}
        int[] people(){var m=movers();var out=new int[m.length+1];out[0]=victim;System.arraycopy(m,0,out,1,m.length);return out;}
        boolean has(int who){for(int w:people())if(w==who)return true;return false;}
    }

    private static boolean six(int w){return w>=0&&w<LowryBox.SIX;}
    /** Whether a beating may kill {@code who}: one of the six but Benny, and Walt only from the night after day 17 (builder's call 1); the
     * other camps' named people never, nor Ruth or the one who walks out; the rest of their crowd may be. */
    static boolean killable(UntilEvening.Run r,int who){
        if(who==LowryPeople.BENNY||who==LowryPeople.DANIEL)return false;
        if(who==LowryPeople.WALT)return r.day>=LowryDeaths.WALT_ON;
        if(six(who))return true;
        return who>=LowryPeople.CORLISS_A&&who<=LowryPeople.GANNETT_D&&who!=LowryPeople.GANNETT_B&&who!=LowryPeople.WALKER;
    }
    private static boolean striker(int w){return w!=LowryPeople.DANIEL&&w!=LowryPeople.WALT&&w!=LowryPeople.ODILE;}
    private static boolean able(UntilEvening.Run r,int w){return w>=0&&w<LowryPeople.CAST&&!LowryDeaths.gone(r,w)&&!r.dying.containsKey(w);}
    /** 0.4.826: able, and not lying beaten down until the dawn: who may beat another, hold them or stand by. */
    private static boolean up(UntilEvening.Run r,int w){return able(r,w)&&!down(r,w);}

    /** 0.4.826: where one of the six lies beaten down, or dead of it, on day index {@code day}. On the first day they sit elsewhere, and lie
     * on the floor in front of that day's chair, along the row, as the other camps' people do (LowryBlows): Odile and Benny a step further
     * along it, clear of the one beside them. */
    static LowryPeople.Spot fellAt(int day,int who){
        var c=day==0?LowryPeople.cell(0,who):null;if(c==null)return fellAt(who);
        var s=LowryBlows.downAt(c,LowryPeople.DOWN);
        return who==LowryPeople.ODILE||who==LowryPeople.BENNY?new LowryPeople.Spot(s.at().add(-1,0,0),s.yaw(),s.gesture()):s;
    }
    /** One of the six's place on the floor in front of their seat (from day 2), two steps out from their row, facing west, down. */
    public static LowryPeople.Spot fellAt(int who){
        var c=LowryPeople.cell(1,who);double z=c==null?-168.5:c[1]+.5;
        return new LowryPeople.Spot(new Vec3(-9.5,0,z),Direction.WEST.toYRot(),LowryPeople.DOWN);
    }

    /** Queues a beating: {@code victim} beaten by {@code by}, those {@code near} standing by, at {@code at} (from the copy's base), the one
     * beaten facing {@code yaw}; {@code blows} blows, to the death if {@code kill} and they may die so. False if anyone in it is dead or
     * dying, named twice or not of the cast; if anyone but the one beaten lies beaten down; if the boy is beaten, or the boy, Walt or Odile
     * strikes; or if the one beaten is already in one. */
    static boolean queue(UntilEvening.Run r,int victim,int[] by,int[] near,Vec3 at,float yaw,boolean kill,int blows,Policy p){
        return add(r,victim,by,near,at,yaw,kill,blows,p)!=null;
    }
    private static @Nullable Beating add(UntilEvening.Run r,int victim,int[] by,int[] near,Vec3 at,float yaw,boolean kill,int blows,Policy p){
        if(by.length==0||victim==LowryPeople.DANIEL||!able(r,victim))return null;
        var seen=new HashSet<Integer>();seen.add(victim);
        for(int w:by)if(!up(r,w)||!striker(w)||!seen.add(w))return null;
        for(int w:near)if(!up(r,w)||!seen.add(w))return null;
        for(var s:r.beatings)if(s.victim==victim)return null;
        var s=new Beating(victim,by.clone(),near.clone(),at,yaw,kill&&killable(r,victim),Math.max(1,blows),p);r.beatings.add(s);
        return s;
    }
    /** In the waking day, before the evening: on day 4 at {@link #GIL_AT} Gil's beating, and on day 7 at {@link #SUMNER_AT} the Sumner
     * man's, each once a stay. A day passed by without them (moved on, or let go into its evening) has neither; the night keeps Gil's
     * outcome (LowryWatch.end). 0.4.826: nor does one come for a man already lying beaten down; and Marnie, or the woman robbed, lying so
     * is not got up for it. */
    static void scripts(UntilEvening.Run r){
        if(r.nightAt>=0||!r.bayDown||r.dayT()>=UntilEvening.DAY_LENGTH)return;
        if(r.day==GIL_DAY&&(r.scripted&GIL)==0&&r.dayT()>=GIL_AT){
            r.scripted|=GIL;
            var near=down(r,LowryPeople.MARNIE)?new int[]{LowryPeople.RUDD,LowryPeople.DENA}:new int[]{LowryPeople.RUDD,LowryPeople.DENA,LowryPeople.MARNIE};
            var s=down(r,LowryPeople.GIL)?null:add(r,LowryPeople.GIL,new int[]{LowryPeople.COPE},near,LowryWatch.GIL_AT,Direction.WEST.toYRot(),false,GIL_BLOWS,Policy.STOPS);
            if(s==null){if(r.gilHurt==0)r.gilHurt=1;}else{s.script=GIL;s.fixed=new Vec3[]{LowryWatch.COPE_AT,LowryWatch.RUDD_AT,LowryWatch.DENA_AT,MARNIE_AT};}
        }
        if(r.day==SUMNER_DAY&&(r.scripted&SUMNER)==0&&r.dayT()>=SUMNER_AT){
            r.scripted|=SUMNER;
            var near=down(r,LowryPeople.GANNETT_A)?new int[0]:new int[]{LowryPeople.GANNETT_A};
            var s=down(r,LowryPeople.SUMNER_A)?null:add(r,LowryPeople.SUMNER_A,new int[]{LowryPeople.GANNETT_C,LowryPeople.GANNETT_D},near,SUMNER_DOWN,
                Direction.NORTH.toYRot(),false,BLOWS,Policy.NEVER);
            if(s!=null){s.script=SUMNER;s.fixed=SUMNER_MARKS.clone();}
        }
    }
    /** For tests: which of the other camps' two beatings have come ({@link #GIL}, {@link #SUMNER}). */
    public static int scripted(BlockPos b){var r=UntilEvening.run(b);return r==null?0:r.scripted;}
    /** For tests and the camp's thefts (LowryTheft): one of the six beaten where they fell, by the camp's rule. */
    public static boolean beat(BlockPos b,int victim,int[] by,boolean kill){
        var r=UntilEvening.run(b);if(r==null||!six(victim))return false;var at=fellAt(r.day,victim);
        return queue(r,victim,by,new int[0],at.at(),at.yaw(),kill,kill?KILL_BLOWS:BLOWS,Policy.REGARD);
    }
    /** 0.4.794, for LowryPick: one of the six held down where they fell by {@code holders} and struck to death with a slat by
     * {@code striker}. False if it cannot be queued. */
    static boolean pinned(UntilEvening.Run r,int victim,int striker,int[] holders){
        if(!six(victim))return false;var at=fellAt(r.day,victim);
        var s=add(r,victim,new int[]{striker},holders,at.at(),at.yaw(),true,KILL_BLOWS,Policy.REGARD);if(s==null)return false;
        s.mode=PIN;return true;
    }
    /** 0.4.794, for LowryPick: one of the six who gave their leave held still where they fell by {@code holder} until they are dead. */
    static boolean held(UntilEvening.Run r,int victim,int holder){
        if(!six(victim))return false;var at=fellAt(r.day,victim);
        var s=add(r,victim,new int[]{holder},new int[0],at.at(),at.yaw(),true,1,Policy.REGARD);if(s==null)return false;
        s.mode=HOLD;return true;
    }
    /** 0.4.794, for LowryPick: a reader held where {@code at} (from the copy's base), facing {@code yaw}: held down by {@code near} and
     * struck by {@code by} ({@link #PIN}), or held still by {@code by} ({@link #HOLD}). False if it cannot be queued. */
    static boolean reader(UntilEvening.Run r,UUID id,Vec3 at,float yaw,int[] by,int[] near,int mode,int leave){
        if(by.length==0||mode==BEATEN)return false;var seen=new HashSet<Integer>();
        for(int w:by)if(!up(r,w)||!striker(w)||!seen.add(w))return false;
        for(int w:near)if(!up(r,w)||!seen.add(w))return false;
        for(var s:r.beatings)if(id.equals(s.reader))return false;
        var s=new Beating(READER,by.clone(),near.clone(),at,yaw,true,mode==HOLD?1:KILL_BLOWS,Policy.REGARD);s.mode=mode;s.reader=id;s.leave=leave;
        r.beatings.add(s);return true;
    }
    /** 0.4.795, for LowryBlows: a reader beaten down by {@code by} where {@code at} (from the copy's base), facing {@code yaw}, for a blow on
     * one of the other camps: {@link #DOWN_BLOWS} blows, and up again; no stand stops it. False if it cannot be queued, or one is already
     * queued for them. */
    static boolean beatDown(UntilEvening.Run r,UUID id,Vec3 at,float yaw,int[] by){
        if(by.length==0)return false;var seen=new HashSet<Integer>();for(int w:by)if(!up(r,w)||!striker(w)||!seen.add(w))return false;
        for(var s:r.beatings)if(id.equals(s.reader))return false;
        var s=new Beating(READER,by.clone(),new int[0],at,yaw,false,DOWN_BLOWS,Policy.NEVER);s.reader=id;r.beatings.add(s);return true;
    }
    /** The reader held, if they are still in the copy, alive and in play. */
    private static @Nullable ServerPlayer reader(ServerLevel l,UntilEvening.Run r,Beating s){
        if(s.reader==null)return null;var p=l.getServer().getPlayerList().getPlayer(s.reader);
        // 0.4.826: one held down in the dark until the dawn is not pulled out of it to be beaten for a blow as well.
        if(!s.kill&&r.down.contains(s.reader))return null;
        // 0.4.826: nor is one aboard the coach at the doors followed onto it, or taken back off it on the road.
        if(p!=null&&(r.leg!=LowryRide.Leg.AT_BAY||LowryCoach.aboard(r.base.offset(LowrySite.B),p.position())))return null;
        // The final review of part 6: one who has gone into the snow is not followed into it.
        return p!=null&&p.isAlive()&&!p.isSpectator()&&p.level()==l&&!LowrySnow.in(r,p.getUUID())&&UntilEvening.readers(l,r.base).contains(p)?p:null;
    }
    /** Whether the one held is still there to hold: one of Lowry's people living and not dying, or the reader in the copy. */
    private static boolean present(ServerLevel l,UntilEvening.Run r,Beating s){return s.reader!=null?reader(l,r,s)!=null:able(r,s.victim);}
    /** The reader held on the floor where it happens, lying, not moving. */
    private static void pin(ServerLevel l,UntilEvening.Run r,Beating s,ServerPlayer p){
        var to=world(r,s.at);if(p.isSleeping())p.stopSleeping();if(p.isPassenger())p.stopRiding();
        if(p.position().distanceToSqr(to)>.04)p.teleportTo(l,to.x,to.y,to.z,Set.of(),s.yaw,p.getXRot());
        LowryBlows.lay(r,p);
    }
    /** 0.4.826: whether a reader is held on the floor in a beating now, and not yet let up. */
    static boolean pins(UntilEvening.Run r,UUID id){
        for(var s:r.beatings)if(id.equals(s.reader)&&(s.beat==GATHER||s.beat==BLOWING)&&!s.stopped&&s.there[s.there.length-1])return true;
        return false;
    }
    /** The reader let up. 0.4.826: not one another reader's blows put down, until that is over (LowryBlows). */
    private static void release(ServerLevel l,UntilEvening.Run r,Beating s){
        var p=s.reader==null?null:l.getServer().getPlayerList().getPlayer(s.reader);if(p!=null&&!r.readerDown.containsKey(s.reader))LowryBlows.up(p);
    }
    /** The one held, if they are one of Lowry's people and loaded. */
    private static @Nullable LiteraryActor victim(ServerLevel l,UntilEvening.Run r,Beating s){return s.victim<0?null:LowryPeople.find(l,r.base,s.victim);}
    /** 0.4.794: whether the boy hides his face: living, in no carry, meal or beating, while the blows of a beating of the six fall. */
    static boolean shivers(UntilEvening.Run r,int who){
        if(who!=LowryPeople.DANIEL||!able(r,who)||LowryScenes.busy(r,who)||LowryMeal.busy(r,who)||busy(r,who))return false;
        for(var s:r.beatings)if(s.beat==BLOWING&&!s.stopped&&(six(s.victim)||s.reader!=null)&&s.script==0)return true;
        return false;
    }
    /** For tests: how many beatings are queued or under way, and the {@code i}th as {victim, beat (-1 not begun), blows fallen, stopped}. */
    public static int beatings(BlockPos b){var r=UntilEvening.run(b);return r==null?-1:r.beatings.size();}
    public static int[] beating(BlockPos b,int i){
        var r=UntilEvening.run(b);if(r==null||i<0||i>=r.beatings.size())return new int[0];
        var s=r.beatings.get(i);return new int[]{s.victim,s.beat,s.fallen,s.stopped?1:0};
    }
    /** Whether one of the six lies beaten down until the dawn, and whether one lies where a beating killed them. */
    public static boolean downed(BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&six(who)&&(r.downed>>>who&1)!=0;}
    public static boolean fell(BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&six(who)&&(r.fell>>>who&1)!=0;}
    /** 0.4.826: whether one of Lowry's people lies beaten down until the dawn: one of the six, or one of the other camps' (LowryBlows). */
    static boolean down(UntilEvening.Run r,int w){return w>=0&&w<LowryPeople.CAST&&(six(w)?(r.downed>>>w&1)!=0:(r.struck>>>w&1L)!=0);}
    /** As LowryPeople.State's {@code beaten}: the downed in the low six bits, those beaten to death eight above; 0.4.826: and sixteen above,
     * those dead since the first day, who lie by the chair they had on it. */
    static int mask(UntilEvening.Run r){
        int first=0;for(int w=0;w<LowryBox.SIX;w++){var g=r.gone.get(w);if(g!=null&&g[0]==0)first|=1<<w;}
        return r.downed&63|(r.fell&63)<<8|first<<16;
    }

    /** What one of the six thinks of another, -10 to 10 (0 if the copy is not running). */
    public static int among(BlockPos b,int from,int to){var r=UntilEvening.run(b);return r==null||!six(from)||!six(to)?0:r.among[from][to];}
    static void among(UntilEvening.Run r,int from,int to,int delta){if(six(from)&&six(to)&&from!=to)r.among[from][to]=LowryCamp.regard(r.among[from][to],delta);}

    /** Whether one of Lowry's people is in a beating under way, and left alone by LowryPeople.ensure until it is done. */
    static boolean busy(UntilEvening.Run r,int who){for(var s:r.beatings)if(s.beat>=0&&s.has(who))return true;return false;}
    /** Whether any beating is queued or under way; the camp does not bed down while one is. */
    /** The final review of part 5: whether a reader is the one beaten in a beating under way. */
    static boolean beaten(UntilEvening.Run r,java.util.UUID id){for(var s:r.beatings)if(id.equals(s.reader))return true;return false;}
    static boolean underWay(UntilEvening.Run r){return !r.beatings.isEmpty();}

    /** What the camp thinks of a reader standing in front of a beating: the least that any of the six beating thinks of them. */
    static int regard(UntilEvening.Run r,UUID id,int[] by){
        int v=Integer.MAX_VALUE;for(int w:by)if(six(w))v=Math.min(v,LowryRegard.of(r,id,w));return v==Integer.MAX_VALUE?0:v;
    }
    /** Builder's call 11: the highest regard among the readers standing, and one more for each other reader standing with them. */
    static boolean holds(UntilEvening.Run r,int[] by,Collection<UUID> ids){
        if(ids.isEmpty())return false;int best=Integer.MIN_VALUE;for(var id:ids)best=Math.max(best,regard(r,id,by));
        return best+ids.size()-1>=STAND_AT;
    }
    /** For tests: whether these readers standing together would stop a beating by these strikers. */
    public static boolean holds(BlockPos b,int[] by,UUID[] ids){var r=UntilEvening.run(b);return r!=null&&holds(r,by,List.of(ids));}

    /** Each tick of the waking day: a beating whose people are free begins, played out if seen and otherwise done at once; one under way
     * goes on. At night, every beating is finished. */
    static void tick(ServerLevel l,UntilEvening.Run r){
        scripts(r);
        if(r.beatings.isEmpty())return;
        if(r.nightAt>=0){finish(l,r);return;}
        boolean changed=false;var claimed=new HashSet<Integer>();
        for(var it=r.beatings.iterator();it.hasNext();){
            var s=it.next();boolean free=true;
            // 0.4.794: nor does one begin while any of its people is at the afternoon meal (LowryMeal).
            for(int w:s.people())if(claimed.contains(w)||LowryScenes.busy(r,w)||s.beat<0&&LowryMeal.busy(r,w))free=false;
            for(int w:s.people())claimed.add(w);
            if(!free)continue;
            if(s.beat<0){
                if(!valid(l,r,s)){it.remove();changed=true;if(s.reader!=null&&s.kill)LowryPick.passedOver(r,s.reader);continue;}
                plan(s);
                if(!seen(l,r,s)){s.fallen=Math.max(s.fallen,s.blows);settle(r,s);it.remove();changed=true;continue;}
                s.beat=GATHER;s.legAt=r.now;changed=true;
            }else if(!present(l,r,s)){
                // 0.4.794: a reader held who has left the copy is passed over; it ends with nothing come of it.
                if(s.reader!=null){s.stopped=true;if(s.kill)LowryPick.passedOver(r,s.reader);}
                end(l,r,s);it.remove();changed=true;continue;
            }else if(!strikersAble(r,s)){end(l,r,s);it.remove();changed=true;continue;}
            if(play(l,r,s)){it.remove();changed=true;}
        }
        if(changed)UntilEvening.save(l,r);
        if(shivers(r,LowryPeople.DANIEL)){var a=LowryPeople.find(l,r.base,LowryPeople.DANIEL);if(a!=null&&a.gesture()!=LowryPeople.SHIVER)LowryPeople.hold(a,LowryPeople.SHIVER);}
    }
    private static boolean valid(ServerLevel l,UntilEvening.Run r,Beating s){
        if(!present(l,r,s))return false;
        for(int w:s.movers())if(!up(r,w))return false;
        return true;
    }
    private static boolean strikersAble(UntilEvening.Run r,Beating s){for(int w:s.by)if(able(r,w))return true;return false;}
    /** As the night comes: every beating's outcome at once, and everyone in one where the state puts them. */
    static void finish(ServerLevel l,UntilEvening.Run r){
        if(r.beatings.isEmpty())return;
        for(var s:List.copyOf(r.beatings)){
            if(s.beat>=0)end(l,r,s);
            else if(valid(l,r,s)){s.fallen=Math.max(s.fallen,s.blows);settle(r,s);}
        }
        r.beatings.clear();UntilEvening.save(l,r);
    }
    /** A beating under way ended at once: its outcome, if it has not had one, and its people where the state puts them. */
    private static void end(ServerLevel l,UntilEvening.Run r,Beating s){
        if(!s.stopped)s.fallen=Math.max(s.fallen,s.blows);settle(r,s);witnesses(l,s);
        for(int w:s.people())home(l,r,w);
        if(s.stopped||s.reader!=null&&!s.kill)release(l,r,s);
    }
    private static void home(ServerLevel l,UntilEvening.Run r,int w){
        if(w<0)return;
        var spot=LowryPeople.spot(UntilEvening.state(r),w);if(spot!=null)LowryPeople.pose(l,r.base,w,world(r,spot.at()),spot.yaw(),spot.gesture());
    }

    /** Where each goes: the first who beats them a step in front of the one beaten, the second a step to their right, the third to their
     * left, each facing them; those near two steps behind them, side by side, facing them. Held down, the two holding them kneel at either
     * side of them; held still, the one holding them at their side. */
    private static void plan(Beating s){
        var m=s.movers();s.marks=new Vec3[m.length];s.faces=new float[m.length];s.there=new boolean[m.length+1];s.home=new boolean[m.length];
        var dir=Vec3.directionFromRotation(0,s.yaw);var side=new Vec3(-dir.z,0,dir.x);
        if(s.mode!=BEATEN){
            for(int i=0;i<m.length;i++){
                boolean holder=s.mode==HOLD||i>=s.by.length;int k=s.mode==HOLD?0:i-s.by.length;
                s.marks[i]=holder?s.at.add(side.scale(k%2==0?OVER*.8:-OVER*.8)):s.at.add(dir.scale(OVER));
            }
            for(int i=0;i<m.length;i++)s.faces[i]=yaw(s.marks[i],s.at);
            return;
        }
        // 0.4.826: on the floor, though the one beaten is a reader who stood on something when they struck.
        for(int i=0;i<s.by.length;i++)s.marks[i]=(i==0?s.at.add(dir.scale(OVER)):s.at.add(side.scale(i==1?OVER:-OVER))).multiply(1,0,1);
        for(int i=0;i<s.near.length;i++)s.marks[s.by.length+i]=s.at.subtract(dir.scale(NEAR)).add(side.scale((i-(s.near.length-1)/2.0)*1.2));
        if(s.fixed!=null)for(int i=0;i<Math.min(m.length,s.fixed.length);i++)s.marks[i]=s.fixed[i];
        for(int i=0;i<m.length;i++)s.faces[i]=yaw(s.marks[i],s.at);
    }
    /** Whether any reader could see one of its people, or where it happens. */
    private static boolean seen(ServerLevel l,UntilEvening.Run r,Beating s){
        if(s.reader!=null)return true;
        for(int w:s.people()){var a=LowryPeople.find(l,r.base,w);if(a!=null&&LiteraryVignettes.watched(l,a.getEyePosition()))return true;}
        return LiteraryVignettes.watched(l,world(r,s.at).add(0,.5,0));
    }

    /** One tick of a beating under way; true once it is done. */
    private static boolean play(ServerLevel l,UntilEvening.Run r,Beating s){
        var m=s.movers();
        // A reader held stays held, lying where it happens, until the last blow.
        if(s.reader!=null&&s.beat<=BLOWING&&s.there[m.length]&&!s.stopped){var p=reader(l,r,s);if(p!=null)pin(l,r,s,p);}
        switch(s.beat){
            case GATHER->{
                boolean late=r.now-s.legAt>=LEG_LONGEST,all=true;
                // The one beaten pulled down where it happens; a reader set there at once.
                if(!s.there[m.length]&&s.reader!=null&&s.kill){var p=reader(l,r,s);if(p!=null)pin(l,r,s,p);s.there[m.length]=true;}
                if(!s.there[m.length]&&s.reader==null){
                    var v=LowryPeople.find(l,r.base,s.victim);var to=world(r,s.at);
                    if(v==null||late||walk(v,to)){if(v!=null)set(v,to,s.yaw,LowryPeople.DOWN);s.there[m.length]=true;}else all=false;
                }
                for(int i=0;i<m.length;i++){
                    if(s.there[i])continue;var a=LowryPeople.find(l,r.base,m[i]);var to=world(r,s.marks[i]);
                    if(a==null||late||walk(a,to)){if(a!=null)set(a,to,s.faces[i],LowryPeople.STAND);s.there[i]=true;}else all=false;
                }
                // 0.4.795: a reader beaten down for a blow on another camp is caught where they struck, once those beating them are there.
                if(all&&!s.there[m.length]){var p=reader(l,r,s);if(p!=null)pin(l,r,s,p);s.there[m.length]=true;}
                if(all){
                    if(s.mode!=BEATEN){
                        // Held down: the slat in the striker's hands, the two holding, the one held. Held still: one holding them.
                        for(int w:s.by){var a=LowryPeople.find(l,r.base,w);if(a!=null)LowryPeople.hold(a,s.mode==PIN?LowryPeople.SLAT:LowryPeople.PIN);}
                        for(int w:s.near){var a=LowryPeople.find(l,r.base,w);if(a!=null)LowryPeople.hold(a,LowryPeople.PIN);}
                        var v=victim(l,r,s);if(v!=null)LowryPeople.hold(v,LowryPeople.PINNED);
                        if(s.mode==HOLD)say(l,r,s.by[0],LowryTexts.PICK_HOLD);
                        s.beat=BLOWING;s.blowAt=r.now;return false;
                    }
                    for(int w:s.by){var a=LowryPeople.find(l,r.base,w);if(a!=null)LowryPeople.hold(a,LowryPeople.STRIKE);}
                    // Marnie reaches toward Gil, as if to pull Cope off.
                    if(s.script==GIL&&s.has(LowryPeople.MARNIE)){var a=LowryPeople.find(l,r.base,LowryPeople.MARNIE);if(a!=null)LowryPeople.hold(a,LowryPeople.REACH);}
                    s.beat=BLOWING;s.blowAt=r.now;
                }
            }
            case BLOWING->{
                // Held still: no blow, only the holding, until it is over.
                if(s.mode==HOLD){if(r.now-s.blowAt>=HELD_FOR){s.fallen=s.blows;over(l,r,s);}break;}
                if(r.now-s.blowAt>=BLOW_EVERY){blow(l,r,s);s.blowAt=r.now;lines(l,r,s);}
                if(s.fallen>=s.blows)over(l,r,s);
            }
            case BACK->{
                boolean late=r.now-s.legAt>=LEG_LONGEST,all=true;var state=UntilEvening.state(r);
                // The one beaten goes home too when it was stopped, or when they are not one of the six.
                boolean victimHome=s.reader==null&&(s.stopped||!six(s.victim));
                for(int i=0;i<=m.length;i++){
                    int w=i<m.length?m[i]:s.victim;if(i==m.length&&!victimHome)break;
                    if(i<m.length&&s.home[i])continue;
                    var a=LowryPeople.find(l,r.base,w);var spot=LowryPeople.spot(state,w);
                    if(a==null||spot==null){if(i<m.length)s.home[i]=true;continue;}
                    var front=spot.gesture()==LowryPeople.DOWN||LowryPeople.lying(spot.gesture())?spot.at():spot.at().add(Vec3.directionFromRotation(0,spot.yaw()));
                    if(late||walk(a,world(r,front))){home(l,r,w);if(i<m.length)s.home[i]=true;else victimHome=false;}
                    else all=false;
                }
                if(all)s.beat=DONE;
            }
            default->{}
        }
        return s.beat>=DONE;
    }
    /** The last blow fallen, or the beating stopped: its outcome, and everyone turns to go. */
    /** What is said as the blows fall: by the one beaten, and those by, at Gil's; by the woman robbed at the Sumner man's; otherwise the
     * first who beats them at the first blow. */
    private static void lines(ServerLevel l,UntilEvening.Run r,Beating s){
        switch(s.script){
            case GIL->{
                if(s.fallen==1)say(l,r,LowryPeople.GIL,LowryTexts.BEAT_GIL);
                else if(s.fallen==RUDD_BLOW)say(l,r,LowryPeople.RUDD,LowryTexts.BEAT_FRIENDS);
                else if(s.fallen==MARNIE_BLOW)say(l,r,LowryPeople.MARNIE,LowryTexts.BEAT_MARNIE);
            }
            case SUMNER->{if(s.fallen==1)say(l,r,LowryPeople.GANNETT_A,LowryTexts.SUMNER_CANDY);}
            default->{if(s.fallen==1&&s.mode==BEATEN&&s.reader==null)say(l,r,s.by[0],LowryTexts.BEAT_FIRST);}
        }
    }
    private static void over(ServerLevel l,UntilEvening.Run r,Beating s){
        if(!s.stopped&&s.mode!=HOLD){
            if(s.script==GIL)say(l,r,LowryPeople.RUDD,LowryTexts.BEAT_ENOUGH);else say(l,r,s.by[0],s.reader!=null&&!s.kill?LowryTexts.answered(s.by[0]):s.kill?LowryTexts.BEAT_DEAD:LowryTexts.BEAT_LAST);
        }
        settle(r,s);witnesses(l,s);if(s.stopped)release(l,r,s);
        // 0.4.795: a reader beaten down for a blow on another camp is let up, a little hungrier, and told (LowryBlows).
        if(s.reader!=null&&!s.kill){var p=reader(l,r,s);release(l,r,s);
            if(p!=null&&!s.stopped){int g=LowryHunger.gauge(p);if(g>1)LowryHunger.gauge(p,Math.max(1,g-BEATEN_DOWN));p.displayClientMessage(Component.literal(LowryTexts.putDown(s.by[0])),true);}}
        var v=victim(l,r,s);
        if(v!=null&&six(s.victim)&&!s.stopped)set(v,world(r,s.at),s.yaw,s.kill&&LowryDeaths.gone(r,s.victim)?LowryPeople.FLOOR:LowryPeople.DOWN);
        if(v!=null&&(s.stopped||!six(s.victim)))LowryPeople.hold(v,LowryPeople.STAND);
        for(int w:s.movers()){var a=LowryPeople.find(l,r.base,w);if(a!=null)LowryPeople.hold(a,LowryPeople.STAND);}
        s.beat=BACK;s.legAt=r.now;
    }
    /** A blow: heard where it lands, and counted. */
    private static void blow(ServerLevel l,UntilEvening.Run r,Beating s){
        s.fallen++;var at=world(r,s.at);l.playSound(null,at.x,at.y,at.z,LowryRegistry.BLOW.get(),SoundSource.PLAYERS,1F,.9F+l.random.nextFloat()*.2F);
        var held=reader(l,r,s);if(held!=null)l.getChunkSource().broadcastAndSend(held,new ClientboundHurtAnimationPacket(held));
        if(s.script!=GIL)return;
        if(r.gilHurt==0)r.gilHurt=1;
        var v=LowryPeople.find(l,r.base,s.victim);if(v!=null)for(var p:UntilEvening.readers(l,r.base))if(LowryWatch.sees(p,v))s.saw.add(p.getUUID());
    }
    /** Gil's done: each reader who saw a blow fall and neither joined in nor stood has own {@code Beating} 3. */
    private static void witnesses(ServerLevel l,Beating s){
        if(s.script!=GIL||s.saw.isEmpty())return;var d=LabyrinthData.get(l.getServer());
        for(var id:s.saw){var own=LiteraryVignettes.personal(d,id,UntilEvening.PLACE);if(!own.contains("Beating")){own.putInt("Beating",3);LiteraryVignettes.save(d,id,UntilEvening.PLACE,own);}}
        s.saw.clear();
    }

    /** What a beating comes to, once. Stopped, one of the six is hurt only if a blow fell; otherwise beaten to death, where they may be, or
     * down and hurt until the dawn. */
    static void settle(UntilEvening.Run r,Beating s){
        if(s.settled)return;s.settled=true;int v=s.victim;
        // The final review of part 7: the camp sees a beating once, however it ends: played out, done out of sight, or cut short.
        LowryWords.saw(r,LowryWords.BEATING);
        // 0.4.794: a reader killed is taken by the House at the camp's next tick (LowryPick.eaten); stopped, they get up.
        if(s.reader!=null){if(!s.stopped&&s.kill)r.eatenDue.put(s.reader,s.leave);return;}
        if(s.script==GIL&&r.gilHurt==0)r.gilHurt=s.stopped?2:1;
        if(!six(v)||LowryDeaths.gone(r,v))return;
        if(s.stopped){if(s.fallen>0)r.need[v]=Math.max(0,r.need[v]-HURT);return;}
        if(s.kill){
            r.dying.remove(v);r.dyingOf.remove(v);LowryDeaths.fall(r,v,s.mode==BEATEN?LowryDeaths.BEATEN:LowryDeaths.KILLED);r.share.get(v).clear();r.stilled.add(v);
            r.fell|=1<<v;r.downed&=~(1<<v);return;
        }
        r.downed|=1<<v;r.need[v]=Math.max(0,r.need[v]-HURT);
    }

    /** At the dawn the downed are up; one who died where they lay is kept there, as one beaten to death is, until they are carried. */
    static void dawn(UntilEvening.Run r){
        for(int w=0;w<LowryBox.SIX;w++)if((r.downed>>>w&1)!=0&&LowryDeaths.gone(r,w))r.fell|=1<<w;
        r.downed=0;
        // A body carried from where it fell is no longer there.
        for(int w=0;w<LowryBox.SIX;w++)if((r.fell>>>w&1)!=0&&(r.lies[w]&3)!=LowryScenes.SEAT)r.fell&=~(1<<w);
    }

    /**
     * A hand on one of a beating's people. While the blows fall: on the one beaten, the reader joins in (one more blow at once, own
     * {@code Joined}, and one of the six beaten thinks {@link #JOINED} of them); on one beating them or near, the reader stands in front of
     * it (own {@code Stood}; 0.4.799, each also in own {@code Stands} for the account): by the rule of its policy it stops, or the reader is beaten down and it goes on. Before the blows and after,
     * the hand does nothing. True when the hand was taken.
     */
    static boolean hand(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        if(r.nightAt>=0)return false;int who=LowryPeople.who(a);
        for(var s:r.beatings){
            if(s.beat<0||!s.has(who))continue;
            // 0.4.794: the reader held cannot stand for themselves.
            if(s.beat!=BLOWING||s.stopped||p.getUUID().equals(s.reader))return true;
            var l=p.serverLevel();
            if(who==s.victim){
                // 0.4.794: one held still takes no blow; the hand is only taken.
                if(s.mode==HOLD)return true;
                blow(l,r,s);own.putInt("Joined",own.getInt("Joined")+1);if(s.script==GIL&&!own.contains("Beating"))own.putInt("Beating",1);
                record(p,r,s,own,1,false);
                if(six(s.victim))LowryRegard.change(r,p.getUUID(),s.victim,JOINED);
                var line=LowryTexts.BEAT_PLEASE;a.sayTo(p,LowryTexts.NAMES[who],line);a.speaks(line);
                if(s.fallen>=s.blows)over(l,r,s);
                UntilEvening.save(l,r);return true;
            }
            own.putInt("Stood",own.getInt("Stood")+1);s.stood.add(p.getUUID());
            if(s.script==GIL&&!own.contains("Beating"))own.putInt("Beating",2);
            boolean holds=s.policy==Policy.STOPS||s.policy==Policy.REGARD&&holds(r,s.by,s.stood);
            record(p,r,s,own,2,holds);
            if(holds){
                s.stopped=true;
                if(s.script==GIL){r.gilHurt=2;say(l,r,LowryPeople.RUDD,LowryTexts.BEAT_STOPPED);}
                else{var first=LowryPeople.find(l,r.base,s.by[0]);if(first!=null){var line=LowryTexts.BEAT_LET_GO;first.sayTo(p,LowryTexts.NAMES[s.by[0]],line);first.speaks(line);}}
                over(l,r,s);
            }else beatenDown(p,r,s);
            UntilEvening.save(l,r);return true;
        }
        return false;
    }
    /** 0.4.799: a joining (1) or a stand (2), kept for the account (own Stands: the board's day, whom, what the reader did, whether it was
     * to kill, whether the stand held, the other camp's script, and whose people struck), once a beating for each reader; a stand that holds after one that
     * did not is the same entry, and holds. Gil's beating has its own line (own Beating). */
    private static void record(ServerPlayer p,UntilEvening.Run r,Beating s,CompoundTag own,int did,boolean held){
        if(s.script==GIL)return;var list=own.getList("Stands",net.minecraft.nbt.Tag.TAG_COMPOUND);
        if(!s.recorded.add(p.getUUID())){
            if(did==2&&held&&!list.isEmpty()){var last=list.getCompound(list.size()-1);if(last.getInt("Did")==2)last.putInt("Held",1);own.put("Stands",list);}
            return;
        }
        String who;
        if(s.victim==READER){var q=s.reader==null?null:p.server.getPlayerList().getPlayer(s.reader);who=q!=null?q.getGameProfile().getName():"one of us";}
        else who=LowryTexts.killed(s.victim);
        var t=new CompoundTag();t.putInt("Day",LowryAccount.board(r.day));t.putString("Who",who);t.putInt("Did",did);t.putInt("Kill",s.kill?1:0);
        t.putInt("Held",held?1:0);t.putInt("Script",s.script);
        // Part 10's review: whose people did it, by the camp of the first who struck, plus one (none in a record from before).
        if(s.by.length>0)t.putInt("By",LowryPeople.camp(s.by[0]).ordinal()+1);
        list.add(t);own.put("Stands",list);
    }
    /** A reader who stood and failed: three blows heard on them, knocked back from the first who beats, their food bar down by
     * {@link #BEATEN_DOWN} (never below one), and told. */
    private static void beatenDown(ServerPlayer p,UntilEvening.Run r,Beating s){
        var l=p.serverLevel();for(int i=0;i<3;i++)r.blows.add(new long[]{r.now+i*9,p.blockPosition().asLong()});LowryBox.blows(l,r);
        var from=LowryPeople.find(l,r.base,s.by[0]);if(from!=null){p.knockback(.6,from.getX()-p.getX(),from.getZ()-p.getZ());p.hurtMarked=true;}
        int g=LowryHunger.gauge(p);if(g>1)LowryHunger.gauge(p,Math.max(1,g-BEATEN_DOWN));
        p.displayClientMessage(Component.literal(LowryTexts.STOOD_BEATEN),true);
    }

    private static void say(ServerLevel l,UntilEvening.Run r,int who,String line){var a=LowryPeople.find(l,r.base,who);if(a!=null&&LowryPeople.heard(l,r.base,a)){a.say(LowryTexts.NAMES[who],line);a.speaks(line);}}
    private static boolean walk(LiteraryActor a,Vec3 to){a.setNoGravity(false);LowryPeople.hold(a,LowryPeople.STAND);return SceneFootpaths.walk(a,to,LowryPeople.PACE);}
    private static void set(LiteraryActor a,Vec3 at,float yaw,int gesture){
        a.setNoGravity(true);a.setDeltaMovement(Vec3.ZERO);a.moveTo(at.x,at.y,at.z,yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);LowryPeople.hold(a,gesture);
    }
    private static float yaw(Vec3 from,Vec3 to){return (float)Math.toDegrees(Math.atan2(-(to.x-from.x),to.z-from.z));}
    private static Vec3 world(UntilEvening.Run r,Vec3 local){return local.add(r.base.getX(),r.base.getY(),r.base.getZ());}

    /** With the stay's run: the downed and those beaten to death, what the six think of each other, and the beatings queued or under way
     * (each finished as it comes back). */
    static void save(UntilEvening.Run r,CompoundTag t){
        t.putInt("Downed",r.downed);t.putInt("Fell",r.fell);t.putInt("Scripted",r.scripted);
        var among=new int[LowryBox.SIX*LowryBox.SIX];for(int i=0;i<LowryBox.SIX;i++)System.arraycopy(r.among[i],0,among,i*LowryBox.SIX,LowryBox.SIX);t.putIntArray("Among",among);
        var q=new ListTag();
        for(var s:r.beatings){
            if(s.reader!=null)continue;
            var v=new int[7+s.by.length+s.near.length];v[0]=s.victim;v[1]=s.kill?1:0;v[2]=s.blows;v[3]=s.policy.ordinal()|s.script<<4|s.mode<<8;v[4]=s.fallen;v[5]=s.stopped?1:0;v[6]=s.by.length;
            System.arraycopy(s.by,0,v,7,s.by.length);System.arraycopy(s.near,0,v,7+s.by.length,s.near.length);q.add(new IntArrayTag(v));
        }
        t.put("Beatings",q);
    }
    /** A stay saved before 0.4.793 has none of these. A beating saved, begun or not, is done as it comes back: nobody is there to see it. */
    static void restore(UntilEvening.Run r,CompoundTag t){
        r.downed=t.getInt("Downed")&63;r.fell=t.getInt("Fell")&63;r.scripted=t.getInt("Scripted")&(GIL|SUMNER);
        var among=t.getIntArray("Among");
        for(int i=0;i<LowryBox.SIX;i++)for(int j=0;j<LowryBox.SIX;j++)r.among[i][j]=i*LowryBox.SIX+j<among.length?LowryCamp.regard(0,among[i*LowryBox.SIX+j]):0;
        r.beatings.clear();var q=t.getList("Beatings",Tag.TAG_INT_ARRAY);
        for(int i=0;i<q.size();i++){
            var v=q.getIntArray(i);if(v.length<7||v[3]<0||(v[3]&15)>=Policy.values().length||v.length<7+v[6])continue;
            var by=Arrays.copyOfRange(v,7,7+v[6]);var near=Arrays.copyOfRange(v,7+v[6],v.length);
            var s=new Beating(v[0],by,near,Vec3.ZERO,0,v[1]==1,v[2],Policy.values()[v[3]&15]);s.script=v[3]>>4&15;s.mode=Math.min(HOLD,v[3]>>8);s.fallen=v[5]==1?v[4]:Math.max(v[4],v[2]);s.stopped=v[5]==1;
            if(able(r,s.victim))settle(r,s);else if(s.script==GIL&&r.gilHurt==0)r.gilHurt=1;
        }
    }
}
