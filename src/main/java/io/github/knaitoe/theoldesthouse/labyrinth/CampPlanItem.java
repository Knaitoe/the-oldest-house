package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): a sheet out of Camp Wanaki's crafts binder, how to build one of its games. It hangs by the game itself, one
 * for each reader ({@link CampGames}). Read, it shows what goes where; at a crafting table it lies in the middle of what it is made of and comes back
 * to the grid ({@link KeepsakeKeyItem}).
 */
public final class CampPlanItem extends KeepsakeKeyItem {
    public enum Plan{
        TABLE_TENNIS("table_tennis_table","TablePlan"),ARCHERY("archery_target","TargetPlan");
        /** The recipe it draws, which is named for what it makes; and the name a reader's own is marked with. */
        public final String makes,key;
        Plan(String makes,String key){this.makes=makes;this.key=key;}
    }
    public final Plan plan;
    public CampPlanItem(Properties p,Plan plan){super(p,"camp_blood");this.plan=plan;}
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
        var s=p.getItemInHand(hand);if(l.isClientSide)io.github.knaitoe.theoldesthouse.client.CampPlanScreen.open(plan);return InteractionResultHolder.sidedSuccess(s,l.isClientSide);
    }
}
