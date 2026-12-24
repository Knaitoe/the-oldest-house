package io.github.knaitoe.theoldesthouse.client.mixin;

import io.github.knaitoe.theoldesthouse.client.PeopleLightsSleep;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 0.4.830: the game draws a sleeper along the bed they are in. In the People Lights house they lie where the story laid them, in no bed of the game's, and it drew them all to the west. */
@Mixin(LivingEntity.class)
public abstract class PeopleLightsBedMixin {
    @Inject(method="getBedOrientation",at=@At("HEAD"),cancellable=true)
    private void people$alongTheirOwn(CallbackInfoReturnable<Direction> cir){
        var me=(LivingEntity)(Object)this;if(!me.level().isClientSide)return;
        var head=PeopleLightsSleep.head(me);if(head!=null)cir.setReturnValue(head);
    }
}
