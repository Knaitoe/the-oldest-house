package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.839: what hangs on the back walls of Drisking's shops and stands against them (BorrascaShops), drawn by tools/draw_borrasca_backs.py: a
 * steel door that is kept shut, in two halves, and the caged lamp over it; the electric meter and the conduit it stands on; the gutter along
 * the edge of a flat roof, its outlet, the downspout and its foot; the diner's kitchen vent; trash cans, crates of empties, kegs and a pallet on
 * its edge. Each looks away from the wall it is on.
 */
public final class BorrascaBackBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<BorrascaBackBlock> CODEC=simpleCodec(BorrascaBackBlock::new);
    public enum Kind implements StringRepresentable {
        DOOR,DOOR_TOP,LAMP,METER,CONDUIT,DOWNSPOUT,DOWNSPOUT_FOOT,GUTTER,GUTTER_OUTLET,VENT,TRASH_CAN,CRATES,KEG,PALLET;
        @Override public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final EnumProperty<Kind> KIND=EnumProperty.create("kind",Kind.class);
    public BorrascaBackBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KIND,Kind.DOOR));}
    public static BlockState of(Kind kind,Direction facing){return BorrascaRegistry.BACK.get().defaultBlockState().setValue(KIND,kind).setValue(FACING,facing);}
    public static boolean is(BlockState s,Kind kind){return s.is(BorrascaRegistry.BACK.get())&&s.getValue(KIND)==kind;}
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,KIND);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        var f=s.getValue(FACING);
        return switch(s.getValue(KIND)){
            case DOOR,DOOR_TOP->MarshBlock.turned(f,0,0,13,16,16,16);
            case LAMP->MarshBlock.turned(f,5,2,10,11,12,16);
            case METER->MarshBlock.turned(f,4,0,11,12,14,16);
            case CONDUIT->MarshBlock.turned(f,6,0,13,10,16,16);
            case DOWNSPOUT->MarshBlock.turned(f,6,0,12,10,16,16);
            case DOWNSPOUT_FOOT->Shapes.or(MarshBlock.turned(f,6,1,9,10,16,16),MarshBlock.turned(f,4,0,2,12,2,11));
            case GUTTER->MarshBlock.turned(f,0,11,11,16,15,16);
            case GUTTER_OUTLET->Shapes.or(MarshBlock.turned(f,0,11,11,16,15,16),MarshBlock.turned(f,6,0,12,10,11,16));
            case VENT->MarshBlock.turned(f,0,4,10,16,15,16);
            case TRASH_CAN->Block.box(2,0,2,14,14,14);
            case CRATES->MarshBlock.turned(f,1,0,4,16,14,15);
            case KEG->Block.box(2.5,0,2.5,13.5,15,13.5);
            case PALLET->MarshBlock.turned(f,0,0,11,16,15,16);
        };
    }
    /** What stands on the ground is walked round; what hangs on the wall is reached past. */
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return switch(s.getValue(KIND)){case TRASH_CAN,CRATES,KEG,PALLET->getShape(s,l,p,c);default->Shapes.empty();};
    }
}
