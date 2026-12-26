package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.OnFoot;
import io.github.knaitoe.theoldesthouse.labyrinth.OutdoorBounds;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.838: out of doors nobody gets to a spot they cannot get back from. What the House's doors stand in can be climbed from a bank or a bush beside it, and
 * behind it the land lies lower. The whole of a place is walked through on foot; every step that cannot be taken back is taken by a player, and the
 * place has to put them back where they stood (OutdoorBounds). Whoever drops somewhere they do get back from is left alone.
 */
final class WayBack {
    private WayBack(){}
    /** In the two rooms that stand in for a copy of somebody's home nobody is at all, and the silo is seen from within only. */
    private static final Set<LabyrinthPlace> NOBODY_OUTSIDE=EnumSet.of(LabyrinthPlace.SILO,LabyrinthPlace.FAMILY_COPY,LabyrinthPlace.OLD_CABIN);
    /** Holes one goes on from at a crawl, which the walk knows nothing of: the light in the roof of the tunnel under the field. The place must not lift anybody out of them. */
    private static final Map<LabyrinthPlace,BlockPos> CRAWLED=Map.of(LabyrinthPlace.MAPPING_INTERIOR,new BlockPos(4,-2,-45));

    static void look(ServerPlayer walker,ServerLevel l,BlockPos origin,BlockPos b,LabyrinthPlace place,List<String> wrong){
        if(NOBODY_OUTSIDE.contains(place))return;
        var home=walker.serverLevel();var was=walker.position();
        var starts=new ArrayList<BlockPos>();for(var door:place.doors())starts.add(b.offset(door.rel()).relative(door.facing().getOpposite()));
        var ways=OnFoot.from(l,OutdoorBounds.within(place,b),starts.toArray(BlockPos[]::new));var back=ways.thereAndBack();
        var crawled=CRAWLED.get(place);var room=place.room();var left=new ArrayList<String>();boolean dropped=false,elsewhere=false;
        for(var spot:ways.reached()){
            if(!ways.carried(spot))continue;
            int x=spot.x()-b.getX(),z=spot.z()-b.getZ();boolean past=x<room.minX()||x>room.maxX()||z<room.minZ()||z>=room.maxZ();
            for(var from:new LinkedHashSet<>(ways.before(spot))){
                if(!back.contains(from))continue;
                boolean stuck=!back.contains(spot);
                // One drop past the edge of the land that is no trap is enough to see that nobody is moved for it.
                if(!stuck&&(dropped||!past||from.y()-spot.y()<=1.5||!l.getFluidState(BlockPos.containing(spot.x(),spot.y(),spot.z())).isEmpty()))continue;
                var stood=new Vec3(from.x()+.5,from.y(),from.z()+.5);boolean put=take(walker,l,origin,stood,spot);
                if(!stuck){dropped=true;if(put)wrong.add(place+": whoever drops from "+from.from(b)+" to "+spot.from(b)+" can walk back, and is moved all the same");}
                else if(crawled!=null&&b.offset(crawled).equals(BlockPos.containing(spot.x()+.5,spot.y(),spot.z()+.5))){if(put)wrong.add(place+": nobody can crawl on from the hole at "+spot.from(b));}
                else if(!put)left.add(from.from(b)+" to "+spot.from(b));
                else if(!elsewhere){elsewhere=true;if(take(walker,l,origin,stood.add(2000,0,0),spot))wrong.add(place+": whoever was last seen in another place is taken back there");}
            }
        }
        if(walker.serverLevel()!=home)walker.teleportTo(home,was.x,was.y,was.z,0,0);
        if(!left.isEmpty())wrong.add(place+": "+left.size()+" steps nobody can take back: "+String.join(", ",left.subList(0,Math.min(8,left.size()))));
    }
    /** Takes a step and lands; whether the place put the player back where they had stood. */
    private static boolean take(ServerPlayer walker,ServerLevel l,BlockPos origin,Vec3 stood,OnFoot.Spot to){
        walker.teleportTo(l,stood.x,stood.y,stood.z,0,0);walker.setOnGround(true);OutdoorBounds.remember(walker);
        walker.moveTo(to.x()+.5,to.y(),to.z()+.5);walker.setOnGround(true);
        return OutdoorBounds.check(walker,origin)&&walker.position().distanceTo(stood)<.01;
    }
}
