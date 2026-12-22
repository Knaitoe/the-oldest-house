package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.DoorBlock;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.776, Until Evening, part 6 (docs/UNTIL_EVENING_0_4_776.md): the staff door opens by its key, which hangs inside the ticket window
 * until day 10, and always from inside; it shuts behind whoever goes through, but never on anyone. Behind it the break room and the office
 * have what they have. From day 14 it is broken in, and the fed camp keeps the rooms.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningStaffTests {
    private UntilEveningStaffTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_staff_key") public static void key(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_staff_locked") public static void locked(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_staff_shuts") public static void shuts(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_staff_never") public static void never(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_staff_rooms") public static void rooms(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_staff_broken") public static void broken(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_staff_honest") public static void honest(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_staff_table") public static void table(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_staff_once") public static void once(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_staff_away") public static void away(ServerLevel l){UntilEveningTests.close();}
    @AfterBatch(batch="until_evening_staff_struck") public static void struckAfter(ServerLevel l){UntilEveningTests.close();}

    /** Rudd's name as the panel shows it before his lines. */
    private static final String RUDD=LowryTexts.NAMES[LowryPeople.RUDD]+": ";
    static BlockPos door(LiteraryTests.Fixture f){return f.base(P).offset(LowrySite.STAFF_DOOR);}
    static boolean open(LiteraryTests.Fixture f){var s=f.level(P).getBlockState(door(f));return s.hasProperty(DoorBlock.OPEN)&&s.getValue(DoorBlock.OPEN);}
    static boolean use(LiteraryTests.Fixture f,ServerPlayer p,BlockPos at){return UntilEvening.use(p,at,f.level(P).getBlockState(at));}
    static boolean handOnDoor(LiteraryTests.Fixture f,ServerPlayer p){return use(f,p,door(f));}
    static boolean shutter(LiteraryTests.Fixture f,ServerPlayer p){return use(f,p,f.base(P).offset(LowrySite.SHUTTER));}
    static void at(LiteraryTests.Fixture f,ServerPlayer p,double x,double z){if(p.isSleeping())p.stopSleeping();var b=f.base(P);p.teleportTo(f.level(P),b.getX()+x,b.getY(),b.getZ()+z,java.util.Set.of(),90,0);}
    /** In the waiting room, by the staff door; in the break room. */
    static void byTheDoor(LiteraryTests.Fixture f,ServerPlayer p){at(f,p,-13.5,-166.5);}
    static void inside(LiteraryTests.Fixture f,ServerPlayer p){at(f,p,-19.5,-166.5);}
    static int lent(ServerPlayer p,Item item){return UntilEveningTradeTests.count(p,item);}
    static void drop(ServerPlayer p,Item item){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(item))inv.setItem(i,net.minecraft.world.item.ItemStack.EMPTY);}
    static GameTestSequence onDay(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer[] c,String name,int day){
        return UntilEveningPeopleTests.inside(h,f,c,name).thenExecute(()->UntilEvening.toDay(f.level(P),f.base(P),day)).thenIdle(2);
    }
    /** The reader's own record of having taken more than their share. */
    static void tookMore(LiteraryTests.Fixture f,ServerPlayer p){var own=f.own(p,P);own.putInt("TookMore",1);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);}
    /** The reader with the key, in the waiting room by the door. */
    static void withKey(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer p){
        h.assertTrue(shutter(f,p)&&lent(p,LowryRegistry.KEY.get())==1,"the key");byTheDoor(f,p);
    }

    /** On day 2 a hand on the ticket window's shutter finds the key on its hook, once. */
    @GameTest(template="empty",batch="until_evening_staff_key",timeoutTicks=4000)
    public static void theKeyOnTheHook(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onDay(h,f,c,"key",1)
            .thenExecute(()->{
                var p=c[0];h.assertTrue(shutter(f,p),"the hand taken");
                h.assertTrue(lent(p,LowryRegistry.KEY.get())==1,"a lent key");
                h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.KEY),"told of it");
                h.assertTrue(shutter(f,p)&&lent(p,LowryRegistry.KEY.get())==1,"no second key");})
            .thenSucceed();
    }

    /** On day 4 the staff door is locked to a hand without the key, and opens to one with it. */
    @GameTest(template="empty",batch="until_evening_staff_locked",timeoutTicks=4000)
    public static void lockedWithoutIt(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onDay(h,f,c,"locked",2)
            .thenExecute(()->{
                var p=c[0];byTheDoor(f,p);
                h.assertTrue(handOnDoor(f,p),"the hand taken");
                h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.LOCKED),"locked");
                h.assertFalse(open(f),"shut");
                withKey(h,f,p);h.assertTrue(handOnDoor(f,p)&&open(f),"open with the key");})
            .thenSucceed();
    }

    /** Through the door, it shuts behind the reader; from inside it opens without the key. */
    @GameTest(template="empty",batch="until_evening_staff_shuts",timeoutTicks=4000)
    public static void itShutsBehindYou(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onDay(h,f,c,"shuts",2)
            .thenExecute(()->{var p=c[0];withKey(h,f,p);h.assertTrue(handOnDoor(f,p)&&open(f),"open");inside(f,p);})
            .thenExecuteAfter(80,()->{
                var p=c[0];h.assertFalse(open(f),"shut behind them");
                drop(p,LowryRegistry.KEY.get());h.assertTrue(handOnDoor(f,p)&&open(f),"opens from inside, without the key");})
            .thenSucceed();
    }

    /** A reader standing in the doorway keeps it open. */
    @GameTest(template="empty",batch="until_evening_staff_never",timeoutTicks=4000)
    public static void neverOnAnyone(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onDay(h,f,c,"never",2)
            .thenExecute(()->{var p=c[0];withKey(h,f,p);h.assertTrue(handOnDoor(f,p)&&open(f),"open");at(f,p,-15.5,-166.5);})
            .thenExecuteAfter(200,()->h.assertTrue(open(f),"still open on the reader in the doorway"))
            .thenSucceed();
    }

    /** The rooms' fittings: the shelf lends a paperback, the map is taken once, and the rest have their lines. */
    @GameTest(template="empty",batch="until_evening_staff_rooms",timeoutTicks=4000)
    public static void theRooms(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onDay(h,f,c,"rooms",2)
            .thenExecute(()->{
                var p=c[0];var b=f.base(P);inside(f,p);
                h.assertTrue(use(f,p,b.offset(-25,0,-170))&&lent(p,LowryRegistry.PAPERBACK.get())==1,"a paperback from the shelf");
                h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.SHELF),"the shelf's line");
                h.assertTrue(use(f,p,b.offset(-26,1,-177))&&lent(p,LowryRegistry.ROUTE_MAP.get())==1,"the route map");
                h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.MAP),"the map's line");
                h.assertTrue(use(f,p,b.offset(-26,1,-177))&&lent(p,LowryRegistry.ROUTE_MAP.get())==1,"only once");
                h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.MAP_GONE),"the frame's mark");
                h.assertTrue(use(f,p,b.offset(LowrySite.SOURCE))&&UntilEveningQuartersTests.told(p).contains(LowryTexts.LISTS),"the lists");
                h.assertTrue(use(f,p,b.offset(LowrySite.SOURCE.east()))&&UntilEveningQuartersTests.told(p).contains(LowryTexts.MIC),"the microphone");
                h.assertTrue(use(f,p,b.offset(-18,0,-170))&&UntilEveningQuartersTests.told(p).contains(LowryTexts.KETTLE),"the kettle");
                h.assertTrue(use(f,p,b.offset(-26,0,-168))&&UntilEveningQuartersTests.told(p).contains(LowryTexts.LOCKERS),"the lockers");})
            .thenSucceed();
    }

    /** At the dawn into day 14 the door is broken in: open for good, a hand does nothing, and Rudd is at the kettle. */
    @GameTest(template="empty",batch="until_evening_staff_broken",timeoutTicks=4000)
    public static void brokenInOnFourteen(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onDay(h,f,c,"broken",4)
            .thenExecute(()->UntilEvening.dawnNow(f.level(P),f.base(P)))
            .thenIdle(2)
            .thenExecute(()->{
                var p=c[0];var b=f.base(P);h.assertTrue(UntilEvening.day(b)==5,"day 14");
                h.assertTrue(open(f),"broken in");
                byTheDoor(f,p);h.assertTrue(handOnDoor(f,p)&&open(f),"a hand does nothing");
                h.assertFalse(UntilEveningQuartersTests.told(p).contains(LowryTexts.LOCKED),"not locked");
                var rudd=LowryPeople.find(f.level(P),b,LowryPeople.RUDD);
                h.assertTrue(rudd!=null&&rudd.position().distanceToSqr(new net.minecraft.world.phys.Vec3(b.getX()-18.5,b.getY(),b.getZ()-168.5))<.04,"Rudd at the kettle: "+(rudd==null?"none":rudd.position()));})
            .thenExecuteAfter(100,()->h.assertTrue(open(f),"still open"))
            .thenSucceed();
    }

    /** On day 14 a reader who never took more than their share hears Rudd's day line, and no offer. */
    @GameTest(template="empty",batch="until_evening_staff_honest",timeoutTicks=4000)
    public static void noTableForTheHonest(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onDay(h,f,c,"honest",5)
            .thenExecute(()->{
                var p=c[0];var rudd=UntilEveningPeopleTests.talkTo(f,p,LowryPeople.RUDD);
                h.assertFalse(Talk.replies(p).contains("Bring the box"),"no offer: "+Talk.replies(p));
                h.assertTrue(rudd.saidWithin(UntilEveningWordsTests.nth(LowryWords.pool(LowryPeople.RUDD,LowryWords.Stretch.HUNGER,"general"),0),20),"his own line: "+rudd.lastSaid());})
            .thenSucceed();
    }

    /** A reader who took more than their share brings the camp's box to Rudd's table: what it held goes into Corliss's, and from the next
     * dawn they wake in the break room, fed, and the camp sets out no share for them. */
    @GameTest(template="empty",batch="until_evening_staff_table",timeoutTicks=4000)
    public static void theTable(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];var held=new int[2];
        onDay(h,f,c,"table",5)
            .thenWaitUntil(()->h.assertTrue(LowryBox.box(f.base(P))!=null&&LowryBox.box(f.base(P),LowryPeople.Camp.CORLISS)!=null,"the boxes"))
            .thenExecute(()->{
                var p=c[0];var b=f.base(P);tookMore(f,p);
                held[0]=LowryBox.count(LowryBox.box(b));held[1]=LowryBox.count(LowryBox.box(b,LowryPeople.Camp.CORLISS));
                var rudd=UntilEveningPeopleTests.talkTo(f,p,LowryPeople.RUDD);
                h.assertTrue(Talk.replies(p).contains("Bring the box")&&Talk.replies(p).contains("No"),"the offer: "+Talk.replies(p));
                // The final review of part 6: the offer is the reader's own, out of the others' hearing.
                h.assertTrue(Talk.lines(p).contains(RUDD+LowryTexts.TABLE)&&!rudd.saidWithin(LowryTexts.TABLE,20),"the offer, not aloud: "+Talk.lines(p));
                h.assertTrue(Talk.choose(p,"Bring the box"),"brought");
                h.assertTrue(LowryBox.count(LowryBox.box(b))==0,"the camp's box empty");
                h.assertTrue(LowryBox.count(LowryBox.box(b,LowryPeople.Camp.CORLISS))==held[0]+held[1],"Corliss's holds it: "+held[0]+"+"+held[1]+" to "+LowryBox.count(LowryBox.box(b,LowryPeople.Camp.CORLISS)));
                h.assertTrue(f.own(p,P).getInt("Table")==5&&LowryStaff.atTable(b,p.getUUID()),"at the table");
                h.assertTrue(Talk.lines(p).contains(RUDD+LowryTexts.TABLE_WELCOME)&&!rudd.saidWithin(LowryTexts.TABLE_WELCOME,20),"welcome in, not aloud");
                Talk.close(p);UntilEveningTheftTests.topUp(f,p,12);
                UntilEveningQuartersTests.told(p);
                UntilEvening.dawnNow(f.level(P),b);LowryRation.setOut(f.level(P),b);})
            .thenIdle(2)
            .thenExecute(()->{
                var p=c[0];var b=f.base(P);
                h.assertTrue(p.position().distanceTo(new net.minecraft.world.phys.Vec3(b.getX()-23.5,b.getY(),b.getZ()-164.5))<.5,"in the break room: "+p.position());
                h.assertTrue(LowryHunger.gauge(p)==LowryHunger.MAX,"fed full: "+LowryHunger.gauge(p));
                var told=UntilEveningQuartersTests.told(p);
                h.assertTrue(told.contains(LowryTexts.FED),"the plate");h.assertFalse(told.contains(LowryTexts.SHARE),"no share");
                h.assertTrue(UntilEveningTradeTests.count(p,LowryThings.Food.CRACKERS.item())==0,"nothing in hand");
                h.assertTrue(f.own(p,P).getInt("AteAtTable")==1,"ate at the table");
                h.assertFalse(LowryBox.share(b,LowryPeople.BENNY).isEmpty(),"the camp's shares set out");})
            .thenSucceed();
    }

    /** Rudd's offer is made once: after "No", a hand on him again hears no offer. */
    @GameTest(template="empty",batch="until_evening_staff_once",timeoutTicks=4000)
    public static void onlyOnce(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onDay(h,f,c,"once",5)
            .thenExecute(()->{
                var p=c[0];tookMore(f,p);
                var rudd=UntilEveningPeopleTests.talkTo(f,p,LowryPeople.RUDD);
                h.assertTrue(Talk.choose(p,"No"),"no: "+Talk.replies(p));
                h.assertTrue(Talk.lines(p).contains(RUDD+LowryTexts.TABLE_NO)&&!rudd.saidWithin(LowryTexts.TABLE_NO,20)&&f.own(p,P).getBoolean("TableRefused"),"suit yourself, not aloud");
                Talk.close(p);UntilEveningPeopleTests.talkTo(f,p,LowryPeople.RUDD);
                h.assertFalse(Talk.replies(p).contains("Bring the box"),"no second offer: "+Talk.replies(p));})
            .thenSucceed();
    }

    /** The final review of part 6: a reader at the table who was away while the camp slept wakes at the table when they come back, fed,
     * as they would have at the dawn. */
    @GameTest(template="empty",batch="until_evening_staff_away",timeoutTicks=4000)
    public static void theTableAfterAway(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        onDay(h,f,c,"away",5)
            .thenWaitUntil(()->h.assertTrue(LowryBox.box(f.base(P))!=null&&LowryBox.box(f.base(P),LowryPeople.Camp.CORLISS)!=null,"the boxes"))
            .thenExecute(()->{
                var p=c[0];var b=f.base(P);tookMore(f,p);
                UntilEveningPeopleTests.talkTo(f,p,LowryPeople.RUDD);h.assertTrue(Talk.choose(p,"Bring the box"),"brought");Talk.close(p);
                // Away over a dawn: the reader's own day is behind the stay's when they come back.
                var own=f.own(p,P);own.putInt("LowryDay",4);UntilEveningQuartersTests.told(p);
                UntilEvening.arrive(p,b,own);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);})
            .thenIdle(2)
            .thenExecute(()->{
                var p=c[0];var b=f.base(P);
                h.assertTrue(p.position().distanceTo(new net.minecraft.world.phys.Vec3(b.getX()-23.5,b.getY(),b.getZ()-164.5))<.5,"wakes at the table: "+p.position());
                h.assertTrue(LowryHunger.gauge(p)==LowryHunger.MAX,"fed full: "+LowryHunger.gauge(p));
                h.assertTrue(f.own(p,P).getInt("AteAtTable")==1,"ate at the table");
                h.assertTrue(UntilEveningQuartersTests.told(p).contains(LowryTexts.FED),"told so");})
            .thenSucceed();
    }

    /** 0.4.826: from day 14, one of the two of Corliss's crowd who sit in the break room, beaten down there, goes down there; beaten to
     * death, the body lies there. */
    @GameTest(template="empty",batch="until_evening_staff_struck",timeoutTicks=4000)
    public static void struckInTheBreakRoom(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];int who=LowryPeople.CORLISS_A;var sat=new net.minecraft.world.phys.Vec3[1];
        // Cope is steps away, and has the reader on the floor between the blows: they are gone on with as soon as he lets them up.
        onDay(h,f,c,"staffstruck",5)
            .thenWaitUntil(()->h.assertTrue(UntilEveningPeopleTests.placed(f,who),"in the break room"))
            .thenExecute(()->{sat[0]=LowryPeople.find(f.level(P),f.base(P),who).position();inside(f,c[0]);LowryHunger.gauge(c[0],16);})
            .thenWaitUntil(()->{UntilEveningBlowsTests.blow(f,c[0],who);h.assertTrue(LowryBlows.down(f.base(P),who),"beaten down");})
            .thenIdle(2)
            .thenExecute(()->{var a=LowryPeople.find(f.level(P),f.base(P),who);
                h.assertTrue(a!=null&&a.gesture()==LowryPeople.DOWN&&a.position().distanceTo(sat[0])<3,"beaten down, still sitting there: "+(a==null?"gone":"gesture "+a.gesture()+", "+a.position().distanceTo(sat[0])+" from the seat"));})
            .thenWaitUntil(()->{UntilEveningBlowsTests.blow(f,c[0],who);h.assertTrue(LowryDeaths.cause(f.base(P),who)==LowryDeaths.STRUCK,"beaten to death");})
            .thenExecute(()->{var a=LowryPeople.find(f.level(P),f.base(P),who);
                h.assertTrue(a!=null&&a.gesture()==LowryPeople.FLOOR&&a.position().distanceTo(sat[0])<3,"the body: "+(a==null?"gone":"gesture "+a.gesture()+", "+a.position().distanceTo(sat[0])+" from the seat"));})
            .thenSucceed();
    }
}
