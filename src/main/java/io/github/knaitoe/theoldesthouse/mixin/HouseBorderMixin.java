package io.github.knaitoe.theoldesthouse.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.knaitoe.theoldesthouse.house.HouseBorder;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** 0.4.826: a server's border stops at the House's door, on both sides of the connection ({@link HouseBorder}). */
@Mixin(Level.class)
public abstract class HouseBorderMixin {
    @Shadow public abstract ResourceKey<Level> dimension();

    @ModifyReturnValue(method="getWorldBorder",at=@At("RETURN"))
    private WorldBorder houseBorder(WorldBorder given){return HouseDimensions.isHouseDimension(dimension())?HouseBorder.WIDEST:given;}
}
