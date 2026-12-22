package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;

/**
 * 0.4.788, Until Evening, the camp, part 1 (docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md): the camp's hours. The
 * reader's camp of six is stepped by quarter-days, by LowryCamp's rules: through the waking day as its clock passes each quarter; at the
 * night's start for whatever quarters of the day were left; and at the dawn for every day the board skips. Each step lowers food, moves
 * warmth, and burns the camp's fire down once the power has gone.
 * <p>
 * One of the six at nothing of either is dying. In the waking day they say their last words where they sit and are still a little after;
 * at night, or in the days the board skips, they die unseen and are found in the morning. Either way the body stays where it fell, among
 * the living (LowryPeople's spot), until it is carried (part 3). Benny never dies, and Walt's death is the story's: neither falls to
 * nothing. 0.4.826: Ro can. He was to keep a floor of one only until he could steal for himself (part 4).
 */
public final class LowryHours {
    private LowryHours(){}
    /** A quarter of the waking day, in ticks; from a dying one's last words to their stillness. */
    public static final int QUARTER=UntilEvening.DAY_LENGTH/LowryCamp.QUARTERS,STILL=60;

    /** In the waking day, after the midday meal: each quarter whose time has come is stepped, seen; then whoever's stillness is due
     * dies. Not on day 19, which runs no hours. */
    static void tick(ServerLevel l,UntilEvening.Run r){
        if(r.day>=UntilEvening.LAST)return;
        boolean changed=false;
        while(r.quarter<LowryCamp.QUARTERS&&r.dayT()>=(r.quarter+1)*QUARTER){r.quarter++;step(l,r,r.quarter,true);changed=true;}
        for(var it=r.dying.entrySet().iterator();it.hasNext();){
            var e=it.next();if(r.now<e.getValue())continue;it.remove();
            // Died in the waking day, seen or not: the room's morning line is not said of them (LowryDeaths.said).
            if(still(r,e.getKey()))r.stilled.add(e.getKey());changed=true;
        }
        if(changed){LowryBox.shares(l,r);UntilEvening.save(l,r);}
    }
    /** As the night begins: whoever is in their last words is still now, on the day they spoke them; then the quarters left of the day,
     * unseen, with the midday meal in its place among them if the night came before it. Whoever reaches nothing in them is dying, and
     * dies at the dawn. */
    static void finish(ServerLevel l,UntilEvening.Run r){
        if(r.day>=UntilEvening.LAST)return;
        for(var w:List.copyOf(r.dying.keySet()))if(still(r,w))r.stilled.add(w);
        r.dying.clear();r.dyingOf.clear();
        while(r.quarter<LowryCamp.QUARTERS){
            if(r.ate<r.day&&(r.quarter+1)*QUARTER>=LowryBox.EAT_AT)UntilEvening.meal(l,r);
            r.quarter++;step(l,r,r.quarter,false);
        }
        if(r.ate<r.day)UntilEvening.meal(l,r);
    }
    /** At the dawn, the board turned from day index {@code from}: four quarters for each day it skipped, unseen; then the dying die, found
     * this morning; and the new day begins at its first quarter. */
    static void dawn(ServerLevel l,UntilEvening.Run r,int from){
        int was=UntilEvening.BOARD[Math.max(0,Math.min(UntilEvening.BOARD.length-1,from))];
        for(int d=UntilEvening.BOARD[r.day]-was-1;d>0;d--)for(int q=1;q<=LowryCamp.QUARTERS;q++)step(l,r,q,false);
        for(var w:List.copyOf(r.dying.keySet()))still(r,w);
        r.dying.clear();r.dyingOf.clear();r.quarter=0;
        // And at every dawn, the floors kept whatever else took from them (day 19's dawn steps nothing).
        for(int w=0;w<LowryBox.SIX;w++)if(floored(w)){r.need[w]=Math.max(1,r.need[w]);r.warmth[w]=Math.max(1,r.warmth[w]);}
    }
    /** One quarter ({@code quarter}, 1 to 4, of its day) for each of the six living and not already dying. */
    static void step(ServerLevel l,UntilEvening.Run r,int quarter,boolean live){
        for(int w=0;w<LowryBox.SIX;w++){
            if(LowryDeaths.gone(r,w)||r.dying.containsKey(w))continue;
            r.need[w]=Math.max(0,r.need[w]-LowryCamp.fall(quarter));
            r.warmth[w]=LowryCamp.warm(r.warmth[w],r.power,r.heat>0,LowryPockets.coat(r,w));
            if(floored(w)){r.need[w]=Math.max(1,r.need[w]);r.warmth[w]=Math.max(1,r.warmth[w]);}
            if(LowryCamp.state(r.need[w],r.warmth[w])==LowryCamp.DYING)dying(l,r,w,live);
        }
        // The camp's fire burns down a quarter, once the power is gone (LowryFire).
        if(!r.power&&r.heat>0)r.heat--;
    }
    /** Benny never dies; Walt's death is the story's. */
    private static boolean floored(int w){return w==LowryPeople.BENNY||w==LowryPeople.WALT;}
    /** One of the six reaches nothing. Seen, in the waking day: their last words where they sit, and stillness {@link #STILL} after.
     * Unseen: stillness at the next settling. */
    private static void dying(ServerLevel l,UntilEvening.Run r,int w,boolean live){
        // What gave out first is what they die of, whatever reaches them after.
        r.dyingOf.put(w,r.need[w]<=0?LowryDeaths.HUNGER:LowryDeaths.COLD);
        if(!live){r.dying.put(w,r.now);return;}
        r.dying.put(w,r.now+STILL);
        var line=LowryTexts.LAST_WORDS[w]==null?null:LowryTexts.left(r,LowryTexts.LAST_WORDS[w]);var a=LowryPeople.find(l,r.base,w);
        if(line!=null&&a!=null){a.say(LowryTexts.NAMES[w],line);a.speaks(line);}
    }
    /** One of the dying dies, of whichever gave out first, and their body stays where they were; nothing is left in their lap. True if
     * they died now. */
    private static boolean still(UntilEvening.Run r,int w){
        Integer of=r.dyingOf.remove(w);
        if(LowryDeaths.gone(r,w))return false;
        LowryDeaths.fall(r,w,of!=null?of:r.need[w]<=0?LowryDeaths.HUNGER:LowryDeaths.COLD);r.share.get(w).clear();
        return true;
    }

    /** For tests: one of the six's warmth (-1 if the copy is not running), and set it, held to 0..20. */
    public static int warmth(BlockPos b,int who){var r=UntilEvening.run(b);return r==null||who<0||who>=LowryBox.SIX?-1:r.warmth[who];}
    public static void warmth(BlockPos b,int who,int n){var r=UntilEvening.run(b);if(r!=null&&who>=0&&who<LowryBox.SIX)r.warmth[who]=Math.max(0,Math.min(LowryCamp.MAX,n));}
    /** For tests: the camp's stage, worked out now (-1 if the copy is not running). */
    public static int stage(BlockPos b){var r=UntilEvening.run(b);if(r==null)return -1;stage(r);return r.stage;}
    /** 0.4.791, for tests: the camp's stage set, until it is next worked out (the midday meal, the dawn). */
    /** For tests: the camp's stage as it stands, not worked out again. */
    public static int stageNow(BlockPos b){var r=UntilEvening.run(b);return r==null?-1:r.stage;}
    public static void stage(BlockPos b,int n){var r=UntilEvening.run(b);if(r!=null)r.stage=Math.max(0,Math.min(4,n));}
    /** 0.4.791, for tests: one of the six set dying of hunger now, still {@link #STILL} on. */
    public static void dyingNow(BlockPos b,int who){var r=UntilEvening.run(b);if(r!=null&&who>=0&&who<LowryBox.SIX&&!LowryDeaths.gone(r,who)){r.dyingOf.put(who,LowryDeaths.HUNGER);r.dying.put(who,r.now+STILL);}}
    /** The camp's stage (LowryCamp.stage), at each dawn after the deaths and at the midday meal: how hungry and cold the living six are,
     * against what is in the box, held by the day. */
    static void stage(UntilEvening.Run r){
        int n=0;var lows=new int[LowryBox.SIX];
        for(int w=0;w<LowryBox.SIX;w++)if(!LowryDeaths.gone(r,w))lows[n++]=Math.min(r.need[w],r.warmth[w]);
        r.stage=LowryCamp.stage(r.day,r.box==null?0:LowryBox.count(r.box),java.util.Arrays.copyOf(lows,n));
    }
    /** How thin each of the six is by how they are, two bits each by who (LowryPeople.State's {@code thin}). The dead keep how they were. */
    static int thin(UntilEvening.Run r){
        int m=0;for(int w=0;w<LowryBox.SIX;w++)m|=LowryCamp.thin(LowryCamp.state(r.need[w],r.warmth[w]))<<(2*w);return m;
    }
    /** 0.4.789: how each of the six is (LowryCamp.state), three bits each by who, for how they sit (LowryPeople.State's {@code how}): the
     * dying as dying, whatever has reached them since; the dead as well, their bodies placed apart. */
    static int how(UntilEvening.Run r){
        int m=0;
        for(int w=0;w<LowryBox.SIX;w++)m|=(LowryDeaths.gone(r,w)?LowryCamp.WELL:r.dying.containsKey(w)?LowryCamp.DYING:LowryCamp.state(r.need[w],r.warmth[w]))<<(3*w);
        return m;
    }
    /** For tests: whether one of the six lies dead where they fell; whether they are dying; how many of the day's quarters have passed. */
    public static boolean body(BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&r.bodies.contains(who);}
    public static boolean dying(BlockPos b,int who){var r=UntilEvening.run(b);return r!=null&&r.dying.containsKey(who);}
    public static int quarter(BlockPos b){var r=UntilEvening.run(b);return r==null?-1:r.quarter;}

    /** With the stay's run: warmth, the day's quarters, the fire, the stage, the dying (by ticks to their stillness, as the clock stands
     * while the copy is empty), the bodies, and those who died in the waking day. */
    static void save(UntilEvening.Run r,CompoundTag t){
        t.putIntArray("Warmth",r.warmth);t.putInt("Quarter",r.quarter);t.putInt("Heat",r.heat);t.putInt("Stage",r.stage);
        var d=new CompoundTag();for(var e:r.dying.entrySet())d.putLong(Integer.toString(e.getKey()),Math.max(0,e.getValue()-r.now));t.put("Dying",d);
        t.putIntArray("Bodies",r.bodies.stream().mapToInt(Integer::intValue).toArray());
        t.putIntArray("Stilled",r.stilled.stream().mapToInt(Integer::intValue).toArray());
        var of=new CompoundTag();for(var e:r.dyingOf.entrySet())of.putInt(Integer.toString(e.getKey()),e.getValue());t.put("DyingOf",of);
        // 0.4.789: the midday meal, by ticks since it, as the clock stands while the copy is empty.
        t.putLong("AteAt",r.ateAt<0?-1:Math.max(0,r.now-r.ateAt));t.putLong("Eating",r.eating);
    }
    /** A stay saved before 0.4.788 has none of these: its six are warm, no fire is lit, and its day counts as stepped, since its dawn
     * charged the day's fall the old way. */
    static void restore(UntilEvening.Run r,CompoundTag t){
        if(t.contains("Warmth")){var w=t.getIntArray("Warmth");for(int i=0;i<Math.min(LowryBox.SIX,w.length);i++)r.warmth[i]=Math.max(0,Math.min(LowryCamp.MAX,w[i]));}
        r.quarter=t.contains("Quarter")?Math.max(0,Math.min(LowryCamp.QUARTERS,t.getInt("Quarter"))):LowryCamp.QUARTERS;
        // A stay saved before 0.4.788 after the power went had its slats lit then: its fire is lit, full, as the power going lights it.
        r.heat=t.contains("Heat")?Math.max(-1,t.getInt("Heat")):t.contains("Power")&&!t.getBoolean("Power")?LowryFire.SLATS*LowryCamp.HEAT_PER:-1;
        r.stage=Math.max(0,Math.min(4,t.getInt("Stage")));
        r.dying.clear();var d=t.getCompound("Dying");
        for(var k:d.getAllKeys()){int w;try{w=Integer.parseInt(k);}catch(NumberFormatException x){continue;}if(w>=0&&w<LowryBox.SIX)r.dying.put(w,r.now+Math.max(0,d.getLong(k)));}
        r.bodies.clear();for(int w:t.getIntArray("Bodies"))if(w>=0&&w<LowryBox.SIX)r.bodies.add(w);
        r.stilled.clear();for(int w:t.getIntArray("Stilled"))if(w>=0&&w<LowryBox.SIX)r.stilled.add(w);
        long ate=t.contains("AteAt")?t.getLong("AteAt"):-1;r.ateAt=ate<0?-1:r.now-ate;r.eating=t.getLong("Eating")&0x3FL;
        r.dyingOf.clear();var of=t.getCompound("DyingOf");
        for(var k:of.getAllKeys()){int w;try{w=Integer.parseInt(k);}catch(NumberFormatException x){continue;}int c=of.getInt(k);if(r.dying.containsKey(w)&&(c==LowryDeaths.HUNGER||c==LowryDeaths.COLD))r.dyingOf.put(w,c);}
    }
}
