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
 * 0.4.842 (docs/QUIET_ROOMS_0_4_842.md): what stands and hangs in the quiet bathroom besides its porcelain, drawn by tools/draw_read_bath.py.
 * <ul>
 * <li>ROD_DRAWN, ROD: the shower's rail, bent at one end to the wall behind the tub, with the curtain pushed together at that end; CURTAIN and CURTAIN_HEM
 * are the rest of the curtain below, its hem inside the tub. RISER and SHOWER: the pipe on the wall at the tub's head.</li>
 * <li>PRESS_LOW, PRESS_HIGH: the linen press. ROBE_LOW, ROBE_HIGH: a robe on its hook. SHELF, PAPER_ROLL: on a wall.</li>
 * <li>HAMPER, TOWEL_STOOL, SCALE, FERN, BASKET: on the floor.</li>
 * <li>RUG_…: one rag rug, three squares by two, named as they lie on a map.</li>
 * </ul>
 * A piece looks toward FACING: away from the wall it is on, out of the tub for the rail and its curtain.
 */
public final class HouseReadBathBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<HouseReadBathBlock> CODEC=simpleCodec(HouseReadBathBlock::new);
    public enum Kind implements StringRepresentable {
        ROD_DRAWN,ROD,CURTAIN,CURTAIN_HEM,RISER,SHOWER,PRESS_LOW,PRESS_HIGH,HAMPER,TOWEL_STOOL,SCALE,ROBE_LOW,ROBE_HIGH,FERN,SHELF,PAPER_ROLL,BASKET,
        RUG_NW,RUG_N,RUG_NE,RUG_SW,RUG_S,RUG_SE;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public HouseReadBathBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.HAMPER).setValue(FACING,Direction.NORTH));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,FACING);}
    public static BlockState of(Kind kind,Direction facing){return HouseReadRegistry.BATH.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
    public static boolean is(BlockState s,Kind kind){return s.is(HouseReadRegistry.BATH.get())&&s.getValue(KIND)==kind;}
    /** What hangs on the wall behind it. */
    public static boolean onWall(BlockState s){return switch(s.getValue(KIND)){case RISER,SHOWER,ROBE_LOW,ROBE_HIGH,SHELF,PAPER_ROLL->true;default->false;};}
    /** What its neighbors carry: the rail between two walls, and the curtain on it. */
    public static boolean hung(BlockState s){return switch(s.getValue(KIND)){case ROD_DRAWN,ROD,CURTAIN,CURTAIN_HEM->true;default->false;};}
    private static final Map<BlockState,VoxelShape> SHAPES=new ConcurrentHashMap<>();
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){
        var known=SHAPES.get(s);if(known==null){known=LakeLandingBlock.turned(shape(s.getValue(KIND)),s.getValue(FACING));SHAPES.put(s,known);}return known;
    }
    /** Cloth, what hangs on a wall and what lies flat stop nobody. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){
        return switch(s.getValue(KIND)){case PRESS_LOW,PRESS_HIGH,HAMPER,TOWEL_STOOL,SCALE,BASKET->getShape(s,l,at,c);case FERN->Block.box(4,0,4,12,16,12);default->Shapes.empty();};
    }
    private static VoxelShape shape(Kind k){return switch(k){
        case ROD_DRAWN->Shapes.or(Block.box(1,10,2,16,12,4),Block.box(1,10,4,3,12,16),Block.box(1,0,2,10,10,5),Block.box(2,12,3,4,16,5),Block.box(0,9,15,4,13,16));
        case ROD->Shapes.or(Block.box(0,10,2,16,12,4),Block.box(15,9,1,16,13,5));
        case CURTAIN,CURTAIN_HEM->Block.box(1,0,2,10,16,5);
        case RISER->Block.box(5,0,12,11,16,16);
        case SHOWER->Shapes.or(Block.box(7,0,14,9,13,16),Block.box(6,9,6,10,13,14));
        case PRESS_LOW->Block.box(0,0,3,16,16,16);
        case PRESS_HIGH->Block.box(0,0,3,16,15,16);
        case HAMPER->Block.box(3,0,3,13,14,13);
        case TOWEL_STOOL->Block.box(2,0,2,14,15,14);
        case SCALE->Block.box(2,0,2,14,2,14);
        case ROBE_LOW->Block.box(3,3,11,13,16,16);
        case ROBE_HIGH->Block.box(3,0,11,13,14,16);
        case FERN->Shapes.or(Block.box(4,0,4,12,11,12),Block.box(1,9,1,15,16,15));
        case SHELF->Block.box(0,3,10,16,13,16);
        case PAPER_ROLL->Block.box(4,5,11,12,11,16);
        case BASKET->Block.box(2,0,3,14,9,13);
        default->Block.box(0,0,0,16,1,16);
    };}
}
