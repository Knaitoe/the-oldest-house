package io.github.knaitoe.theoldesthouse.mixin;

import io.github.knaitoe.theoldesthouse.labyrinth.Unspoiled;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 0.4.830: a shot does no harm to what stands on the House's own ground.
 * <p>
 * A jar breaks when it is shot at, and so do a chorus flower and, under a trident, a stone icicle; none of them asks the event that keeps
 * the House's walls whole, but each asks the shot itself whether it may touch what it struck. The one weapon the House lets in may be a
 * bow or a trident. The arrow stays in the jar, as it does in any wall.
 */
@Mixin(Projectile.class)
public abstract class HarmlessShotMixin {
    @Inject(method="mayInteract",at=@At("HEAD"),cancellable=true)
    private void houseStaysWhole(Level level,BlockPos at,CallbackInfoReturnable<Boolean> answer){if(level instanceof ServerLevel l&&Unspoiled.holds(l,at))answer.setReturnValue(false);}
}
