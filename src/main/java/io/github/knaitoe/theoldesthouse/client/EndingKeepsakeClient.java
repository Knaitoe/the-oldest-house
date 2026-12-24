package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.EndingKeepsakes;
import io.github.knaitoe.theoldesthouse.labyrinth.PocketSilver;
import io.github.knaitoe.theoldesthouse.labyrinth.RedSpool;
import io.github.knaitoe.theoldesthouse.network.EndingKeepsakePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.EXTEfx;

/**
 * 0.4.816, the finale's keepsakes on their keeper's own screen (EndingKeepsakes):
 * <ul>
 * <li>The fuse's silence is two-way. While it deadens them, everything they hear is low-passed and quieter (DeadenedChannelMixin), and
 * they hear nothing of monsters or animals, nor any other player's sounds: no hiss, no bowstring, no footsteps.</li>
 * <li>The twine's fee: their eyes held at a crawl's height for a moment, and the worn thing's name struck through in red.</li>
 * <li>The mirror fragment: whoever looks through it casts no shadow, on anyone's screen (KingShadowMixin); and on theirs, other players
 * and tame animals look back at a point a yard to their left.</li>
 * </ul>
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class EndingKeepsakeClient {
    /** Three feet, as near as a block allows. */
    public static final double ASIDE=.9;
    private static volatile boolean deadened;
    private static volatile int lowpass=-2;
    private static int crawl;private static LocalPlayer crawler;
    private EndingKeepsakeClient(){}

    public static void accept(EndingKeepsakePayload p){
        if(p.what()==EndingKeepsakePayload.DEADENED)deadened=p.value()>0;
        else if(p.what()==EndingKeepsakePayload.LIE)PeopleLightsSleep.accept(p.value());
        else if(p.what()==EndingKeepsakePayload.CRAWL){var player=Minecraft.getInstance().player;if(player==null)return;
            if(player.getForcedPose()==null||player.getForcedPose()==Pose.SWIMMING){crawler=player;crawl=p.value();player.setForcedPose(Pose.SWIMMING);player.setPose(Pose.SWIMMING);player.refreshDimensions();}}
    }
    public static boolean deadened(){return deadened;}

    // ------------------------------------------------------------------ the fuse: plaster over the ears

    /** The filter every channel should carry now: the low-pass while deadened, none (0) otherwise; 0 too where it cannot be made. */
    public static int filter(){
        if(!deadened)return 0;
        if(lowpass==-2){try{
            long device=ALC10.alcGetContextsDevice(ALC10.alcGetCurrentContext());
            if(device==0||!ALC10.alcIsExtensionPresent(device,"ALC_EXT_EFX")){lowpass=0;}
            else{int f=EXTEfx.alGenFilters();EXTEfx.alFilteri(f,EXTEfx.AL_FILTER_TYPE,EXTEfx.AL_FILTER_LOWPASS);EXTEfx.alFilterf(f,EXTEfx.AL_LOWPASS_GAIN,.55F);EXTEfx.alFilterf(f,EXTEfx.AL_LOWPASS_GAINHF,.04F);lowpass=AL10.alGetError()==AL10.AL_NO_ERROR?f:0;}
        }catch(Throwable t){lowpass=0;}}
        return Math.max(0,lowpass);
    }
    public static void apply(int source,int filter){
        try{AL10.alSourcei(source,EXTEfx.AL_DIRECT_FILTER,filter==0?EXTEfx.AL_FILTER_NULL:filter);AL10.alGetError();}catch(Throwable ignored){}
    }
    /** What gives a creature away is not heard at all; another player only when they are right on top of them. */
    @SubscribeEvent public static void sound(PlaySoundEvent e){
        if(!deadened||e.getSound()==null)return;var s=e.getSound();var me=Minecraft.getInstance().player;
        if(s.getSource()==SoundSource.HOSTILE||s.getSource()==SoundSource.NEUTRAL){e.setSound(null);return;}
        if(s.getSource()==SoundSource.PLAYERS&&me!=null&&!s.isRelative()&&me.distanceToSqr(s.getX(),s.getY(),s.getZ())>2.25)e.setSound(null);
    }

    // ------------------------------------------------------------------ the twine's fee

    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        if(crawler==null)return;var mc=Minecraft.getInstance();
        if(--crawl<=0||mc.player!=crawler||!crawler.isAlive()){if(crawler.getForcedPose()==Pose.SWIMMING){crawler.setForcedPose(null);crawler.refreshDimensions();}crawler=null;crawl=0;}
    }
    @SubscribeEvent public static void tooltip(ItemTooltipEvent e){
        var data=e.getItemStack().get(DataComponents.CUSTOM_DATA);if(data==null||!data.copyTag().getBoolean(RedSpool.HELD)||e.getToolTip().isEmpty())return;
        e.getToolTip().set(0,e.getToolTip().get(0).copy().withStyle(Style.EMPTY.withStrikethrough(true).withColor(0xA83838)));
    }
    @SubscribeEvent public static void left(ClientPlayerNetworkEvent.LoggingOut e){deadened=false;crawler=null;crawl=0;}

    // ------------------------------------------------------------------ the mirror fragment

    /** Whoever is looking through their own fragment has no shadow. */
    public static boolean shadowless(Entity e){return e instanceof Player p&&PocketSilver.peering(p);}
    private static float yRot,yRotO,xRot,xRotO,body,bodyO;private static LivingEntity turned;
    /** Through the glass, others look back at a point a yard to the keeper's left. Drawn on the keeper's screen only. */
    @SubscribeEvent public static void before(RenderLivingEvent.Pre<?,?> e){
        var me=Minecraft.getInstance().player;LivingEntity them=e.getEntity();
        if(me==null||them==me||!PocketSilver.peering(me)||!(them instanceof Player||them instanceof TamableAnimal pet&&pet.isTame()))return;
        float partial=e.getPartialTick();Vec3 eye=me.getEyePosition(partial),look=me.getViewVector(partial);
        Vec3 left=new Vec3(look.z,0,-look.x);if(left.lengthSqr()<1e-6)left=Vec3.directionFromRotation(0,me.getViewYRot(partial)-90);left=left.normalize();
        Vec3 point=eye.add(left.scale(ASIDE)),from=them.getEyePosition(partial),d=point.subtract(from);
        float yaw=(float)(Mth.atan2(d.z,d.x)*Mth.RAD_TO_DEG)-90F,pitch=(float)(-(Mth.atan2(d.y,Math.sqrt(d.x*d.x+d.z*d.z))*Mth.RAD_TO_DEG));
        turned=them;yRot=them.yHeadRot;yRotO=them.yHeadRotO;xRot=them.getXRot();xRotO=them.xRotO;body=them.yBodyRot;bodyO=them.yBodyRotO;
        // Keep the head within its turn of the body, as a real look would.
        float from0=them.yBodyRot,to=from0+Mth.clamp(Mth.wrapDegrees(yaw-from0),-75,75);
        them.yHeadRot=to;them.yHeadRotO=to;them.setXRot(pitch);them.xRotO=pitch;
    }
    @SubscribeEvent public static void after(RenderLivingEvent.Post<?,?> e){
        if(turned==null||e.getEntity()!=turned)return;var them=turned;turned=null;
        them.yHeadRot=yRot;them.yHeadRotO=yRotO;them.setXRot(xRot);them.xRotO=xRotO;them.yBodyRot=body;them.yBodyRotO=bodyO;
    }
}
