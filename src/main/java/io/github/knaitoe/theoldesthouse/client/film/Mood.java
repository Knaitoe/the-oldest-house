package io.github.knaitoe.theoldesthouse.client.film;

/** 0.4.831: what the lamps and the sky of a shot give, worked out as the game works out its own light, so that a set is lit as a room of blocks is. */
public final class Mood {
    float lampR=1,lampG=1,lampB=1,lamp=1.5F,skyR=1,skyG=1,skyB=1,sky=1,darkR=.03F,darkG=.03F,darkB=.03F,gamma=.5F;
    /** Lamps of another color, or stronger or weaker than the game's (1). */
    public Mood lamps(int rgb,float power){lampR=(rgb>>16&255)/255F;lampG=(rgb>>8&255)/255F;lampB=(rgb&255)/255F;lamp=1.5F*power;return this;}
    public Mood sky(int rgb,float power){skyR=(rgb>>16&255)/255F;skyG=(rgb>>8&255)/255F;skyB=(rgb&255)/255F;sky=power;return this;}
    /** What is left where neither reaches. */
    public Mood dark(int rgb,float power){darkR=(rgb>>16&255)/255F*power;darkG=(rgb>>8&255)/255F*power;darkB=(rgb&255)/255F*power;return this;}
    public Mood gamma(float g){gamma=g;return this;}
    private static float curve(float level){float f=Math.max(0,Math.min(1,level/15));return f/(4-3*f);}
    private float bright(float x){x=x<0?0:x>1?1:x;float n=1-x,g=1-n*n*n*n;return x+(g-x)*gamma;}
    /** The light at a spot that lamps reach with {@code lamps} and the sky with {@code skies}, of 15 each. */
    public void at(float lamps,float skies,float[] rgb){
        float b=curve(lamps)*lamp,s=curve(skies)*sky,g=b*((b*.6F+.4F)*.6F+.4F),l=b*(b*b*.6F+.4F);
        rgb[0]=bright(b*lampR+s*skyR+darkR);rgb[1]=bright(g*lampG+s*skyG+darkG);rgb[2]=bright(l*lampB+s*skyB+darkB);
    }
    public static Mood day(){return new Mood().sky(0xFFFFFF,1);}
    public static Mood night(){return new Mood().sky(0x7A8CFF,.22F).dark(0x5060A0,.05F);}
    public static Mood indoors(){return new Mood().sky(0xFFFFFF,0).dark(0xFFE8D0,.05F);}
}
