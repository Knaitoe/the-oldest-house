package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.network.OffSeasonWatchPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * 0.4.814, Off Season (labyrinth.OffSeason, docs/OFF_SEASON_0_4_814.md): the view from above, on the reader's own client. While it
 * lasts the camera hangs over their bed looking down at their own sleeping body (mixin.OffSeasonCameraMixin), and nothing else is
 * drawn over the world: no bar, no hand, no sleep darkening, no bed screen.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class OffSeasonClient {
    private OffSeasonClient(){}
    private static long until=-1;private static double x,y,z;private static float yaw;
    public static void accept(OffSeasonWatchPayload p){
        var mc=Minecraft.getInstance();
        if(p.ticks()<=0||mc.level==null){until=-1;return;}
        x=p.x();y=p.y();z=p.z();yaw=p.yaw();until=mc.level.getGameTime()+p.ticks();
    }
    public static boolean watching(){var mc=Minecraft.getInstance();return until>=0&&mc.level!=null&&mc.player!=null&&mc.level.getGameTime()<until;}
    public static double x(){return x;}
    public static double y(){return y;}
    public static double z(){return z;}
    public static float yaw(){return yaw;}
    @SubscribeEvent public static void hud(RenderGuiLayerEvent.Pre e){if(watching())e.setCanceled(true);}
    @SubscribeEvent public static void bedScreen(ScreenEvent.Render.Pre e){if(watching()&&e.getScreen() instanceof InBedChatScreen)e.setCanceled(true);}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){until=-1;}
}
