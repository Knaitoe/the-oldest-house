package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.network.HouseFadePayload;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.852: whoever quits the game in the House comes back to the very spot where they stood, among the blocks as they are by then. Another
 * reader's room may have been laid over that spot, a crater filled, or a narrower hall set behind the door they had just come through; they
 * came back inside the wall, could not move, and suffocated. For the first quarter of a minute after somebody comes back the House looks
 * whether they stand in a wall, and if they do it sets them on the nearest ground from which one can walk to a door.
 */
@EventBusSubscriber(modid = TheOldestHouse.MOD_ID)
public final class ComingBack {
    /** A story does with whoever comes back what it does of itself first; and some lay a thing anew only seconds later. */
    private static final int FIRST = 20, EVERY = 10, LAST = 300;
    /** Whoever gets to more spots than this on foot is not shut in, whether or not a door was among them. */
    private static final int ENOUGH = 1500;
    private static final int REACH = 20;
    private static final Map<UUID, Integer> BACK = new HashMap<>();

    private ComingBack() {}

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) BACK.put(p.getUUID(), 0); }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e) { BACK.remove(e.getEntity().getUUID()); }
    @SubscribeEvent public static void stopped(ServerStoppedEvent e) { BACK.clear(); }

    /** Whether this reader came back into the game a moment ago. */
    static boolean justNow(ServerPlayer p) { return BACK.containsKey(p.getUUID()); }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post e) {
        if (BACK.isEmpty()) return;
        for (var p : List.copyOf(e.getServer().getPlayerList().getPlayers())) {
            var since = BACK.get(p.getUUID());
            if (since == null) continue;
            int t = since + 1;
            if (t > LAST) { BACK.remove(p.getUUID()); continue; }
            BACK.put(p.getUUID(), t);
            if (t >= FIRST && t % EVERY == 0) look(p);
        }
    }

    private static void look(ServerPlayer p) {
        var level = p.serverLevel();
        var outside = onTheLot(p);
        if (!p.isAlive() || !p.gameMode.isSurvival() || !HouseDimensions.isHouseDimension(level.dimension()) && !outside || p.isPassenger() || p.isSleeping()
                || LabyrinthDoors.isBusy(p) || !Chunks.here(level, p.blockPosition())) return;
        if (!p.isInWall() && !walled(level, p.position())) return;
        var to = open(p, level, p.position());
        if (to == null) return;
        TheOldestHouse.LOGGER.info("{} came back inside a wall at {} and is set at {}.", p.getGameProfile().getName(), p.blockPosition().toShortString(), BlockPos.containing(to).toShortString());
        HousePackets.send(p, new HouseFadePayload(0, 10, 24));
        set(p, level, to, p.getYRot(), p.getXRot());
        LabyrinthDoors.settle(p, outside || HouseSavedData.get(p.server).houseOrigin() == null ? null : LabyrinthDoors.placeOf(p, HouseSavedData.get(p.server).houseOrigin()));
    }

    /**
     * 0.4.853: whether they are on the House's lot, outside. It is set down on open ground, and its lot is filled up to a new lawn when it has
     * come down: either may have been laid over somebody who quit the game there.
     */
    private static boolean onTheLot(ServerPlayer p) {
        var lot = HouseSavedData.get(p.server).stood();
        if (lot == null || !p.serverLevel().dimension().equals(Level.OVERWORLD)) return false;
        var at = p.blockPosition();
        return HouseLayout.SITE.contains(at.getX() - lot.getX(), at.getY() - lot.getY(), at.getZ() - lot.getZ());
    }

    /** Sets somebody down on their feet, at rest. */
    static void set(ServerPlayer p, ServerLevel level, Vec3 to, float yaw, float pitch) {
        p.stopRiding();
        p.teleportTo(level, to.x, to.y, to.z, yaw, pitch);
        p.connection.resetPosition();
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
    }

    /** Whether both cells of a body that stands there are blocks a body cannot be in. Glass and leaves do not smother anybody, and hold them all the same. */
    static boolean walled(BlockGetter level, Vec3 at) {
        var feet = BlockPos.containing(at.x, at.y + .2, at.z);
        return full(level, feet) && full(level, feet.above());
    }
    private static boolean full(BlockGetter level, BlockPos at) { return level.getBlockState(at).isCollisionShapeFullBlock(level, at); }

    /** Where a fade sets somebody down: there, unless it has become a wall since; then on the nearest open ground. */
    static Vec3 landing(ServerPlayer p, ServerLevel level, Vec3 to) {
        if (!HouseDimensions.isHouseDimension(level.dimension())) return to;
        level.getChunkAt(BlockPos.containing(to));
        if (!walled(level, to)) return to;
        var open = open(p, level, to);
        return open == null ? to : open;
    }

    /** The nearest ground to a walled spot from which one gets to a door of its place, or a good way about. */
    private static @Nullable Vec3 open(ServerPlayer p, ServerLevel level, Vec3 from) {
        var origin = onTheLot(p) ? null : HouseSavedData.get(p.server).houseOrigin();
        var here = p.level() == level && p.position().distanceToSqr(from) < .01;
        var place = origin == null ? null : here ? LabyrinthDoors.placeOf(p, origin) : LabyrinthPlaces.placeAt(origin, BlockPos.containing(from));
        var entry = place == null ? null : here ? LabyrinthDoors.wayIn(p, place) : LabyrinthData.get(p.server).door(place.entryDoorId());
        if (entry != null && !entry.dimension.equals(level.dimension())) entry = null;
        if (entry != null && here && LabyrinthDoors.behind(p, entry)) {
            // The hall behind their door has been laid for somebody else. Right before the middle of the door it is always open.
            var front = Vec3.atBottomCenterOf(entry.lower.relative(entry.facing));
            if (fits(p, level, front)) return front;
        }
        var box = around(p, place, origin, here, from);
        var doors = LabyrinthData.get(p.server).doors().stream().filter(d -> d.dimension.equals(level.dimension()) && box.isInside(d.lower)).map(d -> Vec3.atBottomCenterOf(d.lower)).toList();
        var spot = OnFoot.nearest(level, box, at -> doors.stream().anyMatch(d -> at.distance(d.x, d.y, d.z) < 1.6), place == null ? 40 : ENOUGH, from.x, from.y, from.z, REACH);
        if (spot != null) return new Vec3(spot.x() + .5, spot.y(), spot.z() + .5);
        if (entry != null) { var in = LabyrinthDoors.insideRoom(entry).pos(); if (fits(p, level, in)) return in; }
        return null;
    }
    private static boolean fits(ServerPlayer p, ServerLevel level, Vec3 at) { return level.noCollision(p, p.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(at).deflate(1.0E-4D)); }

    /** The room of the place, moved to where this one of it stands; or, for a place that is made for one reader somewhere of its own, what lies around the spot. */
    private static BoundingBox around(ServerPlayer p, @Nullable LabyrinthPlace place, @Nullable BlockPos origin, boolean here, Vec3 from) {
        var at = BlockPos.containing(from);
        if (place != null && place.room() != null) {
            var base = here && LiteraryRooms.isLiterary(place) ? LiteraryVignettes.base(p, place) : here && SceneInstances.copyable(place) ? SceneInstances.base(p, place) : LabyrinthPlaces.base(origin, place);
            if (base != null) {
                var box = NovelRooms.outside(place) ? OutdoorBounds.within(place, base) : DomesticLives.extend(place, place.room()).moved(base.getX(), base.getY(), base.getZ()).inflatedBy(1);
                if (box.isInside(at)) return box;
            }
        }
        return new BoundingBox(at).inflatedBy(REACH);
    }
}
