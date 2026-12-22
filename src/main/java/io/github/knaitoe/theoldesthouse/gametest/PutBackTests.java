package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.826: a room that puts itself back when its reader has gone is the room that was built, block for block, its doors with it. The dark
 * halls' rooms fill their whole ground with ash and carve themselves out of it again, and the way on had been put in after the carving:
 * from the second reader on, it was a wall.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_together") @PrefixGameTestTemplate(false)
public final class PutBackTests {
    private PutBackTests(){}
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);Storeroom.clearAll();return active;}
    private static void close(){if(active!=null){active.close();active=null;}Storeroom.clearAll();}
    /** A room, how its reader leaves it, and when it has been put back. */
    private record Room(LabyrinthPlace place,java.util.function.Consumer<BlockPos> left,BooleanSupplier back){}

    @GameTest(template="empty",batch="put_back0826",timeoutTicks=4000)
    public static void theDarkRoomsArePutBackWithTheirDoorsInThem(GameTestHelper h){
        var f=fixture(h);var l=f.in;var server=l.getServer();
        java.util.function.BiConsumer<CompoundTag,BlockPos> empty=(t,b)->{t.putLong("Base",b.asLong());t.putInt("Empty",99);};
        var rooms=new ArrayDeque<>(List.of(
            new Room(LabyrinthPlace.STOREROOM,b->{StoreroomSite.shelves(l,b,3);Storeroom.edit(server,t->{empty.accept(t,b);t.putBoolean("Run",true);t.putInt("Looks",3);});},()->Storeroom.set(server).isEmpty()),
            new Room(LabyrinthPlace.STILLNESS,b->Stillness.edit(server,t->{empty.accept(t,b);t.putBoolean("Printed",true);}),()->Stillness.set(server).isEmpty()),
            new Room(LabyrinthPlace.CLOSING_HALL,b->ClosingHall.edit(server,t->{empty.accept(t,b);t.putBoolean("Run",true);}),()->!ClosingHall.set(server).getBoolean("Run"))));
        var was=new HashMap<BlockPos,BlockState>();var wrong=new ArrayList<String>();int[] step={0};
        h.onEachTick(()->{
            var room=rooms.peek();if(room==null){h.assertTrue(wrong.isEmpty(),"put back as they were built: "+String.join("; ",wrong));h.succeed();return;}
            var b=f.base(room.place());var r=LabyrinthPlaces.placeBounds(f.origin,room.place());
            if(step[0]==0){f.chunks.hold(l,new AABB(r.minX(),r.minY(),r.minZ(),r.maxX()+1,r.maxY()+1,r.maxZ()+1).inflate(2));step[0]=1;return;}
            if(!f.chunks.ready())return;
            if(step[0]==1){
                LabyrinthBuilder.buildOne(server,room.place());f.built.add(room.place());was.clear();
                for(var at:BlockPos.betweenClosed(r.minX(),r.minY(),r.minZ(),r.maxX(),r.maxY(),r.maxZ()))was.put(at.immutable(),l.getBlockState(at));
                h.assertTrue(was.values().stream().filter(s->s.getBlock() instanceof DoorBlock).count()>=4,room.place()+" is built with a way in and a way on");
                room.left().accept(b);step[0]=2;return;
            }
            if(!room.back().getAsBoolean())return;
            var other=new TreeMap<String,Integer>();
            was.forEach((at,s)->{var now=l.getBlockState(at);if(!now.equals(s)&&!(now.isAir()&&s.isAir()))other.merge(s.getBlock().getName().getString()+" at "+at.subtract(b).toShortString()+" is "+now.getBlock().getName().getString(),1,Integer::sum);});
            if(!other.isEmpty())wrong.add(room.place()+" "+other.size()+" ("+String.join(", ",other.keySet().stream().limit(8).toList())+")");
            rooms.remove();step[0]=0;
        });
    }
    @AfterBatch(batch="put_back0826") public static void backDone(ServerLevel l){close();}
}
