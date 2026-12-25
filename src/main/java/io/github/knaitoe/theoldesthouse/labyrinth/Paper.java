package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.FluidState;

/**
 * 0.4.833: a copied home on paper, before a block of it is laid: what was taken of it, moved to where it is going to stand and cut off
 * where the House's own part begins, and over that whatever the House lays there. Nothing here belongs to a level, so it can be worked on
 * beside the server's own thread.
 */
final class Paper implements Ground {
    private static final BlockState AIR=Blocks.AIR.defaultBlockState();
    private final RoomSnapshot home;private final BlockPos shift;private final int end;
    /** Blocks of other makers that cannot say what they are like without a level round them: on paper they are whole. */
    private final Set<BlockState> strange=Collections.newSetFromMap(new IdentityHashMap<>());
    private final Map<BlockPos,BlockState> laid=new LinkedHashMap<>();

    /** @param end the last row, to the south, in which anything of the home stands */
    Paper(RoomSnapshot home,BlockPos shift,int end){
        this.home=home;this.shift=shift.immutable();this.end=end;
        for(var s:home.palette())try{
            s.getCollisionShape(this,shift);s.getShape(this,shift);s.getVisualShape(this,shift,net.minecraft.world.phys.shapes.CollisionContext.empty());for(var side:Direction.values())s.isFaceSturdy(this,shift,side);
        }catch(RuntimeException needsMore){strange.add(s);}
    }
    /** The cells of the home that are laid. */
    BoundingBox box(){var low=home.min().offset(shift);var high=home.max().offset(shift);return new BoundingBox(low.getX(),low.getY(),low.getZ(),high.getX(),high.getY(),Math.min(high.getZ(),end));}
    /** What of the home stands in a cell, whatever has been laid over it; null where nothing of it does. */
    @Nullable BlockState own(BlockPos at){return at.getZ()>end?null:home.stateAt(at.subtract(shift));}
    /** All that is laid besides the home. */
    Map<BlockPos,BlockState> laid(){return laid;}
    /** What will stand in a cell. */
    BlockState real(BlockPos at){var s=laid.get(at);if(s!=null)return s;s=own(at);return s==null?AIR:s;}

    @Override public void put(BlockPos at,BlockState state){laid.put(at.immutable(),state);}
    @Override public boolean holds(BlockPos at){var s=real(at);return s.hasBlockEntity()||!laid.containsKey(at)&&LiteraryFrozenBlock.freezes(s);}
    /** What loses its hold is taken away once it all stands. */
    @Override public boolean hung(BlockPos at,BlockState state){return false;}
    @Override public BlockState boards(){return Blocks.SMOOTH_STONE.defaultBlockState();}
    @Override public BlockState planks(){return Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState();}
    @Override public @Nullable BlockEntity getBlockEntity(BlockPos at){return null;}
    @Override public BlockState getBlockState(BlockPos at){var s=real(at);return !strange.isEmpty()&&strange.contains(s)?Blocks.STONE.defaultBlockState():s;}
    @Override public FluidState getFluidState(BlockPos at){return getBlockState(at).getFluidState();}
    @Override public int getHeight(){return 4096;}
    @Override public int getMinBuildHeight(){return -2048;}
}
