package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.*;

/** Ward furniture and finishes, with native collision matching every visible cube. */
public final class InstituteFixtureBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<InstituteFixtureBlock> CODEC=simpleCodec(InstituteFixtureBlock::new);
    public enum Kind implements StringRepresentable {
        PAINT,PEEL,DAMP,IVORY,DADO,FLOOR_IVORY,FLOOR_GRAY,CEILING,
        CHAIR,STOOL,BEDSIDE,DESK,TABLE,COUNTER,BENCH,SINK,LIGHT,BED_HEAD,BED_FOOT,SHELF;
        public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    /** 0.4.77: a ceiling light's tube, which drops out now and then for a few ticks. Saved lights load lit. */
    public static final BooleanProperty LIT=BooleanProperty.create("lit");
    private static final Map<Kind,Map<Direction,VoxelShape>> SHAPES=new EnumMap<>(Kind.class);
    static {
        for(var k:Kind.values()) {
            var facings=new EnumMap<Direction,VoxelShape>(Direction.class);
            for(var d:Direction.Plane.HORIZONTAL) {
                var shape=Shapes.empty();int turns=switch(d){case EAST->1;case SOUTH->2;case WEST->3;default->0;};
                for(var box:boxes(k)) {
                    double x0=box[0],z0=box[2],x1=box[3],z1=box[5];
                    for(int t=0;t<turns;t++){double nx0=16-z1,nx1=16-z0;z0=x0;z1=x1;x0=nx0;x1=nx1;}
                    shape=Shapes.or(shape,Block.box(x0,box[1],z0,x1,box[4],z1));
                }
                facings.put(d,shape.optimize());
            }
            SHAPES.put(k,facings);
        }
    }
    /** Dimensions also consumed by the native mesh proof. North-facing chairs look north. */
    public static double[][] boxes(Kind k){return switch(k){
        case CHAIR -> new double[][]{{2,7,2,14,9,13},{2,10,12,14,15,13},{3,15,13,13,16,14},{2,0,2,3,7,3},{13,0,2,14,7,3},{2,0,13,3,16,14},{13,0,13,14,16,14}};
        case STOOL -> new double[][]{{5,7,2,11,9,14},{4,7,3,12,9,13},{3,7,4,13,9,12},{2,7,5,14,9,11},{3,0,4,4,7,5},{12,0,4,13,7,5},{3,0,11,4,7,12},{12,0,11,13,7,12}};
        case BEDSIDE -> new double[][]{{1,14,1,15,15,15},{2,3,2,14,14,14},{3,10,1,13,13,2},{3,4,1,13,9,2},{6,11,.5,10,12,1},{11,5,.5,12,8,1},{2,0,2,4,3,4},{12,0,2,14,3,4},{2,0,12,4,3,14},{12,0,12,14,3,14}};
        case DESK -> new double[][]{{0,14,0,16,16,16},{1,1,3,6,14,14},{1,0,4,6,1,13},{1,2,2,6,5,3},{1,6,2,6,9,3},{1,10,2,6,13,3},{12,0,2,14,14,4},{12,0,12,14,14,14},{6,12,2,12,14,3},{6,7,12,12,14,13}};
        case TABLE -> new double[][]{{0,14,0,16,16,16},{2,0,2,4,14,4},{12,0,2,14,14,4},{2,0,12,4,14,14},{12,0,12,14,14,14}};
        case COUNTER -> new double[][]{{0,14,0,16,16,16},{0,2,1,16,14,16},{0,0,2,16,2,16},{6,9,0,7,12,1},{9,9,0,10,12,1}};
        case BENCH -> new double[][]{{0,7,2,16,9,13},{0,10,12,16,16,14},{3,0,3,4,6,4},{12,0,3,13,6,4},{3,0,14,4,15,15},{12,0,14,13,15,15},{3,6,4,4,7,15},{12,6,4,13,7,15}};
        case SINK -> new double[][]{{4,0,5,12,1,14},{5,1,6,11,6,13},{3,6,4,13,8,14},{1,8,2,15,13,15},{1,13,12,15,14,15},{7,14,13,9,16,15},{7,15,8,9,16,13},{7,14,8,9,15,9},{4,14,12,6,15,14},{10,14,12,12,15,14}};
        case LIGHT -> new double[][]{{1,14,2,15,16,14},{3,13,3,13,14,13}};
        case BED_HEAD -> new double[][]{{1,0,0,3,15,2},{13,0,0,15,15,2},{3,13,0,13,15,2},{3,7,0,13,13,1},{1,3,2,3,5,16},{13,3,2,15,5,16},{2,5,1,14,8,6},{3,8,2,13,10,6},{4,10,3,12,11,5},{1,5,6,15,9,16}};
        case BED_FOOT -> new double[][]{{1,0,14,3,12,16},{13,0,14,15,12,16},{3,10,14,13,12,16},{3,4,14,13,10,15},{1,5,0,15,9,14},{1,3,0,3,5,14},{13,3,0,15,5,14},{6,5,15,10,10,16}};
        default -> new double[][]{{0,0,0,16,16,16}};
    };}
    public InstituteFixtureBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.PAINT).setValue(LIT,true));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,LIT);}
    public static int light(BlockState s){return s.getValue(KIND)==Kind.LIGHT&&s.getValue(LIT)?13:0;}
    // ------------------------------------------------------------------------------------------------ 0.4.77: the ceiling lights
    /** Only lit ceiling lights tick: now and then, near a reader (random ticks only run there), the tube drops out. */
    @Override public boolean isRandomlyTicking(BlockState s){return s.getValue(KIND)==Kind.LIGHT&&s.getValue(LIT);}
    @Override public void randomTick(BlockState s,net.minecraft.server.level.ServerLevel l,BlockPos p,net.minecraft.util.RandomSource r){
        if(s.getValue(KIND)!=Kind.LIGHT||!s.getValue(LIT)||r.nextInt(3)!=0)return;
        l.setBlock(p,s.setValue(LIT,false),Block.UPDATE_ALL);l.scheduleTick(p,this,2+r.nextInt(5));
        l.playSound(null,p,NovelRegistry.WARD_FLICKER.get(),net.minecraft.sounds.SoundSource.BLOCKS,.5F,.9F+r.nextFloat()*.2F);
    }
    /** A dropped tube catches again, and sometimes stutters out once more before it holds. */
    @Override public void tick(BlockState s,net.minecraft.server.level.ServerLevel l,BlockPos p,net.minecraft.util.RandomSource r){
        if(s.getValue(KIND)!=Kind.LIGHT)return;
        if(!s.getValue(LIT)){l.setBlock(p,s.setValue(LIT,true),Block.UPDATE_ALL);if(r.nextInt(5)<2)l.scheduleTick(p,this,2+r.nextInt(3));}
        else{l.setBlock(p,s.setValue(LIT,false),Block.UPDATE_ALL);l.scheduleTick(p,this,1+r.nextInt(3));}
    }
    /** The hum of the tubes, heard close to a lit light. Client-side, like a portal's. */
    @Override public void animateTick(BlockState s,net.minecraft.world.level.Level l,BlockPos p,net.minecraft.util.RandomSource r){
        if(s.getValue(KIND)==Kind.LIGHT&&s.getValue(LIT)&&r.nextInt(2)==0)
            l.playLocalSound(p.getX()+.5,p.getY()+.7,p.getZ()+.5,NovelRegistry.WARD_HUM.get(),net.minecraft.sounds.SoundSource.BLOCKS,.22F,.96F+r.nextFloat()*.08F,false);
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return SHAPES.get(s.getValue(KIND)).get(s.getValue(FACING));}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACING)));}
    public static BlockState of(Kind k,Direction d){return NovelRegistry.WARD_FIXTURE.get().defaultBlockState().setValue(KIND,k).setValue(FACING,d);}
    public static BlockState of(Kind k){return of(k,Direction.NORTH);}
}
