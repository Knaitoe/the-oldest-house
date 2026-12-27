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
 * 0.4.848 (docs/STAIRCASE_ROOMS_0_4_848.md): what stands in the household's street, in its back yard and in the lay-by, drawn by
 * tools/draw_household_outside.py. A piece looks toward FACING.
 */
public final class HouseholdOutsideBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<HouseholdOutsideBlock> CODEC=simpleCodec(HouseholdOutsideBlock::new);
    public enum Kind implements StringRepresentable {
        LAMP_FOOT,LAMP_POST,LAMP_HEAD,LAMP_PASSING,ROAD_DASH,STUMP,PAVING_LIFTED,LINE_POST_LOW,LINE_POST_TOP,LINE_ROPE,CAMP_ROPE,CAMP_BRACKET_LEFT,CAMP_BRACKET_RIGHT,
        FENCE,FENCE_CORNER,DUSTBIN,COAL_BUNKER,DRAINPIPE_LOW,DRAINPIPE,DRAINPIPE_TOP,PLANT_POT,BUCKET_MOP,BEANS,MILK_BOTTLES,
        FIELD_GATE_LEFT,FIELD_GATE_RIGHT,SIGN_POST,SIGN_LAYBY,LITTER_BIN,CHIMNEY;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public HouseholdOutsideBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.DUSTBIN).setValue(FACING,Direction.NORTH));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,FACING);}
    public static BlockState of(Kind kind,Direction facing){return HouseholdRoomsRegistry.OUTSIDE.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
    private static final Map<BlockState,VoxelShape> SHAPES=new ConcurrentHashMap<>();
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){
        var known=SHAPES.get(s);if(known==null){known=LakeLandingBlock.turned(shape(s.getValue(KIND)),s.getValue(FACING));SHAPES.put(s,known);}return known;
    }
    /** A rope and a pipe on a wall stop nobody; nobody climbs over the fence or the field's gate. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){
        return switch(s.getValue(KIND)){case LINE_ROPE,CAMP_ROPE,CAMP_BRACKET_LEFT,CAMP_BRACKET_RIGHT,DRAINPIPE_LOW,DRAINPIPE,DRAINPIPE_TOP,PAVING_LIFTED,ROAD_DASH,MILK_BOTTLES->Shapes.empty();
            case FENCE,FIELD_GATE_LEFT,FIELD_GATE_RIGHT->LakeLandingBlock.turned(Block.box(0,0,6,16,24,10),s.getValue(FACING));
            case FENCE_CORNER->LakeLandingBlock.turned(Shapes.or(Block.box(0,0,6,10,24,10),Block.box(6,0,6,10,24,16)),s.getValue(FACING));
            default->getShape(s,l,at,c);};
    }
    /** As drawn, looking north. */
    private static VoxelShape shape(Kind k){return switch(k){
        case LAMP_FOOT->Shapes.or(Block.box(3,0,3,13,2,13),Block.box(4,2,4,12,11,12),Block.box(5,11,5,11,13,11),Block.box(6.5,13,6.5,9.5,16,9.5));
        case LAMP_POST->Shapes.or(Block.box(6.5,0,6.5,9.5,16,9.5),Block.box(5,6,5,11,9,11));
        case LAMP_HEAD->Shapes.or(Block.box(6.5,0,6.5,9.5,4,9.5),Block.box(1,0.5,7,15,2.5,9),Block.box(4,4,4,12,7,12),Block.box(3,7,3,13,11,13),Block.box(2,11,2,14,13,14),Block.box(5,13,5,11,16,11));
        case LAMP_PASSING->Shapes.or(Block.box(6.5,0,6.5,9.5,16,9.5),Block.box(5,8,5,11,11,11));
        case ROAD_DASH->Block.box(0,0,6.5,16,0.5,9.5);
        case STUMP->Shapes.or(Block.box(2,0,2,14,7,14),Block.box(0,0,6,16,3,10),Block.box(3,0,0,9,3,2),Block.box(7,0,14,11,3,16),Block.box(1,0,1,4,2,4));
        case PAVING_LIFTED->Shapes.or(Block.box(1,0,2,6,1,14),Block.box(6,0,2,10,2.5,14),Block.box(10,0,2,14.5,4.5,14));
        case LINE_POST_LOW->Block.box(6,0,6,10,16,10);
        case LINE_POST_TOP->Shapes.or(Block.box(6,0,6,10,14,10),Block.box(3,11,7,13,14,9),Block.box(2,14,6.5,14,16,9.5),Block.box(0,14.5,7.5,16,16,8.5));
        case LINE_ROPE->Block.box(0,14.5,7.5,16,16,8.5);
        case CAMP_ROPE->Block.box(0,12.5,7.5,16,14,8.5);
        case CAMP_BRACKET_LEFT->Shapes.or(Block.box(10,7,15,13,15,16),Block.box(10.5,12.5,6,12.5,15.5,15),Block.box(10.5,8,7.5,12,12.5,15),Block.box(0,12.5,7.5,11,14,8.5));
        case CAMP_BRACKET_RIGHT->Shapes.or(Block.box(3,7,15,6,15,16),Block.box(3.5,12.5,6,5.5,15.5,15),Block.box(4,8,7.5,5.5,12.5,15),Block.box(5,12.5,7.5,16,14,8.5));
        case FENCE->Block.box(0,0,6,16,16,10);
        case FENCE_CORNER->Shapes.or(Block.box(0,0,6,10,16,9),Block.box(7,0,9,10,16,16));
        case DUSTBIN->Shapes.or(Block.box(3,0,3,13,12,13),Block.box(1,7,6,15,9,10),Block.box(2,12,2,14,13,14),Block.box(4,13,4,12,14,12),Block.box(6,14,7.5,10,16,8.5));
        case COAL_BUNKER->Shapes.or(Block.box(1,0,3,15,8,16),Block.box(3,0,0,13,2,3),Block.box(0,8,1.5,16,10.5,6),Block.box(0,8,6,16,12.5,11),Block.box(0,8,11,16,15,16));
        case DRAINPIPE_LOW->Shapes.or(Block.box(3,0,6,13,1,15),Block.box(6,5,12,10,16,16),Block.box(6.5,1,10,9.5,6,15.5));
        case DRAINPIPE->Block.box(6,0,12,10,16,16);
        case DRAINPIPE_TOP->Shapes.or(Block.box(6,0,12,10,7,16),Block.box(5,7,11,11,9,16),Block.box(3,9,8,13,15,16));
        case PLANT_POT->Shapes.or(Block.box(5,0,5,11,6,11),Block.box(4,6,4,12,8,12),Block.box(4,8,4,12,16,12));
        case BUCKET_MOP->Shapes.or(Block.box(5,0,4,11,3,10),Block.box(4,3,3,12,8,11),Block.box(6,3,2,10,10,9),Block.box(7,9,7.5,9,16,12.5));
        case BEANS->Shapes.or(Block.box(0,0,2,16,1,16),Block.box(1,1,4,15,8,16),Block.box(3,8,5,13,14,14),Block.box(6,14,6,10,16,11));
        case MILK_BOTTLES->Shapes.or(Block.box(2,0,9,14,4,15),Block.box(3,4,10,13,10,14));
        case FIELD_GATE_LEFT->Shapes.or(Block.box(12,0,6,16,16,10),Block.box(0,0,7,12,16,9));
        case FIELD_GATE_RIGHT->Shapes.or(Block.box(0,0,6,4,16,10),Block.box(4,0,7,16,16,9));
        case SIGN_POST->Shapes.or(Block.box(5,0,5,11,1,11),Block.box(7,1,7,9,16,9));
        case SIGN_LAYBY->Shapes.or(Block.box(1,1,6,15,15,7),Block.box(6,0,7,10,14,9.5));
        case LITTER_BIN->Shapes.or(Block.box(6,0,6,10,0.5,10),Block.box(7,0,7,9,4,9),Block.box(4,4,4,12,13,12),Block.box(6,13,5,12,15,9));
        case CHIMNEY->Shapes.or(Block.box(1,0,3,15,1,13),Block.box(2,1,4,14,12,12),Block.box(1,12,3,15,16,13));
    };}
}
