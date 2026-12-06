package io.github.knaitoe.theoldesthouse.gametest;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Opt-in graphical proof of the House doors' swing (docs/HOUSE_DOOR_SWING.md); ordinary games never run it. The front door
 * stands in a short wall on a floor, the same in the Overworld and the interior. A, in the yard, clicks the shut door and
 * crosses by the handle; B watches from inside the hall. Both clients capture the swing open (client.DoorSwingSocketClient),
 * then A is set down past the door and both capture it swinging shut.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class DoorSwingSocketProof {
    public static boolean enabled(){return Boolean.getBoolean("the_oldest_house.doorSwingSocketSmoke");}
    public static Path folder(){return Path.of(System.getProperty("the_oldest_house.liveProofDir","build/door-swing-live-proof"));}
    private static final BlockPos ORIGIN=new BlockPos(7000,90,7000);
    private static final BlockPos DOOR=ORIGIN.offset(HouseLayout.FRONT_DOOR.x(),HouseLayout.FRONT_DOOR.y(),HouseLayout.FRONT_DOOR.z());
    private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE|Block.UPDATE_SUPPRESS_DROPS;
    private static final NativeTestChunks CHUNKS=new NativeTestChunks();
    private static final Set<UUID> ACKS=new HashSet<>();
    private static int phase,changed,crossed=-1,opened=-1;private static boolean built,ready,walked;
    private DoorSwingSocketProof(){}
    private static void require(boolean okay,String text){if(!okay)throw new IllegalStateException("DOOR SWING SOCKET: "+text);}
    private static ServerPlayer player(MinecraftServer s,String role){return s.getPlayerList().getPlayers().stream().filter(p->p.getGameProfile().getName().equals("OTHProof"+role)).findFirst().orElse(null);}
    private static void write(String name,String value){try{Files.createDirectories(folder());Files.writeString(folder().resolve(name),value);}catch(Exception e){throw new IllegalStateException(e);}}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){if(!enabled())return;e.getDispatcher().register(Commands.literal("doorswingproof").then(Commands.argument("step",IntegerArgumentType.integer(1,3)).executes(c->{var p=c.getSource().getPlayerOrException();if(p.getGameProfile().getName().startsWith("OTHProof")&&IntegerArgumentType.getInteger(c,"step")==phase)ACKS.add(p.getUUID());return 1;})));}
    private static ServerLevel inside(MinecraftServer s){return s.getLevel(HouseDimensions.INTERIOR);}
    /** The floor, a wall of stone bricks with the doorway in it, lights let into the floor on both sides, and the shut door. */
    private static void build(ServerLevel l){
        for(int x=-4;x<=4;x++)for(int z=-7;z<=7;z++){l.setBlock(DOOR.offset(x,-1,z),(Math.abs(x)==3&&Math.abs(z)==3?Blocks.SEA_LANTERN:Blocks.SMOOTH_STONE).defaultBlockState(),FLAGS);for(int y=0;y<5;y++)l.setBlock(DOOR.offset(x,y,z),Blocks.AIR.defaultBlockState(),FLAGS);}
        for(int x=-4;x<=4;x++)for(int y=0;y<4;y++)if(x!=0||y>=2)l.setBlock(DOOR.offset(x,y,0),Blocks.STONE_BRICKS.defaultBlockState(),FLAGS);
        var door=Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.NORTH).setValue(DoorBlock.OPEN,false);
        l.setBlock(DOOR,door.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER),FLAGS);l.setBlock(DOOR.above(),door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),FLAGS);
    }
    private static boolean open(MinecraftServer s,boolean open){
        for(var l:new ServerLevel[]{s.overworld(),inside(s)})for(var half:new BlockPos[]{DOOR,DOOR.above()}){var state=l.getBlockState(half);if(!(state.getBlock() instanceof DoorBlock)||state.getValue(DoorBlock.OPEN)!=open)return false;}
        return true;
    }
    private static void marker(ServerPlayer p){var tag=new CompoundTag();tag.putInt("DoorSwingStep",phase);tag.putLong("Door",DOOR.asLong());var item=new ItemStack(Items.PAPER);item.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));p.getInventory().setItem(8,item);p.inventoryMenu.broadcastChanges();}
    private static void at(ServerPlayer p,ServerLevel l,double x,double z,float yaw,float pitch){p.closeContainer();p.stopRiding();p.setGameMode(GameType.SURVIVAL);p.teleportTo(l,DOOR.getX()+.5+x,DOOR.getY(),DOOR.getZ()+z,yaw,pitch);p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();p.connection.resetPosition();}
    private static void step(MinecraftServer s,int next){phase=next;changed=s.getTickCount();ACKS.clear();for(var p:s.getPlayerList().getPlayers())if(p.getGameProfile().getName().startsWith("OTHProof"))marker(p);TheOldestHouse.LOGGER.info("DOOR SWING SOCKET phase {}",phase);}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){if(!enabled())return;var s=event.getServer();try{
        var a=player(s,"A");var b=player(s,"B");
        if(phase==4){if(a==null&&b==null){CHUNKS.close();s.halt(false);}return;}
        // The House is marked as standing here before either client connects, so the login sends both its doors as the
        // server's to open (LabyrinthDoors.syncSealedDoors) and nothing builds a House or a labyrinth anywhere.
        if(!built){
            require(inside(s)!=null,"the interior dimension exists");
            var house=new HouseSavedData();house.markSpawned(ORIGIN);house.markInteriorInitialized();s.overworld().getDataStorage().set("the_oldest_house",house);
            LabyrinthData.get(s).setBuilt(LabyrinthBuilder.VERSION,ORIGIN);
            s.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,s);s.overworld().setDayTime(6000);
            CHUNKS.hold(s.overworld(),new AABB(DOOR).inflate(16));CHUNKS.hold(inside(s),new AABB(DOOR).inflate(16));
            built=true;return;
        }
        if(!ready){if(!CHUNKS.ready())return;build(s.overworld());build(inside(s));ready=true;TheOldestHouse.LOGGER.info("DOOR SWING SOCKET fixture ready");}
        if(a==null||b==null)return;
        if(phase==0){
            // A in the yard, a little to the side and looking past the door, so the view has to turn to it; B in the hall.
            at(a,s.overworld(),.9,-2.4,60,8);at(b,inside(s),-.4,5.5,180,8);step(s,1);return;
        }
        require(s.getTickCount()-changed<2400,"both clients complete phase "+phase+" within two minutes");
        if(phase==2){
            if(crossed<0&&a.serverLevel()==inside(s)){crossed=s.getTickCount();require(open(s,false),"A crosses with the door still shut");}
            if(crossed>=0&&opened<0&&open(s,true)){opened=s.getTickCount();TheOldestHouse.LOGGER.info("DOOR SWING SOCKET opened {} ticks after the crossing",opened-crossed);}
        }
        if(phase==3&&!walked&&s.getTickCount()-changed>=30){
            // A moves on only once both clients have drawn frames with phase 3 marked, so each sees the swing from its start:
            // past the door into the hall, beside B's line of sight, looking back at it. It swings shut behind A.
            require(open(s,true),"the door still stands open when A walks past it");
            at(a,inside(s),1.6,2.2,180,8);walked=true;
        }
        if(!ACKS.containsAll(List.of(a.getUUID(),b.getUUID())))return;
        if(phase==1){step(s,2);return;}
        if(phase==2){
            require(crossed>=0&&a.serverLevel()==inside(s),"A crossed into the interior by the handle");
            require(opened>=0&&open(s,true),"the door stands open in both dimensions after the swing");
            require(opened-crossed<HouseTransitionEvents.DOOR_OPEN_FALLBACK_TICKS,"the door opened on the client's word, not the fallback: "+(opened-crossed)+" ticks");
            write("timing.txt","crossed at tick "+crossed+", opened at tick "+opened+" ("+(opened-crossed)+" ticks after the crossing; the fallback is "+HouseTransitionEvents.DOOR_OPEN_FALLBACK_TICKS+")\n");
            step(s,3);return;
        }
        if(phase==3){
            require(open(s,false),"the door is shut again in both dimensions");
            write("passed.txt","A clicked the House's real front door from the yard; the view turned to it, A crossed with it shut and it opened on A's client's word ("+(opened-crossed)+" ticks after the crossing). Both A, at the door, and B, in the hall, drew it swinging open and, once A was past, swinging shut.\n");
            step(s,4);
        }
    }catch(Throwable ex){write("failed.txt",ex.toString()+"\n");s.halt(false);throw new IllegalStateException(ex);}}
}
