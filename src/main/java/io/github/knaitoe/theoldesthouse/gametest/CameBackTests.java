package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.852: whoever quits the game inside a hall or a story comes back to the very spot where they stood, among the blocks as they are by then. Here they quit where they
 * had a way home, the place is put back or goes to somebody else, and they come back: they must be able to walk home again, or go on.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_hall_walkers") @PrefixGameTestTemplate(false)
public final class CameBackTests {
    private CameBackTests(){}
    private static final int QUIET=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static LiteraryTests.Fixture active;
    private static HomeRooms homes;
    static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);LiteraryVignettes.stopped();return active;}
    static void close(){
        if(active==null)return;
        if(homes!=null){active.in.getServer().overworld().getDataStorage().set("the_oldest_house_home_rooms",homes);homes=null;}
        active.close();active=null;LiteraryVignettes.stopped();LabyrinthDoors.clearAll();SceneInstances.fixtureCap(null);
    }
    /** They leave the game, or lose the connection. */
    static void quits(LiteraryTests.Fixture f,ServerPlayer p){f.players.remove(p);NativeTestPlayers.remove(p);}
    /** And come back later, to where they stood. */
    static ServerPlayer back(LiteraryTests.Fixture f,ServerPlayer p){
        var at=p.position();var l=p.serverLevel();var q=NativeTestPlayers.survival(f.h,p.getGameProfile().getName(),p.getUUID());f.players.add(q);
        if(q.level()!=l||q.position().distanceToSqr(at)>.01){q.teleportTo(l,at.x,at.y,at.z,p.getYRot(),p.getXRot());q.hasChangedDimension();}
        q.setDeltaMovement(Vec3.ZERO);return q;
    }
    static ServerPlayer reader(LiteraryTests.Fixture f,String name){var p=NativeTestPlayers.survival(f.h,name);p.setNoGravity(true);f.players.add(p);return p;}
    static void hold(LiteraryTests.Fixture f,LabyrinthPlace place){f.chunks.hold(f.level(place),IndianLakeRooms.bounds(f.base(place),place).inflate(4));}
    /** Whether somebody gets on their own feet from where they are to the way in. */
    static boolean home(ServerPlayer p,LabyrinthPlace place,BlockPos b){
        var box=NovelRooms.outside(place)?OutdoorBounds.within(place,b):place.room().moved(b.getX(),b.getY(),b.getZ()).inflatedBy(1);
        return OnFoot.from(p.serverLevel(),box,BlockPos.containing(p.getX(),p.getY()+.2,p.getZ())).reached().stream().anyMatch(s->s.distance(b.getX()+.5,b.getY(),b.getZ()+.5)<1.7);
    }
    static String where(ServerPlayer p,BlockPos b){var r=p.position().subtract(Vec3.atLowerCornerOf(b));return String.format(java.util.Locale.ROOT,"%.2f %.2f %.2f",r.x,r.y,r.z)+", in a wall "+p.isInWall()+", health "+p.getHealth()+", alive "+p.isAlive()+", feet in "+p.level().getBlockState(p.blockPosition()).getBlock();}
    static void free(GameTestHelper h,ServerPlayer p,LabyrinthPlace place,BlockPos b,String who){h.assertTrue(p.isAlive()&&!p.isInWall()&&home(p,place,b),who+" can walk home: "+where(p,b));}
    static net.minecraft.nbt.CompoundTag visit(LiteraryTests.Fixture f,ServerPlayer p,LabyrinthPlace place,int done){
        var own=f.own(p,place);own.putInt("Visit",done);own.putInt("Beat",done);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);f.arrive(p,place);return f.own(p,place);
    }

    // ------------------------------------------------------------------ inside a wall
    private static void bedroom(ServerLevel l,BlockPos o,int w,int tall){
        for(var at:BlockPos.betweenClosed(0,0,0,w,tall,w)){boolean inside=at.getX()>0&&at.getX()<w&&at.getY()>0&&at.getY()<tall&&at.getZ()>0&&at.getZ()<w;l.setBlock(o.offset(at),(inside?Blocks.AIR:Blocks.STONE_BRICKS).defaultBlockState(),QUIET);}
        var door=Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.WEST);l.setBlock(o.offset(w,1,w/2),door,QUIET);l.setBlock(o.offset(w,2,w/2),door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),QUIET);
    }
    /** Two homes' bedrooms copied, a large one and a small one, for two readers of the Red Room; and the ground of the room held. */
    private static HomeRooms bedrooms(LiteraryTests.Fixture f,ServerPlayer large,ServerPlayer small){return bedrooms(f,large,small,false);}
    /** The small one two blocks high, if they want it low, with shelves along two of its walls. */
    private static HomeRooms bedrooms(LiteraryTests.Fixture f,ServerPlayer large,ServerPlayer small,boolean low){
        var h=f.h;var l=h.getLevel();var s=l.getServer();var o=h.absolutePos(BlockPos.ZERO).offset(-260,6,220);
        f.chunks.hold(l,new AABB(o).expandTowards(40,9,16).inflate(1));bedroom(l,o,12,5);bedroom(l,o.offset(22,0,0),6,low?3:4);
        if(low)for(int i=1;i<=3;i++){l.setBlock(o.offset(22+i,1,1),Blocks.BOOKSHELF.defaultBlockState(),QUIET);l.setBlock(o.offset(23,1,i),Blocks.BOOKSHELF.defaultBlockState(),QUIET);}
        var one=RedRoom.capture(l,o.offset(6,1,6),5L,1L,0L);var other=RedRoom.capture(l,o.offset(25,1,3),5L,1L,0L);h.assertTrue(one!=null&&other!=null,"two bedrooms are copied");
        homes=HomeRooms.get(s);var rooms=new HomeRooms();s.overworld().getDataStorage().set("the_oldest_house_home_rooms",rooms);rooms.setSnapshot(large.getUUID(),one);rooms.setSnapshot(small.getUUID(),other);
        for(var at:BlockPos.betweenClosed(o,o.offset(40,6,14)))l.setBlock(at,Blocks.AIR.defaultBlockState(),QUIET);
        hold(f,LabyrinthPlace.RED_ROOM);return rooms;
    }
    private static void slot(LiteraryTests.Fixture f,LabyrinthPlace... places){
        for(var place:places){var slot=LabyrinthPlaces.slotBounds(f.origin,place);f.chunks.hold(f.in,new AABB(slot.minX(),slot.minY(),slot.minZ(),slot.maxX()+1,slot.maxY()+1,slot.maxZ()+1));}
    }
    private static void build(LiteraryTests.Fixture f,LabyrinthPlace... places){
        for(var place:places){f.h.assertTrue(LabyrinthBuilder.buildOne(f.in.getServer(),place),"built "+place);LabyrinthBuilder.registerDoors(f.data(),place,f.base(place));}
    }
    @GameTest(template="empty",batch="came_back_room",timeoutTicks=4000)
    public static void anothersRoomLaidOverWhoeverQuitInTheirs(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.RED_ROOM;var a=new ServerPlayer[]{reader(f,"large_room")};var c=reader(f,"small_room");var rooms=bedrooms(f,a[0],c);var b=f.base(place);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground")).thenExecute(()->{
            h.assertTrue(RedRoom.prepare(a[0]),"the Red Room is the first reader's");LabyrinthBuilder.registerDoors(f.data(),place,b);a[0].teleportTo(f.in,b.getX()-3.5,b.getY(),b.getZ()-8.5,180,0);a[0].hasChangedDimension();})
        .thenIdle(5).thenExecute(()->{h.assertTrue(f.in.noCollision(a[0],a[0].getBoundingBox()),"standing free in it");quits(f,a[0]);})
        .thenIdle(5).thenExecute(()->h.assertTrue(RedRoom.prepare(c)&&rooms.isPlaced(rooms.choiceFor(c.getUUID())),"the second reader's room stands"))
        .thenIdle(5).thenExecute(()->{a[0]=back(f,a[0]);h.assertTrue(a[0].isInWall(),"where they stood is a wall now");})
        .thenIdle(60).thenExecute(()->free(h,a[0],place,b,"whoever quit in a larger room")).thenSucceed();
    }
    @AfterBatch(batch="came_back_room") public static void roomDone(ServerLevel l){close();}
    /**
     * 0.4.854: it need not be a wall. A friend's low room has its corner shelf where they stood: their feet are in it, a shelf or a wall is on every side of it, and the ceiling is right over their head. They could
     * neither move nor suffocate, and nothing took them out. And the dog they had told to wait beside them was inside the other room's wall, and died there.
     */
    @GameTest(template="empty",batch="came_back_corner",timeoutTicks=4000)
    public static void theCornerShelfOfAnothersRoomHoldsNobody(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.RED_ROOM;var a=new ServerPlayer[]{reader(f,"corner_large")};var c=reader(f,"corner_small");var rooms=bedrooms(f,a[0],c,true);var b=f.base(place);BlockPos[] shelf={null};net.minecraft.world.entity.animal.Wolf[] dog={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground")).thenExecute(()->{
            h.assertTrue(RedRoom.prepare(c),"the low room, to see where its corner shelf is");var r=place.room();
            for(var at:BlockPos.betweenClosed(b.getX()+r.minX(),b.getY(),b.getZ()+r.minZ(),b.getX()+r.maxX(),b.getY()+3,b.getZ()+r.maxZ()))if(f.in.getBlockState(at).is(Blocks.BOOKSHELF)&&Direction.Plane.HORIZONTAL.stream().allMatch(d->f.in.getBlockState(at.relative(d)).isCollisionShapeFullBlock(f.in,at.relative(d))))shelf[0]=at.immutable();
            h.assertTrue(shelf[0]!=null&&f.in.getBlockState(shelf[0].above()).isAir()&&!f.in.getBlockState(shelf[0].above(2)).isAir(),"a shelf in the corner, two blocks under the ceiling");
            h.assertTrue(RedRoom.prepare(a[0])&&rooms.isPlaced(rooms.choiceFor(a[0].getUUID())),"and the large one");LabyrinthBuilder.registerDoors(f.data(),place,b);var at=Vec3.atBottomCenterOf(shelf[0]);a[0].teleportTo(f.in,at.x,at.y,at.z,180,0);a[0].hasChangedDimension();
            dog[0]=net.minecraft.world.entity.EntityType.WOLF.create(f.in);dog[0].tame(a[0]);dog[0].setOrderedToSit(true);dog[0].moveTo(at.add(-1,0,-1));f.in.addFreshEntity(dog[0]);f.extras.add(dog[0]);})
        .thenIdle(5).thenExecute(()->{h.assertTrue(f.in.noCollision(a[0],a[0].getBoundingBox())&&f.in.noCollision(dog[0],dog[0].getBoundingBox()),"both stand free in it");free(h,a[0],place,b,"whoever is in the large room");quits(f,a[0]);})
        .thenIdle(5).thenExecute(()->h.assertTrue(RedRoom.prepare(c)&&rooms.isPlaced(rooms.choiceFor(c.getUUID())),"the second reader's room stands"))
        .thenIdle(5).thenExecute(()->{a[0]=back(f,a[0]);h.assertTrue(!a[0].isInWall()&&!f.in.noCollision(a[0],a[0].getBoundingBox()),"their feet are in the shelf, and their head is free: "+where(a[0],b));})
        .thenIdle(60).thenExecute(()->{var wrong=new ArrayList<String>();if(!a[0].isAlive()||!f.in.noCollision(a[0],a[0].getBoundingBox())||!home(a[0],place,b))wrong.add("whoever quit there does not walk home: "+where(a[0],b));
            if(!dog[0].isAlive()||dog[0].getHealth()<dog[0].getMaxHealth()||dog[0].isInWall()||!f.in.noCollision(dog[0],dog[0].getBoundingBox()))wrong.add("the dog: alive "+dog[0].isAlive()+", health "+dog[0].getHealth()+" of "+dog[0].getMaxHealth()+", in a wall "+dog[0].isInWall()+", at "+dog[0].position().subtract(Vec3.atLowerCornerOf(b)));
            h.assertTrue(wrong.isEmpty(),String.join("; ",wrong));}).thenSucceed();
    }
    @AfterBatch(batch="came_back_corner") public static void cornerDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="came_back_bed",timeoutTicks=4000)
    public static void theWayBackToTheirBedLeadsToWhereOneCanStand(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.RED_ROOM;var a=reader(f,"sleeper_large");var c=reader(f,"sleeper_small");var rooms=bedrooms(f,a,c);var b=f.base(place);slot(f,LabyrinthPlace.JUNCTION,LabyrinthPlace.GRAY_CORRIDOR);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground")).thenExecute(()->{
            build(f,LabyrinthPlace.JUNCTION,LabyrinthPlace.GRAY_CORRIDOR);h.assertTrue(RedRoom.prepare(a),"the Red Room is the sleeper's");LabyrinthBuilder.registerDoors(f.data(),place,b);a.teleportTo(f.in,b.getX()-3.5,b.getY(),b.getZ()-8.5,180,0);a.hasChangedDimension();})
        .thenIdle(5).thenExecute(()->LabyrinthDoors.wakeDeeper(a))
        .thenIdle(5).thenExecute(()->{h.assertTrue(f.in.noCollision(a,a.getBoundingBox()),"they wake where one can lie: "+where(a,f.base(LabyrinthPlace.GRAY_CORRIDOR)));
            h.assertTrue(RedRoom.prepare(c)&&rooms.isPlaced(rooms.choiceFor(c.getUUID())),"meanwhile the Red Room is the other's");
            var entry=f.data().door(LabyrinthDoors.placeOf(a,f.origin).entryDoorId());var out=Vec3.atBottomCenterOf(entry.lower.relative(entry.facing,1));a.moveTo(out.x,out.y,out.z);LabyrinthDoors.tickPlayer(a,f.origin);})
        .thenIdle(30).thenExecute(()->{h.assertTrue(LabyrinthDoors.placeOf(a,f.origin)==place,"the way back leads to the Red Room");free(h,a,place,b,"whoever goes back to the bed they slept in");}).thenSucceed();
    }
    @AfterBatch(batch="came_back_bed") public static void bedDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="came_back_wakes",timeoutTicks=2400)
    public static void aSleeperWakesOnOpenFloorInEveryGrayCorridor(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.GRAY_CORRIDOR;var sleepers=new ArrayList<ServerPlayer>();slot(f,place,LabyrinthPlace.JUNCTION);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground")).thenExecute(()->{
            build(f,place,LabyrinthPlace.JUNCTION);})
        // Each sleeper wakes in one of the two; one after another lies down until one has come to in the corridor.
        .thenWaitUntil(()->{if(sleepers.isEmpty()||h.getTick()%5==0&&LabyrinthDoors.placeOf(sleepers.getLast(),f.origin)!=place){var next=reader(f,"wakes_gray_"+sleepers.size());sleepers.add(next);var j=f.base(LabyrinthPlace.JUNCTION);next.teleportTo(f.in,j.getX()+.5,j.getY(),j.getZ()-2.5,180,0);next.hasChangedDimension();LabyrinthDoors.wakeDeeper(next);}
            h.assertTrue(LabyrinthDoors.placeOf(sleepers.getLast(),f.origin)==place,"the last of "+sleepers.size()+" sleepers is in "+LabyrinthDoors.placeOf(sleepers.getLast(),f.origin));}).thenExecute(()->{var p=sleepers.getLast();
            var at=p.blockPosition().subtract(f.base(place));
            var random=new java.util.Random(852);int walls=0;for(int i=0;i<2000;i++)if(!MazeLayout.create(place,random.nextLong()).floor().contains(at))walls++;
            h.assertTrue(walls==0,"the spot "+at.toShortString()+" is a wall in "+walls+" of 2000 worlds");}).thenSucceed();
    }
    @AfterBatch(batch="came_back_wakes") public static void wakesDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="came_back_behind",timeoutTicks=6000)
    public static void aNarrowerHallLaidBehindTheDoorTheyHadJustComeThrough(GameTestHelper h){
        var f=fixture(h);var l=f.in;var to=LabyrinthPlace.NIGHTCLUB;var x=LabyrinthPlace.JUNCTION;var y=LabyrinthPlace.GRAY_CORRIDOR;var b=f.base(to);slot(f,to,x,y);var a=new ServerPlayer[]{reader(f,"behind_first")};var c=reader(f,"behind_next");
        var doorX=new LabyrinthData.Door("came_back/x",l.dimension(),f.base(x).offset(0,0,-13),Direction.SOUTH,LabyrinthData.toPlace(to),false);var doorY=new LabyrinthData.Door("came_back/y",l.dimension(),f.base(y).offset(0,0,-28),Direction.SOUTH,LabyrinthData.toPlace(to),false);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground")).thenExecute(()->{
            build(f,x,y,to);var at=Vec3.atBottomCenterOf(doorX.lower).add(3,0,1.5);a[0].teleportTo(l,at.x,at.y,at.z,180,0);a[0].hasChangedDimension();LabyrinthDoors.use(a[0],doorX);
            h.assertTrue(l.noCollision(a[0],a[0].getBoundingBox())&&LabyrinthDoors.placeOf(a[0],f.origin)==to,"three blocks aside behind the next door, free: "+where(a[0],b));})
        .thenIdle(5).thenExecute(()->quits(f,a[0]))
        .thenIdle(5).thenExecute(()->{var at=Vec3.atBottomCenterOf(doorY.lower).add(0,0,1.5);c.teleportTo(l,at.x,at.y,at.z,180,0);c.hasChangedDimension();LabyrinthDoors.use(c,doorY);c.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-12.5,180,0);})
        .thenIdle(5).thenExecute(()->{a[0]=back(f,a[0]);h.assertTrue(a[0].isInWall(),"a narrower hall stands behind the door now");})
        .thenIdle(60).thenExecute(()->{var r=a[0].position().subtract(Vec3.atLowerCornerOf(b));h.assertTrue(a[0].isAlive()&&!a[0].isInWall()&&l.noCollision(a[0],a[0].getBoundingBox())&&Math.abs(r.x-.5)<1&&r.z>1&&r.z<4,"they stand before the middle of the door: "+where(a[0],b));}).thenSucceed();
    }
    @AfterBatch(batch="came_back_behind") public static void behindDone(ServerLevel l){close();}
    private static LabyrinthData.Door leads(LiteraryTests.Fixture f,LabyrinthPlace from,String name,LabyrinthPlace to){
        var spec=from.doors().stream().filter(d->d.name().equals(name)).findFirst().orElseThrow();
        return new LabyrinthData.Door("came_back/"+from+"/"+name,f.in.dimension(),f.base(from).offset(spec.rel()),spec.facing(),LabyrinthData.toPlace(to),false);
    }
    /** Whether somebody walks from where they stand to the cell before the door they came in by. */
    private static boolean toTheDoor(ServerPlayer p,BlockPos b){
        return OnFoot.from(p.serverLevel(),new net.minecraft.world.level.levelgen.structure.BoundingBox(b).inflatedBy(20),BlockPos.containing(p.getX(),p.getY()+.2,p.getZ())).reached().stream().anyMatch(s->s.distance(b.getX()+.5,b.getY(),b.getZ()+2.5)<1);
    }
    /** 0.4.854: nor need there be a wall where they were. Another hall may have a room of its own there, from which nobody gets to the door: the Masque's is four cells long and one wide. */
    @GameTest(template="empty",batch="came_back_pocket",timeoutTicks=6000)
    public static void aSideRoomOfAnotherHallLaidWhereTheyStoodBehindTheirDoor(GameTestHelper h){
        var f=fixture(h);var l=f.in;var to=LabyrinthPlace.NIGHTCLUB;var x=LabyrinthPlace.JUNCTION;var y=LabyrinthPlace.MASQUE;var b=f.base(to);slot(f,to,x,y);var a=new ServerPlayer[]{reader(f,"pocket_first")};var c=reader(f,"pocket_next");
        var doorX=leads(f,x,"west",to);var doorY=leads(f,y,"onward",to);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground")).thenExecute(()->{
            build(f,x,y,to);var at=Vec3.atBottomCenterOf(doorX.lower.relative(doorX.facing,2));a[0].teleportTo(l,at.x,at.y,at.z,180,0);a[0].hasChangedDimension();LabyrinthDoors.use(a[0],doorX);
            h.assertTrue(LabyrinthDoors.placeOf(a[0],f.origin)==to,"they have come through: "+where(a[0],b));a[0].teleportTo(l,b.getX()-4.5,b.getY(),b.getZ()+3.5,180,0);
            h.assertTrue(l.noCollision(a[0],a[0].getBoundingBox())&&toTheDoor(a[0],b),"five blocks aside behind the door, and a way back to it: "+where(a[0],b));})
        .thenIdle(5).thenExecute(()->quits(f,a[0]))
        .thenIdle(5).thenExecute(()->{var at=Vec3.atBottomCenterOf(doorY.lower.relative(doorY.facing,2));c.teleportTo(l,at.x,at.y,at.z,180,0);c.hasChangedDimension();LabyrinthDoors.use(c,doorY);h.assertTrue(LabyrinthDoors.placeOf(c,f.origin)==to,"the friend has come through: "+where(c,b));c.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-12.5,180,0);})
        .thenIdle(5).thenExecute(()->{a[0]=back(f,a[0]);h.assertTrue(l.noCollision(a[0],a[0].getBoundingBox())&&!a[0].isInWall()&&!toTheDoor(a[0],b),"they stand free, in a room with no way to the door: "+where(a[0],b));})
        .thenIdle(60).thenExecute(()->h.assertTrue(a[0].isAlive()&&!a[0].isInWall()&&l.noCollision(a[0],a[0].getBoundingBox())&&toTheDoor(a[0],b),"they can walk to the door they came by: "+where(a[0],b))).thenSucceed();
    }
    @AfterBatch(batch="came_back_pocket") public static void pocketDone(ServerLevel l){close();}
    /** 0.4.855: and up a stair. What is laid behind a door is more than seven blocks high, and only somebody less than three up counted as being behind it: whoever had quit on an upper floor came back in a closed attic of another hall. */
    @GameTest(template="empty",batch="came_back_attic",timeoutTicks=6000)
    public static void anAtticOfAnotherHallLaidWhereTheyHadClimbedUpBehindTheirDoor(GameTestHelper h){
        var f=fixture(h);var l=f.in;var to=LabyrinthPlace.NIGHTCLUB;var x=LabyrinthPlace.ATRIUM_HALL;var y=LabyrinthPlace.HE_DID_IT;var b=f.base(to);slot(f,to,x,y);var a=new ServerPlayer[]{reader(f,"attic_first")};var c=reader(f,"attic_next");
        var doorX=leads(f,x,"floor",to);var doorY=leads(f,y,"onward",to);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground")).thenExecute(()->{
            build(f,x,y,to);var at=Vec3.atBottomCenterOf(doorX.lower.relative(doorX.facing,2));a[0].teleportTo(l,at.x,at.y,at.z,180,0);a[0].hasChangedDimension();LabyrinthDoors.use(a[0],doorX);
            h.assertTrue(LabyrinthDoors.placeOf(a[0],f.origin)==to,"they have come through: "+where(a[0],b));a[0].teleportTo(l,b.getX()-4.5,b.getY()+5,b.getZ()+5.5,180,0);
            h.assertTrue(l.noCollision(a[0],a[0].getBoundingBox())&&toTheDoor(a[0],b),"up on the balcony behind the door, and a way down to it: "+where(a[0],b));})
        .thenIdle(5).thenExecute(()->quits(f,a[0]))
        .thenIdle(5).thenExecute(()->{var at=Vec3.atBottomCenterOf(doorY.lower.relative(doorY.facing,2));c.teleportTo(l,at.x,at.y,at.z,180,0);c.hasChangedDimension();LabyrinthDoors.use(c,doorY);h.assertTrue(LabyrinthDoors.placeOf(c,f.origin)==to,"the friend has come through: "+where(c,b));c.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-12.5,180,0);})
        .thenIdle(5).thenExecute(()->{a[0]=back(f,a[0]);h.assertTrue(l.noCollision(a[0],a[0].getBoundingBox())&&!a[0].isInWall()&&!toTheDoor(a[0],b),"they stand free, in an attic with no way to the door: "+where(a[0],b));})
        .thenIdle(60).thenExecute(()->h.assertTrue(a[0].isAlive()&&!a[0].isInWall()&&l.noCollision(a[0],a[0].getBoundingBox())&&toTheDoor(a[0],b),"they can walk to the door they came by: "+where(a[0],b))).thenSucceed();
    }
    @AfterBatch(batch="came_back_attic") public static void atticDone(ServerLevel l){close();}
    /** And whoever quit where one can only crawl is not held by anything: they come back in their crawl. */
    @GameTest(template="empty",batch="came_back_crawl",timeoutTicks=4000)
    public static void whoeverQuitInACrawlIsLeftInIt(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.YARD_DITCH;var b=f.base(place);var l=f.level(place);var p=new ServerPlayer[]{reader(f,"pipe_reader")};hold(f,place);boolean[] on={true};
        h.onEachTick(()->{if(on[0]&&f.players.contains(p[0]))p[0].doTick();});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ditch is resident")).thenExecute(()->{build(f,place);p[0].teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-16.5,180,0);p[0].hasChangedDimension();h.assertTrue(l.getBlockState(b.offset(0,0,-17)).isAir()&&l.getBlockState(b.offset(0,1,-17)).isCollisionShapeFullBlock(l,b.offset(0,1,-17)),"a pipe one block high");})
        .thenIdle(5).thenExecute(()->{h.assertTrue(p[0].getBbHeight()<.7&&!p[0].isInWall(),"they lie in it: "+where(p[0],b));quits(f,p[0]);})
        .thenIdle(5).thenExecute(()->p[0]=back(f,p[0]))
        .thenIdle(320).thenExecute(()->{on[0]=false;h.assertTrue(p[0].isAlive()&&p[0].getHealth()==p[0].getMaxHealth()&&p[0].getBbHeight()<.7&&p[0].position().distanceTo(Vec3.atLowerCornerOf(b).add(.5,0,-16.5))<.3,"they are where they were: "+where(p[0],b));}).thenSucceed();
    }
    @AfterBatch(batch="came_back_crawl") public static void crawlDone(ServerLevel l){close();}

    // ------------------------------------------------------------------ sets that stand once for everybody
    /** Somebody quits at a spot they had a way home from; what happens meanwhile happens; and they come back to it and have one again. */
    private static GameTestSequence away(GameTestSequence seq,LiteraryTests.Fixture f,ServerPlayer[] p,LabyrinthPlace place,Vec3 spot,boolean walked,Runnable meanwhile,int empty,String who){
        var h=f.h;var b=f.base(place);
        return seq.thenExecute(()->{f.at(p[0],place,spot.x,spot.y,spot.z);if(walked)h.assertTrue(home(p[0],place,b),who+" had a way home: "+where(p[0],b));quits(f,p[0]);})
            .thenIdle(empty).thenExecute(meanwhile).thenIdle(5).thenExecute(()->p[0]=back(f,p[0])).thenIdle(60).thenExecute(()->free(h,p[0],place,b,who));
    }
    private static void tuned(LiteraryTests.Fixture f,ServerPlayer p,int channel){for(int i=0;i<4&&DeadAirGame.set(f.in.getServer()).getInt("Channel")!=channel;i++)f.click(p,LabyrinthPlace.DEAD_AIR,DeadAirSet.RECEIVER);f.h.assertTrue(DeadAirGame.set(f.in.getServer()).getInt("Channel")==channel,"the dial is on "+channel);}
    @GameTest(template="empty",batch="came_back_dead_air",timeoutTicks=6000)
    public static void deadAirPutBackWhileSomebodyWasOutOnTheMarsh(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.DEAD_AIR;var p=new ServerPlayer[]{f.player("air_walker",place)};var friend=f.player("air_friend",place);f.leave(friend);hold(f,place);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the set is resident"));
        var own=f.own(p[0],place);own.putBoolean("Fitted206",true);LiteraryVignettes.save(f.data(),p[0].getUUID(),place,own);
        record Case(int visit,int channel,Vec3 at,String who){}
        for(var c:List.of(new Case(2,DeadAirGame.MARSH,new Vec3(-.5,0,-40.5),"whoever was out on the marsh"),new Case(2,DeadAirGame.STAGE,new Vec3(6.5,0,-23.5),"whoever was in the stage's end room"),new Case(2,DeadAirGame.STAGE,new Vec3(.5,0,-16.5),"whoever was in the hallway"))){
            seq=seq.thenExecute(()->{visit(f,p[0],place,c.visit-1);tuned(f,p[0],c.channel);});
            seq=away(seq,f,p,place,c.at,true,()->{},130,c.who);
        }
        // A guest of a friend's later visit, who comes back once the friend has gone home, or while another's first visit is on.
        for(var c:List.of(new Case(3,DeadAirGame.STATIC,new Vec3(-10.5,0,-6.5),"a guest behind the walls"),new Case(4,DeadAirGame.STATIC,new Vec3(.5,6,-20.5),"a guest in the booth"))){
            seq=seq.thenExecute(()->{f.leave(p[0]);var mine=f.own(p[0],place);mine.putInt("Visit",0);mine.putInt("Beat",0);LiteraryVignettes.save(f.data(),p[0].getUUID(),place,mine);visit(f,friend,place,c.visit-1);f.arrive(p[0],place);
                h.assertTrue(DeadAirGame.set(f.in.getServer()).getInt("RunVisit")==c.visit,"it is the friend's show");});
            seq=away(seq,f,p,place,c.at,true,()->f.leave(friend),5,c.who+", for a moment");
            seq=seq.thenExecute(()->{f.leave(p[0]);visit(f,friend,place,c.visit-1);f.arrive(p[0],place);});
            seq=away(seq,f,p,place,c.at,true,()->f.leave(friend),5,c.who).thenIdle(5);
        }
        seq.thenSucceed();
    }
    @AfterBatch(batch="came_back_dead_air") public static void deadAirDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="came_back_left_right",timeoutTicks=6000)
    public static void theRoadLaidAgainWhileSomebodyWasOnTheSaltOrInTheHole(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.LEFT_RIGHT;var p=new ServerPlayer[]{f.player("salt_walker",place)};hold(f,place);var b=f.base(place);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the road is resident"));
        // The wrong way on the first night: the right-hand branch.
        seq=seq.thenExecute(()->{visit(f,p[0],place,0);f.at(p[0],place,7.5,0,-53.5);}).thenWaitUntil(()->h.assertTrue(LeftRightGame.road(f.in.getServer()).getInt("Mode")==LeftRightGame.SAC,"the road ends in salt"));
        seq=away(seq,f,p,place,new Vec3(34.5,0,-10.5),false,()->{},130,"whoever quit on the salt");
        seq=seq.thenExecute(()->{visit(f,p[0],place,3);var t=LeftRightGame.road(f.in.getServer());t.putInt("Mode",LeftRightGame.END);LiteraryVignettes.shared(f.data(),place,t);LeftRightRoad.dress(f.out,b,4,99,LeftRightRoad.WAGON_END);});
        seq=away(seq,f,p,place,new Vec3(5.5,-3,-35.5),true,()->{},130,"whoever quit in the hole the road fell into");
        seq.thenSucceed();
    }
    @AfterBatch(batch="came_back_left_right") public static void leftRightDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="came_back_pitt",timeoutTicks=9000)
    public static void theCaveLaidForSomebodyElsesVisitWhileSomebodyWasDownThere(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.PITT;var b=f.base(place);var p=new ServerPlayer[]{f.player("pitt_guest",place)};var friend=f.player("pitt_friend",place);
        f.chunks.hold(f.out,new AABB(b.getX()-25,b.getY()-40,b.getZ()-65,b.getX()+26,b.getY()+17,b.getZ()+3));
        record Case(int own,int before,int after,Vec3 at,String who){}
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the cave is resident"));
        // Their own visit, the visit it was laid for when they quit, and the one it is laid for when they come back.
        for(var c:List.of(new Case(1,2,1,new Vec3(.5,-2,-42.5),"a guest in the round room"),new Case(1,2,1,new Vec3(.5,0,-26),"a guest behind whole seams"),new Case(2,3,2,new Vec3(2.5,-24,-51.5),"a guest on the second chimney's landing"),
            new Case(3,3,1,new Vec3(-6.5,-2,-45.5),"whoever was in the alcove"),new Case(2,2,3,new Vec3(4.5,-6,-49.5),"whoever hung in the first chimney"),new Case(3,3,1,new Vec3(2.5,-24,-51.5),"whoever was on the landing"),new Case(2,2,3,new Vec3(4.5,-9,-49.5),"whoever was at the first chimney's foot"))){
            seq=seq.thenExecute(()->{f.leave(p[0]);f.leave(friend);}).thenIdle(130).thenExecute(()->{
                if(c.own==c.before)visit(f,p[0],place,c.own-1);else{visit(f,friend,place,c.before-1);visit(f,p[0],place,c.own-1);}
                h.assertTrue(PittGame.set(f.in.getServer()).getInt("RunVisit")==c.before,"the cave is laid for visit "+c.before);f.at(p[0],place,c.at.x,c.at.y,c.at.z);h.assertTrue(!p[0].isInWall()||PittCave.inTomb(c.at),c.who+" stands free: "+where(p[0],b));quits(f,p[0]);f.leave(friend);})
                .thenIdle(130).thenExecute(()->{if(c.after!=c.own)visit(f,friend,place,c.after-1);}).thenIdle(5).thenExecute(()->p[0]=back(f,p[0])).thenIdle(60)
                .thenExecute(()->{h.assertTrue(PittGame.set(f.in.getServer()).getInt("RunVisit")==c.after,"it is laid for visit "+c.after+" now");free(h,p[0],place,b,c.who);});
        }
        seq.thenSucceed();
    }
    @AfterBatch(batch="came_back_pitt") public static void pittDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="came_back_harrigan",timeoutTicks=4000)
    public static void harrigansStudyLaidAgainOverTheChapelSomebodyQuitIn(GameTestHelper h){
        var f=fixture(h);var place=LabyrinthPlace.HARRIGAN;var b=f.base(place);var p=new ServerPlayer[]{reader(f,"casket_reader")};var next=reader(f,"study_reader");hold(f,place);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"his room is resident")).thenExecute(()->{
            HarriganVignette.build(f.in.getServer(),f.in,b);LabyrinthBuilder.registerDoors(f.data(),place,b);f.built.add(place);
            var story=f.data().state(HarriganVignette.ID);story.putInt("Visit",3);f.data().setState(HarriganVignette.ID,story);
            p[0].teleportTo(f.in,b.getX()+.5,b.getY(),b.getZ()-4,180,0);p[0].hasChangedDimension();HarriganVignette.onArrive(p[0],place);
            h.assertTrue(f.data().state(HarriganVignette.ID).getBoolean("FuneralHome0505"),"the funeral home stands");p[0].teleportTo(f.in,b.getX()+.5,b.getY(),b.getZ()-17.5,180,0);
            free(h,p[0],place,b,"whoever stands at the casket");quits(f,p[0]);})
        .thenIdle(5).thenExecute(()->{var story=f.data().state(HarriganVignette.ID);story.putInt("Visit",0);f.data().setState(HarriganVignette.ID,story);
            next.teleportTo(f.in,b.getX()+.5,b.getY(),b.getZ()-4,180,0);next.hasChangedDimension();HarriganVignette.onArrive(next,place);h.assertTrue(!f.data().state(HarriganVignette.ID).getBoolean("FuneralHome0505"),"the next reader has his study");})
        .thenIdle(5).thenExecute(()->{p[0]=back(f,p[0]);h.assertTrue(!home(p[0],place,b),"what is left behind the back wall is closed");})
        .thenIdle(60).thenExecute(()->free(h,p[0],place,b,"whoever quit in the chapel")).thenSucceed();
    }
    @AfterBatch(batch="came_back_harrigan") public static void harriganDone(ServerLevel l){close();}
    /**
     * 0.4.854: fifteen stories keep their day, their night or their run only in memory. Two readers are in one when the server stops. The first one back begins it anew, and the second comes back to what the first has begun: they come in too, as by the door. They kept what
     * they had done on a day that was gone, and nobody had counted them in on this one. Whoever drops out for a moment while a friend goes on is still where they were in it.
     */
    private static void secondBack(GameTestHelper h,LabyrinthPlace... places){
        var f=fixture(h);ServerPlayer[] c=new ServerPlayer[2];var wrong=new java.util.ArrayList<String>();var seq=h.startSequence();
        for(var place:places)seq=seq.thenExecute(()->{f.build(place);hold(f,place);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground of "+place))
            .thenExecute(()->{for(int i=0;i<2;i++)c[i]=f.player("second_back_"+i,place);}).thenIdle(20)
            .thenExecute(()->{for(var p:c)note(f,p,place);quits(f,c[1]);}).thenIdle(20).thenExecute(()->c[1]=back(f,c[1])).thenIdle(20)
            .thenExecute(()->{if(!noted(f,c[1],place))wrong.add(place+": gone for a second, and taken for somebody who has just come in");for(var p:c){note(f,p,place);quits(f,p);}stop(f);f.reload();c[0]=back(f,c[0]);}).thenIdle(20)
            .thenExecute(()->{if(noted(f,c[0],place))wrong.add(place+": the first one back does not come in");c[1]=back(f,c[1]);}).thenIdle(20)
            .thenExecute(()->{if(noted(f,c[1],place))wrong.add(place+": the second one back does not come in");for(var p:c)quits(f,p);stop(f);});
        seq.thenExecute(()->{h.assertTrue(wrong.isEmpty(),String.join("; ",wrong));close();h.succeed();});
    }
    /** What fifteen stories have in memory, gone as with a server that stops. The museum and the cold room hear of that for themselves. */
    private static void stop(LiteraryTests.Fixture f){LiteraryVignettes.stopped();Uptime.stopped(f.in.getServer(),Waxworks.class,WaxShift.class,ColdNight.class);}
    /** A count every arrival begins anew (LiteraryVignettes.onArrive), and which these stories leave alone. */
    private static void note(LiteraryTests.Fixture f,ServerPlayer p,LabyrinthPlace place){var own=f.own(p,place);own.putInt("FanTicks",777);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);}
    private static boolean noted(LiteraryTests.Fixture f,ServerPlayer p,LabyrinthPlace place){return f.own(p,place).getInt("FanTicks")==777;}
    @GameTest(template="empty",batch="second_back_one",timeoutTicks=6000)
    public static void theSecondOneBackComesInTooInFourStories(GameTestHelper h){secondBack(h,LabyrinthPlace.FALLOW,LabyrinthPlace.THE_LIST,LabyrinthPlace.LAST_SEEN,LabyrinthPlace.PINEHOOK);}
    @AfterBatch(batch="second_back_one") public static void secondBackOneDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="second_back_two",timeoutTicks=6000)
    public static void theSecondOneBackComesInTooInFourMore(GameTestHelper h){secondBack(h,LabyrinthPlace.LAST_CROSSING,LabyrinthPlace.THE_DRAWING,LabyrinthPlace.CORNER_HOUSE,LabyrinthPlace.BLACK_CITY);}
    @AfterBatch(batch="second_back_two") public static void secondBackTwoDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="second_back_three",timeoutTicks=6000)
    public static void theSecondOneBackComesInTooInTheLastSeven(GameTestHelper h){secondBack(h,LabyrinthPlace.WAXWORKS,LabyrinthPlace.COLD_ROOM,LabyrinthPlace.KEPT,LabyrinthPlace.LAST_ORDERS,LabyrinthPlace.MARSH_SUPPER,LabyrinthPlace.TALL_GRASS,LabyrinthPlace.GROWING_THINGS);}
    @AfterBatch(batch="second_back_three") public static void secondBackThreeDone(ServerLevel l){close();}
    /** 0.4.854: ten of them say to whoever comes in what is to be seen from the way in. Whoever is back in the game far inside stands nowhere near it, and is not told of an alley or a woodshed there. */
    @GameTest(template="empty",batch="back_far_in",timeoutTicks=9000)
    public static void nobodyBackFarInsideIsToldWhatTheWayInLooksLike(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};var wrong=new java.util.ArrayList<String>();var seq=h.startSequence();
        var lines=new java.util.LinkedHashMap<LabyrinthPlace,String>();lines.put(LabyrinthPlace.PINEHOOK,"A woodshed at the end");lines.put(LabyrinthPlace.LAST_CROSSING,"A farm road, running north");lines.put(LabyrinthPlace.THE_DRAWING,"A lane between hedges");
        lines.put(LabyrinthPlace.CORNER_HOUSE,"A street of low houses");lines.put(LabyrinthPlace.BLACK_CITY,"A hut on the ice");lines.put(LabyrinthPlace.KEPT,"Cabinets on both sides");lines.put(LabyrinthPlace.LAST_ORDERS,"bar");
        lines.put(LabyrinthPlace.MARSH_SUPPER,"Corn, cut into paths");lines.put(LabyrinthPlace.TALL_GRASS,"A county road");lines.put(LabyrinthPlace.GROWING_THINGS,"An alley behind");
        for(var e:lines.entrySet()){
            var place=e.getKey();var line=e.getValue();
            seq=seq.thenExecute(()->{f.build(place);hold(f,place);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground of "+place))
                .thenExecute(()->{p[0]=f.player("back_far_in",place);NativeTestPlayers.flush(p[0]);if(NativeTestPlayers.messages(p[0]).stream().noneMatch(m->m.contains(line)))wrong.add(place+": whoever comes in by the door is told");
                    f.at(p[0],place,.5,0,-20.5);quits(f,p[0]);stop(f);f.reload();p[0]=back(f,p[0]);}).thenIdle(60)
                .thenExecute(()->{NativeTestPlayers.flush(p[0]);if(NativeTestPlayers.messages(p[0]).stream().anyMatch(m->m.contains(line)))wrong.add(place+": told of the way in, twenty blocks from it");if(!f.own(p[0],place).getBoolean("Here"))wrong.add(place+": not in it");quits(f,p[0]);stop(f);});
        }
        seq.thenExecute(()->{h.assertTrue(wrong.isEmpty(),String.join("; ",wrong));close();h.succeed();});
    }
    @AfterBatch(batch="back_far_in") public static void backFarInDone(ServerLevel l){close();}
    /** One of a story's things as somebody has it in hand: the item, and the mark by which the story knows it for its own. */
    private static ItemStack thing(Item item,String key,String what){var s=new ItemStack(item);var t=new CompoundTag();t.putString(key,what);s.set(DataComponents.CUSTOM_DATA,CustomData.of(t));return s;}
    /**
     * 0.4.854: what somebody holds of an evening that is gone is gone with it. In five stories it was still in their hands on the next one, after the server had stopped, and in all of them but Pinehook also when they had only quit alone and come back a while
     * later: a second cooler, the key to Len's safe, the launch pin on the first day, the keys of a guest who sat at the table, the pot while it was still on the stove, last year's slip. Whoever drops out for a moment while a friend goes on still has what they held.
     */
    @GameTest(template="empty",batch="back_empty_handed",timeoutTicks=12000)
    public static void whatTheyHeldOfAnEveningThatIsGoneIsGoneToo(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] c=new ServerPlayer[2];var wrong=new ArrayList<String>();var seq=h.startSequence();
        var held=new java.util.LinkedHashMap<LabyrinthPlace,List<ItemStack>>();
        held.put(LabyrinthPlace.PINEHOOK,List.of(thing(PinehookRegistry.COOLER.get(),"Pinehook","cooler"),thing(PinehookRegistry.KEY.get(),"Pinehook","key")));
        held.put(LabyrinthPlace.LAST_CROSSING,List.of(thing(CrossingRegistry.WRENCH.get(),"Crossing","wrench"),thing(CrossingRegistry.PIN.get(),"Crossing","pin")));
        held.put(LabyrinthPlace.THE_DRAWING,List.of(new ItemStack(DrawingRegistry.SLIP.get())));
        held.put(LabyrinthPlace.MARSH_SUPPER,List.of(new ItemStack(MarshRegistry.KEYS.get())));
        held.put(LabyrinthPlace.GROWING_THINGS,List.of(thing(GrowingRegistry.POT.get(),"GrowingSupper","pot"),thing(GrowingRegistry.PLATE.get(),"GrowingSupper","dad")));
        for(var e:held.entrySet()){
            var place=e.getKey();var things=e.getValue();
            seq=seq.thenExecute(()->{f.build(place);hold(f,place);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground of "+place))
                .thenExecute(()->{for(int i=0;i<2;i++)c[i]=f.player("back_empty_handed_"+i,place);}).thenIdle(20)
                // For a moment, while the friend goes on. (Pinehook takes its things back from everybody who leaves the game.)
                .thenExecute(()->{for(var t:things)c[1].getInventory().add(t.copy());quits(f,c[1]);}).thenIdle(10).thenExecute(()->c[1]=back(f,c[1])).thenIdle(30)
                .thenExecute(()->{if(place!=LabyrinthPlace.PINEHOOK)for(var t:things)if(!has(c[1],t))wrong.add(place+": gone for a moment, and "+t+" is gone too");
                    // The server stops with both of them in it.
                    for(var t:things)if(!has(c[1],t))c[1].getInventory().add(t.copy());stop(f);for(var p:c)quits(f,p);f.reload();c[0]=back(f,c[0]);}).thenIdle(60)
                .thenExecute(()->c[1]=back(f,c[1])).thenIdle(60)
                .thenExecute(()->{for(var t:things)if(has(c[1],t))wrong.add(place+": still has "+t+" after the server had stopped");
                    // One of them alone quits with it, and comes back once it has stood empty.
                    quits(f,c[1]);for(var t:things)c[0].getInventory().add(t.copy());quits(f,c[0]);}).thenIdle(260).thenExecute(()->c[0]=back(f,c[0])).thenIdle(60)
                .thenExecute(()->{for(var t:things)if(has(c[0],t))wrong.add(place+": still has "+t+" on the next evening");quits(f,c[0]);stop(f);});
        }
        seq.thenExecute(()->{h.assertTrue(wrong.isEmpty(),String.join("; ",wrong));close();h.succeed();});
    }
    private static boolean has(ServerPlayer p,ItemStack t){return p.getInventory().contains(s->ItemStack.isSameItemSameComponents(s,t));}
    @AfterBatch(batch="back_empty_handed") public static void backEmptyHandedDone(ServerLevel l){close();}
}
