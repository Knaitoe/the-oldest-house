package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.HeDidItRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.TheDrawing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 0.4.819, He Did It: the name Bea wrote under the figure, in pencil along the sheet's clear bottom rows. The sheet's model is drawn
 *  facing north on the south face of its block; this turns with it. Only the name is ever sent to the client. */
public final class HeDidItDrawingRenderer implements BlockEntityRenderer<TheDrawing.Sheet> {
    private static final int PENCIL=0xFF44404E;
    public HeDidItDrawingRenderer(BlockEntityRendererProvider.Context c){}
    @Override public void render(TheDrawing.Sheet be,float partial,PoseStack pose,MultiBufferSource out,int light,int overlay){
        if(be.name==null||be.name.isEmpty())return;
        Font font=Minecraft.getInstance().font;int w=font.width(be.name);if(w<=0)return;
        var facing=be.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        pose.pushPose();
        pose.translate(.5,0,.5);pose.mulPose(Axis.YP.rotationDegrees(180-facing.toYRot()));pose.translate(-.5,0,-.5);
        // Rows 13 and 14 of the sheet: two pixels up from its bottom edge, just proud of its face.
        pose.translate(.5,2/16.0,15/16.0-.003);pose.mulPose(Axis.YP.rotationDegrees(180));
        float s=Math.min((2.2F/16)/font.lineHeight,(11F/16)/w);pose.scale(s,-s,s);
        font.drawInBatch(be.name,-w/2F,-font.lineHeight/2F,PENCIL,false,pose.last().pose(),out,Font.DisplayMode.NORMAL,0,light);
        pose.popPose();
    }
    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Registration {@SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerBlockEntityRenderer(HeDidItRegistry.DRAWING_ENTITY.get(),HeDidItDrawingRenderer::new);}}
}
