package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.779, Tether's sky (docs/TETHER_0_4_779.md), as numbers the reader's client draws from (client.TetherClient) and the cases read:
 * black, the yard's fixed stars (client.YardSky) with a door-shaped patch of them missing, and Earth, which is behind a reader on the
 * hull and smaller the farther along it they are, until at the far end it is one star among the rest.
 */
public final class TetherSky {
    private TetherSky(){}
    /** Earth: level, behind and to the right of a reader going along the hull; through the module's viewport from its middle. */
    public static final Vec3 EARTH=new Vec3(.85,.04,.48).normalize();
    /** The patch with no stars in it: ahead along the hull, to the rail's side and up, where the second line runs out into the black. */
    public static final Vec3 GAP=new Vec3(-.55,.30,-.78).normalize();
    /** The gap's half-width and half-height in degrees: a door, twice as tall as it is wide. */
    public static final float GAP_HALF_WIDE=3.5F,GAP_HALF_HIGH=7F;
    /** Earth's width in degrees in the module, and at the far hatch. */
    public static final float EARTH_NEAR=8.5F,EARTH_FAR=.28F;

    /** How wide Earth is, in degrees, {@code along} (0 to 1) the hull. It falls by the same share with every step. */
    public static float earthDegrees(float along){return (float)(EARTH_NEAR*Math.pow(EARTH_FAR/EARTH_NEAR,Mth.clamp(along,0,1)));}
    /** How far along the hull a point is, 0 in the module and the airlock to 1 at the far hatch. Only how far north it is counts, so
     * every copy of the station, standing east or west of the first, reads the same. */
    public static float along(BlockPos base,Vec3 at){
        double z=at.z-base.getZ(),from=TetherSite.OUTER_HATCH.getZ(),to=TetherSite.FAR_HATCH.getZ();
        return (float)Mth.clamp((from-z)/(from-to),0,1);
    }
    /** Whether a direction falls in the gap. */
    public static boolean inGap(float x,float y,float z){
        var d=new Vec3(x,y,z);double length=d.length();if(length<1e-6)return false;d=d.scale(1/length);
        double ahead=d.dot(GAP);if(ahead<=0)return false;
        // The gap's own frame: right is level and square to it, up square to both.
        var right=GAP.cross(new Vec3(0,1,0)).normalize();var up=right.cross(GAP).normalize();
        return Math.abs(Math.toDegrees(Math.atan2(d.dot(right),ahead)))<=GAP_HALF_WIDE&&Math.abs(Math.toDegrees(Math.atan2(d.dot(up),ahead)))<=GAP_HALF_HIGH;
    }
}
