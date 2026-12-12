package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

/**
 * 0.4.814, Off Season (OffSeason, docs/OFF_SEASON_0_4_814.md): Gull House's things, drawn facing north by tools/draw_off_season.py. A
 * thing that stands against a wall faces away from it.
 * <ul>
 * <li>BED: the painted iron bed, made up, its head (0) and foot (1); stripped to the ticking, its head (2) and foot (3). The head's
 * facing points to the foot.</li>
 * <li>NIGHTSTAND: the bedside table with its lamp (0), a glass of milk by the lamp (1), the glass empty (2).</li>
 * <li>DRESSER: the chest of drawers, shut (0), its top drawer out (1). WASHSTAND: the jug in the basin. SHEET: a sheet on the floor.</li>
 * <li>HALL_TABLE: bare (0), with the last lodger's diary (1, the first paper), with the bill in its envelope (2, the account).</li>
 * </ul>
 */
public final class OffSeasonBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<OffSeasonBlock> CODEC=simpleCodec(OffSeasonBlock::new);
    public enum Kind implements StringRepresentable {
        BED,NIGHTSTAND,DRESSER,WASHSTAND,SHEET,HALL_TABLE;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,3);
    public OffSeasonBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.BED).setValue(STAGE,0));}
    public static BlockState of(Kind kind,Direction facing){return of(kind,facing,0);}
    public static BlockState of(Kind kind,Direction facing,int stage){return OffSeasonRegistry.FITTING.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing).setValue(STAGE,Math.max(0,Math.min(3,stage)));}
    public static boolean is(BlockState s){return s.is(OffSeasonRegistry.FITTING.get());}
    public static boolean is(BlockState s,Kind kind){return is(s)&&s.getValue(KIND)==kind;}
    /** The bedside lamps light the rooms. */
    static int light(BlockState s){return s.getValue(KIND)==Kind.NIGHTSTAND?8:0;}
    /** A bed's head is a bed to the game, made or stripped, so whoever lies in it lies along it, the head on the pillow. */
    @Override public boolean isBed(BlockState s,BlockGetter level,BlockPos pos,@javax.annotation.Nullable LivingEntity sleeper){return is(s,Kind.BED)&&s.getValue(STAGE)%2==0;}
    @Override public void setBedOccupied(BlockState s,Level level,BlockPos pos,LivingEntity sleeper,boolean occupied){}
    @Override public Direction getBedDirection(BlockState s,LevelReader level,BlockPos pos){return is(s,Kind.BED)?s.getValue(FACING).getOpposite():s.getValue(FACING);}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE);}
    private static VoxelShape t(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){return MarshBlock.turned(f,x0,y0,z0,x1,y1,z1);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        var f=s.getValue(FACING);
        return switch(s.getValue(KIND)){
            case BED->Block.box(0,0,0,16,10,16);
            case NIGHTSTAND->Block.box(2,0,2,14,14,14);
            case DRESSER->t(f,1,0,3,15,16,16);
            case WASHSTAND->t(f,1,0,6,15,12,16);
            case SHEET->Block.box(0,0,1,15,3,15);
            case HALL_TABLE->t(f,1,0,8,15,13,16);
        };
    }
    /** The sheet on the floor is in nobody's way. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return s.getValue(KIND)==Kind.SHEET?Shapes.empty():getShape(s,l,p,c);}
    @Override protected boolean propagatesSkylightDown(BlockState s,BlockGetter l,BlockPos p){return true;}
}
