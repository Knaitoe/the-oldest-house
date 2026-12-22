package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.BlindfoldItem;
import io.github.knaitoe.theoldesthouse.labyrinth.ClapGameClock;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = TheOldestHouse.MOD_ID, value = Dist.CLIENT)
public final class ClapGameClientEvents {
    private static final KeptView<CameraType> VIEW = new KeptView<>();
    private ClapGameClientEvents() {}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        enforceView();
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Pre event) {
        enforceView();
    }
    private static void enforceView() {
        Minecraft mc = Minecraft.getInstance();
        boolean here = mc.player != null && mc.level != null;
        boolean cloth = here && (ClapGameClientState.bound() || BlindfoldItem.isWorn(mc.player));
        boolean held = here && (ClapGameClientState.ending() || DoorLeakClientState.labyrinth());
        var view = VIEW.next(held, cloth, CameraType.FIRST_PERSON,
                new KeptView.View<>(mc.options.getCameraType(), mc.options.hideGui));
        mc.options.setCameraType(view.camera());
        mc.options.hideGui = view.hidden();
        if (!here) {
            ClapGameClientState.clear();
            DoorLeakClientState.clear();
        }
    }
    @SubscribeEvent public static void camera(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (!ClapGameClientState.ending() || mc.player == null || mc.player.isDeadOrDying()) return;
        float progress = Mth.clamp((ClapGameClientState.elapsed() - ClapGameClock.TWIST_TICK)
                / (ClapGameClock.ENDING_TICKS - ClapGameClock.TWIST_TICK), 0, 1);
        progress = progress * progress * (3 - 2 * progress);
        float effects = Comfort.effects();
        event.setYaw(ClapGameClientState.yaw() + 45 * progress * effects);
        event.setPitch((ClapGameClientState.revealed()?24:32) + 26 * progress * effects);
        event.setRoll(75 * progress * effects);
    }
}
