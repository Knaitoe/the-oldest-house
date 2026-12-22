package io.github.knaitoe.theoldesthouse.client;

/**
 * 0.4.787, the owner: "I really need you to find a way to improve the first person arm animations, for both the dance in the
 * personhood vignette and the moonwalk in tether." The reader's hands on Tether's rail, held in the world. Each closes on the bar at
 * a point along it and stays there while the body comes on past it; in a reach the hand furthest behind lets go, comes up off the bar
 * and forward, and closes on it again ahead of the body, so the hands go over each other along the rail. Away from the rail they hang
 * at the reader's sides. Positions along the rail (world z) and the reach's part (0 to 1): plain arithmetic, so it can be checked
 * outside the game. TetherClient feeds it each tick and asks each frame where each hand is.
 */
public final class TetherHands {
    /** How far ahead of the body along the rail a hand closes at the end of a reach (blocks): about as far as an arm goes. */
    public static final double AHEAD=.7;
    /** How high a hand comes up off the bar midway through a reach (blocks): to the chest, where it is seen looking along the hull;
     * and how far in toward the body, so that it comes up over the walkway and not out over the drop. */
    public static final double LIFT=.65,IN=.35;
    /** Farther than this from the rail across (blocks), the hands let go of it; farther than ALONG along it from the body, a hand lets go. */
    public static final double ACROSS=1.15,ALONG=1.9;
    /** Of the way to holding the rail, or to letting go, each tick. */
    public static final float CLOSE=.25F;
    /** The part of a reach the moving hand takes to close on the rail again (it holds for the rest, as the body comes on), and the part
     * it takes to get as far along as it closes: it goes out ahead first, high, and comes down on to the bar after. */
    public static final float ARRIVE=.8F,OUT=.6F;
    /** Where a hand closes when it takes hold of the rail without a reach (the reader came to it, or stopped beside it): along from the
     * body, the hand on the rail's side and the other, further on. */
    public static final double NEAR_HAND=.2,FAR_HAND=.7;

    /** Where each hand (0 left, 1 right) holds along the rail, or NaN. */
    public final double[] grip={Double.NaN,Double.NaN};
    /** The hand in a reach (0 or 1), or -1; where it let go (NaN: from the reader's side) and where it closes. */
    public int moving=-1;double from=Double.NaN,to;
    /** How much of the reach is done, after this tick and the last. */
    float phase=1,phaseO=1;
    /** How far each hand has come to the rail (1) or back to the reader's side (0), after this tick and the last. */
    public final float[] hold=new float[2],holdO=new float[2];
    /** The side (-1 left, 1 right) that moved last, so two hands with no hold take turns. */
    private int last=1;

    public static int index(int side){return side<0?0:1;}
    void clear(){grip[0]=grip[1]=Double.NaN;moving=-1;from=Double.NaN;phase=phaseO=1;hold[0]=hold[1]=holdO[0]=holdO[1]=0;}

    /** A reach begins, the body at {@code body} along the rail, going {@code way} (1 or -1); {@code reach}: how far the body goes in it.
     * The hand furthest behind (one holding nothing before one that holds) moves; returns its side, -1 left or 1 right. */
    public int begin(double body,int way,double reach){
        settle();
        double l=grip[0],r=grip[1];int m;
        if(Double.isNaN(l)&&Double.isNaN(r))m=last<0?1:0;
        else if(Double.isNaN(l))m=0;
        else if(Double.isNaN(r))m=1;
        else m=(l-r)*way<0?0:1;
        last=m==0?-1:1;
        moving=m;from=grip[m];grip[m]=Double.NaN;to=body+way*(reach+AHEAD);phase=phaseO=0;
        return last;
    }
    /** After a step of the reach: {@code part} of it done (0 to 1). */
    public void advance(float part){phaseO=phase;phase=part;}
    /**
     * Every tick, after any step: whether the hands can reach the rail ({@code reachable}), where the body is along it, which way the
     * reader faces along it ({@code facing}: 1 or -1) and which hand is on the rail's side ({@code railSide}: -1 left, 1 right). A
     * tick with no step closes a finished reach's hand; a hand too far along lets go; one holding nothing beside a rail in reach takes
     * hold of it.
     */
    public void tick(boolean stepped,boolean reachable,double body,int facing,int railSide){
        if(!stepped){phaseO=phase;if(phase>=1)settle();}
        for(int i=0;i<2;i++){
            holdO[i]=hold[i];
            if(!Double.isNaN(grip[i])&&Math.abs(grip[i]-body)>ALONG)grip[i]=Double.NaN;
            if(reachable&&moving<0&&Double.isNaN(grip[i]))grip[i]=body+facing*(index(railSide)==i?NEAR_HAND:FAR_HAND);
            boolean on=reachable&&(moving==i||!Double.isNaN(grip[i]));
            hold[i]=on?Math.min(1,hold[i]+CLOSE):Math.max(0,hold[i]-CLOSE);
            if(hold[i]==0&&moving!=i)grip[i]=Double.NaN;
        }
    }
    /** Whether both hands have let go of the rail and hang at the reader's sides. */
    public boolean free(){return hold[0]==0&&hold[1]==0&&holdO[0]==0&&holdO[1]==0;}
    private void settle(){if(moving>=0){grip[moving]=to;moving=-1;}phase=phaseO=1;}
    private static double lerp(float t,double a,double b){return a+(b-a)*t;}
    private static double smooth(double t){return t*t*(3-2*t);}
    /** How far up off the bar the hand on {@code side} is this frame, 0 to 1: 0 holding, 1 at the top of a reach. */
    public double lift(int side,float partial){
        if(moving!=index(side))return 0;
        double t=Math.min(1,lerp(partial,phaseO,phase)/ARRIVE);return Math.sin(Math.PI*smooth(t));
    }
    /**
     * Where the hand on {@code side} is this frame (world x, y, z): {@code rest} is where it hangs at the reader's side, the rail's bar
     * runs along z at ({@code railX}, {@code railY}), and {@code in} (1 or -1) is the way along x from the rail toward the body.
     */
    public double[] at(int side,float partial,double[] rest,double railX,double railY,int in){
        int i=index(side);double[] p;
        if(moving==i){
            double t=lerp(partial,phaseO,phase),e=smooth(Math.min(1,t/ARRIVE)),along=smooth(Math.min(1,t/OUT)),arc=Math.sin(Math.PI*e);
            boolean fromSide=Double.isNaN(from);double sx=fromSide?rest[0]:railX,sy=fromSide?rest[1]:railY,sz=fromSide?rest[2]:from;
            p=new double[]{sx+(railX-sx)*e+in*IN*arc,sy+(railY-sy)*e+LIFT*arc,sz+(to-sz)*along};
        }else if(!Double.isNaN(grip[i]))p=new double[]{railX,railY,grip[i]};
        else return rest;
        double w=smooth(lerp(partial,holdO[i],hold[i]));
        return new double[]{rest[0]+(p[0]-rest[0])*w,rest[1]+(p[1]-rest[1])*w,rest[2]+(p[2]-rest[2])*w};
    }
    @Override public String toString(){return String.format(java.util.Locale.ROOT,"grips %.2f %.2f moving %d from %.2f to %.2f phase %.3f hold %.2f %.2f",grip[0],grip[1],moving,from,to,phase,hold[0],hold[1]);}
}
