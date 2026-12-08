package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/**
 * December 8, A Good Night Out's club looked at from inside: the blocks the game-test server built (build/club-dump, written by the
 * club test under {@code -Dthe_oldest_house.clubDump=true}) drawn with their own models and textures, and its people in their gestures,
 * from the doors, the stage, the bar, the east tables and the kitchen, whole and after the worst of it. Lit evenly; it is for the room's
 * shapes and surfaces, not its light. Run with {@code gradle runClient -PclubViewSmoke}; the pictures go to build/club-view.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class ClubViewProof extends Screen {
    private static boolean launched;
    private record View(String name,float x,float y,float z,float yaw,float pitch){}
    private static final View[] VIEWS={
        new View("doors",.5F,1.62F,-4.3F,180,8),new View("stage",.5F,2.4F,-22.5F,0,14),new View("bar",-7.5F,1.62F,-16F,90,6),
        new View("east",4F,1.62F,-11.5F,215,8),new View("kitchen",6.5F,1.62F,-5F,240,12),new View("above",.5F,6.4F,-4.5F,180,38),new View("seated",4.2F,1.2F,-6.5F,90,4),new View("profile",1.5F,.9F,-4.2F,180,0)};
    private record Person(double x,double y,double z,float yaw,int phase,int gesture){}
    private final Map<BlockPos,BlockState> blocks=new HashMap<>();private final List<Person> people=new ArrayList<>();
    private int view,frames;private boolean broken,loaded;private LiteraryRenderers.CastModel model;
    public ClubViewProof(){super(Component.literal("The club"));}
    private void load(String name){
        blocks.clear();people.clear();
        try{for(var line:Files.readAllLines(Path.of("../build/club-dump/"+name+".txt"))){var p=line.split(" ",5);
            if(p[0].equals("@")){var q=line.split(" ");people.add(new Person(Double.parseDouble(q[1]),Double.parseDouble(q[2]),Double.parseDouble(q[3]),Float.parseFloat(q[4]),Integer.parseInt(q[5]),Integer.parseInt(q[6])));continue;}
            var st=BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(),p[3],false).blockState();
            blocks.put(new BlockPos(Integer.parseInt(p[0]),Integer.parseInt(p[1]),Integer.parseInt(p[2])),st);}}
        catch(Exception e){throw new RuntimeException(e);}
        loaded=true;
    }
    @Override public void renderBackground(GuiGraphics g,int x,int y,float delta){}
    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        var mc=Minecraft.getInstance();if(!loaded)load(broken?"broken":"whole");
        if(model==null)model=new LiteraryRenderers.CastModel(mc.getEntityModels().bakeLayer(LiteraryRenderers.CAST));
        g.fill(0,0,width,height,0xFF101012);g.flush();
        var v=VIEWS[view];var w=mc.getWindow();
        var oldProj=new Matrix4f(RenderSystem.getProjectionMatrix());var oldSort=RenderSystem.getVertexSorting();
        RenderSystem.setProjectionMatrix(new Matrix4f().perspective((float)Math.toRadians(75),w.getWidth()/(float)w.getHeight(),.05F,200F),VertexSorting.DISTANCE_TO_ORIGIN);
        var mv=RenderSystem.getModelViewStack();mv.pushMatrix();mv.identity();RenderSystem.applyModelViewMatrix();
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT,Minecraft.ON_OSX);
        var pose=new PoseStack();pose.mulPose(Axis.XP.rotationDegrees(v.pitch()));pose.mulPose(Axis.YP.rotationDegrees(v.yaw()+180));pose.translate(-v.x(),-v.y(),-v.z());
        Lighting.setupLevel();
        var buffers=mc.renderBuffers().bufferSource();var out=buffers.getBuffer(Sheets.cutoutBlockSheet());var rand=RandomSource.create();
        var dispatcher=mc.getBlockRenderer();
        for(var e:blocks.entrySet()){var at=e.getKey();var st=e.getValue();if(st.getRenderShape()!=net.minecraft.world.level.block.RenderShape.MODEL)continue;
            var bm=dispatcher.getBlockModel(st);pose.pushPose();pose.translate(at.getX(),at.getY(),at.getZ());
            for(var dir:new Direction[]{null,Direction.UP,Direction.DOWN,Direction.NORTH,Direction.SOUTH,Direction.EAST,Direction.WEST}){
                if(dir!=null){var n=blocks.get(at.relative(dir));if(n!=null&&n.isSolidRender(EmptyBlockGetter.INSTANCE,BlockPos.ZERO))continue;}
                rand.setSeed(42);for(var q:bm.getQuads(st,dir,rand,ModelData.EMPTY,null)){
                    int tint=q.isTinted()?mc.getBlockColors().getColor(st,null,null,q.getTintIndex()):-1;if(tint==-1)tint=0xFFFFFF;
                    out.putBulkData(pose.last(),q,(tint>>16&255)/255F,(tint>>8&255)/255F,(tint&255)/255F,1F,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);}}
            pose.popPose();}
        buffers.endBatch();
        for(var p:people){pose.pushPose();pose.translate(p.x(),p.y(),p.z());pose.mulPose(Axis.YP.rotationDegrees(180-p.yaw()));
            GoodNightDead.lay(pose,p.phase(),p.gesture());pose.scale(-1,-1,1);pose.translate(0,-1.501F,0);
            model.goodNightFrame(p.phase(),p.gesture(),10,p.gesture()==GoodNightPeople.SIT?7:0);
            model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(LiteraryRenderers.skin(LiteraryActor.STRANGER,p.phase()))),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0xFFFFFFFF);
            pose.popPose();}
        buffers.endBatch();
        mv.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(oldProj,oldSort);Lighting.setupFor3DItems();
        g.drawString(font,"The club | "+v.name()+(broken?" | after":""),8,8,0xFFE6DFCF,true);
    }
    @SubscribeEvent public static void launch(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();
        if(Boolean.getBoolean("the_oldest_house.clubViewSmoke")&&!launched&&mc.screen!=null&&mc.getOverlay()==null){launched=true;mc.options.guiScale().set(2);mc.resizeDisplay();mc.setScreen(new ClubViewProof());}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e)throws Exception{
        var mc=Minecraft.getInstance();if(!(mc.screen instanceof ClubViewProof proof)||++proof.frames<8)return;
        var dir=Path.of("../build/club-view");Files.createDirectories(dir);
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(dir.resolve((proof.broken?"after-":"")+VIEWS[proof.view].name()+".png"));}
        proof.frames=0;proof.view++;
        if(proof.view>=VIEWS.length){if(proof.broken){TheOldestHouse.LOGGER.info("CLUB VIEWS WRITTEN");mc.stop();return;}proof.broken=true;proof.loaded=false;proof.view=0;}
    }
}
