package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.*;

/** Bounded foot routes around the actual set's collision, for the original scripted bodies. */
public final class SceneFootpaths {
    private SceneFootpaths(){}
    private static final Map<LivingEntity,Route> ROUTES=new WeakHashMap<>();
    private static final class Route {final Vec3 goal;List<Vec3> points=List.of();boolean over;int next;long retry;Route(Vec3 goal){this.goal=goal;}}
    /** Whoever is getting up from a seat, and the spot beside it they are on their way to. */
    private static final Map<LivingEntity,Vec3> RISING=new WeakHashMap<>();
    /**
     * Whoever is on their way into a seat, and the spot beside it they go by; whether they are sitting down from there, or found no way to it.
     * Also whoever is sent to a spot over a seat's edge, and has arrived beside it.
     */
    private static final Map<LivingEntity,Sitting> SITTING=new WeakHashMap<>();
    private static final class Sitting {final Vec3 seat,by;final boolean edge;boolean down,given;Sitting(Vec3 seat,Vec3 by,boolean edge){this.seat=seat;this.by=by;this.edge=edge;}}
    /** How far up something is no longer a sill to be stepped over in passing: a carpet, a mat or a plate on the floor is less, the lowest seat is more, even from a carpet. */
    private static final double LOW=.2;
    /** Whether a search has turned back from a seat: only then is there anything to be gained by one that goes over them. */
    private static boolean refused;
    /** How long a body that has found no way on waits before it searches again. */
    static final int RETRY=20;
    private record Node(int x,int z,double y,double cost,double score,Node previous){}
    private static long key(int x,int z){return (long)x<<32|(z&0xffffffffL);}
    public static void face(LivingEntity body,Vec3 target,float limit){
        var d=target.subtract(body.position());if(d.horizontalDistanceSqr()<.0001)return;float wanted=(float)Math.toDegrees(Math.atan2(-d.x,d.z));float yaw=net.minecraft.util.Mth.approachDegrees(body.getYRot(),wanted,limit);body.setYRot(yaw);body.setYHeadRot(yaw);body.yBodyRot=yaw;
    }
    private static boolean loaded(LivingEntity body,Vec3 at){var p=BlockPos.containing(at);return Chunks.column(body.level(),p)&&(!(body.level() instanceof ServerLevel l)||l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(p.getX()>>4,p.getZ()>>4)));}
    private static AABB box(LivingEntity body,double x,double y,double z){double half=body.getBbWidth()*.5+.001;return new AABB(x-half,y+.002,z-half,x+half,y+body.getBbHeight(),z+half);}
    /** Real support can rise over the fallen rail or carpet; an open ditch is never a floor, and (0.4.841) neither is a seat, but for whoever has no way round it. */
    private static Vec3 feet(LivingEntity body,double x,double y,double z){return feet(body,x,y,z,false);}
    private static Vec3 feet(LivingEntity body,double x,double y,double z,boolean over){
        var at=new Vec3(x,y,z);if(!loaded(body,at))return null;
        double top=Double.NEGATIVE_INFINITY;
        for(var shape:body.level().getBlockCollisions(body,new AABB(x-body.getBbWidth()/2,y-.65,z-body.getBbWidth()/2,x+body.getBbWidth()/2,y+.61,z+body.getBbWidth()/2)))
            for(var part:shape.toAabbs())if(part.maxY<=y+.601&&part.maxY>=y-.651)top=Math.max(top,part.maxY);
        if(!over&&top>y+LOW&&onSeat(body,x,top,z)){refused=true;return null;}
        if(!Double.isFinite(top)||body.level().getBlockCollisions(body,box(body,x,top,z)).iterator().hasNext())return null;
        return new Vec3(x,top,z);
    }
    /** Whether what carries a body at this height is somebody's seat. */
    private static boolean onSeat(LivingEntity body,double x,double top,double z){
        double half=body.getBbWidth()/2;
        for(var at:BlockPos.betweenClosed(BlockPos.containing(x-half,top-.05,z-half),BlockPos.containing(x+half,top-.05,z+half)))if(ActorSeat.is(body.level().getBlockState(at)))return true;
        return false;
    }
    /** Whether there is a floor under the body where it is now, and not a seat or nothing at all. */
    private static boolean carried(LivingEntity body){
        var b=body.getBoundingBox();
        for(var part:body.level().getBlockCollisions(body,new AABB(b.minX,b.minY-.06,b.minZ,b.maxX,b.minY-.001,b.maxZ)))if(!ActorSeat.is(body.level().getBlockState(BlockPos.containing(part.bounds().getCenter()))))return true;
        return false;
    }
    /** What it is worth to leave a seat by its front, half to the side, to a side, half to the back, and over the back. */
    private static final double[] BY={0,.3,.5,1.5,3};
    /**
     * 0.4.841: the spot beside a seat, or beside whatever else somebody at {@code from} is in the midst of, that they get up to and sit down from:
     * before it, at the floor's height, or to a side where a table stands close before it; behind it only where there is nothing else. Whoever
     * sits is inside the seat's own shape, and was moved straight toward where they were going, up onto the seat and over its back, still in
     * the pose of somebody sitting. {@code null} for a body in no such thing.
     */
    private static @Nullable Vec3 beside(LivingEntity body,Vec3 from,Vec3 toward){
        var l=body.level();var cell=BlockPos.containing(from);var seat=l.getBlockState(cell);var shape=seat.getCollisionShape(l,cell);
        if(shape.isEmpty()||seat.getBlock() instanceof DoorBlock||cell.getY()+shape.max(Direction.Axis.Y)<from.y+LOW)return null;
        var held=inside(body,from.x,from.y,from.z);if(!held.contains(cell))return null;
        double front=front(body,from);Vec3 best=null;double least=Double.POSITIVE_INFINITY;
        for(int turn=0;turn<BY.length;turn++)for(int side=-1;side<=1;side+=2){
            if(side>0&&turn%4==0)continue;
            double way=Math.toRadians(front+turn*45*side);double dx=-Math.sin(way),dz=Math.cos(way);
            for(double far=.3;far<=1.5;far+=.1){
                double x=from.x+dx*far,z=from.z+dz*far;
                if(!held.containsAll(inside(body,x,from.y,z)))break;var to=feet(body,x,from.y,z);if(to==null||to.y>from.y+.1)continue;
                double cost=BY[turn]+far+to.subtract(toward).horizontalDistance()*.25;if(cost<least){least=cost;best=to;}break;
            }
        }
        return best;
    }
    /** The blocks a body standing there would be inside of; what lies on the floor, a carpet or a sill, is not one of them. */
    private static Set<BlockPos> inside(LivingEntity body,double x,double y,double z){
        var out=new HashSet<BlockPos>();for(var part:body.level().getBlockCollisions(body,box(body,x,y,z)))if(part.max(Direction.Axis.Y)>y+LOW)out.add(BlockPos.containing(part.bounds().getCenter()));
        return out;
    }
    /**
     * The spot on the floor nearest to one over the edge of a seat, or up on it: nobody climbs on a seat to stand there, and whoever is sent
     * there has arrived when they are beside it. (June, led by the hand past a window seat the reader had stepped up on, stopped half a
     * block short of it and waited there for good.) {@code null} for any other spot, and for one in the midst of a seat.
     */
    private static @Nullable Vec3 edge(LivingEntity body,Vec3 at){
        var own=feet(body,at.x,at.y,at.z,true);if(own!=null&&!onSeat(body,own.x,own.y,own.z))return null;
        var l=body.level();double half=body.getBbWidth()/2;BlockPos seat=null;
        for(var cell:BlockPos.betweenClosed(BlockPos.containing(at.x-half,at.y-1.3,at.z-half),BlockPos.containing(at.x+half,at.y+.1,at.z+half)))
            if((seat==null||cell.getY()>seat.getY())&&ActorSeat.is(l.getBlockState(cell)))seat=cell.immutable();
        if(seat==null)return null;double floor=seat.getY();
        if(at.y<floor+LOW&&ActorSeat.is(l.getBlockState(BlockPos.containing(at))))return null;
        var held=inside(body,at.x,floor,at.z);Vec3 best=null;double least=Double.POSITIVE_INFINITY;
        for(int turn=0;turn<16;turn++){
            double dx=Math.cos(turn*Math.PI/8),dz=Math.sin(turn*Math.PI/8);
            for(double far=.1;far<=1;far+=.1){
                double x=at.x+dx*far,z=at.z+dz*far;
                if(!held.containsAll(inside(body,x,floor,z)))break;var to=feet(body,x,floor,z);if(to==null||to.y>floor+.1)continue;
                double cost=far+to.subtract(body.position()).horizontalDistance()*.05;if(cost<least){least=cost;best=to;}break;
            }
        }
        return best;
    }
    /** Which way the seat there faces; a seat that turns with whoever sits in it, and anything else, the way they are turned. */
    private static float front(LivingEntity body,Vec3 at){
        var s=body.level().getBlockState(BlockPos.containing(at));return ActorSeat.is(s)&&s.hasProperty(HorizontalDirectionalBlock.FACING)?s.getValue(HorizontalDirectionalBlock.FACING).toYRot():body.getYRot();
    }
    /** Off a seat, or down into it, turned the way it faces. */
    private static void slide(LivingEntity body,Vec3 to,double speed,float front,float turn){
        var d=to.subtract(body.position());double length=d.horizontalDistance(),part=length<.001?0:Math.min(1,Math.max(speed,.08)/length);
        body.setPos(body.getX()+d.x*part,body.getY()+net.minecraft.util.Mth.clamp(d.y,-.25,.25),body.getZ()+d.z*part);
        float yaw=net.minecraft.util.Mth.approachDegrees(body.getYRot(),front,turn);body.setYRot(yaw);body.setYHeadRot(yaw);body.setYBodyRot(yaw);body.setOnGround(true);
        body.walkAnimation.update((float)(length*part)*4,.4F);body.setDeltaMovement(Vec3.ZERO);
    }
    private static boolean clear(LivingEntity body,Vec3 from,Vec3 to,boolean over){
        int samples=Math.max(1,(int)Math.ceil(from.subtract(to).horizontalDistance()/.3));if(samples>160)return false;
        double y=from.y;
        for(int i=1;i<=samples;i++){double t=(double)i/samples;var p=feet(body,net.minecraft.util.Mth.lerp(t,from.x,to.x),y,net.minecraft.util.Mth.lerp(t,from.z,to.z),over);if(p==null)return false;y=p.y;}
        return true;
    }
    /** The way there, or as near to it as there is one; whether it goes all the way. */
    private static boolean find(LivingEntity body,Route route,boolean over){
        var goal=route.goal;boolean there=false;var start=body.position();int sx=(int)Math.round(start.x*2),sz=(int)Math.round(start.z*2);
        var queue=new PriorityQueue<Node>(Comparator.comparingDouble(Node::score));var costs=new HashMap<Long,Double>();
        var first=new Node(sx,sz,start.y,0,start.subtract(goal).horizontalDistance(),null);queue.add(first);costs.put(key(sx,sz),0D);Node best=first;
        for(int count=0;!queue.isEmpty()&&count<1800;count++){
            var n=queue.remove();if(n.cost>costs.getOrDefault(key(n.x,n.z),Double.POSITIVE_INFINITY)+.001)continue;
            double remaining=Math.hypot(n.x*.5-goal.x,n.z*.5-goal.z);if(remaining<Math.hypot(best.x*.5-goal.x,best.z*.5-goal.z))best=n;
            if(remaining<.55&&clear(body,new Vec3(n.x*.5,n.y,n.z*.5),goal,over)){best=n;there=true;break;}
            for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
                if(dx==0&&dz==0)continue;int x=n.x+dx,z=n.z+dz;if(Math.abs(x-sx)>48||Math.abs(z-sz)>48)continue;
                var p=feet(body,x*.5,n.y,z*.5,over);if(p==null||!clear(body,new Vec3(n.x*.5,n.y,n.z*.5),p,over))continue;
                double cost=n.cost+Math.hypot(dx,dz)*.5+Math.abs(p.y-n.y)*.5;long k=key(x,z);if(cost>=costs.getOrDefault(k,Double.POSITIVE_INFINITY))continue;
                costs.put(k,cost);queue.add(new Node(x,z,p.y,cost,cost+Math.hypot(p.x-goal.x,p.z-goal.z),n));
            }
        }
        var points=new ArrayList<Vec3>();for(var n=best;n.previous!=null;n=n.previous)points.add(new Vec3(n.x*.5,n.y,n.z*.5));Collections.reverse(points);route.points=points;route.over=over;return there;
    }
    public static boolean step(LivingEntity body,Vec3 target,double speed){
        return advance(body,target,speed,24,false);
    }
    public static boolean walk(LivingEntity body,Vec3 target,double speed){return advance(body,target,speed,10,true);}
    private static boolean advance(LivingEntity body,Vec3 target,double speed,float turn,boolean faceFirst){
        if(!loaded(body,target))return false;var before=body.position();var delta=target.subtract(before);
        if(delta.horizontalDistanceSqr()<.025&&Math.abs(delta.y)<.7){ROUTES.remove(body);SITTING.remove(body);return true;}
        // Into a seat by the spot beside it, and down from there.
        var sits=SITTING.get(body);if(sits!=null&&!sits.seat.equals(target)){SITTING.remove(body);sits=null;}
        if(sits==null&&!BlockPos.containing(target).equals(body.blockPosition())&&ActorSeat.is(body.level().getBlockState(BlockPos.containing(target)))){var by=beside(body,target,before);if(by!=null)SITTING.put(body,sits=new Sitting(target,by,false));}
        if(sits==null){var by=edge(body,target);if(by!=null)SITTING.put(body,sits=new Sitting(target,by,true));}
        if(sits!=null&&sits.edge&&!sits.given){
            target=sits.by;if(before.distanceToSqr(target)<.035){ROUTES.remove(body);return true;}
        }else if(sits!=null&&!sits.given){
            if(before.distanceToSqr(sits.by)<.035)sits.down=true;
            if(sits.down){ROUTES.remove(body);slide(body,target,speed,front(body,target),turn);return false;}
            target=sits.by;
        }
        Vec3 next=target;
        // Some authored seated originals begin inside their stool's collision.
        // Native motion can step out of that existing overlap; the planner only
        // accepts clear supported cells once the original body has stood up.
        boolean embedded=body.level().getBlockCollisions(body,body.getBoundingBox().deflate(.002)).iterator().hasNext();
        // Out of a seat by the spot beside it, and on from there.
        var off=RISING.get(body);if(off!=null&&(!embedded||off.distanceToSqr(before)>3)){RISING.remove(body);off=null;}
        if(off==null&&embedded&&!BlockPos.containing(target).equals(body.blockPosition())&&(off=beside(body,before,target))!=null)RISING.put(body,off);
        if(off!=null){ROUTES.remove(body);slide(body,off,speed,front(body,before),turn);return false;}
        boolean over=sits!=null&&sits.given;
        if(!embedded&&!clear(body,before,target,over)){
            var route=ROUTES.get(body);
            if(route==null||route.goal.subtract(target).horizontalDistanceSqr()>.56||route.next>=route.points.size()){
                // 0.4.674: a search that found no way on, or a route walked to its end or stuck, is not searched again for a second. The set
                // does not change from one tick to the next, and one body searching every tick for a place it could not reach (Fallow's
                // cellar steps, a block down) cost the server most of every tick.
                long now=body.level().getGameTime();
                if(route!=null&&(route.points.isEmpty()||route.next>=route.points.size())){
                    // No way to the spot beside a seat: to the seat, or over its edge, however they can, as before.
                    if(sits!=null&&!sits.given&&route.goal.equals(target)){sits.given=true;ROUTES.remove(body);return false;}
                    if(now<route.retry)return false;
                }
                // Over a seat only where there is no way round, and one stood in it.
                route=new Route(target);refused=false;if(!find(body,route,over)&&!over&&refused)find(body,route,true);route.retry=now+RETRY;ROUTES.put(body,route);
            }
            if(route.next>=route.points.size())return false;next=route.points.get(route.next);over=route.over;if(before.distanceToSqr(next)<.035){route.next++;return false;}
        }else ROUTES.remove(body);
        var floor=feet(body,next.x,before.y,next.z,over);if(floor!=null)next=new Vec3(next.x,floor.y,next.z);
        var d=next.subtract(before);double length=d.horizontalDistance();face(body,next,turn);
        if(faceFirst&&length>.01&&Math.abs(net.minecraft.util.Mth.wrapDegrees((float)Math.toDegrees(Math.atan2(-d.x,d.z))-body.getYRot()))>35){body.setDeltaMovement(Vec3.ZERO);return false;}
        body.setOnGround(true);double dy=net.minecraft.util.Mth.clamp(d.y,-.25,.25);
        if(dy>0)body.move(MoverType.SELF,new Vec3(0,dy,0));
        var across=new Vec3(length>.001?d.x*Math.min(speed,length)/length:0,0,length>.001?d.z*Math.min(speed,length)/length:0);var level=body.position();var beside=body.getBoundingBox();
        body.move(MoverType.SELF,across.add(0,dy<=0?dy:0,0));
        // Whoever brushes the corner of a seat is not lifted onto it, or over it into the air: they go past beside it.
        if(!over&&!embedded&&body.getY()>level.y+LOW&&!carried(body))body.setPos(level.add(Entity.collideBoundingBox(body,across,beside,body.level(),List.of())));
        if(body.position().distanceToSqr(before)<.00001){var stuck=ROUTES.get(body);if(stuck!=null)stuck.next=stuck.points.size();}
        body.walkAnimation.update((float)body.position().subtract(before).horizontalDistance()*4,.4F);body.setDeltaMovement(Vec3.ZERO);
        return (sits==null||sits.given||sits.edge)&&body.position().subtract(target).horizontalDistanceSqr()<.025&&Math.abs(body.getY()-target.y)<.7;
    }
}
