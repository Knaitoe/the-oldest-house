package io.github.knaitoe.theoldesthouse.client.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 0.4.220 (owner: "lots of your text extends off screen"): the action bar draws one line however long it is, so the House's
 * longer lines ran off both edges. A line wider than the screen allows is wrapped and stacked upward from where the action bar
 * sits, centered, with the same fade, color and backdrop. Short lines are left to vanilla, unless the chat is in their place.
 */
@Mixin(Gui.class)
public abstract class ActionBarWrapMixin {
    @Shadow @Nullable private Component overlayMessageString;
    @Shadow private int overlayMessageTime;
    @Shadow private boolean animateOverlayMessageColor;
    @Shadow public int leftHeight;
    @Shadow public int rightHeight;
    @Shadow private int tickCount;
    @Shadow public abstract Font getFont();
    @Shadow public abstract ChatComponent getChat();

    /** 0.4.830: how far up the line now showing has had to stand to be clear of the chat: it stays there until it has gone. */
    @Unique private int theOldestHouse$row;

    /** 0.4.830: what the game has to say about getting up again, held back until the House's line has been read ({@code Dialogue.waits}). */
    @Unique private Component theOldestHouse$next;

    @Inject(method = "setOverlayMessage", at = @At("HEAD"), cancellable = true)
    private void theOldestHouse$oneAfterTheOther(Component component, boolean animateColor, CallbackInfo ci) {
        boolean house = overlayMessageString != null && overlayMessageString.getContents() instanceof net.minecraft.network.chat.contents.PlainTextContents;
        if (component != null && component.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents said
            && (io.github.knaitoe.theoldesthouse.labyrinth.Dialogue.waits(said.getKey(), house, overlayMessageTime)
                || io.github.knaitoe.theoldesthouse.labyrinth.Dialogue.waits(said.getKey(), theOldestHouse$under()))) {
            theOldestHouse$next = component;
            ci.cancel();
        }
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void theOldestHouse$thenTheOther(CallbackInfo ci) {
        if (theOldestHouse$next == null || overlayMessageTime > 0) return;
        if (theOldestHouse$next.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents said
            && io.github.knaitoe.theoldesthouse.labyrinth.Dialogue.waits(said.getKey(), theOldestHouse$under())) return;
        var component = theOldestHouse$next;
        theOldestHouse$next = null;
        var player = Minecraft.getInstance().player;
        if (player != null && player.isPassenger()) ((Gui) (Object) this).setOverlayMessage(component, false);
    }

    /** What the player sits on, if they sit. */
    @Unique
    @Nullable
    private static net.minecraft.world.entity.Entity theOldestHouse$under() {
        var player = Minecraft.getInstance().player;
        return player == null ? null : player.getVehicle();
    }

    /**
     * 0.4.473 (owner: "slow dialogue a bit across vignettes"): the game gives every line on the action bar three seconds however
     * long it is. The House's own words, which are plain text, stay up as long as they take to read (labyrinth.Dialogue), and
     * never less than the game's time. The game's own lines (translated ones: "Press Shift to dismount") are left as they are.
     */
    @Inject(method = "setOverlayMessage", at = @At("TAIL"))
    private void theOldestHouse$readingTime(Component component, boolean animateColor, CallbackInfo ci) {
        theOldestHouse$row = 0;
        if (component == null || !(component.getContents() instanceof net.minecraft.network.chat.contents.PlainTextContents)) return;
        overlayMessageTime = Math.max(overlayMessageTime, io.github.knaitoe.theoldesthouse.labyrinth.Dialogue.noticed(component.getString()));
    }

    @Inject(method = "renderOverlayMessage", at = @At("HEAD"), cancellable = true)
    private void theOldestHouse$wrapLongLines(GuiGraphics g, DeltaTracker delta, CallbackInfo ci) {
        if (overlayMessageString == null || overlayMessageTime <= 0) return;
        Font font = getFont();
        int room = Math.max(120, Math.min(g.guiWidth() - 40, 380)), wide = Math.min(room, font.width(overlayMessageString));
        int usual = Math.max(68, Math.max(leftHeight, rightHeight) + 9);
        theOldestHouse$row = Math.max(theOldestHouse$row, io.github.knaitoe.theoldesthouse.labyrinth.Dialogue.row(usual, theOldestHouse$chat(g.guiWidth() / 2 - wide / 2 - 2)));
        if (font.width(overlayMessageString) <= room && theOldestHouse$row <= usual) return;
        ci.cancel();
        float left = overlayMessageTime - delta.getGameTimeDeltaPartialTick(false);
        int alpha = Math.min(255, (int) (left * 255F / 20F));
        if (alpha <= 8) return;
        int color = animateOverlayMessageColor ? Mth.hsvToRgb(left / 50F, .7F, .6F) & 0xFFFFFF : 0xFFFFFF;
        int fade = alpha << 24 & 0xFF000000;
        var lines = font.split(overlayMessageString, room);
        int step = font.lineHeight + 2, top = -4 - (lines.size() - 1) * step;
        int backdrop = Minecraft.getInstance().options.getBackgroundColor(0F);
        g.pose().pushPose();
        g.pose().translate(g.guiWidth() / 2, g.guiHeight() - Math.max(usual, theOldestHouse$row), 0);
        for (int i = 0; i < lines.size(); i++) {
            var line = lines.get(i);
            int w = font.width(line), x = -w / 2, y = top + i * step;
            if (backdrop != 0) g.fill(x - 2, y - 2, x + w + 2, y + font.lineHeight + 2, FastColor.ARGB32.multiply(backdrop, color | fade));
            g.drawString(font, line, x, y, color | fade, true);
        }
        g.pose().popPose();
    }

    /** How high over the bottom of the screen the lines still showing in the chat reach; nothing if they end left of {@code from}, or while the chat is open. */
    @Unique
    private double theOldestHouse$chat(int from) {
        var chat = getChat();
        var options = Minecraft.getInstance().options;
        if (chat.isChatFocused() || options.chatVisibility().get() == net.minecraft.world.entity.player.ChatVisiblity.HIDDEN) return 0;
        double scale = chat.getScale();
        if (from > (Mth.ceil(chat.getWidth() / scale) + 12) * scale) return 0;
        int rows = 0, most = chat.getLinesPerPage();
        for (var line : ((ChatLinesAccess) chat).theOldestHouse$lines()) {
            if (rows >= most || tickCount - line.addedTime() >= 200) break;
            rows++;
        }
        return rows == 0 ? 0 : 40 + rows * (int) (9 * (options.chatLineSpacing().get() + 1)) * scale;
    }
}
