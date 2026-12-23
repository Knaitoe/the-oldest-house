package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.830: the light a flashlight, a lamp in the hand or a car's headlamps throw where they point; {@link HeldLights} hangs it and moves it.
 * There is nothing to see or touch, and anything may be put where it is, as with the game's own light. But it looks after itself: once a
 * second it asks whether anybody still holds it, and if nobody does (the server fell over in the middle of a hunt, or the ground was away
 * when its holder put it out) it goes out, and leaves the air or the water it was hung in. The Lamp's own beam does the same (BikeBeamBlock).
 */
public final class HeldLightBlock extends Block implements SimpleWaterloggedBlock {
    public static final MapCodec<HeldLightBlock> CODEC=simpleCodec(HeldLightBlock::new);
    public static final IntegerProperty LEVEL=IntegerProperty.create("level",1,15);
    public static final BooleanProperty WATERLOGGED=BlockStateProperties.WATERLOGGED;
    /** Ticks between its checks. */
    public static final int CHECK=20;
    public HeldLightBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(LEVEL,15).setValue(WATERLOGGED,false));}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(LEVEL,WATERLOGGED);}
    static BlockState of(int level,boolean wet){return LiteraryRegistry.HELD_LIGHT.get().defaultBlockState().setValue(LEVEL,Math.clamp(level,1,15)).setValue(WATERLOGGED,wet);}
    /** What it was hung in: still water, or air. */
    static BlockState without(BlockState s){return s.getValue(WATERLOGGED)?Blocks.WATER.defaultBlockState():Blocks.AIR.defaultBlockState();}
    @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.INVISIBLE;}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return Shapes.empty();}
    @Override protected boolean propagatesSkylightDown(BlockState s,BlockGetter l,BlockPos p){return s.getFluidState().isEmpty();}
    @Override protected float getShadeBrightness(BlockState s,BlockGetter l,BlockPos p){return 1F;}
    @Override protected FluidState getFluidState(BlockState s){return s.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(s);}
    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState n,LevelAccessor l,BlockPos p,BlockPos q){
        if(s.getValue(WATERLOGGED))l.scheduleTick(p,Fluids.WATER,Fluids.WATER.getTickDelay(l));
        return super.updateShape(s,d,n,l,p,q);
    }
    @Override protected void onPlace(BlockState s,Level l,BlockPos at,BlockState old,boolean moved){if(!old.is(this))l.scheduleTick(at,this,CHECK);}
    @Override protected void tick(BlockState s,ServerLevel l,BlockPos at,RandomSource r){
        if(HeldLights.held(l,at))l.scheduleTick(at,this,CHECK);else l.setBlock(at,without(s),Block.UPDATE_CLIENTS);
    }
}
