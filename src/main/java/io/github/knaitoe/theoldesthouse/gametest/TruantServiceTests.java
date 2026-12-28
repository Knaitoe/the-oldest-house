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
import net.minecraft.world.entity.LivingEntity;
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
    /** Whether any of a reader is inside a block. */
    private static boolean walled(ServerLevel l,ServerPlayer p){return !l.noCollision(p,p.getBoundingBox().deflate(1e-4));}
    /**
     * 0.4.851: from the foot the car had only ever gone up empty, for somebody on the landing. Whoever stepped back onto it, to go home by the stair, was let stand there; and whoever came back by the door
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
    public static void oneAtTheFootKeepsNobodyUpThereAndIsNotComeDownOn(GameTestHelper h){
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
}
