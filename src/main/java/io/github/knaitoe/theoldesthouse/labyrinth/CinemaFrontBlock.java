package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.839: the face the Polaroid Trail's cinema turns to the yard (docs/UNFINISHED_CORNERS_0_4_839.md), drawn by tools/draw_cinema_front.py. The doors and the
 * ticket window are let into the wall and drawn from both sides, and as closed as the rest of it; the poster cases hang on it; the canopy sticks out over them
 * with its letter board (seven cells, counted from the left of whoever reads it), and the name stands on top (five). A piece looks toward FACING.
 */
public final class CinemaFrontBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<CinemaFrontBlock> CODEC=simpleCodec(CinemaFrontBlock::new);
    public enum Kind implements StringRepresentable {
        DOOR,DOOR_TOP,BOOTH,BOOTH_TOP,CANOPY,BOARD_A,BOARD_B,BOARD_C,BOARD_D,BOARD_E,BOARD_F,BOARD_G,CASE,CASE_TOP,EMPTY_CASE,EMPTY_CASE_TOP,NAME_A,NAME_B,NAME_C,NAME_D,NAME_E;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
        /** Part of the building itself, nothing to be seen through or past. */
        boolean whole(){return ordinal()<=BOARD_G.ordinal();}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public CinemaFrontBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.DOOR).setValue(FACING,Direction.NORTH));}
    public static BlockState of(Kind kind,Direction facing){return PolaroidRegistry.FRONT.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,FACING);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        var kind=s.getValue(KIND);if(kind.whole())return Shapes.block();
        return kind.ordinal()<Kind.NAME_A.ordinal()?PolaroidBlock.box(s.getValue(FACING),0,0,14,16,16,16):PolaroidBlock.box(s.getValue(FACING),0,0,7,16,15,9);
    }
    @Override protected VoxelShape getOcclusionShape(BlockState s,BlockGetter l,BlockPos p){return s.getValue(KIND).whole()?Shapes.block():Shapes.empty();}
    @Override protected boolean propagatesSkylightDown(BlockState s,BlockGetter l,BlockPos p){return !s.getValue(KIND).whole();}
}
