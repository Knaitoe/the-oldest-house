package io.github.knaitoe.theoldesthouse.client.film;

import com.mojang.blaze3d.platform.NativeImage;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntUnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

/**
 * 0.4.831: a picture in the memory, as 0xAARRGGBB, with three smaller ones for what is far away. The game's own are read from whatever
 * resources are in use, so a film is cast and built with the reader's own pack; nothing of theirs is kept in the mod.
 */
public final class Tex {
    private static final Map<String,Tex> READ=new ConcurrentHashMap<>();
    /** What was asked for and is not there. */
    static final java.util.Set<String> MISSED=ConcurrentHashMap.newKeySet();
    public final int w,h;final int[][] mips;
    /** Whether any of it lets through what is behind it, rather than only being there or not. */
    final boolean clear;
    /** The other frames of a picture that moves, this one first, and how many ticks each is up. */
    private Tex[] frames;private int ticks=2;

    private Tex(int w,int h,int[] argb){
        this.w=w;this.h=h;mips=new int[4][];mips[0]=argb;boolean c=false;for(int p:argb){int a=p>>>24;if(a>40&&a<225){c=true;break;}}clear=c;
        for(int m=1,mw=w,mh=h;m<4;m++){if(mw%2!=0||mh%2!=0){mips[m]=null;break;}mips[m]=half(mips[m-1],mw,mh);mw/=2;mh/=2;}
    }
    private static int[] half(int[] in,int w,int h){
        var out=new int[w/2*(h/2)];
        for(int y=0;y<h/2;y++)for(int x=0;x<w/2;x++){
            int a=0,r=0,g=0,b=0;for(int i=0;i<4;i++){int p=in[(y*2+i/2)*w+x*2+i%2],k=p>>>24;a+=k;r+=(p>>16&255)*k;g+=(p>>8&255)*k;b+=(p&255)*k;}
            out[y*(w/2)+x]=a==0?0:Math.min(255,(a+2)/4)<<24|r/a<<16|g/a<<8|b/a;
        }
        return out;
    }
    public static Tex made(int w,int h,int[] argb){return new Tex(w,h,argb);}
    /** One of the game's own by its place in the resources: {@code entity/creeper/creeper}, {@code block/oak_planks}. */
    public static Tex of(String name){return READ.computeIfAbsent(name,n->read(n.contains(":")?ResourceLocation.parse(n).withPrefix("textures/").withSuffix(".png"):ResourceLocation.withDefaultNamespace("textures/"+n+".png")));}
    /** Everything that was read goes again: another pack, or no film any more. */
    public static void forget(){READ.clear();}
    private static Tex read(ResourceLocation at){
        try(var in=Minecraft.getInstance().getResourceManager().open(at);var image=NativeImage.read(in)){
            int w=image.getWidth(),h=image.getHeight();var all=new int[w*h];
            for(int y=0;y<h;y++)for(int x=0;x<w;x++){int c=image.getPixelRGBA(x,y);all[y*w+x]=c&0xFF00FF00|(c&255)<<16|c>>16&255;}
            // A picture that moves is its frames one under the other.
            boolean moves=h>w&&h%w==0&&Minecraft.getInstance().getResourceManager().getResource(at.withSuffix(".mcmeta")).isPresent();
            if(!moves)return new Tex(w,h,all);
            var frames=new Tex[h/w];for(int i=0;i<frames.length;i++)frames[i]=new Tex(w,w,java.util.Arrays.copyOfRange(all,i*w*w,(i+1)*w*w));
            frames[0].frames=frames;return frames[0];
        }catch(Exception e){MISSED.add(at.toString());TheOldestHouse.LOGGER.warn("A film's picture {} could not be read",at,e);return new Tex(2,2,new int[]{0xFF000000,0xFFF800F8,0xFFF800F8,0xFF000000});}
    }
    public Tex now(int t){return frames==null?this:frames[Math.floorMod(t/ticks,frames.length)];}
    public int at(int x,int y){return mips[0][Math.floorMod(y,h)*w+Math.floorMod(x,w)];}
    /** This picture with every color put through {@code f} (0xRRGGBB in and out) inside a part of it; what is not there stays away. */
    public Tex dyed(int x0,int y0,int x1,int y1,IntUnaryOperator f){
        var out=mips[0].clone();for(int y=y0;y<y1;y++)for(int x=x0;x<x1;x++){int i=y*w+x,p=out[i];if(p>>>24>0)out[i]=p&0xFF000000|f.applyAsInt(p&0xFFFFFF)&0xFFFFFF;}
        return new Tex(w,h,out);
    }
    public Tex dyed(IntUnaryOperator f){return dyed(0,0,w,h,f);}
    /** What is laid down at a spot: its place, and what is there now (0xAARRGGBB in and out). */
    public interface Brush{int at(int x,int y,int argb);}
    public Tex painted(Brush f){var out=mips[0].clone();for(int y=0;y<h;y++)for(int x=0;x<w;x++)out[y*w+x]=f.at(x,y,out[y*w+x]);return new Tex(w,h,out);}
    /** Another picture of the same size laid over this one. */
    public Tex under(Tex top){
        var out=mips[0].clone();for(int i=0;i<out.length&&i<top.mips[0].length;i++){int p=top.mips[0][i];if(p>>>24>127)out[i]=p;}
        return new Tex(w,h,out);
    }
    /** How light a color is, 0 to 255. */
    public static int lum(int rgb){return ((rgb>>16&255)*77+(rgb>>8&255)*150+(rgb&255)*29)>>8;}
    /** A dye: the cloth's own light and dark in another color. */
    public static IntUnaryOperator dye(int rgb,float gain){return p->{float k=Math.min(1.6F,lum(p)/128F*gain);return Math.min(255,(int)((rgb>>16&255)*k))<<16|Math.min(255,(int)((rgb>>8&255)*k))<<8|Math.min(255,(int)((rgb&255)*k));};}
}
