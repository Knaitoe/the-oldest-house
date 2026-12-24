package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;

/**
 * Small, loaded-only swimming routes for the original Tess. No warps, chunk loads or wall crossings. 0.4.560: the scene decides
 * where she goes every five ticks, as before, but she moves every tick ({@link #tick}), a fifth of the way each time, so she
 * swims and walks rather than jumping along in steps.
 */
public final class LakeHouseSwimNavigation {
    private record Route(Vec3 goal,ArrayDeque<Vec3> points){}
    /** Where the scene last sent her, how far a tick, and until when the order stands. */
    private record Goal(Vec3 at,double perTick,long until){}
    private static final Map<LiteraryActor,Goal> GOALS=new WeakHashMap<>();
    private record Node(BlockPos cell,double cost,double score){}
    private static final Map<LiteraryActor,Route> ROUTES=new WeakHashMap<>();
    private LakeHouseSwimNavigation(){}
    private static boolean loaded(ServerLevel l,BlockPos at){return Chunks.column(l,at)&&l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(at.getX()>>4,at.getZ()>>4));}
    private static Vec3 centre(BlockPos cell){return new Vec3(cell.getX()+.5,cell.getY()+.15,cell.getZ()+.5);}
    private static boolean clear(LiteraryActor a,Vec3 at){
        var l=(ServerLevel)a.level();var box=a.getBoundingBox().move(at.subtract(a.position()));
        if(!loaded(l,BlockPos.containing(box.minX,box.minY,box.minZ))||!loaded(l,BlockPos.containing(box.maxX,box.maxY,box.maxZ)))return false;
        return l.noCollision(a,box);
    }
    private static boolean stepClear(LiteraryActor a,Vec3 delta){
        var l=(ServerLevel)a.level();var box=a.getBoundingBox().expandTowards(delta);
        return loaded(l,BlockPos.containing(box.minX,box.minY,box.minZ))&&loaded(l,BlockPos.containing(box.maxX,box.maxY,box.maxZ))&&l.noCollision(a,box);
    }
    private static Route search(LiteraryActor a,Vec3 goal){
        var start=a.blockPosition();var target=BlockPos.containing(goal);var open=new PriorityQueue<Node>(Comparator.comparingDouble(Node::score));
        var cost=new HashMap<BlockPos,Double>();var parent=new HashMap<BlockPos,BlockPos>();cost.put(start,0D);open.add(new Node(start,0,start.distManhattan(target)));
        BlockPos best=start;double nearest=start.distSqr(target);int visited=0;
        while(!open.isEmpty()&&visited++<512){
            var node=open.remove();if(node.cost()>cost.getOrDefault(node.cell(),Double.MAX_VALUE))continue;
            double distance=node.cell().distSqr(target);if(distance<nearest){best=node.cell();nearest=distance;}if(distance<=1){best=node.cell();break;}
            for(var side:Direction.values()){
                var next=node.cell().relative(side);if(next.distManhattan(start)>48||!clear(a,centre(next)))continue;
                double g=node.cost()+1;if(g>=cost.getOrDefault(next,Double.MAX_VALUE))continue;
                cost.put(next,g);parent.put(next,node.cell());open.add(new Node(next,g,g+next.distManhattan(target)));
            }
        }
        var points=new ArrayDeque<Vec3>();for(var cell=best;!cell.equals(start)&&parent.containsKey(cell);cell=parent.get(cell))points.addFirst(centre(cell));
        return new Route(goal,points);
    }
    public static void forget(LiteraryActor a){ROUTES.remove(a);GOALS.remove(a);}
    /**
     * 0.4.830: sends her a way whose turns are known ({@link LakeHouseWays}), at most {@code maximum} blocks every five ticks. Given again every five
     * ticks, from where she has got to.
     */
    static void along(LiteraryActor a,java.util.List<Vec3> turns,double maximum){
        ROUTES.put(a,new Route(turns.getLast(),new ArrayDeque<>(turns)));move(a,turns.getLast(),maximum);
    }
    /** Sends her toward a point, at most {@code maximum} blocks every five ticks; she covers it a tick at a time ({@link #tick}). */
    public static void move(LiteraryActor a,Vec3 goal,double maximum){GOALS.put(a,new Goal(goal,maximum/5,a.level().getGameTime()+6));}
    /** Whether she has somewhere to be and is not there yet. */
    public static boolean moving(LiteraryActor a){var g=GOALS.get(a);return g!=null&&g.at().distanceToSqr(a.position())>.01;}
    /** Every tick, on the server: a fifth of the last order's way. An order the scene stopped giving lapses. */
    public static void tick(LiteraryActor a){
        var g=GOALS.get(a);if(g==null)return;
        if(a.level().getGameTime()>g.until()||a.isPassenger()){GOALS.remove(a);a.setDeltaMovement(Vec3.ZERO);return;}
        step(a,g.at(),g.perTick());
    }
    /**
     * 0.4.830: as much of the way to a point as can be swum this tick: straight for it, or, where that is refused and she may slide, the level
     * part of it, the upright part, or one side of it. Straight for a cell below and ahead of her, her heel is still over the edge she is
     * leaving: the slab on the roof's ridge, the slates at the eaves. She hung there, with her way down already found.
     */
    private static @Nullable Vec3 part(LiteraryActor a,Vec3 delta,double maximum,boolean slide){
        double length=delta.length();if(length<.01)return null;
        var whole=delta.scale(Math.min(maximum,length)/length);if(stepClear(a,whole))return whole;
        if(!slide)return null;
        for(var part:new Vec3[]{new Vec3(delta.x,0,delta.z),new Vec3(0,delta.y,0),new Vec3(delta.x,0,0),new Vec3(0,0,delta.z)}){
            double l=part.length();if(l<.02)continue;
            var step=part.scale(Math.min(maximum,l)/l);if(stepClear(a,step))return step;
        }
        return null;
    }
    private static void step(LiteraryActor a,Vec3 goal,double maximum){
        var route=ROUTES.get(a);if(route!=null&&route.goal().distanceToSqr(goal)>4){ROUTES.remove(a);route=null;}
        if(route!=null){while(!route.points().isEmpty()&&route.points().getFirst().distanceToSqr(a.position())<.08)route.points().removeFirst();if(route.points().isEmpty()){ROUTES.remove(a);route=null;}}
        var aim=route==null?goal:route.points().getFirst();var delta=aim.subtract(a.position());double length=delta.length();if(length<.05){a.setDeltaMovement(Vec3.ZERO);return;}
        var step=part(a,delta,maximum,route!=null);
        if(step==null){
            // A search is bounded and retry-pacing follows actual actor ticks, never a timeout teleport; until the next she slides along what is in her way.
            long now=a.level().getGameTime();
            if(now-a.getPersistentData().getLong("LakeRouteSearch")>=20){
                a.getPersistentData().putLong("LakeRouteSearch",now);route=search(a,goal);ROUTES.put(a,route);if(route.points().isEmpty())return;
                delta=route.points().getFirst().subtract(a.position());
            }
            step=part(a,delta,maximum,true);if(step==null)return;
        }
        a.move(MoverType.SELF,step);a.setDeltaMovement(Vec3.ZERO);
        if(delta.horizontalDistanceSqr()>.002){float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));a.setYRot(Mth.rotateIfNecessary(a.getYRot(),yaw,12));a.setYHeadRot(a.getYRot());a.yBodyRot=a.getYRot();}
        float pitch=a.phase()==2||a.phase()==6?(float)-Math.toDegrees(Math.atan2(delta.y,Math.max(.01,delta.horizontalDistance()))):0;
        a.setXRot(Mth.lerp(.35F,a.getXRot(),Mth.clamp(pitch,-70,70)));
    }
}
