package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.*;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.832: where a reader can get to on their own feet. A body a little under a block wide and 1.8 high goes from the middle of one cell to
 * the middle of the next against the blocks' real shapes: on the level, up onto whatever is no higher than a jump, down any drop, up and
 * down what can be climbed, and through water; never into lava. A door or a gate that opens by hand counts as open, and an open trapdoor
 * over a ladder is climbed as the ladder is. For a jump one has to stand on something; how far whoever hangs on a ladder or swims gets is
 * said at {@link #over}.
 */
public final class OnFoot {
    /** Where somebody stands: the middle of a cell, at the height their feet are at. */
    public record Spot(int x,int z,double y) {
        public double distance(double px,double py,double pz){return Math.sqrt(Mth.square(x+.5-px)+Mth.square(y-py)+Mth.square(z+.5-pz));}
        public String from(BlockPos b){return "["+(x-b.getX())+","+Math.round((y-b.getY())*100)/100D+","+(z-b.getZ())+"]";}
    }
    private static final double HALF=.29,HIGH=1.8,JUMP=1.25,SWIM=.8,CLIMB=.15;
    private final BlockGetter level;
    private final BoundingBox within;
    /** Cells nobody gets through, whatever stands in them. */
    private final Predicate<BlockPos> shut;
    private final Map<Long,List<AABB>> shapes=new HashMap<>();
    /** Each spot got to, and the one it was first come from; the first of all come from themselves. */
    private final Map<Spot,Spot> from=new LinkedHashMap<>();
    private final Map<Spot,List<Spot>> before=new HashMap<>();
    private final Set<Spot> starts=new LinkedHashSet<>();

    private OnFoot(BlockGetter level,BoundingBox within,Predicate<BlockPos> shut){this.level=level;this.within=within;this.shut=shut;}
    /** Everywhere somebody who stands in one of these cells can get to without leaving {@code within}. */
    public static OnFoot from(BlockGetter level,BoundingBox within,BlockPos... cells){return from(level,within,at->false,cells);}
    static OnFoot from(BlockGetter level,BoundingBox within,Predicate<BlockPos> shut,BlockPos... cells){var ways=new OnFoot(level,within,shut);ways.walk(null,cells);return ways;}
    /** From one of these cells to the nearest spot that is wanted, and how many steps it is; -1 if they do not get to one within {@code most} spots. */
    static int steps(BlockGetter level,BoundingBox within,Predicate<BlockPos> shut,Predicate<Spot> wanted,int most,BlockPos... cells){
        var ways=new OnFoot(level,within,shut);var at=ways.walk(spot->wanted.test(spot)||ways.from.size()>most,cells);return at!=null&&wanted.test(at)?ways.steps(at):-1;
    }
    /** One step of a way: where somebody stands, and how high their feet come there, with the jump if it takes one. */
    record Step(Spot at,double high){}
    /** 0.4.854: the steps somebody who stands in one of these cells goes by to a spot that is wanted, that one first and where they stand last; none if they do not get to one. */
    static List<Step> way(BlockGetter level,BoundingBox within,Predicate<Spot> wanted,BlockPos... cells){
        var ways=new OnFoot(level,within,at->false);var out=new ArrayList<Step>();double high=Double.NEGATIVE_INFINITY;
        for(var at=ways.walk(wanted,cells);at!=null;){
            var before=ways.from.get(at);boolean first=before.equals(at);double here=first?at.y:ways.high(before,at);
            out.add(new Step(at,Math.max(high,here)));high=here;at=first?null:before;
        }
        return out;
    }
    /** How high their feet come on the way from one spot to the next: 0.4.855, over a rail it is the jump, and under a low ceiling there is none. */
    private double high(Spot one,Spot next){
        var side=Direction.fromDelta(next.x-one.x,0,next.z-one.z);
        if(side!=null)for(double lift:lifts(one,side)){
            if(!free(body(one.x+.5,one.y+lift,one.z+.5).expandTowards(side.getStepX(),0,side.getStepZ())))continue;
            double y=floor(next.x,one.y+lift,next.z);if(!Double.isNaN(y)&&spot(next.x,y,next.z).equals(next))return one.y+lift;
        }
        return Math.max(one.y,next.y);
    }
    /** Whether whoever stands in this cell is shut in: they get to no more than {@code most} spots, and none of those is wanted. */
    static boolean shutIn(BlockGetter level,BoundingBox within,Predicate<Spot> wanted,int most,BlockPos cell){
        var ways=new OnFoot(level,within,at->false);return ways.walk(spot->wanted.test(spot)||ways.from.size()>most,cell)==null&&!ways.from.isEmpty();
    }
    /**
     * 0.4.852: the dry ground nearest to a place ({@code x, y, z}) from which somebody gets, on their own feet, to a spot that is wanted, or at least to more than
     * {@code most} spots; null if there is none within {@code reach} blocks. A pocket walked once and found closed is not walked again.
     */
    static Spot nearest(BlockGetter level,BoundingBox within,Predicate<Spot> wanted,int most,double px,double py,double pz,int reach){
        var ways=new OnFoot(level,within,at->false);var near=new ArrayList<BlockPos>();int cx=Mth.floor(px),cy=Mth.floor(py),cz=Mth.floor(pz);
        for(var at:BlockPos.betweenClosed(Math.max(within.minX(),cx-reach),Math.max(within.minY(),cy-reach),Math.max(within.minZ(),cz-reach),Math.min(within.maxX(),cx+reach),Math.min(within.maxY(),cy+reach),Math.min(within.maxZ(),cz+reach)))
            if(ways.at(at.getX(),at.getY()+1,at.getZ()).isEmpty()&&(!ways.at(at.getX(),at.getY(),at.getZ()).isEmpty()||!ways.at(at.getX(),at.getY()-1,at.getZ()).isEmpty()))near.add(at.immutable());
        near.sort(Comparator.comparingDouble(at->Mth.square(at.getX()+.5-px)+Mth.square(at.getY()-py)+Mth.square(at.getZ()+.5-pz)));
        for(var at:near){
            double y=ways.floor(at.getX(),at.getY()+.6,at.getZ());if(Double.isNaN(y)||Math.abs(y-at.getY())>1)continue;
            var spot=spot(at.getX(),y,at.getZ());if(ways.from.containsKey(spot)||!ways.free(body(at.getX()+.5,y,at.getZ()+.5))||!ways.onGround(spot))continue;
            int walked=ways.from.size();if(ways.walk(to->wanted.test(to)||ways.from.size()-walked>most,at)!=null)return spot;
        }
        return null;
    }
    /** How many steps it took to get to a spot. */
    int steps(Spot spot){int n=0;for(var at=spot;!from.get(at).equals(at);at=from.get(at))n++;return n;}
    /** From where a spot was first come to; a spot where somebody set out is come to from itself. */
    Spot come(Spot spot){return from.get(spot);}
    /** Whether one stands there on the ground, dry. */
    boolean onGround(Spot spot){return stands(spot)&&!holds(spot.x,spot.y,spot.z)&&level.getFluidState(BlockPos.containing(spot.x,spot.y+.9,spot.z)).isEmpty();}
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
            var at=new BlockPos(x,y,z);if(shut.test(at))return List.of(new AABB(at));var state=level.getBlockState(at);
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
    private boolean holds(int x,double y,int z){var at=BlockPos.containing(x,y+.001,z);return level.getFluidState(at).is(FluidTags.WATER)||climbs(at);}
    private boolean climbs(BlockPos at){
        var state=level.getBlockState(at);if(state.is(BlockTags.CLIMBABLE))return true;
        if(!(state.getBlock() instanceof TrapDoorBlock)||!state.getValue(TrapDoorBlock.OPEN))return false;
        var under=level.getBlockState(at.below());if(level instanceof LevelReader l)return under.getBlock().makesOpenTrapdoorAboveClimbable(under,l,at.below(),state);
        // A home that is only planned yet is no level to be asked; in it there are the game's own ladders.
        return under.getBlock() instanceof LadderBlock&&under.getValue(LadderBlock.FACING)==state.getValue(TrapDoorBlock.FACING);
    }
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
    /**
     * The highest edge somebody gets over on one side. From a floor it is a jump. Whoever swims gets out over a little less than a block above the water's last cell, and whoever climbs comes a hand's breadth over the last thing
     * there is to hold on to. If that is a ladder and they face the very wall it hangs on, they get their feet on its top edge, and jump from there. 0.4.850, as the game itself moves a player (HatchTests); until then they had been
     * let up more than a block over the last rung, and ladders that ended under a hatch were never heard of.
     */
    private double over(Spot spot,Direction side){
        double over=stands(spot)?spot.y+JUMP:spot.y;int cell=Mth.floor(spot.y+.001);var at=new BlockPos(spot.x,cell,spot.z);
        if(level.getFluidState(at).is(FluidTags.WATER))over=Math.max(over,cell+1+SWIM);
        if(climbs(at))over=Math.max(over,cell+1+(edge(at,side)?JUMP:CLIMB));
        return over;
    }
    /** Whether what stands in a cell is a plate along that side of it, as high as the cell. */
    private boolean edge(BlockPos at,Direction side){
        for(var shape:at(at.getX(),at.getY(),at.getZ()))if(shape.maxY>at.getY()+.99&&switch(side){
            case NORTH->shape.maxZ<at.getZ()+.5;case SOUTH->shape.minZ>at.getZ()+.5;case WEST->shape.maxX<at.getX()+.5;default->shape.minX>at.getX()+.5;})return true;
        return false;
    }
    /** How far a body has to lift itself to get over what is under and before it. */
    private Set<Double> lifts(Spot spot,Direction side){
        double most=over(spot,side)-spot.y;var out=new TreeSet<>(List.of(0D));if(stands(spot))out.add(JUMP);
        for(int k=0;k<=1;k++)for(int y=Mth.floor(spot.y)-1;y<=Mth.floor(spot.y+most);y++)
            for(var shape:at(spot.x+k*side.getStepX(),y,spot.z+k*side.getStepZ()))if(shape.maxY>spot.y+1e-6&&shape.maxY<=spot.y+most+1e-6)out.add(shape.maxY-spot.y);
        return out;
    }
    /** Heights are kept in sixty-fourths, and never under the floor: whoever stood a hair deep in a fitting of an odd height could not get off it (0.4.838). */
    private static Spot spot(int x,double y,int z){double at=Math.round(y*64)/64D;return new Spot(x,z,at<y-1e-6&&Mth.floor(at+1/64D)==Mth.floor(y)?at+1/64D:at);}
    private void link(Spot one,Spot other,Deque<Spot> next){before.computeIfAbsent(other,key->new ArrayList<>()).add(one);if(from.putIfAbsent(other,one)==null)next.add(other);}
    /** Everywhere, or only until somebody comes to a spot that is enough, which is what it gives back. */
    private Spot walk(Predicate<Spot> enough,BlockPos... cells){
        var next=new ArrayDeque<Spot>();
        for(var cell:cells){
            double y=floor(cell.getX(),cell.getY()+.6,cell.getZ());if(Double.isNaN(y)||!free(body(cell.getX()+.5,y,cell.getZ()+.5)))continue;
            var start=spot(cell.getX(),y,cell.getZ());if(from.putIfAbsent(start,start)==null){starts.add(start);next.add(start);}
        }
        while(!next.isEmpty()){
            var spot=next.poll();if(enough!=null&&enough.test(spot))return spot;double cx=spot.x+.5,cz=spot.z+.5;
            if(holds(spot.x,spot.y,spot.z)){
                // Up by whole cells, as far as there is something to hold on to; from the last of them over an edge, or not at all.
                double up=Math.floor(spot.y+.001)+1;if(up<=within.maxY()&&holds(spot.x,up,spot.z)&&free(body(cx,up,cz)))link(spot,spot(spot.x,up,spot.z),next);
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
        return null;
    }
}
