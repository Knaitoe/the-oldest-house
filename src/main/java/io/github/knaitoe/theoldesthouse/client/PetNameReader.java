package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadHall;
import io.github.knaitoe.theoldesthouse.labyrinth.PetNames;
import io.github.knaitoe.theoldesthouse.opening.KarenClientConfig;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/**
 * 0.4.784, Further Down (docs/FURTHER_DOWN_0_4_784.md): reads the names of the local player's own named pets from the other saves on
 * this computer, once a login, in the background, within {@link PetNames.Cap#DEFAULT}. The names stay here: the knock hall's collar
 * tag line is put together on this computer ({@link #shown}) and nothing is sent back. Off in the client settings, nothing is read.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class PetNameReader {
    private PetNameReader(){}
    private static volatile List<String> names=List.of();

    @SubscribeEvent public static void login(ClientPlayerNetworkEvent.LoggingIn event){start();}

    private static void start(){
        names=List.of();
        if(!KarenClientConfig.PET_NAMES.get())return;
        var mc=Minecraft.getInstance();if(mc.player==null)return;
        UUID id=mc.player.getUUID();Path saves=mc.gameDirectory.toPath().resolve("saves");
        // In single player the save being played is not one of the others.
        String skip=null;var server=mc.getSingleplayerServer();
        if(server!=null){var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName();if(root!=null)skip=root.toString();}
        String playing=skip;
        var reader=new Thread(()->{try{names=PetNames.read(saves,playing,id,PetNames.Cap.DEFAULT);}catch(Throwable e){names=List.of();/* whatever goes wrong reading, the tag falls back */}},"the_oldest_house pet names");
        reader.setDaemon(true);reader.setPriority(Thread.MIN_PRIORITY);reader.start();
    }
    /** The name for the tag from this computer's other saves; null while reading, with none, or with the setting off. */
    public static @Nullable String name(){
        if(!KarenClientConfig.PET_NAMES.get())return null;
        var found=names;return found.isEmpty()?null:found.get(0);
    }
    /** A hand on the collar tag: its line, from this computer's name first, then {@code here} from the world, then the blank tag. */
    public static void shown(String here){
        var mc=Minecraft.getInstance();if(mc.player!=null)mc.player.displayClientMessage(Component.literal(HouseReadHall.tagLine(name(),here)),true);
    }
}
