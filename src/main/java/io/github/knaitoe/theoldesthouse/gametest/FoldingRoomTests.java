package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.250, the Folding Rooms (docs/FOLDING_ROOMS_0_4_250.md), played with a real reader's hands: the early room's partition stands
 * against its far stop in front of the door, goes only away from whoever pushes it, and clears the door when pushed from the pantry's
 * side; the deep room is crossed by standing off the track, in the recess once the sideboard is out of it and in the morning room's
 * doorway, and pushing the partition past; reaching the far end folds the partitions away and lays the table.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class FoldingRoomTests {
    private FoldingRoomTests(){}
    private static LiteraryTests.Fixture active;
    @AfterBatch(batch="folding_room") public static void done(ServerLevel l){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="folded_rooms") public static void deepDone(ServerLevel l){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="folded_rooms_by_hand") public static void byHandDone(ServerLevel l){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="folding_room_by_hand") public static void earlyByHandDone(ServerLevel l){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="folding_room_across") public static void acrossDone(ServerLevel l){if(active!=null){active.close();active=null;}LabyrinthDoors.clearAll();GroupCrossings.forget();}
    @AfterBatch(batch="folded_rooms_marks") public static void marksDone(ServerLevel l){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="folded_rooms_sideboard") public static void sideboardDone(ServerLevel l){if(active!=null){active.close();active=null;}}
    private static void hold(LiteraryTests.Fixture f,LabyrinthPlace place){var slot=LabyrinthPlaces.slotBounds(f.origin,place);f.chunks.hold(f.in,new AABB(slot.minX(),slot.minY(),slot.minZ(),slot.maxX()+1,slot.maxY()+1,slot.maxZ()+1));}
    /** Stands the reader at a cell of the room, facing south (yaw 0) or north (yaw 180); a hand turns them to what it takes hold of. */
    private static void stand(ServerPlayer p,ServerLevel l,BlockPos b,double x,double z,float yaw){p.teleportTo(l,b.getX()+x,b.getY(),b.getZ()+z,yaw,0);p.setYRot(yaw);p.setYHeadRot(yaw);p.setXRot(0);}
    private static boolean is(ServerLevel l,BlockPos at,FoldBlock.Kind kind){return FoldBlock.is(l.getBlockState(at),kind);}
    /** The place as the House builds it, and a reader in the doorway of its entry. */
    private static ServerPlayer atTheDoor(GameTestHelper h,LiteraryTests.Fixture f,LabyrinthPlace place,String who){
        h.assertTrue(LabyrinthBuilder.buildOne(f.in.getServer(),place),"the House builds it");f.built.add(place);var b=f.base(place);
        var p=NativeTestPlayers.survival(h,who);f.players.add(p);p.teleportTo(f.in,b.getX()+.5,b.getY(),b.getZ()+1.5,180,0);p.hasChangedDimension();p.setNoGravity(true);p.setDeltaMovement(Vec3.ZERO);return p;
    }
    /** Their hand on whichever panel of a partition a look of theirs meets that {@code how} lets pass, and the row it stands on then. */
    private static void hand(GameTestHelper h,ServerPlayer p,BlockPos b,FoldingRooms.Partition q,Predicate<Vec3> how,int then,String what){
        var l=p.serverLevel();int row=FoldingRooms.at(l,b,q);
        for(int y=1;y>=0;y--)for(int x=q.x0();x<=q.x1();x++){
            var at=b.offset(x,y,row);if(Hand.aim(p,at,how)==null)continue;
            Hand.on(h,p,at,how,what);h.assertTrue(FoldingRooms.at(l,b,q)==then,what+": from "+row+" it went to "+FoldingRooms.at(l,b,q)+" and not to "+then+", looking "+p.getLookAngle());return;
        }
        h.fail(what+": no look of theirs meets a panel of it on "+row+" from "+p.position().subtract(Vec3.atLowerCornerOf(b)));
    }

    @GameTest(template="empty",batch="folding_room",timeoutTicks=2400)
    public static void theFoldingRoomsPartitionClearsTheDoorWhenPushedFromThePantrysSide(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=FoldingRooms.EARLY;var b=f.base(place);var l=f.in;hold(f,place);
        var p=NativeTestPlayers.survival(h,"folding_reader");f.players.add(p);
        var q=FoldingRooms.EARLY_P;Predicate<Vec3> any=look->true;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the room is resident"))
            .thenExecute(()->{
                var puzzle=PuzzleRooms.Puzzle.of(place);
                h.assertTrue(puzzle!=null&&!puzzle.deep&&puzzle.family==PuzzleRooms.Family.FOLD&&!place.isVignette()&&place.authored()&&WitnessAccount.Story.of(place.id())==null,"an early puzzle room of the folding partitions, built whole, and no story");
                FoldingRooms.buildEarly(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);
                var farAt=b.offset(PuzzleRooms.farDoor(place));
                h.assertTrue(l.getBlockState(farAt).getBlock() instanceof DoorBlock&&!l.getBlockState(farAt).is(net.minecraft.world.level.block.Blocks.IRON_DOOR),"the far door is an ordinary door: only the partition is in the way");
                h.assertTrue(FoldingRooms.at(l,b,q)==-13&&is(l,b.offset(FoldingRooms.EARLY_DOOR_FRONT),FoldBlock.Kind.PANEL)&&l.getBlockState(b.offset(1,3,-13)).isAir()&&is(l,b.offset(q.x0(),3,-13),FoldBlock.Kind.HANGER)&&is(l,b.offset(0,4,-13),FoldBlock.Kind.HANGER),"the partition stands in front of the door, two panels high, with the gap above it open but for its hangers");
                h.assertTrue(l.getBlockState(b.offset(FoldingRooms.PANTRY_SOUTH)).isAir()&&l.getBlockState(b.offset(FoldingRooms.PANTRY_NORTH)).isAir(),"the pantry opens on both sides of it");
                // From the south it will not go: it is against its north stop.
                stand(p,l,b,.5,-11.5,180);
                hand(h,p,b,q,any,-13,"pushed away from the dining room, it is at the end of its track");
                // Round through the pantry to the north side: pushed from there it goes south, off the door and across the hatch.
                stand(p,l,b,.5,-15.5,0);
                hand(h,p,b,q,any,-12,"from the other side it rumbles along a panel's length");
                h.assertTrue(is(l,b.offset(-3,1,-12),FoldBlock.Kind.PANEL)&&l.getBlockState(b.offset(FoldingRooms.EARLY_DOOR_FRONT)).isAir(),"it has cleared the door and come to rest across the serving hatch");
                // Every move can be undone: from the dining room it goes back against its stop.
                stand(p,l,b,.5,-9.5,180);
                hand(h,p,b,q,any,-13,"pushed from the dining room it goes back to its stop");
                // Nobody is ever pushed: with someone in its way it stays where it is.
                var other=NativeTestPlayers.survival(h,"folding_bystander");f.players.add(other);stand(other,l,b,2.5,-9.5,180);
                stand(p,l,b,.5,-15.5,0);
                hand(h,p,b,q,any,-12,"from the north it goes again");
                stand(other,l,b,2.5,-10.5,180);
                hand(h,p,b,q,any,-12,"with someone standing in its way it does not move");
                stand(other,l,b,.5,-2.5,180);
                h.assertTrue(!PuzzleRooms.solved(f.data(),place),"not solved until someone reaches the door");
                stand(p,l,b,3.5,-12.5,270);
            })
            .thenWaitUntil(()->h.assertTrue(PuzzleRooms.solved(f.data(),place),"reaching the door solves the room"))
            .thenExecute(()->{
                h.assertTrue(is(l,b.offset(q.x0(),0,-12),FoldBlock.Kind.FOLDED)&&is(l,b.offset(q.x1(),1,-12),FoldBlock.Kind.FOLDED)&&l.getBlockState(b.offset(0,0,-12)).isAir()&&FoldingRooms.at(l,b,q)==Integer.MIN_VALUE,"the partition folds back on its hinges into the corners, and the room is one room");
                FoldingRooms.buildEarly(l,b);h.assertTrue(is(l,b.offset(q.x0(),0,-12),FoldBlock.Kind.FOLDED)&&FoldingRooms.at(l,b,q)==Integer.MIN_VALUE,"built again, it stays folded away");
            })
            .thenSucceed();
    }

    @GameTest(template="empty",batch="folded_rooms",timeoutTicks=2400)
    public static void theFoldedRoomsAreCrossedByStandingOffTheTrackAndLeftLaidForDinner(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=FoldingRooms.DEEP;var b=f.base(place);var l=f.in;hold(f,place);
        var p=NativeTestPlayers.survival(h,"folded_reader");f.players.add(p);
        var p1=FoldingRooms.DEEP_P1;var p2=FoldingRooms.DEEP_P2;var recess=FoldingRooms.RECESS;Predicate<Vec3> any=look->true,down=look->look.z>.3;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident"))
            .thenExecute(()->{
                var puzzle=PuzzleRooms.Puzzle.of(place);
                h.assertTrue(puzzle!=null&&puzzle.deep&&puzzle.builtOn().equals(java.util.List.of(FoldingRooms.EARLY)),"the deep room, offered once the folding room is solved");
                FoldingRooms.buildDeep(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);
                h.assertTrue(FoldingRooms.at(l,b,p1)==-4&&FoldingRooms.at(l,b,p2)==-16&&is(l,b.offset(recess),FoldBlock.Kind.SIDEBOARD),"two partitions across the long room, and the sideboard standing in its recess");
                h.assertTrue(l.getBlockState(b.offset(recess.below())).is(PuzzleRegistry.foldMaterial("marks")),"the floor in the recess is worn where the sideboard's feet have always stood");
                // Pushed up the room past the recess.
                for(int z=-4;z>=-6;z--){stand(p,l,b,.5,z+1.5,180);hand(h,p,b,p1,any,z-1,"the first partition goes up the room");}
                // The sideboard out of the recess and off the track.
                stand(p,l,b,-.5,-5.5,90);Hand.on(h,p,b.offset(recess),"the sideboard in its recess");h.assertTrue(is(l,b.offset(-2,0,-6),FoldBlock.Kind.SIDEBOARD)&&l.getBlockState(b.offset(recess)).isAir(),"the sideboard comes out of its recess");
                stand(p,l,b,-1.5,-3.5,180);Hand.on(h,p,b.offset(-2,0,-6),"the sideboard before its recess");h.assertTrue(is(l,b.offset(-2,0,-5),FoldBlock.Kind.SIDEBOARD),"and down the room");
                stand(p,l,b,-1.5,-2.5,180);Hand.on(h,p,b.offset(-2,0,-5),"the sideboard on the track");h.assertTrue(is(l,b.offset(-2,0,-4),FoldBlock.Kind.SIDEBOARD),"and down again, clear of where the partition must come back");
                // In the recess, the partition comes before the reader, and facing back down the room it goes past them.
                stand(p,l,b,-2.5,-5.6,0);
                hand(h,p,b,p1,any,-6,"from the recess it comes to the reader, beside them");
                hand(h,p,b,p1,down,-5,"and the way they face, on past them");
                h.assertTrue(p.getZ()-b.getZ()<-5,"the reader is on its far side now");
                // The morning room, and its far doorway as the other place to stand off the track.
                h.assertTrue(l.getBlockState(b.offset(FoldingRooms.MORNING_SOUTH)).isAir()&&FoldingRooms.at(l,b,p2)==-16,"the morning room opens off the middle room; its far doorway is behind the second partition");
                stand(p,l,b,-2.5,-15.6,0);
                hand(h,p,b,p2,down,-15,"from the doorway the second partition goes past too");
                h.assertTrue(!PuzzleRooms.solved(f.data(),place),"not solved until someone reaches the far end");
                stand(p,l,b,.5,-21.5,180);
            })
            .thenWaitUntil(()->h.assertTrue(PuzzleRooms.solved(f.data(),place)&&f.data().state(FoldingRooms.STATE).getBoolean("Laid"),"reaching the far end solves the rooms, and they are laid for dinner"))
            .thenExecute(()->{
                h.assertTrue(FoldingRooms.at(l,b,p1)==Integer.MIN_VALUE&&FoldingRooms.at(l,b,p2)==Integer.MIN_VALUE,"both partitions are folded away");
                h.assertTrue(is(l,b.offset(p2.x0(),0,p2.home()),FoldBlock.Kind.FOLDED)&&is(l,b.offset(p2.x1(),1,p2.home()),FoldBlock.Kind.FOLDED),"the second folds home, where its track is worn");
                h.assertTrue(is(l,b.offset(p1.x0(),0,-5),FoldBlock.Kind.FOLDED),"the first folds where it stands, its home taken by the sideboard");
                for(int z=FoldingRooms.TABLE_TO;z<=FoldingRooms.TABLE_FROM;z++)h.assertTrue(is(l,b.offset(0,0,z),FoldBlock.Kind.TABLE),"the table runs down the room: "+z);
                for(int z:FoldingRooms.CHAIR_ROWS)h.assertTrue(is(l,b.offset(-1,0,z),FoldBlock.Kind.CHAIR)&&is(l,b.offset(1,0,z),FoldBlock.Kind.CHAIR),"a chair either side, on the worn marks: "+z);
                h.assertTrue(is(l,b.offset(recess),FoldBlock.Kind.SIDEBOARD)&&!is(l,b.offset(-2,0,-4),FoldBlock.Kind.SIDEBOARD),"the sideboard is back in its recess");
                h.assertTrue(WitnessAccount.count(f.data(),p.getUUID())==0,"and nothing is earned");
            })
            .thenSucceed();
    }

    /**
     * 0.4.851: the whole way through on foot and by hand, with both partitions pushed to the far stops of their tracks first, as anybody does who finds them. The case above had pressed the first one behind the reader's
     * back. From the recess one can only look up the room at it, and so it went on up: nobody got past it, and one push from in front was enough to shut the second for good.
     */
    @GameTest(template="empty",batch="folded_rooms_by_hand",timeoutTicks=9600)
    public static void bothPartitionsAreBroughtPastTheReaderByHandFromTheFarStopsOfTheirTracks(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=FoldingRooms.DEEP;var b=f.base(place);var l=f.in;hold(f,place);var who=new ServerPlayer[1];
        var p1=FoldingRooms.DEEP_P1;var p2=FoldingRooms.DEEP_P2;Predicate<Vec3> any=look->true,down=look->look.z>.3,up=look->look.z<-.3;
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident")).thenExecute(()->who[0]=atTheDoor(h,f,place,"folded_hand"));
        for(int z=p1.start();z>p1.north();z--){int row=z;
            seq=Afoot.walk(h,seq,"up to the first partition",()->new Afoot(who[0],b).to(.5,0,row+1.8)).thenExecute(()->hand(h,who[0],b,p1,any,row-1,"from in front it goes away from them"));
        }
        // The sideboard out of the recess, and down the room out of the partition's way.
        seq=Afoot.walk(h,seq,"before the recess",()->new Afoot(who[0],b).to(-.5,0,-5.5)).thenExecute(()->Hand.on(h,who[0],b.offset(FoldingRooms.RECESS),"the sideboard in its recess"));
        seq=Afoot.walk(h,seq,"down the room from it",()->new Afoot(who[0],b).to(-.5,0,-3.5).to(-1.5,0,-3.5)).thenExecute(()->Hand.on(h,who[0],b.offset(-2,0,-6),"the sideboard before its recess"));
        seq=Afoot.walk(h,seq,"farther down the room",()->new Afoot(who[0],b).to(-1.5,0,-2.5)).thenExecute(()->{Hand.on(h,who[0],b.offset(-2,0,-5),"the sideboard on the track");h.assertTrue(is(l,b.offset(-2,0,-4),FoldBlock.Kind.SIDEBOARD),"it is clear of where the partition comes back to");});
        // Half in the recess one sees up the track as far as its stop. The partition comes, a panel's length at a time, as far as the row above the recess, and does not close on whoever is still half out of it.
        seq=Afoot.walk(h,seq,"to the recess",()->new Afoot(who[0],b).to(-.5,0,-2.5).to(-.5,0,-5.5).to(-2.15,0,-5.65)).thenExecute(()->{
            for(int row=p1.north();row<-7;row++)hand(h,who[0],b,p1,any,row+1,"from the recess it comes back down the track to them");
            hand(h,who[0],b,p1,any,-7,"with somebody half out of the recess it stays where it is");
        });
        seq=Afoot.walk(h,seq,"back into the recess",()->new Afoot(who[0],b).to(-2.5,0,-5.6)).thenExecute(()->{
            hand(h,who[0],b,p1,any,-6,"from right inside the recess it comes before them");hand(h,who[0],b,p1,down,-5,"on their own row it goes the way they face, down the room");
        });
        // Out on its far side, and back in again the same way, and through once more.
        seq=Afoot.walk(h,seq,"out of the recess beyond the first partition, up the room, and back into the recess",()->new Afoot(who[0],b).to(-.5,0,-5.6).to(-.5,0,-9.5).to(-.5,0,-5.6).to(-2.5,0,-5.5)).thenExecute(()->{
            hand(h,who[0],b,p1,any,-6,"and from the recess it comes up the track to them as well");hand(h,who[0],b,p1,up,-7,"facing up the room, it goes up past them");
        });
        seq=Afoot.walk(h,seq,"back where they came from, and into the recess again",()->new Afoot(who[0],b).to(-.5,0,-5.5).to(-.5,0,-2.5).to(-.5,0,-5.5).to(-2.5,0,-5.6)).thenExecute(()->{
            hand(h,who[0],b,p1,any,-6,"down before them again");hand(h,who[0],b,p1,down,-5,"and past them");
        });
        // The second partition: to its stop from in front, round through the morning room, and back past the reader from the far doorway.
        seq=Afoot.walk(h,seq,"up the middle room",()->new Afoot(who[0],b).to(-.5,0,-5.6).to(.5,0,-9.5));
        for(int z=p2.start();z>p2.north();z--){int row=z;
            seq=Afoot.walk(h,seq,"up to the second partition",()->new Afoot(who[0],b).to(.5,0,row+1.8)).thenExecute(()->hand(h,who[0],b,p2,any,row-1,"from in front the second goes away from them too"));
        }
        seq=Afoot.walk(h,seq,"through the morning room to its far doorway",()->new Afoot(who[0],b).to(.5,0,-10.5).to(-4.5,0,-10.5).to(-4.5,0,-15.5).to(-2.15,0,-15.65)).thenExecute(()->{
            for(int row=p2.north();row<-17;row++)hand(h,who[0],b,p2,any,row+1,"from the doorway the second comes back down its track to them");
        });
        seq=Afoot.walk(h,seq,"back into the doorway",()->new Afoot(who[0],b).to(-2.5,0,-15.6)).thenExecute(()->{
            hand(h,who[0],b,p2,any,-16,"from inside the doorway it comes before them");hand(h,who[0],b,p2,down,-15,"and goes past them the way they face");h.assertTrue(!PuzzleRooms.solved(f.data(),place),"not solved until someone reaches the far end");
        });
        seq=Afoot.walk(h,seq,"to the far door",()->new Afoot(who[0],b).to(-.5,0,-15.6).to(.5,0,-24.5)).thenWaitUntil(()->h.assertTrue(PuzzleRooms.solved(f.data(),place)&&f.data().state(FoldingRooms.STATE).getBoolean("Laid"),"at the far end the rooms are solved, and laid for dinner"))
            .thenExecute(()->h.assertTrue(Hand.reaches(who[0],b.offset(PuzzleRooms.farDoor(place))),"their hand is on the far door"));
        Afoot.walk(h,seq,"back through the room that is one room again",()->new Afoot(who[0],b).find(.5,0,-1.5)).thenSucceed();
    }
    /** The early room the same way: round through the pantry, a hand on the partition from its other side, and to the door it had stood before. */
    @GameTest(template="empty",batch="folding_room_by_hand",timeoutTicks=4800)
    public static void theFoldingRoomsDoorIsReachedOnFootOnceAHandHasPushedThePartitionOffIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=FoldingRooms.EARLY;var b=f.base(place);var l=f.in;hold(f,place);var who=new ServerPlayer[1];var q=FoldingRooms.EARLY_P;
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the room is resident")).thenExecute(()->who[0]=atTheDoor(h,f,place,"folding_hand"));
        seq=Afoot.walk(h,seq,"up to the partition",()->new Afoot(who[0],b).to(.5,0,-4.5).to(2.5,0,-4.5).to(2.5,0,-10.5)).thenExecute(()->hand(h,who[0],b,q,look->true,q.start(),"from the dining room it is at the end of its track"));
        seq=Afoot.walk(h,seq,"round through the pantry",()->new Afoot(who[0],b).to(2.5,0,-4.5).to(-1.5,0,-2.5).to(-6.5,0,-2.5).to(-6.5,0,-14.5).to(.5,0,-14.5)).thenExecute(()->hand(h,who[0],b,q,look->true,q.start()+1,"from the pantry's side it goes off the door"));
        Afoot.walk(h,seq,"to the door",()->new Afoot(who[0],b).to(3.5,0,-14.5).to(3.5,0,-12.5)).thenExecute(()->h.assertTrue(Hand.reaches(who[0],b.offset(PuzzleRooms.farDoor(place))),"their hand is on the far door"))
            .thenWaitUntil(()->h.assertTrue(PuzzleRooms.solved(f.data(),place),"and the room is solved")).thenSucceed();
    }
    /**
     * 0.4.854: a hand gets to the far door from beside the partition that stands before it, on either side. It opened, and behind the next door the partition stood before that one too, laid there with the rest of the room: nobody got by it, and
     * there was only the way back. It does not open now until the partition is off it, and then from there as well.
     */
    @GameTest(template="empty",batch="folding_room_across",timeoutTicks=2400)
    public static void theFarDoorStaysShutWhileThePartitionStandsBeforeIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=FoldingRooms.EARLY;var to=LabyrinthPlace.SERVICE_LIFT;var b=f.base(place);var l=f.in;hold(f,place);hold(f,to);var q=FoldingRooms.EARLY_P;var far=b.offset(PuzzleRooms.farDoor(place));var p=new ServerPlayer[1];
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"both are resident")).thenExecute(()->{
            p[0]=atTheDoor(h,f,place,"folding_across");h.assertTrue(LabyrinthBuilder.buildOne(f.in.getServer(),to),"and where the door leads");f.built.add(to);SharedDoorTests.sends(f,LabyrinthPlace.FOLDING_ROOM.id()+"/far",to);
            for(boolean south:new boolean[]{true,false}){
                BlockPos at=null;for(double x=3.4;at==null&&x>.4;x-=.2)for(double off=.5;at==null&&off<1.6;off+=.1){stand(p[0],l,b,x,-12.5+(south?off:-off),270);if(l.noCollision(p[0]))at=Hand.reaches(p[0],far)?far:Hand.reaches(p[0],far.above())?far.above():null;}
                String side=south?"the dining room's side":"the pantry's side";h.assertTrue(at!=null,"a hand gets past the partition's end to the far door from "+side);
                NativeTestPlayers.flush(p[0]);NativeTestPlayers.messages(p[0]);Hand.on(h,p[0],at,"the far door past the partition's end, from "+side);NativeTestPlayers.flush(p[0]);var told=NativeTestPlayers.messages(p[0]);
                h.assertTrue(PuzzleRooms.at(p[0])==place,"with the partition before it the door takes nobody on, from "+side+": they are at "+p[0].position().subtract(Vec3.atLowerCornerOf(f.base(to)))+" behind the next door, and get to it: "+SharedDoorTests.toTheDoor(l,f.base(to),p[0]));
                h.assertTrue(told.stream().anyMatch(line->line.contains("The partition stands across the door")),"and they are told what is in the way: "+told);
            }
            h.assertTrue(!PuzzleRooms.solved(f.data(),place),"nothing is solved by it");
            stand(p[0],l,b,.5,-15.5,0);hand(h,p[0],b,q,look->true,-12,"from the other side it goes off the door");
            stand(p[0],l,b,2.45,-14.2,270);h.assertTrue(!PuzzleRooms.solved(f.data(),place),"nobody has stood before the door yet");Hand.on(h,p[0],Hand.reaches(p[0],far)?far:far.above(),"the far door, from a step aside");
            h.assertTrue(LabyrinthPlaces.placeAt(f.origin,p[0].blockPosition())==to&&SharedDoorTests.toTheDoor(l,f.base(to),p[0]),"with the partition off it the door leads on from there too: "+p[0].position().subtract(Vec3.atLowerCornerOf(f.base(to))));
        }).thenSucceed();
    }
    /**
     * 0.4.851: the sideboard comes to whoever pulls it. From inside the recess they had it come right before them, as wide as the opening and too high to get over under its lintel, and there they stayed. Pulled out into the doorway
     * of the entry it shut the rooms to everybody else.
     */
    @GameTest(template="empty",batch="folded_rooms_sideboard",timeoutTicks=9600)
    public static void theSideboardShutsNobodyIntoTheRecessAndNobodyOutOfTheRooms(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=FoldingRooms.DEEP;var b=f.base(place);var l=f.in;hold(f,place);var who=new ServerPlayer[1];var p1=FoldingRooms.DEEP_P1;
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident")).thenExecute(()->who[0]=atTheDoor(h,f,place,"folded_sideboard"));
        for(int z=p1.start();z>-7;z--){int row=z;
            seq=Afoot.walk(h,seq,"up to the first partition",()->new Afoot(who[0],b).to(.5,0,row+1.8)).thenExecute(()->hand(h,who[0],b,p1,look->true,row-1,"from in front it goes away from them"));
        }
        seq=pull(h,seq,who,b,new double[]{.5,-5.5},FoldingRooms.RECESS,new BlockPos(-2,0,-6));
        seq=pull(h,seq,who,b,new double[]{1.5,-5.5},new BlockPos(-2,0,-6),new BlockPos(-1,0,-6));
        seq=Afoot.walk(h,seq,"round it into the recess",()->new Afoot(who[0],b).to(1.5,0,-4.5).to(-1.6,0,-4.5).to(-1.6,0,-5.3).to(-2.5,0,-5.5));
        seq=pull(h,seq,who,b,null,new BlockPos(-1,0,-6),new BlockPos(-2,0,-6)).thenExecute(()->{Hand.on(h,who[0],b.offset(-2,0,-6),"the sideboard right before the recess");
            h.assertTrue(is(l,b.offset(-1,0,-6),FoldBlock.Kind.SIDEBOARD),"with the wall at their back they shove it off again");});
        seq=Afoot.walk(h,seq,"out of the recess",()->new Afoot(who[0],b).to(-1.6,0,-5.3).to(-1.6,0,-4.5).to(2.4,0,-4.5).to(2.4,0,-5.5));
        // Out to the middle of the room, and down it to the entry's doorway, as far as it comes.
        seq=pull(h,seq,who,b,null,new BlockPos(-1,0,-6),new BlockPos(0,0,-6));
        for(int z=-6;z<-2;z++)seq=pull(h,seq,who,b,new double[]{.5,z+2.7},new BlockPos(0,0,z),new BlockPos(0,0,z+1));
        seq=pull(h,seq,who,b,new double[]{.5,.7},new BlockPos(0,0,-2),new BlockPos(0,0,-1));
        seq=pull(h,seq,who,b,new double[]{.5,1.7},new BlockPos(0,0,-1),BlockPos.ZERO);
        // Whoever comes next stands before the door.
        seq=Afoot.walk(h,seq,"before the entry's door",()->new Afoot(who[0],b).to(.5,0,3.5).to(.5,0,1.5)).thenExecute(()->{Hand.on(h,who[0],b,"the sideboard in the doorway");h.assertTrue(is(l,b.offset(0,0,-1),FoldBlock.Kind.SIDEBOARD),"from the doorway they shove it back in");});
        seq=Afoot.walk(h,seq,"after it",()->new Afoot(who[0],b).to(.5,0,.5)).thenExecute(()->{Hand.on(h,who[0],b.offset(0,0,-1),"the sideboard right behind the doorway");h.assertTrue(is(l,b.offset(0,0,-2),FoldBlock.Kind.SIDEBOARD),"and on into the room");});
        Afoot.walk(h,seq,"and in past it",()->new Afoot(who[0],b).find(.5,0,-4.5)).thenSucceed();
    }
    /** 0.4.851: whoever stands right against the sideboard shoves it, and so it goes back on its marks. It had only ever come nearer, and the line that is for this nobody had heard. */
    @GameTest(template="empty",batch="folded_rooms_marks",timeoutTicks=4800)
    public static void theSideboardIsPutBackOnItsMarksByHand(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=FoldingRooms.DEEP;var b=f.base(place);var l=f.in;hold(f,place);var who=new ServerPlayer[1];var p1=FoldingRooms.DEEP_P1;var out=new BlockPos(-2,0,-6);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident")).thenExecute(()->who[0]=atTheDoor(h,f,place,"folded_marks"));
        for(int z=p1.start();z>-7;z--){int row=z;
            seq=Afoot.walk(h,seq,"up to the first partition",()->new Afoot(who[0],b).to(.5,0,row+1.8)).thenExecute(()->hand(h,who[0],b,p1,look->true,row-1,"from in front it goes away from them"));
        }
        seq=pull(h,seq,who,b,new double[]{-.5,-5.5},FoldingRooms.RECESS,out).thenExecute(()->{NativeTestPlayers.flush(who[0]);NativeTestPlayers.messages(who[0]);});
        seq=pull(h,seq,who,b,null,out,FoldingRooms.RECESS).thenExecute(()->{NativeTestPlayers.flush(who[0]);var told=NativeTestPlayers.messages(who[0]);
            h.assertTrue(told.stream().anyMatch(m->m.contains("the worn marks where its feet stood")),"it is back on its marks, and they are told: "+told);});
        pull(h,seq,who,b,null,FoldingRooms.RECESS,out).thenSucceed();
    }
    /** From this spot on the floor, or where they are, the sideboard on {@code from} comes to {@code to}. */
    private static GameTestSequence pull(GameTestHelper h,GameTestSequence seq,ServerPlayer[] who,BlockPos b,double[] spot,BlockPos from,BlockPos to){
        return (spot==null?seq:Afoot.walk(h,seq,"to pull the sideboard from "+from.toShortString(),()->new Afoot(who[0],b).to(spot[0],0,spot[1]))).thenExecute(()->{Hand.on(h,who[0],b.offset(from),"the sideboard on "+from.toShortString());
            h.assertTrue(is(who[0].serverLevel(),b.offset(to),FoldBlock.Kind.SIDEBOARD),"pulled from "+who[0].position().subtract(Vec3.atLowerCornerOf(b))+", the sideboard comes from "+from.toShortString()+" to "+to.toShortString());});
    }
    /** 0.4.852: a string on the floor of the partition's next place, and a mark drawn on the partition itself, hold nothing up. It said that something stopped it, for good. */
    @GameTest(template="empty",batch="folding_room_left",timeoutTicks=2400)
    public static void neitherAStringNorAMarkStopsAPartition(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=FoldingRooms.EARLY;var b=f.base(place);var l=f.in;hold(f,place);var p=NativeTestPlayers.survival(h,"folding_after");f.players.add(p);var q=FoldingRooms.EARLY_P;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the room is resident")).thenExecute(()->{
            FoldingRooms.buildEarly(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);h.assertTrue(FoldingRooms.at(l,b,q)==-13,"it stands against its north stop");
            h.assertTrue(NavigationAids.placeLine(l,b.offset(0,0,-12))&&NavigationAids.placeChalk(l,b.offset(q.x0(),0,-12),Direction.UP,Direction.NORTH),"a string and a mark lie on the floor before it");
            var drawn=b.offset(1,1,-14);h.assertTrue(NavigationAids.placeChalk(l,drawn,Direction.NORTH,Direction.EAST),"and somebody has drawn on it");
            stand(p,l,b,.5,-15.5,0);hand(h,p,b,q,look->true,-12,"it rumbles along its track over both");
            h.assertTrue(!l.getBlockState(drawn).is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.CHALK_MARK.get()),"what was drawn on it is not left hanging where it stood");
        }).thenSucceed();
    }
    @AfterBatch(batch="folding_room_left") public static void neitherAStringNorAMarkStopsAPartitionDone(ServerLevel l){deepDone(l);}
    /** 0.4.854: when the partitions fold away and the sideboard goes back on its marks, what readers had drawn on them goes too. It had stayed in the air, across the whole width of the open room. */
    @GameTest(template="empty",batch="folded_rooms_drawn",timeoutTicks=2400)
    public static void noArrowHangsWhereAPartitionOrTheSideboardStood(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=FoldingRooms.DEEP;var b=f.base(place);var l=f.in;hold(f,place);var who=new ServerPlayer[1];var mark=io.github.knaitoe.theoldesthouse.house.HouseBlocks.CHALK_MARK.get();
        var side=b.offset(-2,0,-6);int row=FoldingRooms.DEEP_P1.start();var at=java.util.List.of(b.offset(0,1,row+1),b.offset(1,0,row+1),side.east());
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident")).thenExecute(()->{var p=who[0]=atTheDoor(h,f,place,"folded_draws");
            l.setBlock(side,l.getBlockState(b.offset(FoldingRooms.RECESS)),3);l.setBlock(b.offset(FoldingRooms.RECESS),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),3);h.assertTrue(is(l,side,FoldBlock.Kind.SIDEBOARD),"the sideboard has been drawn out of its recess");
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(LabyrinthRegistry.CHALK.get()));stand(p,l,b,.5,-1.5,180);
            for(int i=0;i<2;i++)Hand.on(h,p,at.get(i).north(),look->true,hit->hit.getDirection()==Direction.SOUTH,"the partition, from the door");stand(p,l,b,.5,-5.5,90);Hand.on(h,p,side,look->true,hit->hit.getDirection()==Direction.EAST,"the sideboard");
            for(var a:at)h.assertTrue(l.getBlockState(a).is(mark),"an arrow drawn at "+a.subtract(b));p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);stand(p,l,b,.5,-22.5,180);})
        .thenWaitUntil(()->h.assertTrue(FoldingRooms.at(l,b,FoldingRooms.DEEP_P1)==Integer.MIN_VALUE&&is(l,b.offset(FoldingRooms.RECESS),FoldBlock.Kind.SIDEBOARD)&&l.getBlockState(side).isAir(),"come through to the far end, the partitions fold away and the sideboard is back on its marks")).thenIdle(5)
        .thenExecute(()->{var left=at.stream().filter(a->l.getBlockState(a).is(mark)).map(a->a.subtract(b).toShortString()).toList();h.assertTrue(left.isEmpty(),"arrows left in the air: "+left);}).thenSucceed();
    }
    @AfterBatch(batch="folded_rooms_drawn") public static void noArrowHangsWhereAPartitionOrTheSideboardStoodDone(ServerLevel l){deepDone(l);}
}
