package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.801, the Delivery Passage (DeliveryPassage): a roll cage on its wheels, two blocks high, stacked with taped boxes. The top box
 * of each carries a printed picture of what is in it, on the side that faces {@code FACING}. Right-clicked, it is pushed a block away
 * from the reader; right-clicked crouching, pulled a block towards them.
 */
public final class DeliveryCageBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<DeliveryCageBlock> CODEC = simpleCodec(DeliveryCageBlock::new);
    /** What the boxes on a cage say they hold, and what stands in the room at the end. */
    public enum Picture implements StringRepresentable {
        LAMP, ARMCHAIR, CLOCK, KETTLE, RUG, STANDARD_LAMP;
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }
    public static final EnumProperty<Picture> PICTURE = EnumProperty.create("picture", Picture.class);
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    /** DP-03: the cage stands here, collision and all, but is not drawn while it is seen rolling in from the cell it left. */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty ROLLING = net.minecraft.world.level.block.state.properties.BooleanProperty.create("rolling");
    private static final VoxelShape LOWER = Shapes.or(box(1, 0, 1, 15, 16, 15)), UPPER = box(1, 0, 1, 15, 14, 15);

    public DeliveryCageBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(HALF, DoubleBlockHalf.LOWER).setValue(PICTURE, Picture.LAMP).setValue(ROLLING, false));
    }
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING, HALF, PICTURE, ROLLING); }
    public static BlockState of(Picture picture, DoubleBlockHalf half) {
        return OrdinaryHallRegistry.CAGE.get().defaultBlockState().setValue(PICTURE, picture).setValue(HALF, half);
    }
    public static boolean is(BlockState state) { return state.getBlock() instanceof DeliveryCageBlock; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos at, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? LOWER : UPPER;
    }
    @Override protected net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
        return state.getValue(ROLLING) ? net.minecraft.world.level.block.RenderShape.INVISIBLE : net.minecraft.world.level.block.RenderShape.MODEL;
    }
    @Override protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos at) { return Shapes.empty(); }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos at, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (level instanceof ServerLevel server && player instanceof ServerPlayer reader) DeliveryPassage.handle(server, at, reader);
        return InteractionResult.CONSUME;
    }
}
