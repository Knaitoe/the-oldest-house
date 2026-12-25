package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.FoodGoesOff;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseKeeping;
import io.github.knaitoe.theoldesthouse.labyrinth.LowryRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Food goes off in the House (FoodGoesOff): what a reader carries in from outside keeps only so long inside, and keeps while they
 * are out of the House. The House's own food is the scenes' to ration and is left alone.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_food")
@PrefixGameTestTemplate(false)
public final class FoodGoesOffTests {
    private FoodGoesOffTests(){}

    private static ServerLevel house(GameTestHelper h){return HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.INTERIOR);}
    /** A barrier to stand on, far from anything built, in the House. */
    private static void intoTheHouse(GameTestHelper h,ServerPlayer p,int x){
        var l=house(h);var under=new BlockPos(x,250,-90000);l.setBlockAndUpdate(under,Blocks.BARRIER.defaultBlockState());
        p.teleportTo(l,x+.5,251,-90000+.5,0,0);
    }
    private static void outOfTheHouse(GameTestHelper h,ServerPlayer p){var at=h.absolutePos(new BlockPos(1,2,1));p.teleportTo(h.getLevel(),at.getX()+.5,at.getY(),at.getZ()+.5,0,0);}
    private static long now(GameTestHelper h){return h.getLevel().getServer().overworld().getGameTime();}
    private static ItemStack inBox(ServerPlayer p){var box=p.getInventory().getItem(1).get(DataComponents.CONTAINER);return box==null?ItemStack.EMPTY:box.copyOne();}

    @GameTest(template="empty",timeoutTicks=2400)
    public static void foodGoesOffOnlyInsideTheHouse(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"food_reader");var inv=p.getInventory();
        var box=new ItemStack(Items.SHULKER_BOX);box.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(NonNullList.of(ItemStack.EMPTY,new ItemStack(Items.COOKED_BEEF,8))));
        long[] kept=new long[1],entered=new long[1];
        h.startSequence()
            .thenExecute(()->{outOfTheHouse(h,p);inv.setItem(0,new ItemStack(Items.BREAD,16));inv.setItem(1,box);inv.setItem(2,new ItemStack(LowryRegistry.CRACKERS.get(),4));})
            .thenIdle(40)
            .thenExecute(()->h.assertTrue(FoodGoesOff.at(inv.getItem(0))==null&&FoodGoesOff.keeps(inv.getItem(0))==null,"at home, food carries no clock"))
            .thenExecute(()->intoTheHouse(h,p,90000))
            .thenExecute(()->{entered[0]=now(h);p.inventoryMenu.getCraftSlots().setItem(0,new ItemStack(Items.APPLE,3));})
            .thenWaitUntil(()->h.assertTrue(FoodGoesOff.at(inv.getItem(0))!=null,"in the House, the bread's clock starts"))
            .thenExecute(()->{var at=FoodGoesOff.at(inv.getItem(0));
                h.assertTrue(at>entered[0]+FoodGoesOff.LIFE-FoodGoesOff.BUCKET&&at<=now(h)+FoodGoesOff.LIFE,"twenty minutes from coming in: "+at+" entered "+entered[0]+" now "+now(h));
                h.assertTrue(FoodGoesOff.at(inBox(p))!=null,"and the beef's, packed in a box: "+inBox(p));
                h.assertTrue(FoodGoesOff.at(p.inventoryMenu.getCraftSlots().getItem(0))!=null,"and the apples' left in the crafting grid: "+p.inventoryMenu.getCraftSlots().getItem(0));
                h.assertTrue(FoodGoesOff.at(inv.getItem(2))==null&&inv.getItem(2).has(DataComponents.FOOD),"the House's own crackers are the camp's to ration, not this clock's");
                h.assertTrue(!HouseKeeping.houseMade(inv.getItem(0))&&HouseKeeping.allowed(inv.getItem(0)),"the clock is the House's stamp: the bread is still let in, and still not House-made");})
            .thenExecute(()->FoodGoesOff.setAt(inv.getItem(0),now(h)+30))
            .thenWaitUntil(()->{var bread=inv.getItem(0);h.assertTrue(bread.is(FoodGoesOff.SPOILED.get())&&FoodGoesOff.was(bread)==Items.BREAD&&!bread.has(DataComponents.FOOD)&&bread.getCount()==16,"the bread went off where it was, all sixteen, and cannot be eaten: "+bread);
                h.assertTrue(bread.getItemHolder().getData(net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps.COMPOSTABLES)!=null,"it will still rot down in a composter");})
            .thenExecute(()->h.assertTrue(NativeTestPlayers.messages(p).stream().anyMatch(m->m.contains("gone off")),"the reader is told"))
            .thenExecute(()->outOfTheHouse(h,p))
            .thenWaitUntil(()->{var beef=inBox(p);h.assertTrue(FoodGoesOff.at(beef)==null&&FoodGoesOff.keeps(beef)!=null,"out of the House, the beef's clock stops");kept[0]=FoodGoesOff.keeps(beef);})
            .thenIdle(80)
            .thenExecute(()->{h.assertTrue(FoodGoesOff.keeps(inBox(p))==kept[0],"and stays stopped at home");
                h.assertTrue(inv.getItem(0).is(FoodGoesOff.SPOILED.get())&&inv.getItem(0).getCount()==16,"what went off stays off");})
            .thenExecute(()->intoTheHouse(h,p,90008))
            .thenWaitUntil(()->{var at=FoodGoesOff.at(inBox(p));h.assertTrue(at!=null&&at>now(h)+kept[0]-FoodGoesOff.BUCKET-40&&at<=now(h)+kept[0],"back inside, it runs on from where it stopped: "+at+" for "+kept[0]);})
            .thenExecute(()->NativeTestPlayers.remove(p))
            .thenSucceed();
    }

    /** 0.4.830: on a server the world's clock runs on without them, and all they had with them had gone off by the time they were back. */
    @GameTest(template="empty",timeoutTicks=2400)
    public static void foodKeepsWhileItsReaderIsLoggedOut(GameTestHelper h){
        var id=java.util.UUID.randomUUID();ServerPlayer[] reader={NativeTestPlayers.survival(h,"food_away",id)};
        h.startSequence()
            .thenExecute(()->{var p=reader[0];intoTheHouse(h,p,90080);var bread=new ItemStack(Items.BREAD,5);FoodGoesOff.setAt(bread,now(h)+600);var beef=new ItemStack(Items.COOKED_BEEF,8);FoodGoesOff.setAt(beef,now(h)+600);
                var box=new ItemStack(Items.SHULKER_BOX);box.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(NonNullList.of(ItemStack.EMPTY,beef)));
                p.getInventory().setItem(0,bread);p.getInventory().setItem(1,box);NativeTestPlayers.remove(p);})
            .thenIdle(700)
            .thenExecute(()->{var p=reader[0]=NativeTestPlayers.survival(h,"food_away",id);
                h.assertTrue(HouseDimensions.isHouseDimension(p.level().dimension())&&p.getInventory().getItem(0).getCount()==5,"back in the House where they left it, with what they had: "+p.level().dimension().location()+" "+p.getInventory().getItem(0));
                intoTheHouse(h,p,90080);})
            .thenIdle(40)
            .thenExecute(()->{var p=reader[0];var bread=p.getInventory().getItem(0);var beef=inBox(p);
                h.assertTrue(bread.is(Items.BREAD)&&beef.is(Items.COOKED_BEEF),"nothing went off while they were away: "+bread+", and in the box "+beef);
                for(var food:java.util.List.of(bread,beef)){var at=FoodGoesOff.at(food);h.assertTrue(at!=null&&at>now(h)&&at<=now(h)+600,"and its clock runs on from where it stood: "+(at==null?null:at-now(h))+" ticks left");}
                NativeTestPlayers.remove(p);})
            .thenSucceed();
    }

    @GameTest(template="empty",timeoutTicks=2400)
    public static void foodHandedOverKeepsItsClockAndFreshFoodJoinsTheOlder(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"food_giver");var q=NativeTestPlayers.survival(h,"food_taker");long[] at=new long[1];
        h.startSequence()
            .thenExecute(()->{intoTheHouse(h,p,90016);intoTheHouse(h,q,90024);p.getInventory().setItem(0,new ItemStack(Items.BREAD,16));})
            .thenWaitUntil(()->{var t=FoodGoesOff.at(p.getInventory().getItem(0));h.assertTrue(t!=null,"the giver's bread has its clock");at[0]=t;})
            .thenExecute(()->{var bread=p.getInventory().removeItem(0,8);q.getInventory().setItem(0,bread);p.getInventory().setItem(5,new ItemStack(Items.BREAD,1));})
            .thenIdle(45)
            .thenExecute(()->{var given=q.getInventory().getItem(0);h.assertTrue(given.getCount()==8&&FoodGoesOff.at(given)==at[0],"handed over, the bread keeps the giver's clock");
                var kept=p.getInventory().getItem(0);h.assertTrue(kept.getCount()==9&&FoodGoesOff.at(kept)==at[0]&&p.getInventory().getItem(5).isEmpty(),"a fresh loaf joins the older bread and goes off with it: "+kept.getCount()+" at "+FoodGoesOff.at(kept));})
            .thenExecute(()->{NativeTestPlayers.remove(p);NativeTestPlayers.remove(q);})
            .thenSucceed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void aCreativeReadersFoodIsLeftAlone(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"food_builder");
        h.startSequence()
            .thenExecute(()->{p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);intoTheHouse(h,p,90032);p.getInventory().setItem(0,new ItemStack(Items.BREAD,4));})
            .thenIdle(45)
            .thenExecute(()->h.assertTrue(FoodGoesOff.at(p.getInventory().getItem(0))==null,"creative food carries no clock"))
            .thenExecute(()->NativeTestPlayers.remove(p))
            .thenSucceed();
    }

    /**
     * 0.4.826: the clock is no part of what a thing is. What a reader carried in is still theirs at the end of the hall with its clock
     * running, by itself or packed in a box, and a box is still their box when what was in it has gone off.
     */
    @GameTest(template="empty",timeoutTicks=2400)
    public static void whatAReaderCarriedInGoesToTheDrawersWithItsClockRunning(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"food_carrier");var inv=p.getInventory();var data=HouseKeeping.get(h.getLevel().getServer());data.forget(p.getUUID());
        var box=new ItemStack(Items.SHULKER_BOX);box.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(NonNullList.of(ItemStack.EMPTY,new ItemStack(Items.BREAD,4),new ItemStack(Items.COBBLESTONE,16))));
        h.startSequence()
            .thenExecute(()->{outOfTheHouse(h,p);HouseKeeping.update(p,HouseKeeping.Where.OUTSIDE);inv.setItem(0,new ItemStack(Items.CHORUS_FRUIT,3));inv.setItem(1,box.copy());
                intoTheHouse(h,p,90040);HouseKeeping.update(p,HouseKeeping.Where.MANOR);
                h.assertTrue(HouseKeeping.of(p).loose.stream().map(ItemStack::getItem).toList().equals(java.util.List.of(Items.CHORUS_FRUIT,Items.SHULKER_BOX,Items.COBBLESTONE)),"in the manor the fruit, the box and the stone in it are written down as the reader's own: "+HouseKeeping.of(p).loose);})
            .thenWaitUntil(()->h.assertTrue(FoodGoesOff.at(inv.getItem(0))!=null&&FoodGoesOff.at(inBox(p))!=null,"the clock starts on the fruit, and on the bread in the box"))
            .thenExecute(()->{HouseKeeping.update(p,HouseKeeping.Where.BEYOND);
                h.assertTrue(inv.getItem(0).isEmpty()&&inv.getItem(1).isEmpty()&&HouseKeeping.of(p).drawer.size()==2,"at the end of the hall both go to the drawers: still carried "+inv.getItem(0)+" and "+inv.getItem(1)+", in the drawers "+HouseKeeping.of(p).drawer);})
            .thenExecute(()->{data.forget(p.getUUID());inv.clearContent();HouseKeeping.update(p,HouseKeeping.Where.OUTSIDE);inv.setItem(1,box.copy());HouseKeeping.update(p,HouseKeeping.Where.MANOR);
                h.assertTrue(HouseKeeping.of(p).loose.stream().anyMatch(s->s.is(Items.SHULKER_BOX)),"in again with such a box");
                // Its bread has been in the House before, and has little left.
                var items=NonNullList.withSize(2,ItemStack.EMPTY);inv.getItem(1).get(DataComponents.CONTAINER).copyInto(items);FoodGoesOff.setAt(items.get(0),now(h)+30);inv.getItem(1).set(DataComponents.CONTAINER,ItemContainerContents.fromItems(items));})
            .thenWaitUntil(()->h.assertTrue(FoodGoesOff.goneOff(inBox(p)),"the bread in it goes off"))
            .thenExecute(()->{HouseKeeping.update(p,HouseKeeping.Where.BEYOND);
                h.assertTrue(inv.getItem(1).isEmpty()&&HouseKeeping.of(p).drawer.size()==1,"the box is still theirs, and goes to the drawers: still carried "+inv.getItem(1));
                data.forget(p.getUUID());NativeTestPlayers.remove(p);})
            .thenSucceed();
    }

    /** 0.4.826: and what the House gave them, carried out and back, comes back in as the House's own, its clock stopped and started again. */
    @GameTest(template="empty",timeoutTicks=2400)
    public static void whatTheHouseGaveComesBackInAsItsOwnWithItsClockStopped(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"food_returner");var inv=p.getInventory();var data=HouseKeeping.get(h.getLevel().getServer());data.forget(p.getUUID());
        h.startSequence()
            .thenExecute(()->{intoTheHouse(h,p,90048);HouseKeeping.update(p,HouseKeeping.Where.MANOR);inv.setItem(0,new ItemStack(Items.CHORUS_FRUIT,3));})
            .thenWaitUntil(()->h.assertTrue(FoodGoesOff.at(inv.getItem(0))!=null,"the clock starts on fruit found in the House"))
            .thenExecute(()->{outOfTheHouse(h,p);HouseKeeping.update(p,HouseKeeping.Where.OUTSIDE);h.assertTrue(HouseKeeping.of(p).carried.size()==1,"carried out, it is written down as the House's: "+HouseKeeping.of(p).carried);})
            .thenWaitUntil(()->h.assertTrue(FoodGoesOff.keeps(inv.getItem(0))!=null,"out of the House its clock stops"))
            .thenExecute(()->{intoTheHouse(h,p,90048);HouseKeeping.update(p,HouseKeeping.Where.MANOR);
                h.assertTrue(HouseKeeping.of(p).loose.isEmpty(),"back in, it is not taken for something of the reader's own: "+HouseKeeping.of(p).loose);
                HouseKeeping.update(p,HouseKeeping.Where.BEYOND);h.assertTrue(inv.getItem(0).getCount()==3&&HouseKeeping.of(p).drawer.isEmpty(),"and goes on past the hall with them: "+inv.getItem(0));
                data.forget(p.getUUID());NativeTestPlayers.remove(p);})
            .thenSucceed();
    }
}
