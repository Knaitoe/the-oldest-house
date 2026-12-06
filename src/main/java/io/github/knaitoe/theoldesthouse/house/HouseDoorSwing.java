package io.github.knaitoe.theoldesthouse.house;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.phys.AABB;

/**
 * The House's front and back doors swing open and shut instead of jumping (client.HouseDoorSwingClient draws it). This is
 * the geometry of the swing, the same for the server's tests and the client's drawing: the axis a door turns about and how
 * far. A shut door is a 3/16 slab against one side of its block and the open door a slab against a neighboring side; the
 * two share a 3/16 square in one corner, and the hinge is the upright line through the middle of that square, so a quarter
 * turn about it carries the shut slab exactly onto the open one and the swing ends on the real block.
 */
public final class HouseDoorSwing {
    /** How long a swing takes, open or shut. */
    public static final long SWING_MILLIS = 500L;
    private static final double PIN = 1.5D / 16.0D;

    private HouseDoorSwing() {
    }

    /**
     * The hinge in block-local coordinates (0 to 1 across the block) and the turn about +Y, in degrees in the sense of a
     * PoseStack's {@code Axis.YP}, that takes the shut door to the open one.
     */
    public record Hinge(double x, double z, float degrees) {
    }

    /**
     * A door facing {@code facing} lies shut against the block's {@code facing.getOpposite()} side. Hinged on the left it
     * turns about the corner toward {@code facing.getCounterClockWise()} and opens a quarter turn counterclockwise seen from
     * above; hinged on the right, the corner toward {@code facing.getClockWise()} and a quarter turn clockwise. Either way its
     * free edge ends pointing the way the door faces.
     */
    public static Hinge hinge(Direction facing, DoorHingeSide side) {
        boolean left = side == DoorHingeSide.LEFT;
        Direction back = facing.getOpposite();
        Direction pinSide = left ? facing.getCounterClockWise() : facing.getClockWise();
        double x = 0.5D, z = 0.5D;
        for (Direction d : new Direction[]{back, pinSide}) {
            double at = d.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0D - PIN : PIN;
            if (d.getAxis() == Direction.Axis.X) {
                x = at;
            } else {
                z = at;
            }
        }
        return new Hinge(x, z, left ? 90.0F : -90.0F);
    }

    /** A block-local point (x, z) turned about the hinge by {@code fraction} of its swing. */
    public static double[] turn(double x, double z, Hinge hinge, double fraction) {
        double angle = Math.toRadians(hinge.degrees() * fraction);
        double cos = Math.cos(angle), sin = Math.sin(angle);
        double u = x - hinge.x(), v = z - hinge.z();
        // Axis.YP: x' = x cos + z sin, z' = -x sin + z cos.
        return new double[]{hinge.x() + u * cos + v * sin, hinge.z() - u * sin + v * cos};
    }

    /** A block-local box turned about the hinge by {@code fraction} of its swing: the bounds of its turned corners. */
    public static AABB turn(AABB box, Hinge hinge, double fraction) {
        double minX = Double.MAX_VALUE, minZ = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (double x : new double[]{box.minX, box.maxX}) {
            for (double z : new double[]{box.minZ, box.maxZ}) {
                double[] p = turn(x, z, hinge, fraction);
                minX = Math.min(minX, p[0]);
                maxX = Math.max(maxX, p[0]);
                minZ = Math.min(minZ, p[1]);
                maxZ = Math.max(maxZ, p[1]);
            }
        }
        return new AABB(minX, box.minY, minZ, maxX, box.maxY, maxZ);
    }

    /** The swing's pace: slow from rest, quickest halfway, slow into place. */
    public static float ease(double t) {
        return (float) (0.5D - 0.5D * Math.cos(Math.PI * Mth.clamp(t, 0.0D, 1.0D)));
    }
}
