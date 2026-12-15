package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

/** 0.4.810, A Good Night Out: a drink from the club's bar (GoodNightOut.drink), drunk like a potion, its effects carried in its potion
 *  contents; it leaves the club's empty glass, marked as the drink was, so the club put back takes that too. */
public final class ClubDrinkItem extends Item {
    public ClubDrinkItem(Properties p){super(p);}
    @Override public UseAnim getUseAnimation(ItemStack s){return UseAnim.DRINK;}
    @Override public int getUseDuration(ItemStack s,LivingEntity e){return 32;}
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){return ItemUtils.startUsingInstantly(l,p,h);}
    @Override public ItemStack finishUsingItem(ItemStack s,Level l,LivingEntity e){
        var p=e instanceof Player q?q:null;
        if(p instanceof ServerPlayer sp)net.minecraft.advancements.CriteriaTriggers.CONSUME_ITEM.trigger(sp,s);
        if(!l.isClientSide)s.getOrDefault(DataComponents.POTION_CONTENTS,PotionContents.EMPTY).forEachEffect(x->e.addEffect(x));
        var glass=new ItemStack(GoodNightRegistry.GLASS.get());var d=s.get(DataComponents.CUSTOM_DATA);if(d!=null)glass.set(DataComponents.CUSTOM_DATA,d);
        if(p!=null){p.awardStat(Stats.ITEM_USED.get(this));s.consume(1,p);}
        e.gameEvent(GameEvent.DRINK);
        if(p!=null&&p.hasInfiniteMaterials())return s;
        if(s.isEmpty())return glass;
        if(p!=null&&!p.getInventory().add(glass))p.drop(glass,false);
        return s;
    }
}
