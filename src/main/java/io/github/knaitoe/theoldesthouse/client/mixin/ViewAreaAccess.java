package io.github.knaitoe.theoldesthouse.client.mixin;

import javax.annotation.Nullable;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The render section that holds a block, so a swinging door's sections can be rebuilt at once (client.HouseDoorSwingClient). */
@Mixin(ViewArea.class)
public interface ViewAreaAccess {
    @Nullable
    @Invoker("getRenderSectionAt")
    SectionRenderDispatcher.RenderSection theOldestHouse$sectionAt(BlockPos pos);
}
