package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.VignetteDetailBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.809, The Night Collection (NightCollection, docs/NIGHT_COLLECTION_0_4_809.md): one side of a residential street at night,
 * seven houses long, under sodium lamps. The reader comes in at the street's east end, by the turning head; the road runs west past
 * numbers 1 to 7 and on under a railway arch into the dark; the way out is the lit alley past number 7.
 * <p>
 * Each house has a low front wall with a gate, a path up to a porch, its bin on one side of the porch and something put out on the
 * other. The houses are fronts, solid behind, with lit and dark windows; only the upstairs window of number 4 opens. Positions are
 * relative to the place's base: x east, z south. The road is z -2 to -6, the pavement z -7 to -9, the front walls at z -10, the porches
 * at z -15 and -16, the house fronts at z -17.
 */
public final class CollectionSite {
    private CollectionSite(){}
    public static final int WEST=-102,EAST=6,NORTH=-32,SOUTH=2,BOTTOM=-3,TOP=14;
    /** Seven houses. */
    public static final int HOUSES=7;
    /** The road and the truck on it: the road's cells, the truck's south and north sides (it keeps to the kerb). */
    public static final int ROAD_Z0=-2,ROAD_Z1=-6;
    public static final double TRUCK_S=-3,TRUCK_N=-6;
    /** The pavement, its kerb line, the front walls, the porches and the house fronts. */
    public static final int KERB=-7,PAVE_Z1=-9,FRONT_WALL=-10,PORCH=-15,FRONT=-17,BACK=-26;
    /** The path up to number {@code k+1}'s door (k from 0). */
    public static int path(int k){return -16-10*k;}
    public static BlockPos gate(int k){return new BlockPos(path(k),0,FRONT_WALL);}
    /** Where the bin stands, beside the porch; where the thing put out stands, on its other side. */
    public static BlockPos binHome(int k){return new BlockPos(path(k)-2,0,PORCH);}
    public static BlockPos itemHome(int k){return new BlockPos(path(k)+2,0,PORCH);}
    /** Where a bin is left at the kerb. */
    public static BlockPos kerbSpot(int k){return new BlockPos(path(k)-2,0,PAVE_Z1);}
    public static BlockPos porchLight(int k){return new BlockPos(path(k)+1,2,-16);}
    public static BlockPos door(int k){return new BlockPos(path(k),0,FRONT);}
    /** Number 4's upstairs window: the only one that opens. */
    public static final BlockPos WINDOW=new BlockPos(path(3),5,FRONT);
    /** The house a point on the street is in front of (-1 for none): its frontage runs from four west of its path to five east. */
    public static int house(double x){for(int k=0;k<HOUSES;k++)if(x>=path(k)-4&&x<path(k)+6)return k;return -1;}

    /** The council's notice on the first lamp post, by the turning head (the source); the account, on the alley wall (the end). */
    public static final BlockPos SOURCE=new BlockPos(2,0,-9),ENDING=new BlockPos(-83,0,-13);
    /** The alley past number 7: its cells, and the onward door at its far end. */
    public static final int ALLEY_X0=-83,ALLEY_X1=-81,ALLEY_Z1=-30;
    public static final BlockPos ONWARD=new BlockPos(-82,0,-30);
    /** In the alley: out of the street's light, the way out. */
    public static boolean inAlley(Vec3 r){return r.x>=ALLEY_X0&&r.x<ALLEY_X1+1&&r.z<FRONT_WALL+.5&&r.z>=ALLEY_Z1;}
    /** On the street at all (pavement, road or a front garden). */
    public static boolean onStreet(Vec3 r){return r.x>=-100&&r.x<EAST&&r.z<=SOUTH&&r.z>FRONT;}
    /** The garage court's wall past number 1, from the garden wall to the turning head: its west end and top. */
    public static final int LOT_X0=-10,LOT_TOP=3;
    /** The lamp posts on the kerb line. */
    public static final int[] LAMPS={-11,-31,-51,-71,-91};

    // ------------------------------------------------------------------------------------------------ the truck's stops
    /** Where the truck's nose (its west end) stands at a stop: its hopper is then at the path. The truck is ten long. */
    public static double stopNose(int k){return path(k)-9;}
    /** Where it waits at first, past the turning head; where it has gone wholly into the dark at the end of the arch. */
    public static final double START_NOSE=-14,GONE_NOSE=-112;
    /** The dark at the far end of the arch: whatever goes into it is not seen again. */
    public static final double DARK_X=-100.5;
    public static final double LENGTH=10;
    /** At a stop: the place on the pavement by the hopper, where bins are tipped and things thrown in. */
    public static Vec3 hopper(int k){return new Vec3(path(k)+.5,0,-7.6);}
    /** The two access panels' cells on the truck's kerb side, at a stop (first, second). */
    public static BlockPos panel(int k,int which){return new BlockPos((int)Math.floor(stopNose(k)+(which==0?4.25:6.75)),1,(int)TRUCK_N);}

    // ------------------------------------------------------------------------------------------------ building
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static final BlockState AIR=Blocks.AIR.defaultBlockState(),ROAD=Blocks.POLISHED_BLACKSTONE.defaultBlockState(),
        PAVE=Blocks.SMOOTH_STONE.defaultBlockState(),KERBSTONE=Blocks.POLISHED_ANDESITE.defaultBlockState(),BRICK=Blocks.BRICKS.defaultBlockState(),
        LOW_WALL=Blocks.BRICK_WALL.defaultBlockState(),GRASS=Blocks.GRASS_BLOCK.defaultBlockState(),TILES=Blocks.TERRACOTTA.defaultBlockState(),
        SOIL=Blocks.DIRT.defaultBlockState(),POST=Blocks.ANDESITE_WALL.defaultBlockState(),SODIUM=Blocks.OCHRE_FROGLIGHT.defaultBlockState(),
        SLATE=Blocks.DEEPSLATE_TILES.defaultBlockState(),ARCH=Blocks.DEEPSLATE_BRICKS.defaultBlockState(),DARK=Blocks.BLACK_CONCRETE.defaultBlockState(),
        COBBLE=Blocks.COBBLESTONE.defaultBlockState(),RAIL=Blocks.IRON_BARS.defaultBlockState(),HEDGE=Blocks.DARK_OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true);
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void set(ServerLevel l,BlockPos b,BlockPos at,BlockState s){BuildBlocks.set(l,b.offset(at),s,F);}
    private static void box(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){NovelRooms.box(l,b,x0,y0,z0,x1,y1,z1,s);}

    /** The street as it is before the truck has been: every bin and every thing put out by its porch, every porch light on. */
    public static void build(ServerLevel l,BlockPos b){
        box(l,b,WEST,BOTTOM,NORTH,EAST,TOP,SOUTH,AIR);
        box(l,b,WEST,BOTTOM,NORTH,EAST,-2,SOUTH,SOIL);
        // The site's edges: nobody walks off the street into nothing.
        box(l,b,WEST,0,NORTH,EAST,TOP,NORTH,Blocks.BARRIER.defaultBlockState());box(l,b,WEST,0,NORTH,WEST,TOP,SOUTH,Blocks.BARRIER.defaultBlockState());
        box(l,b,EAST,7,NORTH,EAST,TOP,SOUTH,Blocks.BARRIER.defaultBlockState());
        // The road, the kerb, the pavement; the railway fence and its embankment across the road.
        box(l,b,-100,-1,ROAD_Z1,3,-1,ROAD_Z0,ROAD);box(l,b,-100,-1,ROAD_Z0+1,3,-1,SOUTH,ROAD);
        box(l,b,-100,-1,PAVE_Z1,3,-1,KERB-1,PAVE);box(l,b,-100,-1,KERB,3,-1,KERB,KERBSTONE);
        box(l,b,-100,0,-1,-4,0,-1,LOW_WALL);box(l,b,-100,1,-1,-4,2,-1,RAIL);box(l,b,-100,0,0,-4,3,SOUTH,HEDGE);
        // The turning head's end wall, with the way in through it.
        box(l,b,4,0,-10,4,4,1,BRICK);box(l,b,EAST,0,NORTH+1,EAST,6,SOUTH,BRICK);
        // The corner past number 1: a garage court behind a wall the pavement and kerb run along, its ground grassed over.
        box(l,b,LOT_X0,-1,NORTH+1,EAST-1,-1,FRONT_WALL-1,GRASS);box(l,b,LOT_X0,0,FRONT_WALL,3,LOT_TOP,FRONT_WALL,BRICK);
        for(int k=0;k<HOUSES;k++)house(l,b,k);
        // Behind the gardens of the end houses: the end terrace's blank wall and the alley.
        box(l,b,-100,0,FRONT_WALL,-84,9,BACK,BRICK);box(l,b,ALLEY_X0,-1,ALLEY_Z1,ALLEY_X1,-1,FRONT_WALL,COBBLE);
        box(l,b,-80,0,-16,-80,2,FRONT_WALL,BRICK);box(l,b,ALLEY_X0,0,ALLEY_Z1-1,ALLEY_X1,4,ALLEY_Z1-1,BRICK);
        box(l,b,-80,0,ALLEY_Z1,-80,7,FRONT,BRICK);box(l,b,-84,0,ALLEY_Z1-1,-84,7,BACK,BRICK);
        set(l,b,ALLEY_X0-1,3,-20,SODIUM);set(l,b,ALLEY_X0-1,3,-27,SODIUM);
        set(l,b,ENDING,VignetteDetailBlock.state(VignetteDetailBlock.Kind.NOTICE_BOARD,Direction.EAST));
        // The railway over the road past the end terrace, and the dark under it.
        box(l,b,-100,4,-9,-92,6,SOUTH,ARCH);box(l,b,-100,0,-10,-92,3,-10,ARCH);box(l,b,-101,0,-10,-101,6,SOUTH,DARK);
        box(l,b,-100,7,-9,-92,7,SOUTH,DARK);
        // The lamps, and the council's notice on the first.
        for(int x:LAMPS){box(l,b,x,0,KERB,x,3,KERB,POST);set(l,b,x,4,KERB,SODIUM);}
        set(l,b,SOURCE,VignetteDetailBlock.state(VignetteDetailBlock.Kind.NOTICE_BOARD,Direction.SOUTH));
        put(l,b);
    }
    /** A house front: its garden wall and gate, its path, its porch and door, its windows, and the solid house behind. */
    static void house(ServerLevel l,BlockPos b,int k){
        int px=path(k),x0=px-4,x1=px+5;
        box(l,b,x0,-1,FRONT+1,x1,-1,FRONT_WALL,GRASS);box(l,b,px,-1,PORCH,px,-1,FRONT_WALL,TILES);
        box(l,b,px-2,-1,PORCH,px+2,-1,PORCH-1,TILES);
        box(l,b,x0,0,FRONT_WALL,x1,0,FRONT_WALL,LOW_WALL);box(l,b,x1,0,FRONT+1,x1,0,FRONT_WALL,LOW_WALL);
        set(l,b,gate(k),Blocks.OAK_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING,Direction.SOUTH).setValue(FenceGateBlock.OPEN,false));
        // The house: brick, two floors and a slate roof, solid behind its front.
        box(l,b,x0,0,BACK,x1,8,FRONT,BRICK);box(l,b,x0,9,BACK,x1,9,FRONT,SLATE);box(l,b,x0,10,BACK,x1,10,FRONT-3,SLATE);
        boolean[] lit=LIT[k];int i=0;
        for(int[] w:new int[][]{{-3,1},{3,1},{-3,5},{0,5},{3,5}}){var at=new BlockPos(px+w[0],w[1],FRONT);
            set(l,b,at,CollectionBlock.of(CollectionBlock.Kind.WINDOW,Direction.SOUTH,lit[i++]?1:0));}
        // The porch: a step under a little roof on two posts, the door, the light by it.
        box(l,b,px-1,3,PORCH-1,px+1,3,PORCH,Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.BOTTOM));
        for(int dx:new int[]{-1,1}){box(l,b,px+dx,0,PORCH,px+dx,2,PORCH,Blocks.SPRUCE_FENCE.defaultBlockState());}
        var door=Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.SOUTH);
        set(l,b,door(k),door.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER));set(l,b,door(k).above(),door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
    }
    /** Which of each house's windows are lit: downstairs left and right, upstairs left, middle and right. Number 4's upstairs middle is the one that opens. */
    static final boolean[][] LIT={{true,false,false,true,false},{false,false,true,false,false},{true,true,false,false,false},
        {false,false,false,false,false},{false,true,false,false,true},{false,false,false,false,false},{true,false,false,true,false}};
    /** Every bin and every thing put out back by its porch, every porch light on, every gate shut, number 4's window dark and shut. */
    public static void put(ServerLevel l,BlockPos b){
        for(int k=0;k<HOUSES;k++){
            set(l,b,binHome(k),CollectionBlock.of(CollectionBlock.Kind.BIN,Direction.SOUTH));
            set(l,b,itemHome(k),CollectionBlock.of(CollectionBlock.PUT_OUT[k],Direction.SOUTH));
            set(l,b,kerbSpot(k),AIR);
            porchLight(l,b,k,true);gate(l,b,k,false);
        }
        window(l,b,0);
    }
    public static void porchLight(ServerLevel l,BlockPos b,int k,boolean on){set(l,b,porchLight(k),CollectionBlock.of(CollectionBlock.Kind.PORCH_LIGHT,Direction.SOUTH,on?1:0));}
    public static void gate(ServerLevel l,BlockPos b,int k,boolean open){
        var s=l.getBlockState(b.offset(gate(k)));if(!(s.getBlock() instanceof FenceGateBlock))s=Blocks.OAK_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING,Direction.SOUTH);
        set(l,b,gate(k),s.setValue(FenceGateBlock.OPEN,open));
    }
    /** Number 4's upstairs window: dark (0), lit (1), up and lit (2). */
    public static void window(ServerLevel l,BlockPos b,int stage){set(l,b,WINDOW,CollectionBlock.of(CollectionBlock.Kind.WINDOW,Direction.SOUTH,stage));}

    /** Where the truck stands at a stop: the cells it fills, so nobody walks into it; the panels are their own cells in these. */
    public static List<BlockPos> footprint(int k){
        var out=new ArrayList<BlockPos>();int x0=(int)Math.floor(stopNose(k)),x1=(int)Math.ceil(stopNose(k)+LENGTH)-1;
        for(int x=x0;x<=x1;x++)for(int y=0;y<=2;y++)for(int z=(int)TRUCK_N;z<(int)TRUCK_S;z++)out.add(new BlockPos(x,y,z));
        return out;
    }
}
