package io.github.knaitoe.theoldesthouse.client.mixin;

import java.util.List;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The chat's lines as they stand on the screen, the newest first, so that what is said over the hotbar can keep clear of them (ActionBarWrapMixin). */
@Mixin(ChatComponent.class)
public interface ChatLinesAccess {
    @Accessor("trimmedMessages")
    List<GuiMessage.Line> theOldestHouse$lines();
}
