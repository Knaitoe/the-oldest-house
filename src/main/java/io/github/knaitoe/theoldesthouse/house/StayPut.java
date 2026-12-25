package io.github.knaitoe.theoldesthouse.house;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;

/**
 * 0.4.834: the House's people take no seat but the House's own. The game's boats and carts take in whatever living thing they come up
 * against, and whoever of them was taken in so, the man at Holloway's camp for one, sat there for good. (On a lead they do not go
 * either: each of them says so.) The Pekingese is an animal like another, and once he is a reader's he goes along with them.
 */
@EventBusSubscriber(modid = TheOldestHouse.MOD_ID)
public final class StayPut {
    private StayPut() {
    }

    private static boolean ours(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace().equals(TheOldestHouse.MOD_ID);
    }

    @SubscribeEvent
    public static void mount(EntityMountEvent event) {
        Entity who = event.getEntityMounting();
        if (event.isMounting() && who instanceof LivingEntity && !(who instanceof TamableAnimal) && ours(who) && !ours(event.getEntityBeingMounted())) {
            event.setCanceled(true);
        }
    }
}
