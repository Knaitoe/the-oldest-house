package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.832: a way for a body from one cell to another through a home that was copied, and what has to be done for it. Where somebody can
 * walk already nothing has: over the grass, round a table, in at a door. Boards are laid where there is nothing to stand on. A wall is
 * opened only where there is no other way, a window only where there is no wall beside it, and what holds something, or frames a portal, only
 * where there is not even that; a door or a bed never.
 */
final class WayIn {
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    /** What each thing weighs against a step on open ground. */
    private static final int STEP=2,RISE=1,DOOR=2,BOARD=3,LATCH=8,WET=14,WALL=60,PANE=80,HOLDS=400,NEVER=1<<22;
    /** One step: what has to be opened for it, which doors have to be set open, and whether it needs a board to stand on. */
    private record Step(BlockPos from,BlockPos to,int cost,Set<BlockPos> room,Set<BlockPos> open,Set<BlockPos> doors,boolean board){}
    private record Ask(BlockPos cell,int cost,int order){}

    private final ServerLevel level;
    private final BoundingBox within;
    /** Floors that have to stay whole, and cells nobody is to go over, so that a way that winds is not cut through its own floor. */
    private final Set<BlockPos> whole,barred;
    private final Map<BlockPos,Step> last=new HashMap<>();
    private final List<Step> steps=new ArrayList<>();
    private final Set<BlockPos> cells=new LinkedHashSet<>(),opened=new LinkedHashSet<>(),boarded=new LinkedHashSet<>();

    private WayIn(ServerLevel level,BoundingBox within,Set<BlockPos> whole,Set<BlockPos> barred){this.level=level;this.within=within;this.whole=whole;this.barred=barred;}
    /** The way of least work from any of these cells to {@code to}, inside {@code within}; null if there is none at all. */
    static @Nullable WayIn find(ServerLevel level,BoundingBox within,Collection<BlockPos> starts,BlockPos to){return find(level,within,starts,to,Set.of(to.below()),Set.of(to.above(),to.above(2)),new int[]{24});}
    /** Where a way winds over or under itself, either the floor between is left whole or nobody goes over it. */
    private static @Nullable WayIn find(ServerLevel level,BoundingBox within,Collection<BlockPos> starts,BlockPos to,Set<BlockPos> whole,Set<BlockPos> barred,int[] tries){
        if(tries[0]--<=0)return null;
        var way=new WayIn(level,within,whole,barred);if(!way.search(starts,to))return null;
        var room=way.room();var over=way.cells.stream().filter(cell->room.contains(cell.below())).findFirst().orElse(null);if(over==null)return way;
        var kept=new HashSet<>(whole);kept.add(over.below());var under=find(level,within,starts,to,kept,barred,tries);if(under!=null)return under;
        var past=new HashSet<>(barred);past.add(over);return find(level,within,starts,to,whole,past,tries);
    }
    /** The cells somebody walks through, from the first to the last. */
    Set<BlockPos> cells(){return cells;}
    /** Every cell a body takes up on the way, head and all. */
    Set<BlockPos> room(){var room=new LinkedHashSet<BlockPos>();var first=cells.iterator().next();room.add(first);room.add(first.above());for(var step:steps)room.addAll(step.room);return room;}
    /** Of what stood there, the cells that were opened. */
    Set<BlockPos> opened(){return opened;}
    /** The cells that had nothing under them, and have boards now. */
    Set<BlockPos> boarded(){return boarded;}

    // ------------------------------------------------------------------ what is there
    /** What somebody cannot stand in, whatever its shape says: water, fire, snow to sink into. */
    static boolean harms(BlockState s){
        return !s.getFluidState().isEmpty()||s.getBlock() instanceof BaseFireBlock||s.getBlock() instanceof SweetBerryBushBlock||s.getBlock() instanceof WitherRoseBlock||s.is(Blocks.COBWEB)||s.is(Blocks.POWDER_SNOW);
    }
    private static boolean meets(ServerLevel l,BlockPos at,AABB body){for(var box:l.getBlockState(at).getCollisionShape(l,at).toAabbs())if(box.intersects(body))return true;return false;}
    /** The body of somebody in the middle of a cell, or on their way between it and one of its sides, between two heights in it. */
    private static AABB body(@Nullable Direction side,double low,double high){
        int x=side==null?0:side.getStepX(),z=side==null?0:side.getStepZ();
        return new AABB(x<0?0:.2,low,z<0?0:.2,x>0?1:.8,high,z>0?1:.8);
    }
    /** How high the middle of a cell is filled, from its own floor; more than 1 for a fence. */
    private static double top(ServerLevel l,BlockPos at){double top=0;for(var box:l.getBlockState(at).getCollisionShape(l,at).toAabbs())if(box.maxX>.3&&box.minX<.7&&box.maxZ>.3&&box.minZ<.7)top=Math.max(top,box.maxY);return top;}
    /** How high somebody stands in a cell, from its own floor; NaN where nothing carries them. */
    static double ground(ServerLevel l,BlockPos cell){
        double own=top(l,cell);if(own>0&&own<=.5)return own;
        var under=l.getBlockState(cell.below());if(harms(under)||under.is(Blocks.MAGMA_BLOCK))return Double.NaN;
        double top=top(l,cell.below());return top>=.5&&top<=1.001?top-1:Double.NaN;
    }
    /** Whether there is room for somebody to stand in a cell, on whole ground, as it is. */
    static boolean stands(ServerLevel l,BlockPos cell){
        for(var at:List.of(cell,cell.above())){var s=l.getBlockState(at);if(harms(s)||s.getBlock() instanceof DoorBlock||s.getBlock() instanceof FenceGateBlock||meets(l,at,new AABB(.1,.07,.1,.9,.97,.9)))return false;}
        double ground=ground(l,cell);return ground>-.07&&ground<=.07;
    }

    // ------------------------------------------------------------------ one step
    /** What it takes to get the lower or the upper half of a body through a cell, from some height in it. */
    private int through(BlockPos at,@Nullable Direction side,boolean lower,double low,Set<BlockPos> open,Set<BlockPos> doors){
        double high=lower?1:.8;
        var s=level.getBlockState(at);if(s.isAir())return 0;
        if(harms(s)){open.add(at);return meets(level,at,body(side,low,high))?WALL:WET;}
        if(!meets(level,at,body(side,low,high)))return 0;
        if(s.getBlock() instanceof DoorBlock door){
            if(side==null||side.getAxis()!=s.getValue(DoorBlock.FACING).getAxis()||s.getValue(DoorBlock.OPEN)||lower!=(s.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER))return NEVER;
            if(s.getValue(DoorBlock.HALF)==DoubleBlockHalf.UPPER)return 0;
            if(door.type().canOpenByHand())return DOOR;
            doors.add(at);return LATCH;
        }
        if(s.getBlock() instanceof FenceGateBlock&&side!=null&&side.getAxis()==s.getValue(FenceGateBlock.FACING).getAxis())return DOOR;
        if(s.getBlock() instanceof BedBlock)return NEVER;
        open.add(at);return level.getBlockEntity(at)!=null||s.is(Blocks.OBSIDIAN)||s.is(Blocks.CRYING_OBSIDIAN)?HOLDS:s.getBlock() instanceof TransparentBlock||s.getBlock() instanceof IronBarsBlock?PANE:WALL;
    }
    /** The same for one step: each cell counts once, and what had to be opened to get to where one stands was counted there. */
    private final class Toll {
        private final BlockPos from;final Set<BlockPos> open=new LinkedHashSet<>(),doors=new LinkedHashSet<>();private final Set<BlockPos> paid=new HashSet<>();int cost=STEP;
        Toll(BlockPos from){this.from=from;}
        void through(BlockPos at,@Nullable Direction side,boolean lower,double low){
            int more=WayIn.this.through(at,side,lower,low,open,doors);if(more==0)return;
            boolean here=(at.equals(from)||at.equals(from.above()))&&(harms(level.getBlockState(at))||meets(level,at,body(null,low,lower?1:.8)));
            if(more>=NEVER||!here&&paid.add(at))cost=Math.min(NEVER,cost+more);
        }
    }
    private @Nullable Step step(BlockPos from,Direction side,int rise){
        var to=from.relative(side).above(rise);if(!within.isInside(to)||barred.contains(to))return null;
        var back=side.getOpposite();var toll=new Toll(from);var open=toll.open;var room=new LinkedHashSet<>(List.of(to,to.above()));
        // Over the edge at the height of the higher of the two; whatever is no higher than half a block is stepped over.
        var high=from.above(Math.max(0,rise));var over=high.relative(side);double low=.51;
        if(rise>0){toll.cost+=RISE;toll.through(from.above(2),null,false,0);room.add(from.above(2));}
        toll.through(high,side,true,rise>0?0:low);toll.through(high.above(),side,false,0);toll.through(over,back,true,rise<0?0:low);toll.through(over.above(),back,false,0);
        if(rise<0){toll.cost+=RISE;toll.through(to,null,true,low);room.add(to.above(2));}
        double here=ground(level,from),there=open.contains(to)?Double.NaN:ground(level,to);boolean board=Double.isNaN(there);
        if(board&&open.contains(to)){double under=top(level,to.below());board=harms(level.getBlockState(to.below()))||!(under>=.99&&under<=1.001);}
        if(board){
            var under=to.below();var s=level.getBlockState(under);if(s.getBlock() instanceof DoorBlock||s.getBlock() instanceof BedBlock)return null;
            toll.cost+=BOARD+(s.getCollisionShape(level,under).isEmpty()?0:level.getBlockEntity(under)==null?WALL:HOLDS);
        }
        double climb=rise+(Double.isNaN(there)?0:there)-(Double.isNaN(here)?0:here);if(Math.abs(climb)>1.2)return null;
        // Whoever stands on a slab, or steps up onto one, has their head a cell higher on both sides of the edge.
        double lift=Math.max(Double.isNaN(here)?0:here,rise+(Double.isNaN(there)?0:there))-Math.max(0,rise);
        if(lift>.21){toll.through(high.above(2),side,false,0);toll.through(over.above(2),back,false,0);room.add(high.above(2));room.add(over.above(2));}
        return toll.cost>=NEVER||!Collections.disjoint(room,whole)?null:new Step(from,to,toll.cost,room,open,toll.doors,board);
    }
    private boolean search(Collection<BlockPos> starts,BlockPos to){
        var least=new HashMap<BlockPos,Integer>();var next=new PriorityQueue<Ask>(Comparator.comparingInt(Ask::cost).thenComparingInt(Ask::order));int order=0;
        for(var start:starts){least.put(start,0);next.add(new Ask(start,0,order++));}
        while(!next.isEmpty()){
            var ask=next.poll();if(ask.cost>least.get(ask.cell))continue;
            if(ask.cell.equals(to)){
                for(var step=last.get(to);step!=null;step=last.get(step.from))steps.addFirst(step);
                cells.add(steps.isEmpty()?to:steps.getFirst().from);for(var step:steps){cells.add(step.to);opened.addAll(step.open);if(step.board)boarded.add(step.to);}
                return true;
            }
            for(var side:Direction.Plane.HORIZONTAL)for(int rise=-1;rise<=1;rise++){
                var step=step(ask.cell,side,rise);if(step==null)continue;int cost=ask.cost+step.cost;
                if(cost<least.getOrDefault(step.to,NEVER)){least.put(step.to,cost);last.put(step.to,step);next.add(new Ask(step.to,cost,order++));}
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ and what is done for it
    /** Opens what is in the way, lays the boards, and shores up what would come in after. */
    void lay(){
        var room=room();for(var at:opened)take(level,at);
        for(var step:steps){if(step.board||step.open.contains(step.to)&&level.getBlockEntity(step.to.below())==null)BuildBlocks.set(level,step.to.below(),boards(),F);for(var door:step.doors)unlatch(door);}
        for(var at:opened)shore(level,at,room);
    }
    /** Room for somebody in one cell, whatever stood there, with boards under it; false where a bed, a door or somebody's things stand. */
    static boolean room(ServerLevel l,BlockPos cell){
        var room=List.of(cell,cell.above());
        for(var at:room){var s=l.getBlockState(at);if(l.getBlockEntity(at)!=null||s.getBlock() instanceof BedBlock||s.getBlock() instanceof DoorBlock)return false;}
        if(l.getBlockState(cell.below()).getBlock() instanceof BedBlock||l.getBlockState(cell.below()).getBlock() instanceof DoorBlock)return false;
        for(var at:room)take(l,at);
        if(l.getBlockEntity(cell.below())==null)BuildBlocks.set(l,cell.below(),boards(),F);
        for(var at:room)shore(l,at,room);
        return true;
    }
    static BlockState boards(){return ManorBlock.of(ManorBlock.Kind.BOARDS,Direction.NORTH);}
    /** Takes a block away, and its other half with it. */
    private static void take(ServerLevel l,BlockPos at){
        var s=l.getBlockState(at);
        if(s.getBlock() instanceof DoublePlantBlock){var other=at.relative(s.getValue(DoublePlantBlock.HALF)==DoubleBlockHalf.LOWER?Direction.UP:Direction.DOWN);if(l.getBlockState(other).is(s.getBlock()))BuildBlocks.set(l,other,Blocks.AIR.defaultBlockState(),F);}
        BuildBlocks.set(l,at,Blocks.AIR.defaultBlockState(),F);
    }
    /** Round a cell that was opened: planks where water or sand would come in after it, and nothing left hanging where the wall was. */
    private static void shore(ServerLevel l,BlockPos at,Collection<BlockPos> room){
        for(var side:Direction.values()){
            var beside=at.relative(side);if(room.contains(beside))continue;var s=l.getBlockState(beside);if(s.isAir())continue;
            if(!s.getFluidState().isEmpty()||side==Direction.UP&&s.getBlock() instanceof Fallable)BuildBlocks.set(l,beside,Blocks.SPRUCE_PLANKS.defaultBlockState(),F);
            else if(hung(l,beside,s))take(l,beside);
        }
    }
    /** Whether something held on to what is no longer there. What grows in a frozen field is as it was. */
    private static boolean hung(ServerLevel l,BlockPos at,BlockState s){
        if(s.getBlock() instanceof DoorBlock)return false;
        if(s.is(LiteraryRegistry.FROZEN.get())){s=LiteraryFrozenBlock.original(l,at);if(s.getBlock() instanceof BushBlock||s.getBlock() instanceof SugarCaneBlock||s.getBlock() instanceof CactusBlock)return false;}
        return !s.canSurvive(l,at);
    }
    private void unlatch(BlockPos at){
        for(var half:List.of(at,at.above())){var s=level.getBlockState(half);if(s.getBlock() instanceof DoorBlock)BuildBlocks.set(level,half,s.setValue(DoorBlock.OPEN,true),F);}
    }
}
