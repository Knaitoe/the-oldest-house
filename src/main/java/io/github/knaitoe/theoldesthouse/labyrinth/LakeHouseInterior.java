package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static io.github.knaitoe.theoldesthouse.labyrinth.LakeHouseFittingBlock.Kind.*;

/**
 * The rooms of the drowned house; everything in them but the chairs is wet.
 * <p>0.4.830: laid out anew, for the stair filled the hall from wall to wall in front of the only openings into the study and the kitchen, and
 * nobody could come to them, to the wardrobe or to anything below. On both floors the front room and the back room of a side now open into
 * each other beside the hall, and the back bedrooms open off the head of the stair. The wardrobe in the study stands before the space under that stair, where
 * a second flight goes down the other way, thirty half steps under the hall, to a passage, the pool and the sauna.
 * <p>And furnished anew (docs/LAKE_HOUSE_0_4_830.md): papered walls with their wainscot, ceilings, rugs, curtains that hang as in a room with air in it, whole pieces in
 * place of a table's top on four legs in every cell; the chimney the raft is tied to comes up from the fire in the lounge.
 */
public final class LakeHouseInterior {
    public static final BlockPos TABLE_PLACE=new BlockPos(-5,-25,-166),ASH=new BlockPos(-7,-24,-173),PAINTING_AT=new BlockPos(6,-23,-169),
        CLOSET=new BlockPos(-3,-25,-177),POOL=new BlockPos(0,-41,-175),SAUNA=new BlockPos(6,-40,-165),SAUNA_DOORWAY=new BlockPos(4,-40,-166),
        FIGURE=new BlockPos(-5,-19,-166),DRESSING=new BlockPos(-5,-19,-167),
        /** The cell of the pool table the cue ball lies in, and the fire in the lounge's wall. */
        CUE_BALL=new BlockPos(7,-25,-166),FIRE=new BlockPos(6,-25,-170);
    /** The wardrobe, two wide and two high: it stands in the study against the hall's wall, and what is behind it is an opening of the same size. */
    public static final List<BlockPos> WARDROBE_CELLS=List.of(CLOSET,CLOSET.north(),CLOSET.above(),CLOSET.north().above());
    /** The middle of the wardrobe's doors, from the base: where the bubbles come out round it. */
    static final Vec3 WARDROBE_FACE=new Vec3(-3.05,-24.1,-177);
    /** Half way down the stair behind it. */
    static final Vec3 STAIR_BELOW=new Vec3(.5,-30.5,-171.5);
    /** The pool from its floor to the ceiling of the hall it is in, from the base: the water in it goes down. */
    public static final AABB BASIN=new AABB(-4,-44,-176,5,-35.5,-172);
    /** The cedar room within its walls, from the base. */
    public static final AABB SAUNA_ROOM=new AABB(5,-40,-168,9,-37,-162);
    /** The lower stair's treads, each two of its thirty half steps: the first is level with the floor behind the wardrobe. */
    public static final int TREADS=15,FIRST_TREAD_Z=-177,FIRST_TREAD_Y=-26;
    private record Lamp(BlockPos at,Direction facing){}
    private static final List<Lamp> LIGHTS=List.of(
        new Lamp(new BlockPos(0,-22,-163),null),new Lamp(new BlockPos(-5,-23,-169),Direction.SOUTH),new Lamp(new BlockPos(8,-23,-169),Direction.SOUTH),
        new Lamp(new BlockPos(-8,-23,-172),Direction.EAST),new Lamp(new BlockPos(3,-23,-174),Direction.EAST),new Lamp(new BlockPos(0,-16,-175),null),
        new Lamp(new BlockPos(-8,-17,-164),Direction.EAST),new Lamp(new BlockPos(8,-17,-164),Direction.WEST),new Lamp(new BlockPos(8,-17,-173),Direction.WEST),new Lamp(new BlockPos(-8,-17,-173),Direction.EAST),
        new Lamp(new BlockPos(3,-38,-164),Direction.WEST),new Lamp(new BlockPos(-8,-38,-173),Direction.EAST),new Lamp(new BlockPos(8,-38,-173),Direction.WEST));
    public static final List<BlockPos> LAMPS=LIGHTS.stream().map(Lamp::at).toList();
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE|Block.UPDATE_SUPPRESS_DROPS;
    private LakeHouseInterior(){}
    private static void at(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void fill(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){for(int x=Math.min(x0,x1);x<=Math.max(x0,x1);x++)for(int y=Math.min(y0,y1);y<=Math.max(y0,y1);y++)for(int z=Math.min(z0,z1);z<=Math.max(z0,z1);z++)at(l,b,x,y,z,s);}
    private static BlockState wet(BlockState s){return s.hasProperty(BlockStateProperties.WATERLOGGED)?s.setValue(BlockStateProperties.WATERLOGGED,true):s;}
    private static void prop(ServerLevel l,BlockPos b,int x,int y,int z,LakeHouseFittingBlock.Kind k,Direction d){at(l,b,x,y,z,LakeHouseFittingBlock.of(k,d));}
    /** A piece longer than a cell, from its left end on, as whoever stands before it sees it. */
    private static void row(ServerLevel l,BlockPos b,int x,int y,int z,Direction d,LakeHouseFittingBlock.Kind... kinds){
        var on=d.getCounterClockWise();for(int i=0;i<kinds.length;i++)prop(l,b,x+on.getStepX()*i,y,z+on.getStepZ()*i,kinds[i],d);
    }
    /** A piece that stands two high. */
    private static void tall(ServerLevel l,BlockPos b,int x,int y,int z,LakeHouseFittingBlock.Kind low,LakeHouseFittingBlock.Kind high,Direction d){prop(l,b,x,y,z,low,d);prop(l,b,x,y+1,z,high,d);}
    /** Four corners of a table two wide, each open to the two sides it is the corner of. */
    private static void corners(ServerLevel l,BlockPos b,int x0,int x1,int y,int z0,int z1,LakeHouseFittingBlock.Kind k){
        prop(l,b,x0,y,z0,k,Direction.NORTH);prop(l,b,x1,y,z0,k,Direction.EAST);prop(l,b,x1,y,z1,k,Direction.SOUTH);prop(l,b,x0,y,z1,k,Direction.WEST);
    }
    /** One rug in the boards of a floor; toward `on` it does not end. */
    private static void rug(ServerLevel l,BlockPos b,LakeRugBlock.Tone tone,int x0,int x1,int y,int z0,int z1,@Nullable Direction on){
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)at(l,b,x,y,z,LakeRugBlock.of(tone,z==z0&&on!=Direction.NORTH,x==x1&&on!=Direction.EAST,z==z1&&on!=Direction.SOUTH,x==x0&&on!=Direction.WEST));
    }

    /** Whether somebody is in the cedar room, whose door is on the passage; relative to the base. */
    static boolean inSauna(Vec3 r){return SAUNA_ROOM.contains(r);}
    /** Sets the wardrobe before its opening, or takes it away. */
    static void wardrobe(ServerLevel l,BlockPos b,boolean there){
        for(var rel:WARDROBE_CELLS)l.setBlock(b.offset(rel),there?LakeHouseFittingBlock.of(rel.getY()==CLOSET.getY()?WARDROBE:WARDROBE_HIGH,Direction.WEST):Blocks.WATER.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_SUPPRESS_DROPS);
    }
    /** Whether the wardrobe has been moved in a house. */
    static boolean opened(ServerLevel l,BlockPos b){return l.getBlockState(b.offset(CLOSET)).is(Blocks.WATER);}

    /** 0.4.830: a house laid before its rooms could be reached, or before they were furnished as they are, is laid again once nobody is within its walls. The dining table tells. Where there is no floor to stand it on, no house was ever laid, and none is now. */
    static void renew(ServerLevel l,BlockPos b){
        var walls=new AABB(Vec3.atLowerCornerOf(b.offset(-LakeHouse.HX-1,LakeHouse.MIN_Y,LakeHouse.HZ_BACK-1)),Vec3.atLowerCornerOf(b.offset(LakeHouse.HX+2,LakeHouse.EAVES+12,LakeHouse.HZ_FRONT+2)));
        if(!Chunks.all(l,walls)||l.getBlockState(b.offset(-LakeHouse.HX,LakeHouse.GROUND,LakeHouse.HZ_FRONT)).isAir()||LakeHouseFittingBlock.is(l.getBlockState(b.offset(-7,-25,-167)),DINING_CORNER))return;
        for(var p:l.players())if(!p.isSpectator()&&walls.contains(p.position()))return;
        build(l,b);LakeHouse.roof(l,b);
    }

    public static void build(ServerLevel l,BlockPos b){
        var water=Blocks.WATER.defaultBlockState();var floor=LakeHouseRegistry.FLOOR.get().defaultBlockState();
        for(int at:new int[]{-25,-19}){
            fill(l,b,-8,at-1,-162,8,at-1,-178,floor);fill(l,b,-8,at,-162,8,at+4,-178,water);
            for(int y=at;y<=at+4;y++){var row=LakeWallBlock.Row.of(y,at);var wall=LakeHouseRegistry.WALL.get().defaultBlockState().setValue(LakeWallBlock.ROW,row);
                // A hall three wide from the front to the back, and two rooms to each side of it.
                for(int x:new int[]{-2,2})fill(l,b,x,y,-162,x,y,-178,wall);
                for(int x:new int[]{-8,3})fill(l,b,x,y,-170,x+5,y,-170,wall);
            }
            // The front rooms open off the hall, and beside its walls into the rooms behind them.
            for(int x:new int[]{-2,2})fill(l,b,x,at,-164,x,at+1,-165,water);
            for(int x:new int[]{-4,3})fill(l,b,x,at,-170,x+1,at+1,-170,water);
        }
        // Upstairs the back rooms also open off the landing.
        for(int x:new int[]{-2,2})fill(l,b,x,-19,-177,x,-18,-178,water);
        for(var rel:BlockPos.betweenClosed(-8,-13,-178,8,-11,-162))if(BuildBlocks.state(l,b.offset(rel)).is(LakeHouseRegistry.FITTING.get()))at(l,b,rel.getX(),rel.getY(),rel.getZ(),water);
        stairs(l,b,water);foyer(l,b);dining(l,b);study(l,b);lounge(l,b);kitchen(l,b);chimney(l,b,water);dressing(l,b);bedrooms(l,b);child(l,b);landing(l,b);eaves(l,b);below(l,b,water);
        for(int at:new int[]{-25,-19}){
            for(int y=at;y<=at+4;y++){var row=LakeWallBlock.Row.of(y,at);
                for(int x=-8;x<=8;x++){lined(l,b,x,y,LakeHouse.HZ_FRONT,Direction.NORTH,row);lined(l,b,x,y,LakeHouse.HZ_BACK,Direction.SOUTH,row);}
                for(int z=-178;z<=-162;z++){lined(l,b,-LakeHouse.HX,y,z,Direction.EAST,row);lined(l,b,LakeHouse.HX,y,z,Direction.WEST,row);}
            }
            curtains(l,b,at+1);
        }
        for(var lamp:LIGHTS){var c=lamp.at();
            if(lamp.facing()==null){prop(l,b,c.getX(),c.getY(),c.getZ(),BULB,Direction.NORTH);at(l,b,c.getX(),c.getY()+1,c.getZ(),wet(Blocks.CHAIN.defaultBlockState()));}
            else prop(l,b,c.getX(),c.getY(),c.getZ(),LAMP,lamp.facing());}
    }
    /** The inner side of an outer wall, where it is brick and not a window, and where there is a room and not the end of a wall or a chimney. */
    private static void lined(ServerLevel l,BlockPos b,int x,int y,int z,Direction into,LakeWallBlock.Row row){
        var at=b.offset(x,y,z);
        if(BuildBlocks.state(l,at).is(LakeHouseRegistry.DROWNED_BRICK.get())&&!BuildBlocks.state(l,at.relative(into)).canOcclude())at(l,b,x,y,z,LakeHouseRegistry.LINED_BRICK.get().defaultBlockState().setValue(LakeWallBlock.Lined.FACING,into).setValue(LakeWallBlock.ROW,row));
    }
    /** A pair of curtains at each window of a floor, two high from its sill. */
    private static void curtains(ServerLevel l,BlockPos b,int sill){
        for(int x:new int[]{-6,5}){pair(l,b,x+1,sill,-162,Direction.NORTH);pair(l,b,x,sill,-178,Direction.SOUTH);}
        for(int z:new int[]{-165,-174}){pair(l,b,-8,sill,z,Direction.EAST);pair(l,b,8,sill,z-1,Direction.WEST);}
    }
    private static void pair(ServerLevel l,BlockPos b,int x,int sill,int z,Direction into){row(l,b,x,sill,z,into,CURTAIN_LOW_LEFT,CURTAIN_LOW_RIGHT);row(l,b,x,sill+1,z,into,CURTAIN_HIGH_LEFT,CURTAIN_HIGH_RIGHT);}
    /** The stair with the runner: six treads up to the landing at the back, the floor above open over them. */
    private static void stairs(ServerLevel l,BlockPos b,BlockState water){
        fill(l,b,-1,-20,-171,1,-20,-176,water);
        for(int i=0;i<6;i++)for(int x=-1;x<=1;x++)
            at(l,b,x,-25+i,-171-i,wet((x==0?LakeHouseRegistry.RED_STAIR.get():LakeHouseRegistry.STAIR.get()).defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH)));
    }
    /** The half door is open and sways; it never blocks a diver. The runner begins there and goes up the stair. */
    private static void foyer(ServerLevel l,BlockPos b){
        prop(l,b,0,-25,-161,HALF_DOOR,Direction.SOUTH);prop(l,b,-1,-25,-162,COATRACK,Direction.EAST);
        prop(l,b,1,-25,-163,HALL_TABLE,Direction.WEST);prop(l,b,1,-24,-163,KEY_BOWL,Direction.WEST);prop(l,b,1,-23,-163,MIRROR,Direction.WEST);
        tall(l,b,-1,-25,-168,CLOCK_LOW,CLOCK_HIGH,Direction.EAST);prop(l,b,1,-24,-168,PICTURE_A,Direction.WEST);prop(l,b,1,-24,-166,PICTURE_C,Direction.WEST);
        rug(l,b,LakeRugBlock.Tone.RED,0,0,-26,-170,-162,Direction.NORTH);
    }
    /** Set for one more than came: the reader's own place is across the table from the other two. */
    private static void dining(ServerLevel l,BlockPos b){
        corners(l,b,-7,-6,-25,-167,-164,DINING_CORNER);
        for(int z:new int[]{-165,-166}){prop(l,b,-7,-25,z,DINING_LAID,Direction.WEST);prop(l,b,-8,-25,z,CHAIR,Direction.EAST);}
        prop(l,b,-6,-25,TABLE_PLACE.getZ(),DINING_LAID,Direction.EAST);prop(l,b,-6,-25,-165,DINING_SIDE,Direction.EAST);
        prop(l,b,TABLE_PLACE.getX(),TABLE_PLACE.getY(),TABLE_PLACE.getZ(),CHAIR,Direction.WEST);
        row(l,b,-8,-25,-169,Direction.SOUTH,SIDEBOARD_LEFT,SIDEBOARD,SIDEBOARD_RIGHT);prop(l,b,-7,-23,-169,PICTURE_B,Direction.SOUTH);
        rug(l,b,LakeRugBlock.Tone.GREEN,-8,-5,-26,-168,-163,null);
    }
    /** The desk has its back to the room, and whoever sits at it has theirs to the window. */
    private static void study(ServerLevel l,BlockPos b){
        row(l,b,-7,-25,-175,Direction.WEST,DESK_LEFT,DESK,DESK_RIGHT);prop(l,b,-8,-25,-174,DESK_CHAIR,Direction.EAST);
        prop(l,b,-7,-24,-175,CANDLE,Direction.WEST);prop(l,b,ASH.getX(),ASH.getY(),ASH.getZ(),ASH_TRAY,Direction.WEST);
        for(int x=-8;x<=-5;x++)tall(l,b,x,-25,-171,x%2==0?BOOKS_LOW_A:BOOKS_LOW_B,x%2==0?BOOKS_HIGH_A:BOOKS_HIGH_B,Direction.NORTH);
        prop(l,b,-7,-25,-178,ARMCHAIR,Direction.SOUTH);prop(l,b,-8,-25,-178,GLOBE,Direction.SOUTH);prop(l,b,-3,-24,-174,PICTURE_C,Direction.WEST);
        rug(l,b,LakeRugBlock.Tone.BLUE,-6,-4,-26,-176,-172,null);
        for(int z:new int[]{-177,-178})tall(l,b,-3,-25,z,WARDROBE,WARDROBE_HIGH,Direction.WEST);
    }
    private static void lounge(ServerLevel l,BlockPos b){
        corners(l,b,6,7,-25,-167,-164,POOL_CORNER);
        prop(l,b,6,-25,-165,POOL_RACK_LEFT,Direction.WEST);prop(l,b,7,-25,-165,POOL_RACK_RIGHT,Direction.EAST);
        prop(l,b,6,-25,-166,POOL_SIDE,Direction.WEST);prop(l,b,CUE_BALL.getX(),CUE_BALL.getY(),CUE_BALL.getZ(),POOL_CUE,Direction.EAST);
        row(l,b,7,-25,-162,Direction.NORTH,SOFA_LEFT,SOFA_MID,SOFA_RIGHT);prop(l,b,8,-24,-163,CUE_RACK,Direction.WEST);
        row(l,b,5,-24,-169,Direction.SOUTH,MANTEL_LEFT,MANTEL,MANTEL_RIGHT);prop(l,b,8,-25,-169,LOG_BASKET,Direction.SOUTH);
        prop(l,b,PAINTING_AT.getX(),PAINTING_AT.getY(),PAINTING_AT.getZ(),PAINTING,Direction.SOUTH);
        rug(l,b,LakeRugBlock.Tone.RED,5,7,-26,-169,-168,null);
    }
    /** Two marble islands and the porcelain beaver, on a floor of tiles. */
    private static void kitchen(ServerLevel l,BlockPos b){
        fill(l,b,3,-26,-178,8,-26,-171,LakeHouseRegistry.TILE.get().defaultBlockState());
        row(l,b,5,-25,-173,Direction.SOUTH,ISLAND_LEFT,ISLAND_MID,ISLAND_RIGHT);row(l,b,7,-25,-175,Direction.NORTH,ISLAND_LEFT,ISLAND_MID,ISLAND_RIGHT);
        prop(l,b,7,-24,-173,BEAVER,Direction.WEST);
        row(l,b,3,-25,-178,Direction.SOUTH,COUNTER_DOOR,COUNTER_DRAWERS,SINK,COUNTER_DOOR,COUNTER_DOOR);tall(l,b,8,-25,-178,ICEBOX_LOW,ICEBOX_HIGH,Direction.SOUTH);
        for(int x:new int[]{3,4,7})prop(l,b,x,-23,-178,CUPBOARD,Direction.SOUTH);
    }
    /** The chimney the raft is tied to: up from the fire in the lounge, over the range on its other side, through the back bedroom, and across under the roof to where it comes out. */
    private static void chimney(ServerLevel l,BlockPos b,BlockState water){
        var brick=LakeHouseRegistry.DROWNED_BRICK.get().defaultBlockState();
        fill(l,b,5,-25,-170,7,-21,-170,brick);fill(l,b,5,-25,-171,8,-21,-171,brick);fill(l,b,6,-24,-171,7,-24,-171,water);
        row(l,b,7,-25,-171,Direction.NORTH,RANGE_LEFT,RANGE_RIGHT);prop(l,b,FIRE.getX(),FIRE.getY(),FIRE.getZ(),HEARTH,Direction.SOUTH);
        fill(l,b,6,-20,-171,7,-13,-171,brick);fill(l,b,6,-13,-172,7,-12,-172,brick);fill(l,b,6,-13,-173,7,-12,-173,brick);
    }
    /** Wardrobes along the wall; the dresses hang before them, each reader's own. */
    private static void dressing(ServerLevel l,BlockPos b){
        for(int x=-8;x<=-5;x++)tall(l,b,x,-19,-169,WARDROBE,WARDROBE_HIGH,Direction.SOUTH);
        prop(l,b,-8,-19,-163,TABLE,Direction.EAST);prop(l,b,-8,-18,-163,KEY_BOWL,Direction.EAST);prop(l,b,-8,-17,-163,MIRROR,Direction.EAST);prop(l,b,-7,-19,-163,STOOL,Direction.WEST);
        prop(l,b,-3,-19,-162,TRUNK,Direction.WEST);rug(l,b,LakeRugBlock.Tone.GREEN,-7,-4,-20,-167,-164,null);
    }
    private static void bedrooms(ServerLevel l,BlockPos b){
        row(l,b,6,-19,-169,Direction.SOUTH,BED_HEAD_LEFT,BED_HEAD_RIGHT);row(l,b,6,-19,-168,Direction.SOUTH,BED_FOOT_LEFT,BED_FOOT_RIGHT);
        for(int x:new int[]{5,8})prop(l,b,x,-19,-169,TABLE,Direction.SOUTH);
        tall(l,b,8,-19,-163,WARDROBE,WARDROBE_HIGH,Direction.WEST);prop(l,b,3,-18,-167,PICTURE_A,Direction.EAST);rug(l,b,LakeRugBlock.Tone.BLUE,5,8,-20,-168,-165,null);
        // Behind it the bed stands beside the window, not across it.
        row(l,b,7,-19,-178,Direction.SOUTH,BED_HEAD_LEFT,BED_HEAD_RIGHT);row(l,b,7,-19,-177,Direction.SOUTH,BED_FOOT_LEFT,BED_FOOT_RIGHT);prop(l,b,6,-19,-178,TABLE,Direction.SOUTH);
        tall(l,b,8,-19,-172,WARDROBE,WARDROBE_HIGH,Direction.WEST);prop(l,b,5,-19,-171,ARMCHAIR,Direction.NORTH);prop(l,b,3,-18,-174,PICTURE_B,Direction.EAST);
        rug(l,b,LakeRugBlock.Tone.GREEN,5,8,-20,-177,-174,null);
    }
    private static void child(ServerLevel l,BlockPos b){
        prop(l,b,-7,-19,-178,SMALL_BED_HEAD,Direction.SOUTH);prop(l,b,-7,-19,-177,SMALL_BED_FOOT,Direction.SOUTH);
        prop(l,b,-8,-19,-178,TABLE,Direction.SOUTH);prop(l,b,-8,-18,-178,CANDLE,Direction.NORTH);
        tall(l,b,-8,-19,-171,WARDROBE,WARDROBE_HIGH,Direction.EAST);prop(l,b,-8,-19,-172,TOY_SHELF,Direction.EAST);
        prop(l,b,-5,-19,-178,TOY_CHEST,Direction.SOUTH);prop(l,b,-6,-19,-172,ROCKING_HORSE,Direction.EAST);rug(l,b,LakeRugBlock.Tone.BLUE,-6,-4,-20,-175,-173,null);
    }
    private static void landing(ServerLevel l,BlockPos b){
        for(int x=-1;x<=1;x++)prop(l,b,x,-19,-170,BANISTER,Direction.NORTH);
        prop(l,b,0,-19,-162,TRUNK,Direction.NORTH);prop(l,b,-1,-18,-168,PICTURE_C,Direction.EAST);rug(l,b,LakeRugBlock.Tone.RED,0,0,-20,-169,-163,null);
    }
    /** What the house no longer uses, reached through the opening over the stair. The dress hangs from the rafters. */
    private static void eaves(ServerLevel l,BlockPos b){
        fill(l,b,-1,-14,-172,1,-14,-174,Blocks.WATER.defaultBlockState());
        // Beams across from slope to slope, and what has been carried up over the years, against the gables and in under the slope where nobody can stand.
        for(int x:new int[]{-5,0,5})for(int z=-174;z<=-166;z++)at(l,b,x,-9,z,Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.Z));
        for(int z:new int[]{-169,-171})prop(l,b,-8,-13,z,FRAMES,Direction.EAST);prop(l,b,-8,-13,-167,TRUNK,Direction.EAST);prop(l,b,-6,-13,-168,CRADLE,Direction.EAST);
        prop(l,b,-7,-13,-173,ARMCHAIR,Direction.EAST);prop(l,b,-6,-13,-174,STOOL,Direction.EAST);prop(l,b,-8,-13,-175,CARTONS,Direction.EAST);prop(l,b,-6,-13,-177,TRUNK,Direction.SOUTH);prop(l,b,-4,-13,-177,CARTONS,Direction.SOUTH);
        prop(l,b,-6,-13,-163,CARTONS,Direction.NORTH);prop(l,b,-4,-13,-163,TRUNK,Direction.NORTH);prop(l,b,3,-13,-163,CARTONS,Direction.NORTH);prop(l,b,4,-13,-163,CARTONS,Direction.NORTH);
        prop(l,b,8,-13,-165,SMALL_BED_HEAD,Direction.WEST);prop(l,b,7,-13,-165,SMALL_BED_FOOT,Direction.WEST);tall(l,b,8,-13,-168,WARDROBE,WARDROBE_HIGH,Direction.WEST);prop(l,b,8,-13,-169,FRAMES,Direction.WEST);prop(l,b,5,-13,-166,COATRACK,Direction.WEST);
        prop(l,b,4,-13,-175,TRUNK,Direction.WEST);prop(l,b,6,-13,-177,TRUNK,Direction.SOUTH);prop(l,b,7,-13,-176,CARTONS,Direction.SOUTH);prop(l,b,-3,-11,-176,DRESS,Direction.SOUTH);
    }
    /**
     * Behind the wardrobe the floor is open under the upper stair, and the lower one goes down from there toward the front of the house. A passage leads
     * back from its foot, past the door of the cedar room, to the pool under the back of the house.
     */
    private static void below(ServerLevel l,BlockPos b,BlockState water){
        var stone=LakeHouseRegistry.POOL_STONE.get().defaultBlockState();var cedar=LakeHouseRegistry.CEDAR.get().defaultBlockState();
        fill(l,b,-9,LakeHouse.MIN_Y,-179,9,-27,-161,stone);
        fill(l,b,-2,-25,-177,-2,-24,-178,water);fill(l,b,-1,-26,-173,1,-26,-177,water);
        fill(l,b,2,-40,-162,3,-36,-170,water);
        for(int i=0;i<TREADS;i++){int y=FIRST_TREAD_Y-i,z=FIRST_TREAD_Z+i;
            if(y+1<=-27)fill(l,b,-1,y+1,z,1,Math.min(-27,y+5),z,water);
            for(int x=-1;x<=1;x++)at(l,b,x,y,z,wet(LakeHouseRegistry.SILT_STAIR.get().defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH)));
            // Somebody was measured on the way down: two lines to a tread, at the height of a child's head, each lower than the last.
            if(i>0)prop(l,b,-1,y+2,z,i%3==0?MARKS_C:i%3==1?MARKS_A:MARKS_B,Direction.EAST);
        }
        fill(l,b,-1,-40,-162,1,-36,-162,water);
        // The cedar room, its door on the passage.
        fill(l,b,4,-41,-162,9,-37,-169,cedar);fill(l,b,5,-40,-163,8,-38,-168,water);
        fill(l,b,SAUNA_DOORWAY.getX(),SAUNA_DOORWAY.getY(),SAUNA_DOORWAY.getZ(),SAUNA_DOORWAY.getX(),SAUNA_DOORWAY.getY()+1,SAUNA_DOORWAY.getZ(),water);
        at(l,b,SAUNA_DOORWAY.getX(),SAUNA_DOORWAY.getY(),SAUNA_DOORWAY.getZ(),LakeHouseFittingBlock.of(SAUNA_DOOR,Direction.WEST).setValue(LakeHouseFittingBlock.LIT,true));
        for(int z=-163;z>=-168;z--)prop(l,b,8,-40,z,SAUNA_BENCH,Direction.WEST);
        prop(l,b,5,-40,-163,SAUNA_STOVE,Direction.NORTH);prop(l,b,6,-40,-163,SAUNA_BUCKET,Direction.NORTH);
        // The pool under the back of the house, sunk three deep into its floor.
        fill(l,b,-8,-40,-171,8,-35,-178,water);fill(l,b,-5,-41,-172,5,-41,-177,LakeHouseRegistry.COPING.get().defaultBlockState());fill(l,b,-4,-43,-173,4,-41,-176,water);
        prop(l,b,-4,-41,-174,POOL_LADDER,Direction.EAST);
        for(int z:new int[]{-173,-176}){prop(l,b,-8,-40,z,LOUNGER_HEAD,Direction.EAST);prop(l,b,-7,-40,z,LOUNGER_FOOT,Direction.EAST);prop(l,b,8,-40,z,LOUNGER_HEAD,Direction.WEST);prop(l,b,7,-40,z,LOUNGER_FOOT,Direction.WEST);}
    }
}
