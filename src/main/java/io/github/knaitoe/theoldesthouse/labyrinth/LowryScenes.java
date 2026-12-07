package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.789, Until Evening, the camp, part 2 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-2.md): where the camp's bodies
 * lie. One of the six dead of hunger or cold stays in their seat until they are moved: to the north washroom, the back room, where they
 * lie on the floor, or out of the front door into the cut through the drift. Each place has its slots, taken in order, the lowest free
 * first. A body may also be cut, and is then drawn cut where it lies.
 */
public final class LowryScenes {
    private LowryScenes(){}
    /** Where a body lies: in its seat, on the back room's floor, out in the cut. */
    public static final int SEAT=0,WASHROOM=1,OUT=2;
    /** How many bodies each place has room for. */
    static final int SLOTS=8;

    /** For tests and later parts: one of the six's body laid in {@code where}, in the lowest slot free there. */
    public static void lay(BlockPos b,int who,int where){var r=UntilEvening.run(b);if(r!=null)lay(r,who,where);}
    /** For tests and later parts: one of the six's body cut. */
    public static void cut(BlockPos b,int who){var r=UntilEvening.run(b);if(r!=null&&who>=0&&who<LowryBox.SIX)r.cut|=1L<<who;}
    /** For tests: where one of the six's body lies (-1 if the copy is not running), and whether it was cut. */
    public static int lies(BlockPos b,int who){var r=UntilEvening.run(b);return r==null||who<0||who>=LowryBox.SIX?-1:r.lies[who]&3;}
    public static boolean wasCut(BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&who>=0&&who<LowryBox.SIX&&(r.cut>>>who&1L)!=0;}

    static void lay(UntilEvening.Run r,int who,int where){
        if(who<0||who>=LowryBox.SIX)return;
        if(where!=WASHROOM&&where!=OUT){r.lies[who]=SEAT;return;}
        int used=0;for(int o=0;o<LowryBox.SIX;o++)if(o!=who&&r.bodies.contains(o)&&(r.lies[o]&3)==where)used|=1<<(r.lies[o]>>>2&7);
        int slot=0;while(slot<SLOTS-1&&(used>>>slot&1)!=0)slot++;
        r.lies[who]=where|slot<<2;
    }
    /** Where the bodies lie, five bits each by who (LowryPeople.State's {@code lies}): the place in the low two, the slot above. */
    static long lies(UntilEvening.Run r){long m=0;for(int w=0;w<LowryBox.SIX;w++)if(r.bodies.contains(w))m|=(long)(r.lies[w]&31)<<(5*w);return m;}

    /**
     * A body's place (from the copy's base), lying on its back, its head away from the way it faces. The back room's: four along the
     * floor at the far end, lying east to west, heads to the east wall, then four more close along the walls nearer the door, the one
     * in the doorway's line last. The cut's: along it from three steps out of the front leaf, two blocks apart, heads to the north;
     * the last round the bend, its head to the west.
     */
    static LowryPeople.Spot rest(int where,int slot){
        slot=Math.max(0,Math.min(SLOTS-1,slot));
        if(where==WASHROOM){
            double[] rows={-164.5,-163.5,-162.5,-161.5},near={-164.5,-161.5,-163.5,-162.5};
            return slot<4?new LowryPeople.Spot(new Vec3(21.6,0,rows[slot]),Direction.WEST.toYRot(),LowryPeople.FLOOR)
                :new LowryPeople.Spot(new Vec3(18.9,0,near[slot-4]),Direction.WEST.toYRot(),LowryPeople.FLOOR);
        }
        var leaf=LowrySite.FRONT_LEAF;
        if(slot<SLOTS-1)return new LowryPeople.Spot(new Vec3(leaf.getX()+.5,0,leaf.getZ()-2.5-2*slot),Direction.SOUTH.toYRot(),LowryPeople.FLOOR);
        return new LowryPeople.Spot(new Vec3(leaf.getX()-2.5,0,LowrySite.CUT_END.getZ()+.5),Direction.EAST.toYRot(),LowryPeople.FLOOR);
    }

    static void save(UntilEvening.Run r,CompoundTag t){t.putIntArray("Lies",r.lies.clone());t.putLong("Cut",r.cut);}
    /** A stay saved before 0.4.789 has neither: its bodies are in their seats, none cut. */
    static void restore(UntilEvening.Run r,CompoundTag t){
        var lies=t.getIntArray("Lies");
        for(int w=0;w<LowryBox.SIX;w++){int v=w<lies.length?lies[w]:0;r.lies[w]=(v&3)<=OUT?v&31:SEAT;}
        r.cut=t.getLong("Cut")&0x3FL;
    }
}
