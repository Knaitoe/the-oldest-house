package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.List;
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
 */
public final class LakeHouseInterior {
    public static final BlockPos TABLE_PLACE=new BlockPos(-5,-25,-166),ASH=new BlockPos(-7,-24,-173),PAINTING_AT=new BlockPos(6,-23,-169),
        CLOSET=new BlockPos(-3,-25,-177),POOL=new BlockPos(0,-41,-175),SAUNA=new BlockPos(6,-40,-165),SAUNA_DOORWAY=new BlockPos(4,-40,-166),
        FIGURE=new BlockPos(-5,-19,-166),DRESSING=new BlockPos(-5,-19,-167);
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
        new Lamp(new BlockPos(0,-22,-163),null),new Lamp(new BlockPos(-6,-23,-169),Direction.SOUTH),new Lamp(new BlockPos(8,-23,-169),Direction.SOUTH),
        new Lamp(new BlockPos(-8,-23,-172),Direction.EAST),new Lamp(new BlockPos(8,-23,-178),Direction.SOUTH),new Lamp(new BlockPos(0,-16,-175),null),
        new Lamp(new BlockPos(-8,-17,-163),Direction.EAST),new Lamp(new BlockPos(8,-17,-163),Direction.WEST),new Lamp(new BlockPos(8,-17,-172),Direction.WEST),new Lamp(new BlockPos(-8,-17,-173),Direction.EAST),
        new Lamp(new BlockPos(3,-38,-164),Direction.WEST),new Lamp(new BlockPos(-8,-38,-173),Direction.EAST),new Lamp(new BlockPos(8,-38,-173),Direction.WEST));
    public static final List<BlockPos> LAMPS=LIGHTS.stream().map(Lamp::at).toList();
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE|Block.UPDATE_SUPPRESS_DROPS;
    private LakeHouseInterior(){}
    private static void at(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void fill(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){for(int x=Math.min(x0,x1);x<=Math.max(x0,x1);x++)for(int y=Math.min(y0,y1);y<=Math.max(y0,y1);y++)for(int z=Math.min(z0,z1);z<=Math.max(z0,z1);z++)at(l,b,x,y,z,s);}
    private static BlockState wet(BlockState s){return s.hasProperty(BlockStateProperties.WATERLOGGED)?s.setValue(BlockStateProperties.WATERLOGGED,true):s;}
    private static void prop(ServerLevel l,BlockPos b,int x,int y,int z,LakeHouseFittingBlock.Kind k,Direction d){at(l,b,x,y,z,LakeHouseFittingBlock.of(k,d));}

    /** Whether somebody is in the cedar room, whose door is on the passage; relative to the base. */
    static boolean inSauna(Vec3 r){return SAUNA_ROOM.contains(r);}
    /** Sets the wardrobe before its opening, or takes it away. */
    static void wardrobe(ServerLevel l,BlockPos b,boolean there){
        for(var rel:WARDROBE_CELLS)l.setBlock(b.offset(rel),there?LakeHouseFittingBlock.of(WARDROBE,Direction.WEST):Blocks.WATER.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_SUPPRESS_DROPS);
    }
    /** Whether the wardrobe has been moved in a house. */
    static boolean opened(ServerLevel l,BlockPos b){return l.getBlockState(b.offset(CLOSET)).is(Blocks.WATER);}

    /**
     * 0.4.830: a house laid before its rooms could be reached is laid again the way it is now, once nobody is within its walls. The wall between the
     * dining room and the study tells which it is.
     */
    static void renew(ServerLevel l,BlockPos b){
        var walls=new AABB(Vec3.atLowerCornerOf(b.offset(-LakeHouse.HX-1,LakeHouse.MIN_Y,LakeHouse.HZ_BACK-1)),Vec3.atLowerCornerOf(b.offset(LakeHouse.HX+2,LakeHouse.EAVES+12,LakeHouse.HZ_FRONT+2)));
        if(!Chunks.all(l,walls)||!l.getBlockState(b.offset(-4,-25,-170)).is(LakeHouseRegistry.WALL.get()))return;
        for(var p:l.players())if(!p.isSpectator()&&walls.contains(p.position()))return;
        build(l,b);
    }

    public static void build(ServerLevel l,BlockPos b){
        var water=Blocks.WATER.defaultBlockState();var floor=LakeHouseRegistry.FLOOR.get().defaultBlockState();var wall=LakeHouseRegistry.WALL.get().defaultBlockState();
        for(int at:new int[]{-25,-19}){
            fill(l,b,-8,at-1,-162,8,at-1,-178,floor);fill(l,b,-8,at,-162,8,at+4,-178,water);
            // A hall three wide from the front to the back, and two rooms to each side of it.
            for(int x:new int[]{-2,2})fill(l,b,x,at,-162,x,at+4,-178,wall);
            for(int x:new int[]{-8,3})fill(l,b,x,at,-170,x+5,at+4,-170,wall);
            // The front rooms open off the hall, and beside its walls into the rooms behind them.
            for(int x:new int[]{-2,2})fill(l,b,x,at,-164,x,at+1,-165,water);
            for(int x:new int[]{-4,3})fill(l,b,x,at,-170,x+1,at+1,-170,water);
        }
        // Upstairs the back rooms also open off the landing.
        for(int x:new int[]{-2,2})fill(l,b,x,-19,-177,x,-18,-178,water);
        for(var rel:BlockPos.betweenClosed(-8,-13,-178,8,-11,-162))if(BuildBlocks.state(l,b.offset(rel)).is(LakeHouseRegistry.FITTING.get()))at(l,b,rel.getX(),rel.getY(),rel.getZ(),water);
        stairs(l,b,water);foyer(l,b);dining(l,b);study(l,b);lounge(l,b);kitchen(l,b);upstairs(l,b);eaves(l,b);below(l,b,water);
        for(var lamp:LIGHTS){var c=lamp.at();
            if(lamp.facing()==null){prop(l,b,c.getX(),c.getY(),c.getZ(),BULB,Direction.NORTH);at(l,b,c.getX(),c.getY()+1,c.getZ(),wet(Blocks.CHAIN.defaultBlockState()));}
            else prop(l,b,c.getX(),c.getY(),c.getZ(),LAMP,lamp.facing());}
    }
    /** The stair with the runner: six treads up to the landing at the back, the floor above open over them. */
    private static void stairs(ServerLevel l,BlockPos b,BlockState water){
        fill(l,b,-1,-20,-171,1,-20,-176,water);
        for(int i=0;i<6;i++)for(int x=-1;x<=1;x++)
            at(l,b,x,-25+i,-171-i,wet((x==0?LakeHouseRegistry.RED_STAIR.get():Blocks.DARK_OAK_STAIRS).defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH)));
    }
    /** The half door is open and sways; it never blocks a diver. */
    private static void foyer(ServerLevel l,BlockPos b){
        prop(l,b,0,-25,-161,HALF_DOOR,Direction.SOUTH);prop(l,b,-1,-25,-162,COATRACK,Direction.EAST);
        prop(l,b,1,-25,-163,TABLE,Direction.WEST);prop(l,b,1,-24,-163,KEY_BOWL,Direction.WEST);
    }
    /** Set for one more than came: the reader's own place is across the table from the other two. */
    private static void dining(ServerLevel l,BlockPos b){
        for(int x=-7;x<=-6;x++)for(int z=-164;z>=-167;z--)prop(l,b,x,-25,z,TABLE,Direction.NORTH);
        prop(l,b,TABLE_PLACE.getX(),TABLE_PLACE.getY(),TABLE_PLACE.getZ(),CHAIR,Direction.WEST);
        for(int z:new int[]{-165,-166})prop(l,b,-8,-25,z,CHAIR,Direction.EAST);
    }
    private static void study(ServerLevel l,BlockPos b){
        for(int z=-173;z>=-175;z--)prop(l,b,-7,-25,z,TABLE,Direction.EAST);
        prop(l,b,ASH.getX(),ASH.getY(),ASH.getZ(),ASH_TRAY,Direction.EAST);
        for(int x=-8;x<=-5;x++)prop(l,b,x,-25,-171,BOOKCASE,Direction.NORTH);
        prop(l,b,-8,-25,-177,HEARTH,Direction.EAST);
        for(var rel:WARDROBE_CELLS)prop(l,b,rel.getX(),rel.getY(),rel.getZ(),WARDROBE,Direction.WEST);
    }
    private static void lounge(ServerLevel l,BlockPos b){
        for(int x=6;x<=7;x++)for(int z=-163;z>=-166;z--)prop(l,b,x,-25,z,POOL_TABLE,Direction.NORTH);
        for(int x=5;x<=7;x++)prop(l,b,x,-25,-169,SOFA,Direction.SOUTH);
        prop(l,b,PAINTING_AT.getX(),PAINTING_AT.getY(),PAINTING_AT.getZ(),PAINTING,Direction.SOUTH);
        prop(l,b,8,-25,-169,CANDLE,Direction.NORTH);
    }
    /** Two marble islands and the porcelain beaver. */
    private static void kitchen(ServerLevel l,BlockPos b){
        for(int z:new int[]{-173,-175})for(int x=5;x<=7;x++)prop(l,b,x,-25,z,ISLAND,Direction.NORTH);
        prop(l,b,7,-24,-173,BEAVER,Direction.WEST);for(int x=3;x<=8;x++)prop(l,b,x,-25,-178,BOOKCASE,Direction.SOUTH);
    }
    /** The dressing room and a bedroom in front, a bedroom and a child's room behind. */
    private static void upstairs(ServerLevel l,BlockPos b){
        for(int x=-8;x<=-5;x++)prop(l,b,x,-19,-169,WARDROBE,Direction.SOUTH);
        prop(l,b,-8,-19,-163,TABLE,Direction.EAST);prop(l,b,-8,-18,-163,KEY_BOWL,Direction.EAST);
        for(int x:new int[]{6,7}){prop(l,b,x,-19,-168,BED,Direction.SOUTH);prop(l,b,x,-19,-169,BED,Direction.SOUTH);prop(l,b,x,-19,-177,BED,Direction.SOUTH);prop(l,b,x,-19,-178,BED,Direction.SOUTH);}
        for(int z:new int[]{-169,-178})prop(l,b,8,-19,z,TABLE,Direction.NORTH);
        prop(l,b,8,-19,-163,WARDROBE,Direction.WEST);prop(l,b,8,-19,-172,WARDROBE,Direction.WEST);
        prop(l,b,-7,-19,-177,BED,Direction.SOUTH);prop(l,b,-7,-19,-178,BED,Direction.SOUTH);
        prop(l,b,-8,-19,-178,TABLE,Direction.NORTH);prop(l,b,-8,-18,-178,CANDLE,Direction.NORTH);
        prop(l,b,-8,-19,-171,WARDROBE,Direction.EAST);prop(l,b,-8,-19,-172,BOOKCASE,Direction.EAST);
    }
    /** What the house no longer uses, reached through the opening over the stair. */
    private static void eaves(ServerLevel l,BlockPos b){
        fill(l,b,-1,-14,-172,1,-14,-174,Blocks.WATER.defaultBlockState());
        prop(l,b,-6,-13,-169,WARDROBE,Direction.EAST);prop(l,b,-6,-13,-171,BOOKCASE,Direction.EAST);
        prop(l,b,4,-13,-167,TABLE,Direction.NORTH);prop(l,b,-3,-13,-176,DRESS,Direction.SOUTH);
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
            for(int x=-1;x<=1;x++)at(l,b,x,y,z,wet(Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH)));
        }
        fill(l,b,-1,-40,-162,1,-36,-162,water);
        // The cedar room, its door on the passage.
        fill(l,b,4,-41,-162,9,-37,-169,cedar);fill(l,b,5,-40,-163,8,-38,-168,water);
        fill(l,b,SAUNA_DOORWAY.getX(),SAUNA_DOORWAY.getY(),SAUNA_DOORWAY.getZ(),SAUNA_DOORWAY.getX(),SAUNA_DOORWAY.getY()+1,SAUNA_DOORWAY.getZ(),water);
        at(l,b,SAUNA_DOORWAY.getX(),SAUNA_DOORWAY.getY(),SAUNA_DOORWAY.getZ(),LakeHouseFittingBlock.of(SAUNA_DOOR,Direction.WEST).setValue(LakeHouseFittingBlock.LIT,true));
        for(int z=-163;z>=-168;z--)prop(l,b,8,-40,z,SAUNA_BENCH,Direction.WEST);
        // The pool under the back of the house, sunk three deep into its floor.
        fill(l,b,-8,-40,-171,8,-35,-178,water);fill(l,b,-4,-43,-173,4,-41,-176,water);
    }
}
