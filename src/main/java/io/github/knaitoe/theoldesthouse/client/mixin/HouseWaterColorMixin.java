package io.github.knaitoe.theoldesthouse.client.mixin;

import io.github.knaitoe.theoldesthouse.client.HouseWaters;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 0.4.830: water out of doors in the House has the color of the place it lies in (client.HouseWaters), not one biome's for all of them. */
@Mixin(BiomeColors.class)
public abstract class HouseWaterColorMixin {
    @Inject(method="getAverageWaterColor",at=@At("HEAD"),cancellable=true)
    private static void theOldestHouse$itsOwnWater(BlockAndTintGetter level,BlockPos at,CallbackInfoReturnable<Integer> cir){
        int color=HouseWaters.at(at);if(color!=HouseWaters.OWN)cir.setReturnValue(color);
    }
}
