package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.832: where a reader can get to on their own feet. A body a little under a block wide and 1.8 high goes from the middle of one cell to
 * the middle of the next against the blocks' real shapes: on the level, up onto whatever is no higher than a jump, down any drop, up and
 * down what can be climbed, and through water; never into lava. A door or a gate that opens by hand counts as open. Whoever hangs on a
 * ladder or swims gets over an edge no higher than they are; for a jump one has to stand on something.
 */
public final class OnFoot {
    /** Where somebody stands: the middle of a cell, at the height their feet are at. */
    public record Spot(int x,int z,double y) {
        public double distance(double px,double py,double pz){return Math.sqrt(Mth.square(x+.5-px)+Mth.square(y-py)+Mth.square(z+.5-pz));}
        public String from(BlockPos b){return "["+(x-b.getX())+","+Math.round((y-b.getY())*100)/100D+","+(z-b.getZ())+"]";}
    }
    private static final double HALF=.29,HIGH=1.8,JUMP=1.25,OVER=.25;
    private final ServerLevel level;
    private final BoundingBox within;
    private final Map<Long,List<AABB>> shapes=new HashMap<>();
    /** Each spot got to, and the one it was first come from; the first of all come from themselves. */
    private final Map<Spot,Spot> from=new LinkedHashMap<>();
    private final Map<Spot,List<Spot>> before=new HashMap<>();
    private final Set<Spot> starts=new LinkedHashSet<>();

    private OnFoot(ServerLevel level,BoundingBox within){this.level=level;this.within=within;}
    /** Everywhere somebody who stands in one of these cells can get to without leaving {@code within}. */
    public static OnFoot from(ServerLevel level,BoundingBox within,BlockPos... cells){var ways=new OnFoot(level,within);ways.walk(cells);return ways;}
    public Set<Spot> reached(){return from.keySet();}
    /** Whether one stays there, on a floor, in water or on a ladder, and does not only pass through it falling. */
    public boolean carried(Spot spot){return stands(spot)||holds(spot.x,spot.y,spot.z);}
    /** From where one gets to a spot in one go. */
    public List<Spot> before(Spot spot){return before.getOrDefault(spot,List.of());}
    /** Of those, the ones there is a way back from. */
    public Set<Spot> thereAndBack(){
        var ok=new LinkedHashSet<>(starts);var next=new ArrayDeque<>(starts);
        while(!next.isEmpty())for(var spot:before.getOrDefault(next.poll(),List.of()))if(ok.add(spot))next.add(spot);
        return ok;
    }

    private List<AABB> at(int x,int y,int z){
        return shapes.computeIfAbsent(BlockPos.asLong(x,y,z),key->{
            var at=new BlockPos(x,y,z);var state=level.getBlockState(at);
            if(state.isAir()||state.getBlock() instanceof FenceGateBlock)return List.of();
            if(state.getBlock() instanceof DoorBlock door&&door.type().canOpenByHand())return List.of();
            if(state.getFluidState().is(FluidTags.LAVA))return List.of(new AABB(at));
            var shape=state.getCollisionShape(level,at);return shape.isEmpty()?List.of():shape.move(x,y,z).toAabbs();
        });
    }
    private boolean free(AABB box){
        for(int x=Mth.floor(box.minX);x<=Mth.floor(box.maxX-1e-7);x++)for(int z=Mth.floor(box.minZ);z<=Mth.floor(box.maxZ-1e-7);z++)
            for(int y=Mth.floor(box.minY)-1;y<=Mth.floor(box.maxY-1e-7);y++)for(var shape:at(x,y,z))if(shape.intersects(box))return false;
        return true;
    }
    private static AABB body(double x,double y,double z){return new AABB(x-HALF,y+.001,z-HALF,x+HALF,y+HIGH,z+HALF);}
    /** Whether something there carries whoever hangs on it or swims in it. */
    private boolean holds(int x,double y,int z){var state=level.getBlockState(BlockPos.containing(x,y+.001,z));return state.is(BlockTags.CLIMBABLE)||state.getFluidState().is(FluidTags.WATER);}
    private boolean stands(Spot spot){
        for(int y=Mth.floor(spot.y+1e-6);y>=Mth.floor(spot.y+1e-6)-1;y--)for(var shape:at(spot.x,y,spot.z))
            if(Math.abs(shape.maxY-spot.y)<.02&&shape.maxX>spot.x+.21&&shape.minX<spot.x+.79&&shape.maxZ>spot.z+.21&&shape.minZ<spot.z+.79)return true;
        return false;
    }
    /** The floor at or under a height, or NaN where there is none in the place. */
    private double floor(int x,double y,int z){
        for(int cell=Mth.floor(y+1e-6);cell>=within.minY()-2;cell--){
            if(cell<=y+1e-6&&holds(x,Math.min(y,cell+.99),z))return Math.min(y,Mth.floor(y+1e-6)==cell?y:cell+.99);
            double top=Double.NEGATIVE_INFINITY;
            for(int k=cell;k>=cell-1;k--)for(var shape:at(x,k,z))
                if(shape.maxX>x+.21&&shape.minX<x+.79&&shape.maxZ>z+.21&&shape.minZ<z+.79&&shape.maxY<=y+1e-6&&shape.maxY>top)top=shape.maxY;
            if(top>=cell)return level.getFluidState(BlockPos.containing(x,top-.01,z)).is(FluidTags.LAVA)?Double.NaN:top;
        }
        return Double.NaN;
    }
    /** How far a body has to lift itself to get over what is under and before it. */
    private Set<Double> lifts(Spot spot,Direction side){
        double most=stands(spot)?JUMP:OVER;var out=new TreeSet<>(List.of(0D,most));
        for(int k=0;k<=1;k++)for(int y=Mth.floor(spot.y)-1;y<=Mth.floor(spot.y+most);y++)
            for(var shape:at(spot.x+k*side.getStepX(),y,spot.z+k*side.getStepZ()))if(shape.maxY>spot.y+1e-6&&shape.maxY<=spot.y+most+1e-6)out.add(shape.maxY-spot.y);
        return out;
    }
    private static Spot spot(int x,double y,int z){return new Spot(x,z,Math.round(y*64)/64D);}
    private void link(Spot one,Spot other,Deque<Spot> next){before.computeIfAbsent(other,key->new ArrayList<>()).add(one);if(from.putIfAbsent(other,one)==null)next.add(other);}
    private void walk(BlockPos... cells){
        var next=new ArrayDeque<Spot>();
        for(var cell:cells){
            double y=floor(cell.getX(),cell.getY()+.6,cell.getZ());if(Double.isNaN(y)||!free(body(cell.getX()+.5,y,cell.getZ()+.5)))continue;
            var start=spot(cell.getX(),y,cell.getZ());if(from.putIfAbsent(start,start)==null){starts.add(start);next.add(start);}
        }
        while(!next.isEmpty()){
            var spot=next.poll();double cx=spot.x+.5,cz=spot.z+.5;
            if(holds(spot.x,spot.y,spot.z)){
                if(spot.y+1<=within.maxY()&&free(body(cx,spot.y+1,cz)))link(spot,spot(spot.x,spot.y+1,spot.z),next);
                double low=Math.floor(spot.y+1e-6),under=spot.y-low>.01?low:stands(spot)?Double.NaN:holds(spot.x,low-1,spot.z)?low-1:floor(spot.x,low-.02,spot.z);
                if(!Double.isNaN(under)&&free(body(cx,under,cz))){var down=spot(spot.x,under,spot.z);link(spot,down,next);if(holds(spot.x,under,spot.z))link(down,spot,next);}
            }
            // Nobody stays in the air over the top of a ladder or over water; and a ladder that ends over one's head is jumped for.
            else if(!stands(spot)){double under=floor(spot.x,spot.y,spot.z);if(!Double.isNaN(under)&&free(body(cx,under,cz)))link(spot,spot(spot.x,under,spot.z),next);}
            else if(holds(spot.x,Math.floor(spot.y+1e-6)+1,spot.z)&&free(body(cx,Math.floor(spot.y+1e-6)+1,cz)))link(spot,spot(spot.x,Math.floor(spot.y+1e-6)+1,spot.z),next);
            for(var side:Direction.Plane.HORIZONTAL){
                int x=spot.x+side.getStepX(),z=spot.z+side.getStepZ();if(x<within.minX()||x>within.maxX()||z<within.minZ()||z>within.maxZ())continue;
                for(double lift:lifts(spot,side)){
                    if(!free(body(cx,spot.y+lift,cz)))break;
                    if(!free(body(cx,spot.y+lift,cz).expandTowards(side.getStepX(),0,side.getStepZ())))continue;
                    double y=floor(x,spot.y+lift,z);if(!Double.isNaN(y)&&free(body(x+.5,y,z+.5)))link(spot,spot(x,y,z),next);
                }
            }
        }
    }
}
