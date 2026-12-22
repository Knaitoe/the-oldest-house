package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.network.LakeHouseViewPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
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
    @SubscribeEvent public static void fog(ViewportEvent.RenderFog e){
        var mc=Minecraft.getInstance();if(!lake()||mc.player==null||!mc.player.isUnderWater()||(state&2)!=0)return;
        var origin=SceneInstances.originAt(HouseSightlineState.origin(),mc.player.blockPosition());var place=LabyrinthPlaces.placeAt(origin,mc.player.blockPosition());var b=LabyrinthPlaces.base(origin,place);double depth=b.getY()-mc.player.getEyeY();
        if(depth<15)return;e.setNearPlaneDistance(0);e.setFarPlaneDistance((float)Math.max(4,12-(depth-15)*.6));e.setCanceled(true);
    }
    @SubscribeEvent public static void color(ViewportEvent.ComputeFogColor e){var mc=Minecraft.getInstance();if(!lake()||mc.player==null||!mc.player.isUnderWater())return;var origin=SceneInstances.originAt(HouseSightlineState.origin(),mc.player.blockPosition());var place=LabyrinthPlaces.placeAt(origin,mc.player.blockPosition());var b=LabyrinthPlaces.base(origin,place);var r=mc.player.position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(b));if(r.y<-37&&r.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(LakeHouseInterior.POOL))<64){e.setRed(e.getRed()*.8F+.08F);e.setGreen(e.getGreen()*.75F+.04F);e.setBlue(e.getBlue()*.5F);return;}if(r.z<-125&&(state&2)==0){e.setRed(e.getRed()*.45F);e.setGreen(e.getGreen()*.65F);e.setBlue(e.getBlue()*.57F);}}
    /** For the proof: as if the helmet were on, with nobody there to wear it. */
    static boolean worn;
    private static boolean helmet(){var mc=Minecraft.getInstance();return worn||mc.player!=null&&mc.level!=null&&HouseDimensions.ownWorld(mc.level)&&LakeHouseArtifactItem.helmet(mc.player);}
    /** 0.4.826: how loud a sound is through the helmet, asked by the engine of every sound (client.mixin.HelmetSoundMixin). */
    public static float volume(float volume){return helmet()?volume*.45F:volume;}
    /** And how high. Music keeps its own pitch, only quieter: a jukebox counts out a record's length, and one played slower would be cut off before its end. */
    public static float pitch(float pitch,SoundSource source){return source!=SoundSource.MUSIC&&source!=SoundSource.RECORDS&&helmet()?pitch*.88F:pitch;}
}
