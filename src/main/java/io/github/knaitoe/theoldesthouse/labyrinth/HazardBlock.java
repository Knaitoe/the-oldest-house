package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Vanilla-scale pixels and collision for the appended gray hazards. */
public final class HazardBlock extends Block implements EntityBlock {
    public static final MapCodec<HazardBlock> CODEC=simpleCodec(HazardBlock::new);
    public enum Kind implements StringRepresentable {
        LOCKER_WALL,FROSTED_CRATE,COMPRESSOR,HEAT_LAMP,HOOK,SHIP_PLATE,RAIL,SCULK_BOARDS,MAZE_PANEL,MIRROR_GLASS,NET,PARLOUR_WALL,NARROW_ARCH,SKIRT_GAP,NUMBER_FOUR,SCONCE,CISTERN_TILE,PIT_STONE,PRESSURE_PANEL,DRIFT_TILE,PARLOR_CEILING,PARLOR_FLOOR;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,1);
    public HazardBlock(Properties properties){super(properties);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.LOCKER_WALL).setValue(STAGE,0));}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,STAGE);}
    /** 0.4.854: the four beside a landing's door hangs on the east side of its cell; in stage 1 it hangs on the north side, where that wall is once the landing is laid behind a door that looks south. Nothing else here has a side it hangs on. */
    @Override protected BlockState rotate(BlockState s,net.minecraft.world.level.block.Rotation r){return s.getValue(KIND)==Kind.NUMBER_FOUR&&s.getValue(STAGE)==0&&r.rotate(Direction.EAST)==Direction.NORTH?s.setValue(STAGE,1):s;}
    public static BlockState of(Kind k){return HazardRegistry.PIECE.get().defaultBlockState().setValue(KIND,k);}
    public static boolean is(BlockState s,Kind k){return s.is(HazardRegistry.PIECE.get())&&s.getValue(KIND)==k;}
    /**
     * 0.4.592 (the owner: "reflection isn't rendered properly in reflection room"): the mirror hall's wall is one true plane mirror
     * ({@code client.MirrorHallGlass}), hung from its first block: the wall's lowest block at its entrance end, in stage 1, which
     * looks like every other block of the wall and carries the glass. No other hazard piece has anything to carry.
     */
    public static BlockState mirrorAnchor(){return of(Kind.MIRROR_GLASS).setValue(STAGE,1);}
    public static boolean mirrorAnchor(BlockState s){return is(s,Kind.MIRROR_GLASS)&&s.getValue(STAGE)==1;}
    @Override public @javax.annotation.Nullable BlockEntity newBlockEntity(BlockPos p,BlockState s){return mirrorAnchor(s)?new MirrorWall(p,s):null;}
    /** The mirror wall's place, for its renderer. */
    public static final class MirrorWall extends BlockEntity {
        public MirrorWall(BlockPos p,BlockState s){super(HazardRegistry.MIRROR_WALL.get(),p,s);}
    }
    /** 0.4.840: wood and metal are heard for what they are; every piece had sounded like stone. */
    @Override public SoundType getSoundType(BlockState s,LevelReader l,BlockPos at,@javax.annotation.Nullable Entity e){return switch(s.getValue(KIND)){
        case FROSTED_CRATE,SCULK_BOARDS,PARLOUR_WALL,NARROW_ARCH,SKIRT_GAP,PARLOR_FLOOR->SoundType.WOOD;
        case LOCKER_WALL,COMPRESSOR,HOOK,SHIP_PLATE,RAIL->SoundType.METAL;
        case MIRROR_GLASS->SoundType.GLASS;
        case NET->SoundType.WOOL;
        default->super.getSoundType(s,l,at,e);};}
    public static int light(BlockState s){return s.getValue(STAGE)==0&&(s.getValue(KIND)==Kind.HEAT_LAMP||s.getValue(KIND)==Kind.SCONCE)?14:0;}
    @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){var kept=SHAPES_0767.get(s);if(kept==null){kept=shapeBuilt0767(s);SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private VoxelShape shapeBuilt0767(BlockState s){return switch(s.getValue(KIND)){
        case RAIL->Shapes.or(box(6.5,0,1,9.5,13,4),box(6.5,0,12,9.5,13,15),box(6,13,0,10,16,16),box(7,6,4,9,8,12));
        case HOOK->Shapes.or(box(7,8,7,9,16,9),box(7,5,7,13,8,9),box(11,8,7,13,11,9));
        case NUMBER_FOUR->s.getValue(STAGE)==0?box(14,0,0,16,16,16):box(0,0,0,16,16,2);
        case NET,SCULK_BOARDS->box(0,14,0,16,16,16);
        case NARROW_ARCH->s.getValue(STAGE)==0?Shapes.or(box(0,0,0,3,16,16),box(13,0,0,16,16,16),box(3,15,0,13,16,16)):Shapes.or(box(0,0,0,4,16,16),box(12,0,0,16,16,16),box(4,12,0,12,16,16));
        case SKIRT_GAP->Shapes.or(box(0,0,0,5,16,16),box(11,0,0,16,16,16),box(5,10,0,11,16,16));
        default->Shapes.block();};}
    @Override public VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return getShape(s,l,p,c);}
}
