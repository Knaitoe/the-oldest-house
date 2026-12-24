package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseCalendar;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.830: what waits for a day waits for the next dawn, however the night was ended. "/time set day" takes the world's own count of
 * days back to none, and whatever had been saved with that number waited for as many days as the world had lived (house/HouseCalendar,
 * tools/verify_days.py). Each case takes the clock and the calendar over for its own batch and gives them back.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class DayNumbersTests {
    private DayNumbersTests(){}
    private static final String CALENDAR="the_oldest_house_calendar";
    private static LiteraryTests.Fixture fixture;private static Clock clock;

    private static final class Clock{
        final MinecraftServer s;final long was;final HouseCalendar calendar;
        Clock(GameTestHelper h){s=h.getLevel().getServer();was=s.overworld().getDayTime();calendar=HouseCalendar.get(s);s.overworld().getDataStorage().set(CALENDAR,new HouseCalendar());}
        /** This day of the world's life at this hour, come to in the ordinary way. */
        void at(long day,long hour){s.overworld().setDayTime(day*24000L+hour);HouseCalendar.today(s);}
        /** The host ends the night the usual way. */
        void morning(GameTestHelper h){
            s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(),"time set day");HouseCalendar.today(s);
            h.assertTrue(s.overworld().getDayTime()==1000,"the command puts the world's clock to its first morning: "+s.overworld().getDayTime());
        }
        void close(){s.overworld().getDataStorage().set(CALENDAR,calendar);s.overworld().setDayTime(was);}
    }
    private static Clock begin(GameTestHelper h){if(clock==null)clock=new Clock(h);return clock;}
    private static LiteraryTests.Fixture fixture(GameTestHelper h){if(fixture==null)fixture=new LiteraryTests.Fixture(h);return fixture;}
    private static void done(){if(fixture!=null){fixture.close();fixture=null;}if(clock!=null){clock.close();clock=null;}}

    /** Killed on the sixtieth day, a calf costs its hunter that night and no more. */
    @GameTest(template="empty",batch="days_calf",timeoutTicks=2400)
    public static void theCalfsNightIsOverInTheMorning(GameTestHelper h){
        var t=begin(h);var p=NativeTestPlayers.survival(h,"days_calf");var d=LabyrinthData.get(p.server);
        try{
            var own=LiteraryVignettes.personal(d,p.getUUID(),LabyrinthPlace.ELK_LOT);own.putBoolean(ElkFollows.FOLLOWS,true);own.putInt(ElkFollows.BASE,0);LiteraryVignettes.save(d,p.getUUID(),LabyrinthPlace.ELK_LOT,own);
            t.at(60,9000);h.assertTrue(!ElkFollows.restless(p),"with none killed the night is theirs");
            calf(h,p);h.assertTrue(ElkFollows.restless(p),"a calf killed, and she will come for their night");
            t.at(60,18000);h.assertTrue(ElkFollows.restless(p),"she has it");
            t.morning(h);h.assertTrue(!ElkFollows.restless(p),"and in the morning it is over, though the host ended the night with a command");
            t.at(0,18000);h.assertTrue(!ElkFollows.restless(p),"the night after is theirs again");
            calf(h,p);h.assertTrue(ElkFollows.restless(p),"the next calf costs them the next one");
            t.at(1,10);h.assertTrue(!ElkFollows.restless(p),"and that one ends with an ordinary dawn");
        }finally{NativeTestPlayers.remove(p);}
        h.succeed();
    }
    private static void calf(GameTestHelper h,ServerPlayer p){var c=h.spawn(EntityType.COW,new BlockPos(2,2,2));c.setBaby(true);c.hurt(h.getLevel().damageSources().playerAttack(p),100);h.assertTrue(!c.isAlive(),"the calf is killed");}
    @AfterBatch(batch="days_calf") public static void calfDone(ServerLevel l){done();}

    /** The self-addressed envelope takes its reader home once a day. */
    @GameTest(template="empty",batch="days_envelope",timeoutTicks=2400)
    public static void theEnvelopeGoesAgainTheNextDay(GameTestHelper h){
        var t=begin(h);var f=fixture(h);var p=f.player("days_envelope",LabyrinthPlace.HILL_NURSERY);var manor=HideAndClap.manorRespawn(f.origin);
        p.setItemInHand(InteractionHand.MAIN_HAND,SelfAddressedEnvelopeItem.forReader(p.getUUID()));
        t.at(60,14000);
        h.assertTrue(recalled(f,p,manor),"on the sixtieth day it takes them home");
        h.assertTrue(!recalled(f,p,manor),"once a day");
        t.at(60,23000);h.assertTrue(!recalled(f,p,manor),"and not again that night");
        t.morning(h);h.assertTrue(recalled(f,p,manor),"in the morning it goes again, though the host ended the night with a command");
        h.assertTrue(!recalled(f,p,manor),"once that day too");
        h.succeed();
    }
    /** The envelope used in the manor's hall, some way from its door: whether it took them to it. */
    private static boolean recalled(LiteraryTests.Fixture f,ServerPlayer p,net.minecraft.world.phys.Vec3 manor){
        p.teleportTo(f.in,manor.x+3,manor.y,manor.z,0,0);p.hasChangedDimension();p.getMainHandItem().use(f.in,p,InteractionHand.MAIN_HAND);return p.position().distanceToSqr(manor)<1;
    }
    @AfterBatch(batch="days_envelope") public static void envelopeDone(ServerLevel l){done();}

    /** The thing on the tag comes back three days after it was taken; without a bed of their own the reader finds it in a pocket two days on. */
    @GameTest(template="empty",batch="days_store",timeoutTicks=2400)
    public static void theThingOnTheTagComesBackAfterFiveNights(GameTestHelper h){
        var t=begin(h);var f=fixture(h);var p=NativeTestPlayers.survival(h,"days_store");f.players.add(p);
        t.at(60,14000);
        var own=LiteraryVignettes.personal(f.data(),p.getUUID(),Storeroom.PLACE);own.put("Return210",new ItemStack(Items.COMPASS).save(p.registryAccess()));own.putLong("ReturnDay210",63);LiteraryVignettes.save(f.data(),p.getUUID(),Storeroom.PLACE,own);
        for(int night=1;night<=4;night++){t.morning(h);h.assertTrue(!Storeroom.returnTo(p)&&p.getInventory().countItem(Items.COMPASS)==0,"after "+night+" nights it is not back yet");t.s.overworld().setDayTime(18000);HouseCalendar.today(t.s);}
        t.morning(h);h.assertTrue(Storeroom.returnTo(p)&&p.getInventory().countItem(Items.COMPASS)==1,"on the fifth day it is in their pocket, though the host ended every night with a command");
        h.succeed();
    }
    @AfterBatch(batch="days_store") public static void storeDone(ServerLevel l){done();}

    /** What came home from the woods with a reader eats with them once a day. */
    @GameTest(template="empty",batch="days_haunt",timeoutTicks=2400)
    public static void whatCameHomeWithThemEatsWithThemEveryDay(GameTestHelper h){
        var t=begin(h);var f=fixture(h);var p=NativeTestPlayers.survival(h,"days_haunt");f.players.add(p);
        t.at(60,2000);p.getInventory().setItem(9,new ItemStack(Items.BREAD,8));
        CompoundTag all=f.data().state(GoatmanVignette.ID),readers=all.getCompound("Players"),own=readers.getCompound(p.getStringUUID());
        own.putBoolean("Haunted",true);own.putLong("HauntDay",60);own.putLong("NextGlimpse",Long.MAX_VALUE);readers.put(p.getStringUUID(),own);all.put("Players",readers);f.data().setState(GoatmanVignette.ID,all);
        java.util.function.IntSupplier left=()->p.getInventory().countItem(Items.BREAD);
        h.startSequence().thenIdle(45).thenExecute(()->{h.assertTrue(left.getAsInt()==8,"it has eaten today: "+left.getAsInt());t.morning(h);})
            .thenWaitUntil(()->h.assertTrue(left.getAsInt()==7,"the next day it eats with them again, though the host ended the night with a command: "+left.getAsInt()))
            .thenIdle(45).thenExecute(()->h.assertTrue(left.getAsInt()==7,"once a day: "+left.getAsInt())).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="days_haunt") public static void hauntDone(ServerLevel l){done();}

    /** Three nights in their own bed, each ended with a command, are three nights (LiteraryCopies: the copy of a reader's home waits for them). */
    @GameTest(template="empty",batch="days_nights",timeoutTicks=2400)
    public static void everyNightInTheirOwnBedIsCounted(GameTestHelper h){
        var t=begin(h);var f=fixture(h);var p=NativeTestPlayers.survival(h,"days_nights");f.players.add(p);var l=h.getLevel();
        for(int x=0;x<4;x++)for(int z=0;z<5;z++)h.setBlock(new BlockPos(x,1,z),Blocks.STONE);
        var bed=h.absolutePos(new BlockPos(1,2,2));NovelRooms.bed(l,bed,Blocks.WHITE_BED,Direction.NORTH);
        t.at(60,14000);
        for(int night=1;night<=3;night++){
            p.teleportTo(l,bed.getX()+.5,bed.getY()+.6,bed.getZ()+.5,0,0);p.startSleeping(bed);LiteraryCopies.tick(p.server);LiteraryCopies.tick(p.server);
            h.assertTrue(p.isSleeping()&&LiteraryCopies.nights(p.server,p.getUUID())==night,"night "+night+" is counted, once: "+LiteraryCopies.nights(p.server,p.getUUID()));
            p.stopSleeping();t.morning(h);t.s.overworld().setDayTime(14000);HouseCalendar.today(t.s);
        }
        h.succeed();
    }
    @AfterBatch(batch="days_nights") public static void nightsDone(ServerLevel l){done();}
}
