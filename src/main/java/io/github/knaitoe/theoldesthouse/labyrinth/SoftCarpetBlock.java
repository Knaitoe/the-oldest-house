package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.802, the Soft Landing (SoftLanding): the corridor's carpet, laid as the floor's top. Over a joist it holds; over nothing it sags
 * under a reader and tears (SoftLanding.tick). {@code DIMPLED}: something dropped on it sank there, and it stays lower and darker.
 * {@code ROLLED}: its edge by the wall {@code FACING} has been lifted and turned back, showing what is under its row; {@code LIFTED}: the
 * rest of that row, turned back with it, so nothing covers what is underneath. Both come down again after {@link SoftLanding#LIFT}.
 */
public final class SoftCarpetBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<SoftCarpetBlock> CODEC = simpleCodec(SoftCarpetBlock::new);
    public enum Lay implements StringRepresentable {
        FLAT, SAG, DIMPLED, ROLLED, LIFTED;
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }
    public static final EnumProperty<Lay> LAY = EnumProperty.create("lay", Lay.class);
    private static final VoxelShape FLAT = box(0, 15, 0, 16, 16, 16), LOW = box(0, 14, 0, 16, 15, 16);

    public SoftCarpetBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LAY, Lay.FLAT));
    }
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING, LAY); }
    public static BlockState of(Lay lay, Direction wall) { return OrdinaryHallRegistry.CARPET.get().defaultBlockState().setValue(LAY, lay).setValue(FACING, wall); }
    public static boolean is(BlockState state) { return state.getBlock() instanceof SoftCarpetBlock; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos at, CollisionContext context) {
        return switch (state.getValue(LAY)) {
            case FLAT -> FLAT;
            case SAG, DIMPLED -> LOW;
            case ROLLED -> box(0, 15, 0, 16, 16, 16);
            case LIFTED -> Shapes.empty();
        };
    }
    @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos at, CollisionContext context) {
        return state.getValue(LAY) == Lay.LIFTED || state.getValue(LAY) == Lay.ROLLED ? Shapes.empty() : getShape(state, level, at, context);
    }
    @Override protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos at) { return Shapes.empty(); }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos at, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        return level instanceof ServerLevel server && SoftLanding.lift(server, at) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }
    @Override protected void tick(BlockState state, ServerLevel level, BlockPos at, RandomSource random) {
        var lay = state.getValue(LAY);
        if (lay == Lay.SAG) {
            level.setBlock(at, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            level.playSound(null, at, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1F, .55F);
            level.playSound(null, at, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, .7F, .6F);
        } else if (lay == Lay.ROLLED || lay == Lay.LIFTED) {
            level.setBlock(at, state.setValue(LAY, SoftLanding.down(level, at)), 3);
            if (lay == Lay.ROLLED) level.playSound(null, at, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, .6F, .7F);
        }
    }
}
