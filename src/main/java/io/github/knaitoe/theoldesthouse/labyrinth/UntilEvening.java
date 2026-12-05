package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.network.LowryRidePayload;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 0.4.770, Until Evening (docs/UNTIL_EVENING_0_4_770.md, from docs/UNTIL_EVENING_PROPOSAL.md, approved December 5): a night coach on a
 * prairie highway in a blizzard, and Lowry Transfer, where it stops for good. This part: the place, built whole, the ride in with its stop
 * at the kiosk, and the step down at the bay. One copy holds a party of one to six. Not dealt until the story can be finished.
 * <p>
 * The ride (LowryRide): the coach stands still three times over (LowrySite R, K and B); the road goes by on each reader's screen, and
 * when the snow is white the readers aboard one are moved into the next, where they stood, facing as they faced. Each copy keeps its leg,
 * when the leg began and when K's door shut, in memory and in the House's saved state, so a ride outlasts a restart.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class UntilEvening {
    private UntilEvening(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.UNTIL_EVENING;
    /** The proposal's party: one reader can do all of it; six fit the coach and the camps. */
    public static final int MIN_PARTY=1,MAX_PARTY=6;
    /** How long a copy with nobody in it is kept before it is let go. */
    static final int EMPTY_RESET=200;
    /** Where the copies' rides are saved, by base. */
    static final String STATE="until_evening_ride";
    /** Where a reader who has not yet been aboard stands, from the coach's origin: the House's door's first step in. */
    static final Vec3 FIRST_STEP=new Vec3(.5,0,-3);

    static final class Run {
        final BlockPos base;final long id;long tick,now;int empty;
        /** The readers this copy keeps a place for. */
        final Set<UUID> roll=new LinkedHashSet<>();
        LowryRide.Leg leg=LowryRide.Leg.TO_KIOSK;long legStart,doorShutAt=-1;
        /** Where each reader last stood aboard, from the origin of the coach they were in. */
        final Map<UUID,Vec3> at=new HashMap<>();
        /** Whether K's and B's front doors stand open, as this copy last set them. */
        boolean kioskOpen,bayOpen;
        Run(BlockPos b,long id){base=b;this.id=id;legStart=id;now=id;}
        int t(long now){return (int)Math.max(0,Math.min(Integer.MAX_VALUE,now-legStart));}
        int sinceShut(long now){return doorShutAt<0?-1:(int)Math.min(Integer.MAX_VALUE,now-doorShutAt);}
    }
    private static final Map<Long,Run> RUNS=new HashMap<>();
    @Nullable static Run run(BlockPos b){return RUNS.get(b.asLong());}
    /** Whether this place has anything going on in memory; a reader who logs back in where it has not arrives again. */
    public static boolean running(BlockPos b){return RUNS.containsKey(b.asLong());}
    public static void clearAll(){RUNS.clear();}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){clearAll();}

    /** Not dealt in part 1 (docs/VIGNETTE_RELEASE_CHECKLIST.md: a place built in parts stays out of dealing until its account exists). */
    public static boolean dealable(LabyrinthData d,UUID reader){return false;}
    /** Nothing holds a reader here yet; the bay's commitment (Task 7) and the camp's days do. */
    public static boolean locked(ServerPlayer p){return false;}
    /** The readers the copy keeps a place for (SceneInstances.held). */
    public static Set<UUID> places(BlockPos b){var r=run(b);return r==null?Set.of():Set.copyOf(r.roll);}
    /** The coach a leg is ridden in, by its letter, as LowrySite places it. */
    public static BlockPos origin(char coach){return switch(coach){case 'K'->LowrySite.K;case 'B'->LowrySite.B;default->LowrySite.R;};}
    /** The leg a copy's ride is on, and how far into it as of its last tick; null and 0 when the copy is not running. */
    @Nullable public static LowryRide.Leg leg(BlockPos b){var r=run(b);return r==null?null:r.leg;}
    public static int legTime(BlockPos b){var r=run(b);return r==null?0:r.t(r.now);}
    /** For tests: moves a copy's ride on by {@code ticks}. */
    public static void skip(ServerLevel l,BlockPos b,int ticks){var r=run(b);if(r==null)return;r.legStart-=ticks;if(r.doorShutAt>=0)r.doorShutAt-=ticks;save(l,r);}
    /** For tests: lets a copy go now. */
    public static void resetNow(ServerLevel l,BlockPos b){var r=run(b);if(r!=null){reset(l,r);RUNS.remove(b.asLong());}}

    public static void build(ServerLevel l,BlockPos b){LowrySite.build(l,b);}
    /** A fitting used by hand: the kiosk's counter sells; the rear doors come in Task 7. */
    public static boolean use(ServerPlayer p,BlockPos pos,net.minecraft.world.level.block.state.BlockState s){
        if(LiteraryVignettes.current(p)!=PLACE)return false;var b=LiteraryVignettes.base(p,PLACE);if(b==null)return false;
        if(LowryBlock.is(s,LowryBlock.Kind.KIOSK_COFFEE)||LowryBlock.is(s,LowryBlock.Kind.KIOSK_CANDY)||LowryBlock.is(s,LowryBlock.Kind.KIOSK_REGISTER))return kiosk(p,b,pos,s);
        return false;
    }
    /** The last stop sells each reader one thing, or nothing: what they chose, their change in quarters and the receipt. After that the
     * drawer is shut. */
    private static boolean kiosk(ServerPlayer p,BlockPos b,BlockPos pos,net.minecraft.world.level.block.state.BlockState s){
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),PLACE);
        if(!own.getString("Kiosk").isEmpty()){p.displayClientMessage(net.minecraft.network.chat.Component.literal("The register drawer is shut."),true);return true;}
        var what=LowryBlock.is(s,LowryBlock.Kind.KIOSK_COFFEE)?LowryThings.Purchase.COFFEE:LowryBlock.is(s,LowryBlock.Kind.KIOSK_CANDY)?LowryThings.Purchase.CANDY:LowryThings.Purchase.NOTHING;
        var r=run(b);long run=r!=null?r.id:own.getLong("LowryRun");long now=p.serverLevel().getGameTime();
        if(what!=LowryThings.Purchase.NOTHING)LowryThings.lend(p,LowryThings.bought(what),run,own);
        LowryThings.lend(p,LowryThings.quarters(what==LowryThings.Purchase.NOTHING?8:6),run,own);
        LowryThings.lend(p,LowryThings.receipt(what,p.server.overworld().getDayTime()/24000L,now),run,own);
        own.putString("Kiosk",what.name());LiteraryVignettes.save(d,p.getUUID(),PLACE,own);
        p.serverLevel().playSound(null,pos,LowryRegistry.REGISTER.get(),net.minecraft.sounds.SoundSource.BLOCKS,1F,1F);
        return true;
    }

    /** A reader comes in: the copy's ride begins if it has none, and the reader is put aboard the coach the ride is in. */
    public static void arrive(ServerPlayer p,BlockPos b,CompoundTag own){
        if(b==null)return;var l=p.serverLevel();long now=l.getGameTime();
        var r=RUNS.computeIfAbsent(b.asLong(),k->restore(l,b,p.getUUID(),now));r.now=now;
        if(own.getLong("LowryRun")!=r.id)own.putLong("LowryRun",r.id);
        r.roll.add(p.getUUID());
        board(l,r,p);send(p,r);save(l,r);
        if(!LowryThings.has(p,LowryRegistry.TICKET.get(),r.id,own))LowryThings.lend(p,LowryThings.ticket(p),r.id,own);
    }
    /** A reader logging back in to a copy still running is put aboard the coach the ride is in; one whose copy was let go arrives again
     * (LiteraryVignettes.returned). */
    @SubscribeEvent public static void loggedIn(PlayerEvent.PlayerLoggedInEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||LiteraryVignettes.current(p)!=PLACE||!IndianLakeRooms.inside(p,PLACE))return;
        var b=LiteraryVignettes.base(p,PLACE);var r=b==null?null:run(b);if(r==null)return;
        r.roll.add(p.getUUID());board(p.serverLevel(),r,p);send(p,r);
    }
    private static void board(ServerLevel l,Run r,ServerPlayer p){
        var o=r.base.offset(origin(r.leg.coach()));var off=r.at.getOrDefault(p.getUUID(),FIRST_STEP);
        p.stopRiding();p.teleportTo(l,o.getX()+off.x,o.getY()+off.y,o.getZ()+off.z,Set.of(),p.getYRot(),p.getXRot());
    }

    static List<ServerPlayer> readers(ServerLevel l,BlockPos b){
        var out=new ArrayList<ServerPlayer>();
        for(var p:l.players())if(LiteraryVignettes.participant(p)&&LiteraryVignettes.current(p)==PLACE&&b.equals(LiteraryVignettes.base(p,PLACE)))out.add(p);
        return out;
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(RUNS.isEmpty())return;var l=e.getServer().getLevel(NovelRooms.dimension(PLACE));if(l==null)return;long now=l.getGameTime();
        for(var r:List.copyOf(RUNS.values())){
            r.tick++;r.now=now;
            var in=readers(l,r.base);
            if(in.isEmpty()){if(++r.empty>=EMPTY_RESET){reset(l,r);RUNS.remove(r.base.asLong());continue;}}else r.empty=0;
            ride(l,r,in,now);
        }
    }

    /** One tick of a copy's ride: where each reader stands aboard, K's and B's doors, and the change of leg when one is over. */
    private static void ride(ServerLevel l,Run r,List<ServerPlayer> in,long now){
        var o=r.base.offset(origin(r.leg.coach()));
        for(var p:in)if(LowryCoach.aboard(o,p.position()))r.at.put(p.getUUID(),p.position().subtract(Vec3.atLowerCornerOf(o)));
        int t=r.t(now);
        if(r.leg==LowryRide.Leg.AT_KIOSK){
            var k=r.base.offset(LowrySite.K);
            boolean open=r.doorShutAt<0&&t>=LowryRide.DOOR_OPENS_AT;
            if(open&&t>=LowryRide.KIOSK_MIN_TICKS&&in.stream().allMatch(p->LowryCoach.aboard(k,p.position()))){open=false;r.doorShutAt=now;send(l,r);save(l,r);}
            if(open!=r.kioskOpen){r.kioskOpen=open;LowryCoach.setFrontDoor(l,k,open);}
        }
        if(r.leg==LowryRide.Leg.AT_BAY){
            boolean open=t>=LowryRide.DOOR_OPENS_AT;
            if(open!=r.bayOpen){r.bayOpen=open;LowryCoach.setFrontDoor(l,r.base.offset(LowrySite.B),open);}
        }
        if(LowryRide.ends(r.leg,t,r.sinceShut(now))){
            char from=r.leg.coach();r.leg=r.leg.next();r.legStart=now;r.doorShutAt=-1;
            swap(l,r.base,from,r.leg.coach());send(l,r);save(l,r);
        }
    }

    /** Every reader aboard one still coach is moved into the other by the offset between them, keeping where they stand, which way they
     * face and how they are moving. */
    static void swap(ServerLevel l,BlockPos base,char from,char to){
        var a=base.offset(origin(from));var d=origin(to).subtract(origin(from));
        for(var p:readers(l,base))if(LowryCoach.aboard(a,p.position()))
            p.teleportTo(l,p.getX()+d.getX(),p.getY()+d.getY(),p.getZ()+d.getZ(),EnumSet.allOf(RelativeMovement.class),p.getYRot(),p.getXRot());
    }

    private static LowryRidePayload payload(Run r){return new LowryRidePayload(r.base.offset(origin(r.leg.coach())),r.leg.ordinal(),r.legStart,r.doorShutAt);}
    private static void send(ServerPlayer p,Run r){PacketDistributor.sendToPlayer(p,payload(r));}
    private static void send(ServerLevel l,Run r){var m=payload(r);for(var p:readers(l,r.base))PacketDistributor.sendToPlayer(p,m);}

    /** The copy's ride as saved, if the arriving reader was in it; else a new ride from the start. */
    private static Run restore(ServerLevel l,BlockPos b,UUID reader,long now){
        var saved=LabyrinthData.get(l.getServer()).state(STATE).getCompound(Long.toString(b.asLong()));
        var readers=saved.getList("Readers",Tag.TAG_STRING);boolean theirs=false;
        for(int i=0;i<readers.size();i++)if(readers.getString(i).equals(reader.toString()))theirs=true;
        if(!theirs)return new Run(b,now);
        var r=new Run(b,saved.getLong("Run"));r.now=now;
        try{r.leg=LowryRide.Leg.valueOf(saved.getString("Leg"));}catch(IllegalArgumentException e){r.leg=LowryRide.Leg.TO_KIOSK;}
        r.legStart=saved.getLong("LegStart");r.doorShutAt=saved.getLong("DoorShutAt");
        for(int i=0;i<readers.size();i++)try{r.roll.add(UUID.fromString(readers.getString(i)));}catch(IllegalArgumentException ignored){}
        return r;
    }
    private static void save(ServerLevel l,Run r){
        var d=LabyrinthData.get(l.getServer());var all=d.state(STATE);var t=new CompoundTag();
        t.putLong("Run",r.id);t.putString("Leg",r.leg.name());t.putLong("LegStart",r.legStart);t.putLong("DoorShutAt",r.doorShutAt);
        var readers=new ListTag();for(var id:r.roll)readers.add(StringTag.valueOf(id.toString()));t.put("Readers",readers);
        all.put(Long.toString(r.base.asLong()),t);d.setState(STATE,all);
    }
    /** A copy let go: its coaches' doors shut and its saved ride forgotten. */
    private static void reset(ServerLevel l,Run r){
        LowryCoach.setFrontDoor(l,r.base.offset(LowrySite.K),false,false);LowryCoach.setFrontDoor(l,r.base.offset(LowrySite.B),false,false);
        var d=LabyrinthData.get(l.getServer());var all=d.state(STATE);all.remove(Long.toString(r.base.asLong()));d.setState(STATE,all);
    }
}
