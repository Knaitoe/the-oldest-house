package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.LowryBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.LowryCoach;
import io.github.knaitoe.theoldesthouse.labyrinth.LowryRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.LowryRide;
import io.github.knaitoe.theoldesthouse.labyrinth.LowrySite;
import io.github.knaitoe.theoldesthouse.labyrinth.NovelRooms;
import io.github.knaitoe.theoldesthouse.network.LowryRidePayload;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * 0.4.770, Until Evening: the night coach's ride as this reader last heard it (LowryRidePayload), and what it looks and sounds like.
 * Everything is placed from the payload's coach: the snow closing in (fog, white over the change of coach), the road going by the
 * windows (a snow pole every sixteen blocks, banks every seven, coming out of the fog ahead), the headlights on the snow in front,
 * the snow falling and, on the road, carried past, and the engine, the wind and, in the waiting room, the lights. All of it stops when
 * the reader leaves the place or logs out.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class LowryRideClient {
    private LowryRideClient(){}
    @Nullable private static LowryRidePayload ride;
    /** When the last payload came, so a reader still being moved in is not taken for one who has left. */
    private static long received;
    public static void accept(LowryRidePayload p){ride=p;var mc=Minecraft.getInstance();received=mc.level==null?0:mc.level.getGameTime();}
    @Nullable public static LowryRidePayload ride(){return ride;}

    /** Outdoors at Lowry: the blizzard close; aboard: a little further, out of the windows; white over the change of coach. */
    static final float OUT_END=14,RIDING_END=20,WHITE_END=1.5F;
    static final float[] OUT_COLOR={.16F,.18F,.22F},WHITE_COLOR={.82F,.84F,.88F};
    /** 0.4.777: the road out, by day: a grey sky over the snow, and further to see. */
    static final float[] DAY_COLOR={.66F,.70F,.76F};static final float DAY_END=36;
    private enum Fog{NONE,OUTSIDE,RIDING}
    private static Fog fog=Fog.NONE;
    /** The leg and distance as of this tick; the frame carries the distance on by the speed. */
    private static LowryRide.Leg leg=LowryRide.Leg.TO_KIOSK;private static int legTicks,sinceShut=-1;private static double distance,speed;
    private static Loop engine,idle,wind,hum;

    static LowryRide.Leg leg(LowryRidePayload r){var all=LowryRide.Leg.values();return all[Mth.clamp(r.leg(),0,all.length-1)];}
    static BlockPos origin(char coach){return coach=='K'?LowrySite.K:coach=='B'?LowrySite.B:LowrySite.R;}
    /** The place's corner, from the coach the ride is in. */
    static BlockPos base(LowryRidePayload r){return r.coachOrigin().subtract(origin(leg(r).coach()));}
    private static boolean inPlace(BlockPos b,Vec3 at){
        return new AABB(b.getX()+LowrySite.WEST,b.getY()+LowrySite.BOTTOM,b.getZ()+LowrySite.NORTH,b.getX()+LowrySite.EAST+1,b.getY()+LowrySite.TOP+1,b.getZ()+LowrySite.SOUTH+1).contains(at);
    }

    private static void clear(){
        ride=null;fog=Fog.NONE;var mc=Minecraft.getInstance();
        for(var l:new Loop[]{engine,idle,wind,hum})if(l!=null)mc.getSoundManager().stop(l);
        engine=idle=wind=hum=null;inBuilding=false;
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();var r=ride;
        if(r==null)return;
        if(mc.level==null||mc.player==null||!mc.level.dimension().equals(NovelRooms.dimension(LabyrinthPlace.UNTIL_EVENING))){clear();return;}
        var b=base(r);var me=mc.player;long now=mc.level.getGameTime();
        if(!inPlace(b,me.position())){if(now-received>40)clear();return;}
        leg=leg(r);legTicks=(int)Mth.clamp(now-r.legStart(),0,Integer.MAX_VALUE);sinceShut=r.doorShutAt()<0?-1:(int)Mth.clamp(now-r.doorShutAt(),0,Integer.MAX_VALUE);
        speed=LowryRide.speed(leg,legTicks);distance=LowryRide.distance(leg,legTicks);
        float white=white();
        boolean aboard=LowryCoach.aboard(r.coachOrigin(),me.position());
        var eye=BlockPos.containing(me.getEyePosition());boolean outdoors=mc.level.canSeeSky(eye);
        boolean waiting=LowrySite.WAITING_ROOM.move(Vec3.atLowerCornerOf(b)).contains(me.position());
        fog=aboard?Fog.RIDING:outdoors||nearOpenDoorway(eye)?Fog.OUTSIDE:Fog.NONE;
        // 0.4.776: from day 17 the power is gone, and the lights with their hum (LowryFire), until the bay doors open on day 19 (0.4.777).
        boolean bay=LowrySite.BAY.move(Vec3.atLowerCornerOf(b)).contains(me.position());
        sounds(mc,aboard,outdoors,waiting&&(r.day()<6||r.doors()),white,r.evening()||r.watch(),r.doors()?bay?.35F:waiting?.12F:0:0);
        // 0.4.777: nothing falls on the road out.
        if(leg!=LowryRide.Leg.OUT)snow(mc,r,aboard,outdoors);
        speaker(mc,r,now,LowrySite.building(me.position().subtract(Vec3.atLowerCornerOf(b))));
    }

    // ------------------------------------------------------------------ at nothing
    /** 0.4.774: how far the view's edges have closed in, eased toward closed while the reader's bar reads nothing at Lowry (LowryHunger). */
    private static float faint;
    @SubscribeEvent public static void faintTick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();
        boolean at=ride!=null&&mc.player!=null&&mc.level!=null&&mc.level.dimension().equals(NovelRooms.dimension(LabyrinthPlace.UNTIL_EVENING))
            &&mc.player.isAlive()&&mc.player.getFoodData().getFoodLevel()==0;
        faint+=((at?1F:0F)-faint)*.03F;if(faint<.002F)faint=0;
        // 0.4.775: keeping the watch, the lights are low.
        boolean watch=ride!=null&&ride.watch()&&mc.level!=null&&mc.level.dimension().equals(NovelRooms.dimension(LabyrinthPlace.UNTIL_EVENING));
        low+=((watch?1F:0F)-low)*.08F;if(low<.002F)low=0;
    }
    /** 0.4.775: how low the lights are, eased toward low while this reader keeps a watch night. */
    private static float low;
    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Faint {
        private static final net.minecraft.resources.ResourceLocation VIGNETTE=net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/misc/vignette.png");
        /** The edges of the view closing in, darker than the game's own vignette, under the HUD. */
        @SubscribeEvent public static void register(net.neoforged.neoforge.client.event.RegisterGuiLayersEvent event){
            event.registerBelowAll(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"lowry_faint"),(g,delta)->{
                // 0.4.775: the watch night's low lights, a dim over the whole view.
                if(low>0)g.fill(0,0,g.guiWidth(),g.guiHeight(),((int)(low*.62F*255)<<24));
                if(faint<=0)return;int w=g.guiWidth(),h=g.guiHeight();float dark=.85F*faint;
                com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();com.mojang.blaze3d.systems.RenderSystem.depthMask(false);com.mojang.blaze3d.systems.RenderSystem.enableBlend();
                com.mojang.blaze3d.systems.RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ZERO,com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR);
                g.setColor(dark,dark,dark,1F);g.blit(VIGNETTE,0,0,-90,0F,0F,w,h,w,h);g.setColor(1F,1F,1F,1F);
                com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();com.mojang.blaze3d.systems.RenderSystem.disableBlend();com.mojang.blaze3d.systems.RenderSystem.depthMask(true);com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
            });
        }
    }

    // ------------------------------------------------------------------ the loudspeaker
    /** 0.4.772: whether this reader is in the building, and which announcement's chime and voice they have heard. */
    private static boolean inBuilding,registered;private static long chimed=-1,voiced=-1;
    /** The chime as the loudspeaker begins, and the voice after it, both heard only in the building; an announcement made before this
     * reader came in is not played. */
    private static void speaker(Minecraft mc,LowryRidePayload r,long now,boolean inside){
        if(!registered){SpeechCaptions.voices(LowryRideClient::voices);registered=true;}
        inBuilding=inside;long at=r.spokeAt();if(at<0)return;long since=now-at;
        if(since>io.github.knaitoe.theoldesthouse.labyrinth.UntilEvening.CHIME+io.github.knaitoe.theoldesthouse.labyrinth.UntilEvening.SPEAKING){chimed=voiced=at;return;}
        if(!inside)return;
        if(chimed!=at){chimed=at;play(mc,LowryRegistry.CHIME.get());}
        if(voiced!=at&&since>=io.github.knaitoe.theoldesthouse.labyrinth.UntilEvening.CHIME){voiced=at;play(mc,LowryRegistry.SPEAKER.get());}
    }
    private static void play(Minecraft mc,SoundEvent e){
        mc.getSoundManager().play(new net.minecraft.client.resources.sounds.SimpleSoundInstance(e.getLocation(),SoundSource.AMBIENT,1F,1F,SoundInstance.createUnseededRandom(),false,0,SoundInstance.Attenuation.NONE,0,0,0,true));
    }
    /** The announcement's words, captioned as a voice from overhead while it is spoken, for a reader in the building. */
    private static java.util.List<SpeechCaptions.Voice> voices(){
        var r=ride;var mc=Minecraft.getInstance();if(r==null||mc.level==null||mc.player==null||r.spokeAt()<0||!inBuilding)return java.util.List.of();
        long since=mc.level.getGameTime()-r.spokeAt();var line=io.github.knaitoe.theoldesthouse.labyrinth.LowryTexts.speaker(r.day());
        int chime=io.github.knaitoe.theoldesthouse.labyrinth.UntilEvening.CHIME;
        if(line==null||since<chime||since>chime+io.github.knaitoe.theoldesthouse.labyrinth.UntilEvening.SPEAKING)return java.util.List.of();
        return java.util.List.of(new SpeechCaptions.Voice(mc.player.getEyePosition().add(0,2,0),io.github.knaitoe.theoldesthouse.labyrinth.LowryTexts.SPEAKER_WHO,net.minecraft.network.chat.Component.literal(line)));
    }

    /** An open way out within two blocks: a bay door rolled up, the front leaf or a coach's door standing open. */
    private static boolean nearOpenDoorway(BlockPos eye){
        var l=Minecraft.getInstance().level;
        for(var at:BlockPos.betweenClosed(eye.offset(-2,-2,-2),eye.offset(2,2,2))){
            var s=l.getBlockState(at);
            if(LowryBlock.is(s,LowryBlock.Kind.BAY_DOOR)&&LowryBlock.stage(s)==0)return true;
            if((LowryBlock.is(s,LowryBlock.Kind.FRONT_LEAF)||LowryBlock.is(s,LowryBlock.Kind.FRONT_DOOR))&&LowryBlock.stage(s)==1)return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ sound
    /** One looping sound at the listener, easing toward the loudness and pitch it is asked for, and stopping once it has faded out. */
    static final class Loop extends KeptLoop {
        float want,wantPitch=1F;
        Loop(SoundEvent e,SoundSource s,float pitch){super(e,s);volume=.001F;this.pitch=pitch;wantPitch=pitch;}
        @Override public boolean canStartSilent(){return true;}
        @Override public void tick(){volume=Math.max(0,volume+(want-volume)*.12F);pitch+=(wantPitch-pitch)*.2F;if(want<=0&&volume<.003F)stop();}
    }
    /** A loop started only once it is to be heard, so its subtitle comes when it does. */
    @Nullable static Loop loop(Minecraft mc,@Nullable Loop l,SoundEvent e,SoundSource s,float want,float pitch){
        if(l==null||l.lost()){if(want<=0)return null;l=new Loop(e,s,pitch);mc.getSoundManager().play(l);}
        l.want=want;l.wantPitch=pitch;return l;
    }
    /** The engine pulling while the coach moves, idling while it stands with the reader aboard (0.4.777: or, at {@code running}, heard from
     * the bay or the waiting room while B runs at the doors); the wind aboard and out in it; the lights' hum in the waiting room, which
     * drops, quieter and lower, in the day's evening (0.4.772). */
    private static void sounds(Minecraft mc,boolean aboard,boolean outdoors,boolean waiting,float white,boolean evening,float running){
        float pull=Mth.clamp((float)(speed-.05)/.15F,0,1);
        engine=loop(mc,engine,LowryRegistry.ENGINE.get(),SoundSource.BLOCKS,aboard&&speed>.05?.7F*pull:0,.8F+(float)speed/2);
        idle=loop(mc,idle,LowryRegistry.IDLE.get(),SoundSource.BLOCKS,aboard?.45F*(1-pull):running,1F);
        wind=loop(mc,wind,LowryRegistry.WIND.get(),SoundSource.AMBIENT,aboard?.3F+.4F*white:outdoors?.75F+.25F*white:0,.9F+.2F*(float)(speed/LowryRide.CRUISE));
        hum=loop(mc,hum,LowryRegistry.HUM.get(),SoundSource.AMBIENT,waiting&&!outdoors?(evening?.14F:.3F):0,evening?.82F:1F);
    }

    // ------------------------------------------------------------------ snow
    /** About forty flakes a tick within ten blocks wherever the sky is open, more in the headlights; on the road they are carried past. */
    private static void snow(Minecraft mc,LowryRidePayload r,boolean aboard,boolean outdoors){
        if(!aboard&&!outdoors)return;var l=mc.level;var me=mc.player;var rnd=l.random;double drift=aboard?speed:.02;
        for(int i=0;i<40;i++){
            double x=me.getX()+(rnd.nextDouble()*2-1)*10,y=me.getY()-1+rnd.nextDouble()*7,z=me.getZ()+(rnd.nextDouble()*2-1)*10;
            if(l.canSeeSky(BlockPos.containing(x,y,z)))l.addParticle(ParticleTypes.SNOWFLAKE,x,y,z,(rnd.nextDouble()-.5)*.03,-.02,drift);
        }
        var o=r.coachOrigin();
        for(int i=0;i<12;i++){
            double x=o.getX()-2.5+rnd.nextDouble()*6,y=o.getY()-1+rnd.nextDouble()*3,z=o.getZ()-16-rnd.nextDouble()*18;
            if(l.canSeeSky(BlockPos.containing(x,y,z)))l.addParticle(ParticleTypes.SNOWFLAKE,x,y,z,(rnd.nextDouble()-.5)*.03,-.02,drift);
        }
    }

    // ------------------------------------------------------------------ fog
    /** 0.4.795: in the snow past the cut it is all white (LowrySnowClient). */
    private static float white(){return ride==null?0:LowrySnowClient.active()?1:(float)LowryRide.whiteout(leg,legTicks,sinceShut);}
    @SubscribeEvent public static void fog(ViewportEvent.RenderFog e){
        // 0.4.795: the snow past the cut closes in by how far they have walked (LowrySnowClient).
        if(LowrySnowClient.active()){float end=LowrySnowClient.fogEnd(OUT_END);e.setNearPlaneDistance(0);e.setFarPlaneDistance(e.getMode()==FogRenderer.FogMode.FOG_SKY?end*.5F:end);e.setCanceled(true);return;}
        if(fog==Fog.NONE||ride==null)return;
        float w=white();float end=Mth.lerp(w,leg==LowryRide.Leg.OUT?DAY_END:fog==Fog.RIDING?RIDING_END:OUT_END,WHITE_END);
        e.setNearPlaneDistance(0);e.setFarPlaneDistance(e.getMode()==FogRenderer.FogMode.FOG_SKY?end*.5F:end);e.setCanceled(true);
    }
    @SubscribeEvent public static void fog(ViewportEvent.ComputeFogColor e){
        if(LowrySnowClient.active()){e.setRed(WHITE_COLOR[0]);e.setGreen(WHITE_COLOR[1]);e.setBlue(WHITE_COLOR[2]);return;}
        if(fog==Fog.NONE||ride==null)return;float w=white();var c=leg==LowryRide.Leg.OUT?DAY_COLOR:OUT_COLOR;
        e.setRed(Mth.lerp(w,c[0],WHITE_COLOR[0]));e.setGreen(Mth.lerp(w,c[1],WHITE_COLOR[1]));e.setBlue(Mth.lerp(w,c[2],WHITE_COLOR[2]));
    }

    // ------------------------------------------------------------------ the road and the lights
    static final int POLE_EVERY=16,BANK_EVERY=7,FROM=-60,TO=30;
    /** The outside of the coach's front wall, where the windshield stands on the dash; the headlights shine on from its foot. */
    static final int WINDSHIELD_FOOT=-16;
    /** Where one of a row of things spaced {@code every} apart stands, {@code d} blocks into the drive: they come out of the fog at
     * {@code FROM} ahead of the coach's rear wall and go by toward the back, and are drawn up to {@code TO} behind it. */
    static double along(int j,int every,int count,double d){return FROM+((j*every+d)%(every*count));}
    @SubscribeEvent public static void draw(RenderLevelStageEvent e){
        // 0.4.827: with the people, when the camera's turn is on the shared matrix. Drawn after the cut-out blocks the road came at the
        // reader from wherever they looked, and not past the coach's windows.
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES)return;
        var r=ride;var mc=Minecraft.getInstance();if(r==null||mc.level==null)return;
        var o=r.coachOrigin();var cam=e.getCamera().getPosition();var pose=e.getPoseStack();var buffers=mc.renderBuffers().bufferSource();
        float partial=e.getPartialTick().getGameTimeDeltaPartialTick(false);
        if(leg==LowryRide.Leg.TO_KIOSK||leg==LowryRide.Leg.TO_LOWRY||leg==LowryRide.Leg.OUT){
            double d=distance+speed*partial;int light=LevelRenderer.getLightColor(mc.level,o.offset(6,0,-8));
            var pole=LowryBlock.of(LowryBlock.Kind.SNOW_POLE,Direction.NORTH,0);
            int poles=(TO-FROM)/POLE_EVERY+1,banks=(TO-FROM)/BANK_EVERY+1;
            for(int j=0;j<poles;j++){double z=along(j,POLE_EVERY,poles,d);if(z<=TO)block(mc,pose,buffers,cam,pole,o.getX()+6,o.getY()-1,o.getZ()+z,light);}
            for(int j=0;j<banks;j++){double z=along(j,BANK_EVERY,banks,d);if(z>TO)continue;
                for(int side:new int[]{-6,7})for(int k=0;k<2;k++){
                    int layers=4+Math.floorMod(j*3+side+k*2,5);
                    block(mc,pose,buffers,cam,Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS,layers),o.getX()+side,o.getY()-1,o.getZ()+z+k,light);
                }
            }
        }
        // The headlights: two beams on the snow from the windshield's foot, eighteen blocks on; 0.4.777: none by day, on the road out.
        float y=(float)(o.getY()-1+.03-cam.y),near=(float)(o.getZ()+WINDSHIELD_FOOT-cam.z),far=near-18;
        if(leg!=LowryRide.Leg.OUT)for(int side=-1;side<=1;side+=2){
            float x0=(float)(o.getX()+(side<0?-2:1)-cam.x),x1=(float)(o.getX()+(side<0?0:3)-cam.x);
            StateRouteRenderer.flat(pose,buffers,"beam",x0,far,x1,near,y,.5F);
        }
        buffers.endBatch(Sheets.cutoutBlockSheet());buffers.endBatch(RenderType.entityTranslucentEmissive(StateRouteRenderer.texture("beam")));
    }
    private static void block(Minecraft mc,com.mojang.blaze3d.vertex.PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,Vec3 cam,net.minecraft.world.level.block.state.BlockState s,double x,double y,double z,int light){
        pose.pushPose();pose.translate(x-cam.x,y-cam.y,z-cam.z);
        mc.getBlockRenderer().renderSingleBlock(s,pose,buffers,light,OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** Logging out ends any House fade still held (one who lay down across the chairs and quit was left in its ten minutes of dark when
     * they came back; the final review of part 3). */
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){clear();HouseFadeState.clear();}
    /** Lying across Lowry's chairs, the House's fade is the dark. The game's own sleep overlay, which holds the screen near black for as
     * long as a sleeper lies there, morning included, is not drawn (the final review of part 3). */
    @SubscribeEvent public static void sleepOverlay(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre e){
        if(!e.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.SLEEP_OVERLAY))return;
        var mc=Minecraft.getInstance();if(mc.player!=null&&LowryBlock.lying(mc.player))e.setCanceled(true);
    }
}
