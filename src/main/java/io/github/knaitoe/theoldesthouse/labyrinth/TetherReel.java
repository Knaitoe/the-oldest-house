package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.world.phys.Vec3;

/**
 * 0.4.780, Tether's fourth beat, the reel (docs/TETHER_0_4_780.md): its stages in ticks from the moment a hand on the second line
 * makes it go slack, the suit's distance out along the line, the reader's breathing, and the drift. Pure: the server runs the reel
 * (Tether) and the client draws and hears it (client.TetherClient).
 */
public final class TetherReel {
    private TetherReel(){}
    /** The line goes slack; it reels in, fast, and the breath stops; the suit stops at arm's length; the growl; the reader's own line
     * parts and the drift begins; the dark begins; the hallway. */
    public static final int SLACK=0,REEL=40,STILL=100,GROWL=180,PART=240,DARK=300,WAKE=480;
    /** The dark's three parts, as LabyrinthDoors.sendBack takes them: coming on, held, and lifting in the hallway. */
    public static final int DARKEN=140,HOLD=40,FADE_OUT=40;
    /** The suit's distance out along the line before the reel, and at arm's length from the reader's eyes, in blocks; the drift's
     * speed, in blocks a tick. Far out is as far as the place reaches along the line from the far hatch. */
    public static final double FAR=18,ARM=1.6,DRIFT_SPEED=.06;
    /** The second line, from the far hatch out to the door-shaped gap in the stars. */
    public static final Vec3 LINE=TetherSky.GAP;
    /** The drift, toward the gap, a little more level than the line. */
    public static final Vec3 DRIFT=new Vec3(TetherSky.GAP.x,TetherSky.GAP.y*.5,TetherSky.GAP.z).normalize();
    /** How far out along the line the suit is {@code t} ticks after the slack: far out until the reel, then in fast, eased at both
     * ends, to arm's length, and kept there. */
    public static double suitDistance(int t){
        if(t<=REEL)return FAR;if(t>=STILL)return ARM;
        double u=(t-REEL)/(double)(STILL-REEL);return FAR+(ARM-FAR)*u*u*(3-2*u);
    }
    /** How lit the second line and the suit on it are at a distance from the camera, from 0 (black) to 1: lit within {@link #LIT_NEAR}
     * blocks, black beyond {@link #LIT_DARK}, so the line runs out into the black and the suit comes in out of it. */
    public static final double LIT_NEAR=6,LIT_DARK=15;
    public static float lit(double distance){
        if(distance<=LIT_NEAR)return 1;if(distance>=LIT_DARK)return 0;
        double u=(LIT_DARK-distance)/(LIT_DARK-LIT_NEAR);return (float)(u*u*(3-2*u));
    }
    public enum Breath{STEADY,QUICK,NONE}
    /** The breath inside the helmet: steady on the first two beats; quick on the second tether's and as the reel begins; none from the reel. */
    public static Breath breath(int beat,int t){return beat<=2?Breath.STEADY:beat==3||t<REEL?Breath.QUICK:Breath.NONE;}
    /** The breath as the reader's own client plays it: none once they are dead; steady until they commit; then as {@link #breath}. */
    public static Breath breathing(boolean alive,boolean committed,int beat,int t){return !alive?Breath.NONE:committed?breath(beat,t):Breath.STEADY;}
}
