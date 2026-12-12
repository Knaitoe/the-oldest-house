package io.github.knaitoe.theoldesthouse.mixin;

import io.github.knaitoe.theoldesthouse.labyrinth.NotYet;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 0.4.664, Not Yet: lying on the machine's table or on one of its cots is never sleeping long enough to pass the night. The game counts
 * every sleeper in a level towards skipping it, and would wake everyone lying in the ward when it did. 0.4.772: nor is lying across Lowry
 * Transfer's chairs (UntilEvening), whose nights are its own. 0.4.814: nor
 * is a guest bed at the guesthouse (OffSeason), whose nights are its own too.
 */
@Mixin(Player.class)
public abstract class NotYetSleepMixin {
    @Inject(method="isSleepingLongEnough",at=@At("HEAD"),cancellable=true)
    private void house$notOnTheMachine(CallbackInfoReturnable<Boolean> cir){
        if(NotYet.onMachineBed((Player)(Object)this)||io.github.knaitoe.theoldesthouse.labyrinth.LowryBlock.lying((Player)(Object)this)||io.github.knaitoe.theoldesthouse.labyrinth.OffSeason.inGuestBed((Player)(Object)this))cir.setReturnValue(false);
    }
}
