package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * 0.4.841 (docs/HALLS_0_4_841.md): the casing round a door, let into the wall the door stands in. Each piece is a whole block of that
 * wall's own paper, paint or tile ({@link #WALL}), with a painted board three pixels wide along the door's edge and a painted lining
 * in the opening. {@link #FACING} is the side the room lies on; {@link #CUT} is which piece of the casing it is, left and right as
 * somebody sees them who faces the door. The frames round the Wheel's doors and the long bedroom hall's had been whole blocks of pale
 * wood, and read as patches of another wallpaper. Drawn by tools/draw_ordinary_hall_art.py.
 */
public final class DoorCasingBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<DoorCasingBlock> CODEC=simpleCodec(DoorCasingBlock::new);
    /** The wall the casing is let into: the long bedroom hall's sprigged paper and the dado under it, the seven rooms of the Wheel, and the piece of a room at the end of the escape (0.4.853). */
    public enum Wall implements StringRepresentable {
        SPRIG,SPRIG_DADO,HALL,NURSERY,CHILD,TEEN,APARTMENT,HOSPITAL,MOTHER,COLLAPSE;
        @Override public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public enum Cut implements StringRepresentable {
        JAMB_LEFT,JAMB_RIGHT,CORNER_LEFT,CORNER_RIGHT,HEAD;
        @Override public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Wall> WALL=EnumProperty.create("wall",Wall.class);
    public static final EnumProperty<Cut> CUT=EnumProperty.create("cut",Cut.class);
    public DoorCasingBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(WALL,Wall.SPRIG).setValue(CUT,Cut.HEAD));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,WALL,CUT);}
    public static BlockState of(Wall wall,Cut cut,Direction facing){return OrdinaryHallRegistry.CASING.get().defaultBlockState().setValue(WALL,wall).setValue(CUT,cut).setValue(FACING,facing);}
    /**
     * The casing round a door two blocks high whose lower half stands at {@code door}, in a wall seen from the side {@code facing}: two
     * blocks up either side of it, the corners, and the head between them. The lowest block of each side may lie in a wall of its own
     * (a dado): {@code foot}.
     */
    public static void round(BiConsumer<BlockPos,BlockState> set,BlockPos door,Direction facing,Wall foot,Wall wall){
        var left=facing.getClockWise();var right=facing.getCounterClockWise();
        for(int y=0;y<=1;y++){var here=y==0?foot:wall;set.accept(door.relative(left).above(y),of(here,Cut.JAMB_LEFT,facing));set.accept(door.relative(right).above(y),of(here,Cut.JAMB_RIGHT,facing));}
        set.accept(door.relative(left).above(2),of(wall,Cut.CORNER_LEFT,facing));set.accept(door.relative(right).above(2),of(wall,Cut.CORNER_RIGHT,facing));
        set.accept(door.above(2),of(wall,Cut.HEAD,facing));
    }
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
}
