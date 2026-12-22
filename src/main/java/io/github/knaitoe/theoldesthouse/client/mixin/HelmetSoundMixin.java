package io.github.knaitoe.theoldesthouse.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.knaitoe.theoldesthouse.client.LakeHouseAtmosphere;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 0.4.826: what the golden helmet lets through at home (LakeHouseAtmosphere), told to the engine as it asks a sound how loud and how high
 * it is. The sound itself stays the one the game started. Until now another was put in its place, which the game could not find again: a
 * record taken out of its jukebox played on, and the dragon's music began anew every tick.
 */
@Mixin(SoundEngine.class)
public abstract class HelmetSoundMixin {
    @ModifyExpressionValue(method={"play","calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F"},at=@At(value="INVOKE",target="Lnet/minecraft/client/resources/sounds/SoundInstance;getVolume()F"))
    private float theOldestHouse$quieter(float volume){return LakeHouseAtmosphere.volume(volume);}
    @ModifyExpressionValue(method="calculatePitch",at=@At(value="INVOKE",target="Lnet/minecraft/client/resources/sounds/SoundInstance;getPitch()F"))
    private float theOldestHouse$lower(float pitch,SoundInstance sound){return LakeHouseAtmosphere.pitch(pitch,sound.getSource());}
}
