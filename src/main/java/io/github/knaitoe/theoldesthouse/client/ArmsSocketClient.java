package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.gametest.ArmsSocketProof;
import java.nio.file.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.core.component.DataComponents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/**
 * The reader's own arms in first person in a real client (gametest.ArmsSocketProof). On Tether's hull: standing, then walking hand over
 * hand looking ahead, looking down at the rail, and facing back toward the module; on the dance floor: a sway with the partner. Each
 * frame drawn in a window is written, with the reach's tick and hand (or the dance's age) beside it in frames.txt.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class ArmsSocketClient {
    private static int phase,age,ack=-1,shot;private static String segment="";private static final StringBuilder FRAMES=new StringBuilder();
    /** A window of the walk or the dance, in ticks from its first frame: [start, end), its name, the view's pitch and yaw (the dance's
     * yaw is a turn from facing the partner), and whether forward and right are held. */
    private record Window(int from,int to,String name,float pitch,float yaw,boolean forward,boolean right){}
    /** Tether's walk: standing, along the west rail looking ahead and then down at it, stopped, over to the east rail with the right
     * key, along it, and back the way they came. */
    private static final Window[] WALK={new Window(0,20,"still",4,180,false,false),new Window(20,90,"ahead",4,180,true,false),
        new Window(90,150,"down",38,180,true,false),new Window(150,170,"stop",30,180,false,false),new Window(170,215,"cross",20,180,false,true),
        new Window(215,265,"east",8,180,true,false),new Window(265,320,"back",8,0,true,false)};
    /** The dance: looking at the partner's face, a little down, down at their waist, and to one side of them. */
    private static final Window[] DANCE={new Window(0,40,"face",0,0,false,false),new Window(40,80,"low",18,0,false,false),
        new Window(80,120,"waist",38,0,false,false),new Window(120,160,"aside",8,35,false,false)};
    private ArmsSocketClient(){}
    private static void png(com.mojang.blaze3d.platform.NativeImage image,String name){try{Files.createDirectories(ArmsSocketProof.folder());image.writeToFile(ArmsSocketProof.folder().resolve(name+".png"));}catch(Exception e){throw new IllegalStateException(e);}}
    private static void file(String name,String text){try{Files.createDirectories(ArmsSocketProof.folder());Files.writeString(ArmsSocketProof.folder().resolve(name),text);}catch(Exception e){throw new IllegalStateException(e);}}
    private static Window window(Window[] all){for(var w:all)if(age>=w.from()&&age<w.to())return w;return null;}
    private static float danceYaw=Float.NaN;

    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(!ArmsSocketProof.enabled())return;var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)return;
        var data=mc.player.getInventory().getItem(8).get(DataComponents.CUSTOM_DATA);if(data==null)return;int next=data.copyTag().getInt("ArmsStep");if(next==0)return;
        if(next!=phase){phase=next;age=-1;}
        mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=false;mc.getToasts().clear();mc.options.keyShift.setDown(false);mc.options.keyJump.setDown(false);
        if(phase==3){mc.stop();return;}
        if(ack==phase){mc.options.keyUp.setDown(false);mc.options.keyRight.setDown(false);return;}
        if(mc.screen instanceof ReceivingLevelScreen){mc.options.keyUp.setDown(false);return;}
        if(phase==1){
            // The walk starts once the client knows the reader is on the hull and the hull's sections are drawn.
            if(age<0){if(!TetherClient.onHull(mc.player)||!mc.levelRenderer.isSectionCompiled(mc.player.blockPosition().below())){mc.options.keyUp.setDown(false);return;}age=0;}
            var w=window(WALK);
            if(w==null){mc.options.keyUp.setDown(false);mc.options.keyRight.setDown(false);file("tether-frames.txt",FRAMES.toString());FRAMES.setLength(0);done(mc);return;}
            segment=w.name();mc.player.setXRot(w.pitch());mc.player.setYRot(w.yaw());mc.player.setYHeadRot(w.yaw());mc.options.keyUp.setDown(w.forward());mc.options.keyRight.setDown(w.right());age++;
        }
        if(phase==2){
            mc.options.keyUp.setDown(false);mc.options.keyRight.setDown(false);
            if(age<0){if(DanceClient.partners(mc.player).isEmpty())return;age=0;danceYaw=mc.player.getYRot();}
            var w=window(DANCE);
            if(w==null){file("dance-frames.txt",FRAMES.toString());FRAMES.setLength(0);done(mc);return;}
            segment="dance-"+w.name();mc.player.setXRot(w.pitch());mc.player.setYRot(danceYaw+w.yaw());mc.player.setYHeadRot(danceYaw+w.yaw());age++;
        }
    }
    private static void done(Minecraft mc){ack=phase;mc.player.connection.sendCommand("armsproof "+phase);TheOldestHouse.LOGGER.info("ARMS CLIENT done with phase {}",phase);}
    /** The game's own heads-up display is left out of the frames; hiding the whole interface would take the reader's hands with it. The
     * camera's overlays (the helmet's visor among them) stay. */
    @SubscribeEvent public static void hud(RenderGuiLayerEvent.Pre e){if(ArmsSocketProof.enabled()&&phase>0&&e.getName().getNamespace().equals("minecraft")&&!e.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.CAMERA_OVERLAYS))e.setCanceled(true);}
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e){if(!ArmsSocketProof.enabled()||phase<1||phase>2||ack==phase||age<0)return;var mc=Minecraft.getInstance();if(mc.player==null||mc.screen!=null)return;
        // The dance: a frame every eight ticks in each window, once the view has settled; the walk: every frame in its windows.
        if(phase==2&&(age%40<12||age%8!=0||shot==age))return;
        if(phase==2)shot=age;
        String name=String.format(java.util.Locale.ROOT,"%s-%03d",segment,FRAMES.toString().split("\n",-1).length);
        try(var im=Screenshot.takeScreenshot(mc.getMainRenderTarget())){png(im,name);}
        FRAMES.append(String.format(java.util.Locale.ROOT,"%s age %d partial %.2f %s yaw %.1f pitch %.1f at %.2f %.2f %.2f%n",name,age,e.getPartialTick().getGameTimeDeltaPartialTick(false),
            phase==1?TetherClient.reachState():"",mc.player.getYRot(),mc.player.getXRot(),mc.player.getX(),mc.player.getY(),mc.player.getZ()));
    }
}
