package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * 0.4.779, Tether (docs/TETHER_0_4_779.md, from docs/superpowers/specs/2026-12-06-tether-design.md, the owner's design of December 5):
 * a hallway door opens into a station module, and the reader is a lone astronaut in four short beats. This part: the place, the
 * station built whole, coming in in the suit, the weight of it, and the airlock. Each reader has a copy of their own. Not dealt until
 * the story can be finished.
 */
public final class Tether {
    private Tether(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.TETHER;
    /** Never dealt before return depth 8, where the growl is first heard in the halls (Growl). */
    public static final int DEPTH=8;

    /** Not dealt in part 1 (docs/VIGNETTE_RELEASE_CHECKLIST.md: a place built in parts stays out of dealing until it can be finished). */
    public static boolean dealable(LabyrinthData d,UUID reader){return false;}
    /** Nothing holds a reader here yet; the airlock does (Task 3). */
    public static boolean locked(ServerPlayer p){return false;}

    public static void build(ServerLevel l,BlockPos b){TetherSite.build(l,b);}
    /** A hand on one of the station's fittings (TetherBlock); true when it is answered. */
    public static boolean use(ServerPlayer p,BlockPos pos,net.minecraft.world.level.block.state.BlockState s){return false;}

    /** A reader through the door, or back in the game where they stood. */
    public static void arrive(ServerPlayer p,BlockPos b,CompoundTag own){}
}
