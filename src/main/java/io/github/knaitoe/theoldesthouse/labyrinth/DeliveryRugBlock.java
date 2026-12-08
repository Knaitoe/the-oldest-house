package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Delivery Passage's rug (the owner, 8 December: "the rug is fucked up"): the room's rug was sixteen little rugs, each with its
 * own border. It is one rug, four blocks by four, laid flat on the floor; each block shows its own share of the one picture on top
 * and the edge of the rug on its sides. Drawn by tools/draw_december_halls.py.
 */
public final class DeliveryRugBlock extends Block {
    public static final MapCodec<DeliveryRugBlock> CODEC=simpleCodec(DeliveryRugBlock::new);
    public static final int WIDE=4,DEEP=4;
    /** Which share of the rug this block shows: the north row first, west to east. */
    public static final IntegerProperty CELL=IntegerProperty.create("cell",0,WIDE*DEEP-1);
    private static final VoxelShape FLAT=box(0,0,0,16,1,16);
    public DeliveryRugBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(CELL,0));}
    /** The cell a column east of the rug's west edge and a row south of its north edge. */
    public static BlockState cell(int east,int south){return OrdinaryHallRegistry.RUG.get().defaultBlockState().setValue(CELL,south*WIDE+east);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){return FLAT;}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(CELL);}
}
