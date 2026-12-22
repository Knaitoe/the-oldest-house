package io.github.knaitoe.theoldesthouse.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import java.util.Queue;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 0.4.826: a world can be closed, and saved with a flush, while some of it is still being made (docs/PROJECT_REVIEW_2026_12_22.md).
 * <p>
 * A chunk that is to go, but still lends itself to a neighbor being made, puts its own unloading back in the queue it is being taken from.
 * Closing a world empties that queue with no limit of time, on the one thread that would finish the neighbor, so it went round for good:
 * "Saving world" stayed on the screen, or the server had to be killed, and what had not been saved by then was lost. The House builds ahead
 * of its readers, so there is often land in the making when a reader leaves. In one pass, each unloading that was waiting when the pass began
 * is now asked once; what is put back waits for the next pass, and the game makes its chunks between the two.
 * <p>
 * Not required: another mod may have rewritten how chunks are unloaded, and then this has nothing to mend.
 */
@Mixin(ChunkMap.class)
public abstract class UnloadOnceMixin {
    @WrapOperation(method="processUnloads",at=@At(value="INVOKE",target="Ljava/util/Queue;poll()Ljava/lang/Object;"),require=0)
    private Object houseAsksEachOnce(Queue<?> waiting,Operation<Object> poll,@Share("houseAsked") LocalIntRef asked,@Share("houseWaiting") LocalIntRef most){
        if(asked.get()==0)most.set(waiting.size());
        if(asked.get()>=most.get())return null;
        asked.set(asked.get()+1);return poll.call(waiting);
    }
}
