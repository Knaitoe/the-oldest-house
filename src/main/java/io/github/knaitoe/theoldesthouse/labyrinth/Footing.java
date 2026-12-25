package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * 0.4.832, on its own since 0.4.833: whoever falls off an edge of a copied home or into a hole in it can climb out again: up the lowest
 * wall there is, on planks where there is none to lean a ladder on. A hole no ladder will stand in is boarded over, and there is a rail
 * along whatever was laid beside a drop.
 */
final class Footing {
    /** A ladder: from its foot up to the block whoever climbs it steps out onto, on the side it faces. */
    private record Climb(BlockPos foot,int high,Direction facing,int cost){}
    private Footing(){}

    static boolean open(Ground l,BlockPos at){return l.getBlockState(at).getCollisionShape(l,at).isEmpty()&&l.getFluidState(at).isEmpty();}
    private static boolean fits(Ground l,BlockPos at,Set<BlockPos> kept){var s=l.getBlockState(at);return s.getCollisionShape(l,at).isEmpty()&&(s.getFluidState().isEmpty()||s.getFluidState().is(FluidTags.WATER))&&!l.holds(at)&&!kept.contains(at);}
    /**
     * One round: a ladder in every hole that somebody from {@code start} gets into and not out of, or boards over those that take none.
     * Nothing is put into the cells that have to be {@code kept} as they are, and nothing leans on them. False when there is no more to do.
     */
    static boolean round(Ground l,BoundingBox all,Set<BlockPos> kept,BlockPos... start){
        var ways=OnFoot.from(l,all,start);var back=ways.thereAndBack();if(back.size()==ways.reached().size())return false;
        var holes=holes(ways,back);var lost=new HashMap<BlockPos,Integer>();
        for(var spot:holes.keySet())if(ways.carried(spot)){var at=BlockPos.containing(spot.x(),spot.y()+.01,spot.z());lost.put(l.getBlockState(at).getCollisionShape(l,at).isEmpty()?at:at.above(),holes.get(spot));}
        var best=new TreeMap<Integer,Climb>();
        for(var rim:back)for(var facing:Direction.Plane.HORIZONTAL){var climb=climb(l,rim,facing,lost.keySet(),kept,all.minY());if(climb!=null)best.merge(lost.get(climb.foot),climb,(one,other)->other.cost<one.cost?other:one);}
        if(best.isEmpty())return cover(l,ways,back,kept);
        for(var climb:best.values())for(int i=0;i<climb.high;i++){
            var at=climb.foot.above(i);var wall=at.relative(climb.facing.getOpposite());
            if(!l.getBlockState(wall).isFaceSturdy(l,wall,climb.facing))l.put(wall,l.planks());
            l.put(at,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,climb.facing).setValue(LadderBlock.WATERLOGGED,!l.getFluidState(at).isEmpty()));
        }
        return true;
    }
    /** Which hole each of the spots without a way back lies in: one goes from the one to the other inside it. */
    private static Map<OnFoot.Spot,Integer> holes(OnFoot ways,Set<OnFoot.Spot> back){
        var beside=new HashMap<OnFoot.Spot,List<OnFoot.Spot>>();
        for(var spot:ways.reached())if(!back.contains(spot)){var list=beside.computeIfAbsent(spot,key->new ArrayList<>());for(var one:ways.before(spot))if(!back.contains(one)){list.add(one);beside.computeIfAbsent(one,key->new ArrayList<>()).add(spot);}}
        var hole=new LinkedHashMap<OnFoot.Spot,Integer>();int n=0;
        for(var first:ways.reached())if(!back.contains(first)&&!hole.containsKey(first)){
            int number=n++;var next=new ArrayDeque<>(List.of(first));hole.put(first,number);
            while(!next.isEmpty())for(var other:beside.get(next.poll()))if(hole.putIfAbsent(other,number)==null)next.add(other);
        }
        return hole;
    }
    /** Boards over every hole one would drop into from where one can still walk, level with its edge. */
    private static boolean cover(Ground l,OnFoot ways,Set<OnFoot.Spot> back,Set<BlockPos> kept){
        var holes=new LinkedHashSet<BlockPos>();
        for(var spot:ways.reached())if(!back.contains(spot))for(var edge:ways.before(spot))if(back.contains(edge)&&(edge.x()!=spot.x()||edge.z()!=spot.z())){
            var hole=BlockPos.containing(spot.x(),edge.y()-.99,spot.z());if(l.getBlockState(hole).getBlock() instanceof BedBlock||l.holds(hole))continue;
            if(!open(l,hole))hole=hole.above();if(open(l,hole)&&!kept.contains(hole)&&!l.holds(hole))holes.add(hole);
        }
        for(var hole:holes)l.put(hole,l.boards());
        return !holes.isEmpty();
    }
    private static @Nullable Climb climb(Ground l,OnFoot.Spot rim,Direction facing,Set<BlockPos> lost,Set<BlockPos> kept,int floor){
        int top=(int)Math.ceil(rim.y()-.02)-1;
        var edge=new BlockPos(rim.x(),top,rim.z());var side=edge.relative(facing);if(!open(l,side.above())||!open(l,side.above(2)))return null;
        int cost=0;
        for(int high=1;side.getY()-high+1>=floor;high++){
            var at=side.below(high-1);var wall=edge.below(high-1);var there=l.getBlockState(at);
            if(!fits(l,at,kept)&&!(there.is(Blocks.LADDER)&&there.getValue(LadderBlock.FACING)==facing))return null;
            var behind=l.getBlockState(wall);if(kept.contains(wall))return null;
            if(!behind.isFaceSturdy(l,wall,facing)){if(l.holds(wall)||behind.getBlock() instanceof BedBlock||behind.getBlock() instanceof DoorBlock)return null;cost+=open(l,wall)?3:20;}
            cost+=there.isAir()?1:2;if(lost.contains(at))return new Climb(at,high,facing,cost);
        }
        return null;
    }
    /** Whether whoever steps there falls further than they can climb back. */
    static boolean drop(Ground l,BlockPos at){return open(l,at)&&open(l,at.above())&&open(l,at.below())&&open(l,at.below(2));}
    /** Cells beside the boards of a way under which it drops: each gets a board of its own, for a fence to stand on. */
    static Set<BlockPos> edges(Ground l,WayIn way,BoundingBox within){
        var edges=new LinkedHashSet<BlockPos>();var room=way.room();
        for(var cell:way.boarded())for(var side:Direction.Plane.HORIZONTAL){var at=cell.relative(side);if(!room.contains(at)&&!room.contains(at.below())&&within.isInside(at)&&drop(l,at)){l.put(at.below(),l.boards());edges.add(at);}}
        return edges;
    }
}
