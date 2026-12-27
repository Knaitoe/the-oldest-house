package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/** Furnished, framed wings with real supports, clear approaches and physical reading surfaces. */
public final class ClassicsRooms {
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    /** 0.4.827: against the wall beside the chimney. In rooms built before that it stands out in the floor (CUPBOARD_BEFORE), and still opens. */
    public static final BlockPos CUPBOARD=new BlockPos(-10,0,-15),CUPBOARD_BEFORE=new BlockPos(-8,0,-13),GRACE=new BlockPos(-5,0,-26),ALBUM=new BlockPos(6,0,-27),SITTING=new BlockPos(-5,0,-11),GATE=new BlockPos(5,0,-22);
    public static final List<BlockPos> CANDLES=List.of(new BlockPos(-1,1,-15),new BlockPos(0,1,-16),new BlockPos(-7,1,-19));
    public static final List<BlockPos> SHUTTERS=List.of(new BlockPos(10,2,-24),new BlockPos(10,2,-25),new BlockPos(10,2,-26));
    public static final List<BlockPos> PANELS=List.of(new BlockPos(-4,1,-28),new BlockPos(-1,1,-28),new BlockPos(2,1,-28),new BlockPos(5,1,-28));
    public static final BlockPos NURSERY_DESK=new BlockPos(-5,0,-23);
    private ClassicsRooms(){}
    public static void build(ServerLevel level,BlockPos base,LabyrinthPlace place){if(place==LabyrinthPlace.SEANCE)seance(level,base);else nursery(level,base);}
    /**
     * 0.4.557: every block goes through BuildBlocks, so a copy built from a recorded plan (SceneInstances) lays these in the order they
     * are written, after the room's carve rather than before it; built directly, as the original is, nothing changes.
     */
    private static void at(ServerLevel l,BlockPos b,int x,int y,int z,Block block){BuildBlocks.set(l,b.offset(x,y,z),block.defaultBlockState(),F);}
    private static void box(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,Block block){NovelRooms.box(l,b,x0,y0,z0,x1,y1,z1,block.defaultBlockState());}
    private static void frame(ServerLevel l,BlockPos b,int x,int z,Direction direction){frame(l,b,x,z,direction,Blocks.STRIPPED_DARK_OAK_LOG,Blocks.DARK_OAK_PLANKS);}
    private static void frame(ServerLevel l,BlockPos b,int x,int z,Direction direction,Block post,Block lintel){
        if(direction.getAxis()==Direction.Axis.Z){for(int side:new int[]{-1,1})box(l,b,x+side,0,z,x+side,3,z,post);box(l,b,x-1,3,z,x+1,3,z,lintel);}
        else {for(int side:new int[]{-1,1})box(l,b,x,0,z+side,x,3,z+side,post);box(l,b,x,3,z-1,x,3,z+1,lintel);}
        box(l,b,x,0,z,x,2,z,Blocks.AIR);
    }
    /**
     * The landing between the way in and a room, whose own near wall stands at {@code wall}. 0.4.828: that wall runs the whole width of the room
     * and the landing ends at it. The landing had gone on for two blocks more and stood inside the room as a bare box round the door, its step was
     * a strip of wall, one lone panel of wainscot sat in each of its sides and its lamp hung at the height of the eyes. 0.4.845: its own walls are {@code own}.
     */
    private static void landing(ServerLevel l,BlockPos b,int wall,int half,Block own,Block paper,Block foot,Block boards){
        LabyrinthBuilder.room(l,b,-3,3,4,wall+1,-1,own.defaultBlockState(),boards.defaultBlockState(),Blocks.BIRCH_PLANKS.defaultBlockState());
        box(l,b,-4,0,wall,4,5,wall,paper);
        for(int x=-half;x<=half;x++){at(l,b,x,0,wall,foot);at(l,b,x,6,wall,boards);}
        for(int z=wall+1;z<=-1;z++)for(int x:new int[]{-4,4})at(l,b,x,0,z,foot);
        for(int x=-3;x<=3;x++)at(l,b,x,0,0,foot);
        for(int z:new int[]{wall,0})at(l,b,0,-1,z,boards);
        at(l,b,0,4,-3,Blocks.CHAIN);BuildBlocks.set(l,b.offset(0,3,-3),Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true),F);
    }
    private static void furniture(ServerLevel l,BlockPos b,int x,int y,int z,HouseholdFurnitureBlock.Kind kind,Direction facing){NovelRooms.furniture(l,b.offset(x,y,z),kind,facing);}
    /** Under the ceiling from wall to wall, its logs lying along it. 0.4.845: they had stood on end, their rings to the floor. */
    private static void beam(ServerLevel l,BlockPos b,int half,int z,Block log){for(int x=-half;x<=half;x++)BuildBlocks.set(l,b.offset(x,6,z),log.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.X),F);}
    private static void seance(ServerLevel l,BlockPos b){
        LabyrinthBuilder.room(l,b,-10,10,6,-31,-8,ClassicsRegistry.SEANCE_WALL.get().defaultBlockState(),Blocks.DARK_OAK_PLANKS.defaultBlockState(),Blocks.STRIPPED_BIRCH_WOOD.defaultBlockState());
        landing(l,b,-7,10,ClassicsRegistry.SEANCE_WALL.get(),ClassicsRegistry.SEANCE_WALL.get(),ClassicsRegistry.WAINSCOT.get(),Blocks.DARK_OAK_PLANKS);frame(l,b,0,-7,Direction.SOUTH);
        for(int x=-10;x<=10;x++){at(l,b,x,0,-32,ClassicsRegistry.WAINSCOT.get());at(l,b,x,6,-32,Blocks.DARK_OAK_PLANKS);}
        for(int z=-31;z<=-8;z++)for(int x:new int[]{-11,11}){at(l,b,x,0,z,ClassicsRegistry.WAINSCOT.get());at(l,b,x,6,z,Blocks.DARK_OAK_PLANKS);}
        for(int z:new int[]{-10,-16,-22,-28})beam(l,b,10,z,Blocks.DARK_OAK_LOG);
        // 0.4.845: papered like the parlor's other walls, and like the two rooms behind it; it had been bare. And so is the wall between those two, which had been boards.
        for(int x=-10;x<=10;x++)for(int y=0;y<=6;y++)at(l,b,x,y,-22,y==0?ClassicsRegistry.WAINSCOT.get():y==6?Blocks.DARK_OAK_PLANKS:ClassicsRegistry.SEANCE_WALL.get());
        for(int z=-31;z<=-23;z++)for(int y=0;y<=6;y++)at(l,b,0,y,z,y==0?ClassicsRegistry.WAINSCOT.get():y==6?Blocks.DARK_OAK_PLANKS:ClassicsRegistry.SEANCE_WALL.get());
        frame(l,b,-5,-22,Direction.SOUTH);NovelRooms.door(l,b.offset(-5,0,-22),Direction.SOUTH,Blocks.DARK_OAK_DOOR,false);
        frame(l,b,5,-22,Direction.SOUTH);NovelRooms.door(l,b.offset(GATE),Direction.SOUTH,Blocks.IRON_DOOR,false);
        // 0.4.827: boarded over each of the two doors, which had left a hole a block high above them.
        for(int x:new int[]{-5,5})at(l,b,x,2,-22,Blocks.DARK_OAK_PLANKS);
        // A marquetry table of four quarters stands on the four legs of the whole. Candle blocks have actual support.
        for(int x=-1;x<=0;x++)for(int z=-16;z<=-15;z++)BuildBlocks.set(l,b.offset(x,0,z),SeanceTableBlock.quarter(x==-1,z==-16),F);
        furniture(l,b,-3,0,-15,HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.EAST);
        furniture(l,b,2,0,-15,HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.WEST);
        furniture(l,b,0,0,-13,HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.NORTH);
        furniture(l,b,0,0,-18,HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.SOUTH);
        // 0.4.827: the bookcases, here and in the room behind, stand against the wall; they had stood out in the floor.
        for(int z=-19;z<=-17;z++)box(l,b,10,0,z,10,2,z,Blocks.BOOKSHELF);
        furniture(l,b,-7,0,-19,HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE,Direction.EAST);
        for(BlockPos candle:CANDLES)BuildBlocks.set(l,b.offset(candle),Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT,true).setValue(CandleBlock.CANDLES,2),F);
        // The cupboard the family watches, her letters on a side table, the medium's record on its stand and the album.
        BuildBlocks.set(l,b.offset(CUPBOARD),SeanceFittingBlock.of(SeanceFittingBlock.Kind.CABINET,Direction.EAST),F);
        BuildBlocks.set(l,b.offset(SITTING),SeanceFittingBlock.of(SeanceFittingBlock.Kind.SITTING,Direction.SOUTH),F);
        BuildBlocks.set(l,b.offset(GRACE),SeanceFittingBlock.of(SeanceFittingBlock.Kind.LETTERS,Direction.SOUTH),F);
        BuildBlocks.set(l,b.offset(ALBUM),SeanceFittingBlock.of(SeanceFittingBlock.Kind.ALBUM,Direction.SOUTH),F);
        furniture(l,b,-7,0,-27,HouseholdFurnitureBlock.Kind.GREEN_ARMCHAIR,Direction.EAST);
        box(l,b,10,0,-29,10,2,-29,Blocks.BOOKSHELF);
        for(int z=-26;z<=-24;z++){at(l,b,11,2,z,Blocks.GLASS);at(l,b,12,2,z,Blocks.BLACK_CONCRETE);}
        for(BlockPos shutter:SHUTTERS)BuildBlocks.set(l,b.offset(shutter),Blocks.DARK_OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING,Direction.WEST).setValue(TrapDoorBlock.HALF,Half.TOP).setValue(TrapDoorBlock.OPEN,false),F);
        // Both rear rooms have lamps chained to their real ceilings.
        for(int x:new int[]{-5,5}){box(l,b,x,5,-25,x,6,-25,Blocks.CHAIN);BuildBlocks.set(l,b.offset(x,4,-25),Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true),F);}
        // A fireplace that has gone cold. 0.4.827: a chimney breast in the west wall, stone from the floor to the ceiling, a black
        // fireback, a mantel over the opening and the hearthstone level with the floor. Two jambs and a slab had stood by themselves out in the room.
        box(l,b,-10,0,-13,-10,5,-9,Blocks.STONE_BRICKS);for(int z=-13;z<=-9;z++)if(z!=-10)at(l,b,-10,6,z,Blocks.STONE_BRICKS);
        box(l,b,-10,0,-12,-10,1,-10,Blocks.AIR);box(l,b,-11,0,-12,-11,1,-10,Blocks.POLISHED_BLACKSTONE_BRICKS);
        box(l,b,-10,-1,-13,-9,-1,-9,Blocks.POLISHED_ANDESITE);
        BuildBlocks.set(l,b.offset(-10,0,-11),Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT,false).setValue(CampfireBlock.FACING,Direction.EAST),F);
        for(int z=-13;z<=-9;z++)BuildBlocks.set(l,b.offset(-9,2,z),Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,net.minecraft.world.level.block.state.properties.SlabType.TOP),F);
        LabyrinthBuilder.entrance(l,b,ClassicsRegistry.SEANCE_WALL.get().defaultBlockState(),Blocks.DARK_OAK_PLANKS.defaultBlockState(),Blocks.BIRCH_PLANKS.defaultBlockState());LabyrinthBuilder.doors(l,b,LabyrinthPlace.SEANCE);
    }
    private static void nursery(ServerLevel l,BlockPos b){
        LabyrinthBuilder.room(l,b,-8,8,6,-27,-7,ClassicsRegistry.WALLPAPER.get().defaultBlockState(),Blocks.BIRCH_PLANKS.defaultBlockState(),Blocks.SMOOTH_SANDSTONE.defaultBlockState());
        landing(l,b,-6,8,Blocks.SMOOTH_SANDSTONE,ClassicsRegistry.WALLPAPER.get(),Blocks.STRIPPED_BIRCH_WOOD,Blocks.BIRCH_PLANKS);frame(l,b,0,-6,Direction.SOUTH,Blocks.STRIPPED_OAK_LOG,Blocks.OAK_PLANKS);
        // 0.4.845: the yellow paper is the nursery's and begins behind the door.
        PartyWalls.paper(l,b,List.of(PartyWalls.room(-3,1,-5,3,4,-1,Blocks.SMOOTH_SANDSTONE.defaultBlockState()),PartyWalls.room(-8,1,-27,8,5,-7,ClassicsRegistry.WALLPAPER.get().defaultBlockState())));
        for(int z=-27;z<=-7;z++)for(int x:new int[]{-9,9}){at(l,b,x,0,z,Blocks.STRIPPED_BIRCH_WOOD);at(l,b,x,6,z,Blocks.BIRCH_PLANKS);}
        for(int x=-8;x<=8;x++){at(l,b,x,0,-28,Blocks.STRIPPED_BIRCH_WOOD);at(l,b,x,6,-28,Blocks.BIRCH_PLANKS);}
        for(int z:new int[]{-10,-18,-25})beam(l,b,8,z,Blocks.STRIPPED_OAK_LOG);
        // The blocked windows have glass, deep reveals, iron bars and a real bright backing. 0.4.828: the bars stand in the wall's own opening and
        // reach from side to side of it, with the glass set back behind them. They had been three loose bars in the room before each pane.
        var bars=Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH,true).setValue(IronBarsBlock.SOUTH,true);
        for(int side:new int[]{-1,1})for(int z:new int[]{-13,-21}){
            box(l,b,side*10,0,z-1,side*10,4,z+2,Blocks.STRIPPED_BIRCH_WOOD);
            for(int w=z;w<=z+1;w++)for(int y=1;y<=3;y++){
                BuildBlocks.set(l,b.offset(side*9,y,w),bars,F);at(l,b,side*10,y,w,Blocks.GLASS);at(l,b,side*11,y,w,Blocks.WHITE_CONCRETE);
            }
        }
        NovelRooms.bed(l,b.offset(4,0,-24),Blocks.WHITE_BED,Direction.NORTH);
        for(int z=-25;z<=-24;z++)for(int x:new int[]{3,5})at(l,b,x,0,z,Blocks.IRON_BARS);
        furniture(l,b,-5,0,-23,HouseholdFurnitureBlock.Kind.WALNUT_DESK,Direction.SOUTH);
        furniture(l,b,-5,0,-22,HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.NORTH);
        // 0.4.827: the rest stands against the walls, between the windows; it stood about the floor.
        furniture(l,b,8,0,-10,HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,Direction.WEST);
        box(l,b,-8,0,-10,-8,2,-10,Blocks.BOOKSHELF);
        furniture(l,b,8,0,-17,HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE,Direction.WEST);
        at(l,b,8,1,-17,Blocks.FLOWER_POT);
        for(int z=-16;z<=-13;z++)for(int x=-3;x<=3;x++)at(l,b,x,0,z,(x==-3||x==3||z==-16||z==-13)?Blocks.BROWN_CARPET:Blocks.YELLOW_CARPET);
        // Four low seams can be watched from the floor. Ordinary wallpaper remains around them.
        for(BlockPos panel:PANELS){BuildBlocks.set(l,b.offset(panel),ClassicsRegistry.WALLPAPER.get().defaultBlockState(),F);at(l,b,panel.getX(),2,panel.getZ(),ClassicsRegistry.WALLPAPER.get());}
        at(l,b,0,5,-18,Blocks.CHAIN);BuildBlocks.set(l,b.offset(0,4,-18),Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true),F);
        LabyrinthBuilder.entrance(l,b,Blocks.SMOOTH_SANDSTONE.defaultBlockState(),Blocks.BIRCH_PLANKS.defaultBlockState(),Blocks.BIRCH_PLANKS.defaultBlockState());LabyrinthBuilder.doors(l,b,LabyrinthPlace.WALLPAPER_NURSERY);
    }
}
