package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.network.HouseFadePayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.817, After the People Lights Have Gone Off, the reader as Mark (docs/PEOPLE_LIGHTS_0_4_817.md; the design in
 * docs/superpowers/specs/2026-12-12-people-lights-rework-design.md), after the title story of Stephen Graham Jones's collection. The
 * houseguest's evening of 0.4.253 is gone. The reader walks in off the drive to a house still unfinished, with the loft open over the
 * foyer and a mattress on its boards, and sleeps there as Mark, on the left; Kelly goes over the edge in the night and the reader is
 * counted on how long they took to reach the stair. Two days and two nights follow in the finished house: the first pull heard from
 * the desk, the night round and the bite, Stan's check under the coffee pot, the lip of the stair and the spare chair, lemonade and tea
 * dropping into sawdust, the door that is shut or is not. It ends sold (the phone, Stan's truck, the house lit and empty behind) or
 * stayed (the garage's back door, reached on hands). Every small thing the reader did or did not do is counted and said back in the
 * account.
 * <p>
 * The evening belongs to the house (its base): readers who come in together spend it together, the first through the front door as
 * Mark and the rest as companions, each with their own record; a reader on their own has their own copy (SceneInstances). It starts
 * again from the beginning when nobody has been in it for five seconds. Nothing in it can kill: the bite takes one heart, and a fall
 * inside the house none. Sleep is a forced pose and a held body, not a bed, because the loft has no bed and several readers share one
 * mattress; the house is rebuilt while the screen is dark.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class PeopleLights {
    private PeopleLights(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.PEOPLE_LIGHTS;
    /** The cast, on stranger phases: Kelly (standing, in her chair, on the floor, pulling herself along asleep, in bed), Mark (kept in the catalog for the stair company; never spawned here), Stan, and the likeness. */
    public static final int KELLY=57,KELLY_CHAIR=58,KELLY_FLOOR=59,KELLY_DRAG=60,MARK=61,STAN=62,LIKENESS=63,KELLY_BED=64;
    public static boolean kelly(int phase){return phase==KELLY||phase==KELLY_CHAIR||phase==KELLY_FLOOR||phase==KELLY_DRAG||phase==LIKENESS||phase==KELLY_BED;}
    public static boolean inChair(int phase){return phase==KELLY_CHAIR;}
    public static boolean onFloor(int phase){return phase==KELLY_FLOOR;}
    public static boolean dragging(int phase){return phase==KELLY_DRAG;}
    public static boolean inBed(int phase){return phase==KELLY_BED;}
    public static boolean cast(int phase){return phase>=KELLY&&phase<=KELLY_BED;}
    /** The story's stages. */
    public static final int WALK_IN=0,PROLOGUE=1,MORNING_AFTER=2,FIRST_DAY=3,FIRST_NIGHT=4,STAN_MORNING=5,SECOND_DAY=6,LAST_EVENING=7,LAST_NIGHT=8,LAST_MORNING=9,SOLD_MORNING=10,OVER=11;
    public static final int EMPTY_RESET=100;
    /** Ticks: each timed sleep; Stan after the waking; a beat's default timeout; lunch; the first pull; the night round; the lip; the sick spell; the likeness; the door cue; the closing lines; the backward walk. */
    public static final int DARK=200,STAN_COMES=1800,BEAT=2400,LUNCH_WAIT=3600,FIRST_PULL_AFTER=600,ROUND_LENGTH=3400,LIP_PUSHES=3,NAUSEA=100,LOOKED_UP_SHOWN=20,DOOR_CUE_AFTER=400,CLOSING_GAP=40,BACKWARD_WALK=60;
    /** The straw's fall from the loft to the splash; how long a reader lies on their belly after it; how far back the loft counts as "within reach of the edge". */
    static final int STRAW_FALL=20,BELLY_DOWN=40;static final double EDGE_REACH=3.5;
    static Vec3 v(double x,double y,double z){return new Vec3(x,y,z);}
    static final ResourceLocation HELD=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"people_held");

    /** One house's story. */
    static final class Evening {
        final BlockPos base;long tick;int since,stage=WALK_IN,empty,pushes;
        @Nullable UUID kelly,stan,likeness,deer,mark;
        long wokeAt,stanAt,splashAt,wakeAt,darkAt;
        boolean bucketSet,pulled,runnerRolled,lainDown,doorShut,sold,wokeFalling,antsSaid,stanThere;
        @Nullable Runnable whenDark,afterWake;
        final Set<UUID> knelt=new HashSet<>();
        final List<Vec3> path=new ArrayList<>();int pathAt,stuck;@Nullable UUID walker;
        Evening(BlockPos b){base=b;}
    }
    private static final Map<Long,Evening> HOUSES=new HashMap<>();
    /** Readers asleep, by the server tick they wake at; readers on their bellies after a straw; the last tick each reader stood on the loft; readers crawling out. */
    private static final Map<UUID,Long> SLEEPERS=new HashMap<>(),BELLY=new HashMap<>(),LAST_LOFT=new HashMap<>(),CRAWLERS=new HashMap<>();
    public static void clearAll(){HOUSES.clear();SLEEPERS.clear();BELLY.clear();LAST_LOFT.clear();CRAWLERS.clear();}

    // ------------------------------------------------------------------------------------------------ for tests
    @Nullable static Evening evening(BlockPos b){return HOUSES.get(b.asLong());}
    public static int stage(BlockPos b){var e=evening(b);return e==null?-1:e.stage;}
    @Nullable public static UUID mark(BlockPos b){var e=evening(b);return e==null?null:e.mark;}
    @Nullable public static LiteraryActor kellyActor(ServerLevel l,BlockPos b){var e=evening(b);return e==null?null:actor(l,e.kelly);}
    @Nullable public static LiteraryActor stanActor(ServerLevel l,BlockPos b){var e=evening(b);return e==null?null:actor(l,e.stan);}
    @Nullable public static LiteraryActor likenessActor(ServerLevel l,BlockPos b){var e=evening(b);return e==null?null:actor(l,e.likeness);}
    /** For tests: moves the story on to a stage as if its conditions had been met, waking anyone asleep first. */
    public static void advance(ServerLevel l,BlockPos b,int to){var e=evening(b);if(e==null)return;wakeAll(l,e);e.afterWake=null;e.whenDark=null;while(e.stage<to)next(l,e,e.stage+1);}
    /** For tests: the story's clock run on, so timeouts fire. */
    public static void skip(BlockPos b,int ticks){var e=evening(b);if(e==null)return;e.since+=ticks;e.tick+=ticks;}
    public static boolean asleep(ServerPlayer p){return SLEEPERS.containsKey(p.getUUID());}
    public static boolean crawling(ServerPlayer p){return CRAWLERS.containsKey(p.getUUID());}

    // ------------------------------------------------------------------------------------------------ speech
    static CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);}
    static void save(ServerPlayer p,CompoundTag own){LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),PLACE,own);}
    static Vec3 rel(Vec3 at,BlockPos b){return at.subtract(b.getX(),b.getY(),b.getZ());}
    static void cue(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}
    /** Speech stays in chat: who said it, then what they said. */
    static Component line(String who,String said){return Component.literal(who+": ").withStyle(ChatFormatting.GRAY).append(Component.literal(said).withStyle(ChatFormatting.WHITE));}
    static Component narration(String what){return Component.literal(what).withStyle(ChatFormatting.DARK_GRAY,ChatFormatting.ITALIC);}
    static void say(ServerLevel l,Evening e,String who,String said){for(var r:readers(l,e.base))r.sendSystemMessage(line(who,said));}
    static void note(ServerLevel l,Evening e,String what){for(var r:readers(l,e.base))r.sendSystemMessage(narration(what));}
    static void note(ServerPlayer p,String what){p.sendSystemMessage(narration(what));}
    static void each(ServerLevel l,Evening e,java.util.function.Consumer<ServerPlayer> act){for(var r:readers(l,e.base))act.accept(r);}
    /** Sets a fact in the reader's record. */
    static void flag(ServerPlayer p,String key){var own=own(p);if(own.getBoolean("Completed"))return;own.putBoolean(key,true);save(p,own);}
    static void flagMark(ServerLevel l,Evening e,String key){var m=mark(l,e);if(m!=null)flag(m,key);}
    /** Marks a fact for every reader in the house who witnessed it, in their own record. */
    static void witnessed(ServerLevel l,Evening e,String key){for(var r:readers(l,e.base))flag(r,key);}
    @Nullable static ServerPlayer mark(ServerLevel l,Evening e){if(e.mark==null)return null;var p=l.getServer().getPlayerList().getPlayer(e.mark);return p!=null&&p.isAlive()?p:null;}
    static boolean isMark(ServerPlayer p,Evening e){return p.getUUID().equals(e.mark);}
    static void sound(ServerLevel l,BlockPos b,Vec3 at,SoundEvent s,float volume){l.playSound(null,b.getX()+at.x,b.getY()+at.y,b.getZ()+at.z,s,SoundSource.NEUTRAL,volume,1F);}

    // ------------------------------------------------------------------------------------------------ the cast
    @Nullable static LiteraryActor actor(ServerLevel l,@Nullable UUID id){if(id==null)return null;var e=l.getEntity(id);return e instanceof LiteraryActor a&&a.isAlive()?a:null;}
    @Nullable static LiteraryActor spawn(ServerLevel l,BlockPos b,int phase,Vec3 at,float yaw){
        var a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;
        a.bind(PLACE,null);a.appearance(LiteraryActor.STRANGER,phase);a.moveTo(b.getX()+at.x,b.getY()+at.y,b.getZ()+at.z,yaw,0);a.setYHeadRot(yaw);a.setYBodyRot(yaw);
        return l.addFreshEntity(a)?a:null;
    }
    static AABB lot(BlockPos b){return new AABB(b.offset(-16,-3,-31)).minmax(new AABB(b.offset(18,16,1)));}
    static void clearActors(ServerLevel l,BlockPos b){for(var a:l.getEntitiesOfClass(LiteraryActor.class,lot(b),a->a.role()==LiteraryActor.STRANGER&&cast(a.phase())))a.discard();}
    static Vec3 at(BlockPos p){return Vec3.atBottomCenterOf(p);}
    static void place(LiteraryActor a,BlockPos b,Vec3 rel,float yaw){a.moveTo(b.getX()+rel.x,b.getY()+rel.y,b.getZ()+rel.z,yaw,0);a.setYHeadRot(yaw);a.setYBodyRot(yaw);a.setDeltaMovement(Vec3.ZERO);}
    static void seat(LiteraryActor a,BlockPos b,BlockPos at,Direction facing){place(a,b,at(at),facing.toYRot());}
    static List<ServerPlayer> readers(ServerLevel l,BlockPos b){
        var out=new ArrayList<ServerPlayer>();
        for(var p:l.players())if(!p.isSpectator()&&p.isAlive()&&LiteraryVignettes.current(p)==PLACE&&b.equals(LiteraryVignettes.base(p,PLACE))&&PeopleLightsSite.inside(rel(p.position(),b)))out.add(p);
        return out;
    }
    @Nullable static ServerPlayer closest(ServerLevel l,BlockPos b,Vec3 from){ServerPlayer best=null;double d=Double.MAX_VALUE;for(var r:readers(l,b)){double dd=r.position().distanceToSqr(from);if(dd<d){d=dd;best=r;}}return best;}
    static boolean watched(ServerLevel l,BlockPos b,LiteraryActor a){for(var r:readers(l,b))if(r.hasLineOfSight(a))return true;return false;}
    /** One step of an actor along a list of positions (relative to the base); true when the last is reached. Unwatched, a stuck walker is set on at the next position. */
    static boolean follow(ServerLevel l,Evening e,LiteraryActor a,List<Vec3> route,double speed){
        if(!a.getUUID().equals(e.walker)||e.path!=route&&!e.path.equals(route)){e.walker=a.getUUID();e.path.clear();e.path.addAll(route);e.pathAt=0;e.stuck=0;}
        if(e.pathAt>=e.path.size())return true;
        var target=e.path.get(e.pathAt);var to=new Vec3(e.base.getX()+target.x,e.base.getY()+target.y,e.base.getZ()+target.z);
        var before=a.position();
        if(SceneFootpaths.walk(a,to,speed)){e.pathAt++;e.stuck=0;return e.pathAt>=e.path.size();}
        if(a.position().distanceToSqr(before)<1e-4){if(++e.stuck>80&&!watched(l,e.base,a)){a.moveTo(to.x,to.y,to.z,a.getYRot(),0);e.pathAt++;e.stuck=0;}}else e.stuck=0;
        return false;
    }
    static void stopWalking(Evening e){e.walker=null;e.path.clear();e.pathAt=0;}

    // ------------------------------------------------------------------------------------------------ the chair's sound on each floor
    @Nullable static SoundEvent wheels(PeopleLightsSite.Floor floor){
        return switch(floor){case TILE->PeopleLightsRegistry.WHEELS_TILE.get();case WOOD->PeopleLightsRegistry.WHEELS_WOOD.get();case KITCHEN->PeopleLightsRegistry.WHEELS_KITCHEN.get();case RUNNER->PeopleLightsRegistry.WHEELS_RUNNER.get();default->null;};
    }
    static void wheelSound(ServerLevel l,Evening e,LiteraryActor k,Vec3 before){
        if(k.position().distanceToSqr(before)<1e-4||e.tick%10!=0)return;
        var floor=PeopleLightsSite.floor(l,e.base,rel(k.position(),e.base));var sound=wheels(floor);
        if(sound!=null)l.playSound(null,k.getX(),k.getY(),k.getZ(),sound,SoundSource.NEUTRAL,floor==PeopleLightsSite.Floor.RUNNER?.25F:.8F,1F);
    }

    // ------------------------------------------------------------------------------------------------ sleep
    /** A reader held still: no walking, no jumping, and the pose given. */
    static void hold(ServerPlayer p,@Nullable Pose pose){
        for(var attribute:List.of(Attributes.MOVEMENT_SPEED,Attributes.JUMP_STRENGTH)){var a=p.getAttribute(attribute);if(a==null)continue;a.removeModifier(HELD);if(pose!=null)a.addTransientModifier(new AttributeModifier(HELD,-1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));}
        p.setForcedPose(pose);if(pose==null)p.setPose(Pose.STANDING);p.refreshDimensions();
    }
    /**
     * Everyone in the house lies down where they are told, side by side, and the screen goes dark; the house may be rebuilt halfway
     * through, while nobody can see, and whatever follows the waking runs when the last of them is up.
     */
    static void sleepAll(ServerLevel l,Evening e,Vec3 at,int ticks,Runnable whenDark){
        long now=l.getServer().getTickCount();int i=0;
        for(var r:readers(l,e.base)){
            var to=at.add(0,0,.3*i++);r.teleportTo(l,e.base.getX()+to.x,e.base.getY()+to.y,e.base.getZ()+to.z,180,0);r.setDeltaMovement(Vec3.ZERO);
            if(r.getVehicle() instanceof PeopleLightsChair c)c.stand(r);
            BELLY.remove(r.getUUID());hold(r,Pose.SLEEPING);HousePackets.send(r,new HouseFadePayload(20,Math.max(0,ticks-40),40));SLEEPERS.put(r.getUUID(),now+ticks);
        }
        e.darkAt=e.tick+ticks/2;e.whenDark=whenDark;e.wakeAt=e.tick+ticks;
    }
    static void wake(ServerPlayer p){if(SLEEPERS.remove(p.getUUID())!=null)hold(p,null);}
    static void wakeAll(ServerLevel l,Evening e){for(var r:readers(l,e.base))wake(r);e.wakeAt=0;}

    // ------------------------------------------------------------------------------------------------ the fall
    /** Nobody is hurt falling inside this house; going over the loft's open edge in the prologue is Kelly's fall, lived, and counted once. */
    @SubscribeEvent public static void fall(LivingFallEvent event){
        if(!(event.getEntity() instanceof ServerPlayer p)||LiteraryVignettes.current(p)!=PLACE)return;
        var b=LiteraryVignettes.base(p,PLACE);if(b==null||!PeopleLightsSite.inHouse(rel(p.position(),b)))return;
        event.setDamageMultiplier(0);
    }
    /** The edge, by position: a reader who stood on the loft a moment ago and is now on the foyer floor went over it. */
    static void overTheEdge(ServerPlayer p,Vec3 r,Evening e){
        var l=p.serverLevel();
        if(PeopleLightsSite.onLoft(r)){LAST_LOFT.put(p.getUUID(),e.tick);return;}
        var last=LAST_LOFT.get(p.getUUID());if(last==null)return;
        if(e.tick-last>60){LAST_LOFT.remove(p.getUUID());return;}
        if(r.y<1&&PeopleLightsSite.underWell(r)&&p.onGround()){LAST_LOFT.remove(p.getUUID());
            if(e.stage==PROLOGUE){note(p,PeopleLightsTexts.N_NOT_HOW);say(l,e,"Kelly",PeopleLightsTexts.K_RAILING_FIRST);flag(p,"WentOverTheEdge");}}
    }

    // ------------------------------------------------------------------------------------------------ arrival
    public static void arrive(ServerPlayer p,BlockPos b,CompoundTag own){cue(p,own.getBoolean("Completed")?PeopleLightsTexts.AFTER:PeopleLightsTexts.HINT);}

    // ------------------------------------------------------------------------------------------------ the stages
    static void next(ServerLevel l,Evening e,int to){
        e.stage=to;e.since=0;stopWalking(e);
        var b=e.base;var k=actor(l,e.kelly);
        switch(to){
            case PROLOGUE->{if(k==null){k=spawn(l,b,KELLY_BED,v(1.5,PeopleLightsSite.LOFT,-13.5),90);if(k!=null)e.kelly=k.getUUID();}}
            case MORNING_AFTER->{e.wokeAt=e.tick;PeopleLightsSite.bucket(l,b,2);PeopleLightsSite.lights(l,b,true);
                if(k!=null){k.appearance(LiteraryActor.STRANGER,KELLY_FLOOR);place(k,b,at(PeopleLightsSite.FELL),0);}}
            default->{}
        }
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var server=event.getServer();var seen=new HashSet<Long>();long now=server.getTickCount();
        for(var p:server.getPlayerList().getPlayers()){
            var until=SLEEPERS.get(p.getUUID());if(until!=null&&now>=until)wake(p);
            var belly=BELLY.get(p.getUUID());if(belly!=null&&now>=belly){BELLY.remove(p.getUUID());if(p.getForcedPose()==Pose.SWIMMING){p.setForcedPose(null);p.refreshDimensions();}}
            if(p.isSpectator()||!p.isAlive()||LiteraryVignettes.current(p)!=PLACE)continue;
            var b=LiteraryVignettes.base(p,PLACE);if(b==null||!PeopleLightsSite.inside(rel(p.position(),b)))continue;
            var e=HOUSES.computeIfAbsent(b.asLong(),k->new Evening(b));
            if(seen.add(b.asLong()))step(p.serverLevel(),e);
            reader(p,b,own(p),e);
        }
        for(var it=HOUSES.values().iterator();it.hasNext();){var e=it.next();if(seen.contains(e.base.asLong())){e.empty=0;continue;}
            if(++e.empty>=EMPTY_RESET){var l=server.getLevel(NovelRooms.dimension(PLACE));if(l!=null&&l.isLoaded(e.base)){clearActors(l,e.base);PeopleLightsSite.reset(l,e.base);}it.remove();}}
    }
    /** A reader who logs out is left with nothing forced on them. */
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        wake(p);LAST_LOFT.remove(p.getUUID());
        if(BELLY.remove(p.getUUID())!=null||CRAWLERS.remove(p.getUUID())!=null){if(p.getForcedPose()==Pose.SWIMMING)p.setForcedPose(null);p.refreshDimensions();}
        if(p.getVehicle() instanceof PeopleLightsChair c)c.stand(p);
    }

    static void step(ServerLevel l,Evening e){
        var b=e.base;
        if(e.tick==0){clearActors(l,b);PeopleLightsSite.unfinish(l,b);PeopleLightsSite.lights(l,b,false);}
        e.tick++;e.since++;
        if(e.whenDark!=null&&e.tick>=e.darkAt){var r=e.whenDark;e.whenDark=null;r.run();}
        if(e.wakeAt>0&&e.tick>=e.wakeAt){wakeAll(l,e);var r=e.afterWake;e.afterWake=null;if(r!=null)r.run();}
        if(e.splashAt>0&&e.tick>=e.splashAt){e.splashAt=0;sound(l,b,v(.5,0,-7.5),PeopleLightsRegistry.SPLASH.get(),.8F);}
        var k=actor(l,e.kelly);
        switch(e.stage){
            case PROLOGUE->prologue(l,e,k);
            case MORNING_AFTER->morningAfter(l,e,k);
            default->{}
        }
    }

    /** The first night: Kelly in the bed, giggling at the ants; the bucket to set; the mattress once it is. */
    static void prologue(ServerLevel l,Evening e,@Nullable LiteraryActor k){
        if(e.wakeAt>0)return;
        if(k!=null&&e.since%200==100)l.playSound(null,k.getX(),k.getY(),k.getZ(),PeopleLightsRegistry.GIGGLE.get(),SoundSource.NEUTRAL,.6F,1F);
        if(!e.bucketSet&&e.since%600==599)each(l,e,r->cue(r,PeopleLightsTexts.C_BUCKET));
    }
    /** The morning after: the squirrel, the stair counted, Stan through the front door, the hospital a dark. */
    static void morningAfter(ServerLevel l,Evening e,@Nullable LiteraryActor k){
        var b=e.base;if(e.wakeAt>0)return;
        var s=actor(l,e.stan);
        if(s==null&&!e.stanThere){
            if(e.since%60==30)sound(l,b,at(PeopleLightsSite.FELL),PeopleLightsRegistry.SQUIRREL.get(),.5F);
            if(e.since>=STAN_COMES){PeopleLightsSite.door(l,b,0,0,-4,Blocks.SPRUCE_DOOR,Direction.SOUTH,true);s=spawn(l,b,STAN,v(.5,0,-3.5),180);if(s!=null){e.stan=s.getUUID();e.stanAt=e.tick;}}
            return;
        }
        if(s!=null&&!e.stanThere){
            boolean there=follow(l,e,s,List.of(v(.5,0,-5.5),v(-.5,0,-7.5)),.12);
            if(!there&&e.tick-e.stanAt>200){place(s,b,v(-.5,0,-7.5),0);there=true;}
            if(there){e.stanThere=true;e.stanAt=e.tick;stopWalking(e);PeopleLightsSite.door(l,b,0,0,-4,Blocks.SPRUCE_DOOR,Direction.SOUTH,false);
                if(k!=null)SceneFootpaths.face(s,k.position(),180);
                note(l,e,PeopleLightsTexts.N_STAN_WORKS);
                var m=mark(l,e);if(m!=null){var own=own(m);if(own.getInt("GotUpAfter")==-1){own.putInt("GotUpAfter",STAN_COMES/20);save(m,own);note(m,PeopleLightsTexts.N_WHERE_I_WAS);}}}
            return;
        }
        if(e.stanThere&&e.tick-e.stanAt==100){
            note(l,e,PeopleLightsTexts.N_WHY_UP_THERE);note(l,e,PeopleLightsTexts.N_FINISHED);
            sleepAll(l,e,v(.5,0,-6.5),DARK,()->{clearActors(l,b);e.kelly=null;e.stan=null;PeopleLightsSite.finish(l,b);PeopleLightsSite.lights(l,b,true);});
            e.afterWake=()->next(l,e,FIRST_DAY);
        }
    }

    // ------------------------------------------------------------------------------------------------ each reader
    static void reader(ServerPlayer p,BlockPos b,CompoundTag own,Evening e){
        var r=rel(p.position(),b);var l=p.serverLevel();
        if(own.getBoolean("Completed"))return;
        overTheEdge(p,r,e);
        switch(e.stage){
            case WALK_IN->{
                if(!e.wokeFalling&&r.z<-.5&&r.z>-3.5){e.wokeFalling=true;note(l,e,PeopleLightsTexts.N_WOKE_FALLING);each(l,e,x->cue(x,PeopleLightsTexts.C_GO_IN));}
                if(PeopleLightsSite.inHouse(r)){
                    if(e.mark==null){e.mark=p.getUUID();own.putString("Role","mark");}else if(!isMark(p,e)&&!own.contains("Role"))own.putString("Role","companion");
                    if(!own.contains("GotUpAfter"))own.putInt("GotUpAfter",-1);save(p,own);
                    next(l,e,PROLOGUE);
                }
            }
            case PROLOGUE->{if(!own.contains("Role")){own.putString("Role","companion");own.putInt("GotUpAfter",-1);save(p,own);}}
            case MORNING_AFTER->{
                if(e.wakeAt>0)return;
                if(!own.contains("Role")){own.putString("Role","companion");own.putInt("GotUpAfter",-1);save(p,own);}
                if(own.getInt("GotUpAfter")==-1&&PeopleLightsSite.onStair(r)){own.putInt("GotUpAfter",(int)((e.tick-e.wokeAt)/20));save(p,own);note(p,PeopleLightsTexts.N_THREE_SECONDS);}
                if(p.isCrouching()&&!e.knelt.contains(p.getUUID())&&r.distanceToSqr(at(PeopleLightsSite.FELL))<4){e.knelt.add(p.getUUID());note(p,PeopleLightsTexts.N_KNELT);}
            }
            default->{if(!own.contains("Role")){own.putString("Role","companion");own.putInt("GotUpAfter",-1);save(p,own);}}
        }
    }

    // ------------------------------------------------------------------------------------------------ what can be clicked
    public static boolean click(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own){
        save(p,own);boolean handled=clicked(p,b,rel,own(p));
        var fresh=own(p);for(var key:List.copyOf(own.getAllKeys()))own.remove(key);own.merge(fresh);
        return handled;
    }
    static boolean clicked(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own){
        var l=p.serverLevel();var e=evening(b);if(e==null||own.getBoolean("Completed"))return false;
        var s=l.getBlockState(b.offset(rel));var kind=PeopleLightsBlock.kind(s);if(kind==null)return false;
        var r=rel(p.position(),b);var edge=at(PeopleLightsSite.BUCKET_EDGE);
        switch(kind){
            case CUP->{
                if(e.stage!=PROLOGUE)return false;
                if(!PeopleLightsSite.onLoft(r)||r.distanceTo(edge)>EDGE_REACH){cue(p,PeopleLightsTexts.C_CLOSER);return true;}
                l.setBlock(b.offset(rel),Blocks.AIR.defaultBlockState(),3);sound(l,b,edge,PeopleLightsRegistry.STRAW_DROP.get(),.7F);e.splashAt=e.tick+STRAW_FALL;
                if(!e.antsSaid){e.antsSaid=true;say(l,e,"Kelly",PeopleLightsTexts.K_ANTS);}
                flag(p,"DroppedStraws");
                p.setForcedPose(Pose.SWIMMING);p.setPose(Pose.SWIMMING);p.refreshDimensions();BELLY.put(p.getUUID(),l.getServer().getTickCount()+(long)BELLY_DOWN);
                return true;
            }
            case BUCKET->{
                if(e.stage!=PROLOGUE||PeopleLightsSite.bucketStage(l,b)!=0)return false;
                if(!PeopleLightsSite.onLoft(r)||r.distanceTo(edge)>EDGE_REACH){cue(p,PeopleLightsTexts.C_BUCKET);return true;}
                PeopleLightsSite.bucket(l,b,1);sound(l,b,edge,PeopleLightsRegistry.BUCKET.get(),.8F);note(p,PeopleLightsTexts.N_RATTLE);e.bucketSet=true;witnessed(l,e,"SetTheBucket");
                return true;
            }
            case MATTRESS->{
                if(e.stage!=PROLOGUE||e.wakeAt>0)return false;
                if(!e.bucketSet){say(l,e,"Kelly",PeopleLightsTexts.K_RAILING_FIRST);return true;}
                note(l,e,PeopleLightsTexts.N_TOWNHOUSE);note(l,e,PeopleLightsTexts.N_NO_EXCUSE);
                sleepAll(l,e,v(.5,PeopleLightsSite.LOFT,-14.5),DARK,()->{});e.afterWake=()->next(l,e,MORNING_AFTER);
                return true;
            }
            default->{return false;}
        }
    }
    /** A right-click on one of the household (the actor). */
    public static boolean talk(ServerPlayer p,LiteraryActor a){
        var b=LiteraryVignettes.base(p,PLACE);if(b==null)return false;var e=evening(b);if(e==null)return false;var own=own(p);if(own.getBoolean("Completed"))return false;
        if(a.getUUID().equals(e.kelly))kellyMenu(p,b,own,e,a);
        else if(a.getUUID().equals(e.stan))stanMenu(p,b,own,e);
        else if(a.getUUID().equals(e.likeness)){if(isMark(p,e))cue(p,PeopleLightsTexts.C_NOBODY);else{flag(p,"SawTheOther");cue(p,PeopleLightsTexts.C_RIGHT_THERE);}}
        else return false;
        return true;
    }
    static ItemStack icon(net.minecraft.world.item.Item item,String label){return LiteraryChoiceMenu.icon(item,label);}
    /** What can be said to Kelly, by stage: filled in with the days. */
    static void kellyMenu(ServerPlayer p,BlockPos b,CompoundTag own,Evening e,LiteraryActor k){}
    /** What can be said to Stan: filled in with his morning. */
    static void stanMenu(ServerPlayer p,BlockPos b,CompoundTag own,Evening e){}

    // ------------------------------------------------------------------------------------------------ the ending
    static void readyAll(ServerLevel l,Evening e,String outcome){
        for(var r:readers(l,e.base)){var own=own(r);if(own.getBoolean("Completed"))continue;own.putBoolean("Ready",true);own.putString("Outcome",outcome);own.putInt("Beat",own.getInt("Visit"));complete(r,own);save(r,own);}
    }
    /** The ending: the account in the reader's hand, and their Witness line; nothing forced on them stays. */
    public static void complete(ServerPlayer p,CompoundTag own){
        if(own.getBoolean("Completed")||!own.getBoolean("Ready"))return;
        if(p.getVehicle() instanceof PeopleLightsChair c)c.stand(p);
        if(CRAWLERS.remove(p.getUUID())!=null&&p.getForcedPose()==Pose.SWIMMING){p.setForcedPose(null);p.refreshDimensions();}
        var book=LiteraryTexts.ending(p.getGameProfile().getName(),PLACE,own);if(!p.getInventory().add(book))p.drop(book,false);
        var story=WitnessAccount.Story.of(PLACE.id());if(story!=null)WitnessAccount.resolve(p,story,own.getString("Outcome"));
        own.putBoolean("Completed",true);LabyrinthData.get(p.server).setCompleted(PLACE.id(),true);
        cue(p,PeopleLightsTexts.ended(own.getString("Outcome")));
    }
}
