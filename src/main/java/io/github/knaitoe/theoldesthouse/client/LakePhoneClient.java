package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.DrownedTownRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.LakePhoneCamera;
import io.github.knaitoe.theoldesthouse.labyrinth.PhoneCanoe;
import io.github.knaitoe.theoldesthouse.network.LakePhonePayload;
import net.minecraft.client.*;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Client controls always expire; a disconnect, dimension switch or missing camera restores normal play.
 *
 * <p>0.4.121 films it. While recording, the screen is the phone's viewfinder: a blinking REC, a running timecode, the
 * frame corners and a little night grain. When the phone goes over the side the picture tumbles and splashes, then lies
 * looking up through the water at a moon that will not hold still, with the lake's own muffled sound, for the seven
 * seconds the server holds it. The fade to black beats like a heart, and the reader comes to soaked, dripping.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class LakePhoneClient {
    /** The tumble after the phone leaves the hand, and how long the reader takes to come to on the jetty. */
    static final int TUMBLE=24,WAKE=90;
    /** 0.4.769: the phone coming up to the face (half a second), and going down out of sight once the hand is empty. */
    static final int RAISE=10,SINK=5;
    private static int phase,cameraId=-1,elapsed,lease,waking,dripping,lift,liftO;
    private static net.minecraft.client.multiplayer.ClientLevel sceneLevel;
    private static CameraType priorView;
    private static boolean splashed,up;
    private static ItemStack held=ItemStack.EMPTY;
    private static float restEquip;
    private LakePhoneClient(){}
    public static void accept(LakePhonePayload packet){
        if(packet.phase()==0){boolean finished=packet.elapsed()>=PhoneCanoe.END&&phase>=3;clear();if(finished)wake();return;}
        phase=packet.phase();cameraId=packet.cameraId();elapsed=packet.elapsed();lease=80;
        if(phase>=3)stopRaise();
    }
    public static boolean bound(){return phase>=2&&lease>0;}
    /** Ticks since the phone went over the side, or a negative number while it is still filming. */
    static float sinceDrop(float partial){return elapsed+partial-PhoneCanoe.FILM_TICKS;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(lease>0){lease--;elapsed++;}enforce();
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||mc.isPaused())return;
        raise(mc);
        if(bound()&&phase>=3){
            int t=elapsed-PhoneCanoe.FILM_TICKS;
            if(!splashed&&mc.getCameraEntity() instanceof LakePhoneCamera camera){splashed=true;
                for(int i=0;i<24;i++)mc.level.addParticle(ParticleTypes.SPLASH,camera.getX()+(mc.level.random.nextDouble()-.5)*.8,camera.getY()+.2,camera.getZ()+(mc.level.random.nextDouble()-.5)*.8,0,.2,0);
                ui(SoundEvents.AMBIENT_UNDERWATER_ENTER,1,.7F);}
            // Under the water, the world goes thick: a low drone and the odd bubble rising past the lens.
            if(t>TUMBLE&&t%60==0)ui(SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS,.8F,.45F);
            if(mc.getCameraEntity() instanceof LakePhoneCamera camera&&t%7==0)mc.level.addParticle(ParticleTypes.BUBBLE,camera.getX()+(mc.level.random.nextDouble()-.5)*.6,camera.getY()-.3,camera.getZ()+(mc.level.random.nextDouble()-.5)*.6,0,.06,0);
            // The heart, slowing, under the fade to black.
            int beat=elapsed-(PhoneCanoe.FILM_TICKS+PhoneCanoe.SKY_TICKS);
            if(beat==-16||beat==0||beat==14||beat==28)ui(SoundEvents.WARDEN_HEARTBEAT,beat<0?1.05F:.85F,1F);
        }
        if(waking>0){waking--;if(waking==WAKE-4){ui(SoundEvents.AMBIENT_UNDERWATER_EXIT,1,.8F);ui(SoundEvents.PLAYER_SPLASH,.7F,.25F);}}
        if(dripping>0){dripping--;if(dripping%3==0){var p=mc.player;mc.level.addParticle(ParticleTypes.DRIPPING_WATER,p.getX()+(p.getRandom().nextDouble()-.5)*.6,p.getY()+.6+p.getRandom().nextDouble()*1.2,p.getZ()+(p.getRandom().nextDouble()-.5)*.6,0,0,0);}}
    }
    private static void ui(net.minecraft.sounds.SoundEvent sound,float pitch,float volume){Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound,pitch,volume));}
    private static void wake(){waking=WAKE;dripping=240;}
    @SubscribeEvent public static void frame(RenderFrameEvent.Pre event){enforce();}
    private static void enforce(){
        Minecraft mc=Minecraft.getInstance();
        boolean gone=mc.player==null||mc.level==null||mc.player.isDeadOrDying()||mc.player.isSpectator()||(sceneLevel!=null&&sceneLevel!=mc.level);
        if(gone&&up)stopRaise();
        if(!bound()||gone){if(phase!=0||priorView!=null||sceneLevel!=null)clear();return;}
        if(sceneLevel==null)sceneLevel=mc.level;
        if(priorView==null)priorView=mc.options.getCameraType();mc.options.setCameraType(CameraType.FIRST_PERSON);
        if(mc.screen instanceof AbstractContainerScreen<?>)mc.setScreen(null);
        if(phase>=3&&mc.level.getEntity(cameraId) instanceof LakePhoneCamera camera)mc.setCameraEntity(camera);
    }
    public static void clear(){
        Minecraft mc=Minecraft.getInstance();
        if(mc.getCameraEntity() instanceof LakePhoneCamera)mc.setCameraEntity(mc.player);
        if(priorView!=null)mc.options.setCameraType(priorView);priorView=null;
        sceneLevel=null;phase=0;cameraId=-1;lease=0;splashed=false;
    }
    @SubscribeEvent public static void input(MovementInputUpdateEvent event){
        if(!(bound()&&phase>=3)&&waking<=0)return;var input=event.getInput();input.forwardImpulse=0;input.leftImpulse=0;
        input.up=false;input.down=false;input.left=false;input.right=false;input.jumping=false;input.shiftKeyDown=false;
    }
    @SubscribeEvent public static void interact(InputEvent.InteractionKeyMappingTriggered event){if(bound()&&phase>=3){event.setCanceled(true);event.setSwingHand(false);}}
    /**
     * 0.4.201 (owner: "can you try to ensure the player can't see themselves in lake_canoe during the camera fall sequence?"):
     * while the view is the falling phone's, the reader is not in its shot. Their own body and the name over it go (the player
     * renderer draws both), and so does the first-person hand the game would still draw over the lens. Other readers stay.
     */
    static boolean filming(){return bound()&&phase>=3&&Minecraft.getInstance().getCameraEntity() instanceof LakePhoneCamera;}
    @SubscribeEvent public static void self(RenderPlayerEvent.Pre event){if(filming()&&event.getEntity()==Minecraft.getInstance().player)event.setCanceled(true);}
    /**
     * 0.4.769 (the owner: "hide the phone/ui when the player is recording? An animation of the player bringing the phone to their face
     * would be really cool."): when the recording starts the phone comes up from the hand to the face over half a second ({@link #RAISE}
     * ticks, eased in and out). It moves to the middle of the view, turns its screen square to the reader and over on its side for the
     * wide frame, and grows as it nears the eye; as it fills the view it dissolves into the viewfinder, which fades in over it (see the
     * overlay), and only then are the hand and the HUD gone. A recording that ends in the canoe lowers it the same way, back to the hand
     * and, once the hand is empty, down out of sight, as the game lowers anything it takes from a hand. Over the side, the tumble has it.
     * Distortion Effects scale the motion; at 0 the phone stays in the hand and only the fade is left (Comfort).
     */
    private static void raise(Minecraft mc){
        liftO=lift;var hand=mc.player.getMainHandItem();boolean phone=hand.is(DrownedTownRegistry.LAKE_PHONE.get());
        if(bound()&&phase==2){lift=Math.min(RAISE,lift+1);up=true;if(phone&&!ItemStack.matches(hand,held))held=hand.copy();return;}
        if(!up)return;
        if(lift>0)lift--;
        // Past the hand the phone sinks away; the game's own hand then comes up from below, as after any change of what it holds.
        else if(lift>-SINK&&!phone){if(--lift==-SINK)mc.gameRenderer.itemInHandRenderer.itemUsed(InteractionHand.MAIN_HAND);}
        else stopRaise();
    }
    private static void stopRaise(){up=false;lift=liftO=0;held=ItemStack.EMPTY;}
    /** Ticks into the raise, between ticks; below 0 while the lowered phone sinks out of sight. */
    static float height(float partial){return Mth.lerp(partial,liftO,lift);}
    static float ease(float x){x=Mth.clamp(x,0,1);return x*x*(3-2*x);}
    /** How far the viewfinder is in: over the last half of the raise, or over all of it when the phone does not move. */
    static float screen(float partial){float fx=Comfort.effects();return ease((height(partial)/RAISE-.5F*fx)/(1-.5F*fx));}
    @SubscribeEvent public static void hand(RenderHandEvent event){
        if(filming()||bound()&&phase>=3){event.setCanceled(true);return;}
        // The hand's equip drop as the raise begins, kept: the phone's footage is written into the item while it films, and each write
        // would otherwise dip the game's hand as if a new item had been taken up.
        if(!up){if(event.getHand()==InteractionHand.MAIN_HAND)restEquip=event.getEquipProgress();return;}
        float l=height(event.getPartialTick()),p=Mth.clamp(l/RAISE,0,1);
        // The other hand drops out of sight the way the game lowers a hand whose item changes, and stays down while the phone is up.
        if(event.getHand()!=InteractionHand.MAIN_HAND){if(p>=1)event.setCanceled(true);else event.getPoseStack().translate(0,-.6F*ease(p),0);return;}
        event.setCanceled(true);var mc=Minecraft.getInstance();var player=mc.player;
        ItemStack given=event.getItemStack(),stack=given.is(DrownedTownRegistry.LAKE_PHONE.get())?given:held;if(p>=1||player==null||stack.isEmpty())return;
        float fx=Comfort.effects(),m=ease(p)*fx,sink=Mth.clamp(-l/SINK,0,1),alpha=(1-ease((p-.6F*fx)/(1-.6F*fx)))*(1-(1-fx)*sink);if(alpha<.02F)return;
        boolean right=player.getMainArm()==HumanoidArm.RIGHT;int i=right?1:-1;var context=right?ItemDisplayContext.FIRST_PERSON_RIGHT_HAND:ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        // Where the game holds an item (ItemInHandRenderer#renderArmWithItem): the swing, the arm lowered by the equip progress (or by
        // the sink), and the swing's turn. At m=0 the phone is drawn exactly there, so the raise starts from the game's own pose.
        float swing=event.getSwingProgress(),root=Mth.sqrt(swing),arc=Mth.sin(root*Mth.PI),e=Math.min(1,restEquip+sink*fx);
        Vector3f arm=new Vector3f(i*(.56F-.4F*arc),-.52F-.6F*e+.2F*Mth.sin(root*Mth.PI*2),-.72F-.2F*Mth.sin(swing*Mth.PI));
        Quaternionf from=Axis.YP.rotationDegrees(i*(45-20*Mth.sin(swing*swing*Mth.PI))).mul(Axis.ZP.rotationDegrees(i*arc*-20)).mul(Axis.XP.rotationDegrees(arc*-80)).mul(Axis.YP.rotationDegrees(i*-45));
        // At the eye the item model's own first-person turn is undone, so the screen faces the reader, and the phone goes over on its
        // side (the sprite draws it leaning 20 degrees; 70 more lays it level). The phone's middle, not the item square's, comes to the
        // middle of the view: 0.3 out, a little high on the way, twice the size.
        var probe=new PoseStack();mc.getItemRenderer().getModel(stack,player.level(),player,0).applyTransform(context,probe,!right);var shown=probe.last().pose();
        Quaternionf model=shown.getUnnormalizedRotation(new Quaternionf());Vector3f middle=shown.transformPosition(new Vector3f(-.03F,.015F,0));
        Quaternionf turn=new Quaternionf(from).slerp(Axis.ZP.rotationDegrees(70).mul(new Quaternionf(model).conjugate()),m);
        float grow=1+m;Vector3f at=new Vector3f(middle).rotate(from).add(arm).lerp(new Vector3f(0,0,-.3F),m).add(0,Mth.sin(m*Mth.PI)*.05F,0).sub(new Vector3f(middle).mul(grow).rotate(turn));
        var pose=event.getPoseStack();pose.pushPose();pose.translate(at.x,at.y,at.z);pose.mulPose(turn);pose.scale(grow,grow,grow);
        MultiBufferSource buffers=alpha>=1?event.getMultiBufferSource():type->new Faded(event.getMultiBufferSource().getBuffer(type),alpha);
        mc.gameRenderer.itemInHandRenderer.renderItem(player,stack,context,!right,pose,buffers,event.getPackedLight());
        pose.popPose();
    }
    /** What passes through drawn at a share of its alpha (a held item's quads are drawn translucent). */
    private record Faded(VertexConsumer to,float alpha) implements VertexConsumer {
        @Override public VertexConsumer addVertex(float x,float y,float z){to.addVertex(x,y,z);return this;}
        @Override public VertexConsumer setColor(int r,int g,int b,int a){to.setColor(r,g,b,(int)(a*alpha));return this;}
        @Override public VertexConsumer setUv(float u,float v){to.setUv(u,v);return this;}
        @Override public VertexConsumer setUv1(int u,int v){to.setUv1(u,v);return this;}
        @Override public VertexConsumer setUv2(int u,int v){to.setUv2(u,v);return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){to.setNormal(x,y,z);return this;}
    }
    /**
     * 0.4.769 (the owner: "hide the phone/ui when the player is recording?"): once the phone is at the face, and on through the dropped
     * phone's view, the screen is the phone's: no hotbar, health, food, armor, air, experience, mount health, jump meter, held item's
     * name or effect icons, and no crosshair (the viewfinder has its own center marks). The action bar, chat, titles and subtitles stay.
     */
    private static final java.util.Set<ResourceLocation> PHONE_HUD=java.util.Set.of(VanillaGuiLayers.HOTBAR,VanillaGuiLayers.PLAYER_HEALTH,VanillaGuiLayers.FOOD_LEVEL,VanillaGuiLayers.ARMOR_LEVEL,
        VanillaGuiLayers.AIR_LEVEL,VanillaGuiLayers.VEHICLE_HEALTH,VanillaGuiLayers.JUMP_METER,VanillaGuiLayers.EXPERIENCE_BAR,VanillaGuiLayers.EXPERIENCE_LEVEL,VanillaGuiLayers.SELECTED_ITEM_NAME,
        VanillaGuiLayers.EFFECTS,VanillaGuiLayers.CROSSHAIR);
    static boolean viewing(float partial){return bound()&&(phase>=3||height(partial)>=RAISE);}
    @SubscribeEvent public static void hud(RenderGuiLayerEvent.Pre event){if(PHONE_HUD.contains(event.getName())&&viewing(event.getPartialTick().getGameTimeDeltaPartialTick(false)))event.setCanceled(true);}
    @SubscribeEvent public static void angles(ViewportEvent.ComputeCameraAngles event){
        if(!bound()||phase<3)return;float t=sinceDrop((float)event.getPartialTick());
        if(t<TUMBLE){
            // Over and over as it falls: the sky, the canoe's side, the water, and the sky again.
            // 0.4.271: the spin and the swing follow Distortion Effects; the fall itself, sky to water, does not (Comfort).
            float k=Math.max(0,t)/TUMBLE,fx=Comfort.effects();event.setYaw((Mth.lerp(k,0,-310)+Mth.sin(t*.9F)*20)*fx);event.setPitch(Mth.lerp(k*k,20,-88)+Mth.sin(t*.7F)*55*(1-k)*fx);event.setRoll((Mth.lerp(k,0,520)*fx)%360);
            return;
        }
        // Lying on its back in the water, rocked by what is left of the wake.
        float s=t-TUMBLE,fx=Comfort.effects();event.setYaw(Mth.sin(s*.031F)*4*fx);event.setPitch(-88+Mth.sin(s*.047F)*1.5F*fx);event.setRoll((3+Mth.sin(s*.053F)*2.5F)*fx);
    }

    /** The phone's viewfinder, shared by the overlay and the native proof: frame corners, REC, timecode, battery, grain. */
    static void viewfinder(GuiGraphics g,Font font,int w,int h,int ticks,boolean wet){Cells.draw(g,()->{
        int bar=Math.max(10,h/16);g.fill(0,0,w,bar,0x8C050709);g.fill(0,h-bar,w,h,0x8C050709);
        int inset=Math.max(14,w/28),arm=Math.max(10,w/40),c=0xD8F2F0EA;
        for(int sx:new int[]{-1,1})for(int sy:new int[]{-1,1}){int x=sx<0?inset:w-inset,y=sy<0?bar+inset/2:h-bar-inset/2;
            g.fill(Math.min(x,x-sx*arm),y,Math.max(x,x-sx*arm)+1,y+1,c);g.fill(x,Math.min(y,y-sy*arm),x+1,Math.max(y,y-sy*arm)+1,c);}
        int cx=w/2,cy=h/2;for(int sx:new int[]{-1,1})for(int sy:new int[]{-1,1}){g.fill(cx+sx*12,cy+sy*9,cx+sx*7,cy+sy*9+(sy>0?1:-1),0x90F2F0EA);g.fill(cx+sx*12,cy+sy*9,cx+sx*12+(sx>0?1:-1),cy+sy*4,0x90F2F0EA);}
        boolean dot=(ticks/10)%2==0;int top=(bar-8)/2;
        if(dot)g.fill(12,top+1,18,top+7,0xFFE0453A);
        g.drawString(font,"REC",22,top,wet?0xFFACB1AB:0xFFF0EDE6,false);
        String time=String.format(java.util.Locale.ROOT,"00:00:%02d:%02d",ticks/20,(ticks%20)*3/2);g.drawString(font,time,cx-font.width(time)/2,top,0xFFF0EDE6,false);
        int bx=w-34;g.fill(bx,top+1,bx+18,top+8,0xFFF0EDE6);g.fill(bx+1,top+2,bx+17,top+7,0xFF101214);g.fill(bx+2,top+3,bx+11,top+6,0xFFF0EDE6);g.fill(bx+18,top+3,bx+20,top+6,0xFFF0EDE6);
        g.drawString(font,"NIGHT  ISO 6400",12,h-bar+(bar-8)/2,0xB8F0EDE6,false);String q=wet?"LENS WET":"1080p 30";g.drawString(font,q,w-12-font.width(q),h-bar+(bar-8)/2,wet?0xFFE0B04A:0xB8F0EDE6,false);
        // Night grain: a scatter of faint specks, new every frame.
        var random=java.util.concurrent.ThreadLocalRandom.current();for(int i=0;i<60;i++){int x=random.nextInt(w),y=random.nextInt(h);g.fill(x,y,x+1,y+1,(random.nextBoolean()?0x22FFFFFF:0x22000000));}
    });}
    /** The view from under the water: a teal dark, and the moon above broken into drifting bands. */
    static void waterline(GuiGraphics g,int w,int h,float t){Cells.draw(g,()->{
        g.fillGradient(0,0,w,h,0x30163A44,0x7A031015);
        int cx=w/2+(int)(Mth.sin(t*.031F)*6),cy=(int)(h*.36F),r=Math.max(10,h/12);
        for(int y=-r*2;y<=r*2;y++){float d=Math.abs(y)/(r*2F);int half=(int)(Math.sqrt(Math.max(0,1-d*d))*r*2);int shift=(int)(Mth.sin(t*.22F+y*.31F)*3);g.fill(cx-half+shift,cy+y,cx+half+shift,cy+y+1,0x1CC8E0E0);}
        for(int y=-r;y<=r;y++){float d=Math.abs(y)/(float)r;int half=(int)(Math.sqrt(Math.max(0,1-d*d))*r);float wave=Mth.sin(t*.25F+y*.42F);int shift=(int)(wave*3.5F);
            int alpha=(int)(150+60*Mth.sin(t*.13F+y*.2F));if((y+((int)t/3))%5==0)continue;g.fill(cx-half+shift,cy+y,cx+half+shift,cy+y+1,(alpha<<24)|0xE9EED8);}
        for(int i=0;i<5;i++){int y=(int)(h*.15F+i*h*.12F+Mth.sin(t*.05F+i)*4);int x0=(int)(w*.1F+Mth.sin(t*.04F+i*2)*20);g.fill(x0,y,x0+w/3,y+1,0x10E0F0F0);}
    });}
    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Overlay {
        @SubscribeEvent public static void register(RegisterGuiLayersEvent event){
            event.registerAboveAll(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"lake_phone"),(g,delta)->{
                int w=g.guiWidth(),h=g.guiHeight();var mc=Minecraft.getInstance();
                if(waking>0){float k=waking/(float)WAKE;g.fill(0,0,w,h,((int)(Mth.clamp(k*1.3F,0,1)*255)<<24)|0x020405);
                    int edge=(int)(h*.35F*k);Cells.draw(g,()->{for(int i=0;i<edge;i+=2){int a=(int)(140*k*(1-i/(float)Math.max(1,edge)));g.fill(0,i,w,i+2,(a<<24)|0x02080A);g.fill(0,h-i-2,w,h-i,(a<<24)|0x02080A);}});return;}
                if(!bound()&&!up)return;float partial=delta.getGameTimeDeltaPartialTick(false),t=sinceDrop(partial);
                if(phase>=3&&t>TUMBLE*.5F)waterline(g,w,h,t);
                // The dark that comes and goes as it turns over; held at its middle, steady, with the setting at nothing (0.4.826).
                if(phase>=3&&t<TUMBLE)g.fill(0,0,w,h,((int)(57+(90*Mth.abs(Mth.sin(t*.8F))-57)*Comfort.effects())<<24)|0x0A1C24);
                // 0.4.769: in the canoe the viewfinder comes in over the raised phone as it fills the view, and goes as it is lowered.
                float in=phase>=3?1:screen(partial);if(in<.01F)return;
                if(in<1)g.setColor(1,1,1,in);viewfinder(g,mc.font,w,h,elapsed,phase>=3);if(in<1){g.flush();g.setColor(1,1,1,1);}
            });
        }
    }
}
