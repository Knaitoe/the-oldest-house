package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.804, the closing fire doors (FireDoors): what stands in a side bay to hold a door with. {@code BOX}, a box of door wedges;
 * {@code EXTINGUISHER}, a fire extinguisher on its bracket; {@code CHAIR}, a stacking chair. {@code LEFT} is how many are still there.
 * Right-clicked, one is taken.
 */
public final class WedgeStoreBlock extends Block {
    public static final MapCodec<WedgeStoreBlock> CODEC = simpleCodec(WedgeStoreBlock::new);
    public enum Kind implements StringRepresentable {
        BOX, EXTINGUISHER, CHAIR;
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }
    public static final EnumProperty<Kind> KIND = EnumProperty.create("kind", Kind.class);
    public static final IntegerProperty LEFT = IntegerProperty.create("left", 0, 2);
    private static final VoxelShape BOX = box(3, 0, 3, 13, 6, 13), EXTINGUISHER = box(0, 2, 5, 6, 14, 11), CHAIR = box(2, 0, 2, 14, 16, 14), LOW = box(0, 0, 0, 16, 1, 16);

    public WedgeStoreBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(KIND, Kind.BOX).setValue(LEFT, 2));
    }
    @Override protected MapCodec<? extends Block> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(KIND, LEFT); }
    public static BlockState of(Kind kind, int left) { return OrdinaryHallRegistry.WEDGE_STORE.get().defaultBlockState().setValue(KIND, kind).setValue(LEFT, Math.max(0, Math.min(2, left))); }
    public static BlockState full(Kind kind) { return of(kind, kind == Kind.BOX ? 2 : 1); }
    public static boolean is(BlockState state) { return state.getBlock() instanceof WedgeStoreBlock; }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos at, CollisionContext context) {
        return switch (s.getValue(KIND)) {
            case BOX -> BOX;
            case EXTINGUISHER -> s.getValue(LEFT) > 0 ? EXTINGUISHER : LOW;
            case CHAIR -> s.getValue(LEFT) > 0 ? CHAIR : LOW;
        };
    }
    @Override protected VoxelShape getCollisionShape(BlockState s, BlockGetter level, BlockPos at, CollisionContext context) { return getShape(s, level, at, context); }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos at, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (level instanceof ServerLevel server && player instanceof ServerPlayer reader && FireDoors.take(server, at, reader)) return InteractionResult.CONSUME;
        return InteractionResult.PASS;
    }
}
