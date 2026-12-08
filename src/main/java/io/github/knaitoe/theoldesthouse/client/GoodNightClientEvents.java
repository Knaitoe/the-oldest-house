package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.DanielEntity;
import io.github.knaitoe.theoldesthouse.labyrinth.DanielFace;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import io.github.knaitoe.theoldesthouse.labyrinth.GoodNightRegistry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 0.4.810, A Good Night Out: Daniel's rig (DanielModel, written by tools/draw_daniel.py) and its renderer; his face where he flung it, and
 *  the blood (DanielFace). */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class GoodNightClientEvents {
    private GoodNightClientEvents(){}
    @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){e.registerLayerDefinition(DanielModel.LAYER,DanielModel::createBodyLayer);}
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(GoodNightRegistry.DANIEL.get(),DanielRenderer::new);
        e.registerEntityRenderer(GoodNightRegistry.FACE.get(),FaceRenderer::new);}
    static final class DanielRenderer extends MobRenderer<DanielEntity,DanielModel>{
        DanielRenderer(EntityRendererProvider.Context c){super(c,new DanielModel(c.bakeLayer(DanielModel.LAYER)),.6F);}
        @Override public ResourceLocation getTextureLocation(DanielEntity e){return DanielModel.SKIN;}
        /** His shadow widens as he does. */
        @Override public void render(DanielEntity e,float yaw,float partial,PoseStack poses,net.minecraft.client.renderer.MultiBufferSource buffers,int light){
            shadowRadius=e.form()==DanielEntity.HUMAN?.5F:.5F+.45F*(e.form()==DanielEntity.CHANGING?e.change():1);super.render(e,yaw,partial,poses,buffers,light);}
        /** No death roll and no red flash: he is not dying that way. */
        @Override protected float getFlipDegrees(DanielEntity e){return 0;}
        @Override protected boolean shouldShowName(DanielEntity e){return false;}
    }
    /**
     * The man's face, flat against whatever it hit, in a splash of blood, turned as it landed; turning over in the air while it flies.
     * The face is the rig's own (DanielModel.face, the pieces of it the beast wore), so it is the face he had. POOL is the blood alone,
     * wider, on the floor.
     */
    public static final class FaceRenderer extends EntityRenderer<DanielFace>{
        private static final ResourceLocation SPLATTER=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/misc/blood_splatter.png");
        /** Splashes in textures/misc/blood_splatter.png, each (u, v, size) in its 256 texels. */
        private static final int[][] SPLASHES={{0,0,52},{196,0,60},{0,92,48},{214,124,42},{30,206,50},{176,190,46},{148,56,46},{70,40,40}};
        private final DanielModel model;
        FaceRenderer(EntityRendererProvider.Context c){super(c);model=new DanielModel(c.bakeLayer(DanielModel.LAYER));shadowRadius=0;}
        @Override public ResourceLocation getTextureLocation(DanielFace e){return DanielModel.SKIN;}
        @Override public void render(DanielFace e,float yaw,float partial,PoseStack poses,MultiBufferSource buffers,int light){
            poses.pushPose();var out=e.stuck();
            if(out!=null)lay(poses,out,e.roll());
            else{float spin=(e.tickCount+partial)*28;poses.mulPose(Axis.YP.rotationDegrees(spin*.7F+e.getId()*40));poses.mulPose(Axis.XP.rotationDegrees(spin));}
            draw(poses,buffers,model,light,e.kind(),out!=null,e.getId());
            poses.popPose();super.render(e,yaw,partial,poses,buffers,light);
        }
        /** Turns the pose so that -z points out of the face of the block it lies on, then turns it about that by roll. */
        static void lay(PoseStack poses,Direction out,float roll){
            if(out==Direction.UP)poses.mulPose(Axis.XP.rotationDegrees(90));
            else if(out==Direction.DOWN)poses.mulPose(Axis.XP.rotationDegrees(-90));
            else poses.mulPose(Axis.YP.rotationDegrees(180-out.toYRot()));
            poses.mulPose(Axis.ZP.rotationDegrees(roll));
        }
        /** The blood (when it lies on something) and the face over it (unless it is only blood), with -z the way it faces. */
        static void draw(PoseStack poses,MultiBufferSource buffers,DanielModel model,int light,int kind,boolean lying,int seed){
            if(lying){var s=SPLASHES[Math.floorMod(seed,SPLASHES.length)];float half=kind==DanielFace.POOL?.85F:.6F;
                var v=buffers.getBuffer(RenderType.entityTranslucent(SPLATTER));var m=poses.last();float u0=s[0]/256F,v0=s[1]/256F,u1=(s[0]+s[2])/256F,v1=(s[1]+s[2])/256F,z=.025F;
                float[][] at={{-half,-half,u0,v1},{half,-half,u1,v1},{half,half,u1,v0},{-half,half,u0,v0}};
                for(var a:at)v.addVertex(m,a[0],a[1],z).setColor(0xFFFFFFFF).setUv(a[2],a[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(m,0,0,-1);}
            if(kind!=DanielFace.FACE)return;
            poses.pushPose();poses.translate(0,0,lying?-.01F:0);poses.scale(-1,-1,1);
            model.face(poses,buffers.getBuffer(RenderType.entityCutoutNoCull(DanielModel.SKIN)),light,OverlayTexture.NO_OVERLAY);
            poses.popPose();
        }
    }
}
