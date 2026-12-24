package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

/**
 * 0.4.203, Work print: the fittings of the closed rental shop and the rooms behind it. Models face north as drawn and turn with
 * {@link #FACING}; a fitting on a wall has its back to that wall.
 *
 * <p>Stages, where a kind has more than one: what stands on a shelf ({@link VideoCases}; three of the middle racks', four of the wall's
 * under each of its two signs), or the frame two runs stand back to back on (3); the counter plain (0), with the till (1) or with its
 * drawer open (2); a rack of film cans (0) or of the shop's stock (1); the returns bin empty (0), with the tape (1) or with the
 * stained tape (2); the phone quiet (0) or ringing (1); the mannequin dressed (0) or bare (1); four posters; the sign over the
 * shelves CULT (0) or NEW (1); a ceiling tube lit (0) or flickering low (1); the CRT dark (0), showing snow (1) or playing (2, the
 * picture drawn by the client); the cart's decks empty (0), the first loaded (1), both loaded (2) or dubbing (3); the splicer bare
 * (0) or holding a reel (1); the light table off (0), lit (1), or lit with slides and notes on it (2); three walls of continuity
 * photographs; the flatbed with the work print on it as far as 87 (0), with the last scene in (1) or running (2, the picture drawn
 * by the client); the set's bulb on (0) or off (1); the camera on its tripod idle (0), running (1) or gone (2); a set flat papered
 * (0) or its plywood back (1), and a wall between two rooms, the shop's panels on one side and the edit bay's pegboard (2) or the
 * booth's foam (3) on the other, which is the one it faces.
 *
 * <p>0.4.830: the suit on its form, the camera on its tripod and the flatbed with its screen are taller than a block. Each is drawn whole by the cell it stands in, and the
 * cell over it belongs to it ({@link #upper}: the mannequin's stage 2, the tripod's and the flatbed's stage 3): nothing is drawn in that one, and a hand on it is a hand on the
 * thing.
 */
public final class WorkPrintBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<WorkPrintBlock> CODEC=simpleCodec(WorkPrintBlock::new);
    public enum Kind implements StringRepresentable {
        SHELF,COUNTER,LEDGER,CARD,RETURNS,SLOT,PHONE,MANNEQUIN,POSTER,SECTION,TUBE,
        CRT,CART,BLANKS,CHAIR,TAPES,
        RACK,SPLICER,LIGHT_TABLE,PHOTOS,SCRIPT,CALL_SHEET,FLATBED,TRIM_BIN,
        DESK,MIC,
        FLAT,BULB,MARK,TRIPOD,SLATE,
        SHELF_CULT,SHELF_NEW;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,3);
    public WorkPrintBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.SHELF).setValue(STAGE,0));}
    public static BlockState of(Kind kind,Direction facing){return of(kind,facing,0);}
    public static BlockState of(Kind kind,Direction facing,int stage){return WorkPrintRegistry.FITTING.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing).setValue(STAGE,stage);}
    public static boolean is(BlockState s,Kind kind){return s.is(WorkPrintRegistry.FITTING.get())&&s.getValue(KIND)==kind;}
    public static Kind kind(BlockState s){return s.is(WorkPrintRegistry.FITTING.get())?s.getValue(KIND):null;}
    /** How many stages each kind is drawn in. */
    public static int stages(Kind k){return switch(k){case SHELF,SHELF_CULT,SHELF_NEW,POSTER,CART,FLATBED,FLAT,TRIPOD->4;case COUNTER,RETURNS,MANNEQUIN,CRT,LIGHT_TABLE,PHOTOS->3;case PHONE,RACK,SECTION,TUBE,SPLICER,BULB->2;default->1;};}
    /** 0.4.830: the back room's folding chairs can be sat on. */
    public static final double SEAT=8.25/16;
    public static boolean seat(BlockState s){return is(s,Kind.CHAIR);}
    /** Whether this is the cell over the suit, the camera or the flatbed, which belongs to the thing below it. */
    public static boolean upper(BlockState s){return is(s,Kind.MANNEQUIN)&&s.getValue(STAGE)==2||(is(s,Kind.TRIPOD)||is(s,Kind.FLATBED))&&s.getValue(STAGE)==3;}
    /** The cell over the suit, the camera or the flatbed, for the one it stands in. */
    static BlockState over(BlockState s){return s.setValue(STAGE,is(s,Kind.MANNEQUIN)?2:3);}
    /** What reaches into the cell over it: the suit, the bare form, the camera, the tripod's empty head, the flatbed's screen. */
    private static final VoxelShape[][] OVER=new VoxelShape[4][];
    static{for(var f:Direction.Plane.HORIZONTAL)OVER[f.get2DDataValue()]=new VoxelShape[]{Shapes.or(box(f,1,0,6,15,4,10),box(f,4,4,4,12,14.25,12)),Shapes.or(box(f,4,0,6,12,7,10),box(f,6,7,6,10,13,10)),
        Shapes.or(box(f,5,0,5,11,3,11),box(f,3.25,3,0,12.5,15,14.5)),box(f,5,0,5,11,4,11),box(f,1.25,0,10,14.75,10.25,14.5)};}
    private static VoxelShape over(BlockState s,BlockGetter l,BlockPos p){
        var under=l.getBlockState(p.below());var look=OVER[s.getValue(FACING).get2DDataValue()];boolean camera=is(s,Kind.TRIPOD);if(is(s,Kind.FLATBED))return look[4];
        return !under.is(s.getBlock())?look[camera?3:1]:look[camera?under.getValue(STAGE)==2?3:2:under.getValue(STAGE)==0?0:1];
    }
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE);}
    public static int light(BlockState s){
        int stage=s.getValue(STAGE);
        return switch(s.getValue(KIND)){
            case TUBE->stage==0?11:4;
            case CRT->stage==0?0:6;
            case LIGHT_TABLE->stage==0?0:9;
            case BULB->stage==0?12:0;
            case FLATBED->stage==2?5:0;
            case PHONE->stage==1?2:0;
            case TRIPOD->stage==1?3:0;
            // 0.4.830: the boxes over the shelves are lit, and nothing else in front of the counter is: what stands on the shelves could not be made out.
            case SECTION->12;case SHELF->stage==3?9:0;
            default->0;
        };
    }
    /** A box as drawn facing north, turned to the fitting's facing. */
    static VoxelShape box(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){
        double[] a=turn(f,x0,z0),b=turn(f,x1,z1);
        return Block.box(Math.min(a[0],b[0]),y0,Math.min(a[1],b[1]),Math.max(a[0],b[0]),y1,Math.max(a[1],b[1]));
    }
    private static double[] turn(Direction f,double x,double z){return switch(f){case SOUTH->new double[]{16-x,16-z};case EAST->new double[]{16-z,x};case WEST->new double[]{z,16-x};default->new double[]{x,z};};}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){if(upper(s))return over(s,l,p);var kept=SHAPES_0767.get(s);if(kept==null){kept=shapeBuilt0767(s);SHAPES_0767.put(s,kept);}return kept;}
    // 0.4.767: the shape of each state, built once and kept; it was built again on every call (docs/REVIEW_REPAIRS_0_4_767.md).
    private static final java.util.Map<BlockState,VoxelShape> SHAPES_0767=new java.util.concurrent.ConcurrentHashMap<>();
    private VoxelShape shapeBuilt0767(BlockState s){
        var f=s.getValue(FACING);
        return switch(s.getValue(KIND)){
            case SHELF,SHELF_CULT,SHELF_NEW->is(s,Kind.SHELF)&&s.getValue(STAGE)==3?Shapes.block():box(f,0,0,2,16,16,16);
            case COUNTER,SPLICER,FLATBED,DESK->Shapes.block();
            case LEDGER->box(f,2.5,0,3.5,13.5,2,12.5);
            case CARD->box(f,3,0,4,13,1,12);
            case RETURNS->Block.box(2,0,2,14,12,14);
            case SLOT->box(f,3,8,13,13,12,16);
            case PHONE->box(f,3,0,4.25,13.25,5.5,11.5);
            case MANNEQUIN->s.getValue(STAGE)==0?Shapes.or(box(f,3,0,4,13,1,12),box(f,1,1,4.75,15,16,10.25)):Shapes.or(Block.box(3,0,3,13,1,13),Block.box(7,1,7,9,10,9),box(f,4,10,5.5,12,16,10.5));
            case TRIPOD->Block.box(2,0,2,14,16,14);
            case POSTER->box(f,.5,0,15.25,15.5,15.5,16);
            case SECTION->box(f,0,4,14,16,12,16);
            case TUBE->box(f,1,14,5,15,16,11);
            case CRT->box(f,0,0,0,16,16,15.5);
            case CART->Block.box(0,0,0,16,16,16);
            case TRIM_BIN->Shapes.or(box(f,1,0,2,15,10.25,14),box(f,.5,10.25,7,15.5,16,9));
            case BLANKS->box(f,3,0,4,13,6,12);
            case CHAIR->Shapes.or(box(f,3,0,3.5,13,8.25,11.5),box(f,3,8.25,8,13,16,11.75));
            case TAPES->Shapes.or(box(f,.5,0,8,8.5,12,14),box(f,8.5,0,9,16,7.5,15),box(f,1.75,0,1.5,9,4.5,7.5),box(f,9,0,1.5,15,1.5,7.5));
            case RACK->box(f,0,0,8,16,16,16);
            case LIGHT_TABLE->Block.box(0,0,0,16,14,16);
            case PHOTOS->box(f,0,0,15,16,16,16);
            case SCRIPT->box(f,2,2,15,14,14,16);
            case CALL_SHEET->box(f,3,3,15,13,13,16);
            case MIC->Shapes.or(Block.box(5,0,5,11,1,11),Block.box(7.5,1,7.5,8.5,13,8.5),box(f,5.5,12.5,4.25,10.5,16,9.75));
            case FLAT->Shapes.block();
            case BULB->Block.box(6,6,6,10,16,10);
            case MARK->Block.box(0,0,0,16,0.5,16);
            case SLATE->box(f,2.5,0,6.5,13,14,9.5);
        };
    }
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return switch(s.getValue(KIND)){
            case LEDGER,CARD,SLOT,POSTER,SECTION,TUBE,PHOTOS,SCRIPT,CALL_SHEET,BULB,MARK->Shapes.empty();
            // Whoever goes past them meets the post, not the elbows.
            case MANNEQUIN,TRIPOD->upper(s)?Block.box(4,0,4,12,Math.min(16,16*getShape(s,l,p,c).max(Direction.Axis.Y)),12):Block.box(4,0,4,12,16,12);
            default->getShape(s,l,p,c);
        };
    }
    /** The camera does not stand in its own picture: HouseLens looks out of this cell. */
    @Override protected VoxelShape getVisualShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return upper(s)&&is(s,Kind.TRIPOD)?Shapes.empty():super.getVisualShape(s,l,p,c);}
    @Override protected VoxelShape getOcclusionShape(BlockState s,BlockGetter l,BlockPos p){return s.getValue(KIND)==Kind.FLAT?Shapes.block():Shapes.empty();}
    /** 0.4.831: a set at home plays the shop's films as well: a hand with a case puts its tape in, any other on a playing set takes it out. In the shop a hand on it is the story's (WorkPrint.deck). */
    @Override protected ItemInteractionResult useItemOn(ItemStack held,BlockState s,Level l,BlockPos p,Player who,InteractionHand hand,BlockHitResult hit){
        var film=ShelfFilms.film(held);if(film==null||!is(s,Kind.CRT))return super.useItemOn(held,s,l,p,who,hand,hit);
        if(l instanceof ServerLevel here)ShelfFilms.play(here,p,film);return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player who,BlockHitResult hit){
        if(!is(s,Kind.CRT)||s.getValue(STAGE)!=2)return super.useWithoutItem(s,l,p,who,hit);
        if(l instanceof ServerLevel here)ShelfFilms.stop(here,p);return InteractionResult.sidedSuccess(l.isClientSide);
    }
    /** A playing set asks now and then whether it still has something to play: one whose world was closed in the middle of a film goes dark once it is opened again. */
    @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){
        if(!is(s,Kind.CRT)||s.getValue(STAGE)!=2)return;
        if(ShelfFilms.on(l,p)!=null||WorkPrint.screenBusy(p))l.scheduleTick(p,this,ShelfFilms.ASKS);else l.setBlock(p,s.setValue(STAGE,0),Block.UPDATE_CLIENTS);
    }
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
}
