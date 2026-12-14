package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseConfig;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import java.util.Arrays;
import net.minecraft.ChatFormatting;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * TEMPORARY testing aid (house config {@code preloadVignettes}): when the world loads and the House exists, every place is
 * built at once instead of a few at a time ahead of the deepest explorer, so any vignette can be reached without waiting to
 * see which one is ready. Progress goes to operators on the action bar; when it is done, operators are pointed to the
 * testing panel (client.VignettePanelScreen). Remove before release.
 */
@EventBusSubscriber(modid = TheOldestHouse.MOD_ID)
public final class VignettePreload {
    private static boolean requested, announced;
    private static int lastShown = -1;

    private VignettePreload() {}

    private static boolean enabled(MinecraftServer server) {
        return !(server instanceof GameTestServer) && HouseConfig.SPEC.isLoaded() && HouseConfig.PRELOAD_VIGNETTES.get();
    }

    @SubscribeEvent
    public static void started(ServerStartedEvent event) {
        requested = false;
        announced = false;
        lastShown = -1;
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        var server = event.getServer();
        if (announced || !enabled(server) || server.getTickCount() % 20 != 0) return;
        if (HouseSavedData.get(server).houseOrigin() == null) return; // nothing to build until the House stands
        if (LabyrinthBuilder.isBuilt(server)) {
            announced = true;
            if (requested) for (var player : server.getPlayerList().getPlayers()) if (player.hasPermissions(2)) list(player);
            return;
        }
        if (!requested) {
            requested = true;
            LabyrinthBuilder.ensureBuilt(server);
            TheOldestHouse.LOGGER.info("Preloading every vignette ({} queued).", LabyrinthBuilder.pendingCount());
        }
        int left = LabyrinthBuilder.pendingCount();
        if (left != lastShown) {
            lastShown = left;
            for (var player : server.getPlayerList().getPlayers()) if (player.hasPermissions(2))
                player.displayClientMessage(Component.literal("Preloading vignettes: " + left + " places left to build").withStyle(ChatFormatting.GRAY), true);
        }
    }

    /** An operator who joins after the preload finished still gets the list. */
    @SubscribeEvent
    public static void joined(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && announced && enabled(player.server) && player.hasPermissions(2)) list(player);
    }

    private static void list(ServerPlayer player) {
        long count = Arrays.stream(LabyrinthPlace.values()).filter(p -> p.slot() >= 0 && p.isVignette()).count();
        player.sendSystemMessage(Component.literal("Every vignette is built (" + count + "). Press F6, or ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal("click here").withStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withUnderlined(true)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/ghosthouse test panel"))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("/ghosthouse test panel")))))
                .append(Component.literal(", for the testing panel: a button for every vignette.").withStyle(ChatFormatting.GOLD)));
    }
}
