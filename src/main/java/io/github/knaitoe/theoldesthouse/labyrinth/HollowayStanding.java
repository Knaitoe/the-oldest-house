package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;

/**
 * 0.4.824, House hands, design 7.2: Holloway's standing with each reader, from what he holds against them. Blows and shots,
 * and the slights he perceives (a full hand too close, coming up behind him, following him out, a noise made in his sight, hands
 * kept full when he asks again, the company a reader keeps), each counted at most once a walk; showing him empty hands counts
 * for them, three times at most; and his camp's record of them counts too. The sum is a reader's standing, and its tier is how he
 * meets them: trusted, plain, wary or hostile. The deeper a reader is, the farther he sees them, the farther off he keeps them, and
 * the longer he wants their hands.
 * <p>
 * Each record is the reader's own, kept by the server ({@link #STATE}, by the reader's id). Only {@link Kind#COMPANY} is written
 * because of someone else. Nothing is written against a reader he cannot see.
 */
public final class HollowayStanding {
    private HollowayStanding(){}
    public static final String STATE="holloway_standing_0824";
    /** Where standing is held: the floor, the ceiling, and how many showings count. */
    public static final int LOWEST=-12,HIGHEST=6,SHOWN_COUNTS=3;
    /** How many doors down the crossbow comes up at anyone who has not shown their hands, and a hostile reader too close is hurt. */
    public static final int AIM_FROM=18,WOUND_FROM=24;

    /** What he counts, and what each counts for. */
    public enum Kind{
        STRUCK("Struck",-4),SHOT("Shot",-5),CLOSE("Close",-1),BEHIND("Behind",-1),FOLLOWED("Followed",-1),HEARD("Heard",-1),REFUSED("Refused",-1),
        COMPANY("Company",-1),SHOWN("Shown",1);
        public final String key;public final int weight;
        Kind(String key,int weight){this.key=key;this.weight=weight;}
    }
    /** How he meets a reader. */
    public enum Tier{TRUSTED,PLAIN,WARY,HOSTILE}

    public static CompoundTag record(LabyrinthData d,UUID who){return d.stateEntry(STATE,who.toString());}
    public static int count(LabyrinthData d,UUID who,Kind k){return record(d,who).getInt(k.key);}
    /** One more of a kind on a reader's record. Public for tests; in the corridors, {@link #note} keeps it to once a walk. */
    public static void add(LabyrinthData d,UUID who,Kind k){var own=record(d,who);own.putInt(k.key,own.getInt(k.key)+1);d.setStateEntry(STATE,who.toString(),own);}

    /** The sum of a reader's record and his camp's record of them, held between {@link #LOWEST} and {@link #HIGHEST}. */
    public static int standing(LabyrinthData d,UUID who){
        var own=record(d,who);int s=0;
        for(var k:Kind.values()){int n=own.getInt(k.key);s+=(k==Kind.SHOWN?Math.min(n,SHOWN_COUNTS):n)*k.weight;}
        var camp=HollowayVignette.personal(d,who);
        if(camp.getBoolean("Honest0505"))s+=2;
        if(camp.getBoolean("Looted"))s-=6;
        if(camp.getBoolean("Run")||camp.getBoolean("Escaped"))s-=2;
        return Math.max(LOWEST,Math.min(HIGHEST,s));
    }
    public static Tier tier(int standing){return standing>=3?Tier.TRUSTED:standing>=-1?Tier.PLAIN:standing>=-6?Tier.WARY:Tier.HOSTILE;}
    public static Tier tier(LabyrinthData d,UUID who){return tier(standing(d,who));}
    /** A bad reader: aimed at, never warned, and a cost to everyone seen with them. */
    public static boolean bad(int standing){return standing<=-4;}
    public static boolean bad(LabyrinthData d,UUID who){return bad(standing(d,who));}
    /** The worst thing on a reader's own record, or null if there is nothing against them there. */
    public static @Nullable Kind worst(LabyrinthData d,UUID who){
        var own=record(d,who);Kind worst=null;int most=0;
        for(var k:Kind.values()){int cost=-k.weight*own.getInt(k.key);if(cost>most){most=cost;worst=k;}}
        return worst;
    }

    // ------------------------------------------------------------------ deeper, warier
    /** How far down a reader is among the deep halls: nothing at twelve doors, all of it from twenty-four. */
    static double down(int depth){return Math.max(0,Math.min(1,(depth-HallWalkers.HOLLOWAY_FROM)/12.0));}
    private static int below(Tier tier){return tier==Tier.WARY?1:tier==Tier.HOSTILE?2:0;}
    /** How far he sees a reader. */
    public static double sight(int depth,Tier tier){return HallWalkers.HOLLOWAY_SEES+8*down(depth)+2*below(tier);}
    /** How close is too close. */
    public static double tooClose(int depth){return HallWalkers.TOO_CLOSE+2*down(depth);}
    /** How long, in ticks, he wants a reader's hands held empty before he tells them anything. */
    public static int hands(int depth,Tier tier){return tier==Tier.TRUSTED?HallWalkers.HANDS/2:(int)Math.round(HallWalkers.HANDS+60*down(depth))+20*below(tier);}
    /** How many ticks of a full hand too close before he goes. */
    public static int fuse(int depth){return (int)Math.round(40-20*down(depth));}

    // ------------------------------------------------------------------ in a walk
    /** Counted once a walk: true if this is the first time this walk, and then it is on the record. */
    static boolean note(HallWalkers.Walk w,LabyrinthData d,UUID who,Kind k){
        if(!w.noted.add(who+"/"+k.key))return false;
        add(d,who,k);w.standing.remove(who);return true;
    }
    /** A reader's standing as this walk knows it: read once, and again after anything is noted. */
    static int standing(HallWalkers.Walk w,LabyrinthData d,UUID who){return w.standing.computeIfAbsent(who,u->standing(d,u));}
}
