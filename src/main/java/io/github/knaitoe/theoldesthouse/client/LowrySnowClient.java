package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.LowrySnow;
import io.github.knaitoe.theoldesthouse.labyrinth.NovelRooms;
import io.github.knaitoe.theoldesthouse.network.LowrySnowPayload;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/**
 * 0.4.795, Until Evening: the snow past the cut as this reader last heard it (LowrySnowPayload), and what it looks like. The white comes
 * in by how far they have walked (LowryRideClient's fog asks {@link #fogEnd}); the terminal's light is drawn through it toward the cut's
 * mouth, wherever that truly is, fading as they go, until it is gone; their own tracks lie behind them for fifteen seconds, moved with
 * them when the field moves them back across it; their breath shows; and lying down the white closes over everything. Other readers they
 * are not to see are not drawn. All of it stops when they leave the place or log out.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class LowrySnowClient {
    private LowrySnowClient(){}
    @Nullable private static LowrySnowPayload snow;
    private static Set<UUID> hide=Set.of();
    private static long lyingSince=-1;
    /** How long tracks lie, and how far apart. */
    static final int TRACKS_FOR=300;static final double STRIDE=.75;
    private record Track(double x,double y,double z,float yaw,long at){}
    private static final ArrayDeque<Track> TRACKS=new ArrayDeque<>();
    private static Vec3 last,prev;private static boolean left;
    private static final ResourceLocation GLOW=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/block/lowry/glow.png");
    private static final ResourceLocation SNOW=ResourceLocation.withDefaultNamespace("textures/block/snow.png");

    public static void accept(LowrySnowPayload p){
        var mc=Minecraft.getInstance();
        hide=Set.copyOf(new HashSet<>(p.hide()));
        if(!p.in()){clear(false);return;}
        if(p.lying()&&lyingSince<0)lyingSince=mc.level==null?0:mc.level.getGameTime();
        if(!p.lying())lyingSince=-1;
        snow=p;
    }
    private static void clear(boolean all){snow=null;lyingSince=-1;TRACKS.clear();last=prev=null;if(all)hide=Set.of();}
    /** Whether this reader is in the snow. */
    public static boolean active(){return snow!=null&&here();}
    /** 0.4.826: whether they are where the snow is at all: nobody is kept from being drawn anywhere else, whatever was last said. */
    private static boolean here(){var level=Minecraft.getInstance().level;return level!=null&&level.dimension().equals(NovelRooms.dimension(LabyrinthPlace.UNTIL_EVENING));}
    /** How far the white lets them see: by how far they have walked, and, lying down, closing over everything. */
    public static float fogEnd(float from){
        var s=snow;if(s==null)return from;float end=LowrySnow.fogEnd(s.walked(),from);
        var mc=Minecraft.getInstance();
        if(lyingSince>=0&&mc.level!=null){float t=Mth.clamp((mc.level.getGameTime()-lyingSince)/40F,0,1);end=Mth.lerp(t,end,.3F);}
        return end;
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();var me=mc.player;
        if(snow==null){if(!hide.isEmpty()&&!here())hide=Set.of();return;}
        if(mc.level==null||me==null||!active()){clear(true);return;}
        long now=mc.level.getGameTime();
        while(!TRACKS.isEmpty()&&now-TRACKS.peekFirst().at()>TRACKS_FOR)TRACKS.pollFirst();
        var at=me.position();
        if(prev!=null){
            double dx=at.x-prev.x,dz=at.z-prev.z;
            // Moved back across the field: the tracks go with them.
            if(dx*dx+dz*dz>36){var moved=new ArrayDeque<Track>();for(var t:TRACKS)moved.add(new Track(t.x()+dx,t.y(),t.z()+dz,t.yaw(),t.at()));TRACKS.clear();TRACKS.addAll(moved);if(last!=null)last=last.add(dx,0,dz);}
        }
        prev=at;
        if(last==null)last=at;
        if(me.onGround()&&at.distanceToSqr(last)>=STRIDE*STRIDE&&lyingSince<0){
            float yaw=(float)Math.toDegrees(Math.atan2(-(at.x-last.x),at.z-last.z));double side=left?.14:-.14;left=!left;
            double r=Math.toRadians(yaw);
            TRACKS.addLast(new Track(at.x+Math.cos(r)*side,at.y,at.z+Math.sin(r)*side,yaw,now));last=at;
        }
        // Breath, every two seconds or so, faster as they tire.
        int every=Mth.clamp(40-(int)(snow.walked()/12),18,40);
        if(lyingSince<0&&now%every==0){
            var look=me.getLookAngle();var eye=me.getEyePosition();
            for(int i=0;i<3;i++)mc.level.addParticle(ParticleTypes.CLOUD,eye.x+look.x*.55,eye.y-.18+look.y*.4,eye.z+look.z*.55,look.x*.02,.005,look.z*.02);
        }
    }

    @SubscribeEvent public static void hidden(RenderPlayerEvent.Pre e){if(!hide.isEmpty()&&here()&&hide.contains(e.getEntity().getUUID()))e.setCanceled(true);}

    @SubscribeEvent public static void draw(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_WEATHER||!active())return;
        var s=snow;var mc=Minecraft.getInstance();if(s==null||mc.level==null)return;
        var cam=e.getCamera().getPosition();var pose=e.getPoseStack();var buffers=mc.renderBuffers().bufferSource();
        long now=mc.level.getGameTime();
        // Their tracks, pressed into the snow, fading.
        var print=RenderType.entityTranslucent(SNOW);var out=buffers.getBuffer(print);var m=pose.last();int ov=OverlayTexture.NO_OVERLAY;
        for(var t:TRACKS){
            float a=.5F*(1-Mth.clamp((now-t.at())/(float)TRACKS_FOR,0,1));if(a<=0)continue;
            int light=LevelRenderer.getLightColor(mc.level,BlockPos.containing(t.x(),t.y()+.2,t.z()));
            int colour=((int)(a*255)<<24)|0x8C96A8;
            double r=Math.toRadians(t.yaw());float cx=(float)(t.x()-cam.x),cy=(float)(t.y()+.015-cam.y),cz=(float)(t.z()-cam.z);
            float ax=(float)(-Math.sin(r)),az=(float)Math.cos(r),bx=(float)Math.cos(r),bz=(float)Math.sin(r);
            float hl=.16F,hw=.08F;
            float[][] c={{cx-ax*hl-bx*hw,cz-az*hl-bz*hw},{cx+ax*hl-bx*hw,cz+az*hl-bz*hw},{cx+ax*hl+bx*hw,cz+az*hl+bz*hw},{cx-ax*hl+bx*hw,cz-az*hl+bz*hw}};
            float[][] uv={{0,0},{0,1},{1,1},{1,0}};
            for(int i=0;i<4;i++)out.addVertex(m,c[i][0],cy,c[i][1]).setColor(colour).setUv(uv[i][0]*.3F,uv[i][1]*.5F).setOverlay(ov).setLight(light).setNormal(m,0,1,0);
        }
        buffers.endBatch(print);
        // The terminal's light, toward the cut's mouth as it truly is, drawn through the white.
        var b=s.base();
        double lx=b.getX()+LowrySnow.MOUTH_X-s.offX(),lz=b.getZ()+LowrySnow.MOUTH_Z-s.offZ();
        double dx=lx-cam.x,dz=lz-cam.z,far=Math.sqrt(dx*dx+dz*dz);
        float a=s.lost()||lyingSince>=0?0:LowrySnow.light(far);
        if(a>.01F&&far>.5){
            // Placed close, so nothing near hides it, and kept the size it would be at its distance.
            double near=1.6,ux=dx/far,uz=dz/far;float size=(float)Mth.clamp(.9*(1-far/LowrySnow.LIGHT_FOR)+.25,.25,1.1);
            float px=(float)(ux*near),py=(float)(b.getY()+1.2-cam.y),pz=(float)(uz*near);
            py=(float)Mth.clamp(py,-.6,.2);
            float rx=(float)-uz*size/2,rz=(float)ux*size/2,h=size*.7F;
            var glow=RenderType.entityTranslucentEmissive(GLOW);var g=buffers.getBuffer(glow);
            int colour=((int)(a*255)<<24)|0xFFE2B0;int full=LightTexture.FULL_BRIGHT;
            g.addVertex(m,px-rx,py-h/2,pz-rz).setColor(colour).setUv(0,1).setOverlay(ov).setLight(full).setNormal(m,0,1,0);
            g.addVertex(m,px+rx,py-h/2,pz+rz).setColor(colour).setUv(1,1).setOverlay(ov).setLight(full).setNormal(m,0,1,0);
            g.addVertex(m,px+rx,py+h/2,pz+rz).setColor(colour).setUv(1,0).setOverlay(ov).setLight(full).setNormal(m,0,1,0);
            g.addVertex(m,px-rx,py+h/2,pz-rz).setColor(colour).setUv(0,0).setOverlay(ov).setLight(full).setNormal(m,0,1,0);
            // And its back, whichever way the quad is culled.
            g.addVertex(m,px-rx,py+h/2,pz-rz).setColor(colour).setUv(0,0).setOverlay(ov).setLight(full).setNormal(m,0,1,0);
            g.addVertex(m,px+rx,py+h/2,pz+rz).setColor(colour).setUv(1,0).setOverlay(ov).setLight(full).setNormal(m,0,1,0);
            g.addVertex(m,px+rx,py-h/2,pz+rz).setColor(colour).setUv(1,1).setOverlay(ov).setLight(full).setNormal(m,0,1,0);
            g.addVertex(m,px-rx,py-h/2,pz-rz).setColor(colour).setUv(0,1).setOverlay(ov).setLight(full).setNormal(m,0,1,0);
            float fs=RenderSystem.getShaderFogStart(),fe=RenderSystem.getShaderFogEnd();
            FogRenderer.setupNoFog();
            buffers.endBatch(glow);
            RenderSystem.setShaderFogStart(fs);RenderSystem.setShaderFogEnd(fe);
        }
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){clear(true);}
}
