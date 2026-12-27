package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.TractHouseBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.labyrinth.KitchenCooking.Cook;
import io.github.knaitoe.theoldesthouse.labyrinth.KitchenCooking.Dish;
import io.github.knaitoe.theoldesthouse.labyrinth.KitchenCooking.Seasoning;
import io.github.knaitoe.theoldesthouse.labyrinth.KitchenCooking.Texture;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 0.4.331: the familiar kitchen's cooking and its visitors (docs/KITCHEN_0_4_331.md). */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class KitchenTests {
    private KitchenTests(){}
    private static LiteraryTests.Fixture active;
    private static void close(){if(active!=null){active.close();active=null;}KitchenFittings.clearAll();}
    @AfterBatch(batch="kitchen_cook") public static void doneCook(ServerLevel l){close();}
    @AfterBatch(batch="kitchen_older") public static void doneOlder(ServerLevel l){close();}
    @AfterBatch(batch="kitchen_visitors") public static void doneVisitors(ServerLevel l){close();}
    @AfterBatch(batch="kitchen_weight") public static void doneWeight(ServerLevel l){close();}
    @AfterBatch(batch="kitchen_unseen") public static void doneUnseen(ServerLevel l){close();}
    @AfterBatch(batch="kitchen_johnny_two") public static void doneJohnnyTwo(ServerLevel l){close();Truant.fresh();Truant.apart();}
    private static void hold(LiteraryTests.Fixture f,LabyrinthPlace place){var slot=LabyrinthPlaces.slotBounds(f.origin,place);f.chunks.hold(f.in,new AABB(slot.minX(),slot.minY(),slot.minZ(),slot.maxX()+1,slot.maxY()+1,slot.maxZ()+1));}
    private static ItemStack water(){return PotionContents.createItemStack(Items.POTION,Potions.WATER);}

    @GameTest(template="empty",batch="kitchen_cook",timeoutTicks=2400)
    public static void aPanOfMoreThanOneThingIsADishByItsStrokes(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=LabyrinthPlace.FAMILIAR_KITCHEN;var b=f.base(place);var l=f.in;hold(f,place);KitchenFittings.clearAll();
        var p=NativeTestPlayers.survival(h,"kitchen_chef");f.players.add(p);var hand=InteractionHand.MAIN_HAND;
        var stove=b.offset(KitchenFittings.STOVE);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the kitchen is resident"))
            .thenExecute(()->{
                FamiliarRoom.build(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);
                p.teleportTo(l,b.getX()-3.5,b.getY(),b.getZ()-10.5,-90,0);
                // The strokes alone, from what went in and how long it was on.
                var fried=KitchenCooking.dish(List.of(new ItemStack(Items.CHICKEN),new ItemStack(Items.SUGAR)),50,"x");
                h.assertTrue(fried.texture()==Texture.CRISP&&fried.seasoning()==Seasoning.SWEET&&fried.cook()==Cook.UNDERDONE&&fried.rawFlesh(),"chicken and sugar, barely on: crisp, sweet, underdone, raw in the middle: "+fried);
                var muddle=KitchenCooking.dish(List.of(new ItemStack(Items.BREAD),new ItemStack(Items.SWEET_BERRIES),new ItemStack(Items.BLAZE_POWDER),new ItemStack(Items.COCOA_BEANS)),200,"x");
                h.assertTrue(muddle.seasoning()==Seasoning.MUDDLED&&muddle.cook()==Cook.THROUGH,"three kinds of taste is muddled: "+muddle);
                var creamy=KitchenCooking.dish(List.of(new ItemStack(Items.MILK_BUCKET),new ItemStack(Items.POTATO)),KitchenCooking.burnsAt(Texture.CREAMY),"x");
                h.assertTrue(creamy.texture()==Texture.CREAMY&&creamy.cook()==Cook.BURNT&&creamy.nutrition()<5,"milk makes it creamy; left long enough it burns and fills less: "+creamy);
                var tie=KitchenCooking.dish(List.of(new ItemStack(Items.BEEF),new ItemStack(Items.DRIED_KELP),new ItemStack(Items.SUGAR)),200,"x");
                h.assertTrue(tie.seasoning()==Seasoning.SALTY&&tie.second()==Seasoning.SWEET,"a tie goes to the stronger taste, the other kept: "+tie);
                // A real pan: beef on the ring alone, then salt and water in with it.
                p.setItemInHand(hand,new ItemStack(Items.BEEF));
                KitchenFittings.use(p,l,b,KitchenFittings.Fitting.STOVE,stove,Vec3.ZERO);
                h.assertTrue(KitchenFittings.cooking(l.getServer())&&KitchenFittings.pan(l).isEmpty(),"one kind of thing alone cooks the plain way");
                p.setItemInHand(hand,new ItemStack(Items.DRIED_KELP));KitchenFittings.use(p,l,b,KitchenFittings.Fitting.STOVE,stove,Vec3.ZERO);
                p.setItemInHand(hand,water());KitchenFittings.use(p,l,b,KitchenFittings.Fitting.STOVE,stove,Vec3.ZERO);
                var pan=KitchenFittings.pan(l);
                h.assertTrue(pan.size()==3&&KitchenCooking.texture(pan)==Texture.SOFT,"something else in with it makes a pan, and water makes it soft: "+pan);
                h.assertTrue(p.getInventory().countItem(Items.GLASS_BOTTLE)==1,"the bottle comes back");
                p.setItemInHand(hand,new ItemStack(Items.STICK));KitchenFittings.use(p,l,b,KitchenFittings.Fitting.STOVE,stove,Vec3.ZERO);
                h.assertTrue(KitchenFittings.pan(l).size()==3&&p.getMainHandItem().is(Items.STICK),"a stick does not go in the pan");
                p.setItemInHand(hand,ItemStack.EMPTY);
            })
            .thenIdle(KitchenCooking.ready(Texture.SOFT)+20)
            .thenExecute(()->{
                KitchenFittings.use(p,l,b,KitchenFittings.Fitting.STOVE,stove,Vec3.ZERO);
                var stack=p.getInventory().items.stream().filter(s->s.is(KitchenRegistry.DISH.get())).findFirst().orElse(ItemStack.EMPTY);
                var dish=KitchenCooking.read(stack);
                h.assertTrue(dish!=null&&dish.texture()==Texture.SOFT&&dish.seasoning()==Seasoning.SALTY&&dish.cook()==Cook.THROUGH&&"kitchen_chef".equals(dish.by()),"taken off when it smelled done: a soft, salty stew, cooked through, made by the cook: "+dish);
                h.assertTrue(stack.getHoverName().getString().equals("Salty stew")&&stack.get(DataComponents.FOOD).nutrition()==dish.nutrition()&&dish.nutrition()>=9,"named and filling by what went in: "+stack.getHoverName().getString()+" "+dish.nutrition());
                h.assertTrue(stack.get(DataComponents.CUSTOM_MODEL_DATA).value()==1,"in a bowl");
                h.assertTrue(!KitchenFittings.cooking(l.getServer())&&KitchenFittings.pan(l).isEmpty(),"the stove is clear");
                // Eaten inside the House: the slight lift of a soft, salty dish.
                var line=KitchenCooking.lift(p,dish,true);
                h.assertTrue(p.hasEffect(MobEffects.REGENERATION)&&line.contains("Warm")&&line.contains("stays with you"),"soft warms, salt stays: "+line);
                var raw=KitchenCooking.dish(List.of(new ItemStack(Items.CHICKEN),new ItemStack(Items.SUGAR)),50,"x");KitchenCooking.lift(p,raw,true);
                h.assertTrue(p.hasEffect(MobEffects.HUNGER)&&!p.hasEffect(MobEffects.DIG_SPEED),"underdone chicken gives no lift, only what raw chicken gives");
                // Left on the ring, a pan burns and the ring clicks off.
                p.setItemInHand(hand,new ItemStack(Items.POTATO));KitchenFittings.use(p,l,b,KitchenFittings.Fitting.STOVE,stove,Vec3.ZERO);
                p.setItemInHand(hand,new ItemStack(Items.DRIED_KELP));KitchenFittings.use(p,l,b,KitchenFittings.Fitting.STOVE,stove,Vec3.ZERO);
                var hob=f.data().stateEntry("kitchen_0239","stove");hob.putLong("Lit",l.getGameTime()-KitchenCooking.burnsAt(Texture.CRISP)-5);f.data().setStateEntry("kitchen_0239","stove",hob);
                p.setItemInHand(hand,ItemStack.EMPTY);
            })
            .thenIdle(30)
            .thenExecute(()->{
                h.assertTrue(f.data().stateEntry("kitchen_0239","stove").getBoolean("Off"),"burnt, and the ring has clicked off by itself");
                p.setItemInHand(hand,new ItemStack(Items.SUGAR));KitchenFittings.use(p,l,b,KitchenFittings.Fitting.STOVE,stove,Vec3.ZERO);
                h.assertTrue(KitchenFittings.pan(l).size()==2&&p.getMainHandItem().is(Items.SUGAR),"nothing more goes in a burnt pan");
                p.setItemInHand(hand,ItemStack.EMPTY);KitchenFittings.use(p,l,b,KitchenFittings.Fitting.STOVE,stove,Vec3.ZERO);
                var burnt=p.getInventory().items.stream().map(KitchenCooking::read).filter(d->d!=null&&d.cook()==Cook.BURNT).findFirst().orElse(null);
                h.assertTrue(burnt!=null&&burnt.texture()==Texture.CRISP,"it comes off burnt: "+burnt);
                h.assertTrue(KitchenCooking.lift(p,burnt,true).contains("pan"),"and tastes of the pan");
            })
            .thenSucceed();
    }

    /** A bare hand on a cupboard, and whether it opens. */
    private static boolean opens(ServerPlayer p,ServerLevel l,BlockPos at){
        p.closeContainer();p.gameMode.useItemOn(p,l,ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),Direction.EAST,at,false));
        return p.containerMenu instanceof ChestMenu;
    }
    /**
     * 0.4.841: the cupboards hang over the counters, where a hand reaches them. In a kitchen that stood before they hang a block higher. Those
     * come down by themselves, with what was put away in them, and the kitchen gets its lights and the night over its yard. A cupboard with
     * something stood in its new place stays where it is, and opens all the same.
     */
    @GameTest(template="empty",batch="kitchen_older",timeoutTicks=2400)
    public static void anOlderKitchensCupboardsComeDownWithWhatIsInThem(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=LabyrinthPlace.FAMILIAR_KITCHEN;var b=f.base(place);var l=f.in;hold(f,place);KitchenFittings.clearAll();
        var p=NativeTestPlayers.survival(h,"kitchen_older");f.players.add(p);
        var first=b.offset(KitchenFittings.CUPBOARDS.getFirst());var last=b.offset(KitchenFittings.CUPBOARDS.getLast());var lamp=b.offset(3,5,-12);var over=b.offset(-20,place.room().maxY(),-7);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the kitchen is resident"))
            .thenExecute(()->{
                FamiliarRoom.build(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);p.teleportTo(l,b.getX()-3.5,b.getY(),b.getZ()-3.5,90,0);
                h.assertTrue(opens(p,l,first),"a cupboard over the counter opens");
                p.containerMenu.getSlot(0).set(new ItemStack(Items.HONEY_BOTTLE));p.closeContainer();
                // As it stood before: the cupboards a block up, no light at the far end, the kitchen's own ceiling over the yard.
                for(var at:KitchenFittings.CUPBOARDS){l.setBlock(b.offset(at).above(),l.getBlockState(b.offset(at)),2);l.setBlock(b.offset(at),Blocks.AIR.defaultBlockState(),2);}
                l.setBlock(last,Blocks.FLOWER_POT.defaultBlockState(),2);l.setBlock(lamp,Blocks.AIR.defaultBlockState(),2);l.setBlock(over,TraceRegistry.material("plaster").defaultBlockState(),2);
                h.assertTrue(opens(p,l,first.above())&&p.containerMenu.getSlot(0).getItem().is(Items.HONEY_BOTTLE),"until then it opens where it hangs, on what was put away in it");p.closeContainer();})
            .thenWaitUntil(()->h.assertTrue(TractHouseBlock.is(l.getBlockState(first),TractHouseBlock.Kind.WALL_CABINET)&&l.getBlockState(first.above()).isAir(),"the cupboard comes down over the counter"))
            .thenExecute(()->{
                h.assertTrue(opens(p,l,first)&&p.containerMenu.getSlot(0).getItem().is(Items.HONEY_BOTTLE),"what was put away is in it still");p.closeContainer();
                h.assertTrue(TractHouseBlock.is(l.getBlockState(last.above()),TractHouseBlock.Kind.WALL_CABINET)&&l.getBlockState(last).is(Blocks.FLOWER_POT),"a cupboard with something stood in its new place stays where it is");
                h.assertTrue(opens(p,l,last.above()),"and opens there");p.closeContainer();
                h.assertTrue(TractHouseBlock.is(l.getBlockState(lamp),TractHouseBlock.Kind.CEILING_LIGHT)&&l.getBlockState(over).is(Blocks.BLACK_CONCRETE),"a light at the far end, and night over the yard");})
            .thenSucceed();
    }

    @GameTest(template="empty",batch="kitchen_visitors",timeoutTicks=2400)
    public static void visitorsComeInSitDownAndAnswerWhatTheyAreGiven(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=LabyrinthPlace.FAMILIAR_KITCHEN;var b=f.base(place);var l=f.in;hold(f,place);KitchenFittings.clearAll();
        var p=NativeTestPlayers.survival(h,"kitchen_host");f.players.add(p);var q=NativeTestPlayers.survival(h,"kitchen_other");f.players.add(q);var hand=InteractionHand.MAIN_HAND;
        LiteraryActor[] seen={null};
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the kitchen is resident"))
            .thenExecute(()->{
                FamiliarRoom.build(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);
                p.teleportTo(l,b.getX()-3.5,b.getY(),b.getZ()-4.5,0,0);q.teleportTo(l,b.getX()-3.5,b.getY(),b.getZ()-9.5,0,0);
                var data=f.data();var hollo=data.state(HollowayVignette.ID);hollo.putBoolean("ActorDead",false);data.setState(HollowayVignette.ID,hollo);
                var phases=KitchenVisitors.availablePhases(l.getServer());
                h.assertTrue(phases.contains(KitchenVisitors.JOHNNY)&&phases.contains(KitchenVisitors.HOLLOWAY)&&phases.contains(KitchenVisitors.TRAVELLER)&&!phases.contains(KitchenVisitors.TENANT),"Johnny, Holloway and a traveller can come; the tenant has not moved out for anyone here: "+phases);
                var own=LiteraryVignettes.personal(data,p.getUUID(),VacantPossession.PLACE);own.putString("Outcome","carried_the_last_chair_down");LiteraryVignettes.save(data,p.getUUID(),VacantPossession.PLACE,own);
                h.assertTrue(KitchenVisitors.availablePhases(l.getServer()).contains(KitchenVisitors.TENANT),"once a reader here has emptied the flat, the tenant can come");
                seen[0]=KitchenVisitors.arrive(l,b,KitchenVisitors.HOLLOWAY);
                h.assertTrue(seen[0]!=null&&KitchenVisitors.current(l)==seen[0],"Holloway comes to the kitchen");
                h.assertTrue(seen[0].getZ()>b.getZ()+2,"made in the passage behind the kitchen's door (0.4.600), not in the room: "+seen[0].position());
            })
            .thenWaitUntil(()->{var a=KitchenVisitors.current(l);h.assertTrue(a!=null&&TraceBlock.is(l.getBlockState(a.blockPosition()),TraceBlock.Kind.CHAIR),"he sits at the table");})
            .thenExecute(()->{
                var a=seen[0];
                var dish=KitchenCooking.stack(new Dish(Texture.CRISP,Seasoning.SALTY,null,Cook.WELL_DONE,10,false,"kitchen_host"));
                p.setItemInHand(hand,dish);var said=KitchenVisitors.offer(p,a,p.getMainHandItem());
                h.assertTrue(said!=null&&said.contains("proper camp meal")&&said.contains("brother"),"something crisp, salty and well done is what he loves, and the first time he says something of himself: "+said);
                h.assertTrue(p.getMainHandItem().isEmpty()&&a.getMainHandItem().is(KitchenRegistry.DISH.get()),"he takes it and eats it");
                q.setItemInHand(hand,new ItemStack(Items.MUSHROOM_STEW));var slop=KitchenVisitors.offer(q,a,q.getMainHandItem());
                h.assertTrue(slop!=null&&slop.startsWith("Slop"),"a stew is soft, and he cannot stand soft: "+slop);
                h.assertTrue(q.getInventory().countItem(Items.BOWL)==1,"the bowl comes back to the hand that held it out");
                q.setItemInHand(hand,new ItemStack(Items.BREAD));
                h.assertTrue(KitchenVisitors.offer(q,a,q.getMainHandItem())==null&&q.getMainHandItem().is(Items.BREAD),"two is all he will eat on one visit");
                var book=KitchenVisitors.book(l.getServer());
                h.assertTrue(book.size()==2&&book.get(0).startsWith("Holloway ate something crisp and salty, well done, made by kitchen_host"),"the kitchen's book keeps who ate what, who made it and what they said: "+book);
                KitchenVisitors.read(q);
                h.assertTrue(q.containerMenu instanceof net.minecraft.world.inventory.LecternMenu,"anyone can read the book on the counter");q.closeContainer();
                // He remembers the reader who fed him, and not the other way round.
                var host=f.data().stateEntry(KitchenVisitors.STATE,p.getUUID().toString()).getCompound("V"+KitchenVisitors.HOLLOWAY);
                h.assertTrue(host.getInt("Fed")==1&&host.getBoolean("Loved"),"remembered: fed once, and loved it");
                // Fed and done, he goes: up, out by the door he came in by, gone.
                var t=f.data().stateEntry(KitchenVisitors.STATE,KitchenVisitors.SHARED);t.putInt("FedAt",t.getInt("Occ")-KitchenVisitors.AFTER_MEAL-1);f.data().setStateEntry(KitchenVisitors.STATE,KitchenVisitors.SHARED,t);
            })
            .thenWaitUntil(()->h.assertTrue(KitchenVisitors.current(l)==null,"he has gone"))
            .thenExecute(()->{
                var t=f.data().stateEntry(KitchenVisitors.STATE,KitchenVisitors.SHARED);
                h.assertTrue(!t.contains("Who")&&t.getInt("Next")>t.getInt("Occ")&&t.getInt("LastWho")==KitchenVisitors.HOLLOWAY,"the next visit is some time off, and will not be him again straight away");
                // Dead, Holloway does not come.
                var hollo=f.data().state(HollowayVignette.ID);hollo.putBoolean("ActorDead",true);f.data().setState(HollowayVignette.ID,hollo);
                h.assertTrue(!KitchenVisitors.availablePhases(l.getServer()).contains(KitchenVisitors.HOLLOWAY),"while he lives only");
                // Struck, a visitor gets up and goes.
                var j=KitchenVisitors.arrive(l,b,KitchenVisitors.JOHNNY);seen[0]=j;
                KitchenVisitors.struck(q,j);
                h.assertTrue(f.data().stateEntry(KitchenVisitors.STATE,KitchenVisitors.SHARED).getInt("Stage")==3,"struck, Johnny leaves");
                hollo.putBoolean("ActorDead",false);f.data().setState(HollowayVignette.ID,hollo);
            })
            .thenWaitUntil(()->h.assertTrue(KitchenVisitors.current(l)==null,"and is gone"))
            .thenSucceed();
    }
    /**
     * 0.4.741, Johnny in two places (docs/MULTIPLAYER_AUDIT.md, the 0.4.600 entry: "No case has one reader in each place"). One reader
     * sits with him at the kitchen table; a second walks into his lamp's hall. He is one man: he gets up from the table and goes out by
     * the kitchen's door, and he cannot be dealt to the kitchen while the second reader is with him at home. When they have left his
     * hall, he can come to the kitchen again.
     */
    @GameTest(template="empty",batch="kitchen_johnny_two",timeoutTicks=2400)
    public static void johnnyAtHomeWithOneReaderGetsUpFromTheKitchenTableOfAnother(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=LabyrinthPlace.FAMILIAR_KITCHEN;var b=f.base(place);var l=f.in;hold(f,place);KitchenFittings.clearAll();
        var home=TruantPlaces.LAMP;var hb=f.base(home);hold(f,home);Truant.fresh();Truant.apart();
        var p=NativeTestPlayers.survival(h,"kitchen_johnny_host");f.players.add(p);var q=NativeTestPlayers.survival(h,"kitchen_johnny_visitor");f.players.add(q);
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the kitchen and his hall are resident"))
            .thenExecute(()->{
                FamiliarRoom.build(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);
                TruantPlaces.build(l,hb,home);LabyrinthBuilder.registerDoors(f.data(),home,hb);
                p.teleportTo(l,b.getX()-3.5,b.getY(),b.getZ()-4.5,0,0);
                q.teleportTo(l,f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5,0,0);q.setNoGravity(true);
                h.assertTrue(!Truant.withSomeone()&&KitchenVisitors.availablePhases(l.getServer()).contains(KitchenVisitors.JOHNNY),"with nobody in his hall, Johnny can come to the kitchen");
                h.assertTrue(KitchenVisitors.arrive(l,b,KitchenVisitors.JOHNNY)!=null,"he comes");
            })
            .thenWaitUntil(()->{var a=KitchenVisitors.current(l);h.assertTrue(a!=null&&TraceBlock.is(l.getBlockState(a.blockPosition()),TraceBlock.Kind.CHAIR),"he sits at the table");})
            .thenExecute(()->{q.teleportTo(l,hb.getX()+.5,hb.getY(),hb.getZ()-3,180,0);q.setNoGravity(true);})
            .thenWaitUntil(()->h.assertTrue(Truant.withSomeone(),"the second reader is in his hall: "+Truant.debug(l.getServer())))
            .thenExecute(()->h.assertTrue(!KitchenVisitors.availablePhases(l.getServer()).contains(KitchenVisitors.JOHNNY),"while they are, he cannot be dealt to the kitchen"))
            .thenWaitUntil(()->h.assertTrue(KitchenVisitors.current(l)==null,"he gets up from the kitchen table and goes: "+f.data().stateEntry(KitchenVisitors.STATE,KitchenVisitors.SHARED)))
            .thenExecute(()->{
                h.assertTrue(f.data().stateEntry(KitchenVisitors.STATE,KitchenVisitors.SHARED).getInt("LastWho")==KitchenVisitors.JOHNNY,"it was him who left");
                q.teleportTo(l,f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5,0,0);
            })
            .thenWaitUntil(()->h.assertTrue(!Truant.withSomeone(),"the second reader has left his hall"))
            .thenExecute(()->h.assertTrue(KitchenVisitors.availablePhases(l.getServer()).contains(KitchenVisitors.JOHNNY),"and he can come to the kitchen again"))
            .thenSucceed();
    }
    /**
     * 0.4.663 (run 1695): nobody comes to the kitchen before it and the passage behind its door have come in. The kitchen's first
     * case on a loaded server made a traveller into a chunk whose people were not in yet, found nobody there the next second and
     * sent another: two travellers, once the chunk came in. Here only the kitchen's own corner is held when a reader walks in.
     */
    @GameTest(template="empty",batch="kitchen_unseen",timeoutTicks=2400)
    public static void nobodyComesBeforeTheKitchenHasComeIn(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var place=LabyrinthPlace.FAMILIAR_KITCHEN;var b=f.base(place);var l=f.in;KitchenFittings.clearAll();
        var box=IndianLakeRooms.bounds(b,place);
        var corners=new net.minecraft.core.BlockPos[]{net.minecraft.core.BlockPos.containing(box.minX,b.getY(),box.minZ),net.minecraft.core.BlockPos.containing(box.maxX-1,b.getY(),box.minZ),
            net.minecraft.core.BlockPos.containing(box.minX,b.getY(),box.maxZ-1),net.minecraft.core.BlockPos.containing(box.maxX-1,b.getY(),box.maxZ-1)};
        f.chunks.hold(l,new AABB(b));
        var p=NativeTestPlayers.survival(h,"kitchen_early");f.players.add(p);
        LiteraryActor[] made={null};
        java.util.function.Supplier<List<LiteraryActor>> visitors=()->l.getEntitiesOfClass(LiteraryActor.class,box.inflate(16),a->a.role()==LiteraryActor.STRANGER&&KitchenVisitors.visitor(a.phase()));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the kitchen's own corner is resident"))
            .thenExecute(()->{
                FamiliarRoom.build(l,b);LabyrinthBuilder.registerDoors(f.data(),place,b);
                p.teleportTo(l,b.getX()-3.5,b.getY(),b.getZ()-4.5,0,0);
                boolean partly=false;for(var c:corners)if(!l.isPositionEntityTicking(c))partly=true;
                h.assertTrue(partly,"part of the kitchen and its passage has not come in yet");
                h.assertTrue(KitchenVisitors.arrive(l,b,KitchenVisitors.TRAVELLER)==null,"so nobody is sent yet");
                h.assertTrue(visitors.get().isEmpty(),"and nobody is made: "+visitors.get().size());
                f.chunks.hold(l,box);
            })
            .thenWaitUntil(()->h.assertTrue(f.chunks.entityTicking(l,corners),"the whole kitchen comes in"))
            .thenExecute(()->{
                made[0]=KitchenVisitors.arrive(l,b,KitchenVisitors.TRAVELLER);
                h.assertTrue(made[0]!=null&&KitchenVisitors.current(l)==made[0],"then the traveller comes, and the kitchen knows where he is");
            })
            .thenIdle(60)
            .thenExecute(()->{
                var all=visitors.get();
                h.assertTrue(all.size()==1&&all.get(0)==made[0]&&KitchenVisitors.current(l)==made[0],"one of him, still the one it sent: "+all.size());
                made[0].discard();
            })
            .thenSucceed();
    }
    /** 0.4.332: the kitchen comes when it is wanted, and who comes in is weighted. */
    @GameTest(template="empty",batch="kitchen_weight",timeoutTicks=200)
    public static void theKitchenAndItsVisitorsComeByWeight(GameTestHelper h){
        var f=new LiteraryTests.Fixture(h);active=f;var p=NativeTestPlayers.survival(h,"kitchen_weigher");f.players.add(p);var data=f.data();var id=p.getUUID();
        java.util.function.BiConsumer<Integer,Integer> set=(visits,since)->{var own=data.stateEntry(FamiliarRoom.STATE,id.toString());own.putInt("Visits",visits);own.putInt("Since",since);data.setStateEntry(FamiliarRoom.STATE,id.toString(),own);};
        FamiliarRoom.need(id,false);
        set.accept(0,0);
        h.assertTrue(FamiliarRoom.weight(data,id,2)==0&&FamiliarRoom.weight(data,id,5)==FamiliarRoom.WEIGHT,"never found: from the third crossing, at its ordinary weight");
        set.accept(1,0);h.assertTrue(FamiliarRoom.weight(data,id,5)==0,"not again straight after a visit");
        set.accept(1,FamiliarRoom.SOON);h.assertTrue(FamiliarRoom.weight(data,id,5)==Math.max(1,FamiliarRoom.WEIGHT/(FamiliarRoom.BACK-FamiliarRoom.SOON+1))&&FamiliarRoom.weight(data,id,5)<FamiliarRoom.WEIGHT,"back by degrees");
        set.accept(1,FamiliarRoom.BACK);h.assertTrue(FamiliarRoom.weight(data,id,5)==FamiliarRoom.WEIGHT,"then at its ordinary weight");
        set.accept(1,FamiliarRoom.LONG);h.assertTrue(FamiliarRoom.weight(data,id,5)==FamiliarRoom.WEIGHT*2,"twice as likely a long while after");
        FamiliarRoom.need(id,true);h.assertTrue(FamiliarRoom.weight(data,id,5)==FamiliarRoom.WEIGHT*6,"three times again for a reader hungry or hurt");
        h.assertTrue(FamiliarRoom.weight(data,id,LabyrinthPacing.DEEP_DEPTH)==FamiliarRoom.WEIGHT*3,"half as likely in the deep halls");
        FamiliarRoom.need(id,false);
        var s=f.in.getServer();var here=List.of(p);
        h.assertTrue(KitchenVisitors.weight(s,KitchenVisitors.TRAVELLER,here,-1,4)==8&&KitchenVisitors.weight(s,KitchenVisitors.JOHNNY,here,-1,4)==6&&KitchenVisitors.weight(s,KitchenVisitors.HOLLOWAY,here,-1,4)==4,"each visitor their own weight, doubled while nobody here has fed them");
        var mem=data.stateEntry(KitchenVisitors.STATE,id.toString());var v=new CompoundTag();v.putInt("Fed",1);mem.put("V"+KitchenVisitors.JOHNNY,v);data.setStateEntry(KitchenVisitors.STATE,id.toString(),mem);
        h.assertTrue(KitchenVisitors.weight(s,KitchenVisitors.JOHNNY,here,-1,4)==3,"met, Johnny is back to his own weight");
        h.assertTrue(KitchenVisitors.weight(s,KitchenVisitors.JOHNNY,here,KitchenVisitors.JOHNNY,4)==0&&KitchenVisitors.weight(s,KitchenVisitors.JOHNNY,here,KitchenVisitors.JOHNNY,1)==3,"not straight back after leaving, unless nobody else could come");
        h.succeed();
    }

}
