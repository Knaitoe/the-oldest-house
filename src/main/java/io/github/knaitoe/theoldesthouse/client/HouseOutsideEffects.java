package io.github.knaitoe.theoldesthouse.client;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.material.FogType;
import org.joml.Matrix4f;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;

/** Pocket landscapes sit below overworld sea level; never draw the black lower-sky hemisphere. */
public final class HouseOutsideEffects extends DimensionSpecialEffects {
    public HouseOutsideEffects(){super(Float.NaN,false,SkyType.NORMAL,false,false);}
    @Override public Vec3 getBrightnessDependentFogColor(Vec3 color,float daylight){return color.multiply(daylight*.94F+.06F,daylight*.94F+.06F,daylight*.91F+.09F);}
    @Override public boolean isFoggyAt(int x,int z){return false;}
    /** One complete sky, including below the horizon: no sea-level black hemisphere can overlap it. */
    @Override public boolean renderSky(ClientLevel level,int ticks,float partial,Matrix4f view,Camera camera,Matrix4f projection,boolean foggy,Runnable setupFog){
        setupFog.run();if(foggy||camera.getFluidInCamera()!=FogType.NONE)return true;
        // 0.4.779: Tether's own sky (TetherClient): black, the stars but the gap, and Earth.
        if(TetherClient.here()){TetherClient.drawSky(view,projection,camera.getPosition());return true;}
        // 0.4.812: Starward's (StarwardClient): the stars, Earth, and now and then a shooting star.
        if(StarwardClient.here()){StarwardClient.drawSky(view,projection,partial);return true;}
        // 0.4.832: the old man's cabin is shut all round; where it is still coming in there is the dark, and no sky.
        if(HerePlace.home()==LabyrinthPlace.OLD_CABIN){drawBlack(view);return true;}
        var sky=level.getSkyColor(camera.getPosition(),partial);var ash=FamilyHouseClient.here()?FamilyHouseClient.GRAY:FallowClient.ashSky(partial,sky);
        SkyDome.inTheLandsAir(camera,partial,foggy,setupFog,()->{if(ash!=null)drawAsh(view,ash);else drawSky(view,sky,level.getTimeOfDay(partial),YardSky.here());});
        return true;
    }
    /** 0.4.682, Fallow after the light (FallowClient.ashSky): one low sky of ash with no sun, moon or stars in it, a little darker
     * overhead, and lost in the ash at the horizon. */
    public static void drawAsh(Matrix4f view,Vec3 color){SkyDome.draw(view,SkyDome.through(SkyDome.Haze.now(),up->color.scale(1.08-.28*Math.max(0,up))));}
    /** Space: black all round, whatever the air. */
    public static void drawBlack(Matrix4f view){SkyDome.draw(view,up->Vec3.ZERO);}
    public static void drawSky(Matrix4f view,Vec3 color,float time){drawSky(view,color,time,false);}
    /** The sky by the hour, deeper overhead, through the air that is set up as it is drawn (SkyDome.Haze). 0.4.358: over the yard the night
     * shows home's own stars, fixed and a little out of place (YardSky). */
    public static void drawSky(Matrix4f view,Vec3 color,float time,boolean yard){
        var haze=SkyDome.Haze.now();
        SkyDome.draw(view,SkyDome.through(haze,up->{double k=up<=0?0:1-(1-up)*(1-up);return color.multiply(1-.58*k,1-.52*k,1-.38*k);}));
        float night=1-Math.min(1,Math.max(0,(float)Math.cos(time*Math.PI*2)*2+.5F));
        if(night>.05F)SkyDome.night(view,haze,night,yard);
    }
    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent public static void register(RegisterDimensionSpecialEffectsEvent e){e.register(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"outside"),new HouseOutsideEffects());e.register(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"interior"),new HouseInteriorEffects());}
    }
}
