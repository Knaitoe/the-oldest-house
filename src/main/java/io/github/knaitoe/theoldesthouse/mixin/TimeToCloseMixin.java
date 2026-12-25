package io.github.knaitoe.theoldesthouse.mixin;

import net.minecraft.Util;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.TimeUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 0.4.832: a world can be closed however much of it is still being made. {@link UnloadOnceMixin} is the other half of this.
 * <p>
 * As a world closes, the game goes round and round until no chunk has work left, and gives each round a millisecond from its beginning.
 * First it looks at every chunk that is to go; the ones still being made get on only in what is left of that millisecond, on this same
 * thread. With twenty thousand of them, or a few thousand on a slow machine, the looking alone takes longer. Then nothing gets on, and it
 * went round for good: "Saving world" stayed on the screen. Now what is being made has as long in each round as the looking took.
 * <p>
 * Not required: another mod may have rewritten how a world is closed, and then this has nothing to mend.
 */
@Mixin(MinecraftServer.class)
public abstract class TimeToCloseMixin {
    @Shadow protected long nextTickTimeNanos;
    @Shadow private long delayedTasksMaxNextTickTimeNanos;
    @Inject(method="stopServer",at=@At(value="INVOKE",target="Lnet/minecraft/server/MinecraftServer;waitUntilNextTick()V"),require=0)
    private void houseLeavesTime(CallbackInfo ci){
        long now=Util.getNanos(),began=nextTickTimeNanos-TimeUtil.NANOSECONDS_PER_MILLISECOND;
        nextTickTimeNanos=delayedTasksMaxNextTickTimeNanos=now+Math.max(TimeUtil.NANOSECONDS_PER_MILLISECOND,now-began);
    }
}
