package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.network.PinehookTimePayload;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 0.4.811, Pinehook (the owner: "Make sure scene is actually set to night when casey's plan goes into action"): the weekend's hour over
 * the lake (scene clock 23), sent by the server as the story moves. The sky goes over to it slowly, a minute or so from dusk to dark,
 * so a change of hour is an evening drawing in and not a cut.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class PinehookClient {
    private PinehookClient(){}
    /** Dusk, until the server says otherwise. */
    public static final long DUSK=12500;
    private static long target=-1;private static double shown=-1;
    public static void accept(PinehookTimePayload payload){target=payload.time();if(shown<0)shown=target;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(target<0)return;double gap=target-shown;double step=6;
        if(Math.abs(gap)<=step)shown=target;else shown+=Math.signum(gap)*step;}
    @SubscribeEvent public static void out(ClientPlayerNetworkEvent.LoggingOut e){target=-1;shown=-1;}
    /** At Pinehook (mode 23), the weekend's hour; anywhere else, what it would be. */
    public static long time(Level level,long ordinary){return NovelSceneClient.clockMode(level)==23?(shown<0?DUSK:(long)shown):ordinary;}
}
