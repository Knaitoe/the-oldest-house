package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseExperience;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.307, Johnny Truant's service halls (docs/TRUANT_SERVICE_0_4_307.md), played with readers' hands. The chalk arrow drawn toward the
 * drained branch for help and turned toward the drop for the one he wants, the fall into the sump kept against him, and a reader under
 * twenty beside them keeping it a claim. The steam main shivering, venting and scalding whoever is round the corner in it, his knock at
 * the quiet for help and at the shiver when turned. The lift held until everyone is aboard and let down, brought back up for the
 * landing, and let go as the one he wants crosses the sill: the car lurches and drops with whoever is aboard, the one at the sill
 * falls after it, and the car's own brake stops it.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class TruantServiceTests {
    private TruantServiceTests(){}
    private static LiteraryTests.Fixture active;
    private static NativeTestChunks outside;
    static void done(){
        Talk.clearAll();
        if(active!=null){for(var place:TruantService.PLACES){var b=active.base(place);var r=place.room();
            for(var a:active.in.getEntitiesOfClass(LiteraryActor.class,new AABB(b.getX()+r.minX(),b.getY()+r.minY(),b.getZ()+r.minZ(),b.getX()+r.maxX()+1,b.getY()+r.maxY()+1,b.getZ()+r.maxZ()+1)))a.discard();}
            active.close();active=null;}
        if(outside!=null){outside.close();outside=null;}
        Truant.fresh();Truant.apart();Truant.force(null);TruantService.clearAll();
    }
    @AfterBatch(batch="truant_chalk") public static void doneChalk(ServerLevel l){done();}
    @AfterBatch(batch="truant_knock") public static void doneKnock(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift") public static void doneLift(ServerLevel l){done();}
    @AfterBatch(batch="truant_spots") public static void doneSpots(ServerLevel l){done();}
    @AfterBatch(batch="truant_late") public static void doneLate(ServerLevel l){done();}
    @AfterBatch(batch="truant_older_arrow") public static void doneOlderArrow(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_back") public static void doneLiftBack(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_stopped") public static void doneLiftStopped(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_foot") public static void doneLiftFoot(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_hop") public static void doneLiftHop(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_early") public static void doneLiftEarly(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_early_foot") public static void doneLiftEarlyFoot(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_brake_foot") public static void doneLiftBrakeFoot(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_brake_landing") public static void doneLiftBrakeLanding(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_brake_turned") public static void doneLiftBrakeTurned(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_brake_empty") public static void doneLiftBrakeEmpty(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_corner") public static void doneLiftCorner(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_side") public static void doneLiftSide(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_side_drop") public static void doneLiftSideDrop(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_ceiling") public static void doneLiftCeiling(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_hangs") public static void doneLiftHangs(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_under") public static void doneLiftUnder(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_edge") public static void doneLiftEdge(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_torch_pit") public static void doneLiftTorchPit(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_torch_up") public static void doneLiftTorchUp(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_torch_down") public static void doneLiftTorchDown(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_chalk_down") public static void doneLiftChalkDown(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_chalk_up") public static void doneLiftChalkUp(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_stop_up") public static void doneLiftStopUp(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_two") public static void doneLiftTwo(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_again") public static void doneLiftAgain(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_quit") public static void doneLiftQuit(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_wanted") public static void doneLiftWanted(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_wanted_back") public static void doneLiftWantedBack(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_brake_under") public static void doneLiftBrakeUnder(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_alone_under") public static void doneLiftAloneUnder(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_alone_rides") public static void doneLiftAloneRides(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_alone_pit") public static void doneLiftAlonePit(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_told") public static void doneLiftTold(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_gone") public static void doneLiftGone(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_falls") public static void doneLiftFalls(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_air") public static void doneLiftAir(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_quit_friend") public static void doneLiftQuitFriend(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_dog") public static void doneLiftDog(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_dog_pit") public static void doneLiftDogPit(ServerLevel l){done();}
    @AfterBatch(batch="truant_lift_dog_drop") public static void doneLiftDogDrop(ServerLevel l){done();}
    private static void hold(LiteraryTests.Fixture f,LabyrinthPlace place){var slot=LabyrinthPlaces.slotBounds(f.origin,place);f.chunks.hold(f.in,new AABB(slot.minX(),slot.minY(),slot.minZ(),slot.maxX()+1,slot.maxY()+1,slot.maxZ()+1));}
    private static void at(ServerPlayer p,ServerLevel l,BlockPos b,double x,double y,double z,boolean floating){p.teleportTo(l,b.getX()+x,b.getY()+y,b.getZ()+z,180,0);p.setNoGravity(floating);p.setDeltaMovement(Vec3.ZERO);}
    private static void deepest(LiteraryTests.Fixture f,ServerPlayer p,int depth){var d=f.data();var exp=HouseExperience.record(d,p.getUUID());exp.putInt("Deepest",depth);HouseExperience.save(d,p.getUUID(),exp);}
    /** A veteran's history with him: met three times, twenty passes noted at the second meeting, his name known. */
    private static CompoundTag history(){var own=new CompoundTag();own.putInt("Meetings",3);own.putInt("Talked",3);own.putInt("Help",Truant.HELP_DOOR|Truant.HELP_STEADY|Truant.HELP_LAMP);own.putInt("Revealed",2);own.putBoolean("Twenty",true);own.putInt("TwentyAt",2);own.putBoolean("Named",true);return own;}
    private static void vulnerable(ServerPlayer p){p.setHealth(p.getMaxHealth());p.hasChangedDimension();p.invulnerableTime=0;}
    private static void away(ServerPlayer p,LiteraryTests.Fixture f){var b=f.base(LabyrinthPlace.JUNCTION);p.teleportTo(f.in,b.getX()+.5,b.getY(),b.getZ()-3.5,180,0);p.setNoGravity(true);}
    private static void setUp(LiteraryTests.Fixture f,LabyrinthPlace place){Truant.fresh();Truant.apart();TruantService.clearAll();TruantPlaces.build(f.in,f.base(place),place);LabyrinthBuilder.registerDoors(f.data(),place,f.base(place));}

    /**
     * 0.4.586, the owner's playtest: "truant is still sitting in this box, in the steam vents?" His spot in the pipe knock was inside the
     * barrel's own block. Every place he has is built here; where he stands in each (and the other spots he walks to in the ledge and the
     * lamp halls) must be clear of every block from his feet to his head, with a floor under him.
     */
    @GameTest(template="empty",batch="truant_spots",timeoutTicks=2400)
    public static void whereHeStandsIsClearInEveryPlaceHeHas(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;outside=new NativeTestChunks();
        for(var place:TruantPlaces.PLACES){var s=LabyrinthPlaces.slotBounds(f.origin,place);var box=new AABB(s.minX(),s.minY(),s.minZ(),s.maxX()+1,s.maxY()+1,s.maxZ()+1);if(f.level(place)==f.in)f.chunks.hold(f.in,box);else outside.hold(f.out,box);}
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&outside.ready(),"his places are resident"))
            .thenExecute(()->{
                Truant.fresh();Truant.apart();TruantService.clearAll();
                h.assertTrue(TruantPlaces.PLACES.size()==10,"every place he has: "+TruantPlaces.PLACES.size());
                for(var place:TruantPlaces.PLACES){
                    var l=f.level(place);var b=f.base(place);TruantPlaces.build(l,b,place);
                    var spots=new java.util.ArrayList<Vec3>(java.util.List.of(Truant.home(place)));
                    if(place==TruantPlaces.LEDGE)spots.add(TruantPlaces.FAR_SPOT);
                    if(place==TruantPlaces.LAMP){spots.add(TruantPlaces.WALL_SPOT);spots.add(TruantPlaces.LAMP_SPOT);}
                    for(var at:spots){
                        double x=b.getX()+at.x,y=b.getY()+at.y,z=b.getZ()+at.z;
                        h.assertTrue(l.noBlockCollision(null,new AABB(x-.3,y+.02,z-.3,x+.3,y+1.75,z+.3)),place.id()+": he stands clear of every block at "+at+", and is in "+l.getBlockState(BlockPos.containing(x,y+.5,z))+" below and "+l.getBlockState(BlockPos.containing(x,y+1.5,z))+" above");
                        h.assertTrue(!l.noBlockCollision(null,new AABB(x-.3,y-.3,z-.3,x+.3,y-.02,z+.3)),place.id()+": he has a floor under him at "+at);
                    }
                }
                var knock=f.base(TruantService.KNOCK);
                h.assertTrue(f.in.getBlockState(knock.offset(-7,0,-15)).is(net.minecraft.world.level.block.Blocks.BARREL),"the barrel is where it was in the pipe knock");
                h.assertTrue(TruantFittingBlock.is(f.in.getBlockState(knock.offset(-5,2,-12)),TruantFittingBlock.Kind.PIPE),"the main he knocks on runs over the branch's mouth");
                h.assertTrue(!f.in.noBlockCollision(null,new AABB(knock.getX()-6.4-.3,knock.getY()+.02,knock.getZ()-14.2-.3,knock.getX()-6.4+.3,knock.getY()+1.75,knock.getZ()-14.2+.3)),"the spot he had (-6.4, -14.2) is inside the barrel, which this case's check finds");
                h.assertTrue(TruantService.KNOCK_SPOT.distanceTo(new Vec3(-4.5,2,-11.5))<3,"and it is within his reach from where he stands");
                h.assertTrue(TruantService.KNOCK_SPOT.z<-12.9&&TruantService.KNOCK_SPOT.x>-5,"round the corner, against the branch's east wall, out of sight of the corridor");
            }).thenSucceed();
    }

    @GameTest(template="empty",batch="truant_chalk",timeoutTicks=2400)
    public static void johnnysChalkArrowHelpsThenTurnsTowardTheDrop(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=TruantService.CHALK;var b=f.base(place);var l=f.in;var server=l.getServer();hold(f,place);hold(f,LabyrinthPlace.JUNCTION);
        var a=NativeTestPlayers.survival(h,"chalk_veteran");var e=NativeTestPlayers.survival(h,"chalk_early");f.players.add(a);f.players.add(e);
        var arrow=b.offset(TruantService.ARROW_AT);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the junction is resident"))
            .thenExecute(()->{
                setUp(f,place);deepest(f,a,25);deepest(f,e,5);Truant.remember(server,a.getUUID(),history());away(e,f);
                h.assertTrue(place.isGray()&&TruantPlaces.is(place)&&TruantPlaces.dealt(LabyrinthPacing.STONE_DEPTH-1).indexOf(place)<0&&TruantPlaces.dealt(LabyrinthPacing.STONE_DEPTH).contains(place),"one of his places, dealt only from the stone halls");
                h.assertTrue(TruantFittingBlock.stage(l.getBlockState(arrow))==0,"the chalk wall bare");
                Truant.force(Truant.Turn.HELP);at(a,l,b,.5,0,-6.5,true);})
            .thenWaitUntil(()->h.assertTrue(TruantFittingBlock.stage(l.getBlockState(arrow))==1,"for help he chalks the arrow toward the branch the pipes run down"))
            .thenExecute(()->h.assertTrue((Truant.record(server,a.getUUID()).getInt("Help")&TruantService.HELP_CHALK)!=0,"and that help is kept"))
            // 0.4.841: his hand had stayed held out ever after; and whatever he was holding out where he was last, he had held out in the next place too.
            .thenExecute(()->h.assertTrue(Truant.body(l).gesture()==Truant.REACH,"his hand is up at the wall as he draws it: "+Truant.body(l).gesture()))
            .thenIdle(25)
            .thenExecute(()->{h.assertTrue(Truant.body(l).gesture()==0,"and comes down again: "+Truant.body(l).gesture());away(a,f);})
            .thenIdle(5)
            .thenExecute(()->{Truant.body(l).gesture(Truant.HOLD);Truant.fresh();Truant.apart();TruantService.clearAll();Truant.force(Truant.Turn.ARROW);at(a,l,b,.5,0,-6.5,true);at(e,l,b,-.5,0,-5.5,true);})
            .thenWaitUntil(()->h.assertTrue(Truant.turn()==Truant.Turn.CLAIM,"with a reader under twenty beside them, the turned arrow becomes a claim"))
            .thenIdle(20)
            .thenExecute(()->{
                h.assertTrue(TruantFittingBlock.stage(l.getBlockState(arrow))==1,"and the arrow still points the safe way");
                h.assertTrue(Truant.body(l).gesture()==0,"he starts over with his hands down: "+Truant.body(l).gesture());
                away(a,f);away(e,f);})
            .thenIdle(5)
            .thenExecute(()->{Truant.fresh();Truant.apart();TruantService.clearAll();Truant.force(Truant.Turn.ARROW);at(a,l,b,.5,0,-6.5,true);})
            .thenWaitUntil(()->h.assertTrue(Truant.turn()==Truant.Turn.ARROW&&TruantFittingBlock.stage(l.getBlockState(arrow))==2,"alone, on a later pass, he turns the arrow toward the drop"))
            .thenExecute(()->{
                h.assertTrue(l.getBlockState(b.offset(TruantService.SUMP_X,-2,-10)).isAir()&&l.getBlockState(b.offset(TruantService.SUMP_X,-3,-12)).is(net.minecraft.world.level.block.Blocks.LADDER),"the drop is real, and there is a ladder out of it");
                at(a,l,b,TruantService.SUMP_X+.5,TruantService.SUMP_FLOOR+1,-10.5,false);})
            .thenWaitUntil(()->h.assertTrue(Truant.record(server,a.getUUID()).getString("Harm").equals("arrow")&&Truant.record(server,a.getUUID()).getInt("Arrowed")==1,"the fall is kept against him"))
            .thenSucceed();
    }

    /**
     * 0.4.841: the arrow had stood in the wall's own cell, and left a hole there. In a House built before, he closes the wall behind it and draws
     * on the wall as he would have.
     */
    @GameTest(template="empty",batch="truant_older_arrow",timeoutTicks=2400)
    public static void anOlderHousesArrowIsHungOnItsWallAndTheWallIsWhole(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=TruantService.CHALK;var b=f.base(place);var l=f.in;var server=l.getServer();hold(f,place);hold(f,LabyrinthPlace.JUNCTION);
        var a=NativeTestPlayers.survival(h,"older_arrow");f.players.add(a);
        var arrow=b.offset(0,1,-10);var wall=b.offset(0,1,-11);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the junction is resident"))
            .thenExecute(()->{
                setUp(f,place);deepest(f,a,25);Truant.remember(server,a.getUUID(),history());
                l.setBlock(arrow,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),3);l.setBlock(wall,TruantFittingBlock.of(TruantFittingBlock.Kind.ARROW,Direction.SOUTH,0),3);
                Truant.force(Truant.Turn.HELP);at(a,l,b,.5,0,-6.5,true);})
            .thenWaitUntil(()->h.assertTrue(TruantFittingBlock.stage(l.getBlockState(arrow))==1,"he draws his arrow on the wall: "+l.getBlockState(arrow)))
            .thenExecute(()->h.assertTrue(l.getBlockState(wall).is(net.minecraft.world.level.block.Blocks.STONE_BRICKS),"and the wall is whole behind it: "+l.getBlockState(wall)))
            .thenSucceed();
    }

    /**
     * 0.4.826: alone with the one he wants, he has turned his arrow toward the drop. A newer reader comes in after that, sees only an
     * arrow, and goes where it points. He puts it right the moment they are there, and leaves it so for the rest of the meeting.
     */
    @GameTest(template="empty",batch="truant_late",timeoutTicks=2400)
    public static void anArrowHeHasTurnedIsPutRightWhenANewerReaderComesIn(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=TruantService.CHALK;var b=f.base(place);var l=f.in;var server=l.getServer();hold(f,place);hold(f,LabyrinthPlace.JUNCTION);
        var a=NativeTestPlayers.survival(h,"late_veteran");var e=NativeTestPlayers.survival(h,"late_early");f.players.add(a);f.players.add(e);
        var arrow=b.offset(TruantService.ARROW_AT);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the junction is resident"))
            .thenExecute(()->{setUp(f,place);deepest(f,a,25);deepest(f,e,4);Truant.remember(server,a.getUUID(),history());away(e,f);Truant.force(Truant.Turn.ARROW);at(a,l,b,.5,0,-6.5,true);})
            .thenWaitUntil(()->h.assertTrue(TruantFittingBlock.stage(l.getBlockState(arrow))==2,"alone with the one he wants, he turns the arrow toward the drop"))
            .thenExecute(()->at(e,l,b,-.5,0,-5.5,true))
            .thenWaitUntil(()->h.assertTrue(TruantFittingBlock.stage(l.getBlockState(arrow))==1,"a reader on their fourth passage has come in, and the arrow still sends them down the drop: "+Truant.debug(server)))
            .thenExecute(()->away(e,f))
            .thenIdle(20)
            .thenExecute(()->h.assertTrue(TruantFittingBlock.stage(l.getBlockState(arrow))==1&&Truant.turn()==Truant.Turn.CLAIM,"and it is left right for the rest of the meeting: "+Truant.debug(server)))
            .thenSucceed();
    }

    @GameTest(template="empty",batch="truant_knock",timeoutTicks=2400)
    public static void johnnysKnockMeansClearUntilItDoesnt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=TruantService.KNOCK;var b=f.base(place);var l=f.in;var server=l.getServer();hold(f,place);hold(f,LabyrinthPlace.JUNCTION);
        var a=NativeTestPlayers.survival(h,"knock_veteran");f.players.add(a);
        float[] hp={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the elbow is resident"))
            .thenExecute(()->{setUp(f,place);deepest(f,a,25);Truant.remember(server,a.getUUID(),history());Truant.force(Truant.Turn.HELP);at(a,l,b,.5,0,-5.5,true);})
            .thenWaitUntil(()->h.assertTrue((Truant.record(server,a.getUUID()).getInt("Help")&TruantService.HELP_KNOCK)!=0,"from round the corner he knocks once the main is quiet"))
            .thenExecute(()->h.assertTrue(TruantService.phase(l)>=TruantService.VENT&&Truant.body(l).gesture()==Truant.REACH,"his knock came in the quiet, after the vent: "+TruantService.phase(l)+", his hand on the pipe: "+Truant.body(l).gesture()))
            .thenIdle(25)
            .thenExecute(()->h.assertTrue(Truant.body(l).gesture()==0,"and comes down again: "+Truant.body(l).gesture()))
            .thenWaitUntil(()->h.assertTrue(TruantService.phase(l)>=1&&TruantService.phase(l)<TruantService.SHIVER&&TruantFittingBlock.stage(l.getBlockState(b.offset(-1,2,-3)))==1,"the shiver shows on the pipe all the way back up the corridor"))
            .thenExecute(()->{vulnerable(a);hp[0]=a.getHealth();at(a,l,b,-.5,0,-10.5,true);})
            .thenWaitUntil(()->h.assertTrue(a.getHealth()<hp[0],"whoever is round the corner when it vents is scalded"))
            .thenExecute(()->{
                h.assertTrue(!Truant.record(server,a.getUUID()).getString("Harm").equals("knock"),"in a helpful meeting the steam is the hall's, not his");
                away(a,f);})
            .thenIdle(5)
            .thenExecute(()->{Truant.fresh();Truant.apart();TruantService.clearAll();Truant.force(Truant.Turn.KNOCK);vulnerable(a);at(a,l,b,-.5,0,-10.5,true);})
            .thenWaitUntil(()->h.assertTrue(Truant.record(server,a.getUUID()).getString("Harm").equals("knock")&&Truant.record(server,a.getUUID()).getInt("Scalded")==1,"turned, the same knock comes at the shiver, and the scald is kept against him"))
            .thenSucceed();
    }

    @GameTest(template="empty",batch="truant_lift",timeoutTicks=2400)
    public static void johnnyHoldsTheLiftThenLetsItGo(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=TruantService.LIFT;var b=f.base(place);var l=f.in;var server=l.getServer();hold(f,place);hold(f,LabyrinthPlace.JUNCTION);
        var a=NativeTestPlayers.survival(h,"lift_veteran");var c=NativeTestPlayers.survival(h,"lift_friend");f.players.add(a);f.players.add(c);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the lift is resident"))
            .thenExecute(()->{
                setUp(f,place);deepest(f,a,25);deepest(f,c,25);Truant.remember(server,a.getUUID(),history());
                h.assertTrue(TruantService.car(l,b)==TruantService.TOP&&l.getBlockState(b.offset(TruantService.LEDGE)).isAir()&&!l.getBlockState(b.offset(TruantService.LEDGE.below())).isAir(),"the car at the landing, a ledge in the shaft wall");
                Truant.force(Truant.Turn.HELP);at(a,l,b,-.5,TruantService.LANDING,-12.5,false);at(c,l,b,.5,TruantService.LANDING,-11.5,false);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.TOP&&Truant.body(l)!=null&&Truant.body(l).gesture()==Truant.HOLD,"he has hold of the brake while the car waits at the top"))
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.BOTTOM,"once everyone is aboard he lets it down"))
            .thenExecute(()->{
                h.assertTrue(a.getY()-b.getY()<TruantService.BOTTOM+1.6&&c.getY()-b.getY()<TruantService.BOTTOM+1.6,"and both ride it down");
                h.assertTrue((Truant.record(server,a.getUUID()).getInt("Help")&TruantService.HELP_BRAKE)!=0,"held for them");
                away(c,f);at(a,l,b,.5,TruantService.LANDING,-9.5,true);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.TOP,"empty, it comes back up for whoever is on the landing"))
            .thenExecute(()->{away(a,f);})
            .thenIdle(5)
            .thenExecute(()->{Truant.fresh();Truant.apart();TruantService.clearAll();Truant.force(Truant.Turn.BRAKE);Truant.remember(server,c.getUUID(),history());
                vulnerable(a);at(c,l,b,-.5,TruantService.LANDING,-12.5,false);at(a,l,b,.5,TruantService.LANDING,-11.2,false);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)<TruantService.TOP,"as the one he wants crosses the sill, he lets go: the car lurches"))
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.BOTTOM&&c.getY()-b.getY()<TruantService.BOTTOM+1.6,"it drops, and whoever was aboard rides it down"))
            .thenExecute(()->{
                // Test players do not simulate their own gravity (a client does): the fall down the empty shaft, as vanilla would land it.
                h.assertTrue(a.getY()-b.getY()>TruantService.LANDING-.1,"the one at the sill was not carried");
                at(a,l,b,.5,TruantService.BOTTOM+1,-11.2,false);a.causeFallDamage(TruantService.LANDING,1F,l.damageSources().fall());})
            .thenWaitUntil(()->h.assertTrue(Truant.record(server,a.getUUID()).getString("Harm").equals("brake")&&a.getHealth()<a.getMaxHealth(),"they fall after it, are hurt, and it is kept against him"))
            .thenExecute(()->{
                // Once more, and this time the friend aboard throws the car's own brake.
                away(a,f);away(c,f);})
            .thenIdle(5)
            .thenExecute(()->{TruantService.buildLift(l,b);Truant.fresh();Truant.apart();TruantService.clearAll();Truant.force(Truant.Turn.BRAKE);
                at(c,l,b,-.5,TruantService.LANDING,-12.5,false);at(a,l,b,.5,TruantService.LANDING,-11.2,false);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)<=TruantService.TOP-2,"let go again"))
            .thenExecute(()->{
                int y=TruantService.car(l,b);var brake=b.offset(1,y+1,TruantService.SHAFT_Z1);
                h.assertTrue(l.getBlockState(brake).useWithoutItem(l,c,new BlockHitResult(brake.getCenter(),Direction.EAST,brake,false)).consumesAction(),"the friend throws the car's brake");})
            .thenIdle(10)
            .thenExecute(()->h.assertTrue(TruantService.car(l,b)>TruantService.BOTTOM,"and it holds: "+TruantService.car(l,b)))
            .thenSucceed();
    }

    /** Where the car stands and where they do, for whoever reads that a case failed. */
    private static String where(ServerLevel l,BlockPos b,ServerPlayer... readers){
        var out=new StringBuilder("the car at "+TruantService.car(l,b));for(var p:readers)out.append(String.format(java.util.Locale.ROOT,", %s at (%.2f, %.2f, %.2f)",p.getGameProfile().getName(),p.getX()-b.getX(),p.getY()-b.getY(),p.getZ()-b.getZ()));return out.toString();
    }
    /** Whether any of a reader, or of their pet, is inside a block. */
    private static boolean walled(ServerLevel l,LivingEntity p){return !l.noCollision(p,p.getBoundingBox().deflate(1e-4));}
    /**
     * 0.4.851: from the foot the car had only ever gone up empty, for somebody on the landing. Whoever stepped back onto it, to go home by the stair, stood there for nothing; and whoever came back by the door
     * down there with the car up at the landing had nothing that would bring it.
     */
    @GameTest(template="empty",batch="truant_lift_back",timeoutTicks=2400)
    public static void theLiftComesForWhoeverIsAtItsFootAndTakesThemUpAgain(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=TruantService.LIFT;var b=f.base(place);var l=f.in;hold(f,place);var p=NativeTestPlayers.survival(h,"lift_back");f.players.add(p);String[] walled={null};
        h.onEachTick(()->{if(walled[0]==null&&f.chunks.ready()&&walled(l,p))walled[0]=where(l,b,p);});
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the lift is resident")).thenExecute(()->{setUp(f,place);Truant.force(Truant.Turn.HELP);at(p,l,b,.5,0,-.5,false);});
        // Only just on it, with their back half over the landing, where the shaft has its wall further down.
        seq=Afoot.walk(h,seq,"up the stair and onto the car",()->new Afoot(p,b).to(.5,TruantService.LANDING,-9.5).to(.5,TruantService.LANDING,-10.15));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.BOTTOM,"he lets them down: "+where(l,b,p))).thenIdle(100)
            .thenExecute(()->h.assertTrue(TruantService.car(l,b)==TruantService.BOTTOM&&p.getY()-b.getY()<.1,"whoever has come down with it is left where they are, however long they stand on it: "+where(l,b,p)));
        seq=Afoot.walk(h,seq,"off it to the way on",()->new Afoot(p,b).to(.5,0,-14.5));
        // And only just on it here too: their back half over the passage's floor, and the shaft's wall again over that.
        seq=Afoot.walk(h,seq,"and back onto it",()->new Afoot(p,b).to(.5,0,-12.85));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.TOP&&p.getY()-b.getY()>TruantService.LANDING-.1,"whoever steps on at the foot is taken up again: "+where(l,b,p)));
        seq=Afoot.walk(h,seq,"off it and down the stair to the door they came in by",()->new Afoot(p,b).to(.5,TruantService.LANDING,-9.5).find(.5,0,-.5));
        // Back by the door at the foot, with the car up at the landing.
        seq=seq.thenExecute(()->{h.assertTrue(TruantService.car(l,b)==TruantService.TOP,"the car stays up at the landing: "+where(l,b,p));at(p,l,b,.5,0,-14.5,false);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.BOTTOM,"it comes down empty for whoever is at the foot: "+where(l,b,p)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(p,b).to(.5,0,-12.5));
        seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.TOP&&p.getY()-b.getY()>TruantService.LANDING-.1,"and takes them up: "+where(l,b,p)))
            .thenExecute(()->h.assertTrue(walled[0]==null,"and nobody is carried into the wall of the shaft: "+walled[0])).thenSucceed();
    }
    /**
     * 0.4.851: a car stopped in the shaft with somebody on it had stayed there. Its brake could be eased off again and nothing came of it, and they had the walls of the shaft round them and the landing
     * too high over them to climb to. The same for a ride that a stop of the world had cut off.
     */
    @GameTest(template="empty",batch="truant_lift_stopped",timeoutTicks=2400)
    public static void aCarStoppedInTheShaftGoesOnDownOnceItsBrakeIsEased(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=TruantService.LIFT;var b=f.base(place);var l=f.in;var server=l.getServer();hold(f,place);hold(f,LabyrinthPlace.JUNCTION);
        var a=NativeTestPlayers.survival(h,"stopped_veteran");var c=NativeTestPlayers.survival(h,"stopped_friend");f.players.add(a);f.players.add(c);int[] y={0};
        java.util.function.Supplier<BlockPos> brake=()->b.offset(1,TruantService.car(l,b)+1,TruantService.SHAFT_Z1);
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the lift is resident"))
            .thenExecute(()->{setUp(f,place);deepest(f,a,25);deepest(f,c,25);Truant.remember(server,a.getUUID(),history());away(a,f);Truant.force(Truant.Turn.HELP);at(c,l,b,-.5,TruantService.LANDING,-12.5,false);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)<=TruantService.TOP-3,"he lets them down: "+where(l,b,c)))
            // What a stop of the world leaves of it: the car where it is, and nobody who remembers the ride.
            .thenExecute(()->{Truant.fresh();Truant.apart();TruantService.clearAll();})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.BOTTOM&&c.getY()-b.getY()<.1,"a ride cut off in the shaft goes on: "+where(l,b,c)))
            .thenExecute(()->away(c,f)).thenIdle(5)
            // Another day. The car is at the foot still, and comes up for the two of them.
            .thenExecute(()->{Truant.fresh();Truant.apart();TruantService.clearAll();Truant.force(Truant.Turn.BRAKE);at(a,l,b,.5,TruantService.LANDING,-9.5,true);at(c,l,b,-.5,TruantService.LANDING,-9.5,false);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.TOP,"it comes up for whoever is on the landing: "+where(l,b,a,c)))
            .thenExecute(()->{at(c,l,b,-.5,TruantService.LANDING,-12.5,false);at(a,l,b,.5,TruantService.LANDING,-11.2,true);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)<=TruantService.TOP-3,"he lets go: "+where(l,b,a,c)))
            .thenExecute(()->{Hand.on(h,c,brake.get(),"the car's own brake, from aboard");y[0]=TruantService.car(l,b);at(a,l,b,.5,TruantService.LANDING,-9.5,true);})
            .thenIdle(60)
            .thenExecute(()->{h.assertTrue(TruantService.car(l,b)==y[0]&&y[0]>TruantService.BOTTOM,"it holds while its brake is set: "+where(l,b,a,c));Hand.on(h,c,brake.get(),"the brake again");})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.BOTTOM&&c.getY()-b.getY()<.1,"with its brake eased off it goes on down with whoever is aboard: "+where(l,b,a,c)));
        Afoot.walk(h,seq,"off it to the way on",()->new Afoot(c,b).to(.5,0,-14.5)).thenSucceed();
    }
    /**
     * 0.4.851: one reader at the foot had kept the car up there with everybody else. It goes down now, and not onto anybody: with somebody in the pit under it, it hangs over them until they are out, and if they
     * stay there it takes whoever is on it up again. With one waiting at each end it goes to and fro between them.
     */
    @GameTest(template="empty",batch="truant_lift_foot",timeoutTicks=2400)
    public static void aReaderAtTheFootDoesNotKeepTheCarUpAndItComesDownOnNobody(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=TruantService.LIFT;var b=f.base(place);var l=f.in;hold(f,place);
        var a=NativeTestPlayers.survival(h,"foot_first");var c=NativeTestPlayers.survival(h,"foot_second");f.players.add(a);f.players.add(c);String[] walled={null};
        h.onEachTick(()->{if(walled[0]==null&&f.chunks.ready()&&(walled(l,a)||walled(l,c)))walled[0]=where(l,b,a,c);});
        Runnable hangs=()->h.assertTrue(TruantService.car(l,b)==2&&walled[0]==null,"it hangs over whoever stands in the pit: "+where(l,b,a,c)+(walled[0]==null?"":", and there was "+walled[0]));
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the lift is resident"))
            // Solid ground first, as the House has it: the pit's floor is the ground under the place.
            .thenExecute(()->{LabyrinthBuilder.prefillGameTest(l,f.origin,place);setUp(f,place);Truant.force(Truant.Turn.HELP);at(a,l,b,.5,-1,-12.2,false);at(c,l,b,.5,TruantService.LANDING,-12.5,false);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)<=2,"with one at the foot the car comes down for the other all the same: "+where(l,b,a,c))).thenIdle(40).thenExecute(hangs)
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.TOP&&c.getY()-b.getY()>TruantService.LANDING-.1,"with them still there it takes the other up again: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"off it and on again",()->new Afoot(c,b).to(.5,TruantService.LANDING,-9.5).to(.5,TruantService.LANDING,-12.5));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)<=2,"it comes down once more: "+where(l,b,a,c))).thenIdle(40).thenExecute(hangs);
        seq=Afoot.walk(h,seq,"out of the pit under it",()->new Afoot(a,b).to(.5,0,-14.5));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.BOTTOM&&c.getY()-b.getY()<.1,"and the rest of the way once they are out: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"off it past the first",()->new Afoot(c,b).to(-.5,0,-14.6));
        seq.thenExecute(()->h.assertTrue(walled[0]==null,"with nobody in a block on the way: "+walled[0]))
            .thenExecute(()->at(c,l,b,.5,TruantService.LANDING,-9.5,false))
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.TOP,"with one at each end it comes up: "+where(l,b,a,c)))
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TruantService.BOTTOM,"and goes down again: "+where(l,b,a,c))).thenSucceed();
    }

    // 0.4.851: what a second look at the lift found, each by itself. How it had been, in these comments, is how the lift was after the first of its mends in 0.4.851.
    private static final int TOP=TruantService.TOP,BOTTOM=TruantService.BOTTOM,LANDING=TruantService.LANDING;
    private static final String HANGS="The car stops over your head and hangs there.",SHORT="The car stops short of the bottom. Someone is in the pit under it.";
    /** The lift as it is built, on solid ground as the House has it, and him in it to help. */
    private static void anew(LiteraryTests.Fixture f){LabyrinthBuilder.prefillGameTest(f.in,f.origin,TruantService.LIFT);setUp(f,TruantService.LIFT);Truant.force(Truant.Turn.HELP);}
    /** A case that begins there, with its readers set down in it. */
    private static GameTestSequence lift(GameTestHelper h,LiteraryTests.Fixture f,Runnable down){return h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the lift is resident")).thenExecute(()->{anew(f);down.run();});}
    /** Their torch, set down on this block or hung on it. The car's floor has something to say to a hand, so there they stoop, as a player does to set something down on what takes the click. */
    private static void torch(GameTestHelper h,ServerPlayer p,BlockPos on,Direction side,String what){p.setShiftKeyDown(true);Hand.on(h,p,on,look->true,hit->hit.getDirection()==side,what);p.setShiftKeyDown(false);}
    /** One tick of a reader's own game, with these keys held down: ahead, the way they face, and the jump. */
    private static void keys(ServerPlayer p,float yaw,boolean ahead,boolean jump){p.setNoGravity(false);p.setYRot(yaw);p.setYHeadRot(yaw);p.zza=ahead?1:0;p.xxa=0;p.setJumping(jump);p.doTick();}
    /** A torch comes off with a jump of its own, and may lie a step to the side: they go to wherever one lies, and pick it up as they come by. */
    private static void fetch(ServerLevel l,BlockPos b,ServerPlayer p){
        var lying=lying(l,b);if(lying.isEmpty()){keys(p,180,false,false);return;}
        double x=lying.getFirst().getX()-p.getX(),z=lying.getFirst().getZ()-p.getZ();keys(p,(float)Math.toDegrees(Math.atan2(-x,z)),x*x+z*z>.5,false);
    }
    private static java.util.List<ItemEntity> lying(ServerLevel l,BlockPos b){return l.getEntitiesOfClass(ItemEntity.class,new AABB(b.offset(0,4,-12)).inflate(3,6,3),e->e.getItem().is(Items.TORCH));}
    /** What has become of their torches, for whoever reads that a case failed. */
    private static String torches(ServerLevel l,BlockPos b,ServerPlayer p){return "they have "+p.getInventory().countItem(Items.TORCH)+", the House keeps "+PlacedLights.count(l.getServer())+", lying about "+lying(l,b).stream().map(e->String.valueOf(e.position().subtract(Vec3.atLowerCornerOf(b)))).toList();}
    private static boolean on(ServerLevel l,BlockPos b,ServerPlayer p,int end){return TruantService.car(l,b)==end&&Math.abs(p.getY()-b.getY()-end-1)<.1;}
    private static BlockPos carBrake(ServerLevel l,BlockPos b){return b.offset(1,TruantService.car(l,b)+1,TruantService.SHAFT_Z1);}
    private static boolean set(ServerLevel l,BlockPos b){return TruantFittingBlock.stage(l.getBlockState(carBrake(l,b)))==1;}

    /**
     * 0.4.851: he lets nobody down who has just come up. Whoever was in the air over the ledge had passed for somebody falling down the shaft after the car, and so for one who has come with it: they hopped off the
     * ledge onto the car, and he held it for good.
     */
    @GameTest(template="empty",batch="truant_lift_hop",timeoutTicks=2400)
    public static void whoeverHopsOffTheLedgeOntoTheCarIsLetDown(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"lift_hop");f.players.add(p);int[] t={0};
        var seq=lift(h,f,()->{});
        for(int jump:new int[]{1,2,3,4}){
            seq=seq.thenExecute(()->{anew(f);at(p,l,b,.5,LANDING,-9.5,false);t[0]=0;});
            seq=Afoot.walk(h,seq,"over the corner of the car into the ledge",()->new Afoot(p,b).to(-.6,LANDING,-10.5).to(-1.65,LANDING,-10.5));
            seq=seq.thenWaitUntil(()->{boolean there=p.getX()-b.getX()>.4;keys(p,-90,!there,t[0]++==jump);h.assertTrue(there&&p.onGround(),"off the ledge onto the car: "+where(l,b,p));})
                .thenWaitUntil(()->h.assertTrue(on(l,b,p,BOTTOM),"he lets them down when they jump "+jump+" ticks after setting off: "+where(l,b,p)));
        }
        seq.thenSucceed();
    }
    /** 0.4.851: it comes up a step at a time, and whoever does not wait for the last of them drops onto it. They too had passed for somebody who has come up with it. */
    @GameTest(template="empty",batch="truant_lift_early",timeoutTicks=2400)
    public static void whoeverIsOnTheCarBeforeItIsAllTheWayUpIsLetDown(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"lift_early");f.players.add(p);
        lift(h,f,()->at(p,l,b,.5,LANDING,-12.5,false)).thenWaitUntil(()->h.assertTrue(on(l,b,p,BOTTOM),"he lets them down: "+where(l,b,p)))
            .thenExecute(()->at(p,l,b,-.5,LANDING,-9.75,false)).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)>=4,"another day it comes up for them: "+where(l,b,p)))
            .thenWaitUntil(()->{keys(p,180,p.getZ()-b.getZ()>-11,false);h.assertTrue(p.onGround()&&p.getZ()-b.getZ()<-10.4,"they step off the landing onto it: "+where(l,b,p));})
            .thenExecute(()->h.assertTrue(TruantService.car(l,b)<TOP,"before it is up: "+where(l,b,p)))
            .thenWaitUntil(()->h.assertTrue(on(l,b,p,BOTTOM),"and he lets them down: "+where(l,b,p))).thenSucceed();
    }
    /** 0.4.851: the same at the foot, where they jump up onto it as it comes down. */
    @GameTest(template="empty",batch="truant_lift_early_foot",timeoutTicks=2400)
    public static void whoeverIsOnTheCarBeforeItIsAllTheWayDownIsTakenUp(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"lift_early_foot");f.players.add(p);
        lift(h,f,()->at(p,l,b,.5,0,-14.7,false)).thenWaitUntil(()->{keys(p,0,false,false);h.assertTrue(TruantService.car(l,b)<=2,"it comes down for them: "+where(l,b,p));})
            .thenWaitUntil(()->{double z=p.getZ()-b.getZ();keys(p,0,z<-12,z>-13.9&&z<-13);h.assertTrue(p.onGround()&&z>-13,"they jump up onto it: "+where(l,b,p));})
            .thenExecute(()->h.assertTrue(TruantService.car(l,b)>BOTTOM,"before it is down: "+where(l,b,p)))
            .thenWaitUntil(()->h.assertTrue(on(l,b,p,TOP),"and it takes them up: "+where(l,b,p))).thenSucceed();
    }

    /** 0.4.851: the car's own brake had held it between its ends only. Whoever set it down at the foot was carried up all the same. */
    @GameTest(template="empty",batch="truant_lift_brake_foot",timeoutTicks=2400)
    public static void theCarsBrakeHoldsItAtTheFootUntilItIsEasedOff(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"brake_foot");f.players.add(p);
        var seq=lift(h,f,()->at(p,l,b,.5,0,-14.5,false)).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for them: "+where(l,b,p)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(p,b).to(.5,0,-12.4));
        seq.thenExecute(()->Hand.on(h,p,carBrake(l,b),"the car's own brake, from aboard")).thenIdle(100)
            .thenExecute(()->{h.assertTrue(on(l,b,p,BOTTOM)&&set(l,b),"it holds at the foot while its brake is set: "+where(l,b,p)+", the brake set "+set(l,b));Hand.on(h,p,carBrake(l,b),"the brake again");})
            .thenWaitUntil(()->h.assertTrue(on(l,b,p,TOP),"with its brake eased off it takes them up: "+where(l,b,p))).thenSucceed();
    }
    /** 0.4.851: and at the landing, where whoever set it was let down all the same. */
    @GameTest(template="empty",batch="truant_lift_brake_landing",timeoutTicks=2400)
    public static void theCarsBrakeHoldsItAtTheLandingUntilItIsEasedOff(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"brake_landing");f.players.add(p);
        var seq=lift(h,f,()->at(p,l,b,.5,LANDING,-9.5,false));
        seq=Afoot.walk(h,seq,"onto the car",()->new Afoot(p,b).to(.5,LANDING,-12.4));
        seq.thenExecute(()->Hand.on(h,p,carBrake(l,b),"the car's own brake, from aboard")).thenIdle(100)
            .thenExecute(()->{h.assertTrue(on(l,b,p,TOP)&&set(l,b),"it holds at the landing while its brake is set: "+where(l,b,p)+", the brake set "+set(l,b));Hand.on(h,p,carBrake(l,b),"the brake again");})
            .thenWaitUntil(()->h.assertTrue(on(l,b,p,BOTTOM),"with its brake eased off he lets them down: "+where(l,b,p))).thenSucceed();
    }
    /** 0.4.851: and when he lets go for somebody, with a friend of theirs aboard who had set it before. */
    @GameTest(template="empty",batch="truant_lift_brake_turned",timeoutTicks=2400)
    public static void theCarsBrakeHoldsItWhenHeLetsGo(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;var server=l.getServer();hold(f,TruantService.LIFT);
        var a=NativeTestPlayers.survival(h,"turned_wanted");var c=NativeTestPlayers.survival(h,"turned_friend");f.players.add(a);f.players.add(c);
        var seq=lift(h,f,()->{deepest(f,a,25);deepest(f,c,25);Truant.remember(server,a.getUUID(),history());Truant.force(Truant.Turn.BRAKE);at(a,l,b,-.5,LANDING,-9.5,false);at(c,l,b,.5,LANDING,-9.5,false);});
        seq=Afoot.walk(h,seq,"the friend onto the car",()->new Afoot(c,b).to(.5,LANDING,-12.4));
        seq=seq.thenExecute(()->{Hand.on(h,c,carBrake(l,b),"the car's own brake, from aboard");NativeTestPlayers.messages(a);});
        seq=Afoot.walk(h,seq,"over the sill",()->new Afoot(a,b).to(-.5,LANDING,-10.9));
        seq.thenWaitUntil(()->h.assertTrue(NativeTestPlayers.messages(a).stream().anyMatch(m->m.contains("Mind the gap.")),"he lets go for the one he wants")).thenIdle(40)
            .thenExecute(()->{h.assertTrue(on(l,b,a,TOP)&&on(l,b,c,TOP)&&set(l,b),"its own brake holds it: "+where(l,b,a,c));Hand.on(h,c,carBrake(l,b),"the brake again");})
            .thenWaitUntil(()->h.assertTrue(on(l,b,a,BOTTOM)&&on(l,b,c,BOTTOM)&&a.getHealth()==a.getMaxHealth(),"with its brake eased off it goes down gently with them both: "+where(l,b,a,c))).thenSucceed();
    }
    /** 0.4.851: whoever waits at the other end cannot get at the car's brake. Set, it keeps the car from nobody once whoever set it has stepped off. */
    @GameTest(template="empty",batch="truant_lift_brake_empty",timeoutTicks=2400)
    public static void aBrakeLeftSetKeepsTheCarFromNobodyElse(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);
        var a=NativeTestPlayers.survival(h,"brake_waits");var c=NativeTestPlayers.survival(h,"brake_leaves");f.players.add(a);f.players.add(c);
        var seq=lift(h,f,()->{at(a,l,b,.5,0,-14.6,false);at(c,l,b,-.5,0,-14.6,false);}).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for them: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(c,b).to(.5,0,-12.4));
        seq=seq.thenExecute(()->Hand.on(h,c,carBrake(l,b),"the car's own brake, from aboard"));
        seq=Afoot.walk(h,seq,"and off it",()->new Afoot(c,b).to(-.5,0,-14.6));
        seq=seq.thenExecute(()->{h.assertTrue(set(l,b),"the brake is left set");at(a,l,b,.5,LANDING,-9.5,false);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TOP,"empty, it goes to whoever is on the landing: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"onto it up there",()->new Afoot(a,b).to(.5,LANDING,-12.4));
        seq.thenWaitUntil(()->h.assertTrue(on(l,b,a,BOTTOM),"and lets them down: "+where(l,b,a,c)+", the brake set "+set(l,b))).thenSucceed();
    }

    /** 0.4.851: beside the car's brake a body can stand with its middle past the edge of the car, in the recess the chains hang in. Whoever did on the way up was no longer aboard, and it went down again with them. */
    @GameTest(template="empty",batch="truant_lift_corner",timeoutTicks=2400)
    public static void whoeverStandsInTheCornerByTheChainsIsTakenUpToo(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"lift_corner");f.players.add(p);double[] x={0};
        var seq=lift(h,f,()->at(p,l,b,.5,0,-14.5,false)).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for them: "+where(l,b,p)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(p,b).to(.5,0,-12.5));
        seq.thenWaitUntil(()->{keys(p,-90,true,false);x[0]=Math.max(x[0],p.getX()-b.getX());h.assertTrue(on(l,b,p,TOP),"it takes them up as they press into the corner by the chains: "+where(l,b,p));})
            .thenExecute(()->h.assertTrue(x[0]>2.1,"they were in that corner: "+x[0])).thenSucceed();
    }
    /** 0.4.851: the car is open to the ledge on one side, up at the landing, and under the ledge is the wall of the shaft. Whoever stood with a shoulder in that opening was carried down into it. */
    @GameTest(template="empty",batch="truant_lift_side",timeoutTicks=2400)
    public static void whoeverStandsHalfInTheLedgesOpeningIsLetDownClearOfTheWall(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"lift_side");f.players.add(p);String[] walled={null};
        h.onEachTick(()->{if(walled[0]==null&&f.chunks.ready()&&walled(l,p))walled[0]=where(l,b,p);});
        var seq=lift(h,f,()->at(p,l,b,.5,LANDING,-9.5,false));
        seq=Afoot.walk(h,seq,"onto the car and half into the ledge",()->new Afoot(p,b).to(-.6,LANDING,-10.6).to(-.95,LANDING,-10.6));
        seq.thenWaitUntil(()->h.assertTrue(on(l,b,p,BOTTOM),"he lets them down: "+where(l,b,p))).thenExecute(()->h.assertTrue(walled[0]==null,"and nobody is carried into the wall of the shaft: "+walled[0])).thenSucceed();
    }
    /** 0.4.851: and the same as he lets go, with somebody aboard who makes for the ledge. */
    @GameTest(template="empty",batch="truant_lift_side_drop",timeoutTicks=2400)
    public static void whoeverMakesForTheLedgeAsTheCarDropsIsNotDraggedDownInTheWall(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;var server=l.getServer();hold(f,TruantService.LIFT);
        var a=NativeTestPlayers.survival(h,"side_wanted");var c=NativeTestPlayers.survival(h,"side_friend");f.players.add(a);f.players.add(c);String[] walled={null};
        h.onEachTick(()->{if(walled[0]==null&&f.chunks.ready()&&walled(l,c))walled[0]=where(l,b,a,c);});
        var seq=lift(h,f,()->{deepest(f,a,25);deepest(f,c,25);Truant.remember(server,a.getUUID(),history());Truant.force(Truant.Turn.BRAKE);at(a,l,b,.5,LANDING,-9.5,true);at(c,l,b,-.5,LANDING,-9.5,false);});
        seq=Afoot.walk(h,seq,"the friend onto the car and half into the ledge",()->new Afoot(c,b).to(-.6,LANDING,-10.6).to(-.96,LANDING,-10.6));
        seq.thenExecute(()->{vulnerable(c);at(a,l,b,.5,LANDING,-11.2,true);}).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)<TOP,"he lets go: "+where(l,b,a,c)))
            .thenWaitUntil(()->{keys(c,90,true,false);h.assertTrue(on(l,b,c,BOTTOM),"it drops with whoever is aboard: "+where(l,b,a,c)+", in the wall of the shaft "+walled[0]);})
            .thenExecute(()->h.assertTrue(walled[0]==null&&c.getHealth()==c.getMaxHealth(),"and nobody is dragged down in the wall of the shaft: "+walled[0]+", health "+c.getHealth())).thenSucceed();
    }
    /** 0.4.851: over the car at the landing the shaft has a ceiling, just clear of a head. Whoever was in the middle of a jump as the car took its last step up was put into it. */
    @GameTest(template="empty",batch="truant_lift_ceiling",timeoutTicks=2400)
    public static void aJumpOnTheWayUpPutsNobodysHeadInTheCeiling(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"lift_ceiling");f.players.add(p);String[] walled={null};int[] t={0};
        h.onEachTick(()->{if(walled[0]==null&&f.chunks.ready()&&walled(l,p))walled[0]=where(l,b,p);});
        var seq=lift(h,f,()->at(p,l,b,.5,0,-14.5,false)).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for them: "+where(l,b,p)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(p,b).to(.5,0,-11.5));
        seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TOP-1,"it takes them up: "+where(l,b,p)))
            .thenWaitUntil(()->{keys(p,180,false,t[0]++==0);h.assertTrue(on(l,b,p,TOP)&&p.onGround(),"all the way: "+where(l,b,p));})
            .thenExecute(()->h.assertTrue(walled[0]==null,"with their head in no ceiling: "+walled[0])).thenSucceed();
    }

    /**
     * 0.4.851: the empty car comes down for somebody at the foot, and hangs over them if they are in the pit by then. It had hung there as long as they stayed, and whoever was on the landing stood before an open shaft. It goes back
     * up to them now, waits there until the pit is clear, and comes down.
     */
    @GameTest(template="empty",batch="truant_lift_hangs",timeoutTicks=2400)
    public static void aCarThatHangsOverSomebodyGoesBackToWhoeverIsOnTheLanding(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);
        var a=NativeTestPlayers.survival(h,"hangs_pit");var c=NativeTestPlayers.survival(h,"hangs_landing");f.players.add(a);f.players.add(c);int[] t={0};
        var seq=lift(h,f,()->{at(a,l,b,.5,0,-14.5,false);at(c,l,b,.5,LANDING,-9.5,false);}).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)<=TOP-2,"with one at each end it goes down: "+where(l,b,a,c)));
        seq=seq.thenWaitUntil(()->{keys(a,0,a.getZ()-b.getZ()<-12,false);h.assertTrue(a.onGround()&&a.getY()-b.getY()<-.9,"the one down there steps into the pit: "+where(l,b,a,c));})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==2&&NativeTestPlayers.messages(a).contains(HANGS),"it hangs over them: "+where(l,b,a,c)))
            .thenWaitUntil(()->{t[0]++;h.assertTrue(TruantService.car(l,b)==TOP,"it goes back to whoever is on the landing: "+where(l,b,a,c));})
            .thenExecute(()->h.assertTrue(t[0]>=80&&t[0]<=160,"after some five seconds: "+t[0])).thenIdle(200)
            .thenExecute(()->h.assertTrue(TruantService.car(l,b)==TOP,"and stays there while somebody is in the pit: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"down the stair",()->new Afoot(c,b).find(.5,0,-.5));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==2,"with nobody on the landing it comes down over them again: "+where(l,b,a,c))).thenIdle(200)
            .thenExecute(()->h.assertTrue(TruantService.car(l,b)==2,"and hangs there: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"and back up it",()->new Afoot(c,b).find(.5,LANDING,-9.5));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TOP,"it goes up to whoever is there now: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"out of the pit",()->new Afoot(a,b).to(.5,0,-14.5));
        seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"once the pit is clear it comes down: "+where(l,b,a,c))).thenSucceed();
    }
    /**
     * 0.4.851: with somebody in the pit the car takes whoever is on it up again, and it had held them there for good: they passed for somebody who has only just come up. It waits with them until the pit is clear, and then comes down. Both of
     * them are told as it stops what it is that keeps it.
     */
    @GameTest(template="empty",batch="truant_lift_again",timeoutTicks=2400)
    public static void whoeverIsBroughtBackUpGoesDownOnceThePitIsClear(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);
        var a=NativeTestPlayers.survival(h,"again_pit");var c=NativeTestPlayers.survival(h,"again_rider");f.players.add(a);f.players.add(c);var told=new java.util.ArrayList<String>();
        h.onEachTick(()->{if(f.chunks.ready())told.addAll(NativeTestPlayers.messages(c));});
        var seq=lift(h,f,()->at(a,l,b,.5,0,-14.5,false));
        seq=Afoot.walk(h,seq,"into the pit",()->new Afoot(a,b).to(.5,-1,-11.4));
        seq=seq.thenExecute(()->{anew(f);at(c,l,b,.5,LANDING,-9.5,false);});
        seq=Afoot.walk(h,seq,"onto the car",()->new Afoot(c,b).to(.5,LANDING,-12.4));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==2&&NativeTestPlayers.messages(a).contains(HANGS),"it hangs over the one in the pit: "+where(l,b,a,c)))
            .thenExecute(()->h.assertTrue(told.contains(SHORT),"and whoever is on it is told why: "+told))
            .thenWaitUntil(()->h.assertTrue(on(l,b,c,TOP),"it takes them up again: "+where(l,b,a,c))).thenIdle(200)
            .thenExecute(()->h.assertTrue(on(l,b,c,TOP),"and stays there while somebody is in the pit: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"out of the pit",()->new Afoot(a,b).to(.5,0,-14.5));
        seq.thenWaitUntil(()->h.assertTrue(on(l,b,c,BOTTOM),"once the pit is clear it comes down with them: "+where(l,b,a,c))).thenIdle(100)
            .thenExecute(()->h.assertTrue(on(l,b,c,BOTTOM),"and leaves them there: "+where(l,b,a,c))).thenSucceed();
    }
    /**
     * 0.4.851: whoever has come down with the car, stays on it and quits the game, was taken up to the landing as soon as they were back. Nobody remembers by then where they are from. At the foot they are let be, and stepping off it and on
     * again takes them up.
     */
    @GameTest(template="empty",batch="truant_lift_quit",timeoutTicks=2400)
    public static void whoeverComesBackIntoTheGameOnTheCarAtTheFootIsLeftThere(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var first=NativeTestPlayers.survival(h,"quit_foot");f.players.add(first);ServerPlayer[] p={first};
        var seq=lift(h,f,()->at(first,l,b,.5,LANDING,-9.5,false));
        seq=Afoot.walk(h,seq,"onto the car",()->new Afoot(first,b).to(.5,LANDING,-12.4));
        seq=seq.thenWaitUntil(()->h.assertTrue(on(l,b,first,BOTTOM),"he lets them down: "+where(l,b,first)))
            .thenExecute(()->{f.players.remove(first);NativeTestPlayers.remove(first);}).thenIdle(100)
            .thenExecute(()->{p[0]=NativeTestPlayers.survival(h,"quit_foot",first.getUUID());f.players.add(p[0]);p[0].setNoGravity(false);
                h.assertTrue(p[0].serverLevel()==l&&on(l,b,p[0],BOTTOM),"they are back where they were: "+where(l,b,p[0]));}).thenIdle(300)
            .thenExecute(()->h.assertTrue(on(l,b,p[0],BOTTOM),"and are left there: "+where(l,b,p[0])));
        seq=Afoot.walk(h,seq,"off it",()->new Afoot(p[0],b).to(.5,0,-14.5));
        seq=Afoot.walk(h,seq,"and on again",()->new Afoot(p[0],b).to(.5,0,-12.4));
        seq.thenWaitUntil(()->h.assertTrue(on(l,b,p[0],TOP),"and it takes them up: "+where(l,b,p[0]))).thenSucceed();
    }
    /**
     * 0.4.851: the car comes down on nobody, but whoever quits the game in the pit is not there to be seen, and may be back when it has come down to somebody else. They can do no more than lie flat under its floor then. It goes up off
     * them, and they climb out.
     */
    @GameTest(template="empty",batch="truant_lift_under",timeoutTicks=2400)
    public static void whoeverComesBackIntoTheGameUnderTheCarCanClimbOut(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);
        var first=NativeTestPlayers.survival(h,"under_pit");var c=NativeTestPlayers.survival(h,"under_waits");f.players.add(first);f.players.add(c);ServerPlayer[] back={null};
        var seq=lift(h,f,()->{at(first,l,b,.5,0,-14.5,false);at(c,l,b,-.5,0,-14.5,false);});
        seq=Afoot.walk(h,seq,"into the pit",()->new Afoot(first,b).to(.5,-1,-11.4));
        seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==2,"the car hangs over them: "+where(l,b,first,c)))
            .thenExecute(()->{f.players.remove(first);NativeTestPlayers.remove(first);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"they quit, and it comes down to the other: "+where(l,b,c)))
            .thenExecute(()->{back[0]=NativeTestPlayers.survival(h,"under_pit",first.getUUID());f.players.add(back[0]);
                // A second goes by before a player who joins can press a key, and they lie flat under the boards by then.
                for(int i=0;i<20;i++)keys(back[0],180,false,false);
                h.assertTrue(back[0].serverLevel()==l&&back[0].getY()-b.getY()<-.9&&TruantService.car(l,b)==BOTTOM,"they are back where they were, with the car over them: "+where(l,b,back[0],c));})
            .thenWaitUntil(()->{keys(back[0],180,true,true);h.assertTrue(back[0].getY()-b.getY()>-.1&&back[0].getZ()-b.getZ()<-13.3,"it goes up off them and they climb out into the passage: "+where(l,b,back[0],c));})
            .thenWaitUntil(()->{keys(back[0],180,false,false);h.assertTrue(TruantService.car(l,b)==BOTTOM,"and it comes down again: "+where(l,b,back[0],c));}).thenSucceed();
    }
    /** 0.4.851: the first place to wait for the car is the very edge of the passage. Whoever stood there, no more than a shoulder over the pit, had kept it hanging over them. */
    @GameTest(template="empty",batch="truant_lift_edge",timeoutTicks=2400)
    public static void whoeverWaitsAtTheEdgeOfThePassageDoesNotKeepTheCarUp(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"lift_edge");f.players.add(p);String[] walled={null};
        h.onEachTick(()->{if(walled[0]==null&&f.chunks.ready()&&walled(l,p))walled[0]=where(l,b,p);});
        var seq=lift(h,f,()->at(p,l,b,.5,0,-14.5,false));
        seq=Afoot.walk(h,seq,"to the edge of the passage",()->new Afoot(p,b).to(.5,0,-13.05));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes all the way down to them: "+where(l,b,p)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(p,b).to(.5,0,-12.4));
        seq.thenWaitUntil(()->h.assertTrue(on(l,b,p,TOP),"and takes them up: "+where(l,b,p))).thenExecute(()->h.assertTrue(walled[0]==null,"with no part of them in its boards: "+walled[0])).thenSucceed();
    }

    /** 0.4.851: the car laid its boards over whatever stood in the shaft. A torch that a reader set down in the dark of the pit was gone without a trace. */
    @GameTest(template="empty",batch="truant_lift_torch_pit",timeoutTicks=2400)
    public static void aTorchSetDownInThePitLiesOnTheCarOnceItIsDown(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;var server=l.getServer();hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"torch_pit");f.players.add(p);var spot=b.offset(0,BOTTOM,-12);
        var seq=lift(h,f,()->{at(p,l,b,.5,0,-14.5,false);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.TORCH));});
        seq=Afoot.walk(h,seq,"into the pit",()->new Afoot(p,b).to(.5,-1,-11.4));
        seq=seq.thenExecute(()->{torch(h,p,spot.below(),Direction.UP,"the floor of the pit");
            h.assertTrue(l.getBlockState(spot).is(Blocks.TORCH)&&p.getUUID().equals(PlacedLights.setter(server,spot))&&p.getMainHandItem().isEmpty(),"they set their torch down on it: "+l.getBlockState(spot));});
        seq=Afoot.walk(h,seq,"out of the pit around it",()->new Afoot(p,b).to(1.4,-1,-12.4).to(1.4,0,-14.4));
        seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"the car comes down: "+where(l,b,p)))
            .thenWaitUntil(()->{fetch(l,b,p);h.assertTrue(p.getInventory().countItem(Items.TORCH)==1&&PlacedLights.count(server)==0,"their torch lies on it for them to pick up: "+torches(l,b,p));}).thenSucceed();
    }
    /** 0.4.851: the same on the way up, with one on the wall of the shaft and one on the car's own floor. */
    @GameTest(template="empty",batch="truant_lift_torch_up",timeoutTicks=2400)
    public static void torchesInTheWayOfTheCarGoingUpComeOffAndLieOnIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;var server=l.getServer();hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"torch_up");f.players.add(p);
        var floor=b.offset(1,0,-11);var wall=b.offset(0,3,-13);
        var seq=lift(h,f,()->{at(p,l,b,.5,0,-14.5,false);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.TORCH,2));}).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for them: "+where(l,b,p)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(p,b).to(.5,0,-11.5));
        seq.thenExecute(()->{torch(h,p,floor.below(),Direction.UP,"the car's floor");torch(h,p,wall.north(),Direction.SOUTH,"the wall of the shaft");
            h.assertTrue(l.getBlockState(floor).is(Blocks.TORCH)&&l.getBlockState(wall).is(Blocks.WALL_TORCH)&&PlacedLights.count(server)==2,"one stands on the car, one hangs over the passage: "+l.getBlockState(floor)+", "+l.getBlockState(wall));})
            .thenWaitUntil(()->{keys(p,180,false,false);h.assertTrue(on(l,b,p,TOP),"it takes them up: "+where(l,b,p));})
            .thenWaitUntil(()->{fetch(l,b,p);h.assertTrue(p.getInventory().countItem(Items.TORCH)==2&&PlacedLights.count(server)==0,"both lie on it for them to pick up: "+torches(l,b,p));}).thenSucceed();
    }
    /** 0.4.851: and going down, a torch on the car's floor had stayed behind, in the air over the open shaft. */
    @GameTest(template="empty",batch="truant_lift_torch_down",timeoutTicks=2400)
    public static void aTorchOnTheCarsFloorDoesNotStayInTheAirAsItGoesDown(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;var server=l.getServer();hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"torch_down");f.players.add(p);var floor=b.offset(1,LANDING,-12);
        var seq=lift(h,f,()->{at(p,l,b,.5,LANDING,-9.5,false);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.TORCH));});
        seq=Afoot.walk(h,seq,"onto the car",()->new Afoot(p,b).to(.5,LANDING,-11.5));
        seq.thenExecute(()->{torch(h,p,floor.below(),Direction.UP,"the car's floor");h.assertTrue(l.getBlockState(floor).is(Blocks.TORCH)&&PlacedLights.count(server)==1,"their torch stands on it: "+l.getBlockState(floor));})
            .thenWaitUntil(()->{keys(p,180,false,false);h.assertTrue(on(l,b,p,BOTTOM),"he lets them down: "+where(l,b,p));})
            .thenWaitUntil(()->{fetch(l,b,p);h.assertTrue(l.getBlockState(floor).isAir()&&p.getInventory().countItem(Items.TORCH)==1&&PlacedLights.count(server)==0,"their torch comes down with them: over the shaft there is "+l.getBlockState(floor)+", "+torches(l,b,p));}).thenSucceed();
    }
    private static boolean chalked(ServerLevel l,BlockPos at){return l.getBlockState(at).getBlock() instanceof ChalkMarkBlock;}
    /** 0.4.851: an arrow that a reader had chalked on the car's floor stayed behind as well, in the air over the open shaft. */
    @GameTest(template="empty",batch="truant_lift_chalk_down",timeoutTicks=2400)
    public static void whatIsChalkedOnTheCarGoesDownWithIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"chalk_down");f.players.add(p);var up=b.offset(1,LANDING,-12);var down=b.offset(1,0,-12);
        var seq=lift(h,f,()->{at(p,l,b,.5,LANDING,-9.5,false);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(LabyrinthRegistry.CHALK.get()));});
        seq=Afoot.walk(h,seq,"onto the car",()->new Afoot(p,b).to(.5,LANDING,-11.5));
        seq.thenExecute(()->{Hand.on(h,p,up.below(),"the car's floor");h.assertTrue(chalked(l,up),"they chalk an arrow on it: "+l.getBlockState(up));})
            .thenWaitUntil(()->h.assertTrue(on(l,b,p,BOTTOM),"he lets them down: "+where(l,b,p)))
            .thenExecute(()->h.assertTrue(!chalked(l,up)&&chalked(l,down),"it comes down with them: over the shaft there is "+l.getBlockState(up)+", on the car "+l.getBlockState(down))).thenSucceed();
    }
    /** 0.4.851: and on the way up the car's floor was laid over it. */
    @GameTest(template="empty",batch="truant_lift_chalk_up",timeoutTicks=2400)
    public static void whatIsChalkedOnTheCarGoesUpWithItAndIsStillTheirsToRubOut(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"chalk_up");f.players.add(p);var up=b.offset(1,LANDING,-12);var down=b.offset(1,0,-12);
        var seq=lift(h,f,()->{at(p,l,b,.5,0,-14.5,false);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(LabyrinthRegistry.CHALK.get()));}).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for them: "+where(l,b,p)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(p,b).to(.5,0,-11.5));
        seq.thenExecute(()->{Hand.on(h,p,down.below(),"the car's floor");h.assertTrue(chalked(l,down),"they chalk an arrow on it: "+l.getBlockState(down));})
            .thenWaitUntil(()->h.assertTrue(on(l,b,p,TOP),"it takes them up: "+where(l,b,p)))
            .thenExecute(()->{h.assertTrue(chalked(l,up),"their arrow comes up with them: on the car there is "+l.getBlockState(up));p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);Hand.on(h,p,up,"the arrow, with an empty hand");
                h.assertTrue(l.getBlockState(up).isAir(),"and is theirs to rub out still: "+NativeTestPlayers.messages(p));}).thenSucceed();
    }

    /** 0.4.851: a ride up that a stop of the world had cut off went down again, back to the foot. */
    @GameTest(template="empty",batch="truant_lift_stop_up",timeoutTicks=2400)
    public static void aRideUpThatAStopCutsOffGoesOnUp(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"stop_up");f.players.add(p);
        var seq=lift(h,f,()->at(p,l,b,.5,0,-14.5,false)).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for them: "+where(l,b,p)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(p,b).to(.5,0,-12.4));
        seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==3,"it takes them up: "+where(l,b,p)))
            // What a stop of the world leaves of it: the car where it is, what is saved, and nobody who remembers the ride.
            .thenExecute(()->{Truant.fresh();Truant.apart();TruantService.clearAll();f.reload();})
            .thenWaitUntil(()->h.assertTrue(on(l,b,p,TOP),"and goes on up after the stop: "+where(l,b,p))).thenIdle(100)
            .thenExecute(()->h.assertTrue(on(l,b,p,TOP),"where they are let be: "+where(l,b,p))).thenSucceed();
    }

    /**
     * 0.4.851: two readers of one lift, and one of them always at the end where the car is not. The one down there is fetched up and the one up there let down, whoever goes first, and nobody has the car's floor or the wall of the
     * shaft in them on the way. He holds it for whoever is still up there; so one goes down alone only with the other at the foot.
     */
    @GameTest(template="empty",batch="truant_lift_two",timeoutTicks=2400)
    public static void twoReadersAtOppositeEndsBothGetDownAndBothGetUp(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);hold(f,LabyrinthPlace.JUNCTION);
        var a=NativeTestPlayers.survival(h,"two_above");var c=NativeTestPlayers.survival(h,"two_below");f.players.add(a);f.players.add(c);String[] walled={null};
        h.onEachTick(()->{if(walled[0]==null&&f.chunks.ready()&&(walled(l,a)||walled(l,c)))walled[0]=where(l,b,a,c);});
        // The one comes in by the door upstairs, the other by the far door at the foot, right to the edge of the passage.
        var seq=lift(h,f,()->{at(a,l,b,.5,0,-.5,false);at(c,l,b,-.5,0,-14.6,false);});
        seq=Afoot.walk(h,seq,"to the edge at the foot",()->new Afoot(c,b).to(-.5,0,-13.1));
        seq=Afoot.walk(h,seq,"up the stair",()->new Afoot(a,b).to(.5,LANDING,-9.7));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for the one: "+where(l,b,a,c)))
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TOP,"and up for the other: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"onto it up there",()->new Afoot(a,b).to(1.4,LANDING,-10.4));
        seq=seq.thenWaitUntil(()->h.assertTrue(on(l,b,a,BOTTOM),"the first gets down: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"off it",()->new Afoot(a,b).to(1.4,0,-14.4));
        seq=Afoot.walk(h,seq,"the other onto it",()->new Afoot(c,b).to(-.5,0,-12.8));
        seq=seq.thenWaitUntil(()->h.assertTrue(on(l,b,c,TOP),"the second gets up: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"off it up there",()->new Afoot(c,b).to(-.5,LANDING,-9.6));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down again for the first: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(a,b).to(.5,0,-12.4));
        seq=seq.thenWaitUntil(()->h.assertTrue(on(l,b,a,TOP),"the first gets up again: "+where(l,b,a,c)));
        // The first has come with it and stays on it; the second steps on, and it takes them both.
        seq=Afoot.walk(h,seq,"the second onto it as well",()->new Afoot(c,b).to(-.5,LANDING,-11.5));
        seq=seq.thenWaitUntil(()->h.assertTrue(on(l,b,a,BOTTOM)&&on(l,b,c,BOTTOM),"both get down: "+where(l,b,a,c))).thenIdle(100)
            .thenExecute(()->h.assertTrue(on(l,b,a,BOTTOM)&&on(l,b,c,BOTTOM),"and it stays with them there: "+where(l,b,a,c)));
        // The first goes on by the far door and comes back in by the one upstairs. The second is left at the foot.
        seq=Afoot.walk(h,seq,"the second off it",()->new Afoot(c,b).to(-.5,0,-14.6));
        seq=seq.thenExecute(()->away(a,f)).thenIdle(20).thenExecute(()->{h.assertTrue(TruantService.car(l,b)==BOTTOM,"it stays with whoever is at the foot: "+where(l,b,a,c));at(a,l,b,.5,0,-.5,false);});
        seq=Afoot.walk(h,seq,"up the stair again",()->new Afoot(a,b).to(.5,LANDING,-9.7));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TOP,"it comes up for the first: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"onto it once more",()->new Afoot(a,b).to(.5,LANDING,-12.4));
        seq=seq.thenWaitUntil(()->h.assertTrue(on(l,b,a,BOTTOM),"the first gets down again: "+where(l,b,a,c)));
        seq=Afoot.walk(h,seq,"the second onto it beside them",()->new Afoot(c,b).to(-.5,0,-12.4));
        seq.thenWaitUntil(()->h.assertTrue(on(l,b,a,TOP)&&on(l,b,c,TOP),"and both get up: "+where(l,b,a,c)))
            .thenExecute(()->h.assertTrue(walled[0]==null&&a.getHealth()==a.getMaxHealth()&&c.getHealth()==c.getMaxHealth(),"unhurt, and with no block in them on the way: "+walled[0]+", "+a.getHealth()+", "+c.getHealth())).thenSucceed();
    }

    // 0.4.851: what a last look at the lift found, each by itself. Several of them begin with somebody who quits the game on it or under it and is back later: nobody looks after them in between.
    private static final String GOES="The car goes up with its brake on. Someone is in the pit under it.",STAYS="The car stays up there. You are standing where it comes down.";
    private static void veteran(LiteraryTests.Fixture f,ServerPlayer p){deepest(f,p,25);Truant.remember(f.in.getServer(),p.getUUID(),history());}
    private static void quits(LiteraryTests.Fixture f,ServerPlayer p){f.players.remove(p);NativeTestPlayers.remove(p);}
    /** Back in the game, where they quit it. */
    private static ServerPlayer back(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){var q=NativeTestPlayers.survival(h,p.getGameProfile().getName(),p.getUUID());f.players.add(q);q.setNoGravity(false);return q;}
    /** One tick of a reader's own game with no key held down, and what the ground does to them where a fall ends. */
    private static void stands(ServerPlayer p){var was=p.position();keys(p,180,false,false);p.doCheckFallDamage(p.getX()-was.x,p.getY()-was.y,p.getZ()-was.z,p.onGround());}
    /** Another of his halls, the chalk junction, for somebody to keep him in: he goes to them as soon as nobody is left where he was. */
    private static void chalkBuilt(LiteraryTests.Fixture f){var place=TruantService.CHALK;LabyrinthBuilder.prefillGameTest(f.in,f.origin,place);TruantPlaces.build(f.in,f.base(place),place);LabyrinthBuilder.registerDoors(f.data(),place,f.base(place));}
    private static void intoChalk(LiteraryTests.Fixture f,ServerPlayer p){var c=f.base(TruantService.CHALK);p.teleportTo(f.in,c.getX()+.5,c.getY(),c.getZ()-3.5,180,0);p.setNoGravity(true);}
    private static boolean elsewhere(ServerLevel l){return Truant.at(l.getServer())==TruantService.CHALK;}

    /**
     * 0.4.851: he lets go as the one he wants steps over the sill, and whoever does not wait for the car to be all the way up is on it by then. He lets go for them as well, a moment after it is there. He would hold the brake for good
     * otherwise, and a friend beside them on the car would stand there with them.
     */
    @GameTest(template="empty",batch="truant_lift_wanted",timeoutTicks=2400)
    public static void heLetsGoForOneWhoWasOnTheCarBeforeItWasUp(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;var server=l.getServer();hold(f,TruantService.LIFT);
        var a=NativeTestPlayers.survival(h,"wanted_early");var c=NativeTestPlayers.survival(h,"wanteds_friend");f.players.add(a);f.players.add(c);var told=new java.util.ArrayList<String>();
        h.onEachTick(()->{if(f.chunks.ready())told.addAll(NativeTestPlayers.messages(a));});
        lift(h,f,()->{veteran(f,a);deepest(f,c,25);Truant.force(Truant.Turn.BRAKE);at(a,l,b,.2,0,-14.5,false);at(c,l,b,.8,0,-14.7,false);vulnerable(a);vulnerable(c);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for them: "+where(l,b,a,c)))
            .thenExecute(()->{at(a,l,b,.2,LANDING,-9.6,false);at(c,l,b,.6,LANDING,-9.4,false);}).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)>=4,"another day it comes up for them: "+where(l,b,a,c)))
            .thenWaitUntil(()->{boolean there=true;for(var p:new ServerPlayer[]{a,c}){boolean on=p.getZ()-b.getZ()<-12.2;keys(p,180,!on,false);there&=on&&p.onGround();}
                h.assertTrue(there,"they step off the landing onto it and to its far side: "+where(l,b,a,c));})
            .thenExecute(()->h.assertTrue(TruantService.car(l,b)<TOP,"before it is up: "+where(l,b,a,c)))
            .thenWaitUntil(()->{stands(a);stands(c);h.assertTrue(on(l,b,a,TOP)&&on(l,b,c,TOP),"it takes them the rest of the way: "+where(l,b,a,c));})
            .thenWaitUntil(()->{stands(a);stands(c);h.assertTrue(told.stream().anyMatch(m->m.contains("Mind the gap.")),"he lets go for the one he wants: "+where(l,b,a,c)+", heard "+told);})
            .thenWaitUntil(()->{stands(a);stands(c);h.assertTrue(on(l,b,a,BOTTOM)&&on(l,b,c,BOTTOM)&&a.onGround(),"it drops with the friend, and the one he wants falls after it: "+where(l,b,a,c));})
            .thenExecute(()->h.assertTrue(a.getHealth()<a.getMaxHealth()&&c.getHealth()==c.getMaxHealth(),"only they are hurt: "+a.getHealth()+", "+c.getHealth()))
            .thenWaitUntil(()->h.assertTrue(Truant.record(server,a.getUUID()).getString("Harm").equals("brake"),"and it is kept against him")).thenSucceed();
    }
    /** 0.4.851: the same for whoever quits the game on it up there and comes back. Nobody remembers by then that he had only just brought them up from the foot, where he lets them be. They get a moment first, in which their own game may still be loading. */
    @GameTest(template="empty",batch="truant_lift_wanted_back",timeoutTicks=2400)
    public static void heLetsGoForOneWhoComesBackIntoTheGameOnTheCarUpThere(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var first=NativeTestPlayers.survival(h,"wanted_back");f.players.add(first);ServerPlayer[] p={first};var told=new java.util.ArrayList<String>();
        h.onEachTick(()->{if(f.chunks.ready()&&f.players.contains(p[0]))told.addAll(NativeTestPlayers.messages(p[0]));});
        var seq=lift(h,f,()->{veteran(f,first);Truant.force(Truant.Turn.BRAKE);at(first,l,b,.5,0,-14.5,false);}).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for them: "+where(l,b,first)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(first,b).to(.5,0,-12.4));
        seq.thenWaitUntil(()->h.assertTrue(on(l,b,first,TOP),"it takes them up: "+where(l,b,first))).thenIdle(150)
            .thenExecute(()->{h.assertTrue(on(l,b,first,TOP)&&told.stream().noneMatch(m->m.contains("Mind the gap.")),"whoever he has only just brought up is let be: "+where(l,b,first)+", heard "+told);quits(f,first);}).thenIdle(40)
            .thenExecute(()->{p[0]=back(h,f,first);h.assertTrue(p[0].serverLevel()==l&&on(l,b,p[0],TOP),"they are back where they were: "+where(l,b,p[0]));}).thenIdle(40)
            .thenExecute(()->h.assertTrue(on(l,b,p[0],TOP)&&told.stream().noneMatch(m->m.contains("Mind the gap.")),"with time to see where they are: "+where(l,b,p[0])+", heard "+told))
            .thenWaitUntil(()->h.assertTrue(told.stream().anyMatch(m->m.contains("Mind the gap.")),"he lets go for them too: "+where(l,b,p[0])+", heard "+told))
            .thenWaitUntil(()->{stands(p[0]);h.assertTrue(on(l,b,p[0],BOTTOM)&&p[0].onGround(),"it drops, and they fall after it: "+where(l,b,p[0]));}).thenSucceed();
    }

    /** 0.4.851: the car goes up off whoever comes back under it with its own brake set as well, which they cannot reach from down there. It hangs there by its brake then, and whoever is on it hears why. */
    @GameTest(template="empty",batch="truant_lift_brake_under",timeoutTicks=2400)
    public static void theCarGoesUpOffWhoeverIsUnderItWithItsBrakeSet(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);
        var first=NativeTestPlayers.survival(h,"brake_under");var c=NativeTestPlayers.survival(h,"brake_over");f.players.add(first);f.players.add(c);ServerPlayer[] back={null};var told=new java.util.ArrayList<String>();
        h.onEachTick(()->{if(f.chunks.ready())told.addAll(NativeTestPlayers.messages(c));});
        var seq=lift(h,f,()->{at(first,l,b,.5,0,-14.5,false);at(c,l,b,-.5,0,-14.5,false);});
        seq=Afoot.walk(h,seq,"into the pit",()->new Afoot(first,b).to(.5,-1,-11.4));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==2,"the car hangs over them: "+where(l,b,first,c))).thenExecute(()->quits(f,first))
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"they quit, and it comes down to the other: "+where(l,b,c)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(c,b).to(.5,0,-12.4));
        seq.thenExecute(()->{Hand.on(h,c,carBrake(l,b),"the car's own brake, from aboard");back[0]=back(h,f,first);for(int i=0;i<20;i++)keys(back[0],180,false,false);
                h.assertTrue(back[0].getY()-b.getY()<-.9&&on(l,b,c,BOTTOM)&&set(l,b),"they are back where they were, with the car over them and its brake set: "+where(l,b,back[0],c));})
            .thenWaitUntil(()->{keys(back[0],180,true,true);h.assertTrue(back[0].getY()-b.getY()>-.1&&back[0].getZ()-b.getZ()<-13.3,"it goes up off them and they climb out into the passage: "+where(l,b,back[0],c));}).thenIdle(60)
            .thenExecute(()->{h.assertTrue(on(l,b,c,2)&&set(l,b)&&told.stream().filter(GOES::equals).count()==1,"it hangs there by its brake, and whoever is on it has heard why, once: "+where(l,b,back[0],c)+", the brake set "+set(l,b)+", heard "+told);Hand.on(h,c,carBrake(l,b),"the brake again");})
            .thenWaitUntil(()->h.assertTrue(on(l,b,c,TOP),"with its brake eased off it goes on up with them, who stepped onto it at the foot: "+where(l,b,back[0],c))).thenSucceed();
    }

    /**
     * 0.4.851: the lift goes by his clock, and he is in one of his halls at a time. Whoever comes back into the game under the car, with somebody else in another of his halls, would lie there until that somebody leaves it. It goes up off
     * them wherever he is.
     */
    @GameTest(template="empty",batch="truant_lift_alone_under",timeoutTicks=2400)
    public static void theCarGoesUpOffWhoeverIsUnderItWhileHeIsElsewhere(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);hold(f,TruantService.CHALK);
        var first=NativeTestPlayers.survival(h,"alone_under");var c=NativeTestPlayers.survival(h,"with_him");f.players.add(first);f.players.add(c);ServerPlayer[] back={null};
        var seq=lift(h,f,()->{chalkBuilt(f);at(first,l,b,.5,0,-14.5,false);at(c,l,b,-.5,0,-14.5,false);});
        seq=Afoot.walk(h,seq,"into the pit",()->new Afoot(first,b).to(.5,-1,-11.4));
        seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==2,"the car hangs over them: "+where(l,b,first,c))).thenExecute(()->quits(f,first))
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"they quit, and it comes down to the other: "+where(l,b,c))).thenExecute(()->intoChalk(f,c))
            .thenWaitUntil(()->h.assertTrue(elsewhere(l),"who goes to another of his halls, and he after them: "+Truant.at(l.getServer())))
            .thenExecute(()->{back[0]=back(h,f,first);for(int i=0;i<20;i++)keys(back[0],180,false,false);h.assertTrue(back[0].getY()-b.getY()<-.9&&TruantService.car(l,b)==BOTTOM,"they are back where they were, with the car over them: "+where(l,b,back[0]));})
            .thenWaitUntil(()->{keys(back[0],180,true,true);h.assertTrue(back[0].getY()-b.getY()>-.1&&back[0].getZ()-b.getZ()<-13.3,"it goes up off them and they climb out into the passage: "+where(l,b,back[0]));})
            .thenExecute(()->h.assertTrue(elsewhere(l),"and he is with the other all the while: "+Truant.at(l.getServer()))).thenSucceed();
    }
    /** 0.4.851: and whoever comes back on it between its ends would stand there in the shaft as long. It goes on with them, the way it was going, down or up, and its own brake holds it as ever. */
    @GameTest(template="empty",batch="truant_lift_alone_rides",timeoutTicks=2400)
    public static void whoeverIsOnTheCarInTheShaftRidesOnWhileHeIsElsewhere(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);hold(f,TruantService.CHALK);hold(f,LabyrinthPlace.JUNCTION);
        var first=NativeTestPlayers.survival(h,"alone_rides");var c=NativeTestPlayers.survival(h,"with_him");f.players.add(first);f.players.add(c);ServerPlayer[] p={first};
        var seq=lift(h,f,()->{chalkBuilt(f);at(first,l,b,.5,LANDING,-9.5,false);away(c,f);});
        for(int way:new int[]{-1,1}){
            seq=way<0?Afoot.walk(h,seq,"onto the car",()->new Afoot(p[0],b).to(.5,LANDING,-12.4)):Afoot.walk(h,seq,"onto it again",()->new Afoot(p[0],b).to(.5,0,-12.4));
            seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==3,"it is on its way "+(way<0?"down: ":"up: ")+where(l,b,p[0]))).thenExecute(()->{quits(f,p[0]);intoChalk(f,c);})
                .thenWaitUntil(()->h.assertTrue(elsewhere(l),"they quit, and he goes to somebody in another of his halls: "+Truant.at(l.getServer())))
                .thenExecute(()->{p[0]=back(h,f,p[0]);h.assertTrue(on(l,b,p[0],3),"they are back where they were: "+where(l,b,p[0]));Hand.on(h,p[0],carBrake(l,b),"the car's own brake");}).thenIdle(100)
                .thenExecute(()->{h.assertTrue(on(l,b,p[0],3)&&set(l,b),"it holds while its brake is set: "+where(l,b,p[0])+", the brake set "+set(l,b));Hand.on(h,p[0],carBrake(l,b),"the brake again");})
                .thenWaitUntil(()->h.assertTrue(on(l,b,p[0],way<0?BOTTOM:TOP),"it goes on "+(way<0?"down":"up")+" with them: "+where(l,b,p[0])))
                .thenExecute(()->h.assertTrue(elsewhere(l),"and he is with the other all the while: "+Truant.at(l.getServer())));
            if(way<0)seq=Afoot.walk(h,seq,"off it",()->new Afoot(p[0],b).to(.5,0,-14.5)).thenExecute(()->away(c,f)).thenWaitUntil(()->h.assertTrue(!elsewhere(l),"the other leaves, and he comes to them: "+Truant.at(l.getServer())));
        }
        seq.thenSucceed();
    }
    /** 0.4.851: with him elsewhere too it comes down on nobody. It hangs over whoever is in the pit, and takes the other up again. */
    @GameTest(template="empty",batch="truant_lift_alone_pit",timeoutTicks=2400)
    public static void theCarComesDownOnNobodyWhileHeIsElsewhere(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);hold(f,TruantService.CHALK);hold(f,LabyrinthPlace.JUNCTION);
        var first=NativeTestPlayers.survival(h,"alone_rider");var c=NativeTestPlayers.survival(h,"with_him");var d=NativeTestPlayers.survival(h,"alone_pit");f.players.add(first);f.players.add(c);f.players.add(d);ServerPlayer[] p={first};var told=new java.util.ArrayList<String>();
        h.onEachTick(()->{if(f.chunks.ready()&&f.players.contains(p[0]))told.addAll(NativeTestPlayers.messages(p[0]));});
        var seq=lift(h,f,()->{chalkBuilt(f);at(first,l,b,.5,LANDING,-9.5,false);away(c,f);away(d,f);});
        seq=Afoot.walk(h,seq,"onto the car",()->new Afoot(first,b).to(.5,LANDING,-12.4));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==5,"it is on its way down: "+where(l,b,first))).thenExecute(()->{quits(f,first);intoChalk(f,c);})
            .thenWaitUntil(()->h.assertTrue(elsewhere(l),"they quit, and he goes to somebody in another of his halls: "+Truant.at(l.getServer())))
            .thenExecute(()->{p[0]=back(h,f,first);at(d,l,b,.5,-1,-11.4,false);})
            .thenWaitUntil(()->h.assertTrue(on(l,b,p[0],2)&&told.contains(SHORT)&&NativeTestPlayers.messages(d).contains(HANGS),"it goes on down, and hangs over whoever is in the pit; both hear why: "+where(l,b,p[0],d)+", heard "+told))
            .thenWaitUntil(()->h.assertTrue(on(l,b,p[0],TOP),"it takes the one on it up again: "+where(l,b,p[0],d)));
        Afoot.walk(h,seq,"off it onto the landing",()->new Afoot(p[0],b).to(.5,LANDING,-9.5)).thenExecute(()->h.assertTrue(elsewhere(l),"and he is with the other all the while: "+Truant.at(l.getServer()))).thenSucceed();
    }

    /** 0.4.851: with somebody on the landing the empty car does not set out onto whoever is in the pit, or leans out over it by more than half. They hear what keeps it up there, once for as long as they wait. */
    @GameTest(template="empty",batch="truant_lift_told",timeoutTicks=2400)
    public static void whoeverStandsWhereTheCarComesDownHearsWhatKeepsItUp(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);
        var a=NativeTestPlayers.survival(h,"told_pit");var c=NativeTestPlayers.survival(h,"told_landing");f.players.add(a);f.players.add(c);var told=new java.util.ArrayList<String>();
        h.onEachTick(()->{if(f.chunks.ready())told.addAll(NativeTestPlayers.messages(a));});
        var seq=lift(h,f,()->{});
        for(double[] spot:new double[][]{{-1,-11.4},{0,-12.75}}){
            seq=seq.thenExecute(()->{anew(f);told.clear();at(a,l,b,.5,spot[0],spot[1],false);at(c,l,b,.5,LANDING,-9.5,false);})
                .thenWaitUntil(()->{keys(a,180,false,false);h.assertTrue(told.contains(STAYS),"whoever stands at "+spot[0]+", "+spot[1]+" hears why it does not come: "+where(l,b,a,c)+", heard "+told);})
                .thenIdle(300).thenExecute(()->h.assertTrue(TruantService.car(l,b)==TOP&&told.stream().filter(STAYS::equals).count()==1,"once, however long they stand there: "+where(l,b,a,c)+", heard "+told));
            seq=Afoot.walk(h,seq,"out from under it",()->new Afoot(a,b).to(.5,0,-14.5)).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"and it comes down: "+where(l,b,a,c)));
        }
        seq.thenSucceed();
    }

    /**
     * 0.4.851: whoever quit the game on the car at the landing had come back over the open shaft if it had gone down meanwhile, and had fallen its eight blocks before they could do a thing. They are set onto the landing now, wherever he
     * is; and so is whoever comes back in the ledge in the wall of the shaft.
     */
    @GameTest(template="empty",batch="truant_lift_gone",timeoutTicks=2400)
    public static void whoeverComesBackOverTheOpenShaftIsSetOntoTheLanding(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);hold(f,TruantService.CHALK);hold(f,LabyrinthPlace.JUNCTION);
        var first=NativeTestPlayers.survival(h,"gone_first");var c=NativeTestPlayers.survival(h,"gone_second");f.players.add(first);f.players.add(c);ServerPlayer[] p={first};int[] t={0};
        // Three seconds in which their own game is loading and holds them where they were; the game lets nobody be hurt for as long, and then they fall like anybody.
        java.util.function.UnaryOperator<GameTestSequence> lands=s->s.thenIdle(70).thenExecute(()->t[0]=0).thenWaitUntil(()->{stands(p[0]);h.assertTrue(++t[0]>=40,"standing");})
            .thenExecute(()->h.assertTrue(Math.abs(p[0].getY()-b.getY()-LANDING)<.01&&p[0].getZ()-b.getZ()>-10&&p[0].getX()-b.getX()>-1&&p[0].getHealth()==p[0].getMaxHealth()&&!walled(l,p[0]),"they are on the landing, unhurt: "+where(l,b,p[0],c)+", health "+p[0].getHealth()));
        var seq=lift(h,f,()->{chalkBuilt(f);at(first,l,b,.5,0,-14.5,false);away(c,f);}).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for them: "+where(l,b,first)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(first,b).to(.5,0,-12.4));
        seq=seq.thenWaitUntil(()->h.assertTrue(on(l,b,first,TOP),"it takes them up: "+where(l,b,first))).thenExecute(()->{quits(f,first);at(c,l,b,.5,0,-14.5,false);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"they quit on it, and it goes down to somebody else: "+where(l,b,c)))
            .thenExecute(()->{p[0]=back(h,f,first);h.assertTrue(p[0].serverLevel()==l&&p[0].getY()-b.getY()>LANDING-.1&&p[0].getZ()-b.getZ()<-12,"they are back where they were, and the car is not: "+where(l,b,p[0],c));});
        seq=lands.apply(seq);
        for(double[] spot:new double[][]{{.5,-12.4},{-1.6,-10.5}}){
            seq=seq.thenExecute(()->{anew(f);at(p[0],l,b,spot[0],LANDING,spot[1],false);quits(f,p[0]);at(c,l,b,.5,0,-14.5,false);})
                .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"another day it goes down to somebody else: "+where(l,b,c))).thenExecute(()->intoChalk(f,c))
                .thenWaitUntil(()->h.assertTrue(elsewhere(l),"who goes to another of his halls, and he after them: "+Truant.at(l.getServer()))).thenExecute(()->p[0]=back(h,f,p[0]));
            seq=lands.apply(seq).thenExecute(()->h.assertTrue(elsewhere(l),"and he is with the other all the while: "+Truant.at(l.getServer())));
        }
        seq.thenSucceed();
    }
    /** 0.4.851: whoever comes back lower down has no more to fall than into the pit, and does it once their own game has loaded. Until then the car waits over their head, as it does over anybody down there. */
    @GameTest(template="empty",batch="truant_lift_air",timeoutTicks=2400)
    public static void theCarWaitsOverWhoeverComesBackInTheAirUnderIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);hold(f,LabyrinthPlace.JUNCTION);
        var first=NativeTestPlayers.survival(h,"air_first");var c=NativeTestPlayers.survival(h,"air_second");f.players.add(first);f.players.add(c);ServerPlayer[] p={first};String[] walled={null};
        h.onEachTick(()->{if(walled[0]==null&&f.chunks.ready()&&f.players.contains(p[0])&&walled(l,p[0]))walled[0]=where(l,b,p[0],c);});
        var seq=lift(h,f,()->{at(first,l,b,.5,LANDING,-9.5,false);away(c,f);});
        seq=Afoot.walk(h,seq,"onto the car",()->new Afoot(first,b).to(.5,LANDING,-12.4));
        seq=seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==0,"it is all but down: "+where(l,b,first))).thenExecute(()->{quits(f,first);at(c,l,b,.5,LANDING,-9.5,false);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==TOP,"they quit, and it goes up to somebody else: "+where(l,b,c)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(c,b).to(.5,LANDING,-12.4));
        seq.thenWaitUntil(()->h.assertTrue(on(l,b,c,3),"it is on its way down with them: "+where(l,b,c)))
            .thenExecute(()->{p[0]=back(h,f,first);h.assertTrue(p[0].serverLevel()==l&&Math.abs(p[0].getY()-b.getY()-1)<.1,"the other is back where they were, under it: "+where(l,b,p[0],c));}).thenIdle(40)
            .thenExecute(()->h.assertTrue(walled[0]==null&&on(l,b,c,3),"it waits over them: "+where(l,b,p[0],c)+", in a block at "+walled[0]))
            .thenWaitUntil(()->{keys(p[0],180,true,p[0].getY()-b.getY()<0);h.assertTrue(p[0].getY()-b.getY()>-.1&&p[0].getZ()-b.getZ()<-13.3,"they fall into the pit and climb out into the passage: "+where(l,b,p[0],c));})
            .thenWaitUntil(()->h.assertTrue(on(l,b,c,BOTTOM),"and it comes down: "+where(l,b,p[0],c))).thenExecute(()->h.assertTrue(walled[0]==null,"with no block in them on the way: "+walled[0])).thenSucceed();
    }
    /** 0.4.851: nobody else is set back onto the landing. Whoever walks off it into the open shaft, or hops into it, falls to its foot, also when he comes into the hall in the middle of it. */
    @GameTest(template="empty",batch="truant_lift_falls",timeoutTicks=2400)
    public static void whoeverGoesIntoTheOpenShaftThemselvesFallsDownIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);hold(f,TruantService.CHALK);hold(f,LabyrinthPlace.JUNCTION);
        var p=NativeTestPlayers.survival(h,"falls_first");var c=NativeTestPlayers.survival(h,"falls_second");f.players.add(p);f.players.add(c);int[] t={0};boolean[] came={false};
        var seq=lift(h,f,()->chalkBuilt(f));
        for(int jump:new int[]{0,1,3})for(boolean away:new boolean[]{false,true}){
            seq=seq.thenExecute(()->{anew(f);away(p,f);at(c,l,b,.5,0,-14.6,false);t[0]=0;came[0]=false;}).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it goes down to somebody else: "+where(l,b,c)));
            if(away)seq=seq.thenExecute(()->intoChalk(f,c)).thenWaitUntil(()->h.assertTrue(elsewhere(l),"who goes to another of his halls, and he after them: "+Truant.at(l.getServer())));
            seq=seq.thenExecute(()->at(p,l,b,.5,LANDING,-9.6,false)).thenIdle(5)
                .thenWaitUntil(()->{keys(p,180,true,++t[0]==jump);boolean over=p.getZ()-b.getZ()<-10.3&&!p.onGround();if(away&&over&&elsewhere(l))away(c,f);came[0]|=over&&p.getY()-b.getY()>1&&!elsewhere(l);
                    h.assertTrue(p.onGround()&&p.getY()-b.getY()<.1,"over the edge and down the shaft: "+where(l,b,p,c));})
                .thenExecute(()->h.assertTrue(t[0]<60&&came[0],"at once, with a jump at "+jump+", and with him in the hall before they land: "+t[0]+" ticks, "+came[0]+", "+where(l,b,p,c)));
        }
        seq.thenSucceed();
    }
    /** 0.4.851: whoever steps onto the car at the foot, quits the game there and comes back is left there, also when a friend of theirs has stayed in the hall. */
    @GameTest(template="empty",batch="truant_lift_quit_friend",timeoutTicks=2400)
    public static void whoeverComesBackOnTheCarAtTheFootIsLeftThereWithAFriendAbout(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var first=NativeTestPlayers.survival(h,"quit_friend");var c=NativeTestPlayers.survival(h,"on_the_stair");f.players.add(first);f.players.add(c);ServerPlayer[] p={first};
        var seq=lift(h,f,()->{at(first,l,b,.5,0,-14.5,false);at(c,l,b,.5,4,-4.5,true);}).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for them: "+where(l,b,first,c)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(first,b).to(.5,0,-12.4));
        seq=seq.thenExecute(()->quits(f,first)).thenIdle(20).thenExecute(()->{p[0]=back(h,f,first);h.assertTrue(p[0].serverLevel()==l&&on(l,b,p[0],BOTTOM),"they are back where they were: "+where(l,b,p[0],c));}).thenIdle(300)
            .thenExecute(()->h.assertTrue(on(l,b,p[0],BOTTOM),"and are left there: "+where(l,b,p[0],c)));
        seq=Afoot.walk(h,seq,"off it and on again",()->new Afoot(p[0],b).to(.5,0,-14.5).to(.5,0,-12.4));
        seq.thenWaitUntil(()->h.assertTrue(on(l,b,p[0],TOP),"and it takes them up: "+where(l,b,p[0],c))).thenSucceed();
    }

    /** Their own dog, told to stay where it is, as the wheel tells it. */
    private static net.minecraft.world.entity.animal.Wolf dog(GameTestHelper h,ServerLevel l,BlockPos b,ServerPlayer p,double x,double y,double z){
        var w=net.minecraft.world.entity.EntityType.WOLF.create(l);w.tame(p);w.setPersistenceRequired();w.moveTo(b.getX()+x,b.getY()+y,b.getZ()+z,0,0);l.addFreshEntity(w);
        h.assertTrue(io.github.knaitoe.theoldesthouse.opening.CompanionOrders.command(p,w.getId(),io.github.knaitoe.theoldesthouse.opening.CompanionOrders.Order.STAY.ordinal())&&w.isOrderedToSit(),"their dog sits down and stays");return w;
    }
    /** Whether it is on the car's floor, with the car at this end of the shaft and no block in it. */
    private static boolean rides(ServerLevel l,BlockPos b,LivingEntity pet,int end){return pet.isAlive()&&TruantService.car(l,b)==end&&Math.abs(pet.getY()-b.getY()-end-1)<.1&&!walled(l,pet);}
    private static String where(BlockPos b,LivingEntity pet){return String.format(java.util.Locale.ROOT,", the dog at (%.2f, %.2f, %.2f), health %.1f",pet.getX()-b.getX(),pet.getY()-b.getY(),pet.getZ()-b.getZ(),pet.getHealth());}
    /** 0.4.851: a dog that is told to stay on the car had not gone up with it. The floor went up through it, and later came down onto it. */
    @GameTest(template="empty",batch="truant_lift_dog",timeoutTicks=2400)
    public static void aDogThatSitsOnTheCarGoesUpAndDownWithIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"dog_rides");f.players.add(p);net.minecraft.world.entity.animal.Wolf[] dog={null};String[] walled={null};
        h.onEachTick(()->{if(dog[0]!=null&&walled[0]==null&&walled(l,dog[0]))walled[0]=where(l,b,p)+where(b,dog[0]);});
        var seq=lift(h,f,()->at(p,l,b,.5,0,-14.5,false)).thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for them: "+where(l,b,p)));
        seq=Afoot.walk(h,seq,"onto it",()->new Afoot(p,b).to(.5,0,-12.4));
        seq=seq.thenExecute(()->{dog[0]=dog(h,l,b,p,-.6,0,-10.6);f.extras.add(dog[0]);}).thenWaitUntil(()->h.assertTrue(on(l,b,p,TOP),"it takes them up: "+where(l,b,p)))
            .thenExecute(()->h.assertTrue(rides(l,b,dog[0],TOP),"and their dog: "+where(l,b,p)+where(b,dog[0])));
        // Up here it may sit half in the ledge's opening. Under that is the wall of the shaft.
        seq=seq.thenExecute(()->dog[0].setPos(b.getX()-.9,dog[0].getY(),b.getZ()-10.5));
        seq=Afoot.walk(h,seq,"off it and on again",()->new Afoot(p,b).to(.5,LANDING,-9.5).to(.5,LANDING,-12.4));
        seq.thenWaitUntil(()->h.assertTrue(on(l,b,p,BOTTOM),"he lets them down: "+where(l,b,p)))
            .thenExecute(()->h.assertTrue(rides(l,b,dog[0],BOTTOM)&&dog[0].isOrderedToSit()&&dog[0].getHealth()==dog[0].getMaxHealth(),"and their dog, still sitting: "+where(l,b,p)+where(b,dog[0])))
            .thenExecute(()->h.assertTrue(walled[0]==null,"with no block in it on the way: "+walled[0])).thenSucceed();
    }
    /** 0.4.851: and one that sits in the pit had the car come down onto it. It is on the car's floor afterward, like whatever lies there. */
    @GameTest(template="empty",batch="truant_lift_dog_pit",timeoutTicks=2400)
    public static void aDogThatSitsInThePitIsOnTheCarOnceItIsDown(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"dog_pit");f.players.add(p);net.minecraft.world.entity.animal.Wolf[] dog={null};
        lift(h,f,()->{at(p,l,b,.5,0,-14.5,false);dog[0]=dog(h,l,b,p,.5,-1,-11.5);f.extras.add(dog[0]);})
            .thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==BOTTOM,"it comes down for them: "+where(l,b,p))).thenIdle(20)
            .thenExecute(()->h.assertTrue(rides(l,b,dog[0],BOTTOM)&&dog[0].getHealth()==dog[0].getMaxHealth(),"their dog sits on its floor: "+where(l,b,p)+where(b,dog[0]))).thenSucceed();
    }
    /** 0.4.851: and when he lets go, a dog that sits on the car rides it down like whoever is aboard. It had fallen after it. */
    @GameTest(template="empty",batch="truant_lift_dog_drop",timeoutTicks=2400)
    public static void aDogThatSitsOnTheCarRidesTheDrop(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"dog_drop");f.players.add(p);net.minecraft.world.entity.animal.Wolf[] dog={null};
        var seq=lift(h,f,()->{veteran(f,p);Truant.force(Truant.Turn.BRAKE);at(p,l,b,.5,LANDING,-9.5,false);dog[0]=dog(h,l,b,p,-.5,LANDING,-12.4);f.extras.add(dog[0]);}).thenIdle(20);
        seq=Afoot.walk(h,seq,"over the sill",()->new Afoot(p,b).to(.5,LANDING,-10.6));
        seq.thenWaitUntil(()->{stands(p);h.assertTrue(on(l,b,p,BOTTOM)&&p.onGround(),"he lets go, and they fall after it: "+where(l,b,p)+where(b,dog[0]));}).thenIdle(20)
            .thenExecute(()->h.assertTrue(rides(l,b,dog[0],BOTTOM)&&dog[0].getHealth()==dog[0].getMaxHealth(),"their dog sits on its floor, unhurt: "+where(l,b,p)+where(b,dog[0]))).thenSucceed();
    }
    /** 0.4.852: struck, he lets everything be for ten seconds, and the lift had stood still in its shaft as long, with whoever was on it. It goes on with them. */
    @GameTest(template="empty",batch="truant_lift_flinch",timeoutTicks=2400)
    public static void theLiftGoesOnWhileHeFlinches(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var p=NativeTestPlayers.survival(h,"flinch_rides");f.players.add(p);
        var seq=lift(h,f,()->at(p,l,b,.5,LANDING,-9.5,false));seq=Afoot.walk(h,seq,"onto the car",()->new Afoot(p,b).to(.5,LANDING,-12.4));
        seq.thenWaitUntil(()->h.assertTrue(TruantService.car(l,b)==3,"it is on its way down: "+where(l,b,p))).thenExecute(()->Truant.struck(p,Truant.body(l)))
            .thenIdle(100).thenExecute(()->h.assertTrue(on(l,b,p,BOTTOM),"it is down, five seconds after a blow: "+where(l,b,p))).thenSucceed();
    }
    @AfterBatch(batch="truant_lift_flinch") public static void theLiftGoesOnWhileHeFlinchesDone(ServerLevel l){done();}
    /** 0.4.852: whoever quits in the first moment of a step of the car may come back with its boards around their feet. They are set on top of them. */
    @GameTest(template="empty",batch="truant_lift_boards",timeoutTicks=2400)
    public static void whoeverComesBackInTheCarsFloorIsSetOnTopOfIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var b=f.base(TruantService.LIFT);var l=f.in;hold(f,TruantService.LIFT);var first=NativeTestPlayers.survival(h,"boards_first");f.players.add(first);ServerPlayer[] p={first};
        var seq=lift(h,f,()->at(first,l,b,.5,LANDING,-9.5,false));seq=Afoot.walk(h,seq,"onto the car",()->new Afoot(first,b).to(.5,LANDING,-12.4));
        seq.thenWaitUntil(()->h.assertTrue(on(l,b,first,BOTTOM),"it takes them down: "+where(l,b,first))).thenIdle(20).thenExecute(()->{first.setPos(b.getX()+.5,b.getY()+BOTTOM+1-.125,b.getZ()-12.4);quits(f,first);}).thenIdle(5).thenExecute(()->p[0]=back(h,f,first))
            .thenIdle(10).thenExecute(()->h.assertTrue(on(l,b,p[0],BOTTOM)&&p[0].getY()-b.getY()>=BOTTOM+1-.001&&l.noCollision(p[0]),"they stand on its boards: "+where(l,b,p[0]))).thenSucceed();
    }
    @AfterBatch(batch="truant_lift_boards") public static void whoeverComesBackInTheCarsFloorIsSetOnTopOfItDone(ServerLevel l){done();}
}
