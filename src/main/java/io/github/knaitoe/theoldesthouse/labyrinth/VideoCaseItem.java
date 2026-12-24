package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 0.4.831: a case from the closed shop's shelves that still has its tape in it. A hand with it on a set that can play it puts the tape in; the case stays in the hand, and
 * with it the film ({@link ShelfFilms}).
 */
public final class VideoCaseItem extends Item {
    public final ShelfFilm film;
    public VideoCaseItem(Properties p,ShelfFilm film){super(p);this.film=film;}
    /** What its cover promises. */
    @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){lines.add(Component.literal(VideoCases.title(film).line()).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC));}
}
