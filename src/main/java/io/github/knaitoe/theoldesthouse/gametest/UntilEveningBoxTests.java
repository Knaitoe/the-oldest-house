package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.774, Until Evening, part 4 (docs/UNTIL_EVENING_0_4_774.md): on day 4 the machines are broken open and the reader's camp keeps its
 * share in a box under its chairs; each morning Odile sets out a share for everyone; a reader can give, and take, and is seen or not.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningBoxTests {
    private UntilEveningBoxTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_box_none") public static void none(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_broken_open") public static void brokenOpen(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_two_readers") public static void twoReaders(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_only_terminal") public static void onlyTerminal(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_kept") public static void kept(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_shares") public static void shares(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_boy_first") public static void boyFirst(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_half") public static void half(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_midday") public static void midday(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_missed") public static void missed(ServerLevel l){UntilEveningTests.close();}

    static BlockPos box(LiteraryTests.Fixture f){return f.base(P).offset(LowrySite.BOX);}
    /** A reader puts a hand on the box's cell, as a click would. */
    static boolean open(LiteraryTests.Fixture f,ServerPlayer p){var at=box(f);return UntilEvening.use(p,at,f.level(P).getBlockState(at));}
    /** A thing of the terminal's, lent in the reader's run (or another). */
    static ItemStack lent(LiteraryTests.Fixture f,ServerPlayer p,LowryThings.Food kind,long off){
        var s=LowryThings.food(kind,1);long run=f.own(p,P).getLong("LowryRun")+off;
        net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,s,t->t.putLong(LowryThings.LENT,run));
        return s;
    }
    /** How many of a kind the box's slots in a reader's open menu show. */
    static int shown(ServerPlayer p,LowryThings.Food kind){int n=0;for(int i=0;i<27;i++){var s=p.containerMenu.getSlot(i).getItem();if(s.is(kind.item()))n+=s.getCount();}return n;}
    static int slotOf(ServerPlayer p,LowryThings.Food kind){for(int i=0;i<27;i++)if(p.containerMenu.getSlot(i).getItem().is(kind.item()))return i;return -1;}
    static int emptySlot(ServerPlayer p,int from,int to){for(int i=from;i<to;i++)if(p.containerMenu.getSlot(i).getItem().isEmpty())return i;return -1;}
    /** The stay moves on from day 1 to day 4 by two nights, as it would. */
    static void toDayFour(LiteraryTests.Fixture f){var l=f.level(P);UntilEvening.dawnNow(l,f.base(P));UntilEvening.dawnNow(l,f.base(P));}
    /** How many things a person's share holds (the test view's stacks, counted). */
    static int things(LiteraryTests.Fixture f,int who){int n=0;for(var s:LowryBox.share(f.base(P),who))n+=s.getCount();return n;}
    /** How many of a kind a share holds. */
    static int things(LiteraryTests.Fixture f,int who,LowryThings.Food kind){int n=0;for(var s:LowryBox.share(f.base(P),who))if(s.is(kind.item()))n+=s.getCount();return n;}
    /** The terminal's food of a kind a reader carries, lent. */
    static int held(ServerPlayer p,LowryThings.Food kind){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(kind.item())&&LowryThings.lent(s))n+=s.getCount();}return n;}
    static int held(ServerPlayer p){int n=0;for(var k:LowryThings.Food.values())n+=held(p,k);return n;}
    /** The shares shown in laps. */
    static int displays(LiteraryTests.Fixture f){return f.level(P).getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,IndianLakeRooms.bounds(f.base(P),P),d->d.getTags().contains(LowryBox.SHARE_TAG)).size();}
    static final int[] ASHBY={LowryPeople.WALT,LowryPeople.ODILE,LowryPeople.BENNY,LowryPeople.RO,LowryPeople.TRAN,LowryPeople.DANIEL};

    /** Before day 4 there is no box: nothing stands in its cell, and a hand there does nothing. */
    @GameTest(template="empty",batch="until_evening_box_none",timeoutTicks=4000)
    public static void noBoxBeforeDayFour(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"nobox")
            .thenExecute(()->{
                h.assertFalse(LowryBlock.is(l.getBlockState(box(f)),LowryBlock.Kind.BOX),"no box on day 1");
                h.assertTrue(LowryBox.box(f.base(P))==null,"nothing in it");
                h.assertFalse(open(f,c[0]),"a hand there does nothing");})
            .thenSucceed();
    }

    /** On day 4 the machines are broken open, and the camp's share is in the box under its chairs: twelve crackers, twelve packets of
     * peanuts, six candy bars and ten sodas, less what that morning's shares took and not one thing more or less. */
    @GameTest(template="empty",batch="until_evening_box_broken_open",timeoutTicks=4000)
    public static void theMachinesAreBrokenOpenOnDayFour(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"brokenopen")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                var b=f.base(P);h.assertTrue(UntilEvening.day(b)==2,"day 4");
                h.assertTrue(LowryBlock.is(l.getBlockState(box(f)),LowryBlock.Kind.BOX),"the box under the chairs");
                var box=LowryBox.box(b);h.assertTrue(box!=null,"the camp's share");
                int[] want={12,12,6,10};var kinds=LowryThings.Food.values();
                for(int i=0;i<4;i++){int n=LowryBox.count(box,kinds[i])+held(c[0],kinds[i]);for(int w:ASHBY)n+=things(f,w,kinds[i]);
                    h.assertTrue(n==want[i],kinds[i]+": "+n);}
                for(var m:LowrySite.MACHINES)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(m)))==1&&LowryBlock.stage(l.getBlockState(b.offset(m).above()))==1,"broken open: "+m);})
            .thenSucceed();
    }

    /** Two readers in the box at once see the same counts: one takes a cracker, and the other's open box shows one fewer. */
    @GameTest(template="empty",batch="until_evening_box_two_readers",timeoutTicks=4000)
    public static void twoReadersSeeTheSameBox(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"tworeaders")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                for(var p:c){p.teleportTo(f.level(P),box(f).getX()+1.5,box(f).getY(),box(f).getZ()+.5,java.util.Set.of(),90,30);h.assertTrue(open(f,p),"opened by "+p.getGameProfile().getName());}
                var a=c[0];int was=shown(c[1],LowryThings.Food.CRACKERS);int from=slotOf(a,LowryThings.Food.CRACKERS),to=emptySlot(a,27,63);
                a.containerMenu.clicked(from,0,ClickType.PICKUP,a);a.containerMenu.clicked(to,1,ClickType.PICKUP,a);a.containerMenu.clicked(from,0,ClickType.PICKUP,a);
                h.assertTrue(a.containerMenu.getSlot(to).getItem().is(LowryThings.Food.CRACKERS.item())&&a.containerMenu.getSlot(to).getItem().getCount()==1,"one cracker taken");
                h.assertTrue(was>0&&shown(c[1],LowryThings.Food.CRACKERS)==was-1,"the other sees one fewer: "+was+" to "+shown(c[1],LowryThings.Food.CRACKERS));})
            .thenSucceed();
    }

    /** Only the terminal's own food, lent in this run, goes into the box. */
    @GameTest(template="empty",batch="until_evening_box_only_terminal",timeoutTicks=4000)
    public static void onlyTheTerminalsFoodGoesIn(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"onlyterminal")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                var box=LowryBox.box(f.base(P));h.assertTrue(box!=null,"the box");
                h.assertFalse(box.canPlaceItem(0,new ItemStack(Items.BREAD)),"not bread");
                h.assertFalse(box.canPlaceItem(0,lent(f,c[0],LowryThings.Food.CRACKERS,-1)),"not another run's cracker");
                h.assertTrue(box.canPlaceItem(0,lent(f,c[0],LowryThings.Food.CRACKERS,0)),"this run's cracker");
                var p=c[0];p.teleportTo(f.level(P),box(f).getX()+1.5,box(f).getY(),box(f).getZ()+.5,java.util.Set.of(),90,30);h.assertTrue(open(f,p),"opened");
                int empty=emptySlot(p,0,27);p.containerMenu.setCarried(new ItemStack(Items.BREAD));p.containerMenu.clicked(empty,0,ClickType.PICKUP,p);
                h.assertTrue(p.containerMenu.getSlot(empty).getItem().isEmpty()&&p.containerMenu.getCarried().is(Items.BREAD),"bread will not go in by hand");
                p.containerMenu.setCarried(ItemStack.EMPTY);})
            .thenSucceed();
    }

    /** The box is kept with the stay: let go from memory and brought back, it holds what it held. */
    @GameTest(template="empty",batch="until_evening_box_kept",timeoutTicks=4000)
    public static void theBoxIsKept(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"kept")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                var b=f.base(P);Container box=LowryBox.box(b);h.assertTrue(box!=null,"the box");
                int candy=LowryBox.count(box,LowryThings.Food.CANDY),crackers=LowryBox.count(box,LowryThings.Food.CRACKERS);
                for(int i=0;i<box.getContainerSize();i++)if(box.getItem(i).is(LowryThings.Food.CANDY.item())&&box.getItem(i).getCount()>=2){box.removeItem(i,2);break;}
                UntilEvening.forget(l,b);h.assertFalse(UntilEvening.running(b),"let go from memory");
                var own=f.own(c[0],P);UntilEvening.arrive(c[0],b,own);LiteraryVignettes.save(f.data(),c[0].getUUID(),P,own);
                var again=LowryBox.box(b);h.assertTrue(again!=null&&LowryBox.count(again,LowryThings.Food.CANDY)==candy-2,"two candy bars fewer: "+candy+" to "+(again==null?"none":LowryBox.count(again,LowryThings.Food.CANDY)));
                h.assertTrue(LowryBox.count(again,LowryThings.Food.CRACKERS)==crackers,"the rest as it was");})
            .thenSucceed();
    }

    /** The morning of day 4: Odile sets out two things for each of the camp, the boy first; her own share goes in Walt's lap, so Walt has
     * four and she has none. The reader's is put in their hands, with a word. Fourteen things are gone from the box, and five laps hold a
     * share. */
    @GameTest(template="empty",batch="until_evening_box_shares",timeoutTicks=4000)
    public static void odileSetsOutTheShares(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"shares")
            .thenExecute(()->{NativeTestPlayers.messages(c[0]);toDayFour(f);})
            .thenExecute(()->{
                for(int w:new int[]{LowryPeople.DANIEL,LowryPeople.TRAN,LowryPeople.BENNY,LowryPeople.RO})h.assertTrue(things(f,w)==2,"two for "+w+": "+things(f,w));
                h.assertTrue(things(f,LowryPeople.WALT)==4,"four for Walt: "+things(f,LowryPeople.WALT));
                h.assertTrue(things(f,LowryPeople.ODILE)==0,"none for Odile: "+things(f,LowryPeople.ODILE));
                h.assertTrue(held(c[0])==2,"two in the reader's hands: "+held(c[0]));
                c[0].connection.resumeFlushing();var told=NativeTestPlayers.messages(c[0]);h.assertTrue(told.contains(LowryTexts.SHARE),"told where it is: "+told);
                var box=LowryBox.box(f.base(P));h.assertTrue(box!=null&&LowryBox.count(box)==26,"twenty-six left: "+(box==null?"none":LowryBox.count(box)));
                h.assertTrue(displays(f)==5,"five laps: "+displays(f));})
            .thenSucceed();
    }

    /** When the box runs short the boy is fed first: with three things left, Daniel has two and his mother one, and nobody else any. */
    @GameTest(template="empty",batch="until_evening_box_boy_first",timeoutTicks=4000)
    public static void theBoyFirst(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"boyfirst")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                var box=LowryBox.box(f.base(P));h.assertTrue(box!=null,"the box");
                while(LowryBox.count(box)>3)LowryBox.take(box);
                UntilEvening.dawnNow(l,f.base(P));
                h.assertTrue(UntilEvening.day(f.base(P))==3,"day 7");
                h.assertTrue(things(f,LowryPeople.DANIEL)==2&&things(f,LowryPeople.TRAN)==1,"Daniel two, Mrs. Tran one: "+things(f,LowryPeople.DANIEL)+", "+things(f,LowryPeople.TRAN));
                for(int w:new int[]{LowryPeople.WALT,LowryPeople.ODILE,LowryPeople.BENNY,LowryPeople.RO})h.assertTrue(things(f,w)==0,"none for "+w);
                h.assertTrue(held(c[0])==2,"the reader has only day 4's: "+held(c[0]));
                h.assertTrue(LowryBox.count(box)==0,"the box empty");})
            .thenSucceed();
    }

    /** From day 10 the shares are halved: one thing each, and Walt two. */
    @GameTest(template="empty",batch="until_evening_box_half",timeoutTicks=4000)
    public static void halfFromDayTen(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"half")
            .thenExecute(()->{UntilEvening.toDay(l,f.base(P),3);UntilEvening.dawnNow(l,f.base(P));})
            .thenExecute(()->{
                h.assertTrue(UntilEvening.day(f.base(P))==4,"day 10");
                for(int w:new int[]{LowryPeople.DANIEL,LowryPeople.TRAN,LowryPeople.BENNY,LowryPeople.RO})h.assertTrue(things(f,w)==1,"one for "+w+": "+things(f,w));
                h.assertTrue(things(f,LowryPeople.WALT)==2,"two for Walt: "+things(f,LowryPeople.WALT));
                h.assertTrue(held(c[0])==1,"one for the reader: "+held(c[0]));
                var box=LowryBox.box(f.base(P));h.assertTrue(box!=null&&LowryBox.count(box)==33,"thirty-three left: "+(box==null?"none":LowryBox.count(box)));})
            .thenSucceed();
    }

    /** At midday everyone eats their share: Daniel's own gauge, down two days from sixteen, rises by what his share held, and the laps are
     * empty. */
    @GameTest(template="empty",batch="until_evening_box_midday",timeoutTicks=4000)
    public static void theyEatAtMidday(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);var n=new int[1];
        UntilEveningPeopleTests.inside(h,f,c,"midday")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                for(var s:LowryBox.share(f.base(P),LowryPeople.DANIEL)){var food=s.get(net.minecraft.core.component.DataComponents.FOOD);n[0]+=(food==null?0:food.nutrition())*s.getCount();}
                h.assertTrue(n[0]>0,"Daniel has something to eat");
                h.assertTrue(LowryBox.need(f.base(P),LowryPeople.DANIEL)==16-2*LowryHunger.FALL,"two days down: "+LowryBox.need(f.base(P),LowryPeople.DANIEL));
                UntilEvening.skip(l,f.base(P),LowryBox.EAT_AT);})
            .thenWaitUntil(()->{for(int w:ASHBY)h.assertTrue(things(f,w)==0,"eaten: "+w);})
            .thenExecute(()->{
                int want=Math.min(LowryHunger.MAX,16-2*LowryHunger.FALL+n[0]);
                h.assertTrue(LowryBox.need(f.base(P),LowryPeople.DANIEL)==want,"Daniel fed: "+LowryBox.need(f.base(P),LowryPeople.DANIEL)+", not "+want);
                h.assertTrue(displays(f)==0,"no laps hold anything: "+displays(f));})
            .thenSucceed();
    }

    /** A reader logged out across the morning of day 4 comes back to no share of it, and their gauge down by both days they missed. */
    @GameTest(template="empty",batch="until_evening_box_missed",timeoutTicks=6000)
    public static void aReaderWhoMissedTheMorning(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var name=new String[1];var id=new java.util.UUID[1];
        UntilEveningPeopleTests.insideAll(h,f,c,"missed")
            .thenExecute(()->{LowryHunger.gauge(c[0],12);name[0]=c[0].getGameProfile().getName();id[0]=c[0].getUUID();f.players.remove(c[0]);NativeTestPlayers.remove(c[0]);})
            .thenIdle(5)
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{h.assertTrue(held(c[1])==2,"the one who stayed has their share");
                var again=NativeTestPlayers.survival(h,name[0],id[0]);f.players.add(again);f.arrive(again,P);c[0]=again;})
            .thenIdle(5)
            .thenExecute(()->{
                h.assertTrue(LowryHunger.gauge(c[0])==12-2*LowryHunger.FALL,"charged for both days: "+LowryHunger.gauge(c[0]));
                h.assertTrue(held(c[0])==0,"no share for a morning they missed: "+held(c[0]));
                var box=LowryBox.box(f.base(P));h.assertTrue(box!=null&&LowryBox.count(box)==26,"nothing more taken for them: "+(box==null?"none":LowryBox.count(box)));})
            .thenSucceed();
    }
}
