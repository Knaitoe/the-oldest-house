package io.github.knaitoe.theoldesthouse.client.mixin;

import io.github.knaitoe.theoldesthouse.client.HouseDoorSwingClient;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * While one of the House's outside doors swings (client.HouseDoorSwingClient draws it), its two halves are left out of the
 * section mesh: the section compiler reads them as air. Only the drawing changes; the level keeps the real door, so the
 * doorway still stops anyone walking into it.
 */
@Mixin(SectionCompiler.class)
public abstract class HouseDoorSwingMixin {
    @Redirect(method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState theOldestHouse$leaveOutSwingingDoor(RenderChunkRegion region, BlockPos pos) {
        BlockState state = region.getBlockState(pos);
        return HouseDoorSwingClient.hidden(pos) ? Blocks.AIR.defaultBlockState() : state;
    }
}
