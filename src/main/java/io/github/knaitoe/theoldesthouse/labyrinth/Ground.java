package io.github.knaitoe.theoldesthouse.labyrinth;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * 0.4.833: what a copied home stands on while the House sees to it that a reader can walk about in it: the level itself, or a plan of it on
 * paper ({@link Paper}), worked out before a block of it is laid.
 */
interface Ground extends BlockGetter {
    void put(BlockPos at,BlockState state);
    /** Whether more than a block stands there: something that holds something, or was stopped where it stood. */
    boolean holds(BlockPos at);
    /** Whether something held on to what is no longer there. */
    boolean hung(BlockPos at,BlockState state);
    /** What is laid to walk on where there was nothing, and what is set up where a wall is wanted. */
    default BlockState boards(){return WayIn.boards();}
    default BlockState planks(){return Blocks.SPRUCE_PLANKS.defaultBlockState();}

    static Ground of(ServerLevel level){return new Laid(level);}

    /** The level itself, in which everything is laid at once. */
    record Laid(ServerLevel level) implements Ground {
        private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
        @Override public void put(BlockPos at,BlockState state){BuildBlocks.set(level,at,state,F);}
        @Override public boolean holds(BlockPos at){return level.getBlockEntity(at)!=null;}
        /** What grows in a frozen field is as it was. */
        @Override public boolean hung(BlockPos at,BlockState s){
            if(s.getBlock() instanceof DoorBlock)return false;
            if(s.is(LiteraryRegistry.FROZEN.get())){s=LiteraryFrozenBlock.original(level,at);if(s.getBlock() instanceof BushBlock||s.getBlock() instanceof SugarCaneBlock||s.getBlock() instanceof CactusBlock)return false;}
            return !s.canSurvive(level,at);
        }
        @Override public @Nullable BlockEntity getBlockEntity(BlockPos at){return level.getBlockEntity(at);}
        @Override public BlockState getBlockState(BlockPos at){return level.getBlockState(at);}
        @Override public FluidState getFluidState(BlockPos at){return level.getFluidState(at);}
        @Override public int getHeight(){return level.getHeight();}
        @Override public int getMinBuildHeight(){return level.getMinBuildHeight();}
    }
}
