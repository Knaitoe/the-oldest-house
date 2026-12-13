package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsChair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

/** 0.4.817: the ridden wheelchair, drawn as the chair block it replaced, turned the way its rider looks. */
public final class PeopleLightsChairRenderer extends EntityRenderer<PeopleLightsChair> {
    public PeopleLightsChairRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=.4F;}
    @Override public void render(PeopleLightsChair chair,float yaw,float partial,PoseStack p,MultiBufferSource out,int light){
        p.pushPose();p.mulPose(Axis.YP.rotationDegrees(180-yaw));p.translate(-.5,0,-.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(PeopleLightsBlock.of(PeopleLightsBlock.Kind.CHAIR,Direction.NORTH),p,out,light,OverlayTexture.NO_OVERLAY);
        p.popPose();super.render(chair,yaw,partial,p,out,light);
    }
    @Override public ResourceLocation getTextureLocation(PeopleLightsChair chair){return InventoryMenu.BLOCK_ATLAS;}
}
