package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;

/**
 * 0.4.827 (docs/SKY_0_4_827.md), the edge of the Goatman's woods, which stand in a room deep in the House. It used to be a wall painted in
 * bands of dusk, and a flat lid. This one stops a body and the light as they did, and there is nothing to see of it, not even an outline
 * under the eye: the sky behind it is drawn on each reader's own screen (GoatmanClient).
 */
public class OpenSkyBlock extends Block {
    public static final MapCodec<OpenSkyBlock> CODEC=simpleCodec(OpenSkyBlock::new);
    public OpenSkyBlock(Properties p){super(p);}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.INVISIBLE;}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return Shapes.empty();}
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return Shapes.block();}
    /** Whatever stands against it shows no face on that side, and nothing past it is looked for. */
    @Override protected VoxelShape getOcclusionShape(BlockState s,BlockGetter l,BlockPos p){return Shapes.block();}
    @Override protected boolean propagatesSkylightDown(BlockState s,BlockGetter l,BlockPos p){return false;}
    /** The ground runs out under the sky and not to the foot of a wall, so no shade lies along it. */
    @Override protected float getShadeBrightness(BlockState s,BlockGetter l,BlockPos p){return 1;}
}
