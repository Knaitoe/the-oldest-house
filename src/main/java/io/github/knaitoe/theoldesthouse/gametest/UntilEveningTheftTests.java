package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.775, Until Evening, part 5 (docs/UNTIL_EVENING_0_4_775.md): every camp keeps its share in a box of its own from day 4 and eats from
 * it each morning. A reader may take from another camp's box. Seen, they are caught: beaten down where they stand, laid across their own
 * chair in the dark until the dawn, and the next morning their camp's ration goes to the camp they took from.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningTheftTests {
    private UntilEveningTheftTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    private static final LowryPeople.Camp CORLISS=LowryPeople.Camp.CORLISS;
    @AfterBatch(batch="until_evening_theft_boxes") public static void boxes(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_theft_unseen") public static void unseen(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_theft_caught") public static void caught(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_theft_down") public static void down(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_theft_twice") public static void twice(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_theft_eat") public static void eat(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_theft_logout") public static void logout(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_theft_last_day") public static void lastDay(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_theft_fellow") public static void fellow(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_theft_sentry") public static void sentry(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_theft_new_ride") public static void newRide(ServerLevel l){UntilEveningTests.close();}

    static net.minecraft.core.BlockPos cell(LiteraryTests.Fixture f,LowryPeople.Camp c){return f.base(P).offset(LowrySite.BOXES.get(c.ordinal()));}
    /** The reader up and on the west side of Corliss's box, facing it. */
    static void atCorliss(LiteraryTests.Fixture f,ServerPlayer p){
        if(p.isSleeping())p.stopSleeping();var at=cell(f,CORLISS);p.teleportTo(f.level(P),at.getX()-.5,at.getY(),at.getZ()+.5,java.util.Set.of(),-90,30);
    }
    static boolean open(LiteraryTests.Fixture f,ServerPlayer p,LowryPeople.Camp c){var at=cell(f,c);return UntilEvening.use(p,at,f.level(P).getBlockState(at));}
    static int count(LiteraryTests.Fixture f,LowryPeople.Camp c){var box=LowryBox.box(f.base(P),c);return box==null?-1:LowryBox.count(box);}
    static boolean lapsEmpty(LiteraryTests.Fixture f){for(int w:UntilEveningBoxTests.ASHBY)if(UntilEveningBoxTests.things(f,w)>0)return false;return true;}
    /** Rudd, facing the reader at Corliss's box, sees them. */
    static void ruddSees(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){sees(h,f,p,LowryPeople.RUDD);}
    /** One of the other camps, facing the reader at Corliss's box, sees them. */
    static void sees(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p,int who){
        atCorliss(f,p);UntilEveningBoxTests.turn(f,p,who);
        var a=LowryPeople.find(f.level(P),f.base(P),who);h.assertTrue(a!=null&&a.distanceTo(p)<10,LowryTexts.NAMES[who]+" near");
        h.assertTrue(LowryPeople.seenBy(f.level(P),f.base(P),p)!=-1,"seen");
    }

    /** From day 4 each of the other camps has a box of its own, holding what its machine held. */
    @GameTest(template="empty",batch="until_evening_theft_boxes",timeoutTicks=4000)
    public static void everyCampHasABoxOnDayFour(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"boxes")
            .thenExecute(()->{
                h.assertTrue(LowrySite.BOXES.size()==4&&LowrySite.BOXES.get(0).equals(LowrySite.BOX),"four boxes, Ashby's first");
                for(var camp:new LowryPeople.Camp[]{CORLISS,LowryPeople.Camp.SUMNER_FALLS,LowryPeople.Camp.GANNETT}){
                    h.assertFalse(LowryBlock.is(f.level(P).getBlockState(cell(f,camp)),LowryBlock.Kind.BOX),"nothing before day 4: "+camp);
                    h.assertTrue(LowryBox.box(f.base(P),camp)==null,"no stock before day 4: "+camp);
                }
                UntilEveningBoxTests.toDayFour(f);
                for(var camp:new LowryPeople.Camp[]{CORLISS,LowryPeople.Camp.SUMNER_FALLS,LowryPeople.Camp.GANNETT}){
                    h.assertTrue(LowryBlock.is(f.level(P).getBlockState(cell(f,camp)),LowryBlock.Kind.BOX),"a box on day 4: "+camp);
                    h.assertTrue(count(f,camp)==40,"its machine's forty: "+camp+" "+count(f,camp));
                }})
            .thenSucceed();
    }

    /** With every face turned away, a reader takes two things from Corliss's box: stolen, and nobody knows. */
    @GameTest(template="empty",batch="until_evening_theft_unseen",timeoutTicks=4000)
    public static void stealingUnseen(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"unseen")
            .thenExecute(()->UntilEveningBoxTests.toDayFour(f))
            .thenExecute(()->{
                var p=c[0];atCorliss(f,p);UntilEveningBoxTests.turn(f,p,-1);
                h.assertTrue(LowryPeople.seenBy(f.level(P),f.base(P),p)==-1,"nobody looking");
                h.assertTrue(open(f,p,CORLISS)&&p.containerMenu!=p.inventoryMenu,"opened");
                UntilEveningBoxTests.takeOut(p,2);p.closeContainer();
                var own=f.own(p,P);
                h.assertTrue(own.getCompound("Stole").getInt(CORLISS.name())==2,"two stolen: "+own.getCompound("Stole"));
                h.assertFalse(own.contains("Caught"),"not caught");
                h.assertTrue(count(f,CORLISS)==38,"two fewer: "+count(f,CORLISS));
                h.assertFalse(p.isSleeping()||LowryBox.down(f.base(P),p.getUUID()),"up");})
            .thenSucceed();
    }

    /** Rudd sees the reader at Corliss's box: they are caught, and down till morning; that morning there is nothing for the camp, its
     * ration goes to Corliss, and Odile says why. */
    @GameTest(template="empty",batch="until_evening_theft_caught",timeoutTicks=4000)
    public static void caughtAtTheBox(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"caught")
            .thenExecute(()->UntilEveningBoxTests.toDayFour(f))
            .thenExecute(()->{
                var p=c[0];ruddSees(h,f,p);int had=UntilEveningBoxTests.held(p);
                h.assertTrue(open(f,p,CORLISS),"the hand taken");
                h.assertTrue(p.containerMenu==p.inventoryMenu,"nothing opened");
                h.assertTrue(f.own(p,P).getInt("Caught")==1,"caught");
                h.assertTrue(p.isSleeping()&&LowryBox.down(f.base(P),p.getUUID()),"down");
                int before=count(f,CORLISS);
                UntilEvening.dawnNow(f.level(P),f.base(P));
                h.assertTrue(lapsEmpty(f),"nothing set out");
                h.assertTrue(UntilEveningBoxTests.held(p)==had,"no share for the reader: "+had+" to "+UntilEveningBoxTests.held(p));
                h.assertTrue(count(f,CORLISS)==before+14-12,"Corliss has the camp's day, less its own morning: "+before+" to "+count(f,CORLISS));
                p.stopSleeping();var odile=UntilEveningPeopleTests.talkTo(f,p,LowryPeople.ODILE);
                h.assertTrue(odile.saidWithin(LowryTexts.GONE[LowryPeople.ODILE],40),"Odile says why");})
            .thenSucceed();
    }

    /** A caught reader who gets up is laid down again. */
    @GameTest(template="empty",batch="until_evening_theft_down",timeoutTicks=4000)
    public static void downUntilMorning(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"down")
            .thenExecute(()->UntilEveningBoxTests.toDayFour(f))
            .thenExecute(()->{var p=c[0];ruddSees(h,f,p);h.assertTrue(open(f,p,CORLISS)&&p.isSleeping(),"caught and down");p.stopSleeping();})
            .thenExecuteAfter(5,()->h.assertTrue(c[0].isSleeping(),"down again"))
            .thenSucceed();
    }

    /** Caught twice in a day, the camp goes two mornings without, and the third has its shares. */
    @GameTest(template="empty",batch="until_evening_theft_twice",timeoutTicks=4000)
    public static void aSecondCatchIsAnotherMorning(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"twice")
            .thenExecute(()->UntilEveningBoxTests.toDayFour(f))
            .thenExecute(()->{
                var p=c[0];ruddSees(h,f,p);h.assertTrue(open(f,p,CORLISS),"once");
                ruddSees(h,f,p);h.assertTrue(open(f,p,CORLISS),"twice");
                h.assertTrue(f.own(p,P).getInt("Caught")==2,"caught twice");
                var l=f.level(P);var b=f.base(P);
                UntilEvening.dawnNow(l,b);h.assertTrue(lapsEmpty(f),"the first morning without");
                UntilEvening.dawnNow(l,b);h.assertTrue(lapsEmpty(f),"the second morning without");
                // From day 7 Ro takes one thing a night (UntilEveningWatchTests), so by now the box is near empty: topped up, the third
                // morning is set out, for the reader as well as the camp while Odile lives (0.4.788: without her, the hungriest take it and
                // the reader has none; LowryRation).
                topUp(f,p,10);
                int had=UntilEveningBoxTests.held(p);
                UntilEvening.dawnNow(l,b);h.assertTrue(LowryRation.due(b),"the third morning is not owed");LowryRation.setOut(l,b);
                // 0.4.776: two mornings without can take the boy by the third (UntilEveningDeathTests); Benny never goes.
                h.assertTrue(UntilEveningBoxTests.things(f,LowryPeople.BENNY)>0,"the third has its shares");
                boolean odile=!LowryDeaths.gone(b,LowryPeople.ODILE);
                h.assertTrue(UntilEveningBoxTests.held(p)>had==odile,"the reader's share as Odile is ("+(odile?"living":"gone")+"): "+had+" to "+UntilEveningBoxTests.held(p));})
            .thenSucceed();
    }

    /** {@code n} crackers of this run put in the reader's camp's box, by way of the reader's hands. */
    static void topUp(LiteraryTests.Fixture f,ServerPlayer p,int n){
        UntilEveningTradeTests.lend(f,p,LowryThings.food(LowryThings.Food.CRACKERS,n));
        var inv=p.getInventory();var box=(net.minecraft.world.SimpleContainer)LowryBox.box(f.base(P));
        for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(LowryThings.Food.CRACKERS.item())&&LowryThings.lent(s)){box.addItem(s.copy());inv.setItem(i,net.minecraft.world.item.ItemStack.EMPTY);}}
    }

    /** Each other camp eats from its own box every morning after the one that filled it: Corliss's six eat twelve on day 7. */
    @GameTest(template="empty",batch="until_evening_theft_eat",timeoutTicks=4000)
    public static void theOtherCampsEat(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"eat")
            .thenExecute(()->{
                UntilEveningBoxTests.toDayFour(f);h.assertTrue(count(f,CORLISS)==40,"forty on day 4");
                UntilEvening.dawnNow(f.level(P),f.base(P));
                h.assertTrue(count(f,CORLISS)==40-12,"twelve eaten on day 7: "+count(f,CORLISS));})
            .thenSucceed();
    }

    // ------------------------------------------------------------------------------------------------ the final review of part 5
    /** A reader seen taking from Corliss's box who logs out with it open keeps none of it: the box is closed before they are saved. */
    @GameTest(template="empty",batch="until_evening_theft_logout",timeoutTicks=4000)
    public static void aSeenThiefWhoLogsOutKeepsNothing(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"logout")
            .thenExecute(()->UntilEveningBoxTests.toDayFour(f))
            .thenExecute(()->{
                var p=c[0];atCorliss(f,p);UntilEveningBoxTests.turn(f,p,-1);int had=UntilEveningBoxTests.held(p);
                h.assertTrue(open(f,p,CORLISS)&&p.containerMenu!=p.inventoryMenu,"opened unseen");
                UntilEveningBoxTests.turn(f,p,LowryPeople.RUDD);UntilEveningBoxTests.takeOut(p,3);
                h.assertTrue(UntilEveningBoxTests.held(p)==had+3,"three taken, Rudd looking");
                UntilEvening.loggedOut(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(p));
                h.assertTrue(p.containerMenu==p.inventoryMenu,"the box closed at the logout");
                h.assertTrue(UntilEveningBoxTests.held(p)==had,"none of it kept: "+had+" to "+UntilEveningBoxTests.held(p));
                h.assertTrue(count(f,CORLISS)==40,"all of it back: "+count(f,CORLISS));
                h.assertTrue(f.own(p,P).getInt("Caught")==1,"caught");})
            .thenSucceed();
    }

    /** On day 19 there is no night to be held down until: a reader caught is beaten, and gets up. */
    @GameTest(template="empty",batch="until_evening_theft_last_day",timeoutTicks=4000)
    public static void caughtOnDayNineteenIsNotHeldDown(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"lastday")
            .thenExecute(()->{UntilEveningBoxTests.toDayFour(f);UntilEvening.toDay(f.level(P),f.base(P),UntilEvening.LAST);})
            .thenIdle(2)
            .thenExecute(()->{
                var p=c[0];sees(h,f,p,LowryPeople.CORLISS_C);h.assertTrue(open(f,p,CORLISS),"the hand taken");
                h.assertTrue(f.own(p,P).getInt("Caught")==1,"caught");
                h.assertFalse(p.isSleeping()||LowryBox.down(f.base(P),p.getUUID()),"not held down");})
            .thenSucceed();
    }

    /** A fellow reader looking on sees the theft, and it is recorded as seen; but only one of the other camps catches a reader, so they
     * are not beaten, and keep what they took. */
    @GameTest(template="empty",batch="until_evening_theft_fellow",timeoutTicks=4000)
    public static void aFellowReaderOnlySees(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"fellow")
            .thenExecute(()->UntilEveningBoxTests.toDayFour(f))
            .thenExecute(()->{
                var p=c[0];var q=c[1];atCorliss(f,p);UntilEveningBoxTests.turn(f,p,-1);
                if(q.isSleeping())q.stopSleeping();q.teleportTo(f.level(P),p.getX()-4,p.getY(),p.getZ(),java.util.Set.of(),-90,0);
                h.assertTrue(LowryPeople.seenBy(f.level(P),f.base(P),p)==-2,"the fellow reader sees");
                h.assertTrue(open(f,p,CORLISS)&&p.containerMenu!=p.inventoryMenu,"opened");
                UntilEveningBoxTests.takeOut(p,2);p.closeContainer();
                var own=f.own(p,P);
                h.assertTrue(own.getCompound("Stole").getInt(CORLISS.name())==2,"two stolen");
                h.assertTrue(own.getInt("SeenTaking")==1,"seen taking: "+own.getInt("SeenTaking"));
                h.assertFalse(own.contains("Caught"),"not caught");
                h.assertTrue(count(f,CORLISS)==38,"kept: "+count(f,CORLISS));
                h.assertFalse(p.isSleeping()||LowryBox.down(f.base(P),p.getUUID()),"up");})
            .thenSucceed();
    }

    /** By night, from day 4, each other camp keeps a sentry by its box: a watcher who goes to Sumner Falls's box is caught at it. */
    @GameTest(template="empty",batch="until_evening_theft_sentry",timeoutTicks=4000)
    public static void theirSentryByNight(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var sumner=LowryPeople.Camp.SUMNER_FALLS;
        UntilEveningPeopleTests.inside(h,f,c,"sentry")
            .thenExecute(()->UntilEveningBoxTests.toDayFour(f))
            .thenExecute(()->UntilEveningWatchTests.evening(f,3))
            .thenIdle(2)
            .thenExecute(()->{if(c[0].isSleeping())c[0].stopSleeping();h.assertTrue(UntilEveningWatchTests.use(f,c[0],UntilEveningWatchTests.endChair(f)),"on watch");})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.night(f.base(P)),"the night"))
            .thenExecute(()->{
                var p=c[0];var at=cell(f,sumner);int before=count(f,sumner);
                p.teleportTo(f.level(P),at.getX()+1.5,at.getY(),at.getZ()+.5,java.util.Set.of(),90,30);
                h.assertTrue(open(f,p,sumner),"the hand taken");
                h.assertTrue(p.containerMenu==p.inventoryMenu,"nothing opened");
                h.assertTrue(f.own(p,P).getInt("Caught")==1,"caught by their sentry");
                h.assertTrue(count(f,sumner)==before,"nothing gone");})
            .thenSucceed();
    }

    /** A new ride forgets the old stay's quarters, trades, cards, thefts and nights, as it forgets its talk. */
    @GameTest(template="empty",batch="until_evening_theft_new_ride",timeoutTicks=4000)
    public static void aNewRideForgetsTheOldStay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        String[] keys={"Calls","CalledD3","Traded","Offered","CardsD2","LostAtCards","Stole","Caught","Gone","Beating","SawRoAtBox","TookMore","TookFrom","Fed","SeenTaking"};
        UntilEveningPeopleTests.inside(h,f,c,"newstay")
            .thenExecute(()->{
                var own=new net.minecraft.nbt.CompoundTag();own.putLong("LowryRun",-7);own.putInt("Visit",3);
                for(var k:keys)own.putInt(k,1);
                UntilEvening.arrive(c[0],f.base(P),own);
                for(var k:keys)h.assertFalse(own.contains(k),"forgotten: "+k);
                h.assertTrue(own.getInt("Visit")==3,"what is not the stay's is kept");})
            .thenSucceed();
    }
}
