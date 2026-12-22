package io.github.knaitoe.theoldesthouse.gametest;

import com.mojang.brigadier.CommandDispatcher;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.command.*;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(TheOldestHouse.MOD_ID + "_multiplayer")
@PrefixGameTestTemplate(false)
public final class PlaytestCommandTests {
    private static final List<StaircaseAccessTests.Fixture> ACTIVE = new ArrayList<>();
    @FunctionalInterface private interface Check { boolean run(StaircaseAccessTests.Fixture f, int tick); }
    private static CommandDispatcher<CommandSourceStack> commands() {
        var dispatcher = new CommandDispatcher<CommandSourceStack>(); HouseCommands.register(dispatcher); return dispatcher;
    }
    private static int command(CommandDispatcher<CommandSourceStack> d, ServerPlayer p, String text) {
        return command(d,p,"ghosthouse",text);
    }
    private static int command(CommandDispatcher<CommandSourceStack> d, ServerPlayer p, String root, String text) {
        try { return d.execute(root+" test " + text, p.createCommandSourceStack().withPermission(2)); }
        catch (Exception e) { throw new IllegalStateException(text, e); }
    }
    private static void run(GameTestHelper h, int coordinate, Check check) {
        var f = new StaircaseAccessTests.Fixture(h, coordinate); ACTIVE.add(f);
        var b = f.base;
        for (var chunk : FinaleArchitecture.routeChunks(f.origin)) f.chunks.hold(f.level, new AABB(chunk.getWorldPosition()).inflate(1));
        for (int x=-16; x<=16; x++) for (int z=30; z<=70; z++)
            f.put(f.level, b.offset(x, FinaleArchitecture.ARENA-1, z), Blocks.DEEPSLATE_TILES.defaultBlockState());
        for (int x=-FinaleArchitecture.GATE_HALF; x<=FinaleArchitecture.GATE_HALF; x++) for (int y=0; y<FinaleArchitecture.GATE_HIGH; y++)
            f.put(f.level, FinaleArchitecture.cell(f.origin).offset(x,y,0), Blocks.IRON_BARS.defaultBlockState());
        int[] tick={0};
        h.onEachTick(() -> {
            if (!f.chunks.ready()) return;
            if (!f.started) {
                f.start(); f.data().setBuilt(LabyrinthBuilder.VERSION, f.origin);
                var architecture=f.data().state("finale_architecture_049"); architecture.putLong("Origin",f.origin.asLong());
                f.data().setState("finale_architecture_049",architecture);
                // Small command cases keep their saved dressing; the traversal case removes this
                // checkpoint and requires the command itself to prepare the complete real course.
                var geometry=new net.minecraft.nbt.CompoundTag(); geometry.putLong("Origin",f.origin.asLong());
                f.data().setState("collapse_geometry_0423",geometry);
            }
            try { if (check.run(f,tick[0]++)) { close(f); h.succeed(); } }
            catch (Throwable e) { close(f); throw e; }
        });
    }
    private static void close(StaircaseAccessTests.Fixture f) {
        PlaytestCommands.clear(f.level.getServer());
        for (var chunk : WitnessEnding.releaseChunks(f.origin))
            f.level.getChunkSource().removeRegionTicket(TicketType.PORTAL,chunk,3,chunk.getWorldPosition());
        var entities=new ArrayList<Entity>();
        for(var e:f.level.getAllEntities()) if(FinaleArchitecture.contains(f.origin,e.blockPosition())
                &&(e instanceof MinotaurEntity||e instanceof ItemEntity||e.getTags().contains("HouseFinaleWords")||e.getTags().contains("HouseCollapseDebris"))) entities.add(e);
        entities.forEach(Entity::discard); f.close(); ACTIVE.remove(f);
    }
    private static void cleanup() { for(var f:new ArrayList<>(ACTIVE)) close(f); }
    @AfterBatch(batch="test_command_doors") public static void doorsCleanup(ServerLevel l){cleanup();}
    @AfterBatch(batch="test_command_cell") public static void cellCleanup(ServerLevel l){cleanup();}
    @AfterBatch(batch="test_command_claim") public static void claimCleanup(ServerLevel l){cleanup();}
    @AfterBatch(batch="test_command_collapse") public static void collapseCleanup(ServerLevel l){cleanup();}
    @AfterBatch(batch="test_command_witness") public static void witnessCleanup(ServerLevel l){cleanup();}
    @AfterBatch(batch="test_command_defeat") public static void defeatCleanup(ServerLevel l){cleanup();}
    @AfterBatch(batch="test_command_cell_door") public static void cellDoorCleanup(ServerLevel l){cleanup();}
    @AfterBatch(batch="test_command_cancel") public static void cancelCleanup(ServerLevel l){cleanup();}
    @AfterBatch(batch="test_command_shy") public static void shyCleanup(ServerLevel l){cleanup();}
    @AfterBatch(batch="test_command_escape_route") public static void escapeRouteCleanup(ServerLevel l){cleanup();}
    @AfterBatch(batch="test_command_route_peer") public static void routePeerCleanup(ServerLevel l){cleanup();}
    private static ServerPlayer source(GameTestHelper h, StaircaseAccessTests.Fixture f, String name) {
        var p=f.player(h,name); p.teleportTo(f.level,f.source.getX()+.5,f.source.getY(),f.source.getZ()+4.5,0,0);
        p.connection.resetPosition(); return p;
    }
    private static MinotaurEntity prisoner(StaircaseAccessTests.Fixture f) { return FinaleController.ensureCaged(f.level,f.origin); }

    /** The testing panel names every vignette after its source, never a blank or a made-up title. */
    @GameTest(template="empty",batch="vignette_panel_sources",timeoutTicks=20)
    public static void theTestingPanelNamesEveryVignetteAfterItsSource(GameTestHelper h){
        var missing=new ArrayList<String>();
        for(var p:LabyrinthPlace.values())if(p.slot()>=0&&p.isVignette()){var s=VignetteSources.of(p.id());if(s==null||s.title().isBlank()||s.by().isBlank())missing.add(p.id());}
        h.assertTrue(missing.isEmpty(),"every vignette has a source title and origin: missing "+missing);
        h.assertTrue("The Tell-Tale Heart".equals(VignetteSources.of("floorboards").title()),"the floorboards are The Tell-Tale Heart");
        h.assertTrue(VignetteSources.of("junction")==null,"halls are not vignettes and have no source");
        h.succeed();
    }

    @GameTest(template="empty",batch="test_command_doors",timeoutTicks=2400)
    public static void everySceneHasATabCompletableDoorAndTheAliasUsesTheRealDoor(GameTestHelper h){run(h,540000,(f,t)->{
        var d=commands(); var p=source(h,f,"test_door_owner");var peer=source(h,f,"test_door_peer");
        var mine=d.getRoot().getChild("oldesthouse").getChild("test").getChild("vignette");
        for(var place:LabyrinthPlace.values()) if(place.slot()>=0)
            h.assertTrue(mine.getChild(place.id())!=null,"every authored scene is available by its real id: "+place.id());
        h.assertTrue(!d.getRoot().getChild("oldesthouse").canUse(p.createCommandSourceStack().withPermission(0))&&!d.getRoot().getChild("ghosthouse").canUse(p.createCommandSourceStack().withPermission(0)),"ordinary players cannot run operator shortcuts under either command name");
        var lower=p.blockPosition().relative(p.getDirection(),2);f.put(f.level,lower.below(),Blocks.STONE.defaultBlockState());
        h.assertTrue(command(d,p,"vignette floorboards")==1,"the explicit alias places a native test door");
        var door=f.data().doorAt(f.level.dimension(),lower);
        h.assertTrue(door!=null&&door.command&&door.destination.equals("place:floorboards")&&f.level.getBlockState(lower).getBlock() instanceof DoorBlock&&f.level.getBlockState(lower.above()).getBlock() instanceof DoorBlock,"both native halves and the actual authored destination are registered");
        h.assertTrue(command(d,p,"vignette floorboards")==0,"an occupied doorway is not overwritten");
        h.assertTrue(FinaleProgress.phase(p.server,peer.getUUID())==FinaleProgress.Phase.UNSEEN&&WitnessAccount.count(f.data(),peer.getUUID())==0,"placing the shared door grants no peer participation");
        h.assertTrue(command(d,p,"oldesthouse","vignette remove")==1&&f.data().doorAt(f.level.dimension(),lower)==null&&f.level.getBlockState(lower).isAir(),"the legacy command removes the same original door created through the branded command");return true;
    });}

    @GameTest(template="empty",batch="test_command_cell",timeoutTicks=2400)
    public static void cellShortcutPreservesOriginalsAndDoesNotGrantStairFires(GameTestHelper h){run(h,540500,(f,t)->{
        var p=source(h,f,"test_cell_owner");var peer=source(h,f,"test_cell_peer"); var d=commands();
        var book=new ItemStack(Items.WRITTEN_BOOK);book.set(DataComponents.CUSTOM_NAME,Component.literal("Untouched account"));p.setItemInHand(InteractionHand.OFF_HAND,book);
        var before=book.copy();var peerAt=peer.position();var actor=prisoner(f);var actorId=actor.getUUID();
        var record=FinaleProgress.player(p.server,p.getUUID());record.putString("Phase","STAIRCASE");record.putBoolean("StairFireVersion",true);record.putInt("StairFires",0);FinaleProgress.save(p.server,p.getUUID(),record);
        h.assertTrue(command(d,p,"boy")==1&&p.position().distanceToSqr(Vec3.atBottomCenterOf(FinaleArchitecture.cell(f.origin).north(6)))>100,"queuing never moves the player synchronously");
        PlaytestCommands.tick(p.server);
        h.assertTrue(p.position().distanceToSqr(Vec3.atBottomCenterOf(FinaleArchitecture.cell(f.origin).north(6)))<.01,"the selected player lands in front of the loaded native cell");
        var at=p.position();record=FinaleProgress.player(p.server,p.getUUID());
        h.assertTrue(!StaircaseFire.tick(p,f.origin,record)&&p.position().equals(at)&&StaircaseFire.flames(record)==0,"inspecting the cell neither bounces upstairs nor grants a burned fire");
        h.assertTrue(actorId.equals(FinaleProgress.world(p.server).getUUID("CagedCreature"))&&actor.motion()==MinotaurEntity.CAGED&&actor.owner()==null&&ItemStack.isSameItemSameComponents(before,p.getOffhandItem())&&p.gameMode.getGameModeForPlayer()==GameType.SURVIVAL,"the same boy, exact carried original and native game mode survive");
        h.assertTrue(peer.position().equals(peerAt)&&FinaleProgress.phase(p.server,peer.getUUID())==FinaleProgress.Phase.UNSEEN&&!FinaleProgress.world(p.server).hasUUID("Owner"),"the shortcut moves only its reader and does not claim the finale");
        var outside=f.base.offset(0,FinaleArchitecture.ARENA,28);p.teleportTo(f.level,outside.getX()+.5,outside.getY(),outside.getZ()+.5,0,0);
        h.assertTrue(StaircaseFire.tick(p,f.origin,record)&&!record.getBoolean("OperatorCellVisit")&&StaircaseFire.flames(record)==0,"leaving the chamber restores the actual unlit gate without grandfathering five fires");return true;
    });}

    @GameTest(template="empty",batch="test_command_claim",timeoutTicks=2400)
    public static void offlineClaimsAndCompletedEndingsCannotBeResetByShortcuts(GameTestHelper h){run(h,541000,(f,t)->{
        var p=source(h,f,"test_claim_peer");var d=commands();var before=p.position();UUID offline=UUID.randomUUID();
        var record=new net.minecraft.nbt.CompoundTag();record.putString("Phase","RELEASE");FinaleProgress.save(p.server,offline,record);
        var world=FinaleProgress.world(p.server);world.putUUID("Owner",offline);f.data().setState(FinaleProgress.STATE,world);
        for(String text:List.of("minotaur","ending defeat","ending escape","ending witness")) h.assertTrue(command(d,p,text)==0,"an offline owner's actual cell remains reserved: "+text);
        PlaytestCommands.tick(p.server);h.assertTrue(p.position().equals(before)&&FinaleProgress.phase(p.server,offline)==FinaleProgress.Phase.RELEASE&&FinaleProgress.world(p.server).getUUID("Owner").equals(offline),"the owner, peer position and saved release remain exact");
        world=FinaleProgress.world(p.server);world.remove("Owner");f.data().setState(FinaleProgress.STATE,world);FinaleProgress.phase(p.server,p.getUUID(),FinaleProgress.Phase.WITNESSED);
        h.assertTrue(command(d,p,"minotaur")==0&&command(d,p,"ending escape")==0&&FinaleProgress.phase(p.server,p.getUUID())==FinaleProgress.Phase.WITNESSED,"terminal exclusion is never silently cleared");return true;
    });}

    @GameTest(template="empty",batch="test_command_collapse",timeoutTicks=2400)
    public static void escapeShortcutWoundsTheExistingCreatureAndStartsOnlyItsOwnerClock(GameTestHelper h){run(h,541500,(f,t)->{
        var p=source(h,f,"test_escape_owner");var peer=source(h,f,"test_escape_peer");var d=commands();var actor=prisoner(f);var id=actor.getUUID();
        var original=new ItemStack(Items.IRON_SWORD);original.setDamageValue(63);WeaponHistory.record(p,original,12);p.setItemInHand(InteractionHand.MAIN_HAND,original);var before=original.copy();
        var peerAt=peer.position();h.assertTrue(command(d,p,"ending escape")==1,"escape fixture is accepted");PlaytestCommands.tick(p.server);
        var record=FinaleProgress.player(p.server,p.getUUID());
        h.assertTrue(FinaleProgress.phase(record)==FinaleProgress.Phase.COLLAPSE&&record.getInt("CollapseTicks")==0&&id.equals(record.getUUID("Creature"))&&id.equals(FinaleProgress.world(p.server).getUUID("WoundedCreature")),"native commitment and the first real collapse beat retain one actor identity");
        h.assertTrue(actor.isAlive()&&actor.motion()==MinotaurEntity.WOUNDED&&actor.getHealth()==actor.getMaxHealth()&&ItemStack.isSameItemSameComponents(before,p.getMainHandItem()),"the actual prisoner crawls alive and no weapon is copied or consumed");
        h.assertTrue(peer.position().equals(peerAt)&&FinaleProgress.phase(p.server,peer.getUUID())==FinaleProgress.Phase.UNSEEN&&WitnessAccount.count(f.data(),peer.getUUID())==0&&!FinaleProgress.world(p.server).getBoolean("Ended"),"starting collapse neither completes demolition nor changes the peer's journey");return true;
    });}

    @GameTest(template="empty",batch="test_command_escape_route",timeoutTicks=2400)
    public static void escapeCommandPreparesTheMissingHallwayAndReachesTheRealExterior(GameTestHelper h){
        ServerPlayer[] players=new ServerPlayer[2];UUID[] prisoner={null};BarrelBlockEntity[] cache={null};
        int[] stage={0},point={0},pullClock={0};var oldDay=h.getLevel().getServer().overworld().getDayTime();
        run(h,543500,(f,t)->{
            var route=FinaleArchitecture.escapeRoute(f.origin);
            if(t==0){
                var p=players[0]=source(h,f,"complete_escape_owner");players[1]=source(h,f,"complete_escape_peer");p.setNoGravity(false);
                prisoner[0]=prisoner(f).getUUID();
                // A ready cell from an older save must not stand in for an unbuilt lower hallway.
                for(var placement:FinaleArchitecture.escapeFloorPlan(f.origin))f.put(f.level,placement.pos(),Blocks.AIR.defaultBlockState());
                h.assertTrue(f.level.getBlockState(route.get(90).below()).isAir(),"the later hallway really is absent before the command");
                f.data().setState("collapse_geometry_0423",new net.minecraft.nbt.CompoundTag());
                for(int z=63;z<=67;z++)f.put(f.level,f.base.offset(-17,FinaleArchitecture.ARENA-1,z),Blocks.DEEPSLATE_TILES.defaultBlockState());
                var supplies=FinaleCollapse.cache(f.origin);f.put(f.level,supplies,Blocks.BARREL.defaultBlockState());
                cache[0]=(BarrelBlockEntity)f.level.getBlockEntity(supplies);cache[0].clearContent();
                // Track command-authored geometry for native fixture teardown, without prebuilding it.
                var touched=f.touched.computeIfAbsent(f.level,k->new HashSet<>());
                for(var at:BlockPos.betweenClosed(f.base.offset(-25,2,63),f.base.offset(29,FinaleArchitecture.ARENA+5,120)))
                    if(at.getY()<=12||at.getX()<=f.base.getX()-17)touched.add(at.immutable());
                var outside=p.server.overworld();var doorstep=f.origin.offset(HouseLayout.FRONT_DOOR.x(),HouseLayout.FRONT_DOOR.y()-1,HouseLayout.FRONT_DOOR.z()-2);
                outside.getChunkAt(doorstep);
                for(var at:BlockPos.betweenClosed(doorstep.offset(-3,0,-3),doorstep.offset(3,0,0)))f.put(outside,at,Blocks.STONE.defaultBlockState());
                var original=new ItemStack(Items.IRON_SWORD);original.setDamageValue(63);WeaponHistory.record(p,original,12);p.setItemInHand(InteractionHand.MAIN_HAND,original);
                h.assertTrue(command(commands(),p,"ending collapse")==1,"the real collapse alias queues the full course");PlaytestCommands.tick(p.server);
                h.assertTrue(FinaleProgress.phase(p.server,p.getUUID())==FinaleProgress.Phase.COLLAPSE,"the clock starts only after route preparation");
                for(int i=4;i<route.size();i++)h.assertTrue(!f.level.getBlockState(route.get(i).below()).getCollisionShape(f.level,route.get(i).below()).isEmpty(),"every later hallway segment has a real support: "+i);
                h.assertTrue(f.level.getBlockState(FinaleArchitecture.bottomStart(f.origin).below()).is(Blocks.WATER)&&f.level.getBlockState(FinaleArchitecture.exit(f.origin)).getBlock() instanceof DoorBlock,"the physical landing and final native door are already prepared");
                h.assertTrue(f.level.getBlockEntity(supplies)==cache[0]&&cache[0].isEmpty(),"preparing the hallway retains the depleted original cache");
                return false;
            }
            var p=players[0];var peer=players[1];p.baseTick();FinaleController.tickPlayer(p,f.origin);
            var own=FinaleProgress.player(p.server,p.getUUID());
            h.assertTrue(p.isAlive(),"the command's complete course is survivable at stage="+stage[0]+" point="+point[0]+" position="+p.position());
            h.assertTrue(f.level.getEntity(prisoner[0]) instanceof MinotaurEntity actor&&actor.isAlive()&&actor.motion()==MinotaurEntity.WOUNDED,"the same wounded prisoner survives the entire native escape");
            if(stage[0]==0){
                if(own.getInt("CollapseTicks")<125)return false;
                h.assertTrue(f.level.getBlockState(FinaleCollapse.breach(f.origin)).isAir(),"the real collapse opens the west wall");stage[0]=1;
            }
            if(stage[0]==1){
                double[][] turns={{-14,56},{-14,65},{-20,65},{-20,76}};var turn=turns[point[0]];
                var target=new Vec3(f.base.getX()+turn[0]+.5,p.getY(),f.base.getZ()+turn[1]+.5);
                if(p.position().distanceToSqr(target)<.25){if(++point[0]==turns.length){stage[0]=2;point[0]=0;}}
                else walk(p,target,false);return false;
            }
            if(stage[0]==2){
                move(p,Vec3.ZERO,false);
                if(own.getBoolean("Descended")){h.assertTrue(p.getY()<8,"native collision movement falls into the water without another teleport");stage[0]=3;point[0]=1;}
                return false;
            }
            if(stage[0]==3){
                if(point[0]>=route.size()-1){p.setShiftKeyDown(false);p.setForcedPose(null);p.setPose(Pose.STANDING);stage[0]=4;return false;}
                var target=Vec3.atBottomCenterOf(route.get(point[0]));
                if(p.position().multiply(1,0,1).distanceToSqr(target.multiply(1,0,1))<.35){point[0]++;return false;}
                boolean low=point[0]>=68&&point[0]<=77;p.setShiftKeyDown(low);p.setForcedPose(low?Pose.CROUCHING:null);p.setPose(low?Pose.CROUCHING:Pose.STANDING);
                walk(p,target,point[0]>=26&&point[0]<=31||point[0]>=106&&point[0]<=111);return false;
            }
            p.setDeltaMovement(Vec3.ZERO);if(++pullClock[0]%22!=0)return false;
            var exit=FinaleArchitecture.exit(f.origin);
            NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,exit,new BlockHitResult(exit.getCenter(),net.minecraft.core.Direction.WEST,exit,false)));
            if(FinaleProgress.phase(p.server,p.getUUID())!=FinaleProgress.Phase.ESCAPED)return false;
            h.assertTrue(own.getBoolean("Passed0")&&own.getBoolean("Passed1")&&own.getBoolean("Passed2")&&FinaleProgress.player(p.server,p.getUUID()).getInt("DoorPulls")==4,"the actual jump/crouch checkpoints and four timed pulls complete the ending");
            h.assertTrue(p.serverLevel()==p.server.overworld()&&peer.serverLevel()==p.server.overworld()&&FinaleProgress.phase(p.server,peer.getUUID())==FinaleProgress.Phase.UNSEEN,"the owner fully escapes and the peer evacuates without inheriting an ending");
            h.assertTrue(p.getMainHandItem().is(Items.IRON_SWORD)&&p.getMainHandItem().getDamageValue()==63&&cache[0].isEmpty(),"the native original weapon and depleted cache remain exact");
            p.server.overworld().setDayTime(oldDay);return true;
        });
    }

    private static void walk(ServerPlayer p,Vec3 target,boolean jump){
        var d=target.subtract(p.position()).multiply(1,0,1);p.setYRot((float)(Math.atan2(d.z,d.x)*180/Math.PI)-90);
        move(p,d.lengthSqr()<.0256?d:d.normalize().scale(.16),jump);
    }
    private static void move(ServerPlayer p,Vec3 horizontal,boolean jump){
        double vertical=p.getDeltaMovement().y;
        if(p.isInWater())vertical=p.horizontalCollision?.3:Math.min(.12,Math.max(0,vertical)+.03);
        else if(p.onGround())vertical=jump?.42:0;else vertical=(vertical-.08)*.98;
        var velocity=new Vec3(horizontal.x,vertical,horizontal.z);p.setDeltaMovement(velocity);p.move(MoverType.SELF,velocity);
        if(p.verticalCollision)p.setDeltaMovement(horizontal.x,0,horizontal.z);
    }

    @GameTest(template="empty",batch="test_command_route_peer",timeoutTicks=2400)
    public static void preparingAnAbsentSupportWaitsForTheActualPeerWithoutStartingAnEnding(GameTestHelper h){run(h,544000,(f,t)->{
        var p=source(h,f,"route_wait_owner");var peer=source(h,f,"route_wait_peer");var actor=prisoner(f);var id=actor.getUUID();
        var hole=FinaleArchitecture.escapeRoute(f.origin).get(90).below();f.put(f.level,hole,Blocks.AIR.defaultBlockState());
        peer.teleportTo(f.level,hole.getX()+.5,hole.getY(),hole.getZ()+.5,0,0);peer.connection.resetPosition();var peerAt=peer.position();var ownerAt=p.position();
        var kept=new ItemStack(Items.DIAMOND,3);peer.setItemInHand(InteractionHand.OFF_HAND,kept);
        h.assertTrue(command(commands(),p,"minotaur")==1,"cell inspection also prepares the complete route");PlaytestCommands.tick(p.server);
        h.assertTrue(f.level.getBlockState(hole).isAir()&&peer.position().equals(peerAt)&&peer.getOffhandItem()==kept&&p.position().equals(ownerAt),"the command waits rather than placing stone inside a native peer or moving either player");
        h.assertTrue(FinaleProgress.phase(p.server,p.getUUID())==FinaleProgress.Phase.UNSEEN&&!FinaleProgress.world(p.server).hasUUID("Owner"),"waiting grants no phase or shared finale claim");
        peer.teleportTo(f.level,hole.getX()+.5,hole.getY()+2,hole.getZ()+.5,0,0);peer.connection.resetPosition();PlaytestCommands.tick(p.server);
        h.assertTrue(!f.level.getBlockState(hole).isAir()&&FinaleProgress.phase(p.server,p.getUUID())==FinaleProgress.Phase.STAIRCASE&&id.equals(FinaleProgress.world(p.server).getUUID("CagedCreature"))&&actor.motion()==MinotaurEntity.CAGED,"native preparation resumes after the peer clears the missing support, retaining the original prisoner");
        h.assertTrue(FinaleProgress.phase(p.server,peer.getUUID())==FinaleProgress.Phase.UNSEEN&&peer.getOffhandItem()==kept,"the peer receives no testing progress and keeps the original carried item");return true;
    });}

    @GameTest(template="empty",batch="test_command_witness",timeoutTicks=2400)
    public static void releaseFixtureStoresEquipmentAndPreservesTheSingleNativePrisoner(GameTestHelper h){run(h,542000,(f,t)->{
        var p=source(h,f,"test_witness_owner");var peer=source(h,f,"test_witness_peer");var d=commands();var actor=prisoner(f);var id=actor.getUUID();
        var sword=new ItemStack(Items.IRON_SWORD);sword.setDamageValue(91);sword.set(DataComponents.CUSTOM_NAME,Component.literal("My first edge"));WeaponHistory.record(p,sword,50);
        p.setItemInHand(InteractionHand.MAIN_HAND,sword);var shield=new ItemStack(Items.SHIELD);shield.setDamageValue(37);p.setItemInHand(InteractionHand.OFF_HAND,shield);
        for(int i=1;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));
        var at=p.position();var account=WitnessAccount.record(f.data(),p.getUUID());
        h.assertTrue(command(d,p,"ending witness")==1,"the fixture can be queued before its equipment preflight");PlaytestCommands.tick(p.server);
        h.assertTrue(p.position().equals(at)&&p.getMainHandItem()==sword&&p.getOffhandItem()==shield&&WitnessAccount.record(f.data(),p.getUUID()).equals(account)&&!FinaleProgress.world(p.server).hasUUID("Owner"),"a full inventory refuses before moving or changing any equipment/account/claim");
        p.getInventory().setItem(1,ItemStack.EMPTY);var beforeSword=sword.copy();var beforeShield=shield.copy();
        h.assertTrue(!WitnessEnding.begin(p),"ordinary peaceful release still requires the real progression and proximity");
        h.assertTrue(command(d,p,"ending witness")==1,"a free storage slot allows the explicit operator fixture");PlaytestCommands.tick(p.server);
        var record=FinaleProgress.player(p.server,p.getUUID());var item=f.level.getEntity(record.getUUID("LaidDown"));
        h.assertTrue(FinaleProgress.phase(record)==FinaleProgress.Phase.RELEASE&&id.equals(record.getUUID("Creature"))&&actor.motion()==MinotaurEntity.RELEASED&&p.getUUID().equals(actor.owner()),"the real saved release starts with the existing boy rather than another entity");
        h.assertTrue(item instanceof ItemEntity laid&&ItemStack.isSameItemSameComponents(laid.getItem(),beforeSword)&&ItemStack.isSameItemSameComponents(p.getInventory().getItem(1),beforeShield)&&p.getMainHandItem().isEmpty()&&p.getOffhandItem().isEmpty()&&!p.isShiftKeyDown(),"the worn original is laid once, the exact shield is stored, both hands are empty, and the prior crouch input is restored");
        h.assertTrue(WitnessAccount.ready(f.data(),p.getUUID())&&WitnessAccount.readPlay(f.data(),p.getUUID())&&WitnessAccount.count(f.data(),peer.getUUID())==0&&FinaleProgress.phase(p.server,peer.getUUID())==FinaleProgress.Phase.UNSEEN,"only this deliberate operator's account is staged");
        h.assertTrue(f.level.getEntitiesOfClass(MinotaurEntity.class,new AABB(FinaleArchitecture.cell(f.origin)).inflate(12),Entity::isAlive).size()==1,"there is only one live native prisoner");return true;
    });}

    @GameTest(template="empty",batch="test_command_defeat",timeoutTicks=2400)
    public static void defeatShortcutUsesNativeDeathAndSealsOnlyTheSelectedInventory(GameTestHelper h){run(h,542500,(f,t)->{
        var p=source(h,f,"test_defeat_owner");var peer=source(h,f,"test_defeat_peer");var d=commands();prisoner(f);
        var oldMother=MotherCollection.get(p.server);p.server.overworld().getDataStorage().set("the_oldest_house_mother",new MotherCollection());
        try {
            var book=new ItemStack(Items.PAPER,11);book.set(DataComponents.CUSTOM_NAME,Component.literal("Original loose pages"));var before=book.copy();p.getInventory().setItem(3,book);
            var cursor=new ItemStack(Items.DIAMOND,2);p.containerMenu.setCarried(cursor);var peerAt=peer.position();peer.getInventory().setItem(3,new ItemStack(Items.EMERALD,7));
            h.assertTrue(command(d,p,"ending defeat")==1,"defeat shortcut is explicit");PlaytestCommands.tick(p.server);
            var collection=MotherCollection.get(p.server);
            h.assertTrue(!p.isAlive()&&FinaleProgress.phase(p.server,p.getUUID())==FinaleProgress.Phase.IMPRISONED&&FinaleProgress.player(p.server,p.getUUID()).getBoolean("NeedsRespawn"),"actual native death in the fight wakes the reader in the cell: alive="+p.isAlive()+" phase="+FinaleProgress.phase(p.server,p.getUUID())+" health="+p.getHealth());
            h.assertTrue(collection.all().stream().anyMatch(e->e.sealed&&e.owner.equals(p.getUUID())&&ItemStack.isSameItemSameComponents(e.item(p.registryAccess()),before))&&collection.all().stream().anyMatch(e->e.sealed&&e.item(p.registryAccess()).is(Items.DIAMOND)&&e.item(p.registryAccess()).getCount()==2),"inventory and actual cursor components enter sealed native custody");
            h.assertTrue(peer.isAlive()&&peer.position().equals(peerAt)&&peer.getInventory().countItem(Items.EMERALD)==7&&FinaleProgress.phase(p.server,peer.getUUID())==FinaleProgress.Phase.UNSEEN&&!FinaleProgress.world(p.server).hasUUID("Owner"),"the peer keeps their life, position, property and ending, and the selected claim releases");
        } finally {p.server.overworld().getDataStorage().set("the_oldest_house_mother",oldMother);}return true;
    });}

    /** 0.4.84: killed in the fight, the reader wakes in the cell; the Minotaur watches them, goes; the cell's one door lets them out for good. */
    @GameTest(template="empty",batch="test_command_cell_door",timeoutTicks=2400)
    public static void aReaderKilledInTheFightWakesInTheCellWatchesItGoAndLeavesByItsOneDoor(GameTestHelper h){
        ServerPlayer[] woke={null};MinotaurEntity[] loose={null};int[] stage={0};
        run(h,544500,(f,t)->{
            if(stage[0]==0){
                var p=source(h,f,"cell_door_owner");var peer=source(h,f,"cell_door_peer");var d=commands();var caged=prisoner(f);var id=caged.getUUID();
                h.assertTrue(command(d,p,"ending defeat")==1,"defeat shortcut is explicit");PlaytestCommands.tick(p.server);
                h.assertTrue(!p.isAlive()&&FinaleProgress.phase(p.server,p.getUUID())==FinaleProgress.Phase.IMPRISONED&&FinaleController.imprisoned(p.server),"the fight's death keeps the reader for the cell");
                var out=f.level.getEntity(id);
                h.assertTrue(out instanceof MinotaurEntity m&&m.motion()==MinotaurEntity.LOOSE&&m.looseStage()==0&&!FinaleProgress.world(p.server).hasUUID("CagedCreature"),"the same creature is out of the cell, waiting, and no longer its prisoner");
                loose[0]=(MinotaurEntity)out;
                h.assertTrue(FinaleController.ensureCaged(f.level,f.origin)==null&&!FinaleController.start(peer),"while someone is kept, no new prisoner appears and nobody else can open the cell");
                var fresh=p.server.getPlayerList().respawn(p,false,Entity.RemovalReason.KILLED);fresh.connection.player=fresh;f.players.remove(p);f.players.add(fresh);fresh.hasChangedDimension();fresh.setNoGravity(true);woke[0]=fresh;
                h.assertTrue(fresh.isAlive()&&fresh.serverLevel()==f.level&&FinaleArchitecture.inCell(f.origin,fresh.position())&&fresh.getInventory().isEmpty(),"they wake inside the cell with nothing: at "+fresh.position());
                var door=FinaleArchitecture.cellDoor(f.origin);
                h.assertTrue(f.level.getBlockState(door).is(Blocks.IRON_DOOR)&&f.level.getBlockState(door.above()).is(Blocks.IRON_DOOR)&&f.level.getBlockState(FinaleArchitecture.cell(f.origin)).is(Blocks.IRON_BARS),"the bars are shut and the cell has its one door");
                stage[0]=1;return false;
            }
            if(stage[0]==1){
                // It looks at them through the bars a while, then lumbers off.
                var fresh=woke[0];FinaleController.tickPlayer(fresh,f.origin);
                if(loose[0].looseStage()<1)return false;
                h.assertTrue(FinaleArchitecture.inCell(f.origin,fresh.position()),"the reader is still kept in the cell");stage[0]=2;return false;
            }
            var fresh=woke[0];var door=FinaleArchitecture.cellDoor(f.origin);fresh.teleportTo(f.level,door.getX()+.5,door.getY(),door.getZ()-.5,0,0);
            NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(fresh,InteractionHand.MAIN_HAND,door,new BlockHitResult(door.getCenter(),Direction.NORTH,door,false)));
            h.assertTrue(FinaleProgress.phase(fresh.server,fresh.getUUID())==FinaleProgress.Phase.LOCKED_OUT&&!FinaleController.imprisoned(fresh.server)&&fresh.serverLevel()==fresh.server.overworld(),"the one door takes them out of the House, and they are not let back in");
            h.assertTrue(f.level.getBlockState(door).is(Blocks.DEEPSLATE_TILES)&&f.level.getBlockState(door.above()).is(Blocks.DEEPSLATE_TILES),"with nobody left inside, the door goes back to wall");
            var next=FinaleController.ensureCaged(f.level,f.origin);
            h.assertTrue(next!=null&&next.motion()==MinotaurEntity.CAGED&&!next.getUUID().equals(loose[0].getUUID())&&loose[0].isAlive()&&loose[0].motion()==MinotaurEntity.LOOSE,"the cell holds a prisoner again for the next reader, and the loose one is still out there");
            return true;
        });
    }
    @GameTest(template="empty",batch="test_command_cancel",timeoutTicks=2400)
    public static void cancellationLogoutAndDimensionChangesLeaveNoDeferredEnding(GameTestHelper h){run(h,543000,(f,t)->{
        var p=source(h,f,"test_cancel_owner");var d=commands();var at=p.position();
        h.assertTrue(command(d,p,"minotaur")==1&&command(d,p,"ending defeat")==0&&command(d,p,"cancel")==1,"duplicate queues refuse and explicit cancellation releases the pending request");PlaytestCommands.tick(p.server);
        h.assertTrue(p.position().equals(at)&&FinaleProgress.phase(p.server,p.getUUID())==FinaleProgress.Phase.UNSEEN,"a canceled queue cannot move or advance the player");
        h.assertTrue(command(d,p,"ending defeat")==1,"the next request can be queued");
        PlaytestCommands.logout(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(p));PlaytestCommands.tick(p.server);
        h.assertTrue(p.isAlive()&&p.position().equals(at)&&command(d,p,"cancel")==0,"logout removes the exact pending entity before an ending can fire");
        h.assertTrue(command(d,p,"minotaur")==1,"a final request can be queued");p.teleportTo(h.getLevel(),0.5,100,0.5,0,0);PlaytestCommands.tick(p.server);
        h.assertTrue(p.serverLevel()==h.getLevel()&&FinaleProgress.phase(p.server,p.getUUID())==FinaleProgress.Phase.UNSEEN&&command(d,p,"cancel")==0,"an unrelated dimension change cancels without dragging the reader back");
        h.assertTrue(command(d,p,"ending defeat")==1,"a request can wait before a world reset");
        try {d.execute("oldesthouse reset",p.createCommandSourceStack().withPermission(2));}catch(Exception e){throw new IllegalStateException(e);}
        HouseSavedData.get(p.server).markSpawned(f.origin);
        PlaytestCommands.tick(p.server);
        h.assertTrue(p.isAlive()&&command(d,p,"cancel")==0&&FinaleProgress.phase(p.server,p.getUUID())==FinaleProgress.Phase.UNSEEN,"reset cancels even when a House immediately respawns at exactly the same coordinates");return true;
    });}

    /** 0.4.748: loose on the stairs it shies from a living reader who comes near, and not from a spectator. */
    @GameTest(template="empty",batch="test_command_shy",timeoutTicks=2400)
    public static void theLooseMinotaurShiesFromAReaderOnTheStairsAndNotFromASpectator(GameTestHelper h){
        MinotaurEntity[] loose={null};ServerPlayer[] who={null,null};int[] stage={0},mid={0};long[] since={0};
        run(h,546500,(f,t)->{
            var route=FinaleArchitecture.staircaseRoute(f.origin);long now=f.level.getGameTime();
            if(stage[0]==0){
                mid[0]=route.size()/2;
                for(int i=Math.max(0,mid[0]-60);i<Math.min(route.size(),mid[0]+60);i++){var at=route.get(i);
                    f.put(f.level,at.below(),Blocks.DEEPSLATE_TILES.defaultBlockState());for(int y=0;y<5;y++)f.put(f.level,at.above(y),Blocks.AIR.defaultBlockState());}
                var m=prisoner(f);m.loose(java.util.UUID.randomUUID(),now);m.looseStage(2,now);m.looseStep(mid[0]);
                var at=net.minecraft.world.phys.Vec3.atBottomCenterOf(route.get(mid[0]));m.moveTo(at.x,at.y,at.z,0,0);
                m.getPersistentData().putInt("Goal0484",mid[0]);m.getPersistentData().putLong("RestUntil0484",now+100000);
                MinotaurLoose.register(f.level.getServer(),m.getUUID());loose[0]=m;
                var eye=source(h,f,"shy_eye");eye.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);var e=route.get(mid[0]+3);eye.teleportTo(f.level,e.getX()+.5,e.getY(),e.getZ()+.5,0,0);who[1]=eye;
                since[0]=now;stage[0]=1;return false;
            }
            var m=loose[0];
            if(stage[0]==1){
                if(now-since[0]<60)return false;
                h.assertTrue(m.looseStep()==mid[0]&&!m.getPersistentData().getBoolean("Shying0748"),"a spectator beside it sends it nowhere: step "+m.looseStep());
                var p=source(h,f,"shy_reader");var r=route.get(mid[0]+3);p.teleportTo(f.level,r.getX()+.5,r.getY(),r.getZ()+.5,0,0);p.setNoGravity(true);who[0]=p;
                since[0]=now;stage[0]=2;return false;
            }
            if(m.looseStep()>mid[0]-12){h.assertTrue(now-since[0]<900,"a reader three steps below it, and it has not gone off up the stairs: step "+m.looseStep()+" of "+mid[0]);return false;}
            h.assertTrue(m.isAlive()&&m.motion()==MinotaurEntity.LOOSE&&m.position().distanceTo(who[0].position())>MinotaurLoose.SHY,"it went up the stairs away from the reader, and harmed nobody: "+m.position().distanceTo(who[0].position()));
            h.assertTrue(who[0].getHealth()==who[0].getMaxHealth(),"the reader is untouched");
            return true;
        });
    }
}
