package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseCalendar;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import io.github.knaitoe.theoldesthouse.network.HouseFadePayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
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
 * <p>
 * The step down: until a reader steps off B onto the bay, the coaches' rear doors and R's real door take them home. Once they have,
 * they are committed to the run: the rear doors only rattle, B's door shuts when nobody aboard is left to choose, and the bay doors roll
 * down behind the last of the party to walk into the waiting room.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class UntilEvening {
    private UntilEvening(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.UNTIL_EVENING;
    /** The proposal's party: one reader can do all of it; six fit the coach and the camps. */
    public static final int MIN_PARTY=1,MAX_PARTY=6;
    /** How long a copy with nobody in it is kept before it is let go: reset for the next party during the ride; once its bay doors are
     * down, only let go from memory, its stay saved for its party. */
    static final int EMPTY_RESET=200;
    /** How long the bay doors wait for a busmate still aboard B to go in unseen before they come down anyway (half a minute's patience is
     * too long to stand facing the chairs); whoever is left goes in behind them, unseen. */
    static final int BUSMATE_WAIT=200;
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
        /** 0.4.792: who each reader sat on the coach sits beside and when they next speak (LowryBusTalk), and how many lines each of
         * the coach has said to each reader. Kept for the ride only. */
        final Map<UUID,long[]> bus=new HashMap<>();final Map<UUID,int[]> busSaid=new HashMap<>();
        /** 0.4.792: Lonnie (LowryLonnie): his stage and the seat he took, packed; when his stage or its step began; its step. Saved as
         * {@code Lonnie}. */
        int lonnie;long lonnieAt;int lonnieStep;
        /** 0.4.792: Odile seeing the readers to bed on the first evening (LowryBedtime): where she is, the reader she is going to, and when
         * that began. Not saved: a walk under way when the stay was let go is over, and she is set back by LowryPeople.ensure. */
        int bed=LowryBedtime.DOWN;@Nullable UUID bedFor;long bedAt;
        /** Whether K's and B's front doors stand open, as this copy last set them. */
        boolean kioskOpen,bayOpen;
        /** The readers who have stepped down onto the bay, and whether the bay doors have rolled down behind them. */
        final Set<UUID> committed=new LinkedHashSet<>();boolean bayDown;
        /** The stay's day, as an index into {@link #BOARD}, when it began, and whether the passenger who walks out on day 2 has gone. */
        int day;long dayStart;boolean walked;
        /** When the bay doors were last ready to come down but for a busmate still aboard; -1 when they were not. */
        long readyAt=-1;
        /** The room's talk: the day's next line to look for, and when. */
        int roomLine;long roomAt;
        /** The passenger who walks out on day 2: the next point of their way out (-1 before they have stood up), and when they stood. */
        int walk=-1;long walkStart;
        /** 0.4.772: when each reader lay down across the chairs by hand this day. */
        final Map<UUID,Long> laid=new HashMap<>();
        /** When the dark between days began; -1 by day. Whether the readers were last told it is evening. */
        long nightAt=-1;boolean toldEvening;
        /** The last day index the loudspeaker spoke on (-1 before it has), and when it began (-1 if not in this run's memory). */
        int spoke=-1;long spokeAt=-1;
        /** 0.4.774: the camp's box, from day 4 (null before). */
        @Nullable LowryBox.Stock box;
        /** 0.4.774: the Ashby six's own gauges and what is in each one's lap, by who, and the last day index they ate at midday on. */
        final int[] need=new int[LowryBox.SIX];final List<List<ItemStack>> share=new ArrayList<>();int ate=-1;
        /** 0.4.775: what each machine holds, by machine (LowrySite.MACHINES) and kind (LowryThings.Food), and whether the cash drawer's
         * roll has been taken. */
        final int[][] stock=new int[LowrySite.MACHINES.size()][LowryBox.STOCK.length];boolean drawer;
        /** 0.4.775: how many things to eat each of Lowry's people has been given by the readers, by cast index. */
        final int[] given=new int[LowryPeople.CAST];
        /** 0.4.775: the other camps' boxes, by LowryPeople.Camp's order (Ashby's is {@link #box}); the camps owed a morning's ration, in
         * the order they were stolen from; the readers caught and down until the dawn; the last day index the camp went without for it
         * (-1 for none); and the blows to be heard, as {when, where}. */
        final LowryBox.Stock[] others=new LowryBox.Stock[LowrySite.BOXES.size()];final List<LowryPeople.Camp> owed=new ArrayList<>();
        final Set<UUID> down=new HashSet<>();int hungry=-1;final List<long[]> blows=new ArrayList<>();
        /** 0.4.775 (LowryWatch): the readers on watch; whether this night is a watch night, and who was on watch as it began; whether a
         * reader stopped the beating; Ro's night (his step, -1 before he is up and -2 once he is back, and when its leg began) and whether
         * he has taken from the box this night; and how Gil came out of the beating (0 not yet, 1 beaten, 2 stopped by a reader). */
        final Set<UUID> watchers=new LinkedHashSet<>(),kept=new LinkedHashSet<>();boolean watch,stopped,roTook;int ro=-1,gilHurt;long roLeg;
        /** 0.4.776 (LowryStaff): whether the key has been taken from its hook, how many paperbacks the shelf has, whether the route map has
         * been taken, and when the staff door last opened (-1 when shut). */
        boolean key,map;int shelf=LowryStaff.SHELF;long doorOpenAt=-1;
        /** 0.4.776: the readers at Rudd's table (LowryStaff), and Benny's night (LowryWatch: his step, -1 before he is up and -2 once he is
         * back, and when its leg began). */
        final Set<UUID> table=new LinkedHashSet<>();int benny=-1;long bennyLeg;
        /** 0.4.776 (LowryFire): whether the power is still on, and what the reader's camp's bin has burned, its slats with it (-1 before
         * it stands). */
        boolean power=true;int fuel=-1;
        /** 0.4.776 (LowryLetter): the reader Walt gave his letter to, the one he asked, and which of the day's leaves have been said (1
         * Walt's, 2 Ada's). */
        @Nullable UUID letter,letterTo;int leave;
        /** 0.4.791 (LowryCarry): each of the six's leave, by who: never said, given or refused. */
        final int[] leaves=new int[LowryBox.SIX];
        /** 0.4.791 (LowryCarry): the last day index the camp carried its dead on (-1 before it has). */
        int carried=-1;
        /** 0.4.776 (LowryDeaths): who is gone, by cast index: {the day index they died on, what of}, in cast order. */
        final java.util.TreeMap<Integer,int[]> gone=new java.util.TreeMap<>();
        /** 0.4.777 (LowryLast): when the bay doors opened on day 19, -1 until then. */
        long doorsAt=-1;
        /** 0.4.777 (LowryLast): the stand (0 not yet, 1 a reader stood in front of Lyle, 2 nobody did); Rudd's step (-1 before he comes out),
         * when it began, when he reached Lyle and when it was all settled (-1 until then); how far along their ways each of them is; and
         * the readers who stood in front of Lyle while they came. */
        int stand,rudd=-1;long ruddLeg,ruddAt=-1,settledAt=-1;final int[] walkAt=new int[LowryPeople.CAST];final Set<UUID> stood=new HashSet<>();
        /** 0.4.777 (LowryLast): Benny with the plates (-1 not up, 0 on his way, 1 by the bin), and when he reached it (-1 until then). */
        int plate=-1;long plateAt=-1,plateLeg=-1;
        /** 0.4.777 (LowryOut): the readers the driver has boarded on B, in the order they boarded; those Rudd has turned to on the road
         * out; the overworld day of the night the stay's readers rode in (-1 before); since when every reader has been aboard B (-1 while
         * one is not); when Rudd last turned to one (-1 before); and whether the stay is over, every reader out. */
        final Set<UUID> boarded=new LinkedHashSet<>(),offered=new LinkedHashSet<>();long rideDay=-1,aboardAt=-1,lastOffer=-1;boolean ended;
        /** 0.4.795 (LowrySnow): each reader's walk in the snow past the cut, and whom each was last told not to see. */
        final Map<UUID,LowrySnow.Walk> snow=new HashMap<>();final Map<UUID,Set<UUID>> snowHide=new HashMap<>();
        /** 0.4.788 (LowryHours): the six's warmth, by who; how many of the day's quarters have been stepped; the camp's fire, in quarters
         * of burning left (-1 before the power goes); the camp's stage; the dying, by who, with when they are still; the dead whose body
         * lies where they fell; and of those, who died in the waking day. What each of the dying is dying of, hunger or cold, as it was
         * when they reached nothing. */
        final int[] warmth=new int[LowryBox.SIX];int quarter,heat=-1,stage;
        /** 0.4.796 (LowryWords): what the camp last saw (-1 nothing), on which day, how many things this stay, and when (not saved). 0.4.826:
         * of which of the six (-1 for none of them), by whom, as a mask by who, how, and the reader it was done to, if it was one. */
        int event=-1,eventDay=-1,eventN;long eventAt=-1;int eventOf=-1,eventHow;long eventBy;@Nullable UUID eventWho;
        /** 0.4.796: the last thing seen that the room has spoken of (saved); the exchanges on the coach: the next on the ride in and on the
         * way out, the one under way and its next line (-1 none), when, and on which leg (not saved). */
        int roomEvent,talkN,talkOutN,talkEx=-1,talkLine=-1;long talkAt;@Nullable LowryRide.Leg talkLeg;
        final Map<Integer,Long> dying=new java.util.TreeMap<>();final Map<Integer,Integer> dyingOf=new java.util.TreeMap<>();
        /** 0.4.789 (LowryPeople): when the last midday meal was eaten, and who of the six had something to eat at it, as a mask. */
        long ateAt=-1,eating;
        /** 0.4.789 (LowryScenes): where each of the six's body lies, by who, its place and slot; and a mask of the bodies cut. */
        final int[] lies=new int[LowryBox.SIX];long cut;
        /** 0.4.799 (LowryScenes.queue): who carried each of the six's bodies, by who: {the scene's kind, head, feet}, -1 for none. */
        final Map<Integer,int[]> carriedBy=new java.util.TreeMap<>();
        /** 0.4.791 (LowryScenes): a mask, by who, of the other camps' dead moved to their places. */
        long moved;
        /** 0.4.789 (LowryScenes): the blood set in the copy, by cell (relative to the base), to dry at the dawn and go with the copy. */
        final Set<Long> blood=new LinkedHashSet<>();
        /** 0.4.789 (LowryScenes): the scenes queued and under way, in order; the doors owed shut once their doorways are clear. */
        final List<LowryScenes.Scene> scenes=new ArrayList<>();int shut;final Set<Integer> bodies=new java.util.TreeSet<>(),stilled=new java.util.TreeSet<>();
        /** 0.4.793 (LowryBeat): the beatings queued and under way, in order; what each of the six thinks of each other, by who, by whom;
         * and masks, by who, of the six beaten down until the dawn and of those beaten to death where they fell. */
        final List<LowryBeat.Beating> beatings=new ArrayList<>();final int[][] among=new int[LowryBox.SIX][LowryBox.SIX];int downed,fell;
        /** 0.4.795 (LowryBlows): the blows each of Lowry's people has taken since the dawn; when each reader's last blow counted; who killed
         * whom of the six; when the boy ran to his mother after a blow (-1 for not), and whether he is there; the other camps' people down
         * until the dawn, by who. */
        final int[] hits=new int[LowryPeople.CAST];final Map<UUID,Long> hitAt=new HashMap<>();final Map<Integer,String> killedBy=new HashMap<>();
        long hideAt=-1;boolean ranTo;long struck;
        /** 0.4.795 (LowryBlows): readers' blows on each other: how many each has taken, and since when each put down lies there. */
        final Map<UUID,Integer> readerHits=new HashMap<>();final Map<UUID,Long> readerDown=new HashMap<>();
        /** 0.4.826 (LowryBlows): where each reader put down fell; and which of the six a blow in a scene puts down once they are out of it. */
        final Map<UUID,Vec3> readerAt=new HashMap<>();int downAfter;
        /** 0.4.793 (LowryBeat.scripts): which of the other camps' two beatings have come. */
        int scripted;
        /** 0.4.793 (LowryTheft): the day index of the day's theft, done or passed over; for tests, the next thief and whether they are
         * seen (-1 for the day's own); who beat the last thief seen. */
        int stole=-1,theftThief=-1,theftSeen=-1;int[] lastBy=new int[0];
        /** 0.4.793 (LowryPockets): who has been robbed this stay, by cast index; which of the six wear a coat a reader put on them; which of
         * the six dead have had their coat taken. */
        long robbed;int coats,stripped;
        /** 0.4.794 (LowryLeave): which of the six the camp, or a reader answered, has asked for their leave. */
        int asked;
        /** 0.4.794 (LowryMeal): the afternoon meal under way, or null; the day index the camp last ate of its dead (-1 before); whether one
         * is owed now (for tests); how many afternoons each of the six's bodies has fed the camp, by who. */
        @Nullable LowryMeal.Meal meal;int mealDay=-1;boolean mealNow;final int[] used=new int[LowryBox.SIX];
        /** 0.4.794 (LowryGannett): Gannett's crowd's afternoon with Ada on day 17, and Corliss come for them that night; null when none. */
        @Nullable LowryGannett.Ada gannettAda;@Nullable LowryGannett.Night corliss;
        /** 0.4.794: the six's bodies the camp argued over before first cutting them (LowryMeal). */
        int argued;
        /** 0.4.794: the thief seen today and the day (LowryTheft); the day the camp last settled on a living one, whom, and whether it was
         * asked for now (LowryPick); whom Rudd takes in Lyle's place on day 19 (LowryLast; -1 before the stand, or with nobody to take). */
        int caught=-1,caughtDay=-1,pickDay=-1,picked=-1,ruddTakes=-1;boolean pickNow;
        /** 0.4.794: the reader settled on today, while the camp waits for their answer ({@code readerAsk}, since {@code readerAskAt}); those
         * passed over today ({@code passedDay}); those killed and waiting for the House to take them, with their leave (LowryBeat.settle);
         * and the readers eaten, for the afternoons' meals ({@code eatenQueue}; LowryMeal). */
        @Nullable UUID pickedReader;boolean readerAsk;long readerAskAt;int passedDay=-1;final Set<UUID> passed=new HashSet<>();
        final Map<UUID,Integer> eatenDue=new LinkedHashMap<>();
        /** 0.4.799: the readers eaten whose meals are still to come, oldest first (LowryPick, LowryMeal). */
        final java.util.ArrayDeque<LowryPick.Eaten> eatenQueue=new java.util.ArrayDeque<>();
        /** The final review of 0.4.798: readers gone dead from the stay, by name, crossed off the passenger list (LowryReading). */
        final Map<UUID,String> lost=new LinkedHashMap<>();
        /** 0.4.799 (LowryReaders): the waking day each robber last tried each reader's pockets, by "robber>robbed"; not kept over a save. */
        final Map<String,Integer> robTries=new HashMap<>();
        /** 0.4.799 (LowryLetter.ask): the readers who told Walt they can't; he does not ask them again. Not kept over a save. */
        final Set<UUID> letterNo=new HashSet<>();
        /** 0.4.788 (LowryRegard): what each of the six thinks of each reader, by reader, by who. */
        final Map<UUID,int[]> regard=new HashMap<>();
        /** 0.4.788 (LowryCount): whether Odile has given the count over. */
        boolean counted;
        /** 0.4.788 (LowryRation): the day index the morning's ration was last set out on, by a reader, Odile, the hungriest or a theft. */
        int rationed=-1;
        Run(BlockPos b,long id){base=b;this.id=id;legStart=id;now=id;Arrays.fill(need,LowryBox.NEED);Arrays.fill(warmth,LowryCamp.MAX);for(int i=0;i<LowryBox.SIX;i++)share.add(new ArrayList<>());for(var m:stock)System.arraycopy(LowryBox.STOCK,0,m,0,m.length);}
        int t(long now){return (int)Math.max(0,Math.min(Integer.MAX_VALUE,now-legStart));}
        /** How far into the day, in ticks of somebody being in the copy (the clock stands while it is empty). */
        int dayT(){return (int)Math.max(0,Math.min(Integer.MAX_VALUE,now-dayStart));}
        int sinceShut(long now){return doorShutAt<0?-1:(int)Math.min(Integer.MAX_VALUE,now-doorShutAt);}
    }
    private static final Map<Long,Run> RUNS=new HashMap<>();
    /** Readers who came back to a copy whose stay is another party's, by the copy they came back to; each is sent back the way they came. */
    private static final Map<UUID,BlockPos> TURNED_AWAY=new HashMap<>();
    /** For tests: whether a reader is being sent back from a stay that is not theirs. */
    public static boolean turnedAway(UUID id){return TURNED_AWAY.containsKey(id);}
    @Nullable static Run run(BlockPos b){return RUNS.get(b.asLong());}
    /** The board's days, by the stay's day index. */
    public static final int[] BOARD={1,2,4,7,10,14,17,19};
    /** 0.4.776: what a journal page begun in the stay is headed with (Journals.where). */
    public static final String JOURNAL_PLACE="Lowry Transfer";
    /** 0.4.776: the board's day for a reader in the terminal, committed, once the bay doors are down; 0 anywhere else. A journal page
     * begun there is headed with it (Journals.day). */
    public static int journalDay(ServerPlayer p){
        if(LiteraryVignettes.current(p)!=PLACE||!IndianLakeRooms.inside(p,PLACE))return 0;
        var b=LiteraryVignettes.base(p,PLACE);var r=b==null?null:run(b);
        return r==null||!r.bayDown||!r.committed.contains(p.getUUID())?0:BOARD[Math.min(r.day,LAST)];
    }
    /** The last day's index: day 19, part 7's, with no evening and no night. */
    public static final int LAST=7;
    /** The dark as a reader lies down: in, held while they sleep, and out as they wake (PellMorning's). */
    static final int FADE_IN=30,FADE_HOLD=12000,FADE_OUT=30;
    /** How high above a chair's cell a sleeper lies, on the seat. */
    static final double SEAT=.5;
    /** 0.4.772: how long a reader lies before they count as asleep; the dark between days. */
    public static final int SETTLE=40,NIGHT=80;
    /** How long a waking day is in ticks of somebody being in the copy, before the lights' hum drops; and how long the evening is before
     * the day ends on its own. */
    public static final int DAY_LENGTH=7200,EVENING=2400;
    /** When, into each day by index, the loudspeaker speaks; how long its chime takes, and how long its words are shown. */
    public static final int[] SPEAK_AT={900,600,1200,400,1500};
    public static final int CHIME=40,SPEAKING=200;
    /** Each reader's own chair, by their place on the copy's roll: the head cells on the Ashby wall's rows (x, z from the base), the body
     * lying toward the bay doors. From day 2 nobody else sits there (LowryPeople's day-2 seats). 0.4.826: the fifth reader's was Walt's and
     * Benny's; it is the free one by the bay doors now. The two rows cannot hold the six, the watch's chair and a sixth reader as well: the
     * sixth's still takes in Ro's. */
    public static final int[][] OWN={{-14,-171},{-14,-169},{-14,-167},{-14,-165},{-12,-164},{-12,-169}};
    /** Where the copy is, as its people see it. */
    static LowryPeople.State state(Run r){return new LowryPeople.State(r.leg,r.leg==LowryRide.Leg.AT_BAY&&r.t(r.now)>=LowryRide.DOOR_OPENS_AT,r.day,r.walked,evening(r)||r.nightAt>=0,LowryDeaths.mask(r),r.doorsAt>=0,LowryDeaths.bodies(r),LowryHours.thin(r),LowryHours.how(r),r.ateAt>=0&&r.now-r.ateAt<LowryPeople.EAT_FOR?r.eating:0L,LowryScenes.lies(r),r.cut&(LowryDeaths.bodies(r)|1L<<LowryPeople.ADA),r.moved,r.lonnie,LowryBeat.mask(r),r.struck|(LowryBlows.hiding(r)&&r.ranTo?1L<<LowryPeople.DANIEL:0L));}
    /** For tests: the people's view of a copy, or null if it is not running. */
    @Nullable public static LowryPeople.State people(BlockPos b){var r=run(b);return r==null?null:state(r);}
    /** Whether this place has anything going on in memory; a reader who logs back in where it has not arrives again. */
    public static boolean running(BlockPos b){return RUNS.containsKey(b.asLong());}
    /** For tests: whether a reader is on a copy's roll. */
    public static boolean onRoll(BlockPos b,UUID id){var r=run(b);return r!=null&&r.roll.contains(id);}
    public static void clearAll(){RUNS.clear();TURNED_AWAY.clear();}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){clearAll();}
    /** Every stay that has begun is saved as it stands before the server stops, its clock with it. */
    @SubscribeEvent public static void stopping(net.neoforged.neoforge.event.server.ServerStoppingEvent e){
        var l=e.getServer().getLevel(NovelRooms.dimension(PLACE));if(l==null)return;
        for(var r:RUNS.values())if(r.bayDown)save(l,r);
    }

    /** 0.4.778: dealt from depth 10 (the proposal: "never before depth 10"), until the reader has ridden out (their Witness line, in
     * LiteraryVignettes.canDeal). */
    public static final int DEPTH=10;
    public static boolean dealable(LabyrinthData d,UUID reader){return dealable(d.returnDepth(reader));}
    public static boolean dealable(int depth){return depth>=DEPTH;}
    /** A reader inside who has stepped down onto the bay in this copy's run: the way back is gone. */
    public static boolean locked(ServerPlayer p){
        if(!LiteraryVignettes.inside(p,PLACE)||LiteraryVignettes.current(p)!=PLACE)return false;
        var own=LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);if(!own.contains("Committed"))return false;
        var b=LiteraryVignettes.base(p,PLACE);var r=b==null?null:run(b);
        return own.getLong("Committed")==(r!=null?r.id:own.getLong("LowryRun"));
    }
    /** The readers the copy keeps a place for, as far as it is in memory. */
    public static Set<UUID> places(BlockPos b){var r=run(b);return r==null?Set.of():Set.copyOf(r.roll);}
    /** The readers the copy keeps a place for (SceneInstances.held): its roll in memory, or, for a stay let go from memory with nobody in
     * it, the roll it was saved with. */
    public static Set<UUID> places(net.minecraft.server.MinecraftServer s,BlockPos b){
        var r=run(b);if(r!=null)return Set.copyOf(r.roll);
        var saved=saved(s,b);if(!saved.getBoolean("BayDown"))return Set.of();
        var out=new LinkedHashSet<UUID>();var readers=saved.getList("Readers",Tag.TAG_STRING);
        for(int i=0;i<readers.size();i++)try{out.add(UUID.fromString(readers.getString(i)));}catch(IllegalArgumentException ignored){}
        return out;
    }
    /** Review Focus 4: a copy whose stay has begun (its bay doors down) is its party's until the story ends; to anyone else it is full. */
    public static boolean closed(net.minecraft.server.MinecraftServer s,BlockPos b,UUID reader){
        var r=run(b);boolean begun=r!=null?r.bayDown:saved(s,b).getBoolean("BayDown");
        return begun&&!places(s,b).contains(reader);
    }
    private static CompoundTag saved(net.minecraft.server.MinecraftServer s,BlockPos b){return LabyrinthData.get(s).state(STATE).getCompound(Long.toString(b.asLong()));}
    /** Whether K's front door stands open as the copy last set it. */
    static boolean kioskOpen(BlockPos b){var r=run(b);return r!=null&&r.kioskOpen;}
    /** A reader's own chair in the copy, by their place on its roll (the first if they are not on it). */
    public static BlockPos ownChair(BlockPos base,UUID id){var r=run(base);return base.offset(own(r==null?List.of():List.copyOf(r.roll),id));}
    static BlockPos own(List<UUID> roll,UUID id){int i=Math.max(0,roll.indexOf(id))%OWN.length;return new BlockPos(OWN[i][0],0,OWN[i][1]);}
    /** Whether the copy's day is in its evening: the hum dropped, the room bedding down. */
    public static boolean evening(BlockPos b){var r=run(b);return r!=null&&evening(r);}
    static boolean evening(Run r){return r.bayDown&&r.nightAt<0&&r.day<LAST&&r.dayT()>=DAY_LENGTH;}
    /** Whether the copy is in the dark between days. */
    public static boolean night(BlockPos b){var r=run(b);return r!=null&&r.nightAt>=0;}
    /** How far into the day the copy is, in ticks of somebody being in it; 0 when it is not running. */
    public static int dayTime(BlockPos b){var r=run(b);return r==null?0:r.dayT();}
    /** The stay's day, as an index into {@link #BOARD}; 0 when the copy is not running. */
    public static int day(BlockPos b){var r=run(b);return r==null?0:r.day;}
    /** For tests and the days to come: the stay moves on to day index {@code day}. The board shows it, and the people go where it puts
     * them as far as nobody sees them go. */
    public static void toDay(ServerLevel l,BlockPos b,int day){
        var r=run(b);if(r==null)return;
        r.day=Math.max(0,Math.min(BOARD.length-1,day));r.dayStart=r.now;r.quarter=0;r.roomLine=0;r.roomAt=r.now+LowryPeople.TALK_GAP;board(l,r.base,r.day);save(l,r);
        LowryPeople.ensure(l,r.base,state(r),w->false);
    }
    /** The board's day cell shows the stay's day: four days to a cell's face, two faces. */
    static void board(ServerLevel l,BlockPos base,int day){
        var at=base.offset(LowrySite.BOARD_DAY);if(!Chunks.here(l,at))return;
        var want=LowryBlock.of(day<4?LowryBlock.Kind.BOARD_DAY_A:LowryBlock.Kind.BOARD_DAY_B,net.minecraft.core.Direction.SOUTH,day%4);
        if(!l.getBlockState(at).equals(want))l.setBlock(at,want,net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
    }
    /** The coach a leg is ridden in, by its letter, as LowrySite places it. */
    public static BlockPos origin(char coach){return switch(coach){case 'K'->LowrySite.K;case 'B'->LowrySite.B;default->LowrySite.R;};}
    /** The leg a copy's ride is on, and how far into it as of its last tick; null and 0 when the copy is not running. */
    @Nullable public static LowryRide.Leg leg(BlockPos b){var r=run(b);return r==null?null:r.leg;}
    public static int legTime(BlockPos b){var r=run(b);return r==null?0:r.t(r.now);}
    /** For tests: moves a copy's ride on by {@code ticks}. */
    public static void skip(ServerLevel l,BlockPos b,int ticks){var r=run(b);if(r==null)return;r.legStart-=ticks;r.dayStart-=ticks;if(r.doorShutAt>=0)r.doorShutAt-=ticks;save(l,r);}
    /** For tests: the passenger who walks out on day 2 has gone, as by the dawn after it. */
    public static void walkedOut(ServerLevel l,BlockPos b){var r=run(b);if(r!=null){walkedOut(l,r);save(l,r);}}
    private static void walkedOut(ServerLevel l,Run r){r.walked=true;r.walk=-1;var a=LowryPeople.find(l,r.base,LowryPeople.WALKER);if(a!=null)a.discard();}
    /** For tests: the night and the dawn after it, at once. */
    /** For tests: the night comes now, if it has not. */
    public static void nightNow(ServerLevel l,BlockPos b){var r=run(b);if(r!=null&&r.nightAt<0)night(l,r,stay(r,readers(l,b)));}
    public static void dawnNow(ServerLevel l,BlockPos b){var r=run(b);if(r==null)return;var in=stay(r,readers(l,b));if(r.nightAt<0)night(l,r,in);dawn(l,r,in);}
    /** For tests: lets a copy go from memory, as when it has been empty a while, its stay saved. */
    public static void forget(ServerLevel l,BlockPos b){var r=run(b);if(r==null)return;save(l,r);RUNS.remove(b.asLong());}
    /** For tests: lets a copy go now. */
    public static void resetNow(ServerLevel l,BlockPos b){var r=run(b);if(r!=null){reset(l,r);RUNS.remove(b.asLong());}}

    /**
     * For the sweeps: a reader already in the copy is brought to where the stay begins, as if they had ridden in: the coach in the bay,
     * the reader stepped down, the busmates in their seats and everyone else in theirs, the bay doors down, and the reader just inside
     * them. Called again for each reader of a party.
     */
    public static void settle(ServerLevel l,BlockPos b,ServerPlayer p){
        var r=run(b);if(r==null)return;
        if(r.leg!=LowryRide.Leg.AT_BAY){char from=r.leg.coach();r.leg=LowryRide.Leg.AT_BAY;swap(l,b,from,'B');}
        r.legStart=Math.min(r.legStart,r.now-LowryRide.DOOR_OPENS_AT);r.doorShutAt=-1;
        if(!r.committed.contains(p.getUUID()))commit(l,r,p);
        LowryPeople.settle(l,b,state(r));
        r.bayOpen=false;LowryCoach.setFrontDoor(l,b.offset(LowrySite.B),false,false);
        if(!r.bayDown){r.bayDown=true;r.dayStart=r.now;LowrySite.bayDoors(l,b,true,false);}
        var in=b.offset(LowrySite.INSIDE_BAY_DOOR);p.stopRiding();p.teleportTo(l,in.getX()+.5,in.getY(),in.getZ()+.5,Set.of(),180,0);
        send(l,r);save(l,r);
    }

    public static void build(ServerLevel l,BlockPos b){LowrySite.build(l,b);}
    /** 0.4.776: a hand on an iron door, which the game itself never opens by hand: in a copy it is the staff door (LowryStaff).
     * 0.4.850: and a hand on the glass over the kiosk's counter, where whoever points at the clerk points at the pane before her (LowryKiosk). */
    @SubscribeEvent public static void rightClick(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e){
        if(e.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND)return;
        if(LowryKiosk.isGlass(e.getLevel(),e.getPos())){
            if(e.getEntity() instanceof ServerPlayer p)LowryKiosk.call(p);
            e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);return;}
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var s=e.getLevel().getBlockState(e.getPos());if(!s.is(net.minecraft.world.level.block.Blocks.IRON_DOOR))return;
        if(use(p,e.getPos(),s)){e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);}
    }
    /** A fitting used by hand: the kiosk's counter sells; K's and B's rear doors take a reader home until they have stepped down. */
    public static boolean use(ServerPlayer p,BlockPos pos,net.minecraft.world.level.block.state.BlockState s){
        if(LiteraryVignettes.current(p)!=PLACE)return false;var b=LiteraryVignettes.base(p,PLACE);if(b==null)return false;
        if(LowryBlock.is(s,LowryBlock.Kind.REAR_DOOR)||LowryBlock.is(s,LowryBlock.Kind.REAR_DOOR_TOP))return rearDoor(p,b,pos);
        if(LowryBlock.is(s,LowryBlock.Kind.KIOSK_COFFEE)||LowryBlock.is(s,LowryBlock.Kind.KIOSK_CANDY)||LowryBlock.is(s,LowryBlock.Kind.KIOSK_REGISTER))return kiosk(p,b,pos,s);
        if(LowryBlock.is(s,LowryBlock.Kind.CHAIR_ROW))return lieDown(p,b,pos);
        if(LowryBlock.is(s,LowryBlock.Kind.BOX)){var r=run(b);int i=LowrySite.BOXES.indexOf(pos.subtract(b));return r!=null&&i>=0&&LowryBox.open(p,r,LowryPeople.Camp.values()[i]);}
        // 0.4.777: the clock on R's dash (LowryOut).
        if(LowryBlock.is(s,LowryBlock.Kind.DASH_CLOCK)){LowryOut.dash(p,run(b));return true;}
        // 0.4.775, part 5: the ticket window's shutter and bell, and the machines.
        var r=run(b);if(r==null)return false;
        // 0.4.776, part 6: the staff door, and the rooms' fittings (LowryStaff).
        if(s.is(net.minecraft.world.level.block.Blocks.IRON_DOOR)){var local=pos.subtract(b);if(local.equals(LowrySite.STAFF_DOOR)||local.equals(LowrySite.STAFF_DOOR.above()))return LowryStaff.door(p,r);}
        if(LowryBlock.is(s,LowryBlock.Kind.PAPERBACKS)||LowryBlock.is(s,LowryBlock.Kind.ROUTE_MAP)||LowryBlock.is(s,LowryBlock.Kind.PAPERS)||LowryBlock.is(s,LowryBlock.Kind.MIC)
            ||LowryBlock.is(s,LowryBlock.Kind.KETTLE)||LowryBlock.is(s,LowryBlock.Kind.LOCKERS)
            // 0.4.777: day 19's room (LowryLast).
            ||LowryBlock.is(s,LowryBlock.Kind.GRILL)||LowryBlock.is(s,LowryBlock.Kind.STOCKPOT)||LowryBlock.is(s,LowryBlock.Kind.COAT_PILE)
            ||LowryBlock.is(s,LowryBlock.Kind.COUCH)&&LowryBlock.stage(s)==1)return LowryStaff.fitting(p,r,s.getValue(LowryBlock.KIND));
        if(LowryBlock.is(s,LowryBlock.Kind.BIN))return LowryFire.burn(p,r,pos);
        if(LowryBlock.is(s,LowryBlock.Kind.SHUTTER))return LowryQuarters.shutter(p,r);
        if(LowryBlock.is(s,LowryBlock.Kind.BELL))return LowryQuarters.bell(p,r);
        if(LowryBlock.is(s,LowryBlock.Kind.PHONE)){var local=pos.subtract(b);int i=LowrySite.PHONES.indexOf(local);if(i>=0)return LowryQuarters.phone(p,r,i);}
        if(LowryBlock.is(s,LowryBlock.Kind.MACHINE)||LowryBlock.is(s,LowryBlock.Kind.MACHINE_TOP)){
            var local=pos.subtract(b);
            for(int i=0;i<LowrySite.MACHINES.size();i++){var m=LowrySite.MACHINES.get(i);if(m.equals(local)||m.above().equals(local))return LowryQuarters.machine(p,r,i);}
        }
        return false;
    }
    /**
     * 0.4.772, part 3: a hand on the chairs lies the reader down across them, once the stay has begun and by day (never on day 19, part
     * 7's). On day 1 anyone sits where they like; from day 2 a reader lies only on their own camp's chairs, and nobody lies across
     * somebody who is there. The dark comes in, and the copy keeps when they lay down. True when the hand was taken.
     */
    public static boolean lieDown(ServerPlayer p,BlockPos b,BlockPos at){
        var r=run(b);var l=p.serverLevel();var s=l.getBlockState(at);
        // 0.4.775: by night only a reader on watch lies down (LowryWatch).
        if(r==null||!r.bayDown||r.nightAt>=0&&!r.watchers.contains(p.getUUID())||r.day>=LAST||!LowryBlock.is(s,LowryBlock.Kind.CHAIR_ROW)||p.isSleeping()||p.isPassenger()||!p.isAlive()||p.isSpectator())return false;
        var local=at.subtract(b);var camp=LowryPeople.chairsOf(local.getX(),local.getZ());
        // 0.4.775: in the evening the end chair is the watch.
        if(local.equals(LowrySite.END_CHAIR)&&LowryWatch.take(p,r))return true;
        if(r.day>=1&&camp!=LowryPeople.Camp.ASHBY){p.displayClientMessage(net.minecraft.network.chat.Component.literal(LowryTexts.notYours(camp)),true);return true;}
        var body=LowryBlock.body(l,at,s);
        var room=new net.minecraft.world.phys.AABB(Math.min(at.getX(),body.getX()),at.getY(),Math.min(at.getZ(),body.getZ()),Math.max(at.getX(),body.getX())+1,at.getY()+1.5,Math.max(at.getZ(),body.getZ())+1);
        if(!l.getEntities(p,room,e->e instanceof net.minecraft.world.entity.LivingEntity&&e.isAlive()&&!e.isSpectator()).isEmpty()){
            p.displayClientMessage(net.minecraft.network.chat.Component.literal(LowryTexts.TAKEN),true);return true;
        }
        // 0.4.813: lying down with the day's next event still to come brings it on now, and the reader is up for it (LowryDay).
        if(LowryDay.bringOn(l,r))return true;
        if(!lay(p,at))return false;
        r.laid.put(p.getUUID(),r.now);
        HousePackets.send(p,new HouseFadePayload(FADE_IN,FADE_HOLD,FADE_OUT));
        if(r.watchers.remove(p.getUUID())&&r.nightAt>=0)send(p,r);
        return true;
    }
    /** Asleep across the chairs at {@code head}, down on the seat (the game lays a sleeper a bed's height up). */
    static boolean lay(ServerPlayer p,BlockPos head){
        p.startSleeping(head);if(!p.isSleeping())return false;
        p.connection.teleport(head.getX()+.5,head.getY()+SEAT,head.getZ()+.5,p.getYRot(),p.getXRot());
        return true;
    }
    /** A reader lying across Lowry's chairs stays there until the stay wakes them or they get up, whatever the hour. */
    @SubscribeEvent public static void keepSleeping(CanContinueSleepingEvent e){if(e.getEntity() instanceof ServerPlayer p&&LowryBlock.lying(p))e.setContinueSleeping(true);}
    /** The way R's real door goes: home under the House's fade, the lent things taken back once they are out. Once a reader has stepped
     * down it is shut to them, and only rattles. */
    private static boolean rearDoor(ServerPlayer p,BlockPos b,BlockPos pos){
        var l=p.serverLevel();
        if(locked(p)){
            l.playSound(null,pos,net.minecraft.sounds.SoundEvents.CHEST_LOCKED,net.minecraft.sounds.SoundSource.BLOCKS,1F,0.8F);
            p.displayClientMessage(net.minecraft.network.chat.Component.literal("It does not open from this side."),true);return true;
        }
        if(LabyrinthDoors.isBusy(p))return true;
        if(LabyrinthDoors.finishTakeAndReturn(p,PLACE)||LabyrinthDoors.sendBack(p,4,10,24,q->{})){
            l.playSound(null,pos,net.minecraft.sounds.SoundEvents.WOODEN_DOOR_OPEN,net.minecraft.sounds.SoundSource.BLOCKS,1F,1F);
            var r=run(b);if(r!=null){r.roll.remove(p.getUUID());r.at.remove(p.getUUID());save(l,r);}
        }
        return true;
    }
    /** The last stop sells each reader one thing, or nothing: what they chose, their change in quarters and the receipt. After that the
     * drawer is shut. */
    private static boolean kiosk(ServerPlayer p,BlockPos b,BlockPos pos,net.minecraft.world.level.block.state.BlockState s){
        var what=LowryBlock.is(s,LowryBlock.Kind.KIOSK_COFFEE)?LowryThings.Purchase.COFFEE:LowryBlock.is(s,LowryBlock.Kind.KIOSK_CANDY)?LowryThings.Purchase.CANDY:LowryThings.Purchase.NOTHING;
        if(!sell(p,b,pos,what))p.displayClientMessage(net.minecraft.network.chat.Component.literal("The register drawer is shut."),true);
        return true;
    }
    /** Whether a reader has bought at the kiosk this ride (one thing, from the rack or the clerk). */
    static boolean bought(ServerPlayer p){return !LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE).getString("Kiosk").isEmpty();}
    /** The kiosk's one sale to a reader, rung up at {@code pos}: what they asked for, their quarters and the receipt, all lent; false if
     * they have bought already. 0.4.792: the rack's and the clerk's (LowryKiosk). */
    static boolean sell(ServerPlayer p,BlockPos b,BlockPos pos,LowryThings.Purchase what){
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),PLACE);
        if(!own.getString("Kiosk").isEmpty())return false;
        var r=run(b);long run=r!=null?r.id:own.getLong("LowryRun");long now=p.serverLevel().getGameTime();
        if(what!=LowryThings.Purchase.NOTHING)LowryThings.lend(p,LowryThings.bought(what),run,own);
        LowryThings.lend(p,LowryThings.quarters(what==LowryThings.Purchase.NOTHING?8:6),run,own);
        LowryThings.lend(p,LowryThings.receipt(what,HouseCalendar.today(p.server),now),run,own);
        own.putString("Kiosk",what.name());LiteraryVignettes.save(d,p.getUUID(),PLACE,own);
        p.serverLevel().playSound(null,pos,LowryRegistry.REGISTER.get(),net.minecraft.sounds.SoundSource.BLOCKS,1F,1F);
        return true;
    }

    /** What of a reader's own record is a stay's, forgotten on a new ride: what they heard (part 2), and (the final review of part 5) what
     * they took, gave, called, traded, lost at cards, stole and saw by night. */
    static final java.util.regex.Pattern STAY=java.util.regex.Pattern.compile("Heard\\d+D\\d+|HeardLonnie|ToldSleep|CalledD\\d+|CardsD\\d+|TookMore|TookFrom|Fed|SeenTaking|Calls|Traded|Offered|LostAtCards|Stole|Caught|Gone|Beating|SawRoAtBox|Table|TableRefused|AteAtTable|SawBennyLetIn|Burned|Letter|HeardLeave|HeardAda|Stood|Plate|AtePlate|PlateDown|PlateGiven|TookCandy|StandBy|Camp|ReceiptDay|PlateOut|Quarter|WentDown|ToldWent|Killed|KilledList"
        // 0.4.794: part 4's and part 5's, which a new ride had kept.
        +"|Joined|Robbed|CaughtDay|CoatGiven|Punished|SawTheft|Shoved|Stripped|AskedLeave|LeaveGiven|LeaveRefused|AteOf|RefusedOf|Objected|StoodCorliss|StandTaken|EatenDay|EatenLeave|Eaten|AteReader|Handed|RefusedReader|Words|Read|Shells|Hands|PackFrom|CalledRo|RoRefused|SawRoDeal|RuddAsked|RuddWon|RuddNo|RuddBox|Purse|SawAdaEaten|SawCorliss|SnowDay"
        // 0.4.799: part 10's, for the account.
        +"|StoodLyle|Stands|AskedOf|EatenGave|AteReaders|RefusedReaders|LetterOut|RobbedReaders|RobbedBy");
    /** For tests: whether a key of a reader's own is the stay's, forgotten on a new ride. */
    public static boolean stays(String key){return STAY.matcher(key).matches();}
    /** What of a reader's own record is a stay's, forgotten: on a new ride, and (0.4.777) when they walk the cut (LowryOut). */
    static void forget(CompoundTag own){
        for(var k:new String[]{"Kiosk","Committed",LowryThings.OWED,"LowryRun","RuddDay2","AdaDay2","LowryDay"})own.remove(k);
        for(var k:List.copyOf(own.getAllKeys()))if(STAY.matcher(k).matches())own.remove(k);
    }
    /** 0.4.777: a reader who walked the cut (LowryOut) off the stay's roll, and out of whatever else it keeps of them. */
    /** The final review of 0.4.798: a reader gone dead from the stay (eaten, or into the snow), kept by name for the passenger list, and let go. */
    static void lose(Run r,ServerPlayer p){r.lost.put(p.getUUID(),p.getGameProfile().getName());LowrySnow.seen(r,p);letGo(r,p.getUUID());}
    /** For tests: {@link #lose(Run,ServerPlayer)} on the copy at {@code b}. */
    public static void lose(BlockPos b,ServerPlayer p){var r=run(b);if(r!=null){lose(r,p);save(p.serverLevel(),r);}}
    static void letGo(Run r,UUID id){
        for(var set:List.of(r.roll,r.committed,r.down,r.table,r.stood,r.watchers,r.kept,r.boarded,r.offered))set.remove(id);
        r.at.remove(id);r.laid.remove(id);r.snow.remove(id);r.snowHide.remove(id);r.bus.remove(id);r.busSaid.remove(id);
    }
    /** A reader comes in: the copy's ride begins if it has none, and the reader is put aboard the coach the ride is in. */
    public static void arrive(ServerPlayer p,BlockPos b,CompoundTag own){
        if(b==null)return;var l=p.serverLevel();long now=l.getGameTime();
        // A reader whose old copy has since been given to another party, and whose stay there has begun, is not let into it: they are
        // sent back the way they came as soon as the House can take them (the final review of part 2). 0.4.826: so is one who had not
        // stepped down when the bay doors shut.
        if(closed(l.getServer(),b,p.getUUID())){TURNED_AWAY.put(p.getUUID(),b);return;}
        var r=RUNS.computeIfAbsent(b.asLong(),k->restore(l,b,p.getUUID(),now));r.now=now;
        // 0.4.777: the night the stay's readers rode in, for the morning after it (LowryOut).
        if(r.rideDay<0)r.rideDay=HouseCalendar.today(l.getServer());
        if(own.getLong("LowryRun")!=r.id){
            // A new ride: nothing of an old one is the reader's on it, neither what they carry nor what they bought, were owed or chose.
            LowryThings.reclaim(p);forget(own);own.putLong("LowryRun",r.id);
            // 0.4.774: the bar as they board, to be put back when they leave.
            LowryHunger.snapshot(p,own);
        }
        // The final review of part 6: a copy built before 0.4.795 has its field of snow carved, once.
        LowrySite.field(l,b);
        r.roll.add(p.getUUID());LowrySnow.loggedIn(r,p.getUUID());
        if(r.committed.contains(p.getUUID()))placeCommitted(l,r,p,own);else board(l,r,p);
        if(r.bayDown)own.putInt("LowryDay",r.day);
        board(l,r.base,r.day);
        LowryPeople.ride(l,r.base,state(r));
        send(p,r);save(l,r);
        // 0.4.777: a reader whose ticket the driver has torn is not given another (LowryOut).
        if(!r.boarded.contains(p.getUUID())&&!LowryThings.has(p,LowryRegistry.TICKET.get(),r.id,own))LowryThings.lend(p,LowryThings.ticket(p),r.id,own);
    }
    /** A reader logging back in to a copy still running comes in as on arrival: aboard the coach the ride is in, and fresh if the ride is
     * a new one. One whose copy was let go arrives again (LiteraryVignettes.returned). */
    /** The final review of part 5: a reader logging out with a box open has it closed first, before the server saves them, so what a catch
     * puts back in the box is not also kept on them, and what they held under the cursor goes back into their inventory. */
    @SubscribeEvent public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p&&p.containerMenu instanceof LowryBox.Menu)p.doCloseContainer();}
    @SubscribeEvent public static void loggedIn(PlayerEvent.PlayerLoggedInEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||LiteraryVignettes.current(p)!=PLACE||!IndianLakeRooms.inside(p,PLACE))return;
        var b=LiteraryVignettes.base(p,PLACE);if(b==null||run(b)==null)return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),PLACE);arrive(p,b,own);LiteraryVignettes.save(d,p.getUUID(),PLACE,own);
    }
    /** A reader who has stepped down is never put back aboard. They stay where they are, unless that is in a coach, where they are put
     * down on the bay at B's step. Once the bay doors are down (0.4.772), one who was aboard or on the bay, or who has been away while the
     * camp slept (their own LowryDay is not the stay's), wakes across their own chair, as if they had slept through it; 0.4.776: or at Rudd's
     * table, fed, if they have a place at it. 0.4.826: once the doors are open on day 19, one aboard B or on the bay is where they should be. */
    private static void placeCommitted(ServerLevel l,Run r,ServerPlayer p,CompoundTag own){
        // 0.4.795: one in the snow is where they stood, and the snow goes on (LowrySnow); the final review of part 6: on the road out too.
        if(LowrySnow.in(r,p.getUUID()))return;
        // 0.4.777: on the road out one back is put aboard R where they stand (LowryOut).
        if(r.leg==LowryRide.Leg.OUT)return;
        if(r.bayDown&&r.down.contains(p.getUUID())&&own.getInt("LowryDay")==r.day){down(l,r,p);return;}
        boolean coach=false;for(char c:new char[]{'R','K','B'})coach|=LowryCoach.aboard(r.base.offset(origin(c)),p.position());
        boolean bay=LowrySite.BAY.move(Vec3.atLowerCornerOf(r.base)).contains(p.position());
        boolean missed=own.getInt("LowryDay")!=r.day;
        if(r.doorsAt>=0&&!missed&&(bay||LowryCoach.aboard(r.base.offset(LowrySite.B),p.position())))return;
        if(r.bayDown&&(coach||bay||missed)){
            wake(l,r,p,List.copyOf(r.roll));LowryHunger.charge(own,r.day);
            // The final review of part 6: a reader at Rudd's table who was away over a dawn wakes at the table, fed, as at the dawn itself.
            if(missed&&r.table.contains(p.getUUID())&&p.isAlive())LowryStaff.wakeAtTable(l,r,p,own);
            return;
        }
        BlockPos to=coach?r.base.offset(LowrySite.B).offset(LowryCoach.STEP_OUT):null;
        if(to!=null){p.stopRiding();p.teleportTo(l,to.getX()+.5,to.getY(),to.getZ()+.5,Set.of(),p.getYRot(),p.getXRot());}
    }
    private static void board(ServerLevel l,Run r,ServerPlayer p){
        var o=r.base.offset(origin(r.leg.coach()));var off=r.at.getOrDefault(p.getUUID(),FIRST_STEP);
        p.stopRiding();p.teleportTo(l,o.getX()+off.x,o.getY()+off.y,o.getZ()+off.z,Set.of(),p.getYRot(),p.getXRot());
    }

    static List<ServerPlayer> readers(ServerLevel l,BlockPos b){
        var out=new ArrayList<ServerPlayer>();
        for(var p:l.players())if(LiteraryVignettes.inside(p,PLACE)&&LiteraryVignettes.current(p)==PLACE&&b.equals(LiteraryVignettes.base(p,PLACE)))out.add(p);
        return out;
    }
    /** 0.4.826: of the readers in the copy, those whose stay it is: they have stepped down. One about to be sent back the way they came
     * (arrive) keeps no night from coming, and wakes in no chair. */
    private static List<ServerPlayer> stay(Run r,List<ServerPlayer> in){return in.stream().filter(p->r.committed.contains(p.getUUID())).toList();}

    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(!TURNED_AWAY.isEmpty()&&e.getServer().getTickCount()%10==3)turnAway(e.getServer());
        if(RUNS.isEmpty())return;var l=e.getServer().getLevel(NovelRooms.dimension(PLACE));if(l==null)return;long now=l.getGameTime();
        for(var r:List.copyOf(RUNS.values())){
            r.tick++;r.now=now;
            var in=readers(l,r.base);
            if(in.isEmpty()){
                // A stay let go from memory is saved as it stands first, so it comes back as far into its day as it was (the final review
                // of part 3: the clock was saved only at events).
                if(++r.empty>=EMPTY_RESET){if(!r.bayDown)reset(l,r);else save(l,r);RUNS.remove(r.base.asLong());continue;}
                // 0.4.772: the day's clock stands while nobody is in the copy.
                r.dayStart++;r.roomAt++;if(r.nightAt>=0)r.nightAt++;
                // 0.4.777: and so does the road out.
                if(r.leg==LowryRide.Leg.OUT)r.legStart++;
            }else r.empty=0;
            ride(l,r,in,now);
            // 0.4.792: Lonnie, put off at the kiosk (LowryLonnie); whoever a reader sits beside on the coach (LowryBusTalk).
            LowryLonnie.tick(l,r,in);LowryBusTalk.tick(l,r,in);
            // 0.4.792: on the first evening, Odile sees the readers to bed (LowryBedtime).
            LowryBedtime.tick(l,r,in);
            // 0.4.777: the bus out (LowryOut); once the last reader on the roll is out the stay is over.
            LowryOut.tick(l,r,in);if(r.ended){reset(l,r);RUNS.remove(r.base.asLong());continue;}
            if(r.bayDown&&LowryPeople.walker(l,r,in))save(l,r);
            // 0.4.789: the scenes that move the camp's dead (LowryScenes).
            if(r.bayDown)LowryScenes.tick(l,r);
            // 0.4.793: the beatings (LowryBeat).
            if(r.bayDown)LowryBeat.tick(l,r);
            // 0.4.794: the afternoon meal (LowryMeal).
            LowryMeal.tick(l,r);
            // 0.4.794: on day 17, Gannett's crowd and Ada (LowryGannett).
            LowryGannett.tick(l,r);
            // 0.4.794: toward evening at stage 4, a living one (LowryPick).
            LowryPick.tick(l,r);
            // 0.4.795: the boy's run to his mother after a blow (LowryBlows).
            LowryBlows.tick(l,r);
            if(r.tick%20==7)LowryPeople.ensure(l,r.base,state(r),w->w==LowryPeople.WALKER&&r.walk>=0||LowryWatch.busy(r,w)||LowryLast.busy(r,w)||LowryOut.busy(r,w)||LowryScenes.busy(r,w)||LowryBeat.busy(r,w)||LowryBeat.shivers(r,w)||LowryMeal.busy(r,w)||LowryBlows.busy(r,w)||LowryGannett.busy(r,w)||LowryLonnie.busy(r,w)||LowryBedtime.busy(r,w));
            if(r.tick%20==7&&r.bayDown&&r.day>=2){LowryBox.breakOpen(l,r);LowryBox.shares(l,r);LowryFire.keep(l,r);}
            if(r.bayDown){var stay=stay(r,in);LowryHunger.press(r,stay);days(l,r,stay);}
            LowryStaff.tick(l,r);
            if(r.bayDown&&r.nightAt<0&&r.now>=r.roomAt){r.roomAt=r.now+LowryPeople.TALK_GAP;
                // 0.4.796: what is said after the camp's latest (LowryWords), once the day's lines for its dead are said.
                if(r.roomLine>=LowryDeaths.said(r).length&&LowryWords.after(l,r))save(l,r);else{int was=r.roomLine;r.roomLine=LowryPeople.room(l,r.base,state(r),r.roomLine);if(r.roomLine!=was)save(l,r);}}
        }
    }

    /**
     * 0.4.772, part 3: the days. A reader who lay down and is up again is let out of the dark. Once every reader in the copy has been
     * lying across the chairs a moment, the night comes (never on day 19): the dark for whoever is still up, and after it the dawn.
     */
    private static void days(ServerLevel l,Run r,List<ServerPlayer> in){
        LowryBox.blows(l,r);
        if(r.nightAt>=0){
            // 0.4.775: a watch night lasts until every watcher has lain down or left, at least the night and at most LowryWatch.WATCH_LIMIT.
            long t=r.now-r.nightAt;
            if(r.watch){if(LowryWatch.keep(r,in,false))send(l,r);if(!in.isEmpty())LowryWatch.tick(l,r);}
            if(r.watch?r.watchers.isEmpty()&&t>=NIGHT||t>=LowryWatch.WATCH_LIMIT:t>=NIGHT)dawn(l,r,in);
            return;
        }
        // 0.4.775: a reader caught at another camp's box who gets up is laid down again, until the dawn.
        for(var p:in)if(r.down.contains(p.getUUID())&&p.isAlive()&&!p.isSpectator()&&!p.isSleeping())down(l,r,p);
        for(var it=r.laid.entrySet().iterator();it.hasNext();){
            var e=it.next();var p=l.getServer().getPlayerList().getPlayer(e.getKey());
            if(p==null){it.remove();continue;}
            if(!p.isSleeping()){it.remove();HousePackets.send(p,new HouseFadePayload(1,0,FADE_OUT));}
        }
        // 0.4.788: the morning's ration, if no reader has set it by now (LowryRation).
        LowryRation.keep(l,r,in);
        // 0.4.793: the day's theft, after it (LowryTheft).
        LowryTheft.tick(l,r,in);
        // 0.4.798: Rudd's box, owed by a reader who left his prompt unanswered (LowryCards).
        LowryCards.tick(l,r,in);
        // 0.4.794: the failing asked for their leave (LowryLeave).
        LowryLeave.tick(l,r);
        // 0.4.774: at midday the camp eats what Odile set out that morning, watched or not.
        if(r.ate<r.day&&r.dayT()>=LowryBox.EAT_AT)meal(l,r);
        // 0.4.788: the camp's hours, each quarter of the day (LowryHours); on day 2, the count from Odile's hand (LowryCount).
        LowryHours.tick(l,r);LowryCount.hand(l,r,in);
        // 0.4.791: the morning's carry of the camp's dead (LowryCarry).
        LowryCarry.morning(l,r);
        // 0.4.777: day 19 (LowryLast).
        if(r.day>=LAST){LowryLast.tick(l,r,in);return;}
        LowryWatch.keep(r,in,true);
        // 0.4.776: on day 17, Walt's leave and Ada's.
        LowryLetter.tick(l,r,in);
        // The evening: the readers' hum drops (LowryRideClient) and the room dozes (LowryPeople.spot); two minutes on, the day ends anyway.
        boolean evening=evening(r);if(evening!=r.toldEvening){r.toldEvening=evening;send(l,r);}
        if(r.dayT()>=DAY_LENGTH+EVENING){
            // Honor an explicitly advanced event even at the end of the day. Do not hold an idle camp forever.
            if(r.pickNow&&LowryPick.due(r)||r.readerAsk||r.mealNow&&LowryMeal.due(r)||LowryDay.underWay(r))return;
            night(l,r,in);return;
        }
        if(r.spoke<r.day&&r.day<SPEAK_AT.length&&r.dayT()>=SPEAK_AT[r.day]&&LowryTexts.speaker(r.day)!=null)speak(l,r,in);
        int asleep=0,awake=0;
        for(var p:in){
            // 0.4.795: a reader in the snow is not waited for (LowrySnow).
            if(!p.isAlive()||p.isSpectator()||LowrySnow.in(r,p.getUUID()))continue;
            // 0.4.775: a reader on watch counts as settled.
            if(r.watchers.contains(p.getUUID())){asleep++;continue;}
            Long at=r.laid.get(p.getUUID());
            if(at!=null&&p.isSleeping()&&r.now-at>=SETTLE)asleep++;else awake++;
        }
        // 0.4.791: the camp does not bed down while it has its dead to carry, or a scene under way; the evening's limit ends the day anyway.
        // 0.4.793: nor while a beating is (LowryBeat). 0.4.794: nor while the afternoon meal is, short of the eating (LowryMeal).
        // The final review of part 5: nor while the day's killing or its meal is still due; lying down early brings them on now.
        // Each is brought on whatever else is under way or due; it waits on those in its own turn. 0.4.826: nor while Ada is being cut (LowryDay).
        if(asleep>0&&awake==0){
            boolean meal=LowryMeal.due(r),pick=LowryPick.due(r);
            if(meal)r.mealNow=true;
            if(pick)r.pickNow=true;
            if(!meal&&!pick&&!LowryDay.underWay(r)&&!LowryCarry.due(r))night(l,r,in);
        }
    }
    /** The loudspeaker gives the day's line, once: each reader in the building hears it (LowryRideClient chimes and captions it) and
     * keeps it in their journal under the day. */
    static void speak(ServerLevel l,Run r,List<ServerPlayer> in){
        var line=LowryTexts.speaker(r.day);r.spoke=r.day;r.spokeAt=r.now;var o=Vec3.atLowerCornerOf(r.base);
        for(var p:in){
            if(!LowrySite.building(p.position().subtract(o)))continue;
            var where=TalkHistory.where(p);TalkHistory.heard(p,"said/"+where+"/"+TalkHistory.day(p),LowryTexts.SPEAKER_WHO,LowryTexts.SPEAKER_WHO,where,line);
        }
        save(l,r);send(l,r);
    }
    /** The midday meal: the six eat what is in their laps, and the camp's stage is worked out. 0.4.788: in the waking day at
     * {@link LowryBox#EAT_AT}, or, if the night comes first, as the night steps the hours of the day past it (LowryHours.finish). */
    static void meal(ServerLevel l,Run r){
        // 0.4.789: who had something to eat, to be seen eating it (LowryPeople).
        long m=0;for(int w=0;w<LowryBox.SIX;w++)if(!r.share.get(w).isEmpty()&&!r.dying.containsKey(w)&&!LowryDeaths.gone(r,w))m|=1L<<w;
        r.eating=m;r.ateAt=r.now;
        // 0.4.794: crackers in their hands, not the afternoon's meat (LowryMeal).
        LowryMeal.clear(l,r);
        r.ate=r.day;for(int w=0;w<LowryBox.SIX;w++)LowryBox.eat(r,w);LowryHours.stage(r);LowryBox.shares(l,r);save(l,r);
    }
    /** The night: the dark for every reader in the copy not already lying in it. 0.4.775: with a reader on watch, a watch night
     * (LowryWatch): the watchers' dark is short and their lights low, and everyone else's dark is held to the dawn. */
    static void night(ServerLevel l,Run r,List<ServerPlayer> in){
        r.nightAt=r.now;
        // 0.4.789: whatever the camp was doing with its dead is done (LowryScenes).
        LowryScenes.finish(l,r);
        // 0.4.793: and every beating (LowryBeat).
        LowryBeat.finish(l,r);
        // 0.4.791: on day 17, Ada dead by now and in Gannett's corner (LowryCarry).
        LowryCarry.night(r);
        // 0.4.788: a ration nobody set is set out before they sleep (LowryRation).
        LowryRation.dusk(l,r,in);
        // 0.4.788: the quarters left of the day, before the power can go (LowryHours).
        LowryHours.finish(l,r);
        // 0.4.794: the afternoon meal finished, or the one the day was owed eaten (LowryMeal).
        LowryMeal.night(l,r);
        // 0.4.794: and on day 17 Gannett's crowd's (LowryGannett).
        LowryGannett.night(l,r);
        LowryWatch.begin(l,r);
        // 0.4.776: after day 14 the power goes as the night comes.
        LowryFire.night(l,r);
        for(var p:in){
            // 0.4.795: the night does not come down on a reader in the snow (LowrySnow).
            if(LowrySnow.in(r,p.getUUID()))continue;
            if(r.watchers.contains(p.getUUID()))HousePackets.send(p,new HouseFadePayload(LowryWatch.DARK_IN,LowryWatch.DARK_HOLD,LowryWatch.DARK_OUT));
            else if(!r.laid.containsKey(p.getUUID()))HousePackets.send(p,new HouseFadePayload(FADE_IN,r.watch?FADE_HOLD:NIGHT+40,FADE_OUT));
        }
        save(l,r);if(r.watch)send(l,r);
    }
    /**
     * The dawn, in the dark: the passenger who walks out is gone if they had not gone on day 2; the board turns to the next of its days; everyone
     * is set where it puts them at once (no reader can see); and each reader in the copy wakes across their own chair.
     */
    static void dawn(ServerLevel l,Run r,List<ServerPlayer> in){
        r.nightAt=-1;r.toldEvening=false;
        // 0.4.775: what the night held, watched or not, is kept before the day turns.
        LowryWatch.end(l,r);LowryGannett.dawn(r);
        if(r.day==1&&!r.walked)walkedOut(l,r);
        // 0.4.774: what was set out and not eaten went before they slept.
        for(int w=0;w<LowryBox.SIX;w++)LowryBox.eat(r,w);
        int from=r.day;toDay(l,r.base,r.day+1);
        // 0.4.788: the days the board skipped pass, and whoever died in the night or in them is found (LowryHours).
        LowryHours.dawn(l,r,from);
        // 0.4.776: who dies by the story, before the shares and the other camps' eating. 0.4.788: then the camp's stage.
        LowryDeaths.dawn(r);LowryHours.stage(r);
        // 0.4.793: the downed are up (LowryBeat).
        LowryBeat.dawn(r);LowryBlows.dawn(r);
        // 0.4.776: the staff door broken in from day 14, the shelf raided from day 17.
        LowryStaff.dawn(l,r);
        // 0.4.776: the power stays gone; the bins from day 17, cold from day 19.
        LowryFire.keep(l,r);
        // 0.4.789: the blood of the day before has dried.
        LowryScenes.dry(l,r);
        // 0.4.794: into day 19, Walt found cut (LowryMeal).
        LowryMeal.dawn(l,r);
        // 0.4.777: day 19's room.
        LowryLast.dawn(l,r);
        // 0.4.775: nobody is held down past the night; each other camp eats from its box, from the morning after the one that filled it.
        r.down.clear();LowryBox.eatOthers(r);
        // On day 4 the machines are broken open and counted, and each camp's share goes into its box; from then Odile sets out the morning's.
        if(r.day>=2)LowryBox.breakOpen(l,r);
        var roll=List.copyOf(r.roll);
        var woken=new ArrayList<ServerPlayer>();for(var id:roll)for(var p:in)if(p.getUUID().equals(id)&&r.committed.contains(id)&&p.isAlive()&&!LowrySnow.in(r,id))woken.add(p);
        // 0.4.776: a reader at Rudd's table has no share set out (LowryStaff).
        woken.removeIf(p->r.table.contains(p.getUUID()));
        // 0.4.788: a morning owed for a theft is still gone at the dawn; otherwise the ration waits for a reader to set it (LowryRation).
        if(LowryBox.owe(r,woken.size()))r.rationed=r.day;
        LowryBox.shares(l,r);
        LowryPeople.settle(l,r.base,state(r));
        r.laid.clear();
        var d=LabyrinthData.get(l.getServer());
        for(var p:in){
            // 0.4.795: a reader in the snow is left where they are (LowrySnow); the day is theirs all the same.
            boolean snow=LowrySnow.in(r,p.getUUID());
            if(!snow)wake(l,r,p,roll);var own=LiteraryVignettes.personal(d,p.getUUID(),PLACE);own.putInt("LowryDay",r.day);LowryHunger.charge(own,r.day);
            if(!snow&&r.table.contains(p.getUUID())&&r.committed.contains(p.getUUID())&&p.isAlive())LowryStaff.wakeAtTable(l,r,p,own);
            if(!snow)LowryRation.tell(r,p);
            LiteraryVignettes.save(d,p.getUUID(),PLACE,own);
        }
        save(l,r);send(l,r);
    }
    /** 0.4.775: a reader caught, laid across their own chair in the dark until the dawn. They count as lying down for the night's coming. */
    static void down(ServerLevel l,Run r,ServerPlayer p){
        var head=r.base.offset(own(List.copyOf(r.roll),p.getUUID()));
        if(p.isSleeping())p.stopSleeping();
        p.stopRiding();p.teleportTo(l,head.getX()+.5,head.getY()+SEAT,head.getZ()+.5,Set.of(),p.getYRot(),0);
        lay(p,head);r.laid.put(p.getUUID(),r.now);r.watchers.remove(p.getUUID());
        HousePackets.send(p,new HouseFadePayload(FADE_IN,FADE_HOLD,FADE_OUT));
    }
    /** A reader woken across their own chair, the dark going. Lying there is not lying down: to end the day they lie down again. */
    static void wake(ServerLevel l,Run r,ServerPlayer p,List<UUID> roll){
        var head=r.base.offset(own(roll,p.getUUID()));
        if(p.isSleeping())p.stopSleeping();
        p.stopRiding();p.teleportTo(l,head.getX()+.5,head.getY()+SEAT,head.getZ()+.5,Set.of(),p.getYRot(),0);
        lay(p,head);
        HousePackets.send(p,new HouseFadePayload(1,0,FADE_OUT));
    }

    /** Each reader turned away goes back the way they came once the House is free to take them, or is let go once they are no longer in
     * the copy at all. */
    private static void turnAway(net.minecraft.server.MinecraftServer s){
        for(var it=TURNED_AWAY.entrySet().iterator();it.hasNext();){
            var e=it.next();var p=s.getPlayerList().getPlayer(e.getKey());
            if(p==null||!e.getValue().equals(LiteraryVignettes.base(p,PLACE))||!IndianLakeRooms.inside(p,PLACE)){it.remove();continue;}
            if(!LabyrinthDoors.isBusy(p)&&(LabyrinthDoors.finishTakeAndReturn(p,PLACE)||LabyrinthDoors.sendBack(p,4,10,24,q->{})))it.remove();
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
            // 0.4.792: and never with Lonnie still aboard (LowryLonnie).
            if(open&&t>=LowryRide.KIOSK_MIN_TICKS&&in.stream().allMatch(p->LowryCoach.aboard(k,p.position()))&&LowryLonnie.off(r)){open=false;r.doorShutAt=now;send(l,r);save(l,r);}
            if(open!=r.kioskOpen){r.kioskOpen=open;LowryCoach.setFrontDoor(l,k,open);if(open)LowryPeople.call(l,r.base);}
        }
        if(r.leg==LowryRide.Leg.AT_BAY)bay(l,r,in,t);
        if(LowryRide.ends(r.leg,t,r.sinceShut(now))){
            char from=r.leg.coach();r.leg=r.leg.next();r.legStart=now;r.doorShutAt=-1;
            LowryLonnie.legChanged(r);swap(l,r.base,from,r.leg.coach());LowryPeople.ride(l,r.base,state(r));send(l,r);save(l,r);
            if(r.leg==LowryRide.Leg.OUT)LowryOut.away(l,r,in);
        }
    }

    /** The bay: a reader whose feet are on it, clear of B, has stepped down and is committed to the run. B's door stands open while
     * anyone is still to choose or is in B at all, and never once the bay doors are down. The bay doors roll down once every reader in
     * the copy is in the waiting room, stepped down, and none of the busmates is still aboard; a reader who is gone does not hold them up
     * (the camp goes on without them). */
    private static void bay(ServerLevel l,Run r,List<ServerPlayer> in,int t){
        var coach=r.base.offset(LowrySite.B);var bay=LowrySite.BAY.move(Vec3.atLowerCornerOf(r.base));
        for(var p:in)if(!r.committed.contains(p.getUUID())&&bay.contains(p.position())&&LowryCoach.clear(coach,p.getBoundingBox()))commit(l,r,p);
        boolean open=t>=LowryRide.DOOR_OPENS_AT&&!r.bayDown&&in.stream().anyMatch(p->!r.committed.contains(p.getUUID())||!LowryCoach.clear(coach,p.getBoundingBox()));
        if(open!=r.bayOpen){r.bayOpen=open;LowryCoach.setFrontDoor(l,coach,open);}
        if(r.bayDown||open||in.stream().noneMatch(p->r.committed.contains(p.getUUID()))){r.readyAt=-1;return;}
        var room=LowrySite.WAITING_ROOM.move(Vec3.atLowerCornerOf(r.base));
        for(var p:in)if(!(r.committed.contains(p.getUUID())&&room.contains(p.position()))){r.readyAt=-1;return;}
        // The busmates go in ahead of the reader (LowryPeople), unseen; the doors wait a while for one still aboard, then come down, and
        // whoever is left goes in behind them once nobody watches their seat.
        if(r.readyAt<0)r.readyAt=r.now;
        if(LowryPeople.aboard(l,r.base,LowrySite.B)&&r.now-r.readyAt<BUSMATE_WAIT)return;
        // 0.4.826: the stay is theirs who stepped down. One who left the coach on the way, or dropped out of it, has no place kept: the stay
        // could never end without them, and the copy would hold them to it.
        for(var id:List.copyOf(r.roll))if(!r.committed.contains(id))letGo(r,id);
        r.bayDown=true;r.dayStart=r.now;LowrySite.bayDoors(l,r.base,true,true);save(l,r);
    }
    private static void commit(ServerLevel l,Run r,ServerPlayer p){
        r.committed.add(p.getUUID());
        var d=LabyrinthData.get(l.getServer());var own=LiteraryVignettes.personal(d,p.getUUID(),PLACE);own.putLong("Committed",r.id);
        LowryHunger.takeOver(p,own,r.day);
        LiteraryVignettes.save(d,p.getUUID(),PLACE,own);save(l,r);
    }

    /** Every reader aboard one still coach is moved into the other by the offset between them, keeping where they stand, which way they
     * face and how they are moving. 0.4.792: one sat in a seat is sat in the same seat of the next coach (the move itself stands them
     * up); if it cannot be had, they stand where they were put. 0.4.826: a game of cards goes with them (CardTables), but at Lowry, where
     * everyone gets off, it is over. */
    static void swap(ServerLevel l,BlockPos base,char from,char to){
        var a=base.offset(origin(from));var d=origin(to).subtract(origin(from));
        for(var p:readers(l,base))if(LowryCoach.aboard(a,p.position())){
            var sat=p.getVehicle() instanceof io.github.knaitoe.theoldesthouse.house.SeatEntity seat?seat.support().offset(d):null;
            float yaw=p.getYRot(),pitch=p.getXRot();
            p.teleportTo(l,p.getX()+d.getX(),p.getY()+d.getY(),p.getZ()+d.getZ(),EnumSet.allOf(RelativeMovement.class),yaw,pitch);
            if(sat!=null&&io.github.knaitoe.theoldesthouse.house.HouseSitting.sit(p,sat)){p.setYRot(yaw);p.setYHeadRot(yaw);}
            if(to!='B')CardTables.moved(p,new Vec3(d.getX(),d.getY(),d.getZ()));
        }
    }
    /** 0.4.826: sat in one of the coach's own seats, which a reader held to the stay may do as well as anyone (LiteraryVignettes stands a held
     * reader up out of whatever else they ride). */
    static boolean seated(ServerPlayer p){
        return LiteraryVignettes.current(p)==PLACE&&p.getVehicle() instanceof io.github.knaitoe.theoldesthouse.house.SeatEntity s&&LowryBlock.is(p.serverLevel().getBlockState(s.support()),LowryBlock.Kind.SEAT);
    }

    /** The ride as {@code p} has it; 0.4.775: with whether they are keeping a watch night, their lights low. */
    private static LowryRidePayload payload(Run r,ServerPlayer p){
        return new LowryRidePayload(r.base.offset(origin(r.leg.coach())),r.leg.ordinal(),r.legStart,r.doorShutAt,r.day,evening(r),r.spokeAt,r.nightAt>=0&&r.watch&&r.watchers.contains(p.getUUID()),r.doorsAt>=0);
    }
    /** For tests: the ride as it would be sent to this reader now, or null if the copy is not running. */
    @Nullable public static LowryRidePayload ride(BlockPos b,ServerPlayer p){var r=run(b);return r==null?null:payload(r,p);}
    private static void send(ServerPlayer p,Run r){PacketDistributor.sendToPlayer(p,payload(r,p));}
    static void send(ServerLevel l,Run r){for(var p:readers(l,r.base))PacketDistributor.sendToPlayer(p,payload(r,p));}

    /** The copy's ride as saved, if the arriving reader was in it; else a new ride from the start. */
    private static Run restore(ServerLevel l,BlockPos b,UUID reader,long now){
        var saved=LabyrinthData.get(l.getServer()).state(STATE).getCompound(Long.toString(b.asLong()));
        var readers=saved.getList("Readers",Tag.TAG_STRING);boolean theirs=false;
        for(int i=0;i<readers.size();i++)if(readers.getString(i).equals(reader.toString()))theirs=true;
        // A stay that has begun is never cleared for someone not on its roll (arrive turns them away before this).
        if(!theirs){if(!saved.isEmpty()&&!saved.getBoolean("BayDown"))tidy(l,b,false);return new Run(b,now);}
        var r=new Run(b,saved.getLong("Run"));r.now=now;
        try{r.leg=LowryRide.Leg.valueOf(saved.getString("Leg"));}catch(IllegalArgumentException e){r.leg=LowryRide.Leg.TO_KIOSK;}
        r.legStart=saved.getLong("LegStart");r.doorShutAt=saved.getLong("DoorShutAt");
        for(int i=0;i<readers.size();i++)try{r.roll.add(UUID.fromString(readers.getString(i)));}catch(IllegalArgumentException ignored){}
        var down=saved.getList("Committed",Tag.TAG_STRING);
        for(int i=0;i<down.size();i++)try{r.committed.add(UUID.fromString(down.getString(i)));}catch(IllegalArgumentException ignored){}
        if(saved.contains("Box")){r.box=new LowryBox.Stock(r.id);r.box.fromTag(saved.getList("Box",Tag.TAG_COMPOUND),l.registryAccess());}
        if(saved.contains("Need")){var n=saved.getIntArray("Need");for(int i=0;i<Math.min(LowryBox.SIX,n.length);i++)r.need[i]=Math.max(0,Math.min(LowryHunger.MAX,n[i]));}
        r.ate=saved.contains("Ate")?saved.getInt("Ate"):-1;
        if(saved.contains("Stock")){var n=saved.getIntArray("Stock");int k=0;for(var m:r.stock)for(int i=0;i<m.length;i++,k++)if(k<n.length)m[i]=Math.max(0,Math.min(LowryBox.STOCK[i],n[k]));}
        r.drawer=saved.getBoolean("Drawer");
        var others=saved.getCompound("Others");
        for(var c:LowryPeople.Camp.values())if(c!=LowryPeople.Camp.ASHBY&&c.ordinal()<r.others.length&&others.contains(c.name())){r.others[c.ordinal()]=new LowryBox.Stock(r.id);r.others[c.ordinal()].fromTag(others.getList(c.name(),Tag.TAG_COMPOUND),l.registryAccess());}
        var owed=saved.getList("Owed",Tag.TAG_STRING);for(int i=0;i<owed.size();i++)try{var c=LowryPeople.Camp.valueOf(owed.getString(i));if(c!=LowryPeople.Camp.ASHBY&&c!=LowryPeople.Camp.NONE)r.owed.add(c);}catch(IllegalArgumentException ignored){}
        var downs=saved.getList("Down",Tag.TAG_STRING);for(int i=0;i<downs.size();i++)try{r.down.add(UUID.fromString(downs.getString(i)));}catch(IllegalArgumentException ignored){}
        r.hungry=saved.contains("Hungry")?saved.getInt("Hungry"):-1;
        r.gilHurt=saved.getInt("GilHurt");r.roTook=saved.getBoolean("RoTook");LowryDeaths.restore(r,saved);LowryHours.restore(r,saved);LowryScenes.restore(r,saved);LowryRegard.restore(r,saved);r.counted=saved.getBoolean("Counted");
        var table=saved.getList("Table",Tag.TAG_STRING);for(int i=0;i<table.size();i++)try{r.table.add(UUID.fromString(table.getString(i)));}catch(IllegalArgumentException ignored){}
        r.letter=saved.hasUUID("Letter")?saved.getUUID("Letter"):null;r.letterTo=saved.hasUUID("LetterTo")?saved.getUUID("LetterTo"):null;r.leave=saved.getInt("Leave");r.carried=saved.contains("CarriedDay")?saved.getInt("CarriedDay"):-1;
        // 0.4.791: a stay saved before it keeps only Walt's leave, if he had said it.
        var leaves=saved.getIntArray("Leaves");for(int w=0;w<LowryBox.SIX;w++)r.leaves[w]=w<leaves.length?Math.max(LowryCarry.NONE,Math.min(LowryCarry.REFUSED,leaves[w])):LowryCarry.NONE;
        if(!saved.contains("Leaves")&&(r.leave&1)!=0)r.leaves[LowryPeople.WALT]=LowryCarry.GIVEN;r.doorsAt=saved.contains("DoorsAt")?saved.getLong("DoorsAt"):-1;
        r.stand=Math.max(0,Math.min(2,saved.getInt("Stand")));
        // 0.4.794: a stay saved before it had only Ro to take.
        r.ruddTakes=saved.contains("RuddTakes")?Math.max(-1,Math.min(LowryBox.SIX-1,saved.getInt("RuddTakes"))):r.stand==1?LowryPeople.RO:-1;
        LowryPick.restore(r,saved);LowrySnow.restore(r,saved);LowryBlows.restore(r,saved);LowryWords.restore(r,saved);r.rudd=saved.contains("Rudd")?Math.max(-1,Math.min(LowryLast.DONE,saved.getInt("Rudd"))):-1;r.ruddLeg=saved.getLong("RuddLeg");
        r.ruddAt=saved.contains("RuddAt")?saved.getLong("RuddAt"):-1;r.settledAt=saved.contains("SettledAt")?saved.getLong("SettledAt"):-1;
        r.plate=saved.contains("PlateStep")?Math.max(-1,Math.min(1,saved.getInt("PlateStep"))):-1;r.plateAt=saved.contains("PlateAt")?saved.getLong("PlateAt"):-1;r.plateLeg=saved.contains("PlateLeg")?saved.getLong("PlateLeg"):-1;
        r.rideDay=saved.contains("RideDay")?saved.getLong("RideDay"):-1;LowryLonnie.restore(r,saved);
        {var boarded=saved.getList("Boarded",Tag.TAG_STRING);for(int i=0;i<boarded.size();i++)try{r.boarded.add(UUID.fromString(boarded.getString(i)));}catch(IllegalArgumentException ignored){}}
        {var w=saved.getIntArray("WalkAt");for(int i=0;i<Math.min(w.length,r.walkAt.length);i++)r.walkAt[i]=Math.max(0,w[i]);}
                r.power=!saved.contains("Power")||saved.getBoolean("Power");r.fuel=saved.contains("Fuel")?saved.getInt("Fuel"):-1;
                r.key=saved.getBoolean("Key");r.map=saved.getBoolean("Map");r.shelf=saved.contains("Shelf")?Math.max(0,Math.min(LowryStaff.SHELF,saved.getInt("Shelf"))):LowryStaff.SHELF;r.doorOpenAt=saved.contains("DoorOpenAt")?saved.getLong("DoorOpenAt"):-1;
        if(saved.contains("Given")){var n=saved.getIntArray("Given");for(int i=0;i<Math.min(r.given.length,n.length);i++)r.given[i]=Math.max(0,n[i]);}
        var shares=saved.getList("Shares",Tag.TAG_LIST);
        for(int i=0;i<Math.min(LowryBox.SIX,shares.size());i++){var one=shares.getList(i);for(int k=0;k<one.size();k++){var s=ItemStack.parseOptional(l.registryAccess(),one.getCompound(k));if(!s.isEmpty())r.share.get(i).add(s);}}
        r.bayDown=saved.getBoolean("BayDown");r.day=Math.max(0,Math.min(BOARD.length-1,saved.getInt("Day")));r.dayStart=now-Math.max(0,saved.getInt("DayT"));r.roomLine=saved.getInt("RoomLine");r.spoke=saved.contains("Spoke")?saved.getInt("Spoke"):-1;r.walked=saved.getBoolean("Walked");
        // 0.4.788: a stay saved before the ration was set by readers had its morning's set out at the dawn (LowryRation).
        r.rationed=saved.contains("Rationed")?saved.getInt("Rationed"):r.box!=null?r.day:-1;
        // 0.4.793: the beatings, last, since one saved is done as it comes back, on the day, the gauges and the laps restored (LowryBeat).
        LowryBeat.restore(r,saved);
        LowryTheft.restore(r,saved);LowryPockets.restore(r,saved);LowryLeave.restore(r,saved);LowryMeal.restore(r,saved);
        return r;
    }
    static void save(ServerLevel l,Run r){
        var d=LabyrinthData.get(l.getServer());var all=d.state(STATE);var t=new CompoundTag();
        t.putLong("Run",r.id);t.putString("Leg",r.leg.name());t.putLong("LegStart",r.legStart);t.putLong("DoorShutAt",r.doorShutAt);
        var readers=new ListTag();for(var id:r.roll)readers.add(StringTag.valueOf(id.toString()));t.put("Readers",readers);
        var down=new ListTag();for(var id:r.committed)down.add(StringTag.valueOf(id.toString()));t.put("Committed",down);t.putBoolean("BayDown",r.bayDown);
        if(r.box!=null)t.put("Box",r.box.createTag(l.registryAccess()));
        t.putIntArray("Need",r.need);t.putInt("Ate",r.ate);
        var stock=new int[r.stock.length*LowryBox.STOCK.length];int k=0;for(var m:r.stock)for(int n:m)stock[k++]=n;t.putIntArray("Stock",stock);t.putBoolean("Drawer",r.drawer);t.putIntArray("Given",r.given);
        var others=new CompoundTag();for(var c:LowryPeople.Camp.values())if(c.ordinal()<r.others.length&&r.others[c.ordinal()]!=null)others.put(c.name(),r.others[c.ordinal()].createTag(l.registryAccess()));t.put("Others",others);
        var owed=new ListTag();for(var c:r.owed)owed.add(StringTag.valueOf(c.name()));t.put("Owed",owed);
        var downs=new ListTag();for(var id:r.down)downs.add(StringTag.valueOf(id.toString()));t.put("Down",downs);t.putInt("Hungry",r.hungry);t.putInt("GilHurt",r.gilHurt);t.putBoolean("RoTook",r.roTook);LowryDeaths.save(r,t);LowryHours.save(r,t);LowryScenes.save(r,t);LowryRegard.save(r,t);LowryBeat.save(r,t);LowryTheft.save(r,t);LowryPockets.save(r,t);LowryLeave.save(r,t);LowryMeal.save(r,t);LowryPick.save(r,t);LowrySnow.save(r,t);LowryBlows.save(r,t);LowryWords.save(r,t);t.putBoolean("Counted",r.counted);t.putInt("Rationed",r.rationed);t.putBoolean("Key",r.key);t.putBoolean("Map",r.map);
        var table=new ListTag();for(var id:r.table)table.add(StringTag.valueOf(id.toString()));t.put("Table",table);t.putBoolean("Power",r.power);t.putInt("Fuel",r.fuel);if(r.letter!=null)t.putUUID("Letter",r.letter);if(r.letterTo!=null)t.putUUID("LetterTo",r.letterTo);t.putInt("Leave",r.leave);t.putInt("CarriedDay",r.carried);t.putIntArray("Leaves",r.leaves.clone());t.putInt("Shelf",r.shelf);t.putLong("DoorOpenAt",r.doorOpenAt);
        var shares=new ListTag();for(var lap:r.share){var one=new ListTag();for(var s:lap)if(!s.isEmpty())one.add(s.save(l.registryAccess()));shares.add(one);}t.put("Shares",shares);
        t.putInt("Day",r.day);t.putInt("DayT",r.dayT());t.putInt("RoomLine",r.roomLine);t.putInt("Spoke",r.spoke);t.putBoolean("Walked",r.walked);t.putLong("DoorsAt",r.doorsAt);t.putInt("Stand",r.stand);t.putInt("RuddTakes",r.ruddTakes);t.putInt("Rudd",r.rudd);t.putLong("RuddLeg",r.ruddLeg);t.putLong("RuddAt",r.ruddAt);t.putLong("SettledAt",r.settledAt);t.putIntArray("WalkAt",r.walkAt);t.putInt("PlateStep",r.plate);t.putLong("PlateAt",r.plateAt);t.putLong("PlateLeg",r.plateLeg);
        t.putLong("RideDay",r.rideDay);t.putInt("Lonnie",r.lonnie);var boarded=new ListTag();for(var id:r.boarded)boarded.add(StringTag.valueOf(id.toString()));t.put("Boarded",boarded);
        all.put(Long.toString(r.base.asLong()),t);d.setState(STATE,all);
    }
    /** A copy let go: its coaches' doors shut, its bay doors up as built, and its saved ride forgotten. */
    private static void reset(ServerLevel l,Run r){
        LowryScenes.tidy(l,r);tidy(l,r.base,r.bayDown);
        var d=LabyrinthData.get(l.getServer());var all=d.state(STATE);all.remove(Long.toString(r.base.asLong()));d.setState(STATE,all);
    }
    /** The coaches' doors shut, the bay doors put back up and the front leaves shut, quietly, the board back to the first day, and the
     * people gone, for the next party; 0.4.777: and what the days did put back, the lights lit, the bins gone, the staff door shut, day 19's
     * room put away and R's seat and clock as they were. */
    private static void tidy(ServerLevel l,BlockPos b,boolean bayDown){
        LowryCoach.setFrontDoor(l,b.offset(LowrySite.K),false,false);LowryCoach.setFrontDoor(l,b.offset(LowrySite.B),false,false);
        LowryPeople.clear(l,b);board(l,b,0);LowrySite.frontLeaves(l,b,false,false);LowryBox.tidy(l,b);
        LowryFire.tidy(l,b);LowryStaff.tidy(l,b);LowryLast.tidy(l,b);LowryOut.tidy(l,b);
        if(bayDown)LowrySite.bayDoors(l,b,false,false);
    }
}
