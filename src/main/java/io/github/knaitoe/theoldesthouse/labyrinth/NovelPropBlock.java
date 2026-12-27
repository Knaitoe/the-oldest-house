package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.*;

/** The incubator is empty. Props use real, small collision shapes. */
public final class NovelPropBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<NovelPropBlock> CODEC=simpleCodec(NovelPropBlock::new);
    public enum Kind implements StringRepresentable { PROJECTOR, INCUBATOR, MAIL_SLOT, ARCHIVE_FILES;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}}
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public NovelPropBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.PROJECTOR));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){var kept=SHAPES_0767.get(s);if(kept==null){kept=shapeBuilt0767(s);SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private VoxelShape shapeBuilt0767(BlockState s){return switch(s.getValue(KIND)){
        case PROJECTOR->Shapes.or(MarshBlock.turned(s.getValue(FACING),2,0,3,14,2,13),MarshBlock.turned(s.getValue(FACING),3,2,3,13,9,13),MarshBlock.turned(s.getValue(FACING),6,3,1,10,7,3),MarshBlock.turned(s.getValue(FACING),6,9,8,10,10,12),MarshBlock.turned(s.getValue(FACING),3,9,1,6,16,8),MarshBlock.turned(s.getValue(FACING),10,9,6,13,16,13));
        case INCUBATOR->Shapes.or(Block.box(1,0,1,15,6,15),Block.box(1,6,1,15,15,15));
        case MAIL_SLOT,ARCHIVE_FILES->Block.box(0,0,0,16,16,16);};}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
}
