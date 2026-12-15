package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.809, The Night Collection (NightCollection, docs/NIGHT_COLLECTION_0_4_809.md): the street's own things, drawn facing north by
 * tools/draw_night_collection.py. A thing that stands against a wall faces away from it.
 * <ul>
 * <li>BIN: a wheeled bin, its lid shut.</li>
 * <li>The things put out beside the porches: BAG, a black bag; MICROWAVE, a broken one; CARPET, rolled and tied with string; LAMP, a
 * standard lamp; CAR_SEAT, a child's; PLATES, a box of them; HEATER, a fan heater.</li>
 * <li>PORCH_LIGHT: on the wall by a door, off (0) or on (1).</li>
 * <li>WINDOW: a house's window, dark (0), lit (1), the sash up and lit (2).</li>
 * <li>PANEL: an access panel on the truck's body, where the truck has stopped: shut (0), open on the dark (1).</li>
 * <li>The houses: front doors in their frames, DOOR_PANELLED, DOOR_SIX_PANEL, DOOR_GLAZED and DOOR_REPLACED, each its lower half (0) and
 * upper half with the fanlight (1); NUMBER_1 to NUMBER_7, a number plaque on the wall by a door; SASH_LOWER and SASH_UPPER, a sash
 * window's two halves with curtains, and NET_LOWER and NET_UPPER with nets: dark (0), lit (1), lit behind drawn curtains or a blind (2);
 * CANOPY, the porch's lead-topped canopy on its brackets, and PORCH_POST; GARDEN_WALL, a low wall with a coping, of red brick (0), stock
 * brick (1) or render (2); CHIMNEY_POT, one pot (0), two (1), a pot with a cowl (2); DOWNPIPE, the pipe (0), its hopper head (1), its
 * shoe (2); SATELLITE_DISH; RECYCLING_CRATE; PLANT_POT, a geranium (0), a dead plant (1), a weed (2).</li>
 * <li>The street: LAMP_POST, the sodium lamp's column (0) and its foot with the access door (1); LAMP_HEAD, the lantern on its arm;
 * BULKHEAD, the alley's caged light; CABLE_TIE_NOTICE, the council's notice tied round a column; WALL_NOTICE, the account taped to the
 * alley wall.</li>
 * <li>The truck, for its displays only (each drawn to fill its block, its front to the north): TRUCK_CAB, TRUCK_BODY, TRUCK_HOPPER,
 * TRUCK_WHEEL (round from the side), TRUCK_CHASSIS, TRUCK_LIFT, TRUCK_BEACON.</li>
 * </ul>
 */
public final class CollectionBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<CollectionBlock> CODEC=simpleCodec(CollectionBlock::new);
    public enum Kind implements StringRepresentable {
        BIN,BAG,MICROWAVE,CARPET,LAMP,CAR_SEAT,PLATES,HEATER,PORCH_LIGHT,WINDOW,PANEL,
        DOOR_PANELLED,DOOR_SIX_PANEL,DOOR_GLAZED,DOOR_REPLACED,NUMBER_1,NUMBER_2,NUMBER_3,NUMBER_4,NUMBER_5,NUMBER_6,NUMBER_7,
        SASH_LOWER,SASH_UPPER,NET_LOWER,NET_UPPER,CANOPY,PORCH_POST,GARDEN_WALL,CHIMNEY_POT,DOWNPIPE,SATELLITE_DISH,RECYCLING_CRATE,PLANT_POT,
        LAMP_POST,LAMP_HEAD,BULKHEAD,CABLE_TIE_NOTICE,WALL_NOTICE,
        TRUCK_CAB,TRUCK_BODY,TRUCK_HOPPER,TRUCK_WHEEL,TRUCK_CHASSIS,TRUCK_LIFT,TRUCK_BEACON;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    /** The things put out, a porch at a time from number 1 to number 7. */
    public static final Kind[] PUT_OUT={Kind.BAG,Kind.MICROWAVE,Kind.CARPET,Kind.LAMP,Kind.CAR_SEAT,Kind.PLATES,Kind.HEATER};
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,2);
    public CollectionBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.BIN).setValue(STAGE,0));}
    public static BlockState of(Kind kind,Direction facing,int stage){return OrdinaryHallRegistry.COLLECTION.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing).setValue(STAGE,Math.max(0,Math.min(2,stage)));}
    public static BlockState of(Kind kind,Direction facing){return of(kind,facing,0);}
    public static boolean is(BlockState s){return s.getBlock() instanceof CollectionBlock;}
    public static boolean is(BlockState s,Kind kind){return is(s)&&s.getValue(KIND)==kind;}
    public static int stage(BlockState s){return is(s)?s.getValue(STAGE):-1;}
    /** A porch light that is on, a lit window, a street lamp, the alley's bulkhead. */
    public static int light(BlockState s){
        if(!is(s))return 0;int stage=s.getValue(STAGE);
        return switch(s.getValue(KIND)){case PORCH_LIGHT->stage==1?12:0;case WINDOW,SASH_LOWER,SASH_UPPER,NET_LOWER,NET_UPPER->stage>0?9:0;case LAMP_HEAD->13;case BULKHEAD->10;default->0;};
    }
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE);}
    private static VoxelShape t(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){return MarshBlock.turned(f,x0,y0,z0,x1,y1,z1);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        var f=s.getValue(FACING);
        return switch(s.getValue(KIND)){
            case WINDOW,PANEL,DOOR_PANELLED,DOOR_SIX_PANEL,DOOR_GLAZED,DOOR_REPLACED,SASH_LOWER,SASH_UPPER,NET_LOWER,NET_UPPER,
                TRUCK_CAB,TRUCK_BODY,TRUCK_HOPPER,TRUCK_WHEEL,TRUCK_CHASSIS,TRUCK_LIFT,TRUCK_BEACON->Shapes.block();
            case BIN->Block.box(2,0,2,14,16,14);
            case BAG->Block.box(3,0,3,13,10,13);
            case MICROWAVE->t(f,2,0,4,14,8,13);
            case CARPET->t(f,0,0,5,16,5,11);
            case LAMP->Block.box(4,0,4,12,16,12);
            case CAR_SEAT->t(f,3,0,3,13,11,14);
            case PLATES->Block.box(3,0,3,13,8,13);
            case HEATER->t(f,4,0,5,12,9,11);
            case PORCH_LIGHT->t(f,6,4,12,10,10,16);
            case NUMBER_1,NUMBER_2,NUMBER_3,NUMBER_4,NUMBER_5,NUMBER_6,NUMBER_7->t(f,4,3,15,12,13,16);
            case CANOPY->t(f,0,8,3,16,15,16);
            case PORCH_POST,LAMP_POST,LAMP_HEAD->Block.box(5.5,0,5.5,10.5,16,10.5);
            case GARDEN_WALL->t(f,0,0,3,16,12,13);
            case CHIMNEY_POT->Block.box(2,0,2,14,16,14);
            case DOWNPIPE->t(f,5,0,10,11,16,16);
            case SATELLITE_DISH->t(f,2,3,0,14,15,16);
            case RECYCLING_CRATE->Block.box(2,0,3,14,7,13);
            case PLANT_POT->Block.box(3,0,3,13,12,13);
            case BULKHEAD->t(f,4,4,13,12,12,16);
            case CABLE_TIE_NOTICE->Block.box(4,0,5.5,12,16,10);
            case WALL_NOTICE->t(f,3,2,15,13,15,16);
        };
    }
    /** What is flat on a wall or over the reader's head stops nobody; the garden wall is as hard to climb as a wall. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return switch(s.getValue(KIND)){
            case PORCH_LIGHT,NUMBER_1,NUMBER_2,NUMBER_3,NUMBER_4,NUMBER_5,NUMBER_6,NUMBER_7,DOWNPIPE,SATELLITE_DISH,BULKHEAD,WALL_NOTICE->Shapes.empty();
            case GARDEN_WALL->t(s.getValue(FACING),0,0,3,16,24,13);
            default->getShape(s,l,p,c);
        };
    }
}
