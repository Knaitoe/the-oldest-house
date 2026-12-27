package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.*;

/**
 * One of the four blocks the table of the sitting is made of. 0.4.843: each stands on the leg at its own corner of the whole table, with a rail from leg to leg at either
 * end and one down the middle, so that nobody's knees meet wood. They had stood on four legs each. A table in a world that has one keeps all its legs.
 */
public final class SeanceTableBlock extends Block {
    public static final MapCodec<SeanceTableBlock> CODEC=simpleCodec(SeanceTableBlock::new);
    public enum Corner implements StringRepresentable { ALL,NORTH_WEST,NORTH_EAST,SOUTH_WEST,SOUTH_EAST;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}}
    public static final EnumProperty<Corner> CORNER=EnumProperty.create("corner",Corner.class);
    private static final Map<Corner,VoxelShape> SHAPES=new EnumMap<>(Corner.class);
    static {
        var top=box(0,14,0,16,16,16);
        SHAPES.put(Corner.ALL,Shapes.or(top,box(1,0,1,3,14,3),box(13,0,1,15,14,3),box(1,0,13,3,14,15),box(13,0,13,15,14,15),box(3,3,1.5,13,5,2.5),box(3,3,13.5,13,5,14.5)));
        for(boolean west:new boolean[]{true,false})for(boolean north:new boolean[]{true,false}){
            int x=west?1:13,z=north?1:13;
            SHAPES.put(corner(west,north),Shapes.or(top,box(x,0,z,x+2,14,z+2),box(x+.5,3,north?3:0,x+1.5,5,north?16:13),box(west?2.5:0,3,north?15:0,west?16:13.5,5,north?16:1)));
        }
    }
    public SeanceTableBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(CORNER,Corner.ALL));}
    private static Corner corner(boolean west,boolean north){return north?west?Corner.NORTH_WEST:Corner.NORTH_EAST:west?Corner.SOUTH_WEST:Corner.SOUTH_EAST;}
    /** The quarter of the table that lies to the west or the east, the north or the south of its middle. */
    public static BlockState quarter(boolean west,boolean north){return ClassicsRegistry.TABLE.get().defaultBlockState().setValue(CORNER,corner(west,north));}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(CORNER);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return SHAPES.get(s.getValue(CORNER));}
}
