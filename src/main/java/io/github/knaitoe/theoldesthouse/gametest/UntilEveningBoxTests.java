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
    /** The stay moves on to day 4 by a night, as it would. */
    static void toDayFour(LiteraryTests.Fixture f){var l=f.level(P);UntilEvening.toDay(l,f.base(P),1);UntilEvening.dawnNow(l,f.base(P));}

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
     * peanuts, six candy bars and ten sodas. */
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
                for(int i=0;i<4;i++)h.assertTrue(LowryBox.count(box,kinds[i])==want[i],kinds[i]+": "+LowryBox.count(box,kinds[i]));
                for(var m:LowrySite.MACHINES)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(m)))==1&&LowryBlock.stage(l.getBlockState(b.offset(m).above()))==1,"broken open: "+m);})
            .thenSucceed();
    }

    /** Two readers in the box at once see the same counts: one takes a cracker, and the other's open box shows eleven. */
    @GameTest(template="empty",batch="until_evening_box_two_readers",timeoutTicks=4000)
    public static void twoReadersSeeTheSameBox(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"tworeaders")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                for(var p:c){p.teleportTo(f.level(P),box(f).getX()+1.5,box(f).getY(),box(f).getZ()+.5,java.util.Set.of(),90,30);h.assertTrue(open(f,p),"opened by "+p.getGameProfile().getName());}
                var a=c[0];int from=slotOf(a,LowryThings.Food.CRACKERS),to=emptySlot(a,27,63);
                a.containerMenu.clicked(from,0,ClickType.PICKUP,a);a.containerMenu.clicked(to,1,ClickType.PICKUP,a);a.containerMenu.clicked(from,0,ClickType.PICKUP,a);
                h.assertTrue(a.containerMenu.getSlot(to).getItem().is(LowryThings.Food.CRACKERS.item())&&a.containerMenu.getSlot(to).getItem().getCount()==1,"one cracker taken");
                h.assertTrue(shown(c[1],LowryThings.Food.CRACKERS)==11,"the other sees eleven: "+shown(c[1],LowryThings.Food.CRACKERS));})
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
                for(int i=0;i<box.getContainerSize();i++)if(box.getItem(i).is(LowryThings.Food.CANDY.item())){box.removeItem(i,2);break;}
                UntilEvening.forget(l,b);h.assertFalse(UntilEvening.running(b),"let go from memory");
                var own=f.own(c[0],P);UntilEvening.arrive(c[0],b,own);LiteraryVignettes.save(f.data(),c[0].getUUID(),P,own);
                var again=LowryBox.box(b);h.assertTrue(again!=null&&LowryBox.count(again,LowryThings.Food.CANDY)==4,"four candy bars: "+(again==null?"none":LowryBox.count(again,LowryThings.Food.CANDY)));
                h.assertTrue(LowryBox.count(again,LowryThings.Food.CRACKERS)==12,"the rest as it was");})
            .thenSucceed();
    }
}
