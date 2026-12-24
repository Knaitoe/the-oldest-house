package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.labyrinth.LakeLandingBlock.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 0.4.830: what people have put up at the lake house's two lakes (docs/LAKE_HOUSE_0_4_830.md): a boathouse where canoes are lent out and mended, its
 * dock, the beach beside it, and the raft over the drowned house. A thing looks toward the side it is used from; everything here is {@link LakeLandingBlock}'s.
 */
final class LakeHouseLanding {
    private LakeHouseLanding(){}

    /** Where the account lay until 0.4.830: on the boathouse's floor, in a boathouse that has stood since before. */
    private static final BlockPos ON_THE_FLOOR=new BlockPos(4,0,-5);
    /** Where the account lies in this boathouse: on the counter, beside the rental log. */
    static BlockPos account(BlockGetter l,BlockPos b){return !ledger(l,b.offset(LakeHouse.ACCOUNT))&&ledger(l,b.offset(ON_THE_FLOOR))?ON_THE_FLOOR:LakeHouse.ACCOUNT;}
    private static boolean ledger(BlockGetter l,BlockPos at){var s=l.getBlockState(at);return s.is(LiteraryRegistry.PROP.get())&&s.getValue(LiteraryPropBlock.KIND)==LiteraryPropBlock.Kind.LEDGER;}

    private static BlockState post(Direction.Axis along){return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,along);}
    private static void put(LakeHouse.Site s,int x,int y,int z,Kind kind,Direction facing){s.wet(x,y,z,LakeLandingBlock.of(kind,facing));}
    /** A canoe keel up, its middle {@code long_ - 2} cells long, from its south or west end along the axis of {@code to}. */
    private static void hull(LakeHouse.Site s,int x,int y,int z,Direction to,int length){
        for(int i=0;i<length;i++)put(s,x+to.getStepX()*i,y,z+to.getStepZ()*i,i==0||i==length-1?Kind.HULL_END:Kind.HULL_MID,i==0?to.getOpposite():to);
    }

    /**
     * The boathouse the reader comes into from the House: a timber frame of three bays under a pitched roof, boarded in. On the left the counter with the
     * rental log and the board behind it, on the right the workbench under its window, the paddles and vests to either side of the lake door, and a canoe
     * put away over the tie beams.
     */
    static void boathouse(LakeHouse.Site s){
        var siding=LakeHouseRegistry.SIDING.get();
        s.fill(-6,-1,0,6,-1,-9,LakeHouseRegistry.DOCK.get());
        s.fill(-5,0,-1,5,4,-8,Blocks.AIR);
        for(int y=0;y<=3;y++){
            for(int z=0;z>=-9;z--)for(int x:new int[]{-6,6})s.set(x,y,z,z%3==0?post(Direction.Axis.Y):siding.defaultBlockState());
            for(int x=-5;x<=5;x++){s.set(x,y,0,siding);s.set(x,y,-9,siding);}
        }
        // The lake door, wide enough to carry a canoe through, in a frame of its own.
        s.fill(-1,0,-9,1,2,-9,Blocks.AIR);
        for(int x:new int[]{-2,2})s.fill(x,0,-9,x,2,-9,post(Direction.Axis.Y));
        s.fill(-2,3,-9,2,3,-9,post(Direction.Axis.X));
        // Windows: in the bay of the west wall nearest the lake, and over the workbench in the middle of the east one. The bay nearest the entry is
        // left whole for the House's way on (OnwardPlacements), a door out toward the beach.
        for(int z:new int[]{-7,-8})s.fill(-6,1,z,-6,2,z,Blocks.GLASS_PANE);
        for(int z:new int[]{-4,-5})s.fill(6,1,z,6,2,z,Blocks.GLASS_PANE);
        // A pitched roof along the room, seated on the walls' top course, ridge over the middle.
        for(int i=0;i<=6;i++)for(int z=1;z>=-10;z--){
            int y=3+i;
            s.set(-7+i,y,z,Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.EAST));
            s.set(7-i,y,z,Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.WEST));
            if(i>0&&(z==0||z==-9))for(int x=-7+i+1;x<=7-i-1;x++)s.set(x,y,z,siding);
        }
        s.fill(0,9,1,0,9,-10,Blocks.SPRUCE_SLAB);
        s.set(0,6,-9,Blocks.GLASS_PANE);
        // The two trusses: a tie beam from wall to wall over the posts, and a king post up to the ridge.
        for(int z:new int[]{-3,-6}){s.fill(-5,4,z,5,4,z,post(Direction.Axis.X));s.fill(0,5,z,0,8,z,post(Direction.Axis.Y));}
        put(s,-3,3,-3,Kind.LAMP,Direction.NORTH);put(s,3,3,-6,Kind.LAMP,Direction.NORTH);
        // Put away up there: a canoe on one side, and boards somebody means to use on the other.
        hull(s,-2,5,-3,Direction.NORTH,4);
        s.fill(2,5,-2,3,5,-7,Blocks.SPRUCE_SLAB);
        // The counter, and the board behind it. The stretch of it at LakeHouse.SOURCE is the rental log's own.
        put(s,-4,0,-3,Kind.COUNTER_LEFT,Direction.EAST);put(s,-4,0,-4,Kind.COUNTER,Direction.EAST);
        put(s,-4,0,-6,Kind.COUNTER_RIGHT,Direction.EAST);
        put(s,-5,2,-4,Kind.BOARD_LEFT,Direction.EAST);put(s,-5,2,-5,Kind.BOARD_RIGHT,Direction.EAST);
        // The workbench, its window over it.
        put(s,5,0,-7,Kind.BENCH_LEFT,Direction.WEST);for(int z=-6;z<=-4;z++)put(s,5,0,z,z==-5?Kind.BENCH:Kind.BENCH_BARE,Direction.WEST);put(s,5,0,-3,Kind.BENCH_RIGHT,Direction.WEST);
        put(s,5,2,-7,Kind.SHELF,Direction.WEST);put(s,5,1,-2,Kind.ROPES,Direction.WEST);put(s,5,0,-2,Kind.GAS_CAN,Direction.WEST);
        // By the lake door, what one takes along.
        for(int x:new int[]{-4,-3}){put(s,x,0,-8,Kind.PADDLES_LOW,Direction.SOUTH);put(s,x,1,-8,Kind.PADDLES_HIGH,Direction.SOUTH);}
        put(s,-2,1,-8,Kind.RING,Direction.SOUTH);put(s,3,1,-8,Kind.VESTS,Direction.SOUTH);put(s,4,1,-8,Kind.VESTS,Direction.SOUTH);
        put(s,2,0,-8,Kind.BUCKET,Direction.SOUTH);
        // Along the back wall the canoes that are not out, stood on end; what is lent with them on a shelf.
        for(int x:new int[]{-4,-3,3})stood(s,x,-1);
        put(s,-5,0,-1,Kind.ROPE,Direction.EAST);put(s,4,2,-1,Kind.SHELF,Direction.NORTH);put(s,4,0,-1,Kind.COOLER,Direction.NORTH);
    }
    /** A canoe on end against the wall behind it, four cells high. */
    private static void stood(LakeHouse.Site s,int x,int z){for(int y=0;y<=3;y++)put(s,x,y,z,y==0?Kind.HULL_STOOD_LOW:y==3?Kind.HULL_STOOD_HIGH:Kind.HULL_STOOD_MID,Direction.NORTH);}

    /** The dock runs out over the clear water to where the canoes are tied, a lantern on its last post. */
    static void dock(LakeHouse.Site s){
        for(int z=-10;z>=LakeHouse.DOCK_END.getZ();z--){
            for(int x=-1;x<=1;x++)s.set(x,-1,z,LakeHouseRegistry.DOCK.get());
            if(z%4==-2)for(int x:new int[]{-2,2}){
                if(LakeHouse.clearLake(x,z))for(int y=-1;y>LakeHouse.clearBed(x,z);y--)s.wet(x,y,z,Blocks.SPRUCE_FENCE);
                s.set(x,0,z,Blocks.SPRUCE_FENCE);
            }
        }
        s.set(-2,0,LakeHouse.DOCK_END.getZ(),Blocks.AIR);
        put(s,-2,0,LakeHouse.DOCK_END.getZ(),Kind.POLE,Direction.WEST);put(s,-2,1,LakeHouse.DOCK_END.getZ(),Kind.LANTERN,Direction.WEST);
    }

    /** Beside the boathouse, toward the evening sun: two canoes, one put up and one pulled out on the sand, and a ring of stones with logs to sit on. */
    static void beach(LakeHouse.Site s){
        ground(s,-9,-4,Kind.TRESTLE,Direction.NORTH);ground(s,-9,-6,Kind.TRESTLE,Direction.NORTH);
        hull(s,-9,LakeHouse.surface(-9,-4)+2,-4,Direction.NORTH,3);
        hull(s,-7,LakeHouse.surface(-7,-12)+1,-12,Direction.EAST,3);
        ground(s,-13,-14,Kind.FIRE_RING,Direction.NORTH);
        for(int x:new int[]{-14,-13})s.set(x,LakeHouse.surface(x,-12)+1,-12,Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.X));
        for(int z:new int[]{-14,-15})s.set(-15,LakeHouse.surface(-15,z)+1,z,Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.Z));
    }
    private static void ground(LakeHouse.Site s,int x,int z,Kind kind,Direction facing){put(s,x,LakeHouse.surface(x,z)+1,z,kind,facing);}

    /**
     * Somebody's raft, already tied to the chimney: peeled logs lashed over cross-poles and drums, a rope ladder over its side, the compressor, and what one
     * needs to stay out here a night. Its west side is kept clear, for whoever stands there looking down.
     */
    static void raft(LakeHouse.Site s){
        int west=LakeHouse.RAFT.getX()-3,east=LakeHouse.RAFT.getX()+3,north=LakeHouse.RAFT.getZ()-2,south=LakeHouse.RAFT.getZ()+2;
        for(int x=west;x<=east;x++)for(int z=north;z<=south;z++)
            s.set(x,-1,z,z==north?RaftDeckBlock.of(RaftDeckBlock.Part.END,Direction.NORTH):z==south?RaftDeckBlock.of(RaftDeckBlock.Part.END,Direction.SOUTH)
                :RaftDeckBlock.of(z==LakeHouse.RAFT.getZ()?RaftDeckBlock.Part.MID:RaftDeckBlock.Part.LASHED,Direction.NORTH));
        for(int x:new int[]{west,east})for(int z:new int[]{north+1,south-1})put(s,x,-2,z,Kind.DRUM,Direction.NORTH);
        s.wet(LakeHouse.CHIMNEY.getX(),LakeHouse.CHIMNEY.getY()+1,LakeHouse.CHIMNEY.getZ(),Blocks.CHAIN);
        for(int y=-1;y>=-3;y--)put(s,west-1,y,south,Kind.LADDER,Direction.WEST);
        s.set(LakeHouse.COMPRESSOR.getX(),LakeHouse.COMPRESSOR.getY(),LakeHouse.COMPRESSOR.getZ(),LakeHouseRegistry.COMPRESSOR.get().defaultBlockState().setValue(LakeHouseCompressorBlock.FACING,Direction.EAST));
        for(int z:new int[]{north,north+1}){put(s,east,0,z,Kind.BEDROLL_HEAD,Direction.EAST);put(s,east-1,0,z,Kind.BEDROLL_FOOT,Direction.EAST);}
        put(s,west,0,south,Kind.POLE,Direction.WEST);put(s,west,1,south,Kind.LANTERN,Direction.WEST);
        put(s,east,0,south,Kind.COOLER,Direction.WEST);put(s,east-2,0,south,Kind.ROPE,Direction.NORTH);
    }
}
