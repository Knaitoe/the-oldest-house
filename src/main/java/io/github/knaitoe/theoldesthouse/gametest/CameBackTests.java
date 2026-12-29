package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
    private static HomeRooms bedrooms(LiteraryTests.Fixture f,ServerPlayer large,ServerPlayer small){
        var h=f.h;var l=h.getLevel();var s=l.getServer();var o=h.absolutePos(BlockPos.ZERO).offset(-260,6,220);
        f.chunks.hold(l,new AABB(o).expandTowards(40,9,16).inflate(1));bedroom(l,o,12,5);bedroom(l,o.offset(22,0,0),6,4);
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
}
