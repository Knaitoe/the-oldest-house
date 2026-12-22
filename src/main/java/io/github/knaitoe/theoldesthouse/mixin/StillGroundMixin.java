package io.github.knaitoe.theoldesthouse.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 0.4.826: what the House has built stays as it was built. The game wears slowly at any ground somebody stays near: it dries tilled earth,
 * spreads grass and vines, ripens what is planted, lets lava light what stands by it. Two of the House's fields were bare earth a few
 * minutes after a reader came to them. In the House's own dimensions only the House's own things take that turn, such as a ward lamp
 * that drops out; what a story grows, it grows itself.
 */
@Mixin(ServerLevel.class)
public abstract class StillGroundMixin {
    @WrapWithCondition(method="tickChunk",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/state/BlockState;randomTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"))
    private boolean houseKeepsBlocks(BlockState state,ServerLevel level,BlockPos at,RandomSource random){
        return !HouseDimensions.isHouseDimension(level.dimension())||BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals(TheOldestHouse.MOD_ID);
    }
    @WrapWithCondition(method="tickChunk",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/material/FluidState;randomTick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"))
    private boolean houseKeepsFluids(FluidState state,Level level,BlockPos at,RandomSource random){return !HouseDimensions.isHouseDimension(level.dimension());}
}
