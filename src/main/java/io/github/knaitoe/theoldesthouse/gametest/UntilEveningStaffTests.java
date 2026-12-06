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
}
