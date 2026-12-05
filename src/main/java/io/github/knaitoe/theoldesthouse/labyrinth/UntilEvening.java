package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.770, Until Evening (docs/UNTIL_EVENING_0_4_770.md, from docs/UNTIL_EVENING_PROPOSAL.md, approved December 5): a night coach on a
 * prairie highway in a blizzard, and Lowry Transfer, where it stops for good. This part: the place, built whole, the ride in with its stop
 * at the kiosk, and the step down at the bay. One copy holds a party of one to six. Not dealt until the story can be finished.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class UntilEvening {
    private UntilEvening(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.UNTIL_EVENING;
    /** The proposal's party: one reader can do all of it; six fit the coach and the camps. */
    public static final int MIN_PARTY=1,MAX_PARTY=6;
    /** How long a copy with nobody in it is kept before it is let go. */
    static final int EMPTY_RESET=200;

    static final class Run {
        final BlockPos base;final long id;long tick;int empty;
        /** The readers this copy keeps a place for. */
        final Set<UUID> roll=new LinkedHashSet<>();
        Run(BlockPos b,long id){base=b;this.id=id;}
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

    public static void build(ServerLevel l,BlockPos b){LowrySite.build(l,b);}
    /** A fitting used by hand; the ride and the kiosk decide what each does (Tasks 6 and 7). */
    public static boolean use(ServerPlayer p,BlockPos pos,net.minecraft.world.level.block.state.BlockState s){return false;}

    public static void arrive(ServerPlayer p,BlockPos b,CompoundTag own){
        if(b==null)return;var l=p.serverLevel();var r=RUNS.computeIfAbsent(b.asLong(),k->new Run(b,l.getGameTime()));
        if(own.getLong("LowryRun")!=r.id)own.putLong("LowryRun",r.id);
        r.roll.add(p.getUUID());
    }

    static List<ServerPlayer> readers(ServerLevel l,BlockPos b){
        var out=new ArrayList<ServerPlayer>();
        for(var p:l.players())if(LiteraryVignettes.participant(p)&&LiteraryVignettes.current(p)==PLACE&&b.equals(LiteraryVignettes.base(p,PLACE)))out.add(p);
        return out;
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(RUNS.isEmpty())return;var l=e.getServer().getLevel(NovelRooms.dimension(PLACE));if(l==null)return;
        for(var r:List.copyOf(RUNS.values())){
            r.tick++;
            if(readers(l,r.base).isEmpty()){if(++r.empty>=EMPTY_RESET)RUNS.remove(r.base.asLong());continue;}
            r.empty=0;
        }
    }
}
