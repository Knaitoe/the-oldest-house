package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 0.4.830: the raft's deck: peeled logs side by side, four to a block, half in the water; lashed over cross-poles; their ends where the raft ends, on the side it looks to. */
public final class RaftDeckBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<RaftDeckBlock> CODEC=simpleCodec(RaftDeckBlock::new);
    public enum Part implements StringRepresentable { MID,LASHED,END; @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);} }
    public static final EnumProperty<Part> PART=EnumProperty.create("part",Part.class);
    public static final BooleanProperty WATERLOGGED=BlockStateProperties.WATERLOGGED;
    public RaftDeckBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(PART,Part.MID).setValue(FACING,Direction.NORTH).setValue(WATERLOGGED,true));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(PART,FACING,WATERLOGGED);}
    public static BlockState of(Part part,Direction facing){return LakeHouseRegistry.RAFT_DECK.get().defaultBlockState().setValue(PART,part).setValue(FACING,facing);}
    @Override protected FluidState getFluidState(BlockState s){return s.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(s);}
    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState other,LevelAccessor l,BlockPos at,BlockPos from){if(s.getValue(WATERLOGGED))l.scheduleTick(at,Fluids.WATER,Fluids.WATER.getTickDelay(l));return super.updateShape(s,d,other,l,at,from);}
    /** Whole, so that a hull, a swimmer and whoever walks on it meet the same edge as ever. */
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){return Shapes.block();}
    @Override protected VoxelShape getOcclusionShape(BlockState s,BlockGetter l,BlockPos at){return Shapes.empty();}
}
