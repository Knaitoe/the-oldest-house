package io.github.knaitoe.theoldesthouse.client.mixin;

import javax.annotation.Nullable;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ViewArea;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The level renderer's grid of render sections, so a swinging door's sections can be rebuilt at once (client.HouseDoorSwingClient). */
@Mixin(LevelRenderer.class)
public interface LevelRendererAccess {
    @Nullable
    @Accessor("viewArea")
    ViewArea theOldestHouse$viewArea();
}
