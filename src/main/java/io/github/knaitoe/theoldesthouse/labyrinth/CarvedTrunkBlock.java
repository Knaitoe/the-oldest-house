package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * The tree of the hollow, at the height Father reaches: with the rabbit he cuts into it, or still in its bark (0.4.846; HolyRabbit.carve). The letters over
 * it are the prop {@link LiteraryPropBlock.Kind#TRUNK_MARK}, cut at stage 0 and bare at stage {@link #BARE}. Whoever takes the piece home has it cut.
 */
public final class CarvedTrunkBlock extends Block {
    public static final BooleanProperty CUT=BooleanProperty.create("cut");
    public static final int BARE=1;

    public CarvedTrunkBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(CUT,true));}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(CUT);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState();}
}
