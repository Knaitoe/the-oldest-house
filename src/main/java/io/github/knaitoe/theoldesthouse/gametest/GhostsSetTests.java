package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(TheOldestHouse.MOD_ID+"_ghosts") @PrefixGameTestTemplate(false)
public final class GhostsSetTests {
    private static LiteraryTests.Fixture active;
    private static final LabyrinthPlace P=LabyrinthPlace.GHOSTS_SET;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){active=new LiteraryTests.Fixture(h);return active;}
    private static void save(LiteraryTests.Fixture f,ServerPlayer p,CompoundTag t){LiteraryVignettes.save(f.data(),p.getUUID(),P,t);}
    private static void film(ServerPlayer p,ItemStack s){p.setItemInHand(InteractionHand.MAIN_HAND,s);CamcorderItem.setRolling(p.getMainHandItem(),true);}
    private static ItemStack cam(ServerPlayer p){return p.getInventory().items.stream().filter(s->s.is(LiteraryRegistry.CAMCORDER.get())).findFirst().orElseThrow().copy();}
    // A missing original is an assertion, so a waiting step retries and a failed one fails its test, never the whole server (run 1336).
    private static LiteraryActor actor(LiteraryTests.Fixture f,ServerPlayer p,int role){return f.in.getEntitiesOfClass(LiteraryActor.class,new AABB(Vec3.atLowerCornerOf(f.base(P).offset(-21,-5,-47)),Vec3.atLowerCornerOf(f.base(P).offset(22,13,1))),a->a.role()==role&&a.owner().filter(p.getUUID()::equals).isPresent()).stream().findFirst().orElseThrow(()->new net.minecraft.gametest.framework.GameTestAssertException("the original "+role+" is not staged yet"));}
    private static String status(LiteraryTests.Fixture f,ServerPlayer p){var own=f.own(p,P);var cast=f.in.getEntitiesOfClass(LiteraryActor.class,new AABB(Vec3.atLowerCornerOf(f.base(P).offset(-21,-5,-47)),Vec3.atLowerCornerOf(f.base(P).offset(22,13,1))),a->a.owner().filter(p.getUUID()::equals).isPresent());return "day="+own.getInt("FilmDay")+" clock="+own.getInt("ShotClock")+" rolling="+own.getBoolean("Rolling")+" approach="+own.getInt("JumpApproach0495")+" pickup="+own.getInt("PickupStep0")+","+own.getInt("PickupStep1")+" reader="+p.position().subtract(f.base(P).getX(),f.base(P).getY(),f.base(P).getZ())+" cast="+cast.stream().map(a->a.role()+"/"+a.phase()+" at "+a.position().subtract(f.base(P).getX(),f.base(P).getY(),f.base(P).getZ())+" arc="+a.getPersistentData().getInt("GhostJumpArc0495")).toList();}
    /** 0.4.404: the first reader leads the set and the rest are second cameras on their take (GhostsCrew), whatever order the fixture made them in. */
    static void lead(LiteraryTests.Fixture f,ServerPlayer lead,ServerPlayer... crew){
        GhostsCrew.clearAll();var w=LiteraryVignettes.shared(f.data(),P);w.remove("CrewLead0404");LiteraryVignettes.shared(f.data(),P,w);
        var t=f.own(lead,P);t.putLong("OnSet0404",1);save(f,lead,t);long n=2;for(var q:crew){t=f.own(q,P);t.putLong("OnSet0404",n++);save(f,q,t);}
    }
    private static String words(ItemStack s){return s.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(p->p.raw().getString()).reduce("",String::concat);}
    @GameTest(template="empty",batch="ghosts_room0490",timeoutTicks=2400)
    public static void anUpstairsTakeWaitsForTheActualRoomAndMarjorieIsSmallerThanTheAdults(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_room",P);f.source(p,P);var held=f.base(P);
        f.chunks.hold(f.in,new AABB(Vec3.atLowerCornerOf(held.offset(-21,-5,-47)),Vec3.atLowerCornerOf(held.offset(22,13,1))));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&GhostsSet.built(f.data(),held),"the native cast sections are ready"))
            // Run 1575: the reader waits on day one while the house is made, and on a slow server Barry was already out on the day's first
            // errand when the case jumped the reader to day three. That day's take must not wait on an errand of the first, so the case
            // now waits for the errand on purpose.
            .thenWaitUntil(()->h.assertTrue(GhostsErrands.state(f.own(p,P)).startsWith("BARRY_CABLE/"),"day one's first errand is under way: "+GhostsErrands.state(f.own(p,P))))
            .thenExecute(()->{
            var b=f.base(P);var own=f.own(p,P);own.putInt("FilmDay",3);own.putBoolean("Rolling",true);own.putBoolean("CastPlaced",false);own.putInt("ShotClock",0);f.at(p,P,-6,0,-19);GhostsSet.reader(p,b,own);
            h.assertTrue(own.getInt("ShotClock")==0&&!GhostsSet.inRoom(p,b,3,false),"the matching downstairs coordinates cannot advance an upstairs reconstruction");
            f.at(p,P,-4,5,-19);GhostsSet.reader(p,b,own);h.assertTrue(own.getInt("ShotClock")==5&&GhostsSet.inRoom(p,b,3,false)&&!GhostsErrands.busy(own),"entering the real upstairs bedroom starts its occupied take, without waiting on day one's errand: day "+own.getInt("FilmDay")+" clock "+own.getInt("ShotClock")+" errand "+GhostsErrands.state(own)+"; saved "+status(f,p));
            h.assertTrue(actor(f,p,LiteraryActor.GHOST_MARJORIE).getScale()<actor(f,p,LiteraryActor.GHOST_JOHN).getScale(),"the teenager's native model and collider are smaller than the adults");
            var father=actor(f,p,LiteraryActor.GHOST_JOHN);own.putInt("ShotClock",335);GhostsSet.reader(p,b,own);h.assertTrue(father.phase()==GhostsSet.STAND,"the original father must walk around the bed before raising his arms to help");save(f,p,own);
            var idle=own.copy();idle.remove("AcceptedScene131");idle.putBoolean("Rolling",false);h.assertTrue(!GhostsSet.objectiveAccepted(idle)&&GhostsSet.idleLine(idle,3).equals("John: That bulb's going again."),"before acceptance the actual idle pool concerns the household");
            h.assertTrue(GhostsSet.start(p,idle)&&GhostsSet.objectiveAccepted(idle)&&GhostsSet.idleLine(idle,3).equals("John: Is everyone in the frame?"),"accepting this exact take enables its filming-wait dialogue");
            idle.putInt("FilmDay",4);h.assertTrue(!GhostsSet.objectiveAccepted(idle),"a different day's objective is not accepted by an earlier take");GhostsSet.start(p,idle);idle.putBoolean("BedroomPickup",true);h.assertTrue(!GhostsSet.objectiveAccepted(idle),"the bedroom pickup requires its own accepted objective after the basement scene");
        }).thenSucceed();
    }
    @AfterBatch(batch="ghosts_room0490") public static void room0490Done(ServerLevel ignored){if(active!=null){active.close();active=null;}}
    /**
     * 0.4.830: a picture the camera had been asked for when the server stopped was waited for by the server's own ticks, which begin at
     * nothing at every start: no other was asked for until it had been up as long again, and the day's reel stayed empty.
     */
    @GameTest(template="empty",batch="ghosts_restart0830",timeoutTicks=2400)
    public static void aPictureAskedForWhenTheServerStoppedIsNotWaitedForAfterIt(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_restart",P);f.source(p,P);var held=f.base(P);
        f.chunks.hold(f.in,new AABB(Vec3.atLowerCornerOf(held.offset(-21,-5,-47)),Vec3.atLowerCornerOf(held.offset(22,13,1))));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&GhostsSet.built(f.data(),held),"the native cast sections are ready")).thenExecute(()->{
            var b=f.base(P);film(p,cam(p));f.at(p,P,-4,5,-19);var own=f.own(p,P);own.putInt("FilmDay",3);own.putBoolean("Rolling",true);own.putBoolean("CastPlaced",false);
            try(var up=new Uptime(p.server)){
                own.putInt("ShotClock",245);GhostsSet.reader(p,b,own);h.assertTrue(own.hasUUID("FrameNonce")&&own.getInt("ShotClock")==250,"the camera is asked for a picture: "+status(f,p));
                var asked=own.getUUID("FrameNonce");up.restarted();up.tick(200,e->{});
                own.putInt("ShotClock",415);GhostsSet.reader(p,b,own);h.assertTrue(own.hasUUID("FrameNonce")&&!own.getUUID("FrameNonce").equals(asked),"the server started again, it is asked for the next one");
            }
            save(f,p,own);
        }).thenSucceed();
    }
    @AfterBatch(batch="ghosts_restart0830") public static void restart0830Done(ServerLevel ignored){if(active!=null){active.close();active=null;}}
    /**
     * 0.4.404, the owner: "a head full of ghosts should allow multiple players too. only one version of the cast is rendered for the
     * primary player - the rest see nothing." The first reader filming leads; a second reader on the set is a second camera on that take
     * (GhostsCrew): they see the lead's family, not their own; follow the lead's day and clock; hear its lines; hold their own shots in
     * their own camera log; can ask Barry to roll the lead's take; have the day count as filmed when it ends; and take over the same
     * bodies, where they stand, when the lead walks out.
     */
    @GameTest(template="empty",batch="ghosts_crew0404",timeoutTicks=2400)
    public static void aSecondReaderOnTheSetIsASecondCameraOnTheLeadsTakeAndSeesTheLeadsCast(GameTestHelper h){
        var f=fixture(h);var lead=f.player("ghost_lead0404",P);var crew=f.player("ghost_crew0404",P);f.source(lead,P);f.source(crew,P);var held=f.base(P);
        f.chunks.hold(f.in,new AABB(Vec3.atLowerCornerOf(held.offset(-21,-5,-47)),Vec3.atLowerCornerOf(held.offset(22,13,1))));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&GhostsSet.built(f.data(),held),"the house and its cast sections are ready")).thenExecute(()->{
            var b=f.base(P);var server=lead.server;
            // The second reader alone first, with a family of their own.
            GhostsCrew.clearAll();var w=LiteraryVignettes.shared(f.data(),P);w.remove("CrewLead0404");LiteraryVignettes.shared(f.data(),P,w);
            f.at(crew,P,1.5,0,-14.5);var ownC=f.own(crew,P);ownC.putInt("FilmDay",2);ownC.putBoolean("CastPlaced",false);ownC.putBoolean("Rolling",false);ownC.putInt("ShotClock",0);ownC.putLong("OnSet0404",200);GhostsSet.reader(crew,b,ownC);save(f,crew,ownC);
            var theirs=actor(f,crew,LiteraryActor.GHOST_MARJORIE);
            // The lead came in first.
            f.at(lead,P,2.5,0,-14.5);var ownL=f.own(lead,P);ownL.putInt("FilmDay",2);ownL.putBoolean("CastPlaced",false);ownL.putBoolean("Rolling",false);ownL.putInt("ShotClock",0);ownL.putLong("OnSet0404",100);save(f,lead,ownL);
            GhostsCrew.refresh(server);
            h.assertTrue(GhostsCrew.crewing(crew.getUUID())&&GhostsCrew.castOf(crew.getUUID()).equals(lead.getUUID())&&!GhostsCrew.crewing(lead.getUUID()),"the reader who came in first leads; the other is a second camera: "+GhostsCrew.describe(crew));
            // A second camera asking Barry to roll rolls the lead's take.
            ownC=f.own(crew,P);h.assertTrue(GhostsSet.startTake(crew,ownC),"the second camera can call the take");save(f,crew,ownC);
            ownL=f.own(lead,P);h.assertTrue(ownL.getBoolean("Rolling")&&GhostsSet.objectiveAccepted(ownL),"the lead's take is rolling");
            GhostsSet.reader(lead,b,ownL);save(f,lead,ownL);
            var marjorie=actor(f,lead,LiteraryActor.GHOST_MARJORIE);
            h.assertTrue(marjorie.broadcastToPlayer(lead)&&marjorie.broadcastToPlayer(crew),"the lead's family is seen by the lead and by the second camera");
            h.assertTrue(!theirs.broadcastToPlayer(crew)&&!theirs.broadcastToPlayer(lead),"the second camera's own family is out of everyone's sight while they crew");
            // The second camera follows the lead's take and holds their own shots.
            ownC=f.own(crew,P);GhostsSet.reader(crew,b,ownC);save(f,crew,ownC);
            h.assertTrue(ownC.getInt("FilmDay")==2&&ownC.getInt("ShotClock")==f.own(lead,P).getInt("ShotClock")&&ownC.getBoolean("Rolling")&&ownC.getBoolean("Crewed0404"),"the second camera is on the lead's day and clock");
            film(crew,cam(crew));crew.lookAt(EntityAnchorArgument.Anchor.EYES,marjorie.getEyePosition());
            ownL=f.own(lead,P);ownL.putInt("ShotClock",95);save(f,lead,ownL);
            for(int i=0;i<4;i++){ownL=f.own(lead,P);GhostsSet.reader(lead,b,ownL);save(f,lead,ownL);}
            var log=f.own(crew,P).getCompound("FilmLog2");
            h.assertTrue(log.getAllKeys().stream().anyMatch(k->k.startsWith("Frames_")&&log.getInt(k)>0),"the second camera's own lens held shots of the lead's take: "+log);
            var talks=TalkHistory.conversations(server,crew.getUUID());boolean heard=false;for(int i=0;i<talks.size();i++)if(talks.getCompound(i).getString("Scene").equals("ghosts/day/2")&&!talks.getCompound(i).getList("Lines",10).isEmpty())heard=true;
            h.assertTrue(heard,"the second camera heard the take's lines");
            // The day filmed to the end counts as filmed for the second camera too.
            ownL=f.own(lead,P);ownL.putInt("ShotClock",GhostsSet.LENGTH[1]-5);save(f,lead,ownL);GhostsSet.reader(lead,b,ownL);save(f,lead,ownL);
            h.assertTrue(f.own(lead,P).getBoolean("DayDone")&&(f.own(crew,P).getInt("FilmedDays")&(1<<1))!=0,"the second day is filmed for both cameras");
            // The lead walks out in the middle of the next take: the second camera takes over the same bodies where they stand.
            ownL=f.own(lead,P);ownL.putBoolean("DayDone",false);ownL.putInt("ShotClock",300);save(f,lead,ownL);
            var body=marjorie.getUUID();var at=marjorie.position();lead.teleportTo(f.out,0,100,0,0,0);
            GhostsCrew.refresh(server);
            h.assertTrue(!GhostsCrew.crewing(crew.getUUID())&&marjorie.owner().filter(crew.getUUID()::equals).isPresent()&&marjorie.getUUID().equals(body)&&marjorie.position().equals(at),"the next camera takes over the lead's own bodies, unmoved");
            h.assertTrue(theirs.owner().filter(lead.getUUID()::equals).isPresent()&&!f.own(crew,P).getBoolean("Crewed0404")&&f.own(lead,P).getBoolean("Crewed0404"),"the bodies are traded, and the reader who walked out starts afresh next time");
            GhostsCrew.clearAll();
        }).thenSucceed();
    }
    @AfterBatch(batch="ghosts_crew0404") public static void crew0404Done(ServerLevel ignored){GhostsCrew.clearAll();if(active!=null){active.close();active=null;}}
    /**
     * 0.4.553 (owner, 13 November: "All multiplayer vignettes should be hooked through that system. If full"): four cameras to a set.
     * Four readers on the set hold it: a fifth through the door waits while a set of their own is made ready, and one of the four goes
     * back into theirs. On the second set the fifth leads a production of their own, with a family of their own kept under that set's
     * ids, and the first set's lead and second cameras are as they were.
     */
    @GameTest(template="empty",batch="ghosts_copy0553",timeoutTicks=24000)
    public static void aFifthCameraIsGivenASetOfTheirOwn(GameTestHelper h){
        var f=fixture(h);var held=f.base(P);var server=f.in.getServer();final ServerPlayer[] p=new ServerPlayer[GhostsCrew.CAMERAS+1];final BlockPos[] theirs={null};
        SceneInstances.fixtureCap(1);
        for(int i=0;i<GhostsCrew.CAMERAS;i++){p[i]=f.player("ghost_copy"+i,P);f.source(p[i],P);}
        f.chunks.hold(f.in,new AABB(Vec3.atLowerCornerOf(held.offset(-21,-5,-47)),Vec3.atLowerCornerOf(held.offset(22,13,1))));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&GhostsSet.built(f.data(),held),"the first set is ready")).thenExecute(()->{
            h.assertTrue(SceneInstances.copyable(P)&&SceneInstances.party(P)==GhostsCrew.CAMERAS&&GhostsCrew.CAMERAS==4,"the set has copies, four cameras to a set");
            lead(f,p[0],p[1],p[2],p[3]);for(int i=0;i<GhostsCrew.CAMERAS;i++)f.at(p[i],P,1.5+i,0,-14.5);
            GhostsCrew.refresh(server);
            h.assertTrue(!GhostsCrew.crewing(p[0].getUUID())&&GhostsCrew.castOf(p[3].getUUID()).equals(p[0].getUUID()),"four cameras on the first set, one leading: "+GhostsCrew.describe(p[0]));
            var late=NativeTestPlayers.survival(h,"ghost_copy_late");p[GhostsCrew.CAMERAS]=late;f.players.add(late);
            late.teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5,0,0);late.setNoGravity(true);
            h.assertTrue(SceneInstances.held(server,P,0,late.getUUID())==4&&SceneInstances.held(server,P,0,p[0].getUUID())==3,"the set is full to a fifth, never to one of the four");
            var e=SceneInstances.enter(late,P);
            h.assertTrue(e.door()==null&&e.waiting()&&SceneInstances.copies(f.data(),P)==1,"the fifth's door waits while a set of their own is made ready: "+e);
            var mine=SceneInstances.enter(p[1],P);
            h.assertTrue(mine.door()!=null&&mine.copy()==0,"one of the four goes back into theirs: "+mine);
        })
        .thenWaitUntil(()->h.assertTrue(SceneInstances.built(f.data(),P,1)&&!SceneInstances.building(),"waiting for the second set to stand"))
        .thenExecute(()->{
            theirs[0]=SceneInstances.base(server,P,1);var late=p[GhostsCrew.CAMERAS];
            h.assertTrue(theirs[0].getX()<=held.getX()-SceneInstances.WEST&&theirs[0].getY()==held.getY()&&theirs[0].getZ()==held.getZ(),"it stands a million blocks west of the first: "+theirs[0]);
            var e=SceneInstances.enter(late,P);
            h.assertTrue(e.door()!=null&&e.copy()==1&&e.door().id.equals(SceneInstances.doorId(P,1,"entry")),"the fifth goes into it by its own door: "+e);
            f.chunks.hold(f.in,new AABB(Vec3.atLowerCornerOf(theirs[0].offset(-21,-5,-47)),Vec3.atLowerCornerOf(theirs[0].offset(22,13,1))));
        })
        .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&GhostsSet.built(f.data(),theirs[0]),"the second set is resident and its house built"))
        .thenExecute(()->{
            var late=p[GhostsCrew.CAMERAS];
            late.teleportTo(f.in,theirs[0].getX()+.5,theirs[0].getY(),theirs[0].getZ()-3,180,0);late.setDeltaMovement(Vec3.ZERO);LiteraryVignettes.onArrive(late,P);
            h.assertTrue(LiteraryVignettes.inside(late,P)&&LiteraryVignettes.base(late,P).equals(theirs[0]),"the fifth is on the second set");
            f.at(late,P,1.5,0,-14.5);var own=f.own(late,P);own.putInt("FilmDay",2);own.putBoolean("CastPlaced",false);own.putBoolean("Rolling",false);own.putInt("ShotClock",0);own.putLong("OnSet0404",500);save(f,late,own);
            GhostsCrew.refresh(server);
            h.assertTrue(!GhostsCrew.crewing(late.getUUID())&&late.getUUID().equals(GhostsCrew.storedLead(f.data(),1)),"on the second set the fifth leads: "+GhostsCrew.describe(late));
            h.assertTrue(p[0].getUUID().equals(GhostsCrew.storedLead(f.data(),0))&&GhostsCrew.castOf(p[1].getUUID()).equals(p[0].getUUID())&&GhostsCrew.castOf(p[3].getUUID()).equals(p[0].getUUID())&&!GhostsCrew.crewing(late.getUUID()),"and the first set's lead and cameras are as they were");
        })
        .thenWaitUntil(()->{
            // The fifth's family is theirs on the second set, kept under its ids.
            var late=p[GhostsCrew.CAMERAS];var own=f.own(late,P);GhostsSet.reader(late,theirs[0],own);save(f,late,own);
            var family=f.in.getEntitiesOfClass(LiteraryActor.class,new AABB(Vec3.atLowerCornerOf(theirs[0].offset(-21,-5,-47)),Vec3.atLowerCornerOf(theirs[0].offset(22,13,1))),a->a.owner().filter(late.getUUID()::equals).isPresent());
            h.assertTrue(family.stream().anyMatch(a->a.role()==LiteraryActor.GHOST_MARJORIE),"the fifth's own family stands on the second set: "+family.size());
            h.assertTrue(LiteraryVignettes.shared(f.data(),P).hasUUID("FilmMarjorie_"+late.getUUID()+"@1")&&!LiteraryVignettes.shared(f.data(),P).hasUUID("FilmMarjorie_"+late.getUUID()),"kept under the second set's ids, and none under the first's");
        }).thenSucceed();
    }
    @AfterBatch(batch="ghosts_copy0553") public static void copy0553Done(ServerLevel ignored){SceneInstances.fixtureCap(null);GhostsCrew.clearAll();SceneInstances.clear();if(active!=null){active.close();active=null;}}

    /**
     * 0.4.247, ordinary errands between takes (docs/GHOSTS_ERRANDS_0_4_247.md): before the first day's take, Barry gets up from the
     * monitors and crouches over the cable while he talks, then sits back down; then Sarah takes a plate from the table to the sink.
     * Called to the take while she is on her way back, she comes back to her chair first, and the take waits for her.
     */
    @GameTest(template="empty",batch="ghosts_errands",timeoutTicks=3600)
    public static void betweenTakesBarryAndSarahGoAboutErrandsAndTheTakeWaitsForThem(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_errands",P);var held=f.base(P);
        f.chunks.hold(f.in,new AABB(Vec3.atLowerCornerOf(held.offset(-21,-5,-47)),Vec3.atLowerCornerOf(held.offset(22,13,1))));
        java.util.function.Supplier<String> state=()->GhostsErrands.state(f.own(p,P));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&GhostsSet.built(f.data(),held),"the house is ready"))
            .thenExecute(()->{
                h.assertTrue(GhostsErrands.day(1).size()==2&&GhostsErrands.day(3).equals(java.util.List.of(GhostsErrands.Errand.BARRY_CABLE))&&GhostsErrands.day(5).isEmpty()&&GhostsErrands.day(6).isEmpty()&&GhostsErrands.day(7).isEmpty(),"errands on the earlier days only; from the fifth day nobody goes about anything");
                var own=f.own(p,P);own.putInt("FilmDay",1);own.putBoolean("Rolling",false);own.putBoolean("CastPlaced",false);own.putInt("ShotClock",0);own.putBoolean("DayDone",false);own.remove(GhostsErrands.KEY);save(f,p,own);f.at(p,P,3,0,-14);})
            .thenWaitUntil(()->h.assertTrue(state.get().startsWith("BARRY_CABLE/1/"),"Barry gets up and goes to the cable: "+state.get()))
            .thenExecute(()->{var b=f.base(P);var barry=actor(f,p,LiteraryActor.GHOST_PRODUCER);
                h.assertTrue(barry.phase()==GhostsSet.CROUCH&&Math.abs(barry.getX()-b.getX()-7.4)<.3&&Math.abs(barry.getZ()-b.getZ()+6.5)<.3&&Math.abs(barry.getY()-b.getY())<.1,"crouched over the cable by the den, on the floor: "+barry.position().subtract(Vec3.atLowerCornerOf(b)));
                h.assertTrue(f.own(p,P).getInt("ShotClock")==0,"no take is running");})
            .thenWaitUntil(()->h.assertTrue(state.get().equals("none/1"),"Barry's errand done: "+state.get()))
            .thenExecute(()->{var b=f.base(P);var barry=actor(f,p,LiteraryActor.GHOST_PRODUCER);
                h.assertTrue(barry.phase()==GhostsSet.SIT&&barry.position().distanceToSqr(Vec3.atLowerCornerOf(b).add(7.5,GhostsSet.seatedHeight(barry.getScale()),-8.5))<.05,"back in his chair: "+barry.position().subtract(Vec3.atLowerCornerOf(b)));})
            .thenWaitUntil(()->h.assertTrue(state.get().startsWith("SARAH_PLATE/0/")&&GhostsErrands.plateTaken(f.own(p,P)),"Sarah takes a plate from the table: "+state.get()))
            .thenExecute(()->{var sarah=actor(f,p,LiteraryActor.GHOST_SARAH);h.assertTrue(sarah.getMainHandItem().is(GoatmanRegistry.PLATE.get())&&sarah.phase()==GhostsSet.STAND,"the plate in her hand");})
            .thenWaitUntil(()->h.assertTrue(state.get().startsWith("SARAH_PLATE/1/"),"at the sink: "+state.get()))
            .thenExecute(()->{var b=f.base(P);var sarah=actor(f,p,LiteraryActor.GHOST_SARAH);
                h.assertTrue(sarah.position().distanceToSqr(Vec3.atLowerCornerOf(b).add(-6.5,0,-23.4))<.1&&sarah.getMainHandItem().isEmpty(),"at the sink, the plate set down: "+sarah.position().subtract(Vec3.atLowerCornerOf(b)));})
            .thenWaitUntil(()->h.assertTrue(state.get().startsWith("SARAH_PLATE/2/"),"on her way back: "+state.get()))
            .thenExecute(()->{var own=f.own(p,P);own.putBoolean("Rolling",true);own.putInt("AcceptedScene131",2);save(f,p,own);f.at(p,P,3,0,-14);})
            .thenIdle(20)
            .thenExecute(()->h.assertTrue(f.own(p,P).getInt("ShotClock")==0&&GhostsErrands.busy(f.own(p,P)),"the take waits for her: "+state.get()))
            .thenWaitUntil(()->h.assertTrue(state.get().equals("none/2"),"Sarah back in her chair: "+state.get()))
            .thenExecute(()->{var b=f.base(P);var sarah=actor(f,p,LiteraryActor.GHOST_SARAH);
                h.assertTrue(sarah.phase()==GhostsSet.SIT&&sarah.position().distanceToSqr(Vec3.atLowerCornerOf(b).add(2.4,GhostsSet.seatedHeight(sarah.getScale()),-17.5))<.05,"seated where the day put her: "+sarah.position().subtract(Vec3.atLowerCornerOf(b)));})
            .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("ShotClock")>0,"and then the take rolls"))
            .thenSucceed();
    }
    @AfterBatch(batch="ghosts_errands") public static void errandsDone(ServerLevel ignored){if(active!=null){active.close();active=null;}}
    /** 0.4.247: on the second day John goes back to the kitchen for his mug, sits down with it, and puts it down by his plate. */
    @GameTest(template="empty",batch="ghosts_errand_mug",timeoutTicks=2400)
    public static void johnGoesBackForHisMugAndSitsDownWithIt(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_mug",P);var held=f.base(P);
        f.chunks.hold(f.in,new AABB(Vec3.atLowerCornerOf(held.offset(-21,-5,-47)),Vec3.atLowerCornerOf(held.offset(22,13,1))));
        java.util.function.Supplier<String> state=()->GhostsErrands.state(f.own(p,P));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&GhostsSet.built(f.data(),held),"the house is ready"))
            .thenExecute(()->{var own=f.own(p,P);own.putInt("FilmDay",2);own.putBoolean("Rolling",false);own.putBoolean("CastPlaced",false);own.putInt("ShotClock",0);own.putBoolean("DayDone",false);
                var e=new CompoundTag();e.putInt("Wait",GhostsErrands.FIRST-5);own.put(GhostsErrands.KEY,e);save(f,p,own);f.at(p,P,3,0,-14);})
            .thenWaitUntil(()->h.assertTrue(state.get().startsWith("JOHN_MUG/2/"),"on his way back from the kitchen: "+state.get()))
            .thenExecute(()->h.assertTrue(actor(f,p,LiteraryActor.GHOST_JOHN).getMainHandItem().is(LiteraryRegistry.GHOSTS_MUG.get()),"his mug in his hand"))
            .thenWaitUntil(()->h.assertTrue(state.get().startsWith("JOHN_MUG/4/"),"sitting down with it: "+state.get()))
            .thenExecute(()->{var john=actor(f,p,LiteraryActor.GHOST_JOHN);h.assertTrue(john.phase()==GhostsSet.SIT&&john.getMainHandItem().is(LiteraryRegistry.GHOSTS_MUG.get()),"seated, still holding it");})
            .thenWaitUntil(()->h.assertTrue(state.get().equals("none/1")&&actor(f,p,LiteraryActor.GHOST_JOHN).getMainHandItem().isEmpty(),"and then he puts it down: "+state.get()))
            .thenSucceed();
    }
    @AfterBatch(batch="ghosts_errand_mug") public static void errandMugDone(ServerLevel ignored){if(active!=null){active.close();active=null;}}
    /**
     * 0.4.248, aftermath (docs/AFTERMATH_0_4_244.md): the Barretts' house comes back, to the reader who finished the filming, as the last
     * day left it: dark, the three of them still at the table, Merry and the crew gone. It is offered back to them, nothing is earned,
     * and through its door there is nothing moving for them while another reader still hears voices.
     */
    @GameTest(template="empty",batch="ghosts_after",timeoutTicks=2400)
    public static void aFinishedHouseComesBackDarkWithTheThreeStillAtTheTable(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_after",P);var peer=f.player("ghost_after_peer",P);var held=f.base(P);
        f.chunks.hold(f.in,new AABB(Vec3.atLowerCornerOf(held.offset(-21,-5,-47)),Vec3.atLowerCornerOf(held.offset(22,13,1))));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&GhostsSet.built(f.data(),held),"the house is ready"))
            .thenExecute(()->{lead(f,p,peer);var b=f.base(P);var own=f.own(p,P);own.putInt("FilmDay",7);own.putBoolean("CastPlaced",false);own.putBoolean("DayDone",false);own.putBoolean("Rolling",false);own.putInt("ShotClock",0);GhostsSet.reader(p,b,own);save(f,p,own);})
            .thenWaitUntil(()->{actor(f,p,LiteraryActor.GHOST_MERRY);actor(f,p,LiteraryActor.GHOST_PRODUCER);})
            .thenExecute(()->{
                var b=f.base(P);var own=f.own(p,P);
                for(int r:new int[]{LiteraryActor.GHOST_MARJORIE,LiteraryActor.GHOST_JOHN,LiteraryActor.GHOST_SARAH})actor(f,p,r).appearance(r,GhostsSet.DEAD);
                own.putBoolean("DayDone",true);own.putBoolean("MerryLeft0488",true);own.putInt("FilmedDays",(1<<GhostsSet.DAYS)-1);own.putString("Confession","The account.");own.putBoolean("Ready",true);own.putBoolean("Completed",true);own.putInt("Beat",own.getInt("Visit"));own.remove("LightsOut0242");
                save(f,p,own);WitnessAccount.resolve(f.data(),p.getUUID(),WitnessAccount.Story.of(P.id()),"completed_the_filming_days_and_read_own_cut");int credit=WitnessAccount.count(f.data(),p.getUUID());
                h.assertTrue(Aftermath.canDeal(f.data(),p.getUUID(),P)&&!Aftermath.canDeal(f.data(),peer.getUUID(),P),"the finished house is offered back to the reader who finished it, and only to them");
                own=f.own(p,P);GhostsSet.reader(p,b,own);save(f,p,own);
                h.assertTrue(GhostsLights.out(own),"the lights are out for them");
                h.assertTrue(actor(f,p,LiteraryActor.GHOST_MERRY).isInvisible()&&actor(f,p,LiteraryActor.GHOST_PRODUCER).isInvisible(),"Merry and the crew are gone");
                for(int r:new int[]{LiteraryActor.GHOST_MARJORIE,LiteraryActor.GHOST_JOHN,LiteraryActor.GHOST_SARAH})h.assertTrue(!actor(f,p,r).isInvisible()&&actor(f,p,r).phase()==GhostsSet.DEAD,"still at the table: "+r);
                h.assertTrue(Aftermath.returns(f.data(),p.getUUID(),P)==1&&WitnessAccount.count(f.data(),p.getUUID())==credit&&f.own(p,P).getBoolean("Completed"),"the return counted, nothing earned");
                var mine=DoorSounds.heard(p.server,f.data(),p.getUUID(),P,null);var theirs=DoorSounds.heard(p.server,f.data(),peer.getUUID(),P,null);
                h.assertTrue(mine!=null&&mine.carry()==DoorSounds.Carry.EMPTY&&theirs!=null&&theirs.carry()==DoorSounds.Carry.VOICES,"through the door: nothing for them, voices for anyone still filming: "+mine+" "+theirs);
                h.assertTrue(!GhostsLights.out(f.own(peer,P)),"the other reader's house keeps its lights");
            })
            .thenSucceed();
    }
    @AfterBatch(batch="ghosts_after") public static void afterDone(ServerLevel ignored){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="ghosts_home0121") public static void homeDone(ServerLevel ignored){if(active!=null){active.close();active=null;}}
    @GameTest(template="empty",batch="ghosts_home0121",timeoutTicks=300)
    public static void theBarrettsHouseIsAHomeWithTheCrewInItAndEveryFilmingRouteStaysClear(GameTestHelper h){
        var f=fixture(h);var p=f.player("barrett_home",P);var b=f.base(P);var in=f.in;
        h.startSequence().thenExecute(()->{
            for(int x=-11;x<=11;x++)h.assertTrue(!in.getBlockState(b.offset(x,6,0)).isAir()&&!in.getBlockState(b.offset(x,8,-14)).isAir(),"the front of the house and the bedroom wall are closed upstairs; no cutaway onto a set at x="+x);
            h.assertTrue((BarrettHomeBlock.is(in.getBlockState(b.offset(5,4,-8)),BarrettHomeBlock.Kind.STOREY)||BarrettHomeBlock.is(in.getBlockState(b.offset(5,4,-8)),BarrettHomeBlock.Kind.STOREY_TILE))&&BarrettHomeBlock.is(in.getBlockState(b.offset(8,4,-20)),BarrettHomeBlock.Kind.STOREY)&&BarrettHomeBlock.is(in.getBlockState(b.offset(-3,4,-20)),BarrettHomeBlock.Kind.STOREY),"two whole storeys: the den, the utility strip and the dining room all have rooms above them");
            h.assertTrue(in.getBlockState(b.offset(0,10,-8)).is(LiteraryRegistry.GHOST_SET.get())&&BarrettHomeBlock.is(in.getBlockState(b.offset(-11,3,-10)),BarrettHomeBlock.Kind.PAINT),"one ceiling over the whole house, painted walls");
            h.assertTrue(in.getBlockState(b.offset(2,4,-4)).isAir()&&in.getBlockState(b.offset(2,7,-4)).isAir()&&in.getBlockState(b.offset(-2,2,-6)).getValue(GhostsSetBlock.KIND)==GhostsSetBlock.Kind.STAIR,"0.4.174: the hall rises through both storeys, the stair climbing one side of it");
            h.assertTrue(LiteraryRooms.source(P).getY()==0&&in.getBlockState(b.offset(LiteraryRooms.source(P)).below()).is(LiteraryRegistry.GHOST_SET.get())&&BarrettHomeBlock.is(in.getBlockState(b.offset(8,0,-1)),BarrettHomeBlock.Kind.FOLDING_TABLE)&&in.getBlockEntity(b.offset(LiteraryRooms.source(P))) instanceof net.minecraft.world.level.block.entity.LecternBlockEntity,"0.4.220: the call sheet's stand stands on the den floor, the folding table beside it");
            h.assertTrue(BarrettHomeBlock.is(in.getBlockState(b.offset(GhostsSetRooms.MONITOR_AT.above())),BarrettHomeBlock.Kind.FIELD_MONITOR)&&BarrettHomeBlock.is(in.getBlockState(b.offset(-5,0,-25)),BarrettHomeBlock.Kind.RANGE)&&BarrettHomeBlock.is(in.getBlockState(b.offset(3,1,-6)),BarrettHomeBlock.Kind.COAT_HOOKS_B)&&BarrettHomeBlock.is(in.getBlockState(b.offset(4,0,-21)),BarrettHomeBlock.Kind.SIDEBOARD_L)&&BarrettHomeBlock.is(in.getBlockState(b.offset(5,5,-17)),BarrettHomeBlock.Kind.MERRY_RUG)&&!in.getBlockState(b.offset(6,8,-14)).is(LiteraryRegistry.GHOST_SET.get()),"0.4.220: the field monitor, the stove, the second coat rail, the sideboard, Merry's own rug, and no jug in the wall over her door");
            h.assertTrue(BarrettHomeBlock.is(in.getBlockState(b.offset(-10,1,-25)),BarrettHomeBlock.Kind.FRIDGE_TOP)&&BarrettHomeBlock.is(in.getBlockState(b.offset(3,0,-8)),BarrettHomeBlock.Kind.CONSOLE)&&BarrettHomeBlock.is(in.getBlockState(b.offset(10,0,-20)),BarrettHomeBlock.Kind.WASHER),"the fridge, the mail on the console and the washer: somebody lives here");
            h.assertTrue(BarrettHomeBlock.is(in.getBlockState(b.offset(5,0,-10)),BarrettHomeBlock.Kind.VILLAGE_CART)&&!BarrettHomeBlock.is(in.getBlockState(b.offset(0,0,-15)),BarrettHomeBlock.Kind.CABLE)&&!BarrettHomeBlock.is(in.getBlockState(b.offset(-5,5,-13)),BarrettHomeBlock.Kind.CABLE),"the crew's monitors remain in their workroom and unused halls are free of cable props");
            // Models drawn past their block have bodies in every cell they cover.
            int windows=0,missing=0;
            for(var at:BlockPos.betweenClosed(b.offset(-20,-5,-46),b.offset(20,11,0))){var s=in.getBlockState(at);if(!s.is(LiteraryRegistry.BARRETT_HOME.get()))continue;var kind=s.getValue(BarrettHomeBlock.KIND);
                if(kind.window())windows++;
                for(var c:BarrettHomeBlock.covers(at,kind,s.getValue(BarrettHomeBlock.FACING)))if(!BarrettHomeBlock.is(in.getBlockState(c),BarrettHomeBlock.Kind.BED_FILL))missing++;}
            // 0.4.201 (owner: "family photos on windows?"): nothing hangs on a window.
            var overWindows=new java.util.ArrayList<BlockPos>();
            for(var at:BlockPos.betweenClosed(b.offset(-11,-5,-26),b.offset(11,9,0))){var s=in.getBlockState(at);
                if(!s.is(LiteraryRegistry.BARRETT_HOME.get())||!s.getValue(BarrettHomeBlock.KIND).flat()||s.getValue(BarrettHomeBlock.KIND)==BarrettHomeBlock.Kind.CEILING_STARS)continue;
                var behind=in.getBlockState(at.relative(s.getValue(BarrettHomeBlock.FACING).getOpposite()));
                if(behind.is(LiteraryRegistry.BARRETT_HOME.get())&&behind.getValue(BarrettHomeBlock.KIND).window())overWindows.add(at.subtract(b));}
            h.assertTrue(overWindows.isEmpty(),"no photograph, poster or calendar hangs over a window: "+overWindows);
            h.assertTrue(windows>=60&&missing==0,"windows with their blinds drawn on every outside wall ("+windows+") and every bed and tub has its body ("+missing+" missing)");
            // Every route the days walk the cast along: a body fits at each mark and all the way between marks on one floor.
            for(int i=0;i<5;i++)h.assertTrue(in.getBlockState(b.offset(GhostsSetRooms.STAIR_RAIL_X,i+1,-4-i)).getValue(GhostsSetBlock.KIND)==(i==4?GhostsSetBlock.Kind.STAIR_RAIL_TOP:GhostsSetBlock.Kind.STAIR_RAIL)&&in.getBlockState(b.offset(GhostsSetRooms.STAIR_RAIL_X,i,-4-i)).getValue(GhostsSetBlock.KIND)==GhostsSetBlock.Kind.STAIR,"each tread carries its piece of the banister, standing on the tread, including the landing joint");
            for(int x=0;x<=3;x++)h.assertTrue(in.getBlockState(b.offset(x,5,-9)).getValue(GhostsSetBlock.KIND)==GhostsSetBlock.Kind.RAIL,"the landing banister runs from the newel at the stair's head across the foyer: "+x);
            List<double[]> routes=GhostsSet.filmingRoutes();double[] last=null;int checked=0;
            for(var at:routes){
                if(at==null){last=null;continue;}
                boolean level=at[1]==0||at[1]==5||at[1]==-4;
                if(level){
                    int steps=last!=null&&last[1]==at[1]?(int)Math.ceil(Math.hypot(at[0]-last[0],at[2]-last[2])/.4):0;
                    for(int i=0;i<=steps;i++){double t=steps==0?1:(double)i/steps,x=last==null||steps==0?at[0]:last[0]+(at[0]-last[0])*t,z=last==null||steps==0?at[2]:last[2]+(at[2]-last[2])*t;
                        var box=new AABB(b.getX()+x-.3,b.getY()+at[1]+.01,b.getZ()+z-.3,b.getX()+x+.3,b.getY()+at[1]+1.8,b.getZ()+z+.3);
                        h.assertTrue(in.noCollision(null,box),"the cast's route is clear at "+x+","+at[1]+","+z);checked++;}
                }
                last=level?at:null;
            }
            h.assertTrue(checked>40,"the routes were walked: "+checked);
            h.succeed();
        });
    }
    @GameTest(template="empty",batch="ghosts_days",timeoutTicks=200)
    public static void followingDayRequiresDoorExitAndInterruptedDayResumes(GameTestHelper h){var f=fixture(h);var p=f.player("ghost_days",P);var t=f.own(p,P);t.putInt("ShotClock",315);save(f,p,t);LiteraryVignettes.onArrive(p,P);h.assertTrue(f.own(p,P).getInt("ShotClock")==315,"an interrupted arrival retains the occupied filming clock");t=f.own(p,P);t.putBoolean("DayDone",true);t.putInt("Beat",t.getInt("Visit"));save(f,p,t);LiteraryVignettes.onArrive(p,P);h.assertTrue(f.own(p,P).getInt("FilmDay")==1,"a timer or repeated arrival inside cannot advance the day");GhostsSet.depart(p);f.at(p,P,0,0,2);f.arrive(p,P);h.assertTrue(f.own(p,P).getInt("FilmDay")==2&&f.own(p,P).getInt("ShotClock")==0,"door departure followed by actual later arrival starts the following day");f.reload();h.assertTrue(f.own(p,P).getInt("FilmDay")==2,"the personal filming day survives native SavedData reload");h.succeed();}
    @GameTest(template="empty",batch="ghosts_lens",timeoutTicks=240)
    public static void RealLensChangesTheEditedAccountAndBorrowedCamerasDoNot(GameTestHelper h){var f=fixture(h);var p=f.player("ghost_lens",P);var peer=f.player("ghost_peer",P);lead(f,p,peer);f.source(p,P);h.runAtTickTime(30,()->{
        var t=f.own(p,P);GhostsSet.start(p,t);GhostsSet.reader(p,f.base(P),t);f.at(p,P,-6,0,-19);var m=actor(f,p,LiteraryActor.GHOST_MARJORIE);film(p,cam(p));p.lookAt(EntityAnchorArgument.Anchor.EYES,m.getEyePosition());for(int i=0;i<8;i++)GhostsSet.reader(p,f.base(P),t);save(f,p,t);
        h.assertTrue(t.getCompound("FilmLog1").getInt("Frames_Marjorie")>=20,"native use, real aim and clear ray record Marjorie");String cut=words(GhostsSet.edit(p,t,1,false));h.assertTrue(cut.contains("Marjorie"),"recorded framing enters the edited episode");
        film(peer,cam(p));h.assertTrue(!GhostsSet.recording(peer),"a borrowed camera cannot make the peer's camera log");peer.setGameMode(GameType.SPECTATOR);h.assertTrue(!GhostsSet.recording(peer),"an actual native observer earns no recording authority");h.assertTrue(f.own(peer,P).getCompound("FilmLog1").isEmpty(),"film records remain independent per reader");h.succeed();});}
    @GameTest(template="empty",batch="ghosts_toggle0576",timeoutTicks=200)
    public static void theCameraRollsOnOneClickAndStopsOnTheNext(GameTestHelper h){var f=fixture(h);var p=f.player("ghost_toggle",P);
        // The reader's own camera, moved to the hand as a reader would take it.
        int slot=-1;for(int i=0;i<p.getInventory().items.size();i++)if(p.getInventory().items.get(i).is(LiteraryRegistry.CAMCORDER.get()))slot=i;h.assertTrue(slot>=0,"the reader carries their own camera");
        var camera=p.getInventory().items.get(slot);p.getInventory().items.set(slot,ItemStack.EMPTY);p.getInventory().items.set(p.getInventory().selected,camera);
        h.assertTrue(!GhostsSet.recording(p)&&!CamcorderItem.rolling(camera),"the camera starts stopped");
        p.getMainHandItem().use(p.level(),p,InteractionHand.MAIN_HAND);
        h.assertTrue(GhostsSet.recording(p),"one use starts it rolling");
        p.releaseUsingItem();h.assertTrue(GhostsSet.recording(p)&&!p.isUsingItem(),"letting go of the button keeps it rolling, and the reader is not held to a camera walk");
        p.getMainHandItem().use(p.level(),p,InteractionHand.MAIN_HAND);p.releaseUsingItem();
        h.assertTrue(!GhostsSet.recording(p)&&!CamcorderItem.rolling(p.getMainHandItem()),"the next use stops it");
        p.getMainHandItem().use(p.level(),p,InteractionHand.MAIN_HAND);p.releaseUsingItem();int held=p.getInventory().selected;
        p.getInventory().selected=(held+1)%9;h.assertTrue(!GhostsSet.recording(p),"put away, it films nothing");
        p.getInventory().selected=held;h.assertTrue(GhostsSet.recording(p),"taken out again, it is still rolling");
        var peer=f.player("ghost_toggle_peer",P);peer.setItemInHand(InteractionHand.MAIN_HAND,p.getMainHandItem().copy());h.assertTrue(!GhostsSet.recording(peer),"a borrowed rolling camera is not the peer's");
        f.at(p,P,0,0,40);p.getMainHandItem().inventoryTick(p.level(),p,held,true);
        h.assertTrue(!CamcorderItem.rolling(p.getMainHandItem()),"carried off the set, it stops");
        p.getMainHandItem().use(p.level(),p,InteractionHand.MAIN_HAND);p.releaseUsingItem();h.assertTrue(!CamcorderItem.rolling(p.getMainHandItem()),"off the set there is nothing to film");
        h.succeed();}
    @AfterBatch(batch="ghosts_toggle0576") public static void toggleDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="ghosts_ray",timeoutTicks=200)
    public static void TableAndWallOcclusionRemainReal(GameTestHelper h){var f=fixture(h);var p=f.player("ghost_ray",P);f.at(p,P,0,0,-17);var at=new Vec3(f.base(P).getX()+.5,f.base(P).getY()+.6,f.base(P).getZ()-19.5);p.lookAt(EntityAnchorArgument.Anchor.EYES,at);h.assertTrue(!GhostsSet.framed(p,at),"the table top occludes a body underneath even in an adjacent native block");var clear=p.getEyePosition().add(p.getLookAngle().scale(1));h.assertTrue(GhostsSet.framed(p,clear),"an unobstructed nearby point in the actual lens is usable");h.succeed();}
    @GameTest(template="empty",batch="ghosts_frames",timeoutTicks=200)
    public static void FramesAreBoundedNonceOwnedAndSingleUse(GameTestHelper h){var f=fixture(h);var p=f.player("ghost_frame",P);var peer=f.player("ghost_other",P);film(p,cam(p));var t=f.own(p,P);var nonce=UUID.randomUUID();t.putUUID("FrameNonce",nonce);t.putLong("FrameTick",p.level().getGameTime());t.putInt("FrameDay",1);t.putDouble("FrameX",p.getX());t.putDouble("FrameY",p.getY());t.putDouble("FrameZ",p.getZ());t.putFloat("FrameYaw",p.getYRot());t.putFloat("FramePitch",p.getXRot());save(f,p,t);h.assertTrue(!GhostsSet.receiveFrame(peer,nonce,new int[384])&&!GhostsSet.receiveFrame(p,nonce,new int[385]),"wrong sender and oversized frame are refused");h.assertTrue(GhostsSet.receiveFrame(p,nonce,new int[384])&&!GhostsSet.receiveFrame(p,nonce,new int[384]),"a valid native owner frame consumes its nonce once");f.reload();h.assertTrue(f.own(p,P).getList("FramesDay1",10).size()==1,"the bounded real frame survives native SavedData reload");h.succeed();}
    @GameTest(template="empty",batch="ghosts_cast",timeoutTicks=240)
    public static void WholeFamilyIsPrivateInteractableAndReusesBodies(GameTestHelper h){var f=fixture(h);var p=f.player("ghost_cast",P);var peer=f.player("ghost_cast2",P);lead(f,p,peer);h.runAtTickTime(30,()->{var ids=new HashSet<UUID>();for(int r:GhostsSet.ROLES){var a=actor(f,p,r);ids.add(a.getUUID());
        // 0.4.404: one cast on the set, the lead's, seen by both; the second camera has no overlapping family of its own.
        h.assertTrue(a.broadcastToPlayer(p)&&a.broadcastToPlayer(peer)&&GhostsCrew.castOf(peer.getUUID()).equals(p.getUUID()),"the lead's original cast is the one both readers track");
        h.assertTrue(f.in.getEntitiesOfClass(LiteraryActor.class,new AABB(Vec3.atLowerCornerOf(f.base(P).offset(-21,-5,-47)),Vec3.atLowerCornerOf(f.base(P).offset(22,13,1))),x->x.role()==r&&x.owner().filter(peer.getUUID()::equals).isPresent()).isEmpty(),"no second, overlapping body is staged for the second camera");}var m=actor(f,p,LiteraryActor.GHOST_MARJORIE);m.appearance(m.role(),GhostsSet.CRAWL);h.assertTrue(m.getBoundingBox().getYsize()<.7,"the native crawl body fits under the actual table");var t=f.own(p,P);GhostsSet.reader(p,f.base(P),t);for(int r:GhostsSet.ROLES)h.assertTrue(ids.contains(actor(f,p,r).getUUID()),"updates retain all six native identities");h.succeed();});}
    @GameTest(template="empty",batch="ghosts_legacy",timeoutTicks=200)
    public static void LegacyResolutionsAndQuotaSurvive(GameTestHelper h){var f=fixture(h);var p=f.player("ghost_legacy",P);var t=f.own(p,P);t.putBoolean("Completed",true);t.putBoolean("Ready",true);t.putString("Confession","The old, original account.");save(f,p,t);LiteraryVignettes.onArrive(p,P);h.assertTrue(f.own(p,P).getBoolean("Completed")&&f.own(p,P).getString("Confession").equals("The old, original account."),"earlier completed accounts remain exact");h.assertTrue(WitnessAccount.Story.values().length==WitnessPool.SOURCES&&WitnessAccount.REQUIRED==WitnessPool.REQUIRED&&P.kind()==LabyrinthPlace.Kind.MULTI_VISIT,"the filming source remains one multi-visit credit beside the new lake-house source");h.succeed();}
    @GameTest(template="empty",batch="ghosts_ending",timeoutTicks=2400)
    public static void OnlyAllFilmingDaysAndOwnFinalAccountResolve(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_end",P);f.source(p,P);var b=f.base(P);
        f.chunks.hold(f.in,new AABB(Vec3.atLowerCornerOf(b.offset(-21,-5,-47)),Vec3.atLowerCornerOf(b.offset(22,13,1))));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&GhostsSet.built(f.data(),b),"the actual cast and prop sections are loaded before completing the take")).thenExecute(()->{
            var t=f.own(p,P);t.putInt("FilmDay",7);t.putBoolean("DayDone",true);t.putString("Confession","I chose to keep looking at her mother.");GhostsSet.reader(p,b,t);
            h.assertTrue(!t.getBoolean("Ready"),"the last arrival and a confession do not replace the previous filming days");t.putInt("FilmedDays",127);GhostsSet.reader(p,b,t);save(f,p,t);
            h.assertTrue(t.getBoolean("Ready"),"all actual filming days make the personal account available");
            h.assertTrue(!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.GHOSTS_SET),"the completed personal account still has to be read");
            f.read(p,P,LiteraryRooms.ending(P));h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.GHOSTS_SET),"actual final native reading resolves this reader's existing source");
        }).thenSucceed();
    }
    @GameTest(template="empty",batch="ghosts_menu",timeoutTicks=240)
    public static void ReviewingTheCutKeepsItsNewNativeBookOpen(GameTestHelper h){var f=fixture(h);var p=f.player("ghost_menu",P);f.source(p,P);h.runAtTickTime(30,()->{var t=f.own(p,P);t.putBoolean("DayDone",true);save(f,p,t);var barry=actor(f,p,LiteraryActor.GHOST_PRODUCER);p.moveTo(barry.position().add(0,0,1));p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);LiteraryVignettes.talk(p,barry);h.assertTrue(Talk.choose(p,"Review the edited episode"),"the native conversation offers the completed cut");h.assertTrue(p.containerMenu instanceof LiteraryVignettes.Pages,"the conversation closes itself, leaving the new native edited episode open");h.succeed();});}
    @GameTest(template="empty",batch="ghosts_call_sheet",timeoutTicks=180)
    public static void CallSheetCollectionDoesNotRecallThePlainsPhotographIntoTheOpenReader(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_call_sheet",P);
        var photo=io.github.knaitoe.theoldesthouse.opening.NavidsonLetter.createSnapshot(f.in,NovelVignettes.plainPixels());
        net.minecraft.world.item.component.CustomData.update(DataComponents.CUSTOM_DATA,photo,t->{t.putUUID(NovelVignettes.PHOTO_OWNER,p.getUUID());t.putUUID(NovelVignettes.PHOTO_ID,UUID.randomUUID());});
        var own=NovelVignettes.personal(f.data(),p.getUUID());own.put("Photo",photo.save(p.registryAccess()));own.putLong("PhotoDay",io.github.knaitoe.theoldesthouse.house.HouseCalendar.today(p.server));NovelVignettes.save(f.data(),p.getUUID(),own);
        var chestAt=f.base(P).offset(-6,0,-7);f.in.setBlock(chestAt,Blocks.CHEST.defaultBlockState(),3);
        var chest=(net.minecraft.world.level.block.entity.ChestBlockEntity)f.in.getBlockEntity(chestAt);chest.setItem(0,photo.copy());
        f.click(p,P,new BlockPos(-6,0,-7));p.getInventory().selected=1;f.click(p,P,LiteraryRooms.source(P));
        h.assertTrue(p.containerMenu instanceof LiteraryVignettes.Pages,"the actual call-sheet surface opens its own native reader");
        var menu=(LiteraryVignettes.Pages)p.containerMenu;var paper=menu.original();
        h.assertTrue(paper.is(Items.WRITTEN_BOOK)&&paper.get(DataComponents.WRITTEN_BOOK_CONTENT).title().raw().equals("Call sheet"),"the open original is the producer's call sheet");
        // 0.4.830: the morning comes as it does when the night is ended with /time set day, which takes the world's own count of days back.
        for(long hour:new long[]{18000,1000}){p.server.overworld().setDayTime(hour);io.github.knaitoe.theoldesthouse.house.HouseCalendar.today(p.server);}
        h.runAfterDelay(25,()->{
            h.assertTrue(p.containerMenu==menu&&ItemStack.matches(chest.getItem(0),photo)&&p.getInventory().countItem(Items.FILLED_MAP)==0,"a due morning recall waits while the reader is open instead of intruding on paper collection");
            h.assertTrue(menu.clickMenuButton(p,3)&&!menu.clickMenuButton(p,3),"taking the call sheet yields its finite original exactly once");
            h.assertTrue(p.getInventory().items.stream().anyMatch(s->ItemStack.matches(s,paper)),"the exact call-sheet stack reaches the reader's inventory");
            h.assertTrue(ItemStack.matches(p.getMainHandItem(),paper),"the collected call sheet occupies the selected empty hand before any unrelated recall");
            p.closeContainer();
        });
        h.runAfterDelay(65,()->{
            h.assertTrue(chest.getItem(0).isEmpty()&&p.getInventory().countItem(Items.FILLED_MAP)==1,"after the reader closes, the same photograph is recalled from storage once");
            h.assertTrue(p.getInventory().items.stream().anyMatch(s->ItemStack.matches(s,paper))&&p.getInventory().items.stream().anyMatch(s->ItemStack.matches(s,photo)),"the call sheet and photograph remain distinct exact originals");
            h.assertTrue(ItemStack.matches(p.getMainHandItem(),paper),"the photograph's later return does not replace the collected call sheet in the hand");
            f.reload();f.click(p,P,LiteraryRooms.source(P));
            h.assertTrue(ItemStack.matches(((LiteraryVignettes.Pages)p.containerMenu).original(),paper)&&!p.containerMenu.clickMenuButton(p,3),"reload preserves the call sheet and its finite collection independently of the returning photo");h.succeed();
        });
    }
    @GameTest(template="empty",batch="ghosts_crawl",timeoutTicks=2400)
    public static void DinnerCrawlAndFittingsUseNativeClearance(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_crawl",P);f.source(p,P);
        h.startSequence().thenIdle(30).thenExecute(()->{var own=f.own(p,P);own.putInt("FilmDay",2);own.putInt("ShotClock",515);own.putBoolean("CastPlaced",false);own.putBoolean("Rolling",true);f.at(p,P,0,0,-17);save(f,p,own);})
        .thenWaitUntil(()->{var m=actor(f,p,LiteraryActor.GHOST_MARJORIE);h.assertTrue(Math.abs(m.getX()-f.base(P).getX()-.6)<.3&&Math.abs(m.getZ()-f.base(P).getZ()+19.5)<.3,"the original body crawls into the table through actual native ticks: "+m.position());})
        .thenExecute(()->{var m=actor(f,p,LiteraryActor.GHOST_MARJORIE);h.assertTrue(m.getBoundingBox().maxY<f.base(P).getY()+.9375,"the crawl collision body stays below the continuous tabletop");h.assertTrue(f.in.getBlockState(f.base(P).offset(0,0,-20)).getValue(GhostsSetBlock.KIND)==GhostsSetBlock.Kind.BOLTS,"the fittings retain a real tabletop");}).thenSucceed();
    }
    @GameTest(template="empty",batch="ghosts_pickup",timeoutTicks=2400)
    public static void SistersClimbBothRealStairsWithoutAdvancingTheTake(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_pickup",P);f.source(p,P);
        h.startSequence().thenIdle(30).thenExecute(()->{var own=f.own(p,P);own.putInt("FilmDay",4);own.putInt("ShotClock",565);own.putBoolean("CastPlaced",false);own.putBoolean("Rolling",true);f.at(p,P,5,-4,-20);save(f,p,own);})
        .thenWaitUntil(()->h.assertTrue(GhostsSet.pickupReady(f.own(p,P)),"both sisters finish their actual native stair route"))
        .thenExecute(()->{var own=f.own(p,P);for(int i=0;i<2;i++){var a=actor(f,p,GhostsSet.ROLES[i]);h.assertTrue(a.getY()>=f.base(P).getY()+4.9,"the original sister used both staircases: "+a.position());}h.assertTrue(own.getInt("ShotClock")==570&&!own.getBoolean("Rolling"),"walking the pickup does not consume filming time");h.assertTrue(actor(f,p,LiteraryActor.GHOST_PLAYHOUSE).phase()==0,"the private playhouse waits intact for the explicit next take");}).thenSucceed();
    }
    @GameTest(template="empty",batch="ghosts_lead",timeoutTicks=200)
    public static void TheLongestCentredSubjectChangesTheBroadcastStory(GameTestHelper h){var a=new CompoundTag();var l=new CompoundTag();l.putInt("Frames_Marjorie",40);l.putInt("Frames_Sarah",40);l.putInt("LeadTicks_Sarah",30);a.put("FilmLog2",l);String first=words(GhostsSet.edit("reader",a,2,false));l.putInt("LeadTicks_Marjorie",60);a.put("FilmLog2",l);String second=words(GhostsSet.edit("reader",a,2,false));h.assertTrue(first.contains("worry about the doctors")&&second.contains("possession story")&&!first.equals(second),"centring a different face changes the production's lead, even when both appear in the footage");h.succeed();}
    /** 0.4.329 (owner: "You've got the bandage set for the rest of the days right?"): John's hand is hurt from the cut on day 2 to the last day. */
    @GameTest(template="empty",batch="ghosts_lead",timeoutTicks=200)
    public static void johnsHandStaysHurtFromTheCutToTheLastDay(GameTestHelper h){
        var own=new CompoundTag();own.putInt("FilmDay",1);h.assertTrue(!GhostsSet.johnHurt(own),"his hand is whole on the first day");
        own.putInt("FilmDay",2);own.putInt("ShotClock",500);h.assertTrue(!GhostsSet.johnHurt(own),"and on day 2 before supper");
        own.putInt("ShotClock",880);h.assertTrue(GhostsSet.johnHurt(own),"cut at supper");
        own.putInt("ShotClock",0);own.putBoolean("DayDone",true);h.assertTrue(GhostsSet.johnHurt(own),"and still cut once day 2's take is over");
        for(int d=3;d<=GhostsSet.DAYS;d++){var later=new CompoundTag();later.putInt("FilmDay",d);h.assertTrue(GhostsSet.johnHurt(later),"bandaged on day "+d);}
        h.succeed();
    }
    /** 0.4.242 (owner: "cut recording dialogue from the seventh day"): nothing anyone says on the last day is about filming. */
    @GameTest(template="empty",batch="ghosts_lead",timeoutTicks=200)
    public static void theLastDayHasNoTalkOfFilming(GameTestHelper h){
        var filming=java.util.regex.Pattern.compile("(?i)\\b(film|filming|camera|shoot|shot|roll|rolling|frame|tape|episode|the take|footage|rushes|in the can|reconstruct)");
        var own=new CompoundTag();own.putInt("FilmDay",GhostsSet.DAYS);own.putBoolean("Filming0485",true);own.putInt("AcceptedScene131",GhostsSet.DAYS*2);
        var said=new ArrayList<String>(GhostsSet.script(GhostsSet.DAYS));
        for(int n=0;n<8;n++)said.add(GhostsSet.idleLine(own,n));
        for(int i=0;i<6;i++)for(int n=0;n<4;n++)said.add(GhostsConversations.line(own,i));
        said.add(GhostsSet.callOver(own));own.putBoolean("DayDone",true);said.add(GhostsSet.callOver(own));
        for(var line:said)h.assertFalse(filming.matcher(line).find(),"day seven talks about filming: "+line);
        h.assertTrue(java.util.stream.IntStream.range(1,GhostsSet.DAYS).anyMatch(d->GhostsSet.script(d).stream().anyMatch(line->filming.matcher(line).find())),"the earlier scripted takes still contain production dialogue");
        h.succeed();
    }
    /** 0.4.242 (run 1398, the live proof): out of the bed she lies in on day six and across the room, no tick carries her more than a step. */
    @GameTest(template="empty",batch="ghosts_bed_walk",timeoutTicks=2400)
    public static void daySixWalkFromTheBedHasNoSingleTickJump(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_bed_walk",P);f.source(p,P);final Vec3[] prev={null};final int[] pose={-1};final double[] most={0};
        h.startSequence().thenIdle(30).thenExecute(()->{
            var own=f.own(p,P);own.putInt("FilmDay",6);own.putInt("ShotClock",590);own.putBoolean("CastPlaced",false);own.putBoolean("Rolling",true);own.putBoolean("DayDone",false);f.at(p,P,-4.5,5,-19.5);film(p,cam(p));save(f,p,own);
        }).thenWaitUntil(()->{var own=f.own(p,P);
            if(own.getBoolean("CastPlaced")){var m=actor(f,p,LiteraryActor.GHOST_MARJORIE);
                if(prev[0]!=null&&pose[0]==GhostsSet.STAND&&m.phase()==GhostsSet.STAND)most[0]=Math.max(most[0],m.position().distanceTo(prev[0]));
                prev[0]=m.position();pose[0]=m.phase();}
            h.assertTrue(most[0]<.151,"a single tick carried her "+most[0]);
            h.assertTrue(own.getInt("JumpApproach0495")>=4,"she is out of the bed and across the room: "+status(f,p));}).thenSucceed();
    }
    @GameTest(template="empty",batch="ghosts_full_take",timeoutTicks=12000)
    public static void SevenActualTakesReachThePrivateCollapseMechanismAndHeldJump(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_full_take",P);f.source(p,P);var b=f.base(P);
        f.chunks.hold(f.in,new AABB(Vec3.atLowerCornerOf(b.offset(-21,-5,-47)),Vec3.atLowerCornerOf(b.offset(22,13,1))));
        int[] started={0};var identities=new HashSet<UUID>();
        h.onEachTick(()->{
            if(p.server.getTickCount()%1000==0)TheOldestHouse.LOGGER.info("GHOSTS FULL TAKE: {}",status(f,p));if(!f.chunks.ready()||!GhostsSet.built(f.data(),b))return;var world=LiteraryVignettes.shared(f.data(),P);for(String name:GhostsSet.PEOPLE)if(!world.hasUUID("Film"+name+"_"+p.getUUID()))return;var own=f.own(p,P);int day=own.getInt("FilmDay");
            if(started[0]!=day){double[] at=switch(day){case 3,5,6->new double[]{-4,5,-19};case 4->new double[]{5,-4,-20};default->new double[]{-4,0,-15};};f.at(p,P,at[0],at[1],at[2]);h.assertTrue(GhostsSet.start(p,own),"each take starts through its actual owner/source gate");save(f,p,own);started[0]=day;for(int role:GhostsSet.ROLES)identities.add(actor(f,p,role).getUUID());}
            if(day==4&&own.getBoolean("BedroomPickup")&&GhostsSet.pickupReady(own)&&!own.getBoolean("Rolling")&&!own.getBoolean("DayDone")){f.at(p,P,6,5,-19);GhostsSet.start(p,own);save(f,p,own);}
            // This is explicit camera-position setup; the original body still walks and leaps through native ticks.
            if(day==6&&own.getInt("ShotClock")>=600&&!own.getBoolean("JumpFrozen0488"))f.at(p,P,3.5,5,-11.5);
            if(!own.getBoolean("DayDone")||LabyrinthDoors.isBusy(p))return;
            h.assertTrue(own.getInt("ShotClock")>=GhostsSet.LENGTH[day-1],"the occupied day reaches its final beat");
            if(day==4)h.assertTrue(actor(f,p,LiteraryActor.GHOST_PLAYHOUSE).phase()==2,"the original cardboard body really collapses");
            if(day==6){var m=actor(f,p,LiteraryActor.GHOST_MARJORIE);h.assertTrue(own.getBoolean("JumpFrozen0488")&&own.getBoolean("JumpEject0488")&&m.phase()==GhostsSet.LEAP&&m.getY()>b.getY()+6&&m.getZ()>b.getZ()-9,"the same body cleared the landing banister before its held cut: "+m.position());}
            for(int role:GhostsSet.ROLES)h.assertTrue(identities.contains(actor(f,p,role).getUUID()),"every day retains the original cast identity");
            if(day==7){h.assertTrue(own.getInt("FilmedDays")==127,"seven native-timed takes preserve all seven personal day records");h.succeed();return;}
            GhostsSet.depart(p);f.at(p,P,0,0,2);f.arrive(p,P);
        });
    }
    @GameTest(template="empty",batch="ghosts_frozen_return",timeoutTicks=2400)
    public static void HeldJumpTurnsOnlyItsOriginalHeadAndReturnsThroughTheSavedVisit(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_jump",P);var peer=f.player("ghost_jump_peer",P);lead(f,p,peer);f.source(p,P);
        final Vec3[] body={null};final UUID[] original={null};final float[] startHead={0};final CompoundTag[] peerBefore={null};
        var back=Vec3.atBottomCenterOf(f.base(P).offset(0,0,40));var returned=back.add(0,0,1);
        h.startSequence().thenIdle(30).thenExecute(()->{
            var own=f.own(p,P);own.putInt("FilmDay",6);own.putInt("ShotClock",715);own.putBoolean("CastPlaced",false);own.putBoolean("Rolling",true);own.putBoolean("DayDone",false);f.at(p,P,-4,5,-19);film(p,cam(p));
            save(f,p,own);peerBefore[0]=f.own(peer,P).copy();
        }).thenWaitUntil(()->{var own=f.own(p,P);if(!own.getBoolean("JumpFrozen0488"))f.at(p,P,3.5,5,-11.5);h.assertTrue(own.getBoolean("JumpFrozen0488"),"the original body reaches its native landing leap before freezing: "+status(f,p));}).thenExecute(()->{
            var own=f.own(p,P);var m=actor(f,p,LiteraryActor.GHOST_MARJORIE);body[0]=m.position();original[0]=m.getUUID();startHead[0]=m.getYHeadRot();
            h.assertTrue(m.phase()==GhostsSet.LEAP&&m.getY()>f.base(P).getY()+6&&m.getZ()>f.base(P).getZ()-9&&!own.getBoolean("DayDone"),"the held original has cleared the real native banister");
            save(f,p,own);f.reload();own=f.own(p,P);GhostsSet.arrive(p,own);save(f,p,own);h.assertTrue(own.getBoolean("JumpFrozen0488")&&own.getInt("ShotClock")==720,"an interrupted arrival and SavedData reload keep the held jump instead of launching it again");
            f.data().pushReturn(p.getUUID(),new LabyrinthData.Waypoint(f.in.dimension(),back,0,true));
        }).thenIdle(45).thenExecute(()->{
            var own=f.own(p,P);var m=actor(f,p,LiteraryActor.GHOST_MARJORIE);
            h.assertTrue(m.getUUID().equals(original[0])&&m.position().distanceToSqr(body[0])<.000001&&m.getDeltaMovement().lengthSqr()<.000001,"native ticks retain the same motionless midair body");
            h.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees(m.getYHeadRot()-startHead[0]))>10&&!own.getBoolean("DayDone"),"the head turns toward its reader's camera before the three-second hold ends");
            // 0.4.404: the other reader on the set is a second camera on this take and is held with it (GhostsCrew).
            h.assertTrue(own.getCompound("FilmLog6").getInt("Frames_FrozenLeap")>=20&&f.own(peer,P).getInt("FilmDay")==6&&f.own(peer,P).getBoolean("JumpFrozen0488"),"the owned lens records its held view, and the second camera follows the lead's day six");
        }).thenWaitUntil(()->{
            var t=f.own(p,P);h.assertTrue(!LabyrinthDoors.isBusy(p)&&!LiteraryVignettes.inside(p,P)&&f.data().returnDepth(p.getUUID())==0,"the authored cut completes the native saved return: clock="+t.getInt("ShotClock")+", done="+t.getBoolean("DayDone")+", eject="+t.getBoolean("JumpEject0488")+", busy="+LabyrinthDoors.isBusy(p)+", depth="+f.data().returnDepth(p.getUUID())+", pos="+p.position()+", place="+LabyrinthPlaces.placeAt(f.origin,p.blockPosition()));
        }).thenExecute(()->{
            h.assertTrue(p.position().distanceToSqr(returned)<.01&&f.own(p,P).getBoolean("FilmDoorExit")&&f.own(p,P).getInt("FilmDay")==6,"the cut returns beside the saved prior door without carrying its upstairs offset and leaves the following day unstarted");
            h.assertTrue(f.in.getEntity(original[0])!=null&&!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.GHOSTS_SET),"the same original body survives and the cut alone grants no ending");
            f.arrive(p,P);h.assertTrue(f.own(p,P).getInt("FilmDay")==7&&!f.own(p,P).getBoolean("JumpFrozen0488")&&(f.own(peer,P).getInt("FilmedDays")&(1<<5))!=0,"a later actual arrival admits this reader to day seven; the second camera filmed day six beside them");
        }).thenSucceed();
    }
    private static void close(){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="ghosts_days") public static void daysDone(ServerLevel l){close();}
    /** 0.4.553: the bed walk leaves its set and its reader's cast standing for the next batch unless it closes, as every other set batch does. */
    @AfterBatch(batch="ghosts_bed_walk") public static void bedWalkDone(ServerLevel l){close();}
    @AfterBatch(batch="ghosts_lens") public static void lensDone(ServerLevel l){close();}
    @AfterBatch(batch="ghosts_ray") public static void rayDone(ServerLevel l){close();}
    @AfterBatch(batch="ghosts_frames") public static void framesDone(ServerLevel l){close();}
    @AfterBatch(batch="ghosts_cast") public static void castDone(ServerLevel l){close();}
    @AfterBatch(batch="ghosts_legacy") public static void legacyDone(ServerLevel l){close();}
    @AfterBatch(batch="ghosts_ending") public static void endingDone(ServerLevel l){close();}
    @AfterBatch(batch="ghosts_menu") public static void menuDone(ServerLevel l){close();}
    @AfterBatch(batch="ghosts_call_sheet") public static void callSheetDone(ServerLevel l){close();}
    @AfterBatch(batch="ghosts_crawl") public static void crawlDone(ServerLevel l){close();}
    @AfterBatch(batch="ghosts_pickup") public static void pickupDone(ServerLevel l){close();}
    @AfterBatch(batch="ghosts_full_take") public static void fullTakeDone(ServerLevel l){close();}
    @AfterBatch(batch="ghosts_frozen_return") public static void frozenReturnDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="ghosts_furniture0488",timeoutTicks=240)
    public static void RealCaseLidsFinitePaperAndLampSwitchesLeavePeerDaysIndependent(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_fittings",P);var peer=f.player("ghost_fittings_peer",P);var b=f.base(P);var at=b.offset(9,0,-11);
        h.runAfterDelay(30,()->{
            var box=(GhostsCaseBlockEntity)f.in.getBlockEntity(at);h.assertTrue(box!=null&&box.getContainerSize()==9&&box.isEmpty(),"the physical camera case is an empty native nine-slot container");
            var original=new ItemStack(Items.PAPER,3);original.set(DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("The original camera notes"));box.setItem(0,original.copy());
            for(var reader:List.of(p,peer)){reader.moveTo(at.getCenter().add(0,0,1.5));reader.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);reader.gameMode.useItemOn(reader,f.in,reader.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),Direction.SOUTH,at,false));h.assertTrue(reader.containerMenu instanceof net.minecraft.world.inventory.ChestMenu,"native case use opens the real container");}
            h.assertTrue(f.in.getBlockState(at).getValue(GhostsCaseBlock.OPEN),"the first real opener raises the native case lid");p.closeContainer();h.assertTrue(f.in.getBlockState(at).getValue(GhostsCaseBlock.OPEN),"one reader closing does not shut the case on its remaining peer");peer.containerMenu.quickMoveStack(peer,0);peer.closeContainer();h.assertTrue(!f.in.getBlockState(at).getValue(GhostsCaseBlock.OPEN)&&box.isEmpty()&&peer.getInventory().items.stream().anyMatch(s->ItemStack.matches(s,original)),"the last closer shuts the lid and the exact three original papers transfer once");
            var saved=box.saveWithFullMetadata(f.in.registryAccess());box.loadWithComponents(saved,f.in.registryAccess());h.assertTrue(box.isEmpty(),"a native block-entity reload does not refill the case");
            f.click(p,P,new BlockPos(-8,3,-23));h.assertTrue(f.in.getBlockState(b.offset(-8,3,-23)).getValue(GhostsSetBlock.KIND)==GhostsSetBlock.Kind.LAMP_OFF&&f.in.getBlockState(b.offset(-8,3,-23)).getLightEmission(f.in,b.offset(-8,3,-23))==0,"the actual shared lamp switch removes its native emitted light");f.click(p,P,new BlockPos(-8,3,-23));h.assertTrue(f.in.getBlockState(b.offset(-8,3,-23)).getValue(GhostsSetBlock.KIND)==GhostsSetBlock.Kind.LAMP,"the same fitting switches back on");
            f.click(p,P,new BlockPos(-10,6,-25));h.assertTrue(p.containerMenu instanceof LiteraryVignettes.Pages,"the sisters' supported book stack opens its finite native paper");var paper=((LiteraryVignettes.Pages)p.containerMenu).original();h.assertTrue(p.containerMenu.clickMenuButton(p,3)&&!p.containerMenu.clickMenuButton(p,3),"that stack gives its exact personal original only once");p.closeContainer();f.reload();f.click(p,P,new BlockPos(-10,6,-25));h.assertTrue(ItemStack.matches(((LiteraryVignettes.Pages)p.containerMenu).original(),paper)&&!p.containerMenu.clickMenuButton(p,3),"the same original and its collection persist through native SavedData reload");p.closeContainer();
            var plate=b.offset(0,1,-18);var physical=f.in.getBlockState(plate);var mine=f.own(p,P);mine.putInt("FilmDay",6);save(f,p,mine);h.assertTrue(GhostsSetBlock.meal(mine.getInt("FilmDay"))==GhostsSetBlock.Kind.MEAL_POTATOES&&GhostsSetBlock.meal(f.own(peer,P).getInt("FilmDay"))==GhostsSetBlock.Kind.MEAL_STEW&&f.in.getBlockState(plate).equals(physical),"the readers' different meal days never rewrite a shared physical plate");h.assertTrue(GhostsSetBlock.meal(2)==GhostsSetBlock.Kind.MEAL_SPAGHETTI&&GhostsSetBlock.meal(7)==GhostsSetBlock.Kind.MEAL_SPAGHETTI&&GhostsSetBlock.meal(7,true)==GhostsSetBlock.Kind.MEAL_SPAGHETTI_PLAIN&&GhostsSetBlock.meal(2,true)==GhostsSetBlock.Kind.MEAL_SPAGHETTI_PLAIN&&!mine.getBoolean("Ready")&&WitnessAccount.count(f.data(),p.getUUID())==0,"both canonical spaghetti meals remain and decor grants no ending");h.succeed();
        });
    }
    @AfterBatch(batch="ghosts_furniture0488") public static void furnitureDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="ghosts_recorded_review0488",timeoutTicks=200)
    public static void EveryDayReviewsOnlyItsActualRecordedSubjects(GameTestHelper h){
        String[] first={"Marjorie","UnderTable","Handholds","PrivateConfession","Evaluation","DrawerMechanism","DinnerMouth"};
        String[] second={"Merry","InjuredHand","Threat","Playhouse","MotherObjection","FrozenLeap","MerryDeparture"};
        String[] omitted={"marjorie's interview","beneath the table","damaged plaster","put down","answers are placed","mechanism","messy mouth"};
        var own=new CompoundTag();var prior=new HashSet<String>();
        for(int day=1;day<=7;day++)for(boolean raw:new boolean[]{false,true}){
            var log=new CompoundTag();log.putInt("Frames_"+first[day-1],40);own.put("FilmLog"+day,log);
            String a=words(GhostsSet.edit("reader",own,day,raw));log=new CompoundTag();log.putInt("Frames_"+second[day-1],40);own.put("FilmLog"+day,log);
            String b=words(GhostsSet.edit("reader",own,day,raw));h.assertTrue(!a.equals(b),"recording a different subject changes that day's actual "+(raw?"log":"cut")+", day "+day);
            h.assertTrue(!b.toLowerCase(Locale.ROOT).contains(omitted[day-1]),"an unrecorded subject never appears in the other summary, day "+day+": "+b);
            h.assertTrue(prior.add(b),"each day has distinct subject-specific review language");
        }
        own.putInt("FilmDay",7);var log=new CompoundTag();log.putInt("Frames_MerryDeparture",19);own.put("FilmLog7",log);
        h.assertTrue(!words(GhostsSet.edit("reader",own,7,true)).contains("walks through the front door"),"an unusably brief glimpse does not fabricate a recorded departure");h.succeed();
    }
    @GameTest(template="empty",batch="ghosts_conversations0488",timeoutTicks=200)
    public static void AllSixSpeakersChangeEachDayAndKeepTheirOwnConversationCursor(GameTestHelper h){
        for(int speaker=0;speaker<6;speaker++){
            var seen=new HashSet<String>();var own=new CompoundTag();var peer=new CompoundTag();
            for(int day=1;day<=7;day++){own.putInt("FilmDay",day);peer.putInt("FilmDay",day);String first=GhostsConversations.line(own,speaker),next=GhostsConversations.line(own,speaker);
                h.assertTrue(seen.add(first)&&seen.add(next),"each actual speaker has new conversation on each day, role "+speaker+", day "+day);
                h.assertTrue(GhostsConversations.line(peer,speaker).equals(first),"one reader's conversation does not advance a peer's cursor");
                var saved=own.copy();String following=GhostsConversations.line(own,speaker);h.assertTrue(GhostsConversations.line(saved,speaker).equals(following),"the saved native tag retains the speaker's current dialogue cursor, whatever the pool length");
            }
        }h.succeed();
    }
    @GameTest(template="empty",batch="ghosts_final_death0488",timeoutTicks=2400)
    public static void PoisoningUnfoldsOnTheOriginalFamilyAndMerryWalksOutAfterTheirDeaths(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_final_death",P);var peer=f.player("ghost_final_peer",P);lead(f,p,peer);f.source(p,P);var ids=new HashMap<Integer,UUID>();
        // Wait for the set and its cast rather than a fixed thirty ticks: on a loaded runner the originals were not staged yet.
        h.startSequence().thenIdle(30).thenWaitUntil(()->{
            var own=f.own(p,P);own.putInt("FilmDay",7);own.putInt("ShotClock",295);own.putBoolean("CastPlaced",false);own.putBoolean("Rolling",true);f.at(p,P,-4,0,-15);GhostsSet.reader(p,f.base(P),own);save(f,p,own);
            for(int role:GhostsSet.ROLES)ids.put(role,actor(f,p,role).getUUID());h.assertTrue(actor(f,p,LiteraryActor.GHOST_MERRY).getMainHandItem().is(Items.PAPER)&&actor(f,p,LiteraryActor.GHOST_MERRY).speaking()==0,"Merry holds an actual written card without speaking at supper");h.assertTrue(actor(f,p,LiteraryActor.GHOST_MARJORIE).phase()==GhostsSet.EATING,"Marjorie eats and teases before the poison takes effect");
        }).thenWaitUntil(()->{var own=f.own(p,P);h.assertTrue(own.getInt("CrewExit0490_4")>=5&&own.getInt("CrewExit0490_5")>=5,"the original crew walk their full native exit route before poisoning");}).thenExecute(()->{
            var own=f.own(p,P);h.assertTrue(actor(f,p,LiteraryActor.GHOST_PRODUCER).getZ()>f.base(P).getZ()-9&&actor(f,p,LiteraryActor.GHOST_PRIEST).getZ()>f.base(P).getZ()-9,"both original crew bodies are beyond the occupied room");own.putInt("ShotClock",475);GhostsSet.reader(p,f.base(P),own);h.assertTrue(actor(f,p,LiteraryActor.GHOST_MERRY).getMainHandItem().getHoverName().getString().equals("WHY?")&&actor(f,p,LiteraryActor.GHOST_MERRY).speaking()==0,"her question about her sister eating is written, with no speaking animation");own.putInt("ShotClock",625);GhostsSet.reader(p,f.base(P),own);h.assertTrue(actor(f,p,LiteraryActor.GHOST_MARJORIE).phase()==GhostsSet.CHOKING&&actor(f,p,LiteraryActor.GHOST_JOHN).phase()==GhostsSet.EATING,"the original family has distinct death onset times");own.putInt("ShotClock",855);GhostsSet.reader(p,f.base(P),own);save(f,p,own);f.reload();
            for(int role:new int[]{LiteraryActor.GHOST_MARJORIE,LiteraryActor.GHOST_JOHN,LiteraryActor.GHOST_SARAH})h.assertTrue(actor(f,p,role).phase()==GhostsSet.DEAD,"each original reaches its leaking, still death pose");
        }).thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("MerryLeft0488"),"the surviving original walks through the actual front door in native time")).thenExecute(()->{
            var own=f.own(p,P);var merry=actor(f,p,LiteraryActor.GHOST_MERRY);h.assertTrue(merry.getZ()>f.base(P).getZ()-11&&merry.phase()==GhostsSet.STAND,"Merry is beyond the door");for(int role:GhostsSet.ROLES)h.assertTrue(ids.get(role).equals(actor(f,p,role).getUUID()),"every original identity survives poisoning and departure");var position=merry.position();save(f,p,own);f.reload();GhostsSet.reader(p,f.base(P),f.own(p,P));h.assertTrue(merry.position().equals(position),"reload does not reseat Merry beside the bodies");h.assertTrue(f.own(peer,P).getInt("FilmDay")==7&&GhostsCrew.castOf(peer.getUUID()).equals(p.getUUID())&&!own.getBoolean("Ready"),"the second camera is on the lead's last day, and the seven-day account gate stays closed");
        }).thenSucceed();
    }
    @AfterBatch(batch="ghosts_final_death0488") public static void finalDeathDone(ServerLevel l){close();}
    /**
     * 0.4.325 (owner: "the story reads that merry runs to the basement right? Maybe have her interact with the basement effigy in some
     * way"; "Merry will need dialogue if the player tries to interact with her in the basement"): after the others are still, Merry
     * gets up with the empty jar, goes down the actual basement stair to the cross, sets the jar down in front of it and sits on the
     * floor, answers a reader who talks to her there, then goes back up and out of the front door. The jar stays.
     */
    @GameTest(template="empty",batch="ghosts_merry_basement325",timeoutTicks=4000)
    public static void merryTakesTheEmptyJarDownToTheCrossSitsThereAndTalksThenLeaves(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_basement",P);var peer=f.player("basement_peer",P);
        f.source(p,P);f.source(peer,P);lead(f,p,peer);var b=f.base(P);
        h.startSequence().thenIdle(30).thenWaitUntil(()->{
            var own=f.own(p,P);own.putInt("FilmDay",7);own.putInt("ShotClock",295);own.putBoolean("CastPlaced",false);own.putBoolean("Rolling",true);f.at(p,P,-4,0,-15);GhostsSet.reader(p,b,own);save(f,p,own);
            h.assertTrue(actor(f,p,LiteraryActor.GHOST_MERRY)!=null,"the last day's cast is placed");
        }).thenWaitUntil(()->{var own=f.own(p,P);h.assertTrue(own.getInt("CrewExit0490_4")>=5&&own.getInt("CrewExit0490_5")>=5,"the crew leave before supper");}).thenExecute(()->{
            var own=f.own(p,P);own.putInt("ShotClock",855);GhostsSet.reader(p,b,own);save(f,p,own);
        }).thenWaitUntil(()->{var merry=actor(f,p,LiteraryActor.GHOST_MERRY);h.assertTrue(merry.getMainHandItem().is(Items.GLASS_BOTTLE)&&merry.phase()==GhostsSet.STAND&&merry.getY()<b.getY()+.1,"she gets up off her chair onto the floor with the empty jar: phase "+merry.phase()+" y "+(merry.getY()-b.getY()));})
          .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("MerryExitStep0488")>=12,"she walks down the actual basement stair: step "+f.own(p,P).getInt("MerryExitStep0488")+" at "+actor(f,p,LiteraryActor.GHOST_MERRY).position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(b))))
          .thenExecute(()->{
            var merry=actor(f,p,LiteraryActor.GHOST_MERRY);h.assertTrue(merry.getY()<b.getY()-3.5,"she is down on the basement floor");
            f.at(p,P,7,-4,-20);f.at(peer,P,7.5,-4,-20);
            h.assertTrue(GhostsCrew.castOf(peer.getUUID()).equals(p.getUUID()),"both readers can talk to the original Merry");
            var second=f.own(peer,P);GhostsSet.reader(peer,b,second);save(f,peer,second);
            LiteraryVignettes.talk(peer,merry);
            second=f.own(peer,P);GhostsSet.reader(peer,b,second);save(f,peer,second);
            LiteraryVignettes.talk(peer,merry);LiteraryVignettes.talk(p,merry);
            h.assertTrue(f.own(peer,P).getInt("MerryLineA0325")==2&&f.own(p,P).getInt("MerryLineA0325")==1&&!f.own(p,P).getBoolean(GhostsSet.MERRY_JAR),"the second reader's replies advance across a crew sync, and the lead starts their own conversation");
        }).thenWaitUntil(()->{var merry=actor(f,p,LiteraryActor.GHOST_MERRY);h.assertTrue(merry.phase()==GhostsSet.FLOOR&&f.own(p,P).getBoolean(GhostsSet.MERRY_JAR),"she sets the jar down at the cross and sits on the floor: phase "+merry.phase()+" step "+f.own(p,P).getInt("MerryExitStep0488"));})
          .thenExecute(()->{
            var merry=actor(f,p,LiteraryActor.GHOST_MERRY);var at=merry.position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(b));
            h.assertTrue(merry.getMainHandItem().isEmpty()&&Math.abs(at.x-5.5)<.35&&Math.abs(at.z+22.2)<.35&&Math.abs(at.y+4)<.1,"she sits at the cross, the jar out of her hand: "+at);
            LiteraryVignettes.talk(p,merry);LiteraryVignettes.talk(p,merry);
            var second=f.own(peer,P);GhostsSet.reader(peer,b,second);save(f,peer,second);
            LiteraryVignettes.talk(peer,merry);
            h.assertTrue(f.own(p,P).getInt("MerryLineB0325")==2&&f.own(peer,P).getInt("MerryLineB0325")==1,"each reader gets their own replies after the shared jar placement");
            film(p,cam(p));p.lookAt(EntityAnchorArgument.Anchor.EYES,merry.getEyePosition());
            h.assertTrue(GhostsSet.framed(p,merry.getEyePosition()),"the lead can frame Merry seated at the cross");
        }).thenWaitUntil(()->h.assertTrue(f.own(p,P).getCompound("FilmLog7").getInt("Frames_MerryAtCross")>=20,"the lead's lens holds the basement shot"))
          .thenExecute(()->{
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            f.at(peer,P,1.5,0,-1.5);peer.lookAt(EntityAnchorArgument.Anchor.EYES,Vec3.atLowerCornerOf(b).add(1.5,1.5,-8.5));film(peer,cam(peer));
        }).thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("MerryLeft0488"),"after sitting a while she goes back up and out of the front door: step "+f.own(p,P).getInt("MerryExitStep0488")))
          .thenExecute(()->{
            var own=f.own(p,P);h.assertTrue(own.getBoolean(GhostsSet.MERRY_JAR)&&GhostsLore.account(own).contains("empty jar"),"the empty jar stays in front of the cross and the account says so");
            String basement=words(GhostsSet.edit(p,own,7,true)),hall=words(GhostsSet.edit(peer,f.own(peer,P),7,true));
            h.assertTrue(basement.contains("Merry sitting on the basement floor beside the cross.")&&!basement.contains("front door")&&!basement.contains("Merry's questions at the last supper"),"the lead's basement footage stays a basement shot: "+basement);
            h.assertTrue(hall.contains("Merry walking toward the front door.")&&!hall.contains("basement floor beside the cross"),"the second camera independently records her final walk in the hall: "+hall);
          })
          .thenSucceed();
    }
    @AfterBatch(batch="ghosts_merry_basement325") public static void merryBasementDone(ServerLevel l){GhostsCrew.clearAll();close();}
    /**
     * 0.4.172 (owner: "add a command to trigger specific film days for testing"; "improve Marjorie's crawl into and destruction
     * of the cardboard box"): the shortcut starts day four at the upstairs pickup without filming the days before it, and in
     * native time Marjorie crawls in through the house's doorway, the house bulges round her, splits as she rises with her
     * arms up, and she sinks back down on all fours among the card; the tearing is heard.
     */
    @GameTest(template="empty",batch="ghosts_box04172",timeoutTicks=2400)
    public static void aFilmDayShortcutStartsThePickupAndMarjorieCrawlsIntoTheBoxAndTearsItOpen(GameTestHelper h){
        var f=fixture(h);var p=f.player("ghost_box",P);f.source(p,P);var b=f.base(P);
        f.chunks.hold(f.in,new AABB(Vec3.atLowerCornerOf(b.offset(-21,-5,-47)),Vec3.atLowerCornerOf(b.offset(22,13,1))));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&GhostsSet.built(f.data(),b)&&f.own(p,P).getBoolean("Filming0485"),"the set is built and this reader is filming"))
        .thenExecute(()->{
            h.assertTrue(GhostsSet.jumpToDay(p,2,true)!=null&&GhostsSet.jumpToDay(p,8,false)!=null,"only day four has a pickup, and there are seven days");
            var own=f.own(p,P);own.putInt("FilmedDays",1);save(f,p,own);
            h.assertTrue(GhostsSet.jumpToDay(p,4,true)==null,"the shortcut starts day four at the upstairs pickup");
            own=f.own(p,P);
            h.assertTrue(own.getInt("FilmDay")==4&&own.getInt("ShotClock")==575&&own.getBoolean("BedroomPickup")&&GhostsSet.pickupReady(own)&&!own.getBoolean("Rolling")&&!own.getBoolean("CastPlaced"),"day four waits at the pickup for Barry: "+status(f,p));
            h.assertTrue(own.getInt("FilmedDays")==1,"skipping days films none of them, so the account cannot be finished from a shortcut");
            f.at(p,P,6,5,-19);
        }).thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("CastPlaced"),"the cast is restaged"))
        .thenExecute(()->{
            var m=actor(f,p,LiteraryActor.GHOST_MARJORIE);h.assertTrue(m.getY()>b.getY()+4.9&&Math.abs(m.getZ()-b.getZ()+20.5)<.6,"Marjorie starts upstairs where the stair walk leaves her: "+m.position());
            h.assertTrue(actor(f,p,LiteraryActor.GHOST_PLAYHOUSE).phase()==0,"the house is standing");
            var own=f.own(p,P);h.assertTrue(GhostsSet.start(p,own),"Barry starts the pickup");save(f,p,own);NativeTestPlayers.packets(p);
        }).thenWaitUntil(()->{
            var own=f.own(p,P);var m=actor(f,p,LiteraryActor.GHOST_MARJORIE);var house=actor(f,p,LiteraryActor.GHOST_PLAYHOUSE);
            h.assertTrue(own.getInt("BoxStep04172")>=2&&house.phase()==1&&own.getInt("ShotClock")<800,"she is inside and the house bulges before it tears: "+status(f,p));
            h.assertTrue(m.phase()==GhostsSet.CRAWL&&Math.abs(m.getX()-house.getX())<.3&&Math.abs(m.getZ()-house.getZ())<.35,"on all fours, inside its walls: "+m.position()+" / "+house.position());
        }).thenWaitUntil(()->{
            var own=f.own(p,P);h.assertTrue(own.getInt("ShotClock")>=805&&own.getInt("ShotClock")<850,"the tear: "+status(f,p));
            h.assertTrue(actor(f,p,LiteraryActor.GHOST_PLAYHOUSE).phase()==2&&actor(f,p,LiteraryActor.GHOST_MARJORIE).phase()==GhostsSet.WALL,"the house splits and she rises up through it with her arms raised");
            h.assertTrue(NativeTestPlayers.packets(p).stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket sound&&sound.getSound().value()==LiteraryRegistry.GHOST_CARD.get()),"the card is heard tearing");
        }).thenWaitUntil(()->{
            var own=f.own(p,P);h.assertTrue(own.getInt("ShotClock")>=860,"after the tear");
            h.assertTrue(actor(f,p,LiteraryActor.GHOST_MARJORIE).phase()==GhostsSet.CRAWL&&actor(f,p,LiteraryActor.GHOST_MERRY).phase()==GhostsSet.FLINCH,"she sinks back down among the card and Merry shrinks back");
            h.assertTrue(actor(f,p,LiteraryActor.GHOST_PLAYHOUSE).getBbHeight()<.3,"the torn house lies flat");
        }).thenSucceed();
    }
    @AfterBatch(batch="ghosts_box04172") public static void boxDone(ServerLevel l){close();}
}
