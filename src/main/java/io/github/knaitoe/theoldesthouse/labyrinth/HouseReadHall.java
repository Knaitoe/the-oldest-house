package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPropBlock.Part;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.782, Further Down (the owner's design, December 6): the seventh quiet room, an apartment hall of seven doors that teaches
 * knocking. The reader comes in at the south end; the doors run north along both walls to the silent door at the far end, and past it
 * a small dark space is the way on.
 */
public final class HouseReadHall {
    private HouseReadHall(){}
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    /** The hall's walls stand at x = ±{@link #HALF}; its far wall, with the silent door in it, at z = {@link #END}. */
    public static final int HALF=3,END=-40;
    /** The silent door: the way on. */
    public static final BlockPos EXIT=new BlockPos(0,0,END);
    /**
     * The hall has no written note: the owner's draft keeps it out of what the House reads of the reader. The quiet rooms' note spot
     * is an empty cell by the way in, so nothing is ever written there.
     */
    public static final BlockPos NOTE_AT=new BlockPos(2,2,1);

    /** The six apartment doors, in the order the reader passes them. */
    public enum Flat {
        KID(-3,-1),MUSIC(3,-7),DOG(-3,-13),TELEVISION(3,-19),WATER(-3,-25),WOMAN(3,-31);
        public final BlockPos door;
        Flat(int x,int z){door=new BlockPos(x,0,z);}
        /** The door block's facing: out of the hall, so that its leaf sits flush with the hall's wall. */
        public Direction facing(){return door.getX()<0?Direction.WEST:Direction.EAST;}
        /** The hall-side cell in front of the door, where its light, peephole and lamp are. */
        public BlockPos foot(){return door.relative(facing().getOpposite());}
        public String key(){return name().toLowerCase(Locale.ROOT);}
    }

    public static AABB bounds(BlockPos b){return new AABB(b.getX()-4,b.getY()-3,b.getZ()-45,b.getX()+5,b.getY()+7,b.getZ()+6);}

    static void build(ServerLevel l,BlockPos b){
        BuildBlocks.box(l,b.offset(-4,-3,-45),b.offset(4,6,5),Blocks.AIR.defaultBlockState(),F);
        BlockState wall=HouseReadRegistry.PANELS.get().defaultBlockState(),floor=HouseReadRegistry.CARPET.get().defaultBlockState(),ceiling=HouseReadRegistry.CEILING_TILE.get().defaultBlockState();
        var door=HouseReadRegistry.PANEL_DOOR.get();
        HouseReadRemainingRooms.shell(l,b,HALF,END,wall,floor,ceiling,door);
        // Past the silent door, a small dark space: three wide, three deep, three high.
        BuildBlocks.box(l,b.offset(-2,-1,END-4),b.offset(2,3,END-1),wall,F);
        BuildBlocks.box(l,b.offset(-1,0,END-3),b.offset(1,2,END-1),Blocks.AIR.defaultBlockState(),F);
        BuildBlocks.box(l,b.offset(-1,-1,END-3),b.offset(1,-1,END-1),floor,F);
        HouseReadRooms.door(l,b,EXIT,door,Direction.NORTH);
        for(var flat:Flat.values())HouseReadRooms.door(l,b,flat.door,door,flat.facing());
        // Every door has a peephole at eye height and a lamp over it. The peepholes start lit, but the silent door's.
        for(var flat:Flat.values()){fit(l,b,flat.foot().above(),Part.PEEPHOLE,flat.facing().getOpposite());fit(l,b,flat.foot().above(3),Part.HALL_LAMP,flat.facing().getOpposite());}
        fit(l,b,EXIT.south().above(),HouseReadRooms.part(Part.PEEPHOLE).setValue(HorizontalDirectionalBlock.FACING,Direction.SOUTH).setValue(HouseReadPropBlock.TURNED,true));
        fit(l,b,EXIT.south().above(3),Part.HALL_LAMP,Direction.SOUTH);
        // What leaks out under them: lamplight under the music and the dog, the television's blue, the water door's dry gap, and the
        // kid's carving low on theirs. Nothing under the old woman's door or the silent door.
        fit(l,b,Flat.MUSIC.foot(),Part.UNDER_LIGHT,Flat.MUSIC.facing().getOpposite());fit(l,b,Flat.DOG.foot(),Part.UNDER_LIGHT,Flat.DOG.facing().getOpposite());
        fit(l,b,Flat.TELEVISION.foot(),Part.UNDER_BLUE,Flat.TELEVISION.facing().getOpposite());fit(l,b,Flat.WATER.foot(),Part.UNDER_WATER,Flat.WATER.facing().getOpposite());
        fit(l,b,Flat.KID.foot(),Part.CARVING,Flat.KID.facing().getOpposite());
    }
    private static void fit(ServerLevel l,BlockPos b,BlockPos at,Part part,Direction facing){fit(l,b,at,HouseReadRooms.part(part).setValue(HorizontalDirectionalBlock.FACING,facing));}
    private static void fit(ServerLevel l,BlockPos b,BlockPos at,BlockState state){BuildBlocks.set(l,b.offset(at),state,F);}

    /** The apartment door a registered door is, in a reader's hall. */
    public static @Nullable Flat flat(LabyrinthData.Door door){
        int at=door.id.lastIndexOf("/apartment_");if(at<0||!door.id.contains("/"+HouseReadSites.Room.FURTHER_DOWN.key()+"/"))return null;
        String key=door.id.substring(at+"/apartment_".length());for(var flat:Flat.values())if(flat.key().equals(key))return flat;return null;
    }

    static void tick(ServerPlayer p,BlockPos b,CompoundTag visit,int age){}
}
