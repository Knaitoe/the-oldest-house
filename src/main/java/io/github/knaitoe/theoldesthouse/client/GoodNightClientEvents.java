package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.DanielEntity;
import io.github.knaitoe.theoldesthouse.labyrinth.GoodNightRegistry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 0.4.810, A Good Night Out: Daniel's rig (DanielModel, written by tools/draw_daniel.py) and its renderer. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class GoodNightClientEvents {
    private GoodNightClientEvents(){}
    @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){e.registerLayerDefinition(DanielModel.LAYER,DanielModel::createBodyLayer);}
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(GoodNightRegistry.DANIEL.get(),DanielRenderer::new);}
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
}
