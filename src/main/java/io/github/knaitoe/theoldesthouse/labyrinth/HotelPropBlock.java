package io.github.knaitoe.theoldesthouse.labyrinth;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;
/** Native furniture, with collision kept below its visible walking silhouette. */
public final class HotelPropBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<HotelPropBlock> CODEC=simpleCodec(HotelPropBlock::new);
    public enum Kind implements StringRepresentable {PIANO,TYPEWRITER,BOILER,GAUGE,MEAL,RECEPTION,HOSE_RACK,PHOTO,HEADSTONE,PATCH;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}}
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty PRESSURE=IntegerProperty.create("pressure",0,3);
    public HotelPropBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.PIANO).setValue(PRESSURE,0));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos pos,BlockState state){return state.getValue(KIND)==Kind.PHOTO?new HotelPhotoBlockEntity(pos,state):null;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,PRESSURE);}
    private static VoxelShape north(Kind kind){return switch(kind){
        case PIANO->Shapes.or(Block.box(0,0,8,30,28,17),Block.box(0,28,7,30,29,17),Block.box(0,12,-3,30,14,8),Block.box(0,14,-3,30,17,10),Block.box(8,17,5,22,25,9),Block.box(0,0,-3,4,12,1),Block.box(26,0,-3,30,12,1));
        case TYPEWRITER->Shapes.or(Block.box(4,1,2,12,2,3),Block.box(2,0,3,14,3,5),Block.box(2,0,5,14,4,7),Block.box(2,0,7,14,5,8),Block.box(2,0,8,14,8,14),Block.box(1,8,11,15,12,14),Block.box(4,9,10.6,12,16,11));
        case MEAL->Shapes.or(Block.box(1,0,2,15,2,14),Block.box(2,2,10,4,5,12),Block.box(2,2,4,5,3,8),Block.box(7.5,2,10.5,12.5,5.5,13));
        case BOILER->Shapes.or(Block.box(1,0,1,15,3,15),Block.box(1,3,1,15,28,15),Block.box(4,5,0,12,14,1),Block.box(5,21,0,11,27,1),Block.box(0,4,6,1,24,10),Block.box(5,28,5,11,32,11));
        case GAUGE->Shapes.or(Block.box(2,2,13,14,14,16),Block.box(7,0,14,9,2,16));case PHOTO->Block.box(0,0,12.8,32,32,16);
        case HOSE_RACK->Block.box(0,0,10,16,16,16);case PATCH->Shapes.block();case HEADSTONE->Shapes.or(Block.box(1,0,4,15,2,12),Block.box(3,2,6,13,16,10));
        case RECEPTION->Shapes.or(Block.box(0,0,3,16,14,16),Block.box(0,14,0,16,16,16),Block.box(10,16,4,14,20,8),Block.box(2,16,5,8,18,13));
        };}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){var kept=SHAPES_0767.get(s);if(kept==null){kept=shapeBuilt0767(s);SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private VoxelShape shapeBuilt0767(BlockState s){var shape=north(s.getValue(KIND));int turns=(s.getValue(FACING).get2DDataValue()+2)%4;var out=new VoxelShape[]{Shapes.empty()};shape.forAllBoxes((x0,y0,z0,x1,y1,z1)->{for(int i=0;i<turns;i++){double nx0=1-z1,nx1=1-z0;z0=x0;z1=x1;x0=nx0;x1=nx1;}out[0]=Shapes.or(out[0],Shapes.box(x0,y0,z0,x1,y1,z1));});return out[0];}
    /** Rotate a real native hit back to the mesh's authored north orientation. */
    public static net.minecraft.world.phys.Vec3 localHit(BlockState s,net.minecraft.world.phys.Vec3 hit){int turns=(4-(s.getValue(FACING).get2DDataValue()+2)%4)%4;for(int i=0;i<turns;i++)hit=new net.minecraft.world.phys.Vec3(1-hit.z,hit.y,hit.x);return hit;}
}
