package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.VacantBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.VacantPiece;
import io.github.knaitoe.theoldesthouse.labyrinth.VacantRegistry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * 0.4.811: a piece of the tenant's furniture while someone has hold of it, drawn as the block it is, at its own size: the wardrobe both
 * its halves, the bed its head and its foot. It turns about its middle as it is pulled round.
 */
public final class VacantPieceRenderer extends EntityRenderer<VacantPiece> {
    private final BlockRenderDispatcher blocks;
    public VacantPieceRenderer(EntityRendererProvider.Context c){super(c);blocks=c.getBlockRenderDispatcher();shadowRadius=.5F;}
    @Override public void render(VacantPiece e,float yaw,float partial,PoseStack pose,MultiBufferSource out,int light){
        var kind=e.kind();var facing=e.facing();
        pose.pushPose();
        // Turned from how it stood to how it is held now; its own frame is the one it stood in.
        float turned=Mth.rotLerp(partial,e.yRotO,e.getYRot())-facing.toYRot();
        pose.mulPose(Axis.YP.rotationDegrees(-turned));
        switch(kind){
            case BED->{
                var n=facing.getNormal();pose.translate(-.5-n.getX()*.5,0,-.5-n.getZ()*.5);
                blocks.renderSingleBlock(VacantBlock.of(kind,facing,0),pose,out,light,OverlayTexture.NO_OVERLAY);
                pose.translate(n.getX(),0,n.getZ());blocks.renderSingleBlock(VacantBlock.of(kind,facing,1),pose,out,light,OverlayTexture.NO_OVERLAY);
            }
            case WARDROBE->{
                pose.translate(-.5,0,-.5);
                blocks.renderSingleBlock(VacantBlock.of(kind,facing,0),pose,out,light,OverlayTexture.NO_OVERLAY);
                pose.translate(0,1,0);blocks.renderSingleBlock(VacantBlock.of(kind,facing,1),pose,out,light,OverlayTexture.NO_OVERLAY);
            }
            default->{pose.translate(-.5,0,-.5);blocks.renderSingleBlock(VacantBlock.of(kind,facing),pose,out,light,OverlayTexture.NO_OVERLAY);}
        }
        pose.popPose();
        super.render(e,yaw,partial,pose,out,light);
    }
    @Override public ResourceLocation getTextureLocation(VacantPiece e){return InventoryMenu.BLOCK_ATLAS;}

    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(VacantRegistry.PIECE_ENTITY.get(),VacantPieceRenderer::new);}
    }
}
