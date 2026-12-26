package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseTransitionEvents;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.structures.DesertPyramidPiece;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.826: the House asks for the ground of a place long before it builds there, and the game says a chunk is loaded from the moment it
 * is asked for. Whatever looked in on that ground then, on the server's own clock, stopped the whole server until it had been made: up
 * to five seconds at a time while the House built ahead (docs/PROJECT_REVIEW_2026_12_22.md). Here every place's ground is asked for in
 * turn and the server's tick is run over it before any of it has come. Nothing may be made to come early.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_places") @PrefixGameTestTemplate(false)
public final class GroundAskedForTests {
    private static final TicketType<ChunkPos> ASKED=TicketType.create("the_oldest_house_asked_for",Comparator.comparingLong(ChunkPos::toLong));
    /** The House stands wherever it was found, so its walls fall anywhere on the game's grid of chunks: each case stands on another part of it. */
    private static final int SHIFT=Integer.getInteger("the_oldest_house.groundShift",0);
    /** Forty ticks in a row, then the later counts that whole seconds and minutes fall on. */
    private static final int[] TURNS=new int[52];
    static{for(int i=0;i<40;i++)TURNS[i]=i;int n=40;for(int t:new int[]{50,60,80,100,120,160,200,240,300,400,600,1200})TURNS[n++]=t;}

    @GameTest(template="empty",batch="ground_asked_for",timeoutTicks=12000) public static void nothingStopsTheServerForGroundThatHasOnlyBeenAskedFor(GameTestHelper h){
        look(h,210000,(l,b,ground)->List.of());
    }
    /**
     * The ground does not come all at once: the part by the door is there while the rest is still on its way, or the far end is there
     * before the door. A handler that asks after one block of a place and then reads another stops the server just the same.
     */
    @GameTest(template="empty",batch="ground_asked_for_near",timeoutTicks=12000) public static void nothingStopsTheServerWhileAPlacesGroundComesInFromItsDoor(GameTestHelper h){
        look(h,214005+SHIFT,(l,b,ground)->ground.stream().sorted(Comparator.comparingInt(c->c.getChessboardDistance(new ChunkPos(b)))).toList());
    }
    @GameTest(template="empty",batch="ground_asked_for_far",timeoutTicks=12000) public static void nothingStopsTheServerWhileAPlacesGroundComesInFromItsFarEnd(GameTestHelper h){
        look(h,218011+SHIFT,(l,b,ground)->ground.stream().sorted(Comparator.comparingInt(c->-c.getChessboardDistance(new ChunkPos(b)))).toList());
    }
    /**
     * And the least of it: the one chunk a place's door stands in is there, and nothing more has been asked for. A handler that asks after the
     * door alone and then reads on into the room has the next chunk made on the spot. Every place's door stands in the same corner of its
     * chunk, so two Houses are enough: in the first all that lies west or north of a door is in another chunk, in the second all that lies east
     * or south of one.
     */
    @GameTest(template="empty",batch="ground_by_the_door",timeoutTicks=12000) public static void nothingStopsTheServerWhereOnlyTheGroundByAPlacesDoorIsThere(GameTestHelper h){
        var server=h.getLevel().getServer();var in=HouseTestLevel.get(server,HouseDimensions.INTERIOR);var out=HouseTestLevel.get(server,HouseDimensions.OUTSIDE);
        var store=server.overworld().getDataStorage();var oldHouse=HouseSavedData.get(server);var oldData=LabyrinthData.get(server);
        var left=new ArrayDeque<LabyrinthPlace>();var corners=new ArrayDeque<>(List.of(0,15));var origin=new BlockPos.MutableBlockPos();var stopped=new ArrayList<String>();int[] looked={0};
        h.onEachTick(()->{
            if(left.isEmpty()){
                if(corners.isEmpty()){
                    store.set("the_oldest_house",oldHouse);store.set("the_oldest_house_labyrinth",oldData);
                    if(!stopped.isEmpty())h.fail(stopped.size()+" places had more made of them than the ground by their door: "+String.join("; ",stopped));
                    if(looked[0]<2*200)h.fail("Too few places had ground beyond their door's still to come: "+looked[0]);
                    h.succeed();return;
                }
                int corner=corners.poll();origin.set(222000,80,222000);
                while(((origin.getX()+HouseLayout.CENTER_X)&15)!=corner)origin.move(1,0,0);while(((origin.getZ()+HouseLayout.CENTER_Z)&15)!=corner)origin.move(0,0,1);
                if(corner==15)origin.move(4096,0,4096);
                var house=new HouseSavedData();house.markSpawned(origin.immutable());house.markInteriorInitialized();
                store.set("the_oldest_house",house);store.set("the_oldest_house_labyrinth",new LabyrinthData());LabyrinthData.get(server).setBuilt(LabyrinthBuilder.VERSION,origin.immutable());
                left.addAll(List.of(LabyrinthPlace.values()));
            }
            var place=left.poll();ServerLevel l=NovelRooms.outside(place)?out:in;var b=LabyrinthPlaces.base(origin,place);if(b==null)return;
            var source=l.getChunkSource();var ground=new LinkedHashSet<ChunkPos>();var door=new ChunkPos(b);
            if(NovelRooms.outside(place))for(var part:OutdoorRelocation.parts(b,place))ask(ground,(int)Math.floor(part.minX),(int)Math.ceil(part.maxX),(int)Math.floor(part.minZ),(int)Math.ceil(part.maxZ));
            else{var slot=LabyrinthPlaces.slotBounds(origin,place);if(slot!=null)ask(ground,slot.minX(),slot.maxX(),slot.minZ(),slot.maxZ());}
            // The chunk itself and not one beside it: a wider ticket brings in its neighbors as well.
            source.addRegionTicket(ASKED,door,0,door);source.getChunk(door.x,door.z,ChunkStatus.FULL,true);
            var fresh=ground.stream().filter(c->source.getChunkNow(c.x,c.z)==null).toList();
            if(!fresh.isEmpty()){looked[0]++;var handlers=stopsDuring(()->turns(server));
                var came=fresh.stream().filter(c->source.getChunkNow(c.x,c.z)!=null).toList();
                if(!came.isEmpty())stopped.add(place+" "+came.size()+" of "+fresh.size()+" chunks, in "+handlers);
            }
            source.removeRegionTicket(ASKED,door,0,door);
        });
    }
    /**
     * 0.4.839: by where the House stands, the lid of the barn's well can be the first row of its chunk, and the dark that once hung over the next row is then
     * looked for in the chunk beside it. With the one there and the other only asked for, every tick stopped the server.
     */
    @GameTest(template="empty",batch="ground_by_the_well",timeoutTicks=2400) public static void theWellAsksForBothChunksItReads(GameTestHelper h){
        var server=h.getLevel().getServer();var out=HouseTestLevel.get(server,HouseDimensions.OUTSIDE);var source=out.getChunkSource();
        // Its lid at the north edge of a chunk, in ground no other case has stood on.
        var lid=new BlockPos(226008,LabyrinthPlaces.base(new BlockPos(0,80,0),LabyrinthPlace.BARN_WELL).getY(),226000);var base=lid.subtract(NovelRooms.WELL);var here=new ChunkPos(lid);var next=new ChunkPos(here.x,here.z-1);
        source.addRegionTicket(ASKED,here,0,here);
        h.startSequence().thenWaitUntil(()->h.assertTrue(source.getChunkNow(here.x,here.z)!=null,"the chunk the lid stands in is there")).thenExecute(()->{
            try{h.assertTrue(source.getChunkNow(next.x,next.z)==null,"and the next is not");WellSequence.tick(server,base);
                h.assertTrue(source.getChunkNow(next.x,next.z)==null,"nor is it made on the spot to look at the well");}
            finally{source.removeRegionTicket(ASKED,here,0,here);}
        }).thenSucceed();
    }
    /** The order in which a place's ground comes in, a chunk at a time, while the server's tick runs; empty when none of it has come. */
    private interface Coming{List<ChunkPos> order(ServerLevel l,BlockPos base,List<ChunkPos> ground);}
    private static void look(GameTestHelper h,int at,Coming coming){
        var server=h.getLevel().getServer();var in=HouseTestLevel.get(server,HouseDimensions.INTERIOR);var out=HouseTestLevel.get(server,HouseDimensions.OUTSIDE);
        var store=server.overworld().getDataStorage();var oldHouse=HouseSavedData.get(server);var oldData=LabyrinthData.get(server);
        // Ground no other case has stood on, so that none of it is there yet.
        var origin=new BlockPos(at,80,at);var house=new HouseSavedData();house.markSpawned(origin);house.markInteriorInitialized();
        store.set("the_oldest_house",house);store.set("the_oldest_house_labyrinth",new LabyrinthData());LabyrinthData.get(server).setBuilt(LabyrinthBuilder.VERSION,origin);
        var places=List.of(LabyrinthPlace.values()).iterator();var stopped=new ArrayList<String>();int[] looked={0};
        h.onEachTick(()->{
            if(!places.hasNext()){
                store.set("the_oldest_house",oldHouse);store.set("the_oldest_house_labyrinth",oldData);
                if(!stopped.isEmpty())h.fail(stopped.size()+" places stopped the server for ground that had only been asked for: "+String.join("; ",stopped));
                // Neighbors share the chunks between them, so how many places still have ground to come depends on where the House stands.
                if(looked[0]<120)h.fail("Too few places had ground still to come: "+looked[0]);
                h.succeed();return;
            }
            var place=places.next();ServerLevel l=NovelRooms.outside(place)?out:in;var b=LabyrinthPlaces.base(origin,place);if(b==null)return;
            var source=l.getChunkSource();var asked=new LinkedHashSet<ChunkPos>();
            if(NovelRooms.outside(place))for(var part:OutdoorRelocation.parts(b,place))ask(asked,(int)Math.floor(part.minX),(int)Math.ceil(part.maxX),(int)Math.floor(part.minZ),(int)Math.ceil(part.maxZ));
            else{var slot=LabyrinthPlaces.slotBounds(origin,place);if(slot!=null)ask(asked,slot.minX(),slot.maxX(),slot.minZ(),slot.maxZ());}
            for(var c:asked)source.addRegionTicket(ASKED,c,1,c);
            source.tick(()->false,false);
            var fresh=asked.stream().filter(c->source.getChunkNow(c.x,c.z)==null).toList();
            if(!fresh.isEmpty()){looked[0]++;
                var order=new ArrayList<@org.jetbrains.annotations.Nullable ChunkPos>(coming.order(l,b,fresh));if(order.isEmpty())order.add(null);
                var came=new LinkedHashSet<ChunkPos>();var lines=new TreeSet<String>();
                for(var next:order){
                    if(next!=null)source.getChunk(next.x,next.z,ChunkStatus.FULL,true);
                    var still=fresh.stream().filter(c->source.getChunkNow(c.x,c.z)==null).toList();if(still.isEmpty())break;
                    var handlers=stopsDuring(()->turns(server));var now=still.stream().filter(c->source.getChunkNow(c.x,c.z)!=null).toList();
                    if(!now.isEmpty()){came.addAll(now);lines.addAll(handlers);}
                }
                if(!came.isEmpty())stopped.add(place+" "+came.size()+" of "+fresh.size()+" chunks, in "+lines);
            }
            for(var c:asked)source.removeRegionTicket(ASKED,c,1,c);
        });
    }
    /**
     * 0.4.835: for one chunk the game begins every other up to eleven chunks away, to ask whether a village or the like reaches over from there.
     * Letting go of a room the House had just built wrote some seven hundred of these to disk, with nothing in them (mixin.BegunGroundMixin).
     */
    @GameTest(template="empty",batch="ground_let_go",timeoutTicks=12000) public static void groundThatWasOnlyBegunIsNotWrittenDown(GameTestHelper h){
        var l=HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.INTERIOR);var source=l.getChunkSource();var made=new ChunkPos(new BlockPos(206000,0,206000));var kept=new ChunkPos(made.x+7,made.z);
        var at=made.getMiddleBlockPosition(300);var begun=new ArrayList<ChunkPos>();
        for(int x=-11;x<=11;x++)for(int z=-11;z<=11;z++)if(Math.max(Math.abs(x),Math.abs(z))>=4)begun.add(new ChunkPos(made.x+x,made.z+z));
        source.addRegionTicket(ASKED,made,0,made);
        h.startSequence().thenWaitUntil(()->h.assertTrue(source.getChunkNow(made.x,made.z)!=null,"the chunk is made"))
            .thenExecute(()->{
                l.setBlock(at,Blocks.GOLD_BLOCK.defaultBlockState(),2);
                for(var c:begun){var holder=source.chunkMap.getVisibleChunkIfPresent(c.toLong());h.assertTrue(holder!=null&&holder.getPersistedStatus()==ChunkStatus.STRUCTURE_STARTS,c+" has been begun: "+(holder==null?null:holder.getPersistedStatus()));}
                var pyramid=l.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(BuiltinStructures.DESERT_PYRAMID);
                source.chunkMap.getVisibleChunkIfPresent(kept.toLong()).getLatestChunk().setStartForStructure(pyramid,new StructureStart(pyramid,kept,0,new PiecesContainer(List.of(new DesertPyramidPiece(l.random,kept.getMinBlockX(),kept.getMinBlockZ())))));
                source.removeRegionTicket(ASKED,made,0,made);
            })
            .thenIdle(1).thenWaitUntil(()->{for(var c:begun)h.assertTrue(source.chunkMap.getVisibleChunkIfPresent(c.toLong())==null,c+" has been let go");h.assertTrue(source.chunkMap.getVisibleChunkIfPresent(made.toLong())==null,"the chunk has been let go");})
            // 0.4.840: the game writes them only in time a tick has left over, and a server that is behind has none: they are given it here.
            .thenExecuteFor(20,()->source.tick(()->true,false)).thenExecute(()->{
                h.assertTrue("minecraft:full".equals(written(source,made)),"what was made is written: "+written(source,made));
                h.assertTrue("minecraft:structure_starts".equals(written(source,kept)),"and so is ground a structure begins in: "+written(source,kept));
                var empty=begun.stream().filter(c->!c.equals(kept)&&written(source,c)!=null).toList();
                h.assertTrue(empty.isEmpty(),empty.size()+" of "+(begun.size()-1)+" chunks that had only been begun were written, "+(empty.isEmpty()?"":empty.get(0)+" as "+written(source,empty.get(0))));
            })
            .thenIdle(1).thenExecute(()->source.addRegionTicket(ASKED,made,0,made))
            .thenWaitUntil(()->h.assertTrue(source.getChunkNow(made.x,made.z)!=null,"the chunk is there again"))
            .thenExecute(()->{h.assertTrue(l.getBlockState(at).is(Blocks.GOLD_BLOCK),"with what stood in it");source.removeRegionTicket(ASKED,made,0,made);})
            .thenIdle(1).thenSucceed();
    }
    private static net.minecraft.server.level.ServerPlayer onTheWay;
    /**
     * 0.4.837: a road or a room built for one reader is let go once they are through its door, and the game takes a while to hold the ground
     * for them itself. Until it did there was nothing under them, and what stood there was put away and fetched again.
     */
    @GameTest(template="empty",batch="ground_on_the_way",timeoutTicks=2400) public static void theGroundBehindADoorIsHeldForWhoeverIsOnTheirWay(GameTestHelper h){
        var out=HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.OUTSIDE);var at=new BlockPos(226503,80,8);var chunk=new ChunkPos(at);
        var p=onTheWay=NativeTestPlayers.survival(h,"on_the_way");Object[] stood={null};
        out.getChunkSource().addRegionTicket(ASKED,chunk,1,chunk);
        h.startSequence().thenWaitUntil(()->h.assertTrue(Chunks.here(out,at),"the far side is there"))
        .thenExecute(()->{
            out.setBlock(at,Blocks.BARREL.defaultBlockState(),18);stood[0]=out.getBlockEntity(at);
            h.assertTrue(HouseTransitionEvents.beginDoorTransition(p,HouseDimensions.OUTSIDE,null,null,Vec3.atBottomCenterOf(at.south(2)),180),"they are on their way");
            out.getChunkSource().removeRegionTicket(ASKED,chunk,1,chunk);
        }).thenIdle(20).thenExecute(()->h.assertTrue(asItStood(out,at,stood[0]),"the ground they are on their way to is not let go"))
        .thenIdle(1).thenExecute(()->{
            HouseTransitionEvents.onPlayerTick(new PlayerTickEvent.Post(p));
            h.assertTrue(p.serverLevel()==out,"they are through");
        }).thenExecuteFor(40,()->h.assertTrue(asItStood(out,at,stood[0]),"nor is it when they are there")).thenSucceed();
    }
    @AfterBatch(batch="ground_on_the_way") public static void theyAreThrough(ServerLevel ignored){if(onTheWay!=null){NativeTestPlayers.remove(onTheWay);onTheWay=null;}}
    private static boolean asItStood(ServerLevel l,BlockPos at,Object stood){var c=l.getChunkSource().getChunkNow(at.getX()>>4,at.getZ()>>4);return c!=null&&stood!=null&&c.getBlockEntity(at)==stood;}
    /** How far a chunk had been made when it was written down; null when nothing is. */
    @org.jetbrains.annotations.Nullable private static String written(net.minecraft.server.level.ServerChunkCache source,ChunkPos chunk){return source.chunkMap.read(chunk).join().map(t->t.getString("Status")).orElse(null);}
    private static void ask(Set<ChunkPos> into,int x0,int x1,int z0,int z1){for(int x=x0>>4;x<=x1>>4;x++)for(int z=z0>>4;z<=z1>>4;z++)into.add(new ChunkPos(x,z));}
    /**
     * The server's tick as every handler of the House's sees it, without the game's own work between, at counts that begin on a whole
     * minute; the game's own time, which many of them go by instead, goes along.
     */
    private static void turns(MinecraftServer server){
        try{
            var count=MinecraftServer.class.getDeclaredField("tickCount");count.setAccessible(true);int was=count.getInt(server),from=(was/1200+1)*1200;
            var clock=(ServerLevelData)server.overworld().getLevelData();long time=clock.getGameTime(),minute=(time/1200+1)*1200;
            try{for(int turn:TURNS){count.setInt(server,from+turn);clock.setGameTime(minute+turn);NeoForge.EVENT_BUS.post(new ServerTickEvent.Pre(()->true,server));NeoForge.EVENT_BUS.post(new ServerTickEvent.Post(()->true,server));}}
            finally{count.setInt(server,was);clock.setGameTime(time);}
        }catch(ReflectiveOperationException x){throw new IllegalStateException(x);}
    }
    /** Which of the House's own lines were waiting for a chunk while this ran: for the message only, the count of chunks decides. */
    private static Set<String> stopsDuring(Runnable work){
        var here=Thread.currentThread();var names=Collections.synchronizedSet(new TreeSet<String>());boolean[] done={false};
        var watch=new Thread(()->{while(!done[0]){
            var stack=here.getStackTrace();int waiting=-1;for(int i=0;i<stack.length;i++)if(stack[i].getClassName().endsWith("ServerChunkCache")&&stack[i].getMethodName().startsWith("getChunk"))waiting=i;
            if(waiting>=0)for(int i=waiting;i<stack.length;i++)if(stack[i].getClassName().startsWith("io.github.knaitoe")&&!stack[i].getClassName().endsWith("GroundAskedForTests")){names.add(stack[i].getFileName()+":"+stack[i].getLineNumber());break;}
            try{Thread.sleep(1);}catch(InterruptedException x){return;}}},"ground-asked-for");
        watch.setDaemon(true);watch.start();
        try{SuitePace.byHand(work);}finally{done[0]=true;try{watch.join(100);}catch(InterruptedException x){here.interrupt();}}
        return names;
    }
}
