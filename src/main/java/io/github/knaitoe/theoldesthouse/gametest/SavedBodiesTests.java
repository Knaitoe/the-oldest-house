package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.826: what a room keeps is found again before anything is made in its place. A chunk is back with its blocks before the people and
 * things saved in it, and a room that looked for them in between made them a second time: two of one person in one chair, for good.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_together") @PrefixGameTestTemplate(false)
public final class SavedBodiesTests {
    private SavedBodiesTests(){}
    private static LiteraryTests.Fixture active;private static NativeTestChunks ground;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);ground=new NativeTestChunks();return active;}
    private static void close(){if(ground!=null){ground.close();ground=null;}if(active!=null){active.close();active=null;}}
    private static List<LiteraryActor> bodies(ServerLevel l,AABB box,int role){return l.getEntitiesOfClass(LiteraryActor.class,box,a->a.isAlive()&&a.role()==role);}

    /**
     * The room let go, and asked for again before the server's tick is out: its blocks are there, and what was saved in it counts as read,
     * and yet nothing standing in it can be found. Harrigan was made by his room's builder and again as his reader came in (run 2320).
     */
    @GameTest(template="empty",batch="saved_hidden0826",timeoutTicks=2400)
    public static void aRoomLetGoAndAskedForAgainAtOnceHasOneBodyForOnePart(GameTestHelper h){
        var f=fixture(h);var l=f.in;var place=LabyrinthPlace.HARRIGAN;var b=f.base(place);var box=HarriganWake.bounds(b);var chair=b.offset(HarriganVignette.CHAIR);
        ground.hold(l,box.inflate(2));f.built.add(place);
        h.startSequence().thenWaitUntil(()->h.assertTrue(ground.ready(),"the room's ground is loaded"))
            // Nothing reads the ground for a few ticks, so that this case's own tickets are all that keep it.
            .thenIdle(6)
            .thenExecute(()->{
                ground.close();l.getChunk(b.offset(4000,0,4000));
                h.assertTrue(!Chunks.column(l,chair),"the room has been let go");
                ground=new NativeTestChunks();ground.hold(l,box.inflate(2));
                h.assertTrue(Chunks.column(l,chair),"and is back within the tick");
                HarriganVignette.build(f.in.getServer(),l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);
                var p=NativeTestPlayers.survival(h,"saved_hidden");f.players.add(p);
                p.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-3,180,0);p.hasChangedDimension();HarriganVignette.onArrive(p,place);
            })
            .thenWaitUntil(()->h.assertTrue(ground.ready()&&!bodies(l,box,LiteraryActor.HARRIGAN).isEmpty(),"he is in his chair"))
            .thenIdle(30)
            .thenExecute(()->h.assertTrue(bodies(l,box,LiteraryActor.HARRIGAN).size()==1,"one Harrigan: "+bodies(l,box,LiteraryActor.HARRIGAN).size()))
            .thenSucceed();
    }
    @AfterBatch(batch="saved_hidden0826") public static void hiddenDone(ServerLevel l){close();}
}
