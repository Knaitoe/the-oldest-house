package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * 0.4.776, Until Evening, part 6 (docs/UNTIL_EVENING_0_4_776.md): who is gone, and the deaths at each dawn. From the dawn into day 10,
 * Odile, Mrs. Tran and Daniel (0.4.826: and Ro) each die at nothing; Benny never falls below one; Walt goes at the dawn into day 19 whatever
 * the reader does. Of the other camps, Ruth goes at the dawn into day 10, Gil at the dawn into day 14 if he was beaten and nobody fed him, and Marnie
 * walks down the cut at the dawn into day 17 if nobody fed her or traded with her. 0.4.777: at the dawn into day 19 Ada and Gannett's crowd
 * are gone, taken, and so is Gil; Marnie walks down the cut; Lyle is left. Day 19 says none of it aloud. The dead are gone at a dawn, and on that day the first
 * living of those near them says so, first of the room's talk. 0.4.788: the reader's camp dies of hunger and cold at any hour (LowryHours),
 * and their bodies are left where they fell.
 */
public final class LowryDeaths {
    private LowryDeaths(){}
    /** What a person died of. */
    public static final int HUNGER=1,COLD=2,SICK=3,CUT=4,TAKEN=5;
    /** 0.4.793: beaten to death (LowryBeat). */
    public static final int BEATEN=6;
    /** 0.4.794: settled on by the camp and killed, held still or held down (LowryPick). */
    public static final int KILLED=7;
    /** 0.4.795: struck to death by a reader (LowryBlows). */
    public static final int STRUCK=8;
    /** Walt's, Ruth's, Gil's and Marnie's dawns. */
    static final int WALT_ON=7,RUTH_ON=4,GIL_ON=5,MARNIE_ON=6;
    /** 0.4.777: the quiet camp, gone at the dawn into day 19 (Ruth is gone before them; 0.4.791: and Ada, on day 17). */
    private static final int[] QUIET={LowryPeople.GANNETT_A,LowryPeople.GANNETT_C,LowryPeople.GANNETT_D};
    /** 0.4.791: how far into day 17 Ada dies, in ticks. */
    public static final int ADA_DIES_AT=3600;
    /** 0.4.791: Ada dies, sick, on day 17: in the afternoon, or as the night comes if it comes first. */
    static void ada(UntilEvening.Run r){if(r.day==LowryLetter.ON&&!gone(r,LowryPeople.ADA)){die(r,LowryPeople.ADA,SICK);r.stilled.add(LowryPeople.ADA);}}

    public static boolean gone(BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&gone(r,who);}
    static boolean gone(UntilEvening.Run r,int who){return r.gone.containsKey(who);}
    /** The day index someone died on, or -1. */
    public static int diedOn(BlockPos b,int who){var r=UntilEvening.run(b);var g=r==null?null:r.gone.get(who);return g==null?-1:g[0];}
    /** What someone died of, or 0. */
    public static int cause(BlockPos b,int who){var r=UntilEvening.run(b);var g=r==null?null:r.gone.get(who);return g==null?0:g[1];}
    static int cause(UntilEvening.Run r,int who){var g=r.gone.get(who);return g==null?0:g[1];}
    /** The gone, as LowryPeople.State's mask: bit {@code who}. */
    static long mask(UntilEvening.Run r){long m=0;for(int w:r.gone.keySet())m|=1L<<w;return m;}
    /** How many of a camp of {@code members} are living. */
    static int living(UntilEvening.Run r,LowryPeople.Camp c,int members){int n=members;for(int w:r.gone.keySet())if(LowryPeople.camp(w)==c)n--;return Math.max(0,n);}

    /** At each dawn, after the hours (LowryHours) and before the shares and the other camps' eating: who dies by the story. 0.4.788: the
     * reader's camp dies of hunger and cold at any hour now, in LowryHours, and Benny's and Walt's floors are kept there. */
    static void dawn(UntilEvening.Run r){
        if(r.day>=RUTH_ON)die(r,LowryPeople.GANNETT_B,COLD);
        if(r.day==GIL_ON&&r.gilHurt==1&&r.given[LowryPeople.GIL]==0)die(r,LowryPeople.GIL,HUNGER);
        if(r.day==MARNIE_ON&&r.given[LowryPeople.MARNIE]==0)die(r,LowryPeople.MARNIE,CUT);
        // 0.4.791: Walt dies in the night after day 17, and Benny carries him to the back room in it: his body lies on its floor by the dawn.
        if(r.day>=WALT_ON&&!gone(r,LowryPeople.WALT)){fall(r,LowryPeople.WALT,SICK);LowryScenes.lay(r,LowryPeople.WALT,LowryScenes.WASHROOM);}
        // 0.4.777: into day 19 the quiet camp is gone, and the poor camp is down to Lyle: Gil taken, Marnie down the cut.
        // 0.4.794: the last of them killed, the one who would not go (LowryGannett); the others taken.
        if(r.day>=UntilEvening.LAST){for(int w:QUIET)die(r,w,w==LowryPeople.GANNETT_D?KILLED:TAKEN);die(r,LowryPeople.GIL,TAKEN);die(r,LowryPeople.MARNIE,CUT);
            // 0.4.791: a stay that never passed the night of day 17 (an old one) still has Ada dead on it.
            if(!gone(r,LowryPeople.ADA))r.gone.put(LowryPeople.ADA,new int[]{LowryLetter.ON,SICK});}
        // Nothing is left in a lap for the dead.
        for(int w=0;w<LowryBox.SIX;w++)if(gone(r,w))r.share.get(w).clear();
    }
    /** 0.4.777: one taken through the staff door on day 19 (LowryLast). */
    static void take(UntilEvening.Run r,int who){die(r,who,TAKEN);}
    /** 0.4.794: one of the other camps killed (LowryGannett). */
    static void killed(UntilEvening.Run r,int who){die(r,who,KILLED);}
    private static void die(UntilEvening.Run r,int who,int cause){
        if(gone(r,who))return;
        r.gone.put(who,new int[]{r.day,cause});int k=seen(who,cause);if(k<0)return;
        // 0.4.826: held still with their leave given, it is a death.
        LowryWords.saw(r,cause==KILLED&&r.leaves[who]==LowryCarry.GIVEN?LowryWords.DEATH:k,who,0,0,null);
    }
    /** The final review of part 7: what the six make of a death (LowryWords): one of their own camp's dead is a death, or a killing if the
     * camp held them down for it, or (0.4.826) a reader struck them dead; another camp's dead, or one who walked down the cut, is nothing of
     * theirs to speak of. -1 for nothing. */
    public static int seen(int who,int cause){
        if(who<0||who>=LowryBox.SIX||cause==CUT)return -1;
        return cause==KILLED||cause==STRUCK?LowryWords.KILLING:LowryWords.DEATH;
    }
    /** 0.4.788: one of the reader's camp dead of hunger or cold (LowryHours), their body left where it fell. */
    static void fall(UntilEvening.Run r,int who,int cause){die(r,who,cause);r.bodies.add(who);}
    /** For tests: one of the six dead of {@code cause}, their body where they were. */
    /** 0.4.795: one of the other camps' crowd struck to death by a reader (LowryBlows); they lie where LowryBlows keeps them until the dawn. */
    static void struck(UntilEvening.Run r,int who){die(r,who,STRUCK);}
    public static void fall(BlockPos b,int who,int cause){var r=UntilEvening.run(b);if(r!=null&&who>=0&&who<LowryBox.SIX){fall(r,who,cause);r.share.get(who).clear();}}
    /** 0.4.788: the dead whose bodies lie where they fell, as LowryPeople.State's mask; 0.4.826: and the last of Gannett's crowd, where
     * Corliss killed him (LowryGannett), but not dead of a reader's blows days before. */
    static long bodies(UntilEvening.Run r){
        long m=0;for(int w:r.bodies)if(gone(r,w))m|=1L<<w;
        return cause(r,LowryPeople.GANNETT_D)==KILLED?m|1L<<LowryPeople.GANNETT_D:m;
    }

    /** The day's death lines, first of the room's talk: for each who died at this day's dawn, in cast order, their line said by the first
     * living of those who would say it. */
    static LowryTexts.Room[] said(UntilEvening.Run r){
        var out=new ArrayList<LowryTexts.Room>();
        // 0.4.777: day 19 has no death lines; Benny's plate is how the camp hears of Walt (LowryLast).
        if(r.day>=UntilEvening.LAST)return out.toArray(new LowryTexts.Room[0]);
        for(var e:r.gone.entrySet()){
            // 0.4.788: one who died in the waking day said their last words; the morning's line is for the dead found.
            if(e.getValue()[0]!=r.day||r.stilled.contains(e.getKey()))continue;var line=LowryTexts.died(e.getKey());if(line==null)continue;line=LowryTexts.left(r,line);
            for(int by:LowryTexts.diedSaidBy(e.getKey()))if(!gone(r,by)){out.add(new LowryTexts.Room(by,line,""));break;}
        }
        return out.toArray(new LowryTexts.Room[0]);
    }

    static void save(UntilEvening.Run r,CompoundTag t){var g=new CompoundTag();for(var e:r.gone.entrySet())g.putIntArray(Integer.toString(e.getKey()),e.getValue());t.put("Gone",g);}
    static void restore(UntilEvening.Run r,CompoundTag t){
        r.gone.clear();var g=t.getCompound("Gone");
        for(var k:g.getAllKeys()){int w;try{w=Integer.parseInt(k);}catch(NumberFormatException x){continue;}var v=g.getIntArray(k);if(w>=0&&w<LowryPeople.CAST&&v.length==2)r.gone.put(w,v);}
    }
}
