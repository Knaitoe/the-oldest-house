package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.RoomSnapshot;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/** 0.4.832: homes as readers build them, seen from the head of their bed, and the record in which the House keeps the old man's copy of one (LiteraryCopies). */
public class CopiedHomes {
    /** What a copy takes: from the bed's head eight blocks every way, and fifteen up. */
    static final BlockPos LOW=new BlockPos(-8,-8,-8),HIGH=new BlockPos(7,15,7);
    public enum Kind {
        /** A room dug out of the stone. Its door leads into a mine that is not in the copy. */
        CELL,
        /** A cottage on the grass, its front door toward the porch. */
        COTTAGE,
        /** A bedroom on the upper floor, the garden five blocks under it. */
        UPSTAIRS,
        /** A bed in a field: the first night. */
        FIELD,
        /** The room in the stone, with water, lava and gravel between it and the porch. */
        LAKEBED,
        /** A hut on a beach: sand under all of it, the sea along two of its sides. */
        BEACH
    }
    /** What is outside the copy is not kept. */
    private final RoomSnapshot.Builder cells;
    CopiedHomes(BlockPos low,BlockPos high){cells=new RoomSnapshot.Builder(low,high,Blocks.AIR.defaultBlockState());}
    private CopiedHomes(){this(LOW,HIGH);}
    final void set(int x,int y,int z,BlockState state){cells.set(new BlockPos(x,y,z),state,null);}
    /** What is there so far; nothing outside the copy. */
    final BlockState at(int x,int y,int z){var there=cells.get(new BlockPos(x,y,z));return there==null?Blocks.AIR.defaultBlockState():there;}
    final void box(int x0,int y0,int z0,int x1,int y1,int z1,Block block){for(int x=x0;x<=x1;x++)for(int y=y0;y<=y1;y++)for(int z=z0;z<=z1;z++)set(x,y,z,block.defaultBlockState());}
    final void bed(){
        var bed=Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING,Direction.NORTH);
        set(0,0,0,bed.setValue(BedBlock.PART,BedPart.HEAD));set(0,0,1,bed.setValue(BedBlock.PART,BedPart.FOOT));
    }
    final void door(int x,int y,int z,Direction out){var door=Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,out);set(x,y,z,door);set(x,y+1,z,door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));}
    final void chest(int x,int y,int z,Direction to){set(x,y,z,Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING,to));}
    final void torch(int x,int y,int z,Direction to){set(x,y,z,Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING,to));}
    private void cell(){
        box(-8,-8,-8,7,15,7,Blocks.STONE);var chance=new Random(4);
        for(int i=0;i<260;i++)set(chance.nextInt(16)-8,chance.nextInt(24)-8,chance.nextInt(16)-8,(i%3==0?Blocks.ANDESITE:i%3==1?Blocks.DIORITE:Blocks.COAL_ORE).defaultBlockState());
        box(-2,-1,-3,2,-1,2,Blocks.COBBLESTONE);box(-2,0,-3,2,2,2,Blocks.AIR);bed();chest(1,0,0,Direction.WEST);chest(1,0,1,Direction.WEST);
        set(-2,0,-3,Blocks.CRAFTING_TABLE.defaultBlockState());set(-1,0,-3,Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING,Direction.SOUTH));torch(2,1,-3,Direction.SOUTH);
        box(-8,0,0,-4,1,0,Blocks.AIR);door(-3,0,0,Direction.WEST);
    }
    private void ground(int top){box(-8,-8,-8,7,top-4,7,Blocks.STONE);box(-8,Math.max(-8,top-3),-8,7,top-1,7,Blocks.DIRT);box(-8,top,-8,7,top,7,Blocks.GRASS_BLOCK);}
    private void floor(int y){
        box(-4,y,-5,4,y+4,4,Blocks.OAK_PLANKS);box(-3,y+1,-4,3,y+4,3,Blocks.AIR);
        for(int x:new int[]{-4,4})for(int z:new int[]{-5,4})box(x,y+1,z,x,y+4,z,Blocks.OAK_LOG);
        for(int z:new int[]{-5,4})box(1,y+2,z,2,y+2,z,Blocks.GLASS);
    }
    private void roof(int y){for(int i=0;i<=5;i++){box(-5,y+i,-6+i,5,y+i,-6+i,Blocks.SPRUCE_PLANKS);box(-5,y+i,5-i,5,y+i,5-i,Blocks.SPRUCE_PLANKS);for(int x:new int[]{-4,4})box(x,y+i,-5+i,x,y+i,4-i,Blocks.OAK_PLANKS);}}
    private void cottage(){
        ground(-1);floor(-1);roof(4);bed();door(-2,0,4,Direction.SOUTH);set(3,0,-4,Blocks.CRAFTING_TABLE.defaultBlockState());chest(2,0,-4,Direction.SOUTH);torch(-3,2,0,Direction.EAST);
        set(-3,0,-4,Blocks.BOOKSHELF.defaultBlockState());set(-6,0,6,Blocks.POPPY.defaultBlockState());set(5,0,6,Blocks.DANDELION.defaultBlockState());
    }
    private void upstairs(){
        ground(-6);floor(-6);floor(-1);roof(4);bed();door(0,-5,4,Direction.SOUTH);box(-3,-1,-4,-3,-1,1,Blocks.AIR);
        for(int i=0;i<5;i++)set(-3,-5+i,1-i,Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));chest(3,0,-4,Direction.SOUTH);torch(0,2,-4,Direction.SOUTH);
    }
    private void field(){
        ground(-1);bed();set(2,0,-1,Blocks.CRAFTING_TABLE.defaultBlockState());set(-3,0,3,Blocks.SHORT_GRASS.defaultBlockState());set(4,0,-4,Blocks.POPPY.defaultBlockState());set(3,0,3,Blocks.TORCH.defaultBlockState());
    }
    private void lakebed(){cell();box(-2,0,4,-1,3,7,Blocks.WATER);box(1,0,4,2,1,7,Blocks.LAVA);box(-1,2,3,1,5,7,Blocks.GRAVEL);}
    private void beach(){
        box(-8,-8,-8,7,-1,7,Blocks.SAND);box(5,-4,-8,7,-1,7,Blocks.WATER);box(-8,-3,-8,7,-1,-7,Blocks.WATER);
        floor(-1);roof(4);bed();door(-2,0,4,Direction.SOUTH);torch(-3,2,0,Direction.EAST);
    }
    /** A home of whatever comes to hand, the same for the same number: ground, rooms and walls where chance has them, and a bed. */
    static RoomSnapshot chance(long number){
        var home=new CopiedHomes();var chance=new Random(number);
        var solid=List.of(Blocks.STONE,Blocks.OAK_PLANKS,Blocks.GRAVEL,Blocks.SAND,Blocks.GLASS,Blocks.COBBLESTONE,Blocks.DIRT,Blocks.IRON_BARS,Blocks.OAK_FENCE,Blocks.COBBLESTONE_WALL,Blocks.OAK_SLAB,Blocks.OAK_STAIRS,Blocks.BOOKSHELF,Blocks.WATER,Blocks.LAVA,Blocks.CHEST,Blocks.GLASS_PANE,Blocks.OAK_LEAVES,Blocks.COBWEB,Blocks.POWDER_SNOW);
        int top=chance.nextInt(10)-6;if(chance.nextInt(5)>0)home.box(-8,-8,-8,7,top,7,solid.get(chance.nextInt(7)));
        for(int i=0;i<4+chance.nextInt(7);i++){
            int x=chance.nextInt(14)-8,y=chance.nextInt(9)-6,z=chance.nextInt(14)-8,w=2+chance.nextInt(9),h=2+chance.nextInt(5),d=2+chance.nextInt(9);
            home.box(x,y,z,x+w,y+h,z+d,solid.get(chance.nextInt(solid.size())));if(chance.nextInt(4)>0)home.box(x+1,y+1,z+1,x+w-1,y+h-1,z+d-1,Blocks.AIR);
        }
        for(int i=0;i<160;i++)home.set(chance.nextInt(16)-8,chance.nextInt(14)-8,chance.nextInt(16)-8,solid.get(chance.nextInt(solid.size())).defaultBlockState());
        // Whoever slept there had their head clear, and got into the bed from somewhere.
        home.box(0,0,0,0,1,1,Blocks.AIR);home.bed();if(chance.nextInt(3)>0)home.box(-1,0,0,-1,1,1,Blocks.AIR);
        if(chance.nextBoolean())home.door(chance.nextInt(9)-4,0,2+chance.nextInt(4),Direction.from2DDataValue(chance.nextInt(4)));
        return home.build();
    }
    final RoomSnapshot build(){return cells.build(0,0,0);}
    static RoomSnapshot of(Kind kind){
        var home=new CopiedHomes();
        switch(kind){case CELL->home.cell();case COTTAGE->home.cottage();case UPSTAIRS->home.upstairs();case FIELD->home.field();case LAKEBED->home.lakebed();case BEACH->home.beach();}
        return home.build();
    }
    /** The House's record of the old man's copies of these homes, each its reader's, in the order they are given: slept in and taken; laid already or still to be laid. */
    static CompoundTag record(Map<UUID,RoomSnapshot> homes,boolean laid){
        var list=new ListTag();
        homes.forEach((reader,home)->{
            var copy=new CompoundTag();copy.putUUID("Reader",reader);copy.putString("Place",LabyrinthPlace.OLD_CABIN.id());copy.putInt("Index",list.size());copy.putLong("Bed",BlockPos.ZERO.asLong());copy.putLong("Day",0);
            copy.putInt("CaptureCursor",256);copy.putInt("BuildCursor",laid?home.blockCount():0);copy.putBoolean("Captured",true);copy.putBoolean("Built",laid);copy.put("Snapshot",home.save());copy.put("Meta",new CompoundTag());copy.put("Entities",new ListTag());list.add(copy);
        });
        var record=new CompoundTag();record.put("Copies",list);record.putInt("NextIndex",list.size());record.put("Readers",new ListTag());return record;
    }
    /** The same for one home, for a client's pictures. */
    public static CompoundTag record(Kind kind,UUID reader){return record(Map.of(reader,of(kind)),false);}
}
