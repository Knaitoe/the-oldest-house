package io.github.knaitoe.theoldesthouse.client.film;

import io.github.knaitoe.theoldesthouse.client.Comfort;

/** 0.4.831: what a print and a rented tape do to a film: grain, scratches and dust, the frame that never quite sits still, colors that run to the side, the torn lines at the foot. */
final class Look {
    private Look(){}
    private static int seed;
    static void roll(long s){seed=(int)(s*7919+13);}
    static float rand(){seed=seed*1103515245+12345;return ((seed>>>8)&0xFFFF)/65535F;}
    private static int clip(float v){return v<0?0:v>255?255:(int)v;}
    /** Black and white, or toward any one color: {@code k} of 1 is all of it. */
    static void grade(int[] rgb,int toward,float k,float bright,float contrast){
        int tr=toward>>16&255,tg=toward>>8&255,tb=toward&255;
        for(int i=0;i<rgb.length;i++){int c=rgb[i];float l=Tex.lum(c)/255F,r=(c>>16&255)*(1-k)+tr*l*k,g=(c>>8&255)*(1-k)+tg*l*k,b=(c&255)*(1-k)+tb*l*k;
            rgb[i]=clip((r*bright-110)*contrast+110)<<16|clip((g*bright-110)*contrast+110)<<8|clip((b*bright-110)*contrast+110);}
    }
    /** Toward one color: 0 is the picture, 1 only the color. */
    static void fade(int[] rgb,int color,double k){if(k<=0)return;float q=(float)Math.min(1,k);for(int i=0;i<rgb.length;i++)rgb[i]=Raster.mix(rgb[i],color,q);}
    /** Dark outside a round opening, as the old cameras closed on a face. {@code open} of 1.3 shows all of it. */
    static void iris(int[] rgb,int w,int h,double cx,double cy,double open){
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){float d=(float)(Math.hypot((x-cx)/(h/2.0),(y-cy)/(h/2.0))-open);if(d>0)rgb[y*w+x]=Raster.mix(rgb[y*w+x],0,Math.min(1,d*9));}
    }
    /** The tape: what every film from the shelf has been through. */
    static void tape(int[] rgb,int w,int h,int t,float wear){
        roll(t);float lit=.965F+rand()*.05F;int band=(int)((t*.9F)%(h*9))-12;var row=new int[w];int hop=rand()<.02F*wear?1:0;
        for(int y=0;y<h;y++){
            int from=Math.min(h-1,y+hop);System.arraycopy(rgb,from*w,row,0,w);boolean torn=Math.abs(y-band)<3;
            int shift=torn?(int)(rand()*5*wear):rand()<.012F*wear?1:0;if(y>=h-2)shift+=(int)(rand()*5);
            for(int x=0;x<w;x++){
                int c=row[Math.floorMod(x-shift,w)],l=row[Math.floorMod(x-shift-1,w)];
                // A tape holds light and dark well and color badly: it runs a little to the right.
                float r=(c>>16&255)*.72F+(l>>16&255)*.28F,g=(c>>8&255)*.86F+(l>>8&255)*.14F,b=(c&255)*.7F+(l&255)*.3F;
                float dx=(x-w/2F)/(w/2F),dy=(y-h/2F)/(h/2F),m=lit*(1-.2F*(dx*dx+dy*dy));float n=(rand()-.5F)*9*wear+(torn&&rand()<.2F?55:0);
                rgb[y*w+x]=clip(r*m+n+3)<<16|clip(g*m+n+2)<<8|clip(b*m+n+4);
            }
        }
    }
    /** The print a silent film has come down on: it flickers (as far as Distortion Effects allow), it is scratched, and there is dust in the gate. */
    static void old(int[] rgb,int w,int h,int t){
        roll(t/2*31L+5);float lit=.95F+(rand()-.5F)*.13F*Comfort.effects();int hop=rand()<.25F?1:0;
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){int c=rgb[Math.min(h-1,y+hop)*w+x];float n=(rand()-.5F)*20;rgb[y*w+x]=clip((c>>16&255)*lit+n)<<16|clip((c>>8&255)*lit+n)<<8|clip((c&255)*lit+n);}
        for(int k=0;k<2;k++)if(rand()<.24F){int x=(int)(rand()*w),light=rand()<.6F?0xE8E0D0:0x101010;int top=(int)(rand()*h/2),foot=top+(int)(rand()*h);for(int y=top;y<Math.min(h,foot);y++)rgb[y*w+x]=Raster.mix(rgb[y*w+x],light,.45F);}
        for(int k=(int)(rand()*5);k>0;k--){int x=(int)(rand()*(w-2)),y=(int)(rand()*(h-2)),light=rand()<.5F?0xF0E8D8:0x181410;rgb[y*w+x]=light;if(rand()<.5F)rgb[y*w+x+1]=light;if(rand()<.4F)rgb[(y+1)*w+x]=light;}
        // The corners of the old frame are round.
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){int cx=Math.max(0,Math.max(12-x,x-(w-13))),cy=Math.max(0,Math.max(12-y,y-(h-13)));if(cx*cx+cy*cy>132)rgb[y*w+x]=0x060606;}
    }
}
