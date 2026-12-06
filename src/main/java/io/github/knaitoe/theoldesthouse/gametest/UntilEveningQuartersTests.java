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

    /** On day 1 the first reader to look under the ticket window's shutter finds a roll of forty quarters; the next finds the drawer
     * empty, and from day 2 it is locked. */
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
                h.assertTrue(quarters(b)==theirs&&told(b).contains(LowryTexts.DRAWER_EMPTY),"the drawer is empty");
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
}
