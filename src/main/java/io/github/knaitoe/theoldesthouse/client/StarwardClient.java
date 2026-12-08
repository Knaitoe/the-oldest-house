package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.StarwardCourse;
import io.github.knaitoe.theoldesthouse.labyrinth.StarwardSky;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherSky;
import io.github.knaitoe.theoldesthouse.network.StarwardPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4f;

/**
 * 0.4.812, Starward's sky (labyrinth.StarwardSky, docs/STARWARD_0_4_812.md), drawn from client.HouseOutsideEffects in place of the
 * House's: black, the station's stars, Earth large off the east side, and the shooting stars, each from the world's clock.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class StarwardClient {
    private StarwardClient(){}
    private static BlockPos cachedAt,cachedBase;private static Object cachedLevel;private static VertexBuffer stars;
    /** Whether the camera stands on the course, in the dimension outside the House. */
    public static boolean here(){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||!mc.level.dimension().equals(HouseDimensions.OUTSIDE)||!HouseSightlineState.hasOrigin())return false;
        var at=mc.gameRenderer.getMainCamera().getBlockPosition();
        if(cachedLevel!=mc.level||!at.equals(cachedAt)){cachedLevel=mc.level;cachedAt=at.immutable();cachedBase=StarwardCourse.baseAt(HouseSightlineState.origin(),at);}
        return cachedBase!=null;
    }
    public static void drawSky(Matrix4f view,Matrix4f projection,float partial){
        HouseOutsideEffects.drawAsh(view,Vec3.ZERO);
        RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShaderColor(1,1,1,1);
        try{
            if(stars==null)stars=TetherClient.buildStars(false);
            stars.bind();stars.drawWithShader(view,projection,GameRenderer.getPositionColorShader());VertexBuffer.unbind();
            float distance=60,half=distance*(float)Math.tan(Math.toRadians(StarwardSky.EARTH_DEGREES)/2);
            var ahead=StarwardSky.EARTH;var right=ahead.cross(new Vec3(0,1,0)).normalize();var up=right.cross(ahead).normalize();var middle=ahead.scale(distance);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);RenderSystem.setShaderTexture(0,TetherClient.EARTH);
            var earth=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
            float[][] corners={{-1,-1,0,1},{1,-1,1,1},{1,1,1,0},{-1,1,0,0}};
            for(var c:corners){var at=middle.add(right.scale(c[0]*half)).add(up.scale(c[1]*half));earth.addVertex(view,(float)at.x,(float)at.y,(float)at.z).setUv(c[2],c[3]);}
            BufferUploader.drawWithShader(earth.buildOrThrow());
            var level=Minecraft.getInstance().level;if(level!=null){written(view,level.getGameTime()+partial);shootingStar(view,level.getGameTime()+partial);}
        }finally{RenderSystem.disableBlend();RenderSystem.enableCull();RenderSystem.depthMask(true);RenderSystem.setShaderColor(1,1,1,1);RenderSystem.defaultBlendFunc();}
    }
    private static StarwardPayload record=StarwardPayload.NONE;private static float[] writing=new float[0];
    /** The record holder, from the server: written in the sky from now on. */
    public static void record(StarwardPayload p){record=p;writing=StarwardSky.writing(p.name(),p.ticks());}
    @SubscribeEvent public static void out(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut e){record(StarwardPayload.NONE);}
    /** The record holder's name and time in stars ahead of the course, each twinkling on its own. */
    static void written(Matrix4f view,double time){
        if(writing.length==0)return;
        RenderSystem.setShader(GameRenderer::getPositionColorShader);RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,GlStateManager.DestFactor.ONE);
        var q=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(int i=0;i+4<=writing.length;i+=4){
            var d=new Vec3(writing[i],writing[i+1],writing[i+2]);var p=d.scale(RADIUS);float size=.32F*writing[i+3];
            var u=d.cross(new Vec3(0,1,0)).normalize().scale(size);var v=u.cross(d).normalize().scale(size);
            float a=(.7F+.3F*(float)Math.sin(time*.11+i*1.7))*(writing[i+3]<1?.75F:1);
            for(float[] c:new float[][]{{1,1},{1,-1},{-1,-1},{-1,1}}){var at=p.add(u.scale(c[0])).add(v.scale(c[1]));q.addVertex(view,(float)at.x,(float)at.y,(float)at.z).setColor(1F,.95F,.8F,a);}
        }
        BufferUploader.drawWithShader(q.buildOrThrow());RenderSystem.defaultBlendFunc();
    }
    static final int SEGMENTS=12;static final float TAIL=.3F,WIDTH=.45F,RADIUS=70;
    /** The shooting star crossing now, if one is: a bright head and a tail that thins and fades behind it, gone as it ends. */
    static void shootingStar(Matrix4f view,double time){
        var s=StarwardSky.crossing(time);if(s==null)return;float u=s.along(time);
        float fade=u<=1?1:Math.max(0,1-(u-1)/.35F),head=Math.min(u,1),tail=Math.max(0,u-TAIL);if(head<=tail)return;
        RenderSystem.setShader(GameRenderer::getPositionColorShader);RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,GlStateManager.DestFactor.ONE);
        var b=Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_STRIP,DefaultVertexFormat.POSITION_COLOR);
        for(int i=0;i<=SEGMENTS;i++){
            float k=i/(float)SEGMENTS,at=tail+(head-tail)*k;var p=s.at(at).scale(RADIUS);
            var next=s.at(Math.min(1,at+.01F)).subtract(s.at(Math.max(0,at-.01F)));var side=next.cross(p).normalize().scale(WIDTH*k);
            float a=k*k*s.bright()*fade;
            var l=p.add(side);var r=p.subtract(side);
            b.addVertex(view,(float)l.x,(float)l.y,(float)l.z).setColor(.85F,.92F,1F,a);
            b.addVertex(view,(float)r.x,(float)r.y,(float)r.z).setColor(.85F,.92F,1F,a);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        // The head: a small bright square facing the camera's middle of the sky.
        var p=s.at(head).scale(RADIUS);var u1=p.cross(new Vec3(0,1,0)).normalize().scale(.55);var v1=u1.cross(p).normalize().scale(.55);
        var q=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);float a=s.bright()*fade;
        for(float[] c:new float[][]{{1,1},{1,-1},{-1,-1},{-1,1}}){var at=p.add(u1.scale(c[0])).add(v1.scale(c[1]));q.addVertex(view,(float)at.x,(float)at.y,(float)at.z).setColor(1,1,1,a);}
        BufferUploader.drawWithShader(q.buildOrThrow());
    }
    @SubscribeEvent public static void fogColour(ViewportEvent.ComputeFogColor e){if(here()){e.setRed(0);e.setGreen(0);e.setBlue(0);}}
    @SubscribeEvent public static void fog(ViewportEvent.RenderFog e){
        if(e.getMode()!=FogRenderer.FogMode.FOG_TERRAIN||!here())return;
        e.setNearPlaneDistance(e.getFarPlaneDistance()*.96F);e.setCanceled(true);
    }
}
