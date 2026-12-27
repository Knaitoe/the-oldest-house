package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/** The quiet rooms have no story source, reward or inferred reader categories. */
public final class HouseReadRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.entity.EntityType<?>> ENTITIES=DeferredRegister.create(Registries.ENTITY_TYPE,TheOldestHouse.MOD_ID);
    public static final DeferredHolder<net.minecraft.world.entity.EntityType<?>,net.minecraft.world.entity.EntityType<RoutineEchoDisplay>> ROUTINE_ECHO=ENTITIES.register("routine_echo",()->net.minecraft.world.entity.EntityType.Builder.<RoutineEchoDisplay>of(RoutineEchoDisplay::new,net.minecraft.world.entity.MobCategory.MISC).sized(.25f,.25f).clientTrackingRange(8).updateInterval(20).build("routine_echo"));
    private static BlockBehaviour.Properties wood(){return BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(-1,3600000).noLootTable();}
    public static final DeferredBlock<Block> WALLPAPER=BLOCKS.registerBlock("read_wallpaper",Block::new,wood());
    public static final DeferredBlock<Block> CLAPBOARD=BLOCKS.registerBlock("read_clapboard",Block::new,wood());
    public static final DeferredBlock<Block> LINOLEUM=BLOCKS.registerBlock("read_linoleum",Block::new,wood());
    // 0.4.769 (the owner: "This needs to be turned into an actual rug."): the kitchen's rug, laid in the linoleum (tools/house_read_rug_art.py).
    public static final DeferredBlock<HouseReadRug> KITCHEN_RUG=BLOCKS.registerBlock("read_kitchen_rug",HouseReadRug::new,wood());
    public static final DeferredBlock<Block> PANELS=BLOCKS.registerBlock("read_panels",Block::new,wood());
    public static final DeferredBlock<Block> TILE=BLOCKS.registerBlock("read_tile",Block::new,wood());
    public static final DeferredBlock<Block> PAVILION=BLOCKS.registerBlock("read_pavilion",Block::new,wood());
    public static final DeferredBlock<HouseReadPropBlock> FITTING=BLOCKS.registerBlock("read_fitting",HouseReadPropBlock::new,wood().noOcclusion().dynamicShape().lightLevel(HouseReadPropBlock::light));
    public static final DeferredBlock<DoorBlock> SCREEN=BLOCKS.register("read_screen_door",()->new DoorBlock(BlockSetType.OAK,wood().noOcclusion()){});
    // 0.4.160: the quiet rooms' own materials (tools/house_read_materials_art.py), on vanilla templates so they connect and turn.
    private static DeferredBlock<Block> cube(String id){return BLOCKS.registerBlock(id,Block::new,wood());}
    /** 0.4.842: a sky painted on a block, to stand behind a window. No pane joins it: a second one had stood there, edge on, behind the first. */
    private static DeferredBlock<Block> sky(String id){
        return BLOCKS.registerBlock(id,p->new Block(p){
            @Override protected net.minecraft.world.phys.shapes.VoxelShape getBlockSupportShape(net.minecraft.world.level.block.state.BlockState s,net.minecraft.world.level.BlockGetter l,net.minecraft.core.BlockPos at){return net.minecraft.world.phys.shapes.Shapes.empty();}
        },wood());
    }
    public static final DeferredBlock<Block> CARPET=cube("read_carpet"),CEILING_TILE=cube("read_ceiling_tile"),CEILING=cube("read_ceiling"),COUNTER=cube("read_counter"),
        ASPHALT=cube("read_asphalt"),ASPHALT_LINE=cube("read_asphalt_line"),LOT_WALL=cube("read_lot_wall"),OVERCAST=sky("read_overcast"),PORCH_BOARDS=cube("read_porch_boards"),
        SHINGLES=cube("read_shingles"),TRIM=cube("read_trim"),FLOORBOARDS=cube("read_floorboards"),WAINSCOT=cube("read_wainscot"),NIGHT=sky("read_night"),
        // 0.4.168: the kitchen window's four o'clock sky.
        AFTERNOON=sky("read_afternoon");
    public static final DeferredBlock<RotatedPillarBlock> POST=BLOCKS.registerBlock("read_post",RotatedPillarBlock::new,wood()),DOCK_POST=BLOCKS.registerBlock("read_dock_post",RotatedPillarBlock::new,wood());
    public static final DeferredBlock<SlabBlock> PORCH_SLAB=BLOCKS.registerBlock("read_porch_board_slab",SlabBlock::new,wood()),SHINGLE_SLAB=BLOCKS.registerBlock("read_shingle_slab",SlabBlock::new,wood()),SHAKE_SLAB=BLOCKS.registerBlock("read_shake_slab",SlabBlock::new,wood());
    public static final DeferredBlock<StairBlock> PORCH_STEP=BLOCKS.register("read_porch_step",()->new StairBlock(PORCH_BOARDS.get().defaultBlockState(),wood())),SHINGLE_STAIRS=BLOCKS.register("read_shingle_stairs",()->new StairBlock(SHINGLES.get().defaultBlockState(),wood())),
        DOCK_STEP=BLOCKS.register("read_dock_step",()->new StairBlock(PAVILION.get().defaultBlockState(),wood()));
    public static final DeferredBlock<FenceBlock> RAIL=BLOCKS.registerBlock("read_rail",FenceBlock::new,wood()),PICKET=BLOCKS.registerBlock("read_picket",FenceBlock::new,wood()),DOCK_RAIL=BLOCKS.registerBlock("read_dock_rail",FenceBlock::new,wood());
    public static final DeferredBlock<FenceGateBlock> GATE=BLOCKS.register("read_gate",()->new FenceGateBlock(net.minecraft.world.level.block.state.properties.WoodType.OAK,wood().noOcclusion()));
    public static final DeferredBlock<IronBarsBlock> WINDOW=BLOCKS.register("read_window",()->new IronBarsBlock(wood().noOcclusion().sound(net.minecraft.world.level.block.SoundType.GLASS)){}),LATTICE=BLOCKS.register("read_lattice",()->new IronBarsBlock(wood().noOcclusion()){});
    public static final DeferredBlock<DoorBlock> PANEL_DOOR=BLOCKS.register("read_panel_door",()->new DoorBlock(BlockSetType.OAK,wood().noOcclusion()){}),OFFICE_DOOR=BLOCKS.register("read_office_door",()->new DoorBlock(BlockSetType.OAK,wood().noOcclusion()){}),
        BOATHOUSE_DOOR=BLOCKS.register("read_boathouse_door",()->new DoorBlock(BlockSetType.SPRUCE,wood().noOcclusion()){});
    public static final DeferredBlock<ChainBlock> ROPE=BLOCKS.register("read_rope",()->new ChainBlock(wood().noOcclusion().sound(net.minecraft.world.level.block.SoundType.WOOL)){});
    /** 0.4.842: what stands and hangs in the bathroom and in the boat shelter, the shelter's wet boards and roof, the bathroom's floor, and the porch's house wall, papered inside. */
    public static final DeferredBlock<HouseReadBathBlock> BATH=BLOCKS.registerBlock("read_bath_fitting",HouseReadBathBlock::new,wood().noOcclusion());
    public static final DeferredBlock<HouseReadDeckBlock> DECK=BLOCKS.registerBlock("read_deck_fitting",HouseReadDeckBlock::new,wood().noOcclusion().lightLevel(HouseReadDeckBlock::light));
    public static final DeferredBlock<Block> WET_PAVILION=cube("read_pavilion_wet"),BATH_TILE=cube("read_bath_tile");
    public static final DeferredBlock<SlabBlock> ROOF_SLAB=BLOCKS.registerBlock("read_roof_slab",SlabBlock::new,wood());
    public static final DeferredBlock<LinedWallBlock> LINED=BLOCKS.registerBlock("read_lined",LinedWallBlock::new,wood());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<HouseReadBathBlock>> BATH_TYPE=CODECS.register("read_bath_fitting",()->HouseReadBathBlock.CODEC);
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<HouseReadDeckBlock>> DECK_TYPE=CODECS.register("read_deck_fitting",()->HouseReadDeckBlock.CODEC);
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<HouseReadPropBlock>> FITTING_TYPE=CODECS.register("read_fitting",()->HouseReadPropBlock.CODEC);
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<HouseReadRug>> RUG_TYPE=CODECS.register("read_kitchen_rug",()->HouseReadRug.CODEC);
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<HouseReadPropBlock.Fitting>> FITTING_ENTITY=BES.register("read_fitting",()->BlockEntityType.Builder.of(HouseReadPropBlock.Fitting::new,FITTING.get()).build(null));
    /** Every garment by its wardrobe id (0.4.169); the first six keep their own fields. */
    public static final java.util.Map<String,DeferredItem<Garment>> GARMENTS=new java.util.LinkedHashMap<>();
    public static final DeferredItem<Garment> WOOL=garment("wool",EquipmentSlot.CHEST),TRENCH=garment("trench",EquipmentSlot.CHEST),BARN=garment("barn",EquipmentSlot.CHEST),WOOL_BOOTS=garment("wool_boots",EquipmentSlot.FEET),TRENCH_BOOTS=garment("trench_boots",EquipmentSlot.FEET),BARN_BOOTS=garment("barn_boots",EquipmentSlot.FEET);
    static{for(var g:HouseReadWardrobe.ALL)if(!GARMENTS.containsKey(g.id()))garment(g.id(),g.slot());}
    public static final DeferredHolder<SoundEvent,SoundEvent> RAIN=sound("rain"),RADIATOR=sound("radiator"),WHISTLE=sound("whistle"),NEWS=sound("news"),DISHES=sound("dishes"),ICE=sound("ice"),STEP=sound("step");
    public static final DeferredHolder<SoundEvent,SoundEvent> BELL=sound("bell"),HISS=sound("hiss"),GLUG=sound("glug"),TAP=sound("tap"),CLOCK=sound("clock"),START=sound("start"),SONG=sound("song");
    public static final java.util.List<DeferredHolder<SoundEvent,SoundEvent>> MUSIC=java.util.stream.IntStream.range(0,9).mapToObj(i->sound("song_"+i)).toList();
    /** 0.4.782: Further Down's hall, all Foley and nobody's voice (tools/generate_further_down_audio.py). */
    public static final DeferredHolder<SoundEvent,SoundEvent> SMALL_KNOCK=sound("small_knock"),SCRATCH=sound("scratch"),WATER_RISE=sound("water_rise"),TAP_OFF=sound("tap_off"),DRIP=sound("drip"),HEAVY_STEPS=sound("heavy_steps"),HIT=sound("hit"),BALL_ROLL=sound("ball_roll"),TV_OFF=sound("tv_off"),DOOR_CHAIN=sound("door_chain"),SLAM=sound("slam"),DOOR_CREAK=sound("door_creak"),TV_STATIC=sound("tv_static"),MANY_HANDS=sound("many_hands");
    public static java.util.List<DeferredHolder<SoundEvent,SoundEvent>> sounds(){var all=new java.util.ArrayList<>(java.util.List.of(RAIN,RADIATOR,WHISTLE,NEWS,DISHES,ICE,STEP,BELL,HISS,GLUG,TAP,CLOCK,START,SONG,SMALL_KNOCK,SCRATCH,WATER_RISE,TAP_OFF,DRIP,HEAVY_STEPS,HIT,BALL_ROLL,TV_OFF,DOOR_CHAIN,SLAM,DOOR_CREAK,TV_STATIC,MANY_HANDS));all.addAll(MUSIC);return all;}
    public static final DeferredItem<HouseReadBorrowedItem> PAPER=borrowed("paper"),MAGAZINE=borrowed("magazine"),GLASSES=borrowed("glasses"),PHONE=borrowed("phone"),CONE=borrowed("cone"),
        // 0.4.168: a crayon from the kitchen tin, its colour carried as a dye.
        CRAYON=borrowed("crayon"),
        // 0.4.769: the porch dog's ball, picked up off the grass and thrown for it (HouseReadPorch).
        BALL=borrowed("ball");
    public static final java.util.List<DeferredItem<Item>> ROUTINES=java.util.stream.IntStream.range(0,16).mapToObj(i->ITEMS.registerSimpleItem("read_routine_"+i,new Item.Properties().stacksTo(1))).toList();
    public static final DeferredItem<Item> BOTTLE=ITEMS.registerSimpleItem("read_bottle",new Item.Properties().stacksTo(1));
    private static DeferredItem<HouseReadBorrowedItem> borrowed(String id){return ITEMS.register("read_"+id,()->new HouseReadBorrowedItem(new Item.Properties().stacksTo(1),id));}
    private static DeferredHolder<SoundEvent,SoundEvent> sound(String id){return SOUNDS.register("house_read."+id,()->SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"house_read."+id)));}
    private static DeferredItem<Garment> garment(String id,EquipmentSlot slot){var item=ITEMS.register("read_"+id,()->new Garment(new Item.Properties().stacksTo(1),slot,id));GARMENTS.put(id,item);return item;}
    public static final class Garment extends Item implements Equipable {
        private final EquipmentSlot slot;public final String cloth;
        Garment(Properties p,EquipmentSlot slot,String cloth){super(p);this.slot=slot;this.cloth=cloth;}
        @Override public EquipmentSlot getEquipmentSlot(){return slot;}
        /** 0.4.169: each garment's own past, under its name. */
        @Override public void appendHoverText(net.minecraft.world.item.ItemStack stack,TooltipContext context,java.util.List<net.minecraft.network.chat.Component> lines,net.minecraft.world.item.TooltipFlag flag){
            var g=HouseReadWardrobe.byId(cloth);if(g!=null)lines.add(net.minecraft.network.chat.Component.literal(g.history()).withStyle(net.minecraft.ChatFormatting.GRAY,net.minecraft.ChatFormatting.ITALIC));
        }
    }
    private HouseReadRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);BES.register(bus);ITEMS.register(bus);SOUNDS.register(bus);ENTITIES.register(bus);}
}
