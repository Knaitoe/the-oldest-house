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
 * </ul>
 */
public final class RepairBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<RepairBlock> CODEC=simpleCodec(RepairBlock::new);
    public enum Kind implements StringRepresentable {
        TAP,WALL,SKIRTING,SAG,PUDDLE,BOARD,STOPCOCK,TABLE,LOW_TABLE,TRAY,BROOM,HALL_STAND,DOORMAT;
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
        };
    }
    /** Water, the tray and the broom are in nobody's way. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return switch(s.getValue(KIND)){case PUDDLE,TRAY,BROOM->Shapes.empty();default->getShape(s,l,p,c);};
    }
}
