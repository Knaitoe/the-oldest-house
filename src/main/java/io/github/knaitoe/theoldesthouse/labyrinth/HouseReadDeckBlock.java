package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

/**
 * 0.4.842 (docs/QUIET_ROOMS_0_4_842.md): what stands and hangs in the boat shelter on the lake, drawn by tools/draw_read_deck.py. The long table and the
 * benches go on from block to block; a name with _LEFT is the left end for whoever stands before the piece. A piece looks toward FACING: away from the
 * wall or the post it is on. PAIL stands under a leak in the roof, CANDLE is lit, BENCH_… is sat on.
 */
public final class HouseReadDeckBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<HouseReadDeckBlock> CODEC=simpleCodec(HouseReadDeckBlock::new);
    public enum Kind implements StringRepresentable {
        TABLE_LEFT,TABLE,TABLE_RIGHT,BENCH_LEFT,BENCH,BENCH_RIGHT,LIFE_RING,VESTS,NOTICES,OARS_LOW,OARS_HIGH,RODS_LOW,RODS_HIGH,ROPE,ICE_CHEST,PAIL,BARREL,CRATE,CANDLE;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    /** How high a bench's seat is. */
    public static final double SEAT=8/16.;
    public HouseReadDeckBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.BENCH).setValue(FACING,Direction.NORTH));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,FACING);}
    public static BlockState of(Kind kind,Direction facing){return HouseReadRegistry.DECK.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
    public static boolean is(BlockState s,Kind kind){return s.is(HouseReadRegistry.DECK.get())&&s.getValue(KIND)==kind;}
    public static boolean seat(BlockState s){return is(s,Kind.BENCH_LEFT)||is(s,Kind.BENCH)||is(s,Kind.BENCH_RIGHT);}
    /** What stands on the deck, benches and tables and whatever else is in the way there. */
    public static boolean standing(BlockState s){return s.is(HouseReadRegistry.DECK.get())&&!onWall(s)&&s.getValue(KIND)!=Kind.CANDLE;}
    /** What hangs on the wall or the post behind it, or leans there. */
    public static boolean onWall(BlockState s){return switch(s.getValue(KIND)){case LIFE_RING,VESTS,NOTICES,OARS_LOW,OARS_HIGH,RODS_LOW,RODS_HIGH->true;default->false;};}
    public static int light(BlockState s){return s.getValue(KIND)==Kind.CANDLE?8:0;}
    private static final Map<BlockState,VoxelShape> SHAPES=new ConcurrentHashMap<>();
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){
        var known=SHAPES.get(s);if(known==null){known=LakeLandingBlock.turned(shape(s.getValue(KIND)),s.getValue(FACING));SHAPES.put(s,known);}return known;
    }
    /** What hangs or leans on a wall, and a candle, stop nobody. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){return onWall(s)||s.getValue(KIND)==Kind.CANDLE?Shapes.empty():getShape(s,l,at,c);}
    private static VoxelShape shape(Kind k){return switch(k){
        case TABLE_LEFT->Shapes.or(Block.box(0,11,0,16,13,16),Block.box(10,0,1,13,11,15),Block.box(0,9,7,10,11,9));
        case TABLE->Shapes.or(Block.box(0,11,0,16,13,16),Block.box(0,9,7,16,11,9));
        case TABLE_RIGHT->Shapes.or(Block.box(0,11,0,16,13,16),Block.box(3,0,1,6,11,15),Block.box(6,9,7,16,11,9));
        case BENCH_LEFT->Shapes.or(Block.box(0,6,3,16,8,13),Block.box(10,0,4,13,6,12));
        case BENCH->Block.box(0,6,3,16,8,13);
        case BENCH_RIGHT->Shapes.or(Block.box(0,6,3,16,8,13),Block.box(3,0,4,6,6,12));
        case LIFE_RING->Block.box(1,1,13,15,15,16);
        case VESTS->Block.box(1,1,11,15,16,16);
        case NOTICES->Block.box(0,1,14,16,15,16);
        case OARS_LOW->Block.box(3,0,11,13,16,15);
        case OARS_HIGH->Block.box(2,0,13,14,13,16);
        case RODS_LOW->Block.box(2,0,11,14,16,16);
        case RODS_HIGH->Block.box(2,0,12,14,14,16);
        case ROPE->Block.box(3,0,3,13,4,13);
        case ICE_CHEST->Shapes.or(Block.box(1,0,3,15,9,11),Block.box(1,9,10,15,15,14));
        case PAIL->Block.box(4,0,4,12,9,12);
        case BARREL->Block.box(2,0,2,14,15,14);
        case CRATE->Block.box(1,0,2,15,9,14);
        // On the top of a table, three pixels down into its own cell.
        case CANDLE->Block.box(6,-3,6,10,3,10);
    };}
}
