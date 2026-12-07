package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.794, Until Evening, the camp, part 5 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-5.md): leave, asked and
 * answered. The camp asks the failing once, from stage 3; each answers by temperament; a reader may ask, and is answered by how the one
 * asked thinks of them.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningLeaveTests {
    private UntilEveningLeaveTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_leave_camp") public static void campAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_leave_below") public static void belowAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_leave_ro") public static void roAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_leave_tran") public static void tranAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_leave_tran_alone") public static void tranAloneAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_leave_walt") public static void waltAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_leave_reader") public static void readerAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_leave_disliked") public static void dislikedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_leave_once") public static void onceAfter(ServerLevel l){UntilEveningTests.close();}

    /** The reader beside one of the six, on an empty slot (food in hand would be given), asking: their hand, and "Ask for their leave". */
    static void ask(LiteraryTests.Fixture f,ServerPlayer p,int who){
        var l=f.level(P);var a=LowryPeople.find(l,f.base(P),who);var inv=p.getInventory();
        for(int i=0;i<9;i++)if(inv.getItem(i).isEmpty()){inv.selected=i;break;}
        p.teleportTo(l,a.getX()+1,a.getY(),a.getZ(),java.util.Set.of(),90,0);
        LiteraryVignettes.talk(p,a);
    }

    /** At stage 3 the camp asks Odile, failing, and she gives it. */
    @GameTest(template="empty",batch="until_evening_leave_camp",timeoutTicks=4000)
    public static void theCampAsksTheFailing(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"leavecamp",3)
            .thenExecute(()->UntilEveningCarryTests.strong(f.base(P),LowryPeople.ODILE,2))
            .thenWaitUntil(()->h.assertTrue(LowryLeave.asked(f.base(P),LowryPeople.ODILE),"Odile asked"))
            .thenExecute(()->h.assertTrue(LowryCarry.leave(f.base(P),LowryPeople.ODILE)==LowryCarry.GIVEN,"she gave it: "+LowryCarry.leave(f.base(P),LowryPeople.ODILE)))
            .thenSucceed();
    }

    /** Below stage 3 nobody is asked. */
    @GameTest(template="empty",batch="until_evening_leave_below",timeoutTicks=4000)
    public static void nobodyAskedBelowStageThree(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"leavebelow",2)
            .thenExecute(()->UntilEveningCarryTests.strong(f.base(P),LowryPeople.ODILE,2))
            .thenIdle(20)
            .thenExecute(()->{var b=f.base(P);h.assertFalse(LowryLeave.asked(b,LowryPeople.ODILE),"not asked");
                h.assertTrue(LowryCarry.leave(b,LowryPeople.ODILE)==LowryCarry.NONE,"never said");})
            .thenSucceed();
    }

    /** Ro refuses. */
    @GameTest(template="empty",batch="until_evening_leave_ro",timeoutTicks=4000)
    public static void roRefuses(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"leavero",3)
            .thenExecute(()->UntilEveningCarryTests.strong(f.base(P),LowryPeople.RO,2))
            .thenWaitUntil(()->h.assertTrue(LowryLeave.asked(f.base(P),LowryPeople.RO),"Ro asked"))
            .thenExecute(()->h.assertTrue(LowryCarry.leave(f.base(P),LowryPeople.RO)==LowryCarry.REFUSED,"he refused"))
            .thenSucceed();
    }

    /** Mrs. Tran gives it while the boy lives. */
    @GameTest(template="empty",batch="until_evening_leave_tran",timeoutTicks=4000)
    public static void tranForTheBoy(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"leavetran",3)
            .thenExecute(()->UntilEveningCarryTests.strong(f.base(P),LowryPeople.TRAN,2))
            .thenWaitUntil(()->h.assertTrue(LowryLeave.asked(f.base(P),LowryPeople.TRAN),"Mrs. Tran asked"))
            .thenExecute(()->h.assertTrue(LowryCarry.leave(f.base(P),LowryPeople.TRAN)==LowryCarry.GIVEN,"for the boy: given"))
            .thenSucceed();
    }

    /** With the boy gone, Mrs. Tran refuses. */
    @GameTest(template="empty",batch="until_evening_leave_tran_alone",timeoutTicks=4000)
    public static void tranWithoutTheBoy(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"leavetranalone",3)
            .thenExecute(()->{var b=f.base(P);LowryDeaths.fall(b,LowryPeople.DANIEL,LowryDeaths.HUNGER);UntilEveningCarryTests.strong(b,LowryPeople.TRAN,2);})
            .thenWaitUntil(()->h.assertTrue(LowryLeave.asked(f.base(P),LowryPeople.TRAN),"Mrs. Tran asked"))
            .thenExecute(()->h.assertTrue(LowryCarry.leave(f.base(P),LowryPeople.TRAN)==LowryCarry.REFUSED,"the boy gone: refused"))
            .thenSucceed();
    }

    /** Walt, before day 17, says not yet: asked, and nothing said. */
    @GameTest(template="empty",batch="until_evening_leave_walt",timeoutTicks=4000)
    public static void waltNotYet(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"leavewalt",3)
            .thenExecute(()->UntilEveningCarryTests.strong(f.base(P),LowryPeople.WALT,2))
            .thenWaitUntil(()->h.assertTrue(LowryLeave.asked(f.base(P),LowryPeople.WALT),"Walt asked"))
            .thenExecute(()->h.assertTrue(LowryCarry.leave(f.base(P),LowryPeople.WALT)==LowryCarry.NONE,"not yet"))
            .thenSucceed();
    }

    /** A reader asks Odile, failing, who thinks well of them: given, and kept. */
    @GameTest(template="empty",batch="until_evening_leave_reader",timeoutTicks=4000)
    public static void aReaderAsks(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"leavereader",3)
            .thenExecute(()->{var b=f.base(P);var p=c[0];
                LowryRegard.set(b,p.getUUID(),LowryPeople.ODILE,2);UntilEveningCarryTests.strong(b,LowryPeople.ODILE,2);
                ask(f,p,LowryPeople.ODILE);h.assertTrue(Talk.choose(p,"Ask for"),"the panel offers the asking: "+Talk.key(p));
                h.assertTrue(LowryCarry.leave(b,LowryPeople.ODILE)==LowryCarry.GIVEN,"given to the reader");
                h.assertTrue(LowryLeave.asked(b,LowryPeople.ODILE),"asked");
                var own=f.own(p,P);h.assertTrue(own.getInt("AskedLeave")==1,"own AskedLeave");
                h.assertTrue((own.getInt("LeaveGiven")>>>LowryPeople.ODILE&1)!=0,"own LeaveGiven");})
            .thenSucceed();
    }

    /** One who thinks badly of the reader will not answer them. */
    @GameTest(template="empty",batch="until_evening_leave_disliked",timeoutTicks=4000)
    public static void notToAReaderTheyDislike(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"leavedisliked",3)
            .thenExecute(()->{var b=f.base(P);var p=c[0];
                LowryRegard.set(b,p.getUUID(),LowryPeople.ODILE,-3);UntilEveningCarryTests.strong(b,LowryPeople.ODILE,2);
                ask(f,p,LowryPeople.ODILE);h.assertTrue(Talk.choose(p,"Ask for"),"the panel offers the asking");
                h.assertTrue(LowryCarry.leave(b,LowryPeople.ODILE)==LowryCarry.NONE,"no answer to them");
                h.assertTrue(f.own(p,P).getInt("AskedLeave")==1,"own AskedLeave");})
            .thenSucceed();
    }

    /** The camp asks once: Ro's refusal stands, and he is not asked again. */
    @GameTest(template="empty",batch="until_evening_leave_once",timeoutTicks=4000)
    public static void askedOnce(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"leaveonce",3)
            .thenExecute(()->UntilEveningCarryTests.strong(f.base(P),LowryPeople.RO,2))
            .thenWaitUntil(()->h.assertTrue(LowryLeave.asked(f.base(P),LowryPeople.RO),"Ro asked"))
            .thenExecute(()->LowryCarry.leave(f.base(P),LowryPeople.RO,LowryCarry.NONE))
            .thenIdle(20)
            .thenExecute(()->h.assertTrue(LowryCarry.leave(f.base(P),LowryPeople.RO)==LowryCarry.NONE,"not asked again"))
            .thenSucceed();
    }
}
