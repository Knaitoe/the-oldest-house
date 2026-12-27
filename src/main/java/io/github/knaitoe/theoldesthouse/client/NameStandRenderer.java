package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.BoardRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.NameStandEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * 0.4.843: the raised letters on the stand in the foyer of Peabody &amp; Sons, on the south face of its board (tools/draw_hotel_props.py draws the
 * board, twelve pixels by sixteen from a height of eleven). They have gone dull; somebody has polished the name and nothing else.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class NameStandRenderer implements BlockEntityRenderer<NameStandEntity> {
    private static final int DULL=0xFFA8966A,POLISHED=0xFFFFE9AE;
    private record Line(String words,int down,int ink){}
    /** Six letter pixels to a pixel of the board, which leaves 72 across and 96 down; the rule stands from 42 to 48. */
    private static final Line[] LINES={new Line("Peabody",6,DULL),new Line("& Sons",17,DULL),new Line("Funeral Home",29,DULL),new Line("Visitation for",56,DULL),new Line("Mr. Harrigan",71,POLISHED)};
    private final Font font;
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerBlockEntityRenderer(BoardRegistry.NAME_STAND.get(),NameStandRenderer::new);}
    public NameStandRenderer(BlockEntityRendererProvider.Context c){font=c.getFont();}
    @Override public void render(NameStandEntity e,float partial,PoseStack p,MultiBufferSource buffers,int light,int overlay){
        p.pushPose();p.translate(.5,27/16D,8/16D+.004);p.scale(1/96F,-1/96F,1/96F);
        for(var line:LINES)font.drawInBatch(line.words,-font.width(line.words)/2F,line.down,line.ink,false,p.last().pose(),buffers,Font.DisplayMode.POLYGON_OFFSET,0,light);
        p.popPose();
    }
    /** The board stands in the upper half of the piece and the block above it. */
    @Override public AABB getRenderBoundingBox(NameStandEntity e){return new AABB(e.getBlockPos()).expandTowards(0,1,0);}
}
