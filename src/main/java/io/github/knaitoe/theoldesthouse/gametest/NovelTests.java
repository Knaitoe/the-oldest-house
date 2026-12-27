package io.github.knaitoe.theoldesthouse.gametest;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder(TheOldestHouse.MOD_ID) @PrefixGameTestTemplate(false)
public final class NovelTests {
    static final class Fixture implements AutoCloseable {
        final GameTestHelper h;final ServerLevel l;final BlockPos origin,b;final LabyrinthPlace place;
        final HouseSavedData oldHouse;final LabyrinthData oldData;final MotherCollection oldMother;final long oldDayTime;
        final List<ServerPlayer> players=new ArrayList<>();final List<Entity> extra=new ArrayList<>();final NativeTestChunks chunks=new NativeTestChunks();
        Fixture(GameTestHelper h,int coord,LabyrinthPlace place){this.h=h;this.place=place;var s=h.getLevel().getServer();l=HouseTestLevel.get(s,NovelRooms.dimension(place));origin=new BlockPos(coord,80,coord);
            oldHouse=HouseSavedData.get(s);oldData=LabyrinthData.get(s);oldMother=MotherCollection.get(s);oldDayTime=s.overworld().getDayTime();var house=new HouseSavedData();house.markSpawned(origin);
            s.overworld().getDataStorage().set("the_oldest_house",house);s.overworld().getDataStorage().set("the_oldest_house_labyrinth",new LabyrinthData());s.overworld().getDataStorage().set("the_oldest_house_mother",new MotherCollection());
            b=LabyrinthPlaces.base(origin,place);NovelRooms.build(s,l,b,place);data().setBuilt(LabyrinthBuilder.VERSION,origin);LabyrinthBuilder.registerDoors(data(),place,b);IndianLakeRooms.keepLoaded(l,b,place);}
        LabyrinthData data(){return LabyrinthData.get(l.getServer());}CompoundTag own(ServerPlayer p){return NovelVignettes.personal(data(),p.getUUID());}
        ServerPlayer player(){var p=h.makeMockServerPlayerInLevel();p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);p.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-3.5,180,0);p.hasChangedDimension();players.add(p);NovelVignettes.onArrive(p,place);return p;}
        void at(ServerPlayer p,double x,double y,double z){p.moveTo(b.getX()+x,b.getY()+y,b.getZ()+z);p.setDeltaMovement(Vec3.ZERO);}
        void click(ServerPlayer p,BlockPos local){var at=b.offset(local);var e=new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.SOUTH,at,false));NeoForge.EVENT_BUS.post(e);h.assertTrue(e.isCanceled(),"the registered prop interaction handles the real block");}
        void reload(){var loaded=LabyrinthData.FACTORY.deserializer().apply(data().save(new CompoundTag(),l.registryAccess()),l.registryAccess());l.getServer().overworld().getDataStorage().set("the_oldest_house_labyrinth",loaded);}
        @Override public void close(){NovelVignettes.clearAll();for(var p:players)l.getServer().getPlayerList().remove(p);
            extra.forEach(Entity::discard);
            List<Entity> cleanup=new ArrayList<>();for(Entity e:l.getAllEntities())if(e!=null&&e.blockPosition().distSqr(b)<240*240&&(e instanceof Cat||e instanceof NovelVulture||e instanceof NovelActor||e.getPersistentData().getBoolean("HouseBarnAnimal")||e.getPersistentData().getBoolean("HouseFarmPet")||e instanceof net.minecraft.world.entity.decoration.ItemFrame||e instanceof net.minecraft.world.entity.item.ItemEntity))cleanup.add(e);cleanup.forEach(Entity::discard);if(place==LabyrinthPlace.BARN_WELL)Farmstead.forget(l.getServer(),origin);
            var bounds=IndianLakeRooms.bounds(b,place);for(int x=((int)bounds.minX-1)>>4;x<=((int)bounds.maxX+1)>>4;x++)for(int z=((int)bounds.minZ-1)>>4;z<=((int)bounds.maxZ+1)>>4;z++)l.getChunkSource().removeRegionTicket(TicketType.PORTAL,new net.minecraft.world.level.ChunkPos(x,z),3,b);
            chunks.close();var s=l.getServer();s.overworld().getDataStorage().set("the_oldest_house",oldHouse);s.overworld().getDataStorage().set("the_oldest_house_labyrinth",oldData);s.overworld().getDataStorage().set("the_oldest_house_mother",oldMother);s.overworld().setDayTime(oldDayTime);LabyrinthBuilder.clearAll();}
    }
    private static Fixture courtyard,whale,well,plain,ward,karen,upgrade,signRepair;
    private static Fixture hospitalStyle,hospitalSave,hospitalWriting,hospitalInterrupted,wardNight,wardBeds;
    @AfterBatch(batch="novel_hospital_style0470") public static void hospitalStyleDone(ServerLevel l){if(hospitalStyle!=null){hospitalStyle.close();hospitalStyle=null;}}
    @AfterBatch(batch="novel_hospital_writing0470") public static void hospitalWritingDone(ServerLevel l){if(hospitalWriting!=null){hospitalWriting.close();hospitalWriting=null;}}
    @GameTest(template="empty",batch="novel_hospital_style0470",timeoutTicks=240)
    public static void instituteHasNativeWardFurnitureAndReadableBedsideNotebooks(GameTestHelper h){
        hospitalStyle=new Fixture(h,35200,LabyrinthPlace.WHALE);var f=hospitalStyle;var p=f.player();
        h.runAfterDelay(8,()->{
            var paint=new HashSet<InstituteFixtureBlock.Kind>();
            for(int x=-13;x<=13;x++)for(int y=1;y<=4;y++){var state=f.l.getBlockState(f.b.offset(x,y,-9));if(state.is(NovelRegistry.WARD_FIXTURE.get()))paint.add(state.getValue(InstituteFixtureBlock.KIND));}
            h.assertTrue(paint.contains(InstituteFixtureBlock.Kind.PAINT)&&paint.contains(InstituteFixtureBlock.Kind.PEEL),"the ward walls contain different intact and peeling native finishes");
            // 0.4.843: and the peeling comes in places. Along the corridor and up in the attic it had come row by row: one row peeled from end to end, the next not at all.
            for(int x=-13;x<=13;x++)for(int y=0;y<=9;y++){int painted=0,peels=0,run=0,most=0;
                for(int z=-31;z<=-1;z++){var state=f.l.getBlockState(f.b.offset(x,y,z));boolean peel=state.is(NovelRegistry.WARD_FIXTURE.get())&&state.getValue(InstituteFixtureBlock.KIND)==InstituteFixtureBlock.Kind.PEEL;
                    if(state.is(NovelRegistry.WARD_FIXTURE.get()))painted++;if(peel)peels++;run=peel?run+1:0;most=Math.max(most,run);}
                h.assertTrue(painted<10||most<=5&&peels*2<painted,"the paint peels here and there along the wall at x "+x+", y "+y+": "+peels+" of "+painted+", "+most+" together");}
            h.assertTrue(f.l.getBlockState(f.b.offset(-9,0,-18)).is(NovelRegistry.WARD_CABINET.get())&&f.l.getBlockState(f.b.offset(0,0,-30)).getValue(InstituteFixtureBlock.KIND)==InstituteFixtureBlock.Kind.CHAIR,"storage and dayroom seating are real hospital fittings");
            h.assertTrue(f.l.getBlockState(f.b.offset(10,0,-22)).getValue(InstituteFixtureBlock.KIND)==InstituteFixtureBlock.Kind.BED_FOOT&&f.l.getBlockState(f.b.offset(11,0,-22)).getValue(InstituteFixtureBlock.KIND)==InstituteFixtureBlock.Kind.BED_HEAD,"the white ward bed is two physical blocks with an enamel frame");
            h.assertTrue(f.l.getBlockState(f.b.offset(WhaleInstitute.CALENDAR)).isAir()&&f.l.getBlockState(f.b.offset(WhaleInstitute.CALENDAR_BOOK)).is(NovelRegistry.WARD_NOTEBOOK.get()),"the old wooden calendar sign becomes a notebook on a supported side table");
            var saved=(InstituteNotebookBlockEntity)f.l.getBlockEntity(f.b.offset(WhaleInstitute.LECTERN));h.assertTrue(ItemStack.isSameItemSameComponents(saved.book(),NovelTexts.whaleOpening()),"the reading table holds the exact original opening letter");
            f.at(p,9.5,0,-22.5);f.click(p,WhaleInstitute.CALENDAR_BOOK);h.assertTrue(p.containerMenu instanceof NovelVignettes.NovelBookMenu,"the notebook opens through the real private native reading menu");p.closeContainer();
            for(int i=0;i<=5;i++)for(int z:new int[]{-30,-31})h.assertTrue(f.l.noCollision(null,new AABB(f.b.getX()-6-i+.2,f.b.getY()+i+1.01,f.b.getZ()+z+.2,f.b.getX()-6-i+.8,f.b.getY()+i+2.81,f.b.getZ()+z+.8)),"every enamel stair retains its original standing headroom");
            // 0.4.260: the clocks are wall clocks with real hands, each set to its own hour (the dayroom's stopped at seven); no framed clocks.
            for(var e:WhaleInstitute.CLOCKS.entrySet()){var at=f.b.offset(e.getKey());var st=f.l.getBlockState(at);
                h.assertTrue(st.is(HouseReadRegistry.FITTING.get())&&st.getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.WALL_CLOCK&&f.l.getBlockEntity(at) instanceof HouseReadPropBlock.Fitting clock&&clock.read().equals(WhaleInstitute.clockRead(e.getValue())),"a wall clock with hands at "+e.getKey()+", set to "+e.getValue()+": "+st);
                var behind=at.relative(st.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING).getOpposite());h.assertTrue(!f.l.getBlockState(behind).isAir(),"the clock at "+e.getKey()+" hangs on a wall");}
            h.assertTrue(WhaleInstitute.clockRead(WhaleInstitute.STOPPED_HOUR).getBoolean("Stopped")&&!WhaleInstitute.clockRead(3).getBoolean("Stopped")&&WhaleInstitute.CLOCKS.values().stream().distinct().count()==WhaleInstitute.CLOCKS.size(),"no two clocks agree, and one has stopped");
            h.assertTrue(f.l.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class,new AABB(f.b).inflate(40),fr->fr.getItem().is(Items.CLOCK)).isEmpty(),"no framed clocks are left");
            // 0.4.260: the attic banister stands on the floor right round the well, and only the top tread is open.
            for(int x=-12;x<=-5;x++)for(int z=-31;z<=-26;z++){var cell=new BlockPos(x,5,z);h.assertTrue(f.l.getBlockState(f.b.offset(cell)).isAir()==WhaleInstitute.WELL.contains(cell),"the attic floor is open only over the stair: "+cell+" "+f.l.getBlockState(f.b.offset(cell)));}
            for(var r:WhaleInstitute.RAIL)h.assertTrue(f.l.getBlockState(f.b.offset(r)).is(NovelRegistry.WARD_RAIL.get())&&!f.l.getBlockState(f.b.offset(r.below())).isAir(),"the banister stands on the floor at "+r);
            for(var w:WhaleInstitute.WELL)for(var d:Direction.Plane.HORIZONTAL){var n=w.relative(d);if(WhaleInstitute.WELL.contains(n))continue;
                var below=f.l.getBlockState(f.b.offset(n));var above=f.l.getBlockState(f.b.offset(n.above()));
                h.assertTrue(below.getBlock() instanceof StairBlock||!above.isAir(),"every edge of the well is railed, walled or the top tread: "+n+" "+below+" "+above);}
            h.assertTrue(!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.WHALE),"the calendar and new scenery confer no resolution");h.succeed();
        });
    }
    @GameTest(template="empty",batch="novel_hospital_writing0470",timeoutTicks=240)
    public static void writingPromptsAndTheOtherHandPreserveWordsAndKeepFinitePrivatePaper(GameTestHelper h){
        hospitalWriting=new Fixture(h,36400,LabyrinthPlace.WHALE);var f=hospitalWriting;var p=f.player();var peer=f.player();
        h.runAfterDelay(8,()->{
            f.at(p,7.5,0,-22.5);f.click(p,WhaleInstitute.DESK);h.assertTrue(p.containerMenu instanceof LiteraryChoiceMenu&&p.getMainHandItem().is(Items.WRITABLE_BOOK),"the actual desk gives finite paper and opens the optional writing choices");
            p.containerMenu.clicked(2,0,net.minecraft.world.inventory.ClickType.PICKUP,p);var draft=p.getMainHandItem();h.assertTrue(draft.get(DataComponents.WRITABLE_BOOK_CONTENT).pages().getFirst().raw().contains("room I keep returning"),"a native menu selection gives an editable prose beginning");
            String exact="These are the words I wrote myself.";var pages=new ArrayList<net.minecraft.server.network.Filterable<String>>();pages.add(net.minecraft.server.network.Filterable.passThrough(exact));draft.set(DataComponents.WRITABLE_BOOK_CONTENT,new net.minecraft.world.item.component.WritableBookContent(pages));draft.set(DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("My unsent draft"));
            f.click(p,WhaleInstitute.DESK);p.containerMenu.clicked(4,0,net.minecraft.world.inventory.ClickType.PICKUP,p);h.assertTrue(draft.get(DataComponents.WRITABLE_BOOK_CONTENT).pages().getFirst().raw().equals(exact),"a prompt never replaces the player's existing prose");
            for(int i=0;i<3;i++){f.click(p,WhaleInstitute.DESK);p.containerMenu.clicked(8,0,net.minecraft.world.inventory.ClickType.PICKUP,p);}
            var writing=draft.get(DataComponents.WRITABLE_BOOK_CONTENT);h.assertTrue(writing.pages().size()==4&&writing.pages().getFirst().raw().equals(exact)&&draft.getHoverName().getString().equals("My unsent draft"),"the other hand appends three pages while all original words and components remain");
            f.click(p,WhaleInstitute.DESK);p.containerMenu.clicked(8,0,net.minecraft.world.inventory.ClickType.PICKUP,p);h.assertTrue(draft.get(DataComponents.WRITABLE_BOOK_CONTENT).equals(writing)&&f.own(peer).getCompound(WhaleInstitute.KEY).getInt("OtherHand0470")==0,"continuations are bounded and private to this writer");
            var desk=f.b.offset(WhaleInstitute.DESK);p.moveTo(100,80,100);h.assertTrue(!WhaleWriting.choose(p,desk,2),"a stale remote menu cannot edit a held book");
            f.at(p,7.5,0,-22.5);p.gameMode.changeGameModeForPlayer(GameType.SPECTATOR);h.assertTrue(!WhaleWriting.choose(p,desk,8),"observers cannot drive the writing interaction");p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
            h.assertTrue(!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.WHALE)&&f.own(p).getCompound(WhaleInstitute.KEY).getInt("Sent")==0,"optional prose and drafts neither post a letter nor confer ending credit");
            for(int i=0;i<4;i++){p.getInventory().clearContent();f.click(p,WhaleInstitute.DESK);p.closeContainer();}
            h.assertTrue(f.own(p).getCompound(WhaleInstitute.KEY).getInt("Blanks")==4&&p.getInventory().countItem(Items.WRITABLE_BOOK)==0,"the physical drawer supplies only its original four sheets");h.succeed();
        });
    }
    @AfterBatch(batch="novel_courtyard") public static void c1(ServerLevel l){if(courtyard!=null){courtyard.close();courtyard=null;}}
    @AfterBatch(batch="novel_whale") public static void c2(ServerLevel l){if(whale!=null){whale.close();whale=null;}}
    @AfterBatch(batch="novel_well") public static void c3(ServerLevel l){if(well!=null){well.close();well=null;}}
    @AfterBatch(batch="novel_plain") public static void c4(ServerLevel l){if(plain!=null){plain.close();plain=null;}}
    @AfterBatch(batch="novel_ward") public static void c5(ServerLevel l){if(ward!=null){ward.close();ward=null;}}
    @AfterBatch(batch="novel_karen") public static void c6(ServerLevel l){if(karen!=null){karen.close();karen=null;}}
    @AfterBatch(batch="novel_ward_night") public static void c7(ServerLevel l){if(wardNight!=null){wardNight.close();wardNight=null;}}
    @AfterBatch(batch="novel_ward_beds") public static void c8(ServerLevel l){if(wardBeds!=null){wardBeds.close();wardBeds=null;}SourceMark.clearAll();}
    @GameTest(template="empty") public static void novelSitesAppendAndOutdoorEntriesUseTheirRealDimension(GameTestHelper h){
        for(int y:new int[]{65,80,150,250})for(var place:NovelVignettes.PLACES){var origin=new BlockPos(100,y,100);var b=LabyrinthPlaces.base(origin,place);var slot=LabyrinthPlaces.slotBounds(origin,place);var r=place.room();
            h.assertTrue(b!=null&&slot.isInside(b.offset(r.minX(),r.minY(),r.minZ()))&&slot.isInside(b.offset(r.maxX(),r.maxY(),r.maxZ())),"the appended scene fits its native height at "+y+": "+place.id());}
        h.assertTrue(LabyrinthPlace.KAREN_ROOM.slot()==38&&LabyrinthPlace.TED_CAVER.slot()==32&&WitnessAccount.Story.of("karen_room")==null,"the anchor is scenery/navigation, excluded from Witness");
        var origin=new BlockPos(100,80,100);var data=new LabyrinthData();for(var p:NovelVignettes.PLACES){LabyrinthBuilder.registerDoors(data,p,LabyrinthPlaces.base(origin,p));h.assertTrue(data.door(p.entryDoorId()).dimension.equals(NovelRooms.dimension(p)),"entry and return use the authored dimension");}h.succeed();}
    @GameTest(template="empty",batch="novel_courtyard",timeoutTicks=2400) public static void actualCatKeyAndFinalReadingAreFiniteAndPersonal(GameTestHelper h){
        courtyard=new Fixture(h,32300,LabyrinthPlace.ZAMPANO_COURTYARD);var f=courtyard;var p=f.player();var peer=f.player();
        for(var spec:f.place.doors())if(spec.destination().equals(LabyrinthData.DEALT)){var door=f.data().door(f.place.doorId(spec));h.assertTrue(f.data().deal(p.getUUID(),door).place().equals(f.place.id()),"a courtyard without earlier history loops back instead of inventing a forward destination");}
        h.succeedWhen(()->{var cats=f.l.getEntitiesOfClass(Cat.class,IndianLakeRooms.bounds(f.b,f.place),c->c.getPersistentData().getInt(NovelVignettes.CAT)==5);h.assertTrue(!cats.isEmpty(),"the real last cat is loaded");var cat=cats.get(0);
            f.at(p,.5,0,-14.5);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.COOKED_BEEF));var feed=new PlayerInteractEvent.EntityInteract(p,InteractionHand.MAIN_HAND,cat);NeoForge.EVENT_BUS.post(feed);
            h.assertTrue(f.data().state(NovelVignettes.STATE).getBoolean("CatCoaxed")&&cat.isTame()&&p.getUUID().equals(cat.getOwnerUUID()),"one vanilla meat coaxes and adopts the actual cat");
            h.assertTrue(WitnessAccount.count(f.data(),p.getUUID())==0,"feeding and arrival grant no ending");
            f.at(p,.5,0,-17.5);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(NovelRegistry.ARCHIVE_KEY.get()));f.click(p,NovelRooms.ARCHIVE_DOOR);
            h.assertTrue(f.l.getBlockState(f.b.offset(NovelRooms.ARCHIVE_DOOR)).getValue(DoorBlock.OPEN),"the key opens the real sealed apartment");
            f.at(p,NovelRooms.ARCHIVE_DESK.getX()+.5,0,NovelRooms.ARCHIVE_DESK.getZ()+1.5);f.click(p,NovelRooms.ARCHIVE_DESK);var menu=(NovelVignettes.NovelBookMenu)p.containerMenu;
            h.assertTrue(menu.clickMenuButton(p,3)&&!menu.clickMenuButton(p,3)&&!menu.clickMenuButton(p,999),"one original collection and native page bounds");
            h.assertTrue(!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.ZAMPANO),"taking the survey early is not reading its ending");
            h.assertTrue(menu.clickMenuButton(p,102)&&WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.ZAMPANO),"the native final page records a personal understanding");
            h.assertTrue(!WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.ZAMPANO)&&p.getInventory().countItem(NovelRegistry.COLLAR.get())==1,"the collar is finite and a peer borrows no evidence");
            f.reload();f.click(p,NovelRooms.ARCHIVE_DESK);h.assertTrue(!((NovelVignettes.NovelBookMenu)p.containerMenu).clickMenuButton(p,3),"native save retains finite paper");});}
    private static Fixture matted;
    @AfterBatch(batch="novel_mat0826") public static void matDone(ServerLevel l){if(matted!=null){matted.close();matted=null;}}
    private static ServerPlayer courtyardReader(GameTestHelper h,Fixture f,String name){var p=NativeTestPlayers.survival(h,name);p.teleportTo(f.l,f.b.getX()+.5,f.b.getY(),f.b.getZ()-3.5,180,0);p.hasChangedDimension();f.players.add(p);NovelVignettes.onArrive(p,f.place);return p;}
    /** 0.4.826: how many archive keys there are, in the readers' packs and on the courtyard's ground. */
    private static int archiveKeys(Fixture f){int n=0;for(var p:f.players)n+=p.getInventory().countItem(NovelRegistry.ARCHIVE_KEY.get());
        for(var e:f.l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,IndianLakeRooms.bounds(f.b,f.place),e->e.getItem().is(NovelRegistry.ARCHIVE_KEY.get())))n+=e.getItem().getCount();return n;}
    private static void carryKeysAway(Fixture f){for(var p:f.players)p.getInventory().clearOrCountMatchingItems(s->s.is(NovelRegistry.ARCHIVE_KEY.get()),-1,p.inventoryMenu.getCraftSlots());
        f.l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,IndianLakeRooms.bounds(f.b,f.place),e->e.getItem().is(NovelRegistry.ARCHIVE_KEY.get())).forEach(Entity::discard);}
    /**
     * 0.4.826: the one cat on the archive's key could be killed, and the one key it gave could be carried off for good: either shut the
     * archive for every reader there would ever be. The cat cannot be hurt while it sits there, and once it is gone from the mat the mat
     * has a key for whoever looks, as long as the archive is shut and nobody there has one.
     */
    @GameTest(template="empty",batch="novel_mat0826",timeoutTicks=2400) public static void theLastCatIsSafeOnTheMatAndTheMatKeepsAKey(GameTestHelper h){
        matted=new Fixture(h,42500,LabyrinthPlace.ZAMPANO_COURTYARD);var f=matted;var p=courtyardReader(h,f,"mat_reader");var peer=courtyardReader(h,f,"mat_peer");
        java.util.function.Supplier<List<Cat>> last=()->f.l.getEntitiesOfClass(Cat.class,IndianLakeRooms.bounds(f.b,f.place),c->c.getPersistentData().getInt(NovelVignettes.CAT)==5&&c.isAlive());
        h.startSequence().thenWaitUntil(()->h.assertTrue(!last.get().isEmpty(),"the last cat is on the mat")).thenExecute(()->{var cat=last.get().get(0);
            f.at(p,.5,0,-14.5);cat.hurt(f.l.damageSources().playerAttack(p),100);h.assertTrue(cat.isAlive(),"nothing a reader does with a sword takes the last cat off its mat");
            cat.setInvulnerable(false);NovelVignettes.onArrive(peer,f.place);h.assertTrue(cat.isInvulnerable(),"a cat already sitting there in an older world is safe from the next arrival on");
            f.click(p,NovelRooms.MAT);h.assertTrue(archiveKeys(f)==0,"while it sits there, the mat gives nothing");
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.COOKED_BEEF));NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(p,InteractionHand.MAIN_HAND,cat));
            h.assertTrue(cat.isTame()&&!cat.isInvulnerable()&&archiveKeys(f)==1,"fed, it is an ordinary cat, and its key lies there: "+archiveKeys(f));
            // Beside the mat still, for all that it has been fed: a cat that walks off is no longer sitting on anything.
            cat.moveTo(f.b.getX()+4,f.b.getY(),f.b.getZ()-10);
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);f.click(p,NovelRooms.MAT);h.assertTrue(archiveKeys(f)==1,"with that key still there, the mat has no second: "+archiveKeys(f));
            carryKeysAway(f);f.at(peer,.5,0,-17.5);NativeTestPlayers.messages(peer);f.click(peer,NovelRooms.ARCHIVE_DOOR);
            var said=NativeTestPlayers.messages(peer);h.assertTrue(said.stream().anyMatch(m->m.contains("mat"))&&said.stream().noneMatch(m->m.contains("cat is sitting")),"the shut door points the next reader at the mat, and at no cat that is not there: "+said);
            f.click(peer,NovelRooms.MAT);h.assertTrue(archiveKeys(f)==1,"the next reader finds a key under the mat: "+archiveKeys(f));
            f.reload();cat.discard();carryKeysAway(f);f.click(peer,NovelRooms.MAT);h.assertTrue(archiveKeys(f)==1,"with the cat dead, too");
            carryKeysAway(f);peer.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(NovelRegistry.ARCHIVE_KEY.get()));f.click(peer,NovelRooms.ARCHIVE_DOOR);
            h.assertTrue(f.l.getBlockState(f.b.offset(NovelRooms.ARCHIVE_DOOR)).getValue(DoorBlock.OPEN),"and it opens the archive");carryKeysAway(f);
            var use=new PlayerInteractEvent.RightClickBlock(peer,InteractionHand.MAIN_HAND,f.b.offset(NovelRooms.MAT),new BlockHitResult(f.b.offset(NovelRooms.MAT).getCenter(),Direction.UP,f.b.offset(NovelRooms.MAT),false));NeoForge.EVENT_BUS.post(use);
            h.assertTrue(archiveKeys(f)==0,"an open archive needs no more keys");}).thenSucceed();}
    private static Fixture fountain;
    @AfterBatch(batch="novel_fountain0477") public static void fountainDone(ServerLevel l){if(fountain!=null){fountain.close();fountain=null;}}
    @GameTest(template="empty",batch="novel_fountain0477",timeoutTicks=2400) public static void theCourtyardFountainGivesEachReaderOneFishByHandForTheCat(GameTestHelper h){
        fountain=new Fixture(h,39700,LabyrinthPlace.ZAMPANO_COURTYARD);var f=fountain;
        var bowl=f.l.getBlockState(f.b.offset(CourtyardFountain.BOWL));
        h.assertTrue(bowl.is(HouseBlocks.VIGNETTE_DETAIL.get())&&bowl.getValue(VignetteDetailBlock.KIND)==VignetteDetailBlock.Kind.FOUNTAIN_BOWL&&f.l.getBlockState(f.b.offset(CourtyardFountain.CENTRE).north()).is(Blocks.WATER)&&f.l.getBlockState(f.b.offset(11,1,-6)).is(Blocks.POTTED_AZALEA)&&f.l.getBlockState(f.b.offset(-11,1,-14)).is(Blocks.POTTED_FERN)&&CourtyardFountain.done(f.data(),f.b),"a new courtyard has its custom stone fountain and stone planters");
        var p=f.player();var peer=f.player();
        java.util.function.Supplier<List<net.minecraft.world.entity.animal.Cod>> fish=()->f.l.getEntitiesOfClass(net.minecraft.world.entity.animal.Cod.class,IndianLakeRooms.bounds(f.b,f.place),c->c.getTags().contains(CourtyardFountain.FISH)&&c.isAlive());
        h.startSequence().thenWaitUntil(()->h.assertTrue(fish.get().size()==1&&!f.l.getEntitiesOfClass(Cat.class,IndianLakeRooms.bounds(f.b,f.place),c->c.getPersistentData().getInt(NovelVignettes.CAT)==5).isEmpty(),"one fish swims in the basin and the cat is on the mat")).thenExecute(()->{
            var it=fish.get().get(0);
            f.at(peer,it.getX()-f.b.getX()+1.5,0,it.getZ()-f.b.getZ());peer.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.WATER_BUCKET));
            var bucket=new PlayerInteractEvent.EntityInteract(peer,InteractionHand.MAIN_HAND,it);NeoForge.EVENT_BUS.post(bucket);
            h.assertTrue(bucket.isCanceled()&&it.isAlive()&&peer.getMainHandItem().is(Items.WATER_BUCKET),"a bucket does not take it");
            f.at(p,it.getX()-f.b.getX()+1.5,0,it.getZ()-f.b.getZ());p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(p,InteractionHand.MAIN_HAND,it));
            h.assertTrue(!it.isAlive()&&p.getMainHandItem().is(Items.COD)&&f.own(p).getBoolean(CourtyardFountain.FISH)&&fish.get().isEmpty(),"a bare hand takes the one fish, an ordinary raw cod");
            NovelVignettes.onArrive(p,f.place);h.assertTrue(fish.get().isEmpty(),"no second fish comes for the reader who had one");
            NovelVignettes.onArrive(peer,f.place);h.assertTrue(fish.get().size()==1,"while the cat waits, another is there for a reader who has not had one");
            var cat=f.l.getEntitiesOfClass(Cat.class,IndianLakeRooms.bounds(f.b,f.place),c->c.getPersistentData().getInt(NovelVignettes.CAT)==5).get(0);
            f.at(p,cat.getX()-f.b.getX(),0,cat.getZ()-f.b.getZ()+1.5);NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(p,InteractionHand.MAIN_HAND,cat));
            h.assertTrue(f.data().state(NovelVignettes.STATE).getBoolean("CatCoaxed")&&cat.isTame()&&p.getMainHandItem().isEmpty(),"the fountain's fish coaxes the cat off the mat");
            fish.get().forEach(Entity::discard);var third=f.player();h.assertTrue(fish.get().isEmpty()&&WitnessAccount.count(f.data(),p.getUUID())==0,"once the cat is off the mat no more fish come, and a fish is no story");
        }).thenSucceed();
    }
    private static Fixture cabinets,leaves;
    @AfterBatch(batch="novel_zampano_drawers0178") public static void cabinetsDone(ServerLevel l){if(cabinets!=null){cabinets.close();cabinets=null;}}
    @AfterBatch(batch="novel_zampano_leaves0178") public static void leavesDone(ServerLevel l){if(leaves!=null){leaves.close();leaves=null;}}
    /** A hand on a cabinet's drawer front, a third of the way down per drawer: 0 the top, 2 the foot. */
    static net.minecraft.world.InteractionResult drawer(Fixture f,ServerPlayer p,int cabinet,int drawer,Direction face){
        var at=f.b.offset(ZampanoDrawers.cell(cabinet));f.at(p,ZampanoDrawers.cell(cabinet).getX()+.5,0,ZampanoDrawers.cell(cabinet).getZ()+2.5);
        var hit=new BlockHitResult(new Vec3(at.getX()+.5,at.getY()+(2.5-drawer)/3D,at.getZ()+.97),face,at,false);
        return f.l.getBlockState(at).useWithoutItem(f.l,p,hit);
    }
    static int shown(Fixture f,int cabinet){return f.l.getBlockState(f.b.offset(ZampanoDrawers.cell(cabinet))).getValue(ZampanoCabinetBlock.DRAWER);}
    @GameTest(template="empty",batch="novel_zampano_drawers0178",timeoutTicks=300) public static void zampanosDrawersOpenOntoTheirFoldersAndShutWhenLetGo(GameTestHelper h){
        cabinets=new Fixture(h,38100,LabyrinthPlace.ZAMPANO_COURTYARD);var f=cabinets;var server=f.l.getServer();
        for(int i=0;i<io.github.knaitoe.theoldesthouse.journal.ZampanoLeaves.CABINETS;i++){var st=f.l.getBlockState(f.b.offset(ZampanoDrawers.cell(i)));
            h.assertTrue(st.is(NovelRegistry.ZAMPANO_CABINET.get())&&st.getValue(ZampanoCabinetBlock.CABINET)==i&&st.getValue(ZampanoCabinetBlock.FACING)==Direction.SOUTH&&st.getValue(ZampanoCabinetBlock.DRAWER)==0,"a new courtyard stands three shut cabinets under the paper wall: "+st);}
        var p=f.player();var peer=f.player();
        h.assertTrue(drawer(f,p,1,0,Direction.EAST)==net.minecraft.world.InteractionResult.PASS&&shown(f,1)==0&&!ZampanoDrawers.reading(p),"only the drawer fronts open");
        h.assertTrue(drawer(f,p,1,0,Direction.SOUTH).consumesAction()&&shown(f,1)==1&&ZampanoDrawers.folderOpen(p)==3,"the top drawer of the middle cabinet opens onto its folder");
        h.assertTrue(drawer(f,peer,1,2,Direction.SOUTH).consumesAction()&&shown(f,1)==3&&ZampanoDrawers.folderOpen(peer)==5,"another reader's hand on the foot drawer shows that one open");
        ZampanoDrawers.close(peer);h.assertTrue(shown(f,1)==1&&!ZampanoDrawers.reading(peer),"when they let go, the drawer still held open shows again");
        f.at(p,.5,0,-21.5);ZampanoDrawers.sweep(server);h.assertTrue(shown(f,1)==0&&!ZampanoDrawers.reading(p),"a reader who walks off lets go, and the drawer goes back in");
        drawer(f,p,0,1,Direction.SOUTH);h.assertTrue(shown(f,0)==2,"another cabinet, another drawer");ZampanoDrawers.close(p);h.assertTrue(shown(f,0)==0,"closing the folder shuts it");
        h.succeed();
    }
    @GameTest(template="empty",batch="novel_zampano_leaves0178",timeoutTicks=200) public static void eachReaderPullsTheirOwnLeavesAndTheArchiveKeepsItsOriginals(GameTestHelper h){
        leaves=new Fixture(h,38500,LabyrinthPlace.ZAMPANO_COURTYARD);var f=leaves;var server=f.l.getServer();
        // Every finite original in the archive, as it stands before anyone opens a drawer.
        java.util.function.Supplier<List<ItemStack>> originals=()->{var all=new ArrayList<ItemStack>();
            for(int r=0;r<ArchiveReaderFiles.NAMES.length;r++)for(int y=0;y<3;y++)if(f.l.getBlockEntity(f.b.offset(ArchiveReaderFiles.stack(r).above(y))) instanceof net.minecraft.world.Container c)for(int i=0;i<c.getContainerSize();i++)all.add(c.getItem(i).copy());
            if(f.l.getBlockEntity(f.b.offset(5,0,-34)) instanceof ChestBlockEntity chest)for(int i=0;i<chest.getContainerSize();i++)all.add(chest.getItem(i).copy());
            if(f.l.getBlockEntity(f.b.offset(NovelRooms.ARCHIVE_DESK)) instanceof LecternBlockEntity desk)all.add(desk.getBook().copy());return all;};
        var before=originals.get();h.assertTrue(before.stream().filter(s->!s.isEmpty()).count()>=22,"the readers' files, the chest's book and the survey are there: "+before.stream().filter(s->!s.isEmpty()).count());
        var p=f.player();var peer=f.player();
        h.assertTrue(ZampanoDrawers.pull(p,0)==ZampanoDrawers.Pull.NOT_OPEN,"nothing is pulled from a shut drawer");
        drawer(f,p,0,0,Direction.SOUTH);
        h.assertTrue(ZampanoDrawers.pull(p,2)==ZampanoDrawers.Pull.NOT_IN_THIS_FOLDER&&ZampanoDrawers.pull(p,-1)==ZampanoDrawers.Pull.NOT_IN_THIS_FOLDER,"only the folder in the open drawer");
        h.assertTrue(ZampanoDrawers.pull(p,0)==ZampanoDrawers.Pull.PULLED&&ZampanoDrawers.pull(p,0)==ZampanoDrawers.Pull.ALREADY,"a reader pulls a leaf once");
        var mine=p.getInventory().items.stream().filter(s->io.github.knaitoe.theoldesthouse.journal.ZampanoLeafItem.leafOf(s)==0).findFirst().orElse(ItemStack.EMPTY);
        h.assertTrue(!mine.isEmpty()&&mine.getHoverName().getString().contains("Measurements")&&(ZampanoDrawers.pulled(p)&1)==1,"and holds their own copy: "+mine.getHoverName().getString());
        h.assertTrue(ZampanoDrawers.pulled(peer)==0&&ZampanoDrawers.pull(peer,0)==ZampanoDrawers.Pull.NOT_OPEN,"another reader has pulled nothing");
        drawer(f,peer,0,0,Direction.SOUTH);h.assertTrue(ZampanoDrawers.pull(peer,0)==ZampanoDrawers.Pull.PULLED&&ZampanoDrawers.pull(peer,1)==ZampanoDrawers.Pull.PULLED&&ZampanoDrawers.pulled(peer)==3&&ZampanoDrawers.pulled(p)==1,"the folder still holds the leaf for them, and their pulls are their own");
        ZampanoDrawers.close(p);h.assertTrue(ZampanoDrawers.pull(p,1)==ZampanoDrawers.Pull.NOT_OPEN,"a closed folder gives nothing");
        f.reload();h.assertTrue(ZampanoDrawers.pulled(p)==1&&ZampanoDrawers.pulled(peer)==3,"pulled leaves survive a save and reload");
        var after=originals.get();boolean same=after.size()==before.size();for(int i=0;same&&i<after.size();i++)same=ItemStack.matches(after.get(i),before.get(i));
        h.assertTrue(same,"nothing is taken from the archive's finite originals");
        h.assertTrue(WitnessAccount.count(f.data(),p.getUUID())==0,"Zampano's leaves are no story");
        // Every leaf fits the page as a journal page would, and the folders hold every shape.
        var shapes=EnumSet.noneOf(io.github.knaitoe.theoldesthouse.journal.JournalPage.Shape.class);boolean mirrored=false,struck=false,house=false,minotaur=false;
        h.assertTrue(io.github.knaitoe.theoldesthouse.journal.ZampanoLeaves.count()==io.github.knaitoe.theoldesthouse.journal.ZampanoLeaves.LEAVES,"nine folders of two leaves");
        for(int i=0;i<io.github.knaitoe.theoldesthouse.journal.ZampanoLeaves.LEAVES;i++){var leaf=io.github.knaitoe.theoldesthouse.journal.ZampanoLeaves.leaf(i);
            h.assertTrue(leaf.text().length()<=io.github.knaitoe.theoldesthouse.journal.JournalPage.MAX_TEXT&&leaf.runs().size()<=io.github.knaitoe.theoldesthouse.journal.JournalPage.MAX_PLACED&&leaf.wear()>=0&&leaf.wear()<=4,"leaf "+i+" fits a page");
            for(var run:leaf.runs()){var pl=run.placed();h.assertTrue(pl.text().length()<=io.github.knaitoe.theoldesthouse.journal.JournalPage.MAX_RUN&&pl.text().indexOf('\n')<0&&pl.x()>=0&&pl.x()<=1&&pl.y()>=0&&pl.y()<=1,"leaf "+i+" run fits: "+pl.text());
                shapes.add(pl.shape());mirrored|=pl.mirrored();struck|=run.struck();house|=pl.text().toLowerCase().contains("house");minotaur|=pl.text().contains("Minotaur");}
            house|=leaf.text().toLowerCase().contains("house");}
        h.assertTrue(shapes.size()==io.github.knaitoe.theoldesthouse.journal.JournalPage.Shape.values().length&&mirrored&&struck&&house&&minotaur,"the leaves spiral, cascade, run in columns and boxes, mirror and strike, and name the House and the Minotaur: "+shapes);
        h.succeed();
    }
    private static ItemStack letter(ServerPlayer p,String text){
        var book=new ItemStack(Items.WRITTEN_BOOK);book.set(DataComponents.WRITTEN_BOOK_CONTENT,new net.minecraft.world.item.component.WrittenBookContent(net.minecraft.server.network.Filterable.passThrough("A letter"),p.getGameProfile().getName(),0,
            List.of(net.minecraft.server.network.Filterable.passThrough(net.minecraft.network.chat.Component.literal(text))),true));return book;}
    private static String page(ItemStack book,int index){return book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().get(index).raw().getString();}
    @GameTest(template="empty",batch="novel_whale",timeoutTicks=240) public static void postedLettersAreAnsweredBeforeTheyArriveAndComeHomeToHerBox(GameTestHelper h){
        whale=new Fixture(h,32600,LabyrinthPlace.WHALE);var f=whale;var p=f.player();var peer=f.player();
        h.runAfterDelay(8,()->{
            for(int n=1;n<=12;n++){var st=f.l.getBlockState(f.b.offset(WhaleInstitute.pigeonhole(n)));
                h.assertTrue(st.is(NovelRegistry.PIGEONHOLE.get())&&st.getValue(PigeonholeBlock.NUMBER)==n&&WhaleInstitute.pigeonholeAt(WhaleInstitute.pigeonhole(n))==n,"pigeonhole "+n+" is a real numbered box on the post room wall");}
            h.assertTrue(f.l.getBlockState(f.b.offset(WhaleInstitute.HER_DOOR)).getBlock() instanceof DoorBlock&&f.l.getBlockState(f.b.offset(1,2,-23)).is(NovelRegistry.SIGN.get())&&f.l.getBlockState(f.b.offset(1,2,-23)).getValue(InstituteSignBlock.KIND)==InstituteSignBlock.Kind.MISSING,"her real doorway has only its missing-number screw holes, centered above it");
            for(int i=0;i<=5;i++)for(int z:new int[]{-30,-31}){var body=new AABB(f.b.getX()-6-i+.2,f.b.getY()+i+1.01,f.b.getZ()+z+.2,f.b.getX()-6-i+.8,f.b.getY()+i+2.81,f.b.getZ()+z+.8);h.assertTrue(f.l.noCollision(null,body),"a standing player has continuous headroom up every actual institute tread: "+i);}
            for(int x=-13;x<=13;x++)for(int z=-32;z<=-25;z++)h.assertTrue(!f.l.getBlockState(f.b.offset(x,10,z)).isAir(),"the attic roof contains the stairs and rooms instead of exposing the caves");
            // Paper from her desk, one sheet at a time; an unsigned sheet does not go.
            f.at(p,7.5,0,-22.5);f.click(p,WhaleInstitute.DESK);f.click(p,WhaleInstitute.DESK);
            h.assertTrue(p.getInventory().countItem(Items.WRITABLE_BOOK)==1&&p.getMainHandItem().is(Items.WRITABLE_BOOK),"the desk gives one blank letter at a time");
            f.at(p,5.5,0,-7.5);f.click(p,WhaleInstitute.OUTGOING);
            h.assertTrue(f.own(p).getCompound(WhaleInstitute.KEY).getInt("Sent")==0&&p.getMainHandItem().is(Items.WRITABLE_BOOK),"the slot refuses an unsigned letter and leaves it in hand");
            String[] said={"I keep the window open now. The hall is longer at night.","Nobody here knows my name yet. They will.","Is it Thursday where you are?"};
            String[] heard={"I keep the window open now.","Nobody here knows my name yet.","Is it Thursday where you are?"};
            List<ItemStack> mine=new ArrayList<>();
            for(int n=1;n<=3;n++){var sent=letter(p,said[n-1]);mine.add(sent.copy());p.setItemInHand(InteractionHand.MAIN_HAND,sent);f.click(p,WhaleInstitute.OUTGOING);
                var reply=p.getMainHandItem();var content=reply.get(DataComponents.WRITTEN_BOOK_CONTENT);
                h.assertTrue(f.own(p).getCompound(WhaleInstitute.KEY).getInt("Sent")==n&&content!=null&&content.author().equals("Pelafina"),"letter "+n+" goes, and the hand that let it go already holds her answer");
                h.assertTrue(page(reply,0).contains(heard[n-1])&&page(reply,0).contains(p.getGameProfile().getName()),"the answer quotes the letter it has not yet received: "+page(reply,0));
                var initials=new StringBuilder();for(var line:page(reply,2).split("\n"))initials.append(line.charAt(0));
                h.assertTrue(initials.toString().equals("SEVEN")&&!page(reply,0).contains("Room 7"),"each answer is headed from the wrong room and its lines begin with the right one: "+initials);}
            var fourth=letter(p,"One more.");p.setItemInHand(InteractionHand.MAIN_HAND,fourth);f.click(p,WhaleInstitute.OUTGOING);
            h.assertTrue(f.own(p).getCompound(WhaleInstitute.KEY).getInt("Sent")==3&&p.getMainHandItem().is(Items.WRITTEN_BOOK)&&page(p.getMainHandItem(),0).equals("One more."),"the slot takes three letters and no more");
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            // Only her box holds anything, only for its writer, and only once.
            f.at(p,10.5,0,-4.5);f.click(p,WhaleInstitute.pigeonhole(3));f.at(peer,10.5,0,-4.5);f.click(peer,WhaleInstitute.pigeonhole(WhaleInstitute.ROOM));
            h.assertTrue(!f.own(p).getCompound(WhaleInstitute.KEY).getBoolean("Returned")&&peer.getInventory().countItem(Items.WRITTEN_BOOK)==0,"a wrong box is empty, and her box is empty for a reader who wrote nothing");
            int before=p.getInventory().countItem(Items.WRITTEN_BOOK);f.click(p,WhaleInstitute.pigeonhole(WhaleInstitute.ROOM));f.click(p,WhaleInstitute.pigeonhole(WhaleInstitute.ROOM));
            h.assertTrue(f.own(p).getCompound(WhaleInstitute.KEY).getBoolean("Returned")&&p.getInventory().countItem(Items.WRITTEN_BOOK)==before+3,"her box holds the three letters that were sent, once");
            h.assertTrue(WhaleInstitute.calendarLines(3)[3].getString().equals("today")&&WhaleInstitute.calendarLines(1)[0].getStyle().isStrikethrough(),"her calendar is crossed out again after each letter");
            for(var original:mine){boolean found=false;for(var stack:p.getInventory().items)found|=ItemStack.isSameItemSameComponents(stack,original);h.assertTrue(found,"what came back is exactly what was written: "+page(original,0));}
            // Read anywhere else it is only a letter; read in her room, it is the end.
            int slot=-1;for(int i=0;i<p.getInventory().items.size()&&slot<0;i++)if(ItemStack.isSameItemSameComponents(p.getInventory().items.get(i),mine.get(0)))slot=i;
            p.getInventory().selected=slot;var read=new PlayerInteractEvent.RightClickItem(p,InteractionHand.MAIN_HAND);NeoForge.EVENT_BUS.post(read);
            h.assertTrue(!(p.containerMenu instanceof NovelVignettes.NovelBookMenu)&&!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.WHALE),"reading it in the post room changes nothing");
            f.at(p,8.5,0,-22.5);read=new PlayerInteractEvent.RightClickItem(p,InteractionHand.MAIN_HAND);NeoForge.EVENT_BUS.post(read);
            h.assertTrue(read.isCanceled()&&p.containerMenu instanceof NovelVignettes.NovelBookMenu menu&&!menu.clickMenuButton(p,3),"in her room it opens as her reading, and nothing can be taken from it");
            h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.WHALE)&&p.getInventory().countItem(NovelRegistry.ENVELOPE.get())==1
                &&mine.stream().allMatch(o->p.getInventory().items.stream().anyMatch(s->ItemStack.isSameItemSameComponents(s,o))),"a one-page letter read where it was going resolves the institute and leaves an envelope, keeping the letter");
            h.assertTrue(!WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.WHALE),"a peer borrows nothing");
            p.closeContainer();f.reload();var w=f.own(p).getCompound(WhaleInstitute.KEY);
            h.assertTrue(w.getInt("Sent")==3&&w.getBoolean("Returned")&&w.getList("Posted",Tag.TAG_COMPOUND).size()==3&&f.own(p).getBoolean("Yield_Envelope"),"native reload keeps the posted letters, the returned bundle and the finite envelope");
            // The envelope never takes its sender out of a room; from the manor's hall it returns them, once a day.
            ItemStack envelope=ItemStack.EMPTY;for(var stack:p.getInventory().items)if(stack.is(NovelRegistry.ENVELOPE.get()))envelope=stack;
            p.getInventory().selected=p.getInventory().items.indexOf(envelope);var room=p.position();p.getMainHandItem().use(f.l,p,InteractionHand.MAIN_HAND);
            h.assertTrue(p.position().equals(room)&&!SelfAddressedEnvelopeItem.record(p).contains("RecallDay"),"inside the institute it will not go");
            var manor=HideAndClap.manorRespawn(f.origin);p.teleportTo(f.l,manor.x+3,manor.y,manor.z,0,0);f.data().pushReturn(p.getUUID(),new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,manor,0,true));
            p.getMainHandItem().use(f.l,p,InteractionHand.MAIN_HAND);
            h.assertTrue(p.position().distanceToSqr(manor)<1&&f.data().returnDepth(p.getUUID())==0&&SelfAddressedEnvelopeItem.record(p).contains("RecallDay"),"returned to sender: the manor, and the way back spent");
            p.teleportTo(f.l,manor.x+3,manor.y,manor.z,0,0);p.getMainHandItem().use(f.l,p,InteractionHand.MAIN_HAND);
            h.assertTrue(p.position().distanceToSqr(manor)>4,"only once a day");
            // Outside it seals one stack; dying away from the House, it is waiting on waking.
            var outside=f.l.getServer().overworld();var spot=h.absolutePos(BlockPos.ZERO).offset(25,4,25);outside.setBlock(spot.below(),Blocks.STONE.defaultBlockState(),2);
            p.teleportTo(outside,spot.getX()+.5,spot.getY(),spot.getZ()+.5,0,0);p.hasChangedDimension();
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.DIAMOND,5));p.getMainHandItem().use(outside,p,InteractionHand.MAIN_HAND);
            h.assertTrue(p.getOffhandItem().isEmpty()&&p.getMainHandItem().get(DataComponents.CUSTOM_DATA).copyTag().contains(SelfAddressedEnvelopeItem.SEALED),"one stack is sealed inside");
            var drops=new ArrayList<net.minecraft.world.entity.item.ItemEntity>();drops.add(new net.minecraft.world.entity.item.ItemEntity(outside,p.getX(),p.getY(),p.getZ(),p.getMainHandItem().copy()));drops.add(new net.minecraft.world.entity.item.ItemEntity(outside,p.getX(),p.getY(),p.getZ(),new ItemStack(Items.BREAD)));
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            SelfAddressedEnvelopeItem.drops(new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(p,p.damageSources().generic(),drops,false));
            h.assertTrue(drops.size()==1&&drops.get(0).getItem().is(Items.BREAD),"only the sealed envelope stays out of the death drops");
            SelfAddressedEnvelopeItem.respawn(new PlayerEvent.PlayerRespawnEvent(p,false));
            ItemStack back=ItemStack.EMPTY;for(var stack:p.getInventory().items)if(stack.is(NovelRegistry.ENVELOPE.get()))back=stack;
            h.assertTrue(!back.isEmpty()&&!back.get(DataComponents.CUSTOM_DATA).copyTag().contains(SelfAddressedEnvelopeItem.SEALED)&&p.getInventory().countItem(Items.DIAMOND)==5,"on waking the envelope and what it held are back, opened, to be sealed again");
            h.succeed();
        });}
    @GameTest(template="empty",batch="novel_well",timeoutTicks=2400) public static void nativeWellWaitReopensCoverAndClimbingOutRestoresHeight(GameTestHelper h){
        well=new Fixture(h,32900,LabyrinthPlace.BARN_WELL);var f=well;var p=f.player();var peer=f.player();var entry=f.data().door(LabyrinthPlace.BARN_WELL.entryDoorId());
        h.assertTrue(entry!=null&&!NovelVignettes.exitLocked(p,entry)&&!NovelVignettes.exitLocked(peer,entry),"arriving in the farm does not commit either reader to the well vigil or block an ordinary retreat");
        f.at(p,.5,-12,-22.5);int[] stage={0};
        h.runAfterDelay(30,()->{h.assertTrue(NovelVignettes.exitLocked(p,entry)&&!NovelVignettes.exitLocked(peer,entry),"only the actual child who descended is committed; the peer can still leave the farm");h.assertTrue(NovelVignettes.childScale(p)&&f.l.getBlockState(f.b.offset(NovelRooms.WELL)).getValue(TrapDoorBlock.OPEN)&&((WellCoverBlockEntity)f.l.getBlockEntity(f.b.offset(NovelRooms.WELL))).progress()>0,"child height accompanies a slowly moving cover, with time to look up");f.at(p,.5,-2,-22.5);f.click(p,NovelRooms.WELL);h.assertTrue(f.own(p).getInt("WellTicks")<NovelVignettes.WELL_WAIT,"using the moving cover cannot shorten the personal vigil");});
        h.runAfterDelay(185,()->{h.assertTrue(f.own(p).getInt("WellTicks")<NovelVignettes.WELL_WAIT&&!f.l.getBlockState(f.b.offset(NovelRooms.WELL)).getValue(TrapDoorBlock.OPEN),"the cover stays closed while the child waits near the top");var own=f.own(p);own.putInt("WellTicks",NovelVignettes.WELL_WAIT-1);NovelVignettes.save(f.data(),p.getUUID(),own);});
        h.runAfterDelay(235,()->{h.assertTrue(f.own(p).getInt("WellTicks")==1200&&f.l.getBlockState(f.b.offset(NovelRooms.WELL)).getValue(TrapDoorBlock.OPEN),"the saved wait opens a real way up");
            h.assertTrue(WitnessAccount.count(f.data(),p.getUUID())==0,"a wait before climbing out is unfinished");stage[0]=1;});
        h.onEachTick(()->{if(stage[0]==1){if(p.getY()<f.b.getY()+2){h.assertTrue(p.onClimbable(),"the ladder and open cover form a continuous climb at "+p.position());p.move(MoverType.SELF,new Vec3(0,.14,0));return;}
            h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.BARN_WELL)&&!WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.BARN_WELL),"climbing physically above the shaft resolves only that child");f.at(p,2.5,0,-24.5);f.click(p,NovelRooms.RIBBON);f.click(p,NovelRooms.RIBBON);h.assertTrue(p.getInventory().countItem(NovelRegistry.RIBBON.get())==1,"the ribbon is finite");f.at(p,40,0,-3);stage[0]=2;}
            else if(stage[0]==2&&!NovelVignettes.childScale(p)){h.succeed();}});}
    @GameTest(template="empty",batch="novel_plain",timeoutTicks=260) public static void nativeCameraDevelopsOneOwnedCapturedFrameAndMotherCustodyStopsItsReturn(GameTestHelper h){
        plain=new Fixture(h,33200,LabyrinthPlace.PLAIN);var f=plain;var p=f.player();var peer=f.player();f.at(p,3.5,0,-6.5);f.click(p,new BlockPos(3,0,-7));f.click(p,new BlockPos(3,0,-7));h.assertTrue(p.getInventory().countItem(NovelRegistry.CAMERA.get())==1,"the equipment barrel gives one camera per explorer");
        f.at(p,.5,0,-20.5);h.runAfterDelay(8,()->{var target=f.b.offset(NovelRooms.FIGURE).getCenter().subtract(p.getEyePosition());p.setYRot(180);p.setYHeadRot(180);p.yHeadRotO=180;p.setXRot((float)(-Math.atan2(target.y,Math.sqrt(target.x*target.x+target.z*target.z))*180/Math.PI));p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(NovelRegistry.CAMERA.get()));p.startUsingItem(InteractionHand.MAIN_HAND);});
        h.runAfterDelay(12,()->{var target=f.b.offset(NovelRooms.FIGURE).getCenter().subtract(p.getEyePosition()).normalize();h.assertTrue(NovelVignettes.inside(p,f.place)&&p.isUsingItem()&&p.getViewVector(1).dot(target)>.997,"native camera aim/use survives entry: inside="+NovelVignettes.inside(p,f.place)+" use="+p.isUsingItem()+" dot="+p.getViewVector(1).dot(target)+" aim="+f.own(p).getInt("Aim")+" at="+p.position());});
        h.runAfterDelay(90,()->{var own=f.own(p);h.assertTrue(own.hasUUID("PlainExposure0464")&&!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.PLAIN),"the server waits for a real exposure instead of awarding a placeholder frame");
            byte[] pixels=new byte[16384];java.util.Arrays.fill(pixels,(byte)net.minecraft.world.level.material.MapColor.COLOR_BLUE.getPackedId(net.minecraft.world.level.material.MapColor.Brightness.NORMAL));
            var frame=new io.github.knaitoe.theoldesthouse.network.PlainFramePayload(own.getUUID("PlainExposure0464"),pixels);
            h.assertTrue(!NovelVignettes.capturePlainFrame(peer,frame)&&NovelVignettes.capturePlainFrame(p,frame)&&!NovelVignettes.capturePlainFrame(p,frame),"another reader cannot develop the exposure, and the original requester develops it only once");
            h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.PLAIN)&&!WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.PLAIN),"holding the actual camera on the distant shape produces personal memory");
            var original=ItemStack.parseOptional(p.registryAccess(),f.own(p).getCompound("Photo"));p.stopUsingItem();for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(Items.FILLED_MAP))p.getInventory().setItem(i,ItemStack.EMPTY);
            p.setItemInHand(InteractionHand.OFF_HAND,original);p.server.overworld().setDayTime(p.server.overworld().getDayTime()+24000);});
        h.runAfterDelay(125,()->{h.assertTrue(p.getOffhandItem().is(Items.FILLED_MAP)&&p.getInventory().countItem(Items.FILLED_MAP)==1,"morning preserves the photograph already in the actual offhand");
            var original=p.getOffhandItem();p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);peer.containerMenu.setCarried(original);p.server.overworld().setDayTime(p.server.overworld().getDayTime()+24000);});
        h.runAfterDelay(165,()->{h.assertTrue(peer.containerMenu.getCarried().isEmpty()&&p.getInventory().countItem(Items.FILLED_MAP)==1,"morning recalls the actual peer cursor's original without duplicating it");
            var original=ItemStack.parseOptional(p.registryAccess(),f.own(p).getCompound("Photo"));for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(Items.FILLED_MAP))p.getInventory().setItem(i,ItemStack.EMPTY);MotherCollection.get(p.server).keepItem(original,p.registryAccess(),p.getUUID(),f.l.getGameTime());});
        h.runAfterDelay(205,()->{h.assertTrue(f.own(p).getBoolean("PhotoGivenAway"),"the actual Mother collection, rather than a borrowed map, settles the returning photograph");h.succeed();});}
    @GameTest(template="empty",batch="novel_ward",timeoutTicks=180) public static void wardDepartureResetsNightAndOnlyPresentDawnReadingCounts(GameTestHelper h){
        ward=new Fixture(h,33500,LabyrinthPlace.HOSPITAL);var f=ward;var p=f.player();var peer=f.player();
        h.runAfterDelay(12,()->{f.at(p,4.5,0,-13.5);f.click(p,NovelRooms.BUTTON);h.assertTrue(f.own(p).getInt("WardCalls")==1&&!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.HOSPITAL),"an actual call changes the chart but is no resolution");f.at(p,30,0,-3);});
        h.runAfterDelay(35,()->{h.assertTrue(f.own(p).getInt("WardTicks")==0&&!f.own(p).contains("WardWalk"),"leaving begins a fresh attempt, and the answer walking is forgotten");f.at(p,.5,0,-10.5);var own=f.own(p);own.putInt("WardTicks",NovelVignettes.WARD_NIGHT-1);NovelVignettes.save(f.data(),p.getUUID(),own);});
        h.runAfterDelay(65,()->{h.assertTrue(f.own(p).getBoolean("WardFinished"),"a present final tick completes the compressed night");f.at(p,-3.5,0,-13.5);f.click(p,NovelRooms.WARD_NOTE);var menu=(NovelVignettes.NovelBookMenu)p.containerMenu;
            h.assertTrue(menu.book().get(DataComponents.WRITTEN_BOOK_CONTENT).pages().get(0).raw().getStyle().getColor()!=null&&menu.clickMenuButton(p,101),"the authored purple dawn page opens in a native book");
            h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.HOSPITAL)&&!WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.HOSPITAL),"a second player still has their own unfinished night");peer.gameMode.changeGameModeForPlayer(GameType.SPECTATOR);f.at(peer,-3.5,0,-13.5);h.assertTrue(!NovelVignettes.inside(peer,f.place),"a real spectator cannot inherit the dawn");f.reload();h.assertTrue(f.own(p).getBoolean("WardFinished"),"the dawn survives reload");h.succeed();});}
    @GameTest(template="empty",batch="novel_karen",timeoutTicks=100) public static void karenBedIsTheOnlyNewSpawnExceptionAndProjectorUsesCapturedWorld(GameTestHelper h){
        karen=new Fixture(h,33800,LabyrinthPlace.KAREN_ROOM);var f=karen;var p=f.player();p.setRespawnPosition(HouseDimensions.INTERIOR,f.b.offset(NovelRooms.BED),180,false,false);
        h.assertTrue(f.b.offset(NovelRooms.BED).equals(p.getRespawnPosition()),"the native bed position is accepted past the threshold");
        var forbidden=f.b.offset(-5,0,-4);p.setRespawnPosition(HouseDimensions.INTERIOR,forbidden,0,false,false);h.assertTrue(f.b.offset(NovelRooms.BED).equals(p.getRespawnPosition()),"an ordinary labyrinth bed cannot replace the anchor");
        var j=LabyrinthPlaces.base(f.origin,LabyrinthPlace.JUNCTION);LabyrinthBuilder.buildJunction(f.l,j);IndianLakeRooms.keepLoaded(f.l,j,LabyrinthPlace.JUNCTION);p.moveTo(Vec3.atBottomCenterOf(j.north(5)));p.setYRot(180);NovelVignettes.recordVisit(p,LabyrinthPlace.JUNCTION);
        h.runAfterDelay(65,()->{h.assertTrue(f.own(p).getList("Record",Tag.TAG_COMPOUND).size()==1,"the bounded real photograph renderer stores this explorer's visited room");f.at(p,.5,0,-4.5);f.click(p,NovelRooms.PROJECTOR);
            var photo=ItemStack.parseOptional(p.registryAccess(),f.own(p).getList("Record",Tag.TAG_COMPOUND).getCompound(0));h.assertTrue(photo.has(DataComponents.MAP_ID)&&f.l.getMapData(photo.get(DataComponents.MAP_ID))!=null,"the private projector's original is an actual captured native map");
            h.assertTrue(f.l.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class,IndianLakeRooms.bounds(f.b,f.place)).isEmpty(),"a private projection creates no shared frame that reveals another player's photograph");h.assertTrue(!new SecretPhotographs.Album(1,p.getInventory(),p).getSlot(0).getItem().isEmpty(),"the original is available for native album pickup");h.assertTrue(WitnessAccount.count(f.data(),p.getUUID())==0,"a navigation anchor grants no Witness evidence");h.succeed();});}

    /** 0.4.330: each press is answered by footsteps that come further every quarter; the ward closes in, privately; dawn shows it whole. */
    @GameTest(template="empty",batch="novel_ward_night",timeoutTicks=260) public static void theNightWardAnswersEachCallCloserAndClosesIn(GameTestHelper h){
        wardNight=new Fixture(h,40300,LabyrinthPlace.HOSPITAL);var f=wardNight;var p=f.player();
        java.util.function.Consumer<java.util.function.Consumer<net.minecraft.nbt.CompoundTag>> edit=c->{var own=f.own(p);c.accept(own);NovelVignettes.save(f.data(),p.getUUID(),own);};
        h.runAfterDelay(12,()->{f.at(p,4.5,0,-13.5);p.setXRot(-90);f.click(p,NovelRooms.BUTTON);var own=f.own(p);var to=NightWardNight.walkTarget(own);
            h.assertTrue(own.getInt("WardCalls")==1&&to!=null&&to.z>1.5&&Math.abs(to.x-.5)<.01,"the first quarter's answer walks up to the door from outside and no further: "+to);
            h.assertTrue(own.getString("Cue").contains("past the door"),"the press is heard answered: "+own.getString("Cue"));});
        h.runAfterDelay(70,()->{var own=f.own(p);var stop=own.getCompound("WardLastStop");
            h.assertTrue(!own.contains("WardWalk")&&stop.getInt("Q")==0&&stop.getDouble("Z")>1.5,"the footsteps stopped outside the door");
            h.assertTrue(own.getString("Cue").contains("Nobody comes in"),"and nobody came in: "+own.getString("Cue"));
            edit.accept(o->o.putInt("WardTicks",2*NightWardNight.QUARTER-5));});
        h.runAfterDelay(100,()->{var own=f.own(p);int shut=own.getInt("WardShut");var views=NightWardNight.views(own,own.getInt("WardTicks"));
            h.assertTrue(shut==7,"the first three open bays have been drawn while the reader looked away: "+Integer.toBinaryString(shut));
            // 0.4.590: two beds have called by now, so two call lights are lit in this reader's view as well.
            h.assertTrue(views.size()==15&&views.get(new BlockPos(-6,NightWard.CEILING_Y,-3)).getValue(NightWardBlock.KIND)==NightWardBlock.Kind.LIGHT_OFF,"the station light is out and the drawn curtains are this reader's own view: "+views.size());
            h.assertTrue(f.l.getBlockState(f.b.offset(-5,0,-7)).getValue(NightWardCurtainBlock.GATHER)==NightWardCurtainBlock.Gather.NEG&&f.l.getBlockState(f.b.offset(-6,NightWard.CEILING_Y,-3)).getValue(NightWardBlock.KIND)==NightWardBlock.Kind.LIGHT,"the ward itself is unchanged for everyone else: its curtain still hangs bunched beside the opening");
            h.assertTrue(own.getBoolean("Alarm"),"the monitor is calling again");f.click(p,NovelRooms.BUTTON);var to=NightWardNight.walkTarget(f.own(p));
            h.assertTrue(to!=null&&Math.abs(to.x-6.5)<.01&&Math.abs(to.z+15.5)<.01,"in the third quarter they walk to the drawn bay nearest the reader: "+to);
            edit.accept(o->o.getCompound("WardWalk").putInt("T",150));});
        h.runAfterDelay(125,()->{var own=f.own(p);
            h.assertTrue(!own.contains("WardWalk")&&own.getCompound("WardLastStop").getInt("Q")==2&&own.getString("Cue").contains("behind a curtain"),"they stopped behind the curtain: "+own.getString("Cue"));
            edit.accept(o->{o.putInt("WardTicks",3*NightWardNight.QUARTER+5);o.putBoolean("Alarm",true);o.putInt("NextAlarm",NovelVignettes.WARD_NIGHT);o.putInt("AlarmSince",3*NightWardNight.QUARTER+5-NightWardNight.UNANSWERED);});});
        h.runAfterDelay(130,()->{var own=f.own(p);var w=own.getCompound("WardWalk");var to=NightWardNight.walkTarget(own);
            h.assertTrue(own.getBoolean("WardRan")&&w.getBoolean("Run")&&to!=null&&to.distanceTo(new net.minecraft.world.phys.Vec3(4.5,0,-12.2))<.05,"a call left ringing late in the night brings them running to just behind the reader: "+to);
            edit.accept(o->o.getCompound("WardWalk").putInt("T",400));});
        h.runAfterDelay(140,()->{var own=f.own(p);
            h.assertTrue(own.getCompound("WardLastStop").getBoolean("Run")&&own.contains("WardFlicker")&&NightWardNight.views(own,own.getInt("WardTicks")).get(new BlockPos(0,NightWard.CEILING_Y,-14)).getValue(NightWardBlock.KIND)==NightWardBlock.Kind.LIGHT_OFF,"they stop behind the reader and the incubator light goes out a moment");
            h.assertTrue(own.getString("Cue").contains("behind you")&&!WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.HOSPITAL),"none of it is a resolution");
            edit.accept(o->o.putInt("WardTicks",NovelVignettes.WARD_NIGHT-1));});
        h.runAfterDelay(150,()->{var own=f.own(p);
            h.assertTrue(own.getBoolean("WardFinished")&&!own.contains("WardShut")&&!own.contains("WardWalk")&&!own.contains("WardFlicker")&&!own.contains("WardBeds"),"dawn shows the ward whole again and forgets the night");h.succeed();});
    }

    /**
     * 0.4.590 (owner: "the room's vignette text should be highlighted and given a unique display canister ... would also be cool if
     * the vignette had a way to engage players more somehow"): the chart stands in its station and is marked until opened and again
     * at dawn; the beds call, each reader's own, and are answered by a hand or left lit; a curtain the night has drawn is pulled
     * back by hand, left a while, and drawn again; the dawn page says what the reader did about the beds.
     */
    @GameTest(template="empty",batch="novel_ward_beds",timeoutTicks=260) public static void theBedsCallTheCurtainsPullBackAndTheChartIsMarked(GameTestHelper h){
        wardBeds=new Fixture(h,41100,LabyrinthPlace.HOSPITAL);var f=wardBeds;var p=f.player();var peer=f.player();p.setXRot(-90);peer.setXRot(-90);
        java.util.function.Consumer<java.util.function.Consumer<net.minecraft.nbt.CompoundTag>> edit=c->{var own=f.own(p);c.accept(own);NovelVignettes.save(f.data(),p.getUUID(),own);};
        java.util.function.Function<BlockPos,NightWardBlock.Kind> kind=at->f.l.getBlockState(f.b.offset(at)).getValue(NightWardBlock.KIND);
        java.util.function.BiFunction<ItemStack,Integer,String> page=(book,i)->book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().get(i).raw().getString();
        var chart=NovelRooms.WARD_NOTE;var chamber=f.b.offset(chart).above();var dome=new BlockPos(-5,2,-19);
        h.assertTrue(kind.apply(chart)==NightWardBlock.Kind.TUBE_BASE&&kind.apply(chart.above())==NightWardBlock.Kind.TUBE_STATION&&kind.apply(chart.above(2))==NightWardBlock.Kind.TUBE_PIPE,"the chart stands in its carrier station: a cabinet, a lit chamber and the pipe to the ceiling");
        h.assertTrue(NightWardBlock.light(f.l.getBlockState(chamber))>0,"the chamber is lit, so the chart is found in the dark ward");
        var bunch=f.l.getBlockState(f.b.offset(-5,0,-7));var hand=bunch.getShape(f.l,f.b.offset(-5,0,-7));
        h.assertTrue(bunch.getValue(NightWardCurtainBlock.GATHER)==NightWardCurtainBlock.Gather.NEG&&f.l.getBlockState(f.b.offset(-5,0,-6)).getValue(NightWardCurtainBlock.GATHER)==NightWardCurtainBlock.Gather.POS,"an open bay's two curtains hang bunched either side of the opening");
        h.assertTrue(!hand.isEmpty()&&hand.max(Direction.Axis.Z)<.32&&bunch.getCollisionShape(f.l,f.b.offset(-5,0,-7)).isEmpty(),"bunched cloth is no bigger to the hand than to the eye, and stops nobody: "+hand);
        h.assertTrue(kind.apply(dome)==NightWardBlock.Kind.CALL_DOME,"a call light hangs over each bay, off");
        h.assertTrue(page.apply(NovelTexts.hospitalLast(2,2),1).contains("each one")&&page.apply(NovelTexts.hospitalLast(2,0),1).contains("did not go")&&NovelTexts.hospitalLast(0,0).get(DataComponents.WRITTEN_BOOK_CONTENT).pages().size()==2,"the dawn page says what was done about the beds, and says nothing of them when none called");
        h.runAfterDelay(12,()->{f.at(p,-2.5,0,-13.5);f.at(peer,-2.5,0,-12.5);
            h.assertTrue(chamber.equals(SourceMark.wanted(p)),"the unopened chart is marked for the reader: "+SourceMark.wanted(p));
            f.click(p,chart.above());h.assertTrue(p.containerMenu instanceof NovelVignettes.NovelBookMenu,"a hand on the chamber opens the chart");p.closeContainer();
            h.assertTrue(SourceMark.wanted(p)==null&&chamber.equals(SourceMark.wanted(peer)),"once opened its mark goes out, for that reader alone");
            edit.accept(o->o.putInt("WardTicks",NightWardNight.BED_FIRST-2));});
        h.runAfterDelay(20,()->{var own=f.own(p);
            h.assertTrue(own.getInt("WardBedsCalled")==1&&own.getInt("WardBeds")==1<<1&&own.getString("Cue").contains("A bed is calling"),"the first bed calls: "+own.getInt("WardBeds")+" / "+own.getString("Cue"));
            h.assertTrue(NightWardNight.views(own,own.getInt("WardTicks")).get(dome).getValue(NightWardBlock.KIND)==NightWardBlock.Kind.CALL_DOME_ON&&kind.apply(dome)==NightWardBlock.Kind.CALL_DOME&&f.own(peer).getInt("WardBeds")==0,"its light is lit in this reader's view only; the ward's own is off, and the other reader's night is their own");
            f.at(p,-6.5,0,-6.5);f.click(p,new BlockPos(-8,0,-7));
            h.assertTrue(f.own(p).getInt("WardBedsAnswered")==0&&f.own(p).getString("Cue").contains("made"),"a bed that has not called is a made bed and nothing more");
            f.at(p,-6.5,0,-18.5);f.click(p,new BlockPos(-7,0,-19));own=f.own(p);
            h.assertTrue(own.getInt("WardBedsAnswered")==1&&own.getInt("WardBeds")==0&&own.getString("Cue").equals(NightWardNight.BED_LINES[0]),"a hand on the calling bed answers it, and its light goes out: "+own.getString("Cue"));
            edit.accept(o->o.putInt("WardTicks",NightWardNight.BED_FIRST+NightWardNight.BED_EVERY-2));});
        h.runAfterDelay(40,()->{var own=f.own(p);
            h.assertTrue(own.getInt("WardBedsCalled")==2&&own.getInt("WardBeds")==1<<3,"a second bed calls, from another bay: "+own.getInt("WardBeds"));
            h.assertTrue(own.getInt("WardShut")==7,"three bays have been drawn while the reader looked elsewhere: "+own.getInt("WardShut"));
            f.at(p,-3.5,0,-6.5);f.click(p,new BlockPos(-5,1,-7));own=f.own(p);
            h.assertTrue(own.getInt("WardShut")==6&&own.getString("Cue").contains("runs back"),"a hand on a drawn curtain pulls it back: "+own.getInt("WardShut"));});
        h.runAfterDelay(62,()->{var own=f.own(p);
            h.assertTrue((own.getInt("WardShut")&1)==0,"the night leaves a curtain a reader has pulled back alone a while: "+own.getInt("WardShut"));
            edit.accept(o->o.putInt("WardTicks",o.getInt("WardPull0")-1));});
        h.runAfterDelay(74,()->{var own=f.own(p);
            h.assertTrue((own.getInt("WardShut")&1)==0&&own.getInt("WardTicks")>own.getInt("WardPull0"),"nor is it drawn while the reader stands at it, looking or not: "+own.getInt("WardShut"));
            f.at(p,-2.5,0,-13.5);});
        h.runAfterDelay(96,()->{var own=f.own(p);
            h.assertTrue((own.getInt("WardShut")&1)==1,"and it is drawn again once the reader has gone from it and looks elsewhere: "+own.getInt("WardShut"));
            h.assertTrue(own.getInt("WardBeds")==1<<3,"the bed left unanswered is still calling");
            edit.accept(o->o.putInt("WardTicks",NovelVignettes.WARD_NIGHT-1));});
        h.runAfterDelay(106,()->{var own=f.own(p);
            h.assertTrue(own.getBoolean("WardFinished")&&own.getInt("WardDawnCalled")==2&&own.getInt("WardDawnAnswered")==1&&!own.contains("WardBeds"),"dawn keeps what the beds asked and what was answered, and forgets the rest");
            h.assertTrue(chamber.equals(SourceMark.wanted(p)),"the chart is marked again at dawn, its final page unread");
            f.at(p,-2.5,0,-13.5);f.click(p,chart);var menu=(NovelVignettes.NovelBookMenu)p.containerMenu;
            int pages=menu.book().get(DataComponents.WRITTEN_BOOK_CONTENT).pages().size();
            h.assertTrue(pages==3&&page.apply(menu.book(),1).contains("some of them"),"the dawn chart has a page for the beds: "+pages);
            h.assertTrue(menu.clickMenuButton(p,102)&&WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.HOSPITAL)&&SourceMark.wanted(p)==null,"read to its last page it resolves the night as before, and the mark goes out");
            h.assertTrue(!WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.HOSPITAL),"the other reader's night is still their own");h.succeed();});
    }

}
