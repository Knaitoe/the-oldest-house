package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.labyrinth.LakeHouse;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.830: the drowned house's front door is one block wide, between two handrails, and a dive is one breath long. Whoever swims for it, in or out, is
 * drawn to its middle, sideways and under the lintel, a little more weakly than they swim; it is the reader's own game that does it, as it is
 * the reader's own game that swims. Who looks elsewhere, is not near it or is through it is left alone. Plain arithmetic, checked in
 * {@code gametest.LakeHouseTests}.
 */
public final class LakeDoorway {
    private static final double MIDDLE=LakeHouse.FRONT_DOOR.getX()+.5,WALL=LakeHouse.FRONT_DOOR.getZ(),SILL=LakeHouse.FRONT_DOOR.getY();
    /** How far off a swimmer is drawn: along the way through, to each side of it, and over the sill. */
    private static final double BEFORE=4,BESIDE=1.8,OVER=2.8;
    /** A share of the way still to go and of the speed across to be lost, a tick; and the most of it, sideways and downward. */
    private static final double DRAW=.04,EASE=.25,MOST=.03,MOST_DOWN=.02;
    private LakeDoorway(){}
    /** What to add to a swimmer's speed this tick: where they are and how fast, and which way they look, from the scene's base. */
    public static Vec3 help(Vec3 r,Vec3 speed,Vec3 look){
        if(Math.abs(look.z)<.5||Math.abs(r.x-MIDDLE)>BESIDE||r.y<SILL-.6||r.y>SILL+OVER)return Vec3.ZERO;
        // How far short of the wall, on the side they swim from; a body is through once it is past the opening.
        double before=look.z<0?r.z-(WALL+1):WALL-r.z;if(before>BEFORE||before<-1.6)return Vec3.ZERO;
        double across=Mth.clamp((MIDDLE-r.x)*DRAW-speed.x*EASE,-MOST,MOST),down=r.y>SILL+1.1?Mth.clamp((SILL+.7-r.y)*DRAW-speed.y*EASE,-MOST_DOWN,MOST_DOWN):0;
        return new Vec3(across,down,0);
    }
}
