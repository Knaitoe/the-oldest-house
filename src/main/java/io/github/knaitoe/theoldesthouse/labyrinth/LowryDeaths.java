package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * 0.4.776, Until Evening, part 6 (docs/UNTIL_EVENING_0_4_776.md): who is gone, and the deaths at each dawn. From the dawn into day 10,
 * Odile, Mrs. Tran and Daniel each die at nothing; Ro and Benny never fall below one; Walt goes at the dawn into day 19 whatever the reader
 * does. Of the other camps, Ruth goes at the dawn into day 10, Gil at the dawn into day 14 if he was beaten and nobody fed him, and Marnie
 * walks down the cut at the dawn into day 17 if nobody fed her or traded with her. 0.4.777: at the dawn into day 19 Ada and Gannett's crowd
 * are gone, taken, and so is Gil; Marnie walks down the cut; Lyle is left. Day 19 says none of it aloud. Nothing of a body is shown: the dead are gone at a dawn,
 * and on that day the first living of those near them says so, first of the room's talk.
 */
public final class LowryDeaths {
    private LowryDeaths(){}
    /** What a person died of. */
    public static final int HUNGER=1,COLD=2,SICK=3,CUT=4,TAKEN=5;
    /** The first day index anyone dies of their gauge (day 10); Walt's, Ruth's, Gil's and Marnie's dawns. */
    static final int FROM=4,WALT_ON=7,RUTH_ON=4,GIL_ON=5,MARNIE_ON=6;
    /** Who of the Ashby six dies of their gauge at nothing. */
    private static final int[] STARVE={LowryPeople.ODILE,LowryPeople.TRAN,LowryPeople.DANIEL};
    /** 0.4.777: the quiet camp, gone at the dawn into day 19 (Ruth is gone before them). */
    private static final int[] QUIET={LowryPeople.ADA,LowryPeople.GANNETT_A,LowryPeople.GANNETT_C,LowryPeople.GANNETT_D};

    public static boolean gone(BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&gone(r,who);}
    static boolean gone(UntilEvening.Run r,int who){return r.gone.containsKey(who);}
    /** The day index someone died on, or -1. */
    public static int diedOn(BlockPos b,int who){var r=UntilEvening.run(b);var g=r==null?null:r.gone.get(who);return g==null?-1:g[0];}
    /** What someone died of, or 0. */
    public static int cause(BlockPos b,int who){var r=UntilEvening.run(b);var g=r==null?null:r.gone.get(who);return g==null?0:g[1];}
    /** The gone, as LowryPeople.State's mask: bit {@code who}. */
    static long mask(UntilEvening.Run r){long m=0;for(int w:r.gone.keySet())m|=1L<<w;return m;}
    /** How many of a camp of {@code members} are living. */
    static int living(UntilEvening.Run r,LowryPeople.Camp c,int members){int n=members;for(int w:r.gone.keySet())if(LowryPeople.camp(w)==c)n--;return Math.max(0,n);}

    /** At each dawn, after the fall and before the shares and the other camps' eating: who dies. ({@code cold}: the cold took the six's
     * gauges down this dawn, part 6's Task 5.) */
    static void dawn(UntilEvening.Run r,boolean cold){
        r.need[LowryPeople.RO]=Math.max(1,r.need[LowryPeople.RO]);r.need[LowryPeople.BENNY]=Math.max(1,r.need[LowryPeople.BENNY]);
        if(r.day>=FROM)for(int w:STARVE)if(r.need[w]<=0)die(r,w,cold?COLD:HUNGER);
        if(r.day>=RUTH_ON)die(r,LowryPeople.GANNETT_B,COLD);
        if(r.day==GIL_ON&&r.gilHurt==1&&r.given[LowryPeople.GIL]==0)die(r,LowryPeople.GIL,HUNGER);
        if(r.day==MARNIE_ON&&r.given[LowryPeople.MARNIE]==0)die(r,LowryPeople.MARNIE,CUT);
        if(r.day>=WALT_ON)die(r,LowryPeople.WALT,SICK);
        // 0.4.777: into day 19 the quiet camp is gone, and the poor camp is down to Lyle: Gil taken, Marnie down the cut.
        if(r.day>=UntilEvening.LAST){for(int w:QUIET)die(r,w,TAKEN);die(r,LowryPeople.GIL,TAKEN);die(r,LowryPeople.MARNIE,CUT);}
        // Nothing is left in a lap for the dead.
        for(int w=0;w<LowryBox.SIX;w++)if(gone(r,w))r.share.get(w).clear();
    }
    /** 0.4.777: one taken through the staff door on day 19 (LowryLast). */
    static void take(UntilEvening.Run r,int who){die(r,who,TAKEN);}
    private static void die(UntilEvening.Run r,int who,int cause){if(!gone(r,who))r.gone.put(who,new int[]{r.day,cause});}

    /** The day's death lines, first of the room's talk: for each who died at this day's dawn, in cast order, their line said by the first
     * living of those who would say it. */
    static LowryTexts.Room[] said(UntilEvening.Run r){
        var out=new ArrayList<LowryTexts.Room>();
        // 0.4.777: day 19 has no death lines; Benny's plate is how the camp hears of Walt (LowryLast).
        if(r.day>=UntilEvening.LAST)return out.toArray(new LowryTexts.Room[0]);
        for(var e:r.gone.entrySet()){
            if(e.getValue()[0]!=r.day)continue;var line=LowryTexts.died(e.getKey());if(line==null)continue;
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
