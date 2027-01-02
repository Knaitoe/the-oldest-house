package io.github.knaitoe.theoldesthouse.labyrinth;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
/** Four short pieces meeting at a knot, rather than a glowing navigation line. */
public final class TrailLineBlock extends Block {
    public static final MapCodec<TrailLineBlock> CODEC=simpleCodec(TrailLineBlock::new);
    public TrailLineBlock(BlockBehaviour.Properties properties) {
        super(properties);registerDefaultState(stateDefinition.any()
                .setValue(BlockStateProperties.NORTH,false).setValue(BlockStateProperties.SOUTH,false)
                .setValue(BlockStateProperties.EAST,false).setValue(BlockStateProperties.WEST,false));
    }
    @Override public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,net.minecraft.world.level.BlockGetter level,
            net.minecraft.core.BlockPos pos,net.minecraft.world.phys.shapes.CollisionContext context) {
        return Block.box(0,0,0,16,.2,16);
    }
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    /** 0.4.854: a string runs on along the same way in the hall laid behind a door. */
    @Override protected BlockState rotate(BlockState s,net.minecraft.world.level.block.Rotation r){var out=s;for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL)out=out.setValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(r.rotate(side)),s.getValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(side)));return out;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
        builder.add(BlockStateProperties.NORTH,BlockStateProperties.SOUTH,BlockStateProperties.EAST,BlockStateProperties.WEST);
    }
}
