package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.NightBike;
import io.github.knaitoe.theoldesthouse.labyrinth.RiddenBike;
import io.github.knaitoe.theoldesthouse.network.BikeKeysPayload;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Riding a bike, as the rider sees it (0.4.435 for Borrasca's bikes, 0.4.463 for every bike). Anyone on a bike leans with it, as others
 * see them, and the one pedalling goes down over the bars while the jump key is held. In first person the view tips with the lean and
 * dips with the crouch, both scaled by the reader's distortion setting (Comfort). Under the crosshair a needle shows the lean: upright
 * in the middle, and over at either end. Under it a line fills as the hop is wound up, and on the Rattler a second shows what is left
 * of the card's burst. The jump and sprint keys are sent to the server as they change (BikeKeysPayload).
 *
 * <p>0.4.785, tricks (docs/BIKE_NIGHT_TRICKS_0_4_785.md): the trick key ({@link #TRICK}, R unless rebound) is sent with them. In a
 * wheelie or a stoppie the riders tip with the bike's nose, about the wheel still on the road, and in first person the view tips by
 * half of it, scaled as the lean is. With no hands, the one pedalling has their arms up and out.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class BikeClient {
    private BikeClient(){}
    /** How far the view tips at a lean of one and dips at a full crouch, in degrees, before the comfort setting. */
    static final float ROLL=14,DIP=5;
    /** How far forward a rider wound up for a hop leans, in degrees, and how far down they come, in blocks. */
    static final float CROUCH_TILT=24,CROUCH_DROP=.14F;
    private static final Set<Player> LEANED=Collections.newSetFromMap(new IdentityHashMap<>());
    private static boolean sentJump,sentTurbo,sentTrick,wasPedalling;
    /** 0.4.785: held with the pedals, a wheelie; with the brake, a stoppie; in the air, no hands. */
    public static final KeyMapping TRICK=new KeyMapping("key."+TheOldestHouse.MOD_ID+".bike_trick",KeyConflictContext.IN_GAME,InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_R,CompanionKeyClient.CATEGORY);
    /** How far the view tips with the bike's nose, before the comfort setting; and the arms' angles with no hands, up and out. */
    static final float NOSE_VIEW=.5F,ARMS_UP=-2.7F,ARMS_OUT=.45F;

    static @Nullable RiddenBike riding(){var mc=Minecraft.getInstance();return mc.player!=null&&mc.player.getVehicle() instanceof RiddenBike b?b:null;}

    // The riders lean with the bike, about the line its wheels touch the road (their feet are on the pedals, a little above it).
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void lean(RenderPlayerEvent.Pre e){
        if(!(e.getEntity().getVehicle() instanceof RiddenBike b))return;float partial=e.getPartialTick();float yaw=Mth.rotLerp(partial,b.yRotO,b.getYRot());
        var pose=e.getPoseStack();pose.pushPose();
        // 0.4.447: about the road under the bike, however far above it this rider sits.
        float up=(float)(Mth.lerp(partial,e.getEntity().yo,e.getEntity().getY())-Mth.lerp(partial,b.yo,b.getY()));
        pose.translate(0,-up,0);pose.mulPose(Axis.YP.rotationDegrees(-(yaw+90)));pose.mulPose(Axis.XP.rotationDegrees(b.shownLean(partial)*RiddenBike.LEAN_DEGREES));
        // 0.4.785: in a wheelie they tip back with the bike, about its back wheel's foot; in a stoppie forward, about the front's.
        float nose=b.shownNose(partial);
        if(Math.abs(nose)>.001F){var look=BikeLook.of(b);float px=((nose>0?look.backX():look.frontX())-8)/16F;pose.translate(px,0,0);pose.mulPose(Axis.ZP.rotation(nose));pose.translate(-px,0,0);}
        // 0.4.463: the one pedalling, wound up for a hop, comes down and forward over the bars, about their hips.
        float crouch=b.pedalledBy(e.getEntity())?b.shownCrouch(partial):0;
        if(crouch>.001F){float hips=up+.675F*e.getEntity().getScale();pose.translate(0,hips-CROUCH_DROP*crouch,0);pose.mulPose(Axis.ZP.rotationDegrees(-CROUCH_TILT*crouch));pose.translate(0,-hips,0);}
        pose.mulPose(Axis.YP.rotationDegrees(yaw+90));pose.translate(0,up,0);
        LEANED.add(e.getEntity());
    }
    @SubscribeEvent public static void unlean(RenderPlayerEvent.Post e){if(LEANED.remove(e.getEntity()))e.getPoseStack().popPose();}

    @SubscribeEvent public static void roll(ViewportEvent.ComputeCameraAngles e){
        var b=riding();if(b==null||!Minecraft.getInstance().options.getCameraType().isFirstPerson())return;
        float partial=(float)e.getPartialTick();
        e.setRoll(e.getRoll()+b.shownLean(partial)*ROLL*Comfort.effects());
        if(b.pedalledBy(Minecraft.getInstance().player))e.setPitch(e.getPitch()+b.shownCrouch(partial)*DIP*Comfort.effects());
        // 0.4.785: up with a wheelie, down with a stoppie, by half the bike's nose.
        e.setPitch(e.getPitch()-b.shownNose(partial)*Mth.RAD_TO_DEG*NOSE_VIEW*Comfort.effects());
    }
    /** 0.4.785: with no hands, the one pedalling has their arms up and out, as far as the hands are off the bars. */
    public static void pose(PlayerModel<?> model,LivingEntity entity,float age){
        if(!(entity.getVehicle() instanceof RiddenBike b)||!b.pedalledBy(entity))return;
        float off=b.shownHands(age-(float)Math.floor(age));if(off<.001F)return;
        model.rightArm.xRot=Mth.lerp(off,model.rightArm.xRot,ARMS_UP);model.leftArm.xRot=Mth.lerp(off,model.leftArm.xRot,ARMS_UP);
        model.rightArm.yRot=Mth.lerp(off,model.rightArm.yRot,0);model.leftArm.yRot=Mth.lerp(off,model.leftArm.yRot,0);
        model.rightArm.zRot=Mth.lerp(off,model.rightArm.zRot,ARMS_OUT);model.leftArm.zRot=Mth.lerp(off,model.leftArm.zRot,-ARMS_OUT);
        model.leftSleeve.copyFrom(model.leftArm);model.rightSleeve.copyFrom(model.rightArm);
    }

    /** The keys the game does not send for a rider: jump, sprint and the trick key, to the server whenever one changes while this reader pedals. */
    @SubscribeEvent public static void keys(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();var p=mc.player;var b=riding();
        boolean pedalling=b!=null&&b.pedalledBy(p);
        if(!pedalling){wasPedalling=false;return;}
        boolean open=mc.screen==null;
        boolean jump=open&&p.input!=null&&p.input.jumping,turbo=open&&mc.options.keySprint.isDown(),trick=open&&TRICK.isDown();
        if(!wasPedalling||jump!=sentJump||turbo!=sentTurbo||trick!=sentTrick){PacketDistributor.sendToServer(new BikeKeysPayload(jump,turbo,trick));sentJump=jump;sentTurbo=turbo;sentTrick=trick;}
        wasPedalling=true;
    }

    /** The needle under the crosshair, the hop winding up under it, and the Rattler's card. */
    static void balance(GuiGraphics g,float partial){
        var b=riding();var mc=Minecraft.getInstance();if(b==null||mc.options.hideGui)return;
        boolean pedalling=b.pedalledBy(mc.player);
        draw(g,g.guiWidth()/2,g.guiHeight()/2+22,b.shownLean(partial),pedalling?b.shownCrouch(partial):0,pedalling&&b instanceof NightBike night&&night.make()==NightBike.Make.RATTLER?night.turbo():-1);
    }
    /**
     * The same, at a place on the screen: the needle at {@code lean} (-1 to 1); under it the hop wound up by {@code crouch} (nothing
     * drawn at none); beside it the card, {@code card} of it left, drawn as a card with its pip when it is whole (no card below nothing).
     */
    static void draw(GuiGraphics g,int cx,int y,float lean,float crouch,float card){
        int half=40;
        g.fill(cx-half-1,y-1,cx+half+2,y+4,0x90000000);
        g.fill(cx-half,y,cx-half+8,y+3,0x90A8392C);g.fill(cx+half-7,y,cx+half+1,y+3,0x90A8392C);
        g.fill(cx,y-2,cx+1,y+5,0xB0FFFFFF);
        int x=cx+Math.round(Mth.clamp(lean,-1,1)*half);
        g.fill(x-1,y-3,x+2,y+6,0xFFF2E8D0);
        if(crouch>.01F){int w=Math.round(half*crouch);g.fill(cx-half-1,y+7,cx+half+2,y+10,0x90000000);g.fill(cx-w,y+8,cx+w+1,y+9,crouch>.98F?0xFFF2E8D0:0xC0C9BFA8);}
        if(card>=0){
            int left=cx+half+8,top=y-4,tall=10,wide=7;
            g.fill(left-1,top-1,left+wide+1,top+tall+1,0x90000000);
            int fill=Math.round(tall*Mth.clamp(card,0,1));
            g.fill(left,top+tall-fill,left+wide,top+tall,card>=.999F?0xFFF2ECDD:0xC0D8D2C2);
            if(card>=.999F){g.fill(left+1,top+1,left+2,top+2,0xFFB3261F);g.fill(left+wide-2,top+tall-2,left+wide-1,top+tall-1,0xFFB3261F);}
        }
    }

    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Layers {
        @SubscribeEvent public static void keys(RegisterKeyMappingsEvent e){e.register(TRICK);}
        @SubscribeEvent public static void register(RegisterGuiLayersEvent e){e.registerAboveAll(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"borrasca_bike"),(g,delta)->balance(g,delta.getGameTimeDeltaPartialTick(false)));}
    }
}
