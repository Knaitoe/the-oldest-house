package io.github.knaitoe.theoldesthouse.house;

import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/**
 * 0.4.790: The Solitary Hand (docs/superpowers/specs/2026-12-07-hallway-notes-design.md). Seven pages, read in order, found on the
 * papers in an ordinary hall's side rooms. A reader owed a page has a chance of it in each ordinary hall they arrive in: one in four in
 * the first, rising by one in four a hall, certain from the fourth. Once dealt, the page is on the papers that reader opens in that
 * hall until they read it or cross. Each reader has their own place in the chain.
 */
public final class SolitaryHand {
    public static final int CERTAIN=4;
    private SolitaryHand(){}

    /** The corridors, not the quiet room. */
    public static boolean ordinary(LabyrinthPlace place){return LabyrinthHalls.isHall(place)&&place!=LabyrinthPlace.QUIET_ROOM;}
    /** A page is owed until the seventh is read, one crossing or more after the last. */
    public static boolean owed(CompoundTag own){
        if(own.getCompound("Next").getInt(HallNotes.SOLITARY)>=HallNotes.solitary().size())return false;
        var steps=own.getCompound("ChainStep");
        return !steps.contains(HallNotes.SOLITARY)||own.getLong("Step")-steps.getLong(HallNotes.SOLITARY)>=1;
    }
    /** A page was dealt in the hall the reader is in, and is still owed. */
    public static boolean due(CompoundTag own){return owed(own)&&own.contains("SolitaryDue")&&own.getLong("SolitaryDue")==own.getLong("Step");}
    /** The reader's next page. */
    public static CorrespondenceTexts.Note page(CompoundTag own){return HallNotes.solitary().get(own.getCompound("Next").getInt(HallNotes.SOLITARY));}

    /** On a reader's arrival in an ordinary hall, while a page is owed: the count of halls rises, and the page may be dealt here. */
    public static void arrived(ServerPlayer reader,LabyrinthPlace place){
        if(!ordinary(place)||!reader.isAlive()||reader.isSpectator())return;
        var data=LabyrinthData.get(reader.server);var own=HouseCorrespondence.record(data,reader.getUUID());
        if(!owed(own))return;
        int waited=own.getInt("SolitaryWaited")+1;own.putInt("SolitaryWaited",waited);long step=own.getLong("Step");
        // Never in the hall where the last page was read; the roll is fixed by the reader and the crossing.
        if(!place.id().equals(own.getString("SolitaryPlace"))&&roll(reader.getUUID(),step)<Math.min(waited,CERTAIN))own.putLong("SolitaryDue",step);
        HouseCorrespondence.save(data,reader.getUUID(),own);
    }
    static int roll(UUID reader,long step){
        return new Random(reader.getMostSignificantBits()*31+reader.getLeastSignificantBits()^step*0x9E3779B97F4A7C15L).nextInt(CERTAIN);
    }
}
