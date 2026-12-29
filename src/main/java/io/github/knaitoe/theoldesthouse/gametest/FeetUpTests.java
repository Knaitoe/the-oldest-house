package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.house.HouseSitting;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.house.SeatEntity;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

/** 0.4.200, Feet Up: the children's game in native time, over the built furniture, with real gravity. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class FeetUpTests {
    private static final LabyrinthPlace P=LabyrinthPlace.FEET_UP;
    private static LiteraryTests.Fixture active;
    @AfterBatch(batch="feet_up_house") public static void houseDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_count") public static void countDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_chairs") public static void chairsDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_boards") public static void boardsDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_fan") public static void fanDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_lift") public static void liftDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_attic") public static void atticDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_coop") public static void coopDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_dark") public static void darkDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_whole_way") public static void wholeWayDone(ServerLevel l){close();}
    private static void close(){if(active!=null){active.close();active=null;}FeetUp.clearAll();}
    /** What another class has left in memory on the same server goes first, or a house set back to how it stood before counts as furnished already. */
    private static LiteraryTests.Fixture fixture(GameTestHelper h){FeetUp.clearAll();var f=new LiteraryTests.Fixture(h);active=f;f.build(P);f.chunks.hold(f.in,FeetUpRooms.bounds(f.base(P)).inflate(4));return f;}
    /** A reader set down standing on a cell's top, under gravity, facing north. */
    private static ServerPlayer stand(LiteraryTests.Fixture f,String name,BlockPos rel){
        var p=f.player(name,P);var at=FeetUpRooms.standing(f.in,f.base(P),rel);
        p.setNoGravity(false);p.teleportTo(f.in,at.x,at.y,at.z,0,0);p.connection.resetPosition();p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);p.fallDistance=0;body(f.h,p);return p;
    }
    /**
     * A server player's movement comes from its client, and these have none. Each tick runs the real collision mover with
     * gravity and friction, as a client would, so a reader falls, lands, is knocked aside and stands on what is under them.
     */
    static void body(GameTestHelper h,ServerPlayer p){
        h.onEachTick(()->{if(p.isRemoved()||p.isSpectator())return;var v=p.getDeltaMovement();double y=p.onGround()&&v.y<=0?-.08:(v.y-.08)*.98;
            p.setDeltaMovement(v.x,y,v.z);p.move(net.minecraft.world.entity.MoverType.SELF,p.getDeltaMovement());
            var after=p.getDeltaMovement();double friction=p.onGround()?.546:.91;p.setDeltaMovement(after.x*friction,after.y,after.z*friction);});
    }
    private static void moveTo(LiteraryTests.Fixture f,ServerPlayer p,BlockPos rel){var at=FeetUpRooms.standing(f.in,f.base(P),rel);p.teleportTo(f.in,at.x,at.y,at.z,p.getYRot(),p.getXRot());p.connection.resetPosition();p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);p.fallDistance=0;}
    private static double top(ServerLevel l,BlockPos at){var s=l.getBlockState(at).getCollisionShape(l,at);return s.isEmpty()?at.getY():at.getY()+s.max(Direction.Axis.Y);}
    /** Every footing is something to stand on with room to stand, and none lies far from the last or high above it, by the tops of the built collision and the middles of the cells. Whether a body gets across at a walk is measured apart ({@link #notAtAWalk}). */
    static void footings(GameTestHelper h,ServerLevel l,BlockPos b,List<List<BlockPos>> routes){
        for(var route:routes)for(int i=0;i<route.size();i++){
            var cell=b.offset(route.get(i));var shape=l.getBlockState(cell).getCollisionShape(l,cell);
            // The top of the shaft is a footing once the cage has climbed to it: a full block, like the cage at rest.
            boolean cageTop=route.get(i).equals(new BlockPos(FeetUpRooms.SHAFT_X,FeetUpRooms.CAGE_HIGH,FeetUpRooms.SHAFT_Z));
            h.assertTrue(cageTop?l.getBlockState(cell).isAir():!shape.isEmpty(),"a footing to stand on at "+route.get(i)+" ("+l.getBlockState(cell)+")");
            // Room to stand, or, right under the fan's housing, room to crouch: the sweep is passed low.
            double t=cageTop?cell.getY()+1:top(l,cell);boolean underFan=route.get(i).getX()==FeetUpRooms.FAN.getX()&&route.get(i).getZ()==FeetUpRooms.FAN.getZ();
            var room=new AABB(cell.getX()+.2,t+.05,cell.getZ()+.2,cell.getX()+.8,t+(underFan?1.5:1.85),cell.getZ()+.8);
            h.assertTrue(l.noCollision(null,room),"room to "+(underFan?"crouch":"stand")+" at "+route.get(i));
            // 0.4.851: and over the edge of the shaft, halfway onto the trunk: room to stand at either end had said nothing of the wall between.
            if(cageTop)h.assertTrue(l.noCollision(null,new AABB(cell.getX()-.3,t+1.05,cell.getZ()+.2,cell.getX()+.3,t+2.85,cell.getZ()+.8)),"room to climb out of the shaft at its top");
            if(i==0)continue;var prev=b.offset(route.get(i-1));double up=t-(route.get(i-1).equals(new BlockPos(FeetUpRooms.SHAFT_X,FeetUpRooms.CAGE_HIGH,FeetUpRooms.SHAFT_Z))?prev.getY()+1:top(l,prev));double across=Math.hypot(cell.getX()-prev.getX(),cell.getZ()-prev.getZ());
            boolean fromMattress=FeetUpBlock.is(l.getBlockState(prev),FeetUpBlock.Kind.MATTRESS),lift=route.get(i-1).getX()==FeetUpRooms.SHAFT_X&&route.get(i).getX()==FeetUpRooms.SHAFT_X;
            if(lift)continue;
            h.assertTrue(up<=(fromMattress?2.5:1.25)+1e-6,"no step up the reader cannot make: "+route.get(i-1)+" to "+route.get(i)+" rises "+up);
            h.assertTrue(across<=(up>.6?2.3:3.05)+1e-6,"no footing far from the last: "+route.get(i-1)+" to "+route.get(i)+" is "+across+" across, "+up+" up");
        }
    }
    private static void chairsNear(ServerLevel l,BlockPos b){
        l.setBlock(b.offset(FeetUpRooms.HELP_A_FAR),Blocks.AIR.defaultBlockState(),3);l.setBlock(b.offset(FeetUpRooms.HELP_A_NEAR),FeetUpRooms.helperState(),3);
        l.setBlock(b.offset(FeetUpRooms.HELP_B_FAR),Blocks.AIR.defaultBlockState(),3);l.setBlock(b.offset(FeetUpRooms.HELP_B_NEAR),FeetUpRooms.chairHelperState(),3);
    }

    @GameTest(template="empty",batch="feet_up_house",timeoutTicks=2400)
    public static void theHouseStandsAndNoFootingOfTheRouteLiesFarFromTheLastOrHighAboveIt(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident")).thenExecute(()->{
            h.assertTrue(LiteraryRooms.isLiterary(P)&&P.kind()==LabyrinthPlace.Kind.ONE_SHOT&&WitnessAccount.Story.of(P.id())==WitnessAccount.Story.FEET_UP&&WitnessAccount.Story.FEET_UP.kind.equals("survival"),"a literary survival source");
            h.assertTrue(LiteraryRooms.source(P).equals(FeetUpRooms.RULES)&&LiteraryRooms.ending(P).equals(FeetUpRooms.NOTEBOOK_AT),"the rules on the hall table are the source, the notebook under the lantern the account");
            h.assertTrue(FeetUpBlock.is(l.getBlockState(b.offset(FeetUpRooms.RULES)),FeetUpBlock.Kind.RULES_PAGE)&&FeetUpBlock.is(l.getBlockState(b.offset(FeetUpRooms.NOTEBOOK_AT)),FeetUpBlock.Kind.NOTEBOOK),"both lie where the rules say");
            var hatch=l.getBlockState(b.offset(FeetUpRooms.HATCH));h.assertTrue(hatch.is(Blocks.OAK_TRAPDOOR)&&!hatch.getValue(TrapDoorBlock.OPEN)&&l.getBlockState(b.offset(FeetUpRooms.HATCH.getX(),FeetUpRooms.LADDER_Y0,FeetUpRooms.HATCH.getZ())).isAir(),"the hatch is shut and its ladder is up");
            h.assertTrue(l.getBlockState(b.offset(FeetUpRooms.FIRE)).is(Blocks.CAMPFIRE)&&FeetUpBlock.is(l.getBlockState(b.offset(FeetUpRooms.STOVE_AT)),FeetUpBlock.Kind.STOVE),"the fire and the stove are the hot places");
            for(var c:FeetUpRooms.CHALK_MARKS)h.assertTrue(FeetUpBlock.is(l.getBlockState(b.offset(c.at())),FeetUpBlock.Kind.CHALK)&&l.getBlockState(b.offset(c.at())).getValue(FeetUpBlock.STAGE)==c.stage(),"chalk at "+c.at());
            var door=l.getBlockState(b.offset(FeetUpRooms.PARLOUR_DOOR));h.assertTrue(door.getBlock() instanceof DoorBlock&&!door.getValue(DoorBlock.OPEN),"the parlour door is shut on the voices");
            // Every footing is something to stand on with room to stand, and none lies far from the last or high above it.
            chairsNear(l,b);footings(h,l,b,List.of(FeetUpRooms.ROUTE,FeetUpRooms.LONG_WAY));
            // The helping chairs, where they start, leave a gap no walking jump crosses.
            h.assertTrue(Math.hypot(FeetUpRooms.HELP_A_FAR.getX()-(-9),FeetUpRooms.HELP_A_FAR.getZ()-(-1))>3.05,"the armchair starts too far from the mantel");
            // The account never reads the reader.
            var own=new net.minecraft.nbt.CompoundTag();own.putBoolean("Read_Source",true);own.putInt(FeetUp.RUN_TOUCHES,2);own.putInt(FeetUp.ATTEMPTS,1);own.putBoolean(FeetUp.TOOK_RAIL,true);own.putBoolean(FeetUp.OPENED_HATCH,true);own.putBoolean(FeetUp.PULLED_UP,true);var account=FeetUpTexts.account(own);
            h.assertTrue(account.startsWith("The rules were on the hall table")&&account.contains("The floor had me twice")&&account.contains("along the rail")&&account.contains("whispered where I had gone wrong")&&account.contains("The ladder was up.")&&account.endsWith("the way the rules said."),"the account follows the run: "+account);
            for(String area:List.of("front","hall","dining","kitchen","landing","rail","long_way","boards",""))h.assertTrue(FeetUpTexts.hint(area).endsWith("."),"a whisper for every part of the house: "+area);
            var words=new HashSet<>(Arrays.asList(account.toLowerCase(Locale.ROOT).split("[^a-z]+")));
            for(String word:List.of("boy","girl","young","old","white","black","brown","red","blue","green"))h.assertTrue(!words.contains(word),"the account never reads the reader or names a colour: "+word);
            try{ArchitectureTests.export(l,b,P);}catch(Exception e){throw new IllegalStateException(e);}
            h.succeed();
        });
    }

    @GameTest(template="empty",batch="feet_up_count",timeoutTicks=2400)
    public static void theGameIsOnFromTheBigChairAFootOnTheFloorCountsAndThreeAreOut(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;ServerPlayer[] p={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{p[0]=f.player("feet_up_reader",P);p[0].setNoGravity(false);f.at(p[0],P,.5,0,-1.5);p[0].setOnGround(true);body(h,p[0]);})
        .thenIdle(10).thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(!own.getBoolean(FeetUp.STARTED)&&own.getInt(FeetUp.RUN_TOUCHES)==0,"before the big chair the hall floor is only a floor");moveTo(f,p[0],FeetUpRooms.BIG_CHAIR);})
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getBoolean(FeetUp.STARTED),"on the big chair the game is on"))
        .thenExecute(()->{moveTo(f,p[0],new BlockPos(-5,-1,-5));p[0].setOnGround(true);})
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getInt(FeetUp.RUN_TOUCHES)==1,"a foot on the floor counts once"))
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getBoolean(FeetUp.MOVED)&&p[0].position().distanceTo(FeetUpRooms.standing(l,b,FeetUpRooms.BIG_CHAIR))<.5,"a beat later the reader is back on their base"))
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getInt(FeetUp.BEAT)==0,"and the beat is over"))
        .thenExecute(()->{moveTo(f,p[0],new BlockPos(-5,-1,-5));})
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getInt(FeetUp.RUN_TOUCHES)==2&&f.own(p[0],P).getInt(FeetUp.BEAT)==0,"two"))
        .thenExecute(()->{moveTo(f,p[0],new BlockPos(-5,-1,-5));})
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getInt(FeetUp.OUT_AT)>0,"three, and the reader is out"))
        .thenExecute(()->{h.assertTrue(l.getBlockState(b.offset(FeetUpRooms.PARLOUR_DOOR)).getValue(DoorBlock.OPEN),"the parlour door is thrown open");
            h.assertTrue(f.own(p[0],P).getString(FeetUp.HINT).equals("front"),"the whisper will be about where the reader fell from: "+f.own(p[0],P).getString(FeetUp.HINT));
            var lamp=l.getBlockState(b.offset(-2,1,-1));h.assertTrue(FeetUpBlock.is(lamp,FeetUpBlock.Kind.LAMP)&&lamp.getValue(FeetUpBlock.STAGE)==1,"the lamps go down");})
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getInt(FeetUp.OUT_AT)==0&&!f.own(p[0],P).getBoolean(FeetUp.STARTED),"then the attempt is over"))
        .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getInt(FeetUp.ATTEMPTS)==1&&own.getInt(FeetUp.RUN_TOUCHES)==0&&p[0].position().distanceTo(new Vec3(b.getX()+.5,b.getY(),b.getZ()-.5))<.6,"at the front door with the count at nothing");
            h.assertTrue(!l.getBlockState(b.offset(FeetUpRooms.PARLOUR_DOOR)).getValue(DoorBlock.OPEN)&&l.getBlockState(b.offset(-2,1,-1)).getValue(FeetUpBlock.STAGE)==0,"the door shuts and the lamps come back");h.succeed();});
    }

    @GameTest(template="empty",batch="feet_up_chairs",timeoutTicks=2400)
    public static void theChairsComeOnlyWhileNoCameraSeesThem(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;ServerPlayer[] p={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{p[0]=stand(f,"feet_up_looker",new BlockPos(-9,2,-1));f.look(p[0],b.offset(FeetUpRooms.HELP_A_FAR));})
        .thenIdle(FeetUp.HELP_UNSEEN*2).thenExecute(()->{h.assertTrue(l.getBlockState(b.offset(FeetUpRooms.HELP_A_FAR)).equals(FeetUpRooms.helperState())&&l.getBlockState(b.offset(FeetUpRooms.HELP_A_NEAR)).isAir(),"watched, the armchair stays where it is");
            // Then the reader turns to the chimney breast and looks up at the ceiling over the mantel: the chair is behind them.
            p[0].setYRot(90);p[0].setYHeadRot(90);p[0].setXRot(-60);})
        .thenWaitUntil(()->h.assertTrue(l.getBlockState(b.offset(FeetUpRooms.HELP_A_NEAR)).equals(FeetUpRooms.helperState())&&l.getBlockState(b.offset(FeetUpRooms.HELP_A_FAR)).isAir(),"unseen, it comes a cell closer and stops"))
        .thenExecute(()->{h.assertTrue(FeetUp.seen(l,Vec3.atCenterOf(b.offset(-9,5,-1))),"the ceiling the reader looks up at is seen");
            // Gone, the house is set for the next game: the chair back where it started.
            p[0].teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+1,f.origin.getZ()+.5,0,0);})
        .thenWaitUntil(()->h.assertTrue(l.getBlockState(b.offset(FeetUpRooms.HELP_A_FAR)).equals(FeetUpRooms.helperState())&&l.getBlockState(b.offset(FeetUpRooms.HELP_A_NEAR)).isAir(),"an empty house puts the chair back"))
        .thenExecute(h::succeed);
    }

    @GameTest(template="empty",batch="feet_up_boards",timeoutTicks=2400)
    public static void aLooseBoardGoesUnderAReaderLiesBelowAndComesBackOnlyUnseen(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;ServerPlayer[] p={null,null};var board=b.offset(0,5,-6);var debris=b.offset(0,0,-6);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{h.assertTrue(FeetUpBlock.is(l.getBlockState(board),FeetUpBlock.Kind.LOOSE_BOARD),"the upstairs hall is loose boards");
            // A friend on the press watches the board the whole time.
            p[1]=stand(f,"feet_up_watcher",FeetUpRooms.PRESS_TOP);f.look(p[1],board);
            p[0]=stand(f,"feet_up_boarder",new BlockPos(0,5,-6));})
        .thenWaitUntil(()->h.assertTrue(l.getBlockState(board).isAir(),"half a second under a reader and the board goes"))
        .thenWaitUntil(()->h.assertTrue(l.getEntitiesOfClass(FallingBlockEntity.class,FeetUpRooms.bounds(b)).isEmpty()&&FeetUpBlock.is(l.getBlockState(debris),FeetUpBlock.Kind.LOOSE_BOARD),"it lies on the hall floor below"))
        .thenExecute(()->{h.assertTrue(FeetUpRooms.floor(l,b,debris)&&!FeetUpRooms.floor(l,b,b.offset(1,5,-6))&&l.getBlockState(debris).getValue(FeetUpBlock.STAGE)==1,"debris downstairs lies flat and is floor; a board upstairs is not");
            h.assertTrue(p[0].getY()<b.getY()+5,"the reader came down with it");})
        // The fall counted, and the reader is back on their base.
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getInt(FeetUp.RUN_TOUCHES)==1&&f.own(p[0],P).getBoolean(FeetUp.FELL_BOARDS)&&f.own(p[0],P).getInt(FeetUp.BEAT)==0,"coming down counts, and the beat is over"))
        .thenIdle(20).thenExecute(()->{h.assertTrue(l.getBlockState(board).isAir(),"while the friend on the press looks at the gap it stays");
            // The friend goes; nobody sees the gap or the board below.
            p[1].teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+1,f.origin.getZ()+.5,0,0);})
        .thenWaitUntil(()->h.assertTrue(FeetUpBlock.is(l.getBlockState(board),FeetUpBlock.Kind.LOOSE_BOARD)&&l.getBlockState(board).getValue(FeetUpBlock.STAGE)==0&&!FeetUpBlock.is(l.getBlockState(debris),FeetUpBlock.Kind.LOOSE_BOARD),"unseen, the board comes back and the debris goes"))
        .thenExecute(h::succeed);
    }

    @GameTest(template="empty",batch="feet_up_fan",timeoutTicks=2400)
    public static void theFanKnocksAStandingReaderOffTheTableAndSparesOneWhoKeepsLow(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;ServerPlayer[] p={null,null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{p[0]=stand(f,"feet_up_tall",new BlockPos(8,0,-4));p[1]=stand(f,"feet_up_low",new BlockPos(6,0,-4));p[1].setShiftKeyDown(true);p[1].setPose(net.minecraft.world.entity.Pose.CROUCHING);})
        .thenWaitUntil(()->h.assertTrue(Math.hypot(p[0].getX()-(b.getX()+8.5),p[0].getZ()-(b.getZ()-3.5))>.3||p[0].getY()<b.getY()+.8,"within a turn of the blades the standing reader is knocked off"))
        .thenExecute(()->{h.assertTrue(Math.hypot(p[1].getX()-(b.getX()+6.5),p[1].getZ()-(b.getZ()-3.5))<.2,"the one who keeps low is under them");h.succeed();});
    }

    @GameTest(template="empty",batch="feet_up_lift",timeoutTicks=2400)
    public static void theDumbwaiterClimbsWhenItsRopeIsPulledAndCarriesWhoeverStandsInIt(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;ServerPlayer[] p={null};var low=new BlockPos(FeetUpRooms.SHAFT_X,FeetUpRooms.CAGE_LOW,FeetUpRooms.SHAFT_Z);var high=new BlockPos(FeetUpRooms.SHAFT_X,FeetUpRooms.CAGE_HIGH,FeetUpRooms.SHAFT_Z);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{h.assertTrue(FeetUpBlock.is(l.getBlockState(b.offset(low)),FeetUpBlock.Kind.CAGE),"the cage rests at the bottom of its travel");p[0]=stand(f,"feet_up_rider",low);
            h.assertTrue(FeetUp.click(p[0],b,low,f.own(p[0],P)),"a hand on the cage pulls the rope");})
        .thenWaitUntil(()->h.assertTrue(FeetUpBlock.is(l.getBlockState(b.offset(high)),FeetUpBlock.Kind.CAGE)&&l.getBlockState(b.offset(low)).isAir(),"it climbs to the landing"))
        .thenExecute(()->{h.assertTrue(Math.abs(p[0].getY()-(b.getY()+FeetUpRooms.CAGE_HIGH+1))<.2,"with its rider: "+(p[0].getY()-b.getY()));moveTo(f,p[0],new BlockPos(2,6,-18));})
        .thenWaitUntil(()->h.assertTrue(FeetUpBlock.is(l.getBlockState(b.offset(low)),FeetUpBlock.Kind.CAGE),"left empty, it comes back down"))
        .thenExecute(h::succeed);
    }

    /**
     * 0.4.851: the way over the furniture under a player's own keys ({@link Leap}), from inside the front door to the attic's far door, over the footings of the route that lead on. Two stretches of it only lead back again, and
     * are left out: round by the shelf over the fire, and out to the window seat, which has a case of its own ({@link #offTheWindowSeat}).
     */
    private static Leap overTheFurniture(GameTestHelper h,LiteraryTests.Fixture f,LabyrinthPlace place,ServerPlayer p){
        var l=f.in;var b=f.base(place);var way=new Leap(p,b).asLongAs(()->f.own(p,place).getInt(FeetUp.RUN_TOUCHES)==0,"a foot on the floor");
        // Over the hall's own floor to the big chair, while there is one; by the stool and the table where there is none.
        if(place==L)way.to(.5,.56,-2.5).to(.5,1,-4.4).walk(-.5,1,-4.5).walk(-1.5,.56,-4.5).to(-3.4,.75,-4.5);
        else way.walk(-1,0,-2.8).walk(-2.5,0,-3.4).walk(-2.5,0,-4.5).walk(-3.4,.5,-4.5);
        // The bench, the table, the stool and the dining chair; along the table, low under the fan; and on the sideboard, with their back to it, until the chair in the corner has come.
        way.to(-1.5,.56,-4.5).walk(-.5,1,-4.5).walk(.5,1,-4.5).walk(1.5,.56,-4.5).walk(2.4,.56,-4.5).to(4.4,.78,-4.5).ducking(5.6,1,-3.5).stooped(10.2,1,-3.5)
            .until(()->!l.getBlockState(b.offset(FeetUpRooms.HELP_B_NEAR)).isAir(),12,1.5,-3.5);
        // Over its back onto it, onto the radiator and along it to its near end, and around the corner of the wall by the stool in the arch to the kitchen table.
        way.to(10.5,.78,-6.5).walk(10.6,.56,-6.85).to(8.5,.88,-7.55).walk(8,.88,-7.55).to(7.5,.56,-8.5).to(7.5,1,-9.4);
        // The counters, over the stove, the refrigerator and the pots, to the cage; a hand on it, and up.
        way.walk(8.5,1,-10.5).to(10.5,.94,-11.5).walk(10.5,.94,-12.55).to(10.5,.94,-14.6,1.9).walk(10.5,.94,-16.5).to(10.5,2,-17.4).to(9.5,2.75,-17.5).walk(4.5,2.75,-17.5).walk(3.5,3,-17.5)
            .and(()->Hand.on(h,p,b.offset(FeetUpRooms.SHAFT_X,FeetUpRooms.CAGE_LOW,FeetUpRooms.SHAFT_Z),"the cage's rope")).until(()->p.getY()-b.getY()>FeetUpRooms.CAGE_HIGH+.9,1,7,-17.5);
        // Out of the shaft onto the trunk, the plant stand, along the rail and the boards without a stop, the chair by the press, and the press; a hand on the catch, and up the ladder.
        way.to(2.4,7,-17.5).to(2.5,6.44,-15.5).to(2.5,6.5,-13.6).walk(2.5,6.5,-10).walk(1.8,6,-4.75).to(1.5,6.78,-3.6,2).walk(1.68,7,-3.5).to(2.5,8,-3.5)
            .and(()->Hand.on(h,p,b.offset(FeetUpRooms.HATCH),"the hatch's catch")).climb(2.5,10.4,-1.5,new Vec3(1,0,0));
        // Through the attic, round what stands in the middle of it.
        return way.walk(1.4,11,-1.5).walk(3.5,11,-5).walk(3.5,11,-25.5).walk(.5,11,-25.5);
    }
    /** At the far end of it: the game won without a touch, and the door there within reach. */
    private static void upThere(GameTestHelper h,LiteraryTests.Fixture f,LabyrinthPlace place,ServerPlayer p){
        var own=f.own(p,place);h.assertTrue(own.getBoolean(FeetUp.FINISHED)&&own.getBoolean(FeetUp.CLEAN),"in the attic the game is won, and without a touch");
        h.assertTrue(place!=L||PuzzleRooms.solved(f.data(),L),"which solves the house later");
        h.assertTrue(Hand.reaches(p,f.base(place).offset(0,FeetUpRooms.ATTIC,FeetUpRooms.Z0-1)),"and the door at its far end is within reach");
    }
    private static ServerPlayer atTheFrontDoor(LiteraryTests.Fixture f,String name,LabyrinthPlace place){
        var p=f.player(name,place);if(place==L)FeetUp.onArrive(p,L);var b=f.base(place);
        p.setNoGravity(false);p.teleportTo(f.in,b.getX()+.5,b.getY(),b.getZ()-.5,180,0);p.connection.resetPosition();p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);p.fallDistance=0;return p;
    }
    /** 0.4.851: no case had gone this way. The dumbwaiter's sets its rider down on the trunk beside it, and that had hidden that the wall closed over the shaft two blocks above the cage, with no room to jump out onto the trunk. */
    @GameTest(template="empty",batch="feet_up_whole_way",timeoutTicks=2400)
    public static void aReadersOwnBodyGoesOverTheFurnitureFromTheFrontDoorToTheAttic(GameTestHelper h){
        var f=fixture(h);ServerPlayer[] p={null};
        Leap.walk(h,h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident")),"over the furniture",()->overTheFurniture(h,f,P,p[0]=atTheFrontDoor(f,"feet_up_leaper",P)))
            .thenExecute(()->upThere(h,f,P,p[0])).thenSucceed();
    }

    @GameTest(template="empty",batch="feet_up_attic",timeoutTicks=2400)
    public static void theHatchOpensOnlyFromThePressAndTheAtticEndsTheGameWithTheAccount(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;ServerPlayer[] p={null,null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{p[0]=stand(f,"feet_up_climber",FeetUpRooms.PRESS_TOP);f.source(p[0],P);p[0].closeContainer();moveTo(f,p[0],FeetUpRooms.PRESS_TOP);p[1]=stand(f,"feet_up_short",new BlockPos(2,5,-2));
            h.assertTrue(FeetUp.click(p[1],b,FeetUpRooms.HATCH,f.own(p[1],P))&&!l.getBlockState(b.offset(FeetUpRooms.HATCH)).getValue(TrapDoorBlock.OPEN),"from the boards the catch is out of reach");
            boolean gave=FeetUp.click(p[0],b,FeetUpRooms.HATCH,f.own(p[0],P));
            h.assertTrue(gave&&l.getBlockState(b.offset(FeetUpRooms.HATCH)).getValue(TrapDoorBlock.OPEN),"from the press it gives: handled "+gave+", eye "+(p[0].getEyeY()-b.getY())+", feet "+(p[0].getY()-b.getY())+", "+l.getBlockState(b.offset(FeetUpRooms.HATCH)));
            for(int y=FeetUpRooms.LADDER_Y0;y<=FeetUpRooms.LADDER_Y1;y++)h.assertTrue(l.getBlockState(b.offset(FeetUpRooms.HATCH.getX(),y,FeetUpRooms.HATCH.getZ())).is(Blocks.LADDER),"and the ladder comes down the wall");
            // The one who climbs: the game is on for them, a touch counted, then the attic.
            var own=f.own(p[0],P);own.putBoolean(FeetUp.STARTED,true);own.putInt(FeetUp.BASE,4);own.putInt(FeetUp.RUN_TOUCHES,1);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,own);
            moveTo(f,p[0],new BlockPos(1,10,-3));})
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getBoolean(FeetUp.FINISHED)&&f.own(p[0],P).getBoolean("Ready"),"the attic ends the game and the account is ready"))
        .thenExecute(()->{var own=f.own(p[0],P);h.assertTrue(own.getInt(FeetUp.RUNS)==1&&own.getInt(FeetUp.BEST)==1&&!own.getBoolean(FeetUp.CLEAN),"the tally keeps the run: one touch, not clean");
            h.assertTrue(!WitnessAccount.has(f.data(),p[0].getUUID(),WitnessAccount.Story.FEET_UP),"nothing is resolved until the account is read");
            f.read(p[0],P,LiteraryRooms.ending(P));})
        .thenWaitUntil(()->h.assertTrue(WitnessAccount.has(f.data(),p[0].getUUID(),WitnessAccount.Story.FEET_UP)&&f.own(p[0],P).getBoolean("Completed"),"reading the account resolves it for this reader"))
        .thenExecute(()->{p[0].closeContainer();h.assertTrue(!WitnessAccount.has(f.data(),p[1].getUUID(),WitnessAccount.Story.FEET_UP)&&!f.own(p[1],P).getBoolean(FeetUp.FINISHED),"the other reader's game is their own");
            // Both gone: the hatch is shut and the ladder up for the next game.
            for(var q:p)q.teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+1,f.origin.getZ()+.5,0,0);})
        .thenWaitUntil(()->h.assertTrue(!l.getBlockState(b.offset(FeetUpRooms.HATCH)).getValue(TrapDoorBlock.OPEN)&&l.getBlockState(b.offset(FeetUpRooms.HATCH.getX(),FeetUpRooms.LADDER_Y0,FeetUpRooms.HATCH.getZ())).isAir(),"an empty house pulls the ladder up"))
        .thenExecute(h::succeed);
    }

    /** 0.4.200: up first with a friend still below, the ladder is left down; the last one up pulls it up. Each account says which. */
    @GameTest(template="empty",batch="feet_up_coop",timeoutTicks=2400)
    public static void theFirstUpLeavesTheLadderDownForWhoeverIsStillBelowAndTheLastPullsItUp(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;ServerPlayer[] p={null,null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{p[0]=stand(f,"feet_up_first",FeetUpRooms.PRESS_TOP);p[1]=stand(f,"feet_up_second",FeetUpRooms.SIDEBOARD);
            for(var q:p){var own=f.own(q,P);own.putBoolean(FeetUp.STARTED,true);own.putInt(FeetUp.BASE,q==p[0]?4:1);LiteraryVignettes.save(f.data(),q.getUUID(),P,own);}
            var own=f.own(p[0],P);h.assertTrue(FeetUp.click(p[0],b,FeetUpRooms.HATCH,own)&&l.getBlockState(b.offset(FeetUpRooms.HATCH)).getValue(TrapDoorBlock.OPEN),"the first reaches the catch from the press");
            LiteraryVignettes.save(f.data(),p[0].getUUID(),P,own);moveTo(f,p[0],new BlockPos(1,10,-20));})
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getBoolean(FeetUp.FINISHED),"the first is up"))
        .thenExecute(()->{var own=f.own(p[0],P);var text=FeetUpTexts.account(own);
            h.assertTrue(own.getBoolean(FeetUp.LEFT_DOWN)&&!own.getBoolean(FeetUp.PULLED_UP)&&l.getBlockState(b.offset(FeetUpRooms.HATCH)).getValue(TrapDoorBlock.OPEN),"with a friend still below, the ladder is left down");
            h.assertTrue(text.contains("The ladder was up.")&&text.contains("so I left the ladder down"),"and the first account says so: "+text);
            h.assertTrue(!f.own(p[1],P).getBoolean(FeetUp.FINISHED)&&f.own(p[1],P).getBoolean(FeetUp.STARTED),"the friend's game goes on");
            moveTo(f,p[1],new BlockPos(5,10,-20));})
        .thenWaitUntil(()->h.assertTrue(f.own(p[1],P).getBoolean(FeetUp.FINISHED),"the second is up"))
        .thenExecute(()->{var own=f.own(p[1],P);var text=FeetUpTexts.account(own);
            h.assertTrue(own.getBoolean(FeetUp.PULLED_UP)&&!own.getBoolean(FeetUp.LEFT_DOWN)&&!l.getBlockState(b.offset(FeetUpRooms.HATCH)).getValue(TrapDoorBlock.OPEN)
                &&l.getBlockState(b.offset(FeetUpRooms.HATCH.getX(),FeetUpRooms.LADDER_Y0,FeetUpRooms.HATCH.getZ())).isAir(),"the last one up pulls the ladder up");
            h.assertTrue(text.contains("already down when I got there")&&text.endsWith("the way the rules said."),"and the second account follows: "+text);
            // Each comes through for themselves, and their accounts close on who was ahead of them and who was still below.
            var together=SharedVignettes.together(P);h.assertTrue(together!=null&&SharedVignettes.drafted(P)==null&&SharedVignettes.followable(P),"friends go in together, and each keeps off the floor for themselves");
            h.assertTrue(together.coda("reached_the_attic",List.of("feet_up_first"),List.of()).startsWith("feet_up_first had reached the attic before me")
                &&together.coda("reached_the_attic",List.of(),List.of("feet_up_second")).equals("feet_up_second was still on the furniture below when I reached the attic, so I left the ladder down."),"the closing lines name the party");
            // Finished, the house is a passage: the floor counts nothing for them.
            moveTo(f,p[1],new BlockPos(-5,-1,-5));})
        .thenIdle(10).thenExecute(()->{h.assertTrue(f.own(p[1],P).getInt(FeetUp.RUN_TOUCHES)==0&&f.own(p[1],P).getInt(FeetUp.OUT_AT)==0,"a finished reader walks the floor uncounted");h.succeed();});
    }

    /** 0.4.200: a friend put out darkens the house for everyone, but only while they are out, and their count is their own. */
    @GameTest(template="empty",batch="feet_up_dark",timeoutTicks=2400)
    public static void aFriendPutOutDarkensTheHouseForEveryoneOnlyWhileTheyAreOut(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;ServerPlayer[] p={null,null};var lamp=b.offset(-2,1,-1);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{p[0]=stand(f,"feet_up_falling",FeetUpRooms.BIG_CHAIR);p[1]=stand(f,"feet_up_watching",FeetUpRooms.SIDEBOARD);
            var own=f.own(p[0],P);own.putBoolean(FeetUp.STARTED,true);own.putInt(FeetUp.RUN_TOUCHES,2);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,own);
            var other=f.own(p[1],P);other.putBoolean(FeetUp.STARTED,true);other.putInt(FeetUp.BASE,1);LiteraryVignettes.save(f.data(),p[1].getUUID(),P,other);})
        .thenIdle(5).thenExecute(()->moveTo(f,p[0],new BlockPos(-5,-1,-5)))
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],P).getInt(FeetUp.OUT_AT)>0,"the third touch puts the one reader out"))
        .thenExecute(()->{h.assertTrue(l.getBlockState(lamp).getValue(FeetUpBlock.STAGE)==1&&l.getBlockState(b.offset(FeetUpRooms.PARLOUR_DOOR)).getValue(DoorBlock.OPEN),"the lamps go down and the door opens for everyone in the house");
            h.assertTrue(f.own(p[1],P).getInt(FeetUp.RUN_TOUCHES)==0&&f.own(p[1],P).getBoolean(FeetUp.STARTED),"the friend's count is untouched");
            // The one who was put out walks away before the footsteps arrive.
            p[0].teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+1,f.origin.getZ()+.5,0,0);})
        .thenWaitUntil(()->h.assertTrue(l.getBlockState(lamp).getValue(FeetUpBlock.STAGE)==0&&!l.getBlockState(b.offset(FeetUpRooms.PARLOUR_DOOR)).getValue(DoorBlock.OPEN),"with nobody out in it, the house is lit again for the one still playing"))
        .thenExecute(()->{h.assertTrue(f.own(p[1],P).getBoolean(FeetUp.STARTED)&&f.own(p[1],P).getInt(FeetUp.BASE)==1,"and that game goes on where it was");h.succeed();});
    }

    // ------------------------------------------------------------------------------------------------ 0.4.383
    private static final LabyrinthPlace L=LabyrinthPlace.FEET_UP_LATER;
    @AfterBatch(batch="feet_up_later_house") public static void laterHouseDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_later_dark") public static void laterDarkDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_later_attic") public static void laterAtticDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_chalk") public static void chalkDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_later_whole_way") public static void laterWholeWayDone(ServerLevel l){close();}
    /** The house later, built as the labyrinth builds it (a gray room, not through the literary rooms), its doors registered. */
    private static LiteraryTests.Fixture later(GameTestHelper h){
        FeetUp.clearAll();var f=new LiteraryTests.Fixture(h);active=f;later(f);return f;
    }
    private static void later(LiteraryTests.Fixture f){
        var b=f.base(L);FeetUpRooms.buildLaterPlace(f.in,b);LabyrinthBuilder.registerDoors(f.data(),L,b);f.built.add(L);f.chunks.hold(f.in,FeetUpRooms.bounds(b,L).inflate(4));
    }
    private static ServerPlayer standLater(LiteraryTests.Fixture f,String name,BlockPos rel){
        var p=f.player(name,L);FeetUp.onArrive(p,L);var at=FeetUpRooms.standing(f.in,f.base(L),rel);
        p.setNoGravity(false);p.teleportTo(f.in,at.x,at.y,at.z,0,0);p.connection.resetPosition();p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);p.fallDistance=0;body(f.h,p);return p;
    }
    private static void moveLater(LiteraryTests.Fixture f,ServerPlayer p,BlockPos rel){var at=FeetUpRooms.standing(f.in,f.base(L),rel);p.teleportTo(f.in,at.x,at.y,at.z,p.getYRot(),p.getXRot());p.connection.resetPosition();p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;}

    /** 0.4.383: the same house later, every floor gone over the dark, every footing where it was, and nobody's but its own. */
    @GameTest(template="empty",batch="feet_up_later_house",timeoutTicks=2400)
    public static void theHouseLaterHasNoFloorsAndTheSameWayUp(GameTestHelper h){
        var f=later(h);var b=f.base(L);var l=f.in;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident")).thenExecute(()->{
            var q=PuzzleRooms.Puzzle.of(L);
            h.assertTrue(q!=null&&q.deep&&q.family==PuzzleRooms.Family.FEET&&q.builtOn().equals(List.of(P))&&L.kind()==LabyrinthPlace.Kind.GRAY&&L.authored()&&WitnessAccount.Story.of(L.id())==null,"a deep puzzle room built on the first house, and no story");
            var far=L.doors().stream().filter(d->d.name().equals("far")).findFirst().orElseThrow();
            h.assertTrue(f.data().door(L.doorId(far))!=null&&far.rel().equals(new BlockPos(0,FeetUpRooms.ATTIC,FeetUpRooms.Z0-1)),"the way on is at the attic's gable");
            // No floor anywhere but the doormat inside the front door: the ground floor, the stair and the first floor's boards are gone.
            int dark=0;
            for(int x=FeetUpRooms.X0;x<=FeetUpRooms.X1;x++)for(int z=FeetUpRooms.Z0;z<=0;z++)for(int y=FeetUpRooms.PIT;y<=9;y++){
                var at=new BlockPos(x,y,z);var s=l.getBlockState(b.offset(at));
                if(s.is(FeetUpRegistry.material("under"))){dark++;continue;}
                if(s.is(Blocks.DARK_OAK_STAIRS))h.fail("a stair tread is left at "+at);
                if(s.is(FeetUpRegistry.material("hall_tile"))&&z<-1)h.fail("a hall tile is left past the doormat at "+at);
                if(s.is(FeetUpRegistry.material("floor"))&&l.getBlockState(b.offset(at.above())).isAir())h.fail("a floorboard is left under a room at "+at);
                if(y==5&&FeetUpBlock.is(s,FeetUpBlock.Kind.LOOSE_BOARD)&&!FeetUpRooms.ROUTE.contains(at)&&!FeetUpRooms.LONG_WAY.contains(at))h.fail("a loose board off the way up at "+at);
                if(y==5&&s.is(FeetUpRegistry.material("board"))&&l.getBlockState(b.offset(at.above())).isAir())h.fail("a board that holds is left under a room at "+at);
            }
            h.assertTrue(dark>300,"the dark lies under every room: "+dark);
            h.assertTrue(l.getBlockState(b.offset(0,-1,-1)).is(FeetUpRegistry.material("hall_tile"))&&l.getBlockState(b.offset(0,-1,0)).is(FeetUpRegistry.material("hall_tile")),"the doormat is still inside the door");
            // Nothing is lit; the fire is cold; the parlour stands open; the jar is empty.
            for(var at:BlockPos.betweenClosed(b.offset(FeetUpRooms.X0,0,FeetUpRooms.Z0),b.offset(FeetUpRooms.X1,FeetUpRooms.ROOF-1,0))){var s=l.getBlockState(at);
                if(s.is(FeetUpRegistry.FITTING.get())){var k=s.getValue(FeetUpBlock.KIND);int st=s.getValue(FeetUpBlock.STAGE);
                    h.assertTrue(!((k==FeetUpBlock.Kind.LAMP||k==FeetUpBlock.Kind.CEILING_LIGHT)&&st==0)&&!(k==FeetUpBlock.Kind.FLOOR_LAMP&&st==1),"a lamp is lit in the house later at "+at.subtract(b));}}
            var fire=l.getBlockState(b.offset(FeetUpRooms.FIRE));h.assertTrue(fire.is(Blocks.CAMPFIRE)&&!fire.getValue(CampfireBlock.LIT),"the fire is cold");
            h.assertTrue(l.getBlockState(b.offset(FeetUpRooms.PARLOUR_DOOR)).getValue(DoorBlock.OPEN),"the parlour stands open");
            var jar=l.getBlockState(b.offset(FeetUpRooms.CHALK_JAR_AT));h.assertTrue(FeetUpBlock.is(jar,FeetUpBlock.Kind.CHALK_JAR)&&jar.getValue(FeetUpBlock.STAGE)==1,"the jar in the attic is empty");
            // Every footing hangs where it stood, and the way up is the same: from the doormat, the stool and the table to the big chair, then on.
            chairsNear(l,b);footings(h,l,b,List.of(FeetUpRooms.LATER_START,FeetUpRooms.ROUTE,FeetUpRooms.LONG_WAY));
            // Offered only to a reader who reached the first house's attic, once someone has, deep in the House.
            var reader=UUID.randomUUID();var d=f.data();int deep=LabyrinthPacing.STRANGE_DEPTH+4;
            WitnessAccount.resolve(d,reader,WitnessAccount.Story.CHILD_ROOM,"test");PuzzleRooms.markSolved(d,P);
            h.assertTrue(PuzzleRooms.weight(d,reader,L,deep)==0,"never to a reader who has not been up the first house");
            var own=LiteraryVignettes.personal(d,reader,P);own.putBoolean(FeetUp.FINISHED,true);LiteraryVignettes.save(d,reader,P,own);
            h.assertTrue(PuzzleRooms.weight(d,reader,L,deep)>0&&PuzzleRooms.weight(d,reader,L,LabyrinthPacing.STRANGE_DEPTH-1)==0,"to one who has, and only deep");
            try{ArchitectureTests.export(l,b,L);}catch(Exception e){throw new IllegalStateException(e);}
            h.succeed();
        });
    }

    /** 0.4.851: the same leaps lead up through the house later, from the doormat, over no floor at all. This one is as it was built before that, the wall closed over its shaft, which is opened once somebody has come. */
    @GameTest(template="empty",batch="feet_up_later_whole_way",timeoutTicks=2400)
    public static void theSameLeapsLeadUpThroughTheHouseLaterAndOneThatStoodBefore(GameTestHelper h){
        var f=later(h);var b=f.base(L);ServerPlayer[] p={null};
        Leap.walk(h,h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident")),"over what is left of the furniture",()->{
            asItStood(f.in,b);for(int y=8;y<=9;y++)f.in.setBlock(b.offset(FeetUpRooms.SHAFT_X,y,FeetUpRooms.SHAFT_Z),FeetUpRegistry.material("paper").defaultBlockState(),3);
            return overTheFurniture(h,f,L,p[0]=atTheFrontDoor(f,"later_leaper",L));}).thenExecute(()->upThere(h,f,L,p[0])).thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ 0.4.851: at a walk
    @AfterBatch(batch="feet_up_at_a_walk") public static void atAWalkDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_window_seat") public static void windowSeatDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_later_window_seat") public static void laterWindowSeatDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_before") public static void beforeDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_in_the_way") public static void inTheWayDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_left_there") public static void leftThereDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_drawn_on") public static void drawnOnDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_in_sight") public static void inSightDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_past_the_fan") public static void pastTheFanDone(ServerLevel l){close();}
    /** The height one stands at in the middle of a piece: on a chair's seat, not on its back. */
    private static double seat(ServerLevel l,BlockPos at){var s=l.getBlockState(at).getCollisionShape(l,at);double middle=s.max(Direction.Axis.Y,.5,.5);return at.getY()+(middle>0?middle:s.max(Direction.Axis.Y));}
    /** Everywhere a body can stand on a piece at that height, two pixels from one spot to the next; and the middle of it. */
    private static List<Vec3> spots(ServerLevel l,ServerPlayer p,BlockPos at){return spots(l,p,at,seat(l,at));}
    private static List<Vec3> spots(ServerLevel l,ServerPlayer p,BlockPos at,double y){
        var out=new ArrayList<Vec3>();
        for(double x=-.25;x<=1.25;x+=.125)for(double z=-.25;z<=1.25;z+=.125){
            var spot=new Vec3(at.getX()+x,y,at.getZ()+z);var body=p.getDimensions(Pose.STANDING).makeBoundingBox(spot).deflate(1e-6);if(l.noCollision(p,body)&&!l.noCollision(p,body.move(0,-.01,0)))out.add(spot);
        }
        return out;
    }
    private static Vec3 middle(ServerLevel l,ServerPlayer p,BlockPos at){var spots=spots(l,p,at);var sum=Vec3.ZERO;for(var spot:spots)sum=sum.add(spot);return sum.scale(1D/spots.size());}
    private static void put(ServerLevel l,ServerPlayer p,Vec3 spot){p.setNoGravity(false);p.teleportTo(l,spot.x,spot.y,spot.z,0,0);p.connection.resetPosition();p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);p.fallDistance=0;}
    /**
     * From how many of the spots it can stand on there, and of how many, a reader's own body gets from one footing to another at a walk. It goes straight at the middle of the other and jumps a tick before the last possible one ({@link Leap}). A try
     * counts if it comes to stand there with nothing lower than the two under its feet on the way. None at all is a leap with nothing to spare, and not always one that nobody makes.
     */
    private static int[] atAWalk(ServerLevel l,BlockPos b,ServerPlayer p,BlockPos from,BlockPos to){
        double low=Math.min(seat(l,b.offset(from)),seat(l,b.offset(to)))-.3;var spots=spots(l,p,b.offset(from));var aim=middle(l,p,b.offset(to));int made=0;
        for(var spot:spots){
            put(l,p,spot);var way=new Leap(p,b).asLongAs(()->p.getY()>low,"down beside it").to(aim.x-b.getX(),aim.y-b.getY(),aim.z-b.getZ());while(!way.go());
            if(p.onGround()&&p.position().distanceTo(aim)<.5)made++;
        }
        return new int[]{made,spots.size()};
    }
    /**
     * The leaps of the route that are not made from most of them. Left out are footings side by side at one height, where one only walks; the cage, which climbs; and the leap down from the shelf over the fire to the chair that comes. Under the
     * first house's ceiling that one takes a sprint, or the jump at the very last moment, and nobody needs it: one goes back by the bookcase, the way one came.
     */
    private static List<String> notAtAWalk(ServerLevel l,BlockPos b,ServerPlayer p,String house){
        var out=new ArrayList<String>();int cage=FeetUpRooms.ROUTE.indexOf(new BlockPos(FeetUpRooms.SHAFT_X,FeetUpRooms.CAGE_HIGH,FeetUpRooms.SHAFT_Z));
        for(int i=1;i<FeetUpRooms.ROUTE.size();i++){
            var from=FeetUpRooms.ROUTE.get(i-1);var to=FeetUpRooms.ROUTE.get(i);
            if(from.distManhattan(to)==1&&seat(l,b.offset(from))==seat(l,b.offset(to))||i==cage||i==cage+1||to.equals(FeetUpRooms.HELP_A_NEAR))continue;
            var made=atAWalk(l,b,p,from,to);if(made[0]*2<=made[1])out.add("in the "+house+" house from "+from.toShortString()+" to "+to.toShortString()+" ("+made[0]+" of "+made[1]+")");
        }
        return out;
    }
    @GameTest(template="empty",batch="feet_up_at_a_walk",timeoutTicks=2400)
    public static void aReadersOwnBodyMakesTheLeapsOfTheRouteAtAWalkFromMostOfWhereItCanStand(GameTestHelper h){
        var f=fixture(h);later(f);var l=f.in;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"both houses are resident")).thenExecute(()->{
            var p=NativeTestPlayers.survival(h,"feet_up_walker");f.players.add(p);var not=new ArrayList<String>();
            for(var place:List.of(P,L)){chairsNear(l,f.base(place));not.addAll(notAtAWalk(l,f.base(place),p,place==P?"first":"later"));}
            h.assertTrue(not.isEmpty(),"no straight leap at a walk from most spots "+String.join("; ",not));h.succeed();
        });
    }
    /** Nor does it get to the radiator or the stool in the arch at a walk from the table, from the chairs along it or from the sideboard. The chairs stand clear of the fan, and would be a way past the second base. */
    @GameTest(template="empty",batch="feet_up_past_the_fan",timeoutTicks=2400)
    public static void neitherTheTableNorTheChairsAlongItLeadToTheArchAtAWalk(GameTestHelper h){
        var f=fixture(h);later(f);var l=f.in;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"both houses are resident")).thenExecute(()->{
            var p=NativeTestPlayers.survival(h,"feet_up_shortcut");f.players.add(p);var past=new ArrayList<String>();
            var table=new ArrayList<BlockPos>(List.of(FeetUpRooms.SIDEBOARD,new BlockPos(4,0,-5)));for(int x=5;x<=9;x++)for(int z=-5;z<=-4;z++)table.add(new BlockPos(x,0,z));
            for(var place:List.of(P,L)){var b=f.base(place);chairsNear(l,b);for(var to:List.of(FeetUpRooms.RADIATOR,FeetUpRooms.ARCH_STOOL))for(var from:table){
                var made=atAWalk(l,b,p,from,to);if(made[0]>0)past.add("in the "+(place==P?"first":"later")+" house from "+from.toShortString()+" to "+to.toShortString()+" ("+made[0]+" of "+made[1]+")");}}
            h.assertTrue(past.isEmpty(),"a leap past the sideboard at a walk "+String.join("; ",past));h.succeed();
        });
    }

    @AfterBatch(batch="feet_up_sitting") public static void sittingDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_seat_to_seat") public static void seatToSeatDone(ServerLevel l){close();}
    @AfterBatch(batch="feet_up_sitting_everywhere") public static void sittingEverywhereDone(ServerLevel l){close();}
    /** What a reader sits on, from the house's own corner; null while they are on their feet. */
    private static BlockPos seated(ServerPlayer p,BlockPos b){return p.getVehicle() instanceof SeatEntity s?s.support().subtract(b):null;}
    /** The keys let go, for a tick. */
    private static void still(ServerPlayer p){p.setShiftKeyDown(false);p.zza=0;p.xxa=0;p.setJumping(false);p.doTick();}
    /**
     * Whoever sits down is taken to the seat from as far off as their hand reaches, and gets up again there. While the game is on that is no way over a gap: a hand on the stool in the arch leaves whoever stands on a chair along the table
     * where they are. The chair under their feet they do sit down on. Before the game is on for somebody, and once it is over for them, they sit as everywhere.
     */
    @GameTest(template="empty",batch="feet_up_sitting",timeoutTicks=2400)
    public static void aHandOnASeatAcrossAGapCarriesNobodyOverItWhileTheGameIsOn(GameTestHelper h){
        var f=fixture(h);later(f);var l=f.in;ServerPlayer[] p={null};var chair=new BlockPos(5,0,-5);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"both houses are resident"));
        for(var place:List.of(L,P)){
            var b=f.base(place);var zero=Vec3.atLowerCornerOf(b);String house=place==P?"first":"later";var hall=place==P?new BlockPos(1,0,-5):new BlockPos(0,0,-3);
            // Low onto the back of the first chair along the table. The fan does not come that far.
            seq=Leap.walk(h,seq,"to the chairs along the table of the "+house+" house",()->{
                var q=p[0]=atTheFrontDoor(f,"feet_up_"+house+"_hand",place);q.getInventory().clearContent();var way=new Leap(q,b).asLongAs(()->f.own(q,place).getInt(FeetUp.RUN_TOUCHES)==0,"a foot on the floor");
                if(place==L)way.to(.5,.56,-2.5).to(.5,1,-4.4);else way.walk(-1,0,-2.8).walk(-2.5,0,-3.4).walk(-2.5,0,-4.5).walk(-3.4,.5,-4.5).to(-1.5,.56,-4.5).walk(-.5,1,-4.5).walk(.5,1,-4.5);
                return way.walk(1.5,.56,-4.5).walk(2.4,.56,-4.5).to(4.4,.78,-4.5).walk(5.5,.56,-4.4).stooped(5.66,1,-5.2);
            }).thenExecuteFor(5,()->still(p[0])).thenExecute(()->Hand.on(h,p[0],b.offset(FeetUpRooms.ARCH_STOOL),"the stool in the arch")).thenIdle(10).thenExecute(()->p[0].setShiftKeyDown(true)).thenIdle(2).thenExecuteFor(5,()->still(p[0]))
            .thenExecute(()->{
                var q=p[0];var own=f.own(q,place);
                h.assertTrue(q.getOnPos().equals(b.offset(chair)),"in the "+house+" house a hand on the stool in the arch leaves whoever stands on a chair along the table there, and does not carry them past the sideboard to "+q.position().subtract(zero)+", "+own.getInt(FeetUp.RUN_TOUCHES)+" touches");
                Hand.on(h,q,b.offset(chair),"the chair under their feet");h.assertTrue(chair.equals(seated(q,b)),"the chair under their feet they sit down on, not on "+seated(q,b));
                own.putBoolean(FeetUp.FINISHED,true);LiteraryVignettes.save(f.data(),q.getUUID(),place,own);
                put(l,q,zero.add(5.7,1,-5.1));Hand.on(h,q,b.offset(FeetUpRooms.ARCH_STOOL),"the stool in the arch");h.assertTrue(FeetUpRooms.ARCH_STOOL.equals(seated(q,b)),"once the game is over for them they sit down on it from there");
                var other=atTheFrontDoor(f,"feet_up_"+house+"_early",place);other.getInventory().clearContent();if(place==P)put(l,other,zero.add(.5,0,-1.5));
                Hand.on(h,other,b.offset(hall),"a stool in the hall");h.assertTrue(hall.equals(seated(other,b))&&!f.own(other,place).getBoolean(FeetUp.STARTED),"and so does whoever has not begun, from the front door");
            });
        }
        seq.thenSucceed();
    }
    /**
     * Nor does anybody go from seat to seat in the air. Whoever gets up comes down on the seat from half a block over it, and that is when it begins: a hand on the next seat on the way down does nothing.
     */
    @GameTest(template="empty",batch="feet_up_seat_to_seat",timeoutTicks=2400)
    public static void whoeverGetsUpComesDownOnTheSeatAndTheGameIsOnBeforeTheySitAgain(GameTestHelper h){
        var f=later(h);var b=f.base(L);ServerPlayer[] p={null};var stool=new BlockPos(0,0,-3);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house later is resident"))
        .thenExecute(()->{var q=p[0]=atTheFrontDoor(f,"feet_up_seat_to_seat",L);q.getInventory().clearContent();Hand.on(h,q,b.offset(stool),"the stool in the hall");h.assertTrue(stool.equals(seated(q,b)),"from the doormat they sit down on the stool in the hall");q.setShiftKeyDown(true);})
        .thenWaitUntil(()->h.assertTrue(!p[0].isPassenger(),"they get up"))
        .thenExecute(()->{still(p[0]);Hand.on(h,p[0],b.offset(2,0,-5),"the stool before the arch");h.assertTrue(!p[0].isPassenger(),"on the way down a hand on the next seat does nothing, and does not sit them down on "+seated(p[0],b)+" with the game not on yet");})
        .thenExecuteFor(20,()->still(p[0]))
        .thenExecute(()->{h.assertTrue(p[0].getOnPos().equals(b.offset(stool))&&f.own(p[0],L).getBoolean(FeetUp.STARTED),"they come down on the stool, and the game is on");h.succeed();});
    }
    @AfterBatch(batch="feet_up_getting_up") public static void gettingUpDone(ServerLevel l){close();}
    /**
     * 0.4.852: a rest on the way costs nothing. Whoever gets up while the game is on stands on the seat, and not on the floor beside it, which would be a touch, nor half a block over it, which is high enough for the fan. Once it is over for
     * them they are set down on the floor as everywhere.
     */
    @GameTest(template="empty",batch="feet_up_getting_up",timeoutTicks=2400)
    public static void whoeverGetsUpWhileTheGameIsOnStandsOnTheSeat(GameTestHelper h){
        var f=fixture(h);later(f);var l=f.in;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"both houses are resident")).thenExecute(()->{
            var p=NativeTestPlayers.survival(h,"feet_up_rests");f.players.add(p);var off=new ArrayList<String>();int seats=0;
            for(var place:List.of(P,L)){
                var b=f.base(place);chairsNear(l,b);var way=new LinkedHashSet<>(FeetUpRooms.ROUTE);way.addAll(FeetUpRooms.LONG_WAY);if(place==L)way.addAll(FeetUpRooms.LATER_START);for(int x=5;x<=9;x++)for(int z:new int[]{-5,-3})way.add(new BlockPos(x,0,z));
                for(boolean over:new boolean[]{false,true}){
                    var own=f.own(p,place);own.putBoolean(FeetUp.STARTED,true);own.putBoolean(FeetUp.FINISHED,over);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);
                    for(var rel:way){
                        var at=b.offset(rel);if(!HouseSitting.isSeat(l.getBlockState(at)))continue;var spot=middle(l,p,at);put(l,p,spot);
                        h.assertTrue(HouseSitting.sit(p,at)&&p.getVehicle() instanceof SeatEntity,"they sit down on "+rel.toShortString()+" in the "+(place==P?"first":"later")+" house");var seat=(SeatEntity)p.getVehicle();p.stopRiding();seat.discard();
                        double up=p.getY()-spot.y;still(p);still(p);boolean on=p.onGround()&&p.getOnPos().equals(at)&&up<.02;
                        if(over){if(on&&l.getBlockState(at.south()).isAir()&&l.getBlockState(at.south().below()).isSolid())off.add("once it is over still on "+rel.toShortString());continue;}
                        seats++;if(!on)off.add("in the "+(place==P?"first":"later")+" house up from "+rel.toShortString()+" they stand on "+p.getOnPos().subtract(b).toShortString()+(up<.02?"":", "+Math.round(up*100)/100D+" over it at first"));
                    }
                }
            }
            h.assertTrue(seats>20,"there are seats all along the way, not only "+seats);h.assertTrue(off.isEmpty(),off.size()+" of "+seats+" not on the seat they got up from: "+String.join("; ",off));h.succeed();
        });
    }
    /** Whether they sit down there from where they are. They are on their feet again afterward. */
    private static boolean sits(ServerPlayer p,BlockPos seat){boolean sat=HouseSitting.sit(p,seat);if(p.getVehicle() instanceof SeatEntity s){p.stopRiding();s.discard();}return sat;}
    /**
     * And this from everywhere on the way, on the seats and on their backs. On what a reader stands on they can always sit down. Any other seat takes them only from a piece that their own feet bring them over from as well, at a walk and
     * without a jump: from the next chair or the edge of the table, and over no gap. Nor does a seat catch them in the middle of a leap.
     */
    @GameTest(template="empty",batch="feet_up_sitting_everywhere",timeoutTicks=2400)
    public static void whileTheGameIsOnASeatTakesNobodyWhereTheirFeetWouldNot(GameTestHelper h){
        var f=fixture(h);later(f);var l=f.in;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"both houses are resident")).thenExecute(()->{
            var p=NativeTestPlayers.survival(h,"feet_up_everywhere");f.players.add(p);var over=new ArrayList<String>();var caught=new LinkedHashSet<String>();int beside=0;
            for(var place:List.of(P,L)){
                var b=f.base(place);chairsNear(l,b);var own=f.own(p,place);own.putBoolean(FeetUp.STARTED,true);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);
                var from=new LinkedHashSet<>(FeetUpRooms.ROUTE);from.addAll(FeetUpRooms.LONG_WAY);if(place==L)from.addAll(FeetUpRooms.LATER_START);for(int x=5;x<=9;x++)for(int z=-5;z<=-3;z++)from.add(new BlockPos(x,0,z));
                var r=place.room();for(var cell:BlockPos.betweenClosed(b.offset(r.minX(),r.minY(),r.minZ()),b.offset(r.maxX(),r.maxY(),r.maxZ()))){
                    var to=cell.immutable();if(!HouseSitting.isSeat(l.getBlockState(to)))continue;var aim=middle(l,p,to);
                    for(var foot:from){
                        var at=b.offset(foot);if(at.distSqr(to)>30)continue;String where="in the "+(place==P?"first":"later")+" house from "+foot.toShortString()+" to "+to.subtract(b).toShortString();
                        var tops=new TreeSet<Double>();for(var box:l.getBlockState(at).getCollisionShape(l,at).toAabbs())tops.add(at.getY()+box.maxY);
                        boolean sat=false,walks=false;for(double y:tops)for(var spot:spots(l,p,at,y)){
                            if(walks)break;put(l,p,spot);
                            if(at.equals(to)){h.assertTrue(sits(p,to),"whoever stands on a seat can sit down on it: "+where+", "+spot.subtract(Vec3.atLowerCornerOf(b)));put(l,p,spot);p.setOnGround(false);if(sits(p,to))caught.add(where);continue;}
                            if(!sits(p,to))continue;
                            sat=true;double low=Math.min(spot.y,aim.y)-.3;put(l,p,spot);var way=new Leap(p,b).asLongAs(()->p.getY()>low,"down beside it").walk(aim.x-b.getX(),aim.y-b.getY(),aim.z-b.getZ());while(!way.go());still(p);
                            walks=p.onGround()&&p.position().distanceTo(aim)<.5;
                        }
                        if(walks)beside++;else if(sat)over.add(where);
                    }
                }
            }
            h.assertTrue(over.isEmpty(),"a hand on a seat carries a reader where they cannot walk "+String.join("; ",over));h.assertTrue(caught.isEmpty(),"a seat catches a reader in the middle of a leap "+String.join("; ",caught));
            h.assertTrue(beside>0,"from right beside a seat they can sit down on it");h.succeed();
        });
    }

    /**
     * Whoever has rested on the window seat is put back on it for a foot on the floor. This one has, and takes a step beside it; the House puts them back, and they go on from there over the route's own footings, along the landing to the
     * trunk. It had taken a sprint each time, or the jump at the very last moment, twice over.
     */
    private static void offTheWindowSeat(GameTestHelper h,LiteraryTests.Fixture f,LabyrinthPlace place,String name){
        var l=f.in;var b=f.base(place);var trunk=new BlockPos(2,6,-18);ServerPlayer[] p={null};
        Leap.walk(h,h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident")),"off the window seat",()->{
            var q=p[0]=atTheFrontDoor(f,name,place);var own=f.own(q,place);own.putBoolean(FeetUp.STARTED,true);own.putInt(FeetUp.BASE,FeetUpRooms.BASES.indexOf(FeetUpRooms.WINDOW_SEAT_AT));LiteraryVignettes.save(f.data(),q.getUUID(),place,own);
            q.teleportTo(l,b.getX()+.5,b.getY()+6,b.getZ()-23.5,0,0);q.connection.resetPosition();
            var way=new Leap(q,b).asLongAs(()->f.own(q,place).getInt(FeetUp.RUN_TOUCHES)<2,"a foot on the floor again").until(()->f.own(q,place).getBoolean(FeetUp.MOVED)&&f.own(q,place).getInt(FeetUp.BEAT)==0,1.5,8,-20)
                .and(()->h.assertTrue(q.getOnPos().equals(b.offset(FeetUpRooms.WINDOW_SEAT_AT)),"put back on the window seat, not on "+q.getOnPos().subtract(b)));
            for(int i=FeetUpRooms.ROUTE.indexOf(FeetUpRooms.WINDOW_SEAT_AT);!FeetUpRooms.ROUTE.get(i).equals(trunk);){var next=middle(l,q,b.offset(FeetUpRooms.ROUTE.get(++i)));way.to(next.x-b.getX(),next.y-b.getY(),next.z-b.getZ());}
            return way;
        }).thenExecute(()->h.assertTrue(p[0].getOnPos().equals(b.offset(trunk)),"on the trunk, not on "+p[0].getOnPos().subtract(b))).thenSucceed();
    }
    @GameTest(template="empty",batch="feet_up_window_seat",timeoutTicks=2400)
    public static void whoeverIsPutBackOnTheWindowSeatGetsOffItAgainAtAWalk(GameTestHelper h){offTheWindowSeat(h,fixture(h),P,"feet_up_sitter");}
    @GameTest(template="empty",batch="feet_up_later_window_seat",timeoutTicks=2400)
    public static void whoeverIsPutBackOnTheWindowSeatOfTheHouseLaterGetsOffItAgainAtAWalk(GameTestHelper h){offTheWindowSeat(h,later(h),L,"later_sitter");}

    /** The furniture as it stood before 0.4.851: nothing in the arch, the radiator out in the room with its face to the wall, and the hall chair by itself halfway from the console to the window seat. */
    private static void asItStood(ServerLevel l,BlockPos b){
        for(var at:List.of(new BlockPos(7,0,-9),new BlockPos(1,6,-24),new BlockPos(1,6,-22)))l.setBlock(b.offset(at),Blocks.AIR.defaultBlockState(),3);
        l.setBlock(b.offset(1,6,-23),HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CANE_CHAIR,Direction.SOUTH),3);l.setBlock(b.offset(8,0,-8),HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.RADIATOR,Direction.NORTH),3);
    }
    private static boolean stands(ServerLevel l,BlockPos b,int x,int y,int z,HouseholdFurnitureBlock.Kind kind){var s=l.getBlockState(b.offset(x,y,z));return s.getBlock() instanceof HouseholdFurnitureBlock&&s.getValue(HouseholdFurnitureBlock.KIND)==kind;}
    private static boolean radiator(ServerLevel l,BlockPos b,Direction way){return stands(l,b,8,0,-8,HouseholdFurnitureBlock.Kind.RADIATOR)&&l.getBlockState(b.offset(8,0,-8)).getValue(HouseholdFurnitureBlock.FACING)==way;}
    /** What such a house still lacks. */
    private static String missing(ServerLevel l,BlockPos b){
        var out=new ArrayList<String>();if(!stands(l,b,7,0,-9,HouseholdFurnitureBlock.Kind.KITCHEN_STOOL))out.add("the stool in the arch");if(!radiator(l,b,Direction.SOUTH))out.add("the radiator against its wall");
        if(!stands(l,b,1,6,-24,HouseholdFurnitureBlock.Kind.FOOTSTOOL))out.add("the footstool by the window seat");
        if(!stands(l,b,1,6,-22,HouseholdFurnitureBlock.Kind.CANE_CHAIR)||!l.getBlockState(b.offset(1,6,-23)).isAir())out.add("the hall chair a cell nearer the console");return String.join(", ",out);
    }
    /** A house built before gets them once somebody is in it, and keeps them when it is empty again and set for the next game. */
    @GameTest(template="empty",batch="feet_up_before",timeoutTicks=2400)
    public static void aHouseBuiltBeforeGetsTheStoolAndTheFootstoolAndItsHallChairMoved(GameTestHelper h){
        var f=fixture(h);later(f);var l=f.in;ServerPlayer[] p={null,null};Runnable all=()->h.assertTrue(missing(l,f.base(P)).isEmpty()&&missing(l,f.base(L)).isEmpty(),"the first house lacks ["+missing(l,f.base(P))+"], the later one ["+missing(l,f.base(L))+"]");
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"both houses are resident"))
        .thenExecute(()->{for(var place:List.of(P,L))asItStood(l,f.base(place));p[0]=stand(f,"before_reader",new BlockPos(-9,2,-1));p[1]=standLater(f,"before_later_reader",new BlockPos(-9,2,-1));})
        .thenWaitUntil(all)
        // The armchair behind them comes while they look at the chimney breast, and goes back once they are gone.
        .thenExecute(()->{for(var q:p){q.setYRot(90);q.setYHeadRot(90);}})
        .thenWaitUntil(()->{for(var place:List.of(P,L))h.assertTrue(!l.getBlockState(f.base(place).offset(FeetUpRooms.HELP_A_NEAR)).isAir(),"the armchair comes");})
        .thenExecute(()->{for(var q:p)q.teleportTo(l,f.origin.getX()+.5,f.origin.getY()+1,f.origin.getZ()+.5,0,0);})
        .thenWaitUntil(()->{for(var place:List.of(P,L))h.assertTrue(l.getBlockState(f.base(place).offset(FeetUpRooms.HELP_A_NEAR)).isAir(),"the empty house is set for the next game");})
        .thenExecute(all).thenExecute(h::succeed);
    }
    private static boolean hallChairWaits(ServerLevel l,BlockPos b){return stands(l,b,1,6,-23,HouseholdFurnitureBlock.Kind.CANE_CHAIR)&&l.getBlockState(b.offset(1,6,-22)).isAir();}
    /**
     * And none of it comes to anybody who is in its way. Both readers look straight up, and see nothing of it. One stands in the arch, before the game is on for them, and then on the radiator. The other has been up in the attic already, and
     * the floor is only a floor to them: they stand where the footstool goes, and then on the back of the hall chair, where they jump up and down in the end. What would only be farther off without the other piece waits for that one: the
     * radiator for the stool, and the hall chair for the footstool.
     */
    @GameTest(template="empty",batch="feet_up_in_the_way",timeoutTicks=2400)
    public static void theNewPiecesWaitForWhoeverIsInTheirWay(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;ServerPlayer[] p={null,null};int[] t={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{asItStood(l,b);p[0]=stand(f,"in_the_arch",new BlockPos(7,-1,-9));p[1]=stand(f,"on_the_landing",new BlockPos(1,5,-24));for(var q:p)q.setXRot(-90);
            var own=f.own(p[1],P);own.putBoolean(FeetUp.FINISHED,true);LiteraryVignettes.save(f.data(),p[1].getUUID(),P,own);})
        .thenExecuteFor(60,()->{
            h.assertTrue(l.getBlockState(b.offset(7,0,-9)).isAir()&&l.getBlockState(b.offset(1,6,-24)).isAir(),"no stool where a reader stands: "+p[0].position().subtract(Vec3.atLowerCornerOf(b))+", "+p[1].position().subtract(Vec3.atLowerCornerOf(b)));
            h.assertTrue(radiator(l,b,Direction.NORTH),"the radiator waits for the stool in the arch");h.assertTrue(hallChairWaits(l,b),"the hall chair waits for the footstool");
        })
        .thenExecute(()->{moveTo(f,p[0],new BlockPos(8,0,-8));moveTo(f,p[1],new BlockPos(1,6,-23));})
        .thenWaitUntil(()->h.assertTrue(stands(l,b,7,0,-9,HouseholdFurnitureBlock.Kind.KITCHEN_STOOL)&&stands(l,b,1,6,-24,HouseholdFurnitureBlock.Kind.FOOTSTOOL),"both stools come once their cells are free"))
        .thenExecuteFor(120,()->{
            h.assertTrue(radiator(l,b,Direction.NORTH),"the radiator does not turn under whoever stands on it");h.assertTrue(hallChairWaits(l,b),"the chair stays under whoever "+(t[0]>40?"jumps up and down":"stands")+" on it");
            if(++t[0]>40&&p[1].onGround())p[1].setDeltaMovement(0,.42,0);
        })
        .thenExecute(()->{moveTo(f,p[0],new BlockPos(5,0,-4));moveTo(f,p[1],new BlockPos(2,6,-18));})
        .thenWaitUntil(()->h.assertTrue(missing(l,b).isEmpty(),"once they have gone the house has everything but ["+missing(l,b)+"]")).thenExecute(h::succeed);
    }
    /** They come as everything moves in this house, while nobody sees it. Somebody on the window seat has their eyes on the hall chair, and then looks up at the ceiling. */
    @GameTest(template="empty",batch="feet_up_in_sight",timeoutTicks=2400)
    public static void theNewPiecesComeOnlyWhileNobodySeesThem(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;ServerPlayer[] p={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{asItStood(l,b);p[0]=stand(f,"feet_up_waiter",FeetUpRooms.WINDOW_SEAT_AT);f.look(p[0],b.offset(1,6,-23));})
        .thenWaitUntil(()->h.assertTrue(stands(l,b,7,0,-9,HouseholdFurnitureBlock.Kind.KITCHEN_STOOL),"the stool comes to the arch downstairs"))
        .thenExecuteFor(60,()->h.assertTrue(l.getBlockState(b.offset(1,6,-24)).isAir()&&hallChairWaits(l,b),"before their eyes nothing moves"))
        .thenExecute(()->p[0].setXRot(-90))
        .thenWaitUntil(()->h.assertTrue(missing(l,b).isEmpty(),"once they look away the house has everything but ["+missing(l,b)+"]")).thenExecute(h::succeed);
    }
    /** What a reader has left where a piece goes does not keep it away: nobody can take up a string in here, and a mark is only rubbed out by whoever drew it. */
    @GameTest(template="empty",batch="feet_up_left_there",timeoutTicks=2400)
    public static void neitherAStringNorAChalkMarkKeepsTheNewPiecesAway(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{
            asItStood(l,b);h.assertTrue(NavigationAids.placeLine(l,b.offset(7,0,-9))&&NavigationAids.placeLine(l,b.offset(1,6,-22)),"a string lies in the arch, and before the hall chair");
            h.assertTrue(NavigationAids.placeChalk(l,b.offset(1,6,-24),Direction.UP,Direction.SOUTH),"and there is a mark on the floor by the window seat");stand(f,"string_reader",new BlockPos(2,6,-18));
        })
        .thenWaitUntil(()->h.assertTrue(missing(l,b).isEmpty(),"the house has everything but ["+missing(l,b)+"]")).thenExecute(h::succeed);
    }

    /** What somebody has drawn on the old radiator and on the hall chair where it stood is gone once they are, and does not hang in the air in the middle of the way. A mark on the wall behind them stays. */
    @GameTest(template="empty",batch="feet_up_drawn_on",timeoutTicks=2400)
    public static void whatIsDrawnOnAnOldPieceGoesWithIt(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;ServerPlayer[] p={null};var wall=new BlockPos(8,1,-8);
        var drawn=List.of(new BlockPos(8,0,-7),new BlockPos(9,0,-8),new BlockPos(2,6,-23),new BlockPos(1,7,-23));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{
            asItStood(l,b);var q=p[0]=atTheFrontDoor(f,"feet_up_draws",P);var own=f.own(q,P);own.putBoolean(FeetUp.FINISHED,true);LiteraryVignettes.save(f.data(),q.getUUID(),P,own);
            q.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(LabyrinthRegistry.CHALK.get()));
            put(l,q,Vec3.atLowerCornerOf(b).add(9.5,0,-5.6));Hand.on(h,q,b.offset(8,0,-8),look->true,hit->hit.getDirection()==Direction.SOUTH,"the old radiator's front");Hand.on(h,q,b.offset(8,0,-8),look->true,hit->hit.getDirection()==Direction.EAST,"its side");
            Hand.on(h,q,b.offset(8,1,-9),look->true,hit->hit.getDirection()==Direction.SOUTH,"the wall over it");
            put(l,q,Vec3.atLowerCornerOf(b).add(2.5,6,-21.5));Hand.on(h,q,b.offset(1,6,-23),look->true,hit->hit.getDirection()==Direction.EAST,"the hall chair's side");Hand.on(h,q,b.offset(1,6,-23),look->true,hit->hit.getDirection()==Direction.UP,"its seat");
            for(var at:drawn)h.assertTrue(l.getBlockState(b.offset(at)).is(HouseBlocks.CHALK_MARK.get()),"a mark is drawn at "+at.toShortString());h.assertTrue(l.getBlockState(b.offset(wall)).is(HouseBlocks.CHALK_MARK.get()),"and one on the wall");
            put(l,q,Vec3.atLowerCornerOf(b).add(.5,0,-.6));
        })
        .thenWaitUntil(()->h.assertTrue(missing(l,b).isEmpty(),"the house has everything but ["+missing(l,b)+"]"))
        .thenExecute(()->{
            var left=new ArrayList<String>();for(var at:drawn)if(!l.getBlockState(b.offset(at)).isAir())left.add(at.toShortString());
            h.assertTrue(left.isEmpty(),"marks hang in the air where the old pieces were drawn on: "+String.join("; ",left));h.assertTrue(l.getBlockState(b.offset(wall)).is(HouseBlocks.CHALK_MARK.get()),"the one on the wall is still there");h.succeed();
        });
    }

    /** 0.4.383: in the house later a fall into the dark counts, nobody whispers it, nothing hurts, and three are out at the doormat. */
    @GameTest(template="empty",batch="feet_up_later_dark",timeoutTicks=2400)
    public static void aFallIntoTheDarkCountsAndThreeAreOutAtTheDoormat(GameTestHelper h){
        var f=later(h);var b=f.base(L);var l=f.in;ServerPlayer[] p={null,null};var over=new BlockPos(-6,-1,-6);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{p[0]=standLater(f,"later_reader",FeetUpRooms.BIG_CHAIR);
            // A second reader who never starts: off the doormat into the dark, and let go at the front door without a count.
            p[1]=standLater(f,"later_wanderer",new BlockPos(0,-1,0));})
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],L).getBoolean(FeetUp.STARTED),"on the big chair the game is on"))
        .thenExecute(()->{h.assertTrue(!f.own(p[1],L).getBoolean(FeetUp.STARTED),"the doormat is not a start: at "+p[1].position().subtract(Vec3.atLowerCornerOf(b))+" on "+p[1].getOnPos().subtract(b)+" "+l.getBlockState(p[1].getOnPos()));moveLater(f,p[1],new BlockPos(0,-1,-3));moveLater(f,p[0],over);})
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],L).getInt(FeetUp.RUN_TOUCHES)==1,"a fall into the dark counts once"))
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],L).getBoolean(FeetUp.MOVED)&&p[0].position().distanceTo(FeetUpRooms.standing(l,b,FeetUpRooms.BIG_CHAIR))<.5,"and a beat later the reader is back on the big chair"))
        .thenExecute(()->{h.assertTrue(p[0].getHealth()>=p[0].getMaxHealth(),"the dark hurts nobody: "+p[0].getHealth());
            h.assertTrue(f.own(p[1],L).getInt(FeetUp.RUN_TOUCHES)==0&&!f.own(p[1],L).getBoolean(FeetUp.STARTED)&&p[1].position().distanceTo(new Vec3(b.getX()+.5,b.getY(),b.getZ()-.5))<.6&&p[1].getHealth()>=p[1].getMaxHealth(),"the one who never started is let go at the doormat, uncounted");})
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],L).getInt(FeetUp.BEAT)==0,"the beat is over"))
        .thenExecute(()->moveLater(f,p[0],over))
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],L).getInt(FeetUp.RUN_TOUCHES)==2&&f.own(p[0],L).getInt(FeetUp.BEAT)==0,"two"))
        .thenExecute(()->moveLater(f,p[0],over))
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],L).getInt(FeetUp.OUT_AT)>0,"three, and out"))
        .thenExecute(()->h.assertTrue(f.own(p[0],L).getString(FeetUp.HINT).equals("front")&&FeetUpTexts.hintLater("hall").contains("stool"),"what the reader remembers is about where they fell from"))
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],L).getInt(FeetUp.OUT_AT)==0&&!f.own(p[0],L).getBoolean(FeetUp.STARTED),"then the attempt is over"))
        .thenExecute(()->{var own=f.own(p[0],L);h.assertTrue(own.getInt(FeetUp.ATTEMPTS)==1&&own.getInt(FeetUp.RUN_TOUCHES)==0&&p[0].position().distanceTo(new Vec3(b.getX()+.5,b.getY(),b.getZ()-.5))<.6,"at the doormat with the count at nothing");
            h.assertTrue(l.getBlockState(b.offset(FeetUpRooms.PARLOUR_DOOR)).getValue(DoorBlock.OPEN)&&l.getBlockState(b.offset(-2,1,-1)).getValue(FeetUpBlock.STAGE)==1,"the house later keeps its door open and its lamps out");
            h.assertTrue(f.own(p[0],P).getInt(FeetUp.RUN_TOUCHES)==0&&f.own(p[0],P).getInt(FeetUp.ATTEMPTS)==0,"the first house's count is its own");h.succeed();});
    }

    /** 0.4.383: the house later's attic solves it for good, says what the tally says, and touches nothing of the first house's story. */
    @GameTest(template="empty",batch="feet_up_later_attic",timeoutTicks=2400)
    public static void theHouseLatersAtticSolvesItAndResolvesNoStory(GameTestHelper h){
        var f=later(h);var b=f.base(L);var l=f.in;ServerPlayer[] p={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{p[0]=standLater(f,"later_climber",FeetUpRooms.PRESS_TOP);
            h.assertTrue(FeetUp.click(p[0],b,FeetUpRooms.HATCH,f.own(p[0],L))&&l.getBlockState(b.offset(FeetUpRooms.HATCH)).getValue(TrapDoorBlock.OPEN),"the hatch opens from the press, as before");
            var own=f.own(p[0],L);own.putBoolean(FeetUp.STARTED,true);own.putInt(FeetUp.BASE,4);LiteraryVignettes.save(f.data(),p[0].getUUID(),L,own);
            h.assertTrue(!PuzzleRooms.solved(f.data(),L),"unsolved before anyone is up");moveLater(f,p[0],new BlockPos(1,10,-3));})
        .thenWaitUntil(()->h.assertTrue(f.own(p[0],L).getBoolean(FeetUp.FINISHED),"the attic ends the game in the house later too"))
        .thenExecute(()->{h.assertTrue(PuzzleRooms.solved(f.data(),L)&&f.own(p[0],L).getBoolean(FeetUp.CLEAN),"solved for good, and a clean run is kept");
            h.assertTrue(!f.own(p[0],L).getBoolean("Ready")&&!f.own(p[0],P).getBoolean(FeetUp.FINISHED)&&!WitnessAccount.has(f.data(),p[0].getUUID(),WitnessAccount.Story.FEET_UP),"no account, and nothing of the first house is resolved");
            h.assertTrue(FeetUpTexts.LATER_TALLY.contains("one mark now")&&FeetUpTexts.LATER_RULES.contains("count for yourself")&&FeetUpTexts.chalkLater(5).endsWith("WE DID"),"the tally, the sixth rule and the answered chalk");
            var words=new HashSet<String>();for(String t:List.of(FeetUpTexts.LATER_TALLY,FeetUpTexts.LATER_RULES,FeetUpTexts.chalkLater(4),FeetUpTexts.chalkLater(5),FeetUpTexts.COUNT_LATER[0],FeetUpTexts.hintLater("hall"),FeetUpTexts.hintLater("boards")))words.addAll(Arrays.asList(t.toLowerCase(Locale.ROOT).split("[^a-z]+")));
            for(String word:List.of("boy","girl","young","old","white","black","brown","red","blue","green"))h.assertTrue(!words.contains(word),"the house later never reads the reader or names a colour: "+word);
            h.succeed();});
    }

    /** 0.4.828: the children wrote on the walls. Five of their ten marks were put a cell off them, in the air, and their faces to the wall; a house built then is put right once a reader is in it. */
    @AfterBatch(batch="feet_up_marks") public static void marksDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="feet_up_marks",timeoutTicks=2400)
    public static void everyChalkMarkIsOnAWallInAHouseBuiltBeforeToo(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{
            onTheWalls(h,l,b);
            for(int i:new int[]{1,2,4,6,7})l.setBlock(b.offset(FeetUpRooms.CHALK_MARKS.get(i).at()),Blocks.AIR.defaultBlockState(),3);
            adrift(l,b,-5,2,-7,Direction.NORTH,FeetUpBlock.CHALK_ARROW);adrift(l,b,-8,2,0,Direction.SOUTH,FeetUpBlock.CHALK_SCRAWL);adrift(l,b,1,7,-25,Direction.NORTH,FeetUpBlock.CHALK_BASE);
            adrift(l,b,-6,7,-25,Direction.NORTH,FeetUpBlock.CHALK_BASE);adrift(l,b,-7,7,-14,Direction.SOUTH,FeetUpBlock.CHALK_SCRAWL);
            stand(f,"chalk_reader",FeetUpRooms.BIG_CHAIR);
        }).thenWaitUntil(()->onTheWalls(h,l,b)).thenSucceed();
    }
    private static void adrift(ServerLevel l,BlockPos b,int x,int y,int z,Direction facing,int stage){l.setBlock(b.offset(x,y,z),FeetUpBlock.of(FeetUpBlock.Kind.CHALK,facing,stage),3);}
    /** Each mark where the list has it, a wall behind it, and no other mark in the house. */
    private static void onTheWalls(GameTestHelper h,ServerLevel l,BlockPos b){
        for(var mark:FeetUpRooms.CHALK_MARKS){
            var at=b.offset(mark.at());var behind=at.relative(mark.facing().getOpposite());
            h.assertTrue(l.getBlockState(at)==FeetUpBlock.of(FeetUpBlock.Kind.CHALK,mark.facing(),mark.stage()),"chalk at "+mark.at()+", not "+l.getBlockState(at));
            h.assertTrue(l.getBlockState(behind).isFaceSturdy(l,behind,mark.facing()),"a wall to write on behind the mark at "+mark.at()+", not "+l.getBlockState(behind));
        }
        int marks=0;for(var at:BlockPos.betweenClosed(b.offset(-10,0,-26),b.offset(10,13,0)))if(FeetUpBlock.is(l.getBlockState(at),FeetUpBlock.Kind.CHALK))marks++;
        h.assertTrue(marks==FeetUpRooms.CHALK_MARKS.size(),"no mark but these: "+marks);
    }
    /** 0.4.383: one stub of the children's chalk from the attic jar for a reader who reached it; carried in the House, a short fall costs nothing. */
    @GameTest(template="empty",batch="feet_up_chalk",timeoutTicks=2400)
    public static void theAtticJarGivesOneStubAndItKeepsAShortFallFree(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;ServerPlayer[] p={null,null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{var jar=l.getBlockState(b.offset(FeetUpRooms.CHALK_JAR_AT));h.assertTrue(FeetUpBlock.is(jar,FeetUpBlock.Kind.CHALK_JAR)&&jar.getValue(FeetUpBlock.STAGE)==0,"the jar stands full beside the chest");
            p[0]=stand(f,"chalk_taker",new BlockPos(1,10,-21));p[1]=stand(f,"chalk_other",new BlockPos(-1,10,-21));
            var own=f.own(p[0],P);h.assertTrue(FeetUp.click(p[0],b,FeetUpRooms.CHALK_JAR_AT,own)&&!own.getBoolean(FeetUp.CHALK_TAKEN)&&count(p[0])==0,"nothing for a reader who has not played up to here");
            own.putBoolean(FeetUp.FINISHED,true);FeetUp.click(p[0],b,FeetUpRooms.CHALK_JAR_AT,own);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,own);
            h.assertTrue(own.getBoolean(FeetUp.CHALK_TAKEN)&&count(p[0])==1,"one stub for the reader who reached it");
            FeetUp.click(p[0],b,FeetUpRooms.CHALK_JAR_AT,own);h.assertTrue(count(p[0])==1,"only one, ever");
            ItemStack stub=ItemStack.EMPTY;for(var s:p[0].getInventory().items)if(Keepsakes.mine(s,p[0],P,FeetUp.CHALK_KEY))stub=s;
            h.assertTrue(!stub.isEmpty()&&stub.is(LabyrinthRegistry.CHALK.get())&&stub.getDamageValue()==FeetUp.STUB_WORN&&!Keepsakes.mine(stub,p[1],P,FeetUp.CHALK_KEY),"a worn stick of the House's chalk, theirs alone");
            var lore=stub.get(net.minecraft.core.component.DataComponents.LORE);h.assertTrue(lore!=null&&lore.lines().stream().anyMatch(c->c.getString().equals(Keepsakes.line(P,FeetUp.CHALK_KEY))),"its line says what it does");
            // Carried, a short fall in the House costs nothing; without it, or from higher, the fall is the fall.
            var kept=new net.neoforged.neoforge.event.entity.living.LivingFallEvent(p[0],5F,1F);Keepsakes.chalkFall(kept);
            var other=new net.neoforged.neoforge.event.entity.living.LivingFallEvent(p[1],5F,1F);Keepsakes.chalkFall(other);
            var high=new net.neoforged.neoforge.event.entity.living.LivingFallEvent(p[0],9F,1F);Keepsakes.chalkFall(high);
            h.assertTrue(kept.getDamageMultiplier()==0&&other.getDamageMultiplier()==1&&high.getDamageMultiplier()==1,"five blocks forgiven with the chalk; not without it; not from nine");
            h.assertTrue(Keepsakes.record(p[0]).getInt("ChalkKept")==1&&AccountAfterwards.chalk(Keepsakes.record(p[0])).startsWith("Afterwards, once,"),"the account's afterwards remembers it");
            h.succeed();});
    }
    private static int count(ServerPlayer p){int n=0;for(var s:p.getInventory().items)if(s.is(LabyrinthRegistry.CHALK.get()))n+=s.getCount();return n;}
    /** 0.4.852: a reader who has finished is in the parlour when its door shuts. A hand from within opens it, and it stays open for them. */
    @GameTest(template="empty",batch="feet_up_parlour",timeoutTicks=3000)
    public static void theParlourLetsOutWhoeverHasFinished(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;ServerPlayer[] p={null};var door=b.offset(FeetUpRooms.PARLOUR_DOOR);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{p[0]=f.player("feet_up_done",P);var own=f.own(p[0],P);own.putBoolean(FeetUp.FINISHED,true);LiteraryVignettes.save(f.data(),p[0].getUUID(),P,own);p[0].teleportTo(l,b.getX()-4.5,b.getY(),b.getZ()-11.5,-90,0);})
        .thenIdle(5).thenExecute(()->CameBackTests.quits(f,p[0])).thenIdle(5).thenExecute(()->p[0]=CameBackTests.back(f,p[0])).thenIdle(5)
        .thenExecute(()->{h.assertTrue(!l.getBlockState(door).getValue(DoorBlock.OPEN),"shut on them");((DoorBlock)l.getBlockState(door).getBlock()).setOpen(p[0],l,l.getBlockState(door),door,true);})
        .thenIdle(20).thenExecute(()->{h.assertTrue(l.getBlockState(door).getValue(DoorBlock.OPEN),"it stays open to a hand from within");p[0].teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-11.5,90,0);})
        .thenIdle(5).thenExecute(()->h.assertTrue(!l.getBlockState(door).getValue(DoorBlock.OPEN),"and is shut again once they are out")).thenSucceed();
    }
    @AfterBatch(batch="feet_up_parlour") public static void theParlourLetsOutWhoeverHasFinishedDone(ServerLevel l){close();}
    /** 0.4.852: a string where the armchair comes to help does not keep it away. */
    @GameTest(template="empty",batch="feet_up_chair_left",timeoutTicks=2400)
    public static void theArmchairComesOverAString(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.in;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the house is resident"))
        .thenExecute(()->{h.assertTrue(NavigationAids.placeLine(l,b.offset(FeetUpRooms.HELP_A_NEAR)),"a string lies where it comes to");var p=stand(f,"feet_up_after",new BlockPos(-9,2,-1));p.setYRot(90);p.setYHeadRot(90);p.setXRot(-60);})
        .thenIdle(FeetUp.HELP_UNSEEN*3).thenExecute(()->h.assertTrue(l.getBlockState(b.offset(FeetUpRooms.HELP_A_NEAR)).equals(FeetUpRooms.helperState())&&l.getBlockState(b.offset(FeetUpRooms.HELP_A_FAR)).isAir(),"unseen, it comes a cell closer: "+l.getBlockState(b.offset(FeetUpRooms.HELP_A_NEAR)))).thenSucceed();
    }
    @AfterBatch(batch="feet_up_chair_left") public static void theArmchairComesOverAStringDone(ServerLevel l){close();}
}
