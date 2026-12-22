package io.github.knaitoe.theoldesthouse.gametest;

import com.mojang.authlib.GameProfile;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(TheOldestHouse.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DrownedTownTests {
    @GameTest(template="empty") public static void newDeepSlotFitsWithoutMovingExistingRooms(GameTestHelper helper) {
        for (int y : new int[]{65, 80, 150, 250}) {
            BlockPos origin = new BlockPos(100, y, 100), base = LabyrinthPlaces.base(origin, LabyrinthPlace.DROWNED_TOWN);
            var slot = LabyrinthPlaces.slotBounds(origin, LabyrinthPlace.DROWNED_TOWN);
            helper.assertTrue(base != null && slot.isInside(base.offset(0,-13,-60)) && slot.isInside(base.offset(0,8,-60)), "lake depth and roof fit the new 24-block slot");
            helper.assertTrue(LabyrinthPlaces.placeAt(origin, base.offset(DrownedTown.CHURCH_DOOR)) == LabyrinthPlace.DROWNED_TOWN, "the deep church belongs to its room");
        }
        helper.assertTrue(LabyrinthPlace.QUIET_ROOM.slot()==26 && LabyrinthPlace.DROWNED_TOWN.slot()==27, "old room slots remain stable"); helper.succeed();
    }
    @GameTest(template="empty") public static void threeDistinctDriedEssaysEarnOnlyTheNextVisit(GameTestHelper helper) {
        LabyrinthData data = new LabyrinthData(); CompoundTag state = new CompoundTag(); state.putInt("Visit",1); data.setState(DrownedTown.ID,state);
        for (int i=0;i<10;i++) DrownedTown.dried(data,0);
        helper.assertTrue(data.state(DrownedTown.ID).getInt("DryMask")==1&&!data.state(DrownedTown.ID).getBoolean("BeatDone"), "one essay cannot farm the first beat");
        DrownedTown.dried(data,1); DrownedTown.dried(data,2);
        helper.assertTrue(data.state(DrownedTown.ID).getBoolean("BeatDone") && !data.isCompleted(DrownedTown.ID), "drying earns a return, not the ending");
        helper.assertTrue(DrownedTown.nextVisit(1,true)==2 && DrownedTown.nextVisit(1,false)==1
                && LabyrinthDealer.dealWeight(data,LabyrinthPlace.DROWNED_TOWN)==LabyrinthDealer.UNFINISHED_WEIGHT, "unfinished visits resume and remain discoverable"); helper.succeed();
    }
    @GameTest(template="empty") public static void lakeConsequencesAndPersonalHuntSurviveReload(GameTestHelper helper) {
        LabyrinthData data = new LabyrinthData(); UUID hunted=UUID.randomUUID(),peer=UUID.randomUUID();
        IndianLakeProgress.hunted(data,hunted); IndianLakeProgress.completedShallows(data,hunted,"the_explorer");
        helper.assertTrue(!IndianLakeProgress.canDealShallows(data,peer) && IndianLakeProgress.hasThrown(data,hunted), "visiting or another player's hunt cannot grant the shallows");
        CompoundTag state=data.state(DrownedTown.ID);state.putInt("Visit",2);state.putInt("DryMask",7);state.putBoolean("ChurchUnlocked",true);state.putBoolean("RoofOpened",true);data.setState(DrownedTown.ID,state);
        helper.assertTrue(IndianLakeProgress.arriveAtCave(data), "opening the church roof shifts the next cave visit");
        var registry=helper.getLevel().registryAccess();LabyrinthData loaded=LabyrinthData.FACTORY.deserializer().apply(data.save(new CompoundTag(),registry),registry);
        helper.assertTrue(IndianLakeProgress.wasHunted(loaded,hunted)&&IndianLakeProgress.hasThrown(loaded,hunted)
                &&IndianLakeProgress.hymnEscaped(loaded)&&IndianLakeProgress.deadOnShore(loaded), "linked consequences persist rather than following item ownership"); helper.succeed();
    }
    @GameTest(template="empty") public static void shallowsRequiresAnActualHuntAndCannotBeFarmed(GameTestHelper helper) {
        LabyrinthData data=new LabyrinthData();UUID player=UUID.randomUUID(); data.visit(player,LabyrinthPlace.DROWNED_TOWN);
        IndianLakeProgress.completedShallows(data,player,"visitor"); helper.assertTrue(!IndianLakeProgress.hasThrown(data,player), "an unearned throwing beat is refused");
        IndianLakeProgress.hunted(data,player); helper.assertTrue(IndianLakeProgress.canDealShallows(data,player), "being hunted unlocks the companion one-shot");
        IndianLakeProgress.completedShallows(data,player,"visitor"); helper.assertTrue(!IndianLakeProgress.canDealShallows(data,player), "a completed shallows is exhausted for this explorer"); helper.succeed();
    }
    @GameTest(template="empty") public static void driedBooksAreReadableAndExplainBothRefuges(GameTestHelper helper) {
        for(int i=0;i<3;i++){
            ItemStack book=new ItemStack(DrownedTownRegistry.dryEssay(i));
            helper.assertTrue(book.get(DataComponents.WRITTEN_BOOK_CONTENT)!=null&&DrownedTown.ID.equals(VignetteYields.of(book)), "furnace outputs retain writing and Hillary's scent");
        }
        String words=DrownedEssayItem.content(0,List.of()).pages().stream().map(p->p.raw().getString()).reduce("",String::concat);
        helper.assertTrue(words.contains("grass")&&words.contains("water")&&words.contains("Bubbles"), "the rule is taught in the artifact");
        helper.assertTrue(DrownedEssayItem.content(1,List.of("the_explorer")).pages().getLast().raw().getString().contains("the_explorer"), "the later shallows page names its participant"); helper.succeed();
    }
    @GameTest(template="empty") public static void aResolvedRoofOffersItsActualAftermath(GameTestHelper helper) {
        LabyrinthData data=new LabyrinthData();UUID player=UUID.randomUUID();BlockPos base=new BlockPos(100,100,100);
        data.setCompleted(DrownedTown.ID,true);
        helper.assertTrue(!WitnessAccount.aftermathTarget(data,LabyrinthPlace.DROWNED_TOWN,base,base.offset(DrownedTown.ROOF_HATCH)), "a completion flag alone is not a visible ending");
        CompoundTag state=new CompoundTag();state.putBoolean("RoofOpened",true);data.setState(DrownedTown.ID,state);
        helper.assertTrue(WitnessAccount.aftermathTarget(data,LabyrinthPlace.DROWNED_TOWN,base,base.offset(DrownedTown.ROOF_HATCH))
                &&LabyrinthDealer.vignettesAvailable(data,player).contains(LabyrinthPlace.DROWNED_TOWN), "a later explorer can inspect the open roof");
        WitnessAccount.resolve(data,player,WitnessAccount.Story.DROWNED_TOWN,"aftermath");
        helper.assertTrue(!LabyrinthDealer.vignettesAvailable(data,player).contains(LabyrinthPlace.DROWNED_TOWN), "recorded aftermath returns to exhausted dealing"); helper.succeed();
    }
    @GameTest(template="empty") public static void lakeDoorLeaksHaveTheirOwnSensoryCue(GameTestHelper helper) {
        var door=new LabyrinthData.Door("lake",HouseDimensions.INTERIOR,BlockPos.ZERO,Direction.SOUTH,"place:drowned_town",true);door.leak=true;
        helper.assertTrue(LabyrinthDoorLeaks.cue(new LabyrinthData(),UUID.randomUUID(),door).bleed()==DoorBleed.DROWNED_TOWN&&DoorBleed.DROWNED_TOWN.floor()==DoorBleed.Floor.WATER, "water and a distant shore voice reach the hallway before entry"); helper.succeed();
    }
    @GameTest(template="empty") public static void churchKeyPreventsAndClearsNativeDrownedTargets(GameTestHelper helper) {
        var level=helper.getLevel();ServerPlayer player=FakePlayerFactory.get(level,new GameProfile(UUID.randomUUID(),"key_bearer"));
        Drowned drowned=new Drowned(net.minecraft.world.entity.EntityType.DROWNED,level);
        player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);drowned.setTarget(player);
        helper.assertTrue(drowned.getTarget()==player, "ordinary drowned still pursue without the artifact");
        player.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(DrownedTownRegistry.CHURCH_KEY.get()));
        ChurchKeyItem.onEntityTick(new EntityTickEvent.Post(drowned));
        helper.assertTrue(drowned.getTarget()==null, "an existing pursuit ends when the key is picked up");
        drowned.setTarget(player);helper.assertTrue(drowned.getTarget()==null, "the native target hook rejects a new pursuit");
        player.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);drowned.setTarget(player);
        helper.assertTrue(drowned.getTarget()==player, "putting the key away restores ordinary targeting");drowned.discard();helper.succeed();
    }
    @GameTest(template="empty") public static void churchKeyDoesNotSuppressEncountersInsideTheHouse(GameTestHelper helper) {
        var level=HouseTestLevel.get(helper.getLevel().getServer());ServerPlayer player=FakePlayerFactory.get(level,new GameProfile(UUID.randomUUID(),"inside_key"));
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(DrownedTownRegistry.CHURCH_KEY.get()));
        helper.assertTrue(!ChurchKeyItem.protects(player), "the artifact's outside benefit is bounded by the House");helper.succeed();
    }
    @GameTest(template="empty") public static void witchReloadKeepsTheShoreAndDiscardsAnUnwarnedStrike(GameTestHelper helper) {
        var witch=DrownedTownRegistry.LAKE_WITCH.get().create(helper.getLevel());BlockPos base=new BlockPos(80,50,80);witch.shore(base,2);
        CompoundTag tag=new CompoundTag();witch.saveWithoutId(tag);
        var restored=DrownedTownRegistry.LAKE_WITCH.get().create(helper.getLevel());restored.load(tag);
        helper.assertTrue(base.equals(restored.shoreBase())&&!restored.striking(), "reload preserves the bounded hunt without an instant attack");witch.discard();restored.discard();helper.succeed();
    }

    private static final class Fixture implements AutoCloseable {
        final MinecraftServer server; final HouseSavedData house; final LabyrinthData labyrinth; final ServerLevel level; final BlockPos base;
        Fixture(MinecraftServer server,BlockPos origin){this.server=server;house=HouseSavedData.get(server);labyrinth=LabyrinthData.get(server);level=HouseTestLevel.get(server,HouseDimensions.OUTSIDE);
            var h=new HouseSavedData();h.markSpawned(origin);server.overworld().getDataStorage().set("the_oldest_house",h);
            var d=new LabyrinthData();d.setBuilt(LabyrinthBuilder.VERSION,origin);server.overworld().getDataStorage().set("the_oldest_house_labyrinth",d);
            base=LabyrinthPlaces.base(origin,LabyrinthPlace.DROWNED_TOWN);DrownedTown.build(server,level,base);LabyrinthBuilder.registerDoors(d,LabyrinthPlace.DROWNED_TOWN,base);}
        public void close(){
            var box=IndianLakeRooms.bounds(base,LabyrinthPlace.DROWNED_TOWN);
            for(var actor:level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,box.inflate(1),e->e instanceof LakeWitchEntity||e instanceof LakeCongregantEntity||e.getTags().contains(DrownedTown.TOWN_CANOE)||e.getTags().contains(DrownedTown.SHORE_BODY)||e instanceof net.minecraft.world.entity.item.ItemEntity))actor.discard();
            for(int x=((int)box.minX-1)>>4;x<=((int)box.maxX+1)>>4;x++)for(int z=((int)box.minZ-1)>>4;z<=((int)box.maxZ+1)>>4;z++)
                level.getChunkSource().removeRegionTicket(TicketType.PORTAL,new ChunkPos(x,z),3,base);
            server.overworld().getDataStorage().set("the_oldest_house",house);server.overworld().getDataStorage().set("the_oldest_house_labyrinth",labyrinth);DrownedTown.clearAll();LabyrinthDoors.clearAll();
        }
    }
    private static Fixture sequenceFixture; private static ServerPlayer sequencePlayer;
    @AfterBatch(batch="drowned_sequence") public static void cleanSequence(ServerLevel level){
        if(sequencePlayer!=null){level.getServer().getPlayerList().remove(sequencePlayer);sequencePlayer=null;}
        if(sequenceFixture!=null){sequenceFixture.close();sequenceFixture=null;}}
    private static void click(ServerPlayer player,BlockPos at){
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player,InteractionHand.MAIN_HAND,at,new BlockHitResult(Vec3.atCenterOf(at),Direction.UP,at,false)));
    }
    @GameTest(template="empty",batch="drowned_sequence",timeoutTicks=2400)
    public static void nativeFurnaceDoorReturnsKeyAndRoofCompleteTheActualSequence(GameTestHelper helper){
        MinecraftServer server=helper.getLevel().getServer();BlockPos origin=new BlockPos(5600,80,5600);sequenceFixture=new Fixture(server,origin);
        Fixture fixture=sequenceFixture;ServerLevel level=fixture.level;BlockPos base=fixture.base;LabyrinthData data=LabyrinthData.get(server);
        helper.assertTrue(ProofrockSurface.road(level.getBlockState(base.offset(0,-1,-30))), "Main Street is paved and dry");
        // 0.4.377: the town's own streets and walls. All of Main Street between the kerbs and its sidewalks is the town's paving,
        // the centre line runs down each street it is painted on, and every kind of surface is laid somewhere in the town.
        for(int z=-6;z>=-88;z--)for(int x=-5;x<=5;x++){var s=level.getBlockState(base.offset(x,-1,z));helper.assertTrue(ProofrockSurface.is(s),"Main Street is the town's own paving at "+x+","+z+": "+s);}
        helper.assertTrue(level.getBlockState(base.offset(0,-1,-28)).getValue(RotatedPillarBlock.AXIS)==Direction.Axis.Z&&level.getBlockState(base.offset(-8,-1,-41)).getValue(RotatedPillarBlock.AXIS)==Direction.Axis.X,"the centre line runs down Main Street and along School Street");
        helper.assertTrue(level.getBlockState(base.offset(4,-1,-30)).is(ProofrockSurface.KERB.get())&&level.getBlockState(base.offset(-4,-1,-30)).is(ProofrockSurface.KERB.get()),"granite kerbs edge Main Street");
        int[] laid=new int[8];
        for(int x=-63;x<=63;x++)for(int z=-127;z<=-1;z++)for(int y=-1;y<=7;y++){var s=level.getBlockState(base.offset(x,y,z));
            int kind=s.is(ProofrockSurface.ASPHALT.get())||s.is(ProofrockSurface.PATCHED.get())?0:s.is(ProofrockSurface.ROAD_LINE.get())?1:s.is(ProofrockSurface.SIDEWALK.get())||s.is(ProofrockSurface.SIDEWALK_CRACKED.get())?2
                :s.is(ProofrockSurface.KERB.get())?3:s.is(ProofrockSurface.CLAPBOARD.get())?4:s.is(ProofrockSurface.CLAPBOARD_PAINTED.get())?5:s.is(ProofrockSurface.CLAPBOARD_WEATHERED.get())?6:s.is(ProofrockSurface.CINDER_BLOCK.get())?7:-1;
            if(kind>=0)laid[kind]++;}
        helper.assertTrue(laid[0]>1000&&laid[1]>60&&laid[2]>300&&laid[3]>120&&laid[4]>100&&laid[5]>80&&laid[6]>100&&laid[7]>100,"Proofrock wears its own asphalt, line, sidewalk, kerb, three clapboards and block: "+Arrays.toString(laid));
        helper.assertTrue(level.getFluidState(base.offset(0,-3,-100)).is(net.minecraft.tags.FluidTags.WATER)&&level.getFluidState(base.offset(50,-3,-60)).is(net.minecraft.tags.FluidTags.WATER), "the lake fills the north and the eastern bay");
        helper.assertTrue(level.getBlockState(base.offset(DrownedTown.SCHOOL_DOOR)).getBlock() instanceof DoorBlock&&level.getBlockState(base.offset(DrownedTown.SCHOOL_DOOR)).getFluidState().isEmpty(), "the high school's front door stands on dry ground");
        for(var desk:DrownedTown.PAPERS)helper.assertTrue(level.getBlockEntity(base.offset(desk)) instanceof net.minecraft.world.Container drawer&&drawer.getItem(0).getItem()!=Items.AIR, "each essay is in a real teacher's desk");
        // An ordinary return threshold in the same level exercises the actual labyrinth graph hooks.
        // Beyond Proofrock's east edge (x 64), so leaving through it really leaves the town.
        BlockPos source=base.offset(80,0,1);for(int x=-7;x<=7;x++)for(int z=0;z<=17;z++)level.setBlock(source.offset(x,-1,z),Blocks.STONE.defaultBlockState(),3);
        var entrance=new LabyrinthData.Door("drowned_fixture",HouseDimensions.OUTSIDE,source,Direction.SOUTH,"place:drowned_town",true);data.putDoor(entrance);
        sequencePlayer=helper.makeMockServerPlayerInLevel();ServerPlayer player=sequencePlayer;player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        Vec3 start=Vec3.atBottomCenterOf(source.south(2));player.teleportTo(level,start.x,start.y,start.z,180,0);LabyrinthDoors.use(player,entrance);
        helper.assertTrue(data.state(DrownedTown.ID).getInt("Visit")==1&&data.returnDepth(player.getUUID())==1, "native entry starts the first visit and remembers the way back");
        player.moveTo(Vec3.atBottomCenterOf(base.offset(30,-11,-101)));player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(DrownedTownRegistry.CHURCH_KEY.get()));
        helper.assertTrue(!DrownedTown.unlockChurch(player,base.offset(DrownedTown.CHURCH_DOOR)), "even a borrowed key cannot skip the first visit");player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        player.moveTo(Vec3.atBottomCenterOf(base.offset(5,0,-88)));
        var furnace=(FurnaceBlockEntity)level.getBlockEntity(base.offset(DrownedTown.FURNACE));
        click(player,base.offset(DrownedTown.FURNACE));player.openMenu(furnace);furnace.setItem(1,new ItemStack(Items.COAL,3));
        var first=(net.minecraft.world.Container)level.getBlockEntity(base.offset(DrownedTown.PAPERS[0]));furnace.setItem(0,first.removeItemNoUpdate(0));first.setChanged();furnace.setChanged();
        int[] essay={0};
        helper.onEachTick(()->{
            if(essay[0]>=3)return;
            if(furnace.getItem(2).isEmpty())return;
            int index=essay[0];helper.assertTrue(furnace.getItem(2).is(DrownedTownRegistry.dryEssay(index)), "normal furnace recipes produce the correct readable essay");
            player.containerMenu.quickMoveStack(player,2);
            helper.assertTrue((data.state(DrownedTown.ID).getInt("DryMask")&(1<<index))!=0, "native furnace pickup records this distinct shore essay");essay[0]++;
            if(essay[0]<3){var desk=(net.minecraft.world.Container)level.getBlockEntity(base.offset(DrownedTown.PAPERS[essay[0]]));furnace.setItem(0,desk.removeItemNoUpdate(0));desk.setChanged();furnace.setChanged();return;}
            player.closeContainer();helper.assertTrue(data.state(DrownedTown.ID).getBoolean("BeatDone")&&!data.isCompleted(DrownedTown.ID), "three dried essays earn the return rather than ending the vignette");
            player.moveTo(Vec3.atBottomCenterOf(base.offset(0,0,-3)));LabyrinthDoors.tickPlayer(player,origin);
            LabyrinthDoors.use(player,data.door(LabyrinthPlace.DROWNED_TOWN.entryDoorId()));player.moveTo(Vec3.atBottomCenterOf(base.offset(0,0,3)));LabyrinthDoors.tickPlayer(player,origin);
            helper.assertTrue(!DrownedTown.contains(base,player.position())&&data.returnDepth(player.getUUID())==0, "walking through the real return door leaves the lake");
            LabyrinthDoors.use(player,entrance);helper.assertTrue(data.state(DrownedTown.ID).getInt("Visit")==2, "only the next actual arrival reveals the key");
            var desk=(net.minecraft.world.Container)level.getBlockEntity(base.offset(DrownedTown.KEY_DESK));ItemStack key=desk.removeItemNoUpdate(0);desk.setChanged();
            helper.assertTrue(key.is(DrownedTownRegistry.CHURCH_KEY.get()), "the later key is in the school");player.setItemInHand(InteractionHand.MAIN_HAND,key);
            player.moveTo(Vec3.atBottomCenterOf(base.offset(30,-11,-101)));click(player,base.offset(DrownedTown.CHURCH_DOOR));
            helper.assertTrue(level.getBlockState(base.offset(DrownedTown.CHURCH_DOOR)).getValue(DoorBlock.OPEN)&&player.getMainHandItem().is(DrownedTownRegistry.CHURCH_KEY.get()), "the artifact unlocks the gate and is kept");
            var breach=new BlockEvent.BreakEvent(level,base.offset(DrownedTown.ROOF_HATCH),level.getBlockState(base.offset(DrownedTown.ROOF_HATCH)),player);NeoForge.EVENT_BUS.post(breach);
            helper.assertTrue(breach.isCanceled()&&!data.isCompleted(DrownedTown.ID), "normal block breaking cannot bypass the roof beat");
            player.moveTo(Vec3.atBottomCenterOf(base.offset(30,-5,-107)));click(player,base.offset(DrownedTown.ROOF_HATCH));
            helper.assertTrue(data.isCompleted(DrownedTown.ID)&&IndianLakeProgress.hymnEscaped(data)
                    &&level.getBlockState(base.offset(DrownedTown.ROOF_HATCH)).getValue(TrapDoorBlock.OPEN), "native hatch use lets the hymn out and finishes the shared scene");
            helper.assertTrue(WitnessAccount.has(data,player.getUUID(),WitnessAccount.Story.DROWNED_TOWN), "this explorer records the actual resolution");
            click(player,base.offset(DrownedTown.ROOF_HATCH));helper.assertTrue(WitnessAccount.count(data,player.getUUID())==1, "repeated hatch use gives no additional resolution");
            // Exercise actual item placement under the labyrinth's normal protection events.
            player.getInventory().setItem(20,key.copy());player.moveTo(Vec3.atBottomCenterOf(base.offset(-9,-11,-103)));
            player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.OAK_DOOR,2));
            BlockPos ground=base.offset(-10,-12,-104),airDoor=ground.above();
            player.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(player,InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(ground).add(0,.5,0),Direction.UP,ground,false)));
            helper.assertTrue(level.getBlockState(airDoor).is(Blocks.OAK_DOOR)&&level.getBlockState(airDoor).getFluidState().isEmpty(), "a player-placed native door really supplies an air pocket");
            var reclaim=new BlockEvent.BreakEvent(level,airDoor,level.getBlockState(airDoor),player);NeoForge.EVENT_BUS.post(reclaim);
            helper.assertTrue(!reclaim.isCanceled()&&DrownedTown.canBreak(level,airDoor.above()), "both halves of a placed air door can be recovered");
            player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.SOUL_SAND));BlockPos sand=base.offset(-12,-11,-102);
            player.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(player,InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(sand.below()).add(0,.5,0),Direction.UP,sand.below(),false)));
            helper.assertTrue(level.getBlockState(sand).is(Blocks.SOUL_SAND)&&DrownedTown.canBreak(level,sand), "portable soul sand is also permitted and recoverable");
            helper.succeed();
        });
    }

    private static Fixture lostFixture,latecomer; private static final List<ServerPlayer> lostReaders=new ArrayList<>(),lateReaders=new ArrayList<>();
    @AfterBatch(batch="drowned_lost0826") public static void cleanLost(ServerLevel level){lostReaders.forEach(NativeTestPlayers::remove);lostReaders.clear();if(lostFixture!=null){lostFixture.close();lostFixture=null;}}
    @AfterBatch(batch="drowned_latecomer0826") public static void cleanLatecomer(ServerLevel level){lateReaders.forEach(NativeTestPlayers::remove);lateReaders.clear();if(latecomer!=null){latecomer.close();latecomer=null;}}
    private static ServerPlayer townReader(GameTestHelper h,Fixture f,String name,List<ServerPlayer> all){
        var p=NativeTestPlayers.survival(h,name);all.add(p);townAt(f,p,.5,0,-30.5);p.hasChangedDimension();DrownedTown.onArrive(p,LabyrinthPlace.DROWNED_TOWN);return p;}
    private static void townAt(Fixture f,ServerPlayer p,double x,double y,double z){p.closeContainer();p.teleportTo(f.level,f.base.getX()+x,f.base.getY()+y,f.base.getZ()+z,180,0);p.setNoGravity(true);p.setDeltaMovement(Vec3.ZERO);}
    private static net.minecraft.world.Container drawer(Fixture f,BlockPos rel){return (net.minecraft.world.Container)f.level.getBlockEntity(f.base.offset(rel));}
    private static int inside(net.minecraft.world.Container box,Item item){int n=0;for(int i=0;i<box.getContainerSize();i++)if(box.getItem(i).is(item))n+=box.getItem(i).getCount();return n;}
    private static void takeAll(net.minecraft.world.Container box,Item item){for(int i=0;i<box.getContainerSize();i++)if(box.getItem(i).is(item))box.setItem(i,ItemStack.EMPTY);}
    /** The reader's own right click on a town fixture, from beside it. */
    private static void open(Fixture f,ServerPlayer p,BlockPos rel){townAt(f,p,rel.getX()+.5,rel.getY(),rel.getZ()+1.5);click(p,f.base.offset(rel));}

    /**
     * 0.4.826: the town goes on without the reader who carried its things away. One reader takes an essay out of the town and is gone
     * with it, and burns the last of the coal; the next one finds the essay in its desk again and coal in the box, but never a second of
     * anything that is still somewhere in the town. An essay counts as dried whatever furnace dried it, and so does a dried one brought
     * back by anybody. The church key comes back the same way until the church is open.
     */
    @GameTest(template="empty",batch="drowned_lost0826",timeoutTicks=2400)
    public static void theTownsPapersCoalAndKeyComeBackForTheNextReader(GameTestHelper h){
        var server=h.getLevel().getServer();lostFixture=new Fixture(server,new BlockPos(6600,80,6600));var f=lostFixture;var data=LabyrinthData.get(server);
        var first=townReader(h,f,"town_first",lostReaders);
        for(int i=0;i<3;i++)h.assertTrue(inside(drawer(f,DrownedTown.PAPERS[i]),DrownedTownRegistry.wetEssay(i))==1,"essay "+i+" starts in its desk");
        // The first reader goes off with the second essay and the coal.
        takeAll(drawer(f,DrownedTown.PAPERS[1]),DrownedTownRegistry.wetEssay(1));takeAll(drawer(f,DrownedTown.SUPPLIES),Items.COAL);
        lostReaders.remove(first);NativeTestPlayers.remove(first);
        var next=townReader(h,f,"town_next",lostReaders);
        open(f,next,DrownedTown.PAPERS[1]);h.assertTrue(inside(drawer(f,DrownedTown.PAPERS[1]),DrownedTownRegistry.wetEssay(1))==1,"an essay carried out of the town is in its desk again for the next reader");
        open(f,next,DrownedTown.PAPERS[1]);h.assertTrue(inside(drawer(f,DrownedTown.PAPERS[1]),DrownedTownRegistry.wetEssay(1))==1,"and only the one");
        open(f,next,DrownedTown.PAPERS[0]);h.assertTrue(inside(drawer(f,DrownedTown.PAPERS[0]),DrownedTownRegistry.wetEssay(1))==0&&inside(drawer(f,DrownedTown.PAPERS[0]),DrownedTownRegistry.wetEssay(0))==1,"each desk has its own");
        open(f,next,DrownedTown.SUPPLIES);h.assertTrue(inside(drawer(f,DrownedTown.SUPPLIES),Items.COAL)==4,"there is coal in the box again: nobody can bring any past the House's front door");
        // What is still in the town is not made twice: in a pack, on the ground, in the furnace.
        takeAll(drawer(f,DrownedTown.PAPERS[1]),DrownedTownRegistry.wetEssay(1));next.getInventory().setItem(3,new ItemStack(DrownedTownRegistry.wetEssay(1)));
        open(f,next,DrownedTown.PAPERS[1]);h.assertTrue(inside(drawer(f,DrownedTown.PAPERS[1]),DrownedTownRegistry.wetEssay(1))==0,"an essay in a reader's pack here is not made again");
        next.getInventory().setItem(3,ItemStack.EMPTY);var oven=(FurnaceBlockEntity)f.level.getBlockEntity(f.base.offset(DrownedTown.FURNACE));oven.setItem(0,new ItemStack(DrownedTownRegistry.wetEssay(1)));
        open(f,next,DrownedTown.PAPERS[1]);h.assertTrue(inside(drawer(f,DrownedTown.PAPERS[1]),DrownedTownRegistry.wetEssay(1))==0,"nor one lying in the beach furnace");
        takeAll(drawer(f,DrownedTown.SUPPLIES),Items.COAL);oven.setItem(1,new ItemStack(Items.COAL,1));
        open(f,next,DrownedTown.SUPPLIES);h.assertTrue(inside(drawer(f,DrownedTown.SUPPLIES),Items.COAL)==0,"and there is no more coal while the furnace has some");
        // Dried at another furnace, or brought back dried by anybody, an essay is dried.
        takeAll(drawer(f,DrownedTown.PAPERS[0]),DrownedTownRegistry.wetEssay(0));
        NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemSmeltedEvent(next,new ItemStack(DrownedTownRegistry.dryEssay(0))));
        h.assertTrue((data.state(DrownedTown.ID).getInt("DryMask")&1)!=0,"an essay dried in any furnace is dried");
        open(f,next,DrownedTown.PAPERS[0]);h.assertTrue(inside(drawer(f,DrownedTown.PAPERS[0]),DrownedTownRegistry.wetEssay(0))==0,"and does not come back wet");
        next.getInventory().setItem(4,new ItemStack(DrownedTownRegistry.dryEssay(2)));
        h.startSequence().thenWaitUntil(()->h.assertTrue((data.state(DrownedTown.ID).getInt("DryMask")&4)!=0,"a dried essay carried back into the town counts, whoever took it off the fire"))
            .thenExecute(()->{
                oven.setItem(0,ItemStack.EMPTY);DrownedTown.dried(data,1);h.assertTrue(data.state(DrownedTown.ID).getBoolean("BeatDone"),"all three essays are dry");
                townAt(f,next,120,0,-30);DrownedTown.onArrive(next,LabyrinthPlace.DROWNED_TOWN);h.assertTrue(data.state(DrownedTown.ID).getInt("Visit")==2&&inside(drawer(f,DrownedTown.KEY_DESK),DrownedTownRegistry.CHURCH_KEY.get())==1,"the church key is in the school on the second visit");
                townAt(f,next,.5,0,-30.5);takeAll(drawer(f,DrownedTown.KEY_DESK),DrownedTownRegistry.CHURCH_KEY.get());
                open(f,next,DrownedTown.KEY_DESK);h.assertTrue(inside(drawer(f,DrownedTown.KEY_DESK),DrownedTownRegistry.CHURCH_KEY.get())==1,"a key lost before the church is open is in its desk again");
                takeAll(drawer(f,DrownedTown.KEY_DESK),DrownedTownRegistry.CHURCH_KEY.get());
                var lying=new net.minecraft.world.entity.item.ItemEntity(f.level,f.base.getX()+.5,f.base.getY()+.2,f.base.getZ()-28.5,new ItemStack(DrownedTownRegistry.CHURCH_KEY.get()));f.level.addFreshEntity(lying);
                open(f,next,DrownedTown.KEY_DESK);h.assertTrue(inside(drawer(f,DrownedTown.KEY_DESK),DrownedTownRegistry.CHURCH_KEY.get())==0,"not while it lies in the street");
                lying.discard();var s=data.state(DrownedTown.ID);s.putBoolean("ChurchUnlocked",true);data.setState(DrownedTown.ID,s);
                open(f,next,DrownedTown.KEY_DESK);h.assertTrue(inside(drawer(f,DrownedTown.KEY_DESK),DrownedTownRegistry.CHURCH_KEY.get())==0,"nor once the church stands open: it was the one key");
            }).thenSucceed();
    }

    /** 0.4.826: a reader who comes after the roof was opened finds the ending where it happened, with an ordinary click on the open hatch. */
    @GameTest(template="empty",batch="drowned_latecomer0826",timeoutTicks=2400)
    public static void theOpenHatchTellsALatecomerWhatHappened(GameTestHelper h){
        var server=h.getLevel().getServer();latecomer=new Fixture(server,new BlockPos(7600,80,7600));var f=latecomer;var data=LabyrinthData.get(server);
        var s=data.state(DrownedTown.ID);s.putInt("Visit",2);s.putInt("DryMask",7);s.putBoolean("ChurchUnlocked",true);s.putBoolean("RoofOpened",true);s.putBoolean("BeatDone",true);data.setState(DrownedTown.ID,s);data.setCompleted(DrownedTown.ID,true);
        var p=townReader(h,f,"town_late",lateReaders);
        h.assertTrue(!WitnessAccount.has(data,p.getUUID(),WitnessAccount.Story.DROWNED_TOWN),"coming in gives nothing");
        townAt(f,p,30.5,-5,-106.5);h.assertTrue(!p.isShiftKeyDown(),"upright");click(p,f.base.offset(DrownedTown.ROOF_HATCH));
        h.assertTrue(WitnessAccount.has(data,p.getUUID(),WitnessAccount.Story.DROWNED_TOWN)&&WitnessAccount.record(data,p.getUUID()).getCompound("Stories").getString(DrownedTown.ID).equals("aftermath"),"the open hatch is the drowned town's aftermath: "+WitnessAccount.record(data,p.getUUID()));
        h.succeed();
    }

    private static ServerPlayer huntPlayer; private static LakeWitchEntity huntWitch; private static CompoundTag beforeHunt;
    private static BlockPos huntTicket;
    @AfterBatch(batch="drowned_hunt") public static void cleanHunt(ServerLevel level){
        if(huntTicket!=null){for(int x=(huntTicket.getX()-11)>>4;x<=(huntTicket.getX()+11)>>4;x++)
            for(int z=(huntTicket.getZ()-15)>>4;z<=huntTicket.getZ()>>4;z++)level.getChunkSource().removeRegionTicket(TicketType.PORTAL,new ChunkPos(x,z),3,huntTicket);huntTicket=null;}
        if(huntWitch!=null){huntWitch.discard();huntWitch=null;}if(huntPlayer!=null){huntPlayer.discard();huntPlayer=null;}
        if(beforeHunt!=null){LabyrinthData.get(level.getServer()).setState(DrownedTown.ID,beforeHunt);beforeHunt=null;}}
    @GameTest(template="empty",batch="drowned_hunt",timeoutTicks=2400)
    public static void nativeWitchDetoursAroundGrassAndCannotBePushedIntoWater(GameTestHelper helper){
        ServerLevel level=helper.getLevel();BlockPos base=helper.absolutePos(new BlockPos(0,2,0));beforeHunt=LabyrinthData.get(level.getServer()).state(DrownedTown.ID).copy();
        huntTicket=base;
        for(int x=(base.getX()-11)>>4;x<=(base.getX()+11)>>4;x++)for(int z=(base.getZ()-15)>>4;z<=base.getZ()>>4;z++)
            level.getChunkSource().addRegionTicket(TicketType.PORTAL,new ChunkPos(x,z),3,base);
        for(int x=-10;x<=10;x++)for(int z=-14;z<=0;z++){
            level.setBlock(base.offset(x,-1,z),z<=-12?Blocks.WATER.defaultBlockState():Blocks.COARSE_DIRT.defaultBlockState(),3);
            level.setBlock(base.offset(x,-2,z),Blocks.STONE.defaultBlockState(),3);
            for(int y=0;y<=3;y++)level.setBlock(base.offset(x,y,z),Blocks.AIR.defaultBlockState(),3);
        }
        for(int x=0;x<=2;x++)for(int z=-9;z<=-5;z++)level.setBlock(base.offset(x,-1,z),Blocks.GRASS_BLOCK.defaultBlockState(),3);
        var route=LakeWitchEntity.shoreRoute(level,base,base.offset(-6,0,-7),base.offset(6,0,-7));
        helper.assertTrue(!route.isEmpty()&&route.stream().noneMatch(p->LakeWitchEntity.safeGround(level,p)), "the shore pathfinder routes around grass rather than assigning it an expensive cost");
        // The vanilla GameTest helper's player retains creative privileges; use a native survival target.
        huntPlayer=FakePlayerFactory.get(level,new GameProfile(UUID.randomUUID(),"lake_hunt"));
        huntPlayer.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);huntPlayer.moveTo(Vec3.atBottomCenterOf(base.offset(6,0,-7)));level.addNewPlayer(huntPlayer);
        huntWitch=DrownedTownRegistry.LAKE_WITCH.get().create(level);huntWitch.shore(base,1);huntWitch.moveTo(Vec3.atBottomCenterOf(base.offset(-6,0,-7)));
        helper.assertTrue(level.addFreshEntity(huntWitch), "the native actor is accepted by the test level");
        helper.assertTrue(LakeWitchEntity.canAttack(huntWitch,huntPlayer), "the native survival player is a valid hunt target");
        helper.onEachTick(()->{
            // Outer time includes asynchronous chunk activation; walking still has its own strict budget.
            helper.assertTrue(huntWitch.tickCount<=220, "the real detour must finish within 220 actor ticks");
            for(int x=(base.getX()-11)>>4;x<=(base.getX()+11)>>4;x++)for(int z=(base.getZ()-15)>>4;z<=base.getZ()>>4;z++)
                level.getChunkSource().addRegionTicket(TicketType.PORTAL,new ChunkPos(x,z),3,base);
            var feet=BlockPos.containing(huntWitch.getX(),base.getY(),huntWitch.getZ());
            helper.assertTrue(!level.getBlockState(feet.below()).is(Blocks.GRASS_BLOCK)&&huntWitch.getY()>base.getY()-.2, "physical witch movement remains on the surface and never crosses living grass");
        });
        helper.succeedWhen(()->{
            helper.assertTrue(huntWitch.getX()>base.getX()+4&&huntWitch.distanceToSqr(huntPlayer)<8, "the native actor must actually complete its detour; pos="+huntWitch.position()+"; ticks="+huntWitch.tickCount
                    +"; tracked="+(level.getEntity(huntWitch.getUUID())==huntWitch)+"; removed="+huntWitch.isRemoved()+"; players="+level.players().size());
            helper.assertTrue(IndianLakeProgress.wasHunted(LabyrinthData.get(level.getServer()),huntPlayer.getUUID()), "a real approach records the hunt");
            huntPlayer.moveTo(Vec3.atBottomCenterOf(base.offset(6,-1,-13)));
            helper.assertTrue(!LakeWitchEntity.canAttack(huntWitch,huntPlayer), "water stops the chase and attack");
            Vec3 before=huntWitch.position();huntWitch.move(MoverType.SELF,new Vec3(0,0,-90));
            helper.assertTrue(huntWitch.position().distanceToSqr(before)<.0001, "a force cannot push her beyond the authored landscape");
            huntPlayer.moveTo(Vec3.atBottomCenterOf(base.offset(1,0,-7)));helper.assertTrue(!LakeWitchEntity.canAttack(huntWitch,huntPlayer), "grass is safe during an attack windup too");
        });
    }
}
