package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.LateLight;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 0.4.833: the light a client works out for itself (LateLight). */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class LateLightTests {
    /** One chunk, lit by itself: nothing comes in from beside it. */
    private record Alone(LevelChunk chunk) implements LightChunkGetter {
        public LightChunk getChunkForLighting(int x,int z){return chunk.getPos().equals(new ChunkPos(x,z))?chunk:null;}
        public BlockGetter getLevel(){return chunk.getLevel();}
        /** A light that knows which sections there are blocks in. */
        LevelLightEngine light(){var light=new LevelLightEngine(this,true,true);sections(light);return light;}
        void sections(LevelLightEngine light){for(int i=0;i<chunk.getSectionsCount();i++)light.updateSectionStatus(SectionPos.of(chunk.getPos(),chunk.getSectionYFromSectionIndex(i)),chunk.getSection(i).hasOnlyAir());}
        /** The light of the chunk as it stands, as a server would send it. */
        Map<LightLayer,Map<SectionPos,DataLayer>> sent(){
            var light=light();light.setLightEnabled(chunk.getPos(),true);light.propagateLightSources(chunk.getPos());while(light.runLightUpdates()>0){}
            var all=new HashMap<LightLayer,Map<SectionPos,DataLayer>>();
            for(var layer:LightLayer.values())for(int y=light.getMinLightSection();y<light.getMaxLightSection();y++){var at=SectionPos.of(chunk.getPos(),y);var data=light.getLayerListener(layer).getDataLayerData(at);if(data!=null)all.computeIfAbsent(layer,k->new HashMap<>()).put(at,data.copy());}
            return all;
        }
    }
    private static void set(ServerLevel l,BlockPos at,BlockState s){l.setBlock(at,s,3);}
    private static String at(LevelLightEngine light,BlockPos at){return "sky "+light.getLayerListener(LightLayer.SKY).getLightValue(at)+", lamp "+light.getLayerListener(LightLayer.BLOCK).getLightValue(at);}

    /**
     * A client has the blocks of a chunk with an open pit in it, and its light waits. The pit is covered and a lamp hung in it, and then the
     * light is taken in: it is dark in there but for the lamp, as on the server, a frame after nothing waits any longer.
     */
    @GameTest(template="empty",batch="late_light",timeoutTicks=2400)
    public static void whatIsBuiltWhileAClientsLightWaitsIsLitAsItStands(GameTestHelper h){
        var l=h.getLevel();var corner=h.absolutePos(new BlockPos(3,2,3));var cp=new ChunkPos(corner);var pit=new BlockPos(cp.getMiddleBlockX(),corner.getY()+2,cp.getMiddleBlockZ());
        for(var at:BlockPos.betweenClosed(pit.offset(-3,-3,-3),pit.offset(3,2,3)))set(l,at,Blocks.STONE.defaultBlockState());
        for(int y=0;y<=2;y++)set(l,pit.above(y),Blocks.AIR.defaultBlockState());for(int y=3;y<30;y++)for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)set(l,pit.offset(x,y,z),Blocks.AIR.defaultBlockState());
        var alone=new Alone(l.getChunkAt(pit));var client=alone.light();var late=new LateLight();var waiting=new ArrayDeque<Runnable>();
        var sent=alone.sent();waiting.add(()->{sent.forEach((layer,all)->all.forEach((at,data)->client.queueSectionData(layer,at,data)));client.setLightEnabled(cp,true);alone.sections(client);});
        for(int i=0;i<3;i++)waiting.add(()->{});
        // It is covered and lit while that waits.
        set(l,pit.above(2),Blocks.STONE.defaultBlockState());set(l,pit.above(),Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));
        for(int y=1;y<=2;y++){client.checkBlock(pit.above(y));late.told(pit.above(y),!waiting.isEmpty());}
        var server=alone.light();server.setLightEnabled(cp,true);server.propagateLightSources(cp);while(server.runLightUpdates()>0){}
        h.assertTrue(at(server,pit).equals("sky 0, lamp 9"),"on the server it is lit by its lamp alone: "+at(server,pit));
        int frames=0;boolean last=false;
        while(!last){last=waiting.isEmpty();if(!last)waiting.poll().run();late.frame(client,!waiting.isEmpty());while(client.runLightUpdates()>0){}if(++frames>20)break;}
        h.assertTrue(at(client,pit).equals(at(server,pit)),"and so it is on the client: "+at(client,pit)+" for "+at(server,pit));
        // What changes later is lit when it changes, and not looked at again.
        set(l,pit.above(),Blocks.AIR.defaultBlockState());client.checkBlock(pit.above());late.told(pit.above(),false);while(client.runLightUpdates()>0){}
        h.assertTrue(at(client,pit).equals("sky 0, lamp 0"),"with the lamp taken down it is dark: "+at(client,pit));
        for(int i=0;i<3;i++){late.frame(client,false);h.assertTrue(!client.hasLightWork(),"and nothing is left to look at");}
        h.succeed();
    }
}
