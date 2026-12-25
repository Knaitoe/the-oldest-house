package io.github.knaitoe.theoldesthouse.labyrinth;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;
/** Native collision and bounded model data, without display-entity swarms. */
public final class LiteraryPropBlock extends BaseEntityBlock {
    public static final MapCodec<LiteraryPropBlock> CODEC=simpleCodec(LiteraryPropBlock::new);
    public enum Kind implements StringRepresentable {CLOCK,COFFIN,FAN,MINIATURE,CAMERA,TRIPOD,LIGHT_STAND,TAPE_X,JAR,BELONGINGS,CYLINDER,PHOTO,TRUNK_MARK,ELK_HIDE,TELEVISION,RECEIVER,PAGE,LEDGER,
        // 0.4.50: the elk vignette's dead, drawn by the block entity renderer, and its small evidence.
        CARCASS,GUEST_BODY,CREW_BODY,STAIN,LIFE_RING,HARD_HAT;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}}
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final DirectionProperty FACING=HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,3);
    /** What a camera is drawn as (tools/draw_rock_cameras.py): on its tripod, strapped to the trunk behind it, and the strap's far side. 0 is the box of older worlds. */
    public static final int CAMCORDER=1,STRAPPED=2,STRAP=3;
    public static BlockState camera(int stage,Direction facing){return LiteraryRegistry.PROP.get().defaultBlockState().setValue(KIND,Kind.CAMERA).setValue(FACING,facing).setValue(STAGE,stage);}
    public LiteraryPropBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.CLOCK).setValue(STAGE,0));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE);}
    @Override protected RenderShape getRenderShape(BlockState s){return s.getValue(KIND)==Kind.LEDGER?RenderShape.ENTITYBLOCK_ANIMATED:RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new LiteraryModelBlockEntity(p,s);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){var kept=SHAPES_0767.get(s);if(kept==null){kept=shapeBuilt0767(s);SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private VoxelShape shapeBuilt0767(BlockState s){return switch(s.getValue(KIND)){
        case CLOCK->Block.box(2,0,2,14,30,14);case COFFIN,ELK_HIDE->Block.box(1,0,0,15,9,16);
        case FAN->Shapes.or(Block.box(5,9.52,5,11,13.52,11),Block.box(6,13.52,6,10,16,10));case MINIATURE->Block.box(0,0,0,16,7,16);
        case CAMERA->{var f=s.getValue(FACING);yield switch(s.getValue(STAGE)){
            case CAMCORDER->Shapes.or(Block.box(5,0,5,11,16,11),MarshBlock.turned(f,6,16,2,10,21,13),MarshBlock.turned(f,10,16,6,15,21,7));
            case STRAPPED->Shapes.or(MarshBlock.turned(f,5,3,11,11,13,16),MarshBlock.turned(f,0,7,15.75,16,9,16));
            case STRAP->MarshBlock.turned(f,0,7,15.75,16,9,16);
            default->Block.box(5,0,5,11,23,11);};}
        case TRIPOD,LIGHT_STAND->Block.box(5,0,5,11,23,11);
        case TAPE_X,PAGE->Block.box(0,0,0,16,1,16);case LEDGER->s.getValue(STAGE)==3?Block.box(2,0,2,14,3.1,14):Block.box(2,0,3,14,2,13);case STAIN,LIFE_RING->Shapes.empty();case CARCASS->Block.box(0,0,0,16,13,16);case GUEST_BODY,CREW_BODY->s.getValue(STAGE)==2?Block.box(2,0,2,14,15,14):Block.box(0,0,0,16,5,16);case HARD_HAT->Block.box(3,0,3,13,5,13);case PHOTO->s.getValue(STAGE)==1||s.getValue(STAGE)==2?MarshBlock.turned(s.getValue(FACING),0,1,14,16,15,16):MarshBlock.turned(s.getValue(FACING),1,0,13,15,16,16);case TRUNK_MARK->Shapes.block();
        case JAR->Block.box(4,0,4,12,11.5,12);case CYLINDER->Block.box(5,0,5,11,9,11);case BELONGINGS->Block.box(1,0,1,15,12,15);
        default->Block.box(1,0,1,15,16,15);};}
}
