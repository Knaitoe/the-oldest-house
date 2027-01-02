package io.github.knaitoe.theoldesthouse.house;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/**
 * 0.4.855 (docs/LAID_THE_RIGHT_WAY_0_4_855.md): a whole block whose picture runs one way: a runner between its borders, a track let into a floor, the line along a road's edge, boards. It knows which way it was laid, and turns with its hall
 * where that is laid behind a door that looks another way. Laid to the north it lies as it is drawn, which is how every one of them lies in worlds from before.
 */
public final class LaidBlock extends Block {
    public static final MapCodec<LaidBlock> CODEC=simpleCodec(LaidBlock::new);
    public static final DirectionProperty LAID=DirectionProperty.create("laid",Direction.Plane.HORIZONTAL);
    public LaidBlock(BlockBehaviour.Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(LAID,Direction.NORTH));}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(LAID);}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(LAID,r.rotate(s.getValue(LAID)));}
}
