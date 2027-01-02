package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.PinehookBlock.Kind;
import io.github.knaitoe.theoldesthouse.labyrinth.PinehookTexts.Part;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.364, Last Weekend at Pinehook (docs/PINEHOOK_0_4_364.md), from the owner's proposal "Last Weekend at Pinehook": "A classic adult
 * cabin weekend with recognizable horror archetypes, escalating danger, an actual mystery, and branching character outcomes." Casey has
 * invited everyone to a cabin and arranged a fake slasher prank with Jude, an actor and friend. Len, who owns the cabin, let Casey have it
 * cheaply on the condition that Nina came. Len is blackmailing Nina; when she learns about the prank she sees a way to kill Len and leave
 * the apparent killer's mask with Jude.
 *
 * <p>This first slice is the proposal's own: "arrival, one fake attack, an early unmasking branch, and the real attempted attack on Jude."
 * Casey greets each reader on the porch and offers the parts openly; each part hands over its thing. The evening is the party being a
 * party: the cooler carried to the kitchen (and Casey's secret told to whoever carries it), the music, the argument about the film, the
 * dock, the burgers; Len walks up the lane and Nina goes quiet; a bag behind the shed holds a second strap of elastic; Jude's duffel holds
 * a prop knife. At dusk Casey trips the breaker and Jude, masked, knocks at the window and rattles the back door. A reader who gets to him
 * can pull the mask off, and the evening turns into an awkward talk with Casey instead. Either way Jude goes to the shed to change. Nina
 * goes after him. If someone is with Jude she waits behind the shed and gives up; if she goes in, a reader who gets into the shed while
 * she is at him stops her and sees who it was; otherwise Jude comes back cut and without the costume, asks Casey who else he hired, and a
 * masked figure crosses the far end of the dock.
 *
 * <p>0.4.365, the night (docs/PINEHOOK_0_4_365.md): the proposal's parallel scenes. Jude in the kitchen, Casey talking over him until
 * someone tells him to let Jude talk; what the dock shows (spots along the T, a coverall's tie, wet prints up to the back step, the rowboat
 * moved with the costume under its tarp); Len locked in his boathouse, talking through the door; Casey's plan in his bag, which he burns
 * himself if nobody finds it first; the portable player, set down to record; and telling Casey what was found until he stops calling it
 * a bit. The rest is the next slices'.
 *
 * <p>One shared scene for everyone; each reader's own record keeps the part they played, what they did, saw, said and were told, for the
 * accounts the last slice writes. Nothing here grants Witness credit. Not dealt until the weekend can be finished; the operator's test
 * door reaches it.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class Pinehook {
    private Pinehook(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.PINEHOOK;
    public static final String TALK="pinehook";
    /** The weekend's evening: arriving and taking parts; the party; the fake attack; the shed; the turn; the night held for the next slice. */
    public static final int ARRIVAL=0,EVENING=1,SCARE=2,SHED=3,TURN=4,HOLD=5,NIGHT=6;
    /** 0.4.367: the crisis, when the plans still running meet; first light, when it is over and each reader's account is written. */
    public static final int CRISIS=7,DAWN=8;
    /** 0.4.367, ticks: the crisis comes this long into the night, or this long after Casey has turned with Len's envelope out of the safe;
     * Nina waits this long at an unguarded cleat before she casts off; her swim to the slip; her attack on a Len who can't get out; her
     * search of the safe; how long she stands off, or hunts the cabin, before she gives up; the wait for first light once it has settled;
     * first light before every account is written; how close a reader stands to keep her off the cleat, or to get hold of her. */
    public static final int CRISIS_AT=3600,CRISIS_SOON=400,CAST_OFF=20,SWIM=60,ATTACK=240,SAFE_TIME=100,STANDOFF_MAX=1200,SETTLE=400,DAWN_HOLD=600;
    public static final double GUARD=3,REACH=4;
    /** 0.4.367, Jude, cut and never dressed, says how cold he is at these points of the night. */
    public static final int[] JUDE_COLD_AT={1200,2400,3600};
    /** 0.4.367, Nina's crisis: going down to the dock; at the slip's cleat; swimming in; inside the boathouse; at the safe; standing off a
     * reader; hunting the cabin for the envelope; gone into the lake; done (held, disarmed, given up). */
    public static final int N_GOING=1,N_CLEAT=2,N_SWIM=3,N_INSIDE=4,N_SAFE=5,N_STANDOFF=6,N_HUNT=7,N_GONE=8,N_DONE=9,N_ROWING=10;
    /** 0.4.368: how long after Casey asks for help with the boat Jude answers him. */
    public static final int JUDE_ANSWERS=40;
    /** 0.4.367, how the weekend ends (the proposal's four outcome families): both exposed; Nina helped to finish it, or left with the
     * evidence; Len protected and his account accepted; the performance made the story. */
    public static final String EXPOSED="exposed",NINA_FINISHED="nina",PROTECTED="protected",PERFORMANCE="performance";
    /** 0.4.365: the night begins this long into the hold; Casey goes for his plan this long into the night; Nina's wet return reaches the
     * back door this long after the splash; a player set down hears this far, and loud things from further. */
    public static final int NIGHT_AT=300,BURN_AT=2400,NINA_IN_DELAY=160,CASEY_FOLLOW=40,HEAR=14,HEAR_LOUD=28;
    /** 0.4.366: each of the junction's three burnt wires takes this long, standing at the box. */
    public static final int MEND_STEP=60,MENDS=3;
    /** 0.4.366: the safe's rusted back gives after this many goes with the hook. */
    public static final int PRY=3;
    /** What happened in the shed: nothing yet; Jude cut and the costume taken; the attack interrupted and seen; Nina never got in. */
    public static final int NONE=0,WOUNDED=1,WITNESSED=2,PREVENTED=3;
    /** Ticks: the wait for the rest after the first part is taken; Len's walk up the lane; the earliest and latest dusk; the burgers; the
     * steps of the scare; Jude changing; Nina's wait before she goes; her lurking; the struggle; the turn's lines; an empty cabin's reset. */
    public static final int GATHER_WAIT=600,LEN_AT=1800,DUSK_EARLY=3600,DUSK_LATE=6000,COOK=600,WINDOW_AT=60,BACK_AT=200,RETREAT_AT=340,CHANGE=600,NINA_AFTER=160,
        LURK_MAX=600,STRUGGLE=100,JUDE_GOES=400,LINE_GAP=60,FIGURE_AT=120,NINA_BACK=500,EMPTY_RESET=200;
    /** The cast's skins, on the stranger phases after Vera's: Casey, Jude in his own clothes, the costume masked, the costume with the
     * mask off, Nina, Len. */
    public static final int CASEY=117,JUDE=118,MASKED=119,COVERALL=120,NINA=121,LEN=122;
    public static boolean cast(int phase){return phase>=CASEY&&phase<=LEN;}
    public static String skin(int phase){return switch(phase){case CASEY->"pinehook_casey";case JUDE->"pinehook_jude";case MASKED->"pinehook_masked";case COVERALL->"pinehook_coverall";case NINA->"pinehook_nina";default->"pinehook_len";};}
    /** Gestures for the cast's poses (LiteraryRenderers): knocking on glass; holding a side, hurt; a hand held low with something in it. */
    public static final int KNOCKING=11,HURT=12,KNIFE=13;
    /** 0.4.367: lying still on the boards; held, hands behind. */
    public static final int DOWN=14,HELD=15;
    static final String ITEM_TAG="Pinehook";

    static final class Walker {final List<Vec3> route=new ArrayList<>();int leg,ticks;double speed=.12;}
    static final class Run {
        final BlockPos base;final long id;long tick;int empty,phase=ARRIVAL;boolean fresh=true;
        UUID casey,jude,nina,len;final Map<UUID,Walker> walkers=new HashMap<>();
        long firstPart=-1;int evening;boolean lenHere,lenWalking,ninaQuiet;int lenAt=-1;
        /** The evening's things: the cooler (on the porch, carried, or in the kitchen); the music; the film; the burgers. */
        String cooler="porch";@Nullable UUID coolerBy;boolean music,secretTold;int film,food;long foodAt=-1;
        /** The scare: its tick, whether the mask came off and by whom, who saw it. */
        int scare=-1,unmaskedAt=-1,judeLeft=-1;boolean unmasked,powerOff;@Nullable UUID unmaskedBy;
        /** The shed: its tick, Jude in it, Nina's progress, the struggle, the outcome. */
        int shed=-1,judeIn=-1,ninaStep,lurk,struggle=-1,outcome=NONE;
        /** The turn: its tick and the figure on the dock. */
        int turn=-1,turnWait;boolean figureCrossed,ninaBack;int hold=-1;
        boolean bandaged;
        /** Whose flashlight is lit, and has its light somewhere (HeldLights). */
        final Set<UUID> torches=new HashSet<>();
        /** 0.4.365, the night: its tick; whether Casey was told to let Jude talk; Len inside his boathouse; the plan taken, burned, in
         * Casey's hands; what Casey has been told and whether he has turned; his walk to burn the plan; the costume and the tie taken; the
         * spare player found; when Nina's wet return reaches the back door; the shed's back window broken. */
        int night=-1;boolean hushed,lenInside,planTaken,planBurned,caseyHasPlan,caseyTurned,costumeTaken,tieTaken,sparePlayer,evidence,shedWindowBroken;
        int caseyKnows,burnStep;long ninaInAt=-1;
        /** 0.4.366: the junction (0 off, 1 the dock, 2 the back, 3 mended and both), how far it is mended, who is working on it and how
         * long they have stood there; whether the costume has been laid out on the table. */
        int junction,repair;final Map<UUID,Integer> repairing=new HashMap<>();boolean timeline;
        /** 0.4.366, the boathouse: braced across its door, its slip open, the safe pried how far, its key and envelope taken, the paddle
         * taken, the boat ready (0 not, 1 with the oars, 2 with the paddle). */
        boolean braced,slipOpen,keyTaken,envelopeTaken,paddleTaken;int safePry,boatReady;
        /** 0.4.367, the crisis and first light: when the crisis began and when Casey turned; Nina's step and its clock, the attack's clock,
         * whether she has been met at the cleat or the cabin; held, disarmed, given up, gone, with the envelope; Len dead or run; whether a
         * reader helped her in; Jude dead, taken across, how cold he has said he is; Casey's walk to the boat, gone in it, his confession;
         * the costume sunk; the envelope burned, given back to Len; when it settled, first light, the family, and whether every account is
         * written; everyone who came this weekend. */
        int crisis=-1,ninaCrisis,ninaClock,attack=-1,settled=-1,dawn=-1,caseyStep,coldSaid;long turnedAt=-1;boolean blockedSaid,huntSaid;
        boolean ninaHeld,ninaDisarmed,ninaGaveUp,ninaGone,ninaHasEnvelope,lenDead,lenFled,helped,judeDead,judeAcross,caseyGone,confessed,costumeSunk,envelopeBurned,envelopeBack,resolved;
        /** 0.4.368: Nina killed, or rowed away; Len faced with his safe; Jude's refusal and when he gives it; Len's account undone at first light. */
        boolean ninaDead,ninaRowed,lenConfronted,judeRefused,exposedAtDawn;int judeRefuseAt=-1;
        String family="";final Set<UUID> roll=new LinkedHashSet<>();
        final List<Event> events=new ArrayList<>();final Map<Long,Rec> recorders=new HashMap<>();Set<UUID> present=new HashSet<>();
        Run(BlockPos b,long id){base=b;this.id=id;}
    }
    /** Something a set-down player could have heard: when, where and what. */
    record Event(long tick,BlockPos at,String key){}
    /** A player set down and recording: whose, and since when. */
    record Rec(UUID owner,long start){}
    private static final Map<Long,Run> RUNS=new HashMap<>();
    public static void clearAll(){RUNS.clear();}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){clearAll();}

    // ------------------------------------------------------------------------------------------------ for tests
    @Nullable static Run run(BlockPos b){return RUNS.get(b.asLong());}
    public static int phase(BlockPos b){var r=run(b);return r==null?-1:r.phase;}
    public static int outcome(BlockPos b){var r=run(b);return r==null?-1:r.outcome;}
    public static boolean flag(BlockPos b,String name){var r=run(b);if(r==null)return false;return switch(name){case "len"->r.lenHere;case "music"->r.music;case "secret"->r.secretTold;case "unmasked"->r.unmasked;
        case "power"->!r.powerOff;case "figure"->r.figureCrossed;case "ninaBack"->r.ninaBack;case "judeIn"->r.judeIn>=0;case "bandaged"->r.bandaged;case "quiet"->r.ninaQuiet;
        case "hushed"->r.hushed;case "turned"->r.caseyTurned;case "burned"->r.planBurned;case "planTaken"->r.planTaken;case "lenInside"->r.lenInside;case "costume"->r.costumeTaken;case "evidence"->r.evidence;case "timeline"->r.timeline;
        case "braced"->r.braced;case "slip"->r.slipOpen;case "envelope"->r.envelopeTaken;
        case "held"->r.ninaHeld;case "disarmed"->r.ninaDisarmed;case "gaveUp"->r.ninaGaveUp;case "ninaGone"->r.ninaGone;case "ninaEnvelope"->r.ninaHasEnvelope;case "lenDead"->r.lenDead;case "lenFled"->r.lenFled;
        case "helped"->r.helped;case "judeDead"->r.judeDead;case "judeAcross"->r.judeAcross;case "caseyGone"->r.caseyGone;case "confessed"->r.confessed;case "sunk"->r.costumeSunk;
        case "envelopeBurned"->r.envelopeBurned;case "envelopeBack"->r.envelopeBack;case "open"->open(r);case "resolved"->r.resolved;
        case "ninaDead"->r.ninaDead;case "ninaRowed"->r.ninaRowed;case "lenConfronted"->r.lenConfronted;case "judeRefused"->r.judeRefused;case "exposedAtDawn"->r.exposedAtDawn;default->false;};}
    public static String family(BlockPos b){var r=run(b);return r==null?"":r.family;}
    public static int ninaCrisis(BlockPos b){var r=run(b);return r==null?-1:r.ninaCrisis;}
    /** For tests: a reader on this weekend's roll who is not online. */
    public static void roll(BlockPos b,UUID id){var r=run(b);if(r!=null)r.roll.add(id);}
    public static int boatReady(BlockPos b){var r=run(b);return r==null?-1:r.boatReady;}
    public static int junction(BlockPos b){var r=run(b);return r==null?-1:r.junction;}
    public static int mends(BlockPos b){var r=run(b);return r==null?-1:r.repair;}
    public static int caseyKnows(BlockPos b){var r=run(b);return r==null?-1:r.caseyKnows;}
    public static int burnStep(BlockPos b){var r=run(b);return r==null?-1:r.burnStep;}
    public static String cooler(BlockPos b){var r=run(b);return r==null?"":r.cooler;}
    public static int film(BlockPos b){var r=run(b);return r==null?-1:r.film;}
    public static int ninaStep(BlockPos b){var r=run(b);return r==null?-1:r.ninaStep;}
    @Nullable public static Entity actor(ServerLevel l,BlockPos b,String who){var r=run(b);if(r==null)return null;return actor(l,switch(who){case "casey"->r.casey;case "jude"->r.jude;case "nina"->r.nina;default->r.len;});}
    /** For tests: the clock moved on by this many ticks in whatever is counting now. */
    public static void skip(BlockPos b,int ticks){var r=run(b);if(r==null)return;switch(r.phase){
        case ARRIVAL->{if(r.firstPart>=0)r.firstPart-=ticks;}
        case EVENING->{r.evening+=ticks;if(r.foodAt>=0)r.foodAt-=ticks;}
        case SCARE->r.scare+=ticks;
        case SHED->{r.shed+=ticks;if(r.judeIn>=0)r.judeIn+=ticks;if(r.struggle>=0)r.struggle+=ticks;r.lurk+=ticks;}
        case TURN->r.turn+=ticks;
        case HOLD->r.hold+=ticks;
        case NIGHT->r.night+=ticks;
        case CRISIS->{r.crisis+=ticks;r.ninaClock+=ticks;if(r.attack>=0)r.attack+=ticks;if(r.settled>=0)r.settled+=ticks;}
        case DAWN->r.dawn+=ticks;
        default->{}
    }}
    public static void resetNow(ServerLevel l,BlockPos b){var r=run(b);if(r!=null){reset(l,r);RUNS.remove(b.asLong());}}

    // ------------------------------------------------------------------------------------------------ records and speech
    static CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);}
    static void save(ServerPlayer p,CompoundTag own){LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),PLACE,own);}
    static Vec3 world(BlockPos b,Vec3 r){return new Vec3(b.getX()+r.x,b.getY()+r.y,b.getZ()+r.z);}
    static Vec3 rel(Vec3 at,BlockPos b){return at.subtract(b.getX(),b.getY(),b.getZ());}
    static void cue(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}
    static void sound(ServerLevel l,BlockPos at,SoundEvent e,float volume,float pitch){l.playSound(null,at,e,SoundSource.BLOCKS,volume,pitch);}
    static String name(ServerPlayer p){return p.getGameProfile().getName();}
    static void mark(ServerPlayer p,String key){var own=own(p);if(own.getBoolean(key))return;own.putBoolean(key,true);save(p,own);}
    static void note(ServerPlayer p,String key,String value){var own=own(p);own.putString(key,value);save(p,own);}
    /** One of the cast says something, for every reader in earshot. 0.4.675 (owner: "doubled dialogue"): the caption, with the name, and no copy of it in the action bar. */
    static void speak(ServerLevel l,Run r,@Nullable UUID who,String speaker,String line,double reach){
        var a=actor(l,who);if(a==null)return;a.say(speaker,line);a.speaks(line);
    }
    static void speak(ServerLevel l,Run r,@Nullable UUID who,String speaker,String line){speak(l,r,who,speaker,line,16);}

    // ------------------------------------------------------------------------------------------------ who is where
    static List<ServerPlayer> readers(ServerLevel l,BlockPos b){
        var out=new ArrayList<ServerPlayer>();
        for(var p:l.players())if(LiteraryVignettes.participant(p)&&LiteraryVignettes.current(p)==PLACE&&b.equals(LiteraryVignettes.base(p,PLACE)))out.add(p);
        return out;
    }
    static List<ServerPlayer> living(ServerLevel l,BlockPos b){var out=new ArrayList<ServerPlayer>();for(var p:readers(l,b))if(!p.isSpectator()&&p.isAlive())out.add(p);return out;}
    @Nullable static LiteraryActor actor(ServerLevel l,@Nullable UUID id){if(id==null)return null;var e=l.getEntity(id);return e instanceof LiteraryActor a&&a.isAlive()?a:null;}
    @Nullable static Run runOf(ServerPlayer p){if(LiteraryVignettes.current(p)!=PLACE)return null;var b=LiteraryVignettes.base(p,PLACE);return b==null?null:run(b);}
    /** Whether a reader could see a point: in reach, before their eyes, and nothing solid in the way. */
    static boolean sees(ServerPlayer p,Vec3 point,double reach,double cone){
        var eye=p.getEyePosition();var to=point.subtract(eye);double d=to.length();if(d>reach)return false;if(d<.8)return true;
        if(p.getLookAngle().dot(to.scale(1/d))<cone)return false;
        var l=p.level();int steps=(int)(d/.2);
        for(int i=1;i<steps;i++){var at=eye.add(to.scale(i/(double)steps));var st=l.getBlockState(BlockPos.containing(at));
            if(st.isAir()||st.is(PinehookRegistry.FITTING.get())||!st.canOcclude())continue;return false;}
        return true;
    }

    // ------------------------------------------------------------------------------------------------ the weekend's things
    static ItemStack item(Item kind,String what,String name){
        var s=new ItemStack(kind);var tag=new CompoundTag();tag.putString(ITEM_TAG,what);s.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
        s.set(DataComponents.CUSTOM_NAME,Component.literal(name).withStyle(ChatFormatting.RESET));return s;
    }
    static String what(ItemStack s){var c=s.get(DataComponents.CUSTOM_DATA);return c==null?"":c.copyTag().getString(ITEM_TAG);}
    static boolean carries(ServerPlayer p,String what){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(what(inv.getItem(i)).equals(what))return true;return false;}
    static void take(ServerPlayer p,String what){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(what(inv.getItem(i)).equals(what)){inv.setItem(i,ItemStack.EMPTY);return;}}
    static void give(ServerPlayer p,ItemStack s){if(!p.getInventory().add(s))p.drop(s,false);}
    static ItemStack thing(String what){return switch(what){
        case "cooler"->item(PinehookRegistry.COOLER.get(),"cooler","Cooler");
        case "camera"->item(PinehookRegistry.CAMERA.get(),"camera","Camera");
        case "torch"->item(PinehookRegistry.TORCH.get(),"torch","Torch");
        case "mixtape"->item(PinehookRegistry.MIXTAPE.get(),"mixtape","Mixtape");
        case "player"->item(PinehookRegistry.PLAYER.get(),"player","Portable player");
        case "tape"->item(PinehookRegistry.TAPE.get(),"tape","Rented film");
        case "firstaid"->item(PinehookRegistry.FIRSTAID.get(),"firstaid","First-aid bag");
        case "kit"->item(PinehookRegistry.FIRSTAID.get(),"firstaid","First-aid kit");
        case "tie"->item(PinehookRegistry.TIE.get(),"tie","Coverall tie");
        case "costume"->item(PinehookRegistry.COSTUME.get(),"costume","Mask and coverall");
        case "plan"->item(PinehookRegistry.PLAN.get(),"plan","Casey's plan");
        case "oars"->item(PinehookRegistry.OARS.get(),"oars","Oars");
        case "hook"->item(PinehookRegistry.HOOK.get(),"hook","Boat hook");
        case "paddle"->item(PinehookRegistry.PADDLE.get(),"paddle","Paddle");
        case "key"->item(PinehookRegistry.KEY.get(),"key","Small key");
        case "envelope"->item(PinehookRegistry.ENVELOPE.get(),"envelope","Len's envelope");
        default->item(PinehookRegistry.ELASTIC.get(),"elastic","Elastic strap");
    };}
    /** Every weekend thing a reader carries out of the cabin's world stays here: taken when they leave the scene. */
    static final List<String> THINGS=List.of("cooler","camera","torch","mixtape","player","tape","firstaid","elastic","tie","costume","plan","oars","hook","paddle","key","envelope");

    // ------------------------------------------------------------------------------------------------ arriving
    static final List<String> RUN_KEYS=List.of("Part","Greeted","Partway","Rejoined","CarriedCooler","SetCooler","KeptSecret","Objected","AskedJudeWho","PlayedMusic","Music","ChoseFilm","Film",
        "WalkedDock","SawBoathouse","StartedFood","ServedFood","SawNinaQuiet","AskedNina","SatWithNina","AskedNinaBefore","AskedJude","MockedJude","AskedOwner","TookLenSeriously","DismissedLen",
        "PredictedPower","CalledIt","FoundElastic","SawPropBlade","SawMask","SawRubber","PhotographedMask","Photographed","Unmasked","SawUnmasking","AskedToldUs","AskedPower","PraisedBit",
        "WithJude","SawNinaLurking","SawNinaEnter","HeardCrash","InterruptedNina","WitnessedAttack","SawNinaFlee","HeardTurn","SawFigure","PhotographedFigure","HeardNinaBack","HeardJudeHurt",
        "HelpedJude","Outcome","SawJudeHurt","InScare","SawBreaker","SawJudeChange","HeardJudeLeave",
        "HeardLenGo","CaseyHushed","HeardJudeAccount","StrapMismatch","HeardCaseyToldNina","HeardJudeSawNina","AskedCaseyWho","AskedCaseyPlan","KnowsPlanWhere","GavePlanBack",
        "SawWetPrints","SawBeachPrints","SawShedPrints","SawPrints","SawDockBlood","SawShedBlood","FoundTie","SawBoatMoved","FoundCostume","TookCostume","SawBrokenWindow",
        "TookPlan","ReadPlan","BurnedPlan","SawCaseyBurn","TurnedCasey","HeardCaseyTurn","ToldPRINTS","ToldBLOOD","ToldPLAN","ToldSTRAP","ToldCOSTUME","ToldTAPE",
        "KnockedLen","LenSlipped","SawSafe","AskedLenWho","WatchLen","NinaDenied","ConfrontedNina","AskedNinaBoathouse","SetPlayer","RecordedTape","HeardTape","TapeNina",
        "PhotoBlood","PhotoPrints","PhotoTie","PhotoBoat","CaseyAskedPlan","AskedLenSafe","ThrewDock","ThrewRear","MendedJunction","FinishedJunction","Timeline","ToldTIMELINE",
        "BracedDoor","AnsweredBrace","BracedForLen","BracedAgainstLen","OpenedSlip","HeardLenSlip","TookOars","TookHook","TookPaddle","SawSafeBack","PriedSafe","KnowsSafeKey",
        "TookKey","OpenedSafe","TookEnvelope","ReadEnvelope","ReadiedBoat","ToldENVELOPE","WentInBySlip","AskedLenHelp",
        "SawNinaGo","GuardedCleat","FacedNina","HelpedNina","AskedNinaWhy","HeldNina","CutByNina","DisarmedNina","ToldNinaBurned","ToldNinaOpen","GaveNinaEnvelope","SawNinaBurn","SawNinaLeave",
        "BurnedEnvelope","HeardLenAttacked","InterruptedAttack","LetLenOut","SawLenRun","HeardLenGoQuiet","HeardConfession","SawCaseySink","SawCaseyGo","HeardJudeCold","StayedWithJude","HeardJudeName",
        "SentJudeAcross","SawJudeGo","SawJudeDead","GaveLenEnvelope","RefusedLen","ChallengedStory","ToldTheStory","ChallengedLen","Admitted","HeardDawn",
        "AllLenDead","AllLenFled","AllJudeDead","AllJudeAcross","AllNinaHeld","AllNinaDisarmed","AllNinaGaveUp","AllNinaGone","AllNinaEnvelope","AllOpen","AllEnvelopeBurned","AllEnvelopeBack",
        "AllCaseyGone","AllConfessed","AllSunk","AllHelped","AllTurned",
        "HeardJudeRefuse","LenStoppedSafe","ConfrontedLen","KilledNina","SawNinaDie","SentNinaAway","SawNinaRow","AdmittedTheory","ExposedLen","HeardLenExposed",
        "AllNinaDead","AllNinaRowed","AllExposedAtDawn","AllJudeRefused","Family","OwedFamily");
    public static void arrive(ServerPlayer p,BlockPos b,CompoundTag own){
        if(b==null)return;var l=p.serverLevel();var r=RUNS.computeIfAbsent(b.asLong(),k->new Run(b,l.getGameTime()));
        // Before they are one of this weekend: who quit in the boathouse on another is known by that.
        outOfTheBoathouse(l,r,List.of(p));
        // 0.4.854: and what they still hold of another is gone with it. A server that stops takes nothing back from anybody, and last weekend's key opened this weekend's safe.
        if(own.getLong("PinehookRun")!=r.id){for(var key:RUN_KEYS)own.remove(key);own.putLong("PinehookRun",r.id);StoryThings.take(p,s->THINGS.contains(what(s)));}
        if(r.phase<DAWN&&!own.getBoolean("Completed"))r.roll.add(p.getUUID());
        else if(own.contains("Part"))own.putBoolean("Rejoined",true);
        if(r.phase>=EVENING&&!own.getBoolean("Greeted"))own.putBoolean("Partway",true);
        if(LiteraryVignettes.atTheWayIn(p))cue(p,"A woodshed at the end of a gravel drive. Past it, through the pines, a cabin with its porch lit, and a lake going dark behind it.");
    }
    /** 0.4.367: dealt once the weekend can be finished, to a reader who hasn't finished it. 0.4.598: to a reader on their own as to
     * readers standing together (it was dealt only to two or more); one reader can do all of it. The proposal's party is two to six. */
    public static final int MIN_PARTY=1,MAX_PARTY=6;
    /** 0.4.551: the weekend's roll, whose places it keeps while they step out (SceneInstances.held). */
    public static Set<UUID> places(BlockPos b){var r=run(b);return r==null?Set.of():Set.copyOf(r.roll);}
    public static boolean dealable(LabyrinthData d,UUID p){
        if(LiteraryVignettes.personal(d,p,PLACE).getBoolean("Completed"))return false;
        return true;
    }

    // ------------------------------------------------------------------------------------------------ the clock
    /** 0.4.811 (the owner: "Make sure scene is actually set to night when casey's plan goes into action"): the hour over the lake, which
     *  used to stay at dusk all weekend. Late afternoon as they arrive, dusk through the evening, full dark from the moment the lights go
     *  out for Casey's scare through the night and its crisis, and first light at dawn. */
    public static long hour(int phase){return switch(phase){case ARRIVAL->11000;case EVENING->12600;case DAWN->23300;default->18000;};}
    private static final Map<UUID,Long> HOURS=new HashMap<>();
    static void hours(Run r,List<ServerPlayer> here){long hour=hour(r.phase);
        for(var p:here){var sent=HOURS.get(p.getUUID());if(sent==null||sent!=hour||r.tick%100==0){HOURS.put(p.getUUID(),hour);io.github.knaitoe.theoldesthouse.network.HousePackets.send(p,new io.github.knaitoe.theoldesthouse.network.PinehookTimePayload(hour));}}}
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(RUNS.isEmpty())return;var server=e.getServer();var l=server.getLevel(NovelRooms.dimension(PLACE));if(l==null)return;
        for(var r:List.copyOf(RUNS.values())){
            r.tick++;var here=readers(l,r.base);
            if(here.isEmpty()){if(++r.empty>=EMPTY_RESET&&Chunks.here(l,r.base.offset(PinehookSite.STOVE))){reset(l,r);RUNS.remove(r.base.asLong());}continue;}
            r.empty=0;
            var anchor=r.base.offset(PinehookSite.STOVE);
            if(!Chunks.here(l,anchor)||!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(anchor)))continue;
            boolean fresh=r.fresh;
            if(fresh){r.fresh=false;reset(l,r);leftBehind(l,r);}
            ensureCast(l,r);
            if(fresh||r.tick%20==0)Leftovers.people(l,AABB.of(bounds(r.base)),a->a.role()==LiteraryActor.STRANGER&&cast(a.phase()),r.casey,r.jude,r.nina,r.len);
            if(r.tick%10==0)leavers(l,r,here);
            if(r.ninaInAt>=0&&r.tick>=r.ninaInAt){r.ninaInAt=-1;log(r,PinehookSite.BACK_DOOR,"nina_in");}
            for(var id:Arrays.asList(r.casey,r.jude,r.nina,r.len))walk(l,r,id);
            hours(r,here);
            outOfTheBoathouse(l,r,here);
            switch(r.phase){
                case ARRIVAL->arrival(l,r,here);
                case EVENING->evening(l,r,here);
                case SCARE->scare(l,r,here);
                case SHED->shed(l,r,here);
                case TURN->turn(l,r,here);
                case HOLD->hold(l,r,here);
                case NIGHT->night(l,r,here);
                case CRISIS->crisis(l,r,here);
                case DAWN->dawn(l,r,here);
                default->{}
            }
            greet(l,r,here);
            carry(l,r,here);
            torches(l,r,here);
            dock(l,r,here);
            idle(l,r,here);
        }
    }

    // ------------------------------------------------------------------------------------------------ the cast
    static void ensureCast(ServerLevel l,Run r){
        if(actor(l,r.casey)==null)r.casey=spawn(l,r,CASEY,PinehookSite.CASEY_PORCH,180);
        if(actor(l,r.jude)==null)r.jude=spawn(l,r,JUDE,PinehookSite.JUDE_PORCH,180);
        if(actor(l,r.nina)==null)r.nina=spawn(l,r,NINA,PinehookSite.NINA_LIVING,90);
        if(actor(l,r.len)==null&&r.lenHere)r.len=spawn(l,r,LEN,r.lenInside?PinehookSite.BOAT_INSIDE:PinehookSite.LEN_PORCH,180);
    }
    @Nullable static UUID spawn(ServerLevel l,Run r,int phase,Vec3 at,float yaw){
        var a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;
        a.bind(PLACE,null);a.appearance(LiteraryActor.STRANGER,phase);place(a,r.base,at,yaw);
        return l.addFreshEntity(a)?a.getUUID():null;
    }
    static void place(LiteraryActor a,BlockPos b,Vec3 rel,float yaw){a.moveTo(b.getX()+rel.x,b.getY()+rel.y,b.getZ()+rel.z,yaw,0);a.setYHeadRot(yaw);a.setYBodyRot(yaw);a.setDeltaMovement(Vec3.ZERO);}
    static void skinOf(ServerLevel l,@Nullable UUID id,int phase){var a=actor(l,id);if(a!=null&&a.phase()!=phase)a.appearance(LiteraryActor.STRANGER,phase);}
    static void gesture(ServerLevel l,@Nullable UUID id,int g){var a=actor(l,id);if(a!=null&&a.gesture()!=g)a.gesture(g);}
    static void hide(ServerLevel l,@Nullable UUID id,boolean hidden){var a=actor(l,id);if(a!=null)a.setInvisible(hidden);}
    static void moveTo(ServerLevel l,Run r,@Nullable UUID id,Vec3 at,float yaw){var a=actor(l,id);if(a!=null){place(a,r.base,at,yaw);var w=r.walkers.get(id);if(w!=null)w.route.clear();}}
    /** Sends one of the cast along points (relative to the base). */
    static void route(Run r,@Nullable UUID id,double speed,Vec3... points){if(id==null)return;var w=new Walker();w.route.addAll(List.of(points));w.speed=speed;r.walkers.put(id,w);}
    static boolean walking(Run r,@Nullable UUID id){var w=r.walkers.get(id);return w!=null&&w.leg<w.route.size();}
    static void walk(ServerLevel l,Run r,@Nullable UUID id){
        var a=actor(l,id);if(a==null)return;var w=r.walkers.get(id);
        if(w==null||w.leg>=w.route.size()){if(!a.isInvisible()&&a.gesture()!=KNOCKING&&a.gesture()!=DOWN){var near=nearest(l,r,a.position(),10);if(near!=null)SceneFootpaths.face(a,near.getEyePosition(),20);}return;}
        var target=world(r.base,w.route.get(w.leg));
        openDoors(l,r,a.position(),id);
        if(SceneFootpaths.walk(a,target,w.speed)||a.position().distanceToSqr(target)<.09||++w.ticks>200){if(w.ticks>200)a.moveTo(target.x,target.y,target.z,a.getYRot(),0);w.leg++;w.ticks=0;}
    }
    /** A door one of the cast walks up to opens for them; doors they have passed shut again behind them. */
    static void openDoors(ServerLevel l,Run r,Vec3 at,@Nullable UUID who){
        for(var d:List.of(PinehookSite.FRONT_DOOR,PinehookSite.BACK_DOOR,PinehookSite.SHED_DOOR,PinehookSite.BATH_DOOR,PinehookSite.BED_DOOR)){
            var pos=r.base.offset(d);if(Vec3.atBottomCenterOf(pos).distanceToSqr(at)>2.6)continue;
            var st=l.getBlockState(pos);if(st.getBlock() instanceof DoorBlock door&&!st.getValue(DoorBlock.OPEN)){
                door.setOpen(null,l,st,pos,true);
                if(d.equals(PinehookSite.BACK_DOOR))log(r,d,who!=null&&who.equals(r.nina)?"back_door_nina":"back_door");
            }
        }
    }
    /** Something a set-down player could hear. */
    static void log(Run r,BlockPos rel,String key){r.events.add(new Event(r.tick,rel,key));if(r.events.size()>200)r.events.remove(0);}
    @Nullable static ServerPlayer nearest(ServerLevel l,Run r,Vec3 from,double reach){ServerPlayer best=null;double d=reach*reach;for(var p:living(l,r.base)){double q=p.position().distanceToSqr(from);if(q<d){d=q;best=p;}}return best;}

    // ------------------------------------------------------------------------------------------------ setting the cabin back
    /** Everything of the place, from the road's edge to the far shore. */
    static BoundingBox bounds(BlockPos b){return new BoundingBox(b.getX()+PinehookSite.WEST,b.getY()+PinehookSite.LOW,b.getZ()+PinehookSite.NORTH,b.getX()+PinehookSite.EAST,b.getY()+PinehookSite.HIGH,b.getZ()+1);}
    /** 0.4.830: what a weekend that a stopped server cut off left lying: a player set down to record, and, in a world from before, the flashlights' light. The plan lays neither. */
    static void leftBehind(ServerLevel l,Run r){Leftovers.blocks(l,bounds(r.base),st->PinehookBlock.is(st,Kind.RECORDER)||st.is(Blocks.LIGHT),at->false);}
    static void reset(ServerLevel l,Run r){
        for(var id:new UUID[]{r.casey,r.jude,r.nina,r.len}){var a=actor(l,id);if(a!=null)a.discard();}
        r.casey=r.jude=r.nina=r.len=null;r.walkers.clear();
        var b=r.base;
        PinehookSite.lights(l,b,true);
        set(l,b,PinehookSite.STEREO,PinehookBlock.of(Kind.STEREO,Direction.SOUTH,0));set(l,b,PinehookSite.TV,PinehookBlock.of(Kind.TV,Direction.WEST,0));
        set(l,b,PinehookSite.BREAKER,PinehookBlock.of(Kind.BREAKER,Direction.SOUTH,0));set(l,b,PinehookSite.STOVE,PinehookBlock.of(Kind.STOVE,Direction.WEST,0));
        set(l,b,PinehookSite.DUFFEL,PinehookBlock.of(Kind.DUFFEL,Direction.EAST,0));set(l,b,PinehookSite.BAG,PinehookBlock.of(Kind.BAG,Direction.SOUTH,0));
        set(l,b,PinehookSite.KIT,PinehookBlock.of(Kind.KIT,Direction.WEST,0));
        set(l,b,PinehookSite.COOLER_START,PinehookBlock.of(Kind.COOLER,Direction.SOUTH,0));set(l,b,PinehookSite.COOLER_SPOT,Blocks.AIR.defaultBlockState());
        for(var d:List.of(PinehookSite.FRONT_DOOR,PinehookSite.BACK_DOOR,PinehookSite.SHED_DOOR,PinehookSite.BATH_DOOR,PinehookSite.BED_DOOR,PinehookSite.BOATHOUSE_DOOR)){var pos=b.offset(d);var st=l.getBlockState(pos);if(st.getBlock() instanceof DoorBlock door&&st.getValue(DoorBlock.OPEN))door.setOpen(null,l,st,pos,false);}
        for(var id:r.torches)HeldLights.out(l.getServer(),beam(id));
        r.torches.clear();
        stopMusic(l,r);
        // The night's evidence and the boat, the bag, the safe, the shed's window and any player left recording.
        var decals=new ArrayList<BlockPos>();decals.addAll(PinehookSite.DOCK_BLOOD);decals.addAll(PinehookSite.WET_PRINTS);decals.addAll(PinehookSite.BEACH_PRINTS);decals.addAll(PinehookSite.SHED_PRINTS);
        decals.add(PinehookSite.DOCK_TIE);decals.add(PinehookSite.SHED_BLOOD);decals.add(PinehookSite.LEN_BLOOD);
        for(var rel:decals){var st=at(l,r,rel);if(PinehookBlock.is(st,Kind.PRINTS)||PinehookBlock.is(st,Kind.BLOOD)||PinehookBlock.is(st,Kind.TIE))set(l,b,rel,Blocks.AIR.defaultBlockState());}
        PinehookSite.moorBoat(l,b,true,0);
        set(l,b,PinehookSite.SUITCASE,PinehookBlock.of(Kind.SUITCASE,Direction.EAST,0));set(l,b,PinehookSite.SAFE,PinehookBlock.of(Kind.SAFE,Direction.WEST,0));
        set(l,b,PinehookSite.SHED_BACK,Blocks.GLASS_PANE.defaultBlockState());
        for(var key:r.recorders.keySet()){var rel=BlockPos.of(key);if(PinehookBlock.is(at(l,r,rel),Kind.RECORDER))set(l,b,rel,Blocks.AIR.defaultBlockState());}
        r.recorders.clear();r.events.clear();
        r.night=-1;r.hushed=r.lenInside=r.planTaken=r.planBurned=r.caseyHasPlan=r.caseyTurned=r.costumeTaken=r.tieTaken=r.sparePlayer=r.evidence=r.shedWindowBroken=false;
        r.caseyKnows=r.burnStep=0;r.ninaInAt=-1;
        r.junction=r.repair=0;r.repairing.clear();r.timeline=false;
        r.braced=r.slipOpen=r.keyTaken=r.envelopeTaken=r.paddleTaken=false;r.safePry=r.boatReady=0;
        r.crisis=r.attack=r.settled=r.dawn=-1;r.ninaCrisis=r.ninaClock=r.caseyStep=r.coldSaid=0;r.turnedAt=-1;r.blockedSaid=r.huntSaid=false;
        r.ninaHeld=r.ninaDisarmed=r.ninaGaveUp=r.ninaGone=r.ninaHasEnvelope=r.lenDead=r.lenFled=r.helped=r.judeDead=r.judeAcross=r.caseyGone=r.confessed=r.costumeSunk=r.envelopeBurned=r.envelopeBack=r.resolved=false;r.family="";
        r.ninaDead=r.ninaRowed=r.lenConfronted=r.judeRefused=r.exposedAtDawn=false;r.judeRefuseAt=-1;
        set(l,b,PinehookSite.BRACE_ACROSS,Blocks.AIR.defaultBlockState());set(l,b,PinehookSite.BRACE_LEANING,PinehookBlock.of(Kind.BRACE,Direction.NORTH,0));
        PinehookSite.slip(l,b,false);set(l,b,PinehookSite.RELEASE,PinehookBlock.of(Kind.RELEASE,Direction.WEST,0));
        set(l,b,PinehookSite.RACK,PinehookBlock.of(Kind.RACK,Direction.EAST,0));set(l,b,PinehookSite.PADDLE,PinehookBlock.of(Kind.PADDLE,Direction.WEST,0));
        var before=l.getBlockState(b.offset(PinehookSite.PADDLE_BEFORE));if(before.getBlock() instanceof PinehookBlock&&before.getValue(PinehookBlock.KIND)==Kind.PADDLE)set(l,b,PinehookSite.PADDLE_BEFORE,Blocks.AIR.defaultBlockState());
        set(l,b,PinehookSite.JUNCTION,PinehookBlock.of(Kind.JUNCTION,Direction.EAST,0));PinehookSite.floods(l,b,true,true);
        r.phase=ARRIVAL;r.firstPart=-1;r.evening=0;r.lenHere=r.lenWalking=r.ninaQuiet=false;r.cooler="porch";r.coolerBy=null;r.music=r.secretTold=false;r.film=0;r.food=0;r.foodAt=-1;
        r.scare=r.unmaskedAt=r.judeLeft=-1;r.turnWait=0;r.unmasked=r.powerOff=false;r.unmaskedBy=null;r.shed=r.judeIn=r.struggle=r.turn=r.hold=-1;r.ninaStep=r.lurk=0;r.outcome=NONE;r.figureCrossed=r.ninaBack=r.bandaged=false;
    }
    static void set(ServerLevel l,BlockPos b,BlockPos rel,BlockState s){l.setBlock(b.offset(rel),s,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);}
    static BlockState at(ServerLevel l,Run r,BlockPos rel){return l.getBlockState(r.base.offset(rel));}
    static void stage(ServerLevel l,Run r,BlockPos rel,int stage){var st=at(l,r,rel);if(st.is(PinehookRegistry.FITTING.get())&&st.getValue(PinehookBlock.STAGE)!=stage)set(l,r.base,rel,st.setValue(PinehookBlock.STAGE,stage));}

    // ------------------------------------------------------------------------------------------------ arrival: Casey and the parts
    /** Casey greets each reader who comes up to the porch, once; the parts are offered in the panel. */
    static void greet(ServerLevel l,Run r,List<ServerPlayer> here){
        var casey=actor(l,r.casey);if(casey==null||r.phase>=SCARE)return;
        for(var p:here){
            if(p.isSpectator()||own(p).getBoolean("Greeted")||Talk.waiting(p))continue;
            if(p.position().distanceToSqr(casey.position())>6*6)continue;
            var own=own(p);own.putBoolean("Greeted",true);save(p,own);
            offerParts(p,r.phase>=EVENING?PinehookTexts.GREET_LATE:PinehookTexts.GREET);
        }
    }
    /** In a single exchange Casey can interrupt Jude. Objects, letters and tape playback never use this binding. */
    private static void conversation(ServerPlayer p,String who){
        Talk.begin(p,TALK,who);
        var r=runOf(p);if(r==null)return;
        Talk.cast(p,"Casey",r.casey);Talk.cast(p,"Jude",r.jude);
        Talk.cast(p,"Nina",r.nina);Talk.cast(p,"Len",r.len);
    }
    static void offerParts(ServerPlayer p,String opening){
        conversation(p,"Casey");Talk.line(p,"Casey",opening);
        var replies=new ArrayList<Talk.Reply>();
        for(var part:Part.values())replies.add(Talk.reply(part.reply,q->takePart(q,part)));
        replies.add(Talk.reply(PinehookTexts.NO_PART,q->{note(q,"Part","NONE");Talk.line(q,"Casey",PinehookTexts.NO_PART_ANSWER);Talk.end(q);started(q);}));
        Talk.ask(p,replies);
    }
    static void takePart(ServerPlayer p,Part part){
        note(p,"Part",part.name());Talk.line(p,"Casey",part.hand);Talk.end(p);
        switch(part){
            case SKEPTIC->{give(p,thing("camera"));give(p,thing("torch"));}
            case CHARMER->give(p,thing("mixtape"));
            case WILDCARD->give(p,thing("player"));
            case FAN->give(p,thing("tape"));
            case RESPONSIBLE->give(p,thing("firstaid"));
            default->{}
        }
        started(p);
    }
    static void started(ServerPlayer p){var r=runOf(p);if(r!=null&&r.firstPart<0)r.firstPart=r.tick;}
    /**
     * 0.4.852: the slip gate opens from outside and the iron door to nobody's hand. Whoever quit in the boathouse and is back in the game on another weekend is out in front of it.
     * 0.4.854: and that however far a friend's weekend has come by then. Whoever is in there with the weekend that is running stays, even when they drop out for a moment.
     */
    static void outOfTheBoathouse(ServerLevel l,Run r,List<ServerPlayer> here){
        if(r.slipOpen)return;
        for(var p:here){
            var q=p.position().subtract(Vec3.atLowerCornerOf(r.base));
            if(p.isSpectator()||q.y>=3||!PinehookSite.inBoathouse(q)&&!PinehookSite.inBoathouseDoorway(q)||r.phase!=ARRIVAL&&(!ComingBack.justNow(p)||own(p).getLong("PinehookRun")==r.id))continue;
            var door=at(l,r,PinehookSite.BOATHOUSE_DOOR);if(door.getBlock() instanceof DoorBlock&&door.getValue(DoorBlock.OPEN))continue;
            ComingBack.set(p,l,Vec3.atLowerCornerOf(r.base).add(PinehookSite.BOAT_FRONT),p.getYRot(),p.getXRot());
        }
    }
    static void arrival(ServerLevel l,Run r,List<ServerPlayer> here){
        if(r.firstPart<0)return;
        boolean all=true;for(var p:here)if(!p.isSpectator()&&!own(p).contains("Part"))all=false;
        if(all||r.tick-r.firstPart>=GATHER_WAIT){r.phase=EVENING;r.evening=0;}
    }

    // ------------------------------------------------------------------------------------------------ the evening
    static void evening(ServerLevel l,Run r,List<ServerPlayer> here){
        r.evening++;
        if(r.evening>=LEN_AT&&!r.lenHere){r.lenHere=true;r.lenWalking=true;r.len=spawn(l,r,LEN,PinehookSite.LEN_GATE,90);route(r,r.len,.11,PinehookSite.LEN_WALK);}
        if(r.lenWalking&&r.len!=null&&!walking(r,r.len)){r.lenWalking=false;lenArrives(l,r);}
        if(r.foodAt>=0&&r.tick>=r.foodAt){r.foodAt=-1;r.food=2;stage(l,r,PinehookSite.STOVE,2);sound(l,r.base.offset(PinehookSite.STOVE),SoundEvents.CAMPFIRE_CRACKLE,.6F,1.2F);}
        if(r.food==1&&r.tick%10==0){var s=r.base.offset(PinehookSite.STOVE);l.sendParticles(ParticleTypes.SMOKE,s.getX()+.5,s.getY()+1.05,s.getZ()+.5,1,.15,.02,.15,.005);}
        // Dusk: once the cabin has settled in (the cooler in, something playing, the film chosen) or when the evening runs out.
        boolean settled="kitchen".equals(r.cooler)&&r.music&&r.film>0&&r.lenHere;
        // Before dusk Jude slips away to put the costume on; the scare begins once he's had time.
        if(r.judeLeft<0&&(r.evening>=DUSK_LATE-JUDE_GOES||settled&&r.evening>=DUSK_EARLY-JUDE_GOES)){
            r.judeLeft=r.evening;speak(l,r,r.jude,"Jude",PinehookTexts.JUDE_LAKE,14);route(r,r.jude,.12,PinehookSite.FRONT_TO_SHED);
            var jude=actor(l,r.jude);for(var p:living(l,r.base))if(jude!=null&&p.distanceTo(jude)<14)mark(p,"HeardJudeLeave");}
        if(r.judeLeft>=0&&r.evening-r.judeLeft>=JUDE_GOES)beginScare(l,r,here);
    }
    static void lenArrives(ServerLevel l,Run r){
        speak(l,r,r.len,"Len",PinehookTexts.LEN_ARRIVE);
        r.ninaQuiet=true;
        var nina=actor(l,r.nina);if(nina==null)return;
        for(var p:living(l,r.base))if(sees(p,nina.getEyePosition(),14,.4)){mark(p,"SawNinaQuiet");cue(p,"Nina stops talking halfway through a sentence. She doesn't look at the man on the porch.");}
    }
    static void beginScare(ServerLevel l,Run r,List<ServerPlayer> here){
        r.phase=SCARE;r.scare=0;r.powerOff=true;
        stage(l,r,PinehookSite.BREAKER,1);PinehookSite.lights(l,r.base,false);PinehookSite.floods(l,r.base,false,false);stopMusic(l,r);
        sound(l,r.base.offset(PinehookSite.BREAKER),PinehookRegistry.BREAKER.get(),1F,1F);log(r,PinehookSite.BREAKER,"power_off");
        speak(l,r,r.casey,"Casey",PinehookTexts.BREAKER,24);
        for(var p:here){mark(p,"InScare");if(own(p).getBoolean("PredictedPower")){mark(p,"CalledIt");cue(p,"The lights go out, the way you said they would.");}}
        // Casey goes to the box by the back door; Nina to the bathroom; Jude is already outside in the costume.
        route(r,r.casey,.13,PinehookSite.TO_BOX);
        route(r,r.nina,.1,PinehookSite.TO_BATHROOM);
        // Whoever followed Jude out to the shed watched him put it on.
        for(var p:living(l,r.base))if(PinehookSite.inShed(rel(p.position(),r.base))){mark(p,"SawJudeChange");cue(p,"Jude pulls the coverall up over his clothes and the rubber mask down over his face. He puts a finger to where his lips are under it.");}
        skinOf(l,r.jude,MASKED);hide(l,r.jude,true);moveTo(l,r,r.jude,PinehookSite.WINDOW_OUT,0);
        stage(l,r,PinehookSite.DUFFEL,Math.max(1,PinehookBlock.stage(at(l,r,PinehookSite.DUFFEL))));
    }

    // ------------------------------------------------------------------------------------------------ the fake attack
    static void scare(ServerLevel l,Run r,List<ServerPlayer> here){
        r.scare++;var jude=actor(l,r.jude);
        if(!r.unmasked){
            if(r.scare==WINDOW_AT){hide(l,r.jude,false);gesture(l,r.jude,KNOCKING);log(r,PinehookSite.FRONT_WINDOW,"knock");}
            if(r.scare>=WINDOW_AT&&r.scare<WINDOW_AT+60&&(r.scare-WINDOW_AT)%20==0)sound(l,r.base.offset(PinehookSite.FRONT_WINDOW),PinehookRegistry.KNOCK.get(),1F,.95F+l.random.nextFloat()*.1F);
            if(r.scare==WINDOW_AT+80){gesture(l,r.jude,0);route(r,r.jude,.16,PinehookSite.WINDOW_TO_BACK);}
            if(r.scare>=BACK_AT&&r.scare<BACK_AT+60&&(r.scare-BACK_AT)%15==0&&jude!=null&&jude.position().distanceToSqr(world(r.base,PinehookSite.BACK_OUT))<4)
                {sound(l,r.base.offset(PinehookSite.BACK_DOOR),SoundEvents.WOODEN_DOOR_CLOSE,1F,.7F);if(r.scare==BACK_AT)log(r,PinehookSite.BACK_DOOR,"rattle");}
            if(r.scare==RETREAT_AT)route(r,r.jude,.16,PinehookSite.TO_SHED);
            // Who sees the masked figure, and who sees through it.
            if(jude!=null&&!jude.isInvisible()&&r.scare%5==0)for(var p:living(l,r.base)){
                if(!sees(p,jude.getEyePosition(),20,.55))continue;
                mark(p,"SawMask");
                if(holdingLitTorch(p)&&p.distanceTo(jude)<10&&!own(p).getBoolean("SawRubber")){mark(p,"SawRubber");cue(p,"In the flashlight's beam the face is rubber. The eyeholes are cut crooked, and someone is breathing behind them.");}
            }
        }
        // He goes in to change once he reaches the shed, unmasked or not.
        if(r.scare>RETREAT_AT||r.unmasked){if(jude!=null&&!walking(r,r.jude)&&PinehookSite.inShed(rel(jude.position(),r.base)))beginShed(l,r);}
        if(r.unmasked&&r.scare==r.unmaskedAt+100&&jude!=null&&!PinehookSite.inShed(rel(jude.position(),r.base))){
            speak(l,r,r.jude,"Jude",PinehookTexts.JUDE_CHANGE);route(r,r.jude,.12,rel(jude.position(),r.base).z>-27?PinehookSite.FRONT_TO_SHED:PinehookSite.TO_SHED);}
        if(r.scare>2400&&jude!=null)beginShed(l,r);
    }
    static boolean holdingLitTorch(ServerPlayer p){var s=p.getMainHandItem();if(!what(s).equals("torch"))s=p.getOffhandItem();return what(s).equals("torch")&&lit(s);}
    static boolean lit(ItemStack s){var c=s.get(DataComponents.CUSTOM_DATA);return c!=null&&c.copyTag().getBoolean("Lit");}
    /** A hand on masked Jude: the mask comes off. */
    static void unmask(ServerPlayer p,Run r){
        var l=p.serverLevel();if(r.phase!=SCARE||r.unmasked)return;
        r.unmasked=true;r.unmaskedBy=p.getUUID();r.unmaskedAt=r.scare;mark(p,"Unmasked");
        skinOf(l,r.jude,COVERALL);gesture(l,r.jude,0);var w=r.walkers.get(r.jude);if(w!=null)w.route.clear();hide(l,r.jude,false);
        var jude=actor(l,r.jude);
        for(var q:living(l,r.base))if(q!=p&&jude!=null&&sees(q,jude.getEyePosition(),20,.4))mark(q,"SawUnmasking");
        cue(p,"You get a fistful of rubber and pull. It comes away. Under it, sweating, Jude.");
        speak(l,r,r.jude,"Jude",PinehookTexts.UNMASK_JUDE);
        // Casey comes round, owns up, and puts the power back.
        powerBack(l,r);
        moveTo(l,r,r.casey,jude==null?PinehookSite.CASEY_PORCH:rel(jude.position().add(1.2,0,.5),r.base),180);
        speak(l,r,r.casey,"Casey",PinehookTexts.UNMASK_CASEY,24);
    }
    static void powerBack(ServerLevel l,Run r){if(!r.powerOff)return;r.powerOff=false;stage(l,r,PinehookSite.BREAKER,0);PinehookSite.lights(l,r.base,true);sound(l,r.base.offset(PinehookSite.BREAKER),PinehookRegistry.BREAKER.get(),.8F,1.3F);log(r,PinehookSite.BREAKER,"power_on");}

    // ------------------------------------------------------------------------------------------------ the shed
    static void beginShed(ServerLevel l,Run r){
        if(r.phase!=SCARE)return;
        r.phase=SHED;r.shed=0;r.judeIn=0;
        var w=r.walkers.get(r.jude);if(w!=null)w.route.clear();
        moveTo(l,r,r.jude,PinehookSite.SHED_IN,90);skinOf(l,r.jude,COVERALL);hide(l,r.jude,false);gesture(l,r.jude,0);
        var door=r.base.offset(PinehookSite.SHED_DOOR);var st=l.getBlockState(door);if(st.getBlock() instanceof DoorBlock d&&st.getValue(DoorBlock.OPEN))d.setOpen(null,l,st,door,false);
        if(!r.unmasked){powerBack(l,r);speak(l,r,r.casey,"Casey",PinehookTexts.POWER_BACK,24);}
        // Casey waits on the back step for him.
        moveTo(l,r,r.casey,PinehookSite.BREAKER_SPOT,180);route(r,r.casey,.12,PinehookSite.BOX_TO_BACK);
        // Whoever walked out with him and is in the shed with him now.
        for(var p:living(l,r.base))if(PinehookSite.inShed(rel(p.position(),r.base)))mark(p,"WithJude");
    }
    static boolean anyoneInShed(ServerLevel l,Run r){for(var p:living(l,r.base))if(PinehookSite.inShed(rel(p.position(),r.base)))return true;return false;}
    static void shed(ServerLevel l,Run r,List<ServerPlayer> here){
        r.shed++;var nina=actor(l,r.nina);var shedDoor=world(r.base,PinehookSite.SHED_OUT).add(0,1,0);
        for(var p:living(l,r.base))if(PinehookSite.inShed(rel(p.position(),r.base))&&r.ninaStep<3)mark(p,"WithJude");
        switch(r.ninaStep){
            // 0: in the bathroom; then out of the back door and along the path.
            case 0->{if(r.shed>=NINA_AFTER){r.ninaStep=1;moveTo(l,r,r.nina,PinehookSite.BATHROOM,0);route(r,r.nina,.13,PinehookSite.NINA_OUT);}}
            // 1: walking out; at the shed door she looks in.
            case 1->{if(!walking(r,r.nina)){if(anyoneInShed(l,r)){r.ninaStep=2;r.lurk=0;route(r,r.nina,.1,new Vec3(-13.5,0,-44.5),PinehookSite.BEHIND_SHED);}else enter(l,r);}}
            // 2: behind the shed, waiting for Jude to be alone; giving up if he never is.
            case 2->{r.lurk++;
                if(nina!=null&&r.lurk%10==0)for(var p:living(l,r.base))if(sees(p,nina.getEyePosition(),16,.5)&&!own(p).getBoolean("SawNinaLurking")){mark(p,"SawNinaLurking");cue(p,"Behind the shed, in the dark between the pines, someone is standing very still.");}
                if(!walking(r,r.nina)&&!anyoneInShed(l,r)&&r.lurk>40)enter(l,r);
                else if(r.lurk>=LURK_MAX||r.judeIn>=CHANGE)prevented(l,r);}
            // 3: in the shed with him.
            case 3->{r.struggle++;
                if(r.struggle==1)log(r,PinehookSite.DUFFEL,"crash");
                if(r.struggle==1||r.struggle==60){sound(l,r.base.offset(PinehookSite.DUFFEL),PinehookRegistry.CRASH.get(),1.2F,r.struggle==1?1F:.8F);for(var p:living(l,r.base))if(p.position().distanceToSqr(shedDoor)<24*24)mark(p,"HeardCrash");}
                for(var p:living(l,r.base))if(PinehookSite.inShed(rel(p.position(),r.base))){witnessed(l,r,p);return;}
                if(r.struggle>=STRUGGLE)wounded(l,r);}
            default->{}
        }
        // Jude changing; done, if nobody came for him, he walks back with whoever stayed.
        if(r.judeIn>=0)r.judeIn++;
        if(r.outcome==PREVENTED&&r.judeIn>=CHANGE){r.judeIn=-1;skinOf(l,r.jude,JUDE);route(r,r.jude,.12,PinehookSite.FROM_SHED);r.phase=TURN;r.turn=0;}
    }
    static void enter(ServerLevel l,Run r){
        var nina=actor(l,r.nina);var door=world(r.base,PinehookSite.SHED_OUT).add(0,1.2,0);
        for(var p:living(l,r.base))if(sees(p,door,24,.55)){mark(p,"SawNinaEnter");cue(p,"Someone goes into the shed. The door shuts behind them.");}
        r.ninaStep=3;r.struggle=0;moveTo(l,r,r.nina,new Vec3(-16.5,0,-40.5),90);gesture(l,r.nina,KNIFE);
        var d=r.base.offset(PinehookSite.SHED_DOOR);var st=l.getBlockState(d);if(st.getBlock() instanceof DoorBlock dd&&st.getValue(DoorBlock.OPEN))dd.setOpen(null,l,st,d,false);
    }
    /** Somebody stayed with Jude: Nina gives up for tonight and goes back to the cabin. */
    static void prevented(ServerLevel l,Run r){
        r.outcome=PREVENTED;r.ninaStep=4;
        route(r,r.nina,.12,PinehookSite.NINA_IN);
        for(var p:living(l,r.base))note(p,"Outcome","prevented");
        for(var rel:PinehookSite.SHED_PRINTS)decal(l,r,rel,Kind.PRINTS,Direction.NORTH);r.evidence=true;
    }
    /** A reader got into the shed while she was at him: she runs, and they saw her. */
    static void witnessed(ServerLevel l,Run r,ServerPlayer by){
        r.outcome=WITNESSED;r.ninaStep=5;mark(by,"InterruptedNina");
        var nina=actor(l,r.nina);
        for(var p:living(l,r.base)){note(p,"Outcome","witnessed");if(nina!=null&&sees(p,nina.getEyePosition(),10,.3)){mark(p,"WitnessedAttack");cue(p,"Nina, in the dark of the shed, a knife in her hand. She looks at you. Then she's through the back window.");}}
        gesture(l,r.nina,0);moveTo(l,r,r.nina,PinehookSite.BEHIND_SHED,0);
        route(r,r.nina,.2,new Vec3(-6.5,0,-46.5),new Vec3(10.5,0,-46.5),new Vec3(11.5,0,-44.5));
        sound(l,r.base.offset(PinehookSite.SHED_BACK),SoundEvents.GLASS_BREAK,1F,1F);log(r,PinehookSite.SHED_BACK,"glass");
        set(l,r.base,PinehookSite.SHED_BACK,Blocks.AIR.defaultBlockState());r.shedWindowBroken=true;
        for(var rel:PinehookSite.BEACH_PRINTS)decal(l,r,rel,Kind.PRINTS,Direction.EAST);r.evidence=true;
        r.judeIn=-1;skinOf(l,r.jude,COVERALL);
        route(r,r.jude,.12,PinehookSite.FROM_SHED);
        r.phase=TURN;r.turn=0;
    }
    /** Nobody came: Jude is cut, the costume is gone, and Jude comes back to the cabin without it. */
    static void wounded(ServerLevel l,Run r){
        r.outcome=WOUNDED;r.ninaStep=6;
        for(var p:living(l,r.base))note(p,"Outcome","wounded");
        stage(l,r,PinehookSite.DUFFEL,2);decal(l,r,PinehookSite.SHED_BLOOD,Kind.BLOOD,Direction.NORTH);
        // Nina, in the costume now, out of sight until the dock.
        skinOf(l,r.nina,MASKED);gesture(l,r.nina,0);hide(l,r.nina,true);moveTo(l,r,r.nina,PinehookSite.DOCK_EAST,90);
        r.judeIn=-1;skinOf(l,r.jude,JUDE);gesture(l,r.jude,HURT);
        route(r,r.jude,.07,PinehookSite.FROM_SHED);
        r.phase=TURN;r.turn=0;
    }

    // ------------------------------------------------------------------------------------------------ the turn
    static void turn(ServerLevel l,Run r,List<ServerPlayer> here){
        var jude=actor(l,r.jude);var casey=actor(l,r.casey);
        // The lines wait until Jude has come back to Casey on the back step.
        if(r.turn==0){if(jude==null||walking(r,r.jude)&&++r.turnWait<900)return;}
        r.turn++;
        if(jude!=null&&jude.tickCount%20==0&&r.outcome==WOUNDED)l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK,Blocks.REDSTONE_BLOCK.defaultBlockState()),jude.getX(),jude.getY()+.9,jude.getZ(),2,.1,.1,.1,0);
        String[] lines=switch(r.outcome){case WITNESSED->new String[]{PinehookTexts.WITNESS_1,PinehookTexts.WITNESS_2,PinehookTexts.WITNESS_3};case PREVENTED->new String[]{PinehookTexts.PREVENT_1,PinehookTexts.PREVENT_2};default->new String[]{PinehookTexts.TURN_1,PinehookTexts.TURN_2,PinehookTexts.TURN_3};};
        for(int i=0;i<lines.length;i++)if(r.turn==1+i*LINE_GAP){
            boolean casey2=i==1;speak(l,r,casey2?r.casey:r.jude,casey2?"Casey":"Jude",lines[i],20);
            for(var p:living(l,r.base))if(jude!=null&&p.distanceTo(jude)<20){mark(p,"HeardTurn");if(r.outcome==WOUNDED){mark(p,"SawJudeHurt");}}
        }
        // The figure on the dock, as Jude asks who was in the shed.
        if(r.outcome==WOUNDED){
            if(r.turn==FIGURE_AT){hide(l,r.nina,false);route(r,r.nina,.09,PinehookSite.DOCK_WEST);}
            var nina=actor(l,r.nina);
            if(r.turn>FIGURE_AT&&!r.figureCrossed&&nina!=null&&!nina.isInvisible()&&nina.phase()==MASKED&&r.turn%5==0)for(var p:living(l,r.base))if(sees(p,nina.getEyePosition(),64,.6)&&!own(p).getBoolean("SawFigure")){mark(p,"SawFigure");cue(p,"Down at the far end of the dock a figure in a coverall and a rubber mask walks across the planks, without hurrying.");}
            if(r.turn>FIGURE_AT&&!r.figureCrossed&&!walking(r,r.nina)&&nina!=null&&!nina.isInvisible()){r.figureCrossed=true;hide(l,r.nina,true);moveTo(l,r,r.nina,PinehookSite.BATHROOM,180);sound(l,r.base.offset(2,0,-63),SoundEvents.GENERIC_SPLASH,.6F,.8F);
                log(r,new BlockPos(2,0,-63),"splash");dockEvidence(l,r);r.ninaInAt=r.tick+NINA_IN_DELAY;}
            if(r.turn>=FIGURE_AT+NINA_BACK&&!r.ninaBack){r.ninaBack=true;skinOf(l,r.nina,NINA);hide(l,r.nina,false);moveTo(l,r,r.nina,PinehookSite.BATHROOM,180);route(r,r.nina,.1,new Vec3(0.5,0,-29.5),PinehookSite.LIVING);}
            if(r.ninaBack&&!walking(r,r.nina)&&r.hold<0){speak(l,r,r.nina,"Nina",PinehookTexts.NINA_BACK);for(var p:living(l,r.base))if(nina!=null&&p.distanceTo(nina)<16)mark(p,"HeardNinaBack");r.phase=HOLD;r.hold=0;}
        }else if(r.turn>=1+lines.length*LINE_GAP){
            if(r.outcome==PREVENTED&&!r.ninaBack){r.ninaBack=true;skinOf(l,r.nina,NINA);hide(l,r.nina,false);}
            r.phase=HOLD;r.hold=0;
        }
    }

    // ------------------------------------------------------------------------------------------------ the night held
    static void hold(ServerLevel l,Run r,List<ServerPlayer> here){
        r.hold++;
        if(r.outcome==WITNESSED&&!walking(r,r.nina))hide(l,r.nina,true);
        if(r.outcome==WOUNDED&&r.hold==80)speak(l,r,r.jude,"Jude",PinehookTexts.JUDE_HURT,14);
        if(r.outcome==WOUNDED&&r.hold==80+LINE_GAP)speak(l,r,r.casey,"Casey",PinehookTexts.CASEY_MINIMISE,14);
        if(r.outcome==WOUNDED&&r.hold==80+2*LINE_GAP){speak(l,r,r.jude,"Jude",PinehookTexts.JUDE_NOT,14);var jude=actor(l,r.jude);for(var p:living(l,r.base))if(jude!=null&&p.distanceTo(jude)<14)mark(p,"HeardJudeHurt");}
        if(r.hold>=NIGHT_AT)beginNight(l,r);
    }

    // ------------------------------------------------------------------------------------------------ 0.4.365, the night
    static final Vec3[] KITCHEN_TO_HEARTH={new Vec3(4.5,0,-26.5),new Vec3(-4.5,0,-26.5),PinehookSite.AT_HEARTH};
    static final Vec3[] HEARTH_TO_KITCHEN={new Vec3(-4.5,0,-26.5),new Vec3(4.5,0,-26.5),PinehookSite.CASEY_KITCHEN};
    static final Vec3[] CASEY_IN={PinehookSite.BACK_OUT,new Vec3(5.5,0,-33.5),PinehookSite.CASEY_KITCHEN};
    static void beginNight(ServerLevel l,Run r){
        r.phase=NIGHT;r.night=0;
        route(r,r.jude,.08,PinehookSite.INTO_KITCHEN);
        if(r.outcome==PREVENTED)route(r,r.nina,.1,new Vec3(0.5,0,-29.5),PinehookSite.LIVING);
        var len=actor(l,r.len);
        if(len!=null){speak(l,r,r.len,"Len",PinehookTexts.LEN_GOES,16);for(var p:living(l,r.base))if(p.distanceTo(len)<16)mark(p,"HeardLenGo");route(r,r.len,.12,PinehookSite.LEN_TO_BOAT);}
        else{r.lenInside=true;r.lenHere=true;r.len=spawn(l,r,LEN,PinehookSite.BOAT_INSIDE,180);}
    }
    static void night(ServerLevel l,Run r,List<ServerPlayer> here){
        r.night++;
        if(r.night==CASEY_FOLLOW)route(r,r.casey,.11,CASEY_IN);
        // Len reaches his boathouse and locks himself in.
        var len=actor(l,r.len);
        if(!r.lenInside&&len!=null&&!walking(r,r.len)){r.lenInside=true;sound(l,r.base.offset(PinehookSite.BOATHOUSE_DOOR),SoundEvents.IRON_DOOR_OPEN,.8F,1F);moveTo(l,r,r.len,PinehookSite.BOAT_INSIDE,180);sound(l,r.base.offset(PinehookSite.BOATHOUSE_DOOR),SoundEvents.IRON_DOOR_CLOSE,.8F,.9F);}
        gesture(l,r.jude,r.outcome==WOUNDED&&!r.bandaged?HURT:0);
        burn(l,r);
        mend(l,r);
        judeCold(l,r,r.night);
        if(r.caseyStep==5)caseyCrisis(l,r);
        // 0.4.367: the crisis, at its hour, or sooner once Casey has turned and Len's envelope is out of the safe.
        if(r.night>=CRISIS_AT||r.turnedAt>=0&&r.envelopeTaken&&r.night>=600&&r.tick>=r.turnedAt+CRISIS_SOON){beginCrisis(l,r);return;}
        if(r.night%10==0){var safe=Vec3.atCenterOf(r.base.offset(PinehookSite.SAFE));for(var p:here)if(!p.isSpectator()){if(sees(p,safe,12,.6))mark(p,"SawSafe");if(r.slipOpen&&PinehookSite.inBoathouse(rel(p.position(),r.base)))mark(p,"WentInBySlip");}}
    }
    /** Whoever is working at the junction box: each burnt wire takes MEND_STEP ticks standing there; stepping away loses the wire. */
    static void mend(ServerLevel l,Run r){
        if(r.repairing.isEmpty())return;var box=Vec3.atCenterOf(r.base.offset(PinehookSite.JUNCTION));
        for(var id:List.copyOf(r.repairing.keySet())){
            var p=l.getServer().getPlayerList().getPlayer(id);
            if(p==null||p.isSpectator()||p.position().distanceTo(box)>2.6||r.repair>=MENDS){r.repairing.remove(id);if(p!=null&&r.repair<MENDS)cue(p,PinehookTexts.MEND_LEFT);continue;}
            int n=r.repairing.merge(id,1,Integer::sum);
            if(n%10==0)l.sendParticles(ParticleTypes.ELECTRIC_SPARK,box.x,box.y,box.z,3,.2,.2,.2,.02);
            if(n>=MEND_STEP){r.repairing.remove(id);r.repair++;mark(p,"MendedJunction");sound(l,r.base.offset(PinehookSite.JUNCTION),SoundEvents.COPPER_PLACE,.7F,1.4F);
                if(r.repair>=MENDS){r.junction=3;stage(l,r,PinehookSite.JUNCTION,3);PinehookSite.floods(l,r.base,true,true);mark(p,"FinishedJunction");cue(p,PinehookTexts.MEND_DONE);}
                else cue(p,PinehookTexts.MEND_STEP);}
        }
    }
    static void throwJunction(ServerPlayer p,Run r,int way){
        var l=p.serverLevel();if(r.junction==3)return;r.junction=way;stage(l,r,PinehookSite.JUNCTION,way);PinehookSite.floods(l,r.base,way==1,way==2);
        sound(l,r.base.offset(PinehookSite.JUNCTION),SoundEvents.LEVER_CLICK,.8F,.8F);mark(p,way==1?"ThrewDock":"ThrewRear");cue(p,way==1?PinehookTexts.DOCK_LIT:PinehookTexts.REAR_LIT);
    }
    /** Casey goes for his plan and puts it in the fire, unless he has turned or someone has it first. */
    static void burn(ServerLevel l,Run r){
        var casey=actor(l,r.casey);if(casey==null)return;
        switch(r.burnStep){
            case 0->{if(!r.caseyTurned&&!r.planTaken&&!r.planBurned&&r.night>=BURN_AT&&!walking(r,r.casey)){r.burnStep=1;route(r,r.casey,.11,PinehookSite.TO_SUITCASE);}}
            case 1->{if(walking(r,r.casey))return;
                if(!r.planTaken&&!r.planBurned&&PinehookBlock.stage(at(l,r,PinehookSite.SUITCASE))==0){stage(l,r,PinehookSite.SUITCASE,1);r.caseyHasPlan=true;r.burnStep=2;route(r,r.casey,.11,PinehookSite.SUITCASE_TO_HEARTH);}
                else{for(var p:living(l,r.base))if(sees(p,casey.getEyePosition(),12,.5))cue(p,PinehookTexts.CASEY_BAG_EMPTY_CUE);r.burnStep=3;route(r,r.casey,.11,PinehookSite.SUITCASE_TO_HEARTH[0],PinehookSite.SUITCASE_TO_HEARTH[1],PinehookSite.SUITCASE_TO_HEARTH[2],PinehookSite.SUITCASE_TO_HEARTH[3],new Vec3(4.5,0,-26.5),PinehookSite.CASEY_KITCHEN);}}
            case 2->{if(walking(r,r.casey))return;
                if(r.caseyHasPlan){r.caseyHasPlan=false;r.planBurned=true;var h=r.base.offset(PinehookSite.HEARTH);l.sendParticles(ParticleTypes.FLAME,h.getX()+.5,h.getY()+.6,h.getZ()+.5,12,.2,.2,.2,.02);sound(l,h,SoundEvents.FIRECHARGE_USE,.4F,1.4F);
                    for(var p:living(l,r.base))if(sees(p,casey.getEyePosition(),12,.5)||p.distanceTo(casey)<4){mark(p,"SawCaseyBurn");cue(p,PinehookTexts.CASEY_BURN_CUE);}}
                r.burnStep=3;route(r,r.casey,.11,HEARTH_TO_KITCHEN);}
            case 3->{if(!walking(r,r.casey))r.burnStep=4;}
            default->{}
        }
    }
    /** The dock after the figure has crossed it: spots along the T, the tie at the west post, the boat pulled round with the costume
     * under its tarp, and wet prints from the shallows up the path. */
    static void dockEvidence(ServerLevel l,Run r){
        for(var rel:PinehookSite.DOCK_BLOOD)decal(l,r,rel,Kind.BLOOD,Direction.NORTH);
        decal(l,r,PinehookSite.DOCK_TIE,Kind.TIE,Direction.NORTH);
        PinehookSite.moorBoat(l,r.base,false,1);
        for(var rel:PinehookSite.WET_PRINTS)decal(l,r,rel,Kind.PRINTS,Direction.SOUTH);
        r.evidence=true;
    }
    /** Nothing in the way: air, or a tuft of grass or a fern, which gives way. */
    static boolean open(net.minecraft.world.level.block.state.BlockState st){return NavigationAids.isClear(st)||st.is(net.minecraft.tags.BlockTags.REPLACEABLE);}
    static void decal(ServerLevel l,Run r,BlockPos rel,Kind kind,Direction f){if(open(at(l,r,rel)))set(l,r.base,rel,PinehookBlock.of(kind,f,0));}

    // ------------------------------------------------------------------------------------------------ 0.4.367, the crisis
    /** Where the crisis happens: beside the slip's cleat on the dock; just inside the slip; at the safe; beside where Len stands; the
     * beach's west end, where Nina comes out of the pines after a witnessed shed. */
    static final Vec3 CLEAT_SPOT=new Vec3(7.5,0,-52.5),INSIDE_SLIP=new Vec3(15.5,0,-52.5),AT_SAFE=new Vec3(16.5,0,-51.5),BY_LEN=new Vec3(15.2,0,-49.8),WOODS=new Vec3(-8.5,0,-47.5);
    /** From the living room out of the back door and down to the cleat; from the pines along the beach to it; from the dock back up to
     * the living room; Len from his boathouse door up to the cabin; Casey from the kitchen down to the end of the T. */
    static final Vec3[] CABIN_TO_CLEAT={new Vec3(0.5,0,-26.5),new Vec3(4.5,0,-26.5),new Vec3(4.5,0,-30.5),new Vec3(5.5,0,-33.5),PinehookSite.BACK_OUT,new Vec3(5.5,0,-39.5),new Vec3(6.5,0,-44.5),new Vec3(5.5,0,-48.5),new Vec3(6.5,0,-50.5),CLEAT_SPOT};
    static final Vec3[] WOODS_TO_CLEAT={new Vec3(3.5,0,-47.5),new Vec3(5.5,0,-48.5),new Vec3(6.5,0,-50.5),CLEAT_SPOT};
    static final Vec3[] DOCK_TO_CABIN={new Vec3(6.5,0,-50.5),new Vec3(5.5,0,-48.5),new Vec3(6.5,0,-44.5),new Vec3(5.5,0,-39.5),PinehookSite.BACK_OUT,new Vec3(5.5,0,-33.5),new Vec3(4.5,0,-30.5),new Vec3(4.5,0,-26.5),PinehookSite.LIVING};
    static final Vec3[] BOATHOUSE_TO_CABIN={new Vec3(15.5,0,-46.2),PinehookSite.BOAT_OUTSIDE,new Vec3(8.5,0,-44.3),new Vec3(8.5,0,-40.5),new Vec3(5.5,0,-39.5),PinehookSite.BACK_OUT,new Vec3(5.5,0,-33.5),new Vec3(4.5,0,-30.5),new Vec3(4.5,0,-26.5),new Vec3(2.5,0,-24.5)};
    static final Vec3[] KITCHEN_TO_DOCK={new Vec3(5.5,0,-33.5),PinehookSite.BACK_OUT,new Vec3(5.5,0,-39.5),new Vec3(6.5,0,-44.5),new Vec3(6.5,0,-50.5),new Vec3(6.5,0,-58.5),new Vec3(6.5,0,-62.5)};
    static Vec3[] toBoat(ServerLevel l,Run r){var pts=new ArrayList<>(List.of(KITCHEN_TO_DOCK));pts.add(boatWest(l,r)?PinehookSite.DOCK_WEST:PinehookSite.DOCK_EAST);return pts.toArray(Vec3[]::new);}
    /** 0.4.368: down to the boat from wherever someone stands: from the cabin by Nina's own way down, from outside by the rest of the path. */
    static Vec3[] toBoatFrom(ServerLevel l,Run r,Vec3 at){
        var out=new ArrayList<Vec3>();
        if(PinehookSite.inCabin(at)){out.addAll(List.of(CABIN_TO_CLEAT));out.remove(out.size()-1);out.add(new Vec3(6.5,0,-58.5));out.add(new Vec3(6.5,0,-62.5));}
        else{var pts=List.of(KITCHEN_TO_DOCK);int best=0;double d=Double.MAX_VALUE;for(int i=0;i<pts.size();i++){double dd=pts.get(i).distanceTo(at);if(dd<d){d=dd;best=i;}}out.addAll(pts.subList(best,pts.size()));}
        out.add(boatWest(l,r)?PinehookSite.DOCK_WEST:PinehookSite.DOCK_EAST);return out.toArray(Vec3[]::new);
    }
    static Vec3[] fromBoat(){var pts=new ArrayList<>(List.of(KITCHEN_TO_DOCK));Collections.reverse(pts);pts.add(PinehookSite.CASEY_KITCHEN);return pts.toArray(Vec3[]::new);}
    /** Len's envelope is out in the open once Casey has been told what is in it. */
    static boolean open(Run r){return (r.caseyKnows&(1<<PinehookTexts.Tell.ENVELOPE.ordinal()))!=0;}
    /** Len's hold over Nina is gone: the envelope burned, told, or in her hands. */
    static boolean leverageGone(Run r){return r.envelopeBurned||open(r)||r.ninaHasEnvelope;}
    static boolean boatWest(ServerLevel l,Run r){return PinehookBlock.is(at(l,r,PinehookSite.BOW_WEST),Kind.BOAT_BOW);}
    static boolean boatHere(ServerLevel l,Run r){return boatWest(l,r)||PinehookBlock.is(at(l,r,PinehookSite.BOW_EAST),Kind.BOAT_BOW);}
    static void boatGone(ServerLevel l,Run r){for(var at:List.of(PinehookSite.STERN_EAST,PinehookSite.BOW_EAST,PinehookSite.STERN_WEST,PinehookSite.BOW_WEST))set(l,r.base,at,Blocks.WATER.defaultBlockState());}
    static boolean costumeInBoat(ServerLevel l,Run r){var st=at(l,r,PinehookSite.STERN_WEST);return !r.costumeTaken&&PinehookBlock.is(st,Kind.BOAT_STERN)&&PinehookBlock.stage(st)>=1&&PinehookBlock.stage(st)<=2;}
    @Nullable static ServerPlayer guard(ServerLevel l,Run r){var c=Vec3.atCenterOf(r.base.offset(PinehookSite.RELEASE));ServerPlayer best=null;double d=GUARD*GUARD;for(var p:living(l,r.base)){double q=p.position().distanceToSqr(c);if(q<d){d=q;best=p;}}return best;}
    @Nullable static ServerPlayer readerInside(ServerLevel l,Run r){for(var p:living(l,r.base))if(PinehookSite.inBoathouse(rel(p.position(),r.base)))return p;return null;}
    /** Jude, cut and never dressed, getting colder. */
    static void judeCold(ServerLevel l,Run r,int t){
        if(r.outcome!=WOUNDED||r.bandaged||r.judeAcross||r.judeDead||r.coldSaid>=JUDE_COLD_AT.length||t<JUDE_COLD_AT[r.coldSaid])return;
        speak(l,r,r.jude,"Jude",PinehookTexts.JUDE_COLD[r.coldSaid++],14);
        var jude=actor(l,r.jude);for(var p:living(l,r.base))if(jude!=null&&p.distanceTo(jude)<14)mark(p,"HeardJudeCold");
    }
    /** The plans still running come together: Casey owns up or hides the costume; Jude asks someone to stay; Nina goes for Len, unless
     * she has been stopped or has what she came for. */
    static void beginCrisis(ServerLevel l,Run r){
        r.phase=CRISIS;r.crisis=0;r.ninaClock=0;
        var casey=actor(l,r.casey);
        if(r.caseyTurned&&casey!=null&&!r.caseyGone){r.confessed=true;speak(l,r,r.casey,"Casey",PinehookTexts.CASEY_CONFESS,24);for(var p:living(l,r.base))if(p.distanceTo(casey)<24)mark(p,"HeardConfession");}
        else if(casey!=null&&!r.caseyGone&&r.caseyStep==0&&(costumeInBoat(l,r)||r.boatReady>0&&boatHere(l,r)))r.caseyStep=1;
        if(!r.judeAcross)speak(l,r,r.jude,"Jude",PinehookTexts.JUDE_STAY,12);
        // 0.4.368: Len, shut in and never faced with it, means to keep his safe shut.
        if(r.lenInside&&!r.lenDead&&!r.lenConfronted&&PinehookBlock.stage(at(l,r,PinehookSite.SAFE))==0)speak(l,r,r.len,"Len",PinehookTexts.LEN_GUARDS,24);
        var nina=actor(l,r.nina);
        if(nina==null||r.ninaHeld||r.ninaDisarmed||r.ninaHasEnvelope||r.ninaGaveUp){r.ninaCrisis=N_DONE;return;}
        r.ninaCrisis=N_GOING;skinOf(l,r.nina,NINA);
        if(r.outcome==WITNESSED&&nina.isInvisible()){moveTo(l,r,r.nina,WOODS,90);hide(l,r.nina,false);route(r,r.nina,.12,WOODS_TO_CLEAT);}
        else{hide(l,r.nina,false);route(r,r.nina,.12,CABIN_TO_CLEAT);}
    }
    static void crisis(ServerLevel l,Run r,List<ServerPlayer> here){
        r.crisis++;r.night++;
        gesture(l,r.jude,r.outcome==WOUNDED&&!r.bandaged?HURT:0);
        judeCold(l,r,r.night);
        if(r.burnStep>=1&&r.burnStep<4)burn(l,r);
        mend(l,r);
        caseyCrisis(l,r);
        if(r.judeRefuseAt>=0&&r.crisis>=r.judeRefuseAt){r.judeRefuseAt=-1;judeRefuses(l,r);}
        ninaCrisis(l,r);
        if(r.ninaDead)gesture(l,r.nina,DOWN);
        if(r.crisis%10==0){var safe=Vec3.atCenterOf(r.base.offset(PinehookSite.SAFE));for(var p:here)if(!p.isSpectator()){if(sees(p,safe,12,.6))mark(p,"SawSafe");if(r.slipOpen&&PinehookSite.inBoathouse(rel(p.position(),r.base)))mark(p,"WentInBySlip");}}
        if(r.settled<0&&(r.ninaCrisis==N_GONE||r.ninaCrisis==N_DONE)&&r.caseyStep!=1&&r.caseyStep!=2&&r.caseyStep!=5)r.settled=0;
        if(r.ninaCrisis==N_ROWING)r.settled=-1;
        if(r.settled>=0&&++r.settled>=SETTLE)beginDawn(l,r);
    }
    /** Casey, who never owned up: down to the rowboat to sink the costume, and away in it if it is ready; or rowing Jude across. */
    static void caseyCrisis(ServerLevel l,Run r){
        var casey=actor(l,r.casey);if(casey==null)return;
        switch(r.caseyStep){
            case 1->{if(r.burnStep>=1&&r.burnStep<4)return;r.caseyStep=2;
                var jude=actor(l,r.jude);if(jude!=null&&!r.judeDead&&!r.judeAcross&&!r.judeRefused&&casey.distanceTo(jude)<10){speak(l,r,r.casey,"Casey",PinehookTexts.CASEY_ASKS_JUDE,24);r.judeRefuseAt=r.crisis+JUDE_ANSWERS;}
                route(r,r.casey,.13,toBoat(l,r));}
            case 2->{if(walking(r,r.casey))return;
                if(costumeInBoat(l,r)){stage(l,r,PinehookSite.STERN_WEST,3);r.costumeSunk=true;sound(l,r.base.offset(PinehookSite.STERN_WEST),SoundEvents.GENERIC_SPLASH,.7F,.9F);
                    for(var p:living(l,r.base))if(sees(p,casey.getEyePosition(),40,.4)){mark(p,"SawCaseySink");cue(p,PinehookTexts.CASEY_SINK_CUE);}}
                if(r.boatReady>0&&boatHere(l,r)){r.caseyGone=true;r.caseyStep=4;
                    for(var p:living(l,r.base))if(sees(p,casey.getEyePosition(),48,.4)){mark(p,"SawCaseyGo");cue(p,PinehookTexts.CASEY_GOES_CUE);}
                    boatGone(l,r);hide(l,r.casey,true);}
                else{r.caseyStep=3;route(r,r.casey,.12,fromBoat());}}
            case 5->{if(walking(r,r.casey)||walking(r,r.jude))return;
                r.judeAcross=true;r.caseyGone=true;r.caseyStep=6;
                for(var p:living(l,r.base))if(sees(p,casey.getEyePosition(),48,.4)){mark(p,"SawJudeGo");cue(p,PinehookTexts.ACROSS_CUE);}
                boatGone(l,r);hide(l,r.casey,true);hide(l,r.jude,true);}
            default->{}
        }
    }
    static boolean canCross(ServerLevel l,Run r){return r.outcome==WOUNDED&&!r.judeAcross&&!r.judeDead&&r.boatReady>0&&boatHere(l,r)&&!r.caseyGone&&actor(l,r.casey)!=null&&(r.caseyStep==0||r.caseyStep==3)&&(r.burnStep==0||r.burnStep==4)&&!walking(r,r.casey);}
    static void sendAcross(ServerPlayer p,Run r){var l=p.serverLevel();var to=toBoat(l,r);route(r,r.casey,.09,to);route(r,r.jude,.08,to);r.caseyStep=5;mark(p,"SentJudeAcross");}
    /** Nina, step by step: to the cleat; the slip; in; Len, trapped or not; the safe; met, she stands off; empty, she hunts the cabin. */
    static void ninaCrisis(ServerLevel l,Run r){
        var nina=actor(l,r.nina);if(nina==null)return;r.ninaClock++;
        switch(r.ninaCrisis){
            case N_GOING->{
                if(r.tick%10==0&&!nina.isInvisible())for(var p:living(l,r.base))if(!has(p,"SawNinaGo")&&sees(p,nina.getEyePosition(),24,.5)){mark(p,"SawNinaGo");cue(p,PinehookTexts.NINA_GOES_CUE);}
                if(!walking(r,r.nina)){r.ninaCrisis=N_CLEAT;r.ninaClock=0;}}
            case N_CLEAT->{
                if(r.slipOpen){swim(l,r);return;}
                var g=guard(l,r);
                if(g!=null){
                    if(!r.blockedSaid){r.blockedSaid=true;gesture(l,r.nina,KNIFE);speak(l,r,r.nina,"Nina",PinehookTexts.NINA_CLEAT,12);}
                    if(!has(g,"GuardedCleat"))mark(g,"GuardedCleat");SceneFootpaths.face(nina,g.getEyePosition(),30);
                    if(r.ninaClock>=STANDOFF_MAX)giveUp(l,r);
                    return;}
                if(r.ninaClock>=CAST_OFF){for(var p:living(l,r.base))if(sees(p,nina.getEyePosition(),32,.4))cue(p,PinehookTexts.NINA_SLIP_CUE);castOff(l,r);swim(l,r);}}
            case N_SWIM->{
                // The slip made fast again behind her: she comes back up at the cleat.
                if(!r.slipOpen){moveTo(l,r,r.nina,CLEAT_SPOT,180);hide(l,r.nina,false);r.ninaCrisis=N_CLEAT;r.ninaClock=0;r.blockedSaid=false;return;}
                if(r.ninaClock>=SWIM){moveTo(l,r,r.nina,INSIDE_SLIP,180);hide(l,r.nina,false);gesture(l,r.nina,KNIFE);r.ninaCrisis=N_INSIDE;r.ninaClock=0;sound(l,r.base.offset(PinehookSite.GATE),SoundEvents.GENERIC_SPLASH,.8F,1F);}}
            case N_INSIDE->{
                var in=readerInside(l,r);if(in!=null){standoff(l,r,in);return;}
                if(r.lenDead||!r.lenInside){toSafe(l,r);return;}
                if(!r.braced){lenFlees(l,r);toSafe(l,r);return;}
                if(r.attack<0){r.attack=0;route(r,r.nina,.12,BY_LEN);speak(l,r,r.len,"Len",PinehookTexts.LEN_ATTACKED,40);heardLen(l,r);}
                if(++r.attack%60==0){speak(l,r,r.len,"Len",PinehookTexts.LEN_CRY,40);sound(l,r.base.offset(PinehookSite.SAFE),PinehookRegistry.CRASH.get(),1F,.9F);heardLen(l,r);}
                if(r.attack>=ATTACK){lenDies(l,r);toSafe(l,r);}}
            case N_SAFE->{
                var in=readerInside(l,r);if(in!=null){standoff(l,r,in);return;}
                if(r.ninaClock<SAFE_TIME||walking(r,r.nina))return;
                if(!r.envelopeTaken&&PinehookBlock.stage(at(l,r,PinehookSite.SAFE))<2){stage(l,r,PinehookSite.SAFE,2);r.envelopeTaken=true;r.ninaHasEnvelope=true;leave(l,r);}
                else hunt(l,r);}
            case N_STANDOFF->{var near=nearest(l,r,nina.position(),12);if(near!=null)SceneFootpaths.face(nina,near.getEyePosition(),30);if(r.ninaClock>=STANDOFF_MAX)giveUp(l,r);}
            case N_ROWING->{if(!walking(r,r.nina))rowAway(l,r);}
            case N_HUNT->{
                if(!walking(r,r.nina)&&!r.huntSaid){r.huntSaid=true;speak(l,r,r.nina,"Nina",PinehookTexts.NINA_WHERE,16);for(var p:living(l,r.base))if(p.distanceTo(nina)<16)mark(p,"FacedNina");}
                if(r.ninaClock>=STANDOFF_MAX)giveUp(l,r);}
            default->{}
        }
    }
    static void heardLen(ServerLevel l,Run r){var safe=Vec3.atCenterOf(r.base.offset(PinehookSite.SAFE));for(var p:living(l,r.base))if(p.position().distanceTo(safe)<40)mark(p,"HeardLenAttacked");}
    static void castOff(ServerLevel l,Run r){
        if(r.slipOpen)return;stage(l,r,PinehookSite.RELEASE,1);r.slipOpen=true;PinehookSite.slip(l,r.base,true);sound(l,r.base.offset(PinehookSite.GATE),SoundEvents.WOODEN_TRAPDOOR_OPEN,1F,.7F);
        if(r.lenInside&&!r.lenDead)speak(l,r,r.len,"Len",PinehookTexts.LEN_GATE,24);
    }
    static void swim(ServerLevel l,Run r){
        r.ninaCrisis=N_SWIM;r.ninaClock=0;var w=r.walkers.get(r.nina);if(w!=null)w.route.clear();hide(l,r.nina,true);gesture(l,r.nina,0);
        sound(l,r.base.offset(PinehookSite.RELEASE),SoundEvents.GENERIC_SPLASH,.8F,1F);log(r,PinehookSite.RELEASE,"splash");
    }
    /** A reader in her way: she stops, and holds them off. A reader who walks in on the attack has stopped it. */
    static void standoff(ServerLevel l,Run r,ServerPlayer by){
        r.ninaCrisis=N_STANDOFF;r.ninaClock=0;var w=r.walkers.get(r.nina);if(w!=null)w.route.clear();gesture(l,r.nina,KNIFE);
        speak(l,r,r.nina,"Nina",PinehookTexts.NINA_STANDOFF,12);
        var nina=actor(l,r.nina);for(var q:living(l,r.base))if(nina!=null&&q.distanceTo(nina)<12)mark(q,"FacedNina");
        if(r.attack>=0&&!r.lenDead)mark(by,"InterruptedAttack");
    }
    /** Len, not braced in: out of the door as she comes in by the slip, and up to the cabin. */
    static void lenFlees(ServerLevel l,Run r){
        var pos=r.base.offset(PinehookSite.BOATHOUSE_DOOR);var st=l.getBlockState(pos);if(st.getBlock() instanceof DoorBlock d&&!st.getValue(DoorBlock.OPEN))d.setOpen(null,l,st,pos,true);
        r.lenFled=true;r.lenInside=false;var len=actor(l,r.len);
        speak(l,r,r.len,"Len",PinehookTexts.LEN_RUNS,32);route(r,r.len,.16,BOATHOUSE_TO_CABIN);
        for(var p:living(l,r.base))if(len!=null&&sees(p,len.getEyePosition(),32,.4))mark(p,"SawLenRun");
    }
    static void lenDies(ServerLevel l,Run r){
        r.lenDead=true;var w=r.walkers.get(r.len);if(w!=null)w.route.clear();gesture(l,r.len,DOWN);
        decal(l,r,PinehookSite.LEN_BLOOD,Kind.BLOOD,Direction.NORTH);
        var safe=Vec3.atCenterOf(r.base.offset(PinehookSite.SAFE));
        for(var p:living(l,r.base))if(p.position().distanceTo(safe)<40){mark(p,"HeardLenGoQuiet");if(!PinehookSite.inBoathouse(rel(p.position(),r.base)))cue(p,PinehookTexts.LEN_QUIET_CUE);}
    }
    static void toSafe(ServerLevel l,Run r){r.ninaCrisis=N_SAFE;r.ninaClock=0;route(r,r.nina,.1,AT_SAFE);}
    /** With the envelope, out through the slip and into the dark. */
    static void leave(ServerLevel l,Run r){
        r.ninaCrisis=N_GONE;r.ninaGone=true;var nina=actor(l,r.nina);
        for(var p:living(l,r.base))if(nina!=null&&sees(p,nina.getEyePosition(),24,.4)){mark(p,"SawNinaLeave");cue(p,PinehookTexts.NINA_LEAVES_CUE);}
        moveTo(l,r,r.nina,INSIDE_SLIP,0);hide(l,r.nina,true);gesture(l,r.nina,0);sound(l,r.base.offset(PinehookSite.GATE),SoundEvents.GENERIC_SPLASH,.8F,1F);
    }
    /** The safe empty: back up to the cabin to find who has it. */
    static void hunt(ServerLevel l,Run r){r.ninaCrisis=N_HUNT;r.ninaClock=0;r.huntSaid=false;gesture(l,r.nina,KNIFE);moveTo(l,r,r.nina,CLEAT_SPOT,180);route(r,r.nina,.13,DOCK_TO_CABIN);}
    static void giveUp(ServerLevel l,Run r){r.ninaGaveUp=true;r.ninaCrisis=N_DONE;gesture(l,r.nina,0);speak(l,r,r.nina,"Nina",PinehookTexts.NINA_GIVES_UP,14);home(l,r);}
    /** Back to the living room, from wherever she is. */
    static void home(ServerLevel l,Run r){
        var nina=actor(l,r.nina);if(nina==null)return;var at=rel(nina.position(),r.base);
        if(PinehookSite.inCabin(at)){route(r,r.nina,.1,PinehookSite.LIVING);return;}
        if(PinehookSite.inBoathouse(at))moveTo(l,r,r.nina,CLEAT_SPOT,180);
        route(r,r.nina,.1,DOCK_TO_CABIN);
    }
    static void disarm(ServerPlayer p,Run r){
        var l=p.serverLevel();r.ninaDisarmed=true;mark(p,"DisarmedNina");gesture(l,r.nina,0);cue(p,PinehookTexts.KNIFE_GIVEN_CUE);
        if(r.phase==CRISIS&&r.ninaCrisis!=N_DONE&&r.ninaCrisis!=N_GONE){r.ninaCrisis=N_DONE;home(l,r);}
    }
    /** The envelope, handed to her: she has what she came for, and it is gone. */
    static void giveNina(ServerPlayer p,Run r){
        var l=p.serverLevel();take(p,"envelope");r.ninaHasEnvelope=true;r.envelopeTaken=true;r.helped=true;mark(p,"GaveNinaEnvelope");mark(p,"HelpedNina");
        Talk.line(p,"Nina",PinehookTexts.GIVE_ANSWER);Talk.end(p);
        var nina=actor(l,r.nina);boolean fire=nina!=null&&nina.position().distanceTo(Vec3.atCenterOf(r.base.offset(PinehookSite.HEARTH)))<12;
        if(fire){var h=r.base.offset(PinehookSite.HEARTH);l.sendParticles(ParticleTypes.FLAME,h.getX()+.5,h.getY()+.6,h.getZ()+.5,12,.2,.2,.2,.02);}
        for(var q:living(l,r.base))if(nina!=null&&(q==p||sees(q,nina.getEyePosition(),16,.4))){mark(q,"SawNinaBurn");cue(q,fire?PinehookTexts.NINA_BURNS_CUE:PinehookTexts.NINA_TEARS_CUE);}
        gesture(l,r.nina,0);if(r.phase==CRISIS&&r.ninaCrisis!=N_DONE){r.ninaCrisis=N_DONE;home(l,r);}
    }
    static void helpIn(ServerPlayer p,Run r){r.helped=true;mark(p,"HelpedNina");castOff(p.serverLevel(),r);}
    /** Getting hold of her takes two, or Casey beside you once he has owned up; alone, she cuts you and goes past. */
    static void grab(ServerPlayer p,Run r){
        var l=p.serverLevel();var nina=actor(l,r.nina);if(nina==null)return;
        if(p.distanceTo(nina)>REACH){cue(p,"Too far to reach.");return;}
        var helpers=new ArrayList<ServerPlayer>();for(var q:living(l,r.base))if(q!=p&&q.distanceTo(nina)<REACH+1)helpers.add(q);
        var casey=actor(l,r.casey);boolean caseyHelps=r.caseyTurned&&!r.caseyGone&&casey!=null&&!casey.isInvisible()&&casey.distanceTo(nina)<8;
        if(!helpers.isEmpty()||caseyHelps){
            r.ninaHeld=true;r.ninaCrisis=N_DONE;var w=r.walkers.get(r.nina);if(w!=null)w.route.clear();gesture(l,r.nina,HELD);
            mark(p,"HeldNina");cue(p,PinehookTexts.HELD_CUE);for(var q:helpers){mark(q,"HeldNina");cue(q,PinehookTexts.HELD_CUE);}
            speak(l,r,r.nina,"Nina",PinehookTexts.NINA_HELD,12);if(caseyHelps&&helpers.isEmpty())speak(l,r,r.casey,"Casey",PinehookTexts.CASEY_HOLDS,12);
            return;}
        mark(p,"CutByNina");cue(p,PinehookTexts.CUT_CUE);float dmg=Math.min(4F,p.getHealth()-2F);if(dmg>0)p.hurt(l.damageSources().generic(),dmg);
        if(r.ninaCrisis==N_CLEAT&&!r.slipOpen){castOff(l,r);swim(l,r);}
    }

    /** 0.4.368: Jude, asked by Casey to help with the boat, won't. */
    static void judeRefuses(ServerLevel l,Run r){
        var jude=actor(l,r.jude);if(jude==null||r.judeDead||r.judeAcross)return;
        r.judeRefused=true;speak(l,r,r.jude,"Jude",PinehookTexts.JUDE_REFUSES,32);
        for(var p:living(l,r.base))if(p.distanceTo(jude)<32)mark(p,"HeardJudeRefuse");
    }
    /** 0.4.368: whether Len is in the boathouse, alive, and still keeping his safe shut because nobody has faced him with it. */
    static boolean lenGuards(ServerLevel l,Run r){
        if(r.phase!=CRISIS||!r.lenInside||r.lenDead||r.lenConfronted)return false;
        var len=actor(l,r.len);return len!=null&&PinehookSite.inBoathouse(rel(len.position(),r.base));
    }
    static boolean stopAtSafe(ServerPlayer p,Run r){
        var l=p.serverLevel();if(!lenGuards(l,r))return false;
        mark(p,"LenStoppedSafe");cue(p,PinehookTexts.LEN_STOPS_SAFE);var len=actor(l,r.len);if(len!=null)SceneFootpaths.face(len,p.getEyePosition(),30);return true;
    }
    /** 0.4.368: the boat can take Nina away once she has stopped: held, disarmed, given up, or with Len's hold on her gone. */
    static boolean canSendNina(ServerLevel l,Run r){
        if(r.ninaDead||r.ninaGone||r.ninaRowed||r.ninaCrisis==N_ROWING||r.ninaCrisis==N_SWIM||r.ninaCrisis==N_INSIDE||r.ninaCrisis==N_SAFE)return false;
        if(r.boatReady<=0||!boatHere(l,r)||walking(r,r.casey)&&(r.caseyStep==2||r.caseyStep==5))return false;
        return r.ninaHeld||r.ninaDisarmed||r.ninaGaveUp||leverageGone(r);
    }
    static void sendNina(ServerPlayer p,Run r){
        var l=p.serverLevel();if(!canSendNina(l,r)){Talk.close(p);return;}
        Talk.line(p,"Nina",r.ninaHeld?PinehookTexts.BOAT_NINA_HELD:PinehookTexts.BOAT_NINA_FREE);Talk.end(p);
        if(r.ninaHeld){r.ninaHeld=false;for(var q:living(l,r.base))if(has(q,"HeldNina")&&q.distanceTo(p)<12)cue(q,PinehookTexts.BOAT_NINA_LET_GO_CUE);}
        mark(p,"SentNinaAway");gesture(l,r.nina,0);r.ninaCrisis=N_ROWING;var nina=actor(l,r.nina);route(r,r.nina,.1,nina==null?toBoat(l,r):toBoatFrom(l,r,rel(nina.position(),r.base)));
    }
    /** At the boat: away across the lake, and the boat with her. */
    static void rowAway(ServerLevel l,Run r){
        var nina=actor(l,r.nina);r.ninaCrisis=N_GONE;r.ninaGone=true;r.ninaRowed=true;
        for(var p:living(l,r.base))if(nina!=null&&sees(p,nina.getEyePosition(),48,.4)){mark(p,"SawNinaRow");cue(p,PinehookTexts.NINA_ROWS_CUE);}
        boatGone(l,r);hide(l,r.nina,true);
    }
    /** 0.4.368: a reader with the boat hook, in front of her while she has the knife out: she goes down and doesn't get up. */
    static void killNina(ServerPlayer p,Run r){
        var l=p.serverLevel();var nina=actor(l,r.nina);Talk.close(p);
        if(nina==null||r.ninaDead||!carries(p,"hook")||p.distanceTo(nina)>REACH){cue(p,"Too far to reach.");return;}
        r.ninaDead=true;r.ninaCrisis=N_DONE;var w=r.walkers.get(r.nina);if(w!=null)w.route.clear();gesture(l,r.nina,DOWN);
        mark(p,"KilledNina");cue(p,PinehookTexts.HOOK_CUE);sound(l,nina.blockPosition(),SoundEvents.PLAYER_ATTACK_STRONG,1F,.8F);
        for(var q:living(l,r.base))if(q!=p&&sees(q,nina.getEyePosition(),24,.3)){mark(q,"SawNinaDie");cue(q,PinehookTexts.NINA_DIES_CUE);}
    }
    /** 0.4.368: Len's account, undone at first light by a reader who read his envelope. */
    static void exposeAtDawn(ServerPlayer p,Run r){
        var l=p.serverLevel();mark(p,"ChallengedLen");mark(p,"ExposedLen");Talk.line(p,"Len",PinehookTexts.NOT_ALL_ANSWER);Talk.end(p);cue(p,PinehookTexts.EXPOSE_CUE);
        if(r.resolved||!r.family.equals(PROTECTED))return;
        r.exposedAtDawn=true;r.family=EXPOSED;
        for(var q:living(l,r.base))if(q!=p&&q.distanceTo(p)<32)mark(q,"HeardLenExposed");
        var d=LabyrinthData.get(l.getServer());
        for(var id:r.roll){var own=LiteraryVignettes.personal(d,id,PLACE);shared(r,own);LiteraryVignettes.save(d,id,PLACE,own);}
        if(!r.caseyGone)speak(l,r,r.casey,"Casey",PinehookTexts.CASEY_DAWN,40);else if(!r.judeDead&&!r.judeAcross)speak(l,r,r.jude,"Jude",PinehookTexts.JUDE_DAWN,40);
    }

    // ------------------------------------------------------------------------------------------------ 0.4.367, first light
    /** How the weekend comes out, from what actually happened (the proposal's outcome families). */
    static String familyOf(Run r){
        if(r.lenDead)return NINA_FINISHED;
        if(r.judeDead&&!r.caseyTurned&&!open(r))return PERFORMANCE;
        if(r.ninaHasEnvelope)return NINA_FINISHED;
        if(open(r))return EXPOSED;
        if(r.envelopeBurned)return NINA_FINISHED;
        return PROTECTED;
    }
    static void beginDawn(ServerLevel l,Run r){
        r.phase=DAWN;r.dawn=0;
        // Jude, cut and never dressed, never taken across, did not last the night.
        if(r.outcome==WOUNDED&&!r.bandaged&&!r.judeAcross){r.judeDead=true;var w=r.walkers.get(r.jude);if(w!=null)w.route.clear();gesture(l,r.jude,DOWN);
            var jude=actor(l,r.jude);for(var p:living(l,r.base))if(jude!=null&&p.distanceTo(jude)<16){mark(p,"SawJudeDead");cue(p,PinehookTexts.JUDE_DEAD_CUE);}}
        r.family=familyOf(r);
        var d=LabyrinthData.get(l.getServer());
        for(var id:r.roll){var own=LiteraryVignettes.personal(d,id,PLACE);shared(r,own);LiteraryVignettes.save(d,id,PLACE,own);}
        for(var p:living(l,r.base)){if(!has(p,"SawJudeDead"))cue(p,PinehookTexts.DAWN_CUE);mark(p,"HeardDawn");}
        // Len, alive and shut in with nothing across his door, comes up to the cabin.
        if(!r.lenDead&&r.lenInside&&!r.braced&&actor(l,r.len)!=null){var pos=r.base.offset(PinehookSite.BOATHOUSE_DOOR);var st=l.getBlockState(pos);if(st.getBlock() instanceof DoorBlock dd&&!st.getValue(DoorBlock.OPEN))dd.setOpen(null,l,st,pos,true);r.lenInside=false;route(r,r.len,.11,BOATHOUSE_TO_CABIN);}
        switch(r.family){
            case PERFORMANCE->{speak(l,r,r.len,"Len",PinehookTexts.LEN_STORY,40);if(!r.ninaGone)speak(l,r,r.nina,"Nina",PinehookTexts.NINA_STORY,40);}
            case EXPOSED->{if(!r.caseyGone)speak(l,r,r.casey,"Casey",PinehookTexts.CASEY_DAWN,40);else if(!r.judeDead)speak(l,r,r.jude,"Jude",PinehookTexts.JUDE_DAWN,40);}
            case PROTECTED->speak(l,r,r.len,"Len",PinehookTexts.LEN_DAWN,40);
            default->{if(r.lenDead&&r.helped){if(!r.caseyGone)speak(l,r,r.casey,"Casey",PinehookTexts.CASEY_WHO_OPENED,40);else if(!r.judeDead&&!r.judeAcross)speak(l,r,r.jude,"Jude",PinehookTexts.CASEY_WHO_OPENED,40);}}
        }
    }
    /** What everyone shares by morning, written into each record for the account. */
    static void shared(Run r,CompoundTag own){
        own.putString("Family",r.family);
        own.putBoolean("AllLenDead",r.lenDead);own.putBoolean("AllLenFled",r.lenFled);own.putBoolean("AllJudeDead",r.judeDead);own.putBoolean("AllJudeAcross",r.judeAcross);
        own.putBoolean("AllNinaHeld",r.ninaHeld);own.putBoolean("AllNinaDisarmed",r.ninaDisarmed);own.putBoolean("AllNinaGaveUp",r.ninaGaveUp);own.putBoolean("AllNinaGone",r.ninaGone);own.putBoolean("AllNinaEnvelope",r.ninaHasEnvelope);
        own.putBoolean("AllOpen",open(r));own.putBoolean("AllEnvelopeBurned",r.envelopeBurned);own.putBoolean("AllEnvelopeBack",r.envelopeBack);
        own.putBoolean("AllCaseyGone",r.caseyGone);own.putBoolean("AllConfessed",r.confessed);own.putBoolean("AllSunk",r.costumeSunk);own.putBoolean("AllHelped",r.helped);own.putBoolean("AllTurned",r.caseyTurned);
        own.putBoolean("AllNinaDead",r.ninaDead);own.putBoolean("AllNinaRowed",r.ninaRowed);own.putBoolean("AllExposedAtDawn",r.exposedAtDawn);own.putBoolean("AllJudeRefused",r.judeRefused);
    }
    static void dawn(ServerLevel l,Run r,List<ServerPlayer> here){
        r.dawn++;
        if(r.judeDead)gesture(l,r.jude,DOWN);
        if(r.ninaDead)gesture(l,r.nina,DOWN);
        if(!r.resolved&&r.dawn>=DAWN_HOLD)resolveAll(l,r);
    }
    /** Everyone who came this weekend, the absent included: their account. A reader who isn't online gets theirs when they are back. */
    static void resolveAll(ServerLevel l,Run r){
        r.resolved=true;var d=LabyrinthData.get(l.getServer());
        for(var id:r.roll){var p=l.getServer().getPlayerList().getPlayer(id);
            if(p!=null){resolve(p,r.family);continue;}
            var own=LiteraryVignettes.personal(d,id,PLACE);if(own.getBoolean("Completed"))continue;own.putString("OwedFamily",r.family);LiteraryVignettes.save(d,id,PLACE,own);}
    }
    /** One reader's weekend, finished: the Witness source, and their own account from their own record. */
    static void resolve(ServerPlayer p,String family){
        var own=own(p);if(own.getBoolean("Completed"))return;
        own.putString("Family",family);own.putBoolean("Ready",true);own.putBoolean("Completed",true);own.putBoolean("Taken_Ending",true);own.putInt("Beat",own.getInt("Visit"));own.remove("OwedFamily");
        save(p,own);
        WitnessAccount.resolve(p,WitnessAccount.Story.PINEHOOK,family);
        LabyrinthData.get(p.server).setCompleted(PLACE.id(),true);
        LiteraryVignettes.reward(p,PLACE,own,"Ending",PinehookTexts.account(name(p),own));
    }
    /** Back after the weekend ended without them: their account. */
    @SubscribeEvent public static void owed(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;var own=LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);
        if(own.contains("OwedFamily"))resolve(p,own.getString("OwedFamily"));
    }
    /** A reader who drops out leaves the weekend's things behind as they go: logged out, they are no longer on the server for the next pass. */
    @SubscribeEvent public static void droppedOut(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||RUNS.isEmpty())return;var l=p.server.getLevel(NovelRooms.dimension(PLACE));if(l==null)return;
        var mine=runOf(p);for(var r:RUNS.values())if(r==mine||r.present.contains(p.getUUID())){strip(l,r,p);r.present.remove(p.getUUID());}
    }
    /** Whoever leaves the cabin's world leaves the weekend's things behind: the cooler goes back on the porch, the plan in Casey's bag, the
     * costume under the tarp, the tie on the dock. */
    static void leavers(ServerLevel l,Run r,List<ServerPlayer> here){
        var now=new HashSet<UUID>();for(var p:here)now.add(p.getUUID());
        for(var id:r.present)if(!now.contains(id)){var q=l.getServer().getPlayerList().getPlayer(id);if(q!=null){strip(l,r,q);if(r.phase==DAWN&&r.roll.contains(id))resolve(q,r.family);}}
        r.present=now;
    }
    static void strip(ServerLevel l,Run r,ServerPlayer q){
        var inv=q.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){var what=what(inv.getItem(i));if(!THINGS.contains(what))continue;inv.setItem(i,ItemStack.EMPTY);
            switch(what){
                case "cooler"->{if("carried".equals(r.cooler)){set(l,r.base,PinehookSite.COOLER_START,PinehookBlock.of(Kind.COOLER,Direction.SOUTH,0));r.cooler="porch";r.coolerBy=null;}}
                case "plan"->{if(!r.planBurned){stage(l,r,PinehookSite.SUITCASE,0);r.planTaken=false;}}
                case "costume"->{r.costumeTaken=false;stage(l,r,PinehookSite.STERN_WEST,2);}
                case "tie"->{r.tieTaken=false;decal(l,r,PinehookSite.DOCK_TIE,Kind.TIE,Direction.NORTH);}
                case "oars"->{var st=at(l,r,PinehookSite.RACK);stage(l,r,PinehookSite.RACK,PinehookBlock.stage(st)&~1);}
                case "hook"->{var st=at(l,r,PinehookSite.RACK);stage(l,r,PinehookSite.RACK,PinehookBlock.stage(st)&~2);}
                case "paddle"->{r.paddleTaken=false;if(NavigationAids.isClear(at(l,r,PinehookSite.PADDLE)))set(l,r.base,PinehookSite.PADDLE,PinehookBlock.of(Kind.PADDLE,Direction.WEST,0));}
                case "key"->r.keyTaken=false;
                case "envelope"->{r.envelopeTaken=false;stage(l,r,PinehookSite.SAFE,1);}
                default->{}
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the dock, the cooler, the torches, the idle talk
    static void dock(ServerLevel l,Run r,List<ServerPlayer> here){
        if(r.tick%10!=0)return;
        for(var p:here){if(p.isSpectator())continue;var at=rel(p.position(),r.base);
            if(PinehookSite.atDockEnd(at)&&!own(p).getBoolean("WalkedDock")){mark(p,"WalkedDock");cue(p,"The lake is flat and dark to the far shore. The boathouse beside the dock has a padlock on its door and a sign that says to keep out.");}
        }
    }
    /** The cooler is heavy: whoever carries it goes slowly, and it stays in the cabin's world. */
    static void carry(ServerLevel l,Run r,List<ServerPlayer> here){
        if(r.tick%20!=0)return;
        for(var p:here)if(carries(p,"cooler"))p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,30,1,false,false,true));
    }
    static HeldLights.Holder beam(UUID reader){return new HeldLights.Holder("pinehook",reader);}
    static void torches(ServerLevel l,Run r,List<ServerPlayer> here){
        if(r.tick%2!=0)return;
        var lit=new HashSet<UUID>();
        for(var p:here){
            if(p.isSpectator()||!holdingLitTorch(p))continue;
            var eye=p.getEyePosition();var hit=l.clip(new net.minecraft.world.level.ClipContext(eye,eye.add(p.getLookAngle().scale(8)),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
            // 0.4.830: in the open cell nearest to what it strikes: it took the place of the grass, and of the lake's water, and left air there.
            var cell=HeldLights.back(l,eye,hit.getLocation(),.6);
            if(cell!=null&&HeldLights.hang(l,beam(p.getUUID()),cell,12))lit.add(p.getUUID());
        }
        for(var id:r.torches)if(!lit.contains(id))HeldLights.out(l.getServer(),beam(id));
        r.torches.clear();r.torches.addAll(lit);
    }
    static void idle(ServerLevel l,Run r,List<ServerPlayer> here){
        if(r.phase!=EVENING||r.tick%400!=200)return;
        int n=(int)(r.tick/400);
        switch(n%3){
            case 0->{var lines=PinehookTexts.CASEY_IDLE;speak(l,r,r.casey,"Casey",lines[n%lines.length],12);}
            case 1->{var lines=PinehookTexts.JUDE_IDLE;speak(l,r,r.jude,"Jude",lines[n%lines.length],12);}
            default->{if(!r.ninaQuiet){var lines=PinehookTexts.NINA_IDLE;speak(l,r,r.nina,"Nina",lines[n%lines.length],12);}}
        }
    }
    static void stopMusic(ServerLevel l,Run r){
        r.music=false;
        for(var p:readers(l,r.base))p.connection.send(new ClientboundStopSoundPacket(null,SoundSource.RECORDS));
    }

    // ------------------------------------------------------------------------------------------------ talking to the cast
    public static void talk(ServerPlayer p,LiteraryActor a){
        var r=runOf(p);if(r==null||p.isSpectator()||a.isInvisible())return;var id=a.getUUID();
        if(id.equals(r.casey))casey(p,r);
        else if(id.equals(r.jude))jude(p,r,a);
        else if(id.equals(r.nina))nina(p,r);
        else if(id.equals(r.len))len(p,r);
    }
    static void casey(ServerPlayer p,Run r){
        if(r.phase==NIGHT||r.phase==CRISIS){caseyNight(p,r);return;}
        if(r.phase==DAWN){caseyDawn(p,r);return;}
        if(!own(p).contains("Part")&&r.phase<SCARE){offerParts(p,r.phase>=EVENING?PinehookTexts.GREET_LATE:PinehookTexts.GREET);return;}
        conversation(p,"Casey");Talk.line(p,"Casey",PinehookTexts.CASEY_TALK);
        var replies=new ArrayList<Talk.Reply>();
        if(r.phase<SCARE&&!own(p).getBoolean("PredictedPower"))replies.add(Talk.reply(PinehookTexts.POWER_ASK,q->{mark(q,"PredictedPower");Talk.line(q,"Casey",PinehookTexts.POWER_ANSWER);Talk.end(q);}));
        if(r.unmasked&&r.phase<=SHED){
            if(!own(p).getBoolean("AskedToldUs"))replies.add(Talk.reply(PinehookTexts.AWK_TOLD,q->{mark(q,"AskedToldUs");Talk.line(q,"Casey",PinehookTexts.AWK_TOLD_ANSWER);Talk.end(q);}));
            if(!own(p).getBoolean("AskedPower"))replies.add(Talk.reply(PinehookTexts.AWK_POWER,q->{mark(q,"AskedPower");Talk.line(q,"Casey",PinehookTexts.AWK_POWER_ANSWER);Talk.end(q);}));
            if(!own(p).getBoolean("PraisedBit"))replies.add(Talk.reply(PinehookTexts.AWK_GOOD,q->{mark(q,"PraisedBit");Talk.line(q,"Casey",PinehookTexts.AWK_GOOD_ANSWER);Talk.end(q);}));
        }
        replies.add(Talk.act("Leave him to it.",Talk::close));Talk.ask(p,replies);
    }
    static void jude(ServerPlayer p,Run r,LiteraryActor a){
        if(r.judeDead){cue(p,PinehookTexts.JUDE_DEAD_LOOK);return;}
        if(r.phase==NIGHT||r.phase==CRISIS){judeNight(p,r);return;}
        if(r.phase==DAWN){conversation(p,"Jude");Talk.line(p,"Jude",PinehookTexts.JUDE_DAWN_TALK);Talk.end(p);return;}
        if(r.phase==SCARE&&!r.unmasked&&!a.isInvisible()){
            if(p.distanceTo(a)>3.5){cue(p,"Too far to reach.");return;}
            Talk.begin(p,TALK,"The figure");Talk.line(p,"","A rubber face a hand's width from yours. It doesn't move.");
            Talk.ask(p,Talk.act("Pull the mask off.",q->{Talk.close(q);var rr=runOf(q);if(rr!=null)unmask(q,rr);}),Talk.act("Back away.",Talk::close));return;}
        if(r.phase>=TURN&&r.outcome==WOUNDED){
            conversation(p,"Jude");Talk.line(p,"Jude",r.bandaged?PinehookTexts.JUDE_BANDAGED:PinehookTexts.JUDE_HURT);Talk.end(p);mark(p,"HeardJudeHurt");return;}
        conversation(p,"Jude");Talk.line(p,"Jude",PinehookTexts.JUDE_TALK);
        var replies=new ArrayList<Talk.Reply>();
        if(!own(p).getBoolean("AskedJude")&&!own(p).getBoolean("MockedJude")){
            replies.add(Talk.reply(PinehookTexts.JUDE_ASK,q->{mark(q,"AskedJude");Talk.line(q,"Jude",PinehookTexts.JUDE_ASK_ANSWER);Talk.end(q);}));
            replies.add(Talk.reply(PinehookTexts.JUDE_MOCK,q->{mark(q,"MockedJude");Talk.line(q,"Jude",PinehookTexts.JUDE_MOCK_ANSWER);Talk.end(q);}));
        }
        if(own(p).getBoolean("KeptSecret")||own(p).getBoolean("Objected")||r.unmasked)if(!own(p).getBoolean("AskedOwner"))replies.add(Talk.reply(PinehookTexts.JUDE_OWNER,q->{mark(q,"AskedOwner");Talk.line(q,"Jude",PinehookTexts.JUDE_OWNER_ANSWER);Talk.end(q);}));
        replies.add(Talk.act("Leave him be.",Talk::close));Talk.ask(p,replies);
    }
    static void nina(ServerPlayer p,Run r){
        if(r.ninaDead){cue(p,PinehookTexts.NINA_DEAD_LOOK);return;}
        if(r.phase==NIGHT){ninaNight(p,r);return;}
        if(r.phase==CRISIS){ninaCrisisTalk(p,r);return;}
        if(r.phase==DAWN){ninaDawn(p,r);return;}
        conversation(p,"Nina");Talk.line(p,"Nina",r.ninaQuiet&&r.phase==EVENING?"…":PinehookTexts.NINA_TALK);
        var replies=new ArrayList<Talk.Reply>();
        if(r.phase==EVENING&&!own(p).getBoolean("SatWithNina"))replies.add(Talk.act(PinehookTexts.NINA_SIT,q->{mark(q,"SatWithNina");Talk.line(q,"Nina",PinehookTexts.NINA_SIT_ANSWER);Talk.end(q);}));
        if(!r.lenHere&&!own(p).getBoolean("AskedNinaBefore"))replies.add(Talk.reply(PinehookTexts.NINA_HOW,q->{mark(q,"AskedNinaBefore");Talk.line(q,"Nina",PinehookTexts.NINA_HOW_ANSWER);Talk.end(q);}));
        if(own(p).getBoolean("SawNinaQuiet")&&!own(p).getBoolean("AskedNina"))replies.add(Talk.reply(PinehookTexts.NINA_LEN,q->{mark(q,"AskedNina");Talk.line(q,"Nina",PinehookTexts.NINA_LEN_ANSWER);Talk.end(q);}));
        replies.add(Talk.act("Leave her be.",Talk::close));Talk.ask(p,replies);
    }
    static void len(ServerPlayer p,Run r){
        if(r.lenDead){cue(p,PinehookTexts.LEN_DEAD_LOOK);return;}
        if(r.lenInside&&PinehookSite.inBoathouse(rel(p.position(),r.base))){lenInsideTalk(p,r);return;}
        if(r.lenInside){lenDoor(p,r);return;}
        if(r.phase>=CRISIS){lenAfter(p,r);return;}
        conversation(p,"Len");Talk.line(p,"Len",PinehookTexts.LEN_TALK);
        var replies=new ArrayList<Talk.Reply>();
        if(!own(p).getBoolean("TookLenSeriously")&&!own(p).getBoolean("DismissedLen")){
            replies.add(Talk.reply(PinehookTexts.LEN_SERIOUS,q->{mark(q,"TookLenSeriously");Talk.line(q,"Len",PinehookTexts.LEN_SERIOUS_ANSWER);Talk.end(q);}));
            replies.add(Talk.reply(PinehookTexts.LEN_DISMISS,q->{mark(q,"DismissedLen");Talk.line(q,"Len",PinehookTexts.LEN_DISMISS_ANSWER);Talk.end(q);}));
        }
        replies.add(Talk.act("Leave him be.",Talk::close));Talk.ask(p,replies);
    }

    // ------------------------------------------------------------------------------------------------ 0.4.365, talking in the night
    static boolean has(ServerPlayer p,String key){return own(p).getBoolean(key);}
    static void judeNight(ServerPlayer p,Run r){
        var l=p.serverLevel();var jude=actor(l,r.jude);var casey=actor(l,r.casey);
        boolean caseyNear=jude!=null&&casey!=null&&casey.distanceTo(jude)<8;
        if(r.outcome!=PREVENTED&&caseyNear&&!r.hushed){
            conversation(p,"Jude");Talk.line(p,"Jude",PinehookTexts.JUDE_CUT);Talk.line(p,"Casey",PinehookTexts.CASEY_OVER);
            Talk.ask(p,Talk.reply(PinehookTexts.HUSH,q->{var rr=runOf(q);if(rr!=null)rr.hushed=true;mark(q,"CaseyHushed");Talk.line(q,"Casey",PinehookTexts.HUSH_ANSWER);Talk.end(q);}),Talk.act("Leave him be.",Talk::close));
            return;
        }
        conversation(p,"Jude");
        Talk.line(p,"Jude",switch(r.outcome){case WITNESSED->PinehookTexts.JUDE_NIGHT_WITNESSED;case PREVENTED->PinehookTexts.JUDE_NIGHT_PREVENTED;default->r.bandaged?PinehookTexts.JUDE_BANDAGED:PinehookTexts.JUDE_NIGHT_WOUNDED;});
        var replies=new ArrayList<Talk.Reply>();
        if(!has(p,"HeardJudeAccount"))replies.add(Talk.reply(r.outcome==PREVENTED?PinehookTexts.JUDE_Q_WHO_PREVENTED:PinehookTexts.JUDE_Q_WHO,q->{mark(q,"HeardJudeAccount");var rr=runOf(q);
            Talk.line(q,"Jude",rr==null||rr.outcome==WOUNDED?PinehookTexts.JUDE_WHO_WOUNDED:rr.outcome==WITNESSED?PinehookTexts.JUDE_WHO_WITNESSED:PinehookTexts.JUDE_WHO_PREVENTED);Talk.end(q);}));
        if(!has(p,"StrapMismatch")&&(has(p,"FoundElastic")||carries(p,"elastic")))replies.add(Talk.reply(PinehookTexts.JUDE_Q_STRAP,q->{mark(q,"StrapMismatch");Talk.line(q,"Jude",PinehookTexts.JUDE_STRAP);Talk.line(q,"",PinehookTexts.STRAP_CUE);Talk.end(q);}));
        if(!has(p,"HeardCaseyToldNina"))replies.add(Talk.reply(PinehookTexts.JUDE_Q_KNEW,q->{Talk.line(q,"Jude",PinehookTexts.JUDE_KNEW);var rr=runOf(q);var c=rr==null?null:actor(q.serverLevel(),rr.casey);
            if(c!=null&&c.distanceTo(q)<10){Talk.line(q,"Casey",PinehookTexts.CASEY_TOLD);mark(q,"HeardCaseyToldNina");}Talk.end(q);}));
        if(!has(p,"HeardJudeSawNina"))replies.add(Talk.reply(PinehookTexts.JUDE_Q_BOAT,q->{mark(q,"HeardJudeSawNina");Talk.line(q,"Jude",PinehookTexts.JUDE_BOAT);Talk.end(q);}));
        // 0.4.367: in the crisis, he asks someone to stay, and tells whoever does who it was; with the boat ready, Casey can row him across.
        if(r.phase==CRISIS&&!has(p,"StayedWithJude"))replies.add(Talk.reply(PinehookTexts.Q_STAY,q->{var rr=runOf(q);mark(q,"StayedWithJude");int o=rr==null?WOUNDED:rr.outcome;if(o!=PREVENTED)mark(q,"HeardJudeName");
            Talk.line(q,"Jude",o==WITNESSED?PinehookTexts.STAY_WITNESSED:o==PREVENTED?PinehookTexts.STAY_PREVENTED:PinehookTexts.STAY_WOUNDED);Talk.end(q);}));
        if(canCross(l,r))replies.add(Talk.reply(PinehookTexts.Q_ACROSS,q->{var rr=runOf(q);if(rr==null||!canCross(q.serverLevel(),rr)){Talk.close(q);return;}Talk.line(q,"Jude",PinehookTexts.ACROSS_ANSWER);Talk.line(q,"Casey",PinehookTexts.CASEY_TAKES_JUDE);Talk.end(q);sendAcross(q,rr);}));
        replies.add(Talk.act("Leave him be.",Talk::close));Talk.ask(p,replies);
    }
    /** What the reader knows that Casey could be told. */
    static boolean knows(ServerPlayer p,Run r,PinehookTexts.Tell t){return switch(t){
        case PRINTS->has(p,"SawWetPrints")||has(p,"SawBeachPrints");
        case BLOOD->has(p,"SawDockBlood")||has(p,"SawShedBlood");
        case PLAN->has(p,"ReadPlan")&&r.figureCrossed;
        case STRAP->has(p,"StrapMismatch");
        case COSTUME->has(p,"FoundCostume");
        case TAPE->has(p,"TapeNina");
        case TIMELINE->has(p,"Timeline");
        case ENVELOPE->has(p,"ReadEnvelope");
    };}
    static void caseyNight(ServerPlayer p,Run r){
        if(carries(p,"plan")&&!r.caseyTurned&&!has(p,"CaseyAskedPlan")){
            mark(p,"CaseyAskedPlan");conversation(p,"Casey");Talk.line(p,"Casey",PinehookTexts.CASEY_WANTS_PLAN);
            Talk.ask(p,Talk.reply(PinehookTexts.GIVE_PLAN,q->{var rr=runOf(q);if(rr==null)return;take(q,"plan");rr.planTaken=false;rr.caseyHasPlan=true;mark(q,"GavePlanBack");Talk.line(q,"Casey",PinehookTexts.CASEY_GOT_PLAN);Talk.end(q);
                    rr.burnStep=2;route(rr,rr.casey,.11,KITCHEN_TO_HEARTH);}),
                Talk.reply(PinehookTexts.KEEP_PLAN,q->{Talk.line(q,"Casey","Please.");Talk.end(q);}));
            return;
        }
        conversation(p,"Casey");
        Talk.line(p,"Casey",r.caseyTurned?PinehookTexts.CASEY_NIGHT_TURNED:switch(r.outcome){case WITNESSED->PinehookTexts.CASEY_NIGHT_WITNESSED;case PREVENTED->PinehookTexts.CASEY_NIGHT_PREVENTED;default->PinehookTexts.CASEY_NIGHT_WOUNDED;});
        var replies=new ArrayList<Talk.Reply>();
        if(!has(p,"AskedCaseyWho"))replies.add(Talk.reply(PinehookTexts.CASEY_Q_WHO,q->{mark(q,"AskedCaseyWho");mark(q,"HeardCaseyToldNina");Talk.line(q,"Casey",PinehookTexts.CASEY_WHO);Talk.end(q);}));
        if(!has(p,"AskedCaseyPlan")||r.caseyTurned&&!has(p,"KnowsPlanWhere")&&!r.planBurned&&!r.planTaken)replies.add(Talk.reply(PinehookTexts.CASEY_Q_PLAN,q->{mark(q,"AskedCaseyPlan");var rr=runOf(q);
            if(rr!=null&&rr.caseyTurned&&!rr.planBurned){mark(q,"KnowsPlanWhere");Talk.line(q,"Casey",PinehookTexts.CASEY_PLAN_YES);}else Talk.line(q,"Casey",PinehookTexts.CASEY_PLAN_NO);Talk.end(q);}));
        for(var tell:PinehookTexts.Tell.values()){int bit=1<<tell.ordinal();
            if((r.caseyKnows&bit)!=0||!knows(p,r,tell))continue;
            replies.add(Talk.reply(tell.line,q->{var rr=runOf(q);if(rr==null)return;rr.caseyKnows|=bit;mark(q,"Told"+tell.name());Talk.line(q,"Casey",tell.answer);
                if(!rr.caseyTurned&&(Integer.bitCount(rr.caseyKnows)>=2||rr.outcome==WITNESSED)){turn(q,rr);}
                Talk.end(q);}));
        }
        replies.add(Talk.act("Leave him to it.",Talk::close));Talk.ask(p,replies);
    }
    /** Casey stops calling it a bit. */
    static void turn(ServerPlayer p,Run r){
        var l=p.serverLevel();r.caseyTurned=true;r.turnedAt=r.tick;mark(p,"TurnedCasey");Talk.line(p,"Casey",PinehookTexts.CASEY_TURNS);
        var casey=actor(l,r.casey);
        for(var q:living(l,r.base))if(casey!=null&&q.distanceTo(casey)<16)mark(q,"HeardCaseyTurn");
        if(casey!=null){casey.say(PinehookTexts.CASEY_TURNS);casey.speaks(PinehookTexts.CASEY_TURNS);}
        if(r.burnStep==1){var w=r.walkers.get(r.casey);if(w!=null)w.route.clear();r.burnStep=4;}
    }
    static void ninaNight(ServerPlayer p,Run r){
        conversation(p,"Nina");Talk.line(p,"Nina",r.outcome==PREVENTED?PinehookTexts.NINA_NIGHT_PREVENTED:PinehookTexts.NINA_NIGHT_WOUNDED);
        var replies=new ArrayList<Talk.Reply>();
        if(!has(p,"NinaDenied"))replies.add(Talk.reply(PinehookTexts.NINA_Q_OUT,q->{mark(q,"NinaDenied");Talk.line(q,"Nina",PinehookTexts.NINA_OUT);Talk.end(q);}));
        if(!has(p,"ConfrontedNina")&&(has(p,"SawWetPrints")||has(p,"TapeNina")))replies.add(Talk.reply(PinehookTexts.NINA_Q_WET,q->{mark(q,"ConfrontedNina");Talk.line(q,"Nina",PinehookTexts.NINA_WET);Talk.end(q);}));
        if(!has(p,"AskedNinaBoathouse")&&has(p,"HeardJudeSawNina"))replies.add(Talk.reply(PinehookTexts.NINA_Q_BOAT,q->{mark(q,"AskedNinaBoathouse");Talk.line(q,"Nina",PinehookTexts.NINA_BOAT);Talk.end(q);}));
        if(!r.ninaDisarmed&&!r.ninaHasEnvelope&&(has(p,"ReadEnvelope")||has(p,"BurnedEnvelope")||open(r)))ninaDeal(p,r,replies);
        replies.add(Talk.act("Leave her be.",Talk::close));Talk.ask(p,replies);
    }
    /** 0.4.367: what can be said to Nina once Len's envelope is known about: why; the envelope itself; that it is ash, or out in the open;
     * the knife, which she gives up only once Len's hold on her is gone. */
    static void ninaDeal(ServerPlayer p,Run r,List<Talk.Reply> replies){
        if(!has(p,"AskedNinaWhy"))replies.add(Talk.reply(PinehookTexts.Q_WHY,q->{mark(q,"AskedNinaWhy");Talk.line(q,"Nina",PinehookTexts.WHY);Talk.end(q);}));
        if(carries(p,"envelope"))replies.add(Talk.reply(PinehookTexts.Q_GIVE,q->{var rr=runOf(q);if(rr!=null)giveNina(q,rr);}));
        if(has(p,"BurnedEnvelope"))replies.add(Talk.reply(PinehookTexts.Q_BURNED,q->{var rr=runOf(q);if(rr==null)return;mark(q,"ToldNinaBurned");Talk.line(q,"Nina",PinehookTexts.BURNED_ANSWER);Talk.end(q);disarm(q,rr);}));
        else if(open(r)&&(has(p,"ReadEnvelope")||has(p,"ToldENVELOPE")))replies.add(Talk.reply(PinehookTexts.Q_OPEN,q->{var rr=runOf(q);if(rr==null)return;mark(q,"ToldNinaOpen");Talk.line(q,"Nina",PinehookTexts.OPEN_ANSWER);Talk.end(q);disarm(q,rr);}));
        replies.add(Talk.reply(PinehookTexts.Q_KNIFE,q->{var rr=runOf(q);if(rr==null)return;if(leverageGone(rr)){Talk.line(q,"Nina",PinehookTexts.KNIFE_YES);Talk.end(q);disarm(q,rr);}else{Talk.line(q,"Nina",PinehookTexts.KNIFE_NO);Talk.end(q);}}));
    }
    /** 0.4.367: Nina in the crisis, met on her way, at the cleat, inside, or hunting the cabin; and after. */
    static void ninaCrisisTalk(ServerPlayer p,Run r){
        var l=p.serverLevel();var nina=actor(l,r.nina);if(nina==null)return;
        boolean active=r.ninaCrisis>=N_GOING&&r.ninaCrisis<=N_HUNT&&r.ninaCrisis!=N_SWIM&&!(r.ninaCrisis==N_INSIDE&&r.attack<0);
        var replies=new ArrayList<Talk.Reply>();
        if(!active){conversation(p,"Nina");Talk.line(p,"Nina",r.ninaHeld?PinehookTexts.NINA_HELD_TALK:r.ninaDisarmed||r.ninaHasEnvelope?PinehookTexts.NINA_DISARMED_TALK:r.ninaGaveUp?PinehookTexts.NINA_GAVE_UP_TALK:PinehookTexts.NINA_NIGHT_WOUNDED);
            if(!has(p,"AskedNinaWhy"))replies.add(Talk.reply(PinehookTexts.Q_WHY,q->{mark(q,"AskedNinaWhy");Talk.line(q,"Nina",PinehookTexts.WHY);Talk.end(q);}));
            if(canSendNina(l,r))replies.add(Talk.reply(PinehookTexts.Q_BOAT_NINA,q->{var rr=runOf(q);if(rr!=null)sendNina(q,rr);}));
            replies.add(Talk.act("Leave her be.",Talk::close));Talk.ask(p,replies);return;}
        if(p.distanceTo(nina)>REACH+2){cue(p,"Too far to reach.");return;}
        conversation(p,"Nina");
        Talk.line(p,"Nina",switch(r.ninaCrisis){case N_CLEAT->PinehookTexts.NINA_CLEAT;case N_HUNT->PinehookTexts.NINA_WHERE;case N_STANDOFF,N_INSIDE,N_SAFE->PinehookTexts.NINA_STANDOFF;default->PinehookTexts.NINA_GOING;});
        mark(p,"FacedNina");
        ninaDeal(p,r,replies);
        if(r.ninaCrisis==N_GOING||r.ninaCrisis==N_CLEAT)replies.add(Talk.reply(PinehookTexts.Q_HELP,q->{var rr=runOf(q);if(rr==null)return;Talk.line(q,"Nina",PinehookTexts.HELP_ANSWER);Talk.end(q);helpIn(q,rr);}));
        if(canSendNina(l,r))replies.add(Talk.reply(PinehookTexts.Q_BOAT_NINA,q->{var rr=runOf(q);if(rr!=null)sendNina(q,rr);}));
        replies.add(Talk.act(PinehookTexts.Q_HOLD,q->{Talk.close(q);var rr=runOf(q);if(rr!=null)grab(q,rr);}));
        if(carries(p,"hook"))replies.add(Talk.act(PinehookTexts.Q_HOOK,q->{var rr=runOf(q);if(rr!=null)killNina(q,rr);else Talk.close(q);}));
        replies.add(Talk.act("Let her be.",Talk::close));Talk.ask(p,replies);
    }
    /** 0.4.367: Nina at first light. */
    static void ninaDawn(ServerPlayer p,Run r){
        conversation(p,"Nina");boolean story=r.family.equals(PERFORMANCE);
        Talk.line(p,"Nina",story?PinehookTexts.NINA_STORY:r.ninaHeld?PinehookTexts.NINA_HELD_TALK:PinehookTexts.NINA_DAWN_TALK);
        var replies=new ArrayList<Talk.Reply>();if(story)storyReplies(p,r,replies,"Nina");
        if(!has(p,"AskedNinaWhy"))replies.add(Talk.reply(PinehookTexts.Q_WHY,q->{mark(q,"AskedNinaWhy");Talk.line(q,"Nina",PinehookTexts.WHY);Talk.end(q);}));
        replies.add(Talk.act("Leave her be.",Talk::close));Talk.ask(p,replies);
    }
    /** Whether a reader has seen enough to say the mask is not the whole story. */
    static boolean evidence(ServerPlayer p){for(var k:List.of("Timeline","ReadEnvelope","TapeNina","WitnessedAttack","StrapMismatch","HeardJudeName","FoundCostume","ReadPlan","SawWetPrints"))if(has(p,k))return true;return false;}
    /** The performance as the story: challenge it with what you saw, or go along with it. */
    static void storyReplies(ServerPlayer p,Run r,List<Talk.Reply> replies,String who){
        if(has(p,"ChallengedStory")||has(p,"ToldTheStory"))return;
        if(evidence(p))replies.add(Talk.reply(PinehookTexts.Q_CHALLENGE,q->{mark(q,"ChallengedStory");Talk.line(q,who,PinehookTexts.CHALLENGE_ANSWER);Talk.end(q);}));
        replies.add(Talk.reply(PinehookTexts.Q_AGREE,q->{mark(q,"ToldTheStory");Talk.line(q,who,PinehookTexts.AGREE_ANSWER);Talk.end(q);}));
    }
    /** 0.4.367: Casey at first light. */
    static void caseyDawn(ServerPlayer p,Run r){
        conversation(p,"Casey");
        Talk.line(p,"Casey",switch(r.family){case EXPOSED->PinehookTexts.CASEY_DAWN;case PERFORMANCE->PinehookTexts.CASEY_DAWN_PERFORMANCE;case PROTECTED->PinehookTexts.CASEY_DAWN_PROTECTED;default->r.lenDead&&r.helped?PinehookTexts.CASEY_WHO_OPENED:PinehookTexts.CASEY_DAWN_NINA;});
        var replies=new ArrayList<Talk.Reply>();
        if(r.family.equals(NINA_FINISHED)&&r.lenDead&&has(p,"HelpedNina")&&!has(p,"Admitted"))replies.add(Talk.reply(PinehookTexts.Q_ADMIT,q->{mark(q,"Admitted");Talk.line(q,"Casey",PinehookTexts.ADMIT_ANSWER);Talk.end(q);}));
        if(PinehookTexts.Part.FAN.name().equals(own(p).getString("Part"))&&!has(p,"AdmittedTheory"))replies.add(Talk.reply(PinehookTexts.Q_THEORY,q->{mark(q,"AdmittedTheory");Talk.line(q,"Casey",PinehookTexts.THEORY_ANSWER);Talk.end(q);}));
        replies.add(Talk.act("Leave him to it.",Talk::close));Talk.ask(p,replies);
    }
    /** 0.4.367: Len, out of his boathouse: wanting his envelope; at first light, telling it his way. */
    static void lenAfter(ServerPlayer p,Run r){
        boolean env=carries(p,"envelope")&&!r.envelopeBack;
        conversation(p,"Len");
        Talk.line(p,"Len",env?PinehookTexts.LEN_WANTS:r.phase==DAWN?switch(r.family){case PERFORMANCE->PinehookTexts.LEN_STORY;case PROTECTED->PinehookTexts.LEN_DAWN;case EXPOSED->PinehookTexts.LEN_DAWN_EXPOSED;default->PinehookTexts.LEN_DAWN_NINA;}:PinehookTexts.LEN_AFTER);
        var replies=new ArrayList<Talk.Reply>();
        if(env){replies.add(Talk.reply(PinehookTexts.Q_GIVE_LEN,q->{var rr=runOf(q);if(rr==null||!carries(q,"envelope"))return;take(q,"envelope");rr.envelopeBack=true;mark(q,"GaveLenEnvelope");Talk.line(q,"Len",PinehookTexts.GIVE_LEN_ANSWER);Talk.end(q);}));
            if(!has(p,"RefusedLen"))replies.add(Talk.reply(PinehookTexts.Q_REFUSE_LEN,q->{mark(q,"RefusedLen");Talk.line(q,"Len",PinehookTexts.REFUSE_LEN_ANSWER);Talk.end(q);}));}
        if(r.phase==DAWN&&r.family.equals(PROTECTED)&&has(p,"ReadEnvelope")&&!has(p,"ChallengedLen"))replies.add(Talk.reply(PinehookTexts.Q_NOT_ALL,q->{var rr=runOf(q);if(rr!=null)exposeAtDawn(q,rr);else Talk.close(q);}));
        if(r.phase==DAWN&&r.family.equals(PERFORMANCE))storyReplies(p,r,replies,"Len");
        replies.add(Talk.act("Leave him be.",Talk::close));Talk.ask(p,replies);
    }
    /** Len, talking through his boathouse door. */
    static void lenDoor(ServerPlayer p,Run r){
        if(r.braced&&!has(p,"AnsweredBrace")){
            conversation(p,"Len, through the door");Talk.line(p,"Len",PinehookTexts.LEN_BRACED);
            Talk.ask(p,Talk.reply(PinehookTexts.BRACE_KEEP_OUT,q->{mark(q,"AnsweredBrace");mark(q,"BracedForLen");Talk.line(q,"Len",PinehookTexts.LEN_KEEP_OUT);Talk.end(q);}),
                Talk.reply(PinehookTexts.BRACE_KEEP_IN,q->{mark(q,"AnsweredBrace");mark(q,"BracedAgainstLen");Talk.line(q,"Len",PinehookTexts.LEN_KEEP_IN);Talk.end(q);}));
            return;
        }
        conversation(p,"Len, through the door");Talk.line(p,"Len",PinehookTexts.LEN_DOOR);
        var replies=new ArrayList<Talk.Reply>();
        replies.add(Talk.reply(PinehookTexts.LEN_Q_IN,q->{Talk.line(q,"Len",PinehookTexts.LEN_IN);Talk.end(q);}));
        if(!has(p,"AskedLenWho"))replies.add(Talk.reply(PinehookTexts.LEN_Q_WHO,q->{mark(q,"AskedLenWho");Talk.line(q,"Len",PinehookTexts.LEN_WHO);Talk.end(q);}));
        if(!has(p,"LenSlipped")&&(has(p,"SawWetPrints")||has(p,"SawBeachPrints")))replies.add(Talk.reply(PinehookTexts.LEN_Q_PRINTS,q->{mark(q,"LenSlipped");Talk.line(q,"Len",PinehookTexts.LEN_PRINTS);Talk.line(q,"Len",PinehookTexts.LEN_SLIP);Talk.end(q);}));
        if(!has(p,"AskedLenSafe")&&has(p,"SawSafe"))replies.add(Talk.reply(PinehookTexts.LEN_Q_SAFE,q->{mark(q,"AskedLenSafe");Talk.line(q,"Len",PinehookTexts.LEN_SAFE);Talk.end(q);}));
        if(!has(p,"WatchLen"))replies.add(Talk.reply(PinehookTexts.LEN_Q_WATCH,q->{mark(q,"WatchLen");Talk.line(q,"Len",PinehookTexts.LEN_WATCH);Talk.end(q);}));
        replies.add(Talk.act("Leave him be.",Talk::close));Talk.ask(p,replies);
    }
    /** Len, with a reader inside the boathouse with him. */
    static void lenInsideTalk(ServerPlayer p,Run r){
        conversation(p,"Len");Talk.line(p,"Len",PinehookTexts.LEN_INSIDE);
        var replies=new ArrayList<Talk.Reply>();
        if(!has(p,"AskedLenHelp"))replies.add(Talk.reply(PinehookTexts.LEN_Q_HELP,q->{mark(q,"AskedLenHelp");Talk.line(q,"Len",PinehookTexts.LEN_HELP);Talk.end(q);}));
        if(!has(p,"AskedLenSafe"))replies.add(Talk.reply(PinehookTexts.LEN_Q_SAFE,q->{mark(q,"AskedLenSafe");Talk.line(q,"Len",PinehookTexts.LEN_SAFE);Talk.end(q);}));
        if(!has(p,"KnowsSafeKey")&&(has(p,"LenSlipped")||has(p,"Timeline")||r.caseyTurned))replies.add(Talk.reply(PinehookTexts.LEN_Q_OPEN,q->{mark(q,"KnowsSafeKey");var rr=runOf(q);if(rr!=null)rr.lenConfronted=true;Talk.line(q,"Len",PinehookTexts.LEN_OPEN);Talk.end(q);}));
        else if(r.phase==CRISIS&&!r.lenConfronted&&(has(p,"FacedNina")||has(p,"SawNinaGo")||has(p,"HeardJudeName")||has(p,"ReadEnvelope")||has(p,"HeardConfession")))
            replies.add(Talk.reply(PinehookTexts.Q_CONFRONT_LEN,q->{var rr=runOf(q);if(rr!=null)rr.lenConfronted=true;mark(q,"ConfrontedLen");mark(q,"KnowsSafeKey");Talk.line(q,"Len",PinehookTexts.CONFRONT_LEN_ANSWER);Talk.end(q);}));
        replies.add(Talk.act("Leave him be.",Talk::close));Talk.ask(p,replies);
    }
    /** A knock on the boathouse's iron door: Len answers through it, once he is inside. */
    @SubscribeEvent public static void knock(PlayerInteractEvent.RightClickBlock e){
        if(e.getLevel().isClientSide()||e.getHand()!=InteractionHand.MAIN_HAND||!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator())return;
        var r=runOf(p);if(r==null)return;var rel=e.getPos().subtract(r.base);
        if(rel.equals(PinehookSite.BENCH)||rel.equals(PinehookSite.BENCH.north())){if(benchKey(p,r)){e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);}return;}
        if(!rel.equals(PinehookSite.BOATHOUSE_DOOR)&&!rel.equals(PinehookSite.BOATHOUSE_DOOR.above()))return;
        e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
        knockAt(p,r);
    }
    public static void knockAt(ServerPlayer p,Run r){
        sound(p.serverLevel(),r.base.offset(PinehookSite.BOATHOUSE_DOOR),PinehookRegistry.KNOCK.get(),.9F,.8F);mark(p,"KnockedLen");
        if(!r.lenInside){cue(p,"Nobody answers. The boathouse is dark inside.");return;}
        lenDoor(p,r);
    }
    public static boolean knockAt(ServerPlayer p){var r=runOf(p);if(r==null)return false;knockAt(p,r);return true;}
    /** Under the bench, once Len has said so: the safe's small key. */
    static boolean benchKey(ServerPlayer p,Run r){
        if(!has(p,"KnowsSafeKey")||r.keyTaken)return false;
        r.keyTaken=true;give(p,thing("key"));mark(p,"TookKey");cue(p,"Under the bench, taped to the boards: a small key.");return true;
    }
    public static boolean benchKey(ServerPlayer p){var r=runOf(p);return r!=null&&benchKey(p,r);}

    // ------------------------------------------------------------------------------------------------ hands on the cabin
    public static boolean use(ServerPlayer p,BlockPos pos,BlockState s){
        if(p.isSpectator())return false;var r=runOf(p);if(r==null)return false;var l=p.serverLevel();var relPos=pos.subtract(r.base);int stage=s.getValue(PinehookBlock.STAGE);
        switch(s.getValue(PinehookBlock.KIND)){
            case COOLER->{
                if(relPos.equals(PinehookSite.COOLER_SPOT)){cue(p,"The cooler, in the kitchen where it belongs. Ice and cans and a bag of burgers.");return true;}
                if(carries(p,"cooler")){cue(p,"You've got your hands full.");return true;}
                set(l,r.base,relPos,Blocks.AIR.defaultBlockState());give(p,thing("cooler"));r.cooler="carried";r.coolerBy=p.getUUID();mark(p,"CarriedCooler");
                cue(p,"You get your arms around the cooler and lift. It's very heavy.");
                if(r.phase<SCARE&&actor(l,r.casey)!=null){speak(l,r,r.casey,"Casey",PinehookTexts.COOLER_SHOW,10);route(r,r.casey,.11,PinehookSite.TO_KITCHEN);}
            }
            case STEREO->{
                if(r.powerOff){cue(p,"Dead. The power's out.");return true;}
                if(stage==1){stage(l,r,relPos,0);stopMusic(l,r);cue(p,"You turn the music off. The cabin is very quiet.");return true;}
                Talk.begin(p,TALK,"The stereo");Talk.line(p,"","A stereo with a tape deck and a stack of Casey's records beside it.");
                var replies=new ArrayList<Talk.Reply>();
                if(carries(p,"mixtape"))replies.add(Talk.act("Put the mixtape on.",q->play(q,"mixtape",SoundEvents.MUSIC_DISC_CHIRP.value())));
                replies.add(Talk.act("Put one of Casey's records on.",q->play(q,"records",SoundEvents.MUSIC_DISC_MALL.value())));
                replies.add(Talk.act("Find something on the radio.",q->play(q,"radio",SoundEvents.MUSIC_DISC_FAR.value())));
                replies.add(Talk.act("Leave it.",Talk::close));Talk.ask(p,replies);
            }
            case TV->{
                if(r.powerOff){cue(p,"Dark. The power's out.");return true;}
                if(stage>0){cue(p,stage==2?"The rented film: a camp, a lake, a long knife, a lot of screaming.":"Casey's film: people being funny at a wedding.");return true;}
                Talk.begin(p,TALK,"The television");Talk.line(p,"","A television on a cabinet, a tape deck under it. Casey's film is in its box on top.");
                var replies=new ArrayList<Talk.Reply>();
                replies.add(Talk.act("Put Casey's film on.",q->film(q,1)));
                if(carries(p,"tape"))replies.add(Talk.act("Put the rented film on.",q->film(q,2)));
                replies.add(Talk.act("Leave it.",Talk::close));Talk.ask(p,replies);
            }
            case TAPES->{
                if(r.film==0&&!carries(p,"tape")&&!anyoneCarries(l,r,"tape")){give(p,thing("tape"));cue(p,"A shelf of rented films, most of them comedies. One isn't: a camp, a lake, a long knife on the box. You take it.");}
                else if(!r.sparePlayer&&!anyoneCarries(l,r,"player")){r.sparePlayer=true;give(p,thing("player"));cue(p,"Behind the films, somebody's old portable player, a blank tape in it. You take it.");}
                else cue(p,"A shelf of rented films, most of them comedies, all with the general store's sticker on.");
            }
            case STOVE->{
                if(r.powerOff){cue(p,"The burners are dead. The power's out.");return true;}
                if(stage==0&&r.phase==EVENING){stage(l,r,relPos,1);r.food=1;r.foodAt=r.tick+COOK;mark(p,"StartedFood");cue(p,"You get the burgers on. The kitchen fills with the smell.");speak(l,r,r.casey,"Casey",PinehookTexts.FOOD,14);}
                else if(stage==1)cue(p,"They're not done yet.");
                else if(stage==2){stage(l,r,relPos,0);r.food=3;mark(p,"ServedFood");give(p,new ItemStack(Items.COOKED_BEEF));cue(p,"You put the burgers on a plate and take one.");}
                else cue(p,"A stove, cold.");
            }
            case BREAKER->{
                if(stage==1){cue(p,"The main switch is down. Somebody pulled it; it doesn't trip like that.");mark(p,"SawBreaker");return true;}
                cue(p,"The breaker box. Old switches, labels in pencil: KITCHEN, LIGHTS, PUMP, SHED.");
            }
            case DUFFEL->{
                if(stage==2){cue(p,"Jude's duffel, open. The coverall and the mask are gone. The rubber knife is still here.");return true;}
                stage(l,r,relPos,1);mark(p,"SawPropBlade");
                cue(p,r.phase<SCARE?"Jude's duffel. A rubber knife painted to look like steel, a bottle of stage blood, a coverall folded around a mask.":"Jude's duffel. A rubber knife painted to look like steel, a bottle of stage blood. The coverall and the mask are out.");
            }
            case BAG->{
                if(stage==1){cue(p,"A canvas bag thrown down behind the shed, empty but for a roll of tape.");return true;}
                stage(l,r,relPos,1);give(p,thing("elastic"));mark(p,"FoundElastic");
                cue(p,"A canvas bag thrown down behind the shed. In it, around a roll of tape, a length of elastic with a buckle at each end, cut to size.");
            }
            case KIT->{
                if(stage==1){cue(p,"The first-aid kit's hook. The kit's gone.");return true;}
                stage(l,r,relPos,1);give(p,thing("kit"));cue(p,"You take the first-aid kit down off the wall.");
            }
            case LAMP->cue(p,r.powerOff?"Dead.":"A lamp.");
            case PRINTS->{mark(p,"SawPrints");
                if(PinehookSite.WET_PRINTS.contains(relPos)){mark(p,"SawWetPrints");cue(p,"Bare footprints, wet, small, coming up out of the water and going up the path toward the back step.");}
                else if(PinehookSite.BEACH_PRINTS.contains(relPos)){mark(p,"SawBeachPrints");cue(p,"Shoe prints in the sand, far apart, running, along the beach toward the boathouse.");}
                else{mark(p,"SawShedPrints");cue(p,"Boot prints in the needles behind the shed, close together, as if someone stood here a long time.");}}
            case BLOOD->{if(relPos.equals(PinehookSite.SHED_BLOOD)){mark(p,"SawShedBlood");cue(p,"On the shed floor, dark, and spreading into the boards.");}
                else{mark(p,"SawDockBlood");cue(p,"Dark spots on the planks, a line of them along the T. Still tacky. Not paint.");}}
            case TIE->{set(l,r.base,relPos,Blocks.AIR.defaultBlockState());r.tieTaken=true;give(p,thing("tie"));mark(p,"FoundTie");cue(p,"A tie from a coverall, torn off and caught on the post. Wet through.");}
            case BOAT_BOW->{if(relPos.equals(PinehookSite.BOW_WEST)){mark(p,"SawBoatMoved");cue(p,"Len's rowboat, pulled around to this end of the dock and tied off with a knot nobody who ties boats would tie.");}
                else cue(p,r.boatReady>0?"Len's rowboat, ready to go.":"Len's rowboat, tied off the end of the dock. No oars in it.");}
            case BOAT_STERN->{
                if(stage==0){cue(p,r.boatReady>0?"Len's rowboat, ready to go.":"Len's rowboat, tied off the end of the dock. No oars in it.");return true;}
                mark(p,"SawBoatMoved");
                if(stage==1){stage(l,r,relPos,2);mark(p,"FoundCostume");cue(p,"Under the tarp, bundled: the rubber mask, and the coverall rolled around it, soaked.");}
                else if(stage==2){stage(l,r,relPos,3);r.costumeTaken=true;give(p,thing("costume"));mark(p,"TookCostume");cue(p,"You lift the bundle out of the boat. It's heavy with water.");}
                else cue(p,"The rowboat, empty but for the tarp.");}
            case SUITCASE->{
                if(stage==0&&!r.planBurned){stage(l,r,relPos,1);r.planTaken=true;give(p,thing("plan"));mark(p,"TookPlan");cue(p,"Casey's bag. On top, folded in four, a sheet of paper in his capitals. You take it.");}
                else cue(p,"Casey's bag, open. Clothes, a phone charger, a bag of candy.");}
            case SAFE->{
                if(stage==0){if(PinehookSite.inBoathouse(rel(p.position(),r.base))){mark(p,"SawSafeBack");cue(p,PinehookTexts.SAFE_INSIDE);}else cue(p,"A safe, its door shut.");}
                else if(stage==1){if(stopAtSafe(p,r))return true;stage(l,r,relPos,2);r.envelopeTaken=true;give(p,thing("envelope"));mark(p,"TookEnvelope");cue(p,"In the safe, alone: a thick envelope. You take it.");}
                else cue(p,"The safe, open and empty.");}
            case BRACE->{
                if(stage==0){set(l,r.base,relPos,Blocks.AIR.defaultBlockState());set(l,r.base,PinehookSite.BRACE_ACROSS,PinehookBlock.of(Kind.BRACE,Direction.NORTH,1));r.braced=true;mark(p,"BracedDoor");sound(l,pos,SoundEvents.WOOD_PLACE,1F,.7F);cue(p,PinehookTexts.BRACE_SET);}
                else{if(r.phase==CRISIS&&r.ninaCrisis==N_INSIDE&&r.attack>=0&&!r.lenDead)mark(p,"LetLenOut");
                    set(l,r.base,relPos,Blocks.AIR.defaultBlockState());set(l,r.base,PinehookSite.BRACE_LEANING,PinehookBlock.of(Kind.BRACE,Direction.NORTH,0));r.braced=false;sound(l,pos,SoundEvents.WOOD_PLACE,1F,.9F);cue(p,PinehookTexts.BRACE_LIFT);}}
            case GATE->cue(p,"The slip gate, shut. It opens from outside, by the rope off the dock.");
            case RELEASE->{
                if(stage==0){if(r.phase==CRISIS&&(r.ninaCrisis==N_GOING||r.ninaCrisis==N_CLEAT)){r.helped=true;mark(p,"HelpedNina");}
                    stage(l,r,relPos,1);r.slipOpen=true;PinehookSite.slip(l,r.base,true);mark(p,"OpenedSlip");sound(l,r.base.offset(PinehookSite.GATE),SoundEvents.WOODEN_TRAPDOOR_OPEN,1F,.7F);cue(p,PinehookTexts.RELEASE_PULL);
                    if(r.lenInside){speak(l,r,r.len,"Len",PinehookTexts.LEN_GATE,24);var len=actor(l,r.len);for(var q:living(l,r.base))if(len!=null&&q.distanceTo(len)<24)mark(q,"HeardLenSlip");}}
                else{var g=Vec3.atBottomCenterOf(r.base.offset(PinehookSite.GATE));for(var q:l.players())if(q.position().distanceTo(g)<1.4){cue(p,"Something's in the way of the gate.");return true;}
                    stage(l,r,relPos,0);r.slipOpen=false;PinehookSite.slip(l,r.base,false);sound(l,r.base.offset(PinehookSite.GATE),SoundEvents.WOODEN_TRAPDOOR_CLOSE,1F,.7F);cue(p,PinehookTexts.RELEASE_MAKE);}}
            case RACK->{
                if(stage==3){cue(p,"An empty rack on the wall.");return true;}
                Talk.begin(p,TALK,"The rack");Talk.line(p,"",PinehookTexts.RACK_LOOK);var replies=new ArrayList<Talk.Reply>();
                // 0.4.767: the rack is looked at again when the answer comes. Two readers offered the oars at the same moment
                // each took a pair, and the same for the hook; the second now finds the place on the rack empty.
                if((stage&1)==0)replies.add(Talk.act("Take the oars.",q->{Talk.close(q);var rr=runOf(q);if(rr==null)return;int now=PinehookBlock.stage(at(q.serverLevel(),rr,PinehookSite.RACK));if((now&1)!=0){cue(q,"The oars are gone from the rack.");return;}stage(q.serverLevel(),rr,PinehookSite.RACK,now|1);give(q,thing("oars"));mark(q,"TookOars");}));
                if((stage&2)==0)replies.add(Talk.act("Take the boat hook.",q->{Talk.close(q);var rr=runOf(q);if(rr==null)return;int now=PinehookBlock.stage(at(q.serverLevel(),rr,PinehookSite.RACK));if((now&2)!=0){cue(q,"The boat hook is gone from the rack.");return;}stage(q.serverLevel(),rr,PinehookSite.RACK,now|2);give(q,thing("hook"));mark(q,"TookHook");}));
                replies.add(Talk.act("Leave it.",Talk::close));Talk.ask(p,replies);}
            case PADDLE->{set(l,r.base,relPos,Blocks.AIR.defaultBlockState());r.paddleTaken=true;give(p,thing("paddle"));mark(p,"TookPaddle");cue(p,PinehookTexts.PADDLE_LOOK+" You take it.");}
            case JUNCTION->{
                if(r.phase<NIGHT){cue(p,"A junction box on the cabin wall. It hums.");return true;}
                if(r.junction==3){cue(p,PinehookTexts.JUNCTION_MENDED);return true;}
                Talk.begin(p,TALK,"The junction box");Talk.line(p,"",PinehookTexts.JUNCTION_LOOK);
                var replies=new ArrayList<Talk.Reply>();
                if(r.junction!=1)replies.add(Talk.act(PinehookTexts.THROW_DOCK,q->{Talk.close(q);var rr=runOf(q);if(rr!=null)throwJunction(q,rr,1);}));
                if(r.junction!=2)replies.add(Talk.act(PinehookTexts.THROW_REAR,q->{Talk.close(q);var rr=runOf(q);if(rr!=null)throwJunction(q,rr,2);}));
                replies.add(Talk.act(PinehookTexts.MEND,q->{Talk.close(q);var rr=runOf(q);if(rr!=null&&rr.repair<MENDS){rr.repairing.put(q.getUUID(),0);cue(q,"You pull the cover open and start on the burnt wire. Stay put.");}}));
                replies.add(Talk.act("Leave it.",Talk::close));Talk.ask(p,replies);}
            case FLOOD,FLOOD_WALL->cue(p,stage==1?"A floodlight, lit.":"A floodlight, dark.");
            case RECORDER->{
                var rec=r.recorders.remove(relPos.asLong());set(l,r.base,relPos,Blocks.AIR.defaultBlockState());
                var heard=new ListTag();String last="";
                if(rec!=null)for(var ev:r.events){if(ev.tick()<rec.start())continue;boolean loud=ev.key().equals("crash")||ev.key().equals("glass")||ev.key().equals("splash")||ev.key().startsWith("power");
                    if(Vec3.atCenterOf(ev.at()).distanceTo(Vec3.atCenterOf(relPos))>(loud?HEAR_LOUD:HEAR))continue;if(ev.key().equals(last))continue;last=ev.key();heard.add(StringTag.valueOf(ev.key()));}
                var s2=thing("player");var tag=s2.get(DataComponents.CUSTOM_DATA).copyTag();tag.put("Heard",heard);tag.putBoolean("Recorded",true);s2.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
                give(p,s2);mark(p,"RecordedTape");sound(l,pos,SoundEvents.LEVER_CLICK,.5F,1.2F);cue(p,"You stop the tape and pick the player up.");}
        }
        return true;
    }
    static boolean anyoneCarries(ServerLevel l,Run r,String what){for(var q:readers(l,r.base))if(carries(q,what))return true;return false;}
    static void play(ServerPlayer p,String which,SoundEvent song){
        Talk.close(p);var r=runOf(p);if(r==null)return;var l=p.serverLevel();
        stopMusic(l,r);stage(l,r,PinehookSite.STEREO,1);r.music=true;
        l.playSound(null,r.base.offset(PinehookSite.STEREO),song,SoundSource.RECORDS,1.4F,1F);
        mark(p,"PlayedMusic");note(p,"Music",which);log(r,PinehookSite.STEREO,"music");
        speak(l,r,r.casey,"Casey",PinehookTexts.MUSIC_ON,16);
        if(r.lenHere)speak(l,r,r.len,"Len",PinehookTexts.LEN_MUSIC,16);
    }
    static void film(ServerPlayer p,int which){
        Talk.close(p);var r=runOf(p);if(r==null)return;var l=p.serverLevel();
        r.film=which;stage(l,r,PinehookSite.TV,which);mark(p,"ChoseFilm");note(p,"Film",which==2?"rented":"casey");
        sound(l,r.base.offset(PinehookSite.TV),PinehookRegistry.TAPE_IN.get(),.8F,1F);
        speak(l,r,r.casey,"Casey",which==2?PinehookTexts.FILM_FAN:PinehookTexts.FILM_CASEY,16);
        if(which==2)speak(l,r,r.jude,"Jude",PinehookTexts.JUDE_FILM,16);
    }

    // ------------------------------------------------------------------------------------------------ the weekend's things in hand
    public static boolean useThing(ServerPlayer p,ItemStack s,@Nullable net.minecraft.world.entity.LivingEntity on){
        var r=runOf(p);if(r==null||p.isSpectator())return false;var l=p.serverLevel();
        switch(what(s)){
            case "torch"->{if(on!=null)return false;var tag=s.get(DataComponents.CUSTOM_DATA).copyTag();boolean lit=!tag.getBoolean("Lit");tag.putBoolean("Lit",lit);s.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
                sound(l,p.blockPosition(),SoundEvents.LEVER_CLICK,.5F,lit?1.4F:1.1F);cue(p,lit?"You click the flashlight on.":"You click the flashlight off.");return true;}
            case "camera"->{photograph(p,r);return true;}
            case "player"->{if(on!=null)return false;var tag=s.get(DataComponents.CUSTOM_DATA).copyTag();
                if(!tag.getBoolean("Recorded")){cue(p,"You put the headphones on. Somebody's tape, half a song, then hiss. You take them off again.");return true;}
                var heard=tag.getList("Heard",Tag.TAG_STRING);mark(p,"HeardTape");
                Talk.begin(p,TALK,"The portable player");Talk.line(p,"","You rewind it and listen.");
                if(heard.isEmpty())Talk.line(p,"","Hiss. Your own breathing, once, close to it.");
                for(int i=0;i<heard.size();i++){var key=heard.getString(i);Talk.line(p,"",PinehookTexts.heard(key));if(key.equals("nina_in"))mark(p,"TapeNina");}
                Talk.end(p);return true;}
            case "plan"->{if(on!=null)return false;mark(p,"ReadPlan");Talk.begin(p,TALK,"Casey's plan");for(var line:PinehookTexts.PLAN)Talk.line(p,"",line);Talk.end(p);return true;}
            case "costume"->{if(on!=null)return false;cue(p,"The rubber mask and the coverall, wet through. The mask's strap is elastic with a buckle at each end.");return true;}
            case "tie"->{if(on!=null)return false;cue(p,"A coverall's tie, torn off. Wet.");return true;}
            case "envelope"->{if(on!=null)return false;mark(p,"ReadEnvelope");Talk.begin(p,TALK,"Len's envelope");for(var line:PinehookTexts.ENVELOPE_PAGES)Talk.line(p,"",line);Talk.end(p);return true;}
            case "oars"->{if(on!=null)return false;cue(p,"A pair of oars. They go in the rowboat.");return true;}
            case "paddle"->{if(on!=null)return false;cue(p,"A canoe paddle. It would move the rowboat, slowly.");return true;}
            case "hook"->{if(on!=null)return false;cue(p,"A boat hook, its point rusty.");return true;}
            case "key"->{if(on!=null)return false;cue(p,"A small key, the kind that opens a safe.");return true;}
            case "firstaid"->{if(on instanceof LiteraryActor a&&a.getUUID().equals(r.jude)&&r.outcome==WOUNDED&&!r.bandaged){
                    r.bandaged=true;mark(p,"HelpedJude");take(p,"firstaid");cue(p,"You get the dressing on the cut and press, hard. Jude hisses through his teeth and holds still.");
                    speak(l,r,r.jude,"Jude",PinehookTexts.JUDE_BANDAGED,10);return true;}
                if(on==null){cue(p,"Dressings, tape, scissors, a cold pack. Everything a weekend needs.");return true;}return false;}
            case "elastic"->{if(on!=null)return false;cue(p,"Black elastic, a buckle at each end, cut to a length. The kind that holds a mask on.");return true;}
            case "mixtape"->{if(on!=null)return false;cue(p,"A tape in a hand-lettered case. The songs are written out in Casey's capitals.");return true;}
            case "tape"->{if(on!=null)return false;cue(p,"A rented horror film, the box sun-faded. A camp, a lake, a long knife.");return true;}
            case "cooler"->{if(on!=null)return false;cue(p,"Heavy. It goes in the kitchen.");return true;}
            default->{return false;}
        }
    }
    public static boolean useThingOn(ServerPlayer p,ItemStack s,BlockPos pos){
        var r=runOf(p);if(r==null||p.isSpectator())return false;var l=p.serverLevel();var relPos=pos.subtract(r.base);
        if(what(s).equals("cooler")){
            var spot=PinehookSite.COOLER_SPOT;boolean kitchen=relPos.getX()>=3&&relPos.getX()<=7&&relPos.getZ()<=-29&&relPos.getZ()>=-33;
            if(!kitchen){cue(p,"Not here. It goes in the kitchen.");return true;}
            if(!open(at(l,r,spot))){cue(p,"There's no room for it.");return true;}
            take(p,"cooler");set(l,r.base,spot,PinehookBlock.of(Kind.COOLER,Direction.WEST,0));r.cooler="kitchen";r.coolerBy=null;mark(p,"SetCooler");
            sound(l,r.base.offset(spot),SoundEvents.WOOD_PLACE,1F,.6F);cue(p,"You set the cooler down by the counter. Your arms ache.");
            var casey=actor(l,r.casey);
            if(!r.secretTold&&r.phase==EVENING&&casey!=null&&casey.distanceTo(p)<10){r.secretTold=true;secret(p);}
            return true;
        }
        if(what(s).equals("player")){
            var at=pos.above();
            if(!open(l.getBlockState(at))){cue(p,"There's no room to set it down there.");return true;}
            take(p,"player");l.setBlock(at,PinehookBlock.of(Kind.RECORDER,p.getDirection().getOpposite(),1),Block.UPDATE_CLIENTS);
            r.recorders.put(at.subtract(r.base).asLong(),new Rec(p.getUUID(),r.tick));mark(p,"SetPlayer");sound(l,at,SoundEvents.LEVER_CLICK,.5F,1.4F);
            cue(p,"You set the player down and press record. The little light comes on.");return true;
        }
        var st=l.getBlockState(pos);
        if(PinehookBlock.is(st,Kind.SAFE)&&PinehookBlock.stage(st)==0){
            if((what(s).equals("key")||what(s).equals("hook"))&&stopAtSafe(p,r))return true;
            if(what(s).equals("key")){take(p,"key");stage(l,r,relPos,1);mark(p,"OpenedSafe");sound(l,pos,SoundEvents.IRON_TRAPDOOR_OPEN,.8F,1.2F);cue(p,PinehookTexts.SAFE_KEY);return true;}
            if(what(s).equals("hook")){
                if(r.safePry==0&&r.lenInside&&PinehookSite.inBoathouse(rel(p.position(),r.base)))speak(l,r,r.len,"Len",PinehookTexts.LEN_PRY,12);
                r.safePry++;sound(l,pos,SoundEvents.CHAIN_HIT,1F,.6F);
                if(r.safePry>=PRY){stage(l,r,relPos,1);mark(p,"PriedSafe");cue(p,PinehookTexts.SAFE_PRIED);}else cue(p,PinehookTexts.SAFE_PRY);
                return true;}
        }
        if((what(s).equals("oars")||what(s).equals("paddle"))&&(PinehookBlock.is(st,Kind.BOAT_BOW)||PinehookBlock.is(st,Kind.BOAT_STERN))){
            if(r.boatReady==1){cue(p,"The oars are already in it.");return true;}
            boolean oars=what(s).equals("oars");take(p,what(s));r.boatReady=oars?1:2;
            var bow=PinehookBlock.is(at(l,r,PinehookSite.BOW_WEST),Kind.BOAT_BOW)?PinehookSite.BOW_WEST:PinehookSite.BOW_EAST;stage(l,r,bow,oars?1:2);
            mark(p,"ReadiedBoat");sound(l,pos,SoundEvents.WOOD_PLACE,.8F,1.1F);cue(p,oars?PinehookTexts.BOAT_READY_OARS:PinehookTexts.BOAT_READY_PADDLE);return true;
        }
        if(what(s).equals("costume")&&(relPos.equals(PinehookSite.TABLE)||relPos.equals(PinehookSite.TABLE.north()))){
            if(!has(p,"StrapMismatch")&&!carries(p,"elastic")){cue(p,PinehookTexts.TIMELINE_SHORT);return true;}
            r.timeline=true;mark(p,"Timeline");Talk.begin(p,TALK,"The kitchen table");for(var line:PinehookTexts.TIMELINE)Talk.line(p,"",line);Talk.end(p);return true;
        }
        if(what(s).equals("envelope")&&relPos.closerThan(PinehookSite.HEARTH,1.5)){
            take(p,"envelope");r.envelopeBurned=true;mark(p,"BurnedEnvelope");var h=r.base.offset(PinehookSite.HEARTH);l.sendParticles(ParticleTypes.FLAME,h.getX()+.5,h.getY()+.6,h.getZ()+.5,14,.2,.2,.2,.02);
            cue(p,PinehookTexts.ENVELOPE_BURN_CUE);return true;
        }
        if(what(s).equals("plan")&&relPos.closerThan(PinehookSite.HEARTH,1.5)){
            take(p,"plan");r.planBurned=true;r.planTaken=false;mark(p,"BurnedPlan");var h=r.base.offset(PinehookSite.HEARTH);l.sendParticles(ParticleTypes.FLAME,h.getX()+.5,h.getY()+.6,h.getZ()+.5,10,.2,.2,.2,.02);
            cue(p,"The paper catches at a corner, curls, and goes.");return true;
        }
        if(List.of("firstaid","torch","camera","plan","costume","tie","envelope","oars","paddle","hook","key").contains(what(s)))return useThing(p,s,null);
        return false;
    }
    /** Casey's secret, told quietly to whoever carried the cooler in. */
    static void secret(ServerPlayer p){
        conversation(p,"Casey");Talk.line(p,"Casey",PinehookTexts.SECRET);
        Talk.ask(p,Talk.reply(PinehookTexts.SECRET_KEEP,q->{mark(q,"KeptSecret");Talk.line(q,"Casey",PinehookTexts.SECRET_KEEP_ANSWER);Talk.end(q);}),
            Talk.reply(PinehookTexts.SECRET_OBJECT,q->{mark(q,"Objected");Talk.line(q,"Casey",PinehookTexts.SECRET_OBJECT_ANSWER);Talk.end(q);}),
            Talk.reply(PinehookTexts.SECRET_WHO,q->{mark(q,"AskedJudeWho");mark(q,"KeptSecret");Talk.line(q,"Casey",PinehookTexts.SECRET_WHO_ANSWER);Talk.end(q);}));
    }
    /** The camera's flash: what was in front of it is kept on the reader's record. */
    static void photograph(ServerPlayer p,Run r){
        var l=p.serverLevel();sound(l,p.blockPosition(),PinehookRegistry.FLASH.get(),.8F,1F);
        var eye=p.getEyePosition();l.sendParticles(ParticleTypes.FLASH,eye.x+p.getLookAngle().x,eye.y+p.getLookAngle().y,eye.z+p.getLookAngle().z,1,0,0,0,0);
        mark(p,"Photographed");
        var jude=actor(l,r.jude);var nina=actor(l,r.nina);
        if(jude!=null&&!jude.isInvisible()&&jude.phase()==MASKED&&sees(p,jude.getEyePosition(),20,.8)){mark(p,"PhotographedMask");cue(p,"The flash catches the mask full on: rubber, crooked eyeholes, a seam at the jaw.");return;}
        if(nina!=null&&!nina.isInvisible()&&nina.phase()==MASKED&&sees(p,nina.getEyePosition(),64,.85)){mark(p,"PhotographedFigure");cue(p,"The flash goes off across the water. Too far. Maybe the picture will show something.");return;}
        // The night's evidence, if it is in front of the lens: kept on the reader's record.
        boolean any=false;
        for(var e:List.of(Map.entry("PhotoBlood",PinehookSite.DOCK_BLOOD),Map.entry("PhotoPrints",PinehookSite.WET_PRINTS),Map.entry("PhotoPrints",PinehookSite.BEACH_PRINTS),Map.entry("PhotoTie",List.of(PinehookSite.DOCK_TIE)),Map.entry("PhotoBoat",List.of(PinehookSite.STERN_WEST)),Map.entry("PhotoBlood",List.of(PinehookSite.SHED_BLOOD))))
            for(var rel:e.getValue()){var st=at(l,r,rel);if(!st.is(PinehookRegistry.FITTING.get()))continue;if(e.getKey().equals("PhotoBoat")&&PinehookBlock.stage(st)==0)continue;
                if(sees(p,Vec3.atCenterOf(r.base.offset(rel)),12,.7)){mark(p,e.getKey());any=true;break;}}
        cue(p,any?"The flash goes off. Whatever was in front of it is on the film now.":"The flash goes off. The camera whirs.");
    }
}
