package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/**
 * The actual canoe stroke drives both native skin hands and the rider's third-person reach. 0.4.560: each bench its own hands, out
 * along the culvert's open troughs as well as under its roof, and the back bench's keys push too (the canoe is steered from the front).
 * <p>0.4.830: the reader's own hands are held in the world (CanoeHands) and drawn as the dance's and Tether's are (DanceClient.drawArm):
 * before, they were fixed on the screen, the pushing one flung up into its corner upside down, cut off at the elbow.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class CanoePushClient {
    private CanoePushClient(){}
    private static float reach(LakeHouseCanoe canoe,Entity rider,float partial){return canoe.pushSide(rider)==0?0:Mth.sin(Mth.clamp(canoe.pushAge(rider,partial)/LakeHouseCanoe.STROKE_TICKS,0,1)*Mth.PI);}
    public static void pose(PlayerModel<?> model,LivingEntity entity,float age){
        if(!(entity.getVehicle() instanceof LakeHouseCanoe canoe)||!canoe.pushable())return;
        float w=reach(canoe,entity,age-entity.tickCount);int side=canoe.pushSide(entity);
        model.leftArm.xRot=model.rightArm.xRot=-.35F;model.leftArm.zRot=-.18F;model.rightArm.zRot=.18F;
        var arm=side<0?model.leftArm:model.rightArm;arm.xRot-=w;arm.zRot+=side*w*.7F;model.body.zRot-=side*w*.07F;
        model.leftSleeve.copyFrom(model.leftArm);model.rightSleeve.copyFrom(model.rightArm);
    }
    private static final CanoeHands HANDS=new CanoeHands();
    /** How far each wall was from the reader's eye at the last tick, left and right. */
    private static final double[] WALLS={1,1};
    @SubscribeEvent public static void hands(net.neoforged.neoforge.client.event.ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();if(mc.player!=null&&mc.isPaused())return;
        if(mc.player==null||!(mc.player.getVehicle() instanceof LakeHouseCanoe canoe)||!canoe.pushable()){HANDS.rest();return;}
        var eye=mc.player.getEyePosition();WALLS[0]=canoe.wallDistance(eye,-1);WALLS[1]=canoe.wallDistance(eye,1);
        HANDS.tick(eye.dot(canoe.forward()),WALLS[0],WALLS[1],canoe.pushSide(mc.player),canoe.pushBack(mc.player),(int)canoe.pushAge(mc.player,0));
    }
    /** Where each arm comes from, from the eye: the shoulder, out to its side and down; and how long an arm may be drawn, in its own lengths. */
    private static final double SHOULDER_OUT=.32,SHOULDER_UP=-.34,STRETCH=2;
    /** Both bare hands, each where it is on its wall or on its way back to it, the arm running back to the shoulder and out of the view. */
    @SubscribeEvent public static void hand(RenderHandEvent e){
        var mc=Minecraft.getInstance();if(mc.player==null||!(mc.player.getVehicle() instanceof LakeHouseCanoe canoe)||!canoe.pushable())return;
        e.setCanceled(true);if(e.getHand()!=InteractionHand.MAIN_HAND)return;
        if(!(mc.getEntityRenderDispatcher().getRenderer(mc.player) instanceof PlayerRenderer renderer))return;
        var p=mc.player;var camera=mc.gameRenderer.getMainCamera();double size=p.getScale(),tan=DanceClient.viewTan(),aspect=DanceClient.aspect();
        double yr=Math.toRadians(camera.getYRot()),sy=Math.sin(yr),cy=Math.cos(yr),pr=Math.toRadians(camera.getXRot()),sp=Math.sin(pr),cp=Math.cos(pr);
        var along=canoe.forward();var across=canoe.right();var missing=BodyLoss.missing(p);
        for(int side:new int[]{-1,1}){
            if(missing==(side<0?HumanoidArm.LEFT:HumanoidArm.RIGHT))continue;
            var at=HANDS.at(side,e.getPartialTick());double flat=CanoeHands.flat(at[1],WALLS[side<0?0:1]);
            var hand=TetherClient.view(along.x*at[0]+across.x*side*at[1],at[2],along.z*at[0]+across.z*side*at[1],sy,cy,sp,cp);
            // The palm to the wall as it closes on it; coming forward, turned ahead and down.
            double out=side*flat,on=.8*(1-flat);var palm=TetherClient.view(along.x*on+across.x*out,-.6*(1-flat),along.z*on+across.z*out,sy,cy,sp,cp);
            var shoulder=TetherClient.view(across.x*side*SHOULDER_OUT*size,SHOULDER_UP*size,across.z*side*SHOULDER_OUT*size,sy,cy,sp,cp);
            DanceClient.drawArm(e,renderer,p,side,DanceClient.Reach.toward(side,hand[0],hand[1],hand[2],palm[0],palm[1],palm[2],shoulder[0],shoulder[1],shoulder[2],cp,sp,size,tan,aspect,STRETCH,false));
        }
    }
    /** 0.4.560: the back bench pushes with its own keys; the front bench's are read by the canoe itself, where it is steered. */
    @SubscribeEvent public static void backSeat(net.neoforged.neoforge.client.event.ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.isPaused()||!(mc.player.getVehicle() instanceof LakeHouseCanoe canoe)||canoe.seat(mc.player)!=1)return;
        var input=mc.player.input;canoe.backSeat(mc.player,input.left,input.right,input.up,input.down);
    }
}
