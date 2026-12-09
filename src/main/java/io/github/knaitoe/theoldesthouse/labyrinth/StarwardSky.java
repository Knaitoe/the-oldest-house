package io.github.knaitoe.theoldesthouse.labyrinth;

import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.812, Starward's sky (docs/STARWARD_0_4_812.md), as numbers the reader's client draws from (client.StarwardClient) and the cases
 * read: the station's stars, Earth large and low off the course's east side, and shooting stars (the owner: "shooting stars should
 * trigger in the sky sometimes too"). Each stretch of {@link #WINDOW} ticks has one or none, worked out from the world's clock alone,
 * so every reader on the course sees the same star at the same moment.
 */
public final class StarwardSky {
    private StarwardSky(){}
    /** Earth: off the course's east side and a little below the deck. */
    public static final Vec3 EARTH=new Vec3(.9,-.18,-.25).normalize();
    public static final float EARTH_DEGREES=22;
    public static final int WINDOW=120;
    /** The share of windows with a star in them. */
    public static final float CHANCE=.25F;
    /** A shooting star: from {@code start} (a game time) for {@code ticks}, from one point of the sky to another (yaw and height in
     * degrees), its brightness 0 to 1. */
    public record Star(long start,int ticks,float yaw0,float pitch0,float yaw1,float pitch1,float bright){
        /** Where its head is, {@code u} (0 to 1) of the way along. */
        public Vec3 at(float u){return dir(Mth.lerp(u,yaw0,yaw1),Mth.lerp(u,pitch0,pitch1));}
        /** How far along it is at a time, or below 0 before it and above 1 after. */
        public float along(double time){return (float)((time-start)/ticks);}
    }
    public static Vec3 dir(float yaw,float pitch){double y=Math.toRadians(yaw),p=Math.toRadians(pitch);return new Vec3(Math.cos(p)*Math.sin(y),Math.sin(p),-Math.cos(p)*Math.cos(y));}
    /** The star in a window, or none. */
    public static @Nullable Star star(long window){
        var r=new java.util.Random(window*0x9E3779B97F4A7C15L^274L);r.nextInt();
        if(r.nextFloat()>CHANCE)return null;
        int ticks=14+r.nextInt(16);long start=window*WINDOW+r.nextInt(WINDOW-ticks);
        float yaw=r.nextFloat()*360-180,pitch=30+r.nextFloat()*32,turn=(25+r.nextFloat()*25)*(r.nextBoolean()?1:-1),drop=12+r.nextFloat()*14;
        return new Star(start,ticks,yaw,pitch,yaw+turn,pitch-drop,.7F+r.nextFloat()*.3F);
    }
    /** The star crossing the sky at a time, or none. */
    public static @Nullable Star crossing(double time){
        long window=(long)Math.floor(time/WINDOW);var s=star(window);
        if(s==null)return null;float u=s.along(time);return u>=0&&u<=1.35F?s:null;
    }

    /** Where the record holder's name is written: ahead of a reader going along the course (north), well up the sky. */
    public static final Vec3 WRITTEN=new Vec3(0,.85,-1).normalize();
    /** The widest the name runs across the sky, and the most a star of it is apart from the next, in degrees. */
    public static final float WRITTEN_WIDE=64,WRITTEN_CELL=1.6F;
    /**
     * The record holder's name in stars (StarFont), and their time in smaller ones under it, as directions from the reader: the name
     * centred on {@link #WRITTEN}, as wide as it may be up to {@link #WRITTEN_WIDE}. Each star is four floats: x, y, z and its size
     * (1 for the name, .7 for the time). None for no name.
     */
    public static float[] writing(String name,int ticks){
        if(name==null||name.isBlank())return new float[0];
        var out=new java.util.ArrayList<Float>();
        float cell=Math.min(WRITTEN_CELL,WRITTEN_WIDE/(name.length()*(StarFont.WIDE+1)));
        line(out,name,cell,0,1);
        var time=StarwardTexts.time(ticks);line(out,time,cell*.6F,-(StarFont.HIGH+3)*cell,.7F);
        var a=new float[out.size()];for(int i=0;i<a.length;i++)a[i]=out.get(i);return a;
    }
    /** Facing the writing (north), right is east and up is up. */
    private static final Vec3 RIGHT=WRITTEN.cross(new Vec3(0,1,0)).normalize(),UP=RIGHT.cross(WRITTEN).normalize();
    private static void line(java.util.List<Float> out,String text,float cell,float down,float size){
        float wide=text.length()*(StarFont.WIDE+1)*cell-cell;
        for(int i=0;i<text.length();i++){char c=text.charAt(i);
            for(int x=0;x<StarFont.WIDE;x++)for(int y=0;y<StarFont.HIGH;y++){
                if(!StarFont.lit(c,x,y))continue;
                double across=-wide/2+(i*(StarFont.WIDE+1)+x)*cell,up=down+(StarFont.HIGH/2F-y)*cell;
                var d=WRITTEN.add(RIGHT.scale(Math.tan(Math.toRadians(across)))).add(UP.scale(Math.tan(Math.toRadians(up)))).normalize();
                out.add((float)d.x);out.add((float)d.y);out.add((float)d.z);out.add(size);
            }
        }
    }
}
