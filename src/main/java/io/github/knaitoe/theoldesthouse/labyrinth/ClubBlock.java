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
 * </ul>
 * Everything broken lies low and stops nobody: whatever is broken, the ways out stay open.
 */
public final class ClubBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<ClubBlock> CODEC=simpleCodec(ClubBlock::new);
    public enum Kind implements StringRepresentable {
        TABLE,CHAIR,SPEAKER,PANEL,PARTITION,CRATE,WALL,STAGE_EDGE,BAR,COAT,PANS,HOOKS,GLASSES,POSTER,CARD;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,3);
    public ClubBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.TABLE).setValue(STAGE,0));}
    public static BlockState of(Kind kind,Direction facing,int stage){return GoodNightRegistry.FITTING.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing).setValue(STAGE,Math.max(0,Math.min(3,stage)));}
    public static BlockState of(Kind kind,Direction facing){return of(kind,facing,0);}
    public static boolean is(BlockState s){return s.getBlock() instanceof ClubBlock;}
    public static boolean is(BlockState s,Kind kind){return is(s)&&s.getValue(KIND)==kind;}
    public static int stage(BlockState s){return is(s)?s.getValue(STAGE):-1;}
    /** The stage at which each kind is broken; 0 for what cannot be. */
    public static int broken(Kind k){return switch(k){case TABLE->2;case CHAIR->3;case SPEAKER,PANEL,PARTITION,CRATE,WALL,STAGE_EDGE,PANS,HOOKS->1;default->0;};}
    public static boolean isBroken(BlockState s){return is(s)&&broken(s.getValue(KIND))>0&&s.getValue(STAGE)>=broken(s.getValue(KIND));}
    /** Lying on the floor: the broken things, the jacket, the glasses and the hooks on the wall stop nobody. */
    public static boolean low(BlockState s){
        if(!is(s))return false;var k=s.getValue(KIND);int st=s.getValue(STAGE);
        return isBroken(s)&&k!=Kind.SPEAKER&&k!=Kind.PANEL&&k!=Kind.PANS||k==Kind.COAT||k==Kind.GLASSES||k==Kind.HOOKS||k==Kind.POSTER||k==Kind.CARD||k==Kind.CHAIR&&st==2;
    }
    /** A chair to sit on: not one with his jacket over it, which a hand takes the jacket from, and not one knocked over or broken. */
    public static boolean seat(BlockState s){return is(s,Kind.CHAIR)&&s.getValue(STAGE)==0;}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE);}
    private static VoxelShape t(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){return MarshBlock.turned(f,x0,y0,z0,x1,y1,z1);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        var f=s.getValue(FACING);int st=s.getValue(STAGE);
        if(isBroken(s)&&low(s))return Block.box(0,0,0,16,2,16);
        return switch(s.getValue(KIND)){
            case TABLE->st==1?t(f,0,0,3,16,14,4):Block.box(0,0,1,16,12,15);
            case CHAIR->st==2?Block.box(3,0,3,13,4,14):Block.box(3,0,3,13,16,14);
            case SPEAKER->t(f,1,0,2,15,16,15);
            case PARTITION->t(f,0,0,7,16,16,9);
            case CRATE->Block.box(1,0,1,15,16,15);
            case COAT,GLASSES->Block.box(2,0,2,14,5,14);
            case HOOKS->t(f,0,2,13,16,14,16);
            case POSTER->t(f,2,0,15.6,14,16,16);
            case CARD->t(f,2,1,15.6,14,15,16);
            default->Shapes.block();
        };
    }
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return low(s)?Shapes.empty():getShape(s,l,p,c);}
}
