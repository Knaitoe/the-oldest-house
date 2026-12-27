package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

/** The drawing room's own furniture: the cupboard the family watches, and the three things a reader can open. */
public final class SeanceFittingBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<SeanceFittingBlock> CODEC=simpleCodec(SeanceFittingBlock::new);
    public enum Kind implements StringRepresentable { CABINET, LETTERS, SITTING, ALBUM;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}}
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final BooleanProperty OPEN=BlockStateProperties.OPEN;
    public SeanceFittingBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.CABINET).setValue(OPEN,false));}
    public static BlockState of(Kind kind,Direction facing){return ClassicsRegistry.FITTING.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,OPEN);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){var kept=SHAPES_0767.get(s);if(kept==null){kept=shapeBuilt0767(s);SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private VoxelShape shapeBuilt0767(BlockState s){return switch(s.getValue(KIND)){
        case CABINET->s.getValue(OPEN)
            ?Shapes.or(MarshBlock.turned(s.getValue(FACING),0,0,3,16,16,16),MarshBlock.turned(s.getValue(FACING),0,2,-3,1,14,4),MarshBlock.turned(s.getValue(FACING),15,2,-3,16,14,4))
            :MarshBlock.turned(s.getValue(FACING),0,0,3,16,16,16);
        case LETTERS->Shapes.or(MarshBlock.turned(s.getValue(FACING),1,11,1,15,13,15),MarshBlock.turned(s.getValue(FACING),2,0,2,4,11,4),MarshBlock.turned(s.getValue(FACING),12,0,2,14,11,4),MarshBlock.turned(s.getValue(FACING),2,0,12,4,11,14),MarshBlock.turned(s.getValue(FACING),12,0,12,14,11,14),MarshBlock.turned(s.getValue(FACING),4,13,5,12,15.5,11));
        case SITTING->Shapes.or(MarshBlock.turned(s.getValue(FACING),3,0,3,13,2,13),MarshBlock.turned(s.getValue(FACING),6,2,6,10,13,10),MarshBlock.turned(s.getValue(FACING),1,9.8,2.3,15,14,8),MarshBlock.turned(s.getValue(FACING),1,12,8,15,15.9,13.9));
        case ALBUM->Shapes.or(MarshBlock.turned(s.getValue(FACING),1,11,1,15,13,15),MarshBlock.turned(s.getValue(FACING),2,0,2,4,11,4),MarshBlock.turned(s.getValue(FACING),12,0,2,14,11,4),MarshBlock.turned(s.getValue(FACING),2,0,12,4,11,14),MarshBlock.turned(s.getValue(FACING),12,0,12,14,11,14),MarshBlock.turned(s.getValue(FACING),3,13,4,13,16,12));};}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
}
