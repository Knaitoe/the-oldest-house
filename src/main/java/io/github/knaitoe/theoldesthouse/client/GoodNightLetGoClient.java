package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople;
import io.github.knaitoe.theoldesthouse.network.GoodNightLetGoPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** December 12: an empty hand used on nothing while helping someone out of the club lets them go. Whether the reader is helping
 *  anyone is read from their own pace (GoodNightPeople.HELPING), which the server sets and the client is sent. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class GoodNightLetGoClient {
    private GoodNightLetGoClient(){}
    @SubscribeEvent public static void inAir(PlayerInteractEvent.RightClickEmpty e){
        if(e.getHand()!=InteractionHand.MAIN_HAND)return;var speed=e.getEntity().getAttribute(Attributes.MOVEMENT_SPEED);
        if(speed!=null&&speed.hasModifier(GoodNightPeople.HELPING)&&Minecraft.getInstance().getConnection()!=null)PacketDistributor.sendToServer(GoodNightLetGoPayload.INSTANCE);
    }
}
