package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.labyrinth.LowryWords.Stretch;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/** 0.4.796, Until Evening, the camp, part 7: the words (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-7.md). */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening")
@PrefixGameTestTemplate(false)
public final class UntilEveningWordsTests {
    private UntilEveningWordsTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_words_moments") public static void momentsAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_event") public static void eventAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_two") public static void twoAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_after") public static void afterAfter(ServerLevel l){deaf();UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_bus") public static void busAfter(ServerLevel l){deaf();UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_beat_played") public static void playedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_beat_unseen") public static void unseenAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_door") public static void doorAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_crowd") public static void crowdAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_not_theirs") public static void notTheirsAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_unfinished") public static void unfinishedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_stolen") public static void stolenAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_his_coat") public static void hisCoatAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_fire_out") public static void fireOutAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_spared") public static void sparedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_given") public static void givenAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_reader_killed") public static void readerKilledAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_beaten") public static void beatenAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_cope") public static void copeAfter(ServerLevel l){deaf();UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_benny") public static void bennyAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_no_boy") public static void noBoyAfter(ServerLevel l){deaf();UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_no_mother") public static void noMotherAfter(ServerLevel l){deaf();UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_words_struck") public static void struckAfter(ServerLevel l){UntilEveningTests.close();}

    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void speechStaysInsideItsTurn(GameTestHelper h){
        h.assertTrue(SpeechRhythm.cue("…",110)==0,"a pause cannot start speech");
        for(boolean out:new boolean[]{false,true})for(var exchange:LowryWords.exchanges(out))for(var line:exchange){
            long cue=SpeechRhythm.cue(LowryWords.text(line.text()),LowryBusTalk.LINE_EVERY-2);
            int ticks=SpeechRhythm.duration(cue);
            h.assertTrue(ticks<LowryBusTalk.LINE_EVERY,"leave the next speaker room");
            if(ticks==0)continue;
            boolean opens=false;
            for(int t=ticks;t>0;t--)if(SpeechRhythm.mouth(cue,t,0,line.who())>0)opens=true;
            h.assertTrue(opens&&SpeechRhythm.mouth(cue,ticks,0,0)==0&&SpeechRhythm.mouth(cue,0,0,0)==0,
                "a closed mouth before and after "+line.text());
        }
        for(int g:new int[]{LowryPeople.DOZE,LowryPeople.BUNK,LowryPeople.SLEEP,LowryPeople.DEAD,
                LowryPeople.BORNE,LowryPeople.DRAGGED,LowryPeople.FLOOR,LowryPeople.CUT})
            h.assertTrue(LowryPeople.still(g),"quiet gesture "+g);
        h.assertTrue(!LowryPeople.still(LowryPeople.PINNED)&&!LowryPeople.still(LowryPeople.DOWN),"still able to call out");
        h.succeed();
    }

    static final Predicate<String> ALL_LIVE=n->true;
    /** The {@code n}th line of a pool whose tags hold with everyone living, without its tags. */
    static String nth(String[] pool,int n){int k=0;for(var line:pool)if(LowryWords.holds(line,ALL_LIVE)&&k++==n)return LowryWords.text(line);return "";}

    // ------------------------------------------------------------------------------------------------ Task 1: the choosing
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void theStretches(GameTestHelper h){
        h.assertTrue(LowryWords.stretch(LowryRide.Leg.TO_KIOSK,0)==Stretch.ARRIVAL,"the bus in");
        h.assertTrue(LowryWords.stretch(LowryRide.Leg.AT_BAY,1)==Stretch.ARRIVAL,"day 2");
        h.assertTrue(LowryWords.stretch(LowryRide.Leg.AT_BAY,2)==Stretch.COUNTING,"day 4");
        h.assertTrue(LowryWords.stretch(LowryRide.Leg.AT_BAY,5)==Stretch.HUNGER,"day 14");
        h.assertTrue(LowryWords.stretch(LowryRide.Leg.AT_BAY,7)==Stretch.END,"day 19");
        h.assertTrue(LowryWords.stretch(LowryRide.Leg.OUT,7)==Stretch.ROAD,"the bus out");
        h.succeed();
    }
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void stateAndStanding(GameTestHelper h){
        h.assertTrue(LowryWords.state(20,20)==null,"well");
        h.assertTrue("hungry".equals(LowryWords.state(10,12)),"hungry");
        h.assertTrue("cold".equals(LowryWords.state(12,10)),"cold");
        h.assertTrue("weak".equals(LowryWords.state(5,5)),"weak");
        h.assertTrue("failing".equals(LowryWords.state(1,9)),"failing");
        h.assertTrue(LowryWords.standing(0,false)==null,"nothing");
        h.assertTrue("grateful".equals(LowryWords.standing(4,false)),"grateful");
        h.assertTrue("wary".equals(LowryWords.standing(-2,false)),"wary");
        h.assertTrue("afraid".equals(LowryWords.standing(-6,false)),"afraid");
        h.assertTrue("afraid".equals(LowryWords.standing(9,true)),"afraid of one who killed");
        h.succeed();
    }
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void inTurnWithoutRepeats(GameTestHelper h){
        var pool=new String[]{"a","b","c"};long mask=0;var got=new ArrayList<Integer>();int last=-1;
        for(int n=0;n<3;n++){int i=LowryWords.index(pool,mask,last,true,true,ALL_LIVE);got.add(i);mask=LowryWords.said(mask,i,true);last=i;}
        h.assertTrue(got.equals(List.of(0,1,2)),"in order: "+got);
        h.succeed();
    }
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void aSpentPoolComesRound(GameTestHelper h){
        var pool=new String[]{"a","b","c"};
        int i=LowryWords.index(pool,0b111,2,true,true,ALL_LIVE);
        h.assertTrue(i==1,"round again, past the opener and the last: "+i);
        h.assertTrue(LowryWords.said(0b111,i,true)==0b011,"a fresh round, the opener and it said");
        h.assertTrue(LowryWords.index(pool,0b111,2,false,false,ALL_LIVE)==-1,"a moment's pool does not come round");
        h.succeed();
    }
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void tagsHold(GameTestHelper h){
        Predicate<String> odileDead=n->!n.equals("Odile");
        h.assertFalse(LowryWords.holds("[+Odile] She counts.",odileDead),"not once she is dead");
        h.assertTrue(LowryWords.holds("[+Odile] She counts.",ALL_LIVE)&&LowryWords.text("[+Odile] She counts.").equals("She counts."),"while she lives, without the tag");
        h.assertTrue(LowryWords.holds("[-Odile][+Walt] x",odileDead)&&!LowryWords.holds("[-Odile] x",ALL_LIVE),"the reverse");
        h.succeed();
    }
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void anOldStayHasNoEvent(GameTestHelper h){
        var old=LowryWords.restored(true);h.assertTrue(old[0]==-1&&old[1]==-1&&old[2]==0&&old[3]==-1,"nothing seen: "+java.util.Arrays.toString(old));
        var now=LowryWords.restored(false);h.assertTrue(now[0]==LowryWords.KILLING&&now[1]==3&&now[2]==5&&now[3]==LowryPeople.RO,"kept: "+java.util.Arrays.toString(now));
        h.succeed();
    }

    /** Day 4, the reader inside, the six in their seats, fed and warm. */
    static GameTestSequence day4(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix){
        var l=f.level(P);
        return (c.length>1?UntilEveningPeopleTests.insideAll(h,f,c,prefix):UntilEveningPeopleTests.inside(h,f,c,prefix))
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),2))
            .thenWaitUntil(()->{for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)h.assertTrue(UntilEveningPeopleTests.placed(f,w),"in their seats: "+w);})
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.allStrong(b);LowryRation.done(b);});
    }
    /** Walt hungry: a general line, then a hungry one, then general, then hungry. */
    @GameTest(template="empty",batch="until_evening_words_moments",timeoutTicks=4000)
    public static void momentsAlternate(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();int w=LowryPeople.WALT;
        var seq=day4(h,f,c,"wordsmoments").thenExecute(()->{LowryBox.need(f.base(P),w,10);h.assertTrue("hungry".equals(LowryWords.state(10,LowryHours.warmth(f.base(P),w))),"hungry");});
        for(int n=0;n<4;n++)seq=seq.thenExecute(()->{var a=UntilEveningPeopleTests.talkTo(f,c[0],w);heard.add(a.lastSaid());}).thenIdle(5);
        seq.thenExecute(()->{
            var g=LowryWords.pool(w,Stretch.COUNTING,"general");var m=LowryWords.pool(w,Stretch.COUNTING,"hungry");
            h.assertTrue(heard.equals(List.of(nth(g,0),nth(m,0),nth(g,1),nth(m,1))),"general, hungry, general, hungry: "+heard);
        }).thenSucceed();
    }
    /** A death seen: Odile's next line is of it, and the one after is not. */
    @GameTest(template="empty",batch="until_evening_words_event",timeoutTicks=4000)
    public static void theEventFirst(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();int w=LowryPeople.ODILE;
        day4(h,f,c,"wordsevent")
            .thenExecute(()->{var a=UntilEveningPeopleTests.talkTo(f,c[0],w);heard.add(a.lastSaid());LowryWords.saw(f.base(P),LowryWords.DEATH);})
            .thenIdle(5)
            .thenExecute(()->heard.add(UntilEveningPeopleTests.talkTo(f,c[0],w).lastSaid()))
            .thenIdle(5)
            .thenExecute(()->heard.add(UntilEveningPeopleTests.talkTo(f,c[0],w).lastSaid()))
            .thenExecute(()->{
                var death=LowryWords.pool(w,Stretch.COUNTING,"death");
                h.assertTrue(heard.get(1).equals(nth(death,0)),"of the death: "+heard);
                for(var line:death)h.assertFalse(heard.get(2).equals(LowryWords.text(line)),"and then not: "+heard);
            }).thenSucceed();
    }
    /** Each reader their own turn: the second's first line from Ro is his opener, after the first has heard two. */
    @GameTest(template="empty",batch="until_evening_words_two",timeoutTicks=4000)
    public static void eachReaderTheirOwnTurn(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var heard=new ArrayList<String>();int w=LowryPeople.RO;
        day4(h,f,c,"wordstwo")
            .thenExecute(()->UntilEveningPeopleTests.talkTo(f,c[0],w)).thenIdle(5)
            .thenExecute(()->UntilEveningPeopleTests.talkTo(f,c[0],w)).thenIdle(5)
            .thenExecute(()->heard.add(UntilEveningPeopleTests.talkTo(f,c[1],w).lastSaid()))
            .thenExecute(()->h.assertTrue(heard.get(0).equals(nth(LowryWords.pool(w,Stretch.COUNTING,"general"),0)),"the opener: "+heard))
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ Task 2: the words
    static final String[] SIX={"walt","odile","benny","ro","tran","daniel"};
    static final String[] STATES={"hungry","cold","weak","failing"},STANDINGS={"grateful","wary","afraid"},EVENTS={"death","beating","meal","killing"};
    static int n(int who,Stretch st,String key){return LowryWords.pool(who,st,key).length;}
    static void atLeast(GameTestHelper h,List<String> short_,int who,Stretch st,String key,int n){if(n(who,st,key)<n)short_.add(LowryWords.file(who)+"."+st.key+"."+key+" "+n(who,st,key)+"<"+n);}
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void everyPoolIsFull(GameTestHelper h){
        var short_=new ArrayList<String>();
        for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)for(var st:Stretch.values()){
            if(w==LowryPeople.WALT&&st==Stretch.ROAD)continue;
            atLeast(h,short_,w,st,"general",10);for(var k:STANDINGS)atLeast(h,short_,w,st,k,2);
            // 0.4.826: on days 1 and 2 nobody dies but by a reader's hand, and before day 10 nobody is eaten (noWordsForWhatCannotCome).
            if(st==Stretch.ARRIVAL)for(var k:new String[]{"beating","killing"})atLeast(h,short_,w,st,k,2);
            if(st!=Stretch.ARRIVAL)for(var k:STATES)atLeast(h,short_,w,st,k,2);
            if(st!=Stretch.ARRIVAL&&st!=Stretch.ROAD)for(var k:EVENTS)if(st!=Stretch.COUNTING||!k.equals("meal"))atLeast(h,short_,w,st,k,2);
            if(w==LowryPeople.TRAN&&st!=Stretch.ARRIVAL)atLeast(h,short_,w,st,"alone",6);
        }
        for(int w=LowryPeople.RUDD;w<=LowryPeople.ADA;w++)for(var st:Stretch.values()){
            if(st==Stretch.ROAD&&w!=LowryPeople.RUDD&&w!=LowryPeople.LYLE)continue;
            atLeast(h,short_,w,st,"general",8);
            if(w==LowryPeople.GIL&&st!=Stretch.ARRIVAL&&st!=Stretch.ROAD)atLeast(h,short_,w,st,"stopped",6);
        }
        atLeast(h,short_,LowryPeople.DRIVER,Stretch.ARRIVAL,"general",8);atLeast(h,short_,LowryPeople.DRIVER,Stretch.ROAD,"general",8);
        atLeast(h,short_,LowryPeople.CLERK,Stretch.ARRIVAL,"general",8);
        h.assertTrue(short_.isEmpty(),"short: "+short_);
        h.assertTrue(nth(LowryWords.pool(LowryPeople.DRIVER,Stretch.ARRIVAL,"general"),0).equals(LowryTexts.DRIVER_MOVING),"the driver's opener");
        h.succeed();
    }
    /** Every line, by where it is: who.stretch.pool[i]. */
    static HashMap<String,String> every(){
        var out=new HashMap<String,String>();
        for(int w=0;w<=LowryPeople.CLERK;w++)for(var st:Stretch.values())for(var k:LowryWords.POOLS){var p=LowryWords.pool(w,st,k);for(int i=0;i<p.length;i++)out.put(LowryWords.file(w)+"."+st.key+"."+k+"["+i+"]",p[i]);}
        return out;
    }
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void noLineTwice(GameTestHelper h){
        var seen=new HashMap<String,String>();var twice=new ArrayList<String>();
        for(var e:every().entrySet()){var k=LowryWords.text(e.getValue()).toLowerCase();var was=seen.put(k,e.getKey());if(was!=null)twice.add(was+" & "+e.getKey());}
        h.assertTrue(twice.isEmpty(),"twice: "+twice);h.succeed();
    }
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void shortAndPlain(GameTestHelper h){
        var bad=new ArrayList<String>();
        for(var e:every().entrySet()){var t=LowryWords.text(e.getValue());if(t.isBlank()||t.length()>140||t.contains("—")||t.contains("–")||t.contains(";")||t.contains("[")||t.contains("\""))bad.add(e.getKey()+": "+t);}
        h.assertTrue(bad.isEmpty(),"not plain: "+bad);h.succeed();
    }
    // ------------------------------------------------------------------------------------------------ the final review of part 7
    /** A beating watched to its end is one the camp saw. */
    @GameTest(template="empty",batch="until_evening_words_beat_played",timeoutTicks=3000)
    public static void aPlayedBeatingIsSeen(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningBeatTests.watched(h,f,c,"wordsbeatplayed")
            .thenExecute(()->h.assertTrue(LowryBeat.beat(f.base(P),LowryPeople.RO,UntilEveningBeatTests.BY,false),"queued"))
            .thenWaitUntil(()->h.assertTrue(UntilEveningBeatTests.falling(f.base(P),1),"the blows falling"))
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0,"done"))
            .thenExecute(()->h.assertTrue(LowryWords.event(f.base(P))==LowryWords.BEATING,"seen: "+LowryWords.event(f.base(P))))
            .thenSucceed();
    }
    /** A beating done out of the reader's sight is one the camp saw all the same. */
    @GameTest(template="empty",batch="until_evening_words_beat_unseen",timeoutTicks=3000)
    public static void anUnwatchedBeatingIsSeen(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningBeatTests.watched(h,f,c,"wordsbeatunseen")
            .thenExecute(()->{UntilEveningSceneTests.facingTheBayDoor(f,c[0]);h.assertTrue(LowryBeat.beat(f.base(P),LowryPeople.RO,UntilEveningBeatTests.BY,false),"queued");})
            .thenIdle(2)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBeat.beatings(b)==0,"done at once");
                h.assertTrue(LowryWords.event(b)==LowryWords.BEATING,"seen: "+LowryWords.event(b));})
            .thenSucceed();
    }
    /** The six speak of their own camp's dead: another camp's dead, or one who walked down the cut, are not theirs to speak of; 0.4.826: one
     * a reader struck dead was killed. */
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void whoseDeathIsSeen(GameTestHelper h){
        h.assertTrue(LowryDeaths.seen(LowryPeople.WALT,LowryDeaths.HUNGER)==LowryWords.DEATH,"Walt of hunger");
        h.assertTrue(LowryDeaths.seen(LowryPeople.RO,LowryDeaths.BEATEN)==LowryWords.DEATH,"Ro beaten to death");
        h.assertTrue(LowryDeaths.seen(LowryPeople.RO,LowryDeaths.STRUCK)==LowryWords.KILLING,"Ro struck by a reader");
        h.assertTrue(LowryDeaths.seen(LowryPeople.TRAN,LowryDeaths.KILLED)==LowryWords.KILLING,"Mrs. Tran held down");
        h.assertTrue(LowryDeaths.seen(LowryPeople.GIL,LowryDeaths.TAKEN)==-1,"Gil is Sumner Falls's");
        h.assertTrue(LowryDeaths.seen(LowryPeople.ADA,LowryDeaths.SICK)==-1,"Ada is Corliss's");
        h.assertTrue(LowryDeaths.seen(LowryPeople.MARNIE,LowryDeaths.CUT)==-1,"Marnie walked");
        h.assertTrue(LowryDeaths.seen(LowryPeople.GANNETT_D,LowryDeaths.KILLED)==-1,"Gannett's killing is theirs");
        h.assertTrue(LowryDeaths.seen(LowryPeople.COPE,LowryDeaths.STRUCK)==-1,"Cope struck by a reader");
        h.succeed();
    }
    /** Every line the room says: the old table, room.json's days and after-lines, and the way out's exchanges, by where it is. */
    static java.util.LinkedHashMap<String,LowryTexts.Room> roomLines(){
        var out=new java.util.LinkedHashMap<String,LowryTexts.Room>();
        for(int d=0;d<UntilEvening.BOARD.length;d++){
            var o=LowryTexts.room(d);for(int i=0;i<o.length;i++)out.put("table."+d+"["+i+"]",o[i]);
            var m=LowryWords.room(d);for(int i=0;i<m.length;i++)out.put("room.days."+d+"["+i+"]",m[i]);
        }
        for(var st:Stretch.values())for(int k=0;k<4;k++){var a=LowryWords.after(st,k);for(int i=0;i<a.length;i++)out.put("room.after."+st.key+"."+k+"["+i+"]",a[i]);}
        var ex=LowryWords.exchanges(true);for(int n=0;n<ex.size();n++)for(int i=0;i<ex.get(n).length;i++)out.put("room.bus_out."+n+"["+i+"]",ex.get(n)[i]);
        return out;
    }
    /** A room line naming one who can be dead carries a tag for them, as the pools do. */
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void theRoomNamesOnlyTheLiving(GameTestHelper h){
        var mortal=new java.util.LinkedHashMap<String,Pattern>();
        for(var n:new String[]{"Walt","Odile","Ro","Gil","Marnie","Lyle","Ada","Ruth"})mortal.put(n,Pattern.compile("\\b"+n+"\\b"));
        mortal.put("Tran",Pattern.compile("\\bMrs\\. Tran\\b"));mortal.put("Daniel",Pattern.compile("\\bDaniel\\b|\\bthe boy\\b"));
        var self=new String[]{"Walt","Odile","Benny","Ro","Tran","Daniel","Rudd","Dena","Cope","Gil","Marnie","Lyle","Ada"};var bad=new ArrayList<String>();
        for(var e:roomLines().entrySet()){
            var line=e.getValue().text();var t=LowryWords.text(line);int w=e.getValue().who();
            for(var m:mortal.entrySet()){
                if(w>=0&&w<self.length&&self[w].equals(m.getKey()))continue;
                if(m.getValue().matcher(t).find()&&!line.contains("[+"+m.getKey()+"]")&&!line.contains("[-"+m.getKey()+"]"))bad.add(e.getKey()+": "+line);
            }
            var tags=TAG.matcher(line);while(tags.find())if(!mortal.containsKey(tags.group(2))&&!java.util.Set.of("Benny","Rudd","Dena","Cope").contains(tags.group(2))&&LowryWords.fact(tags.group(2))==null)bad.add(e.getKey()+": unknown tag "+tags.group(2));
        }
        h.assertTrue(bad.isEmpty(),"untagged: "+bad);h.succeed();
    }
    /** Nobody says the story's rule aloud as if it were a saying of theirs. */
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void nobodySpeaksTheRule(GameTestHelper h){
        var bad=new ArrayList<String>();for(var e:every().entrySet())if(LowryWords.text(e.getValue()).toLowerCase().contains("always lives"))bad.add(e.getKey());
        h.assertTrue(bad.isEmpty(),"the rule aloud: "+bad);h.succeed();
    }
    /** What Rudd wants of Lyle on the way out is his silence: no gifts, no "just for me", no hand on him. */
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void whatRuddWantsIsSilence(GameTestHelper h){
        var bad=new ArrayList<String>();
        for(var e:every().entrySet()){var t=LowryWords.text(e.getValue()).toLowerCase();
            if(t.contains("charger")||t.contains("just for me")||t.contains("paid for him")||t.contains("look out for me"))bad.add(e.getKey()+": "+t);}
        h.assertTrue(bad.isEmpty(),"Rudd and Lyle: "+bad);h.succeed();
    }

    static final Pattern TAG=Pattern.compile("\\[([+-])([A-Za-z]+)\\]");
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void tagsAreNames(GameTestHelper h){
        var names=java.util.Set.of("Walt","Odile","Benny","Ro","Tran","Daniel","Rudd","Dena","Cope","Gil","Marnie","Lyle","Ada","Ruth");var bad=new ArrayList<String>();
        for(var e:every().entrySet()){var m=TAG.matcher(e.getValue());while(m.find())if(!names.contains(m.group(2))&&LowryWords.fact(m.group(2))==null)bad.add(e.getKey()+": "+m.group(2));}
        h.assertTrue(bad.isEmpty(),"unknown tags: "+bad);h.succeed();
    }
    /** A line naming one who can be dead carries a tag for them, but for one speaking of themselves, and Mrs. Tran's general pool (said
     * only while the boy lives) naming him. */
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void noUntaggedNameOfTheMortal(GameTestHelper h){
        var mortal=new java.util.LinkedHashMap<String,Pattern>();
        for(var n:new String[]{"Walt","Odile","Ro","Gil","Marnie","Lyle","Ada","Ruth"})mortal.put(n,Pattern.compile("\\b"+n+"\\b"));
        mortal.put("Tran",Pattern.compile("\\bMrs\\. Tran\\b"));mortal.put("Daniel",Pattern.compile("\\bDaniel\\b|\\bthe boy\\b"));
        var self=new String[]{"Walt","Odile","Benny","Ro","Tran","Daniel","Rudd","Dena","Cope","Gil","Marnie","Lyle","Ada"};var bad=new ArrayList<String>();
        for(int w=0;w<=LowryPeople.CLERK;w++)for(var st:Stretch.values())for(var k:LowryWords.POOLS)for(var line:LowryWords.pool(w,st,k)){
            var t=LowryWords.text(line);
            for(var e:mortal.entrySet()){
                if(w<self.length&&self[w].equals(e.getKey()))continue;
                if(w==LowryPeople.TRAN&&k.equals("general")&&e.getKey().equals("Daniel"))continue;
                if(e.getValue().matcher(t).find()&&!line.contains("[+"+e.getKey()+"]")&&!line.contains("[-"+e.getKey()+"]"))bad.add(LowryWords.file(w)+"."+st.key+"."+k+": "+line);
            }
        }
        h.assertTrue(bad.isEmpty(),"untagged: "+bad);h.succeed();
    }

    // ------------------------------------------------------------------------------------------------ Task 3: the room and the buses
    /** What a test listens for, taken off after its batch. */
    private static java.util.function.BiConsumer<LiteraryActor,String> ear;
    static void deaf(){if(ear!=null){LiteraryActor.SAID.remove(ear);ear=null;}}
    static void listen(java.util.function.BiConsumer<LiteraryActor,String> e){deaf();ear=e;LiteraryActor.SAID.add(e);}
    static final int SIXES=LowryPeople.DANIEL+1;

    /** Each day's room talk about ten lines, day 19's six; three or more lines after each thing seen, each by one of the six; four or more
     * exchanges each way, of two to four lines, the ride in's among the six. */
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void theRoomGrows(GameTestHelper h){
        var thin=new ArrayList<String>();
        for(int d=0;d<UntilEvening.BOARD.length;d++){int n=LowryTexts.room(d).length+LowryWords.room(d).length;if(n<(d<UntilEvening.LAST?10:6))thin.add(d+": "+n);}
        h.assertTrue(thin.isEmpty(),"thin days: "+thin);
        for(var st:new Stretch[]{Stretch.COUNTING,Stretch.HUNGER,Stretch.END})for(int k=0;k<4;k++){
            if(st==Stretch.COUNTING&&k==LowryWords.MEAL)continue;
            var a=LowryWords.after(st,k);h.assertTrue(a.length>=3,"after "+st.key+" "+k+": "+a.length);
            for(var x:a)h.assertTrue(x.who()>=0&&x.who()<SIXES,"said by one of the six: "+x.text());
        }
        h.assertTrue(LowryWords.exchanges(false).size()>=4&&LowryWords.exchanges(true).size()>=4,"four exchanges each way");
        for(var ex:LowryWords.exchanges(false)){
            h.assertTrue(ex.length>=2&&ex.length<=4,"two to four lines");
            for(var x:ex)h.assertTrue(x.who()>=0&&x.who()<SIXES,"among the six: "+x.text());
        }
        for(var ex:LowryWords.exchanges(true)){h.assertTrue(ex.length>=2&&ex.length<=4,"two to four lines");for(var x:ex)h.assertTrue(x.who()>=0,"someone: "+x.text());}
        h.succeed();
    }
    /** On the way out an exchange whose speaker is dead is passed over. */
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void theLivingTalkOnTheWayOut(GameTestHelper h){
        var all=LowryWords.exchanges(true);int first=all.get(0)[0].who();
        h.assertTrue(LowryWords.exchange(true,0,w->true,ALL_LIVE)==0,"in turn, from the first");
        int n=LowryWords.exchange(true,0,w->w!=first,ALL_LIVE);
        h.assertTrue(n>0,"passed over: "+n);
        for(var x:all.get(n))h.assertTrue(x.who()!=first,"nobody dead speaks: "+x.text());
        h.assertTrue(LowryWords.exchange(true,0,w->false,ALL_LIVE)==-1,"nobody living, nothing said");
        h.succeed();
    }
    /** A beating seen: within the room's talk gap one of the six, living, says aloud what is said after one, and only once. */
    @GameTest(template="empty",batch="until_evening_words_after",timeoutTicks=4000)
    public static void afterAnEvent(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();var lines=new java.util.HashSet<String>();
        for(var x:LowryWords.after(Stretch.COUNTING,LowryWords.BEATING))lines.add(LowryWords.text(x.text()));
        day4(h,f,c,"wordsafter")
            .thenExecute(()->{listen((a,t)->{if(lines.contains(t))heard.add(t);});LowryWords.saw(f.base(P),LowryWords.BEATING);})
            .thenWaitUntil(()->h.assertTrue(heard.size()==1,"said after it"))
            .thenIdle(LowryPeople.TALK_GAP*2+20)
            .thenExecute(()->h.assertTrue(heard.size()==1,"once: "+heard))
            .thenSucceed();
    }
    /** On the ride to the kiosk the six talk among themselves: a reader on the coach hears an exchange begun within 900 ticks. */
    @GameTest(template="empty",batch="until_evening_words_bus",timeoutTicks=3000)
    public static void theSixTalkOnTheBus(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();var lines=new java.util.HashSet<String>();long[] from={0};
        for(var ex:LowryWords.exchanges(false))for(var x:ex)lines.add(LowryWords.text(x.text()));
        var speakers=new ArrayList<LiteraryActor>();
        UntilEveningTests.riding(h,f,c,"wordsbus")
            .thenExecute(()->{from[0]=f.level(P).getGameTime();listen((a,t)->{if(lines.contains(t)&&c[0]!=null&&c[0].distanceTo(a)<=24){heard.add(t);speakers.add(a);}});})
            .thenWaitUntil(()->h.assertTrue(heard.size()>=2,"an exchange heard: "+heard))
            .thenExecute(()->{
                var actor=speakers.getLast();
                h.assertTrue(actor.speaking()>0&&SpeechRhythm.duration(actor.rhythm())<LowryBusTalk.LINE_EVERY,"the current passenger owns the cue");
                actor.hush();
                h.assertTrue(actor.speaking()==0&&!actor.saying(),"interrupt the line and its mouth together");
            })
            .thenExecute(()->h.assertTrue(f.level(P).getGameTime()-from[0]<=900+LowryBusTalk.LINE_EVERY*3,"within 900 ticks: "+(f.level(P).getGameTime()-from[0])))
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ 0.4.826: only what has happened
    /** One line of Lowry's: where it is, whose it is, the stretch and the first day index it can be said on, its pool, and its text with tags. */
    record Line(String at,String who,Stretch st,int day,String pool,String text){}
    /** Every line of the pools, the room's talk, both rides' exchanges and the crowd's days. */
    static List<Line> all(){
        var out=new ArrayList<Line>();int[] first={0,2,4,6,7};
        for(int w=0;w<=LowryPeople.CLERK;w++)for(var st:Stretch.values())for(var k:LowryWords.POOLS){var p=LowryWords.pool(w,st,k);
            for(int i=0;i<p.length;i++)out.add(new Line(LowryWords.file(w)+"."+st.key+"."+k+"["+i+"]",LowryWords.file(w),st,first[st.ordinal()],k,p[i]));}
        for(int d=0;d<UntilEvening.BOARD.length;d++){var st=LowryWords.stretch(LowryRide.Leg.AT_BAY,d);room(out,"table."+d,st,d,"table",LowryTexts.room(d));room(out,"room.days."+d,st,d,"room",LowryWords.room(d));}
        for(var st:Stretch.values())for(int k=0;k<EVENTS.length;k++)room(out,"room.after."+st.key+"."+EVENTS[k],st,first[st.ordinal()],EVENTS[k],LowryWords.after(st,k));
        for(boolean way:new boolean[]{false,true}){int n=0;for(var ex:LowryWords.exchanges(way))room(out,(way?"room.bus_out.":"room.bus_in.")+n++,way?Stretch.ROAD:Stretch.ARRIVAL,way?7:0,way?"bus_out":"bus_in",ex);}
        for(int d=0;d<UntilEvening.BOARD.length;d++){int i=0;for(var line:LowryTexts.crowd(d))out.add(new Line("crowd."+d+"["+i+++"]","crowd",LowryWords.stretch(LowryRide.Leg.AT_BAY,d),d,"crowd",line));}
        return out;
    }
    private static void room(List<Line> out,String at,Stretch st,int day,String pool,LowryTexts.Room[] lines){
        for(int i=0;i<lines.length;i++){var f=LowryWords.file(lines[i].who());out.add(new Line(at+"["+i+"]",f==null?"crowd":f,st,day,pool,lines[i].text()));}
    }
    /**
     * Something a line may tell that need not have happened in this stay by the day it is said: the stretches it is looked for in (A, C, H,
     * E and O, the first letters of theirs, and O the road out), whose lines and which pools (after a "-", all but those; empty, all), the
     * day index from which it is sure (99 never), the tags that hold such a line back, and the words that tell it.
     */
    private record Told(String what,String in,String who,String pools,int sure,String tags,Pattern by){
        Told(String what,String in,String who,String pools,int sure,String tags,String by){this(what,in,who,pools,sure,tags,Pattern.compile(by,Pattern.CASE_INSENSITIVE));}
        static boolean of(String list,String one){return list.isEmpty()||(list.charAt(0)=='-')!=List.of(list.replace("-","").split(" ")).contains(one);}
        boolean in(Line x){return in.indexOf("ACHEO".charAt(x.st().ordinal()))>=0&&x.day()<sure&&of(who,x.who())&&of(pools,x.pool());}
        boolean says(String text){return by.matcher(text).find();}
        boolean tagged(String line){var t=TAG.matcher(line);var mine=List.of(tags.split(" "));while(t.find())if(mine.contains(t.group(2)))return true;return false;}
    }
    private static final String OURS="walt odile benny ro tran daniel";
    static final List<Told> TOLD=List.of(
        new Told("what the loudspeaker says, before it has spoken","A","-driver clerk","",99,"spoke walked","\\bevening\\b"),
        new Told("the one who walked down the cut","A","","-room table",99,"walked","walks down|walked (down|out)|went down the cut"),
        new Told("the camps, before day 2","A","","",1,"camps","\\bcamps?\\b|own wall|picking a wall|\\b(our|your) machine\\b|^ours has|corliss wall"),
        new Told("the terminal, on the ride to it","A",OURS,"-bus_in room table grateful beating",99,"bay camps spoke took robbed box",
            "\\b(these|two|sleeping in) chairs\\b|\\bclock's\\b|up the doors|up to the window|bus station|\\bin here\\b|draw this place|sack guy|guy with the sack|(one day|to the wall|to a wall|been) here|to (the|a) wall|\\bthe machine\\b|sit and wait for a bus"),
        new Told("the staff door broken in, and Corliss behind it","ACH","-driver clerk","",5,"door taken",
            "\\bstaff door\\b|(?<!out )\\b(that|their) door\\b|\\bdoor's (broken|off|open)|the door in the back|(?<!room )(?<!heat )\\bin back\\b|\\bback (there|rooms?)\\b|warm room|\\bkettle\\b|\\bcouch\\b|fire extinguisher|warm in (here|there)|table in here|pot going|in the back now|(there's a|a) chair for you|come in if you bring|smell (that|from)|shut the door behind|^(warm|inside|hot plate|kettle's on|meat|eat)\\.$"),
        new Told("the dead cut up and eaten","ACHE","","-meal",7,"ate cut door taken given picked hand burned",
            "\\beat(ing|en)? (the dead|its dead|somebody (?!who)|people)|could eat a person|\\bcook(ed|ing)\\b.*\\b(somebody|person|dead|dinner)\\b|cook(ed|ing) and|they've been cooking|cut(ting)? (somebody |them )?up\\b|one who cuts|box cutter|the cutting\\b|people meat|more meat|it's meat\\b|if i eat it|what i fed him|carried a body through"),
        new Told("the last of Gannett's, killed by Corliss","ACHE","","",99,"raid","i only held an arm|faces while you do it|^(next one|hold him)\\.$|corliss isn't asking"),
        new Told("one of them held down and struck with a slat","ACHE","","",99,"slat held picked raid hand","with a slat|\\b(the|that) slat\\b|two hold\\b|\\bthey pick\\b|picked one|(get|gets) picked|people get picked|held .* down|with a stick"),
        new Told("Walt's letter","ACHEO","walt","",99,"letter finished sent",
            "\\bletter\\b(?! of your own)|\\bpages? now\\b|second page|\\b(i'm|keep) writing\\b|\\bi (write|wrote)\\b|\\bi (tell|told) her\\b|\\bpaper\\b|\\bfinish(ed)? it\\b|it's finished|last page|see the page"),
        new Told("Walt's letter","ACHEO","-walt","",99,"letter finished sent","walt.*\\bletter\\b|old man with the letter"),
        new Told("the beating Gil took","ACHE","","-stopped beating",99,"gil gilbeaten gilfed stand",
            "(went|go) at gil|look(ed)? at gil|beat that man|hit a man|\\b(my|the) ribs\\b(?! through)|at first light|cope's coat|happened to that man|hand right in the machine|in front of my kids|didn't take anything|stood there and watched|wasn't worth this morning|gil some water|an understanding now|dad, lie still|been near your box|who sits near me|came by after|near their wall again|^he'll live|hand over my eyes|sit up now"),
        new Told("blows on Gil, if nobody stood in front of him","ACHE","","-stopped beating",99,"gilbeaten gilfed",
            "beat that man|hit a man|\\b(my|the) ribs\\b(?! through)|in front of my kids|sit(ting)? up now\\. (i couldn't|lying)"),
        new Told("what this reader gave","ACHEO","","grateful",99,"fed fedboy burned",
            "you (fed|gave|put food|keep feeding)|you('re|'ve been) feeding|for the food|kept me fed|kept (that|the) fire|kept me by the fire|\\bas extra\\b|some of yours|you gave something|long enough to finish|straight to the boy"),
        new Told("what this reader took","ACHEO","","wary afraid",99,"took box robbed",
            "you took|what you took|you've been (taking|in)|your hand went|take from (me|us) again|in the box last|light fingers|gone from my bag|walked off|take anything else|(count|share).*(off|bigger|yours|short)|short this morning|light on the box|you took stuff|eating somebody's share|borrowed things|who's in the box|took too much"),
        new Told("whom this reader struck","ACHEO","","wary afraid",99,"hit","you hit (?!me, i)|\\bhit (me again|again|people|really|hard)|going to hit|didn't have to hit|hit anybody else|you hurt"),
        new Told("the first of them to die","AC","","death killing",99,"first","first one\\b(?!, fine)|it's started"),
        new Told("the dark, once the doors are open","E","-walt","-room table crowd",99,"open dark",
            "when (the|those) (doors open|bus comes)|nobody's coming|bay doors|before the driver|(?<!wake )in the dark|lights (went|are)|lights out|it's dark|too dark|bus stuck|to see that bus|bus is coming|dark back here"),
        new Told("the camp's fire, burning","E",OURS,"",99,"fire burned","\\b(by|near(er|est)?|closer to|back to|as far as|us and|in) the fire|see the fire from|fire's yours|that fire go out"),
        new Told("his mother","ACHEO","daniel","",99,"Tran mother","\\bmom\\b|\\bmama\\b"),
        new Told("their father","CHEO","marnie lyle","-table",99,"Gil","\\bdad\\b"),
        new Told("her boy","HEO","tran","-general",99,"Daniel Walt boyout","\\bhe('s|'ll|'d)?\\b|\\bhim\\b|\\bhis\\b|(?<!rest of )\\bus\\b|\\bours\\b"),
        new Told("the boy's chair, while he still lies in it","HE","tran","alone",99,"boyout","his chair"),
        new Told("the boy's coat, which a reader may have","HE","tran","alone",99,"boycoat","his coat"),
        new Told("a beating for taking","ACHE","","beating",99,"taking","thief|steal|caught|taking|takes anything|was taken|over (food|crackers|a mouthful)|for (one more|a mouthful)|cracker costs|out of the box|box comes up|take from this camp"),
        new Told("what the one killed said to it","HE","","killing meal death",99,"held given refused slat quiet","they said no|said no, and|they said yes|asked, and|nobody asked|asked them|never said yes|did anybody ask|heard them say"),
        new Told("how one was killed","ACHE","","killing",99,"held","(held|hold|made).* (down|lie down)|\\bslat\\b|hit with a stick|two hold|^i held"));
    /** 0.4.826: nobody at Lowry tells of a thing this stay need not have come to by the day they say it, but behind a tag that waits for it. */
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void nobodyTellsWhatHasNotHappened(GameTestHelper h){
        var bad=new ArrayList<String>();var n=new java.util.LinkedHashMap<String,Integer>();
        for(var t:TOLD)for(var x:all())if(t.in(x)&&t.says(LowryWords.text(x.text()))&&!t.tagged(x.text())){n.merge(t.what(),1,Integer::sum);bad.add(x.at()+" ("+t.what()+"): "+x.text());}
        h.assertTrue(bad.isEmpty(),bad.size()+" lines tell what need not have happened: "+n+" "+bad);h.succeed();
    }
    /** 0.4.826: a tag in small letters is something that happens in a stay, and does its work where it stands: what it waits for can come by
     * the last day its line is said on, and what it is the lack of has not come for certain by the first. What the room says to itself
     * asks nothing of any reader's record, and what the camp last saw is asked only of the lines said of it. */
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void everyTagIsAThingThatHappens(GameTestHelper h){
        var bad=new ArrayList<String>();int[] last={1,3,5,7,7};
        for(var x:all()){
            boolean room=x.at().startsWith("room.")||x.at().startsWith("table."),of=List.of(EVENTS).contains(x.pool()),day=x.pool().equals("room")||x.pool().equals("table")||x.pool().equals("crowd");
            var m=TAG.matcher(x.text());while(m.find()){
                var tag=m.group(2);if(Character.isUpperCase(tag.charAt(0)))continue;
                var f=LowryWords.fact(tag);String why=f==null?"nothing sets it":m.group(1).equals("+")&&f[1]>(day?x.day():last[x.st().ordinal()])?"it cannot have happened yet"
                    :m.group(1).equals("-")&&f[2]<=x.day()?"it has always happened":room&&f[0]==LowryWords.READER?"said to nobody":!of&&f[0]==LowryWords.SEEN?"not said of what was seen":null;
                if(why!=null)bad.add(x.at()+" ("+tag+": "+why+"): "+x.text());
            }
        }
        h.assertTrue(bad.isEmpty(),"tags that do nothing: "+bad);h.succeed();
    }
    /** 0.4.826: before day 10 nobody is eaten, and on days 1 and 2 nobody dies but by a reader's hand: there are no words for either. */
    @GameTest(template="empty",batch="until_evening_words_pure",timeoutTicks=200)
    public static void noWordsForWhatCannotCome(GameTestHelper h){
        var bad=new java.util.TreeMap<String,Integer>();
        for(var x:all())if(x.pool().equals("meal")&&(x.st()==Stretch.ARRIVAL||x.st()==Stretch.COUNTING)||x.pool().equals("death")&&x.st()==Stretch.ARRIVAL)
            bad.merge(x.at().replaceAll("\\[\\d+]$",""),1,Integer::sum);
        h.assertTrue(bad.isEmpty(),"lines nobody can ever hear: "+bad);h.succeed();
    }

    /** {@code rounds} visits by the reader to each of {@code who}, all in a tick each round, any panel closed: "Name: what they said". */
    static GameTestSequence visits(GameTestSequence s,LiteraryTests.Fixture f,ServerPlayer[] c,int rounds,List<String> heard,int... who){
        for(int n=0;n<rounds;n++)s=s.thenExecute(()->{
            for(int w:who){Talk.close(c[0]);var a=UntilEveningPeopleTests.talkTo(f,c[0],w);heard.add(LowryTexts.NAMES[w]+": "+a.lastSaid());}
            Talk.close(c[0]);
        }).thenIdle(5);
        return s;
    }
    static String said(String heard){return heard.substring(heard.indexOf(": ")+2);}
    /** The texts of one of a person's pools. */
    static java.util.Set<String> texts(int who,Stretch st,String key){var out=new java.util.HashSet<String>();for(var x:LowryWords.pool(who,st,key))out.add(LowryWords.text(x));return out;}

    /** 0.4.826: on day 10 of a camp kept fed, all six living: nobody with words of their own speaks of the staff door broken in, of Corliss
     * behind it, or of the dead cut up and eaten; but for what is said of that door while it is still shut. */
    @GameTest(template="empty",batch="until_evening_words_door",timeoutTicks=4000)
    public static void theStaffDoorIsStillShut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();
        var who=new int[LowryPeople.ADA+1];for(int w=0;w<who.length;w++)who[w]=w;
        visits(UntilEveningStealTests.day10(h,f,c,"wordsdoor",2),f,c,16,heard,who)
            .thenExecute(()->{
                h.assertTrue(UntilEvening.day(f.base(P))==4,"day 10");
                var shut=new java.util.HashSet<String>();for(var x:all())if(x.text().contains("[-door]"))shut.add(LowryWords.text(x.text()));
                var bad=new java.util.LinkedHashSet<String>();
                for(var x:heard)for(var t:TOLD)if((t.tags().startsWith("door")||t.tags().startsWith("ate"))&&t.says(said(x))&&!shut.contains(said(x)))bad.add(x);
                h.assertTrue(bad.isEmpty(),bad.size()+" of "+heard.size()+" lines on day 10: "+bad);})
            .thenSucceed();
    }
    /** 0.4.826: Corliss's own crowd do not speak of Corliss as of strangers. */
    @GameTest(template="empty",batch="until_evening_words_crowd",timeoutTicks=4000)
    public static void theCrowdKnowTheirOwnCamp(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();
        visits(UntilEveningPickTests.day14(h,f,c,"wordscrowd",2),f,c,5,heard,LowryPeople.CORLISS_A,LowryPeople.CORLISS_B)
            .thenExecute(()->{
                var bad=new java.util.LinkedHashSet<String>();var theirs=Pattern.compile("they broke down|their kettle|not looking at us");
                for(var x:heard)if(theirs.matcher(said(x).toLowerCase()).find())bad.add(x);
                h.assertTrue(bad.isEmpty(),"Corliss's people of Corliss: "+bad);})
            .thenSucceed();
    }
    /** 0.4.826: on day 4 a reader stands in front of Gil before the first blow falls: neither that day nor on day 7 does anybody say that he
     * was hit. */
    @GameTest(template="empty",batch="until_evening_words_spared",timeoutTicks=4000)
    public static void gilWasSpared(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();
        int[] who={LowryPeople.TRAN,LowryPeople.DANIEL,LowryPeople.WALT,LowryPeople.BENNY,LowryPeople.RO,LowryPeople.ODILE,LowryPeople.GIL,LowryPeople.LYLE,LowryPeople.CORLISS_A,LowryPeople.GANNETT_A};
        var s=UntilEveningWatchTests.morning(h,f,c,"wordsspared",2,LowryBeat.GIL_AT,LowryWatch.GIL_AT)
            .thenWaitUntil(()->{var v=LowryBeat.beating(f.base(P),0);h.assertTrue(v.length>0&&v[1]==LowryBeat.BLOWING,"Cope over him: "+java.util.Arrays.toString(v));})
            .thenExecute(()->{UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.COPE);var v=LowryBeat.beating(f.base(P),0);
                h.assertTrue(v[2]==0&&v[3]==1&&LowryWatch.gilHurt(f.base(P))==2,"stopped before a blow fell: "+java.util.Arrays.toString(v));})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0,"they have gone back"));
        s=visits(s,f,c,13,heard,who).thenExecute(()->dawn(f)).thenIdle(5);
        visits(s,f,c,13,heard,who)
            .thenExecute(()->{
                h.assertTrue(UntilEvening.day(f.base(P))==3&&new java.util.HashSet<>(heard).size()>60,"they speak: "+heard);
                var bad=new java.util.LinkedHashSet<String>();for(var x:heard)for(var t:TOLD)if(t.tags().startsWith("gilbeaten")&&t.says(said(x)))bad.add(x);
                h.assertTrue(bad.isEmpty(),"of blows that never fell: "+bad);})
            .thenSucceed();
    }
    /** 0.4.826: the last of Gannett's struck dead by a reader on day 7, before Corliss could come for him: on day 19 neither Dena nor Cope
     * speaks as if they had held him down. */
    @GameTest(template="empty",batch="until_evening_words_not_theirs",timeoutTicks=4000)
    public static void corlissDidNotKillHim(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();int gd=LowryPeople.GANNETT_D;
        var s=UntilEveningBlowsTests.blows(UntilEveningBlowsTests.nearOther(h,f,c,"wordsnottheirs",gd),f,c,gd,LowryBlows.DOWN_AT+LowryBlows.KILL_AT)
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0,"Cope done with the reader"))
            .thenExecute(()->{var b=f.base(P);while(UntilEvening.day(b)<UntilEvening.LAST){UntilEvening.dawnNow(f.level(P),b);UntilEveningCarryTests.allStrong(b);}
                h.assertTrue(LowryDeaths.cause(b,gd)==LowryDeaths.STRUCK,"struck dead by the reader: "+LowryDeaths.cause(b,gd));})
            .thenIdle(5);
        visits(s,f,c,14,heard,LowryPeople.DENA,LowryPeople.COPE)
            .thenExecute(()->{
                h.assertTrue(new java.util.HashSet<>(heard).size()>12,"they speak: "+heard);
                var bad=new java.util.LinkedHashSet<String>();for(var x:heard)for(var t:TOLD)if(t.tags().equals("raid")&&t.says(said(x)))bad.add(x);
                h.assertTrue(bad.isEmpty(),"of a killing that was not theirs: "+bad);})
            .thenSucceed();
    }
    /** 0.4.826: nobody has ever fed Walt, and his letter breaks off (UntilEveningLetterTests): on day 17 he does not call it finished. */
    @GameTest(template="empty",batch="until_evening_words_unfinished",timeoutTicks=4000)
    public static void anUnfinishedLetterIsNotFinished(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();
        var s=UntilEveningStaffTests.onDay(h,f,c,"wordsunfinished",6)
            .thenExecute(()->{UntilEveningCarryTests.allStrong(f.base(P));UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.WALT);
                h.assertTrue(Talk.choose(c[0],LowryTexts.I_CANT),"he asks, and is told they can't: "+Talk.replies(c[0]));});
        visits(s,f,c,18,heard,LowryPeople.WALT)
            .thenExecute(()->{
                h.assertTrue(LowryTrade.given(f.base(P),LowryPeople.WALT)==0,"never fed");
                var bad=new java.util.LinkedHashSet<String>();for(var x:heard)if(said(x).toLowerCase().contains("finish"))bad.add(x);
                h.assertTrue(bad.isEmpty(),"finished, of a letter that is not: "+bad);})
            .thenSucceed();
    }
    /** What he says of a letter he has on him. */
    private static final Pattern ON_HIM=Pattern.compile("pages now|i tell her|i write|keep writing|write smaller|the part where i say|keep the letter|it's finished|i told her about|see the page|on paper|letter's the only|letter's in my coat|out of my shirt|last page|letter you're after",Pattern.CASE_INSENSITIVE);
    /** 0.4.826: his letter taken out of his lap as he slept on day 10: from then on he never speaks of it as in his coat. */
    @GameTest(template="empty",batch="until_evening_words_stolen",timeoutTicks=6000)
    public static void aStolenLetterIsNotInHisCoat(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();int w=LowryPeople.WALT;
        var s=UntilEveningStealTests.day10(h,f,c,"wordsstolen",2)
            .thenExecute(()->{var b=f.base(P);LowryTheft.lap(b,w,0);LowryPeople.find(f.level(P),b,w).gesture(LowryPeople.DOZE);UntilEveningRobTests.stoop(f,c[0],w);
                h.assertTrue(UntilEveningLetterTests.letter(c[0]).is(LowryRegistry.LETTER.get()),"the letter taken");UntilEveningSceneTests.facingTheBayDoor(f,c[0]);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningPickTests.gesture(f,w)!=LowryPeople.DOZE,"awake again"));
        s=visits(s,f,c,16,heard,w);
        for(int day=5;day<=6;day++){int d=day;s=visits(s.thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),d)).thenIdle(5),f,c,18,heard,w);}
        s.thenExecute(()->{
                h.assertTrue(new java.util.HashSet<>(heard).size()>15,"he speaks: "+heard);
                var bad=new java.util.LinkedHashSet<String>();for(var x:heard)if(ON_HIM.matcher(said(x)).find())bad.add(x);
                h.assertTrue(bad.isEmpty(),"of a letter that is gone: "+bad);})
            .thenSucceed();
    }
    /** 0.4.826: the boy dead in his chair on day 10, a reader takes the coat off him before he is carried out: his mother does not say after
     * it that she has kept it, nor that she burned it; nor, on the day itself, that he has lain out there a night. */
    @GameTest(template="empty",batch="until_evening_words_his_coat",timeoutTicks=6000)
    public static void hisCoatIsWithTheReader(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();int dan=LowryPeople.DANIEL,tran=LowryPeople.TRAN;
        var s=UntilEveningStealTests.day10(h,f,c,"wordshiscoat",2)
            .thenExecute(()->LowryDeaths.fall(f.base(P),dan,LowryDeaths.HUNGER)).thenIdle(2)
            .thenExecute(()->{UntilEveningRobTests.stoop(f,c[0],dan);h.assertTrue(f.own(c[0],P).getInt("Stripped")==1,"his coat taken off him");
                UntilEveningSceneTests.facingTheBayDoor(f,c[0]);UntilEvening.skip(f.level(P),f.base(P),LowryCount.AT);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.lies(f.base(P),dan)==LowryScenes.OUT,"carried out"));
        s=visits(s,f,c,12,heard,tran).thenExecute(()->{
                for(var x:heard)h.assertFalse(said(x).contains("morning"),"no night has passed since he was carried out: "+x);
                dawn(f);dawn(f);}).thenIdle(5);
        visits(s,f,c,14,heard,tran)
            .thenExecute(()->{
                h.assertTrue(UntilEvening.day(f.base(P))==6&&new java.util.HashSet<>(heard).size()>9,"she speaks: "+heard);
                var bad=new java.util.LinkedHashSet<String>();for(var x:heard)if(said(x).contains("his coat"))bad.add(x);
                h.assertTrue(bad.isEmpty(),"of a coat the reader has: "+bad);})
            .thenSucceed();
    }
    /** 0.4.826: the camp's slats are down to embers at the dawn into day 17, and with nothing else burned the fire is out by the middle of
     * the day (LowryFire): none of the six speaks of it after as if it burned. */
    @GameTest(template="empty",batch="until_evening_words_fire_out",timeoutTicks=4000)
    public static void theFireIsOut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();
        var s=UntilEveningPickTests.day14(h,f,c,"wordsfire",2)
            .thenExecute(()->{dawn(f);if(c[0].isSleeping())c[0].stopSleeping();UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.WALT);
                h.assertTrue(Talk.choose(c[0],LowryTexts.I_CANT),"Walt asks, and is told they can't: "+Talk.replies(c[0]));
                UntilEvening.skip(f.level(P),f.base(P),2*LowryHours.QUARTER);})
            .thenIdle(25)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(UntilEvening.day(b)==6&&LowryFire.heat(b)==0&&UntilEveningCampTests.bin(f)==0,
                "day 17, and the fire out: "+UntilEvening.day(b)+", "+LowryFire.heat(b)+", "+UntilEveningCampTests.bin(f));});
        visits(s,f,c,14,heard,LowryPeople.WALT,LowryPeople.ODILE,LowryPeople.BENNY,LowryPeople.RO,LowryPeople.TRAN,LowryPeople.DANIEL)
            .thenExecute(()->{
                h.assertTrue(new java.util.HashSet<>(heard).size()>40,"they speak: "+heard);
                var bad=new java.util.LinkedHashSet<String>();for(var x:heard)for(var t:TOLD)if(t.tags().startsWith("fire")&&t.says(said(x)))bad.add(x);
                h.assertTrue(bad.isEmpty(),"of a fire that is out: "+bad);})
            .thenSucceed();
    }
    /** 0.4.826: Odile has given her leave and is held still until she is dead: the camp has seen a death, and Walt does not speak of a
     * killing. */
    @GameTest(template="empty",batch="until_evening_words_given",timeoutTicks=4000)
    public static void leaveGivenIsNoKilling(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();
        var s=UntilEveningPickTests.day14(h,f,c,"wordsgiven",4,LowryPeople.ODILE)
            .thenExecute(()->{var b=f.base(P);LowryCarry.leave(b,LowryPeople.ODILE,LowryCarry.GIVEN);UntilEveningSceneTests.facingTheBayDoor(f,c[0]);LowryPick.now(b);})
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.ODILE),"she dies"));
        visits(s,f,c,1,heard,LowryPeople.WALT)
            .thenExecute(()->{
                h.assertFalse(LowryWords.event(f.base(P))==LowryWords.KILLING||texts(LowryPeople.WALT,Stretch.HUNGER,"killing").contains(said(heard.get(0))),
                    "one who gave their leave, killed: event "+LowryWords.event(f.base(P))+", "+heard);
                h.assertTrue(texts(LowryPeople.WALT,Stretch.HUNGER,"death").contains(said(heard.get(0))),"of a death: "+heard);})
            .thenSucceed();
    }
    /** 0.4.826: with two readers, the camp holds one down and kills them: it is a killing the other hears of, not a beating. */
    @GameTest(template="empty",batch="until_evening_words_reader_killed",timeoutTicks=6000)
    public static void aReaderKilledIsNoBeating(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new net.minecraft.world.phys.Vec3[1];
        UntilEveningEatenTests.day14two(h,f,c,"wordsreaderkilled")
            .thenExecute(()->{UntilEveningEatenTests.thought(f,c[0],-8);back[0]=UntilEveningTests.sendable(f,c[0]);LowryPick.now(f.base(P));})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryPick.KEY),"asked"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.PICK_REFUSE))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenExecute(()->{var line=UntilEveningPeopleTests.talkTo(f,c[1],LowryPeople.WALT).lastSaid();
                h.assertTrue(LowryWords.event(f.base(P))==LowryWords.KILLING&&texts(LowryPeople.WALT,Stretch.HUNGER,"killing").contains(line),
                    "a reader killed: event "+LowryWords.event(f.base(P))+", Walt: "+line);})
            .thenSucceed();
    }
    /** 0.4.826: Ro beaten by Benny and Mrs. Tran, and let live: he does not speak of it as one who watched, nor do they who did it. */
    @GameTest(template="empty",batch="until_evening_words_beaten",timeoutTicks=4000)
    public static void theBeatenDidNotWatchIt(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();
        var s=UntilEveningPickTests.day14(h,f,c,"wordsbeaten",3)
            .thenExecute(()->{UntilEveningSceneTests.facingTheBayDoor(f,c[0]);h.assertTrue(LowryBeat.beat(f.base(P),LowryPeople.RO,UntilEveningBeatTests.BY,false),"queued");})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0&&LowryBeat.downed(f.base(P),LowryPeople.RO),"beaten down"));
        visits(s,f,c,1,heard,LowryPeople.RO,LowryPeople.BENNY,LowryPeople.TRAN,LowryPeople.WALT)
            .thenExecute(()->{
                var bad=new ArrayList<String>();
                if(texts(LowryPeople.RO,Stretch.HUNGER,"beating").contains(said(heard.get(0))))bad.add("the one beaten, "+heard.get(0));
                for(int i=1;i<3;i++)if(said(heard.get(i)).startsWith("They ")||said(heard.get(i)).contains("looked away"))bad.add("one who did it, "+heard.get(i));
                h.assertTrue(bad.isEmpty(),"as onlookers: "+bad);
                h.assertTrue(texts(LowryPeople.WALT,Stretch.HUNGER,"beating").contains(said(heard.get(3))),"one who did watch: "+heard);})
            .thenSucceed();
    }
    /** 0.4.826: a reader strikes Cope, who does not call for himself; and with him busy at it Dena comes for a second reader, who is told so,
     * in words of her own. Nobody tells that reader of it after, as if it had been somebody else. */
    @GameTest(template="empty",batch="until_evening_words_cope",timeoutTicks=6000)
    public static void whoPutsThemDown(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var bad=new ArrayList<String>();var dena=new ArrayList<String>();int cope=LowryPeople.COPE,gil=LowryPeople.GIL;
        UntilEveningPeopleTests.insideAll(h,f,c,"wordscope")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(f.level(P),b,3);UntilEveningCarryTests.allStrong(b);})
            .thenIdle(2)
            .thenExecute(()->{for(int i=0;i<2;i++){var at=LowryBlows.frontOf(i==0?cope:gil);UntilEveningStaffTests.at(f,c[i],at.x,at.z);LowryHunger.gauge(c[i],16);}
                listen((a,t)->{if(LowryPeople.is(a)&&LowryPeople.who(a)==LowryPeople.DENA)dena.add(t);});
                UntilEveningBlowsTests.blow(f,c[0],cope);
                var a=LowryPeople.find(f.level(P),f.base(P),cope);if(a.saidWithin(LowryTexts.CALL_COPE,20))bad.add("Cope, struck, calls "+LowryTexts.CALL_COPE);})
            .thenWaitUntil(()->{var v=LowryBeat.beating(f.base(P),0);h.assertTrue(v.length>0&&v[1]>=0,"Cope at the first");})
            .thenExecute(()->{NativeTestPlayers.messages(c[1]);UntilEveningBlowsTests.blow(f,c[1],gil);h.assertTrue(LowryBeat.beatings(f.base(P))==2,"another comes for the second");})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0,"done with both"))
            .thenExecute(()->{c[1].connection.resumeFlushing();var told=NativeTestPlayers.messages(c[1]);
                h.assertTrue(LowryHunger.gauge(c[1])<16,"the second beaten down: "+LowryHunger.gauge(c[1]));
                for(var t:told)if(t.startsWith("Cope puts you"))bad.add("beaten by Dena, told: "+t);
                for(var t:dena)if(t.equals(LowryTexts.COPE_ANSWER))bad.add("Dena, in Cope's words: "+t);
                h.assertTrue(bad.isEmpty(),"the wrong one named: "+bad);
                h.assertTrue(told.stream().anyMatch(t->t.startsWith("Dena puts you on the floor")),"told who: "+told);
                var line=UntilEveningPeopleTests.talkTo(f,c[1],LowryPeople.WALT).lastSaid();
                h.assertTrue(LowryWords.event(f.base(P))==LowryWords.BEATING&&!line.isEmpty()&&!texts(LowryPeople.WALT,Stretch.COUNTING,"beating").contains(line),"to the one beaten, Walt: "+line);})
            .thenSucceed();
    }
    /** 0.4.826: Ro struck down, Benny does not call for him. */
    @GameTest(template="empty",batch="until_evening_words_benny",timeoutTicks=4000)
    public static void bennyDoesNotCallTheFallen(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int ro=LowryPeople.RO,ben=LowryPeople.BENNY;
        UntilEveningBlowsTests.blows(UntilEveningBlowsTests.day7(h,f,c,"wordsbenny",ro),f,c,ro,LowryBlows.DOWN_AT)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBeat.downed(b,ro),"Ro down");var at=LowryBeat.fellAt(ben).at();UntilEveningStaffTests.at(f,c[0],at.x+1,at.z);
                UntilEveningBlowsTests.blow(f,c[0],ben);var a=LowryPeople.find(f.level(P),b,ben);
                h.assertFalse(a.saidWithin(LowryTexts.BENNY_CALLS,20),"with Ro on the floor, Benny: "+a.lastSaid());})
            .thenSucceed();
    }
    /** What the six say aloud or to a reader, gathered: "Name: what they said". */
    private static void hear(List<String> heard){listen((a,t)->{if(LowryPeople.is(a)&&LowryPeople.who(a)<SIXES)heard.add(LowryTexts.NAMES[LowryPeople.who(a)]+": "+t);});}
    /** The lines among them with these words, but the day's word that the one meant is dead. */
    private static List<String> naming(List<String> heard,int dead,String words){
        var by=Pattern.compile(words);var out=new ArrayList<String>();for(var x:heard)if(by.matcher(said(x)).find()&&!said(x).equals(LowryTexts.died(dead)))out.add(x);return out;
    }
    /** One of the six at the edge of nothing, and the day gone on past midday: they say their last words. */
    private static GameTestSequence lastWords(GameTestHelper h,GameTestSequence s,LiteraryTests.Fixture f,int who){
        return s.thenExecute(()->{var b=f.base(P);LowryBox.need(b,who,1);UntilEvening.skip(f.level(P),b,2*LowryHours.QUARTER);})
            .thenWaitUntil(()->h.assertTrue(LowryHours.dying(f.base(P),who),"dying: "+LowryTexts.NAMES[who]));
    }
    /** One of the six dead of hunger on day 10, and carried out to the cut. */
    private static GameTestSequence dead(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix,int stage,int who){
        return UntilEveningStealTests.day10(h,f,c,prefix,stage)
            .thenExecute(()->{LowryDeaths.fall(f.base(P),who,LowryDeaths.HUNGER);UntilEvening.skip(f.level(P),f.base(P),LowryCount.AT);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.lies(f.base(P),who)==LowryScenes.OUT&&LowryCount.handed(f.base(P)),"carried out, and the count handed over, as on day 2"));
    }
    /** The reader caught at Corliss's box, and the dawn after it: the day the camp goes without; a visit to {@code who}. */
    private static void withoutFor(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p,int who){
        UntilEveningTheftTests.ruddSees(h,f,p);h.assertTrue(UntilEveningTheftTests.open(f,p,LowryPeople.Camp.CORLISS),"caught at Corliss's box");
        dawn(f);if(p.isSleeping())p.stopSleeping();UntilEveningPeopleTests.talkTo(f,p,who);Talk.close(p);
    }
    /** The night and the dawn, the living fed and warm, and the camp no worse than hungry. */
    private static void dawn(LiteraryTests.Fixture f){var b=f.base(P);UntilEvening.dawnNow(f.level(P),b);UntilEveningCarryTests.allStrong(b);LowryRation.done(b);LowryHours.stage(b,2);}
    /** Blows on one of the six, one short of putting them down. */
    private static GameTestSequence shortOfDown(GameTestSequence s,LiteraryTests.Fixture f,ServerPlayer[] c,int who){
        return UntilEveningBlowsTests.blows(s.thenExecute(()->{var p=c[0];if(p.isSleeping())p.stopSleeping();var a=LowryPeople.find(f.level(P),f.base(P),who);
            p.teleportTo(f.level(P),a.getX()+1,a.getY(),a.getZ(),java.util.Set.of(),90,0);}),f,c,who,LowryBlows.DOWN_AT-1);
    }
    /** 0.4.826: the boy dead on day 10: Odile giving her leave, Mrs. Tran handed food and then going without it, Walt under a reader's
     * blows, and the last words of both women: none of them speaks of him as if he were there. */
    @GameTest(template="empty",batch="until_evening_words_no_boy",timeoutTicks=8000)
    public static void withTheBoyGone(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();int od=LowryPeople.ODILE,tran=LowryPeople.TRAN,walt=LowryPeople.WALT;
        var s=dead(h,f,c,"wordsnoboy",3,LowryPeople.DANIEL)
            .thenExecute(()->{hear(heard);UntilEveningCarryTests.strong(f.base(P),od,2);})
            .thenWaitUntil(()->h.assertTrue(LowryCarry.leave(f.base(P),od)==LowryCarry.GIVEN,"Odile asked, and gives it"))
            .thenExecute(()->{UntilEveningDeathTests.give(f,c[0],tran,1);Talk.close(c[0]);});
        s=lastWords(h,shortOfDown(s,f,c,walt),f,od).thenExecute(()->withoutFor(h,f,c[0],tran)).thenIdle(5);
        s=shortOfDown(s,f,c,walt).thenExecute(()->dawn(f)).thenIdle(5);
        lastWords(h,shortOfDown(s,f,c,walt),f,tran)
            .thenExecute(()->{var bad=naming(heard,LowryPeople.DANIEL,"\\bthe boy\\b|\\bhim\\b|He asked|Daniel, come");
                h.assertTrue(bad.isEmpty(),"of the boy, dead: "+bad);})
            .thenSucceed();
    }
    /** 0.4.826: his mother dead on day 10, the boy, struck, does not call for her, nor name a thief to her, nor say what she says. */
    @GameTest(template="empty",batch="until_evening_words_no_mother",timeoutTicks=8000)
    public static void withHisMotherGone(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var heard=new ArrayList<String>();int dan=LowryPeople.DANIEL;
        var s=dead(h,f,c,"wordsnomother",2,LowryPeople.TRAN)
            .thenExecute(()->{hear(heard);var a=LowryPeople.find(f.level(P),f.base(P),dan);c[0].teleportTo(f.level(P),a.getX()+1,a.getY(),a.getZ(),java.util.Set.of(),90,0);
                UntilEveningBlowsTests.blow(f,c[0],dan);h.assertTrue(LowryBlows.hiding(f.base(P)),"struck, he runs");})
            .thenIdle(LowryBlows.HIDE_FOR+20)
            .thenExecute(()->{LowryTheft.caught(f.base(P),c[0],dan);withoutFor(h,f,c[0],dan);}).thenIdle(5);
        lastWords(h,s,f,dan)
            .thenExecute(()->{var bad=naming(heard,LowryPeople.TRAN,"Mom!|Mom,|Mom says|, Mama");
                h.assertTrue(bad.isEmpty(),"to his mother, dead: "+bad);})
            .thenSucceed();
    }
    /** 0.4.826: Ro struck to death by a reader on day 1: Benny speaks of a killing, in the words written for it. */
    @GameTest(template="empty",batch="until_evening_words_struck",timeoutTicks=4000)
    public static void struckToDeathIsAKilling(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int ro=LowryPeople.RO,ben=LowryPeople.BENNY;
        var s=UntilEveningPeopleTests.inside(h,f,c,"wordsstruck")
            .thenExecute(()->{UntilEveningCarryTests.allStrong(f.base(P));var a=LowryPeople.find(f.level(P),f.base(P),ro);c[0].teleportTo(f.level(P),a.getX()+1,a.getY(),a.getZ(),java.util.Set.of(),90,0);});
        UntilEveningBlowsTests.blows(s,f,c,ro,LowryBlows.DOWN_AT+LowryBlows.KILL_AT)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(UntilEvening.day(b)==0&&LowryDeaths.cause(b,ro)==LowryDeaths.STRUCK,"struck to death on day 1");
                var line=UntilEveningPeopleTests.talkTo(f,c[0],ben).lastSaid();
                h.assertTrue(texts(ben,Stretch.ARRIVAL,"killing").contains(line),"Benny, of a killing: event "+LowryWords.event(b)+", "+line);})
            .thenSucceed();
    }
}
