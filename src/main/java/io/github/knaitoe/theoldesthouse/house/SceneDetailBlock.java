package io.github.knaitoe.theoldesthouse.house;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

/** Small authored clutter, drawn by tools/draw_scene_details.py. Selection follows the mesh; it never obstructs a story route. */
public final class SceneDetailBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<SceneDetailBlock> CODEC=simpleCodec(SceneDetailBlock::new);
    public enum Kind implements StringRepresentable { BOOKS, TEA_SET, SHOES, BLANKET, SATCHEL, TOOLS, BOTTLES, VASE, FEED_SACK, FILE_TRAY, TOWELS, COAT, CRATE, ROPE_COIL, CROCK, TABLE_LAMP, CLOCK, TOYS, DISH_RACK, FRAME, INK_PAPERS, MEDICAL_TRAY, DUSTPAN, HYMNALS;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
        public boolean wall(){return this==COAT||this==CLOCK||this==FRAME;}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final BooleanProperty LIT=BooleanProperty.create("lit");
    public SceneDetailBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.BOOKS).setValue(LIT,true));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,LIT);}
    public static BlockState state(Kind kind,Direction facing){return HouseBlocks.SCENE_DETAIL.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
    public static boolean supported(BlockGetter level,BlockPos at,BlockState state){
        var facing=state.getValue(FACING);var kind=state.getValue(KIND);
        BlockPos support=kind.wall()?at.relative(facing.getOpposite()):at.below();
        var backing=level.getBlockState(support);
        if(kind.wall())return backing.isFaceSturdy(level,support,facing);
        // Inset dresser/bedside tops can support a small object without filling the whole block face.
        var bounds=state.getShape(level,at).bounds();
        var footprint=Block.box(bounds.minX*16,15.999,bounds.minZ*16,bounds.maxX*16,16,bounds.maxZ*16);
        return !Shapes.joinIsNotEmpty(footprint,backing.getShape(level,support),BooleanOp.ONLY_FIRST);
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){var kept=SHAPES_0767.get(s);if(kept==null){kept=shapeBuilt0767(s);SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private VoxelShape shapeBuilt0767(BlockState s){
        double[][] boxes=switch(s.getValue(KIND)) {
            case BOOKS -> new double[][]{{2,0,3,14,3,12},{1,3,2,13,6,11},{3,6,3,13,8,11},{2.5,8,2.5,12.5,10,11.5}};
            case TEA_SET -> new double[][]{{1,0,2,15,1,14},{1,1,4,2,2,12},{14,1,4,15,2,12},{5,1,8,11,4.5,13},{7.5,4.5,10,8.5,5,11},{11,1.5,10,13,3.75,11},{3,2,10,5,4.75,11},{2.5,1,2.5,7.5,3.5,7.5},{8.5,1,2.5,13.5,3.5,7.5}};
            case SHOES -> new double[][]{{2,0,3,6,2,8},{3,2,6,5,2.5,8},{2,0,8,6,3,13},{9,0,1,13,2,6},{10,2,4,12,2.5,6},{9,0,6,13,3,11}};
            case BLANKET -> new double[][]{{2,0,2,14,6,13},{2,6,6,14,7,13}};
            case SATCHEL -> new double[][]{{3,0,5,13,9,11},{3,3,3.5,13,9,5},{4,0,4,12,4,5},{7,1,3,9,9,3.5},{6.5,3,2.5,9.5,5,3.5},{3,9,7,13,12,9}};
            case TOOLS -> new double[][]{{1,0,2,15,3,13},{3,3,4,5,4,8.5},{5,3,5,13,3.5,6}};
            case BOTTLES -> new double[][]{{9,0,8,13,6,12},{9.5,6,8.5,12.5,7,11.5},{10,7,9,12,10,11},{2,0,8,6,5,11},{3,5,8.5,5,7,10.5},{6,0,4,9,4,7},{6.5,4,4.5,8.5,6,6.5}};
            case VASE -> new double[][]{{6,0,6,10,1,10},{5,1,5,11,5,11},{6.5,5,6.5,9.5,7,9.5},{6,7,6,10,8,10},{4.5,8,5,11.75,15,11}};
            case FEED_SACK -> new double[][]{{3,0,3,13,6,13},{4,1,2,12,6,14},{2,1,4,14,6,12},{3.5,6,3.5,12.5,7,12.5},{4.5,7,4.5,11.5,8,11.5},{6,8,6,10,9,10},{5.25,9,5.25,10.75,11,10.75}};
            case FILE_TRAY -> new double[][]{{1,0,2,15,1,14},{1,1,7,2,5,14},{1,1,2,2,3,7},{14,1,7,15,5,14},{14,1,2,15,3,7},{2,1,13,14,5,14},{2,1,2,14,3.75,13}};
            case TOWELS -> new double[][]{{2,0,2,14,2,13},{3,2,3,14,4,13},{2,4,2.5,13,6,12.5},{4,6,4,10,7,10}};
            case COAT -> new double[][]{{4,2,13,12,11,16},{3,3,12.5,5,10,15},{11,3,12.5,13,10,15},{5,11,13.5,11,12,16},{6,12,13.25,10,13.5,15.5},{7,12.5,13.5,9,15,16}};
            case CRATE -> new double[][]{{1,0,1,15,9,15},{3,9,6,10,10,12},{9.5,9,3,13.5,13,7},{11,9,9,13,12,11}};
            case ROPE_COIL -> new double[][]{{5,0,3,11,3,6},{5,0,10,11,3,13},{2,0,6,5,3,10},{11,0,6,14,3,10},{3.5,0,4.5,5.5,3,6.5},{10.5,0,4.5,12.5,3,6.5},{3.5,0,9.5,5.5,3,11.5},{10.5,0,9.5,12.5,3,11.5},{11.5,0,3,14,1,4}};
            case CROCK -> new double[][]{{4,0,4,12,8,12},{4.5,8,4.5,11.5,10,11.5},{3,10,3,13,11,13},{7,11,7,9,12,9},{3,5,7,4,7,9},{12,5,7,13,7,9}};
            case TABLE_LAMP -> new double[][]{{4,0,4,12,1,12},{7,1,7,9,8,9},{6,3,6,10,5,10},{3,8,3,13,12,13},{4,12,4,12,15,12}};
            case CLOCK -> new double[][]{{3,6,13,13,10,16},{4,4,13,12,12,16},{6,3,13,10,13,16},{7.5,13,15,8.5,14,16},{4.25,7.5,12,9.25,10.5,13}};
            case TOYS -> new double[][]{{6,2,5,9,6,8.5},{9,2,5,14,4,8.5},{6.25,0,4.25,13.5,3,9},{10,4,5.25,13,7,8.25},{2,0,6,5,3,9},{2.5,3,6,5.5,6,9},{2,1,2,6,3,6},{3,0,3,5,4,5}};
            case DISH_RACK -> new double[][]{{1,0,1,15,1,15},{1,1,1,2,5,15},{14,1,1,15,5,15},{3,1,5.5,11.5,8,12.25},{9.5,1,2,13.5,4,5}};
            case FRAME -> new double[][]{{2,3,14,14,12,16},{4,12,15,12,13,16},{6,13,15,10,14,16}};
            case INK_PAPERS -> new double[][]{{2,0,1,10,.25,11},{5.5,0,2,14.5,.5,12},{1,0,11,4,2.5,14},{1.5,2.5,11.5,3.5,3.5,13.5}};
            case MEDICAL_TRAY -> new double[][]{{1,0,2,15,1,14},{7,1,3,14,1.5,13},{2.5,1,9.5,6.5,5,12.5},{3.5,5,10,5.5,6,12},{2,1,3,7,4,8}};
            case DUSTPAN -> new double[][]{{1,0,7,9,1.5,13},{8,0,8,9,2,12},{9,1,9.5,15,1.75,10.5},{1,0,4,10,2,6},{10,1,4.5,15,2,5.5}};
            case HYMNALS -> new double[][]{{3,0,4,13,1.5,11},{4,1.5,4.5,14,3,11.5},{3,3,3.5,13,4.3,11.5},{10,.25,3.75,12,2.5,4.5}};
        };
        int turns=switch(s.getValue(FACING)){case EAST->1;case SOUTH->2;case WEST->3;default->0;};
        VoxelShape shape=Shapes.empty();
        for(var box:boxes){double x0=box[0],z0=box[2],x1=box[3],z1=box[5];
            for(int i=0;i<turns;i++){double a=16-z1,b=16-z0;z0=x0;z1=x1;x0=a;x1=b;}
            shape=Shapes.or(shape,Block.box(x0,box[1],z0,x1,box[4],z1));
        }
        return shape.optimize();
    }
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
}
