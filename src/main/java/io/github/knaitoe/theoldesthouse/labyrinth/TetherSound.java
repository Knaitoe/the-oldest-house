package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

/**
 * 0.4.779, what a reader in Tether hears (docs/TETHER_0_4_779.md): their own breathing, the Minotaur's near growl when beat four
 * comes, and the menu's clicks, which are not of the world. Every other sound is cut (client.TetherClient). 0.4.780
 * (docs/TETHER_0_4_780.md) adds the quick breathing of the walk's end and the reel's first seconds (TetherReel.breath).
 */
public final class TetherSound {
    private TetherSound(){}
    public static final ResourceLocation BREATH=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"tether.breath");
    public static final ResourceLocation BREATH_QUICK=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"tether.breath_quick");
    public static final ResourceLocation GROWL=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"growl.near");
    /** The slider the breathing and the growl both follow, so a reader who turns hostile creatures down still hears the growl. */
    public static final SoundSource SOURCE=SoundSource.PLAYERS;
    /** Whether a sound is let through while the reader is in Tether. */
    public static boolean kept(ResourceLocation id){
        return id.equals(BREATH)||id.equals(BREATH_QUICK)||id.equals(GROWL)||id.getNamespace().equals("minecraft")&&id.getPath().startsWith("ui.");
    }
}
