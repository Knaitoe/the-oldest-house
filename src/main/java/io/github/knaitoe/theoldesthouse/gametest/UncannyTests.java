package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.network.UncannyCameraPayload;
import java.util.*;
import java.util.function.*;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

/** Native actions, real collisions, finite originals, fuel and reader-local completion for all six new rooms. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_uncanny") @PrefixGameTestTemplate(false)
public final class UncannyTests {
    private static LiteraryTests.Fixture fixture;
    private static void close(){if(fixture!=null){fixture.close();fixture=null;}}
    /**
     * Run 1352: the diner's room and body sections took longer than its 300-tick budget to load on a busy runner, and the case
     * timed out before it began. The thirteen cases that start here wait up to 900 ticks; nothing after the load is relaxed.
     */
    private static void run(GameTestHelper h,LabyrinthPlace place,BiConsumer<LiteraryTests.Fixture,ServerPlayer> test){
        var f=new LiteraryTests.Fixture(h);fixture=f;var p=f.player("uncanny_reader",place);f.chunks.hold(f.level(place),IndianLakeRooms.bounds(f.base(place),place));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the actual room and body sections are loaded")).thenExecute(()->{var own=f.own(p,place);UncannyStories.arrive(p,place,own);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);test.accept(f,p);}).thenSucceed();
    }
    private static CompoundTag step(LiteraryTests.Fixture f,ServerPlayer p,LabyrinthPlace place){var own=f.own(p,place);UncannyStories.reader(p,f.base(place),place,own);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);return own;}
    private static void age(LiteraryTests.Fixture f,ServerPlayer p,LabyrinthPlace place,int value){var own=f.own(p,place);if(place==LabyrinthPlace.SECOND_WAITRESS&&!own.contains("SecondManifestAge131"))own.putInt("SecondManifestAge131",value-10);own.putInt("UncannyAge",value);if(place==LabyrinthPlace.SECOND_WAITRESS){own.putBoolean("DinerHosted127",true);own.putInt("DinerHostedAt127",0);own.putBoolean("DinerFlow130",true);own.putString("Breakfast130","pancakes");own.putBoolean("DinerRealReturned130",true);}LiteraryVignettes.save(f.data(),p.getUUID(),place,own);}
    private static void click(LiteraryTests.Fixture f,ServerPlayer p,LabyrinthPlace place,BlockPos at){f.click(p,place,at);}
    @GameTest(template="empty") public static void sixDistinctSourcesKeepFixedKindsAndTheDerivedQuota(GameTestHelper h){
        h.assertTrue(UncannyRooms.PLACES.size()==6&&WitnessAccount.Story.values().length==WitnessPool.SOURCES&&WitnessAccount.REQUIRED==WitnessPool.REQUIRED,"the six uncanny sources keep fixed kinds in the current fifty-seven-source, forty-two-resolution pool");
        int slot=99;for(var p:UncannyRooms.PLACES){h.assertTrue(p.slot()==slot++&&p.isOneShot(),"new sites append without moving any original address");var story=WitnessAccount.Story.of(p.id());h.assertTrue(story!=null&&!story.kind.isBlank(),"each source has one fixed Witness kind");}
        h.assertTrue(WitnessAccount.Story.MISSING_SLEEP.kind.equals("memory")&&WitnessAccount.Story.TUNNEL_PERIPHERY.kind.equals("survival"),"room outcomes do not change Witness kind");h.succeed();
    }
    @GameTest(template="empty") public static void foundTextsKeepEveryWordAcrossReadableNativePages(GameTestHelper h){
        for(var place:UncannyRooms.PLACES){var content=UncannyTexts.source(place).get(DataComponents.WRITTEN_BOOK_CONTENT);String kept=content.pages().stream().map(p->p.raw().getString()).collect(java.util.stream.Collectors.joining(" ")).replaceAll("\\s+"," ").strip();String supplied=UncannyTexts.log(place).replaceAll("\\s+"," ").strip();h.assertTrue(kept.equals(supplied),"the complete supplied log is preserved: "+place);for(var page:content.pages())h.assertTrue(page.raw().getString().length()<=145,"native pages fit without clipped paragraphs");}h.succeed();
    }
    @GameTest(template="empty",batch="uncanny_board",timeoutTicks=2400) public static void pryingThePaintedBoardIsPersonalAndExposesRealEarth(GameTestHelper h){run(h,LabyrinthPlace.PAINTED_INTERIOR,(f,p)->{
        var place=LabyrinthPlace.PAINTED_INTERIOR;f.source(p,place);var peer=f.player("board_peer",place);var own=f.own(p,place);var ids=new HashSet<UUID>();for(int i=0;i<4;i++){var a=UncannyStories.actor(p,own,"CastP"+i);h.assertTrue(a!=null&&a.broadcastToPlayer(p)&&!a.broadcastToPlayer(peer),"each actual Propped body is private");ids.add(a.getUUID());}
        h.assertTrue(ids.size()==4,"four actual originals, not regenerated screen silhouettes");click(f,p,place,UncannyRooms.PARLOR_BOARD);
        h.assertTrue(f.own(p,place).getBoolean("BoardOpened")&&!f.own(peer,place).getBoolean("BoardOpened"),"a peer does not inherit another reader's pry");h.assertTrue(f.level(place).getBlockState(f.base(place).offset(0,1,-30)).is(Blocks.DIRT),"the opening leads to earth, not painted daylight");f.reload();h.assertTrue(f.own(p,place).getUUID("CastP0").equals(own.getUUID("CastP0")),"reload retains the same body");
    });}
    @AfterBatch(batch="uncanny_board") public static void boardDone(ServerLevel l){close();}
    /** 0.4.849: at the foot of the parlor's wall, under the boarded window, a block was missing, with bare earth behind it. A house that has stood since then gets it when a reader comes. */
    @GameTest(template="empty",batch="uncanny_parlor_wall",timeoutTicks=2400) public static void theParlorsWallsHaveNoHoleInThem(GameTestHelper h){run(h,LabyrinthPlace.PAINTED_INTERIOR,(f,p)->{
        var place=LabyrinthPlace.PAINTED_INTERIOR;var l=f.level(place);var b=f.base(place);
        Supplier<List<String>> holes=()->{var out=new ArrayList<String>();for(int x:new int[]{-8,8})for(int z=-14;z<=-8;z++)for(int y=0;y<=2;y++)if(l.getBlockState(b.offset(x,y,z)).isAir())out.add(x+","+y+","+z);return out;};
        h.assertTrue(holes.get().isEmpty(),"a hole in the parlor's side walls at "+holes.get());
        l.setBlockAndUpdate(b.offset(8,0,-11),Blocks.AIR.defaultBlockState());f.arrive(p,place);
        h.assertTrue(holes.get().isEmpty(),"and one an older version left is filled when a reader comes: "+holes.get());
    });}
    @AfterBatch(batch="uncanny_parlor_wall") public static void parlorWallDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_camera_bounds",timeoutTicks=2400) public static void cameraSamplesFollowTheActualFovAndRejectRemoteOrObserverClaims(GameTestHelper h){run(h,LabyrinthPlace.PAINTED_INTERIOR,(f,p)->{
        var eye=p.getEyePosition();UncannySenses.camera(p,new UncannyCameraPayload(eye.x,eye.y,eye.z,0,0,-1,70,1.5F,-1));h.assertTrue(UncannySenses.fresh(p)&&Math.abs(UncannySenses.halfFov(p)-Math.atan(Math.tan(Math.toRadians(35))*1.5))<.001,"the true viewport sets the peripheral band");
        var saved=p.getPersistentData().getCompound(UncannySenses.LENS).copy();UncannySenses.camera(p,new UncannyCameraPayload(eye.x+100,eye.y,eye.z,0,0,-1,70,1.5F,-1));UncannySenses.camera(p,new UncannyCameraPayload(Double.NaN,eye.y,eye.z,0,0,-1,70,1.5F,-1));h.assertTrue(saved.equals(p.getPersistentData().getCompound(UncannySenses.LENS)),"remote and nonfinite cameras cannot move a periphery");
        p.setGameMode(GameType.SPECTATOR);UncannySenses.camera(p,new UncannyCameraPayload(eye.x,eye.y,eye.z,1,0,0,90,2,-1));h.assertTrue(saved.equals(p.getPersistentData().getCompound(UncannySenses.LENS)),"observer input cannot drive the story");
    });}
    @AfterBatch(batch="uncanny_camera_bounds") public static void lensDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_manifest",timeoutTicks=2400) public static void oneWaitressBecomesSolidWithoutReplacingHerNativeBody(GameTestHelper h){run(h,LabyrinthPlace.SECOND_WAITRESS,(f,p)->{
        var place=LabyrinthPlace.SECOND_WAITRESS;f.source(p,place);age(f,p,place,300);var own=step(f,p,place);var fake=UncannyStories.actor(p,own,"CastFake");var id=fake.getUUID();h.assertTrue(fake.noPhysics&&fake.isNoGravity()&&!fake.canBeCollidedWith(),"the faint original passes through furniture");
        for(int i=0;i<16;i++)step(f,p,place);age(f,p,place,600);own=step(f,p,place);h.assertTrue(!fake.noPhysics&&fake.canBeCollidedWith()&&!fake.isNoGravity(),"the same original gains native collision");fake.load(fake.saveWithoutId(new CompoundTag()));f.reload();h.assertTrue(UncannyStories.actor(p,f.own(p,place),"CastFake").getUUID().equals(id),"body and component identity survive reload");
    });}
    @AfterBatch(batch="uncanny_manifest") public static void manifestDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_plate",timeoutTicks=2400) public static void theServedMealMovesOnceAndTheStaffEscapeNeedsTheActualThreshold(GameTestHelper h){run(h,LabyrinthPlace.SECOND_WAITRESS,(f,p)->{
        var place=LabyrinthPlace.SECOND_WAITRESS;f.source(p,place);age(f,p,place,300);for(int i=0;i<18;i++)step(f,p,place);age(f,p,place,600);
        var own=f.own(p,place);var fake=UncannyStories.actor(p,own,"CastFake");var goal=Vec3.atBottomCenterOf(f.base(place).offset(3,0,-19));for(int i=0;i<90&&!own.getBoolean("MealServed");i++){own=step(f,p,place);}
        h.assertTrue(own.getBoolean("MealServed")&&own.contains("PlatePos131")&&!own.contains("OriginalMeal")&&fake.getMainHandItem().isEmpty(),"the exact served stack leaves saved custody and the hand");h.assertTrue(own.getBoolean("AskedMeal"),"with the plate down she asks how the meal is");
        var plate=DinerPlate.at(f.level(place),BlockPos.of(own.getLong("PlatePos131")));h.assertTrue(plate!=null&&plate.meal.is(UncannyRegistry.MEAL.get()),"the original meal is physically placed on the table");var snapshot=plate.meal.copy();f.reload();step(f,p,place);h.assertTrue(plate.meal.getComponents().equals(snapshot.getComponents()),"reload does not regenerate or repaint the meal");
        var real=f.level(place).getEntitiesOfClass(LiteraryActor.class,IndianLakeRooms.bounds(f.base(place),place),a->a.role()==LiteraryActor.UNCANNY_WAITRESS).getFirst();f.at(p,place,-7,0,-8);LiteraryVignettes.talk(p,real);own=step(f,p,place);h.assertTrue(own.getBoolean("Refused")&&!own.getBoolean("Ready"),"the real waitress gives advice, not an exit credit");
        var door=f.base(place).offset(-10,0,-6);f.at(p,place,-8.5,0,-5.5);p.gameMode.useItemOn(p,f.level(place),p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(door.getCenter(),Direction.EAST,door,false));
        h.assertTrue(f.level(place).getBlockState(door).getValue(DoorBlock.OPEN),"the actual staff door opens");p.move(MoverType.SELF,new Vec3(-2.5,0,0));own=step(f,p,place);
        h.assertTrue(!own.getBoolean("UncannyFailed")&&!own.getBoolean("Completed"),"local movement grants no House return credit before a confirmed landing");
    });}
    @AfterBatch(batch="uncanny_plate") public static void plateDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_food",timeoutTicks=2400) public static void eatingHerOriginalMealFailsOnlyItsOwner(GameTestHelper h){run(h,LabyrinthPlace.SECOND_WAITRESS,(f,p)->{
        var place=LabyrinthPlace.SECOND_WAITRESS;var peer=f.player("diner_peer",place);f.source(p,place);var meal=ItemStack.parseOptional(p.registryAccess(),f.own(p,place).getCompound("OriginalMeal"));UncannyStories.ate(peer,meal);h.assertTrue(!f.own(peer,place).getBoolean("UncannyFailed"),"a borrowed meal cannot assign its history to a peer");UncannyStories.ate(p,meal);for(int i=0;i<8;i++)step(f,p,place);h.assertTrue(f.own(p,place).getBoolean("DinerTransformed133")&&UncannyStories.actor(p,f.own(p,place),"CastFake").phase()==3&&!f.own(p,place).getBoolean("UncannyFailed")&&!f.own(peer,place).getBoolean("DinerTransformed133"),"a completed bite transforms only its original owner’s waitress, with time for a physical escape");h.assertTrue(!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.SECOND_WAITRESS),"failure supplies no survival or understanding shortcut");
    });}
    @AfterBatch(batch="uncanny_food") public static void foodDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_answer",timeoutTicks=2400) public static void answeringHerWhenSheAsksClearsOnlyThatReadersTable(GameTestHelper h){run(h,LabyrinthPlace.SECOND_WAITRESS,(f,p)->{
        var place=LabyrinthPlace.SECOND_WAITRESS;var peer=f.player("answer_peer",place);f.source(p,place);f.source(peer,place);var fake=UncannyStories.actor(p,f.own(p,place),"CastFake");f.at(p,place,fake.getX()-f.base(place).getX(),0,fake.getZ()-f.base(place).getZ()+1.5);
        LiteraryVignettes.talk(p,fake);h.assertTrue(!f.own(p,place).getBoolean("UncannyFailed"),"touching her before she asks anything answers nothing");
        var own=f.own(p,place);own.putBoolean("AskedMeal",true);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);LiteraryVignettes.talk(p,fake);
        h.assertTrue(!f.own(p,place).getBoolean("UncannyFailed")&&!f.own(peer,place).getBoolean("UncannyFailed")&&!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.SECOND_WAITRESS),"answering continues the taunts without an instant death or completion credit");
    });}
    @AfterBatch(batch="uncanny_answer") public static void answerDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_folds",timeoutTicks=2400) public static void tissueRegrowsByContactAndKeepsTheCutBodyAcrossVacancy(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);fixture=f;var place=LabyrinthPlace.LAYERED_MAN;var p=f.player("fold_reader",place);var late=f.player("fold_latecomer",place);f.chunks.hold(f.level(place),IndianLakeRooms.bounds(f.base(place),place));
        var l=f.level(place);var b=f.base(place);var cut=new BlockPos(0,-2,-20);var stood=b.offset(4,-5,-21);long[] left={0};var refuge=b.offset(2,-5,-21);net.minecraft.world.entity.animal.Pig[] animal={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"cellar loaded"))
            .thenExecute(()->{f.at(late,place,40,0,40);f.source(p,place);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(UncannyRegistry.CLEAVER.get()));f.at(p,place,4.8,-5,-18.5);var own=f.own(p,place);h.assertTrue(UncannyStories.peel(p,b,cut,own),"the held blade cuts an actual tissue cell");LiteraryVignettes.save(f.data(),p.getUUID(),place,own);h.assertTrue(l.isEmptyBlock(b.offset(cut)),"cut tissue leaves real open space");})
            .thenWaitUntil(()->h.assertTrue(UncannyFleshBlock.is(l.getBlockState(b.offset(cut))),"the saved cut grows back after its occupied regrowth delay"))
            .thenExecute(()->f.at(p,place,4.42,-5,-20.5))
            .thenWaitUntil(()->h.assertTrue(p.hasEffect(UncannyRegistry.ENGULFED)&&f.own(p,place).getInt("Engulfment")>0&&f.own(p,place).getInt("TouchWarnings131")==1,"real side contact applies the custom slowing status and screen pressure"))
            .thenExecute(()->{h.assertTrue(!late.hasEffect(UncannyRegistry.ENGULFED)&&f.own(late,place).getInt("Peeled")==0,"a peer inherits neither contact nor cutting credit");h.assertTrue(l.getBlockState(stood).isAir(),"growth does not place a solid cell inside the reader");})
            .thenWaitUntil(()->h.assertTrue(f.own(p,place).getBoolean("UncannyFailed"),"uncut tissue eventually overtakes a reader who keeps touching it"))
            .thenExecute(()->{h.assertTrue(f.own(p,place).getString("Failure").equals("overtaken_by_the_cellar")&&p.getY()>=b.getY()&&!p.hasEffect(UncannyRegistry.ENGULFED),"the engulfed reader returns upstairs with the status released");f.at(p,place,40,0,40);left[0]=l.getGameTime();l.setBlock(refuge,Blocks.AIR.defaultBlockState(),3);animal[0]=EntityType.PIG.create(l);h.assertTrue(animal[0]!=null,"a real living animal occupies the cut recess");animal[0].setPersistenceRequired();animal[0].setNoAi(true);animal[0].setNoGravity(true);animal[0].moveTo(refuge.getX()+.5,refuge.getY(),refuge.getZ()+.5,0,0);h.assertTrue(l.addFreshEntity(animal[0]),"the actual animal is registered in the native cellar");f.extras.add(animal[0]);})
            .thenWaitUntil(()->h.assertTrue(l.getGameTime()-left[0]>220,"the home is genuinely empty for ten seconds"))
            .thenExecute(()->{f.arrive(late,place);h.assertTrue(UncannyFleshBlock.is(l.getBlockState(b.offset(cut)))&&l.getBlockState(stood).isAir()&&l.isEmptyBlock(b.offset(UncannyRooms.KEY_CAVITY)),"departure preserves the existing tissue and open key cavity without rebuilding the body");h.assertTrue(l.isEmptyBlock(refuge)&&animal[0].isAlive()&&!l.getBlockCollisions(animal[0],animal[0].getBoundingBox()).iterator().hasNext(),"growth and re-entry leave a living animal's actual recess open: block="+l.getBlockState(refuge)+" alive="+animal[0].isAlive()+" body="+animal[0].getBoundingBox()+" colliders="+java.util.stream.StreamSupport.stream(l.getBlockCollisions(animal[0],animal[0].getBoundingBox()).spliterator(),false).map(Object::toString).toList());f.source(late,place);})
            .thenSucceed();
    }
    /** 0.4.852: chalk draws on the tissue as on any wall, and a mark covers the whole face of a cell. The blade of anybody but whoever drew it only ever met the mark there. */
    @GameTest(template="empty",batch="uncanny_marked",timeoutTicks=2400) public static void aMarkOnTheTissueComesOffUnderTheBlade(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);fixture=f;var place=LabyrinthPlace.LAYERED_MAN;var draws=f.player("mark_draws",place);var cuts=f.player("mark_cuts",place);f.chunks.hold(f.level(place),IndianLakeRooms.bounds(f.base(place),place));
        var l=f.level(place);var b=f.base(place);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"cellar loaded")).thenExecute(()->{
            var tissue=b.offset(0,-4,-17);while(!UncannyFleshBlock.is(l.getBlockState(tissue))&&tissue.getZ()>b.getZ()-24)tissue=tissue.north();var mark=tissue.south();
            f.at(cuts,place,2.5,-5,-14.5);f.at(draws,place,.5,-5,-16.5);draws.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(LabyrinthRegistry.CHALK.get()));Hand.on(h,draws,tissue,look->true,hit->hit.getDirection()==Direction.SOUTH,"the tissue before them");
            h.assertTrue(l.getBlockState(mark).is(HouseBlocks.CHALK_MARK.get()),"one reader draws on the tissue, not "+l.getBlockState(mark)+" at "+mark.subtract(b));
            f.at(draws,place,2.5,-5,-14.5);f.at(cuts,place,.5,-5,-16.5);cuts.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(UncannyRegistry.CLEAVER.get()));
            cuts.gameMode.handleBlockBreakAction(mark,net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK,Direction.SOUTH,l.getMaxBuildHeight(),1);
            h.assertTrue(l.getBlockState(mark).isAir()&&UncannyFleshBlock.is(l.getBlockState(tissue)),"another's first blow has the mark off it, and the tissue is there to cut: "+l.getBlockState(mark)+" before "+l.getBlockState(tissue));
        }).thenSucceed();
    }
    @AfterBatch(batch="uncanny_marked") public static void markedDone(ServerLevel l){close();}
    @AfterBatch(batch="uncanny_folds") public static void foldsDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_giant_walk",timeoutTicks=2400) public static void theFoldedOriginalWalksTheRealTunnelAndStopsAtEveryGreen(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);fixture=f;var place=LabyrinthPlace.TUNNEL_PERIPHERY;var p=f.player("signal_walker",place);f.chunks.hold(f.level(place),IndianLakeRooms.bounds(f.base(place),place));boolean[] begun={false},froze={false};UUID[] id={null};Vec3[] last={null};
        h.onEachTick(()->{if(!begun[0]||f.own(p,place).getBoolean("Ready"))return;var own=f.own(p,place);boolean green=UncannyStories.green(own);p.move(MoverType.SELF,new Vec3(0,0,-.28));var giant=UncannyStories.actor(p,own,"CastGiant");if(giant!=null){h.assertTrue(giant.getUUID().equals(id[0])&&!giant.noPhysics,"one original keeps collision");if(green&&giant.phase()==1&&last[0]!=null&&giant.position().distanceToSqr(last[0])<.00001)froze[0]=true;last[0]=giant.position();}});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"native tunnel loaded")).thenExecute(()->{f.source(p,place);f.at(p,place,.5,0,-8);var own=f.own(p,place);UncannyStories.arrive(p,place,own);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);id[0]=UncannyStories.actor(p,own,"CastGiant").getUUID();begun[0]=true;})
            .thenWaitUntil(()->h.assertTrue(f.own(p,place).getBoolean("Ready"),"the actual body follows the signal route: "+f.own(p,place)))
            .thenExecute(()->{h.assertTrue(froze[0]&&f.own(p,place).getInt("GreenSteps")>=5,"green really freezes the pursuer while the reader gains ground");f.read(p,place,LiteraryRooms.ending(place));h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.TUNNEL_PERIPHERY),"only the completed passage and own account resolve survival");}).thenSucceed();
    }
    @AfterBatch(batch="uncanny_giant_walk") public static void giantWalkDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_great_stride131",timeoutTicks=2400) public static void theFarOriginalTakesHeavyPhysicalStridesButFreezesWithoutAnotherImpactAtGreen(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);fixture=f;var place=LabyrinthPlace.TUNNEL_PERIPHERY;var p=f.player("great_stride",place);var b=f.base(place);f.chunks.hold(f.level(place),IndianLakeRooms.bounds(b,place));UUID[] id={null};Vec3[] stopped={null},stale={null},paired={null};int[] impacts={0},actorId={0};
        var packets=new ArrayList<net.minecraft.network.protocol.Packet<?>>();
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the actual tunnel and its recessed lamps are loaded")).thenExecute(()->{
            // 0.4.272: she waits at the tunnel's start, so she is staged forty in and the reader eighty, the same forty apart as before.
            f.source(p,place);f.at(p,place,.5,0,-80);var own=f.own(p,place);UncannyStories.arrive(p,place,own);var a=UncannyStories.actor(p,own,"CastGiant");
            var tracker=new ServerEntity(f.level(place),a,3,true,p.connection::send);stale[0]=a.position();
            TunnelStride.placeOriginal(a,new Vec3(b.getX()+.5,b.getY(),b.getZ()-40));a.appearance(LiteraryActor.UNCANNY_GIANT,2);NativeTestPlayers.packets(p);tracker.addPairing(p);
            paired[0]=a.position();actorId[0]=a.getId();id[0]=a.getUUID();
        }).thenWaitUntil(()->{
            // A native send can be queued under full-suite load. Accumulate its actual
            // delivery within the original test deadline before inspecting the pairing.
            var queue=new ArrayDeque<net.minecraft.network.protocol.Packet<?>>(NativeTestPlayers.packets(p));
            while(!queue.isEmpty()){
                var packet=queue.removeFirst();
                if(packet instanceof net.minecraft.network.protocol.BundlePacket<?> bundle){
                    // Expand in place: the spawn inside a bundle precedes the correction
                    // sent after that bundle. Breadth-first expansion reverses that order.
                    var children=new ArrayList<net.minecraft.network.protocol.Packet<?>>();bundle.subPackets().forEach(children::add);
                    for(int i=children.size()-1;i>=0;i--)queue.addFirst(children.get(i));
                }else if(packet instanceof net.minecraft.network.protocol.game.ClientboundAddEntityPacket added&&added.getId()==actorId[0]||packet instanceof net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket placed&&placed.getId()==actorId[0])packets.add(packet);
            }
            boolean spawn=false,corrected=false;
            for(var packet:packets){if(packet instanceof net.minecraft.network.protocol.game.ClientboundAddEntityPacket added&&added.getId()==actorId[0]&&Math.abs(added.getZ()-stale[0].z)<1e-7)spawn=true;if(spawn&&packet instanceof net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket placed&&placed.getId()==actorId[0]&&Math.abs(placed.getX()-paired[0].x)<1e-7&&Math.abs(placed.getY()-paired[0].y)<1e-7&&Math.abs(placed.getZ()-paired[0].z)<1e-7)corrected=true;}
            h.assertTrue(spawn&&corrected,"the actual stale native spawn and following authoritative correction must arrive within the original deadline; spawn="+spawn+" corrected="+corrected+" packets="+packets.stream().limit(8).map(packet->packet.getClass().getSimpleName()).toList());
        }).thenExecute(()->{
            var a=UncannyStories.actor(p,f.own(p,place),"CastGiant");
            net.minecraft.network.protocol.game.ClientboundAddEntityPacket spawned=null;net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket placed=null;
            for(var packet:packets){if(spawned==null&&packet instanceof net.minecraft.network.protocol.game.ClientboundAddEntityPacket added&&added.getId()==a.getId()&&Math.abs(added.getZ()-stale[0].z)<1e-7)spawned=added;if(spawned!=null&&placed==null&&packet instanceof net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket current&&current.getId()==a.getId()&&Math.abs(current.getX()-paired[0].x)<1e-7&&Math.abs(current.getY()-paired[0].y)<1e-7&&Math.abs(current.getZ()-paired[0].z)<1e-7)placed=current;}
            h.assertTrue(spawned!=null&&Math.abs(spawned.getZ()-stale[0].z)<1e-7&&Math.abs(spawned.getZ()-paired[0].z)>20,"the real native pairing reproduces its cached pre-appearance spawn position; spawn="+(spawned==null?"missing":spawned.getZ())+" stale="+stale[0].z+" current="+paired[0].z+" packets="+packets.stream().limit(8).map(packet->packet.getClass().getSimpleName()).toList());
            h.assertTrue(placed!=null&&Math.abs(placed.getX()-paired[0].x)<1e-7&&Math.abs(placed.getY()-paired[0].y)<1e-7&&Math.abs(placed.getZ()-paired[0].z)<1e-7,"the same actual original is reconciled after its native pairing bundle");
            h.assertTrue(a.getUUID().equals(id[0]),"the delivered pairing belongs to the same native original");
            var own=f.own(p,place);own.putBoolean("TunnelStarted127",true);own.putInt("UncannyAge",245);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);
        }).thenWaitUntil(()->{var a=UncannyStories.actor(p,f.own(p,place),"CastGiant");h.assertTrue(a.getPersistentData().getInt("TunnelSteps131")>0,"the distant original covers a whole great stride before its impact");}).thenExecute(()->{
            var a=UncannyStories.actor(p,f.own(p,place),"CastGiant");h.assertTrue(a.getUUID().equals(id[0])&&a.gesture()==1&&a.getZ()<b.getZ()-42.7&&f.level(place).noCollision(a,a.getBoundingBox().deflate(1e-7)),"the same colliding original catches up with the long-stride pose");
            h.assertTrue(UncannySenses.view(p).getLong("TunnelQuakeUntil131")>f.level(place).getGameTime(),"a real heavy step supplies the owning reader's short quake");age(f,p,place,160);step(f,p,place);stopped[0]=a.position();impacts[0]=a.getPersistentData().getInt("TunnelSteps131");
        }).thenIdle(30).thenExecute(()->{
            var a=UncannyStories.actor(p,f.own(p,place),"CastGiant");h.assertTrue(a.getUUID().equals(id[0])&&a.phase()==1&&a.gesture()==0&&a.position().distanceToSqr(stopped[0])<.00001&&a.getPersistentData().getInt("TunnelSteps131")==impacts[0],"green freezes even the great-stride body without inventing further impacts");
        }).thenSucceed();
    }
    @AfterBatch(batch="uncanny_great_stride131") public static void greatStrideDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_giant_reload",timeoutTicks=2400) public static void savedSignalsAndTheStoopedBodyKeepTheirScaleAndKind(GameTestHelper h){run(h,LabyrinthPlace.TUNNEL_PERIPHERY,(f,p)->{
        var place=LabyrinthPlace.TUNNEL_PERIPHERY;f.source(p,place);age(f,p,place,160);var own=step(f,p,place);var a=UncannyStories.actor(p,own,"CastGiant");var id=a.getUUID();a.load(a.saveWithoutId(new CompoundTag()));f.reload();h.assertTrue(a.getUUID().equals(id)&&a.getBbHeight()<=2.8&&a.getScale()==2.5F,"the five-block standing mesh fits the tunnel in its folded native bounds");h.assertTrue(UncannyStories.green(f.own(p,place))&&WitnessAccount.Story.TUNNEL_PERIPHERY.kind.equals("survival"),"save/load preserves signal phase and a fixed Witness kind");
    });}
    @AfterBatch(batch="uncanny_giant_reload") public static void giantLoadDone(ServerLevel l){close();}
    /** 0.4.201 (owner: "The vignette also doesnt reset upon re-entry"): back in the tunnel after time away, it starts over. */
    @GameTest(template="empty",batch="uncanny_tunnel_reentry201",timeoutTicks=2400) public static void comingBackIntoTheTunnelStartsItOverButKeepsAPassageMade(GameTestHelper h){run(h,LabyrinthPlace.TUNNEL_PERIPHERY,(f,p)->{
        var place=LabyrinthPlace.TUNNEL_PERIPHERY;var b=f.base(place);f.at(p,place,.5,0,-8);var own=step(f,p,place);var giant=UncannyStories.actor(p,own,"CastGiant");
        h.assertTrue(giant!=null,"the original woman is in the tunnel");var id=giant.getUUID();
        // Caught, with the woman left halfway down the tunnel.
        own.putBoolean("UncannyFailed",true);own.putString("Failure","paced_to_the_last_red_light");own.putInt("UncannyAge",900);own.putInt("GreenSteps",3);own.putBoolean("TunnelStarted127",true);
        TunnelStride.placeOriginal(giant,Vec3.atBottomCenterOf(b.offset(0,0,-72)));giant.appearance(LiteraryActor.UNCANNY_GIANT,2);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);
        var home=Vec3.atBottomCenterOf(UncannyStories.giantHome(f.level(place),b));
        own=step(f,p,place);h.assertTrue(UncannyStories.failed(own)&&own.getBoolean("TunnelStarted127"),"while the reader stays in the tunnel their attempt does not restart");
        h.assertTrue(giant.position().distanceTo(home)<.01&&giant.phase()==0,"0.4.272: but it is over, so she is back at her place, unseen, not standing where it ended: "+giant.position()+" phase "+giant.phase());
        // Away for longer than the gap, then back in.
        own.putLong("TunnelSeen201",h.getLevel().getGameTime()-UncannyStories.AWAY_TICKS-20);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);own=step(f,p,place);
        h.assertTrue(!UncannyStories.failed(own)&&own.getString("Failure").isEmpty()&&!own.getBoolean("TunnelStarted127")&&own.getInt("GreenSteps")==0&&own.getInt("UncannyAge")<=5,"coming back starts the tunnel over: "+own);
        h.assertTrue(giant.isAlive()&&giant.getUUID().equals(id)&&giant.position().distanceTo(home)<.01&&giant.phase()==0,"the same woman waits unseen at the start again: "+giant.position()+" phase "+giant.phase());
        // A passage already made is kept.
        own.putBoolean("TunnelPassed130",true);own.putBoolean("Ready",true);own.putLong("TunnelSeen201",h.getLevel().getGameTime()-UncannyStories.AWAY_TICKS-20);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);own=step(f,p,place);
        h.assertTrue(own.getBoolean("TunnelPassed130")&&own.getBoolean("Ready"),"a passage already made is not taken back: "+own);
    });}
    @AfterBatch(batch="uncanny_tunnel_reentry201") public static void tunnelReentryDone(ServerLevel l){close();}
    /**
     * 0.4.826: a reader one of the six rooms has caught is dealt it again (0.4.599: "The story is not finished and not struck off. The
     * dealer gives it again, later, behind some other door."). Until then the first touch closed the room to them for good, and with the
     * tunnel the county road past it.
     */
    @GameTest(template="empty") public static void aReaderCaughtInOneOfTheSixIsDealtItAgain(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"uncanny_again");var d=LabyrinthData.get(h.getLevel().getServer());
        try{
            for(var place:UncannyRooms.PLACES){
                var own=LiteraryVignettes.personal(d,p.getUUID(),place);own.putBoolean("UncannyFailed",true);own.putString("Failure","caught");LiteraryVignettes.save(d,p.getUUID(),place,own);
                h.assertTrue(LiteraryVignettes.canDeal(d,p.getUUID(),place),"caught there, and dealt it again: "+place.id());
            }
        }finally{NativeTestPlayers.remove(p);}
        h.succeed();
    }
    /** Out of the room and in again by its entry, as by some other door of the House. */
    private static CompoundTag again(LiteraryTests.Fixture f,ServerPlayer p,LabyrinthPlace place){f.leave(p);f.arrive(p,place);return step(f,p,place);}
    /** 0.4.826: the family is at its places again for a reader it touched. */
    @GameTest(template="empty",batch="uncanny_again_family",timeoutTicks=2400) public static void theFamilyIsBackAtItsPlacesForAReaderItTouched(GameTestHelper h){run(h,LabyrinthPlace.PAINTED_INTERIOR,(f,p)->{
        var place=LabyrinthPlace.PAINTED_INTERIOR;var b=f.base(place);var own=step(f,p,place);var a=UncannyStories.actor(p,own,"CastP0");var id=a.getUUID();
        a.moveTo(b.getX()+.5,b.getY(),b.getZ()-20.5,0,0);p.moveTo(a.position());own=step(f,p,place);h.assertTrue(UncannyStories.failed(own),"one of them touches the reader");
        own=again(f,p,place);
        h.assertTrue(!UncannyStories.failed(own)&&own.getString("Failure").isEmpty()&&own.getInt("UncannyAge")<=5&&own.getInt("EdgeSeen")==0,"the visit begins over: "+own);
        a=UncannyStories.actor(p,own,"CastP0");h.assertTrue(a!=null&&a.getUUID().equals(id)&&a.position().distanceTo(Vec3.atBottomCenterOf(b.offset(-6,0,-18)))<.6,"the same one is back at their place: "+(a==null?null:a.position().subtract(Vec3.atLowerCornerOf(b))));
    });}
    @AfterBatch(batch="uncanny_again_family") public static void againFamilyDone(ServerLevel l){close();}
    /** 0.4.826: the diner serves a reader who stayed after closing again, from the door on, with the old plate cleared. */
    @GameTest(template="empty",batch="uncanny_again_diner",timeoutTicks=2400) public static void theDinerSeatsAReaderSheCaughtAgain(GameTestHelper h){run(h,LabyrinthPlace.SECOND_WAITRESS,(f,p)->{
        var place=LabyrinthPlace.SECOND_WAITRESS;f.source(p,place);age(f,p,place,300);for(int i=0;i<18;i++)step(f,p,place);age(f,p,place,600);
        var own=f.own(p,place);for(int i=0;i<90&&!own.getBoolean("MealServed");i++)own=step(f,p,place);
        h.assertTrue(own.getBoolean("MealServed"),"she has brought the plate");var table=BlockPos.of(own.getLong("PlatePos131"));var fake=UncannyStories.actor(p,own,"CastFake");
        own.putBoolean("DinerTransformed133",true);own.putInt("DinerTransformAge133",own.getInt("UncannyAge")-300);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);
        p.moveTo(fake.position());own=step(f,p,place);h.assertTrue(UncannyStories.failed(own)&&own.getString("Failure").equals("stayed_after_closing"),"and catches them: "+own.getString("Failure"));
        own=again(f,p,place);
        h.assertTrue(!UncannyStories.failed(own)&&own.getInt("UncannyAge")<=5&&!own.getBoolean("DinerTransformed133")&&!own.getBoolean("DinerHosted127")&&!own.contains("Breakfast130")&&!own.getBoolean("MealServed")&&!own.getBoolean("SawSecond"),"the visit begins over: "+own);
        h.assertTrue(own.getBoolean("DinerGreeted127")&&own.contains("OriginalMeal"),"they are met at the door again, and there is a meal to come");
        h.assertTrue(DinerPlate.at(f.level(place),table)==null,"the plate she brought before has been cleared");
        fake=UncannyStories.actor(p,own,"CastFake");h.assertTrue(fake!=null&&fake.phase()==0&&fake.getMainHandItem().isEmpty(),"and the second waitress is nowhere to be seen");
    });}
    @AfterBatch(batch="uncanny_again_diner") public static void againDinerDone(ServerLevel l){close();}
    /** 0.4.826: the split feed's night, lost, can be had again: the parents alive in clean sheets, their door open, the bed not slept in. */
    @GameTest(template="empty",batch="uncanny_again_night",timeoutTicks=2400) public static void theLostNightCanBeHadAgain(GameTestHelper h){run(h,LabyrinthPlace.MISSING_SLEEP,(f,p)->{
        var place=LabyrinthPlace.MISSING_SLEEP;var b=f.base(place);var l=f.level(place);f.source(p,place);click(f,p,place,UncannyRooms.BED_AT);
        var own=f.own(p,place);own.putInt("UncannyAge",own.getInt("SecondSleepAge")+SplitFeedNight.WAKE_BEAT+40);own.putInt("DollLeg201",2);own.putInt("AtDoorAge201",own.getInt("UncannyAge")-SplitFeedNight.KNOB_TICKS);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);
        own=step(f,p,place);h.assertTrue(UncannyStories.failed(own)&&l.getBlockState(b.offset(SplitFeedNight.BED_A)).is(Blocks.RED_BED),"it has reached them");
        UncannyStories.setDoor(l,b.offset(UncannyRooms.PARENTS_DOOR),false);
        own=again(f,p,place);
        h.assertTrue(!UncannyStories.failed(own)&&own.getInt("Sleeps")==0&&!own.contains("Slaughter201")&&own.getInt("UncannyAge")<=5,"the night has not begun: "+own);
        for(var key:new String[]{"CastParentA","CastParentB"}){var parent=UncannyStories.actor(p,own,key);h.assertTrue(parent!=null&&parent.phase()==0&&parent.isSleeping(),"a parent is asleep in their bed: "+key);}
        for(var part:List.of(SplitFeedNight.BED_A,SplitFeedNight.BED_A.south(),SplitFeedNight.BED_B,SplitFeedNight.BED_B.south()))h.assertTrue(l.getBlockState(b.offset(part)).is(Blocks.BLUE_BED),"in clean sheets: "+l.getBlockState(b.offset(part)));
        h.assertTrue(SplitFeedNight.doorOpen(l,b),"with their door open");
        click(f,p,place,UncannyRooms.BED_AT);own=step(f,p,place);
        h.assertTrue(own.getInt("Sleeps")==2&&!UncannyStories.failed(own)&&UncannyStories.actor(p,own,"CastDoll").phase()==1,"the reader's bed can be slept in, and it is in the hall again");
    });}
    @AfterBatch(batch="uncanny_again_night") public static void againNightDone(ServerLevel l){close();}
    /**
     * 0.4.826: the cellar once overrun is put back for the next reader in, whoever they are. It was left as it was, grown to the walls, and
     * put out every reader who came after within five ticks of their coming, whether or not they had ever been there. A cellar that has not
     * been lost keeps what was cut and what grew (0.4.130), and one somebody is still working in is left to them.
     */
    @GameTest(template="empty",batch="uncanny_again_cellar",timeoutTicks=2400) public static void theOverrunCellarIsPutBackForTheNextReaderIn(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);fixture=f;var place=LabyrinthPlace.LAYERED_MAN;var p=f.player("cellar_again",place);var next=f.player("cellar_next",place);f.leave(next);
        f.chunks.hold(f.level(place),IndianLakeRooms.bounds(f.base(place),place));var l=f.level(place);var b=f.base(place);var wall=new BlockPos(6,-4,-16);var cut=new BlockPos(0,-2,-20);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the cellar is loaded"))
            .thenExecute(()->{l.setBlock(b.offset(wall),UncannyFleshBlock.at(wall),3);l.setBlock(b.offset(cut),Blocks.AIR.defaultBlockState(),3);})
            .thenWaitUntil(()->h.assertTrue(f.own(p,place).getBoolean("UncannyFailed")&&f.own(p,place).getString("Failure").equals("basement_overrun"),"grown to the walls, the cellar is lost"))
            .thenExecute(()->{f.leave(p);f.arrive(next,place);})
            .thenIdle(30)
            .thenExecute(()->{
                h.assertFalse(f.own(next,place).getBoolean("UncannyFailed"),"a reader who was never there is not put out of it as they come: "+f.own(next,place).getString("Failure"));
                h.assertTrue(l.isEmptyBlock(b.offset(wall)),"the walls are clear");h.assertTrue(UncannyFleshBlock.is(l.getBlockState(b.offset(cut))),"and he is whole");
                var shared=f.data().stateEntry(UncannyStories.WORLD,place.id()+":"+b.asLong());var worker=shared.hasUUID("Peeler")&&l.getEntity(shared.getUUID("Peeler")) instanceof LiteraryActor a?a:null;
                h.assertTrue(worker!=null&&worker.position().distanceTo(Vec3.atBottomCenterOf(b.offset(-3,-5,-19)))<2.5&&shared.getInt("Age")<100,"the worker is at his place, at the beginning: "+(worker==null?null:worker.position().subtract(Vec3.atLowerCornerOf(b)))+" "+shared.getInt("Age"));
                f.arrive(p,place);
            })
            .thenIdle(30)
            .thenExecute(()->h.assertTrue(!f.own(p,place).getBoolean("UncannyFailed")&&!f.own(next,place).getBoolean("UncannyFailed"),"and the one it caught can work there again beside them"))
            .thenSucceed();
    }
    @AfterBatch(batch="uncanny_again_cellar") public static void againCellarDone(ServerLevel l){close();}
    /** 0.4.201 (owner: "the player should only need to sleep once. You wake with mud on your feet."). */
    @GameTest(template="empty",batch="uncanny_sleep",timeoutTicks=2400) public static void oneSleepStartsTheNightAndNeverPutsTheReaderInTheEmptyBed(GameTestHelper h){run(h,LabyrinthPlace.MISSING_SLEEP,(f,p)->{
        var place=LabyrinthPlace.MISSING_SLEEP;var peer=f.player("sleep_peer",place);f.source(p,place);long time=f.level(place).getDayTime();
        var asleep=step(f,p,place);for(var key:new String[]{"CastParentA","CastParentB"}){var parent=UncannyStories.actor(p,asleep,key);h.assertTrue(parent!=null&&parent.isSleeping()&&parent.phase()==0&&parent.role()==LiteraryActor.UNCANNY_PARENT,"a parent is asleep in their bed before the night begins: "+key);}
        var doll=UncannyStories.actor(p,asleep,"CastDoll");h.assertTrue(doll!=null&&doll.phase()==0,"nothing is in the hall before the reader sleeps");
        click(f,p,place,UncannyRooms.BED_AT);
        h.assertTrue(f.own(p,place).getInt("Sleeps")==2&&f.own(p,place).getInt("NightClock")==7200&&!p.isSleeping(),"one genuine bed interaction moves straight to the missing night");h.assertTrue(f.level(place).getDayTime()==time&&f.own(peer,place).getInt("Sleeps")==0,"the world's day and the peer's night do not jump");h.assertTrue(p.position().distanceToSqr(Vec3.atCenterOf(f.base(place).offset(UncannyRooms.BED_AT)))>2,"the reader wakes beside the bed, not in it");
        click(f,p,place,UncannyRooms.BED_AT);h.assertTrue(f.own(p,place).getInt("NightClock")==7200,"there is no second sleep");
        f.reload();h.assertTrue(UncannyStories.locked(p),"the night holds the room across reload");
        var own=step(f,p,place);h.assertTrue(UncannyStories.actor(p,own,"CastDoll").phase()==1,"after waking, the figure is in the hall");
    });}
    @AfterBatch(batch="uncanny_sleep") public static void sleepDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_closed_door",timeoutTicks=2400) public static void aClosedParentsDoorAloneCannotStandInForBothKindsOfEvidence(GameTestHelper h){run(h,LabyrinthPlace.MISSING_SLEEP,(f,p)->{
        var place=LabyrinthPlace.MISSING_SLEEP;f.source(p,place);click(f,p,place,UncannyRooms.BED_AT);click(f,p,place,UncannyRooms.PARENTS_DOOR);
        h.assertTrue(!f.own(p,place).getBoolean("Ready")&&!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.MISSING_SLEEP),"closing a door without seeing direct and recorded forms grants nothing");h.assertTrue(f.own(p,place).getInt("Sleeps")==2,"the night began with the one sleep");
    });}
    @AfterBatch(batch="uncanny_parents_door201") public static void parentsDoorDone(ServerLevel l){close();}
    /** 0.4.201: at the parents' door the figure reaches for the knob. Left open, it goes in: the fail state, blood on the
     *  reader's screen, the parents dead in their red beds and the reader free to go and see them. */
    @GameTest(template="empty",batch="uncanny_parents_door201",timeoutTicks=2400) public static void theFigureReachingAnOpenParentsDoorKillsThemAndFailsTheNight(GameTestHelper h){run(h,LabyrinthPlace.MISSING_SLEEP,(f,p)->{
        var place=LabyrinthPlace.MISSING_SLEEP;var b=f.base(place);var l=f.level(place);f.source(p,place);
        // From their bed, as the reader comes up: how tired they are, that the reader should go to bed, and to leave the door open.
        // Run 1367: on a loaded runner the room's own ticks can greet the reader during the fixture's setup, so the greeting
        // starts here from nothing.
        var fresh=f.own(p,place);fresh.putInt("Greeted201",0);fresh.remove("GreetedAt201");LiteraryVignettes.save(f.data(),p.getUUID(),place,fresh);
        f.at(p,place,1.5,5,-16.5);var own=step(f,p,place);
        h.assertTrue(SplitFeedNight.greeted(own)==1,"the parents speak as soon as the reader is near enough to hear them");
        own=step(f,p,place);h.assertTrue(SplitFeedNight.greeted(own)==1,"a line at a time, a few seconds apart");
        for(int i=0;i<3;i++){own.putInt("UncannyAge",own.getInt("UncannyAge")+SplitFeedNight.GREET_GAP);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);own=step(f,p,place);}
        h.assertTrue(SplitFeedNight.greeted(own)==4&&SplitFeedNight.greeting(3).contains("door open"),"all four lines, the last asking for their door open");
        own.putInt("UncannyAge",own.getInt("UncannyAge")+SplitFeedNight.GREET_GAP*3);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);own=step(f,p,place);
        h.assertTrue(SplitFeedNight.greeted(own)==4,"and only once");
        // Shut before the sleep, it is open again on waking.
        UncannyStories.setDoor(l,b.offset(UncannyRooms.PARENTS_DOOR),false);click(f,p,place,UncannyRooms.BED_AT);
        own=f.own(p,place);var doll=UncannyStories.actor(p,own,"CastDoll");
        h.assertTrue(SplitFeedNight.doorOpen(l,b)&&!own.getBoolean("BlockedDoor"),"their door stands open as the night begins, even if the reader shut it before sleeping");
        own.putInt("UncannyAge",own.getInt("SecondSleepAge")+SplitFeedNight.WAKE_BEAT+40);own.putInt("DollLeg201",2);own.putInt("AtDoorAge201",own.getInt("UncannyAge")-SplitFeedNight.KNOB_TICKS+10);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);
        var standing=p.position();own=step(f,p,place);
        h.assertTrue(doll.gesture()==2&&!UncannyStories.failed(own),"at the door the hand goes to the knob first");
        own.putInt("UncannyAge",own.getInt("UncannyAge")+5);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);own=step(f,p,place);
        h.assertTrue(UncannyStories.failed(own)&&own.getString("Failure").equals("watched_the_hand_reach_the_door")&&own.contains("Slaughter201")&&!own.getBoolean("Ready"),"through the open door: the fail state");
        h.assertTrue(UncannySenses.view(p).contains("Slaughter201"),"the reader's client is told, for the red flash and the blood across the screen");
        for(var key:new String[]{"CastParentA","CastParentB"}){var parent=UncannyStories.actor(p,own,key);h.assertTrue(parent!=null&&parent.phase()==1&&parent.isSleeping(),"a parent lies dead in their bed: "+key);}
        h.assertTrue(l.getBlockState(b.offset(SplitFeedNight.BED_A)).is(net.minecraft.world.level.block.Blocks.RED_BED)&&l.getBlockState(b.offset(SplitFeedNight.BED_B)).is(net.minecraft.world.level.block.Blocks.RED_BED),"their sheets are soaked");
        h.assertTrue(p.position().distanceToSqr(standing)<.01&&!UncannyStories.locked(p),"the reader is left where they stood, free to go into the room");
        h.assertTrue(doll.phase()==0,"the figure is gone from the hall");
    });}
    /** A door the reader shut, having seen it: the knob rattles, the parents settle, and it folds away. */
    @AfterBatch(batch="uncanny_parents_shut201") public static void parentsShutDone(ServerLevel l){close();}
    // Its own batch: the two cases build the same room, and one shuts the door the other needs open.
    @GameTest(template="empty",batch="uncanny_parents_shut201",timeoutTicks=2400) public static void aDoorShutOnWhatWasComingHoldsWhenItTriesTheKnob(GameTestHelper h){run(h,LabyrinthPlace.MISSING_SLEEP,(f,p)->{
        var place=LabyrinthPlace.MISSING_SLEEP;var b=f.base(place);var l=f.level(place);f.source(p,place);click(f,p,place,UncannyRooms.BED_AT);
        var own=f.own(p,place);own.putBoolean("MarionetteSeen",true);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);
        click(f,p,place,UncannyRooms.PARENTS_DOOR);own=f.own(p,place);
        h.assertTrue(own.getBoolean("Ready")&&!SplitFeedNight.doorOpen(l,b),"shutting their door, having seen it, saves them");
        click(f,p,place,UncannyRooms.PARENTS_DOOR);h.assertTrue(!SplitFeedNight.doorOpen(l,b),"and it stays shut");
        own=f.own(p,place);own.putInt("UncannyAge",own.getInt("SecondSleepAge")+SplitFeedNight.WAKE_BEAT+40);own.putInt("DollLeg201",2);own.putInt("AtDoorAge201",own.getInt("UncannyAge")-SplitFeedNight.KNOB_TICKS);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);
        own=step(f,p,place);var doll=UncannyStories.actor(p,own,"CastDoll");
        h.assertTrue(own.getBoolean("DollGone201")&&doll.phase()==0&&!UncannyStories.failed(own)&&!own.contains("Slaughter201"),"it tries the knob, the door holds and it folds away");
        for(var key:new String[]{"CastParentA","CastParentB"})h.assertTrue(UncannyStories.actor(p,own,key).phase()==0,"the parents sleep on: "+key);
    });}
    @AfterBatch(batch="uncanny_closed_door") public static void bedroomDoorDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_peel",timeoutTicks=2400) public static void actualPeelingRetainsTheUnbreakableToolAndNeverTakesAnotherReadersProgress(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);fixture=f;var place=LabyrinthPlace.LAYERED_MAN;var p=f.player("cellar_reader",place);var peer=f.player("cellar_peer",place);f.chunks.hold(f.level(place),IndianLakeRooms.bounds(f.base(place),place));int[] next={0};int[] legacySlot={-1};CompoundTag[] originalKeyData={null};
        var cells=new ArrayList<BlockPos>();for(int z=-18;z>=UncannyRooms.KEY_CAVITY.getZ();z--){if(UncannyCellar.authored(0,-5,z))cells.add(new BlockPos(0,-5,z));var headroom=new BlockPos(0,-4,z);if(UncannyCellar.authored(0,-4,z)&&!headroom.equals(UncannyRooms.KEY_CAVITY))cells.add(headroom);}
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"cellar loaded")).thenExecute(()->{f.source(p,place);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(UncannyRegistry.CLEAVER.get()));f.at(p,place,.5,-5,-17);})
            .thenWaitUntil(()->h.assertTrue(next[0]>=cells.size()&&f.own(p,place).getBoolean("KeyReleased"),"the opening releases the original key"))
            .thenExecute(()->{h.assertTrue(p.getMainHandItem().getDamageValue()==0&&f.own(p,place).getInt("Peeled")>0&&f.own(p,place).getInt("Peeled")<=cells.size()&&f.own(peer,place).getInt("Peeled")==0,"native stripping retains the unbreakable blade and is personal");var id=f.own(p,place).getUUID("KeyEntity");f.reload();step(f,p,place);h.assertTrue(f.own(p,place).getUUID("KeyEntity").equals(id)&&!f.own(p,place).contains("OriginalKey"),"the finite key leaves custody once and is never reconstructed");var key=(ItemEntity)f.level(place).getEntity(id);h.assertTrue(key!=null&&key.getZ()<f.base(place).getZ()-19,"the key lies in the actual opened cavity");h.assertTrue(key.getItem().is(UncannyRegistry.CELLAR_KEY.get()),"the original is the dedicated cellar key");f.at(p,place,.5,-5,UncannyRooms.KEY_CAVITY.getZ()+.5);key.setPickUpDelay(0);key.playerTouch(p);h.assertTrue(key.isRemoved(),"native pickup transfers the finite original");h.assertTrue(f.own(p,place).getBoolean("Completed")&&p.getY()<f.base(place).getY()-1,"the actual owned-key pickup concludes immediately in the cellar");f.at(p,place,0,0,-6);step(f,p,place);f.read(p,place,LiteraryRooms.ending(place));h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.LAYERED_MAN)&&!WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.LAYERED_MAN),"the personally recovered key resolves only its reader");for(int i=0;i<p.getInventory().getContainerSize();i++){var current=p.getInventory().getItem(i);if(current.is(UncannyRegistry.CELLAR_KEY.get())){legacySlot[0]=i;originalKeyData[0]=current.get(DataComponents.CUSTOM_DATA).copyTag();var legacy=new ItemStack(LiteraryRegistry.KEY.get());legacy.applyComponents(current.getComponentsPatch());legacy.set(DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("Brass keepsake"));p.getInventory().setItem(i,legacy);break;}}h.assertTrue(legacySlot[0]>=0,"the finite carried key is available for legacy migration");peer.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(LiteraryRegistry.KEY.get()));f.at(p,place,40,0,40);})
            .thenWaitUntil(()->h.assertTrue(p.getInventory().getItem(legacySlot[0]).is(UncannyRegistry.CELLAR_KEY.get()),"native ticking converts a completed reader's legacy key outside the cellar"))
            .thenExecute(()->{var migrated=p.getInventory().getItem(legacySlot[0]);var data=migrated.get(DataComponents.CUSTOM_DATA);
                // Native Mother custody tracking may append carrier/time annotations while the migration waits.
                // Every pre-existing original tag must survive unchanged; additional provenance is legitimate.
                h.assertTrue(data!=null,"converted key retains its custom data");for(String field:originalKeyData[0].getAllKeys())h.assertTrue(Objects.equals(data.copyTag().get(field),originalKeyData[0].get(field)),"conversion preserves original key field "+field+": "+data+" against "+originalKeyData[0]);
                h.assertTrue(migrated.getHoverName().getString().equals("Brass keepsake"),"conversion keeps the player-given name: "+migrated.getHoverName().getString());
                h.assertTrue(peer.getOffhandItem().is(LiteraryRegistry.KEY.get()),"conversion leaves an unrelated Wheel key alone: "+peer.getOffhandItem()+", peer alive "+peer.isAlive());}).thenSucceed();
        h.onEachTick(()->{if(p.getMainHandItem().is(UncannyRegistry.CLEAVER.get())&&next[0]<cells.size()&&f.in.getServer().getTickCount()%8==0){if(!UncannyFleshBlock.is(f.level(place).getBlockState(f.base(place).offset(cells.get(next[0]))))){next[0]++;return;}var own=f.own(p,place);int before=own.getInt("Peeled");UncannyStories.peel(p,f.base(place),cells.get(next[0]),own);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);if(own.getInt("Peeled")==before+1)next[0]++;}});
    }
    @AfterBatch(batch="uncanny_peel") public static void peelDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_growth",timeoutTicks=2400) public static void sharedGrowthAndTheOriginalWorkersBrokenToolSurviveReload(GameTestHelper h){run(h,LabyrinthPlace.LAYERED_MAN,(f,p)->{
        var place=LabyrinthPlace.LAYERED_MAN;f.source(p,place);var worker=f.level(place).getEntitiesOfClass(LiteraryActor.class,IndianLakeRooms.bounds(f.base(place),place),a->a.role()==LiteraryActor.UNCANNY_PEELER).getFirst();var id=worker.getUUID();var tool=worker.getMainHandItem();h.assertTrue(!tool.isEmpty()&&tool.getDamageValue()>=tool.getMaxDamage()-9,"the actual worker starts with a worn original tool");
        var own=f.own(p,place);own.putInt("UncannyAge",800);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);f.reload();UncannyStories.arrive(p,place,own);h.assertTrue(f.level(place).getEntitiesOfClass(LiteraryActor.class,IndianLakeRooms.bounds(f.base(place),place),a->a.role()==LiteraryActor.UNCANNY_PEELER).size()==1&&worker.getUUID().equals(id),"saved staging never fabricates another exhausted worker");h.assertTrue(UncannyRooms.CELLAR_DOOR.getZ()>-10,"the true upper threshold and emergency ladder remain beyond the growth envelope");
    });}
    @AfterBatch(batch="uncanny_growth") public static void growthDone(ServerLevel l){close();}
    /** 0.4.171 (owner: tearing sounds, more dialogue): a cut tears audibly, and the worker tells the ledger's story a piece at a time. */
    @GameTest(template="empty",batch="uncanny_tear",timeoutTicks=2400) public static void cuttingTissueTearsAndTheWorkerTellsTheLedgersStory(GameTestHelper h){
        var place=LabyrinthPlace.LAYERED_MAN;var f=new LiteraryTests.Fixture(h);fixture=f;var p=f.player("uncanny_reader",place);f.chunks.hold(f.level(place),IndianLakeRooms.bounds(f.base(place),place));BlockPos[] cell={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the cellar is loaded")).thenExecute(()->{
            var own=f.own(p,place);UncannyStories.arrive(p,place,own);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);f.source(p,place);var b=f.base(place);
            for(int x=-3;x<=3&&cell[0]==null;x++)for(int y=-5;y<=-2&&cell[0]==null;y++)for(int z=-24;z<=-17&&cell[0]==null;z++)if(UncannyCellar.authored(x,y,z)&&UncannyFleshBlock.is(f.level(place).getBlockState(b.offset(x,y,z)))&&!(x==0&&y==-3&&z==-21))cell[0]=new BlockPos(x,y,z);
            h.assertTrue(cell[0]!=null,"the man's body is there to cut");
            p.teleportTo(f.level(place),b.getX()+cell[0].getX()+.5,b.getY()+cell[0].getY()+1,b.getZ()+cell[0].getZ()+2.5,180,0);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(UncannyRegistry.CLEAVER.get()));NativeTestPlayers.packets(p);
            own=f.own(p,place);h.assertTrue(UncannyStories.peel(p,b,cell[0],own)&&!UncannyFleshBlock.is(f.level(place).getBlockState(b.offset(cell[0]))),"the cleaver cuts the tissue away");LiteraryVignettes.save(f.data(),p.getUUID(),place,own);
        }).thenIdle(2).thenExecute(()->{
            var tears=UncannyRegistry.TEAR_VARIANTS.stream().map(v->v.get()).toList();
            h.assertTrue(NativeTestPlayers.packets(p).stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket sound&&tears.contains(sound.getSound().value())),"the cut is heard tearing");
            var own=f.own(p,place);own.putBoolean("CleaverTaken",true);
            for(int i=0;i<12;i++){NativeTestPlayers.packets(p);own.putInt("WorkerStory130",i*3);CellarDialogue.worker(p,own);}
            h.assertTrue(own.getInt("WorkerStory130")>0,"the worker's story moves on each time");
        }).thenSucceed();
    }
    @AfterBatch(batch="uncanny_tear") public static void tearDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_light",timeoutTicks=2400) public static void reverseMotionHasRealLightAndTheTrueDoorHasNativeHinges(GameTestHelper h){run(h,LabyrinthPlace.MOTION_LIGHT,(f,p)->{
        var place=LabyrinthPlace.MOTION_LIGHT;f.source(p,place);var state=f.level(place).getBlockState(f.base(place).offset(UncannyRooms.FLOOD));h.assertTrue(state.is(UncannyRegistry.PROP.get())&&UncannyPropBlock.light(state.setValue(UncannyPropBlock.STAGE,0))==15&&UncannyPropBlock.light(state.setValue(UncannyPropBlock.STAGE,1))==0,"the floodlight changes native emitted light, not just an overlay");
        h.assertTrue(f.level(place).getBlockState(f.base(place).offset(UncannyRooms.HINGED)).getBlock() instanceof DoorBlock,"the correct exit is an actual hinged door");click(f,p,place,UncannyRooms.HINGED);h.assertTrue(f.own(p,place).getBoolean("HingeSeen")&&!f.own(p,place).getBoolean("Ready"),"touching a hinge before witnessing the standoff is insufficient");
        var l=f.level(place);var b=f.base(place);var behind=UncannyRooms.FALSE_DOORS.get(0);var door=b.offset(behind);
        l.setBlock(door,UncannyPropBlock.of(UncannyPropBlock.Kind.FALSE_DOOR,Direction.SOUTH),3);l.setBlock(door.above(),UncannyPropBlock.of(UncannyPropBlock.Kind.FALSE_DOOR,Direction.SOUTH).setValue(UncannyPropBlock.STAGE,1),3);
        var own=f.own(p,place);own.putBoolean("FalseDoors",true);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);var key=place.id()+":"+b.asLong();var data=LabyrinthData.get(l.getServer());
        f.at(p,place,.5,0,-8.5);p.setYRot(180);p.setYHeadRot(180);p.setXRot(0);var pendulum=FoyerMotion.fitting(l,b);var motion=pendulum.swing.save();motion.putBoolean("Initialized",true);motion.putLong("Epoch",l.getGameTime()-2000);motion.putLong("LastSensed",l.getGameTime()-1000);motion.putLong("WeatherEpoch136",l.getGameTime()-350);pendulum.swing.load(motion);step(f,p,place);
        h.assertTrue(l.getBlockState(door).getValue(UncannyPropBlock.STAGE)==2&&(f.own(p,place).getInt("FalseAuto")&1)!=0,"with the light out in front of the reader, the unhinged frame behind them clicks open");
        click(f,p,place,FoyerMotion.PULL);step(f,p,place);
        h.assertTrue(l.getBlockState(door).getValue(UncannyPropBlock.STAGE)==0&&f.own(p,place).getInt("FalseAuto")==0,"the frame shuts again when the floodlight comes back on");
    });}
    @AfterBatch(batch="uncanny_light") public static void lightDone(ServerLevel l){close();}
    /** 0.4.826: the frames are the foyer's, for everybody in it: one opens when nobody there is looking, once, however the readers stand. */
    @GameTest(template="empty",batch="uncanny_frames",timeoutTicks=2400) public static void aFrameOpensOnceWhenNobodyThereIsLooking(GameTestHelper h){run(h,LabyrinthPlace.MOTION_LIGHT,(f,p)->{
        var place=LabyrinthPlace.MOTION_LIGHT;var peer=f.player("frames_peer",place);var l=f.level(place);var b=f.base(place);var door=b.offset(UncannyRooms.FALSE_DOORS.get(0));
        for(int y=0;y<2;y++)l.setBlock(door.above(y),UncannyPropBlock.of(UncannyPropBlock.Kind.FALSE_DOOR,Direction.EAST).setValue(UncannyPropBlock.STAGE,y),3);
        var pendulum=FoyerMotion.fitting(l,b);var motion=pendulum.swing.save();motion.putBoolean("Initialized",true);motion.putLong("Epoch",l.getGameTime()-2000);motion.putLong("LastSensed",l.getGameTime()-1000);motion.putLong("WeatherEpoch136",l.getGameTime()-350);pendulum.swing.load(motion);
        h.assertTrue(FoyerMotion.dark(l,b),"the floodlight is out");
        f.at(p,place,.5,0,-6.5);f.at(peer,place,.5,0,-7.5);turn(p,door);away(peer,door);
        NativeTestPlayers.flush(p);NativeTestPlayers.flush(peer);creaks(p);creaks(peer);
        for(int i=0;i<10;i++){
            step(f,p,place);h.assertTrue(l.getBlockState(door).getValue(UncannyPropBlock.STAGE)==0,"while one of them has the frame in sight it stays shut, after the one who looks, step "+i);
            step(f,peer,place);h.assertTrue(l.getBlockState(door).getValue(UncannyPropBlock.STAGE)==0,"while one of them has the frame in sight it stays shut, after the one who does not, step "+i);
        }
        away(p,door);
        for(int i=0;i<10;i++){step(f,p,place);step(f,peer,place);h.assertTrue(l.getBlockState(door).getValue(UncannyPropBlock.STAGE)==2,"with both their backs to it, it stands open, step "+i);}
        turn(p,door);
        for(int i=0;i<10;i++){step(f,p,place);step(f,peer,place);h.assertTrue(l.getBlockState(door).getValue(UncannyPropBlock.STAGE)==2,"and is still open when one of them looks round, step "+i);}
        NativeTestPlayers.flush(p);NativeTestPlayers.flush(peer);
        int mine=creaks(p),theirs=creaks(peer);
        h.assertTrue(mine>0&&theirs>0,"both of them heard it: "+mine+" and "+theirs);
        h.assertTrue(mine<=UncannyRooms.FALSE_DOORS.size()&&theirs<=UncannyRooms.FALSE_DOORS.size(),"each frame creaks once: "+mine+" and "+theirs);
    });}
    private static void turn(ServerPlayer p,BlockPos at){p.lookAt(EntityAnchorArgument.Anchor.EYES,at.getCenter());p.setYHeadRot(p.getYRot());}
    private static void away(ServerPlayer p,BlockPos at){turn(p,at);p.setYRot(p.getYRot()+180);p.setYHeadRot(p.getYRot());p.setXRot(0);}
    /** The creaks sent to a reader since the last time this was asked. */
    private static int creaks(ServerPlayer p){int n=0;for(var packet:NativeTestPlayers.packets(p))if(packet instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket sound&&sound.getSound().value()==net.minecraft.sounds.SoundEvents.WOODEN_TRAPDOOR_OPEN)n++;return n;}
    @AfterBatch(batch="uncanny_frames") public static void framesDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_buzzer",timeoutTicks=2400) public static void invitingTheVisitorDoesNotInviteOrResolveThePeer(GameTestHelper h){run(h,LabyrinthPlace.MOTION_LIGHT,(f,p)->{
        var place=LabyrinthPlace.MOTION_LIGHT;var peer=f.player("buzzer_peer",place);click(f,peer,place,UncannyRooms.INTERCOM);
        // 0.4.201: as the 0.4.116 canon has it, the button admits nothing before the warning scratched beside it is read.
        h.assertTrue(!f.own(peer,place).getBoolean("FoyerAdmitted136")&&!FoyerEncounter.warned(f.own(peer,place)),"before the scrawl beside it is read, the brass button admits nothing");
        f.source(peer,place);click(f,peer,place,UncannyRooms.INTERCOM);
        h.assertTrue(f.own(peer,place).getBoolean("FoyerAdmitted136")&&!f.own(p,place).getBoolean("FoyerAdmitted136"),"once read, the release admits only its own reader's visitor");
        f.source(p,place);var before=f.own(p,place).getUUID("CastVisitor");click(f,p,place,UncannyRooms.INTERCOM);
        h.assertTrue(f.own(p,place).getBoolean("UncannyFailed")&&f.own(peer,place).getBoolean("FoyerAdmitted136"),"each brass release keeps its own independent admission");h.assertTrue(before.equals(f.own(p,place).getUUID("CastVisitor"))&&!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.MOTION_LIGHT),"the same visitor remains and no survival is awarded");
    });}
    @AfterBatch(batch="uncanny_buzzer") public static void buzzerDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_mirror",timeoutTicks=2400) public static void theMirrorNeedsActualHealthAndItsFuelIsSavedOnlyForThatReader(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);fixture=f;var p=f.player("mirror_reader",LabyrinthPlace.MISSING_SLEEP);var peer=f.player("mirror_peer",LabyrinthPlace.MISSING_SLEEP);f.chunks.hold(f.in,IndianLakeRooms.bounds(f.base(LabyrinthPlace.MISSING_SLEEP),LabyrinthPlace.MISSING_SLEEP));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"real reader sections loaded")).thenIdle(80).thenExecute(()->{
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(UncannyRegistry.SMOKY_MIRROR.get()));p.setHealth(20);p.setInvulnerable(false);p.invulnerableTime=0;
            boolean woke=UncannySenses.wakeMirror(p);h.assertTrue(woke&&p.getHealth()==18&&UncannySenses.mirror(p),"native health loss after login protection buys sight; woke="+woke+" health="+p.getHealth()+" abilities="+p.getAbilities().invulnerable);
            f.reload();h.assertTrue(UncannySenses.mirror(p)&&!UncannySenses.mirror(peer),"fuel persists per reader");p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);h.assertTrue(!UncannySenses.mirror(p),"putting the mirror down removes the true view immediately");
        }).thenSucceed();
    }
    @AfterBatch(batch="uncanny_mirror") public static void mirrorDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_mirror_no_blood",timeoutTicks=2400) public static void absorptionAndInvulnerabilityCannotBuyBloodSight(GameTestHelper h){run(h,LabyrinthPlace.MISSING_SLEEP,(f,p)->{
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(UncannyRegistry.SMOKY_MIRROR.get()));p.setHealth(20);
        // Absorption is clamped to the player's max absorption, which is 0 without the effect: give it room, or the hearts never exist
        // and the case passed only while the fresh player's spawn invulnerability lasted.
        var cap=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_ABSORPTION);cap.setBaseValue(4);p.setAbsorptionAmount(4);p.invulnerableTime=0;
        h.assertTrue(p.getAbsorptionAmount()==4,"the absorption hearts are really there");
        h.assertTrue(!UncannySenses.wakeMirror(p)&&!UncannySenses.mirror(p)&&p.getHealth()==20,"absorbed damage is not a blood payment: health "+p.getHealth()+", absorption "+p.getAbsorptionAmount());p.setAbsorptionAmount(0);cap.setBaseValue(0);p.setGameMode(GameType.CREATIVE);h.assertTrue(!UncannySenses.wakeMirror(p)&&!UncannySenses.mirror(p),"invulnerability grants no free activation");
    });}
    @AfterBatch(batch="uncanny_mirror_no_blood") public static void noBloodDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_ring",timeoutTicks=2400) public static void theRingShowsOnlyTrackedNativeHumanoidsAndNeverGrantsWitness(GameTestHelper h){run(h,LabyrinthPlace.SECOND_WAITRESS,(f,p)->{
        var peer=f.player("ring_peer",LabyrinthPlace.SECOND_WAITRESS);p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(UncannyRegistry.BONE_RING.get()));var own=f.own(p,LabyrinthPlace.SECOND_WAITRESS);var fake=UncannyStories.actor(p,own,"CastFake");var theirs=UncannyStories.actor(peer,f.own(peer,LabyrinthPlace.SECOND_WAITRESS),"CastFake");f.at(p,LabyrinthPlace.SECOND_WAITRESS,-5,0,-20);
        var view=UncannySenses.view(p);var ids=new HashSet<Integer>();for(var row:view.getList("Sensed",Tag.TAG_COMPOUND))ids.add(((CompoundTag)row).getInt("Id"));
        h.assertTrue(ids.contains(fake.getId())&&!ids.contains(theirs.getId())&&view.getBoolean("Ring"),"a ring senses the actual nearby body without revealing a private peer's mimic");h.assertTrue(WitnessAccount.count(f.data(),p.getUUID())==0,"holding a magical item supplies no ending credit");
    });}
    @AfterBatch(batch="uncanny_ring") public static void ringDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_pause",timeoutTicks=2400) public static void aReadingMenuPausesThePersonalHazardWithoutRestockingAnything(GameTestHelper h){run(h,LabyrinthPlace.SECOND_WAITRESS,(f,p)->{
        var place=LabyrinthPlace.SECOND_WAITRESS;f.source(p,place);age(f,p,place,450);h.assertTrue(UncannyBreakfast.open(p,p.getMainHandItem())&&p.containerMenu instanceof LiteraryVignettes.Pages,"the original menu opens the actual reading UI");int age=f.own(p,place).getInt("UncannyAge");var original=f.own(p,place).getCompound("OriginalMeal").copy();for(int i=0;i<20;i++)step(f,p,place);h.assertTrue(f.own(p,place).getInt("UncannyAge")==age&&f.own(p,place).getCompound("OriginalMeal").equals(original),"menus pause danger without replacing finite custody");p.closeContainer();
    });}
    @AfterBatch(batch="uncanny_pause") public static void pauseDone(ServerLevel l){close();}
    /**
     * 0.4.272 (owner: "She needs to spawn invisible, untouchable, at start of hallway. Not teleport there after player has entered.
     * She needs to give player 3 seconds of grace"). She is made at the tunnel's start, unseen and with nothing to touch; once the
     * reader is well in and looking away she comes out where she stands, holds still for three seconds, then comes on at red.
     */
    @GameTest(template="empty",batch="uncanny_presence",timeoutTicks=2400) public static void theTunnelWomanWaitsUnseenAtTheStartAndComesOutWhereSheStands(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);fixture=f;var place=LabyrinthPlace.TUNNEL_PERIPHERY;var p=f.player("uncanny_reader",place);var b=f.base(place);f.chunks.hold(f.level(place),IndianLakeRooms.bounds(b,place));
        Vec3[] home={null};double[] before={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the actual tunnel and her body are loaded")).thenExecute(()->{
            var own=f.own(p,place);UncannyStories.arrive(p,place,own);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);
            var giant=UncannyStories.actor(p,own,"CastGiant");home[0]=Vec3.atBottomCenterOf(UncannyStories.giantHome(f.level(place),b));
            h.assertTrue(giant!=null&&giant.phase()==0&&giant.position().distanceTo(home[0])<.01,"she is made at the start of the tunnel, unseen: "+(giant==null?"missing":giant.position()+" phase "+giant.phase()));
            h.assertTrue(giant.waitingUnseen()&&!giant.isPickable()&&!giant.isAttackable()&&!giant.isPushable()&&!giant.canBeCollidedWith(),"waiting, she has nothing to aim at, strike, push or bump into");
            f.at(p,place,.5,0,-14.5);p.setYRot(180);p.setYHeadRot(180);p.setXRot(0);own=f.own(p,place);own.putInt("UncannyAge",240);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);own=step(f,p,place);
            h.assertTrue(own.getBoolean("TunnelStarted127")&&own.contains(UncannyStories.OUT)&&giant.phase()==1&&giant.position().distanceTo(home[0])<.01,"well in, looking away, at a red light: she comes out where she stood and stands still: "+giant.position()+" phase "+giant.phase());
            h.assertTrue(!own.getBoolean("Read_Source")&&giant.isPickable(),"no paper-reading gate, and out she is a body again");before[0]=giant.distanceToSqr(p);
        }).thenIdle(30).thenExecute(()->{
            var own=f.own(p,place);var giant=UncannyStories.actor(p,own,"CastGiant");
            h.assertTrue(UncannyStories.grace(own)&&giant.position().distanceTo(home[0])<.01&&!UncannyStories.failed(own),"inside her three seconds she has not moved: "+giant.position()+" age "+own.getInt("UncannyAge")+" out "+own.getInt(UncannyStories.OUT));
        }).thenWaitUntil(()->{var giant=UncannyStories.actor(p,f.own(p,place),"CastGiant");h.assertTrue(giant.phase()==2&&giant.distanceToSqr(p)<before[0]-1,"after them she comes on at red: "+giant.position()+" phase "+giant.phase()+" age "+f.own(p,place).getInt("UncannyAge"));})
        .thenExecute(()->{var giant=UncannyStories.actor(p,f.own(p,place),"CastGiant");h.assertTrue(giant.getBbHeight()<=2.8&&giant.getY()>=b.getY()-.01,"the stooped collision body stays inside the actual tunnel");}).thenSucceed();
    }
    @AfterBatch(batch="uncanny_presence") public static void presenceDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_diner_exit",timeoutTicks=2400) public static void theDinerHasTwoRealReachableExteriorDoors(GameTestHelper h){run(h,LabyrinthPlace.SECOND_WAITRESS,(f,p)->{
        var place=LabyrinthPlace.SECOND_WAITRESS;var l=f.level(place);var b=f.base(place);var staff=b.offset(-10,0,-6);h.assertTrue(l.getBlockState(b.offset(0,0,-3)).getBlock() instanceof DoorBlock&&l.getBlockState(staff).getBlock() instanceof DoorBlock,"the front and staff exits are separate native doorways");
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);f.at(p,place,-8.5,0,-5.5);p.gameMode.useItemOn(p,l,ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(staff.getCenter(),Direction.EAST,staff,false));h.assertTrue(l.getBlockState(staff).getValue(DoorBlock.OPEN),"ordinary block use opens the staff door beside the till");
        p.move(MoverType.SELF,new Vec3(-3,0,0));h.assertTrue(p.getX()<staff.getX()&&!l.getBlockState(p.blockPosition().below()).isAir(),"the staff door actually crosses to a supported outside landing");
    });}
    @AfterBatch(batch="uncanny_diner_exit") public static void dinerExitDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_house_safety",timeoutTicks=2400) public static void theHomeBasementHasNoStairPitsAndItsTwoRoutesReachRealLandings(GameTestHelper h){run(h,LabyrinthPlace.LAYERED_MAN,(f,p)->{
        var place=LabyrinthPlace.LAYERED_MAN;var l=f.level(place);var b=f.base(place);
        for(int x=-8;x<=8;x++)for(int z=-30;z<=-1;z++)h.assertTrue(!l.getBlockState(b.offset(x,-7,z)).isAir(),"the house foundation closes every lower void at "+x+","+z);
        h.assertTrue(l.getBlockState(b.offset(-4,0,-24)).getBlock() instanceof BedBlock&&l.getBlockState(b.offset(6,0,-7)).is(UncannyRegistry.FURNITURE.get()),"the upper floor is a furnished home with a bed and kitchen");
        p.setNoGravity(false);f.at(p,place,.5,0,-5.5);for(int i=0;i<60;i++)p.move(MoverType.SELF,new Vec3(0,-.55,-.2));h.assertTrue(p.getY()>=b.getY()-5.01&&p.getY()<b.getY()-4.8&&p.getZ()<b.getZ()-11,"ordinary collision descends the five supported stair treads into the cellar: "+p.position().subtract(Vec3.atLowerCornerOf(b)));
        for(int i=0;i<90;i++)p.move(MoverType.SELF,new Vec3(0,-.08,.15));h.assertTrue(p.getY()>=b.getY()-.01&&p.getZ()>b.getZ()-6,"native step-up returns from the cellar to the home: "+p.position().subtract(Vec3.atLowerCornerOf(b)));
        f.at(p,place,-5.5,-5,-9.5);h.assertTrue(p.onClimbable(),"the emergency route starts on an actual backed ladder");
        for(int y=-5;y<=0;y++)h.assertTrue(l.getBlockState(b.offset(-6,y,-10)).getBlock() instanceof LadderBlock&&!l.getBlockState(b.offset(-7,y,-10)).isAir(),"every rung has a real supporting wall");h.assertTrue(!l.getBlockState(b.offset(-5,-1,-10)).isAir(),"the ladder emerges beside a supported upper landing");
    });}
    @AfterBatch(batch="uncanny_house_safety") public static void houseSafetyDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="uncanny_unread_foyer",timeoutTicks=2400) public static void theFoyerCyclesAndRecoversItsSameVisitorWithoutReadingOrDuplicatingIt(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);fixture=f;var place=LabyrinthPlace.MOTION_LIGHT;var p=f.player("foyer_arrival",place);f.chunks.hold(f.level(place),IndianLakeRooms.bounds(f.base(place),place));UUID[] original={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the actual courtyard is loaded"))
            .thenWaitUntil(()->h.assertTrue(f.own(p,place).getBoolean("FoyerThreat136")&&UncannyStories.actor(p,f.own(p,place),"CastVisitor")!=null&&UncannyStories.actor(p,f.own(p,place),"CastVisitor").phase()==1,"the actual dark sensor times out and unseen sounds precede the original visitor before the scrawl is read"))
            .thenExecute(()->{var own=f.own(p,place);var a=UncannyStories.actor(p,own,"CastVisitor");h.assertTrue(!own.getBoolean("Read_Source")&&a!=null&&a.phase()==1,"a real visitor becomes visible during darkness without a reading gate");original[0]=a.getUUID();for(int x=-6;x<=6;x++)for(int z=-24;z<=-16;z++){var floor=f.base(place).offset(x,-1,z);h.assertTrue(f.level(place).getBlockState(floor).is(Blocks.GRAVEL)&&f.level(place).getBlockState(floor.below()).isCollisionShapeFullBlock(f.level(place),floor.below()),"the actual gravel yard retains its supported floor after the native light cycles");}for(int x=-2;x<=2;x++)for(int y=0;y<=3;y++)h.assertTrue(f.level(place).getBlockState(f.base(place).offset(x,y,-15)).isAir(),"the courtyard wall leaves a real sightline behind the foyer glazing");h.assertTrue(f.level(place).getBrightness(net.minecraft.world.level.LightLayer.BLOCK,a.blockPosition().above())>=2,"actual propagated light reaches the visitor while the floodlight is off");var spill=f.level(place).getBlockState(f.base(place).offset(-3,3,-12));h.assertTrue(spill.is(UncannyRegistry.FURNITURE.get())&&UncannyFurnitureBlock.light(spill)>0,"a physical foyer light keeps the silhouette readable");a.discard();})
            .thenWaitUntil(()->h.assertTrue(UncannyStories.actor(p,f.own(p,place),"CastVisitor")!=null,"a genuinely missing body is recovered only after its native sections settle"))
            .thenExecute(()->{var a=UncannyStories.actor(p,f.own(p,place),"CastVisitor");h.assertTrue(original[0].equals(a.getUUID())&&f.level(place).getEntitiesOfClass(LiteraryActor.class,IndianLakeRooms.bounds(f.base(place),place),e->e.role()==LiteraryActor.UNCANNY_VISITOR).size()==1,"the saved identity returns once, without a duplicate visitor");})
            .thenSucceed();
    }
    @AfterBatch(batch="uncanny_unread_foyer") public static void unreadFoyerDone(ServerLevel l){close();}
    /** 0.4.852: a mark in the way dug to the cellar's key does not keep the key from anybody. */
    @GameTest(template="empty",batch="uncanny_key_left",timeoutTicks=2400)
    public static void aMarkInTheDugOutWayDoesNotKeepTheKey(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);fixture=f;var place=LabyrinthPlace.LAYERED_MAN;var p=f.player("cellar_after",place);var l=f.level(place);var b=f.base(place);f.chunks.hold(l,IndianLakeRooms.bounds(b,place));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"cellar loaded")).thenExecute(()->{f.source(p,place);f.at(p,place,.5,-5,-17);
            for(int z=-18;z>=UncannyRooms.KEY_CAVITY.getZ();z--)for(int y=-5;y<=-4;y++)l.setBlock(b.offset(0,y,z),Blocks.AIR.defaultBlockState(),3);
            boolean drawn=false;for(int z=-18;z>=UncannyRooms.KEY_CAVITY.getZ()&&!drawn;z--)for(var side:List.of(Direction.EAST,Direction.WEST,Direction.DOWN))if(!drawn)drawn=NavigationAids.placeChalk(l,b.offset(0,-4,z),side,Direction.NORTH);h.assertTrue(drawn,"somebody has drawn on the wall of it");})
        .thenIdle(12).thenExecute(()->h.assertTrue(f.own(p,place).getBoolean("KeyReleased"),"the key is there")).thenSucceed();
    }
    @AfterBatch(batch="uncanny_key_left") public static void aMarkInTheDugOutWayDoesNotKeepTheKeyDone(ServerLevel l){close();}
}
