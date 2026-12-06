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
    @AfterBatch(batch="until_evening_watch_faint") public static void faint(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_seen") public static void seen(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_benny") public static void benny(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_watch_benny_fed") public static void bennyFed(ServerLevel l){UntilEveningTests.close();}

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

    /** The night after day 4: Gil down, Cope over him. A watcher who stands against it stops the blows, and Gil is in his seat by
     * morning, hurt less. */
    @GameTest(template="empty",batch="until_evening_watch_beating",timeoutTicks=4000)
    public static void theBeatingOnDayFour(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onWatch(h,f,c,"beating",2)
            .thenExecuteAfter(40,()->{
                var l=f.level(P);var b=f.base(P);
                var gil=LowryPeople.find(l,b,LowryPeople.GIL);var cope=LowryPeople.find(l,b,LowryPeople.COPE);
                h.assertTrue(gil!=null&&gil.gesture()==LowryPeople.DOWN,"Gil down");
                h.assertTrue(cope!=null&&cope.gesture()==LowryPeople.STRIKE,"Cope over him");
                UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.COPE);
                h.assertTrue(f.own(c[0],P).getInt("Beating")==2,"stood against it");
                var rudd=LowryPeople.find(l,b,LowryPeople.RUDD);h.assertTrue(rudd!=null&&rudd.saidWithin(LowryTexts.BEAT_STOPPED,20),"Rudd stops it");
                blows(c[0]);})
            .thenExecuteAfter(60,()->h.assertTrue(blows(c[0])==0,"no blow follows"))
            .thenExecute(()->UntilEvening.dawnNow(f.level(P),f.base(P)))
            .thenExecute(()->{
                var b=f.base(P);var gil=LowryPeople.find(f.level(P),b,LowryPeople.GIL);var spot=LowryPeople.spot(UntilEvening.people(b),LowryPeople.GIL);
                h.assertTrue(gil!=null&&spot!=null&&gil.position().distanceTo(spot.at().add(b.getX(),b.getY(),b.getZ()))<.2,"Gil in his seat");
                h.assertTrue(LowryWatch.gilHurt(b)==2,"stopped by a reader: "+LowryWatch.gilHurt(b));})
            .thenSucceed();
    }

    /** A hand on Gil while he is down is joining in. */
    @GameTest(template="empty",batch="until_evening_watch_join",timeoutTicks=4000)
    public static void joiningIn(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onWatch(h,f,c,"join",2)
            .thenExecuteAfter(40,()->{
                var gil=UntilEveningPeopleTests.talkTo(f,c[0],LowryPeople.GIL);
                h.assertTrue(f.own(c[0],P).getInt("Beating")==1,"joined in");
                h.assertTrue(gil.saidWithin(LowryTexts.BEAT_PLEASE,20),"Gil says please");})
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

    /** With nobody on watch the nights still happen: Gil is beaten after day 4, and from day 7 the box loses one thing to Ro. */
    @GameTest(template="empty",batch="until_evening_watch_nobody",timeoutTicks=4000)
    public static void nightsNobodyWatches(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"nobody")
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),2))
            .thenWaitUntil(()->h.assertTrue(LowryBox.box(f.base(P))!=null,"the box"))
            .thenExecute(()->{
                var l=f.level(P);var b=f.base(P);var p=c[0];
                UntilEvening.dawnNow(l,b);h.assertTrue(LowryWatch.gilHurt(b)==1,"Gil beaten, unwatched: "+LowryWatch.gilHurt(b));
                var box=LowryBox.box(b);int was=LowryBox.count(box),held=UntilEveningBoxTests.held(p);
                UntilEvening.dawnNow(l,b);
                int ration=UntilEveningBoxTests.held(p)-held;for(int w:UntilEveningBoxTests.ASHBY)ration+=UntilEveningBoxTests.things(f,w);
                h.assertTrue(LowryBox.count(box)==was-ration-1,"one fewer than the ration left: "+was+", "+ration+", "+LowryBox.count(box));})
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
                h.assertTrue(benny!=null&&benny.gesture()==LowryPeople.DOZE&&UntilEveningPeopleTests.placed(f,LowryPeople.BENNY),"back in his chair");})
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
}
