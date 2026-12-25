package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryCopies;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * 0.4.767: the place the reader at this screen stands in, looked up once for each block they move to. The weather of four
 * stories and the lake's sky each asked for it afresh whenever they were asked anything, and the game asks whether it rains
 * once for every column of rain it might draw, every frame: with rain overhead that was hundreds to thousands of lookups a
 * frame over every place in the House. The answer only changes when the reader moves a block, changes world, or the House moves.
 */
public final class HerePlace {
    private static Level level;
    private static BlockPos at, origin;
    @Nullable private static LabyrinthPlace place, home;
    private HerePlace() {}

    /** The place under the local player by the House's own origin, or null with no player, no world or no House. A copy of somebody's home is none ({@link #home}). */
    @Nullable public static LabyrinthPlace get() {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !HouseSightlineState.hasOrigin()) return null;
        BlockPos o = HouseSightlineState.origin(), p = mc.player.blockPosition();
        if (level != mc.level || !p.equals(at) || !o.equals(origin)) {
            level = mc.level; at = p; origin = o;
            place = LabyrinthPlaces.placeAt(o, p);
            home = mc.level.dimension().equals(HouseDimensions.OUTSIDE) ? LiteraryCopies.about(o, p) : null;
        }
        return place;
    }

    /** The copied home the local player is in, the old man's or the family's, or null. */
    @Nullable public static LabyrinthPlace home() {
        return get() == null ? home : null;
    }
}
