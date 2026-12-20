package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.824, House hands slices 5 and 6: the halls' own pieces, each its own picture (tools/draw_hall_furniture.py). A hall table with
 * a drawer, a shoe bench, an umbrella stand, coat hooks with a hat shelf, a hall cabinet two cells high, a stone slab, a supply crate,
 * a pack on its frame, a chain on the cistern's curb, library steps, a porter's chair under its hood, and a loose stone in a wall.
 * <p>
 * FACING is the way a piece's front looks: its back is to the wall at FACING's opposite. SET is the piece's place in its hall's plan
 * ({@link HouseSets}), so a piece that is dragged keeps what is in it. Shapes are drawn facing north and turned; the outline is what
 * a hand meets, the collision what a body meets. Nothing but the loose stone shades or hides what is beside it.
 */
public final class HallFurnitureBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<HallFurnitureBlock> CODEC=simpleCodec(HallFurnitureBlock::new);
    /** How a piece moves: not at all, light (a chair's scrape), heavy (heard down the hall). */
    public enum Moves{FIXED,LIGHT,HEAVY}
    public enum Kind implements StringRepresentable{
        HALL_TABLE(Moves.FIXED,0),SHOE_BENCH(Moves.HEAVY,8),UMBRELLA_STAND(Moves.LIGHT,0),COAT_HOOKS(Moves.FIXED,0),HALL_CABINET(Moves.FIXED,0),
        HALL_CABINET_TOP(Moves.FIXED,0),SLAB(Moves.FIXED,0),SUPPLY_CRATE(Moves.HEAVY,0),PACK_FRAME(Moves.LIGHT,0),CISTERN_CHAIN(Moves.FIXED,0),
        LIBRARY_STEPS(Moves.LIGHT,0),PORTER_CHAIR(Moves.FIXED,9),PORTER_CHAIR_TOP(Moves.FIXED,0),LOOSE_STONE(Moves.FIXED,0),LOOSE_STONE_DRAWN(Moves.FIXED,0),
        /** 0.4.824: the coats of a hall with nothing to stand on: a plain peg rail, no hat shelf. */
        COAT_RAIL(Moves.FIXED,0);
        public final Moves moves;public final int seatHeight;
        Kind(Moves moves,int seatHeight){this.moves=moves;this.seatHeight=seatHeight;}
        @Override public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
        /** Somewhere to get under: the table and the slab. */
        public boolean under(){return this==HALL_TABLE||this==SLAB;}
        /** Fixed to the wall, above the floor or in it: coats over a bench or on a rail, a chain over a curb, a stone in the wall. */
        public boolean wall(){return coats()||this==CISTERN_CHAIN||this==LOOSE_STONE||this==LOOSE_STONE_DRAWN;}
        /** Coats on the wall: on hooks under a hat shelf, or on a plain peg rail. */
        public boolean coats(){return this==COAT_HOOKS||this==COAT_RAIL;}
        /** The upper cell of a piece two cells high. */
        public boolean top(){return this==HALL_CABINET_TOP||this==PORTER_CHAIR_TOP;}
        /** A piece two cells high, by its lower cell. */
        public boolean tall(){return this==HALL_CABINET||this==PORTER_CHAIR;}
        /** Somewhere to stand to reach a high shelf: how high its top is, in pixels, or 0. */
        public int standOn(){return switch(this){case SHOE_BENCH->8;case SUPPLY_CRATE->14;case LIBRARY_STEPS->12;default->0;};}
        public boolean stone(){return this==SLAB||this==LOOSE_STONE||this==LOOSE_STONE_DRAWN;}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    /** The piece's place in its hall's plan, which decides what is in it wherever it is dragged. */
    public static final IntegerProperty SET=IntegerProperty.create("set",0,7);
    private static final Map<Kind,Map<Direction,VoxelShape>> OUTLINE=new EnumMap<>(Kind.class),BODY=new EnumMap<>(Kind.class);
    private static double[][] outline(Kind k){
        return switch(k){
            case HALL_TABLE->new double[][]{{0,14,0,16,16,16},{2,0,2,3,14,3},{13,0,2,14,14,3},{2,0,13,3,14,14},{13,0,13,14,14,14},
                {3,11,2,13,14,3},{3,11,13,13,14,14},{2,11,3,3,14,13},{13,11,3,14,14,13}};
            case SHOE_BENCH->new double[][]{{0,0,5,16,8,16}};
            case UMBRELLA_STAND->new double[][]{{5,0,9,11,16,15}};
            case COAT_HOOKS->new double[][]{{0,0,10,16,13,16}};
            case COAT_RAIL->new double[][]{{0,0,11,16,11,16}};
            case HALL_CABINET->new double[][]{{0,0,6,16,16,16}};
            case HALL_CABINET_TOP->new double[][]{{0,0,6,16,11,16},{0,11,5,16,12,16}};
            case SLAB->new double[][]{{0,14,0,16,16,16},{0,0,0,2,14,16},{14,0,0,16,14,16}};
            case SUPPLY_CRATE->new double[][]{{1,0,1,15,14,15},{0,9,5,16,11,11}};
            case PACK_FRAME->new double[][]{{2,0,3,15,14,16}};
            case CISTERN_CHAIN->new double[][]{{5,0,0,11,2,12}};
            case LIBRARY_STEPS->new double[][]{{0,0,1,16,6,8},{0,0,8,16,12,15}};
            case PORTER_CHAIR->new double[][]{{1,0,1,15,9,14},{0,0,14,16,16,16},{0,0,1,1,16,14},{15,0,1,16,16,14}};
            case PORTER_CHAIR_TOP->new double[][]{{0,0,14,16,14,16},{0,0,1,1,12,14},{15,0,1,16,12,14},{0,12,1,16,14,14}};
            case LOOSE_STONE,LOOSE_STONE_DRAWN->new double[][]{{0,0,0,16,16,16}};
        };
    }
    /** What a body meets: nothing for the coats and the chain, the stand without its umbrella, the crate without its ropes. */
    private static double[][] body(Kind k){
        return switch(k){
            case COAT_HOOKS,COAT_RAIL,CISTERN_CHAIN->new double[0][];
            case UMBRELLA_STAND->new double[][]{{5,0,9,11,12,15}};
            case SUPPLY_CRATE->new double[][]{{1,0,1,15,14,15}};
            default->outline(k);
        };
    }
    private static VoxelShape turned(double[][] boxes,Direction facing){
        VoxelShape shape=Shapes.empty();int turns=switch(facing){case EAST->1;case SOUTH->2;case WEST->3;default->0;};
        for(double[] box:boxes){double x0=box[0],z0=box[2],x1=box[3],z1=box[5];
            for(int t=0;t<turns;t++){double nx0=16-z1,nx1=16-z0;z0=x0;z1=x1;x0=nx0;x1=nx1;}
            shape=Shapes.or(shape,Block.box(x0,box[1],z0,x1,box[4],z1));}
        return shape.optimize();
    }
    static{
        for(var k:Kind.values()){var o=new EnumMap<Direction,VoxelShape>(Direction.class);var b=new EnumMap<Direction,VoxelShape>(Direction.class);
            for(var d:Direction.Plane.HORIZONTAL){o.put(d,turned(outline(k),d));b.put(d,turned(body(k),d));}
            OUTLINE.put(k,o);BODY.put(k,b);}
    }
    public HallFurnitureBlock(Properties properties){
        super(properties);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.HALL_TABLE).setValue(SET,0));
    }
    @Override public MapCodec<HallFurnitureBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,SET);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){return OUTLINE.get(s.getValue(KIND)).get(s.getValue(FACING));}
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){return BODY.get(s.getValue(KIND)).get(s.getValue(FACING));}
    @Override protected VoxelShape getOcclusionShape(BlockState s,BlockGetter l,BlockPos at){return s.getValue(KIND)==Kind.LOOSE_STONE||s.getValue(KIND)==Kind.LOOSE_STONE_DRAWN?Shapes.block():Shapes.empty();}
    @Override protected boolean isPathfindable(BlockState s,PathComputationType type){return false;}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FACING)));}
    @Override public SoundType getSoundType(BlockState s,LevelReader l,BlockPos at,@Nullable Entity e){
        return switch(s.getValue(KIND)){
            case SLAB,LOOSE_STONE,LOOSE_STONE_DRAWN->SoundType.STONE;
            case CISTERN_CHAIN->SoundType.CHAIN;
            case UMBRELLA_STAND->SoundType.DECORATED_POT;
            case COAT_HOOKS,COAT_RAIL,PACK_FRAME->SoundType.WOOL;
            default->SoundType.WOOD;
        };
    }
    public static boolean is(BlockState s){return s.getBlock() instanceof HallFurnitureBlock;}
    public static boolean is(BlockState s,Kind k){return is(s)&&s.getValue(KIND)==k;}
    public static @Nullable Kind kind(BlockState s){return is(s)?s.getValue(KIND):null;}
    public static BlockState state(Kind k,Direction facing,int set){return OrdinaryHallRegistry.HALL_FURNITURE.get().defaultBlockState().setValue(KIND,k).setValue(FACING,facing).setValue(SET,set);}
    /** A seat: the bench and the porter's chair, by its lower cell. */
    public static boolean seat(BlockState s){return is(s)&&s.getValue(KIND).seatHeight>0;}
    /** The lowest cell of the piece at a position: the cell below for the upper cell of a tall piece. */
    public static BlockPos foot(BlockState s,BlockPos at){return is(s)&&s.getValue(KIND).top()?at.below():at;}
}
