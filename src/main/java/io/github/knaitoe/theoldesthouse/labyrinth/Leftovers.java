package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.830: what a server that stopped in the middle of a story left of it. Some stories keep their evening in memory alone and begin it
 * again when their reader is back, but whoever stood in it is saved with the world, and so is whatever had been set down: the evening
 * begun again made everybody a second time beside themselves, and what lay about lay there for good.
 */
final class Leftovers {
    private Leftovers(){}
    /**
     * Lets go whoever of this kind stands in the box and is nobody's: none of these, whom the story knows, and no reader's own. The far
     * corners of a wide place come in long after its story has begun, so a story asks this again as it goes.
     */
    static void people(ServerLevel l,AABB box,Predicate<LiteraryActor> kind,UUID... known){
        var ours=Arrays.asList(known);
        for(var a:RoomActors.all(l,box,kind))if(a.owner().isEmpty()&&!ours.contains(a.getUUID()))a.discard();
    }
    /** Takes up every block of this kind in as much of the box as is here, but for the cells the story keeps. */
    static void blocks(ServerLevel l,BoundingBox box,Predicate<BlockState> kind,Predicate<BlockPos> kept){
        for(var at:where(l,box,kind))if(!kept.test(at))l.setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);
    }
    /** Where blocks of this kind are, in as much of the box as is here. A section's own list of what is in it says where to look. */
    static List<BlockPos> where(ServerLevel l,BoundingBox box,Predicate<BlockState> kind){
        var out=new ArrayList<BlockPos>();
        int low=Math.max(box.minY(),l.getMinBuildHeight()),high=Math.min(box.maxY(),l.getMaxBuildHeight()-1);
        for(int cx=box.minX()>>4;cx<=box.maxX()>>4;cx++)for(int cz=box.minZ()>>4;cz<=box.maxZ()>>4;cz++){
            if(!Chunks.chunk(l,cx,cz))continue;var chunk=l.getChunk(cx,cz);
            for(int cy=low>>4;cy<=high>>4;cy++){
                var section=chunk.getSection(l.getSectionIndexFromSectionY(cy));if(section.hasOnlyAir()||!section.maybeHas(kind))continue;
                for(var at:BlockPos.betweenClosed(Math.max(box.minX(),cx<<4),Math.max(low,cy<<4),Math.max(box.minZ(),cz<<4),Math.min(box.maxX(),(cx<<4)+15),Math.min(high,(cy<<4)+15),Math.min(box.maxZ(),(cz<<4)+15)))
                    if(kind.test(section.getBlockState(at.getX()&15,at.getY()&15,at.getZ()&15)))out.add(at.immutable());
            }
        }
        return out;
    }
}
