package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;

/**
 * 0.4.848 (docs/STAIRCASE_ROOMS_0_4_848.md): the windows and the front doors of the other houses in the household's street, let into their
 * brick: two blocks by two, dark, or lit behind drawn curtains; a door is one block wide. They look toward FACING; left is the left hand of
 * somebody who looks at them from the street. Drawn by tools/draw_household_house.py.
 */
public final class HouseholdTerraceBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<HouseholdTerraceBlock> CODEC=simpleCodec(HouseholdTerraceBlock::new);
    public enum Kind implements StringRepresentable {
        DARK_LOW_LEFT,DARK_LOW_RIGHT,DARK_HIGH_LEFT,DARK_HIGH_RIGHT,LIT_LOW_LEFT,LIT_LOW_RIGHT,LIT_HIGH_LEFT,LIT_HIGH_RIGHT,DOOR_LOW,DOOR_HIGH;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public HouseholdTerraceBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(KIND,Kind.DARK_LOW_LEFT).setValue(FACING,Direction.NORTH));}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(KIND,FACING);}
    public static boolean lit(BlockState s){return s.getValue(KIND).name().startsWith("LIT");}
    public static BlockState of(Kind kind,Direction facing){return HouseholdRoomsRegistry.TERRACE.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
}
