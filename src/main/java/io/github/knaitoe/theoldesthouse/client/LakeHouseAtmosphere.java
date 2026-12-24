package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.network.LakeHouseViewPayload;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** The deep lake is dark; the personal finale lights it. The earned helmet narrows and muffles the outside world. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class LakeHouseAtmosphere {
    private static int state;
    private LakeHouseAtmosphere(){}
    public static void accept(LakeHouseViewPayload p){state=p.state();}
    private static boolean lake(){var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||mc.level.dimension()!=HouseDimensions.OUTSIDE)return false;var place=HerePlace.get();return place==LabyrinthPlace.LAKE_HOUSE||place==LabyrinthPlace.LAKE_HOUSE_EMPTY;}
    public static long time(long normal){return (state&4)!=0&&lake()?0:normal;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(!lake())state=0;}
    /** The reader's eyes from the scene's base while they are under its water, or none. */
    private static @Nullable Vec3 under(){
        var mc=Minecraft.getInstance();if(!lake()||mc.player==null||!mc.player.isUnderWater())return null;
        var origin=SceneInstances.originAt(HouseSightlineState.origin(),mc.player.blockPosition());var place=LabyrinthPlaces.placeAt(origin,mc.player.blockPosition());
        return mc.player.getEyePosition().subtract(Vec3.atLowerCornerOf(LabyrinthPlaces.base(origin,place)));
    }
    /** 0.4.830: the drowned house's front door, for whoever swims for it ({@link LakeDoorway}). */
    @SubscribeEvent public static void door(ClientTickEvent.Pre e){
        var eyes=under();if(eyes==null||HerePlace.get()!=LabyrinthPlace.LAKE_HOUSE)return;var p=Minecraft.getInstance().player;
        if(p.isPassenger()||p.isSpectator()||p.getAbilities().flying||!p.input.hasForwardImpulse()||Minecraft.getInstance().isPaused())return;
        var help=LakeDoorway.help(eyes.subtract(0,p.getEyeHeight(),0),p.getDeltaMovement(),p.getLookAngle());if(help.lengthSqr()>0)p.setDeltaMovement(p.getDeltaMovement().add(help));
    }
    /** How far into the third lake, and out of the clear water the culvert brings: 0 before its mouth, 1 a few strokes on. */
    private static float third(Vec3 r){return Mth.clamp((float)(-121-r.z)/10,0,1);}
    @SubscribeEvent public static void fog(ViewportEvent.RenderFog e){
        var r=under();if(r==null||(state&2)!=0)return;float third=third(r);if(third<=0)return;
        e.setNearPlaneDistance(Mth.lerp(third,e.getNearPlaneDistance(),0));e.setFarPlaneDistance(Mth.lerp(third,e.getFarPlaneDistance(),LakeWater.far(-r.y)));e.setCanceled(true);
    }
    @SubscribeEvent public static void color(ViewportEvent.ComputeFogColor e){
        var r=under();if(r==null)return;
        if(r.y<-37&&r.distanceToSqr(Vec3.atCenterOf(LakeHouseInterior.POOL))<64){e.setRed(e.getRed()*.8F+.08F);e.setGreen(e.getGreen()*.75F+.04F);e.setBlue(e.getBlue()*.5F);return;}
        float third=third(r);if(third<=0||(state&2)!=0)return;
        // 0.4.830: outright, whatever the game's own has come to: it brightens the longer one is under, past anything that stands down here.
        var c=LakeWater.color(-r.y);e.setRed(Mth.lerp(third,e.getRed(),c[0]));e.setGreen(Mth.lerp(third,e.getGreen(),c[1]));e.setBlue(Mth.lerp(third,e.getBlue(),c[2]));
    }
    /** For the proof: as if the helmet were on, with nobody there to wear it. */
    static boolean worn;
    private static boolean helmet(){var mc=Minecraft.getInstance();return worn||mc.player!=null&&mc.level!=null&&HouseDimensions.ownWorld(mc.level)&&LakeHouseArtifactItem.helmet(mc.player);}
    /** 0.4.826: how loud a sound is through the helmet, asked by the engine of every sound (client.mixin.HelmetSoundMixin). */
    public static float volume(float volume){return helmet()?volume*.45F:volume;}
    /** And how high. Music keeps its own pitch, only quieter: a jukebox counts out a record's length, and one played slower would be cut off before its end. */
    public static float pitch(float pitch,SoundSource source){return source!=SoundSource.MUSIC&&source!=SoundSource.RECORDS&&helmet()?pitch*.88F:pitch;}
}
