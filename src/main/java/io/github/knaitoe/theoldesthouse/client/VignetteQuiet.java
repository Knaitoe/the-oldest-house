package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryRooms;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;

/**
 * 0.4.813 (owner: "ensure vanilla minecraft music can't play during the vignette"): no game music in any story. The game's own
 * music manager picks a track by biome and time; inside a story it is told to pick none, and a track already going when the reader
 * steps in is stopped. The stories' own scores, tapes and radios are their own sound instances and play on.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class VignetteQuiet {
    private VignetteQuiet(){}
    static boolean inStory(){var mc=Minecraft.getInstance();return mc.level!=null&&HouseDimensions.isHouseDimension(mc.level.dimension())&&LiteraryRooms.quietsMusic(HerePlace.get());}
    @SubscribeEvent public static void choose(SelectMusicEvent e){if(inStory())e.setMusic(null);}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){var mc=Minecraft.getInstance();if(mc.player!=null&&mc.player.tickCount%10==0&&inStory())mc.getMusicManager().stopPlaying();}
}
