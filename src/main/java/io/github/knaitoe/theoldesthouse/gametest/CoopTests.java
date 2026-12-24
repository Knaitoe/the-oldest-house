package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

/** 0.4.146: friends go into a vignette together; one story per thread, with an account for each way of being there. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_coop") @PrefixGameTestTemplate(false)
public final class CoopTests {
    private static LiteraryTests.Fixture active;
    private static void close(){GroupCrossings.forget();SharedVignettes.undraft(LabyrinthPlace.HILL_NURSERY);DrownedTown.clearAll();HouseTransitionEvents.clearAll();if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="coop_follow146") public static void followDone(ServerLevel l){close();}
    @AfterBatch(batch="coop_mixed146") public static void mixedDone(ServerLevel l){close();}
    @AfterBatch(batch="coop_cues270") public static void cuesDone(ServerLevel l){close();}
    @AfterBatch(batch="coop_thread146") public static void threadDone(ServerLevel l){close();}
    @AfterBatch(batch="coop_town148") public static void townDone(ServerLevel l){close();}
    @AfterBatch(batch="coop_child149") public static void childDone(ServerLevel l){close();}
    @AfterBatch(batch="coop_private151") public static void privateDone(ServerLevel l){SceneInstances.fixtureCap(null);close();}
    @AfterBatch(batch="coop_copies155") public static void harriganCopiesDone(ServerLevel l){SceneInstances.clear();close();}
    @AfterBatch(batch="coop_copies153") public static void copiesDone(ServerLevel l){SceneInstances.clear();close();}
    @AfterBatch(batch="coop_copies154") public static void novelCopiesDone(ServerLevel l){SceneInstances.clear();close();}
    @AfterBatch(batch="coop_clap158") public static void clapCopiesDone(ServerLevel l){SceneInstances.fixtureCap(null);HideAndClap.clearAll();SceneInstances.clear();close();}
    @AfterBatch(batch="coop_together162") public static void togetherDone(ServerLevel l){close();}
    @AfterBatch(batch="coop_vault162") public static void vaultDone(ServerLevel l){close();}
    // Every batch puts its readers away after it: a fixture left open keeps its players on the server, standing in the halls the
    // later suites use (three of them at the straight hall's far door, where Johnny is to stand), and its held doors held.
    @AfterBatch(batch="coop_halls400") public static void hallsDone(ServerLevel l){close();}
    @AfterBatch(batch="coop_anchor402") public static void anchorDone(ServerLevel l){close();}
    @AfterBatch(batch="coop_cover162") public static void coverDone(ServerLevel l){close();}
    private static final LabyrinthPlace SCENE=LabyrinthPlace.HILL_NURSERY;
    private static ServerPlayer player(GameTestHelper h,LiteraryTests.Fixture f,String name){var p=NativeTestPlayers.survival(h,name);f.players.add(p);return p;}
    private static void at(ServerPlayer p,ServerLevel l,BlockPos at){p.stopRiding();p.teleportTo(l,at.getX()+.5,at.getY(),at.getZ()+.5,180,0);p.setDeltaMovement(Vec3.ZERO);p.connection.resetPosition();p.hasChangedDimension();p.resetFallDistance();}
    private static void click(ServerPlayer p,BlockPos at){p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),Direction.SOUTH,at,false));}
    private static void hold(LiteraryTests.Fixture f,LabyrinthPlace place){var slot=LabyrinthPlaces.slotBounds(f.origin,place);f.chunks.hold(f.level(place),new AABB(slot.minX(),slot.minY(),slot.minZ(),slot.maxX()+1,slot.maxY()+1,slot.maxZ()+1));}
    private static void hall(LiteraryTests.Fixture f,LabyrinthPlace hall){var b=f.base(hall);LabyrinthHalls.build(f.in,b,hall);LabyrinthBuilder.registerDoors(f.data(),hall,b);f.built.add(hall);}
    private static LabyrinthPlace where(LiteraryTests.Fixture f,ServerPlayer p){return LabyrinthPlaces.placeAt(f.origin,p.blockPosition());}
    private static void away(LiteraryTests.Fixture f,ServerPlayer p){at(p,f.in,f.base(LabyrinthPlace.STRAIGHT_HALL).offset(0,0,-4));}

    @GameTest(template="empty",batch="coop_follow146",timeoutTicks=2400)
    public static void friendsThroughOneDoorShareTheSceneAndAFriendWhoFinishedItGoesOnAlone(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var lead=player(h,f,"coop_lead");var friend=player(h,f,"coop_friend");var done=player(h,f,"coop_done");
        hold(f,LabyrinthPlace.STRAIGHT_HALL);hold(f,LabyrinthPlace.BENT_HALL);hold(f,SCENE);
        var everyone=List.of(lead,friend,done);boolean[] ticking={false};LabyrinthData.Door[] far={null};
        h.onEachTick(()->{if(ticking[0])for(var p:everyone)HouseTransitionEvents.onPlayerTick(new PlayerTickEvent.Post(p));});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the halls and the nursery are resident"))
            .thenExecute(()->{
                hall(f,LabyrinthPlace.STRAIGHT_HALL);hall(f,LabyrinthPlace.BENT_HALL);f.build(SCENE);
                var story=WitnessAccount.Story.of(SCENE.id());WitnessAccount.resolve(f.data(),done.getUUID(),story,"heard_the_knocks_answered");
                far[0]=f.data().door(LabyrinthPlace.STRAIGHT_HALL.id()+"/far");var front=far[0].lower.relative(far[0].facing);
                f.data().deal(lead.getUUID(),far[0],SCENE.id(),false);
                f.data().deal(friend.getUUID(),far[0],LabyrinthPlace.BENT_HALL.id(),false);
                f.data().deal(done.getUUID(),far[0],LabyrinthPlace.BENT_HALL.id(),false);
                // The friends hang back while the first goes through alone.
                at(lead,f.in,front);at(friend,f.in,front.south(9));at(done,f.in,front.south(9).east(2));ticking[0]=true;click(lead,far[0].lower);
            })
            .thenWaitUntil(()->h.assertTrue(!LabyrinthDoors.isBusy(lead)&&where(f,lead)==SCENE,"the first through comes into the nursery"))
            .thenExecute(()->{var front=far[0].lower.relative(far[0].facing);at(friend,f.in,front);click(friend,far[0].lower);})
            .thenWaitUntil(()->h.assertTrue(!LabyrinthDoors.isBusy(friend)&&where(f,friend)==SCENE,"a friend through the same door soon after comes into the same nursery, not the hall they had been dealt"))
            .thenExecute(()->{
                var thread=VignetteThreads.threadId(f.data(),SCENE,lead.getUUID());
                h.assertTrue(thread!=null&&thread.equals(VignetteThreads.threadId(f.data(),SCENE,friend.getUUID())),"arriving together, they share one thread");
                var t=VignetteThreads.thread(f.data(),SCENE,lead.getUUID());
                h.assertTrue(!VignetteThreads.partway(t,lead.getUUID())&&!VignetteThreads.partway(t,friend.getUUID())&&t.getInt("Visit")==1,"both are there from its first visit");
                h.assertTrue(f.data().returnDepth(friend.getUUID())==1,"following is an ordinary crossing for the friend");
                var front=far[0].lower.relative(far[0].facing);at(done,f.in,front);click(done,far[0].lower);
            })
            .thenWaitUntil(()->h.assertTrue(!LabyrinthDoors.isBusy(done)&&where(f,done)==LabyrinthPlace.BENT_HALL,"a friend who has finished the nursery goes on through their own door"))
            .thenExecute(()->{
                h.assertTrue(VignetteThreads.threadId(f.data(),SCENE,done.getUUID())==null,"and joins no thread of it");
                for(var p:everyone)h.assertTrue(p.isAlive()&&p.getHealth()==20,"nobody is hurt");
                f.reload();h.assertTrue(VignetteThreads.threadId(f.data(),SCENE,friend.getUUID())!=null,"the thread survives a reload");
            }).thenSucceed();
    }

    @GameTest(template="empty",batch="coop_mixed146",timeoutTicks=2400)
    public static void aMixedGroupAtOneDoorIsDealtAVignetteNoneHasStartedOrSplits(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var lead=player(h,f,"mixed_lead");var done=player(h,f,"mixed_done");var watcher=player(h,f,"mixed_watcher");
        hold(f,LabyrinthPlace.STRAIGHT_HALL);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{
                hall(f,LabyrinthPlace.STRAIGHT_HALL);var data=f.data();var far=data.door(LabyrinthPlace.STRAIGHT_HALL.id()+"/far");var front=far.lower.relative(far.facing);
                WitnessAccount.resolve(data,done.getUUID(),WitnessAccount.Story.of(SCENE.id()),"heard_the_knocks_answered");
                at(lead,f.in,front);at(done,f.in,front.east(2));at(watcher,f.in,front.west(2));watcher.setGameMode(GameType.SPECTATOR); // a spectator at the door is not part of the group
                data.deal(lead.getUUID(),far,SCENE.id(),false);
                GroupCrossings.forget();GroupCrossings.before(lead,far);
                var dealt=LabyrinthPlace.byId(data.deal(lead.getUUID(),far).place());
                h.assertTrue(dealt!=SCENE&&SharedVignettes.followable(dealt),"a friend at the door has finished the nursery, so the first through is dealt a scene they can share: "+dealt);
                h.assertTrue(LabyrinthDealer.vignettesAvailable(data,lead.getUUID()).contains(dealt)&&LabyrinthDealer.vignettesAvailable(data,done.getUUID()).contains(dealt),"one either could be dealt");
                var story=WitnessAccount.Story.of(dealt.id());
                h.assertTrue(story==null||!WitnessAccount.begun(data,lead.getUUID(),story)&&!WitnessAccount.begun(data,done.getUUID(),story),"and one neither has started");
                // With nothing left that neither has started, they split: the first keeps their own door.
                for(var v:LabyrinthDealer.vignettesAvailable(data,lead.getUUID()))data.visit(done.getUUID(),v);
                data.deal(lead.getUUID(),far,SCENE.id(),false);GroupCrossings.forget();GroupCrossings.before(lead,far);
                h.assertTrue(SCENE.id().equals(data.deal(lead.getUUID(),far).place()),"with no scene neither has started, the group splits and the first keeps the nursery");
                // Friends who can all share it keep what was dealt.
                done.teleportTo(f.in,front.getX()+.5,front.getY(),front.getZ()+20.5,180,0);var fresh=player(h,f,"mixed_fresh");at(fresh,f.in,front.east(1));
                data.deal(lead.getUUID(),far,SCENE.id(),false);GroupCrossings.forget();GroupCrossings.before(lead,far);
                h.assertTrue(SCENE.id().equals(data.deal(lead.getUUID(),far).place()),"a friend who can share the nursery changes nothing");
                // 0.4.150: the Goatman's readers take cousins' places, so a group at its door goes in together.
                data.deal(lead.getUUID(),far,LabyrinthPlace.GOATMAN.id(),false);GroupCrossings.forget();GroupCrossings.before(lead,far);
                h.assertTrue(LabyrinthPlace.GOATMAN.id().equals(data.deal(lead.getUUID(),far).place()),"a group at the Goatman's door keeps it");
                // A scene not ready for a second reader is swapped for one the group can share.
                data.deal(lead.getUUID(),far,LabyrinthPlace.HIDE_AND_CLAP.id(),false);GroupCrossings.forget();GroupCrossings.before(lead,far);
                var swapped=LabyrinthPlace.byId(data.deal(lead.getUUID(),far).place());
                h.assertTrue(swapped!=LabyrinthPlace.HIDE_AND_CLAP&&SharedVignettes.followable(swapped),"the clapping game has one blindfold, so a group is dealt a shared scene instead: "+swapped);
                h.assertTrue(!SharedVignettes.followable(LabyrinthPlace.BACKSEAT)&&!SharedVignettes.followable(LabyrinthPlace.BORRASCA)&&SharedVignettes.followable(LabyrinthPlace.THREE_FINGERS),"the backseat and the private sites stay one reader's");
            }).thenSucceed();
    }

    /**
     * 0.4.270 (the owner: "Add a subtle indication that friends can follow through this door, plus feedback when private scenes or
     * different story progress will separate them"): at a door held by a friend's crossing, a reader who can follow is told the way is
     * open; one who has finished what lies behind it is told so; nobody too far off, nor the one who went, is told anything. A reader
     * who comes through after and cannot follow is told why; when the group splits at the door, the first through is told the others
     * will find their own way, and each friend who cannot follow is told so, while a friend who could is not.
     */
    @GameTest(template="empty",batch="coop_cues270",timeoutTicks=2400)
    public static void friendsAtAHeldDoorAreToldWhetherTheyCanFollowAndWhyTheySplit(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var lead=player(h,f,"cue_lead");var friend=player(h,f,"cue_friend");var done=player(h,f,"cue_done");var away=player(h,f,"cue_away");
        hold(f,LabyrinthPlace.STRAIGHT_HALL);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{
                hall(f,LabyrinthPlace.STRAIGHT_HALL);var data=f.data();var far=data.door(LabyrinthPlace.STRAIGHT_HALL.id()+"/far");var front=far.lower.relative(far.facing);
                WitnessAccount.resolve(data,done.getUUID(),WitnessAccount.Story.of(SCENE.id()),"heard_the_knocks_answered");
                GroupCrossings.forget();
                at(lead,f.in,front);at(friend,f.in,front.east(1));at(done,f.in,front.west(1));at(away,f.in,front.south(14));
                GroupCrossings.crossed(lead,far,SCENE);
                var open=GroupCrossings.cue(friend);
                h.assertTrue(open!=null&&open.contains("cue_lead")&&open.contains("still open"),"a friend who can follow is told the way is open: "+open);
                var closed=GroupCrossings.cue(done);
                h.assertTrue(closed!=null&&closed.contains("already been"),"a friend who finished the nursery is told they have been there: "+closed);
                h.assertTrue(GroupCrossings.cue(away)==null&&GroupCrossings.cue(lead)==null,"nobody far off, nor the one who went, is told anything");
                GroupCrossings.before(done,far);
                h.assertTrue(GroupCrossings.owed(done.getUUID()).stream().anyMatch(l->l.contains("already been")),"coming through after, they are told why their door leads elsewhere: "+GroupCrossings.owed(done.getUUID()));
                // The group splits at the door: nothing left that all of them could go into.
                GroupCrossings.forget();
                for(var v:LabyrinthDealer.vignettesAvailable(data,lead.getUUID()))data.visit(done.getUUID(),v);
                data.deal(lead.getUUID(),far,SCENE.id(),false);GroupCrossings.before(lead,far);
                h.assertTrue(SCENE.id().equals(data.deal(lead.getUUID(),far).place()),"the first through keeps the nursery");
                h.assertTrue(GroupCrossings.owed(lead.getUUID()).stream().anyMatch(l->l.contains("find their own way")),"and is told the others will find their own way: "+GroupCrossings.owed(lead.getUUID()));
                h.assertTrue(GroupCrossings.owed(done.getUUID()).stream().anyMatch(l->l.contains("cue_lead")&&l.contains("cannot follow")),"the friend who cannot follow is told so: "+GroupCrossings.owed(done.getUUID()));
                h.assertTrue(GroupCrossings.owed(friend.getUUID()).isEmpty(),"a friend who could follow is told nothing");
                GroupCrossings.forget();
            }).thenSucceed();
    }

    /**
     * 0.4.400 (the owner: "room crossings don't allow time for other players to join?"): a door onto an ordinary hall is held for the
     * group like a story's. The first through keeps the hall dealt to them; a friend who follows through the same door within the
     * window comes out in the same hall, whatever their own way would have dealt, is shown the way is open, and is told of no split.
     * Once the door is no longer held, a reader's door is their own again.
     */
    @GameTest(template="empty",batch="coop_halls400",timeoutTicks=2400)
    public static void aFriendWhoFollowsThroughAHallDoorComesOutInTheSameHall(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var lead=player(h,f,"hall_lead");var friend=player(h,f,"hall_friend");var late=player(h,f,"hall_late");
        hold(f,LabyrinthPlace.STRAIGHT_HALL);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{
                hall(f,LabyrinthPlace.STRAIGHT_HALL);var data=f.data();var far=data.door(LabyrinthPlace.STRAIGHT_HALL.id()+"/far");var front=far.lower.relative(far.facing);
                GroupCrossings.forget();at(lead,f.in,front);at(friend,f.in,front.east(1));at(late,f.in,front.south(14));
                var laundry=LabyrinthPlace.LAUNDRY_HALL;var stacks=LabyrinthPlace.STACKS_HALL;
                h.assertTrue(GroupCrossings.wayOn(laundry)&&GroupCrossings.wayOn(stacks)&&!GroupCrossings.wayOn(SCENE),"the halls are ways on; the nursery is a story");
                data.deal(lead.getUUID(),far,laundry.id(),false);data.deal(friend.getUUID(),far,stacks.id(),false);data.deal(late.getUUID(),far,stacks.id(),false);
                GroupCrossings.before(lead,far);
                h.assertTrue(laundry.id().equals(data.deal(lead.getUUID(),far).place()),"the first through keeps the hall dealt to them");
                GroupCrossings.crossed(lead,far,laundry);
                var open=GroupCrossings.cue(friend);
                h.assertTrue(open!=null&&open.contains("hall_lead")&&open.contains("still open"),"a friend at the door is told the way is open behind them: "+open);
                GroupCrossings.before(friend,far);
                h.assertTrue(laundry.id().equals(data.deal(friend.getUUID(),far).place()),"following through the same door, the friend comes out in the same hall, not the one their own way dealt: "+data.deal(friend.getUUID(),far).place());
                h.assertTrue(GroupCrossings.owed(friend.getUUID()).isEmpty(),"and is told of no split: "+GroupCrossings.owed(friend.getUUID()));
                // 0.4.401: long after, while the first through is still beyond the door (their way back runs through it), it still
                // leads where they went, for a reader who comes to it from far down the hall.
                var through=new LabyrinthData.Waypoint(far.dimension,Vec3.atBottomCenterOf(far.lower),far.facing.toYRot(),true);
                data.pushReturn(lead.getUUID(),through);GroupCrossings.age(GroupCrossings.WINDOW*4);
                at(late,f.in,front);GroupCrossings.before(late,far);
                h.assertTrue(laundry.id().equals(data.deal(late.getUUID(),far).place()),"two minutes on, the door still leads where the first went while they are beyond it: "+data.deal(late.getUUID(),far).place());
                // Once they have come back through it, and the half minute is long past, a reader's door leads where their own way deals it.
                h.assertTrue(data.consumeReturn(lead.getUUID(),through),"the first through comes back");
                data.deal(late.getUUID(),far,stacks.id(),false);GroupCrossings.before(late,far);
                h.assertTrue(stacks.id().equals(data.deal(late.getUUID(),far).place()),"after the door is let go, a reader's door is their own again: "+data.deal(late.getUUID(),far).place());
                GroupCrossings.forget();
            }).thenSucceed();
    }

    private static LabyrinthData.Door firstDealt(LabyrinthData data,LabyrinthPlace place){
        for(var spec:place.doors()){var door=data.door(place.doorId(spec));if(door!=null&&LabyrinthData.DEALT.equals(door.destination))return door;}return null;
    }

    /**
     * 0.4.402, the owner: "the game tracks where it expects players to be and not where they actually are. this is especially apparent
     * when teleporting to/from friends". A reader moved by a command takes up where they land: a friend's way through the House, the
     * spot they were moved from when alone in a room, nothing in the manor. A real /tp does it too.
     */
    @GameTest(template="empty",batch="coop_anchor402",timeoutTicks=2400)
    public static void aReaderTeleportedToAFriendTakesUpTheFriendsWayAndAloneStartsFromWhereTheyWere(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var lead=player(h,f,"anchor_lead");var friend=player(h,f,"anchor_friend");
        var straight=LabyrinthPlace.STRAIGHT_HALL;var bent=LabyrinthPlace.BENT_HALL;
        hold(f,straight);hold(f,bent);
        BlockPos[] manor={null};var expected=new ArrayList<LabyrinthData.Waypoint>();
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the halls are resident"))
            .thenExecute(()->{
                TeleportAnchor.forget();GroupCrossings.forget();
                hall(f,straight);hall(f,bent);var data=f.data();
                var bentDoor=firstDealt(data,bent);var straightDoor=firstDealt(data,straight);
                h.assertTrue(bentDoor!=null&&straightDoor!=null,"both halls have a dealt door");
                // The lead came out of the bent hall by its door into the straight hall; the straight hall's door leads to the stacks.
                var w1=new LabyrinthData.Waypoint(bentDoor.dimension,Vec3.atBottomCenterOf(bentDoor.lower),bentDoor.facing.toYRot(),true);
                data.pushReturn(lead.getUUID(),w1);
                data.rememberNode(lead.getUUID(),LabyrinthData.routeKey(List.of(),bent),Map.of(bentDoor.id,new LabyrinthData.Deal(straight.id(),false,false)));
                data.deal(lead.getUUID(),straightDoor,LabyrinthPlace.STACKS_HALL.id(),false);
                data.rememberNode(lead.getUUID(),data.nodeKey(lead.getUUID(),straight),Map.of(straightDoor.id,new LabyrinthData.Deal(LabyrinthPlace.STACKS_HALL.id(),false,false)));
                // The friend came another way, and their door here leads elsewhere.
                data.pushReturn(friend.getUUID(),new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(3,64,3),0F,true));
                data.pushReturn(friend.getUUID(),new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(5,64,9),0F,true));
                data.deal(friend.getUUID(),straightDoor,LabyrinthPlace.BEDROOM_HALL.id(),false);
                var sb=f.base(straight);var bb=f.base(bent);
                at(lead,f.in,sb.offset(0,0,-8));at(friend,f.in,bb.offset(0,0,-6));
                // Teleported to the lead.
                var from=TeleportAnchor.before(friend);h.assertTrue(from.place()==bent,"the friend was in the bent hall: "+from.place());
                at(friend,f.in,sb.offset(1,0,-8));
                h.assertTrue("friend".equals(TeleportAnchor.reanchor(friend,from)),"the friend takes up the lead's way");
                h.assertTrue(data.returns(friend.getUUID()).equals(data.returns(lead.getUUID())),"the way back is the lead's way back");
                h.assertTrue(data.nodeKey(friend.getUUID(),straight)==data.nodeKey(lead.getUUID(),straight)&&data.returnDepth(friend.getUUID())==data.returnDepth(lead.getUUID()),"the room is known by the lead's route, at the lead's depth");
                h.assertTrue(LabyrinthPlace.STACKS_HALL.id().equals(data.deal(friend.getUUID(),straightDoor).place()),"the door here leads where the lead's does, not where the friend's old way dealt it: "+data.deal(friend.getUUID(),straightDoor).place());
                var behind=data.node(friend.getUUID(),LabyrinthData.routeKey(List.of(),bent));
                h.assertTrue(behind!=null&&straight.id().equals(behind.get(bentDoor.id).place())&&straight.id().equals(data.deal(friend.getUUID(),bentDoor).place()),"going back, the room before is as the lead found it");
                // Moved within the same room: nothing changes.
                var same=TeleportAnchor.before(friend);at(friend,f.in,sb.offset(-1,0,-12));
                h.assertTrue("same room".equals(TeleportAnchor.reanchor(friend,same)),"a move within the room changes nothing");
                // Alone in another room: the spot they were moved from is the way back, and the room's doors are dealt.
                for(int dx=-24;dx<=24&&manor[0]==null;dx++)for(int dz=-24;dz<=24&&manor[0]==null;dz++)if(HouseLayout.isInsideDomesticVolume(dx+.5,1,dz+.5))manor[0]=f.origin.offset(dx,1,dz);
                h.assertTrue(manor[0]!=null,"a spot in the manor");
                at(lead,f.in,manor[0]);
                var away=TeleportAnchor.before(friend);at(friend,f.in,bb.offset(0,0,-6));
                h.assertTrue("alone".equals(TeleportAnchor.reanchor(friend,away)),"alone in the bent hall");
                var top=data.peekReturn(friend.getUUID());
                h.assertTrue(top!=null&&!top.door()&&top.pos().distanceTo(away.pos())<.01,"the way back is the spot they were moved from: "+top);
                h.assertTrue(data.deal(friend.getUUID(),bentDoor)!=null,"the room's door is dealt from there");
                // Into the manor: nothing of a way back to keep.
                var home=TeleportAnchor.before(friend);at(friend,f.in,manor[0].east());
                h.assertTrue("manor".equals(TeleportAnchor.reanchor(friend,home))&&data.returnCount(friend.getUUID())==0,"in the manor the way back is cleared");
                // A real /tp to the lead, back in the straight hall.
                data.pushReturn(friend.getUUID(),new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(7,64,7),0F,true));
                at(lead,f.in,sb.offset(0,0,-8));at(friend,f.in,bb.offset(0,0,-6));expected.addAll(data.returns(lead.getUUID()));
                var server=f.in.getServer();var to=sb.offset(1,0,-8);
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(4).withSuppressedOutput(),
                        "execute in "+f.in.dimension().location()+" run tp anchor_friend "+(to.getX()+.5)+" "+to.getY()+" "+(to.getZ()+.5));
            })
            .thenWaitUntil(()->h.assertTrue(f.data().returns(friend.getUUID()).equals(expected),"after a real /tp the friend's way back is the lead's: "+f.data().returns(friend.getUUID())))
            .thenExecute(()->{TeleportAnchor.forget();GroupCrossings.forget();})
            .thenSucceed();
    }

    /** A drafted scene for this fixture: every way of being there has its own line, and the holder's beat waits for them. */
    private static final SharedVignettes.Scene DRAFT=new SharedVignettes.Scene(){
        @Override public @Nullable String line(VignetteRole role,String outcome,String actor){return switch(role){
            case WITNESS->"I stood in the cold room while "+actor+" knocked. The wall knocked back.";
            case PARTWAY->"I came in late. "+actor+" was already at the wall.";
            case AFTERMATH->"The chalk was still on the wall when I came back.";
            default->null;};}
        @Override public @Nullable UUID waitsFor(LabyrinthData data,CompoundTag thread){return thread.getBoolean("NeedsHolder")?VignetteThreads.holder(thread):null;}
        @Override public void release(MinecraftServer server,CompoundTag thread){thread.putBoolean("Released",true);}
    };
    private static String pages(LabyrinthData data,ServerPlayer p){
        var book=WitnessAccount.book(data,p.getUUID(),p.getGameProfile().getName(),false);var text=new StringBuilder();
        for(var page:book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages())text.append(page.raw().getString()).append('\n');return text.toString();
    }

    @GameTest(template="empty",batch="coop_thread146",timeoutTicks=2400)
    public static void aSharedEndingIsWatchedJoinedPartwayAndReadAfterwardsEachInTheirOwnWords(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;hold(f,SCENE);hold(f,LabyrinthPlace.STRAIGHT_HALL);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the nursery is resident"))
            .thenExecute(()->{
                SharedVignettes.draft(SCENE,DRAFT);var data=f.data();var story=WitnessAccount.Story.of(SCENE.id());
                var actor=player(h,f,"coop_actor");var witness=player(h,f,"coop_witness");var absent=player(h,f,"coop_absent");var late=player(h,f,"coop_late");var spectator=player(h,f,"coop_spectator");
                // The first visit: three readers arrive together.
                for(var p:List.of(actor,witness,absent)){f.arrive(p,SCENE);VignetteThreads.arrived(p,SCENE);}
                var id=VignetteThreads.threadId(data,SCENE,actor.getUUID());
                h.assertTrue(id!=null&&id.equals(VignetteThreads.threadId(data,SCENE,witness.getUUID()))&&id.equals(VignetteThreads.threadId(data,SCENE,absent.getUUID())),"the readers on the first visit share one thread");
                for(var p:List.of(actor,witness,absent))away(f,p);
                // A later visit: two of them come back, and a reader new to the nursery comes in with them.
                f.arrive(actor,SCENE);VignetteThreads.arrived(actor,SCENE);f.arrive(late,SCENE);VignetteThreads.arrived(late,SCENE);f.arrive(witness,SCENE);VignetteThreads.arrived(witness,SCENE);
                var t=VignetteThreads.thread(data,SCENE,actor.getUUID());
                h.assertTrue(t.getInt("Visit")==2&&id.equals(VignetteThreads.threadId(data,SCENE,late.getUUID()))&&VignetteThreads.partway(t,late.getUUID())&&!VignetteThreads.partway(t,witness.getUUID()),"the newcomer joins the thread partway; the others are from its start");
                f.arrive(spectator,SCENE);spectator.setGameMode(GameType.SPECTATOR);VignetteThreads.arrived(spectator,SCENE);
                h.assertTrue(VignetteThreads.threadId(data,SCENE,spectator.getUUID())==null,"a spectator joins no thread");
                // A beat that needs the holder waits for them: the others are not dealt it alone.
                VignetteThreads.hold(data,SCENE,actor);t=VignetteThreads.thread(data,SCENE,actor.getUUID());t.putBoolean("NeedsHolder",true);VignetteThreads.saveThread(data,SCENE,actor.getUUID(),t);
                h.assertTrue(VignetteThreads.waiting(data,witness.getUUID(),SCENE)&&!VignetteThreads.waiting(data,actor.getUUID(),SCENE),"the thread waits for its holder");
                h.assertTrue(!LabyrinthDealer.vignettesAvailable(data,witness.getUUID()).contains(SCENE)&&GroupCrossings.canJoin(data,witness.getUUID(),SCENE,id),"alone it is not dealt to the others, though they can follow the holder in");
                // A holder long gone: what they hold goes back, so the thread is never stuck.
                t=VignetteThreads.thread(data,SCENE,actor.getUUID());t.putLong("HolderSince",f.in.getServer().overworld().getGameTime()-VignetteThreads.RELEASE-1);VignetteThreads.saveThread(data,SCENE,actor.getUUID(),t);
                VignetteThreads.releaseOverdue(f.in.getServer());
                h.assertTrue(VignetteThreads.holder(VignetteThreads.thread(data,SCENE,actor.getUUID()))!=null,"never while the holder is there");
                away(f,actor);VignetteThreads.releaseOverdue(f.in.getServer());t=VignetteThreads.thread(data,SCENE,actor.getUUID());
                h.assertTrue(VignetteThreads.holder(t)==null&&t.getBoolean("Released"),"the scene takes it back once the holder has been gone too long");
                t.remove("NeedsHolder");VignetteThreads.saveThread(data,SCENE,actor.getUUID(),t);f.arrive(actor,SCENE);VignetteThreads.arrived(actor,SCENE);
                // The actor ends it. Those there watched; the newcomer watched from where they came in.
                WitnessAccount.resolve(actor,story,"heard_the_knocks_answered");
                h.assertTrue(WitnessAccount.role(data,actor.getUUID(),story)==VignetteRole.ACTOR,"the one who acted holds an actor's account");
                h.assertTrue(WitnessAccount.has(data,witness.getUUID(),story)&&WitnessAccount.role(data,witness.getUUID(),story)==VignetteRole.WITNESS,"a member there throughout gets their own witness account and the credit");
                h.assertTrue(WitnessAccount.has(data,late.getUUID(),story)&&WitnessAccount.role(data,late.getUUID(),story)==VignetteRole.PARTWAY,"the newcomer's account is a late joiner's");
                h.assertTrue(!WitnessAccount.has(data,absent.getUUID(),story)&&!WitnessAccount.has(data,spectator.getUUID(),story),"neither the absent member nor a spectator is credited for what they did not see");
                var words=pages(data,witness);
                h.assertTrue(words.contains("while coop_actor knocked")&&!words.contains(story.text),"the witness reads their own drafted words, naming who acted, not the actor's account");
                h.assertTrue(pages(data,late).contains("I came in late. coop_actor"),"the late joiner reads theirs");
                h.assertTrue(pages(data,actor).contains(story.text),"the actor's account is unchanged");
                h.assertTrue(!LiteraryVignettes.personal(data,witness.getUUID(),SCENE).getBoolean("Completed")&&!f.own(witness,SCENE).getBoolean("Ready"),"another reader's act is never this reader's own act in the scene");
                h.assertTrue(LabyrinthDealer.finishedFor(data,witness.getUUID(),SCENE),"for the witness the nursery's door is a passage now");
                // The member who was elsewhere comes back to its aftermath.
                f.arrive(absent,SCENE);VignetteThreads.arrived(absent,SCENE);
                h.assertTrue(WitnessAccount.role(data,absent.getUUID(),story)==VignetteRole.AFTERMATH&&pages(data,absent).contains("The chalk was still on the wall"),"the absent member reads the aftermath");
                f.reload();h.assertTrue(WitnessAccount.role(f.data(),witness.getUUID(),story)==VignetteRole.WITNESS&&VignetteThreads.thread(f.data(),SCENE,absent.getUUID()).getBoolean("Ended"),"roles and the ended thread survive a reload");
            }).thenSucceed();
    }

    /** 0.4.148: the drowned town's story is the world's, so everyone in Proofrock when the roof opens watched it. */
    @GameTest(template="empty",batch="coop_town148",timeoutTicks=2400)
    public static void everyoneInProofrockWhenTheRoofOpensWatchedItInTheirOwnWords(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var town=LabyrinthPlace.DROWNED_TOWN;var b=f.base(town);var hatch=b.offset(DrownedTown.ROOF_HATCH);
        f.chunks.hold(f.out,new AABB(hatch).inflate(8));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the drowned church is resident")).thenExecute(()->{
            var data=f.data();var story=WitnessAccount.Story.DROWNED_TOWN;
            var actor=player(h,f,"town_actor");var early=player(h,f,"town_early");var late=player(h,f,"town_late");var away=player(h,f,"town_away");var spectator=player(h,f,"town_spectator");
            // The first visit, for the essays: two readers are in Proofrock for it.
            var state=new CompoundTag();state.putInt("Visit",1);data.setState(DrownedTown.ID,state);
            for(var p:List.of(actor,early)){at(p,f.out,hatch.south(2));DrownedTown.noteFirstVisit(data,p);}
            // The second: the essays dried and the church unlocked. A newcomer comes too; one reader is elsewhere.
            state=data.state(DrownedTown.ID);state.putInt("Visit",2);state.putInt("DryMask",7);state.putBoolean("ChurchUnlocked",true);data.setState(DrownedTown.ID,state);
            at(late,f.out,hatch.south(3));DrownedTown.noteFirstVisit(data,late);
            at(spectator,f.out,hatch.east(2));spectator.setGameMode(GameType.SPECTATOR);DrownedTown.noteFirstVisit(data,spectator);
            at(away,f.out,b.offset(0,0,240));
            h.assertTrue(SharedVignettes.drafted(town)!=null&&SharedVignettes.drafted(town).whole(),"the drowned town is drafted, and its story is the world's");
            h.assertTrue(DrownedTown.openRoof(actor,hatch),"the reader beneath the hatch lets the breath go and the roof opens");
            h.assertTrue(WitnessAccount.has(data,actor.getUUID(),story)&&WitnessAccount.role(data,actor.getUUID(),story)==VignetteRole.ACTOR,"the one who opened it holds an actor's account");
            h.assertTrue(WitnessAccount.role(data,early.getUUID(),story)==VignetteRole.WITNESS&&pages(data,early).contains("town_actor let a breath go beneath the roof hatch"),"a reader there for the essays watched it, in their own words, naming who opened it");
            h.assertTrue(WitnessAccount.role(data,late.getUUID(),story)==VignetteRole.PARTWAY&&pages(data,late).contains("I came to Proofrock after the essays had dried"),"the newcomer's account is a late joiner's");
            h.assertTrue(!WitnessAccount.has(data,away.getUUID(),story)&&!WitnessAccount.has(data,spectator.getUUID(),story),"nobody elsewhere, and no spectator, is credited");
            h.assertTrue(pages(data,actor).contains(story.text),"the actor's account is unchanged");
            // Later, the one who was elsewhere examines what the ending left, as before.
            h.assertTrue(WitnessAccount.aftermathTarget(data,town,b,hatch),"the open roof hatch is still the aftermath for anyone who missed it");
        }).thenSucceed();
    }

    /** 0.4.149: shut in the child's room together, each reader looks and crawls for themselves, and each account says who was there. */
    @GameTest(template="empty",batch="coop_child149",timeoutTicks=700)
    public static void readersShutInTheChildsRoomTogetherCrawlForThemselvesAndEachAccountSaysWhoWasThere(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=LabyrinthPlace.CHILD_ROOM;var story=WitnessAccount.Story.CHILD_ROOM;var b=f.base(place);var door=b.offset(0,1,1);
        var first=f.player("child_first",place);var second=f.player("child_second",place);var spectator=f.player("child_watching",place);spectator.setGameMode(GameType.SPECTATOR);
        var late=new ServerPlayer[1];
        h.runAfterDelay(10,()->{
            h.assertTrue(SharedVignettes.followable(place)&&SharedVignettes.drafted(place)==null,"friends go into the child's room together, and nobody is credited for another's crawl");
            f.source(first,place);first.closeContainer();
            for(var p:List.of(first,second,spectator)){f.at(p,place,p==second?-.5:.5,0,-4.5);f.look(p,door);}
        });
        // The room closes around the two of them, unseen, while they face the door they came in by.
        h.runAfterDelay(25,()->{
            var world=LiteraryVignettes.shared(f.data(),place);
            h.assertTrue(world.getBoolean("ClockStarted0121")&&first.getUUID().equals(world.getUUID("CardBy0149")),"the room began to close when the first reader opened the card");
            for(int i=0;i<ChildRoom.EXITS.size();i++)h.assertTrue(ChildRoom.seal(f.in,b,i),"an exit goes while nobody looks at it: "+i);
            world=LiteraryVignettes.shared(f.data(),place);world.putInt("Exits0474",ChildRoom.ALL);LiteraryVignettes.shared(f.data(),place,world);
            // A third reader comes in after every exit has gone.
            late[0]=f.player("child_late",place);f.at(late[0],place,1.5,0,-4.5);f.look(late[0],door);
        });
        h.runAfterDelay(35,()->{
            h.assertTrue(f.own(first,place).getInt("ExitsAtArrival0474")==0&&f.own(second,place).getInt("ExitsAtArrival0474")==0&&f.own(late[0],place).getInt("ExitsAtArrival0474")==ChildRoom.ALL,"two were there from the start; the third came into a shut room");
            for(var p:List.of(second,late[0])){f.source(p,place);p.closeContainer();}
        });
        // Each looks at every sealed exit for themselves, from where a child would stand.
        double[][] stands={{-6.5,0,-18.5},{6.5,0,-18.5},{-6.5,0,-11.5},{7.5,0,-7.5}};
        for(int i=0;i<ChildRoom.EXITS.size();i++){final int exit=i;h.runAfterDelay(45+i*30,()->{var s=stands[exit];var cells=ChildRoom.EXITS.get(exit);
            for(var p:List.of(first,second,late[0])){f.at(p,place,s[0],s[1],s[2]);f.look(p,b.offset(cells.get(cells.size()-1)));}});}
        // Each crawls in turn while the others wait upstairs.
        int[] start={180,230,280};
        for(int k=0;k<3;k++){final int who=k;
            h.runAfterDelay(start[k]-5,()->{var all=List.of(first,second,late[0]);
                for(var p:all)if(!f.own(p,place).getBoolean("Ready")){f.at(p,place,.5,0,-6.5);f.look(p,door);}
                h.assertTrue(f.own(all.get(who),place).getInt("ExitSeen0474")==ChildRoom.ALL,"each reader has looked at every sealed exit themselves: "+all.get(who).getGameProfile().getName());
                f.at(all.get(who),place,.5,-2,-22.5);});
            h.runAfterDelay(start[k]+7,()->f.at(List.of(first,second,late[0]).get(who),place,6.5,-2,-18.5));
            h.runAfterDelay(start[k]+19,()->f.at(List.of(first,second,late[0]).get(who),place,6.5,-4,-12.5));
            h.runAfterDelay(start[k]+35,()->{var all=List.of(first,second,late[0]);var p=all.get(who);
                h.assertTrue(f.own(p,place).getBoolean("Ready"),"their own crawl readies their own account: "+p.getGameProfile().getName());
                f.read(p,place,LiteraryRooms.ending(place));
                h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),story)&&WitnessAccount.role(f.data(),p.getUUID(),story)==VignetteRole.ACTOR,"each resolves the room as the one who did it");
                for(int j=who+1;j<3;j++)h.assertTrue(!WitnessAccount.has(f.data(),all.get(j).getUUID(),story),"a reader still upstairs is not credited for another's crawl");
                f.at(p,place,6.5,-4,-8.5);});
        }
        h.runAfterDelay(330,()->{var data=f.data();
            h.assertTrue(ChildRoom.account(f.own(first,place)).equals("It began when I opened the bedtime card. The windows went first. Then the doors. child_second and child_late were in the room with me, and none of us saw one go. I crawled beneath the bed and found a strip of floor that still led somewhere. I stood up only after I had left it. Above me, they were still in the room."),
                    "the first opened the card, went under first and left the others above: "+ChildRoom.account(f.own(first,place)));
            h.assertTrue(ChildRoom.account(f.own(second,place)).equals("It began when child_first opened the bedtime card. The windows went first. Then the doors. child_first and child_late were in the room with me, and none of us saw one go. child_first had gone beneath the bed before me. I crawled along the clean line their body had left in the dust, on a strip of floor that still led somewhere. I stood up only after I had left it. Above me, child_late was still in the room."),
                    "the second followed the first down: "+ChildRoom.account(f.own(second,place)));
            var lateWords=ChildRoom.account(f.own(late[0],place));
            h.assertTrue(lateWords.startsWith("When I came in, every way out of the room was already wall.")&&lateWords.contains("child_first")&&lateWords.contains("child_second")&&lateWords.contains("They had gone beneath the bed before me. I crawled along the clean lines their bodies had left")&&!lateWords.contains("Above me"),"the late reader came into a shut room and followed both down: "+lateWords);
            h.assertTrue(pages(data,first).contains("I was in the child's room with child_second and child_late when it closed. I crawled below the bed after the windows and doors had gone."),"the first reader's Witness line names who was shut in with them");
            h.assertTrue(pages(data,second).contains("I was in the child's room with child_first and child_late when it closed. I followed child_first below the bed."),"the second's says whom they followed");
            h.assertTrue(pages(data,late[0]).contains("I came into the child's room after its windows and doors had gone. I followed "),"the late reader's says they came in after");
            h.assertTrue(!WitnessAccount.has(data,spectator.getUUID(),story)&&!f.own(spectator,place).getBoolean("Ready"),"a spectator is in nobody's account and earns nothing");
            for(var p:List.of(first,second,late[0]))h.assertTrue(!ChildRoom.account(f.own(p,place)).contains("child_watching"),"nor is the spectator named");
            // A reader who finished alone before 0.4.149 keeps the account and line they had.
            h.assertTrue(ChildRoom.account(new CompoundTag()).equals("The windows went first. Then the doors. I crawled beneath the bed and found a strip of floor that still led somewhere. I stood up only after I had left it.")&&ChildRoom.witness(new CompoundTag(),story.text).equals(story.text),"older accounts keep their words");
            h.succeed();
        });
    }


    @GameTest(template="empty",batch="coop_private151",timeoutTicks=4000)
    public static void aPrivateSceneIsOneReadersAtATimeAndWaitsForTheNext(GameTestHelper h){
        // 0.4.153: private scenes have copies; with none allowed (sceneCopies 0) they are one reader's at a time, as in 0.4.151.
        SceneInstances.fixtureCap(0);GroupCrossings.forget();
        var f=new LiteraryTests.Fixture(h);active=f;var inside=player(h,f,"private_inside");var next=player(h,f,"private_next");var watcher=player(h,f,"private_watcher");
        var halls=EntrancePlaytestTests.HALLS;
        var junction=f.base(LabyrinthPlace.JUNCTION);f.chunks.hold(f.in,new AABB(junction).inflate(8,4,16));
        for(var hall:halls)hold(f,hall);hold(f,LabyrinthPlace.HARRIGAN);
        var scenes=List.of(LabyrinthPlace.HARRIGAN,LabyrinthPlace.CONFESSION,LabyrinthPlace.HOLY_RABBIT,LabyrinthPlace.WHEEL,LabyrinthPlace.WHALE,LabyrinthPlace.PHONE_CANOE,LabyrinthPlace.SECOND_WAITRESS,LabyrinthPlace.MISSING_SLEEP);
        boolean[] ticking={false};LabyrinthData.Door[] west={null};LabyrinthPlace[] round={null};
        h.onEachTick(()->{if(ticking[0])HouseTransitionEvents.onPlayerTick(new PlayerTickEvent.Post(next));});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the junction, its halls and Harrigan's study are resident"))
            .thenExecute(()->{
                for(var v:scenes)h.assertTrue(SharedVignettes.privateScene(v)&&!SharedVignettes.followable(v),"friends do not follow each other into "+v.id());
                h.assertTrue(SharedVignettes.followable(LabyrinthPlace.LAKE_HOUSE)&&SharedVignettes.followable(LabyrinthPlace.GHOSTS_SET),"the lake house and the film set stay shared");
                LabyrinthBuilder.buildJunction(f.in,junction);LabyrinthBuilder.registerDoors(f.data(),LabyrinthPlace.JUNCTION,junction);f.built.add(LabyrinthPlace.JUNCTION);
                for(var hall:halls)EntrancePlaytestTests.buildHall(f,hall);
                var study=f.base(LabyrinthPlace.HARRIGAN);HarriganVignette.build(f.in.getServer(),f.in,study);LabyrinthBuilder.registerDoors(f.data(),LabyrinthPlace.HARRIGAN,study);f.built.add(LabyrinthPlace.HARRIGAN); // or its Harrigan sits there for the next case
                at(inside,f.in,study.offset(0,0,-10));at(watcher,f.in,study.offset(2,0,-10));watcher.setGameMode(GameType.SPECTATOR);
                h.assertTrue(SharedVignettes.occupant(f.in.getServer(),LabyrinthPlace.HARRIGAN,next.getUUID())==inside,"a reader in Harrigan's study has it");
                h.assertTrue(SharedVignettes.occupant(f.in.getServer(),LabyrinthPlace.HARRIGAN,inside.getUUID())==null,"a spectator watching does not take it from them");
                h.assertTrue(SharedVignettes.occupant(f.in.getServer(),LabyrinthPlace.HILL_NURSERY,next.getUUID())==null,"a shared scene is nobody's alone");
                west[0]=f.data().door(LabyrinthPlace.JUNCTION.id()+"/west");f.data().deal(next.getUUID(),west[0],LabyrinthPlace.HARRIGAN.id(),false);
                at(next,f.in,west[0].lower.relative(west[0].facing));ticking[0]=true;click(next,west[0].lower);
            })
            .thenWaitUntil(()->h.assertTrue(!LabyrinthDoors.isBusy(next)&&halls.contains(where(f,next)),"the next reader's door into the study opens onto an ordinary hall while someone else is in it (busy "+LabyrinthDoors.isBusy(next)+", at "+where(f,next)+", dealt "+java.util.Optional.ofNullable(f.data().deal(next.getUUID(),west[0])).map(LabyrinthData.Deal::place).orElse("nothing")+")"))
            .thenExecute(()->{
                var deal=f.data().deal(next.getUUID(),west[0]);
                h.assertTrue(deal!=null&&halls.contains(LabyrinthPlace.byId(deal.place())),"the door is re-dealt for them to the hall they reached");
                h.assertTrue(!f.data().visited(next.getUUID()).contains(LabyrinthPlace.HARRIGAN.id())&&WitnessAccount.Story.of(LabyrinthPlace.HARRIGAN.id())!=null&&!WitnessAccount.begun(f.data(),next.getUUID(),WitnessAccount.Story.of(LabyrinthPlace.HARRIGAN.id())),"the study waits for them: they have not been in it");
                h.assertTrue(where(f,inside)==LabyrinthPlace.HARRIGAN&&inside.isAlive()&&inside.getHealth()==20,"the reader inside is left alone");
                away(f,inside);h.assertTrue(SharedVignettes.occupant(f.in.getServer(),LabyrinthPlace.HARRIGAN,next.getUUID())==null,"once they leave, the study is free");
                round[0]=where(f,next);EntrancePlaytestTests.open(f,next,round[0]);
            }).thenIdle(2).thenExecute(()->EntrancePlaytestTests.out(f,next,round[0]))
            // 0.4.826: "It will wait for you." The hall had taken the study's place behind the door for good.
            .thenWaitUntil(()->h.assertTrue(!LabyrinthDoors.isBusy(next)&&where(f,next)==LabyrinthPlace.JUNCTION,"the next reader comes back to the junction"))
            .thenExecute(()->{
                var deal=f.data().deal(next.getUUID(),west[0]);h.assertTrue(deal!=null&&deal.place().equals(LabyrinthPlace.HARRIGAN.id()),"the study is behind the door again: "+deal);
                at(next,f.in,west[0].lower.relative(west[0].facing));click(next,west[0].lower);
            })
            .thenWaitUntil(()->h.assertTrue(!LabyrinthDoors.isBusy(next)&&where(f,next)==LabyrinthPlace.HARRIGAN,"and lets them in: "+where(f,next))).thenSucceed();
    }

    @GameTest(template="empty",batch="coop_copies153",timeoutTicks=6000)
    public static void aPrivateSceneTakenByAnotherOpensACopyThatItsReaderKeeps(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var first=player(h,f,"copy_first");var second=player(h,f,"copy_second");var watcher=player(h,f,"copy_watcher");
        var scene=LabyrinthPlace.CONFESSION;var server=f.in.getServer();
        var halls=EntrancePlaytestTests.HALLS;
        var junction=f.base(LabyrinthPlace.JUNCTION);f.chunks.hold(f.in,new AABB(junction).inflate(8,4,16));
        for(var hall:halls)hold(f,hall);hold(f,scene);
        var readers=new ArrayList<>(List.of(first,second));boolean[] ticking={false};LabyrinthData.Door[] west={null};ServerPlayer[] third={null};
        h.onEachTick(()->{if(ticking[0])for(var p:readers)HouseTransitionEvents.onPlayerTick(new PlayerTickEvent.Post(p));});
        java.util.function.Consumer<ServerPlayer> knock=p->{var front=west[0].lower.relative(west[0].facing);f.data().deal(p.getUUID(),west[0],scene.id(),false);VignetteGate.redealt(f.data(),p.getUUID(),west[0]);at(p,f.in,front);click(p,west[0].lower);};
        java.util.function.ToIntFunction<ServerPlayer> copy=p->SceneInstances.at(server,scene,p.level().dimension(),p.position());
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the junction, its halls and the confession room are resident"))
            .thenExecute(()->{
                LabyrinthBuilder.buildJunction(f.in,junction);LabyrinthBuilder.registerDoors(f.data(),LabyrinthPlace.JUNCTION,junction);f.built.add(LabyrinthPlace.JUNCTION);
                for(var hall:halls)EntrancePlaytestTests.buildHall(f,hall);
                f.build(scene);at(watcher,f.in,f.base(scene).offset(2,0,-10));watcher.setGameMode(GameType.SPECTATOR);
                h.assertTrue(SceneInstances.copyable(scene)&&SceneInstances.cap()==8,"the confession has copies, eight at most by default");
                west[0]=f.data().door(LabyrinthPlace.JUNCTION.id()+"/west");ticking[0]=true;knock.accept(first);
            })
            .thenWaitUntil(()->h.assertTrue(!LabyrinthDoors.isBusy(first)&&copy.applyAsInt(first)==0,"the first reader comes into the original, though a spectator stands in it"))
            .thenExecute(()->{
                h.assertTrue(SceneInstances.kept(f.data(),first.getUUID(),scene)==0,"they keep the original");
                h.assertTrue(SceneInstances.copies(f.data(),scene)==1,"with another reader in the House, the next copy is made ready ahead");
                knock.accept(second);
            })
            .thenExecute(()->h.assertTrue(where(f,second)==LabyrinthPlace.JUNCTION&&SceneInstances.kept(f.data(),second.getUUID(),scene)<0,"while the copy is still being built, the second reader's door stays shut"))
            .thenWaitUntil(()->h.assertTrue(SceneInstances.built(f.data(),scene,1)&&!SceneInstances.building(),"the copy stands ready"))
            .thenExecute(()->knock.accept(second))
            .thenWaitUntil(()->h.assertTrue(!LabyrinthDoors.isBusy(second)&&copy.applyAsInt(second)==1,"the second reader comes into a copy of their own"))
            .thenExecute(()->{
                var original=f.base(scene);var mine=SceneInstances.base(server,scene,1);
                h.assertTrue(mine.getX()<=original.getX()-SceneInstances.WEST&&mine.getY()==original.getY()&&mine.getZ()==original.getZ(),"the copy stands a million blocks west of the original");
                h.assertTrue(where(f,second)==scene&&LiteraryVignettes.current(second)==scene,"the House knows the copy for the scene it is");
                h.assertTrue(mine.equals(LiteraryVignettes.base(second,scene))&&original.equals(LiteraryVignettes.base(first,scene)),"each reader's scene is where they are");
                h.assertTrue(SceneInstances.kept(f.data(),second.getUUID(),scene)==1,"they keep their copy");
                var onward=f.data().door(SceneInstances.doorId(scene,1,OnwardDoors.name(scene)));
                h.assertTrue(f.data().door(SceneInstances.doorId(scene,1,"entry"))!=null&&onward!=null&&OnwardDoors.placeOf(onward)==scene&&!onward.lower.equals(f.data().door(OnwardDoors.id(scene)).lower),"the copy has its own entry and its own way on");
                h.assertTrue(f.in.getBlockState(original.offset(0,0,1)).getBlock()==f.in.getBlockState(mine.offset(0,0,1)).getBlock()&&f.in.getBlockState(onward.lower).getBlock() instanceof net.minecraft.world.level.block.DoorBlock,"it is built like the original, doors and all");
            })
            .thenIdle(20)
            .thenExecute(()->{
                h.assertTrue(second.serverLevel()==f.in&&copy.applyAsInt(second)==1,"a reader in a copy is inside the House, not thrown out through a wall");
                // From inside, the entry only opens; walking back out through it is what takes a reader back.
                var entry=f.data().door(SceneInstances.doorId(scene,1,"entry"));at(second,f.in,entry.lower.relative(entry.facing.getOpposite(),2));click(second,entry.lower);
            })
            .thenIdle(2)
            .thenExecute(()->{var entry=f.data().door(SceneInstances.doorId(scene,1,"entry"));h.assertTrue(f.in.getBlockState(entry.lower).getValue(net.minecraft.world.level.block.DoorBlock.OPEN),"the copy's entry opens from inside");at(second,f.in,entry.lower.relative(entry.facing,2));})
            .thenWaitUntil(()->h.assertTrue(!LabyrinthDoors.isBusy(second)&&where(f,second)==LabyrinthPlace.JUNCTION,"the copy's own entry takes them back to the hall they came from"))
            .thenExecute(()->{away(f,first);knock.accept(second);})
            .thenWaitUntil(()->h.assertTrue(!LabyrinthDoors.isBusy(second)&&copy.applyAsInt(second)==1,"they come back to the copy they keep, though the original stands empty"))
            .thenExecute(()->{
                // Once the first reader has finished the story, the original is anyone's.
                away(f,second);WitnessAccount.resolve(f.data(),first.getUUID(),WitnessAccount.Story.of(scene.id()),"confessed");
                third[0]=player(h,f,"copy_third");readers.add(third[0]);knock.accept(third[0]);
            })
            .thenWaitUntil(()->h.assertTrue(!LabyrinthDoors.isBusy(third[0])&&copy.applyAsInt(third[0])==0,"a new reader takes the original its finished reader no longer keeps"))
            .thenExecute(()->{
                h.assertTrue(SceneInstances.kept(f.data(),third[0].getUUID(),scene)==0&&SceneInstances.kept(f.data(),watcher.getUUID(),scene)<0,"the new reader keeps it; the spectator keeps nothing");
                for(var p:readers)h.assertTrue(p.isAlive()&&p.getHealth()==20,"nobody is hurt");
            }).thenSucceed();
    }

    @GameTest(template="empty",batch="coop_copies154",timeoutTicks=6000)
    public static void theWhaleInstituteAndThePhoneCanoeHaveCopiesOfTheirOwn(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var server=f.in.getServer();
        var writer=player(h,f,"copy_writer");var nextWriter=player(h,f,"copy_next_writer");var filmer=player(h,f,"copy_filmer");var nextFilmer=player(h,f,"copy_next_filmer");
        var whale=LabyrinthPlace.WHALE;var lake=LabyrinthPlace.PHONE_CANOE;hold(f,whale);hold(f,lake);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the institute and the lake are resident"))
            .thenExecute(()->{
                NovelRooms.build(server,f.level(whale),f.base(whale),whale);LabyrinthBuilder.registerDoors(f.data(),whale,f.base(whale));f.built.add(whale);
                PhoneCanoe.build(server,f.level(lake),f.base(lake));LabyrinthBuilder.registerDoors(f.data(),lake,f.base(lake));f.built.add(lake);
                h.assertTrue(SceneInstances.copyable(whale)&&SceneInstances.copyable(lake),"both scenes have copies now");
                at(writer,f.level(whale),f.base(whale).offset(0,0,-6));at(filmer,f.level(lake),f.base(lake).offset(0,0,-5));
                var w=SceneInstances.enter(nextWriter,whale);var c=SceneInstances.enter(nextFilmer,lake);
                h.assertTrue(w.door()==null&&w.waiting()&&c.door()==null&&c.waiting(),"with each original taken, a copy of each is made ready");
            })
            .thenWaitUntil(()->h.assertTrue(SceneInstances.built(f.data(),whale,1)&&SceneInstances.built(f.data(),lake,1),"a copy of each stands ready"))
            .thenExecute(()->{
                var w=SceneInstances.enter(nextWriter,whale);var institute=SceneInstances.base(server,whale,1);
                h.assertTrue(w.door()!=null&&w.copy()==1&&w.door().id.equals(SceneInstances.doorId(whale,1,"entry")),"the next writer's door opens onto their copy of the institute");
                at(nextWriter,f.level(whale),institute.offset(0,0,-6));
                h.assertTrue(NovelVignettes.current(nextWriter)==whale&&institute.equals(NovelVignettes.base(nextWriter,whale))&&f.base(whale).equals(NovelVignettes.base(writer,whale)),"each writer's institute is where they are");
                NovelVignettes.onArrive(nextWriter,whale);
                h.assertTrue(f.level(whale).getBlockState(institute.offset(0,0,1)).getBlock()==f.level(whale).getBlockState(f.base(whale).offset(0,0,1)).getBlock(),"the copy is built like the original");
                var c=SceneInstances.enter(nextFilmer,lake);var shore=SceneInstances.base(server,lake,1);
                h.assertTrue(c.door()!=null&&c.copy()==1,"the next filmer's door opens onto their copy of the lake");
                at(nextFilmer,f.level(lake),shore.offset(0,0,-5));
                h.assertTrue(PhoneCanoe.inside(nextFilmer)&&shore.equals(PhoneCanoe.base(nextFilmer))&&PhoneCanoe.inside(filmer)&&f.base(lake).equals(PhoneCanoe.base(filmer)),"each filmer's lake is where they are");
                h.assertTrue(SceneInstances.copyAt(server,lake,shore)==1&&SceneInstances.copyAt(server,lake,f.base(lake))==0,"a copy is known by where it stands");
            })
            // Each canoe is staged once its entity section is loaded (LakeOriginals.ensure answers null until then), so wait for both.
            .thenWaitUntil(()->{var theirs=PhoneCanoe.stage(f.level(lake),SceneInstances.base(server,lake,1));var original=PhoneCanoe.stage(f.level(lake),f.base(lake));
                h.assertTrue(theirs!=null&&original!=null,"each lake's canoe is staged: the copy's "+theirs+", the original's "+original);})
            .thenExecute(()->{
                var shore=SceneInstances.base(server,lake,1);
                var theirs=PhoneCanoe.stage(f.level(lake),shore);var original=PhoneCanoe.stage(f.level(lake),f.base(lake));
                h.assertTrue(theirs!=null&&original!=null&&!theirs.getUUID().equals(original.getUUID())&&IndianLakeRooms.bounds(shore,lake).contains(theirs.position()),"each lake has its own canoe");
                h.assertTrue(PhoneCanoe.stage(f.level(lake),shore)==theirs,"and a copy's canoe is the same canoe the next time it is looked for");
            }).thenSucceed();
    }

    @GameTest(template="empty",batch="coop_copies155",timeoutTicks=6000)
    public static void harrigansRoomKeepsItsOwnStoryInEachCopy(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var server=f.in.getServer();var place=LabyrinthPlace.HARRIGAN;
        var first=player(h,f,"harrigan_first");var second=player(h,f,"harrigan_second");var third=player(h,f,"harrigan_third");hold(f,place);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"his study is resident"))
            .thenExecute(()->{
                HarriganVignette.build(server,f.in,f.base(place));LabyrinthBuilder.registerDoors(f.data(),place,f.base(place));OnwardDoors.install(f.in,f.base(place),place);f.built.add(place);
                at(first,f.in,f.base(place).offset(0,0,-4));h.assertTrue(SceneInstances.enter(first,place).copy()==0,"the first reader takes his study");
                HarriganVignette.onArrive(first,place);h.assertTrue(f.data().state(HarriganVignette.ID).getInt("Visit")==1,"their first visit is the world's, as before");
                var waiting=SceneInstances.enter(second,place);h.assertTrue(waiting.door()==null&&waiting.waiting(),"a second reader waits for a copy");
            })
            .thenWaitUntil(()->h.assertTrue(SceneInstances.built(f.data(),place,1),"a copy of his study stands ready"))
            // A reader arriving keeps the copy loaded; these fixture readers do not load chunks themselves.
            .thenExecute(()->f.chunks.hold(f.in,IndianLakeRooms.bounds(SceneInstances.base(server,place,1),place)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the copy is resident"))
            .thenExecute(()->{
                var chosen=SceneInstances.enter(second,place);var room=SceneInstances.base(server,place,1);
                h.assertTrue(chosen.door()!=null&&chosen.copy()==1,"the second reader's door opens onto the copy");
                at(second,f.in,room.offset(0,0,-4));HarriganVignette.onArrive(second,place);
                var copy=f.data().state(HarriganVignette.ID+"@1");
                h.assertTrue(copy.getInt("Visit")==1&&copy.hasUUID("Harrigan0505"),"the copy has its own first visit and its own Mr. Harrigan");
                h.assertTrue(!copy.getUUID("Harrigan0505").equals(f.data().state(HarriganVignette.ID).getUUID("Harrigan0505")),"he is not the original's body");
                var him=HarriganVignette.harrigan(f.in,room,-1);h.assertTrue(him!=null&&room.distSqr(him.blockPosition())<400,"and he sits in the copy");
                // 0.4.826: a copy is built from a plan, and his study's things were set down before it ran: it had no book to read to him from.
                h.assertTrue(f.in.getBlockEntity(room.offset(HarriganVignette.LECTERN)) instanceof net.minecraft.world.level.block.entity.LecternBlockEntity stand&&stand.hasBook(),"the book lies on the lectern in the copy too");
                for(var thing:List.of(HarriganVignette.CHAIR,HarriganVignette.READER_CHAIR,HarriganVignette.SIDE_TABLE))h.assertTrue(!f.in.getBlockState(room.offset(thing)).isAir(),"what stood at "+thing.toShortString()+" stands in the copy too");
                h.assertTrue(f.in.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class,new AABB(room.offset(HarriganVignette.SIDE_TABLE)).inflate(2)).stream().filter(e->!e.getItem().isEmpty()&&e.survives()).count()==2,"both phones lie on its table");
                // The first reader's story goes on in the original; the copy's is untouched.
                var world=f.data().state(HarriganVignette.ID);world.putBoolean("BeatDone",true);f.data().setState(HarriganVignette.ID,world);
                HarriganVignette.onArrive(first,place);
                h.assertTrue(f.data().state(HarriganVignette.ID).getInt("Visit")==2&&f.data().state(HarriganVignette.ID+"@1").getInt("Visit")==1,"each room counts its own visits");
                // 0.4.826: the copy turns into the funeral home on its third visit. Its way on is its own; the original's stays where it was.
                var third1=f.data().state(HarriganVignette.ID+"@1");third1.putInt("Visit",3);f.data().setState(HarriganVignette.ID+"@1",third1);HarriganVignette.onArrive(second,place);
                h.assertTrue(f.data().state(HarriganVignette.ID+"@1").getBoolean("FuneralHome0505"),"the copy is the funeral home");
                for(var stands:List.of(f.base(place),room)){var on=f.data().doorAt(HouseDimensions.INTERIOR,OnwardDoors.lower(stands,place));
                    h.assertTrue(on!=null&&on.id.equals(SceneInstances.doorId(place,stands==room?1:0,OnwardDoors.name(place))),"each room keeps its own way on: "+(on==null?"none":on.id));}
                // The first reader's story ends: the original keeps it, and a new reader is never given that room.
                f.data().setCompleted(HarriganVignette.ID,true);WitnessAccount.resolve(f.data(),first.getUUID(),WitnessAccount.Story.HARRIGAN,"buried_phone");
                var third0=SceneInstances.enter(third,place);h.assertTrue(third0.copy()!=0,"a finished original stays the world's story: a new reader is given a copy instead");
                // The second reader finishes; the next reader to take their copy starts its story again.
                var mine=f.data().state(HarriganVignette.ID+"@1");mine.putInt("Visit",3);mine.putBoolean("TicketVisible",true);mine.putBoolean("PropTaken0490_harrigan_phone",true);f.data().setState(HarriganVignette.ID+"@1",mine);
                // Their part is over; they look on as a spectator, who holds no room.
                WitnessAccount.resolve(f.data(),second.getUUID(),WitnessAccount.Story.HARRIGAN,"kept_phone");second.setGameMode(GameType.SPECTATOR);
                SceneInstances.fixtureCap(1);
            })
            .thenExecute(()->{
                var reuse=SceneInstances.enter(third,place);
                h.assertTrue(reuse.copy()==1&&reuse.door()!=null,"the copy whose reader has finished is the new reader's: "+reuse);
                var fresh=f.data().state(HarriganVignette.ID+"@1");
                h.assertTrue(fresh.getInt("Visit")==0&&!fresh.getBoolean("TicketVisible")&&!fresh.getBoolean("PropTaken0490_harrigan_phone")&&fresh.hasUUID("Harrigan0505"),"its story starts again, with the same Mr. Harrigan");
                h.assertTrue(f.data().isCompleted(HarriganVignette.ID)&&f.data().state(HarriganVignette.ID).getInt("Visit")==2,"the original's story is untouched by the copy's");
                SceneInstances.fixtureCap(null);
            }).thenSucceed();
    }

    /** 0.4.158: the clapping game is private, with a copy for a reader who finds it taken, and every reader can win it once. */
    @GameTest(template="empty",batch="coop_clap158",timeoutTicks=24000)
    public static void theClappingGameIsPrivateAndEachReaderPlaysItInARoomOfTheirOwn(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var server=f.in.getServer();var place=LabyrinthPlace.HIDE_AND_CLAP;String copied=HideAndClap.ID+"@1";
        var first=player(h,f,"clap_first");var second=player(h,f,"clap_second");var third=player(h,f,"clap_third");hold(f,place);
        java.util.function.Function<BlockPos,net.minecraft.world.entity.decoration.ItemFrame> frame=at->f.in.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class,new AABB(at).inflate(.6)).stream().filter(e->e.getPos().equals(at)).findFirst().orElse(null);
        java.util.function.Predicate<BlockPos> clothOnWall=room->{var hung=frame.apply(room.offset(HideAndClap.BLINDFOLD_FRAME));return hung!=null&&hung.getItem().is(LabyrinthRegistry.BLINDFOLD.get());};
        java.util.function.Consumer<ServerPlayer> rest=p->{p.setNoGravity(true);p.setDeltaMovement(Vec3.ZERO);};
        // The second reader follows the claps in their own room, as the original's success case does.
        h.onEachTick(()->{var round=f.data().state(copied).getCompound("Session");if(!round.getString("Stage").equals("CLAPPING"))return;
            var spots=round.getLongArray("Spots");int index=round.getInt("Index");if(index>=spots.length)return;
            var at=Vec3.atBottomCenterOf(BlockPos.of(spots[index]));var middle=Vec3.atBottomCenterOf(SceneInstances.base(server,place,1).offset(0,0,-7));
            float yaw=(float)Math.toDegrees(Math.atan2(-(at.x-middle.x),at.z-middle.z));second.teleportTo(f.in,at.x,at.y,at.z,yaw,0);});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the child's bedroom is resident"))
            .thenExecute(()->{
                HideAndClap.clearAll();HideAndClap.build(server,f.in,f.base(place));LabyrinthBuilder.registerDoors(f.data(),place,f.base(place));f.built.add(place);
                h.assertTrue(SceneInstances.copyable(place)&&SharedVignettes.privateScene(place)&&!SharedVignettes.followable(place),"the clapping game is a private scene with copies: a group is never led into it");
                at(first,f.in,f.base(place).offset(0,0,-4));rest.accept(first);
                h.assertTrue(SceneInstances.enter(first,place).copy()==0&&HideAndClap.enter(first),"the first reader takes the original room and reserves its game");
                var waiting=SceneInstances.enter(second,place);h.assertTrue(waiting.door()==null&&waiting.waiting(),"a second reader waits while a room of their own is made ready");
            })
            .thenWaitUntil(()->h.assertTrue(SceneInstances.built(f.data(),place,1),"a copy of the room stands ready"))
            .thenExecute(()->f.chunks.hold(f.in,IndianLakeRooms.bounds(SceneInstances.base(server,place,1),place)))
            // Run 1558: the copy's blindfold was hung into a chunk that was not in yet, and was neither on the wall nor owed to it.
            // Run 1586: hung while the builder held the wall's chunk, then saved with it when the chunk was let go; held again, its
            // entities were still coming in from disk (behind some 800 chunk saves) when the case ran out of ticks. So the wall is
            // judged once its entities are in, and the case has the ticks a load can take on a server that runs them fast.
            .thenWaitUntil(()->{var room=SceneInstances.base(server,place,1);var wall=room.offset(HideAndClap.BLINDFOLD_FRAME);
                h.assertTrue(f.in.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(wall)),"the copy's wall is coming in: "+(HideAndClap.framesOwed(1)?"its frames owed":"its frames hung before"));
                h.assertTrue(clothOnWall.test(room)||HideAndClap.framesOwed(1),"the copy's blindfold is on its wall or still owed to it, never neither");
                h.assertTrue(f.chunks.ready()&&clothOnWall.test(room),"the copy is resident, with its own blindfold on the wall");})
            // Run 1600: neither on the wall nor owed. The bed post under the blindfold was a fence, the builder had joined it to the wall
            // (0.4.220), and the joined arm's collision reached the frame: the frame dropped off a hundred ticks after the copy's
            // entities began to tick. This case had only ever passed by looking sooner than that. The post joins nothing now; both
            // frames are asked what vanilla asks them, and are still up after it has asked.
            .thenExecute(()->{var room=SceneInstances.base(server,place,1);
                h.assertTrue(f.in.getBlockState(room.offset(HideAndClap.BED_POST)).is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.BED_POST.get()),"the copy's bed has its post, which joins nothing: "+f.in.getBlockState(room.offset(HideAndClap.BED_POST)));
                for(var rel:new BlockPos[]{HideAndClap.NOTE_FRAME,HideAndClap.BLINDFOLD_FRAME}){var hung=frame.apply(room.offset(rel));
                    h.assertTrue(hung!=null&&hung.survives(),"nothing in the dressed copy knocks the frame at "+rel.toShortString()+" off its wall: "+(hung==null?"no frame":"collides "+!f.in.noCollision(hung)+", behind it "+f.in.getBlockState(hung.getPos().relative(hung.getDirection().getOpposite()))));}})
            .thenWaitUntil(()->h.assertTrue(f.chunks.entityTicking(f.in,SceneInstances.base(server,place,1).offset(HideAndClap.BLINDFOLD_FRAME)),"the copy's wall ticks its frames"))
            .thenIdle(130)
            .thenExecute(()->{var room=SceneInstances.base(server,place,1);
                h.assertTrue(clothOnWall.test(room)&&frame.apply(room.offset(HideAndClap.NOTE_FRAME))!=null,"the note and the blindfold are still on the copy's wall after the frames have looked about them");
                h.assertTrue(f.in.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(room.offset(HideAndClap.BLINDFOLD_FRAME)).inflate(4),e->e.getItem().is(LabyrinthRegistry.BLINDFOLD.get())||e.getItem().is(net.minecraft.world.item.Items.ITEM_FRAME)).isEmpty(),"and nothing of them lies on the floor");})
            .thenExecute(()->{
                var chosen=SceneInstances.enter(second,place);var room=SceneInstances.base(server,place,1);
                h.assertTrue(chosen.door()!=null&&chosen.copy()==1,"the second reader's door opens onto the copy");
                at(second,f.in,room.offset(0,0,-4));rest.accept(second);
                h.assertTrue(HideAndClap.canEnter(second)&&HideAndClap.enter(second),"the copy's game is the second reader's, though the original's is reserved");
                h.assertTrue(f.data().state(HideAndClap.ID).getCompound("Session").getUUID("Player").equals(first.getUUID())
                        &&f.data().state(copied).getCompound("Session").getUUID("Player").equals(second.getUUID()),"each room keeps its own round");
                second.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new net.minecraft.world.item.ItemStack(LabyrinthRegistry.BLINDFOLD.get()));
            })
            .thenWaitUntil(()->h.assertTrue(HideAndClap.isLocked(second)&&!HideAndClap.isLocked(first),"the blindfold binds the second reader's round alone"))
            .thenWaitUntil(()->h.assertTrue(f.data().state(copied).contains("Wardrobe"),"the copy's own claps lead to its own wardrobe"))
            .thenExecute(()->{
                var room=SceneInstances.base(server,place,1);var wardrobe=room.offset(BlockPos.of(f.data().state(copied).getLong("Wardrobe")));
                var click=new BlockHitResult(wardrobe.getCenter(),Direction.SOUTH,wardrobe,false);
                HideAndClap.onRightClickBlock(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock(second,InteractionHand.MAIN_HAND,wardrobe,click));
                h.assertTrue(f.data().state(copied).getBoolean("Completed")&&!f.data().isCompleted(HideAndClap.ID),"winning in the copy finishes that room's game, not the world's");
                h.assertTrue(WitnessAccount.has(f.data(),second.getUUID(),WitnessAccount.Story.CLAP)&&!WitnessAccount.has(f.data(),first.getUUID(),WitnessAccount.Story.CLAP)&&!HideAndClap.isLocked(second),"the winner keeps the story and is let go");
                h.assertTrue(f.data().state(HideAndClap.ID).getCompound("Session").getUUID("Player").equals(first.getUUID()),"the first reader's round in the original is untouched");
                h.assertTrue(LabyrinthDealer.finishedFor(f.data(),second.getUUID(),place)&&LabyrinthDealer.vignettesAvailable(f.data(),first.getUUID()).contains(place)
                        &&LabyrinthDealer.vignettesAvailable(f.data(),third.getUUID()).contains(place),"the winner's door is a passage now; the others are still dealt the game");
                // The winner looks on as a spectator, who holds no room; no further copy may be built.
                second.setGameMode(GameType.SPECTATOR);SceneInstances.fixtureCap(1);
                var reuse=SceneInstances.enter(third,place);
                h.assertTrue(reuse.copy()==1&&reuse.door()!=null,"a copy whose reader has won is the next reader's: "+reuse);
                var fresh=f.data().state(copied);
                h.assertTrue(!fresh.getBoolean("Completed")&&!fresh.getBoolean("Opened")&&!fresh.contains("Session")&&fresh.contains("Clear"),"its round starts again, and its wardrobe is due to come out");
            })
            .thenWaitUntil(()->{var room=SceneInstances.base(server,place,1);
                h.assertTrue(!f.data().state(copied).contains("Clear")&&clothOnWall.test(room),"the room is put back as new: the wardrobe is gone and the blindfold is back on the wall");})
            .thenExecute(()->{
                var room=SceneInstances.base(server,place,1);at(third,f.in,room.offset(0,0,-4));rest.accept(third);
                h.assertTrue(HideAndClap.enter(third)&&f.data().state(copied).getCompound("Session").getUUID("Player").equals(third.getUUID()),"the next reader plays the copy's game from the start");
                h.assertTrue(!f.data().isCompleted(HideAndClap.ID)&&f.data().state(HideAndClap.ID).getCompound("Session").getUUID("Player").equals(first.getUUID()),"and the original's round is still the first reader's");
                SceneInstances.fixtureCap(null);
            }).thenSucceed();
    }

    /** 0.4.162: in a scene everyone comes through for themselves, nobody is credited for another's act, and each account says who went ahead and who was still in it. */
    @GameTest(template="empty",batch="coop_together162",timeoutTicks=2400)
    public static void inASceneEveryoneComesThroughForThemselvesEachAccountSaysWhoWentAheadAndWhoWasStillInIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=LabyrinthPlace.MINIATURES;var story=WitnessAccount.Story.MINIATURES;hold(f,place);hold(f,LabyrinthPlace.STRAIGHT_HALL);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the little rooms are resident")).thenExecute(()->{
            var data=f.data();
            var first=f.player("minis_first",place);var second=f.player("minis_second",place);var third=f.player("minis_third",place);var spectator=f.player("minis_watching",place);spectator.setGameMode(GameType.SPECTATOR);
            for(var p:List.of(first,second,third,spectator))VignetteThreads.arrived(p,place);
            h.assertTrue(SharedVignettes.together(place)!=null&&SharedVignettes.drafted(place)==null,"each reader comes through the little rooms for themselves");
            WitnessAccount.resolve(first,story,"examined_the_latest_rooms");
            h.assertTrue(!WitnessAccount.has(data,second.getUUID(),story)&&!WitnessAccount.has(data,third.getUUID(),story)&&!WitnessAccount.has(data,spectator.getUUID(),story),"nobody is credited for another reader's own act");
            h.assertTrue(pages(data,first).contains(story.text+" minis_second and minis_third were still bent over the tables when I left."),"the first through says who was still in it: "+pages(data,first));
            WitnessAccount.resolve(second,story,"examined_the_latest_rooms");
            h.assertTrue(pages(data,second).contains(story.text+" minis_first had seen the little rooms before me. minis_third was still bent over the tables when I left."),"the second says who went ahead and who was still in it: "+pages(data,second));
            WitnessAccount.resolve(third,story,"examined_the_latest_rooms");
            h.assertTrue(pages(data,third).contains(story.text+" minis_first and minis_second had seen the little rooms before me."),"the last says who went ahead: "+pages(data,third));
            h.assertTrue(List.of(first,second,third).stream().noneMatch(p->pages(data,p).contains("minis_watching")),"a spectator is in nobody's account");
            // A reader alone keeps the account the scene always gave.
            for(var p:List.of(first,second,third,spectator))away(f,p);
            var alone=f.player("minis_alone",place);VignetteThreads.arrived(alone,place);WitnessAccount.resolve(alone,story,"examined_the_latest_rooms");
            h.assertTrue(pages(data,alone).contains(story.text+"\n")||pages(data,alone).endsWith(story.text),"a reader alone keeps the account the scene always gave");
            h.assertTrue(!pages(data,alone).contains("before me")&&!pages(data,alone).contains("still bent over"),"and is told of nobody");
            f.reload();h.assertTrue(pages(f.data(),second).contains("minis_first had seen the little rooms before me."),"the party is kept through a reload");
        }).thenSucceed();
    }

    /** 0.4.162: when one reader chooses the vault's lid, the others there watched it, a newcomer joined partway, and one away comes back to its end. */
    @GameTest(template="empty",batch="coop_vault162",timeoutTicks=2400)
    public static void whenOneReaderChoosesTheVaultsLidTheOthersThereWatchedItInTheirOwnWords(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=LabyrinthPlace.USHER;var story=WitnessAccount.Story.USHER;hold(f,place);hold(f,LabyrinthPlace.STRAIGHT_HALL);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the vault is resident")).thenExecute(()->{
            var data=f.data();
            var actor=f.player("vault_actor",place);var witness=f.player("vault_witness",place);var absent=f.player("vault_absent",place);
            for(var p:List.of(actor,witness,absent))VignetteThreads.arrived(p,place);
            for(var p:List.of(actor,witness,absent))away(f,p);
            // A later visit: two come back, and a reader new to the vault comes in with them.
            f.arrive(actor,place);VignetteThreads.arrived(actor,place);var late=f.player("vault_late",place);VignetteThreads.arrived(late,place);f.arrive(witness,place);VignetteThreads.arrived(witness,place);
            h.assertTrue(SharedVignettes.drafted(place)!=null&&SharedVignettes.together(place)==null,"the vault's lid is one choice, watched by everyone there");
            WitnessAccount.resolve(actor,story,"returned_to_the_closed_lid");
            h.assertTrue(WitnessAccount.role(data,actor.getUUID(),story)==VignetteRole.ACTOR&&pages(data,actor).contains(story.text),"the one who chose holds an actor's account, unchanged");
            h.assertTrue(WitnessAccount.role(data,witness.getUUID(),story)==VignetteRole.WITNESS&&pages(data,witness).contains("I was in the vault when vault_actor chose the lid. I never put my own hand on it."),"a reader there throughout watched it, in their own words");
            h.assertTrue(WitnessAccount.role(data,late.getUUID(),story)==VignetteRole.PARTWAY&&pages(data,late).contains("I came to the vault after the lid had been chosen; vault_actor had chosen it."),"the newcomer's account is a late joiner's");
            h.assertTrue(!WitnessAccount.has(data,absent.getUUID(),story)&&!pages(data,witness).contains(story.text),"nobody away is credited, and the witness does not read the actor's account");
            f.arrive(absent,place);VignetteThreads.arrived(absent,place);
            h.assertTrue(WitnessAccount.role(data,absent.getUUID(),story)==VignetteRole.AFTERMATH&&pages(data,absent).contains("I had been to the vault before the lid was chosen. When I came back the sound had followed the stone, as vault_actor had seen it do."),"the reader away comes back to its end");
        }).thenSucceed();
    }

    /** 0.4.162: every shared story is written for being there with others, and every line names its party correctly. */
    @GameTest(template="empty",batch="coop_cover162",timeoutTicks=100)
    public static void everySharedStoryHasAnAccountForBeingThereWithOthers(GameTestHelper h){
        for(var story:WitnessAccount.Story.values()){var place=LabyrinthPlace.byId(story.id);if(!SharedVignettes.followable(place))continue;
            boolean drafted=SharedVignettes.drafted(place)!=null&&place!=LabyrinthPlace.HILL_NURSERY,together=SharedVignettes.together(place)!=null;
            h.assertTrue(drafted||together||SharedVignettes.ownAccounts(place),story.id+" has an account for being there with others");
            h.assertTrue(!(drafted&&together),story.id+" is watched or come through, never both");
        }
        for(var place:SharedVignettes.together()){var scene=SharedVignettes.together(place);
            String one=scene.coda("outcome",List.of("Ana"),List.of()),late=scene.coda("outcome",List.of(),List.of("Ana")),many=scene.coda("outcome",List.of("Ana","Ben"),List.of("Cy","Dee","Eve"));
            for(var line:List.of(one,late,many))h.assertTrue(!line.contains("%")&&!line.contains("{")&&!line.isBlank()&&line.endsWith("."),place.id()+" writes a whole sentence: "+line);
            h.assertTrue(one.contains("Ana")&&late.contains("Ana")&&List.of("Ana","Ben","Cy","Dee","Eve").stream().allMatch(many::contains)&&many.contains(" and ")&&!many.contains("Eve was ")&&!many.contains("Eve has ")&&!many.contains("Ben was ")&&!many.contains("Ben has "),place.id()+" names its party and agrees with how many: "+many);
            // 0.4.830: six friends are not two of them. "Neither of us said anything" had been said of three.
            for(var ofTwo:List.of("either of us","both","being two of us","while the other "))h.assertTrue(!many.contains(ofTwo),place.id()+" speaks of six as it does of two (\""+ofTwo+"\"): "+many);
            for(var line:List.of(one,late,many))h.assertTrue(!line.contains("|")&&!line.contains("[")&&!line.contains("]")&&!line.contains("}"),place.id()+" writes a whole sentence: "+line);
        }
        for(var place:List.of(LabyrinthPlace.FLOORBOARDS,LabyrinthPlace.SEANCE,LabyrinthPlace.USHER,LabyrinthPlace.MOTHER_DEN)){var scene=SharedVignettes.drafted(place);
            if(!SharedVignettes.followable(place))continue;
            h.assertTrue(scene!=null,place.id()+" is drafted for its watchers");
            for(var role:List.of(VignetteRole.WITNESS,VignetteRole.PARTWAY,VignetteRole.AFTERMATH)){var line=scene.line(role,"outcome","Ana");h.assertTrue(line!=null&&line.contains("Ana")&&!line.contains("%"),place.id()+" has a "+role.id()+"'s account naming who acted");}
        }
        h.succeed();
    }
}
