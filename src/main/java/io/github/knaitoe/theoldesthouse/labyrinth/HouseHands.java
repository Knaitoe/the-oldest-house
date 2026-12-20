package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.DoorBlock;

import static io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace.*;

/**
 * 0.4.824, the House's hands (docs/HOUSE_HANDS_0_4_824.md; docs/superpowers/specs/2026-12-20-house-hands-design.md, 4). The owner:
 * "Each vignette is its own isolated world. Things can bleed out, but never in". The House's own verbs answer on the House's own
 * ground ({@link HouseGround}) and, of that, only in the places named in {@link #PLAIN}, where a loose hand breaks nothing, and in the
 * manor. Loops, mazes, hazard and scripted halls, puzzle rooms, Johnny's and the Sphinx's places, the yards and the familiar kitchen
 * keep their own verbs and lose none of them. A story, a story's strip, a copy and a private room are never on this ground, and
 * neither is a place's own strip, which the House copies over on every arrival.
 * <p>
 * Nothing here is kept on the reader that could be carried through a door. The only thing remembered of a reader is what they have
 * been told ({@link #tell}), once each, for good.
 */
public final class HouseHands {
    private HouseHands() {}

    /** The House's own places where its verbs answer: a literal list, so a place added later is put on one side of it on purpose. */
    public static final Set<LabyrinthPlace> PLAIN = Collections.unmodifiableSet(EnumSet.of(
            // the hub and the three first halls
            JUNCTION, STRAIGHT_HALL, BENT_HALL, CROSS_HALL,
            // the plain domestic halls
            ALCOVE_HALL, OFFSET_HALL, SERVICE_LANDING, JOGGED_HALL, FORKED_HALL, PILLAR_HALL, ZIGZAG_HALL, VAULTED_HALL, CRUMBLED_HALL,
            // the stone halls
            STONE_GALLERY, STONE_CROSSING, STONE_DESCENT, STONE_ARCADE, STONE_BEND, STONE_LANDING,
            // the themed halls
            LAUNDRY_HALL, BEDROOM_HALL, ATRIUM_HALL, CISTERN_HALL, STACKS_HALL,
            // the plain hallway variants of the interior
            PARALLEL_PASSAGE, BACK_STAIR, CROSSED_GALLERIES, THREE_VAULTS, DIVIDING_WALL, LOW_LINTELS,
            // the dark halls
            DARK_LONG, DARK_FORK, DARK_MAZE, DARK_SPIRAL, DARK_EDGE,
            // the rest rooms
            QUIET_ROOM, QUIET_READING, QUIET_BOOTROOM, QUIET_SUNROOM, QUIET_SPARE,
            // the two dust halls
            DUST_HALL, STONE_DUST));

    /** The plain place a position is in: on the House's own ground, in a place named in {@link #PLAIN}, inside its room, never its strip. */
    public static @Nullable LabyrinthPlace plain(ServerLevel level, BlockPos pos) {
        var place = HouseGround.at(level, pos);
        if (place == null || !PLAIN.contains(place) || HouseGround.vestibule(level, place, pos)) return null;
        var origin = HouseSavedData.get(level.getServer()).houseOrigin();
        var base = origin == null ? null : LabyrinthPlaces.base(origin, place);
        return base != null && place.room().isInside(pos.subtract(base)) ? place : null;
    }

    /** Whether a reader's hand works on a position: they stand on the House's own ground, and it is on plain ground or in the manor. */
    public static boolean works(ServerPlayer p, BlockPos pos) {
        return HouseGround.stands(p) && (plain(p.serverLevel(), pos) != null || HouseGround.manor(p.serverLevel(), pos));
    }

    /**
     * Whether a cell is kept clear of anything a hand moves: within two steps of a door (where the men in the halls stand, and where
     * a reader coming back through it is set down without looking), or on the way in from a place's entry, where arrivals are set
     * down the same way, or within two steps of a hall's cupboard or niche.
     */
    public static boolean kept(ServerLevel level, BlockPos pos) {
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            if (Math.abs(dx) + Math.abs(dz) > 2) continue;
            for (int dy = -1; dy <= 1; dy++) {
                var block = level.getBlockState(pos.offset(dx, dy, dz)).getBlock();
                if (block instanceof DoorBlock || block instanceof FireDoorBlock) return true;
            }
        }
        var place = HouseGround.at(level, pos);
        if (place == null) return false;
        var origin = HouseSavedData.get(level.getServer()).houseOrigin();
        var base = origin == null ? null : LabyrinthPlaces.base(origin, place);
        if (base == null) return false;
        var rel = pos.subtract(base);
        if (Math.abs(rel.getX()) <= 1 && rel.getZ() >= -3) return true;
        for (var door : place.doors()) {
            var d = door.rel();
            if (Math.abs(d.getY() - rel.getY()) <= 1 && Math.abs(d.getX() - rel.getX()) + Math.abs(d.getZ() - rel.getZ()) <= 2) return true;
        }
        // 0.4.824: a hall's cut (a cupboard or a stone niche) and the two steps in front of it, so nobody is walled into one.
        var cut = HouseSets.recess(place);
        return cut != null && Math.abs(cut.rel().getY() - rel.getY()) <= 1 && HouseSets.manhattan(cut.rel(), rel) <= 2;
    }

    // ------------------------------------------------------------------ told once

    /** What each reader has been told by a hand, once each, for good: the world's own record, so it survives death and a new login. */
    public static final String STATE = "house_hands_0824";
    /** Told what a hand does to the House's loose furniture (in a home before 0.4.824, under DomesticChairs.TOLD in the homes' record). */
    public static final String FURNITURE = "furniture";
    /** Told that there is room under a table or a slab for someone crouched at its edge: on its own, so a piece moved first does not keep it unsaid. */
    public static final String UNDER = "under";

    public static boolean told(LabyrinthData d, UUID reader, String what) { return d.stateEntry(STATE, reader.toString()).getBoolean(what); }

    /** Tells a reader something the first time, and never again; only on the House's own ground. Returns whether it was said now. */
    public static boolean tell(ServerPlayer p, String what, String line) {
        if (!HouseGround.stands(p)) return false;
        var d = LabyrinthData.get(p.server);var own = d.stateEntry(STATE, p.getStringUUID());
        if (own.getBoolean(what)) return false;
        own.putBoolean(what, true);d.setStateEntry(STATE, p.getStringUUID(), own);
        p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), false);
        return true;
    }
    /** Marks a reader told without saying anything: they were told elsewhere, in the old way. */
    public static void mark(ServerPlayer p, String what) {
        var d = LabyrinthData.get(p.server);var own = d.stateEntry(STATE, p.getStringUUID());
        if (own.getBoolean(what)) return;
        own.putBoolean(what, true);d.setStateEntry(STATE, p.getStringUUID(), own);
    }
}
