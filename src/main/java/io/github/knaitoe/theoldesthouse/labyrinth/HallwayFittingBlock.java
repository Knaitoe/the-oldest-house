package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Small architectural pieces for the hallway variants. 0.4.840: broken plaster, torn lath and the fallen wire have pictures of their own. */
public final class HallwayFittingBlock extends Block {
    public static final MapCodec<HallwayFittingBlock> CODEC = simpleCodec(HallwayFittingBlock::new);
    public enum Kind implements StringRepresentable {
        PLASTER, RUBBLE, SEAM, DEEP_STEP, CABLE;
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }
    public static final EnumProperty<Kind> KIND = EnumProperty.create("kind", Kind.class);
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);
    /** 0.4.841: the fallen wire: a length on the ground, and on the pole at its east end: a length going up, its foot, and its end at the insulator. */
    public static final int GROUND = 0, POLE = 1, FOOT = 2, TOP = 3;

    public HallwayFittingBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(KIND, Kind.PLASTER).setValue(STAGE, 0));
    }
    @Override protected MapCodec<? extends Block> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(KIND, STAGE); }
    public static BlockState of(Kind kind, int stage) {
        return OrdinaryHallRegistry.PASSAGE.get().defaultBlockState().setValue(KIND, kind).setValue(STAGE, stage);
    }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos at, CollisionContext context) {var kept=SHAPES_0767.get(state);if(kept==null){kept=shapeBuilt0767(state);SHAPES_0767.put(state,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private VoxelShape shapeBuilt0767(BlockState state){
        return switch (state.getValue(KIND)) {
            case PLASTER -> box(0, 12, 0, 16, 16, 16);
            case RUBBLE -> box(0, 0, 0, 16, 3, 16);
            case SEAM -> Shapes.block();
            case DEEP_STEP -> box(0, 0, 0, 16, 8, 16);
            case CABLE -> switch (state.getValue(STAGE)) {
                case POLE -> box(13, 0, 6, 16, 16, 10);
                case FOOT -> Shapes.or(box(0, 0, 6, 16, 2, 10), box(13, 0, 6, 16, 16, 10));
                case TOP -> box(13, 0, 6, 16, 13, 10);
                default -> box(0, 0, 6, 16, 2, 10);
            };
        };
    }
    @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos at, CollisionContext context) {
        // Loose chips and the fallen wire never place a new obstruction inside an occupied body.
        return switch (state.getValue(KIND)) {
            case RUBBLE, CABLE -> Shapes.empty();
            default -> getShape(state, level, at, context);
        };
    }
    @Override protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos at) { return Shapes.empty(); }
}
