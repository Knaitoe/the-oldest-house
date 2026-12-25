package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.house.SceneDetailBlock;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * 0.4.832: what stands round the copy of a reader's first home (LiteraryCopies), so that the old man can live in it and they can come and
 * see him. The copy is cut out of the world sixteen blocks wide, wherever that bed stood: down a mine, upstairs, in a field. It stands in
 * a cabin of planks, shut all round and dark. He stands on the floor nearest the bed, his lamp is in the nearest wall he can see, from the
 * porch there is a way to him ({@link WayIn}), and whoever falls into a hole there finds a ladder in it.
 */
final class OldMansRoom {
    /** In a copy's record: that all this has been done, where he stands, and where his lamp is. */
    static final String SETTLED="Room0832";
    private static final String MAN="Man0832",LAMP="Lamp0832";
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    /** The bed's head, from the place's base; where he stood in every home before this version, whatever was there; and his lamp then. */
    private static final BlockPos BED=new BlockPos(0,0,-16),BESIDE=new BlockPos(1,0,-15),HUNG=new BlockPos(5,2,-16);
    /** The cabin's walls, floor and roof, a block outside the copy; its south wall stands between the porch's front posts and above them. */
    private static final int WEST=-9,EAST=8,FLOOR=-9,ROOF=16,NORTH=-25,SOUTH=-8;

    static BlockPos man(CompoundTag meta){return meta.contains(MAN)?BlockPos.of(meta.getLong(MAN)):BESIDE;}
    static BlockPos lamp(CompoundTag meta){return meta.contains(LAMP)?BlockPos.of(meta.getLong(LAMP)):HUNG;}

    private final ServerLevel l;
    private final BlockPos b;
    private final CompoundTag meta;
    private int step,rounds;
    private @Nullable WayIn way;
    private BlockPos man;
    /** Round a copy whose every block is laid. */
    OldMansRoom(ServerLevel l,BlockPos b,CompoundTag meta){this.l=l;this.b=b;this.meta=meta;}
    /** A piece of it a tick, so that nobody's game stands still for it; true once it is all done. */
    boolean work(){
        switch(step++){
            case 0->{cabin(l,b);porch(l,b);}
            case 1->{
                var within=new BoundingBox(b.getX()-7,b.getY()-3,b.getZ()-23,b.getX()+6,b.getY()+4,b.getZ()-9);
                var starts=new ArrayList<BlockPos>();for(int x:new int[]{0,1,-1,2,-2,3,-3})starts.add(b.offset(x,0,SOUTH));
                man=beside(l,b);way=man==null?null:WayIn.find(l,within,starts,man);
                if(way==null)man=b.offset(-2,0,-6);else{way.lay();man=aside(l,b,man,way);}
            }
            case 2,4->{if(way!=null&&rounds++<16&&ladder(l,b,way))step--;else rounds=0;}
            case 3->{if(way!=null)rails(l,b,way);meta.putLong(MAN,man.subtract(b).asLong());meta.putLong(LAMP,light(l,b,man,way).subtract(b).asLong());}
            default->{meta.putBoolean(SETTLED,true);return true;}
        }
        return false;
    }
    /** Of the frames and pictures that were copied with it, those whose wall was opened. */
    static void frames(ServerLevel l,BlockPos b){
        for(var frame:l.getEntitiesOfClass(ItemFrame.class,new AABB(b).expandTowards(0,0,-24).inflate(12),e->e.getTags().contains(LiteraryCopies.PROJECTION)))
            if(!l.getBlockState(frame.getPos().relative(frame.getDirection().getOpposite())).isSolid())frame.discard();
    }

    // ------------------------------------------------------------------ the cabin and its porch
    private static BlockState post(Direction.Axis axis){return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,axis);}
    /** Planks between posts, with a beam round it a man's height over the porch and another under the roof. */
    private static void cabin(ServerLevel l,BlockPos b){
        var planks=Blocks.SPRUCE_PLANKS.defaultBlockState();
        for(int x=WEST;x<=EAST;x++)for(int y=FLOOR;y<=ROOF;y++)for(int z=NORTH;z<=SOUTH;z++){
            boolean side=x==WEST||x==EAST,end=z==NORTH||z==SOUTH,flat=y==FLOOR||y==ROOF;if(!side&&!end&&!flat)continue;
            if(z==SOUTH&&Math.abs(x)<=4&&y>=-1&&y<=3)continue;
            var state=planks;
            if(flat)state=y==ROOF&&Math.floorMod(z,4)==3?post(Direction.Axis.X):planks;
            else if(side&&end||side&&Math.floorMod(z,4)==3||end&&(x==-4||x==4||x==0))state=post(Direction.Axis.Y);
            else if(y==4||y==11)state=post(side?Direction.Axis.Z:Direction.Axis.X);
            BuildBlocks.set(l,b.offset(x,y,z),state,F);
        }
        // Where the sea or a pond came up to the porch there are planks: the copy ends there.
        for(int x=-3;x<=3;x++)for(int y=0;y<=2;y++)if(!l.getFluidState(b.offset(x,y,SOUTH-1)).isEmpty())BuildBlocks.set(l,b.offset(x,y,SOUTH-1),planks,F);
    }
    /** The way in (0.4.105): worn boards, posts and beams, a chair and a rag rug; since 0.4.832 boarded at the sides, roofed, and with a lantern at the end where the home begins. */
    private static void porch(ServerLevel l,BlockPos b){
        var boards=WayIn.boards();var planks=Blocks.SPRUCE_PLANKS.defaultBlockState();
        for(int x=-4;x<=4;x++)for(int z=SOUTH;z<=0;z++){
            BuildBlocks.set(l,b.offset(x,-1,z),boards,F);if(z>-1)continue;
            for(int y=0;y<=3;y++)BuildBlocks.set(l,b.offset(x,y,z),Math.abs(x)==4&&z>SOUTH&&z<-1&&y<3?planks:Blocks.AIR.defaultBlockState(),F);
            BuildBlocks.set(l,b.offset(x,4,z),z==SOUTH?post(Direction.Axis.X):planks,F);
        }
        for(int x:new int[]{-4,4}){for(int z:new int[]{-1,SOUTH})for(int y=0;y<=3;y++)BuildBlocks.set(l,b.offset(x,y,z),post(Direction.Axis.Y),F);for(int z=SOUTH+1;z<=-2;z++)BuildBlocks.set(l,b.offset(x,3,z),post(Direction.Axis.Z),F);}
        for(int x=-3;x<=3;x++)BuildBlocks.set(l,b.offset(x,3,SOUTH),post(Direction.Axis.X),F);
        BuildBlocks.set(l,b.offset(-2,2,SOUTH),Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true),F);
        // His chair, the stool his letter lies on at its right hand (LiteraryRooms.SOURCE), and over against it his coat, with his shoes under it.
        NovelRooms.furniture(l,b.offset(3,0,-3),HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.WEST);
        BuildBlocks.set(l,b.offset(-3,1,-4),SceneDetailBlock.state(SceneDetailBlock.Kind.COAT,Direction.EAST),F);BuildBlocks.set(l,b.offset(-3,0,-3),SceneDetailBlock.state(SceneDetailBlock.Kind.SHOES,Direction.EAST),F);
        ManorBlock.rug(l,b,-1,-3,1,-2);
        NovelRooms.safeApproach(l,b);
        LabyrinthBuilder.entrance(l,b,planks,boards,Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
    }

    // ------------------------------------------------------------------ where he stands
    private static boolean sees(ServerLevel l,BlockPos from,Vec3 to,ClipContext.Block past){return l.clip(new ClipContext(Vec3.atBottomCenterOf(from).add(0,1.6,0),to,past,ClipContext.Fluid.NONE,CollisionContext.empty())).getType()==HitResult.Type.MISS;}
    private static List<BlockPos> floors(ServerLevel l,BlockPos b){
        var bed=b.offset(BED);var pillow=Vec3.atBottomCenterOf(bed).add(0,.7,0);var all=new ArrayList<BlockPos>();
        for(var at:BlockPos.betweenClosed(bed.offset(-3,-1,-3),bed.offset(3,1,3)))if(WayIn.stands(l,at)&&sees(l,at,pillow,ClipContext.Block.VISUAL))all.add(at.immutable());
        all.sort(Comparator.comparingDouble(at->at.distSqr(b.offset(BESIDE))));return all;
    }
    /** The floor nearest the bed from which one sees its pillow; where it stands walled in, a cell opened beside it. */
    private static BlockPos beside(ServerLevel l,BlockPos b){
        var floors=floors(l,b);if(!floors.isEmpty())return floors.getFirst();
        var bed=b.offset(BED);
        for(var at:List.of(b.offset(BESIDE),bed.offset(-1,0,1),bed.east(),bed.west(),bed.offset(1,0,-1),bed.offset(-1,0,-1),bed.south(),bed.north(),bed.south(2),bed.north(2)))if(WayIn.room(l,at))return at;
        return null;
    }
    /** Out of the way, if there is room: whoever comes in through a wall comes in past him, not through him. */
    private static BlockPos aside(ServerLevel l,BlockPos b,BlockPos at,WayIn way){
        if(way.opened().isEmpty())return at;
        int tries=6;var near=new BoundingBox(at).inflatedBy(4);var room=way.room();
        for(var floor:floors(l,b))if(!room.contains(floor)&&!room.contains(floor.above())&&Direction.Plane.HORIZONTAL.stream().noneMatch(side->way.opened().contains(floor.relative(side)))){
            if(tries--==0)break;var on=WayIn.find(l,near,List.of(at),floor);if(on!=null&&on.opened().isEmpty()&&on.boarded().isEmpty())return floor;
        }
        return at;
    }

    // ------------------------------------------------------------------ holes and edges
    private static boolean open(ServerLevel l,BlockPos at){return l.getBlockState(at).getCollisionShape(l,at).isEmpty()&&l.getFluidState(at).isEmpty();}
    private static boolean fits(ServerLevel l,BlockPos at,Set<BlockPos> room){var s=l.getBlockState(at);return s.getCollisionShape(l,at).isEmpty()&&(s.getFluidState().isEmpty()||s.getFluidState().is(FluidTags.WATER))&&l.getBlockEntity(at)==null&&!room.contains(at);}
    /** A ladder: from its foot up to the block whoever climbs it steps out onto, on the side it faces. */
    private record Climb(BlockPos foot,int high,Direction facing,int cost){}
    /**
     * Whoever falls off an edge of that home or into a hole in it can climb out again: up the lowest wall there is, on planks where there
     * is none to lean a ladder on. A hole no ladder will stand in is boarded over. One ladder at a time; false when there is no more to do.
     */
    private static boolean ladder(ServerLevel l,BlockPos b,WayIn way){
        var all=new BoundingBox(b.getX()+WEST+1,b.getY()+FLOOR+1,b.getZ()+NORTH+1,b.getX()+EAST-1,b.getY()+ROOF-1,b.getZ()-1);var room=way.room();
        var ways=OnFoot.from(l,all,b.offset(0,0,-3));var back=ways.thereAndBack();if(back.size()==ways.reached().size())return false;
        var lost=new HashSet<BlockPos>();for(var spot:ways.reached())if(!back.contains(spot)&&ways.carried(spot)){var at=BlockPos.containing(spot.x(),spot.y()+.01,spot.z());lost.add(l.getBlockState(at).getCollisionShape(l,at).isEmpty()?at:at.above());}
        Climb best=null;
        for(var rim:back)for(var facing:Direction.Plane.HORIZONTAL){var climb=climb(l,rim,facing,lost,room,all.minY());if(climb!=null&&(best==null||climb.cost<best.cost))best=climb;}
        if(best==null)return cover(l,ways,back,room);
        for(int i=0;i<best.high;i++){
            var at=best.foot.above(i);var wall=at.relative(best.facing.getOpposite());
            if(!l.getBlockState(wall).isFaceSturdy(l,wall,best.facing))BuildBlocks.set(l,wall,Blocks.SPRUCE_PLANKS.defaultBlockState(),F);
            BuildBlocks.set(l,at,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,best.facing).setValue(LadderBlock.WATERLOGGED,!l.getFluidState(at).isEmpty()),F);
        }
        return true;
    }
    /** Boards over every hole one would drop into from where one can still walk, level with its edge. */
    private static boolean cover(ServerLevel l,OnFoot ways,Set<OnFoot.Spot> back,Set<BlockPos> room){
        var holes=new LinkedHashSet<BlockPos>();
        for(var spot:ways.reached())if(!back.contains(spot))for(var edge:ways.before(spot))if(back.contains(edge)&&(edge.x()!=spot.x()||edge.z()!=spot.z())){
            var hole=BlockPos.containing(spot.x(),edge.y()-.99,spot.z());if(l.getBlockState(hole).getBlock() instanceof BedBlock||l.getBlockEntity(hole)!=null)continue;
            if(!open(l,hole))hole=hole.above();if(open(l,hole)&&!room.contains(hole)&&l.getBlockEntity(hole)==null)holes.add(hole);
        }
        for(var hole:holes)BuildBlocks.set(l,hole,WayIn.boards(),F);
        return !holes.isEmpty();
    }
    private static @Nullable Climb climb(ServerLevel l,OnFoot.Spot rim,Direction facing,Set<BlockPos> lost,Set<BlockPos> room,int floor){
        int top=(int)Math.ceil(rim.y()-.02)-1;
        var edge=new BlockPos(rim.x(),top,rim.z());var side=edge.relative(facing);if(!open(l,side.above())||!open(l,side.above(2)))return null;
        int cost=0;
        for(int high=1;side.getY()-high+1>=floor;high++){
            var at=side.below(high-1);var wall=edge.below(high-1);var there=l.getBlockState(at);
            if(!fits(l,at,room)&&!(there.is(Blocks.LADDER)&&there.getValue(LadderBlock.FACING)==facing))return null;
            var behind=l.getBlockState(wall);
            if(!behind.isFaceSturdy(l,wall,facing)){if(room.contains(wall)||l.getBlockEntity(wall)!=null||behind.getBlock() instanceof BedBlock||behind.getBlock() instanceof DoorBlock)return null;cost+=open(l,wall)?3:20;}
            cost+=there.isAir()?1:2;if(lost.contains(at))return new Climb(at,high,facing,cost);
        }
        return null;
    }
    /** Whether whoever steps there falls further than they can climb back. */
    private static boolean drop(ServerLevel l,BlockPos at){return open(l,at)&&open(l,at.above())&&open(l,at.below())&&open(l,at.below(2));}
    /** A fence along the boards, and along the end of the porch, wherever there is a drop beside them. */
    private static void rails(ServerLevel l,BlockPos b,WayIn way){
        var fences=new LinkedHashSet<BlockPos>();var room=way.room();
        for(var cell:way.boarded())for(var side:Direction.Plane.HORIZONTAL){var at=cell.relative(side);if(!room.contains(at)&&!room.contains(at.below())&&at.getZ()<b.getZ()+SOUTH&&at.getZ()>b.getZ()+NORTH&&at.getX()>b.getX()+WEST&&at.getX()<b.getX()+EAST&&drop(l,at)){BuildBlocks.set(l,at.below(),WayIn.boards(),F);fences.add(at);}}
        for(int x=-3;x<=3;x++){var at=b.offset(x,0,SOUTH);if(!room.contains(at)&&drop(l,at.north()))fences.add(at);}
        for(var at:fences)BuildBlocks.set(l,at,Blocks.SPRUCE_FENCE.defaultBlockState(),F);
        for(var at:fences)l.setBlock(at,Block.updateFromNeighbourShapes(l.getBlockState(at),l,at),F);
    }

    // ------------------------------------------------------------------ his lamp
    /** In the wall nearest the bed that is seen by whoever stands with him; in the open, on a post; in a house of glass, in the glass. */
    private static BlockPos light(ServerLevel l,BlockPos b,BlockPos man,WayIn way){
        var near=new ArrayList<BlockPos>();if(way!=null)near.addAll(way.cells());else near.add(man.south());near.removeIf(at->at.distSqr(man)>6||at.equals(man)||!sees(l,at,Vec3.atBottomCenterOf(man).add(0,1.6,0),ClipContext.Block.COLLIDER));Collections.reverse(near);if(near.isEmpty())near.add(man);
        var room=new HashSet<BlockPos>(List.of(man,man.above(),man.below()));if(way!=null){room.addAll(way.room());for(var at:way.cells())room.add(at.below());}
        var lamp=ManorBlock.of(ManorBlock.Kind.SIGNAL_LAMP,Direction.NORTH,0);var bed=b.offset(BED);
        for(var from:List.of(bed,man))for(int up:new int[]{2,1})for(var side:List.of(Direction.EAST,Direction.WEST,Direction.NORTH,Direction.SOUTH))for(int far=1;far<=7;far++){
            var at=from.above(up).relative(side,far);var s=l.getBlockState(at);if(s.getShape(l,at).isEmpty())continue;
            if(wall(l,at)&&s.canOcclude()&&!room.contains(at)&&at.getX()>b.getX()+WEST&&at.getX()<b.getX()+EAST&&at.getZ()>b.getZ()+NORTH&&near.stream().anyMatch(eye->lit(l,eye,at))){BuildBlocks.set(l,at,lamp,F);return at;}
            break;
        }
        // Nothing to set it into: it stands on a post, beside the bed if it can.
        for(var from:List.of(bed,man))for(int far=1;far<=2;far++)for(var side:List.of(Direction.EAST,Direction.WEST,Direction.NORTH,Direction.SOUTH)){
            var at=from.relative(side,far);if(room.contains(at)||!open(l,at)||!open(l,at.above())||l.getBlockState(at.below()).getBlock() instanceof BedBlock)continue;
            if(open(l,at.below()))BuildBlocks.set(l,at.below(),WayIn.boards(),F);
            BuildBlocks.set(l,at,post(Direction.Axis.Y),F);BuildBlocks.set(l,at.above(),lamp,F);return at.above();
        }
        // Not even room for a post: it takes the place of the nearest whole block that is seen at all, and if there is none, of what is over his head.
        BlockPos best=man.above(2);double least=Double.MAX_VALUE;
        for(var at:BlockPos.betweenClosed(man.offset(-4,-1,-4),man.offset(4,4,4))){
            double far=at.distSqr(man.above(2));if(far>=least||room.contains(at)||!wall(l,at)||at.getZ()>=b.getZ()+SOUTH-1||at.getZ()<=b.getZ()+NORTH||at.getX()<=b.getX()+WEST||at.getX()>=b.getX()+EAST)continue;
            var here=at.immutable();if(near.stream().anyMatch(eye->lit(l,eye,here))){best=here;least=far;}
        }
        BuildBlocks.set(l,best,lamp,F);return best;
    }
    /** A whole block of what the home is built of: nothing that holds something, and the frame of a portal stays whole. */
    private static boolean wall(ServerLevel l,BlockPos at){var s=l.getBlockState(at);return s.isCollisionShapeFullBlock(l,at)&&l.getBlockEntity(at)==null&&!s.is(Blocks.OBSIDIAN)&&!s.is(Blocks.CRYING_OBSIDIAN);}
    private static boolean lit(ServerLevel l,BlockPos eye,BlockPos at){
        var hit=l.clip(new ClipContext(Vec3.atBottomCenterOf(eye).add(0,1.6,0),at.getCenter(),ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,CollisionContext.empty()));return hit.getType()==HitResult.Type.BLOCK&&hit.getBlockPos().equals(at);
    }
}
