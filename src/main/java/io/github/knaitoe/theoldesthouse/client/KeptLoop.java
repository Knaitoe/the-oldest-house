package io.github.knaitoe.theoldesthouse.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/**
 * 0.4.826: a sound that goes on for as long as something does. When the sound device changes (headphones put in, or taken out) or the
 * resource packs are loaded again, the game lets every sound go without telling it, and a loop remembered only as started was silent for
 * the rest of the stay; so was one whose slider had been at nothing for a moment. Whoever keeps one asks each tick whether it is
 * {@link #lost}, and starts another in its place.
 */
abstract class KeptLoop extends AbstractTickableSoundInstance {
    /** How many ticks it may be away before another is started, so that where nothing can be played it is not tried every tick. */
    private static final int AWAY=40;
    private int away;private boolean cut;
    /** At the listener, unless whoever makes it says otherwise. */
    KeptLoop(SoundEvent e,SoundSource s){super(e,s,SoundInstance.createUnseededRandom());looping=true;delay=0;relative=true;attenuation=Attenuation.NONE;}
    /** Whether it is over: it has stopped, or the game has let it go. */
    final boolean lost(){
        if(isStopped())return true;
        var mc=Minecraft.getInstance();
        // With its own slider at nothing the game cuts it off, and still calls it active; it comes back once it can be heard again.
        if(mc.options.getSoundSourceVolume(getSource())<=0){cut=true;away=0;return false;}
        if(mc.isPaused()||mc.options.getSoundSourceVolume(SoundSource.MASTER)<=0||!cut&&mc.getSoundManager().isActive(this)){away=0;return false;}
        if(++away<AWAY)return false;
        stop();return true;
    }
}
