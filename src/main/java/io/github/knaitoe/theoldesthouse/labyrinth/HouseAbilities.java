package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseCalendar;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * 0.4.824, what a story leaves in a reader's hands (docs/HOUSE_HANDS_0_4_824.md). The owner: "Each vignette is its own isolated
 * world. Things can bleed out, but never in". A keepsake is a thing carried out of a story. This is the other kind of bleed: a
 * thing the reader's body did there, which it can do once more in the House, where the House's own rules would not have let it.
 * It is earned in the story and spent in the House, and never the other way round: nothing here is asked from inside a story,
 * and {@link #ready} is the House's own ground ({@link HouseGround}) or nothing.
 * <p>
 * <b>Earned</b> by the deed, as the reader's own records hold it ({@link #did}), not by having been in the room: one who came to
 * a room after it ended, or sat a night out while another held the door, has nothing. It is given at the story's ending
 * ({@link #ended}, from WitnessAccount) and again looked for at every login ({@link #reconcile}), which is how a save from before
 * this existed, and a reader who was away when their story ended, come by what they already earned. A grant is counted
 * ({@code Granted}), so looking again never gives twice, and a spent ability is not earned again by the same deed.
 * <p>
 * <b>Spent</b> once ({@link #spend}), by the House mechanic it changes, at the moment it changes it. Nothing is said when it is
 * earned: the reader finds out where it matters, and afterwards it is a sentence in their own account ({@link #coda}).
 * <p>
 * The record is the world's, one small entry per reader ({@link #STATE}), so it can be read and granted while the reader is away
 * and it survives death. What each online reader still holds is kept in memory too ({@link #holds}), for mechanics that ask on a
 * tick; it is read again from the record whenever the record changes.
 */
@EventBusSubscriber(modid = TheOldestHouse.MOD_ID)
public final class HouseAbilities {
    private HouseAbilities() {}
    public static final String STATE = "house_abilities_0824";
    /** How many of the places an ability was spent in are kept, newest last. */
    static final int SPENT_KEPT = 8;

    /** What can be earned: the story it comes from, how many times it can be used, and its sentence in the account once it has been. */
    public enum Ability {
        /** Goatman: took a blow on their shoulder at the trailer door, on a night counted right. One door in the House held the same way. */
        HELD_DOOR("held_door", WitnessAccount.Story.GOATMAN, 1,
                "Afterwards, once, in a hall of the House, I held a door the same way against what was coming up behind me. It stopped."),
        /** The elk carcasses: lay still under the hides while his boots went by. One table in the House's halls hides them as the hides did. */
        HID_UNDER("hid_under", WitnessAccount.Story.ELK_CARCASSES, 1,
                "Afterwards, once, in a hall of the House, I got under a table the way I had got under the hides, and was not found there either.");

        public final String id, after;
        public final WitnessAccount.Story story;
        public final int uses;
        Ability(String id, WitnessAccount.Story story, int uses, String after) { this.id = id; this.story = story; this.uses = uses; this.after = after; }
    }

    // ------------------------------------------------------------------ the record

    /** A reader's own record: for each ability {@code Uses} left, {@code Granted} ever, the House day {@code Earned}, and where it was {@code Spent}. */
    public static CompoundTag record(LabyrinthData d, UUID reader) { return d.stateEntry(STATE, reader.toString()); }
    private static void save(LabyrinthData d, UUID reader, CompoundTag own) { d.setStateEntry(STATE, reader.toString(), own);HELD.remove(reader); }

    /** In memory: what each reader asked about still holds. Read from the record on the first ask and after every change to it. */
    private static final Map<UUID, EnumSet<Ability>> HELD = new HashMap<>();
    private static EnumSet<Ability> held(LabyrinthData d, UUID reader) {
        return HELD.computeIfAbsent(reader, id -> {
            var set = EnumSet.noneOf(Ability.class);var own = record(d, id);
            for (var a : Ability.values()) if (own.getCompound(a.id).getInt("Uses") > 0) set.add(a);
            return set;
        });
    }
    /** Whether a reader still holds an ability. Cheap enough to ask on a tick. */
    public static boolean holds(ServerPlayer p, Ability a) { return held(LabyrinthData.get(p.server), p.getUUID()).contains(a); }
    /** Uses left, read from the record: for a reader who may be away. */
    public static int left(LabyrinthData d, UUID reader, Ability a) { return record(d, reader).getCompound(a.id).getInt("Uses"); }

    // ------------------------------------------------------------------ earning

    /**
     * Whether a reader's own records hold the deed. The story must have ended for them, and then each ability asks for what the
     * hands did: the blows counted on their shoulder, or the ending only the one who lay still can have. Reads whole records, so
     * it is asked at an ending and at a login, never on a tick.
     */
    public static boolean did(LabyrinthData d, UUID reader, Ability a) { return did(d, reader, a, WitnessAccount.record(d, reader).getCompound("Stories")); }
    private static boolean did(LabyrinthData d, UUID reader, Ability a, CompoundTag stories) {
        if (!stories.contains(a.story.id)) return false;
        String outcome = stories.getString(a.story.id);
        return switch (a) {
            case HELD_DOOR -> GoatmanVignette.personal(d, reader).getInt(GoatmanStalking.HELD) > 0;
            case HID_UNDER -> "held_still_beneath_the_hides_and_left_by_service_path".equals(outcome);
        };
    }

    /** Gives an ability its uses, once ever, to a reader who may be away. Returns whether anything was given now. */
    public static boolean earn(MinecraftServer s, UUID reader, Ability a) {
        var d = LabyrinthData.get(s);var own = record(d, reader);var mine = own.getCompound(a.id);
        int give = a.uses - mine.getInt("Granted");
        if (give <= 0) return false;
        mine.putInt("Granted", a.uses);mine.putInt("Uses", mine.getInt("Uses") + give);
        if (!mine.contains("Earned")) mine.putLong("Earned", HouseCalendar.today(s));
        own.put(a.id, mine);save(d, reader, own);
        return true;
    }

    /** Looks a reader's records over for deeds not yet granted, and grants them. Returns how many were. */
    public static int reconcile(ServerPlayer p) {
        var d = LabyrinthData.get(p.server);var id = p.getUUID();
        var stories = WitnessAccount.record(d, id).getCompound("Stories");
        if (stories.isEmpty()) return 0;
        var own = record(d, id);int n = 0;
        for (var a : Ability.values())
            if (own.getCompound(a.id).getInt("Granted") < a.uses && did(d, id, a, stories) && earn(p.server, id, a)) n++;
        return n;
    }

    /** A story's ending, as WitnessAccount records it: what the reader's hands did there is theirs from now on. */
    public static void ended(ServerPlayer p, WitnessAccount.Story story, String outcome) {
        var d = LabyrinthData.get(p.server);
        for (var a : Ability.values()) if (a.story == story && did(d, p.getUUID(), a)) earn(p.server, p.getUUID(), a);
    }

    // ------------------------------------------------------------------ spending

    /** Whether a reader could spend an ability where they stand: they hold it, and they stand on the House's own ground. */
    public static boolean ready(ServerPlayer p, Ability a) { return holds(p, a) && HouseGround.stands(p); }

    /** Spends one use where the reader stands, and keeps where. False, and nothing spent, when they hold none or are not on the House's own ground. */
    public static boolean spend(ServerPlayer p, Ability a, BlockPos at) {
        if (!ready(p, a)) return false;
        var d = LabyrinthData.get(p.server);var own = record(d, p.getUUID());var mine = own.getCompound(a.id);
        int uses = mine.getInt("Uses");
        if (uses <= 0) { HELD.remove(p.getUUID());return false; }
        var place = HouseGround.hall(p);
        var where = new CompoundTag();
        where.putString("Place", place == null ? "manor" : place.id());where.putString("Dim", p.level().dimension().location().toString());
        where.putLong("Pos", at.asLong());where.putLong("Day", HouseCalendar.today(p.server));
        var spent = mine.getList("Spent", Tag.TAG_COMPOUND);spent.add(where);
        while (spent.size() > SPENT_KEPT) spent.remove(0);
        mine.putInt("Uses", uses - 1);mine.putInt("Times", mine.getInt("Times") + 1);mine.put("Spent", spent);
        own.put(a.id, mine);save(d, p.getUUID(), own);
        return true;
    }

    /** How many times a reader has spent an ability. */
    public static int times(LabyrinthData d, UUID reader, Ability a) { return record(d, reader).getCompound(a.id).getInt("Times"); }

    /** The sentences a story's line in the account gains from what was spent of it afterwards; empty until something was. */
    public static String coda(LabyrinthData d, UUID reader, WitnessAccount.Story story) {
        CompoundTag own = null;var out = new StringBuilder();
        for (var a : Ability.values()) {
            if (a.story != story) continue;
            if (own == null) own = record(d, reader);
            if (own.getCompound(a.id).getInt("Times") <= 0) continue;
            if (out.length() > 0) out.append(' ');
            out.append(a.after);
        }
        return out.toString();
    }

    // ------------------------------------------------------------------ coming and going

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) { HELD.remove(p.getUUID());reconcile(p); } }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e) { HELD.remove(e.getEntity().getUUID()); }
    @SubscribeEvent public static void stopped(ServerStoppedEvent e) { HELD.clear(); }
    /** For tests and a world swapped under the server: forget what is held in memory. */
    public static void clearAll() { HELD.clear(); }
}
