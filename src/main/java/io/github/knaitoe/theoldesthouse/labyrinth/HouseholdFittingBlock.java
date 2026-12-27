package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

/**
 * 0.4.848 (docs/STAIRCASE_ROOMS_0_4_848.md): what stands and hangs in the household's own rooms off the great staircase, drawn by
 * tools/draw_household_fittings.py. A piece looks toward FACING, away from the wall it is on.
 */
public final class HouseholdFittingBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<HouseholdFittingBlock> CODEC=simpleCodec(HouseholdFittingBlock::new);
    public enum Kind implements StringRepresentable {
        BASE_DOORS,BASE_DRAWERS,BASE_SINK,BASE_BACK,COOKER,LARDER_LOW,LARDER_HIGH,TABLE,SHELF_PLATES,SHELF_JARS,SHELF_BOOKS,CADDIES,LINEN_BIN,
        HEARTH,HEARTH_LIT,COAL_SCUTTLE,FRAME_HILLS,FRAME_SHIP,SAMPLER,WARDROBE_LOW,WARDROBE_HIGH,COAT_PEGS,PLANT_STAND,GLASS_FALLEN,
        HATCH_LEFT,HATCH_MIDDLE,HATCH_RIGHT;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public HouseholdFittingBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.TABLE).setValue(FACING,Direction.NORTH));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,FACING);}
    public static BlockState of(Kind kind,Direction facing){return HouseholdRoomsRegistry.FITTING.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
    private static final Map<BlockState,VoxelShape> SHAPES=new ConcurrentHashMap<>();
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){
        var known=SHAPES.get(s);if(known==null){known=LakeLandingBlock.turned(shape(s.getValue(KIND)),s.getValue(FACING));SHAPES.put(s,known);}return known;
    }
    /** What hangs flat on a wall stops nobody. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){
        return switch(s.getValue(KIND)){case FRAME_HILLS,FRAME_SHIP,SAMPLER,COAT_PEGS,GLASS_FALLEN->Shapes.empty();default->getShape(s,l,at,c);};
    }
    /** As drawn, looking north. */
    private static VoxelShape shape(Kind k){return switch(k){
        case BASE_DOORS,BASE_DRAWERS,BASE_SINK->Shapes.or(Block.box(0,0,1,16,14,16),Block.box(0,14,0,16,16,16));
        case BASE_BACK->Shapes.block();
        case COOKER->Shapes.or(Block.box(0,0,1,16,14,16),Block.box(1,14,2,15,16,14),Block.box(0,14,15,16,16,16));
        case LARDER_LOW,WARDROBE_LOW->Block.box(0,0,2,16,16,16);
        case LARDER_HIGH,WARDROBE_HIGH->Shapes.or(Block.box(0,0,2,16,14,16),Block.box(0,14,1,16,16,16));
        case TABLE->Shapes.or(Block.box(0,14,0,16,16,16),Block.box(2,11,1,14,14,14),Block.box(1,0,1,3,14,3),Block.box(13,0,1,15,14,3),Block.box(1,0,13,3,14,15),Block.box(13,0,13,15,14,15));
        case SHELF_PLATES->Shapes.or(Block.box(0,5,9,16,6,16),Block.box(1,6,12,15,14,16),Block.box(2,0,10,14,5,16));
        case SHELF_JARS->Shapes.or(Block.box(0,5,9,16,6,16),Block.box(0,6,10,16,12,16),Block.box(2,0,10,3,5,16),Block.box(13,0,10,14,5,16));
        case SHELF_BOOKS->Shapes.or(Block.box(0,5,9,16,6,16),Block.box(1,6,10,15,14,16),Block.box(2,0,10,3,5,16),Block.box(13,0,10,14,5,16));
        case CADDIES->Shapes.or(Block.box(10,0,8,16,9,13),Block.box(5,0,9,10,7,13),Block.box(0,0,9,5,6,13));
        case LINEN_BIN->Shapes.or(Block.box(3,0,3,13,11,13),Block.box(2,11,2,14,13,14));
        case HEARTH,HEARTH_LIT->Shapes.or(Block.box(0,0,1,16,1,16),Block.box(0,1,7,16,14,16),Block.box(0,14,5,16,16,16));
        case COAL_SCUTTLE->Shapes.or(Block.box(4,0,4,12,4,12),Block.box(3,4,3,13,10,13),Block.box(2,10,9,14,15,12));
        case FRAME_HILLS,FRAME_SHIP->Block.box(2,4,15,14,13,16);
        case SAMPLER->Block.box(2,3,15,14,15,16);
        case COAT_PEGS->Shapes.or(Block.box(0,13,13,16,15,16),Block.box(1,0,12,16,13,15));
        case PLANT_STAND->Shapes.or(Block.box(4,0,4,12,12,12),Block.box(2,12,2,14,16,14));
        case GLASS_FALLEN->Block.box(4,0,4,13,5,12);
        case HATCH_LEFT->Shapes.or(Block.box(0,13,0,16,16,16),Block.box(14,0,0,16,13,16));
        case HATCH_MIDDLE->Block.box(0,13,0,16,16,16);
        case HATCH_RIGHT->Shapes.or(Block.box(0,13,0,16,16,16),Block.box(0,0,0,2,13,16));
    };}
}
