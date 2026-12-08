package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

/**
 * 0.4.779, Tether (docs/TETHER_0_4_779.md): the station's hull and fittings, drawn by tools/draw_tether_art.py facing toward the room
 * and turned by {@link #FACING}. Two blocks share the kinds: the station's solid parts (TetherRegistry.STATION), which shut out light
 * and sight as walls do, and its fittings (TetherRegistry.FITTING), which are seen through or are small.
 * <ul>
 * <li>Solid: a hull plate; the module's inside wall, its deck and its ceiling, each a hull plate outside; an equipment rack set in the
 * wall; the bulkhead at the hull's far end; a hatch, shut, and its upper half.</li>
 * <li>Fittings: the viewport, seen through; the checklist on the wall; a handhold; a hatch standing open, its frame alone, passed
 * through; the handrail on its stanchion; the other clip on the rail; a ceiling lamp.</li>
 * </ul>
 */
public final class TetherBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<TetherBlock> CODEC=simpleCodec(TetherBlock::new);
    public enum Kind implements StringRepresentable {
        PLATE(true),PANEL(true),DECK(true),CEILING(true),RACK(true),BULKHEAD(true),HATCH(true),HATCH_TOP(true),
        /** 0.4.787: the bulkhead's row at the hull's height, with the warning stripes along its foot. */
        BULKHEAD_FOOT(true),
        VIEWPORT(false),CHECKLIST(false),HANDHOLD(false),HATCH_OPEN(false),RAIL(false),CLIP(false),LAMP(false);
        /** Whether it is one of the station's solid parts, which shut out light and sight. */
        public final boolean solid;
        Kind(boolean solid){this.solid=solid;}
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    /**
     * 0.4.787 (the owner: "the repeated textures for the walls in tether also look poor"): which piece of a plate two blocks by two
     * a solid part shows on its hull side, as that face is seen (the inside wall shows the matching piece of its own panel, mirrored,
     * since it is seen from the other side). {@link Piece#WHOLE} is a plate of one block, framed all round, as before.
     */
    public enum Piece implements StringRepresentable {
        WHOLE,LOWER_LEFT,LOWER_RIGHT,UPPER_LEFT,UPPER_RIGHT;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
        public static Piece of(boolean left,boolean upper){return upper?(left?UPPER_LEFT:UPPER_RIGHT):(left?LOWER_LEFT:LOWER_RIGHT);}
    }
    public static final EnumProperty<Piece> PIECE=EnumProperty.create("piece",Piece.class);
    public TetherBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.PLATE).setValue(PIECE,Piece.WHOLE));}
    public static BlockState of(Kind kind,Direction facing){return (kind.solid?TetherRegistry.STATION:TetherRegistry.FITTING).get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
    public static BlockState of(Kind kind,Direction facing,Piece piece){return of(kind,facing).setValue(PIECE,piece);}
    public static boolean is(BlockState s,Kind kind){return s.getBlock() instanceof TetherBlock&&s.getValue(KIND)==kind;}
    /** The ceiling lamps, and the rack's small lamps. */
    public static int light(BlockState s){return switch(s.getValue(KIND)){case LAMP->13;case RACK->3;default->0;};}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,PIECE);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
    static VoxelShape box(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){return WorkPrintBlock.box(f,x0,y0,z0,x1,y1,z1);}
    private static final java.util.Map<BlockState,VoxelShape> SHAPES=new java.util.concurrent.ConcurrentHashMap<>();
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return SHAPES.computeIfAbsent(s,TetherBlock::shape);}
    private static VoxelShape shape(BlockState s){
        var f=s.getValue(FACING);var k=s.getValue(KIND);
        if(k.solid)return Shapes.block();
        return switch(k){
            case VIEWPORT,HATCH_OPEN->Shapes.block();
            case CHECKLIST->box(f,2,2,15,14,15,16);
            case HANDHOLD->box(f,1,7,13,15,9,16);
            case RAIL->Shapes.or(box(f,0,9,7,16,11,9),box(f,7,0,7,9,9,9));
            case CLIP->Shapes.or(box(f,0,9,7,16,11,9),box(f,7,0,7,9,9,9),box(f,5,6,6,10,12,10));
            case LAMP->box(f,3,15,3,13,16,13);
            default->Shapes.block();
        };
    }
    /** Whether a body passes through: everything but the solid parts and the viewport's glass. A hatch standing open is passed through. */
    public static boolean passable(BlockState s){var k=s.getValue(KIND);return !k.solid&&k!=Kind.VIEWPORT;}
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return passable(s)?Shapes.empty():getShape(s,l,p,c);}
    @Override protected VoxelShape getOcclusionShape(BlockState s,BlockGetter l,BlockPos p){return s.getValue(KIND).solid?Shapes.block():Shapes.empty();}
    @Override protected InteractionResult useWithoutItem(BlockState s,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(level.isClientSide||!(player instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        return Tether.use(p,pos,s)||Starward.use(p,pos,s)?InteractionResult.CONSUME:InteractionResult.PASS;
    }
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
}
