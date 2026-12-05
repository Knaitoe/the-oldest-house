package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/**
 * The player has clicked the handle of the House's front or back door (network.HouseDoorHandlePayload). For the moment
 * before the crossing their view turns, over a quarter second, to face the shut door squarely: aimed at the middle of the
 * door at about handle height, so the held frame of the crossing is always a close look at a shut door. It is the real
 * camera turning (the player's own rotation, which the server and other players see), so the HUD stays where it is;
 * mouse look is held for the quarter second only, and movement keys work throughout. Distortion Effects scales the
 * turn, and at 0 there is none.
 *
 * <p>If the held frame of that crossing lasts past {@link #RATTLE_AFTER_NANOS}, the handle rattles once, so a slow load
 * reads as a door that sticks.
 */
@EventBusSubscriber(modid = TheOldestHouse.MOD_ID, value = Dist.CLIENT)
public final class HouseDoorHandleClient {
    private static final long TURN_NANOS = 250_000_000L;
    static final long RATTLE_AFTER_NANOS = 600_000_000L;
    /** Handle height above the door's lower block. */
    private static final double HANDLE_HEIGHT = 0.9D;

    private static int token = -1;
    private static boolean rattled;
    private static LocalPlayer turning;
    private static long turnStart;
    private static float fromYaw, fromPitch, byYaw, byPitch;

    private HouseDoorHandleClient() {
    }

    public static void begin(int transitionToken, BlockPos door) {
        token = transitionToken;
        rattled = false;
        turning = null;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        BlockState state = mc.level.getBlockState(door);
        float scale = Comfort.effects();
        if (!(state.getBlock() instanceof DoorBlock) || scale <= 0.0F) {
            return;
        }
        // The middle of the shut leaf, wherever in its block it lies.
        AABB leaf = state.setValue(DoorBlock.OPEN, false).getShape(mc.level, door).bounds();
        Vec3 aim = new Vec3(door.getX() + (leaf.minX + leaf.maxX) / 2.0D, door.getY() + HANDLE_HEIGHT, door.getZ() + (leaf.minZ + leaf.maxZ) / 2.0D);
        Vec3 eye = player.getEyePosition();
        double dx = aim.x - eye.x, dy = aim.y - eye.y, dz = aim.z - eye.z;
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float pitch = (float) -(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG);
        fromYaw = player.getYRot();
        fromPitch = player.getXRot();
        byYaw = Mth.wrapDegrees(yaw - fromYaw) * scale;
        byPitch = (Mth.clamp(pitch, -90.0F, 90.0F) - fromPitch) * scale;
        turnStart = System.nanoTime();
        turning = player;
    }

    /** After the mouse has turned the player this frame and before anything is drawn: the turn overrides it. */
    @SubscribeEvent
    public static void frame(RenderFrameEvent.Pre event) {
        LocalPlayer player = turning;
        if (player == null) {
            return;
        }
        if (Minecraft.getInstance().player != player || player.isRemoved()) {
            // The crossing has made a new player; the turn is over.
            turning = null;
            return;
        }
        double t = (System.nanoTime() - turnStart) / (double) TURN_NANOS;
        float eased = (float) (t >= 1.0D ? 1.0D : 0.5D - 0.5D * Math.cos(Math.PI * t));
        float yaw = fromYaw + byYaw * eased, pitch = fromPitch + byPitch * eased;
        player.setYRot(yaw);
        player.yRotO = yaw;
        player.setXRot(pitch);
        player.xRotO = pitch;
        player.setYHeadRot(yaw);
        player.yHeadRotO = yaw;
        if (t >= 1.0D) {
            turning = null;
        }
    }

    /** From the held frame each tick: the handle rattles once if a crossing by it is held past the limit. */
    static void holding(int transitionToken, long openedAt) {
        if (transitionToken < 0 || transitionToken != token || rattled || System.nanoTime() - openedAt < RATTLE_AFTER_NANOS) {
            return;
        }
        rattled = true;
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(SoundEvents.CHEST_LOCKED.getLocation(), SoundSource.BLOCKS,
                0.45F, 0.95F, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0.0D, 0.0D, 0.0D, true));
    }

    /** The held frame has lifted: the handle's part in this crossing is over. */
    static void lifted(int transitionToken) {
        if (transitionToken == token) {
            token = -1;
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        token = -1;
        turning = null;
    }
}
