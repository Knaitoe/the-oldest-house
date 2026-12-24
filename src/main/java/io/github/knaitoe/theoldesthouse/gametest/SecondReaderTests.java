package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.826: a story one reader has finished, begun by the next. The House gives the second the room the first is done with, and what the
 * first changed in it for good was still changed: boxes unpacked, a mirror broken, a wall gone, a wardrobe swung away.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_together") @PrefixGameTestTemplate(false)
public final class SecondReaderTests {
    private SecondReaderTests(){}
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);SceneInstances.clear();SceneInstances.fixtureCap(0);return active;}
    private static void close(){if(active!=null){active.close();active=null;}SceneInstances.fixtureCap(null);SceneInstances.clear();}

    /**
     * 0.4.830: a reader's own screen measures a second copy from that copy's ground. It measured from the first, so that nobody in a second
     * Lamesa was in town (no haze at its edge, a midnight that stood still, no ground shaking), and the diver's partner had her hair
     * drifting in a second house's rooms.
     */
    @GameTest(template="empty")
    public static void aReadersScreenMeasuresASecondCopyFromItsOwnGround(GameTestHelper h){
        var origin=new BlockPos(1200,70,-800);var street=new Vec3(-30.5,0,-60.5);var parlor=new Vec3(2.5,-24,-168.5);var wrong=new ArrayList<String>();
        for(int copy:new int[]{0,1,2,7}){
            var town=LabyrinthPlaces.base(SceneInstances.shiftedOrigin(origin,copy),LabyrinthPlace.THE_LIST);var lake=LabyrinthPlaces.base(SceneInstances.shiftedOrigin(origin,copy),LabyrinthPlace.LAKE_HOUSE);
            var seen=TheListSite.within(origin,Vec3.atLowerCornerOf(town).add(street));if(seen==null||seen.distanceTo(street)>1e-6)wrong.add("town "+copy+": on Main Street, the screen has them at "+seen);
            if(TheListSite.within(origin,Vec3.atLowerCornerOf(town).add(TheListSite.EAST+30,0,0))!=null)wrong.add("town "+copy+": past its edge, still in town");
            if(!LakeHouseDive.inHouse(origin,Vec3.atLowerCornerOf(lake).add(parlor)))wrong.add("lake "+copy+": in the parlor, out of the house");
            if(LakeHouseDive.inHouse(origin,Vec3.atLowerCornerOf(lake).add(0,-24,-140)))wrong.add("lake "+copy+": out on the lake's bed, in the house");
        }
        h.assertTrue(wrong.isEmpty(),"measured from another copy's ground: "+wrong);h.succeed();
    }

    /** What the first reader's story leaves in the room, done here by the story's own hand where it has one. */
    private interface Left{void by(LiteraryTests.Fixture f,ServerPlayer first,BlockPos b);}

    /** In at the story's door, as the door itself brings a reader; false when the door has no room for them. */
    private static boolean comeIn(LiteraryTests.Fixture f,ServerPlayer p,LabyrinthPlace place){
        var in=SceneInstances.enter(p,place);if(in.door()==null)return false;var b=SceneInstances.base(p.server,place,in.copy());
        p.stopRiding();p.teleportTo(f.level(place),b.getX()+.5,b.getY(),b.getZ()-3,180,0);p.hasChangedDimension();p.setNoGravity(true);p.setDeltaMovement(Vec3.ZERO);
        f.data().visit(p.getUUID(),place);LabyrinthDoors.scenesArrived(p,place,in.door());return true;
    }
    private static Map<BlockPos,BlockState> room(ServerLevel l,BlockPos b,BoundingBox r){
        var out=new HashMap<BlockPos,BlockState>();
        for(var at:BlockPos.betweenClosed(r.minX(),r.minY(),r.minZ(),r.maxX(),r.maxY(),r.maxZ()))out.put(at.immutable(),l.getBlockState(b.offset(at)));
        return out;
    }
    private static void play(GameTestHelper h,LabyrinthPlace place,BoundingBox looked,Left left,Consumer<LiteraryTests.Fixture> also){
        var f=fixture(h);var l=f.level(place);var b=f.base(place);f.chunks.hold(l,IndianLakeRooms.bounds(b,place));
        final List<Map<BlockPos,BlockState>> built=new ArrayList<>();
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),place+": its ground is loaded"))
            .thenExecute(()->{
                LabyrinthBuilder.buildOne(h.getLevel().getServer(),place);f.built.add(place);built.add(room(l,b,looked));
                var first=NativeTestPlayers.survival(h,"room_first");f.players.add(first);
                h.assertTrue(comeIn(f,first,place),place+": the first reader's door opens");
            })
            .thenIdle(3)
            .thenExecute(()->{
                var first=f.players.getFirst();left.by(f,first,b);
                var own=f.own(first,place);own.putBoolean("Completed",true);own.putBoolean("Ready",true);LiteraryVignettes.save(f.data(),first.getUUID(),place,own);
                f.leave(first);
                var now=room(l,b,looked);long changed=built.getFirst().entrySet().stream().filter(e->!now.get(e.getKey()).equals(e.getValue())).count();
                h.assertTrue(changed>0,place+": the first reader's story has changed the room");
            })
            .thenIdle(3)
            .thenExecute(()->{
                var second=NativeTestPlayers.survival(h,"room_second");f.players.add(second);
                h.assertTrue(comeIn(f,second,place),place+": the second reader's door opens");
                var now=room(l,b,looked);var wrong=new ArrayList<String>();
                built.getFirst().forEach((at,was)->{if(!now.get(at).equals(was))wrong.add(at.toShortString()+" "+now.get(at)+" where "+was+" was");});
                h.assertTrue(wrong.isEmpty(),place+": the room is as it was built for the second reader, but for "+wrong.size()+": "+wrong.stream().sorted().limit(6).toList());
                also.accept(f);
            }).thenSucceed();
    }

    @GameTest(template="empty",batch="second_person0826",timeoutTicks=2400)
    public static void theFlatIsWaitingToBeUnpackedAgain(GameTestHelper h){
        play(h,LabyrinthPlace.SECOND_PERSON,LabyrinthPlace.SECOND_PERSON.room(),(f,first,b)->{
            var l=f.level(LabyrinthPlace.SECOND_PERSON);
            // A year: the boxes unpacked and flattened, the street through its seasons, and things of theirs put down where the reader chose.
            for(int season:new int[]{1,2,4,3})SecondPersonSite.season(l,b,season);
            SecondPersonSite.coat(l,b,"",true);SecondPersonSite.glass(l,b,1);SecondPersonSite.mirror(l,b,true);SecondPersonSite.cloth(l,b,0);SecondPersonSite.tin(l,b,2);SecondPersonSite.sleeve(l,b,0);
            SecondPersonSite.thing(l,b,SecondPersonSite.MAT.north(),"ticket",0);SecondPersonSite.thing(l,b,SecondPersonSite.PHOTO_BOX.east(3),"photo",0);SecondPersonSite.benchBook(l,b,true);
        },f->{
            // And the first reader, back for how it ended, does not walk into a year somebody else has begun.
            var first=f.players.getFirst();f.leave(f.players.getLast());
            h.assertTrue(SceneInstances.enter(first,LabyrinthPlace.SECOND_PERSON).door()==null,"the flat is the second reader's now");
        });
    }
    @AfterBatch(batch="second_person0826") public static void flatDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="second_dare0826",timeoutTicks=2400)
    public static void theMirrorIsWholeForTheNextDare(GameTestHelper h){
        play(h,LabyrinthPlace.DARE_IN_THE_DARK,LabyrinthPlace.DARE_IN_THE_DARK.room(),(f,first,b)->{
            var l=f.level(LabyrinthPlace.DARE_IN_THE_DARK);
            for(int x=0;x<DareMirrorBlock.WIDTH;x++)for(int y=0;y<DareMirrorBlock.HEIGHT;y++){var at=b.offset(DareRooms.MIRROR).offset(x,y,0);l.setBlock(at,l.getBlockState(at).setValue(DareMirrorBlock.SHATTERED,true),2);}
            for(var kid:List.of(DareRooms.KID_A,DareRooms.KID_B))l.setBlock(b.offset(kid),DareFittingBlock.of(DareFittingBlock.Kind.SHEET,Direction.NORTH,0),3);
            for(int y=0;y<2;y++){var exit=b.offset(0,y,DareRooms.EXIT_Z);l.setBlock(exit,l.getBlockState(exit).setValue(DoorBlock.OPEN,true),2);}
        },f->{});
    }
    @AfterBatch(batch="second_dare0826") public static void dareDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="second_longer0826",timeoutTicks=2400)
    public static void theToasterIsWhereItWasForTheNextEvening(GameTestHelper h){
        play(h,LabyrinthPlace.LITTLE_LONGER,LabyrinthPlace.LITTLE_LONGER.room(),(f,first,b)->{var l=f.level(LabyrinthPlace.LITTLE_LONGER);LongerTomorrow.shift(l,b);LongerCut.after(l,b);},
            f->h.assertTrue(!LongerAfter.is(f.base(LabyrinthPlace.LITTLE_LONGER)),"the room is not in its afterward"));
    }
    @AfterBatch(batch="second_longer0826") public static void longerDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="second_lake0826",timeoutTicks=2400)
    public static void theWardrobeStandsBeforeTheStairAgain(GameTestHelper h){
        // The lake is a great deal of water: only what stands round the wardrobe is looked at.
        play(h,LabyrinthPlace.LAKE_HOUSE,new BoundingBox(LakeHouseInterior.CLOSET).inflatedBy(8),(f,first,b)->{
            var own=f.own(first,LabyrinthPlace.LAKE_HOUSE);own.putInt("Visit",3);h.assertTrue(LakeHouseStory.click(first,b,LakeHouseInterior.CLOSET,own),"the wardrobe swings away");
            LiteraryVignettes.save(f.data(),first.getUUID(),LabyrinthPlace.LAKE_HOUSE,own);
        },f->{});
    }
    @AfterBatch(batch="second_lake0826") public static void lakeDone(ServerLevel l){close();}
}
