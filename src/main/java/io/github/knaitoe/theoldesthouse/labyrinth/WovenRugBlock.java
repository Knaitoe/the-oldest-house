package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * 0.4.846: a rug, a runner or a mat on a story's floor, one piece whatever its size, with a border along every side where it ends. They
 * had been squares of the game's wool. Each story has a weave of its own. Drawn by tools/draw_woven_rugs.py.
 */
public final class WovenRugBlock extends CarpetBlock {
    public static final MapCodec<WovenRugBlock> CODEC=simpleCodec(WovenRugBlock::new);
    public enum Weave implements StringRepresentable {
        PARLOR, HOTEL_DINING, HOTEL_MUSIC, HOTEL_RED, HOTEL_BLUE, HOTEL_BATH, CORNER, DEN, SLEEP_BATH, SLEEP_STARS, SLEEP_ROSES, SLEEP_HALL, CLAP,
        CABIN, NURSERY, WARD, CORRIDOR, AISLE, ZAMPANO_HALL, ZAMPANO_STUDY, ZAMPANO_MAT, RANGER, TREEHOUSE, HOME_WHEEL, HOME_BRAID,
        HOME_MOSS, HOME_TEAL, EARL, CAMP_BROWN, CAMP_GRAY, LANDING_BROWN, LANDING_GREEN, STATION, STUDIO, COT, CREW, HOUSEHOLD, DREAM,
        TRAILER_BATH, AWNING_DINER, AWNING_ANTIQUES, AWNING_STATION, AWNING_DOCTOR, AWNING_DRUG, AWNING_BAR, FLAT, LUNCH, RAG, HEARTH,
        MANOR_HALL, MANOR_LANDING, MANOR_LOFT, MANOR_GALLERY;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Weave> WEAVE=EnumProperty.create("weave",Weave.class);
    /** Whether the rug ends on a side. */
    public static final BooleanProperty NORTH=PipeBlock.NORTH,EAST=PipeBlock.EAST,SOUTH=PipeBlock.SOUTH,WEST=PipeBlock.WEST;
    public WovenRugBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(WEAVE,Weave.values()[0]).setValue(NORTH,true).setValue(EAST,true).setValue(SOUTH,true).setValue(WEST,true));}
    @Override public MapCodec<? extends CarpetBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(WEAVE,NORTH,EAST,SOUTH,WEST);}
    /** A mat of one block, bound on all four sides. */
    public static BlockState mat(Weave weave){return WovenRugs.RUG.get().defaultBlockState().setValue(WEAVE,weave);}
    /** The piece at x,z of a rug that covers x0,z0 to x1,z1. */
    public static BlockState piece(Weave weave,int x,int z,int x0,int z0,int x1,int z1){
        return mat(weave).setValue(NORTH,z==z0).setValue(EAST,x==x1).setValue(SOUTH,z==z1).setValue(WEST,x==x0);
    }
    /** One rug at height y, from its northwest corner x0,z0 to its southeast one x1,z1. What stands on it is set down after it. */
    public static void lay(BiConsumer<BlockPos,BlockState> set,Weave weave,int x0,int y,int z0,int x1,int z1){
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)set.accept(new BlockPos(x,y,z),piece(weave,x,z,x0,z0,x1,z1));
    }
    /** The same in the place that stands at b. */
    public static void lay(ServerLevel l,BlockPos b,Weave weave,int x0,int y,int z0,int x1,int z1){
        lay((at,s)->BuildBlocks.set(l,b.offset(at),s,UPDATE_CLIENTS|UPDATE_KNOWN_SHAPE),weave,x0,y,z0,x1,z1);
    }
    @Override protected BlockState rotate(BlockState s,Rotation r){
        var out=s;for(var d:Direction.Plane.HORIZONTAL)out=out.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(r.rotate(d)),s.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d)));return out;
    }
    @Override protected BlockState mirror(BlockState s,Mirror m){
        var out=s;for(var d:Direction.Plane.HORIZONTAL)out=out.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(m.mirror(d)),s.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d)));return out;
    }
}
