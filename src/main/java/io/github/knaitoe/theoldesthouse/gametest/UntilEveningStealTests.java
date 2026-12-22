package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.793, Until Evening, the camp, part 4 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-4.md): the camp steals and
 * punishes. Who steals, from where, seen or not; a seen thief beaten, to the death at stage 3 if they were weak; a reader caught by one
 * of the six, by the camp's stage.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningStealTests {
    private UntilEveningStealTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_steal_who") public static void whoAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_steal_stage") public static void stageAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_steal_unseen") public static void unseenAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_steal_seen") public static void seenAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_steal_killed") public static void killedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_steal_boy") public static void boyAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_steal_lap") public static void lapAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_steal_nothing") public static void nothingAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_steal_shoved") public static void shovedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_steal_beaten") public static void beatenAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_steal_marked") public static void markedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_steal_once") public static void onceAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_steal_box_cost") public static void boxCost(ServerLevel l){UntilEveningTests.close();}

    /** Day 10, the box set out, the six in their seats, fed and warm, the camp held at {@code stage}, and the reader facing the bay door. */
    static GameTestSequence day10(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix,int stage){
        var l=f.level(P);
        return UntilEveningPeopleTests.inside(h,f,c,prefix)
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),4))
            .thenWaitUntil(()->h.assertTrue(box(f)>=0,"the box set out"))
            .thenWaitUntil(()->{for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)h.assertTrue(UntilEveningPeopleTests.placed(f,w),"in their seats: "+w);})
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.allStrong(b);LowryHours.stage(b,stage);UntilEveningSceneTests.facingTheBayDoor(f,c[0]);});
    }
    static int box(LiteraryTests.Fixture f){var box=LowryBox.box(f.base(P),LowryPeople.Camp.ASHBY);return box==null?-1:LowryBox.count(box);}
    /** Past the theft's time, the morning's ration counted as set (so the box loses only what is stolen), the stage held where it was set. */
    static void toTheft(LiteraryTests.Fixture f){var b=f.base(P);int stage=LowryHours.stageNow(b);LowryRation.done(b);UntilEvening.skip(f.level(P),b,LowryTheft.THEFT_AT);LowryHours.stage(b,stage);}

    /** Mrs. Tran steals while the boy is hungry; else Ro, hungry; else nobody. */
    @GameTest(template="empty",batch="until_evening_steal_who",timeoutTicks=4000)
    public static void whoSteals(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day10(h,f,c,"stealwho",2)
            .thenExecute(()->{var b=f.base(P);
                UntilEveningCarryTests.strong(b,LowryPeople.DANIEL,9);UntilEveningCarryTests.strong(b,LowryPeople.RO,9);
                h.assertTrue(LowryTheft.thief(b)==LowryPeople.TRAN,"the boy hungry: his mother: "+LowryTheft.thief(b));
                UntilEveningCarryTests.strong(b,LowryPeople.DANIEL,18);
                h.assertTrue(LowryTheft.thief(b)==LowryPeople.RO,"the boy fed, Ro hungry: Ro: "+LowryTheft.thief(b));
                UntilEveningCarryTests.strong(b,LowryPeople.RO,18);
                h.assertTrue(LowryTheft.thief(b)==-1,"both fed: nobody: "+LowryTheft.thief(b));})
            .thenSucceed();
    }

    /** Below stage 2, nothing is stolen. */
    @GameTest(template="empty",batch="until_evening_steal_stage",timeoutTicks=4000)
    public static void noTheftBelowStageTwo(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var n=new int[1];
        day10(h,f,c,"stealstage",1)
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.strong(b,LowryPeople.RO,9);LowryTheft.next(b,LowryPeople.RO,false);n[0]=box(f);toTheft(f);})
            .thenIdle(40)
            .thenExecute(()->h.assertTrue(box(f)==n[0],"the box keeps its count: "+box(f)+" of "+n[0]))
            .thenSucceed();
    }

    /** Ro unseen: one thing less in the box, and he has eaten it; nobody beats him. */
    @GameTest(template="empty",batch="until_evening_steal_unseen",timeoutTicks=4000)
    public static void roStealsUnseen(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var n=new int[2];
        day10(h,f,c,"stealunseen",2)
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.strong(b,LowryPeople.RO,9);LowryTheft.next(b,LowryPeople.RO,false);n[0]=box(f);n[1]=LowryBox.need(b,LowryPeople.RO);toTheft(f);})
            .thenWaitUntil(()->h.assertTrue(box(f)==n[0]-1,"the box one less: "+box(f)))
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBox.need(b,LowryPeople.RO)>n[1],"Ro has eaten it: "+LowryBox.need(b,LowryPeople.RO));
                h.assertTrue(LowryBeat.beatings(b)==0&&!LowryBeat.downed(b,LowryPeople.RO),"nobody beats him");})
            .thenSucceed();
    }

    /** Ro seen: Benny and Mrs. Tran beat him, and Odile thinks the less of him. */
    @GameTest(template="empty",batch="until_evening_steal_seen",timeoutTicks=4000)
    public static void roSeenIsBeaten(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day10(h,f,c,"stealseen",2)
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.strong(b,LowryPeople.RO,9);LowryTheft.next(b,LowryPeople.RO,true);toTheft(f);})
            .thenWaitUntil(()->h.assertTrue(LowryBeat.downed(f.base(P),LowryPeople.RO),"beaten down"))
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(java.util.Arrays.equals(LowryTheft.lastBy(b),new int[]{LowryPeople.BENNY,LowryPeople.TRAN}),"by Benny and Mrs. Tran: "+java.util.Arrays.toString(LowryTheft.lastBy(b)));
                h.assertTrue(LowryBeat.among(b,LowryPeople.ODILE,LowryPeople.RO)<=-3,"Odile thinks less of him: "+LowryBeat.among(b,LowryPeople.ODILE,LowryPeople.RO));})
            .thenSucceed();
    }

    /** At stage 3 a thief already weak, seen, is beaten to death. */
    @GameTest(template="empty",batch="until_evening_steal_killed",timeoutTicks=4000)
    public static void aWeakThiefKilledAtStageThree(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day10(h,f,c,"stealkilled",3)
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.strong(b,LowryPeople.RO,4);LowryTheft.next(b,LowryPeople.RO,true);toTheft(f);})
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.RO),"dead"))
            .thenExecute(()->h.assertTrue(LowryDeaths.cause(f.base(P),LowryPeople.RO)==LowryDeaths.BEATEN,"beaten to death"))
            .thenSucceed();
    }

    /** Mrs. Tran, unseen, sets what she took in the boy's lap. */
    @GameTest(template="empty",batch="until_evening_steal_boy",timeoutTicks=4000)
    public static void tranFeedsTheBoy(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var n=new int[1];
        day10(h,f,c,"stealboy",2)
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.strong(b,LowryPeople.DANIEL,9);LowryTheft.next(b,LowryPeople.TRAN,false);
                n[0]=UntilEveningBoxTests.things(f,LowryPeople.DANIEL);toTheft(f);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningBoxTests.things(f,LowryPeople.DANIEL)==n[0]+1,"the boy's lap one more: "+UntilEveningBoxTests.things(f,LowryPeople.DANIEL)))
            .thenSucceed();
    }

    /** With the box empty, from the fullest lap: Walt's. */
    @GameTest(template="empty",batch="until_evening_steal_lap",timeoutTicks=4000)
    public static void fromALapWhenTheBoxIsEmpty(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day10(h,f,c,"steallap",2)
            .thenExecute(()->{var b=f.base(P);LowryTheft.empty(b);LowryTheft.lap(b,LowryPeople.WALT,2);
                UntilEveningCarryTests.strong(b,LowryPeople.RO,9);LowryTheft.next(b,LowryPeople.RO,false);toTheft(f);})
            .thenWaitUntil(()->h.assertTrue(UntilEveningBoxTests.things(f,LowryPeople.WALT)==1,"Walt's lap one less: "+UntilEveningBoxTests.things(f,LowryPeople.WALT)))
            .thenSucceed();
    }

    /** With the box and every lap empty, nothing happens. */
    @GameTest(template="empty",batch="until_evening_steal_nothing",timeoutTicks=4000)
    public static void nothingToTake(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var need=new int[1];
        day10(h,f,c,"stealnothing",2)
            .thenExecute(()->{var b=f.base(P);LowryTheft.empty(b);for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++)LowryTheft.lap(b,w,0);
                UntilEveningCarryTests.strong(b,LowryPeople.RO,9);need[0]=LowryBox.need(b,LowryPeople.RO);LowryTheft.next(b,LowryPeople.RO,true);toTheft(f);})
            .thenIdle(40)
            .thenExecute(()->{var b=f.base(P);h.assertTrue(LowryBeat.beatings(b)==0&&!LowryBeat.downed(b,LowryPeople.RO),"no beating");
                h.assertTrue(LowryBox.need(b,LowryPeople.RO)==need[0],"nothing eaten");h.assertTrue(LowryTheft.stoleOn(b)==4,"the day's theft spent");})
            .thenSucceed();
    }

    /** A reader taking from Walt's lap with Odile facing them. */
    static void takeSeen(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){
        var l=f.level(P);var b=f.base(P);LowryTheft.lap(b,LowryPeople.WALT,2);var walt=LowryPeople.find(l,b,LowryPeople.WALT);
        p.teleportTo(l,walt.getX()+1,walt.getY(),walt.getZ(),java.util.Set.of(),90,0);UntilEveningBoxTests.turn(f,p,LowryPeople.ODILE);
        h.assertTrue(LowryPeople.seenBy(l,b,p)==LowryPeople.ODILE,"Odile sees: "+LowryPeople.seenBy(l,b,p));
        p.setShiftKeyDown(true);LiteraryVignettes.talk(p,walt);p.setShiftKeyDown(false);
        h.assertTrue(UntilEveningBoxTests.things(f,LowryPeople.WALT)==0,"taken");
    }
    /** Stage 1: shoved and named, no more. */
    @GameTest(template="empty",batch="until_evening_steal_shoved",timeoutTicks=4000)
    public static void aReaderShovedAtStageOne(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day10(h,f,c,"stealshoved",1)
            .thenExecute(()->{takeSeen(h,f,c[0]);var b=f.base(P);
                h.assertTrue(f.own(c[0],P).getInt("Shoved")==1,"shoved");h.assertFalse(LowryBox.down(b,c[0].getUUID()),"not down");
                h.assertTrue(LowryRegard.of(b,c[0].getUUID(),LowryPeople.ODILE)<=-2,"Odile thinks less of them");})
            .thenSucceed();
    }
    /** Stage 2: beaten down until the dawn. */
    @GameTest(template="empty",batch="until_evening_steal_beaten",timeoutTicks=4000)
    public static void aReaderBeatenAtStageTwo(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day10(h,f,c,"stealbeaten",2)
            .thenExecute(()->{LowryHunger.gauge(c[0],10);takeSeen(h,f,c[0]);var b=f.base(P);
                h.assertTrue(LowryBox.down(b,c[0].getUUID()),"down");h.assertTrue(f.own(c[0],P).getInt("Punished")==1,"punished");
                h.assertTrue(LowryHunger.gauge(c[0])==10-LowryBeat.HURT,"hurt: "+LowryHunger.gauge(c[0]));
                h.assertFalse(f.own(c[0],P).contains("CaughtDay"),"not marked below stage 4");})
            .thenSucceed();
    }
    /** Stage 4: marked with the day. */
    @GameTest(template="empty",batch="until_evening_steal_marked",timeoutTicks=4000)
    public static void aReaderMarkedAtStageFour(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day10(h,f,c,"stealmarked",4)
            .thenExecute(()->{takeSeen(h,f,c[0]);h.assertTrue(f.own(c[0],P).getInt("Punished")==1,"punished");
                h.assertTrue(f.own(c[0],P).contains("CaughtDay")&&f.own(c[0],P).getInt("CaughtDay")==4,"marked with the day");})
            .thenSucceed();
    }
    /** Once a day: past the theft's time and on, one theft. */
    @GameTest(template="empty",batch="until_evening_steal_once",timeoutTicks=4000)
    public static void onceADay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var n=new int[1];
        day10(h,f,c,"stealonce",2)
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.strong(b,LowryPeople.RO,4);n[0]=box(f);LowryTheft.next(b,LowryPeople.RO,false);toTheft(f);})
            .thenWaitUntil(()->h.assertTrue(box(f)==n[0]-1,"one taken"))
            .thenExecute(()->UntilEveningCarryTests.strong(f.base(P),LowryPeople.RO,4))
            .thenIdle(60)
            .thenExecute(()->h.assertTrue(box(f)==n[0]-1,"and no more that day: "+box(f)))
            .thenSucceed();
    }
    /** 0.4.826: seen taking more than their share out of the camp's own box, and beaten for it: the beating costs them what it costs at a lap. */
    @GameTest(template="empty",batch="until_evening_steal_box_cost",timeoutTicks=4000)
    public static void theBeatingAtTheBoxCostsThem(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        day10(h,f,c,"stealboxcost",2)
            .thenExecute(()->{var p=c[0];var b=f.base(P);LowryRation.done(b);LowryHunger.gauge(p,12);
                UntilEveningBoxTests.atBox(f,p);UntilEveningBoxTests.turn(f,p,LowryPeople.RO);h.assertTrue(UntilEveningBoxTests.open(f,p),"the box opens");UntilEveningBoxTests.takeOut(p,2);p.closeContainer();
                h.assertTrue(f.own(p,P).getInt("TookMore")==2&&f.own(p,P).getInt("Punished")==1&&LowryBox.down(b,p.getUUID()),"caught and beaten: "+f.own(p,P));
                h.assertTrue(LowryHunger.gauge(p)==12-LowryBeat.HURT,"the beating costs them: "+LowryHunger.gauge(p));})
            .thenIdle(5)
            .thenExecute(()->h.assertTrue(LowryHunger.gauge(c[0])==12-LowryBeat.HURT,"and stays so: "+LowryHunger.gauge(c[0])))
            .thenSucceed();
    }
}
