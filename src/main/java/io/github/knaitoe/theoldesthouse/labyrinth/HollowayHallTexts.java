package io.github.knaitoe.theoldesthouse.labyrinth;

/** 0.4.820: what Holloway says in the corridors (HollowayHalls). Short, counted, and never turned away from you. */
public final class HollowayHallTexts {
    private HollowayHallTexts(){}
    public static final String HANDS="Stay where I can see your hands.";
    public static final String HANDS_AGAIN="Hands. Both of them. Empty.";
    public static final String HONEST="You. You left it all where it was. Hands where I can see them anyway.";
    public static final String THIEF="Put it back. You think I didn't see?";
    public static final String NOT_YOU="Not from you. Keep walking.";
    public static final String KEEP_BACK="Closer than that and I stop being polite.";
    public static final String LOWERED="All right. Listen.";
    public static final String GO_ON="That's what I counted. Go on.";
    public static final String WHY="Because otherwise I have to step over you on the way back. I counted the last one.";
    public static final String ALREADY="I told you once. I don't say things twice in here. The walls pick them up.";
    public static final String STRUCK="That's the only one you get.";
    public static final String SCRAPE="Furniture. Nobody lives in there to move it.";
    public static final String NOTHING="Nothing behind these I could count. That doesn't mean nothing.";
    public static final String FOLLOWED="Something has been keeping behind you. In the dark parts. It stops when you look at it, so look at it.";
    public static final String LAMP_MAN="The one with the lamp. Whatever he does for you, he'll want it back with interest.";
    public static final String LAMP_MAN_HURT="The one with the lamp. If he offers you his hand near an edge, don't take it.";
    // 0.4.824, design 7.2: his standing with each reader.
    public static final String TRUSTED="You again. Show me your hands and I'll talk.";
    public static final String WARY="I remember you. I count everything.";
    public static final String HOSTILE="Not you. Not again.";
    public static final String COMPANY="You walk with that one? Then you walk with what they did.";
    public static final String BEHIND="Don't come up behind me. Not down here.";
    public static final String FOLLOW="Stop following me.";
    public static final String QUIET="Quiet. You want them all here?";
    public static final String WOUND="This far down I don't wait to find out.";
    /** What his camp holds against a reader, when his own count holds nothing. */
    public static final String TOOK="You took from my camp.",RAN="You ran from me.";
    /** The worst thing on a reader's record, said to them. */
    public static String worst(HollowayStanding.Kind k){
        return switch(k){
            case STRUCK->"You hit me.";
            case SHOT->"You shot at me.";
            case CLOSE->"You came at me with your hands full.";
            case BEHIND->"You came up behind me.";
            case FOLLOWED->"You followed me.";
            case HEARD->"You made a racket with me standing right there.";
            case REFUSED->"You wouldn't show me your hands.";
            case COMPANY->"You keep bad company.";
            case SHOWN->"You showed me your hands.";
        };
    }
    private static final String[] COUNTS={"Four. Five. ...Four.","Six doors. There were six.","Sixteen. Wait. Start again.","That's two. That's two.","Same as yesterday. Same as yesterday."};
    static String count(int n){return COUNTS[Math.floorMod(n,COUNTS.length)];}
    /** One door, or several the same way, by what is behind it. */
    public static String door(String where,boolean several,HallWalkers.Danger d){return (several?"Not the doors ":"Not the door ")+where+". "+why(several,d);}
    /** 0.4.826: another the same way as the last he named, with something else behind it. */
    public static String other(String where,boolean several,HallWalkers.Danger d){return (several?"Not the others ":"Not the other door ")+where+", either. "+why(several,d);}
    private static String why(boolean several,HallWalkers.Danger d){
        return switch(d){
            case WATER->"Water behind "+(several?"them":"it")+". It came up to my chest last time, and I'm taller than you.";
            case FLOOR->"The floor's been taken up in there. Count your steps.";
            case CEILING->"The ceiling's coming down in there. Not all at once. That's worse.";
            case STEAM->"Pipes in there. Listen before they go.";
            case DARK->"No light in there that stays lit. Keep yours covered.";
            case FIRE->"Doors in there that shut on their own when it's hot.";
            case LINE->"A line's down in there. Don't touch anything that hums.";
            case WEATHER->"Weather in there. Indoors. Don't stand in the open.";
            case COUNT->"Something in there works on a count. I counted it. Count it yourself.";
        };
    }
}
