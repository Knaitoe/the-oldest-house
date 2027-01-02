package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.256, the Header Tank (docs/HEADER_TANK_0_4_256.md), played with a real reader's hands. The early room: the feed valve lets the
 * tank down into the pit a layer at a time and the platform rises with it; the pump sends it back; whoever stands on the platform rides
 * it; too much water and it rides past the gallery, too little and it is out of reach; level with the old watermark it carries the
 * reader across to the doorway. The deep rooms: the near platform set at the landing from the entry, then from the landing the transfer
 * valve runs the near pit into the deeper far one, either way, until the far platform reaches the doorway.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class HeaderTankTests {
    private HeaderTankTests(){}
    private static LiteraryTests.Fixture active;
    @AfterBatch(batch="header_tank") public static void done(ServerLevel l){if(active!=null){active.close();active=null;}HeaderTanks.clearAll();}
    @AfterBatch(batch="header_tanks") public static void deepDone(ServerLevel l){if(active!=null){active.close();active=null;}HeaderTanks.clearAll();}
    @AfterBatch(batch="header_tanks_after") public static void afterDone(ServerLevel l){if(active!=null){active.close();active=null;}HeaderTanks.clearAll();}
    @AfterBatch(batch="header_tanks_back") public static void backDone(ServerLevel l){if(active!=null){active.close();active=null;}HeaderTanks.clearAll();}
    @AfterBatch(batch="header_tanks_waits") public static void waitsDone(ServerLevel l){if(active!=null){active.close();active=null;}HeaderTanks.clearAll();}
    @AfterBatch(batch="header_tanks_edge") public static void edgeDone(ServerLevel l){if(active!=null){active.close();active=null;}HeaderTanks.clearAll();}
    private static void hold(LiteraryTests.Fixture f,LabyrinthPlace place){var slot=LabyrinthPlaces.slotBounds(f.origin,place);f.chunks.hold(f.in,new AABB(slot.minX(),slot.minY(),slot.minZ(),slot.maxX()+1,slot.maxY()+1,slot.maxZ()+1));}
    private static boolean press(ServerLevel l,ServerPlayer p,BlockPos at){return l.getBlockState(at).useWithoutItem(l,p,new BlockHitResult(at.getCenter(),Direction.UP,at,false)).consumesAction();}
    private static void stand(ServerPlayer p,ServerLevel l,BlockPos b,double x,double y,double z){p.teleportTo(l,b.getX()+x,b.getY()+y,b.getZ()+z,0,0);}
    /** Where a reader stands on a pit's platform at its present level. */
    private static double top(ServerLevel l,BlockPos b,HeaderTanks.Pit pit){return pit.floor()+2+HeaderTanks.level(l,b,pit);}

    @GameTest(template="empty",batch="header_tank",timeoutTicks=2400)
    public static void theHeaderTanksPlatformCarriesAReaderAcrossOnlyAtTheLanding(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=HeaderTanks.EARLY;var b=f.base(place);var l=f.in;hold(f,place);var pit=HeaderTanks.EARLY_PIT;
        var p=NativeTestPlayers.survival(h,"tank_reader");f.players.add(p);
        var valve=b.offset(HeaderTanks.EARLY_VALVE);var pump=b.offset(HeaderTanks.EARLY_PUMP);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the room is resident"))
            .thenExecute(()->{
                var puzzle=PuzzleRooms.Puzzle.of(place);
                h.assertTrue(puzzle!=null&&!puzzle.deep&&puzzle.family==PuzzleRooms.Family.WATER&&!place.isVignette()&&place.authored()&&WitnessAccount.Story.of(place.id())==null,"an early puzzle room of the header tanks, built whole, and no story");
                HeaderTanks.buildEarly(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);
                var far=b.offset(PuzzleRooms.farDoor(place));h.assertTrue(l.getBlockState(far).getBlock() instanceof DoorBlock&&!l.getBlockState(far).is(Blocks.IRON_DOOR),"the far door is an ordinary door: the pit is what's in the way");
                h.assertTrue(HeaderTanks.level(l,b,pit)==1&&HeaderTanks.tankLevel(l,b,place)==HeaderTanks.TANK_FULL&&!HeaderTanks.valveOpen(l,b,place),"a layer in the pit, the tank full, the valve shut");
                h.assertTrue(l.getBlockState(b.offset(0,-5,-7)).is(Blocks.WATER)&&TankBlock.is(l.getBlockState(b.offset(0,-4,-7)),TankBlock.Kind.PLATFORM)&&TankBlock.is(l.getBlockState(b.offset(-2,-4,-9)),TankBlock.Kind.PLATFORM),"the platform floats on the water, across the whole pit");
                h.assertTrue(l.getBlockState(b.offset(3,-2,-8)).is(PuzzleRegistry.tankMaterial("mark"))&&l.getBlockState(b.offset(2,-3,-4)).is(Blocks.LADDER),"an old watermark at the landing's level, and a ladder set into the near wall");
                h.assertTrue(l.getBlockState(b.offset(HeaderTanks.EARLY_TANK)).is(Blocks.WATER)&&l.getBlockState(b.offset(1,9,-2)).is(Blocks.GLASS)&&l.getBlockState(b.offset(0,6,-2)).isAir(),"the attic tank holds its water behind a sight glass, over an open hatch");
                stand(p,l,b,3.5,0,-2.5);
                press(l,p,valve);h.assertTrue(!HeaderTanks.valveOpen(l,b,place),"the first touch of the valve explains it");
                h.assertTrue(press(l,p,valve)&&HeaderTanks.valveOpen(l,b,place),"the wheel turned: water runs down the pipe");})
            .thenWaitUntil(()->h.assertTrue(HeaderTanks.level(l,b,pit)>=4,"the pit fills a layer at a time and the platform rises with it"))
            .thenExecute(()->{
                h.assertTrue(press(l,p,valve)&&!HeaderTanks.valveOpen(l,b,place),"the wheel turned back");
                h.assertTrue(HeaderTanks.level(l,b,pit)==4&&HeaderTanks.tankLevel(l,b,place)==1,"what left the tank is in the pit: "+HeaderTanks.level(l,b,pit)+" and "+HeaderTanks.tankLevel(l,b,place));
                h.assertTrue(press(l,p,pump)&&HeaderTanks.level(l,b,pit)==3&&HeaderTanks.tankLevel(l,b,place)==2,"a stroke of the pump sends a layer back up");
                stand(p,l,b,.5,top(l,b,pit),-5.5);})
            .thenIdle(12)
            .thenExecute(()->{
                double before=p.getY();
                h.assertTrue(press(l,p,pump)&&HeaderTanks.level(l,b,pit)==2,"another stroke");
                h.assertTrue(Math.abs(p.getY()-(before-1))<.01,"whoever stands on the platform goes down with it: "+(p.getY()-b.getY()));
                h.assertTrue(press(l,p,valve)&&HeaderTanks.valveOpen(l,b,place),"the valve open again, and left open");})
            .thenWaitUntil(()->h.assertTrue(HeaderTanks.tankLevel(l,b,place)==0,"the tank runs dry"))
            .thenExecute(()->{
                h.assertTrue(HeaderTanks.level(l,b,pit)==5&&Math.abs(p.getY()-(b.getY()+top(l,b,pit)))<.01,"too much water: the platform has ridden past the gallery, and its rider with it");
                stand(p,l,b,.5,top(l,b,pit),-8.5);})
            .thenIdle(12)
            .thenExecute(()->{
                h.assertTrue(!PuzzleRooms.solved(f.data(),place),"past the gallery the platform doesn't meet the doorway");
                h.assertTrue(press(l,p,valve)&&!HeaderTanks.valveOpen(l,b,place),"shut");
                h.assertTrue(press(l,p,pump)&&HeaderTanks.level(l,b,pit)==4,"a stroke of the pump brings it level with the gallery and the old watermark");})
            .thenWaitUntil(()->h.assertTrue(PuzzleRooms.solved(f.data(),place),"level with the landing, the platform carries the reader across to the doorway"))
            .thenExecute(()->{
                HeaderTanks.buildEarly(l,b);
                h.assertTrue(HeaderTanks.level(l,b,pit)==4&&HeaderTanks.tankLevel(l,b,place)==1,"built again, solved: the platform level with the gallery");
                h.assertTrue(WitnessAccount.count(f.data(),p.getUUID())==0,"and nothing is earned");})
            .thenSucceed();
    }

    @GameTest(template="empty",batch="header_tanks",timeoutTicks=2400)
    public static void theHeaderTanksRouteRunsThroughBothPitsInTurn(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=HeaderTanks.DEEP;var b=f.base(place);var l=f.in;hold(f,place);
        var near=HeaderTanks.NEAR;var far=HeaderTanks.FAR;
        var p=NativeTestPlayers.survival(h,"tanks_reader");f.players.add(p);
        var valve=b.offset(HeaderTanks.DEEP_VALVE);var transfer=b.offset(HeaderTanks.TRANSFER_AT);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident"))
            .thenExecute(()->{
                var puzzle=PuzzleRooms.Puzzle.of(place);
                h.assertTrue(puzzle!=null&&puzzle.deep&&puzzle.builtOn().equals(java.util.List.of(HeaderTanks.EARLY)),"the deep rooms, offered once the header tank is solved");
                HeaderTanks.buildDeep(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);
                h.assertTrue(HeaderTanks.level(l,b,near)==1&&HeaderTanks.level(l,b,far)==1&&HeaderTanks.tankLevel(l,b,place)==HeaderTanks.TANK_FULL&&HeaderTanks.transfer(l,b)==0,"a layer in each pit, the tank full, the transfer valve shut");
                h.assertTrue(HeaderTanks.TANK_FULL<(near.lowest()-1)+(far.lowest()-1),"the tank holds too little to set both platforms by itself");
                stand(p,l,b,-3.5,0,-2.5);press(l,p,valve);
                h.assertTrue(press(l,p,valve)&&HeaderTanks.valveOpen(l,b,place),"the feed valve open: it fills the near pit only");})
            .thenWaitUntil(()->h.assertTrue(HeaderTanks.level(l,b,near)>=4,"the near platform rises to the landing"))
            .thenExecute(()->{
                h.assertTrue(press(l,p,valve)&&HeaderTanks.level(l,b,near)==4&&HeaderTanks.level(l,b,far)==1&&HeaderTanks.tankLevel(l,b,place)==1,"shut, with the near platform at the landing and the far untouched");
                // Across the near platform to the landing.
                stand(p,l,b,.5,top(l,b,near),-6.5);stand(p,l,b,.5,0,-9.5);
                press(l,p,transfer);h.assertTrue(HeaderTanks.transfer(l,b)==0,"the first touch of the transfer valve explains it");
                h.assertTrue(press(l,p,transfer)&&HeaderTanks.transfer(l,b)==1,"a hand turns it toward the far pit");})
            .thenWaitUntil(()->h.assertTrue(HeaderTanks.level(l,b,near)==0,"the near pit runs into the far one"))
            .thenExecute(()->{
                h.assertTrue(HeaderTanks.level(l,b,far)==5,"raising one lowers the other: all four layers moved across, "+HeaderTanks.level(l,b,far));
                p.setShiftKeyDown(true);h.assertTrue(press(l,p,transfer)&&HeaderTanks.transfer(l,b)==2,"a crouching hand turns it back toward the near pit");})
            .thenWaitUntil(()->h.assertTrue(HeaderTanks.level(l,b,near)>=1,"water runs back"))
            .thenExecute(()->{
                h.assertTrue(press(l,p,transfer)&&HeaderTanks.transfer(l,b)==0,"and again to shut it");
                h.assertTrue(HeaderTanks.level(l,b,near)==1&&HeaderTanks.level(l,b,far)==4,"every move can be undone");
                p.setShiftKeyDown(false);h.assertTrue(press(l,p,transfer)&&HeaderTanks.transfer(l,b)==1,"toward the far pit again");})
            .thenWaitUntil(()->h.assertTrue(HeaderTanks.level(l,b,near)==0&&HeaderTanks.level(l,b,far)==5,"the far platform a step below the landing"))
            .thenExecute(()->stand(p,l,b,.5,top(l,b,far),-13.5))
            .thenWaitUntil(()->h.assertTrue(PuzzleRooms.solved(f.data(),place),"the far platform carries the reader across to the doorway"))
            .thenExecute(()->{
                HeaderTanks.buildDeep(l,b);
                h.assertTrue(HeaderTanks.level(l,b,near)==4&&HeaderTanks.level(l,b,far)==6,"built again, solved: both platforms set for the way through");
                h.assertTrue(WitnessAccount.count(f.data(),p.getUUID())==0,"and nothing is earned");})
            .thenSucceed();
    }

    /** The deep rooms as the House builds them, and a reader in the doorway of their entry. */
    private static ServerPlayer atTheDoor(GameTestHelper h,LiteraryTests.Fixture f,String who){
        var b=f.base(HeaderTanks.DEEP);var p=NativeTestPlayers.survival(h,who);f.players.add(p);
        p.teleportTo(f.in,b.getX()+.5,b.getY(),b.getZ()+1.5,180,0);p.hasChangedDimension();p.setNoGravity(true);p.setDeltaMovement(Vec3.ZERO);return p;
    }
    /** From the entry, on foot and by hand: the near platform up, over it to the landing, and there the transfer valve turned toward the far pit. */
    private static GameTestSequence turned(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] who,String name){
        var place=HeaderTanks.DEEP;var b=f.base(place);var l=f.in;var valve=b.offset(HeaderTanks.DEEP_VALVE);var transfer=b.offset(HeaderTanks.TRANSFER_AT);hold(f,place);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident"))
            .thenExecute(()->{h.assertTrue(LabyrinthBuilder.buildOne(l.getServer(),place),"the House builds the rooms");f.built.add(place);who[0]=atTheDoor(h,f,name);});
        seq=Afoot.walk(h,seq,"to the feed valve",()->new Afoot(who[0],b).to(.5,0,-1.5).to(-2.5,0,-2.5)).thenExecute(()->{Hand.on(h,who[0],valve,"the feed valve");Hand.on(h,who[0],valve,"the feed valve");h.assertTrue(HeaderTanks.valveOpen(l,b,place),"the feed valve is open");})
            .thenWaitUntil(()->h.assertTrue(HeaderTanks.level(l,b,HeaderTanks.NEAR)==4,"the near platform rises to the landing")).thenExecute(()->Hand.on(h,who[0],valve,"the feed valve again"));
        return Afoot.walk(h,seq,"over the near platform to the landing",()->new Afoot(who[0],b).to(.5,0,-2.5).to(.5,0,-9.5).to(2.5,0,-9.5)).thenExecute(()->{Hand.on(h,who[0],transfer,"the transfer valve");Hand.on(h,who[0],transfer,"the transfer valve");});
    }
    /** And the water across into the far pit. */
    private static GameTestSequence across(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] who,String name){
        return turned(h,f,who,name).thenWaitUntil(()->runAcross(h,f));
    }
    private static void runAcross(GameTestHelper h,LiteraryTests.Fixture f){
        var b=f.base(HeaderTanks.DEEP);h.assertTrue(HeaderTanks.level(f.in,b,HeaderTanks.NEAR)==0&&HeaderTanks.level(f.in,b,HeaderTanks.FAR)==5,"the near pit runs into the far one");
    }
    /**
     * 0.4.851: what somebody who is across leaves behind them. The water that carried them over stood in the far pit then, and the valve that brings it back is on the landing: for whoever came by the entry afterward there was not
     * enough left to raise the near platform.
     */
    @GameTest(template="empty",batch="header_tanks_after",timeoutTicks=9600)
    public static void whoeverComesToTheHeaderTanksAfterSomebodyIsAcrossWalksThroughAndBack(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=HeaderTanks.DEEP;var b=f.base(place);var first=new ServerPlayer[1];var next=new ServerPlayer[1];
        var seq=across(h,f,first,"tanks_first");
        seq=Afoot.walk(h,seq,"over the far platform",()->new Afoot(first[0],b).to(.5,0,-9.5).to(.5,-1,-12.6)).thenWaitUntil(()->h.assertTrue(PuzzleRooms.solved(f.data(),place),"the first reader is across"))
            .thenExecute(()->{var away=h.absolutePos(BlockPos.ZERO);first[0].teleportTo(h.getLevel(),away.getX()+.5,away.getY()+1,away.getZ()+.5,0,0);first[0].hasChangedDimension();}).thenIdle(20)
            .thenExecute(()->next[0]=atTheDoor(h,f,"tanks_next")).thenIdle(100);
        seq=Afoot.walk(h,seq,"the next reader, from the entry to the far door",()->new Afoot(next[0],b).to(.5,0,-2.5).to(.5,0,-9.5).to(.5,0,-14.5)).thenExecute(()->h.assertTrue(Hand.reaches(next[0],b.offset(PuzzleRooms.farDoor(place))),"their hand is on the far door"));
        Afoot.walk(h,seq,"and back to the entry",()->new Afoot(next[0],b).to(.5,0,-9.5).to(.5,0,-1.5)).thenSucceed();
    }
    /** 0.4.851: the same with the first reader still there. They have come straight back from the doorway and wait on the landing for a friend, and nothing tells them that they are what keeps the friend out. */
    @GameTest(template="empty",batch="header_tanks_waits",timeoutTicks=9600)
    public static void whoeverWaitsOnTheLandingForAFriendDoesNotKeepThemOut(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=HeaderTanks.DEEP;var b=f.base(place);var first=new ServerPlayer[1];var next=new ServerPlayer[1];
        var seq=across(h,f,first,"tanks_waiting");
        seq=Afoot.walk(h,seq,"over the far platform",()->new Afoot(first[0],b).to(.5,0,-9.5).to(.5,-1,-12.6)).thenWaitUntil(()->h.assertTrue(PuzzleRooms.solved(f.data(),place),"the first reader is across"));
        seq=Afoot.walk(h,seq,"straight back to the landing",()->new Afoot(first[0],b).to(.5,0,-10.4).to(-1.5,0,-9.5)).thenExecute(()->next[0]=atTheDoor(h,f,"tanks_friend")).thenIdle(100);
        Afoot.walk(h,seq,"the friend, from the entry to the landing",()->new Afoot(next[0],b).to(.5,0,-2.5).to(.5,0,-9.5)).thenSucceed();
    }
    /** 0.4.851: the valve only goes over by itself where nobody is there to turn it. Whoever leans over the landing's edge, to watch the platform they have come by sink, is there. */
    @GameTest(template="empty",batch="header_tanks_edge",timeoutTicks=9600)
    public static void theDialStaysAsItWasTurnedWhileWhoeverTurnedItLeansOverTheEdge(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=HeaderTanks.DEEP;var b=f.base(place);var l=f.in;var who=new ServerPlayer[1];
        turned(h,f,who,"tanks_edge").thenWaitUntil(()->h.assertTrue(HeaderTanks.level(l,b,HeaderTanks.NEAR)==3,"the near platform sinks away from the landing"))
            .thenExecute(()->{
                // As far out as a stooping reader gets, which is as far as the landing carries them.
                var p=who[0];p.setNoGravity(false);p.setShiftKeyDown(true);for(int i=0;i<60;i++){p.setYRot(0);p.setYHeadRot(0);p.xxa=0;p.zza=.3F;p.setJumping(false);p.doTick();}
                h.assertTrue(Math.abs(p.getY()-b.getY())<.01&&p.getZ()>b.getZ()-8,"they lean out over the pit from the landing: "+p.position().subtract(Vec3.atLowerCornerOf(b)));})
            .thenWaitUntil(()->runAcross(h,f)).thenIdle(40)
            .thenExecute(()->h.assertTrue(HeaderTanks.transfer(l,b)==1&&HeaderTanks.level(l,b,HeaderTanks.FAR)==5,"the dial stays as they have turned it: "+HeaderTanks.transfer(l,b))).thenSucceed();
    }
    /** 0.4.851: and before anybody is across: whoever ran the water over and went back down the near side could not come up to the landing again, and neither could anybody else. */
    @GameTest(template="empty",batch="header_tanks_back",timeoutTicks=9600)
    public static void whoeverRunsTheWaterAcrossAndGoesBackDownComesUpToTheLandingAgain(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=HeaderTanks.DEEP;var b=f.base(place);var l=f.in;var who=new ServerPlayer[1];
        var seq=across(h,f,who,"tanks_back").thenExecute(()->{
            // Off the landing's edge with the game's own steps, and down to the bottom of the near pit.
            var p=who[0];p.setNoGravity(false);for(int i=0;i<24;i++){p.setYRot(0);p.setYHeadRot(0);p.xxa=0;p.zza=1;p.setJumping(false);p.doTick();}p.setNoGravity(true);p.setDeltaMovement(Vec3.ZERO);
            h.assertTrue(Math.abs(p.getY()-(b.getY()+top(l,b,HeaderTanks.NEAR)))<.01&&p.getZ()>b.getZ()-8,"they are down on the near platform: "+p.position().subtract(Vec3.atLowerCornerOf(b)));
        }).thenIdle(100);
        seq=Afoot.walk(h,seq,"up to the landing again",()->new Afoot(who[0],b).find(.5,0,-9.5).to(2.5,0,-9.5)).thenExecute(()->Hand.on(h,who[0],b.offset(HeaderTanks.TRANSFER_AT),"the transfer valve once more"))
            .thenWaitUntil(()->h.assertTrue(HeaderTanks.level(l,b,HeaderTanks.FAR)>=HeaderTanks.FAR.lowest(),"the far platform comes up once more"));
        Afoot.walk(h,seq,"over the far platform",()->new Afoot(who[0],b).to(.5,0,-9.5).to(.5,-1,-12.6)).thenWaitUntil(()->h.assertTrue(PuzzleRooms.solved(f.data(),place),"and they are across")).thenSucceed();
    }
    /**
     * 0.4.855: the platform is to carry one to the doorway, and a hand got to the door over the pit from down on the low one: it opened, and the riddle was left behind unsolved. Nor does it open past a platform that has ridden up
     * across its foot. Level with the gallery it does.
     */
    @GameTest(template="empty",batch="header_tank_door",timeoutTicks=4000)
    public static void theDoorOverThePitOpensOnlyWithThePlatformBeforeIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=HeaderTanks.EARLY;var to=LabyrinthPlace.SERVICE_LIFT;var b=f.base(place);var l=f.in;hold(f,place);hold(f,to);var pit=HeaderTanks.EARLY_PIT;var wrong=new java.util.ArrayList<String>();
        var p=NativeTestPlayers.survival(h,"tank_short_cut");f.players.add(p);p.setNoGravity(true);var valve=b.offset(HeaderTanks.EARLY_VALVE);var far=b.offset(PuzzleRooms.farDoor(place));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the rooms are resident")).thenExecute(()->{
                for(var one:java.util.List.of(place,to))h.assertTrue(LabyrinthBuilder.buildOne(l.getServer(),one),"built: "+one);SharedDoorTests.sends(f,place.id()+"/far",to);
                shut(h,p,b,far,.5,top(l,b,pit),-7.5,"from down on the low platform","no floor",wrong);stand(p,l,b,3.5,0,-2.5);press(l,p,valve);press(l,p,valve);})
            .thenWaitUntil(()->h.assertTrue(HeaderTanks.level(l,b,pit)==2,"the platform comes up")).thenExecute(()->{
                press(l,p,valve);shut(h,p,b,far,.5,top(l,b,pit)+1.2,-7.5,"at the top of a jump, two below the gallery","no floor",wrong);stand(p,l,b,3.5,0,-2.5);press(l,p,valve);})
            .thenWaitUntil(()->h.assertTrue(HeaderTanks.level(l,b,pit)==pit.max(),"it rides past the gallery")).thenExecute(()->{
                press(l,p,valve);shut(h,p,b,far,.5,top(l,b,pit),-6.5,"from the platform that has ridden past","across the foot",wrong);
                stand(p,l,b,3.5,0,-2.5);h.assertTrue(press(l,p,b.offset(HeaderTanks.EARLY_PUMP))&&HeaderTanks.level(l,b,pit)==4,"a stroke of the pump brings it level");stand(p,l,b,.5,0,-5.6);Hand.on(h,p,far,"the far door, level with the gallery");})
            .thenIdle(30).thenExecute(()->{if(PuzzleRooms.at(p)==place)wrong.add("level with the gallery the door does not open");if(!PuzzleRooms.solved(f.data(),place))wrong.add("they have gone through by the platform, and the room does not count as solved");h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join("; ",wrong));}).thenSucceed();
    }
    @AfterBatch(batch="header_tank_door") public static void theDoorOverThePitOpensOnlyWithThePlatformBeforeItDone(ServerLevel l){done(l);}
    /** 0.4.855: and in the deep rooms, once the water has been run only part of the way across. */
    @GameTest(template="empty",batch="header_tanks_door",timeoutTicks=9600)
    public static void theLastDoorOpensOnlyWithTheFarPlatformBeforeIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=HeaderTanks.DEEP;var to=LabyrinthPlace.SERVICE_LIFT;var b=f.base(place);var l=f.in;hold(f,to);var wrong=new java.util.ArrayList<String>();var who=new ServerPlayer[1];
        var far=b.offset(PuzzleRooms.farDoor(place));var transfer=b.offset(HeaderTanks.TRANSFER_AT);
        turned(h,f,who,"tanks_short_cut").thenWaitUntil(()->h.assertTrue(HeaderTanks.level(l,b,HeaderTanks.FAR)==3,"the far platform comes up")).thenExecute(()->{
                Hand.on(h,who[0],transfer,"the transfer valve, back to shut");h.assertTrue(LabyrinthBuilder.buildOne(l.getServer(),to),"and where the door leads");f.built.add(to);SharedDoorTests.sends(f,place.id()+"/far",to);
                shut(h,who[0],b,far,.5,top(l,b,HeaderTanks.FAR),-12.9,"from down on the far platform","no floor",wrong);stand(who[0],l,b,2.5,0,-9.5);Hand.on(h,who[0],transfer,"the transfer valve once more");})
            .thenWaitUntil(()->runAcross(h,f)).thenExecute(()->{stand(who[0],l,b,.5,top(l,b,HeaderTanks.FAR),-11.5);GroupCrossings.forget();Hand.on(h,who[0],far,"the far door, a step under the landing");})
            .thenIdle(30).thenExecute(()->{if(PuzzleRooms.at(who[0])==place)wrong.add("with the platform before it the door does not open");if(!PuzzleRooms.solved(f.data(),place))wrong.add("they have gone through by the platforms, and the rooms do not count as solved");
                h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join("; ",wrong));}).thenSucceed();
    }
    @AfterBatch(batch="header_tanks_door") public static void theLastDoorOpensOnlyWithTheFarPlatformBeforeItDone(ServerLevel l){done(l);}
    /** Their hand on a door that is not to open to it from there, and what they are told. */
    static void shut(GameTestHelper h,ServerPlayer p,BlockPos b,BlockPos door,double x,double y,double z,String where,String words,java.util.List<String> wrong){
        var l=p.getServer().getLevel(io.github.knaitoe.theoldesthouse.house.HouseDimensions.INTERIOR);p.teleportTo(l,b.getX()+x,b.getY()+y,b.getZ()+z,0,0);p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);GroupCrossings.forget();
        h.assertTrue(l.noCollision(p),where+": they stand free");var at=Hand.reaches(p,door)?door:door.above();NativeTestPlayers.flush(p);NativeTestPlayers.messages(p);Hand.on(h,p,at,where);NativeTestPlayers.flush(p);
        var said=String.join(" ",NativeTestPlayers.messages(p));boolean gone=p.position().distanceTo(Vec3.atLowerCornerOf(b).add(x,y,z))>.5||LabyrinthDoors.isBusy(p);
        if(gone)wrong.add(where+": the door opens, and the riddle stays behind");else if(!said.contains(words))wrong.add(where+": they are told \""+said+"\"");
        // Back in the room for the next time.
        if(gone){p.teleportTo(l,b.getX()+x,b.getY()+y,b.getZ()+z,0,0);p.setDeltaMovement(Vec3.ZERO);}
    }
    /** 0.4.852: a mark on the wall of the pit does not hold the water down. */
    @GameTest(template="empty",batch="header_tank_left",timeoutTicks=2400)
    public static void aMarkOnThePitsWallDoesNotHoldTheWaterDown(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=HeaderTanks.EARLY;var b=f.base(place);var l=f.in;hold(f,place);var pit=HeaderTanks.EARLY_PIT;var p=NativeTestPlayers.survival(h,"tank_after");f.players.add(p);var valve=b.offset(HeaderTanks.EARLY_VALVE);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the room is resident")).thenExecute(()->{
            HeaderTanks.buildEarly(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);h.assertTrue(HeaderTanks.level(l,b,pit)==1,"a layer of water in the pit");
            h.assertTrue(NavigationAids.placeChalk(l,b.offset(-2,-2,-7),Direction.EAST,Direction.NORTH),"somebody has drawn on the wall over the platform");
            stand(p,l,b,3.5,0,-2.5);press(l,p,valve);press(l,p,valve);h.assertTrue(HeaderTanks.valveOpen(l,b,place),"the water runs");})
        .thenWaitUntil(()->h.assertTrue(HeaderTanks.level(l,b,pit)>=4,"the platform rises past the mark: "+HeaderTanks.level(l,b,pit))).thenSucceed();
    }
    @AfterBatch(batch="header_tank_left") public static void aMarkOnThePitsWallDoesNotHoldTheWaterDownDone(ServerLevel l){done(l);}
}
