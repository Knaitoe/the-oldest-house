package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseInternalTeleport;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Labyrinth entry doors and vestibules shared by more than one explorer. */
@GameTestHolder(TheOldestHouse.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SharedDoorTests {
    private SharedDoorTests() {}

    private static Vec3 at(LabyrinthData.Door entry, double into, double side) {
        Direction toRoom = entry.facing.getOpposite();
        Direction across = toRoom.getClockWise();
        return Vec3.atBottomCenterOf(entry.lower)
                .add(toRoom.getStepX() * into + across.getStepX() * side, 0, toRoom.getStepZ() * into + across.getStepZ() * side);
    }

    static void put(ServerPlayer player, ServerLevel level, Vec3 pos) {
        player.teleportTo(level, pos.x, pos.y, pos.z, 0, 0);
        player.setDeltaMovement(Vec3.ZERO);
    }

    private static boolean open(ServerLevel level, LabyrinthData.Door entry) {
        var state = level.getBlockState(entry.lower);
        return state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.OPEN);
    }

    @GameTest(template = "empty", batch = "shared_doors", timeoutTicks = 600)
    public static void entryDoorsShutOncePerCrossingAndNeverOnAnotherExplorer(GameTestHelper h) {
        var server = h.getLevel().getServer();
        HouseTestLevel.get(server);
        HouseTestLevel.get(server, HouseDimensions.OUTSIDE);
        var storage = server.overworld().getDataStorage();
        var oldHouse = HouseSavedData.get(server);
        var oldData = LabyrinthData.get(server);
        var origin = new BlockPos(56000, 80, 56000);
        var house = new HouseSavedData();
        house.markSpawned(origin);
        storage.set("the_oldest_house", house);
        storage.set("the_oldest_house_labyrinth", new LabyrinthData());
        LabyrinthBuilder.clearAll();
        LabyrinthBuilder.gateForGameTest(true);
        ServerPlayer a = null, b = null;
        try {
            LabyrinthBuilder.ensureReachable(server);
            LabyrinthBuilder.drainDueGameTest(server);
            var data = LabyrinthData.get(server);
            var entry = data.door(LabyrinthPlace.JUNCTION.entryDoorId());
            h.assertTrue(entry != null, "the junction's entry door stands");
            ServerLevel level = server.getLevel(entry.dimension);
            a = NativeTestPlayers.survival(h, "shared_door_a");
            b = NativeTestPlayers.survival(h, "shared_door_b");
            a.setNoGravity(true);
            b.setNoGravity(true);
            put(b, level, at(entry, 12, 0));

            // Walking in, the door shuts behind once.
            put(a, level, at(entry, 1.5, 0));
            LabyrinthDoors.tickPlayer(a, origin);
            put(a, level, at(entry, 3.0, 0));
            LabyrinthDoors.tickPlayer(a, origin);
            h.assertTrue(!open(level, entry), "the entry door shuts behind an explorer well inside");

            // Turning back, they open it from a step away; it is not shut on them again.
            LabyrinthDoors.use(a, entry);
            h.assertTrue(open(level, entry), "the explorer opens the entry door from inside");
            for (int i = 0; i < 5; i++) LabyrinthDoors.tickPlayer(a, origin);
            put(a, level, at(entry, 3.4, 0));
            LabyrinthDoors.tickPlayer(a, origin);
            h.assertTrue(open(level, entry), "a door just opened from reach is not shut again before the explorer crosses");

            // Another explorer in the doorway keeps it open while the first walks in again.
            put(a, level, at(entry, 0.5, 0));
            LabyrinthDoors.tickPlayer(a, origin);
            put(b, level, at(entry, -0.4, 0.5));
            put(a, level, at(entry, 4.0, 0));
            LabyrinthDoors.tickPlayer(a, origin);
            h.assertTrue(open(level, entry), "the door is not shut on another explorer in the doorway");
            put(b, level, at(entry, 12, 0));
            LabyrinthDoors.tickPlayer(a, origin);
            h.assertTrue(!open(level, entry), "once the doorway is clear the door shuts behind");

            // Walking back down a vestibule rebuilt wider by another explorer's
            // corridor returns this one inside the three-wide hallway, not its wall.
            var hallwayDoor = origin.offset(io.github.knaitoe.theoldesthouse.house.HouseLayout.AXIS_X, 1,
                    io.github.knaitoe.theoldesthouse.house.HouseImpossibleHallway.END_Z_OFFSET);
            data.putDoor(new LabyrinthData.Door("hallway_end", HouseDimensions.INTERIOR, hallwayDoor, Direction.NORTH,
                    LabyrinthData.toPlace(LabyrinthPlace.JUNCTION), false));
            data.pushReturn(a.getUUID(), new LabyrinthData.Waypoint(HouseDimensions.INTERIOR, Vec3.atBottomCenterOf(hallwayDoor),
                    Direction.NORTH.toYRot(), true));
            put(a, level, at(entry, -6.5, 2.6));
            LabyrinthDoors.tickPlayer(a, origin);
            h.assertTrue(io.github.knaitoe.theoldesthouse.house.HouseImpossibleHallway.isInsideWalkableVolume(origin, a.getX(), a.getY(), a.getZ()),
                    "a walk-back from a wide vestibule lands inside the hallway: " + a.position());
            put(a, level, at(entry, 4.0, 0));

            // A copied vestibule leaves the cells another explorer occupies.
            var mark = BlockPos.containing(at(entry, -2, 1)).above();
            var far = BlockPos.containing(at(entry, -4, -1)).above();
            put(b, level, Vec3.atBottomCenterOf(mark.below()));
            level.setBlock(mark.above(), Blocks.GLASS.defaultBlockState(), 3);
            level.setBlock(far, Blocks.GLASS.defaultBlockState(), 3);
            var source = new LabyrinthData.Door("shared_source", entry.dimension, entry.lower.above(30), entry.facing, "", true);
            for (int s = -7; s <= 7; s++) for (int y = 0; y <= 7; y++) for (int k = 0; k <= 16; k++)
                level.setBlock(source.lower.relative(source.facing, k).relative(source.facing.getClockWise(), s).above(y), Blocks.AIR.defaultBlockState(), 3);
            LabyrinthDoors.copyVestibule(level, source, level, entry, net.minecraft.world.level.block.Rotation.NONE, a);
            h.assertTrue(level.getBlockState(mark.above()).is(Blocks.GLASS), "the copy leaves what stands against another explorer");
            h.assertTrue(level.getBlockState(far).isAir(), "the rest of the vestibule is copied");
            h.succeed();
        } finally {
            if (a != null) NativeTestPlayers.remove(a);
            if (b != null) NativeTestPlayers.remove(b);
            LabyrinthBuilder.gateForGameTest(null);
            LabyrinthBuilder.clearAll();
            LabyrinthDoors.clearAll();
            storage.set("the_oldest_house", oldHouse);
            storage.set("the_oldest_house_labyrinth", oldData);
        }
    }
    /**
     * Run 1597 (the live proof, 0.4.564): two readers came through the trailer's door, and the one taking a cousin's place was then put
     * where that cousin stood, at the camp, in the same tick. The server was behind, and handled that reader's answer to both moves and
     * their first step together; it measured the step from where the door had put them, not from the camp, and sent them back ("moved
     * too quickly"). Every move the game makes is now where the next step is measured from (TeleportBaselineMixin). Fails without it.
     */
    @GameTest(template = "empty", batch = "shared_doors_second_place", timeoutTicks = 100)
    public static void aReaderPutInASecondPlaceStepsOnFromThere(GameTestHelper h) {
        var p = h.makeMockServerPlayerInLevel();
        // 0.4.568 (run 1599): the reader leaves with the case. Left standing, they were a resident player for every later case that
        // needs a world nobody is in (two of the structure cases failed on them).
        try { secondPlace(h, p); } finally { NativeTestPlayers.remove(p); }
        h.succeed();
    }

    private static void secondPlace(GameTestHelper h, ServerPlayer p) {
        var c = p.connection;
        Vec3 hall = Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1, 12, 1)));
        c.teleport(hall.x, hall.y, hall.z, 0, 0);
        // A tick: the reader's steps are measured from the hall, as anyone's are who stands in one.
        c.tick();
        // The door puts them through (its own move), and the story then puts them where their part begins, before the next tick.
        Vec3 door = hall.add(0, 0, 2), place = hall.add(8, 0, -9);
        HouseInternalTeleport.shiftPlayerOnly(p, door, 0, 0);
        c.teleport(place.x, place.y, place.z, 0, 0);
        // Their game answers the last move and takes a step, both before the server's next tick, as on a server that is behind.
        c.handleAcceptTeleportPacket(new ServerboundAcceptTeleportationPacket(awaiting(c)));
        c.handleMovePlayer(new ServerboundMovePlayerPacket.Pos(place.x + .1, place.y, place.z, false));
        h.assertTrue(Math.abs(p.getX() - (place.x + .1)) < 1e-6 && Math.abs(p.getZ() - place.z) < 1e-6,
                "a reader put in a second place takes their next step from there (at " + p.position() + ", stepped to " + place.add(.1, 0, 0) + ")");
    }

    /** The number of the last move the server has told this reader's game of, which their game answers with. */
    private static int awaiting(ServerGamePacketListenerImpl c) {
        try {
            var field = ServerGamePacketListenerImpl.class.getDeclaredField("awaitingTeleport");
            field.setAccessible(true);
            return field.getInt(c);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
    private static LiteraryTests.Fixture hall;
    @AfterBatch(batch="shared_hall") public static void cleanHall(ServerLevel l){if(hall!=null){hall.close();hall=null;}LabyrinthDoors.clearAll();
        // For half a minute whoever goes by the same door is dealt the same place, and the next case's junction stands where this one's did.
        GroupCrossings.forget();}
    @AfterBatch(batch="shared_wider") public static void cleanWider(ServerLevel l){cleanHall(l);}
    @AfterBatch(batch="shared_animal") public static void cleanAnimal(ServerLevel l){cleanHall(l);}
    @AfterBatch(batch="shared_up") public static void cleanUp(ServerLevel l){cleanHall(l);}
    private static void ground(LiteraryTests.Fixture f,LabyrinthPlace place){var s=LabyrinthPlaces.slotBounds(f.origin,place);f.chunks.hold(f.level(place),new net.minecraft.world.phys.AABB(s.minX(),s.minY(),s.minZ(),s.maxX()+1,s.maxY()+1,s.maxZ()+1));}
    /** Whether somebody gets on foot, through the hall behind a place's way in, to the spot before that door. */
    static boolean toTheDoor(ServerLevel l,BlockPos b,net.minecraft.world.entity.LivingEntity p){
        var box=behind(b);
        var at=p.getBoundingBox().deflate(.01);var cells=BlockPos.betweenClosedStream(BlockPos.containing(at.minX,p.getY(),at.minZ),BlockPos.containing(at.maxX,p.getY(),at.maxZ)).map(BlockPos::immutable).toArray(BlockPos[]::new);
        return OnFoot.from(l,box,cells).reached().stream().anyMatch(s->s.x()==b.getX()&&s.z()==b.getZ()+2&&Math.abs(s.y()-b.getY())<1);
    }
    /** All that is laid behind a place's way in. */
    private static BoundingBox behind(BlockPos b){var v=LabyrinthPlaces.localVestibule();return new BoundingBox(b.getX()+v.minX(),b.getY()-1,b.getZ()+2,b.getX()+v.maxX(),b.getY()+v.maxY(),b.getZ()+v.maxZ());}
    static LabyrinthData.Door sends(LiteraryTests.Fixture f,String id,LabyrinthPlace to){var d=f.data().door(id);var now=new LabyrinthData.Door(d.id,d.dimension,d.lower,d.facing,LabyrinthData.toPlace(to),false);f.data().putDoor(now);return now;}
    /**
     * 0.4.854: the hall somebody comes from is laid behind the door they come out of, anew for each who comes. Whoever still stood there, a few steps to the side, was left the cells they touched and no more: a friend who came by a
     * narrower hall walled them in, and quitting did not help.
     */
    @GameTest(template="empty",batch="shared_hall",timeoutTicks=8000) public static void whoeverStandsAsideBehindASharedDoorKeepsTheirWayToIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);hall=f;var l=f.in;var server=l.getServer();var to=LabyrinthPlace.SERVICE_LIFT;var wide=LabyrinthPlace.JUNCTION;var tb=f.base(to);var wrong=new ArrayList<String>();
        for(var place:List.of(wide,LabyrinthPlace.STRAIGHT_HALL,LabyrinthPlace.LONG_HALLWAY,to))ground(f,place);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the halls' ground")).thenExecute(()->{for(var place:List.of(wide,LabyrinthPlace.STRAIGHT_HALL,LabyrinthPlace.LONG_HALLWAY,to))h.assertTrue(LabyrinthBuilder.buildOne(server,place),"built: "+place);});
        ServerPlayer[] a={null},b={null};int n=0;double[] farthest={0},stood={0},nearest={0};
        for(var narrow:List.of("straight_hall/far","long_hallway/far"))for(var broad:List.of("junction/west","junction/east"))for(double aside:new double[]{2.2,4.6,-2.2,-4.6}){
            String where=broad+" and then "+narrow+", up to "+aside+" aside";int k=n++;
            seq=seq.thenExecute(()->{
                var d=sends(f,broad,to);
                a[0]=NativeTestPlayers.survival(h,"aside_first_"+k);f.players.add(a[0]);put(a[0],l,Vec3.atBottomCenterOf(d.lower.relative(d.facing)));Hand.on(h,a[0],d.lower,"the door of the wide hall");})
            .thenIdle(20).thenExecuteFor(60,()->{double x=a[0].getX()-tb.getX()-.5;Leap.keys(a[0],aside>0?-90:90,Math.abs(x)<Math.abs(aside),false);})
            .thenExecute(()->{stood[0]=a[0].getX()-tb.getX()-.5;farthest[0]=Math.max(farthest[0],Math.abs(stood[0]));nearest[0]=99;if(stood[0]*aside<1.5||a[0].getZ()<tb.getZ()+1)h.fail(where+": the first has not got there, "+a[0].position().subtract(Vec3.atLowerCornerOf(tb)));
                var d=sends(f,narrow,to);b[0]=NativeTestPlayers.survival(h,"aside_friend_"+k);f.players.add(b[0]);put(b[0],l,Vec3.atBottomCenterOf(d.lower.relative(d.facing)));Hand.on(h,b[0],d.lower,"the door of the narrow hall");})
            .thenIdle(20).thenExecute(()->{if(!toTheDoor(l,tb,a[0]))wrong.add(where+": shut in as a friend came");if(a[0].isInWall()||!l.noCollision(a[0]))wrong.add(where+": in a wall as a friend came");if(b[0].isInWall()||!l.noCollision(b[0]))wrong.add(where+": the friend is set into a wall");})
            .thenExecuteFor(60,()->{double x=a[0].getX()-tb.getX()-.5;nearest[0]=Math.min(nearest[0],Math.abs(x));Leap.keys(a[0],aside>0?90:-90,x*Math.signum(aside)>.2,false);})
            .thenExecute(()->{if(nearest[0]>.35)wrong.add(where+": does not walk back to the door, and gets no nearer to its middle than "+Math.round(nearest[0]*100)/100D);
                for(var p:List.of(a[0],b[0])){f.players.remove(p);NativeTestPlayers.remove(p);}})
            .thenIdle(3);
        }
        seq.thenExecute(()->{h.assertTrue(farthest[0]>3.3,"somebody got well aside of a door: "+farthest[0]);h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join("; ",wrong));}).thenSucceed();
    }
    /** 0.4.854: the other way round. Somebody leans on the wall of the narrow hall they came by, and what touches them stays; a friend opens the door from a few steps aside of it in a wider hall, and was set down in that wall. */
    @GameTest(template="empty",batch="shared_wider",timeoutTicks=12000) public static void aFriendFromAWiderHallIsNotSetIntoTheWallSomebodyLeansOn(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);hall=f;var l=f.in;var server=l.getServer();var to=LabyrinthPlace.SERVICE_LIFT;var tb=f.base(to);var wrong=new ArrayList<String>();var halls=List.of(LabyrinthPlace.JUNCTION,LabyrinthPlace.STRAIGHT_HALL,LabyrinthPlace.LONG_HALLWAY,to);
        for(var place:halls)ground(f,place);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the halls' ground")).thenExecute(()->{for(var place:halls)h.assertTrue(LabyrinthBuilder.buildOne(server,place),"built: "+place);});
        ServerPlayer[] a={null},b={null};int n=0;int[] ran={0};double[] out={0};
        for(var narrow:List.of("straight_hall/far","long_hallway/far"))for(var broad:List.of("junction/west","junction/east"))for(double aside:new double[]{1.6,2.2,2.8,3.4,-1.6,-2.2,-2.8,-3.4}){
            String where=narrow+" and then "+broad+", from "+aside+" aside";int k=n++;
            seq=seq.thenExecute(()->{
                var d=sends(f,narrow,to);
                a[0]=NativeTestPlayers.survival(h,"wider_first_"+k);f.players.add(a[0]);put(a[0],l,Vec3.atBottomCenterOf(d.lower.relative(d.facing)));Hand.on(h,a[0],d.lower,"the door of the narrow hall");})
            .thenIdle(3).thenExecuteFor(25,()->Leap.keys(a[0],aside>0?-90:90,true,false))
            .thenExecute(()->{var d=sends(f,broad,to);b[0]=NativeTestPlayers.survival(h,"wider_friend_"+k);f.players.add(b[0]);
                // As near the wall as a hand still comes to the door from there; where a piece of the junction's furniture stands, or the door's own frame hides it, nobody opens it.
                out[0]=0;for(double away=.8;away<3.3&&out[0]==0;away+=.2){put(b[0],l,Vec3.atBottomCenterOf(d.lower).relative(d.facing,away).relative(d.facing.getCounterClockWise(),aside));if(l.noCollision(b[0])&&(Hand.reaches(b[0],d.lower)||Hand.reaches(b[0],d.lower.above())))out[0]=away;}
                if(out[0]==0){NativeTestPlayers.remove(b[0]);f.players.remove(b[0]);b[0]=null;return;}
                ran[0]++;Hand.on(h,b[0],Hand.reaches(b[0],d.lower)?d.lower:d.lower.above(),"the door of the wide hall");})
            .thenIdle(3).thenExecute(()->{if(b[0]==null)return;
                if(Math.abs(b[0].getX()-tb.getX()-.5-aside)>.3||Math.abs(b[0].getZ()-tb.getZ()-1.5-out[0])>.3)wrong.add(where+": the friend does not stand where they came from, "+b[0].position().subtract(Vec3.atLowerCornerOf(tb)));
                if(b[0].isInWall()||!l.noCollision(b[0]))wrong.add(where+": the friend is set into a wall");if(!toTheDoor(l,tb,b[0]))wrong.add(where+": the friend has no way to the door");
                if(a[0].isInWall()||!l.noCollision(a[0]))wrong.add(where+": a wall is set into the first");if(!toTheDoor(l,tb,a[0]))wrong.add(where+": the first has no way to the door");})
            .thenExecute(()->{for(var p:new ServerPlayer[]{a[0],b[0]})if(p!=null){f.players.remove(p);NativeTestPlayers.remove(p);}})
            .thenIdle(3);
        }
        seq.thenExecute(()->{h.assertTrue(ran[0]>=12,"friends came from aside of a door: "+ran[0]);h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong, "+ran[0]+" came: "+String.join("; ",wrong));}).thenSucceed();
    }
    /**
     * 0.4.855: some halls bring a stair along and the floor it leads up to. Only whoever stood less than three blocks over the door's foot was counted as standing behind that door: from up there one kept the cells one touched, and a
     * friend's hall closed around them. On the back stair it is enough to be half way up: to get off it one has to go over its rail, and under a friend's low ceiling nobody gets over it.
     */
    @GameTest(template="empty",batch="shared_up",timeoutTicks=24000) public static void whoeverHasClimbedUpBehindASharedDoorComesDownByTheWayTheyCame(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);hall=f;var l=f.in;var server=l.getServer();var to=LabyrinthPlace.SERVICE_LIFT;var tb=f.base(to);var wrong=new ArrayList<String>();
        var stairs=List.of("atrium_hall/floor","he_did_it/onward","marsh_supper/onward","cold_room/onward","vacant_possession/onward","dark_spiral/far","back_stair/under");var friends=List.of("straight_hall/far","junction/west","marsh_supper/onward");
        var places=new java.util.LinkedHashSet<LabyrinthPlace>();places.add(to);for(var ids:List.of(stairs,friends))for(var id:ids)places.add(LabyrinthPlace.byId(id.substring(0,id.lastIndexOf('/'))));
        for(var place:places)ground(f,place);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the halls' ground")).thenExecute(()->{for(var place:places)h.assertTrue(LabyrinthBuilder.buildOne(server,place),"built: "+place);});
        ServerPlayer[] a={null},b={null};Vec3[] top={null};int n=0;int[] ran={0};
        for(var up:stairs)for(var friend:friends){if(up.equals(friend))continue;int k=n++;String where=up+", and a friend by "+friend;boolean half=up.equals("back_stair/under");
            seq=seq.thenExecute(()->{var d=sends(f,up,to);a[0]=NativeTestPlayers.survival(h,"up_first_"+k);f.players.add(a[0]);put(a[0],f.level(LabyrinthPlace.byId(up.substring(0,up.lastIndexOf('/')))),Vec3.atBottomCenterOf(d.lower.relative(d.facing)));Hand.on(h,a[0],d.lower,up);})
            .thenExecuteFor(40,()->{if(a[0].isChangingDimension())a[0].hasChangedDimension();Leap.keys(a[0],0,false,false);})
            .thenExecute(()->{h.assertTrue(a[0].level()==l&&a[0].position().distanceTo(Vec3.atBottomCenterOf(tb.offset(0,0,2)))<1,where+": the first has not come through, "+a[0].position().subtract(Vec3.atLowerCornerOf(tb)));
                // As high as one gets there on foot, and down again, before the six blocks are over that take one home.
                if(half)top[0]=new Vec3(2.5,2.5,4.5);else top[0]=OnFoot.from(l,behind(tb),tb.offset(0,0,2)).thereAndBack().stream().filter(s->s.z()-tb.getZ()<7&&s.y()-tb.getY()>2.9).max(java.util.Comparator.comparingDouble((OnFoot.Spot s)->s.y()).thenComparingDouble(s->Math.abs(s.x()-tb.getX())))
                    .map(s->new Vec3(s.x()+.5-tb.getX(),s.y()-tb.getY(),s.z()+.5-tb.getZ())).orElse(null);h.assertTrue(top[0]!=null,where+": nobody climbs up there");});
            seq=Afoot.walk(h,seq,where+": up there",()->new Afoot(a[0],tb).find(top[0].x,top[0].y,top[0].z))
            .thenExecute(()->{h.assertTrue(a[0].level()==l&&a[0].getY()-tb.getY()>(half?2.3:2.6),where+": the first is not up there, "+a[0].position().subtract(Vec3.atLowerCornerOf(tb)));ran[0]++;
                var d=sends(f,friend,to);b[0]=NativeTestPlayers.survival(h,"up_friend_"+k);f.players.add(b[0]);put(b[0],f.level(LabyrinthPlace.byId(friend.substring(0,friend.lastIndexOf('/')))),Vec3.atBottomCenterOf(d.lower.relative(d.facing)));Hand.on(h,b[0],d.lower,friend);})
            .thenExecuteFor(40,()->{if(b[0].isChangingDimension())b[0].hasChangedDimension();Leap.keys(b[0],0,false,false);})
            .thenExecute(()->{
                if(b[0].level()!=l||b[0].isInWall()||!l.noCollision(b[0])||!toTheDoor(l,tb,b[0]))wrong.add(where+": the friend has no way to the door from "+b[0].position().subtract(Vec3.atLowerCornerOf(tb)));
                if(a[0].isInWall()||!l.noCollision(a[0]))wrong.add(where+": the first stands in a wall");
                if(!toTheDoor(l,tb,a[0]))wrong.add(where+": the first is shut in up there, "+Math.round((a[0].getY()-tb.getY())*100)/100D+" over the door's foot");
                else if(!half&&OnFoot.from(l,behind(tb),tb.offset(0,0,2)).reached().stream().noneMatch(s->s.x()==a[0].getBlockX()&&s.z()==a[0].getBlockZ()&&Math.abs(s.y()-a[0].getY())<.6))wrong.add(where+": the stair they came up by is gone, and they would have to jump");
                for(var p:List.of(a[0],b[0])){f.players.remove(p);NativeTestPlayers.remove(p);}})
            .thenIdle(3);
        }
        seq.thenExecute(()->{h.assertTrue(ran[0]>=15,"somebody climbed up: "+ran[0]);h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong of "+ran[0]+": "+String.join("; ",wrong));}).thenSucceed();
    }
    /** 0.4.854: a dog told to stay a few steps aside of the door is somebody too. */
    @GameTest(template="empty",batch="shared_animal",timeoutTicks=4000) public static void aDogToldToStayBehindASharedDoorIsNotWalledIn(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);hall=f;var l=f.in;var server=l.getServer();var to=LabyrinthPlace.SERVICE_LIFT;var tb=f.base(to);var wrong=new ArrayList<String>();var halls=List.of(LabyrinthPlace.JUNCTION,LabyrinthPlace.STRAIGHT_HALL,to);
        for(var place:halls)ground(f,place);
        ServerPlayer[] a={null},b={null};net.minecraft.world.entity.animal.Wolf[] dog={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the halls' ground")).thenExecute(()->{for(var place:halls)h.assertTrue(LabyrinthBuilder.buildOne(server,place),"built: "+place);
                var d=sends(f,"junction/west",to);a[0]=NativeTestPlayers.survival(h,"dog_first");f.players.add(a[0]);put(a[0],l,Vec3.atBottomCenterOf(d.lower.relative(d.facing)));Hand.on(h,a[0],d.lower,"the door of the wide hall");})
            .thenIdle(20).thenExecuteFor(60,()->Leap.keys(a[0],90,true,false))
            .thenExecute(()->{h.assertTrue(a[0].getX()-tb.getX()-.5<-3.3,"the first is well aside of the door: "+a[0].position().subtract(Vec3.atLowerCornerOf(tb)));
                dog[0]=net.minecraft.world.entity.EntityType.WOLF.create(l);dog[0].tame(a[0]);dog[0].setOrderedToSit(true);dog[0].setInSittingPose(true);dog[0].moveTo(a[0].position());l.addFreshEntity(dog[0]);f.extras.add(dog[0]);
                // Their owner goes on into the place, and a friend comes by a narrower hall.
                put(a[0],l,Vec3.atBottomCenterOf(tb.offset(0,0,-3)));
                var d=sends(f,"straight_hall/far",to);b[0]=NativeTestPlayers.survival(h,"dog_friend");f.players.add(b[0]);put(b[0],l,Vec3.atBottomCenterOf(d.lower.relative(d.facing)));Hand.on(h,b[0],d.lower,"the door of the narrow hall");})
            .thenIdle(20).thenExecute(()->{h.assertTrue(dog[0].isAlive(),"the dog is there");
                if(dog[0].isInWall()||!l.noCollision(dog[0]))wrong.add("the dog is in a wall at "+dog[0].position().subtract(Vec3.atLowerCornerOf(tb)));if(!toTheDoor(l,tb,dog[0]))wrong.add("the dog is shut in");
                h.assertTrue(wrong.isEmpty(),String.join("; ",wrong));}).thenSucceed();
    }
}
