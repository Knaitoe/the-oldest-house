package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.775, Until Evening, part 5 (docs/UNTIL_EVENING_0_4_775.md): the watch.
 *
 * A hand on the end chair ({@link LowrySite#END_CHAIR}) in the evening, from day 2 to day 17, puts the reader on watch: they are set on
 * the chair and kept there till the night; walking more than three blocks off in the evening ends it. At nothing they cannot: their eyes
 * close and they lie down there. Watchers count as settled for the night's coming. A night with a watcher in it is a watch night: the
 * watcher's dark is short and their lights stay low (LowryRidePayload.watch), everyone else's dark is held to the dawn, and it lasts until
 * every watcher has lain down or left, at least the part 3 night and never more than {@link #WATCH_LIMIT}.
 *
 * What happens in the dark happens whether anyone watches. From the night after day 4, Ro gets up and takes one thing from the box: a
 * watcher who can see the take keeps it (own "SawRoAtBox"), and unwatched, the box loses the thing at the dawn. (0.4.793: Corliss beats
 * Gil no longer by night but on the morning of day 4, in the day's light, LowryBeat; the night only keeps its outcome if the day passed
 * it by.)
 *
 * 0.4.776: from the night after day 10 the nights are Benny's. He gets up, goes round the north end of the rows and down the west aisle to
 * the staff door, knocks, and is let in; five minutes on he comes back the same way and dozes in his chair. A watcher who can see him as the
 * door opens keeps it (own "SawBennyLetIn"). He is fed in there, watched or not. Ro still takes his one thing every night, at the dawn.
 */
public final class LowryWatch {
    private LowryWatch(){}
    /** The longest a watch night runs. */
    public static final int WATCH_LIMIT=2400;
    /** How far a watcher may walk off the end chair in the evening. */
    static final double KEEP=3;
    /** A watcher's dark as the night comes: in, held, out. */
    static final int DARK_IN=10,DARK_HOLD=10,DARK_OUT=20;
    /** The first of Ro's nights (0.4.793: after day 4), by the day index the night follows. */
    static final int RO_FROM=2;
    /** Gil's beating (LowryBeat, on the morning of day 4), from the base: Gil down on the floor by the Corliss box, Cope over him, Rudd and
     * Dena by. */
    public static final Vec3 GIL_AT=new Vec3(12.5,0,-170.5);
    static final Vec3 COPE_AT=new Vec3(11.5,0,-170.5),RUDD_AT=new Vec3(13.5,0,-171.8),DENA_AT=new Vec3(13.5,0,-169.2);
    /** Gil's blows and lines, as ticks into it as the night had them: LowryBeat counts them in blows from these. */
    static final int FIRST_BLOW=30,LAST_BLOW=630,RUDD_LINE=160,MARNIE_LINE=330;
    /** Ro's night: when he gets up; his way to the box's east side (out of his chair to the front of the row, up it, round its end); how
     * long he stays there; and how long a leg of it may take before he is set at its end. */
    static final int RO_UP=40,RO_STAYS=40,RO_LEG=200;
    static final Vec3[] RO_WAY={new Vec3(-10.5,0,-168.3),new Vec3(-10.5,0,-171.5),new Vec3(-12.5,0,-171.5)};
    /** Ro at the box, in {@code Run.ro}: past his way out. Back along it after. */
    static final int RO_AT_BOX=RO_WAY.length;
    /** 0.4.776: Benny's nights, from the night after day 10 (by the day index the night follows): when he gets up; his way to the staff
     * door's waiting-room side (out of his chair to the front of the row, up it, round its north end clear of the box, the bin and the
     * machine, and down the west aisle); where he waits inside; how long after his knock the door opens, and how long he is in; and how
     * much he is fed in there. */
    static final int BENNY_FROM=4,BENNY_UP=40,KNOCK_WAIT=30,BENNY_IN=300,BENNY_FED=8;
    static final Vec3[] BENNY_WAY={new Vec3(-10.5,0,-167.3),new Vec3(-10.5,0,-171.5),new Vec3(-12.5,0,-171.5),new Vec3(-12.5,0,-172.5),
        new Vec3(-14.5,0,-172.5),new Vec3(-14.5,0,-166.5)};
    static final Vec3 BENNY_INSIDE=new Vec3(-17.5,0,-166.5);
    /** Benny's steps, in {@code Run.benny}: along his way, at the door, going in, inside, coming out; then back along his way. */
    static final int AT_DOOR=BENNY_WAY.length,GOING_IN=AT_DOOR+1,IN=AT_DOOR+2,COMING_OUT=AT_DOOR+3,BACK=AT_DOOR+4;

    /** For tests: whether a reader is on watch. */
    public static boolean watching(BlockPos b,UUID id){var r=UntilEvening.run(b);return r!=null&&r.watchers.contains(id);}
    /** For tests and part 6: how Gil came out of the beating: 0 not yet, 1 beaten, 2 stopped by a reader. */
    /** For tests: how Gil came out of the beating (1 beaten, 2 stopped). */
    public static void gilHurt(BlockPos b,int hurt){var r=UntilEvening.run(b);if(r!=null)r.gilHurt=hurt;}
    public static int gilHurt(BlockPos b){var r=UntilEvening.run(b);return r==null?0:r.gilHurt;}

    private static void tell(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line),true);}
    private static Vec3 world(BlockPos b,Vec3 local){return local.add(b.getX(),b.getY(),b.getZ());}
    private static int t(UntilEvening.Run r){return (int)Math.min(Integer.MAX_VALUE,r.now-r.nightAt);}

    /**
     * A hand on the end chair: in the evening, from day 2 to day 17, the reader goes on watch, set on the chair. True when that is the
     * whole of it; false when the hand is for lying down (by day, or at nothing, when their eyes close).
     */
    static boolean take(ServerPlayer p,UntilEvening.Run r){
        if(!UntilEvening.evening(r)||r.day<1||r.day>=UntilEvening.LAST)return false;
        if(r.watchers.contains(p.getUUID()))return true;
        if(LowryHunger.gauge(p)==0){tell(p,LowryTexts.WATCH_FAINT);return false;}
        var l=p.serverLevel();var at=r.base.offset(LowrySite.END_CHAIR);
        if(!l.getEntities(p,new AABB(at).expandTowards(0,1,0),e->e instanceof LivingEntity&&e.isAlive()&&!e.isSpectator()).isEmpty()){tell(p,LowryTexts.TAKEN);return true;}
        p.stopRiding();p.teleportTo(l,at.getX()+.5,at.getY()+6/16D,at.getZ()+.5,Set.of(),Direction.EAST.toYRot(),0);
        r.watchers.add(p.getUUID());tell(p,LowryTexts.WATCH);
        return true;
    }
    /** A watcher who has left the copy, died, or (in the evening only: by night they may go where they like) walked off the end chair
     * is off watch. True when anyone was. */
    static boolean keep(UntilEvening.Run r,List<ServerPlayer> in,boolean evening){
        if(r.watchers.isEmpty())return false;
        var chair=Vec3.atBottomCenterOf(r.base.offset(LowrySite.END_CHAIR));
        return r.watchers.removeIf(id->{
            for(var p:in)if(p.getUUID().equals(id))return !p.isAlive()||p.isSpectator()||p.isSleeping()||evening&&p.position().distanceToSqr(chair)>KEEP*KEEP;
            return true;});
    }

    /** The night's start: a watch night if anyone is on watch, with whatever that night holds (Ro's hand in the box, or Benny at the staff
     * door). */
    static void begin(ServerLevel l,UntilEvening.Run r){
        r.stopped=false;r.ro=-1;r.benny=-1;
        r.kept.clear();r.kept.addAll(r.watchers);r.watch=!r.watchers.isEmpty();
    }

    /** 0.4.826: whether Ro or Benny can get up this night at all: living, not dying, and not beaten down until the dawn. */
    private static boolean up(UntilEvening.Run r,int w){return !LowryDeaths.gone(r,w)&&!r.dying.containsKey(w)&&!LowryBeat.down(r,w);}
    /** Each tick of a watch night: Ro's walk to the box and back, or (from day 10) Benny's to the staff door. */
    static void tick(ServerLevel l,UntilEvening.Run r){
        if(!r.watch||r.nightAt<0)return;
        int t=t(r);var b=r.base;
        // 0.4.794: the night of day 17, Cope and Dena come for Gannett's crowd (LowryGannett), while Benny goes to the door as ever.
        if(r.day==LowryLetter.ON)LowryGannett.corliss(l,r);
        if(r.day>=BENNY_FROM){benny(l,r);return;}
        if(r.day<RO_FROM||r.ro==-2)return;
        var ro=LowryPeople.find(l,b,LowryPeople.RO);if(ro==null)return;
        if(r.ro==-1){if(t<RO_UP)return;if(!up(r,LowryPeople.RO)){r.ro=-2;return;}r.ro=0;r.roLeg=r.now;ro.gesture(LowryPeople.STAND);}
        if(r.ro<RO_AT_BOX){if(walk(ro,world(b,RO_WAY[r.ro]),r)){r.ro++;r.roLeg=r.now;if(r.ro==RO_AT_BOX)atBox(l,r,ro);}return;}
        if(r.ro==RO_AT_BOX){if(r.now-r.roLeg>=RO_STAYS){r.ro++;r.roLeg=r.now;}return;}
        int back=RO_WAY.length-2-(r.ro-RO_AT_BOX-1);
        if(back>=0){if(walk(ro,world(b,RO_WAY[back]),r)){r.ro++;r.roLeg=r.now;}return;}
        var spot=LowryPeople.spot(UntilEvening.state(r),LowryPeople.RO);
        if(spot!=null)LowryPeople.pose(l,b,LowryPeople.RO,world(b,spot.at()),spot.yaw(),spot.gesture());
        r.ro=-2;
    }
    /** One step of Ro's way; set at its end if the leg runs long. True on arrival. */
    private static boolean walk(LiteraryActor a,Vec3 to,UntilEvening.Run r){return walk(a,to,r.now-r.roLeg);}
    private static boolean walk(LiteraryActor a,Vec3 to,long leg){
        if(SceneFootpaths.walk(a,to,LowryPeople.PACE))return true;
        if(leg<RO_LEG)return false;
        a.moveTo(to.x,to.y,to.z,a.getYRot(),0);return true;
    }
    /** A tick of Benny's night: up, along his way, the knock, let in, inside, let out, back along his way, and asleep where he sleeps (LowryPeople.rest). */
    private static void benny(ServerLevel l,UntilEvening.Run r){
        if(r.benny==-2)return;
        var b=r.base;var a=LowryPeople.find(l,b,LowryPeople.BENNY);if(a==null)return;
        int t=t(r);long leg=r.now-r.bennyLeg;
        if(r.benny==-1){if(t>=BENNY_UP){if(!up(r,LowryPeople.BENNY)){r.benny=-2;return;}step(r,0);a.gesture(LowryPeople.STAND);}return;}
        if(r.benny<AT_DOOR){
            if(walk(a,world(b,BENNY_WAY[r.benny]),leg)){step(r,r.benny+1);if(r.benny==AT_DOOR){var at=world(b,BENNY_WAY[AT_DOOR-1]);l.playSound(null,at.x,at.y+1,at.z,LowryRegistry.KNOCK.get(),SoundSource.BLOCKS,1F,1F);}}
            return;
        }
        if(r.benny==AT_DOOR){if(leg>=KNOCK_WAIT){LowryStaff.letIn(l,r);letInSeen(l,r,a);step(r,GOING_IN);}return;}
        if(r.benny==GOING_IN){if(walk(a,world(b,BENNY_INSIDE),leg))step(r,IN);return;}
        if(r.benny==IN){if(leg>=BENNY_IN){LowryStaff.letIn(l,r);step(r,COMING_OUT);}return;}
        if(r.benny==COMING_OUT){if(walk(a,world(b,BENNY_WAY[AT_DOOR-1]),leg))step(r,BACK);return;}
        int back=AT_DOOR-2-(r.benny-BACK);
        if(back>=0){if(walk(a,world(b,BENNY_WAY[back]),leg))step(r,r.benny+1);return;}
        var spot=LowryPeople.spot(UntilEvening.state(r),LowryPeople.BENNY);
        if(spot!=null)LowryPeople.pose(l,b,LowryPeople.BENNY,world(b,spot.at()),spot.yaw(),spot.gesture());
        r.benny=-2;
    }
    private static void step(UntilEvening.Run r,int to){r.benny=to;r.bennyLeg=r.now;}
    /** Benny let in at the staff door: each watcher who can see him keeps it. */
    private static void letInSeen(ServerLevel l,UntilEvening.Run r,LiteraryActor benny){
        var d=LabyrinthData.get(l.getServer());
        for(var id:r.watchers){
            var p=l.getServer().getPlayerList().getPlayer(id);if(p==null||!sees(p,benny))continue;
            var own=LiteraryVignettes.personal(d,id,UntilEvening.PLACE);own.putInt("SawBennyLetIn",own.getInt("SawBennyLetIn")+1);LiteraryVignettes.save(d,id,UntilEvening.PLACE,own);
        }
        UntilEvening.save(l,r);
    }
    /** Ro's hand in the box: one thing, eaten; each watcher who can see him keeps it. */
    private static void atBox(ServerLevel l,UntilEvening.Run r,LiteraryActor ro){
        roTakes(r);
        var d=LabyrinthData.get(l.getServer());
        for(var id:r.watchers){
            var p=l.getServer().getPlayerList().getPlayer(id);if(p==null||!sees(p,ro))continue;
            var own=LiteraryVignettes.personal(d,id,UntilEvening.PLACE);own.putInt("SawRoAtBox",own.getInt("SawRoAtBox")+1);LiteraryVignettes.save(d,id,UntilEvening.PLACE,own);
        }
        UntilEvening.save(l,r);
    }
    /** One thing out of the box for Ro, once a night, if he can get up for it; his gauge rises by it. */
    private static void roTakes(UntilEvening.Run r){
        if(r.roTook||r.box==null||!up(r,LowryPeople.RO))return;r.roTook=true;
        var s=LowryBox.take(r.box);var food=s.get(DataComponents.FOOD);
        if(food!=null)r.need[LowryPeople.RO]=Math.min(LowryHunger.MAX,r.need[LowryPeople.RO]+food.nutrition());
    }
    /** The reader rule (LowryPeople.seenBy): within its distance, within its angle of where the reader looks, with a clear line. */
    static boolean sees(ServerPlayer p,LivingEntity a){
        if(!p.isAlive()||p.isSpectator()||p.isSleeping())return false;
        var to=a.getEyePosition().subtract(p.getEyePosition());
        if(to.lengthSqr()>LowryPeople.SEE_READER*LowryPeople.SEE_READER||to.lengthSqr()<1e-6)return false;
        return p.getViewVector(1).dot(to.normalize())>=LowryPeople.VIEW&&p.hasLineOfSight(a);
    }

    /** Whether one of Lowry's people is in this night's doings, and left alone by LowryPeople.ensure until the dawn settles them. */
    static boolean busy(UntilEvening.Run r,int who){
        if(r.nightAt<0||!r.watch)return false;
        return who==LowryPeople.RO&&r.ro>=0||who==LowryPeople.BENNY&&r.benny>=0;
    }

    /** A hand on Ro or Benny in the night while he is up: he sends the reader back to sleep. True when the hand was taken. */
    static boolean hand(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        if(r.nightAt<0)return false;
        int who=LowryPeople.who(a);var name=LowryTexts.NAMES[who];
        if(who==LowryPeople.RO&&busy(r,who)){a.sayTo(p,name,LowryTexts.RO_NIGHT);a.speaks(LowryTexts.RO_NIGHT);return true;}
        if(who==LowryPeople.BENNY&&busy(r,who)){a.sayTo(p,name,LowryTexts.BENNY_NIGHT);a.speaks(LowryTexts.BENNY_NIGHT);return true;}
        if((who==LowryPeople.COPE||who==LowryPeople.DENA)&&LowryGannett.busy(r,who)){a.sayTo(p,name,LowryTexts.CORLISS_NIGHT);a.speaks(LowryTexts.CORLISS_NIGHT);return true;}
        return false;
    }

    /**
     * The night's end, before the dawn turns the day: what happened unwatched is kept (Ro's one thing from the box; from day 10, Benny fed
     * behind the staff door); and Gil beaten, if day 4 went by without its morning (LowryBeat.scripts).
     */
    static void end(ServerLevel l,UntilEvening.Run r){
        if(r.day==LowryBeat.GIL_DAY&&r.gilHurt==0)r.gilHurt=1;
        if(r.day>=RO_FROM)roTakes(r);
        if(r.day>=BENNY_FROM&&up(r,LowryPeople.BENNY))r.need[LowryPeople.BENNY]=Math.min(LowryHunger.MAX,r.need[LowryPeople.BENNY]+BENNY_FED);
        r.watchers.clear();r.kept.clear();r.watch=false;r.stopped=false;r.roTook=false;r.ro=-1;r.benny=-1;
    }
}
