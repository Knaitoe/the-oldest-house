package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.platform.NativeImage;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.gametest.DoorSwingSocketProof;
import java.nio.file.*;
import javax.annotation.Nullable;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * The House doors' swing in a real client (gametest.DoorSwingSocketProof). A clicks the shut door from the yard; the view's
 * turn is read from the last frame before the held one. In each swing every frame is read back from the framebuffer: the
 * last frame before the door is drawn here and the first drawn here are written and compared inside the door's box on screen
 * (they should be the same picture), and so are the last drawn here and the first after; the frame drawn nearest half open is
 * written and compared with the first, which it should not match.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class DoorSwingSocketClient {
    /** A pixel counts as changed when one of its channels moved by more than this. */
    private static final int CHANGED=24;
    private static int phase,age,ack=-1,frame;private static boolean clicked,held,started,done,shotBefore;
    private static float prevDrawn=-1,midDrawn=-1,firstDrawn,startYaw,lastYaw,lastPitch;private static double startChanged,midChanged;private static Vec3 lastEye;
    @Nullable private static NativeImage prev,pre,first,mid;private static BlockPos door;private static int[] box,prevBox;
    private static long startedAt,clickedAt,lastFrameAt;private static int turnFrames;private static final StringBuilder FRAMES=new StringBuilder(),SOUNDS=new StringBuilder();
    private DoorSwingSocketClient(){}
    private static String role(){return System.getProperty("the_oldest_house.liveProofRole","");}
    private static void require(boolean okay,String text){if(!okay)throw new IllegalStateException("DOOR SWING CLIENT: "+text);}
    private static void file(String name,String text){try{Files.createDirectories(DoorSwingSocketProof.folder());Files.writeString(DoorSwingSocketProof.folder().resolve(role()+"-"+name),text);}catch(Exception e){throw new IllegalStateException(e);}}
    private static void png(NativeImage image,String name){try{Files.createDirectories(DoorSwingSocketProof.folder());image.writeToFile(DoorSwingSocketProof.folder().resolve(role()+"-"+name+".png"));}catch(Exception e){throw new IllegalStateException(e);}}
    private static String which(){return phase==2?"open":"shut";}
    private static void reset(){started=false;done=false;prevDrawn=-1;midDrawn=-1;for(var image:new NativeImage[]{prev,pre,first,mid})if(image!=null)image.close();prev=pre=first=mid=null;}

    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(!DoorSwingSocketProof.enabled())return;var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||mc.gameMode==null)return;
        var data=mc.player.getInventory().getItem(8).get(DataComponents.CUSTOM_DATA);if(data==null)return;var tag=data.copyTag();int next=tag.getInt("DoorSwingStep");if(next==0)return;
        if(next!=phase){phase=next;age=0;reset();}age++;door=BlockPos.of(tag.getLong("Door"));
        mc.options.keyUp.setDown(false);mc.options.keyShift.setDown(false);mc.options.keyJump.setDown(false);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=true;mc.getToasts().clear();
        if(phase==4){mc.stop();return;}if(ack==phase)return;
        if(phase==1&&!shotBefore&&!(mc.screen instanceof ReceivingLevelScreen)&&mc.levelRenderer.isSectionCompiled(door)&&age>=60)shotBefore=true;
        if(phase==2&&role().equals("A")&&!clicked&&age>=20&&mc.screen==null){
            clicked=true;startYaw=mc.player.getYRot();clickedAt=System.nanoTime();
            mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(door.getCenter(),Direction.NORTH,door,false));
        }
    }
    private static void ack(Minecraft mc){ack=phase;mc.player.connection.sendCommand("doorswingproof "+phase);TheOldestHouse.LOGGER.info("DOOR SWING CLIENT {} done with phase {}",role(),phase);}
    @SubscribeEvent public static void sound(PlaySoundEvent e){if(!DoorSwingSocketProof.enabled()||e.getSound()==null)return;var id=e.getSound().getLocation().toString();if(id.equals("minecraft:block.lever.click")||id.equals("minecraft:block.chest.locked"))SOUNDS.append("phase ").append(phase).append(": ").append(id).append('\n');}
    /** The door's block, both halves, as a box on the screen (in the framebuffer's pixels), from this frame's own matrices. */
    @SubscribeEvent public static void stage(RenderLevelStageEvent e){if(!DoorSwingSocketProof.enabled()||door==null||e.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES)return;
        var target=Minecraft.getInstance().getMainRenderTarget();var cam=e.getCamera().getPosition();var m=new Matrix4f(e.getProjectionMatrix()).mul(e.getModelViewMatrix());
        float x0=Float.MAX_VALUE,y0=Float.MAX_VALUE,x1=-Float.MAX_VALUE,y1=-Float.MAX_VALUE;
        for(int i=0;i<8;i++){var v=new Vector4f((float)(door.getX()+(i&1)-cam.x),(float)(door.getY()+((i>>1)&1)*2-cam.y),(float)(door.getZ()+((i>>2)&1)-cam.z),1).mul(m);if(v.w<=0){box=null;return;}
            float px=(v.x/v.w*.5F+.5F)*target.width,py=(1-(v.y/v.w*.5F+.5F))*target.height;x0=Math.min(x0,px);y0=Math.min(y0,py);x1=Math.max(x1,px);y1=Math.max(y1,py);}
        box=new int[]{Math.max(0,(int)x0-2),Math.max(0,(int)y0-2),Math.min(target.width,(int)x1+3),Math.min(target.height,(int)y1+3)};
    }
    /** The share of the door box's pixels that differ between two frames. */
    private static double changed(NativeImage a,NativeImage b,int[] at){
        if(at==null||a.getWidth()!=b.getWidth()||a.getHeight()!=b.getHeight())return -1;int all=0,moved=0;
        for(int y=at[1];y<at[3];y++)for(int x=at[0];x<at[2];x++){int p=a.getPixelRGBA(x,y),q=b.getPixelRGBA(x,y);all++;
            if(Math.abs((p&255)-(q&255))>CHANGED||Math.abs((p>>8&255)-(q>>8&255))>CHANGED||Math.abs((p>>16&255)-(q>>16&255))>CHANGED)moved++;}
        return all==0?-1:moved/(double)all;
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e){if(!DoorSwingSocketProof.enabled()||door==null||phase<1||ack==phase)return;var mc=Minecraft.getInstance();if(mc.player==null)return;
        if(phase==1){if(shotBefore){try(var im=Screenshot.takeScreenshot(mc.getMainRenderTarget())){png(im,"before");}ack(mc);}return;}
        if(phase==2&&role().equals("A")&&clicked&&!held){
            if(mc.screen instanceof ReceivingLevelScreen){
                // The held frame is the last one drawn before it: that frame's view is the one the turn left.
                held=true;try(var im=Screenshot.takeScreenshot(mc.getMainRenderTarget())){png(im,"held");}
                require(lastEye!=null,"a frame was drawn between the click and the held frame");
                var aim=new Vec3(door.getX()+.5,door.getY()+.9,door.getZ()+(16-1.5)/16.0);var want=aim.subtract(lastEye).normalize();var look=Vec3.directionFromRotation(lastPitch,lastYaw);
                double off=Math.toDegrees(Math.acos(Math.min(1,want.dot(look))));float turned=Math.abs(lastYaw-startYaw);long turnAt=HouseDoorHandleClient.turnStartedAt();
                // Recorded, not required: whether the turn is done by the switch depends on this machine's frame rate.
                file("turn.txt",String.format(java.util.Locale.ROOT,"yaw %.1f -> %.1f (turned %.1f degrees); %.2f degrees off the middle of the shut leaf at handle height%n"
                        +"the turn began %d ms after the click; the last frame before the hold was drawn %d ms into the turn (the turn takes 250); %d frames were drawn in the turn%n",
                        startYaw,lastYaw,turned,off,(turnAt-clickedAt)/1_000_000,(lastFrameAt-turnAt)/1_000_000,turnFrames));
            }else{lastYaw=mc.player.getYRot();lastPitch=mc.player.getXRot();lastEye=mc.player.getEyePosition();lastFrameAt=System.nanoTime();if(HouseDoorHandleClient.turnStartedAt()>clickedAt)turnFrames++;}
            return;
        }
        if(mc.screen instanceof ReceivingLevelScreen)return;
        // Every frame is read back, but nothing is written until the swing is over, so the writing does not slow the swing.
        float drawn=HouseDoorSwingClient.drawn(door);var now=Screenshot.takeScreenshot(mc.getMainRenderTarget());frame++;
        if(drawn>=0&&!started)startedAt=System.nanoTime();
        FRAMES.append(String.format(java.util.Locale.ROOT,"%s frame %d at %d ms: %s%s%n",which(),frame,started||drawn>=0?(System.nanoTime()-startedAt)/1_000_000:-1,drawn<0?"the section mesh's door":String.format(java.util.Locale.ROOT,"drawn %.3f open",drawn),
                mc.levelRenderer.isSectionCompiled(door)?"":" (its section not built yet)"));
        try{
            if(drawn>=0&&prevDrawn<0&&!started&&prev!=null){
                started=true;pre=copy(prev);first=copy(now);firstDrawn=drawn;startChanged=changed(prev,now,box);
            }else if(drawn>=0&&started&&!done&&first!=null&&Math.abs(drawn-.5F)<Math.abs(midDrawn-.5F)){
                midDrawn=drawn;if(mid!=null)mid.close();mid=copy(now);midChanged=changed(first,now,box);
            }else if(drawn<0&&prevDrawn>=0&&started&&!done&&prev!=null){
                done=true;double endChanged=changed(prev,now,prevBox);
                png(pre,which()+"-pre");png(first,which()+"-first");if(mid!=null)png(mid,which()+"-mid");png(prev,which()+"-last");png(now,which()+"-after");
                file(which()+".txt",String.format(java.util.Locale.ROOT,"start: %.4f of the door box changed from the last frame of the mesh's door to the first drawn here (at %.3f open)%n"
                        +"middle: %.4f changed from the first frame drawn here to the one at %.3f open%n"
                        +"end: %.4f changed from the last frame drawn here (at %.3f open) to the first of the mesh's door%n",startChanged,firstDrawn,midChanged,midDrawn,endChanged,prevDrawn));
                file("frames.txt",FRAMES.toString());file("sounds.txt",SOUNDS.toString());
                require(midDrawn>0&&midDrawn<1,"a frame was drawn part way through the swing");
                ack(mc);
            }
        }finally{
            if(prev!=null)prev.close();prev=now;
            prevDrawn=drawn;prevBox=box;
        }
    }
    private static NativeImage copy(NativeImage image){var out=new NativeImage(image.format(),image.getWidth(),image.getHeight(),false);out.copyFrom(image);return out;}
}
