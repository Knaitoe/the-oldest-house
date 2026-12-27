package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

/**
 * 0.4.848 (docs/STAIRCASE_ROOMS_0_4_848.md): the sash windows of the household's rooms, two blocks high and two or three wide, a piece to a
 * block, with their curtains drawn back inside the frame. A window looks toward FACING, into its room; left is the left hand of somebody
 * in there who looks out. Drawn by tools/draw_household_house.py.
 */
public final class HouseholdWindowBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<HouseholdWindowBlock> CODEC=simpleCodec(HouseholdWindowBlock::new);
    public enum Part implements StringRepresentable {
        LOW_LEFT,LOW_MIDDLE,LOW_RIGHT,HIGH_LEFT,HIGH_MIDDLE,HIGH_RIGHT;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public enum Curtain implements StringRepresentable {
        NONE,CHECK,ROSE,RED;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Part> PART=EnumProperty.create("part",Part.class);
    public static final EnumProperty<Curtain> CURTAIN=EnumProperty.create("curtain",Curtain.class);
    /** The sashes in the middle of the wall, with the sill and its apron below them, or the head of the frame over them. Drawn looking north. */
    private static final VoxelShape LOW=Shapes.or(Block.box(0,0,4,16,16,12),Block.box(0,0,0,16,1,4),Block.box(0,0,12,16,2,16)),HIGH=Shapes.or(Block.box(0,0,4,16,16,12),Block.box(0,15,0,16,16,4),Block.box(0,15,12,16,16,16));
    private static final java.util.Map<BlockState,VoxelShape> SHAPES=new java.util.concurrent.ConcurrentHashMap<>();
    public HouseholdWindowBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(PART,Part.LOW_LEFT).setValue(CURTAIN,Curtain.NONE).setValue(FACING,Direction.NORTH));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(PART,CURTAIN,FACING);}
    public static BlockState of(Part part,Curtain curtain,Direction facing){return HouseholdRoomsRegistry.WINDOW.get().defaultBlockState().setValue(PART,part).setValue(CURTAIN,curtain).setValue(FACING,facing);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){
        var known=SHAPES.get(s);if(known==null){known=LakeLandingBlock.turned(s.getValue(PART).ordinal()<Part.HIGH_LEFT.ordinal()?LOW:HIGH,s.getValue(FACING));SHAPES.put(s,known);}return known;
    }
    @Override protected VoxelShape getVisualShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){return Shapes.empty();}
}
