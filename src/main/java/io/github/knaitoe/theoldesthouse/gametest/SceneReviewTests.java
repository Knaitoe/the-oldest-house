package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(TheOldestHouse.MOD_ID+"_multiplayer")
@PrefixGameTestTemplate(false)
public final class SceneReviewTests {
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static Fixture active;
    private static final class Fixture implements AutoCloseable{
        final GameTestHelper h;final LabyrinthPlace place;final ServerLevel level;final BlockPos origin,base;
        final NativeTestChunks chunks=new NativeTestChunks();final List<ServerPlayer> players=new ArrayList<>();
        HouseSavedData oldHouse;LabyrinthData oldData;boolean started,ready;
        Fixture(GameTestHelper h,LabyrinthPlace p,int coordinate){this.h=h;place=p;level=HouseTestLevel.get(h.getLevel().getServer(),NovelRooms.dimension(p));origin=new BlockPos(coordinate,0,coordinate);base=LabyrinthPlaces.base(origin,p);chunks.hold(level,SceneReview.area(base,p));active=this;}
        void start(){oldHouse=HouseSavedData.get(level.getServer());oldData=data();var house=new HouseSavedData();house.markSpawned(origin);house.markInteriorInitialized();var store=level.getServer().overworld().getDataStorage();store.set("the_oldest_house",house);var d=new LabyrinthData();d.setBuilt(LabyrinthBuilder.VERSION,origin);store.set("the_oldest_house_labyrinth",d);started=true;}
        LabyrinthData data(){return LabyrinthData.get(level.getServer());}
        void put(BlockPos rel,net.minecraft.world.level.block.state.BlockState state){level.setBlock(base.offset(rel),state,F);}
        void put(int x,int y,int z,Block b){put(new BlockPos(x,y,z),b.defaultBlockState());}
        ServerPlayer player(String name){var p=NativeTestPlayers.survival(h,name);p.setNoGravity(true);players.add(p);return p;}
        void at(ServerPlayer p,double x,double y,double z){p.teleportTo(level,base.getX()+x,base.getY()+y,base.getZ()+z,180,0);p.connection.resetPosition();p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);}
        void look(ServerPlayer p,BlockPos rel){p.lookAt(EntityAnchorArgument.Anchor.EYES,base.offset(rel).getCenter());}
        void click(ServerPlayer p,BlockPos rel){at(p,rel.getX()+.5,rel.getY(),rel.getZ()+2.5);look(p,rel);var at=base.offset(rel);NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.SOUTH,at,false)));}
        CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(data(),p.getUUID(),place);}
        void save(ServerPlayer p,CompoundTag own){LiteraryVignettes.save(data(),p.getUUID(),place,own);}
        void source(ServerPlayer p){click(p,LiteraryRooms.source(place));var menu=(LiteraryVignettes.Pages)p.containerMenu;menu.clickMenuButton(p,100+menu.original().get(DataComponents.WRITTEN_BOOK_CONTENT).pages().size()-1);p.closeContainer();}
        void away(ServerPlayer p){p.teleportTo(h.getLevel(),.5,100,.5,0,0);p.connection.resetPosition();}
        void done(){close();h.succeed();}
        @Override public void close(){if(active!=this)return;players.forEach(NativeTestPlayers::remove);LiteraryVignettes.clearAll();NovelVignettes.clearAll();if(started&&place==LabyrinthPlace.BARN_WELL)Farmstead.forget(level.getServer(),origin);
            var area=SceneReview.area(base,place);for(var e:level.getEntitiesOfClass(Entity.class,area))e.discard();
            if(started){for(var at:BlockPos.betweenClosed(BlockPos.containing(area.minX,area.minY,area.minZ),BlockPos.containing(area.maxX,area.maxY,area.maxZ)))level.setBlock(at,Blocks.AIR.defaultBlockState(),F);
                var store=level.getServer().overworld().getDataStorage();store.set("the_oldest_house",oldHouse);store.set("the_oldest_house_labyrinth",oldData);}chunks.close();active=null;}
    }
    private static void run(GameTestHelper h,LabyrinthPlace p,int coordinate,Consumer<Fixture> check){var f=new Fixture(h,p,coordinate);h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"wait for actual native chunk and entity readiness")).thenExecute(()->{f.ready=true;f.start();check.accept(f);});}
    private static void cleanup(){if(active!=null)active.close();}
    @AfterBatch(batch="review_books") public static void booksDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_well") public static void wellDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_witch") public static void witchDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_archive") public static void archiveDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_fan") public static void fanDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_fan_way_on") public static void fanWayOnDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_hunter_cover") public static void hunterCoverDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_witch_interval") public static void witchIntervalDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_source_custody") public static void sourceCustodyDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_live_collision_guard") public static void collisionGuardDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_farm_stock") public static void farmStockDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_farm_migration") public static void farmMigrationDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_farm_edges") public static void farmEdgesDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_well_pause") public static void wellPauseDone(ServerLevel l){cleanup();}
    @AfterBatch(batch="review_next_room0827") public static void nextRoomDone(ServerLevel l){cleanup();}

    /**
     * 0.4.827: a room is finished while a reader stands in the next one. The House's rooms lie one over the other, twenty-four blocks
     * from floor to floor, and the last two passes over a new room were left out for good when a reader was within twenty-four blocks of
     * it, rock between them or not: the miniatures' room kept a lectern standing on its bedside table.
     */
    @GameTest(template="empty",batch="review_next_room0827",timeoutTicks=2400)
    public static void aRoomIsFinishedThoughAReaderStandsInTheOneAboveIt(GameTestHelper h){run(h,LabyrinthPlace.MINIATURES,559500,f->{
        var reader=f.player("review_next_room");f.at(reader,.5,24,-12.5);
        LiteraryRooms.build(f.level,f.base,f.place);SceneReview.fresh(f.level,f.origin,f.place);
        var last=SceneHuntReview.prepareFresh(f.level,f.origin,f.place);
        h.assertTrue(last!=null,"a reader in the room above keeps this one from being finished");
        h.startSequence().thenWaitUntil(()->h.assertTrue(last.tick(),"the last pass is being laid")).thenExecute(()->{
            var paper=f.level.getBlockState(f.base.offset(LiteraryRooms.source(f.place)));
            h.assertTrue(paper.is(HouseBlocks.VIGNETTE_DETAIL.get()),"its paper lies on its table, where a lectern stood: "+paper);
            // Somebody in the room itself still keeps every pass out of it.
            SceneHuntReview.forget(f.level.getServer(),f.origin,f.place);f.at(reader,.5,0,-12.5);
            h.assertTrue(SceneHuntReview.prepareFresh(f.level,f.origin,f.place)==null,"nothing in a room changes round a reader who is in it");
            f.done();
        });
    });}

    @GameTest(template="empty",batch="review_books",timeoutTicks=2400)
    public static void realShelfQuillAndLaidOriginalRemainPrivateThroughSpeechAndRecovery(GameTestHelper h){run(h,LabyrinthPlace.CONFESSION,552000,f->{
        LiteraryRooms.build(f.level,f.base,f.place);SceneReview.fresh(f.level,f.origin,f.place);
        var owner=f.player("review_book_owner");var peer=f.player("review_book_peer");var spectator=f.player("review_book_spectator");spectator.setGameMode(GameType.SPECTATOR);
        f.at(owner,.5,0,-3);LiteraryVignettes.onArrive(owner,f.place);f.source(owner);
        f.click(owner,SceneReview.BLANK_SHELF);f.click(owner,SceneReview.BLANK_SHELF);h.assertTrue(owner.getInventory().countItem(Items.WRITABLE_BOOK)==1,"the real shelf yields one finite personal blank quill");
        f.click(spectator,SceneReview.BLANK_SHELF);h.assertTrue(spectator.getInventory().countItem(Items.WRITABLE_BOOK)==0,"a spectator cannot supply a journal");
        var quill=owner.getInventory().removeItemNoUpdate(0);quill.set(DataComponents.CUSTOM_NAME,Component.literal("Original shelf quill"));peer.setItemInHand(InteractionHand.MAIN_HAND,quill);f.away(owner);
        f.at(peer,1.5,0,-18);LiteraryVignettes.onArrive(peer,f.place);f.source(peer);f.at(peer,1.5,0,-18);f.look(peer,new BlockPos(1,1,-22));
        h.startSequence().thenIdle(50).thenExecute(()->{
            h.assertTrue(!f.own(peer).hasUUID("Journal")&&f.own(peer).getInt("Chapter")==0,"carrying another reader's actual quill cannot start a transcript");
            var original=peer.getMainHandItem().copy();peer.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);f.away(peer);
            owner.setItemInHand(InteractionHand.MAIN_HAND,original);f.click(owner,SceneReview.BOOK_TRAY);var laid=ConfessionBooks.tableBook(owner,f.own(owner));h.assertTrue(laid!=null&&owner.getMainHandItem().isEmpty(),"the native original actually leaves the hand and rests on the shared table");var id=laid.getUUID();
            spectator.setGameMode(GameType.SURVIVAL);spectator.setShiftKeyDown(true);f.click(spectator,SceneReview.BOOK_TRAY);h.assertTrue(laid.isAlive()&&spectator.getInventory().countItem(Items.WRITABLE_BOOK)==0,"another reader cannot recover the owner's table original");f.away(spectator);
            f.at(owner,1.5,0,-18);f.look(owner,new BlockPos(1,1,-22));
            h.startSequence().thenIdle(70).thenExecute(()->{
                var own=f.own(owner);var same=ConfessionBooks.tableBook(owner,own);h.assertTrue(same!=null&&same.getUUID().equals(id)&&own.hasUUID("Journal")&&!own.getString("JournalText").isBlank(),"actual speech writes into the same native laid quill");
                var components=same.getItem().copy();owner.setShiftKeyDown(true);f.click(owner,SceneReview.BOOK_TRAY);
                var recovered=owner.getInventory().items.stream().filter(s->s.is(Items.WRITABLE_BOOK)).findFirst().orElseThrow();
                h.assertTrue(!same.isAlive()&&ItemStack.isSameItemSameComponents(components,recovered)&&!f.own(owner).hasUUID("TableJournal"),"recovery returns exact surviving components, without an extra copy");
                f.click(owner,SceneReview.BLANK_SHELF);h.assertTrue(owner.getInventory().countItem(Items.WRITABLE_BOOK)==1&&WitnessAccount.count(f.data(),peer.getUUID())==0,"the shelf never refills and peer progress stays personal");f.done();
            });
        });
    });}

    @GameTest(template="empty",batch="review_well",timeoutTicks=2400)
    public static void coveredWaitAndOneSilhouetteFollowActualSharedLidWithoutPeerCredit(GameTestHelper h){run(h,LabyrinthPlace.BARN_WELL,552500,f->{
        NovelRooms.build(f.level.getServer(),f.level,f.base,f.place);var owner=f.player("review_well_owner");var peer=f.player("review_well_peer");var observer=f.player("review_well_observer");observer.setGameMode(GameType.SPECTATOR);
        f.at(owner,.5,-12,-22.5);f.at(peer,4.5,0,-20.5);f.at(observer,.5,-12,-22.5);
        var lid=(WellCoverBlockEntity)f.level.getBlockEntity(f.base.offset(NovelRooms.WELL));
        h.startSequence().thenIdle(30).thenExecute(()->{
            var own=NovelVignettes.personal(f.data(),owner.getUUID());h.assertTrue(NovelVignettes.coveredWait(owner,own)&&!NovelVignettes.coveredWait(peer,NovelVignettes.personal(f.data(),peer.getUUID()))&&!NovelVignettes.coveredWait(observer,NovelVignettes.personal(f.data(),observer.getUUID())),"only the actual living reader enters the personal wait");
            h.assertTrue(lid.progress()>0&&lid.progress()<WellCoverBlockEntity.CLOSE_TICKS&&f.level.getBlockState(lid.getBlockPos()).getValue(WellCoverBlock.OPEN),"the single lid moves slowly before sealing, irrespective of observers");
        });
        h.startSequence().thenIdle(190).thenExecute(()->{
            h.assertTrue(!f.level.getBlockState(lid.getBlockPos()).getValue(WellCoverBlock.OPEN)&&lid.closure(0)==1,"occupied time finally seals the native lid");
            var own=NovelVignettes.personal(f.data(),owner.getUUID());own.putInt("WellTicks",NovelVignettes.WELL_WAIT-1);NovelVignettes.save(f.data(),owner.getUUID(),own);f.at(peer,.5,-12,-22.5);
        });
        h.startSequence().thenIdle(215).thenExecute(()->{
            h.assertTrue(!NovelVignettes.coveredWait(owner,NovelVignettes.personal(f.data(),owner.getUUID()))&&NovelVignettes.coveredWait(peer,NovelVignettes.personal(f.data(),peer.getUUID()))&&!f.level.getBlockState(lid.getBlockPos()).getValue(WellCoverBlock.OPEN),"the second reader continues their own occupied wait");
            f.at(owner,.5,-2,-22.5);
        });
        h.startSequence().thenIdle(265).thenExecute(()->{
            h.assertTrue(f.level.getBlockState(lid.getBlockPos()).getValue(WellCoverBlock.OPEN)&&NovelVignettes.coveredWait(peer,NovelVignettes.personal(f.data(),peer.getUUID())),"a completed reader can leave without ending or resetting a peer's wait");
            owner.move(MoverType.SELF,new Vec3(0,4,0));
        });
        h.startSequence().thenIdle(280).thenExecute(()->{
            h.assertTrue(WitnessAccount.has(f.data(),owner.getUUID(),WitnessAccount.Story.BARN_WELL)&&!WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.BARN_WELL)&&!WitnessAccount.has(f.data(),observer.getUUID(),WitnessAccount.Story.BARN_WELL),"only physical ascent resolves; another player's open lid and spectators confer no credit");
            h.assertTrue(SceneClock.time(3,900,6000)==12500&&f.level.getBlockState(f.base.offset(NovelRooms.CARVING)).is(NovelRegistry.CARVINGS.get()),"the original dusk and initials remain exact");f.done();
        });
    });}

    @GameTest(template="empty",batch="review_farm_stock",timeoutTicks=2400)
    public static void nativeFarmPensContainStockAndSharedFinitePetsAndFoodSurviveReload(GameTestHelper h){run(h,LabyrinthPlace.BARN_WELL,557000,f->{
        NovelRooms.build(f.level.getServer(),f.level,f.base,f.place);
            h.assertTrue(Farmstead.whole(f.data(),f.origin)&&Farmstead.ready(f.data(),f.origin),"the farm is built whole before its first visitor; nothing lays it out again");
            var owner=f.player("farm_food_owner");var peer=f.player("farm_pet_peer");f.at(owner,4.5,0,-14.5);f.at(peer,4.5,0,-12.5);
            NovelVignettes.onArrive(owner,f.place);NovelVignettes.onArrive(peer,f.place);
            var animals=f.level.getEntitiesOfClass(Mob.class,Farmstead.area(f.base),m->m.getPersistentData().getBoolean("HouseBarnAnimal"));
            h.assertTrue(animals.size()==7,"two actual cows, two sheep and three chickens spawn once");
            for(var a:animals){a.setNoAi(true);var rail=new BlockPos(f.base.getX()+(a instanceof net.minecraft.world.entity.animal.Chicken?15:8),f.base.getY(),a.blockPosition().getZ());
                double edge=rail.getX()+f.level.getBlockState(rail).getCollisionShape(f.level,rail).bounds().minX;a.move(MoverType.SELF,new Vec3(9,0,0));
                h.assertTrue(a.getBoundingBox().maxX<=edge+.002,"native collision holds livestock inside the closed barn pens: type="+a.getType()+", body="+a.getBoundingBox()+", fence="+f.level.getBlockState(rail)+", edge="+edge);}
            f.at(owner,6.5,0,-28.5);owner.move(MoverType.SELF,new Vec3(5,0,0));h.assertTrue(owner.getX()<f.base.getX()+8.6,"a real survival body cannot pass the closed pen gate");
            var left=f.level.getBlockState(f.base.offset(-15,0,-28));h.assertTrue(left.is(Blocks.SPRUCE_FENCE)&&left.getValue(FenceBlock.NORTH)&&left.getValue(FenceBlock.SOUTH),"the field's west side has continuous native rails");
            var cache=(BarrelBlockEntity)f.level.getBlockEntity(f.base.offset(Farmstead.FOOD));h.assertTrue(cache.getItem(0).is(Items.BREAD)&&cache.getItem(0).getCount()==6&&cache.getItem(2).getCount()==2,"the finite native feed barrel contains actual edible food and pet meat");
            var pets=f.level.getEntitiesOfClass(TamableAnimal.class,Farmstead.area(f.base),a->a.getPersistentData().getBoolean("HouseFarmPet"));h.assertTrue(pets.size()==2,"one native dog and one native cat are shared");
            for(int i=0;i<2;i++){var pet=pets.get(i);var reader=i==0?owner:peer;pet.setNoAi(true);pet.setNoGravity(true);reader.teleportTo(f.level,pet.getX(),pet.getY(),pet.getZ()+1,0,0);reader.connection.resetPosition();reader.hasChangedDimension();reader.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.COOKED_BEEF));
                h.assertTrue(LabyrinthEncounters.feedStray(reader,pet,InteractionHand.MAIN_HAND)&&reader.getMainHandItem().isEmpty(),"native one-meat taming consumes food and keeps the actual pet");
                h.assertTrue(io.github.knaitoe.theoldesthouse.opening.CompanionOrders.issue(pet,reader,io.github.knaitoe.theoldesthouse.opening.CompanionOrders.Order.STAY),"the real owner can issue Stay");pet.setHealth(7);
            }
            cache.clearContent();var animalIds=animals.stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet());var petIds=pets.stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet());
            var save=f.data().save(new CompoundTag(),f.level.registryAccess());f.level.getServer().overworld().getDataStorage().set("the_oldest_house_labyrinth",LabyrinthData.FACTORY.deserializer().apply(save,f.level.registryAccess()));
            Farmstead.stock(owner);Farmstead.stock(peer);BarnFarm.animals(owner);Farmstead.fresh(f.level,f.origin);
            h.assertTrue(cache.isEmpty()&&f.level.getEntitiesOfClass(Mob.class,Farmstead.area(f.base),m->m.getPersistentData().getBoolean("HouseBarnAnimal")).stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet()).equals(animalIds),"native reload and a peer arrival never replenish food or recreate livestock");
            h.assertTrue(pets.stream().allMatch(a->a.isAlive()&&a.getHealth()==7&&a.isOrderedToSit()&&petIds.contains(a.getUUID())),"both original owned Stay pets retain native health and identity");
            for(var pet:pets)pet.discard();Farmstead.stock(owner);Farmstead.stock(peer);
            h.assertTrue(f.level.getEntitiesOfClass(TamableAnimal.class,Farmstead.area(f.base),a->a.getPersistentData().getBoolean("HouseFarmPet")).isEmpty()&&WitnessAccount.count(f.data(),owner.getUUID())==0&&WitnessAccount.count(f.data(),peer.getUUID())==0,"dead or removed pets stay gone, and food/taming confer no ending credit");f.done();
    });}

    /** The farm's blocks that a pass could change, skipping what grows, flows or decays by itself. */
    private static List<net.minecraft.world.level.block.state.BlockState> farm(Fixture f){
        var out=new ArrayList<net.minecraft.world.level.block.state.BlockState>();
        for(int x=-23;x<=23;x++)for(int y=-2;y<=12;y++)for(int z=-45;z<=4;z++){var s=f.level.getBlockState(f.base.offset(x,y,z));
            if(s.getBlock() instanceof CropBlock||s.getBlock() instanceof FarmBlock||s.getBlock() instanceof LeavesBlock||s.is(NovelRegistry.WELL_COVER.get())||!s.getFluidState().isEmpty()||s.is(Blocks.GRASS_BLOCK)||s.is(Blocks.DIRT)||s.is(Blocks.SHORT_GRASS)||s.is(Blocks.FERN))continue;out.add(s);}
        return out;
    }
    /** 0.4.164: the owner's "fix the mess": the farm is one build, and every pass that used to lay itself over the last leaves it alone. */
    @GameTest(template="empty",batch="review_farm_migration",timeoutTicks=2400)
    public static void theFarmBuiltWholeIsNeverLaidOverByTheOlderFarmPasses(GameTestHelper h){run(h,LabyrinthPlace.BARN_WELL,557500,f->{
        NovelRooms.build(f.level.getServer(),f.level,f.base,f.place);
        var original=(LecternBlockEntity)f.level.getBlockEntity(f.base.offset(-4,0,-17));var book=original.getBook().copy();var ribbon=f.level.getBlockEntity(f.base.offset(NovelRooms.RIBBON));
        var before=farm(f);
        h.assertTrue(!ScenePolish.applies(f.place)&&!SceneCraft.applies(f.place)&&!VignetteArchitecture.applies(f.place)&&!SceneShells.shapes(f.place),"no polish, composition, architecture or shell pass applies to the farm");
        // Every pass that once dressed it, run again; and the farm's own checkpoint forgotten, as an explicit rebuild would.
        Farmstead.forget(f.level.getServer(),f.origin);Farmstead.fresh(f.level,f.origin);
        ScenePolish.forget(f.level.getServer(),f.origin,f.place);ScenePolish.polishOnce(f.level,f.origin,f.place);
        SceneCraft.craftOnce(f.level,f.origin,f.place);VignetteArchitecture.decorateOnce(f.level,f.origin,f.place);SceneSupportRepairs.repairOnce(f.level,f.origin,f.place);
        h.startSequence().thenIdle(40).thenExecute(()->{
            var after=farm(f);int changed=0;for(int i=0;i<Math.min(before.size(),after.size());i++)if(!before.get(i).equals(after.get(i)))changed++;
            h.assertTrue(after.equals(before),"the farm stands exactly as it was built: "+changed+" blocks changed, "+before.size()+" -> "+after.size());
            h.assertTrue(f.level.getBlockEntity(f.base.offset(-4,0,-17))==original&&ItemStack.isSameItemSameComponents(original.getBook(),book)&&f.level.getBlockEntity(f.base.offset(NovelRooms.RIBBON))==ribbon,"the original paper and the ribbon barrel are the same native blocks");
            f.done();
        });
    });}

    /** 0.4.164: the barn's pens inside its walls, the yard's rails, the well's head and the shed's things, each standing on what holds it. */
    @GameTest(template="empty",batch="review_farm_edges",timeoutTicks=2400)
    public static void theBarnPensShedAndWellStandAsOneBuild(GameTestHelper h){run(h,LabyrinthPlace.BARN_WELL,558500,f->{
        NovelRooms.build(f.level.getServer(),f.level,f.base,f.place);
        h.startSequence().thenIdle(5).thenExecute(()->{
            // The barn: stone footing and board walls to the eaves on both long sides, nothing of the pens in the wall line.
            for(int z=-34;z<=-17;z++)for(int x:new int[]{5,15}){var foot=f.level.getBlockState(f.base.offset(x,0,z));
                h.assertTrue(foot.is(Blocks.COBBLESTONE)||foot.is(Blocks.MOSSY_COBBLESTONE),"the barn's wall stands on stone at x="+x+" z="+z+": "+foot);
                for(int y=1;y<=4;y++)h.assertTrue(f.level.getBlockState(f.base.offset(x,y,z)).is(NovelRegistry.FARM_MATERIAL.get()),"the barn's wall is boarded to the eaves at x="+x+" y="+y+" z="+z);}
            for(int x=8;x<=11;x++)for(int y=0;y<=3;y++)h.assertTrue(f.level.getBlockState(f.base.offset(x,y,-17)).isAir(),"the big doorway is open");
            h.assertTrue(FarmMaterialBlock.is(f.level.getBlockState(f.base.offset(6,0,-17)),FarmMaterialBlock.Kind.DOOR)&&FarmMaterialBlock.is(f.level.getBlockState(f.base.offset(13,3,-17)),FarmMaterialBlock.Kind.DOOR),"its two doors stand slid back along the wall");
            h.assertTrue(f.level.getBlockState(f.base.offset(10,8,-25)).is(Blocks.DARK_OAK_LOG)&&f.level.getBlockState(f.base.offset(5,5,-25)).is(Blocks.DARK_OAK_STAIRS),"a gambrel from eave to ridge");
            for(int x:new int[]{6,7,13,14}){var front=f.level.getBlockState(f.base.offset(x,0,-21));h.assertTrue(front.is(Blocks.SPRUCE_FENCE)&&(front.getValue(FenceBlock.EAST)||front.getValue(FenceBlock.WEST)),"the pen's front rail joins across at x="+x);}
            for(int x:new int[]{8,12})for(int y=0;y<=2;y++)h.assertTrue(f.level.getBlockState(f.base.offset(x,y,-25)).is(Blocks.STRIPPED_SPRUCE_LOG),"the loft's posts stand at the pen rails");
            // The yard: continuous rails and one closed gate.
            for(int x:new int[]{11,15})for(int z=-10;z<=-4;z++){var rail=f.level.getBlockState(f.base.offset(x,0,z));
                if(x==11&&z==-7){h.assertTrue(rail.is(Blocks.SPRUCE_FENCE_GATE)&&!rail.getValue(FenceGateBlock.OPEN),"the yard has one real closed gate");continue;}
                h.assertTrue(rail.is(Blocks.SPRUCE_FENCE)&&rail.getValue(FenceBlock.NORTH)&&rail.getValue(FenceBlock.SOUTH),"the yard's rails join at x="+x+" z="+z);}
            // The well: the shaft, its ladder and stone bottom, the cover, the initials; the windlass high enough to climb out under.
            h.assertTrue(f.level.getBlockState(f.base.offset(0,-13,-23)).is(Blocks.MOSSY_COBBLESTONE)&&f.level.getBlockState(f.base.offset(0,-2,-23)).is(Blocks.LADDER)&&f.level.getBlockState(f.base.offset(NovelRooms.WELL)).is(NovelRegistry.WELL_COVER.get())&&f.level.getBlockState(f.base.offset(NovelRooms.CARVING)).is(NovelRegistry.CARVINGS.get()),"the shaft, ladder, cover and initials are where the story keeps them");
            for(int y=2;y<=3;y++)h.assertTrue(f.level.getBlockState(f.base.offset(0,y,-23)).getCollisionShape(f.level,f.base.offset(0,y,-23)).isEmpty(),"clear above the ladder's top at y="+y);
            h.assertTrue(f.level.getBlockState(f.base.offset(0,4,-23)).is(Blocks.SPRUCE_LOG),"the windlass spans the posts three blocks above the mouth");
            for(int x:new int[]{-2,2})for(int y=0;y<=5;y++)h.assertTrue(f.level.getBlockState(f.base.offset(x,y,-23)).is(Blocks.STRIPPED_SPRUCE_LOG),"the posts carry the well's roof");
            h.assertTrue(f.level.getBlockState(f.base.offset(0,6,-23)).is(Blocks.SPRUCE_SLAB)&&f.level.getBlockState(f.base.offset(1,3,-23)).is(Blocks.CHAIN)&&f.level.getBlockState(f.base.offset(1,2,-23)).is(Blocks.CHAIN)&&f.level.getBlockState(f.base.offset(1,1,-23)).is(Blocks.CAULDRON),"the ridge on the posts, the rope from the windlass to the bucket on the curb");
            // Every farm thing stands on a solid top or hangs flush on a solid face; every lantern hangs from something or stands on something.
            int things=0;
            for(int x=-17;x<=17;x++)for(int y=-1;y<=8;y++)for(int z=-39;z<=0;z++){var at=f.base.offset(x,y,z);var s=f.level.getBlockState(at);
                if(s.is(NovelRegistry.FARM_PROP.get())){things++;var k=s.getValue(FarmPropBlock.KIND);var back=at.relative(s.getValue(FarmPropBlock.FACING).getOpposite());
                    if(FarmPropBlock.onWall(k))h.assertTrue(f.level.getBlockState(back).isFaceSturdy(f.level,back,s.getValue(FarmPropBlock.FACING)),k+" at "+at.subtract(f.base)+" hangs flush on a solid face");
                    else h.assertTrue(f.level.getBlockState(at.below()).isFaceSturdy(f.level,at.below(),Direction.UP),k+" at "+at.subtract(f.base)+" stands on a solid top");}
                if(s.getBlock() instanceof LanternBlock){var hold=s.getValue(LanternBlock.HANGING)?at.above():at.below();h.assertTrue(!f.level.getBlockState(hold).getCollisionShape(f.level,hold).isEmpty()||f.level.getBlockState(hold).is(Blocks.CHAIN),"the lantern at "+at.subtract(f.base)+" is held");}
            }
            h.assertTrue(things>=17,"the barn, the shed and the yard keep their things: "+things);
            h.assertTrue(FarmPropBlock.is(f.level.getBlockState(f.base.offset(-13,0,-14)),FarmPropBlock.Kind.WORKBENCH)&&FarmPropBlock.is(f.level.getBlockState(f.base.offset(-13,1,-14)),FarmPropBlock.Kind.TOOL_RACK)&&f.level.getBlockState(f.base.offset(-14,0,-11)).isAir()&&f.level.getBlockState(f.base.offset(-9,0,-11)).isAir(),"the shed keeps its workbench and tools on the back wall and a clear way from the door to the back door");
            f.done();
        });
    });}

    @GameTest(template="empty",batch="review_well_pause",timeoutTicks=2400)
    public static void oneNativeLidPausesAbsentAcrossBlockEntityReloadAndCannotSealThroughACamera(GameTestHelper h){run(h,LabyrinthPlace.BARN_WELL,558000,f->{
        NovelRooms.build(f.level.getServer(),f.level,f.base,f.place);var owner=f.player("lid_pause_owner");var peer=f.player("lid_pause_peer");var camera=f.player("lid_pause_camera");camera.setGameMode(GameType.SPECTATOR);f.away(camera);f.at(owner,.5,-12,-22.5);f.at(peer,.5,-12,-22.5);
        var lid=(WellCoverBlockEntity)f.level.getBlockEntity(f.base.offset(NovelRooms.WELL));int[] progress={0};
        h.startSequence().thenIdle(35).thenExecute(()->{
            progress[0]=lid.progress();h.assertTrue(progress[0]>0&&progress[0]<50,"two actual readers do not multiply the physical lid's occupied clock");f.away(owner);f.away(peer);
            var saved=lid.saveWithFullMetadata(f.level.registryAccess());lid.loadWithComponents(saved,f.level.registryAccess());
        });
        h.startSequence().thenIdle(80).thenExecute(()->{
            h.assertTrue(lid.progress()==progress[0]&&NovelVignettes.personal(f.data(),owner.getUUID()).getInt("WellTicks")<50,"native block-entity reload and absent time advance neither lid nor personal waits");f.at(owner,.5,-12,-22.5);f.at(camera,.5,.84,-22.5);
        });
        h.startSequence().thenIdle(260).thenExecute(()->{
            h.assertTrue(lid.progress()==WellCoverBlockEntity.CLOSE_TICKS-1&&f.level.getBlockState(lid.getBlockPos()).getValue(WellCoverBlock.OPEN),"the final collision plate waits for an actual spectator camera body");f.away(camera);
        });
        h.startSequence().thenIdle(270).thenExecute(()->{h.assertTrue(lid.progress()==WellCoverBlockEntity.CLOSE_TICKS&&!f.level.getBlockState(lid.getBlockPos()).getValue(WellCoverBlock.OPEN)&&NovelVignettes.personal(f.data(),peer.getUUID()).getInt("WellTicks")<50,"vacancy finishes the one physical lid without advancing an absent peer");f.done();});
    });}

    @GameTest(template="empty",batch="review_witch",timeoutTicks=2400)
    public static void oneNativeLakeWitchStrikesRecoilAndReloadPreserveIdentityAndPeerSafety(GameTestHelper h){run(h,LabyrinthPlace.WINTER_LAKE,553000,f->{
        for(int x=-6;x<=7;x++)for(int z=-47;z<=-35;z++)f.put(x,-1,z,Blocks.SANDSTONE);
        var owner=f.player("review_witch_owner");var peer=f.player("review_witch_peer");f.at(owner,2,0,-40.5);f.at(peer,5,0,-40.5);owner.getFoodData().setFoodLevel(6);peer.getFoodData().setFoodLevel(6);
        f.look(owner,new BlockPos(9,1,-35));f.look(peer,new BlockPos(10,1,-35));
        // Native newly joined players keep their own spawn protection; let it expire before testing damage.
        h.startSequence().thenIdle(70).thenExecute(()->{
        var witch=LiteraryVignettes.huntBody(owner,f.place,new BlockPos(0,0,-41));h.assertTrue(witch!=null&&!witch.isInvulnerable()&&LiteraryVignettes.huntBody(peer,f.place,new BlockPos(0,0,-41))==witch,"both readers share the same native, woundable actor");var id=witch.getUUID();float peerHealth=peer.getHealth();var before=f.data().state(DrownedTown.ID);boolean[] strike={false},checked={false};
        h.onEachTick(()->{if(active==f&&witch.striking())strike[0]=true;});
        h.onEachTick(()->{if(active!=f||checked[0]||witch.tickCount<22)return;checked[0]=true;
            h.assertTrue(strike[0]&&owner.getHealth()<20&&peer.getHealth()==peerHealth,"one actual lunge has a synced attack state and hurts only its nearest vulnerable reader: actorTicks="+witch.tickCount+", strike="+strike[0]+", ownerHealth="+owner.getHealth()+", peerHealth="+peer.getHealth()+", changingDimension="+owner.isChangingDimension()+", inside="+LiteraryVignettes.inside(owner,f.place)+", "+witch.huntDiagnostic());
            var health=witch.getHealth();owner.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_SWORD));owner.attack(witch);
            h.assertTrue(witch.getHealth()<health&&witch.hurtTime>0&&witch.huntPhase()==LakeWitchEntity.WITHDRAW&&!witch.striking(),"a real native sword wound cancels the strike and exposes recoil");
            float wounded=witch.getHealth();var tag=new CompoundTag();witch.saveWithoutId(tag);witch.load(tag);
            h.assertTrue(witch.getUUID().equals(id)&&witch.getHealth()==wounded&&f.level.getEntity(id)==witch&&!witch.isInvulnerable(),"native save/reload keeps the same wounded original");
            // 0.4.103: living grass is Costume Night's refuge and is tested there; this hunt is the lake's ordinary one.
            h.assertTrue(f.data().state(DrownedTown.ID).equals(before)&&WitnessAccount.count(f.data(),peer.getUUID())==0,"the literary wound cannot alter the town's shared state or grant evidence");f.done();
        });});
    });}

    @GameTest(template="empty",batch="review_archive",timeoutTicks=2400)
    public static void apartmentChessAndDraftsKeepActualOriginalsPersonalAndFinite(GameTestHelper h){run(h,LabyrinthPlace.ZAMPANO_COURTYARD,554000,f->{
        // 0.4.201: the apartment court is built whole, its chess tables and drafts with it; no review pass dresses it.
        ZampanoApartment.build(f.level,f.base);
        h.assertTrue(!SceneReview.applies(f.place)&&!ScenePolish.applies(f.place)&&!VignetteArchitecture.applies(f.place)&&!SceneShells.shapes(f.place),"no generic pass dresses the built court");
        for(int x:new int[]{-8,8})h.assertTrue(f.level.getBlockState(f.base.offset(x,0,-10)).getValue(HouseholdFurnitureBlock.FACING)==Direction.NORTH&&f.level.getBlockState(f.base.offset(x,0,-14)).getValue(HouseholdFurnitureBlock.FACING)==Direction.SOUTH
                &&f.level.getBlockState(f.base.offset(x,0,-12)).getValue(HouseholdFurnitureBlock.KIND)==HouseholdFurnitureBlock.Kind.CHESS_TABLE&&f.level.getBlockState(f.base.offset(x,1,-12)).getValue(VignetteDetailBlock.KIND)==VignetteDetailBlock.Kind.CHESS,"the court's chess tables face their two chairs");
        for(int i=0;i<SceneReview.DRAFTS.size();i++){var rel=SceneReview.DRAFTS.get(i);var s=f.level.getBlockState(f.base.offset(rel));
            h.assertTrue(s.is(HouseBlocks.VIGNETTE_DETAIL.get())&&s.getValue(VignetteDetailBlock.KIND)==VignetteDetailBlock.Kind.valueOf("SCRIBBLE_"+i)&&!f.level.getBlockState(f.base.offset(rel.below())).getShape(f.level,f.base.offset(rel.below())).isEmpty(),"draft "+i+" lies on its own desk");}
        var owner=f.player("review_archive_owner");var peer=f.player("review_archive_peer");f.click(owner,SceneReview.DRAFTS.get(0));var menu=(NovelVignettes.NovelBookMenu)owner.containerMenu;var text=menu.book().copy();
        h.assertTrue(!menu.clickMenuButton(peer,3)&&menu.clickMenuButton(owner,3)&&!menu.clickMenuButton(owner,3),"the native draft menu yields its original once to its actual reader");owner.closeContainer();
        var saved=f.data().save(new CompoundTag(),f.level.registryAccess());f.level.getServer().overworld().getDataStorage().set("the_oldest_house_labyrinth",LabyrinthData.FACTORY.deserializer().apply(saved,f.level.registryAccess()));f.click(owner,SceneReview.DRAFTS.get(0));
        h.assertTrue(ItemStack.isSameItemSameComponents(((NovelVignettes.NovelBookMenu)owner.containerMenu).book(),text)&&!((NovelVignettes.NovelBookMenu)owner.containerMenu).clickMenuButton(owner,3),"native reload and rereading retain the same finite words/components");
        // 0.4.202: every sheet on the wall at the hall's end reads where it hangs, a line from his account, and neighbours differ.
        owner.closeContainer();var wallSheet=new BlockPos(-10,1,-38);h.assertTrue(f.level.getBlockState(f.base.offset(wallSheet)).getValue(VignetteDetailBlock.KIND).name().startsWith("SCRIBBLE_"),"a sheet in his hand on the far wall");
        f.click(owner,wallSheet);var wall=((NovelVignettes.NovelBookMenu)owner.containerMenu).book().get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT);
        h.assertTrue(wall!=null&&wall.pages().get(0).raw().getString().contains(NovelTexts.WALL.get(NovelTexts.wallIndex(wallSheet)).split("\n")[0])&&NovelTexts.wallIndex(wallSheet)!=NovelTexts.wallIndex(wallSheet.east()),"the wall sheet opens on its own line from the survey: "+wall);owner.closeContainer();
        h.assertTrue(WitnessAccount.count(f.data(),owner.getUUID())==0&&WitnessAccount.count(f.data(),peer.getUUID())==0,"the drafts never grant a story resolution");f.done();
    });}

    @GameTest(template="empty",batch="review_fan_supply",timeoutTicks=2400)
    public static void compactFanRoomOffersOneFiniteBulbAndItsOriginalReadingThroughACustomSurface(GameTestHelper h){run(h,LabyrinthPlace.ELK_FAN,554500,f->{
        LiteraryRooms.build(f.level,f.base,f.place);
        var owner=f.player("review_fan_builder");var peer=f.player("review_fan_peer");LiteraryVignettes.onArrive(owner,f.place);
        f.click(owner,SceneHuntReview.TOOLS);f.click(owner,SceneHuntReview.TOOLS);
        h.assertTrue(owner.getInventory().countItem(LiteraryRegistry.LIGHTBULB.get())==1&&owner.getInventory().countItem(Items.OAK_PLANKS)==0,"the real tool tray gives one original replacement bulb and no boards");
        owner.getInventory().clearContent();f.click(owner,SceneHuntReview.TOOLS);
        h.assertTrue(owner.getInventory().countItem(LiteraryRegistry.LIGHTBULB.get())==0&&owner.getInventory().countItem(Items.OAK_PLANKS)==0,"depleting the original bulb cannot refill the tray");
        h.assertTrue(f.level.getBlockState(f.base.offset(-9,2,-19)).is(ElkFanRegistry.material("paper"))&&f.level.getBlockState(f.base.offset(LiteraryRooms.FAN)).is(LiteraryRegistry.PROP.get()),"the papered room preserves the actual fan interaction address");
        f.source(owner);h.assertTrue(f.own(owner).getBoolean("Read_Source")&&!f.own(peer).getBoolean("Read_Source")&&WitnessAccount.count(f.data(),owner.getUUID())==0,"the themed source still opens the personal original and arrival supplies confer no resolution");f.done();
    });}

    /**
     * 0.4.826: the fan room's last pass laid a second set of walls inside the first. The wall across the back shut the way on away behind
     * it, and the one across the front stopped a block short at both ends: a reader found their way out, if at all, by squeezing round
     * behind the set. What already stood in the walls' line stayed there, each thing in a hole of its own. Since 0.4.827 the room is built
     * whole, and the same is asked of it.
     */
    @GameTest(template="empty",batch="review_fan_way_on",timeoutTicks=2400)
    public static void theFanRoomsWayOnOpensOffTheRoomItself(GameTestHelper h){run(h,LabyrinthPlace.ELK_FAN,555500,f->{
        var l=f.level;h.assertTrue(LabyrinthBuilder.buildOne(l.getServer(),f.place),"the room is built as play builds it");
        h.assertTrue(l.getBlockState(f.base.offset(4,0,-28)).getBlock() instanceof DoorBlock,"the way on stands in the far wall");
        // Where somebody on their feet gets to from the middle of the room, and from the hall one comes in by. The floor is flat.
        var room=walked(f,new BlockPos(0,0,-10));var hall=walked(f,new BlockPos(0,0,-3));
        h.assertTrue(room.contains(new BlockPos(4,0,-27)),"the way on can be walked to");
        var behind=new ArrayList<>(hall);behind.removeIf(at->Math.abs(at.getX())<10||at.getZ()>-7);
        h.assertTrue(behind.isEmpty(),"and nobody walks round behind the walls: "+behind);
        var holes=new ArrayList<String>();
        java.util.function.Consumer<BlockPos> whole=rel->{var s=l.getBlockState(f.base.offset(rel));if(!s.isCollisionShapeFullBlock(l,f.base.offset(rel)))holes.add(rel.toShortString()+" "+s.getBlock().getDescriptionId());};
        for(int y=0;y<=8;y++){
            // Behind the fire the wall stands a block further back.
            for(int z=-25;z<=-7;z++)for(int x:new int[]{-9,9})whole.accept(new BlockPos(x==9&&y<2&&Math.abs(z+19)<2?10:x,y,z));
            for(int x=-10;x<=10;x++)if(Math.abs(x)>1||y>2)whole.accept(new BlockPos(x,y,-7));
            for(int x=-9;x<=9;x++)if(x<3||x>5||y>2)whole.accept(new BlockPos(x,y,-25));
        }
        for(int x=-8;x<=8;x++)for(int z=-24;z<=-8;z++)whole.accept(new BlockPos(x,8,z));
        h.assertTrue(holes.isEmpty(),"the room's walls and ceiling are whole: "+holes);
        f.done();
    });}

    /** 0.4.827: in the fan room as play builds it a lantern stood jammed against the table lamp, and two iron rings of them hung in the fan's own light. */
    @GameTest(template="empty",batch="review_fan_lights",timeoutTicks=2400)
    public static void inTheFanRoomEveryLightHasAPlaceOfItsOwn(GameTestHelper h){run(h,LabyrinthPlace.ELK_FAN,556000,f->{
        var l=f.level;h.assertTrue(LabyrinthBuilder.buildOne(l.getServer(),f.place),"the room is built as play builds it");
        var lights=new ArrayList<BlockPos>();var r=f.place.room();
        for(var rel:BlockPos.betweenClosed(r.minX(),r.minY(),r.minZ(),r.maxX(),r.maxY(),r.maxZ()))if(l.getBlockState(f.base.offset(rel)).getLightEmission(l,f.base.offset(rel))>0)lights.add(rel.immutable());
        h.assertTrue(lights.contains(LiteraryRooms.FAN)&&lights.size()>=5,"the fan's bulb, the fire and the lamps are lit: "+lights);
        var crowded=new ArrayList<String>();
        for(var a:lights)for(var b:lights)if(a.compareTo(b)<0&&Math.max(Math.max(Math.abs(a.getX()-b.getX()),Math.abs(a.getY()-b.getY())),Math.abs(a.getZ()-b.getZ()))<3)
            crowded.add(a.toShortString()+" and "+b.toShortString());
        h.assertTrue(crowded.isEmpty(),"no two lights stand within two cells of each other: "+crowded);f.done();
    });}
    /** Every cell of the floor a reader on their feet can get to from one, by the four sides, with every door shut. */
    private static Set<BlockPos> walked(Fixture f,BlockPos from){
        var seen=new HashSet<BlockPos>();var next=new ArrayDeque<BlockPos>(List.of(from));var r=f.place.room();
        while(!next.isEmpty()){var at=next.poll();var cell=f.base.offset(at);
            if(at.getX()<r.minX()||at.getX()>r.maxX()||at.getZ()<r.minZ()||at.getZ()>r.maxZ()||seen.contains(at)||f.level.getBlockState(cell).getBlock() instanceof DoorBlock||!f.level.noCollision(new AABB(cell.getX()+.2,cell.getY()+.1,cell.getZ()+.2,cell.getX()+.8,cell.getY()+1.8,cell.getZ()+.8)))continue;
            seen.add(at);for(var d:Direction.Plane.HORIZONTAL)next.add(at.relative(d));
        }
        return seen;
    }

    @GameTest(template="empty",batch="review_cabin_surface",timeoutTicks=2400)
    public static void raisedCabinSurfaceKeepsTheOriginalAndWaitsForALivingStayPet(GameTestHelper h){run(h,LabyrinthPlace.END_WORLD_CABIN,557640,f->{
        var low=new BlockPos(-8,0,-31);var high=low.above();f.put(low.below(),Blocks.OAK_PLANKS.defaultBlockState());f.put(low,Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.HAS_BOOK,true));
        // The 0.4.55 pass runs first, at the raised address, and lays its notes on top of the old lectern.
        f.put(high,VignetteDetailBlock.state(VignetteDetailBlock.Kind.DIARY_STACK,Direction.SOUTH));
        var original=LiteraryTexts.source(f.place);original.set(DataComponents.CUSTOM_NAME,Component.literal("The exact saved note"));((LecternBlockEntity)f.level.getBlockEntity(f.base.offset(low))).setBook(original.copy());
        var owner=f.player("cabin_surface_reader");var cat=EntityType.CAT.create(f.level);h.assertTrue(cat!=null,"the repair has a real living resident");cat.setTame(true,true);cat.setOwnerUUID(owner.getUUID());cat.setOrderedToSit(true);cat.setNoGravity(true);cat.setHealth(5);
        cat.moveTo(f.base.getX()-7.8,f.base.getY()+.2,f.base.getZ()-30.8);f.level.addFreshEntity(cat);var id=cat.getUUID();
        h.assertTrue(!PlaytestSceneReview.apply(f.level,f.origin,f.place)&&f.level.getBlockState(f.base.offset(low)).is(Blocks.LECTERN),"nightstand collision cannot be inserted through the existing Stay cat");
        cat.moveTo(f.base.getX()-3.5,f.base.getY(),f.base.getZ()-30.5);
        h.assertTrue(PlaytestSceneReview.apply(f.level,f.origin,f.place)&&f.level.getBlockState(f.base.offset(low)).getValue(HouseholdFurnitureBlock.KIND)==HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE&&f.level.getBlockState(f.base.offset(high)).getValue(VignetteDetailBlock.KIND)==VignetteDetailBlock.Kind.DIARY_STACK,"the original surface rises onto its nightstand only after the living body leaves");
        h.assertTrue(f.level.getEntitiesOfClass(ItemEntity.class,new AABB(f.base.offset(low)).inflate(3),e->e.getItem().is(Items.WRITTEN_BOOK)).isEmpty(),"the booked lectern is emptied in place, so its original is archived without a dropped duplicate");
        h.assertTrue(ItemStack.isSameItemSameComponents(original,SceneHuntReview.sourceBook(f.level,f.base,f.place)),"raising the surface retains every component of the archived physical original");
        f.click(owner,high);var pages=(LiteraryVignettes.Pages)owner.containerMenu;h.assertTrue(Objects.equals(original.get(DataComponents.WRITTEN_BOOK_CONTENT),pages.original().get(DataComponents.WRITTEN_BOOK_CONTENT)),"the new personal reading menu contains the exact saved words, title and author");
        h.assertTrue(pages.clickMenuButton(owner,3)&&!pages.clickMenuButton(owner,3)&&WitnessAccount.count(f.data(),owner.getUUID())==0,"the raised paper yields one personal original without a resolution");owner.closeContainer();
        f.put(high,Blocks.AIR.defaultBlockState());h.assertTrue(PlaytestSceneReview.apply(f.level,f.origin,f.place)&&f.level.getBlockState(f.base.offset(high)).isAir(),"a later removed paper stays removed");
        h.assertTrue(cat.isAlive()&&cat.getUUID().equals(id)&&cat.isOrderedToSit()&&cat.getHealth()==5,"the original pet keeps its identity, health and Stay order");f.done();
    });}

    @GameTest(template="empty",batch="review_hunter_cover",timeoutTicks=2400)
    public static void bothNativeBodiesFitBelowRealCoverAndSoundSearchExpiresBehindOcclusion(GameTestHelper h){run(h,LabyrinthPlace.CAMP_BLOOD,555000,f->{
        for(int x=-24;x<=12;x++)for(int z=-53;z<=-15;z++)f.put(x,-1,z,Blocks.PODZOL);
        for(int z=-132;z<=-7;z++)for(int y=0;y<=3;y++)f.put(-10,y,z,Blocks.STONE);
        for(int x=-1;x<=1;x++)for(int z=-42;z<=-40;z++)f.put(new BlockPos(x,1,z),HouseBlocks.FOREST_COVER.get().defaultBlockState());
        var owner=f.player("review_hidden_hunter_reader");var peer=f.player("review_hidden_hunter_peer");f.at(owner,.5,0,-40.5);f.at(peer,10.5,0,-39.5);owner.setShiftKeyDown(true);owner.setForcedPose(Pose.CROUCHING);owner.setPose(Pose.CROUCHING);owner.refreshDimensions();
        LiteraryVignettes.onArrive(owner,f.place);LiteraryVignettes.onArrive(peer,f.place);
        var body=LiteraryVignettes.actor(owner,f.place,"Killer",LiteraryActor.KILLER,CarcassHunt.START,false);body.setNoGravity(true);
        h.startSequence().thenIdle(15).thenExecute(()->{
            var world=LiteraryVignettes.shared(f.data(),f.place);var hunter=(LiteraryActor)f.level.getEntity(world.getUUID("Killer"));
            h.assertTrue(hunter!=null&&!CarcassHunt.sees(hunter,owner)&&!CarcassHunt.sees(hunter,peer),"the native first hunter starts behind real occlusion");
            h.assertTrue(f.level.noCollision(owner,owner.getDimensions(Pose.CROUCHING).makeBoundingBox(owner.position()))&&!f.level.noCollision(owner,owner.getDimensions(Pose.STANDING).makeBoundingBox(owner.position())),"crouching really fits under the leafy half block while the standing body does not");
            h.assertTrue(f.level.noCollision(hunter,hunter.getDefaultDimensions(Pose.CROUCHING).makeBoundingBox(owner.position())),"the hunter's actual crouched collision body fits the same shelter");
            var id=hunter.getUUID();CarcassHunt.noise(owner,owner.blockPosition());h.assertTrue(CarcassHunt.tracks(hunter,owner.getUUID())&&CarcassHunt.searchPoint(hunter).equals(owner.blockPosition()),"noise behind the wall stores an actual sound position, without sight");
            var tag=new CompoundTag();hunter.saveWithoutId(tag);hunter.load(tag);h.assertTrue(hunter.getUUID().equals(id)&&CarcassHunt.tracks(hunter,owner.getUUID()),"native save/reload retains the original hunter and sound memory");
            h.startSequence().thenIdle(240).thenExecute(()->{h.assertTrue(!CarcassHunt.tracks(hunter,owner.getUUID())&&f.own(owner).getBoolean("Pursued")&&!f.own(peer).getBoolean("Pursued")&&WitnessAccount.count(f.data(),peer.getUUID())==0,"a stationary hidden reader loses the search after the real memory interval; a peer gains no pursuit or evidence");f.done();});
        });
    });}

    @GameTest(template="empty",batch="review_witch_interval",timeoutTicks=2400)
    public static void lookingAtTheNativeApproachMakesHerWithdrawAndThreeHeartsMakesHerRush(GameTestHelper h){run(h,LabyrinthPlace.WINTER_LAKE,555500,f->{
        for(int x=-18;x<=18;x++)for(int z=-63;z<=-12;z++)f.put(x,-1,z,Blocks.SANDSTONE);
        var owner=f.player("review_witch_glance_reader");f.at(owner,.5,0,-38.5);owner.getFoodData().setFoodLevel(6);f.look(owner,new BlockPos(0,1,-41));
        var witch=LiteraryVignettes.huntBody(owner,f.place,new BlockPos(0,0,-41));var id=witch.getUUID();var start=witch.position();
        h.startSequence().thenIdle(1).thenExecute(()->{
            h.assertTrue(owner.getHealth()>=16&&witch.attackCooldown()>=20&&witch.attackCooldown()<=60&&witch.huntPhase()==LakeWitchEntity.WITHDRAW,"the actual player's gaze interrupts the approach; the shortened hiding interval waits for physical cover and permits a passing swipe");
            h.assertTrue(witch.position().distanceToSqr(start)>.25,"withdrawal is real native movement away from the approach");
            var tag=new CompoundTag();witch.saveWithoutId(tag);int delay=witch.attackCooldown();witch.load(tag);h.assertTrue(witch.getUUID().equals(id)&&witch.attackCooldown()==delay,"reload preserves the actual attack interval");
            owner.setHealth(6);f.at(owner,witch.getX()-f.base.getX()+1.5,0,witch.getZ()-f.base.getZ());owner.lookAt(EntityAnchorArgument.Anchor.EYES,witch.getEyePosition());
            boolean[] done={false};h.onEachTick(()->{if(active==f&&!done[0]&&owner.getHealth()<6){done[0]=true;h.assertTrue(witch.getUUID().equals(id)&&witch.attackCooldown()<=60&&witch.huntPhase()==LakeWitchEntity.WITHDRAW,"the same actor physically strikes despite the player's gaze at three hearts, then withdraws on an ordinary interval (0.4.83: low health no longer skips her retreat): "+witch.huntDiagnostic());f.done();}});
        });
    });}

    @GameTest(template="empty",batch="review_source_custody",timeoutTicks=2400)
    public static void replacingARepeatedLecternRetainsExactOriginalWordsComponentsAndPrivateReads(GameTestHelper h){run(h,LabyrinthPlace.MINIATURES,556000,f->{
        for(int x=-16;x<=16;x++)for(int z=-42;z<=-2;z++)f.put(x,-1,z,Blocks.OAK_PLANKS);
        var rel=LiteraryRooms.source(f.place);f.put(rel.below(),HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.WALNUT_DESK,Direction.SOUTH));f.put(rel,Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.HAS_BOOK,true));
        var original=LiteraryTexts.source(f.place);original.set(DataComponents.CUSTOM_NAME,Component.literal("The actual found original"));((LecternBlockEntity)f.level.getBlockEntity(f.base.offset(rel))).setBook(original.copy());
        h.assertTrue(SceneHuntReview.apply(f.level,f.origin,f.place)&&!f.level.getBlockState(f.base.offset(rel)).is(Blocks.LECTERN)&&ItemStack.isSameItemSameComponents(original,SceneHuntReview.sourceBook(f.level,f.base,f.place)),"the actual native source survives replacement by the scene's unique reading object");
        var owner=f.player("review_source_owner");var peer=f.player("review_source_peer");f.source(owner);
        var save=f.data().save(new CompoundTag(),f.level.registryAccess());f.level.getServer().overworld().getDataStorage().set("the_oldest_house_labyrinth",LabyrinthData.FACTORY.deserializer().apply(save,f.level.registryAccess()));
        h.assertTrue(ItemStack.isSameItemSameComponents(original,SceneHuntReview.sourceBook(f.level,f.base,f.place))&&f.own(owner).getBoolean("Read_Source")&&!f.own(peer).getBoolean("Read_Source")&&WitnessAccount.count(f.data(),owner.getUUID())==0,"native reload preserves exact source components and each reader's own progress");f.done();
    });}

    @GameTest(template="empty",batch="review_live_collision_guard",timeoutTicks=2400)
    public static void aResidentEnteringAfterRecordingDefersTheActualCollisionWrite(GameTestHelper h){run(h,LabyrinthPlace.ELK_FAN,556500,f->{
        f.put(0,-1,-12,Blocks.STONE);f.put(3,-1,-12,Blocks.STONE);f.put(0,0,-12,Blocks.AIR);var at=f.base.offset(0,0,-12);
        var plan=BuildBlocks.record(f.level,()->BuildBlocks.guardedSet(f.level,at,Blocks.STONE.defaultBlockState(),F,()->f.level.getEntitiesOfClass(LivingEntity.class,new AABB(at).inflate(.02),e->e.isAlive()).isEmpty()));
        var cat=EntityType.CAT.create(f.level);cat.setNoAi(true);cat.setNoGravity(true);cat.setPersistenceRequired();cat.setOrderedToSit(true);cat.moveTo(Vec3.atBottomCenterOf(at));f.level.addFreshEntity(cat);var id=cat.getUUID();
        h.startSequence().thenIdle(2).thenExecute(()->{
        int residents=f.level.getEntitiesOfClass(LivingEntity.class,new AABB(at).inflate(.02),e->e.isAlive()).size();boolean finished=plan.tick();
        h.assertTrue(!finished&&f.level.getBlockState(at).isAir()&&cat.isAlive()&&cat.getUUID().equals(id),"a living native resident arriving between recording and execution postpones new collision: residents="+residents+", finished="+finished+", block="+f.level.getBlockState(at)+", catAlive="+cat.isAlive());
        cat.moveTo(Vec3.atBottomCenterOf(at.east(3)));h.assertTrue(plan.tick()&&f.level.getBlockState(at).is(Blocks.STONE)&&cat.getUUID().equals(id)&&cat.isOrderedToSit(),"the same guarded plan resumes after vacancy without replacing the resident");f.done();});
    });}

}
