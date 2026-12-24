package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.830: where everybody is in each of the People Lights house's darks (PeopleLights.sleepAll), from the house's base: up on the loft, in the bedroom, in the foyer when they
 * are back from the hospital, and in the kitchen on the morning Stan's truck comes. The first place of each is Mark's, in a bed his own side of it; three friends' come after it.
 * <p>
 * Both sides know them. The server sets a reader there once it is dark. Whoever sees them asleep draws them by it (client.PeopleLightsSleep): the game lays a sleeper along the
 * bed they are in, and here they are in none it knows of, so they all lay to the west of where they were, sunk into the boards.
 */
public final class PeopleLightsRest {
    private PeopleLightsRest(){}
    /**
     * Where a reader is, which for somebody asleep is where their head lies; the way it points, or null if they wake on their feet; which way they look when they open their
     * eyes; and where they get up to, or null if that is where they are.
     */
    public record Place(Vec3 at,@Nullable Direction head,float yaw,float pitch,@Nullable Place up){
        /** Beside the bed, looking down at the other side of it. They got up on top of it, and looked over whoever was in it. */
        Place gettingUp(double x,double z,float yaw,float pitch){return new Place(at,head,this.yaw,this.pitch,new Place(new Vec3(x,Math.floor(at.y),z),null,yaw,pitch,null));}
        Place stayingIn(){return new Place(at,head,yaw,pitch,null);}
        Place onTheirFeet(){return up==null?this:up;}
    }
    /** The tops of the air mattress and of the bed. */
    public static final double MATTRESS=3/16D,BED=10/16D;
    private static Place lying(double x,double y,double z,Direction head,float yaw,float pitch){return new Place(new Vec3(x,y,z),head,yaw,pitch,null);}
    private static Place standing(double x,double z,float yaw){return new Place(new Vec3(x,0,z),null,yaw,0,null);}
    /** Mark on the left of the mattress, looking across at the other side of it; the others in a row on the boards behind him, looking the same way. */
    public static final List<Place> LOFT=List.of(lying(.45,PeopleLightsSite.LOFT+MATTRESS,-14.5,Direction.WEST,0,5).gettingUp(1.2,-15.6,21,32),
        lying(.5,PeopleLightsSite.LOFT,-16.4,Direction.WEST,0,5),lying(.5,PeopleLightsSite.LOFT,-17.6,Direction.WEST,0,5),lying(.5,PeopleLightsSite.LOFT,-18.8,Direction.WEST,0,5));
    /** Mark on the right of the bed, looking at her side of it; two of the others between the bed and the wall and one at its foot, looking at the door. */
    public static final List<Place> BEDROOM=List.of(lying(-2.5,BED,-24.5,Direction.NORTH,90,15).gettingUp(-1.6,-23.5,117,22),
        lying(-.5,0,-24.4,Direction.NORTH,0,0),lying(.5,0,-24.4,Direction.NORTH,13,0),lying(-4.5,0,-22.4,Direction.WEST,-65,0));
    /** The last morning's: Mark does not get up. */
    public static final List<Place> TO_THE_LAST=List.of(BEDROOM.get(0).stayingIn(),BEDROOM.get(1),BEDROOM.get(2),BEDROOM.get(3));
    /** Inside the front door, all looking at her in her chair. */
    public static final List<Place> FOYER=List.of(standing(.5,-6.5,-112),standing(.5,-7.5,-101),standing(.5,-8.5,-90),standing(.5,-9.5,-79));
    /** Behind her at the side door, clear of the counter. */
    public static final List<Place> KITCHEN=List.of(standing(4.5,-16.5,-90),standing(3.5,-16.5,-90),standing(2.5,-16.5,-90),standing(1.5,-16.5,-90));
    /** The way the head of somebody who lies at this spot points, or null where nobody lies. */
    @Nullable public static Direction head(Vec3 rel){
        for(var places:List.of(LOFT,BEDROOM))for(var p:places)if(p.at().distanceToSqr(rel)<.04)return p.head();
        return null;
    }
}
