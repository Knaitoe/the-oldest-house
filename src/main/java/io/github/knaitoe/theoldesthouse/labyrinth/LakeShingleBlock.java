package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** 0.4.830: a course of the drowned house's roof. What sinks out of the lake lies thickest toward the ridge, so that from the raft a roof can be told from the bottom. */
public final class LakeShingleBlock extends StairBlock {
    public static final MapCodec<LakeShingleBlock> CODEC=simpleCodec(LakeShingleBlock::new);
    /** How much has settled on it: none to speak of, a film, a coat with moss in it. */
    public static final IntegerProperty COAT=IntegerProperty.create("coat",0,2);
    public LakeShingleBlock(Properties p){super(Blocks.DEEPSLATE_TILES.defaultBlockState(),p);registerDefaultState(defaultBlockState().setValue(COAT,0));}
    @Override public MapCodec<LakeShingleBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(COAT);}
}
