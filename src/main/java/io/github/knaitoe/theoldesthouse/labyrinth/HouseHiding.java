package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseAbilities.Ability;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 0.4.824, House hands (docs/superpowers/specs/2026-12-20-house-hands-design.md, 6.3 and 7.4): under the hall table, on what
 * the elk carcasses taught the reader ({@link Ability#HID_UNDER}).
 * <p>
 * Cover for everyone needs nothing here: a shut cupboard door, the porter's hood and the stone of a niche stop a walker's sight by
 * the game's own ray. A table does not; its sides are open. Only a reader who lay still under the hides and was not found is not
 * found under one. While they lie under one of the halls' tables, the men in the halls do not see them: Holloway does not come to
 * have seen them (one he has already seen, he sees), and Johnny, covering or following, loses them. It is spent the moment a walker
 * passes within {@link #PASS} blocks and does not find them, so it is spent where it mattered and never on an empty hall, and it
 * holds until they get up.
 * <p>
 * Kept in memory only, per reader, on the server: it ends with the lying down, and with it on leaving the House's ground,
 * changing dimension, dying or logging out. Nothing of it is shared: a friend lying under the next table is hidden or not by
 * their own hands.
 */
@EventBusSubscriber(modid = TheOldestHouse.MOD_ID)
public final class HouseHiding {
    private HouseHiding() {}
    /** How near a walker comes before the hiding is spent. */
    public static final double PASS = 6;
    /** Readers lying hidden under a table now, and whether this hiding has been spent. */
    private static final Map<UUID, Boolean> UNDER = new HashMap<>();

    /** Whether a reader lies under one of the halls' tables, on the House's own ground. */
    public static boolean underTable(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && HallWalkers.lying(p)
                && HallFurnitureBlock.is(p.level().getBlockState(p.blockPosition()), HallFurnitureBlock.Kind.HALL_TABLE) && HouseGround.stands(p);
    }

    /** Whether the men in the halls do not see this reader now: under a hall table, with the hides' lesson to spend, or being spent. */
    public static boolean unseen(ServerPlayer p) {
        var u = p.getUUID();
        if (!underTable(p)) { UNDER.remove(u);return false; }
        if (UNDER.containsKey(u)) return true;
        if (!HouseAbilities.ready(p, Ability.HID_UNDER)) return false;
        UNDER.put(u, false);
        return true;
    }

    /** Whether this hiding has been spent, and holds only until the reader gets up. */
    public static boolean spent(ServerPlayer p) { return Boolean.TRUE.equals(UNDER.get(p.getUUID())); }

    /** A walker has come within reach of a hidden reader and not found them: the lesson is spent, here, once. */
    public static void passed(ServerPlayer p) {
        var u = p.getUUID();
        if (!Boolean.FALSE.equals(UNDER.get(u))) return;
        if (HouseAbilities.spend(p, Ability.HID_UNDER, p.blockPosition())) UNDER.put(u, true);
        else UNDER.remove(u);
    }

    /** Getting up ends it, whether or not anyone was asking. */
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p && UNDER.containsKey(p.getUUID()) && !underTable(p)) UNDER.remove(p.getUUID());
    }
    @SubscribeEvent public static void out(PlayerEvent.PlayerLoggedOutEvent e) { UNDER.remove(e.getEntity().getUUID()); }
    @SubscribeEvent public static void moved(PlayerEvent.PlayerChangedDimensionEvent e) { UNDER.remove(e.getEntity().getUUID()); }
    @SubscribeEvent public static void stopped(ServerStoppedEvent e) { UNDER.clear(); }
}
