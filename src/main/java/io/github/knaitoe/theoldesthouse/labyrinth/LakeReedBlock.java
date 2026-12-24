package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 0.4.830: cattails in the shallows of the two lakes: a foot in the water, stem where they stand tall, and a head. A canoe, a hand or a body goes through them. */
public final class LakeReedBlock extends Block implements SimpleWaterloggedBlock {
    public static final MapCodec<LakeReedBlock> CODEC=simpleCodec(LakeReedBlock::new);
    public enum Part implements StringRepresentable { FOOT,STEM,HEAD; @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);} }
    public static final EnumProperty<Part> PART=EnumProperty.create("part",Part.class);
    /** Which of the four drawn clumps. */
    public static final IntegerProperty CLUMP=IntegerProperty.create("clump",0,3);
    public static final BooleanProperty WATERLOGGED=BlockStateProperties.WATERLOGGED;
    public LakeReedBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(PART,Part.HEAD).setValue(CLUMP,0).setValue(WATERLOGGED,false));}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(PART,CLUMP,WATERLOGGED);}
    public static BlockState of(Part part,int clump){return LakeHouseRegistry.REED.get().defaultBlockState().setValue(PART,part).setValue(CLUMP,clump).setValue(WATERLOGGED,part==Part.FOOT);}
    @Override protected FluidState getFluidState(BlockState s){return s.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(s);}
    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState other,LevelAccessor l,BlockPos at,BlockPos from){if(s.getValue(WATERLOGGED))l.scheduleTick(at,Fluids.WATER,Fluids.WATER.getTickDelay(l));return super.updateShape(s,d,other,l,at,from);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){return Shapes.empty();}
}
