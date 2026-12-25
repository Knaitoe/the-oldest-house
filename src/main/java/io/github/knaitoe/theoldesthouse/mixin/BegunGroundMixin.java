package io.github.knaitoe.theoldesthouse.mixin;

import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 0.4.835: ground the game has only begun is not written to disk.
 * <p>
 * For every chunk it makes, the game begins all the others up to eleven chunks away, only to ask whether a village or the like reaches over
 * from there. That is some seven hundred of them round a room of the House that stands on fifty. When the room was let go each was written
 * down, though there was nothing in it, and the House's interior is 4,064 blocks tall: two or three thousandths of a second apiece, on the
 * server's own thread. While the House built ahead more than two thousand soon waited their turn. Then the game takes no rest: it wrote two
 * hundred of them in a single tick, over half a second, again and again.
 * <p>
 * The game itself leaves out an empty chunk as long as it has not asked that question of it. In the House's dimensions it now leaves it out
 * as well when it has asked and the answer was no. Asking again costs next to nothing and gives the same answer.
 * <p>
 * Not required: another mod may write chunks its own way, and then it is only as slow as it was.
 */
@Mixin(ChunkMap.class)
public abstract class BegunGroundMixin {
    @Shadow @Final ServerLevel level;

    @Inject(method="save(Lnet/minecraft/world/level/chunk/ChunkAccess;)Z",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/chunk/ChunkAccess;setUnsaved(Z)V",shift=At.Shift.AFTER),cancellable=true,require=0)
    private void houseLeavesOutWhatIsOnlyBegun(ChunkAccess chunk,CallbackInfoReturnable<Boolean> written){
        if(HouseDimensions.isHouseDimension(level.dimension())&&chunk.getPersistedStatus().isBefore(ChunkStatus.STRUCTURE_REFERENCES)
                &&chunk.getAllStarts().values().stream().noneMatch(StructureStart::isValid))written.setReturnValue(false);
    }
}
