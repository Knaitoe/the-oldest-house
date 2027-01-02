package io.github.knaitoe.theoldesthouse.labyrinth;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.network.*;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
/** Personal, saved native action accounts. World changes never substitute for another reader's actions. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class LiteraryVignettes {
    public static final String OWNER="LiteraryReader",KEY="LiteraryOriginal",PLACE="LiteraryPlace";
    public static final ResourceLocation CHILD=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"literary_child_scale");
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private record Crawl(ServerPlayer p,Pose forced,Pose displayed){}
    private static final Map<UUID,Crawl> CRAWLS=new HashMap<>();
    /** 0.4.767: readers who have just come into the game, and how many passes each has waited for the place they stand in to load. */
    private static final Map<UUID,Integer> RETURNED=new HashMap<>();
    /** 0.4.854: readers who have left the game inside a story that keeps its day in memory, and the very day they left. */
    private static final Map<UUID,java.lang.ref.WeakReference<Object>> AWAY=new HashMap<>();
    private LiteraryVignettes(){}
    private static String state(LabyrinthPlace place){return "literary_0436_"+place.id();}
    public static String stateId(LabyrinthPlace place){return state(place);}
    /** Every reader with a saved part in a scene. */
    static Set<String> readers(LabyrinthData d,LabyrinthPlace place){var keys=new HashSet<>(d.state(state(place)).getAllKeys());keys.removeIf(k->k.startsWith("World"));return keys;}
    public static CompoundTag personal(LabyrinthData d,UUID p,LabyrinthPlace place){return d.stateEntry(state(place),p.toString());}
    public static void save(LabyrinthData d,UUID p,LabyrinthPlace place,CompoundTag own){d.setStateEntry(state(place),p.toString(),own);}
    /** 0.4.671: every reader with a record of their own for a place, here or not, however they came to it. */
    public static Set<UUID> keepers(LabyrinthData d,LabyrinthPlace place){
        var out=new HashSet<UUID>();for(var key:d.stateKeys(state(place))){try{out.add(UUID.fromString(key));}catch(IllegalArgumentException ignored){}}return out;
    }
    /**
     * 0.4.568 (run 1599): saves what a handler changed in the copy of the reader's record it was handed ({@code before} is that copy as
     * it was handed over), laid key by key over the record as it stands now. A handler may write the record through reads of its own as
     * well, and saving the old copy whole put those writes back as they were: A Place for You never kept who the reader had talked to,
     * so each person's first conversation came round again every time they were spoken to. A copy left unchanged saves nothing.
     */
    static void saveOver(LabyrinthData d,UUID p,LabyrinthPlace place,CompoundTag before,CompoundTag own){
        if(own.equals(before))return;
        var now=personal(d,p,place);
        for(var key:before.getAllKeys())if(!own.contains(key))now.remove(key);
        for(var key:own.getAllKeys()){var value=own.get(key);if(value!=null&&!value.equals(before.get(key)))now.put(key,value.copy());}
        save(d,p,place,now);
    }
    /**
     * 0.4.542: whether this reader's ending in a scene has landed without an account they have read ("Ended"): the Pell house's at first
     * light, after Tilly answered or came out. The scene is over for them as surely as one they resolved.
     */
    public static boolean ended(LabyrinthData d,UUID p,LabyrinthPlace place){return LiteraryRooms.isLiterary(place)&&personal(d,p,place).getBoolean("Ended");}
    public static CompoundTag shared(LabyrinthData d,LabyrinthPlace place){return d.stateEntry(state(place),"World");}
    public static void shared(LabyrinthData d,LabyrinthPlace place,CompoundTag s){d.setStateEntry(state(place),"World",s);}
    /**
     * 0.4.562 (owner, 13 November: "All multiplayer vignettes should be hooked through that system. If full"): the lake nights, each
     * a night shared by whoever is at that lake, keep one to a copy (SceneInstances). The original's is the record it always was; a
     * copy's is kept beside it, so a copy's canoes, cast, clock and Stacey are its own. He Did It's house keeps one to a copy the same way:
     * each party's evening, beat and bolts are its own.
     */
    private static final Set<LabyrinthPlace> PER_COPY=java.util.EnumSet.of(LabyrinthPlace.MOVIE_NIGHT,LabyrinthPlace.COSTUME_NIGHT,LabyrinthPlace.WINTER_LAKE,LabyrinthPlace.HE_DID_IT);
    public static boolean perCopy(@Nullable LabyrinthPlace place){return place!=null&&PER_COPY.contains(place);}
    public static CompoundTag shared(LabyrinthData d,LabyrinthPlace place,int copy){return copy<=0?shared(d,place):d.stateEntry(state(place),"World@"+copy);}
    public static void shared(LabyrinthData d,LabyrinthPlace place,int copy,CompoundTag s){if(copy<=0)shared(d,place,s);else d.setStateEntry(state(place),"World@"+copy,s);}
    /** The copy whose night a reader's is: the one they stand in (or keep) at a lake night, else the original's. */
    public static int copy(ServerPlayer p,LabyrinthPlace place){return perCopy(place)?SceneInstances.of(p,place):0;}
    /** The copy standing at a base, at a lake night; else the original's. */
    public static int copy(net.minecraft.server.MinecraftServer s,LabyrinthPlace place,@Nullable BlockPos base){return perCopy(place)?SceneInstances.copyAt(s,place,base):0;}
    /** A reader's own night's record at a lake night (the original's anywhere else). */
    public static CompoundTag shared(ServerPlayer p,LabyrinthPlace place){return shared(LabyrinthData.get(p.server),place,copy(p,place));}
    public static void shared(ServerPlayer p,LabyrinthPlace place,CompoundTag s){shared(LabyrinthData.get(p.server),place,copy(p,place),s);}
    public static boolean participant(ServerPlayer p){return p.isAlive()&&p.gameMode.getGameModeForPlayer()!=GameType.SPECTATOR&&!FinaleProgress.terminal(FinaleProgress.phase(p.server,p.getUUID()));}
    public static @Nullable BlockPos base(ServerPlayer p,LabyrinthPlace place){if(place==LabyrinthPlace.LAKE_HOUSE)return LakeHouse.readerBase(p);if(SceneInstances.copyable(place))return SceneInstances.base(p,place);if(place==LabyrinthPlace.BORRASCA)return BorrascaSites.base(p.server,p.getUUID());if(place==LabyrinthPlace.FAMILY_COPY||place==LabyrinthPlace.OLD_CABIN)return LiteraryCopies.base(p.server,p.getUUID(),place);var o=HouseSavedData.get(p.server).houseOrigin();return o==null?null:LabyrinthPlaces.base(o,place);}
    public static boolean inside(ServerPlayer p,LabyrinthPlace place){if(place==LabyrinthPlace.BORRASCA)return participant(p)&&BorrascaSites.inside(p);
        // 0.4.767: the dimension is asked first. Finding the base copies the scene's record of copies, and some forty tick
        // handlers ask this of every player, most of whom are nowhere near.
        if(!p.level().dimension().equals(NovelRooms.dimension(place)))return false;
        var b=base(p,place);return participant(p)&&b!=null&&(place==LabyrinthPlace.FAMILY_COPY||place==LabyrinthPlace.OLD_CABIN?LiteraryCopies.contains(p.server,p.getUUID(),place,p.position()):IndianLakeRooms.bounds(b,place).contains(p.position()));}
    public static @Nullable LabyrinthPlace current(ServerPlayer p){
        // 0.4.767: nobody outside the House's dimensions is in a story (Drisking and the lake both ask for one), and taking part
        // is asked once, not four times.
        if(!HouseDimensions.isHouseDimension(p.level().dimension())||!participant(p))return null;
        if(BorrascaSites.inside(p))return LabyrinthPlace.BORRASCA;if(LakeHouse.inside(p))return LabyrinthPlace.LAKE_HOUSE;var copy=LiteraryCopies.placeAt(p.server,p.blockPosition());if(copy!=null&&inside(p,copy))return copy;var o=HouseSavedData.get(p.server).houseOrigin();if(o==null)return null;var place=LabyrinthPlaces.placeAt(o,p.blockPosition());return LiteraryRooms.isLiterary(place)&&inside(p,place)?place:null;}
    /** 0.4.185: a room a reader's win took from them (Usher's house, once they saw it go into the tarn) never comes to them again. */
    public static final String GONE="RoomGone0185";
    public static boolean gone(LabyrinthData d,UUID p,LabyrinthPlace place){return place!=null&&LiteraryRooms.isLiterary(place)&&personal(d,p,place).getBoolean(GONE);}
    public static boolean canDeal(LabyrinthData d,UUID p,LabyrinthPlace place){if(!LiteraryRooms.isLiterary(place))return false;if(gone(d,p,place))return false;if(LiteraryCabinChoices.closed(d,p,place))return false;
        // 0.4.407: the drawing is held on every visit, each visit a year, after its story is had as before it.
        var story=WitnessAccount.Story.of(place.id());if(story!=null&&WitnessAccount.has(d,p,story)&&place!=LabyrinthPlace.THE_DRAWING&&place!=LabyrinthPlace.CORNER_HOUSE)return false;
        if(place==LabyrinthPlace.ELK_FAN&&!personal(d,p,LabyrinthPlace.ELK_LOT).getBoolean("Ready"))return false;
        // 0.4.207: the deeper passages only open for a reader who has already retraced Ted the Caver's squeeze.
        if(place==LabyrinthPlace.PITT&&!WitnessAccount.has(d,p,WitnessAccount.Story.TED_CAVER))return false;
        // 0.4.310: the county road only after the tunnel; a reader she caught there is not given it again.
        if(place==LabyrinthPlace.DEER_ROAD&&!DeerRoad.dealable(d,p))return false;
        // 0.4.333: the state route only after the yard; once each.
        if(place==LabyrinthPlace.STATE_ROUTE&&!StateRoute.dealable(d,p))return false;
        if(place==LabyrinthPlace.MARSH_SUPPER&&!MarshSupper.dealable(d,p))return false;
        if(place==LabyrinthPlace.THE_DRAWING&&!Drawing.dealable(d,p))return false;
        if(place==LabyrinthPlace.CORNER_HOUSE&&!Corner.dealable(d,p))return false;
        if(place==LabyrinthPlace.TALL_GRASS&&!TallGrass.dealable(d,p))return false;
        if(place==LabyrinthPlace.GROWING_THINGS&&!GrowingThings.dealable(d,p))return false;
        if(place==LabyrinthPlace.LAST_CROSSING&&!LastCrossing.dealable(d,p))return false;
        if(place==LabyrinthPlace.PINEHOOK&&!Pinehook.dealable(d,p))return false;
        // 0.4.464: Bike night is not dealt until its night can be finished.
        if(place==LabyrinthPlace.BIKE_NIGHT&&!BikeNight.dealable(d,p))return false;
        // 0.4.518: the Pell house was not dealt until it could be finished; 0.4.541, it is, and never again after a reader's ending.
        if(place==LabyrinthPlace.PELL_HOUSE&&!PellHouse.dealable(d,p))return false;
        // 0.4.549: The Ones Already Inside is not dealt until its story can be finished.
        if(place==LabyrinthPlace.ONES_INSIDE&&!LodgingHouse.dealable(d,p))return false;
        // 0.4.621: A Little Longer is not dealt until its evening can be played.
        if(place==LabyrinthPlace.LITTLE_LONGER&&!Longer.dealable(d,p))return false;
        // 0.4.643: A sort of thing is dealt from depth twelve.
        if(place==LabyrinthPlace.SLEEPING_KING&&!King.dealable(d,p))return false;
        // 0.4.663: Not Yet is not dealt until part 3.
        if(place==LabyrinthPlace.NOT_YET&&!NotYet.dealable(d,p))return false;
        // 0.4.668: Last Seen is dealt from depth eight.
        if(place==LabyrinthPlace.LAST_SEEN&&!LastSeen.dealable(d,p))return false;
        // 0.4.749: the waxworks is not dealt until part 2.
        if(place==LabyrinthPlace.WAXWORKS&&!Waxworks.dealable(d,p))return false;
        // 0.4.754: the cold room is not dealt until part 4.
        if(place==LabyrinthPlace.COLD_ROOM&&!ColdRoom.dealable(d,p))return false;
        // 0.4.770: Until Evening is not dealt until its story can be finished.
        if(place==LabyrinthPlace.UNTIL_EVENING&&!UntilEvening.dealable(d,p))return false;
        // 0.4.779: Tether is not dealt until its story can be finished. 0.4.780: from depth 8 once the growl has been heard, or to a
        // committed reader coming back to their beat (Tether.dealable).
        if(place==LabyrinthPlace.TETHER&&!Tether.dealable(d,p))return false;
        // 0.4.812: Starward once Tether is finished.
        if(place==LabyrinthPlace.STARWARD&&!Starward.dealable(d,p))return false;
        // 0.4.807: the Repair Visit from depth 4.
        if(place==LabyrinthPlace.REPAIR_VISIT&&!RepairVisit.dealable(d,p))return false;
        if(place==LabyrinthPlace.OTHER_PLATFORM&&!OtherPlatform.dealable(d,p))return false;
        if(place==LabyrinthPlace.NIGHT_COLLECTION&&!NightCollection.dealable(d,p))return false;
        if(place==LabyrinthPlace.GOOD_NIGHT_OUT&&!GoodNightOut.dealable(d,p))return false;
        if(place==LabyrinthPlace.OFF_SEASON&&!OffSeason.dealable(d,p))return false;
        if(place==LabyrinthPlace.HE_DID_IT&&!HeDidIt.dealable(d,p))return false;
        // 0.4.672: Fallow is not dealt until part 2.
        if(place==LabyrinthPlace.FALLOW&&!Fallow.dealable(d,p))return false;
        // 0.4.707: The list is dealt from ten crossings down; 0.4.826: until the reader's four nights are over.
        if(place==LabyrinthPlace.THE_LIST&&!TheList.dealable(d,p))return false;
        // 0.4.218: the street is dealt only to a reader who has a companion following them.
        if(place==LabyrinthPlace.REPLACEMENT&&!Replacement.hasCompanion(d,p))return false;
        // 0.4.209: the dark halls' horrors are dealt only in the dark band.
        if(DarkHalls.horror(place)&&d.returnDepth(p)<DarkHalls.DARK_DEPTH)return false;
        if(place==LabyrinthPlace.FAMILY_COPY||place==LabyrinthPlace.OLD_CABIN)return d.isReady("literary_copy_"+p+"_"+place.id())&&!personal(d,p,place).getBoolean("Completed");
        return place.kind()==LabyrinthPlace.Kind.RECURRING||!personal(d,p,place).getBoolean("Completed");}
    public static void onArrive(ServerPlayer p,LabyrinthPlace place){if(place==LabyrinthPlace.LAKE_HOUSE_EMPTY)place=LabyrinthPlace.LAKE_HOUSE;if(!LiteraryRooms.isLiterary(place)||!participant(p))return;RETURNED.remove(p.getUUID());AWAY.remove(p.getUUID());var d=LabyrinthData.get(p.server);var own=personal(d,p.getUUID(),place);FriendlyNpcWarnings.enter(own);
        int visit=own.getInt("Visit");if(place==LabyrinthPlace.BORRASCA){BorrascaStory.arrive(p,own);save(d,p.getUUID(),place,own);return;}if(place==LabyrinthPlace.LAKE_HOUSE)own.putBoolean("LakeFreshVisit",visit==0||own.getBoolean("LakeDeparted"));if(visit==0||own.getInt("Beat")>=visit&&(place!=LabyrinthPlace.LAKE_HOUSE||own.getBoolean("LakeDeparted")))own.putInt("Visit",visit+1);own.putBoolean("Here",true);own.putInt("Present",0);own.putInt("ThisVisitTicks",0);own.putInt("ExamineTicks",0);own.putInt("FanTicks",0);own.putInt("StillTicks",0);own.putBoolean("Betrayed",false);own.remove("LastPosition");own.remove("CameraLease");own.putBoolean("Interrupted",false);
        save(d,p.getUUID(),place,own);if(place==LabyrinthPlace.FAMILY_COPY||place==LabyrinthPlace.OLD_CABIN)LiteraryCopies.arrived(p,place);
        if (place == LabyrinthPlace.HOLY_RABBIT && !rabbitCommitted(own)) {
            own.putBoolean("Committed", false);
            save(d, p.getUUID(), place, own);
        }
        if (place == LabyrinthPlace.CHILD_ROOM) { ChildRoom.arrive(p, own); save(d, p.getUUID(), place, own); }
        if (place == LabyrinthPlace.MOVIE_NIGHT) { MovieNight.arrive(p, own); save(d, p.getUUID(), place, own); MovieNight.canoes(p, base(p, place)); MovieNight.piling(p.serverLevel(), base(p, place)); }
        if (place == LabyrinthPlace.COSTUME_NIGHT) { CostumeNight.arrive(p, own); save(d, p.getUUID(), place, own); }
        if (place == LabyrinthPlace.WINTER_LAKE) { WinterLake.arrive(p, own); save(d, p.getUUID(), place, own); }
        if (place == LabyrinthPlace.ELK_CARCASSES) { ElkHunt.arrive(p, own); save(d, p.getUUID(), place, own); }
        if (place == LabyrinthPlace.END_WORLD_CABIN) { CabinBargain.arrive(p, own); save(d, p.getUUID(), place, own); }
        if (place == LabyrinthPlace.THREE_FINGERS) { ThreeFingers.arrive(p, own); save(d, p.getUUID(), place, own); }
        if (place == LabyrinthPlace.GHOSTS_SET) { GhostsSet.arrive(p, own); save(d, p.getUUID(), place, own); }
        if (place == LabyrinthPlace.WHEEL) { WheelHouse.arrive(own); save(d, p.getUUID(), place, own); }
        if (place == LabyrinthPlace.WINCHESTER) { WinchesterHouse.arrive(p, base(p, place), own); save(d, p.getUUID(), place, own); }
        if (place == LabyrinthPlace.MAPPING_INTERIOR) { MappingNights.arrive(p, base(p, place), own); save(d, p.getUUID(), place, own); }
        if (place == LabyrinthPlace.DEVILS_ROCK) { DevilsRockNights.arrive(p, base(p, place), own); save(d, p.getUUID(), place, own); }
        if (place == LabyrinthPlace.LAKE_HOUSE) { LakeHouse.arrive(p, own); save(d, p.getUUID(), place, own); }
        if(UncannyRooms.isUncanny(place)){UncannyStories.come(p,place,own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.DARE_IN_THE_DARK){DareInTheDark.arrive(p,own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.FEET_UP){FeetUp.arrive(p,own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.WHISTLERS){LookoutNight.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.WORK_PRINT){WorkPrint.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.POLAROID_TRAIL){PolaroidTrail.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.LEFT_RIGHT){LeftRightGame.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.DEAD_AIR){DeadAirGame.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.PITT){PittGame.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.CLOSING_HALL){ClosingHall.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.STOREROOM){Storeroom.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.STILLNESS){Stillness.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.LINE){Line.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.OWN_LIGHT){OwnLight.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.POLYBIUS){Polybius.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.LAST_SWIMMER){LastSwimmer.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.VACANT_POSSESSION){VacantPossession.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.PEOPLE_LIGHTS){PeopleLights.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.PLACE_FOR_YOU){PlaceForYou.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.SECOND_PERSON){SecondPerson.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.DEER_ROAD){DeerRoad.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.STATE_ROUTE){StateRoute.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.MARSH_SUPPER){MarshSupper.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.THE_DRAWING){Drawing.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.CORNER_HOUSE){Corner.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.BLACK_CITY){BlackCity.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.KEPT){Kept.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.NOT_YET){NotYet.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.LAST_SEEN){LastSeen.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.WAXWORKS){Waxworks.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.COLD_ROOM){ColdRoom.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.UNTIL_EVENING){UntilEvening.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.TETHER){Tether.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.STARWARD){Starward.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.REPAIR_VISIT){RepairVisit.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.OTHER_PLATFORM){OtherPlatform.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.NIGHT_COLLECTION){NightCollection.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.GOOD_NIGHT_OUT){GoodNightOut.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.OFF_SEASON){OffSeason.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.HE_DID_IT){HeDidIt.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.FALLOW){Fallow.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.THE_LIST){var before=own.copy();TheList.arrive(p,base(p,place),own);saveOver(d,p.getUUID(),place,before,own);}
        if(place==LabyrinthPlace.LAST_ORDERS){LastOrders.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.BIKE_NIGHT){BikeNight.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.PELL_HOUSE){PellHouse.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.ONES_INSIDE){LodgingHouse.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.LITTLE_LONGER){Longer.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.SLEEPING_KING){King.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.TALL_GRASS){TallGrass.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.GROWING_THINGS){GrowingThings.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.LAST_CROSSING){LastCrossing.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.PINEHOOK){Pinehook.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
        if(place==LabyrinthPlace.REPLACEMENT){Replacement.arrive(p,base(p,place),own);save(d,p.getUUID(),place,own);}
    }
    public static ItemStack mark(ServerPlayer p,LabyrinthPlace place,String key,ItemStack item){var s=VignetteYields.mark(item.copy(),place.id());CustomData.update(DataComponents.CUSTOM_DATA,s,t->{t.putUUID(OWNER,p.getUUID());t.putString(KEY,key);t.putString(PLACE,place.id());});if(place==LabyrinthPlace.BORRASCA&&key.equals("Evidence"))BorrascaStory.markEvidence(p,s);Keepsakes.inscribe(s,place,key);return s;}
    public static void give(ServerPlayer p,ItemStack s){if(p.getInventory().add(s))return;var e=new ItemEntity(p.serverLevel(),p.getX(),p.getY()+.2,p.getZ(),s);e.setTarget(p.getUUID());p.serverLevel().addFreshEntity(e);}
    public static void reward(ServerPlayer p,LabyrinthPlace place,CompoundTag own,String key,ItemStack s){if(own.getBoolean("Yield_"+key))return;own.putBoolean("Yield_"+key,true);save(LabyrinthData.get(p.server),p.getUUID(),place,own);give(p,mark(p,place,key,s));}
    public static void ready(ServerPlayer p,LabyrinthPlace place,CompoundTag own,String outcome){if(!own.getBoolean("Ready")){own.putBoolean("Ready",true);own.putString("Outcome",outcome);if(!UncannyRooms.isUncanny(place))p.displayClientMessage(Component.literal(place==LabyrinthPlace.BORRASCA?"Her name is with you. The Tree is still down the trail.":readyLine(place,own)),false);}own.putInt("Beat",own.getInt("Visit"));}
    /** 0.4.241: the ready line names the first paper when the reader has not read it, since the account answers it. */
    static String readyLine(LabyrinthPlace place,CompoundTag own){
        if(own.getBoolean("Read_Source"))return "The last account is here. Read it before you leave.";
        var source=LiteraryTexts.source(place).get(DataComponents.WRITTEN_BOOK_CONTENT);
        return "The last account is here. It answers \""+(source==null?"the first paper":source.title().raw())+"\", which you have not read yet.";
    }
    public static void open(ServerPlayer p,LabyrinthPlace place,String key,ItemStack book,BlockPos surface){open(p,place,personal(LabyrinthData.get(p.server),p.getUUID(),place),key,book,surface);}
    static void open(ServerPlayer p,LabyrinthPlace place,CompoundTag own,String key,ItemStack book,BlockPos surface){if(!inside(p,place)||p.distanceToSqr(surface.getCenter())>36)return;var d=LabyrinthData.get(p.server);String slot="Original_"+key;
        if(!own.contains(slot)){var first=place==LabyrinthPlace.CHILD_ROOM&&key.equals("Source")?VignetteTailoring.childCard(p,book):book;own.put(slot,mark(p,place,key,first).save(p.registryAccess()));}var original=ItemStack.parseOptional(p.registryAccess(),own.getCompound(slot));save(d,p.getUUID(),place,own);
        p.openMenu(new SimpleMenuProvider((id,inv,who)->new Pages(id,p,place,key,original,true,true,surface),original.getHoverName()));if(p.containerMenu instanceof Pages pages)pages.opened(own);}
    public static final class Pages extends LecternMenu {
        private final ServerPlayer reader;private final LabyrinthPlace place;private final String key;private final ItemStack book;private final boolean owned,surface;private final BlockPos at;
        Pages(int id,ServerPlayer p,LabyrinthPlace place,String key,ItemStack book,boolean owned,boolean surface,BlockPos at){super(id,container(book),new SimpleContainerData(1));this.reader=p;this.place=place;this.key=key;this.book=book.copy();this.owned=owned;this.surface=surface;this.at=at;}
        private static Container container(ItemStack s){var c=new SimpleContainer(1);c.setItem(0,s.copy());return c;}
        public ItemStack original(){return book.copy();}
        private boolean breakfast(){var c=book.get(DataComponents.CUSTOM_DATA);return c!=null&&c.copyTag().getBoolean(UncannyBreakfast.VIEW);}
        @Override public void clicked(int slot,int button,net.minecraft.world.inventory.ClickType type,Player who){if(!breakfast())super.clicked(slot,button,type,who);}
        @Override public ItemStack quickMoveStack(Player who,int slot){return breakfast()?ItemStack.EMPTY:super.quickMoveStack(who,slot);}
        @Override public boolean clickMenuButton(Player who,int button){if(who!=reader||!participant(reader)||(surface&&(!inside(reader,place)||reader.distanceToSqr(at.getCenter())>36)))return false;var d=LabyrinthData.get(reader.server);var own=personal(d,reader.getUUID(),place);
            var menuData=book.get(DataComponents.CUSTOM_DATA);if(menuData!=null&&menuData.copyTag().getBoolean(UncannyBreakfast.VIEW)){
                if(button>=UncannyBreakfast.ORDER)return UncannyBreakfast.button(reader,book,button);
                if(button==3)return false;
            }
            var custom=book.get(DataComponents.CUSTOM_DATA);if(surface&&custom!=null&&custom.copyTag().getBoolean(UncannyReading.VIEW)&&(button==3||button>=400))return UncannyReading.button(reader,place,own,at,book,button);
            if(button==3){if(!surface||!owned||own.getBoolean("Taken_"+key))return false;own.putBoolean("Taken_"+key,true);save(d,reader.getUUID(),place,own);give(reader,book.copy());return true;}
            if(!super.clickMenuButton(who,button))return false;if(getPage()==book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().size()-1)reached(d,own);return true;}
        /** A one-page paper has no page to turn to, and the lectern sends nothing for it: opening it is reading it to the end. */
        public void opened(){opened(personal(LabyrinthData.get(reader.server),reader.getUUID(),place));}
        /** Marks the record the caller still holds and will save, so the read is not lost to a stale copy. */
        void opened(CompoundTag own){if(book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().size()>1||!participant(reader)||surface&&(!inside(reader,place)||reader.distanceToSqr(at.getCenter())>36))return;reached(LabyrinthData.get(reader.server),own);}
        private void reached(LabyrinthData d,CompoundTag own){if(owned){own.putBoolean("Read_"+key,true);if(key.equals("Source")&&!own.getBoolean("Hint0505")&&LiteraryTexts.hint(place)!=null){own.putBoolean("Hint0505",true);reader.displayClientMessage(Component.literal(LiteraryTexts.hint(place)).withStyle(net.minecraft.ChatFormatting.GRAY,net.minecraft.ChatFormatting.ITALIC),false);}if(place==LabyrinthPlace.BORRASCA)BorrascaStory.read(reader,key,own);if(key.startsWith("Diary")){int index=Integer.parseInt(key.substring(5));own.putInt("DiaryRead",own.getInt("DiaryRead")|(1<<index));if(own.getInt("DiaryRead")==255)DevilsRockNights.pagesRead(reader,own);}
                // An account answers its source: said aloud, rather than silently not counting.
                if(place!=LabyrinthPlace.BORRASCA&&!UncannyRooms.isUncanny(place)&&key.equals("Ending")&&own.getBoolean("Ready")&&!own.getBoolean("Read_Source")&&!own.getBoolean("Completed")){var source=LiteraryTexts.source(place).get(DataComponents.WRITTEN_BOOK_CONTENT);
                    reader.displayClientMessage(Component.literal("This account answers \""+(source==null?"the first paper":source.title().raw())+"\". You have not read that."),false);}
                if(place!=LabyrinthPlace.BORRASCA&&place!=LabyrinthPlace.MOTION_LIGHT&&key.equals("Ending")&&inside(reader,place)&&(UncannyRooms.isUncanny(place)||own.getBoolean("Read_Source"))&&own.getBoolean("Ready")&&!own.getBoolean("Completed")){var story=WitnessAccount.Story.of(place.id());if(story!=null){WitnessAccount.resolve(reader,story,own.getString("Outcome"));own.putBoolean("Completed",true);d.setCompleted(place.id(),true);finishReward(reader,place,own);}else if(place==LabyrinthPlace.PITT){own.putBoolean("Completed",true);}}
                save(d,reader.getUUID(),place,own);
            }}
    }
    private static void finishReward(ServerPlayer p,LabyrinthPlace place,CompoundTag own){if(UncannyRooms.isUncanny(place)){UncannyStories.finishReward(p,place,own);return;}switch(place){case ELK_CARCASSES->ContestTrades.hides(p);case ELK_FAN->reward(p,place,own,"Tooth",new ItemStack(LiteraryRegistry.TOOTH.get()));case WHEEL->reward(p,place,own,"Key",new ItemStack(LiteraryRegistry.KEY.get()));case END_WORLD_CABIN->{if(!own.getBoolean("Bargain0451"))reward(p,place,own,"Jar",new ItemStack(LiteraryRegistry.JAR.get()));else if(own.getBoolean("Sacrificed"))reward(p,place,own,"Globe",new ItemStack(LiteraryRegistry.SNOW_GLOBE.get()));else reward(p,place,own,"CrackedGlobe",new ItemStack(LiteraryRegistry.CRACKED_GLOBE.get()));}case USHER->{reward(p,place,own,"Stone",new ItemStack(LiteraryRegistry.USHER_STONE.get()));UsherStory.afterAccount(p,own);}case ELK_LOT->{reward(p,place,own,"Cap",ElkFollows.cap());ElkFollows.payTab(p,own);}case GHOSTS_SET->reward(p,place,own,"Film",playable(p,new ItemStack(LiteraryRegistry.FILM.get()),"family_film"));case HOLY_RABBIT->{reward(p,place,own,"Knife",new ItemStack(LiteraryRegistry.KNIFE.get()));reward(p,place,own,"RabbitFoot",new ItemStack(Items.RABBIT_FOOT));}case POLYBIUS->{reward(p,place,own,"ServiceKey",new ItemStack(PolybiusRegistry.SERVICE_KEY.get()));Polybius.teach(p);}case LAST_ORDERS->{reward(p,place,own,"Chalk",new ItemStack(BarRegistry.HOUSE_CHALK.get()));reward(p,place,own,"Darts",new ItemStack(BarRegistry.DART_TIN.get()));LastOrders.teach(p);}case PELL_HOUSE->reward(p,place,own,"CaneTip",new ItemStack(PellRegistry.CANE_TIP.get()));case THE_LIST->{if(own.getBoolean("WentIn"))reward(p,place,own,"Strip",Keepsakes.named(Items.STRING,"A strip of the feed sack"));else reward(p,place,own,"Page",Keepsakes.named(Items.PAPER,"A page from Amber's notebook"));}default->{}}
    }
    private static ItemStack playable(ServerPlayer p,ItemStack stack,String song){return stack;}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void collected(PlayerInteractEvent.RightClickItem e){if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p))return;var s=p.getItemInHand(e.getHand());var custom=s.get(DataComponents.CUSTOM_DATA);if(custom==null||!s.has(DataComponents.WRITTEN_BOOK_CONTENT))return;var t=custom.copyTag();var place=LabyrinthPlace.byId(t.getString(PLACE));if(!LiteraryRooms.isLiterary(place)||!t.contains(KEY))return;boolean own=t.hasUUID(OWNER)&&t.getUUID(OWNER).equals(p.getUUID());p.openMenu(new SimpleMenuProvider((id,inv,who)->new Pages(id,p,place,t.getString(KEY),s.copy(),own,false,p.blockPosition()),s.getHoverName()));if(p.containerMenu instanceof Pages pages)pages.opened();e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void click(PlayerInteractEvent.RightClickBlock e){if(e.isCanceled()||e.getHand()!=InteractionHand.MAIN_HAND||!(e.getEntity() instanceof ServerPlayer p))return;var place=current(p);if(place==null||p.distanceToSqr(e.getPos().getCenter())>36)return;
        if(place==LabyrinthPlace.ELK_CARCASSES)CarcassHunt.noise(p,e.getPos());var b=base(p,place);var rel=e.getPos().subtract(b);var d=LabyrinthData.get(p.server);var own=personal(d,p.getUUID(),place);boolean handled=false;
        // A saved elk lot keeps its old source and ending until it is re-carved (0.4.78).
        boolean oldLot=place==LabyrinthPlace.ELK_LOT&&!ElkLot.built(d,b);
        if(place==LabyrinthPlace.SECOND_WAITRESS&&(rel.equals(LiteraryRooms.source(place))||rel.equals(LiteraryRooms.ending(place)))){handled=UncannyDiner.counter(p,b,rel);}
        else if(UncannyRooms.isUncanny(place)&&rel.equals(LiteraryRooms.source(place))){UncannyReading.open(p,place,own,e.getPos());handled=true;}
        else if(place==LabyrinthPlace.BORRASCA&&own.getInt("Visit")>=2&&rel.equals(BorrascaRooms.SOURCE)){open(p,place,own,"ContentNote",BorrascaTexts.contentNote(),e.getPos());handled=true;}
        // 0.4.203: the rental card has the reader's own name on its borrower's line.
        // 0.4.212: once the tag has been read, the tag on the knot is where the reader takes hold of the line (and pulls on it).
        else if(place==LabyrinthPlace.LINE&&rel.equals(LineSite.TAG)&&own.getBoolean("Read_Source")){handled=Line.click(p,b,rel,own);}
        else if(place==LabyrinthPlace.STOREROOM&&rel.equals(StoreroomSite.LIST)){open(p,place,own,"Source",Storeroom.list(p,own),e.getPos());handled=true;}
        else if(place==LabyrinthPlace.CLOSING_HALL&&rel.equals(ClosingHallSite.DRAWING)){open(p,place,own,"Source",ClosingHallTexts.source(),e.getPos());ClosingHall.drawing(p,b);handled=true;}
        // 0.4.218: the newest poster on the pole is in the reader's own hand, for their own companion.
        // 0.4.819: the parents' note says "you" to a sitter on their own.
        else if(place==LabyrinthPlace.HE_DID_IT&&rel.equals(SitterSite.SOURCE)){open(p,place,own,"Source",HeDidItTexts.source(HeDidIt.group(p.server,b).size()<=1),e.getPos());handled=true;}
        else if(place==LabyrinthPlace.REPLACEMENT&&rel.equals(ReplacementSite.POSTER)){open(p,place,own,"Source",ReplacementTexts.source(p.getGameProfile().getName(),own),e.getPos());handled=true;}
        // 0.4.274: the book on the shelf; its opening is the first paper, and after that it opens at its latest page.
        else if(place==LabyrinthPlace.SECOND_PERSON&&rel.equals(SecondPersonSite.BOOK)&&SecondPersonBlock.is(p.serverLevel().getBlockState(e.getPos()),SecondPersonBlock.Kind.BOOK)){if(own.getBoolean("Read_Source"))handled=SecondPerson.book(p,b,own);else{open(p,place,own,"Source",SecondPersonTexts.source(),e.getPos());handled=true;}}
        // 0.4.257: the place card at the reader's place has their own name on it, in Mara's hand.
        else if(place==LabyrinthPlace.PLACE_FOR_YOU&&rel.equals(PlaceForYouSite.CARD)&&PlaceForYouBlock.is(p.serverLevel().getBlockState(e.getPos()),PlaceForYouBlock.Kind.CARD)){open(p,place,own,"Source",PlaceForYouTexts.source(p.getGameProfile().getName()),e.getPos());handled=true;}
        else if(place==LabyrinthPlace.WORK_PRINT&&rel.equals(WorkPrintShop.CARD)){open(p,place,own,"Source",WorkPrintTexts.source(p.getGameProfile().getName()),e.getPos());handled=true;}
        // 0.4.333: the mailbox across the state route gives up the key and its note; the fence is for calling the gaps. The gate is its way on (StateRoute.padlocked).
        else if(place==LabyrinthPlace.STATE_ROUTE&&StateRoute.isMailbox(rel)){handled=StateRoute.mailbox(p,b,own,e.getPos());}
        else if(place==LabyrinthPlace.STATE_ROUTE&&StateRouteBlock.is(p.serverLevel().getBlockState(e.getPos()),StateRouteBlock.Kind.CHAIN)){handled=StateRoute.call(p);}
        // 0.4.204: the balloon tag on the porch rail has the reader's own name on it, in the child's hand.
        else if(place==LabyrinthPlace.POLAROID_TRAIL&&rel.equals(PolaroidSite.TAG1)){open(p,place,own,"Source",PolaroidTexts.tag(1,p.getGameProfile().getName()),e.getPos());handled=true;}
        // 0.4.630: in A Little Longer's room afterward the list may be put down on the account's table, so the room answers before the account.
        else if(place==LabyrinthPlace.LITTLE_LONGER&&LongerAfter.click(p,b,rel,own)){handled=true;}
        // 0.4.666: Not Yet's account is in the drawer under the reader's own cot, not at a place of the ward's; its cots answer first.
        else if(place==LabyrinthPlace.NOT_YET&&NotYet.cotClick(p,b,rel,own,e.getPos())){handled=true;}
        // 0.4.671: Last Seen's account is under the reader's own folder in Nora's drawer; the drawer answers before the account.
        else if(place==LabyrinthPlace.LAST_SEEN&&LastSeen.drawer(p,b,rel,own)){handled=true;}
        else if(rel.equals(LiteraryRooms.source(place))&&!oldLot||oldLot&&rel.equals(ElkLot.OLD_SOURCE)||SceneReview.readingAlias(p.serverLevel(),b,place,rel)){if(place==LabyrinthPlace.UNTIL_EVENING)LowryReading.openList(p,own,e.getPos());else open(p,place,own,"Source",SceneHuntReview.sourceBook(p.serverLevel(),b,place),e.getPos());if(place==LabyrinthPlace.STARWARD)Starward.standings(p);handled=true;}
        else if((oldLot?rel.equals(ElkLot.OLD_ENDING):place==LabyrinthPlace.TUNNEL_PERIPHERY?rel.equals(TunnelPassage.account(p.serverLevel(),b)):place==LabyrinthPlace.OTHER_PLATFORM?rel.equals(OtherPlatform.account(own)):place==LabyrinthPlace.LAKE_HOUSE?rel.equals(LakeHouseLanding.account(p.serverLevel(),b)):rel.equals(LiteraryRooms.ending(place)))&&own.getBoolean("Ready")){open(p,place,own,"Ending",LiteraryTexts.ending(p,place,own),e.getPos());handled=true;}
        else switch(place){
            case PAINTED_INTERIOR,SECOND_WAITRESS,TUNNEL_PERIPHERY,MISSING_SLEEP,LAYERED_MAN,MOTION_LIGHT->handled=UncannyStories.click(p,b,rel,place,own);
            case MASQUE->{if(MasqueSuite.clock(rel)&&own.getInt("Rooms")==127){own.putBoolean("ClockStopped0506",true);MasqueSuite.stoppedView(p,b);p.connection.send(new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(LiteraryRegistry.PARTY.getId(),SoundSource.BLOCKS));ready(p,place,own,"stopped_the_seventh_room_clock");handled=true;}}
            case USHER->{if(rel.distManhattan(LiteraryRooms.COFFIN)<=1){chooseLid(p,own);handled=true;}else if(UsherBlock.is(p.serverLevel().getBlockState(e.getPos()),UsherBlock.Kind.BOOKS))handled=UsherStory.books(p,rel,own);}
            case ELK_LOT->{if(!oldLot)handled=ElkLotNight.click(p,b,rel,own);}
            case THREE_FINGERS->handled=ThreeFingers.click(p,b,rel,own);
            case WINCHESTER->handled=WinchesterHouse.click(p,b,rel,own);
            case DARE_IN_THE_DARK->handled=DareInTheDark.click(p,b,rel,own);
            case FEET_UP->handled=FeetUp.click(p,b,rel,own);
            case WHISTLERS->handled=LookoutNight.click(p,b,rel,own);
            case WORK_PRINT->handled=VideoCases.look(p,e.getPos(),e.getHitVec().getLocation(),e.getHitVec().getDirection())||WorkPrint.click(p,b,rel,own);
            case POLAROID_TRAIL->handled=PolaroidTrail.click(p,b,rel,own);
            case LEFT_RIGHT->handled=LeftRightGame.click(p,b,rel,own);
            case DEAD_AIR->handled=DeadAirGame.click(p,b,rel,own);
            case PITT->handled=PittGame.click(p,b,rel,own);
            case CLOSING_HALL->handled=ClosingHall.click(p,b,rel,own);
            case STOREROOM->handled=Storeroom.click(p,b,rel,own);
            case STILLNESS->handled=Stillness.click(p,b,rel,own);
            case LINE->handled=Line.click(p,b,rel,own);
            case OWN_LIGHT->handled=OwnLight.click(p,b,rel,own);
            case POLYBIUS->handled=Polybius.click(p,b,rel,own);
            case REPLACEMENT->handled=Replacement.click(p,b,rel,own);
            case LAST_SWIMMER->handled=LastSwimmer.click(p,b,rel,own);
            case VACANT_POSSESSION->handled=VacantPossession.click(p,b,rel,own);
            case PEOPLE_LIGHTS->handled=PeopleLights.click(p,b,rel,own);
            case MARSH_SUPPER->handled=MarshSupper.click(p,b,rel,own);
            case THE_DRAWING->handled=Drawing.click(p,b,rel,own);
            case CORNER_HOUSE->handled=Corner.click(p,b,rel,own);
            case BLACK_CITY->handled=BlackCity.click(p,b,rel,own);
            case KEPT->handled=Kept.click(p,b,rel,own);
            case NOT_YET->handled=NotYet.click(p,b,rel,own);
            case LAST_SEEN->handled=LastSeen.click(p,b,rel,own);
            case WAXWORKS->handled=Waxworks.click(p,b,rel,own);
            case COLD_ROOM->handled=ColdRoom.click(p,b,rel,own);
            case REPAIR_VISIT->handled=RepairVisit.click(p,b,rel,own);
            case OTHER_PLATFORM->handled=OtherPlatform.click(p,b,rel,own);
            case NIGHT_COLLECTION->handled=NightCollection.click(p,b,rel,own);
            case GOOD_NIGHT_OUT->handled=GoodNightOut.click(p,b,rel,own);
            case OFF_SEASON->handled=OffSeason.click(p,b,rel,own);
            case HE_DID_IT->handled=HeDidIt.click(p,b,rel,own);
            case FALLOW->handled=Fallow.click(p,b,rel,own);
            case THE_LIST->handled=TheList.click(p,b,rel,own);
            case LAST_ORDERS->handled=LastOrders.click(p,b,rel,own);
            case BIKE_NIGHT->handled=BikeNight.click(p,b,rel,own);
            case PELL_HOUSE->handled=PellHouse.click(p,b,rel,own);
            case ONES_INSIDE->handled=LodgingHouse.click(p,b,rel,own);
            case LITTLE_LONGER->handled=Longer.click(p,b,rel,own);
            case SLEEPING_KING->handled=King.click(p,b,rel,own);
            case PLACE_FOR_YOU->handled=PlaceForYou.click(p,b,rel,own);
            case SECOND_PERSON->handled=SecondPerson.click(p,b,rel,own,e.getFace());
            case CAMP_BLOOD->handled=CampSession.click(p,b,rel,own);
            case ELK_FAN->handled=ElkFanSequence.click(p,b,rel,own);
            case LAKE_HOUSE->handled=LakeHouse.click(p,b,rel,own);case BORRASCA->handled=BorrascaStory.click(p,b,rel,own);
            case MAPPING_INTERIOR->handled=MappingNights.click(p,b,rel,own);
            case CRIMSON_HALL->{int i=List.of(new BlockPos(-12,0,-35),new BlockPos(12,0,-35),new BlockPos(0,7,-39)).indexOf(rel);if(i>=0){Item[] discs={LiteraryRegistry.CYLINDER_ONE.get(),LiteraryRegistry.CYLINDER_TWO.get(),LiteraryRegistry.CYLINDER_THREE.get()};reward(p,place,own,"Cylinder"+i,playable(p,new ItemStack(discs[i]),"wax_cylinder_"+(i+1)));open(p,place,own,"CylinderText"+i,LiteraryTexts.cylinder(i),e.getPos());handled=true;}}
            case DEVILS_ROCK->handled=DevilsRockNights.click(p,b,rel,own);
            case MINIATURES->handled=MiniatureNotes.click(p,b,rel,own);
            case WHEEL->handled=WheelHouse.click(p,b,rel,own);
            case GHOSTS_SET->{if(rel.equals(LiteraryRooms.BOOTH)){own.putBoolean("Booth",true);if(p.isShiftKeyDown()&&!own.contains("Confession"))own.putString("Confession","I chose to let the tape run in silence.");p.displayClientMessage(Component.literal("The booth is recording. It will take your own words, or your silence."),false);handled=true;}else handled=GhostsSetInteractions.click(p,b,rel,own);}
            case CONFESSION->{if(p.serverLevel().getBlockState(e.getPos()).is(Blocks.BOOKSHELF)&&Math.abs(rel.getX())==11){ConfessionBooks.shelf(p,own);handled=true;}
                else if(rel.equals(SceneReview.BOOK_TRAY)&&p.serverLevel().getBlockState(e.getPos()).is(HouseBlocks.VIGNETTE_DETAIL.get())){ConfessionBooks.table(p,own);handled=true;}
                else if(rel.equals(new BlockPos(10,1,-29))&&own.getInt("Visit")>own.getInt("SealedVisit")&&own.contains("SignedJournal")){open(p,place,own,"Journal",ItemStack.parseOptional(p.registryAccess(),own.getCompound("SignedJournal")),e.getPos());handled=true;}}
            case END_WORLD_CABIN->{if(rel.equals(LiteraryRooms.TV)){CabinBargain.open(p);handled=true;}else if(rel.equals(LiteraryRooms.CABIN_DOOR)||rel.equals(LiteraryRooms.CABIN_DOOR.above()))CabinBargain.answer(p,own);}
            case FAMILY_COPY,OLD_CABIN->{if(p.serverLevel().getBlockEntity(e.getPos()) instanceof net.minecraft.world.Container||p.serverLevel().getBlockState(e.getPos()).is(Blocks.ENDER_CHEST)){p.displayClientMessage(Component.literal("Every compartment is empty. None of the latches will open."),true);handled=true;}else handled=LiteraryCopies.click(p,place,e.getPos(),own);}
            default->{}
        }
        save(d,p.getUUID(),place,own);if(handled){e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);}
    }
    /** The nursery's cold is the house's, not weather: the frost closes in and the breath shows, and it never hurts. */
    @SubscribeEvent public static void cold(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e){if(e.getEntity() instanceof ServerPlayer p&&e.getSource().is(net.minecraft.world.damagesource.DamageTypes.FREEZE)&&current(p)==LabyrinthPlace.HILL_NURSERY)e.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void knock(PlayerInteractEvent.LeftClickBlock e){if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||e.getAction()!=PlayerInteractEvent.LeftClickBlock.Action.START)return;var place=current(p);if(place==null)return;var own=personal(LabyrinthData.get(p.server),p.getUUID(),place);var b=base(p,place);if(p.distanceToSqr(e.getPos().getCenter())>36)return;
        if(place==LabyrinthPlace.HILL_NURSERY&&e.getPos().equals(b.offset(LiteraryRooms.HILL_KNOCK))){own.remove("EchoAt");own.putInt("Knocks",own.getInt("Knocks")+1);own.putInt("EchoesPending",own.getInt("EchoesPending")+1);own.putInt("EchoDelay",10);e.setCanceled(true);save(LabyrinthData.get(p.server),p.getUUID(),place,own);}
        else if(place==LabyrinthPlace.HILL_NURSERY&&own.contains("PoundAt")&&own.getInt("Present")-own.getInt("PoundTick")<=100&&e.getPos().distSqr(b.offset(BlockPos.of(own.getLong("PoundAt"))))<=6.25){
            own.putLong("EchoAt",BlockPos.of(own.getLong("PoundAt")).asLong());own.putInt("PoundTick",own.getInt("Present"));own.putInt("QuietUntil",own.getInt("Present")+240);
            own.putInt("Knocks",own.getInt("Knocks")+1);own.putInt("EchoesPending",own.getInt("EchoesPending")+1);own.putInt("EchoDelay",10);e.setCanceled(true);save(LabyrinthData.get(p.server),p.getUUID(),place,own);}
        else if(place==LabyrinthPlace.FAMILY_COPY)LiteraryCopies.knock(p,e.getPos());
        // 0.4.77: nothing in the House hands out a shovel, so snow comes away by hand too; with anything else held, say so.
        else if(place==LabyrinthPlace.CRIMSON_HALL&&p.serverLevel().getBlockState(e.getPos()).is(Blocks.SNOW)&&!mayBreak(p,e.getPos()))p.displayClientMessage(Component.literal("Dig the snow away with a shovel, or with your bare hands."),true);
    }
    public static boolean mayBreak(ServerPlayer p,BlockPos pos){var place=current(p);if(place==null)return false;var b=base(p,place);var s=p.serverLevel().getBlockState(pos);return (place==LabyrinthPlace.LAYERED_MAN&&participant(p)&&UncannyFleshBlock.is(s)&&p.distanceToSqr(pos.getCenter())<=36&&(p.getMainHandItem().is(UncannyRegistry.CLEAVER.get())||p.getMainHandItem().getItem() instanceof AxeItem))
        ||(place==LabyrinthPlace.CRIMSON_HALL&&s.is(Blocks.SNOW)&&(p.getMainHandItem().getItem() instanceof ShovelItem||p.getMainHandItem().isEmpty()))
        ||(place==LabyrinthPlace.ELK_CARCASSES&&participant(p)&&!YachtGlazingBlock.shattered(s)&&
                (ElkCarcassMap.porthole(pos.subtract(b))&&s.is(LiteraryRegistry.YACHT_PORTHOLE.get())||s.is(LiteraryRegistry.YACHT_WINDOW.get())&&ElkCarcassMap.aboard(pos.subtract(b).getCenter())))
        ||(place==LabyrinthPlace.ELK_FAN&&personal(LabyrinthData.get(p.server),p.getUUID(),place).getList("Platforms",Tag.TAG_LONG).stream().anyMatch(t->((LongTag)t).getAsLong()==pos.asLong()));}
    public static boolean mayPlace(ServerPlayer p,BlockPos pos){if(!inside(p,LabyrinthPlace.ELK_FAN))return false;var b=base(p,LabyrinthPlace.ELK_FAN);var rel=pos.subtract(b);return rel.getX()>=-2&&rel.getX()<=2&&rel.getZ()>=-18&&rel.getZ()<=-15&&rel.getY()>=0&&rel.getY()<=4;}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void broken(BlockEvent.BreakEvent e){if(e.isCanceled()||!(e.getPlayer() instanceof ServerPlayer p)||!mayBreak(p,e.getPos()))return;var place=current(p);var own=personal(LabyrinthData.get(p.server),p.getUUID(),place);
        if(place==LabyrinthPlace.LAYERED_MAN)UncannyStories.recordCut(p,base(p,place),e.getPos().subtract(base(p,place)),own);
        if(place==LabyrinthPlace.CRIMSON_HALL)own.putBoolean("ClearedSnow",true);
        
        save(LabyrinthData.get(p.server),p.getUUID(),place,own);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void placed(BlockEvent.EntityPlaceEvent e){if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!mayPlace(p,e.getPos()))return;var own=personal(LabyrinthData.get(p.server),p.getUUID(),LabyrinthPlace.ELK_FAN);var platforms=own.getList("Platforms",Tag.TAG_LONG);if(platforms.size()<40)platforms.add(LongTag.valueOf(e.getPos().asLong()));own.put("Platforms",platforms);own.putBoolean("BuiltReach",true);save(LabyrinthData.get(p.server),p.getUUID(),LabyrinthPlace.ELK_FAN,own);}
    /**
     * 0.4.587, the owner's playtest: "right-clicking the coffin with her in it still has the lid staying open?" A plain use left the lid
     * open for good and only a crouched one closed it, which nothing said. Her brother's diary has it "close the lid for good, or leave
     * it as it is": a hand on the lid now says how, a second use closes it for good, and leaving it as it is means walking out of the
     * house ({@link UsherStory#left}). Whoever comes after the choice is told that it was made, as before.
     */
    private static void chooseLid(ServerPlayer p,CompoundTag own){
        var place=LabyrinthPlace.USHER;var d=LabyrinthData.get(p.server);if(own.getBoolean("LidChosen"))return;var world=shared(d,place);boolean chosen=world.contains("LidClosed");long now=p.serverLevel().getGameTime();
        if(!chosen&&own.getInt("LidAsked0587")!=own.getInt("Visit")){
            own.putInt("LidAsked0587",own.getInt("Visit"));own.putLong("LidAskedAt0587",now);UsherStory.stood(p,world);shared(d,place,world);
            p.displayClientMessage(Component.literal("The lid is heavy. Once more, and it closes for good. Or you could leave it as it is.").withStyle(net.minecraft.ChatFormatting.GRAY,net.minecraft.ChatFormatting.ITALIC),false);return;}
        // A held button uses the lid again a fifth of a second later: that is the same hand, not a second use.
        if(!chosen&&now-own.getLong("LidAskedAt0587")<UsherStory.LID_PAUSE)return;
        if(!chosen){world.putBoolean("LidClosed",true);world.putInt("ChoiceVisit",own.getInt("Visit"));world.remove(UsherStory.STOOD);shared(d,place,world);UsherStory.lid(p.serverLevel(),base(p,place),true);}
        boolean close=world.getBoolean("LidClosed");own.putBoolean("LidChosen",true);own.putBoolean("LidClosed",close);own.putInt("ChoiceVisit",own.getInt("Visit"));own.putInt("Beat",own.getInt("Visit"));
        p.displayClientMessage(Component.literal(chosen?(close?"Someone closed the lid before you came.":"Someone left the lid open before you came."):"The lid has closed."),false);
    }
    public static void elkWound(ServerPlayer p){var d=LabyrinthData.get(p.server);var own=personal(d,p.getUUID(),LabyrinthPlace.ELK_LOT);own.putBoolean("ElkWounded",true);ElkFollows.struck(p,own);save(d,p.getUUID(),LabyrinthPlace.ELK_LOT,own);}
    public static void ate(ServerPlayer p,ItemStack s){var custom=s.get(DataComponents.CUSTOM_DATA);if(custom==null)return;var t=custom.copyTag();if(!t.hasUUID(OWNER)||!t.getUUID(OWNER).equals(p.getUUID()))return;var place=current(p);if(place==null)return;var own=personal(LabyrinthData.get(p.server),p.getUUID(),place);
        if(place==LabyrinthPlace.HOLY_RABBIT&&s.is(LiteraryRegistry.MEAL.get())&&t.getInt("Night")==own.getInt("Night")&&own.getInt("AteNight")!=own.getInt("Night")&&t.hasUUID("MealToken")&&own.hasUUID("MealToken")&&t.getUUID("MealToken").equals(own.getUUID("MealToken"))&&p.distanceToSqr(base(p,place).offset(0,0,-24).getCenter())<100){own.putBoolean("Committed",true);own.putString("CommitAction","ate_an_owned_meal");own.putInt("Meals",own.getInt("Meals")+1);own.putInt("AteNight",own.getInt("Night"));own.putInt("Drowse",0);HolyRabbit.hunger(p);}
        if(place==LabyrinthPlace.FAMILY_COPY&&s.is(LiteraryRegistry.STEW.get())&&own.getInt("Visit")==4&&t.hasUUID("MealToken")&&own.hasUUID("MealToken")&&t.getUUID("MealToken").equals(own.getUUID("MealToken"))){own.putBoolean("DinnerEaten",true);own.putInt("Beat",4);}
        save(LabyrinthData.get(p.server),p.getUUID(),place,own);
    }
    public static void talk(ServerPlayer p,LiteraryActor actor){var place=current(p);if(actor==null||place==null||!actor.scene().equals(place.id())||p.distanceToSqr(actor)>36||actor.owner().isPresent()&&!actor.owner().get().equals(GhostsCrew.castRole(actor.role())?GhostsCrew.castOf(p.getUUID()):p.getUUID()))return;var d=LabyrinthData.get(p.server);var own=personal(d,p.getUUID(),place);var before=own.copy();
        if(UncannyRooms.isUncanny(place))UncannyStories.talk(p,actor,place,own);
        else if(place==LabyrinthPlace.END_WORLD_CABIN)CabinBargain.open(p);
        else if(place==LabyrinthPlace.PEOPLE_LIGHTS)PeopleLights.talk(p,actor);
        else if(place==LabyrinthPlace.MARSH_SUPPER)MarshSupper.talk(p,actor);
        else if(place==LabyrinthPlace.THE_DRAWING)Drawing.talk(p,actor);
        else if(place==LabyrinthPlace.CORNER_HOUSE)Corner.talk(p,actor);
        else if(place==LabyrinthPlace.PELL_HOUSE){if(PellPeople.is(actor))PellPeople.talk(p,actor,own);}
        else if(place==LabyrinthPlace.ONES_INSIDE){if(LodgingPeople.is(actor))LodgingPeople.talk(p,actor,own);}
        else if(place==LabyrinthPlace.LITTLE_LONGER){if(LongerRowan.is(actor))LongerRowan.talk(p,actor,own);}
        // 0.4.643: the King, and the two brothers in his wood.
        else if(place==LabyrinthPlace.SLEEPING_KING){if(King.is(actor))King.talk(p,actor,own);else if(KingBrothers.is(actor))KingBrothers.talk(p,actor,own);else if(KingQueen.is(actor))King.cue(p,KingTexts.QUEEN_HAND);else if(KingGuard.is(actor))King.cue(p,KingTexts.GUARD_HAND);else if(KingCaterpillar.is(actor))KingCaterpillar.talk(p,actor,own);else if(KingCourt.is(actor))KingCourt.talk(p,actor,own);else if(KingCourt.cat(actor))KingCourt.talkCat(p,actor,own);else if(KingForest.is(actor))KingForest.talk(p,actor,own);else if(KingFeast.is(actor))KingFeast.talk(p,actor,own);}
        else if(place==LabyrinthPlace.BIKE_NIGHT){if(BikeNightBullies.is(actor))BikeNightBullies.talk(p,actor);else if(CalderPeople.is(actor))CalderPeople.talk(p,actor);else if(!BikeNightSpecters.is(actor))BikeNightGus.talk(p,actor);}
        else if(place==LabyrinthPlace.KEPT)Kept.talk(p,actor);
        else if(place==LabyrinthPlace.NOT_YET){if(NotYet.is(actor))NotYet.talk(p,actor,own);}
        else if(place==LabyrinthPlace.WAXWORKS){if(Waxworks.is(actor))Waxworks.talk(p,actor,own);}
        else if(place==LabyrinthPlace.COLD_ROOM){if(ColdRoom.is(actor))ColdRoom.talk(p,actor,own);}
        else if(place==LabyrinthPlace.REPAIR_VISIT){if(RepairVisit.resident(actor))RepairVisit.talk(p,actor,own);}
        else if(place==LabyrinthPlace.GOOD_NIGHT_OUT){if(GoodNightPeople.is(actor))GoodNightOut.talk(p,actor,own);}
        else if(place==LabyrinthPlace.OFF_SEASON){if(OffSeason.is(actor))OffSeason.talk(p,actor,own);}
        else if(place==LabyrinthPlace.HE_DID_IT){if(HeDidIt.is(actor))HeDidIt.talk(p,actor,own);}
        else if(place==LabyrinthPlace.UNTIL_EVENING){if(LowryPeople.is(actor))LowryPeople.talk(p,actor,own);}
        else if(place==LabyrinthPlace.LAST_SEEN){if(LastSeen.is(actor))LastSeen.talk(p,actor,own);else if(LastSeen.corner(actor))LastSeen.cornerHand(p,actor,own);}
        else if(place==LabyrinthPlace.FALLOW){if(Fallow.is(actor))Fallow.talk(p,actor,own);}
        else if(place==LabyrinthPlace.THE_LIST){if(TheListPeople.is(actor))TheListPeople.talk(p,actor,own);}
        else if(place==LabyrinthPlace.LAST_ORDERS)LastOrders.talk(p,actor);
        else if(place==LabyrinthPlace.TALL_GRASS)TallGrass.talk(p,actor);
        else if(place==LabyrinthPlace.GROWING_THINGS)GrowingThings.talk(p,actor);
        else if(place==LabyrinthPlace.LAST_CROSSING)LastCrossing.talk(p,actor);
        else if(place==LabyrinthPlace.PINEHOOK)Pinehook.talk(p,actor);
        else if(place==LabyrinthPlace.PLACE_FOR_YOU)PlaceForYou.talk(p,actor);
        else if(place==LabyrinthPlace.SECOND_PERSON)SecondPerson.talk(p,actor);
        else if(place==PittGame.PLACE&&actor.role()==LiteraryActor.STRANGER&&PittGame.bradPhase(actor.phase()))PittGame.talk(p);
        else if(place==Polybius.PLACE&&actor.role()==LiteraryActor.STRANGER&&Polybius.regular(actor.phase()))Polybius.regularLine(p,actor.phase()-Polybius.REGULAR_PHASE);
        else if(place==Polybius.PLACE&&actor.role()==LiteraryActor.STRANGER&&Polybius.teen(actor.phase()))Polybius.teenLine(p);
        else if(place==LabyrinthPlace.FAMILY_COPY||place==LabyrinthPlace.OLD_CABIN)LiteraryCopies.talk(p,place,actor,own);
        else if (place == LabyrinthPlace.HOLY_RABBIT && actor.role() == LiteraryActor.FATHER) {
            if (!rabbitCommitted(own) && !own.getBoolean("Ready")) {
                var icons = new HashMap<Integer, ItemStack>();
                icons.put(0, LiteraryChoiceMenu.icon(Items.CAMPFIRE, "Stay with Father through the cold nights"));
                icons.put(8, LiteraryChoiceMenu.icon(Items.OAK_DOOR, "Leave the choice for now"));
                LiteraryChoiceMenu.open(p, "Stay through the nights?", icons,
                        () -> inside(p, place) && p.distanceToSqr(actor) <= 36,
                        slot -> slot == 8 || slot == 0 && commitRabbit(p));
            } else HolyRabbitDialogue.talk(p,actor,own);
        }
        // 0.4.275: turning back to him with his question open brings it up again.
        else if(place==LabyrinthPlace.CONFESSION){if(!(own.getBoolean("Asked")&&!own.contains("Answer")&&(Talk.resume(p,ConfessionAnswers.key(own.getInt("Chapter")))||reask(p,own))))actor.say("Bring a blank book. Sit where you can hear me.");}
        else if(place==LabyrinthPlace.ELK_LOT)ElkLotNight.talk(p,actor,own);
        else if(place==LabyrinthPlace.MOVIE_NIGHT)MovieNightCast.talk(p,actor,own);
        else if(place==LabyrinthPlace.COSTUME_NIGHT)CostumeNight.talk(p,actor,own);
        else if(place==LabyrinthPlace.WINTER_LAKE)WinterLake.talk(p,actor,own);
        else if(place==LabyrinthPlace.THREE_FINGERS)ThreeFingers.talk(p,actor,own);
        else if(place==LabyrinthPlace.USHER)UsherStory.talk(p,actor,own);
        else if(place==LabyrinthPlace.DARE_IN_THE_DARK)DareInTheDark.talk(p,actor,own);
        else if(place==LabyrinthPlace.CLOSING_HALL)ClosingHall.talk(p,actor,own);
        else if(place==LabyrinthPlace.GHOSTS_SET)GhostsSet.talk(p,actor,own);
        else if(place==LabyrinthPlace.LAST_SWIMMER)LastSwimmer.talk(p,actor,own);
        else if(place==LabyrinthPlace.LAKE_HOUSE)LakeHouse.talk(p,actor,own);else if(place==LabyrinthPlace.BORRASCA)BorrascaStory.talk(p,actor,own);
        saveOver(d,p.getUUID(),place,before,own);
    }
    public static void attacked(ServerPlayer p,LiteraryActor actor){var place=current(p);if(place==null||!actor.scene().equals(place.id())||actor.owner().isPresent()&&!actor.owner().get().equals(p.getUUID()))return;
        // 0.4.826: the thing in the guesthouse is nobody to be told off for striking.
        if(place==LabyrinthPlace.OFF_SEASON&&OffSeason.struck(p,actor))return;
        // Blows do not hurt him and do not end the visit; they only push him off (0.4.120). The way through is to get away, or to hide.
        if(place==LabyrinthPlace.ELK_CARCASSES&&actor.role()==LiteraryActor.KILLER){ElkHunt.shoved(p,actor);return;}var d=LabyrinthData.get(p.server);var own=personal(d,p.getUUID(),place);var before=own.copy();
        if(place==LabyrinthPlace.HOLY_RABBIT&&actor.role()==LiteraryActor.FATHER){actor.appearance(actor.role(),actor.phase());actor.say("I'm awake. I'm here.");own.putInt("FatherAwake",own.getInt("FatherAwake")+1);own.putInt("Drowse",Math.max(0,own.getInt("Drowse")-100));}
        else if(!hostile(p,actor)){
            long now=p.serverLevel().getGameTime();
            if(own.contains("FriendlyStrikeAt127")&&now-own.getLong("FriendlyStrikeAt127")<10)return;
            int strikes=own.getInt("FriendlyStrikes127");
            own.putLong("FriendlyStrikeAt127",now);own.putInt("FriendlyStrikes127",++strikes);
            if(strikes<4)p.displayClientMessage(Component.literal(FriendlyNpcWarnings.pick(p,own,strikes)).withStyle(net.minecraft.ChatFormatting.GRAY),true);
            else{own.putBoolean("Interrupted",true);p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS,80));LabyrinthDoors.goToJunction(p);}
        }
        saveOver(d,p.getUUID(),place,before,own);
    }
    /** An attacking creature is never protected by the House's courtesy warning. */
    public static boolean hostile(ServerPlayer p,LiteraryActor a){
        if(a.role()==LiteraryActor.UNCANNY_GIANT||a.role()==LiteraryActor.UNCANNY_PROPPED||a.role()==LiteraryActor.UNCANNY_FALSE_WAITRESS||a.role()==LiteraryActor.UNCANNY_MARIONETTE||a.role()==LiteraryActor.UNCANNY_VISITOR||a.role()==LiteraryActor.KILLER)return true;
        return a.scene().equals(ElkLot.PLACE.id())&&a.role()==LiteraryActor.STRANGER&&a.phase()>=5&&a.phase()<=7&&ElkLotNight.stage(shared(LabyrinthData.get(p.server),ElkLot.PLACE))>=3;
    }
    /**
     * The id a scene's actor is saved under: a private one's carries its reader. 0.4.153: a scene's shared cast is its own in each copy,
     * such as the confession's listener. 0.4.553: so is a party story's private cast, since one of its readers can be in one copy one
     * visit and another the next (the Ghosts Set's families).
     */
    public static String actorId(ServerPlayer p,LabyrinthPlace place,String key,boolean privateActor){
        String id=privateActor?key+"_"+p.getUUID():key;
        // 0.4.562: a lake night keeps its cast in its copy's own record (shared(d,place,copy)), under the plain key.
        if(SceneInstances.copyable(place)&&!perCopy(place)&&(!privateActor||SceneInstances.party(place)>0)){int copy=SceneInstances.of(p,place);if(copy>0)id+="@"+copy;}
        return id;
    }
    /** 0.4.833: people of a reader's own who are gone for good; the next time they are asked for they are made again. */
    static void forget(LabyrinthData d,LabyrinthPlace place,UUID reader,Collection<String> keys){var s=shared(d,place);for(var key:keys)s.remove(key+"_"+reader);shared(d,place,s);}
    public static @Nullable LiteraryActor actor(ServerPlayer p,LabyrinthPlace place,String key,int role,BlockPos relative,boolean privateActor){var d=LabyrinthData.get(p.server);int copy=copy(p,place);var s=shared(d,place,copy);String id=actorId(p,place,key,privateActor);
        if(s.hasUUID(id)){var e=p.serverLevel().getEntity(s.getUUID(id));return e instanceof LiteraryActor a?a:null;}
        var a=LiteraryRegistry.ACTOR.get().create(p.serverLevel());if(a==null)return null;a.bind(place,privateActor?p.getUUID():null);a.appearance(role,0);a.moveTo(Vec3.atBottomCenterOf(base(p,place).offset(relative)));a.setYRot(0);if(place==LabyrinthPlace.BLY_ROUTE&&role==LiteraryActor.LADY)LiteraryMotion.initialLady(a,base(p,place));if(!p.serverLevel().addFreshEntity(a))return null;s.putUUID(id,a.getUUID());shared(d,place,copy,s);return a;
    }
    public static boolean watched(ServerLevel l,Vec3 point){return watched(l,point,null);}
    /** As above, leaving out one player (0.4.545: a reader the house is itself moving, who sees it happen to them). */
    public static boolean watched(ServerLevel l,Vec3 point,@Nullable UUID but){for(var p:l.players()){if(!p.isAlive()||p.isSleeping()||p.getUUID().equals(but))continue;var delta=point.subtract(p.getEyePosition());double dist=delta.length();if(dist>48||dist>1.5&&p.getLookAngle().dot(delta.normalize())<.26)continue;var hit=l.clip(new ClipContext(p.getEyePosition(),point,ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,p));if(hit.getType()==HitResult.Type.MISS||hit.getBlockPos().distManhattan(BlockPos.containing(point))<=1)return true;}return false;}
    private static boolean rabbitCommitted(CompoundTag own) {
        return own.getBoolean("Committed") && (own.contains("CommitAction") || own.getInt("Meals") > 0);
    }
    private static boolean commitRabbit(ServerPlayer p) {
        if (!inside(p, LabyrinthPlace.HOLY_RABBIT)) return false;
        var d = LabyrinthData.get(p.server);
        var own = personal(d, p.getUUID(), LabyrinthPlace.HOLY_RABBIT);
        if (rabbitCommitted(own) || own.getBoolean("Ready")) return false;
        own.putBoolean("Committed", true);
        own.putString("CommitAction", "agreed_to_stay_with_father");
        HolyRabbit.hunger(p);
        save(d, p.getUUID(), LabyrinthPlace.HOLY_RABBIT, own);
        return true;
    }
    public static boolean retreatLocked(ServerPlayer p) {
        if(inside(p,LabyrinthPlace.MOTION_LIGHT)&&FoyerEncounter.held(personal(LabyrinthData.get(p.server),p.getUUID(),LabyrinthPlace.MOTION_LIGHT)))return true;
        if(UncannyStories.locked(p))return true;
        if(ClosingHall.locked(p))return true;
        if(Storeroom.locked(p))return true;
        if(Stillness.locked(p))return true;
        if(LastSeen.locked(p))return true;
        if(Fallow.locked(p))return true;
        if(UntilEvening.locked(p))return true;
        if(Tether.locked(p))return true;
        // 0.4.706: The list's night one, from the seed house's door rolling shut.
        if(TheListNight.locked(p))return true;
        // 0.4.709: nor while the reader has hold of one of the five, or the hook in them.
        if(TheListHunt.holding(p))return true;
        if(ElkLotEnding.held(p))return true;
        if (LakeHouse.inside(p)&&personal(LabyrinthData.get(p.server),p.getUUID(),LabyrinthPlace.LAKE_HOUSE).getInt("Finish")>0)return true;
        if (CabinBargain.held(p)) return true;
        if (!inside(p, LabyrinthPlace.HOLY_RABBIT)) return false;
        var own = personal(LabyrinthData.get(p.server), p.getUUID(), LabyrinthPlace.HOLY_RABBIT);
        return rabbitCommitted(own) && !own.getBoolean("Ready");
    }
    private static void scale(ServerPlayer p,boolean child){var a=p.getAttribute(Attributes.SCALE);if(a==null)return;if(child&&!a.hasModifier(CHILD)){a.addTransientModifier(new AttributeModifier(CHILD,-.46,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));p.refreshDimensions();}else if(!child&&a.hasModifier(CHILD)){a.removeModifier(CHILD);p.refreshDimensions();}}
    private static void crawl(ServerPlayer p,boolean active){var c=CRAWLS.get(p.getUUID());if(c!=null&&c.p()!=p){restore(c);CRAWLS.remove(p.getUUID());c=null;}if(active&&c==null){CRAWLS.put(p.getUUID(),new Crawl(p,p.getForcedPose(),p.getPose()));p.setForcedPose(Pose.SWIMMING);p.setPose(Pose.SWIMMING);p.refreshDimensions();}else if(!active&&c!=null){restore(c);CRAWLS.remove(p.getUUID());}
        // 0.4.849: in every story. A player's own game stands them up again at the end of each tick in which nobody says otherwise, and seven of the nine that lay a reader down had told it nothing.
        if(active){
            boolean set=inside(p,LabyrinthPlace.GHOSTS_SET),elk=inside(p,LabyrinthPlace.ELK_CARCASSES);
            if(c==null&&(set||elk)){var house=HouseSavedData.get(p.server);var origin=house.houseOrigin();if(origin!=null)HousePackets.send(p,new io.github.knaitoe.theoldesthouse.network.HouseSightlineStatePayload(origin,house.isImpossibleDoorRevealed()));}
            HousePackets.send(p,new NovelScenePayload(16,set?1:elk?0:2,"",0,0));
        }
        else if(!active&&c!=null)HousePackets.send(p,new NovelScenePayload(17,0,"",0,0));
    }
    private static void restore(Crawl c){c.p().setForcedPose(c.forced());c.p().setPose(c.forced()!=null?c.forced():PortholeCrawl.fits(c.p(),c.displayed())?c.displayed():Pose.SWIMMING);c.p().refreshDimensions();}
    /**
     * 0.4.767: the server has stopped. Everything below was only ever forgotten by the tests. In a single-player game what a
     * story keeps in memory outlived the world it was made in and was met again in the next world opened that session, and a
     * new server's tick count starts again at nothing while the old stamps stayed: after a save and quit, a knock at a door
     * made no sound and no reply until the new session had run as long as the old; a sphinx room took no answer in a world
     * with an earlier clock; a house found its lamps where the last world's stood.
     */
    public static void stopped(){
        clearAll();
        DoorSounds.clearAll();FeetUp.clearAll();DareInTheDark.clearAll();DarkHalls.clearAll();DeadAirGame.clearAll();HomeRead.clearAll();KitchenFittings.clearAll();
        LeftRightGame.clearAll();PittGame.clearAll();PolaroidTrail.clearAll();QuietRooms.clearAll();SphinxDream.clearAll();TruantService.clearAll();WinterLake.clearAll();
        Sphinx.clearAll();SphinxField.clearAll();SphinxShelf.clearAll();SphinxStair.clearAll();HeaderTanks.clearAll();FuseRooms.clearAll();TraceRooms.clearAll();
        TallyCounterItem.clearAll();LookoutNight.clearAll();WayOut.clearAll();CostumeNight.clearAll();MovieNightCast.clearAll();
        WorkPrint.clearAll();ShelfFilms.clearAll();
    }
    public static void clearAll(){RepairVisit.clearAll();OtherPlatform.clearAll();NightCollection.clearAll();GoodNightOut.clearAll();OffSeason.clearAll();HeDidIt.clearAll();for(var c:CRAWLS.values())restore(c);CRAWLS.clear();RETURNED.clear();AWAY.clear();LiteraryMotion.clearAll();HolyRabbit.clearAll();ElkLotEnding.clearAll();ElkDrag.clearAll();MovieNight.clearAll();MarshSupper.clearAll();Drawing.clearAll();Corner.clearAll();BlackCity.clearAll();Kept.clearAll();NotYetMending.clearAll();NotYetTrial.clearAll();LastSeen.clearAll();Fallow.clearAll();TheList.clearAll();LastOrders.clearAll();BikeNight.clearAll();PellHouse.clearAll();LodgingHouse.clearAll();LongerRowan.clearAll();TallGrass.clearAll();GrowingThings.clearAll();LastCrossing.clearAll();Pinehook.clearAll();NurseryToys.clearAll();GhostsSet.clearAll();ClosingHall.clearAll();Storeroom.clearAll();Stillness.clearAll();Line.clearAll();OwnLight.clearAll();Polybius.clearAll();Replacement.clearAll();LastSwimmer.clearAll();PeopleLights.clearAll();PlaceForYou.clearAll();SecondPerson.clearAll();DeerRoad.clearAll();StateRoute.clearAll();Talk.clearAll();SourceMark.clearAll();VacantPossession.clearAll();UntilEvening.clearAll();}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p){crawl(p,false);scale(p,false);HolyRabbit.release(p);
        // Gone again before their turn had come, they are still away from the day they left first.
        if(RETURNED.remove(p.getUUID())!=null)return;
        var place=current(p);var day=place==null?null:day(place,base(p,place));
        if(day==null)AWAY.remove(p.getUUID());else AWAY.put(p.getUUID(),new java.lang.ref.WeakReference<>(day));}}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)RETURNED.put(p.getUUID(),0);}
    /**
     * 0.4.767: a reader who comes back into the game standing in a story. Thirteen stories keep what is going on (the day, the
     * night, the run) only in memory, make it when a reader arrives by a door, and drop it when the server stops or the place has
     * stood empty a while. A reader who logged out inside one came back to a place where nothing ran: its people stood still and
     * nothing could be finished until they walked out and in again. In three of them the way out was shut as well, with nothing
     * left to open it: the station's cellar after the light, the corner house, and the seed house on the list's night. Such a
     * reader now arrives again, as by the door, once the place is loaded (or after ten seconds), and finds the place begun again.
     * 0.4.854: and so does whoever is back after that. The day the first of them had begun anew passed for the one all of them had left,
     * and the next one back never came in to it: they kept what they had done on a day that was gone, and nobody counted on them.
     */
    private static void returned(ServerPlayer p,LabyrinthPlace place,LabyrinthData d){
        var id=p.getUUID();int waited=RETURNED.get(id);var b=base(p,place);
        if(b==null||goesOn(p.server,d,id,place,b)||!personal(d,id,place).getBoolean("Here")){RETURNED.remove(id);AWAY.remove(id);return;}
        if(waited<40&&!standing(p.serverLevel(),b,place)){IndianLakeRooms.keepLoaded(p.serverLevel(),b,place);RETURNED.put(id,waited+1);return;}
        BACK_IN.put(id,p.position().distanceToSqr(b.getCenter())>144);
        try{onArrive(p,place);}finally{BACK_IN.remove(id);}
    }
    /** 0.4.854: whoever is just being let in again where they had left the game, and whether that is farther in than its way in. */
    private static final Map<UUID,Boolean> BACK_IN=new HashMap<>();
    /** Whether somebody who arrives in a story stands at its way in, to be told what is to be seen from there. */
    static boolean atTheWayIn(ServerPlayer p){return !BACK_IN.getOrDefault(p.getUUID(),false);}
    /** Whether somebody who arrives in a story has come back into the game in it, and not by a door. */
    static boolean backInTheGame(ServerPlayer p){return BACK_IN.containsKey(p.getUUID());}
    /**
     * Whether what a reader was in when they left the game still goes on. In a story that keeps its day in memory it must be the very day they left. 0.4.826: and the evening a reader came into, in one that is put back when it stands empty
     * (the club's is saved, and is gone all the same once it has been). The club, the coach station and the radio shop see for themselves who is new to what goes on there. Every other story answers yes.
     */
    private static boolean goesOn(net.minecraft.server.MinecraftServer server,LabyrinthData d,UUID id,LabyrinthPlace place,BlockPos b){
        return switch(place){
            case GOOD_NIGHT_OUT->GoodNightOut.running(server);case UNTIL_EVENING->UntilEvening.running(b);case LITTLE_LONGER->LongerRowan.running(b);
            case FALLOW,THE_LIST,LAST_SEEN,PINEHOOK,LAST_CROSSING,THE_DRAWING,CORNER_HOUSE,BLACK_CITY,WAXWORKS,COLD_ROOM,KEPT,LAST_ORDERS,MARSH_SUPPER,TALL_GRASS,GROWING_THINGS->{var left=AWAY.get(id);var day=day(place,b);yield day!=null&&left!=null&&left.get()==day;}
            case REPAIR_VISIT,OTHER_PLATFORM,NIGHT_COLLECTION->SceneEvening.goesOn(shared(d,place),personal(d,id,place));default->true;};
    }
    /** The day, the night or the run a story has going on in memory in this place; null when it has none, or keeps none there. */
    private static @Nullable Object day(LabyrinthPlace place,@Nullable BlockPos b){
        if(b==null)return null;
        return switch(place){
            case FALLOW->Fallow.afternoon(b);case THE_LIST->TheList.ACTIVE.get(b.asLong());case LAST_SEEN->LastSeen.day(b);case PINEHOOK->Pinehook.run(b);case LAST_CROSSING->LastCrossing.run(b);case THE_DRAWING->Drawing.day(b);
            case CORNER_HOUSE->Corner.day(b);case BLACK_CITY->BlackCity.site(b);case WAXWORKS->Waxworks.SITES.get(b.asLong());case COLD_ROOM->ColdNight.night(b);case KEPT->Kept.scene(b);case LAST_ORDERS->LastOrders.scene(b);
            case MARSH_SUPPER->MarshSupper.supper(b);case TALL_GRASS->TallGrass.field(b);case GROWING_THINGS->GrowingThings.day(b);default->null;};
    }
    /** Whether every chunk a place stands on is loaded. */
    private static boolean standing(ServerLevel l,BlockPos b,LabyrinthPlace place){
        var box=IndianLakeRooms.bounds(b,place);
        for(int x=((int)box.minX-1)>>4;x<=((int)box.maxX+1)>>4;x++)for(int z=((int)box.minZ-1)>>4;z<=((int)box.maxZ+1)>>4;z++)if(!Chunks.chunk(l,x,z))return false;
        return true;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void frozenFood(LivingEntityUseItemEvent.Start e){if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!inside(p,LabyrinthPlace.HOLY_RABBIT)||!retreatLocked(p))return;var s=e.getItem();if(s.is(Items.SNOWBALL)&&s.has(DataComponents.FOOD))return;if(s.is(LiteraryRegistry.MEAL.get())){var t=s.get(DataComponents.CUSTOM_DATA);if(t!=null&&t.copyTag().hasUUID(OWNER)&&t.copyTag().getUUID(OWNER).equals(p.getUUID()))return;}if(s.has(DataComponents.FOOD)){e.setCanceled(true);p.displayClientMessage(Component.literal("It is frozen hard. He is bringing something down to you."),true);}}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void snowNibble(PlayerInteractEvent.RightClickItem e){if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!inside(p,LabyrinthPlace.HOLY_RABBIT)||!p.getItemInHand(e.getHand()).is(Items.SNOWBALL))return;var snow=p.getItemInHand(e.getHand());snow.set(DataComponents.FOOD,new net.minecraft.world.food.FoodProperties.Builder().nutrition(0).saturationModifier(0).alwaysEdible().build());p.startUsingItem(e.getHand());e.setCanceled(true);e.setCancellationResult(InteractionResult.CONSUME);}
    @SubscribeEvent public static void pearl(EntityJoinLevelEvent e){if(e.getEntity() instanceof ThrownEnderpearl pearl&&pearl.getOwner() instanceof ServerPlayer p&&retreatLocked(p)){e.setCanceled(true);pearl.discard();}}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void chat(ServerChatEvent e){var p=e.getPlayer();var place=current(p);if(place==LabyrinthPlace.GHOSTS_SET&&p.distanceToSqr(base(p,place).offset(LiteraryRooms.BOOTH).getCenter())<36){var d=LabyrinthData.get(p.server);var own=personal(d,p.getUUID(),place);if(own.getBoolean("Booth")&&!own.contains("Confession")){own.putString("Confession",e.getRawText().substring(0,Math.min(512,e.getRawText().length())));save(d,p.getUUID(),place,own);}}else if(place==LabyrinthPlace.OLD_CABIN){
            // 0.4.832: what was typed goes out to everybody once this event is over, and he answers it after that.
            String said=e.getRawText();p.server.tell(new net.minecraft.server.TickTask(p.server.getTickCount(),()->{if(current(p)==LabyrinthPlace.OLD_CABIN)LiteraryCopies.nameSpoken(p,said);}));}
        // 0.4.121: what a reader says to the listener is said to him alone, never to the server's chat.
        else if(place==LabyrinthPlace.CONFESSION){var d=LabyrinthData.get(p.server);var own=personal(d,p.getUUID(),place);if(ConfessionAnswers.heard(p,own,e.getRawText())){e.setCanceled(true);save(d,p.getUUID(),place,own);}}
        // 0.4.819: a yes or a no to Bea is said to her alone.
        else if(place==LabyrinthPlace.HE_DID_IT){var d=LabyrinthData.get(p.server);var own=personal(d,p.getUUID(),place);if(HeDidIt.heard(p,own,e.getRawText())){e.setCanceled(true);save(d,p.getUUID(),place,own);}}}
    @SubscribeEvent public static void travel(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre e){if(e.getEntity() instanceof ServerPlayer p&&retreatLocked(p)){p.stopFallFlying();if(!UntilEvening.seated(p))p.stopRiding();}}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){var server=event.getServer();LiteraryCopies.tick(server);LiteraryCabinChoices.reconcileClosure(server);ElkLotNight.tick(server);if(server.getTickCount()%5!=0)return;GhostsCrew.refresh(server);UsherStory.left(server);
        var hunt=new java.util.ArrayList<ServerPlayer>();
        for(var p:server.getPlayerList().getPlayers()){var place=current(p);if(place!=LabyrinthPlace.HOLY_RABBIT)HolyRabbit.release(p);if(place!=LabyrinthPlace.SLEEPING_KING)KingBreath.leave(p);if(place==null){crawl(p,false);scale(p,false);RETURNED.remove(p.getUUID());continue;}var d=LabyrinthData.get(server);if(RETURNED.containsKey(p.getUUID()))returned(p,place,d);var own=personal(d,p.getUUID(),place);if(!own.getBoolean("Here"))continue;var b=base(p,place);IndianLakeRooms.keepLoaded(p.serverLevel(),b,place);own.putInt("Present",own.getInt("Present")+5);own.putInt("ThisVisitTicks",own.getInt("ThisVisitTicks")+5);
            boolean child=place==LabyrinthPlace.CHILD_ROOM||place==LabyrinthPlace.HOLY_RABBIT||place==LabyrinthPlace.BIKE_NIGHT||(place==LabyrinthPlace.BORRASCA&&own.getInt("Visit")<=2)||(place==LabyrinthPlace.WHEEL&&own.getBoolean("Memory"));scale(p,child);crawl(p,(place==LabyrinthPlace.GHOSTS_SET&&GhostsSet.cameraCrawl(p,b))||(place==LabyrinthPlace.MAPPING_INTERIOR&&MappingHouse.crawling(p,b))||(place==LabyrinthPlace.CHILD_ROOM&&ChildRoom.crawling(p,b))||(place==LabyrinthPlace.ELK_CARCASSES&&ElkHunt.crawl(p,b,CRAWLS.containsKey(p.getUUID())))||(place==LabyrinthPlace.POLAROID_TRAIL&&PolaroidTrail.crawling(p,b))||(place==LabyrinthPlace.DEAD_AIR&&DeadAirGame.crawling(p,b))||(place==LabyrinthPlace.PITT&&PittGame.crawling(p,b))||(place==LabyrinthPlace.CLOSING_HALL&&ClosingHall.crawling(p,b))||(place==LabyrinthPlace.KEPT&&b!=null&&KeptSite.crawling(p.blockPosition().subtract(b))));
            if(!own.getBoolean("Interrupted"))switch(place){case PAINTED_INTERIOR,SECOND_WAITRESS,TUNNEL_PERIPHERY,MISSING_SLEEP,LAYERED_MAN,MOTION_LIGHT->UncannyStories.reader(p,b,place,own);case DARE_IN_THE_DARK->DareInTheDark.reader(p,b,own);case DEER_ROAD->DeerRoad.reader(p,b,own);case STATE_ROUTE->StateRoute.reader(p,b,own);case MARSH_SUPPER->MarshSupper.reader(p,b,own);case THE_DRAWING->Drawing.reader(p,b,own);case CORNER_HOUSE->Corner.reader(p,b,own);case BLACK_CITY->BlackCity.reader(p,b,own);case KEPT->Kept.reader(p,b,own);case NOT_YET->NotYet.reader(p,b,own);case LAST_ORDERS->LastOrders.reader(p,b,own);case BIKE_NIGHT->BikeNight.reader(p,b,own);case PELL_HOUSE->PellHouse.reader(p,b,own);case ONES_INSIDE->LodgingHouse.reader(p,b,own);case TALL_GRASS->TallGrass.reader(p,b,own);case GROWING_THINGS->GrowingThings.reader(p,b,own);case LAST_CROSSING->LastCrossing.reader(p,b,own);case HILL_NURSERY->hill(p,b,own);case MINIATURES->miniatures(p,b,own);case MASQUE->masque(p,b,own);case USHER->usher(p,b,own);case WINCHESTER->WinchesterHouse.reader(p,b,own);case CHILD_ROOM->child(p,b,own);case CRIMSON_HALL->crimson(p,b,own);case BLY_ROUTE->bly(p,b,own);case ELK_LOT->{if(ElkLot.built(d,b))ElkLotNight.reader(p,b,own);else lot(p,b,own);}case ELK_FAN->fan(p,b,own);case MAPPING_INTERIOR->mapping(p,b,own);case HOLY_RABBIT->rabbit(p,b,own);case CONFESSION->confession(p,b,own);case ELK_CARCASSES->hunt.add(p);case WINTER_LAKE->WinterLake.reader(p,b,own);case COSTUME_NIGHT,MOVIE_NIGHT,CAMP_BLOOD->hunt(p,b,place,own);case DEVILS_ROCK->DevilsRockNights.reader(p,b,own);case WHEEL->WheelHouse.reader(p,b,own);case GHOSTS_SET->GhostsSet.reader(p,b,own);case END_WORLD_CABIN->CabinBargain.tick(p,b,own);case FAMILY_COPY,OLD_CABIN->LiteraryCopies.sceneTick(p,place,own);case THREE_FINGERS->ThreeFingers.reader(p,b,own);case SLEEPING_KING->KingBreath.reader(p,b,own);case LAKE_HOUSE->LakeHouse.reader(p,b,own);case BORRASCA->BorrascaStory.reader(p,b,own);default->{}}
            HousePackets.send(p,new io.github.knaitoe.theoldesthouse.network.EndingBookPayload(b.offset(place==LabyrinthPlace.ELK_LOT&&!ElkLot.built(d,b)?ElkLot.OLD_ENDING:place==LabyrinthPlace.TUNNEL_PERIPHERY?TunnelPassage.account(p.serverLevel(),b):place==LabyrinthPlace.NOT_YET?NotYet.drawer(own):place==LabyrinthPlace.OTHER_PLATFORM?OtherPlatform.account(own):place==LabyrinthPlace.LAKE_HOUSE?LakeHouseLanding.account(p.serverLevel(),b):LiteraryRooms.ending(place)),own.getBoolean("Ready")&&!own.getBoolean("Taken_Ending")));
            save(d,p.getUUID(),place,own);
        }
        ElkHunt.group(hunt);
    }
    static void sound(ServerPlayer p,SoundEvent sound,BlockPos at,float volume,float pitch){p.serverLevel().playSound(null,at,sound,SoundSource.BLOCKS,volume,pitch);}
    /** A sound only this reader hears, at the block. */
    static void heard(ServerPlayer p,SoundEvent sound,BlockPos at,float volume,float pitch){p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),SoundSource.BLOCKS,at.getX()+.5,at.getY()+.5,at.getZ()+.5,volume,pitch,p.getRandom().nextLong()));}
    /**
     * The cold spot inside the left nursery's door. Until 0.4.827 it was powder snow with nothing under it: whoever walked in sank through the
     * floor into the hollow below, and no way leads out of that. A House that stands already is put right here, and a reader who is down
     * there is set inside the door again. The post behind the photograph was missing too, and one saw past the frame.
     */
    private static void coldSpot(ServerPlayer p,BlockPos b){
        var l=p.serverLevel();var post=b.offset(LiteraryRooms.HILL_WALL).west();if(l.getBlockState(post).isAir())l.setBlock(post,Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(),3);
        for(int x=-5;x<=-4;x++){var at=b.offset(x,-1,-16);if(l.getBlockState(at).is(Blocks.POWDER_SNOW))l.setBlock(at,Blocks.SNOW_BLOCK.defaultBlockState(),3);}
        var rel=p.blockPosition().subtract(b);
        // Beside the cellar stair the hollow reaches back to the cellar's own wall.
        if(rel.getY()<0&&(rel.getZ()>-24||rel.getZ()>-30&&Math.abs(rel.getX())>2)){p.teleportTo(l,b.getX()-4.5,b.getY(),b.getZ()-15.5,p.getYRot(),p.getXRot());p.setDeltaMovement(Vec3.ZERO);}
    }
    private static void hill(ServerPlayer p,BlockPos b,CompoundTag own){coldSpot(p,b);var place=LabyrinthPlace.HILL_NURSERY;var rel=p.blockPosition().subtract(b);if(rel.getX()<-3&&rel.getZ()<-10&&rel.getZ()>-25){p.setTicksFrozen(Math.min(150,p.getTicksFrozen()+20));own.putBoolean("ColdDoor",true);}
        if(HouseWatchers.sees(p,b.offset(LiteraryRooms.HILL_WALL).getCenter()))own.putBoolean("NameSeen",true);
        // The pounding comes to the wall nearest the reader, then waits. Knocking back on that wall is answered, knock for knock.
        if(own.getInt("Present")%80==0&&own.getInt("Present")>=own.getInt("QuietUntil")){int z=Math.max(-41,Math.min(-4,rel.getZ()));var at=new BlockPos(rel.getX()<-3?-4:rel.getX()>3?4:3,1,z);sound(p,SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR,b.offset(at),.75F,.75F);own.putLong("PoundAt",at.asLong());own.putInt("PoundTick",own.getInt("Present"));
            if(!own.getBoolean("PoundHint")){own.putBoolean("PoundHint",true);p.displayClientMessage(Component.literal("The pounding stops, as if it is listening."),true);}}
        if(own.getInt("EchoesPending")>0){int delay=own.getInt("EchoDelay")-5;own.putInt("EchoDelay",delay);if(delay<=0){if(own.contains("EchoAt"))sound(p,SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR,b.offset(BlockPos.of(own.getLong("EchoAt"))),.55F,.9F);else sound(p,SoundEvents.STONE_HIT,b.offset(LiteraryRooms.HILL_KNOCK),.8F,.65F);own.putInt("EchoesPending",own.getInt("EchoesPending")-1);own.putInt("Echoes",own.getInt("Echoes")+1);own.putInt("EchoDelay",10);}}
        if(own.getBoolean("ColdDoor")&&own.getBoolean("NameSeen")&&own.getInt("Knocks")>=3&&own.getInt("Echoes")==own.getInt("Knocks"))ready(p,place,own,"heard_each_cellar_knock_return");
    }
    private static void miniatures(ServerPlayer p,BlockPos b,CompoundTag own){var place=LabyrinthPlace.MINIATURES;var d=LabyrinthData.get(p.server);var at=b.offset(0,1,-18);var mother=MiniatureNotes.mother(p,b,own);if(p.distanceToSqr(at.getCenter())>25||!HouseWatchers.sees(p,at.getCenter())){if(mother!=null)HousePackets.send(p,new LiteraryViewPayload(-1,0,0,mother));return;}
        if(own.getInt("ModelVisit")!=own.getInt("Visit")){var visits=d.visited(p.getUUID()).stream().map(LabyrinthPlace::byId).filter(Objects::nonNull).filter(v->v!=place&&v.room()!=null&&v!=LabyrinthPlace.FAMILY_COPY&&v!=LabyrinthPlace.OLD_CABIN).sorted(Comparator.comparingInt(v->{int age=d.recentVisit(p.getUUID(),v);return age<0?100+v.slot():age;})).toList();if(visits.isEmpty())return;
            var samples=new ListTag();for(int n=0;n<Math.min(3,visits.size());n++){var room=visits.get(n);boolean preview=false;if(n==2&&own.getInt("Visit")%2==0){var future=LabyrinthDealer.vignettesAvailable(d,p.getUUID()).stream().filter(v->v!=place&&v.room()!=null&&v!=LabyrinthPlace.FAMILY_COPY&&v!=LabyrinthPlace.OLD_CABIN&&!d.visited(p.getUUID()).contains(v.id())).sorted(Comparator.comparingInt(LabyrinthPlace::slot)).findFirst();if(future.isPresent()){room=future.get();preview=true;}}var origin=HouseSavedData.get(p.server).houseOrigin();var rb=LabyrinthPlaces.base(origin,room);var rl=p.server.getLevel(NovelRooms.dimension(room));if(rb==null||rl==null)return;int[] states=MiniatureSamples.capture(rl,rb);if(states==null)return;var sample=new CompoundTag();sample.putString("Room",room.id());sample.putBoolean("Preview",preview);sample.putIntArray("Blocks",states);sample.putBoolean("Behind",n==0);samples.add(sample);}
            if(samples.isEmpty())return;
            own.put("Models",samples);own.putInt("ModelVisit",own.getInt("Visit"));
        }
        var display=modelDisplay(p,own);if(mother!=null)display.merge(mother);HousePackets.send(p,new LiteraryViewPayload(-1,0,0,display));
        own.putInt("ExamineTicks",own.getInt("ExamineTicks")+5);if(own.getInt("ExamineTicks")>=60){own.putInt("ModelsExamined",Math.max(own.getInt("ModelsExamined"),own.getInt("Visit")));own.putInt("Beat",own.getInt("Visit"));if(own.getInt("ModelsExamined")>=3)ready(p,place,own,"examined_three_personal_model_arrangements");}
    }
    public static CompoundTag modelDisplay(ServerPlayer p,CompoundTag own){var t=new CompoundTag();t.put("Models",own.getList("Models",Tag.TAG_COMPOUND).copy());t.putUUID("Reader",p.getUUID());t.putString("Name",p.getGameProfile().getName());return t;}
    public static final String MASQUE_AFTER="Nobody in the seven rooms has moved since you were here. The clock still has not struck.";
    private static void masque(ServerPlayer p,BlockPos b,CompoundTag own){var place=LabyrinthPlace.MASQUE;int room=Math.max(0,Math.min(6,(-p.blockPosition().getZ()+b.getZ()-1)/11));own.putInt("Rooms",own.getInt("Rooms")|(1<<room));int time=(int)(p.serverLevel().getGameTime()%400);boolean chime=time<60;
        // 0.4.105: the party is each reader's own. Their dancers, the figure that scolds them and the chimes are private, and the hand
        // they put on the clock stops only their evening: a later reader finds the clock still going and the rooms still dancing.
        boolean stopped=own.getBoolean("ClockStopped0506");if(stopped&&time%100<5)MasqueSuite.stoppedView(p,b);
        // 0.4.244: a reader who stopped it and finished, back in the rooms as they left them (Aftermath); nothing here asks anything of them.
        if(stopped&&own.getBoolean("Completed")&&Aftermath.count(own))p.displayClientMessage(Component.literal(MASQUE_AFTER).withStyle(net.minecraft.ChatFormatting.GRAY,net.minecraft.ChatFormatting.ITALIC),true);
        for(int i=0;i<7;i++)for(int side:new int[]{-1,1}){var dancer=actor(p,place,"Dancer"+i+"_"+side,LiteraryActor.DANCER,new BlockPos(side*5,0,-11*i-6),true);if(dancer!=null){dancer.appearance(LiteraryActor.DANCER,chime||stopped?0:1);
            // Once their clock has stopped, the still dancers turn to whoever stopped it.
            if(stopped){float yaw=(float)Math.toDegrees(Math.atan2(-(p.getX()-dancer.getX()),p.getZ()-dancer.getZ()));dancer.setYRot(yaw);dancer.setYBodyRot(yaw);dancer.setYHeadRot(yaw);}}}
        if(!stopped&&time<5)heard(p,SoundEvents.BELL_BLOCK,b.offset(LiteraryRooms.CLOCK),2,.6F);
        // This runs every fifth tick, so the music needs a five-tick window to start in every world.
        if(!stopped&&time>=65&&time<70)heard(p,LiteraryRegistry.PARTY.get(),b.offset(0,0,-room*11-6),.65F,1);
        // 0.4.105: the steward's rule costs something. A second after the first stroke, a reader still moving is put back
        // a room, at its near door, and the rooms past it count again only once they are crossed again. Once a chime.
        if(chime&&time>=20&&!stopped&&own.contains("LastPosition")){Vec3 last=new Vec3(own.getDouble("LastX"),p.getY(),own.getDouble("LastZ"));long stroke=p.serverLevel().getGameTime()/400+1;
            if(last.distanceToSqr(p.position())>.0025&&own.getLong("CaughtChime0505")!=stroke){int back=Math.max(0,room-1);own.putLong("CaughtChime0505",stroke);own.putBoolean("MovedAtChime",true);
                own.putInt("Rooms",own.getInt("Rooms")&((1<<(back+1))-1));p.teleportTo(p.serverLevel(),b.getX()+.5,b.getY(),b.getZ()-11*back-1.5,180,p.getXRot());p.setDeltaMovement(Vec3.ZERO);
                var red=actor(p,place,"RedFigure"+back,LiteraryActor.RED_FIGURE,new BlockPos(0,0,-11*back-8),true);if(red!=null)red.say("The clock is speaking.");
                p.displayClientMessage(Component.literal("You moved while the clock spoke. You are a room further back."),true);}}
        own.putLong("LastPosition",p.blockPosition().asLong());own.putDouble("LastX",p.getX());own.putDouble("LastZ",p.getZ());
    }
    private static void usher(ServerPlayer p,BlockPos b,CompoundTag own){var place=LabyrinthPlace.USHER;var d=LabyrinthData.get(p.server);UsherStory.tick(p,b,own);var woman=actor(p,place,"Woman",LiteraryActor.COFFIN_WOMAN,LiteraryRooms.COFFIN,false);if(woman==null)return;var world=shared(d,place);
        woman.setNoGravity(true);
        // 0.4.587: a reader who knows what the lid asks and stands at the open coffin is kept, so that walking out of the house leaves it as it is.
        if(UsherStory.stands(p,b,own,world))shared(d,place,world);
        // 0.4.403, the owner's playtest: "she's not in the coffin. She's moving." The coffin is shared, and a friend on their storm night had
        // walked her out to the wing and the studio doors, where a reader on an earlier visit found her. She stands outside only while
        // someone in the house is on their storm night; with nobody on it she is back in her coffin, lying still where she was laid.
        if(world.getBoolean("WomanLeft")&&!stormHere(p,b,own)){world.putBoolean("WomanLeft",false);world.putBoolean("AtDoor0507",false);shared(d,place,world);}
        if(!world.getBoolean("WomanLeft")){var bed=Vec3.atBottomCenterOf(b.offset(LiteraryRooms.COFFIN));if(woman.position().distanceToSqr(bed)>.0025||woman.getYRot()!=0){woman.moveTo(bed.x,bed.y,bed.z,0,0);woman.setYHeadRot(0);woman.setYBodyRot(0);}woman.setDeltaMovement(Vec3.ZERO);}
        if(world.getBoolean("LidClosed"))woman.appearance(LiteraryActor.COFFIN_WOMAN,2);if(!world.contains("LidClosed")){woman.appearance(LiteraryActor.COFFIN_WOMAN,1);return;}
        if(!world.getBoolean("LidClosed")&&!world.getBoolean("WomanLeft"))woman.appearance(LiteraryActor.COFFIN_WOMAN,1);
        if(world.getBoolean("LidClosed")){if(own.getInt("Present")%80==0)sound(p,LiteraryRegistry.SCRATCH.get(),b.offset(LiteraryRooms.COFFIN),.4F+.1F*Math.min(3,own.getInt("Visit")),1);int cracks=Math.min(3,own.getInt("Visit")-1);if(cracks>world.getInt("Cracks")){for(int i=0;i<cracks;i++)for(int y=0;y<2;y++)LiteraryRooms.at(p.serverLevel(),b,UsherHouse.VAULT_WEST,-3+y,-27-i*2,LiteraryRegistry.VAULT_CRACK.get());world.putInt("Cracks",cracks);shared(d,place,world);}}
        else if(UsherStory.storm(p,own)&&!world.getBoolean("AtDoor0507")&&!watched(p.serverLevel(),woman.position().add(0,1,0))&&!watched(p.serverLevel(),b.offset(12,0,-34).getCenter())){woman.moveTo(Vec3.atBottomCenterOf(b.offset(12,0,-34)));woman.appearance(LiteraryActor.COFFIN_WOMAN,0);world.putBoolean("WomanLeft",true);shared(d,place,world);}
        // 0.4.182: a closed lid ends in the storm night's reading and the fall (UsherStory); an open one when she is seen standing in the wing.
        if(UsherStory.storm(p,own)&&!world.getBoolean("LidClosed")){boolean seen=world.getBoolean("WomanLeft")&&HouseWatchers.sees(p,woman.getEyePosition());if(seen&&own.getInt("Present")>120)ready(p,place,own,"found_her_outside_the_open_coffin");}
    }
    /** 0.4.403: whether any reader in this Usher house is on their storm night. */
    private static boolean stormHere(ServerPlayer p,BlockPos b,CompoundTag own){if(UsherStory.storm(p,own))return true;var d=LabyrinthData.get(p.server);for(var q:p.serverLevel().players())if(q!=p&&q.isAlive()&&!q.isSpectator()&&current(q)==LabyrinthPlace.USHER&&b.equals(base(q,LabyrinthPlace.USHER))&&UsherStory.storm(q,personal(d,q.getUUID(),LabyrinthPlace.USHER)))return true;return false;}
    /** 0.4.74: the rebuilt child's room keeps its own sequence; see {@link ChildRoom}. */
    private static void child(ServerPlayer p, BlockPos b, CompoundTag own) { ChildRoom.tick(p, b, own); }
    /**
     * 0.4.826: whether the crimson hall's floor lies bare before a reader who has cleared none of its snow: the snow was laid once for each
     * depth of it, so whoever came after five readers' visits found nothing to clear, and could not finish. It is laid as they come in, or
     * when they are not looking.
     */
    private static boolean bare(ServerPlayer p,BlockPos b,CompoundTag own){
        var l=p.serverLevel();if(own.getBoolean("ClearedSnow")||own.getInt("ThisVisitTicks")>60&&watched(l,b.offset(0,0,-24).getCenter()))return false;
        for(var at:BlockPos.betweenClosed(b.offset(-3,0,-27),b.offset(3,0,-21)))if(!io.github.knaitoe.theoldesthouse.house.Chunks.here(l,at)||l.getBlockState(at).is(Blocks.SNOW))return false;
        return true;
    }
    private static void crimson(ServerPlayer p,BlockPos b,CompoundTag own){var place=LabyrinthPlace.CRIMSON_HALL;var d=LabyrinthData.get(p.server);var world=shared(d,place);int layers=Math.min(5,own.getInt("Visit"));if(layers>world.getInt("SnowVisit")||bare(p,b,own)){for(int x=-3;x<=3;x++)for(int z=-27;z<=-21;z++){var at=b.offset(x,0,z);var s=p.serverLevel().getBlockState(at);if(NavigationAids.isClear(s)||s.is(Blocks.SNOW))p.serverLevel().setBlock(at,Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS,layers),F);}if(layers>world.getInt("SnowVisit")){world.putInt("SnowVisit",layers);shared(d,place,world);}}
        if(p.serverLevel().getBlockEntity(b.offset(0,0,-30)) instanceof JukeboxBlockEntity box){ItemStack disc=box.getItem(0);int index=disc.is(LiteraryRegistry.CYLINDER_ONE.get())?0:disc.is(LiteraryRegistry.CYLINDER_TWO.get())?1:disc.is(LiteraryRegistry.CYLINDER_THREE.get())?2:-1;
            var custom=disc.get(DataComponents.CUSTOM_DATA);boolean owns=custom!=null&&custom.copyTag().hasUUID(OWNER)&&custom.copyTag().getUUID(OWNER).equals(p.getUUID());if(index>=0&&owns&&box.getSongPlayer().isPlaying()&&box.getSongPlayer().getSong()!=null&&p.distanceToSqr(box.getBlockPos().getCenter())<225){if(own.getInt("Playing")!=index+1){own.putInt("Playing",index+1);own.putInt("Listen",0);}int listen=own.getInt("Listen")+5;own.putInt("Listen",listen);int length=(int)Math.ceil(box.getSongPlayer().getSong().lengthInSeconds()*20);if(listen>=length-5&&box.getSongPlayer().getTicksSinceSongStarted()>=length)own.putInt("HeardCylinders",own.getInt("HeardCylinders")|(1<<index));}else{own.putInt("Playing",0);own.putInt("Listen",0);}}
        if(own.getInt("HeardCylinders")==7&&own.getBoolean("ClearedSnow"))ready(p,place,own,"heard_all_three_cylinders_and_exposed_red_floor");else if(own.getInt("HeardCylinders")!=0)own.putInt("Beat",own.getInt("Visit"));
    }
    /** Long enough to see her face as the dark comes in; the reader is moved while the screen is black. */
    static final int BLY_HOLD=40;
    private static void bly(ServerPlayer p,BlockPos b,CompoundTag own){var place=LabyrinthPlace.BLY_ROUTE;var lady=actor(p,place,"Lady",LiteraryActor.LADY,new BlockPos(0,0,-4),false);if(lady==null)return;int time=(int)(p.serverLevel().getGameTime()%900);if(time%80<5)sound(p,LiteraryRegistry.DRIP.get(),lady.blockPosition(),.8F,1);
        // 0.4.105: standing in her way costs the reader their place. She holds them to her face while the room goes dark, and they
        // come up in the lake room's water with the cupboard they waited in no longer counting. The wait starts again.
        long now=p.serverLevel().getGameTime();if(own.contains("HeldUntil0506")){long until=own.getLong("HeldUntil0506");if(now<until)return;own.remove("HeldUntil0506");LiteraryMotion.release(p);
            if(now-until<100){p.teleportTo(p.serverLevel(),b.getX()+.5,b.getY()-3,b.getZ()-44.5,180,0);p.setDeltaMovement(Vec3.ZERO);own.putInt("RefugeTicks",0);own.putBoolean("WaitedInCloset",false);p.displayClientMessage(Component.literal("She took you down to the water with her."),true);}}
        // A reader is in a cupboard only inside one of the six presses (0.4.105); the rooms off the corridor are not cupboards.
        var door=BlyManor.cupboardDoor(p.blockPosition().subtract(b));boolean closet=door!=null;boolean closed=false;if(closet){var s=p.serverLevel().getBlockState(b.offset(door));closed=s.getBlock() instanceof DoorBlock&&!s.getValue(DoorBlock.OPEN);}
        if(closed&&time<740){own.putInt("RefugeTicks",own.getInt("RefugeTicks")+5);own.putBoolean("WaitedInCloset",true);}if(lady.distanceToSqr(p)<3&&Math.abs(p.getX()-b.getX()-.5)<1.1){own.putBoolean("Dragged",true);own.putBoolean(BlyFollows.FOLLOWS,true);own.putLong("HeldUntil0506",now+BLY_HOLD);LiteraryMotion.hold(p,now+BLY_HOLD);float hurt=Math.min(4,p.getHealth()-2);if(hurt>0)p.hurt(p.damageSources().drown(),hurt);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS,BLY_HOLD+40));HousePackets.send(p,new HouseFadePayload(30,20,30));sound(p,SoundEvents.PLAYER_HURT_DROWN,p.blockPosition(),1,.7F);return;}
        if(time>=740&&lady.getY()<=b.getY()-3.95&&own.getInt("RefugeTicks")>=200&&!closet&&p.getZ()<b.getZ()-34&&p.getY()>=b.getY()){if(own.getBoolean(BlyFollows.FOLLOWS)){own.putBoolean(BlyFollows.FOLLOWS,false);p.displayClientMessage(Component.literal("The drips pass the cupboard and go on to the water. She does not follow you now.").withStyle(net.minecraft.ChatFormatting.GRAY,net.minecraft.ChatFormatting.ITALIC),false);}ready(p,place,own,"waited_in_a_shut_closet_until_the_lake");}
    }
    private static void lot(ServerPlayer p,BlockPos b,CompoundTag own){var place=LabyrinthPlace.ELK_LOT;var d=LabyrinthData.get(p.server);var world=shared(d,place);LiteraryElk elk=null;if(world.hasUUID("Elk")&&p.serverLevel().getEntity(world.getUUID("Elk")) instanceof LiteraryElk e)elk=e;else if(!world.hasUUID("Elk")){elk=LiteraryRegistry.ELK.get().create(p.serverLevel());if(elk!=null){elk.moveTo(Vec3.atBottomCenterOf(b.offset(5,0,-23)));if(p.serverLevel().addFreshEntity(elk)){world.putUUID("Elk",elk.getUUID());shared(d,place,world);}}}
        int ticks=own.getInt("ThisVisitTicks");if(elk!=null){if(ticks<240)LiteraryMotion.legacyElk(elk,new Vec3(.03,0,-.1));else if(elk.getZ()>b.getZ()-53)LiteraryMotion.legacyElk(elk,new Vec3(0,0,-.22));if(HouseWatchers.sees(p,elk.getEyePosition()))own.putBoolean("ElkSeen",true);if(ticks==120){LiteraryRooms.at(p.serverLevel(),b,9,1,-23,Blocks.AIR);sound(p,SoundEvents.IRON_GOLEM_DAMAGE,b.offset(9,1,-23),1,.6F);}}
        for(int i=0;i<3;i++){var man=actor(p,place,"Accuser"+i,LiteraryActor.STRANGER,new BlockPos(i*8,0,-28),false);if(man!=null&&ticks%180<5)man.say(p.getGameProfile().getName()+"! You went out there. Tell us what you did.");}
        if(p.getZ()<b.getZ()-55&&own.getBoolean("ElkSeen")){own.putInt("FieldTicks",own.getInt("FieldTicks")+5);if(own.getInt("FieldTicks")%80==0){sound(p,LiteraryRegistry.HOOVES.get(),p.blockPosition().offset(3,0,-5),.75F,1.2F);for(int side:new int[]{-1,1}){var eye=actor(p,place,"Herd"+side,LiteraryActor.RED_FIGURE,new BlockPos(side*8,0,-75),true);if(eye!=null){eye.appearance(LiteraryActor.RED_FIGURE,3);eye.moveTo(p.getX()+side*7,p.getY(),p.getZ()-5,0,0);}}}
            if(p.getZ()<b.getZ()-103&&own.getInt("FieldTicks")>=180&&own.getInt("FieldLoops")>0){HousePackets.send(p,new HouseFadePayload(20,40,40));p.teleportTo(p.serverLevel(),b.getX()+.5,b.getY(),b.getZ()-6.5,180,0);ready(p,place,own,"escaped_the_looping_field_and_read_own_clipping");}}
        if(p.getZ()<b.getZ()-108&&!own.getBoolean("Ready")){p.teleportTo(p.serverLevel(),p.getX(),p.getY(),b.getZ()-67.5,p.getYRot(),p.getXRot());own.putInt("FieldLoops",own.getInt("FieldLoops")+1);}
    }
    private static void fan(ServerPlayer p,BlockPos b,CompoundTag own){ElkFanSequence.reader(p,b,own);}
    /** The owner's five-second fan ending resolves its existing source before the native return. */
    static void finishFan(ServerPlayer p,CompoundTag own){
        if(!inside(p,LabyrinthPlace.ELK_FAN)||!own.getBoolean("BladeStrike")||!own.getBoolean("ElkThroughFan")||!own.getBoolean("Read_Source")||own.getBoolean("Completed"))return;
        own.putBoolean("Ready",true);own.putString("Outcome","held_the_fan_platform_and_was_thrown_out");WitnessAccount.resolve(p,WitnessAccount.Story.of(LabyrinthPlace.ELK_FAN.id()),own.getString("Outcome"));own.putBoolean("Completed",true);LabyrinthData.get(p.server).setCompleted(LabyrinthPlace.ELK_FAN.id(),true);finishReward(p,LabyrinthPlace.ELK_FAN,own);
    }
    private static void mapping(ServerPlayer p,BlockPos b,CompoundTag own){if(own.getBoolean("Read_Source"))MappingNights.floorPlan(p,b,own);MappingNights.reader(p,b,own);}
    private static void rabbit(ServerPlayer p,BlockPos b,CompoundTag own){HolyRabbit.reader(p,b,own);}
    private static boolean reask(ServerPlayer p,CompoundTag own){if(own.getList("Offers",Tag.TAG_COMPOUND).isEmpty())return false;ConfessionAnswers.offer(p,own,own.getInt("Chapter"));return true;}
    /** What the Confession's visitor says while the clean book is not between them: once in full, then twice more, shorter, long after. */
    static final String[] BOOK_ASKS={"There is a clean book on the low shelf. Put it between us.","The book on the low shelf. Between us.","The low shelf."};
    private static void confession(ServerPlayer p,BlockPos b,CompoundTag own){var place=LabyrinthPlace.CONFESSION;
        int chapter=own.getInt("Chapter");if(chapter>=LiteraryTexts.CONFESSION.length){if(own.getInt("Visit")>own.getInt("SealedVisit")&&own.getBoolean("Read_Journal"))ready(p,place,own,"read_the_sealed_journal_signed_with_own_name");return;}
        var visitor=actor(p,place,"Visitor",LiteraryActor.VISITOR,new BlockPos(1,0,-22),false);if(visitor==null||p.distanceToSqr(visitor)>64||!HouseWatchers.sees(p,visitor.getEyePosition()))return;
        if(own.getInt("ChapterVisit")==own.getInt("Visit"))return;
        var laid=ConfessionBooks.tableBook(p,own);int slot=-1;
        if(laid==null)for(int i=0;i<p.getInventory().getContainerSize();i++){var book=p.getInventory().getItem(i);if(!book.is(Items.WRITABLE_BOOK)||!ConfessionBooks.owned(book,p))continue;
            var pages=book.get(DataComponents.WRITABLE_BOOK_CONTENT);if(!own.hasUUID("Journal")&&pages!=null&&pages.pages().stream().anyMatch(page->!page.raw().isBlank()))continue;
            var custom=book.get(DataComponents.CUSTOM_DATA);if(!own.hasUUID("Journal")||custom!=null&&custom.copyTag().hasUUID("Journal")&&custom.copyTag().getUUID("Journal").equals(own.getUUID("Journal"))){slot=i;break;}}
        if(laid==null&&slot<0){
            // 0.4.561 (the standard cast checks: he said this sentence every five seconds until the book was laid down): he says it
            // once, reminds the reader twice more, a long while apart and in fewer words, and after that only waits.
            if(own.getInt("BookAskVisit0561")!=own.getInt("Visit")){own.putInt("BookAskVisit0561",own.getInt("Visit"));own.putInt("BookAsked0561",0);own.putInt("BookAskAt0561",0);}
            int present=own.getInt("Present"),asked=own.getInt("BookAsked0561");
            if(present%100==0&&asked<BOOK_ASKS.length&&present>=own.getInt("BookAskAt0561")){visitor.say(BOOK_ASKS[asked]);own.putInt("BookAsked0561",asked+1);own.putInt("BookAskAt0561",present+600*(asked+1));}
            return;
        }
        var quill=laid==null?p.getInventory().getItem(slot):laid.getItem();
        if(!own.hasUUID("Journal")){own.putUUID("Journal",UUID.randomUUID());CustomData.update(DataComponents.CUSTOM_DATA,quill,t->{t.putUUID("Journal",own.getUUID("Journal"));t.putUUID(OWNER,p.getUUID());});var initial=quill.get(DataComponents.WRITABLE_BOOK_CONTENT);if(initial!=null)own.putString("InitialWriting",initial.pages().stream().map(v->v.raw()).collect(java.util.stream.Collectors.joining("\n\n")));}

        // 0.4.123: between chapters he rests a moment, then goes on in the same sitting.
        int rest=own.getInt("RestTicks");if(rest>0){own.putInt("RestTicks",rest-5);return;}
        String sentence=LiteraryTexts.CONFESSION[chapter];int offset=own.getInt("WordOffset");String[] words=sentence.split(" ");int timer=own.getInt("WordTicks")+5;own.putInt("WordTicks",timer);if(timer<15)return;own.putInt("WordTicks",0);
        String transcript=own.getString("JournalText");if(offset<words.length){transcript+=words[offset]+" ";own.putString("JournalText",transcript);own.putInt("WordOffset",offset+1);visitor.say(sentence.substring(0,Math.min(sentence.length(),transcript.length())));}
        // 0.4.121: the sentence down, he asks the one holding the pen a question and waits for their own words.
        else if(!ConfessionAnswers.settled(p,visitor,own,chapter)){}
        else{transcript=own.getString("JournalText");chapter++;own.putInt("Chapter",chapter);own.putInt("WordOffset",0);own.putInt("Beat",own.getInt("Visit"));if(chapter==LiteraryTexts.CONFESSION.length){transcript+="\n\n"+LiteraryTexts.counts(p)+"\n\nSigned: "+p.getGameProfile().getName();own.putString("JournalText",transcript);own.putString("Statistics",LiteraryTexts.counts(p));var signed=HouseWriting.book("The listener's confession",p.getGameProfile().getName(),HouseWriting.WritingStyle.WILL,ConfessionAnswers.pages(own,LiteraryTexts.counts(p),p.getGameProfile().getName()));CustomData.update(DataComponents.CUSTOM_DATA,signed,t->{t.putUUID("Journal",own.getUUID("Journal"));t.putUUID(OWNER,p.getUUID());});own.put("SignedJournal",signed.save(p.registryAccess()));own.putInt("SealedVisit",own.getInt("Visit"));quill.shrink(1);if(laid!=null){laid.discard();own.remove("TableJournal");}LiteraryRooms.at(p.serverLevel(),b,10,1,-29,Blocks.CRACKED_STONE_BRICKS);p.displayClientMessage(Component.literal("The book is gone from your hand. The wall behind the desk has a new seam."),false);return;}}
        var nativePages=new ArrayList<net.minecraft.server.network.Filterable<String>>();String written=own.getString("InitialWriting")+"\n\n"+transcript;for(int start=0;start<written.length();start+=250)nativePages.add(net.minecraft.server.network.Filterable.passThrough(written.substring(start,Math.min(written.length(),start+250))));quill.set(DataComponents.WRITABLE_BOOK_CONTENT,new WritableBookContent(nativePages));if(laid!=null)laid.setItem(quill.copy());else p.getInventory().setChanged();
    }
    public static @Nullable LakeWitchEntity huntBody(ServerPlayer p,LabyrinthPlace place,BlockPos rel){var d=LabyrinthData.get(p.server);int copy=copy(p,place);var world=shared(d,place,copy);if(world.hasUUID("Witch")){var e=p.serverLevel().getEntity(world.getUUID("Witch"));if(e instanceof LakeWitchEntity w){w.literaryHunt(base(p,place),place);return w;}return null;}var w=DrownedTownRegistry.LAKE_WITCH.get().create(p.serverLevel());if(w==null)return null;w.setNoAi(true);w.setNoGravity(true);w.literaryHunt(base(p,place),place);w.setPersistenceRequired();w.addTag("LiteraryHunt");w.moveTo(Vec3.atBottomCenterOf(base(p,place).offset(rel)));if(!p.serverLevel().addFreshEntity(w))return null;world.putUUID("Witch",w.getUUID());shared(d,place,copy,world);return w;}
    private static void pursue(ServerPlayer p,Entity body,double speed,boolean water){Vec3 delta=p.position().subtract(body.position()).multiply(1,0,1);if(delta.lengthSqr()<.01)return;body.setYRot((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));body.move(MoverType.SELF,delta.normalize().scale(speed*5));if(water)body.setPos(body.getX(),base(p,current(p)).getY(),body.getZ());}
    private static void hunt(ServerPlayer p,BlockPos b,LabyrinthPlace place,CompoundTag own){
        if(place==LabyrinthPlace.CAMP_BLOOD){var killer=actor(p,place,"Killer",LiteraryActor.KILLER,new BlockPos(12,0,-48),false);if(killer==null)return;if((own.getBoolean("Pursued")||own.getBoolean("Schedule")||own.getBoolean("RangBell"))&&p.getZ()<b.getZ()-95&&own.getInt("Present")>180)ready(p,place,own,"escaped_past_the_last_cabins");return;}
        var witch=huntBody(p,place,place==LabyrinthPlace.MOVIE_NIGHT?MovieNight.WITCH_START:CostumeNight.WITCH_START);
        // The canoes, the pier and the film (and the costume party) go on whether or not her body is loaded here.
        if(witch==null){if(place==LabyrinthPlace.MOVIE_NIGHT)MovieNight.reader(p,b,own,null);if(place==LabyrinthPlace.COSTUME_NIGHT)CostumeNight.reader(p,b,own,null);return;}
        if(place==LabyrinthPlace.COSTUME_NIGHT)CostumeNight.reader(p,b,own,witch);
        if(place==LabyrinthPlace.MOVIE_NIGHT)MovieNight.reader(p,b,own,witch);

    }
    public static BlockPos diaryPosition(int i){return DevilsRockHouse.PAGES[i];}
    private static void set(ServerPlayer p,BlockPos b,CompoundTag own){var place=LabyrinthPlace.GHOSTS_SET;boolean mark=Math.abs(p.getX()-b.getX())<=6&&p.getZ()<b.getZ()-19&&p.getZ()>b.getZ()-21&&p.serverLevel().getBlockState(p.blockPosition()).is(LiteraryRegistry.PROP.get());
        var mother=actor(p,place,"Mother",LiteraryActor.FAMILY_MOTHER,new BlockPos(-6,0,-31),false);var father=actor(p,place,"Father",LiteraryActor.FAMILY_FATHER,new BlockPos(3,0,-34),false);var child=actor(p,place,"Child",LiteraryActor.FAMILY_CHILD,new BlockPos(5,0,-33),false);
        if(mark){own.putInt("MarkTicks",own.getInt("MarkTicks")+5);if(own.getInt("MarkTicks")%40==5){camera(p,place,own,40);if(mother!=null)mother.say("We have everything we need. Say it again, for the camera.");if(father!=null)father.say("This is a good home. We are a family.");}for(int x:new int[]{-17,17})LiteraryRooms.at(p.serverLevel(),b,x,3,-25,Blocks.SEA_LANTERN);}
        else if(own.getInt("MarkTicks")>=120){own.putInt("OffMarkTicks",own.getInt("OffMarkTicks")+5);HousePackets.send(p,new LiteraryViewPayload(-1,0,0,new CompoundTag()));if(mother!=null)mother.say("The light is off. Please stop saying that.");if(child!=null){child.appearance(LiteraryActor.FAMILY_CHILD,3);if(!own.getBoolean("BehindPlaced")&&!watched(p.serverLevel(),child.getEyePosition())){child.moveTo(p.getX()-p.getLookAngle().x*3,p.getY(),p.getZ()-p.getLookAngle().z*3,0,0);own.putBoolean("BehindPlaced",true);}if(own.getBoolean("BehindPlaced")&&HouseWatchers.sees(p,child.getEyePosition()))own.putBoolean("BehindSeen",true);}if(own.getInt("OffMarkTicks")>=80&&own.contains("Confession")&&own.getBoolean("BehindSeen"))ready(p,place,own,"left_the_mark_and_read_own_confession_transcript");}
    }
    private static void camera(ServerPlayer p,LabyrinthPlace place,CompoundTag own,int ticks){var b=base(p,place);var camera=actor(p,place,"Camera",LiteraryActor.CAMERA,LiteraryRooms.CAMERA,true);if(camera==null)return;camera.setInvisible(true);camera.setNoGravity(true);camera.moveTo(b.getX()+.5,b.getY()+1.5,b.getZ()-28.5,180,8);HousePackets.send(p,new LiteraryViewPayload(camera.getId(),Math.min(60,ticks),0,new CompoundTag()));}
}
