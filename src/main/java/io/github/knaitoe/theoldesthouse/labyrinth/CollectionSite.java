package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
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

    /** The council's notice cable-tied round the first lamp post (the source); the account, taped to the alley wall (the end). */
    public static final BlockPos SOURCE=new BlockPos(-11,1,KERB),ENDING=new BlockPos(-83,1,-13);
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
    private static final BlockState AIR=Blocks.AIR.defaultBlockState(),GRASS=Blocks.GRASS_BLOCK.defaultBlockState(),SOIL=Blocks.DIRT.defaultBlockState(),
        RAIL=Blocks.IRON_BARS.defaultBlockState(),BARRIER=Blocks.BARRIER.defaultBlockState();
    /** The street's own materials (OrdinaryHallRegistry.COLLECTION_MATERIAL_NAMES), each picking its variant by position. */
    static BlockState mat(String name){return OrdinaryHallRegistry.collectionMaterial(name).defaultBlockState();}
    private static BlockState of(CollectionBlock.Kind k,Direction f,int stage){return CollectionBlock.of(k,f,stage);}
    private static BlockState of(CollectionBlock.Kind k,Direction f){return CollectionBlock.of(k,f);}
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void set(ServerLevel l,BlockPos b,BlockPos at,BlockState s){BuildBlocks.set(l,b.offset(at),s,F);}
    private static void box(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){NovelRooms.box(l,b,x0,y0,z0,x1,y1,z1,s);}
    /** The fronts' four families, so no two neighbours match: red brick (1, 4, 6), stock brick (2, 5), render over a brick plinth (3), pebble-dash (7). */
    public static final String[] FRONTS={"brick_red","brick_stock","render","pebbledash"};
    public static final int[] FAMILY={0,1,2,0,1,0,3};
    public static final CollectionBlock.Kind[] DOORS={CollectionBlock.Kind.DOOR_PANELLED,CollectionBlock.Kind.DOOR_SIX_PANEL,CollectionBlock.Kind.DOOR_GLAZED,
        CollectionBlock.Kind.DOOR_PANELLED,CollectionBlock.Kind.DOOR_REPLACED,CollectionBlock.Kind.DOOR_GLAZED,CollectionBlock.Kind.DOOR_SIX_PANEL};
    /** Clay tiles on numbers 3 and 6, slate on the rest; nets at 3 and 7; a privet hedge at 2 and 5; number 6's garden paved, with a crate. */
    public static boolean tiled(int k){return k==2||k==5;}
    static boolean nets(int k){return k==2||k==6;}
    static boolean hedge(int k){return k==1||k==4;}
    /** The eaves and the ridge of every roof. */
    public static final int EAVES=7,RIDGE=11;
    /** The alley's two bulkhead lights. */
    public static final BlockPos BULKHEAD_A=new BlockPos(ALLEY_X0,3,-20),BULKHEAD_B=new BlockPos(ALLEY_X0,3,-27);
    /** The number plaque by number {@code k+1}'s door. */
    public static BlockPos number(int k){return new BlockPos(path(k)-1,1,-16);}

    /** The street as it is before the truck has been: every bin and every thing put out by its porch, every porch light on. */
    public static void build(ServerLevel l,BlockPos b){
        box(l,b,WEST,BOTTOM,NORTH,EAST,TOP,SOUTH,AIR);
        box(l,b,WEST,BOTTOM,NORTH,EAST,-2,SOUTH,SOIL);
        // The site's edges: nobody walks off the street into nothing.
        box(l,b,WEST,0,NORTH,EAST,TOP,NORTH,BARRIER);box(l,b,WEST,0,NORTH,WEST,TOP,SOUTH,BARRIER);box(l,b,EAST,7,NORTH,EAST,TOP,SOUTH,BARRIER);
        // The road with its no-waiting line and gullies, the curb, the pavement, both round the turning head; the railway fence and its embankment.
        var kerb=mat("kerb");var paving=mat("paving");var red=mat("brick_red");var stock=mat("brick_stock");
        box(l,b,-100,-1,ROAD_Z1,3,-1,SOUTH,mat("tarmac"));box(l,b,-100,-1,ROAD_Z1,1,-1,ROAD_Z1,mat("tarmac_line"));
        for(int x=-21;x>=-81;x-=20)set(l,b,x,-1,ROAD_Z1,mat("gully"));
        box(l,b,-100,-1,PAVE_Z1,3,-1,KERB-1,paving);box(l,b,-100,-1,KERB,3,-1,KERB,kerb);box(l,b,2,-1,ROAD_Z1,2,-1,0,kerb);box(l,b,3,-1,ROAD_Z1,3,-1,0,paving);
        box(l,b,-100,0,-1,-4,0,-1,of(CollectionBlock.Kind.GARDEN_WALL,Direction.SOUTH,0));box(l,b,-100,1,-1,-4,2,-1,RAIL);box(l,b,-100,0,0,-4,3,SOUTH,mat("scrub"));
        // The turning head's end wall, with the way in through it, and the corner shop's side wall beyond.
        box(l,b,4,0,-10,4,4,1,red);box(l,b,EAST,0,NORTH+1,EAST,6,SOUTH,stock);
        // The corner past number 1: the shop's side wall, its roller shutter down, the pavement and curb along it; a grassed court behind.
        box(l,b,LOT_X0,-1,NORTH+1,EAST-1,-1,FRONT_WALL-1,GRASS);box(l,b,LOT_X0,0,FRONT_WALL,3,LOT_TOP,FRONT_WALL,stock);box(l,b,-8,0,FRONT_WALL,-3,2,FRONT_WALL,mat("shutter"));
        for(int k=0;k<HOUSES;k++)house(l,b,k);
        // Behind the gardens of the end houses: the end terrace's blank wall and the alley, red brick inside, its setts, its two bulkheads.
        box(l,b,-100,0,FRONT_WALL,-84,9,BACK,stock);box(l,b,-84,0,BACK,-84,9,FRONT_WALL,red);box(l,b,ALLEY_X0,-1,ALLEY_Z1,ALLEY_X1,-1,FRONT_WALL,mat("alley_setts"));
        box(l,b,-80,0,-16,-80,2,FRONT_WALL,red);box(l,b,ALLEY_X0,0,ALLEY_Z1-1,ALLEY_X1,4,ALLEY_Z1-1,red);
        box(l,b,-80,0,ALLEY_Z1,-80,7,BACK-1,red);box(l,b,-84,0,ALLEY_Z1-1,-84,7,BACK,red);
        set(l,b,BULKHEAD_A,of(CollectionBlock.Kind.BULKHEAD,Direction.EAST));set(l,b,BULKHEAD_B,of(CollectionBlock.Kind.BULKHEAD,Direction.EAST));
        set(l,b,ENDING,of(CollectionBlock.Kind.WALL_NOTICE,Direction.EAST));
        // The railway over the road past the end terrace: a sooty brick arch, the dark at its end with the street fading into it, ballast and
        // rails on the bridge between its parapets.
        var arch=mat("arch_brick");box(l,b,-100,4,-9,-92,6,SOUTH,arch);box(l,b,-100,0,-10,-92,3,-10,arch);box(l,b,-101,0,-10,-101,8,SOUTH,mat("arch_dark"));
        box(l,b,-100,0,-9,-97,3,SOUTH,mat("arch_fade"));
        box(l,b,-100,7,-8,-92,7,SOUTH-1,mat("ballast"));box(l,b,-100,7,-9,-92,8,-9,mat("parapet"));box(l,b,-100,7,SOUTH,-92,8,SOUTH,mat("parapet"));
        // The lamps, and the council's notice cable-tied round the first.
        for(int x:LAMPS){set(l,b,x,0,KERB,of(CollectionBlock.Kind.LAMP_POST,Direction.NORTH,1));box(l,b,x,1,KERB,x,3,KERB,of(CollectionBlock.Kind.LAMP_POST,Direction.NORTH,0));
            set(l,b,x,4,KERB,of(CollectionBlock.Kind.LAMP_HEAD,Direction.SOUTH));}
        set(l,b,SOURCE,of(CollectionBlock.Kind.CABLE_TIE_NOTICE,Direction.NORTH));
        put(l,b);
    }
    /** A house front: its garden wall and gate, its path, its porch and door, its windows, and the solid house behind under a pitched roof. */
    static void house(ServerLevel l,BlockPos b,int k){
        int px=path(k),x0=px-4,x1=px+5,fam=FAMILY[k];var front=mat(FRONTS[fam]);var tiles=mat("path_tiles");
        box(l,b,x0,-1,FRONT+1,x1,-1,FRONT_WALL,k==5?mat("paving"):GRASS);box(l,b,px,-1,PORCH,px,-1,FRONT_WALL,tiles);box(l,b,px-2,-1,PORCH,px+2,-1,PORCH-1,mat("porch_tiles"));
        box(l,b,x0,0,FRONT_WALL,x1,0,FRONT_WALL,of(CollectionBlock.Kind.GARDEN_WALL,Direction.SOUTH,Math.min(fam,2)));
        box(l,b,x1,0,FRONT+1,x1,0,FRONT_WALL-1,of(CollectionBlock.Kind.GARDEN_WALL,Direction.EAST,Math.min(fam,2)));
        set(l,b,gate(k),OrdinaryHallRegistry.GARDEN_GATE.get().defaultBlockState().setValue(FenceGateBlock.FACING,Direction.SOUTH).setValue(FenceGateBlock.OPEN,false));
        // The house: two floors to eaves at 7, a stone string course between them, number 3's render over a brick plinth.
        box(l,b,x0,0,BACK,x1,EAVES-1,FRONT,front);if(fam==2)box(l,b,x0,0,FRONT,x1,0,FRONT,mat("brick_red"));box(l,b,x0,4,FRONT,x1,4,FRONT,mat("stone_band"));
        // The roof pitched from both eaves to a ridge of slabs, and a chimney stack with its pots on the party wall.
        var stairs=(tiled(k)?OrdinaryHallRegistry.ROOF_TILE_STAIRS:OrdinaryHallRegistry.SLATE_STAIRS).get().defaultBlockState();
        for(int i=0;i<RIDGE-EAVES;i++){if(i>0){box(l,b,x0,EAVES,FRONT-i,x1,EAVES+i-1,FRONT-i,front);box(l,b,x0,EAVES,BACK+i,x1,EAVES+i-1,BACK+i,front);}
            box(l,b,x0,EAVES+i,FRONT-i,x1,EAVES+i,FRONT-i,stairs.setValue(StairBlock.FACING,Direction.NORTH));box(l,b,x0,EAVES+i,BACK+i,x1,EAVES+i,BACK+i,stairs.setValue(StairBlock.FACING,Direction.SOUTH));}
        int ridge=FRONT-(RIDGE-EAVES);
        box(l,b,x0,EAVES,ridge,x1,RIDGE-1,ridge-1,front);box(l,b,x0,RIDGE,ridge,x1,RIDGE,ridge-1,(tiled(k)?OrdinaryHallRegistry.ROOF_TILE_SLAB:OrdinaryHallRegistry.SLATE_SLAB).get().defaultBlockState());
        box(l,b,x0,RIDGE,ridge,x0,RIDGE+1,ridge-1,fam==1?mat("brick_stock"):mat("brick_red"));
        set(l,b,x0,RIDGE+2,ridge,of(CollectionBlock.Kind.CHIMNEY_POT,Direction.SOUTH,k%3));set(l,b,x0,RIDGE+2,ridge-1,of(CollectionBlock.Kind.CHIMNEY_POT,Direction.SOUTH,(k+1)%3));
        // The sash windows are set with the bins and the lights (put).
        // The porch: a canopy on its brackets over the step, the door, its number; a downpipe on the party wall.
        box(l,b,px-1,3,PORCH-1,px+1,3,PORCH-1,of(CollectionBlock.Kind.CANOPY,Direction.SOUTH));
        set(l,b,door(k),of(DOORS[k],Direction.SOUTH,0));set(l,b,door(k).above(),of(DOORS[k],Direction.SOUTH,1));
        set(l,b,number(k),of(CollectionBlock.Kind.valueOf("NUMBER_"+(k+1)),Direction.SOUTH));
        if(k<HOUSES-1){set(l,b,x0,0,FRONT+1,of(CollectionBlock.Kind.DOWNPIPE,Direction.SOUTH,2));box(l,b,x0,1,FRONT+1,x0,EAVES-2,FRONT+1,of(CollectionBlock.Kind.DOWNPIPE,Direction.SOUTH,0));
            set(l,b,x0,EAVES-1,FRONT+1,of(CollectionBlock.Kind.DOWNPIPE,Direction.SOUTH,1));}
        // Something in every garden: a privet hedge, number 6's crate, or a pot; number 5's dish upstairs.
        if(hedge(k)){box(l,b,x0,0,FRONT_WALL-1,px-2,0,FRONT_WALL-1,mat("privet"));box(l,b,px+2,0,FRONT_WALL-1,x1-1,0,FRONT_WALL-1,mat("privet"));}
        else set(l,b,px+3,0,FRONT_WALL-2,k==5?of(CollectionBlock.Kind.RECYCLING_CRATE,Direction.SOUTH):of(CollectionBlock.Kind.PLANT_POT,Direction.SOUTH,k%3));
        if(k==4)set(l,b,px+2,EAVES-1,FRONT+1,of(CollectionBlock.Kind.SATELLITE_DISH,Direction.SOUTH));
    }
    /** Which of each house's windows are lit: downstairs left and right, upstairs left, middle and right. Number 4's upstairs middle is the one that opens. */
    static final boolean[][] LIT={{true,false,false,true,false},{false,false,true,false,false},{true,true,false,false,false},
        {false,false,false,false,false},{false,true,false,false,true},{false,false,false,false,false},{true,false,false,true,false}};
    /** The sash windows, downstairs and up, each two blocks high, lit as LIT has them; number 4's upstairs middle is the window that opens (window). */
    static void windows(ServerLevel l,BlockPos b,int k){
        boolean[] lit=LIT[k];int i=0;
        for(int[] w:new int[][]{{-3,1},{3,1},{-3,5},{0,5},{3,5}}){boolean on=lit[i++];if(k==3&&w[0]==0&&w[1]==5)continue;var at=new BlockPos(path(k)+w[0],w[1],FRONT);int stage=on?((k+i)%3==0?2:1):0;
            set(l,b,at,CollectionBlock.of(nets(k)?CollectionBlock.Kind.NET_LOWER:CollectionBlock.Kind.SASH_LOWER,Direction.SOUTH,stage));set(l,b,at.above(),CollectionBlock.of(nets(k)?CollectionBlock.Kind.NET_UPPER:CollectionBlock.Kind.SASH_UPPER,Direction.SOUTH,stage));}
    }
    /** 0.4.826: a knock at a house puts out the light in its upstairs window, where one is lit; whether one was. Lit again when the street is put back. */
    static boolean lightOut(ServerLevel l,BlockPos b,int k){
        boolean out=false;
        for(int x:new int[]{-3,0,3})for(int y=5;y<=6;y++){var at=new BlockPos(path(k)+x,y,FRONT);var s=l.getBlockState(b.offset(at));
            if(CollectionBlock.stage(s)<=0||CollectionBlock.is(s,CollectionBlock.Kind.WINDOW))continue;set(l,b,at,s.setValue(CollectionBlock.STAGE,0));out=true;}
        return out;
    }
    /** Every bin and every thing put out back by its porch, every porch light on, every gate shut, every window as it was, number 4's dark and shut. */
    public static void put(ServerLevel l,BlockPos b){
        for(int k=0;k<HOUSES;k++){
            windows(l,b,k);
            set(l,b,binHome(k),CollectionBlock.of(CollectionBlock.Kind.BIN,Direction.SOUTH));
            set(l,b,itemHome(k),CollectionBlock.of(CollectionBlock.PUT_OUT[k],Direction.SOUTH));
            set(l,b,kerbSpot(k),AIR);
            porchLight(l,b,k,true);gate(l,b,k,false);
        }
        window(l,b,0);
    }
    public static void porchLight(ServerLevel l,BlockPos b,int k,boolean on){set(l,b,porchLight(k),CollectionBlock.of(CollectionBlock.Kind.PORCH_LIGHT,Direction.SOUTH,on?1:0));}
    public static void gate(ServerLevel l,BlockPos b,int k,boolean open){
        var s=l.getBlockState(b.offset(gate(k)));if(!(s.getBlock() instanceof FenceGateBlock))s=OrdinaryHallRegistry.GARDEN_GATE.get().defaultBlockState().setValue(FenceGateBlock.FACING,Direction.SOUTH);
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
