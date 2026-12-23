package io.github.knaitoe.theoldesthouse.labyrinth;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): archery without a world: what each ring of the face counts, and how a match between two is scored. They
 * loose one arrow each in turn, three to an end and three ends to a match, and the higher total has it. Level at the end, they loose one more
 * each, and the nearer to the middle has it.
 */
public final class ArcheryGame {
    public static final int ENDS=3,ARROWS=3,ALL=ENDS*ARROWS;
    /** The face's rings from the middle out, as far as each reaches in pixels, and what the camp counts for them. */
    public enum Ring{
        GOLD("Gold",9,1.6),RED("Red",7,3.2),BLUE("Blue",5,4.8),BLACK("Black",3,6.4),WHITE("White",1,8),MISS("Wide",0,Double.POSITIVE_INFINITY);
        public final String called;public final int counts;final double reach;
        Ring(String called,int counts,double reach){this.called=called;this.counts=counts;this.reach=reach;}
        /** What is said of an arrow outside a match. */
        String line(){return this==MISS?"Wide.":called+", "+counts+".";}
    }
    /** The ring a place on the face is in, in pixels from its middle: that of the pixel an arrow stands in, as it is painted. */
    public static Ring ring(double x,double y){
        double d=Math.hypot(Math.floor(x)+.5,Math.floor(y)+.5);for(var r:Ring.values())if(d<=r.reach)return r;return Ring.MISS;
    }

    /** Who looses first. */
    public final int first;
    public final int[] total=new int[2],shot=new int[2];
    private final double[] near=new double[2];
    public int winner=-1;
    public ArcheryGame(int first){this.first=first;}
    /** Whose arrow it is. */
    public int turn(){return (first+shot[0]+shot[1])%2;}
    /** True once both have loosed all their arrows and are level. */
    public boolean level(){return winner<0&&shot[0]>=ALL&&shot[1]>=ALL&&total[0]==total[1];}
    /** Which arrow of the end is next, counting both archers', from 0. */
    public int next(){int n=shot[0]+shot[1];return n<2*ALL?n%(2*ARROWS):(n-2*ALL)%2;}
    public boolean begun(){return shot[0]+shot[1]>0;}
    /** The arrow of whoever's turn it is, with how far from the middle it struck (nothing nearer than a miss, however far). */
    public void arrow(Ring ring,double distance){
        if(winner>=0)return;int who=turn();boolean extra=level();
        shot[who]++;near[who]=ring==Ring.MISS?Double.POSITIVE_INFINITY:distance;
        if(!extra)total[who]+=ring.counts;
        if(shot[0]!=shot[1]||shot[0]<ALL)return;
        if(extra){if(near[0]!=near[1])winner=near[0]<near[1]?0:1;}
        else if(total[0]!=total[1])winner=total[0]>total[1]?0:1;
    }
}
