package io.github.knaitoe.theoldesthouse.labyrinth;

/**
 * 0.4.788, Until Evening, the camp, part 1 (docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md). The owner: "show the
 * npcs dying, starving ... make sure the player realizes it's their responsibility to keep their 'tribe' warm and fed." The reader's camp
 * of six is simulated; these are its rules, as plain arithmetic with no part of the game in them, so they can be checked on their own
 * (UntilEveningCampTests). LowryHours steps the saved run by them.
 * <ul>
 * <li>Food, 0 to 20, falls {@link #DAY_FALL} a day, a quarter of it each quarter of the day (rounded so the quarters add to the day).</li>
 * <li>Warmth, 0 to 20, is full until the power goes; after it, it rises by a lit fire and falls away from one, each quarter.</li>
 * <li>How each of them is comes from the lower of the two, and shows in their painting and the count's word.</li>
 * <li>The camp's stage, 0 to 4: how hungry and cold the living are, a little lower while the box holds something, and held by the day.</li>
 * <li>Regard, -10 to 10, for each reader: given food or warmth, it rises; robbed or left short, it falls.</li>
 * </ul>
 */
public final class LowryCamp {
    private LowryCamp(){}
    /** The most food or warmth; a day's fall of food; the quarters of a day; a quarter's rise in warmth by a lit fire and its fall away
     * from one; the quarters of fire each thing burned gives. */
    public static final int MAX=20,DAY_FALL=2,QUARTERS=4,WARM_UP=4,COLD_FALL=4,HEAT_PER=2;
    /** How one of them is, worst first. */
    public static final int DYING=0,FAILING=1,WEAK=2,HUNGRY=3,WELL=4;

    /** The food lost in quarter {@code quarter} (1 to 4) of a day: the day's fall by quarters, each rounded down from the start of the day. */
    public static int fall(int quarter){int q=Math.max(1,Math.min(QUARTERS,quarter));return DAY_FALL*q/QUARTERS-DAY_FALL*(q-1)/QUARTERS;}
    /** How one is, from the lower of food and warmth: above 12 well; 7 to 12 hungry (or cold); 3 to 6 weak; 1 to 2 failing; 0 dying. */
    public static int state(int food,int warmth){int m=Math.min(food,warmth);return m>12?WELL:m>=7?HUNGRY:m>=3?WEAK:m>=1?FAILING:DYING;}
    /** The painting for a state, the actor's marks' low two bits: their own sheet when well, thinner when hungry, thin below. */
    public static int thin(int state){return state>=WELL?0:state==HUNGRY?1:2;}
    /** The count's word for one of them: fine, hungry, cold (hungry, and warmth the lower), weak, or bad (failing or dying). */
    public static String word(int food,int warmth){
        return switch(state(food,warmth)){case WELL->"fine";case HUNGRY->warmth<food?"cold":"hungry";case WEAK->"weak";default->"bad";};
    }
    /** Warmth after a quarter: full while the power is on; up by a lit fire; down away from one. */
    public static int warm(int warmth,boolean power,boolean lit){return warm(warmth,power,lit,false);}
    /** 0.4.793 (LowryPockets): the same for one wearing a coat a reader put on them, who loses half as much away from the fire. */
    public static int warm(int warmth,boolean power,boolean lit,boolean coat){return power?MAX:lit?Math.min(MAX,warmth+WARM_UP):Math.max(0,warmth-(coat?COLD_FALL/2:COLD_FALL));}

    /** The highest stage each day (by the board's index) allows: waiting on days 1 and 2, counting on 4, hungry on 7, starving on 10,
     * past it from 14. */
    public static final int[] CAP={0,0,1,2,3,4,4,4};
    /**
     * The camp's stage on day index {@code day}, with {@code box} things in its box and {@code lows} the lower of food and warmth for each
     * of the six living. The pressure is 0 above an average of 12, 1 above 9, 2 above 6, 3 above 3, else 4; one less while the box holds a
     * thing for each of them; then held between two below the day's highest and the day's highest. With nobody living, the day's.
     */
    public static int stage(int day,int box,int[] lows){
        int cap=CAP[Math.max(0,Math.min(CAP.length-1,day))];
        if(lows.length==0)return cap;
        double sum=0;for(int v:lows)sum+=v;double avg=sum/lows.length;
        int press=avg>12?0:avg>9?1:avg>6?2:avg>3?3:4;
        if(box>=lows.length)press=Math.max(0,press-1);
        return Math.max(Math.max(0,cap-2),Math.min(cap,press));
    }

    /** Regard's reach either way, and how it moves: given food, warmed, robbed, left short in a ration, given more in one. */
    public static final int REGARD=10,GIVEN=2,WARMED=1,ROBBED=-3,SHORT=-1,MORE=1;
    public static int regard(int now,int delta){return Math.max(-REGARD,Math.min(REGARD,now+delta));}
    /** How each share of a ration is taken: left short ({@link #SHORT}) at least one below the mean, or given nothing while others are
     * given something; given more ({@link #MORE}) at least one above; else nothing. */
    public static int[] judge(int[] shares){
        var out=new int[shares.length];if(shares.length==0)return out;
        double sum=0;for(int s:shares)sum+=s;double mean=sum/shares.length;
        for(int i=0;i<shares.length;i++)out[i]=shares[i]<=mean-1||shares[i]==0&&mean>0?SHORT:shares[i]>=mean+1?MORE:0;
        return out;
    }
    /** Shares of {@code each} for {@code people} in turn while {@code box} lasts. */
    public static int[] even(int box,int people,int each){
        var out=new int[Math.max(0,people)];int left=Math.max(0,box);
        for(int i=0;i<out.length;i++){out[i]=Math.min(each,left);left-=out[i];}
        return out;
    }
}
