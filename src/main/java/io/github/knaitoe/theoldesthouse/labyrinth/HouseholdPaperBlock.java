package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * The household's wallpaper (0.4.49). 0.4.848: the course over the floor has a baseboard and the one under the ceiling a picture rail and a
 * cornice, both in the wall's own block, so that they go round every corner. What stands from before has neither.
 */
public final class HouseholdPaperBlock extends Block {
    public static final MapCodec<HouseholdPaperBlock> CODEC=simpleCodec(HouseholdPaperBlock::new);
    public enum Course implements StringRepresentable {
        MIDDLE,FOOT,HEAD;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Course> COURSE=EnumProperty.create("course",Course.class);
    public HouseholdPaperBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(COURSE,Course.MIDDLE));}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(COURSE);}
}
