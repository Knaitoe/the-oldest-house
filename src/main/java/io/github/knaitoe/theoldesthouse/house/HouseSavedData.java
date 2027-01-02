package io.github.knaitoe.theoldesthouse.house;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Persistent state of the House itself.
 *
 * Appearance eligibility/chance fields from the pre-0.3 opening are no longer
 * read or written. Old saves may retain those unused NBT keys harmlessly.
 */
public final class HouseSavedData extends SavedData {
    private static final String DATA_NAME = "the_oldest_house";

    private boolean spawned;
    private boolean collapsed;
    private boolean hasHousePosition;
    private int houseX;
    private int houseY;
    private int houseZ;

    private int houseAge;
    private long lastHouseAgeDay = -1L;
    private boolean impossibleDoorRevealed;
    private boolean interiorInitialized;
    private int visitCount;
    private int layoutVersion;
    /** 0.4.830: how often it has been reset, and the lot it goes back to when it has been. */
    private int resets;
    @Nullable
    private BlockPos lot;

    // After the first visit: the rugs, then the room between rooms.
    private boolean sleptInManor;
    private int rugsShiftedAge = -1;
    private int roomRevealedAge = -1;
    private int roomMissedMornings;
    /** The bedroom-partition door of the first version of the room, until it is taken down. */
    private int roomDoorX = -1;
    private int roomArmedAge = -1;
    private boolean roomTraversed;
    private int roomLayout;
    private int rugLayout;

    // Subtle changes (see HouseShifts) and the hallway's roll.
    private int shiftsTriggered;
    private int shiftDryMornings;
    private int hallwayMissedMornings;
    private boolean hallDeepened;
    private int notesWritten;
    private boolean echoPending;
    @Nullable
    private BlockPos windowLight;
    private final List<String> shiftHistory = new ArrayList<>();

    // Derived, not saved: hot paths read the origin every tick.
    @Nullable
    private BlockPos cachedHouseOrigin;

    public static final Factory<HouseSavedData> FACTORY =
            new Factory<>(HouseSavedData::new, HouseSavedData::load);

    public HouseSavedData() {
    }

    public static HouseSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        HouseSavedData data = new HouseSavedData();

        data.spawned = tag.getBoolean("Spawned");
        data.collapsed = tag.getBoolean("Collapsed");
        data.hasHousePosition = tag.getBoolean("HasHousePosition");
        data.houseX = tag.getInt("HouseX");
        data.houseY = tag.getInt("HouseY");
        data.houseZ = tag.getInt("HouseZ");

        data.houseAge = tag.getInt("HouseAge");
        data.lastHouseAgeDay = tag.contains("LastHouseAgeDay")
                ? tag.getLong("LastHouseAgeDay")
                : -1L;
        data.impossibleDoorRevealed = tag.getBoolean("ImpossibleDoorRevealed");
        data.interiorInitialized = tag.getBoolean("InteriorInitialized");
        data.visitCount = tag.getInt("VisitCount");
        data.layoutVersion = tag.contains("LayoutVersion") ? tag.getInt("LayoutVersion") : 1;
        data.resets = tag.getInt("Resets");
        data.lot = tag.contains("Lot") ? BlockPos.of(tag.getLong("Lot")) : null;
        data.sleptInManor = tag.getBoolean("SleptInManor");
        data.rugsShiftedAge = tag.contains("RugsShiftedAge") ? tag.getInt("RugsShiftedAge") : -1;
        data.roomRevealedAge = tag.contains("RoomRevealedAge") ? tag.getInt("RoomRevealedAge") : -1;
        data.roomMissedMornings = tag.getInt("RoomMissedMornings");
        data.roomDoorX = tag.contains("RoomDoorX") ? tag.getInt("RoomDoorX") : -1;
        data.roomArmedAge = tag.contains("RoomArmedAge") ? tag.getInt("RoomArmedAge") : data.roomRevealedAge;
        data.roomTraversed = tag.getBoolean("RoomTraversed");
        data.roomLayout = tag.getInt("RoomLayout");
        data.rugLayout = tag.getInt("RugLayout");
        data.shiftsTriggered = tag.getInt("ShiftsTriggered");
        data.shiftDryMornings = tag.getInt("ShiftDryMornings");
        data.hallwayMissedMornings = tag.getInt("HallwayMissedMornings");
        data.hallDeepened = tag.getBoolean("HallDeepened");
        data.notesWritten = tag.getInt("NotesWritten");
        data.echoPending = tag.getBoolean("EchoPending");
        data.windowLight = tag.contains("WindowLight") ? BlockPos.of(tag.getLong("WindowLight")) : null;
        ListTag history = tag.getList("ShiftHistory", Tag.TAG_STRING);
        for (int i = 0; i < history.size(); i++) {
            data.shiftHistory.add(history.getString(i));
        }
        data.refreshOriginCache();

        return data;
    }

    public static HouseSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("Spawned", spawned);
        tag.putBoolean("Collapsed", collapsed);
        tag.putBoolean("HasHousePosition", hasHousePosition);
        tag.putInt("HouseX", houseX);
        tag.putInt("HouseY", houseY);
        tag.putInt("HouseZ", houseZ);

        tag.putInt("HouseAge", houseAge);
        tag.putLong("LastHouseAgeDay", lastHouseAgeDay);
        tag.putBoolean("ImpossibleDoorRevealed", impossibleDoorRevealed);
        tag.putBoolean("InteriorInitialized", interiorInitialized);
        tag.putInt("VisitCount", visitCount);
        tag.putInt("LayoutVersion", layoutVersion);
        tag.putInt("Resets", resets);
        if (lot != null) {
            tag.putLong("Lot", lot.asLong());
        }
        tag.putBoolean("SleptInManor", sleptInManor);
        tag.putInt("RugsShiftedAge", rugsShiftedAge);
        tag.putInt("RoomRevealedAge", roomRevealedAge);
        tag.putInt("RoomMissedMornings", roomMissedMornings);
        tag.putInt("RoomDoorX", roomDoorX);
        tag.putInt("RoomArmedAge", roomArmedAge);
        tag.putBoolean("RoomTraversed", roomTraversed);
        tag.putInt("RoomLayout", roomLayout);
        tag.putInt("RugLayout", rugLayout);
        tag.putInt("ShiftsTriggered", shiftsTriggered);
        tag.putInt("ShiftDryMornings", shiftDryMornings);
        tag.putInt("HallwayMissedMornings", hallwayMissedMornings);
        tag.putBoolean("HallDeepened", hallDeepened);
        tag.putInt("NotesWritten", notesWritten);
        tag.putBoolean("EchoPending", echoPending);
        if (windowLight != null) {
            tag.putLong("WindowLight", windowLight.asLong());
        }
        ListTag history = new ListTag();
        for (String entry : shiftHistory) {
            history.add(StringTag.valueOf(entry));
        }
        tag.put("ShiftHistory", history);
        return tag;
    }

    public boolean isSpawned() {
        return spawned;
    }

    public int houseAge() {
        return houseAge;
    }

    public boolean isImpossibleDoorRevealed() {
        return impossibleDoorRevealed;
    }

    public boolean isInteriorInitialized() {
        return interiorInitialized;
    }

    public int visitCount() {
        return visitCount;
    }

    /**
     * Where the House stands, whatever layout it was generated with: for
     * reporting, resetting and respawning. Everything that drives the House
     * uses {@link #houseOrigin()} instead.
     */
    public Optional<BlockPos> housePosition() {
        return Optional.ofNullable(cachedHouseOrigin);
    }

    /**
     * The origin of the House as a working thing, without allocation: null
     * before it has spawned, and null while it stands in a layout older than
     * this build's ({@link #isCurrentLayout()}). Every mechanism (crossings,
     * mirroring, the mornings, the room between rooms, the hallway, the
     * labyrinth, the sound bridge) starts from this and stands down on null,
     * so a House whose coordinates this build no longer understands goes
     * quiet as a whole rather than acting on the wrong blocks. It is then
     * only an ordinary building until it is reset and respawned.
     */
    @Nullable
    public BlockPos houseOrigin() {
        return !collapsed && layoutVersion == HouseLayout.LAYOUT_VERSION ? cachedHouseOrigin : null;
    }

    /**
     * 0.4.853: where the House stands, or stood last: also once it has come down, been reset, or been left behind by its layout. The quiet
     * rooms and the Sphinx's dreams stand by this address and outlast the House, and whoever is in one of them when it goes has still to be
     * seen out of it. Null only in a world that never had a House.
     */
    @Nullable
    public BlockPos stood() {
        return cachedHouseOrigin != null ? cachedHouseOrigin : lot;
    }

    /** Spawned, but in a layout this build cannot drive: the House has gone quiet. */
    public boolean isOutdated() {
        return spawned && layoutVersion != HouseLayout.LAYOUT_VERSION;
    }

    /** Architecture version the spawned House was generated with. */
    public int layoutVersion() {
        return layoutVersion;
    }

    public boolean isCurrentLayout() {
        return layoutVersion == HouseLayout.LAYOUT_VERSION;
    }

    /** 0.4.830: how many times it has been reset. A reader last let into it before the latest of them is sent out (HouseTransitionEvents). */
    public int resets() {
        return resets;
    }

    /** 0.4.830: the lot it comes back to, since it was reset ({@link HouseReturn}); null for a House that has never been, which finds a site of its own. */
    @Nullable
    public BlockPos lot() {
        return lot;
    }

    public void setLot(@Nullable BlockPos ground) {
        lot = ground == null ? null : ground.immutable();
        setDirty();
    }

    private void refreshOriginCache() {
        cachedHouseOrigin = hasHousePosition ? new BlockPos(houseX, houseY, houseZ) : null;
    }

    public boolean isCollapsed() { return collapsed; }
    public void collapse() { collapsed = true; setDirty(); }

    public void markSpawned(BlockPos origin) {
        collapsed = false;
        spawned = true;
        hasHousePosition = true;
        houseX = origin.getX();
        houseY = origin.getY();
        houseZ = origin.getZ();
        layoutVersion = HouseLayout.LAYOUT_VERSION;
        rugLayout = HouseRugs.LAYOUT;
        refreshOriginCache();
        setDirty();
    }

    public void setHouseAge(int days) {
        houseAge = Math.max(0, days);
        setDirty();
    }

    public int advanceHouseAge(int days) {
        if (days <= 0) {
            return houseAge;
        }

        houseAge += days;
        setDirty();
        return houseAge;
    }

    /**
     * Advances perceived age once per morning (a day of {@link HouseCalendar}), but only after at
     * least one real manor entry. Ignoring the invitation can therefore never
     * reveal the impossible threshold off-screen.
     */
    public boolean advanceHouseAgeForMorning(long currentDay) {
        if (lastHouseAgeDay > currentDay) {
            // Stored by an earlier version from a world clock since wound back.
            lastHouseAgeDay = currentDay - 1L;
        }
        if (!spawned || visitCount <= 0 || currentDay == lastHouseAgeDay) {
            return false;
        }

        lastHouseAgeDay = currentDay;
        houseAge++;
        setDirty();
        return true;
    }

    public boolean sleptInManor() {
        return sleptInManor;
    }

    public void markSleptInManor() {
        if (!sleptInManor) {
            sleptInManor = true;
            setDirty();
        }
    }

    public boolean areRugsShifted() {
        return rugsShiftedAge >= 0;
    }

    /** Perceived age when the rugs changed colour, or -1. */
    public int rugsShiftedAge() {
        return rugsShiftedAge;
    }

    public void markRugsShifted() {
        rugsShiftedAge = houseAge;
        setDirty();
    }

    public boolean isRoomRevealed() {
        return roomRevealedAge >= 0;
    }

    /** Perceived age when the room between rooms appeared, or -1. */
    public int roomRevealedAge() {
        return roomRevealedAge;
    }

    /** Eligible mornings on which the room did not appear. */
    public int roomMissedMornings() {
        return roomMissedMornings;
    }

    public void noteRoomMissedMorning() {
        roomMissedMornings++;
        setDirty();
    }

    /** House-relative x of the first version's door in the bedroom partition, or -1 once it is gone. */
    public int roomDoorX() {
        return roomDoorX;
    }

    public void clearRoomDoorX() {
        roomDoorX = -1;
        setDirty();
    }

    /** The morning roll has come up: the room is built and waits for nobody to be looking. */
    public boolean isRoomArmed() {
        return roomArmedAge >= 0;
    }

    public int roomArmedAge() {
        return roomArmedAge;
    }

    public void markRoomArmed() {
        if (roomArmedAge < 0) {
            roomArmedAge = houseAge;
        }
        setDirty();
    }

    /** The study door leads through the room. */
    public void markRoomRevealed() {
        markRoomArmed();
        roomRevealedAge = houseAge;
        setDirty();
    }

    /** Someone has gone in one side of the room and come out the other. */
    public boolean isRoomTraversed() {
        return roomTraversed;
    }

    public void markRoomTraversed() {
        roomTraversed = true;
        setDirty();
    }

    /** Which layout of the room's pocket has been built (see {@link HouseBetweenRoom#LAYOUT}). */
    public int roomLayout() {
        return roomLayout;
    }

    public void setRoomLayout(int layout) {
        roomLayout = layout;
        setDirty();
    }

    /** Which rugs the House has been given (see {@link HouseRugs#LAYOUT}): none yet of the woven ones in a House set down before 0.4.850. */
    int rugLayout() {
        return rugLayout;
    }

    void setRugLayout(int layout) {
        rugLayout = layout;
        setDirty();
    }

    /** Subtle changes that have happened so far (see HouseShifts). */
    public int shiftsTriggered() {
        return shiftsTriggered;
    }

    /** Eligible mornings since the last subtle change. */
    public int shiftDryMornings() {
        return shiftDryMornings;
    }

    public void noteShiftDryMorning() {
        shiftDryMornings++;
        setDirty();
    }

    /** Records a subtle change by name, oldest first. */
    public void recordShift(String name) {
        shiftsTriggered++;
        shiftDryMornings = 0;
        shiftHistory.add(name + "@" + houseAge);
        while (shiftHistory.size() > 32) {
            shiftHistory.remove(0);
        }
        setDirty();
    }

    /** Recent subtle changes as "name@age", oldest first. */
    public List<String> shiftHistory() {
        return List.copyOf(shiftHistory);
    }

    public boolean hasShifted(String name) {
        for (String entry : shiftHistory) {
            if (entry.startsWith(name + "@")) {
                return true;
            }
        }
        return false;
    }

    /** The most recent subtle change's name, or null. */
    @Nullable
    public String lastShift() {
        if (shiftHistory.isEmpty()) {
            return null;
        }
        String last = shiftHistory.get(shiftHistory.size() - 1);
        int at = last.indexOf('@');
        return at < 0 ? last : last.substring(0, at);
    }

    /** Eligible mornings on which the hallway did not open. */
    public int hallwayMissedMornings() {
        return hallwayMissedMornings;
    }

    public void noteHallwayMissedMorning() {
        hallwayMissedMornings++;
        setDirty();
    }

    /** Whether the end of the hall has been moved back a block (until the hallway opens). */
    public boolean isHallDeepened() {
        return hallDeepened;
    }

    public void markHallDeepened() {
        hallDeepened = true;
        setDirty();
    }

    public int notesWritten() {
        return notesWritten;
    }

    /** Bit {@code index} set: that note of the Navidsons' has been left on a shelf. */
    public boolean isNoteWritten(int index) {
        return (notesWritten & (1 << index)) != 0;
    }

    public void markNoteWritten(int index) {
        notesWritten |= 1 << index;
        setDirty();
    }

    public boolean isEchoPending() {
        return echoPending;
    }

    public void setEchoPending(boolean pending) {
        echoPending = pending;
        setDirty();
    }

    /** The Overworld-only light behind one of the manor's upper windows, or null. */
    @Nullable
    public BlockPos windowLight() {
        return windowLight;
    }

    public void setWindowLight(@Nullable BlockPos pos) {
        windowLight = pos == null ? null : pos.immutable();
        setDirty();
    }

    public void markImpossibleDoorRevealed() {
        impossibleDoorRevealed = true;
        setDirty();
    }

    public void markInteriorInitialized() {
        interiorInitialized = true;
        setDirty();
    }

    public void incrementVisitCount() {
        visitCount++;
        setDirty();
    }

    /**
     * As it was before the House ever stood, but for the lot it goes back to: {@code ground}, what its halls and stories are carved round,
     * or where it stands if they are not begun.
     */
    public void reset(@Nullable BlockPos ground) {
        if (ground != null) {
            lot = ground.immutable();
        } else if (cachedHouseOrigin != null) {
            lot = isCurrentLayout() ? cachedHouseOrigin : null;
        }
        resets++;
        collapsed = false;
        spawned = false;
        hasHousePosition = false;
        houseX = 0;
        houseY = 0;
        houseZ = 0;

        houseAge = 0;
        lastHouseAgeDay = -1L;
        impossibleDoorRevealed = false;
        interiorInitialized = false;
        visitCount = 0;
        layoutVersion = 0;
        sleptInManor = false;
        rugsShiftedAge = -1;
        roomRevealedAge = -1;
        roomMissedMornings = 0;
        roomDoorX = -1;
        roomArmedAge = -1;
        roomTraversed = false;
        roomLayout = 0;
        rugLayout = 0;
        shiftsTriggered = 0;
        shiftDryMornings = 0;
        hallwayMissedMornings = 0;
        hallDeepened = false;
        notesWritten = 0;
        echoPending = false;
        windowLight = null;
        shiftHistory.clear();
        refreshOriginCache();
        setDirty();
    }
}
