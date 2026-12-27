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
 * 0.4.848 (docs/STAIRCASE_ROOMS_0_4_848.md): Mara's small car, a piece to a block, and the tractors that go by the lay-by, drawn by
 * tools/draw_household_car.py. The car is five blocks wide and seven long; its nose points toward FACING, LEFT is the driver's side.
 */
public final class HouseholdCarBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<HouseholdCarBlock> CODEC=simpleCodec(HouseholdCarBlock::new);
    public enum Kind implements StringRepresentable {
        NOSE_LEFT,NOSE_LAMP_LEFT,NOSE_GRILLE,NOSE_LAMP_RIGHT,NOSE_RIGHT,WING_LEFT,BONNET_LEFT,BONNET,BONNET_RIGHT,WING_RIGHT,
        PILLAR_FRONT_LEFT,SCREEN_LEFT,SCREEN,SCREEN_RIGHT,PILLAR_FRONT_RIGHT,DOOR_FRONT_LEFT,PEDALS,CONSOLE,DOOR_FRONT_RIGHT,DOOR_LEFT,DOOR_RIGHT,
        SIDE_LEFT,REAR_SEAT_LEFT,REAR_SEAT,REAR_SEAT_RIGHT,SIDE_RIGHT,TAIL_LEFT,BOOT_LEFT,BOOT,BOOT_RIGHT,TAIL_RIGHT,
        GLASS_FRONT_LEFT,GLASS_FRONT_RIGHT,GLASS_LEFT,GLASS_RIGHT,GLASS_REAR_LEFT,GLASS_REAR_RIGHT,PILLAR_REAR_LEFT,REAR_SCREEN_LEFT,REAR_SCREEN,REAR_SCREEN_RIGHT,PILLAR_REAR_RIGHT,
        ROOF_FRONT_LEFT,ROOF_FRONT,ROOF_FRONT_MIRROR,ROOF_FRONT_RIGHT,ROOF_LEFT,ROOF,ROOF_LAMP,ROOF_RIGHT,ROOF_BACK_LEFT,ROOF_BACK,ROOF_BACK_RIGHT,
        SILL_FRONT_RIGHT,SILL_RIGHT,DOOR_OPEN_LOW,DOOR_OPEN_HIGH,FLOOR,TRACTOR;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public HouseholdCarBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.BONNET).setValue(FACING,Direction.NORTH));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,FACING);}
    public static BlockState of(Kind kind,Direction facing){return HouseholdRoomsRegistry.CAR.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
    private static final Map<BlockState,VoxelShape> SHAPES=new ConcurrentHashMap<>();
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){
        var known=SHAPES.get(s);if(known==null){known=LakeLandingBlock.turned(shape(s.getValue(KIND)),s.getValue(FACING));SHAPES.put(s,known);}return known;
    }
    /** As drawn, looking north. */
    private static VoxelShape shape(Kind k){return switch(k){
        case NOSE_LEFT->Shapes.or(Block.box(12,3,5,16,16,16),Block.box(12,3,1,16,6,5),Block.box(12,0,13,16,3,16));
        case NOSE_LAMP_LEFT,NOSE_GRILLE,NOSE_LAMP_RIGHT->Shapes.or(Block.box(0,3,3,16,16,16),Block.box(0,3,1,16,6,3));
        case NOSE_RIGHT->Shapes.or(Block.box(0,3,5,4,16,16),Block.box(0,3,1,4,6,5),Block.box(0,0,13,4,3,16));
        case WING_LEFT->Shapes.or(Block.box(12,3,0,16,16,16),Block.box(12,0,0,16,3,11));
        case BONNET_LEFT,BONNET,BONNET_RIGHT->Block.box(0,3,0,16,16,16);
        case WING_RIGHT->Shapes.or(Block.box(0,3,0,4,16,16),Block.box(0,0,0,4,3,11));
        case DOOR_FRONT_LEFT,DOOR_LEFT->Shapes.or(Block.box(12,3,0,16,16,16),Block.box(14,0,0,16,3,16));
        case PEDALS->Shapes.or(Block.box(0,14,0,16,16,13),Block.box(7,0,6,9,14,8));
        case CONSOLE->Shapes.or(Block.box(2,0,0,14,14,12),Block.box(0,14,0,16,16,13),Block.box(1,14,13,15,16,15),Block.box(5,0,14,11,2,16),Block.box(7,2,15,9,11,16));
        case DOOR_FRONT_RIGHT,DOOR_RIGHT->Shapes.or(Block.box(0,3,0,4,16,16),Block.box(0,0,0,2,3,16));
        case SIDE_LEFT->Shapes.or(Block.box(12,3,0,16,16,16),Block.box(12,0,3,16,3,16));
        case REAR_SEAT_LEFT,REAR_SEAT,REAR_SEAT_RIGHT->Shapes.or(Block.box(0,0,2,16,9,12),Block.box(0,9,11,16,16,15));
        case SIDE_RIGHT->Shapes.or(Block.box(0,3,0,4,16,16),Block.box(0,0,3,4,3,16));
        case TAIL_LEFT->Shapes.or(Block.box(12,3,0,16,16,11),Block.box(12,3,11,16,6,13));
        case BOOT_LEFT,BOOT,BOOT_RIGHT->Shapes.or(Block.box(0,3,0,16,16,11),Block.box(0,3,11,16,6,13));
        case TAIL_RIGHT->Shapes.or(Block.box(0,3,0,4,16,11),Block.box(0,3,11,4,6,13));
        case PILLAR_FRONT_LEFT->Block.box(14,0,14,16,16,16);
        case SCREEN_LEFT,SCREEN,SCREEN_RIGHT->Block.box(0,0,15,16,16,16);
        case PILLAR_FRONT_RIGHT->Block.box(0,0,14,2,16,16);
        case GLASS_FRONT_LEFT->Shapes.or(Block.box(14,0,0,16,16,16),Block.box(9,1,4,14,5,5));
        case GLASS_FRONT_RIGHT->Shapes.or(Block.box(0,0,0,2,16,16),Block.box(2,1,4,7,5,5));
        case GLASS_LEFT,GLASS_REAR_LEFT->Block.box(14,0,0,16,16,16);
        case GLASS_RIGHT,GLASS_REAR_RIGHT->Block.box(0,0,0,2,16,16);
        case PILLAR_REAR_LEFT->Block.box(14,0,0,16,16,11);
        case REAR_SCREEN_LEFT,REAR_SCREEN,REAR_SCREEN_RIGHT->Block.box(0,0,10,16,16,11);
        case PILLAR_REAR_RIGHT->Block.box(0,0,0,2,16,11);
        case ROOF_FRONT_LEFT->Block.box(13,0,14,16,3,16);
        case ROOF_FRONT,ROOF_FRONT_MIRROR->Block.box(0,0,14,16,3,16);
        case ROOF_FRONT_RIGHT->Block.box(0,0,14,3,3,16);
        case ROOF_LEFT->Block.box(13,0,0,16,3,16);
        case ROOF,ROOF_LAMP->Block.box(0,0,0,16,3,16);
        case ROOF_RIGHT->Block.box(0,0,0,3,3,16);
        case ROOF_BACK_LEFT->Block.box(13,0,0,16,3,12);
        case ROOF_BACK->Block.box(0,0,0,16,3,12);
        case ROOF_BACK_RIGHT->Block.box(0,0,0,3,3,12);
        case SILL_FRONT_RIGHT,SILL_RIGHT->Block.box(0,0,0,4,4,16);
        case DOOR_OPEN_LOW->Block.box(0,4,0,16,16,4);
        case DOOR_OPEN_HIGH->Block.box(0,0,2,16,16,4);
        case FLOOR,TRACTOR->Shapes.block();
    };}
}
