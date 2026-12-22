package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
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
}
