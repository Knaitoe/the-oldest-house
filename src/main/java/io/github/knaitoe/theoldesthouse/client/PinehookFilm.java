package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.PinehookBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.PinehookRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * 0.4.811 (the owner: "Try to animate actual short flicks there, similar to how the jaws parody worked?" and "ensure to add audio cues
 * to the movies too"): a film playing on the cabin's television. Its picture (tools/draw_pinehook_art.py, textures/movie/pinehook_film_N)
 * is drawn over the set's screen a frame at a time on the level's clock, and its soundtrack's cues (tools/generate_pinehook_audio.py)
 * come from the set on the frames they belong to: every reader in the cabin sees and hears the same moment, with nothing sent for it.
 * Casey's film (stage 1): the organ, the slide whistle as the groom trips, the cake, the laugh track. The rented film (stage 2): crickets
 * by the lake, a drone as the figure comes up behind her, the stabbing strings, her scream.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class PinehookFilm {
    private PinehookFilm(){}
    /** Frames in a film, ticks a frame; how far round the reader the cabin's sets are looked for, and how often. */
    public static final int FRAMES=48,TICKS=4,LOOK=16,EVERY=20;
    public record Cue(int frame,Supplier<SoundEvent> sound,float volume){}
    public static final List<Cue> WEDDING=List.of(new Cue(0,PinehookRegistry.FILM_ORGAN,.8F),new Cue(18,PinehookRegistry.FILM_TRIP,.8F),
        new Cue(24,PinehookRegistry.FILM_SPLAT,.9F),new Cue(26,PinehookRegistry.FILM_LAUGH,.8F));
    public static final List<Cue> SLASHER=List.of(new Cue(0,PinehookRegistry.FILM_CRICKETS,.6F),new Cue(12,PinehookRegistry.FILM_DRONE,.8F),
        new Cue(28,PinehookRegistry.FILM_STAB,.9F),new Cue(36,PinehookRegistry.FILM_SCREAM,1F));
    static final ResourceLocation[] PICTURE={null,ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/movie/pinehook_film_1.png"),
        ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/movie/pinehook_film_2.png")};
    /** The frame showing at a moment of the level's clock. */
    public static int frame(long gameTime){return (int)Math.floorMod(gameTime/TICKS,(long)FRAMES);}
    public static List<Cue> cues(int film){return film==1?WEDDING:film==2?SLASHER:List.of();}

    private record Set(BlockPos at,Direction facing,int film){}
    private static final List<Set> SETS=new ArrayList<>();

    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();var level=mc.level;var p=mc.player;
        if(level==null||p==null||mc.isPaused())return;
        long now=level.getGameTime();
        if(now%EVERY==0){
            SETS.clear();
            if(NovelSceneClient.clockMode(level)==23){
                var c=p.blockPosition();
                for(var at:BlockPos.betweenClosed(c.offset(-LOOK,-6,-LOOK),c.offset(LOOK,6,LOOK))){
                    var s=level.getBlockState(at);
                    if(PinehookBlock.is(s,PinehookBlock.Kind.TV)&&s.getValue(PinehookBlock.STAGE)>0)SETS.add(new Set(at.immutable(),s.getValue(HorizontalDirectionalBlock.FACING),s.getValue(PinehookBlock.STAGE)));
                }
            }
        }
        if(now%TICKS!=0)return;
        int f=frame(now);
        for(var set:SETS)for(var cue:cues(set.film()))if(cue.frame()==f)
            level.playLocalSound(set.at().getX()+.5,set.at().getY()+.5,set.at().getZ()+.5,cue.sound().get(),SoundSource.RECORDS,cue.volume(),1F,false);
    }
    @SubscribeEvent public static void out(ClientPlayerNetworkEvent.LoggingOut e){SETS.clear();}

    /** The picture over each playing set's screen: texture pixels 3 to 13 across and 3 to 10 down of the set's front, a hair in front of it. */
    @SubscribeEvent public static void draw(RenderLevelStageEvent e){
        // 0.4.827: with the people, when the camera's turn is on the shared matrix (after the solid blocks the film hung before the reader).
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES||SETS.isEmpty())return;
        var mc=Minecraft.getInstance();if(mc.level==null)return;
        var cam=e.getCamera().getPosition();var buffers=mc.renderBuffers().bufferSource();
        int f=frame(mc.level.getGameTime());float v0=f/(float)FRAMES,v1=(f+1)/(float)FRAMES;
        var pose=e.getPoseStack();pose.pushPose();var last=pose.last();
        for(var set:SETS){
            if(!PinehookBlock.is(mc.level.getBlockState(set.at()),PinehookBlock.Kind.TV))continue;
            var type=RenderType.entityCutoutNoCull(PICTURE[set.film()]);var out=buffers.getBuffer(type);
            // In the model's own frame (facing north): the screen on the north face at z 2, the picture's left at x 13, its right at x 3.
            double z=2/16D-.002,l=13/16D,r=3/16D,top=13/16D,bottom=6/16D;
            var a=corner(set,l,top,z,cam);var b=corner(set,r,top,z,cam);var c=corner(set,r,bottom,z,cam);var d=corner(set,l,bottom,z,cam);
            var n=set.facing().getNormal();
            vertex(out,last,a,0,v0,n);vertex(out,last,b,1,v0,n);vertex(out,last,c,1,v1,n);vertex(out,last,d,0,v1,n);
            buffers.endBatch(type);
        }
        pose.popPose();
    }
    /** A point of the north-facing model turned to how the set stands (the block state's turn about the block's middle). */
    static Vec3 corner(Set set,double x,double y,double z,Vec3 cam){
        int turns=switch(set.facing()){case EAST->1;case SOUTH->2;case WEST->3;default->0;};
        for(int i=0;i<turns;i++){double nx=1-z,nz=x;x=nx;z=nz;}
        return new Vec3(set.at().getX()+x-cam.x,set.at().getY()+y-cam.y,set.at().getZ()+z-cam.z);
    }
    private static void vertex(com.mojang.blaze3d.vertex.VertexConsumer out,com.mojang.blaze3d.vertex.PoseStack.Pose pose,Vec3 at,float u,float v,net.minecraft.core.Vec3i n){
        out.addVertex(pose,(float)at.x,(float)at.y,(float)at.z).setColor(-1).setUv(u,v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose,n.getX(),n.getY(),n.getZ());
    }
}
