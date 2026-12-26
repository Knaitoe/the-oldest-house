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
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.839: the white trunks of dead trees by the tarn of Usher (docs/UNFINISHED_CORNERS_0_4_839.md), drawn by tools/draw_usher_trees.py: one piece on another
 * from the foot to the broken top. A bough leaves toward the way its piece faces and is in nobody's way. What stands in the tarn has the water round it. One has been cut down
 * to a stump, level enough to lay a book on.
 */
public final class UsherTreeBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<UsherTreeBlock> CODEC=simpleCodec(UsherTreeBlock::new);
    public enum Kind implements StringRepresentable {
        FOOT,TRUNK,FORK,THIN,TOP,STUMP;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final BooleanProperty WATERLOGGED=BlockStateProperties.WATERLOGGED;
    public UsherTreeBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.FOOT).setValue(FACING,Direction.NORTH).setValue(WATERLOGGED,false));}
    public static BlockState of(Kind kind,Direction facing){return LiteraryRegistry.USHER_TREE.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
    /** The piece a tree has at a height: its foot, its trunk, a fork two under the broken top, a thinner length under that. */
    public static Kind at(int up,int top){return up==0?Kind.FOOT:up==top?Kind.TOP:up==top-1?Kind.THIN:up==top-2?Kind.FORK:Kind.TRUNK;}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,FACING,WATERLOGGED);}
    @Override protected FluidState getFluidState(BlockState s){return s.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(s);}
    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState other,LevelAccessor l,BlockPos at,BlockPos from){
        if(s.getValue(WATERLOGGED))l.scheduleTick(at,Fluids.WATER,Fluids.WATER.getTickDelay(l));
        return super.updateShape(s,d,other,l,at,from);
    }
    private static final VoxelShape WIDE=Block.box(4,0,4,12,16,12),NARROW=Block.box(5.5,0,5.5,10.5,16,10.5),LAST=Block.box(6,0,6,10,12,10),STUMP=Block.box(1,0,1,15,16,15);
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){return switch(s.getValue(KIND)){case THIN->NARROW;case TOP->LAST;case STUMP->STUMP;default->WIDE;};}
}
