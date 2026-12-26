package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.IndianLakeRooms;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthData;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthDoors;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.LowryCoach;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.837: the station and the night coach, come into by a real door of the House at the end of a hall far wider than either. What is laid of that hall
 * behind their own door lies inside their own closed way in and nowhere else; whoever comes in is set down there in free air, however far to the side of
 * the other door they had stood; and a step back through the door they are in the hall again.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_doors") @PrefixGameTestTemplate(false)
public final class OwnEntranceTests {
    private OwnEntranceTests(){}
    private static LiteraryTests.Fixture active;
    private static void close(){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="own_entrance_station") public static void stationDone(ServerLevel l){close();}
    @AfterBatch(batch="own_entrance_starting_dock") public static void startingDockDone(ServerLevel l){close();}
    @AfterBatch(batch="own_entrance_coach") public static void coachDone(ServerLevel l){close();}
    @AfterBatch(batch="own_entrance_older") public static void olderDone(ServerLevel l){close();}
    @AfterBatch(batch="own_entrance_older_house") public static void olderHouseDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="own_entrance_station",timeoutTicks=2400)
    public static void noHallHangsBehindTheStation(GameTestHelper h){crosses(h,LabyrinthPlace.TETHER,-2,4);}
    /** 0.4.838: nor behind the dock the space course starts from. */
    @GameTest(template="empty",batch="own_entrance_starting_dock",timeoutTicks=2400)
    public static void noHallHangsBehindTheStartingDock(GameTestHelper h){crosses(h,LabyrinthPlace.STARWARD,-2,4);}
    @GameTest(template="empty",batch="own_entrance_coach",timeoutTicks=2400)
    public static void noHallStandsBehindTheCoach(GameTestHelper h){crosses(h,LabyrinthPlace.UNTIL_EVENING,-1,3);}

    /** A station of an older version has no dock: the hall is laid behind it whole, as it was then, and whoever comes in stands where they stood in it. */
    @GameTest(template="empty",batch="own_entrance_older",timeoutTicks=2400)
    public static void anOlderStationIsComeIntoTheOldWay(GameTestHelper h){
        built(h,LabyrinthPlace.TETHER,(f,l,b,hall,door)->{
            for(var at:BlockPos.betweenClosed(b.offset(-3,-2,2),b.offset(3,4,8)))l.setBlock(at,Blocks.AIR.defaultBlockState(),2);
            var from=new Vec3(4.2,0,2.4);var p=through(h,f,hall,door,from);var r=p.position().subtract(Vec3.atBottomCenterOf(b));
            h.assertTrue(r.distanceTo(from.add(0,0,1))<.01&&l.noCollision(p,p.getBoundingBox()),"whoever stood at "+from+" stands there still: "+r);
            for(int x:new int[]{-6,0,6})for(int z:new int[]{3,9,16})h.assertTrue(l.getBlockState(b.offset(x,-1,z)).is(Blocks.GOLD_BLOCK),"the hall's floor at "+x+", -1, "+z+": "+l.getBlockState(b.offset(x,-1,z)));
        });
    }

    /**
     * 0.4.838: out of doors the hall lies in a house of the place's own (HallBehind). Where an older version built there was only a gray box round it, with
     * nothing before it and nothing over it: the house stands as soon as somebody comes out, but not through whoever is where its front will be.
     */
    @GameTest(template="empty",batch="own_entrance_older_house",timeoutTicks=2400)
    public static void aPlaceOfAnOlderVersionHasItsHouseOnceSomebodyComesOut(GameTestHelper h){
        var place=LabyrinthPlace.ELK_LOT;
        built(h,place,(f,l,b,hall,door)->{
            for(var at:BlockPos.betweenClosed(b.offset(-12,0,-1),b.offset(12,15,20))){
                var r=at.subtract(b);boolean box=r.getZ()>0&&r.getZ()<18&&Math.abs(r.getX())<8&&r.getY()<8;
                if(!(l.getBlockState(at).getBlock() instanceof DoorBlock))l.setBlock(at,(box?LiteraryRegistry.SIDING.get():Blocks.AIR).defaultBlockState(),2);
            }
            l.setBlock(b.offset(6,0,0),Blocks.BARREL.defaultBlockState(),2);
            var there=NativeTestPlayers.survival(h,"own_entrance_there");f.players.add(there);there.setNoGravity(true);there.teleportTo(l,b.getX()+4.5,b.getY(),b.getZ()+.5,180,0);
            var p=through(h,f,hall,door,new Vec3(4.2,0,2.4));
            h.assertTrue(p.position().distanceTo(Vec3.atBottomCenterOf(b).add(4.2,0,3.4))<.01&&l.noCollision(p,p.getBoundingBox()),"whoever comes out stands where they stood in the hall: "+p.position().subtract(Vec3.atBottomCenterOf(b)));
            h.assertTrue(l.noCollision(there,there.getBoundingBox()),"nobody is walled in by the front of a house: "+l.getBlockState(there.blockPosition()));
            h.assertTrue(l.getBlockState(b.offset(-4,0,0)).isCollisionShapeFullBlock(l,b.offset(-4,0,0)),"the front stands beside them: "+l.getBlockState(b.offset(-4,0,0)));
            h.assertTrue(l.getBlockState(b.offset(6,0,0)).is(Blocks.BARREL),"what stood where the front would be is still there: "+l.getBlockState(b.offset(6,0,0)));
            there.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-8.5,180,0);
            var wrong=new ArrayList<String>();HallBehind.look(l,b,place,hall,wrong);
            h.assertTrue(wrong.isEmpty(),"with the next arrival the house is whole: "+wrong);
        });
    }

    /** The way in is a passage from the door to z 8, its walls at x -3 and 3, its floor's underside at {@code foot} and its roof at {@code roof}. */
    private static void crosses(GameTestHelper h,LabyrinthPlace place,int foot,int roof){
        built(h,place,(f,l,b,hall,door)->{
            if(place==LabyrinthPlace.UNTIL_EVENING)for(int x:new int[]{-9,0,9})for(int z:new int[]{3,9,16})
                h.assertTrue(l.getBlockState(b.offset(x,-2,z)).is(Blocks.SNOW_BLOCK),place+": the road's snow goes on behind the coach, but at "+x+", -2, "+z+" "+l.getBlockState(b.offset(x,-2,z)));
            var before=new HashMap<BlockPos,BlockState>();
            for(var at:around(b))before.put(at.immutable(),l.getBlockState(at));
            for(var at:BlockPos.betweenClosed(b.offset(-3,foot,2),b.offset(3,roof,8))){
                var r=at.subtract(b);if(Math.abs(r.getX())==3||r.getY()==foot||r.getY()==roof||r.getZ()==8)
                    h.assertTrue(l.getBlockState(at).isCollisionShapeFullBlock(l,at),place+": the way in is open at "+r.toShortString()+": "+l.getBlockState(at));
            }
            for(var from:List.of(new Vec3(4.2,0,2.4),new Vec3(-3.9,0,1.2),new Vec3(.1,0,4.8))){
                var p=through(h,f,hall,door,from);var r=p.position().subtract(Vec3.atBottomCenterOf(b.offset(0,0,1)));
                h.assertTrue(l.noCollision(p,p.getBoundingBox()),place+": whoever stood at "+from+" is set down free: "+r);
                // The coach's own story takes them up its aisle at once; at the station they come in on foot.
                if(place==LabyrinthPlace.UNTIL_EVENING)h.assertTrue(LowryCoach.aboard(b,p.position()),place+": whoever stood at "+from+" is aboard: "+r);
                else h.assertTrue(r.z>.8&&r.z<6.2&&Math.abs(r.x)<1.25&&Math.abs(r.y)<.1,place+": whoever stood at "+from+" is set down in the way in: "+r);
                for(var at:around(b)){
                    var q=at.subtract(b);var now=l.getBlockState(at);var was=before.get(at);
                    if(now.getBlock() instanceof DoorBlock&&was.is(now.getBlock()))continue;
                    if(Math.abs(q.getX())<3&&q.getY()>=-1&&q.getY()<roof&&q.getZ()>1&&q.getZ()<8)continue;
                    h.assertTrue(now==was,place+": nothing of the hall is laid outside the way in, but at "+q.toShortString()+" "+now+" for "+was);
                }
                h.assertTrue(l.getBlockState(b.offset(0,-1,4)).is(Blocks.GOLD_BLOCK),place+": the hall's own floor is what one looks back on: "+l.getBlockState(b.offset(0,-1,4)));
                // In, and back out.
                back(f,p,b,-1.5);back(f,p,b,1.6);
                h.assertTrue(p.position().distanceTo(Vec3.atBottomCenterOf(hall.offset(0,0,1)))<3,place+": a step back through the door and they are in the hall: "+p.position().subtract(Vec3.atBottomCenterOf(hall)));
            }
        });
    }
    private interface Crossing{void at(LiteraryTests.Fixture f,ServerLevel l,BlockPos b,BlockPos hall,LabyrinthData.Door door);}
    /** The place built, and ninety blocks east of it a hall fifteen wide, eight high and seventeen long, all of gold, so that whatever of it is laid elsewhere is known again; a door in it leads to the place. */
    private static void built(GameTestHelper h,LabyrinthPlace place,Crossing then){
        close();var f=new LiteraryTests.Fixture(h);active=f;var l=f.level(place);var b=f.base(place);
        var hall=b.offset(90,0,-20);var door=new LabyrinthData.Door("own_entrance",HouseDimensions.OUTSIDE,hall,Direction.SOUTH,LabyrinthData.toPlace(place),true);
        f.chunks.hold(l,IndianLakeRooms.bounds(b,place));f.chunks.hold(l,new AABB(b).inflate(24));f.chunks.hold(l,new AABB(hall).inflate(24));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"waiting for the ground")).thenExecute(()->{
            f.build(place);f.data().putDoor(door);
            for(var at:BlockPos.betweenClosed(hall.offset(-7,-1,0),hall.offset(7,7,17))){
                var r=at.subtract(hall);boolean shell=Math.abs(r.getX())==7||r.getY()==-1||r.getY()==7||r.getZ()==0||r.getZ()==17;
                l.setBlock(at,(shell?Blocks.GOLD_BLOCK:Blocks.AIR).defaultBlockState(),2);
            }
            then.at(f,l,b,hall,door);
        }).thenIdle(1).thenSucceed();
    }
    /** A reader who stood at {@code from} before the hall's door, gone through it. */
    private static ServerPlayer through(GameTestHelper h,LiteraryTests.Fixture f,BlockPos hall,LabyrinthData.Door door,Vec3 from){
        var p=NativeTestPlayers.survival(h,"own_entrance_"+Math.round(from.z*10));f.players.add(p);p.setNoGravity(true);
        p.teleportTo(f.level(LabyrinthPlace.TETHER),hall.getX()+.5+from.x,hall.getY(),hall.getZ()+.5+from.z,180,0);p.setDeltaMovement(Vec3.ZERO);
        LabyrinthDoors.use(p,door);return p;
    }
    /** The reader, so far out of the door as {@code out}, and what the House does about it. */
    private static void back(LiteraryTests.Fixture f,ServerPlayer p,BlockPos b,double out){
        p.moveTo(b.getX()+.5,b.getY(),b.getZ()+1.5+out);LabyrinthDoors.tickPlayer(p,f.origin);
    }
    /** All that could be touched round the door: wider, lower, higher and longer than any hall that is laid. */
    private static Iterable<BlockPos> around(BlockPos b){return BlockPos.betweenClosed(b.offset(-10,-5,1),b.offset(10,12,20));}
}
