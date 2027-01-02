package io.github.knaitoe.theoldesthouse.labyrinth;
import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;
/** Collision belongs to the fitting's actual native shape; lighting never depends on a HUD effect. */
public final class UncannyPropBlock extends BaseEntityBlock {
    public static final MapCodec<UncannyPropBlock> CODEC=simpleCodec(UncannyPropBlock::new);
    public enum Kind implements StringRepresentable {
        PAINTED_BOARD,PAPER,RECEIPT,CLIPBOARD,LEDGER,SCRAWL,MONITOR,CAMERA,SIGNAL,SIGN,FLOODLIGHT,BUZZER,FALSE_DOOR,FLESH,REGISTER,PIE_CASE,PLATE,CLEAVER,BOX,STOPLIGHT,PULL_CHAIN,COURTYARD_PENDULUM,SUN_BOARD;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,3);
    public UncannyPropBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.PAPER).setValue(FACING,Direction.SOUTH).setValue(STAGE,0));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    /** 0.4.854: it turns with the hall it stands in (LabyrinthDoors.lay); it had kept looking where it did behind every door that looks another way. */
    @Override protected BlockState rotate(BlockState s,net.minecraft.world.level.block.Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,FACING,STAGE);}
    @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.ENTITYBLOCK_ANIMATED;}
    @Override public SoundType getSoundType(BlockState s,LevelReader l,BlockPos at,net.minecraft.world.entity.Entity entity){return s.getValue(KIND)==Kind.FLESH?UncannyFleshBlock.SOUNDS:super.getSoundType(s,l,at,entity);}
    public static int light(BlockState s){return switch(s.getValue(KIND)){case FLOODLIGHT->s.getValue(STAGE)==0?15:0;case SIGNAL,STOPLIGHT->10;case MONITOR->3;default->0;};}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){var kept=SHAPES_0767.get(s);if(kept==null){kept=shapeBuilt0767(s);SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private VoxelShape shapeBuilt0767(BlockState s){
        return switch(s.getValue(KIND)){
            case FLESH->Shapes.block();
            case FALSE_DOOR->FoyerDoorGeometry.shape(s);
            case PAINTED_BOARD,SUN_BOARD->s.getValue(FACING).getAxis()==Direction.Axis.Z?box(0,0,6,16,16,10):box(6,0,0,10,16,16);
            case REGISTER,MONITOR->box(1,0,2,15,13,14);
            case PIE_CASE->box(0,0,0,16,15,16);
            case BOX->box(2,0,2,14,9,14);
            case PLATE->box(2,0,2,14,4,14);
            case PULL_CHAIN->box(5,1,6,11,16,10);
            case COURTYARD_PENDULUM->box(0,0,6,16,16,10);
            case PAPER,RECEIPT,CLIPBOARD,LEDGER,CLEAVER->box(1,0,2,15,1,14);
            // 0.4.827: as they are drawn, against the wall behind them, and the camera on its stem.
            case SCRAWL->turned(s.getValue(FACING),2,3,0,14,15,1);
            case BUZZER->turned(s.getValue(FACING),3,3,0,13,14,4);
            case CAMERA->Shapes.or(turned(s.getValue(FACING),4,8,6,12,13,14),turned(s.getValue(FACING),7,13,8,9,16,10));
            default->box(2,3,6,14,15,10);
        };
    }
    /** A box as the renderer draws it, its front to the south, turned to the way the piece faces. */
    private static VoxelShape turned(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){
        return switch(f){case NORTH->box(16-x1,y0,16-z1,16-x0,y1,16-z0);case EAST->box(z0,y0,16-x1,z1,y1,16-x0);case WEST->box(16-z1,y0,x0,16-z0,y1,x1);default->box(x0,y0,z0,x1,y1,z1);};
    }
    @Override public BlockEntity newBlockEntity(BlockPos at,BlockState s){return new Fitting(at,s);}
    @Override protected void onRemove(BlockState old,Level l,BlockPos at,BlockState next,boolean moved){
        if(old.getValue(KIND)==Kind.PLATE&&(!next.is(this)||next.getValue(KIND)!=Kind.PLATE)&&l.getBlockEntity(at) instanceof Fitting f&&!f.meal.isEmpty()&&!l.isClientSide){var meal=f.meal;f.meal=net.minecraft.world.item.ItemStack.EMPTY;Block.popResource(l,at,meal);}
        super.onRemove(old,l,at,next,moved);
    }
    public static BlockState of(Kind kind,Direction face){return UncannyRegistry.PROP.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,face);}
    public static final class Fitting extends BlockEntity {
        public final FoyerMotion.Swing swing=new FoyerMotion.Swing();
        public net.minecraft.world.item.ItemStack meal=net.minecraft.world.item.ItemStack.EMPTY;
        public Fitting(BlockPos at,BlockState s){super(UncannyRegistry.FITTING.get(),at,s);}
        @Override protected void saveAdditional(net.minecraft.nbt.CompoundTag t,net.minecraft.core.HolderLookup.Provider r){super.saveAdditional(t,r);if(getBlockState().getValue(KIND)==Kind.COURTYARD_PENDULUM)t.put("CourtyardMotion131",swing.save());if(!meal.isEmpty())t.put("ServedMeal131",meal.save(r));}
        @Override protected void loadAdditional(net.minecraft.nbt.CompoundTag t,net.minecraft.core.HolderLookup.Provider r){super.loadAdditional(t,r);if(t.contains("CourtyardMotion131"))swing.load(t.getCompound("CourtyardMotion131"));meal=net.minecraft.world.item.ItemStack.parseOptional(r,t.getCompound("ServedMeal131"));}
        // 0.4.767: never an empty tag. A client ignores an empty update, and an emptied plate saves as nothing at all, so the
        // meal went on being drawn on the plate after the reader had taken it up.
        @Override public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider r){var t=saveWithoutMetadata(r);if(t.isEmpty())t.putBoolean("Empty",true);return t;}
        @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket(){return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);}
        public void syncMotion(){setChanged();if(level instanceof ServerLevel)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),Block.UPDATE_CLIENTS);}
    }
}
