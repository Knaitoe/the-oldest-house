package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.ExpeditionInquiry;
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

/**
 * 0.4.824, the House's hands, slice 3 (docs/HOUSE_HANDS_0_4_824.md; docs/superpowers/specs/2026-12-20-house-hands-design.md, 4.2):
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
 */
public final class HouseDrawers {
    private HouseDrawers(){}
    public static final String TAKE=" Nobody would miss it. Crouch, and it is yours.";
    public static final String HIGH="Your fingers reach the edge and no farther. You need something to stand on.";
    public static final String EMPTIED="You have already emptied this one.",TAKEN_TOP="You have already taken what was up here.",
            TAKEN="You take it with you.",FULL="Your hands are full.";
    /** Taken things, by name, in each reader's own entry of {@link HouseHands#STATE}. */
    public static final String RECORD="Taken";
    /** What a part of a piece holds: the line the reader is shown, and the thing in it that may be taken, if there is one. */
    public record Find(String line,@Nullable String thing){}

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
            line("bedroom/chest/upper","Pillowcases, ironed flat, and between two of them a pressed moth."));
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
    private static Map.Entry<String,Find> line(String key,String line){return Map.entry(key,new Find(line,null));}
    private static Map.Entry<String,Find> thing(String key,String line,String thing){return Map.entry(key,new Find(line,thing));}

    /** The kind of piece a block is, if it is one with drawers. */
    public static @Nullable String piece(BlockState s){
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
        return new Find(POOL.get(Math.floorMod(h+n,POOL.size())),null);
    }

    /** A bare hand on a piece with drawers on the plain ground. Returns whether the hand was taken up here. */
    public static boolean handle(ServerPlayer p,BlockHitResult hit){
        if(hit.getType()!=HitResult.Type.BLOCK)return false;
        var l=p.serverLevel();var at=hit.getBlockPos();var s=l.getBlockState(at);var piece=piece(s);
        if(piece==null||p.isSpectator()||p.isPassenger()||!p.isAlive()||!p.getMainHandItem().isEmpty()
                ||p.distanceToSqr(Vec3.atCenterOf(at))>16||!HouseHands.works(p,at)||HouseHands.plain(l,at)==null)return false;
        var face=hit.getDirection();String slot;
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
        // Slice 4: yanked open, a drawer is heard by whoever walks the hall; eased open, crouched, it is not.
        boolean eased=p.isShiftKeyDown();
        if(!slot.equals("top")){
            l.playSound(null,at,slot.equals("doors")?SoundEvents.WOODEN_DOOR_OPEN:SoundEvents.WOODEN_TRAPDOOR_OPEN,SoundSource.BLOCKS,eased?.18f:.42f,
                    slot.equals("upper")||slot.equals("drawer")||slot.equals("doors")?1.15f:.85f);
            if(!eased)HallWalkers.heard(l,p,at,HallWalkers.LIGHT);
        }
        if(find.thing()==null){say(p,find.line());return true;}
        var data=LabyrinthData.get(p.server);var own=data.stateEntry(HouseHands.STATE,p.getStringUUID());var taken=own.getCompound(RECORD);
        if(taken.getBoolean(find.thing())){say(p,slot.equals("top")?TAKEN_TOP:EMPTIED);return true;}
        if(!p.isShiftKeyDown()){say(p,find.line()+TAKE);return true;}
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
