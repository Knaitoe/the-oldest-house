package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.777, Until Evening, part 7 (docs/UNTIL_EVENING_0_4_777.md): day 19. At its dawn the quiet camp is gone, the poor camp is down to
 * Lyle, the staff door is shut with smoke under it, and behind it the break room holds what the fed camp has been doing, never named.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningLastTests {
    private UntilEveningLastTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_last_quiet") public static void quiet(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_poor") public static void poor(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_door") public static void door(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_behind") public static void behind(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_taken") public static void taken(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_stand") public static void stand(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_one") public static void one(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_ro_down") public static void roDown(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_benny_down") public static void bennyDown(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_table") public static void table(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_plate") public static void plate(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_plate_table") public static void plateTable(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_plate_eat") public static void plateEat(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_plate_hand") public static void plateHand(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_plate_burn") public static void plateBurn(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_plate_down") public static void plateDown(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_plate_stale") public static void plateStale(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_doors") public static void doors(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_last_coach") public static void coach(ServerLevel l){UntilEveningTests.close();}

    /** The stay on day 17, and then the dawn into day 19. */
    static GameTestSequence onNineteen(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String name){
        return UntilEveningStaffTests.onDay(h,f,c,name,6).thenExecute(()->{UntilEvening.dawnNow(f.level(P),f.base(P));h.assertTrue(UntilEvening.day(f.base(P))==7,"day 19");}).thenIdle(2);
    }
    static int stage(LiteraryTests.Fixture f,BlockPos at){return LowryBlock.stage(f.level(P).getBlockState(f.base(P).offset(at)));}

    /** At the dawn into day 19 the quiet camp is gone (Ada dead of her sickness on day 17), and their bin is cold while the reader's camp's burns. */
    @GameTest(template="empty",batch="until_evening_last_quiet",timeoutTicks=4000)
    public static void theQuietCampIsGone(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onNineteen(h,f,c,"quiet")
            .thenExecute(()->{
                var b=f.base(P);
                // 0.4.794: the last of them killed, the one who would not go (LowryGannett).
                for(int w:new int[]{LowryPeople.GANNETT_A,LowryPeople.GANNETT_C,LowryPeople.GANNETT_D})
                    h.assertTrue(LowryDeaths.gone(b,w)&&LowryDeaths.cause(b,w)==(w==LowryPeople.GANNETT_D?LowryDeaths.KILLED:LowryDeaths.TAKEN)&&LowryDeaths.diedOn(b,w)==7,"gone: "+w);
                // 0.4.791: Ada died of her sickness on day 17, before the night they were taken.
                h.assertTrue(LowryDeaths.gone(b,LowryPeople.ADA)&&LowryDeaths.cause(b,LowryPeople.ADA)==LowryDeaths.SICK&&LowryDeaths.diedOn(b,LowryPeople.ADA)==6,"Ada on day 17");
                h.assertTrue(stage(f,UntilEveningFireTests.BINS[3])==0,"their bin cold");
                h.assertTrue(stage(f,UntilEveningFireTests.BINS[0])==1,"ours lit");})
            .thenSucceed();
    }

    /** Gil and Marnie, living on day 17, are gone at the dawn into day 19; Lyle is left in his seat. */
    @GameTest(template="empty",batch="until_evening_last_poor",timeoutTicks=4000)
    public static void thePoorCampIsLyle(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"poor",6)
            .thenExecute(()->{
                var b=f.base(P);h.assertFalse(LowryDeaths.gone(b,LowryPeople.GIL)||LowryDeaths.gone(b,LowryPeople.MARNIE),"living on day 17");
                UntilEvening.dawnNow(f.level(P),b);
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.GIL)==LowryDeaths.TAKEN,"Gil taken");
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.MARNIE)==LowryDeaths.CUT,"Marnie down the cut");
                h.assertFalse(LowryDeaths.gone(b,LowryPeople.LYLE),"Lyle left");})
            .thenIdle(20)
            .thenExecute(()->{var lyle=LowryPeople.find(f.level(P),f.base(P),LowryPeople.LYLE);h.assertTrue(lyle!=null,"Lyle in his seat");})
            .thenSucceed();
    }

    /** On day 19 the staff door is shut fast to the waiting room, and opens from inside. */
    @GameTest(template="empty",batch="until_evening_last_door",timeoutTicks=4000)
    public static void theDoorShutAndSmoking(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onNineteen(h,f,c,"door")
            .thenIdle(30)
            .thenExecute(()->{
                var p=c[0];h.assertFalse(UntilEveningStaffTests.open(f),"shut");
                UntilEveningStaffTests.byTheDoor(f,p);
                h.assertTrue(UntilEveningStaffTests.handOnDoor(f,p)&&!UntilEveningStaffTests.open(f),"shut fast");
                h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.SHUT_FAST),"told so");
                UntilEveningStaffTests.inside(f,p);
                h.assertTrue(UntilEveningStaffTests.handOnDoor(f,p)&&UntilEveningStaffTests.open(f),"open from inside");})
            .thenWaitUntil(()->h.assertFalse(UntilEveningStaffTests.open(f),"shut again"))
            .thenSucceed();
    }

    /** Behind the door on day 19: the grill, the stockpot, the coats and shoes, and the couch made up as a bed. */
    @GameTest(template="empty",batch="until_evening_last_behind",timeoutTicks=4000)
    public static void behindTheDoor(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onNineteen(h,f,c,"behind")
            .thenExecute(()->{
                var p=c[0];var b=f.base(P);UntilEveningStaffTests.inside(f,p);
                h.assertTrue(stage(f,LowrySite.COUCH)==1,"the couch made up");
                record Fit(BlockPos at,String line){}
                for(var fit:new Fit[]{new Fit(LowrySite.GRILL,LowryTexts.GRILL),new Fit(LowrySite.STOCKPOT,LowryTexts.STOCKPOT),
                        new Fit(LowrySite.COAT_PILE,LowryTexts.COAT_PILE),new Fit(LowrySite.COUCH,LowryTexts.COUCH_BED)}){
                    h.assertTrue(UntilEveningStaffTests.use(f,p,b.offset(fit.at())),"a hand on "+fit.line());
                    h.assertTrue(UntilEveningQuartersTests.told(p).contains(fit.line()),"told: "+fit.line());
                }})
            .thenSucceed();
    }

    /** Day 19, a little before Rudd comes out. */
    static void nearlyRudd(LiteraryTests.Fixture f){UntilEvening.skip(f.level(P),f.base(P),LowryLast.RUDD_OUT-40);}
    /** A reader standing in front of Lyle's seat, between him and the aisle. */
    static void byLyle(LiteraryTests.Fixture f,ServerPlayer p,double dx){UntilEveningStaffTests.at(f,p,7.3+dx,-172.6);}

    /** Nobody stands in front of Lyle: Rudd comes out for him, and Lyle goes with them through the staff door, taken; Ro lives. */
    @GameTest(template="empty",batch="until_evening_last_taken",timeoutTicks=6000)
    public static void lyleTakenWithoutAStand(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        var t=new long[2];
        onNineteen(h,f,c,"taken")
            .thenExecute(()->{UntilEveningStaffTests.byTheDoor(f,c[0]);nearlyRudd(f);t[0]=f.level(P).getGameTime();})
            // He walks there, through the door and round the rows, well within the step's limit.
            .thenWaitUntil(()->{var rudd=LowryPeople.find(f.level(P),f.base(P),LowryPeople.RUDD);var b=f.base(P);
                h.assertTrue(rudd!=null&&rudd.position().distanceTo(new net.minecraft.world.phys.Vec3(b.getX()+7.3,b.getY(),b.getZ()-171.2))<.5,"Rudd before Lyle");})
            .thenExecute(()->h.assertTrue(f.level(P).getGameTime()-t[0]<800,"walked there: "+(f.level(P).getGameTime()-t[0])))
            .thenWaitUntil(()->h.assertTrue(LowryLast.stand(f.base(P))==2,"no stand"))
            .thenExecute(()->t[1]=f.level(P).getGameTime())
            .thenExecute(()->{var rudd=LowryPeople.find(f.level(P),f.base(P),LowryPeople.RUDD);h.assertTrue(rudd!=null&&rudd.saidWithin(LowryTexts.RUDD_LYLE,400),"come on, son");})
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.LYLE),"Lyle gone"))
            .thenExecute(()->h.assertTrue(f.level(P).getGameTime()-t[1]<800,"walked back: "+(f.level(P).getGameTime()-t[1])))
            .thenIdle(5)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.LYLE)==LowryDeaths.TAKEN,"taken");
                h.assertFalse(LowryDeaths.gone(b,LowryPeople.RO),"Ro lives");
                h.assertFalse(UntilEveningStaffTests.open(f),"the door shut behind them");
                h.assertTrue(f.own(c[0],P).getInt("StoodLyle")==0,"never stood");})
            .thenSucceed();
    }

    /** A reader stands in front of Lyle as Rudd reaches him: they are beaten down, Ro is taken in Lyle's place, and Lyle sits back down. */
    @GameTest(template="empty",batch="until_evening_last_stand",timeoutTicks=6000)
    public static void theStandCostsRo(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        var t=new long[1];
        onNineteen(h,f,c,"stand")
            .thenExecute(()->{byLyle(f,c[0],0);nearlyRudd(f);})
            .thenWaitUntil(()->h.assertTrue(LowryLast.stand(f.base(P))==1,"a stand"))
            .thenExecute(()->{h.assertTrue(f.own(c[0],P).getInt("StoodLyle")==1,"stood");t[0]=f.level(P).getGameTime();})
            .thenWaitUntil(()->h.assertTrue(c[0].isSleeping(),"beaten down across their chair"))
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.RO),"Ro gone"))
            // Ro walks over, is beaten down, and is walked back, each step well within its limit.
            .thenExecute(()->h.assertTrue(f.level(P).getGameTime()-t[0]<1200,"walked: "+(f.level(P).getGameTime()-t[0])))
            .thenIdle(20)
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(LowryDeaths.cause(b,LowryPeople.RO)==LowryDeaths.TAKEN,"Ro taken");
                h.assertFalse(LowryDeaths.gone(b,LowryPeople.LYLE),"Lyle left");
                h.assertTrue(UntilEveningPeopleTests.placed(f,LowryPeople.LYLE),"in his seat");
                h.assertTrue(LowryLast.stand(b)==1,"still a stand");})
            .thenSucceed();
    }

    /** Beaten down that morning by a reader's own hands: on the floor where they fell, and so they stay. */
    private static void beatenDown(GameTestHelper h,LiteraryTests.Fixture f,int who){
        var b=f.base(P);var a=LowryPeople.find(f.level(P),b,who);
        h.assertTrue(LowryBeat.downed(b,who)&&!LowryDeaths.gone(b,who)&&a!=null&&a.gesture()==LowryPeople.DOWN&&UntilEveningPeopleTests.placed(f,who),
            "on the floor where they fell: "+who+", down "+LowryBeat.downed(b,who)+", gone "+LowryDeaths.gone(b,who)+(a==null?", not there":", gesture "+a.gesture()+" at "+a.position().subtract(b.getX(),b.getY(),b.getZ())));
    }
    /** From when {@code from} says so: the first time they are not on the floor where they fell. */
    private static String[] gotUp(GameTestHelper h,LiteraryTests.Fixture f,int who,boolean[] from){
        var up=new String[1];
        h.onEachTick(()->{if(from[0]&&up[0]==null)try{beatenDown(h,f,who);}catch(GameTestAssertException x){up[0]=x.getMessage();}});return up;
    }
    /** 0.4.826: Ro lies beaten down when a reader stands for Lyle. He walked over to be beaten down again; now Rudd takes one who is on their feet. */
    @GameTest(template="empty",batch="until_evening_last_ro_down",timeoutTicks=8000)
    public static void roIsNotGotUpOffTheFloorForRudd(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int ro=LowryPeople.RO;var from=new boolean[1];var up=gotUp(h,f,ro,from);
        var s=onNineteen(h,f,c,"ro_down").thenExecute(()->{UntilEveningCarryTests.allStrong(f.base(P));var at=LowryBeat.fellAt(ro).at();UntilEveningStaffTests.at(f,c[0],at.x+1,at.z);});
        UntilEveningBlowsTests.blows(s,f,c,ro,LowryBlows.DOWN_AT)
            .thenExecute(()->{beatenDown(h,f,ro);from[0]=true;byLyle(f,c[0],0);nearlyRudd(f);})
            .thenWaitUntil(()->h.assertTrue(LowryLast.stand(f.base(P))==1,"a stand"))
            .thenWaitUntil(()->h.assertTrue(LowryLast.settled(f.base(P)),"the stand settled"))
            .thenExecute(()->{var b=f.base(P);
                h.assertTrue(up[0]==null,"Ro was got up: "+up[0]);
                h.assertTrue(LowryDeaths.gone(b,LowryPeople.TRAN)!=LowryDeaths.gone(b,LowryPeople.ODILE),"one of the two women in his place");
                h.assertFalse(LowryDeaths.gone(b,LowryPeople.LYLE),"Lyle left");})
            .thenSucceed();
    }
    /** Two readers, one in front of Lyle: one stand is enough; the other reader stood for nothing and is left alone. */
    @GameTest(template="empty",batch="until_evening_last_one",timeoutTicks=6000)
    public static void oneStandIsEnough(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[2];
        UntilEveningPeopleTests.insideAll(h,f,c,"one")
            .thenExecute(()->{var l=f.level(P);var b=f.base(P);UntilEvening.toDay(l,b,6);UntilEvening.dawnNow(l,b);})
            .thenIdle(2)
            .thenExecute(()->{byLyle(f,c[0],0);UntilEveningStaffTests.byTheDoor(f,c[1]);nearlyRudd(f);})
            .thenWaitUntil(()->h.assertTrue(LowryLast.stand(f.base(P))==1,"a stand"))
            .thenExecute(()->{h.assertTrue(f.own(c[1],P).getInt("StoodLyle")==0&&!c[1].isSleeping(),"the other neither stood nor was beaten");})
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.RO),"Ro gone"))
            .thenExecute(()->h.assertFalse(LowryDeaths.gone(f.base(P),LowryPeople.LYLE),"Lyle saved"))
            .thenSucceed();
    }

    /** A reader at Rudd's table, out of the break room, stands in front of Lyle and saves him. */
    @GameTest(template="empty",batch="until_evening_last_table",timeoutTicks=6000)
    public static void theTableCanStand(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"table",5)
            .thenWaitUntil(()->h.assertTrue(LowryBox.box(f.base(P))!=null&&LowryBox.box(f.base(P),LowryPeople.Camp.CORLISS)!=null,"the boxes"))
            .thenExecute(()->{var p=c[0];var l=f.level(P);var b=f.base(P);UntilEveningStaffTests.tookMore(f,p);
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.RUDD);h.assertTrue(Talk.choose(p,"Bring the box"),"brought");Talk.close(p);
                UntilEvening.toDay(l,b,6);UntilEvening.dawnNow(l,b);})
            .thenIdle(2)
            .thenExecute(()->{h.assertTrue(LowryStaff.atTable(f.base(P),c[0].getUUID()),"at the table");byLyle(f,c[0],0);nearlyRudd(f);})
            .thenWaitUntil(()->h.assertTrue(LowryLast.stand(f.base(P))==1,"a stand"))
            .thenWaitUntil(()->h.assertTrue(LowryDeaths.gone(f.base(P),LowryPeople.RO),"Ro gone"))
            .thenExecute(()->h.assertFalse(LowryDeaths.gone(f.base(P),LowryPeople.LYLE),"Lyle saved"))
            .thenSucceed();
    }

    /** Day 19 with the stand settled (nobody stood), and Benny by Ashby's bin. */
    static GameTestSequence bennyAtTheBin(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String name){
        return onNineteen(h,f,c,name)
            .thenExecute(()->{UntilEveningStaffTests.byTheDoor(f,c[0]);nearlyRudd(f);})
            .thenWaitUntil(()->h.assertTrue(LowryLast.settled(f.base(P)),"the stand settled"))
            .thenWaitUntil(()->h.assertTrue(LowryLast.bennyAtBin(f.base(P)),"Benny by the bin"));
    }
    static int plates(ServerPlayer p){int n=0;var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(LowryLast.plate(inv.getItem(i)))n+=inv.getItem(i).getCount();return n;}
    static ItemStack thePlate(ServerPlayer p){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(LowryLast.plate(inv.getItem(i)))return inv.getItem(i);return ItemStack.EMPTY;}
    static void holdThePlate(ServerPlayer p){
        var s=thePlate(p).copy();var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(LowryLast.plate(inv.getItem(i)))inv.setItem(i,ItemStack.EMPTY);
        // What was in the hand (the ticket) is kept, moved to a free slot of the inventory's rows.
        var was=p.getMainHandItem();if(!was.isEmpty())for(int i=9;i<36;i++)if(inv.getItem(i).isEmpty()){inv.setItem(i,was.copy());break;}
        p.setItemInHand(InteractionHand.MAIN_HAND,s);
    }

    /** After the stand, Benny brings a reader a plate from the bin fire and says it is Walt: one plate, not lent, once. */
    @GameTest(template="empty",batch="until_evening_last_plate",timeoutTicks=8000)
    public static void bennyBringsThePlate(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        bennyAtTheBin(h,f,c,"plate")
            .thenExecute(()->{
                var p=c[0];var benny=UntilEveningPeopleTests.talkTo(f,p,LowryPeople.BENNY);
                h.assertTrue(plates(p)==1&&!LowryThings.lent(thePlate(p)),"one plate, the reader's own");
                h.assertTrue(f.own(p,P).getInt("Plate")==1,"recorded");
                h.assertTrue(benny.saidWithin(LowryTexts.PLATE,20),"it's Walt");
                benny=UntilEveningPeopleTests.talkTo(f,p,LowryPeople.BENNY);
                h.assertTrue(plates(p)==1&&benny.saidWithin(LowryTexts.PLATE_HAD,20),"that one's yours");})
            .thenSucceed();
    }

    /** 0.4.826: Benny beaten down that morning got up with the plates and walked to the bin. He stays where he fell, and the plate is had from him there. */
    @GameTest(template="empty",batch="until_evening_last_benny_down",timeoutTicks=8000)
    public static void bennyBeatenDownGivesThePlateFromTheFloor(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int benny=LowryPeople.BENNY;var from=new boolean[1];var up=gotUp(h,f,benny,from);
        var s=onNineteen(h,f,c,"benny_down").thenExecute(()->{UntilEveningCarryTests.allStrong(f.base(P));var at=LowryBeat.fellAt(benny).at();UntilEveningStaffTests.at(f,c[0],at.x+1,at.z);});
        UntilEveningBlowsTests.blows(s,f,c,benny,LowryBlows.DOWN_AT)
            .thenExecute(()->{beatenDown(h,f,benny);from[0]=true;UntilEveningStaffTests.byTheDoor(f,c[0]);nearlyRudd(f);})
            .thenWaitUntil(()->h.assertTrue(LowryLast.settled(f.base(P)),"the stand settled"))
            .thenWaitUntil(()->h.assertTrue(LowryLast.bennyAtBin(f.base(P)),"the plates are out"))
            .thenIdle(40)
            .thenExecute(()->{
                h.assertTrue(up[0]==null,"Benny got up: "+up[0]);
                var p=c[0];var a=UntilEveningPeopleTests.talkTo(f,p,benny);
                h.assertTrue(plates(p)==1&&f.own(p,P).getInt("Plate")==1&&a.saidWithin(LowryTexts.PLATE,20),"it's Walt, from the floor: "+plates(p));
                beatenDown(h,f,benny);})
            .thenSucceed();
    }

    /** A reader at Rudd's table is told they have eaten, and gets no plate. */
    @GameTest(template="empty",batch="until_evening_last_plate_table",timeoutTicks=8000)
    public static void noPlateAtTheTable(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningStaffTests.onDay(h,f,c,"plate_table",5)
            .thenWaitUntil(()->h.assertTrue(LowryBox.box(f.base(P))!=null&&LowryBox.box(f.base(P),LowryPeople.Camp.CORLISS)!=null,"the boxes"))
            .thenExecute(()->{var p=c[0];var l=f.level(P);var b=f.base(P);UntilEveningStaffTests.tookMore(f,p);
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.RUDD);h.assertTrue(Talk.choose(p,"Bring the box"),"brought");Talk.close(p);
                UntilEvening.toDay(l,b,6);UntilEvening.dawnNow(l,b);})
            .thenIdle(2)
            .thenExecute(()->{UntilEveningStaffTests.byTheDoor(f,c[0]);nearlyRudd(f);})
            .thenWaitUntil(()->h.assertTrue(LowryLast.bennyAtBin(f.base(P)),"Benny by the bin"))
            .thenExecute(()->{var p=c[0];var benny=UntilEveningPeopleTests.talkTo(f,p,LowryPeople.BENNY);
                h.assertTrue(plates(p)==0&&benny.saidWithin(LowryTexts.PLATE_TABLE,20),"you've eaten");})
            .thenSucceed();
    }

    /** The plate eaten: the gauge full, recorded, the plate gone. */
    @GameTest(template="empty",batch="until_evening_last_plate_eat",timeoutTicks=8000)
    public static void eatingThePlate(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        bennyAtTheBin(h,f,c,"plate_eat")
            .thenExecute(()->{
                var p=c[0];UntilEveningPeopleTests.talkTo(f,p,LowryPeople.BENNY);holdThePlate(p);
                var s=p.getMainHandItem();var was=s.copy();var left=s.finishUsingItem(f.level(P),p);p.setItemInHand(InteractionHand.MAIN_HAND,left);
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish(p,was,0,left));})
            .thenIdle(2)
            .thenExecute(()->{var p=c[0];
                h.assertTrue(LowryHunger.gauge(p)==LowryHunger.MAX,"fed full: "+LowryHunger.gauge(p));
                h.assertTrue(f.own(p,P).getInt("AtePlate")==1,"recorded");
                h.assertTrue(plates(p)==0,"gone");})
            .thenSucceed();
    }

    /** The plate held out to Odile: she takes it and eats; it is gone from the reader, and recorded by who. */
    @GameTest(template="empty",batch="until_evening_last_plate_hand",timeoutTicks=8000)
    public static void handingItOn(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        bennyAtTheBin(h,f,c,"plate_hand")
            .thenExecute(()->{
                var p=c[0];UntilEveningPeopleTests.talkTo(f,p,LowryPeople.BENNY);holdThePlate(p);
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.ODILE);
                h.assertTrue(plates(p)==0,"handed on");
                h.assertTrue(f.own(p,P).getInt("PlateGiven")==LowryPeople.ODILE+1,"to Odile: "+f.own(p,P).getInt("PlateGiven"));
                h.assertTrue(LowryBox.need(f.base(P),LowryPeople.ODILE)==LowryHunger.MAX,"she ate");})
            .thenSucceed();
    }

    /** The plate burned on the reader's camp's bin. */
    @GameTest(template="empty",batch="until_evening_last_plate_burn",timeoutTicks=8000)
    public static void burningThePlate(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        bennyAtTheBin(h,f,c,"plate_burn")
            .thenExecute(()->{
                var p=c[0];UntilEveningPeopleTests.talkTo(f,p,LowryPeople.BENNY);holdThePlate(p);
                h.assertTrue(UntilEveningStaffTests.use(f,p,UntilEveningFireTests.ours(f)),"burned");
                h.assertTrue(plates(p)==0&&f.own(p,P).getCompound("Burned").getInt("plate")==1,"recorded");})
            .thenSucceed();
    }

    /** The plate set down: recorded once; picked up and set down again, not again. */
    @GameTest(template="empty",batch="until_evening_last_plate_down",timeoutTicks=8000)
    public static void settingItDown(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        bennyAtTheBin(h,f,c,"plate_down")
            .thenExecute(()->{
                var p=c[0];UntilEveningPeopleTests.talkTo(f,p,LowryPeople.BENNY);holdThePlate(p);
                var e=p.drop(p.getMainHandItem().copy(),true);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                h.assertTrue(e!=null&&f.own(p,P).getInt("PlateDown")==1,"set down");
                p.setItemInHand(InteractionHand.MAIN_HAND,e.getItem().copy());e.discard();
                var again=p.drop(p.getMainHandItem().copy(),true);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                h.assertTrue(again!=null&&f.own(p,P).getInt("PlateDown")==1,"once");})
            .thenSucceed();
    }

    /** DOORS_AFTER after Benny reaches the bin: the loudspeaker says the bay doors are open; all four are up, every ceiling light is lit,
     * and the staff door stands open for good. */
    @GameTest(template="empty",batch="until_evening_last_doors",timeoutTicks=14000)
    public static void theDoorsOpen(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        bennyAtTheBin(h,f,c,"doors")
            .thenExecute(()->{h.assertFalse(LowryLast.doorsOpen(f.base(P)),"not yet");h.assertFalse(UntilEveningStaffTests.open(f),"the staff door shut");})
            .thenWaitUntil(()->h.assertTrue(LowryLast.doorsOpen(f.base(P)),"the doors"))
            .thenIdle(25)
            .thenExecute(()->{
                var p=c[0];var l=f.level(P);var b=f.base(P);
                h.assertTrue(UntilEveningDaysTests.kept(p,"Lowry Transfer, day 19",LowryTexts.SPEAKER_WHO,LowryTexts.DOORS)==1,"the voice");
                for(var d:LowrySite.BAY_DOORS)for(int x=0;x<3;x++)h.assertTrue(l.getBlockState(b.offset(d).offset(x,0,0)).isAir(),"up: "+d);
                for(var at:LowrySite.LIGHTS)h.assertTrue(stage(f,at)==0,"lit: "+at);
                h.assertTrue(UntilEveningStaffTests.open(f),"the staff door open");
                UntilEveningStaffTests.byTheDoor(f,p);
                h.assertTrue(UntilEveningStaffTests.handOnDoor(f,p)&&UntilEveningStaffTests.open(f),"a hand does nothing");})
            .thenIdle(120)
            .thenExecute(()->h.assertTrue(UntilEveningStaffTests.open(f),"open for good, past when it would shut"))
            .thenSucceed();
    }

    /** At the doors coach B stands with its front door open and the driver at the wheel, who asks for the ticket; the ride as sent
     * says the doors are open. */
    @GameTest(template="empty",batch="until_evening_last_coach",timeoutTicks=14000)
    public static void theCoachIsRunning(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        bennyAtTheBin(h,f,c,"coach")
            .thenExecute(()->h.assertFalse(UntilEvening.ride(f.base(P),c[0]).doors(),"not yet sent"))
            .thenWaitUntil(()->h.assertTrue(LowryLast.doorsOpen(f.base(P)),"the doors"))
            .thenIdle(25)
            .thenExecute(()->{
                var p=c[0];var l=f.level(P);var b=f.base(P);var coach=b.offset(LowrySite.B);
                h.assertTrue(LowryBlock.stage(l.getBlockState(coach.offset(LowryCoach.FRONT_DOOR)))==1,"B's door open");
                var driver=LowryPeople.find(l,b,LowryPeople.DRIVER);
                h.assertTrue(driver!=null&&driver.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(coach.offset(-2,0,-15)))<.6,"at the wheel");
                h.assertTrue(driver.gesture()==LowryPeople.DRIVE,"driving");
                driver=UntilEveningPeopleTests.talkTo(f,p,LowryPeople.DRIVER);
                h.assertTrue(driver.saidWithin(LowryTexts.DRIVER_TICKET,20),"Ticket.");
                h.assertTrue(UntilEvening.ride(b,p).doors(),"sent");})
            .thenSucceed();
    }

    /** A plate brought in another stay counts for nothing in this one: eaten it does not fill, held out nobody takes it, it will not
     * burn, and set down it is not recorded. */
    @GameTest(template="empty",batch="until_evening_last_plate_stale",timeoutTicks=8000)
    public static void aPlateFromAnotherStay(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        bennyAtTheBin(h,f,c,"plate_stale")
            .thenExecute(()->{
                var p=c[0];long other=f.own(p,P).getLong("LowryRun")+1;
                p.getInventory().add(stale(other));holdThePlate(p);
                var s=p.getMainHandItem();var was=s.copy();var left=s.copy().finishUsingItem(f.level(P),p);
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish(p,was,0,left));
                h.assertTrue(f.own(p,P).getInt("AtePlate")==0,"eaten, not recorded");
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.ODILE);
                h.assertTrue(plates(p)==1&&f.own(p,P).getInt("PlateGiven")==0,"nobody takes it: "+f.own(p,P).getInt("PlateGiven"));
                UntilEveningStaffTests.use(f,p,UntilEveningFireTests.ours(f));
                h.assertTrue(plates(p)==1&&f.own(p,P).getCompound("Burned").getInt("plate")==0,"it will not burn");
                var e=p.drop(p.getMainHandItem().copy(),true);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                h.assertTrue(e!=null&&f.own(p,P).getInt("PlateDown")==0,"set down, not recorded");})
            .thenSucceed();
    }
    /** Benny's plate as another stay brought it. */
    static ItemStack stale(long run){
        var s=new ItemStack(LowryRegistry.PLATE.get());
        net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,s,t->t.putLong(LowryLast.PLATE_RUN,run));
        return s;
    }
}
