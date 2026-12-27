package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;

/**
 * 0.4.839: one block of an outer wall, boarded on the outside and papered on the side it faces, for the rooms of a farmhouse whose walls are
 * one block thick. (Both sides had been clapboard.) Drawn by tools/draw_marsh_supper_art.py. 0.4.845: and any wall with a paper of its own on one side
 * (PartyWalls), which has it on its back.
 */
public class LinedWallBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<LinedWallBlock> CODEC=simpleCodec(LinedWallBlock::new);
    public LinedWallBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING);}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
}
