package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.network.ArcheryPayload;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): archery on a reader's own screen. While one of the range's bows is drawn the view wanders with it, as the arrow
 * will fly (RangeBowItem#sway), and closes in as it does with any bow. The slate over a target, the bows nobody has and the arrows' feathers are
 * drawn for everyone near.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class ArcheryClient {
    private ArcheryClient(){}
    static final Map<BlockPos,CompoundTag> STATES=new HashMap<>();
    public static void state(ArcheryPayload p){STATES.put(p.target().immutable(),p.info());}
    public static @Nullable CompoundTag state(BlockPos foot){return STATES.get(foot);}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null){STATES.clear();return;}
        STATES.keySet().removeIf(at->at.distSqr(mc.player.blockPosition())>80*80||!ArcheryTargetBlock.is(mc.level.getBlockState(at)));
    }
    /** Which of their own arrows the local player is on, as the server counts them (ArcheryRanges). */
    private static int arrow(ItemStack bow){
        var at=LentThings.home(bow);var info=at==null?null:STATES.get(at);var me=Minecraft.getInstance().player;if(info==null||me==null||info.getInt("Winner")>=0)return 0;
        var shot=info.getIntArray("Shot");for(int i=0;i<2;i++)if(shot.length==2&&info.hasUUID("Who"+i)&&info.getUUID("Who"+i).equals(me.getUUID()))return shot[i];return 0;
    }
    @SubscribeEvent public static void sway(ViewportEvent.ComputeCameraAngles e){
        var p=Minecraft.getInstance().player;if(p==null||!p.isUsingItem()||!(p.getUseItem().getItem() instanceof RangeBowItem))return;
        var s=RangeBowItem.sway(p.getTicksUsingItem()+(float)e.getPartialTick(),p.isShiftKeyDown(),RangeBowItem.phase(p.getUUID(),arrow(p.getUseItem())));
        e.setYaw(e.getYaw()+(float)s[0]);e.setPitch(e.getPitch()+(float)s[1]);
    }
    @SubscribeEvent public static void closer(ComputeFovModifierEvent e){
        var p=e.getPlayer();if(!p.isUsingItem()||!(p.getUseItem().getItem() instanceof RangeBowItem))return;
        float f=Math.min(1,p.getTicksUsingItem()/20F);e.setNewFovModifier(e.getNewFovModifier()*(1-f*f*.15F));
    }

    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Slate implements BlockEntityRenderer<ArcheryTargetBlockEntity> {
        private final Font font;
        public Slate(BlockEntityRendererProvider.Context c){font=c.getFont();}
        @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){
            e.registerBlockEntityRenderer(CampGamesRegistry.TARGET_ENTITY.get(),Slate::new);e.registerEntityRenderer(CampGamesRegistry.ARROW.get(),Arrow::new);
        }
        private static final ModelResourceLocation[] BOWS={standing("red"),standing("blue")};
        private static ModelResourceLocation standing(String color){return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"block/range_bow_"+color));}
        @SubscribeEvent public static void models(ModelEvent.RegisterAdditional e){for(var bow:BOWS)e.register(bow);}
        /** The bows bend as they are drawn, as the game's own does. */
        @SubscribeEvent public static void setup(FMLClientSetupEvent e){
            e.enqueueWork(()->{for(var bow:new RangeBowItem[]{CampGamesRegistry.BOW_RED.get(),CampGamesRegistry.BOW_BLUE.get()}){
                ItemProperties.register(bow,ResourceLocation.withDefaultNamespace("pull"),(s,l,h,seed)->h==null||h.getUseItem()!=s?0:(s.getUseDuration(h)-h.getUseItemRemainingTicks())/20F);
                ItemProperties.register(bow,ResourceLocation.withDefaultNamespace("pulling"),(s,l,h,seed)->h!=null&&h.isUsingItem()&&h.getUseItem()==s?1:0);
            }});
        }
        @Override public void render(ArcheryTargetBlockEntity be,float partial,PoseStack pose,MultiBufferSource out,int light,int overlay){
            var s=be.getBlockState();var l=be.getLevel();if(!ArcheryTargetBlock.is(s)||l==null)return;
            var facing=s.getValue(ArcheryTargetBlock.FACING);var at=be.getBlockPos();var info=STATES.get(at);
            int lit=LevelRenderer.getLightColor(l,at.above().relative(facing));
            pose.pushPose();pose.translate(.5,0,.5);
            // As the archer sees it: x to the right, z toward them.
            pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            for(int i=0;i<2;i++)if(info==null||!info.hasUUID("Who"+i))bow(pose,out,i,lit);
            if(info!=null){
                var total=info.getIntArray("Total");int turn=info.getInt("Turn"),winner=info.contains("Winner")?info.getInt("Winner"):-1;
                for(int i=0;i<2;i++)if(info.hasUUID("Who"+i)){
                    var n=total.length==2?Integer.toString(total[i]):"0";boolean on=winner<0?i==turn:i==winner;float scale=1/42F;
                    pose.pushPose();pose.translate(i==0?-.22:.22,28.6/16,2.05/16);pose.scale(scale,-scale,scale);
                    font.drawInBatch(n,-(font.width(n)-1)/2F,-3.5F,i==0?0xFFF0907C:0xFF9CBCEC,false,pose.last().pose(),out,Font.DisplayMode.POLYGON_OFFSET,0,lit);
                    if(on)font.drawInBatch("_",-2.5F,-1.5F,0xFFE8E4D8,false,pose.last().pose(),out,Font.DisplayMode.POLYGON_OFFSET,0,lit);
                    pose.popPose();
                }
            }
            pose.popPose();
        }
        /** A bow nobody has stands on the ground against its own side of the straw, flat to whoever comes for it, its string toward the straw. */
        private static void bow(PoseStack pose,MultiBufferSource out,int place,int lit){
            pose.pushPose();int side=place==0?-1:1;pose.translate(side*.63,.635,.10);pose.mulPose(Axis.ZP.rotationDegrees(side*7));pose.mulPose(Axis.XP.rotationDegrees(-8));if(place==1)pose.mulPose(Axis.YP.rotationDegrees(180));
            pose.translate(-.5,-.5,-.5);var mc=Minecraft.getInstance();
            mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(),out.getBuffer(Sheets.cutoutBlockSheet()),null,mc.getModelManager().getModel(BOWS[place]),1,1,1,lit,OverlayTexture.NO_OVERLAY,ModelData.EMPTY,null);
            pose.popPose();
        }
        @Override public AABB getRenderBoundingBox(ArcheryTargetBlockEntity be){return be.renderBox();}
    }
    /** An arrow of the range, its archer's color on the feathers. */
    public static final class Arrow extends ArrowRenderer<RangeArrow> {
        private static final ResourceLocation RED=art("red"),BLUE=art("blue");
        private static ResourceLocation art(String color){return ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/camp_games/arrow_"+color+".png");}
        public Arrow(EntityRendererProvider.Context c){super(c);}
        @Override public ResourceLocation getTextureLocation(RangeArrow a){return a.place()==0?RED:BLUE;}
    }
}
