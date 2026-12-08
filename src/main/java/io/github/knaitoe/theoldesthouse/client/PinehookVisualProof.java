package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor;
import io.github.knaitoe.theoldesthouse.labyrinth.Pinehook;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/**
 * 0.4.811, Pinehook on the production renderer: Casey, Jude, Nina and Len in each of their three looks with the painted face over them
 * (PellFaces), one speaking with the mouth wide and one with the eyes shut; and the two films (PinehookFilm), a frame from each of
 * their beats, with the frame their sound cue plays on marked. Run with {@code gradle runClient -PpinehookSmoke}; the picture is
 * written to build/pinehook-smoke.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class PinehookVisualProof extends Screen {
    private static boolean launched;private int frames;
    public PinehookVisualProof(){super(Component.literal("Pinehook: faces and films"));}
    @Override public void renderBackground(GuiGraphics g,int x,int y,float delta){}
    @Override public void render(GuiGraphics g,int x,int y,float delta){
        var mc=Minecraft.getInstance();g.fill(0,0,width,height,0xFF101216);
        g.drawString(font,"Pinehook | the faces (rest, second, third look; speaking; blinking) and the films",8,6,0xFFE6DFCF,false);
        int[] phases={Pinehook.CASEY,Pinehook.JUDE,Pinehook.NINA,Pinehook.LEN};int[] who={PellFaces.CASEY,PellFaces.JUDE,PellFaces.NINA,PellFaces.LEN};
        int cols=5;float cw=width/(float)cols,rowH=(height*.62F-18)/4F;var out=mc.renderBuffers().bufferSource();g.flush();
        for(int r=0;r<4;r++)for(int c=0;c<cols;c++){
            var m=new LiteraryRenderers.CastModel(mc.getEntityModels().bakeLayer(LiteraryRenderers.CAST));m.young=false;
            m.preview(LiteraryActor.STRANGER,phases[r],80);
            int look=c<3?c:0;PellFaces.pinehookPreview(m,who[r],look,c==4,c==3?2:0);
            var p=g.pose();p.pushPose();float scale=rowH*1.7F;
            // The head alone, filling the row.
            p.translate((c+.5F)*cw,26+r*rowH+rowH*.92F-m.head.y/16F*scale,180);p.scale(scale,scale,scale);p.mulPose(Axis.YP.rotationDegrees(180));
            var skin=out.getBuffer(RenderType.entityCutoutNoCull(LiteraryRenderers.skin(LiteraryActor.STRANGER,phases[r])));m.head.render(p,skin,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);m.hat.render(p,skin,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
            PellFaces.draw(m,p,out,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);out.endBatch();p.popPose();
            if(r==0)g.drawCenteredString(font,c<3?PellFaces.LOOKS[who[r]][c]:c==3?"speaking":"blink",(int)((c+.5F)*cw),18,0xFFE6DFCF);
        }
        // The films: eight frames of each, the cue frames outlined.
        int[] shown={0,8,12,18,24,28,36,44};int fy=(int)(height*.64F),fw=(width-16)/8,fh=fw*28/40;
        for(int film=1;film<=2;film++){
            int top=fy+(film-1)*(fh+12);
            g.drawString(font,film==1?"Casey's film":"The rented film",8,top-1,0xFFE6DFCF,false);
            for(int i=0;i<shown.length;i++){
                int f=shown[i],left=8+i*fw;boolean cue=false;for(var q:PinehookFilm.cues(film))if(q.frame()==f)cue=true;
                if(cue)g.fill(left-1,top+9,left+fw-3,top+10+fh+1,0xFFD8A030);
                RenderSystem.enableBlend();
                g.blit(PinehookFilm.PICTURE[film],left,top+10,fw-4,fh,0,f*28,40,28,40,28*PinehookFilm.FRAMES);
            }
        }
    }
    @SubscribeEvent public static void launch(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();
        if(Boolean.getBoolean("the_oldest_house.pinehookSmoke")&&!launched&&mc.screen!=null&&mc.getOverlay()==null){launched=true;mc.options.guiScale().set(2);mc.resizeDisplay();mc.setScreen(new PinehookVisualProof());}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e)throws Exception{
        var mc=Minecraft.getInstance();if(!(mc.screen instanceof PinehookVisualProof proof)||++proof.frames<12)return;
        var dir=Path.of("../build/pinehook-smoke");Files.createDirectories(dir);
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(dir.resolve("pinehook-faces-films.png"));}
        TheOldestHouse.LOGGER.info("PINEHOOK VIEWS WRITTEN");mc.stop();
    }
}
