package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.794, Until Evening, the camp, part 5 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-5.md): the afternoon meal.
 * A body in the back room the stage allows is cut, cooked at the camp's bin and eaten by those whose temperament lets them; each reader is
 * offered a piece by name, to eat or set down; a body feeds the camp three afternoons.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningMealTests {
    private UntilEveningMealTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_meal_leave") public static void leaveAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_meal_watched") public static void watchedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_meal_none") public static void noneAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_meal_walt") public static void waltAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_meal_boy") public static void boyAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_meal_offered") public static void offeredAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_meal_refused") public static void refusedAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_meal_three") public static void threeAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_meal_tran") public static void tranAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_meal_beaten_down") public static void beatenDownAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_meal_bin") public static void binAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_meal_snow") public static void snowAfter(ServerLevel l){UntilEveningTests.close();}

    /** Day 10 at {@code stage}, Odile dead with her leave given and lying in the back room, the morning's ration counted as set. */
    static GameTestSequence odileInTheBackRoom(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String prefix,int stage){
        return UntilEveningStealTests.day10(h,f,c,prefix,stage)
            .thenExecute(()->{var b=f.base(P);LowryRation.done(b);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);
                LowryCarry.leave(b,LowryPeople.ODILE,LowryCarry.GIVEN);LowryScenes.lay(b,LowryPeople.ODILE,LowryScenes.WASHROOM);})
            .thenIdle(25);
    }
    /** How many of this stay's meat a reader carries, cut from {@code who}. */
    static int meat(ServerPlayer p,int who){
        int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(LowryMeal.meat(s)&&LowryMeal.of(s)==who&&LowryThings.lent(s))n+=s.getCount();}return n;
    }
    static ItemStack firstMeat(ServerPlayer p){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(LowryMeal.meat(inv.getItem(i)))return inv.getItem(i);return ItemStack.EMPTY;}

    /** With her leave, at stage 3: Odile is cut, there is blood on the floor, and Benny and Ro eat; Walt will not. */
    @GameTest(template="empty",batch="until_evening_meal_leave",timeoutTicks=6000)
    public static void cutWithLeave(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        odileInTheBackRoom(h,f,c,"mealleave",3)
            .thenExecute(()->{var b=f.base(P);for(int w:new int[]{LowryPeople.WALT,LowryPeople.BENNY,LowryPeople.RO})UntilEveningCarryTests.strong(b,w,10);
                h.assertTrue(LowryMeal.body(b)==LowryPeople.ODILE,"Odile is the body: "+LowryMeal.body(b));
                h.assertTrue(LowryMeal.cutter(b)==LowryPeople.BENNY,"Benny cuts: "+LowryMeal.cutter(b));
                LowryMeal.now(b);})
            .thenWaitUntil(()->h.assertFalse(LowryMeal.underWay(f.base(P)),"the meal over"))
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryScenes.wasCut(b,LowryPeople.ODILE),"Odile cut");h.assertTrue(LowryScenes.bloodCount(b)>0,"blood on the floor");
                h.assertTrue(LowryMeal.used(b,LowryPeople.ODILE)==1,"one afternoon of her");
                h.assertTrue(LowryBox.need(b,LowryPeople.BENNY)==10+LowryMeal.MEAT,"Benny ate: "+LowryBox.need(b,LowryPeople.BENNY));
                h.assertTrue(LowryBox.need(b,LowryPeople.RO)==10+LowryMeal.MEAT,"Ro ate: "+LowryBox.need(b,LowryPeople.RO));
                h.assertTrue(LowryBox.need(b,LowryPeople.WALT)<=10,"Walt would not: "+LowryBox.need(b,LowryPeople.WALT));})
            .thenSucceed();
    }

    /** Watched: Benny kneels at her with the box cutter, then cooks at the camp's bin. */
    @GameTest(template="empty",batch="until_evening_meal_watched",timeoutTicks=6000)
    public static void watchedTheCutting(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        odileInTheBackRoom(h,f,c,"mealwatched",3)
            .thenExecute(()->{var b=f.base(P);var benny=UntilEveningWatchTests.actor(f,LowryPeople.BENNY);
                UntilEveningWatchTests.lookAt(f,c[0],benny.position().subtract(b.getX(),b.getY(),b.getZ()));LowryMeal.now(b);
                h.assertTrue(LowryMeal.underWay(b),"played out");})
            .thenWaitUntil(()->h.assertTrue(UntilEveningWatchTests.actor(f,LowryPeople.BENNY).gesture()==LowryPeople.KNEEL,"Benny kneels"))
            .thenExecute(()->{var benny=UntilEveningWatchTests.actor(f,LowryPeople.BENNY);var odile=UntilEveningWatchTests.actor(f,LowryPeople.ODILE);
                h.assertTrue(benny.distanceTo(odile)<1.6,"at her: "+benny.distanceTo(odile));
                h.assertTrue(benny.getMainHandItem().is(LowryRegistry.BOX_CUTTER.get()),"the box cutter: "+benny.getMainHandItem());})
            .thenWaitUntil(()->h.assertTrue(UntilEveningWatchTests.actor(f,LowryPeople.BENNY).gesture()==LowryPeople.COOK,"Benny cooks"))
            .thenExecute(()->{var b=f.base(P);var benny=UntilEveningWatchTests.actor(f,LowryPeople.BENNY);
                var bin=net.minecraft.world.phys.Vec3.atBottomCenterOf(b.offset(LowryMeal.BIN));
                h.assertTrue(benny.position().distanceTo(bin)<2,"at the bin: "+benny.position().distanceTo(bin));
                h.assertTrue(benny.getMainHandItem().is(LowryRegistry.MEAT.get()),"raw meat in hand");
                h.assertTrue(LowryBlock.is(f.level(P).getBlockState(b.offset(LowryMeal.BIN)),LowryBlock.Kind.BIN),"the bin stands");})
            .thenSucceed();
    }

    /** At stage 3 a body without leave is not eaten. */
    @GameTest(template="empty",batch="until_evening_meal_none",timeoutTicks=4000)
    public static void noLeaveNoMealAtThree(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        odileInTheBackRoom(h,f,c,"mealnone",3)
            .thenExecute(()->{var b=f.base(P);LowryCarry.leave(b,LowryPeople.ODILE,LowryCarry.NONE);
                h.assertTrue(LowryMeal.body(b)==-1,"no body to eat: "+LowryMeal.body(b));
                LowryMeal.now(b);h.assertFalse(LowryMeal.underWay(b),"no meal");h.assertFalse(LowryScenes.wasCut(b,LowryPeople.ODILE),"not cut");})
            .thenSucceed();
    }

    /** Walt goes to the back room whatever the stage, and is eaten whatever the stage. */
    @GameTest(template="empty",batch="until_evening_meal_walt",timeoutTicks=4000)
    public static void waltAnyStage(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"mealwalt",2)
            .thenExecute(()->{var b=f.base(P);LowryDeaths.fall(b,LowryPeople.WALT,LowryDeaths.SICK);LowryScenes.lay(b,LowryPeople.WALT,LowryScenes.WASHROOM);
                h.assertTrue(LowryMeal.body(b)==LowryPeople.WALT,"Walt: "+LowryMeal.body(b));})
            .thenSucceed();
    }

    /** Nobody eats the boy, at any stage. */
    @GameTest(template="empty",batch="until_evening_meal_boy",timeoutTicks=4000)
    public static void neverTheBoy(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"mealboy",4)
            .thenExecute(()->{var b=f.base(P);LowryDeaths.fall(b,LowryPeople.DANIEL,LowryDeaths.HUNGER);LowryScenes.lay(b,LowryPeople.DANIEL,LowryScenes.WASHROOM);
                h.assertTrue(LowryMeal.body(b)==-1,"never the boy: "+LowryMeal.body(b));})
            .thenSucceed();
    }

    /** The reader is offered a piece of Odile by name; eaten, it fills them and is kept. */
    @GameTest(template="empty",batch="until_evening_meal_offered",timeoutTicks=6000)
    public static void meatOfferedByName(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        odileInTheBackRoom(h,f,c,"mealoffered",3)
            .thenExecute(()->{NativeTestPlayers.messages(c[0]);LowryMeal.now(f.base(P));})
            .thenWaitUntil(()->h.assertFalse(LowryMeal.underWay(f.base(P)),"the meal over"))
            .thenExecute(()->{var p=c[0];h.assertTrue(meat(p,LowryPeople.ODILE)==1,"a piece of Odile: "+meat(p,LowryPeople.ODILE));
                var s=firstMeat(p);h.assertTrue(s.getHoverName().getString().contains("Meat"),"called meat: "+s.getHoverName().getString());
                p.connection.resumeFlushing();var told=NativeTestPlayers.messages(p);h.assertTrue(told.toString().contains(LowryTexts.meatOf("Odile")),"told whose: "+told);
                LowryHunger.gauge(p,6);LowryHunger.ate(p,s);
                h.assertTrue(LowryHunger.gauge(p)==6+LowryMeal.MEAT,"it fills them: "+LowryHunger.gauge(p));
                h.assertTrue((f.own(p,P).getInt("AteOf")>>>LowryPeople.ODILE&1)!=0,"own AteOf");})
            .thenSucceed();
    }

    /** Set down, it is refused, and gone. */
    @GameTest(template="empty",batch="until_evening_meal_refused",timeoutTicks=6000)
    public static void meatRefused(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        odileInTheBackRoom(h,f,c,"mealrefused",3)
            .thenExecute(()->LowryMeal.now(f.base(P)))
            .thenWaitUntil(()->h.assertFalse(LowryMeal.underWay(f.base(P)),"the meal over"))
            .thenExecute(()->{var p=c[0];var l=f.level(P);var inv=p.getInventory();
                for(int i=0;i<inv.getContainerSize();i++)if(LowryMeal.meat(inv.getItem(i))){
                    var dropped=new ItemEntity(l,p.getX(),p.getY(),p.getZ(),inv.getItem(i).copy());inv.setItem(i,ItemStack.EMPTY);
                    var toss=new ItemTossEvent(dropped,p);NeoForge.EVENT_BUS.post(toss);if(!toss.isCanceled())l.addFreshEntity(dropped);break;}
                h.assertTrue(meat(p,LowryPeople.ODILE)==0,"gone from them");
                h.assertTrue((f.own(p,P).getInt("RefusedOf")>>>LowryPeople.ODILE&1)!=0,"own RefusedOf");})
            .thenSucceed();
    }

    /** A body feeds the camp three afternoons; then there is nothing more of it to eat. */
    @GameTest(template="empty",batch="until_evening_meal_three",timeoutTicks=4000)
    public static void aBodyFeedsThreeDays(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        odileInTheBackRoom(h,f,c,"mealthree",3)
            .thenExecute(()->{var b=f.base(P);LowryMeal.used(b,LowryPeople.ODILE,LowryMeal.MEALS-1);
                h.assertTrue(LowryMeal.body(b)==LowryPeople.ODILE,"one more afternoon");
                LowryMeal.used(b,LowryPeople.ODILE,LowryMeal.MEALS);h.assertTrue(LowryMeal.body(b)==-1,"spent");})
            .thenSucceed();
    }

    /** Mrs. Tran eats only to keep feeding the boy, and the boy does as she does. */
    @GameTest(template="empty",batch="until_evening_meal_tran",timeoutTicks=4000)
    public static void tranEatsForTheBoy(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        odileInTheBackRoom(h,f,c,"mealtran",3)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryMeal.eats(b,LowryPeople.TRAN,LowryPeople.ODILE),"Mrs. Tran, the boy alive");
                h.assertTrue(LowryMeal.eats(b,LowryPeople.DANIEL,LowryPeople.ODILE),"the boy, as his mother");
                h.assertFalse(LowryMeal.eats(b,LowryPeople.WALT,LowryPeople.ODILE),"never Walt");
                LowryDeaths.fall(b,LowryPeople.DANIEL,LowryDeaths.HUNGER);
                h.assertFalse(LowryMeal.eats(b,LowryPeople.TRAN,LowryPeople.ODILE),"Mrs. Tran, the boy gone");})
            .thenSucceed();
    }

    /** 0.4.826: Benny, beaten down that day, does not get up to cut: Ro does, and Benny lies where he fell all through it. */
    @GameTest(template="empty",batch="until_evening_meal_beaten_down",timeoutTicks=6000)
    public static void theBeatenDownDoNotCut(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var up=new int[]{-1};
        odileInTheBackRoom(h,f,c,"mealdown",3)
            .thenExecute(()->{var b=f.base(P);UntilEveningCarryTests.allStrong(b);h.assertTrue(LowryBeat.beat(b,LowryPeople.BENNY,new int[]{LowryPeople.RO},false),"beaten");})
            .thenWaitUntil(()->{var b=f.base(P);h.assertTrue(LowryBeat.beatings(b)==0&&LowryBeat.downed(b,LowryPeople.BENNY)&&UntilEveningPeopleTests.placed(f,LowryPeople.BENNY),"Benny down");})
            .thenExecute(()->{var b=f.base(P);UntilEveningWatchTests.lookAt(f,c[0],LowryBeat.fellAt(LowryPeople.BENNY).at());LowryMeal.now(b);h.assertTrue(LowryMeal.underWay(b),"played out");})
            .thenWaitUntil(()->{int g=UntilEveningPickTests.gesture(f,LowryPeople.BENNY);if(g!=LowryPeople.DOWN)up[0]=g;h.assertFalse(LowryMeal.underWay(f.base(P)),"the meal over");})
            .thenExecute(()->{h.assertTrue(up[0]<0,"beaten down, Benny got up to cut: gesture "+up[0]);h.assertTrue(LowryScenes.wasCut(f.base(P),LowryPeople.ODILE),"cut by another");})
            .thenSucceed();
    }

    /** 0.4.826: on day 19, Benny at the bin with the plates, the camp's meal of a reader killed on day 17 leaves him there. */
    @GameTest(template="empty",batch="until_evening_meal_bin",timeoutTicks=16000)
    public static void bennyStaysAtTheBin(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningLastTests.bennyAtTheBin(h,f,c,"mealbin")
            .thenExecute(()->{var b=f.base(P);var l=f.level(P);var benny=UntilEveningWatchTests.actor(f,LowryPeople.BENNY);var at=benny.position();int g=benny.gesture();
                LowryPick.queueEaten(b,"Ann",6,true);h.assertTrue("Ann".equals(LowryMeal.nextReader(b)),"a meal owed");LowryMeal.serveReader(l,b);
                h.assertTrue(LowryMeal.nextReader(b)==null,"the meal eaten");
                h.assertTrue(benny.position().distanceTo(at)<.1&&benny.gesture()==g,"taken from the bin: "+benny.position().distanceTo(at)+" away, gesture "+benny.gesture()+", not "+g);})
            .thenSucceed();
    }

    /** 0.4.826: two readers, one out in the snow: the one inside is handed a piece of Odile, and nothing comes to the one outside. */
    @GameTest(template="empty",batch="until_evening_meal_snow",timeoutTicks=6000)
    public static void noMeatOutInTheSnow(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningEatenTests.day14two(h,f,c,"mealsnow")
            .thenExecute(()->{var b=f.base(P);LowryDeaths.fall(b,LowryPeople.ODILE,LowryDeaths.HUNGER);LowryScenes.lay(b,LowryPeople.ODILE,LowryScenes.WASHROOM);UntilEveningStaffTests.at(f,c[0],-20.5,-195.5);})
            .thenWaitUntil(()->h.assertTrue(LowrySnow.in(f.base(P),c[0].getUUID()),"one of them in the snow"))
            .thenExecute(()->LowryMeal.now(f.base(P)))
            .thenWaitUntil(()->h.assertTrue(meat(c[1],LowryPeople.ODILE)==1,"a piece for the one inside"))
            .thenExecute(()->h.assertTrue(meat(c[0],LowryPeople.ODILE)==0,"a piece in the hands of the one out in the snow"))
            .thenSucceed();
    }
}
