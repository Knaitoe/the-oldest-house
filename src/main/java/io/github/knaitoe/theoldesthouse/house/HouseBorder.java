package io.github.knaitoe.theoldesthouse.house;

import net.minecraft.world.level.border.BorderChangeListener;
import net.minecraft.world.level.border.WorldBorder;

/**
 * 0.4.826: the border round the House's own dimensions: the game's widest, and nothing changes it (docs/PROJECT_REVIEW_2026_12_22.md).
 * <p>
 * The game gives every dimension the Overworld's border. The House's stories stand up to two and a half million blocks from its door, so
 * on a server with a border of a usual size most of them lay outside it: nothing in them could be broken, placed or opened, what worked by
 * itself stood still, and readers were hurt until they died. The House keeps its readers in with walls. The border an owner sets still
 * holds everywhere outside it.
 */
public final class HouseBorder extends WorldBorder {
    public static final WorldBorder WIDEST = new HouseBorder();

    private HouseBorder() {}

    @Override public void setCenter(double x, double z) {}
    @Override public void setSize(double size) {}
    @Override public void lerpSizeBetween(double oldSize, double newSize, long time) {}
    @Override public void setAbsoluteMaxSize(int size) {}
    @Override public void setDamageSafeZone(double zone) {}
    @Override public void setDamagePerBlock(double damage) {}
    @Override public void setWarningTime(int time) {}
    @Override public void setWarningBlocks(int blocks) {}
    @Override public void applySettings(Settings settings) {}
    /** There is nothing to hear about, and it outlives every world that would listen. */
    @Override public void addListener(BorderChangeListener listener) {}
}
