package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseExperience;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.830: what lies on the floor of the two endless hallways when somebody walks past their seam. A lap put the hallway back as built and
 * took everything that lay anywhere in it: a friend's stack, the pack of somebody who had died there, the walker's own from a death before.
 * What a walker throws down alone is still gone a lap on, since the floor has to look like one nobody has been on, but it is lost as anything
 * left lying is lost: what meant something goes to the Mother of Strays.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class HallwayLapTests {
    private static final List<LabyrinthPlace> HALLS=List.of(LabyrinthPlace.LONG_HALLWAY,LabyrinthPlace.HOTEL_HALLWAY);
    private HallwayLapTests(){}

    private static AABB box(StaircaseAccessTests.Fixture f,LabyrinthPlace hall){var b=LabyrinthPlaces.base(f.origin,hall);return new AABB(Vec3.atLowerCornerOf(b.offset(-5,-2,-52)),Vec3.atLowerCornerOf(b.offset(18,6,5)));}
    /** Both hallways, one after the other, on ground of their own. */
    private static void run(GameTestHelper h,int coordinate,BiConsumer<StaircaseAccessTests.Fixture,LabyrinthPlace> test){
        StaircaseAccessTests.run(h,coordinate,f->{for(var hall:HALLS)f.chunks.hold(f.level,box(f,hall));},f->{
            var storage=f.level.getServer().overworld().getDataStorage();var mother=MotherCollection.get(f.level.getServer());storage.set("the_oldest_house_mother",new MotherCollection());
            try{for(var hall:HALLS){var b=LabyrinthPlaces.base(f.origin,hall);LabyrinthLoops.buildHallway(f.level,b,hall);LabyrinthBuilder.registerDoors(f.data(),hall,b);test.accept(f,hall);items(f,hall).forEach(ItemEntity::discard);}}
            finally{storage.set("the_oldest_house_mother",mother);}
        });
    }
    private static void at(StaircaseAccessTests.Fixture f,ServerPlayer p,Vec3 at){p.teleportTo(f.level,at.x,at.y,at.z,180,0);p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);p.connection.resetPosition();}
    private static void walk(StaircaseAccessTests.Fixture f,ServerPlayer p,LabyrinthPlace hall,int bend){at(f,p,Vec3.atBottomCenterOf(LabyrinthPlaces.base(f.origin,hall).offset(LabyrinthLoops.periodOrigin(bend))));LabyrinthDoors.tickPlayer(p,f.origin);}
    /** Out of the hallway, on the fixture's own boards. */
    private static void away(StaircaseAccessTests.Fixture f,ServerPlayer p){at(f,p,Vec3.atBottomCenterOf(f.source.south(6)));}
    private static List<ItemEntity> items(StaircaseAccessTests.Fixture f,LabyrinthPlace hall){return f.level.getEntitiesOfClass(ItemEntity.class,box(f,hall));}
    private static int lying(StaircaseAccessTests.Fixture f,LabyrinthPlace hall,Item item){return items(f,hall).stream().filter(e->e.getItem().is(item)).mapToInt(e->e.getItem().getCount()).sum();}
    /** Past the seam, and the lap has really been walked. */
    private static void lap(GameTestHelper h,StaircaseAccessTests.Fixture f,ServerPlayer p,LabyrinthPlace hall){
        walk(f,p,hall,1);walk(f,p,hall,2);
        h.assertTrue(LabyrinthLoops.periodOf(LabyrinthPlaces.base(f.origin,hall),p.getZ())==1,hall+": one bend on, the reader is a bend back");
    }

    @GameTest(template="empty",timeoutTicks=2400)
    public static void aLapLeavesWhatOthersPutDownAndWhatFellWithTheDead(GameTestHelper h){
        var wrong=new ArrayList<String>();
        run(h,1314000,(f,hall)->{
            var friend=f.player(h,"lap_friend"+hall.ordinal());var fallen=f.player(h,"lap_fallen"+hall.ordinal());var walker=f.player(h,"lap_walker"+hall.ordinal());
            var middle=Vec3.atBottomCenterOf(LabyrinthPlaces.base(f.origin,hall).offset(LabyrinthLoops.periodOrigin(1)).offset(0,0,-4));
            at(f,friend,middle);h.assertTrue(friend.drop(new ItemStack(Items.IRON_INGOT,5),true)!=null,"a friend puts a stack down");away(f,friend);
            at(f,fallen,middle);fallen.getInventory().setItem(9,new ItemStack(Items.GOLD_INGOT,7));fallen.setHealth(0);fallen.die(fallen.damageSources().genericKill());away(f,fallen);
            // The walker's own pack, from a death before this visit.
            at(f,walker,middle);walker.getInventory().setItem(9,new ItemStack(Items.DIAMOND,3));walker.setHealth(0);walker.die(walker.damageSources().genericKill());walker.setHealth(20);
            var barrel=BlockPos.containing(middle).east();f.level.setBlock(barrel,Blocks.BARREL.defaultBlockState(),Block.UPDATE_CLIENTS);((BarrelBlockEntity)f.level.getBlockEntity(barrel)).setItem(0,new ItemStack(Items.EMERALD,4));
            h.assertTrue(lying(f,hall,Items.IRON_INGOT)==5&&lying(f,hall,Items.GOLD_INGOT)==7&&lying(f,hall,Items.DIAMOND)==3,hall+": all of it lies there before the lap: "+items(f,hall));
            HouseExperience.arrived(walker,hall);lap(h,f,walker,hall);lap(h,f,walker,hall);
            if(lying(f,hall,Items.IRON_INGOT)!=5)wrong.add(hall+": the friend's stack");
            if(lying(f,hall,Items.GOLD_INGOT)!=7)wrong.add(hall+": the pack of the one who died there");
            if(lying(f,hall,Items.DIAMOND)!=3)wrong.add(hall+": the walker's own pack from a death before");
            if(f.level.getBlockState(barrel).is(Blocks.BARREL))wrong.add(hall+": a barrel somebody set down still stands in the way");
            if(lying(f,hall,Items.EMERALD)!=4)wrong.add(hall+": what was in a barrel the hallway took back");
            away(f,walker);
            if(hall==HALLS.getLast())h.assertTrue(wrong.isEmpty(),"gone for good, because somebody else walked on: "+wrong);
        });
    }

    @GameTest(template="empty",timeoutTicks=2400)
    public static void whatAWalkerThrowsDownAloneIsGoneALapOnAndIsNotLost(GameTestHelper h){
        var wrong=new ArrayList<String>();
        run(h,1315000,(f,hall)->{
            var walker=f.player(h,"lap_alone"+hall.ordinal());HouseExperience.arrived(walker,hall);walk(f,walker,hall,1);
            var sword=new ItemStack(Items.IRON_SWORD);sword.set(DataComponents.CUSTOM_NAME,Component.literal("Left at the bend "+hall.ordinal()));
            h.assertTrue(walker.drop(new ItemStack(Items.COBBLESTONE,2),true)!=null&&walker.drop(sword,true)!=null,"the walker throws two things down");
            lap(h,f,walker,hall);
            if(!items(f,hall).isEmpty())wrong.add(hall+": the floor a lap on is not bare: "+items(f,hall));
            var kept=MotherCollection.get(f.level.getServer()).all().stream().filter(e->walker.getUUID().equals(e.owner)).map(e->e.item(f.level.registryAccess()).getHoverName().getString()).toList();
            if(!kept.equals(List.of("Left at the bend "+hall.ordinal())))wrong.add(hall+": the Mother keeps "+kept);
            away(f,walker);
            if(hall==HALLS.getLast())h.assertTrue(wrong.isEmpty(),"a marker dropped to test the hallway: "+wrong);
        });
    }

    @GameTest(template="empty",timeoutTicks=2400)
    public static void nothingIsTakenWhileSomebodyElseIsInTheHallway(GameTestHelper h){
        var wrong=new ArrayList<String>();
        run(h,1316000,(f,hall)->{
            var giver=f.player(h,"lap_giver"+hall.ordinal());var friend=f.player(h,"lap_taker"+hall.ordinal());HouseExperience.arrived(giver,hall);
            walk(f,friend,hall,0);walk(f,giver,hall,1);
            h.assertTrue(giver.drop(new ItemStack(Items.BREAD,6),true)!=null,"bread thrown down for a friend who comes behind");lap(h,f,giver,hall);
            if(lying(f,hall,Items.BREAD)!=6)wrong.add(hall+": bread thrown down for somebody who is there is gone");
            away(f,friend);lap(h,f,giver,hall);
            if(lying(f,hall,Items.BREAD)!=0)wrong.add(hall+": alone again, the floor is not bare");
            away(f,giver);
            if(hall==HALLS.getLast())h.assertTrue(wrong.isEmpty(),"two readers in one hallway: "+wrong);
        });
    }
}
