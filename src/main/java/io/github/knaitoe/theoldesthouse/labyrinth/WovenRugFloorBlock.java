package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * 0.4.846: the floor under a chair or a table that stands on a rug, with the rug's pattern going on over it. A cell holds the rug or
 * what stands on it, and under every pair of legs there had been a square hole down to the boards. Drawn by tools/draw_woven_rugs.py.
 */
public final class WovenRugFloorBlock extends Block {
    public static final MapCodec<WovenRugFloorBlock> CODEC=simpleCodec(WovenRugFloorBlock::new);
    /** The rugs something on legs stands on. Each is let into the floor of its own room. */
    public static final EnumProperty<WovenRugBlock.Weave> WEAVE=EnumProperty.create("weave",WovenRugBlock.Weave.class,
        WovenRugBlock.Weave.HOTEL_DINING,WovenRugBlock.Weave.HOTEL_MUSIC,WovenRugBlock.Weave.PARLOR,WovenRugBlock.Weave.HOME_WHEEL,WovenRugBlock.Weave.ZAMPANO_STUDY,
        WovenRugBlock.Weave.LUNCH,WovenRugBlock.Weave.RAG,WovenRugBlock.Weave.HEARTH);
    /** Whether the rug ends on a side, as on its own pieces. */
    public static final BooleanProperty NORTH=WovenRugBlock.NORTH,EAST=WovenRugBlock.EAST,SOUTH=WovenRugBlock.SOUTH,WEST=WovenRugBlock.WEST;
    public WovenRugFloorBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(WEAVE,WovenRugBlock.Weave.HOTEL_DINING).setValue(NORTH,false).setValue(EAST,false).setValue(SOUTH,false).setValue(WEST,false));}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    /** 0.4.854: its border stays on the outside where the rug is turned with its hall. */
    @Override protected BlockState rotate(BlockState s,net.minecraft.world.level.block.Rotation r){var out=s;for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL)out=out.setValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(r.rotate(side)),s.getValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(side)));return out;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(WEAVE,NORTH,EAST,SOUTH,WEST);}
    /** The piece at x,z of a rug let into the floor, level with it, from x0,z0 to x1,z1. */
    public static BlockState piece(WovenRugBlock.Weave weave,int x,int z,int x0,int z0,int x1,int z1){
        return WovenRugs.FLOOR.get().defaultBlockState().setValue(WEAVE,weave).setValue(NORTH,z==z0).setValue(EAST,x==x1).setValue(SOUTH,z==z1).setValue(WEST,x==x0);
    }
    /** For the rug that covers x0,z0 to x1,z1 at height y in the place that stands at b, once everything has been set down on it. */
    public static void goOn(ServerLevel l,BlockPos b,WovenRugBlock.Weave weave,int x0,int y,int z0,int x1,int z1){
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)if(!BuildBlocks.state(l,b.offset(x,y,z)).is(WovenRugs.RUG.get()))
            BuildBlocks.set(l,b.offset(x,y-1,z),piece(weave,x,z,x0,z0,x1,z1),UPDATE_CLIENTS|UPDATE_KNOWN_SHAPE);
    }
}
