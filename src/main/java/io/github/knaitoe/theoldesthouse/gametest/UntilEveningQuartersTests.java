package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.775, Until Evening, part 5 (docs/UNTIL_EVENING_0_4_775.md): the reader's quarters. A roll of them under the ticket window's shutter
 * on day 1 for whoever looks; a thing from a machine for two of them while the machines still take them, out of that camp's own stock;
 * and a call home a day, at a rising price, to a voice the reader never places.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningQuartersTests {
    private UntilEveningQuartersTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_quarters_drawer") public static void drawer(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_quarters_machine") public static void machine(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_quarters_short") public static void shortOfQuarters(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_quarters_not_in_box") public static void notInBox(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_quarters_broken") public static void broken(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_quarters_call") public static void call(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_quarters_once") public static void once(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_quarters_hour") public static void hour(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_quarters_dollar") public static void dollar(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_quarters_dead") public static void dead(ServerLevel l){UntilEveningTests.close();}

    /** How many lent quarters a reader carries. */
    static int quarters(ServerPlayer p){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(LowryRegistry.QUARTER.get())&&LowryThings.lent(s))n+=s.getCount();}return n;}
    /** The reader's quarters set to {@code n}, lent in their run. */
    static void quarters(LiteraryTests.Fixture f,ServerPlayer p,int n){
        var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(LowryRegistry.QUARTER.get()))inv.setItem(i,net.minecraft.world.item.ItemStack.EMPTY);
        var own=f.own(p,P);if(n>0)LowryThings.lend(p,LowryThings.quarters(n),own.getLong("LowryRun"),own);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
    }
    /** A hand on a cell of the copy, as a click would. */
    static boolean use(LiteraryTests.Fixture f,ServerPlayer p,BlockPos local){var at=f.base(P).offset(local);return UntilEvening.use(p,at,f.level(P).getBlockState(at));}
    /** What the reader has been told, flushed first. */
    static java.util.List<String> told(ServerPlayer p){p.connection.resumeFlushing();return NativeTestPlayers.messages(p);}
    static int sodas(ServerPlayer p){return UntilEveningBoxTests.held(p,LowryThings.Food.SODA);}

    /** On day 1 the first reader to look under the ticket window's shutter finds a roll of forty quarters; the next finds the staff door's
     * key (0.4.776), and after it the drawer empty; from day 2 it is locked. */
    @GameTest(template="empty",batch="until_evening_quarters_drawer",timeoutTicks=4000)
    public static void aRollOfQuartersOnDayOne(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"drawer")
            .thenExecute(()->{
                var a=c[0];var b=c[1];int was=quarters(a);told(a);told(b);
                h.assertTrue(use(f,a,LowrySite.SHUTTER),"a hand on the shutter");
                h.assertTrue(quarters(a)==was+LowryQuarters.ROLL,"a roll of forty: "+was+" to "+quarters(a));
                h.assertTrue(told(a).contains(LowryTexts.DRAWER),"told what is there");
                int theirs=quarters(b);h.assertTrue(use(f,b,LowrySite.SHUTTER),"the second hand");
                // 0.4.776: the first hand the drawer has nothing for finds the staff door's key on its hook (UntilEveningStaffTests).
                h.assertTrue(quarters(b)==theirs&&told(b).contains(LowryTexts.KEY),"the key, not quarters");
                h.assertTrue(use(f,b,LowrySite.SHUTTER)&&quarters(b)==theirs&&told(b).contains(LowryTexts.DRAWER_EMPTY),"the drawer is empty");
                UntilEvening.toDay(f.level(P),f.base(P),1);
                h.assertTrue(use(f,b,LowrySite.SHUTTER)&&quarters(b)==theirs&&told(b).contains(LowryTexts.DRAWER_SHUT),"locked from day 2");})
            .thenSucceed();
    }

    /** A soda from the camp's machine costs two quarters, and comes out of that machine. */
    @GameTest(template="empty",batch="until_evening_quarters_machine",timeoutTicks=4000)
    public static void theMachineSellsForTwoQuarters(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"machine")
            .thenExecute(()->{
                var p=c[0];quarters(f,p,8);
                h.assertTrue(use(f,p,LowrySite.MACHINES.get(2)),"a hand on the camp's machine");
                h.assertTrue(Talk.replies(p).contains("Soda"),"soda offered: "+Talk.replies(p));
                h.assertTrue(Talk.choose(p,"Soda"),"soda chosen");
                h.assertTrue(quarters(p)==6,"two quarters spent: "+quarters(p));
                h.assertTrue(sodas(p)==1,"a soda: "+sodas(p));
                h.assertTrue(LowryQuarters.stock(f.base(P),2,LowryThings.Food.SODA)==9,"out of that machine: "+LowryQuarters.stock(f.base(P),2,LowryThings.Food.SODA));})
            .thenSucceed();
    }

    /** With one quarter the machine gives nothing and keeps nothing. */
    @GameTest(template="empty",batch="until_evening_quarters_short",timeoutTicks=4000)
    public static void noQuartersNoSoda(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"short")
            .thenExecute(()->{
                var p=c[0];quarters(f,p,1);
                h.assertTrue(use(f,p,LowrySite.MACHINES.get(2))&&Talk.choose(p,"Soda"),"soda chosen");
                h.assertTrue(quarters(p)==1&&sodas(p)==0,"nothing spent, nothing given: "+quarters(p)+", "+sodas(p));
                h.assertTrue(LowryQuarters.stock(f.base(P),2,LowryThings.Food.SODA)==10,"the machine as it was");
                h.assertTrue(Talk.lines(p).stream().anyMatch(s->s.contains(LowryTexts.MACHINE_SHORT)),"told: "+Talk.lines(p));})
            .thenSucceed();
    }

    /** What is bought from the camp's machine on day 1 is not in its box on day 4: the box, the laps and the reader's hands, less the
     * two sodas bought, hold thirty-eight. */
    @GameTest(template="empty",batch="until_evening_quarters_not_in_box",timeoutTicks=4000)
    public static void whatWasBoughtIsNotInTheBox(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"notinbox")
            .thenExecute(()->{
                var p=c[0];quarters(f,p,4);
                for(int i=0;i<2;i++){h.assertTrue(use(f,p,LowrySite.MACHINES.get(2))&&Talk.choose(p,"Soda"),"soda "+i);}
                h.assertTrue(sodas(p)==2,"two sodas");
                UntilEveningBoxTests.toDayFour(f);
                var box=LowryBox.box(f.base(P));h.assertTrue(box!=null,"the box");
                int n=LowryBox.count(box)+UntilEveningBoxTests.held(p)-2;for(int w:UntilEveningBoxTests.ASHBY)n+=UntilEveningBoxTests.things(f,w);
                h.assertTrue(n==38,"thirty-eight: "+n);})
            .thenSucceed();
    }

    /** From day 4 the machines are broken open and sell nothing. */
    @GameTest(template="empty",batch="until_evening_quarters_broken",timeoutTicks=4000)
    public static void brokenMachinesSellNothing(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"broken")
            .thenExecute(()->UntilEveningBoxTests.toDayFour(f))
            .thenExecute(()->{
                var p=c[0];quarters(f,p,8);told(p);Talk.end(p);
                h.assertTrue(use(f,p,LowrySite.MACHINES.get(2)),"a hand on it");
                h.assertTrue(Talk.replies(p).isEmpty()&&quarters(p)==8,"nothing offered, nothing spent");
                h.assertTrue(told(p).contains(LowryTexts.MACHINE_EMPTY),"told");})
            .thenSucceed();
    }

    static boolean heard(ServerPlayer p,String line){return Talk.lines(p).stream().anyMatch(s->s.contains(line));}

    /** A call home on day 1 costs a quarter. The voice answers, the reader says where they are, and the voice says its piece. */
    @GameTest(template="empty",batch="until_evening_quarters_call",timeoutTicks=4000)
    public static void aCallCostsAQuarterOnDayOne(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"call")
            .thenExecute(()->{
                var p=c[0];quarters(f,p,8);
                h.assertTrue(use(f,p,LowrySite.PHONES.get(0)),"a hand on the working phone");
                h.assertTrue(quarters(p)==7,"a quarter: "+quarters(p));
                h.assertTrue(heard(p,LowryTexts.VOICE[0][0])&&heard(p,LowryTexts.VOICE[0][1]),"the voice: "+Talk.lines(p));
                h.assertTrue(Talk.replies(p).equals(java.util.List.of(LowryTexts.REPLY[0])),"the reply: "+Talk.replies(p));
                h.assertTrue(Talk.choose(p,LowryTexts.REPLY[0]),"chosen");
                h.assertTrue(heard(p,LowryTexts.ANSWER[0])&&Talk.replies(p).isEmpty(),"the voice's answer, and the end: "+Talk.lines(p));
                h.assertTrue(f.own(p,P).getInt("Calls")==1,"counted");})
            .thenSucceed();
    }

    /** A second call the same day spends nothing. */
    @GameTest(template="empty",batch="until_evening_quarters_once",timeoutTicks=4000)
    public static void oneCallADay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"once")
            .thenExecute(()->{
                var p=c[0];quarters(f,p,8);
                h.assertTrue(use(f,p,LowrySite.PHONES.get(0))&&Talk.choose(p,LowryTexts.REPLY[0]),"the first call");
                told(p);Talk.end(p);
                h.assertTrue(use(f,p,LowrySite.PHONES.get(0)),"a second hand");
                h.assertTrue(quarters(p)==7&&told(p).contains(LowryTexts.CALLED),"nothing spent, and told");
                h.assertTrue(f.own(p,P).getInt("Calls")==1,"one call");})
            .thenSucceed();
    }

    /** The second call, on day 2, costs two quarters, and the voice says it was an hour ago. */
    @GameTest(template="empty",batch="until_evening_quarters_hour",timeoutTicks=4000)
    public static void anHourAgo(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"hour")
            .thenExecute(()->{
                var p=c[0];quarters(f,p,8);
                h.assertTrue(use(f,p,LowrySite.PHONES.get(0))&&Talk.choose(p,LowryTexts.REPLY[0]),"the first call");
                UntilEvening.toDay(f.level(P),f.base(P),1);Talk.close(p);
                h.assertTrue(use(f,p,LowrySite.PHONES.get(0)),"the second");
                h.assertTrue(quarters(p)==5,"two quarters: "+quarters(p));
                h.assertTrue(heard(p,"Hello? ...It's you again. You called an hour ago."),"an hour ago: "+Talk.lines(p));})
            .thenSucceed();
    }

    /** On day 7 a call costs four quarters; with three nothing is spent. */
    @GameTest(template="empty",batch="until_evening_quarters_dollar",timeoutTicks=4000)
    public static void aDollarByDaySeven(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"dollar")
            .thenExecute(()->{
                UntilEvening.toDay(f.level(P),f.base(P),3);
                var p=c[0];quarters(f,p,3);told(p);
                h.assertTrue(LowryQuarters.CALL[3]==4,"a dollar on day 7");
                h.assertTrue(use(f,p,LowrySite.PHONES.get(0)),"a hand on the phone");
                h.assertTrue(quarters(p)==3&&Talk.replies(p).isEmpty(),"nothing spent");
                var t=told(p);h.assertTrue(t.contains("It takes 4 quarters now."),"told: "+t);
                h.assertTrue(f.own(p,P).getInt("Calls")==0,"no call");})
            .thenSucceed();
    }

    /** The second phone is dead. */
    @GameTest(template="empty",batch="until_evening_quarters_dead",timeoutTicks=4000)
    public static void theDeadPhone(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"dead")
            .thenExecute(()->{
                var p=c[0];quarters(f,p,8);told(p);
                h.assertTrue(use(f,p,LowrySite.PHONES.get(1)),"a hand on the dead phone");
                h.assertTrue(quarters(p)==8&&told(p).contains(LowryTexts.DEAD_PHONE),"nothing spent, and told");})
            .thenSucceed();
    }
}
