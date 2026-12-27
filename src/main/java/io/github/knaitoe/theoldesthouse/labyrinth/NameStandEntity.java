package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.level.ChunkEvent;

/** 0.4.843: what the words on the funeral home's name stand hang on ({@code client.NameStandRenderer}). They are the same for everybody, so it keeps nothing. */
public final class NameStandEntity extends BlockEntity {
    public NameStandEntity(BlockPos at,BlockState state){super(BoardRegistry.NAME_STAND.get(),at,state);}

    /**
     * A stand that an older version laid has nothing for its words to hang on. It gets that while its ground is being loaded: a reader's client only ever
     * learns of what the ground already has when it is sent, and whoever comes through the door is there in the same tick as the ground.
     */
    public static void onChunkLoad(ChunkEvent.Load event){
        if(!(event.getLevel() instanceof ServerLevel level)||level.dimension()!=HouseDimensions.INTERIOR||!(event.getChunk() instanceof LevelChunk chunk))return;
        var stand=HarriganFinishBlock.of(HarriganFinishBlock.Kind.PLAQUE);
        for(int i=0;i<chunk.getSectionsCount();i++){
            var section=chunk.getSection(i);if(section.hasOnlyAir()||!section.maybeHas(state->state==stand))continue;
            int y=SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
            for(int cell=0;cell<4096;cell++)if(section.getBlockState(cell&15,cell>>8,cell>>4&15)==stand)
                chunk.getBlockEntity(chunk.getPos().getBlockAt(cell&15,y+(cell>>8),cell>>4&15),LevelChunk.EntityCreationType.IMMEDIATE);
        }
    }
}
