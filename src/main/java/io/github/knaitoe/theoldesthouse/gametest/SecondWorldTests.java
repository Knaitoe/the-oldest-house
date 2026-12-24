package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.830: one world is closed, and another opened in the same game. The game itself is not started again between the two, so whatever
 * the House keeps only in memory goes along unless it is told to let go of it. Three of its clocks were not: they stood at a time the
 * new world, which had lived a shorter while, would only reach in hours or in days. Each part is told of the stop by what it listens
 * for itself ({@link Uptime#stopped}).
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class SecondWorldTests {
    private SecondWorldTests(){}
    /** How much longer the world before had lived: fourteen hours. */
    private static final long OLDER=1_000_000;
    private static LiteraryTests.Fixture active;
    private static void close(){if(active!=null){active.close();active=null;}}
    private static LiteraryTests.Fixture fixture(GameTestHelper h,LabyrinthPlace... places){
        close();var f=new LiteraryTests.Fixture(h);active=f;
        for(var place:places){var slot=LabyrinthPlaces.slotBounds(f.origin,place);f.chunks.hold(f.level(place),new AABB(slot.minX(),slot.minY(),slot.minZ(),slot.maxX()+1,slot.maxY()+1,slot.maxZ()+1));}
        return f;
    }
    private static ServerPlayer reader(GameTestHelper h,LiteraryTests.Fixture f,String name){var p=NativeTestPlayers.survival(h,name);p.setNoGravity(true);f.players.add(p);return p;}
    /** In the world before, which had lived so much longer. */
    private static void before(MinecraftServer s,Runnable then){
        var clock=(ServerLevelData)s.overworld().getLevelData();long now=clock.getGameTime();
        try{clock.setGameTime(now+OLDER);then.run();}finally{clock.setGameTime(now);}
    }
    private static ServerTickEvent.Post turn(MinecraftServer s){return new ServerTickEvent.Post(()->true,s);}

    @GameTest(template="empty",batch="second_world_wheel",timeoutTicks=2400)
    public static void aWheelTurnsInTheWorldOpenedNext(GameTestHelper h){
        var place=TensionRooms.EARLY;var f=fixture(h,place);var b=f.base(place);var l=f.in;var s=l.getServer();var p=reader(h,f,"second_wheel");var wheel=b.offset(TensionRooms.ENTRY_WHEEL);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the room is resident")).thenExecute(()->{
            TensionRooms.clearAll();TensionRooms.build(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);p.teleportTo(l,b.getX()-2.5,b.getY(),b.getZ()-2.5,90,0);
            // The first touch says what it is, and turns nothing.
            before(s,()->hand(l,p,wheel));h.assertTrue(TensionRooms.weight(l,b)==0,"told what it is");
            Uptime.stopped(s,TensionRooms.class,DeepTensionRooms.class);
            hand(l,p,wheel);h.assertTrue(TensionRooms.weight(l,b)==1,"the same hand turns it in the world opened next: weight "+TensionRooms.weight(l,b));
        }).thenSucceed();
    }
    private static void hand(ServerLevel l,ServerPlayer p,BlockPos at){l.getBlockState(at).useWithoutItem(l,p,new BlockHitResult(at.getCenter(),Direction.EAST,at,false));}
    @AfterBatch(batch="second_world_wheel") public static void wheelDone(ServerLevel l){close();TensionRooms.clearAll();}

    @GameTest(template="empty",batch="second_world_yard",timeoutTicks=2400)
    public static void aCarPassesTheYardInTheWorldOpenedNext(GameTestHelper h){
        var place=YardRooms.TURNAROUND;var f=fixture(h,place);var b=f.base(place);var l=f.out;var s=l.getServer();var p=reader(h,f,"second_yard");boolean[] passed={false};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the yard is resident")).thenExecute(()->{
            YardRooms.clearAll();YardRooms.build(l,b);var at=b.offset(YardRooms.APRON);p.teleportTo(l,at.getX()+.5,at.getY(),at.getZ()+.5,180,0);
            before(s,()->YardRooms.tick(turn(s)));h.assertTrue(YardRooms.nextCar>l.getGameTime()+OLDER,"the yard has set its clock in the world before: "+YardRooms.nextCar);
            Uptime.stopped(s,YardRooms.class);
            try(var up=new Uptime(s)){up.tick(260,e->{YardRooms.tick(e);passed[0]|=YardRooms.sweep!=-1000;});}
            h.assertTrue(passed[0],"within a quarter of a minute a car's light goes over the crowns: next car in "+(YardRooms.nextCar-l.getGameTime())+" ticks");
        }).thenSucceed();
    }
    @AfterBatch(batch="second_world_yard") public static void yardDone(ServerLevel l){close();YardRooms.clearAll();}

    @GameTest(template="empty",batch="second_world_door",timeoutTicks=2400)
    public static void theHeavyDoorShutsItselfInTheWorldOpenedNext(GameTestHelper h){
        var f=fixture(h,TruantPlaces.DOOR,TruantPlaces.LEDGE);var l=f.in;var s=l.getServer();var door=f.base(TruantPlaces.DOOR);var ledge=f.base(TruantPlaces.LEDGE);
        var a=reader(h,f,"second_door");var other=reader(h,f,"second_ledge");
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"both of his places are resident")).thenExecute(()->{
            Truant.fresh();Truant.apart();
            for(var place:new LabyrinthPlace[]{TruantPlaces.DOOR,TruantPlaces.LEDGE}){TruantPlaces.build(l,f.base(place),place);LabyrinthBuilder.registerDoors(f.data(),place,f.base(place));}
            other.teleportTo(l,ledge.getX()+2.5,ledge.getY(),ledge.getZ()-2.5,180,0);
        // He is with somebody else, so that the door is left to its own closer.
        }).thenWaitUntil(()->h.assertTrue(Truant.at(s)==TruantPlaces.LEDGE,"he is at the crossing: "+Truant.debug(s))).thenExecute(()->{
            a.teleportTo(l,door.getX()+.5,door.getY(),door.getZ()-8.5,180,0);
            before(s,()->{swing(l,door);Truant.serverTick(turn(s));});
            Uptime.stopped(s,Truant.class);swing(l,door);
            try(var up=new Uptime(s)){up.tick(Truant.CLOSER+4,Truant::serverTick);}
            h.assertTrue(!open(l,door),"a moment after it was opened it is shut again");
        }).thenSucceed();
    }
    private static void swing(ServerLevel l,BlockPos b){var at=b.offset(TruantPlaces.HEAVY_DOOR);var s=l.getBlockState(at);((DoorBlock)s.getBlock()).setOpen(null,l,s,at,true);}
    private static boolean open(ServerLevel l,BlockPos b){var s=l.getBlockState(b.offset(TruantPlaces.HEAVY_DOOR));return s.getBlock() instanceof DoorBlock&&s.getValue(DoorBlock.OPEN);}
    @AfterBatch(batch="second_world_door") public static void doorDone(ServerLevel l){
        if(active!=null)for(var place:new LabyrinthPlace[]{TruantPlaces.DOOR,TruantPlaces.LEDGE})for(var a:active.in.getEntitiesOfClass(LiteraryActor.class,TruantTests.room(active.base(place),place)))a.discard();
        close();Truant.fresh();Truant.apart();
    }
}
