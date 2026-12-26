package io.github.knaitoe.theoldesthouse.labyrinth;

import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.837: a way in that is closed on every side, of the place's own making: the dock behind the station's hatch, the back of the night coach and, since
 * 0.4.838, the passage behind the dock the space course starts from. Behind
 * every other place's entry door the hall somebody came from is laid whole, fifteen blocks wide, nine high and seventeen long (ArrivalHouses says what it
 * stands in); out in space, and on a road, that was a great box of siding stuck to the back of a thing half its size. In these three only the stretch
 * that can be seen through the open door is laid, inside the place's own walls.
 */
final class OwnEntrance {
    private OwnEntrance(){}
    /** How many blocks out of the door the way in goes, its end wall standing in the next; and how far to either side of the door the hall is laid in it. */
    static final int DEPTH=6,HALF_WIDTH=2;

    /** How high over the door's foot the hall is laid in this door's own way in; -1 where there is none: anywhere else, and where the place was built before it had one. */
    static int top(ServerLevel l,@Nullable LabyrinthPlace place,LabyrinthData.Door entry){
        var end=l.getBlockState(entry.lower.relative(entry.facing,DEPTH+1));
        if(place==LabyrinthPlace.TETHER&&TetherBlock.is(end,TetherBlock.Kind.PANEL))return 3;
        if(place==LabyrinthPlace.STARWARD&&TetherBlock.is(end,TetherBlock.Kind.DOCK_WALL))return 3;
        if(place==LabyrinthPlace.UNTIL_EVENING&&LowryBlock.is(end,LowryBlock.Kind.PANEL))return 2;
        return -1;
    }

    /** Where whoever stood at {@code at}, before the other door, is set down: there, or as near to it as these walls let a body stand. */
    static Vec3 within(Vec3 at,LabyrinthData.Door entry){
        Direction out=entry.facing,side=out.getClockWise();var foot=Vec3.atBottomCenterOf(entry.lower);var r=at.subtract(foot);
        double k=Mth.clamp(r.x*out.getStepX()+r.z*out.getStepZ(),1,DEPTH-.5),s=Mth.clamp(r.x*side.getStepX()+r.z*side.getStepZ(),-1.15,1.15);
        return foot.add(out.getStepX()*k+side.getStepX()*s,Mth.clamp(r.y,0,1),out.getStepZ()*k+side.getStepZ()*s);
    }
}
