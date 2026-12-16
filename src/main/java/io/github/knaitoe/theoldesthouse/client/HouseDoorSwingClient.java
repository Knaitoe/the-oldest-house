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
 * once the real block agrees with it, after one frame drawn exactly at its end. At either end the drawn door is the real
 * one exactly: the game's own shut or open model in its own place, with that end's own light and shade, blended between.
 */
@EventBusSubscriber(modid = TheOldestHouse.MOD_ID, value = Dist.CLIENT)
public final class HouseDoorSwingClient {
    /** How long a rebuilt mesh is waited for before the swing goes on without it. */
    private static final long REBUILD_WAIT_NANOS = 250_000_000L;
    /** How long a swing waits for the door's chunk, when it is told before the chunk has come (a reader just arrived). */
    private static final long CHUNK_WAIT_NANOS = 2_000_000_000L;
    /** How long a finished swing waits for the real block's change to arrive before it is put back regardless. */
    private static final long BLOCK_WAIT_NANOS = 1_500_000_000L;
    private static final long SWING_NANOS = HouseDoorSwing.SWING_MILLIS * 1_000_000L;
    private static final Direction[] FACES = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, null};
    private static final int STRIDE = DefaultVertexFormat.BLOCK.getVertexSize() / 4;

    /** Door halves left out of the drawn world. Read by the section compiler on its own threads. */
    private static final Set<BlockPos> HIDDEN = ConcurrentHashMap.newKeySet();
    private static final Map<BlockPos, Swing> SWINGS = new HashMap<>();
    /** How open each door drawn here in the last frame was drawn. */
    private static final Map<BlockPos, Float> DRAWN = new HashMap<>();
    @Nullable
    private static ClientLevel swingLevel;

    private HouseDoorSwingClient() {
    }

    private enum Stage {
        /** Told; the halves are taken out of the mesh before the next frame's compile, once the door's chunk is here. */
        QUEUED,
        /** The mesh without the halves is being built; the real door is still drawn by it. */
        HIDING,
        /** Drawn here, turning. */
        TURNING,
        /** Drawn here, still at its end (for one frame at least), until the real block has changed to match. */
        ENDING,
        /** The halves are back in the mesh being built; drawn here, still, until it is in. */
        SHOWING
    }

    private static final class Swing {
        final BlockPos lower;
        /** How open the door is, 0 shut and 1 open, at the start and end of this swing. */
        float from, to;
        /** 0.4.783: for a door that only shifts in its frame, how far open it gives at most before settling back; 0 for a swing. */
        float shift;
        Stage stage = Stage.QUEUED;
        long since;
        Map<SectionRenderDispatcher.RenderSection, SectionRenderDispatcher.CompiledSection> meshes = Map.of();

        Swing(BlockPos lower) {
            this.lower = lower;
        }

        float openness(long now) {
            return switch (stage) {
                case QUEUED, HIDING -> from;
                case TURNING -> shift > 0
                        ? from + shift * (float) Math.sin(Math.PI * Math.min(1.0, (now - since) / (double) SWING_NANOS))
                        : from + (to - from) * HouseDoorSwing.ease((now - since) / (double) SWING_NANOS);
                case ENDING, SHOWING -> to;
            };
        }
    }

    /**
     * How open the door at {@code lower} was drawn in the last frame, or -1 when this class did not draw it (the section
     * mesh did, or nothing). Read by the client proof (client.DoorSwingSocketClient).
     */
    public static float drawn(BlockPos lower) {
        return DRAWN.getOrDefault(lower, -1.0F);
    }

    /** Whether a block is left out of the drawn world for a swing. Called by the section compiler. */
    public static boolean hidden(BlockPos pos) {
        return (!HIDDEN.isEmpty() && HIDDEN.contains(pos)) || FurnitureSlideClient.hidden(pos);
    }

    public static void slide(BlockPos from, BlockPos to) {
        FurnitureSlideClient.begin(from,to);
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
            swing.since = System.nanoTime();
            SWINGS.put(lower, swing);
            return;
        }
        // A swing already under way turns back from wherever it has got to.
        long now = System.nanoTime();
        swing.from = swing.openness(now);
        swing.to = target;
        swing.shift = 0;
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

    /** 0.4.783: how far a shut door gives when it shifts in its frame. */
    static final float SHIFT = 0.06F;

    /**
     * 0.4.783: the shut door whose lower half is at {@code door} shifts a little in its frame and settles back, over a swing's time;
     * its block never changes. A door already swinging is left to its swing.
     */
    public static void shift(BlockPos door) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        if (level != swingLevel) {
            clear();
            swingLevel = level;
        }
        BlockPos lower = door.immutable();
        if (SWINGS.containsKey(lower)) {
            return;
        }
        Swing swing = new Swing(lower);
        swing.from = 0.0F;
        swing.to = 0.0F;
        swing.shift = SHIFT;
        swing.since = System.nanoTime();
        SWINGS.put(lower, swing);
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        FurnitureSlideClient.frame(event);
        if (SWINGS.isEmpty()) {
            DRAWN.clear();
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
                if (!mc.level.isLoaded(swing.lower) && now - swing.since < CHUNK_WAIT_NANOS) {
                    // Told before the door's chunk has come: it swings once the chunk is here, already changed.
                    continue;
                }
                if (!door) {
                    swing.meshes = Map.of();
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
                // Drawn once exactly at its end, so the frame after shows the real door where the drawn one was.
                swing.stage = Stage.ENDING;
                swing.since = now;
                continue;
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
        DRAWN.clear();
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
                swing.meshes = Map.of();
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
            float openness = swing.openness(now);
            if (drawDoor(mc, pose, buffers, used, camera, swing.lower, openness)) {
                DRAWN.put(swing.lower, openness);
            }
        }
        for (RenderType type : used) {
            buffers.endBatch(type);
        }
    }

    /**
     * Both halves of the door at {@code lower}, {@code openness} of the way open. Up to half way it is the door's shut model
     * turned about the hinge, and past half way its open model turned back about it, so at each end it is the game's own
     * model in the game's own place. (The two agree on the big faces; the game's open model mirrors the texture on the thin
     * edges, and that change comes mid-swing.) False if there is no door there.
     */
    private static boolean drawDoor(Minecraft mc, PoseStack pose, MultiBufferSource.BufferSource buffers, Set<RenderType> used,
                                    Vec3 camera, BlockPos lower, float openness) {
        ClientLevel level = mc.level;
        BlockState lowerState = level.getBlockState(lower);
        if (!(lowerState.getBlock() instanceof DoorBlock)) {
            return false;
        }
        HouseDoorSwing.Hinge hinge = HouseDoorSwing.hinge(lowerState.getValue(DoorBlock.FACING), lowerState.getValue(DoorBlock.HINGE));
        RandomSource random = RandomSource.create();
        boolean fromOpen = openness > 0.5F;
        for (BlockPos half : List.of(lower, lower.above())) {
            BlockState state = level.getBlockState(half);
            if (!(state.getBlock() instanceof DoorBlock)) {
                continue;
            }
            BlockState drawn = state.setValue(DoorBlock.OPEN, fromOpen);
            BakedModel model = mc.getBlockRenderer().getBlockModel(drawn);
            long seed = drawn.getSeed(half);
            pose.pushPose();
            pose.translate(half.getX() - camera.x + hinge.x(), half.getY() - camera.y, half.getZ() - camera.z + hinge.z());
            pose.mulPose(Axis.YP.rotationDegrees(hinge.degrees() * (fromOpen ? openness - 1.0F : openness)));
            pose.translate(-hinge.x(), 0.0D, -hinge.z());
            random.setSeed(seed);
            for (RenderType chunkType : model.getRenderTypes(drawn, random, ModelData.EMPTY)) {
                RenderType type = RenderTypeHelper.getMovingBlockRenderType(chunkType);
                used.add(type);
                var out = buffers.getBuffer(type);
                for (Direction face : FACES) {
                    random.setSeed(seed);
                    for (BakedQuad quad : model.getQuads(drawn, face, random, ModelData.EMPTY, chunkType)) {
                        float shade = shade(level, quad, hinge, fromOpen, openness);
                        int light = light(level, drawn, half, quad, hinge, fromOpen, openness);
                        float r = 1.0F, g = 1.0F, b = 1.0F;
                        if (quad.isTinted()) {
                            int tint = mc.getBlockColors().getColor(drawn, level, half, quad.getTintIndex());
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
        return true;
    }

    /** The face's direction once the door has turned the whole quarter, open ({@code way} 1) or shut ({@code way} -1). */
    private static Direction turned(Direction direction, HouseDoorSwing.Hinge hinge, int way) {
        if (direction.getAxis() == Direction.Axis.Y) {
            return direction;
        }
        return (hinge.degrees() > 0.0F) == (way > 0) ? direction.getCounterClockWise() : direction.getClockWise();
    }

    /** The face's direction with the door shut and with it open, for a quad of the shut model or of the open one. */
    private static Direction[] ends(BakedQuad quad, HouseDoorSwing.Hinge hinge, boolean fromOpen) {
        Direction own = quad.getDirection();
        return fromOpen ? new Direction[]{turned(own, hinge, -1), own} : new Direction[]{own, turned(own, hinge, 1)};
    }

    /** The level's shade on the face, blended between its shut and open directions. */
    private static float shade(ClientLevel level, BakedQuad quad, HouseDoorSwing.Hinge hinge, boolean fromOpen, float openness) {
        Direction[] ends = ends(quad, hinge, fromOpen);
        float shut = level.getShade(ends[0], quad.isShade());
        float open = level.getShade(ends[1], quad.isShade());
        return shut + (open - shut) * openness;
    }

    /**
     * The light on the face as the section mesh would give it at each end (flat lighting: from the next block if the face
     * lies flush on the block's side, else from the door's own block), blended between the two ends. Flushness is found
     * at each end: turned about the hinge, a face that lay on the block's side when shut lies inside it when open, and the
     * other way round.
     */
    private static int light(ClientLevel level, BlockState state, BlockPos pos, BakedQuad quad, HouseDoorSwing.Hinge hinge,
                             boolean fromOpen, float openness) {
        Direction[] ends = ends(quad, hinge, fromOpen);
        int[] v = quad.getVertices();
        // The quad's own place is the shut end for the shut model and the open end for the open one.
        int shut = LevelRenderer.getLightColor(level, state, lightFrom(level, pos, ends[0], flush(v, ends[0], hinge, fromOpen ? -1.0D : 0.0D)));
        int open = LevelRenderer.getLightColor(level, state, lightFrom(level, pos, ends[1], flush(v, ends[1], hinge, fromOpen ? 0.0D : 1.0D)));
        int block = Math.round((shut & 0xFFFF) + ((open & 0xFFFF) - (shut & 0xFFFF)) * openness);
        int sky = Math.round((shut >>> 16) + ((open >>> 16) - (shut >>> 16)) * openness);
        return block | sky << 16;
    }

    /**
     * Where a face's light is read. A flush face against a solid block (the jamb) is never drawn by the game, so there is no
     * light of its own to match; it takes the door's, as it comes away from the jamb.
     */
    private static BlockPos lightFrom(ClientLevel level, BlockPos pos, Direction face, boolean flush) {
        if (!flush) {
            return pos;
        }
        BlockPos next = pos.relative(face);
        return level.getBlockState(next).isSolidRender(level, next) ? pos : next;
    }

    /**
     * Whether a face, turned {@code fraction} of the swing about the hinge (negative: back towards shut), lies flat on the
     * block's side it faces (vanilla's test).
     */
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
    static Map<SectionRenderDispatcher.RenderSection, SectionRenderDispatcher.CompiledSection> rebuild(Minecraft mc, BlockPos lower) {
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

    /** Whether every noted mesh has been replaced. A section that had none drew nothing, so the door may be drawn at once. */
    private static boolean landed(Map<SectionRenderDispatcher.RenderSection, SectionRenderDispatcher.CompiledSection> meshes) {
        for (var entry : meshes.entrySet()) {
            if (entry.getValue() != SectionRenderDispatcher.CompiledSection.UNCOMPILED && entry.getKey().getCompiled() == entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    static void dirty(Minecraft mc, BlockPos lower) {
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
        DRAWN.clear();
        swingLevel = null;
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        FurnitureSlideClient.clear();
        clear();
    }
}
