package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Pose;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** A private server lease keeps the real local collision body equal to the server's crawl. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class LiteraryCrawlClient {
    private static LocalPlayer player;private static Pose previousForced,previousDisplayed;private static int lease,source;private static net.minecraft.world.level.Level where;
    private LiteraryCrawlClient(){}
    public static void accept(boolean active){accept(active,0);}
    /** Who says so: 1 the film set's camera crawl, 0 the yacht's portholes, which the body has to be let over; 2, since 0.4.849, any other story's low way. */
    public static void accept(boolean active,int from){
        if(!active){clear();return;}var current=Minecraft.getInstance().player;var origin=HouseSightlineState.origin();if(current==null||origin==null&&from!=2)return;
        if(player!=current){clear();player=current;previousForced=player.getForcedPose();previousDisplayed=player.getPose();}
        player.setForcedPose(Pose.SWIMMING);player.setPose(Pose.SWIMMING);player.refreshDimensions();
        source=from;where=player.level();PortholeCrawl.local(player,from==0?LabyrinthPlaces.base(origin,LabyrinthPlace.ELK_CARCASSES):null);lease=30;
    }
    private static void clear(){
        if(player!=null){PortholeCrawl.local(player,null);if(player.getForcedPose()==Pose.SWIMMING){player.setForcedPose(previousForced);player.setPose(previousForced!=null?previousForced:PortholeCrawl.fits(player,previousDisplayed)?previousDisplayed:Pose.SWIMMING);player.refreshDimensions();}}
        player=null;previousForced=null;previousDisplayed=null;where=null;lease=0;
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){clear();}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        if(player==null)return;var mc=Minecraft.getInstance();if(--lease<=0||mc.player!=player||!player.isAlive()||player.isSpectator()||mc.level==null||mc.level!=where||source!=2&&!mc.level.dimension().equals(source==1?HouseDimensions.INTERIOR:HouseDimensions.OUTSIDE))clear();
    }
}
