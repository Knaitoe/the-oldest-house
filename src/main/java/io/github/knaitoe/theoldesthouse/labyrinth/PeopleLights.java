package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseWatchers;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.network.EndingKeepsakePayload;
import io.github.knaitoe.theoldesthouse.network.HouseFadePayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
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
 * docs/design/specs/2026-12-12-people-lights-rework-design.md), after the title story of Stephen Graham Jones's collection. The
 * houseguest's evening of 0.4.253 is gone. The reader walks in off the drive to a house still unfinished, with the loft open over the
 * foyer and a mattress on its boards, and sleeps there as Mark, on the left; Kelly goes over the edge in the night and the reader is
 * counted on how long they took to reach the stair. Two days and two nights follow in the finished house: the first pull heard from
 * the desk, the night round and the bite, Stan's check under the coffee pot, the lip of the stair and the spare chair, lemonade and tea
 * dropping into sawdust, the door that is shut or is not. It ends sold (the phone, Stan's truck, the house lit and empty behind) or
 * stayed (the garage's back door, reached on hands). Every small thing the reader did or did not do is counted and said back in the
 * account.
 * <p>
 * The evening belongs to the house (its base): up to {@link #PARTY} readers spend it together (SceneInstances), the first through the
 * gate as Mark and the rest as companions, each with their own record. A friend may come in on it until its last night ({@link #closed});
 * whoever has finished the house before, or walks in on that night, is only passing through. It starts again from the beginning when none
 * of those it belongs to has been in it for five seconds. Nothing in it can kill: the bite takes one heart, and a fall inside the house
 * none. Sleep is a forced pose and a held body, not a bed, because the loft has no bed and several readers sleep in one house, each in a
 * place of their own (PeopleLightsRest); the house is rebuilt while the screen is dark.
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
    /** 0.4.822: Kelly as a man (the actor's marks bit 1) wears his own skin; the review's art pass: the other wears its own, dark, with the deer's eyes and bare feet. */
    @Nullable public static String dressed(int phase,int marks){return phase==LIKENESS?(marks&1)!=0?"people_likeness_m":"people_likeness":kelly(phase)&&(marks&1)!=0?"people_kelly_m":null;}
    /** The review's art pass: the deer by Stan's truck is the House's elk body drawn smaller in a mule deer's winter coat; its scale, which every client is sent, is how the renderer knows it. */
    public static final double DEER_SCALE=.75;
    public static boolean deer(LiteraryElk a){return a.getScale()<.9F;}
    /** The story's stages. */
    public static final int WALK_IN=0,PROLOGUE=1,MORNING_AFTER=2,FIRST_DAY=3,FIRST_NIGHT=4,STAN_MORNING=5,SECOND_DAY=6,LAST_EVENING=7,LAST_NIGHT=8,LAST_MORNING=9,SOLD_MORNING=10,OVER=11;
    public static final int EMPTY_RESET=100;
    /** 0.4.830: how many spend the nights in one house, and how many places each of its darks has (PeopleLightsRest). */
    public static final int PARTY=4;
    /** Ticks: each timed sleep; Stan after the waking; a beat's default timeout; the long waits of the second day and the last evening; lunch; the first pull; the night round; the lip; the sick spell; the likeness; the door cue; the closing lines; the backward walk. */
    public static final int DARK=200,STAN_COMES=1800,BEAT=2400,LONG_WAIT=3600,LUNCH_WAIT=3600,FIRST_PULL_AFTER=600,ROUND_LENGTH=3400,LIP_PUSHES=4,NAUSEA=100,LOOKED_UP_SHOWN=20,DOOR_CUE_AFTER=400,CLOSING_GAP=40,BACKWARD_WALK=60;
    /** The straw's fall from the loft to the splash; how long a reader lies on their belly after it; how far back the loft counts as "within reach of the edge". */
    static final int STRAW_FALL=20,BELLY_DOWN=40;
    /** 0.4.822: the dark between the gate and the loft. */
    static final int OPENING=80;static final double EDGE_REACH=3.5;
    /** 0.4.823: how long the rug waits; the shower before the second day says it anyway; the cue to the spare chair; the cue to the couch; how long the sold morning waits for someone to walk out. */
    static final int RUNNER_WAIT=1200,SHOWER_WAIT=1200,CHAIR_CUE=1800,COUCH_CUE=600,SOLD_WAIT=3600;
    static Vec3 v(double x,double y,double z){return new Vec3(x,y,z);}
    static Vec3 at(BlockPos p){return Vec3.atBottomCenterOf(p);}
    static final String TAG="People";
    /** Kelly's pass through the four surfaces (the kitchen's tile, the foyer's large tiles, the living room's boards, the runner) while Mark works; the first pull from the foyer to the bathroom door; her way to the foyer at lunch. */
    static final List<Vec3> HOUSEHOLD=List.of(v(4.5,0,-8.5),v(4.5,0,-12.5),v(1.5,0,-16.5),v(.5,0,-11.5),v(.5,0,-8.5),v(4.5,0,-8.5),v(.5,0,-10.5),v(-.5,0,-12.5),v(-.5,0,-17.5),v(3.5,0,-17.5),at(PeopleLightsSite.BATH_DOOR),v(3.5,0,-20.5),v(3.5,0,-22.5));
    static final List<Vec3> FIRST_PULL=List.of(v(-.5,0,-12.5),v(-.5,0,-17.5),v(3.5,0,-17.5),at(PeopleLightsSite.BATH_DOOR));
    static final List<Vec3> LUNCH=List.of(v(4.5,0,-8.5),v(.5,0,-7.5),at(PeopleLightsSite.FELL));
    public static final List<Vec3> TO_GARAGE=List.of(v(5.5,0,-16.5),at(PeopleLightsSite.SIDE_DOOR),v(8.5,0,-15.5),at(PeopleLightsSite.RAMP_FOOT),at(PeopleLightsSite.GARAGE_OUT),at(PeopleLightsSite.APRON));
    /** 0.4.822: Mark's side of the bed, on top of it (the bed is two cells wide against the north wall; Kelly's side is the west). */
    static final Vec3 BEDROOM=PeopleLightsRest.BEDROOM.get(0).at();
    /** The backward walk's waypoints: the doorway, a step in past the door, and the foot of the bed, east of it, where nothing stands in the way. */
    static final Vec3 DOORWAY=v(-.5,0,-19.5),DOOR_INSIDE=v(-.5,0,-20.5),BED_FOOT=v(-2.5,0,-22.5);
    static final Vec3 COUCH=v(5.5,0,-8.5),ISLAND=v(1.5,0,-16.5);
    /** Where the first pull begins, in the foyer; where she sits at the open front door. */
    static final Vec3 PULL_FROM=v(.5,0,-9.5),AT_DOOR=v(.5,0,-5.5);
    /** 0.4.826: the ticks it takes her chair to roll the two blocks back in from the door. */
    static final int PUSHED_BACK=12;
    static final BlockPos LADDER_TOP=new BlockPos(6,PeopleLightsSite.LOFT,-20);
    /** 0.4.823: the height of the desk chair's seat, where Mark sits to work. */
    static final double DESK_SEAT=.625;
    static final ResourceLocation HELD=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"people_held");

    /** One house's story. */
    static final class Evening {
        final BlockPos base;long tick;int since,stage=WALK_IN,empty,pushes,beat,laps;
        @Nullable UUID kelly,stan,likeness,deer,mark,faceWho;
        long wokeAt,stanAt,splashAt,wakeAt,darkAt,stopUntil,faceUntil,rolledAt;
        long bucketAt;boolean lookedUpDone,bucketSet,pulled,runnerRolled,lainDown,doorShut,sold,wokeFalling,antsSaid,stanThere,routeDone,surfacesSaid;
        @Nullable Runnable whenDark,afterWake;@Nullable Vec3 markWoke;
        final Set<UUID> knelt=new HashSet<>(),bitten=new HashSet<>();final Map<UUID,Integer> followed=new HashMap<>();
        final List<Vec3> path=new ArrayList<>();int pathAt,stuck;@Nullable UUID walker;
        // Stan's morning, the second day and the last evening.
        int porchTurn,stillFor,trip;long breakfastAt,birthdayAt,kissAt,hauledAt,ladderAt,lookedUpAt,bedtimeAt,tripAt;boolean lookedUp,couchNoted,bedtimeDone;@Nullable Vec3 markLast;
        // The last night and the mornings after it.
        boolean doorCued,dropsOn,teaSaid,licked,closingDone;long backAt,closingAt;int closingAt_i;@Nullable Vec3 backFrom;
        // Readers together: the order they came in, and how long Mark has been gone.
        final List<UUID> order=new ArrayList<>();int markGone;
        // 0.4.822: who Kelly is this evening (PeopleLightsTexts.PARTNER), settled by Mark's read when the evening starts; the loft's moment between them.
        String partner="woman";boolean loftDone;long loftAt;
        // 0.4.823: the shower said; who has been told of the streaks.
        boolean hipSaid;final Set<UUID> streaksTold=new HashSet<>();
        // 0.4.826: who was in the house the morning after it was sold, until it is over for them.
        final Set<UUID> leaving=new HashSet<>();
        // 0.4.826: how long somebody has been watching what is about to change, and the middle of the dark it changes in then (unseen).
        int watchedFor;long cutAt;
        // 0.4.826: who has the rug on their shoulder.
        @Nullable UUID rugWith;
        // 0.4.826: whether Mark has got up in the night.
        boolean gotUp;
        // 0.4.830: Mark's name, for the others' accounts; how it ended, for one of them who comes back in after it; the places of the dark that is running, and who
        // has woken up on the loft; when a short dark takes them up to bed.
        String markName="";@Nullable String outcome;List<PeopleLightsRest.Place> places=List.of();final Set<UUID> up=new HashSet<>();long upAt;
        Evening(BlockPos b){base=b;}
        /** Whether it is this reader's evening too: not whoever is only passing through it. */
        boolean has(ServerPlayer p){return order.contains(p.getUUID());}
    }
    /** 0.4.830: one reader's sleep: whose house, which of its places; by the server's ticks, when it is wholly dark and when they wake; and what they are told then. */
    private static final class Sleep{
        final BlockPos base;final int index;final PeopleLightsRest.Place place;final boolean loft;final long dark,wake;@Nullable final String told;boolean laid;
        Sleep(BlockPos base,int index,PeopleLightsRest.Place place,boolean loft,long dark,long wake,@Nullable String told){this.base=base;this.index=index;this.place=place;this.loft=loft;this.dark=dark;this.wake=wake;this.told=told;}
    }
    private static final Map<Long,Evening> HOUSES=new HashMap<>();
    /** Readers asleep; readers on their bellies after a straw; the last tick each reader stood on the loft; readers crawling out; the server's tick each reader's last short dark began at. */
    private static final Map<UUID,Sleep> SLEEPERS=new HashMap<>();
    private static final Map<UUID,Long> BELLY=new HashMap<>(),LAST_LOFT=new HashMap<>(),CRAWLERS=new HashMap<>(),BLINKED=new HashMap<>();
    /** 0.4.826: the corner of the screen holds one line. Until which of the server's ticks each reader is still reading the last one said there, and the line that comes after it. */
    private static final Map<UUID,Integer> READING=new HashMap<>();private static final Map<UUID,String> WAITING=new HashMap<>();
    static final int READ=60;
    /** How long the chat keeps a line on the screen, and a little over. */
    static final int TOLD=210;
    public static void clearAll(){HOUSES.clear();SLEEPERS.clear();BELLY.clear();LAST_LOFT.clear();CRAWLERS.clear();BLINKED.clear();READING.clear();WAITING.clear();}

    // ------------------------------------------------------------------------------------------------ whose evening it is
    /** 0.4.830: whose places are held in the house that stands here: everybody's whose evening it is, though they have stepped out (SceneInstances). */
    static Set<UUID> places(BlockPos b){var e=evening(b);return e==null?Set.of():Set.copyOf(e.order);}
    /** 0.4.830: from its last night on a house takes nobody new. There is nothing left there to do but watch it end for somebody else; their door waits for another house. One of the evening's own may always come back in. */
    static boolean closed(net.minecraft.server.MinecraftServer s,@Nullable BlockPos b,UUID reader){var e=b==null?null:evening(b);return e!=null&&e.stage>=LAST_NIGHT&&!e.order.contains(reader);}

    // ------------------------------------------------------------------------------------------------ for tests
    @Nullable static Evening evening(BlockPos b){return HOUSES.get(b.asLong());}
    public static int stage(BlockPos b){var e=evening(b);return e==null?-1:e.stage;}
    @Nullable public static UUID mark(BlockPos b){var e=evening(b);return e==null?null:e.mark;}
    @Nullable public static LiteraryActor kellyActor(ServerLevel l,BlockPos b){var e=evening(b);return e==null?null:actor(l,e.kelly);}
    @Nullable public static LiteraryActor stanActor(ServerLevel l,BlockPos b){var e=evening(b);return e==null?null:actor(l,e.stan);}
    @Nullable public static LiteraryActor likenessActor(ServerLevel l,BlockPos b){var e=evening(b);return e==null?null:actor(l,e.likeness);}
    /** For tests: moves the story on to a stage as if its conditions had been met, waking anyone asleep first. */
    public static void advance(ServerLevel l,BlockPos b,int to){var e=evening(b);if(e==null)return;wakeAll(l,e);e.afterWake=null;e.whenDark=null;
        // A stage passed through on the way may have put the readers to sleep; the stage asked for is entered awake, its own sleep kept.
        while(e.stage<to){if(e.wakeAt>0){wakeAll(l,e);e.afterWake=null;e.whenDark=null;}next(l,e,e.stage+1);}}
    /** For tests: the story's clock run on, so timeouts fire. */
    public static void skip(BlockPos b,int ticks){var e=evening(b);if(e==null)return;e.since+=ticks;e.tick+=ticks;}
    public static boolean asleep(ServerPlayer p){return SLEEPERS.containsKey(p.getUUID());}
    /** Whether the other, standing in this reader's house, is sent to them: a companion always, Mark only for the second he looks up from the couch. */
    public static boolean seesTheOther(ServerPlayer p){
        var b=LiteraryVignettes.current(p)==PLACE?LiteraryVignettes.base(p,PLACE):null;if(b==null)return false;var e=evening(b);if(e==null)return false;
        var like=actor(p.serverLevel(),e.likeness);return like!=null&&sees(p,like);
    }
    /** The tracker's rule for the other (LiteraryActor.broadcastToPlayer): hidden from the house's Mark, except while she is shown. */
    public static boolean sees(ServerPlayer p,LiteraryActor other){
        for(var e:HOUSES.values()){if(!other.getUUID().equals(e.likeness))continue;
            return !isMark(p,e)||e.stage==LAST_EVENING&&e.lookedUp&&e.tick<e.lookedUpAt+LOOKED_UP_SHOWN;}
        return true;
    }
    /** For tests: where the story stands, in one line. */
    public static String debug(BlockPos b){var e=evening(b);return e==null?"no evening":"stage="+e.stage+" beat="+e.beat+" since="+e.since+" tick="+e.tick+" laps="+e.laps+" pathAt="+e.pathAt+" stuck="+e.stuck+" wakeAt="+e.wakeAt+" walker="+(e.walker!=null);}
    public static boolean crawling(ServerPlayer p){return CRAWLERS.containsKey(p.getUUID());}

    // ------------------------------------------------------------------------------------------------ speech
    static CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);}
    static void save(ServerPlayer p,CompoundTag own){LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),PLACE,own);}
    static Vec3 rel(Vec3 at,BlockPos b){return at.subtract(b.getX(),b.getY(),b.getZ());}
    /** 0.4.822: a line told for this reader's Kelly (a man or a woman, PeopleLightsTexts.as). */
    static String told(ServerPlayer p,String s){return s.indexOf('{')<0?s:PeopleLightsTexts.as(s,own(p).getString(PeopleLightsTexts.PARTNER));}
    private static void corner(ServerPlayer p,String line){p.displayClientMessage(Component.literal(told(p,line)).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}
    static boolean reading(ServerPlayer p){return p.server.getTickCount()<READING.getOrDefault(p.getUUID(),0);}
    static void cue(ServerPlayer p,String line){corner(p,line);READING.put(p.getUUID(),p.server.getTickCount()+READ);}
    /** 0.4.826: a line that comes once the one before it has been read. "The door." and "The window." were wiped in the tick they were said. */
    static void then(ServerPlayer p,String line){if(reading(p))WAITING.put(p.getUUID(),line);else cue(p,line);}
    /** Speech stays in chat: who said it, then what they said. */
    static Component line(String who,String said){return Component.literal(who+": ").withStyle(ChatFormatting.GRAY).append(Component.literal(said).withStyle(ChatFormatting.WHITE));}
    static Component narration(String what){return Component.literal(what).withStyle(ChatFormatting.DARK_GRAY,ChatFormatting.ITALIC);}
    static void say(ServerLevel l,Evening e,String who,String said){
        // Mark is the reader. Never lend his lines to Kelly or to the likeness.
        var speaker=actor(l,switch(who){case "Kelly"->e.kelly;case "Stan"->e.stan;default->null;});
        if(speaker!=null&&speaker.phase()!=KELLY_DRAG)speaker.speaks(PeopleLightsTexts.as(said,e.partner));
        for(var r:readers(l,e.base))r.sendSystemMessage(line(who,told(r,said)));
    }
    static void note(ServerLevel l,Evening e,String what){for(var r:readers(l,e.base))r.sendSystemMessage(narration(told(r,what)));}
    static void note(ServerPlayer p,String what){p.sendSystemMessage(narration(told(p,what)));}
    static void each(ServerLevel l,Evening e,java.util.function.Consumer<ServerPlayer> act){for(var r:readers(l,e.base))act.accept(r);}
    /** Sets a fact in the reader's record. */
    static void flag(ServerPlayer p,String key){var own=own(p);if(own.getBoolean("Completed"))return;own.putBoolean(key,true);save(p,own);}
    static void flagMark(ServerLevel l,Evening e,String key){var m=mark(l,e);if(m!=null)flag(m,key);}
    /** Marks a fact for every reader in the house who witnessed it, in their own record. */
    static void witnessed(ServerLevel l,Evening e,String key){for(var r:readers(l,e.base))flag(r,key);}
    /** The record's story keys, wiped for a reader who joins an evening without having finished one: nothing from an earlier evening is told as this one's. */
    static final List<String> RECORD=List.of("Role","GotUpAfter","OfferReply","Outcome","Ready","Beat","SecondDay","WentOverTheEdge","DroppedStraws","SetTheBucket","LookedOverTheRail","SawFromTheRail","WentDownForTheFirstPull","RolledTheRunner","CameWhenCalled","LayThere","FollowedHer","RubbedTheBlood","WasBitten","SaidSleepwalking","LiedAtBreakfast","TruthAtBreakfast","SatInHerChair","RockedAtTheLip","PushedPast","DidTheMaintenance","LookedUp","LickedTheDrop","SoldBeforeTheOffer","SoldBeforeThePull","SawTheOther","SawBehindTheChair","KissedOnTheLoft","HeldOnTheLoft","LoweredTheMirror","PullFrom","GotUpInTheNight","AskedOnThePorch","AskedAtBreakfast","RunnerInTheGarage",PeopleLightsTexts.MARK,"SeenBehindHim");
    static void fresh(ServerPlayer p){var own=own(p);if(own.getBoolean("Completed"))return;boolean any=false;for(var k:RECORD)if(own.contains(k)){own.remove(k);any=true;}if(any)save(p,own);}
    /** The reader who is Mark, while he is in the house. 0.4.826: once he had left it, the story still spoke to him, and could fetch him back to the bed from wherever he had gone. */
    @Nullable static ServerPlayer mark(ServerLevel l,Evening e){if(e.mark==null)return null;var p=l.getServer().getPlayerList().getPlayer(e.mark);return p!=null&&here(p,e.base)?p:null;}
    static boolean isMark(ServerPlayer p,Evening e){return p.getUUID().equals(e.mark);}
    static void sound(ServerLevel l,BlockPos b,Vec3 at,SoundEvent s,float volume){l.playSound(null,b.getX()+at.x,b.getY()+at.y,b.getZ()+at.z,s,SoundSource.NEUTRAL,volume,1F);}

    // ------------------------------------------------------------------------------------------------ the cast
    @Nullable static LiteraryActor actor(ServerLevel l,@Nullable UUID id){if(id==null)return null;var e=l.getEntity(id);return e instanceof LiteraryActor a&&a.isAlive()?a:null;}
    @Nullable static LiteraryActor spawn(ServerLevel l,BlockPos b,int phase,Vec3 at,float yaw){
        var a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;
        a.bind(PLACE,null);a.appearance(LiteraryActor.STRANGER,phase);
        var e=evening(b);if(e!=null&&kelly(phase)&&PeopleLightsTexts.man(e.partner))a.marks(1);a.moveTo(b.getX()+at.x,b.getY()+at.y,b.getZ()+at.z,yaw,0);a.setYHeadRot(yaw);a.setYBodyRot(yaw);
        return l.addFreshEntity(a)?a:null;
    }
    static AABB lot(BlockPos b){return new AABB(b.offset(-16,-3,-31)).minmax(new AABB(b.offset(18,16,1)));}
    static void clearActors(ServerLevel l,BlockPos b){for(var a:l.getEntitiesOfClass(LiteraryActor.class,lot(b),a->a.role()==LiteraryActor.STRANGER&&cast(a.phase())))a.discard();for(var g:l.getEntitiesOfClass(LiteraryElk.class,lot(b),g->g.getTags().contains(TAG)))g.discard();for(var c:l.getEntitiesOfClass(PeopleLightsChair.class,lot(b)))c.discard();}
    /** The deer across the road, by Stan's truck: a mule deer standing still, or gone. */
    static void deer(ServerLevel l,Evening e,boolean there){
        var old=e.deer==null?null:l.getEntity(e.deer);if(old!=null)old.discard();e.deer=null;
        if(!there)return;var g=LiteraryRegistry.ELK.get().create(l);if(g==null)return;var at=at(PeopleLightsSite.DEER_AT);
        var scale=g.getAttribute(Attributes.SCALE);if(scale!=null)scale.setBaseValue(DEER_SCALE);
        g.moveTo(e.base.getX()+at.x,e.base.getY()+at.y,e.base.getZ()+at.z,Direction.WEST.toYRot(),0);g.setNoAi(true);g.setSilent(true);g.setPersistenceRequired();g.addTag(TAG);
        if(l.addFreshEntity(g))e.deer=g.getUUID();
    }
    static void place(LiteraryActor a,BlockPos b,Vec3 rel,float yaw){a.moveTo(b.getX()+rel.x,b.getY()+rel.y,b.getZ()+rel.z,yaw,0);a.setYHeadRot(yaw);a.setYBodyRot(yaw);a.setDeltaMovement(Vec3.ZERO);}
    static void seat(LiteraryActor a,BlockPos b,BlockPos at,Direction facing){place(a,b,at(at),facing.toYRot());}
    static List<ServerPlayer> readers(ServerLevel l,BlockPos b){
        var out=new ArrayList<ServerPlayer>();
        for(var p:l.players())if(here(p,b))out.add(p);
        return out;
    }
    /** Whether a reader is in this house, on their feet and able to take part. */
    static boolean here(ServerPlayer p,BlockPos b){return !p.isSpectator()&&p.isAlive()&&LiteraryVignettes.current(p)==PLACE&&b.equals(LiteraryVignettes.base(p,PLACE))&&PeopleLightsSite.inside(rel(p.position(),b));}
    @Nullable static ServerPlayer closest(ServerLevel l,BlockPos b,Vec3 from){ServerPlayer best=null;double d=Double.MAX_VALUE;for(var r:readers(l,b)){double dd=r.position().distanceToSqr(from);if(dd<d){d=dd;best=r;}}return best;}
    /** Where a reader looks, from the body's yaw and pitch: a server-side reader's head rotation is not kept up, the body's is. */
    static Vec3 look(ServerPlayer p){double yaw=Math.toRadians(p.getYRot()),pitch=Math.toRadians(p.getXRot());return new Vec3(-Math.sin(yaw)*Math.cos(pitch),-Math.sin(pitch),Math.cos(yaw)*Math.cos(pitch));}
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

    // ------------------------------------------------------------------------------------------------ what is carried
    static int carried(ItemStack s){if(!s.is(PeopleLightsRegistry.CARRIED.get()))return 0;var c=s.get(DataComponents.CUSTOM_DATA);return c==null?0:c.copyTag().getInt(TAG);}
    static int holding(ServerPlayer p){for(int i=0;i<p.getInventory().getContainerSize();i++){int c=carried(p.getInventory().getItem(i));if(c!=0)return c;}return carried(p.containerMenu.getCarried());}
    /** Puts the thing in the reader's hand, keeping what was there in their record until it is set down. */
    static void take(ServerPlayer p,int what,String name){
        var stack=new ItemStack(PeopleLightsRegistry.CARRIED.get());stack.set(DataComponents.CUSTOM_MODEL_DATA,new CustomModelData(what));stack.set(DataComponents.ITEM_NAME,Component.literal(name));
        var t=new CompoundTag();t.putInt(TAG,what);stack.set(DataComponents.CUSTOM_DATA,CustomData.of(t));
        var inv=p.getInventory();var before=inv.getItem(inv.selected);var own=own(p);own.put("CarriedBefore",before.saveOptional(p.registryAccess()));own.putInt("CarriedSlot",inv.selected);save(p,own);
        inv.setItem(inv.selected,stack);p.inventoryMenu.broadcastChanges();
    }
    /** 0.4.826: thrown down, or dropped where they died, it is let go of (step), and is not a second rug lying there to be picked up. */
    @SubscribeEvent public static void tossed(net.neoforged.neoforge.event.entity.item.ItemTossEvent event){if(carried(event.getEntity().getItem())!=0)event.setCanceled(true);}
    @SubscribeEvent public static void dropped(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event){event.getDrops().removeIf(i->carried(i.getItem())!=0);}
    static void release(ServerPlayer p){
        var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++)if(carried(inv.getItem(i))!=0)inv.setItem(i,ItemStack.EMPTY);
        if(carried(p.containerMenu.getCarried())!=0)p.containerMenu.setCarried(ItemStack.EMPTY);
        var own=own(p);
        if(own.contains("CarriedBefore")){var before=ItemStack.parseOptional(p.registryAccess(),own.getCompound("CarriedBefore"));int slot=own.getInt("CarriedSlot");
            if(!before.isEmpty()){if(slot>=0&&slot<inv.getContainerSize()&&inv.getItem(slot).isEmpty())inv.setItem(slot,before);else inv.placeItemBackInInventory(before);}}
        own.remove("CarriedBefore");own.remove("CarriedSlot");save(p,own);p.inventoryMenu.broadcastChanges();
    }

    // ------------------------------------------------------------------------------------------------ sleep
    /** A reader held still: no walking, no jumping, and the pose given. */
    static void hold(ServerPlayer p,@Nullable Pose pose){
        for(var attribute:List.of(Attributes.MOVEMENT_SPEED,Attributes.JUMP_STRENGTH)){var a=p.getAttribute(attribute);if(a==null)continue;a.removeModifier(HELD);if(pose!=null)a.addTransientModifier(new AttributeModifier(HELD,-1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));}
        p.setForcedPose(pose);p.setPose(pose==null?Pose.STANDING:pose);p.refreshDimensions();
    }
    /**
     * Everyone in the house shuts their eyes, and is in one of these places when they open them: lying down, or on their feet where the night is only a cut to somewhere
     * else. The house may be rebuilt halfway through, while nobody can see, and whatever follows the waking runs when the last of them is up. 0.4.830: each has a place of
     * their own, and is set there once it is dark. They had lain a third of a block apart, which is inside one another, and had been put there before the screen was down.
     */
    static void sleepAll(ServerLevel l,Evening e,List<PeopleLightsRest.Place> places,int ticks,Runnable whenDark){
        e.places=places;e.darkAt=e.tick+ticks/2;e.whenDark=whenDark;e.wakeAt=e.tick+ticks;
        var all=readers(l,e.base);var black=new HashSet<ServerPlayer>();
        for(var r:all){if(black(r))black.add(r);rise(r);}
        for(var r:all)sleep(r,e,places,ticks,black.contains(r),null);
    }
    /** One reader's eyes shut, for so many ticks: up out of the chair, and still. */
    static void sleep(ServerPlayer r,Evening e,List<PeopleLightsRest.Place> places,int ticks,boolean black,@Nullable String told){
        int in=black?0:Math.min(20,ticks/3),out=Math.min(40,ticks*2/3),held=Math.max(0,ticks-in-out/2);long now=r.server.getTickCount();
        if(r.getVehicle() instanceof PeopleLightsChair c)c.stand(r);
        BELLY.remove(r.getUUID());hold(r,Pose.STANDING);r.setDeltaMovement(Vec3.ZERO);HousePackets.send(r,new HouseFadePayload(in,held,out));
        var taken=new HashSet<Integer>();for(var s:SLEEPERS.values())if(s.base.equals(e.base))taken.add(s.index);
        int i=placeOf(e,r.getUUID(),taken);SLEEPERS.put(r.getUUID(),new Sleep(e.base,i,places.get(i),places==PeopleLightsRest.LOFT,now+in+Math.min(3,held/2),now+ticks,told));
    }
    /** Which of the four places is this reader's: Mark's the first, which is his side of the bed; the others' as they came in, or another that nobody has. */
    static int placeOf(Evening e,UUID id,Set<Integer> taken){
        if(id.equals(e.mark))return 0;
        int i=1;for(var o:e.order){if(o.equals(id))break;if(!o.equals(e.mark))i++;}
        if(i<PARTY&&!taken.contains(i))return i;
        for(i=1;i<PARTY-1&&taken.contains(i);)i++;
        return i;
    }
    private static void put(ServerPlayer r,BlockPos b,PeopleLightsRest.Place to){
        var at=to.at();r.teleportTo(r.serverLevel(),b.getX()+at.x,b.getY()+at.y,b.getZ()+at.z,to.yaw(),to.pitch());r.setDeltaMovement(Vec3.ZERO);
    }
    /** Dark: they are where they are going to wake, and lying down if it is a bed or a floor to sleep on, on their own screen too. */
    private static void lay(ServerPlayer p,Sleep s){
        s.laid=true;if(!here(p,s.base)){wake(p);return;}
        put(p,s.base,s.place);if(s.place.head()==null)return;
        hold(p,Pose.SLEEPING);HousePackets.send(p,new EndingKeepsakePayload(EndingKeepsakePayload.LIE,(int)(s.wake-p.server.getTickCount())));
        var e=evening(s.base);if(e!=null&&s.loft)e.up.add(p.getUUID());
    }
    @Nullable private static Sleep rise(ServerPlayer p){
        var s=SLEEPERS.remove(p.getUUID());if(s!=null&&s.laid&&s.place.head()!=null)HousePackets.send(p,new EndingKeepsakePayload(EndingKeepsakePayload.LIE,0));return s;
    }
    static void wake(ServerPlayer p){
        var s=rise(p);if(s==null)return;hold(p,null);if(s.laid&&s.place.up()!=null&&here(p,s.base))put(p,s.base,s.place.up());
        if(s.told!=null)note(p,s.told);
    }
    /** 0.4.826: a short dark: ten ticks down, ten held, fifteen up. What nobody is to see happens in the middle of it. */
    static final int BLINK=15;
    static void blink(ServerPlayer p){BLINKED.put(p.getUUID(),(long)p.server.getTickCount());HousePackets.send(p,new HouseFadePayload(10,10,15));}
    /** 0.4.830: whether it is wholly dark for a reader already: they have been laid down, or are in the middle of a short dark. The next dark goes on from there; it does not come down again. */
    private static boolean black(ServerPlayer p){
        var s=SLEEPERS.get(p.getUUID());if(s!=null)return s.laid;
        var from=BLINKED.get(p.getUUID());long since=from==null?0:p.server.getTickCount()-from;return since>=10&&since<=20;
    }
    /** Ticks somebody may go on watching what is about to change. */
    static final int WATCHED=60;
    /**
     * 0.4.826: whether the people of the house may change what they are doing, or where, between these places now. They were gone, or somewhere else, in front of whoever was
     * with them. It waits until nobody has one of the places in sight; after three seconds of being watched it is done in a short dark, for those who are watching.
     */
    static boolean unseen(ServerLevel l,Evening e,Vec3... places){
        if(e.cutAt>0){if(e.tick<e.cutAt)return false;boolean dark=e.tick<=e.cutAt+3;e.cutAt=0;e.watchedFor=0;if(dark)return true;}
        var watching=new ArrayList<ServerPlayer>();
        for(var r:readers(l,e.base))if(!asleep(r))for(var at:places)if(at!=null&&(inSight(r,e.base,at.add(0,.4,0))||inSight(r,e.base,at.add(0,1.4,0)))){watching.add(r);break;}
        if(watching.isEmpty()){e.watchedFor=0;return true;}
        if(++e.watchedFor>=WATCHED){for(var r:watching)blink(r);e.cutAt=e.tick+BLINK;}
        return false;
    }
    private static boolean inSight(ServerPlayer r,BlockPos b,Vec3 at){return HouseWatchers.sees(r,at.add(b.getX(),b.getY(),b.getZ()));}
    @Nullable private static Vec3 of(@Nullable LiteraryActor a,BlockPos b){return a==null?null:rel(a.position(),b);}
    /** Kelly as she is to be found when the dark lifts. */
    private static void kelly(ServerLevel l,Evening e,int phase,Vec3 at,float yaw){
        var k=actor(l,e.kelly);if(k==null){k=spawn(l,e.base,phase,at,yaw);if(k!=null)e.kelly=k.getUUID();}else{k.appearance(LiteraryActor.STRANGER,phase);place(k,e.base,at,yaw);}
    }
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
        long now=l.getServer().getTickCount();
        if(PeopleLightsSite.onLoft(r)){LAST_LOFT.put(p.getUUID(),now);return;}
        var last=LAST_LOFT.get(p.getUUID());if(last==null)return;
        if(now-last>60){LAST_LOFT.remove(p.getUUID());return;}
        if(r.y<1&&PeopleLightsSite.underWell(r)&&p.onGround()){LAST_LOFT.remove(p.getUUID());
            if(e.stage==PROLOGUE){note(p,PeopleLightsTexts.N_NOT_HOW);flag(p,"WentOverTheEdge");}}
    }

    // ------------------------------------------------------------------------------------------------ arrival
    public static void arrive(ServerPlayer p,BlockPos b,CompoundTag own){cue(p,own.getBoolean("Completed")?PeopleLightsTexts.AFTER:PeopleLightsTexts.HINT);}

    // ------------------------------------------------------------------------------------------------ the stages
    static void next(ServerLevel l,Evening e,int to){
        e.stage=to;e.since=0;e.beat=0;stopWalking(e);e.watchedFor=0;e.cutAt=0;e.upAt=0;
        var like=actor(l,e.likeness);if(like!=null)like.discard();e.likeness=null;
        var b=e.base;
        // Reached by a test's advance rather than through the dark: the house is finished here, as it would have been.
        if(to>=FIRST_DAY&&l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("sawdust"))){clearActors(l,b);e.kelly=null;e.stan=null;PeopleLightsSite.finish(l,b);PeopleLightsSite.lights(l,b,true);}
        var k=actor(l,e.kelly);
        switch(to){
            // 0.4.830: her head on her own pillow. She lay with it on the mattress's foot, and the rest of her off its end.
            case PROLOGUE->{if(k==null){k=spawn(l,b,KELLY_BED,v(.5,PeopleLightsSite.LOFT,-13.5),90);if(k!=null)e.kelly=k.getUUID();}
                // 0.4.822: it begins with the two of them up in the rafters; the walk in is only the dark coming down.
                sleepAll(l,e,PeopleLightsRest.LOFT,OPENING,()->{});
                e.afterWake=()->{note(l,e,PeopleLightsTexts.N_WOKE_FALLING);note(l,e,PeopleLightsTexts.N_LOFT);};}
            case MORNING_AFTER->{e.wokeAt=e.tick;PeopleLightsSite.bucket(l,b,2);PeopleLightsSite.lights(l,b,true);
                sound(l,b,at(PeopleLightsSite.BUCKET_EDGE),PeopleLightsRegistry.BUCKET.get(),1F);sound(l,b,at(PeopleLightsSite.FELL),PeopleLightsRegistry.SQUIRREL.get(),.7F);note(l,e,PeopleLightsTexts.N_WOKE_NOISE);
                if(k!=null){k.appearance(LiteraryActor.STRANGER,KELLY_FLOOR);place(k,b,at(PeopleLightsSite.FELL),0);}}
            case FIRST_DAY->{
                e.routeDone=false;e.surfacesSaid=false;
                if(k==null){k=spawn(l,b,KELLY_CHAIR,COUCH,Direction.WEST.toYRot());if(k!=null)e.kelly=k.getUUID();}else{k.appearance(LiteraryActor.STRANGER,KELLY_CHAIR);place(k,b,COUCH,Direction.WEST.toYRot());}
                // 0.4.823: she sits in her chair, so it is not also standing empty beside her.
                PeopleLightsSite.chair(l,b,PeopleLightsSite.CHAIR_BY_SOFA,Direction.WEST,false);PeopleLightsSite.chair(l,b,PeopleLightsSite.BED_CHAIR,Direction.NORTH,false);
                note(l,e,PeopleLightsTexts.N_DIVIDED);note(l,e,PeopleLightsTexts.N_CAN_STAND);
                var m=mark(l,e);if(m!=null)cue(m,PeopleLightsTexts.C_OFF_TO_WORK);
            }
            case FIRST_NIGHT->{
                PeopleLightsSite.lights(l,b,false);PeopleLightsSite.clearStreaks(l,b);
                note(l,e,PeopleLightsTexts.N_WINE);note(l,e,PeopleLightsTexts.N_LEFT_SIDE_FULL);
                if(k==null){k=spawn(l,b,KELLY_BED,at(PeopleLightsSite.BED),0);if(k!=null)e.kelly=k.getUUID();}else{k.appearance(LiteraryActor.STRANGER,KELLY_BED);place(k,b,at(PeopleLightsSite.BED),0);}
                PeopleLightsSite.chair(l,b,PeopleLightsSite.BED_CHAIR,Direction.NORTH,true);PeopleLightsSite.chair(l,b,PeopleLightsSite.CHAIR_BY_SOFA,Direction.WEST,false);
                each(l,e,r->{if(holding(r)!=0)release(r);});
                sleepAll(l,e,PeopleLightsRest.BEDROOM,DARK,()->kelly(l,e,KELLY_DRAG,ISLAND,180));e.afterWake=()->startRound(l,e);
            }
            case STAN_MORNING->{
                PeopleLightsSite.clearStreaks(l,b);PeopleLightsSite.lights(l,b,true);PeopleLightsSite.check(l,b,false);
                if(k==null){k=spawn(l,b,KELLY_BED,at(PeopleLightsSite.BED),0);if(k!=null)e.kelly=k.getUUID();}else{k.appearance(LiteraryActor.STRANGER,KELLY_BED);place(k,b,at(PeopleLightsSite.BED),0);}
                var old=actor(l,e.stan);if(old!=null)old.discard();
                var s=spawn(l,b,STAN,at(PeopleLightsSite.PORCH),180);e.stan=s==null?null:s.getUUID();e.stanThere=false;e.stanAt=e.tick;
                PeopleLightsSite.truck(l,b,true);deer(l,e,true);e.porchTurn=0;e.breakfastAt=0;e.birthdayAt=0;e.kissAt=0;
            }
            case SECOND_DAY->{
                var old=actor(l,e.stan);if(old!=null)old.discard();e.stan=null;PeopleLightsSite.truck(l,b,false);deer(l,e,false);PeopleLightsSite.check(l,b,true);
                // 0.4.823: at the table's north end, facing it; her chair under her, none beside the bed.
                if(k==null){k=spawn(l,b,KELLY_CHAIR,at(PeopleLightsSite.KELLY_PLACE),Direction.SOUTH.toYRot());if(k!=null)e.kelly=k.getUUID();}else{k.appearance(LiteraryActor.STRANGER,KELLY_CHAIR);seat(k,b,PeopleLightsSite.KELLY_PLACE,Direction.SOUTH);}
                PeopleLightsSite.chair(l,b,PeopleLightsSite.BED_CHAIR,Direction.NORTH,false);PeopleLightsSite.chair(l,b,PeopleLightsSite.CHAIR_BY_SOFA,Direction.WEST,false);
                // The shower is upstairs, in Mark's bathroom: the spot on his hip is found there, or said anyway once the morning has gone on.
                e.hipSaid=false;var m=mark(l,e);if(m!=null)cue(m,PeopleLightsTexts.C_SHOWER);
                e.hauledAt=0;e.ladderAt=0;e.stillFor=0;e.markLast=null;flagMark(l,e,"SecondDay");
            }
            case LAST_EVENING->{
                PeopleLightsSite.lights(l,b,true);PeopleLightsSite.tv(l,b,true);
                if(k==null){k=spawn(l,b,KELLY_CHAIR,COUCH,Direction.WEST.toYRot());if(k!=null)e.kelly=k.getUUID();}else{k.appearance(LiteraryActor.STRANGER,KELLY_CHAIR);place(k,b,COUCH,Direction.WEST.toYRot());}
                PeopleLightsSite.chair(l,b,PeopleLightsSite.CHAIR_BY_SOFA,Direction.WEST,false);PeopleLightsSite.chair(l,b,PeopleLightsSite.BED_CHAIR,Direction.NORTH,false);
                each(l,e,r->cue(r,PeopleLightsTexts.C_MAINTENANCE));
                e.lookedUp=false;e.lookedUpAt=0;e.lookedUpDone=false;e.couchNoted=false;e.bedtimeDone=false;e.bedtimeAt=0;e.trip=0;e.tripAt=0;
                // The other, at the loft rail all evening: a companion sees her from the floor below; Mark is sent her for one second, when he looks up.
                showOther(l,e);
            }
            case LAST_NIGHT->{
                PeopleLightsSite.lights(l,b,false);PeopleLightsSite.tv(l,b,false);PeopleLightsSite.door(l,b,-1,0,-20,Blocks.OAK_DOOR,Direction.NORTH,true);
                if(k==null){k=spawn(l,b,KELLY_BED,at(PeopleLightsSite.BED),0);if(k!=null)e.kelly=k.getUUID();}else{k.appearance(LiteraryActor.STRANGER,KELLY_BED);place(k,b,at(PeopleLightsSite.BED),0);}
                PeopleLightsSite.chair(l,b,PeopleLightsSite.BED_CHAIR,Direction.NORTH,true);
                var taken=new HashSet<Integer>();
                for(var r:readers(l,b)){if(r.getVehicle() instanceof PeopleLightsChair c)c.stand(r);int i=placeOf(e,r.getUUID(),taken);taken.add(i);put(r,b,PeopleLightsRest.BEDROOM.get(i).onTheirFeet());}
                e.lainDown=true;e.doorShut=false;e.doorCued=false;e.dropsOn=false;e.teaSaid=false;e.licked=false;e.backFrom=null;
            }
            case LAST_MORNING->{
                var m=mark(l,e);
                if(m!=null){if(k!=null)m.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,k.getEyePosition());note(m,PeopleLightsTexts.N_WOKE_SLOW);crawl(m);note(m,PeopleLightsTexts.N_LEGS);}
                for(var r:readers(l,b))if(!isMark(r,e))note(r,PeopleLightsTexts.N_WOKE_SLOW);
                e.closingAt=e.tick+CLOSING_GAP;e.closingAt_i=0;e.closingDone=false;
            }
            case SOLD_MORNING->{
                wakeAll(l,e);e.afterWake=null;e.whenDark=null;
                var old=actor(l,e.stan);if(old!=null)old.discard();e.stan=null;deer(l,e,false);
                for(var r:readers(l,b))if(holding(r)!=0)release(r);
                // 0.4.823: they wake in the kitchen by the side door, and go out after her.
                sleepAll(l,e,PeopleLightsRest.KITCHEN,DARK,()->{PeopleLightsSite.lights(l,b,true);PeopleLightsSite.clearStreaks(l,b);PeopleLightsSite.truck(l,b,true);PeopleLightsSite.window(l,b,false);PeopleLightsSite.check(l,b,true);
                    PeopleLightsSite.chair(l,b,PeopleLightsSite.BED_CHAIR,Direction.NORTH,false);PeopleLightsSite.chair(l,b,PeopleLightsSite.CHAIR_BY_SOFA,Direction.WEST,false);
                    kelly(l,e,KELLY_CHAIR,v(5.5,0,-16.5),Direction.EAST.toYRot());
                    var st=spawn(l,b,STAN,at(PeopleLightsSite.APRON).add(1,0,0),180);if(st!=null)e.stan=st.getUUID();});
                e.afterWake=()->{note(l,e,PeopleLightsTexts.N_NOT_COUNTRY);stopWalking(e);};
            }
            default->{}
        }
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var server=event.getServer();var seen=new HashSet<Long>();long now=server.getTickCount();
        for(var p:server.getPlayerList().getPlayers()){
            var sleep=SLEEPERS.get(p.getUUID());if(sleep!=null){if(now>=sleep.wake)wake(p);else if(!sleep.laid&&now>=sleep.dark)lay(p,sleep);}
            if(!WAITING.isEmpty()&&!reading(p)){var line=WAITING.remove(p.getUUID());if(line!=null)cue(p,line);}
            var belly=BELLY.get(p.getUUID());if(belly!=null&&now>=belly){BELLY.remove(p.getUUID());if(p.getForcedPose()==Pose.SWIMMING){p.setForcedPose(null);p.refreshDimensions();}}
            boolean here=p.isAlive()&&!p.isSpectator()&&LiteraryVignettes.current(p)==PLACE;var b=here?LiteraryVignettes.base(p,PLACE):null;
            if(b==null||!PeopleLightsSite.inside(rel(p.position(),b))){if(CRAWLERS.containsKey(p.getUUID()))uncrawl(p);continue;}
            // A reader who has finished the house walks into a quiet one: they start no evening, and join none as a reader.
            var own=own(p);boolean done=own.getBoolean("Completed");var e=HOUSES.get(b.asLong());
            // 0.4.826: none begins before the house's people have loaded (RoomActors), which is a moment after a reader who comes back into the game. It
            // began by clearing out the last evening's, and the ones who loaded after that stood about in the new one.
            if(e==null){if(done||!RoomActors.ready(p.serverLevel(),lot(b)))continue;e=new Evening(b);HOUSES.put(b.asLong(),e);}
            // 0.4.830: from the last night on it is nobody's new evening. Whoever walks in on it sees how it goes, and has their own after it.
            if(!done&&e.stage<LAST_NIGHT&&!e.has(p)){e.order.add(p.getUUID());fresh(p);}
            // 0.4.826: a rug that is not the one this evening has them carrying: they quit with it, and it has been laid down since.
            if(holding(p)!=0&&!p.getUUID().equals(e.rugWith))release(p);
            boolean theirs=e.has(p);if(theirs&&seen.add(b.asLong()))step(p.serverLevel(),e);
            // 0.4.830: whoever comes in while the others are asleep sleeps as long as they do.
            if(e.wakeAt-e.tick>2&&!asleep(p))sleep(p,e,e.places,(int)(e.wakeAt-e.tick),black(p),null);
            // 0.4.826: their record as it is now. The copy read above still held the evening before, and was written back over the clean one.
            if(theirs)reader(p,b,own(p),e);
        }
        // Mark gone from the house for five seconds: the next reader in is Mark from here. The house does not announce it.
        for(var e:HOUSES.values()){if(e.mark==null||e.stage==OVER||!seen.contains(e.base.asLong()))continue;var l=server.getLevel(NovelRooms.dimension(PLACE));if(l==null)continue;
            var here=readers(l,e.base);if(here.stream().anyMatch(r->r.getUUID().equals(e.mark))){e.markGone=0;continue;}
            if(++e.markGone<100)continue;e.markGone=0;
            for(var id:e.order){var r=here.stream().filter(x->x.getUUID().equals(id)).findFirst().orElse(null);if(r==null)continue;
                e.mark=id;e.markName=r.getGameProfile().getName();var own=own(r);own.putString("Role","mark");save(r,own);break;}
        }
        for(var e:HOUSES.values())if(e.stage==SOLD_MORNING)wentOut(server,e);
        for(var it=HOUSES.values().iterator();it.hasNext();){var e=it.next();if(seen.contains(e.base.asLong())){e.empty=0;continue;}
            var l=server.getLevel(NovelRooms.dimension(PLACE));
            // 0.4.830: whoever is still in it, and was only passing through, does not watch the house put back round them.
            if(++e.empty==EMPTY_RESET-BLINK&&l!=null)for(var r:readers(l,e.base))if(!asleep(r))blink(r);
            if(e.empty>=EMPTY_RESET){if(l!=null&&Chunks.here(l,e.base)){clearActors(l,e.base);PeopleLightsSite.reset(l,e.base);}it.remove();}}
        // The runner carried off the lot some other way goes back to the house, and what the carrier had in hand comes back to them.
        if(now%20==0)for(var p:server.getPlayerList().getPlayers()){
            if(!p.isAlive())continue;
            var b=LiteraryVignettes.current(p)==PLACE?LiteraryVignettes.base(p,PLACE):null;boolean in=b!=null&&PeopleLightsSite.inside(rel(p.position(),b));
            if(holding(p)!=0){if(!in)release(p);}
            else if(own(p).contains("CarriedBefore"))release(p);
        }
    }
    /** A reader who logs out is left with nothing forced on them. */
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        wake(p);LAST_LOFT.remove(p.getUUID());BLINKED.remove(p.getUUID());READING.remove(p.getUUID());WAITING.remove(p.getUUID());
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
        // 0.4.826: the rug let go of, however that came about, lies rolled up at the hall's end again.
        if(e.rugWith!=null){var with=l.getServer().getPlayerList().getPlayer(e.rugWith);if(with==null||!here(with,b)||holding(with)==0){e.rugWith=null;PeopleLightsSite.runner(l,b,false);}}
        var k=actor(l,e.kelly);
        switch(e.stage){
            case PROLOGUE->prologue(l,e,k);
            case MORNING_AFTER->morningAfter(l,e,k);
            case FIRST_DAY->firstDay(l,e,k);
            case FIRST_NIGHT->firstNight(l,e,k);
            case STAN_MORNING->stanMorning(l,e,k);
            case SECOND_DAY->secondDay(l,e,k);
            case LAST_EVENING->lastEvening(l,e,k);
            case LAST_NIGHT->lastNight(l,e,k);
            case LAST_MORNING->lastMorning(l,e);
            case SOLD_MORNING->soldMorning(l,e,k);
            default->{}
        }
        // A companion who sees the other standing is counted, once.
        var other=actor(l,e.likeness);
        if(other!=null)for(var r:readers(l,b))if(e.has(r)&&!isMark(r,e)&&r.distanceTo(other)<24&&r.hasLineOfSight(other)){var own=own(r);if(!own.getBoolean("SawTheOther"))flag(r,"SawTheOther");
            if(e.stage==SECOND_DAY&&!own.getBoolean("SawBehindTheChair")){flag(r,"SawBehindTheChair");flagMark(l,e,"SeenBehindHim");}}
        // The ladder in the storeroom, creaking with a body coming up it.
        if(e.ladderAt>0){long d=e.tick-e.ladderAt;if(d==0||d==10||d==20)sound(l,b,v(6.5,PeopleLightsSite.STUDY,-20.5),SoundEvents.LADDER_STEP,.9F);if(d>=20)e.ladderAt=0;}
    }

    /** The first day in the finished house: the commute past her, the desk and her wheels on the four surfaces, the first pull, the rug, lunch. */
    static void firstDay(ServerLevel l,Evening e,@Nullable LiteraryActor k){
        var b=e.base;if(e.wakeAt>0||k==null)return;var m=mark(l,e);
        switch(e.beat){
            case 0,1->{if(e.since>=BEAT&&unseen(l,e,of(k,b),PULL_FROM,at(PeopleLightsSite.CHAIR_BY_SOFA)))startPull(l,e,k);}
            case 2->{
                var before=k.position();
                if(!e.routeDone){if(follow(l,e,k,HOUSEHOLD,.11))e.routeDone=true;wheelSound(l,e,k,before);
                    if(!e.surfacesSaid)for(var r:readers(l,b))if(PeopleLightsSite.upstairs(rel(r.position(),b))){e.surfacesSaid=true;note(r,PeopleLightsTexts.N_SURFACES);}}
                // While Mark sits at his desk, the other stands at the top of the ladder behind him.
                if(m!=null){boolean atDesk=rel(m.position(),b).distanceTo(at(PeopleLightsSite.DESK_CHAIR))<1.5;var like=actor(l,e.likeness);
                    if(atDesk&&like==null){like=spawn(l,b,LIKENESS,at(LADDER_TOP),Direction.WEST.toYRot());if(like!=null)e.likeness=like.getUUID();}
                    if(!atDesk&&like!=null){like.discard();e.likeness=null;}}
                if(e.since>=FIRST_PULL_AFTER&&unseen(l,e,of(k,b),PULL_FROM,at(PeopleLightsSite.CHAIR_BY_SOFA)))startPull(l,e,k);
            }
            case 3->{
                if(e.since%40==0&&(e.path.isEmpty()||e.pathAt<e.path.size()))l.playSound(null,k.getX(),k.getY(),k.getZ(),PeopleLightsRegistry.PULLING.get(),SoundSource.NEUTRAL,.7F,1F);
                if(e.tick<e.stopUntil){if(m!=null)SceneFootpaths.face(k,m.position(),180);}
                else{boolean there=follow(l,e,k,FIRST_PULL,.035);
                    if(m!=null&&PeopleLightsSite.groundFloor(rel(m.position(),b))&&m.position().distanceTo(k.position())<3&&!own(m).getBoolean("WentDownForTheFirstPull")){
                        e.stopUntil=e.tick+40;say(l,e,"Kelly",PeopleLightsTexts.K_DIDNT_WAKE);flag(m,"WentDownForTheFirstPull");}
                    if((there||e.since>=BEAT)&&unseen(l,e,of(k,b),COUCH,at(PeopleLightsSite.CHAIR_BY_SOFA)))endPull(l,e,k);}
            }
            case 4->{if(e.runnerRolled||e.since>=RUNNER_WAIT){e.beat=5;e.since=0;stopWalking(e);}}
            case 5->{
                var before=k.position();follow(l,e,k,LUNCH,.11);wheelSound(l,e,k,before);
                if(e.since==1)say(l,e,"Kelly",PeopleLightsTexts.K_COLD);
                if(e.since==600)say(l,e,"Kelly","Mark. "+PeopleLightsTexts.K_COLD);
                if(m!=null&&PeopleLightsSite.groundFloor(rel(m.position(),b))&&rel(m.position(),b).distanceTo(at(PeopleLightsSite.FELL))<4){flag(m,"CameWhenCalled");next(l,e,FIRST_NIGHT);}
                else if(e.since>=LUNCH_WAIT)next(l,e,FIRST_NIGHT);
            }
            default->{}
        }
    }
    /** Her wheels stop in the foyer; something else starts. */
    static void startPull(ServerLevel l,Evening e,LiteraryActor k){
        var like=actor(l,e.likeness);if(like!=null)like.discard();e.likeness=null;
        k.appearance(LiteraryActor.STRANGER,KELLY_DRAG);place(k,e.base,PULL_FROM,180);stopWalking(e);
        // Her chair is left standing by the couch, where it can be seen from the rail.
        PeopleLightsSite.chair(l,e.base,PeopleLightsSite.CHAIR_BY_SOFA,Direction.WEST,true);
        note(l,e,PeopleLightsTexts.N_WHEELS_STOP);e.pulled=true;e.beat=3;e.since=0;e.stopUntil=0;
        // 0.4.826: where he was when he heard it, for the account.
        var m=mark(l,e);if(m!=null){var own=own(m);var r=rel(m.position(),e.base);own.putString("PullFrom",r.distanceTo(at(PeopleLightsSite.DESK_CHAIR))<1.5?"desk":PeopleLightsSite.upstairs(r)?"up":"down");save(m,own);}
    }
    /** Back up onto the couch, and the rug asked about. */
    static void endPull(ServerLevel l,Evening e,LiteraryActor k){
        k.appearance(LiteraryActor.STRANGER,KELLY_CHAIR);place(k,e.base,COUCH,Direction.WEST.toYRot());stopWalking(e);
        PeopleLightsSite.chair(l,e.base,PeopleLightsSite.CHAIR_BY_SOFA,Direction.WEST,false);
        var m=mark(l,e);
        if(m!=null){if(!own(m).getBoolean("WentDownForTheFirstPull"))note(m,PeopleLightsTexts.N_BACK_UP+" "+PeopleLightsTexts.N_NOT_FIRST);cue(m,PeopleLightsTexts.C_RUG);}
        e.beat=4;e.since=0;
    }

    /** The first night: woken to her side of the bed empty, the pull from the kitchen, the round of the ground floor, never stopping for anyone. */
    static void startRound(ServerLevel l,Evening e){
        var k=actor(l,e.kelly);if(k==null)return;
        k.appearance(LiteraryActor.STRANGER,KELLY_DRAG);place(k,e.base,ISLAND,180);stopWalking(e);
        e.since=0;e.laps=0;e.gotUp=false;e.streaksTold.clear();e.bitten.clear();e.followed.clear();e.faceUntil=0;e.faceWho=null;
        var m=mark(l,e);e.markWoke=m==null?null:m.position();
    }
    static void firstNight(ServerLevel l,Evening e,@Nullable LiteraryActor k){
        var b=e.base;if(e.wakeAt>0||k==null)return;
        if(e.since%40==0)l.playSound(null,k.getX(),k.getY(),k.getZ(),PeopleLightsRegistry.PULLING.get(),SoundSource.NEUTRAL,.7F,1F);
        if(e.tick<e.faceUntil&&e.faceWho!=null){var w=l.getServer().getPlayerList().getPlayer(e.faceWho);if(w!=null)SceneFootpaths.face(k,w.position(),180);}
        else if(follow(l,e,k,PeopleLightsSite.ROUND,.035)){e.laps++;stopWalking(e);}
        // On the second pass of the newel and after, her thighs leave streaks on the tile.
        boolean bleeding=e.laps>=2||e.laps==1&&e.pathAt>3;
        if(bleeding)for(var at:PeopleLightsSite.STREAKS)if(PeopleLightsSite.streakStage(l,b,at)==-1&&rel(k.position(),b).distanceTo(at(at))<1.2)PeopleLightsSite.streak(l,b,at,0);
        // 0.4.826: told to each reader as they come upon one. It was told to everybody in the house, in the dark bedroom as well.
        if(bleeding)for(var r:readers(l,b))if(!e.streaksTold.contains(r.getUUID()))for(var at:PeopleLightsSite.STREAKS)
            if(PeopleLightsSite.streakStage(l,b,at)>=0&&rel(r.position(),b).distanceTo(at(at))<8&&inSight(r,b,at(at).add(0,.1,0))){e.streaksTold.add(r.getUUID());note(r,PeopleLightsTexts.N_STREAKS);break;}
        for(var r:readers(l,b))if(r.position().distanceTo(k.position())<4){int n=e.followed.merge(r.getUUID(),1,Integer::sum);if(n>=200&&!own(r).getBoolean("FollowedHer"))flag(r,"FollowedHer");}
        var m=mark(l,e);if(m!=null&&!e.gotUp&&e.markWoke!=null&&m.position().distanceTo(e.markWoke)>1.5){e.gotUp=true;flag(m,"GotUpInTheNight");}
        if(e.since>=ROUND_LENGTH){
            stopWalking(e);if(m!=null&&!e.gotUp&&e.markWoke!=null)flag(m,"LayThere");
            // 0.4.823: the night ends in the dark, like every other night; the blood is gone and the lights on by the time they wake. 0.4.826: and she is back in bed by then.
            // She was in it from one tick to the next, five seconds before the dark came.
            sleepAll(l,e,PeopleLightsRest.BEDROOM,DARK,()->{kelly(l,e,KELLY_BED,at(PeopleLightsSite.BED),0);PeopleLightsSite.clearStreaks(l,b);PeopleLightsSite.lights(l,b,true);});e.afterWake=()->next(l,e,STAN_MORNING);
        }
    }
    /** Touched during the round, she bites: one heart, never the last one; then she turns her head to the kitchen. */
    // ------------------------------------------------------------------------------------------------ Stan's morning
    /** Stan on the porch, his truck on the drive, the deer across the road; the kiss at the door; breakfast. */
    static void stanMorning(ServerLevel l,Evening e,@Nullable LiteraryActor k){
        var b=e.base;var s=actor(l,e.stan);var m=mark(l,e);
        switch(e.beat){
            case 0->{
                // Turn three comes on its own, two seconds after the second; left standing, Stan says his side of all three.
                if(e.porchTurn==2&&e.tick>=e.stanAt+40){if(unseen(l,e,of(k,b),AT_DOOR))porchEnd(l,e,k);}
                else if(e.porchTurn<2&&e.since>=BEAT&&unseen(l,e,of(k,b),AT_DOOR)){if(e.porchTurn==0){say(l,e,"Stan",PeopleLightsTexts.S_OFFER);flagMark(l,e,"AskedOnThePorch");}porchEnd(l,e,k);}
            }
            case 1->{
                boolean kiss=m!=null&&k!=null&&m.position().distanceTo(k.position())<1.5;
                if(kiss||e.since>=BEAT){
                    sound(l,b,v(14,PeopleLightsSite.YARD,0),PeopleLightsRegistry.CRASH.get(),1.2F);sound(l,b,v(14,PeopleLightsSite.YARD,0),PeopleLightsRegistry.DEER.get(),1.2F);
                    deer(l,e,false);if(kiss)note(m,PeopleLightsTexts.N_KISS);
                    e.kissAt=e.tick;e.beat=2;e.since=0;stopWalking(e);
                }
            }
            case 2->{
                // Her chair, pushed back inside.
                if(k!=null&&e.tick<=e.kissAt+PUSHED_BACK)place(k,b,AT_DOOR.add(0,0,-2D*(e.tick-e.kissAt)/PUSHED_BACK),0);
                // Stan waves him in and goes to his truck; then breakfast, Kelly pouring coffee. 0.4.826: he drives off, and she is at the table, once nobody is looking at either of them.
                boolean there=s==null||follow(l,e,s,List.of(v(4.5,0,-1.5),v(9.5,PeopleLightsSite.YARD,-3.5)),.12)||e.since>200;
                if(!there||!unseen(l,e,of(s,b),of(k,b),at(PeopleLightsSite.CAR_AT),at(PeopleLightsSite.CAR_AT.south(2)),at(PeopleLightsSite.KELLY_PLACE)))return;
                if(s!=null)s.discard();e.stan=null;stopWalking(e);
                PeopleLightsSite.truck(l,b,false);PeopleLightsSite.door(l,b,0,0,-4,Blocks.SPRUCE_DOOR,Direction.SOUTH,false);
                if(k!=null){k.appearance(LiteraryActor.STRANGER,KELLY_CHAIR);seat(k,b,PeopleLightsSite.KELLY_PLACE,Direction.SOUTH);}
                say(l,e,"Kelly",PeopleLightsTexts.K_FATHER);flagMark(l,e,"AskedAtBreakfast");
                if(m!=null&&own(m).getBoolean("WasBitten"))note(m,PeopleLightsTexts.N_GAUZE);
                e.beat=3;e.since=0;
            }
            case 3->{
                if(e.birthdayAt>0&&e.tick>=e.birthdayAt){e.birthdayAt=0;say(l,e,"Kelly",PeopleLightsTexts.K_HAPPY_BIRTHDAY);}
                if(e.breakfastAt>0?e.tick>=e.breakfastAt+300:e.since>=BEAT)next(l,e,SECOND_DAY);
            }
            default->{}
        }
    }
    /** Stan's third turn, said to the road; the door opens on Kelly in her chair. */
    static void porchEnd(ServerLevel l,Evening e,@Nullable LiteraryActor k){
        var b=e.base;say(l,e,"Stan",PeopleLightsTexts.S_WHY_CALL);say(l,e,"Stan",PeopleLightsTexts.S_PANTYHOSE);
        PeopleLightsSite.door(l,b,0,0,-4,Blocks.SPRUCE_DOOR,Direction.SOUTH,true);
        if(k!=null){k.appearance(LiteraryActor.STRANGER,KELLY_CHAIR);place(k,b,AT_DOOR,0);}
        PeopleLightsSite.chair(l,b,PeopleLightsSite.BED_CHAIR,Direction.NORTH,false);
        e.porchTurn=3;e.beat=1;e.since=0;
    }
    /** The porch, turn one: whether Mark can say the word. */
    static void porchTurn1(ServerPlayer p,Evening e){
        var l=p.serverLevel();flag(p,"AskedOnThePorch");
        LiteraryChoiceMenu.open(p,"Stan",Map.of(2,icon(Items.WHITE_BED,PeopleLightsTexts.M_NOT_AWAKE),6,icon(Items.LEATHER_BOOTS,PeopleLightsTexts.M_SLEEPWALKING)),()->e.stage==STAN_MORNING&&e.beat==0&&e.porchTurn==0,slot->{
            if(slot!=2&&slot!=6)return false;if(e.porchTurn!=0)return true;
            say(l,e,"Mark",slot==2?PeopleLightsTexts.M_NOT_AWAKE:PeopleLightsTexts.M_SLEEPWALKING);if(slot==6)flag(p,"SaidSleepwalking");
            say(l,e,"Stan",PeopleLightsTexts.S_OFFER);e.porchTurn=1;porchTurn2(p,e);return true;});
    }
    /** The porch, turn two: what Mark says to the offer. */
    static void porchTurn2(ServerPlayer p,Evening e){
        var l=p.serverLevel();
        LiteraryChoiceMenu.open(p,"Stan",Map.of(1,icon(Items.PAPER,PeopleLightsTexts.M_GENEROUS),4,icon(Items.GOLD_NUGGET,PeopleLightsTexts.M_BUY_BACK),7,icon(Items.BREAD,PeopleLightsTexts.M_TAKE_CARE)),()->e.stage==STAN_MORNING&&e.beat==0&&e.porchTurn==1,slot->{
            if(slot!=1&&slot!=4&&slot!=7)return false;if(e.porchTurn!=1)return true;
            String reply=slot==1?"generous":slot==4?"buy_her_back":"take_care";var own=own(p);own.putString("OfferReply",reply);save(p,own);
            say(l,e,"Mark",slot==1?PeopleLightsTexts.M_GENEROUS:slot==4?PeopleLightsTexts.M_BUY_BACK:PeopleLightsTexts.M_TAKE_CARE);
            say(l,e,"Stan",slot==1?PeopleLightsTexts.S_REPLY_GENEROUS:slot==4?PeopleLightsTexts.S_REPLY_BUY_BACK:PeopleLightsTexts.S_REPLY_TAKE_CARE);
            e.porchTurn=2;e.stanAt=e.tick;return true;});
    }
    /** Breakfast: what her father was doing here. */
    static void breakfastMenu(ServerPlayer p,BlockPos b,Evening e){
        var l=p.serverLevel();flag(p,"AskedAtBreakfast");
        LiteraryChoiceMenu.open(p,PeopleLightsTexts.K_FATHER,Map.of(2,icon(Items.CAKE,PeopleLightsTexts.M_LIE),6,icon(Items.PAPER,PeopleLightsTexts.M_TRUTH)),()->e.stage==STAN_MORNING&&e.beat>=2&&e.breakfastAt==0,slot->{
            if(slot!=2&&slot!=6)return false;if(e.breakfastAt>0)return true;
            if(slot==2){say(l,e,"Mark",PeopleLightsTexts.M_LIE);flag(p,"LiedAtBreakfast");}
            else{say(l,e,"Mark",PeopleLightsTexts.M_TRUTH);say(l,e,"Kelly",PeopleLightsTexts.K_OUR_HOUSE);e.birthdayAt=e.tick+200;flag(p,"TruthAtBreakfast");}
            PeopleLightsSite.check(l,b,true);e.breakfastAt=e.tick;return true;});
    }

    // ------------------------------------------------------------------------------------------------ the second day
    /** The heartbeat when he stands still, and is not being told something; the other behind the chair at the lip; late lunch. */
    static void secondDay(ServerLevel l,Evening e,@Nullable LiteraryActor k){
        var b=e.base;var m=mark(l,e);
        if(m!=null){var at=m.position();if(e.markLast!=null&&at.distanceToSqr(e.markLast)<1e-4){if(++e.stillFor>=40&&(e.stillFor-40)%30==0&&!reading(m))corner(m,PeopleLightsTexts.C_HEARTBEAT);}else e.stillFor=0;e.markLast=at;}
        ServerPlayer rider=null;for(var r:readers(l,b))if(r.getVehicle() instanceof PeopleLightsChair c&&c.pushes()>=1){rider=r;break;}
        var like=actor(l,e.likeness);
        if(rider!=null){var behind=rel(rider.getVehicle().position(),b).add(0,0,-1);
            if(like==null){like=spawn(l,b,LIKENESS,behind,0);if(like!=null)e.likeness=like.getUUID();}else place(like,b,behind,0);}
        else if(like!=null){like.discard();e.likeness=null;}
        if(!e.hipSaid&&e.since>=SHOWER_WAIT){e.hipSaid=true;note(l,e,PeopleLightsTexts.N_HIP);}
        if(e.since==CHAIR_CUE&&m!=null&&!own(m).getBoolean("SatInHerChair"))cue(m,PeopleLightsTexts.C_SPARE_CHAIR);
        if((e.since>=LONG_WAIT||e.hauledAt>0&&e.tick>=e.hauledAt+200)&&unseen(l,e,of(k,b),COUCH))lateLunch(l,e);
    }
    /** Just one more night. */
    static void lateLunch(ServerLevel l,Evening e){
        for(var r:readers(l,e.base))if(r.getVehicle() instanceof PeopleLightsChair c)c.stand(r);
        say(l,e,"Kelly",PeopleLightsTexts.K_ONE_MORE);say(l,e,"Mark",PeopleLightsTexts.M_LOVE);say(l,e,"Kelly",PeopleLightsTexts.K_ATHLETIC);
        next(l,e,LAST_EVENING);
    }
    /** A rider's push toward the stair: the chair rocks forward a little each time; the push that would go over is hauled back. */
    public static void rock(ServerPlayer p,PeopleLightsChair chair){
        var b=chair.base();var e=evening(b);if(e==null||p.getVehicle()!=chair||e.stage!=SECOND_DAY&&e.stage!=LAST_EVENING)return;var l=p.serverLevel();
        if(!chair.atLip()||Math.abs(net.minecraft.util.Mth.wrapDegrees(chair.getYRot()-Direction.SOUTH.toYRot()))>45)return;
        boolean mark=isMark(p,e);chair.push(.3);
        if(mark&&chair.pushes()>=1&&!own(p).getBoolean("RockedAtTheLip")){note(p,PeopleLightsTexts.N_DEAL);flag(p,"RockedAtTheLip");}
        if(chair.pushes()>LIP_PUSHES){
            chair.haulBack();e.hauledAt=e.tick;e.ladderAt=e.tick;
            p.addEffect(new MobEffectInstance(MobEffects.CONFUSION,NAUSEA,0,false,false));
            if(mark){flag(p,"PushedPast");note(p,PeopleLightsTexts.N_HAULED);}
            var like=actor(l,e.likeness);if(like!=null){like.discard();e.likeness=null;}
        }
    }
    /** Any right-click while riding the chair is a push as well. */
    @SubscribeEvent public static void rockBlock(PlayerInteractEvent.RightClickBlock event){if(event.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND&&event.getEntity() instanceof ServerPlayer p&&p.getVehicle() instanceof PeopleLightsChair c){rock(p,c);event.setCanceled(true);}}
    @SubscribeEvent public static void rockItem(PlayerInteractEvent.RightClickItem event){if(event.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND&&event.getEntity() instanceof ServerPlayer p&&p.getVehicle() instanceof PeopleLightsChair c){rock(p,c);event.setCanceled(true);}}
    @SubscribeEvent public static void rockChair(PlayerInteractEvent.EntityInteract event){if(event.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND&&event.getEntity() instanceof ServerPlayer p&&event.getTarget() instanceof PeopleLightsChair c&&p.getVehicle()==c){rock(p,c);event.setCanceled(true);}}

    // ------------------------------------------------------------------------------------------------ the last evening
    /** The couch and the show; the other at the loft rail; bedtime. */
    static void lastEvening(ServerLevel l,Evening e,@Nullable LiteraryActor k){
        var b=e.base;var m=mark(l,e);if(e.upAt>0){if(e.tick>=e.upAt)next(l,e,LAST_NIGHT);return;}
        if(k==null)return;
        if(e.beat==1){
            // Every so often she wheels off to the kitchen and the show pauses itself until she is back.
            var before=k.position();
            switch(e.trip){
                case 0->{if(e.tick>=e.tripAt+400){e.trip=1;PeopleLightsSite.tv(l,b,false);stopWalking(e);}}
                case 1->{if(follow(l,e,k,List.of(v(3.5,0,-10.5),v(2.5,0,-13.5)),.11)){e.trip=2;e.tripAt=e.tick;stopWalking(e);}wheelSound(l,e,k,before);}
                case 2->{if(e.tick>=e.tripAt+80){e.trip=3;stopWalking(e);}}
                default->{if(follow(l,e,k,List.of(v(3.5,0,-10.5),COUCH),.11)){e.trip=0;e.tripAt=e.tick;stopWalking(e);PeopleLightsSite.tv(l,b,true);SceneFootpaths.face(k,k.position().add(-1,0,0),180);
                        if(m!=null&&!e.couchNoted){e.couchNoted=true;note(m,PeopleLightsTexts.N_COUCH);}}wheelSound(l,e,k,before);}
            }
            // Up at the loft rail, the other, for one second, if he looks up from the couch.
            if(!e.lookedUp&&m!=null&&rel(m.position(),b).distanceTo(at(PeopleLightsSite.SOFA))<1.5){
                var eye=m.position().add(0,m.getEyeHeight(),0);var target=Vec3.atBottomCenterOf(b.offset(PeopleLightsSite.LIKENESS_AT)).add(0,1.6,0);
                if(look(m).dot(target.subtract(eye).normalize())>.9){e.lookedUp=true;e.lookedUpAt=e.tick;flag(m,"LookedUp");showOther(l,e);}
            }
            if(e.lookedUp&&!e.lookedUpDone&&e.tick>=e.lookedUpAt+LOOKED_UP_SHOWN){e.lookedUpDone=true;showOther(l,e);}
            // 0.4.826: once she is back beside him. She was fetched to the couch from wherever she had wheeled off to.
            if((e.since>=LONG_WAIT||e.lookedUp&&e.tick>=e.lookedUpAt+400)&&(e.trip==0||e.since>=2*LONG_WAIT&&unseen(l,e,of(k,b),COUCH)))bedtime(l,e);
        }
        else if(e.beat==0&&e.since>=LONG_WAIT)bedtime(l,e);
        else if(e.beat==0&&e.since==COUCH_CUE&&m!=null)cue(m,PeopleLightsTexts.C_COUCH);
        else if(e.beat==2&&!e.bedtimeDone&&e.tick>=e.bedtimeAt+BEAT)bedtimeEnd(l,e);
    }
    /** What's with you tonight? */
    static void bedtime(ServerLevel l,Evening e){
        say(l,e,"Kelly",PeopleLightsTexts.K_WHATS_WITH_YOU);e.beat=2;e.since=0;e.bedtimeAt=e.tick;e.bedtimeDone=false;stopWalking(e);
        var k=actor(l,e.kelly);if(k!=null&&k.phase()==KELLY_CHAIR){place(k,e.base,COUCH,Direction.WEST.toYRot());PeopleLightsSite.tv(l,b(e),true);}
        var m=mark(l,e);if(m!=null)bedtimeMenu(m,e);
    }
    static BlockPos b(Evening e){return e.base;}
    static void bedtimeMenu(ServerPlayer p,Evening e){
        var l=p.serverLevel();
        LiteraryChoiceMenu.open(p,PeopleLightsTexts.K_WHATS_WITH_YOU,Map.of(2,icon(Items.RED_DYE,PeopleLightsTexts.M_YOU),6,icon(Items.OAK_STAIRS,PeopleLightsTexts.M_UPSTAIRS)),()->e.stage==LAST_EVENING&&e.beat==2&&!e.bedtimeDone,slot->{
            if(slot!=2&&slot!=6)return false;if(e.bedtimeDone)return true;
            say(l,e,"Mark",slot==2?PeopleLightsTexts.M_YOU:PeopleLightsTexts.M_UPSTAIRS);if(slot==6)say(l,e,"Kelly",PeopleLightsTexts.K_DIFFERENT);
            bedtimeEnd(l,e);return true;});
    }
    /** The call and response, and up to bed. 0.4.830: in a short dark; they had been standing in the bedroom from one moment to the next. */
    static void bedtimeEnd(ServerLevel l,Evening e){
        if(e.bedtimeDone)return;e.bedtimeDone=true;
        say(l,e,"Kelly",PeopleLightsTexts.K_DONT_SELL);say(l,e,"Mark",PeopleLightsTexts.M_I_KNOW);say(l,e,"Kelly",PeopleLightsTexts.K_SCARED);
        each(l,e,PeopleLights::blink);e.upAt=e.tick+BLINK;
    }

    // ------------------------------------------------------------------------------------------------ the last night
    /** The change of mind, the drops into the sawdust, the door, the walk backward to the bed, the dream. */
    static void lastNight(ServerLevel l,Evening e,@Nullable LiteraryActor k){
        var b=e.base;var m=mark(l,e);if(e.wakeAt>0)return;
        if(e.beat==0){
            if(!e.doorCued&&e.since>=DOOR_CUE_AFTER){e.doorCued=true;if(m!=null){note(m,PeopleLightsTexts.N_CHARADE);cue(m,PeopleLightsTexts.C_THE_DOOR);}}
            boolean near=false;for(var r:readers(l,b))if(rel(r.position(),b).distanceTo(at(PeopleLightsSite.BEDROOM_DOOR))<2){near=true;break;}
            if(near&&e.doorCued){
                if(!e.dropsOn){e.dropsOn=true;e.beat=0;}
                if(e.since%60==0)sound(l,b,v(.5,0,-7.5),PeopleLightsRegistry.DROPS.get(),.8F);
                if(e.since%90==0)sound(l,b,at(PeopleLightsSite.LIKENESS_AT),PeopleLightsRegistry.GIGGLE.get(),.6F);
                if(!e.teaSaid){e.teaSaid=true;note(l,e,PeopleLightsTexts.N_TEA);if(m!=null)then(m,PeopleLightsTexts.C_CATCH_ONE);}
            }
            // Left open, the door shuts itself.
            if(e.since>=BEAT)shutDoor(l,e,null);
        }
        else if(e.beat==1){
            if(m!=null&&e.backFrom!=null&&e.tick>=e.backAt){
                var to=along(backPath(b,e.backFrom),Math.min(1,(double)(e.tick-e.backAt)/BACKWARD_WALK));
                m.teleportTo(l,to.x,to.y,to.z,m.getYRot(),m.getXRot());m.setDeltaMovement(Vec3.ZERO);
                m.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,Vec3.atCenterOf(b.offset(PeopleLightsSite.BEDROOM_DOOR)).add(0,.5,0));
            }
            if(e.tick>=e.backAt+BACKWARD_WALK){
                note(l,e,PeopleLightsTexts.N_SHADOW);sound(l,b,v(.5,0,-18.5),PeopleLightsRegistry.SQUIRREL.get(),.6F);
                e.beat=2;sleepAll(l,e,PeopleLightsRest.TO_THE_LAST,DARK*2,()->note(l,e,PeopleLightsTexts.N_DREAM));e.afterWake=()->next(l,e,LAST_MORNING);
            }
        }
    }
    /** The backward walk's path: from where he stood through the doorway and in past the door to the foot of the bed, so the walk never cuts through the wall, the chair or the bed; straight there when he was already inside. */
    static List<Vec3> backPath(BlockPos b,Vec3 from){
        var o=new Vec3(b.getX(),b.getY(),b.getZ());var path=new ArrayList<Vec3>();path.add(from);
        if(from.z-b.getZ()>=-20){path.add(DOORWAY.add(o));path.add(DOOR_INSIDE.add(o));}
        path.add(BED_FOOT.add(o));return path;
    }
    /** The point a fraction t of the way along the path, measured by length. */
    static Vec3 along(List<Vec3> path,double t){
        double total=0;for(int i=1;i<path.size();i++)total+=path.get(i).distanceTo(path.get(i-1));
        var last=path.get(path.size()-1);if(total<=0)return last;double want=Math.max(0,t)*total;
        for(int i=1;i<path.size();i++){var a=path.get(i-1);var c=path.get(i);double d=a.distanceTo(c);if(want<=d)return d<=0?c:a.lerp(c,want/d);want-=d;}
        return last;
    }
    /** The bedroom door shut and locked, by a reader or by its own weight; Mark is walked backward to the bed. */
    static void shutDoor(ServerLevel l,Evening e,@Nullable ServerPlayer by){
        var b=e.base;if(e.doorShut)return;e.doorShut=true;
        PeopleLightsSite.door(l,b,-1,0,-20,Blocks.OAK_DOOR,Direction.NORTH,false);sound(l,b,at(PeopleLightsSite.BEDROOM_DOOR),PeopleLightsRegistry.LATCH.get(),.8F);
        if(by==null)note(l,e,PeopleLightsTexts.N_SWUNG);note(l,e,PeopleLightsTexts.N_LINE);
        var m=mark(l,e);if(m!=null)WAITING.remove(m.getUUID());var o=new Vec3(b.getX(),b.getY(),b.getZ());e.backFrom=m==null?BEDROOM.add(o):m.position();e.backAt=e.tick;e.beat=1;e.since=0;
        // 0.4.826: the walk is out of the hall or across the bedroom. If he is anywhere else when the door shuts itself, a short dark sets him in the doorway first: the
        // straight way to the bed was through the floors and the walls.
        if(m!=null&&!byTheDoor(rel(m.position(),b))){blink(m);e.backFrom=DOORWAY.add(o);e.backAt=e.tick+BLINK;}
    }
    /** The hall outside the bedroom, or the bedroom. */
    static boolean byTheDoor(Vec3 r){return PeopleLightsSite.groundFloor(r)&&r.x<1&&(r.z<-20||r.x>=-2&&r.z<-11.5);}
    /** The morning in the bed: his legs, the closing lines, the window. */
    static void lastMorning(ServerLevel l,Evening e){
        var b=e.base;if(e.closingDone)return;
        if(e.tick>=e.closingAt){
            if(e.closingAt_i<PeopleLightsTexts.N_CLOSING.size()){note(l,e,PeopleLightsTexts.N_CLOSING.get(e.closingAt_i++));e.closingAt=e.tick+CLOSING_GAP;}
            else{e.closingDone=true;PeopleLightsSite.window(l,b,true);var m=mark(l,e);if(m!=null)cue(m,PeopleLightsTexts.C_WINDOW);readyAll(l,e,"stayed");next(l,e,OVER);}
        }
    }
    /** Sold: the three leave by the garage, Kelly wheeling, Stan by his truck. */
    /** 0.4.823: she wheels on while someone is with her, and it is over when someone walks out onto the apron, past the truck. */
    static void soldMorning(ServerLevel l,Evening e,@Nullable LiteraryActor k){
        var b=e.base;if(e.wakeAt>0)return;
        boolean out=false,near=false;
        for(var r:readers(l,b)){if(!e.has(r))continue;e.leaving.add(r.getUUID());if(PeopleLightsSite.onApron(rel(r.position(),b)))out=true;if(k!=null&&r.distanceTo(k)<4)near=true;}
        if(out||e.since>=SOLD_WAIT){note(l,e,PeopleLightsTexts.N_SOLD_LAST);readyAll(l,e,"sold");next(l,e,OVER);return;}
        if(k==null||!near)return;
        var before=k.position();follow(l,e,k,TO_GARAGE,.11);wheelSound(l,e,k,before);
    }
    /**
     * 0.4.826: sold, and out of the house by another of its doors: the garage's back door is as near as the drive is. It is over for that reader there. The evening
     * was thrown away with its ending, and began again from the loft.
     */
    static void wentOut(net.minecraft.server.MinecraftServer server,Evening e){
        for(var it=e.leaving.iterator();it.hasNext();){var r=server.getPlayerList().getPlayer(it.next());
            if(r!=null&&(!r.isAlive()||r.isSpectator()||here(r,e.base)))continue;it.remove();
            if(r!=null&&!own(r).getBoolean("Completed")){note(r,PeopleLightsTexts.N_SOLD_LAST);ready(r,e,"sold");}}
    }
    /** His legs are gone: the reader is on their hands from here until they leave the house. */
    static void crawl(ServerPlayer p){
        p.setForcedPose(Pose.SWIMMING);p.setPose(Pose.SWIMMING);p.refreshDimensions();CRAWLERS.put(p.getUUID(),0L);
        HousePackets.send(p,new EndingKeepsakePayload(EndingKeepsakePayload.CRAWL,1_000_000));
    }
    static void uncrawl(ServerPlayer p){
        if(CRAWLERS.remove(p.getUUID())==null)return;
        if(p.getForcedPose()==Pose.SWIMMING)p.setForcedPose(null);p.refreshDimensions();
        HousePackets.send(p,new EndingKeepsakePayload(EndingKeepsakePayload.CRAWL,1));
    }

    static void bite(ServerPlayer p,Evening e,LiteraryActor k){
        if(!e.bitten.add(p.getUUID()))return;
        float dmg=Math.min(2F,Math.max(0F,p.getHealth()-1F));
        if(dmg>0){p.invulnerableTime=0;p.hurt(p.serverLevel().damageSources().generic(),dmg);}
        if(p.getHealth()<1F)p.setHealth(1F);
        e.faceUntil=e.tick+20;e.faceWho=p.getUUID();note(p,PeopleLightsTexts.N_AWAIT);flag(p,"WasBitten");
    }

    /** 0.4.822: the loft's moment, Mark's: a kiss (or, for a reader drawn to no one, {@code her} head on his shoulder), and "our house". */
    static void loft(ServerPlayer p,Evening e,LiteraryActor k){
        var l=p.serverLevel();
        if(!isMark(p,e)){cue(p,PeopleLightsTexts.C_THEIRS);return;}
        if(e.loftDone||e.wakeAt>0)return;
        // 0.4.830: she stays as she lies. Turned to face him, she swung round where she was, and lay across his side of the mattress.
        e.loftDone=true;e.loftAt=e.tick;
        boolean kiss=!"friend".equals(e.partner);
        note(l,e,kiss?PeopleLightsTexts.N_KISS_LOFT:PeopleLightsTexts.N_CLOSE_LOFT);flag(p,kiss?"KissedOnTheLoft":"HeldOnTheLoft");
        say(l,e,"Kelly",PeopleLightsTexts.K_OUR_HOUSE_LOFT);say(l,e,"Mark",PeopleLightsTexts.M_OUR_HOUSE_LOFT);
    }
    /** The first night: up in the rafters, the two of them, the bucket standing at the edge for a railing; then the mattress. */
    static void prologue(ServerLevel l,Evening e,@Nullable LiteraryActor k){
        if(e.wakeAt>0)return;
        var m=mark(l,e);
        // 0.4.830: what to do next is said once the chat has gone from the screen. Four lines of it reach as high as this one, and it was written over them.
        if(!e.loftDone&&e.since%600==OPENING+TOLD&&m!=null)cue(m,PeopleLightsTexts.C_LIE_DOWN);
        if(e.loftDone&&(e.tick-e.loftAt)%600==TOLD&&m!=null)cue(m,PeopleLightsTexts.C_SLEEP);
        // Nobody keeps the house waiting all night: the evening goes to bed on its own in the end.
        if(e.loftDone&&e.tick>=e.loftAt+BEAT||e.since>=2*BEAT)bed(l,e);
    }
    /** To bed on the mattress, the left side: the night, and the morning after it. */
    static void bed(ServerLevel l,Evening e){
        note(l,e,PeopleLightsTexts.N_TOWNHOUSE);note(l,e,PeopleLightsTexts.N_NO_EXCUSE);
        sleepAll(l,e,PeopleLightsRest.LOFT,DARK,()->kelly(l,e,KELLY_FLOOR,at(PeopleLightsSite.FELL),0));e.afterWake=()->next(l,e,MORNING_AFTER);
    }
    /** The other stands at the loft rail, sent afresh to each reader: whether Mark is sent her is decided when she appears. */
    static void showOther(ServerLevel l,Evening e){
        var old=actor(l,e.likeness);if(old!=null)old.discard();e.likeness=null;
        var like=spawn(l,e.base,LIKENESS,at(PeopleLightsSite.LIKENESS_AT),0);if(like!=null)e.likeness=like.getUUID();
    }
    /** The morning after: the squirrel, the stair counted, Stan through the front door, the hospital a dark. */
    static void morningAfter(ServerLevel l,Evening e,@Nullable LiteraryActor k){
        var b=e.base;if(e.wakeAt>0)return;
        var s=actor(l,e.stan);
        if(s==null&&!e.stanThere){
            if(e.since%60==30)sound(l,b,at(PeopleLightsSite.FELL),PeopleLightsRegistry.SQUIRREL.get(),.5F);
            if(e.since>=STAN_COMES&&unseen(l,e,v(.5,0,-3.5))){PeopleLightsSite.door(l,b,0,0,-4,Blocks.SPRUCE_DOOR,Direction.SOUTH,true);s=spawn(l,b,STAN,v(.5,0,-3.5),180);if(s!=null){e.stan=s.getUUID();e.stanAt=e.tick;}}
            return;
        }
        if(s!=null&&!e.stanThere){
            boolean there=follow(l,e,s,List.of(v(.5,0,-5.5),v(-.5,0,-7.5)),.12);
            if(!there&&e.tick-e.stanAt>200&&unseen(l,e,of(s,b),v(-.5,0,-7.5))){place(s,b,v(-.5,0,-7.5),0);there=true;}
            if(there){e.stanThere=true;e.stanAt=e.tick;stopWalking(e);PeopleLightsSite.door(l,b,0,0,-4,Blocks.SPRUCE_DOOR,Direction.SOUTH,false);
                if(k!=null)SceneFootpaths.face(s,k.position(),180);
                note(l,e,PeopleLightsTexts.N_STAN_WORKS);
                var m=mark(l,e);if(m!=null){var own=own(m);if(own.getInt("GotUpAfter")==-1&&e.up.contains(m.getUUID())){own.putInt("GotUpAfter",STAN_COMES/20);save(m,own);note(m,PeopleLightsTexts.N_WHERE_I_WAS);}}}
            return;
        }
        if(e.stanThere&&e.tick-e.stanAt==100){
            note(l,e,PeopleLightsTexts.N_WHY_UP_THERE);note(l,e,PeopleLightsTexts.N_FINISHED);
            sleepAll(l,e,PeopleLightsRest.FOYER,DARK,()->{clearActors(l,b);e.kelly=null;e.stan=null;PeopleLightsSite.finish(l,b);PeopleLightsSite.lights(l,b,true);
                kelly(l,e,KELLY_CHAIR,COUCH,Direction.WEST.toYRot());PeopleLightsSite.chair(l,b,PeopleLightsSite.CHAIR_BY_SOFA,Direction.WEST,false);PeopleLightsSite.chair(l,b,PeopleLightsSite.BED_CHAIR,Direction.NORTH,false);});
            e.afterWake=()->next(l,e,FIRST_DAY);
        }
    }

    // ------------------------------------------------------------------------------------------------ each reader
    static void reader(ServerPlayer p,BlockPos b,CompoundTag own,Evening e){
        var r=rel(p.position(),b);var l=p.serverLevel();
        if(own.getBoolean("Completed"))return;
        // Every reader in the evening is told the same Kelly as Mark.
        if(e.stage>WALK_IN&&!e.partner.equals(own.getString(PeopleLightsTexts.PARTNER))){own.putString(PeopleLightsTexts.PARTNER,e.partner);save(p,own);}
        // 0.4.830: one of the evening's own who had stepped out, and is back after it ended without them. They are told how.
        if(e.stage==OVER&&e.outcome!=null){if("sold".equals(e.outcome))note(p,PeopleLightsTexts.N_SOLD_LAST);ready(p,e,e.outcome);return;}
        overTheEdge(p,r,e);
        switch(e.stage){
            case WALK_IN->{
                // 0.4.822: a step in through the gate, and the dark comes down; it opens on the loft.
                if(r.z<-1.5){
                    e.partner=PeopleLightsTexts.partner(HouseRead.drawnTo(p));own.putString(PeopleLightsTexts.PARTNER,e.partner);
                    if(e.mark==null){e.mark=p.getUUID();e.markName=p.getGameProfile().getName();own.putString("Role","mark");}else if(!isMark(p,e)&&!own.contains("Role"))own.putString("Role","companion");
                    if(!own.contains("GotUpAfter"))own.putInt("GotUpAfter",-1);save(p,own);
                    next(l,e,PROLOGUE);
                }
            }
            case PROLOGUE->{
                if(!own.contains("Role")){own.putString("Role","companion");own.putInt("GotUpAfter",-1);save(p,own);}
                // 0.4.830: a friend who steps in at the gate while the two of them are up there wakes up there as well, out of a dark of their own; once, not each time they go down.
                if(e.wakeAt==0&&!asleep(p)&&!e.up.contains(p.getUUID())&&r.z<-1.5)sleep(p,e,PeopleLightsRest.LOFT,OPENING,black(p),PeopleLightsTexts.N_LOFT);
            }
            case MORNING_AFTER->{
                if(e.wakeAt>0)return;
                if(!own.contains("Role")){own.putString("Role","companion");own.putInt("GotUpAfter",-1);save(p,own);}
                // 0.4.830: counted for whoever was up there in the night, and not for a friend who has just walked in.
                if(own.getInt("GotUpAfter")==-1&&e.up.contains(p.getUUID())&&(PeopleLightsSite.onStair(r)||PeopleLightsSite.groundFloor(r))){own.putInt("GotUpAfter",(int)((e.tick-e.wokeAt)/20));save(p,own);note(p,PeopleLightsTexts.N_THREE_SECONDS);}
                if(p.isCrouching()&&!e.knelt.contains(p.getUUID())&&r.distanceToSqr(at(PeopleLightsSite.FELL))<4){e.knelt.add(p.getUUID());note(p,PeopleLightsTexts.N_KNELT);}
            }
            case FIRST_DAY->{
                if(!own.contains("Role")){own.putString("Role","companion");own.putInt("GotUpAfter",-1);save(p,own);}
                var look=look(p);
                // On the stair, looking over its rail and down the well.
                if(!own.getBoolean("LookedOverTheRail")&&PeopleLightsSite.onStair(r)&&r.y<PeopleLightsSite.STUDY-1){
                    var toWell=v(1,0,-8).subtract(r.add(0,p.getEyeHeight(),0)).normalize();
                    if(look.dot(toWell)>.6){flag(p,"LookedOverTheRail");own.putBoolean("LookedOverTheRail",true);note(p,PeopleLightsTexts.N_STEELED);}}
                // From the study's rail, down at the pull.
                if(e.beat==3&&!own.getBoolean("SawFromTheRail")&&PeopleLightsSite.onStudy(r)&&r.z>-14&&look.y<-.5){flag(p,"SawFromTheRail");own.putBoolean("SawFromTheRail",true);note(p,PeopleLightsTexts.N_LEG);}
                if(holding(p)!=0){if(r.x>=9){release(p);e.rugWith=null;PeopleLightsSite.runnerStored(l,b);note(p,PeopleLightsTexts.N_RUNNER);flag(p,"RunnerInTheGarage");}else if(e.tick-e.rolledAt>=BEAT)release(p);}
            }
            case FIRST_NIGHT->{
                if(!own.contains("Role")){own.putString("Role","companion");own.putInt("GotUpAfter",-1);save(p,own);}
                if(e.wakeAt>0)return;
                if(p.isShiftKeyDown()&&!own.getBoolean("RubbedTheBlood")){var cell=BlockPos.containing(r);
                    if(PeopleLightsSite.streakStage(l,b,cell)==0){PeopleLightsSite.streak(l,b,cell,1);flag(p,"RubbedTheBlood");own.putBoolean("RubbedTheBlood",true);note(p,PeopleLightsTexts.N_RUBBED);}}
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
        var l=p.serverLevel();var e=evening(b);if(e==null)return false;
        var s=l.getBlockState(b.offset(rel));var kind=PeopleLightsBlock.kind(s);
        var r=rel(p.position(),b);var edge=at(PeopleLightsSite.BUCKET_EDGE);
        if(p.getVehicle() instanceof PeopleLightsChair)return false;
        // The last night: a drop caught from the doorway, and the door shut; once shut it is locked, and no hand opens it till morning, whoever's it is.
        boolean bedroomDoor=rel.getX()==PeopleLightsSite.BEDROOM_DOOR.getX()&&rel.getZ()==PeopleLightsSite.BEDROOM_DOOR.getZ()&&rel.getY()>=0&&rel.getY()<=1&&s.is(Blocks.OAK_DOOR);
        if(e.stage==LAST_NIGHT&&e.doorShut&&bedroomDoor){cue(p,PeopleLightsTexts.C_LOCKED);return true;}
        // 0.4.830: nothing else is there for whoever's evening it is not.
        if(!e.has(p)||own.getBoolean("Completed"))return false;
        if(e.stage==LAST_NIGHT&&e.beat==0){
            boolean doorway=r.distanceTo(at(PeopleLightsSite.BEDROOM_DOOR))<2;
            if(bedroomDoor){shutDoor(l,e,p);return true;}
            if(isMark(p,e)&&doorway&&e.dropsOn&&rel.getZ()>PeopleLightsSite.BEDROOM_DOOR.getZ()){if(!e.licked){e.licked=true;note(p,PeopleLightsTexts.N_TASTE);flag(p,"LickedTheDrop");}return true;}
        }
        // The last evening's maintenance, and the couch.
        if(e.stage==LAST_EVENING){
            // The hinge screws are on the side door's upper half; its lower half answers too.
            int job=PeopleLightsSite.MAINTENANCE.indexOf(rel);if(job<0&&rel.equals(PeopleLightsSite.SIDE_DOOR))job=0;
            if(job>=0){flag(p,"DidTheMaintenance");cue(p,job==0?PeopleLightsTexts.C_HINGE:job==1?PeopleLightsTexts.C_SUMP:PeopleLightsTexts.C_FLANGE);sound(l,b,at(rel),SoundEvents.IRON_TRAPDOOR_CLOSE,.4F);return true;}
            if((rel.equals(PeopleLightsSite.SOFA)||rel.equals(PeopleLightsSite.SOFA_B))&&e.beat==0&&isMark(p,e)){cue(p,PeopleLightsTexts.C_SIT_BY_HER);e.beat=1;e.since=0;e.tripAt=e.tick;e.trip=0;return true;}
        }
        // His chair at the desk: on its seat, facing the desk and the rail over the well past it.
        if(rel.equals(PeopleLightsSite.DESK_CHAIR)&&e.stage==FIRST_DAY&&e.beat<=1&&isMark(p,e)&&PeopleLightsSite.onStudy(r)){
            var seat=at(PeopleLightsSite.DESK_CHAIR);p.teleportTo(l,b.getX()+seat.x,b.getY()+seat.y+DESK_SEAT,b.getZ()+seat.z,Direction.SOUTH.toYRot(),0);p.setDeltaMovement(Vec3.ZERO);e.beat=2;e.since=0;return true;}
        if(kind==null){
            // The phone's place on the kitchen wall, before the phone hangs there.
            if(rel.equals(PeopleLightsSite.PHONE_AT))return phone(p,b,own,e);
            return false;
        }
        switch(kind){
            // The banister on the way up to work.
            case BANISTER->{
                if(e.stage==FIRST_DAY&&e.beat==0&&isMark(p,e)){say(l,e,"Mark",PeopleLightsTexts.M_NEED_ANYTHING);say(l,e,"Kelly",PeopleLightsTexts.K_TREE);e.beat=1;}
                return e.stage==FIRST_DAY;
            }
            case RUNNER->{
                // 0.4.826: from the end of the pull, when there is something to hide; and from the hall's end, where it lies if it was let go of. It was there too while it was carried.
                if(e.stage!=FIRST_DAY||e.beat<4||holding(p)!=0||!PeopleLightsSite.RUNNER_CELLS.contains(rel))return false;
                PeopleLightsSite.runnerTaken(l,b);take(p,3,"The rug");e.rugWith=p.getUUID();if(!e.runnerRolled)say(l,e,"Kelly",PeopleLightsTexts.K_WHAT_DOING);e.runnerRolled=true;e.rolledAt=e.tick;flag(p,"RolledTheRunner");
                return true;
            }
            case PHONE->{return phone(p,b,own,e);}
            // 0.4.823: the shower upstairs, on the second day; Kelly's mirror, lowered to where she can see herself; the lamp by the couch.
            case TUB,TUB_SHOWER,SHOWER_CURTAIN->{
                if(e.stage!=SECOND_DAY||rel.getY()!=PeopleLightsSite.STUDY)return false;
                sound(l,b,at(rel),SoundEvents.WATER_AMBIENT,.8F);
                if(isMark(p,e)&&!e.hipSaid){e.hipSaid=true;note(l,e,PeopleLightsTexts.N_HIP);}
                return true;
            }
            case MIRROR->{
                if(!rel.equals(PeopleLightsSite.MIRROR)||e.stage<FIRST_DAY||e.stage>LAST_EVENING)return false;
                if(!PeopleLightsSite.mirrorLowered(l,b)){PeopleLightsSite.mirror(l,b,true);flag(p,"LoweredTheMirror");note(p,PeopleLightsTexts.N_MIRROR);}
                return true;
            }
            case FLOOR_LAMP->{
                if(!rel.equals(PeopleLightsSite.LAMP)||e.stage<FIRST_DAY||e.stage>LAST_NIGHT)return false;
                PeopleLightsSite.lamp(l,b,!PeopleLightsSite.lampOn(l,b));return true;
            }
            case CHAIR->{
                if(e.stage!=SECOND_DAY&&e.stage!=LAST_EVENING||!PeopleLightsSite.onStudy(Vec3.atBottomCenterOf(rel)))return false;
                var chair=PeopleLightsChair.sit(p,b,rel,s.getValue(PeopleLightsBlock.FACING));if(chair==null)return false;
                if(isMark(p,e)){flag(p,"SatInHerChair");note(p,PeopleLightsTexts.N_TRASHCAN);}
                cue(p,PeopleLightsTexts.C_FORWARD_BACK);return true;
            }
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
                PeopleLightsSite.bucket(l,b,1);sound(l,b,edge,PeopleLightsRegistry.BUCKET.get(),.8F);note(p,PeopleLightsTexts.N_RATTLE);e.bucketSet=true;e.bucketAt=e.tick;witnessed(l,e,"SetTheBucket");
                return true;
            }
            case MATTRESS->{
                if(e.stage!=PROLOGUE||e.wakeAt>0)return false;
                if(!e.loftDone){cue(p,isMark(p,e)?PeopleLightsTexts.C_LIE_DOWN:PeopleLightsTexts.C_THEIRS);return true;}
                if(!isMark(p,e)){cue(p,PeopleLightsTexts.C_THEIRS);return true;}
                bed(l,e);return true;
            }
            default->{return false;}
        }
    }
    /** A right-click on one of the household (the actor). */
    public static boolean talk(ServerPlayer p,LiteraryActor a){
        var b=LiteraryVignettes.base(p,PLACE);if(b==null)return false;var e=evening(b);if(e==null||!e.has(p))return false;var own=own(p);if(own.getBoolean("Completed"))return false;
        if(a.getUUID().equals(e.kelly)&&e.stage==PROLOGUE){loft(p,e,a);return true;}
        if(a.getUUID().equals(e.kelly)){if(e.stage==FIRST_NIGHT&&a.phase()==KELLY_DRAG)bite(p,e,a);else kellyMenu(p,b,own,e,a);}
        else if(a.getUUID().equals(e.stan))stanMenu(p,b,own,e);
        else if(a.getUUID().equals(e.likeness)){if(isMark(p,e))cue(p,PeopleLightsTexts.C_NOBODY);else{flag(p,"SawTheOther");cue(p,PeopleLightsTexts.C_RIGHT_THERE);}}
        else return false;
        return true;
    }
    static ItemStack icon(net.minecraft.world.item.Item item,String label){return LiteraryChoiceMenu.icon(item,label);}
    /** What can be said to Kelly: at breakfast, and at bedtime on the last evening; Mark's to answer. */
    static void kellyMenu(ServerPlayer p,BlockPos b,CompoundTag own,Evening e,LiteraryActor k){
        boolean asked=e.stage==STAN_MORNING&&e.beat>=2&&e.breakfastAt==0||e.stage==LAST_EVENING&&e.beat==2&&!e.bedtimeDone;
        if(!asked)return;
        if(!isMark(p,e)){cue(p,PeopleLightsTexts.C_HERS_TO_ANSWER);return;}
        if(e.stage==STAN_MORNING)breakfastMenu(p,b,e);else bedtimeMenu(p,e);
    }
    /** What can be said to Stan, on the porch: Mark's turns. */
    static void stanMenu(ServerPlayer p,BlockPos b,CompoundTag own,Evening e){
        if(e.stage!=STAN_MORNING||e.beat!=0||e.porchTurn>=2)return;
        if(!isMark(p,e)){cue(p,PeopleLightsTexts.C_TALKING_TO_MARK);return;}
        if(e.porchTurn==0)porchTurn1(p,e);else porchTurn2(p,e);
    }

    /** The kitchen phone: Mark's to pick up, from the first finished day to the last evening; Stan, the fair price. */
    static boolean phone(ServerPlayer p,BlockPos b,CompoundTag own,Evening e){
        var l=p.serverLevel();
        if(e.stage<FIRST_DAY||e.stage>LAST_EVENING){cue(p,PeopleLightsTexts.C_PHONE_IDLE);return true;}
        if(!isMark(p,e)){cue(p,PeopleLightsTexts.C_HIS_PHONE);return true;}
        say(l,e,"Mark",e.stage<STAN_MORNING?PeopleLightsTexts.M_SELL_EARLY:PeopleLightsTexts.M_SELL);say(l,e,"Kelly",PeopleLightsTexts.K_DONT_SELL);say(l,e,"Mark",PeopleLightsTexts.M_I_KNOW);
        if(e.stage<STAN_MORNING)flag(p,"SoldBeforeTheOffer");if(!e.pulled)flag(p,"SoldBeforeThePull");
        startSold(l,e);return true;
    }
    /** Sold: the morning Stan's truck comes. */
    static void startSold(ServerLevel l,Evening e){e.sold=true;next(l,e,SOLD_MORNING);}

    // ------------------------------------------------------------------------------------------------ the ending
    /** Over, for everybody in the house whose evening it is. */
    static void readyAll(ServerLevel l,Evening e,String outcome){e.outcome=outcome;for(var r:readers(l,e.base))if(e.has(r))ready(r,e,outcome);}
    /** Over, for one reader. */
    static void ready(ServerPlayer r,Evening e,String outcome){
        var own=own(r);if(own.getBoolean("Completed"))return;if(!own.contains("Role"))own.putString("Role","companion");
        // 0.4.830: who it was that they were in the house with.
        if("companion".equals(own.getString("Role"))&&!e.markName.isEmpty())own.putString(PeopleLightsTexts.MARK,e.markName);
        own.putBoolean("Ready",true);own.putString("Outcome",outcome);own.putInt("Beat",own.getInt("Visit"));complete(r,own);save(r,own);
    }
    /** The ending: the account in the reader's hand, and their Witness line; nothing forced on them stays. */
    public static void complete(ServerPlayer p,CompoundTag own){
        if(own.getBoolean("Completed")||!own.getBoolean("Ready"))return;
        if(p.getVehicle() instanceof PeopleLightsChair c)c.stand(p);
        var book=LiteraryTexts.ending(p.getGameProfile().getName(),PLACE,own);if(!p.getInventory().add(book))p.drop(book,false);
        var story=WitnessAccount.Story.of(PLACE.id());if(story!=null)WitnessAccount.resolve(p,story,own.getString("Outcome"));
        own.putBoolean("Completed",true);LabyrinthData.get(p.server).setCompleted(PLACE.id(),true);
        then(p,PeopleLightsTexts.ended(own.getString("Outcome"),!"companion".equals(own.getString("Role"))));
    }
}
