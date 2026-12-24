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
    /**
     * The hour over the lake once its story has ended there. Before the sun is up, for whoever stayed: it stood at an hour that was as bright as any other
     * (0.4.830). And dusk for whoever left the lights on, since they are only to be seen from the raft when it is darker above the water than under it.
     */
    private static final long FIRST_LIGHT=23150,DUSK=12950;
    public static long time(long normal){return (state&12)==0||!lake()?normal:(state&4)!=0?FIRST_LIGHT:DUSK;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(!lake())state=0;}
    /** Where the picture is taken from, from the scene's base, while that is under its water, or none: the moment the game colors it as water, and not when the reader's body has been told. */
    private static @Nullable Vec3 under(net.minecraft.client.Camera camera){
        var mc=Minecraft.getInstance();if(!lake()||mc.player==null||camera.getFluidInCamera()!=net.minecraft.world.level.material.FogType.WATER)return null;
        var origin=SceneInstances.originAt(HouseSightlineState.origin(),mc.player.blockPosition());var place=LabyrinthPlaces.placeAt(origin,mc.player.blockPosition());
        return camera.getPosition().subtract(Vec3.atLowerCornerOf(LabyrinthPlaces.base(origin,place)));
    }
    /** 0.4.830: what moves a diver besides themselves: the front door, for whoever swims for it ({@link LakeDoorway}), the pool and the hose ({@link LakePulls}). */
    @SubscribeEvent public static void swim(ClientTickEvent.Pre e){
        if(!lake()||HerePlace.get()!=LabyrinthPlace.LAKE_HOUSE)return;var p=Minecraft.getInstance().player;
        if(!p.isInWater()||p.isPassenger()||p.isSpectator()||p.getAbilities().flying||Minecraft.getInstance().isPaused())return;
        var r=p.position().subtract(Vec3.atLowerCornerOf(LabyrinthPlaces.base(SceneInstances.originAt(HouseSightlineState.origin(),p.blockPosition()),LabyrinthPlace.LAKE_HOUSE)));
        var by=LakePulls.pool(r);
        if(p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(LakeHouseRegistry.HELMET.get()))by=by.add(LakePulls.hose(r.add(0,p.getBbHeight()*.7,0)));
        if(p.isUnderWater()&&p.input.hasForwardImpulse())by=by.add(LakeDoorway.help(r,p.getDeltaMovement(),p.getLookAngle()));
        if(by.lengthSqr()>0)p.setDeltaMovement(p.getDeltaMovement().add(by));
    }
    /** How far into the third lake, and out of the clear water the culvert brings: 0 before its mouth, 1 a few strokes on. */
    private static float third(Vec3 r){return Mth.clamp((float)(-121-r.z)/10,0,1);}
    @SubscribeEvent public static void fog(ViewportEvent.RenderFog e){
        var r=under(e.getCamera());if(r==null)return;float third=third(r);if(third<=0)return;
        e.setNearPlaneDistance(Mth.lerp(third,e.getNearPlaneDistance(),0));e.setFarPlaneDistance(Mth.lerp(third,e.getFarPlaneDistance(),LakeWater.far(r,(state&2)!=0)));e.setCanceled(true);
    }
    @SubscribeEvent public static void color(ViewportEvent.ComputeFogColor e){
        var r=under(e.getCamera());if(r==null)return;float third=third(r);if(third<=0)return;
        // 0.4.830: outright, whatever the game's own has come to: it brightens the longer one is under, past anything that stands down here.
        var c=LakeWater.color(r,(state&2)!=0);e.setRed(Mth.lerp(third,e.getRed(),c[0]));e.setGreen(Mth.lerp(third,e.getGreen(),c[1]));e.setBlue(Mth.lerp(third,e.getBlue(),c[2]));
    }
    /** For the proof: as if the helmet were on, with nobody there to wear it. */
    static boolean worn;
    private static boolean helmet(){var mc=Minecraft.getInstance();return worn||mc.player!=null&&mc.level!=null&&HouseDimensions.ownWorld(mc.level)&&LakeHouseArtifactItem.helmet(mc.player);}
    /** 0.4.826: how loud a sound is through the helmet, asked by the engine of every sound (client.mixin.HelmetSoundMixin). */
    public static float volume(float volume){return helmet()?volume*.45F:volume;}
    /** And how high. Music keeps its own pitch, only quieter: a jukebox counts out a record's length, and one played slower would be cut off before its end. */
    public static float pitch(float pitch,SoundSource source){return source!=SoundSource.MUSIC&&source!=SoundSource.RECORDS&&helmet()?pitch*.88F:pitch;}
}
