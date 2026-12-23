package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.ExpeditionInquiry;
import io.github.knaitoe.theoldesthouse.house.HouseCorrespondence;
import io.github.knaitoe.theoldesthouse.house.HouseMarginalia;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 0.4.824, the House's hands, slice 3 (docs/HOUSE_HANDS_0_4_824.md; docs/design/specs/2026-12-20-house-hands-design.md, 4.2):
 * the drawers of what already stands on the House's plain ground ({@link HouseHands#PLAIN}) open to a bare hand. The owner: "My
 * concern is that we're introducing too many "tutorial" vignettes which wouldn't be as much a problem if the mechanics weren't so
 * sparse throughout the mod".
 * <p>
 * A chest of drawers has an upper and a lower drawer, a bedside table a drawer and an open shelf, a desk a drawer and its kneehole,
 * a reading desk and a dresser one drawer each; a wardrobe has its doors and, out of reach from the floor, its top. A hand on a side
 * of the piece opens the part at that height. What is inside is shown to the reader whose hand opened it, and to nobody else. Most
 * of it stays where it is. Four things may be taken, crouched, once by each reader, into the pack: the room keeps its own copy for
 * every other reader, and nothing taken is kept anywhere but in the taker's own pack. Nothing here opens in a home (DomesticSearch
 * has those), in the manor, in a place's strip or in a story. A desk is left to the hallway papers of a reader who keeps some in it
 * (ExpeditionInquiry), and a desk's top is always left to its papers.
 * <p>
 * 0.4.829: a reader who came away from Camp Blood without the sheets of its two games finds them in the drawers, one after the other
 * ({@link CampGames#left}).
 */
@EventBusSubscriber(modid=io.github.knaitoe.theoldesthouse.TheOldestHouse.MOD_ID)
public final class HouseDrawers {
    private HouseDrawers(){}
    public static final String TAKE=" Nobody would miss it. Crouch, and it is yours.";
    public static final String HIGH="Your fingers reach the edge and no farther. You need something to stand on.";
    public static final String EMPTIED="You have already emptied this one.",TAKEN_TOP="You have already taken what was up here.",
            TAKEN="You take it with you.",FULL="Your hands are full.";
    /** Taken things, by name, in each reader's own entry of {@link HouseHands#STATE}. */
    public static final String RECORD="Taken";
    /**
     * What a part of a piece holds: the line the reader is shown, and the thing in it that may be taken, if there is one, and what the
     * same part says to a reader who has taken it, if it says more than that it is empty. A drawer may stick ({@link #sticks}), and
     * may hold a folded sheet, read as the papers on the House's tables are read ({@link #sheet}).
     */
    public record Find(String line,@Nullable String thing,@Nullable String after,boolean sticks,@Nullable HouseMarginalia.Thread paper,@Nullable Store store){
        public Find(String line,@Nullable String thing){this(line,thing,null);}
        public Find(String line,@Nullable String thing,@Nullable String after){this(line,thing,after,false,null,null);}
    }

    // ------------------------------------------------------------------ stuck drawers and folded sheets (the owner, December 21)
    /** A standing pull on a drawer that sticks. */
    public static final String STUCK="It sticks. A hard pull would open it, and be heard.";
    /** After a drawer's line, when a folded sheet lies in it. */
    public static final String SHEET=" At the back, folded in four, a sheet of paper.";
    /** How far a stuck drawer banged open carries: as far as a chair dragged, farther than a drawer yanked ({@link HallWalkers#LIGHT}). */
    public static final double BANG=14;
    /** How long a tug on a stuck drawer is remembered, in ticks: a second hard pull within it bangs the drawer open. */
    public static final int TUG=60;
    /** The drawers that may stick: an upper drawer, never a lower one, a shelf, a kneehole or a door. */
    private static final java.util.Set<String> STICKY=java.util.Set.of("chest/upper","bedside/drawer","desk/drawer","reading_desk/drawer","dresser/drawer","table/drawer");
    /** The drawers that may hold a sheet: every drawer. */
    private static final java.util.Set<String> SHEETED=java.util.Set.of("chest/upper","chest/lower","bedside/drawer","desk/drawer","reading_desk/drawer","dresser/drawer","table/drawer");
    private static long mix(long z){z+=0x9E3779B97F4A7C15L;z=(z^(z>>>30))*0xBF58476D1CE4E5B9L;z=(z^(z>>>27))*0x94D049BB133111EBL;return z^(z>>>31);}
    /** A die cast once for a part of a piece where it stands in a world: the same for every reader, every time. */
    private static long roll(BlockPos origin,LabyrinthPlace place,BlockPos rel,String slot,long salt,long sides){
        return Math.floorMod(mix(mix(origin.asLong()^salt)^mix(place.id().hashCode()*0x9E3779B97F4A7C15L)^mix(rel.asLong())^slot.hashCode()),sides);
    }
    /**
     * Whether a drawer not written for its place sticks: about one upper drawer in five, and never in a rest room, where nothing is
     * made to be hard. The same drawer for every reader: a property of the drawer, not of who pulls it.
     */
    public static boolean sticks(BlockPos origin,LabyrinthPlace place,BlockPos rel,String piece,String slot){
        return STICKY.contains(piece+"/"+slot)&&!QuietRooms.is(place)&&roll(origin,place,rel,slot,0x5714CC1DL,5)==0;
    }
    /**
     * Whether a drawer not written for its place holds a folded sheet, and how it reads: about one drawer in four, never in a rest room
     * (those rooms have their own notes); in a desk's or a table's drawer a message left, elsewhere the household's.
     */
    public static @Nullable HouseMarginalia.Thread sheet(BlockPos origin,LabyrinthPlace place,BlockPos rel,String piece,String slot){
        if(!SHEETED.contains(piece+"/"+slot)||QuietRooms.is(place)||roll(origin,place,rel,slot,0x5EE75L,4)!=0)return null;
        return piece.equals("desk")||piece.equals("reading_desk")||piece.equals("table")?HouseMarginalia.Thread.CALLS:HouseMarginalia.Thread.HOUSEKEEPING;
    }
    private static Find pooled(String line,BlockPos origin,LabyrinthPlace place,BlockPos rel,String piece,String slot){
        return new Find(line,null,null,sticks(origin,place,rel,piece,slot),sheet(origin,place,rel,piece,slot),store(origin,place,rel,piece,slot));
    }

    // ------------------------------------------------------------------ the House's stores (the owner, December 21: "Yes to house's stores")
    /** What the House keeps in a store: a stub of chalk worn down to a quarter of its marks, or a ball of string for a trail spool. */
    public enum Store{
        CHALK(" Pushed to the back, a stub of chalk, worn down to the length of a finger."),
        STRING(" Tucked in at the side, a ball of string, wound tight.");
        private final String line;
        Store(String line){this.line=line;}
        /** Told after the part's own line, while the reader has not taken it. */
        public String line(){return line;}
        /** What is taken: a new stack each time. */
        public ItemStack stack(){
            if(this==STRING)return new ItemStack(LabyrinthRegistry.BALL_OF_STRING.get());
            var stub=new ItemStack(LabyrinthRegistry.CHALK.get());stub.setDamageValue(STUB);return stub;
        }
    }
    /** How worn a stub of chalk is: sixteen of its sixty-four marks are left in it. */
    public static final int STUB=48;
    /**
     * Whether a part not written for its place holds a store, and which: about one drawer in eight of those with no sheet in them, and
     * every crate the stone halls keep (each a cache of what somebody carried in and left); chalk about as often as string; never in
     * a rest room. The same part for every reader, and each reader takes their own, once ({@link #storeKey}).
     */
    public static @Nullable Store store(BlockPos origin,LabyrinthPlace place,BlockPos rel,String piece,String slot){
        if(QuietRooms.is(place))return null;
        boolean crate=piece.equals("crate")&&slot.equals("lid");
        if(!crate&&(!SHEETED.contains(piece+"/"+slot)||sheet(origin,place,rel,piece,slot)!=null||roll(origin,place,rel,slot,0x5702E5L,8)!=0))return null;
        return roll(origin,place,rel,slot,0xC4A1CL,2)==0?Store.CHALK:Store.STRING;
    }
    /**
     * Where a store lies, as each reader's record keeps it: the place, the part's cell from the place's base, and the part. One of the
     * halls' own pieces is kept by the cell its place's plan gives it, so a crate dragged or shoved keeps its store as it keeps the
     * rest of what is in it ({@link #planned}).
     */
    private static @Nullable String storeKey(ServerLevel l,BlockPos at,String slot){
        var place=HouseHands.plain(l,at);var base=base(l,place);if(base==null)return null;
        var rel=at.subtract(base);var s=l.getBlockState(at);
        if(HallFurnitureBlock.is(s))rel=planned(place,s,rel);
        return "store/"+place.id()+"/"+rel.getX()+"/"+rel.getY()+"/"+rel.getZ()+"/"+slot;
    }
    /**
     * The cell one of the halls' own pieces was planned in, found by its kind and its place in the plan (SET), which go with it
     * wherever it is dragged or shoved; the cell it stands in if its place's plan has no such piece.
     */
    private static BlockPos planned(LabyrinthPlace place,BlockState s,BlockPos rel){
        var kind=s.getValue(HallFurnitureBlock.KIND);int set=s.getValue(HallFurnitureBlock.SET);
        var same=kind==HallFurnitureBlock.Kind.LOOSE_STONE_DRAWN?HallFurnitureBlock.Kind.LOOSE_STONE:kind.top()?HouseSets.lower(kind):kind;
        for(var q:HouseSets.plan(place))if(q.kind()==same&&q.set()==set)return kind.top()?q.rel().above():q.rel();
        return rel;
    }
    /**
     * A part that holds a store: the store is told after the part's own line until this reader has taken it, and is taken crouched,
     * into the pack, once by each reader. Another reader at the same part finds their own; nothing is taken from anyone else.
     */
    private static boolean store(ServerPlayer p,ServerLevel l,BlockPos at,String slot,Find find,boolean eased){
        var key=storeKey(l,at,slot);
        var data=LabyrinthData.get(p.server);var own=data.stateEntry(HouseHands.STATE,p.getStringUUID());var taken=own.getCompound(RECORD);
        if(key==null||taken.getBoolean(key)){say(p,find.line());return true;}
        if(!eased){say(p,find.line()+find.store().line()+TAKE);return true;}
        if(!stow(p,find.store().stack())){say(p,FULL);return true;}
        taken.putBoolean(key,true);own.put(RECORD,taken);data.setStateEntry(HouseHands.STATE,p.getStringUUID(),own);
        say(p,TAKEN);
        return true;
    }
    /** A reader's last tug on a stuck drawer, held in memory only. */
    private record Tug(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> level,BlockPos at,long time){}
    private static final Map<java.util.UUID,Tug> TUGS=new java.util.concurrent.ConcurrentHashMap<>();
    private static boolean tugged(ServerPlayer p,BlockPos at){
        var t=TUGS.get(p.getUUID());
        return t!=null&&t.level().equals(p.level().dimension())&&t.at().equals(at)&&p.serverLevel().getGameTime()-t.time()<=TUG;
    }
    /** A standing pull on a stuck drawer: it rattles in its runners, as loud as a drawer yanked, and does not open. */
    private static void tug(ServerPlayer p,ServerLevel l,BlockPos at){
        TUGS.put(p.getUUID(),new Tug(l.dimension(),at.immutable(),l.getGameTime()));
        l.playSound(null,at,SoundEvents.WOODEN_TRAPDOOR_CLOSE,SoundSource.BLOCKS,.42f,.55f);
        HallWalkers.heard(l,p,at,HallWalkers.LIGHT);
        say(p,STUCK);
    }
    /** A second hard pull: the drawer comes free with a bang that carries farther than a yank. */
    private static void bang(ServerPlayer p,ServerLevel l,BlockPos at){
        TUGS.remove(p.getUUID());
        l.playSound(null,at,SoundEvents.WOODEN_DOOR_CLOSE,SoundSource.BLOCKS,.9f,.8f);
        HallWalkers.heard(l,p,at,BANG);
    }
    @SubscribeEvent public static void left(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e){TUGS.remove(e.getEntity().getUUID());}
    /**
     * What is in a drawer with a sheet in it: its line, and the sheet, opened to be read as a paper on a table is, the reader's own
     * note bound to this drawer. A sheet the reader has taken is gone from it for them, until the House deals them another.
     */
    private static boolean bare(ServerPlayer p,BlockPos at,String piece,String slot,Find find,boolean eased){
        if(find.paper()!=null){read(p,at,find);return true;}
        var plan=SHEETED.contains(piece+"/"+slot)?CampGames.left(p):null;
        if(plan==null){say(p,find.line());return true;}
        if(!eased){say(p,find.line()+(plan==CampPlanItem.Plan.ARCHERY?TARGET_SHEET:TABLE_SHEET)+TAKE);return true;}
        if(!stow(p,CampGames.sheet(p,plan))){say(p,FULL);return true;}
        CampGames.had(p,plan);say(p,TAKEN);
        return true;
    }
    /** After the line of a drawer that holds nothing else to take: a sheet its reader left on its nail at the camp. */
    public static final String TABLE_SHEET=" Under it all, a sheet from the camp's crafts binder, in pencil: how to build a table for table tennis.",
            TARGET_SHEET=" Under it all, a sheet from the camp's crafts binder, in pencil: how to build an archery target.";
    private static void read(ServerPlayer p,BlockPos at,Find find){
        var met=HouseCorrespondence.bind(p,at,find.paper());
        if(met.taken()){say(p,find.line());return;}
        say(p,find.line()+SHEET);
        HouseMarginalia.openDrawer(p,at,find.paper());
    }

    /** Authored contents, by the place (or the kind of room a hall's fragment is), the piece and its part. */
    private static final Map<String,Find> LINES=Map.ofEntries(
            line("junction/bedside/drawer","A flashlight with no batteries. A spare bulb is taped to its side. The spare has burned out too."),
            line("junction/bedside/shelf","Doormats, a stack of them, each worn through in the same place."),
            thing("junction/chest/upper","A number off a door, with its two screws. It is not a number you have passed.","door_number"),
            line("junction/chest/lower","Gloves, all for the same hand."),
            line("junction/desk_north/drawer","Luggage tags on loops of string. The address side of each has been cut away."),
            line("junction/desk_north/kneehole","A board of hooks, each labeled with a room. Every hook has its key. No two keys are different."),
            line("junction/desk_entry/drawer","A bell from a counter. Its button has been pushed down so often it stays down."),
            line("junction/desk_entry/kneehole","A box of lost things: one earring, a watch strap, a single cuff link. Nobody has come back for any of it."),
            line("quiet_room/chest/upper","Spare blankets. The one on top was folded while it was still warm."),
            line("quiet_room/chest/lower","A sewing kit in a candy tin. The needle is threaded."),
            line("quiet_room/desk/drawer","Writing paper, a full box, and a pen that ran dry on the first sheet without leaving a word."),
            line("quiet_room/desk/kneehole","Under the desk, a shoebox of matchbooks. Every one is from the same place, and every match is gone."),
            thing("quiet_reading/reading_desk/drawer","An eyeglass case, empty, sprung so many times the hinge has gone soft.","eyeglass_case"),
            line("quiet_bootroom/chest/upper","Boot laces in pairs, waxed. One pair has been left out. It is the right length for yours."),
            thing("quiet_bootroom/chest/lower","A boot brush with the bristles worn to a slope. Whoever used it leaned to one side.","boot_brush"),
            line("quiet_spare/bedside/drawer","A night's worth of things: earplugs, a glass, a pill sorter with every lid open."),
            line("quiet_spare/bedside/shelf","Slippers, a pair, set side by side. The soles are clean."),
            thing("quiet_spare/dresser/drawer","In the top drawer, under spare towels, a blanket pin as long as your hand. It has been straightened at least once.","blanket_pin"),
            line("quiet_spare/wardrobe/doors","Hangers, and one coat in a bag. The bag has been opened along the seam and sewn shut again."),
            line("quiet_spare/wardrobe/top","On top, a suitcase. It is packed. The tag on its handle has been filled in and gone over until the card tore."),
            line("kitchen/bedside/shelf","On the shelf, a glass of water with a saucer over it. The water is still cold."),
            line("dining/bedside/drawer","Place cards, blank, and a pen with the cap chewed."),
            line("bedroom/chest/upper","Pillowcases, ironed flat, and between two of them a pressed moth."),
            // 0.4.824, the halls' own pieces (HallFurnitureBlock, placed by HouseSets): the hub's cabinet and bench, and the six
            // things that lie in exactly one of them each (a seventh, the knotted cord, lies on a ledge in the dark: NICHES).
            line("junction/cabinet/lower","Folding chairs, more than this room could seat."),
            line("junction/cabinet/upper","Blankets for guests. They have been refolded along different lines each time."),
            line("junction/cabinet/top","Up here, where nobody looks: a level, the kind with a bubble. On this shelf the bubble will not settle."),
            line("junction/bench/lid","Under the lid, boots. Every size, one of each, all for the left foot."),
            thing("pillar_hall/table/drawer","A thimble with a dent in its crown. Someone pushed hard on something that would not give.","thimble"),
            thing("service_landing/bench/lid","A shoehorn, worn thin where a thumb goes.","shoehorn"),
            thing("alcove_hall/hooks/shelf","On the shelf above the hooks: a lamp pull on a length of chain, cut. No lamp in this hall has a chain.","lamp_pull"),
            thing("stone_descent/stone/behind/0","The stone comes out a hand's width. Behind it, a piton, beaten flat on one side. Somebody meant to come back up.","piton"),
            thing("stone_crossing/crate/lid","A pedometer, stopped. The number in its window is larger than these halls can account for.","pedometer"),
            thing("stone_gallery/pack/pocket","A lens cap. The lens went on without it.","lens_cap"));
    /** The rest of the House's drawers, dealt from these so that no two in one place hold the same. */
    private static final List<String> POOL=List.of(
            "Takeout menus for places that would not deliver here.",
            "Rubber bands, a dead battery, and a key that has been filed smooth.",
            "Cake candles, burned down a quarter inch and saved.",
            "A phone book with the middle cut out to hold a second, smaller phone book.",
            "Spare buttons in an envelope. The envelope is sealed and has been felt through many times.",
            "Birthday cards with the names cut out. The rest of each card has been kept.",
            "A tape measure that will not wind back. Someone has stopped trying.",
            "Twist ties, sorted by length, held together with a twist tie.");
    /**
     * 0.4.824: the halls' own pieces, dealt by kind and part. A place holds one of each kind, or two loose stones, so the n-th piece of
     * a kind in a place's plan takes the pool's line after the place's own starting line, and no two in one place hold the same.
     */
    private static final Map<String,List<String>> POOLS=Map.ofEntries(
            Map.entry("table/under",List.of(
                    "Taped up under the table, where a hand would have to know to look: a house key. The tape has been pressed down again and again.",
                    "Gum under the table, a row of it, each piece pressed with the same thumb.",
                    "From under here you can see the bottom of the drawer. Someone wrote on it, and then sanded most of it away.")),
            Map.entry("bench/lid",List.of("Shoes, every pair tied to its partner by the laces.",
                    "Rain boots, still wet inside. There is no weather in this hall.")),
            Map.entry("stand/stand",List.of("Your hand goes down among the handles. One of them is a cane. One of them is warm.",
                    "An umbrella, and under it a yardstick with the first foot sawn off.",
                    "At the bottom, water. An inch of it, and no way for it to have come in.")),
            Map.entry("hooks/pocket",List.of("A pocket full of ticket halves. Each one admits one.",
                    "In the pocket, a glove. In the glove, a smaller glove.",
                    "Sunflower seed shells, and a house key on a paper clip. The key is still sharp from the cutting.")),
            Map.entry("hooks/shelf",List.of("A hat box. Inside, tissue paper pressed into the shape of a hat, and no hat.")),
            Map.entry("cabinet/lower",List.of("Table leaves for a table that is not here. Nine of them.")),
            Map.entry("cabinet/upper",List.of("Light bulbs in their sleeves. You shake one. It has burned out. They all have.")),
            Map.entry("cabinet/top",List.of("Dust up here, and a clean square in it the size of a shoebox. Whatever stood here was taken down not long ago.")),
            Map.entry("stone/behind",List.of("Behind the stone, a space the size of a fist, packed with candle ends. None was ever lit.",
                    "The stone moves. Behind it is another stone, and that one is warm.",
                    "A gap behind the stone, and in it a coil of fishing line. One end is tied to nothing. The other goes back into the wall, and it is taut.")),
            Map.entry("crate/lid",List.of("Ration tins, opened from the bottom and put back upright.",
                    "Batteries, sorted into two bags. Both bags are labeled dead.")),
            Map.entry("pack/flap",List.of("A sleeping bag, rolled tight and tied. It has never been unrolled. The ties are worn through from being carried.")),
            Map.entry("pack/pocket",List.of("A notebook swollen with damp. The pencil tied to it has been sharpened down to the length of a tooth.")),
            Map.entry("slab/under",List.of(
                    "Under the slab, cut into the stone where only someone lying here would find them: a row of marks. You fit your fingers to them. They fit.",
                    "The underside of the slab is smooth in one place, the size of a shoulder.")));
    /** The cistern's chain, a pull at a time, for each reader. */
    public static final List<String> CHAIN=List.of("The chain comes up an arm's length and stops. Something below is holding its end.",
            "It comes easier now. Wet links, then dry ones. The dry ones should not be dry.",
            "The end of the chain. A lead weight for finding how deep. The cord on it is knotted at every arm's length, and the knots run out before the cord does.");
    /** Parts out of reach from the floor, and parts reached only lying under the piece. */
    private static final java.util.Set<String> HIGH_SLOTS=java.util.Set.of("top","shelf"),UNDER_SLOTS=java.util.Set.of("under");
    /** Pulls of the chain so far, by reader, in each reader's own entry of {@link HouseHands#STATE}. */
    public static final String TURNS="Turns";
    private static Map.Entry<String,Find> line(String key,String line){return Map.entry(key,new Find(line,null));}
    private static Map.Entry<String,Find> thing(String key,String line,String thing){return Map.entry(key,new Find(line,thing));}

    // ------------------------------------------------------------------ the dark halls' niches (content design 3.6; 4.7, lines 61 to 66)
    /**
     * A place in a dark hall's wall that a hand finds by feel, at one of the hall's real dead ends: the dead end's floor cell and the
     * way to the wall at its end. Nothing is cut, lit or changed; a hand laid on that wall from the dead end, anywhere from the floor to
     * the height of a reader, finds what is there. Touch makes no sound.
     */
    public record Niche(LabyrinthPlace place,BlockPos floor,Direction wall,Find find){
        /** Whether a hand on this face of this cell (base-relative) is a hand on the niche. */
        public boolean at(BlockPos rel,Direction face){
            var w=floor.relative(wall);
            return face==wall.getOpposite()&&rel.getX()==w.getX()&&rel.getZ()==w.getZ()&&rel.getY()>=floor.getY()&&rel.getY()<=floor.getY()+2;
        }
    }
    /** The fork's two dead branches; three of the maze's dead ends, deep in. One holds a thing. */
    public static final List<Niche> NICHES=List.of(
            new Niche(LabyrinthPlace.DARK_FORK,new BlockPos(-16,0,-44),Direction.NORTH,new Find("Your hand finds a ledge at shoulder height. On it, a cord with knots along it, one to a hand's width. Someone was counting.",
                    "knotted_cord","The ledge is bare. You count the knots on the cord by feel. There is one more than there was.")),
            new Niche(LabyrinthPlace.DARK_FORK,new BlockPos(0,0,-50),Direction.NORTH,new Find("A gap in the wall, low down. Inside, cloth. A sleeve. There is the weight of an arm in it until you let go, and then there is not.",null)),
            new Niche(LabyrinthPlace.DARK_MAZE,new BlockPos(4,0,-23),Direction.WEST,new Find("A shelf cut into the wall. Matches, a full box by the rattle. Each one you try has been struck before.",null)),
            new Niche(LabyrinthPlace.DARK_MAZE,new BlockPos(10,0,-15),Direction.NORTH,new Find("Your fingers find scratches in the wall, four and a stroke, four and a stroke. They go on farther than you can reach.",null)),
            new Niche(LabyrinthPlace.DARK_MAZE,new BlockPos(-2,0,-19),Direction.EAST,new Find("A hollow in the wall the size of a head. The air inside it is warmer than the hall, and it moves.",null)));
    /** 0.4.824 (content line 51): the stone crossing's dry fountain, under a bare hand, in full once and then shortly. */
    public static final String DRY="Dry. In the dust at the bottom, the marks of fingers that felt around in here before yours.",
            DRY_AGAIN="Dry. Your own marks are among the others now.";
    /** Where the stone crossing's dry fountain stands, from the crossing's base (StoneHalls.crossing). */
    public static final BlockPos FOUNTAIN=new BlockPos(0,0,-13);
    private static boolean fountain(ServerLevel l,BlockPos at,BlockState s){
        if(!s.is(net.minecraft.world.level.block.Blocks.CAULDRON))return false;
        var place=HouseHands.plain(l,at);if(place!=LabyrinthPlace.STONE_CROSSING)return false;
        var base=base(l,place);return base!=null&&at.subtract(base).equals(FOUNTAIN);
    }
    /** A bare hand in the dry basin: told in full the first time, and shortly after that. Only the hand's own reader hears a word. */
    private static boolean dry(ServerPlayer p,ServerLevel l,BlockPos at){
        var data=LabyrinthData.get(p.server);var own=data.stateEntry(HouseHands.STATE,p.getStringUUID());
        var turns=own.getCompound(TURNS);String key=LabyrinthPlace.STONE_CROSSING.id()+"/fountain";boolean felt=turns.getBoolean(key);
        if(!felt){turns.putBoolean(key,true);own.put(TURNS,turns);data.setStateEntry(HouseHands.STATE,p.getStringUUID(),own);}
        l.playSound(null,at,SoundEvents.SAND_HIT,SoundSource.BLOCKS,.3f,1.2f);
        say(p,felt?DRY_AGAIN:DRY);
        return true;
    }
    /** Told once, the first time a reader walks into a niche's wall. */
    public static final String GAP="Your shoulder finds a gap in the wall.";
    /** The niche a hand on this face of this block finds, if any. */
    public static @Nullable Niche niche(ServerLevel l,BlockPos at,Direction face){
        var place=HouseHands.plain(l,at);var base=base(l,place);if(base==null)return null;
        var rel=at.subtract(base);
        for(var n:NICHES)if(n.place()==place&&n.at(rel,face))return n;
        return null;
    }
    private static @Nullable BlockPos base(ServerLevel l,@Nullable LabyrinthPlace place){
        if(place==null)return null;var origin=HouseSavedData.get(l.getServer()).houseOrigin();
        return origin==null?null:LabyrinthPlaces.base(origin,place);
    }
    /** A hand on a niche: what is there, and the thing on it taken crouched, once by each reader. */
    private static boolean touch(ServerPlayer p,Niche n){
        var find=n.find();
        if(find.thing()==null){say(p,find.line());return true;}
        var data=LabyrinthData.get(p.server);var own=data.stateEntry(HouseHands.STATE,p.getStringUUID());var taken=own.getCompound(RECORD);
        if(taken.getBoolean(find.thing())){say(p,find.after()!=null?find.after():EMPTIED);return true;}
        if(!p.isShiftKeyDown()){say(p,find.line()+TAKE);return true;}
        if(!stow(p,new ItemStack(DomesticRegistry.find(find.thing())))){say(p,FULL);return true;}
        taken.putBoolean(find.thing(),true);own.put(RECORD,taken);data.setStateEntry(HouseHands.STATE,p.getStringUUID(),own);
        say(p,TAKEN);
        return true;
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(e.getEntity() instanceof ServerPlayer p&&p.tickCount%5==0)feel(p);}
    /** How near a body's side must be to a wall's face to be against it: a reader's own game stops them flush with it. */
    static final double PRESSED=.05;
    /**
     * The first time a reader walks into a niche's wall in the dark, they are told there is something there for a hand. The server
     * never sees a walker collide (the reader's game stops them at the wall and sends where they stopped), so walking into it is
     * standing flush against its face, facing it.
     */
    public static void feel(ServerPlayer p){
        if(p.isSpectator()||!p.isAlive())return;
        var l=p.serverLevel();var place=HouseHands.plain(l,p.blockPosition());
        if(!DarkHalls.isDark(place))return;
        var base=base(l,place);if(base==null)return;
        var box=p.getBoundingBox();var facing=Vec3.directionFromRotation(0,p.getYRot());
        for(var n:NICHES){
            if(n.place()!=place)continue;
            var cell=base.offset(n.floor());var wall=n.wall();var axis=wall.getAxis();boolean ahead=wall.getAxisDirection()==Direction.AxisDirection.POSITIVE;
            double plane=axis.choose(cell.getX(),cell.getY(),cell.getZ())+(ahead?1:0);
            double side=ahead?box.max(axis):box.min(axis);
            var face=Vec3.atBottomCenterOf(cell).add(wall.getStepX()*.5,0,wall.getStepZ()*.5);
            if(Math.abs(plane-side)<=PRESSED&&facing.x*wall.getStepX()+facing.z*wall.getStepZ()>.5
                    &&Math.abs(p.getY()-face.y)<=1&&Math.hypot(p.getX()-face.x,p.getZ()-face.z)<=1.1){HouseHands.tell(p,"gap",GAP);return;}
        }
    }

    /** The kind of piece a block is, if it is one with drawers. */
    public static @Nullable String piece(BlockState s){
        if(HallFurnitureBlock.is(s))return switch(s.getValue(HallFurnitureBlock.KIND)){
            case HALL_TABLE->"table";case SHOE_BENCH->"bench";case UMBRELLA_STAND->"stand";case COAT_HOOKS,COAT_RAIL->"hooks";
            case HALL_CABINET,HALL_CABINET_TOP->"cabinet";case SLAB->"slab";case SUPPLY_CRATE->"crate";case PACK_FRAME->"pack";
            case CISTERN_CHAIN->"chain";case LOOSE_STONE,LOOSE_STONE_DRAWN->"stone";
            case LIBRARY_STEPS,PORTER_CHAIR,PORTER_CHAIR_TOP->null;
        };
        if(s.getBlock() instanceof HouseholdFurnitureBlock)return switch(s.getValue(HouseholdFurnitureBlock.KIND)){
            case CHEST_OF_DRAWERS->"chest";case BEDSIDE_TABLE->"bedside";case WALNUT_DESK->"desk";case READING_DESK->"reading_desk";default->null;
        };
        var kind=VacantBlock.kind(s);
        return kind==VacantBlock.Kind.DRESSER?"dresser":kind==VacantBlock.Kind.WARDROBE?"wardrobe":null;
    }
    /** The parts a piece's block opens, the higher first. A wardrobe's doors are on its lower block and its top on its upper. */
    public static List<String> slots(String piece,BlockState s){
        return switch(piece){
            case "chest"->List.of("upper","lower");
            case "bedside"->List.of("drawer","shelf");
            case "desk"->List.of("drawer","kneehole");
            case "wardrobe"->s.getValue(VacantBlock.STAGE)==0?List.of("doors"):List.of("top");
            case "table"->List.of("drawer","under");
            case "bench","crate"->List.of("lid");
            case "stand"->List.of("stand");
            case "hooks"->HallFurnitureBlock.is(s,HallFurnitureBlock.Kind.COAT_RAIL)?List.of("pocket"):List.of("shelf","pocket");
            case "cabinet"->HallFurnitureBlock.is(s,HallFurnitureBlock.Kind.HALL_CABINET_TOP)?List.of("upper","top"):List.of("lower");
            case "slab"->List.of("under");
            case "pack"->List.of("flap","pocket");
            case "chain"->List.of("pull");
            case "stone"->List.of("behind");
            default->List.of("drawer");
        };
    }

    /** What a part of a piece holds, or null where nothing opens: off the plain ground, or in a home. */
    public static @Nullable Find find(ServerLevel l,BlockPos at,String slot){
        var s=l.getBlockState(at);var piece=piece(s);var place=HouseHands.plain(l,at);
        if(piece==null||place==null||!slots(piece,s).contains(slot))return null;
        var origin=HouseSavedData.get(l.getServer()).houseOrigin();var base=origin==null?null:LabyrinthPlaces.base(origin,place);
        if(base==null)return null;
        var rel=at.subtract(base);
        for(var home:DomesticLives.HOMES)
            if(home.hall()==place&&rel.getX()>=home.x0()&&rel.getX()<=home.x1()&&rel.getZ()>=home.z0()&&rel.getZ()<=home.z1())return null;
        if(HallFurnitureBlock.is(s))return hall(origin,place,rel,s,piece,slot);
        String name=piece.equals("desk")&&place==LabyrinthPlace.JUNCTION?(rel.getZ()>-6?"desk_entry":"desk_north"):piece;
        var fragments=LabyrinthDomestic.fragments(place);String key=null;int n=0;
        for(int i=0;i<fragments.size();i++){
            var f=fragments.get(i);
            if(rel.getX()>=f.x0()&&rel.getX()<=f.x1()&&rel.getZ()>=f.z0()&&rel.getZ()<=f.z1()){
                key=f.room().name().toLowerCase(Locale.ROOT)+"/"+name+"/"+slot;n=i*2+slots(piece,s).indexOf(slot);break;
            }
        }
        if(key==null){key=place.name().toLowerCase(Locale.ROOT)+"/"+name+"/"+slot;n=4+Math.floorMod(rel.hashCode()*31+slot.hashCode(),4);}
        var authored=LINES.get(key);
        if(authored!=null)return authored;
        int h=Math.floorMod(Long.hashCode(origin.asLong())*31+place.id().hashCode(),POOL.size());
        return pooled(POOL.get(Math.floorMod(h+n,POOL.size())),origin,place,rel,piece,slot);
    }

    /**
     * What a part of one of the halls' own pieces holds: authored for the place, piece and part (the n-th of its kind where a place
     * has two), else dealt from the pool for that piece and part. A table's drawer draws on the same pool as a fragment's drawers,
     * after them. The cistern's chain is answered a pull at a time ({@link #CHAIN}).
     */
    private static @Nullable Find hall(BlockPos origin,LabyrinthPlace place,BlockPos rel,BlockState s,String piece,String slot){
        var kind=s.getValue(HallFurnitureBlock.KIND);int set=s.getValue(HallFurnitureBlock.SET),nth=0;
        var same=kind==HallFurnitureBlock.Kind.LOOSE_STONE_DRAWN?HallFurnitureBlock.Kind.LOOSE_STONE:kind.top()?HouseSets.lower(kind):kind;
        for(var q:HouseSets.plan(place))if(q.kind()==same&&q.set()<set)nth++;
        String key=place.name().toLowerCase(Locale.ROOT)+"/"+piece+"/"+slot;
        var authored=LINES.get(key+"/"+nth);if(authored==null&&nth==0)authored=LINES.get(key);
        if(authored!=null)return authored;
        if(piece.equals("chain"))return new Find(CHAIN.get(0),null);
        int seed=Long.hashCode(origin.asLong())*31+place.id().hashCode();
        if(piece.equals("table")&&slot.equals("drawer")){
            int n=LabyrinthDomestic.fragments(place).size()*2+nth;
            return pooled(POOL.get(Math.floorMod(Math.floorMod(seed,POOL.size())+n,POOL.size())),origin,place,rel,piece,slot);
        }
        var pool=POOLS.get(piece+"/"+slot);if(pool==null)return null;
        return new Find(pool.get(Math.floorMod(Math.floorMod(seed,pool.size())+nth,pool.size())),null,null,false,null,store(origin,place,planned(place,s,rel),piece,slot));
    }

    /** Which part of one of the halls' own pieces a hand reaches, by the face and the height it lands at; null if none. */
    private static @Nullable String part(ServerPlayer p,BlockState s,LabyrinthPlace place,Direction face,double y){
        var kind=s.getValue(HallFurnitureBlock.KIND);var front=s.getValue(HallFurnitureBlock.FACING);
        return switch(kind){
            case HALL_TABLE->face==front&&y>=11/16.&&y<14/16.?"drawer":face==Direction.DOWN&&HallWalkers.lying(p)?"under":null;
            case SLAB->face==Direction.DOWN&&HallWalkers.lying(p)?"under":null;
            case SHOE_BENCH->face==front?"lid":null;
            // The mouth is drawn twelve sixteenths up, under the umbrellas standing out of it: a hand aimed at it meets the outline's
            // side there, or its top.
            case UMBRELLA_STAND->face==Direction.UP||y>=11/16.?"stand":null;
            case COAT_HOOKS->face==front?(y>=11/16.?"shelf":"pocket"):null;
            case COAT_RAIL->face==front?"pocket":null;
            case HALL_CABINET->face==front?"lower":null;
            case HALL_CABINET_TOP->face==Direction.UP?"top":face==front?"upper":null;
            case SUPPLY_CRATE->face==Direction.UP?"lid":null;
            // The flap hangs over the front, high; the pocket is drawn on the right flank, low. The plain canvas under the flap is the pack.
            case PACK_FRAME->face==front&&y>=7/16.?"flap":face==front.getClockWise()&&y<9/16.?"pocket":null;
            case CISTERN_CHAIN->"pull";
            case LOOSE_STONE,LOOSE_STONE_DRAWN->face==front?"behind":null;
            default->null;
        };
    }

    /** A bare hand on a piece with drawers on the plain ground. Returns whether the hand was taken up here. */
    public static boolean handle(ServerPlayer p,BlockHitResult hit){
        if(hit.getType()!=HitResult.Type.BLOCK)return false;
        var l=p.serverLevel();var at=hit.getBlockPos();var s=l.getBlockState(at);var piece=piece(s);
        boolean fountain=piece==null&&fountain(l,at,s);
        if(piece==null&&!fountain&&!DarkHalls.isDark(HouseHands.plain(l,at)))return false;
        if(p.isSpectator()||p.isPassenger()||!p.isAlive()||!p.getMainHandItem().isEmpty()
                ||!p.canInteractWithBlock(at,1.0)||!HouseHands.works(p,at)||HouseHands.plain(l,at)==null)return false;
        if(fountain)return dry(p,l,at);
        if(piece==null){var n=niche(l,at,hit.getDirection());return n!=null&&touch(p,n);}
        var face=hit.getDirection();String slot;
        if(HallFurnitureBlock.is(s)){
            slot=part(p,s,HouseHands.plain(l,at),face,hit.getLocation().y-at.getY());
            if(slot==null)return false;
            return hall(p,l,at,s,piece,slot);
        }
        if(piece.equals("wardrobe")){
            boolean upper=s.getValue(VacantBlock.STAGE)!=0;
            if(face==Direction.UP&&upper)slot="top";
            else if(face.getAxis().isHorizontal()){slot="doors";if(upper)at=at.below();}
            else return false;
        }else{
            // A top is left to whatever lies on it: a desk's papers, a reader's own things.
            if(!face.getAxis().isHorizontal())return false;
            var parts=slots(piece,s);
            slot=parts.size()==1||hit.getLocation().y-at.getY()>=.5?parts.get(0):parts.get(1);
        }
        if((piece.equals("desk")||piece.equals("reading_desk"))&&!ExpeditionInquiry.record(p).getCompound("Books").isEmpty())return false;
        var find=find(l,at,slot);
        if(find==null)return false;
        if(slot.equals("top")&&!(p.onGround()&&p.getY()-(at.getY()-1)>=.42)){say(p,HIGH);return true;}
        // Slice 4: yanked open, a drawer is heard by whoever walks the hall; eased open, crouched, it is not. A stuck one rattles at
        // the first hard pull and comes free at the next with a bang that carries farther; a crouched hand works it open quietly.
        boolean eased=p.isShiftKeyDown(),hard=find.sticks()&&!eased;
        if(hard&&!tugged(p,at)){tug(p,l,at);return true;}
        if(hard)bang(p,l,at);
        else if(!slot.equals("top")){
            l.playSound(null,at,slot.equals("doors")?SoundEvents.WOODEN_DOOR_OPEN:SoundEvents.WOODEN_TRAPDOOR_OPEN,SoundSource.BLOCKS,eased?.18f:.42f,
                    slot.equals("upper")||slot.equals("drawer")||slot.equals("doors")?1.15f:.85f);
            if(!eased)HallWalkers.heard(l,p,at,HallWalkers.LIGHT);
        }
        if(find.store()!=null)return store(p,l,at,slot,find,eased);
        if(find.thing()==null)return bare(p,at,piece,slot,find,eased);
        var data=LabyrinthData.get(p.server);var own=data.stateEntry(HouseHands.STATE,p.getStringUUID());var taken=own.getCompound(RECORD);
        if(taken.getBoolean(find.thing())){say(p,slot.equals("top")?TAKEN_TOP:EMPTIED);return true;}
        if(!p.isShiftKeyDown()){say(p,find.line()+TAKE);return true;}
        if(!stow(p,new ItemStack(DomesticRegistry.find(find.thing())))){say(p,FULL);return true;}
        taken.putBoolean(find.thing(),true);own.put(RECORD,taken);data.setStateEntry(HouseHands.STATE,p.getStringUUID(),own);
        say(p,TAKEN);
        return true;
    }
    /**
     * 0.4.824: a hand on a part of one of the halls' own pieces. The same rules as a drawer: shown to the hand that opened it, a high
     * part only to a reader standing on something, a part underneath only to a reader lying under it, a yank heard and an eased hand
     * not (but a crate's lid is heard either way), and a thing taken crouched, once by each reader. A loose stone is drawn out by a
     * hand and stays out until a crouched hand pushes it home. The chain comes up a pull at a time, for each reader.
     */
    private static boolean hall(ServerPlayer p,ServerLevel l,BlockPos at,BlockState s,String piece,String slot){
        var find=find(l,at,slot);
        if(find==null)return false;
        var kind=s.getValue(HallFurnitureBlock.KIND);boolean eased=p.isShiftKeyDown(),hard=find.sticks()&&!eased;
        if(HIGH_SLOTS.contains(slot)&&!(p.onGround()&&p.getY()-(at.getY()-1)>=.42)){say(p,HIGH);return true;}
        if(hard&&!tugged(p,at)){tug(p,l,at);return true;}
        var data=LabyrinthData.get(p.server);var own=data.stateEntry(HouseHands.STATE,p.getStringUUID());
        if(piece.equals("chain")){
            var turns=own.getCompound(TURNS);String key=HouseHands.plain(l,at).id()+"/chain";int n=turns.getInt(key);
            if(n<CHAIN.size()-1){turns.putInt(key,n+1);own.put(TURNS,turns);data.setStateEntry(HouseHands.STATE,p.getStringUUID(),own);}
            l.playSound(null,at,SoundEvents.CHAIN_STEP,SoundSource.BLOCKS,eased?.25f:.6f,.7f+.1f*n);
            if(!eased)HallWalkers.heard(l,p,at,HallWalkers.LIGHT);
            say(p,CHAIN.get(Math.min(n,CHAIN.size()-1)));return true;
        }
        if(kind==HallFurnitureBlock.Kind.LOOSE_STONE){
            l.setBlock(at,s.setValue(HallFurnitureBlock.KIND,HallFurnitureBlock.Kind.LOOSE_STONE_DRAWN),net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
            l.playSound(null,at,SoundEvents.STONE_HIT,SoundSource.BLOCKS,eased?.3f:.7f,.6f);
            if(!eased)HallWalkers.heard(l,p,at,HallWalkers.LIGHT);
        }else if(hard)bang(p,l,at);
        else if(!UNDER_SLOTS.contains(slot)&&!HIGH_SLOTS.contains(slot)&&kind!=HallFurnitureBlock.Kind.LOOSE_STONE_DRAWN){
            var sound=switch(piece){case "stand"->SoundEvents.ARMOR_EQUIP_GENERIC.value();case "hooks","pack"->SoundEvents.ARMOR_EQUIP_LEATHER.value();
                case "cabinet"->SoundEvents.WOODEN_DOOR_OPEN;default->SoundEvents.WOODEN_TRAPDOOR_OPEN;};
            l.playSound(null,at,sound,SoundSource.BLOCKS,eased?.18f:.42f,piece.equals("crate")?.7f:1.05f);
            // A crate's lid is nailed light and rings however it is lifted.
            if(!eased)HallWalkers.heard(l,p,at,piece.equals("crate")?14:HallWalkers.LIGHT);
            else if(piece.equals("crate"))HallWalkers.heard(l,p,at,HallWalkers.LIGHT);
        }
        var taken=own.getCompound(RECORD);
        boolean had=find.thing()!=null&&taken.getBoolean(find.thing());
        if(kind==HallFurnitureBlock.Kind.LOOSE_STONE_DRAWN&&eased&&(find.thing()==null||had)){
            l.setBlock(at,s.setValue(HallFurnitureBlock.KIND,HallFurnitureBlock.Kind.LOOSE_STONE),net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
            l.playSound(null,at,SoundEvents.STONE_PLACE,SoundSource.BLOCKS,.3f,.7f);
            say(p,"You push the stone back into its place.");return true;
        }
        if(find.store()!=null)return store(p,l,at,slot,find,eased);
        if(find.thing()==null)return bare(p,at,piece,slot,find,eased);
        if(had){say(p,find.after()!=null?find.after():HIGH_SLOTS.contains(slot)?TAKEN_TOP:EMPTIED);return true;}
        if(!eased||kind==HallFurnitureBlock.Kind.LOOSE_STONE){say(p,find.line()+TAKE);return true;}
        if(!stow(p,new ItemStack(DomesticRegistry.find(find.thing())))){say(p,FULL);return true;}
        taken.putBoolean(find.thing(),true);own.put(RECORD,taken);data.setStateEntry(HouseHands.STATE,p.getStringUUID(),own);
        say(p,TAKEN);
        return true;
    }
    /** Into the pack first, then a hotbar slot other than the one in hand, and only then the hand. */
    private static boolean stow(ServerPlayer p,ItemStack stack){
        var inv=p.getInventory();
        for(int i=9;i<36;i++)if(inv.items.get(i).isEmpty()){inv.setItem(i,stack);return true;}
        for(int i=0;i<9;i++)if(i!=inv.selected&&inv.items.get(i).isEmpty()){inv.setItem(i,stack);return true;}
        if(inv.items.get(inv.selected).isEmpty()){inv.setItem(inv.selected,stack);return true;}
        return false;
    }
    private static void say(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line),false);}
}
