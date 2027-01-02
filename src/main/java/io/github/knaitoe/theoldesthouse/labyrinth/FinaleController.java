package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.opening.CompanionOrders;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** The cell is the commitment point. Everything consequential is stored in world data. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class FinaleController {
    private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    public static final String GUIDE="HouseFinaleGuide";
    /** 0.4.660: how far into the chamber a reader comes before the line about the bars, within reach of them (the gate is at 59). */
    public static final int WARN_Z=52;
    private static final Map<UUID,Long> LAST_WORDS=new HashMap<>();
    private static final Map<UUID,Long> MISSING_CREATURES=new HashMap<>();
    private static final Map<MinecraftServer,MinotaurEntity> CAGED=new WeakHashMap<>();
    private static final Set<TamableAnimal> GUIDE_GOALS=Collections.newSetFromMap(new WeakHashMap<>());
    private FinaleController(){}
    public static @Nullable BlockPos companionTarget(ServerPlayer player,boolean exit) {
        BlockPos origin=HouseSavedData.get(player.server).houseOrigin();if(origin==null)return null;
        var phase=FinaleProgress.phase(player.server,player.getUUID());
        if(FinaleProgress.committed(phase)&&phase!=FinaleProgress.Phase.HOMEWARD)return player.blockPosition();
        if(player.getY()<FinaleArchitecture.ARENA+3)return exit?FinaleArchitecture.base(origin).offset(0,FinaleArchitecture.ARENA,31):FinaleArchitecture.cell(origin).north(4);
        List<BlockPos> route=FinaleArchitecture.staircaseRoute(origin);int nearest=0;double distance=Double.MAX_VALUE;
        for(int i=0;i<route.size();i++){double d=route.get(i).distToCenterSqr(player.position());if(d<distance){distance=d;nearest=i;}}
        int step=Math.max(0,Math.min(route.size()-1,nearest+(exit?-5:5)));
        return step==0&&exit?FinaleArchitecture.entry(origin):route.get(step);
    }
    public static @Nullable Vec3 cellCenter(MinecraftServer server){BlockPos origin=HouseSavedData.get(server).houseOrigin();return origin==null?null:Vec3.atBottomCenterOf(FinaleArchitecture.cell(origin).south(5));}
    public static boolean lockedOut(ServerPlayer player){return FinaleProgress.terminal(FinaleProgress.phase(player.server,player.getUUID()));}
    /** Only the explorer holding the shared claim may release its physical seal. */
    public static boolean releaseClaim(MinecraftServer server,UUID explorer){
        var world=FinaleProgress.world(server);if(!world.hasUUID("Owner")||!world.getUUID("Owner").equals(explorer))return false;
        world.remove("Owner");LabyrinthData.get(server).setState(FinaleProgress.STATE,world);
        var origin=HouseSavedData.get(server).houseOrigin();var level=server.getLevel(HouseDimensions.INTERIOR);
        if(origin!=null&&level!=null)FinaleArchitecture.seal(level,origin,false);return true;
    }
    /** Repair an obsolete saved claim; an offline committed attempt remains paused and owned. */
    public static void reconcileClaim(MinecraftServer server){
        var world=FinaleProgress.world(server);if(!world.hasUUID("Owner"))return;
        UUID id=world.getUUID("Owner");var phase=FinaleProgress.phase(server,id);
        if(!FinaleProgress.committed(phase)||phase==FinaleProgress.Phase.HOMEWARD||phase==FinaleProgress.Phase.IMPRISONED){
            releaseClaim(server,id);
            if(phase==FinaleProgress.Phase.HOMEWARD){world=FinaleProgress.world(server);world.putBoolean("CellReleased",true);LabyrinthData.get(server).setState(FinaleProgress.STATE,world);}
        }
    }
    public static boolean canOffer(LabyrinthData data,UUID player){
        CompoundTag world=data.state(FinaleProgress.STATE),record=world.getCompound(player.toString());
        return !world.getBoolean("Ended")&&!FinaleProgress.terminal(FinaleProgress.phase(record))
                &&(record.getBoolean("Discovered")||FinaleProgress.eligible(data,player));
    }
    public static void enter(ServerPlayer player,LabyrinthData.Door from){
        if(!player.isAlive()||LabyrinthDoors.isBusy(player)||FinaleProgress.committed(FinaleProgress.phase(player.server,player.getUUID()))||lockedOut(player)||!FinaleArchitecture.ready(player.server))return;
        LabyrinthData data=LabyrinthData.get(player.server);LabyrinthData.Door entry=data.door(FinaleArchitecture.ENTRY);
        ServerLevel target=player.server.getLevel(HouseDimensions.INTERIOR);if(entry==null||target==null)return;
        var turn=LabyrinthDoors.rotationFrom(from.facing,entry.facing);
        LabyrinthDoors.copyVestibule(player.serverLevel(),from,target,entry,turn,player,FinaleArchitecture.HALL_HALF_WIDTH);
        BlockPos manor=HouseSavedData.get(player.server).houseOrigin();
        if(manor==null)return;
        FinaleArchitecture.closeHall(target,manor);
        // Source-door offsets can place the reader off the narrow destination platform.
        Vec3 destination=Vec3.atBottomCenterOf(FinaleArchitecture.staircaseRoute(manor).getFirst());
        var back=new LabyrinthData.Waypoint(from.dimension,Vec3.atBottomCenterOf(from.lower),from.facing.toYRot(),true);
        java.util.function.Consumer<ServerPlayer> arrived=p->{
            LabyrinthData.get(p.server).pushReturn(p.getUUID(),back);
            CompoundTag record=FinaleProgress.player(p.server,p.getUUID());record.putString("Phase",FinaleProgress.Phase.STAIRCASE.name());
            p.resetFallDistance();
            if(p.gameMode.getGameModeForPlayer()!=net.minecraft.world.level.GameType.SPECTATOR)record.putBoolean("Discovered",true);
            record.putBoolean("Inside",false);FinaleProgress.save(p.server,p.getUUID(),record);
            LabyrinthDoors.setDoorOpen(target,entry.lower,true,p);NovelVignettes.staircaseArrival(p);
            ensureWitness(target,HouseSavedData.get(p.server).houseOrigin());
        };
        if(player.serverLevel()==target){HouseInternalTeleport.shift(player,destination,player.getYRot()+LabyrinthDoors.angle(turn));arrived.accept(player);}
        else HouseTransitionEvents.beginDoorTransition(player,HouseDimensions.INTERIOR,null,arrived,destination,player.getYRot()+LabyrinthDoors.angle(turn));
    }
    /** Must run before manor auto-entry, including a pending transition saved by another controller. */
    public static boolean enforceExclusion(ServerPlayer player){
        FinaleProgress.Phase phase = FinaleProgress.phase(player.server, player.getUUID());
        if (phase == FinaleProgress.Phase.IMPRISONED && !player.isDeadOrDying() && !player.serverLevel().dimension().equals(HouseDimensions.INTERIOR)) {
            BlockPos origin = HouseSavedData.get(player.server).houseOrigin(); ServerLevel interior = player.server.getLevel(HouseDimensions.INTERIOR);
            if (origin != null && interior != null) {
                HouseTransitionEvents.cancelPending(player, "the cell has one door");
                Vec3 at = FinaleArchitecture.cellSpot(origin); interior.getChunkAt(BlockPos.containing(at));
                player.teleportTo(interior, at.x, at.y, at.z, 180, 0); player.resetFallDistance(); return true;
            }
        }
        if (FinaleProgress.committed(phase) && phase != FinaleProgress.Phase.IMPRISONED && !player.isDeadOrDying() && !player.serverLevel().dimension().equals(HouseDimensions.INTERIOR)) {
            BlockPos origin = HouseSavedData.get(player.server).houseOrigin(); ServerLevel interior = player.server.getLevel(HouseDimensions.INTERIOR);
            if (origin != null && interior != null) {
                HouseTransitionEvents.cancelPending(player, "the opened cell cannot be left this way");
                BlockPos at = phase == FinaleProgress.Phase.ESCAPE ? FinaleArchitecture.bottomStart(origin) : FinaleArchitecture.base(origin).offset(0,FinaleArchitecture.ARENA,34);
                interior.getChunkAt(at); player.teleportTo(interior,at.getX()+.5,at.getY(),at.getZ()+.5,0,0); player.resetFallDistance(); return true;
            }
        }
        if(!lockedOut(player))return false;
        // 0.4.342: the Sphinx's dream comes only to a reader the House is closed to, on a site of its own in the outside dimension.
        if(SphinxDream.dreaming(player)||SphinxDream.inSite(player))return false;
        if(HouseTransitionEvents.isPending(player))HouseTransitionEvents.cancelPending(player,"the House no longer admits this player");
        BlockPos origin=HouseSavedData.get(player.server).housePosition().orElse(null);
        if(origin!=null&&(HouseDimensions.isHouseDimension(player.serverLevel().dimension())
                ||player.serverLevel().dimension().equals(Level.OVERWORLD)&&HouseLayout.isInsideDomesticVolume(player.getX()-origin.getX(),player.getY()-origin.getY(),player.getZ()-origin.getZ())))outside(player,origin);
        return true;
    }
    public static boolean tickPlayer(ServerPlayer player,BlockPos origin){
        if (LabyrinthData.get(player.server).returnDepth(player.getUUID()) >= 9) FinaleArchitecture.request(player.server);
        if(!player.serverLevel().dimension().equals(HouseDimensions.INTERIOR)||!FinaleArchitecture.contains(origin,player.blockPosition()))return false;
        if(!player.isAlive()||player.gameMode.getGameModeForPlayer()==net.minecraft.world.level.GameType.SPECTATOR)return true;
        CompoundTag record=FinaleProgress.player(player.server,player.getUUID());FinaleProgress.Phase phase=FinaleProgress.phase(record);
        if(phase==FinaleProgress.Phase.UNSEEN){record.putString("Phase",FinaleProgress.Phase.STAIRCASE.name());record.putBoolean("Discovered",true);}
        BlockPos b=FinaleArchitecture.base(origin);long now=player.serverLevel().getGameTime();
        if(phase==FinaleProgress.Phase.STAIRCASE||phase==FinaleProgress.Phase.UNSEEN){
            // 0.4.826: four rooms could stand in the well (RoomsInTheWell), and whoever came into one was held where the head of the stair
            // would be. With no stair there yet there is nothing to hold them to: they go back by the door they came by.
            if(!FinaleArchitecture.standing(player.server,origin)){returnFromStaircase(player);return true;}
            // 0.4.853: nobody climbs up again from the floor under the last walkways. Whoever has come to lie there alive, and has nothing to escape from, is back in the hall they came from.
            if(player.getY()<0&&player.onGround()){FinaleProgress.save(player.server,player.getUUID(),record);returnFromStaircase(player);return true;}
            if(gateGives(player,origin))return true;
            if(StaircaseFire.tick(player,origin,record)){FinaleProgress.save(player.server,player.getUUID(),record);return true;}
            StairCompany.down(player,origin,record);
        }
        if(phase==FinaleProgress.Phase.STAIRCASE||phase==FinaleProgress.Phase.UNSEEN)StaircaseMazes.tick(player,b,record);
        if(phase==FinaleProgress.Phase.STAIRCASE||phase==FinaleProgress.Phase.UNSEEN){
            double z=player.getZ()-b.getZ();
            if(player.getY()>FinaleArchitecture.TOP-2&&z<FinaleArchitecture.STAIR_RADIUS+1)record.putBoolean("Inside",true);
            if(player.getY()>FinaleArchitecture.TOP-2&&Math.abs(player.getX()-b.getX())<=3
                    &&z>FinaleArchitecture.STAIR_RADIUS+2.7&&record.getBoolean("Inside")){FinaleProgress.save(player.server,player.getUUID(),record);returnFromStaircase(player);return true;}
            if(player.tickCount%40==0){ensureWitness(player.serverLevel(),origin);if(player.getY()<FinaleArchitecture.ARENA+16)ensureCaged(player.serverLevel(),origin);}
            // 0.4.660: the foot of the stair is quiet. A hush, then the creature growls once from the cell (StairFoot); the one line
            // about the bars waits until the reader is near enough to use them (it was said on stepping off the stair).
            if(StairFoot.tick(player,origin,record,now))FinaleProgress.save(player.server,player.getUUID(),record);
            if(player.getY()<FinaleArchitecture.ARENA+4&&z>WARN_Z&&!record.getBoolean("Warned")){
                record.putBoolean("Warned",true);FinaleProgress.save(player.server,player.getUUID(),record);words(player,b.offset(0,FinaleArchitecture.ARENA+2,WARN_Z+3),"The bars will open. The stairs still lead back. The cell does not.");
            }
        }else if(phase==FinaleProgress.Phase.HOMEWARD){
            WitnessEnding.returnWeapon(player,record);StairCompany.home(player,origin);
            if(player.getY()>FinaleArchitecture.TOP-2&&player.getZ()>b.getZ()+15){WitnessEnding.finish(player,origin,record);return true;}
        }else if(phase==FinaleProgress.Phase.FIGHT||phase==FinaleProgress.Phase.COLLAPSE||phase==FinaleProgress.Phase.RELEASE){
            // Commands and outside teleports cannot turn the commitment into a free exit.
            if(phase!=FinaleProgress.Phase.COLLAPSE&&(player.getY()<FinaleArchitecture.ARENA-2||player.getZ()<b.getZ()+30||Math.abs(player.getX()-b.getX())>16))
                HouseInternalTeleport.shift(player,Vec3.atBottomCenterOf(b.offset(0,FinaleArchitecture.ARENA,34)),0);
            if(player.tickCount%20==0){
                if(phase==FinaleProgress.Phase.RELEASE)WitnessEnding.keepSceneLoaded(player,origin);
                ensureMinotaur(player,origin,record);
            }
            if(phase==FinaleProgress.Phase.COLLAPSE){FinaleCollapse.tickRetreat(player,origin,record);FinaleProgress.save(player.server,player.getUUID(),record);}
        }else if(phase==FinaleProgress.Phase.IMPRISONED){
            // The cell keeps them. Its one door, in the back wall, is the only way on.
            if(!FinaleArchitecture.inCell(origin,player.position())){Vec3 at=FinaleArchitecture.cellSpot(origin);HouseInternalTeleport.shift(player,at,180);}
            if(player.tickCount%40==0)FinaleArchitecture.placeCellDoor(player.serverLevel(),origin);
        }else if(phase==FinaleProgress.Phase.ESCAPE){
            if(player.getY()<0){player.hurt(player.damageSources().genericKill(),Float.MAX_VALUE);return true;}
            FinaleCollapse.tickEscape(player,origin,record);
            boolean lit=now<record.getLong("LightUntil");
            if(lit)player.removeEffect(MobEffects.DARKNESS);else if(player.tickCount%20==0)player.addEffect(new MobEffectInstance(MobEffects.DARKNESS,60,0,false,false));
            if(record.getBoolean("Descended")){createGuide(player,origin,record);tickGuide(player,origin,record);}
            FinaleProgress.save(player.server,player.getUUID(),record);
        }
        if(player.tickCount%20==0)FinaleProgress.save(player.server,player.getUUID(),record);
        return true;
    }
    public static @Nullable MinotaurEntity ensureCaged(ServerLevel level,BlockPos origin){
        var world=FinaleProgress.world(level.getServer());if(world.hasUUID("Owner")||world.getBoolean("MinotaurWounded")||world.getBoolean("CellReleased")||imprisoned(level.getServer()))return null;
        BlockPos cell=FinaleArchitecture.cell(origin);level.getChunkAt(cell);
        if(world.hasUUID("CagedCreature")){
            var live=level.getEntity(world.getUUID("CagedCreature"));if(live instanceof MinotaurEntity m&&m.motion()!=MinotaurEntity.LOOSE){CAGED.put(level.getServer(),m);return m;}
            // 0.4.243: a prisoner that has since got out is not the cell's prisoner any more.
            if(live instanceof MinotaurEntity){world.remove("CagedCreature");LabyrinthData.get(level.getServer()).setState(FinaleProgress.STATE,world);}
            else{
                var queued=CAGED.get(level.getServer());if(queued!=null&&!queued.isRemoved()&&queued.getUUID().equals(world.getUUID("CagedCreature")))return queued;
                // Wait for native entity loading before replacing any saved prisoner.
                long first=MISSING_CREATURES.computeIfAbsent(world.getUUID("CagedCreature"),id->level.getGameTime());if(level.getGameTime()-first<100)return null;
            }
        }
        var old=level.getEntitiesOfClass(MinotaurEntity.class,new AABB(cell).inflate(12),m->m.motion()==MinotaurEntity.CAGED);
        var boy=old.isEmpty()?FinaleRegistry.MINOTAUR.get().create(level):old.getFirst();if(boy==null)return null;
        if(old.isEmpty()){boy.caged();boy.moveTo(cell.getX()+.5,cell.getY(),cell.getZ()+4.5,180,0);level.addFreshEntity(boy);}
        world.putUUID("CagedCreature",boy.getUUID());LabyrinthData.get(level.getServer()).setState(FinaleProgress.STATE,world);CAGED.put(level.getServer(),boy);return boy;
    }
    /** 0.4.853: whether nobody is in the last rooms whose fight or escape it is. It rests for as long as they are out of the game. */
    private static boolean rests(MinecraftServer server,BlockPos origin){
        var world=FinaleProgress.world(server);var owner=world.hasUUID("Owner")?server.getPlayerList().getPlayer(world.getUUID("Owner")):null;
        return owner==null||!owner.serverLevel().dimension().equals(HouseDimensions.INTERIOR)||!FinaleArchitecture.contains(origin,owner.blockPosition());
    }
    /**
     * 0.4.853: the gate shuts in whoever is in the chamber when somebody opens the cell. While that one is out of the game nobody else can end
     * what they began, and from inside the gate gives to whoever leans on it.
     */
    private static boolean gateGives(ServerPlayer player,BlockPos origin){
        var b=FinaleArchitecture.base(origin);double x=player.getX()-b.getX()-.5,y=player.getY()-FinaleArchitecture.ARENA,z=player.getZ()-b.getZ();
        if(z<29.9||z>30.4||Math.abs(x)>FinaleArchitecture.GATE_HALF+.5||y<-.1||y>1.3||player.getLookAngle().z>-.5)return false;
        if(!rests(player.server,origin)||player.serverLevel().getBlockState(b.offset(0,FinaleArchitecture.ARENA,29)).isAir())return false;
        HouseInternalTeleport.shift(player,new Vec3(player.getX(),FinaleArchitecture.ARENA,b.getZ()+28.3),player.getYRot());
        player.displayClientMessage(Component.literal("The gate gives where you lean on it, and is whole again behind you."),true);return true;
    }
    private static void returnFromStaircase(ServerPlayer player){
        if(LabyrinthDoors.isBusy(player))return;
        LabyrinthData data=LabyrinthData.get(player.server);var back=data.peekReturn(player.getUUID());
        java.util.function.Consumer<ServerPlayer> returned=p->{
            // Arrival means the explorer has left the shaft: lift its darkness even if another
            // crossing replaced the waypoint meanwhile, and spend only the route actually used.
            if(back!=null)LabyrinthData.get(p.server).consumeReturn(p.getUUID(),back);
            io.github.knaitoe.theoldesthouse.network.HousePackets.send(p,new io.github.knaitoe.theoldesthouse.network.StaircaseLightPayload(false,0,32));
            FinaleProgress.phase(p.server,p.getUUID(),FinaleProgress.Phase.UNSEEN);
        };
        if(back==null){BlockPos origin=HouseSavedData.get(player.server).houseOrigin();if(origin!=null){HouseInternalTeleport.shift(player,HideAndClap.manorRespawn(origin),180);returned.accept(player);}}
        else {ServerLevel level=player.server.getLevel(back.dimension());if(level!=null){Vec3 to=back.door()?back.pos().add(Direction.fromYRot(back.yaw()).getStepX()*1.2,0,Direction.fromYRot(back.yaw()).getStepZ()*1.2):back.pos();
            if(level==player.serverLevel()){HouseInternalTeleport.shift(player,to,back.yaw());returned.accept(player);}else HouseTransitionEvents.beginDoorTransition(player,back.dimension(),null,returned,to,back.yaw());}}
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void interact(PlayerInteractEvent.RightClickBlock event){
        if(!(event.getEntity() instanceof ServerPlayer player)||event.getHand()!=InteractionHand.MAIN_HAND)return;
        BlockPos origin=HouseSavedData.get(player.server).housePosition().orElse(null);if(origin==null)return;
        if(lockedOut(player)&&player.serverLevel().dimension().equals(Level.OVERWORLD)&&event.getPos().distSqr(origin.offset(HouseLayout.AXIS_X,1,HouseLayout.FRONT_DOOR_Z))<12){
            event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
            if(FinaleProgress.phase(player.server,player.getUUID())!=FinaleProgress.Phase.WITNESSED)
                player.serverLevel().playSound(null,event.getPos(),SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR,SoundSource.BLOCKS,.35F,.75F);
            words(player,event.getPos().above(),FinaleProgress.phase(player.server,player.getUUID())==FinaleProgress.Phase.WITNESSED?"The door stays quiet.":"Someone knocks back.");return;
        }
        if(!player.serverLevel().dimension().equals(HouseDimensions.INTERIOR)||!FinaleArchitecture.contains(origin,player.blockPosition()))return;
        var phase=FinaleProgress.phase(player.server,player.getUUID());
        if(phase==FinaleProgress.Phase.ESCAPE&&player.getMainHandItem().getItem() instanceof net.minecraft.world.item.FlintAndSteelItem&&!fuel(player).isEmpty()){
            event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);burn(player);return;
        }
        if(phase==FinaleProgress.Phase.ESCAPE&&event.getPos().distManhattan(FinaleArchitecture.exit(origin))<=1&&player.distanceToSqr(event.getPos().getCenter())<20){
            event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);var record=FinaleProgress.player(player.server,player.getUUID());boolean open=FinaleCollapse.pull(player,origin,record);FinaleProgress.save(player.server,player.getUUID(),record);if(open)finish(player,record.getBoolean("Guided"));return;
        }
        // 0.4.853: the wall that one reader's fight has broken stays broken, and others come down through it. Under their hands the last door swung open like any other, before whoever was
        // still on the way to it. It holds while somebody escapes; once nobody does it ends nothing for them, and lets them out.
        if(!FinaleProgress.terminal(phase)&&event.getPos().distManhattan(FinaleArchitecture.exit(origin))<=1&&player.distanceToSqr(event.getPos().getCenter())<20){
            event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
            // Whoever is on the way home from their own release has the stairs still to climb.
            if(phase==FinaleProgress.Phase.HOMEWARD)HouseInternalTeleport.shift(player,Vec3.atBottomCenterOf(FinaleArchitecture.base(origin).offset(0,FinaleArchitecture.ARENA,34)),180);
            else if(FinaleProgress.committed(phase)||!rests(player.server,origin)){
                player.serverLevel().playSound(null,event.getPos(),SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR,SoundSource.BLOCKS,.35F,.75F);player.displayClientMessage(Component.literal("The frame shifts. The latch holds."),true);
            }else{player.serverLevel().playSound(null,event.getPos(),SoundEvents.WOODEN_DOOR_OPEN,SoundSource.BLOCKS,.7F,.8F);returnFromStaircase(player);}
            return;
        }
        BlockPos door=FinaleArchitecture.cellDoor(origin);
        if(event.getPos().equals(door)||event.getPos().equals(door.above())){
            event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
            if(phase==FinaleProgress.Phase.IMPRISONED&&player.distanceToSqr(event.getPos().getCenter())<20)walkOut(player,origin);
            return;
        }
        BlockPos cell=FinaleArchitecture.cell(origin);
        if(event.getPos().getZ()==cell.getZ()&&Math.abs(event.getPos().getX()-cell.getX())<=1&&Math.abs(event.getPos().getY()-cell.getY())<=3){
            event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
            if(player.isShiftKeyDown()&&WitnessAccount.ready(LabyrinthData.get(player.server),player.getUUID()))WitnessEnding.begin(player);
            else start(player);
        }
    }
    @SubscribeEvent public static void burnAir(PlayerInteractEvent.RightClickItem event){
        if(event.getEntity() instanceof ServerPlayer player&&event.getHand()==InteractionHand.MAIN_HAND
                &&FinaleProgress.phase(player.server,player.getUUID())==FinaleProgress.Phase.ESCAPE&&event.getItemStack().getItem() instanceof net.minecraft.world.item.FlintAndSteelItem){
            if(fuel(player).isEmpty()){if(BodyLoss.oneArmed(player))player.displayClientMessage(Component.literal("With one hand, keep loose paper in your pack to burn."),true);return;}
            event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);burn(player);
        }
    }
    private static boolean burnable(ItemStack stack){return stack.is(Items.PAPER)||stack.has(DataComponents.WRITTEN_BOOK_CONTENT)||VignetteYields.of(stack)!=null;}
    /** What burns: the off hand's paper, or, for a reader who gave that arm at the cabin, loose paper from the pack (never a book or a keepsake). */
    private static ItemStack fuel(ServerPlayer player){
        if(!BodyLoss.oneArmed(player))return burnable(player.getOffhandItem())?player.getOffhandItem():ItemStack.EMPTY;
        for(var stack:player.getInventory().items)if(stack.is(Items.PAPER))return stack;
        return ItemStack.EMPTY;
    }
    /** Where a sheet burns: at the reader's head. 0.4.854: and right beside it where somebody has left a mark on the wall there. Nothing had burned then, and nothing was said. */
    private static @Nullable BlockPos flame(ServerPlayer player){
        var level=player.serverLevel();var head=player.blockPosition().above();var is=level.getBlockState(head);
        if(is.isAir()||!NavigationAids.isLeft(is))return is.isAir()?head:null;
        for(var side:List.of(Direction.UP,Direction.NORTH,Direction.SOUTH,Direction.WEST,Direction.EAST,Direction.DOWN))if(level.getBlockState(head.relative(side)).isAir())return head.relative(side);
        return null;
    }
    private static void burn(ServerPlayer player){
        CompoundTag record=FinaleProgress.player(player.server,player.getUUID());long now=player.serverLevel().getGameTime();if(now<record.getLong("LightUntil"))return;
        var pos=flame(player);if(pos==null)return;
        var fuel=fuel(player);if(fuel.isEmpty())return;fuel.shrink(1);player.getMainHandItem().hurtAndBreak(1,player,EquipmentSlot.MAINHAND);
        player.serverLevel().setBlock(pos,Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,12),FLAGS);
        record.putLong("Light",pos.asLong());record.putLong("LightUntil",now+120);FinaleProgress.save(player.server,player.getUUID(),record);
        player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,player.getX(),player.getY()+1,player.getZ(),14,.1,.2,.1,.01);
        player.serverLevel().playSound(null,pos,SoundEvents.FIRECHARGE_USE,SoundSource.PLAYERS,.6F,.8F);player.removeEffect(MobEffects.DARKNESS);
    }
    public static boolean start(ServerPlayer player){
        BlockPos origin=HouseSavedData.get(player.server).houseOrigin();if(origin==null||!FinaleArchitecture.ready(player.server)||lockedOut(player)||!player.isAlive()||player.gameMode.getGameModeForPlayer()==net.minecraft.world.level.GameType.SPECTATOR)return false;
        CompoundTag world=FinaleProgress.world(player.server);if(world.hasUUID("Owner")&&!world.getUUID("Owner").equals(player.getUUID())||imprisoned(player.server)){words(player,FinaleArchitecture.cell(origin),"There is already someone on the other side.");return false;}
        if(looseInArena(player.serverLevel(),origin)){words(player,FinaleArchitecture.cell(origin),"Something heavy is still moving out there in the dark.");return false;}
        if(FinaleProgress.committed(FinaleProgress.phase(player.server,player.getUUID())))return false;
        // 0.4.704: what the reader left on the hall stand comes to their hand here, and is the one that wounds (HouseKeeping.handOver).
        io.github.knaitoe.theoldesthouse.house.HouseKeeping.handOver(player);
        UUID weapon=armed(player);
        world.putUUID("Owner",player.getUUID());LabyrinthData.get(player.server).setState(FinaleProgress.STATE,world);
        CompoundTag record=FinaleProgress.player(player.server,player.getUUID());record.putString("Phase",(world.getBoolean("MinotaurWounded")?FinaleProgress.Phase.COLLAPSE:FinaleProgress.Phase.FIGHT).name());record.putUUID("Weapon",weapon);
        if(world.hasUUID("WoundedCreature"))record.putUUID("Creature",world.getUUID("WoundedCreature"));
        else if(world.hasUUID("CagedCreature"))record.putUUID("Creature",world.getUUID("CagedCreature"));
        if(world.getBoolean("MinotaurWounded"))FinaleCollapse.wounded(player,origin,record);
        FinaleArchitecture.seal(player.serverLevel(),origin,true);FinaleArchitecture.openCell(player.serverLevel(),origin);
        ensureMinotaur(player,origin,record);FinaleProgress.save(player.server,player.getUUID(),record);
        LabyrinthData.get(player.server).clearReturns(player.getUUID());return true;
    }
    /** The weapon a fight answers to: the one asked of the reader ({@link WeaponHistory#asked}), or, if they have none, a stone sword, which they are given. */
    private static UUID armed(ServerPlayer player){
        UUID weapon=WeaponHistory.asked(player,List.of());if(weapon!=null)return weapon;
        ItemStack fallback=new ItemStack(Items.STONE_SWORD);WeaponHistory.record(player,fallback,1);weapon=WeaponHistory.identity(fallback);
        if(!player.getInventory().add(fallback))player.drop(fallback,false);
        return weapon;
    }
    /** 0.4.826: the weapon a fight answers to is worn out, burned or lost in the middle of it. The fight goes on with another. */
    static void weaponGone(MinecraftServer server,UUID weapon){
        for(ServerPlayer player:List.copyOf(server.getPlayerList().getPlayers())){
            CompoundTag record=FinaleProgress.player(server,player.getUUID());
            if(FinaleProgress.phase(record)!=FinaleProgress.Phase.FIGHT||!record.hasUUID("Weapon")||!weapon.equals(record.getUUID("Weapon")))continue;
            record.putUUID("Weapon",armed(player));FinaleProgress.save(server,player.getUUID(),record);
        }
    }
    private static void ensureMinotaur(ServerPlayer player,BlockPos origin,CompoundTag record){
        ServerLevel level=player.serverLevel();BlockPos cell=FinaleArchitecture.cell(origin);level.getChunkAt(cell);
        // Entity lookup is only meaningful after the cell chunk is loaded.
        if(record.hasUUID("Creature")&&level.getEntity(record.getUUID("Creature")) instanceof MinotaurEntity creature){
            // 0.4.243: one loose on the stairs belongs to the one it killed and is nobody's prisoner; a new one is found instead.
            if(creature.motion()!=MinotaurEntity.LOOSE){
                // A release frees whatever is in the cell, the child or one an earlier reader wounded, and never a second.
                if(FinaleProgress.phase(record)==FinaleProgress.Phase.RELEASE&&creature.motion()!=MinotaurEntity.RELEASED){creature.owner(player.getUUID());creature.released();}
                else if(creature.motion()==MinotaurEntity.CAGED)creature.owner(player.getUUID());
                MISSING_CREATURES.remove(player.getUUID());return;
            }
            record.remove("Creature");
        }
        if(record.hasUUID("Creature")){
            long first=MISSING_CREATURES.computeIfAbsent(player.getUUID(),ignored->level.getGameTime());
            if(level.getGameTime()-first<40)return;
        }
        var existing=level.getEntitiesOfClass(MinotaurEntity.class,new AABB(FinaleArchitecture.base(origin)).inflate(100),e->player.getUUID().equals(e.owner()));
        if(!existing.isEmpty()){record.putUUID("Creature",existing.get(0).getUUID());MISSING_CREATURES.remove(player.getUUID());return;}
        MinotaurEntity creature=FinaleRegistry.MINOTAUR.get().create(level);if(creature==null)return;
        creature.moveTo(cell.getX()+.5,cell.getY(),cell.getZ()+5,180,0);creature.owner(player.getUUID());
        if(FinaleProgress.phase(record)==FinaleProgress.Phase.RELEASE){creature.caged();creature.released();}
        if(FinaleProgress.phase(record)==FinaleProgress.Phase.COLLAPSE)creature.wounded();level.addFreshEntity(creature);record.putUUID("Creature",creature.getUUID());
    }
    public static void wound(ServerPlayer player,MinotaurEntity creature){
        CompoundTag record=FinaleProgress.player(player.server,player.getUUID());record.putString("Phase",FinaleProgress.Phase.COLLAPSE.name());
        BlockPos origin=HouseSavedData.get(player.server).houseOrigin();if(origin!=null)FinaleCollapse.wounded(player,origin,record);FinaleProgress.save(player.server,player.getUUID(),record);
        creature.wounded();words(player,creature.blockPosition().above(),"It crawls back to the cell. The walls begin to move.");
        player.serverLevel().playSound(null,player.blockPosition(),SoundEvents.GENERIC_EXPLODE.value(),SoundSource.BLOCKS,.55F,.45F);
    }
    public static void beginEscape(ServerPlayer player){
        BlockPos origin=HouseSavedData.get(player.server).houseOrigin();if(origin==null)return;
        CompoundTag record=FinaleProgress.player(player.server,player.getUUID());if(FinaleProgress.phase(record)!=FinaleProgress.Phase.COLLAPSE)return;
        record.putString("Phase",FinaleProgress.Phase.ESCAPE.name());record.putInt("GuideStep",0);
        // The opened side wall leads to a real shaft and a water landing. No transfer replaces the fall.
        words(player,player.blockPosition().above(2),"The west wall is open. Water is falling into the dark.");
        player.serverLevel().playSound(null,player.blockPosition(),SoundEvents.STONE_BREAK,SoundSource.BLOCKS,1,.5F);
        FinaleProgress.save(player.server,player.getUUID(),record);
    }
    private static void createGuide(ServerPlayer player,BlockPos origin,CompoundTag record){
        MotherCollection collection=MotherCollection.get(player.server);
        if(record.getBoolean("RescueAttempted")||!collection.canGuide(player.getUUID()))return;
        record.putBoolean("RescueAttempted",true);
        for(var entry:collection.all())if(entry.pet&&!entry.sealed&&player.getUUID().equals(entry.owner)){
            Entity entity=MotherOfStrays.restorePetEntity(player.serverLevel(),entry);
            if(!(entity instanceof TamableAnimal pet))continue;
            pet.removeTag(MotherOfStrays.PET);pet.setOwnerUUID(null);pet.setTame(true,false);pet.setOrderedToSit(false);pet.setInSittingPose(false);
            pet.setNoAi(false);pet.setInvulnerable(false);pet.setHealth(pet.getMaxHealth());pet.setPersistenceRequired();pet.getPersistentData().putBoolean(GUIDE,true);
            pet.moveTo(Vec3.atBottomCenterOf(FinaleArchitecture.bottomStart(origin).south(2)));installGuideGoal(pet);player.serverLevel().addFreshEntity(pet);
            record.putUUID("Guide",pet.getUUID());record.putUUID("GuideEntry",entry.id);record.putBoolean("Guided",true);
            words(player,pet.blockPosition().above(),"You know that collar.");return;
        }
    }
    private static void tickGuide(ServerPlayer player,BlockPos origin,CompoundTag record){
        if(!record.hasUUID("Guide"))return;
        List<BlockPos> path=FinaleArchitecture.escapeRoute(origin);int step=Math.min(path.size()-1,record.getInt("GuideStep"));
        player.serverLevel().getChunkAt(path.get(step));
        Entity entity=player.serverLevel().getEntity(record.getUUID("Guide"));if(!(entity instanceof TamableAnimal pet))return;
        if(!pet.isAlive()){record.putBoolean("Guided",false);return;}installGuideGoal(pet);
        if(pet.position().distanceToSqr(Vec3.atBottomCenterOf(path.get(step)))<2&&step<path.size()-1){step++;record.putInt("GuideStep",step);}
        if(pet.distanceToSqr(player)>100){pet.getNavigation().stop();pet.getLookControl().setLookAt(player);return;}
        BlockPos next=path.get(step);if(player.tickCount%5==0)pet.getNavigation().moveTo(next.getX()+.5,next.getY(),next.getZ()+.5,.8);
    }
    public static void ensureWitness(ServerLevel level,@Nullable BlockPos origin){
        if(origin==null)return;BlockPos at=FinaleArchitecture.base(origin).offset(-12,FinaleArchitecture.ARENA,43);
        // 0.4.826: the one saved here comes in a little after the ground does. Made again before that, there were two, and then three.
        var place=new AABB(at).inflate(5);if(!RoomActors.ready(level,place))return;
        var here=level.getEntitiesOfClass(FinaleWitness.class,place);for(int i=1;i<here.size();i++)here.get(i).discard();if(!here.isEmpty())return;
        FinaleWitness witness=FinaleRegistry.WITNESS.get().create(level);if(witness!=null){witness.moveTo(Vec3.atBottomCenterOf(at));level.addFreshEntity(witness);}
    }
    /** 0.4.704: the witness, of the thing on the hall stand (new). */
    public static final String KEPT_WORDS="The %s you left on the hall stand will be in your hand when the cell opens.";
    public static void inspectWeapon(ServerPlayer player,FinaleWitness witness){
        LabyrinthData data=LabyrinthData.get(player.server);
        if(player.isShiftKeyDown()&&WitnessAccount.count(data,player.getUUID())>0){
            WitnessAccount.updateBook(player,true);words(player,witness.blockPosition().above(2),WitnessAccount.ready(data,player.getUUID())
                    ?"The play has another passage. Read it before you decide what to carry through that door."
                    :"You have written part of it. Other rooms have endings you have not heard yet.");return;
        }
        // 0.4.704: a reader with something on the hall stand is told it will be in their hand.
        if(!io.github.knaitoe.theoldesthouse.house.HouseKeeping.of(player).kept.isEmpty()){words(player,witness.blockPosition().above(2),String.format(Locale.ROOT,KEPT_WORDS,io.github.knaitoe.theoldesthouse.house.HouseKeeping.name(io.github.knaitoe.theoldesthouse.house.HouseKeeping.of(player).kept)));return;}
        UUID original=WeaponHistory.favorite(player);
        if(original==null){words(player,witness.blockPosition().above(2),"Bring the weapon your hand remembers. The shield alone will not finish it.");return;}
        ItemStack sample=WeaponHistory.sample(player,original);String name=sample.getHoverName().getString();
        boolean kept=WeaponHistory.shelved(player,original);
        String answer=WeaponHistory.wounds(player.getMainHandItem(),original)?"That is the one. Face its rush with the shield. Strike when it stops.":kept?"Your "+name+" is on her shelf. Recover it before opening that cell.":"The "+name+" you used most. Bring the original. The House can copy an edge, not its history.";
        words(player,witness.blockPosition().above(2),answer);
    }
    public static void words(ServerPlayer player,BlockPos pos,String text){
        long now=player.serverLevel().getGameTime();if(now-LAST_WORDS.getOrDefault(player.getUUID(),-100L)<30)return;LAST_WORDS.put(player.getUUID(),now);
        Display.TextDisplay display=EntityType.TEXT_DISPLAY.create(player.serverLevel());if(display==null)return;
        CompoundTag tag=new CompoundTag();display.saveWithoutId(tag);tag.putString("text",Component.Serializer.toJson(Component.literal(text),player.registryAccess()));
        tag.putString("billboard","center");tag.putInt("line_width",240);tag.putInt("background",0x44000000);tag.putBoolean("see_through",false);
        display.load(tag);display.moveTo(pos.getX()+.5,pos.getY()+.4,pos.getZ()+.5);display.getPersistentData().putLong("FinaleWordsUntil",now+140);display.addTag("HouseFinaleWords");player.serverLevel().addFreshEntity(display);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void death(LivingDeathEvent event){
        if(!(event.getEntity() instanceof ServerPlayer player)||!FinaleProgress.committed(FinaleProgress.phase(player.server,player.getUUID())))return;
        CompoundTag record=FinaleProgress.player(player.server,player.getUUID());var was=FinaleProgress.phase(record);
        // Killed in the fight (0.4.84), they wake in the cell it came from; dying again in the cell wakes them there again.
        boolean kept=was==FinaleProgress.Phase.FIGHT||was==FinaleProgress.Phase.IMPRISONED;
        record.putString("Phase",(kept?FinaleProgress.Phase.IMPRISONED:FinaleProgress.Phase.LOCKED_OUT).name());record.putBoolean("NeedsRespawn",true);
        if(kept)imprison(player.server,player.getUUID(),true);
        WitnessEnding.keepWeaponOnDeath(player,record);
        // 0.4.826: all they carry is the Mother's now, but no journal ever is (journal.PostMortem).
        io.github.knaitoe.theoldesthouse.journal.PostMortem.fellAtTheEnd(player);
        for(int i=0;i<player.getInventory().getContainerSize();i++)keep(player,player.getInventory().removeItemNoUpdate(i));
        keep(player,player.containerMenu.getCarried());player.containerMenu.setCarried(ItemStack.EMPTY);
        java.util.List<TamableAnimal> keptPets=new java.util.ArrayList<>();
        for(Entity entity:player.serverLevel().getAllEntities())if(entity instanceof TamableAnimal pet&&pet.isAlive()&&player.getUUID().equals(CompanionOrders.owner(pet)))keptPets.add(pet);
        for(var pet:keptPets){
            CompoundTag contents=new CompoundTag();pet.saveWithoutId(contents);
            contents.putString("id",net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(pet.getType()).toString());
            var entry=MotherCollection.get(player.server).keepPet(pet.getUUID(),contents,player.getUUID(),pet.getName().getString());
            if(entry!=null){entry.sealed=true;MotherCollection.get(player.server).setDirty();}pet.discard();
        }
        // 0.4.243: the companion the Mother lent for the escape is still hers until the exit. One who falls on the way does
        // not leave it standing in the dark at the bottom while it also waits on her shelf: it goes back there, and stays.
        if(record.hasUUID("Guide")&&player.serverLevel().getEntity(record.getUUID("Guide")) instanceof TamableAnimal guide&&guide.getPersistentData().getBoolean(GUIDE)){
            guide.discard();record.remove("Guide");record.putBoolean("Guided",false);
            var lent=record.hasUUID("GuideEntry")?MotherCollection.get(player.server).entry(record.getUUID("GuideEntry")):null;
            if(lent!=null){lent.sealed=true;MotherCollection.get(player.server).setDirty();}
        }
        FinaleProgress.save(player.server,player.getUUID(),record);LabyrinthData.get(player.server).clearReturns(player.getUUID());
        // 0.4.826: a death on the way up shuts the House to them at once, and that is an ending as much as the cell's door is.
        if(!kept)io.github.knaitoe.theoldesthouse.journal.Quotes.ending(player.server,player.getUUID());
        if(was!=FinaleProgress.Phase.IMPRISONED&&record.hasUUID("Creature")&&player.serverLevel().getEntity(record.getUUID("Creature")) instanceof MinotaurEntity creature&&creature.motion()!=MinotaurEntity.WOUNDED){
            // The one that killed them is out: it waits to see them wake behind the bars, then goes into the dark of the stairs.
            // A prisoner not yet risen changes only where no other living reader can see it.
            if(was==FinaleProgress.Phase.FIGHT&&(creature.motion()!=MinotaurEntity.CAGED||!creature.observedBesides(player))){creature.loose(player.getUUID(),player.serverLevel().getGameTime());MinotaurLoose.register(player.server,creature.getUUID());
                var world=FinaleProgress.world(player.server);if(world.hasUUID("CagedCreature")&&world.getUUID("CagedCreature").equals(creature.getUUID())){world.remove("CagedCreature");LabyrinthData.get(player.server).setState(FinaleProgress.STATE,world);}
                CAGED.remove(player.server);}
            else creature.discard();
        }
        releaseClaim(player.server,player.getUUID());
        BlockPos origin=HouseSavedData.get(player.server).houseOrigin();var interior=player.server.getLevel(HouseDimensions.INTERIOR);if(origin!=null&&interior!=null){
            if(!FinaleProgress.world(player.server).hasUUID("Owner")){FinaleArchitecture.seal(interior,origin,false);FinaleArchitecture.closeCell(interior,origin);}
        }
    }
    private static void keep(ServerPlayer player,ItemStack stack){if(!stack.isEmpty())MotherCollection.get(player.server).keepFinaleItem(stack,player.registryAccess(),player.getUUID(),player.serverLevel().getGameTime());}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void drops(LivingDropsEvent event){
        if(event.getEntity() instanceof ServerPlayer player&&FinaleProgress.player(player.server,player.getUUID()).getBoolean("NeedsRespawn")){
            for(ItemEntity item:event.getDrops())keep(player,item.getItem());event.getDrops().clear();
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void respawnPosition(PlayerRespawnPositionEvent event){
        if(event.getEntity() instanceof ServerPlayer player&&!event.isFromEndFight()&&FinaleProgress.player(player.server,player.getUUID()).getBoolean("NeedsRespawn")){
            if(FinaleProgress.phase(player.server,player.getUUID())==FinaleProgress.Phase.IMPRISONED){
                BlockPos manor=HouseSavedData.get(player.server).houseOrigin();ServerLevel interior=player.server.getLevel(HouseDimensions.INTERIOR);
                if(manor!=null&&interior!=null){Vec3 at=FinaleArchitecture.cellSpot(manor);interior.getChunkAt(BlockPos.containing(at));FinaleArchitecture.closeCell(interior,manor);FinaleArchitecture.placeCellDoor(interior,manor);
                    event.setDimensionTransition(new DimensionTransition(interior,at,Vec3.ZERO,180,0,DimensionTransition.DO_NOTHING));return;}
            }
            BlockPos origin=HouseSavedData.get(player.server).housePosition().orElse(null);if(origin==null)return;
            Vec3 at=HouseProxyEntityEvacuation.frontDoorExit(player.server.overworld(),origin);if(at==null)return;player.server.overworld().getChunkAt(BlockPos.containing(at));
            event.setDimensionTransition(new DimensionTransition(player.server.overworld(),at,Vec3.ZERO,180,0,DimensionTransition.DO_NOTHING));
        }
    }
    @SubscribeEvent public static void respawned(PlayerEvent.PlayerRespawnEvent event){
        if(event.getEntity() instanceof ServerPlayer player){CompoundTag record=FinaleProgress.player(player.server,player.getUUID());if(record.getBoolean("NeedsRespawn")){
            player.getInventory().clearContent();record.remove("NeedsRespawn");FinaleProgress.save(player.server,player.getUUID(),record);
            io.github.knaitoe.theoldesthouse.journal.Journals.get(player.server).returnLost(player);
            if(FinaleProgress.phase(record)==FinaleProgress.Phase.IMPRISONED){BlockPos origin=HouseSavedData.get(player.server).houseOrigin();
                if(origin!=null)words(player,FinaleArchitecture.cell(origin).south(2).above(2),"You are on the other side of the bars now.");}}}
    }
    @SubscribeEvent public static void projectile(EntityJoinLevelEvent event){
        if(!event.getLevel().isClientSide&&event.getEntity() instanceof TamableAnimal pet&&pet.getPersistentData().getBoolean(GUIDE))installGuideGoal(pet);
        // A weapon is stamped for its projectiles only where the House watches: never in a neighbour's world (docs/NEIGHBOURS.md R3).
        if(event.getLevel().isClientSide||!(event.getEntity() instanceof Projectile projectile)||!(projectile.getOwner() instanceof ServerPlayer player)||!WeaponHistory.watched(player))return;
        ItemStack used=player.getUseItem();if(!WeaponHistory.weapon(used))used=WeaponHistory.weapon(player.getMainHandItem())?player.getMainHandItem():player.getOffhandItem();
        UUID original=WeaponHistory.stamp(used);if(original!=null)projectile.getPersistentData().putUUID(WeaponHistory.ORIGINAL,original);
    }
    private static void outside(ServerPlayer player,BlockPos origin){
        Vec3 at=HouseProxyEntityEvacuation.frontDoorExit(player.server.overworld(),origin);if(at!=null)outside(player,at);
    }
    private static void outside(ServerPlayer player,Vec3 at){
        var companions=CompanionOrders.followingAll(player);
        player.server.overworld().getChunkAt(BlockPos.containing(at));player.stopRiding();player.teleportTo(player.server.overworld(),at.x,at.y,at.z,180,0);player.resetFallDistance();
        for(var pet:companions)CompanionOrders.followAcross(pet,player);
    }
    public static void finish(ServerPlayer player,boolean guided){
        BlockPos origin=HouseSavedData.get(player.server).houseOrigin();if(origin==null)return;
        // Player edits can obstruct the exterior. Keep the ending retryable until every resident can land safely.
        Vec3 landing=HouseProxyEntityEvacuation.frontDoorExit(player.server.overworld(),origin);if(landing==null)return;
        CompoundTag record=FinaleProgress.player(player.server,player.getUUID());
        if(record.hasUUID("Guide")&&player.serverLevel().getEntity(record.getUUID("Guide")) instanceof TamableAnimal pet){
            pet.getPersistentData().remove(GUIDE);pet.setOwnerUUID(player.getUUID());pet.setTame(true,false);pet.setInvulnerable(false);
            if(record.hasUUID("GuideEntry"))MotherCollection.get(player.server).releaseFinalePet(record.getUUID("GuideEntry"));
            // Transfer after the owner reaches the overworld; the guide has been waiting here.
            record.putUUID("RecoveredGuide",pet.getUUID());
        }
        record.putString("Phase",FinaleProgress.Phase.ESCAPED.name());record.putBoolean("Guided",guided);record.putLong("EpilogueDue",player.server.overworld().getGameTime()+24000);
        FinaleProgress.save(player.server,player.getUUID(),record);player.removeEffect(MobEffects.DARKNESS);
        // 0.4.199: the House's last page, in the reader's own journal: the first line they wrote in the House (Quotes).
        io.github.knaitoe.theoldesthouse.journal.Quotes.ending(player.server,player.getUUID());
        // 0.4.243: a reader climbing home from their own release keeps that ending; the House coming down cannot strand it.
        WitnessEnding.completeOnCollapse(player.server,landing);
        // Evacuate every resident before disabling the House's origin; no peer can be stranded.
        // 0.4.853: but whoever dreams of the Sphinx is not in the House. They wake in their own bed when she has gone.
        for(ServerPlayer other:player.server.getPlayerList().getPlayers())if(HouseDimensions.isHouseDimension(other.serverLevel().dimension())&&!SphinxDream.dreaming(other)&&!SphinxDream.inSite(other)){HouseTransitionEvents.cancelPending(other,"the House is collapsing");outside(other,landing);}
        if(!player.serverLevel().dimension().equals(Level.OVERWORLD))outside(player,landing);
        if(record.hasUUID("RecoveredGuide")){
            ServerLevel interior=player.server.getLevel(HouseDimensions.INTERIOR);
            if(interior!=null&&interior.getEntity(record.getUUID("RecoveredGuide")) instanceof TamableAnimal pet)CompanionOrders.followAcross(pet,player);
        }
        if(!guided){player.server.overworld().setDayTime(player.server.overworld().getDayTime()+60*24000L);overgrowBase(player,record);}
        releaseAllImprisoned(player.server);
        CompoundTag world=FinaleProgress.world(player.server);world.putBoolean("Ended",true);world.putLong("CollapsedOrigin",origin.asLong());world.putInt("Demolition",0);world.remove("Brought");world.remove("Owner");
        LabyrinthData.get(player.server).setState(FinaleProgress.STATE,world);HouseSavedData.get(player.server).collapse();
        io.github.knaitoe.theoldesthouse.network.HousePackets.sendToAll(player.server,new io.github.knaitoe.theoldesthouse.network.HouseSightlineStatePayload(BlockPos.ZERO,false));
        io.github.knaitoe.theoldesthouse.network.HousePackets.sendToAll(player.server,HouseBetweenRoom.doorPayload(HouseSavedData.get(player.server)));
        words(player,player.blockPosition().above(2),guided?"An empty lot. The collar is still warm.":"An empty lot. Sixty mornings have passed.");
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        MinecraftServer server=event.getServer();FinaleArchitecture.tick(server);reconcileClaim(server);
        List<Entity> expiredWords=new ArrayList<>();for(ServerLevel level:server.getAllLevels())if(level.getGameTime()%20==0)
            for(Entity entity:level.getAllEntities())if(entity!=null&&entity.getTags().contains("HouseFinaleWords")&&level.getGameTime()>=entity.getPersistentData().getLong("FinaleWordsUntil"))expiredWords.add(entity);
        expiredWords.forEach(Entity::discard);
        CompoundTag world=FinaleProgress.world(server);boolean changed=false;ServerLevel interior=server.getLevel(HouseDimensions.INTERIOR);
        BlockPos activeOrigin=HouseSavedData.get(server).houseOrigin();
        if(world.getBoolean("CellReleased")&&!world.hasUUID("Owner")&&interior!=null&&activeOrigin!=null
                &&server.getPlayerList().getPlayers().stream().noneMatch(p->p.serverLevel()==interior&&FinaleArchitecture.contains(activeOrigin,p.blockPosition()))){
            FinaleArchitecture.closeCell(interior,activeOrigin);world.remove("CellReleased");changed=true;
        }
        for(String key:new ArrayList<>(world.getAllKeys())){CompoundTag record=world.getCompound(key);
            if(record.contains("Light")&&interior!=null&&interior.getGameTime()>=record.getLong("LightUntil")){
                BlockPos light=BlockPos.of(record.getLong("Light"));if(interior.getBlockState(light).is(Blocks.LIGHT))interior.setBlock(light,Blocks.AIR.defaultBlockState(),FLAGS);
                record.remove("Light");world.put(key,record);changed=true;
            }
            if((FinaleProgress.phase(record)==FinaleProgress.Phase.ESCAPED||FinaleProgress.phase(record)==FinaleProgress.Phase.WITNESSED)&&!record.getBoolean("EpilogueDelivered")&&server.overworld().getGameTime()>=record.getLong("EpilogueDue")){
                UUID id;try{id=UUID.fromString(key);}catch(IllegalArgumentException ignored){continue;}
                ServerPlayer player=server.getPlayerList().getPlayer(id);if(player!=null&&epilogue(player,record)){record.putBoolean("EpilogueDelivered",true);world.put(key,record);changed=true;}
            }
        }
        if(world.getBoolean("Ended")&&world.contains("CollapsedOrigin")){
            BlockPos origin=BlockPos.of(world.getLong("CollapsedOrigin"));var taken=world.getList("Taken",net.minecraft.nbt.Tag.TAG_COMPOUND);int brought=world.getInt("Brought");
            // 0.4.847: what is kept in boxes in the House's own yard comes out first, a chunk a tick (YardBoxes).
            if(interior!=null&&brought<YardBoxes.chunks(origin)){
                YardBoxes.bringOut(interior,server.overworld(),origin,brought,taken);world.putInt("Brought",brought+1);world.put("Taken",taken);LabyrinthData.get(server).setState(FinaleProgress.STATE,world);return;
            }
            // The demolition clears the lot the site search found nothing built on, and nothing else (HouseLayout.SITE).
            var lot=HouseLayout.SITE;int cursor=world.getInt("Demolition"),nx=lot.x1()-lot.x0()+1,nz=lot.z1()-lot.z0()+1;
            int total=nx*nz*(lot.y1()-lot.y0()+1),end=Math.min(total,cursor+1536);
            for(;cursor<end;cursor++){int x=lot.x0()+cursor%nx,z=lot.z0()+(cursor/nx)%nz,y=lot.y0()+cursor/(nx*nz);BlockPos pos=origin.offset(x,y,z);
                var replacement=y<0?Blocks.DIRT.defaultBlockState():y==0?Blocks.GRASS_BLOCK.defaultBlockState():Blocks.AIR.defaultBlockState();YardBoxes.takeUp(server.overworld(),pos,taken);server.overworld().setBlock(pos,replacement,FLAGS);
                if(interior!=null)interior.setBlock(pos,Blocks.AIR.defaultBlockState(),FLAGS);}
            if(world.getInt("Demolition")<nx*nz*(1-lot.y0()))raise(server.overworld(),origin);
            if(cursor!=world.getInt("Demolition")){world.putInt("Demolition",cursor);world.put("Taken",taken);changed=true;}
            if(cursor==total&&!taken.isEmpty()){YardBoxes.setDown(server.overworld(),origin,taken);world.remove("Taken");changed=true;}
        }
        if(changed)LabyrinthData.get(server).setState(FinaleProgress.STATE,world);
    }
    /**
     * 0.4.853: the lot is filled up to its new lawn. Whoever stands lower than that will be, a friend who waits on the grass or an animal, comes
     * up with the ground and is not buried under it.
     */
    private static void raise(ServerLevel level,BlockPos origin){
        var lot=HouseLayout.SITE;var low=new AABB(origin.getX()+lot.x0(),origin.getY()+lot.y0(),origin.getZ()+lot.z0(),origin.getX()+lot.x1()+1,origin.getY()+1,origin.getZ()+lot.z1()+1);
        for(var body:level.getEntitiesOfClass(Entity.class,low,e->(e instanceof LivingEntity||e instanceof net.minecraft.world.entity.vehicle.VehicleEntity)&&!e.isSpectator()&&!e.isPassenger()&&low.contains(e.position()))){
            body.teleportTo(body.getX(),origin.getY()+1,body.getZ());body.resetFallDistance();
        }
    }
    /**
     * The pages left at the reader's home (HomeBed), read when they are delivered; beside the reader if they have none, and then only
     * once they are in the Overworld: where they stand anywhere else is no place there. The chest stands in the first free cell that
     * is on no neighbour's district (docs/NEIGHBOURS.md); with none, the pages are left there for the reader as they are: on the bed at
     * home, and where a reader with no home stands only once they stand where pages can lie ({@link #pagesLie}); until then they wait.
     */
    public static boolean epilogue(ServerPlayer player,CompoundTag record){
        ServerLevel level=player.server.overworld();BlockPos home=io.github.knaitoe.theoldesthouse.opening.HomeBed.of(player).orElse(null);boolean own=home!=null;
        if(home==null){if(player.serverLevel()!=level)return false;home=player.blockPosition();}
        level.getChunkAt(home);
        for(BlockPos candidate:BlockPos.betweenClosed(home.offset(-4,0,-4),home.offset(4,2,4)))if(level.getBlockState(candidate).isAir()&&level.getBlockState(candidate.below()).isSolidRender(level,candidate.below())&&!Neighbours.districtLand(level,candidate)){
            level.setBlock(candidate,Blocks.CHEST.defaultBlockState(),FLAGS);
            if(level.getBlockEntity(candidate) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest){
                List<ItemStack> pages=epiloguePages(player,record);for(int i=0;i<pages.size();i++)chest.setItem(i,pages.get(i));chest.setChanged();return true;
            }
        }
        if(!own&&!pagesLie(level,home))return false;
        List<ItemStack> pages=epiloguePages(player,record);
        Vec3 spot=io.github.knaitoe.theoldesthouse.opening.Doorsteps.restingPoint(level,home);
        for(int i=0;i<pages.size();i++)level.addFreshEntity(io.github.knaitoe.theoldesthouse.opening.DeliveredItemEntity.create(level,pages.get(i),spot.add(.14*i-.07*(pages.size()-1),0,0),player.getUUID()));
        return true;
    }
    /**
     * Whether pages left at {@code at} lie there until the reader takes them: nothing flowing there, and solid ground under them. Never
     * in water, nor over lava, a cactus or a drop, where a reader with no home may be swimming, riding, gliding or falling when the
     * pages are due, and where they could be lost before they are taken.
     */
    private static boolean pagesLie(ServerLevel level,BlockPos at){
        return level.getFluidState(at).isEmpty()&&level.getBlockState(at.below()).isSolidRender(level,at.below());
    }
    private static List<ItemStack> epiloguePages(ServerPlayer player,CompoundTag record){
        if(FinaleProgress.phase(record)==FinaleProgress.Phase.WITNESSED)return List.of(WitnessEnding.epilogue(player));
        String unseen=Arrays.stream(LabyrinthPlace.values()).filter(p->p.isVignette()&&!LabyrinthData.get(player.server).visited(player.getUUID()).contains(p.id())).map(LabyrinthPlace::id).findFirst().map(StaircaseProse::place).orElse("an unmeasured room");
        return List.of(HouseWriting.book("Loose pages","?",HouseWriting.WritingStyle.WILL,List.of("I have been reading your account.\n\nThis page was not there when you left. Neither was the handwriting beneath it.")),
                HouseWriting.book("Unnumbered page","?",HouseWriting.WritingStyle.ZAMPANO,List.of("A room outside the survey: "+unseen+".\n\nThe inventory is incomplete. It always was.")));
    }
    /**
     * Sixty days on, round the reader's home (HomeBed), and nowhere on a neighbour's district; nothing grows for a reader with none of
     * their own. A vine spreads, so none is planted where it could spread onto a district in a step: next to one, above or below it.
     */
    public static void overgrowBase(ServerPlayer player,CompoundTag record){
        BlockPos home=io.github.knaitoe.theoldesthouse.opening.HomeBed.of(player).orElse(null);if(home==null)return;
        ServerLevel level=player.server.overworld();
        // Age only crops and add plants to vacant, supported cells; built blocks stay intact.
        for(BlockPos p:BlockPos.betweenClosed(home.offset(-8,-3,-8),home.offset(8,5,8))){
            if(Neighbours.districtLand(level,p))continue;
            var state=level.getBlockState(p);
            if(state.getBlock() instanceof CropBlock crop){level.setBlock(p,crop.getStateForAge(crop.getMaxAge()),FLAGS);continue;}
            if(!state.isAir()||Math.floorMod(p.asLong(),11)!=0)continue;
            if(level.canSeeSky(p)&&level.getBlockState(p.below()).is(Blocks.GRASS_BLOCK))level.setBlock(p,Blocks.SHORT_GRASS.defaultBlockState(),FLAGS);
            else if(level.canSeeSky(p))for(Direction direction:Direction.Plane.HORIZONTAL){
                BlockPos support=p.relative(direction);if(!level.getBlockState(support).isFaceSturdy(level,support,direction.getOpposite()))continue;
                var vine=Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(direction),true);
                if(vine.canSurvive(level,p)&&!besideDistrict(level,p))level.setBlock(p,vine,FLAGS);break;
            }
        }
    }
    /** Whether any of the 26 cells round {@code p}, where a vine there could spread in a step, is on a neighbour's district. */
    private static boolean besideDistrict(ServerLevel level,BlockPos p){
        if(!Neighbours.anyDistrict())return false;
        for(BlockPos q:BlockPos.betweenClosed(p.offset(-1,-1,-1),p.offset(1,1,1)))if(Neighbours.districtLand(level,q))return true;
        return false;
    }
    private static void installGuideGoal(TamableAnimal pet){
        if(!GUIDE_GOALS.add(pet))return;
        pet.goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.Goal(){
            {setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
            @Override public boolean canUse(){return pet.getPersistentData().getBoolean(GUIDE);}
            @Override public boolean canContinueToUse(){return canUse();}
        });
    }
    // ------------------------------------------------------------------------------------------------ the cell (0.4.84)
    public static final String IMPRISONED="Imprisoned0484";
    /** Whether anyone killed in the fight is still in the cell; while they are, no one else opens it and nothing new is put in it.
     *  Only a kept reader who is in the game holds the cell: one who has left never shuts the finale for everyone else. */
    public static boolean imprisoned(MinecraftServer server){return imprisonedBesides(server,null);}
    private static boolean imprisonedBesides(MinecraftServer server,@Nullable UUID besides){
        for(String key:FinaleProgress.world(server).getCompound(IMPRISONED).getAllKeys()){UUID id;try{id=UUID.fromString(key);}catch(IllegalArgumentException ignored){continue;}
            if(!id.equals(besides)&&server.getPlayerList().getPlayer(id)!=null&&FinaleProgress.phase(server,id)==FinaleProgress.Phase.IMPRISONED)return true;}
        return false;
    }
    /** A kept reader leaving the game takes the door with them; it is put back when they return to the cell. */
    /** 0.4.660: a reader who logs out at the foot of the stair starts its hush again when they come back. */
    @SubscribeEvent public static void footLeave(PlayerEvent.PlayerLoggedOutEvent event){StairFoot.forget(event.getEntity().getUUID());}
    @SubscribeEvent public static void keptLeave(PlayerEvent.PlayerLoggedOutEvent event){
        if(!(event.getEntity() instanceof ServerPlayer player)||FinaleProgress.phase(player.server,player.getUUID())!=FinaleProgress.Phase.IMPRISONED)return;
        BlockPos origin=HouseSavedData.get(player.server).houseOrigin();ServerLevel interior=player.server.getLevel(HouseDimensions.INTERIOR);
        // The leaving reader is still listed while this event runs.
        if(origin!=null&&interior!=null&&Chunks.here(interior,FinaleArchitecture.cellDoor(origin))&&!imprisonedBesides(player.server,player.getUUID()))FinaleArchitecture.removeCellDoor(interior,origin);
    }
    private static void imprison(MinecraftServer server,UUID id,boolean kept){
        CompoundTag world=FinaleProgress.world(server),list=world.getCompound(IMPRISONED);
        if(kept)list.putLong(id.toString(),server.overworld().getGameTime());else list.remove(id.toString());
        world.put(IMPRISONED,list);LabyrinthData.get(server).setState(FinaleProgress.STATE,world);
    }
    /** Through the cell's one door: out of the House, and not let back in. The door goes back to wall once the cell is empty. */
    public static void walkOut(ServerPlayer player,BlockPos origin){
        CompoundTag record=FinaleProgress.player(player.server,player.getUUID());if(FinaleProgress.phase(record)!=FinaleProgress.Phase.IMPRISONED)return;
        // Out by the front door; if that is built over, wherever the world begins, never nowhere.
        ServerLevel overworld=player.server.overworld();Vec3 landing=HouseProxyEntityEvacuation.frontDoorExit(overworld,origin);
        if(landing==null){BlockPos spawn=overworld.getSharedSpawnPos();overworld.getChunkAt(spawn);landing=Vec3.atBottomCenterOf(overworld.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,spawn));}
        record.putString("Phase",FinaleProgress.Phase.LOCKED_OUT.name());FinaleProgress.save(player.server,player.getUUID(),record);imprison(player.server,player.getUUID(),false);
        io.github.knaitoe.theoldesthouse.journal.Quotes.ending(player.server,player.getUUID());
        ServerLevel level=player.serverLevel();BlockPos door=FinaleArchitecture.cellDoor(origin);
        level.playSound(null,door,SoundEvents.IRON_DOOR_OPEN,SoundSource.BLOCKS,1,.7F);
        io.github.knaitoe.theoldesthouse.network.HousePackets.send(player,new io.github.knaitoe.theoldesthouse.network.HouseFadePayload(6,6,10));
        outside(player,landing);
        level.playSound(null,door,SoundEvents.IRON_DOOR_CLOSE,SoundSource.BLOCKS,1,.6F);
        player.displayClientMessage(Component.literal("The door shuts behind you. There is no handle on this side."),true);
        if(!imprisoned(player.server))FinaleArchitecture.removeCellDoor(level,origin);
    }
    /** A House that has collapsed keeps nobody: anyone still in the cell is simply outside, and not let back in. */
    private static void releaseAllImprisoned(MinecraftServer server){
        CompoundTag world=FinaleProgress.world(server);boolean changed=false;
        for(String key:new ArrayList<>(world.getCompound(IMPRISONED).getAllKeys())){CompoundTag record=world.getCompound(key);
            if(FinaleProgress.phase(record)==FinaleProgress.Phase.IMPRISONED){record.putString("Phase",FinaleProgress.Phase.LOCKED_OUT.name());world.put(key,record);changed=true;
                try{io.github.knaitoe.theoldesthouse.journal.Quotes.ending(server,java.util.UUID.fromString(key));}catch(IllegalArgumentException ignored){}}}
        if(world.contains(IMPRISONED)){world.remove(IMPRISONED);changed=true;}
        if(changed)LabyrinthData.get(server).setState(FinaleProgress.STATE,world);
    }
    /** A loose one still on its way out of the arena; a new fight waits for it to be gone. */
    private static boolean looseInArena(ServerLevel level,BlockPos origin){
        BlockPos b=FinaleArchitecture.base(origin);AABB arena=new AABB(b.getX()-17,b.getY()+FinaleArchitecture.ARENA-2,b.getZ()+24,b.getX()+18,b.getY()+FinaleArchitecture.ARENA+13,b.getZ()+70);
        return !level.getEntitiesOfClass(MinotaurEntity.class,arena,m->m.motion()==MinotaurEntity.LOOSE&&m.looseStage()<2).isEmpty();
    }
    public static void clearAll(){LAST_WORDS.clear();MISSING_CREATURES.clear();CAGED.clear();GUIDE_GOALS.clear();FinaleArchitecture.clearAll();FinaleCollapse.clearAll();}
}
