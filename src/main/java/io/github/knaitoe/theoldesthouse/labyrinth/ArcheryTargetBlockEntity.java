package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** 0.4.829: the lower half of an archery target, from where its slate and the bows nobody has are drawn (client/ArcheryClient). */
public final class ArcheryTargetBlockEntity extends BlockEntity {
    public ArcheryTargetBlockEntity(BlockPos pos,BlockState state){super(CampGamesRegistry.TARGET_ENTITY.get(),pos,state);}
    public AABB renderBox(){return new AABB(getBlockPos()).expandTowards(0,1.2,0).inflate(.4,0,.4);}
}
