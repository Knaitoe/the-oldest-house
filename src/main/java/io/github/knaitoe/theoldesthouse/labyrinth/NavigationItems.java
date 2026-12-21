package io.github.knaitoe.theoldesthouse.labyrinth;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public final class NavigationItems {
    private NavigationItems(){}
    public static final class Chalk extends Item {
        public Chalk(Properties properties){super(properties);}
        @Override public InteractionResult useOn(UseOnContext context) {
            if(!(context.getPlayer() instanceof ServerPlayer player))return InteractionResult.SUCCESS;
            if(!NavigationAids.allowed(player))return InteractionResult.PASS;
            var clicked=context.getClickedPos();
            // 0.4.199: the chalk on a mark rubs it out too, sneaking or not, as an empty hand does.
            if(player.serverLevel().getBlockState(clicked).is(HouseBlocks.CHALK_MARK.get())){NavigationAids.rub(player,clicked);return InteractionResult.CONSUME;}
            var pos=clicked.relative(context.getClickedFace());
            if(NavigationAids.placeChalk(player.serverLevel(),pos,context.getClickedFace(),player.getDirection())) {
                NavigationAids.remember(player.serverLevel(),pos,player.getUUID(),true);
                context.getItemInHand().hurtAndBreak(1,player,context.getHand()==InteractionHand.MAIN_HAND?EquipmentSlot.MAINHAND:EquipmentSlot.OFFHAND);
                return InteractionResult.CONSUME;
            }
            ExpeditionRhythm.refuse(player,pos,"chalk_surface","The chalk needs a solid surface and room for its mark.");return InteractionResult.FAIL;
        }
    }
    /**
     * A ball of string from the House's stores (HouseDrawers.Store): wound onto a trail spool the reader carries, it puts back sixty-four
     * steps of trail on the first spool that has run down, never past full, and is used up. With no spool, or only full ones, it is
     * kept, and the reader is told why.
     */
    public static final class Ball extends Item {
        public static final int WINDS=64;
        public static final String WOUND="You wind the string onto your spool.",NO_SPOOL="You have no spool to wind it onto.",FULL="Your spool will take no more.",
                NOT_HERE="The string will not stay on the spool here.";
        public Ball(Properties properties){super(properties);}
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
            var ball=player.getItemInHand(hand);ItemStack worn=null;boolean any=false;
            for(int i=0;i<player.getInventory().getContainerSize()&&worn==null;i++){
                var item=player.getInventory().getItem(i);
                if(!item.is(LabyrinthRegistry.TRAIL_SPOOL.get()))continue;
                any=true;if(item.isDamaged())worn=item;
            }
            if(worn==null){
                if(player instanceof ServerPlayer server)server.displayClientMessage(Component.literal(any?FULL:NO_SPOOL),true);
                // Answered, not failed: a failed hand passes the click to the other, and a spool held there would be knotted or cut.
                return InteractionResultHolder.consume(ball);
            }
            // The House's own string: it winds where the House's verbs answer and out in the reader's own world, never in a story.
            if(player instanceof ServerPlayer server&&!HouseGround.stands(server)&&!HouseDimensions.ownWorld(server.level())){
                server.displayClientMessage(Component.literal(NOT_HERE),true);
                return InteractionResultHolder.consume(ball);
            }
            if(player instanceof ServerPlayer server){
                worn.setDamageValue(Math.max(0,worn.getDamageValue()-WINDS));
                ball.consume(1,server);
                level.playSound(null,server.getX(),server.getY(),server.getZ(),SoundEvents.WOOL_HIT,SoundSource.PLAYERS,.4f,1.3f);
                server.displayClientMessage(Component.literal(WOUND),true);
            }
            return InteractionResultHolder.sidedSuccess(ball,level.isClientSide());
        }
    }
    public static final class Spool extends Item {
        public Spool(Properties properties){super(properties);}
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
            if(player instanceof ServerPlayer server)NavigationAids.toggle(server);
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),level.isClientSide());
        }
        @Override public InteractionResult useOn(UseOnContext context) {
            if(context.getPlayer() instanceof ServerPlayer player)NavigationAids.toggle(player);
            return InteractionResult.SUCCESS;
        }
    }
}
