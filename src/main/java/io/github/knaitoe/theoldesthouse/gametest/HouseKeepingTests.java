package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.house.HouseKeeping;
import io.github.knaitoe.theoldesthouse.house.HouseKeeping.Where;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.255, the hall drawers (docs/HALL_DRAWERS_0_4_255.md), with a real reader's inventory: what a reader carries in from outside is
 * put away unless the House made it, it is eaten or drunk, or it is a light; their own things can be taken out of the drawers in the
 * manor and go back to them past the hall; what the House gave them comes back in with them from outside; the lists survive a save.
 * 0.4.704 (docs/FAVORITE_ITEM_0_4_704.md): nothing is taken at the front door, only past the end of the hall; the hall stand keeps one
 * thing for each reader and hands it over at the cell door.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class HouseKeepingTests {
    private HouseKeepingTests(){}
    private static int count(net.minecraft.server.level.ServerPlayer p,Item item){int n=0;for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(item))n+=p.getInventory().getItem(i).getCount();return n;}
    private static int count(List<ItemStack> list,Item item){int n=0;for(var s:list)if(s.is(item))n+=s.getCount();return n;}

    @GameTest(template="empty",batch="hall_drawers",timeoutTicks=200)
    public static void theHouseKeepsWhatAReaderCarriesInFromOutsideInTheHallDrawers(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"drawers_reader");var server=h.getLevel().getServer();var data=HouseKeeping.get(server);data.forget(p.getUUID());
        h.startSequence().thenExecute(()->{
            var inv=p.getInventory();inv.clearContent();
            HouseKeeping.update(p,Where.MANOR);
            h.assertTrue(HouseKeeping.of(p).where==Where.MANOR,"a reader the House has not seen before is taken to be where they stand");
            HouseKeeping.update(p,Where.OUTSIDE);
            var stick=new ItemStack(Items.STICK);var mark=new CompoundTag();mark.putBoolean("HouseMade",true);stick.set(DataComponents.CUSTOM_DATA,CustomData.of(mark));
            inv.setItem(0,new ItemStack(Items.COBBLESTONE,32));inv.setItem(1,new ItemStack(Items.IRON_SWORD));inv.setItem(2,new ItemStack(Items.BREAD,4));
            inv.setItem(3,new ItemStack(Items.TORCH,8));inv.setItem(4,new ItemStack(Items.WATER_BUCKET));inv.setItem(5,new ItemStack(Items.ENDER_PEARL,2));
            inv.setItem(6,new ItemStack(Items.CHORUS_FRUIT));inv.setItem(7,new ItemStack(HouseBlocks.FURNITURE_ITEM.get()));inv.setItem(8,stick);
            inv.setItem(9,new ItemStack(Items.CANDLE,3));inv.setItem(10,new ItemStack(Items.LANTERN));inv.setItem(11,new ItemStack(Items.POTION));
            inv.armor.set(2,new ItemStack(Items.IRON_CHESTPLATE));inv.offhand.set(0,new ItemStack(Items.SHIELD));
            p.inventoryMenu.getCraftSlots().setItem(0,new ItemStack(Items.OAK_PLANKS,4));
            // In through the front door (0.4.704): nothing is taken; the reader's own things are loose in the manor.
            HouseKeeping.update(p,Where.MANOR);
            var keep=HouseKeeping.of(p);
            for(var held:List.of(Items.COBBLESTONE,Items.IRON_SWORD,Items.WATER_BUCKET,Items.ENDER_PEARL,Items.CHORUS_FRUIT,Items.IRON_CHESTPLATE,Items.SHIELD))
                h.assertTrue(count(p,held)>0&&count(keep.loose,held)>0&&count(keep.drawer,held)==0,"kept in hand in the manor, the reader's own: "+held);
            h.assertTrue(keep.drawer.isEmpty()&&count(keep.loose,Items.BREAD)==0&&count(keep.loose,Items.TORCH)==0,"nothing in the drawer at the front door, and what the House allows is nobody's to take");
            // Past the end of the hall, the House takes what it did not provide.
            HouseKeeping.update(p,Where.BEYOND);
            for(var kept:List.of(Items.BREAD,Items.TORCH,HouseBlocks.FURNITURE_ITEM.get(),Items.STICK,Items.CANDLE,Items.LANTERN,Items.POTION))
                h.assertTrue(count(p,kept)>0,"allowed in: "+kept);
            for(var taken:List.of(Items.COBBLESTONE,Items.IRON_SWORD,Items.WATER_BUCKET,Items.ENDER_PEARL,Items.CHORUS_FRUIT,Items.IRON_CHESTPLATE,Items.SHIELD))
                h.assertTrue(count(p,taken)==0&&count(keep.drawer,taken)>0,"put away in the drawers past the hall: "+taken);
            h.assertTrue(p.inventoryMenu.getCraftSlots().getItem(0).isEmpty()&&count(keep.drawer,Items.OAK_PLANKS)==4,"nothing slips in through the crafting grid");
            h.assertTrue(count(keep.drawer,Items.COBBLESTONE)==32&&keep.loose.isEmpty(),"exactly what was taken, all of it: "+keep.drawer);
            HouseKeeping.update(p,Where.MANOR);
            // The drawers in the hall: the sword taken out, the stone taken out and put back.
            HouseKeeping.open(p,p.blockPosition());
            h.assertTrue(p.containerMenu instanceof ChestMenu,"the drawers open as six rows");var menu=(ChestMenu)p.containerMenu;
            int sword=-1,stone=-1;for(int i=0;i<HouseKeeping.SHOWN;i++){var s=menu.getSlot(i).getItem();if(s.is(Items.IRON_SWORD))sword=i;if(s.is(Items.COBBLESTONE))stone=i;}
            h.assertTrue(sword>=0&&stone>=0,"the reader's own things are in their drawer");
            menu.quickMoveStack(p,sword);
            h.assertTrue(count(p,Items.IRON_SWORD)==1&&count(keep.loose,Items.IRON_SWORD)==1&&count(keep.drawer,Items.IRON_SWORD)==0,"taken out of the drawer, the sword is the reader's to hold in the manor");
            menu.quickMoveStack(p,stone);
            h.assertTrue(count(p,Items.COBBLESTONE)==32&&count(keep.loose,Items.COBBLESTONE)==32,"and the stone");
            int back=-1;for(int i=HouseKeeping.SHOWN;i<menu.slots.size();i++)if(menu.getSlot(i).getItem().is(Items.COBBLESTONE))back=i;
            menu.quickMoveStack(p,back);
            h.assertTrue(count(p,Items.COBBLESTONE)==0&&count(keep.loose,Items.COBBLESTONE)==0&&count(keep.drawer,Items.COBBLESTONE)==32,"put back, it is struck off the loose list");
            p.closeContainer();
            // Past the hall, the sword goes back.
            HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(count(p,Items.IRON_SWORD)==0&&count(keep.drawer,Items.IRON_SWORD)==1&&keep.loose.isEmpty(),"past the hall the reader's own sword goes back to the drawer");
            // Something the House gives past the hall, a plain iron pickaxe, goes out into the world and comes back in.
            inv.setItem(12,new ItemStack(Items.IRON_PICKAXE));
            HouseKeeping.update(p,Where.MANOR);HouseKeeping.update(p,Where.OUTSIDE);
            h.assertTrue(count(keep.carried,Items.IRON_PICKAXE)==1,"the House notes its own pickaxe going out");
            inv.setItem(13,new ItemStack(Items.DIRT,5));
            HouseKeeping.update(p,Where.MANOR);
            h.assertTrue(count(p,Items.IRON_PICKAXE)==1&&count(keep.carried,Items.IRON_PICKAXE)==0,"its own pickaxe comes back in with the reader");
            h.assertTrue(count(p,Items.DIRT)==5&&count(keep.loose,Items.DIRT)==5,"dirt dug outside is the reader's to hold in the manor");
            HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(count(p,Items.IRON_PICKAXE)==1&&count(p,Items.DIRT)==0&&count(keep.drawer,Items.DIRT)==5,"past the hall the dirt is put away and the House's own pickaxe is not");
            HouseKeeping.update(p,Where.MANOR);
            // The lists survive a save.
            var tag=data.save(new CompoundTag(),h.getLevel().registryAccess());var loaded=HouseKeeping.load(tag,h.getLevel().registryAccess()).keep(p.getUUID());
            h.assertTrue(loaded.drawer.size()==keep.drawer.size()&&count(loaded.drawer,Items.COBBLESTONE)==32&&loaded.where==Where.MANOR,"saved and loaded, the drawer is as it was");
            data.forget(p.getUUID());
        }).thenSucceed();
    }

    private static ItemStack box(ItemStack... in){var s=new ItemStack(Items.SHULKER_BOX);s.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(List.of(in)));return s;}
    private static ItemStack bundle(ItemStack... in){var s=new ItemStack(Items.BUNDLE);s.set(DataComponents.BUNDLE_CONTENTS,new BundleContents(List.of(in)));return s;}
    private static ItemStack named(Item item,String name){var s=new ItemStack(item);s.set(DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal(name));return s;}
    /** Readers the House has not seen before, outside it and with nothing on them; when the case is over it has not seen them. */
    private static void readers(GameTestHelper h,java.util.function.Consumer<List<net.minecraft.server.level.ServerPlayer>> then,String... names){
        var all=java.util.Arrays.stream(names).map(n->NativeTestPlayers.survival(h,n)).toList();var data=HouseKeeping.get(h.getLevel().getServer());
        h.startSequence().thenExecute(()->{
            for(var p:all){data.forget(p.getUUID());p.getInventory().clearContent();HouseKeeping.update(p,Where.OUTSIDE);}
            try{then.accept(all);}finally{for(var p:all){data.forget(p.getUUID());p.getInventory().clearContent();NativeTestPlayers.remove(p);}}
        }).thenSucceed();
    }
    /** What a reader has on them, by what it is, in the order it was put there. */
    private static String on(net.minecraft.server.level.ServerPlayer p){var out=new java.util.ArrayList<String>();for(int i=0;i<p.getInventory().getContainerSize();i++){var s=p.getInventory().getItem(i);if(!s.isEmpty())out.add(s.toString());}return out.toString();}

    /**
     * 0.4.834: what is packed in a reader's box or bundle is theirs as the box is. The hall knew a box only as it had been at the front
     * door: with a pickaxe taken out of it in the manor, the box and the pickaxe both went past.
     */
    @GameTest(template="empty",batch="hall_drawers_packed",timeoutTicks=200)
    public static void aBoxRepackedInTheManorAndWhatCameOutOfItAreStillTheReaders(GameTestHelper h){
        readers(h,all->{
            var p=all.getFirst();var inv=p.getInventory();var keep=HouseKeeping.of(p);
            inv.setItem(8,box(new ItemStack(Items.IRON_PICKAXE),new ItemStack(Items.ARROW,16),bundle(new ItemStack(Items.ENDER_PEARL,4)),new ItemStack(Items.BREAD,3)));inv.setItem(1,bundle(new ItemStack(Items.TNT,5)));
            HouseKeeping.update(p,Where.MANOR);
            // The pickaxe out, and the pearls out of the bundle that was in the box; some of the powder too. Some of the House's planks go in, and the House had arrows as well.
            inv.setItem(8,box(new ItemStack(Items.ARROW,16),bundle(),new ItemStack(Items.BREAD,3),new ItemStack(Items.OAK_PLANKS,9)));inv.setItem(1,bundle(new ItemStack(Items.TNT,2)));inv.setItem(0,new ItemStack(Items.ARROW,16));
            inv.setItem(2,new ItemStack(Items.IRON_PICKAXE));inv.setItem(3,new ItemStack(Items.ENDER_PEARL,4));inv.setItem(4,new ItemStack(Items.TNT,3));inv.setItem(5,new ItemStack(Items.OAK_PLANKS,7));
            HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(on(p).equals("[16 minecraft:arrow, 7 minecraft:oak_planks]"),"past the hall go only the boards and the arrows found in the manor: "+on(p));
            h.assertTrue(count(keep.drawer,Items.SHULKER_BOX)==1&&count(keep.drawer,Items.BUNDLE)==1&&count(keep.drawer,Items.IRON_PICKAXE)==1&&count(keep.drawer,Items.ENDER_PEARL)==4&&count(keep.drawer,Items.TNT)==3,"all of it is in the drawer: "+keep.drawer);
            h.assertTrue(keep.loose.isEmpty(),"and what lies packed in the drawer is not looked for any more: "+keep.loose);
            // Taken out of the drawer again, the box is the reader's as before, and so is what is in it: of the arrows in it and the House's half stay in the hall.
            HouseKeeping.update(p,Where.MANOR);h.assertTrue(HouseKeeping.retrieve(p,null),"everything out of the drawer");
            h.assertTrue(count(keep.loose,Items.ARROW)==16&&count(keep.loose,Items.SHULKER_BOX)==1,"the box and what is in it are loose again: "+keep.loose);
            HouseKeeping.open(p,p.blockPosition());var menu=(ChestMenu)p.containerMenu;int box=-1;for(int i=HouseKeeping.SHOWN;i<menu.slots.size();i++)if(menu.getSlot(i).getItem().is(Items.SHULKER_BOX))box=i;
            menu.quickMoveStack(p,box);h.assertTrue(count(keep.drawer,Items.SHULKER_BOX)==1&&count(keep.loose,Items.ARROW)==0&&count(keep.loose,Items.SHULKER_BOX)==0,"put back by hand, neither is: "+keep.loose);
            menu.quickMoveStack(p,0);h.assertTrue(keep.drawer.isEmpty()&&count(keep.loose,Items.ARROW)==16,"and taken out by hand both are: "+keep.loose);p.closeContainer();
            inv.clearContent();inv.setItem(0,new ItemStack(Items.ARROW,32));HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(on(p).equals("[16 minecraft:arrow]")&&count(keep.drawer,Items.ARROW)==16,"arrows out of the box that was out of the drawer: "+on(p)+", drawer "+keep.drawer);
        },"drawers_packer");
    }

    /**
     * 0.4.834: a thing that something has been done to in the manor is still its reader's: a crossbow loaded, a sword given a name, boots
     * dyed, a bucket filled, an axe enchanted. Each of them went past the hall.
     */
    @GameTest(template="empty",batch="hall_drawers_changed",timeoutTicks=200)
    public static void whateverIsDoneToAThingInTheManorItIsStillItsReaders(GameTestHelper h){
        readers(h,all->{
            var p=all.getFirst();var inv=p.getInventory();var keep=HouseKeeping.of(p);
            inv.setItem(0,new ItemStack(Items.CROSSBOW));inv.setItem(1,new ItemStack(Items.IRON_SWORD));inv.setItem(2,new ItemStack(Items.LEATHER_BOOTS));inv.setItem(3,new ItemStack(Items.BUCKET,2));inv.setItem(4,new ItemStack(Items.IRON_AXE));
            HouseKeeping.update(p,Where.MANOR);
            inv.getItem(0).set(DataComponents.CHARGED_PROJECTILES,net.minecraft.world.item.component.ChargedProjectiles.of(new ItemStack(Items.ARROW)));
            inv.setItem(1,named(Items.IRON_SWORD,"Splinter"));inv.getItem(2).set(DataComponents.DYED_COLOR,new net.minecraft.world.item.component.DyedItemColor(0x336699,true));
            inv.setItem(3,new ItemStack(Items.WATER_BUCKET));inv.setItem(5,new ItemStack(Items.LAVA_BUCKET));
            inv.getItem(4).enchant(h.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY),2);
            HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(on(p).equals("[]"),"none of it goes past the hall: "+on(p));
            h.assertTrue(keep.drawer.size()==6&&keep.drawer.stream().anyMatch(s->s.is(Items.IRON_SWORD)&&s.getHoverName().getString().equals("Splinter")),"it is all in the drawer, as it is now: "+keep.drawer);
            // Out through the front door with a thing changed: it is theirs outside too, and not one of the House's that goes past the hall ever after.
            HouseKeeping.update(p,Where.MANOR);HouseKeeping.retrieve(p,null);inv.clearContent();inv.setItem(0,named(Items.IRON_SWORD,"Splinter of old"));
            HouseKeeping.update(p,Where.OUTSIDE);h.assertTrue(keep.carried.isEmpty(),"the reader's own sword is not one the House gave them: "+keep.carried);
            HouseKeeping.update(p,Where.MANOR);HouseKeeping.update(p,Where.BEYOND);h.assertTrue(on(p).equals("[]"),"and stays in the hall: "+on(p));
        },"drawers_smith");
    }

    /**
     * 0.4.834: what the House gave a reader beyond the hall is the House's when they come back that way, though they have one like it of
     * their own lying in the manor. It went into the drawer in the other's place.
     */
    @GameTest(template="empty",batch="hall_drawers_given",timeoutTicks=200)
    public static void whatTheHouseGaveIsNotTakenForTheReadersOwn(GameTestHelper h){
        readers(h,all->{
            var p=all.getFirst();var inv=p.getInventory();var keep=HouseKeeping.of(p);
            inv.setItem(0,new ItemStack(Items.IRON_PICKAXE));inv.setItem(1,named(Items.IRON_SHOVEL,"Mole"));inv.setItem(2,weapon(1));HouseKeeping.update(p,Where.MANOR);
            inv.clearContent();HouseKeeping.update(p,Where.BEYOND);h.assertTrue(keep.drawer.isEmpty()&&count(keep.loose,Items.IRON_PICKAXE)==1,"their pickaxe, their shovel and a sword they have fought with lie in a chest in the manor");
            inv.setItem(0,new ItemStack(Items.IRON_PICKAXE));inv.setItem(1,new ItemStack(Items.IRON_SHOVEL));HouseKeeping.update(p,Where.MANOR);HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(count(p,Items.IRON_PICKAXE)==1&&count(p,Items.IRON_SHOVEL)==1&&keep.drawer.isEmpty(),"the House's pickaxe and shovel come back past the hall: "+on(p)+", drawer "+keep.drawer);
            // Laid down in the manor and saved with the world, and picked up on a later visit from outside.
            HouseKeeping.update(p,Where.MANOR);var pickaxe=inv.getItem(0).copy();inv.setItem(0,ItemStack.EMPTY);HouseKeeping.update(p,Where.OUTSIDE);
            var data=HouseKeeping.get(p.server);var loaded=HouseKeeping.load(data.save(new CompoundTag(),p.registryAccess()),p.registryAccess()).keep(p.getUUID());
            keep.loose.clear();keep.loose.addAll(loaded.loose);keep.given.clear();keep.given.addAll(loaded.given);
            HouseKeeping.update(p,Where.MANOR);inv.setItem(0,pickaxe.copy());HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(count(p,Items.IRON_PICKAXE)==1&&keep.drawer.isEmpty(),"the one the House gave them, picked up again in a world that was saved, goes on: "+on(p)+", drawer "+keep.drawer);
            HouseKeeping.update(p,Where.MANOR);inv.setItem(2,new ItemStack(Items.IRON_PICKAXE));HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(count(p,Items.IRON_PICKAXE)==1&&count(p,Items.IRON_SHOVEL)==1&&count(keep.drawer,Items.IRON_PICKAXE)==1,"of two pickaxes one is the House's and one the reader's, and so is the shovel they had outside: "+on(p)+", drawer "+keep.drawer);
            // A new sword the House gave them lies in the manor, and they go on with the one they brought.
            inv.clearContent();inv.setItem(0,new ItemStack(Items.IRON_SWORD));HouseKeeping.update(p,Where.MANOR);inv.setItem(0,weapon(1));HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(on(p).equals("[]")&&count(keep.drawer,Items.IRON_SWORD)==1,"the sword they have fought with is not the House's new one: "+on(p)+", drawer "+keep.drawer);
            HouseKeeping.update(p,Where.MANOR);inv.setItem(0,new ItemStack(Items.IRON_SWORD));HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(on(p).equals("[1 minecraft:iron_sword]")&&count(keep.drawer,Items.IRON_SWORD)==1,"and the new one goes on: "+on(p)+", drawer "+keep.drawer);
        },"drawers_given");
    }

    /**
     * 0.4.834: the weapon a reader takes along past the hall because it is the one they fight with is theirs when they come back, also when
     * they fight with another by then. Outside things came back from beyond as the House's that way.
     */
    @GameTest(template="empty",batch="hall_drawers_along",timeoutTicks=200)
    public static void theWeaponThatWentAlongIsStillItsReaders(GameTestHelper h){
        readers(h,all->{
            var p=all.getFirst();var inv=p.getInventory();var keep=HouseKeeping.of(p);
            inv.setItem(0,new ItemStack(Items.IRON_SWORD));HouseKeeping.update(p,Where.MANOR);
            io.github.knaitoe.theoldesthouse.labyrinth.WeaponHistory.record(p,inv.getItem(0),5);HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(count(p,Items.IRON_SWORD)==1&&keep.drawer.isEmpty(),"the sword they fight with goes along: "+on(p));
            inv.setItem(1,new ItemStack(Items.IRON_AXE));io.github.knaitoe.theoldesthouse.labyrinth.WeaponHistory.record(p,inv.getItem(1),500);
            HouseKeeping.update(p,Where.MANOR);HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(on(p).equals("[1 minecraft:iron_axe]")&&count(keep.drawer,Items.IRON_SWORD)==1,"they fight with an axe of the House's now, and the sword stays in the hall: "+on(p)+", drawer "+keep.drawer);
        },"drawers_fighter");
    }

    /**
     * 0.4.834: what a reader makes in the manor of their own things is theirs too. Whatever came off a crafting table there passed for the
     * House's: a stack of planks went in at the front door and went on past the hall as a pickaxe.
     */
    @GameTest(template="empty",batch="hall_drawers_made",timeoutTicks=200)
    public static void whatAReaderMakesInTheManorOfTheirOwnThingsIsTheirs(GameTestHelper h){
        readers(h,all->{
            var p=all.getFirst();var inv=p.getInventory();var keep=HouseKeeping.of(p);var grid=p.inventoryMenu.getCraftSlots();
            java.util.function.Consumer<ItemStack> craft=wood->{for(int i=0;i<4;i++)grid.setItem(i,wood.copy());p.inventoryMenu.clicked(0,0,net.minecraft.world.inventory.ClickType.QUICK_MOVE,p);};
            inv.setItem(0,new ItemStack(Items.OAK_PLANKS,9));inv.setItem(1,new ItemStack(Items.RAW_IRON,5));HouseKeeping.update(p,Where.MANOR);
            inv.setItem(0,new ItemStack(Items.OAK_PLANKS));craft.accept(new ItemStack(Items.OAK_PLANKS,2));
            h.assertTrue(count(p,Items.CRAFTING_TABLE)==2&&grid.isEmpty(),"two tables of eight planks: "+on(p));
            // The iron comes out of a furnace in the manor's yard.
            inv.setItem(1,ItemStack.EMPTY);var furnace=new net.minecraft.world.SimpleContainer(3);furnace.setItem(2,new ItemStack(Items.IRON_INGOT,5));
            new net.minecraft.world.inventory.FurnaceMenu(1,inv,furnace,new net.minecraft.world.inventory.SimpleContainerData(4)).clicked(2,0,net.minecraft.world.inventory.ClickType.QUICK_MOVE,p);
            h.assertTrue(count(p,Items.IRON_INGOT)==5,"five bars of iron: "+on(p));
            HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(on(p).equals("[]")&&count(keep.drawer,Items.CRAFTING_TABLE)==2&&count(keep.drawer,Items.IRON_INGOT)==5&&count(keep.drawer,Items.OAK_PLANKS)==1,"none of it goes past the hall: "+on(p)+", drawer "+keep.drawer);
            h.assertTrue(count(keep.loose,Items.OAK_PLANKS)==0,"and planks that are a table now are not looked for: "+keep.loose);
            // Of the House's planks the table is the House's, though planks and tables of the reader's own lie in the manor.
            HouseKeeping.update(p,Where.MANOR);h.assertTrue(HouseKeeping.retrieve(p,null)&&count(keep.loose,Items.OAK_PLANKS)==1&&count(keep.loose,Items.CRAFTING_TABLE)==2,"all of it out of the drawer and into a chest: "+keep.loose);
            inv.clearContent();HouseKeeping.update(p,Where.BEYOND);inv.setItem(5,new ItemStack(Items.OAK_PLANKS,4));
            HouseKeeping.update(p,Where.MANOR);inv.setItem(5,ItemStack.EMPTY);craft.accept(new ItemStack(Items.OAK_PLANKS));HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(on(p).equals("[1 minecraft:crafting_table]")&&keep.drawer.isEmpty(),"a table made in the manor of planks from beyond it goes back past the hall: "+on(p)+", drawer "+keep.drawer);
            // What they make at home is no business of the House's.
            HouseKeeping.update(p,Where.MANOR);HouseKeeping.update(p,Where.OUTSIDE);craft.accept(new ItemStack(Items.OAK_PLANKS));
            h.assertTrue(count(p,Items.CRAFTING_TABLE)==2&&count(keep.loose,Items.OAK_PLANKS)==1&&count(keep.loose,Items.CRAFTING_TABLE)==2,"a table made at home is not made of the planks they left in the manor: "+keep.loose);
        },"drawers_joiner");
    }

    /**
     * 0.4.834: what one reader brings in and leaves in the manor another cannot carry on past the hall either. It is in the drawer of
     * whoever carried it there, as a thing thrown down in the manor and picked up by another is. What the first has on them is not what
     * lies about.
     */
    @GameTest(template="empty",batch="hall_drawers_others",timeoutTicks=200)
    public static void whatAnotherReaderLeftInTheManorGoesNoFurtherEither(GameTestHelper h){
        readers(h,all->{
            var a=all.get(0);var b=all.get(1);var first=HouseKeeping.of(a);var second=HouseKeeping.of(b);
            HouseKeeping.update(a,Where.BEYOND);a.getInventory().setItem(4,new ItemStack(Items.IRON_PICKAXE));HouseKeeping.update(a,Where.OUTSIDE);
            a.getInventory().setItem(0,new ItemStack(Items.IRON_PICKAXE));a.getInventory().setItem(1,new ItemStack(Items.IRON_AXE));a.getInventory().setItem(2,box(new ItemStack(Items.TNT,3)));
            HouseKeeping.update(a,Where.MANOR);HouseKeeping.update(b,Where.MANOR);h.assertTrue(count(first.given,Items.IRON_PICKAXE)==1&&count(first.loose,Items.IRON_PICKAXE)==1,"one of their pickaxes is the House's: "+first.given+", their own "+first.loose);
            // One lays their own pickaxe and what was in their box in a chest there; the other takes them out, and has found an axe like the one the first still has in hand.
            a.getInventory().setItem(0,ItemStack.EMPTY);a.getInventory().setItem(2,box());b.getInventory().setItem(0,new ItemStack(Items.IRON_PICKAXE));b.getInventory().setItem(1,new ItemStack(Items.IRON_AXE));b.getInventory().setItem(2,new ItemStack(Items.TNT,3));
            NativeTestPlayers.flush(b);HouseKeeping.update(b,Where.BEYOND);
            h.assertTrue(on(b).equals("[1 minecraft:iron_axe]"),"the other goes on with the axe alone: "+on(b));
            h.assertTrue(count(second.drawer,Items.IRON_PICKAXE)==1&&count(second.drawer,Items.TNT)==3&&second.drawer.size()==2&&first.drawer.isEmpty(),"the rest is in the drawer of whoever carried it there: "+second.drawer+", the first one's "+first.drawer);
            h.assertTrue(NativeTestPlayers.messages(b).stream().anyMatch(m->m.contains(HouseKeeping.ANOTHERS)),"and they are told why: "+NativeTestPlayers.messages(b));
            h.assertTrue(count(first.loose,Items.IRON_PICKAXE)==0&&count(first.loose,Items.TNT)==0&&count(first.loose,Items.IRON_AXE)==1,"nobody looks for it any more, but for the axe: "+first.loose);
            // Beyond the hall the first has nothing of their own on them, and an axe of the House's is not what they left behind.
            a.getInventory().setItem(1,ItemStack.EMPTY);HouseKeeping.update(a,Where.BEYOND);a.getInventory().setItem(1,new ItemStack(Items.IRON_AXE));
            HouseKeeping.update(b,Where.MANOR);HouseKeeping.update(b,Where.BEYOND);h.assertTrue(on(b).equals("[1 minecraft:iron_axe]"),"the axe the other has from beyond the hall is the House's: "+on(b));
            HouseKeeping.update(b,Where.MANOR);b.getInventory().setItem(2,new ItemStack(Items.IRON_AXE));HouseKeeping.update(b,Where.BEYOND);
            h.assertTrue(count(b,Items.IRON_AXE)==1&&count(second.drawer,Items.IRON_AXE)==1&&first.loose.isEmpty(),"and the one the first left behind stays in the hall: "+on(b)+", drawer "+second.drawer);
            // Carried out at the front door and in again, what the first left about does not become the House's either.
            HouseKeeping.update(a,Where.OUTSIDE);a.getInventory().clearContent();a.getInventory().setItem(0,new ItemStack(Items.ENDER_PEARL,2));HouseKeeping.update(a,Where.MANOR);a.getInventory().setItem(0,ItemStack.EMPTY);
            HouseKeeping.update(b,Where.MANOR);b.getInventory().setItem(3,new ItemStack(Items.ENDER_PEARL,2));HouseKeeping.update(b,Where.OUTSIDE);h.assertTrue(first.loose.isEmpty(),"carried out by the other, the pearls lie about no more: "+first.loose);
            HouseKeeping.update(b,Where.MANOR);HouseKeeping.update(b,Where.BEYOND);h.assertTrue(on(b).equals("[1 minecraft:iron_axe]")&&count(second.drawer,Items.ENDER_PEARL)==2,"pearls the first one brought, out and in again: "+on(b)+", drawer "+second.drawer);
            // The sword the first one fights with goes along with them past the hall, and is not lying about either.
            HouseKeeping.update(a,Where.OUTSIDE);a.getInventory().clearContent();a.getInventory().setItem(0,new ItemStack(Items.IRON_SWORD));io.github.knaitoe.theoldesthouse.labyrinth.WeaponHistory.record(a,a.getInventory().getItem(0),5);
            HouseKeeping.update(a,Where.MANOR);HouseKeeping.update(a,Where.BEYOND);h.assertTrue(count(a,Items.IRON_SWORD)==1&&count(first.loose,Items.IRON_SWORD)==1,"the first one's sword went along: "+on(a)+", "+first.loose);
            HouseKeeping.update(b,Where.MANOR);b.getInventory().setItem(3,new ItemStack(Items.IRON_SWORD));HouseKeeping.update(b,Where.BEYOND);
            h.assertTrue(count(b,Items.IRON_SWORD)==1,"a sword found in the manor is not the one in the first one's hand: "+on(b)+", drawer "+second.drawer);
        },"drawers_host","drawers_guest");
    }

    /**
     * 0.4.834: an ender chest set up in the manor opens on what a reader has outside. What they take out of it there is theirs, and goes no
     * further than the hall; what the House gave them and they lay in it has gone out into the world, and is the House's when it comes back.
     */
    @GameTest(template="empty",batch="hall_drawers_ender",timeoutTicks=200)
    public static void whatComesOutOfAnEnderChestInTheManorIsTheReaders(GameTestHelper h){
        readers(h,all->{
            var p=all.getFirst();var inv=p.getInventory();var keep=HouseKeeping.of(p);var chest=p.getEnderChestInventory();
            Runnable open=()->p.openMenu(new net.minecraft.world.SimpleMenuProvider((id,i,who)->ChestMenu.threeRows(id,i,chest),net.minecraft.network.chat.Component.literal("Ender Chest")));
            chest.clearContent();chest.setItem(0,new ItemStack(Items.TNT,4));chest.setItem(1,new ItemStack(Items.ENDER_PEARL,3));chest.setItem(2,new ItemStack(Items.BREAD,2));
            HouseKeeping.update(p,Where.BEYOND);inv.setItem(35,new ItemStack(Items.IRON_PICKAXE));HouseKeeping.update(p,Where.MANOR);
            open.run();var menu=(ChestMenu)p.containerMenu;menu.quickMoveStack(p,0);menu.quickMoveStack(p,2);int at=-1;for(int i=27;i<menu.slots.size();i++)if(menu.getSlot(i).getItem().is(Items.IRON_PICKAXE))at=i;menu.quickMoveStack(p,at);p.closeContainer();
            h.assertTrue(count(p,Items.TNT)==4&&count(p,Items.IRON_PICKAXE)==0&&count(keep.loose,Items.TNT)==4&&count(keep.loose,Items.BREAD)==0,"powder out of the ender chest, and the House's pickaxe in it: "+on(p)+", their own "+keep.loose);
            h.assertTrue(count(keep.given,Items.IRON_PICKAXE)==0&&count(keep.carried,Items.IRON_PICKAXE)==1,"the pickaxe has gone out that way: in the manor "+keep.given+", outside "+keep.carried);
            // They lay the powder back, and take it out again.
            open.run();for(int i=27;i<p.containerMenu.slots.size();i++)if(p.containerMenu.getSlot(i).getItem().is(Items.TNT)){p.containerMenu.quickMoveStack(p,i);break;}p.closeContainer();
            h.assertTrue(count(p,Items.TNT)==0&&count(keep.loose,Items.TNT)==0&&count(keep.carried,Items.TNT)==0,"back in the ender chest the powder lies about in the manor no more, and is none of the House's: "+keep.loose+", outside "+keep.carried);
            open.run();for(int i=0;i<27;i++)if(p.containerMenu.getSlot(i).getItem().is(Items.TNT)){p.containerMenu.quickMoveStack(p,i);break;}p.closeContainer();h.assertTrue(count(p,Items.TNT)==4&&count(keep.loose,Items.TNT)==4,"and out again: "+on(p)+", their own "+keep.loose);
            // And they walk off with the chest still open.
            open.run();for(int i=0;i<27;i++)if(p.containerMenu.getSlot(i).getItem().is(Items.ENDER_PEARL)){p.containerMenu.quickMoveStack(p,i);break;}HouseKeeping.update(p,Where.BEYOND);p.closeContainer();
            h.assertTrue(on(p).equals("[2 minecraft:bread]")&&count(keep.drawer,Items.TNT)==4&&count(keep.drawer,Items.ENDER_PEARL)==3&&keep.loose.isEmpty(),"none of it goes past the hall: "+on(p)+", drawer "+keep.drawer);
            // At home, out of the same chest.
            HouseKeeping.update(p,Where.OUTSIDE);open.run();for(int i=0;i<27;i++)if(p.containerMenu.getSlot(i).getItem().is(Items.IRON_PICKAXE)){p.containerMenu.quickMoveStack(p,i);break;}p.closeContainer();h.assertTrue(count(p,Items.IRON_PICKAXE)==1&&keep.loose.isEmpty(),"at home nobody counts: "+on(p)+", "+keep.loose);
            HouseKeeping.update(p,Where.MANOR);HouseKeeping.update(p,Where.BEYOND);h.assertTrue(count(p,Items.IRON_PICKAXE)==1,"the House's pickaxe comes in again and goes on: "+on(p)+", drawer "+keep.drawer);
        },"drawers_ender");
    }

    /** 0.4.834: what counts as the same kind of thing whatever has been done to it, and what is another thing however like it is. */
    @GameTest(template="empty",timeoutTicks=200)
    public static void aThingIsStillThatThingWhateverHasBeenDoneToIt(GameTestHelper h){
        var worn=new ItemStack(Items.BOW);worn.setDamageValue(40);
        for(var two:List.of(List.of(new ItemStack(Items.BOW),worn),List.of(new ItemStack(Items.BOW),named(Items.BOW,"Reach")),List.of(new ItemStack(Items.BUCKET),new ItemStack(Items.LAVA_BUCKET)),
                List.of(new ItemStack(Items.POWDER_SNOW_BUCKET),new ItemStack(Items.COD_BUCKET)),List.of(box(),box(new ItemStack(Items.TNT))),List.of(weapon(1),new ItemStack(Items.IRON_SWORD)),List.of(weapon(1),weapon(1))))
            h.assertTrue(HouseKeeping.kin(two.get(0),two.get(1))&&HouseKeeping.kin(two.get(1),two.get(0)),two+" are the same kind of thing");
        var copy=new ItemStack(Items.IRON_SWORD);io.github.knaitoe.theoldesthouse.labyrinth.WeaponHistory.markCopy(copy);
        for(var two:List.of(List.of(new ItemStack(Items.BOW),new ItemStack(Items.CROSSBOW)),List.of(new ItemStack(Items.BUCKET),new ItemStack(Items.BOWL)),List.of(weapon(1),weapon(2)),List.of(copy,new ItemStack(Items.IRON_SWORD)),
                List.of(named(Items.WRITTEN_BOOK,"One"),named(Items.WRITTEN_BOOK,"Another")),List.of(named(Items.FILLED_MAP,"Here"),named(Items.FILLED_MAP,"There"))))
            h.assertTrue(!HouseKeeping.kin(two.get(0),two.get(1))&&!HouseKeeping.kin(two.get(1),two.get(0)),two+" are two different things");
        h.succeed();
    }
    /** A sword with an identity of its own. */
    private static ItemStack weapon(int id){var s=new ItemStack(Items.IRON_SWORD);var tag=new CompoundTag();tag.putUUID(io.github.knaitoe.theoldesthouse.labyrinth.WeaponHistory.ORIGINAL,new java.util.UUID(834,id));s.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));return s;}

    /**
     * A reader outside the House with a sword in the drawers, a bow on the hall stand and its arrows, at this point of the
     * finale: the House's tick runs for them once, and then they are looked at. All of it happens inside one server tick, and
     * the finale's saved state is put back exactly as it was before that tick ends. The finale's own tick acts on every reader
     * it has a record for: one who witnessed is left a chest with the epilogue in it beside where they stand, which in a test
     * is the ground the other tests are built on. It must never meet this one. The reader is logged out again at the end, as
     * the other cases here do, so that no later case finds a stranger in the world.
     */
    private static void handedBack(GameTestHelper h,String name,io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.Phase phase,java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> then){
        var p=NativeTestPlayers.survival(h,name);var server=h.getLevel().getServer();
        h.startSequence().thenExecute(()->{
            var finale=io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.world(server);
            HouseKeeping.get(server).forget(p.getUUID());p.getInventory().clearContent();var keep=HouseKeeping.of(p);
            keep.drawer.add(new ItemStack(Items.IRON_SWORD));keep.kept=new ItemStack(Items.BOW);keep.quiver=new ItemStack(Items.ARROW,12);
            io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.phase(server,p.getUUID(),phase);
            // The House's own tick for this reader, at the one tick in forty on which it looks.
            int age=p.tickCount;p.tickCount=40;
            try{HouseKeeping.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));then.accept(p);}
            finally{
                p.tickCount=age;
                io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthData.get(server).setState(io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.STATE,finale);
                HouseKeeping.get(server).forget(p.getUUID());p.getInventory().clearContent();NativeTestPlayers.remove(p);
            }
        }).thenSucceed();
    }

    /** 0.4.768 (the owner: "The house should keep a dead reader's things"): what a reader who died in the finale left in the House stays in it. */
    @GameTest(template="empty",batch="hall_drawers_dead",timeoutTicks=100)
    public static void theHouseKeepsWhatAReaderWhoDiedInItsFinaleLeftInIt(GameTestHelper h){
        handedBack(h,"drawers_dead",io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.Phase.LOCKED_OUT,p->{
            var keep=HouseKeeping.of(p);
            h.assertTrue(count(keep.drawer,Items.IRON_SWORD)==1&&keep.kept.is(Items.BOW)&&keep.quiver.is(Items.ARROW)&&keep.quiver.getCount()==12,"the drawer, the hall stand and its arrows are as they were left: "+keep.drawer+" "+keep.kept+" "+keep.quiver);
            h.assertTrue(count(p,Items.IRON_SWORD)==0&&count(p,Items.BOW)==0&&count(p,Items.ARROW)==0,"and nothing of it is on the reader");
        });
    }

    /** 0.4.767: a reader an ending let go has their own things again, since the House is shut to them and the drawers open only in its hall. */
    @GameTest(template="empty",batch="hall_drawers_let_go",timeoutTicks=100)
    public static void aReaderAnEndingLetGoHasTheirOwnThingsAgain(GameTestHelper h){
        handedBack(h,"drawers_let_go",io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.Phase.WITNESSED,p->{
            var keep=HouseKeeping.of(p);
            h.assertTrue(keep.drawer.isEmpty()&&keep.kept.isEmpty()&&keep.quiver.isEmpty(),"nothing of theirs is left in the House: "+keep.drawer+" "+keep.kept+" "+keep.quiver);
            h.assertTrue(count(p,Items.IRON_SWORD)==1&&count(p,Items.BOW)==1&&count(p,Items.ARROW)==12,"and all of it is on them");
        });
    }

    /**
     * 0.4.768: who gets their own things back once the House is shut to them. A reader who witnessed or escaped does. So does
     * anybody still living when the House has collapsed, wherever their own story had reached. A reader who died in the finale
     * does not, in the cell or out of it, and not when the House goes either: it keeps what they left.
     */
    @GameTest(template="empty",batch="hall_drawers_who",timeoutTicks=100)
    public static void theHouseGivesBackToTheLivingAndKeepsWhatTheDeadLeft(GameTestHelper h){
        for(var phase:io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.Phase.values())for(boolean collapsed:new boolean[]{false,true}){
            boolean died=phase==io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.Phase.LOCKED_OUT||phase==io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.Phase.IMPRISONED;
            boolean letGo=phase==io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.Phase.WITNESSED||phase==io.github.knaitoe.theoldesthouse.labyrinth.FinaleProgress.Phase.ESCAPED;
            h.assertTrue(HouseKeeping.givesBack(phase,collapsed)==(!died&&(letGo||collapsed)),phase+(collapsed?", the House collapsed":", the House standing")+": gives back "+HouseKeeping.givesBack(phase,collapsed));
        }
        h.succeed();
    }

    /**
     * 0.4.704 (the owner: "the player needs a way to secure their 'favorite' item to slay the Minotaur with"): a hand on the hall stand
     * leaves one thing there, a second hand with another swaps them, an empty hand takes it back; arrows go in with a bow; the stand's
     * thing is not put in the drawer past the hall; another reader's stand is their own; the stand survives a save; at the cell door
     * the thing comes to the reader's hand as the one the Minotaur answers to; and the thing shown on the stand is sent to its reader
     * alone and never saved.
     */
    @GameTest(template="empty",batch="hall_stand",timeoutTicks=200)
    public static void theHallStandKeepsOneThingForTheCellDoor(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"stand_reader");var other=NativeTestPlayers.survival(h,"stand_other");
        var server=h.getLevel().getServer();var data=HouseKeeping.get(server);data.forget(p.getUUID());data.forget(other.getUUID());
        h.startSequence().thenExecute(()->{
            var inv=p.getInventory();inv.clearContent();other.getInventory().clearContent();
            HouseKeeping.update(p,Where.OUTSIDE);HouseKeeping.update(other,Where.OUTSIDE);
            inv.setItem(0,new ItemStack(Items.IRON_SWORD));inv.setItem(1,new ItemStack(Items.BOW));inv.setItem(2,new ItemStack(Items.ARROW,16));
            HouseKeeping.update(p,Where.MANOR);HouseKeeping.update(other,Where.MANOR);
            var keep=HouseKeeping.of(p);var at=p.blockPosition();
            // The sword on the stand.
            inv.selected=0;HouseKeeping.stand(p,at);
            h.assertTrue(keep.kept.is(Items.IRON_SWORD)&&keep.kept.getCount()==1&&count(p,Items.IRON_SWORD)==0&&count(keep.loose,Items.IRON_SWORD)==0,"one sword on the stand, out of hand and off the loose list");
            // The other reader's stand is their own.
            HouseKeeping.stand(other,at);
            h.assertTrue(HouseKeeping.of(other).kept.isEmpty()&&keep.kept.is(Items.IRON_SWORD),"an empty hand at another reader's stand finds it empty, and the first reader's sword is still there");
            // Back and forth: an empty hand takes it, a hand with it leaves it again.
            HouseKeeping.stand(p,at);
            h.assertTrue(keep.kept.isEmpty()&&p.getMainHandItem().is(Items.IRON_SWORD)&&count(keep.loose,Items.IRON_SWORD)==1,"taken back into the empty hand, loose again");
            HouseKeeping.stand(p,at);
            h.assertTrue(keep.kept.is(Items.IRON_SWORD)&&p.getMainHandItem().isEmpty(),"and left again");
            // The bow in its place: the sword comes back.
            inv.selected=1;HouseKeeping.stand(p,at);
            h.assertTrue(keep.kept.is(Items.BOW)&&count(p,Items.IRON_SWORD)==1&&count(p,Items.BOW)==0,"the bow on the stand and the sword back with the reader");
            // Arrows go in with the bow.
            inv.selected=2;HouseKeeping.stand(p,at);
            h.assertTrue(keep.kept.is(Items.BOW)&&keep.quiver.is(Items.ARROW)&&keep.quiver.getCount()==16&&count(p,Items.ARROW)==0,"the arrows in with the bow: "+keep.quiver);
            // Past the hall the sword is put away; the bow and arrows are on the stand, not in the drawer.
            HouseKeeping.update(p,Where.BEYOND);
            h.assertTrue(count(p,Items.IRON_SWORD)==0&&count(keep.drawer,Items.IRON_SWORD)==1&&count(keep.drawer,Items.BOW)==0&&count(keep.drawer,Items.ARROW)==0,"the drawer has the sword and not what is on the stand");
            // The stand survives a save.
            var loaded=HouseKeeping.load(data.save(new CompoundTag(),h.getLevel().registryAccess()),h.getLevel().registryAccess()).keep(p.getUUID());
            h.assertTrue(loaded.kept.is(Items.BOW)&&loaded.quiver.getCount()==16,"saved and loaded, the stand is as it was");
            // At the cell door: in hand, the one that wounds, the arrows with it.
            var given=HouseKeeping.handOver(p);
            var bow=p.getMainHandItem();
            h.assertTrue(given.is(Items.BOW)&&bow.is(Items.BOW)&&count(p,Items.ARROW)==16&&keep.kept.isEmpty()&&keep.quiver.isEmpty(),"the bow in hand and the arrows in the pockets; the stand is empty");
            var id=io.github.knaitoe.theoldesthouse.labyrinth.WeaponHistory.identity(bow);
            h.assertTrue(id!=null&&id.equals(io.github.knaitoe.theoldesthouse.labyrinth.WeaponHistory.favorite(p))&&io.github.knaitoe.theoldesthouse.labyrinth.WeaponHistory.wounds(bow,id),"it is the reader's original, the one the Minotaur answers to");
            h.assertTrue(HouseKeeping.handOver(p).isEmpty(),"and nothing a second time");
            // Anything at all, not only a weapon: a spade left on the stand is made an original too.
            var spade=new ItemStack(Items.IRON_SHOVEL);keep.kept=spade;var made=HouseKeeping.handOver(p);
            var sid=io.github.knaitoe.theoldesthouse.labyrinth.WeaponHistory.identity(made);
            h.assertTrue(made.is(Items.IRON_SHOVEL)&&sid!=null&&sid.equals(io.github.knaitoe.theoldesthouse.labyrinth.WeaponHistory.favorite(p)),"a spade from the stand is the reader's original from then on");
            // What is shown on the stand is sent to its reader alone and never saved.
            var shown=io.github.knaitoe.theoldesthouse.house.HouseSitting.STAND_DISPLAY.get().create(h.getLevel());
            h.assertTrue(shown!=null,"the stand's display is registered");
            shown.reader(p.getUUID());shown.present(new ItemStack(Items.IRON_SWORD),net.minecraft.core.Direction.EAST);
            h.assertTrue(shown.broadcastToPlayer(p)&&!shown.broadcastToPlayer(other)&&!shown.shouldBeSaved()&&shown.shown().is(Items.IRON_SWORD),"shown to its reader alone, never saved");
            // How it stands, through the game's own turns: an item display is drawn turned half round (DisplayRenderer's
            // ItemDisplayRenderer), and a flat thing held the item frame's way is turned half round again by its model. A sword stands on
            // its point with its face to the hall, east of a stand facing east; a block sits on the tray's floor, a face to the hall.
            var east=net.minecraft.core.Direction.EAST;
            var sword=io.github.knaitoe.theoldesthouse.house.HallStandDisplay.look(new ItemStack(Items.IRON_SWORD),east);
            var drawn=new org.joml.Matrix4f(sword.transform().getMatrix()).rotateY((float)Math.PI).rotateY((float)Math.PI);
            var point=drawn.transformDirection(new org.joml.Vector3f(.5F,.5F,0));var face=drawn.transformDirection(new org.joml.Vector3f(0,0,1));
            h.assertTrue(sword.context()==net.minecraft.world.item.ItemDisplayContext.FIXED&&point.y<-.48F&&Math.abs(point.x)<.01F&&Math.abs(point.z)<.01F&&face.x>.69F,
                "a sword stands on its point, its face to the hall: point "+point+", face "+face);
            float tip=sword.transform().getTranslation().y()+point.y;
            h.assertTrue(tip>.5F/16&&tip<1.5F/16,"its point a pixel above the tray's floor: "+tip);
            var log=io.github.knaitoe.theoldesthouse.house.HallStandDisplay.look(new ItemStack(Items.OAK_LOG),east);
            var cube=new org.joml.Matrix4f(log.transform().getMatrix()).rotateY((float)Math.PI);var side=cube.transformDirection(new org.joml.Vector3f(0,0,1));
            float bottom=log.transform().getTranslation().y()-log.transform().getScale().y()/2;
            h.assertTrue(log.context()==net.minecraft.world.item.ItemDisplayContext.NONE&&side.x>.29F&&Math.abs(bottom-.5F/16)<.001F,"a block sits on the tray's floor, a face to the hall: "+side+", "+bottom);
            data.forget(p.getUUID());data.forget(other.getUUID());
            NativeTestPlayers.remove(p);NativeTestPlayers.remove(other);
        }).thenSucceed();
    }

    /**
     * 0.4.267 (the owner: "Add 'retrieve belongings', restore equipment to its previous slots where possible, and expose overflow
     * through pages or an overflow count"): a drawer of more than six rows turns in pages; "Retrieve belongings" puts each thing back in
     * the slot it was taken from, armour and the off hand included, then fills the free room, and leaves in the drawer only what will
     * not fit; what comes out is loose; the slots survive a save.
     */
    @GameTest(template="empty",batch="hall_drawers_back",timeoutTicks=200)
    public static void retrievingPutsThingsBackWhereTheyWereCarriedAndTheDrawerTurnsInPages(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"drawers_returner");var server=h.getLevel().getServer();var data=HouseKeeping.get(server);data.forget(p.getUUID());
        h.startSequence().thenExecute(()->{
            var inv=p.getInventory();inv.clearContent();
            HouseKeeping.update(p,Where.OUTSIDE);
            inv.setItem(0,new ItemStack(Items.COBBLESTONE,64));inv.setItem(1,new ItemStack(Items.COBBLESTONE,64));inv.setItem(4,new ItemStack(Items.IRON_SWORD));
            inv.setItem(7,new ItemStack(Items.BREAD,3));inv.armor.set(3,new ItemStack(Items.IRON_HELMET));inv.offhand.set(0,new ItemStack(Items.SHIELD));
            HouseKeeping.update(p,Where.MANOR);HouseKeeping.update(p,Where.BEYOND);HouseKeeping.update(p,Where.MANOR);
            var keep=HouseKeeping.of(p);
            h.assertTrue(inv.getItem(4).isEmpty()&&inv.armor.get(3).isEmpty()&&inv.offhand.get(0).isEmpty()&&count(p,Items.BREAD)==3,"taken past the hall, bread let in");
            h.assertTrue(keep.homes.stream().anyMatch(o->o.slot==4&&o.like.is(Items.IRON_SWORD))&&keep.homes.stream().anyMatch(o->o.slot==39&&o.like.is(Items.IRON_HELMET))&&keep.homes.stream().anyMatch(o->o.slot==40&&o.like.is(Items.SHIELD)),"the House remembers where each thing was: "+keep.homes.size());
            var loaded=HouseKeeping.load(data.save(new CompoundTag(),h.getLevel().registryAccess()),h.getLevel().registryAccess()).keep(p.getUUID());
            h.assertTrue(loaded.homes.size()==keep.homes.size()&&loaded.homes.stream().anyMatch(o->o.slot==4&&o.count==1),"and still remembers after a save");
            // Things put away on other days: sixty named stones, more than one page.
            for(int i=0;i<60;i++){var stone=new ItemStack(Items.STONE,8);stone.set(DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("Stone "+i));keep.drawer.add(stone);}
            int total=keep.drawer.size();
            HouseKeeping.open(p,p.blockPosition());
            h.assertTrue(p.containerMenu instanceof HouseKeeping.Drawer,"the drawer opens as its six rows");var menu=(HouseKeeping.Drawer)p.containerMenu;
            h.assertTrue(menu.view().pages()==2&&menu.view().page()==0,"more than six rows turn into pages: "+menu.view().pages());
            h.assertTrue(menu.clickMenuButton(p,HouseKeeping.NEXT)&&menu.view().page()==1,"the next page");
            int shown=0;for(int i=0;i<HouseKeeping.SHOWN;i++)if(!menu.getSlot(i).getItem().isEmpty())shown++;
            h.assertTrue(shown==total-HouseKeeping.SHOWN,"the second page shows the rest: "+shown);
            h.assertTrue(!menu.clickMenuButton(p,HouseKeeping.NEXT)||menu.view().page()==1,"no page past the last");
            h.assertTrue(menu.clickMenuButton(p,HouseKeeping.PREVIOUS)&&menu.view().page()==0,"and back");
            h.assertTrue(keep.drawer.size()==total,"turning pages loses nothing");
            // A slot taken up since: the second stack of stone goes where there is room.
            inv.setItem(1,new ItemStack(Items.APPLE));
            h.assertTrue(menu.clickMenuButton(p,HouseKeeping.RETRIEVE),"retrieve belongings");
            h.assertTrue(inv.getItem(4).is(Items.IRON_SWORD),"the sword back in its own slot");
            h.assertTrue(inv.armor.get(3).is(Items.IRON_HELMET),"the helmet back on");
            h.assertTrue(inv.offhand.get(0).is(Items.SHIELD),"the shield back in the off hand");
            h.assertTrue(inv.getItem(0).is(Items.COBBLESTONE)&&inv.getItem(0).getCount()==64&&count(p,Items.COBBLESTONE)==128&&inv.getItem(1).is(Items.APPLE),"the stone back where it was, the rest of it where there was room");
            int free=0;for(int i=0;i<Inventory.INVENTORY_SIZE;i++)if(inv.getItem(i).isEmpty())free++;
            h.assertTrue(free==0&&count(keep.drawer,Items.STONE)>0&&count(p,Items.STONE)>0,"the pockets are filled and what will not fit stays in the drawer");
            h.assertTrue(count(keep.loose,Items.IRON_SWORD)==1&&count(keep.loose,Items.COBBLESTONE)==128&&count(keep.loose,Items.STONE)==count(p,Items.STONE),"what came out is loose, as if taken by hand");
            h.assertTrue(keep.homes.stream().noneMatch(o->o.like.is(Items.IRON_SWORD)),"a slot gone back to is forgotten");
            int inDrawer=0;for(int i=0;i<HouseKeeping.SHOWN;i++)if(!menu.getSlot(i).getItem().isEmpty())inDrawer++;
            h.assertTrue(inDrawer==keep.drawer.size()&&menu.view().pages()==1,"the drawer shows what is left: "+inDrawer);
            p.closeContainer();
            data.forget(p.getUUID());
            NativeTestPlayers.remove(p);
        }).thenSucceed();
    }
}
