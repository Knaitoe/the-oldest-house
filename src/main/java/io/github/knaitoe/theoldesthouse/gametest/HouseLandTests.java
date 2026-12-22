package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.util.Unit;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.border.BorderChangeListener;
import net.neoforged.neoforge.gametest.*;

/** 0.4.826: the ground the House stands on, as the game keeps it: how far it goes, and that a world still making some of it can be closed. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class HouseLandTests {
    private HouseLandTests(){}

    /**
     * A server keeps its players to a part of the world with a border, and the game draws the same border through every dimension. The House's
     * places stand up to a million blocks out in dimensions of its own, where nobody walks to them and nobody can walk away; a reader in one
     * must not be hurt, or kept from touching what is there, for standing past a line drawn round the Overworld.
     */
    @GameTest(template="empty",batch="house_land_border",timeoutTicks=40)
    public static void aServersBorderDoesNotRunThroughTheHouse(GameTestHelper h){
        var server=h.getLevel().getServer();var inside=HouseTestLevel.get(server,HouseDimensions.INTERIOR);var outside=HouseTestLevel.get(server,HouseDimensions.OUTSIDE);
        var border=server.overworld().getWorldBorder();double size=border.getSize();var origin=new BlockPos(0,80,0);
        // The test bench makes these two levels by hand; a server ties each level's border to the Overworld's as it makes it, so tied they are.
        var ties=new ArrayList<BorderChangeListener>();for(var l:List.of(inside,outside))ties.add(new BorderChangeListener.DelegateBorderChangeListener(l.getWorldBorder()));
        ties.forEach(border::addListener);
        try{
            border.setSize(20000);
            h.assertTrue(border.isWithinBounds(origin)&&!border.isWithinBounds(new BlockPos(12000,80,0)),"the server's own border stands where it was drawn");
            var shut=new ArrayList<String>();
            for(var place:LabyrinthPlace.values()){
                var base=LabyrinthPlaces.base(origin,place);if(base==null)continue;var level=NovelRooms.outside(place)?outside:inside;
                if(!level.getWorldBorder().isWithinBounds(base))shut.add(place+" at "+base.toShortString());
            }
            // Rooms and homes of a reader's own are put down further out again, each reader's past the last one's.
            var last=new BlockPos(8192+500*4096,80,-1_200_000);
            for(var l:List.of(inside,outside))if(!l.getWorldBorder().isWithinBounds(last))shut.add("a five hundredth reader's own rooms, "+l.dimension().location());
            h.assertTrue(shut.isEmpty(),shut.size()+" places lie past the server's border: "+shut.stream().limit(6).toList());
        }finally{
            border.setSize(size);ties.forEach(border::removeListener);
        }
        h.assertTrue(border.getSize()==size,"the bench's own border is as it was");h.succeed();
    }

    private static final TicketType<Unit> ASKED=TicketType.create("the_oldest_house_test_closing",(a,b)->0);
    private static final ChunkPos LAND=new ChunkPos(21_300,-21_300);
    private static final int NEAR=1,WIDE=5;
    @AfterBatch(batch="house_land_closing") public static void closingDone(ServerLevel l){
        var level=l.getServer().getLevel(HouseDimensions.OUTSIDE);if(level==null)return;
        for(int radius:new int[]{NEAR,WIDE})level.getChunkSource().removeRegionTicket(ASKED,LAND,radius,Unit.INSTANCE);
    }

    /**
     * Closing a world, the game asks every chunk that is on its way out whether it can go, with all the time in the world to do it in. One that
     * has been asked for again meanwhile, and is being made further, cannot, and asks again at once; and what it waits for has to be done by the
     * thread that is asking. The House asks for ground ahead of its readers and lets it go again all the time, so a reader who quit at the wrong
     * moment was left looking at "Saving world" for good.
     */
    @GameTest(template="empty",batch="house_land_closing",timeoutTicks=1200)
    public static void aWorldCanBeClosedWhileSomeOfItIsStillBeingMade(GameTestHelper h){
        var level=HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.OUTSIDE);var land=level.getChunkSource();
        h.startSequence()
            .thenExecute(()->land.addRegionTicket(ASKED,LAND,NEAR,Unit.INSTANCE))
            .thenWaitUntil(()->h.assertTrue(land.getChunkNow(LAND.x,LAND.z)!=null&&making(land)==0,"a little ground, made and at rest"))
            .thenExecute(()->{
                // Let go, and asked for again with more round it before the game has had the time to put it away.
                land.removeRegionTicket(ASKED,LAND,NEAR,Unit.INSTANCE);land.tick(()->false,false);
                land.addRegionTicket(ASKED,LAND,WIDE,Unit.INSTANCE);land.tick(()->false,false);
                int making=making(land);h.assertTrue(making>0,"it is being made further");
                long until=System.nanoTime()+TimeUnit.SECONDS.toNanos(5);boolean[] ranOut={false};
                land.tick(()->{if(System.nanoTime()<until)return true;ranOut[0]=true;return false;},false);
                h.assertTrue(!ranOut[0],"with "+making+" chunks still being made, the pass that closes the world comes to its end by itself; it was still going round after five seconds");
            })
            .thenSucceed();
    }
    /** Chunks round the land that something is still being made with. */
    private static int making(ServerChunkCache land){
        int n=0;for(int x=-20;x<=20;x++)for(int z=-20;z<=20;z++){var holder=land.chunkMap.getVisibleChunkIfPresent(ChunkPos.asLong(LAND.x+x,LAND.z+z));if(holder!=null&&holder.getGenerationRefCount()>0)n++;}
        return n;
    }
}
