package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.*;

/** The night-duty ward's own finishes and enamel fittings. No story state lives in these blocks. */
public final class NightWardBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<NightWardBlock> CODEC=simpleCodec(NightWardBlock::new);
    public enum Kind implements StringRepresentable {
        WALL,DADO,FLOOR,CEILING,CURTAIN,CALL_PANEL,WINDOW,BED_HEAD,BED_FOOT,CHAIR,BEDSIDE,TABLE,STOOL,LIGHT,
        // 0.4.199, the clinical ward (NightWard): the station counter, a basin, the call column, unlit ceiling panels, bed-head
        // service panels, a monitor on a wheeled stand, skirting night lights, a trolley and a drip stand.
        COUNTER,SINK,COLUMN,LIGHT_OFF,BED_UNIT,MONITOR_STAND,MONITOR,NIGHT_LIGHT,TROLLEY,DRIP,
        // 0.4.590: the chart's carrier station (a cabinet, a lit chamber with the carrier in it, and the pipe to the ceiling), and
        // the call light over each bay, off and on.
        TUBE_BASE,TUBE_STATION,TUBE_PIPE,CALL_DOME,CALL_DOME_ON;
        public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public NightWardBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.WALL).setValue(FACING,Direction.NORTH));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,FACING);}
    public static BlockState of(Kind k){return of(k,Direction.NORTH);}
    public static BlockState of(Kind k,Direction d){return NovelRegistry.NIGHT_WARD.get().defaultBlockState().setValue(KIND,k).setValue(FACING,d);}
    public static double[][] boxes(Kind k){return switch(k){
        case BED_HEAD->new double[][]{{1,3,0,15,5,16},{1,5,0,15,9,16},{2,9,0,14,11,5},{1,0,1,3,15,3},{13,0,1,15,15,3},{3,12,1,13,14,3}};
        case BED_FOOT->new double[][]{{1,3,0,15,5,16},{1,5,0,15,9,16},{1,0,13,3,12,15},{13,0,13,15,12,15},{3,10,13,13,12,15}};
        case CHAIR->new double[][]{{2,7,2,14,9,14},{2,0,2,4,7,4},{12,0,2,14,7,4},{2,0,12,4,16,14},{12,0,12,14,16,14},{3,10,12,13,16,14}};
        case BEDSIDE->new double[][]{{1,3,1,15,16,15},{2,0,2,4,3,4},{12,0,2,14,3,4},{2,0,12,4,3,14},{12,0,12,14,3,14}};
        case TABLE->new double[][]{{0,14,0,16,16,16},{2,0,2,4,14,4},{12,0,2,14,14,4},{2,0,12,4,14,14},{12,0,12,14,14,14}};
        case STOOL->new double[][]{{2,7,2,14,9,14},{3,0,3,5,7,5},{11,0,3,13,7,5},{3,0,11,5,7,13},{11,0,11,13,7,13}};
        case LIGHT->new double[][]{{0,0,0,16,16,16}}; // keeps the authored sea lantern's support and light volume
        case COUNTER->new double[][]{{0,0,0,16,14,16},{0,14,0,16,16,16}};
        case SINK->new double[][]{{2,0,4,14,10,14},{1,10,2,15,13,15},{2,13,3,4,15,14},{12,13,3,14,15,14},{4,13,3,12,15,5},{4,13,12,12,15,14},{7,15,11,9,16,14}};
        case BED_UNIT->new double[][]{{0,3,13,16,13,16},{5,9,9,11,12,13}};
        case MONITOR_STAND->new double[][]{{2,0,2,14,2,14},{7,2,7,9,16,9}};
        case MONITOR->new double[][]{{3,6,6,13,14,10},{7,0,7,9,7,9}};
        case NIGHT_LIGHT->new double[][]{{5,2,14,11,5,16}};
        case TROLLEY->new double[][]{{1,0,2,15,14,14}};
        case DRIP->new double[][]{{3,0,3,13,1,13},{7,1,7,9,16,9}};
        case TUBE_BASE->new double[][]{{3,0,3,13,13,13},{2,13,2,14,14,14},{5,14,5,11,16,11}};
        case TUBE_STATION->new double[][]{{4,0,4,12,16,12}};
        case TUBE_PIPE->new double[][]{{5.5,0,5.5,10.5,16,10.5}};
        case CALL_DOME,CALL_DOME_ON->new double[][]{{5,13,5,11,16,11}};
        default->new double[][]{{0,0,0,16,16,16}};
    };}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){var kept=SHAPES_0767.get(s);if(kept==null){kept=shapeBuilt0767(s);SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private VoxelShape shapeBuilt0767(BlockState s){
        var result=Shapes.empty();int turns=switch(s.getValue(FACING)){case EAST->1;case SOUTH->2;case WEST->3;default->0;};
        for(var b:boxes(s.getValue(KIND))){double x0=b[0],z0=b[2],x1=b[3],z1=b[5];for(int i=0;i<turns;i++){double a=16-z1,e=16-z0;z0=x0;z1=x1;x0=a;x1=e;}result=Shapes.or(result,Block.box(x0,b[1],z0,x1,b[4],z1));}
        return result;
    }
    private static boolean solid(Kind k){return k.ordinal()<=Kind.CALL_PANEL.ordinal()||k==Kind.COLUMN||k==Kind.LIGHT_OFF;}
    /** The lit panels, the skirting night lights and a monitor's screen give light; nothing else does. */
    public static int light(BlockState s){return switch(s.getValue(KIND)){case LIGHT->15;case NIGHT_LIGHT->6;case MONITOR->3;case TUBE_STATION->7;case CALL_DOME_ON->6;default->0;};}
    @Override protected VoxelShape getOcclusionShape(BlockState s,BlockGetter l,BlockPos p){return solid(s.getValue(KIND))?Shapes.block():Shapes.empty();}
    @Override protected int getLightBlock(BlockState s,BlockGetter l,BlockPos p){return solid(s.getValue(KIND))?15:0;}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
}
