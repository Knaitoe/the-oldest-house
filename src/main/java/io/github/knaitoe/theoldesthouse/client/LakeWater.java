package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.labyrinth.LakeHouseInterior;
import io.github.knaitoe.theoldesthouse.labyrinth.LakeHouse;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.830: the third lake's water: its color, and how far one sees in it. The game brightens the color of its own water the longer one is
 * under it, to a blue brighter than anything at the bottom of this lake: the drowned house's doorways and windows shone, and its walls did
 * not. Here it is a murky green near the light, dark against which the roof shows as a darker shape, and all but black where the house
 * stands; and it closes in little by little on the way down. The pool under the house has a dim, warm water of its own, clear enough to see
 * the dress come down through it; there is steam in the cedar room; and with every lamp on the rooms are clear from end to end.
 * Plain arithmetic, checked in {@code gametest.LakeHouseTests}.
 */
public final class LakeWater {
    /** Just under the surface, and where no light comes; and the blocks down in which it falls to about a third. */
    private static final float[] SHALLOW={.085F,.21F,.175F},DEEP={.004F,.012F,.011F};
    private static final double FADES=6;
    private static final float[] WARM={.066F,.045F,.022F},STEAM={.34F,.255F,.17F},CLEAR={.028F,.06F,.046F};
    private LakeWater(){}
    /** Red, green and blue of the water far off, for eyes this many blocks under the surface. */
    public static float[] color(double depth){return mix(DEEP,SHALLOW,(float)Math.exp(-Math.max(0,depth)/FADES));}
    /** How many blocks off everything is lost in it: from the raft's side the roof can be made out to its eaves; at the front door, the walls beside it. */
    public static float far(double depth){return (float)(depth<15?26-14*Math.max(0,depth)/15:Math.max(4,12-(depth-15)*.6));}
    /** The same for eyes at a place, from the scene's base, and whether every lamp in the house is on for whoever sees with them. */
    public static float[] color(Vec3 eyes,boolean lit){
        if(lit)return LakeHouse.within(eyes)?CLEAR.clone():color(-eyes.y);
        return mix(mix(color(-eyes.y),WARM,pool(eyes)),STEAM,steam(eyes));
    }
    public static float far(Vec3 eyes,boolean lit){
        if(lit)return LakeHouse.within(eyes)?34:Math.max(24,far(-eyes.y));
        return Mth.lerp(steam(eyes),Mth.lerp(pool(eyes),far(-eyes.y),15),4.5F);
    }
    private static float[] mix(float[] one,float[] other,float share){var c=new float[3];for(int i=0;i<3;i++)c[i]=one[i]+(other[i]-one[i])*share;return c;}
    /** How much of the pool's own water is about the eyes: all of it in the hall of the pool, less down the passage, none on any floor above. */
    private static float pool(Vec3 eyes){
        var basin=LakeHouseInterior.BASIN;if(eyes.y>basin.maxY+.5)return 0;
        double x=Math.max(Math.max(basin.minX-eyes.x,eyes.x-basin.maxX),0),z=Math.max(Math.max(basin.minZ-eyes.z,eyes.z-basin.maxZ),0);
        return (float)Mth.clamp(1-(Math.hypot(x,z)-3)/5,0,1);
    }
    /** And how much of the cedar room's, from its door inward. */
    private static float steam(Vec3 eyes){var in=LakeHouseInterior.SAUNA_ROOM;return eyes.y<in.minY||eyes.y>in.maxY||eyes.z<in.minZ||eyes.z>in.maxZ||eyes.x>in.maxX?0:(float)Mth.clamp((eyes.x-in.minX+.8)/1.2,0,1);}
}
