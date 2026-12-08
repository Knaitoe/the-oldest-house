package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.DanielEntity;
import java.nio.file.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/**
 * 0.4.810, A Good Night Out: Daniel as the game draws him (DanielModel, its skin and its poses), on the production renderer. The man,
 * the change at six points as his skin tears away in strips and the beast comes out of it, the beast wearing the man's face, flinging it
 * and swallowing it, and rid of it, and the face where it landed, each from the front and three-quarter and from the side; and close:
 * the strips tearing, the face riding out onto the muzzle, the beast wearing it and swallowing it; and what he does after (ACTS). Run with {@code gradle runClient -PdanielSmoke}; the pictures are written to build/daniel-smoke.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class DanielVisualProof extends Screen {
    private static boolean launched;
    private DanielModel model;private int frames;private boolean side,close,acts,shirt,moving;
    public DanielVisualProof(){super(Component.literal("A Good Night Out: Daniel"));}
    private record Shot(String title,int form,int act,float change,boolean jacket,float walk,boolean masked,float t){}
    private static final Shot[] SHOTS={
        new Shot("The man, in his jacket",DanielEntity.HUMAN,DanielEntity.IDLE,0,true,0,true,12),
        new Shot("The change: the elbow goes",DanielEntity.CHANGING,DanielEntity.CHANGE,.19F,false,0,true,12),
        new Shot("The shoulder; strips tear",DanielEntity.CHANGING,DanielEntity.CHANGE,.33F,false,0,true,12),
        new Shot("The spine; they peel",DanielEntity.CHANGING,DanielEntity.CHANGE,.44F,false,0,true,12),
        new Shot("The neck",DanielEntity.CHANGING,DanielEntity.CHANGE,.56F,false,0,true,12),
        new Shot("The face rides out",DanielEntity.CHANGING,DanielEntity.CHANGE,.68F,false,0,true,12),
        new Shot("Nearly done",DanielEntity.CHANGING,DanielEntity.CHANGE,.8F,false,0,true,12),
        new Shot("The beast, his face on it",DanielEntity.BEAST,DanielEntity.STAND,1,false,0,true,12),
        new Shot("Flinging it: the wind-up",DanielEntity.BEAST,DanielEntity.UNMASK_SLING,1,false,0,true,7),
        new Shot("Swallowing it",DanielEntity.BEAST,DanielEntity.UNMASK_SWALLOW,1,false,0,true,12),
        new Shot("The beast, rid of it",DanielEntity.BEAST,DanielEntity.STAND,1,false,0,false,12),
        new Shot("Where the face landed",-1,0,0,false,0,false,0)};
    /** After the change and through the hunt: his first breath hard and then easy, his hands, the man's dance and his, his surprise at
     *  what he broke, his hand out to Ruth and looked at after, knowing someone, the whimper, and the run into the woods. */
    private static final Shot[] ACTS={
        new Shot("First breath: dragged in",DanielEntity.BEAST,DanielEntity.BREATHE,1,false,0,false,9),
        new Shot("First breath: for the pleasure",DanielEntity.BEAST,DanielEntity.BREATHE,1,false,0,false,48),
        new Shot("His hands, fingers curling",DanielEntity.BEAST,DanielEntity.EXAMINE,1,false,0,false,20),
        new Shot("The man's dance",DanielEntity.HUMAN,DanielEntity.DANCE,0,true,0,true,10),
        new Shot("His dance, on the same count",DanielEntity.BEAST,DanielEntity.DANCE_STEP,1,false,0,false,10),
        new Shot("Surprised at his strength",DanielEntity.BEAST,DanielEntity.STRENGTH,1,false,0,false,14),
        new Shot("His hand out to Ruth",DanielEntity.BEAST,DanielEntity.REACH,1,false,0,false,36),
        new Shot("Looking at his hand",DanielEntity.BEAST,DanielEntity.DISTRESS,1,false,0,false,20),
        new Shot("Knowing someone",DanielEntity.BEAST,DanielEntity.RECOGNIZE,1,false,0,false,30),
        new Shot("The whimper",DanielEntity.BEAST,DanielEntity.WHIMPER,1,false,0,false,20),
        new Shot("Into the woods",DanielEntity.BEAST,DanielEntity.RUN,1,false,0,false,6),
        new Shot("Charging",DanielEntity.BEAST,DanielEntity.CHARGE_RUN,1,false,0,false,6)};
    /** The beast on the move (the owner: "he should be fast, agile. he should stalk and pounce, jump around"): walking and loping, the
     *  stalk, gathered to pounce, in the air going up and coming down, the hop aside, the lunge, set to charge. Off the floor where
     *  {@link #AIR} says, rising or falling by {@link #RISE}. */
    private static final Shot[] MOVING={
        new Shot("Walking",DanielEntity.BEAST,DanielEntity.PROWL,1,false,.45F,false,20),
        new Shot("Running",DanielEntity.BEAST,DanielEntity.PROWL,1,false,1,false,20),
        new Shot("The stalk",DanielEntity.BEAST,DanielEntity.STALK,1,false,.5F,false,20),
        new Shot("Loping, on all fours",DanielEntity.BEAST,DanielEntity.LOPE,1,false,1,false,20),
        new Shot("Gathered to pounce",DanielEntity.BEAST,DanielEntity.POUNCE,1,false,0,false,5),
        new Shot("The pounce: going up",DanielEntity.BEAST,DanielEntity.POUNCE,1,false,0,false,9),
        new Shot("The pounce: coming down",DanielEntity.BEAST,DanielEntity.POUNCE,1,false,0,false,14),
        new Shot("A hop aside",DanielEntity.BEAST,DanielEntity.HOP,1,false,0,false,3),
        new Shot("The lunge",DanielEntity.BEAST,DanielEntity.LUNGE,1,false,0,false,4),
        new Shot("Set to charge",DanielEntity.BEAST,DanielEntity.WINDUP,1,false,0,false,10),
        new Shot("Charging",DanielEntity.BEAST,DanielEntity.CHARGE_RUN,1,false,1,false,6),
        new Shot("Standing",DanielEntity.BEAST,DanielEntity.STAND,1,false,0,false,30)};
    private static final float[] AIR={0,0,0,0,0,1,1,1,0,0,0,0},RISE={0,0,0,0,0,.35F,-.4F,.1F,0,0,0,0};
    /** The man with his jacket off over his chair, through the turn: still, hot, catching the glass, his back, the twitches, walking, the first of the change. */
    private static final Shot[] SHIRT={
        new Shot("In his shirt",DanielEntity.HUMAN,DanielEntity.IDLE,0,false,0,true,12),
        new Shot("Hot, at his chair",DanielEntity.HUMAN,DanielEntity.SWEAT,0,false,0,true,12),
        new Shot("The glass caught",DanielEntity.HUMAN,DanielEntity.CATCH,0,false,0,true,8),
        new Shot("Twitching",DanielEntity.HUMAN,DanielEntity.IDLE,.08F,false,0,true,30),
        new Shot("His back",DanielEntity.HUMAN,DanielEntity.BACK,.08F,false,0,true,20),
        new Shot("Walking, twitching",DanielEntity.HUMAN,DanielEntity.IDLE,.08F,false,.8F,true,20),
        new Shot("Dancing in his shirt",DanielEntity.HUMAN,DanielEntity.DANCE,0,false,0,true,10),
        new Shot("With Ruth",DanielEntity.HUMAN,DanielEntity.PARTNER,0,false,0,true,10),
        new Shot("The change begins, .08",DanielEntity.CHANGING,DanielEntity.CHANGE,.08F,false,.6F,true,12),
        new Shot("The change, .14",DanielEntity.CHANGING,DanielEntity.CHANGE,.14F,false,0,true,12),
        new Shot("The change, .24",DanielEntity.CHANGING,DanielEntity.CHANGE,.24F,false,0,true,12),
        new Shot("Braced",DanielEntity.HUMAN,DanielEntity.BRACE,.08F,false,0,true,12)};
    @Override public void renderBackground(GuiGraphics g,int x,int y,float delta){}
    @Override public void render(GuiGraphics g,int x,int y,float delta){
        var mc=Minecraft.getInstance();if(model==null)model=new DanielModel(mc.getEntityModels().bakeLayer(DanielModel.LAYER));
        g.fill(0,0,width,height,0xFF1A1918);
        if(close){close(g,mc);return;}
        var shots=moving?MOVING:shirt?SHIRT:acts?ACTS:SHOTS;
        g.drawString(font,"Daniel | "+(moving?"on the move":shirt?"in his shirt":acts?"what he does":side?"from the side":"from the front, three-quarter"),10,8,0xFFE6DFCF,false);
        int cols=4,rows=3,cw=(width-20)/cols,ch=(height-30)/rows;
        for(int i=0;i<shots.length;i++){
            var s=shots[i];int left=10+(i%cols)*cw,top=24+(i/cols)*ch;
            g.fill(left,top,left+cw-6,top+ch-6,0xFF2C2926);g.drawString(font,s.title(),left+5,top+5,0xFFE6DFCF,false);g.flush();
            float scale=Math.min((ch-16)/3.6F,cw/2.4F);float feet=top+ch-14;
            var pose=g.pose();pose.pushPose();
            var buffers=mc.renderBuffers().bufferSource();Lighting.setupForEntityInInventory();
            if(s.form()<0){
                // The face as GoodNightClientEvents draws it where it stuck: flat on a wall, in its blood.
                pose.translate(left+cw/2F-3,top+ch/2F+4,150);pose.scale(scale*1.6F,scale*1.6F,scale*1.6F);pose.mulPose(Axis.ZP.rotationDegrees(180));pose.mulPose(Axis.YP.rotationDegrees(side?205:180));
                GoodNightClientEvents.FaceRenderer.draw(pose,buffers,model,LightTexture.FULL_BRIGHT,io.github.knaitoe.theoldesthouse.labyrinth.DanielFace.FACE,true,3);
            }else{
                pose.translate(left+cw/2F-3,feet-1.501F*scale,150);pose.scale(scale,scale,scale);
                pose.mulPose(Axis.YP.rotationDegrees(side&&!shirt?(moving?255:270):205));
                float age=40;model.airborne(moving?AIR[i]:0,moving?RISE[i]:0);model.pose(s.form(),s.act(),s.t(),s.change(),s.jacket(),false,s.masked(),age*.9F,s.walk(),age,0,0);
                model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(DanielModel.SKIN)),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0xFFFFFFFF);
            }
            buffers.endBatch();Lighting.setupFor3DItems();pose.popPose();
        }
    }
    /** Close: the strips tearing, the face riding out onto the muzzle, the beast wearing it, and the face going down his throat. */
    private void close(GuiGraphics g,Minecraft mc){
        g.drawString(font,"Daniel | close",10,8,0xFFE6DFCF,false);
        String[] names={"strips tearing, .4","the face riding out, .72","wearing his face","flinging it","swallowing it"};
        int[] forms={DanielEntity.CHANGING,DanielEntity.CHANGING,DanielEntity.BEAST,DanielEntity.BEAST,DanielEntity.BEAST},
            acts={DanielEntity.CHANGE,DanielEntity.CHANGE,DanielEntity.STAND,DanielEntity.UNMASK_SLING,DanielEntity.UNMASK_SWALLOW};
        float[] change={.4F,.72F,1,1,1},turns={200,215,215,215,240},ts={12,12,12,8,12};
        int n=names.length,cols=3,cw=(width-20)/cols,ch=(height-30)/2;
        for(int i=0;i<n;i++){
            int left=10+(i%cols)*cw,top=24+(i/cols)*ch;
            g.fill(left,top,left+cw-6,top+ch-6,0xFF2C2926);g.drawString(font,names[i],left+5,top+5,0xFFE6DFCF,false);g.flush();
            g.enableScissor(left,top,left+cw-6,top+ch-6);
            model.airborne(0,0);model.pose(forms[i],acts[i],ts[i],change[i],false,false,true,0,0,40,0,0);var at=model.headAt();
            float scale=Math.min(cw,ch)*.75F;var pose=g.pose();pose.pushPose();pose.translate(left+cw/2F-3,top+ch*.55F,150);pose.scale(scale,scale,scale);
            pose.mulPose(Axis.YP.rotationDegrees(turns[i]));pose.translate(-at.x,-at.y,-at.z);
            Lighting.setupForEntityInInventory();
            var buffers=mc.renderBuffers().bufferSource();
            model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(DanielModel.SKIN)),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0xFFFFFFFF);
            buffers.endBatch();Lighting.setupFor3DItems();pose.popPose();g.disableScissor();
        }
        // The face where it landed on the floor, seen from above and to one side.
        int left=10+2*cw,top=24+ch;
        g.fill(left,top,left+cw-6,top+ch-6,0xFF2C2926);g.drawString(font,"where it landed",left+5,top+5,0xFFE6DFCF,false);g.flush();
        var pose=g.pose();pose.pushPose();pose.translate(left+cw/2F-3,top+ch*.55F,150);float scale=Math.min(cw,ch)*.9F;pose.scale(scale,scale,scale);
        pose.mulPose(Axis.XP.rotationDegrees(-55));pose.mulPose(Axis.ZP.rotationDegrees(180));GoodNightClientEvents.FaceRenderer.lay(pose,net.minecraft.core.Direction.UP,30);
        var buffers=mc.renderBuffers().bufferSource();Lighting.setupForEntityInInventory();
        GoodNightClientEvents.FaceRenderer.draw(pose,buffers,model,LightTexture.FULL_BRIGHT,io.github.knaitoe.theoldesthouse.labyrinth.DanielFace.FACE,true,1);
        buffers.endBatch();Lighting.setupFor3DItems();pose.popPose();
    }
    @SubscribeEvent public static void launch(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();
        if(Boolean.getBoolean("the_oldest_house.danielSmoke")&&!launched&&mc.screen!=null&&mc.getOverlay()==null){launched=true;mc.options.guiScale().set(2);mc.resizeDisplay();mc.setScreen(new DanielVisualProof());}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e)throws Exception{
        var mc=Minecraft.getInstance();if(!(mc.screen instanceof DanielVisualProof proof)||++proof.frames<12)return;
        var dir=Path.of("../build/daniel-smoke");Files.createDirectories(dir);
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(dir.resolve(proof.moving?"daniel-moving.png":proof.shirt?"daniel-shirt.png":proof.acts?"daniel-acts.png":proof.close?"daniel-close.png":proof.side?"daniel-side.png":"daniel-front.png"));}
        if(!proof.side){proof.side=true;proof.frames=0;return;}
        if(!proof.close&&!proof.acts){proof.close=true;proof.frames=0;return;}
        if(!proof.acts){proof.close=false;proof.acts=true;proof.frames=0;return;}
        if(!proof.shirt){proof.shirt=true;proof.frames=0;return;}
        if(!proof.moving){proof.shirt=false;proof.moving=true;proof.frames=0;return;}
        TheOldestHouse.LOGGER.info("DANIEL VIEWS WRITTEN");mc.stop();
    }
}
