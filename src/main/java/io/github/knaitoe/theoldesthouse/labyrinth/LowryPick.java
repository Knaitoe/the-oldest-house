package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;

/**
 * 0.4.794, Until Evening, the camp, part 5 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-5.md): a living one.
 * <ul>
 * <li>At stage 4, once a day toward evening ({@link #PICK_AT}), with no meal under way, the camp settles on one of its own: the thief seen
 * today (LowryTheft), else, of the six failing, the one the rest think least of (LowryBeat.among, summed). Never the boy, nor Benny, nor
 * Walt before the night after day 17 (LowryDeaths.WALT_ON); never one dying, or already in a beating.</li>
 * <li>Those who do it are the able of Benny, Ro and Mrs. Tran (LowryCarry.able), other than the one settled on; Mrs. Tran only while the
 * boy lives. With none of them able, nobody is settled on that day.</li>
 * <li>Benny asks, or the strongest of them: "It has to be somebody. It's going to be you." The one asked answers by the leave they gave
 * before, else as they would the camp (LowryLeave.answer), and that answer is kept. Given, they are held still on the floor by Ro, or the
 * strongest of the others (LowryBeat.held). Refused, or never said, they are held down by two and struck with a slat by the third, Benny
 * first, then Ro, then Mrs. Tran (LowryBeat.pinned).</li>
 * <li>Seen, it is played out where they fall in front of their seat; unseen, it simply happens. A stand by readers the camp thinks well
 * enough of stops it, as it stops any beating of the six; either way the day's choice is made, and nobody else is settled on that day.</li>
 * </ul>
 */
public final class LowryPick {
    private LowryPick(){}
    /** The stage at which the camp settles on a living one; the day time it does, toward evening. */
    public static final int FROM_STAGE=4,PICK_AT=5400;
    /** Those who do it, in the order they strike: the first able strikes, the rest hold. */
    private static final int[] KILLERS={LowryPeople.BENNY,LowryPeople.RO,LowryPeople.TRAN};

    /** Whether one of the six may be settled on today. */
    static boolean pickable(UntilEvening.Run r,int w){
        if(w<0||w>=LowryBox.SIX||w==LowryPeople.DANIEL||w==LowryPeople.BENNY)return false;
        if(w==LowryPeople.WALT&&r.day<LowryDeaths.WALT_ON)return false;
        if(LowryDeaths.gone(r,w)||r.dying.containsKey(w))return false;
        for(var s:r.beatings)if(s.victim==w)return false;
        return true;
    }
    /** Who would be settled on now, or -1: the thief seen today, else the failing one the rest think least of (cast order between equals). */
    static int choose(UntilEvening.Run r){
        if(r.caughtDay==r.day&&pickable(r,r.caught))return r.caught;
        int best=-1,least=Integer.MAX_VALUE;
        for(int w=0;w<LowryBox.SIX;w++){
            if(!pickable(r,w)||LowryCamp.state(r.need[w],r.warmth[w])>LowryCamp.FAILING)continue;
            int sum=0;for(int o=0;o<LowryBox.SIX;o++)if(o!=w&&!LowryDeaths.gone(r,o))sum+=r.among[o][w];
            if(sum<least){least=sum;best=w;}
        }
        return best;
    }
    /** Those who would do it to {@code w}, in striking order: the able of Benny, Ro and Mrs. Tran but {@code w}; Mrs. Tran only while the
     * boy lives; none in another beating. */
    static int[] killers(UntilEvening.Run r,int w){
        var out=new ArrayList<Integer>();
        for(int k:KILLERS){
            if(k==w||!LowryCarry.able(r,k)||LowryBeat.busy(r,k))continue;
            if(k==LowryPeople.TRAN&&LowryDeaths.gone(r,LowryPeople.DANIEL))continue;
            out.add(k);
        }
        return out.stream().mapToInt(Integer::intValue).toArray();
    }

    /** Each tick: at stage {@link #FROM_STAGE}, in the waking day, once a day from {@link #PICK_AT} (or at once, asked for by a test), with
     * no meal under way, the day's choice. */
    static void tick(ServerLevel l,UntilEvening.Run r){
        if(!r.bayDown||r.nightAt>=0||r.dayT()>=UntilEvening.DAY_LENGTH)return;
        if(r.pickDay>=r.day){r.pickNow=false;return;}
        if(r.stage<FROM_STAGE||!r.pickNow&&r.dayT()<PICK_AT||LowryMeal.underWay(r))return;
        r.pickDay=r.day;r.pickNow=false;r.picked=-1;
        int w=choose(r);var by=w<0?new int[0]:killers(r,w);
        if(w>=0&&by.length>0){
            int said=LowryCarry.leave(r,w);
            if(said==LowryCarry.NONE){said=LowryLeave.answer(r,w,null);if(said!=LowryCarry.NONE){r.leaves[w]=said;r.asked|=1<<w;}}
            boolean queued;
            if(said==LowryCarry.GIVEN){
                // Ro holds them if he can; else the strongest of the others.
                int holder=-1;for(int k:by)if(k==LowryPeople.RO)holder=k;
                if(holder<0){holder=by[0];for(int k:by)if(LowryCarry.strength(r,k)>LowryCarry.strength(r,holder))holder=k;}
                queued=LowryBeat.held(r,w,holder);
            }else queued=LowryBeat.pinned(r,w,by[0],java.util.Arrays.copyOfRange(by,1,by.length));
            if(queued){
                r.picked=w;
                say(l,r,by[0],LowryTexts.PICK_ASK);say(l,r,w,said==LowryCarry.GIVEN?LowryTexts.PICK_GIVEN:LowryTexts.PICK_NO);
            }
        }
        UntilEvening.save(l,r);
    }
    private static void say(ServerLevel l,UntilEvening.Run r,int who,String line){
        var a=LowryPeople.find(l,r.base,who);if(a!=null&&LowryPeople.heard(l,r.base,a)){a.say(LowryTexts.NAMES[who],line);a.speaks(line);}
    }

    static void save(UntilEvening.Run r,CompoundTag t){
        t.putInt("PickDay",r.pickDay);t.putInt("Picked",r.picked);t.putInt("Caught",r.caught);t.putInt("CaughtDay",r.caughtDay);
    }
    /** A stay saved before 0.4.794 has settled on nobody and caught nobody. */
    static void restore(UntilEvening.Run r,CompoundTag t){
        r.pickDay=t.contains("PickDay")?t.getInt("PickDay"):-1;r.picked=t.contains("Picked")?Math.max(-1,Math.min(LowryBox.SIX-1,t.getInt("Picked"))):-1;
        r.caught=t.contains("Caught")?Math.max(-1,Math.min(LowryBox.SIX-1,t.getInt("Caught"))):-1;r.caughtDay=t.contains("CaughtDay")?t.getInt("CaughtDay"):-1;
        r.pickNow=false;
    }

    // ------------------------------------------------------------------------------------------------ for tests
    /** The one settled on today, or -1. */
    public static int picked(BlockPos b){var r=UntilEvening.run(b);return r==null||r.pickDay<r.day?-1:r.picked;}
    /** Whether the day's choice has been made. */
    public static boolean settled(BlockPos b){var r=UntilEvening.run(b);return r!=null&&r.pickDay>=r.day;}
    /** The day's choice made at once, not waiting for {@link #PICK_AT}. */
    public static void now(BlockPos b){var r=UntilEvening.run(b);if(r!=null)r.pickNow=true;}
    /** One of the six seen stealing today. */
    public static void caught(BlockPos b,int who){var r=UntilEvening.run(b);if(r!=null&&who>=0&&who<LowryBox.SIX){r.caught=who;r.caughtDay=r.day;}}
    /** What one of the six thinks of another, set outright. */
    public static void think(BlockPos b,int from,int to,int v){
        var r=UntilEvening.run(b);if(r!=null&&from>=0&&from<LowryBox.SIX&&to>=0&&to<LowryBox.SIX&&from!=to)r.among[from][to]=LowryCamp.regard(0,v);
    }
}
