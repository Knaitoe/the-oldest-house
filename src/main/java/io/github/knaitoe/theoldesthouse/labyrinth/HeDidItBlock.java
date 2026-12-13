package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

/**
 * He Did It (HeDidIt, docs/HE_DID_IT_0_4_819.md): the family house's things, drawn facing north by tools/draw_he_did_it.py. A thing
 * that stands against a wall faces away from it; a two-cell thing's first cell faces its second.
 * <ul>
 * <li>TABLE: the kitchen table, bare (0), a place laid (1), the cup knocked over and the milk across it (2).</li>
 * <li>FRIENDS_PLACE: his place at the table, bare (0), a full plate (1), half eaten (2), empty but for crumbs (3).</li>
 * <li>CHAIR: plain (0), Bea's with its cushion (1), his, with a crayon drawing taped to the back (2).</li>
 * <li>SINK: clean (0), dirty plates (1), the tap running (2), running with the plates in (3).</li>
 * <li>FRIDGE: its lower half (0), its upper half with Bea's drawing (1), the drawing with one figure scribbled out (2).</li>
 * <li>BATH: the tap end (0) and far end (1) empty; the same with the water running in (2, 3).</li>
 * <li>KID_BED: Bea's bed, its head (0) and foot (1).</li>
 * <li>WARDROBE: the lower (0) and upper (1) halves shut; open (2, 3).</li>
 * <li>HALL_TABLE: bare (0), with the parents' note (1), the note and a page from Bea's drawing pad (2, the account).</li>
 * <li>LAUNDRY: the basket full (0), tipped out across the floor (1).</li>
 * <li>SOFA: its left end (0), right end (1), the left end with the storybook under the cushion (2).</li>
 * <li>CHEST: the blanket chest in the cellar, shut (0), open with the blanket in it (1), open and empty (2).</li>
 * <li>LAMP: Bea's bedside lamp, lit (0) or out (1). BULB: the cellar's bare bulb, lit (0) or out (1).</li>
 * </ul>
 */
public final class HeDidItBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<HeDidItBlock> CODEC=simpleCodec(HeDidItBlock::new);
    public enum Kind implements StringRepresentable {
        TABLE,FRIENDS_PLACE,CHAIR,SINK,FRIDGE,BATH,KID_BED,WARDROBE,HALL_TABLE,LAUNDRY,SOFA,CHEST,LAMP,BULB;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,3);
    public HeDidItBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.TABLE).setValue(STAGE,0));}
    public static BlockState of(Kind kind,Direction facing){return of(kind,facing,0);}
    public static BlockState of(Kind kind,Direction facing,int stage){return HeDidItRegistry.FITTING.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing).setValue(STAGE,Math.max(0,Math.min(3,stage)));}
    public static boolean is(BlockState s){return s.is(HeDidItRegistry.FITTING.get());}
    public static boolean is(BlockState s,Kind kind){return is(s)&&s.getValue(KIND)==kind;}
    public static int stage(BlockState s){return is(s)?s.getValue(STAGE):-1;}
    /** Lit lamps and the bulb light their rooms. */
    static int light(BlockState s){var k=s.getValue(KIND);return (k==Kind.LAMP||k==Kind.BULB)&&s.getValue(STAGE)==0?11:0;}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE);}
    private static VoxelShape t(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){return MarshBlock.turned(f,x0,y0,z0,x1,y1,z1);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        var f=s.getValue(FACING);
        return switch(s.getValue(KIND)){
            case TABLE,FRIENDS_PLACE->Block.box(0,0,0,16,13,16);
            case CHAIR->Block.box(3,0,3,13,15,13);
            case SINK,FRIDGE,WARDROBE->t(f,1,0,2,15,16,16);
            case BATH->Block.box(0,0,0,16,9,16);
            case KID_BED->Block.box(0,0,0,16,8,16);
            case HALL_TABLE->t(f,1,0,9,15,13,16);
            case LAUNDRY->s.getValue(STAGE)==0?Block.box(3,0,3,13,10,13):Block.box(0,0,0,16,3,16);
            case SOFA->Block.box(0,0,0,16,12,16);
            case CHEST->Block.box(1,0,3,15,11,13);
            case LAMP->Block.box(3,0,3,13,14,13);
            case BULB->Block.box(6,9,6,10,16,10);
        };
    }
    /** Tipped laundry and the hanging bulb are in nobody's way. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        var k=s.getValue(KIND);if(k==Kind.BULB||k==Kind.LAUNDRY&&s.getValue(STAGE)==1)return Shapes.empty();return getShape(s,l,p,c);
    }
    @Override protected boolean propagatesSkylightDown(BlockState s,BlockGetter l,BlockPos p){return true;}
}
