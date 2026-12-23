package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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

    /** A room with a reader in the middle of it: what they do there, what the room has standing then, and what of that is still to be seen. */
    private record Midway(LabyrinthPlace place,int visit,java.util.function.Consumer<ServerPlayer> begin,BooleanSupplier standing,java.util.function.Supplier<String> left){}
    private static NativeTestChunks ground;
    private static void letGo(){if(ground!=null){ground.close();ground=null;}}
    private static int count(ServerLevel l,BlockPos b,LabyrinthPlace place,java.util.function.Predicate<BlockState> what){
        var r=place.room();int n=0;for(var at:BlockPos.betweenClosed(b.offset(r.minX(),r.minY(),r.minZ()),b.offset(r.maxX(),r.maxY(),r.maxZ())))if(what.test(l.getBlockState(at)))n++;return n;
    }
    /**
     * 0.4.830: a story's ground is held for fifteen seconds after its last reader, and these rooms put themselves back after five. A server
     * stopped in between comes up again with the room as they left it, its record kept and its ground not there; five seconds later four of
     * them threw the record away, and with it what it said they had standing: the tall one and the woman on the salt stood on beside the
     * next reader's own, the store's shelves stayed where they had been pushed, and the prints were in the dust before anything had walked
     * there. The pit left the eyes in its second chimney open. The next reader finds each room as the first did.
     */
    @GameTest(template="empty",batch="put_back_away",timeoutTicks=12000)
    public static void aRoomWhoseGroundWasLetGoOfIsPutBackForTheNextReader(GameTestHelper h){
        var f=fixture(h);var server=f.in.getServer();Storeroom.TEST_HOLD=true;var wrong=new ArrayList<String>();
        BlockPos air=f.base(LabyrinthPlace.DEAD_AIR),road=f.base(LabyrinthPlace.LEFT_RIGHT),store=f.base(LabyrinthPlace.STOREROOM),still=f.base(LabyrinthPlace.STILLNESS),pit=f.base(LabyrinthPlace.PITT);
        var rooms=List.of(
            new Midway(LabyrinthPlace.DEAD_AIR,3,p->f.at(p,LabyrinthPlace.DEAD_AIR,-10.5,0,-11.5),
                ()->{var t=DeadAirGame.set(server);return t.getBoolean("Skin")&&t.getInt("SZ")!=DeadAirSet.STUDIO_POST.getZ();},
                ()->{int n=count(f.out,air,LabyrinthPlace.DEAD_AIR,s->DeadAirBlock.is(s,DeadAirBlock.Kind.SKIN));return n==3?"":n/3+" tall ones in the studio";}),
            new Midway(LabyrinthPlace.LEFT_RIGHT,1,p->{f.at(p,LabyrinthPlace.LEFT_RIGHT,7.5,0,-40.5);p.setYRot(180);},
                ()->LeftRightGame.road(server).getBoolean("Marj"),
                ()->{int n=count(f.out,road,LabyrinthPlace.LEFT_RIGHT,s->LeftRightBlock.is(s,LeftRightBlock.Kind.MARJORIE));return n==0?"":n+" blocks of her on the salt before anyone has taken a wrong turn";}),
            new Midway(LabyrinthPlace.STOREROOM,1,p->{f.at(p,LabyrinthPlace.STOREROOM,.5,0,-23.5);p.setYRot(180);StoreroomSite.door(f.in,store,false);StoreroomSite.shelves(f.in,store,2);Storeroom.edit(server,t->t.putInt("Looks",2));},
                ()->Storeroom.set(server).getBoolean("Run"),
                ()->{int n=0;for(int z=StoreroomSite.FAR_Z;z<=StoreroomSite.NEAR_Z;z++)for(int x=-2;x<=2;x++)if(HorrorBlock.shelf(f.in.getBlockState(store.offset(x,2,z))))n++;return n==0&&Storeroom.looks(Storeroom.set(server))==0?"":n+" shelves in the way between the shelves";}),
            new Midway(LabyrinthPlace.STILLNESS,1,p->{f.at(p,LabyrinthPlace.STILLNESS,.5,0,-10.5);StillnessSite.print(f.in,still,.5,-30.5,0);StillnessSite.print(f.in,still,1.5,-45.5,0);Stillness.edit(server,t->t.putBoolean("Printed",true));},
                ()->Stillness.set(server).contains("Base"),
                ()->{int n=count(f.in,still,LabyrinthPlace.STILLNESS,s->HorrorBlock.is(s,HorrorBlock.Kind.HOOF));return n==0?"":n+" prints in the dust before anything has walked there";}),
            new Midway(LabyrinthPlace.PITT,3,p->f.at(p,LabyrinthPlace.PITT,-3.5,-9,-45.5),
                ()->PittGame.set(server).contains("ChimEye"),
                ()->{int n=0;for(var at:PittCave.CHIMNEY_FISSURES)if(f.out.getBlockState(pit.offset(at)).getValue(PittBlock.STAGE)!=0)n++;return n==0?"":n+" pairs of eyes open in the chimney with nobody in it";}));
        var seq=h.startSequence();ServerPlayer[] reader={null};
        for(var room:rooms){
            var place=room.place();var l=f.level(place);var r=place.room();var b=f.base(place);var box=new AABB(b.getX()+r.minX(),b.getY()+r.minY(),b.getZ()+r.minZ(),b.getX()+r.maxX()+1,b.getY()+r.maxY()+1,b.getZ()+r.maxZ()+1).inflate(2);
            java.util.function.Consumer<String> come=name->{var p=reader[0]=f.player(name+place.ordinal(),place);if(room.visit()>1){var own=f.own(p,place);own.putInt("Visit",room.visit()-1);own.putInt("Beat",room.visit()-1);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);f.arrive(p,place);}};
            seq=seq.thenExecute(()->{ground=new NativeTestChunks();ground.hold(l,box);})
                .thenWaitUntil(()->h.assertTrue(ground.ready()&&ground.ticking(),place+": its ground is there"))
                .thenExecute(()->{come.accept("away_a_");room.begin().accept(reader[0]);})
                .thenWaitUntil(()->h.assertTrue(room.standing().getAsBoolean(),place+": a reader in the middle of it"))
                .thenExecute(()->{f.leave(reader[0]);f.in.getChunkSource().move(reader[0]);letGo();})
                // As after a stop: the five seconds are counted with the ground already gone.
                .thenWaitUntil(()->{var t=LiteraryVignettes.shared(f.data(),place);t.putInt("Empty",0);LiteraryVignettes.shared(f.data(),place,t);
                    java.util.concurrent.locks.LockSupport.parkNanos(1_000_000L);h.assertTrue(!io.github.knaitoe.theoldesthouse.house.Chunks.here(l,b),place+": its ground is let go of");})
                .thenIdle(130)
                .thenExecute(()->{ground=new NativeTestChunks();ground.hold(l,box);})
                .thenWaitUntil(()->h.assertTrue(ground.ready()&&ground.ticking(),place+": its ground is there again"))
                .thenExecute(()->come.accept("away_b_")).thenIdle(8)
                .thenExecute(()->{var s=room.left().get();if(!s.isEmpty())wrong.add(place+": "+s);f.leave(reader[0]);f.in.getChunkSource().move(reader[0]);letGo();});
        }
        seq.thenExecute(()->h.assertTrue(wrong.isEmpty(),"as they were built for the next reader: "+String.join("; ",wrong))).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="put_back_away") public static void awayDone(ServerLevel l){letGo();close();}
}
