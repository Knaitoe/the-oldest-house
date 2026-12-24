package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.labyrinth.LakeHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.LakeHouseDive;
import io.github.knaitoe.theoldesthouse.labyrinth.LakeHouseInterior;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.830: what draws at a diver in the third lake: the water going down in the pool under the house, and the end of the helmet's hose. In the
 * reader's own game, a little every tick, added to how fast they swim. The server used to send a speed for both, four times a second, and
 * each took the place of the swimmer's own. Plain arithmetic, checked in {@code gametest.LakeHouseTests}.
 */
public final class LakePulls {
    /** Where the hose is coupled, over the compressor on the raft. */
    private static final Vec3 COUPLING=Vec3.atCenterOf(LakeHouse.COMPRESSOR).add(0,.3,0);
    private static final double DOWN=.014;
    private LakePulls(){}
    /** The pool draws down whoever is in it or over it, most in its middle. Feet from the scene's base. */
    public static Vec3 pool(Vec3 r){
        var pool=LakeHouseInterior.BASIN;if(!pool.contains(r))return Vec3.ZERO;
        double side=Math.min(Math.min(r.x-pool.minX,pool.maxX-r.x),Math.min(r.z-pool.minZ,pool.maxZ-r.z));
        return new Vec3(0,-DOWN*Mth.clamp(side,.2,1)*Mth.clamp((pool.maxY-r.y)/2,.1,1),0);
    }
    /** The hose lets nobody farther than its length; at its end it holds, and is no harder than it has to be. The diver's chest from the scene's base. */
    public static Vec3 hose(Vec3 chest){
        var back=COUPLING.subtract(chest);double over=back.length()-LakeHouseDive.HOSE;
        return over<=0?Vec3.ZERO:back.normalize().scale(Math.min(.095,.012+over*.1));
    }
}
