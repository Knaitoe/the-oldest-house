package io.github.knaitoe.theoldesthouse.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.knaitoe.theoldesthouse.client.DeerRoadClient;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 0.4.839: the rain stops at the roof of a car that is drawn moving over the road ({@link DeerRoadClient#underTheRain}). */
@Mixin(LevelRenderer.class)
public abstract class CarRainMixin {
    @WrapOperation(method="renderSnowAndRain",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"))
    private int house$onTheCarsRoof(Level level,Heightmap.Types kind,int x,int z,Operation<Integer> height){return DeerRoadClient.underTheRain(height.call(level,kind,x,z),x,z);}
}
