package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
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
import net.minecraft.world.entity.item.ItemEntity;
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
        final NativeTestChunks chunks=new NativeTestChunks();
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
            HouseTransitionEvents.clearAll();HouseMirrorSyncEvents.clearPending();HouseChunkKeeper.release(outside.getServer());
            chunks.close();outside.getServer().overworld().getDataStorage().set("the_oldest_house",old);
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
}
