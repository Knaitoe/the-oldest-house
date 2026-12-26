package io.github.knaitoe.theoldesthouse.gametest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

/**
 * 0.4.839: two rules for open land. One ground lies in another in patches: earth, needles, moss, clay and gravel had been chosen square by square in some
 * fifteen places, and lay scattered over the grass in single squares like doormats. (A square alone here and there is what the edges of two patches leave, or a
 * path.) So do loose snow and moss: they lie in drifts and cushions, not about like paving. And a tree stands on the ground: grass, ferns and flowers strewn over a wood after its trees had been planted had taken the lowest block out of the trunk
 * wherever they fell on one, and the tree hung over them.
 */
final class OpenLand {
    private OpenLand(){}
    private static final int FEW=8;
    private static final Set<SoundType> UNDERFOOT=Set.of(SoundType.GRAVEL,SoundType.GRASS,SoundType.WET_GRASS,SoundType.SAND,SoundType.ROOTED_DIRT,SoundType.MUD,SoundType.PACKED_MUD,SoundType.MOSS,SoundType.SNOW);

    static void look(ServerLevel l,BlockPos b,String place,BoundingBox own,List<String> wrong){
        singles(l,own).forEach((what,at)->{if(at.size()>FEW)wrong.add(place+": "+at.size()+" single squares of "+what+", at "+some(at,b));});
        var hung=hung(l,own);if(!hung.isEmpty())wrong.add(place+": "+hung.size()+" trees that do not stand on the ground, at "+some(hung,b));
    }
    /** Every square of open ground whose four neighbors are all of one other ground, by what lies in what, and every one that has loose snow or moss on it and none beside it. */
    static Map<String,List<BlockPos>> singles(ServerLevel l,BoundingBox own){
        record Top(int y,Block block,@Nullable Block loose){}
        var top=new HashMap<Long,Top>();var at=new BlockPos.MutableBlockPos();
        for(int x=own.minX();x<=own.maxX();x++)for(int z=own.minZ();z<=own.maxZ();z++)for(int y=own.maxY();y>=own.minY();y--){
            if(!ground(l,at.set(x,y,z)))continue;
            // What lies under a trunk, a wall, a bush or a thing nobody sees. (A layer of snow is a whole face from below, and still lies open.)
            var over=l.getBlockState(at.above());var loose=over.is(Blocks.SNOW)||over.is(Blocks.MOSS_CARPET)?over.getBlock():null;
            if(loose!=null||!over.is(BlockTags.LEAVES)&&!over.isFaceSturdy(l,at.above(),Direction.DOWN))top.put(BlockPos.asLong(x,0,z),new Top(y,l.getBlockState(at).getBlock(),loose));
            break;
        }
        var out=new TreeMap<String,List<BlockPos>>();
        top.forEach((key,here)->{
            int x=BlockPos.getX(key),z=BlockPos.getZ(key);Block round=null;boolean alone=here.loose()!=null;
            for(var d:Direction.Plane.HORIZONTAL){
                var next=top.get(BlockPos.asLong(x+d.getStepX(),0,z+d.getStepZ()));
                alone&=next!=null&&next.loose()!=here.loose()&&next.y()==here.y()&&!(here.loose()==Blocks.MOSS_CARPET&&(next.block()==Blocks.MOSS_BLOCK||here.block()==Blocks.MOSS_BLOCK));
            }
            if(alone)out.computeIfAbsent("loose "+id(here.loose())+" on "+id(here.block()),k->new ArrayList<>()).add(new BlockPos(x,here.y()+1,z));
            if(here.loose()!=null)return;
            for(var d:Direction.Plane.HORIZONTAL){
                var next=top.get(BlockPos.asLong(x+d.getStepX(),0,z+d.getStepZ()));
                if(next==null||next.loose()!=null||next.block()==here.block()||Math.abs(next.y()-here.y())>1||round!=null&&round!=next.block())return;round=next.block();
            }
            out.computeIfAbsent(id(here.block())+" in "+id(round),k->new ArrayList<>()).add(new BlockPos(x,here.y(),z));
        });
        return out;
    }
    /** The foot of every upright trunk, two blocks high or more, that has nothing to stand on under it and no other timber beside it to hang on. */
    static List<BlockPos> hung(ServerLevel l,BoundingBox own){
        var out=new ArrayList<BlockPos>();
        for(var at:BlockPos.betweenClosed(own.minX(),own.minY(),own.minZ(),own.maxX(),own.maxY(),own.maxZ())){
            if(!trunk(l.getBlockState(at))||!trunk(l.getBlockState(at.above())))continue;
            var under=l.getBlockState(at.below());if(under.is(BlockTags.LOGS)||!under.is(BlockTags.LEAVES)&&!under.getCollisionShape(l,at.below()).isEmpty())continue;
            boolean held=false;for(int x=-1;x<=1&&!held;x++)for(int z=-1;z<=1&&!held;z++)for(int y=-1;y<=0&&!held;y++)held=(x!=0||z!=0)&&l.getBlockState(at.offset(x,y,z)).is(BlockTags.LOGS);
            if(!held)out.add(at.immutable());
        }
        return out;
    }
    private static boolean trunk(BlockState s){return s.is(BlockTags.LOGS)&&(!s.hasProperty(RotatedPillarBlock.AXIS)||s.getValue(RotatedPillarBlock.AXIS)==Direction.Axis.Y);}
    private static boolean ground(ServerLevel l,BlockPos at){
        BlockState s=l.getBlockState(at);if(!s.canOcclude()||s.getBlock() instanceof RotatedPillarBlock||!UNDERFOOT.contains(s.getSoundType(l,at,null)))return false;
        var shape=s.getCollisionShape(l,at);return !shape.isEmpty()&&shape.max(Direction.Axis.Y)>.9&&shape.min(Direction.Axis.X)<=0&&shape.max(Direction.Axis.X)>=1&&shape.min(Direction.Axis.Z)<=0&&shape.max(Direction.Axis.Z)>=1;
    }
    private static String some(List<BlockPos> at,BlockPos b){return String.join(" ",at.stream().limit(6).map(p->"["+(p.getX()-b.getX())+","+(p.getY()-b.getY())+","+(p.getZ()-b.getZ())+"]").toList());}
    private static String id(Block block){return BuiltInRegistries.BLOCK.getKey(block).getPath();}
}
