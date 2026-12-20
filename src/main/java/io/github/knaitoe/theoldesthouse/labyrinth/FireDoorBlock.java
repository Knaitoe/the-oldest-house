package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.804, the closing fire doors (FireDoors): one of the six blocks of a heavy double door on a closer, three wide and two high,
 * across the hall. {@code COLUMN} is its place across the doorway and {@code HALF} its height. Shut, it is a slab of door with a
 * wired-glass panel at eye height. {@code OPEN}, its leaves stand back against the frame and the doorway is clear. {@code WEDGE} is
 * what holds it, drawn on the middle of the bottom row. Right-clicked, FireDoors.use decides what happens.
 */
public final class FireDoorBlock extends Block {
    public static final MapCodec<FireDoorBlock> CODEC = simpleCodec(FireDoorBlock::new);
    public enum Column implements StringRepresentable {
        WEST, MID, EAST;
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }
    public enum Wedge implements StringRepresentable {
        NONE, WEDGE, EXTINGUISHER, CHAIR;
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }
    public static final EnumProperty<Column> COLUMN = EnumProperty.create("column", Column.class);
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final BooleanProperty AJAR = BooleanProperty.create("ajar");
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final EnumProperty<Wedge> WEDGE = EnumProperty.create("wedge", Wedge.class);
    private static final VoxelShape SHUT = box(0, 0, 7, 16, 16, 9), LEAF_WEST = box(0, 0, 0, 2, 16, 9), LEAF_EAST = box(14, 0, 0, 16, 16, 9),
            SILL = box(0, 0, 7, 16, 1, 9), HELD = box(4, 0, 4, 12, 8, 12);

    public FireDoorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(COLUMN, Column.MID).setValue(HALF, DoubleBlockHalf.LOWER).setValue(AJAR, false).setValue(OPEN, false).setValue(WEDGE, Wedge.NONE));
    }
    @Override protected MapCodec<? extends Block> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(COLUMN, HALF, OPEN, WEDGE, AJAR); }
    public static BlockState of(Column column, DoubleBlockHalf half, boolean open, Wedge wedge) {
        return OrdinaryHallRegistry.FIRE_DOOR.get().defaultBlockState().setValue(COLUMN, column).setValue(HALF, half).setValue(OPEN, open)
                .setValue(WEDGE, column == Column.MID && half == DoubleBlockHalf.LOWER && (open || wedge == Wedge.CHAIR) ? wedge : Wedge.NONE);
    }
    public static boolean is(BlockState state) { return state.getBlock() instanceof FireDoorBlock; }
    // The sightline is real for picking and vision. Keep the original slab for body collision,
    // so nobody (including a small pet) can be caught in the slit when the closer returns.
    private static final VoxelShape CRACK = Shapes.or(box(0,0,7,6,16,9),box(10,0,7,16,16,9));
    private static final VoxelShape BARRICADE = Shapes.or(SHUT,box(2,0,0,14,16,7));
    @Override public VoxelShape getVisualShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext ctx){
        return s.getValue(AJAR) ? CRACK : super.getVisualShape(s,l,at,ctx);
    }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos at, CollisionContext context) {
        if (s.getValue(AJAR)) return CRACK;
        if (!s.getValue(OPEN)) return s.getValue(WEDGE)==Wedge.CHAIR ? BARRICADE : SHUT;
        return switch (s.getValue(COLUMN)) {
            case WEST -> LEAF_WEST;
            case EAST -> LEAF_EAST;
            case MID -> s.getValue(WEDGE) != Wedge.NONE ? HELD : s.getValue(HALF) == DoubleBlockHalf.LOWER ? SILL : Shapes.empty();
        };
    }
    @Override protected VoxelShape getCollisionShape(BlockState s, BlockGetter level, BlockPos at, CollisionContext context) {
        return s.getValue(OPEN) ? Shapes.empty() : SHUT;
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState s, Level level, BlockPos at, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        if (level instanceof ServerLevel server && player instanceof ServerPlayer reader && FireDoors.use(server, at, reader, stack)) return ItemInteractionResult.CONSUME;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos at, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (level instanceof ServerLevel server && player instanceof ServerPlayer reader && FireDoors.use(server, at, reader, ItemStack.EMPTY)) return InteractionResult.CONSUME;
        return InteractionResult.PASS;
    }
}
