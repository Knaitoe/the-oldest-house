package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/**
 * 0.4.770, Until Evening (docs/UNTIL_EVENING_0_4_770.md): the coach's and the terminal's fittings, the things a reader is handed on the
 * ride in, and the ride's sounds. Drawn by tools/draw_lowry_art.py; heard from tools/generate_lowry_audio.py.
 */
public final class LowryRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,TheOldestHouse.MOD_ID);
    private static BlockBehaviour.Properties fixed(Block like){return BlockBehaviour.Properties.ofFullCopy(like).strength(-1,3600000).noLootTable();}
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LowryBlock>> FITTING_TYPE=CODECS.register("lowry_fitting",()->LowryBlock.CODEC);
    public static final DeferredBlock<LowryBlock> FITTING=BLOCKS.registerBlock("lowry_fitting",LowryBlock::new,fixed(Blocks.IRON_BLOCK).noOcclusion().lightLevel(LowryBlock::light));
    /** The ticket with the reader's name on it, a quarter of the change, the kiosk's receipt, the coffee's empty cup; what the kiosk sells: a
     * coffee, a candy bar. */
    public static final DeferredItem<Item> TICKET=ITEMS.registerSimpleItem("lowry_ticket",new Item.Properties().stacksTo(1)),
        QUARTER=ITEMS.registerSimpleItem("lowry_quarter",new Item.Properties().stacksTo(16)),
        RECEIPT=ITEMS.registerSimpleItem("lowry_receipt",new Item.Properties().stacksTo(1)),
        CUP=ITEMS.registerSimpleItem("lowry_cup",new Item.Properties().stacksTo(1)),
        CANDY=ITEMS.registerSimpleItem("lowry_candy",new Item.Properties().stacksTo(16).food(new FoodProperties.Builder().nutrition(2).saturationModifier(.1F).fast().build())),
        /** 0.4.774: what else the machines held: crackers and peanuts. */
        CRACKERS=ITEMS.registerSimpleItem("lowry_crackers",new Item.Properties().stacksTo(16).food(new FoodProperties.Builder().nutrition(2).saturationModifier(.1F).build())),
        // 0.4.775: what Sumner Falls trades: Gil's coat, Marnie's cigarettes, Lyle's paperback.
        // 0.4.786 (owner: "let the player actually wear the coat too"): the coat goes on, in the chest slot (Coat).
        COAT=ITEMS.register("lowry_coat",()->new Coat(new Item.Properties().stacksTo(1))),
        CIGARETTES=ITEMS.registerSimpleItem("lowry_cigarettes",new Item.Properties().stacksTo(1)),
        // 0.4.798: the paperbacks and Walt's letter are read in hand (LowryPaper).
        PAPERBACK=ITEMS.register("lowry_paperback",()->new LowryPaper(new Item.Properties().stacksTo(1))),
        // 0.4.776: the staff door's key, and the route map from the office wall.
        KEY=ITEMS.registerSimpleItem("lowry_key",new Item.Properties().stacksTo(1)),
        ROUTE_MAP=ITEMS.registerSimpleItem("lowry_route_map",new Item.Properties().stacksTo(1)),
        LETTER=ITEMS.register("lowry_letter",()->new LowryPaper(new Item.Properties().stacksTo(1))),
        // 0.4.777: Benny's plate (LowryLast), the reader's own, not lent; eaten in the place it fills the gauge whatever it says here.
        PLATE=ITEMS.registerSimpleItem("lowry_plate",new Item.Properties().stacksTo(1).food(new FoodProperties.Builder().nutrition(8).saturationModifier(.6F).alwaysEdible().build())),
        STUB=ITEMS.registerSimpleItem("lowry_stub",new Item.Properties().stacksTo(1)),
        RUDD_CANDY=ITEMS.registerSimpleItem("lowry_rudd_candy",new Item.Properties().stacksTo(16).food(new FoodProperties.Builder().nutrition(4).saturationModifier(.3F).build())),
        NUTS=ITEMS.registerSimpleItem("lowry_nuts",new Item.Properties().stacksTo(16).food(new FoodProperties.Builder().nutrition(1).saturationModifier(.1F).build())),
        SLAT=ITEMS.registerSimpleItem("lowry_slat",new Item.Properties().stacksTo(16)),
        // 0.4.794 (LowryMeal): what is cut from one of the camp's dead, raw and cooked, and what it is cut with. The cooked is lent to a
        // reader by the name of whom it was; eaten in the place it fills the gauge whatever it says here.
        MEAT=ITEMS.registerSimpleItem("lowry_meat",new Item.Properties().stacksTo(16)),
        COOKED_MEAT=ITEMS.registerSimpleItem("lowry_cooked_meat",new Item.Properties().stacksTo(16).food(new FoodProperties.Builder().nutrition(8).saturationModifier(.6F).alwaysEdible().build())),
        BOX_CUTTER=ITEMS.registerSimpleItem("lowry_box_cutter",new Item.Properties().stacksTo(1));
    /** 0.4.774: a can of soda from the machines, drunk. */
    /** 0.4.788: the count (LowryCount). */
    public static final DeferredItem<LowryCount> COUNT=ITEMS.registerItem("lowry_count",LowryCount::new,new Item.Properties().stacksTo(1));
    /** 0.4.797: the pack a dealer gives a reader who played, signed inside the lid (PackOfCards). */
    public static final DeferredItem<PackOfCards> CARDS=ITEMS.registerItem("lowry_cards",PackOfCards::new,new Item.Properties().stacksTo(1));
    public static final DeferredItem<Soda> SODA=ITEMS.registerItem("lowry_soda",Soda::new,new Item.Properties().stacksTo(16).food(new FoodProperties.Builder().nutrition(1).saturationModifier(.1F).build()));
    public static final DeferredItem<Coffee> COFFEE=ITEMS.registerItem("lowry_coffee",Coffee::new,new Item.Properties().stacksTo(1).food(new FoodProperties.Builder().nutrition(2).saturationModifier(.1F).alwaysEdible().build()));
    private static DeferredHolder<SoundEvent,SoundEvent> sound(String id){return SOUNDS.register(id,()->SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,id)));}
    /** The engine pulling, the engine idling, the wind on the coach, the coach's door, the kiosk's register and its bell, the terminal's
     * lights humming, the bay doors rolling down; 0.4.772: the loudspeaker's chime, and the voice on it; 0.4.775: a machine dropping a
     * thing, coins dropping in the phone, the line's static at four depths, and blows landing. */
    public static final DeferredHolder<SoundEvent,SoundEvent> ENGINE=sound("lowry.engine"),IDLE=sound("lowry.idle"),WIND=sound("lowry.wind"),
        COACH_DOOR=sound("lowry.coach_door"),REGISTER=sound("lowry.register"),KIOSK_BELL=sound("lowry.kiosk_bell"),HUM=sound("lowry.hum"),
        BAY_DOOR=sound("lowry.bay_door"),CHIME=sound("lowry.chime"),SPEAKER=sound("lowry.speaker"),
        VEND=sound("lowry.vend"),COIN=sound("lowry.coin"),BLOW=sound("lowry.blow"),
        KNOCK=sound("lowry.knock"),POWER=sound("lowry.power");
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<SoundEvent,SoundEvent>[] LINE=new DeferredHolder[]{sound("lowry.line_1"),sound("lowry.line_2"),sound("lowry.line_3"),sound("lowry.line_4")};
    /** 0.4.786: Gil's coat, worn in the chest slot, put on by using it as armour is; drawn on the reader by client/HouseReadClothes. */
    public static final class Coat extends Item implements net.minecraft.world.item.Equipable{
        Coat(Properties p){super(p);}
        @Override public net.minecraft.world.entity.EquipmentSlot getEquipmentSlot(){return net.minecraft.world.entity.EquipmentSlot.CHEST;}
        @Override public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level level,net.minecraft.world.entity.player.Player player,net.minecraft.world.InteractionHand hand){return swapWithEquipmentSlot(this,level,player,hand);}
    }
    private LowryRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);ITEMS.register(bus);SOUNDS.register(bus);}

    /** A can of soda, drunk rather than eaten. */
    public static final class Soda extends Item {
        public Soda(Properties p){super(p);}
        @Override public UseAnim getUseAnimation(ItemStack stack){return UseAnim.DRINK;}
    }
    /** A paper cup of coffee from the kiosk, drunk rather than eaten; the cup is left, lent as the coffee was. */
    public static final class Coffee extends Item {
        public Coffee(Properties p){super(p);}
        @Override public UseAnim getUseAnimation(ItemStack stack){return UseAnim.DRINK;}
        @Override public ItemStack finishUsingItem(ItemStack stack,net.minecraft.world.level.Level level,net.minecraft.world.entity.LivingEntity who){
            var lent=stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);var left=super.finishUsingItem(stack,level,who);
            if(!(who instanceof net.minecraft.world.entity.player.Player p)||p.hasInfiniteMaterials())return left;
            var cup=new ItemStack(CUP.get());if(lent!=null)cup.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,lent);
            if(left.isEmpty())return cup;
            if(!p.getInventory().add(cup))p.drop(cup,false);
            return left;
        }
    }
}
