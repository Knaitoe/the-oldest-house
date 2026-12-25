package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * 0.4.833: the day over the copy of the reader's home in which the family lives. There is no sun in it and no weather, only one gray that
 * begins a room or two away; the walls the House has set round that home are lost in it, and the sky is of it (HouseOutsideEffects).
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class FamilyHouseClient {
    /** Where the gray begins, and how far off there is nothing else, in blocks. */
    public static final float NEAR=14F,FAR=50F;
    static final Vec3 GRAY=new Vec3(.61,.59,.57);
    private FamilyHouseClient(){}
    static boolean here(){return HerePlace.home()==LabyrinthPlace.FAMILY_COPY;}
    @SubscribeEvent public static void color(ViewportEvent.ComputeFogColor e){
        if(!here()||e.getCamera().getFluidInCamera()!=FogType.NONE)return;e.setRed((float)GRAY.x);e.setGreen((float)GRAY.y);e.setBlue((float)GRAY.z);
    }
    @SubscribeEvent(priority=EventPriority.LOW) public static void haze(ViewportEvent.RenderFog e){
        if(e.getMode()!=FogRenderer.FogMode.FOG_TERRAIN||!here()||e.getCamera().getFluidInCamera()!=FogType.NONE)return;
        float far=Math.min(e.getFarPlaneDistance(),FAR);e.setNearPlaneDistance(Math.min(NEAR,far*.5F));e.setFarPlaneDistance(far);e.setCanceled(true);
    }
}
