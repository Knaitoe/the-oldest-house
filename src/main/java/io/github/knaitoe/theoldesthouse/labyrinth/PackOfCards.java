package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;

/**
 * 0.4.797, Until Evening, the camp, part 8 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-8.md): the pack a dealer at
 * Lowry gives a reader who played. The owner: "Ensure that players who play cards are given a pack of cards they can use to play with
 * other players after the vignette." and "The pack could be signed by the npc who gave it to them too". It is the reader's own, not
 * lent, and leaves with them. Used on another player within four blocks, out of any story's copy, it deals them in (CardTables).
 */
public final class PackOfCards extends Item {
    public PackOfCards(Properties p){super(p);}
    public static final String NOBODY="Nobody to deal to.",NOT_HERE="Not here.";

    /** A pack signed inside the lid by {@code signer}. */
    public static ItemStack signed(String signer,String inscription){
        var s=new ItemStack(LowryRegistry.CARDS.get());
        var tag=new CompoundTag();tag.putString("Signer",signer);tag.putString("Inscription",inscription);
        s.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
        s.set(DataComponents.LORE,new ItemLore(List.of(Component.literal("Signed inside the lid:"),Component.literal(inscription))));
        return s;
    }
    /** Who signed a pack; empty for an unsigned one. */
    public static String signer(ItemStack s){var d=s.get(DataComponents.CUSTOM_DATA);return d==null?"":d.copyTag().getString("Signer");}
    /** The table's name for a game with this pack: "Ro's pack", or "A pack of cards" unsigned. */
    public static String title(ItemStack s){var w=signer(s);return w.isEmpty()?"A pack of cards":w+"'s pack";}

    /** In a story's copy, or the place between: the pack stays in the pocket there. */
    static boolean inStory(ServerPlayer p){
        var k=p.level().dimension();
        if(k==HouseDimensions.OUTSIDE||k==HouseDimensions.BETWEEN)return true;
        return LiteraryVignettes.current(p)!=null||ClassicsVignettes.current(p)!=null||NovelVignettes.current(p)!=null||HotelVignette.current(p)!=null;
    }

    /** The pack dealt to {@code other} by {@code holder}: what the holder is told, empty when the other is asked. */
    public static String deal(ServerPlayer holder,ServerPlayer other,ItemStack pack){
        if(inStory(holder)||inStory(other))return NOT_HERE;
        return CardTables.invite(holder,other,title(pack));
    }

    @Override public InteractionResult interactLivingEntity(ItemStack stack,Player player,LivingEntity target,InteractionHand hand){
        if(player.level().isClientSide)return target instanceof Player?InteractionResult.SUCCESS:InteractionResult.PASS;
        if(!(player instanceof ServerPlayer p)||!(target instanceof ServerPlayer o))return InteractionResult.PASS;
        var said=deal(p,o,stack);if(!said.isEmpty())p.displayClientMessage(Component.literal(said),true);
        return InteractionResult.CONSUME;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        var stack=player.getItemInHand(hand);
        if(player instanceof ServerPlayer p)p.displayClientMessage(Component.literal(inStory(p)?NOT_HERE:NOBODY),true);
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide());
    }
}
