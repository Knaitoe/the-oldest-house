package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.shaders.FogShape;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.DarkHalls;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * 0.4.800, the owner's playtest notes ("The user shouldn't be able to see the bottom on this map"): the dark halls' edge, a walkway along
 * a drop nobody can see the bottom of. The halls' fog is black but was drawn at the whole view distance, so the drop's floor, thirteen
 * blocks down, showed as a dark floor. In the edge the dark now closes in at {@link DarkHalls#EDGE_SIGHT}, as a cylinder, so the drop's
 * face goes down into black and its floor is never drawn. A spectator sees the room as it is.
 *
 * <p>0.4.839: and past the doorframe of the line, where the words had always said there was nothing to see at all and one saw the columns to the far wall.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class DarkEdgeFog {
    private DarkEdgeFog(){}
    // Asked every frame; the place lookup only changes with the camera's block or the origin.
    private static BlockPos cachedCamera,cachedOrigin;private static DarkHalls.Sight cachedSight;
    private static DarkHalls.Sight sight(){
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||mc.player.isSpectator()||!mc.level.dimension().equals(HouseDimensions.INTERIOR))return null;
        var origin=HouseSightlineState.origin();if(origin==null)return null;
        var camera=BlockPos.containing(mc.gameRenderer.getMainCamera().getPosition());
        if(!camera.equals(cachedCamera)||!origin.equals(cachedOrigin)){cachedCamera=camera;cachedOrigin=origin;cachedSight=DarkHalls.sight(origin,camera);}
        return cachedSight;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void fog(ViewportEvent.RenderFog e){
        if(e.getMode()!=FogRenderer.FogMode.FOG_TERRAIN||e.getType()!=FogType.NONE)return;
        var sight=sight();if(sight==null)return;
        e.setNearPlaneDistance(Math.min(e.getNearPlaneDistance(),sight.near()));e.setFarPlaneDistance(Math.min(e.getFarPlaneDistance(),sight.far()));
        e.setFogShape(FogShape.CYLINDER);e.setCanceled(true);
    }
}
