package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseBetweenRoom;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * Where the labyrinth's places stand: stacked in slots above the manor (above
 * the room between rooms' pocket) in the House dimension, over the manor's
 * own chunk columns, so a player in the manor already has every place
 * loaded and a door can shift them there with nothing to wait for. Each slot
 * is filled solid, so a tunnel out of any room only finds more wall, and
 * enough of it above that no weather is heard through the ceiling.
 *
 * Slots fill upwards while they fit under the top of the world, then
 * carry on downwards below the manor, so a manor built high has most (or
 * all) of its places below it. When that column is full, the next slots
 * take the same layers in a column further east (see {@link #column}):
 * those places are not over the manor's chunks, which a door's shift loads
 * before it moves anyone.
 */
public final class LabyrinthPlaces {
    public static final int SLOT_HEIGHT = 24;
    /** How far the copied vestibule reaches behind an entry door, and how wide and tall it is. */
    public static final int VESTIBULE_DEPTH = 16;
    public static final int VESTIBULE_HALF_WIDTH = 7;
    public static final int VESTIBULE_TOP = 7;
    private static final int PAD = 8;
    private static final int FLOOR_IN_SLOT = 5;
    private static final int CLEAR_ABOVE_POCKET = 26;
    /**
     * How far east of the first column each further one stands: wider than
     * any place (and its padding) and clear of the manor's own footprint.
     */
    public static final int COLUMN_SPACING = 96;
    public static final int OUTDOOR_SPACING = 4096;
    /** New interior columns stand north of the saved rooms and the fixed staircase. */
    private static final int APPENDED_INTERIOR_FIRST_SLOT = 45;
    private static final int APPENDED_INTERIOR_NORTH = 1024;
    /**
     * The first column the great staircase's well and its mazes reach, 512 blocks east (FinaleArchitecture.base). 0.4.826: where a column
     * holds only eight slots, four of the older ones come to this column, and stood in the well. An indoor room this far east stands
     * north, whatever its slot; a world saved with them there is put right once (RoomsInTheWell).
     */
    private static final int STAIRCASE_COLUMN = 5;
    // Slot 32 starts a fifth column at low/common manor heights; the slots before it never move.
    // Slots 96–97 require column twelve at common house heights. Earlier columns and layers never move.
    // 0.4.168's kitchen (slot 112) needs a fifteenth column at the lowest supported manor heights.
    // 0.4.199's first puzzle room (slot 120) needs a sixteenth at common ones; earlier slots never move.
    // 0.4.200's Feet Up (slot 127) is the last slot the sixteenth column holds at manor heights 80-100 (eight to a column); a slot 128 would need a seventeenth.
    // 0.4.202's lookout (slot 128) needs a seventeenth column at common manor heights; earlier slots never move.
    // 0.4.203's video shop (slot 129) can need an eighteenth at the lowest manor heights; earlier slots never move.
    // 0.4.217's arcade (slot 144) needs a nineteenth at manor heights 80-100; twenty-two leaves room for what comes after.
    // Slots 179 and 180 need the twenty-third column at common manor heights.
    // 0.4.307: Truant's service halls (slots 183-185) need a twenty-fourth at the lowest manor heights.
    // 0.4.347: the storm field (slot 208) is the first slot past the twenty-sixth column at eight to a column; thirty leaves room again.
    // 0.4.549: the lodging house (slot 240) is the first slot past the thirtieth column at eight to a column; thirty-four leaves room again.
    // 0.4.809: the night street (slot 272) is the first slot past the thirty-fourth column at eight to a column; thirty-eight leaves room again.
    private static final int MAX_COLUMNS = 38;
    private static final int MAX_Y = 318;
    private static final int MIN_Y = -60;

    private LabyrinthPlaces() {
    }

    public static int slotCount() {
        int count = 0;
        for (LabyrinthPlace place : LabyrinthPlace.values()) {
            if (place.slot() >= 0) {
                count++;
            }
        }
        return count;
    }

    /** The bottom of the first slot above the manor. */
    private static int firstAbove(BlockPos origin) {
        return origin.getY() + HouseBetweenRoom.pocketDy(origin) + CLEAR_ABOVE_POCKET;
    }

    /** How many slots fit above the manor, under the top of the world. */
    public static int slotsAbove(BlockPos origin) {
        return Math.max(0, (MAX_Y + 1 - firstAbove(origin)) / SLOT_HEIGHT);
    }

    /** Whether the stack starts above the manor (else everything is below it). */
    public static boolean stackAbove(BlockPos origin) {
        return slotsAbove(origin) > 0;
    }

    /** How many slots fit below the manor, above the bottom of the world. */
    public static int slotsBelow(BlockPos origin) {
        return Math.max(0, (origin.getY() - SLOT_HEIGHT - MIN_Y) / SLOT_HEIGHT);
    }

    /** How many slots one column holds for this manor: all that fit above it and below it. */
    public static int slotsPerColumn(BlockPos origin) {
        return slotsAbove(origin) + slotsBelow(origin);
    }

    /**
     * Which column a slot stands in. The first column is over the manor;
     * once it is full, slots carry on in the same layers of another column,
     * {@link #COLUMN_SPACING} blocks further east, and so on.
     */
    public static int column(BlockPos origin, int slot) {
        int perColumn = slotsPerColumn(origin);
        return perColumn <= 0 ? MAX_COLUMNS : slot / perColumn;
    }

    private static int layer(BlockPos origin, int slot) {
        int perColumn = slotsPerColumn(origin);
        return perColumn <= 0 ? slot : slot % perColumn;
    }

    /**
     * The lowest y of a slot. In each column, slots fill upwards above the
     * manor while they fit, then carry on downwards below it.
     */
    public static int slotBottom(BlockPos origin, int slot) {
        int above = slotsAbove(origin);
        int layer = layer(origin, slot);
        if (layer < above) {
            return firstAbove(origin) + layer * SLOT_HEIGHT;
        }
        return origin.getY() - SLOT_HEIGHT - (layer - above + 1) * SLOT_HEIGHT;
    }

    /** Whether a slot lies within the world, above or below, in a column there is room for. */
    public static boolean fits(BlockPos origin, int slot) {
        return slot >= 0
                && column(origin, slot) < MAX_COLUMNS
                && slotBottom(origin, slot) >= MIN_Y
                && slotBottom(origin, slot) + SLOT_HEIGHT - 1 <= MAX_Y;
    }

    /**
     * A place's base (its entry door's floor level, under the door), or null
     * for the hallway's end or a place with no room left for it in the world.
     */
    @Nullable
    public static BlockPos base(BlockPos origin, LabyrinthPlace place) {
        return baseAtSpacing(origin,place,OUTDOOR_SPACING);
    }
    /** Pre-0.4.29 outdoor addresses are used only to transfer existing scenes and reconnecting residents. */
    public static BlockPos legacyBase(BlockPos origin,LabyrinthPlace place){return baseAtSpacing(origin,place,192);}
    private static BlockPos baseAtSpacing(BlockPos origin,LabyrinthPlace place,int spacing){
        if (!fits(origin, place.slot())) {
            return null;
        }
        return new BlockPos(
                origin.getX() + HouseLayout.CENTER_X + column(origin, place.slot()) * COLUMN_SPACING,
                place == LabyrinthPlace.BORRASCA ? 80 : place == LabyrinthPlace.BIKE_NIGHT ? BikeNightSite.BASE_Y : place == LabyrinthPlace.BLACK_CITY ? CitySite.BASE_Y : place == LabyrinthPlace.THE_LIST ? TheListSite.BASE_Y : place == LabyrinthPlace.WHISTLERS ? LookoutTower.BASE_Y : place == LabyrinthPlace.PITT ? PittCave.BASE_Y : (place == LabyrinthPlace.LAKE_HOUSE || place == LabyrinthPlace.LAKE_HOUSE_EMPTY) ? LakeHouse.BASE_Y : slotBottom(origin, place.slot()) + (place == LabyrinthPlace.DROWNED_TOWN || place == LabyrinthPlace.LAST_CROSSING || place == LabyrinthPlace.BARN_WELL || place == LabyrinthPlace.DARK_SPIRAL || place == LabyrinthPlace.DARK_EDGE || place == LabyrinthPlace.SPHINX_STAIR || place == LabyrinthPlace.SPHINX_SHELF ? 14 : place == LabyrinthPlace.SPHINX_VESTIBULE ? 1 : floorInSlot(place)),
                origin.getZ() + HouseLayout.CENTER_Z - (NovelRooms.outside(place) ? 4096 + place.slot()*spacing
                        : place.slot() >= APPENDED_INTERIOR_FIRST_SLOT || column(origin, place.slot()) >= STAIRCASE_COLUMN ? APPENDED_INTERIOR_NORTH : 0)
        );
    }
    /** Where the layouts before 0.4.826 had an indoor room that came to stand in the great staircase's well; null for every other. */
    @Nullable
    static BoundingBox formerSlot(BlockPos origin, LabyrinthPlace place) {
        if (place.slot() < 0 || place.slot() >= APPENDED_INTERIOR_FIRST_SLOT || NovelRooms.outside(place) || column(origin, place.slot()) < STAIRCASE_COLUMN) return null;
        BoundingBox slot = slotBounds(origin, place);
        return slot == null ? null : slot.moved(0, 0, APPENDED_INTERIOR_NORTH);
    }

    private static final java.util.Map<LabyrinthPlace, Integer> FLOORS = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * 0.4.599: the row of its slot an interior room's floor stands on. The usual fifth, unless the room is deeper or taller than
     * that leaves room for: then as near the fifth as keeps the whole room, floor to ceiling, inside its slot. The slots of a
     * column stand one on another, and each is filled solid before its room is carved, so a room that reached out of its slot
     * lost those rows to the room over or under it, or took them from it, whichever was carved second. The rising stair, on the
     * fifth row and three rows too tall for a slot, lost its head that way (the owner, 9 November: "this hazard map is impossible
     * to pass."); ten other rooms reached one to four rows below their slots. A room taller than a slot cannot be helped here,
     * and stays on the fifth (HazardVarietyTests.everyInteriorRoomStandsInTheSlotItIsCarvedIn).
     */
    private static int floorInSlot(LabyrinthPlace place) {
        return FLOORS.computeIfAbsent(place, p -> {
            BoundingBox room = p.room();
            if (room == null || NovelRooms.outside(p) || NovelVignettes.isNovel(p) || LabyrinthMaze.isMaze(p)) return FLOOR_IN_SLOT;
            room = DomesticLives.extend(p, room);
            int lowest = -Math.min(room.minY(), -1), highest = SLOT_HEIGHT - 1 - Math.max(room.maxY(), VESTIBULE_TOP);
            return lowest > highest ? FLOOR_IN_SLOT : Math.max(lowest, Math.min(highest, FLOOR_IN_SLOT));
        });
    }

    /** The vestibule volume relative to a place's base: south of the door, door wall row included. */
    public static BoundingBox localVestibule() {
        return new BoundingBox(-VESTIBULE_HALF_WIDTH, -1, 1, VESTIBULE_HALF_WIDTH, VESTIBULE_TOP, 1 + VESTIBULE_DEPTH);
    }

    /** Room and vestibule together, absolute. */
    @Nullable
    public static BoundingBox placeBounds(BlockPos origin, LabyrinthPlace place) {
        BlockPos base = base(origin, place);
        BoundingBox room = place.room();
        if (base == null || room == null) {
            return null;
        }
        room = DomesticLives.extend(place, room);
        // 0.4.701: The list's town runs on south of the House's door as well as north of it, to the pasture.
        int south = place == LabyrinthPlace.THE_LIST ? Math.max(room.maxZ(), 1 + VESTIBULE_DEPTH) : 1 + VESTIBULE_DEPTH;
        BoundingBox local = new BoundingBox(
                Math.min(room.minX(), -VESTIBULE_HALF_WIDTH), Math.min(room.minY(), -1), room.minZ(),
                Math.max(room.maxX(), VESTIBULE_HALF_WIDTH), Math.max(room.maxY(), VESTIBULE_TOP), south
        );
        return local.moved(base.getX(), base.getY(), base.getZ());
    }

    /** The whole solid slot a place is carved into, absolute. */
    @Nullable
    public static BoundingBox slotBounds(BlockPos origin, LabyrinthPlace place) {
        BoundingBox bounds = placeBounds(origin, place);
        if (bounds == null) {
            return null;
        }
        int bottom = slotBottom(origin, place.slot());
        return new BoundingBox(
                bounds.minX() - PAD, bottom, bounds.minZ() - PAD,
                bounds.maxX() + PAD, bottom + SLOT_HEIGHT - 1, bounds.maxZ() + PAD
        );
    }

    /**
     * The box a position is looked up in for a place: its slot, except for the lookout (0.4.202), which stands at its own height
     * (LookoutTower.BASE_Y) out of the stacked slots in the outside dimension, so a reader in its raised cab is found by its real
     * bounds. The slot itself stays in the stack, so it never reaches the manor's height in the grid.
     */
    @Nullable
    public static BoundingBox reach(BlockPos origin, LabyrinthPlace place) {
        // 0.4.492: and Bike night, whose Hollow is floating ground far over and under the hill it starts from.
        // 0.4.699: and The list, whose water tower stands thirty blocks over the street.
        if (place == LabyrinthPlace.WHISTLERS || place == LabyrinthPlace.PITT || place == LabyrinthPlace.BLACK_CITY || place == LabyrinthPlace.BIKE_NIGHT || place == LabyrinthPlace.THE_LIST) {
            BoundingBox bounds = placeBounds(origin, place);
            return bounds == null ? null : bounds.inflatedBy(PAD);
        }
        return slotBounds(origin, place);
    }

    /**
     * 0.4.410: the House's rooms do not burn. A fire inside a slot of either House dimension goes out on its first tick, and a
     * fire beside one does not burn into it. Every hearth is a campfire, so no room needs a fire block. (Run 1491: the bedroom's
     * ground floor burned through while both readers were upstairs.)
     */
    public static boolean fireproof(net.minecraft.world.level.Level level, BlockPos pos) {
        if (!(level instanceof net.minecraft.server.level.ServerLevel server)
                || !io.github.knaitoe.theoldesthouse.house.HouseDimensions.isHouseDimension(server.dimension())) return false;
        BlockPos origin = io.github.knaitoe.theoldesthouse.house.HouseSavedData.get(server.getServer()).houseOrigin();
        // 0.4.832: nor do the copies of a reader's own rooms, which stand outside the grid.
        return origin != null && placeAt(origin, pos) != null || LabyrinthDoors.isProtected(server, pos);
    }
    /** 0.4.832: a fire in a copied home that has what a hearth is made of under it. It was lit that night, and stands as it did. */
    public static boolean hearth(net.minecraft.world.level.Level level, BlockPos pos) {
        return level instanceof net.minecraft.server.level.ServerLevel server && server.dimension().equals(io.github.knaitoe.theoldesthouse.house.HouseDimensions.OUTSIDE)
                && LiteraryCopies.protectedPosition(server.getServer(), pos) && level.getBlockState(pos.below()).is(net.minecraft.tags.BlockTags.INFINIBURN_OVERWORLD);
    }

    /** Whether a position lies in any slot of the stack. */
    public static boolean isInStack(BlockPos origin, BlockPos pos) {
        return placeAt(origin, pos) != null;
    }

    public static boolean isInStack(BlockPos origin, double x, double y, double z) {
        return isInStack(origin, BlockPos.containing(x, y, z));
    }

    /** The place whose slot holds a position, if any. */
    @Nullable
    public static LabyrinthPlace placeAt(BlockPos origin, BlockPos pos) {
        for (var lake : new LabyrinthPlace[]{LabyrinthPlace.LAKE_HOUSE,LabyrinthPlace.LAKE_HOUSE_EMPTY}) {var b=base(origin,lake);if(b!=null&&IndianLakeRooms.bounds(b,lake).contains(net.minecraft.world.phys.Vec3.atCenterOf(pos)))return lake;}
        Reaches reaches = reaches(origin);
        BoundingBox[] boxes = reaches.boxes();
        for (int i = 0; i < boxes.length; i++) {
            if (boxes[i] != null && boxes[i].isInside(pos)) {
                return reaches.places()[i];
            }
        }
        // 0.4.153: a private scene's copies stand outside the grid.
        return SceneInstances.placeAt(origin, pos);
    }

    /**
     * 0.4.767: every place's lookup box for one origin, in the order of the places, worked out once. A box depends only on the
     * origin and the place, and placeAt used to work all of them out on every call: some 250 places, five small objects each,
     * asked for a dozen or more times a tick for every reader in the House, twice a tick for every player anywhere, and
     * several times a frame by the client's fog. The client asks from its own thread and for a copy's shifted origin as well,
     * so the map is a concurrent one, and it is emptied if it ever holds 256 origins.
     */
    private record Reaches(LabyrinthPlace[] places, BoundingBox[] boxes) {}
    private static final java.util.Map<BlockPos, Reaches> REACHES = new java.util.concurrent.ConcurrentHashMap<>();
    private static Reaches reaches(BlockPos origin) {
        Reaches found = REACHES.get(origin);
        if (found == null) {
            LabyrinthPlace[] places = LabyrinthPlace.values();
            BoundingBox[] boxes = new BoundingBox[places.length];
            for (int i = 0; i < places.length; i++) boxes[i] = reach(origin, places[i]);
            if (REACHES.size() >= 256) REACHES.clear();
            found = new Reaches(places, boxes);
            REACHES.put(origin.immutable(), found);
        }
        return found;
    }
}
