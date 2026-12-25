package io.github.knaitoe.theoldesthouse.client.mixin;

import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.LateLight;
import java.util.Deque;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** In the House's own dimensions, what is built while a client's light still waits is lit as it stands (LateLight). */
@Mixin(ClientLevel.class)
public abstract class LateLightMixin {
    @Shadow @Final private Deque<Runnable> lightUpdateQueue;
    @Unique private final LateLight theOldestHouse$late = new LateLight();

    @Inject(method = "setServerVerifiedBlockState", at = @At("TAIL"))
    private void theOldestHouse$told(BlockPos at, BlockState state, int flags, CallbackInfo callback) {
        if (HouseDimensions.isHouseDimension(((ClientLevel) (Object) this).dimension())) theOldestHouse$late.told(at, !lightUpdateQueue.isEmpty());
    }

    @Inject(method = "pollLightUpdates", at = @At("TAIL"))
    private void theOldestHouse$frame(CallbackInfo callback) {
        theOldestHouse$late.frame(((ClientLevel) (Object) this).getLightEngine(), !lightUpdateQueue.isEmpty());
    }
}
