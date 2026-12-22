package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseLabyrinth;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseSleep;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.NovelRooms;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.SleepStatus;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.703 (owner: "One player sleeping in the house triggers day phase. That player should just be synced in with the rest of the player
 * sleeping count, if possible."): a sleeper in the House counts beside the Overworld's players; the House never passes the night alone.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class HouseSleepTests {
    private HouseSleepTests(){}

    @GameTest(template="empty",batch="house_sleep")
    public static void aSleeperInTheHouseCountsBesideTheOverworld(GameTestHelper h){
        var server=h.getLevel().getServer();var house=server.getLevel(HouseDimensions.INTERIOR);
        h.assertTrue(house!=null,"the House is there");
        h.assertTrue(HouseSleep.shared(Level.OVERWORLD)&&HouseSleep.shared(HouseDimensions.INTERIOR)&&!HouseSleep.shared(HouseDimensions.OUTSIDE)
                &&!HouseSleep.shared(HouseDimensions.BETWEEN)&&!HouseSleep.shared(Level.NETHER),"the Overworld and the House share one count; the other places keep their own");
        h.assertTrue(HouseSleep.needed(2,100)==2&&HouseSleep.needed(3,50)==2&&HouseSleep.needed(0,100)==1&&HouseSleep.needed(4,0)==1,"as many must sleep as the game asks of one level");
        ServerPlayer awake=h.makeMockServerPlayerInLevel(),sleeper=h.makeMockServerPlayerInLevel(),watcher=h.makeMockServerPlayerInLevel();
        awake.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);sleeper.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);watcher.gameMode.changeGameModeForPlayer(GameType.SPECTATOR);
        BlockPos origin=HouseSavedData.get(server).houseOrigin();BlockPos at=origin!=null?origin.above(2):new BlockPos(0,120,0);
        sleeper.teleportTo(house,at.getX()+.5,at.getY(),at.getZ()+.5,0,0);
        sleeper.startSleeping(sleeper.blockPosition());
        h.assertTrue(sleeper.level()==house&&sleeper.isSleeping(),"a reader lies down in the House");
        var everyone=HouseSleep.players(server);
        h.assertTrue(everyone.contains(awake)&&everyone.contains(sleeper),"both are counted together");
        var own=new SleepStatus();own.update(List.of(sleeper));
        h.assertTrue(own.areEnoughSleeping(100),"counted by the House alone, as the game counts a level, one sleeper would have passed the night");
        h.assertTrue(!HouseSleep.enoughSleeping(house,own,100)&&!HouseSleep.enoughDeepSleeping(house,own,100,List.of(sleeper)),"the House never passes the night by itself");
        h.assertTrue(!HouseSleep.enoughSleeping(h.getLevel(),new SleepStatus(),100),"nor does the Overworld while a reader there is awake");
        var c=HouseSleep.count(List.of(awake,sleeper,watcher));
        h.assertTrue(c.active()==2&&c.sleeping()==1,"two count, the spectator not, and one of them is asleep: "+c);
        h.assertTrue(!HouseSleep.enough(c,100)&&HouseSleep.enough(c,50),"one of two asleep is half: enough at half, not at all");
        awake.startSleeping(awake.blockPosition());
        c=HouseSleep.count(List.of(awake,sleeper,watcher));
        h.assertTrue(c.sleeping()==2&&HouseSleep.enough(c,100)&&!HouseSleep.deepEnough(c,100),"both asleep is enough to begin; the night passes once both have slept long enough");
        sleeper.stopSleeping();awake.stopSleeping();
        h.succeed();
    }

    private static LiteraryTests.Fixture active;
    @AfterBatch(batch="house_sleep_deep") public static void deepDone(ServerLevel l){close();}
    @AfterBatch(batch="house_sleep_beds") public static void bedsDone(ServerLevel l){close();}
    private static void close(){if(active!=null){active.close();active=null;}}
    private static ServerPlayer reader(GameTestHelper h,String name,ServerLevel l,BlockPos at){
        var p=NativeTestPlayers.survival(h,name);active.players.add(p);p.teleportTo(l,at.getX()+.5,at.getY(),at.getZ()+.5,0,0);return p;
    }

    /** 0.4.826: one friend down in the labyrinth held up the night of everybody at home, and was shown their tally over the story they were in. */
    @GameTest(template="empty",batch="house_sleep_deep",timeoutTicks=100)
    public static void aReaderDownInTheHallsHoldsUpNobodysNight(GameTestHelper h){
        var f=active=new LiteraryTests.Fixture(h);var server=h.getLevel().getServer();
        var home=reader(h,"asleep_at_home",h.getLevel(),h.absolutePos(new BlockPos(1,1,1)));
        var upstairs=reader(h,"asleep_upstairs",f.in,f.origin.offset(8,7,12));
        var deep=reader(h,"in_a_story",f.level(LabyrinthPlace.FLOORBOARDS),f.base(LabyrinthPlace.FLOORBOARDS).offset(0,1,-4));
        var ours=List.of(home,upstairs,deep);
        home.startSleeping(home.blockPosition());upstairs.startSleeping(upstairs.blockPosition());
        var counted=HouseSleep.players(server).stream().filter(ours::contains).toList();
        h.assertTrue(counted.contains(home)&&counted.contains(upstairs),"those at home and those in the manor count together");
        h.assertTrue(HouseSleep.enough(HouseSleep.count(counted),100),"and both asleep is everybody: "+HouseSleep.count(counted));
        for(var p:ours)NativeTestPlayers.flush(p);
        HouseSleep.announce(h.getLevel());
        h.assertTrue(!NativeTestPlayers.messages(home).isEmpty()&&!NativeTestPlayers.messages(upstairs).isEmpty(),"the tally is for them");
        h.assertTrue(NativeTestPlayers.messages(deep).isEmpty(),"and nothing of it comes into a story: "+NativeTestPlayers.messages(deep));
        deep.startSleeping(deep.blockPosition());
        h.assertTrue(HouseSleep.players(server).contains(deep),"asleep down there (the Red Room, Karen's room, the hotel), they count and are woken with the rest");
        for(var p:ours)p.stopSleeping();
        h.succeed();
    }

    /** 0.4.826: a made bed in an ordinary hall did nothing under a hand and did not say why, as every bed in the game does. */
    @GameTest(template="empty",batch="house_sleep_beds",timeoutTicks=100)
    public static void aBedInTheHallsSaysItIsNotOneToSleepIn(GameTestHelper h){
        var f=active=new LiteraryTests.Fixture(h);
        var p=reader(h,"tired_reader",h.getLevel(),h.absolutePos(new BlockPos(1,1,1)));
        for(var place:List.of(LabyrinthPlace.BENT_HALL,LabyrinthPlace.FLOORBOARDS)){
            var l=f.level(place);var at=f.base(place).offset(0,1,-4);
            NovelRooms.bed(l,at,Blocks.WHITE_BED,Direction.NORTH);
            p.teleportTo(l,at.getX()+1.5,at.getY(),at.getZ()+.5,0,0);NativeTestPlayers.flush(p);
            p.gameMode.useItemOn(p,l,ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),Direction.UP,at,false));
            h.assertTrue(!p.isSleeping(),"nobody sleeps past the hall: "+place.id());
            var said=NativeTestPlayers.messages(p);
            if(place==LabyrinthPlace.BENT_HALL)h.assertTrue(said.equals(List.of(HouseLabyrinth.COLD_BED)),"a bed in one of the House's own halls says so: "+said);
            else h.assertTrue(!said.contains(HouseLabyrinth.COLD_BED),"a story's bed is its own to speak for: "+said);
        }
        h.succeed();
    }
}
