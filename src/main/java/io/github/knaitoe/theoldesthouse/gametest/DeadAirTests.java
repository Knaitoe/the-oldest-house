package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.206, the Dead Air Broadcast, played on the set with real readers on it: the printouts and the dial at static; dead air,
 * the crawl under the tall one's arms, the tube from the chest and the receiver; the tall one's touch; the three dishes and the
 * shack; the walls down and the teleprompter; and the booth, the centre monitor and the script.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class DeadAirTests {
    private DeadAirTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.DEAD_AIR;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);DeadAirGame.clearAll();return active;}
    private static void close(){if(active!=null){active.close();active=null;}DeadAirGame.clearAll();}
    private static net.minecraft.nbt.CompoundTag set(LiteraryTests.Fixture f){return DeadAirGame.set(f.in.getServer());}
    private static int count(ServerPlayer p,Item item){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item))n+=inv.getItem(i).getCount();return n;}
    private static void hold(ServerPlayer p,Item item){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item)){var s=inv.getItem(i).copy();inv.setItem(i,ItemStack.EMPTY);p.setItemInHand(InteractionHand.MAIN_HAND,s);return;}}
    private static void hold(LiteraryTests.Fixture f){f.chunks.hold(f.out,new AABB(f.base(P)).inflate(30,30,40).move(0,0,-35));}
    private static void visit(LiteraryTests.Fixture f,ServerPlayer p,int done,boolean fitted){var own=f.own(p,P);own.putInt("Visit",done);own.putInt("Beat",done);own.putBoolean("Fitted206",fitted);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);f.arrive(p,P);}
    private static void basement(LiteraryTests.Fixture f,ServerPlayer p){f.at(p,P,.5,0,-4.5);}

    @GameTest(template="empty",batch="dead_air_printouts",timeoutTicks=400)
    public static void thePrintoutsRememberAShowAndTheDialStartsAtStatic(GameTestHelper h){
        var f=fixture(h);var p=f.player("dead_air_printouts",P);var l=f.out;var b=f.base(P);
        h.assertTrue(LiteraryRooms.isLiterary(P)&&LiteraryRooms.outside(P)&&P.kind()==LabyrinthPlace.Kind.MULTI_VISIT&&WitnessAccount.Story.of(P.id())==WitnessAccount.Story.DEAD_AIR&&WitnessAccount.Story.DEAD_AIR.kind.equals("understanding"),"an outdoor literary understanding source over four visits");
        h.assertTrue(LiteraryRooms.source(P).equals(DeadAirSet.PRINTOUTS)&&LiteraryRooms.ending(P).equals(DeadAirSet.MONITOR),"the printouts are the source and the centre monitor the account");
        h.assertTrue(DeadAirBlock.is(l.getBlockState(b.offset(DeadAirSet.RECEIVER)),DeadAirBlock.Kind.RECEIVER)&&DeadAirBlock.is(l.getBlockState(b.offset(DeadAirSet.PERCY)),DeadAirBlock.Kind.PERCY)&&DeadAirBlock.is(l.getBlockState(b.offset(DeadAirSet.CRT)),DeadAirBlock.Kind.CRT),"the receiver, Percy and the Zenith are in the basement");
        var t=set(f);h.assertTrue(t.getBoolean("Run")&&t.getInt("RunVisit")==1&&t.getInt("Channel")==DeadAirGame.STATIC&&l.getBlockState(b.offset(DeadAirSet.BULKHEAD)).getValue(DeadAirBlock.STAGE)==0,"the set starts on static, the bulkhead locked");
        f.source(p,P);h.assertTrue(f.own(p,P).getBoolean("Read_Source"),"the printouts are read");
        f.click(p,P,DeadAirSet.PERCY);h.assertTrue(count(p,net.minecraft.world.item.Items.WRITTEN_BOOK)>=1||f.own(p,P).getBoolean("Printout206_1"),"Percy has a printout in his lap");
        h.succeed();
    }
    @AfterBatch(batch="dead_air_printouts") public static void printoutsDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="dead_air_tube",timeoutTicks=2400)
    public static void deadAirStopsTheTallOneAndTheReaderCrawlsUnderItsArmsForTheTube(GameTestHelper h){
        var f=fixture(h);var p=f.player("dead_air_tube",P);var b=f.base(P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the set is resident"))
            .thenExecute(()->{f.click(p,P,DeadAirSet.RECEIVER);var t=set(f);
                h.assertTrue(t.getInt("Channel")==DeadAirGame.STAGE&&f.out.getBlockState(b.offset(DeadAirSet.BULKHEAD)).getValue(DeadAirBlock.STAGE)==1,"tuned to the stage, the bulkhead opens");
                h.assertTrue(f.out.getBlockState(b.offset(-3,1,-20)).is(DeadAirRegistry.material("velvet"))&&DeadAirBlock.is(f.out.getBlockState(b.offset(DeadAirSet.POST)),DeadAirBlock.Kind.SKIN),"the hallway is a theatre's corridor, and the tall one stands in it");
                f.click(p,P,DeadAirSet.LEVER);t=set(f);
                h.assertTrue(t.getInt("Dead")>0&&f.out.getBlockState(b.offset(DeadAirSet.POST)).getValue(DeadAirBlock.STAGE)>=3&&f.out.getBlockState(b.offset(1,1,DeadAirSet.POST.getZ())).getValue(DeadAirBlock.STAGE)==1,"the wall-breaker kills the air: it stops with a body, its arms solid across the hall");
                f.at(p,P,1.5,0,DeadAirSet.POST.getZ()+.5);p.setShiftKeyDown(true);
                h.assertTrue(DeadAirGame.crawling(p,b)&&f.own(p,P).getBoolean("Crawled206"),"beside it, on hands and knees, the reader goes under its arms");p.setShiftKeyDown(false);
                f.click(p,P,DeadAirSet.CHEST);h.assertTrue(count(p,DeadAirRegistry.TUBE.get())==1,"the chest at the stage's end has the brass tube");
                basement(f,p);hold(p,DeadAirRegistry.TUBE.get());f.click(p,P,DeadAirSet.RECEIVER);
                h.assertTrue(f.own(p,P).getBoolean("Fitted206")&&f.own(p,P).getInt("Beat")==1&&count(p,DeadAirRegistry.TUBE.get())==0,"fitted to the receiver, the tube finishes the first visit");
                basement(f,p);})
            .thenWaitUntil(()->h.assertTrue(set(f).getInt("Dead")==0&&f.out.getBlockState(b.offset(DeadAirSet.POST)).getValue(DeadAirBlock.STAGE)<3,"after eight seconds the feedback brings the picture back and the tall one loose"))
            .thenSucceed();
    }
    @AfterBatch(batch="dead_air_tube") public static void tubeDone(ServerLevel l){close();}

    /** 0.4.826: the chest gave its one tube once, and a reader who lost it before it was fitted could not go on. */
    @GameTest(template="empty",batch="dead_air_lost0826",timeoutTicks=400)
    public static void aLostTubeIsInTheChestAgain(GameTestHelper h){
        var f=fixture(h);var p=f.player("dead_air_lost",P);hold(f);
        f.click(p,P,DeadAirSet.CHEST);h.assertTrue(count(p,DeadAirRegistry.TUBE.get())==1,"the chest has the tube");
        f.click(p,P,DeadAirSet.CHEST);h.assertTrue(count(p,DeadAirRegistry.TUBE.get())==1,"and not another while they have it");
        p.getInventory().clearContent();f.click(p,P,DeadAirSet.CHEST);h.assertTrue(count(p,DeadAirRegistry.TUBE.get())==1,"lost before it was fitted, it is in the chest again");
        hold(p,DeadAirRegistry.TUBE.get());f.click(p,P,DeadAirSet.RECEIVER);h.assertTrue(f.own(p,P).getBoolean("Fitted206")&&count(p,DeadAirRegistry.TUBE.get())==0,"it is fitted");
        f.click(p,P,DeadAirSet.CHEST);h.assertTrue(count(p,DeadAirRegistry.TUBE.get())==0,"and the chest is empty from then on");
        h.succeed();
    }
    @AfterBatch(batch="dead_air_lost0826") public static void lostDone(ServerLevel l){close();}

    /** 0.4.826: the set runs one visit at a time, the first reader's. One who comes in behind them on another visit is told so. */
    @GameTest(template="empty",batch="dead_air_theirs0826",timeoutTicks=400)
    public static void aFriendOnAnotherVisitIsToldWhoseShowItIs(GameTestHelper h){
        var f=fixture(h);var first=f.player("dead_air_first",P);hold(f);var same=f.player("dead_air_same",P);
        h.assertTrue(NativeTestPlayers.messages(first).stream().noneMatch(m->m.contains("their"))&&NativeTestPlayers.messages(same).stream().noneMatch(m->m.contains("their")),"readers on the same visit are told nothing");
        var late=NativeTestPlayers.survival(h,"dead_air_late");f.players.add(late);visit(f,late,1,true);
        h.assertTrue(f.own(late,P).getInt("Visit")==2&&set(f).getInt("RunVisit")==1,"their second visit, in the first reader's first");
        h.assertTrue(NativeTestPlayers.messages(late).stream().anyMatch(m->m.contains("their")),"a reader on another visit is told whose show it is");
        h.succeed();
    }
    @AfterBatch(batch="dead_air_theirs0826") public static void theirsDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="dead_air_touch",timeoutTicks=2400)
    public static void theTallOnesTouchPutsTheReaderOut(GameTestHelper h){
        var f=fixture(h);var p=f.player("dead_air_touch",P);var b=f.base(P);
        h.startSequence().thenExecute(()->hold(f)).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the set is resident"))
            .thenExecute(()->{f.click(p,P,DeadAirSet.RECEIVER);f.at(p,P,.5,0,-16.5);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("Caught206")==1,"walking into the hallway with the air alive, it comes down the hall and touches the reader"))
            .thenExecute(()->{var r=p.position().subtract(b.getX(),b.getY(),b.getZ());h.assertTrue(r.z>-14||!LiteraryVignettes.inside(p,P),"the reader is put out of the hallway");h.assertTrue(f.own(p,P).getInt("Beat")==0,"the visit is still to do");})
            .thenSucceed();
    }
    @AfterBatch(batch="dead_air_touch") public static void touchDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="dead_air_marsh",timeoutTicks=2400)
    public static void onTheMarshTheThreeDishesLockTheMastsAndOpenTheShack(GameTestHelper h){
        var f=fixture(h);var p=f.player("dead_air_marsh",P);var b=f.base(P);
        h.startSequence().thenExecute(()->{hold(f);visit(f,p,1,true);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==2,"the second visit"))
            .thenExecute(()->{f.click(p,P,DeadAirSet.RECEIVER);basement(f,p);f.click(p,P,DeadAirSet.RECEIVER);var t=set(f);
                h.assertTrue(t.getInt("Channel")==DeadAirGame.MARSH&&f.out.getBlockState(b.offset(0,1,DeadAirSet.HALL_END)).isAir(),"with the tube fitted the dial reaches the marsh, and the hallway is a drain open at its end");
                h.assertTrue(t.getInt("Zone")==DeadAirGame.FIELD,"the tall one walks the boardwalks");
                f.click(p,P,DeadAirSet.BREAKERS[0]);h.assertTrue(set(f).getInt("Dead")>0,"a breaker on its pole kills the air");
                for(int i=0;i<3;i++)for(int n=0;n<DeadAirSet.TARGETS[i];n++)f.click(p,P,DeadAirSet.DISHES[i]);
                h.assertTrue(f.own(p,P).getInt("DishMask206")==7,"all three dishes turned to the night man's bearings");
                basement(f,p);})
            .thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Shack")&&f.own(p,P).getInt("Beat")==2,"three cyan locks finish the second visit"))
            .thenExecute(()->{var m=DeadAirSet.MASTS[0];h.assertTrue(f.out.getBlockState(b.offset(m.getX(),DeadAirSet.MAST_TOP+3,m.getZ())).getValue(DeadAirBlock.STAGE)==5,"the masts' bulbs burn cyan");
                h.assertTrue(f.out.getBlockState(b.offset(DeadAirSet.SHACK_DOOR)).getValue(DoorBlock.OPEN),"and the shack's door stands open");})
            .thenSucceed();
    }
    @AfterBatch(batch="dead_air_marsh") public static void marshDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="dead_air_stage",timeoutTicks=2400)
    public static void onTheThirdVisitTheWallsAreDownAndTheTeleprompterHasTheReadersOwnLines(GameTestHelper h){
        var f=fixture(h);var p=f.player("dead_air_stage",P);var b=f.base(P);
        h.startSequence().thenExecute(()->{hold(f);var own=f.own(p,P);own.putBoolean("Tuned4_206",true);own.putBoolean("Crawled206",true);own.putInt("DishMask206",7);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);visit(f,p,2,true);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==3,"the third visit"))
            .thenExecute(()->{h.assertTrue(!f.out.getBlockState(b.offset(7,1,-2)).is(DeadAirRegistry.material("walnut"))&&f.out.getBlockState(b.offset(7,1,-3)).isAir(),"the basement's side walls are down to flats, gaps between");
                for(int x:new int[]{-4,4})for(int z:new int[]{-4,-10})for(int y=5;y<=8;y++)h.assertTrue(f.out.getBlockState(b.offset(x,y,z)).is(net.minecraft.world.level.block.Blocks.CHAIN),"0.4.836: its lamps hang on chains now, not on nothing: "+x+","+y+","+z+" "+f.out.getBlockState(b.offset(x,y,z)));
                h.assertTrue(DeadAirBlock.is(f.out.getBlockState(b.offset(DeadAirSet.TELEPROMPTER)),DeadAirBlock.Kind.TELEPROMPTER),"the teleprompter stands in the studio");
                f.click(p,P,DeadAirSet.TELEPROMPTER);var own=f.own(p,P);basement(f,p);
                h.assertTrue(own.getInt("Beat")==3&&own.getBoolean("Script206"),"reading the teleprompter finishes the third visit");
                var text=DeadAirTexts.scriptText("ACTOR",own);h.assertTrue(text.contains("088.1")&&text.contains("crawls under the arms")&&text.contains("all three dishes"),"the script is what the reader did, as stage directions");})
            .thenSucceed();
    }
    @AfterBatch(batch="dead_air_stage") public static void stageDone(ServerLevel l){close();}

    @GameTest(template="empty",batch="dead_air_booth",timeoutTicks=2400)
    public static void inTheBoothTheCentreMonitorPutsTheReaderOnTheAirAndTheScriptResolvesIt(GameTestHelper h){
        var f=fixture(h);var p=f.player("dead_air_booth",P);var b=f.base(P);
        h.startSequence().thenExecute(()->{hold(f);f.source(p,P);visit(f,p,3,true);})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==4,"the fourth visit"))
            .thenExecute(()->{h.assertTrue(f.out.getBlockState(b.offset(11,6,DeadAirSet.CURTAIN_Z)).getValue(DeadAirBlock.STAGE)==1,"the back curtain stands open");
                h.assertTrue(DeadAirBlock.is(f.out.getBlockState(b.offset(DeadAirSet.HIGHCHAIR)),DeadAirBlock.Kind.HIGHCHAIR),"the highchair faces the monitors");
                h.assertTrue(!f.own(p,P).getBoolean("Ready"),"nothing is done until the centre monitor");
                f.click(p,P,DeadAirSet.MONITOR);var own=f.own(p,P);
                h.assertTrue(own.getBoolean("Ready")&&own.getString("Outcome").equals("on_the_air")&&f.out.getBlockState(b.offset(DeadAirSet.MONITOR)).getValue(DeadAirBlock.STAGE)==1,"the centre monitor clears to Percy's marquee");
                var breaker=p.getInventory().items.stream().filter(s->s.is(DeadAirRegistry.QUIET.get())).findFirst();
                h.assertTrue(breaker.isPresent()&&breaker.get().get(DataComponents.CUSTOM_DATA).copyTag().hasUUID(LiteraryVignettes.OWNER),"the dead-air breaker is the reader's own");
                DeadAirGame.quiet(p,breaker.get());h.assertTrue(DeadAirGame.quiet(p)&&WorkPrint.unseen(p),"thrown, nothing that hunts by sight can find its owner");
                h.assertTrue(!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.DEAD_AIR),"nothing resolves until the script's last page is read");
                f.read(p,P,DeadAirSet.MONITOR);
                h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.DEAD_AIR)&&f.own(p,P).getBoolean("Completed"),"reading the last page resolves the broadcast for this reader");})
            .thenSucceed();
    }
    @AfterBatch(batch="dead_air_booth") public static void boothDone(ServerLevel l){close();}

    // ------------------------------------------------------------------------------------------------ 0.4.854: whoever quits in there and comes back
    private static String told(java.util.List<String> said){return said.isEmpty()?", told nothing":", told "+said;}
    private static final String AGAIN="You are in the basement again";
    private record Spot(String where,int channel,double x,double y,double z){}
    /** Where a body can stand at the edges of what the dial opens: pressed against a wall of it, close behind the bulkhead's wall, and in its doorways. */
    private static final java.util.List<Spot> EDGES=java.util.List.of(new Spot("against the hallway's east wall",DeadAirGame.STAGE,2.69,0,-16.5),new Spot("against that wall of the drain",DeadAirGame.MARSH,2.62,0,-20.5),
        new Spot("right behind the bulkhead's wall",DeadAirGame.STAGE,1.5,0,-14.31),new Spot("in the end room's doorway",DeadAirGame.STAGE,3.4,0,-24),new Spot("in its doorway's corner",DeadAirGame.STAGE,3.2,0,-23.5),
        new Spot("in the drain's mouth",DeadAirGame.MARSH,.5,0,-26.9),new Spot("under the bank",DeadAirGame.MARSH,.5,0,-27.4));
    /** Nothing on the far side opens anything: the hallway was shut before and behind them, or they were set from inside a wall of it onto the shut marsh. */
    @GameTest(template="empty",batch="dead_air_edges0854",timeoutTicks=9000)
    public static void whoeverQuitAtTheHallwaysEdgesOrInItsDoorwaysIsInTheBasementAgain(GameTestHelper h){
        var f=fixture(h);var p=new ServerPlayer[]{f.player("dead_air_edges",P)};var b=f.base(P);var wrong=new java.util.ArrayList<String>();
        // The third visit: nothing walks in the hallway then.
        var seq=h.startSequence().thenExecute(()->{hold(f);visit(f,p[0],2,true);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==3,"the third visit"));
        for(var at:EDGES)seq=seq.thenExecute(()->{
                for(int i=0;i<at.channel;i++){f.click(p[0],P,DeadAirSet.RECEIVER);basement(f,p[0]);}f.at(p[0],P,at.x,at.y,at.z);
                h.assertTrue(set(f).getInt("Channel")==at.channel&&f.out.noCollision(p[0],p[0].getBoundingBox())&&CameBackTests.home(p[0],P,b),"they stand free "+at.where+", and the way home is open: "+CameBackTests.where(p[0],b));
                CameBackTests.quits(f,p[0]);})
            .thenWaitUntil(()->h.assertTrue(!set(f).getBoolean("Run"),"with nobody there the set puts itself back")).thenExecute(()->p[0]=CameBackTests.back(f,p[0])).thenIdle(40)
            .thenExecute(()->{var said=NativeTestPlayers.messages(p[0]);if(p[0].isInWall()||!CameBackTests.home(p[0],P,b)||said.stream().noneMatch(m->m.contains(AGAIN)))wrong.add("quit "+at.where+", back at "+CameBackTests.where(p[0],b)+", home "+CameBackTests.home(p[0],P,b)+told(said));basement(f,p[0]);});
        seq.thenExecute(()->h.assertTrue(wrong.isEmpty(),"whoever quit past the bulkhead is in the basement again: "+wrong)).thenSucceed();
    }
    @AfterBatch(batch="dead_air_edges0854") public static void edgesDone(ServerLevel l){close();}

    /** The shack's iron door is shut for every show until the masts lock, and there is nothing in there to open it with. */
    @GameTest(template="empty",batch="dead_air_shack0854",timeoutTicks=9000)
    public static void whoeverQuitInTheShackIsNotShutInItByAFriendsNextShow(GameTestHelper h){
        var f=fixture(h);var p=new ServerPlayer[]{f.player("dead_air_shack",P)};var friend=new ServerPlayer[1];var b=f.base(P);var stood=new net.minecraft.world.phys.Vec3[1];
        h.startSequence().thenExecute(()->{hold(f);visit(f,p[0],1,true);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==2,"the second visit"))
            .thenExecute(()->{friend[0]=f.player("dead_air_next_show",P);for(int i=0;i<2;i++){f.click(p[0],P,DeadAirSet.RECEIVER);basement(f,p[0]);}f.click(p[0],P,DeadAirSet.BREAKERS[0]);
                for(int i=0;i<3;i++)for(int n=0;n<DeadAirSet.TARGETS[i];n++)f.click(p[0],P,DeadAirSet.DISHES[i]);basement(f,p[0]);})
            .thenWaitUntil(()->h.assertTrue(set(f).getBoolean("Shack")&&set(f).getInt("Dead")==0,"the three masts lock, and the shack's door stands open"))
            .thenExecute(()->{f.click(p[0],P,DeadAirSet.BREAKERS[0]);f.at(p[0],P,-1.5,0,-66);h.assertTrue(CameBackTests.home(p[0],P,b),"in the shack, its door open: "+CameBackTests.where(p[0],b));CameBackTests.quits(f,p[0]);})
            .thenIdle(5).thenExecute(()->p[0]=CameBackTests.back(f,p[0])).thenIdle(30)
            .thenExecute(()->{var said=NativeTestPlayers.messages(p[0]);h.assertTrue(p[0].position().distanceToSqr(DeadAirSet.at(b,-1.5,0,-66))<.01&&said.stream().noneMatch(m->m.contains(AGAIN)),"back while the door still stands open, they are where they were: "+CameBackTests.where(p[0],b)+told(said));
                CameBackTests.quits(f,p[0]);f.leave(friend[0]);})
            .thenWaitUntil(()->h.assertTrue(!set(f).getBoolean("Run"),"the friend has gone too, and the set puts itself back"))
            .thenExecute(()->visit(f,friend[0],2,true)).thenIdle(5)
            .thenExecute(()->{for(int i=0;i<2;i++){f.click(friend[0],P,DeadAirSet.RECEIVER);basement(f,friend[0]);}stood[0]=friend[0].position();
                h.assertTrue(set(f).getInt("RunVisit")==3&&set(f).getInt("Channel")==DeadAirGame.MARSH&&!f.out.getBlockState(b.offset(DeadAirSet.SHACK_DOOR)).getValue(DoorBlock.OPEN),"the friend's own show, on the marsh, the shack shut");p[0]=CameBackTests.back(f,p[0]);})
            .thenIdle(40).thenExecute(()->{var said=NativeTestPlayers.messages(p[0]);h.assertTrue(CameBackTests.home(p[0],P,b)&&said.stream().anyMatch(m->m.contains(AGAIN)),"whoever quit in the shack is in the basement again: "+CameBackTests.where(p[0],b)+told(said));
                h.assertTrue(friend[0].position().distanceToSqr(stood[0])<.01,"and the friend is where they were");})
            .thenSucceed();
    }
    @AfterBatch(batch="dead_air_shack0854") public static void shackDone(ServerLevel l){close();}

    /** The dial goes by who is out past the hallway, and somebody in a doorway of it was not: the doorway became a wall around them. */
    @GameTest(template="empty",batch="dead_air_dial0854",timeoutTicks=4000)
    public static void theDialSticksWhileSomebodyStandsInADoorwayPastTheHallway(GameTestHelper h){
        var f=fixture(h);var dial=f.player("dead_air_dial",P);var b=f.base(P);var wrong=new java.util.ArrayList<String>();
        h.startSequence().thenExecute(()->{hold(f);visit(f,dial,2,true);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==3,"the third visit"))
            .thenExecute(()->{var q=f.player("dead_air_doorway",P);
                for(var at:EDGES)if(at.x>3||at.z<-26){f.at(q,P,.5,0,-3.5);while(set(f).getInt("Channel")!=at.channel){f.click(dial,P,DeadAirSet.RECEIVER);basement(f,dial);}
                    f.at(q,P,at.x,at.y,at.z);NativeTestPlayers.messages(dial);f.click(dial,P,DeadAirSet.RECEIVER);basement(f,dial);NativeTestPlayers.flush(dial);var said=NativeTestPlayers.messages(dial);
                    if(set(f).getInt("Channel")!=at.channel||!f.out.noCollision(q,q.getBoundingBox())||said.stream().noneMatch(m->m.contains("The dial sticks")))wrong.add(at.where+": channel "+set(f).getInt("Channel")+", "+CameBackTests.where(q,b)+told(said));}
                h.assertTrue(wrong.isEmpty(),"nobody has a wall laid around them by the dial: "+wrong);
                // Whoever is in the hallway itself stays clear, as ever; turning the picture off takes the tall one from behind them.
                f.at(q,P,2.69,0,-20.5);f.click(dial,P,DeadAirSet.RECEIVER);h.assertTrue(set(f).getInt("Channel")==DeadAirGame.STATIC&&f.out.noCollision(q,q.getBoundingBox()),"with somebody in the hallway the dial turns");})
            .thenSucceed();
    }
    @AfterBatch(batch="dead_air_dial0854") public static void dialDone(ServerLevel l){close();}

    /** Only the dial opens the bulkhead, and it stands in the basement. */
    @GameTest(template="empty",batch="dead_air_left0854",timeoutTicks=4000)
    public static void whoeverIsLeftAloneBehindTheLockedBulkheadIsInTheBasementAgain(GameTestHelper h){
        var f=fixture(h);var p=f.player("dead_air_left",P);var b=f.base(P);var friend=new ServerPlayer[1];
        h.startSequence().thenExecute(()->{hold(f);visit(f,p,2,true);}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&set(f).getInt("RunVisit")==3,"the third visit")).thenIdle(5)
            .thenExecute(()->{friend[0]=f.player("dead_air_at_the_dial",P);f.click(friend[0],P,DeadAirSet.RECEIVER);f.at(p,P,.5,0,-20.5);for(int i=0;i<2;i++)f.click(friend[0],P,DeadAirSet.RECEIVER);basement(f,friend[0]);
                h.assertTrue(set(f).getInt("Channel")==DeadAirGame.STATIC&&!CameBackTests.home(p,P,b),"a friend turns the dial to static with them in the hallway");NativeTestPlayers.flush(p);NativeTestPlayers.messages(p);})
            .thenIdle(60).thenExecute(()->{var said=NativeTestPlayers.messages(p);h.assertTrue(p.position().distanceToSqr(DeadAirSet.at(b,.5,0,-20.5))<.01&&said.stream().noneMatch(m->m.contains(AGAIN)),"while the friend is at the dial they wait there for it: "+CameBackTests.where(p,b)+told(said));f.leave(friend[0]);})
            .thenIdle(60).thenExecute(()->{var said=NativeTestPlayers.messages(p);h.assertTrue(CameBackTests.home(p,P,b)&&said.stream().filter(m->m.contains(AGAIN)).count()==1,"the friend gone home, they are in the basement again: "+CameBackTests.where(p,b)+told(said));})
            .thenSucceed();
    }
    @AfterBatch(batch="dead_air_left0854") public static void leftDone(ServerLevel l){close();}

    /** Every spot of the set, in every show: up at the curtain and in the booth, in the studio, the hallway, the end room, on the marsh and in the shack. */
    @GameTest(template="empty",batch="dead_air_everywhere0854",timeoutTicks=9000)
    public static void whereverSomebodyQuitsOnTheSetThereIsAWayHomeInEveryShow(GameTestHelper h){
        var f=fixture(h);var p=f.player("dead_air_everywhere",P);var b=f.base(P);var box=OutdoorBounds.within(P,b);var states=new java.util.ArrayList<WhereTheyQuit.State>();
        for(int v=2;v<=4;v++)for(int c=0;c<=(v==2?3:2);c++){int visit=v,channel=Math.min(2,c);boolean shack=c==3;
            states.add(new WhereTheyQuit.State("visit "+v+" on channel "+channel+(shack?" with the shack open":""),()->{visit(f,p,visit-1,true);for(int i=0;i<channel;i++){f.click(p,P,DeadAirSet.RECEIVER);basement(f,p);}
                if(shack)for(int i=0;i<3;i++)for(int n=0;n<DeadAirSet.TARGETS[i];n++)f.click(p,P,DeadAirSet.DISHES[i]);basement(f,p);},
                ()->f.chunks.ready()&&set(f).getInt("RunVisit")==visit&&set(f).getInt("Channel")==channel&&set(f).getBoolean("Shack")==shack));}
        new WhereTheyQuit(h,p,b,1.8).everywhere(h.startSequence().thenExecute(()->hold(f)),states,()->WhereTheyQuit.floors(OnFoot.from(f.out,box,b.offset(0,0,-2))),()->WhereTheyQuit.ways(OnFoot.from(f.out,box,b.offset(0,0,-2))),
            DeadAirSet.at(b,.5,0,-2.5),at->false,()->{DeadAirGame.clearAll();DeadAirGame.tick(new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(()->true,p.server));}).thenSucceed();
    }
    @AfterBatch(batch="dead_air_everywhere0854") public static void everywhereDone(ServerLevel l){close();}
}
