package io.github.knaitoe.theoldesthouse.client;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.SceneClock;
import io.github.knaitoe.theoldesthouse.labyrinth.WellSequence;
import io.github.knaitoe.theoldesthouse.network.NovelScenePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
/** Gentle dust shake scales to the user's screen effects setting; no camera lock. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class NovelSceneClient {
    /** The staircase's dust shake (mode 13) keeps its own lease, so it never replaces a scene's mode, fog or caption. */
    private static final int STAIR_SHAKE=13;
    /** 0.4.211, the stillness: the floor shaking under its hoofs, the reader's heart, and the fog of its breath (elapsed counts from each breath). */
    private static final int STILLNESS=21;
    private static int mode,lease,elapsed,captionTicks,stairLease;private static float shake,stairShake;private static String caption="";
    private static ClientLevel sceneWorld;private static java.util.UUID sceneReader;
    private static ClientLevel clockWorld;private static net.minecraft.core.BlockPos clockPosition,clockOrigin;private static int spatialClock;
    private NovelSceneClient(){}
    public static void drawCoveredDarkness(net.minecraft.client.gui.GuiGraphics g){g.fill(0,0,g.guiWidth(),g.guiHeight(),0xFF000000);}
    public static void drawWellFade(net.minecraft.client.gui.GuiGraphics g,float ticks){int alpha=Math.round(255*WellSequence.darkness(ticks));if(alpha>0)g.fill(0,0,g.guiWidth(),g.guiHeight(),alpha<<24);}
    public static void accept(NovelScenePayload p){if(p.mode()==16||p.mode()==17){LiteraryCrawlClient.accept(p.mode()==16,p.elapsed());return;}if(p.mode()==STAIR_SHAKE){stairLease=60;stairShake=Math.max(0,Math.min(1,p.shake()));return;}var mc=Minecraft.getInstance();sceneWorld=mc.level;sceneReader=mc.player==null?null:mc.player.getUUID();mode=p.mode();lease=60;elapsed=p.elapsed();caption=p.caption();captionTicks=p.captionTicks();shake=Math.max(0,Math.min(1,p.shake()));}
    private static boolean wellBelow(){var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||!mc.level.dimension().equals(HouseDimensions.OUTSIDE))return false;
        var b=io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces.base(HouseSightlineState.origin(),io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace.BARN_WELL);
        return b!=null&&mc.player.getY()<b.getY()+1&&Math.abs(mc.player.getX()-b.getX()-.5)<.7&&Math.abs(mc.player.getZ()-b.getZ()+22.5)<.7;}
    private static boolean active(){var mc=Minecraft.getInstance();return ((mode!=14&&mode!=WellSequence.DESCENDING_MODE)||wellBelow())&&lease>0&&mode>0&&mc.player!=null&&mc.player.isAlive()&&!mc.player.isSpectator()&&mc.level!=null&&mc.level==sceneWorld&&mc.player.getUUID().equals(sceneReader)&&HouseDimensions.isHouseDimension(mc.level.dimension());}
    public static boolean wellActive(){return active()&&(mode==14||mode==WellSequence.DESCENDING_MODE);}
    public static float wellDepth(){var mc=Minecraft.getInstance();var b=io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces.base(HouseSightlineState.origin(),io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace.BARN_WELL);return mc.player==null||b==null?0:WellSequence.depth(mc.player.getY()-b.getY());}
    /** Scene modes that set their own fog colour, which the interior's black must not cover. */
    public static boolean authorsFog(){return RabbitSceneClient.active(Minecraft.getInstance().level)||active()&&(mode==1||mode==3||mode==4||mode==5||mode>=10);}
    private static boolean stairActive(){var mc=Minecraft.getInstance();return stairLease>0&&stairShake>0&&mc.player!=null&&mc.player.isAlive()&&!mc.player.isSpectator()&&mc.level!=null
            &&mc.level.dimension().equals(HouseDimensions.INTERIOR)&&HouseSightlineState.origin()!=null
            &&io.github.knaitoe.theoldesthouse.labyrinth.FinaleArchitecture.contains(HouseSightlineState.origin(),mc.player.blockPosition());}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(lease>0)lease--;if(stairLease>0)stairLease--;else stairShake=0;if(captionTicks>0)captionTicks--;if(mode!=12)elapsed++;
        if(!active()){mode=0;shake=0;caption="";}}
    /** Read-only spatial clock; late packets may expire a cue, but never the scene's sky. */
    public static long sceneTime(net.minecraft.world.level.Level level,long nativeTime){
        var mc=Minecraft.getInstance();if(level!=mc.level||mc.player==null)return nativeTime;
        return PinehookClient.time(level,TheListClient.time(level,FallowClient.time(level,LastSeenClient.time(level,PellClient.time(level,BikeNightMistClient.time(level,CityClient.time(level,CornerClient.time(level,CrossingClient.time(level,SecondPersonClient.time(level,HouseReadClient.time(level,BackseatClient.time(level,BorrascaAtmosphere.time(RabbitSceneClient.time(level,LakeHouseAtmosphere.time(SceneClock.time(clockMode(level),elapsed,nativeTime))))))))))))))));
    }
    public static int clockMode(net.minecraft.world.level.Level level){
        var mc=Minecraft.getInstance();if(level!=mc.level||mc.player==null)return 0;
        var origin=HouseSightlineState.hasOrigin()?HouseSightlineState.origin():null;var position=mc.player.blockPosition();
        if(clockWorld!=mc.level||!position.equals(clockPosition)||!java.util.Objects.equals(origin,clockOrigin)){
            clockWorld=mc.level;clockPosition=position;clockOrigin=origin;spatialClock=SceneClock.at(origin,position,level.dimension());
        }
        return spatialClock==0&&active()&&mode==4?4:spatialClock;
    }
    @SubscribeEvent public static void fog(ViewportEvent.ComputeFogColor e){if(!active())return;if(mode==5){e.setRed(.27F);e.setGreen(.15F);e.setBlue(.38F);}else if(mode==1||mode==3){e.setRed(.035F);e.setGreen(.05F);e.setBlue(.073F);}else if(mode==4){e.setRed(.76F);e.setGreen(.67F);e.setBlue(.46F);}else if(mode==12||mode==14||mode==STILLNESS){e.setRed(0);e.setGreen(0);e.setBlue(0);}else if(mode>=10){e.setRed(.065F);e.setGreen(.059F);e.setBlue(.05F);}}
    @SubscribeEvent public static void mist(ViewportEvent.RenderFog e){
        if(active()&&mode==14&&e.getMode()==net.minecraft.client.renderer.FogRenderer.FogMode.FOG_TERRAIN){float opacity=WellSequence.darkness(elapsed);if(opacity>0){e.setNearPlaneDistance(0);e.setFarPlaneDistance(32*(1-opacity)+.05F*opacity);e.setCanceled(true);}return;}
        if(active()&&mode==5&&e.getMode()==net.minecraft.client.renderer.FogRenderer.FogMode.FOG_TERRAIN){e.setNearPlaneDistance(1.5F);e.setFarPlaneDistance(20);e.setCanceled(true);return;}
        if(active()&&mode==12&&e.getMode()==net.minecraft.client.renderer.FogRenderer.FogMode.FOG_TERRAIN){e.setNearPlaneDistance(0);e.setFarPlaneDistance(Math.max(1.2F,34-elapsed*7));e.setCanceled(true);return;}
        if(!active()||mode!=3||e.getMode()!=net.minecraft.client.renderer.FogRenderer.FogMode.FOG_TERRAIN||Minecraft.getInstance().player.hasEffect(net.minecraft.world.effect.MobEffects.DARKNESS))return;
        e.setNearPlaneDistance(14);e.setFarPlaneDistance(48);e.setCanceled(true);
    }
    @SubscribeEvent public static void camera(ViewportEvent.ComputeCameraAngles e){float amount=Math.max(active()?shake:0,stairActive()?stairShake:0);if(amount<=0)return;var mc=Minecraft.getInstance();
        float intensity=amount*Comfort.effects();double time=mc.player.tickCount+e.getPartialTick();e.setRoll(e.getRoll()+(float)Math.sin(time*1.9)*intensity*2.1F);e.setPitch(e.getPitch()+(float)Math.sin(time*2.3)*intensity*.65F);}
    /** Descent closes the field of view; climbing reverses it. Look direction and mouse control remain free. */
    @SubscribeEvent public static void wellFov(ViewportEvent.ComputeFov e){if(wellActive())e.setFOV(Comfort.narrow(e.getFOV(),1-.23*wellDepth()));}
    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Layers {
        @SubscribeEvent public static void overlay(RegisterGuiLayersEvent e){e.registerAboveAll(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"novel_caption"),(g,delta)->{
            if(wellActive()){
                float depth=wellDepth();int w=g.guiWidth(),h=g.guiHeight(),edge=Math.round(w*.075F*depth),shade=Math.round(145*depth)<<24;
                if(edge>0){g.fill(0,0,edge,h,shade);g.fill(w-edge,0,w,h,shade);g.fill(0,0,w,Math.round(h*.04F*depth),shade);g.fill(0,h-Math.round(h*.04F*depth),w,h,shade);}
                if(mode==14)drawWellFade(g,elapsed);
            }
            if(active()&&mode==12&&elapsed>=5)g.fill(0,0,g.guiWidth(),g.guiHeight(),0xF8000000);
            // 0.4.586, the owner's playtest: "when it huffs and the screen flashes, the top and lower halves are at slightly different
            // times/gradients". Its breath was two flat fills, the lower at half the upper's strength, with a hard line between them across
            // the middle of the screen, and the lower one came a tick late and went a tick early. It is one fill now, thinning evenly from
            // the top of the screen to half as much at the bottom, and it follows the comfort setting as every other flash does.
            if(active()&&mode==STILLNESS&&elapsed<40){int a=Math.round(150*Comfort.effects()*(float)Math.sin(Math.PI*elapsed/40.0));if(a>1)g.fillGradient(0,0,g.guiWidth(),g.guiHeight(),(a<<24)|0xD4D6D8,((a/2)<<24)|0xD4D6D8);}
            if(!active()||captionTicks<=0||caption.isEmpty())return;var mc=Minecraft.getInstance();var lines=mc.font.split(net.minecraft.network.chat.Component.literal(caption),Math.min(380,g.guiWidth()-32));int y=g.guiHeight()-72-lines.size()*10;
            for(var line:lines){int width=mc.font.width(line);g.fill((g.guiWidth()-width)/2-5,y-2,(g.guiWidth()+width)/2+5,y+10,0x88000000);g.drawString(mc.font,line,(g.guiWidth()-width)/2,y,0xFFE8DED1);y+=11;}
        });}
    }
}
