package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.782, Further Down (the owner's design, December 6): a seventh quiet room, after the shelter and before the porch. An apartment
 * hall of seven doors that teaches knocking.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_house_read") @PrefixGameTestTemplate(false)
public final class FurtherDownTests {
    private FurtherDownTests(){}
    private static final HouseReadSites.Room FD=HouseReadSites.Room.FURTHER_DOWN;
    @AfterBatch(batch="further_down") public static void done(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_late") public static void lateDone(ServerLevel ignored){HouseReadTests.close();}

    private static CompoundTag entered(){var visit=new CompoundTag();visit.putBoolean("Entered",true);return visit;}
    private static CompoundTag record(HouseReadSites.Room... rooms){var own=new CompoundTag();for(var room:rooms)own.put(room.key(),entered());return own;}
    private static final HouseReadSites.Room[] OLD_SIX={HouseReadSites.Room.KITCHEN,HouseReadSites.Room.WAITING,HouseReadSites.Room.BATHROOM,HouseReadSites.Room.COATROOM,HouseReadSites.Room.SHELTER,HouseReadSites.Room.PORCH};

    @GameTest(template="empty",batch="further_down_state",timeoutTicks=100)
    public static void theHallComesAfterTheShelter(GameTestHelper h){
        var d=LabyrinthData.get(h.getLevel().getServer());var id=new UUID(782,1);
        try{
            h.assertTrue(HouseReadSites.CHAIN.equals(List.of(HouseReadSites.Room.KITCHEN,HouseReadSites.Room.WAITING,HouseReadSites.Room.BATHROOM,HouseReadSites.Room.COATROOM,HouseReadSites.Room.SHELTER,FD,HouseReadSites.Room.PORCH)),"the hall is met after the shelter and before the porch: "+HouseReadSites.CHAIN);
            d.setStateEntry(HouseReadSites.STATE,id.toString(),record(HouseReadSites.Room.KITCHEN,HouseReadSites.Room.WAITING,HouseReadSites.Room.BATHROOM,HouseReadSites.Room.COATROOM,HouseReadSites.Room.SHELTER));
            h.assertTrue(HouseReadSites.next(d,id)==FD,"a reader past the shelter meets the hall next: "+HouseReadSites.next(d,id));
            var own=d.stateEntry(HouseReadSites.STATE,id.toString());own.put(FD.key(),entered());d.setStateEntry(HouseReadSites.STATE,id.toString(),own);
            h.assertTrue(HouseReadSites.next(d,id)==HouseReadSites.Room.PORCH,"and the porch after it: "+HouseReadSites.next(d,id));
            h.assertTrue(FD.key().equals("further_down")&&FD.offsetZ==524288&&FD.place()==LabyrinthPlace.READ_FURTHER_DOWN&&FD.dimension()==io.github.knaitoe.theoldesthouse.house.HouseDimensions.INTERIOR,"the hall has its own key, offset and place, indoors");
        }finally{d.setStateEntry(HouseReadSites.STATE,id.toString(),new CompoundTag());}
        h.succeed();
    }

    /** The porch still ends the sequence; a reader who meets the hall late is not shown the ending again. */
    @GameTest(template="empty",batch="further_down_state",timeoutTicks=100)
    public static void thePorchStillEndsForAReaderInsideIt(GameTestHelper h){
        var s=h.getLevel().getServer();var d=LabyrinthData.get(s);var id=new UUID(782,2);
        try{
            // Inside the porch when this version arrived: every old room entered, the hall not.
            d.setStateEntry(HouseReadSites.STATE,id.toString(),record(OLD_SIX));
            h.assertTrue(HouseReadSites.ending(s,id,HouseReadSites.Room.PORCH),"a reader inside the porch still gets the ending there");
            // Then meets the hall, late.
            var own=d.stateEntry(HouseReadSites.STATE,id.toString());var hall=entered();hall.putBoolean("Late",true);own.put(FD.key(),hall);d.setStateEntry(HouseReadSites.STATE,id.toString(),own);
            h.assertTrue(!HouseReadSites.ending(s,id,FD),"and the hall, met late, does not show it again");
            // A reader meeting the rooms in order: the hall leads on to the porch, and the porch ends it.
            d.setStateEntry(HouseReadSites.STATE,id.toString(),record(HouseReadSites.Room.KITCHEN,HouseReadSites.Room.WAITING,HouseReadSites.Room.BATHROOM,HouseReadSites.Room.COATROOM,HouseReadSites.Room.SHELTER,FD));
            h.assertTrue(!HouseReadSites.ending(s,id,FD),"in order, the hall is not the end");
            own=d.stateEntry(HouseReadSites.STATE,id.toString());own.put(HouseReadSites.Room.PORCH.key(),entered());d.setStateEntry(HouseReadSites.STATE,id.toString(),own);
            h.assertTrue(HouseReadSites.ending(s,id,HouseReadSites.Room.PORCH),"the porch is");
        }finally{d.setStateEntry(HouseReadSites.STATE,id.toString(),new CompoundTag());}
        h.succeed();
    }

    @GameTest(template="empty",batch="further_down",timeoutTicks=400)
    public static void theHallsLinesOnBlack(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_lines");
        String lived="Once you walked a long hall in a building full of other people's lives. Somebody was home behind every door. You could tell by what leaked out under them: a radio up too loud, a dog, a television, a tap nobody had shut off.";
        String errand="They'd told you to knock when you got there. They hadn't told you which door.";
        String closing="Every door on that hall had a life going on behind it. Out in the hall there was only you and the sound of your own knuckles. The one door that let you through was the one with nobody home.";
        h.assertTrue(HouseReadStory.opening(FD).equals(lived+HouseReadStory.PAGE+errand),"the opening is the lived-in place, then the errand: "+HouseReadStory.opening(FD));
        h.assertTrue(HouseReadStory.closing(FD).equals(closing),"the closing is the owner's: "+HouseReadStory.closing(FD));
        h.assertTrue(HouseReadStory.closing(p.server,p.getUUID(),FD).equals(closing),"without the second knock on the crying woman's door it is unchanged");
        var own=HouseReadSites.state(p.server,p.getUUID());var visit=own.getCompound(FD.key());visit.putBoolean("KnockedCrying",true);own.put(FD.key(),visit);LabyrinthData.get(p.server).setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),own);
        h.assertTrue(HouseReadStory.closing(p.server,p.getUUID(),FD).equals(closing+" Back down the hall, the old woman was still crying."),"with it, one sentence is added: "+HouseReadStory.closing(p.server,p.getUUID(),FD));
        h.assertTrue(HouseReadStory.closing(p.server,p.getUUID(),HouseReadSites.Room.SHELTER).equals(HouseReadStory.closing(HouseReadSites.Room.SHELTER)),"no other room's closing changes");
        h.assertTrue("minecraft:block.wooden_door.close".equals(HouseReadStory.cut(FD)),"the card is cut off with a door shutting");
        h.assertTrue(HouseReadStory.waiting(p,FD).equals("The door won't open. Somebody down the hall is expecting you."),"the locked doors say somebody is expecting the reader, and not to knock: "+HouseReadStory.waiting(p,FD));
        h.assertTrue(!HouseReadStory.ready(p,FD),"the way on is shut until the silent door is unlatched");
        visit.putBoolean("Unlatched",true);own.put(FD.key(),visit);LabyrinthData.get(p.server).setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),own);
        h.assertTrue(HouseReadStory.ready(p,FD),"and open once it is");
        for(String page:HouseReadStory.opening(FD).split(HouseReadStory.PAGE,-1)){int t=HouseReadStory.page(page);h.assertTrue(t>=40&&t<=200,"each opening page holds long enough to read: "+t);}
        h.succeed();
    }

    @GameTest(template="empty",batch="further_down",timeoutTicks=6000)
    public static void theHallIsBuiltWithSevenDoors(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_build");BlockPos[] b={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building"))
          .thenExecute(()->{
              b[0]=HouseReadSites.base(p.server,p.getUUID(),FD);var l=p.server.getLevel(FD.dimension());var d=LabyrinthData.get(p.server);
              for(var flat:HouseReadHall.Flat.values()){var at=b[0].offset(flat.door);var s=l.getBlockState(at);
                  h.assertTrue(s.getBlock() instanceof DoorBlock&&!s.getValue(DoorBlock.OPEN)&&s.getValue(DoorBlock.FACING)==flat.facing(),"the "+flat+" door stands shut in its wall, facing the hall: "+s);
                  var door=d.door("house_read/"+p.getUUID()+"/further_down/apartment_"+flat.name().toLowerCase(Locale.ROOT));
                  h.assertTrue(door!=null&&door.lower.equals(at)&&"house_read:apartment".equals(door.destination)&&HouseReadHall.flat(door)==flat,"and is registered as an apartment door: "+door);}
              var exit=b[0].offset(HouseReadHall.EXIT);var s=l.getBlockState(exit);
              h.assertTrue(s.getBlock() instanceof DoorBlock&&!s.getValue(DoorBlock.OPEN),"the silent door stands shut at the end of the hall: "+s);
              var on=d.door("house_read/"+p.getUUID()+"/further_down/on");h.assertTrue(on!=null&&on.lower.equals(exit)&&"house_read:on".equals(on.destination),"it is the way on: "+on);
              var entry=d.door("house_read/"+p.getUUID()+"/further_down/entry");h.assertTrue(entry!=null&&entry.lower.equals(b[0].offset(HouseReadRooms.COAT_ENTRY)),"the way back is behind the reader: "+entry);
              for(var rel:BlockPos.betweenClosed(-1,0,-43,1,2,-41))h.assertTrue(l.getBlockState(b[0].offset(rel)).isAir(),"beyond the silent door is a dark space: "+rel.toShortString());
              for(int z=-39;z<=1;z++)h.assertTrue(l.getBlockState(b[0].offset(0,0,z)).isAir()&&l.getBlockState(b[0].offset(0,-1,z)).isSolid(),"the hall's floor runs its length: "+z);
              h.assertTrue(HouseReadRooms.bounds(b[0],FD).contains(b[0].offset(0,0,-42).getCenter())&&HouseReadRooms.bounds(b[0],FD).contains(b[0].offset(0,0,1).getCenter()),"the room holds the hall and the space beyond its silent door");
              HouseReadAudit.check(h,l,b[0],FD);HouseReadExport.save(l,b[0],FD,"further_down");
          }).thenSucceed();
    }

    private static BlockState at(ServerLevel l,BlockPos b,BlockPos rel){return l.getBlockState(b.offset(rel));}
    private static boolean is(BlockState s,HouseReadPropBlock.Part part){return s.is(HouseReadRegistry.FITTING.get())&&s.getValue(HouseReadPropBlock.PART)==part;}

    @GameTest(template="empty",batch="further_down",timeoutTicks=6000)
    public static void theHallsFittingsStartAsTheSpecSays(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_fittings");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building"))
          .thenExecute(()->{
              var b=HouseReadSites.base(p.server,p.getUUID(),FD);var l=p.server.getLevel(FD.dimension());
              for(var flat:HouseReadHall.Flat.values()){
                  var peep=at(l,b,flat.foot().above());h.assertTrue(is(peep,HouseReadPropBlock.Part.PEEPHOLE)&&!peep.getValue(HouseReadPropBlock.TURNED)&&peep.getValue(HouseReadPropBlock.LIFTED)==0&&peep.getValue(HorizontalDirectionalBlock.FACING)==flat.facing().getOpposite(),"the "+flat+" door's peephole is a pinprick of warm light: "+peep);
                  var lamp=at(l,b,flat.foot().above(3));h.assertTrue(is(lamp,HouseReadPropBlock.Part.HALL_LAMP)&&!lamp.getValue(HouseReadPropBlock.TURNED),"a lamp is lit over the "+flat+" door: "+lamp);
              }
              var silent=at(l,b,HouseReadHall.EXIT.south().above());h.assertTrue(is(silent,HouseReadPropBlock.Part.PEEPHOLE)&&silent.getValue(HouseReadPropBlock.TURNED),"the silent door's peephole is dark: "+silent);
              h.assertTrue(is(at(l,b,HouseReadHall.EXIT.south().above(3)),HouseReadPropBlock.Part.HALL_LAMP),"and a lamp hangs over it too");
              for(var flat:List.of(HouseReadHall.Flat.MUSIC,HouseReadHall.Flat.DOG)){var s=at(l,b,flat.foot());h.assertTrue(is(s,HouseReadPropBlock.Part.UNDER_LIGHT)&&!s.getValue(HouseReadPropBlock.TURNED)&&s.getValue(HouseReadPropBlock.LIFTED)==0,"a whole strip of light lies under the "+flat+" door: "+s);}
              var tv=at(l,b,HouseReadHall.Flat.TELEVISION.foot());h.assertTrue(is(tv,HouseReadPropBlock.Part.UNDER_BLUE)&&!tv.getValue(HouseReadPropBlock.TURNED),"a blue flicker under the television's: "+tv);
              var water=at(l,b,HouseReadHall.Flat.WATER.foot());h.assertTrue(is(water,HouseReadPropBlock.Part.UNDER_WATER)&&water.getValue(HouseReadPropBlock.LIFTED)==0,"a dry gap under the water door: "+water);
              var carving=at(l,b,HouseReadHall.Flat.KID.foot());h.assertTrue(is(carving,HouseReadPropBlock.Part.CARVING),"\"hit me\" is carved low on the first door: "+carving);
              for(var flat:List.of(HouseReadHall.Flat.WOMAN))h.assertTrue(at(l,b,flat.foot()).isAir(),"no light under the old woman's door");
              h.assertTrue(at(l,b,HouseReadHall.EXIT.south()).isAir(),"nor under the silent door");
              for(var rel:BlockPos.betweenClosed(-2,0,-39,2,0,1)){var s=at(l,b,rel);h.assertTrue(!is(s,HouseReadPropBlock.Part.INVITATION)&&!is(s,HouseReadPropBlock.Part.COLLAR_TAG)&&!is(s,HouseReadPropBlock.Part.RUBBER_BALL),"nothing has come out under a door yet: "+rel.toShortString());}
              h.assertTrue(HouseReadPropBlock.light(at(l,b,HouseReadHall.Flat.KID.foot().above(3)))>0&&HouseReadPropBlock.light(at(l,b,HouseReadHall.Flat.MUSIC.foot()))>0,"the lamps and the light under the doors give light");
              HouseReadAudit.check(h,l,b,FD);
          }).thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_late",timeoutTicks=6000)
    public static void aReaderPastThePorchMeetsTheHallLate(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_late");var d=f.data();var id=p.getUUID();LabyrinthData.Door[] from={null};int[] depth={0};
        var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));h.onEachTick(()->HouseReadTests.transition(p));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{
              // Three crossings deep before the hall existed: while every quiet room was done they counted.
              from[0]=HouseReadTests.source(f);d.clearReturns(id);d.setStateEntry(HouseReadSites.STATE,id.toString(),new CompoundTag());
              var spot=new LabyrinthData.Waypoint(h.getLevel().dimension(),Vec3.ZERO,0,true);for(int i=0;i<3;i++)d.pushReturn(id,spot);
              d.setStateEntry(HouseReadSites.STATE,id.toString(),record(OLD_SIX));depth[0]=d.returnDepth(id);
              HouseReadSites.owe(d,id,from[0].id);
              HouseReadTests.stand(p,f.in,at,.5,0,1.5);
              h.assertTrue(HouseReadSites.next(d,id)==FD,"a reader who finished the six before the hall existed is dealt it next");
              h.assertTrue(HouseReadSites.offer(p,from[0],LabyrinthPlace.GRAY_CORRIDOR),"and the owed door leads into it");
          })
          .thenWaitUntil(()->{if(HouseReadSites.inside(p)!=FD)java.util.concurrent.locks.LockSupport.parkNanos(2_000_000L);h.assertTrue(HouseReadSites.inside(p)==FD&&!LabyrinthDoors.isBusy(p),"the reader comes into the hall");})
          .thenExecute(()->{
              h.assertTrue(HouseReadTests.visit(p,FD).getBoolean("Late"),"the hall is met late");
              h.assertTrue(depth[0]==3&&d.returnDepth(id)>=depth[0],"their depth in the House is kept, not started again: "+depth[0]+" -> "+d.returnDepth(id));
              h.assertTrue(!HouseReadSites.ending(p.server,id,FD),"and the hall will not end on the warning");
              d.clearReturns(id);
          }).thenSucceed();
    }
}
