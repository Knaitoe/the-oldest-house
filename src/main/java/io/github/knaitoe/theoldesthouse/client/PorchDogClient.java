package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Quaternionf;

/**
 * 0.4.769: the porch dog brings its ball back in its mouth (labyrinth.HouseReadPorch). The game's own wolves never hold anything, so
 * whatever a wolf holds is drawn under its muzzle, turning with its head.
 */
public final class PorchDogClient {
    private PorchDogClient(){}

    static final class Ball extends RenderLayer<Wolf,WolfModel<Wolf>> {
        private final ItemInHandRenderer items;
        Ball(RenderLayerParent<Wolf,WolfModel<Wolf>> parent,ItemInHandRenderer items){super(parent);this.items=items;}
        @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,Wolf wolf,float limbSwing,float limbAmount,float partial,float age,float headYaw,float headPitch){
            var ball=wolf.getMainHandItem();if(ball.isEmpty())return;
            pose.pushPose();
            // WolfModel: the head turns about (-1, 13.5, -7) in the model's pixels; the muzzle is a 3 by 3 by 4 box in front of it, its
            // middle one pixel over and its underside three down. The ball sits in under the front of it.
            pose.translate(-1/16F,13.5F/16F,-7/16F);
            pose.mulPose(new Quaternionf().rotationZYX(0,headYaw*Mth.DEG_TO_RAD,headPitch*Mth.DEG_TO_RAD));
            pose.translate(1/16F,4/16F,-3.6F/16F);
            pose.scale(.8F,.8F,.8F);
            items.renderItem(wolf,ball,ItemDisplayContext.NONE,false,pose,buffers,light);
            pose.popPose();
        }
    }

    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Registration {
        private Registration(){}
        @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers e){
            if(e.getRenderer(EntityType.WOLF) instanceof WolfRenderer wolf)wolf.addLayer(new Ball(wolf,e.getContext().getItemInHandRenderer()));
        }
    }
}
