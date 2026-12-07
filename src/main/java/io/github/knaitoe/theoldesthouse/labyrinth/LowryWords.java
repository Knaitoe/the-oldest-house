package io.github.knaitoe.theoldesthouse.labyrinth;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/**
 * 0.4.796, Until Evening, the camp, part 7 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-7.md): what Lowry's named
 * people say when a reader speaks to them. Each has a pool of lines for each stretch of days ({@link Stretch}), read from
 * {@code /the_oldest_house/lowry_words/<who>.json}, given in turn without repeats until it is spent. For the reader's six the line fits
 * the moment first: what the camp has just seen that day ({@link #saw}), then, every other line, how they are ({@link #state}) or how
 * they stand with the reader ({@link #standing}). A line may carry tags ({@code [+Odile]}, {@code [-Odile]}) so it is said only while
 * someone lives, or once they are dead. Each reader's turn is their own, in their own record ({@code Words}).
 */
public final class LowryWords {
    private LowryWords(){}

    /** The stretches of days, each with its own pools. */
    public enum Stretch{
        ARRIVAL("arrival"),COUNTING("counting"),HUNGER("hunger"),END("end"),ROAD("road");
        public final String key;
        Stretch(String key){this.key=key;}
    }
    /** The stretch of a leg and a board day: the road out on the bus out; before the bay, and days 1 and 2, arrival; days 4 and 7
     * counting; 10 and 14 hunger; 17 and 19 the end. */
    public static Stretch stretch(LowryRide.Leg leg,int day){
        if(leg==LowryRide.Leg.OUT)return Stretch.ROAD;
        if(leg!=LowryRide.Leg.AT_BAY||day<=1)return Stretch.ARRIVAL;
        return day<=3?Stretch.COUNTING:day<=5?Stretch.HUNGER:Stretch.END;
    }

    /** The pools, in order. {@code alone} is Mrs. Tran's once the boy is gone and {@code stopped} Gil's when a reader stopped his beating,
     * each in place of {@code general}. */
    public static final String[] POOLS={"general","hungry","cold","weak","failing","grateful","wary","afraid","death","beating","meal","killing","alone","stopped"};
    /** What the camp has seen. */
    public static final int DEATH=0,BEATING=1,MEAL=2,KILLING=3;
    static final String[] EVENTS={"death","beating","meal","killing"};
    /** The people with words of their own, by who (LowryPeople: Walt to the clerk). */
    static final String[] FILES={"walt","odile","benny","ro","tran","daniel","rudd","dena","cope","gil","marnie","lyle","ada","driver","clerk"};
    /** The names a tag may give, and whom each is. */
    static final Map<String,Integer> NAMED=Map.ofEntries(Map.entry("Walt",LowryPeople.WALT),Map.entry("Odile",LowryPeople.ODILE),Map.entry("Benny",LowryPeople.BENNY),
        Map.entry("Ro",LowryPeople.RO),Map.entry("Tran",LowryPeople.TRAN),Map.entry("Daniel",LowryPeople.DANIEL),Map.entry("Rudd",LowryPeople.RUDD),
        Map.entry("Dena",LowryPeople.DENA),Map.entry("Cope",LowryPeople.COPE),Map.entry("Gil",LowryPeople.GIL),Map.entry("Marnie",LowryPeople.MARNIE),
        Map.entry("Lyle",LowryPeople.LYLE),Map.entry("Ada",LowryPeople.ADA),Map.entry("Ruth",LowryPeople.GANNETT_B));
    /** [who][stretch][pool]: the lines, tags kept. */
    private static final String[][][][] LINES=load();

    private static String[][][][] load(){
        var out=new String[FILES.length][Stretch.values().length][POOLS.length][];
        for(int w=0;w<FILES.length;w++){
            JsonObject root=null;
            try(var in=LowryWords.class.getResourceAsStream("/the_oldest_house/lowry_words/"+FILES[w]+".json")){
                if(in!=null)root=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
            }catch(Exception x){TheOldestHouse.LOGGER.error("Lowry's words for {} could not be read",FILES[w],x);}
            for(var st:Stretch.values())for(int k=0;k<POOLS.length;k++){
                var lines=new ArrayList<String>();
                var pools=root!=null&&root.has(st.key)?root.getAsJsonObject(st.key):null;
                if(pools!=null&&pools.has(POOLS[k]))for(JsonElement e:pools.getAsJsonArray(POOLS[k]))lines.add(e.getAsString());
                out[w][st.ordinal()][k]=lines.toArray(String[]::new);
            }
        }
        return out;
    }
    private static int pool(String key){for(int k=0;k<POOLS.length;k++)if(POOLS[k].equals(key))return k;return -1;}
    /** Whether {@code who} has words of their own. */
    public static boolean has(int who){return who>=0&&who<FILES.length;}
    /** For tests: one pool, tags kept. */
    public static String[] pool(int who,Stretch st,String key){int k=pool(key);return !has(who)||k<0?new String[0]:LINES[who][st.ordinal()][k].clone();}
    /** For tests: how many lines {@code who} has in all. */
    public static int lines(int who){int n=0;if(has(who))for(var st:LINES[who])for(var p:st)n+=p.length;return n;}
    /** The file key of {@code who}, or null. */
    public static @Nullable String file(int who){return has(who)?FILES[who]:null;}

    // ------------------------------------------------------------------------------------------------ tags
    /** A line without its tags. */
    public static String text(String line){
        var s=line;
        while(s.startsWith("[")){int e=s.indexOf(']');if(e<0)break;s=s.substring(e+1).stripLeading();}
        return s;
    }
    /** Whether a line's tags hold: each {@code [+Name]} living, each {@code [-Name]} dead, by {@code alive}. */
    public static boolean holds(String line,Predicate<String> alive){
        var s=line;
        while(s.startsWith("[")){
            int e=s.indexOf(']');if(e<2)return false;
            char sign=s.charAt(1);var name=s.substring(2,e);
            if(sign=='+'&&!alive.test(name)||sign=='-'&&alive.test(name))return false;
            s=s.substring(e+1).stripLeading();
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------ the turn
    /**
     * Which line of a pool comes next: the first, in order, not yet said ({@code mask}) whose tags hold. With none left, and
     * {@code refill}, the pool comes round again: the first whose tags hold that is neither the line just said ({@code last}) nor, for a
     * pool with an opener, its first line; failing those, any whose tags hold. Returns -1 for none.
     */
    public static int index(String[] pool,long mask,int last,boolean opener,boolean refill,Predicate<String> alive){
        int n=Math.min(pool.length,63);
        for(int i=0;i<n;i++)if((mask>>>i&1L)==0&&holds(pool[i],alive))return i;
        if(!refill)return -1;
        for(int i=0;i<n;i++)if(i!=last&&!(opener&&i==0&&n>2)&&holds(pool[i],alive))return i;
        for(int i=0;i<n;i++)if(holds(pool[i],alive))return i;
        return -1;
    }
    /** The mask after line {@code i} is said: its bit set; or, come round again, a fresh round with it (and the opener) said. */
    public static long said(long mask,int i,boolean opener){return (mask>>>i&1L)==0?mask|1L<<i:1L<<i|(opener?1L:0L);}
    /** The next line of {@code who}'s pool for a reader, by their record {@code words}, marked said; null if it has none to give. */
    static @Nullable String take(CompoundTag words,int who,Stretch st,String key,boolean refill,Predicate<String> alive){
        int k=pool(key);if(!has(who)||k<0)return null;var pool=LINES[who][st.ordinal()][k];if(pool.length==0)return null;
        String at=who+"."+st.key+"."+key;boolean opener=key.equals("general")||key.equals("alone")||key.equals("stopped");
        long mask=words.getLong("M"+at);int last=words.contains("I"+at)?words.getInt("I"+at):-1;
        int i=index(pool,mask,last,opener,refill,alive);if(i<0)return null;
        words.putLong("M"+at,said(mask,i,opener));words.putInt("I"+at,i);
        return text(pool[i]);
    }

    // ------------------------------------------------------------------------------------------------ the moment
    /** How one of the six is, for their words: null when well; hungry or cold (whichever is lower) when hungry; weak; failing. */
    public static @Nullable String state(int food,int warmth){
        int s=LowryCamp.state(food,warmth);
        return s>=LowryCamp.WELL?null:s==LowryCamp.HUNGRY?(warmth<food?"cold":"hungry"):s==LowryCamp.WEAK?"weak":"failing";
    }
    /** How one of the six stands with a reader: afraid of one who killed one of them, or whom they think -6 or less of; wary at -2 or
     * less; grateful at 4 or more; else nothing. */
    public static @Nullable String standing(int regard,boolean killedOne){
        return killedOne||regard<=-6?"afraid":regard<=-2?"wary":regard>=4?"grateful":null;
    }
    /** Whether a reader killed one of the six (their own KilledList). */
    static boolean killedOne(CompoundTag own){
        for(var t:own.getList("KilledList",net.minecraft.nbt.Tag.TAG_COMPOUND)){var n=((CompoundTag)t).getString("Name");for(int w=0;w<LowryBox.SIX;w++)if(LowryTexts.NAMES[w].equals(n))return true;}
        return false;
    }
    /** How serious each event is: one seen in the same tick as a graver one does not replace it. */
    private static final int[] GRAVE={1,0,2,3};
    /** The camp sees something: the day's latest, for each of the six's next words to each reader. */
    static void saw(UntilEvening.Run r,int kind){
        if(kind<0||kind>=EVENTS.length)return;
        if(r.eventDay==r.day&&r.eventAt==r.now&&r.event>=0&&GRAVE[r.event]>GRAVE[kind])return;
        r.event=kind;r.eventDay=r.day;r.eventAt=r.now;r.eventN++;
    }
    /** For tests: the camp sees something now. */
    public static void saw(BlockPos b,int kind){var r=UntilEvening.run(b);if(r!=null)saw(r,kind);}
    /** For tests: what the camp last saw (-1 for nothing) and how many things it has seen this stay. */
    public static int event(BlockPos b){var r=UntilEvening.run(b);return r==null?-1:r.event;}
    public static int events(BlockPos b){var r=UntilEvening.run(b);return r==null?0:r.eventN;}

    /**
     * What {@code who} says to a reader spoken to now, chosen and marked in the reader's own record: for the six, an event line once for
     * the camp's latest of the day; else, after a general line, one for how they are, then for how they stand with the reader, while
     * either has one not yet said; else the next general line (Mrs. Tran's {@code alone} once the boy is gone, Gil's {@code stopped} if a
     * reader stopped his beating). Empty if they have nothing for this stretch.
     */
    public static String say(@Nullable UntilEvening.Run r,LowryPeople.State s,int who,ServerPlayer p,CompoundTag own){
        if(!has(who))return "";
        var st=stretch(s.leg(),s.day());var words=own.getCompound("Words");
        Predicate<String> alive=name->{var w=NAMED.get(name);return w==null||r==null||!LowryDeaths.gone(r,w);};
        String line=null;boolean six=who<LowryBox.SIX;
        if(r!=null&&six){
            if(r.event>=0&&r.eventDay==r.day&&r.eventN>words.getInt("E"+who)){
                words.putInt("E"+who,r.eventN);line=take(words,who,st,EVENTS[r.event],true,alive);
            }
            if(line==null&&"g".equals(words.getString("L"+who))){
                var how=state(r.need[who],r.warmth[who]);if(how!=null)line=take(words,who,st,how,false,alive);
                if(line==null){var stand=standing(LowryRegard.of(r,p.getUUID(),who),killedOne(own));if(stand!=null)line=take(words,who,st,stand,false,alive);}
            }
            if(line!=null)words.putString("L"+who,"m");
        }
        if(line==null){
            String key=who==LowryPeople.TRAN&&r!=null&&LowryDeaths.gone(r,LowryPeople.DANIEL)?"alone"
                :who==LowryPeople.GIL&&r!=null&&r.gilHurt==2&&st!=Stretch.ARRIVAL?"stopped":"general";
            line=take(words,who,st,key,true,alive);
            if(line==null&&!key.equals("general"))line=take(words,who,st,"general",true,alive);
            if(line!=null)words.putString("L"+who,"g");
        }
        own.put("Words",words);
        return line==null?"":line;
    }

    // ------------------------------------------------------------------------------------------------ saved
    /** With the stay's run: what the camp last saw, and what of it the room has spoken of. */
    static void save(UntilEvening.Run r,CompoundTag t){t.putInt("Event",r.event);t.putInt("EventDay",r.eventDay);t.putInt("EventN",r.eventN);t.putInt("RoomEvent",r.roomEvent);}
    /** A stay saved before 0.4.796 has seen nothing. */
    static void restore(UntilEvening.Run r,CompoundTag t){
        boolean has=t.contains("EventN");r.eventN=has?t.getInt("EventN"):0;r.event=has?t.getInt("Event"):-1;r.eventDay=has?t.getInt("EventDay"):-1;r.eventAt=-1;
        r.roomEvent=t.contains("RoomEvent")?t.getInt("RoomEvent"):r.eventN;
    }
    /** For tests: a run's record as it would be saved and read back, with or without what the camp saw. */
    public static int[] restored(boolean old){
        var t=new CompoundTag();if(!old){t.putInt("Event",KILLING);t.putInt("EventDay",3);t.putInt("EventN",5);}
        var r=new UntilEvening.Run(BlockPos.ZERO,0);restore(r,t);return new int[]{r.event,r.eventDay,r.eventN};
    }

    // ------------------------------------------------------------------------------------------------ the room and the buses (Task 3)
    /** The room's talk, from {@code room.json}: each day's lines after LowryTexts's, by board index; for a stretch and an event, what one of
     * the six says aloud after it; the six's exchanges on the ride in and the living's on the way out; the crowd's day 19. */
    private record Room(LowryTexts.Room[][] days,LowryTexts.Room[][][] after,List<LowryTexts.Room[]> in,List<LowryTexts.Room[]> out,String[] crowd){}
    private static final Room ROOM=room();
    /** Who a file key is, or -1. */
    static int who(String key){for(int w=0;w<FILES.length;w++)if(FILES[w].equals(key))return w;return -1;}
    private static LowryTexts.Room said(JsonElement e){var o=e.getAsJsonObject();return new LowryTexts.Room(who(o.get("who").getAsString()),o.get("text").getAsString(),o.has("when")?o.get("when").getAsString():"");}
    private static LowryTexts.Room[] list(@Nullable JsonElement e){var out=new ArrayList<LowryTexts.Room>();if(e!=null&&e.isJsonArray())for(var x:e.getAsJsonArray())out.add(said(x));return out.toArray(LowryTexts.Room[]::new);}
    private static List<LowryTexts.Room[]> exchanges(@Nullable JsonElement e){var out=new ArrayList<LowryTexts.Room[]>();if(e!=null&&e.isJsonArray())for(var x:e.getAsJsonArray())out.add(list(x));return out;}
    private static Room room(){
        JsonObject root=null;
        try(var in=LowryWords.class.getResourceAsStream("/the_oldest_house/lowry_words/room.json")){
            if(in!=null)root=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
        }catch(Exception x){TheOldestHouse.LOGGER.error("Lowry's room talk could not be read",x);}
        var days=new LowryTexts.Room[UntilEvening.BOARD.length][];var after=new LowryTexts.Room[Stretch.values().length][EVENTS.length][];
        var d=root!=null&&root.has("days")?root.getAsJsonArray("days"):null;
        for(int i=0;i<days.length;i++)days[i]=d!=null&&i<d.size()?list(d.get(i)):new LowryTexts.Room[0];
        var a=root!=null&&root.has("after")?root.getAsJsonObject("after"):null;
        for(var st:Stretch.values())for(int k=0;k<EVENTS.length;k++){var o=a!=null&&a.has(st.key)?a.getAsJsonObject(st.key):null;after[st.ordinal()][k]=list(o!=null?o.get(EVENTS[k]):null);}
        var crowd=new ArrayList<String>();if(root!=null&&root.has("crowd_last"))for(var x:root.getAsJsonArray("crowd_last"))crowd.add(x.getAsString());
        return new Room(days,after,exchanges(root!=null?root.get("bus_in"):null),exchanges(root!=null?root.get("bus_out"):null),crowd.toArray(String[]::new));
    }
    /** A board day's room talk beyond LowryTexts's, tags kept. */
    public static LowryTexts.Room[] room(int day){return day>=0&&day<ROOM.days().length?ROOM.days()[day]:new LowryTexts.Room[0];}
    /** For tests: what is said after an event in a stretch, tags kept. */
    public static LowryTexts.Room[] after(Stretch st,int event){return event<0||event>=EVENTS.length?new LowryTexts.Room[0]:ROOM.after()[st.ordinal()][event];}
    /** For tests: the exchanges on the ride in, or on the way out. */
    public static List<LowryTexts.Room[]> exchanges(boolean out){return out?ROOM.out():ROOM.in();}
    /** The crowd's day 19, or none. */
    static String[] crowdLast(){return ROOM.crowd();}
    /** Whose tags hold in a run: anyone not gone. */
    static Predicate<String> alive(@Nullable UntilEvening.Run r){return name->{var w=NAMED.get(name);return w==null||r==null||!LowryDeaths.gone(r,w);};}
    /** The next exchange from {@code from} (round again) whose speakers all live by {@code living} and whose tags hold; -1 for none. */
    public static int exchange(boolean out,int from,java.util.function.IntPredicate living,Predicate<String> alive){
        var all=exchanges(out);
        for(int i=0;i<all.size();i++){
            int n=Math.floorMod(from+i,all.size());boolean ok=all.get(n).length>0;
            for(var x:all.get(n))if(x.who()<0||!living.test(x.who())||!holds(x.text(),alive))ok=false;
            if(ok)return n;
        }
        return -1;
    }
    /** In the waking day, once for each thing the camp sees: one of the six, living and up, says aloud what is said after it, if a reader
     * is near enough to hear; true if it was said. Nobody to say it, it goes unsaid. */
    static boolean after(net.minecraft.server.level.ServerLevel l,UntilEvening.Run r){
        if(r.event<0||r.eventDay!=r.day||r.roomEvent>=r.eventN)return false;
        var lines=after(stretch(r.leg,r.day),r.event);var by=LowryPeople.all(l,r.base);var ok=alive(r);
        for(int i=0;i<lines.length;i++){
            var x=lines[Math.floorMod(r.eventN+i,lines.length)];var a=x.who()>=0&&x.who()<by.length?by[x.who()]:null;
            if(a==null||!LowryPeople.up(r,a,x.who())||!holds(x.text(),ok))continue;
            if(!LowryPeople.heard(l,r.base,a))return false;
            r.roomEvent=r.eventN;var t=text(x.text());a.say(LowryTexts.NAMES[x.who()],t);a.speaks(t);return true;
        }
        r.roomEvent=r.eventN;return false;
    }
}
