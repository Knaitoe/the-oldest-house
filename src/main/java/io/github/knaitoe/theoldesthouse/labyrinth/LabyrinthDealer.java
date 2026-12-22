package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseConfig;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.util.RandomSource;

/**
 * The house deals the doors. Players can tilt the odds, but never summon a
 * place on demand.
 *
 * Physical doors and new ordinary links are shared. Story availability,
 * saved discoveries, dry spells, leaks and Hillary's scent remain personal.
 *
 * A new route is dealt once; revisits restore it. Ordinary links discovered
 * on the same new route are shared, while story availability and deliberate
 * companion searches remain personal. A long eligible dry spell still
 * guarantees a story. One discovery budget prevents stacking a story,
 * anomaly and physical hazard at the same arrival.
 *
 * The approach stays domestic for the first five crossings. Stories become
 * possible at six, impossible geometry at eight, and larger expansions at
 * twelve and sixteen. An active pet rescue or a deliberately given scent
 * can still find its story without waiting for the ordinary approach.
 */
public final class LabyrinthDealer {
    /** Percent of gray doors that leak anyway. */
    public static final int LYING_LEAK_CHANCE = 15;
    /** How much likelier a begun, unfinished multi-visit vignette is than any other vignette. */
    public static final int UNFINISHED_WEIGHT = 3;

    private LabyrinthDealer() {
    }

    public static List<LabyrinthPlace> vignettesAvailable(LabyrinthData data) {
        List<LabyrinthPlace> places = new ArrayList<>();
        for (LabyrinthPlace place : LabyrinthPlace.values()) {
            if (!place.isVignette()
                    || place == LabyrinthPlace.SHALLOWS
                    || place == LabyrinthPlace.PHONE_CANOE
                    || place == LabyrinthPlace.GOATMAN
                    || place == LabyrinthPlace.TED_CAVER
                    || place == LabyrinthPlace.BACKSEAT
                    || place == LabyrinthPlace.SILO
                    || place == LabyrinthPlace.WAY_OUT
                    || place == LabyrinthPlace.HOLLOWAY_CAMP
                    || place == LabyrinthPlace.HIDE_AND_CLAP
                    || (NovelVignettes.isNovel(place) && place.kind()!=LabyrinthPlace.Kind.RECURRING)
                    || LiteraryRooms.isLiterary(place)
                    || (place.isFinishable() && data.isCompleted(place.id()))
                    || (place.needsMaking() && !data.isReady(place.id()))) {
                continue;
            }
            places.add(place);
        }
        return places;
    }

    /**
     * A story this reader has finished and can no longer be dealt: its door is only a passage for them. Recurring
     * places never finish; a shared ending still owed to this reader keeps its story. 0.4.542: an ending that has landed for a reader
     * (LiteraryVignettes.ended) finishes it too, read or not: a door already dealt to the Pell house was still a way into it after one.
     */
    public static boolean finishedFor(LabyrinthData data,UUID player,LabyrinthPlace place){
        if(!place.isFinishable()||place.slot()<0)return false;
        var story=WitnessAccount.Story.of(place.id());
        boolean done=story!=null?WitnessAccount.has(data,player,story)||LiteraryVignettes.ended(data,player,place):data.isCompleted(place.id());
        return done&&!vignettesAvailable(data,player).contains(place);
    }

    /** A shared ending can still be examined by an explorer who has not recorded its aftermath. */
    public static List<LabyrinthPlace> vignettesAvailable(LabyrinthData data,UUID player) {
        List<LabyrinthPlace> places=new ArrayList<>(vignettesAvailable(data));
        for(var site:LabyrinthPlace.values())if(LiteraryVignettes.canDeal(data,player,site))places.add(site);
        if (IndianLakeProgress.canDealShallows(data, player)) places.add(LabyrinthPlace.SHALLOWS);
        if (PhoneCanoe.canDeal(data,player)) places.add(LabyrinthPlace.PHONE_CANOE);
        if (GoatmanVignette.canDeal(data,player)) places.add(LabyrinthPlace.GOATMAN);
        if (CaverVignette.canDeal(data,player)) places.add(LabyrinthPlace.TED_CAVER);
        if (HollowayVignette.canDeal(data,player)) places.add(LabyrinthPlace.HOLLOWAY_CAMP);
        if (BackseatSites.canDeal(data,player)) places.add(LabyrinthPlace.BACKSEAT);
        if (SiloSites.canDeal(data,player)) places.add(LabyrinthPlace.SILO);
        // 0.4.199: the way out, once to each reader who has been in the House long enough to want out.
        if (WayOut.canDeal(data,player)) places.add(LabyrinthPlace.WAY_OUT);
        // 0.4.158: every reader plays the clapping game once, in a room of their own.
        if (HideAndClap.canDeal(data,player)) places.add(LabyrinthPlace.HIDE_AND_CLAP);
        for(var p:NovelVignettes.PLACES)if(NovelVignettes.canDeal(data,player,p)&&!places.contains(p))places.add(p);
        if(data.isCompleted(PreservedCave.ID)&&PreservedCave.phoneWaiting(data,player))places.add(LabyrinthPlace.PRESERVED_CAVE);
        for(LabyrinthPlace place:LabyrinthPlace.values()){
            WitnessAccount.Story story=WitnessAccount.Story.of(place.id());
            if(story!=null&&!LiteraryRooms.isLiterary(place)&&!NovelVignettes.isNovel(place)&&place.isFinishable()&&data.isCompleted(place.id())&&!WitnessAccount.has(data,player,story)&&!places.contains(place))places.add(place);
        }
        // 0.4.244: a finished pool or flat comes back, as it was left, to the reader who finished it (Aftermath).
        for(var site:Aftermath.PLACES)if(!places.contains(site)&&Aftermath.canDeal(data,player,site))places.add(site);
        // A recurring home copy needs an interval; a deliberate scent may still seek it.
        if(!data.hillaryScent(player))places.removeIf(p->p==LabyrinthPlace.RED_ROOM
                && data.recentVisit(player,p)>=0 && data.recentVisit(player,p)<6);
        places.removeIf(site->LiteraryCabinChoices.closed(data,player,site));
        // 0.4.146: a thread whose next beat needs a member who is not here is not dealt to the others alone.
        places.removeIf(site->VignetteThreads.waiting(data,player,site));
        // 0.4.156: a reader who goes down to the lake in Tess's place is not dealt it while their diver is about elsewhere.
        places.removeIf(site->site==LabyrinthPlace.LAKE_HOUSE&&LakeHousePairs.waiting(data,player));
        // Only places that already stand can be dealt; deeper ones are still being built ahead of explorers.
        places.removeIf(site->site!=LabyrinthPlace.FAMILY_COPY&&site!=LabyrinthPlace.OLD_CABIN&&!LabyrinthBuilder.isPlaceReady(data,site));
        // 0.4.327: the scenes that ask a reader to speak wait until they have spoken at Speak Up (SpeakUp).
        if(SpeakUp.held(data,player))places.removeIf(SpeakUp::needsVoice);
        return places;
    }

    public static int vignetteChance(LabyrinthData data, UUID player) {
        if (vignettesAvailable(data,player).isEmpty()) {
            return 0;
        }
        return storyChance(data, player);
    }

    /** The chance that a hall's doors include a story door, whatever stories there are to put behind it. */
    static int storyChance(LabyrinthData data, UUID player) {
        boolean rescue = rescueNeeded(data, player);
        int depth = data.returnDepth(player);
        if (!rescue && LabyrinthPacing.domestic(depth)) return 0;
        if (!rescue && !LabyrinthPacing.storyDue(data, player)) return 0;
        int base = rescue ? 65 : HouseConfig.setting(depth < 10 ? HouseConfig.STORY_EARLY_CHANCE : HouseConfig.STORY_BASE_CHANCE);
        int step = rescue ? 25 : HouseConfig.setting(HouseConfig.STORY_CHANCE_STEP);
        if (!rescue && data.dryDeals(player)>=HouseConfig.setting(HouseConfig.STORY_DRY_GUARANTEE)) return 100;
        return (int) Math.min(100L, base + (long) step * data.dryDeals(player));
    }

    public static int dealWeight(LabyrinthData data, LabyrinthPlace place) {
        return place.isMultiVisit() && !data.isCompleted(place.id()) && data.state(place.id()).getInt("Visit") > 0
                ? UNFINISHED_WEIGHT : 1;
    }

    /**
     * 0.4.105: a personal story is begun by the reader's own visits. Literary rooms and Holloway's camp keep their visits
     * per reader and never write the shared counter, so the shared check alone never gave them the begun weight.
     */
    public static int dealWeight(LabyrinthData data, UUID player, LabyrinthPlace place) {
        int weight = begunWeight(data, player, place);
        // 0.4.159: a reader the porch settled as one who takes the road is dealt roads and open air twice as often.
        if (NovelRooms.outside(place) && HouseRead.value(data, player, HouseRead.Trait.HOME, true).equals("RUNAWAY")) weight *= 2;
        // 0.4.333: the state route's reflector, carried, leans the dealing a little toward roads and open air.
        if (NovelRooms.outside(place) && (StateRoute.carriesReflector(player) || MarshSupper.carriesClapper(player))) weight = (weight * 3 + 1) / 2;
        // 0.4.350: the Barretts' dry seed head, carried, leans the dealing a little toward places where things grow.
        if (GrowingThings.overgrown(place) && GrowingThings.carriesSeed(player)) weight = (weight * 3 + 1) / 2;
        return weight;
    }
    private static int begunWeight(LabyrinthData data, UUID player, LabyrinthPlace place) {
        // 0.4.826: Lamesa's four nights are as many visits, though the town is never finished with (LabyrinthPlace.Kind.RECURRING).
        if ((place.isMultiVisit() || place == LabyrinthPlace.THE_LIST) && LiteraryRooms.isLiterary(place)) {
            var own = LiteraryVignettes.personal(data, player, place);
            // 0.4.203: while the tape's count runs, the shop comes back to its reader far more often; stopping it is there.
            if (place == LabyrinthPlace.WORK_PRINT && WorkPrint.running(own)) return UNFINISHED_WEIGHT * 3;
            return own.getInt("Visit") > 0 && !own.getBoolean("Completed") ? UNFINISHED_WEIGHT : 1;
        }
        if (place == LabyrinthPlace.HOLLOWAY_CAMP) {
            // Taking something is what begins his story: the camp comes back for the reader who owes it a visit.
            return HollowayVignette.personal(data, player).getBoolean("Looted") && !WitnessAccount.has(data, player, WitnessAccount.Story.HOLLOWAY) ? UNFINISHED_WEIGHT : 1;
        }
        return dealWeight(data, place);
    }

    public static int rememberedWeight(LabyrinthData data, UUID player, LabyrinthPlace place, int ordinaryWeight) {
        if(place==LabyrinthPlace.MOTHER_DEN&&rescueNeeded(data,player))return Math.max(1,ordinaryWeight)*96;
        // 0.4.53: what followed a reader home from the trailer keeps the trailer near; the way to be rid of it is there.
        if(place==LabyrinthPlace.GOATMAN&&GoatmanHaunt.haunted(data,player))return Math.max(1,ordinaryWeight)*24;
        boolean special = place.isVignette() || !LabyrinthPacing.ordinary(place);
        int age = data.recentVisit(player, place);
        if (!special) return ordinaryWeight * (age < 0 ? 12 : age < 3 ? 3 : 8);
        int factor = age < 0 ? 12 : age == 0 ? 1 : age < 3 ? 2 : age < 6 ? 4 : 8;
        return io.github.knaitoe.theoldesthouse.house.HouseExperience.weight(data,player,place,ordinaryWeight * factor);
    }

    public static boolean rescueNeeded(LabyrinthData data,UUID player) {
        return data.state(MotherOfStrays.ID).getCompound("LivingPetOwners").getBoolean(player.toString());
    }

    private static LabyrinthPlace pickVignette(LabyrinthData data, UUID player, List<LabyrinthPlace> vignettes, RandomSource random) {
        int total = 0;
        for (LabyrinthPlace place : vignettes) {
            total += rememberedWeight(data, player, place, dealWeight(data, player, place));
        }
        int roll = random.nextInt(total);
        for (LabyrinthPlace place : vignettes) {
            roll -= rememberedWeight(data, player, place, dealWeight(data, player, place));
            if (roll < 0) {
                return place;
            }
        }
        return vignettes.get(vignettes.size() - 1);
    }

    /** Route depth controls pressure, even in a world with completed stories. */
    public static int mazeTier(LabyrinthData data, UUID player) {
        int depth = data.returnDepth(player);
        return depth < LabyrinthPacing.STORY_DEPTH ? 0 : Math.min(3, 1 + (depth - LabyrinthPacing.STORY_DEPTH) / 4);
    }

    public static List<LabyrinthPlace> grayAvailable(LabyrinthData data, UUID player) {
        int tier = mazeTier(data, player);
        List<LabyrinthPlace> gray = new ArrayList<>();
        gray.addAll(HallwayVariants.PLACES);
        gray.add(LabyrinthPlace.JUNCTION);
        gray.add(LabyrinthPlace.GRAY_CORRIDOR);
        gray.add(LabyrinthPlace.STRAIGHT_HALL);
        gray.add(LabyrinthPlace.BENT_HALL);
        gray.add(LabyrinthPlace.CROSS_HALL);
        gray.add(LabyrinthPlace.ALCOVE_HALL);
        gray.add(LabyrinthPlace.OFFSET_HALL);
        gray.add(LabyrinthPlace.SERVICE_LANDING);
        // 0.4.197: the four halls that are just hallways.
        gray.add(LabyrinthPlace.JOGGED_HALL);
        gray.add(LabyrinthPlace.FORKED_HALL);
        gray.add(LabyrinthPlace.PILLAR_HALL);
        gray.add(LabyrinthPlace.ZIGZAG_HALL);
        // 0.4.199: the vaulted hall and the crumbled hall.
        gray.add(LabyrinthPlace.VAULTED_HALL);
        gray.add(LabyrinthPlace.CRUMBLED_HALL);
        // 0.4.390: the new ordinary halls (OrdinaryHalls).
        gray.add(LabyrinthPlace.LAUNDRY_HALL);
        gray.add(LabyrinthPlace.BEDROOM_HALL);
        gray.add(LabyrinthPlace.ATRIUM_HALL);
        // 0.4.199: the puzzle rooms, offered by their own pacing (PuzzleRooms.weight); the deep ones only from the strange depths.
        gray.add(LabyrinthPlace.BORROWED_LIGHT);
        gray.add(LabyrinthPlace.SERVICE_LIFT);
        gray.add(LabyrinthPlace.TURNING_LANDING);
        gray.add(LabyrinthPlace.DRAFT_ROOM);
        // 0.4.231: the shut-up rooms (an ordinary hall from the fourth crossing) and the cloakroom (a puzzle room).
        gray.add(LabyrinthPlace.DUST_HALL);
        gray.add(LabyrinthPlace.PROPPED_DOOR);
        // 0.4.250: the folding room (FoldingRooms), a puzzle room.
        gray.add(LabyrinthPlace.FOLDING_ROOM);
        // 0.4.251: the window cleaner (WindowCleaner), a puzzle room.
        gray.add(LabyrinthPlace.WINDOW_CLEANER);
        // 0.4.252: the night operator (NightOperator), a puzzle room.
        gray.add(LabyrinthPlace.NIGHT_OPERATOR);
        // 0.4.254: the fuse room (FuseRooms), a puzzle room.
        gray.add(LabyrinthPlace.FUSE_ROOM);
        // 0.4.256: the header tank (HeaderTanks), a puzzle room.
        gray.add(LabyrinthPlace.HEADER_TANK);
        gray.add(LabyrinthPlace.RESONANT_PIPE);
        gray.add(LabyrinthPlace.CLOCKWORK_ATTIC);
        gray.add(LabyrinthPlace.COLD_PANTRY);
        // 0.4.306: the tension room (TensionRooms), a puzzle room.
        gray.add(LabyrinthPlace.TENSION_ROOM);
        gray.add(LabyrinthPlace.TENSION_ROOMS);
        // 0.4.306: the Sphinx's first crossing (Sphinx), a rare detour in the domestic halls.
        gray.add(LabyrinthPlace.SPHINX_VESTIBULE);
        // 0.4.335: her second crossing (SphinxStair), a rare detour in the middle stone halls.
        gray.add(LabyrinthPlace.SPHINX_STAIR);
        // 0.4.338: her third crossing (SphinxShelf), a rare detour in the dark halls, the staircase approach included.
        gray.add(LabyrinthPlace.SPHINX_SHELF);
        gray.add(LabyrinthPlace.SPHINX_FIELD);
        // 0.4.309: the yard's turn-around (YardRooms), an outdoor breather, from the third crossing.
        gray.add(LabyrinthPlace.YARD_TURNAROUND);
        gray.add(LabyrinthPlace.YARD_DITCH);gray.add(LabyrinthPlace.YARD_CLOTHESLINE);
        gray.add(LabyrinthPlace.YARD_SURVEY);gray.add(LabyrinthPlace.YARD_FLOOD);
        // 0.4.345: the Stock Gate (YardStock), the survey family's deep puzzle, paced by PuzzleRooms.
        gray.add(LabyrinthPlace.YARD_STOCK);
        // 0.4.345: the Windbreak (YardWind), a hazard in the deep halls.
        gray.add(LabyrinthPlace.YARD_WINDBREAK);
        // 0.4.346: the ditch in flood (YardFlash), a hazard from the strange depths.
        gray.add(LabyrinthPlace.YARD_DITCH_FLOOD);
        // 0.4.347: the storm field (YardStorm), a hazard in the deep halls.
        gray.add(LabyrinthPlace.YARD_STORM_FIELD);
        // 0.4.358: the Survey Stakes' deeper variant (YardFields.surveyDeep), paced as a deep survey room.
        gray.add(LabyrinthPlace.YARD_SURVEY_DEEP);
        // 0.4.322: the yard's exceptional crossings (YardCrossings), each once to a reader who has learned the ordinary yard.
        gray.addAll(YardCrossings.PLACES);
        // 0.4.232: the familiar room, from the third crossing, and far more readily while someone is in it (FamiliarRoom.weight).
        gray.add(LabyrinthPlace.FAMILIAR_KITCHEN);
        // 0.4.261: the quiet room and its four siblings, the rest rooms (QuietRooms): one each, none again within six rooms.
        gray.addAll(QuietRooms.FAMILY);
        int depth = data.returnDepth(player);
        // 0.4.264: Johnny Truant's places, from the crossing where stories begin, weighted by the reader's time without him.
        gray.addAll(TruantPlaces.dealt(depth));
        if (depth >= LabyrinthPacing.STRANGE_DEPTH) gray.add(LabyrinthPlace.FOLDED_MAZE);
        if (depth >= LabyrinthPacing.STRANGE_DEPTH) gray.addAll(List.of(LabyrinthPlace.LAMP_ROOMS, LabyrinthPlace.TWIN_LIFT, LabyrinthPlace.TURNING_STAIR, LabyrinthPlace.VENT_ROOMS, LabyrinthPlace.SPRUNG_ROOMS, LabyrinthPlace.AIRING_ROOMS, LabyrinthPlace.FOLDED_ROOMS, LabyrinthPlace.FUSE_ROOMS, LabyrinthPlace.HEADER_TANKS, LabyrinthPlace.RESONANT_PIPES, LabyrinthPlace.SETTLING_FLOOR, LabyrinthPlace.CLOCKWORK_ATTICS, LabyrinthPlace.FEET_UP_LATER));
        if (depth >= LabyrinthPacing.DEEP_DEPTH) gray.add(LabyrinthPlace.DEEP_MAZE);
        if (depth >= LabyrinthPacing.ABYSS_DEPTH) gray.add(LabyrinthPlace.ABYSS_MAZE);
        // From nine forward crossings (0.4.393, R4; it was seven), newly discovered ordinary halls are stone.
        if (depth >= LabyrinthPacing.STONE_DEPTH) {
            gray.add(LabyrinthPlace.STONE_GALLERY);
            gray.add(LabyrinthPlace.STONE_CROSSING);
            gray.add(LabyrinthPlace.STONE_DESCENT);
            gray.add(LabyrinthPlace.STONE_ARCADE);
            gray.add(LabyrinthPlace.STONE_BEND);
            gray.add(LabyrinthPlace.STONE_LANDING);
            // 0.4.234: the gallery whose vault sheds grit, so footprints keep in the stone too.
            gray.add(LabyrinthPlace.STONE_DUST);
            // 0.4.391: the cistern walk and the library stacks (OrdinaryHalls), stone halls of their own.
            gray.add(LabyrinthPlace.CISTERN_HALL);
            gray.add(LabyrinthPlace.STACKS_HALL);
        }
        // 0.4.208: the dark halls, from sixteen.
        if (depth >= DarkHalls.DARK_DEPTH) gray.addAll(DarkHalls.HALLS);
        if (tier >= 1) {
            gray.add(LabyrinthPlace.LONG_HALLWAY);
            gray.add(LabyrinthPlace.FLOODED_PASSAGE);
            gray.add(LabyrinthPlace.FALSE_DISTANCE);
            gray.add(LabyrinthPlace.EXPLORER_CAMP);
        }
        if (tier >= 2) {
            gray.add(LabyrinthPlace.SPIRAL_STAIR);
            gray.add(LabyrinthPlace.FRACTURED_WALKWAY);
            gray.add(LabyrinthPlace.LIGHT_SINK);
            gray.add(LabyrinthPlace.BLIND_STRETCH);
            gray.add(LabyrinthPlace.MOVING_THRESHOLD);
        }
        if (tier >= 3) {
            gray.add(LabyrinthPlace.HOTEL_HALLWAY);
            gray.add(LabyrinthPlace.COMPRESSION_PASSAGE);
            gray.add(LabyrinthPlace.GRAVITY_DRIFT);
            gray.add(LabyrinthPlace.DUPLICATE_PASSAGE);
        }
        for(var place:LabyrinthPlace.values())if(HazardVariety.added(place)&&HazardVariety.tier(place)<=tier)gray.add(place);
        gray.removeIf(place -> !LabyrinthBuilder.isPlaceReady(data, place));
        return gray;
    }

    public enum Scent {
        SEEKING,
        ALREADY,
        NOTHING
    }

    public static Scent giveScent(LabyrinthData data, UUID player) {
        if (vignettesAvailable(data,player).isEmpty()) {
            return Scent.NOTHING;
        }
        if (data.hillaryScent(player)) {
            return Scent.ALREADY;
        }
        data.setHillaryScent(player, true);
        return Scent.SEEKING;
    }

    static List<LabyrinthData.Door> dealtDoors(LabyrinthData data, LabyrinthPlace place) {
        List<LabyrinthData.Door> doors = new ArrayList<>();
        for (LabyrinthPlace.DoorSpec spec : place.doors()) {
            LabyrinthData.Door door = data.door(place.doorId(spec));
            if (door != null && LabyrinthData.DEALT.equals(door.destination)) {
                doors.add(door);
            }
        }
        return doors;
    }

    /** The doors dealt from the pool: all but a scene's way on, which always leads into a hall. */
    private static List<LabyrinthData.Door> poolDoors(LabyrinthData data, LabyrinthPlace place) {
        List<LabyrinthData.Door> doors = dealtDoors(data, place);
        doors.removeIf(OnwardDoors::isOnward);
        return doors;
    }

    /** A hall a scene's way on may lead into. */
    private static boolean hallOnward(LabyrinthData data, @Nullable LabyrinthPlace held, LabyrinthPlace here) {
        return held != null && held != here && (LabyrinthPacing.ordinary(held) || LabyrinthPacing.quiet(held))
                && LabyrinthBuilder.isPlaceReady(data, held);
    }

    /** A scene's way on keeps the hall it was dealt by this route, or is dealt an ordinary one. */
    private static void dealOnward(LabyrinthData data, UUID player, LabyrinthPlace place, long salt,
                                   @Nullable Map<String, LabyrinthData.Deal> remembered) {
        LabyrinthData.Door door = data.door(OnwardDoors.id(place));
        if (door == null || !LabyrinthData.DEALT.equals(door.destination)) return;
        LabyrinthData.Deal deal = remembered == null ? null : remembered.get(door.id);
        LabyrinthPlace held = deal == null ? null : LabyrinthPlace.byId(deal.place());
        if (hallOnward(data, held, place)) {
            data.deal(player, door, held.id(), false);
            long key = data.nodeKey(player, place);
            Map<String, LabyrinthData.Deal> now = new LinkedHashMap<>();
            Map<String, LabyrinthData.Deal> node = data.node(player, key);
            if (node != null) now.putAll(node);
            now.put(door.id, data.deal(player, door));
            data.rememberNode(player, key, now);
            return;
        }
        openWayOn(data, player, door, place, RandomSource.create(data.nodeKey(player, place) ^ salt ^ door.id.hashCode()));
    }

    /** Before a scene's way on is used: if what lies behind it is not a hall it can lead into, it leads into one now. */
    public static void dealOnward(LabyrinthData data, UUID player, LabyrinthData.Door door) {
        LabyrinthPlace here = OnwardDoors.placeOf(door);
        if (here == null) return;
        LabyrinthData.Deal deal = data.deal(player, door);
        if (deal != null && hallOnward(data, LabyrinthPlace.byId(deal.place()), here)) return;
        openWayOn(data, player, door, here, RandomSource.create(data.nodeKey(player, here) ^ door.id.hashCode()));
    }

    /**
     * Arriving through a door: a place reached by the same route as before
     * keeps what lies behind its doors, so the labyrinth can be mapped and
     * returned to. Somewhere new is dealt from its route, so explorers who
     * take the same doors from the same hallway find the same halls. Only a
     * door whose story has closed to this player, or a hunt for a story or a
     * lost pet, deals afresh.
     */
    public static void arriveAt(LabyrinthData data, UUID player, LabyrinthPlace place, long salt) {
        arriveAt(data, player, place, salt, true);
    }

    /** As above. A spectator ({@code participant} false) keeps a personal map but never writes the shared hall cache. */
    public static void arriveAt(LabyrinthData data, UUID player, LabyrinthPlace place, long salt, boolean participant) {
        List<LabyrinthData.Door> doors = poolDoors(data, place);
        long key = data.nodeKey(player, place);
        Map<String, LabyrinthData.Deal> remembered = data.node(player, key);
        if (doors.isEmpty()) {
            dealOnward(data, player, place, salt, remembered);
            return;
        }
        boolean fresh = remembered == null;
        boolean searching = data.hillaryScent(player) || rescueNeeded(data, player);
        RandomSource random = RandomSource.create(key ^ salt);
        // Existing shared discoveries and personal maps remain exact. Searches take priority.
        boolean breathe=fresh&&participant&&!searching&&(LabyrinthPacing.ordinary(place)||LabyrinthPacing.quiet(place))
                &&ExpeditionRhythm.pending(data,player)&&data.stateEntry("shared_halls_0448",Long.toUnsignedString(key^salt)).isEmpty();
        if (remembered == null || data.hillaryScent(player) || rescueNeeded(data, player)) {
            if(!breathe||!ExpeditionRhythm.deal(data,player,doors,place,random)){breathe=false;dealPlace(data, player, place, random);}
        } else {
            List<LabyrinthData.Door> closed = new ArrayList<>();
            for (LabyrinthData.Door door : doors) {
                LabyrinthData.Deal deal = remembered.get(door.id);
                if (deal == null || !stillDealable(data, player, deal.place())) {
                    LabyrinthPlace known = known(data, player, key, door, place);
                    if (known == null) closed.add(door); else data.deal(player, door, known.id(), false);
                }
                else data.deal(player, door, deal.place(), deal.leak(), false);
            }
            if (!closed.isEmpty()) deal(data, player, closed, place, random);
        }
        Map<String, LabyrinthData.Deal> now = new LinkedHashMap<>();
        for (LabyrinthData.Door door : doors) {
            LabyrinthData.Deal deal = data.deal(player, door);
            if (deal != null) now.put(door.id, deal);
        }
        if (fresh && !searching && participant) {
            var shared = data.stateEntry("shared_halls_0448", Long.toUnsignedString(key ^ salt));
            for (var door : doors) {
                var own = now.get(door.id);
                var current = own == null ? null : LabyrinthPlace.byId(own.place());
                if (current == null || !(LabyrinthPacing.ordinary(current)||LabyrinthPacing.quiet(current))) continue;
                var held = LabyrinthPlace.byId(shared.getString(door.id));
                if (held != null && held != place && (LabyrinthPacing.ordinary(held)||LabyrinthPacing.quiet(held))
                        && grayAvailable(data, player).contains(held) && grayWeight(held, data.returnDepth(player)) > 0) {
                    data.deal(player, door, held.id(), own.leak(), own.bark());
                    now.put(door.id, data.deal(player, door));
                } else if (held == null) shared.putString(door.id, current.id());
            }
            data.setBoundedStateEntry("shared_halls_0448", Long.toUnsignedString(key ^ salt), shared, 2048);
        }
        // 0.4.231: a door whose hall a wedge holds still leads there, however the reader has come back to it.
        for (LabyrinthData.Door door : doors) {
            String pinned = Wedges.pin(data, player, door.id);
            if (pinned != null && LabyrinthPlace.byId(pinned) != null) { data.deal(player, door, pinned, false, false); now.put(door.id, data.deal(player, door)); }
        }
        remember(data, player, key, now);
        if(breathe)ExpeditionRhythm.consumed(data,player);
        dealOnward(data, player, place, salt, remembered);
        // A remembered map never strands anyone: if nothing here leads on, an ordinary door does.
        if (!hasWayOn(data, player, place, null)) {
            for (LabyrinthData.Door door : doors) {
                LabyrinthData.Deal deal = data.deal(player, door);
                LabyrinthPlace dealt = deal == null ? null : LabyrinthPlace.byId(deal.place());
                if (deal != null && FinaleArchitecture.ID.equals(deal.place())) continue;
                if (dealt != null && dealt.isVignette()) continue; // a story behind the only door is kept; its door leads on afterwards
                if (VignetteGate.dormant(data, player, door)) continue;
                openWayOn(data, player, door, place, random);
                break;
            }
        }
    }

    // ------------------------------------------------------------------
    // The way on: exploring deeper is never left to chance.

    /** Whether a place has doors of its own that lead further in. Loops only lead on slowly, so they do not count. */
    public static boolean onward(LabyrinthPlace place) {
        if (LabyrinthPacing.loop(place)) return false;
        for (LabyrinthPlace.DoorSpec spec : place.doors()) if (LabyrinthData.DEALT.equals(spec.destination())) return true;
        return false;
    }

    /** Whether a place leads on by its own authored doors, without a fitted way on. */
    private static boolean onwardWithout(LabyrinthPlace place) {
        for (LabyrinthPlace.DoorSpec spec : place.doors())
            if (LabyrinthData.DEALT.equals(spec.destination()) && !OnwardDoors.isOnward(spec)) return true;
        return false;
    }

    /** Whether this door, for this player, leads somewhere they can go on from. The great staircase is the deepest way on. */
    public static boolean wayOn(LabyrinthData data, UUID player, LabyrinthData.Door door) {
        LabyrinthData.Deal deal = data.deal(player, door);
        if (deal == null || VignetteGate.dormant(data, player, door)) return false;
        if (FinaleArchitecture.ID.equals(deal.place())) return finaleOffered(data, player);
        LabyrinthPlace place = LabyrinthPlace.byId(deal.place());
        return place != null && onward(place) && LabyrinthBuilder.isPlaceReady(data, place)
                && (OnwardDoors.doorSpec(place) == null || data.door(OnwardDoors.id(place)) != null || onwardWithout(place));
    }

    /** Whether any of a place's dealt doors (but {@code except}) leads on for this player. */
    public static boolean hasWayOn(LabyrinthData data, UUID player, LabyrinthPlace place, @Nullable LabyrinthData.Door except) {
        for (LabyrinthData.Door door : dealtDoors(data, place)) if (door != except && wayOn(data, player, door)) return true;
        return false;
    }

    /** Turns one door of the place the player is in into an ordinary way on, and remembers it there. */
    public static void openWayOn(LabyrinthData data, UUID player, LabyrinthData.Door door, LabyrinthPlace here, RandomSource random) {
        openWayOn(data, player, door, here, random, data.nodeKey(player, here));
    }

    /** As above, remembered under {@code key}: the hall's place on the reader's road when they are not standing in it (0.4.599). */
    public static void openWayOn(LabyrinthData data, UUID player, LabyrinthData.Door door, LabyrinthPlace here, RandomSource random, long key) {
        LabyrinthPlace known = known(data, player, key, door, here);
        LabyrinthPlace next = known == null ? newWayOn(data, player, here, random) : known;
        data.deal(player, door, next.id(), false);
        Map<String, LabyrinthData.Deal> now = new LinkedHashMap<>();
        for (LabyrinthData.Door each : dealtDoors(data, here)) {
            LabyrinthData.Deal deal = data.deal(player, each);
            if (deal != null) now.put(each.id, deal);
        }
        remember(data, player, key, now);
    }

    /** An ordinary hall that leads on, for a door of {@code here}. */
    private static LabyrinthPlace newWayOn(LabyrinthData data, UUID player, LabyrinthPlace here, RandomSource random) {
        List<LabyrinthPlace> gray = new ArrayList<>(grayAvailable(data, player));
        gray.remove(here);
        gray.removeIf(p -> !onward(p) || LabyrinthPacing.anomaly(p) || LabyrinthPacing.physicalTrial(p));
        YardStretch.fit(gray, data, player, here);
        // 0.4.400: a way on that is standing already, where there is one. A hall still to be built held the door shut, so a reader
        // turned from a taken scene, or from one gone, was left at a door that stuck instead of one that opened.
        List<LabyrinthPlace> standing = new ArrayList<>(gray);
        standing.removeIf(p -> !LabyrinthBuilder.isPlaceReady(data, p));
        if (!standing.isEmpty()) gray = standing;
        unrepeated(gray, data, player);
        return gray.isEmpty() ? LabyrinthPlace.JUNCTION : weightedGray(gray, data, player, random);
    }

    // ------------------------------------------------------------------
    // 0.4.826: the way round. A hall with a single way on whose door holds a story the reader cannot go into now (one they have only
    // just stepped back out of, or one somebody else is in) leads them on by an ordinary hall. That hall used to take the story's
    // place, in their record of the road as well, though they had been told that it would be there when they came back. The record
    // keeps both now: the story under the door, and the hall that leads round it under the door's name and this mark. The way round
    // is the same hall each time, and what the door leads to once the story is finished.
    private static final String ROUND = "#round";

    /** The hall this reader knows to lead round what is behind a door, if it can still be gone into. */
    @Nullable
    private static LabyrinthPlace known(LabyrinthData data, UUID player, long key, LabyrinthData.Door door, LabyrinthPlace here) {
        Map<String, LabyrinthData.Deal> node = data.node(player, key);
        LabyrinthData.Deal round = node == null ? null : node.get(door.id + ROUND);
        LabyrinthPlace known = round == null ? null : LabyrinthPlace.byId(round.place());
        return known != null && known != here && onward(known) && LabyrinthBuilder.isPlaceReady(data, known) ? known : null;
    }

    /** Writes what a reader remembers of a hall. The way round a door goes with it for as long as the door leads to what it led to. */
    private static void remember(LabyrinthData data, UUID player, long key, Map<String, LabyrinthData.Deal> now) {
        Map<String, LabyrinthData.Deal> before = data.node(player, key);
        if (before != null) for (String door : List.copyOf(now.keySet())) {
            LabyrinthData.Deal round = before.get(door + ROUND), held = before.get(door);
            if (round != null && held != null && held.place().equals(now.get(door).place())) now.put(door + ROUND, round);
        }
        data.rememberNode(player, key, now);
    }

    /** Leads a reader on by an ordinary hall round what is behind a door, which stays there for them if it is still theirs to be dealt. */
    static void openWayRound(LabyrinthData data, UUID player, LabyrinthData.Door door, LabyrinthPlace here, RandomSource random) {
        LabyrinthData.Deal held = data.deal(player, door);
        long key = data.nodeKey(player, here);
        openWayOn(data, player, door, here, random, key);
        if (held == null || !stillThere(data, player, held)) return;
        Map<String, LabyrinthData.Deal> now = new LinkedHashMap<>(data.node(player, key));
        now.put(door.id + ROUND, data.deal(player, door));
        now.put(door.id, held);
        data.rememberNode(player, key, now);
    }

    /** A reader has come back into a hall by one of its doors: if they had been led round a story by it, the story is there again. */
    static void backFrom(LabyrinthData data, UUID player, LabyrinthData.Door door, LabyrinthPlace here) {
        Map<String, LabyrinthData.Deal> node = data.node(player, data.nodeKey(player, here));
        LabyrinthData.Deal round = node == null ? null : node.get(door.id + ROUND), held = node == null ? null : node.get(door.id), now = data.deal(player, door);
        if (round != null && held != null && now != null && now.place().equals(round.place()) && stillThere(data, player, held))
            data.deal(player, door, held.place(), held.leak(), false);
    }

    /** Whether a story dealt to a reader's door is still theirs to be let into. */
    static boolean stillThere(LabyrinthData data, UUID player, LabyrinthData.Deal held) {
        LabyrinthPlace place = LabyrinthPlace.byId(held.place());
        return place != null && place.isVignette() && stillDealable(data, player, held.place());
    }

    /**
     * The great staircase waits in the deep labyrinth, never in its early halls. 0.4.703 (owner: "Ensure player encounters Holloway
     * prior to encountering staircase"): nor before the reader has been to Holloway's camp. A staircase already found is found again.
     */
    public static boolean finaleOffered(LabyrinthData data, UUID player) {
        return data.returnDepth(player) >= LabyrinthPacing.STAIRCASE_DEPTH && FinaleController.canOffer(data, player)
                && (metHolloway(data, player) || data.state(FinaleProgress.STATE).getCompound(player.toString()).getBoolean("Discovered"));
    }

    /** 0.4.703: how many crossings short of the staircase's depth Holloway's camp comes behind the next door for a reader who has not met him. */
    public static final int HOLLOWAY_LEAD = 4;

    /** 0.4.703: whether a reader has been to Holloway's camp, or has no camp left to be dealt (gone from it, or its story told). */
    public static boolean metHolloway(LabyrinthData data, UUID player) {
        return HollowayVignette.personal(data, player).getInt("Visits") > 0 || !HollowayVignette.canDeal(data, player);
    }

    /**
     * 0.4.703: a reader nearly as deep as the staircase who has not met Holloway is owed his camp: one door of the next hall leads to
     * it, before anything else the House would deal there but a scent, a lost pet or a quiet room owed.
     */
    public static boolean hollowayOwed(LabyrinthData data, UUID player) {
        return data.returnDepth(player) >= LabyrinthPacing.STAIRCASE_DEPTH - HOLLOWAY_LEAD && !metHolloway(data, player)
                && LabyrinthBuilder.isPlaceReady(data, LabyrinthPlace.HOLLOWAY_CAMP);
    }

    /** Whether a remembered destination can still be found behind its door by this player. */
    private static boolean stillDealable(LabyrinthData data, UUID player, String id) {
        if (FinaleArchitecture.ID.equals(id)) return finaleOffered(data, player);
        LabyrinthPlace place = LabyrinthPlace.byId(id);
        if (place == null || !LabyrinthBuilder.isPlaceReady(data, place)) return false;
        if (place == LabyrinthPlace.SPEAK_UP) return SpeakUp.owed(data, player);
        if (SpeakUp.needsVoice(place) && SpeakUp.held(data, player)) return false;
        return !place.isVignette() || vignettesAvailable(data, player).contains(place);
    }

    public static void dealPlace(LabyrinthData data, UUID player, LabyrinthPlace place, RandomSource random) {
        List<LabyrinthData.Door> doors = dealtDoors(data, place);
        if (place == LabyrinthPlace.DUPLICATE_PASSAGE) {
            dealDuplicatePassage(data, player, doors, random);
            return;
        }
        deal(data, player, doors, place, random);
    }

    private static void dealDuplicatePassage(
            LabyrinthData data,
            UUID player,
            List<LabyrinthData.Door> doors,
            RandomSource random
    ) {
        if (doors.isEmpty()) {
            return;
        }

        LabyrinthData.Door real = doors.get(random.nextInt(doors.size()));
        List<LabyrinthPlace> vignettes = YardStretch.stories(vignettesAvailable(data,player), LabyrinthPlace.DUPLICATE_PASSAGE);
        boolean scent = data.hillaryScent(player) && !vignettes.isEmpty();
        boolean vignette = !vignettes.isEmpty()
                && (scent || random.nextInt(100) < vignetteChance(data, player));

        String realDestination;
        boolean leak;
        boolean bark = false;
        if (vignette) {
            if (scent) {
                List<LabyrinthPlace> unfound = new ArrayList<>();
                for (LabyrinthPlace candidate : vignettes) {
                    if (candidate.isFinishable() && !Aftermath.returning(data, player, candidate)) {
                        unfound.add(candidate);
                    }
                }
                if (!unfound.isEmpty()) {
                    vignettes = unfound;
                }
                data.setHillaryScent(player, false);
                bark = true;
            }
            realDestination = pickVignette(data, player, vignettes, random).id();
            leak = true;
        } else {
            List<LabyrinthPlace> gray = new ArrayList<>(grayAvailable(data, player));
            gray.remove(LabyrinthPlace.DUPLICATE_PASSAGE);
            YardStretch.fit(gray, data, player, LabyrinthPlace.DUPLICATE_PASSAGE);
            realDestination = pickGray(gray, data, player, random).id();
            leak = lyingLeak(data, player, random);
        }

        for (LabyrinthData.Door door : doors) {
            if (door == real) {
                data.deal(player, door, realDestination, leak, bark);
            } else {
                data.deal(player, door, LabyrinthPlace.DUPLICATE_PASSAGE.id(), false, false);
            }
        }
        recordDryDeal(data, player, vignette);
    }

    /** A reader's weight for a gray place: the puzzle rooms go by the reader's own pacing, everything else by depth. */
    public static int grayWeight(LabyrinthData data, UUID player, LabyrinthPlace place, int depth) {
        if (place == LabyrinthPlace.FAMILIAR_KITCHEN) return FamiliarRoom.weight(data, player, depth);
        if (QuietRooms.is(place)) return QuietRooms.weight(data, player, place);
        if (TruantPlaces.is(place)) return TruantPlaces.weight(data, player, depth);
        if (YardCrossings.is(place)) return YardCrossings.weight(data, player, place, depth);
        if (place == LabyrinthPlace.SPHINX_FIELD) return SphinxField.weight(data, player, depth);
        return PuzzleRooms.is(place) ? PuzzleRooms.weight(data, player, place, depth) : grayWeight(place, depth);
    }

    public static int grayWeight(LabyrinthPlace place, int depth) {
        if(HallwayVariants.is(place))return HallwayVariants.weight(place,depth);
        if(HazardVariety.sibling(place))return grayWeight(HazardVariety.original(place),depth);
        return switch (place) {
            case FOLDED_MAZE -> 5 + Math.min(6, Math.max(0, depth - LabyrinthPacing.STRANGE_DEPTH));
            case DEEP_MAZE -> 10 + Math.min(8, Math.max(0, depth - LabyrinthPacing.DEEP_DEPTH));
            case ABYSS_MAZE -> 18 + Math.min(12, Math.max(0, depth - LabyrinthPacing.ABYSS_DEPTH));
            // 0.4.193 (owner: "Try to reduce the frequency of these bleeding rooms. Design more hallways that are just
            // hallways."): the three halls with rooms bled into them come about a third as often as before.
            case STRAIGHT_HALL, BENT_HALL -> depth >= LabyrinthPacing.STONE_DEPTH ? 0 : 9;
            case CROSS_HALL -> depth >= LabyrinthPacing.STONE_DEPTH ? 0 : 4;
            case ALCOVE_HALL, OFFSET_HALL -> depth >= LabyrinthPacing.STONE_DEPTH ? 0 : 22;
            case SERVICE_LANDING -> depth >= LabyrinthPacing.STONE_DEPTH ? 0 : 12;
            // 0.4.197 (owner: "Design more hallways that are just hallways."): the plain halls, together half again the weight
            // of the 0.4.48 halls, so a bled-in room is about one approach hall in six.
            case JOGGED_HALL -> depth >= LabyrinthPacing.STONE_DEPTH ? 0 : 14;
            case FORKED_HALL, PILLAR_HALL, ZIGZAG_HALL -> depth >= LabyrinthPacing.STONE_DEPTH ? 0 : 12;
            // 0.4.199 (owner: "one with a massive ceiling and one with a crumbled floor players have to 'parkour' across"): the
            // vaulted hall a little rarer than the others, so it stays a surprise; the crumbled hall never in the first three
            // crossings, so nobody's first steps in the House are a jump.
            case BORROWED_LIGHT, SERVICE_LIFT, TURNING_LANDING, LAMP_ROOMS, TWIN_LIFT, TURNING_STAIR, DRAFT_ROOM, VENT_ROOMS, PROPPED_DOOR, SPRUNG_ROOMS, AIRING_ROOMS, FOLDING_ROOM, FOLDED_ROOMS, WINDOW_CLEANER, NIGHT_OPERATOR, FUSE_ROOM, FUSE_ROOMS, HEADER_TANK, HEADER_TANKS, TENSION_ROOM, TENSION_ROOMS, RESONANT_PIPE, RESONANT_PIPES, SETTLING_FLOOR, CLOCKWORK_ATTIC, CLOCKWORK_ATTICS, COLD_PANTRY, FEET_UP_LATER -> 0;
            // 0.4.306: the Sphinx's vestibule, rare. She is frightening, so never in the domestic opening (before the story depth); a domestic crossing, so not past the deep halls.
            case SPHINX_VESTIBULE -> depth < LabyrinthPacing.STORY_DEPTH || depth >= LabyrinthPacing.DEEP_DEPTH ? 0 : 2;
            // 0.4.335: the stair, as rare, in the stone halls between the domestic crossing and the dark halls.
            case SPHINX_STAIR -> depth < LabyrinthPacing.DEEP_DEPTH || depth >= DarkHalls.DARK_DEPTH ? 0 : 2;
            // 0.4.338: the shelf, as rare, from the dark halls on, down to the staircase.
            case SPHINX_SHELF -> depth < DarkHalls.DARK_DEPTH ? 0 : 2;
            // 0.4.339: the field, per reader (SphinxField.weight); without a reader, never.
            case SPHINX_FIELD -> 0;
            // 0.4.309: the yard, an outdoor breather during an expedition: after the domestic opening, from the story depth.
            // 0.4.401: the turn-around is the yard's back door, the one way out into it from the halls (YardStretch), so it carries the
            // yard's whole share again, as it did before the ditch and the clothesline split it.
            case YARD_TURNAROUND -> depth < LabyrinthPacing.STORY_DEPTH ? 0 : YardStretch.BACK_DOOR;
            case YARD_DITCH, YARD_CLOTHESLINE -> depth < LabyrinthPacing.STORY_DEPTH ? 0 : 2;
            case YARD_SURVEY, YARD_SURVEY_DEEP, YARD_STOCK, YARD_REUNION, YARD_LONG_DRIVE, YARD_PORCH_TURN, YARD_JOISTS -> 0;
            case YARD_FLOOD -> depth < LabyrinthPacing.STORY_DEPTH ? 0 : 3;
            case YARD_WINDBREAK -> depth < LabyrinthPacing.DEEP_DEPTH ? 0 : 3;
            case YARD_DITCH_FLOOD -> depth < LabyrinthPacing.STRANGE_DEPTH ? 0 : 3;
            case YARD_STORM_FIELD -> depth < LabyrinthPacing.DEEP_DEPTH ? 0 : 2;
            // 0.4.231: the shut-up rooms under dust, a plaster hall, from the third crossing until the halls turn to stone; a little more often than a plain hall.
            case DUST_HALL -> depth < 3 || depth >= LabyrinthPacing.STONE_DEPTH ? 0 : 12;
            // 0.4.232: without a reader (the shared hall cache), the kitchen at its ordinary weight.
            case FAMILIAR_KITCHEN -> depth < 3 ? 0 : FamiliarRoom.WEIGHT;
            case VAULTED_HALL -> depth >= LabyrinthPacing.STONE_DEPTH ? 0 : 8;
            case LAUNDRY_HALL, BEDROOM_HALL, ATRIUM_HALL, CISTERN_HALL, STACKS_HALL -> OrdinaryHalls.weight(place, depth);
            case CRUMBLED_HALL -> depth < 3 || depth >= LabyrinthPacing.STONE_DEPTH ? 0 : 8;
            case STONE_GALLERY -> depth < LabyrinthPacing.STONE_DEPTH || depth >= DarkHalls.ONLY_DEPTH ? 0 : 26;
            case STONE_CROSSING -> depth < LabyrinthPacing.STONE_DEPTH || depth >= DarkHalls.ONLY_DEPTH ? 0 : 14;
            case STONE_DESCENT -> depth < LabyrinthPacing.STONE_DEPTH || depth >= DarkHalls.ONLY_DEPTH ? 0 : 16;
            case STONE_ARCADE, STONE_BEND -> depth < LabyrinthPacing.STONE_DEPTH || depth >= DarkHalls.ONLY_DEPTH ? 0 : 22;
            case STONE_LANDING -> depth < LabyrinthPacing.STONE_DEPTH || depth >= DarkHalls.ONLY_DEPTH ? 0 : 12;
            // 0.4.234: the grit gallery, as often as the shut-up rooms were above it, until only the dark halls remain.
            case STONE_DUST -> depth < LabyrinthPacing.STONE_DEPTH || depth >= DarkHalls.ONLY_DEPTH ? 0 : 12;
            // 0.4.208: the dark halls, from sixteen, the only ordinary halls from twenty-one.
            case DARK_LONG, DARK_FORK, DARK_MAZE, DARK_SPIRAL, DARK_EDGE -> DarkHalls.weight(place, depth);
            case LONG_HALLWAY, HOTEL_HALLWAY, SPIRAL_STAIR, DUPLICATE_PASSAGE -> 1;
            case JUNCTION -> depth >= LabyrinthPacing.STONE_DEPTH ? 0 : 8;
            case GRAY_CORRIDOR -> depth < 4 || depth >= LabyrinthPacing.STONE_DEPTH ? 0 : 2;
            case QUIET_ROOM, QUIET_READING, QUIET_BOOTROOM, QUIET_SUNROOM, QUIET_SPARE -> 1;
            case TRUANT_DOOR, TRUANT_LEDGE, TRUANT_LAMP -> depth < TruantPlaces.FROM_DEPTH ? 0 : TruantPlaces.WEIGHT;
            case TRUANT_CHALK, TRUANT_KNOCK, TRUANT_LIFT -> depth < LabyrinthPacing.STONE_DEPTH ? 0 : TruantPlaces.WEIGHT;
            case TRUANT_SENTENCE -> depth < LabyrinthPacing.DEEP_DEPTH ? 0 : TruantPlaces.WEIGHT;
            case EXPLORER_CAMP -> depth < 3 ? 0 : 2;
            default -> depth < 4 ? 0 : place.grayWeight();
        };
    }

    private static boolean lyingLeak(LabyrinthData data, UUID player, RandomSource random) {
        return !LabyrinthPacing.domestic(data.returnDepth(player)) && random.nextInt(100) < LYING_LEAK_CHANCE;
    }

    private static void recordDryDeal(LabyrinthData data, UUID player, boolean story) {
        // Exploring the quiet approach cannot bank an immediate guaranteed story.
        if (story) data.setDryDeals(player, 0);
        else if ((!LabyrinthPacing.domestic(data.returnDepth(player))&&LabyrinthPacing.storyDue(data,player)) || rescueNeeded(data, player))
            data.setDryDeals(player, (int) Math.min(100L, (long) data.dryDeals(player) + 1));
    }

    /**
     * 0.4.800, the owner's playtest notes ("There are far too many hallways looping back onto themselves"): none of the last
     * {@link #COME_ROUND} places a reader was in is dealt to a way on while at least two others with a weight can be; with fewer, only the
     * one just left is kept back, as before. Removes from {@code gray} in place.
     */
    public static final int COME_ROUND = 4;
    public static void unrepeated(List<LabyrinthPlace> gray, LabyrinthData data, UUID player) {
        int depth = data.returnDepth(player);
        long fresh = gray.stream().filter(p -> { int age = data.recentVisit(player, p); return (age < 0 || age >= COME_ROUND) && dealable(data, player, p, depth); }).count();
        if (fresh >= 2) gray.removeIf(p -> { int age = data.recentVisit(player, p); return age >= 0 && age < COME_ROUND; });
        else if (gray.stream().filter(p -> data.recentVisit(player, p) != 1).count() >= 2) gray.removeIf(p -> data.recentVisit(player, p) == 1);
    }
    /** 0.4.800: the halls not yet given to another door of this hall, where one of them can be dealt; else all of them. */
    private static List<LabyrinthPlace> apart(List<LabyrinthPlace> gray, Set<LabyrinthPlace> given, LabyrinthData data, UUID player) {
        if (given.isEmpty()) return gray;
        int depth = data.returnDepth(player);
        List<LabyrinthPlace> rest = gray.stream().filter(p -> !given.contains(p)).toList();
        return rest.stream().anyMatch(p -> dealable(data, player, p, depth)) ? rest : gray;
    }
    /** Whether {@link #pickGray} could deal a place: an ordinary way on with a weight, not an anomaly or a trial. */
    private static boolean dealable(LabyrinthData data, UUID player, LabyrinthPlace place, int depth) {
        return !LabyrinthPacing.anomaly(place) && !LabyrinthPacing.physicalTrial(place) && grayWeight(data, player, place, depth) > 0;
    }

    private static LabyrinthPlace pickGray(List<LabyrinthPlace> gray, LabyrinthData data, UUID player, RandomSource random) {
        gray = gray.stream().filter(place -> !LabyrinthPacing.anomaly(place)&&!LabyrinthPacing.physicalTrial(place)).toList();
        return weightedGray(gray, data, player, random);
    }

    private static LabyrinthPlace weightedGray(List<LabyrinthPlace> gray, LabyrinthData data, UUID player, RandomSource random) {
        int depth = data.returnDepth(player);
        int totalWeight = 0;
        for (LabyrinthPlace place : gray) {
            totalWeight += rememberedWeight(data, player, place, grayWeight(data, player, place, depth));
        }
        if (gray.isEmpty() || totalWeight <= 0) {
            return LabyrinthPlace.JUNCTION;
        }
        int roll = random.nextInt(totalWeight);
        for (LabyrinthPlace place : gray) {
            roll -= rememberedWeight(data, player, place, grayWeight(data, player, place, depth));
            if (roll < 0) {
                return place;
            }
        }
        return gray.get(gray.size() - 1);
    }

    public static void deal(LabyrinthData data, UUID player, List<LabyrinthData.Door> doors,
                            @Nullable LabyrinthPlace here, RandomSource random) {
        if (doors.isEmpty()) {
            return;
        }
        List<LabyrinthPlace> everyStory = vignettesAvailable(data,player);
        // 0.4.401 (owner: "it's also feeding me yard maps when i'm not in the yard"): the yard's stories open only off the yard, and off
        // the yard first (YardStretch). A reader whose next story waits out there, and nothing else, is dealt the back door instead.
        List<LabyrinthPlace> vignettes = YardStretch.stories(everyStory, here);
        boolean outside = YardStretch.waitsOutside(data, everyStory, vignettes, here);
        LabyrinthData.Door lucky = null;
        // 0.4.559: a scent taken from a thing, or from a reader in a story, names its story (Scents). Out in the yard, the back door onto
        // the yard carries it on; a story no longer open to the reader leaves no scent at all.
        // A scent for a story inside, taken out in the yard, waits until the reader is back in (held).
        LabyrinthPlace named = data.hillaryScent(player) ? Scents.place(data, player) : null;
        boolean held = false;
        if (named != null && !vignettes.contains(named)) {
            if (!everyStory.contains(named)) { Scents.forget(data, player); data.setHillaryScent(player, false); named = null; }
            else if (YardStretch.waitsOutside(data, List.of(named), List.of(), here)) { vignettes = List.of(); outside = true; }
            else held = true;
        }
        boolean scent = data.hillaryScent(player) && !held && !vignettes.isEmpty();
        boolean scentOutside = data.hillaryScent(player) && !held && outside;
        if (scent) {
            List<LabyrinthPlace> unfound = new ArrayList<>();
            for (LabyrinthPlace place : vignettes) {
                if (place.isFinishable() && !Aftermath.returning(data, player, place)) {
                    unfound.add(place);
                }
            }
            if (named != null) vignettes = List.of(named);
            else if (!unfound.isEmpty()) {
                vignettes = unfound;
            }
            data.setHillaryScent(player, false);
            Scents.dealt(data, player);
        }
        // 0.4.160: until a reader has entered every quiet room, the next of them takes the place of the stories the House
        // would deal. 0.4.163 (owner: "house navigation needs to be desperately balanced"): every door of the hall after one
        // quiet room leads into the next, so a hall always separates them and none is missed by taking the wrong door.
        // A deliberate scent or a lost pet still finds its story.
        boolean owing = !scent && !rescueNeeded(data, player) && HouseReadSites.owing(data, player);
        List<LabyrinthData.Door> quietDoors = owing ? doors : List.of();
        // 0.4.327 (owner: "the player can encounter unvoiced vignettes after the quiet rooms. But speak up is encountered/unlocks voiced
        // vignettes"): once the quiet rooms are done, Speak Up (SpeakUp) is one of the stories a story door can open on, at the stories'
        // own pace. It comes on one story door in three, and on the next one for certain once two other stories have been dealt.
        boolean voiceOwed = !owing && !scent && !scentOutside && !rescueNeeded(data, player) && LabyrinthBuilder.isPlaceReady(data, LabyrinthPlace.SPEAK_UP)
                && SpeakUp.owed(data, player);
        boolean voiceHere = false;
        // 0.4.703: the staircase is near and Holloway not yet met: his camp is behind one of these doors (hollowayOwed).
        boolean holloway = !owing && !scent && !scentOutside && !rescueNeeded(data, player) && vignettes.contains(LabyrinthPlace.HOLLOWAY_CAMP)
                && hollowayOwed(data, player);
        if (holloway) {
            lucky = doors.get(random.nextInt(doors.size()));
        } else if (!owing && (!vignettes.isEmpty() || voiceOwed || outside)
                && (scent || scentOutside || random.nextInt(100) < (vignettes.isEmpty() ? storyChance(data, player) : vignetteChance(data, player)))) {
            lucky = doors.get(random.nextInt(doors.size()));
            voiceHere = voiceOwed && (vignettes.isEmpty() || SpeakUp.due(data, player) || random.nextInt(3) == 0);
        }

        List<LabyrinthPlace> gray = new ArrayList<>(grayAvailable(data, player));
        // 0.4.401: the yard is entered by its back door and leads on into itself for a stretch, then back inside (YardStretch).
        boolean yardOn = YardStretch.fit(gray, data, player, here);
        // Ordinary stretches do not repeatedly lead straight back into themselves,
        // nor ping-pong back into the hall the explorer has just come from.
        if (here != null) gray.remove(here);
        if (SpeakUp.held(data, player)) gray.removeIf(SpeakUp::needsVoice);
        unrepeated(gray, data, player);
        List<LabyrinthPlace> odd = gray.stream().filter(p->!HazardVariety.sibling(p)).filter(LabyrinthPacing::anomaly)
                .filter(p -> !LabyrinthPacing.loop(p) || LabyrinthPacing.loopDue(data, player)).toList();
        List<LabyrinthData.Door> choices = new ArrayList<>(doors);
        choices.remove(lucky);
        choices.removeAll(quietDoors);
        LabyrinthData.Door oddDoor = null;
        if (lucky == null && !odd.isEmpty() && !choices.isEmpty() && random.nextInt(100) < LabyrinthPacing.anomalyChance(data, player)) {
            oddDoor = choices.remove(random.nextInt(choices.size()));
        }
        LabyrinthData.Door restDoor = null;
        List<LabyrinthPlace> trials=gray.stream().filter(p->!HazardVariety.sibling(p)).filter(LabyrinthPacing::physicalTrial).toList();
        LabyrinthData.Door trialDoor=null;
        if(lucky==null&&oddDoor==null&&!trials.isEmpty()&&!choices.isEmpty()&&random.nextInt(100)<LabyrinthPacing.trialChance(data,player))trialDoor=choices.remove(random.nextInt(choices.size()));
        if (!yardOn && !choices.isEmpty() && LabyrinthPacing.restDue(data, player) && random.nextInt(100) < 35) {
            restDoor = choices.get(random.nextInt(choices.size()));
        }
        // 0.4.392, R2 (LabyrinthPacing.TRIAL_ONLY_DEPTH): deep enough, about one ordinary hall in four leads on only by trials, and
        // by its story door if it has one. Only when a trial is due at all (the trials' own spacing), and never in place of a scent,
        // a lost pet's rescue or a quiet room owed. The random draw is made only that deep, so shallower deals are as they were.
        List<LabyrinthPlace> dueTrials=trials.stream().filter(p->grayWeight(data,player,p,data.returnDepth(player))>0).toList();
        boolean trialOnly=here!=null&&LabyrinthPacing.ordinary(here)&&data.returnDepth(player)>=LabyrinthPacing.TRIAL_ONLY_DEPTH
                &&!owing&&!scent&&!rescueNeeded(data,player)&&!dueTrials.isEmpty()&&LabyrinthPacing.trialChance(data,player)>0
                &&random.nextInt(LabyrinthPacing.TRIAL_ONLY_IN)==0;
        List<LabyrinthPlace> trialsLeft=new ArrayList<>(dueTrials);
        if(trialOnly){oddDoor=null;trialDoor=null;restDoor=null;}
        // 0.4.800: the ordinary halls dealt to this hall's doors so far, so that two doors do not open onto the same hall.
        Set<LabyrinthPlace> given = new HashSet<>();
        for (LabyrinthData.Door door : doors) {
            if (door == lucky && voiceHere) {
                data.deal(player, door, LabyrinthPlace.SPEAK_UP.id(), false);
            } else if (door == lucky && vignettes.isEmpty()) {
                // The story waits out in the yard: this door is the back door onto it. A scent goes on with the reader to find it there.
                data.deal(player, door, LabyrinthPlace.YARD_TURNAROUND.id(), false, scentOutside);
            } else if (door == lucky) {
                // A held scent belongs to a later door. Only an active search may override this pool.
                var target = scent && named != null ? named
                        : holloway ? LabyrinthPlace.HOLLOWAY_CAMP : pickVignette(data, player, vignettes, random);
                data.deal(player, door, target.id(), true, scent);
                if (voiceOwed) SpeakUp.storyDealt(data, player);
            } else if (trialOnly) {
                // A different trial behind each door while there are trials enough.
                LabyrinthPlace trial=weightedGray(trialsLeft,data,player,random);if(trialsLeft.size()>1)trialsLeft.remove(trial);
                data.deal(player,door,HazardVariety.routeVariant(trial,(here==null?0:data.nodeKey(player,here))^door.id.hashCode(),data).id(),lyingLeak(data,player,random));
            } else if (door == oddDoor) {
                data.deal(player, door, HazardVariety.routeVariant(weightedGray(odd,data,player,random),(here==null?0:data.nodeKey(player,here))^door.id.hashCode(),data).id(),
                        lyingLeak(data, player, random));
            } else if (door == restDoor) {
                boolean camp = data.returnDepth(player) >= 3 && random.nextBoolean()
                        && data.recentVisit(player, LabyrinthPlace.EXPLORER_CAMP) < 0;
                data.deal(player, door, (camp ? LabyrinthPlace.EXPLORER_CAMP : QuietRooms.rest(data, player, random)).id(), false);
            } else if (quietDoors.contains(door)) {
                // The quiet room opens onto an ordinary hall, so the door is dealt one.
                List<LabyrinthPlace> plain = gray.stream().filter(LabyrinthPacing::ordinary).toList();
                LabyrinthPlace next = plain.isEmpty() ? LabyrinthPlace.GRAY_CORRIDOR : pickGray(apart(plain, given, data, player), data, player, random);
                given.add(next);
                data.deal(player, door, next.id(), false);
            } else if(door==trialDoor){
                data.deal(player,door,HazardVariety.routeVariant(weightedGray(trials,data,player,random),(here==null?0:data.nodeKey(player,here))^door.id.hashCode(),data).id(),lyingLeak(data,player,random));
            } else {
                LabyrinthPlace next = pickGray(apart(gray, given, data, player), data, player, random);
                given.add(next);
                data.deal(player, door, next.id(), lyingLeak(data, player, random));
            }
        }
        if (finaleOffered(data, player) && random.nextInt(100) < 18) {
            LabyrinthData.Door vignetteDoor = lucky;
            List<LabyrinthData.Door> finaleDoors = doors.stream().filter(d -> d != vignetteDoor && !quietDoors.contains(d)).toList();
            if (!finaleDoors.isEmpty()) data.deal(player, finaleDoors.get(random.nextInt(finaleDoors.size())), FinaleArchitecture.ID, false);
        }
        for (LabyrinthData.Door door : quietDoors) HouseReadSites.owe(data, player, door.id);
        recordDryDeal(data, player, (lucky != null && (voiceHere || !vignettes.isEmpty())) || !quietDoors.isEmpty());
    }
}
