package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.774, Until Evening, part 4 (docs/UNTIL_EVENING_0_4_774.md): the reader's own food bar is the gauge at Lowry Transfer. Taken over at
 * the bay, it falls each day, rises only by what the terminal holds, never kills, and is put back exactly as it was when they leave.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningHungerTests {
    private UntilEveningHungerTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_hunger_taken_over") public static void takenOver(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_hunger_outside_food") public static void outsideFood(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_hunger_terminal_food") public static void terminalFood(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_hunger_falls") public static void falls(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_hunger_never_kills") public static void neverKills(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_hunger_put_back") public static void putBack(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_hunger_died") public static void died(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_hunger_logged_in") public static void loggedIn(ServerLevel l){UntilEveningTests.close();}

    /** A reader made with this food bar, sent in and ridden to the bay with B's door open. The bar is the one they stepped onto the coach
     * with. */
    static GameTestSequence hungryAtBay(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String name,int food,float saturation,float exhaustion){
        var l=f.level(P);
        return h.startSequence().thenExecute(()->{f.build(P);f.chunks.hold(l,UntilEveningTests.box(f));})
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"Lowry is resident"))
            .thenExecute(()->{
                var p=NativeTestPlayers.survival(h,name);var d=p.getFoodData();d.setFoodLevel(food);d.setSaturation(saturation);d.setExhaustion(exhaustion);
                f.players.add(p);f.arrive(p,P);UntilEveningTests.noted(f,p);c[0]=p;})
            .thenWaitUntil(()->h.assertTrue(UntilEvening.leg(f.base(P))==LowryRide.Leg.TO_KIOSK,"the ride begins"))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryRide.TO_KIOSK_TICKS))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.leg(f.base(P))==LowryRide.Leg.AT_KIOSK,"at the kiosk"))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryRide.KIOSK_MIN_TICKS))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.leg(f.base(P))==LowryRide.Leg.TO_LOWRY,"on to Lowry"))
            .thenExecute(()->UntilEvening.skip(l,f.base(P),LowryRide.TO_LOWRY_TICKS))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.leg(f.base(P))==LowryRide.Leg.AT_BAY&&UntilEveningTests.frontOpen(l,f.base(P).offset(LowrySite.B)),"in the bay"));
    }
    /** The rest of the way in: stepped down, inside the waiting room, and the bay doors down. */
    static GameTestSequence in(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,GameTestSequence s){
        var l=f.level(P);
        return s.thenExecute(()->UntilEveningTests.stepDown(f,c[0]))
            .thenWaitUntil(()->h.assertTrue(UntilEvening.locked(c[0]),"stepped down"))
            .thenExecute(()->{var in=LowrySite.INSIDE_BAY_DOOR;var b=f.base(P);c[0].teleportTo(l,b.getX()+in.getX()+.5,b.getY()+in.getY(),b.getZ()+in.getZ()+.5,java.util.Set.of(),0,0);})
            .thenWaitUntil(()->{var b=f.base(P);for(var d:LowrySite.BAY_DOORS)h.assertTrue(LowryBlock.stage(l.getBlockState(b.offset(d)))==1,"bay door down: "+d);});
    }
    static int food(ServerPlayer p){return p.getFoodData().getFoodLevel();}

    /** At the bay the reader's own bar becomes the stay's gauge: what it read then, with nothing to spare. */
    @GameTest(template="empty",batch="until_evening_hunger_taken_over",timeoutTicks=4000)
    public static void theBarIsTakenOverAtTheBay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        in(h,f,c,hungryAtBay(h,f,c,"takenover",17,5,0))
            .thenIdle(2)
            .thenExecute(()->{
                h.assertTrue(LowryHunger.gauge(c[0])==17,"the gauge is the bar at the bay: "+LowryHunger.gauge(c[0]));
                h.assertTrue(food(c[0])==17&&c[0].getFoodData().getSaturationLevel()==0,"the bar reads 17 with nothing to spare: "+food(c[0])+", "+c[0].getFoodData().getSaturationLevel());})
            .thenSucceed();
    }

    /** Food carried in from outside can be eaten, and does nothing. */
    @GameTest(template="empty",batch="until_evening_hunger_outside_food",timeoutTicks=4000)
    public static void outsideFoodDoesNothing(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"outsidefood")
            .thenExecute(()->{LowryHunger.gauge(c[0],12);c[0].eat(f.level(P),new ItemStack(Items.BREAD));})
            .thenIdle(2)
            .thenExecute(()->h.assertTrue(food(c[0])==12&&LowryHunger.gauge(c[0])==12,"the bread did nothing: "+food(c[0])))
            .thenSucceed();
    }

    /** What the terminal holds feeds: its nutrition onto the gauge, and the bar with it. */
    @GameTest(template="empty",batch="until_evening_hunger_terminal_food",timeoutTicks=4000)
    public static void terminalFoodFeeds(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningPeopleTests.inside(h,f,c,"terminalfood")
            .thenExecute(()->{
                LowryHunger.gauge(c[0],12);
                var own=f.own(c[0],P);var bar=LowryThings.bought(LowryThings.Purchase.CANDY);
                net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,bar,t->t.putLong(LowryThings.LENT,own.getLong("LowryRun")));
                LowryHunger.ate(c[0],bar);
                var other=LowryThings.bought(LowryThings.Purchase.CANDY);
                net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,other,t->t.putLong(LowryThings.LENT,own.getLong("LowryRun")-1));
                LowryHunger.ate(c[0],other);})
            .thenIdle(2)
            .thenExecute(()->h.assertTrue(LowryHunger.gauge(c[0])==14&&food(c[0])==14,"the candy bar fed 2, and another ride's fed nothing: "+LowryHunger.gauge(c[0])+", "+food(c[0])))
            .thenSucceed();
    }

    /** The bar falls a set amount each day, charged as the reader wakes, and never below nothing. */
    @GameTest(template="empty",batch="until_evening_hunger_falls",timeoutTicks=4000)
    public static void theBarFallsEachDay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var l=f.level(P);
        UntilEveningPeopleTests.inside(h,f,c,"falls")
            .thenExecute(()->{LowryHunger.gauge(c[0],12);UntilEvening.dawnNow(l,f.base(P));})
            .thenIdle(2)
            .thenExecute(()->{
                h.assertTrue(UntilEvening.day(f.base(P))==1&&LowryHunger.gauge(c[0])==12-LowryHunger.FALL&&food(c[0])==12-LowryHunger.FALL,"a day's fall: "+LowryHunger.gauge(c[0]));
                UntilEvening.dawnNow(l,f.base(P));UntilEvening.dawnNow(l,f.base(P));UntilEvening.dawnNow(l,f.base(P));})
            .thenIdle(2)
            .thenExecute(()->h.assertTrue(UntilEvening.day(f.base(P))==4&&LowryHunger.gauge(c[0])==0&&food(c[0])==0,"never below nothing: "+LowryHunger.gauge(c[0])))
            .thenSucceed();
    }

    /** At nothing the reader is not hurt by hunger; they walk slowly. */
    @GameTest(template="empty",batch="until_evening_hunger_never_kills",timeoutTicks=4000)
    public static void itNeverKills(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var health=new float[1];
        UntilEveningPeopleTests.inside(h,f,c,"neverkills")
            .thenExecute(()->LowryHunger.gauge(c[0],0))
            .thenIdle(2)
            .thenExecute(()->{health[0]=c[0].getHealth();c[0].invulnerableTime=0;c[0].hurt(c[0].damageSources().starve(),2);})
            .thenExecute(()->{
                h.assertTrue(c[0].getHealth()==health[0],"not hurt by hunger: "+health[0]+" to "+c[0].getHealth());
                h.assertTrue(LowryHunger.faint(c[0]),"slow at nothing");})
            .thenSucceed();
    }

    /** Leaving, the reader's bar is put back exactly as it was when they stepped onto the coach. */
    @GameTest(template="empty",batch="until_evening_hunger_put_back",timeoutTicks=4000)
    public static void leavingPutsTheBarBack(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        in(h,f,c,hungryAtBay(h,f,c,"putback",17,5,1.5F))
            .thenExecute(()->LowryHunger.gauge(c[0],0))
            .thenIdle(2)
            .thenExecute(()->{h.assertTrue(food(c[0])==0&&LowryHunger.faint(c[0]),"at nothing inside");f.leave(c[0]);})
            .thenWaitUntil(()->{
                var d=c[0].getFoodData();
                h.assertTrue(d.getFoodLevel()==17&&d.getSaturationLevel()==5&&Math.abs(d.getExhaustionLevel()-1.5F)<1e-4,"put back: "+d.getFoodLevel()+", "+d.getSaturationLevel()+", "+d.getExhaustionLevel());
                h.assertFalse(f.own(c[0],P).contains("LowryFood"),"the snapshot is spent");
                h.assertFalse(LowryHunger.faint(c[0]),"not slow outside");})
            .thenSucceed();
    }

    static void putBack(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){
        var d=p.getFoodData();
        h.assertTrue(d.getFoodLevel()==17&&d.getSaturationLevel()==5&&Math.abs(d.getExhaustionLevel()-1.5F)<1e-4,"put back: "+d.getFoodLevel()+", "+d.getSaturationLevel()+", "+d.getExhaustionLevel());
        h.assertFalse(f.own(p,P).contains("LowryFood"),"the snapshot is spent");
    }

    /** A reader who dies in the place has their bar put back as they come back to life (the final review of part 4). */
    @GameTest(template="empty",batch="until_evening_hunger_died",timeoutTicks=4000)
    public static void dyingPutsTheBarBack(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        in(h,f,c,hungryAtBay(h,f,c,"died",17,5,1.5F))
            .thenExecute(()->LowryHunger.gauge(c[0],0))
            .thenIdle(2)
            .thenExecute(()->{
                var p=c[0];p.invulnerableTime=0;p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);h.assertFalse(p.isAlive(),"dead");
                var fresh=p.server.getPlayerList().respawn(p,false,net.minecraft.world.entity.Entity.RemovalReason.KILLED);fresh.connection.player=fresh;
                f.players.remove(p);f.players.add(fresh);c[0]=fresh;})
            .thenWaitUntil(()->putBack(h,f,c[0]))
            .thenSucceed();
    }

    /** A reader who logs out in the place and back in, as across a restart, still has their bar put back when they leave: their own record
     * says it is held (the final review of part 4). */
    @GameTest(template="empty",batch="until_evening_hunger_logged_in",timeoutTicks=4000)
    public static void loggingBackInThenLeavingPutsTheBarBack(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var id=new java.util.UUID[1];
        in(h,f,c,hungryAtBay(h,f,c,"relog",17,5,1.5F))
            .thenExecute(()->LowryHunger.gauge(c[0],0))
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];id[0]=p.getUUID();f.players.remove(p);NativeTestPlayers.remove(p);})
            .thenIdle(5)
            .thenExecute(()->{var back=NativeTestPlayers.survival(h,"relog",id[0]);f.players.add(back);f.arrive(back,P);c[0]=back;})
            .thenIdle(5)
            .thenExecute(()->{h.assertTrue(c[0].getFoodData().getFoodLevel()==0,"still the stay's gauge inside: "+c[0].getFoodData().getFoodLevel());f.leave(c[0]);})
            .thenWaitUntil(()->putBack(h,f,c[0]))
            .thenSucceed();
    }

    /** What the machines held: crackers, peanuts, candy bars and soda, each named plainly, nourishing as it should, in stacks of sixteen,
     * drawn, and the soda drunk. Lent in a run, each is the terminal's food. */
    @GameTest(template="empty",batch="until_evening_hunger_foods",timeoutTicks=200)
    public static void theTerminalsFood(GameTestHelper h){
        String[] names={"Crackers","Peanuts","Candy bar","Soda"},ids={"crackers","nuts","candy","soda"};int[] nourish={2,1,2,1};
        var kinds=LowryThings.Food.values();h.assertTrue(kinds.length==4,"four kinds");
        for(int i=0;i<kinds.length;i++){
            var s=LowryThings.food(kinds[i],3);
            h.assertTrue(s.getCount()==3&&s.getHoverName().getString().equals(names[i]),"named "+names[i]+": "+s.getHoverName().getString());
            var name=s.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME);h.assertTrue(name!=null&&!name.getStyle().isItalic(),"plainly");
            var food=s.get(net.minecraft.core.component.DataComponents.FOOD);h.assertTrue(food!=null&&food.nutrition()==nourish[i],names[i]+" nourishes "+nourish[i]);
            h.assertTrue(s.getMaxStackSize()==16,names[i]+" in stacks of sixteen: "+s.getMaxStackSize());
            h.assertTrue(UntilEveningHungerTests.class.getResource("/assets/the_oldest_house/textures/item/lowry_"+ids[i]+".png")!=null,"drawn: "+ids[i]);
            net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,s,t->t.putLong(LowryThings.LENT,5));
            h.assertTrue(LowryHunger.terminalFood(s,5)&&!LowryHunger.terminalFood(s,6),names[i]+" is the terminal's food in its own run");
        }
        h.assertTrue(LowryThings.food(LowryThings.Food.SODA,1).getUseAnimation()==net.minecraft.world.item.UseAnim.DRINK,"the soda is drunk");
        h.succeed();
    }
}
