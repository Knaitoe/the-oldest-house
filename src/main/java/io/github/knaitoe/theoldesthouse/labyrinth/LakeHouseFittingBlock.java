package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.shapes.*;

/**
 * The submerged house's own fitted furniture. Only its deliberately dry dining chairs hold air.
 * <p>0.4.830 (docs/LAKE_HOUSE_0_4_830.md): what is longer than a cell is made of its ends and its middle, what stands two high of its halves; a piece looks toward the side it
 * is used from, and _LEFT is the left end for whoever stands before it. Drawn by tools/draw_lake_house_rooms.py; new kinds go at the end.
 */
public final class LakeHouseFittingBlock extends Block implements SimpleWaterloggedBlock {
    public static final MapCodec<LakeHouseFittingBlock> CODEC=simpleCodec(LakeHouseFittingBlock::new);
    public enum Kind implements StringRepresentable {
        COATRACK,KEY_BOWL,BULB,TABLE,CHAIR,ASH_TRAY,BOOKCASE,POOL_TABLE,SOFA,PAINTING,
        ISLAND,BEAVER,RED_RUNNER,WARDROBE,BED,SAUNA_BENCH,SAUNA_DOOR,HALF_DOOR,LAMP,CANDLE,HEARTH,DRESS,
        HALL_TABLE,CLOCK_LOW,CLOCK_HIGH,MIRROR,PICTURE_A,PICTURE_B,PICTURE_C,DINING_CORNER,DINING_SIDE,DINING_LAID,SIDEBOARD_LEFT,SIDEBOARD,SIDEBOARD_RIGHT,
        BOOKS_LOW_A,BOOKS_LOW_B,BOOKS_HIGH_A,BOOKS_HIGH_B,DESK_LEFT,DESK,DESK_RIGHT,ARMCHAIR,GLOBE,
        POOL_CORNER,POOL_SIDE,POOL_RACK_LEFT,POOL_RACK_RIGHT,POOL_CUE,SOFA_LEFT,SOFA_MID,SOFA_RIGHT,MANTEL_LEFT,MANTEL,MANTEL_RIGHT,CUE_RACK,
        ISLAND_LEFT,ISLAND_MID,ISLAND_RIGHT,COUNTER_DOOR,COUNTER_DRAWERS,SINK,CUPBOARD,RANGE_LEFT,RANGE_RIGHT,ICEBOX_LOW,ICEBOX_HIGH,
        BED_HEAD_LEFT,BED_HEAD_RIGHT,BED_FOOT_LEFT,BED_FOOT_RIGHT,SMALL_BED_HEAD,SMALL_BED_FOOT,WARDROBE_HIGH,TOY_CHEST,TOY_SHELF,ROCKING_HORSE,BANISTER,
        TRUNK,CARTONS,CRADLE,FRAMES,MARKS_A,MARKS_B,MARKS_C,SAUNA_STOVE,SAUNA_BUCKET,POOL_LADDER,LOUNGER_HEAD,LOUNGER_FOOT,
        DESK_CHAIR,LOG_BASKET,STOOL,CURTAIN_LOW_LEFT,CURTAIN_LOW_RIGHT,CURTAIN_HIGH_LEFT,CURTAIN_HIGH_RIGHT;
        @Override public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT=BlockStateProperties.LIT,WATERLOGGED=BlockStateProperties.WATERLOGGED;
    public LakeHouseFittingBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.TABLE).setValue(FACING,Direction.NORTH).setValue(LIT,false).setValue(WATERLOGGED,true));}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,FACING,LIT,WATERLOGGED);}
    @Override public boolean canPlaceLiquid(net.minecraft.world.entity.player.Player p,BlockGetter l,BlockPos at,BlockState s,Fluid f){return s.getValue(KIND)!=Kind.CHAIR&&SimpleWaterloggedBlock.super.canPlaceLiquid(p,l,at,s,f);}
    @Override public boolean placeLiquid(LevelAccessor l,BlockPos at,BlockState s,FluidState f){return s.getValue(KIND)!=Kind.CHAIR&&SimpleWaterloggedBlock.super.placeLiquid(l,at,s,f);}
    @Override protected FluidState getFluidState(BlockState s){return s.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(s);}
    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState other,LevelAccessor l,BlockPos at,BlockPos neighbour){if(s.getValue(WATERLOGGED))l.scheduleTick(at,Fluids.WATER,Fluids.WATER.getTickDelay(l));return super.updateShape(s,d,other,l,at,neighbour);}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
    /** 0.4.830: the water round a dry chair draws no wall toward it; it stood in the dark like a block of blue glass. The beads of air on it tell. */
    @Override public boolean shouldHideAdjacentFluidFace(BlockState s,Direction face,FluidState beside){return s.getValue(KIND)==Kind.CHAIR||super.shouldHideAdjacentFluidFace(s,face,beside);}
    public static boolean is(BlockState s,Kind k){return s.is(LakeHouseRegistry.FITTING.get())&&s.getValue(KIND)==k;}
    public static BlockState of(Kind k,Direction d){return LakeHouseRegistry.FITTING.get().defaultBlockState().setValue(KIND,k).setValue(FACING,d).setValue(WATERLOGGED,k!=Kind.CHAIR);}
    public static int light(BlockState s){return switch(s.getValue(KIND)){case CANDLE,HEARTH->7;case SAUNA_STOVE->4;case LAMP,BULB->s.getValue(LIT)?14:0;default->0;};}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){var kept=SHAPES_0767.get(s);if(kept==null){kept=LakeLandingBlock.turned(shape(s.getValue(KIND),s.getValue(LIT)),s.getValue(FACING));SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    /** As the piece is drawn, looking north. */
    private static VoxelShape shape(Kind k,boolean lit){return switch(k){
        case COATRACK->Shapes.or(box(3,0,3,13,2,13),box(6,2,6,10,16,10));
        case KEY_BOWL,ASH_TRAY->box(4,-3,4,12,2,12);
        case BEAVER->box(5.6,-3,4,10.4,5,14);
        case CANDLE->box(4.6,-3,4.6,11.4,8,11.4);
        case BULB->box(3,2,3,13,16,13);
        case LAMP->box(5,3,6,11,13,16);
        case TABLE,DINING_CORNER,DINING_SIDE,DINING_LAID,ISLAND,ISLAND_LEFT,ISLAND_MID,ISLAND_RIGHT,RANGE_LEFT,RANGE_RIGHT->box(0,0,0,16,13,16);
        case HALL_TABLE,SIDEBOARD_LEFT,SIDEBOARD,SIDEBOARD_RIGHT->box(0,0,3,16,13,16);
        case DESK_LEFT,DESK,DESK_RIGHT->box(0,0,.6,16,13,16);
        case CHAIR->Shapes.or(box(2,0,2,14,9.6,14),box(2,9.6,12.8,14,16,14.4));
        case DESK_CHAIR->Shapes.or(box(2,0,2,14,9.2,14),box(2,9.2,11.8,14,16,13.8));
        case STOOL->box(2.8,0,2.8,13.2,9.2,13.2);
        case ARMCHAIR->Shapes.or(box(1,0,1.6,15,11.4,15),box(1.2,11.4,9.6,14.8,16,15));
        case SOFA,SOFA_LEFT,SOFA_MID,SOFA_RIGHT->Shapes.or(box(0,0,1.8,16,8.6,15),box(0,8.6,10,16,16,15));
        case BOOKCASE,BOOKS_LOW_A,BOOKS_LOW_B,BOOKS_HIGH_A,BOOKS_HIGH_B,CUPBOARD->box(0,0,7,16,16,16);
        case TOY_SHELF->box(0,0,8.6,16,16,16);
        case WARDROBE,WARDROBE_HIGH->box(0,0,3,16,16,16);
        case CLOCK_LOW,CLOCK_HIGH->box(1.4,0,3.4,14.6,16,16);
        case ICEBOX_LOW,ICEBOX_HIGH->box(1,0,2,15,16,16);
        case PAINTING,MIRROR,PICTURE_A,PICTURE_B,PICTURE_C->box(1,1,14,15,15,16);
        case MARKS_A,MARKS_B,MARKS_C->box(0,0,15,16,16,16);
        case CUE_RACK->box(1,0,13.4,15,16,16);
        case POOL_TABLE,POOL_CORNER,POOL_SIDE,POOL_RACK_LEFT,POOL_RACK_RIGHT,POOL_CUE->box(0,0,0,16,13.6,16);
        case MANTEL_LEFT,MANTEL,MANTEL_RIGHT->Shapes.or(box(0,-2.4,10.6,16,1.6,16),box(4.6,1.6,12,11.4,9,16));
        case HEARTH->Shapes.block();
        case COUNTER_DOOR,COUNTER_DRAWERS,SINK->Shapes.or(box(0,0,.8,16,13,16),box(0,13,15,16,16,16));
        case RED_RUNNER->box(0,0,0,16,1,16);
        case BED->box(0,0,0,16,9.6,16);
        case BED_HEAD_LEFT,BED_HEAD_RIGHT->Shapes.or(box(0,0,0,16,9.6,14.6),box(0,0,14.6,16,16,16));
        case BED_FOOT_LEFT,BED_FOOT_RIGHT->Shapes.or(box(0,0,1.4,16,9.6,16),box(0,0,0,16,12,1.4));
        case SMALL_BED_HEAD->Shapes.or(box(1.6,0,0,14.4,8.4,14.6),box(1.6,0,14.6,14.4,13.4,16));
        case SMALL_BED_FOOT->box(1.6,0,0,14.4,9.6,16);
        case TOY_CHEST->box(.6,0,3.2,15.4,9,15.4);
        case ROCKING_HORSE->box(4.4,0,1,11.6,13,15);
        case BANISTER->box(0,0,6.4,16,14.4,9.6);
        case TRUNK->box(.8,0,2.2,15.2,11.8,14.4);
        case CARTONS->Shapes.or(box(1,0,4,11,14,14),box(11,0,2,15.6,5,8));
        case CRADLE->box(2.6,0,2,13.4,15,14);
        case FRAMES->box(1,0,8,15,13,16);
        case LOG_BASKET->box(1.6,0,2.6,14.4,10,13.4);
        case GLOBE->box(3,0,3,13,15.4,13);
        case SAUNA_BENCH->Shapes.or(box(0,0,1,16,5.8,6.4),box(0,0,6.4,16,11,16));
        case SAUNA_STOVE->box(1,0,1.2,15,16,16);
        case SAUNA_BUCKET->box(3.7,0,3.7,12.3,7.4,12.3);
        case SAUNA_DOOR->lit?box(14,0,0,16,16,16):box(0,0,14,16,16,16);
        case HALF_DOOR->box(0,0,13,8,16,16);
        case POOL_LADDER->box(3,0,12.4,13,16,14.2);
        case LOUNGER_HEAD->Shapes.or(box(2,0,0,14,6,8),box(2,5,8,14,12,16));
        case LOUNGER_FOOT->box(2,0,1,14,6.8,16);
        case CURTAIN_LOW_LEFT->box(8,0,12.6,16,16,15);
        case CURTAIN_LOW_RIGHT->box(0,0,12.6,8,16,15);
        case CURTAIN_HIGH_LEFT->box(3.4,0,12.8,16,16,15);
        case CURTAIN_HIGH_RIGHT->box(0,0,12.8,12.6,16,15);
        case DRESS->Shapes.empty();
    };}
    /** What hangs on a wall, and a door that has come to be half of one, is no hindrance to a swimmer. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){return switch(s.getValue(KIND)){
        case HALF_DOOR,SAUNA_DOOR,DRESS,BULB,LAMP,PAINTING,MIRROR,PICTURE_A,PICTURE_B,PICTURE_C,MARKS_A,MARKS_B,MARKS_C,CUE_RACK,POOL_LADDER,
            CURTAIN_LOW_LEFT,CURTAIN_LOW_RIGHT,CURTAIN_HIGH_LEFT,CURTAIN_HIGH_RIGHT->Shapes.empty();
        default->getShape(s,l,at,c);};}
}
