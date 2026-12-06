package io.github.knaitoe.theoldesthouse.labyrinth;

/**
 * 0.4.770, Until Evening (docs/UNTIL_EVENING_0_4_770.md): the night coach's timeline, shared by the server, which moves the readers from
 * coach to coach, and the client, which draws the road going by. Nothing here reads the world.
 * <p>
 * Five legs. The drive to the kiosk (R, two minutes, slowing over its last ten seconds); the stop at the kiosk (K: the door opens five
 * seconds in, and shuts once the stop has gone on twenty seconds and every reader is aboard; the coach leaves five seconds after); the
 * drive to Lowry (R, a minute, pulling away and slowing over ten seconds at each end); the bay (B, until the bus out on day 19, 0.4.777:
 * once its door shuts behind every reader the coach leaves two seconds after, as at the kiosk); the road out (R, pulling away over ten
 * seconds and then at speed, by day, until the door opens on the hall). The snow closes in white over the last three seconds of each drive
 * and of each stop, which is when the readers are moved from one coach to the next, and clears over four seconds after.
 */
public final class LowryRide {
    private LowryRide(){}
    /** The legs, and the coach each is ridden in: R on the road, K at the kiosk, B in the bay. */
    public enum Leg{TO_KIOSK('R'),AT_KIOSK('K'),TO_LOWRY('R'),AT_BAY('B'),OUT('R');
        private final char coach;Leg(char c){coach=c;}
        public char coach(){return coach;}
        /** The leg after this one; the road out has none. */
        public Leg next(){return this==OUT?OUT:values()[ordinal()+1];}
    }
    public static final int TO_KIOSK_TICKS=2400,TO_LOWRY_TICKS=1200,WHITEOUT_TICKS=60,CLEAR_TICKS=80,KIOSK_MIN_TICKS=400,DOOR_OPENS_AT=100,LEAVE_AFTER_DOOR_SHUT=40;
    /** How long the coach takes to slow to a stop or pull away to speed. */
    static final int EASE_TICKS=200;
    /** Blocks per tick on the open road. */
    public static final double CRUISE=0.6;

    private static double smooth(double x){x=Math.max(0,Math.min(1,x));return x*x*(3-2*x);}
    private static double clamp(double x){return Math.max(0,Math.min(1,x));}

    /** How fast the coach goes {@code t} ticks into a leg, in blocks per tick. */
    public static double speed(Leg leg,int t){
        if(t<0)return 0;
        return switch(leg){
            case TO_KIOSK->t>=TO_KIOSK_TICKS?0:t<TO_KIOSK_TICKS-EASE_TICKS?CRUISE:CRUISE*(1-smooth((t-(TO_KIOSK_TICKS-EASE_TICKS))/(double)EASE_TICKS));
            case TO_LOWRY->t>=TO_LOWRY_TICKS?0:t<EASE_TICKS?CRUISE*smooth(t/(double)EASE_TICKS):t>TO_LOWRY_TICKS-EASE_TICKS?CRUISE*(1-smooth((t-(TO_LOWRY_TICKS-EASE_TICKS))/(double)EASE_TICKS)):CRUISE;
            case OUT->t<EASE_TICKS?CRUISE*smooth(t/(double)EASE_TICKS):CRUISE;
            case AT_KIOSK,AT_BAY->0;
        };
    }

    /** How far the coach has gone {@code t} ticks into a leg: the sum of its speed over every tick before. */
    public static double distance(Leg leg,int t){
        int end=Math.min(t,leg==Leg.TO_KIOSK?TO_KIOSK_TICKS:leg==Leg.TO_LOWRY?TO_LOWRY_TICKS:leg==Leg.OUT?EASE_TICKS:0);double sum=0;
        for(int i=0;i<end;i++)sum+=speed(leg,i);
        // 0.4.777: the road out goes on at speed, however long.
        if(leg==Leg.OUT&&t>EASE_TICKS)sum+=(t-EASE_TICKS)*CRUISE;
        return sum;
    }

    /** How white the snow is, 0 clear to 1 nothing else, {@code t} ticks into a leg; {@code sinceDoorShut} is how long K's door (or, on
     * day 19, B's) has been shut, or -1 while it is open or has not been shut. */
    public static double whiteout(Leg leg,int t,int sinceDoorShut){
        double clearing=1-clamp(t/(double)CLEAR_TICKS);
        return switch(leg){
            case TO_KIOSK->clamp((t-(TO_KIOSK_TICKS-WHITEOUT_TICKS))/(double)WHITEOUT_TICKS);
            case TO_LOWRY->Math.max(clearing,clamp((t-(TO_LOWRY_TICKS-WHITEOUT_TICKS))/(double)WHITEOUT_TICKS));
            case AT_KIOSK->Math.max(clearing,sinceDoorShut<0?0:clamp((sinceDoorShut-LEAVE_AFTER_DOOR_SHUT)/(double)WHITEOUT_TICKS));
            case AT_BAY->Math.max(clearing,sinceDoorShut<0?0:clamp((sinceDoorShut-LEAVE_AFTER_DOOR_SHUT)/(double)WHITEOUT_TICKS));
            case OUT->clearing;
        };
    }

    /** Whether a leg is over: the drives on time, the kiosk stop once the white-out after the door has shut is full, the bay never. */
    public static boolean ends(Leg leg,int t,int sinceDoorShut){
        return switch(leg){
            case TO_KIOSK->t>=TO_KIOSK_TICKS;
            case TO_LOWRY->t>=TO_LOWRY_TICKS;
            case AT_KIOSK->sinceDoorShut>=LEAVE_AFTER_DOOR_SHUT+WHITEOUT_TICKS;
            case AT_BAY->sinceDoorShut>=LEAVE_AFTER_DOOR_SHUT+WHITEOUT_TICKS;
            case OUT->false;
        };
    }
}
