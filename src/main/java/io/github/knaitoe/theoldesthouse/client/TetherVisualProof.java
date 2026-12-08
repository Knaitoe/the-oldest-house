package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/**
 * 0.4.780, the suit at the end of Tether's second line as the game draws it (TetherSuitRenderer), on the production renderer, with
 * the running player as its wearer: from the front while it comes in (the visor clear), from the front at arm's length (the visor
 * showing the hallway), from the side, from behind, and the visor close. Run with {@code gradle runClient -PtetherSmoke}; the picture
 * is written to build/tether-smoke.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class TetherVisualProof extends Screen {
    private static boolean launched;private int frames;
    public TetherVisualProof(){super(Component.literal("Tether: the suit"));}
    @Override public void renderBackground(GuiGraphics g,int x,int y,float delta){}
    @Override public void render(GuiGraphics g,int x,int y,float delta){
        var mc=Minecraft.getInstance();g.fill(0,0,width,height,0xFF101216);
        g.drawString(font,"The suit on the second line | the running player as its wearer",10,10,0xFFE6DFCF,false);
        String[] titles={"Coming in: clear glass","At arm's length","From the side","From behind","The visor, close","The line"};
        int cells=titles.length,cw=(width-20)/cells;
        for(int i=0;i<cells;i++){
            int left=10+i*cw;g.fill(left,26,left+cw-8,height-14,0xFF1C2028);g.drawString(font,titles[i],left+5,32,0xFFE6DFCF,false);
            g.flush();var pose=g.pose();pose.pushPose();
            if(i==5){
                // The reader's line as it is drawn on the hull: from the harness ring, sagging, to the rail.
                pose.translate(left+cw/2F-4,height/2F,120);float k=cw*.4F;pose.scale(k,-k,k);pose.mulPose(Axis.YP.rotationDegrees(25));
                var buffers=mc.renderBuffers().bufferSource();var type=net.minecraft.client.renderer.RenderType.entityCutoutNoCull(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS);
                TetherClient.cord(buffers.getBuffer(type),pose.last(),net.minecraft.world.phys.Vec3.ZERO,TetherClient.sagging(new net.minecraft.world.phys.Vec3(-1,.6,0),new net.minecraft.world.phys.Vec3(1,-.2,0),.45),TetherClient.cordSprite(mc),false);
                buffers.endBatch(type);pose.popPose();continue;
            }
            boolean close=i==4;float scale=close?cw*1.9F:cw*.55F;
            pose.translate(left+cw/2F-4,close?height*1.62F:height-34,120);pose.scale(scale,scale,-scale);pose.mulPose(Axis.ZP.rotationDegrees(180));
            pose.mulPose(Axis.YP.rotationDegrees(i==2?90:i==3?180:i==4?0:20));
            Lighting.setupForEntityInInventory();
            var buffers=mc.renderBuffers().bufferSource();
            TetherSuitRenderer.draw(pose,buffers,LightTexture.FULL_BRIGHT,mc.getGameProfile(),0,0,0,i!=0,1);
            buffers.endBatch();Lighting.setupFor3DItems();pose.popPose();
        }
    }
    @SubscribeEvent public static void launch(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();
        if(Boolean.getBoolean("the_oldest_house.tetherSmoke")&&!launched&&mc.screen!=null&&mc.getOverlay()==null){launched=true;mc.options.guiScale().set(2);mc.resizeDisplay();mc.setScreen(new TetherVisualProof());}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e)throws Exception{
        var mc=Minecraft.getInstance();if(!(mc.screen instanceof TetherVisualProof proof)||++proof.frames<12)return;
        var dir=Path.of("../build/tether-smoke");Files.createDirectories(dir);
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(dir.resolve("tether-suit.png"));}
        TheOldestHouse.LOGGER.info("TETHER SUIT VIEWS WRITTEN");mc.stop();
    }
}
