package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseTransitionEvents;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.333, State Route 9, with real readers. The road built whole and dealt only after the yard; the traffic coming out of the hedges;
 * a pickup's knock (down on the tar, alive), a semi's wake on a reader beside its lane, and a semi going by a reader crouched in the
 * median who is not touched by it; the convoy called by the first reader into the median; then a car squarely (0.4.336): a death, the
 * body left torn at the lane's edge with what they carried fallen round it, seen by the reader on the shoulder. Then two readers: one calls the gap from the fence, aloud over their head; the other takes the key
 * from the mailbox and the whole road drops to a crawl with the wagon in it; the wagon is looked into; a companion walked onto the road
 * is put back behind the fence; the key in the padlock opens the gate, darkens the road and gives each reader their own account (crossed
 * for the key; watched from the fence, with the gaps they called) and the reflector; the road set back after.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class StateRouteTests {
    private StateRouteTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.STATE_ROUTE;
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(active!=null)active.close();active=new LiteraryTests.Fixture(h);StateRoute.clearAll();return active;}
    private static void close(){if(active!=null){active.close();active=null;}StateRoute.clearAll();}
    private static StateRouteScene scene(LiteraryTests.Fixture f){return f.level(P).getBlockEntity(f.base(P).offset(StateRouteSite.ANCHOR)) instanceof StateRouteScene s?s:null;}
    private static AABB box(LiteraryTests.Fixture f){var b=f.base(P);return new AABB(b.getX()-59,b.getY()-5,b.getZ()-30,b.getX()+59,b.getY()+12,b.getZ()+4);}
    private static void look(ServerPlayer p,Vec3 at){var d=at.subtract(p.getEyePosition());p.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));p.setXRot((float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())));p.setYHeadRot(p.getYRot());}
    private static String account(ServerPlayer p){for(var st:p.getInventory().items)if(st.is(Items.WRITTEN_BOOK)){var c=st.get(DataComponents.WRITTEN_BOOK_CONTENT);if(c!=null&&c.title().raw().equals(StateRouteTexts.TITLE))return String.join(" ",c.pages().stream().map(pg->pg.raw().getString()).toList());}return "";}
    private static boolean holds(ServerPlayer p,net.minecraft.world.item.Item item){for(var st:p.getInventory().items)if(st.is(item))return true;return false;}
    /** Put one vehicle in a lane at a place on the road, with nothing else moving. */
    private static StateRouteScene.Vehicle put(StateRouteScene s,int kind,int lane,double x,double speed){var v=new StateRouteScene.Vehicle(s.nextId++,kind,lane,x,speed,0);s.traffic.add(v);return v;}
    private static void hush(StateRouteScene s,long now){s.traffic.clear();s.coming.clear();java.util.Arrays.fill(s.nextSpawn,now+100000);}

    @GameTest(template="empty",batch="state_route",timeoutTicks=3000)
    public static void theRoadTheTrafficAndWhatItDoesToABody(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);f.build(P);
        h.startSequence().thenExecute(()->f.chunks.hold(l,box(f)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&scene(f)!=null,"the road is resident, its anchor under the median"))
            .thenExecute(()->{
                h.assertTrue(LiteraryRooms.isLiterary(P)&&LiteraryRooms.outside(P)&&P.isOneShot()&&P.authored()&&SceneClock.at(f.origin,b.offset(0,0,-12),io.github.knaitoe.theoldesthouse.house.HouseDimensions.OUTSIDE)==9,"a literary road outside, one visit, built whole, at midnight");
                var story=WitnessAccount.Story.of(P.id());h.assertTrue(story!=null&&story.kind.equals("survival")&&WitnessAccount.Story.values().length==WitnessPool.SOURCES&&WitnessAccount.REQUIRED==WitnessPool.REQUIRED,"a survival story, the quota derived");
                h.assertTrue(StateRouteBlock.is(l.getBlockState(b.offset(StateRouteSite.MAILBOX)),StateRouteBlock.Kind.MAILBOX)&&l.getBlockState(b.offset(StateRouteSite.MAILBOX)).getValue(StateRouteBlock.STAGE)==0,"the mailbox with its flag up");
                var gate=l.getBlockState(b.offset(StateRouteSite.GATE));h.assertTrue(gate.getBlock() instanceof DoorBlock&&!gate.getValue(DoorBlock.OPEN),"the padlocked gate, shut");
                h.assertTrue(StateRouteBlock.is(l.getBlockState(b.offset(3,0,StateRouteSite.FENCE_Z)),StateRouteBlock.Kind.CHAIN)&&StateRouteBlock.is(l.getBlockState(b.offset(StateRouteSite.LAMP)),StateRouteBlock.Kind.LAMP),"the chain-link fence, the sodium lamp");
                h.assertTrue(l.getBlockState(b.offset(0,-1,-12)).getCollisionShape(l,b.offset(0,-1,-12)).isEmpty()&&!l.getBlockState(b.offset(0,-2,-12)).isAir()&&l.getBlockState(b.offset(0,-1,-9)).is(StateRouteRegistry.material("asphalt")),"the median a step down from the lanes");
                h.assertTrue(StateRouteBlock.is(l.getBlockState(b.offset(0,0,-25)),StateRouteBlock.Kind.CORN),"corn beyond the far shoulder");
                var text=LiteraryTexts.source(P).get(DataComponents.WRITTEN_BOOK_CONTENT);var all=String.join(" ",text.pages().stream().map(pg->pg.raw().getString()).toList());
                h.assertTrue(all.contains("the logging trucks come off the grade")&&all.contains("before the streetlights go out"),"the note round the key is the owner's found text: "+all);
                var probe=java.util.UUID.randomUUID();h.assertTrue(!StateRoute.dealable(f.data(),probe),"not before the yard");
                f.data().visit(probe,LabyrinthPlace.YARD_TURNAROUND);h.assertTrue(StateRoute.dealable(f.data(),probe),"after it");
            })
            .thenExecute(()->{var p=f.player("route_crosser",P);f.at(p,P,.5,0,-3.9);})
            .thenWaitUntil(()->h.assertTrue(!scene(f).traffic.isEmpty(),"traffic comes out of the hedges"))
            .thenExecute(()->{var s=scene(f);var p=f.players.get(0);hush(s,l.getGameTime());
                // A pickup's knock in the far lane.
                p.setHealth(20);f.at(p,P,-6.5,0,-17.5);put(s,StateRouteScene.PICKUP,3,-6.5+2.4,StateRoute.PICKUP_SPEED);})
            .thenWaitUntil(()->h.assertTrue(f.own(f.players.get(0),P).getInt("RoutePickup")==1,"the pickup knocks them down"))
            .thenExecute(()->{var p=f.players.get(0);var r=p.position().subtract(Vec3.atLowerCornerOf(b));
                h.assertTrue(p.isAlive()&&!StateRouteSite.onStart(r)&&f.own(p,P).getInt("RouteStruck")==0,"a pickup puts them down on the tar, alive");
                var s=scene(f);hush(s,l.getGameTime());
                // A semi in the near lane, a reader in the next lane beside it.
                p.setHealth(20);f.at(p,P,0.5,0,-9.0);p.setDeltaMovement(Vec3.ZERO);put(s,StateRouteScene.SEMI,0,0.5-8,StateRoute.SEMI_SPEED);})
            .thenWaitUntil(()->h.assertTrue(f.own(f.players.get(0),P).getInt("RouteWake")==1,"the wind off the trailer takes hold of them"))
            .thenExecute(()->{var p=f.players.get(0);h.assertTrue(p.getHealth()<20&&f.own(p,P).getInt("RouteStruck")==0,"a heart of buffeting, not a strike");
                var s=scene(f);hush(s,l.getGameTime());
                // Down in the median's weeds: the convoy is called, and a semi going by does not touch them.
                p.setHealth(20);f.at(p,P,0.5,-1,-12);p.setShiftKeyDown(true);p.setPose(Pose.CROUCHING);})
            .thenWaitUntil(()->h.assertTrue(scene(f).convoyAt>=0&&f.own(f.players.get(0),P).getBoolean("RouteMedian"),"the first reader into the median brings the convoy"))
            .thenExecute(()->{var s=scene(f);var p=f.players.get(0);s.traffic.clear();put(s,StateRouteScene.SEMI,1,0.5-8,StateRoute.SEMI_SPEED);})
            .thenWaitUntil(()->h.assertTrue(f.own(f.players.get(0),P).getBoolean("RouteCrouched"),"crouched in the weeds as the semi goes by"))
            .thenExecute(()->{var p=f.players.get(0);var o=f.own(p,P);
                h.assertTrue(o.getInt("RouteWake")==1&&!o.getBoolean("RouteStood")&&p.getHealth()==20,"the wind goes over a reader down in the median: "+o);
                p.setShiftKeyDown(false);p.setPose(Pose.STANDING);hush(scene(f),l.getGameTime());})
            .thenIdle(25)
            .thenExecute(()->{var s=scene(f);var p=f.players.get(0);hush(s,l.getGameTime());
                // A car squarely, in the near lane, with someone watching from the shoulder and bread in the crosser's pocket.
                var witness=f.player("route_witness",P);f.at(witness,P,6.5,0,-3.9);
                p.getInventory().add(new ItemStack(Items.BREAD,3));
                p.setHealth(20);f.at(p,P,10.5,0,-6.5);p.setDeltaMovement(Vec3.ZERO);put(s,StateRouteScene.CAR,0,10.5-2.3,StateRoute.CAR_SPEED);})
            .thenWaitUntil(()->h.assertTrue(f.own(f.players.get(0),P).getInt("RouteStruck")==1,"struck squarely by a car"))
            .thenExecute(()->{var s=scene(f);var p=f.players.get(0);var witness=f.players.get(1);var r=p.position().subtract(Vec3.atLowerCornerOf(b));
                h.assertTrue(p.isDeadOrDying(),"a car squarely is a death: health "+p.getHealth());
                var w=s.wrecks.stream().filter(x->x.reader().equals(p.getUUID())).findFirst().orElse(null);
                double laneZ=StateRouteSite.LANE_Z[0];
                h.assertTrue(w!=null&&Math.abs(Math.abs(w.z()-laneZ)-1.0)<1e-6&&w.kind()==StateRouteScene.CAR,"the body is left at the lane's edge for everyone to see: "+s.wrecks);
                h.assertTrue(Math.abs(r.x-w.x())<.75&&Math.abs(r.z-w.z())<.75&&Math.abs(w.x()-10.5)>2,"carried along the lane to where it lies: "+r+" wreck "+w);
                var spot=p.position();var bread=l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(spot,spot).inflate(3),e->e.getItem().is(Items.BREAD));
                h.assertTrue(!bread.isEmpty()&&!holds(p,Items.BREAD),"what they carried falls where the body lies, as any death: "+bread);
                var o=f.own(p,P);h.assertTrue(o.getString("RouteStruckBy").equals("car")&&StateRoute.wrecked(p.getUUID()),"recorded, and their own camera holds on the body until they wake");
                var ow=f.own(witness,P);h.assertTrue(ow.getString("RouteSawWreck").equals(p.getGameProfile().getName())&&ow.getInt("RouteSawWrecks")==1,"the reader on the shoulder saw it: "+ow);
                var text=String.join(" ",StateRouteTexts.account(p.getGameProfile().getName(),o).get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(pg->pg.raw().getString()).toList());
                h.assertTrue(text.contains("looking down at myself on the tar")&&text.contains("woke on cold ground"),"the account remembers the body and the waking: "+text);
                var seen=String.join(" ",StateRouteTexts.account(witness.getGameProfile().getName(),ow).get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(pg->pg.raw().getString()).toList());
                h.assertTrue(seen.contains("I saw what the road left of "+p.getGameProfile().getName()),"and the witness's remembers what they saw: "+seen);})
            .thenSucceed();
    }
    @AfterBatch(batch="state_route") public static void done(ServerLevel l){close();}

    @GameTest(template="empty",batch="state_route_key",timeoutTicks=3000)
    public static void theKeyTheCrawlAndTheGateForARunnerAndAWatcher(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);f.build(P);
        h.startSequence().thenExecute(()->f.chunks.hold(l,box(f)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&scene(f)!=null,"the road is resident"))
            .thenExecute(()->{var runner=f.player("route_runner",P);var watcher=f.player("route_watcher",P);
                f.at(watcher,P,1.5,0,-4.2);f.at(runner,P,0.5,-1,-12);})
            .thenWaitUntil(()->h.assertTrue(scene(f).party.size()==2,"two readers on the one road"))
            .thenExecute(()->{var s=scene(f);var runner=f.players.get(0);var watcher=f.players.get(1);hush(s,l.getGameTime());
                // The watcher leans on the fence and calls the gap; it is said aloud, over their head, and heard on the road.
                h.assertTrue(StateRoute.call(watcher),"a reader on the shoulder can call the gaps");
                h.assertTrue(f.own(watcher,P).getInt("RouteCalls")==1&&Spoken.lastHeard(runner,watcher).equals("Now! Go, go!"),"the road is clear, and the runner hears so: "+Spoken.lastHeard(runner,watcher));
                put(s,StateRouteScene.SEMI,2,30,StateRoute.SEMI_SPEED);
                h.assertTrue(StateRoute.gapCall(s,runner.position().subtract(Vec3.atLowerCornerOf(b)),l.getGameTime()).equals("Wait! Truck!"),"a semi coming in the next lane is called");
                hush(s,l.getGameTime());
                // Across to the mailbox.
                f.at(runner,P,0.5,0,-20.6);look(runner,Vec3.atCenterOf(b.offset(StateRouteSite.MAILBOX)));})
            .thenWaitUntil(()->h.assertTrue(f.own(f.players.get(0),P).getBoolean("RouteCrossed"),"across"))
            .thenExecute(()->{var s=scene(f);var runner=f.players.get(0);var watcher=f.players.get(1);
                h.assertTrue(StateRoute.mailbox(runner,b,f.own(runner,P),b.offset(StateRouteSite.MAILBOX)),"the mailbox opens");
                h.assertTrue(holds(runner,StateRouteRegistry.KEY.get())&&s.keyOut&&s.mode==StateRouteScene.CRAWL,"the key out, and every engine on the road drops to a crawl");
                h.assertTrue(l.getBlockState(b.offset(StateRouteSite.MAILBOX)).getValue(StateRouteBlock.STAGE)==1,"the flag down, the box open");
                h.assertTrue(f.own(runner,P).getBoolean("RouteCrawl")&&f.own(watcher,P).getBoolean("RouteCrawl"),"the crawl for everyone on the road");
                for(int lane=0;lane<4;lane++){final int ln=lane;h.assertTrue(s.traffic.stream().filter(v->v.lane==ln).count()>=10,"bumper to bumper in lane "+lane);}
                h.assertTrue(s.traffic.stream().allMatch(v->v.speed<=StateRoute.CRAWL_SPEED+.001),"a crawl");
                var w=StateRoute.wagon(s);h.assertTrue(w!=null&&w.lane==2,"one wagon, in the third lane");
                // Stand by the wagon and look in through the glass.
                f.at(runner,P,w.x+2.5,0,-16.5);look(runner,new Vec3(b.getX()+w.x,b.getY()+1.2,b.getZ()+StateRouteSite.LANE_Z[2]));})
            .thenWaitUntil(()->h.assertTrue(f.own(f.players.get(0),P).getBoolean("RouteWagon"),"looked into the wagon"))
            .thenExecute(()->{var runner=f.players.get(0);var v=scene(f).traffic.stream().filter(c->c.lane==3&&Math.abs(c.x)<20).findFirst().orElseThrow();
                f.at(runner,P,v.x,0,StateRouteSite.LANE_Z[3]);Carried.told(runner);})
            .thenIdle(2).thenExecute(()->Carried.byTheirOwnSteps(h,f.players.get(0),"a car that nudges them along at a crawl")).thenIdle(1)
            .thenExecute(()->{var runner=f.players.get(0);
                // A companion walked out onto the road is put back behind the fence; its orders stand.
                var wolf=EntityType.WOLF.create(l);wolf.tame(runner);wolf.moveTo(b.getX()+4.5,b.getY(),b.getZ()-9.5);l.addFreshEntity(wolf);f.extras.add(wolf);
                f.at(runner,P,1.5,0,-4.4);runner.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(StateRouteRegistry.KEY.get()));
                for(var st:runner.getInventory().items)if(st.is(StateRouteRegistry.KEY.get())&&st!=runner.getMainHandItem())st.setCount(0);})
            .thenWaitUntil(()->{var wolf=f.extras.get(f.extras.size()-1);h.assertTrue(wolf.getZ()-b.getZ()>StateRouteSite.FENCE_Z,"the companion waits behind the fence");})
            .thenExecute(()->{var s=scene(f);var runner=f.players.get(0);var watcher=f.players.get(1);
                h.assertTrue(StateRoute.gate(runner,b,f.own(runner,P)),"the key in the padlock");
                h.assertTrue(s.mode==StateRouteScene.DARK&&l.getBlockState(b.offset(StateRouteSite.GATE)).getValue(DoorBlock.OPEN),"every light out, the gate open");
                h.assertTrue(!holds(runner,StateRouteRegistry.KEY.get()),"the key stays in the padlock");
                var r=f.own(runner,P);var w=f.own(watcher,P);
                h.assertTrue(r.getBoolean("Completed")&&r.getString("Outcome").equals("carried_the_key_back_across_the_9")&&WitnessAccount.has(f.data(),runner.getUUID(),WitnessAccount.Story.STATE_ROUTE),"the runner resolved");
                h.assertTrue(w.getBoolean("Completed")&&w.getString("Outcome").equals("watched_from_the_fence")&&WitnessAccount.has(f.data(),watcher.getUUID(),WitnessAccount.Story.STATE_ROUTE),"the watcher resolved");
                var ra=account(runner);var wa=account(watcher);
                h.assertTrue(ra.contains("I went across for it")&&ra.contains("At the gate I put the key in the padlock")&&ra.contains("station wagon")&&!ra.contains("stayed at the fence"),"the runner's account: "+ra);
                h.assertTrue(wa.contains("I stayed at the fence")&&wa.contains("called the gaps out loud, once")&&wa.contains("route_runner put the key in the padlock")&&!wa.contains("I went across"),"the watcher's account: "+wa);
                for(var word:new String[]{"red","orange","yellow","amber","white","black","green","blue"})h.assertTrue(!(" "+ra+" "+wa+" ").toLowerCase().contains(" "+word+" "),"no colour named: "+word);
                h.assertTrue(holds(runner,StateRouteRegistry.REFLECTOR.get())&&holds(watcher,StateRouteRegistry.REFLECTOR.get()),"each carries the reflector off the road");
                StateRoute.reset(s,l);
                h.assertTrue(s.mode==StateRouteScene.FAST&&!s.keyOut&&l.getBlockState(b.offset(StateRouteSite.MAILBOX)).getValue(StateRouteBlock.STAGE)==0&&!l.getBlockState(b.offset(StateRouteSite.GATE)).getValue(DoorBlock.OPEN),"set back for the next reader");})
            .thenSucceed();
    }
    @AfterBatch(batch="state_route_key") public static void keyDone(ServerLevel l){close();}

    /**
     * 0.4.851: the gate is the road's way on, so the House's doors had every hand on it and the padlock none. Whoever came to it with empty hands was taken through the shut gate into the
     * next hall, and whoever came with the key was too: the padlock never opened, and nobody could end the story. The case above asks the road itself and had not seen it. Here a reader
     * comes by one of the House's doors, goes every step on their own feet, and puts their own hand on each thing.
     */
    @GameTest(template="empty",batch="state_route_gate",timeoutTicks=4000)
    public static void thePadlockHoldsWhoeverHasNoKeyAndOnlyTheOpenGateLeadsOn(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);var gate=b.offset(StateRouteSite.GATE);var hall=b.offset(90,0,-20);var next=LabyrinthPlace.GRAY_CORRIDOR;
        f.chunks.hold(l,box(f).expandTowards(0,0,20));f.chunks.hold(l,new AABB(hall).inflate(24));f.chunks.hold(f.in,AABB.of(LabyrinthPlaces.slotBounds(f.origin,next)));
        ServerPlayer[] reader={null};boolean[] going={false};h.onEachTick(()->{if(going[0])HouseTransitionEvents.onPlayerTick(new PlayerTickEvent.Post(reader[0]));});
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"waiting for the ground")).thenExecute(()->{
            h.assertTrue(LabyrinthBuilder.buildOne(l.getServer(),P),"the House builds the road");f.built.add(P);EntrancePlaytestTests.buildHall(f,next);
            HallBehind.build(l,hall);f.data().putDoor(new LabyrinthData.Door("route_hall",l.dimension(),hall,Direction.SOUTH,LabyrinthData.toPlace(P),true));
            var p=NativeTestPlayers.survival(h,"route_gate");f.players.add(p);reader[0]=p;p.teleportTo(l,hall.getX()+.5,hall.getY(),hall.getZ()+2.5,180,0);p.setDeltaMovement(Vec3.ZERO);
            Hand.on(h,p,hall,"the hall's door");h.assertTrue(p.distanceToSqr(Vec3.atBottomCenterOf(b.offset(0,0,1)))<9&&p.getZ()>b.getZ()+1,"the hall's door has brought them before the road's: "+p.position().subtract(Vec3.atLowerCornerOf(b)));
        }).thenIdle(2);
        seq=Afoot.walk(h,seq,"from the door to the gate",()->new Afoot(reader[0],b).to(.5,0,1.5).to(.5,0,-4.3).to(5.5,0,-4.4)).thenExecute(()->{
            var p=reader[0];var on=f.data().door(OnwardDoors.id(P));h.assertTrue(on!=null&&on.lower.equals(gate),"the gate is the road's way on: "+on);f.data().deal(p.getUUID(),on,next.id(),false);
            NativeTestPlayers.messages(p);Hand.on(h,p,gate,"the padlocked gate");NativeTestPlayers.flush(p);var said=NativeTestPlayers.messages(p);var own=f.own(p,P);
            h.assertTrue(!LabyrinthDoors.isBusy(p)&&!own.contains("RouteExit"),"with empty hands they are taken on through the padlocked gate: "+own);
            h.assertTrue(own.getBoolean("RouteHeld")&&said.contains("The chain gives a hand's width and no more. The padlock is heavy and cold.")&&!l.getBlockState(gate).getValue(DoorBlock.OPEN),"the chain holds it: "+said+" "+own);
            // The traffic is asked about above. Tonight nothing comes.
            hush(scene(f),l.getGameTime());scene(f).convoyDone=true;
        });
        seq=Afoot.walk(h,seq,"over the road to the mailbox",()->new Afoot(reader[0],b).to(.5,0,-4.4).to(.5,0,-10.4).to(.5,-1,-12).to(.5,0,-13.6).to(.5,0,-20.6)).thenExecute(()->{
            var p=reader[0];Hand.on(h,p,b.offset(StateRouteSite.MAILBOX),"the mailbox");p.closeContainer();h.assertTrue(p.getMainHandItem().is(StateRouteRegistry.KEY.get())&&scene(f).mode==StateRouteScene.CRAWL,"the key is in their hand: "+p.getMainHandItem());
            hush(scene(f),l.getGameTime());
        });
        Afoot.walk(h,seq,"back over the road to the gate",()->new Afoot(reader[0],b).to(.5,0,-13.6).to(.5,-1,-12).to(.5,0,-10.4).to(.5,0,-4.4).to(5.5,0,-4.4)).thenExecute(()->{
            var p=reader[0];Hand.on(h,p,gate,"the padlock");
            h.assertTrue(scene(f).mode==StateRouteScene.DARK&&l.getBlockState(gate).getValue(DoorBlock.OPEN)&&l.getBlockState(gate.above()).getValue(DoorBlock.OPEN),"the key opens the padlock: the lights go out and the gate stands open");
            h.assertTrue(f.own(p,P).getBoolean("Completed")&&!holds(p,StateRouteRegistry.KEY.get())&&!LabyrinthDoors.isBusy(p),"it ends the story, and does not take them on: "+f.own(p,P));
        }).thenIdle(5).thenExecute(()->{Hand.on(h,reader[0],gate,"the open gate");going[0]=true;})
            .thenWaitUntil(()->h.assertTrue(reader[0].serverLevel()==f.in&&LabyrinthPlaces.placeAt(f.origin,reader[0].blockPosition())==next,"through the open gate into the next hall"))
            .thenExecute(()->h.assertTrue(f.own(reader[0],P).getBoolean("Completed"),"with the story as they ended it: "+f.own(reader[0],P)))
            .thenSucceed();
    }
    @AfterBatch(batch="state_route_gate") public static void gateDone(ServerLevel l){close();}

    /**
     * 0.4.851: whoever crosses with a torch in their hand has the key in their pack, for it goes where there is room. It turns in the padlock from there too. They had been told "The key is coming.", which is for whoever waits at the gate for them.
     */
    @GameTest(template="empty",batch="state_route_pack",timeoutTicks=3000)
    public static void theKeyTurnsInThePadlockFromThePackAsWell(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);var gate=b.offset(StateRouteSite.GATE);
        oneAcrossAndOneAtTheGate(h,f,"route_torch","route_friend",p->p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(Items.TORCH)))
            .thenExecute(()->{var p=f.players.get(0);var friend=f.players.get(1);
                h.assertTrue(p.getMainHandItem().is(Items.TORCH)&&holds(p,StateRouteRegistry.KEY.get()),"the torch in their hand, the key in their pack");var said=handOnTheGate(h,f,friend);
                h.assertTrue(said.contains(COMING)&&!l.getBlockState(gate).getValue(DoorBlock.OPEN),"whoever waits there is told it is on its way: "+said);
                f.at(friend,P,1.5,0,-4.4);f.at(p,P,5.5,0,-4.4);said=handOnTheGate(h,f,p);
                h.assertTrue(scene(f).mode==StateRouteScene.DARK&&l.getBlockState(gate).getValue(DoorBlock.OPEN)&&!holds(p,StateRouteRegistry.KEY.get())&&p.getMainHandItem().is(Items.TORCH),"with the torch still in their hand the key turns, and the gate stands open: "+scene(f).mode+" "+said);})
            .thenSucceed();
    }
    @AfterBatch(batch="state_route_pack") public static void packDone(ServerLevel l){close();}

    private static final String COMING="The chain gives a hand's width and no more. The key is coming.",HEAVY="The chain gives a hand's width and no more. The padlock is heavy and cold.";
    /** The road with nothing moving on it and its gate for a way on: the first of two readers has just had the key out of the mailbox, the other is at the gate. */
    private static GameTestSequence oneAcrossAndOneAtTheGate(GameTestHelper h,LiteraryTests.Fixture f,String across,String waits,java.util.function.Consumer<ServerPlayer> before){
        var b=f.base(P);var l=f.level(P);f.build(P);
        return h.startSequence().thenExecute(()->f.chunks.hold(l,box(f)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&scene(f)!=null,"the road is resident"))
            .thenExecute(()->{h.assertTrue(f.data().door(OnwardDoors.id(P))!=null||OnwardDoors.install(l,b,P),"the gate is the road's way on");
                for(var who:java.util.List.of(across,waits))f.player(who,P);f.at(f.players.get(0),P,.5,0,-20.6);f.at(f.players.get(1),P,5.5,0,-4.4);before.accept(f.players.get(0));})
            .thenWaitUntil(()->h.assertTrue(scene(f).party.size()==2,"two readers on the one road"))
            .thenExecute(()->{hush(scene(f),l.getGameTime());takeTheKey(h,f,f.players.get(0));});
    }
    private static void takeTheKey(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){Hand.on(h,p,f.base(P).offset(StateRouteSite.MAILBOX),"the mailbox");p.closeContainer();hush(scene(f),f.level(P).getGameTime());}
    private static java.util.List<String> handOnTheGate(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){NativeTestPlayers.flush(p);NativeTestPlayers.messages(p);Hand.on(h,p,f.base(P).offset(StateRouteSite.GATE),"the gate");NativeTestPlayers.flush(p);return NativeTestPlayers.messages(p);}
    /** Out of whichever slot it is in: null when they have none. */
    private static ItemStack theirKey(ServerPlayer p){var items=p.getInventory().items;for(int i=0;i<items.size();i++)if(items.get(i).is(StateRouteRegistry.KEY.get()))return p.getInventory().removeItemNoUpdate(i);return null;}
    private static boolean flagUp(LiteraryTests.Fixture f){var s=scene(f);return !s.keyOut&&s.mode==StateRouteScene.FAST&&f.level(P).getBlockState(f.base(P).offset(StateRouteSite.MAILBOX)).getValue(StateRouteBlock.STAGE)==0;}

    /** 0.4.851: the gate holds whoever has no key, so a key must never be gone. One that is thrown down, or falls at their feet out of a full pack, lies there for five minutes and is no more, and the mailbox had given no other. */
    @GameTest(template="empty",batch="state_route_down",timeoutTicks=3000)
    public static void aKeyThatLiesOnTheGroundUntilItIsGoneIsInTheMailboxAgain(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);net.minecraft.world.entity.item.ItemEntity[] down={null};
        oneAcrossAndOneAtTheGate(h,f,"route_loser","route_waits",p->{})
            .thenExecute(()->{var p=f.players.get(0);down[0]=p.drop(theirKey(p),false);down[0].setPos(b.getX()-8.5,b.getY(),b.getZ()-20.4);down[0].setDeltaMovement(Vec3.ZERO);})
            .thenIdle(50).thenExecute(()->{h.assertTrue(down[0].isAlive()&&scene(f).keyOut&&!flagUp(f),"as long as it lies there it is out: "+scene(f).keyOut);down[0].discard();})
            .thenWaitUntil(()->h.assertTrue(flagUp(f),"the flag is up again, and the road at speed"))
            .thenExecute(()->{takeTheKey(h,f,f.players.get(0));h.assertTrue(holds(f.players.get(0),StateRouteRegistry.KEY.get()),"and the mailbox has it for them");}).thenSucceed();
    }
    @AfterBatch(batch="state_route_down") public static void downDone(ServerLevel l){close();}

    /** 0.4.851: and one that was handed to a friend is the friend's to keep or lose. Only whoever had taken it out had been asked after. */
    @GameTest(template="empty",batch="state_route_handed",timeoutTicks=3000)
    public static void aKeyHandedToAFriendWhoIsGoneIsInTheMailboxAgain(GameTestHelper h){
        var f=fixture(h);var l=f.level(P);java.util.UUID[] id={null};
        oneAcrossAndOneAtTheGate(h,f,"route_fetches","route_keeps",p->{})
            .thenExecute(()->{var friend=f.players.get(1);friend.getInventory().add(theirKey(f.players.get(0)));id[0]=friend.getUUID();}).thenIdle(25)
            .thenExecute(()->{var friend=f.players.remove(1);NativeTestPlayers.remove(friend);}).thenIdle(45)
            .thenExecute(()->{h.assertTrue(scene(f).keyOut&&!flagUp(f),"for two minutes they may come back with it");scene(f).partySeen.put(id[0],l.getGameTime()-2401);})
            .thenWaitUntil(()->h.assertTrue(flagUp(f),"after that the flag is up again, and the road at speed"))
            .thenExecute(()->{takeTheKey(h,f,f.players.get(0));h.assertTrue(holds(f.players.get(0),StateRouteRegistry.KEY.get()),"and the mailbox has it for whoever is there");}).thenSucceed();
    }
    @AfterBatch(batch="state_route_handed") public static void handedDone(ServerLevel l){close();}

    /** 0.4.851: "The key is coming." is for whoever waits at the gate while somebody else has it. It was to be said to everybody once the key was out, to a reader alone on the road as well. */
    @GameTest(template="empty",batch="state_route_coming",timeoutTicks=3000)
    public static void theKeyIsOnlySaidToBeComingWhileSomebodyHasIt(GameTestHelper h){
        var f=fixture(h);
        oneAcrossAndOneAtTheGate(h,f,"route_has","route_asks",p->{}).thenExecute(()->{
            var p=f.players.get(0);var friend=f.players.get(1);var while1=handOnTheGate(h,f,friend);var key=theirKey(p);var none=handOnTheGate(h,f,friend);p.getInventory().add(key);var again=handOnTheGate(h,f,friend);
            h.assertTrue(while1.contains(COMING)&&again.contains(COMING)&&none.contains(HEAVY)&&!none.contains(COMING),"with somebody who has it "+while1+" "+again+", with nobody "+none);
        }).thenSucceed();
    }
    @AfterBatch(batch="state_route_coming") public static void comingDone(ServerLevel l){close();}

    /**
     * 0.4.851: a road stays dark while somebody who has ended it is there, and for two minutes after their game has stopped there. Whoever comes through the door meanwhile is not to find the story over before it has begun for them: once nobody is left who has ended it, the
     * night begins again as they stand on the starting shoulder. And whoever comes back into their game on a road that has begun again is not held by the padlock.
     */
    @GameTest(template="empty",batch="state_route_next",timeoutTicks=3000)
    public static void theNightBeginsAgainForWhoeverComesOnceNobodyWhoEndedItIsThere(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);var gate=b.offset(StateRouteSite.GATE);var next=LabyrinthPlace.GRAY_CORRIDOR;f.chunks.hold(f.in,AABB.of(LabyrinthPlaces.slotBounds(f.origin,next)));
        java.util.UUID[] ended={null};ServerPlayer[] going={null};h.onEachTick(()->{if(going[0]!=null)HouseTransitionEvents.onPlayerTick(new PlayerTickEvent.Post(going[0]));});
        String line="Across four lanes, under the one streetlight, a mailbox with its flag up. The gate beside you is padlocked.";
        oneAcrossAndOneAtTheGate(h,f,"route_ended","route_ended_too",p->{}).thenExecute(()->{
                EntrancePlaytestTests.buildHall(f,next);var p=f.players.get(0);ended[0]=p.getUUID();f.at(p,P,5.5,0,-4.4);handOnTheGate(h,f,p);
                h.assertTrue(scene(f).mode==StateRouteScene.DARK&&f.own(p,P).getBoolean("Completed")&&f.own(f.players.get(1),P).getBoolean("Completed"),"the padlock is off, and both of them have ended it");
                f.player("route_next",P);f.at(f.players.get(2),P,.5,0,-4.4);})
            .thenIdle(45).thenExecute(()->{h.assertTrue(scene(f).mode==StateRouteScene.DARK&&l.getBlockState(gate).getValue(DoorBlock.OPEN),"while they are there it stays as they have left it");
                NativeTestPlayers.remove(f.players.remove(1));NativeTestPlayers.remove(f.players.remove(0));f.at(f.players.get(0),P,.5,0,-20.6);})
            .thenIdle(45).thenExecute(()->{var p=f.players.get(0);h.assertTrue(scene(f).mode==StateRouteScene.DARK,"nor does it begin while somebody is out on it");NativeTestPlayers.flush(p);NativeTestPlayers.messages(p);f.at(p,P,.5,0,-4.4);})
            .thenIdle(45).thenExecute(()->{var p=f.players.get(0);NativeTestPlayers.flush(p);var said=NativeTestPlayers.messages(p);
                h.assertTrue(scene(f).mode==StateRouteScene.FAST&&!l.getBlockState(gate).getValue(DoorBlock.OPEN)&&flagUp(f)&&said.contains(line),"with those two out of the game it begins again for whoever is there: "+scene(f).mode+" "+said);
                hush(scene(f),l.getGameTime());f.at(p,P,4.5,0,-4.4);said=handOnTheGate(h,f,p);h.assertTrue(said.contains(HEAVY)&&!LabyrinthDoors.isBusy(p),"the padlock is on for them: "+said);
                var back=NativeTestPlayers.survival(h,"route_ended",ended[0]);f.players.add(back);back.teleportTo(l,b.getX()+5.5,b.getY(),b.getZ()-4.4,180,0);back.hasChangedDimension();back.setNoGravity(true);back.setDeltaMovement(Vec3.ZERO);
                f.data().deal(back.getUUID(),f.data().door(OnwardDoors.id(P)),next.id(),false);})
            .thenIdle(25).thenExecute(()->{h.assertTrue(scene(f).mode==StateRouteScene.FAST,"it goes on for whoever is in the middle of it");var back=f.players.get(1);var said=handOnTheGate(h,f,back);
                h.assertTrue(LabyrinthDoors.isBusy(back)&&!said.contains(HEAVY),"whoever has ended it is let through: "+said);going[0]=back;})
            .thenWaitUntil(()->h.assertTrue(f.players.get(1).serverLevel()==f.in&&LabyrinthPlaces.placeAt(f.origin,f.players.get(1).blockPosition())==next,"and on into the next hall"))
            .thenExecute(()->{var p=f.players.get(0);h.assertTrue(handOnTheGate(h,f,p).contains(HEAVY),"the padlock is on for whoever is left");f.at(p,P,.5,0,-20.6);takeTheKey(h,f,p);f.at(p,P,5.5,0,-4.4);handOnTheGate(h,f,p);
                h.assertTrue(scene(f).mode==StateRouteScene.DARK&&f.own(p,P).getBoolean("Completed"),"until they have crossed for the key themselves");}).thenSucceed();
    }
    @AfterBatch(batch="state_route_next") public static void nextDone(ServerLevel l){close();}

    /** 0.4.851: each account says what its own reader did. Whoever turned the key was to be told they had gone across for it, a friend who had waited at the gate all the while as well, and whoever had really fetched it only that they crossed too. */
    @GameTest(template="empty",batch="state_route_account",timeoutTicks=3000)
    public static void whoeverTurnsAKeyTheyWereHandedIsNotSaidToHaveFetchedIt(GameTestHelper h){
        var f=fixture(h);
        oneAcrossAndOneAtTheGate(h,f,"route_brought","route_turned",p->{}).thenExecute(()->{
            var p=f.players.get(0);var friend=f.players.get(1);friend.getInventory().add(theirKey(p));handOnTheGate(h,f,friend);var turned=account(friend);var fetched=account(p);
            h.assertTrue(turned.contains("I stayed at the fence. ")&&turned.contains("In the end I was the one with the key, and at the gate I put it in the padlock. ")&&!turned.contains("I went across"),"whoever turned it: "+turned);
            h.assertTrue(fetched.contains("I went across for it. ")&&fetched.contains("route_turned put the key in the padlock. ")&&!fetched.contains("I crossed too"),"whoever fetched it: "+fetched);
        }).thenSucceed();
    }
    @AfterBatch(batch="state_route_account") public static void accountDone(ServerLevel l){close();}

    /**
     * 0.4.852: at a crawl the cars push whoever is in their lane along with them. They let go before the hedge the road runs into: the arch over the lanes has no shoulder beside it, and every car that came through pushed whoever was in there back again. Asked at both ends of
     * the road, with a body that only stands in the lane and then walks out of it and back along the shoulder.
     */
    @GameTest(template="empty",batch="state_route_hedge",timeoutTicks=3000)
    public static void theCrawlLetsGoOfWhoeverItBringsToTheHedge(GameTestHelper h){
        var f=fixture(h);var b=f.base(P);var l=f.level(P);f.build(P);java.util.function.Function<ServerPlayer,Vec3> at=p->p.position().subtract(Vec3.atLowerCornerOf(b));
        h.startSequence().thenExecute(()->f.chunks.hold(l,box(f)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&scene(f)!=null,"the road is resident"))
            .thenExecute(()->{var p=f.player("route_east",P);f.player("route_west",P);f.at(p,P,.5,0,-20.6);look(p,Vec3.atCenterOf(b.offset(StateRouteSite.MAILBOX)));hush(scene(f),l.getGameTime());})
            .thenWaitUntil(()->h.assertTrue(f.own(f.players.get(0),P).getBoolean("RouteCrossed"),"across"))
            .thenExecute(()->{var p=f.players.get(0);Hand.on(h,p,b.offset(StateRouteSite.MAILBOX),"the mailbox");p.closeContainer();h.assertTrue(scene(f).mode==StateRouteScene.CRAWL&&!scene(f).traffic.isEmpty(),"the key is out, and every lane at a crawl");
                f.at(p,P,40.5,0,StateRouteSite.LANE_Z[0]);f.at(f.players.get(1),P,-39.5,0,StateRouteSite.LANE_Z[3]);})
            .thenExecuteFor(240,()->{for(var p:f.players)Leap.keys(p,0,false,false);})
            .thenExecute(()->{var east=at.apply(f.players.get(0));var west=at.apply(f.players.get(1));
                h.assertTrue(east.x>42&&west.x<-42,"the cars push whoever stands in their lane along: "+east+" "+west);
                h.assertTrue(east.x<StateRouteSite.HEDGE+1&&west.x>-StateRouteSite.HEDGE,"and let go of them before the hedge: "+east+" "+west);})
            .thenExecuteFor(40,()->{Leap.keys(f.players.get(0),0,true,false);Leap.keys(f.players.get(1),180,true,false);})
            .thenExecute(()->{var east=at.apply(f.players.get(0));var west=at.apply(f.players.get(1));h.assertTrue((StateRouteSite.onStart(east)||StateRouteSite.behindFence(east))&&StateRouteSite.onFar(west),"a few steps to the side, and they are off the road: "+east+" "+west);})
            .thenExecuteFor(60,()->{Leap.keys(f.players.get(0),90,true,false);Leap.keys(f.players.get(1),-90,true,false);})
            .thenExecute(()->{var east=at.apply(f.players.get(0));var west=at.apply(f.players.get(1));h.assertTrue(east.x<40&&west.x>-40,"and walk back along the shoulder: "+east+" "+west);StateRoute.reset(scene(f),l);}).thenSucceed();
    }
    @AfterBatch(batch="state_route_hedge") public static void hedgeDone(ServerLevel l){close();}
}
