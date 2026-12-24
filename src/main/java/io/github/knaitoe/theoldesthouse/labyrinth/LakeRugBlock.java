package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** 0.4.830: a rug in the drowned house, laid into its boards: one rug whatever its size, with a border along every side where it ends. */
public final class LakeRugBlock extends Block {
    public static final MapCodec<LakeRugBlock> CODEC=simpleCodec(LakeRugBlock::new);
    public enum Tone implements StringRepresentable {
        GREEN,RED,BLUE;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    /** Named as the kinds of a fitting are, so that all three can be cut and laid at home (StoryPieces). */
    public static final EnumProperty<Tone> TONE=EnumProperty.create("kind",Tone.class);
    /** Whether the rug ends on a side. */
    public static final BooleanProperty NORTH=PipeBlock.NORTH,EAST=PipeBlock.EAST,SOUTH=PipeBlock.SOUTH,WEST=PipeBlock.WEST;
    public LakeRugBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(TONE,Tone.GREEN).setValue(NORTH,true).setValue(EAST,true).setValue(SOUTH,true).setValue(WEST,true));}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(TONE,NORTH,EAST,SOUTH,WEST);}
    static BlockState of(Tone tone,boolean north,boolean east,boolean south,boolean west){
        return LakeHouseRegistry.RUG.get().defaultBlockState().setValue(TONE,tone).setValue(NORTH,north).setValue(EAST,east).setValue(SOUTH,south).setValue(WEST,west);
    }
    private boolean goesOn(BlockState s,BlockState beside){return beside.is(this)&&beside.getValue(TONE)==s.getValue(TONE);}
    private BlockState joined(BlockState s,LevelReader l,BlockPos at){for(var d:Direction.Plane.HORIZONTAL)s=s.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d),!goesOn(s,l.getBlockState(at.relative(d))));return s;}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){return joined(defaultBlockState(),c.getLevel(),c.getClickedPos());}
    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState beside,LevelAccessor l,BlockPos at,BlockPos from){return d.getAxis().isHorizontal()?s.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d),!goesOn(s,beside)):s;}
    @Override protected BlockState rotate(BlockState s,Rotation r){
        var out=s;for(var d:Direction.Plane.HORIZONTAL)out=out.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(r.rotate(d)),s.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d)));return out;
    }
    @Override protected BlockState mirror(BlockState s,Mirror m){
        var out=s;for(var d:Direction.Plane.HORIZONTAL)out=out.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(m.mirror(d)),s.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d)));return out;
    }
}
