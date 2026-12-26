package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

/**
 * 0.4.253, After the People Lights Have Gone Off (docs/PEOPLE_LIGHTS_0_4_253.md): the house's own fittings, drawn by
 * tools/draw_people_lights_art.py. Models face north as drawn and turn with {@link #FACING}; a fitting against a wall has its back to
 * it. The wheelchair faces the way its sitter would. Stages: the bathroom mirror hung where Stan put it (0) or lowered where Kelly can
 * see herself (1); the hall runner laid (0) or rolled up at the wall (1); the cards on the table put away (0) or dealt (1). 0.4.817
 * (the reader is Mark): the chicken bucket on the loft's floor (0), standing at the edge as the railing (1) or on its side (2); a
 * drink with a straw; a streak of blood on the night's tile (0) or rubbed larger (1); and the newel before its finial (1).
 */
public final class PeopleLightsBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<PeopleLightsBlock> CODEC=simpleCodec(PeopleLightsBlock::new);
    public enum Kind implements StringRepresentable {
        CHAIR,NEWEL,MIRROR,CASE,PHOTO,RAILING,MATTRESS,OFFER,PHONE,CARDS,GRAB_RAIL,RUNNER,BUCKET,CUP,STREAK,
        // 0.4.822: the house's own furnishings, drawn for it (no piece borrowed from another house).
        BANISTER,BALUSTRADE,COUNTER,SINK,RANGE,FRIDGE,UPPER,HOOD,TABLE,KITCHEN_CHAIR,BOXES,TOILET,VANITY,TUB,TOWEL_BAR,
        BATH_MAT,BED,NIGHTSTAND,DRESSER,SOFA,COFFEE_TABLE,TV,FLOOR_LAMP,PENDANT,CEILING_LIGHT,COAT_HOOKS,SHOE_BENCH,DESK,
        DESK_CHAIR,BOOKCASE,WORKBENCH,SHELF,WATER_HEATER,SUMP,CAR_FRONT,CAR_REAR,TRUCK_FRONT,TRUCK_REAR,SOLID,
        // The review's art pass (tools/draw_people_lights_art.py): the outside (a double-hung window in the wall's outer block, lower 0,
        // upper 1, one block high 2; its inner reveal and casing; the same window with shutters; the gutter, its outlet, the
        // downspout; the porch lantern out or lit; the garage door's panel, bottom panel, or up), the garage (the poured ramp's upper
        // and lower half, with or without its rail; the bulb on its cord), a closet door (lower, upper), Mark's bath (almond toilet,
        // tub and shower, vanity, medicine cabinet, his towel or his robe, the plain shower curtain shut, pushed back or the rod only),
        // Kelly's bath (her curtain, the transfer bench on the tub's foot, the paper holder, a wastebasket or the study's, the things
        // on a vanity, hers or his), and the bedroom (his nightstand with the clock, hers with her water and pills, each bare, lamp
        // out or lit; the braided rug; the curtains shut low, shut high, or open; the laundry basket).
        WINDOW,WINDOW_INNER,SHUTTERS,GUTTER,PORCH_LIGHT,GARAGE_DOOR,RAMP,RAMP_RAIL,SHOP_LIGHT,CLOSET_DOOR,TOILET_B,TUB_SHOWER,VANITY_B,
        MED_CABINET,TOWEL_BAR_B,SHOWER_CURTAIN,BATH_CURTAIN,TUB_BENCH,TP_HOLDER,WASTEBASKET,TOILETRIES,NIGHTSTAND_B,NIGHTSTAND_C,RUG,CURTAINS,LAUNDRY,
        // 0.4.839: a leaf of the gate across the driveway, from its hinges (0) over its middle (1) to where the two leaves meet (2).
        DRIVE_GATE;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,2);
    public PeopleLightsBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.CHAIR).setValue(STAGE,0));}
    public static BlockState of(Kind kind,Direction facing){return of(kind,facing,0);}
    public static BlockState of(Kind kind,Direction facing,int stage){return PeopleLightsRegistry.FITTING.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing).setValue(STAGE,stage);}
    /** 0.4.822: the light a lit lamp, screen or headlight gives. */
    public static int light(BlockState s){
        return switch(s.getValue(KIND)){
            case PENDANT,CEILING_LIGHT,FLOOR_LAMP->s.getValue(STAGE)==1?13:0;
            case TV->s.getValue(STAGE)==1?7:0;
            case NIGHTSTAND,NIGHTSTAND_B,NIGHTSTAND_C->s.getValue(STAGE)==2?11:0;
            case PORCH_LIGHT,SHOP_LIGHT->s.getValue(STAGE)==1?12:0;
            case CAR_FRONT->s.getValue(STAGE)==1?12:0;
            default->0;
        };
    }
    public static boolean is(BlockState s,Kind kind){return s.is(PeopleLightsRegistry.FITTING.get())&&s.getValue(KIND)==kind;}
    public static Kind kind(BlockState s){return s.is(PeopleLightsRegistry.FITTING.get())?s.getValue(KIND):null;}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
    static VoxelShape box(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){return WorkPrintBlock.box(f,x0,y0,z0,x1,y1,z1);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){var kept=SHAPES_0767.get(s);if(kept==null){kept=shapeBuilt0767(s);SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private VoxelShape shapeBuilt0767(BlockState s){
        var f=s.getValue(FACING);
        return switch(s.getValue(KIND)){
            case CHAIR->Block.box(2,0,1,14,15,15);
            case NEWEL->Block.box(4,0,4,12,16,12);
            case MIRROR->s.getValue(STAGE)==0?box(f,3,6,15,13,16,16):box(f,3,0,15,13,10,16);
            case CASE->Block.box(3,0,5,13,7,11);
            case PHOTO->box(f,3,3,15,13,13,16);
            case RAILING->box(f,0,0,12,16,16,16);
            case MATTRESS->Block.box(0,0,0,16,3,16);
            case OFFER,CARDS->Block.box(3,0,3,13,1,13);
            case PHONE->box(f,5,2,13,11,13,16);
            case GRAB_RAIL->box(f,1,5,13,15,9,16);
            case RUNNER->s.getValue(STAGE)==0?Block.box(0,0,0,16,1,16):box(f,1,0,10,15,5,15);
            case BUCKET->Block.box(4,0,4,12,9,12);
            case CUP->Block.box(5,0,5,11,7,11);
            case STREAK->Block.box(1,0,1,15,.25,15);
            case BANISTER->box(f,5,0,0,11,16,16);
            case BALUSTRADE->s.getValue(STAGE)==1?Block.box(5,0,5,11,16,11):box(f,0,0,6,16,15,10);
            case COUNTER,SINK,RANGE->box(f,0,0,0,16,15,16);
            case FRIDGE,BOOKCASE,SHELF,WATER_HEATER->Block.box(1,0,1,15,16,15);
            case UPPER,HOOD->box(f,0,2,9,16,14,16);
            case TABLE->Block.box(0,0,0,16,15,16);
            case KITCHEN_CHAIR,DESK_CHAIR->Block.box(3,0,3,13,10,13);
            case BOXES,DRESSER,WORKBENCH,DESK->box(f,0,0,3,16,14,16);
            case TOILET->box(f,3,0,2,13,15,16);
            case VANITY->box(f,0,0,1,16,15,16);
            case TUB->Block.box(0,0,0,16,9,16);
            case TOWEL_BAR,COAT_HOOKS->box(f,1,1,11,15,13,16);
            case BATH_MAT,SUMP->Block.box(2,0,2,14,.5,14);
            case BED->Block.box(0,0,0,16,10,16);
            case NIGHTSTAND->box(f,2,0,3,14,12,15);
            case SOFA->Block.box(0,0,0,16,9,16);
            case COFFEE_TABLE->box(f,1,0,3,15,10,13);
            case TV->box(f,1,0,4,15,16,15);
            case FLOOR_LAMP->Block.box(5,0,5,11,16,11);
            case PENDANT->Block.box(5,6,5,11,16,11);
            case CEILING_LIGHT->Block.box(4,13,4,12,16,12);
            case SHOE_BENCH->box(f,1,0,6,15,9,15);
            case CAR_FRONT,CAR_REAR,TRUCK_FRONT,TRUCK_REAR,SOLID->Block.box(0,0,0,16,s.getValue(STAGE)==2&&s.getValue(KIND)==Kind.SOLID?10:16,16);
            case WINDOW,WINDOW_INNER,SHUTTERS,CLOSET_DOOR->Block.box(0,0,0,16,16,15.9); // a hair short of a whole cube, so that its faces are lit from the room
            case GUTTER->s.getValue(STAGE)==2?box(f,6,0,12,10,16,16):box(f,0,9,7,16,16,16);
            case PORCH_LIGHT->box(f,4,3,5,12,15,16);
            case GARAGE_DOOR->s.getValue(STAGE)==2?Block.box(0,13,0,16,16,16):box(f,0,0,5,16,16,8);
            case DRIVE_GATE->box(f,0,0,6.25,16,16,9.75);
            // The ramp climbs in quarter-block steps, the lower half to half a block, the upper to a whole.
            case RAMP,RAMP_RAIL->s.getValue(STAGE)==0?Shapes.or(box(f,0,0,0,16,12,16),box(f,0,0,0,16,16,8)):Shapes.or(box(f,0,0,0,16,4,16),box(f,0,0,0,16,8,8));
            case SHOP_LIGHT->Block.box(6,3,6,10,16,10);
            case TOILET_B->box(f,3,0,2,13,15,16);
            case TUB_SHOWER,TUB_BENCH->Block.box(0,0,0,16,9,16);
            case VANITY_B->box(f,0,0,1,16,15,16);
            case MED_CABINET->box(f,2,2,12,14,16,16);
            case TOWEL_BAR_B->box(f,2,0,11,14,14,16);
            case SHOWER_CURTAIN,BATH_CURTAIN->box(f,0,0,13,16,16,16);
            case TP_HOLDER->box(f,3,6,10,13,11,16);
            case WASTEBASKET->Block.box(5,0,5,11,7,11);
            case TOILETRIES->Block.box(2,0,3,14,6,14);
            case NIGHTSTAND_B,NIGHTSTAND_C->box(f,2,0,3,14,12,15);
            case RUG->Block.box(0,0,0,16,.5,16);
            case CURTAINS->box(f,0,0,12,16,16,16);
            case LAUNDRY->Block.box(3,0,4,13,9,12);
        };
    }
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return switch(s.getValue(KIND)){
            // 0.4.830: not the air mattress: it bears whoever lies on it.
            case MIRROR,PHOTO,OFFER,CARDS,PHONE,GRAB_RAIL,RUNNER,CUP,STREAK,BATH_MAT,SUMP,PENDANT,CEILING_LIGHT,TOWEL_BAR,COAT_HOOKS,UPPER,HOOD,
                 GUTTER,PORCH_LIGHT,SHOP_LIGHT,MED_CABINET,TOWEL_BAR_B,SHOWER_CURTAIN,BATH_CURTAIN,TP_HOLDER,TOILETRIES,RUG,CURTAINS->Shapes.empty();
            // A banister and a rail hold a body back as the loft's does.
            case BANISTER->box(s.getValue(FACING),5,0,0,11,24,16);
            case BALUSTRADE->s.getValue(STAGE)==1?Block.box(5,0,5,11,24,11):box(s.getValue(FACING),0,0,6,16,24,10);
            // The loft's rail stands a block and a half to the hand, so nobody climbs over it; so does the gate across the drive.
            case RAILING->box(s.getValue(FACING),0,0,12,16,24,16);
            case DRIVE_GATE->box(s.getValue(FACING),0,0,6.25,16,24,9.75);
            default->getShape(s,l,p,c);
        };
    }
    @Override protected VoxelShape getOcclusionShape(BlockState s,BlockGetter l,BlockPos p){return Shapes.empty();}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
}
