package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.830: what lies about on the raft, in the boathouse and on the shore beside it (docs/LAKE_HOUSE_0_4_830.md), drawn by tools/draw_lake_landing.py.
 * A piece looks toward FACING: a counter to whoever is served at it, a thing on a wall away from the wall. A bedroll's head lies toward it.
 */
public final class LakeLandingBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<LakeLandingBlock> CODEC=simpleCodec(LakeLandingBlock::new);
    /** A name with _LEFT is the left end of the piece for whoever stands before it. */
    public enum Kind implements StringRepresentable {
        DRUM,BEDROLL_HEAD,BEDROLL_FOOT,POLE,LANTERN,COOLER,ROPE,LADDER,
        COUNTER_LEFT,COUNTER,COUNTER_RIGHT,BENCH_LEFT,BENCH,BENCH_RIGHT,PADDLES_LOW,PADDLES_HIGH,VESTS,RING,BOARD_LEFT,BOARD_RIGHT,
        HULL_END,HULL_MID,TRESTLE,GAS_CAN,BUCKET,ROPES,SHELF,LAMP,FIRE_RING,BENCH_BARE,HULL_STOOD_LOW,HULL_STOOD_MID,HULL_STOOD_HIGH;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final BooleanProperty WATERLOGGED=BlockStateProperties.WATERLOGGED;
    public LakeLandingBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.COUNTER).setValue(FACING,Direction.NORTH).setValue(WATERLOGGED,false));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,FACING,WATERLOGGED);}
    public static BlockState of(Kind kind,Direction facing){return LakeHouseRegistry.LANDING.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
    public static int light(BlockState s){return switch(s.getValue(KIND)){case LANTERN->12;case LAMP->14;default->0;};}
    @Override protected FluidState getFluidState(BlockState s){return s.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(s);}
    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState other,LevelAccessor l,BlockPos at,BlockPos from){if(s.getValue(WATERLOGGED))l.scheduleTick(at,Fluids.WATER,Fluids.WATER.getTickDelay(l));return super.updateShape(s,d,other,l,at,from);}
    /** The rope ladder on the raft's side can be climbed. */
    @Override public boolean isLadder(BlockState s,LevelReader l,BlockPos at,LivingEntity e){return s.getValue(KIND)==Kind.LADDER;}

    private static final Map<BlockState,VoxelShape> SHAPES=new ConcurrentHashMap<>();
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){
        var known=SHAPES.get(s);if(known==null){known=turned(shape(s.getValue(KIND)),s.getValue(FACING));SHAPES.put(s,known);}return known;
    }
    /** What hangs on a wall or lies flat is no hindrance. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){
        return switch(s.getValue(KIND)){case LADDER,VESTS,RING,BOARD_LEFT,BOARD_RIGHT,ROPES,PADDLES_LOW,PADDLES_HIGH,LAMP,ROPE,SHELF->Shapes.empty();default->getShape(s,l,at,c);};
    }
    private static VoxelShape shape(Kind k){return switch(k){
        case DRUM->box(1,1,0,15,15,16);
        case BEDROLL_HEAD->box(1,0,1,15,3,16);
        case BEDROLL_FOOT->box(1,0,0,15,3,15);
        case POLE->Shapes.or(box(7,0,7,9,16,9),box(5,0,5,11,1.5,11));
        case LANTERN->Shapes.or(box(7,0,7,9,11,9),box(6,2,2,10,9,6));
        case COOLER->box(2,0,4,14,9,12);
        case ROPE->box(3,0,3,13,3,13);
        case LADDER->box(2,0,14,14,16,16);
        case COUNTER_LEFT,COUNTER,COUNTER_RIGHT->Shapes.or(box(0,0,2,16,14,16),box(0,14,0,16,16,16));
        case BENCH_LEFT,BENCH,BENCH_RIGHT,BENCH_BARE->box(0,0,1,16,16,16);
        case PADDLES_LOW->box(1,0,12,15,16,16);
        case PADDLES_HIGH->box(1,0,12,15,14,16);
        case VESTS->box(0,2,12,16,16,16);
        case RING->box(1,1,13,15,15,16);
        case BOARD_LEFT,BOARD_RIGHT->box(0,1,14.5,16,15,16);
        case HULL_END->box(2,0,1,14,9,16);
        case HULL_MID->box(1,0,0,15,10,16);
        case HULL_STOOD_LOW,HULL_STOOD_MID,HULL_STOOD_HIGH->box(1,0,6,15,16,16);
        case TRESTLE->box(1,0,4,15,16,12);
        case GAS_CAN->box(4,0,4,12,11,12);
        case BUCKET->box(4,0,4,12,9,12);
        case ROPES->box(1,2,13,15,15,16);
        case SHELF->box(0,5,9,16,15,16);
        case LAMP->box(4,6,4,12,16,12);
        case FIRE_RING->box(1,0,1,15,4,15);
    };}
    /** A shape drawn looking north, turned to look another way. */
    static VoxelShape turned(VoxelShape north,Direction to){
        var out=Shapes.empty();for(AABB a:north.toAabbs())out=Shapes.or(out,switch(to){
            case EAST->Shapes.box(1-a.maxZ,a.minY,a.minX,1-a.minZ,a.maxY,a.maxX);
            case SOUTH->Shapes.box(1-a.maxX,a.minY,1-a.maxZ,1-a.minX,a.maxY,1-a.minZ);
            case WEST->Shapes.box(a.minZ,a.minY,1-a.maxX,a.maxZ,a.maxY,1-a.minX);
            default->Shapes.box(a.minX,a.minY,a.minZ,a.maxX,a.maxY,a.maxZ);});
        return out;
    }
}
