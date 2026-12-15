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
 * 0.4.807, the Repair Visit (RepairVisit, docs/REPAIR_VISIT_0_4_807.md): the row house's own fittings, drawn facing north by
 * tools/draw_repair_visit.py. A thing that stands against a wall faces away from it.
 * <ul>
 * <li>TAP: the bathroom basin, running and overflowing (0), turned off and full (1), empty (2).</li>
 * <li>WALL: the front bedroom's papered wall, dry (0), damp (1), wet (2), dark with it (3). SKIRTING: the wall over the pipe, its
 * board on (0), off over the split (1), the split wrapped in the towel (2).</li>
 * <li>SAG: the front room's ceiling, flat (0), bulging (1), bulging lower (2), burst (3).</li>
 * <li>PUDDLE: standing water on a floor, a puddle (0), across the cell (1), ankle deep (2). Nothing stands on it.</li>
 * <li>BOARD: the landing's floor at the stair's head, its runner down (0), lifted over the stop valve (1), the valve turned (2).</li>
 * <li>STOPCOCK: the main under the front step, its handle as turned so far (0 to 3, 3 off).</li>
 * <li>TABLE: the kitchen table, bare (0), dinner laid (1), the pan under the drip (2), both (3). LOW_TABLE: the front room's, bare
 * (0) or with dinner (1). TRAY: dinner on a tray, on the floor (0) or on a bed (1).</li>
 * <li>BROOM: against the kitchen wall (0), taken (1). HALL_STAND: by the front door. DOORMAT: inside the front door, the job sheet
 * on it (0) or not (1).</li>
 * <li>STAIN_&lt;column&gt;&lt;row&gt;: the front bedroom's north wall as one stain across it, columns A to F for x -5 to 0 and rows 1 to 3 for
 * y 4 to 6, each cell its own slice of the stain at its stage (0 dry to 3); its paper faces north, so it is set facing south, into the
 * bedroom. Row 1 has the skirting board along its foot; STAIN_D1 is the board over the split while it is on.</li>
 * <li>SAG_&lt;cell&gt;: the front room's ceiling as one bulge across its six cells (NW, NE, W, E, SW, SE of x -3..-2, z -5..-3), each its
 * own slice of the stain and its part of the dome, flat (0), bulging (1), lower (2), burst (3).</li>
 * <li>The house's furniture and fixtures: KITCHEN_CHAIR; COOKER with the kettle on it (0) or not (1); SINK; WALL_CUPBOARD; CALENDAR;
 * BED, its head (0) and foot (1), toward the foot; DRAWERS with things on top (0) or bare (1); NIGHTSTAND; COAT_STAND with its coat (0),
 * and a towel (1); SETTEE, its left (0) and right (1) half; ARMCHAIR; FIREPLACE, the grate (0) and the mantelpiece over it (1); PICTURE
 * (0, 1); WINDOW, the front room's west (0) and east (1) half, the kitchen's (2) and one upstairs at the back (3), its room side to the
 * front; RUG, the hearth rug's quarters NW, NE, SW, SE (0 to 3); TOILET, the pan (0), the flush pipe and chain (1), the high cistern (2);
 * BATH, the tap end (0) and the foot (1), toward the taps; MIRROR; TOWEL_RAIL with a damp towel (0), bare (1), the towel wrung (2);
 * BUCKET empty (0), with water (1), with the wrung towel (2); TANK, the hot water tank's foot (0) and top with the airing shelf (1);
 * BOXES (0, 1); SUITCASE lying (0) or standing (1); CLOTHES_HORSE with washing (0) or bare (1); METER; VACUUM; BANISTER, a run (0) or the
 * newel (1); DUSTBIN; WASHING_LINE bare (0), with a shirt (1), with a sheet (2); DRAINPIPE, a length (0), the hopper head (1), the shoe
 * (2); GUTTER; JOIST; PIPE (0, 1); LOW_PLASTER, the landing's ceiling come down (0), dripping (1); FALLEN_PLASTER, a little (0) to a heap
 * (2).</li>
 * </ul>
 */
public final class RepairBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<RepairBlock> CODEC=simpleCodec(RepairBlock::new);
    public enum Kind implements StringRepresentable {
        TAP,WALL,SKIRTING,SAG,PUDDLE,BOARD,STOPCOCK,TABLE,LOW_TABLE,TRAY,BROOM,HALL_STAND,DOORMAT,
        STAIN_A1,STAIN_A2,STAIN_A3,STAIN_B1,STAIN_B2,STAIN_B3,STAIN_C1,STAIN_C2,STAIN_C3,STAIN_D1,STAIN_D2,STAIN_D3,STAIN_E1,STAIN_E2,STAIN_E3,STAIN_F1,STAIN_F2,STAIN_F3,
        SAG_NW,SAG_NE,SAG_W,SAG_E,SAG_SW,SAG_SE,
        KITCHEN_CHAIR,COOKER,SINK,WALL_CUPBOARD,CALENDAR,BED,DRAWERS,NIGHTSTAND,COAT_STAND,SETTEE,ARMCHAIR,FIREPLACE,PICTURE,WINDOW,RUG,
        TOILET,BATH,MIRROR,TOWEL_RAIL,BUCKET,TANK,BOXES,SUITCASE,CLOTHES_HORSE,METER,VACUUM,BANISTER,DUSTBIN,WASHING_LINE,DRAINPIPE,GUTTER,
        JOIST,PIPE,LOW_PLASTER,FALLEN_PLASTER;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,3);
    public RepairBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.WALL).setValue(STAGE,0));}
    public static BlockState of(Kind kind,Direction facing,int stage){return OrdinaryHallRegistry.REPAIR.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing).setValue(STAGE,Math.max(0,Math.min(3,stage)));}
    public static BlockState of(Kind kind,int stage){return of(kind,Direction.NORTH,stage);}
    public static boolean is(BlockState s){return s.getBlock() instanceof RepairBlock;}
    public static boolean is(BlockState s,Kind kind){return is(s)&&s.getValue(KIND)==kind;}
    public static int stage(BlockState s){return is(s)?s.getValue(STAGE):-1;}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE);}
    private static VoxelShape t(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){return MarshBlock.turned(f,x0,y0,z0,x1,y1,z1);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        var f=s.getValue(FACING);
        return switch(s.getValue(KIND)){
            case WALL,SKIRTING,SAG,BOARD,DOORMAT->Shapes.block();
            case TAP->Block.box(2,0,3,14,14,14);
            case PUDDLE->Block.box(0,0,0,16,s.getValue(STAGE)>=2?4:1,16);
            case STOPCOCK->t(f,4,1,6,12,10,16);
            case TABLE->Block.box(0,0,0,16,12,16);
            case LOW_TABLE->Block.box(1,0,1,15,7,15);
            case TRAY->s.getValue(STAGE)==1?Block.box(1,0,2,15,1,15):Block.box(1,0,2,15,2,15);
            case BROOM->t(f,4,0,11,12,16,16);
            case HALL_STAND->t(f,1,0,8,15,12,16);
            case STAIN_A1,STAIN_A2,STAIN_A3,STAIN_B1,STAIN_B2,STAIN_B3,STAIN_C1,STAIN_C2,STAIN_C3,STAIN_D1,STAIN_D2,STAIN_D3,STAIN_E1,STAIN_E2,STAIN_E3,STAIN_F1,STAIN_F2,STAIN_F3,
                SAG_NW,SAG_NE,SAG_W,SAG_E,SAG_SW,SAG_SE,WINDOW->Shapes.block();
            case KITCHEN_CHAIR->t(f,3,0,3,13,16,13);
            case COOKER->t(f,1,0,2,15,16,16);
            case SINK->t(f,0,0,1,16,14,16);
            case WALL_CUPBOARD->t(f,0,2,9,16,15,16);
            case CALENDAR->t(f,4,2,15,12,13,16);
            case PICTURE->t(f,2,4,15,14,13,16);
            case BED->Block.box(0,0,0,16,10,16);
            case DRAWERS->t(f,1,0,5,15,15,16);
            case NIGHTSTAND->t(f,3,0,5,13,10,15);
            case COAT_STAND->Block.box(4,0,4,12,16,12);
            case SETTEE,ARMCHAIR->t(f,0,0,1,16,16,16);
            case FIREPLACE->s.getValue(STAGE)==0?t(f,0,0,4,16,16,16):t(f,0,0,8,16,13,16);
            case RUG->Block.box(0,0,0,16,1,16);
            case TOILET->switch(s.getValue(STAGE)){case 0->t(f,3.5,0,3.5,12.5,9,16);case 1->t(f,7,0,10.75,13.25,16,16);default->t(f,2,2,7,14,10,16);};
            case BATH->t(f,1,0,0,16,9,16);
            case MIRROR->t(f,2.5,0,11,13.5,13,16);
            case TOWEL_RAIL->t(f,1,2,12,15,9.5,16);
            case BUCKET->Block.box(3.5,0,4,12.5,11.5,12);
            case TANK->Block.box(3,0,3,13,16,13);
            case BOXES->t(f,1,0,1,15,14,15);
            case SUITCASE->s.getValue(STAGE)==0?t(f,1,0,2.5,15,4,13):t(f,2,0,6,14,13,10);
            case CLOTHES_HORSE->t(f,0,0,5,16,14,11);
            case METER->t(f,2,1,10,14,16,16);
            case VACUUM->t(f,4,0,3,12,16,11);
            case BANISTER->s.getValue(STAGE)==0?t(f,6.5,0,0,9.5,16,16):t(f,4.5,0,0,11.5,16,11.5);
            case DUSTBIN->Block.box(2,0,2.5,14,14.5,13.5);
            case WASHING_LINE->t(f,0,2,7.25,16,13,8.75);
            case DRAINPIPE->t(f,5,0,4,11,16,16);
            case GUTTER->t(f,0,12,10,16,15,16);
            case JOIST->t(f,0,8,6,16,16,10);
            case PIPE->t(f,6,0,0,10,4,16);
            case LOW_PLASTER->Block.box(0,8,0,16,16,16);
            case FALLEN_PLASTER->Block.box(2,0,2,14,3,14);
        };
    }
    /** Water, the tray and the broom are in nobody's way; nor are the rug, what hangs on a wall or a line, or plaster on the floor. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return switch(s.getValue(KIND)){case PUDDLE,TRAY,BROOM,RUG,CALENDAR,PICTURE,WASHING_LINE,FALLEN_PLASTER,TOWEL_RAIL->Shapes.empty();default->getShape(s,l,p,c);};
    }
}
