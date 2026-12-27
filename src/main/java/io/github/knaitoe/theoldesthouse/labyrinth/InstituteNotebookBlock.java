package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.*;

/** An open notebook, either resting on a table or with its own reading table underneath. */
public final class InstituteNotebookBlock extends BaseEntityBlock {
    public static final MapCodec<InstituteNotebookBlock> CODEC=simpleCodec(InstituteNotebookBlock::new);
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING=HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty TABLE=BooleanProperty.create("table");
    private static final VoxelShape TABLE_SHAPE=Shapes.or(Block.box(0,12,0,16,14,16),Block.box(2,0,2,4,12,4),Block.box(12,0,2,14,12,4),Block.box(2,0,12,4,12,14),Block.box(12,0,12,14,12,14));
    /** Two covers lying open, half a pixel thick, and the pages on them. */
    private static VoxelShape book(boolean across,double y){
        return across?Shapes.or(Block.box(2,y,3,14,y+.5,13),Block.box(3,y+.5,3.5,13,y+1.5,12.5)):Shapes.or(Block.box(3,y,2,13,y+.5,14),Block.box(3.5,y+.5,3,12.5,y+1.5,13));
    }
    public InstituteNotebookBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(TABLE,false));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,TABLE);}
    @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){var kept=SHAPES_0767.get(s);if(kept==null){kept=shapeBuilt0767(s);SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private VoxelShape shapeBuilt0767(BlockState s){
        boolean across=s.getValue(FACING).getAxis()==Direction.Axis.X;return s.getValue(TABLE)?Shapes.or(TABLE_SHAPE,book(across,14)):book(across,0);
    }
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new InstituteNotebookBlockEntity(p,s);}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
    public static BlockState of(boolean table,Direction facing){return NovelRegistry.WARD_NOTEBOOK.get().defaultBlockState().setValue(TABLE,table).setValue(FACING,facing);}
}
