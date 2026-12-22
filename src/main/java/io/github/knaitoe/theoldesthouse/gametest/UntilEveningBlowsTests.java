package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.795, Until Evening, the camp, part 6, Task 1: blows on the six. Nobody has a health bar: enough blows put one down, more while
 * they are down kill them, and they answer by temperament. Daniel is never hurt. No blow sends the reader home.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningBlowsTests {
    private UntilEveningBlowsTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_blows_kill") public static void kill(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_weak") public static void weak(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_up") public static void up(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_boy") public static void boy(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_gap") public static void gap(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_answer") public static void answer(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_scene") public static void scene(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_cope") public static void cope(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_crowd") public static void crowd(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_catch") public static void caught(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_readers") public static void readers(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_after_scene") public static void afterScene(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_outsiders") public static void outsiders(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_aboard") public static void aboard(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_boy_aboard") public static void boyAboard(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_day_one") public static void dayOne(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_old") public static void old(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_gannett") public static void gannett(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_jump") public static void jump(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_coach_out") public static void coachOut(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_reader_held") public static void readerHeld(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_home") public static void home(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_held_down") public static void heldDown(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_walker") public static void walker(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_bedtime") public static void bedtime(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_blows_day_one_dead") public static void dayOneDead(ServerLevel l){UntilEveningTests.close();}

    /** A blow as the game lands it: the reader's attack on them. */
    static void blow(LiteraryTests.Fixture f,ServerPlayer p,int who){
        var a=LowryPeople.find(f.level(P),f.base(P),who);if(a!=null)a.hurt(f.level(P).damageSources().playerAttack(p),4F);
    }
    /** {@code n} blows on {@code who}, one each {@link LowryBlows#GAP} and a tick. */
    static GameTestSequence blows(GameTestSequence s,LiteraryTests.Fixture f,ServerPlayer[] c,int who,int n){
        for(int i=0;i<n;i++)s=s.thenExecute(()->blow(f,c[0],who)).thenIdle(LowryBlows.GAP+1);
        return s;
    }
    /** On day 7, everyone strong, the reader standing in front of {@code who}'s row. */
    static GameTestSequence day7(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix,int who){
        return UntilEveningPeopleTests.inside(h,f,c,prefix)
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(f.level(P),b,3);UntilEveningCarryTests.allStrong(b);})
            .thenIdle(2)
            .thenExecute(()->{var at=LowryBeat.fellAt(who).at();UntilEveningStaffTests.at(f,c[0],at.x+1,at.z);LowryHunger.gauge(c[0],16);});
    }

    @GameTest(template="empty",batch="until_evening_blows_kill",timeoutTicks=4000)
    public static void blowsPutDownThenKill(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int ro=LowryPeople.RO;
        var s=day7(h,f,c,"blowskill",ro);
        s=blows(s,f,c,ro,LowryBlows.DOWN_AT);
        s=s.thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBeat.downed(b,ro),"down after "+LowryBlows.DOWN_AT+": "+LowryBlows.hits(b,ro));
            h.assertFalse(LowryDeaths.gone(b,ro),"not yet dead");});
        s=blows(s,f,c,ro,LowryBlows.KILL_AT);
        s.thenExecute(()->{var b=f.base(P);var p=c[0];
                h.assertTrue(LowryDeaths.cause(b,ro)==LowryDeaths.STRUCK,"struck to death: "+LowryDeaths.cause(b,ro));
                h.assertTrue(p.getGameProfile().getName().equals(LowryBlows.killer(b,ro)),"the camp keeps who: "+LowryBlows.killer(b,ro));
                var list=f.own(p,P).getList("KilledList",10);
                h.assertTrue(f.own(p,P).getInt("Killed")==1&&list.size()==1&&list.getCompound(0).getString("Name").equals("Ro")&&list.getCompound(0).getInt("Day")==7,"theirs to keep: "+f.own(p,P));
                h.assertTrue(LiteraryVignettes.inside(p,P),"still at Lowry");
                h.assertTrue(LowryBeat.fell(b,ro),"lies where he fell");})
            .thenSucceed();
    }

    @GameTest(template="empty",batch="until_evening_blows_weak",timeoutTicks=3000)
    public static void weakGoesDownSooner(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int ro=LowryPeople.RO;
        var s=day7(h,f,c,"blowsweak",ro).thenExecute(()->UntilEveningCarryTests.strong(f.base(P),ro,5));
        s=blows(s,f,c,ro,LowryBlows.WEAK_DOWN);
        s.thenExecute(()->h.assertTrue(LowryBeat.downed(f.base(P),ro),"down sooner")).thenSucceed();
    }

    /** Twenty blows each: Benny and, before the night after day 17, Walt go down and live. */
    @GameTest(template="empty",batch="until_evening_blows_up",timeoutTicks=8000)
    public static void bennyAndWaltGetUp(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        var s=day7(h,f,c,"blowsup",LowryPeople.BENNY);
        s=blows(s,f,c,LowryPeople.BENNY,20);
        s=s.thenExecute(()->{var at=LowryBeat.fellAt(LowryPeople.WALT).at();UntilEveningStaffTests.at(f,c[0],at.x+1,at.z);});
        s=blows(s,f,c,LowryPeople.WALT,20);
        s.thenExecute(()->{var b=f.base(P);
                for(int w:new int[]{LowryPeople.BENNY,LowryPeople.WALT}){h.assertTrue(LowryBeat.downed(b,w),"down: "+w);h.assertFalse(LowryDeaths.gone(b,w),"alive: "+w);}})
            .thenSucceed();
    }

    @GameTest(template="empty",batch="until_evening_blows_boy",timeoutTicks=3000)
    public static void danielRunsToHisMother(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int dan=LowryPeople.DANIEL;
        day7(h,f,c,"blowsboy",dan)
            .thenExecute(()->blow(f,c[0],dan))
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBlows.hiding(b),"he runs to his mother");
                h.assertFalse(LowryBeat.downed(b,dan)||LowryDeaths.gone(b,dan),"not hurt");h.assertTrue(LowryBlows.hits(b,dan)==0,"no blow counted");})
            .thenWaitUntil(()->{var b=f.base(P);var a=LowryPeople.find(f.level(P),b,dan);var spot=LowryPeople.spot(UntilEvening.people(b),dan);
                h.assertTrue(a!=null&&spot!=null&&a.position().distanceTo(spot.at().add(b.getX(),b.getY(),b.getZ()))<.3,"by his mother");})
            .thenSucceed();
    }

    @GameTest(template="empty",batch="until_evening_blows_gap",timeoutTicks=3000)
    public static void oneBlowAHalfSecond(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int od=LowryPeople.ODILE;
        day7(h,f,c,"blowsgap",od)
            .thenExecute(()->{for(int i=0;i<3;i++)blow(f,c[0],od);h.assertTrue(LowryBlows.hits(f.base(P),od)==1,"one counted: "+LowryBlows.hits(f.base(P),od));})
            .thenIdle(LowryBlows.GAP+1)
            .thenExecute(()->{blow(f,c[0],od);h.assertTrue(LowryBlows.hits(f.base(P),od)==2,"the next counts");})
            .thenSucceed();
    }

    @GameTest(template="empty",batch="until_evening_blows_answer",timeoutTicks=3000)
    public static void theyAnswer(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day7(h,f,c,"blowsanswer",LowryPeople.RO)
            .thenExecute(()->{var b=f.base(P);int before=LowryRegard.of(b,c[0].getUUID(),LowryPeople.RO);blow(f,c[0],LowryPeople.RO);
                var ro=LowryPeople.find(f.level(P),b,LowryPeople.RO);
                h.assertTrue(ro!=null&&ro.saidWithin(LowryTexts.HIT_BACK,40),"Ro hits back");
                h.assertTrue(LowryHunger.gauge(c[0])==16-1,"the reader hit: "+LowryHunger.gauge(c[0]));
                h.assertTrue(LowryRegard.of(b,c[0].getUUID(),LowryPeople.RO)<before,"he thinks less of them");
                var at=LowryBeat.fellAt(LowryPeople.WALT).at();UntilEveningStaffTests.at(f,c[0],at.x+1,at.z);})
            .thenIdle(LowryBlows.GAP+1)
            .thenExecute(()->{blow(f,c[0],LowryPeople.WALT);var walt=LowryPeople.find(f.level(P),f.base(P),LowryPeople.WALT);
                boolean pled=false;for(var line:LowryTexts.WALT_PLEAS)pled|=walt!=null&&walt.saidWithin(line,40);h.assertTrue(pled,"Walt pleads");})
            .thenSucceed();
    }

    /** One in a scene takes the blow, and is not walked off it: Odile, being beaten by Ro, struck past being downed, is still in the
     * beating, and is not downed by the reader's blows. */
    @GameTest(template="empty",batch="until_evening_blows_scene",timeoutTicks=5000)
    public static void aBlowDuringABeating(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int od=LowryPeople.ODILE;
        var s=day7(h,f,c,"blowsscene",od)
            .thenExecute(()->h.assertTrue(LowryBeat.beat(f.base(P),od,new int[]{LowryPeople.RO},false),"queued"))
            .thenWaitUntil(()->{var b=f.base(P);h.assertTrue(LowryBeat.beatings(b)==1&&LowryBeat.beating(b,0)[1]==LowryBeat.BLOWING,"the blows falling");});
        s=blows(s,f,c,od,LowryBlows.DOWN_AT+1);
        s.thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBlows.hits(b,od)==LowryBlows.DOWN_AT+1,"counted: "+LowryBlows.hits(b,od));
                h.assertFalse(LowryBeat.downed(b,od),"not downed by them while in it");h.assertTrue(LowryBeat.beatings(b)==1,"still in it");})
            .thenSucceed();
    }

    /** The final review of part 6: Ro struck past down while he beats Odile goes down once the beating is over. */
    @GameTest(template="empty",batch="until_evening_blows_after_scene",timeoutTicks=6000)
    public static void downOnceTheSceneIsOver(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int ro=LowryPeople.RO,od=LowryPeople.ODILE;
        var s=day7(h,f,c,"blowsafter",ro)
            .thenExecute(()->h.assertTrue(LowryBeat.beat(f.base(P),od,new int[]{ro},false),"queued"))
            .thenWaitUntil(()->{var b=f.base(P);h.assertTrue(LowryBeat.beatings(b)==1&&LowryBeat.beating(b,0)[1]==LowryBeat.BLOWING,"the blows falling");});
        s=blows(s,f,c,ro,LowryBlows.DOWN_AT);
        s.thenExecute(()->h.assertFalse(LowryBeat.downed(f.base(P),ro),"not down while in it"))
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0,"the beating over"))
            .thenWaitUntil(()->h.assertTrue(LowryBeat.downed(f.base(P),ro),"down once it is over"))
            .thenSucceed();
    }

    /** The final review of part 6: two players outside the stay strike each other as anywhere else, while a stay is running. */
    @GameTest(template="empty",batch="until_evening_blows_outsiders",timeoutTicks=3000)
    public static void outsidersFightAsBefore(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"blowsoutside")
            .thenExecute(()->{var x=h.makeMockServerPlayerInLevel();var y=h.makeMockServerPlayerInLevel();
                h.assertFalse(LiteraryVignettes.inside(x,P)||LiteraryVignettes.inside(y,P),"neither in the stay");
                h.assertFalse(readerBlow(x,y),"the blow lands as anywhere else");
                h.assertFalse(LowryBlows.readerDown(f.base(P),y.getUUID()),"not the stay's");
                // Off the server's list of players, or the ones after see more than one on the server.
                x.server.getPlayerList().remove(x);y.server.getPlayerList().remove(y);})
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ Task 2: the other camps answer
    /** On day 7, everyone strong, the reader in front of {@code who}'s chair, one of the other camps. */
    static GameTestSequence nearOther(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix,int who){
        return UntilEveningPeopleTests.inside(h,f,c,prefix)
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(f.level(P),b,3);UntilEveningCarryTests.allStrong(b);})
            .thenIdle(2)
            .thenExecute(()->{var at=LowryBlows.frontOf(who);UntilEveningStaffTests.at(f,c[0],at.x,at.z);LowryHunger.gauge(c[0],16);});
    }

    /** Gil struck: down, and up at the dawn; Cope comes and beats the reader down, and lets them up. */
    @GameTest(template="empty",batch="until_evening_blows_cope",timeoutTicks=4000)
    public static void copeAnswersForTheirCamp(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int gil=LowryPeople.GIL;
        var s=nearOther(h,f,c,"blowscope",gil);
        s=blows(s,f,c,gil,LowryBlows.DOWN_AT);
        s.thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBlows.down(b,gil),"Gil down");
                h.assertTrue(LowryBeat.beatings(b)==1&&LowryBeat.beating(b,0)[0]==-2,"Cope comes for the reader");})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0,"done with them"))
            .thenExecute(()->{var b=f.base(P);var p=c[0];
                h.assertTrue(LowryHunger.gauge(p)==16-LowryBeat.BEATEN_DOWN,"beaten down: "+LowryHunger.gauge(p));
                h.assertTrue(p.getForcedPose()==null,"let up");h.assertFalse(LowryDeaths.gone(b,gil),"Gil lives");
                var spot=LowryPeople.spot(UntilEvening.people(b),gil);h.assertTrue(spot!=null&&spot.gesture()==LowryPeople.DOWN,"Gil on the floor: "+spot);})
            .thenSucceed();
    }

    /** One of the back rows' crowd struck to death: on the floor in front of his chair, and the reader's to keep. */
    @GameTest(template="empty",batch="until_evening_blows_crowd",timeoutTicks=4000)
    public static void theCrowdCanBeKilled(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int gc=LowryPeople.GANNETT_C;
        var s=nearOther(h,f,c,"blowscrowd",gc);
        s=blows(s,f,c,gc,LowryBlows.DOWN_AT+LowryBlows.KILL_AT);
        s.thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryDeaths.cause(b,gc)==LowryDeaths.STRUCK,"struck to death: "+LowryDeaths.cause(b,gc));
                var spot=LowryPeople.spot(UntilEvening.people(b),gc);h.assertTrue(spot!=null&&spot.gesture()==LowryPeople.FLOOR,"on the floor: "+spot);
                var list=f.own(c[0],P).getList("KilledList",10);h.assertTrue(list.size()==1&&list.getCompound(0).getString("Name").equals(LowryTexts.killed(gc)),"theirs: "+list);
                // The final review of part 6: one of another camp's crowd is not one of the six; the six do not settle on them for it.
                h.assertTrue(f.own(c[0],P).getInt("Killed")==0,"not one of the six: "+f.own(c[0],P).getInt("Killed"));})
            .thenSucceed();
    }

    /** The reader walks off while Cope comes: he catches them where they struck. */
    @GameTest(template="empty",batch="until_evening_blows_catch",timeoutTicks=4000)
    public static void copeCatchesThem(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int gil=LowryPeople.GIL;var where=new net.minecraft.world.phys.Vec3[1];
        nearOther(h,f,c,"blowscatch",gil)
            .thenExecute(()->{where[0]=c[0].position();blow(f,c[0],gil);UntilEveningStaffTests.at(f,c[0],4.5,-156.5);})
            .thenWaitUntil(()->{var b=f.base(P);h.assertTrue(LowryBeat.beatings(b)==1&&LowryBeat.beating(b,0)[1]==LowryBeat.BLOWING,"the blows");})
            .thenExecute(()->{h.assertTrue(c[0].position().distanceTo(where[0])<.3,"caught where they struck: "+c[0].position().distanceTo(where[0]));
                h.assertTrue(c[0].getForcedPose()==net.minecraft.world.entity.Pose.SWIMMING,"held down");})
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ Task 3: readers' fights
    /** The game's own blow from one reader on another. */
    static boolean readerBlow(ServerPlayer from,ServerPlayer to){
        var e=new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(to,new net.neoforged.neoforge.common.damagesource.DamageContainer(to.damageSources().playerAttack(from),6));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(e);return e.isCanceled();
    }
    /** Ten blows between two readers: no harm, down after {@link LowryBlows#DOWN_AT}, never dead; the six think less of the one who struck. */
    @GameTest(template="empty",batch="until_evening_blows_readers",timeoutTicks=4000)
    public static void readersFightToDownOnly(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var before=new int[1];
        var s=UntilEveningPeopleTests.insideAll(h,f,c,"blowsreaders")
            .thenExecute(()->{var b=f.base(P);UntilEvening.toDay(f.level(P),b,3);before[0]=LowryRegard.of(b,c[0].getUUID(),LowryPeople.ODILE);});
        for(int i=0;i<10;i++){int n=i+1;s=s.thenExecute(()->{h.assertTrue(readerBlow(c[0],c[1]),"no harm done");
            if(n==LowryBlows.DOWN_AT)h.assertTrue(LowryBlows.readerDown(f.base(P),c[1].getUUID())&&c[1].getForcedPose()==net.minecraft.world.entity.Pose.SWIMMING,"down");}).thenIdle(LowryBlows.GAP+1);}
        s.thenExecute(()->{var q=c[1];h.assertTrue(q.isAlive()&&q.getHealth()==q.getMaxHealth(),"unharmed: "+q.getHealth());
                h.assertTrue(LowryRegard.of(f.base(P),c[0].getUUID(),LowryPeople.ODILE)<before[0],"Odile thinks less of the one who struck");})
            .thenWaitUntil(()->h.assertFalse(LowryBlows.readerDown(f.base(P),c[1].getUUID()),"up again"))
            .thenExecute(()->h.assertTrue(c[1].getForcedPose()==null,"let up"))
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ 0.4.826: aboard, and on the first day
    /** 0.4.826: on the ride in, a blow is felt and answered and that is all: Ro hits back, and is neither put down nor killed, and none of
     * it is counted against him later. */
    @GameTest(template="empty",batch="until_evening_blows_aboard",timeoutTicks=4000)
    public static void aboardABlowIsOnlyABlow(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int ro=LowryPeople.RO;
        var s=UntilEveningTests.riding(h,f,c,"blowsaboard").thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.in(f,ro,LowrySite.R),"Ro aboard"));
        s=blows(s,f,c,ro,LowryBlows.DOWN_AT+LowryBlows.KILL_AT+1);
        s.thenExecute(()->{var b=f.base(P);var a=LowryPeople.find(f.level(P),b,ro);
                h.assertFalse(LowryDeaths.gone(b,ro),"killed in his seat on the coach");h.assertFalse(LowryBeat.downed(b,ro),"beaten down in his seat on the coach");
                h.assertTrue(LowryBlows.hits(b,ro)==0,"counted aboard: "+LowryBlows.hits(b,ro));
                h.assertTrue(a!=null&&a.saidWithin(LowryTexts.HIT_BACK,40),"he hits back");
                h.assertTrue(UntilEveningPeopleTests.in(f,ro,LowrySite.R)&&UntilEveningPeopleTests.placed(f,ro),"in his seat");})
            .thenSucceed();
    }

    /** 0.4.826: struck on the ride in, the boy cries out and stays in his seat, his mother beside him. */
    @GameTest(template="empty",batch="until_evening_blows_boy_aboard",timeoutTicks=4000)
    public static void theBoyStaysAboard(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int dan=LowryPeople.DANIEL;
        UntilEveningTests.riding(h,f,c,"blowsboyaboard").thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.in(f,dan,LowrySite.R),"the boy aboard"))
            .thenExecute(()->{blow(f,c[0],dan);var a=LowryPeople.find(f.level(P),f.base(P),dan);h.assertTrue(a!=null&&a.saidWithin(LowryTexts.DANIEL_CRY,40),"he cries out");})
            .thenExecuteFor(LowryBlows.RUN_LONGEST+20,()->h.assertTrue(UntilEveningPeopleTests.in(f,dan,LowrySite.R),"gone from the coach"))
            .thenExecute(()->h.assertTrue(UntilEveningPeopleTests.placed(f,dan),"out of his seat"))
            .thenSucceed();
    }

    /** 0.4.826: on the first day in the terminal, Ro struck down lies by the chair he has that day, not by the one he takes the next. */
    @GameTest(template="empty",batch="until_evening_blows_day_one",timeoutTicks=3000)
    public static void downWhereTheySatOnDayOne(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int ro=LowryPeople.RO;var sat=new net.minecraft.world.phys.Vec3[1];
        var s=UntilEveningPeopleTests.inside(h,f,c,"blowsdayone")
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,ro),"in his seat"))
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.allStrong(b);sat[0]=LowryPeople.find(f.level(P),b,ro).position();
                UntilEveningStaffTests.at(f,c[0],sat[0].x-b.getX()-3,sat[0].z-b.getZ());});
        s=blows(s,f,c,ro,LowryBlows.DOWN_AT);
        s.thenExecute(()->{var b=f.base(P);var a=LowryPeople.find(f.level(P),b,ro);
                h.assertTrue(LowryBeat.downed(b,ro)&&a!=null&&a.gesture()==LowryPeople.DOWN,"down");
                h.assertTrue(a.position().distanceTo(sat[0])<2.5,"down across the room from where he sat: "+a.position().distanceTo(sat[0]));})
            .thenSucceed();
    }

    /** 0.4.826: two blows on Odile while she is well do not put her down later in the day, when she is weak and nobody is near her. */
    @GameTest(template="empty",batch="until_evening_blows_old",timeoutTicks=3000)
    public static void oldBlowsPutNobodyDown(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int od=LowryPeople.ODILE;
        var s=day7(h,f,c,"blowsold",od);
        s=blows(s,f,c,od,LowryBlows.WEAK_DOWN);
        s.thenExecute(()->{h.assertFalse(LowryBeat.downed(f.base(P),od),"well, two do not put her down");UntilEveningCarryTests.strong(f.base(P),od,5);})
            .thenExecuteFor(20,()->h.assertFalse(LowryBeat.downed(f.base(P),od),"down with nobody near her"))
            .thenSucceed();
    }

    /** 0.4.826: the last of Gannett's crowd, struck dead by a reader on day 7, is gone at the next dawn for good: not on the floor on day
     * 17, where Corliss would have left him, nor on the break room's table on day 19. */
    @GameTest(template="empty",batch="until_evening_blows_gannett",timeoutTicks=4000)
    public static void struckDeadBeforeCorlissCome(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int gd=LowryPeople.GANNETT_D;
        var s=nearOther(h,f,c,"blowsgannett",gd);
        s=blows(s,f,c,gd,LowryBlows.DOWN_AT+LowryBlows.KILL_AT);
        s.thenExecute(()->{var l=f.level(P);var b=f.base(P);h.assertTrue(LowryDeaths.cause(b,gd)==LowryDeaths.STRUCK,"struck to death: "+LowryDeaths.cause(b,gd));
                while(UntilEvening.day(b)<UntilEvening.LAST){UntilEvening.dawnNow(l,b);var spot=LowryPeople.spot(UntilEvening.people(b),gd);
                    h.assertTrue(spot==null,"dead since day 7, he lies there again on day "+UntilEvening.BOARD[UntilEvening.day(b)]+": "+spot);}})
            .thenSucceed();
    }

    /** 0.4.826: a blow struck at the top of a jump is answered on the floor: Cope and the reader both have their feet on it. */
    @GameTest(template="empty",batch="until_evening_blows_jump",timeoutTicks=4000)
    public static void answeredOnTheFloor(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int gil=LowryPeople.GIL;
        nearOther(h,f,c,"blowsjump",gil)
            .thenExecute(()->{var p=c[0];p.teleportTo(f.level(P),p.getX(),p.getY()+1,p.getZ(),java.util.Set.of(),p.getYRot(),p.getXRot());blow(f,p,gil);})
            .thenWaitUntil(()->{var b=f.base(P);h.assertTrue(LowryBeat.beatings(b)==1&&LowryBeat.beating(b,0)[1]==LowryBeat.BLOWING,"the blows");})
            .thenExecute(()->{var b=f.base(P);var cope=LowryPeople.find(f.level(P),b,LowryPeople.COPE);
                h.assertTrue(Math.abs(cope.getY()-b.getY())<.1,"Cope up in the air: "+(cope.getY()-b.getY()));
                h.assertTrue(Math.abs(c[0].getY()-b.getY())<.1,"the reader held up in the air: "+(c[0].getY()-b.getY()));})
            .thenExecute(()->h.assertTrue(Boolean.TRUE.equals(lies(c[0])),"on the floor on their own screen too"))
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0||LowryBeat.beating(f.base(P),0)[1]>LowryBeat.BLOWING,"the last blow"))
            .thenExecute(()->h.assertTrue(c[0].getForcedPose()==null&&Boolean.FALSE.equals(lies(c[0])),"and let up on it"))
            .thenSucceed();
    }

    /** 0.4.826: on day 19, a blow on one of another camp and then the coach: nobody takes the reader back off it, in the bay or on the road. */
    @GameTest(template="empty",batch="until_evening_blows_coach_out",timeoutTicks=16000)
    public static void notFollowedOntoTheCoach(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int who=LowryPeople.CORLISS_C;
        UntilEveningOutTests.atTheDoors(h,f,c,"blowscoachout")
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,who),"in his chair"))
            .thenExecute(()->{var at=LowryBlows.frontOf(who);UntilEveningStaffTests.at(f,c[0],at.x,at.z);blow(f,c[0],who);
                h.assertTrue(LowryBeat.beatings(f.base(P))==1,"one of Corliss comes for them");UntilEveningOutTests.aboardB(f,c[0],0);})
            .thenExecuteFor(420,()->h.assertTrue(UntilEveningTests.aboard(f,c[0],LowrySite.B)||UntilEveningTests.aboard(f,c[0],LowrySite.R),"taken back off the coach, "+UntilEvening.leg(f.base(P))+", to "+UntilEveningSnowTests.rel(f,c[0])))
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ 0.4.826: a reader put down by another
    /** What a reader's own client was last told of lying down, since the last look: down, let up, or null for nothing. */
    static Boolean lies(ServerPlayer p){
        NativeTestPlayers.flush(p);Boolean last=null;
        for(var x:NativeTestPlayers.packets(p))
            if(x instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket k&&k.payload() instanceof io.github.knaitoe.theoldesthouse.network.YardCrawlPayload crawl)last=crawl.active();
        return last;
    }
    /** 0.4.826: put down by another reader's blows, a reader is down on their own screen too, is held where they fell though they would walk
     * off, and puts nobody down from the floor; and is let up, on their own screen too. */
    @GameTest(template="empty",batch="until_evening_blows_reader_held",timeoutTicks=4000)
    public static void aReaderDownStaysWhereTheyFell(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var fell=new net.minecraft.world.phys.Vec3[1];var wrong=new java.util.ArrayList<String>();
        var s=UntilEveningPeopleTests.insideAll(h,f,c,"blowsheld")
            .thenExecute(()->{UntilEvening.toDay(f.level(P),f.base(P),3);UntilEveningStaffTests.at(f,c[0],3.5,-157.5);UntilEveningStaffTests.at(f,c[1],4.5,-157.5);});
        for(int i=0;i<LowryBlows.DOWN_AT;i++)s=s.thenIdle(LowryBlows.GAP+1).thenExecute(()->{lies(c[1]);readerBlow(c[0],c[1]);});
        s=s.thenIdle(2).thenExecute(()->{h.assertTrue(LowryBlows.readerDown(f.base(P),c[1].getUUID()),"down");fell[0]=c[1].position();
                if(!Boolean.TRUE.equals(lies(c[1])))wrong.add("nothing told to their own client");
                UntilEveningSnowTests.step(c[1],0,3);})
            .thenIdle(5)
            .thenExecute(()->{if(c[1].position().distanceTo(fell[0])>.3)wrong.add("walked "+c[1].position().distanceTo(fell[0])+" off from where they fell");});
        for(int i=0;i<LowryBlows.DOWN_AT;i++)s=s.thenExecute(()->readerBlow(c[1],c[0])).thenIdle(LowryBlows.GAP+1);
        s.thenExecute(()->{if(LowryBlows.readerDown(f.base(P),c[0].getUUID()))wrong.add("put the other down from the floor");
                h.assertTrue(wrong.isEmpty(),"a reader put down: "+wrong);})
            .thenWaitUntil(()->h.assertFalse(LowryBlows.readerDown(f.base(P),c[1].getUUID()),"up again"))
            .thenExecute(()->{h.assertTrue(c[1].getForcedPose()==null,"let up");h.assertTrue(Boolean.FALSE.equals(lies(c[1])),"and on their own screen");})
            .thenSucceed();
    }

    /** 0.4.826: put down by another as the road out ends, a reader is let up as the House takes them home. */
    @GameTest(template="empty",batch="until_evening_blows_home",timeoutTicks=16000)
    public static void letUpOnTheWayHome(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var back=new net.minecraft.world.phys.Vec3[1];
        UntilEveningOutTests.ridingOut(h,f,c,"blowshome")
            .thenExecute(()->back[0]=UntilEveningTests.sendable(f,c[0]))
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"Rudd's candy bar"))
            .thenExecute(()->{LowryBlows.putDown(f.base(P),c[0]);Talk.choose(c[0],LowryTexts.LEAVE_IT);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenIdle(5)
            .thenExecute(()->h.assertTrue(c[0].getForcedPose()==null,"home, and still made to lie down"))
            .thenSucceed();
    }

    /** 0.4.826: a reader who struck Gil and then, before Cope has reached them, is held down in the dark for stealing: Cope leaves them there. */
    @GameTest(template="empty",batch="until_evening_blows_held_down",timeoutTicks=4000)
    public static void copeLeavesOneHeldDown(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int gil=LowryPeople.GIL;var laid=new int[1];
        nearOther(h,f,c,"blowsheldown",gil)
            .thenExecute(()->{var b=f.base(P);LowryHours.stage(b,3);blow(f,c[0],gil);h.assertTrue(LowryBeat.beatings(b)==1,"Cope comes");
                LowryTheft.caught(b,c[0],LowryPeople.ODILE);h.assertTrue(LowryBox.down(b,c[0].getUUID())&&c[0].isSleeping(),"held down in the dark");UntilEveningEatenTests.lastFade(c[0]);})
            .thenWaitUntil(()->{if(UntilEveningEatenTests.lastFade(c[0])!=null)laid[0]++;h.assertTrue(LowryBeat.beatings(f.base(P))==0,"Cope done with them");})
            .thenIdle(2)
            .thenExecute(()->{h.assertTrue(laid[0]==0,"pulled out of the dark for his blows and laid down again "+laid[0]+" times");h.assertTrue(c[0].isSleeping(),"still held down");})
            .thenSucceed();
    }

    /** 0.4.826: the passenger who would walk out on day 2, beaten down that morning, does not get up to go: they lie there until the dawn,
     * and are gone by it. */
    @GameTest(template="empty",batch="until_evening_blows_walker",timeoutTicks=4000)
    public static void theBeatenDownDoNotWalkOut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int wk=LowryPeople.WALKER;
        var s=UntilEveningPeopleTests.inside(h,f,c,"blowswalker")
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),1))
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,wk),"in their chair"))
            .thenExecute(()->{var at=LowryBlows.frontOf(wk);UntilEveningStaffTests.at(f,c[0],at.x,at.z);LowryHunger.gauge(c[0],16);});
        s=blows(s,f,c,wk,LowryBlows.DOWN_AT);
        s.thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBlows.down(b,wk)&&UntilEveningPickTests.gesture(f,wk)==LowryPeople.DOWN,"down");
                UntilEvening.skip(f.level(P),b,600);})
            .thenExecuteFor(100,()->h.assertTrue(UntilEveningPickTests.gesture(f,wk)==LowryPeople.DOWN,"beaten down, they got up to walk out: gesture "+UntilEveningPickTests.gesture(f,wk)))
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(f.level(P),b);
                h.assertTrue(UntilEvening.people(b).walked()&&LowryPeople.find(f.level(P),b,wk)==null,"gone by the dawn");})
            .thenSucceed();
    }

    /** 0.4.826: Odile, beaten down on the first day, does not get up in its evening to see the reader to bed. */
    @GameTest(template="empty",batch="until_evening_blows_bedtime",timeoutTicks=4000)
    public static void theBeatenDownSeeNobodyToBed(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int od=LowryPeople.ODILE;
        var s=UntilEveningPeopleTests.inside(h,f,c,"blowsbedtime")
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,od),"Odile in her chair"))
            .thenExecute(()->{f.at(c[0],P,.5,0,-168.5);LowryHunger.gauge(c[0],16);});
        s=blows(s,f,c,od,LowryBlows.DOWN_AT);
        s.thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBeat.downed(b,od)&&UntilEveningPickTests.gesture(f,od)==LowryPeople.DOWN,"down");
                UntilEvening.skip(f.level(P),b,UntilEvening.DAY_LENGTH+LowryBedtime.TELL_AT);})
            .thenExecuteFor(100,()->h.assertTrue(UntilEveningPickTests.gesture(f,od)==LowryPeople.DOWN,"beaten down, she got up to see them to bed: gesture "+UntilEveningPickTests.gesture(f,od)))
            .thenSucceed();
    }

    /** 0.4.826: killed on the first day, Mrs. Tran lies by the chair she had on it, that day and at the next dawn; and she is carried from
     * there along the gap between the rows, those carrying her coming to her on their feet, clear of the chairs. */
    @GameTest(template="empty",batch="until_evening_blows_day_one_dead",timeoutTicks=6000)
    public static void deadWhereTheySatOnDayOne(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int tr=LowryPeople.TRAN;var sat=new net.minecraft.world.phys.Vec3[1];var began=new long[1];
        var s=UntilEveningPeopleTests.inside(h,f,c,"blowsdayonedead")
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,tr),"in her seat"))
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.allStrong(b);sat[0]=LowryPeople.find(f.level(P),b,tr).position();LowryHunger.gauge(c[0],16);});
        s=blows(s,f,c,tr,LowryBlows.DOWN_AT+LowryBlows.KILL_AT);
        s.thenExecute(()->{var l=f.level(P);var b=f.base(P);h.assertTrue(LowryDeaths.cause(b,tr)==LowryDeaths.STRUCK,"killed");
                double off=LowryPeople.find(l,b,tr).position().distanceTo(sat[0]);h.assertTrue(off<2.5,"dead across the room from where she sat: "+off);
                UntilEvening.dawnNow(l,b);UntilEveningCarryTests.allStrong(b);
                off=LowryPeople.find(l,b,tr).position().distanceTo(sat[0]);h.assertTrue(off<2.5,"moved in the night, dead: "+off);
                UntilEveningWatchTests.lookAt(f,c[0],new net.minecraft.world.phys.Vec3(-4.5,0,-161.5));UntilEvening.skip(l,b,LowryCarry.CARRY_AT);})
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))==LowryScenes.GATHER,"they come for her"))
            .thenExecute(()->began[0]=f.level(P).getGameTime())
            .thenWaitUntil(()->h.assertTrue(LowryScenes.beat(f.base(P))>=LowryScenes.LIFT,"lifted"))
            .thenExecute(()->{long t=f.level(P).getGameTime()-began[0];h.assertTrue(t<LowryScenes.LEG_LONGEST-20,"nobody could stand where she is lifted from: "+t);})
            .thenSucceed();
    }
}
