package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.792, Until Evening, the bus and the first night (docs/superpowers/plans/2026-12-07-until-evening-the-bus-and-the-first-night.md):
 * Lonnie, drunk, loud and in people's way, put off the coach at the kiosk. Nothing more than that (the proposal: nothing sexual is in the
 * vignette at all).
 * <ul>
 * <li>On the road to the kiosk he sits in the back row. {@link #UP_AT} ticks in he gets up and goes up the aisle, and sits by a reader
 * sitting alone (talking at them, LowryBusTalk), or with none, across the aisle from Odile, at her. {@link #TO_BOY} ticks in he is up
 * again, standing over Mrs. Tran and the boy, reaching; Mrs. Tran tells him no, and Benny stands up in the aisle.</li>
 * <li>At the kiosk, once the door is open and {@link #DRIVER_AT} ticks have gone, the driver gets up, walks back to him and tells him
 * this is his stop, and walks him up the aisle and out of the front door to the lot. Benny sits back down. From the lot he shouts at the
 * coach until it goes. The door does not shut with him aboard; one held up longer than {@link #LONGEST} is simply off.</li>
 * <li>On the road to Lowry he is nowhere.</li>
 * </ul>
 */
public final class LowryLonnie {
    private LowryLonnie(){}
    /** Where he is: the back row, sat up the coach, over the boy, the driver come for him, walked out, on the lot. */
    public static final int BACK=0,UP=1,BOY=2,DRIVER=3,OUT=4,OFF=5;
    /** Ticks into the road when he goes up the aisle, and when he is up over the boy; into the stop when the driver gets up. */
    public static final int UP_AT=500,TO_BOY=1300,DRIVER_AT=120;
    /** The longest a walk of his or the driver's is given before it is simply done; between his lines at Odile; between his shouts. */
    static final int LONGEST=400,AT_ODILE_EVERY=240,SHOUT_EVERY=100;
    /** From the coach's origin: his back-row seat; across the aisle from Odile; where he stands over the boy, and Benny stands up. */
    private static final int[] BACK_SEAT={2,-13},BY_ODILE={-1,-6};
    private static final Vec3 OVER=new Vec3(.5,0,-9.5),BENNY_UP=new Vec3(.5,0,-7.5),DRIVER_STOP=new Vec3(.5,0,-10.5),WHEEL=new Vec3(-1.5,0,-14.5),
        LOT=new Vec3(5.5,-1,-9.5);
    /** The driver's way back to him from the wheel, and up to the front out of the way; his way out of the door to the lot. */
    private static final Vec3[] DRIVER_IN={new Vec3(-.5,0,-14.5),new Vec3(.5,0,-13.5),DRIVER_STOP},DRIVER_ASIDE={new Vec3(.5,0,-14.5),new Vec3(-.5,0,-14.5)},
        WAY_OUT={new Vec3(.5,0,-13.5),new Vec3(2.5,-.5,-13.5),new Vec3(3.5,-.5,-13.5),new Vec3(4.5,-1,-13.5),LOT};

    static int stage(int lonnie){return lonnie&15;}
    /** For tests: his stage set, as if he had come to it (OFF: put off already, and nowhere). */
    public static void stage(BlockPos b,int stage){var r=UntilEvening.run(b);if(r!=null&&stage>=BACK&&stage<=OFF)stage(r,stage);}
    /** The seat he took up the coach, (x, z) from the coach's origin. */
    static int[] seat(int lonnie){return new int[]{(lonnie>>>4&15)-2,-(lonnie>>>8&15)};}
    private static int pack(int stage,int[] seat){return stage|(seat[0]+2)<<4|(-seat[1])<<8;}
    private static void stage(UntilEvening.Run r,int stage){r.lonnie=r.lonnie&~15|stage;r.lonnieAt=r.now;r.lonnieStep=0;}
    private static boolean riding(LowryRide.Leg leg){return leg==LowryRide.Leg.TO_KIOSK||leg==LowryRide.Leg.AT_KIOSK;}
    /** Whether he is aboard the coach, in this state. */
    static boolean aboard(LowryPeople.State s){return !s.off()&&riding(s.leg())&&stage(s.lonnie())<OFF;}
    /** Whether he is up out of the back row on the road, making trouble: the driver has seen him then, and says so. */
    static boolean troubling(LowryPeople.State s){int stage=stage(s.lonnie());return !s.off()&&s.leg()==LowryRide.Leg.TO_KIOSK&&(stage==UP||stage==BOY);}

    private static Vec3 at(BlockPos coach,Vec3 local){return local.add(coach.getX(),coach.getY(),coach.getZ());}
    private static Vec3 seatAt(BlockPos coach,int[] seat){return Vec3.atBottomCenterOf(coach.offset(seat[0],0,seat[1]));}
    /** Where he is in this state: on the ride to the kiosk and at it, by his stage; nowhere after. */
    static @Nullable LowryPeople.Spot spot(LowryPeople.State s){
        if(s.off()||!riding(s.leg()))return null;
        var coach=UntilEvening.origin(s.leg().coach());int stage=stage(s.lonnie());
        if(s.leg()==LowryRide.Leg.AT_KIOSK&&stage<BOY)stage=BOY;
        float north=Direction.NORTH.toYRot();
        return switch(stage){
            case BACK->new LowryPeople.Spot(seatAt(coach,BACK_SEAT),north,LowryPeople.SIT);
            case UP->new LowryPeople.Spot(seatAt(coach,seat(s.lonnie())),north,LowryPeople.SIT);
            case BOY,DRIVER,OUT->new LowryPeople.Spot(at(coach,OVER),Direction.EAST.toYRot(),LowryPeople.REACH);
            default->new LowryPeople.Spot(at(coach,LOT),Direction.WEST.toYRot(),LowryPeople.STAND);
        };
    }
    /** Benny, up in the aisle while Lonnie is over the boy, or null. */
    static @Nullable LowryPeople.Spot benny(LowryPeople.State s){
        if(s.off()||!riding(s.leg()))return null;
        int stage=stage(s.lonnie());if(s.leg()==LowryRide.Leg.AT_KIOSK&&stage<BOY)stage=BOY;
        return stage==BOY?new LowryPeople.Spot(at(UntilEvening.origin(s.leg().coach()),BENNY_UP),Direction.SOUTH.toYRot(),LowryPeople.STAND):null;
    }
    /** Whether he, the driver or Benny is being moved by this scene, and is not to be set back in place by LowryPeople.ensure. */
    static boolean busy(UntilEvening.Run r,int who){
        int stage=stage(r.lonnie);if(!riding(r.leg)||r.bayDown)return false;
        if(who==LowryPeople.LONNIE)return stage==UP&&r.lonnieStep>=0||stage==DRIVER||stage==OUT;
        return who==LowryPeople.DRIVER&&(stage==DRIVER||stage==OUT);
    }
    /** At the change of leg, before everyone is set in the next coach: at the kiosk he is over the boy, if he was not yet. */
    static void legChanged(UntilEvening.Run r){
        if(r.leg==LowryRide.Leg.AT_KIOSK&&stage(r.lonnie)<BOY){r.lonnie=r.lonnie&~15|BOY;r.lonnieAt=r.now;r.lonnieStep=0;}
    }

    private static void say(LiteraryActor a,int who,String line){say(a,who,line,SpeechRhythm.MAX);}
    private static void say(LiteraryActor a,int who,String line,int ticks){
        if(a!=null&&a.isAlive()){a.say(LowryTexts.NAMES[who],line);a.speaks(line,ticks);}
    }
    private static boolean walk(LiteraryActor a,BlockPos coach,Vec3 local){a.setNoGravity(false);LowryPeople.hold(a,LowryPeople.STAND);return SceneFootpaths.walk(a,at(coach,local),LowryPeople.PACE);}
    private static void set(ServerLevel l,UntilEvening.Run r,int who,Vec3 at,float yaw,int gesture){LowryPeople.pose(l,r.base,who,at,yaw,gesture);}
    /** Whether anyone (one of Lowry's, or a reader) sits in a coach seat. */
    private static boolean taken(ServerLevel l,UntilEvening.Run r,BlockPos seat,List<ServerPlayer> in){
        if(LowryBusTalk.in(l,r,seat)!=null)return true;
        for(var p:in)if(p.getVehicle() instanceof io.github.knaitoe.theoldesthouse.house.SeatEntity s&&s.support().equals(seat))return true;
        return false;
    }
    /** The seat he takes going up the coach: beside the first reader he finds sitting alone, else across the aisle from Odile. */
    private static int[] choose(ServerLevel l,UntilEvening.Run r,BlockPos coach,List<ServerPlayer> in){
        for(var p:in){
            if(!(p.getVehicle() instanceof io.github.knaitoe.theoldesthouse.house.SeatEntity s)||!LowryBlock.is(l.getBlockState(s.support()),LowryBlock.Kind.SEAT))continue;
            var pair=LowryBusTalk.pair(l,s.support());if(pair==null||taken(l,r,pair,in))continue;
            var local=pair.subtract(coach);if(local.getZ()==BACK_SEAT[1]&&local.getX()==BACK_SEAT[0])continue;
            return new int[]{local.getX(),local.getZ()};
        }
        return BY_ODILE;
    }

    /** One tick of him: up the aisle, over the boy, and put off at the kiosk. */
    static void tick(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        if(r.bayDown)return;
        var b=r.base;
        if(r.leg==LowryRide.Leg.TO_LOWRY){var a=LowryPeople.find(l,b,LowryPeople.LONNIE);if(a!=null)a.discard();return;}
        if(!riding(r.leg))return;
        var coach=b.offset(UntilEvening.origin(r.leg.coach()));int t=r.t(r.now);int stage=stage(r.lonnie);
        var lon=LowryPeople.find(l,b,LowryPeople.LONNIE);
        if(r.leg==LowryRide.Leg.TO_KIOSK){
            if(stage==BACK&&t>=UP_AT){
                r.lonnie=pack(UP,choose(l,r,coach,in));r.lonnieAt=r.now;r.lonnieStep=0;stage=UP;
                if(lon!=null)set(l,r,LowryPeople.LONNIE,at(coach,new Vec3(.5,0,BACK_SEAT[1]+.5)),Direction.NORTH.toYRot(),LowryPeople.STAND);
                UntilEvening.save(l,r);
            }
            if(stage==UP&&t<TO_BOY){
                var seat=seat(r.lonnie);
                if(r.lonnieStep>=0&&lon!=null){
                    // Up the aisle to the seat's row, then into it.
                    if(r.now-r.lonnieAt>LONGEST||walk(lon,coach,new Vec3(.5,0,seat[1]+.5))){r.lonnieStep=-1;r.lonnieAt=r.now;set(l,r,LowryPeople.LONNIE,seatAt(coach,seat),Direction.NORTH.toYRot(),LowryPeople.SIT);}
                }else if(lon!=null&&seat[0]==BY_ODILE[0]&&seat[1]==BY_ODILE[1]&&r.now>r.lonnieAt&&(r.now-r.lonnieAt)%AT_ODILE_EVERY==0){
                    // Nobody to sit by: at Odile across the aisle; after his third, she answers.
                    int n=(int)((r.now-r.lonnieAt)/AT_ODILE_EVERY)-1;
                    if(n<LowryTexts.LONNIE_ODILE.length)say(lon,LowryPeople.LONNIE,LowryTexts.LONNIE_ODILE[n]);
                    if(n==2)say(LowryPeople.find(l,b,LowryPeople.ODILE),LowryPeople.ODILE,LowryTexts.ODILE_LONNIE);
                }
            }
            if(stage==UP&&t>=TO_BOY){
                stage(r,BOY);stage=BOY;
                set(l,r,LowryPeople.LONNIE,at(coach,OVER),Direction.EAST.toYRot(),LowryPeople.REACH);
                set(l,r,LowryPeople.BENNY,at(coach,BENNY_UP),Direction.SOUTH.toYRot(),LowryPeople.STAND);
                say(LowryPeople.find(l,b,LowryPeople.LONNIE),LowryPeople.LONNIE,LowryTexts.LONNIE_BOY[0],38);
                UntilEvening.save(l,r);
            }
            if(stage==BOY)over(l,r,b);
            return;
        }
        // At the kiosk.
        if(stage==BOY){
            over(l,r,b);
            if(t<DRIVER_AT||!r.kioskOpen)return;
            stage(r,DRIVER);stage=DRIVER;
            var s=UntilEvening.state(r);var home=LowryPeople.spot(s,LowryPeople.BENNY);
            if(home!=null)set(l,r,LowryPeople.BENNY,home.at().add(b.getX(),b.getY(),b.getZ()),home.yaw(),home.gesture());
            set(l,r,LowryPeople.DRIVER,at(coach,DRIVER_IN[0]),Direction.EAST.toYRot(),LowryPeople.STAND);
            UntilEvening.save(l,r);
        }
        var driver=LowryPeople.find(l,b,LowryPeople.DRIVER);
        if((stage==DRIVER||stage==OUT)&&r.now-r.lonnieAt>LONGEST){off(l,r,coach);return;}
        if(stage==DRIVER){
            if(driver==null||lon==null){off(l,r,coach);return;}
            if(r.lonnieStep<DRIVER_IN.length){if(walk(driver,coach,DRIVER_IN[r.lonnieStep]))r.lonnieStep++;if(r.lonnieStep<DRIVER_IN.length)return;r.lonnieAt=r.now;
                set(l,r,LowryPeople.DRIVER,at(coach,DRIVER_STOP),Direction.SOUTH.toYRot(),LowryPeople.STAND);
                set(l,r,LowryPeople.LONNIE,at(coach,OVER),Direction.NORTH.toYRot(),LowryPeople.STAND);
                say(driver,LowryPeople.DRIVER,LowryTexts.DRIVER_OFF,38);return;}
            long since=r.now-r.lonnieAt;
            if(since==40)say(lon,LowryPeople.LONNIE,LowryTexts.LONNIE_ARGUE,38);
            if(since==80)say(driver,LowryPeople.DRIVER,LowryTexts.DRIVER_GO);
            if(since>=100){stage(r,OUT);UntilEvening.save(l,r);}
            return;
        }
        if(stage==OUT){
            if(driver==null||lon==null){off(l,r,coach);return;}
            // The driver goes up ahead and stands aside at the front; he goes after, and out of the door to the lot.
            if(r.lonnieStep<DRIVER_ASIDE.length){if(walk(driver,coach,DRIVER_ASIDE[r.lonnieStep]))r.lonnieStep++;return;}
            int i=r.lonnieStep-DRIVER_ASIDE.length;
            if(i<WAY_OUT.length){if(walk(lon,coach,WAY_OUT[i]))r.lonnieStep++;if(r.lonnieStep-DRIVER_ASIDE.length<WAY_OUT.length)return;}
            off(l,r,coach);
            return;
        }
        if(stage==OFF&&lon!=null&&(r.now-r.lonnieAt)%SHOUT_EVERY==SHOUT_EVERY/2){
            int n=(int)((r.now-r.lonnieAt)/SHOUT_EVERY);say(lon,LowryPeople.LONNIE,LowryTexts.LONNIE_SHOUT[n%LowryTexts.LONNIE_SHOUT.length]);
        }
    }
    /** Over the boy: Mrs. Tran tells him no, he answers her, and Benny tells him to sit down. */
    private static void over(ServerLevel l,UntilEvening.Run r,BlockPos b){
        long since=r.now-r.lonnieAt;
        if(since==40)say(LowryPeople.find(l,b,LowryPeople.TRAN),LowryPeople.TRAN,LowryTexts.TRAN_LONNIE,48);
        if(since==90)say(LowryPeople.find(l,b,LowryPeople.LONNIE),LowryPeople.LONNIE,LowryTexts.LONNIE_BOY[1],48);
        if(since==140)say(LowryPeople.find(l,b,LowryPeople.BENNY),LowryPeople.BENNY,LowryTexts.BENNY_LONNIE);
    }
    /** Off: he on the lot, the driver back at his wheel. */
    private static void off(ServerLevel l,UntilEvening.Run r,BlockPos coach){
        stage(r,OFF);
        set(l,r,LowryPeople.LONNIE,at(coach,LOT),Direction.WEST.toYRot(),LowryPeople.STAND);
        set(l,r,LowryPeople.DRIVER,at(coach,WHEEL),Direction.NORTH.toYRot(),LowryPeople.DRIVE);
        UntilEvening.save(l,r);
    }
    /** Whether the kiosk's door may shut, as far as he goes: he is off the coach. */
    static boolean off(UntilEvening.Run r){return r.leg!=LowryRide.Leg.AT_KIOSK||stage(r.lonnie)>=OFF;}

    /** A hand on him: on and on, as to a reader beside him. */
    static void talk(ServerPlayer p,LiteraryActor a,CompoundTag own){
        int n=own.getInt("HeardLonnie");own.putInt("HeardLonnie",n+1);
        var line=LowryTexts.LONNIE_BESIDE[LowryBusTalk.index(n,LowryTexts.LONNIE_BESIDE.length)];
        a.sayTo(p,LowryTexts.NAMES[LowryPeople.LONNIE],line);a.speaks(line);
    }
    /** Saved with the stay; a walk under way when it was saved is over (he is off). */
    static void restore(UntilEvening.Run r,CompoundTag saved){
        r.lonnie=saved.getInt("Lonnie");int stage=stage(r.lonnie);
        if(stage==DRIVER||stage==OUT)r.lonnie=r.lonnie&~15|OFF;
        r.lonnieStep=stage==UP?-1:0;r.lonnieAt=r.now;
    }
}
