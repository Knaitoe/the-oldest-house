package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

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
 * <li>Task 5, eaten at Lowry: before its own, the camp settles on a reader in the copy, awake, committed and inside: one caught stealing
 * from it today (own {@code CaughtDay}), else one who killed one of it (own {@code Killed}), else the one the six living think least of,
 * below {@link #EATEN_BELOW} each on the average. The first of those who would do it asks them aloud, and the panel asks for their leave;
 * no answer in {@link #ASK_FOR} is a refusal. Either way they are held on the floor in front of their chair (LowryBeat.reader): held
 * still with their leave, held down and struck without it. Killed, the House takes them back to the hall they came from, the stub of
 * their ticket theirs, their bar put back, the world a night on; their ending is {@link #EATEN} ({@link #eaten}). The next afternoon the
 * camp eats, and each other reader is handed a piece of them by name (LowryMeal). One who leaves the copy before it is done is passed
 * over, and the camp settles on one of its own that day.</li>
 * </ul>
 */
public final class LowryPick {
    private LowryPick(){}
    /** The stage at which the camp settles on a living one; the day time it does, toward evening. */
    public static final int FROM_STAGE=4,PICK_AT=5400;
    /** Those who do it, in the order they strike: the first able strikes, the rest hold. */
    private static final int[] KILLERS={LowryPeople.BENNY,LowryPeople.RO,LowryPeople.TRAN};
    /** Task 5: the panel's key; the ending; how long a reader asked has to answer; the least the six may think of a reader, on the average,
     * before the camp settles on them. */
    public static final String KEY="lowry_pick",EATEN="eaten_at_lowry";
    public static final int ASK_FOR=200,EATEN_BELOW=-5;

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

    /** The final review of part 5: whether the day's killing is still to come, so the camp does not bed down before it: a reader being
     * asked, or, at stage {@link #FROM_STAGE} before day 19, nobody settled on yet today. */
    static boolean due(UntilEvening.Run r){return r.bayDown&&(r.readerAsk||r.stage>=FROM_STAGE&&r.pickDay<r.day&&r.day<UntilEvening.LAST);}

    /** Each tick: at stage {@link #FROM_STAGE}, in the waking day, once a day from {@link #PICK_AT} (or at once, asked for by a test), with
     * no meal under way, the day's choice. */
    static void tick(ServerLevel l,UntilEvening.Run r){
        due(l,r);
        if(!r.bayDown||r.nightAt>=0||r.dayT()>=UntilEvening.DAY_LENGTH&&!r.pickNow&&!r.readerAsk){if(r.readerAsk)unanswered(l,r);return;}
        if(r.readerAsk){waiting(l,r);return;}
        if(r.pickDay>=r.day||r.day>=UntilEvening.LAST){r.pickNow=false;return;}
        if(r.stage<FROM_STAGE||!r.pickNow&&r.dayT()<PICK_AT||LowryMeal.underWay(r))return;
        r.pickDay=r.day;r.pickNow=false;r.picked=-1;r.pickedReader=null;
        // Task 5: a reader before the camp's own.
        var p=readerFor(l,r);var byReader=killers(r,-1);
        if(p!=null&&byReader.length>0){ask(l,r,p,byReader[0]);UntilEvening.save(l,r);return;}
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

    // ------------------------------------------------------------------------------------------------ Task 5: a reader
    /** Whether a reader may be settled on: alive, in play, committed, inside the terminal, not lying beaten down, not passed over today.
     * Settled on in the waking day only, they are awake; one lying across their chair since the dawn (UntilEvening.wake) is too. */
    static boolean awake(UntilEvening.Run r,ServerPlayer p){
        // The final review of part 5: one held down for stealing today is settled on all the same (the spec's first rule); one in a
        // beating under way is not, until it is over.
        // The final review of part 6: one in the snow is gone from the terminal.
        if(!p.isAlive()||p.isSpectator()||!r.committed.contains(p.getUUID())||!LowryThings.inside(p)||LowryBeat.beaten(r,p.getUUID())||LowrySnow.in(r,p.getUUID()))return false;
        return r.passedDay!=r.day||!r.passed.contains(p.getUUID());
    }
    /** The reader the camp settles on now, or null: one caught stealing from it today, else one who killed one of it, else the one the six
     * living think least of, below {@link #EATEN_BELOW} each on the average. */
    static @Nullable ServerPlayer readerFor(ServerLevel l,UntilEvening.Run r){
        var d=LabyrinthData.get(l.getServer());ServerPlayer caught=null,killed=null,least=null;int leastSum=Integer.MAX_VALUE,living=0;
        for(int w=0;w<LowryBox.SIX;w++)if(!LowryDeaths.gone(r,w))living++;
        for(var p:UntilEvening.readers(l,r.base)){
            if(!awake(r,p))continue;var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
            if(caught==null&&own.contains("CaughtDay")&&own.getInt("CaughtDay")==r.day)caught=p;
            if(killed==null&&own.getInt("Killed")>0)killed=p;
            int sum=0;for(int w=0;w<LowryBox.SIX;w++)if(!LowryDeaths.gone(r,w))sum+=LowryRegard.of(r,p.getUUID(),w);
            if(living>0&&sum<EATEN_BELOW*living&&sum<leastSum){leastSum=sum;least=p;}
        }
        return caught!=null?caught:killed!=null?killed:least;
    }
    /** The reader settled on, asked: aloud by {@code by}, and on the panel. */
    private static void ask(ServerLevel l,UntilEvening.Run r,ServerPlayer p,int by){
        r.pickedReader=p.getUUID();r.readerAsk=true;r.readerAskAt=r.now;
        // Lying down, they are got up to be asked. 0.4.826: held down for stealing too, or they were laid down again each tick, through the
        // asking and the killing; and the dark is taken off them as from anyone who gets up (UntilEvening.days).
        r.down.remove(p.getUUID());if(p.isSleeping())p.stopSleepInBed(true,true);
        var name=LowryTexts.NAMES[by];var a=LowryPeople.find(l,r.base,by);
        if(a!=null){
            var to=p.position().subtract(a.position());float yaw=(float)Math.toDegrees(Math.atan2(-to.x,to.z));
            a.moveTo(a.getX(),a.getY(),a.getZ(),yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);a.say(name,LowryTexts.PICK_ASK);a.speaks(LowryTexts.PICK_ASK);
        }
        Talk.begin(p,KEY,name);Talk.line(p,"",LowryTexts.PICK_PROMPT);Talk.line(p,name,LowryTexts.PICK_ASK);
        Talk.ask(p,Talk.act(LowryTexts.PICK_GIVE,q->answered(q,r,1)),Talk.act(LowryTexts.PICK_REFUSE,q->answered(q,r,2)));
    }
    /** While the reader is asked: gone from the copy, they are passed over; no answer in {@link #ASK_FOR} is a refusal. */
    private static void waiting(ServerLevel l,UntilEvening.Run r){
        var p=r.pickedReader==null?null:l.getServer().getPlayerList().getPlayer(r.pickedReader);
        if(p==null||!p.isAlive()||!UntilEvening.readers(l,r.base).contains(p)){if(p!=null&&Talk.waiting(p,KEY))Talk.close(p);passedOver(r,r.pickedReader);UntilEvening.save(l,r);return;}
        if(r.now-r.readerAskAt>=ASK_FOR)answered(p,r,2);
    }
    /** The night come with the reader not yet answered: the panel shut, and nothing comes of it today. */
    private static void unanswered(ServerLevel l,UntilEvening.Run r){
        var p=r.pickedReader==null?null:l.getServer().getPlayerList().getPlayer(r.pickedReader);if(p!=null&&Talk.waiting(p,KEY))Talk.close(p);
        r.readerAsk=false;UntilEvening.save(l,r);
    }
    /** Their answer (1 their leave, 2 not): held still with it, held down and struck without it, on the floor in front of their chair. */
    private static void answered(ServerPlayer p,UntilEvening.Run r,int leave){
        if(Talk.waiting(p,KEY))Talk.end(p);
        if(UntilEvening.run(r.base)!=r||!r.readerAsk||!p.getUUID().equals(r.pickedReader))return;
        r.readerAsk=false;var l=p.serverLevel();var by=killers(r,-1);var at=floor(r,p.getUUID());float yaw=Direction.WEST.toYRot();
        boolean queued=false;
        if(by.length>0&&leave==1){
            int holder=-1;for(int k:by)if(k==LowryPeople.RO)holder=k;
            if(holder<0){holder=by[0];for(int k:by)if(LowryCarry.strength(r,k)>LowryCarry.strength(r,holder))holder=k;}
            queued=LowryBeat.reader(r,p.getUUID(),at,yaw,new int[]{holder},new int[0],LowryBeat.HOLD,1);
        }else if(by.length>0)queued=LowryBeat.reader(r,p.getUUID(),at,yaw,new int[]{by[0]},java.util.Arrays.copyOfRange(by,1,by.length),LowryBeat.PIN,2);
        if(!queued)passedOver(r,p.getUUID());
        UntilEvening.save(l,r);
    }
    /** The floor two steps out in front of a reader's own chair (from the copy's base). */
    static Vec3 floor(UntilEvening.Run r,UUID id){var c=UntilEvening.own(List.copyOf(r.roll),id);return new Vec3(-9.5,0,c.getZ()+.5);}
    /** A reader settled on who is gone, or cannot be held: passed over today, and the camp settles on one of its own. */
    static void passedOver(UntilEvening.Run r,@Nullable UUID id){
        if(r.passedDay!=r.day){r.passed.clear();r.passedDay=r.day;}
        if(id!=null)r.passed.add(id);
        if(id!=null&&id.equals(r.pickedReader)){r.pickedReader=null;r.readerAsk=false;r.pickDay=-1;r.pickNow=true;}
    }
    /** Those killed: the House takes each, once they can be taken; one no longer here is let go. */
    private static void due(ServerLevel l,UntilEvening.Run r){
        if(r.eatenDue.isEmpty())return;
        for(var it=r.eatenDue.entrySet().iterator();it.hasNext();){
            var e=it.next();var p=l.getServer().getPlayerList().getPlayer(e.getKey());
            if(p==null){it.remove();continue;}
            if(eaten(l,r,p,e.getValue()))it.remove();
        }
    }
    /**
     * A reader killed: the stub of their ticket theirs, the House takes them back to the hall they came from and their bar is put back;
     * their ending, the board day and their leave kept, the account and the Witness line given, the world a night on if they are alone in
     * it; each other reader on the roll keeps their name; the camp keeps it for its next meal; and the stay lets them go. False if the
     * House cannot take them yet.
     */
    static boolean eaten(ServerLevel l,UntilEvening.Run r,ServerPlayer p,int leave){
        if(LabyrinthDoors.isBusy(p))return false;
        if(Talk.waiting(p))Talk.close(p);
        p.setForcedPose(null);LowryThings.tear(p,r.id);
        if(!(LabyrinthDoors.finishTakeAndReturn(p,UntilEvening.PLACE)||LabyrinthDoors.sendBack(p,4,10,24,q->{})))return false;
        var d=LabyrinthData.get(l.getServer());var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        int board=LowryAccount.board(r.day);
        own.putString(LowryOut.ENDING,EATEN);own.putInt("EatenDay",board);own.putInt("EatenLeave",leave==1?1:2);
        LowryAccount.facts(r,p,own);LowryAccount.complete(p,own);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        if(l.getServer().getPlayerCount()==1)LowryOut.morning(l.getServer(),r.rideDay);
        String name=p.getGameProfile().getName();
        for(var id:r.roll)if(!id.equals(p.getUUID())){var theirs=LiteraryVignettes.personal(d,id,UntilEvening.PLACE);var eaten=theirs.getCompound("Eaten");
            eaten.putInt(name,board);theirs.put("Eaten",eaten);
            // 0.4.799: and whether they gave leave (1) or refused (2), for the account.
            var gave=theirs.getCompound("EatenGave");gave.putInt(name,leave==1?1:2);theirs.put("EatenGave",gave);
            LiteraryVignettes.save(d,id,UntilEvening.PLACE,theirs);}
        r.eatenQueue.add(new Eaten(name,r.day,leave==1));
        UntilEvening.lose(r,p);UntilEvening.save(l,r);
        if(r.roll.isEmpty())r.ended=true;
        return true;
    }

    private static void say(ServerLevel l,UntilEvening.Run r,int who,String line){
        var a=LowryPeople.find(l,r.base,who);if(a!=null&&LowryPeople.heard(l,r.base,a)){a.say(LowryTexts.NAMES[who],line);a.speaks(line);}
    }

    /** 0.4.799: a reader eaten, by name, the run's day they were killed on, and whether they gave leave; the camp's meal of them comes the
     * afternoon after, oldest first (LowryMeal). */
    public record Eaten(String name,int on,boolean gave){}
    /** For tests: a reader eaten, queued for the camp's meal as {@link #eaten} queues one. */
    public static void queueEaten(BlockPos b,String name,int on,boolean gave){var r=UntilEvening.run(b);if(r!=null)r.eatenQueue.add(new Eaten(name,on,gave));}
    static void save(UntilEvening.Run r,CompoundTag t){
        t.putInt("PickDay",r.pickDay);t.putInt("Picked",r.picked);t.putInt("Caught",r.caught);t.putInt("CaughtDay",r.caughtDay);
        // Task 5: the readers eaten, for the meals to come. One asked or held is not kept: a stay brought back has let them be.
        // 0.4.799: every one of them, oldest first, not only the last.
        var q=new ListTag();for(var e:r.eatenQueue){var c=new CompoundTag();c.putString("Name",e.name());c.putInt("On",e.on());c.putBoolean("Gave",e.gave());q.add(c);}
        if(!q.isEmpty())t.put("EatenQueue",q);
        // The readers gone dead from the stay, for the passenger list (the final review of 0.4.798).
        var lost=new CompoundTag();r.lost.forEach((id,n)->lost.putString(id.toString(),n));if(!lost.isEmpty())t.put("LostReaders",lost);
    }
    /** A stay saved before 0.4.794 has settled on nobody and caught nobody. */
    static void restore(UntilEvening.Run r,CompoundTag t){
        r.pickDay=t.contains("PickDay")?t.getInt("PickDay"):-1;r.picked=t.contains("Picked")?Math.max(-1,Math.min(LowryBox.SIX-1,t.getInt("Picked"))):-1;
        r.caught=t.contains("Caught")?Math.max(-1,Math.min(LowryBox.SIX-1,t.getInt("Caught"))):-1;r.caughtDay=t.contains("CaughtDay")?t.getInt("CaughtDay"):-1;
        r.pickNow=false;
        r.eatenQueue.clear();
        for(var e:t.getList("EatenQueue",Tag.TAG_COMPOUND)){var c=(CompoundTag)e;r.eatenQueue.add(new Eaten(c.getString("Name"),c.getInt("On"),c.getBoolean("Gave")));}
        // A stay saved before 0.4.799 kept only the last one.
        if(r.eatenQueue.isEmpty()&&t.contains("EatenName"))r.eatenQueue.add(new Eaten(t.getString("EatenName"),t.contains("EatenOn")?t.getInt("EatenOn"):-1,t.getBoolean("EatenGave")));
        r.lost.clear();var lost=t.getCompound("LostReaders");
        for(var k:lost.getAllKeys())try{r.lost.put(UUID.fromString(k),lost.getString(k));}catch(IllegalArgumentException ignored){}
    }

    // ------------------------------------------------------------------------------------------------ for tests
    /** Task 5: the reader settled on today, or null. */
    public static @Nullable UUID pickedReader(BlockPos b){var r=UntilEvening.run(b);return r==null||r.pickDay<r.day?null:r.pickedReader;}
    /** The one settled on today, or -1. */
    public static int picked(BlockPos b){var r=UntilEvening.run(b);return r==null||r.pickDay<r.day?-1:r.picked;}
    /** Whether the day's choice has been made. */
    /** For tests: whether a reader is one the camp could settle on now. */
    public static boolean candidate(BlockPos b,ServerPlayer p){var r=UntilEvening.run(b);return r!=null&&awake(r,p);}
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
