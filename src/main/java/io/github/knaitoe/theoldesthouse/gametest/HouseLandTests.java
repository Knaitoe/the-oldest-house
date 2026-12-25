package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.BorderChangeListener;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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
    @GameTest(template="empty",batch="house_land_closing",timeoutTicks=2400)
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

    /** The four rooms that stood in the great staircase's well, at the heights of the manor where a column of the stack holds eight. */
    private static final List<LabyrinthPlace> WELL=List.of(LabyrinthPlace.SEANCE,LabyrinthPlace.WALLPAPER_NURSERY,LabyrinthPlace.BLIND_STRETCH,LabyrinthPlace.HOTEL);

    /** A House of the case's own, at an ordinary height; what the bench had is put back when the batch is over, however the case ended. */
    private static final class Manor implements AutoCloseable{
        static Manor open;
        final MinecraftServer server;final ServerLevel inside;final BlockPos origin;final HouseSavedData oldHouse;final LabyrinthData oldData;
        final NativeTestChunks chunks=new NativeTestChunks();
        Manor(GameTestHelper h,int coordinate){this(h,new BlockPos(coordinate,80,coordinate));}
        Manor(GameTestHelper h,BlockPos at){
            server=h.getLevel().getServer();inside=HouseTestLevel.get(server,HouseDimensions.INTERIOR);HouseTestLevel.get(server,HouseDimensions.OUTSIDE);
            origin=at;oldHouse=HouseSavedData.get(server);oldData=LabyrinthData.get(server);
            var house=new HouseSavedData();house.markSpawned(origin);house.markInteriorInitialized();
            var store=server.overworld().getDataStorage();store.set("the_oldest_house",house);store.set("the_oldest_house_labyrinth",new LabyrinthData());
            LabyrinthBuilder.clearAll();open=this;
        }
        LabyrinthData data(){return LabyrinthData.get(server);}
        /** Where a room stood before: in line with the manor, as every room of the older slots does. */
        BlockPos was(LabyrinthPlace place){var now=LabyrinthPlaces.base(origin,place);return now==null?null:WELL.contains(place)?new BlockPos(now.getX(),now.getY(),origin.getZ()+HouseLayout.CENTER_Z):now;}
        BoundingBox slotWas(LabyrinthPlace place){var by=was(place).subtract(LabyrinthPlaces.base(origin,place));return LabyrinthPlaces.slotBounds(origin,place).moved(by.getX(),by.getY(),by.getZ());}
        @Override public void close(){
            if(open!=this)return;open=null;chunks.close();LabyrinthBuilder.gateForGameTest(null);LabyrinthBuilder.clearAll();LabyrinthDoors.clearAll();FinaleArchitecture.clearAll();
            var store=server.overworld().getDataStorage();store.set("the_oldest_house",oldHouse);store.set("the_oldest_house_labyrinth",oldData);
        }
    }
    @AfterBatch(batch="house_land_well") public static void wellDone(ServerLevel l){if(Manor.open!=null)Manor.open.close();}
    @AfterBatch(batch="house_land_well_held") public static void heldDone(ServerLevel l){if(Manor.open!=null)Manor.open.close();}
    @AfterBatch(batch="house_land_well_halfway") public static void halfwayDone(ServerLevel l){if(Manor.open!=null)Manor.open.close();}
    @AfterBatch(batch="house_land_well_saved") public static void savedWellDone(ServerLevel l){if(Manor.open!=null)Manor.open.close();}
    @AfterBatch(batch="house_land_copy") public static void copyDone(ServerLevel l){SceneInstances.clear();if(Manor.open!=null)Manor.open.close();}
    @AfterBatch(batch="house_land_copy_people") public static void copyOfPeopleDone(ServerLevel l){SceneInstances.clear();if(Manor.open!=null)Manor.open.close();}

    /**
     * At ten heights of the manor in every twenty-four the séance, the nursery, the blind stretch and the hotel stood in the great
     * staircase's well. A reader who came into one was taken for someone on the stair, whether there was a stair yet or not, and put at the
     * head of it; and as often as they fell from there, put back.
     */
    @GameTest(template="empty",batch="house_land_well",timeoutTicks=200)
    public static void aReaderWhoComesIntoARoomIsNotPutOnTheStaircase(GameTestHelper h){
        var m=new Manor(h,305000);var p=NativeTestPlayers.survival(h,"in_the_room");var put=new ArrayList<String>();
        try{
            for(var place:WELL){
                var at=Vec3.atBottomCenterOf(LabyrinthPlaces.base(m.origin,place).offset(0,0,-2));p.teleportTo(m.inside,at.x,at.y,at.z,180,0);
                if(FinaleController.tickPlayer(p,m.origin)||p.position().distanceTo(at)>.01)put.add(place.id()+", from "+BlockPos.containing(at).toShortString()+" to "+p.blockPosition().toShortString());
            }
        }finally{NativeTestPlayers.remove(p);m.close();}
        h.assertTrue(put.isEmpty(),"readers who had come into a room were put on the staircase: "+put);h.succeed();
    }

    /**
     * Whoever such a room had already put there was held at the head of a stair that is only built nine halls in: they fell, and were put
     * back, for as long as they stayed. Where no stair stands nobody is on one, and the House brings them back by the door they came by.
     */
    @GameTest(template="empty",batch="house_land_well_held",timeoutTicks=200)
    public static void aReaderHeldWhereNoStairStandsIsBroughtBack(GameTestHelper h){
        var m=new Manor(h,307000);var p=NativeTestPlayers.survival(h,"held_in_the_well");var q=NativeTestPlayers.survival(h,"held_with_no_door");
        try{
            var head=StaircaseFire.threshold(m.origin);
            var hall=Vec3.atBottomCenterOf(LabyrinthPlaces.base(m.origin,LabyrinthPlace.GRAY_CORRIDOR).offset(0,0,-3));
            m.data().pushReturn(p.getUUID(),new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,hall,180,false,false));
            for(var reader:List.of(p,q)){
                var record=new CompoundTag();record.putString("Phase",FinaleProgress.Phase.STAIRCASE.name());record.putBoolean("Discovered",true);FinaleProgress.save(m.server,reader.getUUID(),record);
                reader.teleportTo(m.inside,head.getX()+.5,head.getY(),head.getZ()+.5,180,0);FinaleController.tickPlayer(reader,m.origin);
            }
            h.assertTrue(p.position().distanceTo(hall)<1.5,"a reader held where no stair stands is brought back by the door they came by: "+p.position());
            h.assertTrue(q.position().distanceTo(HideAndClap.manorRespawn(m.origin))<1.5,"and one who has no such door left, to the manor: "+q.position());
            for(var reader:List.of(p,q))h.assertTrue(FinaleProgress.phase(m.server,reader.getUUID())==FinaleProgress.Phase.UNSEEN,"neither is still on a stair");
        }finally{NativeTestPlayers.remove(p);NativeTestPlayers.remove(q);m.close();}
        h.succeed();
    }

    /**
     * A world saved while those rooms stood in the well. They are carved again where they belong, with their people and with what each reader
     * has done there, and no other room is touched; and the well is laid again where they were: no tread shut, nobody left hanging in it, and
     * what is a reader's own still there.
     */
    @GameTest(template="empty",batch="house_land_well_saved",timeoutTicks=12000)
    public static void aWorldSavedWithRoomsInTheStaircaseIsPutRight(GameTestHelper h){
        var m=new Manor(h,309000);var reader=UUID.randomUUID();var l=m.inside;var data=m.data();int copyWest=SceneInstances.shiftedOrigin(BlockPos.ZERO,1).getX();
        // The layout of the version before (it says so below, once everything is in place), every place standing, and one more séance made for a second reader.
        var standing=new ListTag();
        for(var place:LabyrinthPlace.values()){var b=m.was(place);if(b==null)continue;standing.add(StringTag.valueOf(place.id()));
            for(var spec:place.doors())data.putDoor(new LabyrinthData.Door(place.doorId(spec),NovelRooms.dimension(place),b.offset(spec.rel()),spec.facing(),spec.destination(),false));}
        var carved=new CompoundTag();carved.putLong("Origin",m.origin.asLong());carved.put("Places",standing);data.setState("labyrinth_places",carved);
        var one=new CompoundTag();for(var key:List.of("Filled","Carved","Built"))one.putBoolean(key,true);var kept=new CompoundTag();kept.putInt(reader.toString(),1);
        var copies=new CompoundTag();copies.putInt("Copies",1);copies.put("C1",one);copies.put("Kept",kept);copies.putBoolean("Settled",true);data.setStateEntry(SceneInstances.STATE,LabyrinthPlace.SEANCE.id(),copies);
        for(var spec:LabyrinthPlace.SEANCE.doors())data.putDoor(new LabyrinthData.Door(SceneInstances.doorId(LabyrinthPlace.SEANCE,1,spec.name()),HouseDimensions.INTERIOR,m.was(LabyrinthPlace.SEANCE).offset(copyWest,0,0).offset(spec.rel()),spec.facing(),spec.destination(),false));
        // Its people had been made, and the reader had found something there.
        for(var state:List.of(ClassicsVignettes.STATE,ClassicsVignettes.STATE+"@1")){var all=new CompoundTag();all.putBoolean("CastMade",true);for(int i=0;i<4;i++)all.putUUID("Actor"+i,UUID.randomUUID());data.setState(state,all);}
        var own=new CompoundTag();own.putInt("Found",1);ClassicsVignettes.save(data,reader,own);
        var guests=new CompoundTag();guests.putBoolean("Migrated",true);guests.putUUID("Actor0",UUID.randomUUID());data.setState(HotelVignette.WORLD_STATE,guests);
        var stair=new CompoundTag();stair.putBoolean("Requested",true);stair.putBoolean("Ready",true);stair.putInt("CarveVersion",FinaleArchitecture.CARVE_VERSION);stair.putLong("Origin",m.origin.asLong());data.setState("finale_architecture_049",stair);
        // The reader had gone on from the hotel, which they had come to from a plain hall.
        var hall=new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,Vec3.atBottomCenterOf(m.was(LabyrinthPlace.GRAY_CORRIDOR).offset(0,0,-3)),180,true,false);
        data.pushReturn(reader,hall);data.pushReturn(reader,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,Vec3.atBottomCenterOf(m.was(LabyrinthPlace.HOTEL).offset(0,1,-3)),180,true,false));
        // What the hotel left on the stair.
        var hotel=m.slotWas(LabyrinthPlace.HOTEL);var room=m.was(LabyrinthPlace.HOTEL);var chest=room.offset(3,1,-6);
        var treads=FinaleArchitecture.staircaseRoute(m.origin).stream().filter(hotel::isInside).limit(3).toList();h.assertTrue(treads.size()==3,"the stair passes where the hotel stood: "+treads);
        m.chunks.request(l,AABB.of(hotel));Entity[] left=new Entity[4];
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(m.chunks.ready(),"the ground the hotel stood on"))
            .thenExecute(()->{
                for(var at:treads)l.setBlock(at,Blocks.WHITE_TERRACOTTA.defaultBlockState(),2);
                l.setBlock(chest.below(),Blocks.WHITE_TERRACOTTA.defaultBlockState(),2);l.setBlock(chest,Blocks.CHEST.defaultBlockState(),2);((ChestBlockEntity)l.getBlockEntity(chest)).setItem(0,new ItemStack(Items.CANDLE,3));
                var guest=ClassicsRegistry.ACTOR.get().create(l);guest.appearance(1,true,false);left[0]=guest;left[1]=HotelRegistry.HOSE.get().create(l);
                var wolf=EntityType.WOLF.create(l);wolf.setOwnerUUID(reader);wolf.setTame(true,false);wolf.setOrderedToSit(true);left[2]=wolf;left[3]=new ItemEntity(l,0,0,0,new ItemStack(Items.DIAMOND));
                for(int i=0;i<4;i++){left[i].moveTo(room.getX()+6.5+i,room.getY()+1,room.getZ()-20.5,0,0);left[i].setNoGravity(true);h.assertTrue(l.addFreshEntity(left[i]),"left in the well: "+left[i]);}
                // As the server is started again: nothing is held, and nothing has been asked for. Only now is it a world of the version before: the stair is looked after every tick,
                // and a well swept while its ground was still coming in here would have been swept before anybody was left in it.
                data.setBuilt(155,m.origin);FinaleArchitecture.clearAll();m.chunks.close();LabyrinthBuilder.gateForGameTest(true);
                h.assertTrue(LabyrinthBuilder.ensureReachable(m.server),"every hall that stood is open as before");
                var queued=Arrays.stream(LabyrinthPlace.values()).filter(LabyrinthBuilder::isQueued).toList();
                h.assertTrue(new HashSet<>(queued).equals(new HashSet<>(WELL)),"the four rooms, and only they, are to be carved again: "+queued);
                for(var place:WELL)h.assertTrue(!LabyrinthBuilder.isPlaceReady(m.data(),place),"nobody is led to "+place.id()+" before it stands");
                h.assertTrue(!SceneInstances.built(m.data(),LabyrinthPlace.SEANCE,1),"nor to the second reader's séance");
                h.assertTrue(!FinaleArchitecture.ready(m.server),"nor onto a stair with a hotel in it");
                h.assertTrue(m.data().returns(reader).equals(List.of(hall)),"and nobody's way back leads into the well: "+m.data().returns(reader));
            })
            .thenWaitUntil(()->h.assertTrue(FinaleArchitecture.ready(m.server),"the stair is whole again"))
            .thenExecute(()->{for(var place:WELL)m.chunks.request(l,AABB.of(m.slotWas(place)));})
            .thenWaitUntil(()->h.assertTrue(m.chunks.ready(),"the ground where the rooms stood"))
            .thenExecute(()->{
                var plan=new HashMap<BlockPos,BlockState>();for(var placement:FinaleArchitecture.plan(m.origin))plan.put(placement.pos(),placement.block());
                int wrong=0;BlockPos first=null;var air=Blocks.AIR.defaultBlockState();
                for(var place:WELL)for(var at:BlockPos.betweenClosed(corner(m.slotWas(place),false),corner(m.slotWas(place),true)))if(!l.getBlockState(at).equals(plan.getOrDefault(at,air))&&++wrong==1)first=at.immutable();
                h.assertTrue(wrong==0,"the well is as it is drawn where the rooms stood: "+wrong+" blocks are not, the first "+(first==null?"":l.getBlockState(first)+" at "+first.toShortString()));
                h.assertTrue(l.getEntity(left[0].getUUID())==null&&l.getEntity(left[1].getUUID())==null,"nobody of the séance's and nothing of the hotel's is left hanging in the well");
                h.assertTrue(l.getEntity(left[2].getUUID()) instanceof Wolf&&l.getEntity(left[3].getUUID()) instanceof ItemEntity,"a reader's dog, and what a reader dropped, are");
                var spilled=l.getEntitiesOfClass(ItemEntity.class,AABB.of(hotel),e->e.getItem().is(Items.CANDLE));h.assertTrue(spilled.isEmpty(),"and the hotel's cupboards are not emptied down the stair: "+spilled);
                m.chunks.close();
                LabyrinthBuilder.ensureBuilt(m.server);LabyrinthBuilder.drainDueGameTest(m.server);var now=m.data();
                h.assertTrue(LabyrinthBuilder.isBuilt(m.server),"the four rooms stand, and the layout is current");
                for(var place:WELL)for(var spec:place.doors()){var door=now.door(place.doorId(spec));h.assertTrue(door!=null&&door.lower.equals(LabyrinthPlaces.base(m.origin,place).offset(spec.rel())),"the door "+place.doorId(spec)+" is where the room is: "+(door==null?null:door.lower));}
                h.assertTrue(!LabyrinthPlaces.slotBounds(m.origin,LabyrinthPlace.HOTEL).intersects(hotel),"and the hotel is not where it was");
                ClassicsVignettes.ensureCast(l,LabyrinthPlaces.base(m.origin,LabyrinthPlace.SEANCE));
                var family=ClassicsVignettes.cast(l);h.assertTrue(family.size()==4&&family.stream().allMatch(a->LabyrinthPlaces.slotBounds(m.origin,LabyrinthPlace.SEANCE).isInside(a.blockPosition())),"the family sits at its table again: "+family);
                h.assertTrue(!HotelVignette.world(now).hasUUID("Actor0"),"and the hotel's people are to be made there");
                h.assertTrue(ClassicsVignettes.personal(now,reader).getInt("Found")==1,"what a reader found there is still theirs");
            })
            .thenWaitUntil(()->h.assertTrue(SceneInstances.built(m.data(),LabyrinthPlace.SEANCE,1),"the second reader's séance stands again"))
            .thenExecute(()->{
                var door=SceneInstances.entry(m.data(),LabyrinthPlace.SEANCE,1);var b=SceneInstances.base(m.server,LabyrinthPlace.SEANCE,1);
                h.assertTrue(door.lower.equals(b.offset(LabyrinthPlace.SEANCE.doors().getFirst().rel())),"its door is where it is: "+door.lower+", "+b);
                h.assertTrue(SceneInstances.kept(m.data(),reader,LabyrinthPlace.SEANCE)==1&&!ClassicsVignettes.world(m.data(),1).getBoolean("CastMade"),"it is still that reader's, and its family is to be made there");
                // Once: a stair somebody has walked since is not laid again, and no room is carved a third time.
                var mark=treads.getFirst();l.setBlock(mark,Blocks.GOLD_BLOCK.defaultBlockState(),2);LabyrinthBuilder.clearAll();LabyrinthBuilder.gateForGameTest(true);
                h.assertTrue(LabyrinthBuilder.ensureBuilt(m.server)&&LabyrinthBuilder.pendingCount()==0&&FinaleArchitecture.ready(m.server),"started again, the world has nothing more to put right");
                for(int i=0;i<4;i++)FinaleArchitecture.tick(m.server);h.assertTrue(l.getBlockState(mark).is(Blocks.GOLD_BLOCK),"and the stair is left as it is");
                m.close();
            })
            .thenSucceed();
    }

    /**
     * 0.4.835: a story's further copy goes up a little at a time, and the server may stop between its last block and what goes over them. The start
     * after that had given it out as it was: with a bare lectern in place of the story's own reading stand, for good.
     */
    @GameTest(template="empty",batch="house_land_copy",timeoutTicks=12000)
    public static void aCopyAStopCutShortGetsWhatWasStillToGoOverIt(GameTestHelper h){
        var m=new Manor(h,313000);var place=LabyrinthPlace.CONFESSION;var shifted=SceneInstances.shiftedOrigin(m.origin,1);var b=LabyrinthPlaces.base(shifted,place);
        var asked=new CompoundTag();asked.putInt("Copies",1);m.data().setStateEntry(SceneInstances.STATE,place.id(),asked);
        java.util.function.Supplier<CompoundTag> copy=()->m.data().stateEntry(SceneInstances.STATE,place.id()).getCompound("C1");
        var slot=LabyrinthPlaces.slotBounds(shifted,place);var rock=new BlockPos(slot.minX()+1,slot.minY()+1,slot.minZ()+1);
        h.startSequence()
            .thenWaitUntil(()->{var at=b.offset(LiteraryRooms.source(place));h.assertTrue(Chunks.here(m.inside,at)&&m.inside.getBlockState(at).is(Blocks.LECTERN),"the copy's own builder is through: its paper lies on a plain stand");})
            .thenExecute(()->{
                h.assertTrue(!copy.get().getBoolean("Built"),"and what goes over it is still to come");
                h.assertTrue(!m.inside.getBlockState(rock).isAir()&&m.inside.setBlock(rock,Blocks.AIR.defaultBlockState(),2),"there is a hole in the rock round it");
                SceneInstances.clear(); // The server stops, and starts again.
            })
            .thenIdle(1)
            .thenWaitUntil(()->h.assertTrue(copy.get().getBoolean("Built"),"the copy is given out"))
            .thenExecute(()->m.chunks.request(m.inside,AABB.of(LabyrinthPlaces.slotBounds(shifted,place))))
            .thenWaitUntil(()->h.assertTrue(m.chunks.ready(),"its ground"))
            .thenExecute(()->{
                var stand=m.inside.getBlockState(b.offset(LiteraryRooms.source(place)));
                h.assertTrue(!stand.isAir()&&!stand.is(Blocks.LECTERN),"its paper lies on the story's own stand: "+stand);
                h.assertTrue(!m.inside.isEmptyBlock(rock),"the rock round it is whole: the copy has been gone through from the beginning");
                h.assertTrue(SceneCraft.done(m.server,shifted,place)&&m.data().state(SceneHuntReview.STATE).getBoolean(shifted.asLong()+":"+place.id()),"everything that goes over a scene has gone over it");
                h.assertTrue(m.data().door(SceneInstances.doorId(place,1,OnwardDoors.name(place)))!=null,"and it has its way on");
            })
            .thenIdle(1)
            .thenSucceed();
    }

    /**
     * 0.4.835: a copy that a stop cuts short is cleared and gone through from the beginning. The boys of the shallows are made once for each copy, in the
     * middle of its building, and it is written down which they are: with that note left standing it would have been given out without them.
     */
    @GameTest(template="empty",batch="house_land_copy_people",timeoutTicks=12000)
    public static void aCopyThatIsGoneThroughAgainHasItsPeopleAgainAndNothingTwice(GameTestHelper h){
        var m=new Manor(h,317000);var place=LabyrinthPlace.SHALLOWS;var out=HouseTestLevel.get(m.server,HouseDimensions.OUTSIDE);
        var b=LabyrinthPlaces.base(SceneInstances.shiftedOrigin(m.origin,1),place);var stray=b.offset(-24,9,-20);
        var asked=new CompoundTag();asked.putInt("Copies",1);m.data().setStateEntry(SceneInstances.STATE,place.id(),asked);
        java.util.function.BooleanSupplier built=()->m.data().stateEntry(SceneInstances.STATE,place.id()).getCompound("C1").getBoolean("Built");
        java.util.function.IntSupplier boys=()->out.getEntitiesOfClass(LakeCongregantEntity.class,new AABB(b).inflate(60)).size();
        java.util.function.IntSupplier stands=()->out.getEntitiesOfClass(net.minecraft.world.entity.decoration.ArmorStand.class,new AABB(b).inflate(60)).size();
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(boys.getAsInt()>0,"the boys are in the water"))
            .thenExecute(()->{
                h.assertTrue(boys.getAsInt()==3&&!built.getAsBoolean(),"all three, while the copy is still being built: "+boys.getAsInt());
                h.assertTrue(out.isEmptyBlock(stray)&&out.setBlock(stray,Blocks.SPRUCE_LEAVES.defaultBlockState(),2),"a bough hangs over the water");
                var stand=new net.minecraft.world.entity.decoration.ArmorStand(out,b.getX()+.5,b.getY()+3,b.getZ()-20.5);stand.setNoGravity(true);
                h.assertTrue(out.addFreshEntity(stand)&&stands.getAsInt()==1,"and somebody has been stood there");
                // The server stops, and starts again with what it has saved.
                SceneInstances.clear();var saved=m.data().save(new CompoundTag(),m.server.registryAccess());
                m.server.overworld().getDataStorage().set("the_oldest_house_labyrinth",LabyrinthData.FACTORY.deserializer().apply(saved,m.server.registryAccess()));
            })
            .thenIdle(1)
            .thenWaitUntil(()->h.assertTrue(stands.getAsInt()==0&&boys.getAsInt()>0,"what stood there is gone, and the boys are in the water again"))
            .thenExecute(()->{
                h.assertTrue(boys.getAsInt()==3,"three of them, and no more: "+boys.getAsInt());
                h.assertTrue(out.isEmptyBlock(stray),"and nothing is left of what this building does not lay itself");
            })
            .thenIdle(1)
            .thenWaitUntil(()->h.assertTrue(built.getAsBoolean(),"the copy is given out"))
            .thenSucceed();
    }

    /**
     * Most worlds are saved before every place in them stands: their layout has no number yet, only the list of what has been carved. It is
     * no different there; and where a manor's height never brought a room into the well, nothing is touched.
     */
    @GameTest(template="empty",batch="house_land_well_halfway",timeoutTicks=200)
    public static void aWorldStillBeingCarvedLosesOnlyTheRoomsInTheWell(GameTestHelper h){
        for(int y:new int[]{80,90}){
            var m=new Manor(h,new BlockPos(311000,y,311000));
            try{
                boolean inTheWell=y==80;
                // All but two halls stood, by the record the version before kept while it carved.
                var waiting=Set.of(LabyrinthPlace.STONE_LANDING,LabyrinthPlace.DARK_EDGE);var built=new ListTag();
                for(var place:LabyrinthPlace.values())if(place.slot()>=0&&!waiting.contains(place))built.add(StringTag.valueOf(place.id()));
                var progress=new CompoundTag();progress.putLong("Origin",m.origin.asLong());progress.putInt("Version",155);progress.put("Built",built);m.data().setState(LabyrinthBuilder.PROGRESS,progress);
                LabyrinthBuilder.gateForGameTest(true);LabyrinthBuilder.ensureReachable(m.server);
                var queued=Arrays.stream(LabyrinthPlace.values()).filter(LabyrinthBuilder::isQueued).collect(Collectors.toSet());
                var expected=new HashSet<>(waiting);if(inTheWell)expected.addAll(WELL);
                h.assertTrue(queued.equals(expected),"with the manor at "+y+", to be carved: "+queued+", and not "+expected);
                h.assertTrue(m.data().state(LabyrinthBuilder.PROGRESS).getList("Built",Tag.TAG_STRING).size()==built.size()-(inTheWell?WELL.size():0),"and the rest of the record is as it was");
            }finally{m.close();}
        }
        h.succeed();
    }
    private static BlockPos corner(BoundingBox box,boolean far){return far?new BlockPos(box.maxX(),box.maxY(),box.maxZ()):new BlockPos(box.minX(),box.minY(),box.minZ());}
}
