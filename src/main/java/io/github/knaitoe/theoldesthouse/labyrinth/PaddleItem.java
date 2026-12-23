package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): a table tennis paddle. A table lends one to whoever takes an end of it ({@link TableTennisTables}) and has
 * it back when they go. Held, both mouse buttons strike the ball (client/TableTennisClient); crouching, using it on the table puts it down.
 */
public final class PaddleItem extends Item {
    public PaddleItem(Properties p){super(p);}
    @Override public void inventoryTick(ItemStack stack,Level level,Entity e,int slot,boolean selected){
        if(!level.isClientSide&&e instanceof ServerPlayer p&&!TableTennisTables.keeps(p,stack))stack.setCount(0);
    }
    @Override public InteractionResult useOn(UseOnContext c){
        var s=c.getLevel().getBlockState(c.getClickedPos());if(!TableTennisBlock.is(s)||c.getPlayer()==null)return InteractionResult.PASS;
        if(c.getPlayer() instanceof ServerPlayer p)TableTennisTables.use(p,TableTennisBlock.anchor(s,c.getClickedPos()));
        return InteractionResult.sidedSuccess(c.getLevel().isClientSide);
    }
    @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){if(LentThings.lent(s))lines.add(Component.literal("Crouch and use the table to put it down.").withStyle(ChatFormatting.GRAY));}
    /** A paddle breaks nothing and is no weapon. */
    @Override public boolean canAttackBlock(BlockState s,Level l,net.minecraft.core.BlockPos at,Player p){return false;}
    @Override public boolean onLeftClickEntity(ItemStack stack,Player p,Entity e){return LentThings.lent(stack);}
    @Override public boolean shouldCauseReequipAnimation(ItemStack from,ItemStack to,boolean slotChanged){return slotChanged||!to.is(from.getItem());}
}
