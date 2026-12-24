package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.777, Until Evening, part 7 (docs/UNTIL_EVENING_0_4_777.md): the bus out. After the doors the driver tears each reader's ticket as
 * they board coach B, and B waits for every living committed reader. On the road out Rudd offers each reader a candy bar from his sack,
 * and then the coach's door opens on the hall: the receipt, the dash clock, the world's clock and the food bar say it was one night.
 * From day 2 a reader who walks the cut past its bend is in the hall they came from, as somebody who left.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningOutTests {
    private UntilEveningOutTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_out_ticket") public static void ticket(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_wait") public static void waits(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_who") public static void who(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_candy") public static void candy(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_dash") public static void dash(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_hall") public static void hall(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_clock") public static void clock(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_cut_first") public static void cutFirst(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_clock_later") public static void clockLater(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_late") public static void late(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_went") public static void went(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_with_me") public static void withMe(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_not_with_me") public static void notWithMe(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_seat") public static void seatAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_out_back_aboard") public static void backAboardAfter(ServerLevel l){UntilEveningTests.close();}

    /** The readers in the waiting room on day 19 (one reader, or a party), nobody standing in front of Lyle. */
    static GameTestSequence onNineteen(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String name){
        var in=c.length==1?UntilEveningPeopleTests.inside(h,f,c,name):UntilEveningPeopleTests.insideAll(h,f,c,name);
        return in
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);UntilEvening.toDay(l,b,6);UntilEvening.dawnNow(l,b);})
            .thenIdle(2)
            .thenExecute(()->{for(var p:c)UntilEveningStaffTests.byTheDoor(f,p);UntilEveningLastTests.nearlyRudd(f);});
    }
    /** Day 19 for the readers, through Rudd's coming and Benny's plate, to the doors. */
    static GameTestSequence atTheDoors(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String name){
        return onNineteen(h,f,c,name).thenWaitUntil(()->h.assertTrue(LowryLast.doorsOpen(f.base(P)),"the doors"));
    }
    /** A reader aboard coach B, in its aisle, {@code row} rows back from its last row of seats. */
    static void aboardB(LiteraryTests.Fixture f,ServerPlayer p,int row){var b=LowrySite.B;UntilEveningStaffTests.at(f,p,b.getX()+.5,b.getZ()-12.5+row);}
    /** Every reader aboard B, and the coach on the road out. */
    static GameTestSequence ridingOut(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String name){
        return atTheDoors(h,f,c,name)
            .thenExecute(()->{for(int i=0;i<c.length;i++)aboardB(f,c[i],i);})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.leg(f.base(P))==LowryRide.Leg.OUT,"on the road out"));
    }
    /** The kiosk's receipt, lent in this run, as a reader who stopped at the last stop has it. */
    static void withReceipt(LiteraryTests.Fixture f,ServerPlayer p){
        var own=f.own(p,P);long day=io.github.knaitoe.theoldesthouse.house.HouseCalendar.today(p.server);
        LowryThings.lend(p,LowryThings.receipt(LowryThings.Purchase.COFFEE,day,f.level(P).getGameTime()),own.getLong("LowryRun"),own);
        LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
    }
    /** How many of a kind a reader carries, lent or their own. */
    static int count(ServerPlayer p,Item item,boolean lent){
        int n=0;var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(item)&&LowryThings.lent(s)==lent)n+=s.getCount();}
        return n;
    }
    static boolean anyLent(ServerPlayer p){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(LowryThings.lent(inv.getItem(i)))return true;return false;}
    static boolean coachDoorOpen(LiteraryTests.Fixture f){return UntilEveningTests.frontOpen(f.level(P),f.base(P).offset(LowrySite.B));}

    /** Aboard B after the doors, the driver asks for the ticket and tears it: a stub, the reader's own; the receipt is theirs now. */
    @GameTest(template="empty",batch="until_evening_out_ticket",timeoutTicks=16000)
    public static void boardingTearsTheTicket(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        atTheDoors(h,f,c,"ticket")
            .thenExecute(()->{var p=c[0];withReceipt(f,p);
                h.assertTrue(count(p,LowryRegistry.TICKET.get(),true)==1&&count(p,LowryRegistry.RECEIPT.get(),true)==1,"the ticket and the receipt, lent");
                aboardB(f,p,0);})
            .thenWaitUntil(()->h.assertTrue(count(c[0],LowryRegistry.STUB.get(),false)==1,"a stub"))
            .thenExecute(()->{var p=c[0];
                h.assertTrue(count(p,LowryRegistry.TICKET.get(),true)+count(p,LowryRegistry.TICKET.get(),false)==0,"no ticket");
                h.assertTrue(count(p,LowryRegistry.RECEIPT.get(),false)==1&&count(p,LowryRegistry.RECEIPT.get(),true)==0,"the receipt, theirs");
                ItemStackLines stub=new ItemStackLines(p,LowryRegistry.STUB.get());
                h.assertTrue(stub.has("ONE WAY")&&stub.has(p.getGameProfile().getName())&&stub.has("TORN"),"one way, their name, torn");
                var driver=LowryPeople.find(f.level(P),f.base(P),LowryPeople.DRIVER);
                h.assertTrue(driver!=null&&driver.saidWithin(LowryTexts.DRIVER_TICKET,40),"Ticket.");})
            .thenSucceed();
    }
    /** The lore of the first thing of a kind a reader carries. */
    record ItemStackLines(java.util.List<String> lines){
        ItemStackLines(ServerPlayer p,Item item){this(lore(p,item));}
        boolean has(String s){return lines.contains(s);}
        private static java.util.List<String> lore(ServerPlayer p,Item item){
            var inv=p.getInventory();
            for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);var l=s.get(DataComponents.LORE);if(s.is(item)&&l!=null)return l.lines().stream().map(c->c.getString()).toList();}
            return java.util.List.of();
        }
    }

    /** Two readers, one aboard: B's door stays open; both aboard, it shuts and the coach goes, both aboard R. */
    @GameTest(template="empty",batch="until_evening_out_wait",timeoutTicks=16000)
    public static void itWaitsForEveryone(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        atTheDoors(h,f,c,"wait")
            .thenExecute(()->aboardB(f,c[0],0))
            .thenIdle(LowryOut.SHUT_AFTER+60)
            .thenExecute(()->{h.assertTrue(coachDoorOpen(f)&&UntilEvening.leg(f.base(P))==LowryRide.Leg.AT_BAY,"B waits in the bay");aboardB(f,c[1],1);})
            .thenWaitUntil(()->h.assertFalse(coachDoorOpen(f),"B's door shut"))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.leg(f.base(P))==LowryRide.Leg.OUT,"on the road out"))
            .thenExecute(()->{var o=f.base(P).offset(LowrySite.R);for(var p:c)h.assertTrue(LowryCoach.aboard(o,p.position()),"aboard R: "+p.getGameProfile().getName());})
            .thenSucceed();
    }

    /** With a stand, on the road out: Rudd two rows up with his sack beside him, Lyle across the aisle, the living Ashby, the driver,
     * and nobody else. */
    @GameTest(template="empty",batch="until_evening_out_who",timeoutTicks=16000)
    public static void whoRidesOut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningLastTests.onNineteen(h,f,c,"who")
            .thenExecute(()->{UntilEveningLastTests.byLyle(f,c[0],0);UntilEveningLastTests.nearlyRudd(f);})
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.RO),"Ro taken"))
            .thenWaitUntil(()->h.assertTrue(LowryLast.doorsOpen(f.base(P)),"the doors"))
            .thenExecute(()->aboardB(f,c[0],0))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.leg(f.base(P))==LowryRide.Leg.OUT,"on the road out"))
            .thenIdle(25)
            .thenExecute(()->{
                var l=f.level(P);var b=f.base(P);var o=b.offset(LowrySite.R);
                for(int w=0;w<LowryPeople.CAST;w++){
                    if(w==LowryPeople.CLERK)continue;
                    var a=LowryPeople.find(l,b,w);
                    boolean rides=w==LowryPeople.RUDD||w==LowryPeople.DRIVER||w==LowryPeople.LYLE||LowryPeople.ashby(w)&&!LowryDeaths.gone(b,w);
                    h.assertTrue(rides==(a!=null&&LowryCoach.aboard(o,a.position())),(rides?"aboard R: ":"not aboard R: ")+w);
                }
                h.assertTrue(LowryPeople.find(l,b,LowryPeople.RUDD).position().distanceTo(Vec3.atBottomCenterOf(o.offset(-1,0,-7)))<.6,"Rudd two rows up");
                h.assertTrue(LowryPeople.find(l,b,LowryPeople.LYLE).position().distanceTo(Vec3.atBottomCenterOf(o.offset(1,0,-7)))<.6,"Lyle across the aisle");
                h.assertTrue(LowryBlock.stage(l.getBlockState(o.offset(-2,0,-7)))==1,"his sack on the seat beside him");})
            .thenSucceed();
    }

    /** On the road out Rudd turns to each reader in turn with a candy bar from his sack: one takes it, one leaves it. */
    @GameTest(template="empty",batch="until_evening_out_candy",timeoutTicks=16000)
    public static void ruddsCandyBar(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        ridingOut(h,f,c,"candy")
            .thenExecute(()->h.assertFalse(Talk.waiting(c[0],LowryOut.KEY)||Talk.waiting(c[1],LowryOut.KEY),"not yet"))
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"Rudd turns to the first"))
            .thenExecute(()->{var p=c[0];var lines=Talk.lines(p);
                h.assertTrue(lines.stream().anyMatch(s->s.endsWith(LowryTexts.SACK)),"the sack: "+lines);
                h.assertTrue(lines.contains(LowryTexts.NAMES[LowryPeople.RUDD]+": "+LowryTexts.FRIENDS),"let's all stay friends: "+lines);
                h.assertFalse(Talk.waiting(c[1],LowryOut.KEY),"one at a time");
                h.assertTrue(Talk.choose(p,LowryTexts.TAKE_IT),"taken");
                h.assertTrue(count(p,LowryRegistry.RUDD_CANDY.get(),false)==1&&f.own(p,P).getInt("TookCandy")==1,"the bar, theirs");})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[1],LowryOut.KEY),"then the second"))
            .thenExecute(()->{var p=c[1];h.assertTrue(Talk.choose(p,LowryTexts.LEAVE_IT),"left");
                h.assertTrue(count(p,LowryRegistry.RUDD_CANDY.get(),false)==0&&f.own(p,P).getInt("TookCandy")==2,"his hand left out there");})
            .thenSucceed();
    }

    /** On the road out the dashboard clock reads by day. */
    @GameTest(template="empty",batch="until_evening_out_dash",timeoutTicks=16000)
    public static void theDashClock(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        ridingOut(h,f,c,"dash")
            .thenExecute(()->{var p=c[0];var at=f.base(P).offset(LowrySite.R).offset(LowryCoach.DASH_CLOCK);
                h.assertTrue(LowryBlock.stage(f.level(P).getBlockState(at))==1,"the clock as it reads by day");
                h.assertTrue(UntilEveningStaffTests.use(f,p,at),"a hand on it");
                h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.DASH_OUT),"10:52 AM");})
            .thenSucceed();
    }

    /** After the offer each reader is in the hall they came from with the stub, the receipt and what Rudd gave them, nothing lent, their
     * food bar as it was; the one who ate the plate ate at Lowry, the other went out hungry. */
    @GameTest(template="empty",batch="until_evening_out_hall",timeoutTicks=20000)
    public static void outToTheHall(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new Vec3[2];var bar=new int[2];
        onNineteen(h,f,c,"hall")
            .thenWaitUntil(()->h.assertTrue(LowryLast.bennyAtBin(f.base(P)),"Benny by the bin"))
            .thenExecute(()->{
                var p=c[0];UntilEveningPeopleTests.talkTo(f,p,LowryPeople.BENNY);UntilEveningLastTests.holdThePlate(p);
                var s=p.getMainHandItem();var was=s.copy();var left=s.finishUsingItem(f.level(P),p);p.setItemInHand(InteractionHand.MAIN_HAND,left);
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish(p,was,0,left));
                for(int i=0;i<2;i++){withReceipt(f,c[i]);back[i]=UntilEveningTests.sendable(f,c[i]);bar[i]=f.own(c[i],P).getCompound(LowryHunger.FOOD).getInt("foodLevel");}})
            .thenWaitUntil(()->h.assertTrue(LowryLast.doorsOpen(f.base(P)),"the doors"))
            .thenExecute(()->{for(int i=0;i<2;i++)aboardB(f,c[i],i);})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"the first offer"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.TAKE_IT))
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[1],LowryOut.KEY),"the second offer"))
            .thenExecute(()->Talk.choose(c[1],LowryTexts.LEAVE_IT))
            .thenWaitUntil(()->{for(int i=0;i<2;i++)h.assertTrue(UntilEveningTests.home(c[i],back[i]),"in the hall: "+i);})
            .thenIdle(25)
            .thenExecute(()->{
                for(int i=0;i<2;i++){var p=c[i];
                    h.assertFalse(LiteraryVignettes.inside(p,P),"out of the place: "+i);
                    h.assertTrue(count(p,LowryRegistry.STUB.get(),false)==1&&count(p,LowryRegistry.RECEIPT.get(),false)==1,"the stub and the receipt: "+i);
                    h.assertFalse(anyLent(p),"nothing lent: "+i);
                    h.assertTrue(p.getFoodData().getFoodLevel()==bar[i],"the food bar as it was: "+i+" "+p.getFoodData().getFoodLevel()+" "+bar[i]);
                }
                h.assertTrue(count(c[0],LowryRegistry.RUDD_CANDY.get(),false)==1&&count(c[1],LowryRegistry.RUDD_CANDY.get(),false)==0,"the bar with the one who took it");
                h.assertTrue(f.own(c[0],P).getString("LowryEnding").equals("ate_at_lowry"),"ate at Lowry: "+f.own(c[0],P).getString("LowryEnding"));
                h.assertTrue(f.own(c[1],P).getString("LowryEnding").equals("went_out_hungry"),"went out hungry: "+f.own(c[1],P).getString("LowryEnding"));
                h.assertFalse(UntilEvening.running(f.base(P))&&UntilEvening.leg(f.base(P))!=null,"the stay over");})
            .thenSucceed();
    }

    /** A reader alone steps out into the morning after the night they rode in. */
    @GameTest(template="empty",batch="until_evening_out_clock",timeoutTicks=16000)
    public static void theClockOutside(GameTestHelper h){clock(h,"clock",1000-11000,true);}
    /** A world already later than that morning keeps its time. */
    @GameTest(template="empty",batch="until_evening_out_clock_later",timeoutTicks=16000)
    public static void theClockNeverGoesBack(GameTestHelper h){clock(h,"clock_later",48000,false);}
    /** The world's day time set {@code from} ticks after the ride's morning-after before the reader goes out. */
    private static void clock(GameTestHelper h,String name,long from,boolean moves){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var back=new Vec3[1];var morning=new long[2];
        ridingOut(h,f,c,name)
            .thenExecute(()->{back[0]=UntilEveningTests.sendable(f,c[0]);long day=LowryOut.rideDay(f.base(P));h.assertTrue(day>=0,"the ride's day");
                // 0.4.830: still the day they rode in on, whatever the suite has done with the clock since: a calendar that begins with the world's own number.
                var w=c[0].server.overworld();w.getDataStorage().set("the_oldest_house_calendar",new io.github.knaitoe.theoldesthouse.house.HouseCalendar());
                morning[0]=(day+1)*24000L+1000;morning[1]=morning[0]+from;w.setDayTime(morning[1]);})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"the offer"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.LEAVE_IT))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenExecute(()->{long now=c[0].server.overworld().getDayTime(),want=moves?morning[0]:morning[1];
                h.assertTrue(now>=want&&now<want+1200,(moves?"the morning after: ":"unchanged: ")+now+" "+want);})
            .thenSucceed();
    }

    /** On day 1 the front leaves stay shut for a reader at them, and a reader past the bend all the same is not in the snow (0.4.795). */
    @GameTest(template="empty",batch="until_evening_out_cut_first",timeoutTicks=6000)
    public static void notOnDayOne(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"cut_first")
            .thenExecute(()->{h.assertTrue(UntilEvening.day(f.base(P))==0,"day 1");UntilEveningTests.sendable(f,c[0]);UntilEveningStaffTests.at(f,c[0],.5,-179.5);})
            .thenIdle(40)
            .thenExecute(()->{h.assertTrue(LowryBlock.stage(f.level(P).getBlockState(f.base(P).offset(LowrySite.FRONT_LEAF)))==0,"the leaves shut");
                UntilEveningStaffTests.at(f,c[0],-20.5,-195.5);})
            .thenIdle(80)
            .thenExecute(()->{var p=c[0];h.assertTrue(LiteraryVignettes.inside(p,P)&&UntilEvening.onRoll(f.base(P),p.getUUID()),"still in the stay");
                h.assertFalse(LowrySnow.in(f.base(P),p.getUUID()),"not in the snow");
                h.assertFalse(f.own(p,P).contains(LowryOut.ENDING),"no ending");})
            .thenSucceed();
    }

    /** A reader away as B leaves, back on the road out: aboard R, offered the bar, and out to the hall with the stub and
     * the receipt, theirs, as if they had boarded. */
    @GameTest(template="empty",batch="until_evening_out_late",timeoutTicks=20000)
    public static void backAfterTheBusLeft(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new Vec3[2];
        atTheDoors(h,f,c,"late")
            .thenExecute(()->{for(int i=0;i<2;i++){withReceipt(f,c[i]);back[i]=UntilEveningTests.sendable(f,c[i]);}
                logOut(c[1]);aboardB(f,c[0],0);})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.leg(f.base(P))==LowryRide.Leg.OUT,"on the road out without them"))
            .thenExecute(()->logIn(f,c[1]))
            .thenWaitUntil(()->h.assertTrue(LowryCoach.aboard(f.base(P).offset(LowrySite.R),c[1].position()),"back aboard R"))
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"the first offer"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.LEAVE_IT))
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[1],LowryOut.KEY),"the second offer"))
            .thenExecute(()->Talk.choose(c[1],LowryTexts.LEAVE_IT))
            .thenWaitUntil(()->{for(int i=0;i<2;i++)h.assertTrue(UntilEveningTests.home(c[i],back[i]),"in the hall: "+i);})
            .thenIdle(25)
            .thenExecute(()->{var p=c[1];
                h.assertTrue(count(p,LowryRegistry.STUB.get(),false)==1,"the stub: "+count(p,LowryRegistry.STUB.get(),false));
                h.assertTrue(count(p,LowryRegistry.RECEIPT.get(),false)==1,"the receipt, theirs: "+count(p,LowryRegistry.RECEIPT.get(),false));
                h.assertFalse(anyLent(p),"nothing lent");})
            .thenSucceed();
    }
    /** A reader as good as logged out: not among the copy's world's players, so not among its readers, with what they carry. */
    static void logOut(ServerPlayer p){p.serverLevel().players().remove(p);}
    /** The reader logged back in where they were. */
    static void logIn(LiteraryTests.Fixture f,ServerPlayer p){
        if(!f.level(P).players().contains(p))f.level(P).players().add(p);
        UntilEvening.loggedIn(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(p));
    }

    /** 0.4.778: one walks the cut (0.4.795: into the snow, until they lie down); one of the six, living and awake, says so to the other,
     * once, and the board's day is kept. */
    @GameTest(template="empty",batch="until_evening_out_went",timeoutTicks=8000)
    public static void theCampSpeaksOfThem(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new Vec3[1];var line=new String[1];var who=new int[1];
        UntilEveningPeopleTests.insideAll(h,f,c,"went")
            .thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),1))
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];back[0]=UntilEveningTests.sendable(f,p);line[0]=LowryTexts.wentDown(p.getGameProfile().getName());UntilEveningStaffTests.at(f,p,-20.5,-195.5);})
            .thenWaitUntil(()->h.assertTrue(LowrySnow.in(f.base(P),c[0].getUUID()),"in the snow"))
            .thenExecuteFor(260,()->UntilEveningSnowTests.step(c[0],-1,0))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"in the hall"))
            .thenExecute(()->{var q=c[1];var went=f.own(q,P).getCompound("WentDown");
                h.assertTrue(went.getInt(c[0].getGameProfile().getName())==2,"kept, with the board's day: "+went);
                who[0]=-1;for(int i=LowryPeople.WALT;i<=LowryPeople.DANIEL&&who[0]<0;i++){var a=LowryPeople.find(f.level(P),f.base(P),i);if(a!=null&&!LowryPeople.asleep(a.gesture()))who[0]=i;}
                h.assertTrue(who[0]>=0,"one of the six awake");
                var a=UntilEveningPeopleTests.talkTo(f,q,who[0]);h.assertTrue(a.saidWithin(line[0],40),LowryTexts.NAMES[who[0]]+" says so");})
            .thenIdle(45)
            .thenExecute(()->{var a=UntilEveningPeopleTests.talkTo(f,c[1],who[0]);h.assertFalse(a.saidWithin(line[0],40),"once");})
            .thenSucceed();
    }
    // ------------------------------------------------------------------------------------------------ 0.4.826: the coach out
    /** What a reader's Witness book says, as one run of words. */
    static String witness(LiteraryTests.Fixture f,ServerPlayer p){
        var s=WitnessAccount.book(f.data(),p.getUUID(),p.getGameProfile().getName(),false).get(DataComponents.WRITTEN_BOOK_CONTENT);
        var out=new StringBuilder();if(s!=null)for(var page:s.pages())out.append(page.raw().getString()).append(' ');return out.toString().replaceAll("\\s+"," ");
    }
    /** One lies down in the snow and is taken home; the other rides out alone: neither's Witness book says that they rode out together. */
    @GameTest(template="empty",batch="until_evening_out_not_with_me",timeoutTicks=20000)
    public static void onlyThoseAboardRodeOut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new Vec3[2];
        atTheDoors(h,f,c,"notwithme")
            .thenExecute(()->{for(int i=0;i<2;i++){back[i]=UntilEveningTests.sendable(f,c[i]);VignetteThreads.arrived(c[i],P);}UntilEveningStaffTests.at(f,c[1],-20.5,-195.5);})
            .thenWaitUntil(()->h.assertTrue(LowrySnow.in(f.base(P),c[1].getUUID()),"in the snow"))
            .thenExecuteFor(260,()->UntilEveningSnowTests.step(c[1],-1,0))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[1],back[1]),"the one home out of the snow"))
            .thenExecute(()->aboardB(f,c[0],0))
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"the offer"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.LEAVE_IT))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"the other home by the coach"))
            .thenIdle(25)
            .thenExecute(()->{for(int i=0;i<2;i++){var said=witness(f,c[i]);h.assertTrue(said.contains("Until Evening")||said.contains("coach"),"the stay is in the book: "+said);
                h.assertFalse(said.contains("rode out on the coach with me"),"reader "+i+" is told nobody rode out with them: "+said);}})
            .thenSucceed();
    }
    /** Two ride out together: the book of one of them, at the least, names the other as having been on the coach. */
    @GameTest(template="empty",batch="until_evening_out_with_me",timeoutTicks=20000)
    public static void whoRodeOutTogether(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new Vec3[2];
        atTheDoors(h,f,c,"withme")
            .thenExecute(()->{for(int i=0;i<2;i++){back[i]=UntilEveningTests.sendable(f,c[i]);VignetteThreads.arrived(c[i],P);aboardB(f,c[i],i);}})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"the first offer"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.LEAVE_IT))
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[1],LowryOut.KEY),"the second offer"))
            .thenExecute(()->Talk.choose(c[1],LowryTexts.LEAVE_IT))
            .thenWaitUntil(()->{for(int i=0;i<2;i++)h.assertTrue(UntilEveningTests.home(c[i],back[i]),"home: "+i);})
            .thenIdle(25)
            .thenExecute(()->{String a=witness(f,c[0]),b=witness(f,c[1]);
                h.assertTrue(a.contains(c[1].getGameProfile().getName()+" rode out on the coach with me.")||b.contains(c[0].getGameProfile().getName()+" rode out on the coach with me."),"one of them has the other on the coach: "+a+" | "+b);})
            .thenSucceed();
    }
    /** The coach home has seats, and a reader who has stayed may sit in one: they stay sat in the bay, go out on the road in the same seat,
     * and can get up and sit down again, though not on Rudd's sack. Another sat down where Odile rides: she has her seat on the road, and
     * they stand. */
    @GameTest(template="empty",batch="until_evening_out_seat",timeoutTicks=16000)
    public static void aSeatOnTheWayOut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];var back=new Vec3[2];var hers=new net.minecraft.core.BlockPos(1,0,-6);
        java.util.function.BiConsumer<net.minecraft.core.BlockPos,String> sit=(coach,where)->{var p=c[0];
            h.assertTrue(io.github.knaitoe.theoldesthouse.house.HouseSitting.sit(p,f.base(P).offset(coach).offset(UntilEveningBusTests.FREE)),"sat down "+where);
            for(int i=0;i<5;i++)net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre(p));
            h.assertTrue(p.getVehicle() instanceof io.github.knaitoe.theoldesthouse.house.SeatEntity,"and stays sat "+where);};
        atTheDoors(h,f,c,"seat")
            .thenExecute(()->{h.assertFalse(LowryDeaths.gone(f.base(P),LowryPeople.ODILE),"Odile rides out");aboardB(f,c[0],9);h.assertTrue(UntilEvening.locked(c[0]),"stepped down once, and held");sit.accept(LowrySite.B,"in the bay");
                aboardB(f,c[1],6);h.assertTrue(io.github.knaitoe.theoldesthouse.house.HouseSitting.sit(c[1],f.base(P).offset(LowrySite.B).offset(hers)),"sat where Odile rides");})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.leg(f.base(P))==LowryRide.Leg.OUT,"on the road out"))
            .thenIdle(5)
            .thenExecute(()->{for(int i=0;i<2;i++)back[i]=UntilEveningTests.sendable(f,c[i]);var o=f.base(P).offset(LowrySite.R);
                h.assertTrue(o.offset(UntilEveningBusTests.FREE).equals(UntilEveningBusTests.seat(c[0])),"sat in the same seat on the road: "+UntilEveningBusTests.seat(c[0]));c[0].stopRiding();
                var odile=LowryPeople.find(f.level(P),f.base(P),LowryPeople.ODILE);h.assertTrue(odile!=null&&odile.blockPosition().equals(o.offset(hers)),"Odile in her seat: "+(odile==null?null:odile.position()));
                h.assertTrue(!c[1].isPassenger()&&LowryCoach.aboard(o,c[1].position()),"and nobody sat in her: "+UntilEveningBusTests.seat(c[1]));})
            .thenIdle(3)
            .thenExecute(()->{UntilEveningStaffTests.at(f,c[0],LowrySite.R.getX()+.5,LowrySite.R.getZ()-5.5);
                h.assertFalse(io.github.knaitoe.theoldesthouse.house.HouseSitting.sit(c[0],f.base(P).offset(LowrySite.R).offset(LowryOut.SACK_SEAT)),"nobody sits down on Rudd's sack");sit.accept(LowrySite.R,"on the road");})
            .thenWaitUntil(()->h.assertTrue(Talk.waiting(c[0],LowryOut.KEY),"the offer"))
            .thenExecute(()->Talk.choose(c[0],LowryTexts.LEAVE_IT))
            .thenWaitUntil(()->h.assertTrue(UntilEveningTests.home(c[0],back[0]),"home from their seat"))
            .thenSucceed();
    }
    /** Day 19, the bay doors open: a reader who drops out aboard the coach, or out on the bay, is back where they were, not across a chair inside. */
    @GameTest(template="empty",batch="until_evening_out_back_aboard",timeoutTicks=16000)
    public static void backAboardTheBus(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        atTheDoors(h,f,c,"backaboard")
            .thenExecute(()->{aboardB(f,c[0],0);logOut(c[0]);})
            .thenIdle(5)
            .thenExecute(()->{logIn(f,c[0]);h.assertFalse(c[0].isSleeping(),"not lying across a chair");h.assertTrue(UntilEveningTests.aboard(f,c[0],LowrySite.B),"still aboard: "+UntilEveningSnowTests.rel(f,c[0]));
                UntilEveningTests.stepDown(f,c[0]);logOut(c[0]);})
            .thenIdle(5)
            .thenExecute(()->{logIn(f,c[0]);h.assertFalse(c[0].isSleeping(),"nor off the bay");
                h.assertTrue(LowrySite.BAY.move(Vec3.atLowerCornerOf(f.base(P))).contains(c[0].position()),"still out on the bay: "+UntilEveningSnowTests.rel(f,c[0]));})
            .thenSucceed();
    }
}
