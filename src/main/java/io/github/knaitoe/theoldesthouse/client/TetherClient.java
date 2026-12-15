package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherClip;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherClipItem;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherSky;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherReel;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherSite;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherSound;
import io.github.knaitoe.theoldesthouse.labyrinth.BodyLoss;
import io.github.knaitoe.theoldesthouse.house.PortraitProfile;
import io.github.knaitoe.theoldesthouse.network.TetherClipPayload;
import io.github.knaitoe.theoldesthouse.network.TetherPayload;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

/**
 * 0.4.779, Tether as the reader's own client has it (docs/TETHER_0_4_779.md): inside the suit. Every sound that was playing stops at
 * the door and every new one is dropped but the breathing, beat four's growl and the menu's clicks (labyrinth.TetherSound); the
 * breathing plays close and steady, for this reader alone; and in first person the visor's rim is drawn over the screen. The visor is
 * drawn at full strength whatever the comfort settings: the scene needs it seen. Over it all, Tether's sky (labyrinth.TetherSky): black,
 * the yard's stars but those in the gap, and Earth; the fog is black and kept back past the hull's far end.
 * <p>
 * 0.4.780 (docs/TETHER_0_4_780.md), from the reader's own state (network.TetherPayload): the breathing quickens at the walk's end and
 * stops when the reel takes them (TetherReel.breath); the growl, close, in both ears alike; on the hull, the movement keys move the
 * reader hand over hand along the rail, their hands drawn reaching for it; the lines, the second one out into the gap and then to the
 * suit (TetherSuitRenderer), and the reader's own to the rail until it parts; on the reel nothing the reader presses moves them, and
 * once their line has parted they are carried out along the line, the view turning slowly over (as far as the comfort settings let).
 * <p>
 * 0.4.781 (docs/TETHER_0_4_781.md), wherever the reader is when the Tether Clip saves them (network.TetherClipPayload): every sound and
 * the music stop; for a second nothing is heard but their own steady breathing; outside the House, a blink of dark over the pull; and
 * about one save in four outside, their line taut for two seconds, from their waist up and away the way they faced (labyrinth.TetherClip).
 * The breathing stops when the reader dies.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class TetherClient {
    private TetherClient(){}
    static final ResourceLocation EARTH=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/environment/tether_earth.png");
    static final ResourceLocation VISOR=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/gui/tether_visor.png");
    private static BlockPos cachedAt,cachedBase;private static boolean was;private static Object cachedLevel;
    private static Breath breath;private static int retry;private static VertexBuffer stars;

    /** Whether the camera stands in Tether's place, in the dimension outside the House. */
    public static boolean here(){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||!mc.level.dimension().equals(HouseDimensions.OUTSIDE)||!HouseSightlineState.hasOrigin())return false;
        var at=mc.gameRenderer.getMainCamera().getBlockPosition();
        if(cachedLevel!=mc.level||!at.equals(cachedAt)){cachedLevel=mc.level;cachedAt=at.immutable();cachedBase=TetherSite.baseAt(HouseSightlineState.origin(),at);}
        return cachedBase!=null;
    }

    // 0.4.780: the reader's own state, from the server.
    private static TetherPayload state=TetherPayload.NONE;private static long stateAt;private static int lastReel=-1;
    private static String suitKey="";private static @Nullable GameProfile suitWearer;
    /** The reader's state as the server last sent it (network.TetherPayload). */
    public static void state(TetherPayload p){var mc=Minecraft.getInstance();state=p;stateAt=mc.level==null?0:mc.level.getGameTime();}
    /** How long the reel has run, counted on from the server's last word by the world's own clock; -1 off the reel. */
    public static int reelTicks(){
        if(state.reelTicks()<0)return -1;var mc=Minecraft.getInstance();
        return state.reelTicks()+(mc.level==null?0:(int)Math.max(0,mc.level.getGameTime()-stateAt));
    }
    static boolean reeling(){return state.committed()&&state.beat()==4&&state.reelTicks()>=0;}
    /** Who wears the suit on the second line: one who died in the House, or the reader; null off the reel. */
    public static @Nullable GameProfile suit(){
        String s=state.suit();if(s.isEmpty())return null;
        if(!s.equals(suitKey)){suitKey=s;var d=PortraitProfile.decode(s);suitWearer=d==null?null:d.gameProfile();}
        return suitWearer;
    }
    /** The breathing for the reader's beat: steady until the walk's end, quick to the reel's first pull, then none; none once they are dead. */
    static TetherReel.Breath breathing(){var p=Minecraft.getInstance().player;return TetherReel.breathing(p!=null&&p.isAlive(),state.committed(),state.beat(),reelTicks());}

    // 0.4.781: the last save, as the server told it: ticks since (-1 when none), whether it blinks, and the taut line's way (null when slack).
    private static int pulled=-1;private static boolean pulledBlink;private static @Nullable Vec3 pulledLine;
    /** A save by the Tether Clip (network.TetherClipPayload): every sound and the music stop, and the second's cut begins. */
    public static void pulled(TetherClipPayload x){
        var mc=Minecraft.getInstance();mc.getSoundManager().stop();mc.getMusicManager().stopPlaying();breath=null;
        pulled=0;pulledBlink=x.blink();pulledLine=x.taut()&&mc.player!=null?TetherClip.tautLine(mc.player.getYRot()):null;
    }
    /** Within the second after a save, when nothing is heard but the breathing. */
    static boolean cutting(){return pulled>=0&&pulled<TetherClip.CUT;}
    /** How dark the save's blink is now. */
    static float blink(float partial){return pulled<0||!pulledBlink?0:TetherClip.blink(pulled+partial);}
    @SubscribeEvent public static void out(ClientPlayerNetworkEvent.LoggingOut e){state=TetherPayload.NONE;reach=0;lastReel=-1;railChoice=handRail=0;HANDS.clear();}

    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();boolean now=here();
        if(now&&!was){mc.getSoundManager().stop();mc.getMusicManager().stopPlaying();breath=null;}
        was=now;
        if(pulled>=0&&++pulled>Math.max(TetherClip.TAUT,TetherClip.BLINK_IN+TetherClip.BLINK_HOLD+TetherClip.BLINK_OUT))pulled=-1;
        boolean held=now||cutting(),alive=mc.player!=null&&mc.player.isAlive();
        var wanted=now?breathing():alive&&cutting()?TetherReel.Breath.STEADY:TetherReel.Breath.NONE;
        if(breath!=null&&(!held||mc.level!=breath.world||mc.player!=breath.reader||breath.kind!=wanted)){mc.getSoundManager().stop(breath);breath=null;}
        if(!now)lastReel=-1;
        if(!held)return;
        mc.getMusicManager().stopPlaying();
        if(breath!=null&&!mc.getSoundManager().isActive(breath)&&++retry>=40){retry=0;breath=null;}
        if(breath==null&&wanted!=TetherReel.Breath.NONE&&mc.player!=null&&mc.level!=null){breath=new Breath(mc.level,mc.player,wanted);retry=0;mc.getSoundManager().play(breath);}
        if(!now)return;
        // The growl, once, when the reel comes to it: close, and the same in both ears.
        int t=reeling()?reelTicks():-1;
        if(t>=TetherReel.GROWL&&lastReel<TetherReel.GROWL&&lastReel>=0&&t<TetherReel.GROWL+40)
            mc.getSoundManager().play(new SimpleSoundInstance(TetherSound.GROWL,TetherSound.SOURCE,1,1,RandomSource.create(),false,0,SoundInstance.Attenuation.NONE,0,0,0,true));
        lastReel=t;
    }

    /** Where the copy of the station the camera is in stands; null anywhere else. */
    static @Nullable BlockPos base(){return here()?cachedBase:null;}
    /** On the hull, with the line clipped on and the walk or the second tether's beat to come: feet north of the outer hatch. */
    static boolean onHull(LocalPlayer p){
        if(!state.committed()||state.beat()<2||state.beat()>3)return false;var b=base();
        return b!=null&&p.getZ()-b.getZ()<TetherSite.OUTER_HATCH.getZ();
    }
    /** A reach along the rail: 1.5 blocks over 8 ticks; which tick of it ({@code reach}, 0 when none) and its way along z. */
    static final int REACH_TICKS=8;static final double REACH_BLOCKS=1.5;
    private static int reach,reachWay;
    private static double smooth(double u){return u*u*(3-2*u);}
    /** 0.4.787: the reader's hands on the rail, held where they close on it (TetherHands). */
    private static final TetherHands HANDS=new TetherHands();
    /**
     * 0.4.787, the owner: "there's also not a railing to the right?" The walkway has a rail on each side. The rail the reader keeps to:
     * -1 the west one, 1 the east one, 0 whichever is nearer (the west one, the line's, when they are as near). The left and right keys
     * take the reader over to the rail on that side; the hands go to the rail the reader keeps to once they have let go of the other.
     */
    private static int railChoice,handRail;
    /** How far from the rail's middle the reader keeps while holding it (blocks), and how fast they are drawn over to it, at most. */
    static final double FROM_RAIL=.6,DRAW=.3,DRAW_MOST=.12;
    /** For the arms proof (ArmsSocketClient): the reach's tick and way, and where the hands are. */
    static String reachState(){return "reach "+reach+" way "+reachWay+" rail "+handRail+" "+HANDS;}
    /** The middle of a rail's bar along x, from Tether's base: the west rail's for -1, the east one's for 1. */
    static double railX(int rail){return (rail>0?TetherSite.RAIL_EAST_X:TetherSite.RAIL_X)+.5;}
    /** The rail the reader keeps to, standing {@code x} along from Tether's base: the west one where a station built before 0.4.787,
     * which keeps its one rail, has no east one. */
    private static int rail(LocalPlayer p,net.minecraft.core.BlockPos b,double x){
        int r=railChoice!=0?railChoice:Math.abs(x-railX(1))<Math.abs(x-railX(-1))?1:-1;
        return r>0&&!eastRail(p,b)?-1:r;
    }
    /** Whether the east rail runs beside the reader (the nearest hull block along it, from the outer hatch to the far one). */
    private static boolean eastRail(LocalPlayer p,net.minecraft.core.BlockPos b){
        int z=Mth.clamp(Mth.floor(p.getZ())-b.getZ(),TetherSite.HULL_NORTH,TetherSite.HULL_SOUTH);
        return io.github.knaitoe.theoldesthouse.labyrinth.TetherBlock.is(p.level().getBlockState(b.offset(TetherSite.RAIL_EAST_X,0,z)),io.github.knaitoe.theoldesthouse.labyrinth.TetherBlock.Kind.RAIL);
    }
    /** Where along x the reader keeps beside a rail, from Tether's base. */
    static double beside(int rail){return railX(rail)+(rail>0?-FROM_RAIL:FROM_RAIL);}
    /** On the hull the movement keys pull the reader along the rail hand over hand, the way they face, and left and right take them over
     * to the rail on that side; jumping is theirs still. On the reel nothing they press moves them, and once their line has parted they
     * are carried out along the line. */
    @SubscribeEvent public static void input(MovementInputUpdateEvent e){
        var mc=Minecraft.getInstance();if(e.getEntity()!=mc.player||!here()){reach=0;railChoice=0;HANDS.clear();return;}var in=e.getInput();var p=mc.player;
        if(reeling()){
            in.forwardImpulse=in.leftImpulse=0;in.up=in.down=in.left=in.right=in.jumping=in.shiftKeyDown=false;reach=0;HANDS.clear();
            if(reelTicks()>=TetherReel.PART)p.setDeltaMovement(TetherReel.DRIFT.scale(TetherReel.DRIFT_SPEED));
            return;
        }
        var b=base();
        if(!onHull(p)||b==null){reach=0;HANDS.clear();return;}
        boolean forward=in.up,back=in.down,left=in.left,right=in.right;
        in.forwardImpulse=in.leftImpulse=0;in.up=in.down=in.left=in.right=false;
        double x=p.getX()-b.getX(),rightX=-Math.cos(Math.toRadians(p.getYRot()));
        // Left or right: over to the rail on that side of the view.
        if(left!=right&&Math.abs(rightX)>.3)railChoice=(right?1:-1)*(rightX>0?1:-1);
        int rail=rail(p,b,x),facing=p.getLookAngle().z>0?1:-1;
        if(handRail==0)handRail=rail;
        if(reach==0&&forward!=back){reachWay=forward?facing:-facing;reach=1;HANDS.begin(p.getZ(),reachWay,REACH_BLOCKS);}
        var v=p.getDeltaMovement();double vx=v.x,vz=v.z,off=beside(rail)-x;
        // Drawn over to the rail's side while moving along it, or while going across to it.
        if(reach>0||Math.abs(off)>.25||left!=right)vx=Mth.clamp(off*DRAW,-DRAW_MOST,DRAW_MOST);
        boolean stepped=reach>0;
        if(reach>0){
            vz=reachWay*REACH_BLOCKS*(smooth(reach/(double)REACH_TICKS)-smooth((reach-1)/(double)REACH_TICKS));
            HANDS.advance(reach/(float)REACH_TICKS);
            if(++reach>REACH_TICKS)reach=0;
        }
        p.setDeltaMovement(vx,v.y,vz);
        // The hands stay on the rail they hold until they have let go of it, then go to the one the reader keeps to.
        if(handRail!=rail&&HANDS.free())handRail=rail;
        double across=Math.abs(railX(handRail)-x);
        int railSide=rightX*(railX(handRail)-x)>0?1:-1;
        HANDS.tick(stepped,handRail==rail&&across<=TetherHands.ACROSS,p.getZ(),facing,railSide);
    }
    /** The rail's bar, where a hand closes on it, above Tether's base (blocks): the bar runs 9 to 11 sixteenths up. */
    static final double GRIP_Y=.64;
    /** Where the hands hang at the reader's sides, from the eye: across, up and ahead in the view's level frame (blocks). */
    static final double HANG_X=.3,HANG_Y=-.88,HANG_Z=.22;
    /** Where each arm comes from, from the eye (across, up, ahead): the shoulder. */
    static final double SHOULDER_X=.32,SHOULDER_Y=-.34,SHOULDER_Z=0;
    /** How long an arm may be drawn, in its own lengths, before its hand comes back off the rail toward the reader. */
    static final double STRETCH=2;
    /**
     * On the hull in first person: both bare hands, holding the rail where they closed on it, one coming up and over to close on it
     * further on through each reach (TetherHands). 0.4.787: they used to be fixed on the screen, held out ahead end on, the reaching one
     * flung up into the sky; now each is drawn as the dance's are (DanceClient.drawArm), its hand where it is in the world, the arm
     * running back toward the shoulder and only as far as it must to leave the view, always through its foot (never in from
     * the side, which beside a rail is out over the drop).
     */
    @SubscribeEvent public static void hand(RenderHandEvent e){
        var mc=Minecraft.getInstance();if(mc.player==null||!here()||!onHull(mc.player))return;var b=base();if(b==null)return;
        e.setCanceled(true);if(e.getHand()!=InteractionHand.MAIN_HAND)return;
        if(!(mc.getEntityRenderDispatcher().getRenderer(mc.player) instanceof PlayerRenderer renderer))return;
        var p=mc.player;float partial=e.getPartialTick();var camera=mc.gameRenderer.getMainCamera();var eye=camera.getPosition();
        double size=p.getScale(),tan=DanceClient.viewTan(),aspect=DanceClient.aspect();
        double yr=Math.toRadians(camera.getYRot()),sy=Math.sin(yr),cy=Math.cos(yr),pr=Math.toRadians(camera.getXRot()),sp=Math.sin(pr),cp=Math.cos(pr);
        double railX=b.getX()+railX(handRail==0?-1:handRail),railY=b.getY()+GRIP_Y;int in=eye.x>railX?1:-1;var missing=BodyLoss.missing(p);
        for(int side:new int[]{-1,1}){
            if(missing==(side<0?HumanoidArm.LEFT:HumanoidArm.RIGHT))continue;
            // The level frame (across to the right, up, ahead) into the world, for where the hand hangs.
            double ha=side*HANG_X*size,hu=HANG_Y*size,hf=HANG_Z*size;
            double[] rest={eye.x-ha*cy-hf*sy,eye.y+hu,eye.z-ha*sy+hf*cy};
            double[] at=HANDS.at(side,partial,rest,railX,railY,in);
            double lift=HANDS.lift(side,partial),w=HANDS.hold[TetherHands.index(side)];
            // The palm down onto the bar and a little round its outside; coming over in a reach, turned ahead; hanging, in toward the body.
            double[] palm=new double[]{-in*.35,-1,reachWay*.9*lift};
            double[] hang=new double[]{-side*-cy,0,-side*-sy};
            for(int k=0;k<3;k++)palm[k]=hang[k]+(palm[k]-hang[k])*w;
            var hand=view(at[0]-eye.x,at[1]-eye.y,at[2]-eye.z,sy,cy,sp,cp);var face=view(palm[0],palm[1],palm[2],sy,cy,sp,cp);
            double ra=side*SHOULDER_X*size,ru=SHOULDER_Y*size,rf=SHOULDER_Z*size;
            DanceClient.drawArm(e,renderer,p,side,DanceClient.Reach.toward(side,hand[0],hand[1],hand[2],face[0],face[1],face[2],ra,ru*cp+rf*sp,ru*sp-rf*cp,cp,sp,size,tan,aspect,STRETCH,false));
        }
    }
    /** A world offset into view space: across to the right, up, and toward the eye (the view looks down -z), for a view turned {@code
     * sy}/{@code cy} (the yaw's sine and cosine) and pitched {@code sp}/{@code cp}. */
    static double[] view(double dx,double dy,double dz,double sy,double cy,double sp,double cp){
        double across=-dx*cy-dz*sy,ahead=-dx*sy+dz*cy;return new double[]{across,dy*cp+ahead*sp,dy*sp-ahead*cp};
    }

    /** The second line's clip, on the rail by the far hatch, from Tether's base. */
    static final Vec3 CLIP_AT=new Vec3(-1.9,.6,-133.5);
    /** How much the lines sag when slack, in blocks. Before the reel the second line is drawn out as far as the suit is, into the black
     * (TetherReel.lit). */
    static final double SLACK_SAG=1.4,TAUT_SAG=.25;
    /** The lines: the second, out into the gap, then slack, then from its clip to the suit; the reader's own, from their waist to the
     * rail beside them, until it parts and its end trails free. Drawn as thin cords facing the camera. */
    @SubscribeEvent public static void lines(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS)return;
        taut(e);if(!here())return;
        var mc=Minecraft.getInstance();var p=mc.player;var b=base();if(p==null||mc.level==null||b==null)return;
        float partial=e.getPartialTick().getGameTimeDeltaPartialTick(false);var cam=e.getCamera().getPosition();
        var buffers=mc.renderBuffers().bufferSource();var type=RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS);var out=buffers.getBuffer(type);
        var cord=cordSprite(mc);
        var pose=e.getPoseStack();pose.pushPose();var at=pose.last();
        var clip=Vec3.atLowerCornerOf(b).add(CLIP_AT);int t=reeling()?reelTicks():-1;
        if(t<0)cord(out,at,cam,sagging(clip,clip.add(TetherSky.GAP.scale(TetherReel.FAR)),0),cord,true);
        else{
            var suit=suitWaist(mc,partial);if(suit==null)suit=p.getEyePosition(partial).add(TetherReel.LINE.scale(TetherReel.suitDistance(t)));
            double sag=t<TetherReel.REEL?SLACK_SAG:t>=TetherReel.STILL?TAUT_SAG:Mth.lerp((t-TetherReel.REEL)/(double)(TetherReel.STILL-TetherReel.REEL),SLACK_SAG,TAUT_SAG);
            cord(out,at,cam,sagging(clip,suit,sag),cord,true);
        }
        // 0.4.811 (the owner: "ensure it's actually connected to the player"): the reader's own line is drawn from the moment they clip
        // it on in the airlock, from a harness ring at the front of their waist, where they can see it when they look down.
        // Everyone else out on the hull is clipped on too (the outer hatch opens for no one who isn't): their lines run to the nearer rail.
        for(var other:mc.level.players()){
            if(other==p||other.isSpectator())continue;var w=harness(other,partial);double rz=w.z-b.getZ(),rx=w.x-b.getX();
            if(rz>=TetherSite.OUTER_HATCH.getZ()+.5||rz<TetherSite.HULL_NORTH-1||Math.abs(rx)>4||Math.abs(w.y-b.getY()-1)>3)continue;
            cord(out,at,cam,sagging(w,onRail(b,w.z),.3),cord,false);
        }
        boolean clipped=state.committed()&&state.clipped()&&state.beat()>=2;boolean inLock=p.getZ()-b.getZ()>=TetherSite.OUTER_HATCH.getZ()+.5;
        if(clipped||t>=0){
            var waist=own(mc,e.getCamera(),p,partial);
            if(inLock&&t<0){cord(out,at,cam,sagging(waist,Vec3.atLowerCornerOf(b.offset(TetherSite.AIRLOCK_CLIP)).add(.5,.62,.5),.25),cord,false);pose.popPose();buffers.endBatch(type);return;}
            if(t>=TetherReel.PART){
                // Parted: its end trails behind the reader, away from where they are carried.
                var trail=new Vec3[8];double sway=(mc.level.getGameTime()+partial)*.08;
                for(int i=0;i<trail.length;i++){double k=i*.3;trail[i]=waist.add(TetherReel.DRIFT.scale(-k)).add(0,Math.sin(sway+i*.9)*.06*i,Math.cos(sway*.7+i)*.04*i);}
                cord(out,at,cam,trail,cord,false);
            }else{
                cord(out,at,cam,sagging(waist,onRail(b,harness(p,partial).z),.3),cord,false);
            }
        }
        pose.popPose();buffers.endBatch(type);
    }
    /** After a save that left the line taut: for two seconds it runs straight from the reader's waist, up and away the way they faced. */
    private static void taut(RenderLevelStageEvent e){
        var mc=Minecraft.getInstance();var p=mc.player;if(pulledLine==null||pulled<0||pulled>=TetherClip.TAUT||p==null||mc.level==null)return;
        float partial=e.getPartialTick().getGameTimeDeltaPartialTick(false);
        var buffers=mc.renderBuffers().bufferSource();var type=RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS);
        var pose=e.getPoseStack();pose.pushPose();var waist=own(mc,e.getCamera(),p,partial);
        cord(buffers.getBuffer(type),pose.last(),e.getCamera().getPosition(),sagging(waist,waist.add(pulledLine),0),cordSprite(mc),false);
        pose.popPose();buffers.endBatch(type);
    }
    /**
     * 0.4.813 (the owner: "it also shouldnt hop from railing to railing based on the player's proximity"): where a line's clip runs on
     * the rail. Every line is clipped to the west rail in the airlock's way out and stays on it, sliding along it with its reader, whichever
     * side of the walkway they cross to; the east rail is for hands.
     */
    static Vec3 onRail(net.minecraft.core.BlockPos b,double z){
        return new Vec3(b.getX()+TetherSite.RAIL_X+.5,b.getY()+.55,Mth.clamp(z,b.getZ()+TetherSite.HULL_NORTH,b.getZ()+TetherSite.HULL_SOUTH+1));
    }
    /**
     * 0.4.813 (the owner: "the tethers still not connected to the player"): where the reader's own line leaves them. Seen from behind or
     * by anyone else, the harness ring at their waist. In their own eyes there is no body drawn to hold it, so a line ending at the waist
     * stopped in the air in front of them; there it comes up from below the bottom of the view instead, from just under them, the way a
     * held lead does, and so runs on out of sight into them wherever they look.
     */
    static Vec3 own(Minecraft mc,net.minecraft.client.Camera camera,net.minecraft.world.entity.player.Player p,float partial){
        if(!mc.options.getCameraType().isFirstPerson()||camera.getEntity()!=p)return harness(p,partial);
        Vec3 look=new Vec3(camera.getLookVector()),up=new Vec3(camera.getUpVector()),side=new Vec3(camera.getLeftVector());
        return camera.getPosition().add(look.scale(.22)).add(up.scale(-.62)).add(side.scale(-.08));
    }
    /** The ring on the front of the reader's harness, at their waist, a hand's width ahead of them: where their line is fast. */
    static Vec3 harness(net.minecraft.world.entity.player.Player p,float partial){
        float yaw=Mth.lerp(partial,p.yBodyRotO,p.yBodyRot)*Mth.DEG_TO_RAD;
        return p.getPosition(partial).add(-Mth.sin(yaw)*.22,.9,Mth.cos(yaw)*.22);
    }
    /** 0.4.813: the station's own woven strap (block/tether/line), from the block atlas. */
    static final ResourceLocation LINE=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"block/tether/line");
    static TextureAtlasSprite cordSprite(Minecraft mc){return mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(LINE);}
    /** The suit's waist, as it is drawn now; null until the client has it. */
    private static @Nullable Vec3 suitWaist(Minecraft mc,float partial){
        if(mc.level==null||mc.player==null)return null;
        for(var en:mc.level.entitiesForRendering())if(en instanceof io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor a&&a.role()==io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor.TETHER_SUIT
                &&a.owner().map(mc.player.getUUID()::equals).orElse(false))return a.getPosition(partial).add(0,.85,0);
        return null;
    }
    /** A cord from one end to the other, hanging {@code sag} below the straight line at its middle. */
    static Vec3[] sagging(Vec3 from,Vec3 to,double sag){
        int n=Math.max(12,Math.min(160,(int)Math.ceil(from.distanceTo(to)*8)));
        var points=new Vec3[n+1];for(int i=0;i<=n;i++){double u=i/(double)n;points[i]=from.lerp(to,u).add(0,-sag*4*u*(1-u),0);}
        return points;
    }
    /** How thick the line is, and its webbing's pattern: a pale braided strap with a safety-orange tracer woven in every half block. */
    static final double RADIUS=.032,STRIPE_EVERY=.5;static final int SIDES=6;
    /** The light the line is shaded by: the station's sun, high and a little to one side. */
    private static final Vec3 SUN=new Vec3(.35,.85,.4).normalize();
    /**
     * 0.4.811 (the owner: "The tether itself does not look good during the vignette"): a round line, not a flat ribbon. A six-sided tube
     * along the points, each side shaded by how it faces the sun, its webbing pale with an orange tracer every half block along its run;
     * worked out from the camera, as the world is far from its origin. The second line ({@code dark}) goes into the black with distance
     * from the camera (TetherReel.lit).
     */
    static void cord(VertexConsumer out,PoseStack.Pose pose,Vec3 cam,Vec3[] points,TextureAtlasSprite s,boolean dark){
        double run=0;
        for(int i=0;i+1<points.length;i++){
            var a=points[i].subtract(cam);var c=points[i+1].subtract(cam);var along=c.subtract(a);double len=along.length();if(len<1e-6)continue;
            var dir=along.scale(1/len);var ref=Math.abs(dir.y)>.95?new Vec3(1,0,0):new Vec3(0,1,0);
            var n1=dir.cross(ref).normalize();var n2=dir.cross(n1).normalize();
            float la=dark?TetherReel.lit(a.length()):1,lc=dark?TetherReel.lit(c.length()):1;
            boolean stripe=len<STRIPE_EVERY&&Math.floor(run/STRIPE_EVERY)!=Math.floor((run+len)/STRIPE_EVERY);run+=len;
            int r0=stripe?232:236,g0=stripe?118:230,b0=stripe?38:214;
            for(int k=0;k<SIDES;k++){
                double t0=k*Math.PI*2/SIDES,t1=(k+1)*Math.PI*2/SIDES,tm=(t0+t1)/2;
                var o0=n1.scale(Math.cos(t0)*RADIUS).add(n2.scale(Math.sin(t0)*RADIUS));var o1=n1.scale(Math.cos(t1)*RADIUS).add(n2.scale(Math.sin(t1)*RADIUS));
                var face=n1.scale(Math.cos(tm)).add(n2.scale(Math.sin(tm)));float shade=(float)(.5+.5*Math.max(0,face.dot(SUN)));
                float u0=s.getU0()+(s.getU1()-s.getU0())*k/SIDES,u1=s.getU0()+(s.getU1()-s.getU0())*(k+1)/SIDES;
                float v0=s.getV0()+(s.getV1()-s.getV0())*(i%2==0?0:.5F),v1=v0+(s.getV1()-s.getV0())*.5F;
                corner(out,pose,a.add(o0),u0,v0,la*shade,r0,g0,b0,face);corner(out,pose,a.add(o1),u1,v0,la*shade,r0,g0,b0,face);
                corner(out,pose,c.add(o1),u1,v1,lc*shade,r0,g0,b0,face);corner(out,pose,c.add(o0),u0,v1,lc*shade,r0,g0,b0,face);
            }
        }
    }
    private static void corner(VertexConsumer out,PoseStack.Pose pose,Vec3 at,float u,float v,float lit,int r,int g,int b,Vec3 n){
        out.addVertex(pose,(float)at.x,(float)at.y,(float)at.z).setColor((int)(r*lit),(int)(g*lit),(int)(b*lit),255).setUv(u,v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose,(float)n.x,(float)n.y,(float)n.z);
    }

    /** Once the line has parted, the view turns slowly over as the reader is carried: a roll and a little pitch, as comfort allows. */
    @SubscribeEvent public static void camera(ViewportEvent.ComputeCameraAngles e){
        if(!reeling()||!here())return;int t=reelTicks();if(t<TetherReel.PART)return;
        float u=(float)(t-TetherReel.PART+e.getPartialTick()),k=Comfort.effects();
        e.setRoll(e.getRoll()+u*.12F*k);e.setPitch(e.getPitch()+Mth.sin(u*.03F)*4F*k);
    }

    /** In Tether, every sound but the kept ones is dropped; for the second after a save, every sound but the breathing. */
    @SubscribeEvent public static void sound(PlaySoundEvent e){
        var sound=e.getSound();if(sound==null)return;var id=sound.getLocation();
        if(here()&&!TetherSound.kept(id)||cutting()&&!id.equals(TetherSound.BREATH)&&!id.equals(TetherSound.BREATH_QUICK))e.setSound(null);
    }

    /** Tether's sky, drawn from client.HouseOutsideEffects in place of the House's: black all round, the yard's fixed stars and Tether's
     * own faint ones but those in the gap, steady, and Earth as wide as the camera's place along the hull gives it. */
    public static void drawSky(Matrix4f view,Matrix4f projection,Vec3 camera){
        HouseOutsideEffects.drawAsh(view,Vec3.ZERO);
        RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShaderColor(1,1,1,1);
        try{
            if(stars==null)stars=buildStars(true);
            stars.bind();stars.drawWithShader(view,projection,GameRenderer.getPositionColorShader());VertexBuffer.unbind();
            var b=base();float along=b==null?0:TetherSky.along(b,camera);
            float distance=60,half=distance*(float)Math.tan(Math.toRadians(TetherSky.earthDegrees(along))/2);
            var ahead=TetherSky.EARTH;var right=ahead.cross(new Vec3(0,1,0)).normalize();var up=right.cross(ahead).normalize();var middle=ahead.scale(distance);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);RenderSystem.setShaderTexture(0,EARTH);
            var earth=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
            float[][] corners={{-1,-1,0,1},{1,-1,1,1},{1,1,1,0},{-1,1,0,0}};
            for(var c:corners){var at=middle.add(right.scale(c[0]*half)).add(up.scale(c[1]*half));earth.addVertex(view,(float)at.x,(float)at.y,(float)at.z).setUv(c[2],c[3]);}
            BufferUploader.drawWithShader(earth.buildOrThrow());
        }finally{RenderSystem.disableBlend();RenderSystem.enableCull();RenderSystem.depthMask(true);RenderSystem.setShaderColor(1,1,1,1);}
    }
    /** The yard's stars and Tether's own (labyrinth.TetherSky.field), but those in the gap, built once: they never move. */
    static VertexBuffer buildStars(boolean gap){
        var builder=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        var q=YardSky.quads();float light=.85F;
        for(int i=0;i+12<=q.length;i+=12){
            float cx=(q[i]+q[i+3]+q[i+6]+q[i+9])/4,cy=(q[i+1]+q[i+4]+q[i+7]+q[i+10])/4,cz=(q[i+2]+q[i+5]+q[i+8]+q[i+11])/4;
            if(gap&&TetherSky.inGap(cx,cy,cz))continue;
            for(int c=0;c<4;c++)builder.addVertex(q[i+c*3],q[i+c*3+1],q[i+c*3+2]).setColor(light,light,light,1);
        }
        var f=TetherSky.field();float scale=YardSky.RADIUS/100F;
        for(int i=0;i+TetherSky.STRIDE<=f.length;i+=TetherSky.STRIDE){
            if(gap&&TetherSky.inGap(f[i],f[i+1],f[i+2]))continue;
            var d=new Vec3(f[i],f[i+1],f[i+2]);var u=(Math.abs(d.y)>.95?d.cross(new Vec3(1,0,0)):d.cross(new Vec3(0,1,0))).normalize();var v=d.cross(u);
            var middle=d.scale(YardSky.RADIUS);float size=f[i+3]*scale,shine=f[i+4];
            for(float[] k:new float[][]{{1,1},{1,-1},{-1,-1},{-1,1}}){var at=middle.add(u.scale(k[0]*size)).add(v.scale(k[1]*size));builder.addVertex((float)at.x,(float)at.y,(float)at.z).setColor(shine,shine,shine,1);}
        }
        var buffer=new VertexBuffer(VertexBuffer.Usage.STATIC);buffer.bind();buffer.upload(builder.buildOrThrow());VertexBuffer.unbind();
        return buffer;
    }
    /** Black, as space is. */
    @SubscribeEvent public static void fogColour(ViewportEvent.ComputeFogColor e){if(here()){e.setRed(0);e.setGreen(0);e.setBlue(0);}}
    /** Kept back, so the hull's far end is sharp to the edge of what the client draws. */
    @SubscribeEvent public static void fog(ViewportEvent.RenderFog e){
        if(e.getMode()!=FogRenderer.FogMode.FOG_TERRAIN||!here())return;
        e.setNearPlaneDistance(e.getFarPlaneDistance()*.96F);e.setCanceled(true);
    }

    /** Close and inside the helmet, heard by this reader alone: steady, or quick and shallow. After a save it fades as the second ends. */
    private static final class Breath extends AbstractTickableSoundInstance {
        final ClientLevel world;final LocalPlayer reader;final TetherReel.Breath kind;
        Breath(ClientLevel w,LocalPlayer p,TetherReel.Breath kind){
            super(kind==TetherReel.Breath.QUICK?TetherRegistry.BREATH_QUICK.get():TetherRegistry.BREATH.get(),TetherSound.SOURCE,RandomSource.create());
            world=w;reader=p;this.kind=kind;looping=true;relative=true;attenuation=Attenuation.NONE;volume=.32F;x=y=z=0;
        }
        @Override public boolean canPlaySound(){return reader.isAlive();}
        @Override public void tick(){
            boolean in=here();if(!in&&!cutting()||!reader.isAlive()||Minecraft.getInstance().player!=reader||Minecraft.getInstance().level!=world){stop();return;}
            volume=in?.32F:.32F*Mth.clamp((TetherClip.CUT-pulled)/5F,0,1);
        }
    }

    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Layer{
        private Layer(){}
        /** 0.4.780: the clip's model turns to its spent look while it waits for the next day. */
        @SubscribeEvent public static void setup(FMLClientSetupEvent e){e.enqueueWork(()->ItemProperties.register(TetherRegistry.CLIP.get(),
            ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"spent"),(stack,level,entity,seed)->TetherClipItem.spent(stack)?1:0));}
        /** In first person, the visor's rim over the whole screen, beneath the HUD. */
        @SubscribeEvent public static void register(RegisterGuiLayersEvent e){
            e.registerBelowAll(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"tether_visor"),(g,delta)->{
                var mc=Minecraft.getInstance();if(mc.player==null||!mc.options.getCameraType().isFirstPerson()||!here())return;
                RenderSystem.enableBlend();
                g.blit(VISOR,0,0,-90,0F,0F,g.guiWidth(),g.guiHeight(),g.guiWidth(),g.guiHeight());
                RenderSystem.disableBlend();
            });
            // 0.4.781: the blink of dark over a save, above everything.
            e.registerAboveAll(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"tether_blink"),(g,delta)->{
                float a=blink(delta.getGameTimeDeltaPartialTick(false));if(a>0)g.fill(0,0,g.guiWidth(),g.guiHeight(),Math.round(Mth.clamp(a,0,1)*255)<<24);
            });
        }
    }
}
