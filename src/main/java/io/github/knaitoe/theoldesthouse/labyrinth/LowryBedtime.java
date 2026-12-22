package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.792, Until Evening, the bus and the first night (docs/superpowers/plans/2026-12-07-until-evening-the-bus-and-the-first-night.md):
 * on the first evening Odile sees the readers to bed.
 * <ul>
 * <li>{@link #TELL_AT} ticks into the evening of the board's day 1, with the room lying down around them (LowryPeople.rest), she gets up
 * from across her chairs and goes to the nearest committed reader in the waiting room who is not lying down, and tells them to
 * (LowryTexts.ODILE_SLEEP); then to the next; then back, and down across her chairs again.</li>
 * <li>A reader she cannot come to in {@link #LEG_LONGEST} ticks she tells from where she is. Each reader is told once a stay (own
 * {@code ToldSleep}); one lying down, on watch or outside the waiting room is let be.</li>
 * <li>While she is up she is this scene's, not LowryPeople.ensure's. When the night comes, or she is gone, she is laid down at once, in the
 * dark. 0.4.826: beaten down until the dawn, she does not get up.</li>
 * </ul>
 */
public final class LowryBedtime {
    private LowryBedtime(){}
    /** Ticks into the evening when she gets up; the longest she walks to one reader, or back; how long she stays by one she has told. */
    public static final int TELL_AT=200,LEG_LONGEST=400,STAYS=40;
    /** How near she comes to a reader to tell them, in blocks. */
    static final double NEAR=1.8;
    /** Where she is: lying across her chairs, going to a reader, by one she has told, going back. */
    static final int DOWN=-1,GOING=0,TOLD=1,BACK=2;

    /** Whether she is up and this scene's. */
    static boolean busy(UntilEvening.Run r,int who){return who==LowryPeople.ODILE&&r.bed!=DOWN;}

    /** One tick: lying down, she gets up for a reader to tell; up, she walks to them, tells them, goes on, and goes back. */
    static void tick(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        boolean evening=r.bayDown&&r.day==0&&UntilEvening.evening(r);
        if(r.bed==DOWN&&(!evening||r.dayT()<UntilEvening.DAY_LENGTH+TELL_AT||r.tick%20!=3))return;
        var b=r.base;var a=LowryPeople.find(l,b,LowryPeople.ODILE);
        if(!evening||a==null||LowryDeaths.gone(r,LowryPeople.ODILE)||LowryBeat.down(r,LowryPeople.ODILE)){if(r.bed!=DOWN){r.bed=DOWN;if(a!=null)down(l,r);}return;}
        if(r.bed==DOWN){var p=next(l,r,in,a);if(p!=null)go(l,r,a,p,true);return;}
        long leg=r.now-r.bedAt;
        if(r.bed==GOING){
            var p=reader(in,r.bedFor);
            if(p==null||!wants(l,r,p)){p=next(l,r,in,a);if(p!=null)go(l,r,a,p,false);else back(r);return;}
            if(a.distanceToSqr(p)<NEAR*NEAR||leg>=LEG_LONGEST){tell(l,r,a,p);return;}
            walk(a,toward(a,p));
            return;
        }
        if(r.bed==TOLD){
            if(leg<STAYS)return;
            var p=next(l,r,in,a);if(p!=null)go(l,r,a,p,false);else back(r);
            return;
        }
        // Back to the floor in front of her chairs, and down across them.
        var home=LowryPeople.front(UntilEvening.state(r),LowryPeople.ODILE);
        if(home==null||leg>=LEG_LONGEST||walk(a,world(b,home))){r.bed=DOWN;down(l,r);}
    }

    /** The reader with this id among those in the copy, or null. */
    private static @Nullable ServerPlayer reader(List<ServerPlayer> in,@Nullable UUID id){
        if(id!=null)for(var p:in)if(p.getUUID().equals(id))return p;
        return null;
    }
    /** Whether a reader is one to tell: committed, in the waiting room, up, not on watch, and not told yet this stay. */
    private static boolean wants(ServerLevel l,UntilEvening.Run r,ServerPlayer p){
        if(!p.isAlive()||p.isSpectator()||p.isSleeping()||!r.committed.contains(p.getUUID())||r.watchers.contains(p.getUUID()))return false;
        if(!LowrySite.WAITING_ROOM.move(Vec3.atLowerCornerOf(r.base)).contains(p.position()))return false;
        return !LiteraryVignettes.personal(LabyrinthData.get(l.getServer()),p.getUUID(),UntilEvening.PLACE).getBoolean("ToldSleep");
    }
    /** The nearest reader to her who is one to tell, or null. */
    private static @Nullable ServerPlayer next(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in,LiteraryActor a){
        ServerPlayer best=null;double d=Double.MAX_VALUE;
        for(var p:in){if(!wants(l,r,p))continue;double e=p.distanceToSqr(a);if(e<d){d=e;best=p;}}
        return best;
    }
    /** She sets off for a reader; from lying down, she first stands on the floor in front of her chairs. */
    private static void go(ServerLevel l,UntilEvening.Run r,LiteraryActor a,ServerPlayer p,boolean up){
        if(up){
            var home=LowryPeople.front(UntilEvening.state(r),LowryPeople.ODILE);
            if(home!=null){var at=world(r.base,home);LowryPeople.pose(l,r.base,LowryPeople.ODILE,at,yaw(at,p.position()),LowryPeople.STAND);}
        }
        r.bed=GOING;r.bedFor=p.getUUID();r.bedAt=r.now;
    }
    private static void back(UntilEvening.Run r){r.bed=BACK;r.bedFor=null;r.bedAt=r.now;}
    /** She tells a reader to lie down, turned to them, and it is kept that she has. */
    private static void tell(ServerLevel l,UntilEvening.Run r,LiteraryActor a,ServerPlayer p){
        float yaw=yaw(a.position(),p.position());a.setYRot(yaw);a.setYBodyRot(yaw);a.setYHeadRot(yaw);LowryPeople.hold(a,LowryPeople.STAND);
        var line=LowryTexts.ODILE_SLEEP;a.sayTo(p,LowryTexts.NAMES[LowryPeople.ODILE],line);a.speaks(line);
        var d=LabyrinthData.get(l.getServer());var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        own.putBoolean("ToldSleep",true);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        r.bed=TOLD;r.bedAt=r.now;
    }
    /** Laid down at once where she sleeps. */
    private static void down(ServerLevel l,UntilEvening.Run r){
        var spot=LowryPeople.spot(UntilEvening.state(r),LowryPeople.ODILE);
        if(spot!=null)LowryPeople.pose(l,r.base,LowryPeople.ODILE,world(r.base,spot.at()),spot.yaw(),spot.gesture());
    }
    /** A step of her walk, on her feet; true on arrival. */
    private static boolean walk(LiteraryActor a,Vec3 to){a.setNoGravity(false);LowryPeople.hold(a,LowryPeople.STAND);return SceneFootpaths.walk(a,to,LowryPeople.PACE);}
    /** Where she stops to speak to a reader: short of them, on the line from her to them. */
    private static Vec3 toward(LiteraryActor a,ServerPlayer p){
        var d=new Vec3(p.getX()-a.getX(),0,p.getZ()-a.getZ());double length=d.length();
        return length<1e-3?a.position():new Vec3(p.getX(),a.getY(),p.getZ()).subtract(d.scale((NEAR-.5)/length));
    }
    private static float yaw(Vec3 from,Vec3 to){return (float)Math.toDegrees(Math.atan2(-(to.x-from.x),to.z-from.z));}
    private static Vec3 world(BlockPos base,Vec3 local){return local.add(base.getX(),base.getY(),base.getZ());}
}
