package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.LowryBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/**
 * 0.4.789, Until Evening, the camp, part 2: the review of the camp's poses, drawn without a world as the renderer draws them (the cast's
 * model, the sheet LowryPeople.dressed picks, the seat's drop, LiteraryRenderers.lowryLaid, what is held). The two who carry a body, the
 * one who drags it, the one who holds someone down and the one who kneels at a body are drawn with the body, at the distances the server
 * keeps them. Run with -PlowryPoseSmoke; it saves a front, a side and a view from above to build/font-smoke and stops. Staged poses, not
 * a playthrough.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class LowryPoseProof extends Screen {
    /** One body in a cell: who (of LowryPeople), how they hold themselves, where (x and z along the floor, y above it, in blocks),
     * which way they face (degrees, 0 to +z), and whether they are on a chair row (6 the seat's height, a seat to one side; -6 across the
     * middle of the cell). */
    private record Body(int who,int gesture,double x,double y,double z,float yaw,int seat){}
    private record Cell(String label,List<Body> bodies){}
    private static final String[] VIEWS={"front","side","above"};
    private int page,frames;
    private static boolean launched;
    public LowryPoseProof(){super(Component.literal("Until Evening — the camp's poses"));}
    @Override public void renderBackground(GuiGraphics g,int x,int y,float delta){}

    private static Body at(int who,int gesture){return new Body(who,gesture,0,0,0,0,0);}
    private static Body seated(int who,int gesture){return new Body(who,gesture,0,0,0,0,6);}
    private static List<Cell> cells(){
        double half=LowryPeople.SPAN/2;
        return List.of(
            new Cell("sitting",List.of(seated(LowryPeople.WALT,LowryPeople.SIT))),
            new Cell("eating",List.of(seated(LowryPeople.WALT,LowryPeople.EAT))),
            new Cell("eating, Daniel",List.of(seated(LowryPeople.DANIEL,LowryPeople.EAT))),
            new Cell("shivering",List.of(seated(LowryPeople.TRAN,LowryPeople.SHIVER))),
            new Cell("across the seats",List.of(new Body(LowryPeople.RO,LowryPeople.ACROSS,0,0,0,0,-6))),
            // 0.4.792: the first night, asleep across the seats and on the floor in front of them.
            new Cell("asleep across the seats",List.of(new Body(LowryPeople.ODILE,LowryPeople.BUNK,0,0,0,0,-6))),
            new Cell("asleep on the floor",List.of(at(LowryPeople.BENNY,LowryPeople.SLEEP))),
            new Cell("dead in the chair",List.of(seated(LowryPeople.ODILE,LowryPeople.DEAD))),
            new Cell("on the floor",List.of(at(LowryPeople.ODILE,LowryPeople.FLOOR))),
            new Cell("cut",List.of(at(LowryPeople.ODILE,LowryPeople.CUT))),
            new Cell("carried",List.of(new Body(LowryPeople.BENNY,LowryPeople.BEAR_FEET,0,0,half,0,0),new Body(LowryPeople.ODILE,LowryPeople.BORNE,0,LowryPeople.BORNE_Y,0,0,0),
                new Body(LowryPeople.RO,LowryPeople.BEAR_HEAD,0,0,-half,0,0))),
            new Cell("dragged",List.of(new Body(LowryPeople.RO,LowryPeople.DRAG,0,0,-LowryPeople.DRAG_GAP,0,0),new Body(LowryPeople.ODILE,LowryPeople.DRAGGED,0,0,0,0,0))),
            new Cell("held down",List.of(new Body(LowryPeople.RO,LowryPeople.PIN,0,0,-.35,0,0),new Body(LowryPeople.WALT,LowryPeople.PINNED,0,0,0,0,0))),
            new Cell("the slat",List.of(at(LowryPeople.RO,LowryPeople.SLAT))),
            new Cell("kneeling to cut",List.of(new Body(LowryPeople.RO,LowryPeople.KNEEL,-.75,0,0,90,0),new Body(LowryPeople.ODILE,LowryPeople.CUT,0,0,0,0,0))),
            new Cell("at the fire",List.of(at(LowryPeople.BENNY,LowryPeople.COOK))),
            new Cell("down (the watch)",List.of(at(LowryPeople.GIL,LowryPeople.DOWN))),
            // 0.4.791: a child in the arms, held across them; and reaching after a body carried off.
            new Cell("carried in arms",List.of(at(LowryPeople.TRAN,LowryPeople.CRADLE),new Body(LowryPeople.DANIEL,LowryPeople.BORNE,0,LowryPeople.CRADLE_Y,LowryPeople.CRADLE_OUT,90,0))),
            new Cell("holding on",List.of(new Body(LowryPeople.COPE,LowryPeople.BEAR_FEET,0,0,half+1.6,0,0),new Body(LowryPeople.GIL,LowryPeople.BORNE,0,LowryPeople.BORNE_Y,1.6,0,0),
                new Body(LowryPeople.DENA,LowryPeople.BEAR_HEAD,0,0,1.6-half,0,0),new Body(LowryPeople.MARNIE,LowryPeople.REACH,0,0,-.4,0,0))));
    }

    @Override public void render(GuiGraphics g,int x,int y,float delta){
        var mc=Minecraft.getInstance();
        g.fill(0,0,width,height,0xff262320);g.drawString(font,"Until Evening / the camp's poses / "+VIEWS[page],10,9,0xffeee0c4,false);g.flush();
        var cells=cells();int columns=5,rows=(cells.size()+columns-1)/columns;
        float cellWidth=(width-20F)/columns,cellHeight=(height-40F)/rows,scale=Math.min(cellWidth*.3F,cellHeight*.3F);
        var buffers=mc.renderBuffers().bufferSource();
        var model=new LiteraryRenderers.CastModel(mc.getEntityModels().bakeLayer(LiteraryRenderers.CAST));int n=0;
        for(var c:cells){
            float cx=10+(n%columns+.5F)*cellWidth,top=29+(n/columns)*cellHeight;
            var pose=g.pose();pose.pushPose();pose.translate(cx,top+cellHeight*.55F,190);pose.scale(scale,scale,scale);
            if(page==2)pose.mulPose(Axis.XP.rotationDegrees(-55));
            pose.mulPose(Axis.YP.rotationDegrees(page==0?-25:page==1?90:135));
            // Into the floor's own space: y up, the floor at nothing, as the actor's renderer has it before it turns the model over.
            pose.translate(0,.75,0);pose.scale(-1,-1,1);
            int light=LightTexture.FULL_BRIGHT;
            for(var b:c.bodies()){
                pose.pushPose();pose.translate(b.x(),b.y(),b.z());
                if(b.seat()!=0){
                    // The chair row under them, facing as they do (south, at a yaw of nothing); a seat is a quarter-block to one side.
                    pose.pushPose();pose.translate(b.seat()>0?-.5+.234:-.5,-b.y(),-.5);
                    mc.getBlockRenderer().renderSingleBlock(LowryBlock.of(LowryBlock.Kind.CHAIR_ROW,Direction.SOUTH,0),pose,buffers,light,OverlayTexture.NO_OVERLAY);
                    pose.popPose();buffers.endBatch();
                }
                int phase=LowryPeople.FIRST+b.who();
                pose.mulPose(Axis.YP.rotationDegrees(180-b.yaw()));
                float size=(float)LowryPeople.size(phase);pose.scale(size,size,size);
                LiteraryRenderers.lowryLaid(pose,b.gesture());
                pose.scale(-1,-1,1);pose.translate(0,-1.501,0);
                model.lowryFrame(phase,b.gesture(),frames*.5F+n*7,Math.abs(b.seat()));
                String worn=LowryPeople.dressed(phase,b.gesture(),0);
                var skin=worn!=null?LiteraryRenderers.texture(worn):LiteraryRenderers.skin(io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor.STRANGER,phase);
                model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(skin)),light,OverlayTexture.NO_OVERLAY,0xffffffff);
                EnsembleFaces.preview(model.head,skin,b.who(),b.gesture(),frames*.5F+n*7,pose,buffers,light,OverlayTexture.NO_OVERLAY);
                var held=LowryPeople.held(b.who(),b.gesture());
                if(!held.isEmpty()){pose.pushPose();model.translateToHand(HumanoidArm.RIGHT,pose);pose.mulPose(Axis.XP.rotationDegrees(-90));pose.mulPose(Axis.YP.rotationDegrees(180));pose.translate(1/16F,.125F,-.625F);
                    mc.getItemRenderer().renderStatic(held,ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,light,OverlayTexture.NO_OVERLAY,pose,buffers,null,0);pose.popPose();}
                buffers.endBatch();pose.popPose();
            }
            pose.popPose();
            g.drawString(font,c.label(),(int)cx-font.width(c.label())/2,(int)(top+cellHeight-12),0xffeee0c4,false);n++;
        }
    }

    @SubscribeEvent public static void launch(ClientTickEvent.Post e){var mc=Minecraft.getInstance();if(Boolean.getBoolean("the_oldest_house.lowryPoseSmoke")&&!launched&&mc.screen!=null&&mc.getOverlay()==null){launched=true;mc.options.guiScale().set(2);mc.resizeDisplay();mc.setScreen(new LowryPoseProof());}}
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e)throws Exception{
        var mc=Minecraft.getInstance();if(!(mc.screen instanceof LowryPoseProof proof)||++proof.frames<24)return;
        var dir=Path.of("../build/font-smoke");Files.createDirectories(dir);
        try(NativeImage image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(dir.resolve("native-lowry-poses-"+VIEWS[proof.page]+".png"));}
        if(++proof.page<VIEWS.length){proof.frames=0;return;}
        TheOldestHouse.LOGGER.info("LOWRY POSE CHECK PASSED: the camp's poses, front, side and above");mc.stop();
    }
}
