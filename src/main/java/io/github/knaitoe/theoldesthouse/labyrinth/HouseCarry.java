package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** One hop, evaluated from the listener's side. Never deal a new destination or load a remote chunk. */
final class HouseCarry {
    private HouseCarry(){}
    private record Sample(ServerLevel level,Vec3 pos,long tick){}
    private static final Map<ServerPlayer,Sample> LAST=new WeakHashMap<>();
    private static final Map<ServerPlayer,Long> VOICES=new WeakHashMap<>();
    static void clear(){LAST.clear();VOICES.clear();}
    static void scrape(ServerPlayer mover,BlockPos pos,boolean heavy){
        var l=mover.serverLevel();
        // Only a hostile already hunting this reader can investigate. Never wake a dormant scene.
        for(var mob:l.getEntitiesOfClass(Mob.class,new AABB(pos).inflate(heavy?10:6),
                m->m instanceof Enemy&&m.getTarget()==mover&&!m.isNoAi()&&!m.hasLineOfSight(mover))){
            if(mob.getNavigation().isDone())mob.getNavigation().moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,.9);
        }
        // 0.4.824: the House's own people in the corridor hear it too, and come to see.
        HallWalkers.heard(l,mover,pos,heavy);
        l.playSound(null,pos,SoundEvents.WOODEN_TRAPDOOR_CLOSE,SoundSource.BLOCKS,heavy?.95F:.48F,heavy?.52F:.75F);
    }
    private static void send(ServerPlayer p,BlockPos at,SoundEvent sound,float volume,float pitch){
        var v=at.getCenter();
        p.connection.send(new ClientboundSoundPacket(Holder.direct(sound),SoundSource.AMBIENT,v.x,v.y,v.z,volume,pitch,p.getRandom().nextLong()));
    }
    static void tick(MinecraftServer server,LabyrinthData data,long now){
        var walkers=new HashSet<ServerPlayer>();
        for(var p:server.getPlayerList().getPlayers()){
            if(p.level().dimension()!=HouseDimensions.INTERIOR||!p.isAlive()||p.isSpectator())continue;
            var last=LAST.put(p,new Sample(p.serverLevel(),p.position(),now));
            if(last==null||last.level()!=p.serverLevel()||now-last.tick()!=10||!p.onGround()||p.isShiftKeyDown()
                    ||p.isPassenger()||p.isSilent()||p.isSwimming()||LabyrinthDoors.isBusy(p))continue;
            var d=last.pos().subtract(p.position()).horizontalDistanceSqr();
            if(d>.16&&d<16)walkers.add(p);
        }
        for(var p:server.getPlayerList().getPlayers()){
            // 0.4.826: only to a reader on the House's own ground. A story may be heard from the hall; nothing of the hall is heard in a story.
            if(p.level().dimension()!=HouseDimensions.INTERIOR||LabyrinthDoors.isBusy(p)||!HouseGround.stands(p))continue;
            var l=p.serverLevel();
            for(var other:walkers){
                if(other==p||other.level()!=l||p.distanceToSqr(other)>64)continue;
                // Leave unobstructed footsteps to vanilla. A wall gets only a quiet bass impact.
                var wall=l.clip(new ClipContext(p.getEyePosition(),other.getEyePosition(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
                if(wall.getType()==HitResult.Type.BLOCK&&wall.getLocation().distanceToSqr(other.getEyePosition())<16)
                    send(p,wall.getBlockPos(),SoundEvents.WOOD_STEP,.13F,.56F);
            }
            var door=DoorSounds.nearestClosed(p,data);
            if(door==null||door.id.startsWith("house_read/"))continue;
            var far=DoorSounds.far(data,p.getUUID(),door);
            if(far==null||far.dimension()!=l.dimension()||!Chunks.column(l,far.pos())||far.pos().distSqr(door.lower)<256)continue;
            var lead=DoorSounds.leadsTo(data,p.getUUID(),door);
            if(lead!=null&&lead.slot()>=0){
                var entry=data.door(lead.entryDoorId());
                if(entry!=null&&entry.globalPos().equals(far)){
                    var in=Wedges.wouldComeIn(server,data,door,entry,lead);if(in==null||!in.globalPos().equals(far))continue;
                }
            }
            var source=far.pos().getCenter();
            for(var other:walkers)if(other.serverLevel()==l&&other.position().distanceToSqr(source)<25){
                send(p,door.lower,SoundEvents.WOOD_STEP,other.isSprinting()?.43F:.25F,.68F);break;
            }
            if(now-VOICES.getOrDefault(p,-100L)>=60&&l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,
                    new AABB(far.pos()).inflate(5),e->e instanceof Voiced v&&e.isCustomNameVisible()&&e.hasCustomName()
                        &&v.speaker()!=null&&!v.speaker().isBlank()&&!e.isInvisibleTo(p)).size()>0){
                send(p,door.lower.above(),DoorSounds.Carry.VOICES.sound.get(),.22F,.88F);VOICES.put(p,now);
            }
        }
    }
}
