package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.TetherSound;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

/**
 * 0.4.779, Tether as the reader's own client has it (docs/TETHER_0_4_779.md): inside the suit. Every sound that was playing stops at
 * the door and every new one is dropped but the breathing, beat four's growl and the menu's clicks (labyrinth.TetherSound); the
 * breathing plays close and steady, for this reader alone; and in first person the visor's rim is drawn over the screen. The visor is
 * drawn at full strength whatever the comfort settings: the scene needs it seen.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class TetherClient {
    private TetherClient(){}
    static final ResourceLocation VISOR=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/gui/tether_visor.png");
    private static BlockPos cachedAt;private static boolean cachedHere,was;private static Object cachedLevel;
    private static Breath breath;private static int retry;

    /** Whether the camera stands in Tether's place, in the dimension outside the House. */
    public static boolean here(){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||!mc.level.dimension().equals(HouseDimensions.OUTSIDE)||!HouseSightlineState.hasOrigin())return false;
        var at=mc.gameRenderer.getMainCamera().getBlockPosition();
        if(cachedLevel!=mc.level||!at.equals(cachedAt)){cachedLevel=mc.level;cachedAt=at.immutable();cachedHere=LabyrinthPlaces.placeAt(HouseSightlineState.origin(),at)==LabyrinthPlace.TETHER;}
        return cachedHere;
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();boolean now=here();
        if(now&&!was){mc.getSoundManager().stop();mc.getMusicManager().stopPlaying();breath=null;}
        was=now;
        if(breath!=null&&(!now||mc.level!=breath.world||mc.player!=breath.reader)){mc.getSoundManager().stop(breath);breath=null;}
        if(!now)return;
        mc.getMusicManager().stopPlaying();
        if(breath!=null&&!mc.getSoundManager().isActive(breath)&&++retry>=40){retry=0;breath=null;}
        if(breath==null&&mc.player!=null&&mc.level!=null){breath=new Breath(mc.level,mc.player);retry=0;mc.getSoundManager().play(breath);}
    }

    @SubscribeEvent public static void sound(PlaySoundEvent e){
        var sound=e.getSound();if(sound!=null&&here()&&!TetherSound.kept(sound.getLocation()))e.setSound(null);
    }

    /** Close and inside the helmet, heard by this reader alone, steady. */
    private static final class Breath extends AbstractTickableSoundInstance {
        final ClientLevel world;final LocalPlayer reader;
        Breath(ClientLevel w,LocalPlayer p){super(TetherRegistry.BREATH.get(),SoundSource.PLAYERS,RandomSource.create());world=w;reader=p;looping=true;relative=true;attenuation=Attenuation.NONE;volume=.32F;x=y=z=0;}
        @Override public boolean canPlaySound(){return reader.isAlive();}
        @Override public void tick(){if(!here()||Minecraft.getInstance().player!=reader||Minecraft.getInstance().level!=world)stop();}
    }

    @EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
    public static final class Layer{
        private Layer(){}
        /** In first person, the visor's rim over the whole screen, beneath the HUD. */
        @SubscribeEvent public static void register(RegisterGuiLayersEvent e){
            e.registerBelowAll(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"tether_visor"),(g,delta)->{
                var mc=Minecraft.getInstance();if(mc.player==null||!mc.options.getCameraType().isFirstPerson()||!here())return;
                RenderSystem.enableBlend();
                g.blit(VISOR,0,0,-90,0F,0F,g.guiWidth(),g.guiHeight(),g.guiWidth(),g.guiHeight());
                RenderSystem.disableBlend();
            });
        }
    }
}
