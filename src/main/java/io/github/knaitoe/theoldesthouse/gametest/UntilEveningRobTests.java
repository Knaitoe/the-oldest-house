package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.793, Until Evening, the camp, part 4 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-4.md): robbing anyone. What
 * each person carries; a sleeper robbed unseen; one awake, or of another camp, catching the reader at it; a coat from the dead; a coat
 * put on the living, and the cold it keeps off.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningRobTests {
    private UntilEveningRobTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_rob_dozing") public static void dozingAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_rob_awake") public static void awakeAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_rob_camp") public static void campAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_rob_dead") public static void deadAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_rob_living") public static void livingAfter(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_rob_said") public static void saidAfter(ServerLevel l){UntilEveningTests.close();}

    /** How many of a thing lent in this stay a reader carries. */
    static int held(ServerPlayer p,Item item){
        int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i);if(s.is(item)&&LowryThings.lent(s))n+=s.getCount();}return n;
    }
    /** The reader beside someone, everyone turned away, stooping to them. */
    static void stoop(LiteraryTests.Fixture f,ServerPlayer p,int who){
        var l=f.level(P);var a=LowryPeople.find(l,f.base(P),who);if(p.isSleeping())p.stopSleeping();
        p.teleportTo(l,a.getX()+1,a.getY(),a.getZ(),java.util.Set.of(),90,0);UntilEveningBoxTests.turn(f,p,-1);
        p.setShiftKeyDown(true);LiteraryVignettes.talk(p,a);p.setShiftKeyDown(false);
    }
    private static void pocket(GameTestHelper h,int who,ItemStack want){
        var got=LowryPockets.pocket(who);
        h.assertTrue(ItemStack.isSameItem(got,want)&&got.getCount()==want.getCount()||got.isEmpty()&&want.isEmpty(),"pocket of "+who+": "+got);
    }

    /** What each person carries. */
    @GameTest(template="empty",batch="until_evening_rob_pockets")
    public static void pocketsByPerson(GameTestHelper h){
        var coat=LowryThings.keep(LowryThings.Keep.COAT);var smokes=LowryThings.keep(LowryThings.Keep.CIGARETTES);
        pocket(h,LowryPeople.WALT,coat);pocket(h,LowryPeople.ODILE,LowryThings.quarters(2));pocket(h,LowryPeople.BENNY,LowryReading.paperback(LowryReading.CROSSWORDS,LowryReading.BENNY_INSIDE));
        pocket(h,LowryPeople.RO,smokes);pocket(h,LowryPeople.TRAN,LowryThings.quarters(3));pocket(h,LowryPeople.DANIEL,ItemStack.EMPTY);
        pocket(h,LowryPeople.RUDD,smokes);pocket(h,LowryPeople.DENA,LowryThings.quarters(2));pocket(h,LowryPeople.COPE,LowryThings.quarters(4));
        pocket(h,LowryPeople.GIL,LowryThings.quarters(1));pocket(h,LowryPeople.MARNIE,coat);pocket(h,LowryPeople.LYLE,smokes);
        pocket(h,LowryPeople.ADA,LowryThings.keep(LowryThings.Keep.PAPERBACK));
        // 0.4.798: the first of Corliss's crowd carries their camp's paperback (LowryReading).
        pocket(h,LowryPeople.CORLISS_A,LowryReading.paperback(LowryReading.NURSE,LowryReading.CORLISS_INSIDE));
        for(int w=LowryPeople.CORLISS_A+1;w<=LowryPeople.GANNETT_D;w++)pocket(h,w,LowryThings.quarters(1));
        pocket(h,LowryPeople.DRIVER,ItemStack.EMPTY);pocket(h,LowryPeople.CLERK,ItemStack.EMPTY);
        h.succeed();
    }

    /** Walt dozing, nobody looking: his coat is the reader's, and he is robbed once. */
    @GameTest(template="empty",batch="until_evening_rob_dozing",timeoutTicks=4000)
    public static void robbingADozingMan(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var coat=LowryThings.Keep.COAT.item();
        UntilEveningStealTests.day10(h,f,c,"robdozing",2)
            .thenExecute(()->{var b=f.base(P);LowryTheft.lap(b,LowryPeople.WALT,0);LowryPeople.find(f.level(P),b,LowryPeople.WALT).gesture(LowryPeople.DOZE);
                stoop(f,c[0],LowryPeople.WALT);
                // 0.4.798: his letter is in his lap, and is found first (LowryLetter.fromLap); then his coat.
                h.assertTrue(UntilEveningLetterTests.letter(c[0]).is(LowryRegistry.LETTER.get()),"his letter first");
                LowryPeople.find(f.level(P),b,LowryPeople.WALT).gesture(LowryPeople.DOZE);stoop(f,c[0],LowryPeople.WALT);
                h.assertTrue(held(c[0],coat)==1,"a coat: "+held(c[0],coat));
                h.assertTrue(f.own(c[0],P).getCompound("Robbed").getInt("0")==1,"Walt robbed");h.assertFalse(LowryBox.down(b,c[0].getUUID()),"not caught");
                LowryPeople.find(f.level(P),b,LowryPeople.WALT).gesture(LowryPeople.DOZE);stoop(f,c[0],LowryPeople.WALT);
                h.assertTrue(held(c[0],coat)==1,"nothing more: "+held(c[0],coat));})
            .thenSucceed();
    }

    /** Ro awake catches the reader at it: nothing taken, and at stage 2 they are beaten down. */
    @GameTest(template="empty",batch="until_evening_rob_awake",timeoutTicks=4000)
    public static void robbingSomeoneAwake(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"robawake",2)
            .thenExecute(()->{var b=f.base(P);LowryTheft.lap(b,LowryPeople.RO,0);stoop(f,c[0],LowryPeople.RO);
                h.assertTrue(held(c[0],LowryThings.Keep.CIGARETTES.item())==0,"nothing taken");
                h.assertTrue(LowryBox.down(b,c[0].getUUID()),"beaten down");h.assertTrue(f.own(c[0],P).getInt("Punished")==1,"punished");
                h.assertFalse(LowryPockets.robbed(b,LowryPeople.RO),"Ro not robbed");})
            .thenSucceed();
    }

    /** Rudd awake: caught as at his camp's box. */
    @GameTest(template="empty",batch="until_evening_rob_camp",timeoutTicks=4000)
    public static void robbingAnotherCamp(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"robcamp",2)
            .thenExecute(()->{var b=f.base(P);stoop(f,c[0],LowryPeople.RUDD);
                h.assertTrue(held(c[0],LowryThings.Keep.CIGARETTES.item())==0,"nothing taken");
                h.assertTrue(LowryBox.down(b,c[0].getUUID()),"beaten down");h.assertTrue(f.own(c[0],P).getInt("Caught")==1,"caught: "+f.own(c[0],P).getInt("Caught"));})
            .thenSucceed();
    }

    /** Odile dead in her seat: her coat, once. */
    @GameTest(template="empty",batch="until_evening_rob_dead",timeoutTicks=4000)
    public static void aCoatFromTheDead(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var coat=LowryThings.Keep.COAT.item();
        UntilEveningStealTests.day10(h,f,c,"robdead",2)
            .thenExecute(()->LowryDeaths.fall(f.base(P),LowryPeople.ODILE,LowryDeaths.HUNGER))
            .thenIdle(5)
            .thenExecute(()->{stoop(f,c[0],LowryPeople.ODILE);h.assertTrue(held(c[0],coat)==1,"her coat: "+held(c[0],coat));
                h.assertFalse(LowryBox.down(f.base(P),c[0].getUUID()),"taking from the dead is not theft");
                stoop(f,c[0],LowryPeople.ODILE);h.assertTrue(held(c[0],coat)==1,"nothing more: "+held(c[0],coat));})
            .thenSucceed();
    }

    /** A coat put on the boy: his, and a cold quarter costs him half. */
    @GameTest(template="empty",batch="until_evening_rob_living",timeoutTicks=4000)
    public static void aCoatOnTheLiving(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var coat=LowryThings.Keep.COAT.item();
        UntilEveningStealTests.day10(h,f,c,"robliving",2)
            .thenExecute(()->LowryDeaths.fall(f.base(P),LowryPeople.ODILE,LowryDeaths.HUNGER))
            .thenIdle(5)
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);var p=c[0];stoop(f,p,LowryPeople.ODILE);
                var inv=p.getInventory();ItemStack s=ItemStack.EMPTY;
                for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(coat)){s=inv.removeItem(i,1);break;}
                p.setItemInHand(InteractionHand.MAIN_HAND,s);
                var boy=LowryPeople.find(l,b,LowryPeople.DANIEL);p.teleportTo(l,boy.getX()+1,boy.getY(),boy.getZ(),java.util.Set.of(),90,0);
                LiteraryVignettes.talk(p,boy);
                h.assertTrue(LowryPockets.coat(b,LowryPeople.DANIEL),"the boy wears it");h.assertTrue(f.own(p,P).getInt("CoatGiven")==1,"given");
                h.assertTrue(held(p,coat)==0,"the hand empty");h.assertTrue(LowryRegard.of(b,p.getUUID(),LowryPeople.DANIEL)>=LowryCamp.GIVEN,"he thinks the better of them");
                LowryHours.warmth(b,LowryPeople.DANIEL,10);LowryHours.warmth(b,LowryPeople.RO,10);LowryPockets.coldQuarter(l,b);
                h.assertTrue(LowryHours.warmth(b,LowryPeople.DANIEL)==8,"the boy fell by 2: "+LowryHours.warmth(b,LowryPeople.DANIEL));
                h.assertTrue(LowryHours.warmth(b,LowryPeople.RO)==6,"Ro, without, by 4: "+LowryHours.warmth(b,LowryPeople.RO));})
            .thenSucceed();
    }

    /** The cold with a coat and without. */
    @GameTest(template="empty",batch="until_evening_rob_warm")
    public static void warmWithACoat(GameTestHelper h){
        h.assertTrue(LowryCamp.warm(10,false,false,true)==8,"a coat halves the fall");
        h.assertTrue(LowryCamp.warm(10,false,false,false)==6,"without, the whole fall");
        h.assertTrue(LowryCamp.warm(10,true,false,true)==LowryCamp.MAX,"the power on: warm");
        h.assertTrue(LowryCamp.warm(10,false,true,true)==LowryCamp.warm(10,false,true),"by a lit fire as before");
        h.succeed();
    }
    /** 0.4.826: caught with a hand in Marnie's pocket, no box near: the account says that they were caught, and of no box. */
    @GameTest(template="empty",batch="until_evening_rob_said",timeoutTicks=4000)
    public static void theAccountSpeaksOfNoBox(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStealTests.day10(h,f,c,"robsaid",2)
            .thenExecute(()->{var p=c[0];stoop(f,p,LowryPeople.MARNIE);var own=f.own(p,P);h.assertTrue(own.getInt("Caught")==1,"caught: "+own.getInt("Caught"));
                var said=LowryAccount.lines(own);h.assertTrue(said.stream().anyMatch(s->s.toLowerCase(java.util.Locale.ROOT).contains("caught")),"the account has it: "+said);
                h.assertTrue(said.stream().noneMatch(s->s.toLowerCase(java.util.Locale.ROOT).contains("box")),"and speaks of no box: "+said);})
            .thenSucceed();
    }
}
