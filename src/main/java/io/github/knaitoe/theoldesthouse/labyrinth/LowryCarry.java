package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * 0.4.791, Until Evening, the camp, part 3 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-3.md): who of the reader's camp
 * is carried where, and by whom.
 * <ul>
 * <li>Leave, kept for each of the six: none, given or refused. Walt gives his on day 17 as he says it; the asking is part 5's.</li>
 * <li>Where a body goes: the boy always out to the cut; Walt always to the back room (he asked them to feed the boy with him); at stage
 * 4 anyone to the back room; at stage 3 anyone who gave their leave; everyone else out to the cut.</li>
 * <li>Who carries: the able, the living of the six who are not dying and are weak or better, never Walt (he is sick) nor the boy. The two
 * strongest by the lower of food and warmth carry an adult, the stronger at the feet, leading; one alone drags. The boy is carried in
 * his mother's arms, or Odile's if she is gone, or the strongest able's if both are.</li>
 * <li>0.4.794, part 5 (the owner: "If a group overpowers another, they could claim their dead as food"): from day 14 an adult of the six
 * other than Walt whom the six cannot carry between two is Corliss's. Cope and Dena carry it through the staff door to the break room,
 * Dena saying so, and the six never eat of it. A reader's hand on either of them as they go is put down hard, and the body goes on.</li>
 * </ul>
 */
public final class LowryCarry {
    private LowryCarry(){}
    /** Leave: never said, given, refused. */
    public static final int NONE=0,GIVEN=1,REFUSED=2;
    /** Ties in strength go to these first. */
    private static final int[] ORDER={LowryPeople.BENNY,LowryPeople.RO,LowryPeople.TRAN,LowryPeople.ODILE};

    /** Where one of the six's body goes, by the camp's stage and their leave. */
    public static int where(int who,int stage,int leave){
        if(who==LowryPeople.DANIEL)return LowryScenes.OUT;
        if(who==LowryPeople.WALT||stage>=4||stage>=3&&leave==GIVEN)return LowryScenes.WASHROOM;
        return LowryScenes.OUT;
    }
    static int where(UntilEvening.Run r,int who){return where(who,r.stage,leave(r,who));}
    static int leave(UntilEvening.Run r,int who){return who>=0&&who<LowryBox.SIX?r.leaves[who]:NONE;}

    /** How strong one of the six is: the lower of their food and their warmth. */
    static int strength(UntilEvening.Run r,int who){return Math.min(r.need[who],r.warmth[who]);}
    /** Whether one of the six can carry: living, not dying, not beaten down until the dawn (0.4.826), weak or better, and neither Walt nor
     * the boy. */
    static boolean able(UntilEvening.Run r,int who){
        if(who<0||who>=LowryBox.SIX||who==LowryPeople.WALT||who==LowryPeople.DANIEL)return false;
        if(LowryDeaths.gone(r,who)||r.dying.containsKey(who)||LowryBeat.down(r,who))return false;
        return LowryCamp.state(r.need[who],r.warmth[who])>=LowryCamp.WEAK;
    }
    /** The able other than {@code body}, strongest first, ties in {@link #ORDER}. */
    private static java.util.List<Integer> strongest(UntilEvening.Run r,int body){
        var out=new ArrayList<Integer>();for(int w:ORDER)if(w!=body&&able(r,w))out.add(w);
        out.sort(Comparator.comparingInt((Integer w)->-strength(r,w)));
        return out;
    }
    /** Who carries {@code body}: {feet, head} for two, {by} for one dragging or holding the boy, or none. */
    static int[] bearers(UntilEvening.Run r,int body){
        var able=strongest(r,body);
        if(body==LowryPeople.DANIEL){
            for(int w:new int[]{LowryPeople.TRAN,LowryPeople.ODILE})if(able(r,w)&&!LowryDeaths.gone(r,w))return new int[]{w};
            return able.isEmpty()?new int[0]:new int[]{able.get(0)};
        }
        if(able.size()>=2)return new int[]{able.get(0),able.get(1)};
        return able.isEmpty()?new int[0]:new int[]{able.get(0)};
    }

    /** How far into the waking day the camp carries its dead, in ticks. */
    public static final int CARRY_AT=300;
    /** The bodies of the six still in their seats and in no scene, oldest death first. */
    private static java.util.List<Integer> inSeats(UntilEvening.Run r){
        var out=new ArrayList<Integer>();
        for(int w=0;w<LowryBox.SIX;w++)if(r.bodies.contains(w)&&LowryDeaths.gone(r,w)&&(r.lies[w]&3)==LowryScenes.SEAT&&!LowryScenes.queued(r,w))out.add(w);
        out.sort(Comparator.comparingInt((Integer w)->r.gone.get(w)[0]));
        return out;
    }
    /** Whether this morning's carry is still to come: a waking day from day index 1 to the one before the last, not yet carried. */
    private static boolean owed(UntilEvening.Run r){return r.day>=1&&r.day<UntilEvening.LAST&&r.carried<r.day;}
    /** Whether the camp has a carry still to make today: owed, with a body in its seat to carry (UntilEvening.days waits for it). */
    static boolean due(UntilEvening.Run r){return owed(r)&&(!inSeats(r).isEmpty()||!theirs(r).isEmpty());}

    /** 0.4.791: the other camps' dead the morning carry takes, slumped in their seats and in no scene: Ruth, from day 10; Gil, if he died
     * at the dawn into day 14. */
    private static java.util.List<Integer> theirs(UntilEvening.Run r){
        var out=new ArrayList<Integer>();
        for(int w:new int[]{LowryPeople.GANNETT_B,LowryPeople.GIL})
            if(LowryDeaths.gone(r,w)&&LowryScenes.shown(w,r.day)&&!LowryScenes.moved(r,w)&&!LowryScenes.queued(r,w))out.add(w);
        return out;
    }
    /** 0.4.791: who carries one of the other camps' dead, {feet, head}, the first two living and not beaten down (0.4.826): Ruth by a
     * Gannett man at her feet, leading, and Ada at her head; Gil by Cope and Dena of Corliss; Ada by Gannett's men. */
    static int[] theirBearers(UntilEvening.Run r,int body){
        int[] order=switch(body){
            case LowryPeople.GANNETT_B->new int[]{LowryPeople.GANNETT_C,LowryPeople.ADA,LowryPeople.GANNETT_D,LowryPeople.GANNETT_A};
            // Gil is not carried by his own: Corliss take him through the staff door, Cope at his feet and Dena at his head.
            case LowryPeople.GIL->new int[]{LowryPeople.COPE,LowryPeople.DENA,LowryPeople.RUDD,LowryPeople.CORLISS_A};
            case LowryPeople.ADA->new int[]{LowryPeople.GANNETT_C,LowryPeople.GANNETT_D,LowryPeople.GANNETT_A};
            default->new int[0];
        };
        var out=new ArrayList<Integer>();for(int w:order)if(out.size()<2&&!LowryDeaths.gone(r,w)&&!LowryBeat.down(r,w))out.add(w);
        return out.stream().mapToInt(Integer::intValue).toArray();
    }
    /** One of the other camps' dead carried to their place by their own, or dragged by one; with none of their own left, simply there. */
    static void carryTheirs(UntilEvening.Run r,int w){
        int to=LowryScenes.placeOf(w);int[] by=theirBearers(r,w);
        // Gil's people go after him as far as the staff door, reaching.
        int[] after=w==LowryPeople.GIL?new int[]{LowryPeople.MARNIE,LowryPeople.LYLE}:new int[0];
        boolean queued=by.length>=2?LowryScenes.queue(r,LowryScenes.Kind.CARRY,w,by[1],by[0],to,after):by.length==1&&LowryScenes.queue(r,LowryScenes.Kind.DRAG,w,by[0],-1,to,after);
        if(!queued)r.moved|=1L<<w;
    }
    /**
     * Once a waking day, from day index 1 to the one before the last, {@link #CARRY_AT} into it: each of the six whose body lies in its
     * seat, oldest death first, is carried where the stage and their leave say, by whoever is able: the boy in someone's arms, an adult
     * by two, or dragged by one. With nobody able, the body stays, to be tried again the next morning. One who dies after it lies in their
     * seat until then. 0.4.791: then the other camps' dead the story carries in the morning, by their own.
     */
    static void morning(ServerLevel l,UntilEvening.Run r){
        if(!owed(r)||r.nightAt>=0||r.dayT()<CARRY_AT)return;
        r.carried=r.day;
        for(int w:inSeats(r)){
            int to=where(r,w);int[] by=bearers(r,w);
            if(claims(r,w,by)){if(LowryScenes.queue(r,LowryScenes.Kind.CARRY,w,LowryPeople.DENA,LowryPeople.COPE,LowryScenes.BREAK))say(l,r,LowryPeople.DENA,LowryTexts.CLAIM);continue;}
            if(w==LowryPeople.DANIEL&&by.length==1)LowryScenes.queue(r,LowryScenes.Kind.CRADLE,w,by[0],-1,to);
            else if(by.length>=2)LowryScenes.queue(r,LowryScenes.Kind.CARRY,w,by[1],by[0],to);
            else if(by.length==1)LowryScenes.queue(r,LowryScenes.Kind.DRAG,w,by[0],-1,to);
        }
        for(int w:theirs(r))carryTheirs(r,w);
        UntilEvening.save(l,r);
    }

    /** 0.4.794: the first day index Corliss claim the six's dead: day 14, the staff door broken in. */
    public static final int CLAIM_FROM=LowryStaff.BROKEN_ON;
    private static boolean upright(UntilEvening.Run r,int w){return !LowryDeaths.gone(r,w)&&!r.dying.containsKey(w);}
    /** Whether Corliss take one of the six's body this morning: from {@link #CLAIM_FROM} to the day before the last, an adult other than
     * Walt (his body is the last day's), fewer than two of the six able to carry it, and Cope and Dena both on their feet. */
    static boolean claims(UntilEvening.Run r,int w,int[] by){
        return r.day>=CLAIM_FROM&&r.day<UntilEvening.LAST&&w!=LowryPeople.DANIEL&&w!=LowryPeople.WALT&&by.length<2
            &&upright(r,LowryPeople.COPE)&&upright(r,LowryPeople.DENA);
    }
    /** A reader's hand on Cope or Dena while they take one of the six's body: put down hard (three blows, knocked back, the food bar down by
     * LowryBeat.BEATEN_DOWN, never below one), told so; own {@code StoodCorliss} counts it. The carry goes on. */
    static boolean hand(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own){
        int who=LowryPeople.who(a);
        if(r.nightAt>=0||who!=LowryPeople.COPE&&who!=LowryPeople.DENA||!LowryScenes.claiming(r,who)||!r.committed.contains(p.getUUID()))return false;
        own.putInt("StoodCorliss",own.getInt("StoodCorliss")+1);
        var l=p.serverLevel();for(int i=0;i<3;i++)r.blows.add(new long[]{r.now+i*9,p.blockPosition().asLong()});LowryBox.blows(l,r);
        p.knockback(.6,a.getX()-p.getX(),a.getZ()-p.getZ());p.hurtMarked=true;
        int g=LowryHunger.gauge(p);if(g>1)LowryHunger.gauge(p,Math.max(1,g-LowryBeat.BEATEN_DOWN));
        var line=LowryTexts.CLAIM_OFF;a.sayTo(p,LowryTexts.NAMES[who],line);a.speaks(line);
        p.displayClientMessage(Component.literal(LowryTexts.CLAIM_BEATEN),true);
        UntilEvening.save(l,r);return true;
    }
    private static void say(ServerLevel l,UntilEvening.Run r,int who,String line){
        var a=LowryPeople.find(l,r.base,who);if(a!=null&&LowryPeople.heard(l,r.base,a)){a.say(LowryTexts.NAMES[who],line);a.speaks(line);}
    }

    /** How far into day 17 Gannett's carry Ada to their corner, in ticks. */
    public static final int ADA_CARRY_AT=4200;
    /** 0.4.791: on day 17, from {@link #ADA_CARRY_AT}, Ada dead and still in her chair is carried to Gannett's corner. */
    static void ada(UntilEvening.Run r){
        int w=LowryPeople.ADA;
        if(LowryDeaths.gone(r,w)&&LowryDeaths.cause(r,w)==LowryDeaths.SICK&&LowryScenes.shown(w,r.day)&&!LowryScenes.moved(r,w)&&!LowryScenes.queued(r,w))carryTheirs(r,w);
    }
    /** 0.4.791: as the night of day 17 comes, after the scenes are finished: Ada dies if she has not, and lies in her corner by the dawn. */
    static void night(UntilEvening.Run r){
        if(r.day!=LowryLetter.ON)return;
        LowryDeaths.ada(r);
        int w=LowryPeople.ADA;if(LowryDeaths.gone(r,w)&&!LowryScenes.queued(r,w))r.moved|=1L<<w;
    }

    /** For tests: one of the six's leave set. */
    public static void leave(BlockPos b,int who,int value){var r=UntilEvening.run(b);if(r!=null&&who>=0&&who<LowryBox.SIX)r.leaves[who]=Math.max(NONE,Math.min(REFUSED,value));}
    /** For tests: one of the six's leave, or -1 if the copy is not running. */
    public static int leave(BlockPos b,int who){var r=UntilEvening.run(b);return r==null?-1:leave(r,who);}
    /** For tests: where one of the six's body would go now. */
    public static int where(BlockPos b,int who){var r=UntilEvening.run(b);return r==null?-1:where(r,who);}
    /** For tests: whether one of the six's body is Corliss's, laid in the break room. */
    public static boolean claimed(BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&who>=0&&who<LowryBox.SIX&&LowryDeaths.gone(r,who)&&(r.lies[who]&3)==LowryScenes.BREAK;}
    /** For tests: who would carry one of the six's body now. */
    public static int[] bearers(BlockPos b,int body){var r=UntilEvening.run(b);return r==null?new int[0]:bearers(r,body);}
}
