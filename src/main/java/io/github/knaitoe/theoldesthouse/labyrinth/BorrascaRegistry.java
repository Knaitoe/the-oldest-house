package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/** Original surfaces and the one continuously positioned industrial recording. No victim items. */
public final class BorrascaRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(BuiltInRegistries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,TheOldestHouse.MOD_ID);
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.entity.EntityType<?>> ENTITIES=DeferredRegister.create(Registries.ENTITY_TYPE,TheOldestHouse.MOD_ID);
    /** 0.4.435: a child's bike while somebody rides it (BorrascaBike). Never saved: a bike nobody is on is a block. */
    public static final DeferredHolder<net.minecraft.world.entity.EntityType<?>,net.minecraft.world.entity.EntityType<BorrascaBike>> BIKE=ENTITIES.register("borrasca_bike",
        ()->net.minecraft.world.entity.EntityType.Builder.<BorrascaBike>of(BorrascaBike::new,net.minecraft.world.entity.MobCategory.MISC).sized(.6F,.9F).clientTrackingRange(8).updateInterval(1).noSave().noSummon().build("borrasca_bike"));
    /** 0.4.462: Biscuit, the Corleys' lost dog (BorrascaDog, BorrascaDogs): the game's wolf with his own goals and his own skin. */
    public static final DeferredHolder<net.minecraft.world.entity.EntityType<?>,net.minecraft.world.entity.EntityType<BorrascaDog>> DOG=ENTITIES.register("borrasca_dog",
        ()->net.minecraft.world.entity.EntityType.Builder.<BorrascaDog>of(BorrascaDog::new,net.minecraft.world.entity.MobCategory.CREATURE).sized(.6F,.85F).eyeHeight(.68F).clientTrackingRange(10).noSummon().build("borrasca_dog"));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<BorrascaFittingBlock>> FITTING_TYPE=CODECS.register("borrasca_fitting",()->BorrascaFittingBlock.CODEC);
    public static final DeferredBlock<BorrascaFittingBlock> FITTING=BLOCKS.registerBlock("borrasca_fitting",BorrascaFittingBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(-1,3600000).noOcclusion().noLootTable().lightLevel(s->s.getValue(BorrascaFittingBlock.KIND)==BorrascaFittingBlock.Kind.LAMP?13:0));
    /** 0.4.422: the shops' fittings (BorrascaShopBlock) and three of their surfaces, drawn by tools/draw_borrasca_town_art.py. */
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<BorrascaShopBlock>> SHOP_TYPE=CODECS.register("borrasca_shop",()->BorrascaShopBlock.CODEC);
    public static final DeferredBlock<BorrascaShopBlock> SHOP=BLOCKS.registerBlock("borrasca_shop",BorrascaShopBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(-1,3600000).noOcclusion().noLootTable().lightLevel(BorrascaShopBlock::light));
    /** 0.4.456: what tells the street's four households apart (BorrascaHomeBlock), drawn by tools/draw_borrasca_homes.py. */
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<BorrascaHomeBlock>> HOME_TYPE=CODECS.register("borrasca_home",()->BorrascaHomeBlock.CODEC);
    public static final DeferredBlock<BorrascaHomeBlock> HOME=BLOCKS.registerBlock("borrasca_home",BorrascaHomeBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(-1,3600000).noOcclusion().noLootTable());
    /** 0.4.839: what is on the shops' back walls (BorrascaBackBlock), and the painted boards of the diner and the doctor's office, drawn by tools/draw_borrasca_backs.py. */
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<BorrascaBackBlock>> BACK_TYPE=CODECS.register("borrasca_back",()->BorrascaBackBlock.CODEC);
    public static final DeferredBlock<BorrascaBackBlock> BACK=BLOCKS.registerBlock("borrasca_back",BorrascaBackBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(-1,3600000).noOcclusion().noLootTable());
    public static final DeferredBlock<Block> WEATHERBOARD=BLOCKS.registerSimpleBlock("borrasca_weatherboard",BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(-1,3600000).noLootTable());
    public static final DeferredBlock<Block> WEATHERBOARD_WHITE=BLOCKS.registerSimpleBlock("borrasca_weatherboard_white",BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(-1,3600000).noLootTable());
    /** The diner's black and white floor, the doctor's and the drugstore's linoleum, the antiques shop's pressed tin ceiling. */
    public static final DeferredBlock<Block> CHECKER=BLOCKS.registerSimpleBlock("borrasca_checker",BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(-1,3600000).noLootTable());
    public static final DeferredBlock<Block> LINO=BLOCKS.registerSimpleBlock("borrasca_lino",BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(-1,3600000).noLootTable());
    public static final DeferredBlock<Block> TIN=BLOCKS.registerSimpleBlock("borrasca_tin",BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(-1,3600000).noLootTable());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<BorrascaMachineBlock>> MACHINE_TYPE=CODECS.register("borrasca_machine",()->BorrascaMachineBlock.CODEC);
    public static final DeferredBlock<BorrascaMachineBlock> MACHINE=BLOCKS.registerBlock("borrasca_machine",BorrascaMachineBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(-1,3600000).noOcclusion().noLootTable());
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<BorrascaMachineBlock.Machine>> MACHINE_ENTITY=BES.register("borrasca_machine",()->BlockEntityType.Builder.of(BorrascaMachineBlock.Machine::new,MACHINE.get()).build(null));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<BorrascaCarvingBlock>> CARVING_TYPE=CODECS.register("borrasca_bark",()->BorrascaCarvingBlock.CODEC);
    /** 0.4.448: bark with names cut in it, all over the Triple Tree. */
    /** 0.4.449: the painted block wall of the corridor under the depot. */
    public static final DeferredBlock<BorrascaWardBlock> WARD=BLOCKS.registerBlock("borrasca_ward",BorrascaWardBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(-1,3600000).noLootTable());
    /** 0.4.449: a block of one of Drisking's painted signs (BorrascaSigns). */
    public static final DeferredBlock<BorrascaSignBlock> SIGN=BLOCKS.registerBlock("borrasca_sign",BorrascaSignBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(-1,3600000).noOcclusion().noCollission().noLootTable().lightLevel(BorrascaSignBlock::light));
    /** 0.4.451: the papers on the front of Drisking General (BorrascaPapers): LOST sheets, the papered front, the noticeboard. */
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<BorrascaPaperBlock>> PAPER_TYPE=CODECS.register("borrasca_paper",()->BorrascaPaperBlock.CODEC);
    public static final DeferredBlock<BorrascaPaperBlock> PAPER=BLOCKS.registerBlock("borrasca_paper",BorrascaPaperBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(-1,3600000).noOcclusion().noCollission().noLootTable());
    public static final DeferredBlock<BorrascaNamesBlock> NAMES=BLOCKS.registerBlock("borrasca_names",BorrascaNamesBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD).strength(-1,3600000).noLootTable());
    public static final DeferredBlock<BorrascaCarvingBlock> CARVING=BLOCKS.registerBlock("borrasca_bark",BorrascaCarvingBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS).strength(-1,3600000).noLootTable());
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<BorrascaCarvingEntity>> CARVING_ENTITY=BES.register("borrasca_bark",()->BlockEntityType.Builder.of(BorrascaCarvingEntity::new,CARVING.get()).build(null));
    public static final DeferredItem<BorrascaKeepsakeItem> COMPASS=ITEMS.register("borrasca_compass",()->new BorrascaKeepsakeItem(new Item.Properties().stacksTo(1).fireResistant(),"Compass"));
    public static final DeferredItem<BorrascaKeepsakeItem> PATCH=ITEMS.register("borrasca_name_patch",()->new BorrascaKeepsakeItem(new Item.Properties().stacksTo(1).fireResistant(),"Patch"));
    /** 0.4.445: the comic the friend stands in the reader's window of the fort (BorrascaComic). The reader's own, like her compass. */
    public static final DeferredItem<BorrascaKeepsakeItem> COMIC=ITEMS.register("borrasca_comic",()->new BorrascaKeepsakeItem(new Item.Properties().stacksTo(1).fireResistant(),"Comic"));
    /** 0.4.459: the letter Mr. Dorsey hands a reader for the Garritys (BorrascaGarritys). The reader's own, like the comic. */
    public static final DeferredItem<BorrascaKeepsakeItem> LETTER=ITEMS.register("borrasca_letter",()->new BorrascaKeepsakeItem(new Item.Properties().stacksTo(1).fireResistant(),"Mail"));
    public static final DeferredItem<Item> FLASHLIGHT=ITEMS.registerSimpleItem("borrasca_flashlight",new Item.Properties().stacksTo(1));
    /** 0.4.457: the Sheriff's baton, in his hand while he has it (BorrascaSheriffFight). */
    public static final DeferredItem<Item> BATON=ITEMS.registerSimpleItem("borrasca_baton",new Item.Properties().stacksTo(1));
    /** 0.4.461: a folding table off the truck and a stack of plates, carried on the church's lawn and nowhere else (BorrascaSupper). */
    public static final DeferredItem<Item> FOLDING_TABLE=ITEMS.registerSimpleItem("borrasca_folding_table",new Item.Properties().stacksTo(1)),PLATES=ITEMS.registerSimpleItem("borrasca_plates",new Item.Properties().stacksTo(1));
    /** 0.4.425: the money a reader carries in the town, and what the shops sell (BorrascaPeople, BorrascaFood). */
    public static final DeferredItem<BorrascaPurseItem> COINS=ITEMS.register("borrasca_coins",()->new BorrascaPurseItem(false)),WALLET=ITEMS.register("borrasca_wallet",()->new BorrascaPurseItem(true));
    public static final DeferredItem<BorrascaFood> PIE=food("pie",BorrascaFood.Kind.PIE),COFFEE=food("coffee",BorrascaFood.Kind.COFFEE),MILK_COFFEE=food("milk_coffee",BorrascaFood.Kind.MILK_COFFEE),SODA=food("soda",BorrascaFood.Kind.SODA),
        CANDY=food("candy",BorrascaFood.Kind.CANDY),LOLLIPOP=food("lollipop",BorrascaFood.Kind.LOLLIPOP),MALT=food("malt",BorrascaFood.Kind.MALT),BEER=food("beer",BorrascaFood.Kind.BEER),
        PECAN_PIE=food("pecan_pie",BorrascaFood.Kind.PECAN); // 0.4.461: the church supper's
    private static DeferredItem<BorrascaFood> food(String id,BorrascaFood.Kind kind){return ITEMS.register("borrasca_"+id,()->new BorrascaFood(kind));}
    public static final DeferredHolder<SoundEvent,SoundEvent> GRINDER=sound("grinder"),GRINDER_MUFFLED=sound("grinder_muffled"),MOTOR_STOP=sound("motor_stop"),TREE_CREAK=sound("tree_creak"),TOWN_WIND=sound("town_wind"),CHIME=sound("triple_chime"),STROKE=sound("stroke"),CARVE=sound("carve"),BREAKER=sound("breaker"),CHAIN=sound("chain"),MACHINE_WET=sound("machine_wet");
    /** 0.4.462: Biscuit's voice: the game's own wolf recordings under his own subtitles (tools/draw_borrasca_dog.py). */
    public static final DeferredHolder<SoundEvent,SoundEvent> DOG_BARK=sound("dog_bark"),DOG_WHINE=sound("dog_whine"),DOG_PANT=sound("dog_pant");
    private static DeferredHolder<SoundEvent,SoundEvent> sound(String id){return SOUNDS.register("borrasca."+id,()->id.equals("triple_chime")||id.equals("stroke")?SoundEvent.createFixedRangeEvent(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"borrasca."+id),256):SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"borrasca."+id)));}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);BES.register(bus);SOUNDS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);
        bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e)->e.put(DOG.get(),net.minecraft.world.entity.animal.Wolf.createAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE,32).build()));}
    private BorrascaRegistry(){}
}
