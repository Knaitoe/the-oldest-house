package io.github.knaitoe.theoldesthouse.gametest;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;
/** Native input, real durations, finite original custody, independent readers and recognized upgrades. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_service") @PrefixGameTestTemplate(false)
public final class ServiceFollowupTests {
 private static LiteraryTests.Fixture f;private static NovelTests.Fixture archive;
 private static final LabyrinthPlace D=LabyrinthPlace.SECOND_WAITRESS;
 private static void close(){if(f!=null){f.close();f=null;}if(archive!=null){for(var p:archive.players)NativeTestPlayers.remove(p);archive.players.clear();archive.close();archive=null;}}
 private static ServerPlayer diner(GameTestHelper h,String name){f=new LiteraryTests.Fixture(h);var p=f.player(name,D);f.chunks.hold(f.out,IndianLakeRooms.bounds(f.base(D),D));return p;}
 private static CompoundTag step(ServerPlayer p){var own=f.own(p,D);UncannyStories.reader(p,f.base(D),D,own);LiteraryVignettes.save(f.data(),p.getUUID(),D,own);return own;}
 @AfterBatch(batch="service_menu133") public static void menuDone(ServerLevel l){close();}
 @GameTest(template="empty",batch="service_menu133",timeoutTicks=2400)
 public static void menuShowsFoodThenEveryOriginalWordOnReuseWithoutCounterNarration(GameTestHelper h){var p=diner(h,"menu133");
  h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"actual diner resident")).thenExecute(()->{
   step(p);var menu=UncannyBreakfast.menu(p);var id=menu.get(DataComponents.CUSTOM_DATA).copyTag().getUUID("UncannyMenu");p.setItemInHand(InteractionHand.MAIN_HAND,menu);menu.use(f.out,p,InteractionHand.MAIN_HAND);var pages=(LiteraryVignettes.Pages)p.containerMenu;
   h.assertTrue(pages.original().get(DataComponents.WRITTEN_BOOK_CONTENT).pages().getFirst().raw().getString().contains("Pancakes")&&!pages.original().get(DataComponents.CUSTOM_DATA).copyTag().getBoolean("MenuNarrative133")&&!f.own(p,D).getBoolean("Read_Source"),"first native view contains food only");p.closeContainer();f.reload();menu.use(f.out,p,InteractionHand.MAIN_HAND);pages=(LiteraryVignettes.Pages)p.containerMenu;
   String all=pages.original().get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(x->x.raw().getString()).collect(java.util.stream.Collectors.joining(" ")).replaceAll("\\s+"," ").strip();h.assertTrue(all.equals(UncannyTexts.log(D).replaceAll("\\s+"," ").strip())&&p.getMainHandItem()==menu&&menu.get(DataComponents.CUSTOM_DATA).copyTag().getUUID("UncannyMenu").equals(id),"reuse shows the exact full narrative on the same original across reload");p.closeContainer();
   var at=f.base(D).offset(UncannyRooms.source(D));p.moveTo(at.getX()+2,at.getY(),at.getZ()+.5);p.gameMode.useItemOn(p,f.out,ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),Direction.EAST,at,false));h.assertTrue(p.containerMenu==p.inventoryMenu&&f.out.getBlockState(at).getValue(UncannyPropBlock.STAGE)==1&&f.out.isEmptyBlock(f.base(D).offset(UncannyRooms.account(D))),"the counter is a till; no duplicate ledger remains");
   var peer=f.player("menu_peer",D);h.assertTrue(!UncannyBreakfast.open(peer,menu),"a peer cannot assign another original menu to their own history");
  }).thenSucceed();
 }
 @AfterBatch(batch="service_portions133") public static void portionsDone(ServerLevel l){close();}
 @GameTest(template="empty",batch="service_portions133",timeoutTicks=2400)
 public static void sevenRealEatingActionsPreserveOriginalsAndAnInterruptedBiteConsumesNothing(GameTestHelper h){
  var p=diner(h,"portions133");h.onEachTick(()->{if(p.isUsingItem())p.doTick();}); // Embedded connections need their ordinary native player tick.
  var at=f.base(D).offset(5,1,-19);var clock=new ItemStack(Items.CLOCK);CustomData.update(DataComponents.CUSTOM_DATA,clock,t->t.putUUID("OriginalClock",UUID.randomUUID()));UUID[] id={null};
  var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"table resident")).thenExecute(()->{
   var own=step(p);var meal=ItemStack.parseOptional(p.registryAccess(),own.getCompound("OriginalMeal"));id[0]=meal.get(DataComponents.CUSTOM_DATA).copyTag().getUUID("UncannyMeal");own.remove("OriginalMeal");own.putBoolean("MealReleased",true);own.putBoolean("MealServed",true);own.putLong("PlatePos131",at.asLong());LiteraryVignettes.save(f.data(),p.getUUID(),D,own);h.assertTrue(DinerPlate.place(f.out,at,meal)&&meal.isEmpty(),"finite original leaves saved custody for the real table");f.at(p,D,5.5,0,-17.2);
   for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.STONE,64));h.assertTrue(!DinerPlate.use(p,at)&&!DinerPlate.at(f.out,at).meal.isEmpty(),"a full inventory refuses an occupied-hand overwrite");p.getInventory().clearContent();p.setItemInHand(InteractionHand.MAIN_HAND,clock);
   var peer=f.player("meal_peer",D);f.at(peer,D,7.5,0,-17.5);h.assertTrue(!DinerPlate.use(peer,at),"the peer cannot consume this original serving");h.assertTrue(DinerPlate.use(p,at)&&p.isUsingItem()&&p.getUseItem().is(UncannyRegistry.MEAL.get()),"plate input starts the actual native food-use state");
  }).thenIdle(1).thenExecute(()->h.assertTrue(NativeTestPlayers.packets(p).stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket),"owning client receives native eating metadata")).thenIdle(8).thenExecute(p::stopUsingItem).thenIdle(3).thenExecute(()->{
   h.assertTrue(p.getMainHandItem()==clock&&UncannyMealItem.bites(DinerPlate.at(f.out,at).meal)==0&&!f.own(p,D).getBoolean("MealEaten127"),"interruption restores both originals without consuming a portion");var plate=DinerPlate.at(f.out,at);plate.loadWithComponents(plate.saveWithFullMetadata(p.registryAccess()),p.registryAccess());f.reload();
  });
  for(int i=1;i<=7;i++){final int bite=i;seq.thenExecute(()->h.assertTrue(DinerPlate.use(p,at)&&p.isUsingItem(),"start actual native portion "+bite)).thenWaitUntil(()->{var plate=DinerPlate.at(f.out,at);h.assertTrue(!p.isUsingItem()&&(bite==7?plate==null:plate!=null&&UncannyMealItem.bites(plate.meal)==bite),"complete native eating duration "+bite);}).thenExecute(()->{
   h.assertTrue(p.getMainHandItem()==clock&&f.own(p,D).getInt("MealPortions133")==bite&&f.own(p,D).getBoolean("DinerTransformed133")&&!f.own(p,D).getBoolean("UncannyFailed"),"actual completed bite changes only the reader while restoring the exact hand object");if(bite<7){var meal=DinerPlate.at(f.out,at).meal;h.assertTrue(meal.get(DataComponents.CUSTOM_DATA).copyTag().getUUID("UncannyMeal").equals(id[0])&&meal.get(DataComponents.CUSTOM_MODEL_DATA).value()/10==bite,"the same original loses one visible slice");}
  });}seq.thenSucceed();
 }
 @AfterBatch(batch="service_follow133") public static void followDone(ServerLevel l){close();}
 @GameTest(template="empty",batch="service_follow133",timeoutTicks=2400)
 public static void herOriginalBodyFollowsAroundFurnitureAndTimeTransformsHerWithoutEating(GameTestHelper h){var p=diner(h,"follow133");LiteraryActor[] a={null};UUID[] id={null};double[] before={0};
  h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"serving aisle resident")).thenExecute(()->{
   var own=step(p);a[0]=UncannyStories.actor(p,own,"CastFake");id[0]=a[0].getUUID();a[0].moveTo(Vec3.atBottomCenterOf(f.base(D).offset(3,0,-19)));a[0].appearance(LiteraryActor.UNCANNY_FALSE_WAITRESS,2);a[0].noPhysics=false;a[0].setNoGravity(false);own.putBoolean("SecondPlaced131",true);own.putInt("SecondManifestAge131",0);own.putBoolean("DinerFlow130",true);own.putBoolean("DinerHosted127",true);own.putBoolean("DinerRealReturned130",true);own.putInt("UncannyAge",600);own.putBoolean("MealServed",true);own.putBoolean("MealReleased",true);LiteraryVignettes.save(f.data(),p.getUUID(),D,own);f.at(p,D,.5,0,-13.5);before[0]=a[0].distanceToSqr(p);step(p);
  }).thenIdle(90).thenExecute(()->{
   h.assertTrue(a[0].getUUID().equals(id[0])&&a[0].distanceToSqr(p)<before[0]-10&&f.out.noCollision(a[0],a[0].getBoundingBox().deflate(.001)),"the same solid original follows through the actual aisle");var own=f.own(p,D);own.putLong("BoothPressureNext130",0);own.putInt("DinerPresence133",3595);LiteraryVignettes.save(f.data(),p.getUUID(),D,own);var menu=UncannyBreakfast.menu(p);p.setItemInHand(InteractionHand.MAIN_HAND,menu);menu.use(f.out,p,InteractionHand.MAIN_HAND);step(p);p.closeContainer();step(p);own=f.own(p,D);h.assertTrue(own.getBoolean("DinerTransformed133")&&own.getString("DinerTransformCause133").equals("time")&&!own.getBoolean("MealEaten127")&&a[0].phase()==3,"café time, including reading, transforms her without eating");f.reload();h.assertTrue(f.own(p,D).getUUID("CastFake").equals(id[0]),"reload retains original identity");
  }).thenSucceed();
 }
 @AfterBatch(batch="service_followed201") public static void followedDone(ServerLevel l){close();}
 /** 0.4.201 (owner: "the second waitress should eventually transform after following the player"). */
 @GameTest(template="empty",batch="service_followed201",timeoutTicks=2400)
 public static void herOriginalBodyChangesAfterFollowingAReaderAwayFromTheTable(GameTestHelper h){var p=diner(h,"followed201");LiteraryActor[] a={null};UUID[] id={null};
  h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"serving aisle resident")).thenExecute(()->{
   var own=step(p);a[0]=UncannyStories.actor(p,own,"CastFake");id[0]=a[0].getUUID();a[0].moveTo(Vec3.atBottomCenterOf(f.base(D).offset(3,0,-19)));a[0].appearance(LiteraryActor.UNCANNY_FALSE_WAITRESS,2);a[0].noPhysics=false;a[0].setNoGravity(false);own.putBoolean("SecondPlaced131",true);own.putInt("SecondManifestAge131",0);own.putBoolean("DinerFlow130",true);own.putBoolean("DinerHosted127",true);own.putBoolean("DinerRealReturned130",true);own.putInt("UncannyAge",600);own.putBoolean("MealServed",true);own.putBoolean("MealReleased",true);LiteraryVignettes.save(f.data(),p.getUUID(),D,own);f.at(p,D,.5,0,-13.5);step(p);
  }).thenIdle(40).thenExecute(()->{
   var own=f.own(p,D);h.assertTrue(own.getInt("DinerFollowed201")>0&&!own.getBoolean("DinerTransformed133")&&a[0].phase()==2,"away from the table she follows, still a waitress: "+own.getInt("DinerFollowed201"));
   own.putInt("DinerFollowed201",UncannyDiner.FOLLOWED_UNTIL_SHE_CHANGES-5);LiteraryVignettes.save(f.data(),p.getUUID(),D,own);
  }).thenIdle(20).thenExecute(()->{
   var own=f.own(p,D);h.assertTrue(own.getBoolean("DinerTransformed133")&&own.getString("DinerTransformCause133").equals("followed")&&!own.getBoolean("MealEaten127")&&a[0].phase()==3&&a[0].getUUID().equals(id[0]),"followed long enough, the same original changes without the reader eating anything");
   h.assertTrue(!UncannyStories.failed(own)&&!own.getBoolean("Ready"),"changing is not yet a catch; the front door is still a way out");
  }).thenSucceed();
 }
 @AfterBatch(batch="service_till133") public static void tillDone(ServerLevel l){close();}
 @GameTest(template="empty",batch="service_till133",timeoutTicks=2400)
 public static void theActualTillCrossingAndConfirmedHouseLandingConcludeOnlyThatReadersEncounter(GameTestHelper h){var p=diner(h,"till133");var peer=f.player("till_peer",D);var b=f.base(D);var door=b.offset(-10,0,-6);var home=f.origin.offset(0,0,20);var back=new LabyrinthData.Waypoint(f.in.dimension(),Vec3.atBottomCenterOf(home),0);f.chunks.hold(f.in,new AABB(home).inflate(4));
  h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"both actual landings resident")).thenExecute(()->{
   step(p);for(var at:BlockPos.betweenClosed(home.offset(-2,-1,-2),home.offset(2,-1,2)))f.in.setBlock(at,Blocks.STONE.defaultBlockState(),18);f.data().pushReturn(p.getUUID(),back);f.data().pushReturn(peer.getUUID(),back);f.at(p,D,-8.5,0,-5.5);LabyrinthDoors.tickPlayer(p,f.origin);p.gameMode.useItemOn(p,f.out,ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(door.getCenter(),Direction.EAST,door,false));h.assertTrue(f.out.getBlockState(door).getValue(DoorBlock.OPEN)&&!f.own(p,D).getBoolean("Completed")&&f.data().returnDepth(p.getUUID())==1,"opening consumes no return and grants nothing");p.move(MoverType.SELF,new Vec3(-2.5,0,0));LabyrinthDoors.tickPlayer(p,f.origin);
  }).thenWaitUntil(()->h.assertTrue(p.serverLevel()==f.in&&f.own(p,D).getBoolean("Completed"),"actual native crossing lands at the saved House return")).thenExecute(()->{
   h.assertTrue(p.position().distanceToSqr(back.pos())<.01&&WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.SECOND_WAITRESS)&&f.data().returnDepth(p.getUUID())==0&&f.data().returnDepth(peer.getUUID())==1&&!f.own(peer,D).getBoolean("Completed"),"only the real departing reader receives this conclusion");f.reload();h.assertTrue(f.own(p,D).getBoolean("DinerTillReturned133"),"confirmed return is saved");
  }).thenSucceed();
 }
 @AfterBatch(batch="service_sun133") public static void sunDone(ServerLevel l){close();}
 @GameTest(template="empty",batch="service_sun133",timeoutTicks=2400)
 public static void nativeMiningBreaksBothPaintedSunBoardsThroughHouseProtection(GameTestHelper h){f=new LiteraryTests.Fixture(h);var place=LabyrinthPlace.PAINTED_INTERIOR;var p=f.player("sun133",place);f.chunks.hold(f.level(place),IndianLakeRooms.bounds(f.base(place),place));
  h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"sun resident")).thenExecute(()->{var at=f.base(place).offset(UncannyRooms.PARLOR_BOARD);f.at(p,place,.5,0,-12.5);var e=new PlayerInteractEvent.LeftClickBlock(p,at,Direction.SOUTH,PlayerInteractEvent.LeftClickBlock.Action.START);NeoForge.EVENT_BUS.post(e);h.assertTrue(e.isCanceled()&&f.level(place).isEmptyBlock(at)&&f.level(place).isEmptyBlock(at.below())&&f.own(p,place).getBoolean("BoardOpened"),"real mining input clears both sun halves");f.reload();h.assertTrue(f.own(p,place).getBoolean("BoardOpened"),"saved opened state survives");}).thenSucceed();
 }
 @AfterBatch(batch="service_plea133") public static void pleaDone(ServerLevel l){close();}
 @GameTest(template="empty",batch="service_plea133",timeoutTicks=2400)
 public static void continuingPhysicalRetreatProducesFurtherSpacedPleasOnce(GameTestHelper h){f=new LiteraryTests.Fixture(h);var place=LabyrinthPlace.LAYERED_MAN;var p=f.player("plea133",place);var b=f.base(place);f.chunks.hold(f.level(place),IndianLakeRooms.bounds(b,place));
  h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"cellar resident")).thenExecute(()->{var own=f.own(p,place);var shared=f.data().stateEntry(UncannyStories.WORLD,place.id()+":"+b.asLong());f.at(p,place,.5,-5,-19);CellarDialogue.actions(p,b,own,shared);f.at(p,place,.5,-2,-12);CellarDialogue.actions(p,b,own,shared);LiteraryVignettes.save(f.data(),p.getUUID(),place,own);h.assertTrue(own.getInt("RetreatPleaStage133")==1,"first retreat starts the plea");}).thenIdle(1).thenExecute(()->h.assertTrue(NativeTestPlayers.messages(p).stream().anyMatch(x->x.contains("Come back")),"first call reaches the native connection")).thenIdle(47).thenExecute(()->{f.at(p,place,.5,0,-9);var own=f.own(p,place);CellarDialogue.actions(p,b,own,f.data().stateEntry(UncannyStories.WORLD,place.id()+":"+b.asLong()));LiteraryVignettes.save(f.data(),p.getUUID(),place,own);h.assertTrue(own.getInt("RetreatPleaStage133")==2,"further retreat advances once");}).thenIdle(1).thenExecute(()->h.assertTrue(NativeTestPlayers.messages(p).stream().anyMatch(x->x.contains("Please! ...please")),"further desperate plea reaches the native connection")).thenIdle(70).thenExecute(()->{f.at(p,place,.5,0,-5);var own=f.own(p,place);CellarDialogue.actions(p,b,own,f.data().stateEntry(UncannyStories.WORLD,place.id()+":"+b.asLong()));LiteraryVignettes.save(f.data(),p.getUUID(),place,own);h.assertTrue(!own.contains("RetreatPleaStage133"),"final plea stops the sequence");}).thenSucceed();
 }
 @AfterBatch(batch="service_archive133") public static void archiveDone(ServerLevel l){close();}
 @GameTest(template="empty",batch="service_archive133",timeoutTicks=2400)
 public static void namedDrawersHoldTwentyOneFiniteOriginalPapersAndTakenLeavesNeverRestock(GameTestHelper h){
  archive=new NovelTests.Fixture(h,58200,LabyrinthPlace.ZAMPANO_COURTYARD);var a=archive;var l=a.l;var b=a.b;HouseSavedData.get(l.getServer()).markInteriorInitialized();a.chunks.hold(l,IndianLakeRooms.bounds(b,LabyrinthPlace.ZAMPANO_COURTYARD));var p=NativeTestPlayers.survival(h,"files133");a.players.add(p);p.teleportTo(l,b.getX()+10.1,b.getY()+1,b.getZ()-21.5,0,0);p.hasChangedDimension();p.setNoGravity(true);
  h.startSequence().thenWaitUntil(()->h.assertTrue(a.chunks.ready(),"archive resident")).thenExecute(()->{
   var ids=new HashSet<UUID>();for(int i=0;i<7;i++)for(int y=0;y<3;y++){var drawer=(ServiceFittingEntity)l.getBlockEntity(b.offset(ArchiveReaderFiles.stack(i).above(y)));var paper=drawer.getItem(0);h.assertTrue(paper.has(DataComponents.WRITTEN_BOOK_CONTENT)&&paper.get(DataComponents.CUSTOM_DATA).copyTag().getString("FiledUnder133").equals(ArchiveReaderFiles.NAMES[i]),"each named drawer contains its actual original");ids.add(paper.get(DataComponents.CUSTOM_DATA).copyTag().getUUID("ArchivePaper133"));}h.assertTrue(ids.size()==21,"twenty-one distinct native originals");var at=b.offset(ArchiveReaderFiles.stack(0).above(1));var drawer=(ServiceFittingEntity)l.getBlockEntity(at);var paper=drawer.getItem(0);h.assertTrue(paper.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().getLast().raw().getString().contains("            landing"),"selected page winds through native text");p.gameMode.useItemOn(p,l,ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),Direction.WEST,at,false));h.assertTrue(p.containerMenu instanceof ChestMenu&&l.getBlockState(at).getValue(ServiceFittingBlock.ACTIVE),"native use pulls the actual drawer");h.assertTrue(!((ChestMenu)p.containerMenu).quickMoveStack(p,0).isEmpty()&&drawer.isEmpty(),"native transfer takes the actual paper");p.closeContainer();drawer.loadWithComponents(drawer.saveWithFullMetadata(l.registryAccess()),l.registryAccess());a.reload();drawer.file(0,1);h.assertTrue(drawer.isEmpty()&&p.getInventory().items.stream().anyMatch(s->ItemStack.matches(s,paper)),"reload and attempted reseeding cannot replace the taken original");
  }).thenSucceed();
 }
 @AfterBatch(batch="service_appliances133") public static void appliancesDone(ServerLevel l){close();}
 @GameTest(template="empty",batch="service_appliances133",timeoutTicks=2400)
 public static void nativeBathroomAndKitchenControlsOperateAndFinishTheirCycle(GameTestHelper h){var p=diner(h,"controls133");var l=f.out;var b=f.base(D);
  h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"actual café resident")).thenExecute(()->{
   for(var rel:List.of(DinerDetails.TOILET,DinerDetails.BASIN,DinerDetails.DRYER,DinerDetails.SOAP,new BlockPos(4,1,-31),new BlockPos(6,1,-31),new BlockPos(8,1,-31))){var at=b.offset(rel);p.moveTo(at.getX()+.5,at.getY(),at.getZ()+(rel.getX()>10?1.7:2.7));p.gameMode.useItemOn(p,l,ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),Direction.SOUTH,at,false));h.assertTrue(l.getBlockState(at).getValue(ServiceFittingBlock.ACTIVE),"native input operates each actual bathroom/kitchen control");}
   h.assertTrue(l.getBlockState(b.offset(DinerDetails.BATH_DOOR)).is(UncannyRegistry.RESTROOM_DOOR.get())&&l.getBlockState(b.offset(13,-1,-26)).is(UncannyRegistry.material("bathroom_floor"))&&l.getBlockState(b.offset(10,2,-26)).is(UncannyRegistry.material("diner_wall"))&&l.getBlockState(b.offset(11,2,-26)).is(UncannyRegistry.material("bathroom_wall"))&&l.getBlockState(b.offset(16,2,-26)).is(UncannyRegistry.material("diner_wall"))&&l.getBlockState(b.offset(DinerDetails.ROACH)).getCollisionShape(l,b.offset(DinerDetails.ROACH)).isEmpty()&&!ServiceFittingGeometry.parts(ServiceFittingBlock.Kind.ROACH,false,0).equals(ServiceFittingGeometry.parts(ServiceFittingBlock.Kind.ROACH,false,6)),"the restroom has a solid door in the diner's own wall, tile only on its inside, and the small roach animates without obstructing the floor");
  }).thenIdle(130).thenExecute(()->{
   for(var rel:List.of(DinerDetails.TOILET,DinerDetails.BASIN,DinerDetails.DRYER,new BlockPos(6,1,-31),new BlockPos(8,1,-31)))h.assertTrue(!l.getBlockState(b.offset(rel)).getValue(ServiceFittingBlock.ACTIVE),"native scheduled controls finish their cycle");
  }).thenSucceed();
 }
}
