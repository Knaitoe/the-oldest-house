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
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Opt-in graphical proof of the reader's own arms in first person (0.4.787); ordinary games never run it. One real client, A, is put
 * on Tether's hull, committed, and walks it hand over hand (client.ArmsSocketClient captures the frames, looking ahead, down at the
 * rail and back the way they came); then A stands on a floor in the Overworld with a dance partner from the shelter in front of them,
 * and the client captures the dance through a sway. Run with tools/run_arms_proof.py; the frames are written to build/arms-live-proof.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class ArmsSocketProof {
    public static boolean enabled(){return Boolean.getBoolean("the_oldest_house.armsSocketSmoke");}
    public static Path folder(){return Path.of(System.getProperty("the_oldest_house.liveProofDir","build/arms-live-proof"));}
    private static final BlockPos ORIGIN=new BlockPos(7000,90,7000);
    /** Where the dance is staged: a lit floor in the Overworld, well away from the House. */
    private static final BlockPos FLOOR=new BlockPos(7400,90,7400);
    private static final LabyrinthPlace P=LabyrinthPlace.TETHER;
    private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE|Block.UPDATE_SUPPRESS_DROPS;
    private static final NativeTestChunks CHUNKS=new NativeTestChunks();
    private static int phase,changed,committedAt=-1;private static boolean built,ready,onHull,acked;
    private ArmsSocketProof(){}
    private static void require(boolean okay,String text){if(!okay)throw new IllegalStateException("ARMS SOCKET: "+text);}
    private static ServerPlayer player(MinecraftServer s){return s.getPlayerList().getPlayers().stream().filter(p->p.getGameProfile().getName().equals("OTHProofA")).findFirst().orElse(null);}
    private static void write(String name,String value){try{Files.createDirectories(folder());Files.writeString(folder().resolve(name),value);}catch(Exception e){throw new IllegalStateException(e);}}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){if(!enabled())return;
        e.getDispatcher().register(Commands.literal("armsproof").then(Commands.argument("step",IntegerArgumentType.integer(1,3)).executes(c->{
            var p=c.getSource().getPlayerOrException();if(IntegerArgumentType.getInteger(c,"step")==phase&&p.getGameProfile().getName().equals("OTHProofA"))acked=true;return 1;})));}
    private static ServerLevel outside(MinecraftServer s){return s.getLevel(HouseDimensions.OUTSIDE);}
    private static BlockPos base(){return LabyrinthPlaces.base(ORIGIN,P);}
    /** The phase the client is on, carried on a paper in the last hotbar slot (as gametest.DoorSwingSocketProof does). */
    private static void marker(ServerPlayer p){var tag=new CompoundTag();tag.putInt("ArmsStep",phase);var item=new ItemStack(Items.PAPER);item.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));p.getInventory().setItem(8,item);p.getInventory().setChanged();}
    private static void step(MinecraftServer s,ServerPlayer p,int next){phase=next;changed=s.getTickCount();acked=false;marker(p);TheOldestHouse.LOGGER.info("ARMS SOCKET phase {}",phase);}
    /** The floor for the dance: smooth stone with lamps let into it, open above. */
    private static void floor(ServerLevel l){
        for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++){l.setBlock(FLOOR.offset(x,-1,z),(Math.abs(x)==4&&Math.abs(z)==4?Blocks.SEA_LANTERN:Blocks.SMOOTH_STONE).defaultBlockState(),FLAGS);
            for(int y=0;y<5;y++)l.setBlock(FLOOR.offset(x,y,z),Blocks.AIR.defaultBlockState(),FLAGS);}
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){if(!enabled())return;var s=event.getServer();try{
        var a=player(s);
        if(phase==3){if(a==null){CHUNKS.close();s.halt(false);}return;}
        if(!built){
            require(outside(s)!=null,"the outside dimension exists");
            var house=new HouseSavedData();house.markSpawned(ORIGIN);house.markInteriorInitialized();s.overworld().getDataStorage().set("the_oldest_house",house);
            LabyrinthData.get(s).setBuilt(LabyrinthBuilder.VERSION,ORIGIN);
            s.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,s);s.overworld().setDayTime(13000);
            var b=base();CHUNKS.hold(outside(s),new AABB(b.getX()+TetherSite.WEST,b.getY()+TetherSite.BOTTOM,b.getZ()+TetherSite.NORTH,b.getX()+TetherSite.EAST,b.getY()+TetherSite.TOP,b.getZ()+TetherSite.SOUTH));
            CHUNKS.hold(s.overworld(),new AABB(FLOOR).inflate(16));built=true;return;
        }
        if(!ready){if(!CHUNKS.ready())return;var b=base();
            LiteraryRooms.build(outside(s),b,P);LabyrinthBuilder.registerDoors(LabyrinthData.get(s),P,b);OnwardDoors.install(outside(s),b,P);floor(s.overworld());
            ready=true;TheOldestHouse.LOGGER.info("ARMS SOCKET fixture ready");}
        if(a==null)return;
        if(phase==0){
            // In through the House's door to the module, and committed at the inner hatch; the walk starts once the outer hatch stands open.
            var b=base();a.closeContainer();a.setGameMode(GameType.SURVIVAL);a.teleportTo(outside(s),b.getX()+.5,b.getY(),b.getZ()-3,180,0);LiteraryVignettes.onArrive(a,P);
            require(Tether.useHatch(a,b.offset(TetherSite.INNER_HATCH)),"the inner hatch takes the reader");committedAt=s.getTickCount();
            step(s,a,1);return;
        }
        require(s.getTickCount()-changed<4800,"the client completes phase "+phase+" within four minutes");
        if(phase==1&&!onHull&&s.getTickCount()-committedAt>Tether.OUTER_OPENS+10){
            // Out past the outer hatch, a third of the way along the hull, facing the far end.
            var b=base();a.teleportTo(outside(s),b.getX()+.5,b.getY(),b.getZ()-40.5,180,4);a.setDeltaMovement(Vec3.ZERO);onHull=true;
            require(Tether.beat(a)==2,"committed and on the walk's beat: "+Tether.beat(a));
        }
        if(!acked)return;
        if(phase==1){
            // To the floor, with a partner from the shelter dancing in front of them, bound to them as the shelter binds its own.
            var l=s.overworld();a.teleportTo(l,FLOOR.getX()+.5,FLOOR.getY(),FLOOR.getZ()+.5,180,0);a.setDeltaMovement(Vec3.ZERO);
            var partner=LiteraryRegistry.ACTOR.get().create(l);require(partner!=null,"a partner is made");
            partner.appearance(LiteraryActor.READ_WOMAN,0);partner.bind(LabyrinthPlace.READ_SHELTER,a.getUUID());partner.setNoGravity(true);partner.gesture(HouseReadShelter.DANCE);
            partner.moveTo(FLOOR.getX()+.5,FLOOR.getY(),FLOOR.getZ()+.5-.85,0,0);partner.setYHeadRot(0);partner.yBodyRot=0;partner.setCustomNameVisible(false);
            require(l.addFreshEntity(partner),"the partner stands on the floor");
            step(s,a,2);return;
        }
        if(phase==2){write("passed.txt","A walked Tether's hull hand over hand, looking ahead, down at the rail and back, and danced with a partner on a lit floor; the client's frames are beside this.\n");step(s,a,3);}
    }catch(Throwable ex){write("failed.txt",ex.toString()+"\n");s.halt(false);throw new IllegalStateException(ex);}}
}
