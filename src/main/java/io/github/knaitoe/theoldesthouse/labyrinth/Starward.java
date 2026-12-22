package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.812, Starward (docs/STARWARD_0_4_812.md; the owner: "Design a space parkour map that becomes available to the player after
 * completing tether", "a playful reward. shooting stars should trigger in the sky sometimes too"): a course through the void in the
 * suit's weight, against the clock, dealt to a reader once they have finished Tether, and dealt again and again after.
 * <p>
 * One course is shared by everyone who comes through its door, so readers run it together; each has their own run. Each reader's
 * record holds when their run started ({@code "StartAt"}, a game time; none before they leave the ledge), the checkpoint they last
 * clipped on at ({@code "Checkpoint"}, 0 the start), their best time in ticks ({@code "Best"}) and how many runs they have finished
 * ({@code "Runs"}). The course's board, the five best times anyone has set, is kept under {@link #BOARD}.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class Starward {
    private Starward(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.STARWARD;
    /** The suit's weight, as in Tether: gravity a fifth of the world's, a jump half as strong. */
    public static final double GRAVITY=Tether.GRAVITY,JUMP=Tether.JUMP;
    public static final ResourceLocation GRAVITY_ID=id("starward_gravity"),JUMP_ID=id("starward_jump");
    /** The record the course's board is kept under, beside the readers' own. */
    public static final UUID BOARD=new UUID(0L,274L);
    public static final int BOARD_SIZE=5;
    /** How long, in ticks, the clock keeps out of the action bar after a clip, a fall or a restart, so their line is read. */
    public static final int QUIET=40;
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,path);}

    /** Dealt to a reader who has finished Tether; never before. */
    public static boolean dealable(LabyrinthData d,UUID reader){return LiteraryVignettes.personal(d,reader,LabyrinthPlace.TETHER).getBoolean("Completed");}
    public static boolean inside(ServerPlayer p){return LiteraryVignettes.inside(p,PLACE);}
    static CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);}
    static void save(ServerPlayer p,CompoundTag own){LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),PLACE,own);}
    public static void build(ServerLevel l,BlockPos b){StarwardCourse.build(l,b);}

    /**
     * Through the door: in the dock, with no run started and the start as their checkpoint; told what the course is the first time. 0.4.826:
     * and with no pad last stood on, or the height of the finish deck makes the dock's own floor a fall.
     */
    public static void arrive(ServerPlayer p,@Nullable BlockPos b,CompoundTag own){
        own.remove("StartAt");own.remove("RankProgress");own.remove("Unranked");own.remove("PadY");own.putInt("Checkpoint",0);
        if(!own.getBoolean("Told")){own.putBoolean("Told",true);p.displayClientMessage(Component.literal(StarwardTexts.WELCOME),false);}
        weigh(p,GRAVITY);
    }

    /** A hand on one of the course's fittings: a checkpoint's clip, the clip on the finish deck, or the course card. */
    public static boolean use(ServerPlayer p,BlockPos pos,BlockState s){
        if(!inside(p))return false;var b=LiteraryVignettes.base(p,PLACE);if(b==null)return false;var rel=pos.subtract(b);
        if(rel.equals(StarwardCourse.CARD)){card(p);return true;}
        if(rel.equals(StarwardCourse.AGAIN_CLIP)||rel.equals(StarwardCourse.RESTART_CLIP)){again(p,b);return true;}
        for(int i=0;i<StarwardCourse.CHECKPOINTS.size();i++)if(rel.equals(StarwardCourse.clip(i))){clipOn(p,i+1);return true;}
        return false;
    }
    /** Clipped on at checkpoint {@code n}: a fall now brings the reader back here. */
    static void clipOn(ServerPlayer p,int n){
        var own=own(p);var l=p.serverLevel();
        l.playSound(null,p.blockPosition(),SoundEvents.CHAIN_PLACE,SoundSource.PLAYERS,.8F,1.4F);
        quiet(p,own);
        if(own.getInt("Checkpoint")>=n){save(p,own);p.displayClientMessage(Component.literal(StarwardTexts.ALREADY),true);return;}
        own.putInt("Checkpoint",n);save(p,own);
        l.playSound(null,p.blockPosition(),SoundEvents.NOTE_BLOCK_CHIME.value(),SoundSource.PLAYERS,.7F,.9F+n*.15F);
        p.displayClientMessage(Component.literal(StarwardTexts.clipped(n,StarwardCourse.CHECKPOINTS.size())),true);
    }
    /** The clock kept out of the action bar for a moment, so the line just shown there is read. */
    private static void quiet(ServerPlayer p,CompoundTag own){own.putLong("QuietUntil",p.serverLevel().getGameTime()+QUIET);}
    /** Back to the ledge for another run, from the clip on the finish deck or the one on the ledge. */
    static void again(ServerPlayer p,BlockPos b){
        var own=own(p);own.remove("StartAt");own.remove("RankProgress");own.remove("Unranked");own.remove("PadY");own.putInt("Checkpoint",0);quiet(p,own);save(p,own);
        setDown(p,b,StarwardCourse.spawn(0),180);
        p.serverLevel().playSound(null,p.blockPosition(),SoundEvents.CHAIN_PLACE,SoundSource.PLAYERS,.8F,1.2F);
        p.displayClientMessage(Component.literal(StarwardTexts.AGAIN),true);
    }
    /** The card: the rules, the reader's own best, and the board. */
    static void card(ServerPlayer p){p.displayClientMessage(Component.literal(StarwardTexts.RULES),false);standings(p);}
    /** The reader's own best and the board; shown beside the card's book when the card is opened (LiteraryVignettes.click). */
    static void standings(ServerPlayer p){
        var own=own(p);
        if(own.contains("Best"))p.displayClientMessage(Component.literal(StarwardTexts.yourBest(own.getInt("Best"),own.getInt("Runs"))),false);
        var board=board(LabyrinthData.get(p.server));
        p.displayClientMessage(Component.literal(StarwardTexts.board(board)),false);
    }

    /** The board: up to five best times, fastest first, one per reader. */
    public record Time(String name,UUID who,int ticks){}
    public static List<Time> board(LabyrinthData d){
        var list=LiteraryVignettes.personal(d,BOARD,PLACE).getList("Times",Tag.TAG_COMPOUND);var out=new ArrayList<Time>();
        for(int i=0;i<list.size();i++){var t=list.getCompound(i);if(t.hasUUID("Who"))out.add(new Time(t.getString("Name"),t.getUUID("Who"),t.getInt("Ticks")));}
        return out;
    }
    /** A finished run onto the board, if it is among the five best; a reader's slower run never pushes out their faster one.
     * Returns the place on the board (1 first), or 0. */
    static int post(LabyrinthData d,String name,UUID who,int ticks){
        var times=new ArrayList<>(board(d));
        for(var t:times)if(t.who().equals(who)&&t.ticks()<=ticks)return 0;
        times.removeIf(t->t.who().equals(who));times.add(new Time(name,who,ticks));
        times.sort(java.util.Comparator.comparingInt(Time::ticks));while(times.size()>BOARD_SIZE)times.remove(times.size()-1);
        int place=0;var list=new ListTag();
        for(int i=0;i<times.size();i++){var t=times.get(i);if(t.who().equals(who))place=i+1;
            var tag=new CompoundTag();tag.putString("Name",t.name());tag.putUUID("Who",t.who());tag.putInt("Ticks",t.ticks());list.add(tag);}
        var own=LiteraryVignettes.personal(d,BOARD,PLACE);own.put("Times",list);LiteraryVignettes.save(d,BOARD,PLACE,own);
        return place;
    }

    /** In memory: where each course's drifting pads were last set, by base. */
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){SENT.clear();}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)forget(p);}
    /** A reader gone from the game: a run they were on is dropped, so the time they were away never counts; their best is kept. */
    public static void forget(ServerPlayer p){
        SENT.remove(p.getUUID());var own=own(p);if(!own.contains("StartAt"))return;
        own.remove("StartAt");own.remove("RankProgress");own.remove("Unranked");save(p,own);
    }

    /** What each reader's client was last told of the record, in memory. */
    static final Map<UUID,io.github.knaitoe.theoldesthouse.network.StarwardPayload> SENT=new HashMap<>();
    /** The record holder to a reader on the course when it changes or they come onto it; none once as they leave. */
    static void tell(ServerPlayer p){
        if(!inside(p)){if(SENT.remove(p.getUUID())!=null)io.github.knaitoe.theoldesthouse.network.HousePackets.send(p,io.github.knaitoe.theoldesthouse.network.StarwardPayload.NONE);return;}
        var now=record(LabyrinthData.get(p.server));
        if(!now.equals(SENT.put(p.getUUID(),now)))io.github.knaitoe.theoldesthouse.network.HousePackets.send(p,now);
    }
    /** The record: the board's first name and time, or none. */
    public static io.github.knaitoe.theoldesthouse.network.StarwardPayload record(LabyrinthData d){
        var board=board(d);return board.isEmpty()?io.github.knaitoe.theoldesthouse.network.StarwardPayload.NONE:new io.github.knaitoe.theoldesthouse.network.StarwardPayload(board.get(0).name(),board.get(0).ticks());
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        var moved=new java.util.HashSet<BlockPos>();
        for(var p:List.copyOf(e.getServer().getPlayerList().getPlayers()))tick(p,moved);
    }
    static void tick(ServerPlayer p,java.util.Set<BlockPos> moved){
        tell(p);
        if(!inside(p)){weigh(p,0);return;}
        weigh(p,GRAVITY);
        var b=LiteraryVignettes.base(p,PLACE);if(b==null)return;var l=p.serverLevel();
        if(moved.add(b))drift(l,b);
        var own=own(p);var r=p.position().subtract(Vec3.atLowerCornerOf(b));long now=l.getGameTime();
        for(var pad:StarwardCourse.pads(now))if(pad.holds(r)){if(!own.contains("PadY")||own.getInt("PadY")!=pad.y()){own.putInt("PadY",pad.y());save(p,own);}break;}
        double floor=own.contains("PadY")?Math.max(StarwardCourse.FALLEN,own.getInt("PadY")-StarwardCourse.DROP):StarwardCourse.FALLEN;
        if(r.y<floor){fell(p,b,own);return;}
        boolean running=own.contains("StartAt");
        // The clock starts as a reader goes off the ledge's far edge, and only there: never on the far deck after a finish.
        if(!running&&r.z<StarwardCourse.START.zN()-.3&&r.z>StarwardCourse.START.zN()-StarwardCourse.START_BAND&&r.y>StarwardCourse.START.y()-2){
            own.putLong("StartAt",now);own.putInt("RankProgress",0);own.putBoolean("Unranked",false);running=true;
            if(own.getInt("Checkpoint")>StarwardCourse.CHECKPOINTS.size())own.putInt("Checkpoint",0);save(p,own);
            l.playSound(null,p.blockPosition(),SoundEvents.NOTE_BLOCK_BELL.value(),SoundSource.PLAYERS,.6F,1.2F);
        }
        if(!running)return;
        int ticks=(int)(now-own.getLong("StartAt"));
        // Clipping is optional; visiting each section in order is not optional for a ranked time.
        if(p.isSpectator()||p.getAbilities().flying||p.isFallFlying()||p.isPassenger()){
            if(!own.getBoolean("Unranked")){own.putBoolean("Unranked",true);save(p,own);}
        }
        int progress=own.getInt("RankProgress");
        if(progress<StarwardCourse.CHECKPOINTS.size()&&StarwardCourse.CHECKPOINTS.get(progress).holds(r)){
            own.putInt("RankProgress",progress+1);save(p,own);
        }
        if(StarwardCourse.FINISH.holds(r)){finish(p,own,ticks);return;}
        if(now%2==0&&now>=own.getLong("QuietUntil")){
            int at=own.getInt("Checkpoint"),next=at;
            for(int i=at;i<StarwardCourse.CHECKPOINTS.size();i++)if(StarwardCourse.CHECKPOINTS.get(i).holds(r)){next=i+1;break;}
            p.displayClientMessage(Component.literal(StarwardTexts.running(ticks,at,StarwardCourse.CHECKPOINTS.size(),next>at)),true);
        }
    }
    /** Off the course: the line takes the reader back to the checkpoint they last clipped on at. The clock keeps running. */
    static void fell(ServerPlayer p,BlockPos b,CompoundTag own){
        int at=own.getInt("Checkpoint");setDown(p,b,StarwardCourse.spawn(at),180);p.fallDistance=0;
        var l=p.serverLevel();l.playSound(null,p.blockPosition(),SoundEvents.CHAIN_PLACE,SoundSource.PLAYERS,.9F,.8F);
        own.putInt("Falls",own.getInt("Falls")+1);own.putInt("PadY",(int)Math.floor(StarwardCourse.spawn(at).y)-1);quiet(p,own);save(p,own);
        p.displayClientMessage(Component.literal(StarwardTexts.FELL),true);
    }
    private static void title(ServerPlayer p,int ticks,String under){
        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(StarwardTexts.time(ticks))));p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(under)));
    }
    private static void setDown(ServerPlayer p,BlockPos b,Vec3 at,float yaw){
        p.teleportTo(p.serverLevel(),b.getX()+at.x,b.getY()+at.y,b.getZ()+at.z,yaw,p.getXRot());p.setDeltaMovement(Vec3.ZERO);
    }
    /** Over the line on the finish deck: the time, the reader's best, the board, and everyone on the course told. The time in the middle
     * of the reader's screen. A fall from the deck afterward brings them back to it. */
    static void finish(ServerPlayer p,CompoundTag own,int ticks){
        boolean ranked=ticks>0&&!own.getBoolean("Unranked")&&own.getInt("RankProgress")==StarwardCourse.CHECKPOINTS.size();
        own.remove("StartAt");own.remove("RankProgress");own.remove("Unranked");own.putInt("Runs",own.getInt("Runs")+1);own.putInt("Checkpoint",StarwardCourse.CHECKPOINTS.size()+1);
        if(!ranked){save(p,own);title(p,Math.max(0,ticks),StarwardTexts.subtitle(false,false,0,0));p.displayClientMessage(Component.literal("Finished in "+StarwardTexts.time(Math.max(0,ticks))+". Practice run; no time on the board."),false);return;}
        boolean best=!own.contains("Best")||ticks<own.getInt("Best");if(best)own.putInt("Best",ticks);
        save(p,own);var d=LabyrinthData.get(p.server);
        int place=post(d,p.getGameProfile().getName(),p.getUUID(),ticks);
        title(p,ticks,StarwardTexts.subtitle(true,best,own.getInt("Best"),place));
        var l=p.serverLevel();var c=p.position();
        l.playSound(null,p.blockPosition(),SoundEvents.PLAYER_LEVELUP,SoundSource.PLAYERS,.8F,1.1F);
        l.sendParticles(ParticleTypes.FIREWORK,c.x,c.y+1.2,c.z,40,.8,.6,.8,.08);l.sendParticles(ParticleTypes.END_ROD,c.x,c.y+1.5,c.z,20,1,.8,1,.02);
        p.displayClientMessage(Component.literal(StarwardTexts.finished(ticks,best,own.getInt("Best"),place)),false);
        for(var q:l.players())if(q!=p&&inside(q))q.displayClientMessage(Component.literal(StarwardTexts.other(p.getGameProfile().getName(),ticks,place)),false);
    }

    /** The drifting pads moved to where the clock puts them, and anyone standing on one carried with it. */
    static void drift(ServerLevel l,BlockPos b){
        int n=StarwardCourse.DRIFTING_Z.length;long now=l.getGameTime();
        for(int i=0;i<n;i++){
            // Read the actual saved blocks rather than a process-local cache, which may outlive a rebuilt course.
            int west=StarwardCourse.DRIFT_WEST,end=west+StarwardCourse.DRIFT_SPAN+1,z0=StarwardCourse.DRIFTING_Z[i],old=Integer.MIN_VALUE;
            boolean loaded=true;
            for(int px=west;px<=end;px++)for(int z=z0-1;z<=z0;z++)if(!Chunks.here(l,b.offset(px,StarwardCourse.DRIFTING_Y,z)))loaded=false;
            if(!loaded)continue;
            for(int px=west;px<=end;px++)if(l.getBlockState(b.offset(px,StarwardCourse.DRIFTING_Y,z0)).is(StarwardCourse.wreckage(i))){old=px;break;}
            int x=StarwardCourse.driftX(i,now);if(x==old)continue;
            var pad=StarwardCourse.drifting(i,now);
            // New solid cells must be empty; a blocked pad waits rather than forming around anyone.
            boolean blocked=false;
            for(int px=pad.x0();px<=pad.x1();px++)for(int z=pad.zN();z<=pad.zS();z++)
                if(Occupancy.anyone(l,b.offset(px,pad.y(),z)))blocked=true;
            if(blocked)continue;
            if(old==Integer.MIN_VALUE){StarwardCourse.placeDrifting(l,b,pad);continue;}
            var was=pad.withX(old);int dx=x-old;
            var riders=new ArrayList<ServerPlayer>();
            for(var q:l.players()){var r=q.position().subtract(Vec3.atLowerCornerOf(b));if(was.holds(r)&&r.y<=was.y()+1.3&&r.y>=was.y()+.9&&q.getDeltaMovement().y<=.05&&!q.isSpectator())riders.add(q);}
            for(var q:riders)if(!l.noCollision(q,q.getBoundingBox().move(dx,0,0))){blocked=true;break;}
            if(blocked)continue;
            for(int px=was.x0();px<=was.x1();px++)for(int z=was.zN();z<=was.zS();z++)l.setBlock(b.offset(px,was.y(),z),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),3);
            StarwardCourse.placeDrifting(l,b,pad);
            // A puff off its trailing edge, as from a thruster, shows which way it is going.
            double trail=dx>0?pad.x0()-.1:pad.x1()+1.1;
            l.sendParticles(ParticleTypes.POOF,b.getX()+trail,b.getY()+pad.y()+.5,b.getZ()+pad.zN()+1,4,.05,.15,.4,.01);
            // 0.4.826: moved by a block, and nothing else said: the look, the run and the jump they have begun are the reader's own.
            for(var q:riders)q.teleportRelative(dx,0,0);
        }
    }

    /** Nothing hurts on the course; only a kill command reaches a reader there. */
    @SubscribeEvent public static void hurt(LivingIncomingDamageEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&!e.getSource().is(DamageTypes.GENERIC_KILL)&&inside(p))e.setCanceled(true);
    }
    /** The suit's weight on a reader, or off them (0). */
    static void weigh(ServerPlayer p,double gravity){modifier(p,Attributes.GRAVITY,GRAVITY_ID,gravity);modifier(p,Attributes.JUMP_STRENGTH,JUMP_ID,gravity==0?0:JUMP);}
    private static void modifier(ServerPlayer p,Holder<Attribute> attribute,ResourceLocation id,double value){
        var a=p.getAttribute(attribute);if(a==null)return;var old=a.getModifier(id);
        if(value==0){if(old!=null)a.removeModifier(id);return;}
        if(old!=null&&Math.abs(old.amount()-value)<1e-6)return;
        if(old!=null)a.removeModifier(id);
        a.addTransientModifier(new AttributeModifier(id,value,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
}
