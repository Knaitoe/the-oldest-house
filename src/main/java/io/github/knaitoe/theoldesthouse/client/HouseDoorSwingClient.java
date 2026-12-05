package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.client.mixin.LevelRendererAccess;
import io.github.knaitoe.theoldesthouse.client.mixin.ViewAreaAccess;
import io.github.knaitoe.theoldesthouse.house.HouseDoorSwing;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * The House's front and back doors swing (network.HouseDoorSwingPayload): the server has opened or shut one, and this
 * client draws it turning about its hinge ({@link HouseDoorSwing#hinge}), eased over half a second, from where it was to
 * where it now is. The level keeps the real block as the server set it, so the doorway still stops anyone walking into
 * it; only the drawing changes. While the door swings its two halves are left out of the drawn world (the section
 * compiler reads them as air: client.mixin.HouseDoorSwingMixin) and the door is drawn here instead.
 *
 * <p>No frame may show two doors or none. Each change of what the section mesh holds is therefore rebuilt at once, before
 * the frame's own section compile (which uploads it in the same frame), and the drawn door follows the mesh: it is drawn
 * only from the frame the mesh without the halves is in, and stops the frame the mesh with them is back. A swing ends only
 * once the real block agrees with it. At either end the drawn door is the real one exactly: the shut model turned a
 * quarter about the hinge lands on the open model, and light and shade are each end's own, blended between.
 */
@EventBusSubscriber(modid = TheOldestHouse.MOD_ID, value = Dist.CLIENT)
public final class HouseDoorSwingClient {
    /** How long a rebuilt mesh is waited for before the swing goes on without it. */
    private static final long REBUILD_WAIT_NANOS = 250_000_000L;
    /** How long a finished swing waits for the real block's change to arrive before it is put back regardless. */
    private static final long BLOCK_WAIT_NANOS = 1_500_000_000L;
    private static final long SWING_NANOS = HouseDoorSwing.SWING_MILLIS * 1_000_000L;
    private static final Direction[] FACES = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, null};
    private static final int STRIDE = DefaultVertexFormat.BLOCK.getVertexSize() / 4;

    /** Door halves left out of the drawn world. Read by the section compiler on its own threads. */
    private static final Set<BlockPos> HIDDEN = ConcurrentHashMap.newKeySet();
    private static final Map<BlockPos, Swing> SWINGS = new HashMap<>();
    @Nullable
    private static ClientLevel swingLevel;

    private HouseDoorSwingClient() {
    }

    private enum Stage {
        /** Told; the halves are taken out of the mesh before the next frame's compile. */
        QUEUED,
        /** The mesh without the halves is being built; the real door is still drawn by it. */
        HIDING,
        /** Drawn here, turning. */
        TURNING,
        /** Drawn here, still at its end, until the real block has changed to match. */
        ENDING,
        /** The halves are back in the mesh being built; drawn here, still, until it is in. */
        SHOWING
    }

    private static final class Swing {
        final BlockPos lower;
        /** How open the door is, 0 shut and 1 open, at the start and end of this swing. */
        float from, to;
        Stage stage = Stage.QUEUED;
        long since;
        Map<SectionRenderDispatcher.RenderSection, SectionRenderDispatcher.CompiledSection> meshes = Map.of();

        Swing(BlockPos lower) {
            this.lower = lower;
        }

        float openness(long now) {
            return switch (stage) {
                case QUEUED, HIDING -> from;
                case TURNING -> from + (to - from) * HouseDoorSwing.ease((now - since) / (double) SWING_NANOS);
                case ENDING, SHOWING -> to;
            };
        }
    }

    /** Whether a block is left out of the drawn world for a swing. Called by the section compiler. */
    public static boolean hidden(BlockPos pos) {
        return !HIDDEN.isEmpty() && HIDDEN.contains(pos);
    }

    /** The server has opened or shut the door whose lower half is at {@code door}. */
    public static void swing(BlockPos door, boolean open) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        if (level != swingLevel) {
            clear();
            swingLevel = level;
        }
        BlockPos lower = door.immutable();
        float target = open ? 1.0F : 0.0F;
        Swing swing = SWINGS.get(lower);
        if (swing == null) {
            swing = new Swing(lower);
            swing.from = 1.0F - target;
            swing.to = target;
            SWINGS.put(lower, swing);
            return;
        }
        // A swing already under way turns back from wherever it has got to.
        long now = System.nanoTime();
        swing.from = swing.openness(now);
        swing.to = target;
        switch (swing.stage) {
            case TURNING, ENDING -> {
                swing.stage = Stage.TURNING;
                swing.since = now;
            }
            case SHOWING -> swing.stage = Stage.QUEUED;
            default -> {
            }
        }
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (SWINGS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level != swingLevel) {
            clear();
            return;
        }
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            // Just before the frame's section compile, which uploads anything rebuilt here in this same frame.
            beforeCompile(mc, System.nanoTime());
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            draw(mc, event.getCamera().getPosition(), System.nanoTime());
        }
    }

    private static void beforeCompile(Minecraft mc, long now) {
        for (Swing swing : SWINGS.values()) {
            BlockState state = mc.level.getBlockState(swing.lower);
            boolean door = state.getBlock() instanceof DoorBlock;
            if (swing.stage == Stage.QUEUED) {
                if (!door) {
                    swing.stage = Stage.SHOWING;
                    swing.since = now;
                    continue;
                }
                HIDDEN.add(swing.lower);
                HIDDEN.add(swing.lower.above());
                swing.meshes = rebuild(mc, swing.lower);
                swing.stage = Stage.HIDING;
                swing.since = now;
            } else if (swing.stage == Stage.TURNING && now - swing.since >= SWING_NANOS) {
                swing.stage = Stage.ENDING;
                swing.since = now;
            }
            if (swing.stage == Stage.ENDING
                    && (!door || state.getValue(DoorBlock.OPEN) == swing.to > 0.5F || now - swing.since >= BLOCK_WAIT_NANOS)) {
                HIDDEN.remove(swing.lower);
                HIDDEN.remove(swing.lower.above());
                swing.meshes = rebuild(mc, swing.lower);
                swing.stage = Stage.SHOWING;
                swing.since = now;
            }
        }
    }

    /** After the frame's section compile: the swings whose meshes are in are drawn, and those back in the mesh are done. */
    private static void draw(Minecraft mc, Vec3 camera, long now) {
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        Set<RenderType> used = new LinkedHashSet<>();
        PoseStack pose = new PoseStack();
        for (Iterator<Swing> it = SWINGS.values().iterator(); it.hasNext(); ) {
            Swing swing = it.next();
            if (swing.stage == Stage.QUEUED) {
                continue;
            }
            boolean landed = landed(swing.meshes);
            boolean late = now - swing.since >= REBUILD_WAIT_NANOS;
            if (late && !landed) {
                // The rebuild never landed (its neighbors were not all there): let the ordinary compile do it.
                dirty(mc, swing.lower);
            }
            if (swing.stage == Stage.HIDING) {
                if (!landed && !late) {
                    continue;
                }
                swing.stage = Stage.TURNING;
                swing.since = now;
            } else if (swing.stage == Stage.SHOWING) {
                if (landed || late) {
                    it.remove();
                    continue;
                }
            }
            drawDoor(mc, pose, buffers, used, camera, swing.lower, swing.openness(now));
        }
        for (RenderType type : used) {
            buffers.endBatch(type);
        }
    }

    /** Both halves of the door at {@code lower}, as its shut model turned about the hinge by {@code openness} of a quarter. */
    private static void drawDoor(Minecraft mc, PoseStack pose, MultiBufferSource.BufferSource buffers, Set<RenderType> used,
                                 Vec3 camera, BlockPos lower, float openness) {
        ClientLevel level = mc.level;
        BlockState lowerState = level.getBlockState(lower);
        if (!(lowerState.getBlock() instanceof DoorBlock)) {
            return;
        }
        HouseDoorSwing.Hinge hinge = HouseDoorSwing.hinge(lowerState.getValue(DoorBlock.FACING), lowerState.getValue(DoorBlock.HINGE));
        RandomSource random = RandomSource.create();
        for (BlockPos half : List.of(lower, lower.above())) {
            BlockState state = level.getBlockState(half);
            if (!(state.getBlock() instanceof DoorBlock)) {
                continue;
            }
            BlockState shut = state.setValue(DoorBlock.OPEN, false);
            BakedModel model = mc.getBlockRenderer().getBlockModel(shut);
            long seed = shut.getSeed(half);
            pose.pushPose();
            pose.translate(half.getX() - camera.x + hinge.x(), half.getY() - camera.y, half.getZ() - camera.z + hinge.z());
            pose.mulPose(Axis.YP.rotationDegrees(hinge.degrees() * openness));
            pose.translate(-hinge.x(), 0.0D, -hinge.z());
            random.setSeed(seed);
            for (RenderType chunkType : model.getRenderTypes(shut, random, ModelData.EMPTY)) {
                RenderType type = RenderTypeHelper.getMovingBlockRenderType(chunkType);
                used.add(type);
                var out = buffers.getBuffer(type);
                for (Direction face : FACES) {
                    random.setSeed(seed);
                    for (BakedQuad quad : model.getQuads(shut, face, random, ModelData.EMPTY, chunkType)) {
                        float shade = shade(level, quad, hinge, openness);
                        int light = light(level, shut, half, quad, face, hinge, openness);
                        float r = 1.0F, g = 1.0F, b = 1.0F;
                        if (quad.isTinted()) {
                            int tint = mc.getBlockColors().getColor(shut, level, half, quad.getTintIndex());
                            r = (tint >> 16 & 0xFF) / 255.0F;
                            g = (tint >> 8 & 0xFF) / 255.0F;
                            b = (tint & 0xFF) / 255.0F;
                        }
                        out.putBulkData(pose.last(), quad, new float[]{shade, shade, shade, shade}, r, g, b, 1.0F,
                                new int[]{light, light, light, light}, OverlayTexture.NO_OVERLAY, true);
                    }
                }
            }
            pose.popPose();
        }
    }

    /** The face's direction once the door has turned the whole quarter. */
    private static Direction turned(Direction direction, HouseDoorSwing.Hinge hinge) {
        if (direction.getAxis() == Direction.Axis.Y) {
            return direction;
        }
        return hinge.degrees() > 0.0F ? direction.getCounterClockWise() : direction.getClockWise();
    }

    /** The level's shade on the face, blended between its shut and open directions. */
    private static float shade(ClientLevel level, BakedQuad quad, HouseDoorSwing.Hinge hinge, float openness) {
        float shut = level.getShade(quad.getDirection(), quad.isShade());
        float open = level.getShade(turned(quad.getDirection(), hinge), quad.isShade());
        return shut + (open - shut) * openness;
    }

    /**
     * The light on the face as the section mesh would give it at each end (flat lighting: from the next block if the face
     * lies flush on the block's side, or if the model culls it against that side; else from the door's own block), blended
     * between the two ends.
     */
    private static int light(ClientLevel level, BlockState state, BlockPos pos, BakedQuad quad, @Nullable Direction cull,
                             HouseDoorSwing.Hinge hinge, float openness) {
        Direction shutFace = quad.getDirection();
        Direction openFace = turned(shutFace, hinge);
        int[] v = quad.getVertices();
        boolean shutFlush = cull != null || flush(v, shutFace, hinge, 0.0D);
        boolean openFlush = cull != null || flush(v, openFace, hinge, 1.0D);
        int shut = LevelRenderer.getLightColor(level, state, shutFlush ? pos.relative(cull != null ? cull : shutFace) : pos);
        int open = LevelRenderer.getLightColor(level, state, openFlush ? pos.relative(cull != null ? turned(cull, hinge) : openFace) : pos);
        int block = Math.round((shut & 0xFFFF) + ((open & 0xFFFF) - (shut & 0xFFFF)) * openness);
        int sky = Math.round((shut >>> 16) + ((open >>> 16) - (shut >>> 16)) * openness);
        return block | sky << 16;
    }

    /** Whether a face, turned {@code fraction} of the swing, lies flat on the block's side it faces (vanilla's test). */
    private static boolean flush(int[] vertices, Direction face, HouseDoorSwing.Hinge hinge, double fraction) {
        double minX = 32, minY = 32, minZ = 32, maxX = -32, maxY = -32, maxZ = -32;
        for (int i = 0; i < 4; i++) {
            double x = Float.intBitsToFloat(vertices[i * STRIDE]);
            double y = Float.intBitsToFloat(vertices[i * STRIDE + 1]);
            double z = Float.intBitsToFloat(vertices[i * STRIDE + 2]);
            if (fraction != 0.0D) {
                double[] p = HouseDoorSwing.turn(x, z, hinge, fraction);
                x = p[0];
                z = p[1];
            }
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            minZ = Math.min(minZ, z);
            maxX = Math.max(maxX, x);
            maxY = Math.max(maxY, y);
            maxZ = Math.max(maxZ, z);
        }
        double e = 1.0E-4D;
        return switch (face) {
            case DOWN -> Math.abs(minY - maxY) < e && minY < e;
            case UP -> Math.abs(minY - maxY) < e && maxY > 1.0D - e;
            case NORTH -> Math.abs(minZ - maxZ) < e && minZ < e;
            case SOUTH -> Math.abs(minZ - maxZ) < e && maxZ > 1.0D - e;
            case WEST -> Math.abs(minX - maxX) < e && minX < e;
            case EAST -> Math.abs(minX - maxX) < e && maxX > 1.0D - e;
        };
    }

    /**
     * Rebuilds, now, the sections holding the door's two halves, and notes the mesh each had: the frame's section compile
     * uploads the new one, and the swing goes on once every noted mesh has been replaced. Building it here (as the game
     * does for a block a player has just changed nearby) also stops any build already under way for those sections from
     * landing after it.
     */
    private static Map<SectionRenderDispatcher.RenderSection, SectionRenderDispatcher.CompiledSection> rebuild(Minecraft mc, BlockPos lower) {
        ViewArea area = ((LevelRendererAccess) mc.levelRenderer).theOldestHouse$viewArea();
        SectionRenderDispatcher dispatcher = mc.levelRenderer.getSectionRenderDispatcher();
        if (area == null || dispatcher == null) {
            return Map.of();
        }
        RenderRegionCache cache = new RenderRegionCache();
        Map<SectionRenderDispatcher.RenderSection, SectionRenderDispatcher.CompiledSection> meshes = new HashMap<>();
        for (BlockPos half : List.of(lower, lower.above())) {
            SectionRenderDispatcher.RenderSection section = ((ViewAreaAccess) area).theOldestHouse$sectionAt(half);
            if (section == null || meshes.containsKey(section) || !section.getOrigin().equals(SectionPos.of(half).origin())) {
                continue;
            }
            meshes.put(section, section.getCompiled());
            dispatcher.rebuildSectionSync(section, cache);
        }
        return meshes;
    }

    private static boolean landed(Map<SectionRenderDispatcher.RenderSection, SectionRenderDispatcher.CompiledSection> meshes) {
        for (var entry : meshes.entrySet()) {
            if (entry.getKey().getCompiled() == entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    private static void dirty(Minecraft mc, BlockPos lower) {
        mc.levelRenderer.setBlocksDirty(lower.getX(), lower.getY(), lower.getZ(), lower.getX(), lower.getY() + 1, lower.getZ());
    }

    /** Every swing dropped and every half put back, as on leaving a level. */
    private static void clear() {
        Minecraft mc = Minecraft.getInstance();
        if (!HIDDEN.isEmpty() && mc.level != null && mc.level == swingLevel) {
            for (BlockPos pos : HIDDEN) {
                mc.levelRenderer.setBlocksDirty(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
            }
        }
        HIDDEN.clear();
        SWINGS.clear();
        swingLevel = null;
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
