package io.github.knaitoe.theoldesthouse.house;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Food that went off in the House (FoodGoesOff): named for what it was, fit for nothing but the composter. */
public final class SpoiledFoodItem extends Item {
    public SpoiledFoodItem(Properties properties){super(properties);}
    @Override public Component getName(ItemStack stack){
        var was=FoodGoesOff.was(stack);
        return was==Items.AIR?super.getName(stack):Component.translatable("item.the_oldest_house.spoiled_food.of",was.getName(new ItemStack(was)));
    }
}
