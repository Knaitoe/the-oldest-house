package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.829: the near corner of a table tennis table, from where the ball, the paddles and the score are drawn (client/TableTennisClient). The
 * game itself is the server's ({@link TableTennisTables}), sent to everyone near enough to watch.
 */
public final class TableTennisBlockEntity extends BlockEntity {
    public TableTennisBlockEntity(BlockPos pos,BlockState state){super(CampGamesRegistry.TABLE_ENTITY.get(),pos,state);}
    /** The table and the ground a ball may reach round it, so that it is drawn while any of that is in view. */
    public AABB renderBox(){return AABB.ofSize(TableTennisBlock.middle(getBlockPos(),getBlockState().getValue(TableTennisBlock.FACING)).add(0,1.2,0),11,3.4,11);}
}
