package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

/**
 * 0.4.808, The Other Platform (docs/OTHER_PLATFORM_0_4_808.md): the station's and the train's fittings, drawn facing north by
 * tools/draw_other_platform.py. A thing that stands against a wall faces away from it.
 * <ul>
 * <li>TUBE_LIGHT: a fluorescent tube in its housing, hung under the ceiling, lit (0) or dead (1). CAR_LAMP: a carriage's roof panel
 * with its diffuser, lit (0) or dark (1).</li>
 * <li>RAIL: a running rail on its sleepers (0), the third rail under its cover (1); the rail runs east and west when facing north.</li>
 * <li>BENCH: the platform's slatted metal bench. SEAT: a carriage's molded bench seat.</li>
 * <li>NOTICE: a framed notice flush on a wall, the notice to passengers (0), its second sheet (1). TIMETABLE: the framed timetable,
 * five departures and the doors of each. NAME_SIGN: the station's name plate, three blocks wide, west (0), middle (1), east (2).</li>
 * <li>LADDER: steel rungs up from the track bed. GRILLE: the folding gate, shut (0), folded open (1), shut and chained (2).</li>
 * <li>DOOR: a carriage's sliding doors, shut (0 below, 1 above), slid open into the wall (2 below, 3 above).</li>
 * </ul>
 */
public final class PlatformBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<PlatformBlock> CODEC=simpleCodec(PlatformBlock::new);
    public enum Kind implements StringRepresentable {
        TUBE_LIGHT,CAR_LAMP,RAIL,BENCH,SEAT,NOTICE,TIMETABLE,NAME_SIGN,LADDER,GRILLE,DOOR;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,3);
    public PlatformBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.TUBE_LIGHT).setValue(STAGE,0));}
    public static BlockState of(Kind kind,Direction facing){return of(kind,facing,0);}
    public static BlockState of(Kind kind,Direction facing,int stage){return PlatformRegistry.FITTING.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing).setValue(STAGE,Math.max(0,Math.min(3,stage)));}
    public static boolean is(BlockState s){return s.is(PlatformRegistry.FITTING.get());}
    public static boolean is(BlockState s,Kind kind){return is(s)&&s.getValue(KIND)==kind;}
    /** The station is lit by its tubes and the train by its roof panels, each only while it is on. */
    static int light(BlockState s){
        return switch(s.getValue(KIND)){case TUBE_LIGHT,CAR_LAMP->s.getValue(STAGE)==0?15:0;default->0;};
    }
    @Override public boolean isLadder(BlockState s,LevelReader l,BlockPos p,LivingEntity e){return s.getValue(KIND)==Kind.LADDER;}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE);}
    private static VoxelShape t(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){return MarshBlock.turned(f,x0,y0,z0,x1,y1,z1);}
    private static final java.util.Map<BlockState,VoxelShape> SHAPES=new java.util.concurrent.ConcurrentHashMap<>();
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){var kept=SHAPES.get(s);if(kept==null){kept=shapeBuilt(s);SHAPES.put(s,kept);}return kept;}
    private VoxelShape shapeBuilt(BlockState s){
        var f=s.getValue(FACING);int stage=s.getValue(STAGE);
        return switch(s.getValue(KIND)){
            case TUBE_LIGHT->t(f,1,12,5,15,16,11);
            case CAR_LAMP->Shapes.block();
            case RAIL->Block.box(0,0,0,16,stage==1?7:4,16);
            case BENCH->Shapes.or(t(f,1,0,4,15,8,13),t(f,1,8,12,15,15,14));
            case SEAT->Shapes.or(t(f,0,0,3,16,7,15),t(f,0,7,13,16,15,16));
            case NOTICE,TIMETABLE->t(f,0,0,14,16,16,16);
            case NAME_SIGN->t(f,0,0,14,16,16,16);
            case LADDER->t(f,0,0,13,16,16,16);
            case GRILLE->stage==1?t(f,0,0,6,4,16,10):t(f,0,0,6,16,16,10);
            case DOOR->stage>=2?Shapes.or(t(f,0,0,5,2,16,11),t(f,14,0,5,16,16,11)):t(f,0,0,6,16,16,10);
        };
    }
    /** The light hangs above a head and the rail lies under a foot; a gate shut stands as high as a fence; a door slid open is a way through, and so is a gate folded back (0.4.851: a body going up the middle of either half of it had been stopped at the bars). */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        var f=s.getValue(FACING);int stage=s.getValue(STAGE);
        return switch(s.getValue(KIND)){
            case TUBE_LIGHT,RAIL->Shapes.empty();
            case BENCH->t(f,1,0,4,15,8,13);
            case SEAT->t(f,0,0,3,16,7,15);
            case GRILLE->stage==1?Shapes.empty():t(f,0,0,6,16,24,10);
            case DOOR->stage>=2?Shapes.empty():t(f,0,0,6,16,16,10);
            default->getShape(s,l,p,c);
        };
    }
    @Override protected boolean propagatesSkylightDown(BlockState s,BlockGetter l,BlockPos p){return true;}
}
