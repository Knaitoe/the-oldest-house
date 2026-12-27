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
    @AfterBatch(batch="further_down_listen") public static void listenDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_back") public static void backDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_idle") public static void idleDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_silent") public static void silentDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_through") public static void throughDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_hand") public static void handDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_kid") public static void kidDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_haircut") public static void haircutDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_dad") public static void dadDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_sounded") public static void soundedDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_away") public static void awayDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_music") public static void musicDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_dog") public static void dogDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_tv") public static void tvDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_water") public static void waterDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_peep") public static void peepDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_once") public static void onceDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_struck") public static void struckDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_leaks") public static void leaksDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_woman") public static void womanDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_hoard") public static void hoardDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_lean") public static void leanDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_woman_away") public static void womanAwayDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_crying") public static void cryingDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_woman_busy") public static void womanBusyDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_tv_open") public static void tvOpenDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_tv_doorway") public static void tvDoorwayDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_tv_after") public static void tvAfterDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_tv_room") public static void tvRoomDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_lamp") public static void lampDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_far") public static void farDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_dark") public static void darkDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_lit") public static void litDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_hands") public static void handsDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_old_hall") public static void oldHallDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_leaf") public static void leafDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_seen") public static void seenDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_short") public static void shortDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_through_her") public static void throughHerDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_on_hand") public static void onHandDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_tag_pet") public static void tagPetDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_tag_blank") public static void tagBlankDone(ServerLevel ignored){HouseReadTests.close();}
    @AfterBatch(batch="further_down_tag_hillary") public static void tagHillaryDone(ServerLevel ignored){HouseReadTests.close();}

    /** A reader in their own built hall, as if they had come in by a dealt door, standing just inside it. */
    static void enter(LiteraryTests.Fixture f,ServerPlayer p,BlockPos[] b){
        DoorSounds.clearAll();var from=new LabyrinthData.Door("native/hall/source",f.in.dimension(),f.origin,Direction.SOUTH,LabyrinthData.DEALT,false);
        HouseReadTests.seed(p,FD,from);b[0]=HouseReadSites.base(p.server,p.getUUID(),FD);HouseReadTests.stand(p,hall(p),b[0],.5,0,.5);
    }
    /** What the server has sent this reader since last asked, flushed first: the test player holds packets to the end of its tick. */
    static java.util.List<net.minecraft.network.protocol.Packet<?>> sent(ServerPlayer p){NativeTestPlayers.flush(p);return HouseReadTests.packets(p);}
    static ServerLevel hall(ServerPlayer p){return p.server.getLevel(FD.dimension());}
    static LabyrinthData.Door door(ServerPlayer p,String name){return LabyrinthData.get(p.server).door("house_read/"+p.getUUID()+"/further_down/"+name);}
    static LabyrinthData.Door door(ServerPlayer p,HouseReadHall.Flat flat){return door(p,"apartment_"+flat.key());}
    /** How many times this reader's hall has noted a sound. */
    static long heard(ServerPlayer p,String what){return DoorSounds.heard().stream().filter(x->x.what().equals(what)&&p.getUUID().equals(x.only())).count();}
    static long heardAt(ServerPlayer p,String what,BlockPos at){return DoorSounds.heard().stream().filter(x->x.what().equals(what)&&x.at().pos().equals(at)).count();}
    static void standAt(ServerPlayer p,BlockPos b,BlockPos rel){HouseReadTests.stand(p,hall(p),b,rel.getX()+.5,rel.getY(),rel.getZ()+.5);}
    static int age(ServerPlayer p){return HouseReadTests.visit(p,FD).getInt("Age");}
    /** The room's age each time this reader's hall notes a sound of this kind, watched tick by tick. */
    static List<Integer> track(GameTestHelper h,ServerPlayer p,String what){var ages=new ArrayList<Integer>();h.onEachTick(()->{long n=heard(p,what);while(ages.size()<n)ages.add(age(p));});return ages;}
    static boolean knock(ServerPlayer p,HouseReadHall.Flat flat){return DoorSounds.knock(p,LabyrinthData.get(p.server),door(p,flat));}
    static void visit(ServerPlayer p,java.util.function.Consumer<CompoundTag> change){var own=HouseReadSites.state(p.server,p.getUUID());var visit=own.getCompound(FD.key());change.accept(visit);own.put(FD.key(),visit);LabyrinthData.get(p.server).setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),own);}
    static BlockState at(ServerPlayer p,BlockPos b,BlockPos rel){return hall(p).getBlockState(b.offset(rel));}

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

    @GameTest(template="empty",batch="further_down_listen",timeoutTicks=6000)
    public static void listeningAtTheHallsDoorsTellsWhatIsBehindThem(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_listen");BlockPos[] b={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->enter(f,p,b))
          .thenExecute(()->{
              var d=LabyrinthData.get(p.server);long now=p.server.getTickCount()+1000;
              var expect=Map.of(HouseReadHall.Flat.KID,"through_ball",HouseReadHall.Flat.MUSIC,"through_music",HouseReadHall.Flat.DOG,"through_dog",HouseReadHall.Flat.TELEVISION,"through_television",HouseReadHall.Flat.WATER,"through_water");
              for(var flat:HouseReadHall.Flat.values()){standAt(p,b[0],flat.foot());now+=500;sent(p);boolean carried=DoorSounds.listen(p,d,now);var sent=sent(p);
                  var what=expect.get(flat);
                  if(what==null)h.assertTrue(!carried,"nothing carries through the "+flat+" door");
                  else{h.assertTrue(carried&&heardAt(p,what,b[0].offset(flat.door))==1,"at the "+flat+" door the reader hears "+what);
                       var carry=DoorSounds.Carry.valueOf(what.substring("through_".length()).toUpperCase(Locale.ROOT));h.assertTrue(HouseReadTests.said(sent,carry.line),"and is told what it is, the first time: "+carry.line);}}
              standAt(p,b[0],HouseReadHall.EXIT.south());now+=500;h.assertTrue(!DoorSounds.listen(p,d,now),"nothing carries through the silent door");
              standAt(p,b[0],HouseReadRooms.COAT_ENTRY.north());now+=500;h.assertTrue(!DoorSounds.listen(p,d,now),"nor through the way back");
              h.assertTrue(DoorSounds.Carry.BALL.line.equals("Through the door: a ball, thumping against the other side.")&&DoorSounds.Carry.DOG.line.equals("Through the door: claws on a hard floor, and a tail thumping.")&&DoorSounds.Carry.TELEVISION.line.equals("Through the door: a television, on a channel with nothing on it."),"the new carries' lines");
          }).thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_back",timeoutTicks=6000)
    public static void theWayBackAnswersAKnock(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_back");BlockPos[] b={null};int[] at={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->enter(f,p,b))
          .thenIdle(5).thenExecute(()->{sent(p);at[0]=age(p);h.assertTrue(DoorSounds.knock(p,LabyrinthData.get(p.server),door(p,"entry")),"the reader knocks on the door they came in by");})
          .thenIdle(18).thenExecute(()->h.assertTrue(heard(p,"hall_entry_reply")==0,"nothing answers at once"))
          .thenWaitUntil(()->h.assertTrue(heard(p,"hall_entry_reply")==1,"something knocks back from the side they left"))
          .thenExecute(()->{
              h.assertTrue(age(p)-at[0]>=24&&age(p)-at[0]<=27,"after a moment: "+(age(p)-at[0]));
              h.assertTrue(HouseReadTests.said(HouseReadTests.packets(p),"From the other side, someone knocks back."),"the reader is told");
              h.assertTrue(DoorSounds.knock(p,LabyrinthData.get(p.server),door(p,"entry")),"and knocks again straight away");})
          .thenIdle(40).thenExecute(()->{
              h.assertTrue(heard(p,"hall_entry_reply")==1,"a knock straight after is not answered again");
              h.assertTrue(!hall(p).getBlockState(b[0].offset(HouseReadRooms.COAT_ENTRY)).getValue(DoorBlock.OPEN)&&!HouseReadStory.ready(p,FD)&&HouseReadSites.inside(p)==FD,"the way back stays shut, and the reader in the hall");
          }).thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_idle",timeoutTicks=4000)
    public static void standingStillTheSilentDoorKnocksOnce(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_idle");BlockPos[] b={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->enter(f,p,b))
          .thenIdle(560).thenExecute(()->h.assertTrue(heard(p,"hall_idle_knock")==0,"standing still a while, nothing yet"))
          .thenWaitUntil(()->h.assertTrue(heard(p,"hall_idle_knock")==1,"then the silent door knocks once, from inside"))
          .thenExecute(()->{h.assertTrue(DoorSounds.heard().stream().anyMatch(x->x.what().equals("hall_idle_knock")&&x.at().pos().equals(b[0].offset(HouseReadHall.EXIT))),"at the far end of the hall");h.assertTrue(age(p)>=600,"after half a minute of standing still: "+age(p));})
          .thenIdle(200).thenExecute(()->{h.assertTrue(heard(p,"hall_idle_knock")==1,"only once while they stay still");standAt(p,b[0],new BlockPos(0,0,-6));})
          .thenIdle(560).thenExecute(()->h.assertTrue(heard(p,"hall_idle_knock")==1,"moved, the count starts again"))
          .thenWaitUntil(()->h.assertTrue(heard(p,"hall_idle_knock")==2,"and standing still again, it knocks again"))
          .thenExecute(()->{var own=HouseReadSites.state(p.server,p.getUUID());var visit=own.getCompound(FD.key());visit.putBoolean("Unlatched",true);own.put(FD.key(),visit);LabyrinthData.get(p.server).setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),own);standAt(p,b[0],new BlockPos(0,0,-12));})
          .thenIdle(640).thenExecute(()->h.assertTrue(heard(p,"hall_idle_knock")==2,"once the door is open it no longer knocks"))
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_silent",timeoutTicks=6000)
    public static void theSilentDoorOpensOnlyToAKnockAfterItsAnswer(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_silent");BlockPos[] b={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],HouseReadHall.EXIT.south());})
          .thenIdle(5).thenExecute(()->{sent(p);h.assertTrue(DoorSounds.knock(p,LabyrinthData.get(p.server),door(p,"on")),"the reader knocks on the silent door");})
          .thenIdle(10).thenExecute(()->h.assertTrue(DoorSounds.knock(p,LabyrinthData.get(p.server),door(p,"on")),"and again before anything answers"))
          .thenWaitUntil(()->h.assertTrue(heard(p,"hall_silent_reply")==1,"two slow knocks come back"))
          .thenExecute(()->h.assertTrue(HouseReadTests.said(HouseReadTests.packets(p),"From behind the door, someone knocks back. Twice, slowly."),"as a resident's do"))
          .thenIdle(40).thenExecute(()->{
              h.assertTrue(heard(p,"hall_unlatched")==0&&!hall(p).getBlockState(b[0].offset(HouseReadHall.EXIT)).getValue(DoorBlock.OPEN)&&!HouseReadStory.ready(p,FD),"the knock made before the answer does not open it");
              h.assertTrue(DoorSounds.knock(p,LabyrinthData.get(p.server),door(p,"on")),"the reader knocks again");})
          .thenIdle(15).thenExecute(()->h.assertTrue(heard(p,"hall_unlatched")==0,"the latch takes a moment"))
          .thenWaitUntil(()->h.assertTrue(heard(p,"hall_unlatched")==1,"then the latch goes"))
          .thenExecute(()->{h.assertTrue(hall(p).getBlockState(b[0].offset(HouseReadHall.EXIT)).getValue(DoorBlock.OPEN),"the door opens onto the hall onward");
              h.assertTrue(hall(p).getBlockState(b[0].offset(HouseReadHall.EXIT.south().above())).isAir(),"0.4.786 (owner: \"peephole remains after door has opened\"): its peephole goes with it");h.assertTrue(HouseReadStory.ready(p,FD),"and the room is done");h.assertTrue(heard(p,"hall_silent_reply")==1,"it answered once");})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_through",timeoutTicks=6000)
    public static void steppingThroughTheSilentDoorLeaves(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_through");BlockPos[] b={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->enter(f,p,b))
          .thenExecute(()->{var own=HouseReadSites.state(p.server,p.getUUID());var visit=own.getCompound(FD.key());visit.putBoolean("Unlatched",true);own.put(FD.key(),visit);LabyrinthData.get(p.server).setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),own);
              var exit=b[0].offset(HouseReadHall.EXIT);var s=hall(p).getBlockState(exit);((DoorBlock)s.getBlock()).setOpen(null,hall(p),s,exit,true);
              standAt(p,b[0],HouseReadHall.EXIT.south());})
          .thenIdle(10).thenExecute(()->h.assertTrue(!HouseReadStory.closing(p),"standing in the open doorway's hall side, the reader is still in the hall"))
          .thenExecute(()->standAt(p,b[0],HouseReadHall.EXIT.north(2)))
          .thenWaitUntil(()->h.assertTrue(!hall(p).getBlockState(b[0].offset(HouseReadHall.EXIT)).getValue(DoorBlock.OPEN),"stepping through, the door shuts behind them"))
          .thenExecute(()->h.assertTrue(!HouseReadStory.closing(p),"and they are still in the hall's copy"))
          .thenWaitUntil(()->h.assertTrue(HouseReadStory.closing(p),"a while later the hall's closing card comes up"))
          .thenExecute(()->{var shown=HouseReadStory.last(p.getUUID());h.assertTrue(shown!=null&&shown.text().equals(HouseReadStory.closing(FD)),"its own closing line, and no ending: "+(shown==null?null:shown.text()));})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_hand",timeoutTicks=6000)
    public static void theApartmentDoorsNeverOpenByHand(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_hand");BlockPos[] b={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->enter(f,p,b))
          .thenIdle(5).thenExecute(()->{
              for(var flat:HouseReadHall.Flat.values()){standAt(p,b[0],flat.foot());sent(p);HouseReadTests.click(p,b[0].offset(flat.door));var sent=sent(p);
                  h.assertTrue(HouseReadTests.said(sent,"The door won't open. Somebody down the hall is expecting you."),"the "+flat+" door won't open");
                  h.assertTrue(!hall(p).getBlockState(b[0].offset(flat.door)).getValue(DoorBlock.OPEN)&&HouseReadSites.inside(p)==FD&&!HouseReadStory.closing(p),"and the reader stays in the hall");}
              h.assertTrue(DoorSounds.heard().stream().noneMatch(x->x.what().equals("knock")),"a hand on a door is not a knock");
              var own=HouseReadSites.state(p.server,p.getUUID());var visit=own.getCompound(FD.key());visit.putBoolean("Unlatched",true);own.put(FD.key(),visit);LabyrinthData.get(p.server).setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),own);
              for(var flat:HouseReadHall.Flat.values()){standAt(p,b[0],flat.foot());sent(p);HouseReadTests.click(p,b[0].offset(flat.door));var sent=sent(p);
                  h.assertTrue(HouseReadTests.said(sent,"The door is locked."),"with the way on open, the "+flat+" door is still locked");
                  h.assertTrue(!hall(p).getBlockState(b[0].offset(flat.door)).getValue(DoorBlock.OPEN)&&HouseReadSites.inside(p)==FD&&!HouseReadStory.closing(p),"and never lets the reader out");}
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

    // ------------------------------------------------------------------------------------------------ the kid, and the dad
    private static final HouseReadHall.Flat KID=HouseReadHall.Flat.KID;

    @GameTest(template="empty",batch="further_down_kid",timeoutTicks=4000)
    public static void theKidKnocksBackAsMuchAsTheReaderDid(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_kid");BlockPos[] b={null};int[] last={0};var kid=track(h,p,"hall_kid_knock");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],KID.foot());})
          .thenIdle(5).thenExecute(()->{h.assertTrue(HouseReadHall.through(p,door(p,KID))==DoorSounds.Carry.BALL,"before a knock, a ball thumps behind the door");h.assertTrue(knock(p,KID),"the reader knocks");
              h.assertTrue(HouseReadHall.through(p,door(p,KID))==null,"at a knock the thumping stops");})
          .thenIdle(8).thenExecute(()->h.assertTrue(knock(p,KID),"twice"))
          .thenIdle(8).thenExecute(()->{h.assertTrue(knock(p,KID),"three times, evenly");last[0]=age(p);})
          .thenWaitUntil(()->h.assertTrue(kid.size()==1,"small knocks come back"))
          .thenExecute(()->{h.assertTrue(kid.get(0)-last[0]>=HouseReadHallDoors.ROUND+11&&kid.get(0)-last[0]<=HouseReadHallDoors.ROUND+13,"once the round is over: "+(kid.get(0)-last[0]));
              h.assertTrue(HouseReadHall.through(p,door(p,KID))==null,"the ball is still while the kid answers");})
          .thenWaitUntil(()->h.assertTrue(kid.size()==3,"as many as the reader made"))
          .thenIdle(1).thenExecute(()->{
              h.assertTrue(kid.get(1)-kid.get(0)==8&&kid.get(2)-kid.get(1)==8,"spaced the same: "+kid);
              h.assertTrue(heardAt(p,"hall_kid_knock",b[0].offset(KID.door))==3,"low on the kid's door");
              h.assertTrue(HouseReadHall.through(p,door(p,KID))==DoorSounds.Carry.BALL,"and the ball starts again");
              h.assertTrue(HouseReadTests.visit(p,FD).getInt("KidRounds")==1,"one round played");
          }).thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_haircut",timeoutTicks=4000)
    public static void aShaveAndAHaircutIsAnsweredWithTwo(GameTestHelper h){
        h.assertTrue(Arrays.equals(HouseReadHallDoors.answer(new int[]{12,6,6,12}),new int[]{12}),"a shave and a haircut is answered with two knocks a quarter apart");
        h.assertTrue(Arrays.equals(HouseReadHallDoors.answer(new int[]{9,7,15}),new int[]{9,7,15}),"anything else is given back as it was");
        h.assertTrue(HouseReadHallDoors.answer(new int[]{8,8,8,8,8,8,8,8,8,8}).length==7,"at most eight knocks come back");
        h.assertTrue(HouseReadHallDoors.haircut(new int[]{12,6,6,12})&&!HouseReadHallDoors.haircut(new int[]{9,9,9,9})&&!HouseReadHallDoors.haircut(new int[]{12,6,6}),"only five knocks with the quick pair in the middle");
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_haircut");BlockPos[] b={null};var kid=track(h,p,"hall_kid_knock");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],KID.foot());})
          .thenIdle(5).thenExecute(()->h.assertTrue(knock(p,KID),"shave"))
          .thenIdle(14).thenExecute(()->h.assertTrue(knock(p,KID),"and"))
          .thenIdle(7).thenExecute(()->h.assertTrue(knock(p,KID),"a"))
          .thenIdle(7).thenExecute(()->h.assertTrue(knock(p,KID),"hair"))
          .thenIdle(14).thenExecute(()->h.assertTrue(knock(p,KID),"cut"))
          .thenWaitUntil(()->h.assertTrue(kid.size()==2,"two bits"))
          .thenIdle(40).thenExecute(()->{h.assertTrue(kid.size()==2,"and only two: "+kid);h.assertTrue(kid.get(1)-kid.get(0)>=13&&kid.get(1)-kid.get(0)<=16,"a quarter apart: "+kid);})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_dad",timeoutTicks=4000)
    public static void onTheThirdRoundTheDadComes(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_dad");BlockPos[] b={null};int[] cut={-1};boolean[] style={false};
        var kid=track(h,p,"hall_kid_knock");var dad=track(h,p,"hall_dad");var hit=track(h,p,"hall_hit");var ball=track(h,p,"hall_ball");
        h.onEachTick(()->{if(b[0]==null)return;for(var x:sent(p))if(x instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket chat&&chat.content().getString().equals("“Cut that out.”")){cut[0]=age(p);
            var st=chat.content().getStyle();style[0]=chat.overlay()&&st.isItalic()&&net.minecraft.network.chat.TextColor.fromLegacyFormat(net.minecraft.ChatFormatting.GRAY).equals(st.getColor());}});
        var peep=KID.foot().above();
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],KID.foot());})
          .thenIdle(5).thenExecute(()->h.assertTrue(knock(p,KID),"a first round"))
          .thenWaitUntil(()->h.assertTrue(kid.size()==1,"answered"))
          .thenIdle(3).thenExecute(()->h.assertTrue(knock(p,KID),"a second round"))
          .thenWaitUntil(()->h.assertTrue(kid.size()==2,"answered"))
          .thenIdle(3).thenExecute(()->{h.assertTrue(dad.isEmpty(),"nobody else yet");h.assertTrue(knock(p,KID),"a third round");})
          .thenWaitUntil(()->h.assertTrue(kid.size()==3,"answered"))
          .thenExecute(()->h.assertTrue(!at(p,b[0],peep).getValue(HouseReadPropBlock.TURNED),"the peephole still lit"))
          .thenWaitUntil(()->h.assertTrue(dad.size()==1,"heavy footsteps cross the room inside"))
          .thenExecute(()->h.assertTrue(dad.get(0)-kid.get(2)==20,"a moment after the third answer: "+(dad.get(0)-kid.get(2))))
          .thenWaitUntil(()->h.assertTrue(hit.size()==1,"one sharp hit"))
          .thenExecute(()->{
              h.assertTrue(cut[0]>=0&&cut[0]-dad.get(0)==40&&hit.get(0)-dad.get(0)==60,"the line, written, then the hit: "+dad+" "+cut[0]+" "+hit);
              h.assertTrue(style[0],"the line on the action bar, quoted, gray and italic");
              h.assertTrue(heardAt(p,"hall_hit",b[0].offset(KID.door))==1,"behind the kid's door");
              h.assertTrue(at(p,b[0],peep).getValue(HouseReadPropBlock.TURNED),"the peephole goes black");
              h.assertTrue(HouseReadHall.through(p,door(p,KID))==null,"the ball does not start again");})
          .thenWaitUntil(()->h.assertTrue(ball.size()==1,"a small ball rolls out under the door"))
          .thenIdle(10).thenExecute(()->{
              h.assertTrue(ball.get(0)-dad.get(0)==100,"a moment after the hit: "+(ball.get(0)-dad.get(0)));
              var center=new BlockPos(0,0,KID.door.getZ());
              h.assertTrue(is(at(p,b[0],center),HouseReadPropBlock.Part.RUBBER_BALL),"and stops on the hall's center line, opposite the door");
              h.assertTrue(at(p,b[0],center.west()).isAir(),"rolled there from under it");
              h.assertTrue(HouseReadHall.through(p,door(p,KID))==null&&HouseReadTests.visit(p,FD).getBoolean("KidDone"),"the kid is done");
              sent(p);HouseReadTests.click(p,b[0].offset(center));h.assertTrue(HouseReadTests.said(sent(p),"A small rubber ball, scuffed."),"the ball is a small rubber ball");
              h.assertTrue(is(at(p,b[0],center),HouseReadPropBlock.Part.RUBBER_BALL),"and it stays");
          }).thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_sounded",timeoutTicks=4000)
    public static void theKidAnswersOnlyKnocksThatSounded(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_sounded");BlockPos[] b={null};var kid=track(h,p,"hall_kid_knock");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],KID.foot());})
          .thenIdle(5).thenExecute(()->h.assertTrue(knock(p,KID),"a knock"))
          .thenIdle(2).thenExecute(()->h.assertTrue(!knock(p,KID),"a second too quickly after does not sound"))
          .thenWaitUntil(()->h.assertTrue(kid.size()==1,"one knock back"))
          .thenIdle(40).thenExecute(()->{h.assertTrue(kid.size()==1,"only for the one that sounded");visit(p,v->{v.putInt("KidRounds",3);v.putBoolean("KidDone",true);});})
          .thenIdle(7).thenExecute(()->h.assertTrue(knock(p,KID),"after the hit the reader knocks"))
          .thenIdle(10).thenExecute(()->h.assertTrue(knock(p,KID),"and knocks"))
          .thenIdle(80).thenExecute(()->{h.assertTrue(kid.size()==1,"and the kid never knocks back");h.assertTrue(heard(p,"hall_dad")==0&&heard(p,"hall_hit")==0,"nor does anything else happen again");})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_away",timeoutTicks=4000)
    public static void aReaderAwayMidAnswerFindsItWhereTheyLeftIt(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_away");BlockPos[] b={null};var dad=track(h,p,"hall_dad");var hit=track(h,p,"hall_hit");var ball=track(h,p,"hall_ball");
        var from=new LabyrinthData.Door("native/hall/source",f.in.dimension(),f.origin,Direction.SOUTH,LabyrinthData.DEALT,false);
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],KID.foot());})
          .thenIdle(5).thenExecute(()->visit(p,v->{v.putInt("KidRounds",3);v.putInt("DadAt",v.getInt("Age"));}))
          .thenWaitUntil(()->h.assertTrue(dad.size()==1,"the dad's steps"))
          .thenIdle(10).thenExecute(()->{HouseReadTests.stand(p,f.in,f.origin,.5,0,.5);HouseReadSites.left(p);h.assertTrue(HouseReadSites.inside(p)==null,"the reader is taken out of the hall");})
          .thenIdle(120).thenExecute(()->{h.assertTrue(hit.isEmpty(),"while they are away nothing goes on without them");HouseReadTests.seed(p,FD,from);standAt(p,b[0],KID.foot());})
          .thenWaitUntil(()->h.assertTrue(hit.size()==1,"back, the hit comes"))
          .thenWaitUntil(()->h.assertTrue(ball.size()==1,"and the ball"))
          .thenIdle(20).thenExecute(()->{
              h.assertTrue(hit.get(0)-dad.get(0)==60&&ball.get(0)-dad.get(0)==100,"on the room's own time, as if they had never gone: "+dad+" "+hit+" "+ball);
              h.assertTrue(dad.size()==1&&hit.size()==1&&ball.size()==1,"and nothing happens twice");
          }).thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ doors 2 to 5
    private static final HouseReadHall.Flat MUSIC=HouseReadHall.Flat.MUSIC,DOG=HouseReadHall.Flat.DOG,TV=HouseReadHall.Flat.TELEVISION,WATER=HouseReadHall.Flat.WATER;
    private static final List<HouseReadHall.Flat> ANSWERING=List.of(MUSIC,DOG,TV,WATER);
    /** Within a tick of the wanted age: notes made in the room's tick and knocks made by the case are watched a tick apart. */
    static boolean near(int got,int want){return Math.abs(got-want)<=1;}
    static int lifted(ServerPlayer p,BlockPos b,BlockPos rel){return at(p,b,rel).getValue(HouseReadPropBlock.LIFTED);}
    static boolean turned(ServerPlayer p,BlockPos b,BlockPos rel){return at(p,b,rel).getValue(HouseReadPropBlock.TURNED);}
    static BlockPos in(HouseReadHall.Flat flat){return flat.foot().relative(flat.facing().getOpposite());}

    @GameTest(template="empty",batch="further_down_music",timeoutTicks=4000)
    public static void theMusicStopsAndFeetComeToTheDoor(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_music");BlockPos[] b={null};int[] k={0};var feet=track(h,p,"hall_feet");var card=track(h,p,"hall_invitation");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],MUSIC.foot());})
          .thenIdle(5).thenExecute(()->{h.assertTrue(HouseReadHall.through(p,door(p,MUSIC))==DoorSounds.Carry.MUSIC&&lifted(p,b[0],MUSIC.foot())==0,"music through the door, and light under it");
              sent(p);k[0]=age(p);h.assertTrue(knock(p,MUSIC),"the reader knocks");
              h.assertTrue(heardAt(p,"hall_music_stop",b[0].offset(MUSIC.door))==1&&HouseReadHall.through(p,door(p,MUSIC))==null,"the music cuts dead");
              h.assertTrue(sent(p).stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundStopSoundPacket stop&&DoorSounds.Carry.MUSIC.soundId().equals(stop.getName())),"at once");})
          .thenWaitUntil(()->h.assertTrue(feet.size()==1,"feet come to the door"))
          .thenExecute(()->h.assertTrue(near(feet.get(0)-k[0],20)&&lifted(p,b[0],MUSIC.foot())==1,"a pair breaks the light: "+(feet.get(0)-k[0])))
          .thenWaitUntil(()->h.assertTrue(feet.size()==2,"another pair"))
          .thenExecute(()->h.assertTrue(feet.get(1)-feet.get(0)==20&&lifted(p,b[0],MUSIC.foot())==2,"and another: "+feet))
          .thenWaitUntil(()->h.assertTrue(feet.size()==3,"until"))
          .thenExecute(()->h.assertTrue(feet.get(2)-feet.get(1)==20&&lifted(p,b[0],MUSIC.foot())==3,"the light under it is blocked end to end: "+feet))
          .thenWaitUntil(()->h.assertTrue(card.size()==1,"an invitation slides out"))
          .thenIdle(1).thenExecute(()->{
              h.assertTrue(card.get(0)-feet.get(0)==60,"a moment after: "+card+" "+feet);
              h.assertTrue(is(at(p,b[0],in(MUSIC)),HouseReadPropBlock.Part.INVITATION),"and lies on the carpet before the door");
              sent(p);HouseReadTests.click(p,b[0].offset(in(MUSIC)));h.assertTrue(HouseReadTests.said(sent(p),"The card says: You're not invited."),"it says the reader is not invited");
              h.assertTrue(feet.size()==3&&HouseReadHall.through(p,door(p,MUSIC))==null,"and nothing more");
          }).thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_dog",timeoutTicks=4000)
    public static void theDogBarksScratchesAndWhines(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_dog");BlockPos[] b={null};int[] k={0};
        var bark=track(h,p,"hall_bark");var scratch=track(h,p,"hall_scratch");var whine=track(h,p,"hall_whine");var tag=track(h,p,"hall_tag");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->enter(f,p,b))
          .thenIdle(30).thenExecute(()->{h.assertTrue(bark.isEmpty(),"from the far end of the hall the dog is quiet");standAt(p,b[0],new BlockPos(0,0,-10));})
          .thenWaitUntil(()->h.assertTrue(bark.size()==1,"coming near, the reader hears it bark"))
          .thenExecute(()->h.assertTrue(heardAt(p,"hall_bark",b[0].offset(DOG.door))==1,"behind the dog's door"))
          .thenWaitUntil(()->h.assertTrue(bark.size()==2,"and again while they are near"))
          .thenExecute(()->{h.assertTrue(bark.get(1)-bark.get(0)==100,"every few seconds: "+bark);k[0]=age(p);h.assertTrue(knock(p,DOG),"the reader knocks");})
          .thenWaitUntil(()->h.assertTrue(scratch.size()==3,"scratching climbs the door"))
          .thenExecute(()->{h.assertTrue(near(scratch.get(0)-k[0],10)&&scratch.get(1)-scratch.get(0)==25&&scratch.get(2)-scratch.get(1)==25,"from its foot, a little at a time: "+k[0]+" "+scratch);
              for(int y=0;y<3;y++)h.assertTrue(heardAt(p,"hall_scratch",b[0].offset(DOG.door).above(y))==1,"at height "+y);})
          .thenWaitUntil(()->h.assertTrue(whine.size()==1,"one whine"))
          .thenExecute(()->h.assertTrue(whine.get(0)-scratch.get(0)==80&&!turned(p,b[0],DOG.foot()),"then silence: "+whine))
          .thenWaitUntil(()->h.assertTrue(turned(p,b[0],DOG.foot()),"and the light under the door goes out"))
          .thenExecute(()->h.assertTrue(near(age(p)-whine.get(0),10),"a moment after the whine: "+(age(p)-whine.get(0))))
          .thenWaitUntil(()->h.assertTrue(tag.size()==1,"a collar tag is pushed out"))
          .thenIdle(1).thenExecute(()->{
              h.assertTrue(tag.get(0)-whine.get(0)==40&&is(at(p,b[0],in(DOG)),HouseReadPropBlock.Part.COLLAR_TAG),"onto the carpet: "+tag);
              sent(p);HouseReadTests.click(p,b[0].offset(in(DOG)));h.assertTrue(tags(sent(p)).equals(List.of("")),"its name scratched off: with no pet of theirs anywhere, the reader is sent no name");
              h.assertTrue(HouseReadHall.through(p,door(p,DOG))==null,"nothing moves behind the door now");})
          .thenIdle(220).thenExecute(()->h.assertTrue(bark.size()==2,"and the dog never barks again: "+bark))
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_tv",timeoutTicks=4000)
    public static void theTelevisionClicksOff(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_tv");BlockPos[] b={null};int[] k={0};var off=track(h,p,"hall_tv_off");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],TV.foot());})
          .thenIdle(5).thenExecute(()->{h.assertTrue(!turned(p,b[0],TV.foot())&&HouseReadHall.through(p,door(p,TV))==DoorSounds.Carry.TELEVISION,"a blue flicker under the door, and static");k[0]=age(p);h.assertTrue(knock(p,TV),"the reader knocks");})
          .thenWaitUntil(()->h.assertTrue(off.size()==1,"the static clicks off"))
          .thenIdle(1).thenExecute(()->{h.assertTrue(near(off.get(0)-k[0],10),"a moment after the knock: "+(off.get(0)-k[0]));
              h.assertTrue(turned(p,b[0],TV.foot())&&HouseReadHall.through(p,door(p,TV))==null,"the flicker stops and nothing carries");})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_water",timeoutTicks=4000)
    public static void theWaterRisesAndIsTurnedOff(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_water");BlockPos[] b={null};int[] k={0};
        var rise=track(h,p,"hall_water_rise");var off=track(h,p,"hall_tap_off");var drip=track(h,p,"hall_drip");var peep=WATER.foot().above();
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],WATER.foot().east());})
          .thenIdle(5).thenExecute(()->{h.assertTrue(HouseReadHall.through(p,door(p,WATER))==DoorSounds.Carry.WATER&&lifted(p,b[0],WATER.foot())==0,"a tap running, and the gap under the door dry");k[0]=age(p);h.assertTrue(knock(p,WATER),"the reader knocks");})
          .thenWaitUntil(()->h.assertTrue(rise.size()==1,"running water rises"))
          .thenExecute(()->h.assertTrue(near(rise.get(0)-k[0],10),"a moment after the knock: "+(rise.get(0)-k[0])))
          .thenWaitUntil(()->h.assertTrue(lifted(p,b[0],WATER.foot())==1,"water comes under the door"))
          .thenExecute(()->h.assertTrue(near(age(p)-rise.get(0),20)&&lifted(p,b[0],peep)==2,"and pours from the peephole: "+(age(p)-rise.get(0))))
          .thenWaitUntil(()->h.assertTrue(lifted(p,b[0],WATER.foot())==2,"it spreads"))
          .thenExecute(()->h.assertTrue(near(age(p)-rise.get(0),40)&&lifted(p,b[0],peep)==2,"still pouring: "+(age(p)-rise.get(0))))
          .thenWaitUntil(()->h.assertTrue(lifted(p,b[0],WATER.foot())==3,"and the door bulges"))
          .thenExecute(()->h.assertTrue(near(age(p)-rise.get(0),60)&&lifted(p,b[0],peep)==3,"in its frame: "+(age(p)-rise.get(0))))
          .thenWaitUntil(()->h.assertTrue(off.size()==1,"then the tap is turned"))
          .thenExecute(()->h.assertTrue(off.get(0)-rise.get(0)==100&&HouseReadHall.through(p,door(p,WATER))==null,"and the running stops: "+(off.get(0)-rise.get(0))))
          .thenWaitUntil(()->h.assertTrue(lifted(p,b[0],peep)==1,"the water falls away"))
          .thenExecute(()->h.assertTrue(near(age(p)-off.get(0),20)&&lifted(p,b[0],WATER.foot())==2,"from the peephole first: "+(age(p)-off.get(0))))
          .thenWaitUntil(()->h.assertTrue(lifted(p,b[0],WATER.foot())==1,"to a seep"))
          .thenExecute(()->h.assertTrue(near(age(p)-off.get(0),60),"a while later: "+(age(p)-off.get(0))))
          .thenWaitUntil(()->h.assertTrue(drip.size()==2,"and a slow leak"))
          .thenExecute(()->{h.assertTrue(drip.get(1)-drip.get(0)==40&&heardAt(p,"hall_drip",b[0].offset(WATER.door))==2,"dripping: "+drip);standAt(p,b[0],new BlockPos(0,0,-38));})
          .thenIdle(130).thenExecute(()->h.assertTrue(drip.size()<=3,"heard only near the door: "+drip))
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_peep",timeoutTicks=4000)
    public static void aKnockedDoorsPeepholeGoesBlack(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_peep");BlockPos[] b={null};
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->enter(f,p,b))
          .thenIdle(5).thenExecute(()->{for(var flat:ANSWERING)h.assertTrue(!turned(p,b[0],flat.foot().above()),"the "+flat+" peephole starts lit");});
        for(var flat:ANSWERING)seq=seq.thenIdle(7).thenExecute(()->{standAt(p,b[0],flat.foot());h.assertTrue(knock(p,flat),"the reader knocks on the "+flat+" door");h.assertTrue(turned(p,b[0],flat.foot().above()),"and its peephole goes black");});
        // 0.4.783: knocking at the water door the reader is past the middle of the hall, and the television door opens behind them, its
        // peephole gone with its face while it stands open.
        seq.thenIdle(200).thenExecute(()->{for(var flat:ANSWERING)if(flat!=TV||!open(p,b[0]))h.assertTrue(turned(p,b[0],flat.foot().above()),"the "+flat+" peephole stays black");
            h.assertTrue(open(p,b[0])&&at(p,b[0],TV.foot().above()).isAir(),"the television door has opened behind the reader at the water door");}).thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_once",timeoutTicks=4000)
    public static void eachDoorAnswersOnce(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_once");BlockPos[] b={null};Map<String,Long> first=new HashMap<>();
        var notes=List.of("hall_music_stop","hall_feet","hall_invitation","hall_scratch","hall_whine","hall_tag","hall_tv_off","hall_water_rise","hall_tap_off");
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->enter(f,p,b));
        for(var flat:ANSWERING)seq=seq.thenIdle(7).thenExecute(()->h.assertTrue(knock(p,flat),"a first knock on the "+flat+" door"));
        seq=seq.thenIdle(200).thenExecute(()->{for(var n:notes)first.put(n,heard(p,n));h.assertTrue(first.values().stream().allMatch(x->x>0),"every door answered: "+first);});
        for(var flat:ANSWERING)seq=seq.thenIdle(7).thenExecute(()->h.assertTrue(knock(p,flat),"a second knock on the "+flat+" door"));
        seq.thenIdle(200).thenExecute(()->{for(var n:notes)h.assertTrue(heard(p,n)==first.get(n),"nothing answers it again: "+n+" "+first.get(n)+" then "+heard(p,n));}).thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ the final review's fixes
    /** A left-click on a block, as the client sends it when the reader hits it. */
    static void hit(ServerPlayer p,BlockPos b,BlockPos rel,Direction face){net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock(p,b.offset(rel),face,net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock.Action.START));}

    @GameTest(template="empty",batch="further_down_struck",timeoutTicks=4000)
    public static void hittingTheWordsOrAPeepholeKnocksOnTheDoor(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_struck");BlockPos[] b={null};var kid=track(h,p,"hall_kid_knock");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],KID.foot().east());})
          .thenIdle(5).thenExecute(()->{hit(p,b[0],KID.foot(),Direction.EAST);h.assertTrue(heardAt(p,"knock",b[0].offset(KID.door))==1,"hitting the words \"hit me\" knocks on the kid's door");})
          .thenWaitUntil(()->h.assertTrue(kid.size()==1,"and the kid knocks back"))
          .thenExecute(()->{standAt(p,b[0],MUSIC.foot());hit(p,b[0],MUSIC.foot().above(),Direction.WEST);h.assertTrue(heardAt(p,"knock",b[0].offset(MUSIC.door))==1&&heard(p,"hall_music_stop")==1,"hitting a peephole knocks on its door");})
          .thenIdle(7).thenExecute(()->{standAt(p,b[0],HouseReadHall.EXIT.south());hit(p,b[0],HouseReadHall.EXIT.south().above(),Direction.SOUTH);h.assertTrue(heardAt(p,"knock",b[0].offset(HouseReadHall.EXIT))==1,"and the silent door's");})
          // 0.4.783: the dog's door, since the television's has opened behind a reader past the middle, its light gone with its face.
          .thenIdle(7).thenExecute(()->{standAt(p,b[0],DOG.foot());hit(p,b[0],DOG.foot(),Direction.UP);h.assertTrue(heardAt(p,"knock",b[0].offset(DOG.door))==1,"as does the light at a door's foot");
              hit(p,b[0],DOG.foot().above(3),Direction.DOWN);})
          .thenIdle(7).thenExecute(()->h.assertTrue(DoorSounds.heard().stream().filter(x->x.what().equals("knock")).count()==4,"but not the lamp over it"))
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_leaks",timeoutTicks=4000)
    public static void whatLeaksOutUnderTheDoorsIsHeardDownTheMiddleOfTheHall(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_leaks");BlockPos[] b={null};long[] before={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->enter(f,p,b))
          .thenWaitUntil(()->h.assertTrue(heardAt(p,"hall_leak",b[0].offset(KID.door))>=1,"coming in, the reader hears the ball against the kid's door"))
          .thenExecute(()->standAt(p,b[0],new BlockPos(0,0,MUSIC.door.getZ())))
          .thenWaitUntil(()->h.assertTrue(heardAt(p,"hall_leak",b[0].offset(MUSIC.door))>=1,"down the middle of the hall, the music"))
          .thenExecute(()->{h.assertTrue(heardAt(p,"hall_leak",b[0].offset(DOG.door))==0,"and not the doors further on");h.assertTrue(knock(p,MUSIC),"the reader knocks");before[0]=heardAt(p,"hall_leak",b[0].offset(MUSIC.door));})
          .thenIdle(120).thenExecute(()->{h.assertTrue(heardAt(p,"hall_leak",b[0].offset(MUSIC.door))==before[0],"and the music stops leaking out");standAt(p,b[0],new BlockPos(0,0,HouseReadHall.Flat.WOMAN.door.getZ()));before[0]=DoorSounds.heard().stream().filter(x->x.what().equals("hall_leak")).count();})
          .thenIdle(120).thenExecute(()->h.assertTrue(DoorSounds.heard().stream().filter(x->x.what().equals("hall_leak")).count()==before[0],"nothing leaks from the old woman's door"))
          .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ part 2: the old woman
    private static final HouseReadHall.Flat WOMAN=HouseReadHall.Flat.WOMAN;
    /** The old woman figures standing in this reader's hall. */
    static List<LiteraryActor> women(ServerPlayer p,BlockPos b){return hall(p).getEntitiesOfClass(LiteraryActor.class,HouseReadHall.bounds(b).inflate(8),a->a.role()==LiteraryActor.SILHOUETTE&&HouseReadHall.woman(a.phase())&&a.owner().filter(p.getUUID()::equals).isPresent());}
    static boolean open(ServerPlayer p,BlockPos b,HouseReadHall.Flat flat){return at(p,b,flat.door).getValue(DoorBlock.OPEN);}
    /** The room's age the first time this reader is shown a written line on the action bar, watched tick by tick. */
    static int[] shown(GameTestHelper h,ServerPlayer p,BlockPos[] b,String line,boolean[] style){int[] when={-1};h.onEachTick(()->{if(b[0]==null)return;for(var x:sent(p))if(x instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket chat&&chat.content().getString().equals(line)&&when[0]<0){when[0]=age(p);
            var st=chat.content().getStyle();style[0]=chat.overlay()&&st.isItalic()&&net.minecraft.network.chat.TextColor.fromLegacyFormat(net.minecraft.ChatFormatting.GRAY).equals(st.getColor());}});return when;}
    /** The same for several lines at once, from the one stream of packets: the age each was first shown, and whether it was written so. */
    static int[] shownEach(GameTestHelper h,ServerPlayer p,BlockPos[] b,String[] lines,boolean[] style){int[] when=new int[lines.length];Arrays.fill(when,-1);h.onEachTick(()->{if(b[0]==null)return;
            for(var x:sent(p))if(x instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket chat)for(int i=0;i<lines.length;i++)if(chat.content().getString().equals(lines[i])&&when[i]<0){when[i]=age(p);
                var st=chat.content().getStyle();style[i]=chat.overlay()&&st.isItalic()&&net.minecraft.network.chat.TextColor.fromLegacyFormat(net.minecraft.ChatFormatting.GRAY).equals(st.getColor());}});return when;}

    @GameTest(template="empty",batch="further_down_woman",timeoutTicks=4000)
    public static void theOldWomanOpensToAKnockAndShutsItInTheirFace(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_woman");BlockPos[] b={null};int[] knocked={-1};boolean[] style={false};
        var chain=track(h,p,"hall_chain");var slam=track(h,p,"hall_slam");boolean[] styled={false,false};var said=shownEach(h,p,b,new String[]{"“Danny? You've got your key, love.”","“You're not Danny.”"},styled);
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],WOMAN.foot());})
          .thenIdle(5).thenExecute(()->{h.assertTrue(knock(p,WOMAN),"the reader knocks on the old woman's door");knocked[0]=age(p);
              h.assertTrue(HouseReadHall.through(p,door(p,WOMAN))==null,"nothing carries through it");})
          .thenWaitUntil(()->h.assertTrue(age(p)>=knocked[0]+10,"a moment"))
          .thenExecute(()->{h.assertTrue(is(at(p,b[0],WOMAN.foot()),HouseReadPropBlock.Part.UNDER_LIGHT),"a light comes on under the door");
              h.assertTrue(!at(p,b[0],HouseReadHall.HOARD_LIGHT).getValue(HouseReadPropBlock.TURNED),"her light is on");h.assertTrue(!open(p,b[0],WOMAN),"the door still shut");})
          .thenWaitUntil(()->h.assertTrue(chain.size()==1,"the chain comes off"))
          .thenExecute(()->h.assertTrue(chain.get(0)-knocked[0]==25,"at +25: "+chain))
          .thenWaitUntil(()->h.assertTrue(open(p,b[0],WOMAN),"the door opens"))
          .thenExecute(()->{h.assertTrue(age(p)-knocked[0]==35,"at +35: "+(age(p)-knocked[0]));var w=women(p,b[0]);h.assertTrue(w.size()==1,"she is in her doorway: "+w.size());
              h.assertTrue(w.get(0).position().distanceTo(Vec3.atBottomCenterOf(b[0].offset(HouseReadHall.HOARD_DOORWAY)))<.3,"just inside it");
              h.assertTrue(w.get(0).gesture()==HouseReadHall.HOPEFUL,"her face hopeful");})
          .thenWaitUntil(()->h.assertTrue(said[0]>=0,"her line, face to face"))
          .thenExecute(()->{h.assertTrue(said[0]-knocked[0]==45&&styled[0],"written on the action bar, quoted, gray and italic, at +45: "+(said[0]-knocked[0]));})
          .thenWaitUntil(()->h.assertTrue(!women(p,b[0]).isEmpty()&&women(p,b[0]).get(0).gesture()==HouseReadHall.SCOWL,"she sees who it is"))
          .thenExecute(()->h.assertTrue(age(p)-knocked[0]==85,"at +85: "+(age(p)-knocked[0])))
          // 0.4.786 (owner: "give the old woman a brief pause and a \"you're not danny,\" before she lunges and retreats").
          .thenWaitUntil(()->h.assertTrue(age(p)>=knocked[0]+110,"a moment more"))
          .thenExecute(()->{var w=women(p,b[0]);h.assertTrue(w.size()==1&&w.get(0).gesture()==HouseReadHall.SCOWL&&said[1]<0,"she stops, scowling, and says nothing yet");
              h.assertTrue(w.get(0).position().distanceTo(Vec3.atBottomCenterOf(b[0].offset(HouseReadHall.HOARD_DOORWAY)))<.3,"still in her doorway");})
          .thenWaitUntil(()->h.assertTrue(said[1]>=0,"then her second line"))
          .thenExecute(()->{h.assertTrue(said[1]-knocked[0]==115&&styled[1],"\"You're not Danny.\" on the action bar, quoted, gray and italic, at +115: "+(said[1]-knocked[0]));
              var w=women(p,b[0]);h.assertTrue(w.size()==1&&w.get(0).gesture()==HouseReadHall.SCOWL_SPEAKING,"said scowling");
              h.assertTrue(w.get(0).position().distanceTo(Vec3.atBottomCenterOf(b[0].offset(HouseReadHall.HOARD_DOORWAY)))<.3,"from her doorway, before the lunge");})
          .thenWaitUntil(()->h.assertTrue(age(p)>=knocked[0]+142,"the lean"))
          .thenExecute(()->{var w=women(p,b[0]);h.assertTrue(w.size()==1&&w.get(0).gesture()==HouseReadHall.LEAN,"she leans out");
              double d=w.get(0).getEyePosition().distanceTo(p.getEyePosition());h.assertTrue(d<1.2,"close enough to fill the reader's view: "+d);})
          .thenWaitUntil(()->h.assertTrue(slam.size()==1,"she slams the door"))
          .thenIdle(1).thenExecute(()->{
              h.assertTrue(slam.get(0)-knocked[0]==155,"at +155: "+slam);h.assertTrue(!open(p,b[0],WOMAN),"the door shut");
              h.assertTrue(women(p,b[0]).isEmpty(),"and she is gone from the hall");
              h.assertTrue(at(p,b[0],WOMAN.foot().above()).getValue(HouseReadPropBlock.TURNED),"its peephole black at once");})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_state",timeoutTicks=100)
    public static void herSkinIsPlainlyUnlikeTheReaders(GameTestHelper h){
        h.assertTrue(HouseReadHallDoors.womanSkin(0xF1D3C2)==HouseReadHall.WOMAN_DARK,"a fair reader's old woman is dark");
        h.assertTrue(HouseReadHallDoors.womanSkin(0x5A3A2A)==HouseReadHall.WOMAN_FAIR,"a dark reader's is fair");
        h.assertTrue(HouseReadHallDoors.womanSkin(-1)==HouseReadHall.WOMAN_FAIR,"one the House has not read gets the fair one");
        h.assertTrue(HouseReadHall.woman(HouseReadHall.WOMAN_FAIR)&&HouseReadHall.woman(HouseReadHall.WOMAN_DARK)&&!HouseReadHall.woman(HouseReadPorch.NEIGHBOR)&&!HouseReadHall.woman(13),"her two phases are hers alone");
        h.succeed();
    }

    @GameTest(template="empty",batch="further_down_hoard",timeoutTicks=4000)
    public static void theHoardIsBehindHerDoor(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_hoard");BlockPos[] b={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);
            int papers=0;
            for(int x=4;x<=8;x++)for(int y=0;y<=2;y++)for(int z=-33;z<=-29;z++){var s=at(p,b[0],new BlockPos(x,y,z));if(is(s,HouseReadPropBlock.Part.NEWSPAPERS))papers++;
                if(z==-31&&x<=7)h.assertTrue(s.isAir()||is(s,HouseReadPropBlock.Part.THRESHOLD)||is(s,HouseReadPropBlock.Part.PENDANT),"one narrow path from the door: "+x+","+y+","+z+" "+s);}
            h.assertTrue(papers>=30,"newspapers stacked to the ceiling: "+papers);
            h.assertTrue(at(p,b[0],new BlockPos(4,1,-30)).isAir()&&at(p,b[0],new BlockPos(4,1,-32)).isAir(),"by the door, kept clear");
            h.assertTrue(is(at(p,b[0],HouseReadHall.HOARD_COAT),HouseReadPropBlock.Part.CHILD_COAT),"a child's coat on a low hook");
            h.assertTrue(is(at(p,b[0],HouseReadHall.HOARD_SHOES),HouseReadPropBlock.Part.SHOES),"and a small pair of shoes");
            h.assertTrue(at(p,b[0],new BlockPos(9,2,-31)).is(HouseReadRegistry.WINDOW.get()),"a window at the end of the path");
            h.assertTrue(is(at(p,b[0],new BlockPos(8,1,-31)),HouseReadPropBlock.Part.NEWSPAPERS),"blocked");
            boolean bags=false,boxes=false;for(int x=4;x<=8;x++)for(int y=0;y<=2;y++)for(int z=-33;z<=-29;z++){var s=at(p,b[0],new BlockPos(x,y,z));bags|=CalderTownBlock.is(s,CalderTownBlock.Kind.BAGS);boxes|=CalderTownBlock.is(s,CalderTownBlock.Kind.BOXES);}
            h.assertTrue(bags&&boxes,"bags and boxes");
            h.assertTrue(is(at(p,b[0],HouseReadHall.HOARD_DOORWAY),HouseReadPropBlock.Part.THRESHOLD)&&is(at(p,b[0],HouseReadHall.HOARD_DOORWAY.above()),HouseReadPropBlock.Part.THRESHOLD),"nobody gets past her doorway");
            h.assertTrue(at(p,b[0],HouseReadHall.HOARD_LIGHT).getValue(HouseReadPropBlock.TURNED),"her light is off until the knock");
        }).thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_lean",timeoutTicks=4000)
    public static void herLeanReachesNoFurtherThanTheHall(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_lean");BlockPos[] b={null};int[] knocked={-1};var slam=track(h,p,"hall_slam");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],WOMAN.foot());})
          .thenIdle(5).thenExecute(()->{h.assertTrue(knock(p,WOMAN),"the reader knocks");knocked[0]=age(p);standAt(p,b[0],new BlockPos(-2,0,-24));})
          .thenWaitUntil(()->h.assertTrue(age(p)>=knocked[0]+HouseReadHallDoors.W_LEAN+HouseReadHallDoors.LEAN_TICKS+1,"the lean"))
          .thenExecute(()->{var w=women(p,b[0]);h.assertTrue(w.size()==1,"she leans out");var door=Vec3.atBottomCenterOf(b[0].offset(WOMAN.door));
              double d=Math.hypot(w.get(0).getX()-door.x,w.get(0).getZ()-door.z);h.assertTrue(d<=2.51,"no further than two and a half blocks from her door: "+d);})
          .thenWaitUntil(()->h.assertTrue(slam.size()==1,"the slam still comes"))
          .thenExecute(()->{h.assertTrue(slam.get(0)-knocked[0]==HouseReadHallDoors.W_SLAM,"on time: "+slam);h.assertTrue(women(p,b[0]).isEmpty(),"nothing is left standing in the hall");})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_woman_away",timeoutTicks=4000)
    public static void aReaderAwayWhileSheStandsThereFindsHerOnce(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_woman_away");BlockPos[] b={null};int[] knocked={-1};var slam=track(h,p,"hall_slam");
        var from=new LabyrinthData.Door("native/hall/source",f.in.dimension(),f.origin,Direction.SOUTH,LabyrinthData.DEALT,false);
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],WOMAN.foot());})
          .thenIdle(5).thenExecute(()->{h.assertTrue(knock(p,WOMAN),"the reader knocks");knocked[0]=age(p);})
          .thenWaitUntil(()->h.assertTrue(age(p)>=knocked[0]+50,"she is in her doorway"))
          .thenExecute(()->{h.assertTrue(women(p,b[0]).size()==1,"once");HouseReadTests.stand(p,f.in,f.origin,.5,0,.5);HouseReadSites.left(p);h.assertTrue(HouseReadSites.inside(p)==null,"the reader is taken out of the hall");})
          .thenIdle(100).thenExecute(()->{h.assertTrue(slam.isEmpty(),"nothing goes on without them");HouseReadTests.seed(p,FD,from);standAt(p,b[0],WOMAN.foot());})
          .thenIdle(5).thenExecute(()->h.assertTrue(women(p,b[0]).size()==1,"back, she is there, once: "+women(p,b[0]).size()))
          .thenWaitUntil(()->h.assertTrue(slam.size()==1,"and the slam comes"))
          .thenExecute(()->h.assertTrue(slam.get(0)-knocked[0]==HouseReadHallDoors.W_SLAM&&women(p,b[0]).isEmpty(),"on the room's own time: "+slam))
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_state",timeoutTicks=100)
    public static void herGesturesAreHerOwn(GameTestHelper h){
        var a=LiteraryRegistry.ACTOR.get().create(h.getLevel());
        for(int phase:new int[]{HouseReadHall.WOMAN_FAIR,HouseReadHall.WOMAN_DARK}){a.appearance(LiteraryActor.SILHOUETTE,phase);a.gesture(HouseReadHall.LEAN);
            h.assertTrue(a.ownGestures()&&!a.crawling()&&!a.reaching(),"her lean is her own, no shared pose: "+phase);}
        a.appearance(LiteraryActor.SILHOUETTE,HouseReadPorch.NEIGHBOR);h.assertTrue(a.ownGestures(),"the porch's neighbor keeps the porch's rule");
        a.appearance(LiteraryActor.SILHOUETTE,13);h.assertTrue(!a.ownGestures(),"a silhouette from neither keeps the shared poses");
        a.discard();h.succeed();
    }

    // ------------------------------------------------------------------------------------------------ 0.4.783: the television door behind
    static BlockState crt(ServerPlayer p,BlockPos b){return at(p,b,HouseReadHall.TV_AT);}
    static boolean open(ServerPlayer p,BlockPos b){var s=at(p,b,TV.door);return s.getBlock() instanceof DoorBlock&&s.getValue(DoorBlock.OPEN);}
    static void faceScreen(ServerPlayer p,BlockPos b){p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,HouseReadHall.screen(b));}
    /** In the hall across from the television's doorway, where the set can be seen through it, facing it. */
    static void watch(ServerPlayer p,BlockPos b){standAt(p,b,new BlockPos(1,0,-19));faceScreen(p,b);}

    @GameTest(template="empty",batch="further_down_tv_open",timeoutTicks=4000)
    public static void theTelevisionDoorOpensBehindAReaderPastTheMiddle(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_tv_open");BlockPos[] b={null};var creak=track(h,p,"hall_creak");var slam=track(h,p,"hall_tv_slam");int[] turned={-1};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],new BlockPos(0,0,-15));})
          .thenIdle(10).thenExecute(()->{h.assertTrue(creak.isEmpty()&&!open(p,b[0]),"short of the middle, nothing");standAt(p,b[0],new BlockPos(0,0,-23));})
          .thenWaitUntil(()->h.assertTrue(creak.size()==1,"past the middle, it creaks open behind them"))
          .thenExecute(()->{h.assertTrue(open(p,b[0]),"its door stands open");var s=crt(p,b[0]);h.assertTrue(s.getValue(HouseReadPropBlock.LIFTED)==0&&s.getValue(HouseReadPropBlock.TURNED),"the television inside is off: "+s);})
          .thenIdle(30).thenExecute(()->{h.assertTrue(heard(p,"hall_static")==0&&crt(p,b[0]).getValue(HouseReadPropBlock.LIFTED)==0,"nothing more while they face away");watch(p,b[0]);})
          .thenWaitUntil(()->h.assertTrue(heard(p,"hall_static")==1,"turned to face it, static"))
          .thenExecute(()->{var s=crt(p,b[0]);h.assertTrue(s.getValue(HouseReadPropBlock.LIFTED)==3&&!s.getValue(HouseReadPropBlock.TURNED),"the screen is snow: "+s);turned[0]=HouseReadTests.visit(p,FD).getInt("TvTurnedAt");p.setYRot(180);p.setXRot(0);})
          .thenWaitUntil(()->h.assertTrue(age(p)>=turned[0]+HouseReadHallDoors.T_PICTURE+1,"the picture"))
          .thenExecute(()->h.assertTrue(crt(p,b[0]).getValue(HouseReadPropBlock.TURNED),"then a picture of this hall, from behind"))
          .thenWaitUntil(()->h.assertTrue(age(p)>=turned[0]+HouseReadHallDoors.T_STATIC+1,"back to static"))
          .thenExecute(()->{var s=crt(p,b[0]);h.assertTrue(s.getValue(HouseReadPropBlock.LIFTED)==3&&!s.getValue(HouseReadPropBlock.TURNED),"then snow again: "+s);})
          .thenWaitUntil(()->h.assertTrue(slam.size()==1,"the door slams"))
          .thenExecute(()->{h.assertTrue(slam.get(0)-turned[0]==HouseReadHallDoors.T_SLAM,"on time: "+slam+" "+turned[0]);h.assertTrue(!open(p,b[0]),"shut");})
          .thenSucceed();
    }

    /** What a reader has been told on the action bar, and how often a lock has been heard, since they were last asked. */
    private static List<String> refused(ServerPlayer p){
        var out=new ArrayList<String>();
        for(var x:sent(p)){if(x instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket c&&c.overlay())out.add(c.content().getString());
            if(x instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket c&&c.getSound().value()==net.minecraft.sounds.SoundEvents.CHEST_LOCKED)out.add("(a lock)");}
        return out;
    }
    /**
     * 0.4.826: a hand on an apartment's door while it stands open says nothing. It said the door would not open, over whatever its owner
     * was saying from it. Shut again, it is locked as the others are.
     */
    @GameTest(template="empty",batch="further_down_open_hand",timeoutTicks=4000)
    public static void aHandOnADoorThatStandsOpenSaysNothing(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_open_hand");BlockPos[] b={null};var creak=track(h,p,"hall_creak");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],new BlockPos(0,0,-23));})
          .thenWaitUntil(()->h.assertTrue(creak.size()==1&&open(p,b[0]),"past the middle, the television's door creaks open behind them"))
          .thenExecute(()->{standAt(p,b[0],TV.foot());refused(p);HouseReadTests.click(p,b[0].offset(TV.door));var said=refused(p);
              h.assertTrue(said.isEmpty()&&open(p,b[0]),"a hand on the television's door as it stands open: "+said);
              standAt(p,b[0],WOMAN.foot());h.assertTrue(knock(p,WOMAN),"the reader knocks on the old woman's door");})
          .thenWaitUntil(()->h.assertTrue(heard(p,"hall_woman_line")==1&&open(p,b[0],WOMAN),"she opens it and speaks"))
          .thenExecute(()->{refused(p);HouseReadTests.click(p,b[0].offset(WOMAN.door));var said=refused(p);h.assertTrue(said.isEmpty(),"a hand on her door as she stands in it: "+said);})
          .thenWaitUntil(()->h.assertTrue(!open(p,b[0],WOMAN),"she shuts it"))
          .thenExecute(()->{refused(p);HouseReadTests.click(p,b[0].offset(WOMAN.door));var said=refused(p);h.assertTrue(said.equals(List.of("The door won't open. Somebody down the hall is expecting you.","(a lock)")),"shut again, it is locked: "+said);})
          .thenSucceed();
    }
    @AfterBatch(batch="further_down_open_hand") public static void openHandDone(ServerLevel ignored){HouseReadTests.close();}

    @GameTest(template="empty",batch="further_down_tv_doorway",timeoutTicks=4000)
    public static void theTelevisionDoorWaitsForTheDoorwayToClear(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_tv_doorway");BlockPos[] b={null};var creak=track(h,p,"hall_creak");var slam=track(h,p,"hall_tv_slam");int[] turned={-1};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],new BlockPos(0,0,-23));})
          .thenWaitUntil(()->h.assertTrue(creak.size()==1,"it creaks open"))
          .thenExecute(()->{standAt(p,b[0],TV.door);faceScreen(p,b[0]);})
          .thenWaitUntil(()->h.assertTrue(HouseReadTests.visit(p,FD).contains("TvTurnedAt"),"they look in from its doorway"))
          .thenExecute(()->turned[0]=HouseReadTests.visit(p,FD).getInt("TvTurnedAt"))
          .thenWaitUntil(()->h.assertTrue(age(p)>=turned[0]+HouseReadHallDoors.T_SLAM+20,"past the slam's time"))
          .thenExecute(()->{h.assertTrue(slam.isEmpty()&&open(p,b[0]),"nobody is shut in a door: no slam while they stand in it");standAt(p,b[0],new BlockPos(0,0,-23));})
          .thenWaitUntil(()->h.assertTrue(slam.size()==1,"stepped out, the slam"))
          .thenExecute(()->h.assertTrue(!open(p,b[0]),"shut"))
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_tv_after",timeoutTicks=4000)
    public static void afterTheSlamTheStaticGoesOnAndAnswersNothing(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_tv_after");BlockPos[] b={null};var creak=track(h,p,"hall_creak");var slam=track(h,p,"hall_tv_slam");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],new BlockPos(0,0,-23));})
          .thenWaitUntil(()->h.assertTrue(creak.size()==1,"it creaks open")).thenExecute(()->watch(p,b[0]))
          .thenWaitUntil(()->h.assertTrue(heard(p,"hall_static")==1,"static")).thenExecute(()->{p.setYRot(180);p.setXRot(0);visit(p,v->v.putInt("TvTurnedAt",v.getInt("Age")-200));})
          .thenWaitUntil(()->h.assertTrue(slam.size()==1,"the slam"))
          .thenExecute(()->{var visit=HouseReadTests.visit(p,FD);h.assertTrue(HouseReadHallDoors.through(visit,TV)==DoorSounds.Carry.TELEVISION,"the static goes on through the door");
              var under=at(p,b[0],TV.foot());h.assertTrue(is(under,HouseReadPropBlock.Part.UNDER_BLUE)&&!under.getValue(HouseReadPropBlock.TURNED),"its blue lit under the door: "+under);
              standAt(p,b[0],TV.foot());})
          .thenIdle(5).thenExecute(()->h.assertTrue(knock(p,TV),"the reader knocks on it"))
          .thenIdle(40).thenExecute(()->{h.assertTrue(heard(p,"hall_tv_off")==0,"nothing answers");h.assertTrue(HouseReadHallDoors.through(HouseReadTests.visit(p,FD),TV)==DoorSounds.Carry.TELEVISION,"and the static stays on");
              standAt(p,b[0],new BlockPos(0,0,-23));})
          .thenIdle(40).thenExecute(()->h.assertTrue(creak.size()==1&&!open(p,b[0]),"it never opens again"))
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_tv_room",timeoutTicks=4000)
    public static void theTelevisionRoomIsBehindItsDoor(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_tv_room");BlockPos[] b={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);
            var s=crt(p,b[0]);h.assertTrue(is(s,HouseReadPropBlock.Part.CRT)&&s.getValue(HorizontalDirectionalBlock.FACING)==Direction.WEST,"a television across the room, facing the door: "+s);
            h.assertTrue(s.getValue(HouseReadPropBlock.LIFTED)==0&&s.getValue(HouseReadPropBlock.TURNED),"off");
            h.assertTrue(is(at(p,b[0],HouseReadHall.TV_DOORWAY),HouseReadPropBlock.Part.THRESHOLD)&&is(at(p,b[0],HouseReadHall.TV_DOORWAY.above()),HouseReadPropBlock.Part.THRESHOLD),"nobody gets past its doorway");
            for(int x=4;x<=6;x++)for(int y=0;y<=2;y++)for(int z=-20;z<=-18;z++){var c=new BlockPos(x,y,z);if(c.equals(HouseReadHall.TV_AT)||c.equals(HouseReadHall.TV_DOORWAY)||c.equals(HouseReadHall.TV_DOORWAY.above()))continue;h.assertTrue(at(p,b[0],c).isAir(),"a small room: "+c);}
            h.assertTrue(at(p,b[0],new BlockPos(7,1,-19)).is(HouseReadRegistry.PANELS.get())&&at(p,b[0],new BlockPos(5,-1,-19)).is(HouseReadRegistry.CARPET.get()),"walled and floored");
        }).thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ 0.4.783: the hall darkens
    static BlockPos lamp(HouseReadHall.Flat flat){return flat.foot().above(3);}
    static BlockPos peep(HouseReadHall.Flat flat){return flat.foot().above();}

    @GameTest(template="empty",batch="further_down_lamp",timeoutTicks=4000)
    public static void theLampOverAKnockedDoorGoesOutBehindTheReader(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_lamp");BlockPos[] b={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],MUSIC.foot());})
          .thenIdle(5).thenExecute(()->h.assertTrue(knock(p,MUSIC),"the reader knocks on the music's door"))
          .thenIdle(10).thenExecute(()->{h.assertTrue(!turned(p,b[0],lamp(MUSIC)),"its lamp is lit while they stand at it");standAt(p,b[0],new BlockPos(0,0,-10));})
          .thenIdle(5).thenExecute(()->{h.assertTrue(turned(p,b[0],lamp(MUSIC)),"walked on, the lamp over it goes out behind them");
              h.assertTrue(!turned(p,b[0],lamp(DOG))&&!turned(p,b[0],lamp(KID)),"the lamps over doors they did not knock on stay lit");})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_far",timeoutTicks=4000)
    public static void byTheFarEndEveryPeepholeBehindIsBlack(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_far");BlockPos[] b={null};var silent=new BlockState[1];
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);silent[0]=at(p,b[0],HouseReadHall.EXIT.south().above());standAt(p,b[0],new BlockPos(0,0,-30));})
          .thenIdle(5).thenExecute(()->{for(var flat:List.of(KID,MUSIC,DOG,WATER,WOMAN))h.assertTrue(!turned(p,b[0],peep(flat)),"short of the far end, the peepholes behind are lit: "+flat);standAt(p,b[0],new BlockPos(0,0,-34));})
          .thenIdle(5).thenExecute(()->{for(var flat:HouseReadHall.Flat.values()){var s=at(p,b[0],peep(flat));
                  h.assertTrue(flat==TV&&s.isAir()&&open(p,b[0])||turned(p,b[0],peep(flat)),"by the far end, every peephole behind is black: "+flat+" "+s);}
              h.assertTrue(at(p,b[0],HouseReadHall.EXIT.south().above())==silent[0],"the silent door's is not changed by it");})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_dark",timeoutTicks=4000)
    public static void whatHasGoneDarkStaysDark(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_dark");BlockPos[] b={null};var creak=track(h,p,"hall_creak");var slam=track(h,p,"hall_tv_slam");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],MUSIC.foot());})
          .thenIdle(5).thenExecute(()->{h.assertTrue(knock(p,MUSIC),"the reader knocks on the music's door");standAt(p,b[0],new BlockPos(0,0,-23));})
          .thenWaitUntil(()->h.assertTrue(creak.size()==1,"the television door opens behind them")).thenExecute(()->watch(p,b[0]))
          .thenWaitUntil(()->h.assertTrue(heard(p,"hall_static")==1,"they turn to it")).thenExecute(()->{p.setYRot(180);p.setXRot(0);visit(p,v->v.putInt("TvTurnedAt",v.getInt("Age")-200));})
          .thenWaitUntil(()->h.assertTrue(slam.size()==1,"and it slams")).thenExecute(()->standAt(p,b[0],new BlockPos(0,0,-35)))
          .thenIdle(5).thenExecute(()->{h.assertTrue(turned(p,b[0],lamp(MUSIC)),"the music's lamp is out");for(var flat:HouseReadHall.Flat.values())h.assertTrue(turned(p,b[0],peep(flat)),"every peephole is black: "+flat);
              standAt(p,b[0],new BlockPos(0,0,-2));})
          .thenIdle(40).thenExecute(()->{h.assertTrue(turned(p,b[0],lamp(MUSIC)),"walking back up the hall, the lamp stays out");
              for(var flat:HouseReadHall.Flat.values())h.assertTrue(turned(p,b[0],peep(flat)),"and the peepholes stay black: "+flat);
              h.assertTrue(!open(p,b[0])&&creak.size()==1,"the television door stays shut");})
          .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ 0.4.783: the silent door's ending
    static final BlockPos SILENT_PEEP=HouseReadHall.EXIT.south().above();

    @GameTest(template="empty",batch="further_down_lit",timeoutTicks=4000)
    public static void theSilentDoorsPeepholeLightsWhenItAnswers(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_lit");BlockPos[] b={null};var lit=track(h,p,"hall_silent_lit");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],HouseReadHall.EXIT.south());})
          .thenIdle(5).thenExecute(()->{h.assertTrue(turned(p,b[0],SILENT_PEEP),"its peephole starts dark");h.assertTrue(DoorSounds.knock(p,LabyrinthData.get(p.server),door(p,"on")),"the reader knocks on the silent door");})
          .thenWaitUntil(()->h.assertTrue(heard(p,"hall_silent_reply")==1,"two slow knocks come back"))
          .thenExecute(()->{h.assertTrue(!turned(p,b[0],SILENT_PEEP),"and its peephole lights, where every other went dark");h.assertTrue(lit.size()==1,"once");})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_hands",timeoutTicks=4000)
    public static void throughTheSilentDoorItSlamsAndManyHandsKnock(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_hands");BlockPos[] b={null};var slam=track(h,p,"hall_silent_slam");var hands=track(h,p,"hall_many_hands");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->enter(f,p,b))
          .thenExecute(()->{visit(p,v->v.putBoolean("Unlatched",true));var exit=b[0].offset(HouseReadHall.EXIT);var s=hall(p).getBlockState(exit);((DoorBlock)s.getBlock()).setOpen(null,hall(p),s,exit,true);
              standAt(p,b[0],HouseReadHall.EXIT.south());})
          .thenIdle(10).thenExecute(()->{h.assertTrue(slam.isEmpty()&&HouseReadSites.inside(p)==FD,"on the hall side of the open door, nothing yet");standAt(p,b[0],new BlockPos(0,0,HouseReadHall.END-2));})
          .thenWaitUntil(()->h.assertTrue(slam.size()==1,"stepping through, the door slams behind them"))
          .thenExecute(()->{h.assertTrue(!hall(p).getBlockState(b[0].offset(HouseReadHall.EXIT)).getValue(DoorBlock.OPEN),"it is shut");h.assertTrue(visit(p).contains("ThroughAt"),"and the step through is kept");})
          .thenWaitUntil(()->h.assertTrue(hands.size()==1,"then many hands knock on it"))
          .thenExecute(()->{h.assertTrue(hands.get(0)-slam.get(0)==HouseReadHall.HANDS,"a moment after the slam: "+(hands.get(0)-slam.get(0)));
              h.assertTrue(heardAt(p,"hall_many_hands",b[0].offset(HouseReadHall.EXIT.south()))==1,"from the hall's side of the door");
              h.assertTrue(HouseReadSites.inside(p)==FD&&!HouseReadStory.closing(p),"the reader still in the hall's copy, hearing it");})
          .thenIdle(HouseReadHall.OUT-HouseReadHall.HANDS-15).thenExecute(()->h.assertTrue(HouseReadSites.inside(p)==FD&&!HouseReadStory.closing(p),"for a while"))
          .thenWaitUntil(()->h.assertTrue(HouseReadStory.closing(p),"then the closing line on black"))
          .thenExecute(()->{var shown=HouseReadStory.last(p.getUUID());h.assertTrue(shown!=null&&shown.text().equals(HouseReadStory.closing(FD)),"its own closing line: "+(shown==null?null:shown.text()));})
          .thenSucceed();
    }
    static CompoundTag visit(ServerPlayer p){return HouseReadTests.visit(p,FD);}

    // ------------------------------------------------------------------------------------------------ 0.4.783: the review's fixes
    @GameTest(template="empty",batch="further_down_old_hall",timeoutTicks=4000)
    public static void aHallBuiltBeforeItsTwoRoomsGetsThem(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_old");BlockPos[] b={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);
              // As 0.4.782 left a hall: nothing behind its east wall.
              var l=hall(p);for(var at:BlockPos.betweenClosed(b[0].offset(4,-1,-34),b[0].offset(10,3,-17)))l.setBlock(at,Blocks.AIR.defaultBlockState(),2);
              visit(p,v->v.remove("Rooms783"));standAt(p,b[0],new BlockPos(0,0,-5));})
          .thenIdle(5).thenExecute(()->{
              h.assertTrue(is(at(p,b[0],HouseReadHall.HOARD_DOORWAY),HouseReadPropBlock.Part.THRESHOLD)&&is(at(p,b[0],HouseReadHall.TV_DOORWAY),HouseReadPropBlock.Part.THRESHOLD),"a hall from before gets both rooms behind its doors, with their thresholds");
              h.assertTrue(is(crt(p,b[0]),HouseReadPropBlock.Part.CRT)&&!at(p,b[0],new BlockPos(5,-1,-19)).isAir()&&!at(p,b[0],new BlockPos(5,-1,-31)).isAir(),"the set and both floors");
              h.assertTrue(HouseReadSites.LAYOUT>=783,"and a hall built ahead under 782 and never entered is built again");})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_leaf",timeoutTicks=4000)
    public static void aReaderAgainstTheOpenLeafIsNotShutIn(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_leaf");BlockPos[] b={null};var creak=track(h,p,"hall_creak");var slam=track(h,p,"hall_tv_slam");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],new BlockPos(0,0,-23));})
          .thenWaitUntil(()->h.assertTrue(creak.size()==1,"it creaks open")).thenExecute(()->watch(p,b[0]))
          .thenWaitUntil(()->h.assertTrue(heard(p,"hall_static")==1,"static"))
          .thenExecute(()->{HouseReadTests.stand(p,hall(p),b[0],2.85,0,TV.door.getZ()+.5);visit(p,v->v.putInt("TvTurnedAt",v.getInt("Age")-200));})
          .thenIdle(30).thenExecute(()->{h.assertTrue(slam.isEmpty()&&open(p,b[0]),"their feet in the hall but their body over the door's sill: no slam");standAt(p,b[0],new BlockPos(0,0,-23));})
          .thenWaitUntil(()->h.assertTrue(slam.size()==1,"clear of it, the slam"))
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_seen",timeoutTicks=4000)
    public static void theSetTurnsOnOnlyWhereItCanBeSeen(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_seen");BlockPos[] b={null};var creak=track(h,p,"hall_creak");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],new BlockPos(0,0,-23));})
          .thenWaitUntil(()->h.assertTrue(creak.size()==1,"it creaks open")).thenExecute(()->{standAt(p,b[0],new BlockPos(0,0,-25));faceScreen(p,b[0]);})
          .thenIdle(30).thenExecute(()->{h.assertTrue(heard(p,"hall_static")==0&&crt(p,b[0]).getValue(HouseReadPropBlock.TURNED),"looking its way from down the hall, where the walls hide it: nothing");watch(p,b[0]);})
          .thenWaitUntil(()->h.assertTrue(heard(p,"hall_static")==1,"where it can be seen through the doorway, static"))
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_short",timeoutTicks=4000)
    public static void sheStopsShortOfAReaderInHerDoorway(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_short");BlockPos[] b={null};int[] knocked={-1};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],WOMAN.foot());})
          .thenIdle(5).thenExecute(()->{h.assertTrue(knock(p,WOMAN),"the reader knocks on her door");knocked[0]=age(p);standAt(p,b[0],WOMAN.door);p.setYRot(-90);})
          .thenWaitUntil(()->h.assertTrue(age(p)>=knocked[0]+HouseReadHallDoors.W_LEAN+HouseReadHallDoors.LEAN_TICKS+2,"she leans out"))
          .thenExecute(()->{var her=women(p,b[0]);h.assertTrue(her.size()==1,"she is there: "+her.size());
              var eyes=p.getEyePosition();double apart=Math.hypot(her.get(0).getX()-eyes.x,her.get(0).getZ()-eyes.z);
              h.assertTrue(apart>=HouseReadHallDoors.LEAN_SHORT-.1,"a reader standing in her doorway: she stops short of them, not inside them: "+apart);})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_through_her",timeoutTicks=4000)
    public static void steppingThroughWhileSheStandsThereLeavesNobody(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_through_her");BlockPos[] b={null};var opened=track(h,p,"hall_woman_open");var slam=track(h,p,"hall_silent_slam");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],WOMAN.foot());})
          .thenIdle(5).thenExecute(()->h.assertTrue(knock(p,WOMAN),"the reader knocks on her door"))
          .thenWaitUntil(()->h.assertTrue(opened.size()==1,"she opens it"))
          .thenExecute(()->{visit(p,v->v.putBoolean("Unlatched",true));var exit=b[0].offset(HouseReadHall.EXIT);var s=hall(p).getBlockState(exit);((DoorBlock)s.getBlock()).setOpen(null,hall(p),s,exit,true);
              standAt(p,b[0],new BlockPos(0,0,HouseReadHall.END-2));})
          .thenWaitUntil(()->h.assertTrue(slam.size()==1,"through the silent door before her slam"))
          .thenExecute(()->{h.assertTrue(women(p,b[0]).isEmpty(),"she is not left standing in the hall");h.assertTrue(!open(p,b[0],WOMAN),"and her door is shut");})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_on_hand",timeoutTicks=4000)
    public static void aHandOnTheOpenSilentDoorDoesNotEndTheHall(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_on_hand");BlockPos[] b={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->enter(f,p,b))
          .thenExecute(()->{visit(p,v->v.putBoolean("Unlatched",true));var exit=b[0].offset(HouseReadHall.EXIT);var s=hall(p).getBlockState(exit);((DoorBlock)s.getBlock()).setOpen(null,hall(p),s,exit,true);
              standAt(p,b[0],HouseReadHall.EXIT.south());})
          .thenIdle(5).thenExecute(()->h.assertTrue(HouseReadSites.door(p,door(p,"on")),"a hand on the open silent door"))
          .thenIdle(10).thenExecute(()->h.assertTrue(HouseReadSites.inside(p)==FD&&!HouseReadStory.closing(p),"does not end the hall: the step through does"))
          .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ 0.4.784: the tag's name
    /** What the reader was sent for the collar tag: each message's name from this world, in order. */
    static List<String> tags(List<net.minecraft.network.protocol.Packet<?>> packets){var out=new ArrayList<String>();
        for(var x:packets)if(x instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket c&&c.payload() instanceof io.github.knaitoe.theoldesthouse.network.HouseTagPayload t)out.add(t.here());return out;}
    static boolean saidTag(List<net.minecraft.network.protocol.Packet<?>> packets){
        for(var x:packets)if(x instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket c&&c.content().getString().startsWith("A collar tag"))return true;return false;}
    static void tagOut(ServerPlayer p,BlockPos b){hall(p).setBlock(b.offset(in(DOG)),HouseReadRooms.part(HouseReadPropBlock.Part.COLLAR_TAG).setValue(HorizontalDirectionalBlock.FACING,DOG.facing().getOpposite()),2);}

    @GameTest(template="empty",batch="further_down_tag_pet",timeoutTicks=4000)
    public static void theTagCarriesAPetFromThisWorld(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_tag_pet");BlockPos[] b={null};var wolf=new net.minecraft.world.entity.animal.Wolf[1];
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);
              var w=net.minecraft.world.entity.EntityType.WOLF.create(h.getLevel());w.tame(p);w.setCustomName(net.minecraft.network.chat.Component.literal("Rex"));
              w.moveTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,2,1))));h.getLevel().addFreshEntity(w);wolf[0]=w;
              tagOut(p,b[0]);standAt(p,b[0],DOG.foot());})
          .thenIdle(5).thenExecute(()->{sent(p);HouseReadTests.click(p,b[0].offset(in(DOG)));var got=sent(p);
              h.assertTrue(tags(got).equals(List.of("Rex")),"a hand on the tag sends the reader their own named pet in this world: "+tags(got));
              h.assertTrue(!saidTag(got),"and no line from the server: the reader's own computer puts it together");
              wolf[0].discard();})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_tag_blank",timeoutTicks=4000)
    public static void theTagIsBlankWithNoPetAnywhere(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_tag_blank");BlockPos[] b={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);tagOut(p,b[0]);standAt(p,b[0],DOG.foot());})
          .thenIdle(5).thenExecute(()->{sent(p);HouseReadTests.click(p,b[0].offset(in(DOG)));var got=sent(p);
              h.assertTrue(tags(got).equals(List.of("")),"no pet of theirs in this world: an empty name: "+tags(got));
              h.assertTrue(HouseReadHall.tagLine(null,"").equals("A collar tag. The name has been scratched off."),"which, with nothing on their computer, is the blank tag");})
          .thenSucceed();
    }

    /** The final review of part 3: Hillary, the House's own dog, is tamed by the reader but named by the House; she is not one of their pets. */
    @GameTest(template="empty",batch="further_down_tag_hillary",timeoutTicks=4000)
    public static void theTagNeverSaysTheHousesOwnDog(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_tag_hillary");BlockPos[] b={null};var wolf=new net.minecraft.world.entity.animal.Wolf[1];
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);
              var w=net.minecraft.world.entity.EntityType.WOLF.create(h.getLevel());w.tame(p);w.setCustomName(net.minecraft.network.chat.Component.literal(io.github.knaitoe.theoldesthouse.opening.Hillary.NAME));
              w.setData(io.github.knaitoe.theoldesthouse.opening.OpeningRegistry.HILLARY,new io.github.knaitoe.theoldesthouse.opening.HillaryTag(p.getUUID(),p.blockPosition(),true));
              w.moveTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,2,1))));h.getLevel().addFreshEntity(w);wolf[0]=w;
              tagOut(p,b[0]);standAt(p,b[0],DOG.foot());})
          .thenIdle(5).thenExecute(()->{sent(p);HouseReadTests.click(p,b[0].offset(in(DOG)));var got=sent(p);
              h.assertTrue(tags(got).equals(List.of("")),"Hillary is the House's dog, not one of the reader's pets: "+tags(got));
              wolf[0].discard();})
          .thenSucceed();
    }

    static final String CRYING="Behind the door, she is crying.";
    /** How many times this reader has been shown a line on the action bar since the counter was made, watched tick by tick. */
    static int[] count(GameTestHelper h,ServerPlayer p,BlockPos[] b,String line,List<BlockPos> shifted){int[] n={0};h.onEachTick(()->{if(b[0]==null)return;for(var x:sent(p)){
            if(x instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket chat&&chat.overlay()&&chat.content().getString().equals(line))n[0]++;
            if(x instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket custom&&custom.payload() instanceof io.github.knaitoe.theoldesthouse.network.HouseDoorShiftPayload shift)shifted.add(shift.door());}});return n;}

    @GameTest(template="empty",batch="further_down_crying",timeoutTicks=4000)
    public static void everyKnockAfterTheSlamFindsHerCrying(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_crying");BlockPos[] b={null};var shifted=new ArrayList<BlockPos>();var cried=count(h,p,b,CRYING,shifted);
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],WOMAN.foot());visit(p,v->v.putInt("WomanKnockedAt",v.getInt("Age")-200));})
          .thenWaitUntil(()->h.assertTrue(HouseReadTests.visit(p,FD).getBoolean("WomanSlammed"),"she has slammed the door"))
          .thenIdle(8).thenExecute(()->{h.assertTrue(cried[0]==0,"nothing until the reader knocks again");h.assertTrue(knock(p,WOMAN),"the reader knocks again");})
          .thenIdle(2).thenExecute(()->{
              h.assertTrue(cried[0]==1,"she is crying: "+cried[0]);
              h.assertTrue(is(at(p,b[0],WOMAN.foot()),HouseReadPropBlock.Part.UNDER_SHADOW),"the light under the door broken by her shape against it");
              h.assertTrue(shifted.contains(b[0].offset(WOMAN.door)),"the door shifts in its frame: "+shifted);
              var v=HouseReadTests.visit(p,FD);h.assertTrue(v.getBoolean("CryingShown")&&!v.getBoolean("KnockedCrying"),"finding out does not count");
              h.assertTrue(!HouseReadStory.closing(p.server,p.getUUID(),FD).endsWith(HouseReadStory.STILL_CRYING),"so the closing is as before");})
          .thenIdle(8).thenExecute(()->h.assertTrue(knock(p,WOMAN),"and again"))
          .thenIdle(2).thenExecute(()->{
              h.assertTrue(cried[0]==2&&shifted.size()==2,"she is still crying: "+cried[0]+" "+shifted.size());
              h.assertTrue(HouseReadTests.visit(p,FD).getBoolean("KnockedCrying"),"this knock counts");
              h.assertTrue(HouseReadStory.closing(p.server,p.getUUID(),FD).endsWith("Back down the hall, the old woman was still crying."),"the closing carries the added line: "+HouseReadStory.closing(p.server,p.getUUID(),FD));
              h.assertTrue(!open(p,b[0],WOMAN)&&women(p,b[0]).isEmpty(),"her door does not open again");})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="further_down_woman_busy",timeoutTicks=4000)
    public static void knocksWhileSheIsAnsweringStartNothing(GameTestHelper h){
        var f=HouseReadTests.fixture(h);var p=HouseReadTests.player(h,f,"hall_woman_busy");BlockPos[] b={null};int[] knocked={-1};var shifted=new ArrayList<BlockPos>();var cried=count(h,p,b,CRYING,shifted);var slam=track(h,p,"hall_slam");
        h.startSequence().thenWaitUntil(()->h.assertTrue(HouseReadTests.ready(p,FD),"the hall finishes building")).thenExecute(()->{enter(f,p,b);standAt(p,b[0],WOMAN.foot());})
          .thenIdle(5).thenExecute(()->{h.assertTrue(knock(p,WOMAN),"the reader knocks");knocked[0]=age(p);})
          .thenIdle(8).thenExecute(()->h.assertTrue(knock(p,WOMAN),"and again before she comes"))
          .thenIdle(14).thenExecute(()->h.assertTrue(knock(p,WOMAN),"and once more"))
          .thenWaitUntil(()->h.assertTrue(slam.size()==1,"the slam"))
          .thenExecute(()->{h.assertTrue(slam.get(0)-knocked[0]==HouseReadHallDoors.W_SLAM,"on the first knock's time: "+slam);h.assertTrue(cried[0]==0&&shifted.isEmpty(),"and no crying yet");})
          .thenSucceed();
    }
}
