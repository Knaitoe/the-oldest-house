package io.github.knaitoe.theoldesthouse.labyrinth;

/**
 * 0.4.771, Until Evening, part 2 (docs/UNTIL_EVENING_0_4_771.md): the people of Lowry Transfer, on stranger phases 317 to 341. The Ashby
 * coach's six ride in with the reader; the Corliss, Sumner Falls and Gannett coaches' people are in the waiting room when they come in.
 * The driver is at the wheel on the road and asleep at it in the bay; the kiosk's clerk keeps the kiosk.
 */
public final class LowryPeople {
    private LowryPeople(){}
    public static final int FIRST=317;
    public static final int WALT=0,ODILE=1,BENNY=2,RO=3,TRAN=4,DANIEL=5,RUDD=6,DENA=7,COPE=8,GIL=9,MARNIE=10,LYLE=11,ADA=12,DRIVER=13,CLERK=14,
        CORLISS_A=15,CORLISS_B=16,CORLISS_C=17,SUMNER_A=18,SUMNER_B=19,WALKER=20,GANNETT_A=21,GANNETT_B=22,GANNETT_C=23,GANNETT_D=24,CAST=25;
    private static final String[] SKINS={"walt","odile","benny","ro","tran","daniel","rudd","dena","cope","gil","marnie","lyle","ada","driver","clerk",
        "corliss_a","corliss_b","corliss_c","sumner_a","sumner_b","walker","gannett_a","gannett_b","gannett_c","gannett_d"};
    /** The camps, each named for the city its coach left from, and the people of none (the driver, the clerk). */
    public enum Camp{ASHBY,CORLISS,SUMNER_FALLS,GANNETT,NONE}
    private static final Camp[] CAMP={Camp.ASHBY,Camp.ASHBY,Camp.ASHBY,Camp.ASHBY,Camp.ASHBY,Camp.ASHBY,Camp.CORLISS,Camp.CORLISS,Camp.CORLISS,
        Camp.SUMNER_FALLS,Camp.SUMNER_FALLS,Camp.SUMNER_FALLS,Camp.GANNETT,Camp.NONE,Camp.NONE,Camp.CORLISS,Camp.CORLISS,Camp.CORLISS,
        Camp.SUMNER_FALLS,Camp.SUMNER_FALLS,Camp.GANNETT,Camp.GANNETT,Camp.GANNETT,Camp.GANNETT,Camp.GANNETT};

    /** Their own gestures (LiteraryActor.ownGestures): hands in the lap, asleep in the chair, at a pad or a letter, holding cards; and
     * standing. */
    public static final int SIT=0,DOZE=1,PAD=2,CARDS=3,STAND=4;
    public static boolean cast(int phase){return phase>=FIRST&&phase<FIRST+CAST;}
    public static String skin(int phase){return "lowry_"+SKINS[Math.max(0,Math.min(CAST-1,phase-FIRST))];}
    public static boolean is(LiteraryActor a){return a.role()==LiteraryActor.STRANGER&&cast(a.phase());}
    public static int who(LiteraryActor a){return a.phase()-FIRST;}
    public static Camp camp(int who){return who>=0&&who<CAST?CAMP[who]:Camp.NONE;}
    /** Daniel is a small boy; Lyle is fifteen. */
    public static double size(int phase){return phase==FIRST+DANIEL?.68:phase==FIRST+LYLE?.92:1;}
}
