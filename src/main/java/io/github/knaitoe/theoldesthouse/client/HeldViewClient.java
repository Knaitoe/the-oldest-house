package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.network.HeldViewPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * 0.4.814, Off Season (labyrinth.OffSeason, docs/OFF_SEASON_0_4_814.md): the view from above, on the reader's own client. While it
 * lasts the camera hangs over their bed looking down at their own sleeping body (mixin.HeldViewCameraMixin), and nothing else is
 * drawn over the world: no bar, no hand, no sleep darkening, no bed screen.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class HeldViewClient {
    private HeldViewClient(){}
    private static long until=-1;private static double x,y,z;private static float yaw,pitch;
    public static void accept(HeldViewPayload p){
        var mc=Minecraft.getInstance();
        if(p.ticks()<=0||mc.level==null){until=-1;return;}
        x=p.x();y=p.y();z=p.z();yaw=p.yaw();pitch=p.pitch();until=mc.level.getGameTime()+p.ticks();
    }
    public static boolean watching(){var mc=Minecraft.getInstance();return until>=0&&mc.level!=null&&mc.player!=null&&mc.level.getGameTime()<until;}
    public static double x(){return x;}
    public static double y(){return y;}
    public static double z(){return z;}
    public static float yaw(){return yaw;}
    public static float pitch(){return pitch;}
    @SubscribeEvent public static void hud(RenderGuiLayerEvent.Pre e){if(watching())e.setCanceled(true);}
    /** 0.4.826: the reader's own hand, which the game draws over any first-person view, wherever the camera is. A sleeper has none; one who looks back at themselves on the train is awake. */
    @SubscribeEvent public static void hand(RenderHandEvent e){if(watching())e.setCanceled(true);}
    @SubscribeEvent public static void bedScreen(ScreenEvent.Render.Pre e){if(watching()&&e.getScreen() instanceof InBedChatScreen)e.setCanceled(true);}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){until=-1;}
}
