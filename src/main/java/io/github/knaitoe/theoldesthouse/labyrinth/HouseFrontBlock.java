package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * 0.4.838: what is let into the walls of the houses the House's doors stand in out of doors (docs/ARRIVAL_HOUSES_0_4_838.md), drawn by
 * tools/draw_house_fronts.py: windows two cells high and shut for good, a small square one, a vent for a gable, and the leaf of a big door, two
 * wide and three high; and the painted boards round them. A piece looks toward FACING; behind each it is as closed as any wall, for what lies there is the hall somebody came from.
 */
public final class HouseFrontBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<HouseFrontBlock> CODEC=simpleCodec(HouseFrontBlock::new);
    /** LEAF_LEFT is the leaf at the left hand of whoever stands before the door; its cells are counted from its outer edge (A, B) and from the ground up. POST and BEAM are painted boards, the grain upright or along. */
    public enum Kind implements StringRepresentable {
        BLIND_LOW,BLIND_HIGH,CURTAIN_LOW,CURTAIN_HIGH,SHUT_LOW,SHUT_HIGH,BOARDED_LOW,BOARDED_HIGH,SQUARE,VENT,
        LEAF_LEFT_A0,LEAF_LEFT_A1,LEAF_LEFT_A2,LEAF_LEFT_B0,LEAF_LEFT_B1,LEAF_LEFT_B2,LEAF_RIGHT_A0,LEAF_RIGHT_A1,LEAF_RIGHT_A2,LEAF_RIGHT_B0,LEAF_RIGHT_B1,LEAF_RIGHT_B2,POST,BEAM;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    /** The paint: a window's casing and a door's boards. GRAY has none left. */
    public enum Coat implements StringRepresentable {
        WHITE,GREEN,BROWN,GRAY;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public static final EnumProperty<Coat> COAT=EnumProperty.create("coat",Coat.class);
    public HouseFrontBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.BLIND_LOW).setValue(COAT,Coat.WHITE).setValue(FACING,Direction.NORTH));}
    public static BlockState of(Kind kind,Coat coat,Direction facing){return LiteraryRegistry.HOUSE_FRONT.get().defaultBlockState().setValue(KIND,kind).setValue(COAT,coat).setValue(FACING,facing);}
    static BlockState post(Coat coat){return of(Kind.POST,coat,Direction.NORTH);}
    static BlockState beam(Coat coat){return of(Kind.BEAM,coat,Direction.NORTH);}
    /** The upper half of a window whose lower half this is. */
    static Kind above(Kind low){return switch(low){case BLIND_LOW->Kind.BLIND_HIGH;case CURTAIN_LOW->Kind.CURTAIN_HIGH;case SHUT_LOW->Kind.SHUT_HIGH;case BOARDED_LOW->Kind.BOARDED_HIGH;default->low;};}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,COAT,FACING);}
}
