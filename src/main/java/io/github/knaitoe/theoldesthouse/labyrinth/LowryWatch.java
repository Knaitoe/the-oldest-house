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
 * What happens in the dark happens whether anyone watches. The night after day 4, Corliss beats Gil by their box: watched, it is played
 * out (the blows, the lines, a hand on Cope, Rudd or Dena to stop it, a hand on Gil to join in); unwatched, it is only kept
 * ({@code Run.gilHurt}). From day 7, Ro gets up and takes one thing from the box: a watcher who can see the take keeps it (own
 * "SawRoAtBox"), and unwatched, the box loses the thing at the dawn.
 */
public final class LowryWatch {
    private LowryWatch(){}
    /** The longest a watch night runs. */
    public static final int WATCH_LIMIT=2400;
    /** How far a watcher may walk off the end chair in the evening. */
    static final double KEEP=3;
    /** A watcher's dark as the night comes: in, held, out. */
    static final int DARK_IN=10,DARK_HOLD=10,DARK_OUT=20;
    /** The night of the beating (after day 4), and the first of Ro's (after day 7), by the day index the night follows. */
    static final int BEAT_NIGHT=2,RO_FROM=3;
    /** The beating, from the base: Gil down on the floor by the Corliss box, Cope over him, Rudd and Dena by. */
    static final Vec3 GIL_AT=new Vec3(12.5,0,-170.5),COPE_AT=new Vec3(11.5,0,-170.5),RUDD_AT=new Vec3(13.5,0,-171.8),DENA_AT=new Vec3(13.5,0,-169.2);
    /** Ticks from the night's start: a blow every {@code BLOW_EVERY} from {@code FIRST_BLOW} to {@code LAST_BLOW}; the lines. */
    static final int FIRST_BLOW=30,BLOW_EVERY=15,LAST_BLOW=630,GIL_LINE=40,RUDD_LINE=160,MARNIE_LINE=330,ENOUGH=LAST_BLOW+20;
    /** Ro's night: when he gets up; his way to the box's east side (out of his chair to the front of the row, up it, round its end); how
     * long he stays there; and how long a leg of it may take before he is set at its end. */
    static final int RO_UP=40,RO_STAYS=40,RO_LEG=200;
    static final Vec3[] RO_WAY={new Vec3(-10.5,0,-168.3),new Vec3(-10.5,0,-171.5),new Vec3(-12.5,0,-171.5)};
    /** Ro at the box, in {@code Run.ro}: past his way out. Back along it after. */
    static final int RO_AT_BOX=RO_WAY.length;

    /** For tests: whether a reader is on watch. */
    public static boolean watching(BlockPos b,UUID id){var r=UntilEvening.run(b);return r!=null&&r.watchers.contains(id);}
    /** For tests and part 6: how Gil came out of the beating: 0 not yet, 1 beaten, 2 stopped by a reader. */
    /** For tests: how Gil came out of the beating (1 beaten, 2 stopped). */
    public static void gilHurt(BlockPos b,int hurt){var r=UntilEvening.run(b);if(r!=null)r.gilHurt=hurt;}
    public static int gilHurt(BlockPos b){var r=UntilEvening.run(b);return r==null?0:r.gilHurt;}

    private static void tell(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line),true);}
    private static Vec3 world(BlockPos b,Vec3 local){return local.add(b.getX(),b.getY(),b.getZ());}
    private static int t(UntilEvening.Run r){return (int)Math.min(Integer.MAX_VALUE,r.now-r.nightAt);}
    /** Whether this night is the beating's, played out. */
    static boolean beat(UntilEvening.Run r){return r.nightAt>=0&&r.watch&&r.day==BEAT_NIGHT;}
    /** Whether the blows are still falling. */
    private static boolean blowing(UntilEvening.Run r){return beat(r)&&!r.stopped&&t(r)<=LAST_BLOW;}
    private static boolean inBeat(int who){return who==LowryPeople.GIL||who==LowryPeople.COPE||who==LowryPeople.RUDD||who==LowryPeople.DENA;}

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

    /** The night's start: a watch night if anyone is on watch, with whatever that night holds (the beating, or Ro's hand in the box). */
    static void begin(ServerLevel l,UntilEvening.Run r){
        r.stopped=false;r.ro=-1;
        r.kept.clear();r.kept.addAll(r.watchers);r.watch=!r.watchers.isEmpty();
        if(!r.watch)return;
        if(r.day==BEAT_NIGHT){
            var b=r.base;
            LowryPeople.pose(l,b,LowryPeople.GIL,world(b,GIL_AT),Direction.WEST.toYRot(),LowryPeople.DOWN);
            LowryPeople.pose(l,b,LowryPeople.COPE,world(b,COPE_AT),Direction.EAST.toYRot(),LowryPeople.STRIKE);
            LowryPeople.pose(l,b,LowryPeople.RUDD,world(b,RUDD_AT),facing(RUDD_AT,GIL_AT),LowryPeople.STAND);
            LowryPeople.pose(l,b,LowryPeople.DENA,world(b,DENA_AT),facing(DENA_AT,GIL_AT),LowryPeople.STAND);
        }
    }
    private static float facing(Vec3 from,Vec3 to){return (float)Math.toDegrees(Math.atan2(-(to.x-from.x),to.z-from.z));}

    /** Each tick of a watch night: the beating's blows and lines, or Ro's walk to the box and back. */
    static void tick(ServerLevel l,UntilEvening.Run r){
        if(!r.watch||r.nightAt<0)return;
        int t=t(r);var b=r.base;
        if(r.day==BEAT_NIGHT){
            if(blowing(r)&&t>=FIRST_BLOW&&(t-FIRST_BLOW)%BLOW_EVERY==0){blow(l,r);if(r.gilHurt==0)r.gilHurt=1;}
            if(r.stopped)return;
            if(t==GIL_LINE)say(l,b,LowryPeople.GIL,LowryTexts.BEAT_GIL);
            if(t==RUDD_LINE)say(l,b,LowryPeople.RUDD,LowryTexts.BEAT_FRIENDS);
            if(t==MARNIE_LINE)say(l,b,LowryPeople.MARNIE,LowryTexts.BEAT_MARNIE);
            if(t==ENOUGH){say(l,b,LowryPeople.RUDD,LowryTexts.BEAT_ENOUGH);var cope=LowryPeople.find(l,b,LowryPeople.COPE);if(cope!=null)cope.gesture(LowryPeople.STAND);}
            return;
        }
        if(r.day<RO_FROM||r.ro==-2)return;
        var ro=LowryPeople.find(l,b,LowryPeople.RO);if(ro==null)return;
        if(r.ro==-1){if(t<RO_UP)return;r.ro=0;r.roLeg=r.now;ro.gesture(LowryPeople.STAND);}
        if(r.ro<RO_AT_BOX){if(walk(ro,world(b,RO_WAY[r.ro]),r)){r.ro++;r.roLeg=r.now;if(r.ro==RO_AT_BOX)atBox(l,r,ro);}return;}
        if(r.ro==RO_AT_BOX){if(r.now-r.roLeg>=RO_STAYS){r.ro++;r.roLeg=r.now;}return;}
        int back=RO_WAY.length-2-(r.ro-RO_AT_BOX-1);
        if(back>=0){if(walk(ro,world(b,RO_WAY[back]),r)){r.ro++;r.roLeg=r.now;}return;}
        var spot=LowryPeople.spot(UntilEvening.state(r),LowryPeople.RO);
        if(spot!=null)LowryPeople.pose(l,b,LowryPeople.RO,world(b,spot.at()),spot.yaw(),LowryPeople.DOZE);
        r.ro=-2;
    }
    /** One step of Ro's way; set at its end if the leg runs long. True on arrival. */
    private static boolean walk(LiteraryActor a,Vec3 to,UntilEvening.Run r){
        if(SceneFootpaths.walk(a,to,LowryPeople.PACE))return true;
        if(r.now-r.roLeg<RO_LEG)return false;
        a.moveTo(to.x,to.y,to.z,a.getYRot(),0);return true;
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
    /** One thing out of the box for Ro, once a night; his gauge rises by it. */
    private static void roTakes(UntilEvening.Run r){
        if(r.roTook||r.box==null)return;r.roTook=true;
        var s=LowryBox.take(r.box);var food=s.get(DataComponents.FOOD);
        if(food!=null)r.need[LowryPeople.RO]=Math.min(LowryHunger.MAX,r.need[LowryPeople.RO]+food.nutrition());
    }
    /** The reader rule (LowryPeople.seenBy): within its distance, within its angle of where the reader looks, with a clear line. */
    private static boolean sees(ServerPlayer p,LivingEntity a){
        if(!p.isAlive()||p.isSpectator()||p.isSleeping())return false;
        var to=a.getEyePosition().subtract(p.getEyePosition());
        if(to.lengthSqr()>LowryPeople.SEE_READER*LowryPeople.SEE_READER||to.lengthSqr()<1e-6)return false;
        return p.getViewVector(1).dot(to.normalize())>=LowryPeople.VIEW&&p.hasLineOfSight(a);
    }
    private static void blow(ServerLevel l,UntilEvening.Run r){
        var at=world(r.base,GIL_AT);l.playSound(null,at.x,at.y,at.z,LowryRegistry.BLOW.get(),SoundSource.PLAYERS,1F,.9F+l.random.nextFloat()*.2F);
    }
    /** A line of the night's, said only if a reader is near enough to hear it. */
    private static void say(ServerLevel l,BlockPos b,int who,String line){var a=LowryPeople.find(l,b,who);if(a!=null&&LowryPeople.heard(l,b,a)){a.say(LowryTexts.NAMES[who],line);a.speaks(line);}}

    /** Whether one of Lowry's people is in this night's doings, and left alone by LowryPeople.ensure until the dawn settles them. */
    static boolean busy(UntilEvening.Run r,int who){
        if(r.nightAt<0||!r.watch)return false;
        if(r.day==BEAT_NIGHT)return inBeat(who);
        return who==LowryPeople.RO&&r.ro>=0;
    }

    /**
     * A hand on one of them in the night. While the blows fall, a hand on Cope, Rudd or Dena stands against it (the blows stop, the
     * reader is knocked back, own "Beating" 2), and a hand on Gil joins in (one more blow, own "Beating" 1); after, a hand on any of the
     * four does nothing. A hand on Ro while he is up: he sends the reader back to sleep. True when the hand was taken.
     */
    static boolean hand(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        if(r.nightAt<0)return false;
        int who=LowryPeople.who(a);var name=LowryTexts.NAMES[who];
        if(beat(r)&&inBeat(who)){
            if(!blowing(r))return true;
            if(who==LowryPeople.GIL){
                blow(p.serverLevel(),r);if(r.gilHurt==0)r.gilHurt=1;
                if(!own.contains("Beating"))own.putInt("Beating",1);
                a.sayTo(p,name,LowryTexts.BEAT_PLEASE);a.speaks(LowryTexts.BEAT_PLEASE);
                return true;
            }
            r.stopped=true;r.gilHurt=2;
            if(!own.contains("Beating"))own.putInt("Beating",2);
            var cope=LowryPeople.find(p.serverLevel(),r.base,LowryPeople.COPE);if(cope!=null)cope.gesture(LowryPeople.STAND);
            var from=cope!=null?cope:a;p.knockback(.6,from.getX()-p.getX(),from.getZ()-p.getZ());p.hurtMarked=true;
            say(p.serverLevel(),r.base,LowryPeople.RUDD,LowryTexts.BEAT_STOPPED);
            UntilEvening.save(p.serverLevel(),r);
            return true;
        }
        if(who==LowryPeople.RO&&busy(r,who)){a.sayTo(p,name,LowryTexts.RO_NIGHT);a.speaks(LowryTexts.RO_NIGHT);return true;}
        return false;
    }

    /**
     * The night's end, before the dawn turns the day: what happened unwatched is kept (Gil beaten; Ro's one thing from the box), and a
     * reader who kept the beating's watch and did nothing has own "Beating" 3.
     */
    static void end(ServerLevel l,UntilEvening.Run r){
        if(r.day==BEAT_NIGHT&&r.gilHurt==0)r.gilHurt=1;
        if(r.day>=RO_FROM)roTakes(r);
        if(r.watch&&r.day==BEAT_NIGHT){
            var d=LabyrinthData.get(l.getServer());
            for(var id:r.kept){var own=LiteraryVignettes.personal(d,id,UntilEvening.PLACE);if(!own.contains("Beating")){own.putInt("Beating",3);LiteraryVignettes.save(d,id,UntilEvening.PLACE,own);}}
        }
        r.watchers.clear();r.kept.clear();r.watch=false;r.stopped=false;r.roTook=false;r.ro=-1;
    }
}
