package io.github.knaitoe.theoldesthouse.mixin;

import io.github.knaitoe.theoldesthouse.labyrinth.WeaponHistory;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 0.4.826: a thing that has been worn out comes apart. The game tells no listener of a bow, a crossbow or a trident that does (its event is
 * for what is used up by striking and digging), so the House is told here, while the thing can still be known ({@link WeaponHistory#gone}).
 */
@Mixin(ItemStack.class)
public abstract class WornOutMixin {
    @Inject(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void theHouseIsTold(int amount, ServerLevel level, LivingEntity holder, Consumer<Item> onBreak, CallbackInfo info) {
        WeaponHistory.gone(level.getServer(), (ItemStack) (Object) this);
    }
}
