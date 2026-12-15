package io.github.knaitoe.theoldesthouse.client;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.house.*;
import java.nio.file.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.geom.ModelPart;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Vector3f;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
/** Actual registered cast layer, native multi-cube items and all four wallpaper meshes. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class ClassicsVisualProof extends Screen {
    private static final String[] POSES={"seated","flight","standing"},VIEWS={"front","side","back","dim"};
    private int frames,page;
    public ClassicsVisualProof(){super(Component.literal("The sitting and the pattern"));}
    private static float lowest(ModelPart part){float[] low={-Float.MAX_VALUE};part.visit(new PoseStack(),(pose,path,index,cube)->{for(float x:new float[]{cube.minX,cube.maxX})for(float y:new float[]{cube.minY,cube.maxY})for(float z:new float[]{cube.minZ,cube.maxZ})low[0]=Math.max(low[0],pose.pose().transformPosition(new Vector3f(x/16,y/16,z/16)).y);});return low[0];}
    /** Test the front and back edges of both shins in the actual dress coordinate system. */
    private static void checkHem(SeanceRenderers.FamilyModel model,int role,int frame){
        var dress=model.body.getChild("skirt");
        if(!dress.visible)return;
        var drape=new PoseStack();
        model.body.translateAndRotate(drape);
        dress.translateAndRotate(drape);
        var toDress=new org.joml.Matrix4f(drape.last().pose()).invert();
        for(var leg:new ModelPart[]{model.leftLeg,model.rightLeg}){
            var shin=new PoseStack();
            leg.translateAndRotate(shin);
            leg.getChild("knee").translateAndRotate(shin);
            for(float x:new float[]{-2,2})for(float z:new float[]{-2,2})for(float h:new float[]{0,2,3,4}){
                var corner=new Vector3f(x/16F,h/16F,z/16F).mulPosition(shin.last().pose()).mulPosition(toDress).mul(16F);
                if(corner.y<22&&Math.abs(corner.z)>3.2F)
                    throw new IllegalStateException("A shin crossed the dress at "+role+"/"+frame);
            }
        }
    }
    @Override protected void init(){
        var mc=Minecraft.getInstance();for(int role=0;role<4;role++){var model=new SeanceRenderers.FamilyModel(mc.getEntityModels().bakeLayer(SeanceRenderers.LAYER));model.young=false;model.pose(role,true,false,0);
            for(var leg:new ModelPart[]{model.leftLeg,model.rightLeg})if(lowest(leg)<1.20F||lowest(leg)>1.30F)throw new IllegalStateException("The actual seated shin must hang down from the knee, not point straight at the table: "+lowest(leg));
            model.pose(role,false,true,0);if(model.leftKnee.xRot!=0||model.rightKnee.xRot!=0||model.leftKnee.yScale!=1||model.rightKnee.yScale!=1)throw new IllegalStateException("The original fleeing family retains its seated knee transform");
            for(int frame=0;frame<96;frame++){
                HumanoidMotion.reset(model);
                float phase=frame*(float)(Math.PI/24);
                model.flight(role,true,frame,role,new HumanoidMotion.Motion(phase,frame<48?.65F:1F,frame>=48));
                checkHem(model,role,frame);
                float floor=Math.max(lowest(model.leftLeg),lowest(model.rightLeg));
                if(!Float.isFinite(floor)||Math.abs(floor-1.5F)>.001F)
                    throw new IllegalStateException("The fleeing family's planted shoe lost the floor at "+role+"/"+frame);
                if(model.leftArm.xRot>-.76F||model.rightArm.xRot>-.56F)
                    throw new IllegalStateException("An arm swing displaced the family's defensive pose");
            }
        }
    }
    @Override public void renderBackground(GuiGraphics graphics,int x,int y,float delta){}
    @Override public void render(GuiGraphics g,int x,int y,float delta){
        var mc=Minecraft.getInstance();g.fill(0,0,width,height,0xFF27231E);g.drawString(font,"Native séance / "+POSES[page/4]+" / "+VIEWS[page%4]+" / veil, skirts, cuffs and lap poses",12,9,0xFFE8DDC5,false);g.flush();
        for(int i=0;i<4;i++){
            var model=new SeanceRenderers.FamilyModel(mc.getEntityModels().bakeLayer(SeanceRenderers.LAYER));model.young=false;
            if(page/4==1)model.flight(i,true,frames,i,new HumanoidMotion.Motion(frames*.4F,1F,true));
            else model.pose(i,page/4==0,false,frames);
            var pose=g.pose();var buffers=mc.renderBuffers().bufferSource();float size=65*(i==3?.72F:1),cx=70+i*(width-45)/4F,floor=45+65*.52F+1.5F*65,yaw=new float[]{180,90,0,145}[page%4];int light=page%4==3?LightTexture.pack(7,0):LightTexture.FULL_BRIGHT;
            var chair=HouseBlocks.HOUSEHOLD_FURNITURE.get().defaultBlockState().setValue(HouseholdFurnitureBlock.KIND,HouseholdFurnitureBlock.Kind.CANE_CHAIR).setValue(HouseholdFurnitureBlock.FACING,Direction.NORTH);
            pose.pushPose();pose.translate(cx,floor,180);pose.scale(65,-65,65);pose.mulPose(Axis.YP.rotationDegrees(yaw));pose.translate(-.5,0,page/4==0?-.5:.4);mc.getBlockRenderer().renderSingleBlock(chair,pose,buffers,light,OverlayTexture.NO_OVERLAY);buffers.endBatch();pose.popPose();
            float sit=page/4==0?size*.751F-HouseholdFurnitureBlock.Kind.CANE_CHAIR.seatHeight/16F*65:0;
            pose.pushPose();pose.translate(cx,floor-1.5F*size+sit,180);pose.scale(size,size,size);pose.mulPose(Axis.YP.rotationDegrees(yaw));
            model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(SeanceRenderers.skin(i))),light,OverlayTexture.NO_OVERLAY,0xFFFFFFFF);buffers.endBatch();pose.popPose();
        }
        for(int i=0;i<4;i++){
            var state=ClassicsRegistry.WALLPAPER.get().defaultBlockState().setValue(WallpaperPanelBlock.FIGURE,(i&1)!=0).setValue(WallpaperPanelBlock.PEELED,(i&2)!=0);
            if(mc.getBlockRenderer().getBlockModel(state)==mc.getModelManager().getMissingModel())throw new IllegalStateException("Missing native wallpaper model "+state);
            var pose=g.pose();pose.pushPose();pose.translate(30+i*(width-50)/4,height-88,180);pose.scale(42,-42,42);pose.mulPose(Axis.YP.rotationDegrees(-15));mc.getBlockRenderer().renderSingleBlock(state,pose,mc.renderBuffers().bufferSource(),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);mc.renderBuffers().bufferSource().endBatch();pose.popPose();
        }
        int x0=width/2-45;for(var item:new net.minecraft.world.item.Item[]{ClassicsRegistry.PLANCHETTE.get(),ClassicsRegistry.FOLIO.get()}){
            var stack=new ItemStack(item);var baked=mc.getItemRenderer().getModel(stack,null,null,0);if(baked==mc.getModelManager().getMissingModel()||!baked.isGui3d())throw new IllegalStateException("Keepsake is not a native three-dimensional mesh: "+item);
            var pose=g.pose();pose.pushPose();pose.translate(x0,height-36,0);pose.scale(2,2,2);g.renderItem(stack,0,0);pose.popPose();x0+=60;
        }
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event)throws Exception{
        var mc=Minecraft.getInstance();if((!Boolean.getBoolean("the_oldest_house.fontSmoke")&&!VignetteReviewSmoke.active())||!(mc.screen instanceof ClassicsVisualProof proof)||++proof.frames<24)return;
        var dir=Path.of("../build/font-smoke");Files.createDirectories(dir);try(NativeImage image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(dir.resolve("native-classics-"+POSES[proof.page/4]+"-"+VIEWS[proof.page%4]+".png"));if(proof.page==0)image.writeToFile(dir.resolve("native-classics.png"));}
        if(++proof.page<12){proof.frames=0;return;}
        Files.writeString(dir.resolve("classics-passed.txt"),"Twelve saved native views: all four unchanged cast skins in seated, flight and standing poses, front/side/back/dim, original adult proportions and daughter scale; all four animated/torn wallpaper meshes and both three-dimensional keepsakes. Staged mesh/UV checks, not ordinary complete playthroughs.\n");TheOldestHouse.LOGGER.info("CLASSICS CHECK PASSED: twelve registered native cast, wallpaper and item views");mc.setScreen(VignetteReviewSmoke.active()?new LiteraryPhaseVisualProof():new HotelVisualProof());
    }
}
