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
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.*;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(TheOldestHouse.MOD_ID)
@PrefixGameTestTemplate(false)
public final class IndianLakeLinkedTests {
    @GameTest(template="empty") public static void newLakeRoomsFitWithoutMovingTheTown(GameTestHelper h){
        for(int y:new int[]{65,80,150,250})for(var place:List.of(LabyrinthPlace.PRESERVED_CAVE,LabyrinthPlace.SHALLOWS)){
            BlockPos origin=new BlockPos(100,y,100),base=LabyrinthPlaces.base(origin,place);var box=LabyrinthPlaces.slotBounds(origin,place);
            h.assertTrue(base!=null&&box.isInside(base.offset(place.room().minX(),place.room().minY(),place.room().minZ()))
                    &&box.isInside(base.offset(place.room().maxX(),place.room().maxY(),place.room().maxZ())),"the full lake room fits its own native slot");
        }
        h.assertTrue(LabyrinthPlace.DROWNED_TOWN.slot()==27&&LabyrinthPlace.PRESERVED_CAVE.slot()==28&&LabyrinthPlace.SHALLOWS.slot()==29,"previous slots stay fixed");h.succeed();
    }
    @GameTest(template="empty") public static void personalDealerExhaustsOnlyTheParticipant(GameTestHelper h){
        LabyrinthData data=new LabyrinthData();UUID owner=UUID.randomUUID(),peer=UUID.randomUUID();
        h.assertTrue(!LabyrinthDealer.vignettesAvailable(data,owner).contains(LabyrinthPlace.SHALLOWS),"a mere visitor cannot be dealt the recollection");
        IndianLakeProgress.hunted(data,owner);IndianLakeProgress.hunted(data,peer);
        h.assertTrue(LabyrinthDealer.vignettesAvailable(data,owner).contains(LabyrinthPlace.SHALLOWS),"a real hunt makes the one-shot available");
        IndianLakeProgress.completedShallows(data,owner,"thrower");
        var loaded=LabyrinthData.FACTORY.deserializer().apply(data.save(new CompoundTag(),h.getLevel().registryAccess()),h.getLevel().registryAccess());
        h.assertTrue(!LabyrinthDealer.vignettesAvailable(loaded,owner).contains(LabyrinthPlace.SHALLOWS)
                &&LabyrinthDealer.vignettesAvailable(loaded,peer).contains(LabyrinthPlace.SHALLOWS),"completion survives reload without consuming the peer's scene");h.succeed();
    }
    @GameTest(template="empty") public static void bodiesAndMemoryKeepTheirAppearanceOnReload(GameTestHelper h){
        var body=DrownedTownRegistry.CONGREGANT.get().create(h.getLevel());body.pose(false,false);body.preservedEra(3);CompoundTag tag=new CompoundTag();body.saveWithoutId(tag);
        var copy=DrownedTownRegistry.CONGREGANT.get().create(h.getLevel());copy.load(tag);
        h.assertTrue(!copy.seated()&&copy.preservedEra()==3,"stood-up bodies retain their era and pose");
        var girl=DrownedTownRegistry.LAKE_WITCH.get().create(h.getLevel());UUID owner=UUID.randomUUID();BlockPos base=new BlockPos(100,100,100);girl.recollection(owner,base);girl.memoryPhase(2);
        CompoundTag memory=new CompoundTag();girl.saveWithoutId(memory);var returned=DrownedTownRegistry.LAKE_WITCH.get().create(h.getLevel());returned.load(memory);
        h.assertTrue(returned.memory()&&owner.equals(returned.memoryOwner())&&returned.memoryPhase()==2&&base.equals(returned.memoryBase())&&!returned.striking(),"the shared model reloads as the correct person's airborne memory, never the hunter");
        body.discard();copy.discard();girl.discard();returned.discard();h.succeed();
    }
    @GameTest(template="empty") public static void newDoorsLeakTheirOwnSoundBeforeEntry(GameTestHelper h){
        h.assertTrue(DoorBleed.forDestination(LabyrinthPlace.PRESERVED_CAVE,0)==DoorBleed.PRESERVED_CAVE
                &&DoorBleed.forDestination(LabyrinthPlace.SHALLOWS,0)==DoorBleed.SHALLOWS
                &&DoorBleed.PRESERVED_CAVE.water()!=DoorBleed.SHALLOWS.water()&&!DoorBleed.PRESERVED_CAVE.sound().equals(DoorBleed.SHALLOWS.sound()),"the two new doors have distinct lake hints");
        h.assertTrue(DrownedTownRegistry.caveVoice(0)!=DrownedTownRegistry.caveVoice(7),"a full hymn really adds different registered voices");h.succeed();
    }

    private static final class Fixture implements AutoCloseable {
        final GameTestHelper helper;
        final MinecraftServer server;final ServerLevel level;final HouseSavedData oldHouse;final LabyrinthData oldData;
        final BlockPos origin,base;final LabyrinthPlace place;final List<ServerPlayer> players=new ArrayList<>();
        Fixture(GameTestHelper h,BlockPos origin,LabyrinthPlace place){this(h,origin,place,false);}
        /** {@code legacy}: the town as it stood before 0.4.67, its raised school included, for a saved-world rebuild. */
        Fixture(GameTestHelper h,BlockPos origin,LabyrinthPlace place,boolean legacy){
            helper=h;
            server=h.getLevel().getServer();level=HouseTestLevel.get(server,NovelRooms.dimension(place));this.origin=origin;this.place=place;oldHouse=HouseSavedData.get(server);oldData=LabyrinthData.get(server);
            var house=new HouseSavedData();house.markSpawned(origin);server.overworld().getDataStorage().set("the_oldest_house",house);
            var data=new LabyrinthData();data.setBuilt(LabyrinthBuilder.VERSION,origin);server.overworld().getDataStorage().set("the_oldest_house_labyrinth",data);
            base=LabyrinthPlaces.base(origin,place);
            if(place==LabyrinthPlace.PRESERVED_CAVE)PreservedCave.build(server,level,base);
            else if(place==LabyrinthPlace.SHALLOWS)Shallows.build(server,level,base);
            else DrownedTown.build(server,level,base);
            LabyrinthBuilder.registerDoors(data,place,base);load();
        }
        void load(){IndianLakeRooms.keepLoaded(level,base,place);}
        ServerPlayer player(String name,BlockPos at){
            ServerPlayer p=FakePlayerFactory.get(level,new GameProfile(UUID.randomUUID(),name));p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
            p.moveTo(Vec3.atBottomCenterOf(at));level.addNewPlayer(p);players.add(p);return p;
        }
        ServerPlayer realPlayer(String name,BlockPos at){
            var p=NativeTestPlayers.survival(helper,name);p.teleportTo(level,at.getX()+.5,at.getY(),at.getZ()+.5,0,0);p.hasChangedDimension();p.setNoGravity(true);players.add(p);return p;
        }
        public void close(){
            for(ServerPlayer player:players){if(place==LabyrinthPlace.SHALLOWS)Shallows.onDepart(player);if(player instanceof net.neoforged.neoforge.common.util.FakePlayer)player.discard();else NativeTestPlayers.remove(player);}
            for(var p:List.of(LabyrinthPlace.PRESERVED_CAVE,LabyrinthPlace.SHALLOWS,LabyrinthPlace.DROWNED_TOWN)){
                BlockPos b=LabyrinthPlaces.base(origin,p);AABB box=IndianLakeRooms.bounds(b,p);
                for(Entity e:level.getEntitiesOfClass(Entity.class,box,e->e instanceof LakeCongregantEntity||e instanceof LakeWitchEntity||e instanceof LakeCanoeEntity||e.getTags().contains(Shallows.WORDS)))e.discard();
                for(int x=((int)box.minX-1)>>4;x<=((int)box.maxX+1)>>4;x++)for(int z=((int)box.minZ-1)>>4;z<=((int)box.maxZ+1)>>4;z++)level.getChunkSource().removeRegionTicket(TicketType.PORTAL,new ChunkPos(x,z),3,b);
            }
            server.overworld().getDataStorage().set("the_oldest_house",oldHouse);server.overworld().getDataStorage().set("the_oldest_house_labyrinth",oldData);
            PreservedCave.clearAll();LabyrinthDoors.clearAll();LabyrinthBuilder.clearAll();
        }
    }
    private static Fixture cave,throwing,upgrade,letGo;
    private static Fixture originalCave;
    private static Fixture originalTown,originalShallows;
    private static NativeTestChunks originalTownChunks;
    @AfterBatch(batch="town_originals0493") public static void cleanOriginalTown(ServerLevel level){if(originalTownChunks!=null){originalTownChunks.close();originalTownChunks=null;}if(originalTown!=null){originalTown.close();originalTown=null;}}
    @AfterBatch(batch="shallows_originals0493") public static void cleanOriginalShallows(ServerLevel level){if(originalShallows!=null){originalShallows.close();originalShallows=null;}}
    @GameTest(template="empty",batch="town_originals0493",timeoutTicks=2400)
    public static void originalChurchResidentsSurviveLegacyAdoptionAndALateEntityLoad(GameTestHelper h){
        originalTown=new Fixture(h,new BlockPos(47900,80,47900),LabyrinthPlace.DROWNED_TOWN);var f=originalTown;var bounds=IndianLakeRooms.bounds(f.base,f.place);
        var original=f.level.getEntitiesOfClass(LakeCongregantEntity.class,bounds,e->e.getTags().contains("the_oldest_house_indian_lake_body_0")).getFirst();
        original.setCustomName(Component.literal("The original preacher"));original.setHealth(13);var id=original.getUUID();
        var removed=f.level.getEntitiesOfClass(LakeCongregantEntity.class,bounds,e->e.getTags().contains("the_oldest_house_indian_lake_body_1")).getFirst();removed.discard();
        var data=LabyrinthData.get(f.server);var state=data.state(DrownedTown.ID);state.remove("NativeOriginals0493");state.remove("FreshCast0493");data.setState(DrownedTown.ID,state);
        originalTownChunks=new NativeTestChunks();originalTownChunks.hold(f.level,bounds);boolean[] started={false};
        h.onEachTick(()->{
            if(started[0]){DrownedTown.stage(f.level,f.base,LabyrinthData.get(f.server));return;}
            if(!originalTownChunks.ready())return;started[0]=true;DrownedTown.stage(f.level,f.base,data);
            // 0.4.769: the steeple over the pulpit stands whole from its belfry to its cross, the bell where it always hung and the cross
            // on the room's highest row; inside it the air starts at the waterline, over a shaft open to the church below.
            String steeple=DrownedSteeple.missing(f.level,f.base.offset(ProofrockTown.STEEPLE),f.base.getY()-1);h.assertTrue(steeple.isEmpty(),"the drowned steeple stands as built: "+steeple);
            var bell=f.level.getBlockState(f.base.offset(30,4,-120));
            h.assertTrue(bell.is(Blocks.BELL)&&bell.getValue(BellBlock.ATTACHMENT)==net.minecraft.world.level.block.state.properties.BellAttachType.CEILING&&f.level.getBlockState(f.base.offset(30,8,-120)).is(Blocks.DIORITE_WALL)
                    &&f.level.getBlockState(f.base.offset(30,0,-120)).isAir()&&f.level.getBlockState(f.base.offset(30,-2,-120)).is(Blocks.WATER)&&f.level.getBlockState(f.base.offset(30,-4,-120)).is(Blocks.WATER),
                    "the bell hangs where it hung, the cross tops the room, and the steeple's air stands over its water, open to the nave");
            h.assertTrue(data.state(DrownedTown.ID).getCompound("NativeOriginals0493").getCompound("body0").getUUID("Id").equals(id)&&f.level.getEntitiesOfClass(LakeCongregantEntity.class,bounds,e->e.getTags().contains("the_oldest_house_indian_lake_body")).size()==6,"the loaded church adopts its original residents without refilling a removed legacy body");
            var saved=original.saveWithoutId(new CompoundTag());original.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
            f.server.overworld().getDataStorage().set("the_oldest_house_labyrinth",LabyrinthData.load(data.save(new CompoundTag(),f.level.registryAccess()),f.level.registryAccess()));
            h.runAfterDelay(140,()->{
                h.assertTrue(f.level.getEntitiesOfClass(LakeCongregantEntity.class,bounds,e->e.getTags().contains("the_oldest_house_indian_lake_body")).size()==5,"repeated native church restaging cannot replace its late original");
                var returned=DrownedTownRegistry.CONGREGANT.get().create(f.level);returned.load(saved);h.assertTrue(f.level.addFreshEntity(returned),"the serialized original preacher returns under its actual UUID");DrownedTown.stage(f.level,f.base,LabyrinthData.get(f.server));
                h.assertTrue(returned.getUUID().equals(id)&&returned.getHealth()==13&&returned.getName().getString().equals("The original preacher")&&returned.preacher(),"church posing keeps the actual UUID, name and health after SavedData reload");h.succeed();
            });
        });
    }
    @GameTest(template="empty",batch="shallows_originals0493",timeoutTicks=2400)
    public static void aReaderWhoJoinsSharesTheRecollectionAndItReusesItsLateOriginals(GameTestHelper h){
        originalShallows=new Fixture(h,new BlockPos(48700,80,48700),LabyrinthPlace.SHALLOWS);var f=originalShallows;var data=LabyrinthData.get(f.server);var bounds=IndianLakeRooms.bounds(f.base,f.place);
        var owner=f.realPlayer("memory_owner",f.base.offset(-1,0,-11));var peer=f.realPlayer("memory_peer",f.base.offset(-8,0,-11));var stranger=f.player("memory_stranger",f.base.offset(8,0,-6));
        IndianLakeProgress.hunted(data,owner.getUUID());IndianLakeProgress.hunted(data,peer.getUUID());Shallows.onArrive(owner,f.place);Shallows.onArrive(peer,f.place);
        // 0.4.157: a reader who comes while another's recollection is under way joins it (docs/SHALLOWS_TOGETHER_0_4_157.md).
        var original=Shallows.actor(owner);
        h.assertTrue(original!=null&&Shallows.actor(peer)==null&&Shallows.memory(peer)==original&&original.broadcastToPlayer(owner)&&original.broadcastToPlayer(peer)&&!original.broadcastToPlayer(stranger),"the reader who joins shares the one recollection, and nobody else is sent her");
        var shared=DrownedTownRegistry.LAKE_WITCH.get().create(f.level);h.assertTrue(shared.broadcastToPlayer(owner)&&shared.broadcastToPlayer(peer),"the real shared lake witch retains ordinary native tracking");shared.discard();
        var ownBoy=Shallows.carrier(owner);
        h.assertTrue(ownBoy!=null&&Shallows.carrier(peer)==null&&ownBoy.broadcastToPlayer(owner)&&ownBoy.broadcastToPlayer(peer)&&!ownBoy.broadcastToPlayer(stranger)
                &&Shallows.AT_FEET.equals(Shallows.personal(data,peer.getUUID()).getString(Shallows.ROLE))&&Shallows.personal(data,owner.getUUID()).getInt("Slot")==Shallows.personal(data,peer.getUUID()).getInt("Slot"),"the one who joins is to hold her feet; Lonnie is sent to both and they share one carry place");
        original.setCustomName(Component.literal("The original recollection"));var id=original.getUUID();var saved=original.saveWithoutId(new CompoundTag());original.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        var boy=f.level.getEntitiesOfClass(LakeCongregantEntity.class,bounds,e->e.getTags().contains(Shallows.BOY+"0")).getFirst();boy.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        f.server.overworld().getDataStorage().set("the_oldest_house_labyrinth",LabyrinthData.load(data.save(new CompoundTag(),f.level.registryAccess()),f.level.registryAccess()));
        h.onEachTick(()->{Shallows.onArrive(owner,f.place);Shallows.onArrive(peer,f.place);});
        h.runAfterDelay(140,()->{
            var loaded=LabyrinthData.get(f.server);
            h.assertTrue(Shallows.actor(owner)==null&&Shallows.personal(loaded,owner.getUUID()).getUUID("Actor").equals(id)&&f.level.getEntitiesOfClass(LakeWitchEntity.class,bounds,LakeWitchEntity::memory).isEmpty()&&f.level.getEntitiesOfClass(LakeCongregantEntity.class,bounds,e->e.getTags().contains(Shallows.BOY)).size()==2
                    &&owner.getUUID().equals(Shallows.with(loaded,peer.getUUID()))&&!Shallows.personal(loaded,peer.getUUID()).hasUUID("Actor"),"repeated actual arrivals retain the absent native girl and boy, and the one who joined stays with it without a recollection of their own");
            var returned=DrownedTownRegistry.LAKE_WITCH.get().create(f.level);returned.load(saved);h.assertTrue(f.level.addFreshEntity(returned),"the saved native memory UUID returns without replacement conflict");Shallows.onArrive(owner,f.place);
            h.assertTrue(Shallows.actor(owner)==returned&&returned.getUUID().equals(id)&&returned.getName().getString().equals("The original recollection")&&Shallows.memory(peer)==returned&&Shallows.lift(owner,returned)&&!IndianLakeProgress.hasThrown(loaded,owner.getUUID()),"the original remains liftable after restart, still shared, without awarding a throw");h.succeed();
        });
    }
    private static Fixture together;
    @AfterBatch(batch="shallows_together157") public static void cleanTogether(ServerLevel level){if(together!=null){together.close();together=null;}}
    /** 0.4.157: one throw for everyone on the bank. The thrower's partner holds her feet, the rest watch, and each keeps their own line. */
    @GameTest(template="empty",batch="shallows_together157",timeoutTicks=2400)
    public static void friendsOnTheBankThrowHerTogetherAndEachKeepsTheirOwnLine(GameTestHelper h){
        together=new Fixture(h,new BlockPos(50300,80,50300),LabyrinthPlace.SHALLOWS);var f=together;var data=LabyrinthData.get(f.server);
        ServerPlayer thrower=f.player("pair_thrower",f.base.offset(-1,0,-11)),feet=f.player("pair_feet",f.base.offset(2,0,-11)),bank=f.player("pair_bank",f.base.offset(-6,0,-5)),stranger=f.player("pair_stranger",f.base.offset(8,0,-6));
        IndianLakeProgress.hunted(data,thrower.getUUID());Shallows.onArrive(thrower,LabyrinthPlace.SHALLOWS);Shallows.onArrive(feet,LabyrinthPlace.SHALLOWS);Shallows.onArrive(bank,LabyrinthPlace.SHALLOWS);
        LakeWitchEntity girl=Shallows.actor(thrower);LakeCongregantEntity lonnie=Shallows.carrier(thrower);
        h.assertTrue(girl!=null&&lonnie!=null&&Shallows.actor(feet)==null&&Shallows.actor(bank)==null,"one recollection: the first reader's, with nobody else given one of their own, hunted or not");
        h.assertTrue(Shallows.AT_FEET.equals(Shallows.personal(data,feet.getUUID()).getString(Shallows.ROLE))&&Shallows.ON_BANK.equals(Shallows.personal(data,bank.getUUID()).getString(Shallows.ROLE))
                &&thrower.getUUID().equals(Shallows.with(data,feet.getUUID()))&&thrower.getUUID().equals(Shallows.with(data,bank.getUUID())),"the first to join holds her feet and the next stands on the bank");
        h.assertTrue(girl.broadcastToPlayer(feet)&&girl.broadcastToPlayer(bank)&&lonnie.broadcastToPlayer(bank)&&!girl.broadcastToPlayer(stranger)&&!lonnie.broadcastToPlayer(stranger),"everyone with her sees her and Lonnie; nobody else does");
        h.assertTrue(!Shallows.lift(feet,girl)&&girl.memoryPhase()==Shallows.LYING,"her feet wait until someone has her arms");
        bank.getInventory().setItem(5,new ItemStack(DrownedTownRegistry.DRIED_ESSAY_ONE.get()));
        int[] step={0},presses={0},wait={0};
        h.onEachTick(()->{
            f.load();if(girl.tickCount<3)return;var slot=Shallows.personal(data,thrower.getUUID()).getInt("Slot");
            switch(step[0]){
                case 0->{
                    h.assertTrue(lonnie.position().distanceToSqr(Shallows.edge(f.base,slot))<.05&&lonnie.carry()==0,"with a reader at her feet, Lonnie stands at the water's edge to count");
                    girl.interact(thrower,InteractionHand.MAIN_HAND);
                    h.assertTrue(girl.memoryPhase()==Shallows.CARRIED&&thrower.getMainHandItem().is(DrownedTownRegistry.SHALLOWS_BURDEN.get())&&!Shallows.swing(thrower,-1)&&Shallows.count(girl)==0,"the thrower takes her wrists, but she does not swing until someone has her feet");
                    h.assertTrue(!Shallows.lift(bank,girl)&&!Shallows.swing(bank,-1),"a reader on the bank cannot take hold of her");
                    h.assertTrue(Shallows.lift(feet,girl)&&feet.getMainHandItem().is(DrownedTownRegistry.SHALLOWS_BURDEN.get())&&feet.position().distanceToSqr(Shallows.carrierStance(f.base,slot))<.01&&Math.abs(feet.getYRot()-Shallows.CARRIER_YAW)<1,"the partner takes her feet at the east end of her, facing the thrower");
                    step[0]=1;
                }
                case 1->{
                    // Letting go of her feet puts her down; both take hold again.
                    feet.setShiftKeyDown(true);wait[0]++;
                    if(girl.memoryPhase()==Shallows.CARRIED){h.assertTrue(wait[0]<5,"sneaking at her feet lets go");return;}
                    feet.setShiftKeyDown(false);
                    h.assertTrue(thrower.getMainHandItem().isEmpty()&&feet.getMainHandItem().isEmpty()&&lonnie.position().distanceToSqr(Shallows.edge(f.base,slot))<.05,"when her feet are let go she is put down, both grips are gone and Lonnie stays at the edge");
                    girl.interact(thrower,InteractionHand.MAIN_HAND);h.assertTrue(Shallows.lift(feet,girl),"both take hold of her again");step[0]=2;
                }
                case 2->{
                    if(!Shallows.readyForStroke(girl))return;
                    h.assertTrue(!Shallows.swing(thrower,-1)&&Shallows.count(girl)==0,"one pair of hands alone is not a stroke");
                    h.assertTrue(Shallows.swing(feet,1)&&Shallows.count(girl)==1,"with both swinging toward the water, the lake on the thrower's left and the partner's right, she goes out on one");
                    presses[0]=1;step[0]=3;
                }
                case 3->{
                    if(!Shallows.readyForStroke(girl))return;
                    h.assertTrue(!Shallows.swing(thrower,1)&&!Shallows.swing(feet,1)&&Shallows.count(girl)==1,"swinging different ways is not a stroke");
                    step[0]=4;
                }
                case 4->{
                    if(girl.memoryPhase()==Shallows.CARRIED){
                        if(!Shallows.readyForStroke(girl))return;boolean back=presses[0]%2==1;
                        Shallows.swing(thrower,back?1:-1);if(Shallows.swing(feet,back?-1:1))presses[0]++;
                        h.assertTrue(presses[0]<=5&&!IndianLakeProgress.hasThrown(data,thrower.getUUID()),"three strokes out together release her, never more");return;
                    }
                    h.assertTrue(girl.memoryPhase()==Shallows.FLYING&&presses[0]==5&&thrower.getMainHandItem().isEmpty()&&feet.getMainHandItem().isEmpty(),"on three both let go and both grips are gone: phase="+girl.memoryPhase()+" presses="+presses[0]);
                    step[0]=5;
                }
                case 5->{
                    if(!IndianLakeProgress.hasThrown(data,thrower.getUUID()))return;
                    h.assertTrue(WitnessAccount.has(data,thrower.getUUID(),WitnessAccount.Story.SHALLOWS)&&WitnessAccount.has(data,feet.getUUID(),WitnessAccount.Story.SHALLOWS)&&WitnessAccount.has(data,bank.getUUID(),WitnessAccount.Story.SHALLOWS)&&!WitnessAccount.has(data,stranger.getUUID(),WitnessAccount.Story.SHALLOWS),"everyone with her keeps the shallows; nobody else does");
                    h.assertTrue(WitnessAccount.role(data,feet.getUUID(),WitnessAccount.Story.SHALLOWS)==VignetteRole.ACTOR&&WitnessAccount.role(data,bank.getUUID(),WitnessAccount.Story.SHALLOWS)==VignetteRole.WITNESS,"the partner threw her too; the bank watched");
                    h.assertTrue(IndianLakeProgress.hasThrown(data,feet.getUUID())&&IndianLakeProgress.hasThrown(data,bank.getUUID())&&!LabyrinthDealer.vignettesAvailable(data,feet.getUUID()).contains(LabyrinthPlace.SHALLOWS),"the school pages keep every one of them, and the shallows are not dealt to them again");
                    var mine=Shallows.witness(Shallows.personal(data,thrower.getUUID()),"");var theirs=Shallows.witness(Shallows.personal(data,feet.getUUID()),"");var watched=Shallows.witness(Shallows.personal(data,bank.getUUID()),"");
                    h.assertTrue(mine.contains("while pair_feet held her feet")&&theirs.startsWith("I held her feet while pair_thrower")&&watched.startsWith("I stood on the bank")&&watched.contains("pair_thrower and pair_feet"),"each line says how they were part of it: "+mine+" | "+theirs+" | "+watched);
                    var essay=bank.getInventory().getItem(5).get(DataComponents.WRITTEN_BOOK_CONTENT).pages().getLast().raw().getString();
                    h.assertTrue(essay.contains("pair_thrower")&&essay.contains("pair_bank"),"a carried dried essay names everyone on the bank: "+essay);
                    h.succeed();
                }
                default->{}
            }
        });
    }
    private static NativeTestChunks originalCaveChunks;
    @AfterBatch(batch="cave_originals0493") public static void cleanOriginalCave(ServerLevel level){
        if(originalCaveChunks!=null){originalCaveChunks.close();originalCaveChunks=null;}
        if(originalCave!=null){originalCave.close();originalCave=null;}
    }
    @GameTest(template="empty",batch="cave_originals0493",timeoutTicks=2400)
    public static void caveAdoptsLegacyOriginalsAndNeverReplacesLateBodiesOrAnotherCanoe(GameTestHelper h){
        originalCave=new Fixture(h,new BlockPos(46300,80,46300),LabyrinthPlace.PRESERVED_CAVE);var f=originalCave;
        // 0.4.381: the six rows of pews and the causeway are the chapel's own.
        {int pews=0,causeway=0,vanilla=0;
            for(int x=-15;x<=15;x++)for(int y=-3;y<=10;y++)for(int z=-47;z<=0;z++){var s=f.level.getBlockState(f.base.offset(x,y,z));
                if(s.is(RoomShell.PEW.get()))pews++;if(s.is(RoomShell.CAUSEWAY.get()))causeway++;if(s.is(Blocks.DARK_OAK_STAIRS)||s.is(Blocks.DARK_OAK_PLANKS))vanilla++;}
            h.assertTrue(pews==72&&causeway==27&&vanilla==0,"the chapel's pews and causeway are its own: "+pews+" pews, "+causeway+" boards, "+vanilla+" vanilla");}
        var bounds=IndianLakeRooms.bounds(f.base,f.place);originalCaveChunks=new NativeTestChunks();originalCaveChunks.hold(f.level,bounds);
        var original=f.level.getEntitiesOfClass(LakeCongregantEntity.class,bounds,e->e.getTags().contains(PreservedCave.BODY+"0")).getFirst();
        original.setCustomName(Component.literal("The original in the front pew"));original.setHealth(13);original.preservedEra(3);var id=original.getUUID();
        var removed=f.level.getEntitiesOfClass(LakeCongregantEntity.class,bounds,e->e.getTags().contains(PreservedCave.BODY+"1")).getFirst();removed.discard();
        var canoe=f.level.getEntitiesOfClass(LakeCanoeEntity.class,bounds,e->e.getTags().contains(PreservedCave.CANOE_TAG)).getFirst();var canoeId=canoe.getUUID();
        var foreign=DrownedTownRegistry.CAVE_CANOE.get().create(f.level);foreign.moveTo(Vec3.atBottomCenterOf(f.base.offset(2,0,-41)));foreign.setCustomName(Component.literal("A visitor's canoe"));f.level.addFreshEntity(foreign);
        var data=LabyrinthData.get(f.server);var state=data.state(PreservedCave.ID);
        for(String key:List.of("BodyOriginals0493","BodiesRecorded0493","CanoeOriginal0493","CanoeRecorded0493","FreshOriginals0493"))state.remove(key);
        data.setState(PreservedCave.ID,state);boolean[] started={false};
        h.onEachTick(()->{
            if(started[0]){PreservedCave.stage(f.level,f.base,LabyrinthData.get(f.server));return;}
            if(!originalCaveChunks.ready())return;started[0]=true;PreservedCave.stage(f.level,f.base,data);
            h.assertTrue(data.state(PreservedCave.ID).getCompound("BodyOriginals0493").getUUID("0").equals(id)&&data.state(PreservedCave.ID).getUUID("CanoeOriginal0493").equals(canoeId),"a fully loaded legacy scene adopts its actual native originals");
            h.assertTrue(f.level.getEntitiesOfClass(LakeCongregantEntity.class,bounds,e->e.getTags().contains(PreservedCave.BODY)).size()==23&&!foreign.isRemoved(),"a removed legacy body stays absent and another canoe is not erased");
            var bodySave=original.saveWithoutId(new CompoundTag());var canoeSave=canoe.saveWithoutId(new CompoundTag());
            original.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);canoe.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
            f.server.overworld().getDataStorage().set("the_oldest_house_labyrinth",LabyrinthData.load(data.save(new CompoundTag(),f.level.registryAccess()),f.level.registryAccess()));
            h.runAfterDelay(140,()->{
                var reloaded=LabyrinthData.get(f.server);
                h.assertTrue(f.level.getEntitiesOfClass(LakeCongregantEntity.class,bounds,e->e.getTags().contains(PreservedCave.BODY)).size()==22&&f.level.getEntitiesOfClass(LakeCanoeEntity.class,bounds,e->e.getTags().contains(PreservedCave.CANOE_TAG)).isEmpty()&&!foreign.isRemoved(),"five seconds of native restaging and SavedData reload cannot replace either late original or consume a visitor's canoe");
                var returned=DrownedTownRegistry.CONGREGANT.get().create(f.level);returned.load(bodySave);
                var returnedCanoe=DrownedTownRegistry.CAVE_CANOE.get().create(f.level);returnedCanoe.load(canoeSave);
                h.assertTrue(f.level.addFreshEntity(returned)&&f.level.addFreshEntity(returnedCanoe),"the same serialized native UUIDs return without replacement conflicts");
                PreservedCave.stage(f.level,f.base,reloaded);
                h.assertTrue(returned.getUUID().equals(id)&&returned.getHealth()==13&&returned.preservedEra()==3&&returned.getName().getString().equals("The original in the front pew")&&returnedCanoe.getUUID().equals(canoeId)&&!foreign.isRemoved(),"restaging retains the original body identity, name, health and era and the exact original canoe");h.succeed();
            });
        });
    }
    @AfterBatch(batch="lake_cave") public static void cleanCave(ServerLevel level){if(cave!=null){cave.close();cave=null;}}
    @AfterBatch(batch="lake_throw") public static void cleanThrow(ServerLevel level){if(throwing!=null){throwing.close();throwing=null;}}
    @GameTest(template="empty",batch="lake_cave",timeoutTicks=200)
    public static void nativeQuietSoundsOccupiedVisitsRoofAndCanoePreserveTheSequence(GameTestHelper h){
        cave=new Fixture(h,new BlockPos(6800,80,6800),LabyrinthPlace.PRESERVED_CAVE);Fixture f=cave;var data=LabyrinthData.get(f.server);
        ServerPlayer player=f.realPlayer("quiet_explorer",f.base.offset(0,0,-12));PreservedCave.onArrive(player,LabyrinthPlace.PRESERVED_CAVE);
        var bodies=f.level.getEntitiesOfClass(LakeCongregantEntity.class,IndianLakeRooms.bounds(f.base,f.place),e->e.getTags().contains(PreservedCave.BODY));
        h.assertTrue(bodies.size()==24&&bodies.stream().allMatch(LakeCongregantEntity::seated),"six rows hold actual seated preserved bodies");
        for(int z=-12;z>=-39;z--)h.assertTrue(f.level.noCollision(player,new AABB(f.base.getX()+.2,f.base.getY(),f.base.getZ()+z+.2,f.base.getX()+.8,f.base.getY()+1.8,f.base.getZ()+z+.8)),"the central aisle can actually be walked");
        player.setShiftKeyDown(true);
        for(int i=0;i<30;i++)f.level.gameEvent(GameEvent.STEP,player.position(),GameEvent.Context.of(player));
        h.assertTrue(data.state(PreservedCave.ID).getDouble("Voices")==0,"native crouched footsteps do not wake the congregation");
        f.level.gameEvent(GameEvent.EAT,player.position(),GameEvent.Context.of(player));
        h.assertTrue(data.state(PreservedCave.ID).getDouble("Voices")>0,"crouching does not silence eating");
        player.setShiftKeyDown(false);
        for(int i=0;i<10;i++)f.level.gameEvent(GameEvent.STEP,player.position(),GameEvent.Context.of(player));
        h.assertTrue(bodies.stream().filter(b->!b.seated()).count()==8,"the front rows begin rising before the hymn is full");
        for(int i=0;i<15;i++)f.level.gameEvent(GameEvent.STEP,player.position(),GameEvent.Context.of(player));
        h.assertTrue(bodies.stream().noneMatch(LakeCongregantEntity::seated),"all eight voices raise the full congregation");
        // A second arrival cannot reset a room somebody is still crossing.
        ServerPlayer peer=f.realPlayer("later_explorer",f.base.offset(0,0,3));PreservedCave.onArrive(peer,LabyrinthPlace.PRESERVED_CAVE);
        h.assertTrue(data.state(PreservedCave.ID).getInt("Visit")==1&&data.state(PreservedCave.ID).getDouble("Voices")==8,"occupied arrivals preserve the current hymn");
        CompoundTag roof=data.state(DrownedTown.ID);roof.putBoolean("RoofOpened",true);data.setState(DrownedTown.ID,roof);
        PreservedCave.onArrive(peer,LabyrinthPlace.PRESERVED_CAVE);h.assertTrue(!IndianLakeProgress.deadOnShore(data),"opening the roof does not erase an occupied cave");
        // Leave entirely, then enter again: the permanent shore consequence is applied once.
        player.moveTo(Vec3.atBottomCenterOf(f.base.offset(40,0,1)));peer.moveTo(Vec3.atBottomCenterOf(f.base.offset(40,0,3)));
        player.moveTo(Vec3.atBottomCenterOf(f.base.offset(0,0,-12)));
        try(var log=new HeardInTheLog(PersistentEntitySectionManager.class)){
            PreservedCave.onArrive(player,LabyrinthPlace.PRESERVED_CAVE);
            h.assertTrue(log.lines.isEmpty(),"each of the dead is moved, and none is brought into the world a second time: "+log.lines);
        }
        h.assertTrue(IndianLakeProgress.deadOnShore(data)&&bodies.stream().allMatch(b->b.getZ()>f.base.getZ()-9&&!b.seated()),"the next visit empties the pews and physically puts the dead on shore");
        var canoe=f.level.getEntitiesOfClass(LakeCanoeEntity.class,IndianLakeRooms.bounds(f.base,f.place)).getFirst();
        ItemStack phone=new ItemStack(Items.PAPER);phone.set(DataComponents.CUSTOM_NAME,Component.literal("The actual dropped phone"));
        CustomData.update(DataComponents.CUSTOM_DATA,phone,t->t.putString("Footage","steeple; night; original frames"));PreservedCave.rememberDroppedPhone(player,phone);
        player.moveTo(Vec3.atBottomCenterOf(f.base.offset(0,0,-40)));peer.moveTo(player.position());
        h.assertTrue(!PreservedCave.recoverPhone(peer),"another explorer cannot take the owner's recording");
        for(int i=0;i<player.getInventory().getContainerSize();i++)player.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));
        canoe.interact(player,InteractionHand.MAIN_HAND);h.assertTrue(PreservedCave.phoneWaiting(data,player.getUUID()),"a full inventory leaves the original phone safely in the canoe");
        player.getInventory().setItem(0,ItemStack.EMPTY);canoe.interact(player,InteractionHand.MAIN_HAND);
        h.assertTrue(ItemStack.isSameItemSameComponents(phone,player.getInventory().getItem(0))&&!PreservedCave.recoverPhone(player),"native canoe interaction returns every original component exactly once");
        h.assertTrue(!WitnessAccount.has(data,player.getUUID(),WitnessAccount.Story.PRESERVED_CAVE),"reaching the back has not yet completed the crossing");
        peer.moveTo(bodies.getFirst().position());var attack=new AttackEntityEvent(peer,bodies.getFirst());NeoForge.EVENT_BUS.post(attack);
        h.assertTrue(attack.isCanceled()&&data.state(PreservedCave.ID).getBoolean("Cold"),"attacking the preserved people ends this visit cold without destroying its actors");
        // This cold visit is not a crossing credit. A fresh empty-room arrival restores the scene's light.
        player.moveTo(Vec3.atBottomCenterOf(f.base.offset(42,0,1)));peer.moveTo(Vec3.atBottomCenterOf(f.base.offset(42,0,3)));
        player.moveTo(Vec3.atBottomCenterOf(f.base.offset(0,0,-40)));PreservedCave.onArrive(player,LabyrinthPlace.PRESERVED_CAVE);canoe.interact(player,InteractionHand.MAIN_HAND);
        // Exercise the actual return doorway and its depart hook.
        var destination=HouseTestLevel.get(f.server,HouseDimensions.OUTSIDE);
        data.pushReturn(player.getUUID(),new LabyrinthData.Waypoint(HouseDimensions.OUTSIDE,Vec3.atBottomCenterOf(f.base.offset(42,0,1)),0,true));
        player.moveTo(Vec3.atBottomCenterOf(f.base.offset(0,0,-3)));LabyrinthDoors.tickPlayer(player,f.origin);
        player.moveTo(Vec3.atBottomCenterOf(f.base.offset(0,0,3)));LabyrinthDoors.tickPlayer(player,f.origin);
        h.assertTrue(io.github.knaitoe.theoldesthouse.house.HouseTransitionEvents.isPending(player)&&data.returnDepth(player.getUUID())==1&&!WitnessAccount.has(data,player.getUUID(),WitnessAccount.Story.PRESERVED_CAVE),"a prepared return retains its exact route and grants no premature ending credit");
        io.github.knaitoe.theoldesthouse.house.HouseTransitionEvents.cancelPending(player,"native cave retry");
        h.assertTrue(data.returnDepth(player.getUUID())==1&&!WitnessAccount.has(data,player.getUUID(),WitnessAccount.Story.PRESERVED_CAVE),"canceling the return cannot discard the route or grant its ending");
        player.moveTo(Vec3.atBottomCenterOf(f.base.offset(0,0,-3)));LabyrinthDoors.tickPlayer(player,f.origin);
        player.moveTo(Vec3.atBottomCenterOf(f.base.offset(0,0,3)));LabyrinthDoors.tickPlayer(player,f.origin);
        peer.moveTo(bodies.getFirst().position());NeoForge.EVENT_BUS.post(new AttackEntityEvent(peer,bodies.getFirst()));
        h.assertTrue(data.state(PreservedCave.ID).getBoolean("Cold"),"a peer can alter the shared room while this reader's actual return is pending");
        h.runAfterDelay(1,()->io.github.knaitoe.theoldesthouse.house.HouseTransitionEvents.onPlayerTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player)));
        h.runAfterDelay(3,()->{h.assertTrue(player.serverLevel()==destination&&WitnessAccount.has(data,player.getUUID(),WitnessAccount.Story.PRESERVED_CAVE)&&data.isCompleted(PreservedCave.ID)&&data.returnDepth(player.getUUID())==0,"the actual native arrival grants the personally witnessed aftermath and consumes its real return path once");h.succeed();});
    }
    private static LiteraryTests.Fixture atTheDoor;
    @AfterBatch(batch="lake_cave_door") public static void cleanDoor(ServerLevel level){closeDoor();}
    @AfterBatch(batch="lake_cave_standing") public static void cleanStanding(ServerLevel level){closeDoor();}
    private static void closeDoor(){if(atTheDoor!=null){atTheDoor.close();atTheDoor=null;}}
    /** The cave as the House builds it, and ninety blocks east of it a hall whose door leads there. {@code then} gets the reader who has just come through it, and the cave's own corner. */
    private static void throughTheDoor(GameTestHelper h,String who,java.util.function.BiConsumer<ServerLevel,BlockPos> before,java.util.function.BiFunction<ServerPlayer,BlockPos,Afoot> way,java.util.function.BiConsumer<ServerPlayer,BlockPos> then){
        closeDoor();var place=LabyrinthPlace.PRESERVED_CAVE;var f=new LiteraryTests.Fixture(h);atTheDoor=f;var l=f.level(place);var b=f.base(place);var hall=b.offset(90,0,-20);
        var door=new LabyrinthData.Door("lake_cave_door",l.dimension(),hall,Direction.SOUTH,LabyrinthData.toPlace(place),true);ServerPlayer[] p={null};
        f.chunks.hold(l,IndianLakeRooms.bounds(b,place));f.chunks.hold(l,new AABB(b).inflate(24));f.chunks.hold(l,new AABB(hall).inflate(24));
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"waiting for the ground")).thenExecute(()->{
            h.assertTrue(LabyrinthBuilder.buildOne(l.getServer(),place),"the House builds the cave");f.built.add(place);before.accept(l,b);f.data().putDoor(door);
            for(var at:BlockPos.betweenClosed(hall.offset(-7,-1,0),hall.offset(7,7,17))){
                var r=at.subtract(hall);boolean shell=Math.abs(r.getX())==7||r.getY()==-1||r.getY()==7||r.getZ()==0||r.getZ()==17;
                l.setBlock(at,(shell?Blocks.GOLD_BLOCK:Blocks.AIR).defaultBlockState(),2);
            }
            LabyrinthBuilder.placeDoor(l,hall,Direction.SOUTH);p[0]=NativeTestPlayers.survival(h,who);f.players.add(p[0]);
            p[0].teleportTo(l,hall.getX()+.5,hall.getY(),hall.getZ()+2.5,180,0);p[0].setDeltaMovement(Vec3.ZERO);LabyrinthDoors.use(p[0],door);
            h.assertTrue(p[0].getZ()>b.getZ()+1&&p[0].distanceToSqr(Vec3.atBottomCenterOf(b.offset(0,0,1)))<9,"the hall's door has brought them before the cave's: "+p[0].position().subtract(Vec3.atLowerCornerOf(b)));
        }).thenIdle(2);
        Afoot.walk(h,seq,"in at the cave's door and out again",()->way.apply(p[0],b)).thenExecute(()->then.accept(p[0],b)).thenSucceed();
    }
    /**
     * 0.4.850: rock had stood right behind this door since 0.4.12. Every case had set its reader down inside, and nobody who came by the House's own door had ever got past it.
     */
    @GameTest(template="empty",batch="lake_cave_door",timeoutTicks=4800) public static void aReaderWalksInAtTheCavesDoorAndBackOut(GameTestHelper h){
        throughTheDoor(h,"cave_door",(l,b)->{},(p,b)->new Afoot(p,b).to(.5,0,1.5).to(.5,0,-11.5).to(.5,0,1.5),(p,b)->
            h.assertTrue(!p.level().getBlockState(b.offset(1,0,0)).isAir()&&!p.level().getBlockState(b.offset(-1,0,0)).isAir()&&!p.level().getBlockState(b.offset(0,2,0)).isAir(),"the way in is as wide as its door, and the rock goes on round it"));
    }
    /** A cave that was built before is let open by whoever comes to it next. */
    @GameTest(template="empty",batch="lake_cave_standing",timeoutTicks=4800) public static void aCaveThatStandsIsOpenedForWhoeverComes(GameTestHelper h){
        throughTheDoor(h,"cave_standing",(l,b)->{for(int y=0;y<=1;y++)l.setBlock(b.above(y),y==0?Blocks.MOSSY_COBBLESTONE.defaultBlockState():Blocks.TUFF.defaultBlockState(),2);},(p,b)->new Afoot(p,b).to(.5,0,1.5).to(.5,0,-11.5),(p,b)->{});
    }
    @GameTest(template="empty",batch="lake_throw",timeoutTicks=2400)
    public static void swungOutOnThreeSheBreaksOnTheWaterAndOnlyItsOwnerIsNamed(GameTestHelper h){
        throwing=new Fixture(h,new BlockPos(7200,80,7200),LabyrinthPlace.SHALLOWS);Fixture f=throwing;LabyrinthData data=LabyrinthData.get(f.server);
        // 0.4.769: the drowned steeple stands whole out of the lake, its spire, bell and cross where they were built.
        String steeple=DrownedSteeple.missing(f.level,f.base.offset(IndianLakeArchitecture.SHALLOWS_STEEPLE),f.base.getY()-1);h.assertTrue(steeple.isEmpty(),"the Shallows' drowned steeple stands as built: "+steeple);
        ServerPlayer owner=f.player("named_thrower",f.base.offset(-1,0,-11)),peer=f.player("unhunted_peer",f.base.offset(4,0,-7));
        // Even a manually placed debug door must respect the hunt prerequisite.
        var gate=new LabyrinthData.Door("hunt_gate",HouseDimensions.OUTSIDE,f.base.offset(42,0,1),Direction.SOUTH,"place:shallows",true);data.putDoor(gate);
        Vec3 before=peer.position();LabyrinthDoors.use(peer,gate);h.assertTrue(peer.position().equals(before)&&data.returnDepth(peer.getUUID())==0,"command doors cannot skip the personal hunt");
        IndianLakeProgress.hunted(data,owner.getUUID());Shallows.onArrive(owner,LabyrinthPlace.SHALLOWS);LakeWitchEntity girl=Shallows.actor(owner);LakeCongregantEntity boy=Shallows.carrier(owner);
        h.assertTrue(girl!=null&&boy!=null&&girl.memoryPhase()==Shallows.LYING&&boy.carry()==Shallows.HOLD&&boy.broadcastToPlayer(owner)&&!boy.broadcastToPlayer(peer),"she lies on the bank with a boy holding her feet whom only this reader is sent");
        h.assertTrue(!Shallows.lift(peer,girl)&&!IndianLakeProgress.hasThrown(data,owner.getUUID()),"entering does not count a throw, and peers cannot take this owner's recollection");
        owner.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.TORCH));h.assertTrue(!Shallows.lift(owner,girl),"taking her wrists really requires empty hands");owner.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        girl.interact(owner,InteractionHand.MAIN_HAND);
        var stance=Shallows.stance(f.base,0);
        h.assertTrue(owner.getMainHandItem().is(DrownedTownRegistry.SHALLOWS_BURDEN.get())&&girl.memoryPhase()==Shallows.CARRIED&&boy.carry()==Shallows.SWINGING
                &&owner.position().distanceToSqr(stance)<.01&&Math.abs(owner.getYRot()-Shallows.READER_YAW)<1,"native entity interaction puts the reader at her wrists, facing the boy at her feet");
        // Abandoning a carry is retryable and cleans its temporary grip and both private people.
        Shallows.onDepart(owner);h.assertTrue(!IndianLakeProgress.hasThrown(data,owner.getUUID())&&owner.getMainHandItem().isEmpty()&&girl.isRemoved()&&boy.isRemoved(),"an interrupted carry cannot grant a name or leave a grip or a boy behind");
        Shallows.onArrive(owner,LabyrinthPlace.SHALLOWS);girl=Shallows.actor(owner);girl.interact(owner,InteractionHand.MAIN_HAND);
        owner.getInventory().setItem(5,new ItemStack(DrownedTownRegistry.DRIED_ESSAY_ONE.get()));
        LakeWitchEntity flying=girl;int[] step={0},presses={0},lowest={0};double[] lastZ={0};Vec3[] still={null};
        double surface=f.base.getY()-1+8/9D;
        LakeWitchEntity stale=DrownedTownRegistry.LAKE_WITCH.get().create(f.level);stale.recollection(owner.getUUID(),f.base);
        stale.moveTo(Vec3.atBottomCenterOf(f.base.offset(2,0,-8)));f.level.addFreshEntity(stale);
        h.onEachTick(()->{
            f.load();if(flying.tickCount<3)return;
            if(stale.tickCount>0)h.assertTrue(stale.isRemoved(),"a late-loaded actor from an old visit cannot duplicate the current memory");
            if(step[0]==0){
                h.assertTrue(Shallows.swing(owner,-1)&&Shallows.count(flying)==1&&!Shallows.swing(owner,-1),"the left key swings her out once; the same key again is not a stroke");
                step[0]=1;presses[0]=1;return;
            }
            if(step[0]==1){
                // Alternate keys as each stroke allows: back, out (two), back, out (three) and both let go.
                if(flying.memoryPhase()==Shallows.CARRIED){
                    if(Shallows.readyForStroke(flying)&&Shallows.swing(owner,presses[0]%2==1?1:-1))presses[0]++;
                    h.assertTrue(presses[0]<=5&&!IndianLakeProgress.hasThrown(data,owner.getUUID()),"three strokes out release her, never more and never a credit while she is still held");
                    if(presses[0]%2==0)h.assertTrue(Shallows.count(flying)==presses[0]/2,"the boy counts only the strokes out");
                    return;
                }
                h.assertTrue(flying.memoryPhase()==Shallows.FLYING&&presses[0]==5&&owner.getMainHandItem().isEmpty(),"on three both let go mid-swing and the grip is gone: phase="+flying.memoryPhase()+" presses="+presses[0]);
                step[0]=2;return;
            }
            if(step[0]==2){
                h.assertTrue(flying.getY()>=surface-.01||flying.getZ()>f.base.getZ()-13,"the lake never takes her: y="+flying.getY()+" z="+flying.getZ());
                if(!IndianLakeProgress.hasThrown(data,owner.getUUID())){h.assertTrue(flying.memoryPhase()==Shallows.FLYING&&flying.memoryTicks<60,"thrown, she reaches the water: "+flying.position());return;}
                h.assertTrue(flying.memoryPhase()==Shallows.BROKEN&&flying.getZ()<=f.base.getZ()-14&&Math.abs(flying.getY()-surface)<.02,"she breaks on the water's surface well out from the bank: "+flying.position());
                var book=owner.getInventory().getItem(5).get(DataComponents.WRITTEN_BOOK_CONTENT);
                h.assertTrue(book.pages().getLast().raw().getString().contains("named_thrower"),"a carried dried essay gains the player's name immediately");
                h.assertTrue(WitnessAccount.has(data,owner.getUUID(),WitnessAccount.Story.SHALLOWS)&&!WitnessAccount.has(data,peer.getUUID(),WitnessAccount.Story.SHALLOWS)
                        &&!IndianLakeProgress.hasThrown(data,peer.getUUID())&&!LabyrinthDealer.vignettesAvailable(data,owner.getUUID()).contains(LabyrinthPlace.SHALLOWS),"resolution belongs to its participant and exhausts only their scene");
                h.assertTrue(!Shallows.swing(owner,-1),"a finished throw takes no more strokes");
                step[0]=3;return;
            }
            if(step[0]==3){
                h.assertTrue(!flying.isRemoved(),"the aftermath plays out before she goes");
                if(flying.memoryPhase()==Shallows.BROKEN){if(still[0]==null)still[0]=flying.position();h.assertTrue(flying.position().distanceToSqr(still[0])<1e-6,"she lies still before she moves");return;}
                if(flying.memoryPhase()==Shallows.RISING){lastZ[0]=flying.getZ();return;}
                if(flying.memoryPhase()==Shallows.SCURRY){
                    // The tick she turns from rising to running she has not stepped yet; she never comes back toward the bank.
                    h.assertTrue(flying.getZ()<=lastZ[0]&&(flying.getY()>=surface-.01||flying.getZ()<f.base.getZ()-35),"she runs away across the water's surface, toward the far woods: "+flying.position());
                    if(flying.getZ()<lastZ[0])lowest[0]++;lastZ[0]=flying.getZ();return;
                }
                h.assertTrue(flying.memoryPhase()==Shallows.GONE&&lowest[0]>20&&flying.getZ()<=f.base.getZ()-34,"she reaches the woods across the lake: "+flying.position());
                step[0]=4;h.succeed();
            }
        });
    }
    @AfterBatch(batch="lake_letgo") public static void cleanLetGo(ServerLevel level){if(letGo!=null){letGo.close();letGo=null;}}
    @GameTest(template="empty",batch="lake_letgo",timeoutTicks=2400)
    public static void lettingGoOrStoppingStartsTheCountAgainAndABlowStillRefuses(GameTestHelper h){
        letGo=new Fixture(h,new BlockPos(7800,80,7800),LabyrinthPlace.SHALLOWS);Fixture f=letGo;LabyrinthData data=LabyrinthData.get(f.server);
        ServerPlayer owner=f.player("second_thoughts",f.base.offset(-1,0,-11));IndianLakeProgress.hunted(data,owner.getUUID());
        Shallows.onArrive(owner,LabyrinthPlace.SHALLOWS);LakeWitchEntity girl=Shallows.actor(owner);LakeCongregantEntity boy=Shallows.carrier(owner);
        h.assertTrue(Shallows.lift(owner,girl)&&Shallows.swing(owner,-1),"she is taken up and swung out");
        int[] step={0};long[] at={0};
        h.onEachTick(()->{
            f.load();long now=f.level.getGameTime();
            if(step[0]==0&&Shallows.readyForStroke(girl)){owner.setShiftKeyDown(true);step[0]=1;at[0]=now;return;}
            if(step[0]==1&&now>at[0]+2){
                h.assertTrue(girl.memoryPhase()==Shallows.LYING&&Shallows.count(girl)==0&&owner.getMainHandItem().isEmpty()&&boy.carry()==Shallows.HOLD,"sneaking lets go: she is down on the bank, the count is gone, the boy still has her feet");
                owner.setShiftKeyDown(false);h.assertTrue(Shallows.lift(owner,girl)&&Shallows.swing(owner,-1)&&Shallows.count(girl)==1,"she can be taken up again");
                step[0]=2;at[0]=now;return;
            }
            if(step[0]==2&&now>at[0]+100){
                h.assertTrue(girl.memoryPhase()==Shallows.CARRIED&&Shallows.count(girl)==0&&Math.abs(Shallows.swingAngle(girl))<.05F,"a swing left alone dies down and the count starts over: angle="+Shallows.swingAngle(girl));
                Shallows.onAttack(new AttackEntityEvent(owner,boy));
                h.assertTrue(Shallows.personal(data,owner.getUUID()).getBoolean("Cold")&&girl.isRemoved()&&boy.isRemoved()&&owner.getMainHandItem().isEmpty()&&!IndianLakeProgress.hasThrown(data,owner.getUUID()),"striking the boy at her feet darkens the visit without a throw");
                // 0.4.191: the failure takes the boys' company, and the account keeps it.
                var record=Shallows.personal(data,owner.getUUID());
                h.assertTrue(record.getBoolean(Shallows.BOYS_LEFT)&&Shallows.witness(record,"I threw her.").endsWith("the boys went home without me."),"the boys go home, and the account says so");
                step[0]=3;h.succeed();
            }
        });
    }

    private static Fixture banks;private static NativeTestChunks bankChunks;
    @AfterBatch(batch="shallows_copy0554") public static void cleanBanks(ServerLevel level){
        SceneInstances.fixtureCap(null);if(bankChunks!=null){bankChunks.close();bankChunks=null;}
        if(banks!=null){
            var copy=SceneInstances.base(banks.server,LabyrinthPlace.SHALLOWS,1);
            if(copy!=null){
                AABB box=IndianLakeRooms.bounds(copy,LabyrinthPlace.SHALLOWS);
                for(Entity e:banks.level.getEntitiesOfClass(Entity.class,box,e->e instanceof LakeCongregantEntity||e instanceof LakeWitchEntity||e instanceof LakeCanoeEntity))e.discard();
                for(int x=((int)box.minX-1)>>4;x<=((int)box.maxX+1)>>4;x++)for(int z=((int)box.minZ-1)>>4;z<=((int)box.maxZ+1)>>4;z++)banks.level.getChunkSource().removeRegionTicket(TicketType.PORTAL,new ChunkPos(x,z),3,copy);
            }
            banks.close();banks=null;
        }
        SceneInstances.clear();
    }
    /**
     * 0.4.554 (owner, 13 November: "All multiplayer vignettes should be hooked through that system. If full"): six on the bank, one at her
     * wrists, one at her feet and four with the boys, are full to a seventh and never to one of the six. The seventh's door waits while a
     * second bank is made ready a million blocks west; they go in by its own door and begin a recollection of their own there, on its first
     * carry place, with a boy at her feet and three boys on the bank of its own, and the first bank's recollection is as it was. A bank whose
     * three carry places are taken by throws already made is full to a newcomer who could join none of them, whatever its count.
     */
    @GameTest(template="empty",batch="shallows_copy0554",timeoutTicks=24000)
    public static void aSeventhReaderIsGivenABankOfTheirOwn(GameTestHelper h){
        banks=new Fixture(h,new BlockPos(51900,80,51900),LabyrinthPlace.SHALLOWS);var f=banks;var place=LabyrinthPlace.SHALLOWS;var data=LabyrinthData.get(f.server);
        SceneInstances.fixtureCap(1);
        var six=new ServerPlayer[Shallows.PLACES];final ServerPlayer[] late={null};final BlockPos[] theirs={null};
        for(int i=0;i<six.length;i++)six[i]=f.realPlayer("bank_copy"+i,f.base.offset(i<2?-1+3*i:-6+i,0,i<2?-11:-5));
        IndianLakeProgress.hunted(data,six[0].getUUID());for(var p:six)Shallows.onArrive(p,place);
        h.startSequence().thenExecute(()->{
            h.assertTrue(SceneInstances.copyable(place)&&SceneInstances.party(place)==Shallows.PLACES&&Shallows.PLACES==6,"the bank has copies, six to a bank");
            var girl=Shallows.actor(six[0]);
            h.assertTrue(girl!=null&&Shallows.AT_FEET.equals(Shallows.personal(data,six[1].getUUID()).getString(Shallows.ROLE)),"one recollection, with a reader at her wrists and one at her feet");
            for(int i=2;i<six.length;i++)h.assertTrue(Shallows.ON_BANK.equals(Shallows.personal(data,six[i].getUUID()).getString(Shallows.ROLE))&&six[0].getUUID().equals(Shallows.with(data,six[i].getUUID())),"and the rest on the bank with the boys: "+six[i].getGameProfile().getName());
            late[0]=f.realPlayer("bank_copy_late",f.base.offset(0,0,40));IndianLakeProgress.hunted(data,late[0].getUUID());
            h.assertTrue(SceneInstances.held(f.server,place,0,late[0].getUUID())==6&&SceneInstances.held(f.server,place,0,six[0].getUUID())==5,"the bank is full to a seventh, never to one of the six");
            var e=SceneInstances.enter(late[0],place);
            h.assertTrue(e.door()==null&&e.waiting()&&SceneInstances.copies(data,place)==1,"the seventh's door waits while a bank of their own is made ready: "+e);
            var mine=SceneInstances.enter(six[2],place);
            h.assertTrue(mine.door()!=null&&mine.copy()==0,"one of the six goes back to theirs: "+mine);
        })
        .thenWaitUntil(()->h.assertTrue(SceneInstances.built(data,place,1)&&!SceneInstances.building(),"waiting for the second bank to stand"))
        .thenExecute(()->{
            theirs[0]=SceneInstances.base(f.server,place,1);
            h.assertTrue(theirs[0].getX()<=f.base.getX()-SceneInstances.WEST&&theirs[0].getY()==f.base.getY()&&theirs[0].getZ()==f.base.getZ(),"it stands a million blocks west of the first: "+theirs[0]);
            var e=SceneInstances.enter(late[0],place);
            h.assertTrue(e.door()!=null&&e.copy()==1&&e.door().id.equals(SceneInstances.doorId(place,1,"entry")),"the seventh goes to it by its own door: "+e);
            bankChunks=new NativeTestChunks();bankChunks.hold(f.level,IndianLakeRooms.bounds(theirs[0],place));IndianLakeRooms.keepLoaded(f.level,theirs[0],place);
        })
        .thenWaitUntil(()->h.assertTrue(bankChunks.ready(),"the second bank is resident"))
        .thenExecute(()->{
            var l=late[0];l.teleportTo(f.level,theirs[0].getX()-.5,theirs[0].getY(),theirs[0].getZ()-9.5,0,0);l.setDeltaMovement(Vec3.ZERO);
            Shallows.onArrive(l,place);
        })
        .thenWaitUntil(()->{
            var l=late[0];Shallows.onArrive(l,place);
            h.assertTrue(Shallows.actor(l)!=null&&Shallows.carrier(l)!=null,"the seventh begins a recollection of their own on the second bank");
            for(int i=0;i<3;i++)h.assertTrue(Shallows.onlooker(f.level,i,1)!=null,"the second bank's boy "+i+" is resident");
        })
        .thenExecute(()->{
            var l=late[0];var girl=Shallows.actor(l);var record=Shallows.personal(data,l.getUUID());var first=Shallows.personal(data,six[0].getUUID());
            h.assertTrue(theirs[0].equals(girl.memoryBase())&&record.getInt(Shallows.COPY)==1&&record.getInt("Slot")==first.getInt("Slot"),"on the second bank's first carry place, though the first bank's is taken: "+record+" / "+first);
            h.assertTrue(Shallows.with(data,l.getUUID())==null&&!girl.broadcastToPlayer(six[0])&&!Shallows.actor(six[0]).broadcastToPlayer(l),"joined to nobody on the first bank, and neither recollection is sent to the other's reader");
            for(int i=0;i<3;i++){
                var mine=Shallows.onlooker(f.level,i,1);var theirsBoy=Shallows.onlooker(f.level,i,0);
                h.assertTrue(mine!=null&&theirsBoy!=null&&!mine.getUUID().equals(theirsBoy.getUUID())&&IndianLakeRooms.bounds(theirs[0],place).contains(mine.position())&&IndianLakeRooms.bounds(f.base,place).contains(theirsBoy.position()),"each bank has its own boy "+i);
            }
            h.assertTrue(f.base.equals(Shallows.actor(six[0]).memoryBase())&&first.getInt(Shallows.COPY)==0&&first.getBoolean("Active"),"and the first bank's recollection is as it was");
            // A bank whose three carry places are taken by throws already made is full to a newcomer who could join none of them.
            var taken=new LabyrinthData();var players=new CompoundTag();
            for(int i=0;i<3;i++){var r=new CompoundTag();r.putBoolean("Active",true);r.putInt(Shallows.COPY,0);r.putInt("Slot",i);players.put(UUID.randomUUID().toString(),r);}
            var state=new CompoundTag();state.put("Players",players);taken.setState(Shallows.ID,state);var newcomer=UUID.randomUUID();
            h.assertTrue(!Shallows.room(f.server,taken,0,newcomer)&&Shallows.room(f.server,taken,1,newcomer),"three carry places taken with nobody to join is no room on that bank, and none of another's");
            var one=players.getAllKeys().iterator().next();var freed=players.getCompound(one);freed.putBoolean("Active",false);players.put(one,freed);state.put("Players",players);taken.setState(Shallows.ID,state);
            h.assertTrue(Shallows.room(f.server,taken,0,newcomer),"a carry place free is room again");
        }).thenSucceed();
    }
}
