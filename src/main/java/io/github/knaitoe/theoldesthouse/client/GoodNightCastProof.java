package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor;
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
 * December 8, A Good Night Out: Ruth, the bartender and the guests in their gestures as the game draws them (CastModel.goodNightPose,
 * the chair's seating, GoodNightDead's laying and wounds), each standing on a floor line, from the front three-quarter and from the
 * side. Run with {@code gradle runClient -PgoodNightSmoke}; the pictures are written to build/good-night-smoke.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class GoodNightCastProof extends Screen {
    private static boolean launched;
    private LiteraryRenderers.CastModel model;private int frames;private boolean side;
    public GoodNightCastProof(){super(Component.literal("A Good Night Out: the people"));}
    private record Shot(String title,int phase,int gesture,int seat,float age){}
    private static final Shot[] SHOTS={
        new Shot("Guest at the table (chair)",GoodNightPeople.GUEST0,GoodNightPeople.SIT,7,0),
        new Shot("Ruth at the table (chair)",GoodNightPeople.RUTH,GoodNightPeople.SIT,7,0),
        new Shot("Bartender wiping",GoodNightPeople.BARMAN,GoodNightPeople.WIPE,0,10),
        new Shot("Bartender counting",GoodNightPeople.BARMAN,GoodNightPeople.COUNT,0,10),
        new Shot("Ruth cowering",GoodNightPeople.RUTH,GoodNightPeople.COWER,0,10),
        new Shot("Guest cowering, watching",GoodNightPeople.GUEST1,GoodNightPeople.COWER,0,10),
        new Shot("Bartender cowering, back to the bar",GoodNightPeople.BARMAN,GoodNightPeople.COWER,0,10),new Shot("Guest cowering, folded",GoodNightPeople.GUEST0,GoodNightPeople.COWER,0,10),
        new Shot("Bartender knocked down",GoodNightPeople.BARMAN,GoodNightPeople.SLUMP,0,10),
        new Shot("Bartender crawling",GoodNightPeople.BARMAN,GoodNightPeople.CRAWL,0,10),
        new Shot("Ruth kneeling",GoodNightPeople.RUTH,GoodNightPeople.KNEEL,0,10),
        new Shot("Ruth reaching",GoodNightPeople.RUTH,GoodNightPeople.REACH,0,10),
        new Shot("Ruth, dead",GoodNightPeople.RUTH,GoodNightPeople.FALLEN,0,10),
        new Shot("The bartender, dead",GoodNightPeople.BARMAN,GoodNightPeople.FALLEN,0,10)};
    @Override public void renderBackground(GuiGraphics g,int x,int y,float delta){}
    @Override public void render(GuiGraphics g,int x,int y,float delta){
        var mc=Minecraft.getInstance();if(model==null)model=new LiteraryRenderers.CastModel(mc.getEntityModels().bakeLayer(LiteraryRenderers.CAST));
        g.fill(0,0,width,height,0xFF1A1918);
        g.drawString(font,"A Good Night Out | "+(side?"from the side":"from the front, three-quarter"),10,8,0xFFE6DFCF,false);
        int cols=4,rows=4,cw=(width-20)/cols,ch=(height-30)/rows;
        for(int i=0;i<SHOTS.length;i++){
            var s=SHOTS[i];int left=10+(i%cols)*cw,top=24+(i/cols)*ch;
            g.fill(left,top,left+cw-6,top+ch-6,0xFF2C2926);g.drawString(font,s.title(),left+5,top+5,0xFFE6DFCF,false);
            float scale=Math.min((ch-16)/2.6F,cw/3.2F);int feet=top+ch-22;
            g.fill(left+4,feet,left+cw-10,feet+1,0xFF8A8070);
            if(s.seat()>0){int sy=feet-Math.round(s.seat()/16F*scale);g.fill(left+cw/2-14,sy,left+cw/2+8,sy+1,0xFF6A9AD0);}
            g.flush();
            boolean laid=GoodNightDead.laid(s.phase(),s.gesture());
            var pose=g.pose();pose.pushPose();
            var buffers=mc.renderBuffers().bufferSource();Lighting.setupForEntityInInventory();
            // Entity space (y up) on the floor line, turned, laid as setupRotations lays them, then the model's own space.
            pose.translate(left+cw/2F-3,feet,150);pose.scale(scale,-scale,scale);
            if(laid)pose.mulPose(Axis.XP.rotationDegrees(-55));
            pose.mulPose(Axis.YP.rotationDegrees(side?90:laid?150:205));
            GoodNightDead.lay(pose,s.phase(),s.gesture());
            pose.scale(-1,-1,1);pose.translate(0,-1.501F,0);
            model.goodNightFrame(s.phase(),s.gesture(),s.age(),s.seat());
            var skin=LiteraryRenderers.skin(LiteraryActor.STRANGER,s.phase());
            model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(skin)),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0xFFFFFFFF);
            if(s.gesture()==GoodNightPeople.FALLEN)GoodNightDead.draw(pose,buffers,model,skin,s.phase(),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
            buffers.endBatch();Lighting.setupFor3DItems();pose.popPose();
        }
    }
    @SubscribeEvent public static void launch(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();
        if(Boolean.getBoolean("the_oldest_house.goodNightSmoke")&&!launched&&mc.screen!=null&&mc.getOverlay()==null){launched=true;mc.options.guiScale().set(2);mc.resizeDisplay();mc.setScreen(new GoodNightCastProof());}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e)throws Exception{
        var mc=Minecraft.getInstance();if(!(mc.screen instanceof GoodNightCastProof proof)||++proof.frames<12)return;
        var dir=Path.of("../build/good-night-smoke");Files.createDirectories(dir);
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(dir.resolve(proof.side?"people-side.png":"people-front.png"));}
        if(!proof.side){proof.side=true;proof.frames=0;return;}
        TheOldestHouse.LOGGER.info("GOOD NIGHT PEOPLE WRITTEN");mc.stop();
    }
}
