package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 0.4.803, the Room Above (RoomAbove): the old lath and plaster of the low corridor's ceiling, which is the floor of the room over
 * it. {@code CRACKED} where somebody overhead has stood long enough. Right-clicked from below, it is knocked on.
 */
public final class LathCeilingBlock extends Block {
    public static final MapCodec<LathCeilingBlock> CODEC = simpleCodec(LathCeilingBlock::new);
    public static final BooleanProperty CRACKED = BooleanProperty.create("cracked");
    public LathCeilingBlock(Properties properties) { super(properties); registerDefaultState(stateDefinition.any().setValue(CRACKED, false)); }
    @Override protected MapCodec<? extends Block> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(CRACKED); }
    public static BlockState of(boolean cracked) { return OrdinaryHallRegistry.LATH.get().defaultBlockState().setValue(CRACKED, cracked); }
    public static boolean is(BlockState state) { return state.getBlock() instanceof LathCeilingBlock; }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos at, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (level instanceof ServerLevel server && player instanceof ServerPlayer reader && RoomAbove.knock(server, at, reader)) return InteractionResult.CONSUME;
        return InteractionResult.PASS;
    }
}
