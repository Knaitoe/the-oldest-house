package io.github.knaitoe.theoldesthouse.client;

/**
 * 0.4.830: the third lake's water, by its depth alone: its color, and how far one sees in it. The game brightens the color of its own water
 * the longer one is under it, to a blue brighter than anything at the bottom of this lake: the drowned house's doorways and windows shone, and
 * its walls did not. Here it is a murky green near the light, dark against which the roof shows as a darker shape, and all but black
 * where the house stands; and it closes in little by little on the way down. Plain arithmetic, checked in {@code gametest.LakeHouseTests}.
 */
public final class LakeWater {
    /** Just under the surface, and where no light comes; and the blocks down in which it falls to about a third. */
    private static final float[] SHALLOW={.085F,.21F,.175F},DEEP={.004F,.012F,.011F};
    private static final double FADES=6;
    private LakeWater(){}
    /** Red, green and blue of the water far off, for eyes this many blocks under the surface. */
    public static float[] color(double depth){
        float light=(float)Math.exp(-Math.max(0,depth)/FADES);var c=new float[3];
        for(int i=0;i<3;i++)c[i]=DEEP[i]+(SHALLOW[i]-DEEP[i])*light;
        return c;
    }
    /** How many blocks off everything is lost in it: from the raft's side the roof can be made out to its eaves; at the front door, the walls beside it. */
    public static float far(double depth){return (float)(depth<15?26-14*Math.max(0,depth)/15:Math.max(4,12-(depth-15)*.6));}
}
