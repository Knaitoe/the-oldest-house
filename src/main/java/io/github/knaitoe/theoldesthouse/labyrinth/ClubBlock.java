package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.810, A Good Night Out (GoodNightOut, docs/GOOD_NIGHT_OUT_0_4_810.md): the club's own things, drawn facing north by
 * tools/draw_good_night_out.py.
 * <ul>
 * <li>TABLE: a folding table standing (0), turned over on its side as cover (1), broken (2).</li>
 * <li>CHAIR: a folding chair (0), with Daniel's jacket over its back (1), knocked over (2), broken (3).</li>
 * <li>SPEAKER: a speaker cabinet (0), smashed in (1). A smashed one plays nothing.</li>
 * <li>PANEL: the wood panelling (0), splintered (1). It is the face of the wall, never the wall.</li>
 * <li>PARTITION: a folding partition (0), broken down (1).</li>
 * <li>CRATE: delivery crates stacked in front of the service door (0), burst (1).</li>
 * <li>WALL: the breach wall's studwork and plaster (0), the rubble it leaves when it is gone through (1).</li>
 * <li>STAGE_EDGE: the stage's front (0), torn loose (1).</li>
 * <li>BAR, the bar's padded front; COAT, Daniel's jacket on the floor; PANS, on the kitchen counter (0) and knocked down (1); HOOKS with
 * coats on them (0) and bare (1); GLASSES; POSTER, the dance-night poster pasted to the back lot's wall; CARD, the bar's price
 * card on the lobby wall. Both lie flat on the wall behind them, the way they face.</li>
 * <li>The dining room's dressing (the owner, December 8: "make the restaurant look overall more like a restaurant"): SCREEN, a
 * planter (0) and the trellis over it (1, 2) screening the east tables; FLOOR, quarry tile (0), parquet (1), the dance floor's boards
 * (2) and the lobby's tiles (3); CEILING, pressed tin (0), a beam (1), a pendant lamp (2); SCONCE, a wall lamp; SHELF, the bar's
 * cupboard (0) and its bottles (1, 2); COUNTER and STOVE, the kitchen's; MENU, the chalked menu (0) and the pictures (1 to 3); HOST,
 * the stand by the doors with the bookings on it. PANEL and PARTITION take VAR as the wall's course: the wainscot (0), its rail (1),
 * the paper (2), the paper under the cornice (3); the kitchen's side of a PARTITION is tiled. For the paper's two courses, VAR plus 4, 8 or
 * 12 is the same course aged another way (a paler square where a picture hung, a seam, a tide-line), so a long wall is not one tile.</li>
 * <li>The outside and the rest (the review of December 15), each taking VAR as what it is: BRICK, the club's own outside: its brick
 * (0 to 3), the damp course at the foot (4, 5), the parapet's coping on top (6, 7), a drainpipe (8), its head under the coping (9), its
 * foot (10), the toilet's frosted window, lit (11), the kitchen's extractor (12), the sign over the back door (13, 14, left and right as
 * read), the lintel over a door (15). OUTWALL, the kitchen's outer wall: tiled on its side by course (VAR mod 4), brick outside (VAR / 4).
 * YARD, the back lot: tarmac (0 to 3), the lot's wall (4 to 6) and its top (7), the caged lamp over the back door (8), two bins (9, 10),
 * crates of empties (11), the dark where the woods close up (12 to 15). FENCE, chain-link on concrete posts, two high: standing (0 foot,
 * 1 head), leaning (2, 3), flattened (4), a post alone (5, 6). KITCHEN: the sink (0), steel shelving (1 foot, 2 head), the hood over the
 * range (3) and its duct going up (6), the prep table (4), the pass with its tickets (5). DOOR, foot and head: the kitchen's swing door (0, 1) and the fire door
 * (2, 3), shut (stage 0), open (1) and broken (2). BAND, the stage's: a tinsel backdrop (0 to 3), a mic stand (4), an amp (5), the drum
 * kit's two cells (6, 7, left and right as seen from the front). CEILING 3 is the mirror ball, CARD 1 the club's own card.</li>
 * </ul>
 * Everything broken lies low and stops nobody: whatever is broken, the ways out stay open.
 */
public final class ClubBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<ClubBlock> CODEC=simpleCodec(ClubBlock::new);
    public enum Kind implements StringRepresentable {
        TABLE,CHAIR,SPEAKER,PANEL,PARTITION,CRATE,WALL,STAGE_EDGE,BAR,COAT,PANS,HOOKS,GLASSES,POSTER,CARD,
        SCREEN,FLOOR,CEILING,SCONCE,SHELF,COUNTER,STOVE,MENU,HOST,BRICK,OUTWALL,YARD,FENCE,KITCHEN,DOOR,BAND;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,3);
    /** Which of four: for a whole thing, its part or dressing (the wall's course, the table's setting, the screen's tier, the floor's
     *  boards or tiles); for a broken one, which way it broke, so that no two wrecks are the same pile. */
    public static final IntegerProperty VAR=IntegerProperty.create("var",0,15);
    public ClubBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.TABLE).setValue(STAGE,0).setValue(VAR,0));}
    public static BlockState of(Kind kind,Direction facing,int stage,int var){return GoodNightRegistry.FITTING.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing).setValue(STAGE,Math.max(0,Math.min(3,stage))).setValue(VAR,Math.floorMod(var,16));}
    public static BlockState of(Kind kind,Direction facing,int stage){return of(kind,facing,stage,0);}
    /** The light a fitting gives: the wall lamps and the pendants over the tables; outside, the lamp over the back door and the toilet's
     *  window lit from within. */
    public static int light(BlockState s){return is(s,Kind.SCONCE)?12:is(s,Kind.CEILING)&&s.getValue(VAR)==2?14:is(s,Kind.YARD)&&s.getValue(VAR)==8?12:is(s,Kind.BRICK)&&s.getValue(VAR)==11?7:0;}
    public static BlockState of(Kind kind,Direction facing){return of(kind,facing,0);}
    public static boolean is(BlockState s){return s.getBlock() instanceof ClubBlock;}
    public static boolean is(BlockState s,Kind kind){return is(s)&&s.getValue(KIND)==kind;}
    public static int stage(BlockState s){return is(s)?s.getValue(STAGE):-1;}
    /** The stage at which each kind is broken; 0 for what cannot be. */
    public static int broken(Kind k){return switch(k){case TABLE->2;case CHAIR->3;case SPEAKER,PANEL,PARTITION,CRATE,WALL,STAGE_EDGE,PANS,HOOKS,SCREEN,BAR->1;case DOOR->2;default->0;};}
    public static boolean isBroken(BlockState s){return is(s)&&broken(s.getValue(KIND))>0&&s.getValue(STAGE)>=broken(s.getValue(KIND));}
    /** Lying on the floor: the broken things, the jacket, the glasses and the hooks on the wall stop nobody; nor does a swing door, which
     *  a shoulder pushes open, an open door, or a fence trodden flat. */
    public static boolean low(BlockState s){
        if(!is(s))return false;var k=s.getValue(KIND);int st=s.getValue(STAGE);
        return isBroken(s)&&k!=Kind.SPEAKER&&k!=Kind.PANEL&&k!=Kind.PANS||k==Kind.COAT||k==Kind.GLASSES||k==Kind.HOOKS||k==Kind.POSTER||k==Kind.CARD||k==Kind.MENU||k==Kind.SCONCE||k==Kind.CHAIR&&st==2
            ||k==Kind.DOOR&&(st==1||s.getValue(VAR)<2)||k==Kind.FENCE&&s.getValue(VAR)==4;
    }
    /** A chair to sit on: not one with his jacket over it, which a hand takes the jacket from, and not one knocked over or broken. */
    public static boolean seat(BlockState s){return is(s,Kind.CHAIR)&&s.getValue(STAGE)==0;}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE,VAR);}
    private static VoxelShape t(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){return MarshBlock.turned(f,x0,y0,z0,x1,y1,z1);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        var f=s.getValue(FACING);int st=s.getValue(STAGE);
        if(isBroken(s)&&low(s))return Block.box(0,0,0,16,2,16);
        return switch(s.getValue(KIND)){
            case TABLE->st==1?t(f,0,0,3,16,14,4):Block.box(0,0,1,16,12,15);
            case CHAIR->st==2?Block.box(3,0,3,13,4,14):Block.box(3,0,3,13,16,14);
            case SPEAKER->t(f,1,0,2,15,16,15);
            case SCREEN->s.getValue(VAR)==0?t(f,0,0,4,16,16,12):s.getValue(VAR)==2?t(f,0,0,7,16,10,9):t(f,0,0,7,16,16,9);
            case SCONCE->t(f,5,3,11,11,13,16);
            case MENU->t(f,1,1,15.6,15,15,16);
            case HOST->Block.box(3,0,3,13,16,13);
            case CRATE->Block.box(1,0,1,15,16,15);
            case COAT,GLASSES->Block.box(2,0,2,14,5,14);
            case HOOKS->t(f,0,2,13,16,14,16);
            case POSTER->t(f,2,0,15.6,14,16,16);
            case CARD->t(f,2,1,15.6,14,15,16);
            case YARD->switch(s.getValue(VAR)){case 8->t(f,3,3,10,13,13,16);case 9,10->Block.box(2,0,2,14,16,14);case 11->Block.box(1,0,1,15,14,15);default->Shapes.block();};
            case FENCE->s.getValue(VAR)==4?Block.box(0,0,0,16,2,16):t(f,0,0,6.5,16,16,9.5);
            case KITCHEN->switch(s.getValue(VAR)){case 1,2->t(f,0,0,3,16,16,16);case 4->Block.box(0,0,1,16,15,15);case 5->t(f,0,6,10,16,14,16);case 6->t(f,3,0,4,13,16,16);default->Shapes.block();};
            case DOOR->st==1?t(f,0,0,0,3,16,10):t(f,0,0,6,16,16,10);
            case BAND->switch(s.getValue(VAR)){case 4->Block.box(5,0,5,11,15,11);case 5->t(f,2,0,5,14,13,13);case 6,7->Block.box(0,0,2,16,14,16);default->t(f,0,0,12.5,16,16,15.5);};
            default->Shapes.block();
        };
    }
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return low(s)?Shapes.empty():getShape(s,l,p,c);}
}
