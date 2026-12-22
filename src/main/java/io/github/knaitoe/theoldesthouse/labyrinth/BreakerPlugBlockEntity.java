package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseDimensionMirror;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 0.4.816: a mounted fuse (BreakerPlugBlock). It holds the fuse itself, with its keeper's mark, and while loaded it is counted in
 * {@link #MOUNTED} so that the keeper's nearness to it can be found without searching the world.
 */
public final class BreakerPlugBlockEntity extends BlockEntity implements HouseDimensionMirror.Keeps {
    /** Every loaded mounted fuse on the server, by level. */
    static final Map<ResourceKey<Level>,Set<BlockPos>> MOUNTED=new HashMap<>();
    private ItemStack fuse=ItemStack.EMPTY;
    public BreakerPlugBlockEntity(BlockPos pos,BlockState s){super(EndingKeepsakeRegistry.PLUG_ENTITY.get(),pos,s);}
    public ItemStack fuse(){return fuse;}
    @Override public String kept(){return "Fuse";}
    void hold(ItemStack s){fuse=s;setChanged();}
    void clear(){fuse=ItemStack.EMPTY;}
    /** Counted as soon as it is mounted, not only once the level next loads its new block entities. */
    void count(){if(level!=null&&!level.isClientSide)MOUNTED.computeIfAbsent(level.dimension(),k->new HashSet<>()).add(worldPosition.immutable());}
    @Override public void onLoad(){super.onLoad();count();}
    @Override public void setRemoved(){super.setRemoved();if(level!=null&&!level.isClientSide){var set=MOUNTED.get(level.dimension());if(set!=null)set.remove(worldPosition);}}
    @Override public void onChunkUnloaded(){super.onChunkUnloaded();if(level!=null&&!level.isClientSide){var set=MOUNTED.get(level.dimension());if(set!=null)set.remove(worldPosition);}}
    @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider r){super.saveAdditional(t,r);if(!fuse.isEmpty())t.put("Fuse",fuse.save(r));}
    @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider r){super.loadAdditional(t,r);fuse=t.contains("Fuse")?ItemStack.parse(r,t.getCompound("Fuse")).orElse(ItemStack.EMPTY):ItemStack.EMPTY;}
}
