package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.core.*;
import net.minecraft.sounds.*;
import net.minecraft.util.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

/**
 * 0.4.827, the living room of the elk and the fan (ElkFanRoom, docs/FAN_ROOM_0_4_827.md): its fittings, drawn facing north by
 * tools/draw_elk_fan_room.py. What stands in a wall or hangs on one faces away from it, into the room.
 * <ul>
 * <li>WINDOW: a pair of tall sash windows in the wall: the left one's foot, middle and head as it is looked at (0 to 2), the right one's
 * (3 to 5). CURTAIN: one curtain drawn back beside the window: hem, folds, heading (0 to 2), the other side's (3 to 5). ROD: the rod between
 * the two, over the window.</li>
 * <li>MANTEL: the oak shelf over the fire, its left end, middle and right end (0 to 2). GRATE: the fire basket, burning low.</li>
 * <li>CASING: the oak boards round an opening in the wall: left side, right side, left corner, head, right corner (0 to 4). SCONCE: a wall lamp
 * under a parchment shade.</li>
 * </ul>
 */
public final class ElkFanBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<ElkFanBlock> CODEC=simpleCodec(ElkFanBlock::new);
    public enum Kind implements StringRepresentable {
        WINDOW,CURTAIN,ROD,MANTEL,GRATE,CASING,SCONCE;
        public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final IntegerProperty STAGE=IntegerProperty.create("stage",0,5);
    private static final Map<BlockState,VoxelShape> SHAPES=new java.util.concurrent.ConcurrentHashMap<>();
    public ElkFanBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.WINDOW).setValue(STAGE,0));}
    public static BlockState of(Kind kind,Direction facing,int stage){return ElkFanRegistry.FITTING.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing).setValue(STAGE,stage);}
    public static boolean is(BlockState s,Kind kind){return s.is(ElkFanRegistry.FITTING.get())&&s.getValue(KIND)==kind;}
    static int light(BlockState s){return switch(s.getValue(KIND)){case GRATE->10;case SCONCE->9;default->0;};}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND,STAGE);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return SHAPES.computeIfAbsent(s,k->{
            var f=k.getValue(FACING);
            return switch(k.getValue(KIND)){
                case WINDOW->Shapes.block();
                case CURTAIN->MarshBlock.turned(f,0,k.getValue(STAGE)%3==0?1:0,12.75,16,16,16);
                case ROD->MarshBlock.turned(f,0,13,13,16,15,16);
                case MANTEL->MarshBlock.turned(f,0,10,6,16,16,16);
                case GRATE->MarshBlock.turned(f,0,0,3,16,7,13);
                case CASING->switch(k.getValue(STAGE)){case 0->MarshBlock.turned(f,0,0,15,3,16,16);case 1->MarshBlock.turned(f,13,0,15,16,16,16);case 2->MarshBlock.turned(f,0,0,14.75,3.5,3.5,16);
                    case 4->MarshBlock.turned(f,12.5,0,14.75,16,3.5,16);default->MarshBlock.turned(f,0,0,14.75,16,3.5,16);};
                case SCONCE->MarshBlock.turned(f,5,4.5,8,11,14,16);
            };
        });
    }
    /** Nothing hung on a wall stops a body: whoever comes off the ladder toward the fire slides down to the hearth past the shelf. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return switch(s.getValue(KIND)){case WINDOW,GRATE->getShape(s,l,p,c);default->Shapes.empty();};
    }
    /** But what stands on the shelf over the fire is held by it. */
    @Override protected VoxelShape getBlockSupportShape(BlockState s,BlockGetter l,BlockPos p){return getShape(s,l,p,CollisionContext.empty());}
    @Override public void animateTick(BlockState s,Level l,BlockPos at,RandomSource r){
        if(s.getValue(KIND)==Kind.GRATE&&r.nextInt(12)==0)l.playLocalSound(at.getX()+.5,at.getY()+.4,at.getZ()+.5,SoundEvents.CAMPFIRE_CRACKLE,SoundSource.BLOCKS,.45F+r.nextFloat()*.2F,.7F+r.nextFloat()*.4F,false);
    }

    /** The carpet, laid in the floor level with the boards: plain in the middle; at an edge its border runs along the side it faces, at a corner along that side and the next clockwise. */
    public static final class Carpet extends HorizontalDirectionalBlock {
        public static final MapCodec<Carpet> CODEC=simpleCodec(Carpet::new);
        public enum Part implements StringRepresentable {
            MIDDLE,EDGE,CORNER;
            public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
        }
        public static final EnumProperty<Part> PART=EnumProperty.create("part",Part.class);
        public Carpet(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(PART,Part.MIDDLE));}
        /** The piece of a carpet that runs from (x0,z0) to (x1,z1) which lies at (x,z). */
        public static BlockState at(int x,int z,int x0,int z0,int x1,int z1){
            var s=ElkFanRegistry.CARPET.get().defaultBlockState();boolean n=z==z0,e=x==x1,so=z==z1,w=x==x0;
            if(!n&&!e&&!so&&!w)return s;
            boolean corner=(n||so)&&(e||w);
            var facing=corner?n&&e?Direction.NORTH:e?Direction.EAST:so?Direction.SOUTH:Direction.WEST:n?Direction.NORTH:e?Direction.EAST:so?Direction.SOUTH:Direction.WEST;
            return s.setValue(PART,corner?Part.CORNER:Part.EDGE).setValue(FACING,facing);
        }
        @Override protected MapCodec<Carpet> codec(){return CODEC;}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,PART);}
    }
}
