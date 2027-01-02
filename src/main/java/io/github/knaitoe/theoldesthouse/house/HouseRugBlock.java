package io.github.knaitoe.theoldesthouse.house;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * A rug of several blocks with one border round the outside of it.
 * The great room's was the first (0.4.827), the study's and the bedrooms' followed (0.4.850). One laid before that holds only middle
 * pieces, the weave without the border, until {@link HouseRugs#renewOnce} has seen to it.
 */
public final class HouseRugBlock extends CarpetBlock {
    public static final MapCodec<HouseRugBlock> CODEC = simpleCodec(HouseRugBlock::new);

    public HouseRugBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(RugFloorBlock.RIM, RugFloorBlock.Rim.CENTER));
    }

    @Override
    public MapCodec<? extends CarpetBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RugFloorBlock.RIM);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation by) {
        return state.setValue(RugFloorBlock.RIM, state.getValue(RugFloorBlock.RIM).turned(by));
    }
}
