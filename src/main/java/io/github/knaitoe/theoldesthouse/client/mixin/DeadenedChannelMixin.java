package io.github.knaitoe.theoldesthouse.client.mixin;

import com.mojang.blaze3d.audio.Channel;
import io.github.knaitoe.theoldesthouse.client.EndingKeepsakeClient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 0.4.816: while the burnt fuse deadens its keeper (EndingKeepsakeClient), every sound they hear goes through a low-pass filter, as if
 * through thick plaster. Each channel takes the filter as it starts, and a playing one at its next stream or volume update.
 */
@Mixin(Channel.class)
public abstract class DeadenedChannelMixin {
    @Shadow @Final private int source;
    @Unique private int theOldestHouse$filter=-1;
    @Unique private void theOldestHouse$deaden(){int want=EndingKeepsakeClient.filter();if(want!=theOldestHouse$filter){theOldestHouse$filter=want;EndingKeepsakeClient.apply(source,want);}}
    @Inject(method="play",at=@At("HEAD")) private void theOldestHouse$play(CallbackInfo ci){theOldestHouse$deaden();}
    @Inject(method="updateStream",at=@At("HEAD")) private void theOldestHouse$stream(CallbackInfo ci){theOldestHouse$deaden();}
    @Inject(method="setVolume",at=@At("HEAD")) private void theOldestHouse$volume(float volume,CallbackInfo ci){theOldestHouse$deaden();}
}
