package io.github.knaitoe.theoldesthouse.house;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * A rug of several blocks with one border round the outside of it.
 * A rug laid before 0.4.827 holds only middle pieces: the weave without the border.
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
}
