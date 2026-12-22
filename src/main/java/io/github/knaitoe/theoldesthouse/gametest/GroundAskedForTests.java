package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.826: the House asks for the ground of a place long before it builds there, and the game says a chunk is loaded from the moment it
 * is asked for. Whatever looked in on that ground then, on the server's own clock, stopped the whole server until it had been made: up
 * to five seconds at a time while the House built ahead (docs/PROJECT_REVIEW_2026_12_22.md). Here every place's ground is asked for in
 * turn and the server's tick is run over it before any of it has come. Nothing may be made to come early.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class GroundAskedForTests {
    private static final TicketType<ChunkPos> ASKED=TicketType.create("the_oldest_house_asked_for",Comparator.comparingLong(ChunkPos::toLong));
    /** Forty ticks in a row, then the later counts that whole seconds and minutes fall on. */
    private static final int[] TURNS=new int[52];
    static{for(int i=0;i<40;i++)TURNS[i]=i;int n=40;for(int t:new int[]{50,60,80,100,120,160,200,240,300,400,600,1200})TURNS[n++]=t;}

    @GameTest(template="empty",batch="ground_asked_for",timeoutTicks=12000) public static void nothingStopsTheServerForGroundThatHasOnlyBeenAskedFor(GameTestHelper h){
        var server=h.getLevel().getServer();var in=HouseTestLevel.get(server,HouseDimensions.INTERIOR);var out=HouseTestLevel.get(server,HouseDimensions.OUTSIDE);
        var store=server.overworld().getDataStorage();var oldHouse=HouseSavedData.get(server);var oldData=LabyrinthData.get(server);
        // Ground no other case has stood on, so that none of it is there yet.
        var origin=new BlockPos(210000,80,210000);var house=new HouseSavedData();house.markSpawned(origin);house.markInteriorInitialized();
        store.set("the_oldest_house",house);store.set("the_oldest_house_labyrinth",new LabyrinthData());LabyrinthData.get(server).setBuilt(LabyrinthBuilder.VERSION,origin);
        var places=List.of(LabyrinthPlace.values()).iterator();var stopped=new ArrayList<String>();int[] looked={0};
        h.onEachTick(()->{
            if(!places.hasNext()){
                store.set("the_oldest_house",oldHouse);store.set("the_oldest_house_labyrinth",oldData);
                if(looked[0]<150)h.fail("Too few places had ground still to come: "+looked[0]);
                if(!stopped.isEmpty())h.fail(stopped.size()+" places stopped the server for ground that had only been asked for: "+String.join("; ",stopped));
                h.succeed();return;
            }
            var place=places.next();ServerLevel l=NovelRooms.outside(place)?out:in;var b=LabyrinthPlaces.base(origin,place);if(b==null)return;
            var source=l.getChunkSource();var fresh=new ArrayList<ChunkPos>();var asked=new LinkedHashSet<ChunkPos>();
            if(NovelRooms.outside(place))for(var part:OutdoorRelocation.parts(b,place))ask(asked,(int)Math.floor(part.minX),(int)Math.ceil(part.maxX),(int)Math.floor(part.minZ),(int)Math.ceil(part.maxZ));
            else{var slot=LabyrinthPlaces.slotBounds(origin,place);if(slot!=null)ask(asked,slot.minX(),slot.maxX(),slot.minZ(),slot.maxZ());}
            for(var c:asked)source.addRegionTicket(ASKED,c,1,c);
            source.tick(()->false,false);
            for(var c:asked)if(source.getChunkNow(c.x,c.z)==null)fresh.add(c);
            if(!fresh.isEmpty()){looked[0]++;
                var handlers=stopsDuring(()->turns(server));
                long came=fresh.stream().filter(c->source.getChunkNow(c.x,c.z)!=null).count();
                if(came>0)stopped.add(place+" "+came+" of "+fresh.size()+" chunks, in "+handlers);
            }
            for(var c:asked)source.removeRegionTicket(ASKED,c,1,c);
        });
    }
    private static void ask(Set<ChunkPos> into,int x0,int x1,int z0,int z1){for(int x=x0>>4;x<=x1>>4;x++)for(int z=z0>>4;z<=z1>>4;z++)into.add(new ChunkPos(x,z));}
    /** The server's tick as every handler of the House's sees it, without the game's own work between, at counts that begin on a whole minute. */
    private static void turns(MinecraftServer server){
        try{
            var count=MinecraftServer.class.getDeclaredField("tickCount");count.setAccessible(true);int was=count.getInt(server),from=(was/1200+1)*1200;
            try{for(int turn:TURNS){count.setInt(server,from+turn);NeoForge.EVENT_BUS.post(new ServerTickEvent.Pre(()->true,server));NeoForge.EVENT_BUS.post(new ServerTickEvent.Post(()->true,server));}}
            finally{count.setInt(server,was);}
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
        try{work.run();}finally{done[0]=true;try{watch.join(100);}catch(InterruptedException x){here.interrupt();}}
        return names;
    }
}
