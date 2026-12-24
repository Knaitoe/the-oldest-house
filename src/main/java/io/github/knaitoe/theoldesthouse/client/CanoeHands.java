package io.github.knaitoe.theoldesthouse.client;

/**
 * 0.4.830: the reader's own hands on the lake house's culvert, held in the world. A stroke closes one hand on its wall ahead of the reader;
 * it stays where it closed while the hull goes by, lets go once it has fallen behind or the stroke is over, and comes forward again, low
 * and in off the wall, while the other hand pushes. With nobody pushing, both rest at the reader's sides, under the view. Each place is
 * given from the reader's eye: how far ahead along the culvert, how far out to that hand's own side, and how far up (blocks). Plain
 * arithmetic, so it can be checked outside the game, as TetherHands is; CanoePushClient feeds it each tick and draws it each frame.
 */
public final class CanoeHands {
    /** How far ahead a hand closes on its wall; and pushing back out, when it is then left ahead. */
    public static final double AHEAD=1.3,BACK_AHEAD=.55;
    /** A hand lets go when it is no farther ahead than this, or, pushing back, this far ahead. */
    public static final double BEHIND=.1,LEFT_AHEAD=1.6;
    /** How far under the eye a hand meets the wall, and how far in from the wall's face it is drawn (half its own thickness, or so). */
    public static final double DOWN=.24,OFF=.08;
    /** Where a hand is brought to for its own stroke while the other pushes, and where both rest. */
    private static final double[] READY={1.05,.62,-.5},REST={.5,.45,-.95};
    /** How much of its way a hand goes in a tick: closing on the wall, coming forward again, going to rest. */
    private static final double CLOSE=.6,FORWARD=.35,DOWN_AGAIN=.2;
    /** How long after the last stroke (ticks) the hands go on waiting for another. */
    private static final int WAIT=12;

    private final double[][] at={REST.clone(),REST.clone()},was={REST.clone(),REST.clone()};
    /** Where along the culvert each hand (0 left, 1 right) is on its wall, or NaN; whether it pushes back; whether it is only now closing. */
    private final double[] grip={Double.NaN,Double.NaN};
    private final boolean[] back=new boolean[2],closing=new boolean[2];
    private int last,lastAge=Integer.MAX_VALUE,idle=WAIT;

    private static int index(int side){return side<0?0:1;}
    /**
     * Every tick, after the canoe's own: the reader's eye is at {@code body} along the culvert, the walls are {@code left} and
     * {@code right} of it, and the stroke under way is {@code side}'s (-1 left, 1 right, 0 none), {@code age} ticks old, along the culvert
     * or back out.
     */
    public void tick(double body,double left,double right,int side,boolean backward,int age){
        if(side!=0&&(side!=last||age<lastAge)){
            int i=index(side);grip[i]=body+(backward?BACK_AHEAD:AHEAD);back[i]=backward;closing[i]=true;grip[1-i]=Double.NaN;
        }
        if(side!=0)last=side;
        lastAge=side==0?Integer.MAX_VALUE:age;idle=side==0?Math.min(WAIT,idle+1):0;
        for(int i=0;i<2;i++){
            double ahead=grip[i]-body;if(side==0||(back[i]?ahead>LEFT_AHEAD:ahead<BEHIND))grip[i]=Double.NaN;
            boolean on=!Double.isNaN(grip[i]);
            double[] to=on?new double[]{ahead,(i==0?left:right)-OFF,-DOWN}:idle<WAIT?READY:REST;
            double part=on?closing[i]?CLOSE:1:idle<WAIT?FORWARD:DOWN_AGAIN;closing[i]=false;
            for(int k=0;k<3;k++){was[i][k]=at[i][k];at[i][k]+=(to[k]-at[i][k])*part;}
        }
    }
    /** Out of the culvert, or out of the canoe: both hands are at rest at once, out of the view. */
    public void rest(){
        for(int i=0;i<2;i++){grip[i]=Double.NaN;closing[i]=false;at[i]=REST.clone();was[i]=REST.clone();}
        last=0;lastAge=Integer.MAX_VALUE;idle=WAIT;
    }
    /** Where a hand (-1 left, 1 right) is this frame, from the eye: ahead, out to its side, up. */
    public double[] at(int side,float partial){
        int i=index(side);var p=new double[3];for(int k=0;k<3;k++)p[k]=was[i][k]+(at[i][k]-was[i][k])*partial;return p;
    }
    /** How nearly a hand is out at a wall that is {@code wall} away, 0 to 1: its palm turns to the wall as it comes to it. */
    public static double flat(double out,double wall){double t=Math.max(0,Math.min(1,(out-READY[1])/Math.max(.05,wall-OFF-READY[1])));return t*t*(3-2*t);}
}
