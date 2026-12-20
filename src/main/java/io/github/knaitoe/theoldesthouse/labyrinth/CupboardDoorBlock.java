package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 0.4.824, House hands (docs/superpowers/specs/2026-12-20-house-hands-design.md, 7.4): a linen cupboard's door, cut into a hall
 * wall by HouseSets. Room behind it for one reader standing. The door is the reader's to work from either side; it will not shut on
 * anybody, and it will not shut on two. Eased shut (crouched) it is barely heard; let go, it carries as far as a drawer yanked open.
 * Its FACING points from the hall into the recess, so the shut door lies flush with the hall wall.
 */
public final class CupboardDoorBlock extends DoorBlock {
    public CupboardDoorBlock(Properties p){super(BlockSetType.SPRUCE,p);}
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos at,Player player,BlockHitResult hit){
        if(l.isClientSide)return InteractionResult.SUCCESS;
        // Only on the House's own ground: a copy of one (a story's strip copies the vestibule it stands in) is only a door's picture.
        if(player instanceof ServerPlayer p&&l instanceof ServerLevel sl&&HouseHands.works(p,at))work(sl,p,at);
        return InteractionResult.CONSUME;
    }
    /** The door at this cell opened or shut by this reader; true when it moved. */
    public static boolean work(ServerLevel l,ServerPlayer p,BlockPos at){
        var s=l.getBlockState(at);if(!(s.getBlock() instanceof CupboardDoorBlock))return false;
        var foot=s.getValue(HALF)==DoubleBlockHalf.UPPER?at.below():at;var lower=l.getBlockState(foot);
        if(!(lower.getBlock() instanceof CupboardDoorBlock))return false;
        boolean shutting=lower.getValue(OPEN);
        if(shutting&&!room(l,foot,lower)){p.displayClientMessage(net.minecraft.network.chat.Component.literal(IN_THE_WAY).withStyle(net.minecraft.ChatFormatting.GRAY,net.minecraft.ChatFormatting.ITALIC),true);return false;}
        // Flags 10: the lower half is set and its update shapes the upper half to match, as a vanilla door is worked.
        l.setBlock(foot,lower.setValue(OPEN,!shutting),10);
        boolean eased=p.isShiftKeyDown();
        l.playSound(null,foot,shutting?SoundEvents.WOODEN_DOOR_CLOSE:SoundEvents.WOODEN_DOOR_OPEN,SoundSource.BLOCKS,eased?EASED:LET_GO,eased?.8F:1F);
        l.gameEvent(p,shutting?GameEvent.BLOCK_CLOSE:GameEvent.BLOCK_OPEN,foot);
        if(!eased)HallWalkers.heard(l,p,foot,HallWalkers.LIGHT);
        return true;
    }
    public static final String IN_THE_WAY="Someone is in the way.";
    /** How loud the door is eased, and let go. */
    public static final float EASED=.18F,LET_GO=.42F;
    /** Whether this open door, from its foot, can shut: it would close on nobody, and there is no more than one body behind it. */
    public static boolean room(ServerLevel l,BlockPos foot,BlockState lower){
        var shut=lower.setValue(OPEN,false);
        if(Occupancy.traps(l,foot,shut)||Occupancy.traps(l,foot.above(),shut.setValue(HALF,DoubleBlockHalf.UPPER)))return false;
        return bodies(l,foot)<=1;
    }
    /** Living bodies in the cupboard's two cells. */
    public static int bodies(ServerLevel l,BlockPos foot){
        return l.getEntitiesOfClass(LivingEntity.class,new AABB(foot).expandTowards(0,1,0).deflate(1e-3),e->e.isAlive()&&!e.isSpectator()&&!(e instanceof ArmorStand)).size();
    }
    /** Whether a reader stands shut in a cupboard: a shut cupboard door in the cell, at the feet or the head. */
    public static boolean inside(ServerPlayer p){
        var l=p.level();var feet=p.blockPosition();
        for(var c:new BlockPos[]{feet,feet.above()}){var s=l.getBlockState(c);if(s.getBlock() instanceof CupboardDoorBlock&&!s.getValue(OPEN))return true;}
        return false;
    }
}
