package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.opening.CompanionOrders;
import java.util.*;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(TheOldestHouse.MOD_ID+"_goatman")
@PrefixGameTestTemplate(false)
public final class GoatmanTests {
    private static Fixture plateFixture;
    @AfterBatch(batch="goat_plate_command04115") public static void plateCommandDone(ServerLevel ignored){if(plateFixture!=null){plateFixture.close();plateFixture=null;}}
    @AfterBatch(batch="goat_plate_guards04115") public static void plateGuardsDone(ServerLevel ignored){plateCommandDone(ignored);}
    private static int plateCommand(ServerPlayer p,String path,int permission){
        var commands=new com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack>();
        io.github.knaitoe.theoldesthouse.command.HouseCommands.register(commands);
        try{return commands.execute("ghosthouse "+path,p.createCommandSourceStack().withPermission(permission));}
        catch(com.mojang.brigadier.exceptions.CommandSyntaxException denied){return 0;}
    }
    @GameTest(template="empty",templateNamespace=TheOldestHouse.MOD_ID+"_goatman_entry",batch="goat_plate_command04115",timeoutTicks=2400)
    public static void operatorPlatingServesEveryDinerOnceAndPreservesTheOriginalMealAndCast(GameTestHelper h){
        plateFixture=new Fixture(h,56300);var f=plateFixture;f.finishedCamper();var p=f.nativePlayer("plate_operator");var peer=f.nativePlayer("plate_peer");f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the native plates and actor sections are loaded")).thenExecute(()->{
            h.assertTrue(GoatmanVignette.enter(p)&&GoatmanVignette.enter(peer),"both readers join the same native round");
            var r=f.run();f.cohort(r,List.of(p,peer),0);r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",GoatmanVignette.BRISK_SUPPER-1);r.putInt("Expected",8);r.putInt("RunnerState",GoatmanVignette.R_AWAY);r.putInt("PacketsIssued0464",1);
            var raw=new ItemStack(GoatmanRegistry.RAW_FRANK.get());var cooking=new ListTag();var entry=new CompoundTag();entry.put("Item",raw.save(f.l.registryAccess()));entry.putInt("Left",90);cooking.add(entry);r.put("Cooking0465",cooking);f.run(r);GoatmanVignette.stage(f.l,f.b,r);GoatmanWoods.cookingPan(f.l,f.b,r);
            var original=new ItemStack(GoatmanRegistry.BRAT.get());original.set(DataComponents.ITEM_NAME,net.minecraft.network.chat.Component.literal("Original supper"));
            net.minecraft.world.item.component.CustomData.update(DataComponents.CUSTOM_DATA,original,t->{t.putUUID(GoatmanVignette.ROUND,r.getUUID("Id"));t.putBoolean(GoatmanSupper.BURNT,true);t.putString("Custody","kept exactly");});
            var first=GoatmanWoods.served(f.l,f.b,0,original);var originalId=first.getUUID();var cast=f.cousins().stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet());
            p.getInventory().setItem(4,new ItemStack(Items.DIAMOND,3));p.containerMenu.setCarried(new ItemStack(Items.EMERALD,7));var held=p.getInventory().getItem(4).copy();var cursor=p.containerMenu.getCarried().copy();var before=f.run();
            h.assertTrue(plateCommand(p,"test goatman plate",0)==0&&f.run().equals(before)&&GoatmanWoods.serving(f.l,f.b,1)==null,"a non-operator cannot run the shortcut or mutate the supper");
            h.assertTrue(plateCommand(p,"test goatman plate",2)==1,"the real registered test command succeeds");var after=f.run();
            h.assertTrue(after.getInt("Expected")==8&&Integer.bitCount(after.getInt("Plated0464")&~after.getInt("EmptyPlates0465"))==8&&after.getBoolean("MealReady0465")&&after.getBoolean("MealFrozen0465"),"the actual saved cohort gets all eight servings: 0.4.150, the peer who joined with the first reader takes a cousin's place");
            h.assertTrue(after.getUUID("Id").equals(before.getUUID("Id"))&&after.getInt("Clock")==before.getInt("Clock")&&after.getInt("Phase")==before.getInt("Phase")&&after.getInt("Wrong")==before.getInt("Wrong")&&after.getInt("Runner")==before.getInt("Runner")&&after.getInt("RunnerState")==before.getInt("RunnerState")&&after.getInt("Tells")==before.getInt("Tells")&&after.getCompound("Cohort").equals(before.getCompound("Cohort")),"plating skips no event, vigil or original round identity");
            h.assertTrue(after.getInt("PacketsIssued0464")==1&&after.getList("Cooking0465",10).equals(cooking)&&ItemStack.matches(held,p.getInventory().getItem(4))&&ItemStack.matches(cursor,p.containerMenu.getCarried()),"finite packs, cooking originals, inventory and cursor remain exact");
            h.assertTrue(GoatmanWoods.serving(f.l,f.b,0).getUUID().equals(originalId)&&ItemStack.matches(original,GoatmanWoods.food(f.l,first))&&(after.getInt("BurntPlates0476")&1)!=0&&cast.equals(f.cousins().stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet())),"the original burnt serving and every original cousin retain their actual UUIDs and components");
            var ids=new HashSet<UUID>();for(int seat=0;seat<8;seat++){var shown=GoatmanWoods.serving(f.l,f.b,seat);h.assertTrue(shown!=null&&ids.add(shown.getUUID()),"every place has its own real native food display");if(seat>0){var tag=GoatmanWoods.food(f.l,shown).get(DataComponents.CUSTOM_DATA).copyTag();h.assertTrue(tag.getUUID(GoatmanVignette.ROUND).equals(after.getUUID("Id"))&&tag.getBoolean("GoatmanTest04115"),"new test food belongs to this round");}}
            var data=LabyrinthData.get(f.server);var loaded=LabyrinthData.FACTORY.deserializer().apply(data.save(new CompoundTag(),f.l.registryAccess()),f.l.registryAccess());f.server.overworld().getDataStorage().set("the_oldest_house_labyrinth",loaded);
            h.assertTrue(plateCommand(p,"vignette goatman plate",2)==1&&ids.equals(f.l.getEntitiesOfClass(Display.ItemDisplay.class,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN),e->e.getTags().contains(GoatmanWoods.BRAT)&&e.getPersistentData().contains("Seat")).stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet())),"the usual vignette alias remains idempotent after native saved-data reload");
            h.assertTrue(WitnessAccount.count(loaded,p.getUUID())==0&&WitnessAccount.count(loaded,peer.getUUID())==0,"a prepared meal grants neither reader a resolution");
        }).thenIdle(2).thenExecute(()->h.assertTrue(f.run().getInt("Clock")>=GoatmanVignette.BRISK_SUPPER,"the native evening resumes past the actual supper gate")).thenSucceed();
    }
    @GameTest(template="empty",templateNamespace=TheOldestHouse.MOD_ID+"_goatman_entry",batch="goat_plate_guards04115",timeoutTicks=2400)
    public static void operatorPlatingRefusesBrokenPlacesAndNeverRefillsAnEatenOrFinishedSupper(GameTestHelper h){
        plateFixture=new Fixture(h,56600);var f=plateFixture;f.finishedCamper();var p=f.nativePlayer("plate_guard");f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the real place settings are loaded")).thenExecute(()->{
            h.assertTrue(GoatmanVignette.enter(p),"the operator joins normally");var r=f.run();f.cohort(r,List.of(p),0);r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",GoatmanVignette.BRISK_SUPPER-1);f.run(r);var before=f.run();
            var support=BlockPos.containing(GoatmanWoods.plate(7).add(f.b.getX(),f.b.getY(),f.b.getZ())).below();var table=f.l.getBlockState(support);f.l.setBlock(support,Blocks.AIR.defaultBlockState(),2);
            h.assertTrue(plateCommand(p,"vignette goatman plate",2)==0&&f.run().equals(before)&&f.l.getEntitiesOfClass(Display.ItemDisplay.class,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN),e->e.getTags().contains(GoatmanWoods.BRAT)&&e.getPersistentData().contains("Seat")).isEmpty(),"preflight of every place prevents partial plating or a floating serving on an edited table");
            f.l.setBlock(support,table,2);h.assertTrue(plateCommand(p,"vignette goatman plate",2)==1,"the same round can be prepared after its support is restored");
            var eaten=GoatmanWoods.serving(f.l,f.b,0);eaten.discard();r=f.run();r.putInt("EmptyPlates0465",1);r.putInt("Clock",GoatmanVignette.BRISK_SUPPER);f.run(r);var consumed=f.run();
            h.assertTrue(plateCommand(p,"test goatman plate",2)==1&&GoatmanWoods.serving(f.l,f.b,0)==null&&f.run().equals(consumed),"repeating the command after supper neither refills the eaten original nor restarts the clock");
            for(int phase:new int[]{GoatmanVignette.VIGIL,GoatmanVignette.DAWN}){r=f.run();r.putInt("Phase",phase);f.run(r);var stopped=f.run();h.assertTrue(plateCommand(p,"test goatman plate",2)==0&&f.run().equals(stopped)&&GoatmanWoods.serving(f.l,f.b,0)==null,"the command cannot reset the knocking or a finished round");}
            p.gameMode.changeGameModeForPlayer(GameType.SPECTATOR);h.assertTrue(plateCommand(p,"test goatman plate",2)==0,"an observer cannot prepare the shared meal");
        }).thenSucceed();
    }
    private static Fixture exchange;
    @AfterBatch(batch="goat_exchange_open0497") public static void cleanExchange(ServerLevel l){if(exchange!=null){exchange.close();exchange=null;}}
    @AfterBatch(batch="goat_exchange_late0497") public static void cleanLateExchange(ServerLevel l){cleanExchange(l);}
    @GameTest(template="empty",templateNamespace=TheOldestHouse.MOD_ID+"_goatman_windows",batch="goat_exchange_open0497",timeoutTicks=2400)
    public static void theDisguisedOriginalRunsOutAsTheRealChildRunsInThenStrikesEverySidePane(GameTestHelper h){exchange(h,false);}
    @GameTest(template="empty",templateNamespace=TheOldestHouse.MOD_ID+"_goatman_windows",batch="goat_exchange_late0497",timeoutTicks=2400)
    public static void aLateOpenedDoorAndSavedApproachKeepTheSameTwoChildrenInTheExchange(GameTestHelper h){exchange(h,true);}
    private static void exchange(GameTestHelper h,boolean late){
        exchange=new Fixture(h,late?50900:50600);var f=exchange;var p=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        boolean[] started={false},loaded={false},fastExit={false};Vec3[] previousExtra={null};UUID[] impostor={null},runner={null};int[] skin={-1},outAt={-1},inAt={-1},waiting={0},sighting={0};long[] crossed={-1},dark={-1},firstWord={-1};var words=new HashSet<Integer>();
        var panes=new HashSet<Long>();var expected=new HashSet<Long>();for(var at:List.of(new BlockPos(-8,2,-59),new BlockPos(-8,2,-67),new BlockPos(-8,2,-73),new BlockPos(8,2,-59),new BlockPos(8,2,-67)))expected.add(f.b.offset(at).asLong());
        h.onEachTick(()->{
            if(!started[0])return;var r=f.run();var extra=f.cousin(r.getInt("Wrong")).orElseThrow();var real=f.cousin(r.getInt("Runner"));
            if(previousExtra[0]!=null&&r.getInt("Phase")==GoatmanVignette.GATHERING&&r.getInt("ExtraState")==GoatmanVignette.X_FIRE&&extra.position().distanceTo(previousExtra[0])>.4)fastExit[0]=true;previousExtra[0]=extra.position();
            h.assertTrue(extra.getUUID().equals(impostor[0])&&extra.skin()==skin[0],"the outgoing figure retains the original saved Goatman body and underlying identity");
            if(outAt[0]<0||inAt[0]<0)h.assertTrue(!extra.stalkingAppearance()&&extra.visibleSkin()==skin[0],"the Goatman is still disguised as the original child throughout the opposing doorway crossing");
            if(real.isPresent()){
                var child=real.get();if(runner[0]==null)runner[0]=child.getUUID();h.assertTrue(child.getUUID().equals(runner[0]),"the returning child's actual body survives the saved approach");
                double plane=GoatmanWoods.DOOR.getZ()+3/32D;
                if(Math.abs(f.rel(child).z-plane)<.3&&Math.abs(f.rel(extra).z-plane)<.3)h.assertTrue(!child.getBoundingBox().intersects(extra.getBoundingBox()),"the two original child bodies pass in separate lanes through the actual native doorway");
                if(inAt[0]<0&&f.rel(child).z<=GoatmanWoods.DOOR.getZ()+3/32D)inAt[0]=r.getInt("Clock");
                if(late&&r.getInt("RunnerState")==GoatmanVignette.R_KNOCKING&&++waiting[0]==45)GoatmanWoods.door(f.l,f.b,true);
                if(late&&!loaded[0]&&r.getInt("RunnerState")==GoatmanVignette.R_RETURNING){
                    var data=LabyrinthData.get(f.server);var restored=LabyrinthData.FACTORY.deserializer().apply(data.save(new CompoundTag(),f.l.registryAccess()),f.l.registryAccess());f.server.overworld().getDataStorage().set("the_oldest_house_labyrinth",restored);loaded[0]=true;
                }
            }
            if(outAt[0]<0&&f.rel(extra).z>=GoatmanWoods.DOOR.getZ()+3/32D)outAt[0]=r.getInt("Clock");
            if(inAt[0]>=0&&outAt[0]>=0){int lead=inAt[0]-outAt[0];h.assertTrue(lead>=-1&&lead<=GoatmanVignette.EXCHANGE_LEAD+4&&(late||lead>=GoatmanVignette.EXCHANGE_LEAD/2),late?"kept at the shut door, the two cross together once it opens: in="+inAt[0]+" out="+outAt[0]:"0.4.163: the thing is through the door a moment before the cousin and passes them on the porch: in="+inAt[0]+" out="+outAt[0]);if(crossed[0]<0)crossed[0]=f.l.getGameTime();}
            if(dark[0]<0&&r.getInt("Phase")==GoatmanVignette.VIGIL)dark[0]=f.l.getGameTime();
            if(r.getInt("Phase")==GoatmanVignette.VIGIL&&r.getInt("Demand")>=101){words.add(r.getInt("Demand"));if(firstWord[0]<0)firstWord[0]=f.l.getGameTime();}
            // The original body's own pane strikes open a window sighting.
            if(r.getInt("Phase")==GoatmanVignette.VIGIL&&r.getInt("WindowSerial0497")>sighting[0]){
                sighting[0]=r.getInt("WindowSerial0497");long at=r.getLong("LastImpactPos0465");
                h.assertTrue(expected.contains(at)&&extra.position().distanceToSqr(Vec3.atCenterOf(BlockPos.of(at)))<6&&!f.l.noCollision(extra,extra.getBoundingBox().move(0,-.02,0)),"each pane's actual sound is struck by the original body standing on its physical tire support");panes.add(at);
            }
            h.assertTrue(!WitnessAccount.has(LabyrinthData.get(f.server),p.getUUID(),WitnessAccount.Story.GOATMAN),"the doorway exchange and window knocks alone award no survival credit");
        });
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the original trailer and all native actor sections are ready")).thenExecute(()->{
            h.assertTrue(GoatmanVignette.enter(p),"the reader joins the actual fresh evening");var r=f.run();r.putInt("Wrong",late?7:0);r.putInt("Runner",late?0:7);r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",1000);r.putInt("SupperAt04123",1001-GoatmanVignette.TABLE_BACK);r.putBoolean("CalledIn04123",true);r.putBoolean("Shut04123",true);r.putBoolean("MealReady0465",true);r.putInt("ExtraState",GoatmanVignette.X_SUPPER);r.putInt("RunnerState",GoatmanVignette.R_AWAY);f.cohort(r,List.of(p),0);f.run(r);GoatmanVignette.stage(f.l,f.b,r);GoatmanVignette.hurry(f.l,f.b);GoatmanWoods.door(f.l,f.b,!late);GoatmanWoods.setWindow(f.l,f.b,true);
            var extra=f.cousin(r.getInt("Wrong")).orElseThrow();impostor[0]=extra.getUUID();skin[0]=extra.skin();h.assertTrue(GoatmanWoods.indoors(f.rel(extra)),"the disguised original begins in the returning child's actual supper seat");started[0]=true;
        }).thenWaitUntil(()->h.assertTrue(inAt[0]>=0&&outAt[0]>=0,"both original bodies physically cross the doorway")).thenWaitUntil(()->h.assertTrue(dark[0]>=0,"night follows the exchange")).thenExecute(()->{
            h.assertTrue(fastExit[0],"the disguised impostor actually covers more than twice the real runner\'s distance per native tick");
            h.assertTrue(dark[0]-crossed[0]<=GoatmanVignette.DARK_AFTER+3,"the woods go quiet and night falls within seconds of the cousin coming in: "+(dark[0]-crossed[0])+" ticks");
        }).thenWaitUntil(()->h.assertTrue(panes.containsAll(expected),"that same disguised original physically circles and strikes all five separate side panes in the night: "+panes.size()+"/5 clock="+f.run().getInt("Clock"))).thenExecute(()->{
            h.assertTrue(f.run().getInt("Phase")==GoatmanVignette.VIGIL&&(!late||loaded[0]),"all five panes are struck on the night's circuit, including after the saved late-opened exchange");
            h.assertTrue(firstWord[0]>=0&&firstWord[0]-dark[0]<=GoatmanStalking.BRISK_ASSAULT_FROM+3&&words.size()>=2,"its words at the door start at once and continue while it circles: first after "+(firstWord[0]-dark[0])+" ticks, words="+words);
            TheOldestHouse.LOGGER.info("GOATMAN EXCHANGE PASSED: late={} in={} out={} panes={} original={} runner={}",late,inAt[0],outAt[0],panes.size(),impostor[0],runner[0]);
        }).thenSucceed();
    }
    private static Fixture hiddenFood;
    @AfterBatch(batch="goat_food_pose0493") public static void cleanHiddenFood(ServerLevel level){if(hiddenFood!=null){hiddenFood.close();hiddenFood=null;}}
    @GameTest(template="empty",batch="goat_food_pose0493",timeoutTicks=2400)
    public static void oldInvisibleServingsRegainTheirEntireNativePoseWithoutReplacingTheOriginal(GameTestHelper h){
        hiddenFood=new Fixture(h,50300);var f=hiddenFood;var p=f.nativePlayer("old_plate_pose");f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"native serving sections are loaded")).thenExecute(()->{
            var food=new ItemStack(GoatmanRegistry.BRAT.get());food.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("The original hidden serving"));
            var display=GoatmanWoods.served(f.l,f.b,0,food);var id=display.getUUID();var tag=display.saveWithoutId(new CompoundTag());
            var transform=tag.getCompound("transformation");var zero=new ListTag();for(int i=0;i<3;i++)zero.add(net.minecraft.nbt.FloatTag.valueOf(0));transform.put("scale",zero);tag.put("transformation",transform);tag.putFloat("view_range",0);tag.putString("item_display","none");display.load(tag);display.setInvisible(true);display.moveTo(f.b.getX(),f.b.getY()+.5,f.b.getZ()-61);display.getPersistentData().putBoolean("PlaceSetting0492",true);
            h.assertTrue(IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN).contains(display.position()),"the corrupted original remains in this scene's bounded native recovery volume");
            GoatmanWoods.fitPlaceSettings(f.l,f.b);var fixed=display.saveWithoutId(new CompoundTag());var pose=fixed.getCompound("transformation");
            h.assertTrue(display.getUUID().equals(id)&&GoatmanWoods.serving(f.l,f.b,0)==display&&ItemStack.matches(GoatmanWoods.food(f.l,display),food),"the saved repair keeps the actual serving UUID and every original item component");
            h.assertTrue(!display.isInvisible()&&fixed.getFloat("view_range")==1&&fixed.getString("item_display").equals("fixed")&&Math.abs(pose.getList("scale",5).getFloat(0)-.55)<.0001&&Math.abs(pose.getList("left_rotation",5).getFloat(0)+.70710677)<.0001&&pose.getList("translation",5).getFloat(1)==0&&display.position().distanceToSqr(GoatmanWoods.plate(0).add(f.b.getX(),f.b.getY()+.05,f.b.getZ()))<.000001,"the old checkpoint marker cannot preserve an invisible, zero-range, zero-scale or misplaced original");
        }).thenSucceed();
    }
    private static Fixture departedMeal;
    @AfterBatch(batch="goat_departed_meal0488") public static void departedMealDone(ServerLevel ignored){if(departedMeal!=null){departedMeal.close();departedMeal=null;}}
    @GameTest(template="empty",templateNamespace=TheOldestHouse.MOD_ID+"_wake",batch="goat_departed_meal0488",timeoutTicks=2400)
    public static void platesKeepTheOriginalFrankForAPeerAndClearOnlyAfterTheLastActualDeparture(GameTestHelper h){
        departedMeal=new Fixture(h,36000);var f=departedMeal;var reader=f.nativePlayer("supper_departure");var peer=f.nativePlayer("supper_remaining");f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"native meal and guest sections are ready")).thenExecute(()->{
            h.assertTrue(GoatmanVignette.enter(reader)&&GoatmanVignette.enter(peer),"both actual guests enroll");var run=f.run();f.cohort(run,List.of(reader,peer),0);run.putInt("Plated0464",1);run.putInt("EmptyPlates0465",0);run.putInt("BurntPlates0476",1);run.putBoolean("MealReady0465",true);f.run(run);
            GoatmanWoods.served(f.l,f.b,0,new ItemStack(GoatmanRegistry.BRAT.get()));
        }).thenIdle(2).thenExecute(()->{
            var original=f.l.getEntitiesOfClass(Display.ItemDisplay.class,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN),e->e.getTags().contains(GoatmanWoods.BRAT)&&e.getPersistentData().contains("Seat")).getFirst();var id=original.getUUID();var untouched=new ItemStack(Items.COOKED_BEEF,2);peer.getInventory().setItem(8,untouched);var custody=untouched.copy();
            GoatmanVignette.depart(reader);reader.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()+5.5);
            h.assertTrue(!original.isRemoved()&&id.equals(original.getUUID())&&f.run().getInt("Plated0464")==1&&f.run().getBoolean("MealReady0465"),"the remaining actual guest keeps the same physical meal and ready state");
            GoatmanVignette.depart(peer);peer.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()+5.5);
            h.assertTrue(original.isRemoved()&&f.run().getInt("Plated0464")==0&&f.run().getInt("BurntPlates0476")==0&&!f.run().getBoolean("MealReady0465"),"the last actual departure clears the physical frank and its stale plate flags");
            h.assertTrue(ItemStack.matches(peer.getInventory().getItem(8),custody),"plate cleanup preserves the guest's held food components and quantity");
        }).thenSucceed();
    }
    private static Fixture supper;
    @GameTest(template="empty",batch="goat_supper",timeoutTicks=2400)
    public static void freshPacketsOpenIntoFourRawFranksCookInOccupiedTimeAndPlayersServe(GameTestHelper h){
        supper=new Fixture(h,28600);var f=supper;var p=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the meal's native item and entity sections are ready")).thenExecute(()->{
        h.assertTrue(GoatmanVignette.enter(p),"the child joins a fresh evening");
        var r=f.run();h.assertTrue(GoatmanVignette.count(r)==8&&GoatmanVignette.fresh(r),"a fresh round stages eight apparent cousins with the new evening");
        r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",GoatmanVignette.BRISK_SUPPER-1);r.putInt("Expected",8);r.putInt("Pan",0);f.cohort(r,List.of(p),0);f.run(r);
        GoatmanVignette.stage(f.l,f.b,r);for(var c:f.cousins())h.assertTrue(!c.getBoundingBox().intersects(new AABB(Vec3.atLowerCornerOf(f.b.offset(-1,1,-56)),Vec3.atLowerCornerOf(f.b.offset(2,4,-52)))),"no starting cousin blocks the actual trailer doorway");
        h.assertTrue(f.l.getBlockState(f.b.offset(GoatmanWoods.COOLER)).is(GoatmanRegistry.COOLER.get()),"a real cooler stands beside the kitchen counter");
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);f.click(p,GoatmanWoods.STOVE);h.assertTrue(p.getMainHandItem().isEmpty()&&f.run().getInt("PacketsIssued0464")==0,"the empty stove directs the player to the cooler");f.click(p,GoatmanWoods.COOLER);
        h.assertTrue(p.getMainHandItem().is(GoatmanRegistry.FRANKS.get())&&f.run().getInt("PacketsIssued0464")==1,"one finite unopened pack is a real held object");
        f.click(p,GoatmanWoods.STOVE);h.assertTrue(p.getMainHandItem().is(GoatmanRegistry.RAW_FRANK.get())&&p.getMainHandItem().getCount()==4,"opening consumes the pack and yields exactly four raw franks");
        for(int i=0;i<4;i++)f.click(p,GoatmanWoods.STOVE);
        h.assertTrue(p.getMainHandItem().isEmpty()&&f.run().getList("Cooking0465",10).size()==4,"putting four raw originals in the pan consumes all four");
        var shown=f.l.getEntitiesOfClass(Display.ItemDisplay.class,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN),e->e.getTags().contains(GoatmanWoods.BRAT)&&e.getPersistentData().contains("Pan"));
        h.assertTrue(shown.size()==4,"all four loaded raw servings have native pan displays");
        var originalIds=shown.stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet());for(var d:shown)d.moveTo(f.b.getX()-5.8,f.b.getY()+2.1,f.b.getZ()-75.25);GoatmanWoods.cookingPan(f.l,f.b,f.run());
        for(var d:shown){var rel=f.rel(d);h.assertTrue(rel.x> -5&&rel.x< -4&&rel.z> -76&&rel.z< -75&&originalIds.contains(d.getUUID()),"existing displays move onto the griddle without replacing their identities");var eye=new Vec3(f.b.getX()-4.5,f.b.getY()+2.62,f.b.getZ()-74.5);var end=d.position().add(d.position().subtract(eye).normalize().scale(.8));var hit=f.l.clip(new net.minecraft.world.level.ClipContext(eye,end,net.minecraft.world.level.ClipContext.Block.OUTLINE,net.minecraft.world.level.ClipContext.Fluid.NONE,p));h.assertTrue(hit.getBlockPos().equals(f.b.offset(GoatmanWoods.PAN)),"aiming through the displayed food hits its actual interactive griddle, rather than the sink: "+hit.getBlockPos());}
        int left=f.run().getList("Cooking0465",10).getCompound(0).getInt("Left");GoatmanVignette.onLogout(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(p));p.moveTo(100,80,100);GoatmanVignette.tick(f.server);
        h.assertTrue(f.run().getList("Cooking0465",10).getCompound(0).getInt("Left")==left,"an empty scene cannot cook food or advance the meal");
        var data=LabyrinthData.get(f.server);var loaded=LabyrinthData.FACTORY.deserializer().apply(data.save(new CompoundTag(),f.l.registryAccess()),f.l.registryAccess());f.server.overworld().getDataStorage().set("the_oldest_house_labyrinth",loaded);f.indoors(p);GoatmanVignette.enter(p);
        h.runAfterDelay(GoatmanSupper.COOK_TICKS+4,()->{
            h.assertTrue(f.run().getInt("Clock")==GoatmanVignette.BRISK_SUPPER-1&&f.run().getList("CookedPan0465",10).size()==4,"the saved pan cooks once while the story waits for player plating");
            for(int i=0;i<4;i++)f.click(p,GoatmanWoods.STOVE);
            h.assertTrue(p.getInventory().countItem(GoatmanRegistry.BRAT.get())==4,"the player takes four cooked physical originals from the pan");
            var early=new net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start(p,p.getMainHandItem(),32);NeoForge.EVENT_BUS.post(early);
            h.assertTrue(early.isCanceled()&&p.getMainHandItem().getCount()==4,"a frank is not eaten before supper is on the plates, and trying keeps it");
            f.click(p,new BlockPos(-1,1,-61));f.click(p,new BlockPos(-1,1,-61));h.assertTrue(p.getMainHandItem().getCount()==3&&Integer.bitCount(f.run().getInt("Plated0464"))==1,"the same plate cannot consume a second frank");
            for(int i=1;i<4;i++)f.click(p,new BlockPos(i%2==0?-1:1,1,-61-2*(i/2)));
            f.click(p,GoatmanWoods.COOLER);h.assertTrue(p.getMainHandItem().is(GoatmanRegistry.FRANKS.get()),"the second pack stays sealed until opened");f.click(p,GoatmanWoods.STOVE);for(int i=0;i<4;i++)f.click(p,GoatmanWoods.STOVE);
            GoatmanVignette.hurry(f.l,f.b);h.assertTrue(Integer.bitCount(f.run().getInt("Plated0464"))==4,"cousin arrivals do not fill any plates");
        });
        h.runAfterDelay(GoatmanSupper.COOK_TICKS*2+9,()->{
            var round=f.run();var pan=round.getList("CookedPan0465",10);h.assertTrue(pan.size()==4&&pan.getCompound(0).contains("Heat"),"the second pan has cooked and keeps heating on the griddle");
            pan.getCompound(0).putInt("Heat",GoatmanSupper.BURN_TICKS-1);round.put("CookedPan0465",pan);f.run(round);
        });
        h.runAfterDelay(GoatmanSupper.COOK_TICKS*2+12,()->{
            var pan=f.run().getList("CookedPan0465",10);
            h.assertTrue(pan.getCompound(0).getBoolean(GoatmanSupper.BURNT)&&!pan.getCompound(1).getBoolean(GoatmanSupper.BURNT)&&GoatmanSupper.smelled(f.run(),f.l.getGameTime()),"one frank left on the griddle burns on the occupied clock and the cousins smell it; the others do not");
            for(int i=0;i<4;i++)f.click(p,GoatmanWoods.STOVE);
            int burntHeld=0;for(int s=0;s<p.getInventory().getContainerSize();s++)if(GoatmanSupper.burnt(p.getInventory().getItem(s)))burntHeld+=p.getInventory().getItem(s).getCount();
            h.assertTrue(burntHeld==1&&p.getInventory().countItem(GoatmanRegistry.BRAT.get())==4,"the burnt frank comes off the griddle burnt, beside three good ones");
            for(int i=4;i<8;i++){
                if(p.getMainHandItem().isEmpty())for(int s=0;s<9;s++)if(p.getInventory().getItem(s).is(GoatmanRegistry.BRAT.get())){p.getInventory().selected=s;break;}
                f.click(p,new BlockPos(i%2==0?-1:1,1,-61-2*(i/2)));
            }
            h.assertTrue(GoatmanSupper.ready(f.run())&&Integer.bitCount(f.run().getInt("Plated0464"))==8&&Integer.bitCount(f.run().getInt("BurntPlates0476"))==1,"the player plates all eight cooked franks, and the burnt one still counts and stays burnt on its plate: plated="+f.run().getInt("Plated0464")+" empty="+f.run().getInt("EmptyPlates0465")+" burnt="+f.run().getInt("BurntPlates0476")+" held="+p.getMainHandItem());
            var plates=f.l.getEntitiesOfClass(Display.ItemDisplay.class,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN),e->e.getTags().contains(GoatmanWoods.BRAT)&&e.getPersistentData().contains("Seat"));
            h.assertTrue(plates.stream().filter(d->GoatmanSupper.burnt(ItemStack.parseOptional(f.l.registryAccess(),d.saveWithoutId(new CompoundTag()).getCompound("item")))).count()==1,"the plate shows the burnt frank that was put on it");
            var plated=new ItemStack(GoatmanRegistry.BRAT.get());net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,plated,t->t.putUUID(GoatmanVignette.ROUND,f.run().getUUID("Id")));
            var late=new net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start(p,plated,32);NeoForge.EVENT_BUS.post(late);
            h.assertTrue(!late.isCanceled(),"once supper is plated a spare frank can be eaten");
            f.click(p,GoatmanWoods.COOLER);h.assertTrue(f.run().getInt("PacketsIssued0464")==2&&p.getInventory().countItem(GoatmanRegistry.FRANKS.get())==0,"the saved wrappers cannot replenish supplies");
        });
        h.runAfterDelay(GoatmanSupper.COOK_TICKS*2+18,()->{h.assertTrue(f.run().getInt("Clock")>=GoatmanVignette.BRISK_SUPPER,"supper advances after the actual plating actions");h.succeed();});
        });
    }
    @AfterBatch(batch="goat_supper") public static void supperDone(ServerLevel level){if(supper!=null){supper.close();supper=null;}}
    private static Fixture plating;
    @AfterBatch(batch="goat_plating0480") public static void platingDone(ServerLevel level){if(plating!=null){plating.close();plating=null;}}
    @GameTest(template="empty",batch="goat_plating0480",timeoutTicks=2400)
    public static void actualGriddleFranksPlateThroughBlockAirAndCousinClicksWithoutEatingOrLosingTheirChar(GameTestHelper h){
        plating=new Fixture(h,32600);var f=plating;var p=f.nativePlayer("supper_aim_reader");f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"native supper and entity sections are ready")).thenExecute(()->{
            GoatmanVignette.enter(p);var r=f.run();r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",GoatmanVignette.BRISK_SUPPER-1);r.putInt("Expected",8);f.cohort(r,List.of(p),0);f.run(r);GoatmanVignette.stage(f.l,f.b,r);
            f.click(p,GoatmanWoods.COOLER);f.click(p,GoatmanWoods.STOVE);for(int i=0;i<4;i++)f.click(p,GoatmanWoods.STOVE);
        }).thenWaitUntil(()->h.assertTrue(f.run().getList("CookedPan0465",10).size()==4,"the actual raw originals finish on the occupied griddle")).thenExecute(()->{
            var r=f.run();var pan=r.getList("CookedPan0465",10);pan.getCompound(3).putInt("Heat",GoatmanSupper.BURN_TICKS-1);r.put("CookedPan0465",pan);f.run(r);
        }).thenWaitUntil(()->h.assertTrue(f.run().getList("CookedPan0465",10).getCompound(3).getBoolean(GoatmanSupper.BURNT),"one original burns on the real griddle")).thenExecute(()->{
            for(int i=0;i<4;i++)f.click(p,GoatmanWoods.STOVE);h.assertTrue(p.getInventory().countItem(GoatmanRegistry.BRAT.get())==4,"four actual griddle servings enter the inventory");
            for(int i=0;i<p.getInventory().getContainerSize();i++){var item=p.getInventory().getItem(i);if(item.is(GoatmanRegistry.BRAT.get()))h.assertTrue(item.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag().getUUID(GoatmanVignette.ROUND).equals(f.run().getUUID("Id")),"cooking and blackening preserve the original supper marker");}
            h.assertTrue(GoatmanVignette.childScale(p)&&p.getAttributeValue(Attributes.SCALE)<.75&&p.getEyeY()-p.getY()<1.2,"the connected reader's native eye and body have child scale: "+(p.getEyeY()-p.getY()));
            for(var c:f.cousins())c.moveTo(f.b.getX()+6,f.b.getY(),f.b.getZ()-46);
            aimAtPlate(f,p,0,false,0);var original=p.getMainHandItem().get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,p.getMainHandItem(),t->t.putUUID(GoatmanVignette.ROUND,UUID.randomUUID()));
            p.gameMode.useItem(p,f.l,p.getMainHandItem(),InteractionHand.MAIN_HAND);h.assertTrue(f.run().getInt("Plated0464")==0&&p.getInventory().countItem(GoatmanRegistry.BRAT.get())==4,"cooked food from a different round cannot fill this supper's plates");p.getMainHandItem().set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,original);
            p.moveTo(f.b.getX()-6.5,f.b.getY()+1,GoatmanWoods.plate(0).z+f.b.getZ());p.lookAt(EntityAnchorArgument.Anchor.EYES,GoatmanWoods.plate(0).add(f.b.getX(),f.b.getY(),f.b.getZ()));p.gameMode.useItem(p,f.l,p.getMainHandItem(),InteractionHand.MAIN_HAND);h.assertTrue(f.run().getInt("Plated0464")==0&&p.getInventory().countItem(GoatmanRegistry.BRAT.get())==4,"a visible plate beyond native reach cannot be served");
            aimAtPlate(f,p,0,false,0);var block=f.l.clip(new ClipContext(p.getEyePosition(),p.getEyePosition().add(p.getLookAngle().scale(p.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE))),ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
            h.assertTrue(block.getType()==HitResult.Type.BLOCK,"aiming through the first displayed plate hits its native support");
            var used=p.gameMode.useItemOn(p,f.l,p.getMainHandItem(),InteractionHand.MAIN_HAND,block);h.assertTrue(used.consumesAction()&&(f.run().getInt("Plated0464")&1)!=0&&p.getInventory().countItem(GoatmanRegistry.BRAT.get())==3,"the full native block-use path serves exactly one cooked original");
            aimAtPlate(f,p,1,true,.08);var ray=f.l.clip(new ClipContext(p.getEyePosition(),p.getEyePosition().add(p.getLookAngle().scale(p.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE))),ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
            h.assertTrue(ray.getType()==HitResult.Type.MISS,"aiming at the visible plate's upper edge can miss the slab beneath it: eye="+p.getEyePosition()+", look="+p.getLookAngle()+", hit="+ray.getBlockPos()+" at "+ray.getLocation());
            var wall=f.b.offset(2,2,-61);f.l.setBlock(wall,Blocks.STONE.defaultBlockState(),3);p.gameMode.useItem(p,f.l,p.getMainHandItem(),InteractionHand.MAIN_HAND);h.assertTrue(p.getInventory().countItem(GoatmanRegistry.BRAT.get())==3&&f.run().getInt("Plated0464")==1,"an intervening native wall cannot be served through");f.l.setBlock(wall,Blocks.AIR.defaultBlockState(),3);
            p.gameMode.useItem(p,f.l,p.getMainHandItem(),InteractionHand.MAIN_HAND);h.assertTrue((f.run().getInt("Plated0464")&2)!=0&&p.getInventory().countItem(GoatmanRegistry.BRAT.get())==2,"the native item-use fallback reaches the visible plate before eating starts");
            p.gameMode.useItem(p,f.l,p.getMainHandItem(),InteractionHand.MAIN_HAND);h.assertTrue(p.getInventory().countItem(GoatmanRegistry.BRAT.get())==2,"a second packet cannot consume another frank for the same plate");
            var cousin=f.cousins().getFirst();aimAtPlate(f,p,2,false,0);var at=GoatmanWoods.plate(2).add(f.b.getX(),f.b.getY(),f.b.getZ());cousin.moveTo(f.b.getX()-2.2,f.b.getY()+1,at.z);var intercept=cousin.getBoundingBox().clip(p.getEyePosition(),at);h.assertTrue(intercept.isPresent(),"the native cousin body intercepts a ray aimed at the next plate");
            var touch=p.interactOn(cousin,InteractionHand.MAIN_HAND);h.assertTrue(touch.consumesAction()&&(f.run().getInt("Plated0464")&4)!=0&&p.getInventory().countItem(GoatmanRegistry.BRAT.get())==1,"the native entity-use path serves the intended plate rather than swallowing the click");
            for(int i=0;i<9;i++)if(GoatmanSupper.burnt(p.getInventory().getItem(i))){var burnt=p.getInventory().getItem(i);p.setItemInHand(InteractionHand.OFF_HAND,burnt);p.getInventory().setItem(i,ItemStack.EMPTY);break;}
            aimAtPlate(f,p,3,true,0);at=GoatmanWoods.plate(3).add(f.b.getX(),f.b.getY(),f.b.getZ());cousin.moveTo(f.b.getX()+2.3,f.b.getY()+1,at.z);intercept=cousin.getBoundingBox().clip(p.getEyePosition(),at);h.assertTrue(intercept.isPresent()&&GoatmanSupper.burnt(p.getOffhandItem()),"the off-hand still holds the actual burnt griddle original behind an entity hit");
            var specific=new PlayerInteractEvent.EntityInteractSpecific(p,InteractionHand.OFF_HAND,cousin,intercept.orElseThrow().subtract(cousin.position()));NeoForge.EVENT_BUS.post(specific);
            h.assertTrue(specific.isCanceled()&&specific.getCancellationResult()==InteractionResult.SUCCESS&&p.getOffhandItem().isEmpty()&&p.getInventory().countItem(GoatmanRegistry.BRAT.get())==0,"the specific native entity click consumes exactly the off-hand serving");
            h.assertTrue(f.run().getInt("Plated0464")==15&&f.run().getInt("BurntPlates0476")==8,"all four cooked originals reach their intended plates and the burnt one keeps its char");
            for(int seat=0;seat<4;seat++){var display=GoatmanWoods.serving(f.l,f.b,seat);var item=GoatmanWoods.food(f.l,display);var displayAt=GoatmanWoods.plate(seat).add(f.b.getX(),f.b.getY()+.05,f.b.getZ());var tag=display.saveWithoutId(new CompoundTag());
                h.assertTrue(display.position().distanceToSqr(displayAt)<.000001&&item.getCount()==1&&GoatmanSupper.burnt(item)==(seat==3)&&tag.getString("item_display").equals("fixed")&&Math.abs(tag.getCompound("transformation").getList("scale",5).getFloat(0)-.55)<.0001,"the actual original display keeps the native reviewed pose, scale and visible food: "+seat);
            }
            var picked=GoatmanWoods.serving(f.l,f.b,1);var exact=GoatmanWoods.food(f.l,picked).copy();aimAtPlate(f,p,1,true,.08);
            h.assertTrue(p.getMainHandItem().isEmpty(),"the reader reaches for the actual serving with an empty hand");
            p.gameMode.useItem(p,f.l,ItemStack.EMPTY,InteractionHand.MAIN_HAND);
            h.assertTrue(picked.isRemoved()&&p.getInventory().items.stream().anyMatch(item->ItemStack.matches(item,exact)),"the native air-use pickup returns the exact original food components");h.succeed();
        });
    }
    private static void aimAtPlate(Fixture f,ServerPlayer p,int seat,boolean east,double height){var plate=GoatmanWoods.plate(seat).add(f.b.getX(),f.b.getY(),f.b.getZ());p.moveTo(f.b.getX()+(east?3.5:-3.5),f.b.getY()+1,plate.z);p.setDeltaMovement(Vec3.ZERO);p.lookAt(EntityAnchorArgument.Anchor.EYES,plate.add(0,height,0));}
    @GameTest(template="empty") public static void woodsAppendWithoutMovingOldRoomsOrReinterpretingLeaks(GameTestHelper h){
        for(int y:new int[]{65,80,150,250}){
            var origin=new BlockPos(100,y,100);var b=LabyrinthPlaces.base(origin,LabyrinthPlace.GOATMAN);var slot=LabyrinthPlaces.slotBounds(origin,LabyrinthPlace.GOATMAN);
            h.assertTrue(slot.isInside(b.offset(-23,-1,-82))&&slot.isInside(b.offset(23,13,0)),"woods and trailer fit their native slot at manor height "+y);
        }
        h.assertTrue(LabyrinthPlace.PHONE_CANOE.slot()==30&&LabyrinthPlace.GOATMAN.slot()==31&&DoorBleed.own(LabyrinthPlace.PHONE_CANOE)==DoorBleed.PHONE_CANOE&&DoorBleed.own(LabyrinthPlace.GOATMAN)==DoorBleed.GOATMAN,"the new site appends to the existing saved layout, and each has its own bleed at its door");
        h.assertTrue(WitnessAccount.REQUIRED==WitnessPool.REQUIRED&&WitnessAccount.Story.values().length==WitnessPool.SOURCES,"the expanded sixty-one-source pool requires forty-six personal resolutions");h.succeed();
    }
    static final class Fixture implements AutoCloseable {
        final GameTestHelper h;final net.minecraft.server.MinecraftServer server;final ServerLevel l;final BlockPos origin,b;
        final HouseSavedData oldHouse;final LabyrinthData oldData;final MotherCollection oldMother;final boolean keep;
        final List<ServerPlayer> players=new ArrayList<>();final NativeTestChunks chunks=new NativeTestChunks();
        final Set<ServerPlayer> nativePlayers=new HashSet<>();
        Fixture(GameTestHelper h,int coordinate){
            this.h=h;server=h.getLevel().getServer();l=HouseTestLevel.get(server);origin=new BlockPos(coordinate,80,coordinate);
            oldHouse=HouseSavedData.get(server);oldData=LabyrinthData.get(server);oldMother=MotherCollection.get(server);keep=l.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY);
            // The fixture authors its own native terrain. A background Overworld copy would
            // overwrite the home floor while the haunting awaits loaded entity sections.
            var house=new HouseSavedData();house.markSpawned(origin);house.markInteriorInitialized();server.overworld().getDataStorage().set("the_oldest_house",house);
            var data=new LabyrinthData();data.setBuilt(LabyrinthBuilder.VERSION,origin);server.overworld().getDataStorage().set("the_oldest_house_labyrinth",data);
            server.overworld().getDataStorage().set("the_oldest_house_mother",new MotherCollection());
            b=LabyrinthPlaces.base(origin,LabyrinthPlace.GOATMAN);GoatmanVignette.build(server,l,b);LabyrinthBuilder.registerDoors(data,LabyrinthPlace.GOATMAN,b);IndianLakeRooms.keepLoaded(l,b,LabyrinthPlace.GOATMAN);
        }
        void finishedCamper(){HouseFurnishings.decorate(l,b,LabyrinthPlace.GOATMAN);VignetteArchitecture.decorateOnce(l,origin,LabyrinthPlace.GOATMAN);}
        ServerPlayer player(){var p=h.makeMockServerPlayerInLevel();p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);p.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-.5,180,0);p.hasChangedDimension();players.add(p);return p;}
        ServerPlayer nativePlayer(String name){var p=NativeTestPlayers.survival(h,name);p.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-.5,180,0);p.hasChangedDimension();players.add(p);nativePlayers.add(p);return p;}
        void at(ServerPlayer p,double progress){p.moveTo(GoatmanWoods.path(progress).add(b.getX(),b.getY(),b.getZ()));}
        /** On the trail facing the way it goes, as a reader walking it does. */
        void walk(ServerPlayer p,double progress){var to=GoatmanWoods.path(progress+1).subtract(GoatmanWoods.path(progress));p.moveTo(GoatmanWoods.path(progress).add(b.getX(),b.getY(),b.getZ()));p.setYRot((float)Math.toDegrees(Math.atan2(-to.x,to.z)));p.setXRot(0);p.setYHeadRot(p.getYRot());}
        /** Inside, by the table, looking up the trailer away from the door. */
        void indoors(ServerPlayer p){p.moveTo(b.getX()+.5,b.getY()+1,b.getZ()-58.5,180,0);}
        CompoundTag run(){return GoatmanVignette.run(LabyrinthData.get(server));}
        void run(CompoundTag r){LabyrinthData data=LabyrinthData.get(server);CompoundTag all=data.state(GoatmanVignette.ID);all.put("Run",r);data.setState(GoatmanVignette.ID,all);}
        List<GoatmanChild> children(){return l.getEntitiesOfClass(GoatmanChild.class,IndianLakeRooms.bounds(b,LabyrinthPlace.GOATMAN));}
        List<GoatmanChild> cousins(){return children().stream().filter(c->!c.girl()&&c.getPersistentData().getInt(GoatmanVignette.INDEX)>=0).toList();}
        Optional<GoatmanChild> cousin(int i){return cousins().stream().filter(c->c.getPersistentData().getInt(GoatmanVignette.INDEX)==i).findFirst();}
        Vec3 rel(Entity e){return e.position().subtract(b.getX(),b.getY(),b.getZ());}
        /** 0.4.150: the readers came after the camp was reached, so none stands in for a cousin, none goes for gas, and every cousin is staged. */
        static void extras(CompoundTag r){r.remove(GoatmanVignette.PLAYED);r.remove(GoatmanVignette.GAS);r.remove(GoatmanVignette.GAS_NAME);var cohort=r.getCompound("Cohort");for(var key:cohort.getAllKeys())cohort.getCompound(key).remove(GoatmanVignette.PLAYS);r.put("Cohort",cohort);}
        void cohort(CompoundTag r,List<ServerPlayer> participants,int vigil){
            var cohort=r.getCompound("Cohort");for(var p:participants){var own=cohort.getCompound(p.getUUID().toString());own.putBoolean("Active",true);own.putBoolean("Arrived",true);own.putBoolean("GirlGone",true);own.putBoolean("Greeted",true);own.putInt("Vigil",vigil);cohort.put(p.getUUID().toString(),own);indoors(p);}
            r.put("Cohort",cohort);
        }
        /** Dusk at the given clock: everyone has arrived, the pan was filled for them, and the cousin who went for gas is gone. */
        void evening(List<ServerPlayer> participants,int clock){
            var r=run();r.remove("Fresh0465");r.remove("Cousins0464");r.remove("PlayerServes0464");r.putInt("Wrong",r.getInt("Wrong")%5);r.putInt("Runner",(r.getInt("Wrong")+1)%5);cousins().forEach(Entity::discard);r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",clock);int pan=4+participants.size();
            r.putInt("Expected",pan);r.putInt("Pan",pan);r.putInt("PanFor",pan);r.putInt("RunnerState",clock>GoatmanVignette.RUNNER_LEAVES?GoatmanVignette.R_AWAY:GoatmanVignette.R_HOME);
            cohort(r,participants,0);run(r);GoatmanVignette.stage(l,b,r);GoatmanWoods.pan(l,b,pan);
        }
        /** Night at the given clock, the thing at the door and the cousin who went for gas in. */
        void night(List<ServerPlayer> participants,int clock,boolean windowShut){
            var r=run();if(r.contains("Cousins0464")){r.remove("Fresh0465");r.remove("Cousins0464");r.remove("PlayerServes0464");r.putInt("Wrong",r.getInt("Wrong")%5);r.putInt("Runner",(r.getInt("Wrong")+1)%5);cousins().forEach(Entity::discard);}
            r.putInt("Phase",GoatmanVignette.VIGIL);r.putInt("Clock",clock);r.putInt("ExtraState",GoatmanVignette.X_DOOR);r.putInt("RunnerState",GoatmanVignette.R_INSIDE);r.putInt("Expected",4+participants.size());
            cohort(r,participants,clock);run(r);GoatmanWoods.atmosphere(l,b,true);GoatmanWoods.door(l,b,false);GoatmanWoods.setWindow(l,b,windowShut);GoatmanVignette.stage(l,b,r);
        }
        void click(ServerPlayer p,BlockPos rel){BlockPos at=b.offset(rel);
            if(GoatmanWoods.tableSupport(l.getBlockState(at)))for(int i=0;i<GoatmanVignette.expectedCount(run());i++){
                var plate=GoatmanWoods.plate(i).add(b.getX(),b.getY(),b.getZ());if(!BlockPos.containing(plate).below().equals(at))continue;
                aimAtPlate(this,p,i,i%2!=0,0);var ray=l.clip(new ClipContext(p.getEyePosition(),p.getEyePosition().add(p.getLookAngle().scale(p.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE))),ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
                if(ray.getType()==HitResult.Type.BLOCK){p.gameMode.useItemOn(p,l,p.getMainHandItem(),InteractionHand.MAIN_HAND,ray);return;}p.gameMode.useItem(p,l,p.getMainHandItem(),InteractionHand.MAIN_HAND);return;
            }
            NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(Vec3.atCenterOf(at),Direction.SOUTH,at,false)));
        }
        /** The whole native interaction: the event, then the block's own use. */
        void use(ServerPlayer p,BlockPos rel){BlockPos at=b.offset(rel);p.gameMode.useItemOn(p,l,ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(at),Direction.WEST,at,false));}
        public void close(){
            chunks.close();
            for(var p:players){GoatmanHaunt.leave(p);GoatmanHaunt.vanish(p,null);GoatmanVignette.depart(p);TallyCounterItem.forget(p.getUUID());if(nativePlayers.contains(p))NativeTestPlayers.remove(p);else if(server.getPlayerList().getPlayers().contains(p))server.getPlayerList().remove(p);else p.discard();}
            AABB bounds=IndianLakeRooms.bounds(b,LabyrinthPlace.GOATMAN);for(var e:l.getEntitiesOfClass(Entity.class,bounds,e->e instanceof GoatmanChild||e instanceof GoatmanFigure||e instanceof Display||e instanceof Wolf||e instanceof Zombie||e instanceof net.minecraft.world.entity.item.ItemEntity))e.discard();
            for(int x=((int)bounds.minX-1)>>4;x<=((int)bounds.maxX+1)>>4;x++)for(int z=((int)bounds.minZ-1)>>4;z<=((int)bounds.maxZ+1)>>4;z++)l.getChunkSource().removeRegionTicket(TicketType.PORTAL,new ChunkPos(x,z),3,b);
            l.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(keep,server);
            server.overworld().getDataStorage().set("the_oldest_house",oldHouse);server.overworld().getDataStorage().set("the_oldest_house_labyrinth",oldData);server.overworld().getDataStorage().set("the_oldest_house_mother",oldMother);LabyrinthBuilder.clearAll();LabyrinthDoors.clearAll();
        }
    }
    private static Fixture fearNight;
    @AfterBatch(batch="goat_fear0472") public static void cleanFearNight(ServerLevel l){if(fearNight!=null){fearNight.close();fearNight=null;}}
    @GameTest(template="empty",batch="goat_fear0472",timeoutTicks=5000)
    public static void actualNightfallKeepsDistinctCousinsMovingAndGivesTheOutsideVoicePriority(GameTestHelper h){
        fearNight=new Fixture(h,31600);var f=fearNight;var p=f.player();var q=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        var demands=new HashSet<Integer>();var lines=new HashSet<Integer>();var ids=new HashSet<UUID>();var paced=new ArrayList<Vec3>();boolean[] begun={false};
        h.onEachTick(()->{
            if(!begun[0])return;var r=f.run();var packet=GoatmanVignette.scenePayload(r);
            if(packet.demand()>=101){demands.add(packet.demand());h.assertTrue(packet.cousinLine()==0&&packet.cousinRemaining()==0,"the Goatman voice has exclusive subtitle priority");}
            if(packet.cousinLine()>0)lines.add(packet.cousinLine());
            f.cousins().stream().filter(c->c.fear()==GoatmanFear.PACE).findFirst().ifPresent(c->{if(r.getInt("Clock")%40==0)paced.add(c.position());});
        });
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the complete actual scene is natively loaded")).thenExecute(()->{
            GoatmanVignette.enter(p);GoatmanVignette.enter(q);var r=f.run();Fixture.extras(r);r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",GoatmanVignette.BRISK_SUPPER+300);r.putBoolean("CalledIn04123",true);r.putInt("SupperAt04123",GoatmanVignette.BRISK_SUPPER);r.putInt("ExtraState",GoatmanVignette.X_FIRE);r.putInt("RunnerState",GoatmanVignette.R_INSIDE);f.cohort(r,List.of(p,q),0);f.run(r);GoatmanVignette.stage(f.l,f.b,r);
            GoatmanWoods.door(f.l,f.b,true);GoatmanVignette.hurry(f.l,f.b);ids.addAll(f.cousins().stream().map(Entity::getUUID).toList());GoatmanWoods.setWindow(f.l,f.b,true);GoatmanWoods.door(f.l,f.b,false);begun[0]=true;
        }).thenWaitUntil(()->h.assertTrue(f.run().getInt("Phase")==GoatmanVignette.VIGIL&&f.run().getInt("DemandStage0465")==3,"with the cousin safely in, the evening goes quiet and the night's third word is spoken")).thenExecute(()->{
            var roles=f.cousins().stream().map(GoatmanChild::fear).filter(role->role>0).collect(java.util.stream.Collectors.toSet());
            h.assertTrue(roles.size()==7&&f.cousins().stream().filter(GoatmanChild::cowering).count()==0,"seven real cousins are afraid but still upright before the later demands: "+roles);
            h.assertTrue(paced.size()>2&&paced.stream().anyMatch(at->at.distanceToSqr(paced.getFirst())>4),"the frightened pacer keeps physically moving in the clear aisle");
            h.assertTrue(ids.equals(f.cousins().stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet())),"the entire sequence preserves all eight original cast UUIDs");
            var shivering=f.cousins().stream().filter(c->c.fear()==GoatmanFear.TREMBLE).findFirst().orElseThrow();var saved=shivering.saveWithoutId(new CompoundTag());var restored=GoatmanRegistry.CHILD.get().create(f.l);restored.load(saved);
            h.assertTrue(restored.fear()==shivering.fear()&&restored.fearStage()==shivering.fearStage()&&restored.skin()==shivering.skin()&&restored.getUUID().equals(shivering.getUUID()),"native actor serialization keeps its own reaction stage, gesture and identity");
        }).thenWaitUntil(()->h.assertTrue(f.run().getInt("DemandStage0465")>=5,"the later demands escalate the same cousins to terror")).thenExecute(()->{
            h.assertTrue(f.cousins().stream().filter(c->c.fearStage()==GoatmanFear.TERROR).count()==7&&f.cousins().stream().filter(GoatmanChild::cowering).count()==1,"terror has seven distinct behaviors, with only one cousin covering their ears");
        }).thenWaitUntil(()->h.assertTrue(f.run().getBoolean("AssaultDone0465")&&GoatmanStalking.circuitDone(f.run()),"all physical circuit legs and the independent door assault finish from normal nightfall")).thenExecute(()->{
            // 0.4.123: a brisk night is about a minute long, its words closer together; the cousins still talk between them.
            h.assertTrue(demands.size()==7&&lines.size()>=4,"all seven priority demands and continued distinct cousin dialogue reach the real scene packets: "+demands+" / "+lines);
            h.assertTrue(f.run().getInt("ImpactSerial0472")>=15&&f.run().getInt("FinalBlows0465")>=6,"the one native body produces the surrounding knocks and final hard impacts (0.4.121: far fewer of them)");
            h.assertTrue(!WitnessAccount.has(LabyrinthData.get(f.server),p.getUUID(),WitnessAccount.Story.GOATMAN),"fear and dialogue do not award the unfinished vigil");h.succeed();
        });
    }
    /** 0.4.118: nobody says the door is being knocked or pushed until something has actually knocked on it. */
    @GameTest(template="empty")
    public static void nobodyTalksAboutTheDoorUntilSomethingKnocksOnIt(GameTestHelper h){
        var children=new ArrayList<GoatmanChild>();for(int i=0;i<8;i++){var c=GoatmanRegistry.CHILD.get().create(h.getLevel());h.assertTrue(c!=null,"a native cousin exists");c.getPersistentData().putInt(GoatmanVignette.INDEX,i);children.add(c);}
        var run=new CompoundTag();run.putInt("Wrong",0);GoatmanFear.begin(run);run.putInt("FearAge0472",400);var before=new HashSet<Integer>();var after=new HashSet<Integer>();
        for(int t=0;t<3000;t++){GoatmanFear.tick(run,children,t);int line=run.getInt("FearLine0472");if(line>0)before.add(line);}
        h.assertTrue(!before.isEmpty()&&before.stream().noneMatch(n->n==2||n==3||n>=19&&n<=21),"no line about knocking or the door pushing back before a knock: "+before);
        run.putBoolean(GoatmanFear.DOOR_KNOCKED,true);for(int t=3000;t<6000;t++){GoatmanFear.tick(run,children,t);int line=run.getInt("FearLine0472");if(line>0)after.add(line);}
        h.assertTrue(after.stream().anyMatch(n->n==3||n==21),"after the first knock the door lines come back: "+after);h.succeed();
    }
    @GameTest(template="empty")
    public static void deferredCousinWordsSurviveAPriorityDemandAndTheActualPacketCodec(GameTestHelper h){
        var r=new CompoundTag();r.putInt("Phase",GoatmanVignette.VIGIL);r.putInt("Clock",110);r.putInt("Demand",104);r.putInt("DemandAt",100);r.putInt("FearLine0472",7);r.putInt("FearAt0472",105);
        r.putBoolean("HorrorStarted0472",true);r.putInt("FearAge0472",110);r.putInt("FearAtAge0472",105);
        GoatmanFear.tick(r,List.of(),110);var priority=GoatmanVignette.scenePayload(r);
        h.assertTrue(priority.demand()==104&&priority.cousinLine()==0&&r.getInt("FearPending0472")==7,"a demand suppresses and queues the interrupted cousin's actual words");
        var saved=r.copy();saved.putInt("Clock",201);GoatmanFear.tick(saved,List.of(),201);var resumed=GoatmanVignette.scenePayload(saved);
        h.assertTrue(resumed.demand()==0&&resumed.cousinLine()==7&&resumed.cousinRemaining()==94,"the queued cousin resumes its actual remaining lease after the voice and saved-state reload, so repeated demands cannot starve subsequent replies");
        var buffer=io.netty.buffer.Unpooled.buffer();try{io.github.knaitoe.theoldesthouse.network.GoatmanScenePayload.STREAM_CODEC.encode(buffer,resumed);h.assertTrue(resumed.equals(io.github.knaitoe.theoldesthouse.network.GoatmanScenePayload.STREAM_CODEC.decode(buffer)),"the native packet codec carries both priority and cousin subtitle leases exactly");}finally{buffer.release();}
        h.succeed();
    }
    private static Fixture confusion,pressure;
    @AfterBatch(batch="goat_confusion0472") public static void cleanConfusion(ServerLevel l){if(confusion!=null){confusion.close();confusion=null;}}
    @AfterBatch(batch="goat_pressure0472") public static void cleanPressure(ServerLevel l){if(pressure!=null){pressure.close();pressure=null;}}
    @GameTest(template="empty",batch="goat_confusion0472",timeoutTicks=2400)
    public static void anActualDepartureStartsQuestionsAndTheReturnedCousinGetsAResponse(GameTestHelper h){
        confusion=new Fixture(h,32200);var f=confusion;var p=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        var lines=new HashSet<Integer>();boolean[] begun={false},opened={false};
        h.onEachTick(()->{if(begun[0]){int line=GoatmanVignette.scenePayload(f.run()).cousinLine();if(line>0)lines.add(line);}});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the real departure scene is loaded")).thenExecute(()->{
            // 0.4.123: supper is on the table and he is due back from the truck; the door has been pulled to.
            GoatmanVignette.enter(p);var r=f.run();r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",1000);r.putInt("SupperAt04123",1001-GoatmanVignette.TABLE_BACK);r.putBoolean("CalledIn04123",true);r.putBoolean("Shut04123",true);r.putBoolean("MealReady0465",true);
            r.putInt("ExtraState",GoatmanVignette.X_SUPPER);r.putInt("RunnerState",GoatmanVignette.R_AWAY);f.cohort(r,List.of(p),0);f.run(r);GoatmanVignette.stage(f.l,f.b,r);GoatmanVignette.hurry(f.l,f.b);GoatmanWoods.door(f.l,f.b,false);
            h.assertTrue(GoatmanFear.stage(f.run())==0&&GoatmanVignette.scenePayload(f.run()).cousinLine()==0&&f.cousins().stream().noneMatch(c->c.fear()>0||c.cowering()),"ordinary supper has no premature frightened dialogue or hiding");begun[0]=true;
        }).thenWaitUntil(()->h.assertTrue(f.run().getInt("RunnerState")==GoatmanVignette.R_KNOCKING&&f.run().getInt("Demand")<0,"he comes back up the trail and knocks, asking in his own voice to be let in")).thenExecute(()->{
            h.assertTrue(GoatmanFear.stage(f.run())==0,"his knock alone frightens nobody");f.indoors(p);f.use(p,GoatmanWoods.DOOR);opened[0]=true;
        }).thenWaitUntil(()->h.assertTrue(lines.contains(22),"the actual kid running out past him triggers 'Who just ran out, then?'")).thenExecute(()->{
            h.assertTrue(GoatmanFear.stage(f.run())==GoatmanFear.CONFUSION&&f.cousins().stream().noneMatch(GoatmanChild::cowering),"the first disturbance starts questions rather than terror");
            var data=LabyrinthData.get(f.server);var loaded=LabyrinthData.FACTORY.deserializer().apply(data.save(new CompoundTag(),f.l.registryAccess()),f.l.registryAccess());f.server.overworld().getDataStorage().set("the_oldest_house_labyrinth",loaded);
            var queue=Arrays.stream(f.run().getIntArray("FearQueue0472")).boxed().toList();
            h.assertTrue(f.run().getBoolean("FearDeparture0472")&&queue.containsAll(List.of(23,24)),"the remaining contradictory reactions survive native world-state reload: "+queue);
        }).thenWaitUntil(()->h.assertTrue(lines.containsAll(Set.of(22,23,24)),"children continue: you were just here; who came back in?")).thenWaitUntil(()->h.assertTrue(lines.contains(26)&&f.run().getInt("RunnerState")==GoatmanVignette.R_INSIDE,"the cousin's actual admission prompts a reaction to his return")).thenExecute(()->{
            h.assertTrue(opened[0]&&f.run().getInt("Phase")==GoatmanVignette.VIGIL&&f.run().getInt("Demand")>=101,"the questions carry on into the night, under the thing's own words at the door");h.succeed();
        });
    }
    @GameTest(template="empty",templateNamespace=TheOldestHouse.MOD_ID+"_goatman_entry",batch="goat_pressure0472",timeoutTicks=6500)
    public static void blockedMovementCannotSilenceTheNightAndTheSameBodyStillFinishesEveryLeg(GameTestHelper h){
        pressure=new Fixture(h,31900);var f=pressure;f.finishedCamper();var p=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        var barriers=new HashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();var demands=new HashSet<Integer>();var entryBeats=new HashSet<Integer>();UUID[] body={null};boolean[] begun={false},entered={false},entrySaved={false},crawled={false},crawlSaved={false},rested={false};int[] admissionSkin={-1};
        h.onEachTick(()->{
            if(!begun[0])return;var r=f.run();var packet=GoatmanVignette.scenePayload(r);if(packet.demand()>=101){demands.add(packet.demand());h.assertTrue(packet.cousinLine()==0,"the actual demand packets suppress cousin words even while movement is blocked");}
            if(r.getInt("ExtraState")>=GoatmanVignette.X_WINDOW)f.cousin(r.getInt("Wrong")).ifPresent(c->{
                if(r.getInt("Clock")%120==0)TheOldestHouse.LOGGER.info("GOATMAN ENTRY ROUTE: clock={} feet={} entry={} crawl={} left={}",r.getInt("Clock"),f.rel(c),c.windowEntry(1),c.crawling(),c.getPersistentData().getList("Route",Tag.TAG_COMPOUND).size());
                h.assertTrue(c.getUUID().equals(body[0])&&!c.noPhysics,"the admission keeps its original colliding body");
                if(admissionSkin[0]<0)admissionSkin[0]=c.visibleSkin();
                // 0.4.199: the child's shape holds through the window, the aisle and the crawl to the bed; at the foot of the bed it comes up as itself.
                int bed=r.getInt("BedStage131");
                if(bed==6)h.assertTrue(c.monsterAppearance(),"at the foot of the bed it comes up as the Goatman, not the child");
                else if(bed<6)h.assertTrue(!c.monsterAppearance()&&c.visibleSkin()==admissionSkin[0],"the same cousin disguise stays on throughout the window and indoor crawl");
                if(GoatmanWoods.indoors(f.rel(c))&&c.getBoundingBox().maxX<f.b.getX()+8)entered[0]=true;
                if(c.enteringWindow()){
                    float progress=c.windowEntry(1);entryBeats.add(Math.min(3,(int)(progress*4)));
                    h.assertTrue(c.hasPose(Pose.SWIMMING)&&f.l.noCollision(c,c.getBoundingBox().deflate(1e-7)),"the articulated entry fits the real camper's sash and fixtures (native contact epsilon): "+f.rel(c));
                    if(!entrySaved[0]&&progress>.45F&&progress<.6F){
                        var at=c.position();var route=c.getPersistentData().getList("Route",Tag.TAG_COMPOUND).copy();var saved=c.saveWithoutId(new CompoundTag());c.load(saved);
                        h.assertTrue(c.getUUID().equals(body[0])&&c.position().distanceToSqr(at)<1e-8&&c.enteringWindow()&&c.hasPose(Pose.SWIMMING)&&c.getPersistentData().getList("Route",Tag.TAG_COMPOUND).equals(route),"native mid-sash entity reload retains the same body, position, low pose, progress and remaining route");
                        entrySaved[0]=true;
                    }
                }else if(r.getInt("ExtraState")==GoatmanVignette.X_WINDOW){
                    h.assertTrue(!c.crawling()&&!c.hasPose(Pose.SWIMMING)&&f.l.noCollision(c),"0.4.121: through the sash it is a cousin again, walking out of the bathroom and up the aisle: "+f.rel(c));crawled[0]|=entered[0]&&f.rel(c).z>-70;
                    if(!crawlSaved[0]&&f.rel(c).z>-70){var at=c.position();var saved=c.saveWithoutId(new CompoundTag());c.load(saved);h.assertTrue(c.getUUID().equals(body[0])&&c.position().distanceToSqr(at)<1e-8&&!c.crawling()&&c.visibleSkin()==admissionSkin[0],"native indoor reload keeps the same walking cousin and physical position");crawlSaved[0]=true;}
                    if(f.rel(c).z>-70)h.assertTrue(f.cousins().stream().filter(o->o!=c).noneMatch(o->o.getPersistentData().getString("Goal").startsWith("shy")),"the admitted bedtime scene never runs the retired table-retreat route");
                }
                if(r.getInt("ExtraState")==GoatmanVignette.X_FLOOR)rested[0]|=entered[0]&&c.isSleeping()&&!c.enteringWindow()&&!c.crawling();
            });
            if(r.getBoolean("BedtimeCalled131")&&!p.isSleeping()&&!r.getCompound("Cohort").getCompound(p.getUUID().toString()).getBoolean("BedsideEnded131")){var head=GoatmanWoods.bunkHead(8);p.moveTo(f.b.getX()-3.5,f.b.getY()+1,f.b.getZ()+head.getZ()+.5);f.use(p,head);}
            if(r.getInt("Clock")<GoatmanStalking.BRISK_ASSAULT_FROM)h.assertTrue(GoatmanFear.stage(r)==0&&packet.cousinLine()==0&&f.cousins().stream().noneMatch(GoatmanChild::cowering),"the occupied night is ordinary until his voice at the door");
        });
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"native collision and entity sections are ready")).thenExecute(()->{
            GoatmanVignette.enter(p);var r=f.run();r.putInt("Phase",GoatmanVignette.VIGIL);r.putInt("Clock",0);r.putInt("ExtraState",GoatmanVignette.X_DOOR);r.putInt("RunnerState",GoatmanVignette.R_INSIDE);f.cohort(r,List.of(p),0);f.run(r);GoatmanWoods.door(f.l,f.b,false);GoatmanWoods.setWindow(f.l,f.b,false);GoatmanVignette.stage(f.l,f.b,r);
            var it=f.cousin(r.getInt("Wrong")).orElseThrow();body[0]=it.getUUID();var cell=f.b.offset(-6,0,-50);it.moveTo(cell.getX()+.5,cell.getY(),cell.getZ()+.5);
            for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)if(Math.abs(x)==1||Math.abs(z)==1)for(int y=0;y<4;y++){var at=cell.offset(x,y,z);barriers.put(at,f.l.getBlockState(at));f.l.setBlockAndUpdate(at,Blocks.OBSIDIAN.defaultBlockState());}begun[0]=true;
        }).thenWaitUntil(()->h.assertTrue(f.run().getInt("Clock")>GoatmanStalking.BRISK_ASSAULT_FROM+2,"his first words have been spoken")).thenExecute(()->{
            h.assertTrue(f.run().getInt("DemandStage0465")==1&&!f.run().getBoolean(GoatmanFear.DOOR_KNOCKED)&&f.run().getInt("ImpactSerial0472")==0,"0.4.121: the night begins with his voice, not a knock");
        }).thenWaitUntil(()->h.assertTrue(f.run().getInt("Clock")>GoatmanStalking.BRISK_ASSAULT_FROM+10,"the first blow after his words has fallen")).thenExecute(()->{
            h.assertTrue(GoatmanFear.stage(f.run())>=GoatmanFear.CONFUSION&&f.run().getBoolean(GoatmanFear.DOOR_KNOCKED)&&f.run().getLong("LastImpactPos0465")==f.b.offset(GoatmanWoods.DOOR).asLong()&&f.run().getInt("StalkLeg0465")==0,"a real collision stall cannot suppress the first knock, on the front door, or the frightened response");
        }).thenWaitUntil(()->h.assertTrue(f.run().getBoolean("AssaultDone0465"),"all seven audible demands finish on their own occupied clock")).thenExecute(()->{
            var r=f.run();h.assertTrue(demands.size()==7&&r.getInt("FinalBlows0465")>=6&&r.getInt("StalkLeg0465")==0&&r.getInt("StalkWindowLeg0465")==0,"words and hard blows remain present without skipping any blocked circuit leg");
        }).thenWaitUntil(()->h.assertTrue(f.run().getInt("Clock")>=GoatmanVignette.BRISK_VIGIL+200,"the physical obstruction remains beyond the original dawn time")).thenExecute(()->{
            var r=f.run();h.assertTrue(r.getInt("Phase")==GoatmanVignette.VIGIL&&r.getInt("ExtraState")==GoatmanVignette.X_DOOR&&!r.contains("NightWindowAt0472")&&r.getInt("StalkLeg0465")==0,"neither an already open window nor the dawn deadline can skip the stalled circuit");
            var d=LabyrinthData.get(f.server);var loaded=LabyrinthData.FACTORY.deserializer().apply(d.save(new CompoundTag(),f.l.registryAccess()),f.l.registryAccess());f.server.overworld().getDataStorage().set("the_oldest_house_labyrinth",loaded);
            barriers.forEach(f.l::setBlockAndUpdate);
        }).thenWaitUntil(()->h.assertTrue(GoatmanStalking.circuitDone(f.run())&&GoatmanStalking.windowApproachDone(f.run()),"after the obstruction clears, the original native body completes all circuit legs before its full window approach: leg="+f.run().getInt("StalkLeg0465")+" window="+f.run().getInt("StalkWindowLeg0465")+" clock="+f.run().getInt("Clock"))).thenExecute(()->{
            h.assertTrue(f.cousin(f.run().getInt("Wrong")).orElseThrow().getUUID().equals(body[0]),"independent cue timing never replaces or teleports the original Goatman body");
        }).thenWaitUntil(()->h.assertTrue(f.run().getInt("ExtraState")==GoatmanVignette.X_WINDOW,"the already open window admits the same body only after its complete physical approach")).thenExecute(()->{
            var r=f.run();h.assertTrue(r.getInt("Phase")==GoatmanVignette.VIGIL&&r.getInt("NightWindowAt0472")>=GoatmanVignette.BRISK_VIGIL+200,"the delayed native window attempt keeps its original response time before dawn");
        }).thenWaitUntil(()->h.assertTrue(GoatmanVignette.personal(LabyrinthData.get(f.server),p.getUUID()).getBoolean("EncounterEnded131"),"0.4.145: the delayed night ends at its bedside, carrying the reader off: clock="+f.run().getInt("Clock")+" actor="+f.cousin(f.run().getInt("Wrong")).map(c->f.rel(c)+" entry="+c.windowEntry(1)+" crawl="+c.crawling()+" route="+c.getPersistentData().getList("Route",Tag.TAG_COMPOUND)).orElse("absent"))).thenExecute(()->{
            var r=f.run();var d=LabyrinthData.get(f.server);h.assertTrue(entered[0]&&entrySaved[0]&&crawled[0]&&crawlSaved[0]&&rested[0]&&entryBeats.size()==4&&r.getCompound("Cohort").getCompound(p.getUUID().toString()).getBoolean("BedsideEnded131")&&!GoatmanVignette.inside(p)&&!r.getBoolean("Right")&&GoatmanHaunt.haunted(d,p.getUUID())&&!WitnessAccount.has(d,p.getUUID(),WitnessAccount.Story.GOATMAN),"despite the shut front door, the same original cousin completes all entry beats, native sash/indoor reloads and its walk back among them, then its bedside visit takes the reader out of the trailer; the haunting outcome awards no survival credit: entered="+entered[0]+" reload="+entrySaved[0]+" crawled="+crawled[0]+" crawlReload="+crawlSaved[0]+" rested="+rested[0]+" beats="+entryBeats);h.succeed();
        });
    }
    private static Fixture stalking,disguises,fixtures,sharedSupper,spawn;
    private static Fixture gasRun,gasLost,condiments;
    @AfterBatch(batch="goat_gas0150") public static void cleanGas(ServerLevel l){if(gasRun!=null){gasRun.close();gasRun=null;}}
    private static Fixture freshEvening;
    @AfterBatch(batch="goat_fresh163") public static void cleanFresh(ServerLevel l){if(freshEvening!=null){freshEvening.close();freshEvening=null;}}
    /**
     * 0.4.163 (owner: "Cousins should BEGIN outside ... the table should also be cleared on re-entry"): a reader who comes in
     * through a door with nobody else there begins a fresh evening, however they left the last one; every cousin starts out by
     * the fire or in the yard and the table is cleared. The next reader through joins that evening rather than starting another.
     */
    @GameTest(template="empty",batch="goat_fresh163",timeoutTicks=2400)
    public static void aDoorArrivalWithNobodyInsideBeginsAFreshEveningOutsideAndTheNextReaderJoinsIt(GameTestHelper h){
        freshEvening=new Fixture(h,32200);var f=freshEvening;f.finishedCamper();var first=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the camp is natively loaded")).thenExecute(()->{
            first.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()-.5,180,0);
            h.assertTrue(GoatmanVignette.enter(first,true),"the first reader through the door begins the evening");
            var r=f.run();var before=r.getUUID("Id");r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",900);r.putBoolean("CalledIn04123",true);f.run(r);
            GoatmanMeal.tick(f.l,f.b,r,List.of(first));f.run(r);
            h.assertTrue(!f.l.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN),e->e.getTags().contains(GoatmanMeal.TAG)).isEmpty(),"the table has the evening's buns on it");
            // Left by a way that never told the camp, the saved record still has them in it; coming back in through the door is a new evening.
            h.assertTrue(GoatmanVignette.enter(first,true),"they come back in");r=f.run();var round=r.getUUID("Id");
            h.assertTrue(!round.equals(before)&&r.getInt("Phase")==GoatmanVignette.PATH,"a door arrival with nobody else there begins a fresh evening: phase="+r.getInt("Phase")+" same="+round.equals(before)+" cohort="+r.getCompound("Cohort").getAllKeys());
            h.assertTrue(f.l.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN),e->e.getTags().contains(GoatmanMeal.TAG)).isEmpty(),"and the table is cleared");
            var cousins=f.cousins();h.assertTrue(cousins.size()==GoatmanVignette.count(r)&&cousins.stream().allMatch(c->c.getPersistentData().getUUID(GoatmanVignette.ROUND).equals(round)),"the evening's own cousins are staged: "+cousins.size());
            for(var c:cousins)h.assertTrue(!GoatmanWoods.indoors(f.rel(c)),"every cousin begins outside, by the fire or in the yard: "+f.rel(c));
            // The second reader comes through the same door only now, so the camp never saw them while the first was alone.
            var second=f.player();
            h.assertTrue(GoatmanVignette.enter(second,true),"the second reader comes through the door");r=f.run();
            h.assertTrue(r.getUUID("Id").equals(round)&&r.getCompound("Cohort").contains(first.getStringUUID())&&r.getCompound("Cohort").contains(second.getStringUUID()),"and joins the first reader's evening rather than starting another");
        }).thenSucceed();
    }
    private static Fixture together;
    @AfterBatch(batch="goat_together0405") public static void cleanTogether(ServerLevel l){if(together!=null){together.close();together=null;}GroupCrossings.forget();}
    /**
     * 0.4.405 (owner, November 9 playtest: "Goatman vignette doesn't work with multiplayer as intended"). Friends who each sat an
     * evening alone go back together: the trailer keeps no threads. A friend who follows while the evening is still on the trail
     * comes in; once supper has started the held door no longer takes them, and they are told why rather than finding it locked.
     * A friend whose evening ended does not walk back into the others', and a child back before dark is counted for the night.
     */
    @GameTest(template="empty",batch="goat_together0405",timeoutTicks=2400)
    public static void friendsWhoEachSatAnEveningAloneGoBackTogetherAndALateFriendIsToldWhy(GameTestHelper h){
        together=new Fixture(h,39300);var f=together;f.finishedCamper();var a=f.player();var b=f.player();var c=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the camp is natively loaded")).thenExecute(()->{
            var d=LabyrinthData.get(f.server);var goat=LabyrinthPlace.GOATMAN;GroupCrossings.forget();String name=a.getGameProfile().getName();
            // Each sat an evening at the trailer alone in an earlier build, which kept a thread for each of them.
            VignetteThreads.solo(a,goat);VignetteThreads.solo(b,goat);var theirs=VignetteThreads.threadId(d,goat,a.getUUID());
            h.assertTrue(theirs!=null&&!theirs.equals(VignetteThreads.threadId(d,goat,b.getUUID())),"two evenings sat apart");
            h.assertTrue(GroupCrossings.canJoin(d,b.getUUID(),goat,theirs),"an evening sat apart does not keep friends apart: the trailer keeps no threads");
            VignetteThreads.arrived(c,goat);h.assertTrue(VignetteThreads.threadId(d,goat,c.getUUID())==null,"and an arrival there begins none");
            // The first goes through the door and begins the evening; the friend follows while it is still on the trail.
            var door=d.door(goat.entryDoorId());h.assertTrue(door!=null&&!door.command,"the trailer has its door");
            b.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()+80);c.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()+80);
            a.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()-.5,180,0);h.assertTrue(GoatmanVignette.enter(a,true),"the first reader through begins the evening");
            GroupCrossings.crossed(a,door,goat);
            h.assertTrue(GoatmanVignette.canEnter(b)&&GroupCrossings.ledThrough(b,door),"a friend follows while the evening is on the trail");
            // Supper has started: it is too late, and the friend is told so.
            var r=f.run();r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",GoatmanVignette.BRISK_SUPPER);r.putBoolean("MealFrozen0465",true);f.run(r);
            h.assertTrue(!GoatmanVignette.canEnter(b)&&!GroupCrossings.ledThrough(b,door),"once supper has started the held door no longer takes a newcomer in");
            var line=GoatmanVignette.underway(b,name);
            h.assertTrue(line!=null&&line.startsWith(name+" went through to the trailer. Supper has already started there.")&&line.endsWith("This door leads you elsewhere."),"and they are told why: "+line);
            r=f.run();r.putInt("Phase",GoatmanVignette.VIGIL);f.run(r);
            h.assertTrue(String.valueOf(GoatmanVignette.underway(b)).startsWith("It is already dark there"),"after dark the line says so: "+GoatmanVignette.underway(b));
            h.assertTrue(GoatmanVignette.underway(a)==null,"and the reader in the evening is not turned away from it");
            // A friend whose evening ended at the trailer does not walk back into the one the others are still having.
            r=f.run();r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",100);r.remove("MealFrozen0465");var cohort=r.getCompound("Cohort");
            var dead=new CompoundTag();dead.putBoolean("Failed",true);cohort.put(b.getStringUUID(),dead);r.put("Cohort",cohort);f.run(r);
            b.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()-.5,180,0);
            h.assertTrue(!GoatmanVignette.canEnter(b)&&!GoatmanVignette.enter(b,true),"a child whose evening ended stays out of the others'");
            h.assertTrue(f.run().getCompound("Cohort").getCompound(b.getStringUUID()).getBoolean("Failed")&&!f.run().getCompound("Cohort").getCompound(b.getStringUUID()).getBoolean("Active"),"and is not quietly put back in it");
            h.assertTrue(String.valueOf(GoatmanVignette.underway(b)).startsWith("The evening at the trailer has gone on without you."),"and is told so: "+GoatmanVignette.underway(b));
            // A child who stepped out and is back before dark will sit the whole night, so the night counts for them.
            r=f.run();cohort=r.getCompound("Cohort");var with=new CompoundTag();with.putBoolean("Active",true);with.putBoolean("Arrived",true);cohort.put(c.getStringUUID(),with);
            var mine=cohort.getCompound(a.getStringUUID());mine.putBoolean("Active",false);mine.putBoolean("Interrupted",true);cohort.put(a.getStringUUID(),mine);r.put("Cohort",cohort);f.run(r);
            c.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()-.5,180,0);
            h.assertTrue(GoatmanVignette.enter(a,true),"back through the door before dark, they rejoin the same evening");
            var back=f.run().getCompound("Cohort").getCompound(a.getStringUUID());
            h.assertTrue(back.getBoolean("Active")&&!back.getBoolean("Interrupted"),"and the night ahead is theirs to be counted for: "+back);
        }).thenSucceed();
    }
    private static Fixture standIn;
    @AfterBatch(batch="goat_standin0558") public static void cleanStandIn(ServerLevel l){if(standIn!=null){standIn.close();standIn=null;}}
    /**
     * 0.4.558 (owner, 13 November: "Player 2 in Goatman spawns at a cousin's location, replacing said cousin for that vignette and custom
     * instructions for their role"). The first reader through is the latecomer on the trail. The second begins where the cousin whose place
     * they take is, out at the camp, and that cousin is not there. They are told what the place is (their chair, their bed, and the
     * generator for the one who goes for gas) and that somebody is still coming up the trail, and the trail does not pull them back to its
     * head. Each one's account says where they began: the stand-in at the camp when the latecomer came up the trail, and the latecomer's who
     * was waiting at the camp.
     */
    @GameTest(template="empty",batch="goat_standin0558",timeoutTicks=2400)
    public static void aSecondReaderBeginsInTheCousinsPlaceAtTheCamp(GameTestHelper h){
        standIn=new Fixture(h,106400);var f=standIn;f.finishedCamper();var first=f.player();var second=f.player();
        // Out of the woods until they come through, so the trailer's own tick does not take them in first.
        for(var p:List.of(first,second))p.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()+80);
        f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the camp's native entity sections are ready")).thenExecute(()->{
            h.assertTrue(!f.run().getCompound("Cohort").contains(first.getStringUUID())&&!f.run().getCompound("Cohort").contains(second.getStringUUID()),"neither has come into the woods yet");
            for(var p:List.of(first,second))p.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()-.5,0,0);
            h.assertTrue(GoatmanVignette.enter(first,true),"the first reader through is the latecomer");
            h.assertTrue(GoatmanVignette.enter(second,true),"the second comes through behind them");
            var r=f.run();var cohort=r.getCompound("Cohort");var mine=cohort.getCompound(second.getStringUUID());var theirs=cohort.getCompound(first.getStringUUID());
            h.assertTrue(!theirs.contains(GoatmanVignette.PLAYS)&&!theirs.getBoolean("Arrived")&&f.rel(first).z>-2,"the latecomer is at the head of the trail");
            h.assertTrue(mine.contains(GoatmanVignette.PLAYS)&&mine.getBoolean(GoatmanVignette.STOOD_AT)&&mine.getBoolean("Arrived"),"the second has taken a cousin's place and is at the camp: "+mine);
            int role=mine.getInt(GoatmanVignette.PLAYS);var spot=GoatmanVignette.spotOf(role,r);
            h.assertTrue(spot!=null&&GoatmanWoods.clearing(f.rel(second))&&f.rel(second).distanceTo(spot)<2.5,"they stand where that cousin would: "+f.rel(second)+" for "+spot);
            h.assertTrue(f.cousin(role).isEmpty()&&f.cousins().size()==GoatmanVignette.count(r)-1,"and that cousin is not there; the others are: "+f.cousins().size());
            String told=GoatmanVignette.keptPlace(r,role,second);
            h.assertTrue(told.contains("since the afternoon")&&told.contains("Your chair is at the table")&&told.contains("bed on the")&&told.contains("Somebody is still coming up the trail"),"they are told their place: "+told);
            if(role==r.getInt("Runner"))h.assertTrue(told.contains("generator")&&told.contains("shed across the yard"),"and, in the place of the one who goes for gas, the generator: "+told);
        }).thenExecute(()->{
            for(int i=0;i<5;i++)GoatmanVignette.tick(f.server);
            var r=f.run();var own=r.getCompound("Cohort").getCompound(second.getStringUUID());var spot=GoatmanVignette.spotOf(own.getInt(GoatmanVignette.PLAYS),r);
            h.assertTrue(f.rel(second).distanceTo(spot)<2.5&&own.getBoolean("Arrived"),"the trail does not pull them back to its head: "+f.rel(second)+" "+own);
            var story=WitnessAccount.Story.GOATMAN;
            var stood=new CompoundTag();stood.putBoolean("Drafted0150",true);var with=new ListTag();with.add(StringTag.valueOf("goat_first"));stood.put("With0150",with);stood.putBoolean("StoodIn0150",true);
            var trail=new ListTag();trail.add(StringTag.valueOf("goat_first"));stood.put("Trail0558",trail);stood.put("Camp0558",new ListTag());stood.putBoolean("AtCamp0558",true);
            h.assertTrue(GoatmanVignette.witness(stood,story.text).startsWith("I was at the camp all afternoon in a cousin's place, when goat_first came up the trail late. There were more of us"),"the stand-in's account: "+GoatmanVignette.witness(stood,story.text));
            stood.putBoolean("Gas0150",true);
            h.assertTrue(GoatmanVignette.witness(stood,story.text).contains("I was the one who went out across the yard to fill the generator while the others ate."),"the gas job, in theirs: "+GoatmanVignette.witness(stood,story.text));
            var late=new CompoundTag();late.putBoolean("Drafted0150",true);var with2=new ListTag();with2.add(StringTag.valueOf("goat_second"));late.put("With0150",with2);
            var camp=new ListTag();camp.add(StringTag.valueOf("goat_second"));late.put("Camp0558",camp);late.put("Trail0558",new ListTag());late.putBoolean("AtCamp0558",false);
            h.assertTrue(GoatmanVignette.witness(late,story.text).startsWith("I came up the trail late, and goat_second was at the camp already, in a cousin's place. There were more of us"),"the latecomer's: "+GoatmanVignette.witness(late,story.text));
        }).thenSucceed();
    }
    private static Fixture copies;
    @AfterBatch(batch="goat_copy0552") public static void cleanCopies(ServerLevel l){
        SceneInstances.fixtureCap(null);
        if(copies!=null){
            var f=copies;var second=SceneInstances.base(f.server,LabyrinthPlace.GOATMAN,1);
            if(second!=null)for(var e:f.l.getEntitiesOfClass(Entity.class,IndianLakeRooms.bounds(second,LabyrinthPlace.GOATMAN),e->e instanceof GoatmanChild||e instanceof GoatmanFigure||e instanceof Display||e instanceof net.minecraft.world.entity.item.ItemEntity))e.discard();
            f.close();copies=null;
        }
        SceneInstances.clear();GroupCrossings.forget();
    }
    /**
     * 0.4.552 (owner, 13 November: "All multiplayer vignettes should be hooked through that system. If full"). The trailer has copies,
     * sixteen children to an evening, the number it has always let in. Sixteen hold the first trailer: a seventeenth through the door
     * waits while a second is made ready, and one of the sixteen goes back into theirs. A friend behind the first one through is not
     * too late for a full trailer: the door takes them to another. The second trailer stands a million blocks west; the seventeenth
     * goes in by its own door and begins an evening of their own there, with cousins of its own, and the first evening is untouched.
     */
    @GameTest(template="empty",batch="goat_copy0552",timeoutTicks=24000)
    public static void aSeventeenthChildIsGivenATrailerOfTheirOwn(GameTestHelper h){
        copies=new Fixture(h,105600);var f=copies;f.finishedCamper();var goat=LabyrinthPlace.GOATMAN;var server=f.server;
        var first=f.player();var late=f.player();final BlockPos[] theirs={null};final UUID[] round={null};
        late.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()+80);
        SceneInstances.fixtureCap(1);f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,goat));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the camp is natively loaded")).thenExecute(()->{
            h.assertTrue(SceneInstances.copyable(goat)&&SceneInstances.party(goat)==GoatmanVignette.MAX_PLAYERS&&GoatmanVignette.MAX_PLAYERS==16,"the trailer has copies, sixteen children to an evening");
            first.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()-.5,180,0);
            h.assertTrue(GoatmanVignette.enter(first,true),"the first child through begins the evening");
            // Fifteen more on its roll, out by the fire or stepped out to the House: the trailer keeps their places.
            var r=f.run();var cohort=r.getCompound("Cohort");
            for(int i=0;i<15;i++){var own=new CompoundTag();own.putBoolean("Active",true);own.putBoolean("Arrived",true);cohort.put(UUID.randomUUID().toString(),own);}
            r.put("Cohort",cohort);f.run(r);round[0]=r.getUUID("Id");
            h.assertTrue(GoatmanVignette.places(server,0).size()==16,"sixteen children's places at the first trailer: "+GoatmanVignette.places(server,0).size());
            h.assertTrue(SceneInstances.held(server,goat,0,late.getUUID())==16&&SceneInstances.held(server,goat,0,first.getUUID())==15,"full to a seventeenth, never to one of the sixteen");
            h.assertTrue(!GoatmanVignette.canEnter(late,0),"and the first trailer's evening will not take a seventeenth");
            // A friend behind the first one through is not too late for a full trailer: the door takes them to another.
            var door=LabyrinthData.get(server).door(goat.entryDoorId());GroupCrossings.forget();GroupCrossings.crossed(first,door,goat);
            h.assertTrue(GroupCrossings.ledThrough(late,door),"the friend behind is led through, not told it is too late");
            var e=SceneInstances.enter(late,goat);
            h.assertTrue(e.door()==null&&e.waiting()&&SceneInstances.copies(LabyrinthData.get(server),goat)==1,"the seventeenth's door waits while a trailer of their own is made ready: "+e);
            var mine=SceneInstances.enter(first,goat);
            h.assertTrue(mine.door()!=null&&mine.copy()==0,"one of the sixteen goes back into theirs: "+mine);
        })
        .thenWaitUntil(()->h.assertTrue(SceneInstances.built(LabyrinthData.get(server),goat,1)&&!SceneInstances.building(),"waiting for the second trailer to stand"))
        .thenExecute(()->{
            theirs[0]=SceneInstances.base(server,goat,1);
            h.assertTrue(theirs[0].getX()<=f.b.getX()-SceneInstances.WEST&&theirs[0].getY()==f.b.getY()&&theirs[0].getZ()==f.b.getZ(),"it stands a million blocks west of the first: "+theirs[0]);
            var e=SceneInstances.enter(late,goat);
            h.assertTrue(e.door()!=null&&e.copy()==1&&e.door().id.equals(SceneInstances.doorId(goat,1,"entry"))&&SceneInstances.kept(LabyrinthData.get(server),late.getUUID(),goat)==1,"the seventeenth goes into it by its own door: "+e);
            h.assertTrue(SceneInstances.held(server,goat,1,late.getUUID())==0&&GoatmanVignette.canEnter(late,1)&&GoatmanVignette.copy(late)==1,"nobody else is in it, and its evening will take them");
            f.chunks.hold(f.l,IndianLakeRooms.bounds(theirs[0],goat));
        })
        .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the second trailer is resident"))
        .thenExecute(()->{
            // Built as the first is: its door, its fire, the stove, the bathroom window, the cooler.
            for(var at:List.of(GoatmanWoods.DOOR,GoatmanWoods.FIRE,GoatmanWoods.STOVE,GoatmanWoods.WINDOW,GoatmanWoods.COOLER)){
                var one=f.l.getBlockState(f.b.offset(at));var two=f.l.getBlockState(theirs[0].offset(at));
                h.assertTrue(!one.isAir()&&two.getBlock()==one.getBlock(),"the second trailer has what the first has at "+at+": "+one+" and "+two);
            }
            late.moveTo(theirs[0].getX()+.5,theirs[0].getY(),theirs[0].getZ()-.5,180,0);
            h.assertTrue(GoatmanVignette.copy(late)==1&&GoatmanVignette.inside(late)&&GoatmanVignette.base(late).equals(theirs[0]),"the seventeenth stands in the second trailer's woods");
            h.assertTrue(GoatmanVignette.enter(late,true),"and begins an evening there");
            var mine=GoatmanVignette.run(late);var firsts=f.run();
            h.assertTrue(mine.hasUUID("Id")&&!mine.getUUID("Id").equals(round[0])&&mine.getInt(GoatmanVignette.COPY)==1&&mine.getInt("Phase")==GoatmanVignette.PATH,"an evening of their own, kept by the second trailer: phase "+mine.getInt("Phase"));
            h.assertTrue(mine.getCompound("Cohort").getAllKeys().equals(Set.of(late.getUUID().toString())),"with only them in it: "+mine.getCompound("Cohort").getAllKeys());
            h.assertTrue(firsts.getUUID("Id").equals(round[0])&&firsts.getCompound("Cohort").getAllKeys().size()==16&&!firsts.getCompound("Cohort").contains(late.getUUID().toString()),"and the first trailer's evening is untouched");
            h.assertTrue(LabyrinthData.get(server).state(GoatmanVignette.ID+"@1").contains("Run")&&GoatmanVignette.run(first).getUUID("Id").equals(round[0]),"each trailer keeps its own");
        })
        .thenWaitUntil(()->{
            // Each trailer's cousins are its own evening's.
            var id=GoatmanVignette.run(late).getUUID("Id");
            var two=f.l.getEntitiesOfClass(GoatmanChild.class,IndianLakeRooms.bounds(theirs[0],LabyrinthPlace.GOATMAN),c->!c.girl()&&c.getPersistentData().getInt(GoatmanVignette.INDEX)>=0);
            h.assertTrue(two.size()==GoatmanVignette.count(GoatmanVignette.run(late))&&two.stream().allMatch(c->c.getPersistentData().hasUUID(GoatmanVignette.ROUND)&&c.getPersistentData().getUUID(GoatmanVignette.ROUND).equals(id)),"the second trailer's own cousins are staged: "+two.size());
            h.assertTrue(!f.cousins().isEmpty()&&f.cousins().stream().allMatch(c->c.getPersistentData().getUUID(GoatmanVignette.ROUND).equals(round[0])),"and the first trailer's are the first evening's");
        })
        .thenExecute(()->{
            // 0.4.558: a friend after the seventeenth goes into the second trailer's evening, and into a cousin's place at its camp.
            var friend=f.player();friend.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()+80);
            var e=SceneInstances.enter(friend,goat);
            h.assertTrue(e.door()!=null&&e.copy()==1,"a friend after the seventeenth goes into the second trailer: "+e);
            friend.moveTo(theirs[0].getX()+.5,theirs[0].getY(),theirs[0].getZ()-.5,0,0);
            h.assertTrue(GoatmanVignette.enter(friend,true),"and joins its evening");
            var r=GoatmanVignette.run(late);var own=r.getCompound("Cohort").getCompound(friend.getStringUUID());
            h.assertTrue(own.contains(GoatmanVignette.PLAYS)&&own.getBoolean(GoatmanVignette.STOOD_AT),"in a cousin's place: "+own);
            var spot=GoatmanVignette.spotOf(own.getInt(GoatmanVignette.PLAYS),r);var rel=friend.position().subtract(theirs[0].getX(),theirs[0].getY(),theirs[0].getZ());
            h.assertTrue(GoatmanVignette.copy(friend)==1&&spot!=null&&GoatmanWoods.clearing(rel)&&rel.distanceTo(spot)<2.5,"at the second trailer's camp, where that cousin would be: "+rel+" for "+spot);
            h.assertTrue(f.run().getCompound("Cohort").getAllKeys().size()==16&&!f.run().getCompound("Cohort").contains(friend.getStringUUID()),"and the first trailer's evening is untouched");
        })
        .thenExecute(()->{
            // 0.4.559: with a place free again at the first trailer, a reader whose companion has the seventeenth's scent goes through
            // into the second trailer, the seventeenth's, while a reader with no scent goes into the first (Scents).
            var r=f.run();var cohort=r.getCompound("Cohort");
            for(var key:Set.copyOf(cohort.getAllKeys()))if(!key.equals(first.getStringUUID())){cohort.remove(key);break;}
            r.put("Cohort",cohort);f.run(r);var d=LabyrinthData.get(server);
            h.assertTrue(SceneInstances.held(server,goat,0,UUID.randomUUID())==15,"a place is free at the first trailer: "+SceneInstances.held(server,goat,0,UUID.randomUUID()));
            var tracker=f.player();tracker.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()+80);
            var plain=f.player();plain.moveTo(f.b.getX()+2.5,f.b.getY(),f.b.getZ()+80);
            h.assertTrue(SceneInstances.at(server,goat,tracker.level().dimension(),tracker.position())<0&&SceneInstances.at(server,goat,plain.level().dimension(),plain.position())<0,"the two wait outside every trailer");
            h.assertTrue(Scents.giveReader(server,d,tracker.getUUID(),late.getUUID(),late.getGameProfile().getName(),null)==Scents.Taken.READER_THERE,"the companion has the seventeenth's scent while they are in the trailer's story");
            h.assertTrue(Scents.place(d,tracker.getUUID())==goat&&d.hillaryScent(tracker.getUUID())&&Scents.copyToward(server,d,tracker.getUUID(),goat)==1,"it leads to the trailers, toward the second of them");
            var e=SceneInstances.enter(tracker,goat);
            h.assertTrue(e.door()!=null&&e.copy()==1,"the reader with the scent goes into the second trailer, the seventeenth's: "+e);
            Scents.arrived(d,tracker.getUUID(),goat);
            h.assertTrue(Scents.place(d,tracker.getUUID())==null&&Scents.reader(d,tracker.getUUID())==null,"the scent is spent once they are through");
            var other=SceneInstances.enter(plain,goat);
            h.assertTrue(other.door()!=null&&other.copy()==0,"a reader with no scent goes into the first, where a place is free: "+other);
        }).thenSucceed();
    }
    @AfterBatch(batch="goat_gas_lost0150") public static void cleanGasLost(ServerLevel l){if(gasLost!=null){gasLost.close();gasLost=null;}}
    private static Fixture gasDropped;
    @AfterBatch(batch="goat_gas_dropped") public static void cleanGasDropped(ServerLevel l){if(gasDropped!=null){gasDropped.close();gasDropped=null;}}
    @AfterBatch(batch="goat_condiments0150") public static void cleanCondiments(ServerLevel l){if(condiments!=null){condiments.close();condiments=null;}}
    /** Two readers enrol together, facing back down the trail, and supper's first plate goes down with both inside. */
    private static CompoundTag supperTogether(Fixture f,ServerPlayer first,ServerPlayer second){return supperTogether(f,first,second,null);}
    /** The same, with the coatroom's read of how the second presents settled, as the classifier will one day save it. */
    private static CompoundTag supperTogether(Fixture f,ServerPlayer first,ServerPlayer second,@org.jetbrains.annotations.Nullable String self){
        if(self!=null){var read=new CompoundTag();var trait=new CompoundTag();trait.putString("Value",self);trait.putString("Strength","SETTLED");read.put("SELF",trait);LabyrinthData.get(f.server).setStateEntry(HouseRead.STATE,second.getUUID().toString(),read);}
        for(var p:List.of(first,second))p.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()-.5,0,0);
        f.h.assertTrue(GoatmanVignette.enter(first)&&GoatmanVignette.enter(second),"both readers enrol together");
        var r=f.run();f.cohort(r,List.of(first,second),0);r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",GoatmanVignette.BRISK_SUPPER);r.putInt("Plated0464",1);f.run(r);
        f.indoors(first);f.indoors(second);r=f.run();GoatmanMeal.firstPlate(f.l,f.b,r,List.of(first,second));f.run(r);return f.run();
    }
    /** 0.4.150, the owner's note: the second reader fills the generator; their return sends the thing out past them, and only those inside can open the door. */
    @GameTest(template="empty",batch="goat_gas0150",timeoutTicks=2400)
    public static void theSecondReaderFillsTheGeneratorAndTheirReturnSendsTheThingOutPastThem(GameTestHelper h){
        gasRun=new Fixture(h,31900);var f=gasRun;f.finishedCamper();var first=f.player();var second=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        int[] runner={0};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the camp and its shed are natively loaded")).thenExecute(()->{
            var r=supperTogether(f,first,second,"FEM");runner[0]=r.getInt("Runner");
            // How the cousins speak of them follows the coatroom's settled read.
            h.assertTrue("she".equals(r.getString(GoatmanVignette.GAS_FORM))&&GoatmanVignette.forRunner(r,"A cousin: Save his place. He'll be back.").equals("A cousin: Save her place. She'll be back.")&&GoatmanFear.line(GoatmanFear.forRunner(13,r)).equals("At the table: Didn't she already get back?"),"a reader the coatroom read as presenting feminine is 'she' to the cousins");
            h.assertTrue(second.getUUID().equals(r.getUUID(GoatmanVignette.GAS))&&f.cousin(runner[0]).isEmpty(),"the second reader has the place of the cousin who goes for gas, and he is not at the camp");
            h.assertTrue(r.getInt("RunnerState")==GoatmanVignette.R_LEAVING,"the first plate sends the gas reader out, not a cousin");
            // Out across the yard to the shed.
            second.moveTo(f.b.getX()+12.5,f.b.getY(),f.b.getZ()-62.5,90,0);
        }).thenIdle(2).thenExecute(()->{
            h.assertTrue(f.run().getInt("RunnerState")==GoatmanVignette.R_AWAY,"out of the trailer, they are away");
            f.use(second,GoatmanVignette.GENERATOR);h.assertTrue(f.run().getInt("GasPulls0150")==1&&f.run().getInt("RunnerState")==GoatmanVignette.R_AWAY,"the first pull coughs and dies");
        }).thenIdle(14).thenExecute(()->{f.use(second,GoatmanVignette.GENERATOR);h.assertTrue(f.run().getInt("RunnerState")==GoatmanVignette.R_AWAY,"so does the second");})
        .thenIdle(14).thenExecute(()->{
            // As if the one who takes their chair were still on its way to it, and they had only just gone out.
            var r=f.run();int seated=r.getInt("ExtraState");r.putInt("ExtraState",GoatmanVignette.X_ACTIVITY);r.putInt("GasAwayAt0150",r.getInt("Clock"));f.run(r);
            f.use(second,GoatmanVignette.GENERATOR);h.assertTrue(f.run().getInt("GasPulls0150")==3&&f.run().getInt("RunnerState")==GoatmanVignette.R_AWAY,"it will not catch before the one in their chair has sat down");
            r=f.run();r.putInt("ExtraState",GoatmanVignette.X_SUPPER);f.run(r);h.assertTrue(seated==GoatmanVignette.X_SUPPER,"with the gas reader out of the way, the thing had gone in to their chair: "+seated);})
        .thenIdle(14).thenExecute(()->{f.use(second,GoatmanVignette.GENERATOR);h.assertTrue(f.run().getInt("RunnerState")==GoatmanVignette.R_RETURNING,"then it catches, and they head back");
            GoatmanWoods.door(f.l,f.b,false);second.moveTo(f.b.getX()+.5,f.b.getY()+1,f.b.getZ()-53.5,180,0);})
        .thenIdle(2).thenExecute(()->{
            h.assertTrue(f.run().getInt("RunnerState")==GoatmanVignette.R_KNOCKING,"at the shut door they are knocking to come in");
            f.use(second,GoatmanWoods.DOOR);
            h.assertTrue(!GoatmanWoods.doorOpen(f.l,f.b)&&f.run().getBoolean(GoatmanFear.DOOR_KNOCKED),"from outside they knock; the door is not theirs to open");
            first.moveTo(f.b.getX()+.5,f.b.getY()+1,f.b.getZ()-57.5,0,0);f.use(first,GoatmanWoods.DOOR);
            h.assertTrue(GoatmanWoods.doorOpen(f.l,f.b),"somebody inside opens it");
        }).thenIdle(2).thenExecute(()->{
            var r=f.run();h.assertTrue(r.getBoolean("Exchange0497")&&r.getInt("ExtraState")==GoatmanVignette.X_FIRE,"as they come back, the one in their chair runs out past them");
            // 0.4.163 (owner): low and quick like an animal; the flag is the entity's own, so every reader's client draws the same run.
            h.assertTrue(f.cousin(r.getInt("Wrong")).map(GoatmanChild::scurrying).orElse(false),"it runs out crouched low past the reader coming back");
            second.moveTo(f.b.getX()+.5,f.b.getY()+1,f.b.getZ()-58.5,180,0);
        }).thenIdle(2).thenExecute(()->{
            var r=f.run();h.assertTrue(r.getInt("RunnerState")==GoatmanVignette.R_INSIDE&&r.contains("ExchangeIn0497")&&f.cousin(runner[0]).isEmpty(),"they are back in, and no cousin was ever sent for gas");
            h.assertTrue(!r.getCompound("Cohort").getCompound(second.getStringUUID()).getBoolean("Failed"),"let in before the quiet, the gas reader is still part of the night");
        }).thenSucceed();
    }
    /** 0.4.150: a gas reader still outside when the woods go quiet is gone, as the cousin would have been. */
    @GameTest(template="empty",batch="goat_gas_lost0150",timeoutTicks=2400)
    public static void aGasReaderStillOutsideWhenTheWoodsGoQuietIsGone(GameTestHelper h){
        gasLost=new Fixture(h,32100);var f=gasLost;f.finishedCamper();var first=f.player();var second=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the camp is natively loaded")).thenExecute(()->{
            supperTogether(f,first,second);second.moveTo(f.b.getX()+12.5,f.b.getY(),f.b.getZ()-62.5,90,0);
        }).thenIdle(2).thenExecute(()->{
            var r=f.run();h.assertTrue(r.getInt("RunnerState")==GoatmanVignette.R_AWAY,"the gas reader is out at the shed");
            String name=second.getGameProfile().getName();
            h.assertTrue("they".equals(GoatmanVignette.gasForm(r))&&GoatmanVignette.forRunner(r,"A cousin: Save his place. He'll be back.").equals("A cousin: Save "+name+"'s place. They'll be back.")&&GoatmanFear.line(GoatmanFear.forRunner(24,r)).equals("Near the door: If they're out there, who came back in?"),"with no settled read the cousins use their name and 'they'");
            r.putInt("QuietAt04123",r.getInt("Clock"));r.putInt("NightAt04123",r.getInt("Clock")+40);f.run(r);
        }).thenIdle(3).thenExecute(()->{
            var r=f.run();var lost=r.getCompound("Cohort").getCompound(second.getStringUUID());
            h.assertTrue(r.getInt("RunnerState")==GoatmanVignette.R_LOST&&lost.getBoolean("Failed")&&lost.getBoolean("LostOutside0150"),"the woods went quiet with them outside: they are gone");
            h.assertTrue(GoatmanHaunt.haunted(LabyrinthData.get(f.server),second.getUUID())&&!GoatmanVignette.inside(second),"carried off home, with something that knows their face");
            h.assertTrue(!r.getCompound("Cohort").getCompound(first.getStringUUID()).getBoolean("Failed")&&GoatmanVignette.inside(first),"the reader inside is still in the trailer");
        }).thenSucceed();
    }
    /** A gas reader who drops out while away at the shed does not hold the night: the quiet comes, the place is lost, the reader inside goes on. */
    @GameTest(template="empty",batch="goat_gas_dropped",timeoutTicks=2400)
    public static void aGasReaderWhoDropsOutAtTheShedDoesNotHoldTheNight(GameTestHelper h){
        gasDropped=new Fixture(h,32500);var f=gasDropped;f.finishedCamper();var first=f.player();var second=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the camp is natively loaded")).thenExecute(()->{
            supperTogether(f,first,second);second.moveTo(f.b.getX()+12.5,f.b.getY(),f.b.getZ()-62.5,90,0);
        }).thenIdle(2).thenExecute(()->{
            h.assertTrue(f.run().getInt("RunnerState")==GoatmanVignette.R_AWAY,"the gas reader is out at the shed");
            f.server.getPlayerList().remove(second);f.players.remove(second);
        }).thenIdle(3).thenExecute(()->{
            var r=f.run();h.assertTrue(r.getInt("RunnerState")==GoatmanVignette.R_AWAY&&r.getInt("Phase")==GoatmanVignette.GATHERING,"gone, they are still away and the evening goes on: "+r.getInt("RunnerState"));
            r.putInt("QuietAt04123",r.getInt("Clock"));r.putInt("NightAt04123",r.getInt("Clock")+40);f.run(r);
        }).thenIdle(3).thenExecute(()->{
            var r=f.run();h.assertTrue(r.getInt("RunnerState")==GoatmanVignette.R_LOST&&r.getBoolean("Silence"),"the woods went quiet on time with the place empty: it is lost");
            h.assertTrue(!r.getCompound("Cohort").getCompound(first.getStringUUID()).getBoolean("Failed")&&GoatmanVignette.inside(first),"the reader inside is still in the trailer");
            h.assertTrue(!GoatmanHaunt.haunted(LabyrinthData.get(f.server),second.getUUID()),"one who was not there is not the one taken");
        }).thenSucceed();
    }
    /** 0.4.150: with several readers, a reader can fetch the bottles from the cooler and set them out before the cousins go. */
    @GameTest(template="empty",batch="goat_condiments0150",timeoutTicks=2400)
    public static void readersFetchTheCondimentsFromTheCoolerAndSetThemOutThemselves(GameTestHelper h){
        condiments=new Fixture(h,32300);var f=condiments;f.finishedCamper();var first=f.player();var second=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the cooler and table are natively loaded")).thenExecute(()->{
            var r=supperTogether(f,first,second);r.putInt("PacketsIssued0464",(GoatmanVignette.expectedCount(r)+3)/4);f.run(r);
            second.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);f.click(second,GoatmanWoods.COOLER);
            r=f.run();h.assertTrue((r.getInt(GoatmanMeal.READER_PAIRS)&1)!=0&&second.getInventory().countItem(GoatmanRegistry.KETCHUP.get())==1&&second.getInventory().countItem(GoatmanRegistry.MUSTARD.get())==1,"from the cooler, once the packs are out, a reader takes the ketchup and mustard");
        }).thenIdle(20).thenExecute(()->{
            var r=f.run();h.assertTrue(r.getInt("ProvisionCarrier137_0")==0&&r.getInt("ProvisionCarrier137_1")==0,"the cousins leave the ketchup and mustard to the reader, and give them a while for the jars");
            second.moveTo(f.b.getX()-1.5,f.b.getY()+1,f.b.getZ()-62.5,90,30);
            for(var bottle:List.of(GoatmanRegistry.KETCHUP.get(),GoatmanRegistry.MUSTARD.get())){
                int slot=-1;for(int i=0;i<9;i++)if(second.getInventory().getItem(i).is(bottle))slot=i;h.assertTrue(slot>=0,"the bottle is in hand's reach");second.getInventory().selected=slot;
                h.assertTrue(GoatmanMeal.use(second,InteractionHand.MAIN_HAND),"the reader sets the bottle out on the table");
            }
            r=f.run();h.assertTrue((r.getInt("CondimentsPlaced137")&3)==3&&second.getInventory().countItem(GoatmanRegistry.KETCHUP.get())==0,"both bottles stand in their places");
            r.putInt("MealStartedAt0150",r.getInt("Clock")-GoatmanMeal.READER_WAIT-1);f.run(r);
        }).thenIdle(3).thenExecute(()->{
            var r=f.run();h.assertTrue(r.getInt("ProvisionCarrier137_1")>0&&r.getInt("ProvisionCarrier137_0")==0,"after a while a cousin goes for the jars nobody fetched, without waiting on the bottles a reader set out");
        }).thenSucceed();
    }
    private static Fixture campers;
    @AfterBatch(batch="goat_campers0150") public static void cleanCampers(ServerLevel l){if(campers!=null){campers.close();campers=null;}}
    /** 0.4.150: readers after the first take cousins' places, so the camp has the children it has for one reader alone. */
    @GameTest(template="empty",batch="goat_campers0150",timeoutTicks=2400)
    public static void readersAfterTheFirstTakeCousinsPlacesSoTheCampHasTheChildrenItHasForOneReader(GameTestHelper h){
        campers=new Fixture(h,31700);var f=campers;var first=f.player();var second=f.player();var third=f.player();
        f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the camp's native entity sections are ready")).thenExecute(()->{
            // Facing back down the trail, nobody watches the camp while its places are taken.
            for(var p:List.of(first,second,third))p.moveTo(f.b.getX()+.5,f.b.getY(),f.b.getZ()-.5,0,0);
            h.assertTrue(SharedVignettes.followable(LabyrinthPlace.GOATMAN),"friends go into the Goatman together now");
            h.assertTrue(GoatmanVignette.enter(first)&&GoatmanVignette.enter(second)&&GoatmanVignette.enter(third),"three readers enrol in one fresh round");
            var r=f.run();var cohort=r.getCompound("Cohort");int wrong=r.getInt("Wrong"),runner=r.getInt("Runner");
            h.assertTrue(!cohort.getCompound(first.getStringUUID()).contains(GoatmanVignette.PLAYS),"the first reader is the latecomer and takes nobody's place");
            h.assertTrue(cohort.getCompound(second.getStringUUID()).contains(GoatmanVignette.PLAYS)&&cohort.getCompound(third.getStringUUID()).contains(GoatmanVignette.PLAYS),"the second and third each take a cousin's place");
            int a=cohort.getCompound(second.getStringUUID()).getInt(GoatmanVignette.PLAYS),c=cohort.getCompound(third.getStringUUID()).getInt(GoatmanVignette.PLAYS);
            String detail="; places "+a+" and "+c+", wrong "+wrong+", runner "+runner+", carriers "+GoatmanMeal.carriers(r)+", mask "+r.getInt(GoatmanVignette.PLAYED)+", played "+GoatmanVignette.played(r);
            h.assertTrue(a==runner&&r.hasUUID(GoatmanVignette.GAS)&&r.getUUID(GoatmanVignette.GAS).equals(second.getUUID()),"the second takes the place of the cousin who goes for gas, and the job with it"+detail);
            h.assertTrue(c!=a&&GoatmanVignette.played(r)==2,"the third takes another cousin's place"+detail);
            h.assertTrue(c!=wrong&&!GoatmanMeal.carriers(r).contains(c)&&GoatmanFear.role(c,r)!=GoatmanFear.EARS,"never the thing, a carrier, or the cousin who covers their ears"+detail);
            h.assertTrue(f.cousins().size()==6&&f.cousin(a).isEmpty()&&f.cousin(c).isEmpty()&&f.cousin(wrong).isPresent(),"those two cousins are not at the camp; the thing is"+detail);
            GoatmanVignette.tick(f.server);r=f.run();
            h.assertTrue(r.getInt("Expected")==8&&GoatmanVignette.count(r)==8,"three readers make the eight places one reader alone makes (seven cousins and the latecomer): "+r.getInt("Expected"));
            // Their bunks are theirs; a cousin still staged keeps their own.
            r.putInt("Phase",GoatmanVignette.VIGIL);r.putInt("Clock",10);r.putBoolean("BedtimeCalled131",true);f.run(r);GoatmanWoods.beds(f.l,f.b,GoatmanVignette.expected(r,3)+1);
            int carrier=GoatmanMeal.carriers(r).getFirst(),mine=a<wrong?a:a-1,theirs=carrier<wrong?carrier:carrier-1;
            var head=GoatmanWoods.bunkHead(theirs);first.moveTo(f.b.getX()+(theirs%2==0?-3.5:4.5),f.b.getY()+1,f.b.getZ()+head.getZ()+.5);f.use(first,head);
            h.assertTrue(!first.isSleeping(),"a reader cannot lie down in the bunk of a cousin who is there");
            head=GoatmanWoods.bunkHead(mine);second.moveTo(f.b.getX()+(mine%2==0?-3.5:4.5),f.b.getY()+1,f.b.getZ()+head.getZ()+.5);f.use(second,head);
            h.assertTrue(second.isSleeping(),"the reader in a cousin's place sleeps in that cousin's bunk");
            // Whose bed it comes to first: the latecomer, then the bunk farthest from the door; a reader awake is never chosen.
            int hers=c<wrong?c:c-1,spare=GoatmanVignette.expected(f.run(),3);
            h.assertTrue(GoatmanBedtime.next(f.run(),List.of(first,second,third))==second,"with only one reader asleep, it can only come to them");
            for(var bed:List.of(new Object[]{third,hers},new Object[]{first,spare})){var p=(ServerPlayer)bed[0];int bunk=(int)bed[1];var at=GoatmanWoods.bunkHead(bunk);p.moveTo(f.b.getX()+(bunk%2==0?-3.5:4.5),f.b.getY()+1,f.b.getZ()+at.getZ()+.5);f.use(p,at);h.assertTrue(p.isSleeping(),"a reader lies down in bunk "+bunk);}
            h.assertTrue(GoatmanBedtime.next(f.run(),List.of(third,second,first))==first,"the latecomer's bed comes first");
            r=f.run();var cohortNow=r.getCompound("Cohort");var ended=cohortNow.getCompound(first.getStringUUID());ended.putBoolean("BedsideEnded131",true);cohortNow.put(first.getStringUUID(),ended);r.put("Cohort",cohortNow);f.run(r);
            var hm=GoatmanWoods.bunkHead(mine);var hh=GoatmanWoods.bunkHead(hers);var farther=hm.getZ()<hh.getZ()||hm.getZ()==hh.getZ()&&hm.getX()<hh.getX()?second:third;
            h.assertTrue(GoatmanBedtime.next(f.run(),List.of(first,second,third))==farther,"then the bunk farthest from the door");
            for(var p:List.of(first,second,third))p.stopSleeping();
            // 0.4.418 (owner, after the night playtest): a reader who comes once the camp is reached, before supper, takes a cousin's
            // place too, and is told which bed is theirs; the gas job has gone to the second, so it is not theirs.
            r=f.run();r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",100);r.remove("BedtimeCalled131");f.run(r);var late=f.player();
            h.assertTrue(GoatmanVignette.standInOpen(f.run()),"before supper at the camp, a place can still be taken");
            h.assertTrue(GoatmanVignette.enter(late),"a later reader still joins before supper");GoatmanVignette.tick(f.server);r=f.run();
            var lateOwn=r.getCompound("Cohort").getCompound(late.getStringUUID());
            h.assertTrue(lateOwn.contains(GoatmanVignette.PLAYS)&&GoatmanVignette.played(r)==3&&r.getInt("Expected")==8&&!r.getUUID(GoatmanVignette.GAS).equals(late.getUUID()),"they take a cousin's place, and the camp still has its eight: "+r.getInt("Expected"));
            int lateRole=lateOwn.getInt(GoatmanVignette.PLAYS);
            h.assertTrue(lateRole!=wrong&&lateRole!=runner&&!GoatmanMeal.carriers(r).contains(lateRole)&&lateRole!=a&&lateRole!=c,"never the thing, the gas job, a carrier, or a place already taken");
            h.assertTrue(GoatmanVignette.keptPlace(r,lateRole,late).contains("bed on the"),"they are told where they sleep: "+GoatmanVignette.keptPlace(r,lateRole,late));
            // Once supper has started, nobody new takes a place.
            r=f.run();r.putBoolean("MealStarted137",true);f.run(r);
            h.assertTrue(!GoatmanVignette.standInOpen(f.run()),"after supper starts, no place is taken");
            // The account says who sat the night out together, and whose place was kept.
            var personal=new CompoundTag();personal.putBoolean("Drafted0150",true);var with=new ListTag();with.add(net.minecraft.nbt.StringTag.valueOf("goat_first"));with.add(net.minecraft.nbt.StringTag.valueOf("goat_third"));personal.put("With0150",with);personal.putBoolean("StoodIn0150",true);
            var story=WitnessAccount.Story.GOATMAN;
            h.assertTrue(GoatmanVignette.witness(personal,story.text).startsWith("I came up the trail late with goat_first and goat_third, and the cousins had kept my place at the table. There were more of us than there were places at the table.")&&GoatmanVignette.witness(personal,story.text).contains("We kept it closed"),"a reader in a cousin's place keeps an account of it, naming who came with them");
            personal.putBoolean("Gas0150",true);
            h.assertTrue(GoatmanVignette.witness(personal,story.text).startsWith("I came up the trail late with goat_first and goat_third. I was the one who went out across the yard to fill the generator while the others ate."),"the gas reader's says they went out to the generator");
            personal.putBoolean("Gas0150",false);personal.putBoolean("StoodIn0150",false);
            h.assertTrue(GoatmanVignette.witness(personal,story.text).startsWith("I came up the trail late with goat_first and goat_third. There were more of us"),"the latecomer's names who came with them");
            h.assertTrue(GoatmanVignette.witness(new CompoundTag(),story.text).equals(story.text),"a reader alone, and every reader before 0.4.150, keeps the line they had");
        }).thenSucceed();
    }
    private static java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> spawnObserver;
    @AfterBatch(batch="goat_spawn0469") public static void cleanSpawn(ServerLevel l){if(spawnObserver!=null){NeoForge.EVENT_BUS.unregister(spawnObserver);spawnObserver=null;}if(spawn!=null){spawn.close();spawn=null;}}
    @GameTest(template="empty",batch="goat_spawn0469",timeoutTicks=2400)
    public static void freshCousinsJoinAtTheirActualCampPositionsAndKeepIdentityOnRestaging(GameTestHelper h){
        spawn=new Fixture(h,31000);var f=spawn;var p=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        var joined=new LinkedHashMap<UUID,Vec3>();
        spawnObserver=e->{if(e.getLevel()==f.l&&e.getEntity() instanceof GoatmanChild c&&!c.girl()&&c.getTags().contains(GoatmanVignette.ACTOR))joined.put(c.getUUID(),c.position());};
        NeoForge.EVENT_BUS.addListener(spawnObserver);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the fresh scene's native entity sections are ready")).thenExecute(()->{
            try{h.assertTrue(GoatmanVignette.enter(p),"the fresh latecomer enrolls through the normal arrival path");}finally{NeoForge.EVENT_BUS.unregister(spawnObserver);spawnObserver=null;}
            h.assertTrue(joined.size()==8&&joined.values().stream().allMatch(IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN)::contains),"every cousin's native join event starts at the campsite, never chunk zero: "+joined.values());
            var ids=f.cousins().stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet());
            h.assertTrue(ids.equals(joined.keySet()),"all eight joined bodies are actually present in the scene");
            var r=f.run();UUID round=r.getUUID("Id");GoatmanVignette.stage(f.l,f.b,r);GoatmanVignette.stage(f.l,f.b,r);
            h.assertTrue(ids.equals(f.cousins().stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet()))&&f.run().getUUID("Id").equals(round),"restaging preserves the same native bodies and saved round");h.succeed();
        });
    }
    @AfterBatch(batch="goat_shared_supper0465") public static void cleanSharedSupper(ServerLevel l){if(sharedSupper!=null){sharedSupper.close();sharedSupper=null;}}
    @GameTest(template="empty",batch="goat_shared_supper0465",timeoutTicks=2400)
    public static void twoPlayersShareOneCookingClockAndFiniteSavedPackets(GameTestHelper h){
        sharedSupper=new Fixture(h,30100);var f=sharedSupper;var p=f.player();var q=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"both readers and the pan are natively loaded")).thenExecute(()->{
            GoatmanVignette.enter(p);h.assertTrue(GoatmanVignette.enter(q),"a second reader joins the same fresh round");var r=f.run();r.putInt("Phase",GoatmanVignette.GATHERING);r.putInt("Clock",500);f.cohort(r,List.of(p,q),0);f.run(r);GoatmanVignette.tick(f.server);
            // 0.4.150: the second reader takes a cousin's place, so the camp has the eight places it has for one reader.
            h.assertTrue(f.run().getInt("Expected")==8&&f.run().getCompound("Cohort").getCompound(q.getUUID().toString()).contains(GoatmanVignette.PLAYS),"six staged real cousins and two readers, one in a cousin's place, have eight actual places");
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);q.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);f.click(p,GoatmanWoods.COOLER);f.click(p,GoatmanWoods.STOVE);f.click(p,GoatmanWoods.STOVE);
            f.click(q,GoatmanWoods.COOLER);q.getInventory().selected=2;f.click(q,GoatmanWoods.COOLER);q.getInventory().selected=3;f.click(q,GoatmanWoods.COOLER);
            h.assertTrue(f.run().getInt("PacketsIssued0464")==2&&q.getInventory().countItem(GoatmanRegistry.FRANKS.get())==1&&p.getMainHandItem().getCount()==3,"two packs supply eight finite raw franks; a second reader cannot issue a third pack");
            int left=f.run().getList("Cooking0465",10).getCompound(0).getInt("Left"),clock=f.run().getInt("Clock");GoatmanVignette.tick(f.server);
            h.assertTrue(f.run().getList("Cooking0465",10).getCompound(0).getInt("Left")==left-1&&f.run().getInt("Clock")==clock+1,"two present readers advance the single occupied cooking and story clocks once");
            GoatmanVignette.onLogout(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(p));p.moveTo(100,80,100);
            var data=LabyrinthData.get(f.server);var loaded=LabyrinthData.FACTORY.deserializer().apply(data.save(new CompoundTag(),f.l.registryAccess()),f.l.registryAccess());f.server.overworld().getDataStorage().set("the_oldest_house_labyrinth",loaded);GoatmanVignette.tick(f.server);
            h.assertTrue(f.run().getInt("Expected")==8&&f.run().getInt("PacketsIssued0464")==2&&f.run().getList("Cooking0465",10).getCompound(0).getInt("Left")==left-2,"a reload and absent diner preserve all places, issued wrappers and the one remaining reader's occupied timer");
            f.indoors(p);h.assertTrue(GoatmanVignette.enter(p),"the same reader can return without a new round");p.getInventory().selected=3;f.click(p,GoatmanWoods.COOLER);h.assertTrue(f.run().getInt("PacketsIssued0464")==2,"rejoining cannot restock the shared supper");h.succeed();
        });
    }
    @AfterBatch(batch="goat_stalk0465") public static void cleanStalking(ServerLevel l){if(stalking!=null){stalking.close();stalking=null;}}
    @AfterBatch(batch="goat_disguise0465") public static void cleanDisguises(ServerLevel l){if(disguises!=null){disguises.close();disguises=null;}}
    @AfterBatch(batch="goat_fixture0465") public static void cleanFixtures(ServerLevel l){if(fixtures!=null){fixtures.close();fixtures=null;}}
    @GameTest(template="empty",templateNamespace=TheOldestHouse.MOD_ID+"_goatman_windows",batch="goat_stalk0465",timeoutTicks=5000)
    public static void oneNativeBodyCirclesBothSidesThenEscalatesAllSevenDemandsAndHardBlows(GameTestHelper h){
        stalking=new Fixture(h,30400);var f=stalking;var p=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        var demands=new ArrayList<Integer>();var impacts=new HashSet<Long>();var visibleChildren=new HashSet<Integer>();var windowPauses=new HashSet<Integer>();boolean[] started={false},sill={false},overlap={false};UUID[] identity={null};int[] skin={-1},windowForms={0},sighting={0},frontHits={0};
        h.onEachTick(()->{if(!started[0])return;var r=f.run();int demand=r.getInt("Demand");if(demand>=101&&(demands.isEmpty()||demands.getLast()!=demand))demands.add(demand);if(r.contains("LastImpactPos0465")){impacts.add(r.getLong("LastImpactPos0465"));if(r.getLong("LastImpactPos0465")==f.b.offset(-8,2,-59).asLong())f.cousin(r.getInt("Wrong")).ifPresent(c->{if(f.rel(c).distanceToSqr(new Vec3(-8.5,1,-58.5))<.02&&!f.l.noCollision(c,c.getBoundingBox().move(0,-.02,0))){sill[0]=true;p.setYRot(90);p.setXRot(0);if(!GoatmanStalking.obscured(f.l,c)&&GoatmanStalking.visible(f.l,p,p.getEyePosition(),c.position().add(0,c.monsterAppearance()?2.2:1.1,0)))windowForms[0]|=c.monsterAppearance()?1:2;}else p.setYRot(0);});}
            if(r.getLong("LastImpactPos0465")==f.b.offset(GoatmanWoods.DOOR).asLong()&&!GoatmanStalking.circuitDone(r))f.cousin(r.getInt("Wrong")).ifPresent(c->{if(c.distanceToSqr(Vec3.atCenterOf(f.b.offset(GoatmanWoods.DOOR)))>16)overlap[0]=true;});
            int serial=r.getInt("WindowSerial0497");if(serial>sighting[0]){sighting[0]=serial;windowPauses.add(r.getInt("StalkPause0465")-r.getInt("Clock"));int face=r.getInt("WindowSkin0497");if(face>=0)h.assertTrue(visibleChildren.add(face),"a later native window approach cannot recycle an earlier child's face: "+face);}
            int hits=r.getInt("DoorPressureHits0497");if(hits>frontHits[0]){var original=f.cousin(r.getInt("Wrong")).orElseThrow();h.assertTrue(hits==frontHits[0]+1&&original.getUUID().equals(identity[0])&&f.rel(original).distanceToSqr(new Vec3(.5,1,-53.8))<.02&&r.getLong("LastImpactPos0465")==f.b.offset(GoatmanWoods.DOOR).asLong(),"each front-step blow comes from the original body at its actual door after the physical route");frontHits[0]=hits;}
        });
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the circuit's native blocks and entity sections are ready")).thenExecute(()->{
            for(boolean middle:new boolean[]{false,true})for(String role:List.of("A","B"))for(double faceHeight:new double[]{1.1,2.2}){
                var eye=GoatmanWindowViews.feet(f.b,role,middle).add(0,p.getEyeHeight(),0);var head=new Vec3(f.b.getX()-8.5,f.b.getY()+1+faceHeight,f.b.getZ()+GoatmanWindowViews.window(middle));
                h.assertTrue(GoatmanStalking.visible(f.l,p,eye,head),"both actual socket review viewpoints have clear native glazing rays for child and monster heads: role="+role+" middle="+middle+" head="+faceHeight);
            }
            GoatmanVignette.enter(p);var r=f.run();r.putInt("Phase",GoatmanVignette.VIGIL);r.putInt("Clock",0);r.putInt("ExtraState",GoatmanVignette.X_DOOR);r.putInt("RunnerState",GoatmanVignette.R_INSIDE);f.cohort(r,List.of(p),0);f.run(r);
            GoatmanWoods.door(f.l,f.b,false);GoatmanWoods.setWindow(f.l,f.b,true);GoatmanVignette.stage(f.l,f.b,r);var it=f.cousin(r.getInt("Wrong")).orElseThrow();identity[0]=it.getUUID();skin[0]=it.skin();it.moveTo(new Vec3(-6,0,-49.6).add(f.b.getX(),f.b.getY(),f.b.getZ()));started[0]=true;
        }).thenWaitUntil(()->h.assertTrue(f.run().getBoolean("AssaultDone0465")&&GoatmanStalking.circuitDone(f.run()),"the complete physical circuit and assault finish: leg="+f.run().getInt("StalkLeg0465")+" clock="+f.run().getInt("Clock")+" body="+f.cousin(f.run().getInt("Wrong")).map(c->f.rel(c).toString()).orElse("missing"))).thenExecute(()->{
            var r=f.run();var it=f.cousin(r.getInt("Wrong")).orElseThrow();h.assertTrue(it.getUUID().equals(identity[0])&&it.skin()==skin[0],"the original saved actor and identity survive every disguise and route leg");
            h.assertTrue(demands.equals(List.of(101,102,103,104,105,106,107)),"all seven demands occur once and in order: "+demands);
            h.assertTrue(impacts.contains(f.b.offset(-8,2,-59).asLong())&&impacts.contains(f.b.offset(8,2,-59).asLong())&&impacts.contains(f.b.offset(0,2,-77).asLong()),"window and wall impacts originate on both sides and behind the house");
            h.assertTrue(sill[0]&&windowForms[0]==3&&r.getInt("Circuits0494")==GoatmanStalking.CIRCUITS,"the same body completes every circuit, with both monster and child actually visible through the native front window from the reader's eye: forms="+windowForms[0]+" laps="+r.getInt("Circuits0494"));
            h.assertTrue(overlap[0],"actual door pressure overlaps the original body circling outside");
            h.assertTrue(visibleChildren.size()>=2&&windowPauses.size()>1,"native windows show distinct unused children and irregular holding intervals: faces="+visibleChildren+" pauses="+windowPauses);
            var door=(TrailerDoorBlockEntity)f.l.getBlockEntity(f.b.offset(GoatmanWoods.DOOR));h.assertTrue(r.getInt("FinalBlows0465")>=6&&door.stress()>=16&&!GoatmanWoods.doorOpen(f.l,f.b),"the final demand produces rapid hard blows and saved door stress without opening it: timed="+r.getInt("FinalBlows0465")+" stress="+door.stress()+" clock="+r.getInt("Clock"));
            h.assertTrue(r.getBoolean("DoorPressureDone0497")&&frontHits[0]==GoatmanWindowCircuit.DOOR_BLOWS&&r.getInt("DoorPressureHits0497")==GoatmanWindowCircuit.DOOR_BLOWS,"every door impact was observed on the original body after the last physical lap");h.succeed();
        });
    }
    private static Fixture paneHolds,paneLap;
    @AfterBatch(batch="goat_pane_holds0497") public static void cleanPaneHolds(ServerLevel l){if(paneHolds!=null){paneHolds.close();paneHolds=null;}}
    @AfterBatch(batch="goat_pane_lap0497") public static void cleanPaneLap(ServerLevel l){if(paneLap!=null){paneLap.close();paneLap=null;}}
    private static void look(ServerPlayer p,Vec3 at){var to=at.subtract(p.getEyePosition());p.setYRot((float)Math.toDegrees(Math.atan2(-to.x,to.z)));p.setXRot((float)-Math.toDegrees(Math.atan2(to.y,Math.hypot(to.x,to.z))));p.setYHeadRot(p.getYRot());}
    /** October 15: window time goes where a reader can actually see it, and a watched face stays at the glass. */
    @GameTest(template="empty",templateNamespace=TheOldestHouse.MOD_ID+"_goatman_windows",batch="goat_pane_holds0497",timeoutTicks=2400)
    public static void windowTimeGoesWhereAReaderCanSeeAndAWatchedFaceStaysAtTheGlass(GameTestHelper h){
        paneHolds=new Fixture(h,297000);var f=paneHolds;var p=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the trailer's native blocks and entity sections are ready")).thenExecute(()->{
            GoatmanVignette.enter(p);var r=f.run();r.putInt("Phase",GoatmanVignette.VIGIL);r.putInt("Clock",0);r.putInt("ExtraState",GoatmanVignette.X_DOOR);r.putInt("RunnerState",GoatmanVignette.R_INSIDE);f.cohort(r,List.of(p),0);f.run(r);
            GoatmanWoods.door(f.l,f.b,false);GoatmanVignette.stage(f.l,f.b,r);
            var it=f.cousin(r.getInt("Wrong")).orElseThrow();var tire=new Vec3(-8.5,1,-66.5).add(f.b.getX(),f.b.getY(),f.b.getZ());
            for(boolean monster:new boolean[]{true,false}){
                it.disguise(monster?-2:it.skin());it.moveTo(tire.x,tire.y,tire.z,-90,0);
                h.assertTrue(!f.l.noCollision(it,it.getBoundingBox().move(0,-.02,0)),"the original body stands on the middle window's real tire");
                // At the front of the aisle the middle pane lies outside the reader's narrow wedge of view.
                f.indoors(p);h.assertTrue(!GoatmanWindowCircuit.inView(f.l,it),"from the front of the aisle the middle pane cannot be seen: monster="+monster);
                var unseen=new CompoundTag();GoatmanWindowCircuit.start(f.l,unseen,it,100);int wait=unseen.getInt("WindowMax0497")-100,held=0;
                for(int clock=100;clock<400&&GoatmanWindowCircuit.hold(f.l,unseen,it,clock);clock++)held++;
                h.assertTrue(!unseen.getBoolean("WindowView0497")&&wait>=GoatmanWindowCircuit.UNSEEN_MIN&&wait<GoatmanWindowCircuit.UNSEEN_MIN+GoatmanWindowCircuit.UNSEEN_SPREAD&&held==wait&&!it.heaving(),"a pane nobody can see gets a short slap, not the whole wait: wait="+wait+" held="+held);
                var feet=GoatmanWindowViews.feet(f.b,"A",true);p.moveTo(feet.x,feet.y,feet.z);look(p,GoatmanWindowCircuit.face(it));
                h.assertTrue(GoatmanWindowCircuit.inView(f.l,it)&&GoatmanWindowCircuit.watched(f.l,it),"beside the middle window the reader has a clear glazing ray and is looking at the face: monster="+monster);
                look(p,p.getEyePosition().scale(2).subtract(GoatmanWindowCircuit.face(it)));
                h.assertTrue(GoatmanWindowCircuit.inView(f.l,it)&&!GoatmanWindowCircuit.watched(f.l,it),"the native opening remains available when the reader has not turned toward it yet");
                var offered=new CompoundTag();GoatmanWindowCircuit.start(f.l,offered,it,600);int available=0;
                for(int clock=600;clock<900&&GoatmanWindowCircuit.hold(f.l,offered,it,clock);clock++)available++;
                h.assertTrue(available>=40&&available<=70&&offered.getInt("WindowSeen0497")==0&&!it.heaving(),"a clear available pane gives a reader at least two seconds to turn, without inventing a watched stare: "+available);
                look(p,GoatmanWindowCircuit.face(it));
                var seen=new CompoundTag();GoatmanWindowCircuit.start(f.l,seen,it,1000);int stare=0;boolean heaved=true;
                for(int clock=1000;clock<1300&&GoatmanWindowCircuit.hold(f.l,seen,it,clock);clock++){stare++;heaved&=it.heaving();}
                h.assertTrue(seen.getBoolean("WindowView0497")&&stare>=GoatmanWindowCircuit.ATTENDED&&seen.getInt("WindowSeen0497")>=GoatmanWindowCircuit.ATTENDED&&heaved&&!it.heaving(),"a watched face stays at the glass, laughing without a sound, for at least "+GoatmanWindowCircuit.ATTENDED+" watched ticks: held="+stare+" seen="+seen.getInt("WindowSeen0497")+" monster="+monster);
            }
            h.succeed();
        });
    }
    /** October 15: the private tearing lap jumps up onto a tire its reader can see, so its head fills the glass, and stares back. */
    @GameTest(template="empty",templateNamespace=TheOldestHouse.MOD_ID+"_goatman_windows",batch="goat_pane_lap0497",timeoutTicks=2400)
    public static void theTearingLapJumpsUpIntoAWindowItsReaderCanSeeAndStaresBack(GameTestHelper h){
        paneLap=new Fixture(h,298000);var f=paneLap;var a=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        final int middleWest=1;GoatmanFigure[] mine={null};boolean[] onTire={false},faceClear={false},heaved={false};int[] watched={0},struck={0};
        h.onEachTick(()->{var it=mine[0];if(it==null||it.isRemoved())return;struck[0]=Math.max(struck[0],it.struck);
            var spot=GoatmanStalking.paneSpot(f.b,middleWest);var face=spot.add(0,GoatmanStalking.FACE,0);look(a,face);
            // The watched count stays on the figure while it drops back off the tire, until its next window.
            if(it.pane==middleWest)watched[0]=Math.max(watched[0],it.paneSeen);
            if(it.pane==middleWest&&it.paneAt>=0&&it.paneExit==null&&it.position().distanceToSqr(spot)<1e-4){
                onTire[0]|=f.l.getBlockState(BlockPos.containing(spot).below()).is(GoatmanRegistry.WHEEL.get());
                // The figure's skull spans 1.69-2.13 above its feet: from the tire it is entirely above the sill at y 2.
                faceClear[0]|=spot.y+1.69>f.b.getY()+2&&GoatmanStalking.visible(f.l,a,a.getEyePosition(),face);
                heaved[0]|=it.heaving();
            }
        });
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the trailer's native entity sections are ready")).thenExecute(()->{
            GoatmanVignette.enter(a);var r=f.run();h.assertTrue(GoatmanVignette.fresh(r),"a fresh round");
            r.putInt("Phase",GoatmanVignette.VIGIL);r.putInt("Clock",200);r.putInt("ExtraState",GoatmanVignette.X_DOOR);r.putInt("StalkLeg0465",99);r.putLong("LastImpact0465",0);f.cohort(r,List.of(a),200);f.run(r);
            var feet=GoatmanWindowViews.feet(f.b,"A",true);a.moveTo(feet.x,feet.y,feet.z);look(a,GoatmanStalking.paneSpot(f.b,middleWest).add(0,GoatmanStalking.FACE,0));
            var own=r.getCompound("Cohort").getCompound(a.getUUID().toString());GoatmanStalking.dash(f.l,f.b,r,a,own);
            var laps=f.l.getEntitiesOfClass(GoatmanFigure.class,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN),s->s.purpose.equals("lap")&&s.viewer().filter(a.getUUID()::equals).isPresent());
            h.assertTrue(laps.size()==1&&own.getInt("Laps0484")==1,"the reader inside gets one private lap");mine[0]=laps.get(0);
        }).thenWaitUntil(()->h.assertTrue(mine[0]!=null&&mine[0].isRemoved(),"wait for the lap to end")).thenExecute(()->{
            h.assertTrue(onTire[0]&&faceClear[0],"it stood on the middle window's tire with its whole head clear in the glass: tire="+onTire[0]+" face="+faceClear[0]);
            h.assertTrue(heaved[0]&&watched[0]>=GoatmanStalking.PANE_WATCHED,"watched, it stayed and stared back, laughing without a sound: watched="+watched[0]);
            h.assertTrue(struck[0]==GoatmanStalking.ALL_STRUCK,"it still struck all five side windows and the back wall: "+Integer.toBinaryString(struck[0]));
            h.succeed();
        });
    }
    @GameTest(template="empty",templateNamespace=TheOldestHouse.MOD_ID+"_goatman_entry",batch="goat_disguise0465",timeoutTicks=2400)
    public static void observedDisguisesWaitAndTheSavedDeckNeverRepeatsAChild(GameTestHelper h){
        disguises=new Fixture(h,30700);var f=disguises;var p=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"native observers and actors are loaded")).thenExecute(()->{
            GoatmanVignette.enter(p);var r=f.run();f.cohort(r,List.of(p),0);var c=f.cousin(r.getInt("Wrong")).orElseThrow();UUID id=c.getUUID();int original=c.skin();
            c.moveTo(new Vec3(.5,1,-53.8).add(f.b.getX(),f.b.getY(),f.b.getZ()));GoatmanWoods.door(f.l,f.b,true);p.moveTo(new Vec3(.5,1,-56.7).add(f.b.getX(),f.b.getY(),f.b.getZ()));p.setYRot(0);p.setXRot(0);
            h.assertTrue(!GoatmanStalking.obscured(f.l,c),"the actual player sees the child through the open doorway");r.putInt("DemandStage0465",1);GoatmanStalking.step(f.l,f.b,r,c,1);h.assertTrue(!c.monsterAppearance(),"a pending texture change waits while the actual camera sees it");
            c.moveTo(new Vec3(-9.25,1.3,-66.5).add(f.b.getX(),f.b.getY(),f.b.getZ()));p.moveTo(new Vec3(-6.5,1,-66.5).add(f.b.getX(),f.b.getY(),f.b.getZ()));p.setYRot(90);p.setXRot(0);h.assertTrue(!GoatmanStalking.obscured(f.l,c),"clear native window panes cannot conceal a visible disguise change");
            r.putInt("StalkUsed0465",1<<original);var seen=new HashSet<Integer>();for(int i=0;i<8;i++){int next=GoatmanStalking.nextChild(r);h.assertTrue(next>=0&&next!=original&&seen.add(next),"each remaining child appears only once");}
            h.assertTrue(GoatmanStalking.nextChild(r)==-2,"exhausting the children leaves only the Goatman");f.run(r);
            var saved=LabyrinthData.get(f.server).save(new CompoundTag(),f.l.registryAccess());var loaded=LabyrinthData.FACTORY.deserializer().apply(saved,f.l.registryAccess());var restored=GoatmanVignette.run(loaded);h.assertTrue(GoatmanStalking.nextChild(restored)==-2,"a save reload cannot recycle the disguise deck");
            c.disguise((original+1)%9);h.assertTrue(c.getUUID().equals(id)&&c.skin()==original&&c.visibleSkin()!=original,"the render profile changes without changing the real actor's saved identity");
            c.disguise(-2);h.assertTrue(!GoatmanStalking.admissionDisguise(f.l,restored,c)&&c.monsterAppearance(),"even an exhausted deck cannot visibly morph the monster while a native camera watches the window");
            p.setYRot(-90);p.setXRot(0);h.assertTrue(GoatmanStalking.admissionDisguise(f.l,restored,c)&&!c.monsterAppearance()&&c.visibleSkin()==original&&c.getUUID().equals(id),"unseen, the exhausted circuit deck still admits the original body as its familiar cousin rather than as a monster");
            c.load(c.saveWithoutId(new CompoundTag()));h.assertTrue(!c.monsterAppearance()&&c.visibleSkin()==original&&GoatmanStalking.nextChild(restored)==-2,"saved admission retains the cousin without recycling a circuit disguise");h.succeed();
        });
    }
    @GameTest(template="empty",batch="goat_fixture0465",timeoutTicks=2400)
    public static void actualBathroomFixturesTheDoorFrameAndTheWindowWorkOnAFreshTrailer(GameTestHelper h){
        fixtures=new Fixture(h,31000);var f=fixtures;var p=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"bathroom and door sections are loaded")).thenExecute(()->{
            h.assertTrue(f.l.getBlockState(f.b.offset(GoatmanWoods.TOILET)).is(GoatmanRegistry.TOILET.get())&&f.l.getBlockState(f.b.offset(GoatmanWoods.SINK)).is(GoatmanRegistry.SINK.get()),"the generated room contains actual toilet and sink blocks");
            var doorPos=f.b.offset(GoatmanWoods.DOOR);var frame=(TrailerDoorBlockEntity)f.l.getBlockEntity(doorPos);frame.impact(3);var received=new TrailerDoorBlockEntity(doorPos,frame.getBlockState());received.setLevel(f.l);received.loadWithComponents(frame.getUpdatePacket().getTag(),f.l.registryAccess());h.assertTrue(Math.abs(received.recoil(2))>.1&&received.stress()==3,"the actual native block-entity packet retains an active recoil and stress");received.loadWithComponents(frame.saveWithoutMetadata(f.l.registryAccess()),f.l.registryAccess());h.assertTrue(received.recoil(2)==0&&received.stress()==3,"disk reload keeps stress without replaying an old impact");
            p.moveTo(new Vec3(6.5,1,-75.5).add(f.b.getX(),f.b.getY(),f.b.getZ()));f.use(p,GoatmanWoods.WINDOW);h.assertTrue(GoatmanWoods.windowShut(f.l,f.b),"a native window interaction shuts the glazed sash");f.use(p,GoatmanWoods.WINDOW);h.assertTrue(!GoatmanWoods.windowShut(f.l,f.b),"the same actual window opens again");h.succeed();
        });
    }
    private static Fixture path,night,taken,window,lost,counter,resume;
    @AfterBatch(batch="goat_path") public static void cleanPath(ServerLevel l){if(path!=null){path.close();path=null;}}
    @AfterBatch(batch="goat_night") public static void cleanNight(ServerLevel l){if(night!=null){night.close();night=null;}}
    @AfterBatch(batch="goat_taken") public static void cleanTaken(ServerLevel l){if(taken!=null){taken.close();taken=null;}}
    @AfterBatch(batch="goat_window") public static void cleanWindow(ServerLevel l){if(window!=null){window.close();window=null;}}
    @AfterBatch(batch="goat_lost") public static void cleanLost(ServerLevel l){if(lost!=null){lost.close();lost=null;}}
    @AfterBatch(batch="goat_counter") public static void cleanCounter(ServerLevel l){if(counter!=null){counter.close();counter=null;}}
    @AfterBatch(batch="goat_resume") public static void cleanResume(ServerLevel l){if(resume!=null){resume.close();resume=null;}}

    @GameTest(template="empty",batch="goat_path",timeoutTicks=2400)
    public static void nativeFollowingChildAndTheShapesInTheHollowsMeetTheLatecomerThenLeave(GameTestHelper h){
        path=new Fixture(h,28000);var f=path;var p=f.player();
        f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the scene's native entity sections are ready")).thenExecute(()->{
        p.getAttribute(Attributes.SCALE).setBaseValue(1.2);h.assertTrue(GoatmanVignette.enter(p),"the actual latecomer enrolls");
        var data=LabyrinthData.get(f.server);CompoundTag original=GoatmanVignette.run(data);UUID round=original.getUUID("Id");int wrong=original.getInt("Wrong"),tells=original.getInt("Tells"),runner=original.getInt("Runner");
        h.assertTrue(Integer.bitCount(tells)>=2&&Integer.bitCount(tells)<=3&&wrong>=0&&wrong<8&&runner!=wrong&&runner>=0&&runner<8,"one cousin receives two or three tells, and a different real cousin will go for gas");
        h.assertTrue(Math.abs(p.getAttributeValue(Attributes.SCALE)-.84)<.001,"child view multiplies the existing scale instead of destroying it");
        var pet=EntityType.WOLF.create(f.l);pet.tame(p);pet.setPersistenceRequired();pet.moveTo(GoatmanWoods.path(4).add(f.b.getX(),f.b.getY(),f.b.getZ()));f.l.addFreshEntity(pet);CompanionOrders.issue(pet,p,CompanionOrders.Order.DEEPER);
        int[] tick={0};float[] stopped={0};
        h.onEachTick(()->{
            tick[0]++;double progress=tick[0]<=10?0:tick[0]<=30?(tick[0]-10)*.12:tick[0]<=50?2.4+(tick[0]-30)*.4:tick[0]<=70?10.4:Math.min(73,10.4+(tick[0]-70)*.6);f.walk(p,progress);
        });
        // 0.4.163: she is not there before the reader has started to walk.
        h.runAfterDelay(8,()->h.assertTrue(f.cousins().size()==8&&f.children().stream().noneMatch(GoatmanChild::girl),"eight shared apparent cousins are staged, and no child waits on the trail before the reader walks"));
        h.runAfterDelay(45,()->{
            var girl=f.children().stream().filter(GoatmanChild::girl).findFirst().orElseThrow();var own=GoatmanVignette.run(LabyrinthData.get(f.server)).getCompound("Cohort").getCompound(p.getUUID().toString());
            double girlProgress=GoatmanWoods.project(f.rel(girl)).progress();
            h.assertTrue(girlProgress<own.getDouble("Progress")&&girl.speed()>=0&&girl.speed()<=1.37F,"the original child follows behind through native collision with an ordinary forward gait");
            h.assertTrue(GoatmanWoods.project(f.rel(pet)).progress()<own.getDouble("Progress"),"a DEEPER command cannot send the actual companion ahead");
        });
        h.runAfterDelay(60,()->{
            // Progress 10.4: the first hollow is ahead. Something stands in it, its back to the trail, for this latecomer only.
            var shapes=f.l.getEntitiesOfClass(GoatmanFigure.class,p.getBoundingBox().inflate(40),s->s.viewer().filter(p.getUUID()::equals).isPresent());
            h.assertTrue(shapes.size()==1&&shapes.getFirst().purpose.equals("hollow0")&&Math.abs(Mth.wrapDegrees(shapes.getFirst().getYRot()-GoatmanWoods.HOLLOW_YAW[0]))<1,"one private shape stands in the first hollow, facing away from the trail");
            var hollow=f.b.offset(-3,0,-18);h.assertTrue(f.l.getBlockState(hollow).isAir()&&f.l.getBlockState(hollow.above()).isAir()&&!f.l.getBlockState(hollow.below()).isAir(),"the hollow is a real space in the woods beside the trail");
            stopped[0]=f.children().stream().filter(GoatmanChild::girl).findFirst().orElseThrow().walk(0);
        });
        h.runAfterDelay(66,()->{var girl=f.children().stream().filter(GoatmanChild::girl).findFirst().orElseThrow();h.assertTrue(GoatmanWoods.project(f.rel(girl)).progress()<=f.run().getCompound("Cohort").getCompound(p.getUUID().toString()).getDouble("Progress")&&girl.speed()<=1.37F,"the child catches up at walking speed while the player waits, without moving ahead or snapping to position");
            var loaded=LabyrinthData.FACTORY.deserializer().apply(LabyrinthData.get(f.server).save(new CompoundTag(),f.l.registryAccess()),f.l.registryAccess());f.server.overworld().getDataStorage().set("the_oldest_house_labyrinth",loaded);
        });
        h.runAfterDelay(160,()->{
            var r=GoatmanVignette.run(LabyrinthData.get(f.server));h.assertTrue(r.getUUID("Id").equals(round)&&r.getInt("Wrong")==wrong&&r.getInt("Tells")==tells&&r.getInt("Runner")==runner,"saved reload never rerolls the identity, tells or the cousin who goes for gas");
            h.assertTrue(r.getCompound("Cohort").getCompound(p.getUUID().toString()).getBoolean("Arrived")&&f.children().stream().noneMatch(GoatmanChild::girl),"the trail reaches the clearing after the apparition disappears around its bend");
            h.assertTrue(f.l.getEntitiesOfClass(GoatmanFigure.class,p.getBoundingBox().inflate(80),s->s.viewer().filter(p.getUUID()::equals).isPresent()).isEmpty(),"both shapes are gone once the latecomer is past them");
            h.assertTrue(GoatmanVignette.expectedCount(r)==8&&GoatmanVignette.presentCount(f.l,f.b)==9&&!WitnessAccount.has(LabyrinthData.get(f.server),p.getUUID(),WitnessAccount.Story.GOATMAN),"arrival presents the larger cast's discrepancy without resolution credit");
            h.assertTrue(CompanionOrders.order(pet)==CompanionOrders.Order.DEEPER&&pet.getOwnerUUID().equals(p.getUUID()),"temporary refusal preserves the native pet and saved order");
            p.teleportTo(f.server.overworld(),100,80,100,0,0);p.hasChangedDimension();GoatmanVignette.tick(f.server);h.assertTrue(Math.abs(p.getAttributeValue(Attributes.SCALE)-1.2)<.001,"leaving restores the pre-existing scale");h.succeed();
        });
        });
    }

    private static Fixture follower,gaze;
    @AfterBatch(batch="goat_follow145") public static void cleanFollower(ServerLevel l){if(follower!=null){follower.close();follower=null;}}
    @AfterBatch(batch="goat_gaze145") public static void cleanGaze(ServerLevel l){if(gaze!=null){gaze.close();gaze=null;}}
    private static GoatmanChild trailGirl(Fixture f){return f.children().stream().filter(GoatmanChild::girl).findFirst().orElseThrow();}
    @GameTest(template="empty",batch="goat_follow145",timeoutTicks=2400)
    public static void theTrailChildKeepsBehindHeadDownAndIsSimplyFurtherOffWhenTheReaderTurnsBack(GameTestHelper h){
        follower=new Fixture(h,28600);var f=follower;var p=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        int[] tick={0};float[] heading={0};double[] held={0};boolean[] begun={false};
        h.onEachTick(()->{
            if(!begun[0])return;tick[0]++;int t=tick[0];
            double progress=t<=10?0:t<=50?(t-10)*.3:t<=80?12:t<=90?12-(t-80)*.3:9;f.walk(p,progress);
            if(t<=12||t>110)return;
            // 0.4.163: she appears only once the reader has walked a little way, behind them.
            if(progress<GoatmanVignette.FOLLOW_START){h.assertTrue(f.children().stream().noneMatch(GoatmanChild::girl),"no child on the trail before the reader has walked a few steps: "+progress);return;}
            if(f.children().stream().noneMatch(GoatmanChild::girl)&&progress<GoatmanVignette.FOLLOW_START+.7)return;
            var girl=trailGirl(f);double own=GoatmanWoods.project(f.rel(girl)).progress();
            h.assertTrue(own<=Math.max(0,progress-GoatmanVignette.FOLLOW_GAP)+.6&&Math.abs(girl.getXRot()-GoatmanVignette.HEAD_TUCKED)<.01&&girl.speed()<=1.37F,"she keeps behind the reader with her head bowed, never faster than a walk: "+own+" / "+progress);
            if(t==80){heading[0]=girl.getYRot();held[0]=own;h.assertTrue(Math.abs(own-(12-GoatmanVignette.FOLLOW_GAP))<.5,"standing still, she settles a few steps behind: "+own);}
            if(t>81&&t<=92)h.assertTrue(girl.speed()==0&&Math.abs(Mth.wrapDegrees(girl.getYRot()-heading[0]))<2,"turned back towards, she takes no step and does not turn: speed="+girl.speed()+" yaw="+girl.getYRot());
            if(t==100)h.assertTrue(own<held[0]-2.2,"she is simply further off: "+own+" from "+held[0]);
        });
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the trail's native entity sections are ready")).thenExecute(()->{h.assertTrue(GoatmanVignette.enter(p),"the latecomer enrolls");begun[0]=true;})
            .thenWaitUntil(()->h.assertTrue(tick[0]>110,"the walk, the wait and the turn back are done")).thenSucceed();
    }
    @GameTest(template="empty",batch="goat_gaze145",timeoutTicks=2400)
    public static void theShapeInTheHollowIsGoneTheMomentTheReaderLooksStraightAtIt(GameTestHelper h){
        gaze=new Fixture(h,28900);var f=gaze;var p=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        int[] tick={0};boolean[] begun={false},looking={false};
        h.onEachTick(()->{if(!begun[0]||looking[0])return;tick[0]++;f.at(p,Math.min(GoatmanWoods.HOLLOWS[0],tick[0]*.4));p.setYRot(0);p.setYHeadRot(0);});
        java.util.function.Supplier<List<GoatmanFigure>> shapes=()->f.l.getEntitiesOfClass(GoatmanFigure.class,p.getBoundingBox().inflate(40),s->s.viewer().filter(p.getUUID()::equals).isPresent()&&s.purpose.equals("hollow0"));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the trail's native entity sections are ready")).thenExecute(()->{h.assertTrue(GoatmanVignette.enter(p),"the latecomer enrolls");begun[0]=true;})
            .thenWaitUntil(()->h.assertTrue(tick[0]*.4>=GoatmanWoods.HOLLOWS[0]&&shapes.get().size()==1,"facing back down the trail, the reader comes level with a shape standing in the first hollow"))
            .thenIdle(10)
            .thenExecute(()->{h.assertTrue(shapes.get().size()==1,"it stays while nobody looks at it");looking[0]=true;var shape=shapes.get().getFirst();
                p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,shape.position().add(0,1.3,0));p.setYHeadRot(p.getYRot());})
            .thenWaitUntil(()->h.assertTrue(shapes.get().isEmpty()&&GoatmanVignette.run(LabyrinthData.get(f.server)).getCompound("Cohort").getCompound(p.getUUID().toString()).getBoolean("Hollow0"),"looked at straight on, it is gone"))
            .thenIdle(40)
            .thenExecute(()->h.assertTrue(shapes.get().isEmpty(),"and it does not come back"))
            .thenSucceed();
    }

    @GameTest(template="empty",batch="goat_night",timeoutTicks=2400)
    public static void aNightDoneRightCountsLetsTheCousinInKeepsItOutAndEndsAnOldHaunting(GameTestHelper h){
        night=new Fixture(h,28300);var f=night;var a=f.player();var b=f.player();
        f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the scene's native entity sections are ready")).thenExecute(()->{
        // b brought something home from an earlier night; getting this one right ends it.
        GoatmanHaunt.haunt(b,3,GoatmanVignette.FACE|GoatmanVignette.SILENT);
        h.assertTrue(GoatmanVignette.enter(a)&&GoatmanVignette.enter(b),"both native players join the same evening");
        var observer=f.player();observer.gameMode.changeGameModeForPlayer(GameType.SPECTATOR);f.indoors(observer);
        f.evening(List.of(a,b),GoatmanVignette.SUPPER-2);var start=f.run();int wrong=start.getInt("Wrong"),runner=start.getInt("Runner");
        h.assertTrue(f.cousins().size()==4&&f.cousin(runner).isEmpty(),"the cousin who went for gas is not at the camp");
        h.assertTrue(f.l.getBlockState(f.b.offset(-2,1,-61)).getValue(StairBlock.FACING)==Direction.WEST&&f.l.getBlockState(f.b.offset(2,1,-61)).getValue(StairBlock.FACING)==Direction.EAST,"every chair's back is behind its sitter, who faces the table");
        h.assertTrue(f.l.getBlockState(f.b.offset(0,4,-62)).is(Blocks.LANTERN)&&f.l.getBlockState(f.b.offset(-7,3,-57)).is(Blocks.LANTERN)&&f.l.getBlockState(f.b.offset(7,3,-57)).is(Blocks.LANTERN)&&f.l.getBlockState(f.b.offset(-7,2,-59)).isAir()&&f.l.getBlockState(f.b.offset(-7,3,-59)).isAir()&&f.l.getBlockState(f.b.offset(7,2,-59)).isAir()&&f.l.getBlockState(f.b.offset(7,3,-59)).isAir()&&!f.l.getBlockState(f.b.offset(0,5,-63)).is(Blocks.SEA_LANTERN),"warm lamps hang over the table and stand beside both bunks, both front windows stay unobstructed, and the cold ceiling lights are gone");
        f.click(a,GoatmanWoods.STOVE);h.assertTrue(f.run().getInt("Pan")==6&&a.getInventory().countItem(GoatmanRegistry.BRAT.get())==0,"a pan is not served before supper");
        h.runAfterDelay(4,()->{
            GoatmanVignette.hurry(f.l,f.b);
            for(var c:f.cousins()){int i=c.getPersistentData().getInt(GoatmanVignette.INDEX);var seat=f.rel(c);
                h.assertTrue(c.seated()&&Math.abs(seat.y-1.5)<.01&&f.l.getBlockState(BlockPos.containing(c.position())).getBlock() instanceof StairBlock,"cousin "+i+" sits on a real chair at seat height: "+seat);}
            var r=f.run();h.assertTrue(r.getInt("Pan")==2&&Integer.bitCount(r.getInt("Served"))==4,"four sit down and four brats leave the pan: three cousins and the one that is not");
            f.click(a,GoatmanWoods.STOVE);f.click(b,GoatmanWoods.PAN);f.click(a,GoatmanWoods.STOVE);
            h.assertTrue(f.run().getInt("Pan")==0&&a.getInventory().countItem(GoatmanRegistry.BRAT.get())==1&&b.getInventory().countItem(GoatmanRegistry.BRAT.get())==1,"each child takes one brat and the pan is empty; nothing is left for the cousin out getting gas");
            r=f.run();r.putInt("Clock",GoatmanVignette.EXTRA_OUT-1);f.run(r);
        });
        h.runAfterDelay(8,()->{
            GoatmanVignette.hurry(f.l,f.b);var extra=f.cousin(wrong).orElseThrow();
            h.assertTrue(f.run().getInt("ExtraState")==GoatmanVignette.X_FIRE&&!GoatmanWoods.indoors(f.rel(extra))&&extra.position().distanceTo(Vec3.atCenterOf(f.b.offset(GoatmanWoods.FIRE)))<3,"after supper the one that is not a cousin goes and stands by the fire");
            f.click(a,GoatmanWoods.DOOR);h.assertTrue(!GoatmanWoods.doorOpen(f.l,f.b),"a child shuts the door at dusk");
            var r=f.run();r.putInt("Clock",GoatmanVignette.RUNNER_BACK-1);f.run(r);
        });
        h.runAfterDelay(12,()->{
            GoatmanVignette.hurry(f.l,f.b);h.assertTrue(f.run().getInt("RunnerState")==GoatmanVignette.R_KNOCKING&&f.cousin(runner).isPresent(),"the cousin comes back up the trail calling, and knocks at the shut door");
            var r=f.run();r.putInt("Clock",GoatmanVignette.RUNNER_BACK+79);f.run(r);
        });
        h.runAfterDelay(15,()->{
            h.assertTrue(f.run().getInt("Demand")<0,"his words at the door are his own, in an ordinary voice");
            f.click(a,GoatmanWoods.DOOR);GoatmanVignette.hurry(f.l,f.b);
            h.assertTrue(f.run().getInt("RunnerState")==GoatmanVignette.R_INSIDE&&GoatmanWoods.indoors(f.rel(f.cousin(runner).orElseThrow())),"opening for him lets him in");
            f.click(a,GoatmanWoods.DOOR);
            h.assertTrue(!GoatmanWoods.windowShut(f.l,f.b),"the bathroom window was left propped open");f.use(b,GoatmanWoods.WINDOW);
            h.assertTrue(GoatmanWoods.windowShut(f.l,f.b),"a native use shuts the bathroom window");
            var r=f.run();r.putInt("Clock",GoatmanVignette.SILENCE-1);f.run(r);
        });
        h.runAfterDelay(18,()->{
            var r=f.run();h.assertTrue(r.getBoolean("Silence")&&r.getInt("ExtraState")==GoatmanVignette.X_APPROACH&&r.getInt("RunnerState")==GoatmanVignette.R_INSIDE,"the woods go quiet with the cousin safely in, and the thing starts for the door");
            h.assertTrue(f.l.getBlockState(f.b.offset(GoatmanWoods.PORCH_LIGHT)).isAir(),"the porch light goes out in the quiet");
            GoatmanVignette.hurry(f.l,f.b);
            h.assertTrue(f.run().getInt("ExtraState")==GoatmanVignette.X_DOOR&&!GoatmanWoods.indoors(f.rel(f.cousin(wrong).orElseThrow())),"unwatched, it reaches the shut door and stays outside it");
            r=f.run();r.putInt("Clock",GoatmanVignette.GATHER_TICKS-1);f.run(r);
        });
        h.runAfterDelay(21,()->{
            var r=f.run();h.assertTrue(r.getInt("Phase")==GoatmanVignette.VIGIL&&!GoatmanWoods.doorOpen(f.l,f.b),"night falls on a shut door");
            r.putInt("Clock",GoatmanVignette.WINDOW_TRY-1);f.run(r);
        });
        h.runAfterDelay(24,()->{
            var r=f.run();h.assertTrue(r.getInt("ExtraState")==GoatmanVignette.X_DOOR&&r.getInt("Demand")>0,"the shut window keeps it out; what knocks uses the cousin's words without his voice");
            r.putInt("Clock",GoatmanVignette.VIGIL_TICKS-3);var cohort=r.getCompound("Cohort");for(var p:List.of(a,b)){var own=cohort.getCompound(p.getUUID().toString());own.putInt("Vigil",GoatmanVignette.VIGIL_TICKS-3);cohort.put(p.getUUID().toString(),own);}r.put("Cohort",cohort);f.run(r);
        });
        h.runAfterDelay(28,()->{
            var data=LabyrinthData.get(f.server);var r=f.run();
            h.assertTrue(r.getInt("Phase")==GoatmanVignette.DAWN&&r.getBoolean("Right"),"morning comes on a night done right");
            h.assertTrue(WitnessAccount.has(data,a.getUUID(),WitnessAccount.Story.GOATMAN)&&WitnessAccount.has(data,b.getUUID(),WitnessAccount.Story.GOATMAN),"both children who sat out the whole night resolve their own story");
            for(var p:List.of(a,b)){var own=GoatmanVignette.personal(data,p.getUUID());
                h.assertTrue(own.contains(GoatmanVignette.EXTRA_FACE)&&own.getInt(GoatmanVignette.EXTRA_FACE)==r.getInt("Skin"+wrong),"0.4.655: each child who counted right keeps the face the one too many wore, for its figure on the great staircase");}
            for(var p:List.of(a,b)){var held=p.getInventory().items.stream().filter(s->s.getItem() instanceof TallyCounterItem).toList();
                h.assertTrue(held.size()==1&&TallyCounterItem.carries(p),p.getGameProfile().getName()+" takes home one counter, theirs alone");}
            h.assertTrue(!GoatmanHaunt.haunted(data,b.getUUID())&&f.children().stream().anyMatch(c->c.getTags().contains("TrailerWalk")&&c.viewer().filter(b.getUUID()::equals).isPresent()),"b's old haunting ends, and what followed them home walks out with them for the last time");
            h.assertTrue(!WitnessAccount.has(data,observer.getUUID(),WitnessAccount.Story.GOATMAN)&&!GoatmanVignette.childScale(observer),"a spectator receives neither credit nor forced child scale");
            h.assertTrue(f.cousin(wrong).isEmpty()&&f.cousin(runner).isPresent(),"in the morning the thing is not among them, and the cousin is");
            h.assertTrue(f.l.getBrightness(LightLayer.BLOCK,f.b.offset(-6,2,-58))>=8&&f.l.getBrightness(LightLayer.BLOCK,f.b.offset(-5,1,-75))>=8,"the bunks and the kitchenette are lit well enough to see a face");
            h.assertTrue(!GoatmanVignette.canDeal(data,a.getUUID())&&GoatmanVignette.canDeal(data,UUID.randomUUID())&&!data.isCompleted(GoatmanVignette.ID),"a personal ending exhausts only its own explorer's encounter");h.succeed();
        });
        });
    }

    @GameTest(template="empty",batch="goat_taken",timeoutTicks=2400)
    public static void openingTheDoorAtNightTakesTheOpenerAliveAndWholeAndItComesHomeWithThem(GameTestHelper h){
        taken=new Fixture(h,28600);var f=taken;var a=f.nativePlayer("brace_opener");var peer=f.player();GoatmanVignette.enter(a);GoatmanVignette.enter(peer);f.night(List.of(a,peer),200,true);
        f.l.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(false,f.server);
        var axe=new ItemStack(Items.IRON_AXE);axe.setDamageValue(37);a.getInventory().setItem(4,axe.copy());a.getInventory().setItem(5,new ItemStack(Items.BREAD,3));
        // Run 1349: a fixed four ticks could reach the door before the opener was inside the night's vigil on a slow full suite,
        // and the door simply opened. The opener now waits until they are inside, in the vigil and still keeping it.
        h.startSequence().thenWaitUntil(()->{var r=GoatmanVignette.run(LabyrinthData.get(f.server));boolean active=r.getCompound("Cohort").getCompound(a.getUUID().toString()).getBoolean("Active");
            h.assertTrue(GoatmanVignette.inside(a)&&r.getInt("Phase")==GoatmanVignette.VIGIL&&active,"the opener is inside, in the night's vigil and keeping it: inside "+GoatmanVignette.inside(a)+", phase "+r.getInt("Phase")+", active "+active);}).thenExecute(()->{
            var frame=(TrailerDoorBlockEntity)f.l.getBlockEntity(f.b.offset(GoatmanWoods.DOOR));
            a.moveTo(f.b.getX()+.5,f.b.getY()+1,f.b.getZ()-56,0,0);a.setShiftKeyDown(true);
            f.click(a,GoatmanWoods.DOOR);
            h.assertTrue(GoatmanVignette.inside(a)&&!GoatmanWoods.doorOpen(f.l,f.b),"a shoulder against the door leaves the latch shut");
            var pressure=f.run();frame.resetStress();
            GoatmanStalking.impact(f.l,f.b,pressure,null,GoatmanWoods.DOOR,3);
            h.assertTrue(frame.stress()==2,"one blow softened by a reader inside");
            a.setYRot(180);GoatmanStalking.impact(f.l,f.b,pressure,null,GoatmanWoods.DOOR,3);
            h.assertTrue(pressure.getCompound("Cohort").getCompound(a.getStringUUID()).getInt(GoatmanStalking.HELD)==1,"the blow a reader took on their shoulder is theirs to remember");
            h.assertTrue(java.util.Arrays.stream(pressure.getIntArray("FearQueue0472")).filter(q->q==GoatmanFear.HELD).count()==1&&GoatmanFear.line(GoatmanFear.HELD).startsWith("At the latch: Somebody's got it with me."),"the cousin at the latch feels the door held");
            h.assertTrue(frame.stress()==5,"turning away releases the frame");
            h.assertTrue(pressure.getCompound("Cohort").getCompound(a.getStringUUID()).getInt(GoatmanStalking.HELD)==1&&java.util.Arrays.stream(pressure.getIntArray("FearQueue0472")).filter(q->q==GoatmanFear.HELD).count()==1,"a blow not held is not counted, and the cousin says it once");
            a.setYRot(0);GoatmanStalking.impact(f.l,f.b,pressure,null,GoatmanWoods.DOOR,3);
            h.assertTrue(pressure.getCompound("Cohort").getCompound(a.getStringUUID()).getInt(GoatmanStalking.HELD)==2&&java.util.Arrays.stream(pressure.getIntArray("FearQueue0472")).filter(q->q==GoatmanFear.HELD).count()==1,"a second blow held is counted, and the cousin still says it only once: held "+pressure.getCompound("Cohort").getCompound(a.getStringUUID()).getInt(GoatmanStalking.HELD)+", said "+java.util.Arrays.stream(pressure.getIntArray("FearQueue0472")).filter(q->q==GoatmanFear.HELD).count());
            var held=new CompoundTag();held.putInt(GoatmanStalking.HELD,2);var story=WitnessAccount.Story.GOATMAN;
            h.assertTrue(GoatmanVignette.witness(held,story.text).contains("I put my shoulder to it and felt every blow come through. I kept it closed until the knocking stopped.")&&GoatmanVignette.witness(new CompoundTag(),story.text).equals(story.text),"the account says who held the door");
            a.setShiftKeyDown(false);a.setYRot(0);
            f.click(a,GoatmanWoods.DOOR);var data=LabyrinthData.get(f.server);
            h.assertTrue(a.isAlive()&&!a.isDeadOrDying()&&a.getInventory().getItem(4).is(Items.IRON_AXE)&&a.getInventory().getItem(4).getDamageValue()==37&&a.getInventory().countItem(Items.BREAD)==3,"the opener is neither killed nor stripped of anything");
            h.assertTrue(!GoatmanVignette.inside(a)&&a.position().distanceToSqr(HideAndClap.manorRespawn(f.origin))<1&&!GoatmanVignette.childScale(a),"the opener is simply gone from the trailer, at normal size");
            h.assertTrue(GoatmanHaunt.haunted(data,a.getUUID()),"it went with them");
            h.assertTrue(!WitnessAccount.has(data,a.getUUID(),WitnessAccount.Story.GOATMAN)&&!GoatmanWoods.doorOpen(f.l,f.b),"no credit, and the door is shut again behind: open "+GoatmanWoods.doorOpen(f.l,f.b));
            h.assertTrue(peer.isAlive()&&GoatmanVignette.inside(peer)&&!GoatmanHaunt.haunted(data,peer.getUUID()),"the peer's night goes on untouched");
            // At home: the next day it has eaten with them, and it is seen standing off to one side.
            var floor=a.blockPosition().offset(-20,-1,-20);for(var at:BlockPos.betweenClosed(floor,floor.offset(40,0,40)))f.l.setBlock(at,Blocks.STONE.defaultBlockState(),2);
            for(var at:BlockPos.betweenClosed(floor.above(),floor.offset(40,4,40)))if(!f.l.getBlockState(at).isAir())f.l.setBlock(at,Blocks.AIR.defaultBlockState(),2);
            // A glimpse stands only where entities are loaded, so the floor's native sections are held and awaited first.
            f.chunks.hold(f.l,new AABB(floor.getX(),floor.getY(),floor.getZ(),floor.getX()+41,floor.getY()+5,floor.getZ()+41));
            // Run 1483: the overworld's day is shared with the rest of the suite and can roll over while the glimpse is awaited,
            // and it eats again on the new day, so the pack is checked against what the haunting has eaten.
            h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the home floor's native sections are loaded")).thenExecute(()->{
                var own=GoatmanVignette.personal(data,a.getUUID());own.putLong("HauntDay",HouseCalendar.today(f.server)-1);own.putLong("NextGlimpse",0);
                CompoundTag all=data.state(GoatmanVignette.ID),players=all.getCompound("Players");players.put(a.getUUID().toString(),own);all.put("Players",players);data.setState(GoatmanVignette.ID,all);
            }).thenWaitUntil(()->home(h,f,a)).thenExecute(h::succeed);
        });
    }
    /** Checked each tick until it holds: the haunting runs on its own once-a-second clock. Failures say what was there instead. */
    private static void home(GameTestHelper h,Fixture f,ServerPlayer a){
        int eaten=GoatmanVignette.personal(LabyrinthData.get(f.server),a.getUUID()).getInt("Eaten"),bread=a.getInventory().countItem(Items.BREAD);
        h.assertTrue(eaten>=1&&bread==3-eaten,"a piece of food is gone from the pack for each day it has eaten with them: "+bread+" left, eaten "+eaten);
        var seen=f.l.getEntitiesOfClass(GoatmanFigure.class,a.getBoundingBox().inflate(20),s->s.viewer().filter(a.getUUID()::equals).isPresent());
        var any=f.l.getEntitiesOfClass(GoatmanFigure.class,a.getBoundingBox().inflate(64),s->true).stream().map(s->s.purpose+"@"+s.blockPosition().toShortString()+" for "+s.viewer().map(id->id.equals(a.getUUID())?"them":"another").orElse("nobody")).toList();
        var own=GoatmanVignette.personal(LabyrinthData.get(f.server),a.getUUID());
        h.assertTrue(seen.size()==1&&seen.getFirst().distanceTo(a)>9&&seen.getFirst().purpose.equals("glimpse"),"the thing itself is glimpsed, ten or more blocks off, by them alone: at "+a.blockPosition().toShortString()+" figures "+any+" next glimpse "+own.getLong("NextGlimpse")+" now "+f.server.overworld().getGameTime());
        var look=a.getLookAngle();var to=seen.getFirst().position().subtract(a.position()).normalize();h.assertTrue(look.dot(to)<.6,"it stands off to one side of where they look, not in front of them");
        h.assertTrue(GoatmanRegistry.FIGURE.get().getDimensions().height()>2,"it is taller than a man");
    }

    @GameTest(template="empty",batch="goat_window",timeoutTicks=2400)
    public static void anOpenBathroomWindowLetsItInAndItWalksHomeWithEveryone(GameTestHelper h){
        window=new Fixture(h,28900);var f=window;var a=f.player();var b=f.player();
        f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the scene's native entity sections are ready")).thenExecute(()->{
        GoatmanVignette.enter(a);GoatmanVignette.enter(b);f.night(List.of(a,b),GoatmanVignette.WINDOW_TRY-2,false);
        int wrong=f.run().getInt("Wrong");
        h.runAfterDelay(4,()->{
            h.assertTrue(f.run().getInt("ExtraState")==GoatmanVignette.X_WINDOW,"with the window propped open it does not wait at the door");
            GoatmanVignette.hurry(f.l,f.b);var it=f.cousin(wrong).orElseThrow();
            h.assertTrue(f.run().getInt("ExtraState")==GoatmanVignette.X_FLOOR&&GoatmanWoods.indoors(f.rel(it))&&it.hasPose(Pose.SLEEPING),"it comes out of the bathroom and lies down on the floor among them");
            h.assertTrue(f.cousins().stream().filter(c->GoatmanWoods.indoors(f.rel(c))).count()==5,"there is one more child inside than went to bed");
            var r=f.run();r.putInt("Clock",GoatmanVignette.VIGIL_TICKS-3);var cohort=r.getCompound("Cohort");for(var p:List.of(a,b)){var own=cohort.getCompound(p.getUUID().toString());own.putInt("Vigil",GoatmanVignette.VIGIL_TICKS-3);cohort.put(p.getUUID().toString(),own);}r.put("Cohort",cohort);f.run(r);
        });
        h.runAfterDelay(8,()->{
            var data=LabyrinthData.get(f.server);var r=f.run();
            h.assertTrue(r.getInt("Phase")==GoatmanVignette.DAWN&&!r.getBoolean("Right"),"morning comes on a night it got into");
            for(var p:List.of(a,b)){
                h.assertTrue(GoatmanHaunt.haunted(data,p.getUUID())&&!WitnessAccount.has(data,p.getUUID(),WitnessAccount.Story.GOATMAN)&&!TallyCounterItem.carries(p),p.getGameProfile().getName()+" takes it home instead of the count");
                h.assertTrue(f.children().stream().anyMatch(c->c.getTags().contains("TrailerWalk")&&c.viewer().filter(p.getUUID()::equals).isPresent()&&c.tells()==r.getInt("Tells")),"it walks out with "+p.getGameProfile().getName()+", wearing the cousin's shape it wore");
                h.assertTrue(LabyrinthDealer.rememberedWeight(data,p.getUUID(),LabyrinthPlace.GOATMAN,1)>=24,"the trailer stays near for a reader it followed home");
            }
            h.assertTrue(GoatmanVignette.canDeal(data,a.getUUID()),"a haunted reader may come back for another night");h.succeed();
        });
        });
    }

    private static Fixture dash;
    @AfterBatch(batch="goat_dash0477") public static void cleanDash(ServerLevel l){if(dash!=null){dash.close();dash=null;}}
    @GameTest(template="empty",batch="goat_dash0477",timeoutTicks=2400)
    public static void whileItWaitsAtTheDoorEachReaderInsideSeesItTearRoundTheTrailerStrikingEveryWindow(GameTestHelper h){
        dash=new Fixture(h,35300);var f=dash;var a=f.player();var peer=f.player();f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        int[] struck={0,0};boolean[] passing={false};GoatmanFigure[] mine={null};
        h.onEachTick(()->{var it=mine[0];if(it==null||it.isRemoved())return;struck[0]=Math.max(struck[0],it.struck);
            var at=f.rel(it);if(Math.abs(at.z+66.5)<3&&Math.abs(Math.abs(at.x)-9.5)<.6)passing[0]=true;});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the trailer's native entity sections are ready")).thenExecute(()->{
            GoatmanVignette.enter(a);GoatmanVignette.enter(peer);var r=f.run();h.assertTrue(GoatmanVignette.fresh(r),"a fresh round");
            r.putInt("Phase",GoatmanVignette.VIGIL);r.putInt("Clock",200);r.putInt("ExtraState",GoatmanVignette.X_DOOR);r.putInt("StalkLeg0465",99);r.putLong("LastImpact0465",0);f.cohort(r,List.of(a,peer),200);f.run(r);
            // Neither reader needs to be looking out of a window: one sits in the aisle, the other faces the back of the trailer.
            a.moveTo(f.b.getX()-3.5,f.b.getY()+1,f.b.getZ()-62.5,0,0);a.setYHeadRot(0);peer.moveTo(f.b.getX()+.5,f.b.getY()+1,f.b.getZ()-60.5,180,0);peer.setYHeadRot(180);
            var own=r.getCompound("Cohort").getCompound(a.getUUID().toString());var other=r.getCompound("Cohort").getCompound(peer.getUUID().toString());
            r.putInt("AssaultAt0465",100);GoatmanStalking.dash(f.l,f.b,r,a,own);
            h.assertTrue(own.getInt("Laps0484")==0,"the private late-night lap cannot skip the original body's independent seven-demand sequence");
            r.putBoolean("AssaultDone0465",true);GoatmanStalking.impact(f.l,f.b,r,null,GoatmanWoods.DOOR,2);
            GoatmanStalking.dash(f.l,f.b,r,a,own);GoatmanStalking.dash(f.l,f.b,r,peer,other);
            var laps=f.l.getEntitiesOfClass(GoatmanFigure.class,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN),s->s.purpose.equals("lap"));
            h.assertTrue(laps.size()==2&&laps.stream().anyMatch(s->s.viewer().filter(a.getUUID()::equals).isPresent())&&laps.stream().anyMatch(s->s.viewer().filter(peer.getUUID()::equals).isPresent())&&own.getInt("Laps0484")==1&&other.getInt("Laps0484")==1&&r.getLong("LastImpact0465")==f.l.getGameTime()&&r.getLong("LastImpactPos0465")==f.b.offset(GoatmanWoods.DOOR).asLong(),"each reader sees their own lap in the same native tick as an actual front-door impact");
            var it=laps.stream().filter(s->s.viewer().filter(a.getUUID()::equals).isPresent()).findFirst().orElseThrow();mine[0]=it;var start=f.rel(it);
            h.assertTrue(Math.abs(Math.abs(start.x)-9.5)<.01&&(Math.abs(start.z+51.5)<.01||Math.abs(start.z+78.5)<.01),"it starts at a corner just off the walls: "+start);
            GoatmanStalking.dash(f.l,f.b,r,a,own);h.assertTrue(own.getInt("Laps0484")==1,"not again while it is still going round");
        }).thenWaitUntil(()->h.assertTrue(mine[0]!=null&&mine[0].isRemoved(),"wait for the lap to end")).thenExecute(()->{
            h.assertTrue(passing[0],"it ran past the middle side window, close enough to the glass to be seen");
            h.assertTrue(struck[0]==GoatmanStalking.ALL_STRUCK,"it struck all five side windows and the back wall on the way round: "+Integer.toBinaryString(struck[0]));
            h.succeed();
        });
    }

    @GameTest(template="empty",batch="goat_lost",timeoutTicks=200)
    public static void theCousinLeftKnockingAtDuskIsGoneWhenTheWoodsGoQuietAndItTakesHisPlace(GameTestHelper h){
        lost=new Fixture(h,29200);var f=lost;var a=f.player();GoatmanVignette.enter(a);f.evening(List.of(a),GoatmanVignette.RUNNER_BACK-1);
        var start=f.run();int runner=start.getInt("Runner");start.putInt("ExtraState",GoatmanVignette.X_FIRE);f.run(start);GoatmanWoods.door(f.l,f.b,false);GoatmanWoods.setWindow(f.l,f.b,true);
        h.runAfterDelay(3,()->{
            GoatmanVignette.hurry(f.l,f.b);h.assertTrue(f.run().getInt("RunnerState")==GoatmanVignette.R_KNOCKING,"he is back and knocking at a shut door");
            var r=f.run();r.putInt("Clock",GoatmanVignette.SILENCE-1);f.run(r);
        });
        h.runAfterDelay(6,()->{
            var r=f.run();h.assertTrue(r.getInt("RunnerState")==GoatmanVignette.R_LOST&&r.getInt("Demand")==-99&&f.cousin(runner).isEmpty(),"when the woods go quiet his knocking stops mid-word and he is not there");
            f.night(List.of(a),GoatmanVignette.VIGIL_TICKS-3,true);r=f.run();r.putInt("RunnerState",GoatmanVignette.R_LOST);f.run(r);
        });
        h.runAfterDelay(10,()->{
            var data=LabyrinthData.get(f.server);var r=f.run();
            h.assertTrue(r.getInt("Phase")==GoatmanVignette.DAWN&&!r.getBoolean("Right")&&GoatmanHaunt.haunted(data,a.getUUID())&&!WitnessAccount.has(data,a.getUUID(),WitnessAccount.Story.GOATMAN),"keeping the door and window shut is not enough without him");
            h.assertTrue(f.children().stream().anyMatch(c->c.getTags().contains("TrailerWalk")&&c.skin()==r.getInt("Skin"+runner)&&c.tells()==0),"what walks out with them in the morning wears his shape");h.succeed();
        });
    }

    @GameTest(template="empty",batch="goat_counter",timeoutTicks=80)
    public static void theCounterCountsWhatIsReallyThereInsideAndKeepsWatchOutside(GameTestHelper h){
        counter=new Fixture(h,29500);var f=counter;var p=f.player();var other=f.player();
        var spot=f.b.offset(30,30,-30);for(var at:BlockPos.betweenClosed(spot.offset(-8,-1,-8),spot.offset(8,-1,8)))f.l.setBlock(at,Blocks.STONE.defaultBlockState(),2);
        p.teleportTo(f.l,spot.getX()+.5,spot.getY(),spot.getZ()+.5,0,0);other.teleportTo(f.l,spot.getX()+3.5,spot.getY(),spot.getZ()+.5,0,0);
        var pretender=GoatmanRegistry.CHILD.get().create(f.l);pretender.appearance(2,GoatmanVignette.FACE|GoatmanVignette.STILL,null);pretender.moveTo(Vec3.atBottomCenterOf(spot.offset(0,0,4)));f.l.addFreshEntity(pretender);
        var dog=EntityType.WOLF.create(f.l);dog.moveTo(Vec3.atBottomCenterOf(spot.offset(-3,0,3)));f.l.addFreshEntity(dog);
        var mine=TallyCounterItem.forReader(p.getUUID());p.setItemInHand(InteractionHand.MAIN_HAND,mine);
        TallyCounterItem.click(other,mine.copy());h.assertTrue(!pretender.hasEffect(MobEffects.GLOWING),"someone else's counter shows them nothing");
        h.assertTrue(TallyCounterItem.present(p,TallyCounterItem.COUNT_RANGE).size()==4,"it counts everyone really here: its keeper, the other child, the dog and the one pretending");
        TallyCounterItem.click(p,p.getMainHandItem());
        h.assertTrue(pretender.hasEffect(MobEffects.GLOWING)&&!dog.hasEffect(MobEffects.GLOWING)&&!other.hasEffect(MobEffects.GLOWING),"inside the House it shows the one pretending, and nobody else");
        var behind=EntityType.ZOMBIE.create(f.l);behind.setNoAi(true);behind.moveTo(Vec3.atBottomCenterOf(spot.offset(0,0,-4)));f.l.addFreshEntity(behind);
        TallyCounterItem.watch(p);h.assertTrue(TallyCounterItem.lastWarning(p.getUUID())==f.l.getGameTime(),"it clicks on its own when something comes up behind its keeper");
        // Outside, it keeps count over a sleeping keeper.
        var world=f.server.overworld();var bed=new BlockPos(29500,120,29500);
        for(var at:BlockPos.betweenClosed(bed.offset(-6,-1,-6),bed.offset(6,-1,6)))world.setBlock(at,Blocks.STONE.defaultBlockState(),2);
        world.setBlock(bed,Blocks.RED_BED.defaultBlockState().setValue(BedBlock.PART,net.minecraft.world.level.block.state.properties.BedPart.HEAD),2);
        var sleeper=f.player();sleeper.teleportTo(world,bed.getX()+.5,bed.getY(),bed.getZ()+.5,0,0);sleeper.hasChangedDimension();sleeper.getInventory().add(TallyCounterItem.forReader(sleeper.getUUID()));
        sleeper.startSleeping(bed);h.assertTrue(sleeper.isSleeping(),"the keeper is asleep");
        var creeper=EntityType.ZOMBIE.create(world);creeper.setNoAi(true);creeper.moveTo(Vec3.atBottomCenterOf(bed.offset(4,0,3)));world.addFreshEntity(creeper);
        TallyCounterItem.watch(sleeper);
        h.assertTrue(!sleeper.isSleeping()&&creeper.hasEffect(MobEffects.GLOWING),"outside, something close wakes its keeper and is shown to them");
        creeper.discard();world.setBlock(bed,Blocks.AIR.defaultBlockState(),2);behind.discard();pretender.discard();dog.discard();h.succeed();
    }

    private static Fixture openWoods;
    @AfterBatch(batch="goat_sky0827") public static void cleanOpenWoods(ServerLevel l){if(openWoods!=null){openWoods.close();openWoods=null;}}
    /**
     * 0.4.827 (docs/SKY_0_4_827.md): the woods stood in a room painted in bands of orange, purple and blue, with a flat lid over the crowns.
     * They end in an edge nobody sees now, which stops a body and the light as the walls did, and the sky behind it is drawn on each reader's
     * own screen. The way in stands in a gate under the hedge. Walls an older House painted come down at the next nightfall, dawn or evening.
     */
    @GameTest(template="empty",batch="goat_sky0827",timeoutTicks=2400)
    public static void theWoodsEndUnderAnOpenSkyAndNotAtPaintedWalls(GameTestHelper h){
        var f=openWoods=new Fixture(h,107800);f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the woods are here")).thenExecute(()->{
            openSky(f,"as they are built");
            GoatmanWoods.atmosphere(f.l,f.b,true);openSky(f,"at night");
            GoatmanWoods.atmosphere(f.l,f.b,false);openSky(f,"at dawn");
            for(var at:BlockPos.betweenClosed(f.b.offset(-23,0,-82),f.b.offset(23,13,0))){var r=at.subtract(f.b);
                if(r.getY()==13||Math.abs(r.getX())==23||r.getZ()==-82||r.getZ()==0&&(Math.abs(r.getX())>1||r.getY()>2))
                    f.l.setBlock(at,(r.getY()<5?Blocks.ORANGE_TERRACOTTA:r.getY()<8?Blocks.PURPLE_TERRACOTTA:Blocks.BLUE_TERRACOTTA).defaultBlockState(),2);}
            GoatmanWoods.atmosphere(f.l,f.b,true);openSky(f,"once the walls an older House painted have come down");
        }).thenSucceed();
    }
    private static void openSky(Fixture f,String when){
        int unseen=0;
        for(var at:BlockPos.betweenClosed(f.b.offset(-23,0,-82),f.b.offset(23,13,0))){
            var r=at.subtract(f.b);if(r.getY()!=13&&Math.abs(r.getX())!=23&&r.getZ()!=-82&&r.getZ()!=0)continue;
            var s=f.l.getBlockState(at);boolean throat=r.getZ()==0&&Math.abs(r.getX())<=1&&r.getY()<=2,gate=r.getZ()==0&&Math.abs(r.getX())<=4&&r.getY()<=6;
            if(throat){f.h.assertTrue(s.getCollisionShape(f.l,at).isEmpty(),when+", the way in is free at "+r.toShortString()+": "+s);continue;}
            f.h.assertTrue(Block.isShapeFullBlock(s.getCollisionShape(f.l,at)),when+", nobody walks out of the woods at "+r.toShortString()+": "+s);
            if(s.getRenderShape()==RenderShape.INVISIBLE&&s.getShape(f.l,at).isEmpty()&&s.isSolidRender(f.l,at))unseen++;
            else f.h.assertTrue(gate&&(s.is(net.minecraft.tags.BlockTags.LOGS)||s.is(net.minecraft.tags.BlockTags.LEAVES)),when+", a wall can be seen at "+r.toShortString()+": "+s);
        }
        f.h.assertTrue(unseen>7000,when+", the woods end in the unseen edge all round: "+unseen);
        for(int x=-1;x<=1;x++)for(int y=0;y<=2;y++){var s=f.l.getBlockState(f.b.offset(x,y,1));f.h.assertTrue(!s.is(Blocks.WHITE_TERRACOTTA),when+", the way in stands in bare white wall at "+x+", "+y);}
    }

    @GameTest(template="empty",batch="goat_resume",timeoutTicks=100)
    public static void savedVigilPausesWithoutVisitorsAndDoesNotCreditSomeoneWhoLeft(GameTestHelper h){
        resume=new Fixture(h,29800);var f=resume;var a=f.player();var b=f.player();GoatmanVignette.enter(a);GoatmanVignette.enter(b);f.night(List.of(a,b),GoatmanVignette.VIGIL_TICKS-30,true);
        var data=LabyrinthData.get(f.server);var saved=data.save(new CompoundTag(),f.l.registryAccess());var loaded=LabyrinthData.FACTORY.deserializer().apply(saved,f.l.registryAccess());f.server.overworld().getDataStorage().set("the_oldest_house_labyrinth",loaded);
        a.moveTo(100,80,100);b.moveTo(100,80,100);GoatmanVignette.onLogout(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(a));
        GoatmanVignette.tick(f.server);h.assertTrue(GoatmanVignette.run(loaded).getInt("Clock")==GoatmanVignette.VIGIL_TICKS-30&&!GoatmanVignette.childScale(a),"no visitors means the saved night pauses, and logout removes the transient scale");
        f.indoors(a);GoatmanVignette.enter(a);GoatmanVignette.depart(b);
        h.runAfterDelay(42,()->{
            var current=LabyrinthData.get(f.server);h.assertTrue(WitnessAccount.has(current,a.getUUID(),WitnessAccount.Story.GOATMAN)&&!WitnessAccount.has(current,b.getUUID(),WitnessAccount.Story.GOATMAN),"the saved night resumes but a departed peer gains no credit");
            h.assertTrue(!GoatmanHaunt.haunted(current,b.getUUID()),"leaving before the night is out brings nothing home either");
            int count=WitnessAccount.count(current,a.getUUID());GoatmanVignette.tick(f.server);h.assertTrue(WitnessAccount.count(current,a.getUUID())==count,"the ending cannot farm repeated resolutions");h.succeed();
        });
    }
    private static Fixture another0852;
    /** 0.4.852: somebody who had their own evening quits in the trailer in the morning, and comes back in another's night. The door is shut then, and no hand of theirs opens it: they are at the head of the trail. */
    @GameTest(template="empty",batch="goat_anothers_night",timeoutTicks=2400)
    public static void whoeverComesBackIntoAnothersNightIsAtTheHeadOfTheTrail(GameTestHelper h){
        another0852=new Fixture(h,31300);var f=another0852;ServerPlayer[] a={f.nativePlayer("goat_had_theirs")};var friend=f.nativePlayer("goat_has_theirs");f.chunks.hold(f.l,IndianLakeRooms.bounds(f.b,LabyrinthPlace.GOATMAN));
        WitnessAccount.resolve(LabyrinthData.get(f.server),a[0].getUUID(),WitnessAccount.Story.GOATMAN,"counted_right");
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the scene's native entity sections are ready")).thenExecute(()->{f.indoors(a[0]);var at=a[0].position();var id=a[0].getUUID();f.players.remove(a[0]);f.nativePlayers.remove(a[0]);NativeTestPlayers.remove(a[0]);
            h.assertTrue(GoatmanVignette.enter(friend),"another's evening begins");f.night(List.of(friend),200,true);
            a[0]=NativeTestPlayers.survival(h,"goat_had_theirs",id);f.players.add(a[0]);f.nativePlayers.add(a[0]);a[0].teleportTo(f.l,at.x,at.y,at.z,180,0);a[0].hasChangedDimension();})
        .thenIdle(20).thenExecute(()->{var r=f.rel(a[0]);h.assertTrue(f.run().getInt("Phase")==GoatmanVignette.VIGIL&&!f.run().getCompound("Cohort").contains(a[0].getUUID().toString()),"it is that evening's night, and not theirs");
            h.assertTrue(r.z>-3&&Math.abs(r.x-.5)<1&&!a[0].isInWall(),"they are at the head of the trail: "+r);h.assertTrue(f.rel(friend).z<-50,"and the one whose night it is is not");}).thenSucceed();
    }
    @AfterBatch(batch="goat_anothers_night") public static void cleanAnothersNight(ServerLevel l){if(another0852!=null){another0852.close();another0852=null;}}
}
