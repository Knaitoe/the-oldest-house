package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 0.4.793, Until Evening, the camp, part 4 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-4.md): the camp steals, and
 * punishes stealing.
 * <ul>
 * <li>Once a waking day, from day 7 to day 17, at {@link #THEFT_AT} and with the camp at stage 2 or worse, one of the six steals: Mrs. Tran
 * for the boy while he lives and is hungry, else Ro while he is hungry ({@link #thief}). One thing, from the box if it holds any, else
 * from the fullest lap of the six but the thief's and the boy's. Ro eats it at once; Mrs. Tran sets it in the boy's lap.</li>
 * <li>Seen ({@link #seen}), each of the six who saw it thinks the less of the thief, the one robbed the less again; one names the thief to
 * the room, and the two strongest of Benny, Ro and Mrs. Tran but the thief beat them where they sit (LowryBeat), to the death at stage 3
 * or worse if the thief was already weak.</li>
 * <li>A reader seen taking by one of the six ({@link #caught}): by the camp's stage, words only; a shove and their name said aloud; beaten
 * down until the dawn; and at stage 4 marked with the day. Never killed.</li>
 * </ul>
 * The theft itself is not walked: what is seen is what it leaves, the naming and the beating.
 */
public final class LowryTheft {
    private LowryTheft(){}
    /** Ticks into the waking day: after the morning's ration (LowryRation.BY), before the midday meal (LowryBox.EAT_AT). */
    public static final int THEFT_AT=1800;
    /** How much less each who saw thinks of the thief; how much less again the one robbed; how much less one of the six who saw a reader
     * take thinks of them. */
    static final int SEEN=-3,ROBBED=-3,SAW_READER=-2;
    /** How hard a caught reader is shoved at stage 1. */
    static final double SHOVE=.9;

    private static boolean six(int w){return w>=0&&w<LowryBox.SIX;}
    /** Up and about: living, not dying, not lying beaten down, not in a beating. */
    private static boolean able(UntilEvening.Run r,int w){
        return six(w)&&!LowryDeaths.gone(r,w)&&!r.dying.containsKey(w)&&(r.downed>>>w&1)==0&&!LowryBeat.busy(r,w);
    }
    private static int low(UntilEvening.Run r,int w){return Math.min(r.need[w],r.warmth[w]);}
    private static boolean hungry(UntilEvening.Run r,int w){return LowryCamp.state(r.need[w],r.warmth[w])<=LowryCamp.HUNGRY;}

    /** Who steals today: Mrs. Tran, able, while the boy lives and is hungry or worse; else Ro, able and hungry or worse; else nobody (-1). */
    static int thief(UntilEvening.Run r){
        if(able(r,LowryPeople.TRAN)&&!LowryDeaths.gone(r,LowryPeople.DANIEL)&&hungry(r,LowryPeople.DANIEL))return LowryPeople.TRAN;
        if(able(r,LowryPeople.RO)&&hungry(r,LowryPeople.RO))return LowryPeople.RO;
        return -1;
    }
    /** Who could see it: one of the six able, other than the thief, Walt (who sees nothing he can bear to) and the boy. */
    private static boolean witness(UntilEvening.Run r,int w,int thief){return w!=thief&&w!=LowryPeople.WALT&&w!=LowryPeople.DANIEL&&able(r,w);}
    /** Whether the theft is seen: never with nobody to see it; else by the day's lot, Ro seldom (he is good at it), Mrs. Tran mostly. */
    static boolean seen(UntilEvening.Run r,int thief){
        boolean any=false;for(int w=0;w<LowryBox.SIX;w++)any|=witness(r,w,thief);
        if(!any)return false;
        if(r.theftSeen>=0)return r.theftSeen==1;
        int roll=Math.floorMod(Long.hashCode(r.id*31+r.day*7L+thief),4);
        return roll<(thief==LowryPeople.RO?1:3);
    }

    /** One tick of the waking day: past {@link #THEFT_AT}, the day's theft, once. Called by the day after the morning's ration. */
    static void tick(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        if(r.stole>=r.day||r.nightAt>=0||r.dayT()<THEFT_AT)return;
        r.stole=r.day;
        int t=r.theftThief>=0?r.theftThief:thief(r);r.theftThief=-1;
        boolean go=r.day>=3&&r.day<UntilEvening.LAST&&r.stage>=2&&r.dayT()<UntilEvening.DAY_LENGTH&&able(r,t);
        if(go)steal(l,r,t,in);
        r.theftSeen=-1;UntilEvening.save(l,r);
    }
    /** The theft: one thing taken and used, and, if seen, named and punished. */
    private static void steal(ServerLevel l,UntilEvening.Run r,int t,List<ServerPlayer> in){
        int[] from={-1};var got=take(r,t,from);if(got.isEmpty())return;
        if(t==LowryPeople.TRAN&&!LowryDeaths.gone(r,LowryPeople.DANIEL))r.share.get(LowryPeople.DANIEL).add(got);
        else{var food=got.get(DataComponents.FOOD);r.need[t]=Math.min(LowryHunger.MAX,r.need[t]+(food==null?0:food.nutrition()*got.getCount()));}
        LowryBox.shares(l,r);
        // A reader looking at the thief as it happens saw it.
        var a=LowryPeople.find(l,r.base,t);
        if(a!=null){
            var d=LabyrinthData.get(l.getServer());
            for(var p:in)if(LowryWatch.sees(p,a)){
                var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);own.putInt("SawTheft",own.getInt("SawTheft")+1);
                LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
            }
        }
        if(!seen(r,t))return;
        // 0.4.794: the thief seen today is the first the camp settles on toward evening, at stage 4 (LowryPick).
        r.caught=t;r.caughtDay=r.day;
        int namer=-1;
        for(int w=0;w<LowryBox.SIX;w++){if(!witness(r,w,t))continue;LowryBeat.among(r,w,t,SEEN);if(namer<0)namer=w;}
        if(six(from[0])&&from[0]!=t)LowryBeat.among(r,from[0],t,ROBBED);
        say(l,r,namer,LowryTexts.thief(namer,t));
        var by=strikers(r,t);r.lastBy=by;
        if(by.length==0)return;
        boolean kill=r.stage>=3&&LowryCamp.state(r.need[t],r.warmth[t])<=LowryCamp.WEAK;
        var at=LowryBeat.fellAt(t);
        LowryBeat.queue(r,t,by,new int[0],at.at(),at.yaw(),kill,kill?LowryBeat.KILL_BLOWS:LowryBeat.BLOWS,LowryBeat.Policy.REGARD);
    }
    /** The two strongest able of Benny, Ro and Mrs. Tran other than the thief, strongest first (cast order between equals). */
    private static int[] strikers(UntilEvening.Run r,int t){
        var can=new ArrayList<Integer>();
        for(int w:new int[]{LowryPeople.BENNY,LowryPeople.RO,LowryPeople.TRAN})if(w!=t&&able(r,w))can.add(w);
        can.sort((a,b)->a.equals(b)?0:low(r,b)!=low(r,a)?Integer.compare(low(r,b),low(r,a)):Integer.compare(a,b));
        return can.stream().limit(2).mapToInt(Integer::intValue).toArray();
    }
    /** One thing: from the box while it holds any, else from the fullest lap but the thief's and the boy's ({@code from[0]} is whose,
     * -1 for the box); nothing if there is nothing to take. */
    private static ItemStack take(UntilEvening.Run r,int t,int[] from){
        if(r.box!=null&&LowryBox.count(r.box)>0){from[0]=-1;return LowryBox.take(r.box);}
        int best=-1,most=0;
        for(int w=0;w<LowryBox.SIX;w++){
            if(w==t||w==LowryPeople.DANIEL||LowryDeaths.gone(r,w))continue;
            int n=0;for(var s:r.share.get(w))n+=s.getCount();
            if(n>most){most=n;best=w;}
        }
        if(best<0)return ItemStack.EMPTY;
        var lap=r.share.get(best);
        for(int i=lap.size()-1;i>=0;i--){
            var s=lap.get(i);if(s.isEmpty()){lap.remove(i);continue;}
            var one=s.split(1);if(s.isEmpty())lap.remove(i);
            from[0]=best;return one;
        }
        return ItemStack.EMPTY;
    }

    /**
     * A reader seen taking by one of the six ({@code saw}): they think the less of them, and by the camp's stage: at 0 the words already
     * said; at 1 their name said aloud and a shove (own {@code Shoved}); at 2 and over beaten down where they stand and held down until the
     * dawn as at another camp's box (not on day 19), the food bar down {@link LowryBeat#HURT} (own {@code Punished}); at 4 also marked with
     * the day (own {@code CaughtDay}). Never killed. The caller saves {@code own} over the record (saveOver): the bar's fall is in it already.
     */
    static void caught(ServerPlayer p,UntilEvening.Run r,int saw,CompoundTag own){
        if(!six(saw))return;
        LowryRegard.change(r,p.getUUID(),saw,SAW_READER);
        if(r.stage<1)return;
        var l=p.serverLevel();var a=LowryPeople.find(l,r.base,saw);
        var line=LowryTexts.named(r,saw,p.getGameProfile().getName());
        if(a!=null&&!line.isEmpty()){a.say(LowryTexts.NAMES[saw],line);a.speaks(line);}
        if(r.stage==1){
            own.putInt("Shoved",own.getInt("Shoved")+1);
            if(a!=null){p.knockback(SHOVE,a.getX()-p.getX(),a.getZ()-p.getZ());p.hurtMarked=true;}
            p.displayClientMessage(Component.literal(LowryTexts.SHOVED),true);
            return;
        }
        own.putInt("Punished",own.getInt("Punished")+1);
        if(r.stage>=4)own.putInt("CaughtDay",r.day);
        int g=LowryHunger.gauge(p);if(g>0)LowryHunger.gauge(p,Math.max(1,g-LowryBeat.HURT));
        boolean held=r.day<UntilEvening.LAST;if(held)r.down.add(p.getUUID());
        for(int i=0;i<3;i++)r.blows.add(new long[]{r.now+i*9,p.blockPosition().asLong()});LowryBox.blows(l,r);
        p.displayClientMessage(Component.literal(LowryTexts.BEATEN),true);
        if(held&&!p.hasDisconnected())UntilEvening.down(l,r,p);
        UntilEvening.save(l,r);
    }

    private static void say(ServerLevel l,UntilEvening.Run r,int who,String line){
        if(!six(who)||line.isEmpty())return;var a=LowryPeople.find(l,r.base,who);
        if(a!=null&&LowryPeople.heard(l,r.base,a)){a.say(LowryTexts.NAMES[who],line);a.speaks(line);}
    }

    static void save(UntilEvening.Run r,CompoundTag t){t.putInt("Theft",r.stole);}
    /** A stay saved before 0.4.793 has had its day's theft, so none comes on a day it was saved in. */
    static void restore(UntilEvening.Run r,CompoundTag t){r.stole=t.contains("Theft")?t.getInt("Theft"):r.day;}

    // ------------------------------------------------------------------------------------------------ for tests
    /** Who would steal now, or -1. */
    /** For tests: a reader caught taking by one of the six, as {@link #caught(ServerPlayer,UntilEvening.Run,int,CompoundTag)}. */
    public static void caught(BlockPos b,ServerPlayer p,int saw){
        var r=UntilEvening.run(b);if(r==null)return;var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);var before=own.copy();
        caught(p,r,saw,own);LiteraryVignettes.saveOver(d,p.getUUID(),UntilEvening.PLACE,before,own);
    }
    public static int thief(BlockPos b){var r=UntilEvening.run(b);return r==null?-1:thief(r);}
    /** The next theft's thief, and whether it is seen (if anyone could see it). */
    public static void next(BlockPos b,int thief,boolean seen){var r=UntilEvening.run(b);if(r!=null){r.theftThief=thief;r.theftSeen=seen?1:0;}}
    /** Who beat the last thief seen, strongest first. */
    public static int[] lastBy(BlockPos b){var r=UntilEvening.run(b);return r==null?new int[0]:r.lastBy.clone();}
    /** The day index of the last day's theft, done or passed over; -1 before any. */
    /** The day's theft taken as already done, for a test that steps the day past its hour. */
    public static void doneToday(BlockPos b){var r=UntilEvening.run(b);if(r!=null)r.stole=r.day;}
    public static int stoleOn(BlockPos b){var r=UntilEvening.run(b);return r==null?-1:r.stole;}
    /** The box emptied. */
    public static void empty(BlockPos b){var r=UntilEvening.run(b);if(r!=null&&r.box!=null)r.box.clearContent();}
    /** One of the six's lap holds {@code n} crackers, and nothing else. */
    public static void lap(BlockPos b,int who,int n){
        var r=UntilEvening.run(b);if(r==null||!six(who))return;
        var lap=r.share.get(who);lap.clear();if(n>0)lap.add(LowryBox.lent(LowryThings.food(LowryThings.Food.CRACKERS,n),r.id));
    }
}
