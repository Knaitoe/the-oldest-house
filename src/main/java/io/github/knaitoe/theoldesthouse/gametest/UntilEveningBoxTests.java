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
    @AfterBatch(batch="until_evening_box_gift") public static void gift(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_take_his") public static void takeHis(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_unseen") public static void unseen(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_seen") public static void seen(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_put_back") public static void putBack(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_dark") public static void dark(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_arrives") public static void arrives(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_box_lap_left") public static void lapLeft(ServerLevel l){UntilEveningTests.close();}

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
    /** The stay moves on from day 1 to day 4 by two nights, as it would, and the morning's ration is set out as Odile would (LowryRation). */
    static void toDayFour(LiteraryTests.Fixture f){var l=f.level(P);UntilEvening.dawnNow(l,f.base(P));UntilEvening.dawnNow(l,f.base(P));LowryRation.setOut(l,f.base(P));}
    /** How many things a person's share holds (the test view's stacks, counted). */
    static int things(LiteraryTests.Fixture f,int who){int n=0;for(var s:LowryBox.share(f.base(P),who))n+=s.getCount();return n;}
    /** How many of a kind a share holds. */
    static int things(LiteraryTests.Fixture f,int who,LowryThings.Food kind){int n=0;for(var s:LowryBox.share(f.base(P),who))if(s.is(kind.item()))n+=s.getCount();return n;}
    /** The terminal's food of a kind a reader carries, lent. */
    static int held(ServerPlayer p,LowryThings.Food kind){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(kind.item())&&LowryThings.lent(s))n+=s.getCount();}return n;}
    static int held(ServerPlayer p){int n=0;for(var k:LowryThings.Food.values())n+=held(p,k);return n;}
    /** The shares shown in laps. */
    static int displays(LiteraryTests.Fixture f){return f.level(P).getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,IndianLakeRooms.bounds(f.base(P),P),d->d.getTags().contains(LowryBox.SHARE_TAG)).size();}
    /** A person turned to face a point, or turned away from it. */
    static void face(LiteraryActor a,net.minecraft.world.phys.Vec3 at,boolean toward){
        double dx=at.x-a.getX(),dz=at.z-a.getZ();float yaw=(float)Math.toDegrees(Math.atan2(-dx,dz))+(toward?0:180);
        a.setYRot(yaw);a.setYHeadRot(yaw);a.setYBodyRot(yaw);a.setXRot(0);
    }
    /** Everyone of Lowry turned away from the reader, but {@code but} (-1 for nobody), who faces them. */
    static void turn(LiteraryTests.Fixture f,ServerPlayer p,int but){
        for(int w=0;w<LowryPeople.CAST;w++){var a=LowryPeople.find(f.level(P),f.base(P),w);if(a!=null)face(a,p.position(),w==but);}
    }
    /** The reader up from their chair and at the box, facing it. */
    static void atBox(LiteraryTests.Fixture f,ServerPlayer p){if(p.isSleeping())p.stopSleeping();p.teleportTo(f.level(P),box(f).getX()+1.5,box(f).getY(),box(f).getZ()+.5,java.util.Set.of(),90,30);}
    /** Takes {@code n} things of the box's first kind out into the reader's inventory, one at a time, as right-clicks would. */
    static void takeOut(ServerPlayer p,int n){
        int from=-1;for(int i=0;i<27;i++)if(p.containerMenu.getSlot(i).getItem().getCount()>=n){from=i;break;}
        int to=emptySlot(p,27,63);
        p.containerMenu.clicked(from,0,ClickType.PICKUP,p);for(int i=0;i<n;i++)p.containerMenu.clicked(to,1,ClickType.PICKUP,p);p.containerMenu.clicked(from,0,ClickType.PICKUP,p);
    }
    static boolean sawAnything(LiteraryTests.Fixture f){
        for(int w=0;w<LowryPeople.CAST;w++){var a=LowryPeople.find(f.level(P),f.base(P),w);if(a==null)continue;
            if(a.saidWithin(LowryTexts.SAW_ANYONE,100))return true;for(var line:LowryTexts.SAW)if(!line.isEmpty()&&a.saidWithin(line,100))return true;}
        return false;
    }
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

    /** When the box runs short the boy is fed first: with three things left, Daniel has two and his mother one, and nobody else any.
     * 0.4.793: Ro takes one thing in the night after day 4, so four are left for it. */
    @GameTest(template="empty",batch="until_evening_box_boy_first",timeoutTicks=4000)
    public static void theBoyFirst(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"boyfirst")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                var box=LowryBox.box(f.base(P));h.assertTrue(box!=null,"the box");
                while(LowryBox.count(box)>4)LowryBox.take(box);
                UntilEvening.dawnNow(l,f.base(P));h.assertTrue(LowryBox.count(box)==3,"Ro took one in the night: "+LowryBox.count(box));
                LowryRation.setOut(l,f.base(P));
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
            .thenExecute(()->{UntilEvening.toDay(l,f.base(P),3);UntilEvening.dawnNow(l,f.base(P));LowryRation.setOut(l,f.base(P));})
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
                h.assertTrue(LowryBox.need(f.base(P),LowryPeople.DANIEL)==16-3*LowryCamp.DAY_FALL,"two days down: "+LowryBox.need(f.base(P),LowryPeople.DANIEL));
                UntilEvening.skip(l,f.base(P),LowryBox.EAT_AT);})
            .thenWaitUntil(()->{for(int w:ASHBY)h.assertTrue(things(f,w)==0,"eaten: "+w);})
            .thenExecute(()->{
                int want=Math.min(LowryHunger.MAX,16-3*LowryCamp.DAY_FALL+n[0]);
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

    /** A reader puts a cracker of the terminal's into Odile's hand: it is gone from theirs, she eats it, and thanks them; it is recorded. */
    @GameTest(template="empty",batch="until_evening_box_gift",timeoutTicks=4000)
    public static void aGiftToOdile(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"gift")
            .thenExecute(()->{
                var p=c[0];int was=LowryBox.need(f.base(P),LowryPeople.ODILE);
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,lent(f,p,LowryThings.Food.CRACKERS,0));
                var a=UntilEveningPeopleTests.talkTo(f,p,LowryPeople.ODILE);
                h.assertTrue(p.getMainHandItem().isEmpty(),"the cracker is gone from the reader's hand");
                h.assertTrue(LowryBox.need(f.base(P),LowryPeople.ODILE)==was+2,"Odile ate it: "+was+" to "+LowryBox.need(f.base(P),LowryPeople.ODILE));
                h.assertTrue(f.own(p,P).getCompound("Fed").getInt(Integer.toString(LowryPeople.ODILE))==1,"recorded");
                h.assertTrue(a.saidWithin(LowryTexts.THANKS[LowryPeople.ODILE],40),"Odile thanks them");})
            .thenSucceed();
    }

    /** A reader who stoops to Daniel's lap takes his share: it is in their hands, it is recorded, and at midday he has nothing to eat. */
    @GameTest(template="empty",batch="until_evening_box_take_his",timeoutTicks=4000)
    public static void takingHisShare(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"takehis")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                var p=c[0];h.assertTrue(things(f,LowryPeople.DANIEL)==2,"Daniel has his share");
                p.setShiftKeyDown(true);UntilEveningPeopleTests.talkTo(f,p,LowryPeople.DANIEL);p.setShiftKeyDown(false);
                h.assertTrue(things(f,LowryPeople.DANIEL)==0,"his lap is empty: "+things(f,LowryPeople.DANIEL));
                h.assertTrue(held(p)==4,"two more in the reader's hands: "+held(p));
                h.assertTrue(f.own(p,P).getCompound("TookFrom").getInt(Integer.toString(LowryPeople.DANIEL))==1,"recorded");
                UntilEvening.skip(l,f.base(P),LowryBox.EAT_AT);})
            .thenWaitUntil(()->h.assertTrue(things(f,LowryPeople.WALT)==0,"midday"))
            .thenExecute(()->h.assertTrue(LowryBox.need(f.base(P),LowryPeople.DANIEL)==16-3*LowryCamp.DAY_FALL,"Daniel ate nothing: "+LowryBox.need(f.base(P),LowryPeople.DANIEL)))
            .thenSucceed();
    }

    /** With every face turned away, a reader takes three things from the box: the three are recorded as taken, and nobody saw. */
    @GameTest(template="empty",batch="until_evening_box_unseen",timeoutTicks=4000)
    public static void takingMoreFromTheBoxUnseen(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"unseen")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                var p=c[0];atBox(f,p);turn(f,p,-1);
                h.assertTrue(LowryPeople.seenBy(f.level(P),f.base(P),p)==-1,"nobody is looking: "+LowryPeople.seenBy(f.level(P),f.base(P),p));
                h.assertTrue(open(f,p),"opened");takeOut(p,3);p.closeContainer();
                var own=f.own(p,P);
                h.assertTrue(own.getInt("TookMore")==3,"three taken: "+own.getInt("TookMore"));
                h.assertFalse(own.contains("SeenTaking"),"not seen");
                h.assertFalse(sawAnything(f),"nobody says anything");})
            .thenSucceed();
    }

    /** Ro, a few steps off and facing the reader, sees them take one thing from the box, and says so. */
    @GameTest(template="empty",batch="until_evening_box_seen",timeoutTicks=4000)
    public static void takingMoreFromTheBoxSeen(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"seen")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                var p=c[0];atBox(f,p);turn(f,p,LowryPeople.RO);var ro=LowryPeople.find(f.level(P),f.base(P),LowryPeople.RO);
                h.assertTrue(ro!=null&&ro.distanceTo(p)<6,"Ro a few steps off");
                h.assertTrue(open(f,p),"opened");takeOut(p,1);p.closeContainer();
                var own=f.own(p,P);
                h.assertTrue(own.getInt("TookMore")==1,"one taken: "+own.getInt("TookMore"));
                h.assertTrue(own.getInt("SeenTaking")==1,"seen");
                h.assertTrue(ro.saidWithin(LowryTexts.SAW[LowryPeople.RO],40),"Ro says so");})
            .thenSucceed();
    }

    /** A reader who puts their own share into the box has taken nothing. */
    @GameTest(template="empty",batch="until_evening_box_put_back",timeoutTicks=4000)
    public static void puttingBackIsNotTaking(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"putback")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                var p=c[0];atBox(f,p);turn(f,p,-1);var box=LowryBox.box(f.base(P));h.assertTrue(box!=null,"the box");int was=LowryBox.count(box);
                h.assertTrue(open(f,p),"opened");
                int mine=-1;for(int i=27;i<63;i++){var s=p.containerMenu.getSlot(i).getItem();if(LowryThings.lent(s)&&!s.is(LowryRegistry.TICKET.get())&&s.has(net.minecraft.core.component.DataComponents.FOOD)){mine=i;break;}}
                h.assertTrue(mine>=0,"the reader's share in their inventory");
                p.containerMenu.clicked(mine,0,ClickType.QUICK_MOVE,p);p.closeContainer();
                h.assertTrue(LowryBox.count(box)>was,"it went in: "+was+" to "+LowryBox.count(box));
                h.assertFalse(f.own(p,P).contains("TookMore"),"nothing taken");})
            .thenSucceed();
    }

    /** What reaches the reader's hands while the box stands open (a share handed to them, something owed them) was not taken from it;
     * only what their own hands move out of the box counts (the final review of part 4). */
    @GameTest(template="empty",batch="until_evening_box_arrives",timeoutTicks=4000)
    public static void whatComesWhileTheBoxIsOpenIsNotTaken(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"arrives")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                var p=c[0];atBox(f,p);turn(f,p,LowryPeople.RO);
                h.assertTrue(open(f,p),"opened");
                var own=f.own(p,P);LowryThings.lend(p,LowryThings.food(LowryThings.Food.CRACKERS,2),own.getLong("LowryRun"),own);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
                p.closeContainer();
                h.assertFalse(f.own(p,P).contains("TookMore"),"nothing taken: "+f.own(p,P).getInt("TookMore"));
                h.assertFalse(f.own(p,P).contains("SeenTaking"),"nobody saw a taking");})
            .thenSucceed();
    }

    /** By day Ro, facing the reader, sees them; in the dark between days nobody sees anything. */
    @GameTest(template="empty",batch="until_evening_box_dark",timeoutTicks=4000)
    public static void nobodySeesInTheDark(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"dark")
            .thenExecute(()->toDayFour(f))
            .thenExecute(()->{
                var p=c[0];atBox(f,p);turn(f,p,LowryPeople.RO);
                h.assertTrue(LowryPeople.seenBy(l,f.base(P),p)==LowryPeople.RO,"Ro sees them by day: "+LowryPeople.seenBy(l,f.base(P),p));
                UntilEvening.skip(l,f.base(P),UntilEvening.DAY_LENGTH+UntilEvening.EVENING);})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.night(f.base(P)),"night"))
            .thenExecute(()->{
                var p=c[0];atBox(f,p);turn(f,p,LowryPeople.RO);var ro=LowryPeople.find(l,f.base(P),LowryPeople.RO);h.assertTrue(ro!=null,"Ro");ro.gesture(LowryPeople.SIT);
                h.assertTrue(LowryPeople.seenBy(l,f.base(P),p)==-1,"nobody sees in the dark: "+LowryPeople.seenBy(l,f.base(P),p));})
            .thenSucceed();
    }

    /** 0.4.826: Ro, his share in his lap, is put down on the floor: it does not stay up in the air over his empty chair. */
    @GameTest(template="empty",batch="until_evening_box_lap_left",timeoutTicks=4000)
    public static void noShareOverAnEmptyChair(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);int ro=LowryPeople.RO;
        java.util.function.Supplier<java.util.List<net.minecraft.world.entity.Display.ItemDisplay>> his=()->l.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,IndianLakeRooms.bounds(f.base(P),P),d->d.getTags().contains(LowryBox.SHARE_TAG+ro));
        UntilEveningPeopleTests.inside(h,f,c,"boxlap")
            .thenExecute(()->UntilEvening.toDay(l,f.base(P),2))
            .thenWaitUntil(()->h.assertTrue(LowryBox.box(f.base(P))!=null&&UntilEveningPeopleTests.placed(f,ro),"the box, and Ro in his chair"))
            .thenExecute(()->{UntilEveningCarryTests.allStrong(f.base(P));LowryRation.setOut(l,f.base(P));})
            .thenWaitUntil(()->h.assertTrue(his.get().size()==1,"his share in his lap: "+his.get().size()))
            .thenExecute(()->h.assertTrue(LowryBeat.beat(f.base(P),ro,new int[]{LowryPeople.BENNY},false),"beaten"))
            .thenWaitUntil(()->h.assertTrue(LowryBeat.beatings(f.base(P))==0&&LowryBeat.downed(f.base(P),ro)&&UntilEveningPeopleTests.placed(f,ro),"Ro on the floor"))
            .thenIdle(25)
            .thenExecute(()->{var a=LowryPeople.find(l,f.base(P),ro);for(var d:his.get())h.assertTrue(d.position().distanceTo(a.position())<1,"his share in the air "+d.position().distanceTo(a.position())+" from him, over his empty chair");})
            .thenSucceed();
    }
}
