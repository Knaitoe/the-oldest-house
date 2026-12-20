package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * 0.4.824, the House's own ground (docs/HOUSE_HANDS_0_4_824.md). The owner: "Each vignette is its own isolated world. Things
 * can bleed out, but never in". This is the one line that rule is kept on. Everything the House lets a reader's hands do in its
 * own halls and rooms asks here first, and so does everything a story left on a reader to be used in the House afterwards. A
 * story never has to teach one of the House's mechanics, and none of them works inside a story.
 * <p>
 * The House's own ground is the manor ({@link #manor}) and every place the dealer deals as its own ({@link #own}): the halls,
 * the rest rooms, the mazes, the puzzle and hazard rooms, the yard. It is never a story, never a story's copy made for one
 * reader, never one of the private rooms, and never one of the places the dealer calls gray that belong to a story all the same
 * ({@link #ANNEXES}). "Is not a vignette" and "is gray" are both the wrong question, which is why this class exists.
 * <p>
 * A place is found by position and by dimension together ({@link #at}): the slots of both House dimensions share their
 * numbers, so a position alone names a place the level may not hold. The strip south of a place's door is part of its slot.
 * On a story's side of its door that strip is dressed as the hall the reader left, and it is still the story's.
 */
public final class HouseGround {
    private HouseGround() {}

    /** Gray to the dealer and a story's all the same: the hotel's grounds and its corridor, the later house of Feet Up, and Speak Up. */
    public static final Set<LabyrinthPlace> ANNEXES = Collections.unmodifiableSet(EnumSet.of(
            LabyrinthPlace.HOTEL_GROUNDS, LabyrinthPlace.HOTEL_HALLWAY, LabyrinthPlace.FEET_UP_LATER, LabyrinthPlace.SPEAK_UP));

    /** Whether a place is the House's own: carved, dealt as one of its halls and rooms, no story's annex and no reader's copy. */
    public static boolean own(@Nullable LabyrinthPlace place) {
        return place != null && place.kind() == LabyrinthPlace.Kind.GRAY && !ANNEXES.contains(place) && !SceneInstances.copyable(place)
                && place.slot() >= 0 && place.room() != null;
    }

    /** The House's own place a position is in, in this level; null in a story, a copy, a private room, the manor or anywhere else. */
    public static @Nullable LabyrinthPlace at(ServerLevel level, BlockPos pos) {
        var dimension = level.dimension();
        if (!HouseDimensions.isHouseDimension(dimension)) return null;
        var origin = HouseSavedData.get(level.getServer()).houseOrigin();
        if (origin == null) return null;
        var place = LabyrinthPlaces.placeAt(origin, pos);
        return own(place) && dimension.equals(NovelRooms.dimension(place)) ? place : null;
    }

    /**
     * Whether a position is in the strip south of this place's door. The House copies the hall an arriving reader left over
     * that strip on every arrival, so nothing a reader does there is kept, and furniture near the door they left stands in it
     * a second time.
     */
    public static boolean vestibule(ServerLevel level, LabyrinthPlace place, BlockPos pos) {
        var origin = HouseSavedData.get(level.getServer()).houseOrigin();
        var base = origin == null ? null : LabyrinthPlaces.base(origin, place);
        return base != null && LabyrinthPlaces.localVestibule().isInside(pos.subtract(base));
    }

    /** Whether a position is inside the manor itself, in the House's interior. */
    public static boolean manor(ServerLevel level, BlockPos pos) {
        if (!level.dimension().equals(HouseDimensions.INTERIOR)) return false;
        var origin = HouseSavedData.get(level.getServer()).houseOrigin();
        return origin != null && HouseLayout.isInsideDomesticVolume(pos.getX() + .5 - origin.getX(), pos.getY() - origin.getY(), pos.getZ() + .5 - origin.getZ());
    }

    /** The House's own place a reader stands in; null in the manor and anywhere that is not the House's. */
    public static @Nullable LabyrinthPlace hall(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() ? at(p.serverLevel(), p.blockPosition()) : null;
    }

    /**
     * Whether a reader stands on the House's own ground with their hands their own: alive, not only watching, in one of the
     * House's own places or the manor, and not taken by the finale.
     */
    public static boolean stands(ServerPlayer p) {
        if (!p.isAlive() || p.isSpectator()) return false;
        if (at(p.serverLevel(), p.blockPosition()) == null && !manor(p.serverLevel(), p.blockPosition())) return false;
        return !FinaleProgress.committed(FinaleProgress.phase(p.server, p.getUUID()));
    }
}
