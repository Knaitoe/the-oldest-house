package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * 0.4.769 (the owner: "This needs to be turned into an actual rug."): the kitchen's rug, laid as part of the floor. The runner
 * fittings around the table were each a little mat with its own border; this is one rug under the table and all four chairs, a
 * block of floor for each of its cells, nine east to west by five north to south. Each cell shows its own share of the one rug on
 * top and the kitchen's linoleum on every other face, so the rug lies flush under every leg. Drawn by tools/house_read_rug_art.py.
 */
public final class HouseReadRug extends Block {
    public static final MapCodec<HouseReadRug> CODEC=simpleCodec(HouseReadRug::new);
    public static final int WIDE=9,DEEP=5;
    /** Which share of the rug this block shows: the north row first, west to east. */
    public static final IntegerProperty CELL=IntegerProperty.create("cell",0,WIDE*DEEP-1);
    public HouseReadRug(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(CELL,0));}
    /** The cell a column east of the rug's west edge and a row south of its north edge. */
    public static BlockState cell(int east,int south){return HouseReadRegistry.KITCHEN_RUG.get().defaultBlockState().setValue(CELL,south*WIDE+east);}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(CELL);}
}
