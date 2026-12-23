package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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

    /** A body in the chair that the House has no record of, as after a world is put back from an older copy of its records, is his. */
    @GameTest(template="empty",batch="saved_unknown0826",timeoutTicks=2400)
    public static void aBodyTheRecordsHaveLostIsStillHis(GameTestHelper h){
        var f=fixture(h);var l=f.in;var place=LabyrinthPlace.HARRIGAN;var b=f.base(place);var box=HarriganWake.bounds(b);
        ground.hold(l,box.inflate(2));f.built.add(place);
        h.startSequence().thenWaitUntil(()->h.assertTrue(ground.ready(),"the room's ground is loaded"))
            .thenExecute(()->{
                HarriganVignette.build(f.in.getServer(),l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);
                var p=NativeTestPlayers.survival(h,"saved_unknown");f.players.add(p);
                p.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-3,180,0);p.hasChangedDimension();HarriganVignette.onArrive(p,place);
            })
            .thenWaitUntil(()->h.assertTrue(bodies(l,box,LiteraryActor.HARRIGAN).size()==1,"he is in his chair: "+bodies(l,box,LiteraryActor.HARRIGAN).size()))
            .thenExecute(()->{
                var his=bodies(l,box,LiteraryActor.HARRIGAN).getFirst().getUUID();
                f.data().setState(HarriganVignette.ID,new net.minecraft.nbt.CompoundTag());HarriganVignette.onArrive(f.players.getFirst(),place);
                var now=bodies(l,box,LiteraryActor.HARRIGAN);h.assertTrue(now.size()==1&&now.getFirst().getUUID().equals(his),"one Harrigan, and the same one: "+now.size());
            }).thenSucceed();
    }
    @AfterBatch(batch="saved_unknown0826") public static void unknownDone(ServerLevel l){close();}

    /** The one who waits at the foot of the great staircase, asked after as the stair's ground comes back, before they are back with it. */
    @GameTest(template="empty",batch="saved_witness0826",timeoutTicks=2400)
    public static void theWitnessIsThereOnceHoweverOftenTheStairIsLeft(GameTestHelper h){
        close();var l=HouseTestLevel.get(h.getLevel().getServer());var origin=new BlockPos(598500,0,598500);
        var at=FinaleArchitecture.base(origin).offset(-12,FinaleArchitecture.ARENA,43);var box=new AABB(at).inflate(6);
        java.util.function.IntSupplier standing=()->l.getEntitiesOfClass(FinaleWitness.class,box,Entity::isAlive).size();
        ground=new NativeTestChunks();ground.hold(l,box);
        h.startSequence().thenWaitUntil(()->h.assertTrue(ground.ready(),"the foot of the stair is loaded"))
            .thenExecute(()->{
                for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)l.setBlock(at.offset(x,-1,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),2);
                FinaleController.ensureWitness(l,origin);h.assertTrue(standing.getAsInt()==1,"someone waits there: "+standing.getAsInt());ground.close();
            })
            .thenWaitUntil(()->{java.util.concurrent.locks.LockSupport.parkNanos(2_000_000L);h.assertTrue(l.getChunkSource().getChunkNow(at.getX()>>4,at.getZ()>>4)==null,"the ground is let go");})
            .thenExecute(()->{ground=new NativeTestChunks();ground.hold(l,box);FinaleController.ensureWitness(l,origin);})
            .thenWaitUntil(()->h.assertTrue(ground.ready(),"the foot of the stair is back"))
            .thenExecute(()->FinaleController.ensureWitness(l,origin)).thenIdle(5)
            .thenExecute(()->{
                h.assertTrue(standing.getAsInt()==1,"one waits there: "+standing.getAsInt());
                // An older world has one for every time the stair was gone back to.
                for(int i=0;i<2;i++){var more=FinaleRegistry.WITNESS.get().create(l);more.moveTo(Vec3.atBottomCenterOf(at));l.addFreshEntity(more);}
                FinaleController.ensureWitness(l,origin);h.assertTrue(standing.getAsInt()==1,"and the others are let go: "+standing.getAsInt());
                for(var e:l.getEntitiesOfClass(FinaleWitness.class,box))e.discard();
            }).thenSucceed();
    }
    @AfterBatch(batch="saved_witness0826") public static void witnessDone(ServerLevel l){close();}

    /** The places looked at by every run: those found with somebody or something twice, and two whose people are many or far apart. */
    private static final String LOOKED_AT="POLYBIUS,GOATMAN,MAPPING_INTERIOR,NIGHT_COLLECTION,LAKE_HOUSE,THREE_FINGERS";
    /**
     * A story's reader comes in, looks about for a few seconds and goes, its ground is let go and saved, and they come straight back while
     * the blocks are there and the people are still on their way. Whoever and whatever stood in it is there once.
     * -Dthe_oldest_house.builtPlaces=THE_LIST,WAY_OUT looks at those places instead, STORIES at every story (some twenty minutes) and HALLS
     * at every place that is no story.
     */
    @GameTest(template="empty",batch="saved_every0826",timeoutTicks=400000)
    public static void aStoryHasWhoItHadWhenItsReaderComesStraightBack(GameTestHelper h){
        var f=fixture(h);var server=f.in.getServer();SceneInstances.fixtureCap(1);
        var only=Set.of(System.getProperty("the_oldest_house.builtPlaces",LOOKED_AT).split(","));
        var places=new ArrayDeque<LabyrinthPlace>();for(var place:LabyrinthPlace.values())if(f.base(place)!=null&&(only.contains(place.name())||only.contains(place.isVignette()?"STORIES":"HALLS")))places.add(place);
        int all=places.size();var wrong=new ArrayList<String>();int[] step={0},waited={0},looked={0};var chunks=new HashSet<ChunkPos>();
        var reader=new ServerPlayer[1];var before=new TreeMap<String,Integer>();
        h.onEachTick(()->{
            var place=places.peek();
            if(place==null){
                SceneInstances.fixtureCap(null);
                if(looked[0]!=all)wrong.add("only "+looked[0]+" of "+all+" stories were gone into");
                if(!wrong.isEmpty())h.fail(wrong.size()+" stories were not as they had been: "+String.join("; ",wrong));
                h.succeed();return;
            }
            ServerLevel l=f.level(place);var b=f.base(place);var r=LabyrinthPlaces.reach(f.origin,place);
            var box=new AABB(r.minX(),r.minY(),r.minZ(),r.maxX()+1,r.maxY()+1,r.maxZ()+1);waited[0]++;
            switch(step[0]){
                case 0->{
                    if(chunks.isEmpty()){
                        ground=new NativeTestChunks();
                        for(var part:LabyrinthBuilder.ground(f.origin,place)){
                            ground.request(l,new AABB(part[0],b.getY(),part[2],part[1]+1,b.getY()+1,part[3]+1));
                            for(int x=part[0]>>4;x<=part[1]>>4;x++)for(int z=part[2]>>4;z<=part[3]>>4;z++)chunks.add(new ChunkPos(x,z));
                        }
                    }
                    if(!ground.ready()||!LabyrinthBuilder.groundHere(l,f.origin,place))return;
                    LabyrinthBuilder.buildOne(server,place);f.built.add(place);
                    reader[0]=NativeTestPlayers.survival(h,"saved_"+place.ordinal());f.players.add(reader[0]);
                    if(comeIn(f,reader[0],place))looked[0]++;
                    step[0]=1;waited[0]=0;
                }
                // Long enough for whoever is made on the scene's own clock.
                case 1->{
                    if(waited[0]<120)return;
                    before.clear();before.putAll(there(l,box));
                    var p=reader[0];p.stopRiding();p.teleportTo(h.getLevel(),h.absolutePos(BlockPos.ZERO).getX()+.5,h.absolutePos(BlockPos.ZERO).getY()+1,h.absolutePos(BlockPos.ZERO).getZ()+.5,0,0);p.hasChangedDimension();
                    ground.close();step[0]=2;waited[0]=0;
                }
                case 2->{
                    if(chunks.stream().anyMatch(c->l.getChunkSource().getChunkNow(c.x,c.z)!=null)&&waited[0]<1500){java.util.concurrent.locks.LockSupport.parkNanos(2_000_000L);return;}
                    if(waited[0]>=1500)wrong.add(place+": its ground was never let go");
                    ground=new NativeTestChunks();ground.hold(l,new AABB(b).inflate(24));comeIn(f,reader[0],place);
                    step[0]=3;waited[0]=0;
                }
                case 3->{
                    for(var part:LabyrinthBuilder.ground(f.origin,place))ground.request(l,new AABB(part[0],b.getY(),part[2],part[1]+1,b.getY()+1,part[3]+1));
                    if(!ground.ready()){waited[0]=0;return;}
                    if(waited[0]<120)return;
                    var now=there(l,box);var twice=new ArrayList<String>();
                    now.forEach((what,n)->{int was=before.getOrDefault(what,0);if(n>was&&was>0)twice.add(what+" "+was+" then "+n);});
                    if(!twice.isEmpty())wrong.add(place+" "+String.join(", ",twice));
                    com.mojang.logging.LogUtils.getLogger().info("{} of {}: {} {}",all-places.size()+1,all,place,twice.isEmpty()?"has who it had":String.join(", ",twice));
                    NativeTestPlayers.remove(reader[0]);f.players.remove(reader[0]);
                    for(var e:l.getEntitiesOfClass(Entity.class,box,e->!(e instanceof net.minecraft.world.entity.player.Player)))e.discard();
                    ground.close();chunks.clear();places.remove();step[0]=0;waited[0]=0;
                }
                default->{}
            }
        });
    }
    @AfterBatch(batch="saved_every0826") public static void everyDone(ServerLevel l){SceneInstances.fixtureCap(null);close();}

    /** In at the story's door, as the door itself brings a reader. */
    private static boolean comeIn(LiteraryTests.Fixture f,ServerPlayer p,LabyrinthPlace place){
        var door=SceneInstances.copyable(place)?SceneInstances.enter(p,place).door():SceneInstances.entry(f.data(),place,0);if(door==null)return false;
        var b=f.base(place);p.stopRiding();p.teleportTo(f.level(place),b.getX()+.5,b.getY(),b.getZ()-3,180,0);p.hasChangedDimension();
        p.setNoGravity(true);p.setDeltaMovement(Vec3.ZERO);
        VignetteGate.begin(p,place);f.data().visit(p.getUUID(),place);LabyrinthDoors.scenesArrived(p,place,door);return true;
    }
    /** How many of everything that is not a block stand in a place: a person by their part, anything else by what it is and is called. */
    private static Map<String,Integer> there(ServerLevel l,AABB box){
        var out=new TreeMap<String,Integer>();
        for(var e:l.getEntitiesOfClass(Entity.class,box,e->e.isAlive()&&!(e instanceof net.minecraft.world.entity.player.Player))){
            var what=BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
            if(e instanceof LiteraryActor a)what+=" role "+a.role()+(a.role()==LiteraryActor.STRANGER?"/"+a.phase():"");
            else if(!e.getTags().isEmpty())what+=" "+new TreeSet<>(e.getTags());
            // What a picture shows is part of what it is: a bin in somebody's hands is not a second truck.
            if(e instanceof net.minecraft.world.entity.Display.BlockDisplay)what+=" "+e.saveWithoutId(new net.minecraft.nbt.CompoundTag()).get("block_state");
            out.merge(what,1,Integer::sum);
        }
        return out;
    }
}
