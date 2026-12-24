package io.github.knaitoe.theoldesthouse.client.film;

import io.github.knaitoe.theoldesthouse.labyrinth.ShelfFilm;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.util.Mth;

/**
 * 0.4.831: one of the films from the shop's shelves, shot anew each time it is watched. What is said and heard in it, and how long each
 * shot is, is written in {@link ShelfFilm}, which the server reads as well; here is what is to be seen.
 */
public abstract class Film {
    /** The picture, as wide to its height as the glass of the shop's set. */
    public static final int W=160,H=128;
    protected final Raster r=new Raster(W,H,2);protected int[] rgb;public final ShelfFilm reel;private Stage lion;private Actor roarer;
    protected Film(ShelfFilm reel){this.reel=reel;}
    /** Draws the tick {@code t} of a shot of {@code n} ticks into {@link #r}; answers whether it left something there, or has laid a card into {@link #rgb} itself. */
    protected abstract void shoot(String shot,int t,int n);
    /** How worn it looks; the silent one is older than the tapes. */
    protected void wear(int tick){Look.tape(rgb,W,H,tick,1);}

    /** The film's picture at a tick from its start, 0xRRGGBB. The same array each time. */
    public final int[] frame(int tick){
        tick=Mth.clamp(tick,0,reel.length()-1);var shot=reel.at(tick);int t=tick-shot.start(),n=shot.ticks();
        r.fogFrom=1e8F;r.fogTo=1e8F+1;rgb=null;
        if(shot.name().equals("ident"))ident(t,n);else shoot(shot.name(),t,n);
        if(rgb==null)rgb=r.picture();after(shot.name(),t,n);
        var said=reel.said(tick);if(said!=null)words(said);
        wear(tick);return rgb;
    }
    /** Over the finished picture of a shot, before its words: a fade, a card, a color. */
    protected void after(String shot,int t,int n){}
    protected void words(String said){Type.caption(rgb,W,H,said);}
    /** The company's own beginning: a villager looks out of a ring of film, and says what it always says. */
    private void ident(int t,int n){
        if(lion==null){lion=new Stage(-2,-2,-2,2,2,2).lamp(0,0,0,15);lion.build();roarer=new Actor(ModelLayers.VILLAGER,"entity/villager/villager").wear(Tex.of("entity/villager/type/plains"));}
        r.clear(0x0B0A12);r.look(0,1.66,2.05,0,1.62,0,46,0);float say=Mth.clamp(1-Math.abs(t-24)/9F,0,1);
        roarer.rest().at(0,0,0,Mth.sin(t*.09F)*26*(1-say)).turn("head",-9*say+Mth.sin(t*2.1F)*1.5F*say,0,Mth.sin(t*1.7F)*2*say);roarer.part("head.nose").y+=say*.35F;
        roarer.draw(r,lion,new Mood().lamps(0xFFF4E0,1.05F));rgb=r.picture();
        // The ring, with the holes a film is drawn along by.
        for(int y=0;y<H;y++)for(int x=0;x<W;x++){
            float dx=x+.5F-W/2F,dy=y+.5F-54,d=(float)Math.sqrt(dx*dx+dy*dy);if(d<37)continue;int c=0x0B0A12;
            if(d<49){double a=Math.atan2(dy,dx)+t*.012;boolean hole=Math.floorMod((int)Math.floor(a*26/Math.PI),2)==0&&(d>38.5F&&d<41||d>45&&d<47.5F);c=hole?0x0B0A12:d<38||d>48?0x7A5A18:0xD8A83C;}rgb[y*W+x]=c;
        }
        Type.middle(rgb,W,H,"HRMM PICTURES",110,1,0xE8C468,1);Look.fade(rgb,0,Math.max(1-t/8F,(t-n+9)/8F));
    }

    // ------------------------------------------------------------------------------------------------ what every film needs
    protected static double ease(double k){k=Mth.clamp(k,0,1);return k*k*(3-2*k);}
    /** From 0 at one tick to 1 at another. */
    protected static double over(double t,double from,double to){return Mth.clamp((t-from)/(to-from),0,1);}
    protected static double mix(double a,double b,double k){return a+(b-a)*k;}
    /** A camera somebody holds: a little up and down, a little to the side. */
    protected static double held(int t,double by,double turn){return (Math.sin(t*.13+turn*2.1)+Math.sin(t*.071+turn)*.7)*by;}
    /** A flat picture that always faces the camera. */
    protected void card(Tex tex,double x,double y,double z,double wide,double high,int tint,float alpha,int mode){
        var a=r.across();var u=r.upward();float[] v=new float[4*Raster.C];
        for(int i=0;i<4;i++){double sx=i==0||i==1?-wide/2:wide/2,sy=i==0||i==3?high/2:-high/2;int o=i*Raster.C;v[o]=(float)(x+a[0]*sx+u[0]*sy);v[o+1]=(float)(y+a[1]*sx+u[1]*sy);v[o+2]=(float)(z+a[2]*sx+u[2]*sy);v[o+3]=sx<0?0:1;v[o+4]=sy>0?0:1;v[o+5]=(tint>>16&255)/255F;v[o+6]=(tint>>8&255)/255F;v[o+7]=(tint&255)/255F;}
        r.quad(tex,v,mode,alpha);
    }
    /** A flat picture that lies or hangs in the set: its upper left corner, and the ways to the right and down it. */
    protected void sheet(Tex tex,double x,double y,double z,double rx,double ry,double rz,double dx,double dy,double dz,int tint,float alpha,int mode){
        float[] v=new float[4*Raster.C];for(int i=0;i<4;i++){double a=i==0||i==1?0:1,b=i==0||i==3?0:1;int o=i*Raster.C;v[o]=(float)(x+rx*a+dx*b);v[o+1]=(float)(y+ry*a+dy*b);v[o+2]=(float)(z+rz*a+dz*b);v[o+3]=(float)a;v[o+4]=(float)b;v[o+5]=(tint>>16&255)/255F;v[o+6]=(tint>>8&255)/255F;v[o+7]=(tint&255)/255F;}
        r.quad(tex,v,mode,alpha);
    }
    private static final Tex HALO=halo();
    private static Tex halo(){int n=32;var p=new int[n*n];for(int y=0;y<n;y++)for(int x=0;x<n;x++){double d=Math.hypot(x-15.5,y-15.5)/15.5,k=Math.max(0,1-d);p[y*n+x]=(int)(255*k*k)<<24|0xFFFFFF;}return Tex.made(n,n,p);}
    /** Light in the air round something that shines. */
    protected void glow(double x,double y,double z,double size,int color,float alpha){card(HALO,x,y,z,size,size,color,alpha,Raster.GLOW);}
    /** The round shadow under whoever stands on a floor. */
    protected void under(double x,double y,double z,double size){sheet(HALO,x-size/2,y+.012,z-size/2,size,0,0,0,0,size,0,.6F,Raster.BLEND);}
    protected static final Tex PLAIN=Tex.made(1,1,new int[]{-1});
    /** The light at a spot of a set, as a color to lay over things that are neither blocks nor bodies. */
    protected static int light(Stage s,Mood m,double x,double y,double z){float[] l=new float[3];m.at(s.lit(x,y,z,false),s.lit(x,y,z,true),l);return dim(0xFFFFFF,l);}
    protected static int dim(int rgb,float[] l){return (int)Math.min(255,(rgb>>16&255)*l[0])<<16|(int)Math.min(255,(rgb>>8&255)*l[1])<<8|(int)Math.min(255,(rgb&255)*l[2]);}
    protected static int times(int a,int b){return (a>>16&255)*(b>>16&255)/255<<16|(a>>8&255)*(b>>8&255)/255<<8|(a&255)*(b&255)/255;}
    private static final float[] FACES={1,.5F,.8F,.8F,.6F,.6F};
    /** A box of one color or one picture (its ends another): cups, balloons, a pillow, whatever the game has no block for. */
    protected void cube(Tex side,Tex ends,double x0,double y0,double z0,double x1,double y1,double z1,int tint){
        for(int f=0;f<6;f++){
            float k=FACES[f];int c=dim(tint,new float[]{k,k,k});double w=x1-x0,h=y1-y0,d=z1-z0;
            switch(f){case 0->sheet(ends,x0,y1,z0,w,0,0,0,0,d,c,1,Raster.CUT);case 1->sheet(ends,x0,y0,z1,w,0,0,0,0,-d,c,1,Raster.CUT);case 2->sheet(side,x1,y1,z0,-w,0,0,0,-h,0,c,1,Raster.CUT);
                case 3->sheet(side,x0,y1,z1,w,0,0,0,-h,0,c,1,Raster.CUT);case 4->sheet(side,x0,y1,z0,0,0,d,0,-h,0,c,1,Raster.CUT);default->sheet(side,x1,y1,z1,0,0,-d,0,-h,0,c,1,Raster.CUT);}
        }
    }
    protected void cube(double x0,double y0,double z0,double x1,double y1,double z1,int rgb){cube(PLAIN,PLAIN,x0,y0,z0,x1,y1,z1,rgb);}
    /** A red balloon on its string, as round as boxes get; {@code squeeze} of 1 is as it hangs in the air. */
    protected void balloon(double x,double y,double z,double size,double squeeze,int lit){
        double w=size*.5*squeeze,h=size*.62/Math.max(.45,squeeze);int red=times(0xE0261C,lit),deep=times(0xB4160F,lit);
        cube(x-w*.3,y+h*.42,z-w*.3,x+w*.3,y+h*.5,z+w*.3,red);cube(x-w*.5,y-h*.26,z-w*.5,x+w*.5,y+h*.42,z+w*.5,red);cube(x-w*.34,y-h*.42,z-w*.34,x+w*.34,y-h*.26,z+w*.34,deep);cube(x-w*.1,y-h*.5,z-w*.1,x+w*.1,y-h*.42,z+w*.1,deep);
        cube(x-w*.36,y+h*.12,z+w*.5,x-w*.2,y+h*.3,z+w*.52,times(0xFFB0A8,lit));cube(x-.006,y-h*.5-size*1.1,z-.006,x+.006,y-h*.5,z+.006,times(0xE8E4DC,lit));
    }
    /** Rain between the camera and as far off as {@code far}, and where it strikes the ground at {@code floor}. */
    protected void rain(int t,int count,double far,double floor,int color){
        var random=new java.util.Random(11);var a=r.across();double fx=a[2],fz=-a[0];
        for(int i=0;i<count;i++){
            double off=.8+random.nextDouble()*far,side=(random.nextDouble()-.5)*(off*1.9+1),phase=random.nextDouble(),speed=.075+random.nextDouble()*.02,high=8;double down=(phase+t*speed)%1,x=r.ex+a[0]*side+fx*off,z=r.ez+a[2]*side+fz*off,y=r.ey+high/2-down*high;
            if(y<floor){if(y>floor-.6)sheet(PLAIN,x-.05,floor+.02,z-.05,.1,0,0,0,0,.1,color,.45F,Raster.BLEND);continue;}
            double w=.006+off*.0016;sheet(PLAIN,x-a[0]*w,y+.42,z-a[2]*w,a[0]*w*2,0,a[2]*w*2,.03,-.42,0,color,.3F,Raster.BLEND);
        }
    }
    /** Stars that keep their places in the sky whichever way the camera turns. */
    protected void stars(int count,int color,float alpha){
        var dot=Tex.made(2,2,new int[]{-1,-1,-1,-1});var random=new java.util.Random(7);
        for(int i=0;i<count;i++){double a=random.nextDouble()*Math.PI*2,h=.08+random.nextDouble()*1.2,d=180;double y=Math.sin(h)*d,f=Math.cos(h)*d;card(dot,r.ex+Math.cos(a)*f,r.ey+y,r.ez+Math.sin(a)*f,.9+random.nextDouble()*.7,.9+random.nextDouble()*.7,color,alpha*(.4F+random.nextFloat()*.6F),Raster.GLOW);}
    }
}
