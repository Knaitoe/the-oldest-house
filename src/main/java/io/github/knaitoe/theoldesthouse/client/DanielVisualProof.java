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
 * the change at six points as his body gives way and the beast tears out of it, and the beast standing, each from the front and
 * three-quarter and from the side, and close: the hands and the face mid-change. Run with {@code gradle runClient -PdanielSmoke}; the pictures are written to build/daniel-smoke.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class DanielVisualProof extends Screen {
    private static boolean launched;
    private DanielModel model;private int frames;private boolean side,close;
    public DanielVisualProof(){super(Component.literal("A Good Night Out: Daniel"));}
    private record Shot(String title,int form,int act,float change,boolean jacket,float walk){}
    private static final Shot[] SHOTS={
        new Shot("The man, in his jacket",DanielEntity.HUMAN,DanielEntity.IDLE,0,true,0),
        new Shot("The change: the elbow goes",DanielEntity.CHANGING,DanielEntity.CHANGE,.19F,false,0),
        new Shot("The shoulder, the shirt",DanielEntity.CHANGING,DanielEntity.CHANGE,.33F,false,0),
        new Shot("The spine; the mouth",DanielEntity.CHANGING,DanielEntity.CHANGE,.44F,false,0),
        new Shot("The neck",DanielEntity.CHANGING,DanielEntity.CHANGE,.56F,false,0),
        new Shot("Torn through",DanielEntity.CHANGING,DanielEntity.CHANGE,.68F,false,0),
        new Shot("Nearly done",DanielEntity.CHANGING,DanielEntity.CHANGE,.8F,false,0),
        new Shot("The beast, standing",DanielEntity.BEAST,DanielEntity.STAND,1,false,0)};
    @Override public void renderBackground(GuiGraphics g,int x,int y,float delta){}
    @Override public void render(GuiGraphics g,int x,int y,float delta){
        var mc=Minecraft.getInstance();if(model==null)model=new DanielModel(mc.getEntityModels().bakeLayer(DanielModel.LAYER));
        g.fill(0,0,width,height,0xFF1A1918);
        if(close){hands(g,mc);return;}
        g.drawString(font,"Daniel | "+(side?"from the side":"from the front, three-quarter"),10,8,0xFFE6DFCF,false);
        int cols=4,rows=2,cw=(width-20)/cols,ch=(height-30)/rows;
        for(int i=0;i<SHOTS.length;i++){
            var s=SHOTS[i];int left=10+(i%cols)*cw,top=24+(i/cols)*ch;
            g.fill(left,top,left+cw-6,top+ch-6,0xFF2C2926);g.drawString(font,s.title(),left+5,top+5,0xFFE6DFCF,false);g.flush();
            float scale=Math.min((ch-16)/3.6F,cw/2.4F);float feet=top+ch-14;
            var pose=g.pose();pose.pushPose();pose.translate(left+cw/2F-3,feet-1.501F*scale,150);pose.scale(scale,scale,scale);
            pose.mulPose(Axis.YP.rotationDegrees(side?270:205));
            // The act's age: far enough in that a windup is drawn back and a charge is mid-stride.
            float age=40;model.pose(s.form(),s.act(),12,s.change(),s.jacket(),false,age*.9F,s.walk(),age,0,0);
            Lighting.setupForEntityInInventory();
            var buffers=mc.renderBuffers().bufferSource();
            model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(DanielModel.SKIN)),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0xFFFFFFFF);
            buffers.endBatch();Lighting.setupFor3DItems();pose.popPose();
        }
    }
    /** Close: the beast's hands, then his face partway through the change, twice, where every box can be seen. */
    private void hands(GuiGraphics g,Minecraft mc){
        g.drawString(font,"Daniel | close",10,8,0xFFE6DFCF,false);
        String[] names={"the hands","the change, half through: the face","the change, .6: the skull"};
        float[] change={1,.5F,.6F},turns={205,200,200};
        int cw=(width-20)/3,ch=height-30;
        for(int i=0;i<3;i++){
            int left=10+i*cw,top=24;
            g.fill(left,top,left+cw-6,top+ch-6,0xFF2C2926);g.drawString(font,names[i],left+5,top+5,0xFFE6DFCF,false);g.flush();
            g.enableScissor(left,top,left+cw-6,top+ch-6);
            boolean face=i>0;float scale=face?ch/1.3F:ch/2.1F,feet=face?top+ch*.45F+1.75F*scale:top+ch-8;
            var pose=g.pose();pose.pushPose();pose.translate(left+cw/2F-3,feet-1.501F*scale,150);pose.scale(scale,scale,scale);
            pose.mulPose(Axis.YP.rotationDegrees(turns[i]));
            if(face)model.pose(DanielEntity.CHANGING,DanielEntity.CHANGE,12,change[i],false,false,0,0,40,0,0);
            else model.pose(DanielEntity.BEAST,DanielEntity.STAND,12,1,false,false,36,0,40,0,0);
            Lighting.setupForEntityInInventory();
            var buffers=mc.renderBuffers().bufferSource();
            model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(DanielModel.SKIN)),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0xFFFFFFFF);
            buffers.endBatch();Lighting.setupFor3DItems();pose.popPose();g.disableScissor();
        }
    }
    @SubscribeEvent public static void launch(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();
        if(Boolean.getBoolean("the_oldest_house.danielSmoke")&&!launched&&mc.screen!=null&&mc.getOverlay()==null){launched=true;mc.options.guiScale().set(2);mc.resizeDisplay();mc.setScreen(new DanielVisualProof());}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e)throws Exception{
        var mc=Minecraft.getInstance();if(!(mc.screen instanceof DanielVisualProof proof)||++proof.frames<12)return;
        var dir=Path.of("../build/daniel-smoke");Files.createDirectories(dir);
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(dir.resolve(proof.close?"daniel-close.png":proof.side?"daniel-side.png":"daniel-front.png"));}
        if(!proof.side){proof.side=true;proof.frames=0;return;}
        if(!proof.close){proof.close=true;proof.frames=0;return;}
        TheOldestHouse.LOGGER.info("DANIEL VIEWS WRITTEN");mc.stop();
    }
}
