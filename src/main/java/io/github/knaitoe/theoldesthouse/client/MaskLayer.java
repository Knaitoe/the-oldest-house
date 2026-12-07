package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.PieceItem;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * 0.4.800, the owner's playtest notes ("the Red Death mask, make it wearable"): a reader wearing the Masque's mask has it over their face,
 * for every viewer, as the mask hangs on the wall: the same picture, a little larger than the face and in front of the hat layer. The
 * head slot is the game's own, so every client is sent who wears it.
 */
public final class MaskLayer extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> {
    static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/block/masque/mask.png");
    /** The mask's picture in its texture (the wall model's face), and where it goes in the head's own pixels: over the whole face. */
    static final float U0=3F/16,U1=13F/16,V0=3F/16,V1=13F/16,X0=-4.6F,X1=4.6F,Y0=-8.6F,Y1=.6F,Z=-4.62F;
    public MaskLayer(RenderLayerParent<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> parent){super(parent);}
    @Override public void render(PoseStack pose,MultiBufferSource out,int light,AbstractClientPlayer player,float walk,float amount,float partial,float age,float yaw,float pitch){
        if(player.isInvisible()||!PieceItem.mask(player.getItemBySlot(EquipmentSlot.HEAD)))return;
        var head=getParentModel().head;if(!head.visible)return;
        pose.pushPose();head.translateAndRotate(pose);
        var buffer=out.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));int overlay=LivingEntityRenderer.getOverlayCoords(player,0);var last=pose.last();
        float[][] corners={{X0,Y0,U0,V0},{X0,Y1,U0,V1},{X1,Y1,U1,V1},{X1,Y0,U1,V0}};
        for(var c:corners)buffer.addVertex(last,c[0]/16,c[1]/16,Z/16).setColor(-1).setUv(c[2],c[3]).setOverlay(overlay).setLight(light).setNormal(last,0,0,-1);
        pose.popPose();
    }
    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers e){
            for(var skin:e.getSkins()){EntityRenderer<? extends Player> renderer=e.getSkin(skin);if(renderer instanceof PlayerRenderer player)player.addLayer(new MaskLayer(player));}
        }
    }
}
