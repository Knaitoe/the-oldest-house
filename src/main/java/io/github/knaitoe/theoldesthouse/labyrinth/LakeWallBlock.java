package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * 0.4.830: the walls of the drowned house's rooms (docs/LAKE_HOUSE_0_4_830.md): wainscot in the lowest row, paper over it, a cornice along the ceiling. A wall
 * between two rooms has it on both sides; the brick of an outer wall is {@link Lined} on the side it faces.
 */
public class LakeWallBlock extends Block {
    public static final MapCodec<LakeWallBlock> CODEC=simpleCodec(LakeWallBlock::new);
    public enum Row implements StringRepresentable {
        LOW,MIDDLE,HIGH;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
        /** The row of a wall five high whose lowest cell is at the height `foot`. */
        static Row of(int y,int foot){return y<=foot?LOW:y>=foot+4?HIGH:MIDDLE;}
    }
    public static final EnumProperty<Row> ROW=EnumProperty.create("row",Row.class);
    public LakeWallBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(ROW,Row.MIDDLE));}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(ROW);}
    /** Set by hand, the first row over a floor has the wainscot, and the one under a ceiling the cornice. */
    private static BlockState row(BlockState s,BlockPlaceContext c){
        var l=c.getLevel();var under=c.getClickedPos().below();var over=c.getClickedPos().above();var foot=l.getBlockState(under);
        if(!foot.hasProperty(ROW)&&foot.isFaceSturdy(l,under,Direction.UP))return s.setValue(ROW,Row.LOW);
        return s.setValue(ROW,foot.hasProperty(ROW)&&l.getBlockState(over).isFaceSturdy(l,over,Direction.DOWN)?Row.HIGH:Row.MIDDLE);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){return row(defaultBlockState(),c);}

    /** The drowned brick, papered on the one side that is in a room. */
    public static final class Lined extends HorizontalDirectionalBlock {
        public static final MapCodec<Lined> CODEC=simpleCodec(Lined::new);
        public Lined(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(ROW,Row.MIDDLE));}
        @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,ROW);}
        /** Set by hand, its papered side looks at whoever set it. */
        @Override public BlockState getStateForPlacement(BlockPlaceContext c){return row(defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite()),c);}
    }
}
