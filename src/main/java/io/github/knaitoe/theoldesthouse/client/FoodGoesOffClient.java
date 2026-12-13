package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.FoodGoesOff;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** 0.4.818, how far gone a reader's food is (FoodGoesOff), in words on its tooltip; spoiled food's name in a sour green. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class FoodGoesOffClient {
    private static final String[] STAGES={"Fresh","A little old","Starting to turn"};
    private FoodGoesOffClient(){}
    @SubscribeEvent public static void tooltip(ItemTooltipEvent e){
        var s=e.getItemStack();var lines=e.getToolTip();if(lines.isEmpty())return;
        if(FoodGoesOff.goneOff(s)){lines.set(0,lines.get(0).copy().withStyle(Style.EMPTY.withColor(0x8A9A4E)));lines.add(1,Component.literal("Gone off. Not fit to eat.").withStyle(ChatFormatting.GRAY));return;}
        var at=FoodGoesOff.at(s);var keeps=FoodGoesOff.keeps(s);var level=Minecraft.getInstance().level;
        if(at!=null&&level!=null){int stage=FoodGoesOff.stage(at-level.getGameTime());lines.add(1,Component.literal(STAGES[stage]).withStyle(stage==2?ChatFormatting.GOLD:ChatFormatting.GRAY));}
        else if(keeps!=null){lines.add(1,Component.literal(STAGES[FoodGoesOff.stage(keeps)]).withStyle(ChatFormatting.GRAY));lines.add(2,Component.literal("Keeps while you're out of the House.").withStyle(ChatFormatting.DARK_GRAY));}
    }
}
