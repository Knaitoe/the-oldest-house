package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The outside scenes' edges are land and buildings now, not invisible walls.
 * Anyone who still gets past them, by pearl, by climbing or by a fall, is put
 * back where they last stood inside the scene. Creative and spectator players
 * are left alone, as is anyone the scene never saw standing inside it.
 * 0.4.838: whoever drops, past the edge of the land or in a thicket, into a
 * hole there is no way out of is put back too.
 */
@EventBusSubscriber(modid = TheOldestHouse.MOD_ID)
public final class OutdoorBounds {
    /** How far past its walkable area a scene still claims a player as its own. */
    private static final int NEIGHBOURHOOD = 64;
    private static final Map<UUID, Vec3> SAFE = new HashMap<>();

    private OutdoorBounds() {}

    /** A scene's walkable area, relative to its base: x and z inclusive, and its lowest legitimate y. */
    record Area(int minX, int maxX, int minZ, int maxZ, int minY) {
        boolean contains(double x, double y, double z) {
            return x >= minX && x < maxX + 1 && z >= minZ && z < maxZ + 1 && y >= minY;
        }
    }

    static Area area(LabyrinthPlace place) {
        var r = place.room();
        int vestibule = LabyrinthPlaces.VESTIBULE_DEPTH + 1;
        return switch (place) {
            case PLAIN -> new Area(-Landscapes.PLAIN_HALF_WIDTH - 1, Landscapes.PLAIN_HALF_WIDTH + 1, Landscapes.PLAIN_FAR, vestibule, r.minY() - 3);
            case ZAMPANO_COURTYARD -> new Area(-14, 14, -40, vestibule, r.minY() - 3);
            case BARN_WELL -> new Area(-19, 19, -41, vestibule, r.minY() - 3);
            // 0.4.201: the way out has no rim; the dream ends before the reader reaches this (WayOut.beyond).
            case WAY_OUT -> new Area(-WayOutRooms.WALK - 6, WayOutRooms.WALK + 6, WayOutRooms.WALK_FAR - 6, WayOutRooms.WALK_BACK + 6, r.minY() - 3);
            // 0.4.492: Bike night's room goes far under its ground, for the Hollow. Off the edge of the town somebody is put back
            // as soon as they were when its room was a slot high, not after a fall of fifty blocks.
            case BIKE_NIGHT -> new Area(r.minX() - 2, r.maxX() + 2, r.minZ() - 2, vestibule, -9);
            // 0.4.656: past the King's side hedges his own rule acts first (KingSite.OFF_BOARD), and only beyond that is anybody put back here.
            case SLEEPING_KING -> new Area(r.minX() - KingSite.OFF_BOARD - 2, r.maxX() + KingSite.OFF_BOARD + 2, r.minZ() - 2, vestibule, r.minY() - 4);
            default -> new Area(r.minX() - 2, r.maxX() + 2, r.minZ() - 2, vestibule, r.minY() - 4);
        };
    }

    /** The same as a box in the world, up to well over the scene's roofs: nobody stays anywhere outside it. */
    public static BoundingBox within(LabyrinthPlace place, BlockPos base) {
        var area = area(place);
        return new BoundingBox(area.minX, area.minY, area.minZ, area.maxX, place.room().maxY() + 8, area.maxZ).moved(base.getX(), base.getY(), base.getZ());
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        var server = event.getServer();
        var outside = server.getLevel(HouseDimensions.OUTSIDE);
        BlockPos origin = HouseSavedData.get(server).houseOrigin();
        if (outside == null || origin == null) return;
        for (ServerPlayer player : List.copyOf(outside.players())) check(player, origin);
    }

    /** Returns true when the player was put back inside a scene. */
    public static boolean check(ServerPlayer player, BlockPos origin) {
        // The game mode itself, not isCreative(): creative and spectator players fly where they like.
        if (!player.gameMode.isSurvival() || !player.isAlive()) return false;
        Vec3 back = SAFE.get(player.getUUID());
        BlockPos home = null;
        var privateAreas=new java.util.ArrayList<>(LiteraryCopies.outdoorAreas(player.server));privateAreas.addAll(BorrascaSites.areas(player.server));privateAreas.addAll(BackseatSites.areas(player.server));privateAreas.addAll(SiloSites.areas(player.server));privateAreas.addAll(HouseReadSites.areas(player.server,true));
        for (var area : privateAreas) {
            if (insideCopy(area, player.position())) {
                if (player.onGround() || player.isInWater() || player.isPassenger()) SAFE.put(player.getUUID(), player.position());
                return false;
            }
            if (back != null && insideCopy(area, back)
                    && player.getX() >= area.minX - NEIGHBOURHOOD && player.getX() <= area.maxX + NEIGHBOURHOOD
                    && player.getZ() >= area.minZ - NEIGHBOURHOOD && player.getZ() <= area.maxZ + NEIGHBOURHOOD) {
                putBack(player, back);
                return true;
            }
        }
        for (LabyrinthPlace place : LabyrinthPlace.values()) {
            if (!NovelRooms.outside(place)) continue;
            // 0.4.153: a private scene's copies keep the same edges as their original.
            for (BlockPos base : SceneInstances.copyable(place) ? SceneInstances.bases(player.server, place) : java.util.Collections.singletonList(LabyrinthPlaces.base(origin, place))) {
            if (base == null) continue;
            Area area = area(place);
            if (area.contains(player.getX() - base.getX(), player.getY() - base.getY(), player.getZ() - base.getZ())) {
                if (back != null && area.contains(back.x - base.getX(), back.y - base.getY(), back.z - base.getZ()) && shutIn(player, place, base, back)) {
                    putBack(player, back);
                    return true;
                }
                if (player.onGround() || player.isInWater() || player.isPassenger()) SAFE.put(player.getUUID(), player.position());
                return false;
            }
            // Only the scene the player was last seen standing inside claims them, and only from its neighbourhood.
            if (back != null && area.contains(back.x - base.getX(), back.y - base.getY(), back.z - base.getZ())
                    && near(area, player.getX() - base.getX(), player.getZ() - base.getZ())) home = base;
            }
        }
        if (home == null) return false;
        putBack(player, back);
        return true;
    }

    private static void putBack(ServerPlayer player, Vec3 back) {
        if (player.isPassenger()) player.stopRiding();
        player.teleportTo(back.x, back.y, back.z);
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        player.hurtMarked = true;
    }

    /** Higher than anybody jumps. */
    private static final double DROP = 1.25;
    /** Past the edge of the land, whoever gets to more spots than this on foot is not in a hole. */
    private static final int ENOUGH = 500;
    /** And in a thicket, whoever gets to more than these. */
    private static final int GAP = 8;

    /**
     * 0.4.838: whether a player has come down where there is no way out: past the edge of the scene's own land, behind the bank beside
     * the House's door or off the back of what the door stands in, or in a gap between the boughs of a thicket. Nothing of a scene
     * takes place there. Any other hole may be the scene's own, and nobody is lifted out of it here.
     */
    private static boolean shutIn(ServerPlayer player, LabyrinthPlace place, BlockPos base, Vec3 back) {
        if (!player.onGround() || player.isPassenger() || back.y - player.getY() <= DROP) return false;
        var land = place.room();
        var at = BlockPos.containing(player.getX(), player.getY() + .2, player.getZ());
        int x = at.getX() - base.getX(), z = at.getZ() - base.getZ();
        boolean past = x <= land.minX() || x >= land.maxX() || z <= land.minZ() || z >= land.maxZ();
        if (!past && !amongBoughs(player.serverLevel(), at)) return false;
        return OnFoot.shutIn(player.serverLevel(), within(place, base),
                spot -> spot.distance(back.x, back.y, back.z) < 1.6 || spot.distance(base.getX() + .5, base.getY(), base.getZ() + .5) < 1.6,
                past ? ENOUGH : GAP, at);
    }

    private static boolean amongBoughs(ServerLevel level, BlockPos at) {
        for (var side : Direction.Plane.HORIZONTAL) for (int up = 0; up <= 1; up++)
            if (level.getBlockState(at.relative(side).above(up)).is(BlockTags.LEAVES)) return true;
        return false;
    }

    private static boolean insideCopy(net.minecraft.world.phys.AABB area, Vec3 point) {
        return point.x >= area.minX && point.x < area.maxX && point.z >= area.minZ && point.z < area.maxZ && point.y >= area.minY;
    }

    private static boolean near(Area area, double x, double z) {
        return x >= area.minX() - NEIGHBOURHOOD && x <= area.maxX() + NEIGHBOURHOOD
                && z >= area.minZ() - NEIGHBOURHOOD && z <= area.maxZ() + NEIGHBOURHOOD;
    }

    @Nullable
    static Vec3 lastSafe(UUID id) { return SAFE.get(id); }

    /** For tests: record where a player last stood, as a real step onto the ground would. */
    public static void remember(ServerPlayer player) { SAFE.put(player.getUUID(), player.position()); }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { SAFE.remove(event.getEntity().getUUID()); }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { SAFE.clear(); }
}
