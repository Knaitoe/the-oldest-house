package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;

/**
 * Putting a shared scene back once nobody has been in it for a while. A scene is put back whole or not at all: its blocks, its people
 * and the things it set out are all in the chunks of its site, so with any of those chunks not loaded the record is kept, marked
 * {@link #PENDING}, rather than wiped over things still standing. The next time the site is loaded (a reader coming back) it is put back
 * first, before anyone plays on.
 */
public final class SceneReset {
    private SceneReset(){}
    public static final String PENDING="PendingReset";
    /** Every chunk of the site loaded, and the entities in it. */
    public static boolean ready(ServerLevel l,AABB site){
        int x0=SectionPos.blockToSectionCoord(site.minX),x1=SectionPos.blockToSectionCoord(site.maxX),z0=SectionPos.blockToSectionCoord(site.minZ),z1=SectionPos.blockToSectionCoord(site.maxZ);
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)if(!Chunks.chunk(l,x,z)||!l.areEntitiesLoaded(ChunkPos.asLong(x,z)))return false;
        return true;
    }
    /** A scene empty past its time: put back now if it can be (true: the caller clears its record), or marked to be put back later. */
    public static boolean due(ServerLevel l,AABB site,CompoundTag t,Runnable reset){
        if(ready(l,site)){reset.run();return true;}
        t.putBoolean(PENDING,true);return false;
    }
    /** A returning reader may not load the whole site at low view distance. Refresh short-lived tickets only while a reset is needed. */
    public static boolean readyForReaders(ServerLevel l,AABB site){
        if(ready(l,site))return true;
        int x0=SectionPos.blockToSectionCoord(site.minX),x1=SectionPos.blockToSectionCoord(site.maxX),z0=SectionPos.blockToSectionCoord(site.minZ),z1=SectionPos.blockToSectionCoord(site.maxZ);
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++){
            var chunk=new ChunkPos(x,z);
            if(!Chunks.chunk(l,x,z)||!l.areEntitiesLoaded(ChunkPos.asLong(x,z)))l.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.POST_TELEPORT,chunk,2,0);
        }
        return false;
    }
    public static boolean pending(CompoundTag t){return t.getBoolean(PENDING);}
    /**
     * 0.4.826: a private story's room for its next reader, as it was built, whatever the last one's story left in it for good: boxes
     * unpacked, a door moved, a wall gone. Only what stands otherwise is laid again. The House's own doors are its own business, but a way
     * on the last reader left standing open is shut.
     */
    static void asBuilt(ServerLevel l,BlockPos b,LabyrinthPlace place){
        var d=LabyrinthData.get(l.getServer());var room=place.room();var plan=BuildBlocks.foreseen(l,()->LiteraryRooms.build(l,b,place));
        int flags=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE|Block.UPDATE_SUPPRESS_DROPS;
        for(var at:BlockPos.betweenClosed(b.offset(room.minX(),room.minY(),room.minZ()),b.offset(room.maxX(),room.maxY(),room.maxZ()))){
            var laid=plan.plannedState(at);if(laid==null)continue;var now=l.getBlockState(at);if(now.equals(laid))continue;
            var door=d.doorAt(l.dimension(),at);
            if(door!=null){if(OnwardDoors.isOnward(door)&&now.getBlock() instanceof DoorBlock&&now.getValue(DoorBlock.OPEN))l.setBlock(at,now.setValue(DoorBlock.OPEN,false),flags);continue;}
            // What joins its neighbors was joined when the plan had run: one that still stands is left as it is.
            boolean joins=BuildBlocks.joins(laid);if(joins&&now.is(laid.getBlock()))continue;
            l.setBlock(at,laid,flags);if(joins)BuildBlocks.join(l,at.immutable());
        }
        // 0.4.836: the way on is set into its wall once the plan has run, and the floor under it with it: the plan alone knows only the wall.
        var on=OnwardDoors.lower(b,place);var way=on==null?null:d.doorAt(l.dimension(),on);if(way!=null)LabyrinthBuilder.sill(l,on,way.facing);
    }
}
