package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 0.4.758 (docs/BUILDING_OUTSIDE_0_4_758.md): a story's piece as an item ({@link StoryPieces}). It places the kind it carries, turned
 * to face whoever sets it down (a thing against a wall faces away from the wall), and never inside the House.
 */
public final class PieceItem extends BlockItem {
    public PieceItem(Block block,Properties p){super(block,p);}
    @Override public Component getName(ItemStack s){return StoryPieces.name(getBlock(),StoryPieces.kind(s));}
    @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
        var story=StoryPieces.story(getBlock());
        if(story!=null)lines.add(Component.literal(story.title).withStyle(ChatFormatting.DARK_GRAY));
    }
    /** 0.4.800, the owner's playtest notes ("the Red Death mask, make it wearable"): the Masque's mask is worn on the head. */
    public static boolean mask(ItemStack s){return !s.isEmpty()&&s.getItem() instanceof PieceItem piece&&piece.getBlock()==LiteraryRegistry.MASQUE.get()&&"mask".equals(StoryPieces.kind(s));}
    @Override public @Nullable EquipmentSlot getEquipmentSlot(ItemStack s){return mask(s)?EquipmentSlot.HEAD:null;}
    /** The mask, used from the hand, is put on, and whatever was worn comes into the hand (as a helmet is). Anything else as a block. */
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        var s=player.getItemInHand(hand);if(!mask(s))return super.use(level,player,hand);
        var worn=player.getItemBySlot(EquipmentSlot.HEAD);
        if(ItemStack.matches(s,worn))return InteractionResultHolder.fail(s);
        if(!level.isClientSide())player.awardStat(Stats.ITEM_USED.get(this));
        var back=worn.isEmpty()?s:worn.copyAndClear();var on=player.isCreative()?s.copy():s.copyAndClear();
        player.setItemSlot(EquipmentSlot.HEAD,on);
        return InteractionResultHolder.sidedSuccess(back,level.isClientSide());
    }
    @Override public InteractionResult place(BlockPlaceContext c){
        var level=c.getLevel();
        if(HouseDimensions.isHouseDimension(level.dimension())){
            if(c.getPlayer()!=null&&!level.isClientSide())c.getPlayer().displayClientMessage(Component.literal("It does not belong in here."),true);
            return InteractionResult.FAIL;
        }
        var at=c.getClickedPos();var done=super.place(c);
        if(done.consumesAction()&&level instanceof ServerLevel l&&StoryPieces.isPiece(l.getBlockState(at).getBlock()))PlacedPieces.add(l,at);
        return done;
    }
    @Override protected @Nullable BlockState getPlacementState(BlockPlaceContext c){
        var s=getBlock().getStateForPlacement(c);if(s==null)return null;
        var props=c.getItemInHand().get(DataComponents.BLOCK_STATE);if(props!=null)s=props.apply(s);
        // Every piece with a facing turns to whoever sets it down, whatever block class carries the property and whatever facing the
        // kind was recorded with in its story.
        var toward=c.getHorizontalDirection().getOpposite();
        if(s.hasProperty(BlockStateProperties.HORIZONTAL_FACING))s=s.setValue(BlockStateProperties.HORIZONTAL_FACING,toward);
        else if(s.hasProperty(BlockStateProperties.FACING)&&BlockStateProperties.FACING.getPossibleValues().contains(toward))s=s.setValue(BlockStateProperties.FACING,toward);
        return canPlace(c,s)?s:null;
    }
}
