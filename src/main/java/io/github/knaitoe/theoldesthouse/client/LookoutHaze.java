package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import net.minecraft.client.renderer.FogRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * 0.4.837: how far one sees from the lookout. The cabs the fourth night leads out to stand in the dark far beyond the clearing's trees, at the height of
 * the first; with a view of eleven chunks or more they could be seen from it on every night before, and the clearing from them. The haze ends between.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class LookoutHaze {
    private LookoutHaze(){}
    /** Past the clearing's own ends, seen from its middle and from the cab over it, and past the farthest cab of the ring from any of the others; short of the one from the other. */
    public static final float NEAR=70F,FAR=110F;
    @SubscribeEvent(priority=EventPriority.LOW) public static void haze(ViewportEvent.RenderFog e){
        if(e.getMode()!=FogRenderer.FogMode.FOG_TERRAIN||HerePlace.get()!=LabyrinthPlace.WHISTLERS)return;
        float far=Math.min(e.getFarPlaneDistance(),FAR),near=Math.min(e.getNearPlaneDistance(),Math.min(NEAR,far*.7F));
        e.setNearPlaneDistance(near);e.setFarPlaneDistance(far);e.setCanceled(true);
    }
}
