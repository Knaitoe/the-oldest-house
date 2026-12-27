package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadHall;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadLakeside;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPropBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadRooms;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSites;
import io.github.knaitoe.theoldesthouse.labyrinth.OnFoot;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * 0.4.842: the seven rooms that are each reader's own end where they are meant to. Six of them stand in the House's own rock and hills, and
 * whatever such a room leaves open, a roof it has not got or a window with nothing behind it, shows the wild land round it. The seventh, the
 * porch, lies out of doors in an empty world: there the land has to end in something nobody walks round or looks past.
 */
final class RoomEnds {
    private RoomEnds(){}
    private static final double EYE=1.62;

    static void look(ServerLevel l,BlockPos b,HouseReadSites.Room room,BoundingBox own,List<String> wrong){
        var inside=b.offset(HouseReadRooms.entry(room)).north();
        if(room==HouseReadSites.Room.PORCH)land(l,b,room,own,inside,wrong);else closed(l,b,room,own,inside,wrong);
        if(room==HouseReadSites.Room.SHELTER)rain(l,b,wrong);
    }

    /**
     * Whatever can be seen from inside the door, through panes, screens, leaves and gaps, stays within the room's own ground; and whatever can be seen from
     * either side of every other door in it, for each of them opens on something.
     */
    private static void closed(ServerLevel l,BlockPos b,HouseReadSites.Room room,BoundingBox own,BlockPos inside,List<String> wrong){
        var seen=new HashSet<BlockPos>();var next=new ArrayDeque<BlockPos>();seen.add(inside);next.add(inside);var open=new ArrayList<BlockPos>();
        for(var at:BlockPos.betweenClosed(own.minX(),own.minY(),own.minZ(),own.maxX(),own.maxY(),own.maxZ())){
            var s=l.getBlockState(at);if(!(s.getBlock() instanceof DoorBlock)||s.getValue(DoorBlock.HALF)!=DoubleBlockHalf.LOWER||at.equals(b.offset(HouseReadRooms.entry(room)))||shut(b,room,at))continue;
            for(var side:List.of(s.getValue(DoorBlock.FACING),s.getValue(DoorBlock.FACING).getOpposite())){var to=at.relative(side);if(own.isInside(to)&&!blocks(l,to)&&seen.add(to))next.add(to);}
        }
        while(!next.isEmpty()){
            var at=next.poll();boolean edge=false;
            for(var side:Direction.values()){
                var to=at.relative(side);if(!own.isInside(to)){edge=true;continue;}
                if(!blocks(l,to)&&seen.add(to))next.add(to);
            }
            if(edge)open.add(at.subtract(b));
        }
        if(!open.isEmpty())wrong.add(room+": open to whatever lies round it in "+open.size()+" cells, "+few(open));
    }
    /** Four of the six flats in the hall further down never open, and there is nothing behind their doors. */
    private static boolean shut(BlockPos b,HouseReadSites.Room room,BlockPos at){
        if(room==HouseReadSites.Room.FURTHER_DOWN)for(var flat:HouseReadHall.Flat.values())if(at.equals(b.offset(flat.door)))return flat!=HouseReadHall.Flat.TELEVISION&&flat!=HouseReadHall.Flat.WOMAN;
        return false;
    }
    /** A whole block that hides what is behind it; a door too, but for a screen door, and the lights let into a ceiling. */
    private static boolean blocks(ServerLevel l,BlockPos at){
        var s=l.getBlockState(at);if(s.getBlock() instanceof DoorBlock)return !s.is(HouseReadRegistry.SCREEN.get());
        return s.isSolidRender(l,at)||s.is(HouseReadRegistry.FITTING.get())&&s.getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.CEILING_PANEL;
    }

    /** The rain round the shelter comes down on what is there to be seen, and not in the air over it, or beside it. */
    private static void rain(ServerLevel l,BlockPos b,List<String> wrong){
        var over=new ArrayList<BlockPos>();var beside=new ArrayList<BlockPos>();
        for(int x=HouseReadLakeside.WEST+1;x<HouseReadLakeside.EAST;x++)for(int z=HouseReadLakeside.FAR+1;z<HouseReadLakeside.NEAR;z++)for(int y=HouseReadLakeside.SKY-1;y>HouseReadLakeside.LOW;y--){
            var at=b.offset(x,y,z);var s=l.getBlockState(at);double top=HouseReadLakeside.rests(l,at,s);if(top<0)continue;
            var seen=s.getShape(l,at);double water=s.getFluidState().isEmpty()?0:s.getFluidState().getHeight(l,at);
            if(top>Math.max(water,seen.isEmpty()?0:seen.max(Direction.Axis.Y))+1e-6)over.add(new BlockPos(x,y,z));
            else if(top>water&&!seen.isEmpty()&&seen.max(Direction.Axis.X)-seen.min(Direction.Axis.X)<.5&&seen.max(Direction.Axis.Z)-seen.min(Direction.Axis.Z)<.5)beside.add(new BlockPos(x,y,z));
            break;
        }
        if(!over.isEmpty())wrong.add("SHELTER: rain comes to rest in the air over "+over.size()+" things, "+few(over));
        if(!beside.isEmpty())wrong.add("SHELTER: rain comes to rest all round the thin top of "+beside.size()+" posts, "+few(beside));
    }

    /** Nobody gets to the last row of the land, and from wherever somebody stands on it there is something to see on every side. */
    private static void land(ServerLevel l,BlockPos b,HouseReadSites.Room room,BoundingBox own,BlockPos inside,List<String> wrong){
        var ways=OnFoot.from(l,own,inside);var ends=new ArrayList<String>();var past=new ArrayList<String>();int rays=0;
        for(var spot:ways.reached()){
            if(!ways.carried(spot))continue;
            if(spot.x()<=own.minX()||spot.x()>=own.maxX()||spot.z()<=own.minZ()||spot.z()>=own.maxZ()){ends.add(spot.from(b));continue;}
            var eye=new Vec3(spot.x()+.5,spot.y()+EYE,spot.z()+.5);int open=0;String first=null;
            for(int turn=0;turn<32;turn++)for(double down:new double[]{0,.14}){
                double a=turn*Math.PI/16;var way=new Vec3(-Math.sin(a),-down,Math.cos(a));
                // To the edge of its own ground and no farther: nothing is asked for beyond it.
                double far=Math.min(reach(eye.x,way.x,own.minX(),own.maxX()+1),Math.min(reach(eye.y,way.y,own.minY(),own.maxY()+1),reach(eye.z,way.z,own.minZ(),own.maxZ()+1)))-.01;
                var hit=l.clip(new ClipContext(eye,eye.add(way.scale(far)),ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,CollisionContext.empty()));
                if(hit.getType()==HitResult.Type.MISS){open++;if(first==null)first=Math.round(turn*11.25)+" degrees";}
            }
            if(open>0){rays+=open;past.add(spot.from(b)+" toward "+first);}
        }
        if(!ends.isEmpty())wrong.add(room+": one gets to the end of the land in "+ends.size()+" spots, "+String.join(" ",ends.subList(0,Math.min(6,ends.size()))));
        if(!past.isEmpty())wrong.add(room+": the end of the land is seen from "+past.size()+" spots, "+rays+" looks in all, "+String.join(", ",past.subList(0,Math.min(6,past.size()))));
    }
    private static double reach(double from,double way,double least,double most){return Math.abs(way)<1e-9?1e9:way>0?(most-from)/way:(least-from)/way;}
    private static String few(List<BlockPos> at){var out=new StringBuilder();for(var p:at.subList(0,Math.min(6,at.size())))out.append(out.isEmpty()?"":" ").append("[").append(p.toShortString()).append("]");return out.toString();}
}
