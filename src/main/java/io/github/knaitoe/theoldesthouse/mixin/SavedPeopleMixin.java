package io.github.knaitoe.theoldesthouse.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.entity.Visibility;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 0.4.826: a chunk's people are loaded once they can be found.
 * <p>
 * A chunk that is let go and asked for again before the server's tick is out still counts its entities as loaded, and hides them until it
 * has been taken up again: not one of them is found, by id or by place. Every scene that makes its people asks first whether the saved ones
 * have loaded, and in that moment each was told yes, found nobody, and made them a second time. Now the answer is no until they are seen.
 * <p>
 * Not required: another mod may keep entities its own way, and then the game's own answer stands.
 */
@Mixin(PersistentEntitySectionManager.class)
public abstract class SavedPeopleMixin {
    @Shadow @Final private Long2ObjectMap<Visibility> chunkVisibility;

    @ModifyReturnValue(method="areEntitiesLoaded",at=@At("RETURN"),require=0)
    private boolean houseSeesThem(boolean loaded,long chunk){return loaded&&chunkVisibility.get(chunk)!=Visibility.HIDDEN;}
}
