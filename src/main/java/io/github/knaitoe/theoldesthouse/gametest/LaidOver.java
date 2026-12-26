package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.BlockSnapshot;

/**
 * 0.4.839 (docs/UNFINISHED_CORNERS_0_4_839.md): whatever a builder lays last in a cell is what stays there, and nothing in the finished place
 * tells that something else had stood in it. A wall laid after the door it hangs in walls the door up; a clearing or a lawn laid after a sign
 * takes the sign away. So each place is built once more, on bare ground, while the game keeps its own record of every block that is laid over
 * (as it does for a hand whose placing may still be refused). Where a door or a gate was hung there is one in the end as well, or an open way;
 * and what the House has of its own, and is no whole block, is not put up and then cleared away again.
 */
final class LaidOver {
    private LaidOver(){}
    /** What is cleared away on purpose, or does no harm: the block and its kind, by place. */
    private static final Map<String,Set<String>> MEANT=Map.ofEntries(
            // Fields and weeds are sown in one sweep, and the ways, yards and houses are taken out of them; so is the gate out of Fallow's yard fence.
            Map.entry("THE_LIST",Set.of("list_fitting/cotton","list_fitting/weed")),Map.entry("FALLOW",Set.of("fallow_fitting/wheat","fallow_fitting/trailer")),
            Map.entry("SPHINX_FIELD",Set.of("state_route_fitting/corn")),Map.entry("DEAD_AIR",Set.of("dead_air_fitting/grass")),
            // The ropes end a block over the floor of the chamber they come down to, and the hotel's runner short of its door.
            Map.entry("PITT",Set.of("pitt_climb/rope")),Map.entry("HOTEL_HALLWAY",Set.of("hotel_carpet")),
            // What every story was once dressed with alike, where its own furniture has taken the place of it.
            Map.entry("HILL_NURSERY",Set.of("household_furniture/chest_of_drawers","household_furniture/footstool","scene_detail/books","scene_detail/clock","vignette_detail/field_notebook")),
            Map.entry("CONFESSION",Set.of("vignette_detail/book_tray")),Map.entry("CRIMSON_HALL",Set.of("vignette_detail/book_tray")),Map.entry("HOLY_RABBIT",Set.of("vignette_detail/book_tray")),
            Map.entry("END_WORLD_CABIN",Set.of("vignette_detail/diary_stack")),Map.entry("MINIATURES",Set.of("vignette_detail/field_notebook")));

    static void look(ServerLevel l,BlockPos b,String place,Runnable build,List<String> wrong){
        // The last door and the last piece of the House's own that was laid over in each cell.
        var doors=new LinkedHashMap<BlockPos,BlockState>();var ours=new LinkedHashMap<BlockPos,BlockState>();
        var kept=l.capturedBlockSnapshots;
        l.capturedBlockSnapshots=new ArrayList<>(){
            @Override public boolean add(BlockSnapshot one){
                var was=one.getState();
                if(was.getBlock() instanceof DoorBlock||was.getBlock() instanceof FenceGateBlock)doors.put(one.getPos(),was);
                else if(BuiltInRegistries.BLOCK.getKey(was.getBlock()).getNamespace().equals(TheOldestHouse.MOD_ID)&&!Block.isShapeFullBlock(was.getShape(l,one.getPos())))ours.put(one.getPos(),was);
                return true;
            }
        };
        l.captureBlockSnapshots=true;
        try{build.run();}finally{l.captureBlockSnapshots=false;l.capturedBlockSnapshots=kept;}
        var found=new TreeMap<String,List<String>>();
        doors.forEach((at,was)->{var now=l.getBlockState(at);
            if(!(now.getBlock() instanceof DoorBlock||now.getBlock() instanceof FenceGateBlock||now.getCollisionShape(l,at).isEmpty()))found.computeIfAbsent("a door laid over: "+name(was)+" by "+name(now),k->new ArrayList<>()).add(rel(at,b));});
        ours.forEach((at,was)->{var now=l.getBlockState(at);
            if((now.isAir()||now.getBlock() instanceof BushBlock||now.is(Blocks.SNOW))&&!MEANT.getOrDefault(place,Set.of()).contains(name(was)))found.computeIfAbsent("put up and cleared away again: "+name(was),k->new ArrayList<>()).add(rel(at,b));});
        found.forEach((what,where)->wrong.add(place+" "+where.size()+" "+what+" "+String.join(" ",where.subList(0,Math.min(6,where.size())))));
    }
    /** The block's name, and the kind of it where one block has many. */
    private static String name(BlockState s){
        var name=BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
        for(var property:s.getProperties())if(property.getName().equals("kind")||property.getName().equals("piece")||property.getName().equals("part"))name+="/"+s.getValue(property).toString().toLowerCase(Locale.ROOT);
        return name;
    }
    private static String rel(BlockPos at,BlockPos b){return "["+(at.getX()-b.getX())+","+(at.getY()-b.getY())+","+(at.getZ()-b.getZ())+"]";}
}
