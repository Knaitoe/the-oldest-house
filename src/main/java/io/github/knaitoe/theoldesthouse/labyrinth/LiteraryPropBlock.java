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
    /** 0.4.854: it turns with the hall it stands in (LabyrinthDoors.lay); it had kept looking where it did behind every door that looks another way. */
    @Override protected BlockState rotate(BlockState s,net.minecraft.world.level.block.Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE);}
    @Override protected RenderShape getRenderShape(BlockState s){return s.getValue(KIND)==Kind.LEDGER?RenderShape.ENTITYBLOCK_ANIMATED:RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new LiteraryModelBlockEntity(p,s);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){var kept=SHAPES_0767.get(s);if(kept==null){kept=shapeBuilt0767(s);SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private VoxelShape shapeBuilt0767(BlockState s){var f=s.getValue(FACING);int stage=s.getValue(STAGE);return switch(s.getValue(KIND)){
        case CLOCK->Shapes.or(Block.box(2,0,2,14,2,14),Block.box(3,2,3,13,7,13),Block.box(4,7,4,12,19,12),Block.box(2,19,2,14,29,14),Block.box(4,29,4,12,30,12));
        case COFFIN->stage==0
            ?of(f,new double[]{3,0,1,13,6,5}, new double[]{4,0,5,12,6,9}, new double[]{5,0,9,11,6,15},
                new double[]{4,6,9,12,7,16}, new double[]{6,7,10,10,8,14})
            :of(f,new double[]{3,0,1,13,6,5}, new double[]{4,0,5,12,6,9}, new double[]{5,0,9,11,6,15},
                new double[]{2,6,0,14,8,5}, new double[]{3,6,5,13,8,9}, new double[]{4,6,9,12,8,16});
        case ELK_HIDE->Block.box(1,0,0,15,9,16);
        case FAN->Shapes.or(Block.box(6,6,6,10,7,10),Block.box(5,7,5,11,13.52,11),Block.box(6,13.52,6,10,16,10));
        case MINIATURE->Shapes.or(Block.box(0,0,0,16,4,16),Block.box(2,4,2,14,5,14));
        case CAMERA->switch(stage){
            case CAMCORDER->Shapes.or(Block.box(5,0,5,11,16,11),MarshBlock.turned(f,6,16,2,10,21,13),MarshBlock.turned(f,10,16,6,15,21,7));
            case STRAPPED->Shapes.or(MarshBlock.turned(f,5,3,11,11,13,16),MarshBlock.turned(f,0,7,15.75,16,9,16));
            case STRAP->MarshBlock.turned(f,0,7,15.75,16,9,16);
            default->of(f,new double[]{4,0,4,12,3,12},
                new double[]{5,3,1,11,11,12});};
        case TRIPOD->of(f,new double[]{5,0,3,11,16,9},
                new double[]{3,16,1,11,23,11});
        case LIGHT_STAND->of(f,new double[]{6,0,6,10,19,10},
                new double[]{3,19,5,13,29,13},
                new double[]{2,19,1,14,31,5});
        case TAPE_X->Block.box(2,0,2,14,1,14);
        case PAGE->of(f,new double[]{3,0,2,13,1,14});
        case LEDGER->stage==3?Block.box(2,0,2,14,3.1,14):Block.box(2,0,2,14,4,14);
        case STAIN,LIFE_RING->Shapes.empty();
        case CARCASS->Block.box(0,0,0,16,13,16);
        case GUEST_BODY,CREW_BODY->stage==2?Block.box(2,0,2,14,15,14):Block.box(0,0,0,16,5,16);
        case HARD_HAT->stage==1||stage==2?of(f,new double[]{4,0,3,12,4,13}):of(f,new double[]{4,0,3,12,4,13},
                new double[]{7,4,6,9,5,12});
        case PHOTO->stage==1||stage==2?MarshBlock.turned(f,0,1,14,16,15,16):of(f,new double[]{0,0,14,16,16,16});
        case TRUNK_MARK->Shapes.block();
        case JAR->Block.box(4,0,4,12,11,12);
        case CYLINDER->Shapes.or(Block.box(4,0,4,12,6,12),Block.box(5,6,5,11,11,11));
        case BELONGINGS->switch(stage){
            case 1->of(f,new double[]{1,0,2,15,5,13},
                new double[]{3,5,4,12,7,12},
                new double[]{5,7,5,10,10,10});
            case 2->of(f,new double[]{1,0,2,15,5,13},
                new double[]{3,5,4,12,7,12},
                new double[]{5,7,4,10,9,11});
            default->of(f,new double[]{1,0,2,15,5,13},
                new double[]{3,5,4,12,7,12},
                new double[]{4,7,5,11,9,10});};
        case TELEVISION->of(f,new double[]{1,0,3.5,15,11,15},
                new double[]{6,11,7,10,12,10});
        case RECEIVER->of(f,new double[]{2,0,3,14,5,13},
                new double[]{3,5,6,13,7,10});};}
    /** Boxes of a piece as it looks NORTH, turned the way it faces. */
    private static VoxelShape of(Direction f,double[]... boxes){var out=Shapes.empty();for(var b:boxes)out=Shapes.or(out,MarshBlock.turned(f,b[0],b[1],b[2],b[3],b[4],b[5]));return out.optimize();}
    /** The film lamp's head is wide and hangs at the height of a face, and the fan's glass hangs into the way of whoever crosses the table under it crouched (Feet Up): a body meets the stand and the housing. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return switch(s.getValue(KIND)){case LIGHT_STAND->STAND;case FAN->HOUSING;default->super.getCollisionShape(s,l,p,c);};}
    private static final VoxelShape STAND=Block.box(5,0,5,11,23,11),HOUSING=Shapes.or(Block.box(5,9.52,5,11,13.52,11),Block.box(6,13.52,6,10,16,10));
}
