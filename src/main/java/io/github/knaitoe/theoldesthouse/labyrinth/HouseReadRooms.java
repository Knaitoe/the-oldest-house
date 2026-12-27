package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.AABB;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPropBlock.Part.*;

/** Whole new private builds. No existing room, original actor or cache is redecorated. */
public final class HouseReadRooms {
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    /**
     * 0.4.160, the owner's playtest notes: a close front hall. The coats hang on the west wall's hooks after an empty hanger,
     * the boots on the mat below them (0.4.169: twelve coats and six pairs, more hooks at the east wall's far end); the bench,
     * radiator and window are on the east; the hall glass and its towel on the back wall beside the curtained way on; the
     * umbrella stand by the screen door.
     */
    public static final BlockPos COAT_ENTRY=new BlockPos(0,0,2),PORCH_ENTRY=new BlockPos(0,0,13),MIRROR=new BlockPos(2,0,-8),TOWEL_AT=new BlockPos(3,1,-8),UMBRELLA_AT=new BlockPos(3,0,1),RAIL_AT=new BlockPos(-2,3,-2),SCREEN=new BlockPos(0,3,-8),CURTAIN_AT=new BlockPos(0,0,-9);
    /** Every coat hook, in the order the wardrobe fills them (0.4.169). */
    public static final List<BlockPos> PEGS=HouseReadWardrobe.coatHooks();
    /** The porch's lights: the sconce by the screen door, the kitchen pendant and the lamp; supper's end puts them out. */
    /** Where the lamp over the supper hung until 0.4.842, a block off the table's middle. A house from before that still has it there. */
    static final BlockPos OLD_PENDANT=new BlockPos(0,6,-18);
    public static final List<BlockPos> PORCH_LIGHTS=List.of(new BlockPos(1,4,-7),new BlockPos(0,6,-17),new BlockPos(3,4,-12),new BlockPos(0,6,-21));
    private HouseReadRooms(){}
    public static AABB bounds(BlockPos b,HouseReadSites.Room room){return room==HouseReadSites.Room.KITCHEN?HouseReadKitchen.bounds(b):room==HouseReadSites.Room.FURTHER_DOWN?HouseReadHall.bounds(b):room!=HouseReadSites.Room.COATROOM&&room!=HouseReadSites.Room.PORCH?HouseReadRemainingRooms.bounds(b,room):room==HouseReadSites.Room.COATROOM?new AABB(b.getX()-8,b.getY()-2,b.getZ()-16,b.getX()+9,b.getY()+6,b.getZ()+6):new AABB(b.getX()+HouseReadYard.WEST,b.getY()+HouseReadYard.LOW,b.getZ()+HouseReadYard.FAR,b.getX()+HouseReadYard.EAST+1,b.getY()+HouseReadYard.HIGH+1,b.getZ()+HouseReadYard.NEAR+1);}
    private static void box(ServerLevel l,BlockPos b,int x,int y,int z,int X,int Y,int Z,BlockState state){BuildBlocks.box(l,b.offset(x,y,z),b.offset(X,Y,Z),state,F);}
    private static void put(ServerLevel l,BlockPos b,BlockPos at,BlockState s){BuildBlocks.set(l,b.offset(at),s,F);}
    public static BlockState part(HouseReadPropBlock.Part part){return HouseReadRegistry.FITTING.get().defaultBlockState().setValue(HouseReadPropBlock.PART,part);}
    public static void fitting(ServerLevel l,BlockPos b,BlockPos at,HouseReadPropBlock.Part part){put(l,b,at,part(part));}
    static void fitting(ServerLevel l,BlockPos b,BlockPos at,HouseReadPropBlock.Part part,Direction facing){put(l,b,at,part(part).setValue(HorizontalDirectionalBlock.FACING,facing));}
    static void fitting(ServerLevel l,BlockPos b,int x,int y,int z,HouseReadPropBlock.Part part,Direction facing){fitting(l,b,new BlockPos(x,y,z),part,facing);}
    private static void box(ServerLevel l,BlockPos b,int x,int y,int z,int X,int Y,int Z,Block block){box(l,b,x,y,z,X,Y,Z,block.defaultBlockState());}
    public static void door(ServerLevel l,BlockPos b,BlockPos at,Block block,Direction facing){var s=block.defaultBlockState().setValue(DoorBlock.FACING,facing);put(l,b,at,s.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER));put(l,b,at.above(),s.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));}
    /** Each room's way back. The shelter's sits beside its jukebox on the land side (0.4.159). */
    public static BlockPos entry(HouseReadSites.Room room){return room==HouseReadSites.Room.PORCH?PORCH_ENTRY:room==HouseReadSites.Room.SHELTER?HouseReadRemainingRooms.SHELTER_ENTRY:COAT_ENTRY;}
    public static void build(ServerLevel l,BlockPos b,HouseReadSites.Room room,UUID owner){
        // 0.4.161: an unentered room from an older layout is rebuilt in place, so nothing of the old one may stand outside the new.
        var area=bounds(b,room);BuildBlocks.box(l,BlockPos.containing(area.minX,area.minY,area.minZ),BlockPos.containing(area.maxX-1,area.maxY-1,area.maxZ-1),Blocks.AIR.defaultBlockState(),F);
        if(room==HouseReadSites.Room.COATROOM)coatroom(l,b,owner);else if(room==HouseReadSites.Room.PORCH)HouseReadYard.build(l,b);else if(room==HouseReadSites.Room.KITCHEN)HouseReadKitchen.build(l,b,owner);else if(room==HouseReadSites.Room.FURTHER_DOWN)HouseReadHall.build(l,b);else HouseReadRemainingRooms.build(l,b,room,owner);reshape(l,b,room);}
    /**
     * 0.4.160, the owner's playtest notes ("blocks not connecting"): the build places blocks without neighbour updates, so
     * fences, panes, stairs and gates are given their joined shapes once everything stands, one layer at a time.
     */
    private static void reshape(ServerLevel l,BlockPos b,HouseReadSites.Room room){
        var area=bounds(b,room);
        for(int y=(int)Math.floor(area.minY);y<area.maxY;y++){final int layer=y;BuildBlocks.after(l,()->{
            for(int x=(int)Math.floor(area.minX);x<area.maxX;x++)for(int z=(int)Math.floor(area.minZ);z<area.maxZ;z++){
                var at=new BlockPos(x,layer,z);var state=l.getBlockState(at);if(state.isAir()||!state.getFluidState().isEmpty())continue;
                var shaped=Block.updateFromNeighbourShapes(state,l,at);if(!shaped.equals(state)&&!shaped.isAir())l.setBlock(at,shaped,F);
            }
        });}
    }
    public static BlockPos note(HouseReadSites.Room room){return switch(room){case COATROOM->UMBRELLA_AT;case PORCH->RAIL_AT;case WAITING->HouseReadRemainingRooms.CALENDAR_AT;case BATHROOM->HouseReadRemainingRooms.POSTCARD_AT;case SHELTER->HouseReadRemainingRooms.JUKEBOX_AT;case KITCHEN->HouseReadKitchen.TIN_LEFT_AT;case FURTHER_DOWN->HouseReadHall.NOTE_AT;};}
    private static void coatroom(ServerLevel l,BlockPos b,UUID owner){
        HouseReadRemainingRooms.shell(l,b,4,-9,HouseReadRegistry.WALLPAPER.get().defaultBlockState(),HouseReadRegistry.FLOORBOARDS.get().defaultBlockState(),HouseReadRegistry.CEILING.get().defaultBlockState(),HouseReadRegistry.SCREEN.get());
        box(l,b,-4,0,-9,-4,0,2,HouseReadRegistry.WAINSCOT.get());box(l,b,4,0,-9,4,0,2,HouseReadRegistry.WAINSCOT.get());box(l,b,-4,0,-9,4,0,-9,HouseReadRegistry.WAINSCOT.get());box(l,b,-4,0,2,4,0,2,HouseReadRegistry.WAINSCOT.get());
        door(l,b,COAT_ENTRY,HouseReadRegistry.SCREEN.get(),Direction.SOUTH);
        // The rain comes through the screen: a wet porch step outside the door.
        box(l,b,-1,-1,3,1,-1,5,HouseReadRegistry.PORCH_BOARDS.get());box(l,b,-1,0,5,1,3,5,HouseReadRegistry.OVERCAST.get());box(l,b,-2,0,3,-2,3,5,HouseReadRegistry.OVERCAST.get());box(l,b,2,0,3,2,3,5,HouseReadRegistry.OVERCAST.get());box(l,b,-1,4,3,1,4,5,HouseReadRegistry.OVERCAST.get());box(l,b,-1,0,3,1,3,4,Blocks.AIR);put(l,b,COAT_ENTRY.south(),Blocks.AIR.defaultBlockState());
        // 0.4.169: the wardrobe. An empty hanger by the door, then twelve coats on the hooks down the west wall and the far end
        // of the east, and six pairs of boots on the mat under the west hooks, each in an order of the reader's own.
        fitting(l,b,HouseReadWardrobe.EMPTY_HOOK,EMPTY_HANGER,Direction.EAST);
        var hooks=HouseReadWardrobe.coatHooks();var coats=HouseReadWardrobe.coats();int[] coatOrder=HouseReadWardrobe.order(owner,false);
        for(int i=0;i<hooks.size();i++)fitting(l,b,hooks.get(i),HouseReadWardrobe.part(coats.get(coatOrder[i])),HouseReadWardrobe.facing(hooks.get(i)));
        var boots=HouseReadWardrobe.footwear();int[] bootOrder=HouseReadWardrobe.order(owner,true);
        for(int i=0;i<HouseReadWardrobe.BOOT_PLACES.size();i++)fitting(l,b,HouseReadWardrobe.BOOT_PLACES.get(i),HouseReadWardrobe.part(boots.get(bootOrder[i])),Direction.EAST);
        // 0.4.172: the three outfits on their hangers along the rail on the back wall, west of the curtain.
        var outfits=HouseReadWardrobe.outfits();int[] outfitOrder=HouseReadWardrobe.outfitOrder(owner);
        for(int i=0;i<HouseReadWardrobe.RAIL.size();i++)fitting(l,b,HouseReadWardrobe.RAIL.get(i),HouseReadWardrobe.part(outfits.get(outfitOrder[i])),Direction.SOUTH);
        // The east side: the bench under the window, the radiator by the door.
        for(int z=-3;z<=-2;z++)fitting(l,b,3,0,z,BENCH,Direction.WEST);box(l,b,4,1,-3,4,2,-2,HouseReadRegistry.WINDOW.get());box(l,b,5,0,-4,6,3,-1,HouseReadRegistry.OVERCAST.get());box(l,b,5,1,-3,5,2,-2,Blocks.AIR);
        fitting(l,b,3,0,0,RADIATOR,Direction.WEST);fitting(l,b,UMBRELLA_AT,UMBRELLA);
        // The back wall: the hall glass and its towel, and the curtained way on into a short dark passage.
        fitting(l,b,MIRROR,HouseReadPropBlock.Part.MIRROR);fitting(l,b,MIRROR.above(),MIRROR_TOP);fitting(l,b,TOWEL_AT,TOWEL_BAR);
        box(l,b,-1,-1,-12,1,2,-10,HouseReadRegistry.WALLPAPER.get());box(l,b,0,0,-11,0,1,-10,Blocks.AIR);
        for(int y=0;y<=1;y++)fitting(l,b,CURTAIN_AT.above(y),CURTAIN);
        for(int z=1;z>=-8;z--)fitting(l,b,new BlockPos(0,0,z),RUNNER);
        fitting(l,b,new BlockPos(0,3,-3),PENDANT);
    }
}
