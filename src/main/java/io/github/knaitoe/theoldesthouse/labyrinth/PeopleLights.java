package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/**
 * After the People Lights Have Gone Off: the reader is Mark (docs/PEOPLE_LIGHTS_0_4_817.md). Being rebuilt around the house's stages;
 * the cast's phases stay where the renderers and the stair company find them.
 */
public final class PeopleLights {
    private PeopleLights(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.PEOPLE_LIGHTS;
    /** The cast, on stranger phases: Kelly (standing, in her chair, on the floor, pulling herself along asleep, in bed), Mark, Stan, and the likeness. */
    public static final int KELLY=57,KELLY_CHAIR=58,KELLY_FLOOR=59,KELLY_DRAG=60,MARK=61,STAN=62,LIKENESS=63,KELLY_BED=64;
    public static boolean kelly(int phase){return phase==KELLY||phase==KELLY_CHAIR||phase==KELLY_FLOOR||phase==KELLY_DRAG||phase==LIKENESS||phase==KELLY_BED;}
    public static boolean inChair(int phase){return phase==KELLY_CHAIR;}
    public static boolean onFloor(int phase){return phase==KELLY_FLOOR;}
    public static boolean dragging(int phase){return phase==KELLY_DRAG;}
    public static boolean inBed(int phase){return phase==KELLY_BED;}
    public static boolean cast(int phase){return phase>=KELLY&&phase<=KELLY_BED;}
    public static void clearAll(){}
    public static void arrive(ServerPlayer p,BlockPos b,CompoundTag own){}
    public static boolean click(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own){return false;}
    public static boolean talk(ServerPlayer p,LiteraryActor a){return false;}
}
