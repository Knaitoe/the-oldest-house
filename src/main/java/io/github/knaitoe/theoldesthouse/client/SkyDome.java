package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 0.4.827, the sky over the outdoor stories (docs/SKY_0_4_827.md). It used to be drawn on the inside of a box, so its corners and its flat
 * lid showed to anybody who looked up, and it never took the color of the haze the land goes into: hills stood pale against a darker sky,
 * and where a story's land stops, the edge showed. It is a dome now, one color all the way round at any height. From the horizon down the
 * sky is the haze itself. Above that the haze thins with height as the game's own does, sooner where a story lets its readers see further,
 * and the stars and the moon come through it by as much.
 */
public final class SkyDome {
    private SkyDome(){}
    /** The game's own sky is a sheet this many blocks over the eye, seen through the same air as the land. */
    public static final float SHEET=16;
    private static final int SEGMENTS=32;private static final float RADIUS=96;
    /** How high the dome's rings stand, in degrees: close together low down, where the haze changes most. */
    private static final float[] RINGS={-90,0,2,4,6,8,10,13,16,20,25,30,37,45,54,64,76,90};
    static final ResourceLocation MOON=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/environment/house_moon.png");
    /** Where the moon stands, how far off, and half its picture's width there. The moon itself is the middle quarter of the picture. */
    static final Vector3f MOON_AT=new Vector3f(0,36,-72).normalize();private static final float MOON_FAR=80,MOON_HALF=9.6F;

    /** The air a story's land goes into: its color, and how far anybody can see through it. */
    public record Haze(float r,float g,float b,float far){
        /** As the frame being drawn has it. */
        static Haze now(){var c=RenderSystem.getShaderFogColor();return new Haze(c[0],c[1],c[2],Math.max(1,RenderSystem.getShaderFogEnd()));}
        /** How much of a look goes into it, 1 being all: {@code up} is how high the look goes, 0 at the horizon and 1 straight up. */
        float over(float up){return up<=0?1:Math.min(1,SHEET/(far*up));}
    }
    /** What color the sky is at one height. */
    interface Shade{Vec3 at(float up);}

    /** Runs {@code draw} with the land's own fog set up in place of the sky's, so the sky can go into the same air, and puts the sky's back. */
    static void inTheLandsAir(Camera camera,float partial,boolean foggy,Runnable skyFog,Runnable draw){
        FogRenderer.setupFog(camera,FogRenderer.FogMode.FOG_TERRAIN,Math.max(Minecraft.getInstance().gameRenderer.getRenderDistance(),32),foggy,partial);
        try{draw.run();}finally{skyFog.run();}
    }
    /** The sky at every height, over the haze. */
    static Shade through(Haze haze,Shade sky){
        return up->{float k=haze.over(up);var c=sky.at(up);return new Vec3(c.x+(haze.r-c.x)*k,c.y+(haze.g-c.y)*k,c.z+(haze.b-c.z)*k);};
    }
    /** The whole dome, from straight down to straight up. */
    static void draw(Matrix4f view,Shade shade){
        RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.disableBlend();RenderSystem.setShaderColor(1,1,1,1);RenderSystem.setShader(GameRenderer::getPositionColorShader);
        try{
            var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
            for(int i=0;i+1<RINGS.length;i++){
                double a=Math.toRadians(RINGS[i]),b=Math.toRadians(RINGS[i+1]);var low=shade.at((float)Math.sin(a));var high=shade.at((float)Math.sin(b));
                for(int k=0;k<SEGMENTS;k++){vertex(out,view,a,k,low);vertex(out,view,a,k+1,low);vertex(out,view,b,k+1,high);vertex(out,view,b,k,high);}
            }
            BufferUploader.drawWithShader(out.buildOrThrow());
        }finally{RenderSystem.enableCull();RenderSystem.depthMask(true);}
    }
    private static void vertex(BufferBuilder out,Matrix4f view,double height,int segment,Vec3 c){
        double round=segment*Math.PI*2/SEGMENTS;float level=RADIUS*(float)Math.cos(height);
        out.addVertex(view,level*(float)Math.sin(round),RADIUS*(float)Math.sin(height),level*(float)Math.cos(round)).setColor((float)c.x,(float)c.y,(float)c.z,1);
    }
    /** What comes out at night, light laid over the sky behind it: the stars, fixed (home's own over the yard, YardSky), and the moon. */
    static void night(Matrix4f view,Haze haze,float night,boolean yard){lights(view,haze,night,yard,true);}
    /** The stars alone, over a story that has no moon. */
    static void stars(Matrix4f view,Haze haze,float night){lights(view,haze,night,false,false);}
    private static void lights(Matrix4f view,Haze haze,float night,boolean yard,boolean moon){
        RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();
        // 0.4.826: added to the sky, as the game adds its own. Laid over it, the ones just coming out at dusk were darker than a sky that
        // was still bright: black stars and a dark square of a moon.
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,GlStateManager.DestFactor.ONE);RenderSystem.setShaderColor(1,1,1,1);
        try{
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
            if(yard)YardSky.stars(out,view,haze,night);else stars(out,view,haze,night);
            var built=out.build();if(built!=null)BufferUploader.drawWithShader(built);
            float light=moon?night*(1-haze.over(MOON_AT.y)):0;
            if(light>.01F){
                RenderSystem.setShader(GameRenderer::getPositionTexColorShader);RenderSystem.setShaderTexture(0,MOON);
                out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
                for(int[] c:new int[][]{{-1,-1},{1,-1},{1,1},{-1,1}}){var at=facing(MOON_AT,MOON_FAR,c[0]*MOON_HALF,c[1]*MOON_HALF);out.addVertex(view,at.x,at.y,at.z).setUv((c[0]+1)/2F,(1-c[1])/2F).setColor(light,light,light,1);}
                BufferUploader.drawWithShader(out.buildOrThrow());
            }
        }finally{RenderSystem.defaultBlendFunc();RenderSystem.disableBlend();RenderSystem.enableCull();RenderSystem.depthMask(true);}
    }
    private static void stars(BufferBuilder out,Matrix4f view,Haze haze,float night){
        var random=new java.util.Random(48721);
        for(int i=0;i<140;i++){
            double round=random.nextDouble()*Math.PI*2,height=.12+random.nextDouble()*1.35;float size=.06F+random.nextFloat()*.07F,own=.4F+random.nextFloat()*.55F;
            var at=new Vector3f((float)(Math.cos(round)*Math.cos(height)),(float)Math.sin(height),(float)(Math.sin(round)*Math.cos(height)));float light=own*night*(1-haze.over(at.y));
            if(light<=.01F)continue;
            for(int[] c:new int[][]{{-1,-1},{1,-1},{1,1},{-1,1}}){var corner=facing(at,80,c[0]*size,c[1]*size);out.addVertex(view,corner.x,corner.y,corner.z).setColor(light,light,light,1);}
        }
    }
    /** A point beside the one that lies {@code far} off in this direction, across and up as an eye at the middle of the dome sees it. */
    private static Vector3f facing(Vector3f to,float far,float across,float up){
        var right=new Vector3f(to).cross(0,1,0).normalize();var over=new Vector3f(right).cross(to);
        return new Vector3f(to).mul(far).add(right.mul(across)).add(over.mul(up));
    }
}
