package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherClipItem;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherSky;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherSound;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

/**
 * 0.4.779, Tether as the reader's own client has it (docs/TETHER_0_4_779.md): inside the suit. Every sound that was playing stops at
 * the door and every new one is dropped but the breathing, beat four's growl and the menu's clicks (labyrinth.TetherSound); the
 * breathing plays close and steady, for this reader alone; and in first person the visor's rim is drawn over the screen. The visor is
 * drawn at full strength whatever the comfort settings: the scene needs it seen. Over it all, Tether's sky (labyrinth.TetherSky): black,
 * the yard's stars but those in the gap, and Earth; the fog is black and kept back past the hull's far end.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class TetherClient {
    private TetherClient(){}
    static final ResourceLocation EARTH=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/environment/tether_earth.png");
    static final ResourceLocation VISOR=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/gui/tether_visor.png");
    private static BlockPos cachedAt;private static boolean cachedHere,was;private static Object cachedLevel;
    private static Breath breath;private static int retry;private static VertexBuffer stars;

    /** Whether the camera stands in Tether's place, in the dimension outside the House. */
    public static boolean here(){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||!mc.level.dimension().equals(HouseDimensions.OUTSIDE)||!HouseSightlineState.hasOrigin())return false;
        var at=mc.gameRenderer.getMainCamera().getBlockPosition();
        if(cachedLevel!=mc.level||!at.equals(cachedAt)){cachedLevel=mc.level;cachedAt=at.immutable();cachedHere=LabyrinthPlaces.placeAt(HouseSightlineState.origin(),at)==LabyrinthPlace.TETHER;}
        return cachedHere;
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();boolean now=here();
        if(now&&!was){mc.getSoundManager().stop();mc.getMusicManager().stopPlaying();breath=null;}
        was=now;
        if(breath!=null&&(!now||mc.level!=breath.world||mc.player!=breath.reader)){mc.getSoundManager().stop(breath);breath=null;}
        if(!now)return;
        mc.getMusicManager().stopPlaying();
        if(breath!=null&&!mc.getSoundManager().isActive(breath)&&++retry>=40){retry=0;breath=null;}
        if(breath==null&&mc.player!=null&&mc.level!=null){breath=new Breath(mc.level,mc.player);retry=0;mc.getSoundManager().play(breath);}
    }

    @SubscribeEvent public static void sound(PlaySoundEvent e){
        var sound=e.getSound();if(sound!=null&&here()&&!TetherSound.kept(sound.getLocation()))e.setSound(null);
    }

    /** Tether's sky, drawn from client.HouseOutsideEffects in place of the House's: black all round, the yard's fixed stars and Tether's
     * own faint ones but those in the gap, steady, and Earth as wide as the camera's place along the hull gives it. */
    public static void drawSky(Matrix4f view,Matrix4f projection,Vec3 camera){
        HouseOutsideEffects.drawAsh(view,Vec3.ZERO);
        RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShaderColor(1,1,1,1);
        try{
            if(stars==null)stars=buildStars();
            stars.bind();stars.drawWithShader(view,projection,GameRenderer.getPositionColorShader());VertexBuffer.unbind();
            var origin=HouseSightlineState.hasOrigin()?HouseSightlineState.origin():null;
            float along=origin==null?0:TetherSky.along(LabyrinthPlaces.base(origin,LabyrinthPlace.TETHER),camera);
            float distance=60,half=distance*(float)Math.tan(Math.toRadians(TetherSky.earthDegrees(along))/2);
            var ahead=TetherSky.EARTH;var right=ahead.cross(new Vec3(0,1,0)).normalize();var up=right.cross(ahead).normalize();var middle=ahead.scale(distance);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);RenderSystem.setShaderTexture(0,EARTH);
            var earth=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
            float[][] corners={{-1,-1,0,1},{1,-1,1,1},{1,1,1,0},{-1,1,0,0}};
            for(var c:corners){var at=middle.add(right.scale(c[0]*half)).add(up.scale(c[1]*half));earth.addVertex(view,(float)at.x,(float)at.y,(float)at.z).setUv(c[2],c[3]);}
            BufferUploader.drawWithShader(earth.buildOrThrow());
        }finally{RenderSystem.disableBlend();RenderSystem.enableCull();RenderSystem.depthMask(true);RenderSystem.setShaderColor(1,1,1,1);}
    }
    /** The yard's stars and Tether's own (labyrinth.TetherSky.field), but those in the gap, built once: they never move. */
    private static VertexBuffer buildStars(){
        var builder=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        var q=YardSky.quads();float light=.85F;
        for(int i=0;i+12<=q.length;i+=12){
            float cx=(q[i]+q[i+3]+q[i+6]+q[i+9])/4,cy=(q[i+1]+q[i+4]+q[i+7]+q[i+10])/4,cz=(q[i+2]+q[i+5]+q[i+8]+q[i+11])/4;
            if(TetherSky.inGap(cx,cy,cz))continue;
            for(int c=0;c<4;c++)builder.addVertex(q[i+c*3],q[i+c*3+1],q[i+c*3+2]).setColor(light,light,light,1);
        }
        var f=TetherSky.field();float scale=YardSky.RADIUS/100F;
        for(int i=0;i+TetherSky.STRIDE<=f.length;i+=TetherSky.STRIDE){
            if(TetherSky.inGap(f[i],f[i+1],f[i+2]))continue;
            var d=new Vec3(f[i],f[i+1],f[i+2]);var u=(Math.abs(d.y)>.95?d.cross(new Vec3(1,0,0)):d.cross(new Vec3(0,1,0))).normalize();var v=d.cross(u);
            var middle=d.scale(YardSky.RADIUS);float size=f[i+3]*scale,shine=f[i+4];
            for(float[] k:new float[][]{{1,1},{1,-1},{-1,-1},{-1,1}}){var at=middle.add(u.scale(k[0]*size)).add(v.scale(k[1]*size));builder.addVertex((float)at.x,(float)at.y,(float)at.z).setColor(shine,shine,shine,1);}
        }
        var buffer=new VertexBuffer(VertexBuffer.Usage.STATIC);buffer.bind();buffer.upload(builder.buildOrThrow());VertexBuffer.unbind();
        return buffer;
    }
    /** Black, as space is. */
    @SubscribeEvent public static void fogColour(ViewportEvent.ComputeFogColor e){if(here()){e.setRed(0);e.setGreen(0);e.setBlue(0);}}
    /** Kept back, so the hull's far end is sharp to the edge of what the client draws. */
    @SubscribeEvent public static void fog(ViewportEvent.RenderFog e){
        if(e.getMode()!=FogRenderer.FogMode.FOG_TERRAIN||!here())return;
        e.setNearPlaneDistance(e.getFarPlaneDistance()*.96F);e.setCanceled(true);
    }

    /** Close and inside the helmet, heard by this reader alone, steady. */
    private static final class Breath extends AbstractTickableSoundInstance {
        final ClientLevel world;final LocalPlayer reader;
        Breath(ClientLevel w,LocalPlayer p){super(TetherRegistry.BREATH.get(),SoundSource.PLAYERS,RandomSource.create());world=w;reader=p;looping=true;relative=true;attenuation=Attenuation.NONE;volume=.32F;x=y=z=0;}
        @Override public boolean canPlaySound(){return reader.isAlive();}
        @Override public void tick(){if(!here()||Minecraft.getInstance().player!=reader||Minecraft.getInstance().level!=world)stop();}
    }

    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Layer{
        private Layer(){}
        /** 0.4.780: the clip's model turns to its spent look while it waits for the next day. */
        @SubscribeEvent public static void setup(FMLClientSetupEvent e){e.enqueueWork(()->ItemProperties.register(TetherRegistry.CLIP.get(),
            ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"spent"),(stack,level,entity,seed)->TetherClipItem.spent(stack)?1:0));}
        /** In first person, the visor's rim over the whole screen, beneath the HUD. */
        @SubscribeEvent public static void register(RegisterGuiLayersEvent e){
            e.registerBelowAll(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"tether_visor"),(g,delta)->{
                var mc=Minecraft.getInstance();if(mc.player==null||!mc.options.getCameraType().isFirstPerson()||!here())return;
                RenderSystem.enableBlend();
                g.blit(VISOR,0,0,-90,0F,0F,g.guiWidth(),g.guiHeight(),g.guiWidth(),g.guiHeight());
                RenderSystem.disableBlend();
            });
        }
    }
}
