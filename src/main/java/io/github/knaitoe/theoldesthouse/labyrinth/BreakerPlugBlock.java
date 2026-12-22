package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.816: the burnt fuse mounted on a wall (EndingKeepsakes). It keeps the very fuse that was mounted ({@link BreakerPlugBlockEntity}),
 * so its keeper's mark goes with it, and gives that fuse back when it comes off the wall, however it comes off. Facing is away from the
 * wall it is on.
 */
public final class BreakerPlugBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<BreakerPlugBlock> CODEC=simpleCodec(BreakerPlugBlock::new);
    private static final VoxelShape NORTH=box(5,4,12,11,12,16),SOUTH=box(5,4,0,11,12,4),EAST=box(0,4,5,4,12,11),WEST=box(12,4,5,16,12,11);
    public BreakerPlugBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter level,BlockPos pos,CollisionContext ctx){
        return switch(s.getValue(FACING)){case SOUTH->SOUTH;case EAST->EAST;case WEST->WEST;default->NORTH;};
    }
    /** It hangs from the wall behind it. */
    @Override protected boolean canSurvive(BlockState s,LevelReader level,BlockPos pos){
        Direction facing=s.getValue(FACING);BlockPos wall=pos.relative(facing.getOpposite());return level.getBlockState(wall).isFaceSturdy(level,wall,facing);
    }
    @Override protected BlockState updateShape(BlockState s,Direction dir,BlockState other,LevelAccessor level,BlockPos pos,BlockPos otherPos){
        return dir==s.getValue(FACING).getOpposite()&&!canSurvive(s,level,pos)?net.minecraft.world.level.block.Blocks.AIR.defaultBlockState():super.updateShape(s,dir,other,level,pos,otherPos);
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState s){return new BreakerPlugBlockEntity(pos,s);}
    @Override protected void onRemove(BlockState s,Level level,BlockPos pos,BlockState now,boolean moved){
        if(!s.is(now.getBlock())&&level.getBlockEntity(pos) instanceof BreakerPlugBlockEntity plug){
            // 0.4.826: where building is refused the wall is only being put back as it was, and the fuse is still in the hand.
            ItemStack fuse=plug.fuse();if(!fuse.isEmpty()&&!level.restoringBlockSnapshots)Containers.dropItemStack(level,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,fuse.copy());plug.clear();
        }
        super.onRemove(s,level,pos,now,moved);
    }
    /** Mounts this fuse on the face of the wall at {@code wall}, facing {@code face}; false if it cannot hang there. */
    public static boolean mount(Level level,BlockPos at,Direction face,ItemStack fuse){
        if(!face.getAxis().isHorizontal()||!level.getBlockState(at).canBeReplaced())return false;
        BlockState s=EndingKeepsakeRegistry.PLUG.get().defaultBlockState().setValue(FACING,face);if(!s.canSurvive(level,at))return false;
        if(level.isClientSide)return true;
        level.setBlock(at,s,3);if(level.getBlockEntity(at) instanceof BreakerPlugBlockEntity plug){plug.hold(fuse.copyWithCount(1));plug.count();}return true;
    }
}
