package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.830: a window in the slope of the drowned house's roof. It rises toward FACING, as the shingles beside it do. With every lamp in the house on it is lit, for
 * whoever the lamps are on for: it is what can be seen from the raft.
 */
public final class LakeSkylightBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<LakeSkylightBlock> CODEC=simpleCodec(LakeSkylightBlock::new);
    public static final BooleanProperty LIT=BlockStateProperties.LIT,WATERLOGGED=BlockStateProperties.WATERLOGGED;
    public LakeSkylightBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(LIT,false).setValue(WATERLOGGED,true));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,LIT,WATERLOGGED);}
    @Override protected FluidState getFluidState(BlockState s){return s.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(s);}
    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState other,LevelAccessor l,BlockPos at,BlockPos from){if(s.getValue(WATERLOGGED))l.scheduleTick(at,Fluids.WATER,Fluids.WATER.getTickDelay(l));return super.updateShape(s,d,other,l,at,from);}
    /** The two steps of the course it stands in for. */
    private static final VoxelShape NORTH=Shapes.or(box(0,0,0,16,8,16),box(0,8,0,16,16,8)),SOUTH=Shapes.or(box(0,0,0,16,8,16),box(0,8,8,16,16,16)),
        EAST=Shapes.or(box(0,0,0,16,8,16),box(8,8,0,16,16,16)),WEST=Shapes.or(box(0,0,0,16,8,16),box(0,8,0,8,16,16));
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){return switch(s.getValue(FACING)){case SOUTH->SOUTH;case EAST->EAST;case WEST->WEST;default->NORTH;};}
    @Override protected VoxelShape getOcclusionShape(BlockState s,BlockGetter l,BlockPos at){return Shapes.empty();}
}
