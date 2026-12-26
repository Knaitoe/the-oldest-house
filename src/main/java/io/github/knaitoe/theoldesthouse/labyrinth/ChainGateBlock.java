package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.839: the gate in State Route's chain-link fence, drawn by tools/draw_state_route_art.py. It is a door in all but where it hangs:
 * between two posts of its own along the middle of its block, where the fence runs. A door's leaf stands at the edge of its block,
 * and this one had stood half a block behind the fence with a dark gap beside it. Open, the leaf stands out from its post the way
 * the gate faces, as a door's does.
 */
public final class ChainGateBlock extends DoorBlock {
    public ChainGateBlock(Properties p){super(BlockSetType.IRON,p);}

    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos at,CollisionContext c){
        var f=s.getValue(FACING);
        if(!s.getValue(OPEN))return WorkPrintBlock.box(f,0,0,7,16,16,9);
        boolean left=s.getValue(HINGE)==DoorHingeSide.LEFT;
        return Shapes.or(WorkPrintBlock.box(f,0,0,7,1.5,16,9),WorkPrintBlock.box(f,14.5,0,7,16,16,9),WorkPrintBlock.box(f,left?.5:14.5,0,-4.75,left?1.5:15.5,16,6.75));
    }
}
