package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBetweenRoom;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * 0.4.830: what stands on the House's own ground is found by the next reader as it was found by this one.
 * <p>
 * Nothing can be broken or built there ({@link LabyrinthDoors#onBreak}, {@link LabyrinthDoors#onPlace}), but the game asks neither
 * question about a bucket that is poured or filled, a candle pinched out, a pot emptied or filled, a cauldron, a composter or a shelf of
 * painted books that is used, a field that is trodden down, or a jar that is shot at. A story's ledger could be washed away with one
 * bucket, and it stayed away, for everybody. What a story does itself with such a thing is none of this: its own handler has the click
 * first. And what a reader may set down somewhere is theirs to use there ({@link LabyrinthDoors#maySet}).
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class Unspoiled {
    private Unspoiled(){}

    /** Ground that stays as it is found: the halls and stories, every reader's own copies of them, the room between two rooms, and the dream. */
    public static boolean holds(ServerLevel l,BlockPos at){return LabyrinthDoors.isProtected(l,at)||HouseBetweenRoom.isProtectedInPocket(l,at)||SphinxDream.holds(l,at);}

    /** A bucket goes by the reader's look alone and no block is asked about it, so this looks where it will: at what it would fill from, or pour on or beside. */
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void bucket(PlayerInteractEvent.RightClickItem e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!(e.getItemStack().getItem() instanceof BucketItem bucket))return;
        var eye=p.getEyePosition();var fluids=bucket.content==Fluids.EMPTY?ClipContext.Fluid.SOURCE_ONLY:ClipContext.Fluid.NONE;var l=p.serverLevel();
        var hit=l.clip(new ClipContext(eye,eye.add(p.getLookAngle().scale(p.blockInteractionRange())),ClipContext.Block.OUTLINE,fluids,p));
        if(hit.getType()!=HitResult.Type.BLOCK||!holds(l,hit.getBlockPos())&&!holds(l,hit.getBlockPos().relative(hit.getDirection())))return;
        e.setCanceled(true);e.setCancellationResult(InteractionResult.FAIL);undo(p,line(bucket));
    }
    private static String line(BucketItem bucket){return bucket.content==Fluids.EMPTY?"The bucket comes up dry.":"Nothing leaves the bucket.";}

    /** A click no story has had anything to say to, on a thing the game would now use up. What is in the hand is still asked, as it is for a reader who crouches. */
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void hand(PlayerInteractEvent.RightClickBlock e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator()||e.getUseBlock().isFalse())return;
        if(p.isSecondaryUseActive()&&!(p.getMainHandItem().isEmpty()&&p.getOffhandItem().isEmpty()))return;
        var stands=p.serverLevel().getBlockState(e.getPos());var line=spoils(stands,e.getItemStack());
        if(line==null||!LabyrinthDoors.isProtected(p.serverLevel(),e.getPos())||LabyrinthDoors.maySet(p,p.serverLevel(),e.getPos(),stands))return;
        e.setUseBlock(TriState.FALSE);undo(p,line);
    }
    /** What the reader sees when it won't be used, empty when they are told nothing; null for a click that takes nothing away. */
    private static @Nullable String spoils(BlockState stands,ItemStack held){
        return switch(stands.getBlock()){
            case AbstractCandleBlock candle when held.isEmpty()&&stands.getValue(AbstractCandleBlock.LIT)->"The flame leans away from your fingers.";
            case FlowerPotBlock pot->pot.getPotted()==Blocks.AIR?"":"It won't come up. The roots have filled the pot.";
            case DecoratedPotBlock jar when !held.isEmpty()->"The jar is full to the neck already.";
            case CakeBlock cake when stands.getValue(CakeBlock.BITES)==CakeBlock.MAX_BITES->"One slice left. Nobody wants to be the one.";
            case AbstractCauldronBlock cauldron when !held.isEmpty()->held.getItem() instanceof BucketItem bucket?line(bucket):"";
            case ComposterBlock heap->"";
            case ChiseledBookShelfBlock shelf->"";
            default->null;
        };
    }
    /** The reader's own game has already filled the bucket, picked the flower and eaten the slice, and is not told otherwise by itself. */
    private static void undo(ServerPlayer p,String line){
        p.containerMenu.sendAllDataToRemote();p.resetSentInfo();if(!line.isEmpty())p.displayClientMessage(Component.literal(line),true);
    }

    /** Nobody treads down a field that is part of a story, and no animal does. */
    @SubscribeEvent public static void trample(BlockEvent.FarmlandTrampleEvent e){if(e.getLevel() instanceof ServerLevel l&&holds(l,e.getPos()))e.setCanceled(true);}
}
