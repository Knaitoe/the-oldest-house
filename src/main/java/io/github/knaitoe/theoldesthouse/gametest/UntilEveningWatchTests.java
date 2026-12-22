package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.775, Until Evening, part 5 (docs/UNTIL_EVENING_0_4_775.md): the watch. A reader may take the end chair in the evening and keep the
 * watch into the night, until they lie down, at most two minutes. What happens in the dark happens whether anyone watches: the night
 * after day 4 Corliss beats Gil by their box, and from day 7 Ro puts his hand in the box.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningWatchTests {
    private UntilEveningWatchTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_watch_take") public static void take(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_limit") public static void limit(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_beating") public static void beating(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_join") public static void join(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_ro") public static void ro(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_nobody") public static void nobody(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_ro4") public static void ro4(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_sumner") public static void sumner(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_sumner_unseen") public static void sumnerUnseen(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_faint") public static void faint(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_seen") public static void seen(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_benny") public static void benny(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_benny_fed") public static void bennyFed(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_ro_dead") public static void roDead(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_benny_down") public static void bennyDown(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_benny_not_fed") public static void bennyNotFed(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_marnie_down") public static void marnieDown(ServerLevel l){UntilEveningTests.close();}

    static boolean use(LiteraryTests.Fixture f,ServerPlayer p,BlockPos at){return UntilEvening.use(p,at,f.level(P).getBlockState(at));}
    static BlockPos endChair(LiteraryTests.Fixture f){return f.base(P).offset(LowrySite.END_CHAIR);}
    /** The stay moved to day index {@code day}, and on into its evening. */
    static void evening(LiteraryTests.Fixture f,int day){var l=f.level(P);var b=f.base(P);UntilEvening.toDay(l,b,day);UntilEvening.skip(l,b,UntilEvening.DAY_LENGTH);}
    /** The reader on watch on day index {@code day}, and the night come. */
    static GameTestSequence onWatch(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String name,int day){
        return UntilEveningPeopleTests.inside(h,f,c,name)
            .thenExecute(()->evening(f,day))
            .thenIdle(2)
            .thenExecute(()->{h.assertTrue(UntilEvening.evening(f.base(P)),"the evening");h.assertTrue(use(f,c[0],endChair(f)),"a hand on the end chair");
                h.assertTrue(LowryWatch.watching(f.base(P),c[0].getUUID()),"on watch");})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.night(f.base(P)),"the night comes"));
    }
    static int blows(ServerPlayer p){p.connection.resumeFlushing();int n=0;for(var s:NativeTestPlayers.sounds(p))if(s.getSound().value()==LowryRegistry.BLOW.get())n++;return n;}

    /** On watch, the night runs past its usual length; lying down on their own chair, the dawn comes. */
    @GameTest(template="empty",batch="until_evening_watch_take",timeoutTicks=4000)
    public static void takingTheWatch(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onWatch(h,f,c,"take",1)
            .thenExecuteAfter(UntilEvening.NIGHT+20,()->h.assertTrue(UntilEvening.night(f.base(P))&&LowryWatch.watching(f.base(P),c[0].getUUID()),"still night, still on watch"))
            .thenExecute(()->{var p=c[0];var own=UntilEvening.ownChair(f.base(P),p.getUUID());
                h.assertTrue(use(f,p,own)&&p.isSleeping(),"lying down on their own chair");
                h.assertFalse(LowryWatch.watching(f.base(P),p.getUUID()),"off watch");})
            .thenExecuteAfter(UntilEvening.NIGHT+5,()->h.assertFalse(UntilEvening.night(f.base(P)),"the dawn"))
            .thenSucceed();
    }

    /** A watcher who never lies down sees the dawn come at two minutes. */
    @GameTest(template="empty",batch="until_evening_watch_limit",timeoutTicks=7000)
    public static void theWatchEndsAtTwoMinutes(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onWatch(h,f,c,"limit",1)
            .thenExecuteAfter(LowryWatch.WATCH_LIMIT-20,()->h.assertTrue(UntilEvening.night(f.base(P)),"still night near the limit"))
            .thenExecuteAfter(40,()->h.assertFalse(UntilEvening.night(f.base(P)),"the dawn at the limit"))
            .thenSucceed();
    }

    /** The reader in the middle of the room, looking toward {@code local} (from the copy's base). */
    static void lookAt(LiteraryTests.Fixture f,ServerPlayer p,net.minecraft.world.phys.Vec3 local){
        var b=f.base(P);if(p.isSleeping())p.stopSleeping();var from=new net.minecraft.world.phys.Vec3(b.getX()+2.5,b.getY()+1.6,b.getZ()-167.5);
        var to=local.add(b.getX(),b.getY()+.5,b.getZ());var d=to.subtract(from);
        float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z)),pitch=(float)Math.toDegrees(-Math.atan2(d.y,Math.sqrt(d.x*d.x+d.z*d.z)));
        p.teleportTo(f.level(P),b.getX()+2.5,b.getY(),b.getZ()-167.5,java.util.Set.of(),yaw,pitch);
    }
    /** Day index {@code day} with its box set out, the reader looking toward {@code local} (or, with null, facing the bay door, the room at
     * their back), and the day moved on to {@code at}. */
    static GameTestSequence morning(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String name,int day,int at,net.minecraft.world.phys.Vec3 local){
        return UntilEveningPeopleTests.inside(h,f,c,name)
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),day))
            .thenWaitUntil(()->h.assertTrue(LowryBox.box(f.base(P))!=null,"the box"))
            .thenExecute(()->{if(local==null)UntilEveningSceneTests.facingTheBayDoor(f,c[0]);else lookAt(f,c[0],local);UntilEvening.skip(f.level(P),f.base(P),at);});
    }
    static LiteraryActor actor(LiteraryTests.Fixture f,int who){return LowryPeople.find(f.level(P),f.base(P),who);}

    /** The morning of day 4: Gil down by Corliss's machine, Cope over him. A reader who stands against it stops the blows, and Gil goes back
     * to his seat, hurt less. */
    @GameTest(template="empty",batch="until_evening_watch_beating",timeoutTicks=4000)
    public static void theBeatingOnDayFour(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        morning(h,f,c,"beating",2,LowryBeat.GIL_AT,LowryWatch.GIL_AT)
            .thenWaitUntil(()->{var gil=actor(f,LowryPeople.GIL);var cope=actor(f,LowryPeople.COPE);
                h.assertTrue(gil!=null&&gil.gesture()==LowryPeople.DOWN,"Gil down");
                h.assertTrue(cope!=null&&cope.gesture()==LowryPeople.STRIKE,"Cope over him");
                h.assertTrue(UntilEveningBeatTests.falling(f.base(P),1),"the blows falling");})
            .thenExecute(()->{
                UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.COPE);
                h.assertTrue(f.own(c[0],P).getInt("Beating")==2,"stood against it");
                var rudd=actor(f,LowryPeople.RUDD);h.assertTrue(rudd!=null&&rudd.saidWithin(LowryTexts.BEAT_STOPPED,20),"Rudd stops it");
                blows(c[0]);})
            .thenExecuteAfter(60,()->h.assertTrue(blows(c[0])==0,"no blow follows"))
            .thenWaitUntil(()->{var b=f.base(P);var gil=actor(f,LowryPeople.GIL);var spot=LowryPeople.spot(UntilEvening.people(b),LowryPeople.GIL);
                h.assertTrue(gil!=null&&spot!=null&&gil.position().distanceTo(spot.at().add(b.getX(),b.getY(),b.getZ()))<.2,"Gil in his seat");})
            .thenExecute(()->h.assertTrue(LowryWatch.gilHurt(f.base(P))==2,"stopped by a reader: "+LowryWatch.gilHurt(f.base(P))))
            .thenSucceed();
    }

    /** A hand on Gil while he is down is joining in. */
    @GameTest(template="empty",batch="until_evening_watch_join",timeoutTicks=4000)
    public static void joiningIn(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        morning(h,f,c,"join",2,LowryBeat.GIL_AT,LowryWatch.GIL_AT)
            .thenWaitUntil(()->h.assertTrue(UntilEveningBeatTests.falling(f.base(P),1),"the blows falling"))
            .thenExecute(()->{
                var gil=UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.GIL);
                h.assertTrue(f.own(c[0],P).getInt("Beating")==1,"joined in");
                h.assertTrue(gil.saidWithin(LowryTexts.BEAT_PLEASE,20),"Gil says please");})
            .thenSucceed();
    }

    /** The night after day 4, now, Ro gets up and takes one thing from the box; a watcher facing it sees him. */
    @GameTest(template="empty",batch="until_evening_watch_ro4",timeoutTicks=4000)
    public static void roOnTheNightAfterDayFour(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var before=new int[1];
        UntilEveningPeopleTests.inside(h,f,c,"ro4")
            .thenExecute(()->evening(f,2))
            .thenWaitUntil(()->h.assertTrue(LowryBox.box(f.base(P))!=null,"the box"))
            .thenExecute(()->{var p=c[0];h.assertTrue(use(f,p,endChair(f)),"on watch");
                p.teleportTo(f.level(P),p.getX(),p.getY(),p.getZ(),java.util.Set.of(),180,10);before[0]=LowryBox.count(LowryBox.box(f.base(P)));})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.night(f.base(P)),"the night"))
            .thenWaitUntil(()->{
                h.assertTrue(LowryBox.count(LowryBox.box(f.base(P)))==before[0]-1,"one thing fewer: "+before[0]+" to "+LowryBox.count(LowryBox.box(f.base(P))));
                h.assertTrue(f.own(c[0],P).getInt("SawRoAtBox")==1,"seen");})
            .thenSucceed();
    }

    /** With nobody looking, Gil is still beaten on the morning of day 4, at once; and from the night after it the box loses one thing to
     * Ro. */
    @GameTest(template="empty",batch="until_evening_watch_nobody",timeoutTicks=4000)
    public static void nightsNobodyWatches(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        morning(h,f,c,"nobody",2,LowryBeat.GIL_AT,null)
            .thenWaitUntil(()->h.assertTrue(LowryWatch.gilHurt(f.base(P))==1,"Gil beaten, unwatched: "+LowryWatch.gilHurt(f.base(P))))
            .thenExecute(()->{
                var l=f.level(P);var b=f.base(P);h.assertTrue(LowryBeat.beatings(b)==0,"done at once");
                h.assertTrue(actor(f,LowryPeople.GIL).gesture()!=LowryPeople.DOWN,"nobody moved");
                // The day's ration set out first (LowryRation), so what the box loses in the night is Ro's alone.
                LowryRation.setOut(l,b);var box=LowryBox.box(b);int was=LowryBox.count(box);
                UntilEvening.dawnNow(l,b);
                h.assertTrue(LowryBox.count(box)==was-1,"one fewer: "+was+" to "+LowryBox.count(box));})
            .thenSucceed();
    }

    /** Day 7: the man from Sumner Falls down in front of Gannett's front row, two of Gannett's beating him. A reader who stands in front of
     * it is beaten down, and it goes on. */
    @GameTest(template="empty",batch="until_evening_watch_sumner",timeoutTicks=4000)
    public static void theSumnerManBeaten(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var n=new int[1];
        morning(h,f,c,"sumner",3,LowryBeat.SUMNER_AT,LowryBeat.SUMNER_DOWN)
            .thenWaitUntil(()->{
                h.assertTrue(actor(f,LowryPeople.SUMNER_A).gesture()==LowryPeople.DOWN,"the man down");
                h.assertTrue(actor(f,LowryPeople.GANNETT_C).gesture()==LowryPeople.STRIKE&&actor(f,LowryPeople.GANNETT_D).gesture()==LowryPeople.STRIKE,"two over him");
                h.assertTrue(UntilEveningBeatTests.falling(f.base(P),1),"the blows falling");})
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(actor(f,LowryPeople.GANNETT_A).saidWithin(LowryTexts.SUMNER_CANDY,40),"hers, she says");
                UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.GANNETT_C);
                h.assertTrue(f.own(c[0],P).getInt("Stood")==1,"stood");
                var v=LowryBeat.beating(b,0);h.assertTrue(v.length>0&&v[3]==0,"not stopped");n[0]=v[2];})
            .thenWaitUntil(()->{var b=f.base(P);h.assertTrue(LowryBeat.beatings(b)==0||LowryBeat.beating(b,0)[2]>n[0],"it goes on");})
            .thenSucceed();
    }

    /** Unwatched, it simply happens: nobody moves, and it is done. */
    @GameTest(template="empty",batch="until_evening_watch_sumner_unseen",timeoutTicks=4000)
    public static void theSumnerManUnwatched(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        morning(h,f,c,"sumnerunseen",3,LowryBeat.SUMNER_AT,null)
            .thenWaitUntil(()->h.assertTrue((LowryBeat.scripted(f.base(P))&LowryBeat.SUMNER)!=0,"it has happened"))
            .thenExecute(()->{h.assertTrue(LowryBeat.beatings(f.base(P))==0,"done at once");
                h.assertTrue(actor(f,LowryPeople.SUMNER_A).gesture()!=LowryPeople.DOWN,"nobody moved");})
            .thenSucceed();
    }

    /** From day 7, Ro gets up in the night and takes one thing from the box; a watcher facing it sees him. */
    @GameTest(template="empty",batch="until_evening_watch_ro",timeoutTicks=4000)
    public static void roAtTheBox(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var before=new int[1];
        UntilEveningPeopleTests.inside(h,f,c,"ro")
            .thenExecute(()->evening(f,3))
            .thenWaitUntil(()->h.assertTrue(LowryBox.box(f.base(P))!=null,"the box"))
            .thenExecute(()->{var p=c[0];h.assertTrue(use(f,p,endChair(f)),"on watch");
                p.teleportTo(f.level(P),p.getX(),p.getY(),p.getZ(),java.util.Set.of(),180,10);before[0]=LowryBox.count(LowryBox.box(f.base(P)));})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.night(f.base(P)),"the night"))
            .thenWaitUntil(()->{
                h.assertTrue(LowryBox.count(LowryBox.box(f.base(P)))==before[0]-1,"one thing fewer: "+before[0]+" to "+LowryBox.count(LowryBox.box(f.base(P))));
                h.assertTrue(f.own(c[0],P).getInt("SawRoAtBox")==1,"seen");})
            .thenSucceed();
    }

    /** At nothing, a reader cannot keep the watch: their eyes close, and they lie down on the end chair. */
    @GameTest(template="empty",batch="until_evening_watch_faint",timeoutTicks=4000)
    public static void noWatchAtNothing(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"faint")
            .thenExecute(()->{evening(f,1);LowryHunger.gauge(c[0],0);})
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];UntilEveningQuartersTests.told(p);
                h.assertTrue(use(f,p,endChair(f)),"a hand on the end chair");
                h.assertTrue(p.isSleeping()&&!LowryWatch.watching(f.base(P),p.getUUID()),"lying down, not on watch");
                h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.WATCH_FAINT),"told");})
            .thenSucceed();
    }

    /** In the night, a reader on watch looking at another reader sees them; asleep, they see nothing. */
    @GameTest(template="empty",batch="until_evening_watch_seen",timeoutTicks=4000)
    public static void seenByAWatcher(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"seen")
            .thenExecute(()->evening(f,1))
            .thenIdle(2)
            .thenExecute(()->{var a=c[0];var b=c[1];
                h.assertTrue(use(f,a,UntilEvening.ownChair(f.base(P),a.getUUID()))&&a.isSleeping(),"A lies down");
                h.assertTrue(use(f,b,endChair(f))&&LowryWatch.watching(f.base(P),b.getUUID()),"B on watch");})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.night(f.base(P)),"the night"))
            .thenExecute(()->{var a=c[0];var b=c[1];var l=f.level(P);
                var from=a.getEyePosition().add(4,1.2,0);
                double dx=a.getX()-from.x,dz=a.getZ()-from.z,dy=a.getEyeY()-from.y;
                float yaw=(float)Math.toDegrees(Math.atan2(-dx,dz)),pitch=(float)-Math.toDegrees(Math.atan2(dy,Math.sqrt(dx*dx+dz*dz)));
                b.teleportTo(l,from.x,from.y-b.getEyeHeight(),from.z,java.util.Set.of(),yaw,pitch);
                h.assertTrue(LowryPeople.seenBy(l,f.base(P),a)==-2,"seen by the watcher: "+LowryPeople.seenBy(l,f.base(P),a));
                h.assertTrue(use(f,b,UntilEvening.ownChair(f.base(P),b.getUUID()))&&b.isSleeping(),"B lies down");
                h.assertTrue(LowryPeople.seenBy(l,f.base(P),a)==-1,"nobody sees: "+LowryPeople.seenBy(l,f.base(P),a));})
            .thenSucceed();
    }

    /** From day 10 Benny gets up in the night, knocks at the staff door and is let in; a watcher facing it sees him go in, and he is back
     * dozing in his chair before the dawn. */
    @GameTest(template="empty",batch="until_evening_watch_benny",timeoutTicks=4000)
    public static void bennyLetIn(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"benny")
            .thenExecute(()->evening(f,4))
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];LowryHunger.gauge(p,16);h.assertTrue(use(f,p,endChair(f))&&LowryWatch.watching(f.base(P),p.getUUID()),"on watch");
                p.teleportTo(f.level(P),p.getX(),p.getY(),p.getZ(),java.util.Set.of(),166,0);})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.night(f.base(P)),"the night"))
            .thenWaitUntil(()->{h.assertTrue(UntilEveningStaffTests.open(f),"the door opens");h.assertTrue(f.own(c[0],P).getInt("SawBennyLetIn")==1,"seen let in");})
            .thenWaitUntil(()->{
                var b=f.base(P);h.assertTrue(UntilEvening.night(b),"still night");
                var benny=LowryPeople.find(f.level(P),b,LowryPeople.BENNY);
                h.assertTrue(benny!=null&&LowryPeople.asleep(benny.gesture())&&UntilEveningPeopleTests.placed(f,LowryPeople.BENNY),"back, and asleep where he sleeps");})
            .thenSucceed();
    }

    /** Benny is fed behind the staff door, watched or not: at one on day 10 with nothing in his lap, he is above one after the dawn. */
    @GameTest(template="empty",batch="until_evening_watch_benny_fed",timeoutTicks=4000)
    public static void bennyFedUnwatched(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"bennyfed")
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),4))
            .thenIdle(2)
            .thenExecute(()->{
                var b=f.base(P);h.assertTrue(LowryBox.share(b,LowryPeople.BENNY).isEmpty(),"nothing in his lap");
                LowryBox.need(b,LowryPeople.BENNY,1);UntilEvening.dawnNow(f.level(P),b);
                h.assertTrue(LowryBox.need(b,LowryPeople.BENNY)>1,"fed: "+LowryBox.need(b,LowryPeople.BENNY));})
            .thenSucceed();
    }

    /** 0.4.826: Ro, dead in his chair, stays there through a watch night, and nothing leaves the box for him, that night or at its dawn. */
    @GameTest(template="empty",batch="until_evening_watch_ro_dead",timeoutTicks=4000)
    public static void theDeadDoNotGetUpInTheNight(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var before=new int[1];var lay=new net.minecraft.world.phys.Vec3[1];
        UntilEveningPeopleTests.inside(h,f,c,"rodead")
            .thenExecute(()->evening(f,2))
            .thenWaitUntil(()->h.assertTrue(LowryBox.box(f.base(P))!=null,"the box"))
            .thenExecute(()->{var b=f.base(P);LowryRation.done(b);LowryDeaths.fall(b,LowryPeople.RO,LowryDeaths.STRUCK);h.assertTrue(use(f,c[0],endChair(f)),"on watch");})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.night(f.base(P)),"the night"))
            .thenExecute(()->{lay[0]=actor(f,LowryPeople.RO).position();before[0]=LowryBox.count(LowryBox.box(f.base(P)));})
            .thenExecuteFor(400,()->{var ro=actor(f,LowryPeople.RO);
                h.assertTrue(ro!=null&&ro.position().distanceTo(lay[0])<.3,"dead, he got up and walked: "+(ro==null?"gone":ro.position().distanceTo(lay[0])));
                h.assertTrue(LowryBox.count(LowryBox.box(f.base(P)))==before[0],"something taken for a dead man in the night");})
            .thenExecute(()->{var b=f.base(P);UntilEvening.dawnNow(f.level(P),b);
                h.assertTrue(LowryBox.count(LowryBox.box(b))==before[0],"something taken for a dead man at the dawn: "+before[0]+" to "+LowryBox.count(LowryBox.box(b)));})
            .thenSucceed();
    }

    /** 0.4.826: Benny, beaten down in the evening of day 10, lies where he fell through the night, and nobody comes to the staff door. */
    @GameTest(template="empty",batch="until_evening_watch_benny_down",timeoutTicks=4000)
    public static void theBeatenDownStayDownAllNight(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"bennydown")
            .thenExecute(()->{evening(f,4);h.assertTrue(LowryBeat.beat(f.base(P),LowryPeople.BENNY,new int[]{LowryPeople.RO},false),"beaten");})
            .thenWaitUntil(()->{var b=f.base(P);h.assertTrue(LowryBeat.beatings(b)==0&&LowryBeat.downed(b,LowryPeople.BENNY)&&UntilEveningPeopleTests.placed(f,LowryPeople.BENNY),"down where he fell");})
            .thenExecute(()->{LowryHunger.gauge(c[0],16);h.assertTrue(use(f,c[0],endChair(f)),"on watch");})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.night(f.base(P)),"the night"))
            .thenExecuteFor(400,()->{var benny=actor(f,LowryPeople.BENNY);var fell=UntilEveningBeatTests.fell(f.base(P),LowryPeople.BENNY);
                h.assertTrue(benny!=null&&benny.gesture()==LowryPeople.DOWN&&benny.position().distanceTo(fell)<.3,"beaten down, he got up in the night: "+(benny==null?"gone":benny.gesture()+" "+benny.position().distanceTo(fell)));
                h.assertFalse(UntilEveningStaffTests.open(f),"let in at the staff door");})
            .thenSucceed();
    }

    /** 0.4.826: and so he is not fed behind it: at one on day 10 with nothing in his lap, beaten down, he is no better at the dawn. */
    @GameTest(template="empty",batch="until_evening_watch_benny_not_fed",timeoutTicks=4000)
    public static void theBeatenDownAreNotFedAtTheDoor(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"bennynotfed")
            .thenExecute(()->{UntilEvening.toDay(f.level(P),f.base(P),4);h.assertTrue(LowryBeat.beat(f.base(P),LowryPeople.BENNY,new int[]{LowryPeople.RO},false),"beaten");})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.downed(f.base(P),LowryPeople.BENNY),"down"))
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBox.share(b,LowryPeople.BENNY).isEmpty(),"nothing in his lap");
                LowryBox.need(b,LowryPeople.BENNY,1);UntilEvening.dawnNow(f.level(P),b);
                h.assertTrue(LowryBox.need(b,LowryPeople.BENNY)==1,"beaten down, he was fed behind the staff door: "+LowryBox.need(b,LowryPeople.BENNY));})
            .thenSucceed();
    }

    /** 0.4.826: Marnie, beaten down by a reader first, lies where she is while Cope beats Gil on the morning of day 4. */
    @GameTest(template="empty",batch="until_evening_watch_marnie_down",timeoutTicks=5000)
    public static void theBeatenDownDoNotStandBy(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int mar=LowryPeople.MARNIE;var up=new int[]{-1};
        var s=UntilEveningPeopleTests.inside(h,f,c,"marniedown")
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),2))
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,mar),"Marnie in her seat"))
            .thenExecute(()->{var at=LowryBlows.frontOf(mar);UntilEveningStaffTests.at(f,c[0],at.x,at.z);LowryHunger.gauge(c[0],16);});
        s=UntilEveningBlowsTests.blows(s,f,c,mar,LowryBlows.DOWN_AT);
        // The morning put back a while, so that Cope is done with the reader before he starts on Gil.
        s.thenExecute(()->{h.assertTrue(LowryBlows.down(f.base(P),mar),"Marnie down");UntilEvening.skip(f.level(P),f.base(P),-1000);})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0,"Cope done with the reader"))
            .thenExecute(()->{var b=f.base(P);lookAt(f,c[0],LowryWatch.GIL_AT);UntilEvening.skip(f.level(P),b,Math.max(0,LowryBeat.GIL_AT-UntilEvening.dayTime(b)));})
            .thenWaitUntil(()->{int g=actor(f,mar).gesture();if(g!=LowryPeople.DOWN)up[0]=g;
                h.assertTrue(LowryWatch.gilHurt(f.base(P))==1&&LowryBeat.beatings(f.base(P))==0,"Gil beaten");})
            .thenExecute(()->h.assertTrue(up[0]<0,"beaten down, she got up to stand by: gesture "+up[0]))
            .thenSucceed();
    }
}
