package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.772, Until Evening, part 3 (docs/UNTIL_EVENING_0_4_772.md): days and sleep at Lowry Transfer. A reader lies down across their
 * camp's chairs; the day ends when every reader in the copy has, or on its own after the evening; the board turns, the people go where
 * the new day puts them, and each reader wakes on their own chair. The loudspeaker speaks once a day.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningDaysTests {
    private UntilEveningDaysTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_days_lie") public static void lie(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_not_yours") public static void notYours(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_taken") public static void taken(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_night") public static void night(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_got_up") public static void gotUp(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_again") public static void again(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_clock") public static void clock(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_nineteen") public static void nineteen(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_evening") public static void evening(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_on_its_own") public static void onItsOwn(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_speaker") public static void speaker(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_speaker_cut") public static void speakerCut(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_speaker_silent") public static void speakerSilent(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_thinner") public static void thinner(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_days_comes_back") public static void comesBack(ServerLevel l){UntilEveningTests.close();}

    /** The chair row's cell at (x, z) from the copy's base. */
    static BlockPos chair(LiteraryTests.Fixture f,int x,int z){return f.base(P).offset(x,0,z);}
    /** A reader puts a hand on a chair, as a click would. */
    static boolean use(LiteraryTests.Fixture f,ServerPlayer p,int x,int z){var at=chair(f,x,z);return UntilEvening.use(p,at,f.level(P).getBlockState(at));}

    /** A reader in the waiting room lies down across a free pair of chairs: asleep there, along the row, and still asleep a while later,
     * never counted toward the night passing for the whole dimension. */
    @GameTest(template="empty",batch="until_evening_days_lie",timeoutTicks=4000)
    public static void aReaderLiesAcrossTheChairs(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"lie")
            .thenExecute(()->{
                use(f,c[0],-14,-169);
                h.assertTrue(c[0].isSleeping(),"asleep on the chairs");
                h.assertTrue(c[0].getSleepingPos().orElseThrow().equals(chair(f,-14,-169)),"where the hand was: "+c[0].getSleepingPos());
                var d=c[0].getBedOrientation();h.assertTrue(d!=null&&d.getAxis()==Direction.Axis.Z,"along the row: "+d);
            })
            .thenIdle(120)
            .thenExecute(()->{
                h.assertTrue(c[0].isSleeping(),"still asleep");
                h.assertFalse(c[0].isSleepingLongEnough(),"never asleep long enough to pass the dimension's night");
            })
            .thenSucceed();
    }

    /** On day 1 anyone sits where they like; from day 2 a reader lies down only on their own camp's chairs. */
    @GameTest(template="empty",batch="until_evening_days_not_yours",timeoutTicks=4000)
    public static void notAnotherCampsChairs(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"notyours")
            .thenExecute(()->{
                use(f,c[0],11,-164);h.assertTrue(c[0].isSleeping(),"on day 1 the east wall's chairs are anyone's");
                c[0].stopSleepInBed(true,true);h.assertFalse(c[0].isSleeping(),"up again");
                UntilEvening.toDay(l,f.base(P),1);
                use(f,c[0],11,-164);h.assertFalse(c[0].isSleeping(),"on day 2 they are Corliss's");
            })
            .thenSucceed();
    }

    /** Nobody lies down across somebody sitting there. */
    @GameTest(template="empty",batch="until_evening_days_taken",timeoutTicks=4000)
    public static void notWhereSomebodySits(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"taken")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),1))
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.RO),"Ro at the day-2 chair"))
            .thenExecute(()->{use(f,c[0],-12,-169);h.assertFalse(c[0].isSleeping(),"not across Ro");})
            .thenSucceed();
    }

    /** Whether a reader is asleep across their own chair. */
    static boolean onOwnChair(LiteraryTests.Fixture f,ServerPlayer p){return p.isSleeping()&&p.getSleepingPos().orElseThrow().equals(UntilEvening.ownChair(f.base(P),p.getUUID()));}

    /** Review Focus 1 and 2: in company the day ends only once every reader in the copy has lain down. Then the dark, the board turns
     * to day 2, and each reader wakes on their own chair, a different one each. */
    @GameTest(template="empty",batch="until_evening_days_night",timeoutTicks=5000)
    public static void theDayEndsWhenEveryoneLiesDown(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var l=f.level(P);
        UntilEveningPeopleTests.insideAll(h,f,c,"night")
            .thenExecute(()->{use(f,c[0],-14,-169);h.assertTrue(c[0].isSleeping(),"the first lies down");})
            .thenIdle(100)
            .thenExecute(()->{h.assertTrue(UntilEvening.day(f.base(P))==0,"one asleep is not the day's end");use(f,c[1],-14,-167);h.assertTrue(c[1].isSleeping(),"the second lies down");})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.day(f.base(P))==1,"day 2"))
            .thenWaitUntil(()->h.assertTrue(onOwnChair(f,c[0])&&onOwnChair(f,c[1]),"each wakes on their own chair"))
            .thenExecute(()->{
                h.assertFalse(UntilEvening.ownChair(f.base(P),c[0].getUUID()).equals(UntilEvening.ownChair(f.base(P),c[1].getUUID())),"two chairs, not one");
                var s=l.getBlockState(f.base(P).offset(LowrySite.BOARD_DAY));h.assertTrue(LowryBlock.is(s,LowryBlock.Kind.BOARD_DAY_A)&&LowryBlock.stage(s)==1,"the board turns: "+s);
                h.assertFalse(UntilEvening.night(f.base(P)),"and it is day");
            })
            .thenSucceed();
    }

    /** Review Focus 1: a reader who lay down and got up again is not counted. */
    @GameTest(template="empty",batch="until_evening_days_got_up",timeoutTicks=5000)
    public static void getUpAndItDoesNotCount(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"gotup")
            .thenExecute(()->{use(f,c[0],-14,-169);c[0].stopSleepInBed(true,true);use(f,c[1],-12,-164);})
            .thenIdle(200)
            .thenExecute(()->h.assertTrue(UntilEvening.day(f.base(P))==0&&!UntilEvening.night(f.base(P)),"still day 1"))
            .thenSucceed();
    }

    /** Review Focus 2: a reader still lying from the night does not end the next day; they lie down again by hand. */
    @GameTest(template="empty",batch="until_evening_days_again",timeoutTicks=5000)
    public static void aWokenReaderMustLieDownAgain(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"again")
            .thenExecute(()->use(f,c[0],-14,-169))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.day(f.base(P))==1&&onOwnChair(f,c[0]),"day 2, on their own chair"))
            .thenIdle(200)
            .thenExecute(()->h.assertTrue(UntilEvening.day(f.base(P))==1&&!UntilEvening.night(f.base(P)),"the board waits for them to lie down again"))
            .thenSucceed();
    }

    /** Review Focus 3: the day's clock runs only while somebody is in the copy. */
    @GameTest(template="empty",batch="until_evening_days_clock",timeoutTicks=5000)
    public static void theClockStopsWhileNobodyIsThere(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var t=new int[1];
        UntilEveningPeopleTests.inside(h,f,c,"clock")
            .thenIdle(20)
            .thenExecute(()->{t[0]=UntilEvening.dayTime(f.base(P));h.assertTrue(t[0]>0,"the clock runs from the bay doors: "+t[0]);f.players.remove(c[0]);NativeTestPlayers.remove(c[0]);})
            .thenIdle(100)
            .thenExecute(()->{int now=UntilEvening.dayTime(f.base(P));h.assertTrue(UntilEvening.running(f.base(P))&&now-t[0]<=2,"stopped while empty: "+t[0]+" to "+now);})
            .thenSucceed();
    }

    /** Day 19 is part 7's: nobody lies down on it. */
    @GameTest(template="empty",batch="until_evening_days_nineteen",timeoutTicks=4000)
    public static void dayNineteenHasNoNight(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"nineteen")
            .thenExecute(()->{UntilEvening.toDay(l,f.base(P),UntilEvening.LAST);h.assertFalse(UntilEvening.lieDown(c[0],f.base(P),chair(f,-14,-171)),"not offered");h.assertFalse(c[0].isSleeping(),"awake");})
            .thenSucceed();
    }

    /** Six minutes into the day the lights' hum drops and the room beds down: everyone seated in the waiting room dozes in their chair. */
    @GameTest(template="empty",batch="until_evening_days_evening",timeoutTicks=4000)
    public static void theHumDropsAndTheCampBedsDown(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"evening")
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.WALT),"the busmates are in"))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),UntilEvening.DAY_LENGTH))
            .thenWaitUntil(()->{
                var b=f.base(P);h.assertTrue(UntilEvening.evening(b),"the evening");
                var room=LowrySite.WAITING_ROOM.move(net.minecraft.world.phys.Vec3.atLowerCornerOf(b));
                for(int who=0;who<LowryPeople.CAST;who++){
                    var a=LowryPeople.find(l,b,who);if(a==null||!room.contains(a.position()))continue;
                    h.assertTrue(a.gesture()==LowryPeople.DOZE,"dozing in their chair: "+who);
                }
            })
            .thenSucceed();
    }

    /** A reader who never lies down: two minutes after the hum drops the day ends anyway, and they wake on their own chair. */
    @GameTest(template="empty",batch="until_evening_days_on_its_own",timeoutTicks=4000)
    public static void theDayEndsOnItsOwn(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"ownend")
            .thenExecute(()->UntilEvening.skip(l,f.base(P),UntilEvening.DAY_LENGTH+UntilEvening.EVENING))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.day(f.base(P))==1,"day 2"))
            .thenWaitUntil(()->h.assertTrue(onOwnChair(f,c[0])&&!UntilEvening.evening(f.base(P)),"awake on their own chair, and not evening"))
            .thenSucceed();
    }

    /** How many lines a reader's journal keeps under {@code where} said by {@code who} (any line if {@code text} is null) or with this text. */
    static int kept(ServerPlayer p,String where,String who,String text){
        var all=TalkHistory.conversations(p.server,p.getUUID());int n=0;
        for(int i=0;i<all.size();i++){var t=all.getCompound(i);if(!t.getString("Where").equals(where))continue;var lines=t.getList("Lines",net.minecraft.nbt.Tag.TAG_COMPOUND);
            for(int k=0;k<lines.size();k++){var line=lines.getCompound(k);if(line.getString("S").equals(who)&&(text==null||line.getString("T").equals(text)))n++;}}
        return n;
    }

    /** Review Focus 5: once a day the loudspeaker gives the storm's length, once for every reader in the building, kept in each journal. */
    @GameTest(template="empty",batch="until_evening_days_speaker",timeoutTicks=4000)
    public static void theLoudspeakerSpeaksOncePerDay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var l=f.level(P);var where="Lowry Transfer, day 1";
        UntilEveningPeopleTests.insideAll(h,f,c,"speaker")
            .thenExecute(()->UntilEvening.skip(l,f.base(P),UntilEvening.SPEAK_AT[0]))
            .thenWaitUntil(()->{for(var p:c)h.assertTrue(kept(p,where,LowryTexts.SPEAKER_WHO,LowryTexts.speaker(0))==1,"heard once: "+p.getGameProfile().getName());})
            .thenIdle(400)
            .thenExecute(()->{for(var p:c)h.assertTrue(kept(p,where,LowryTexts.SPEAKER_WHO,null)==1,"and only once that day");})
            .thenSucceed();
    }

    /** Review Focus 5: a reader out in the cut does not hear it. */
    @GameTest(template="empty",batch="until_evening_days_speaker_cut",timeoutTicks=4000)
    public static void notInTheCut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var l=f.level(P);var where="Lowry Transfer, day 1";
        UntilEveningPeopleTests.insideAll(h,f,c,"cut")
            .thenExecute(()->{var b=f.base(P);c[1].teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-186.5,java.util.Set.of(),180,0);UntilEvening.skip(l,b,UntilEvening.SPEAK_AT[0]);})
            .thenWaitUntil(()->h.assertTrue(kept(c[0],where,LowryTexts.SPEAKER_WHO,LowryTexts.speaker(0))==1,"heard inside"))
            .thenExecute(()->h.assertTrue(kept(c[1],where,LowryTexts.SPEAKER_WHO,null)==0&&kept(c[1],"Lowry Transfer, day 1",LowryTexts.SPEAKER_WHO,null)==0,"not out in the cut"))
            .thenSucceed();
    }

    /** It says nothing on day 14. */
    @GameTest(template="empty",batch="until_evening_days_speaker_silent",timeoutTicks=4000)
    public static void silentOnFourteen(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"silent")
            .thenExecute(()->{UntilEvening.toDay(l,f.base(P),5);UntilEvening.skip(l,f.base(P),UntilEvening.SPEAK_AT[4]+100);})
            .thenIdle(60)
            .thenExecute(()->h.assertTrue(kept(c[0],"Lowry Transfer, day 14",LowryTexts.SPEAKER_WHO,null)==0,"nothing on day 14"))
            .thenSucceed();
    }

    /** Review Focus 4: the reader's own camp grows thinner by stages between days, three looks each; nobody else's look changes. */
    @GameTest(template="empty",batch="until_evening_days_thinner",timeoutTicks=4000)
    public static void theirCampGrowsThinner(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"thinner")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),3))
            .thenWaitUntil(()->{for(int who=LowryPeople.WALT;who<=LowryPeople.DANIEL;who++){var a=LowryPeople.find(l,f.base(P),who);
                h.assertTrue(a!=null&&(a.marks()&3)==1,"thinner on day 7: "+who);var d=LowryPeople.dressed(a.phase(),a.marks());h.assertTrue(d!=null&&d.endsWith("_thinner"),"drawn thinner: "+d);}})
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),5))
            .thenWaitUntil(()->{for(int who=LowryPeople.WALT;who<=LowryPeople.DANIEL;who++){var a=LowryPeople.find(l,f.base(P),who);
                h.assertTrue(a!=null&&(a.marks()&3)==2,"thin on day 14: "+who);var d=LowryPeople.dressed(a.phase(),a.marks());h.assertTrue(d!=null&&d.endsWith("_thin"),"drawn thin: "+d);}})
            .thenExecute(()->{
                var rudd=LowryPeople.find(l,f.base(P),LowryPeople.RUDD);h.assertTrue(rudd!=null&&rudd.marks()==0&&LowryPeople.dressed(rudd.phase(),0)==null,"Rudd's look is his own");
                for(int who=LowryPeople.WALT;who<=LowryPeople.DANIEL;who++)for(int stage=1;stage<=2;stage++){
                    var d=LowryPeople.dressed(LowryPeople.FIRST+who,stage);
                    h.assertTrue(UntilEveningDaysTests.class.getResource("/assets/the_oldest_house/textures/entity/literary_"+d+".png")!=null,"a sheet for "+d);
                }
            })
            .thenSucceed();
    }

    /** Builder's calls, "Logging out in company": a reader who comes back after the camp has slept wakes on their own chair on the day
     * the camp has reached. */
    @GameTest(template="empty",batch="until_evening_days_comes_back",timeoutTicks=6000)
    public static void aReaderWhoComesBackWakesOnTheirOwnChair(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var name=new String[1];var id=new java.util.UUID[1];
        UntilEveningPeopleTests.insideAll(h,f,c,"back")
            .thenExecute(()->{name[0]=c[0].getGameProfile().getName();id[0]=c[0].getUUID();f.players.remove(c[0]);NativeTestPlayers.remove(c[0]);use(f,c[1],-14,-169);})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.day(f.base(P))==1,"the camp sleeps on without them"))
            .thenExecute(()->{var again=NativeTestPlayers.survival(h,name[0],id[0]);f.players.add(again);f.arrive(again,P);c[0]=again;})
            .thenWaitUntil(()->h.assertTrue(onOwnChair(f,c[0])&&UntilEvening.day(f.base(P))==1,"on their own chair, on day 2"))
            .thenSucceed();
    }
}
