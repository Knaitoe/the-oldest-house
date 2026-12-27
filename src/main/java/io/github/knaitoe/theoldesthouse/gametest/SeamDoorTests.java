package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.Artifacts;
import io.github.knaitoe.theoldesthouse.labyrinth.EndingKeepsakeRegistry;
import io.github.knaitoe.theoldesthouse.labyrinth.EndingKeepsakes;
import io.github.knaitoe.theoldesthouse.labyrinth.HeDidItRegistry;
import io.github.knaitoe.theoldesthouse.network.HouseDoorHandlePayload;
import io.github.knaitoe.theoldesthouse.network.HouseDoorSwingPayload;
import io.github.knaitoe.theoldesthouse.network.HouseTransitionContextPayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(TheOldestHouse.MOD_ID + "_seam")
@PrefixGameTestTemplate(false)
public final class SeamDoorTests {
    private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE|Block.UPDATE_SUPPRESS_DROPS;
    private static Fixture fixture;

    private static final class Fixture implements AutoCloseable {
        final ServerLevel outside,inside;
        final HouseSavedData old;
        final BlockPos origin,lower;
        final NativeTestChunks chunks=new NativeTestChunks(),more=new NativeTestChunks();
        final List<Entity> made=new ArrayList<>();
        ServerPlayer player;
        Fixture(GameTestHelper h,int coordinate){
            var server=h.getLevel().getServer();outside=server.overworld();inside=HouseTestLevel.get(server,HouseDimensions.INTERIOR);
            old=HouseSavedData.get(server);origin=new BlockPos(coordinate,80,coordinate);
            lower=origin.offset(HouseLayout.FRONT_DOOR.x(),HouseLayout.FRONT_DOOR.y(),HouseLayout.FRONT_DOOR.z());
            chunks.hold(outside,new AABB(lower).inflate(8));chunks.hold(inside,new AABB(lower).inflate(8));
            var data=new HouseSavedData();data.markSpawned(origin);data.markInteriorInitialized();
            server.overworld().getDataStorage().set("the_oldest_house",data);
            for(var level:new ServerLevel[]{outside,inside}){
                for(int x=-2;x<=2;x++)for(int z=-5;z<=5;z++)level.setBlock(lower.offset(x,-1,z),Blocks.STONE.defaultBlockState(),FLAGS);
                door(level,false);
            }
        }
        void door(ServerLevel level,boolean open){
            var state=Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.NORTH).setValue(DoorBlock.OPEN,open);
            level.setBlock(lower,state.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER),FLAGS);
            level.setBlock(lower.above(),state.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),FLAGS);
        }
        void assertDoor(GameTestHelper h,boolean open){
            for(var level:new ServerLevel[]{outside,inside})for(var half:new BlockPos[]{lower,lower.above()}){
                var state=level.getBlockState(half);
                h.assertTrue(state.is(Blocks.SPRUCE_DOOR)&&state.getValue(DoorBlock.OPEN)==open,
                        "both native door halves agree on "+level.dimension().location()+" at "+half+"; expected open="+open+", state="+state);
            }
        }
        @Override public void close(){
            if(player!=null)NativeTestPlayers.remove(player);
            made.forEach(Entity::discard);HouseTransitionEvents.clearAll();HouseMirrorSyncEvents.clearPending();HouseChunkKeeper.release(outside.getServer());
            chunks.close();more.close();outside.getServer().overworld().getDataStorage().set("the_oldest_house",old);
        }
    }

    @AfterBatch(batch="seam_exit") public static void exitCleanup(ServerLevel level){cleanup();}
    @AfterBatch(batch="seam_copy") public static void copyCleanup(ServerLevel level){cleanup();}
    private static void cleanup(){if(fixture!=null){fixture.close();fixture=null;}}

    /** Player ticks from the click to the move: the handle's wait, then the tick that crosses. */
    private static final int HANDLE=6,CROSS=HANDLE+1;
    private static void tick(ServerPlayer p){HouseTransitionEvents.onPlayerTick(new PlayerTickEvent.Post(p));}
    private static PlayerInteractEvent.RightClickBlock click(Fixture f,ServerPlayer p){
        var click=new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,f.lower,new BlockHitResult(f.lower.getCenter(),Direction.SOUTH,f.lower,false));
        NeoForge.EVENT_BUS.post(click);return click;
    }
    /** The mock connection has no client to acknowledge respawn: the production player tick is driven once a test tick, from {@code from} to {@code to}. */
    private static void drive(GameTestHelper h,ServerPlayer p,int from,int to){for(int i=from;i<=to;i++)h.runAfterDelay(i,()->tick(p));}
    /** What the server has sent this player since the last look. */
    private static List<Packet<?>> sent(ServerPlayer p){NativeTestPlayers.flush(p);return NativeTestPlayers.packets(p);}
    @SuppressWarnings("unchecked")
    private static <T> List<T> payloads(List<Packet<?>> packets,Class<T> type){
        var out=new ArrayList<T>();
        for(var packet:packets)if(packet instanceof ClientboundCustomPayloadPacket custom&&type.isInstance(custom.payload()))out.add((T)custom.payload());
        return out;
    }
    private static int token(GameTestHelper h,List<Packet<?>> packets){
        var context=payloads(packets,HouseTransitionContextPayload.class);
        h.assertTrue(context.size()==1,"the crossing's context is sent to the clicking player: "+context.size());
        return context.getFirst().token();
    }
    private static long latches(List<Packet<?>> packets){
        return packets.stream().filter(s->s instanceof ClientboundSoundPacket sound&&HouseTransitionEvents.isLatch(sound.getSound().value())).count();
    }

    @GameTest(template="empty",batch="seam_exit",timeoutTicks=110)
    public static void realExitOpensBothDoorHalvesUntilTheWaitingPlayerPasses(GameTestHelper h){
        fixture=new Fixture(h,281000);var f=fixture;
        var barrel=f.lower.offset(2,0,4);
        for(var level:new ServerLevel[]{f.inside,f.outside})level.setBlock(barrel,Blocks.BARREL.defaultBlockState(),FLAGS);
        ((BarrelBlockEntity)f.inside.getBlockEntity(barrel)).setItem(0,new ItemStack(Items.DIAMOND,5));
        f.player=NativeTestPlayers.survival(h,"exit_waiting");var p=f.player;p.setNoGravity(true);
        p.teleportTo(f.inside,f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()+3.35,180,0);p.setDeltaMovement(Vec3.ZERO);
        var click=click(f,p);h.assertTrue(click.isCanceled()&&HouseTransitionEvents.isPending(p),"the real closed-door handle queues an exit");
        drive(h,p,1,79);
        h.runAfterDelay(CROSS+1,()->{
            h.assertTrue(p.serverLevel()==f.outside&&!HouseTransitionEvents.isPending(p),"the actual native player crosses to the Overworld");
            f.assertDoor(h,false);
        });
        h.runAfterDelay(80,()->{
            f.assertDoor(h,true);
            h.assertTrue(((BarrelBlockEntity)f.inside.getBlockEntity(barrel)).getItem(0).getCount()==5
                    &&((BarrelBlockEntity)f.outside.getBlockEntity(barrel)).isEmpty(),"exit reconciliation keeps original items solely in the authoritative container");
            p.moveTo(f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()-.75);p.setDeltaMovement(Vec3.ZERO);
            tick(p);f.assertDoor(h,false);h.succeed();
        });
    }

    @AfterBatch(batch="seam_reach") public static void reachCleanup(ServerLevel level){cleanup();}

    @GameTest(template="empty",batch="seam_reach",timeoutTicks=60)
    public static void aDoorClickedFromFullReachIsNotUndoneOnArrival(GameTestHelper h){
        fixture=new Fixture(h,285000);var f=fixture;
        f.player=NativeTestPlayers.survival(h,"exit_reach");var p=f.player;p.setNoGravity(true);
        // Native reach is 4.5 blocks from the eyes: a playtest log showed this click bounced straight back inside.
        p.teleportTo(f.inside,f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()+4.45,180,0);p.setDeltaMovement(Vec3.ZERO);
        var click=click(f,p);h.assertTrue(click.isCanceled()&&HouseTransitionEvents.isPending(p),"the far click queues an exit");
        drive(h,p,1,CROSS);
        h.runAfterDelay(CROSS+2,()->{
            h.assertTrue(p.serverLevel()==f.outside,"the player crossed");
            p.moveTo(f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()+4.45);p.setDeltaMovement(Vec3.ZERO);
            for(int i=0;i<5;i++)tick(p);
            h.assertTrue(p.serverLevel()==f.outside&&!HouseTransitionEvents.isPending(p),"the arrival spot within reach of the door does not send them back");
            h.succeed();
        });
    }

    @AfterBatch(batch="seam_pockets") public static void pocketsCleanup(ServerLevel level){
        if(fixture!=null&&fixture.player!=null)HouseKeeping.get(level.getServer()).forget(fixture.player.getUUID());HouseShifts.clearCache();cleanup();
    }

    /**
     * 0.4.826: the House puts a reader's own things away at the impossible hallway and nowhere before it (the owner, 18 November: "items
     * should only be lost on entering the impossible hallway. Not the house itself"). A reader who crosses at a shut door by its handle
     * arrives on the doorstep, outside the rooms, on the same side of the shut door; the room between rooms lies high above the manor;
     * a deepened hall is a block longer than the hall. All three are the manor.
     */
    @GameTest(template="empty",batch="seam_pockets",timeoutTicks=80)
    public static void whatAReaderCarriesStaysInTheirHandsUntilTheImpossibleHallway(GameTestHelper h){
        fixture=new Fixture(h,295000);var f=fixture;var wrong=new ArrayList<String>();var data=HouseSavedData.get(f.outside.getServer());
        f.player=NativeTestPlayers.survival(h,"door_pockets");var p=f.player;p.setNoGravity(true);HouseKeeping.get(p.server).forget(p.getUUID());
        p.teleportTo(f.outside,f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()-1.5,0,0);p.setDeltaMovement(Vec3.ZERO);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_SWORD));p.getInventory().armor.set(3,new ItemStack(Items.IRON_HELMET));
        Runnable house=()->HouseKeeping.tick(new PlayerTickEvent.Post(p));house.run();
        h.assertTrue(HouseKeeping.of(p).where==HouseKeeping.Where.OUTSIDE,"a reader on the porch has not come in yet");
        h.assertTrue(click(f,p).isCanceled()&&HouseTransitionEvents.isPending(p),"the shut door's handle takes them in");
        java.util.function.Consumer<String> held=where->{
            if(!p.getMainHandItem().is(Items.IRON_SWORD)||!p.getInventory().getArmor(3).is(Items.IRON_HELMET)||!HouseKeeping.of(p).drawer.isEmpty())
                wrong.add(where+": "+HouseKeeping.where(p)+", the drawer holds "+HouseKeeping.of(p).drawer);
        };
        drive(h,p,1,CROSS+3);for(int i=1;i<=CROSS+3;i++)h.runAfterDelay(i,house);
        h.runAfterDelay(CROSS+4,()->{
            h.assertTrue(p.serverLevel()==f.inside&&p.getZ()<f.lower.getZ(),"they stand on the doorstep, inside the House and outside its rooms: "+p.position());held.accept("on the doorstep");
            // Each place in its own turn, with the drawer's things in hand again if they were taken.
            Runnable again=()->{HouseKeeping.get(p.server).forget(p.getUUID());p.getInventory().clearContent();p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_SWORD));p.getInventory().armor.set(3,new ItemStack(Items.IRON_HELMET));
                p.moveTo(f.origin.getX()+15.5,f.origin.getY()+1,f.origin.getZ()+9.5);HouseKeeping.update(p,HouseKeeping.Where.OUTSIDE);house.run();
                h.assertTrue(HouseKeeping.of(p).where==HouseKeeping.Where.MANOR&&!HouseKeeping.of(p).loose.isEmpty(),"in the front hall what they brought is theirs to hold: "+HouseKeeping.of(p).where);};
            again.run();var pocket=HouseBetweenRoom.pocketOrigin(f.origin);p.moveTo(pocket.getX()+8.5,pocket.getY()+1,pocket.getZ()+18.5);
            h.assertTrue(HouseBetweenRoom.isInPocket(f.origin,p.getX(),p.getY(),p.getZ()),"the room between rooms is where the case looks for it: "+pocket);house.run();held.accept("in the room between rooms");
            again.run();p.moveTo(f.origin.getX()+15.5,f.origin.getY()+1,f.origin.getZ()-20.5);house.run();held.accept("in the yard inside");
            again.run();data.markHallDeepened();HouseShifts.refreshCache(data);p.moveTo(f.origin.getX()+15.5,f.origin.getY()+1,f.origin.getZ()+HouseLayout.THRESHOLD_Z+.7);
            h.assertTrue(HouseShifts.isInDeepenedHall(f.origin,p.getX(),p.getY(),p.getZ()),"the deepened hall's last block");house.run();held.accept("at the end of the deepened hall");
            h.assertTrue(wrong.isEmpty(),"nothing is taken before the impossible hallway: "+wrong);
            // The hallway takes them, and so does every place after it.
            again.run();data.markImpossibleDoorRevealed();HouseShifts.refreshCache(data);p.moveTo(f.origin.getX()+15.5,f.origin.getY()+1,f.origin.getZ()+HouseLayout.THRESHOLD_Z+6.5);house.run();
            h.assertTrue(HouseKeeping.of(p).where==HouseKeeping.Where.BEYOND&&p.getMainHandItem().isEmpty()&&HouseKeeping.of(p).drawer.size()==2,"the impossible hallway puts them in the drawer: "+HouseKeeping.of(p).where+", "+HouseKeeping.of(p).drawer);
            again.run();var base=io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces.base(f.origin,io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace.JUNCTION);p.moveTo(base.getX()+.5,base.getY()+1,base.getZ()-3.5);house.run();
            h.assertTrue(HouseKeeping.of(p).where==HouseKeeping.Where.BEYOND&&HouseKeeping.of(p).drawer.size()==2,"and so does a room of the labyrinth: "+HouseKeeping.of(p).where);
            again.run();var stairs=io.github.knaitoe.theoldesthouse.labyrinth.FinaleArchitecture.cell(f.origin).north(6);p.moveTo(stairs.getX()+.5,stairs.getY(),stairs.getZ()+.5);house.run();
            h.assertTrue(HouseKeeping.of(p).where==HouseKeeping.Where.BEYOND,"and the great staircase: "+HouseKeeping.of(p).where);
            h.succeed();
        });
    }

    @AfterBatch(batch="seam_drawers") public static void drawersCleanup(ServerLevel level){cleanup();}
    /**
     * 0.4.826: the chest of drawers and the hall stand keep every reader's own things, and there is one of each. Nobody takes them out of the
     * hall, on either side of the front door, with a tool or with powder; and a hall that has lost one, by whatever way, has it again.
     */
    @GameTest(template="empty",batch="seam_drawers",timeoutTicks=80)
    public static void theDrawersAndTheHallStandStayInTheHall(GameTestHelper h){
        fixture=new Fixture(h,297000);var f=fixture;var wrong=new ArrayList<String>();
        f.player=NativeTestPlayers.survival(h,"door_drawers");var p=f.player;p.setNoGravity(true);HouseKeeping.get(p.server).forget(p.getUUID());
        var pieces=new java.util.LinkedHashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
        pieces.put(f.origin.offset(HouseKeeping.DRAWERS),HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,Direction.EAST));
        pieces.put(f.origin.offset(HouseKeeping.STAND),HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.HALL_STAND,Direction.EAST));
        Runnable furnish=()->{for(var level:new ServerLevel[]{f.outside,f.inside})pieces.forEach((at,state)->level.setBlock(at,state,FLAGS));};
        java.util.function.BiConsumer<ServerLevel,String> stands=(level,when)->pieces.forEach((at,state)->{if(level.getBlockState(at)!=state)wrong.add(state.getValue(HouseholdFurnitureBlock.KIND)+" "+when+", "+level.dimension().location()+": "+level.getBlockState(at));});
        for(var level:new ServerLevel[]{f.outside,f.inside}){
            furnish.run();p.teleportTo(level,f.origin.getX()+15.5,f.origin.getY()+1,f.origin.getZ()+6.5,90,30);p.setDeltaMovement(Vec3.ZERO);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_AXE));
            pieces.keySet().forEach(at->p.gameMode.destroyBlock(at));stands.accept(level,"after a reader took an axe to it");
            furnish.run();var affected=new ArrayList<>(pieces.keySet());
            var blast=new net.minecraft.world.level.Explosion(level,null,f.origin.getX()+15.5,f.origin.getY()+1,f.origin.getZ()+8.5,4F,affected,net.minecraft.world.level.Explosion.BlockInteraction.DESTROY,
                net.minecraft.core.particles.ParticleTypes.EXPLOSION,net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER,net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE);
            NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.ExplosionEvent.Detonate(level,blast,List.of()));
            if(!blast.getToBlow().isEmpty())wrong.add("powder takes "+blast.getToBlow().size()+" of them, "+level.dimension().location());
        }
        // Gone all the same, as from a House where somebody carried one off before this: there again for the next reader in the hall.
        for(var level:new ServerLevel[]{f.outside,f.inside})pieces.keySet().forEach(at->level.setBlock(at,Blocks.AIR.defaultBlockState(),FLAGS));
        p.teleportTo(f.inside,f.origin.getX()+15.5,f.origin.getY()+1,f.origin.getZ()+7.5,90,30);p.setDeltaMovement(Vec3.ZERO);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        for(int i=0;i<40;i++){p.tickCount++;HouseKeeping.tick(new PlayerTickEvent.Post(p));}
        for(var level:new ServerLevel[]{f.inside,f.outside})stands.accept(level,"once a reader has stood in the hall again");
        var at=f.origin.offset(HouseKeeping.DRAWERS);
        p.gameMode.useItemOn(p,f.inside,p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter().add(.5,0,0),Direction.EAST,at,false));
        if(!(p.containerMenu instanceof HouseKeeping.Drawer))wrong.add("a hand on the drawers opens nothing: "+p.containerMenu.getClass().getSimpleName());
        p.closeContainer();h.assertTrue(wrong.isEmpty(),"the drawers and the stand are the hall's: "+wrong);h.succeed();
    }

    @AfterBatch(batch="seam_follow") public static void followCleanup(ServerLevel level){
        if(follower!=null){NativeTestPlayers.remove(follower);follower=null;}cleanup();
    }
    private static ServerPlayer follower;

    @GameTest(template="empty",batch="seam_follow",timeoutTicks=200)
    public static void aDoorStaysOpenForTheNextPlayerAndShutsOnceNobodyIsAtIt(GameTestHelper h){
        fixture=new Fixture(h,283000);var f=fixture;
        f.player=NativeTestPlayers.survival(h,"exit_leader");var p=f.player;p.setNoGravity(true);
        follower=NativeTestPlayers.survival(h,"exit_follower");var q=follower;q.setNoGravity(true);
        p.teleportTo(f.inside,f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()+3.35,180,0);p.setDeltaMovement(Vec3.ZERO);
        q.teleportTo(f.inside,f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()+1.6,180,0);q.setDeltaMovement(Vec3.ZERO);
        sent(p);var click=click(f,p);h.assertTrue(click.isCanceled()&&HouseTransitionEvents.isPending(p),"the leader's click queues an exit");
        int token=token(h,sent(p));
        drive(h,p,1,CROSS);
        h.runAfterDelay(CROSS+1,()->{
            h.assertTrue(p.serverLevel()==f.outside,"the leader crosses");
            // The leader's client says its held frame has lifted: the door opens.
            HouseTransitionEvents.frameLifted(p,token);f.assertDoor(h,true);
            p.moveTo(f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()-1.25);p.setDeltaMovement(Vec3.ZERO);
            tick(p);
            f.assertDoor(h,true);
            h.assertTrue(q.serverLevel()==f.inside&&!HouseTransitionEvents.isPending(q),"the follower in the doorway is still inside and not ejected");
        });
        h.runAfterDelay(60,()->{
            f.assertDoor(h,true);
            NativeTestPlayers.remove(q);follower=null;
            p.moveTo(f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()-7);p.setDeltaMovement(Vec3.ZERO);
        });
        h.runAfterDelay(130,()->{f.assertDoor(h,false);h.succeed();});
    }

    @AfterBatch(batch="seam_handle") public static void handleCleanup(ServerLevel level){
        if(watcher!=null){NativeTestPlayers.remove(watcher);watcher=null;}
        if(listener!=null){NativeTestPlayers.remove(listener);listener=null;}cleanup();
    }
    private static ServerPlayer watcher,listener;

    /**
     * The crossing's order: the click waits six ticks while the latch clicks, the switch is made with the door shut, the door
     * stays shut on the far side until the player's client says its held frame has lifted, and everyone near it in either
     * dimension is told when it swings open and when it swings shut.
     */
    @GameTest(template="empty",batch="seam_handle",timeoutTicks=80)
    public static void aHandleClickWaitsShutThenOpensWhenTheFrameLifts(GameTestHelper h){
        fixture=new Fixture(h,287000);var f=fixture;
        f.player=NativeTestPlayers.survival(h,"handle_reader");var p=f.player;p.setNoGravity(true);
        watcher=NativeTestPlayers.survival(h,"handle_watcher");var w=watcher;w.setNoGravity(true);
        p.teleportTo(f.inside,f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()+2.5,180,0);p.setDeltaMovement(Vec3.ZERO);
        // In the hall behind them, too far off to hold the door open.
        w.teleportTo(f.inside,f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()+5.5,180,0);w.setDeltaMovement(Vec3.ZERO);
        // And one in the yard, on the door's other side.
        listener=NativeTestPlayers.survival(h,"handle_yard");var l=listener;l.setNoGravity(true);
        l.teleportTo(f.outside,f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()-3.5,0,0);l.setDeltaMovement(Vec3.ZERO);
        sent(p);sent(w);sent(l);
        var click=click(f,p);
        h.assertTrue(click.isCanceled()&&HouseTransitionEvents.pendingPhase(p)==HouseTransitionEvents.Phase.PREPARED,"the handle queues the crossing");
        var atClick=sent(p);int token=token(h,atClick);
        var handle=payloads(atClick,HouseDoorHandlePayload.class);
        h.assertTrue(handle.size()==1&&handle.getFirst().token()==token&&handle.getFirst().door().equals(f.lower),"the clicking player is told to turn to this door: "+handle);
        long atHandle=latches(atClick),inHall=latches(sent(w)),inYard=latches(sent(l));
        h.assertTrue(atHandle==1,"the latch clicks once for the player at the handle: "+atHandle);
        h.assertTrue(inHall==1,"and once for anyone near the door on their side: "+inHall);
        h.assertTrue(inYard==1,"and once for anyone near it on the other side: "+inYard);
        NativeTestPlayers.remove(l);listener=null;
        h.assertTrue(click(f,p).isCanceled()&&HouseTransitionEvents.isPending(p),"a second click while the handle turns changes nothing");
        for(int i=1;i<=HANDLE;i++){int at=i;h.runAfterDelay(at,()->{
            tick(p);h.assertTrue(p.serverLevel()==f.inside&&HouseTransitionEvents.isPending(p),"no move while the handle turns: tick "+at);f.assertDoor(h,false);
        });}
        h.runAfterDelay(CROSS,()->{
            tick(p);
            h.assertTrue(p.serverLevel()==f.outside&&!HouseTransitionEvents.isPending(p),"the seventh tick crosses");
            f.assertDoor(h,false);
        });
        drive(h,p,CROSS+1,CROSS+5);
        h.runAfterDelay(CROSS+6,()->{
            f.assertDoor(h,false);
            sent(p);sent(w);
            HouseTransitionEvents.frameLifted(p,token+1);f.assertDoor(h,false);
            HouseTransitionEvents.frameLifted(p,token);f.assertDoor(h,true);
            for(var who:new ServerPlayer[]{p,w}){
                var swings=payloads(sent(who),HouseDoorSwingPayload.class);
                h.assertTrue(swings.size()==1&&swings.getFirst().open()&&swings.getFirst().door().equals(f.lower),"the door swings open for "+who.getGameProfile().getName()+" in "+who.serverLevel().dimension().location()+": "+swings);
            }
            HouseTransitionEvents.frameLifted(p,token);
            h.assertTrue(payloads(sent(p),HouseDoorSwingPayload.class).isEmpty(),"a second word from the client swings nothing");
            p.moveTo(f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()-1.25);p.setDeltaMovement(Vec3.ZERO);
            tick(p);f.assertDoor(h,false);
            for(var who:new ServerPlayer[]{p,w}){
                var swings=payloads(sent(who),HouseDoorSwingPayload.class);
                h.assertTrue(swings.size()==1&&!swings.getFirst().open(),"the door swings shut behind them for "+who.getGameProfile().getName()+": "+swings);
            }
            h.succeed();
        });
    }

    @AfterBatch(batch="seam_fallback") public static void fallbackCleanup(ServerLevel level){cleanup();}

    /**
     * With no word from the client (a fake player, a lost message), the far door opens three seconds after the switch: past
     * the held frame's limit of a second and a half, with room for a slow client's frames and the first, short held frame.
     */
    @GameTest(template="empty",batch="seam_fallback",timeoutTicks=100)
    public static void withoutTheClientsWordTheFarDoorOpensAfterThreeSeconds(GameTestHelper h){
        fixture=new Fixture(h,289000);var f=fixture;
        f.player=NativeTestPlayers.survival(h,"handle_silent");var p=f.player;p.setNoGravity(true);
        p.teleportTo(f.outside,f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()-2.5,0,0);p.setDeltaMovement(Vec3.ZERO);
        h.assertTrue(click(f,p).isCanceled()&&HouseTransitionEvents.isPending(p),"the handle from the yard queues the way in");
        drive(h,p,1,CROSS+70);
        h.runAfterDelay(CROSS+1,()->{h.assertTrue(p.serverLevel()==f.inside,"the player is inside");f.assertDoor(h,false);});
        h.runAfterDelay(CROSS+50,()->f.assertDoor(h,false));
        h.runAfterDelay(CROSS+65,()->{f.assertDoor(h,true);h.succeed();});
    }

    /** The swing's hinge: the shut door turned a quarter about it is the open door's real shape, and back, for every placing. */
    @GameTest(template="empty")
    public static void everyHingeTurnsTheShutDoorOntoTheOpenOne(GameTestHelper h){
        for(var facing:Direction.Plane.HORIZONTAL)for(var side:DoorHingeSide.values()){
            var door=Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,facing).setValue(DoorBlock.HINGE,side);
            var shut=door.setValue(DoorBlock.OPEN,false).getShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO).bounds();
            var open=door.setValue(DoorBlock.OPEN,true).getShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO).bounds();
            var hinge=HouseDoorSwing.hinge(facing,side);String which=facing+"/"+side+" about "+hinge;
            h.assertTrue(Math.abs(Math.abs(hinge.degrees())-90)<1e-6,"a door swings a quarter turn: "+which);
            h.assertTrue(same(HouseDoorSwing.turn(shut,hinge,1),open),"the shut door turned about its hinge lands on the open door: "+which+" gave "+HouseDoorSwing.turn(shut,hinge,1)+", open is "+open);
            h.assertTrue(same(HouseDoorSwing.turn(open,hinge,-1),shut),"the open door turned back lands on the shut door: "+which);
            h.assertTrue(same(HouseDoorSwing.turn(shut,hinge,0),shut),"no turn leaves the shut door where it is: "+which);
            h.assertTrue(shut.contains(hinge.x(),.5,hinge.z())&&open.contains(hinge.x(),.5,hinge.z()),"the hinge is in the corner the shut and open door share: "+which);
        }
        h.succeed();
    }
    private static boolean same(AABB a,AABB b){
        return Math.abs(a.minX-b.minX)<1e-6&&Math.abs(a.maxX-b.maxX)<1e-6&&Math.abs(a.minY-b.minY)<1e-6&&Math.abs(a.maxY-b.maxY)<1e-6
                &&Math.abs(a.minZ-b.minZ)<1e-6&&Math.abs(a.maxZ-b.maxZ)<1e-6;
    }

    @GameTest(template="empty",batch="seam_copy",timeoutTicks=40)
    public static void nativeMirroredDoorHalvesSurviveAnIncompleteCopyWithoutDrops(GameTestHelper h){
        fixture=new Fixture(h,281400);var f=fixture;f.door(f.inside,true);
        f.outside.setBlock(f.lower,Blocks.AIR.defaultBlockState(),FLAGS);
        f.outside.setBlock(f.lower.above(),Blocks.AIR.defaultBlockState(),FLAGS);
        f.outside.setBlock(f.lower.below(),Blocks.AIR.defaultBlockState(),FLAGS);
        HouseDimensionMirror.copyStateAndBlockEntity(f.inside,f.outside,f.lower.above());
        HouseDimensionMirror.copyStateAndBlockEntity(f.inside,f.outside,f.lower);
        HouseDimensionMirror.copyStateAndBlockEntity(f.inside,f.outside,f.lower.below());
        h.runAfterDelay(3,()->{
            f.assertDoor(h,true);
            h.assertTrue(f.outside.getBlockState(f.lower).getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER
                    &&f.outside.getBlockState(f.lower.above()).getValue(DoorBlock.HALF)==DoubleBlockHalf.UPPER,"the native mirrored lower and upper halves keep their identities");
            h.assertTrue(f.outside.getEntitiesOfClass(ItemEntity.class,new AABB(f.lower).inflate(3)).isEmpty(),"copying the two halves and their support creates no broken-door item debris");h.succeed();
        });
    }

    @AfterBatch(batch="seam_yard") public static void yardCleanup(ServerLevel level){cleanup();}
    @AfterBatch(batch="seam_keeps") public static void keepsCleanup(ServerLevel level){cleanup();}
    /** A hand on one face of a block, with this in it, through the real use path. */
    private static void use(ServerPlayer p,BlockPos at,Direction face,ItemStack held){
        p.setItemInHand(InteractionHand.MAIN_HAND,held);
        p.gameMode.useItemOn(p,p.serverLevel(),held,InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter().relative(face,.5),face,at,false));
    }

    /**
     * 0.4.826: the manor's own boxes stay shut from outside, for what is in them is in the House. What a reader sets down on the grass
     * in front of it is theirs: a chest there opens and breaks, and a furnace burns.
     */
    @GameTest(template="empty",batch="seam_yard",timeoutTicks=2400)
    public static void whatAReaderSetsDownInFrontOfTheHouseOpensBurnsAndBreaks(GameTestHelper h){
        fixture=new Fixture(h,291000);var f=fixture;var wrong=new ArrayList<String>();
        var chest=f.lower.offset(1,0,-4);var furnace=f.lower.offset(-1,0,-4);var barrel=f.lower.offset(-1,0,3);
        for(var level:new ServerLevel[]{f.inside,f.outside})level.setBlock(barrel,Blocks.BARREL.defaultBlockState(),FLAGS);
        f.player=NativeTestPlayers.survival(h,"yard_reader");var p=f.player;p.setNoGravity(true);
        p.teleportTo(f.outside,f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()-2.5,0,0);p.setDeltaMovement(Vec3.ZERO);
        use(p,chest.below(),Direction.UP,new ItemStack(Items.CHEST));use(p,furnace.below(),Direction.UP,new ItemStack(Items.FURNACE));
        // A fire burns only where the ground ticks, and that is some ticks after the ground is there.
        h.startSequence().thenIdle(30).thenWaitUntil(()->h.assertTrue(SceneReady.notTicking(f.outside,new AABB(furnace))==null,"the yard: "+SceneReady.notTicking(f.outside,new AABB(furnace)))).thenExecute(()->{
            h.assertTrue(f.outside.getBlockState(chest).is(Blocks.CHEST)&&f.outside.getBlockState(furnace).is(Blocks.FURNACE),"a chest and a furnace set down in the yard stand there");
            use(p,chest,Direction.UP,ItemStack.EMPTY);if(!(p.containerMenu instanceof net.minecraft.world.inventory.ChestMenu))wrong.add("the chest does not open");p.closeContainer();
            use(p,furnace,Direction.UP,ItemStack.EMPTY);if(!(p.containerMenu instanceof net.minecraft.world.inventory.FurnaceMenu))wrong.add("the furnace does not open");p.closeContainer();
            var fire=(net.minecraft.world.level.block.entity.FurnaceBlockEntity)f.outside.getBlockEntity(furnace);fire.setItem(0,new ItemStack(Items.BEEF,8));fire.setItem(1,new ItemStack(Items.COAL,8));
        }).thenWaitUntil(()->{
            var fire=(net.minecraft.world.level.block.entity.FurnaceBlockEntity)f.outside.getBlockEntity(furnace);
            h.assertTrue(fire.getItem(1).getCount()==7,"the furnace has taken its first coal: "+fire.getItem(1));
        }).thenIdle(40).thenExecute(()->{
            if(!f.outside.getBlockState(furnace).getValue(net.minecraft.world.level.block.AbstractFurnaceBlock.LIT))wrong.add("the furnace goes dark while it burns");
            p.gameMode.destroyBlock(chest);if(!f.outside.getBlockState(chest).isAir())wrong.add("the chest does not break");
            use(p,barrel,Direction.UP,ItemStack.EMPTY);p.gameMode.destroyBlock(barrel);
            h.assertTrue(p.containerMenu==p.inventoryMenu&&f.outside.getBlockState(barrel).is(Blocks.BARREL),"a barrel of the manor's own, inside the walls, neither opens nor breaks from out here");
            h.assertTrue(wrong.isEmpty(),"what a reader sets down in front of the House is theirs to use: "+wrong);
        }).thenIdle(40).thenExecute(()->h.assertTrue(f.outside.getBlockState(chest).isAir()&&f.inside.getBlockState(chest).isAir(),"taken up again, the chest is gone from both sides")).thenSucceed();
    }

    @AfterBatch(batch="seam_full_out") public static void fullOutCleanup(ServerLevel level){cleanup();}
    @AfterBatch(batch="seam_full_in") public static void fullInCleanup(ServerLevel level){cleanup();}
    /**
     * 0.4.847: what is in a box stays on the side it was put in, so a box set down in front of the House has an empty other on the far side
     * of the mirror. Whoever took that one up, or blew it up, took the full one with it, and a shulker box went with everything in it. The
     * empty one stands now for as long as there is something in the full one.
     */
    @GameTest(template="empty",batch="seam_full_out",timeoutTicks=2400)
    public static void theEmptyOtherOfAFullBoxOutsideTakesNothingWithIt(GameTestHelper h){full(h,315000,false);}
    @GameTest(template="empty",batch="seam_full_in",timeoutTicks=2400)
    public static void theEmptyOtherOfAFullBoxInsideTakesNothingWithIt(GameTestHelper h){full(h,325000,true);}
    private static int in(ServerLevel level,BlockPos at,Item item){return level.getBlockEntity(at) instanceof net.minecraft.world.Container c?c.countItem(item):-1;}
    private static void full(GameTestHelper h,int coordinate,boolean inside){
        fixture=new Fixture(h,coordinate);var f=fixture;var here=inside?f.inside:f.outside;var there=inside?f.outside:f.inside;var wrong=new ArrayList<String>();
        // The row before the door is yard from x -1 on; west of it the House's own wing begins.
        var box=f.lower.offset(2,0,-4);var half=f.lower.offset(0,0,-4);var rest=half.west();var stand=Vec3.atBottomCenterOf(f.lower.north(2));
        for(var at:new BlockPos[]{box,box.east(),half,rest})h.assertTrue(!HouseDimensionMirror.isWithinWalls(f.origin,at),"this is yard: "+at.subtract(f.origin));
        f.player=NativeTestPlayers.survival(h,"yard_keeper_"+(inside?"in":"out"));var p=f.player;p.setNoGravity(true);
        java.util.function.Consumer<ServerLevel> go=level->{p.teleportTo(level,stand.x,stand.y,stand.z,180,0);p.setDeltaMovement(Vec3.ZERO);};
        go.accept(here);var packed=new ItemStack(Items.SHULKER_BOX);
        packed.set(net.minecraft.core.component.DataComponents.CONTAINER,net.minecraft.world.item.component.ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND,3))));
        use(p,box.below(),Direction.UP,packed);use(p,half.below(),Direction.UP,new ItemStack(Items.CHEST));
        java.util.function.Supplier<String> what=()->"the box holds "+in(here,box,Items.DIAMOND)+" of 3 diamonds, the chest "+in(here,rest,Items.EMERALD)+" of 5 emeralds, its other half is "+here.getBlockState(half);
        h.startSequence().thenIdle(30).thenExecute(()->{
            use(p,rest.below(),Direction.UP,new ItemStack(Items.CHEST));
            h.assertTrue(here.getBlockState(half).is(Blocks.CHEST)&&here.getBlockState(half).getValue(net.minecraft.world.level.block.ChestBlock.TYPE)!=net.minecraft.world.level.block.state.properties.ChestType.SINGLE,
                "two chests side by side are one: "+here.getBlockState(half)+", "+here.getBlockState(rest));
            ((net.minecraft.world.Container)here.getBlockEntity(rest)).setItem(0,new ItemStack(Items.EMERALD,5));
        }).thenIdle(10).thenExecute(()->{
            for(var at:new BlockPos[]{box,half,rest}){h.assertTrue(there.getBlockEntity(at) instanceof net.minecraft.world.Container c&&c.isEmpty(),"the other side has each of them, empty: "+there.getBlockState(at));if(there.getBlockState(at)!=here.getBlockState(at))wrong.add("the other side has it as "+there.getBlockState(at)+", not as "+here.getBlockState(at));}
            go.accept(there);NativeTestPlayers.flush(p);NativeTestPlayers.messages(p);
            p.gameMode.destroyBlock(box);p.gameMode.destroyBlock(half);NativeTestPlayers.flush(p);
            if(NativeTestPlayers.messages(p).stream().noneMatch(m->m.contains("there is something in it")))wrong.add("whoever tries is not told why it stands");
            var piston=box.east();there.setBlock(piston,Blocks.PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.DirectionalBlock.FACING,Direction.WEST),FLAGS);
            if(!NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.PistonEvent.Pre(there,piston,Direction.WEST,net.neoforged.neoforge.event.level.PistonEvent.PistonMoveType.EXTEND)).isCanceled())wrong.add("a piston would push the empty box to pieces");
            there.setBlock(piston,Blocks.AIR.defaultBlockState(),FLAGS);
            var wither=EntityType.WITHER.create(there);wither.moveTo(stand.x,stand.y,stand.z,0,0);
            for(var at:new BlockPos[]{box,half})if(!NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent(wither,at,there.getBlockState(at))).isCanceled())wrong.add("a wither would tear down the empty "+there.getBlockState(at).getBlock().getName().getString());
        }).thenIdle(10).thenExecute(()->{
            if(in(here,box,Items.DIAMOND)!=3||in(here,rest,Items.EMERALD)!=5||!here.getBlockState(half).is(Blocks.CHEST))wrong.add("taken up by hand: "+what.get());
            go.accept(here);there.explode(null,box.getX()+.5,box.getY()+.5,box.getZ()+.5,3,net.minecraft.world.level.Level.ExplosionInteraction.TNT);
        }).thenIdle(50).thenExecute(()->{
            if(in(here,box,Items.DIAMOND)!=3||in(here,rest,Items.EMERALD)!=5||!here.getBlockState(half).is(Blocks.CHEST))wrong.add("blown up: "+what.get());
            for(var at:new BlockPos[]{box,half,rest})if(!there.getBlockState(at).is(here.getBlockState(at).getBlock()))wrong.add("the other side has lost one of them: "+there.getBlockState(at)+" at "+at.subtract(f.lower));
            for(var e:there.getEntitiesOfClass(ItemEntity.class,new AABB(box).inflate(6)))if(e.getItem().is(Items.SHULKER_BOX)||e.getItem().is(Items.CHEST))wrong.add("one more "+e.getItem().getHoverName().getString()+" than there was");
            // Set some other way, by a command or another mod's machine, the full one stands all the same and its other comes back.
            there.setBlock(box,Blocks.AIR.defaultBlockState(),FLAGS);
        }).thenIdle(50).thenExecute(()->{
            if(in(here,box,Items.DIAMOND)!=3||!inside&&!there.getBlockState(box).is(Blocks.SHULKER_BOX))wrong.add("taken away by a command: "+what.get()+", on the other side stands "+there.getBlockState(box));
            // Gone again, and somebody sets earth down in its place before it is back. The ground under it went with the explosion.
            there.setBlock(box,Blocks.AIR.defaultBlockState(),FLAGS);there.setBlock(box.below(),Blocks.STONE.defaultBlockState(),FLAGS);go.accept(there);use(p,box.below(),Direction.UP,new ItemStack(Items.DIRT));
            if(!there.getBlockState(box).is(Blocks.DIRT))wrong.add("nothing can be set down in its place: "+there.getBlockState(box));
        }).thenIdle(10).thenExecute(()->{
            if(in(here,box,Items.DIAMOND)!=3||!there.getBlockState(box).is(Blocks.SHULKER_BOX))wrong.add("something set down in its place: "+what.get()+", on the other side stands "+there.getBlockState(box));
            h.assertTrue(wrong.isEmpty(),"what somebody keeps in the yard is not lost by what becomes of its empty other: "+wrong);
            for(var at:new BlockPos[]{box,rest})((net.minecraft.world.Container)here.getBlockEntity(at)).clearContent();
            go.accept(there);for(var at:new BlockPos[]{box,half,rest})p.gameMode.destroyBlock(at);
        }).thenIdle(10).thenExecute(()->{
            for(var at:new BlockPos[]{box,half,rest})h.assertTrue(here.getBlockState(at).isAir()&&there.getBlockState(at).isAir(),"once they are empty they can be taken up from either side: "+here.getBlockState(at)+", "+there.getBlockState(at));
        }).thenSucceed();
    }

    /**
     * 0.4.834: a piston in the yard moves what stands before it and fetches it back. The mirror had copied the block while it was on its
     * way, as the unseen thing it is for those ticks, and within a second the House's side laid that over the block and the piston's head.
     */
    @GameTest(template="empty",batch="seam_piston",timeoutTicks=2400)
    public static void aPistonInFrontOfTheHouseMovesItsBlockAndFetchesItBack(GameTestHelper h){
        fixture=new Fixture(h,299000);var f=fixture;var piston=f.lower.offset(-1,0,-4);var head=piston.east();var far=head.east();var power=piston.west();var old=f.lower.offset(0,0,-3);
        f.player=NativeTestPlayers.survival(h,"yard_builder");var p=f.player;p.setNoGravity(true);
        p.teleportTo(f.outside,f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()-2.5,90,0);p.setDeltaMovement(Vec3.ZERO);
        java.util.function.Function<ServerLevel,String> stands=level->java.util.stream.Stream.of(piston,head,far).map(at->{var s=level.getBlockState(at);
            return s.getBlock().getDescriptionId().replace("block.minecraft.","")+(s.is(Blocks.STICKY_PISTON)&&s.getValue(net.minecraft.world.level.block.piston.PistonBaseBlock.EXTENDED)?" out":"");}).collect(java.util.stream.Collectors.joining(", "));
        java.util.function.Consumer<String> both=want->{for(var level:new ServerLevel[]{f.outside,f.inside})h.assertTrue(stands.apply(level).equals(want),"in "+level.dimension().location()+" there stand "+want+": "+stands.apply(level));};
        h.startSequence().thenIdle(10).thenWaitUntil(()->{for(var level:new ServerLevel[]{f.outside,f.inside})h.assertTrue(SceneReady.notTicking(level,new AABB(piston).inflate(2,0,1))==null,"the yard: "+SceneReady.notTicking(level,new AABB(piston).inflate(2,0,1)));})
            .thenExecute(()->{
                // What an older version left behind on both sides: the block that was on its way, and nothing that moves it.
                for(var level:new ServerLevel[]{f.outside,f.inside})level.setBlock(old,Blocks.MOVING_PISTON.defaultBlockState(),FLAGS);
                // Whoever sets a piston down has it face them: they look west, and it looks east.
                p.setYRot(90);p.setYHeadRot(90);p.setXRot(0);use(p,piston.below(),Direction.UP,new ItemStack(Items.STICKY_PISTON));use(p,head.below(),Direction.UP,new ItemStack(Items.EMERALD_BLOCK));
                h.assertTrue(f.outside.getBlockState(piston).getValue(net.minecraft.world.level.block.piston.PistonBaseBlock.FACING)==Direction.EAST,"the piston looks at the block");})
            .thenIdle(45).thenExecute(()->both.accept("sticky_piston, emerald_block, air")).thenIdle(1)
            .thenExecute(()->use(p,power.below(),Direction.UP,new ItemStack(Items.REDSTONE_BLOCK))).thenIdle(45).thenExecute(()->both.accept("sticky_piston out, piston_head, emerald_block")).thenIdle(1)
            .thenExecute(()->p.gameMode.destroyBlock(power)).thenIdle(45).thenExecute(()->both.accept("sticky_piston, emerald_block, air")).thenIdle(1)
            .thenExecute(()->{for(var level:new ServerLevel[]{f.outside,f.inside})h.assertTrue(level.getBlockState(old).isAir(),"what was left of one in an older world is gone from "+level.dimension().location()+": "+level.getBlockState(old));}).thenIdle(1)
            .thenExecute(()->{
                // Once a second the two sides are compared, and now and then that falls on the very ticks in which something is on its way.
                var going=f.lower.offset(0,2,-4);var coming=f.lower.offset(0,3,-4);
                java.util.function.BiConsumer<ServerLevel,BlockPos> moving=(level,at)->{level.setBlock(at,Blocks.MOVING_PISTON.defaultBlockState(),FLAGS);
                    level.setBlockEntity(net.minecraft.world.level.block.piston.MovingPistonBlock.newMovingBlockEntity(at,Blocks.MOVING_PISTON.defaultBlockState(),Blocks.GOLD_BLOCK.defaultBlockState(),Direction.EAST,true,false));};
                moving.accept(f.inside,going);moving.accept(f.outside,coming);
                HouseDimensionMirror.reconcileAuthoritativeDomestic(f.inside,f.outside,f.origin);
                h.assertTrue(f.outside.getBlockState(going).isAir(),"what is on its way inside is not shown in the yard before it has come to rest: "+f.outside.getBlockState(going));
                h.assertTrue(f.outside.getBlockState(coming).is(Blocks.MOVING_PISTON)&&f.outside.getBlockEntity(coming)!=null,"and what is on its way in the yard is not written over: "+f.outside.getBlockState(coming));
            }).thenIdle(1).thenSucceed();
    }

    /**
     * 0.4.834: an animal tied in the yard is seen from inside the House as it stands there, and without a lead of its own. That had been
     * read in with the rest of it, found nothing on the House's side to hang from, and fell into the grass, a new one every few seconds.
     */
    /**
     * What a piston has in its grip is looked at again until it has come to rest. Whoever walks off meanwhile takes the ground with them, and
     * nothing comes to rest there any more: that look must not hold the ground itself, on whichever side it is.
     */
    @GameTest(template="empty",batch="seam_edge",timeoutTicks=2400)
    public static void whatAPistonHeldWhenItsGroundWasLeftHoldsNoGround(GameTestHelper h){
        fixture=new Fixture(h,303000);var f=fixture;
        // At the yard's far end the ground is there and does not tick: what is on its way there stays so.
        var gone=f.lower.offset(0,0,-46);var built=gone.offset(3,0,0);
        java.util.function.BiConsumer<ServerLevel,BlockPos> placed=(level,at)->NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent(
            net.neoforged.neoforge.common.util.BlockSnapshot.create(level.dimension(),level,at),Blocks.STONE.defaultBlockState(),null));
        h.startSequence().thenWaitUntil(()->h.assertTrue(Chunks.here(f.outside,gone)&&Chunks.here(f.inside,gone),"the yard's far end is there on both sides")).thenExecute(()->{
            for(var at:new BlockPos[]{gone,built}){
                f.outside.setBlock(at,Blocks.MOVING_PISTON.defaultBlockState(),FLAGS);
                f.outside.setBlockEntity(net.minecraft.world.level.block.piston.MovingPistonBlock.newMovingBlockEntity(at,Blocks.MOVING_PISTON.defaultBlockState(),Blocks.GOLD_BLOCK.defaultBlockState(),Direction.EAST,true,false));}
            placed.accept(f.outside,gone);
            f.inside.setBlock(built,Blocks.EMERALD_BLOCK.defaultBlockState(),FLAGS);placed.accept(f.inside,built);})
            .thenIdle(5).thenExecute(()->{
                for(var at:new BlockPos[]{gone,built})h.assertTrue(f.outside.getBlockState(at).is(Blocks.MOVING_PISTON)&&f.outside.getBlockEntity(at)!=null,"it is still on its way at "+at.subtract(f.lower)+": "+f.outside.getBlockState(at));
                h.assertTrue(f.inside.getBlockState(gone).isAir()&&f.inside.getBlockState(built).is(Blocks.EMERALD_BLOCK),"and nothing of it has come inside: "+f.inside.getBlockState(gone)+", "+f.inside.getBlockState(built));
                f.more.hold(f.inside,new AABB(built));f.chunks.close();}).thenIdle(1)
            .thenWaitUntil(()->h.assertTrue(!Chunks.here(f.outside,gone),"nobody is near the yard any more, and its far end is let go"))
            .thenIdle(3).thenExecute(()->h.assertTrue(f.outside.getBlockState(built).is(Blocks.EMERALD_BLOCK),"what was set down inside stands outside too: "+f.outside.getBlockState(built))).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="seam_edge") public static void edgeCleanup(ServerLevel level){cleanup();}
    @GameTest(template="empty",batch="seam_lead",timeoutTicks=2400)
    public static void whatIsTiedInTheYardGivesNoLeadsAwayInside(GameTestHelper h){
        fixture=new Fixture(h,301000);var f=fixture;var post=f.lower.offset(0,0,-4);var at=f.lower.offset(1,0,-4);f.outside.setBlock(post,Blocks.OAK_FENCE.defaultBlockState(),FLAGS);
        f.player=NativeTestPlayers.survival(h,"yard_watcher");var p=f.player;p.setNoGravity(true);
        p.teleportTo(f.inside,f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()+3.35,180,0);p.setDeltaMovement(Vec3.ZERO);
        var cow=EntityType.COW.create(f.outside);var view=new AABB(at).inflate(8);java.util.function.Supplier<List<Mob>> seen=()->f.inside.getEntitiesOfClass(Mob.class,view,HouseExteriorEntityMirror::isProjection);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.chunks.ticking(),"both yards"))
            .thenExecute(()->{
                cow.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,0,0);cow.setNoGravity(true);cow.setPersistenceRequired();f.outside.addFreshEntity(cow);f.made.add(cow);
                var knot=net.minecraft.world.entity.decoration.LeashFenceKnotEntity.getOrCreateKnot(f.outside,post);f.made.add(knot);cow.setLeashedTo(knot,true);
            }).thenWaitUntil(()->h.assertTrue(seen.get().size()==1,"the cow is seen from inside"))
            .thenIdle(260).thenExecute(()->{
                h.assertTrue(cow.isAlive()&&cow.isLeashed()&&seen.get().size()==1,"the cow stands tied in the yard, and is seen from inside: "+cow.isLeashed()+", "+seen.get().size());
                int leads=f.inside.getEntitiesOfClass(ItemEntity.class,view,e->e.getItem().is(Items.LEAD)).size();
                h.assertTrue(leads==0,"no lead lies in the grass on the House's side: "+leads);
                h.assertTrue(!((net.minecraft.world.entity.Leashable)seen.get().getFirst()).isLeashed(),"it hangs on nothing there");
            }).thenIdle(1).thenSucceed();
    }

    /** 0.4.826: a fuse or a drawing hung on a wall near the House is seen from both sides, and is given back once, on the side it was hung on. */
    @GameTest(template="empty",batch="seam_keeps",timeoutTicks=200)
    public static void whatAReaderHangsNearTheHouseIsGivenBackOnceOnTheirOwnSide(GameTestHelper h){
        fixture=new Fixture(h,293000);var f=fixture;var wrong=new ArrayList<String>();
        var fuse=f.lower.offset(-1,0,-4);var drawing=f.lower.offset(1,0,-4);
        for(var level:new ServerLevel[]{f.inside,f.outside})for(var at:new BlockPos[]{fuse,drawing})level.setBlock(at.north(),Blocks.STONE.defaultBlockState(),FLAGS);
        f.player=NativeTestPlayers.survival(h,"yard_hanger");var p=f.player;p.setNoGravity(true);
        p.teleportTo(f.outside,f.lower.getX()+.5,f.lower.getY(),f.lower.getZ()-2.5,180,0);p.setDeltaMovement(Vec3.ZERO);
        var sheet=ItemStack.EMPTY;Artifacts.give(p,Artifacts.Kind.DRAWING);for(var s:p.getInventory().items)if(Artifacts.mine(s,p,Artifacts.Kind.DRAWING))sheet=s.copy();p.getInventory().clearContent();
        use(p,drawing.north(),Direction.SOUTH,sheet);use(p,fuse.north(),Direction.SOUTH,EndingKeepsakes.own(p,EndingKeepsakes.Kind.FUSE));
        java.util.function.BiFunction<ServerLevel,BlockPos,List<ItemEntity>> fallen=(level,at)->level.getEntitiesOfClass(ItemEntity.class,new AABB(at).inflate(1.4,3,1.4));
        h.runAfterDelay(45,()->{
            for(var level:new ServerLevel[]{f.outside,f.inside})h.assertTrue(level.getBlockState(fuse).is(EndingKeepsakeRegistry.PLUG.get())&&level.getBlockState(drawing).is(HeDidItRegistry.DRAWING.get()),
                "both hang on the wall as seen from "+level.dimension().location()+": "+level.getBlockState(fuse)+", "+level.getBlockState(drawing));
            p.gameMode.destroyBlock(fuse);p.gameMode.destroyBlock(drawing);
        });
        h.runAfterDelay(60,()->{
            for(var level:new ServerLevel[]{f.outside,f.inside})h.assertTrue(level.getBlockState(fuse).isAir()&&level.getBlockState(drawing).isAir(),"taken down, both are gone from "+level.dimension().location());
            for(var at:new BlockPos[]{fuse,drawing})for(var e:fallen.apply(f.inside,at))wrong.add("a second "+e.getItem().getHoverName().getString()+" on the House's side");
            h.assertTrue(wrong.isEmpty(),"each is given back once: "+wrong);
            var back=fallen.apply(f.outside,fuse);
            h.assertTrue(back.size()==1&&EndingKeepsakes.mine(back.get(0).getItem(),p,EndingKeepsakes.Kind.FUSE),"the fuse itself is at the foot of the wall: "+back);
            h.assertTrue(p.getInventory().items.stream().filter(s->Artifacts.mine(s,p,Artifacts.Kind.DRAWING)).count()==1,"and the drawing is back in their pack");
            h.succeed();
        });
    }
}
