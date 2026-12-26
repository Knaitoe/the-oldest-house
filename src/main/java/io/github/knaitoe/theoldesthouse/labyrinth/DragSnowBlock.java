package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * The snow the father's leg has been dragged over (RabbitTrail; tools/draw_story_details.py): a furrow from the south edge of the block to
 * the north one, his boot beside it. 0.4.839: and where his trail bears off by a block, the two pieces of the bend: the one it goes off
 * from, toward the east or the west, and the one beside it, which it comes into from there.
 */
public final class DragSnowBlock extends Block {
    public enum Way implements StringRepresentable {
        STRAIGHT,TO_EAST,FROM_WEST,TO_WEST,FROM_EAST;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Way> WAY=EnumProperty.create("way",Way.class);

    public DragSnowBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(WAY,Way.STRAIGHT));}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(WAY);}
}
