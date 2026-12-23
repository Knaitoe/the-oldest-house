package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): one of a range's bows, lent by its target ({@link ArcheryRanges}). It is drawn like any bow. The aim settles
 * as the string comes back, holds for a breath or two and then begins to shake; crouching halves that. The wander is worked out the same way on
 * both sides from how long the bow has been drawn, so the view wanders with it (client/ArcheryClient) and the arrow goes where the crosshair was.
 */
public final class RangeBowItem extends Item {
    /** How fast an arrow leaves a bow that is fully drawn, in blocks a tick. */
    public static final float SPEED=2;
    public RangeBowItem(Properties p){super(p);}
    /** How far a bow is drawn after this long, from 0 to 1. */
    public static float pull(float held){float f=held/20;f=(f*f+f*2)/3;return Math.min(1,f);}
    @Override public int getUseDuration(ItemStack s,LivingEntity e){return 72000;}
    @Override public UseAnim getUseAnimation(ItemStack s){return UseAnim.BOW;}
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
        var s=p.getItemInHand(hand);
        if(!LentThings.free(s)){if(p instanceof ServerPlayer sp)ArcheryRanges.hold(sp,s);return InteractionResultHolder.fail(s);}
        if(!l.isClientSide)l.playSound(null,p.getX(),p.getEyeY(),p.getZ(),CampGamesRegistry.BOW_DRAW.get(),SoundSource.PLAYERS,.5F,1);
        p.startUsingItem(hand);return InteractionResultHolder.consume(s);
    }
    @Override public void releaseUsing(ItemStack s,Level l,LivingEntity e,int left){if(e instanceof ServerPlayer p)ArcheryRanges.loose(p,s,getUseDuration(s,e)-left);}
    @Override public void inventoryTick(ItemStack s,Level l,Entity e,int slot,boolean selected){if(!l.isClientSide&&e instanceof ServerPlayer p&&!ArcheryRanges.keeps(p,s))s.setCount(0);}
    /** Crouching, used on the target, it is hung up again; standing, the target tells whose arrow it is. */
    @Override public InteractionResult useOn(UseOnContext c){
        var s=c.getLevel().getBlockState(c.getClickedPos());if(!ArcheryTargetBlock.is(s)||c.getPlayer()==null)return InteractionResult.PASS;
        if(c.getPlayer() instanceof ServerPlayer p)ArcheryRanges.use(p,ArcheryTargetBlock.foot(s,c.getClickedPos()));
        return InteractionResult.sidedSuccess(c.getLevel().isClientSide);
    }
    @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){if(LentThings.lent(s))lines.add(Component.literal("Crouch and use the target to hang it up.").withStyle(ChatFormatting.GRAY));}
    @Override public boolean shouldCauseReequipAnimation(ItemStack from,ItemStack to,boolean slotChanged){return slotChanged||!to.is(from.getItem());}

    /** How far the aim wanders, in degrees, when a bow has been drawn this long. */
    public static double amplitude(float held,boolean crouching){
        double a=held<20?1.9-(1.9-.5)*held/20:held<44?.5:Math.min(4,.5+(held-44)*.055);
        return crouching?a/2:a;
    }
    /** Where the aim has wandered to, as yaw and pitch in degrees. */
    public static double[] sway(float held,boolean crouching,double phase){
        double a=amplitude(held,crouching);
        return new double[]{a*(.74*Math.sin(held*.16+phase)+.26*Math.sin(held*.47+phase*1.7)),a*(.74*Math.sin(held*.12+phase*2.3)+.26*Math.sin(held*.41+phase*.6))};
    }
    /** Each archer's own wander, different for each arrow of a match. */
    public static double phase(UUID archer,int arrow){return Math.floorMod(archer.getMostSignificantBits()^archer.getLeastSignificantBits(),1000L)/1000.0*Math.PI*2+arrow*1.3;}
}
