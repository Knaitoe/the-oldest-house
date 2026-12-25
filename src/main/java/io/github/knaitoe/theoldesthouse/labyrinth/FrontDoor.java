package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.*;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * 0.4.833: the front door of a copied home: which of its doors it is, which way one goes out by it, and the spot from which one comes up to
 * it. The one a reader has used most is theirs if it leads out: from one side of it somebody is under the open sky within a few steps and
 * through no other door. Else it is the last door on the way from their bed to the sky, or, in a mine, to the farthest end of it.
 */
record FrontDoor(BlockPos door,Direction out,BlockPos before) {
    /** How many steps there may be from a front door to the open sky, and how far before it one comes up to it. */
    private static final int STEPS=16,FAR=12,BEST=10,MOST=1500;

    static FrontDoor of(Paper home,BlockPos bed,CompoundTag meta){
        var box=home.box();var bedside=bedside(home,bed);var sky=new Sky(home,box);
        // A door of iron opens for a button or a plate that is only a picture of one now: here it is as if it stood open.
        var iron=new ArrayList<BlockPos>();for(var at:BlockPos.betweenClosed(box.minX(),box.minY(),box.minZ(),box.maxX(),box.maxY(),box.maxZ()))if(home.getBlockState(at).getBlock() instanceof DoorBlock door&&!door.type().canOpenByHand())iron.add(at.immutable());
        for(var at:iron)home.put(at,home.real(at).setValue(DoorBlock.OPEN,true));
        BlockPos nearest=meta.contains("Front")?BlockPos.of(meta.getLong("Front")):null;if(nearest!=null&&!(home.getBlockState(nearest).getBlock() instanceof DoorBlock))nearest=null;
        BlockPos door=nearest!=null&&meta.getBoolean("FrontOriginal")&&leads(home,box,nearest,sky)?nearest:null;
        if(door==null)door=last(home,box,bedside,sky);if(door==null)door=nearest;if(door==null)door=made(home,box,bedside,bed);
        var leaves=leaves(home,door);var out=out(home,box,door,leaves,bedside,sky);var before=before(home,box,door,leaves,out);
        for(var at:iron)home.laid().remove(at);
        return new FrontDoor(door,out,before);
    }
    /** What stands over each column of a home, for whoever asks whether they are under the open sky: leaves are no roof, glass is. */
    private static final class Sky {
        private final int[][] roof;private final BoundingBox box;
        Sky(Paper home,BoundingBox box){
            this.box=box;roof=new int[box.getXSpan()][box.getZSpan()];
            for(int x=0;x<roof.length;x++)for(int z=0;z<roof[x].length;z++){int y=box.maxY();while(y>=box.minY()&&!covers(home,new BlockPos(box.minX()+x,y,box.minZ()+z)))y--;roof[x][z]=y;}
        }
        private static boolean covers(Paper home,BlockPos at){var s=home.getBlockState(at);return !(s.getBlock() instanceof LeavesBlock)&&!s.getCollisionShape(home,at).isEmpty();}
        boolean over(OnFoot.Spot spot){return spot.y()>=roof[spot.x()-box.minX()][spot.z()-box.minZ()];}
        boolean over(BlockPos at){return at.getY()>roof[Math.clamp(at.getX(),box.minX(),box.maxX())-box.minX()][Math.clamp(at.getZ(),box.minZ(),box.maxZ())-box.minZ()];}
    }
    /** Where somebody who gets up may stand: round both halves of their bed, or, where it is walled in, on it. */
    static BlockPos[] bedside(Ground home,BlockPos bed){
        var s=home.getBlockState(bed);var foot=s.getBlock() instanceof BedBlock?bed.relative(BedBlock.getConnectedDirection(s)):bed;var all=new LinkedHashSet<BlockPos>();
        for(int y:new int[]{0,1,-1})for(var half:List.of(bed,foot))for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){var at=half.offset(x,y,z);if(WayIn.stands(home,at))all.add(at);}
        if(all.isEmpty()){all.add(bed);all.add(foot);}
        return all.toArray(BlockPos[]::new);
    }
    private static Predicate<BlockPos> doors(Ground home){return at->home.getBlockState(at).getBlock() instanceof DoorBlock;}
    /** Whether there is open sky within a few steps of one side of a door, through no other. */
    private static boolean leads(Paper home,BoundingBox box,BlockPos door,Sky sky){
        var facing=home.getBlockState(door).getValue(DoorBlock.FACING);
        for(var side:List.of(facing,facing.getOpposite())){int steps=OnFoot.steps(home,box,doors(home),sky::over,MOST,door.relative(side));if(steps>=0&&steps<=STEPS)return true;}
        return false;
    }
    /** The last door somebody goes through who gets up and goes out. */
    private static @Nullable BlockPos last(Paper home,BoundingBox box,BlockPos[] bedside,Sky sky){
        var ways=OnFoot.from(home,box,bedside);OnFoot.Spot goal=null,edge=null,end=null;
        for(var spot:ways.reached()){
            if(sky.over(spot)){goal=spot;break;}
            if(edge==null&&(spot.x()==box.minX()||spot.x()==box.maxX()||spot.z()==box.minZ()||spot.z()==box.maxZ()))edge=spot;end=spot;
        }
        if(goal==null)goal=edge!=null?edge:end;if(goal==null)return null;
        for(var at=goal;;at=ways.come(at)){
            var cell=BlockPos.containing(at.x(),at.y()+.01,at.z());var s=home.getBlockState(cell);if(s.getBlock() instanceof DoorBlock)return s.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER?cell:cell.below();
            if(ways.come(at).equals(at))return null;
        }
    }
    /** There was a door when that night began and none when the last of it was copied: one stands three steps from their bed, by itself. */
    private static BlockPos made(Paper home,BoundingBox box,BlockPos[] bedside,BlockPos bed){
        var ways=OnFoot.from(home,box,bedside);var at=ways.reached().stream().filter(spot->ways.onGround(spot)&&ways.steps(spot)>=3).map(spot->BlockPos.containing(spot.x(),spot.y()+.49,spot.z())).findFirst().orElse(bed.south(3));
        home.put(at,Blocks.OAK_DOOR.defaultBlockState());home.put(at.above(),Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));if(!home.getBlockState(at.below()).isFaceSturdy(home,at.below(),Direction.UP))home.put(at.below(),home.boards());
        return at;
    }
    /** Both halves of a door, and of the one beside it that opens with it. */
    static Set<BlockPos> leaves(Ground home,BlockPos door){
        var s=home.getBlockState(door);var all=new LinkedHashSet<>(List.of(door,door.above()));
        for(var side:List.of(s.getValue(DoorBlock.FACING).getClockWise(),s.getValue(DoorBlock.FACING).getCounterClockWise())){
            var beside=door.relative(side);var other=home.getBlockState(beside);if(other.getBlock() instanceof DoorBlock&&other.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER&&other.getValue(DoorBlock.FACING)==s.getValue(DoorBlock.FACING)&&other.getValue(DoorBlock.HINGE)!=s.getValue(DoorBlock.HINGE)){all.add(beside);all.add(beside.above());break;}
        }
        return all;
    }
    /** Inside is where they come from who get up, and go there without going through it; else where there is a roof, or where whoever hung it was looking. */
    private static Direction out(Paper home,BoundingBox box,BlockPos door,Set<BlockPos> leaves,BlockPos[] bedside,Sky sky){
        var in=home.getBlockState(door).getValue(DoorBlock.FACING);var ways=OnFoot.from(home,box,leaves::contains,bedside);
        int one=steps(ways,door.relative(in)),other=steps(ways,door.relative(in.getOpposite()));
        if(one<0&&other<0)return sky.over(door.relative(in))&&!sky.over(door.relative(in.getOpposite()))?in:in.getOpposite();
        return other<0||one>=0&&one<=other?in.getOpposite():in;
    }
    private static int steps(OnFoot ways,BlockPos cell){return ways.reached().stream().filter(s->s.x()==cell.getX()&&s.z()==cell.getZ()&&Math.abs(s.y()-cell.getY())<1.3).mapToInt(ways::steps).min().orElse(-1);}
    /** About ten steps before the door and straight in front of it, with the door before one's eyes; nearer where there is no such spot. */
    private static BlockPos before(Paper home,BoundingBox box,BlockPos door,Set<BlockPos> leaves,Direction out){
        var ways=OnFoot.from(home,box,leaves::contains,door.relative(out));BlockPos best=door.relative(out);double least=Double.MAX_VALUE;
        for(var spot:ways.thereAndBack()){
            if(!ways.onGround(spot))continue;var cell=BlockPos.containing(spot.x(),spot.y()+.49,spot.z());var off=cell.subtract(door);
            int far=off.getX()*out.getStepX()+off.getZ()*out.getStepZ(),aside=Math.abs(off.getX()*out.getStepZ())+Math.abs(off.getZ()*out.getStepX());if(far<1||far>FAR||aside>far)continue;
            double cost=Math.abs(far-BEST)+3*aside+Math.abs(off.getY());if(cost<least&&sees(home,eye(spot),door.above().getCenter(),leaves)){least=cost;best=cell;}
        }
        return best;
    }
    static Vec3 eye(OnFoot.Spot spot){return new Vec3(spot.x()+.5,spot.y()+1.62,spot.z()+.5);}
    /** Whether nothing stands between two points but what is looked at itself. */
    static boolean sees(Ground l,Vec3 eye,Vec3 to,Set<BlockPos> itself){
        var hit=l.clip(new ClipContext(eye,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,CollisionContext.empty()));return hit.getType()==HitResult.Type.MISS||itself.contains(hit.getBlockPos());
    }
}
