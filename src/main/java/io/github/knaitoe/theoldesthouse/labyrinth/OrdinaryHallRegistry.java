package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.LaidBlock;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/**
 * 0.4.390, the new ordinary halls of docs/HALLS_TRIALS_AND_TIME_DESIGN.md (OrdinaryHalls): their materials, the washing on the
 * laundry corridor's lines, and their fittings. Drawn by tools/draw_ordinary_hall_art.py.
 */
public final class OrdinaryHallRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static BlockBehaviour.Properties fixed(Block like){return BlockBehaviour.Properties.ofFullCopy(like).strength(-1,3600000).noLootTable();}
    private static final Map<String,DeferredBlock<Block>> MATERIALS=new LinkedHashMap<>();
    /** The laundry corridor: limewashed brick, its foot tarred against the wet, quarry tiles and a boarded ceiling. */
    public static final List<String> MATERIAL_NAMES=List.of("laundry_wall","laundry_wall_low","laundry_floor","laundry_ceiling",
        /* 0.4.391, the long bedroom hall: sprigged wallpaper over a panelled dado, boards with a runner down them, a plaster ceiling, and painted door frames. */
        "bedroom_wall","bedroom_dado","bedroom_floor","bedroom_runner","bedroom_ceiling","bedroom_trim",
        /* 0.4.391, the atrium: panelled plaster, a chequered floor, the balcony's boards, a coffered ceiling, stone steps and a skylight lit from above. */
        "atrium_wall","atrium_floor","atrium_deck","atrium_ceiling","atrium_step","atrium_skylight",
        /* 0.4.391, the cistern walk: wet dressed stone, the walk's flags, silted stone under the water, the columns and the vault. */
        "cistern_wall","cistern_floor","cistern_under","cistern_pillar","cistern_vault",
        /* 0.4.391, the library stacks: dark panelling, worn boards and a beamed ceiling. */
        "stacks_wall","stacks_floor","stacks_ceiling",
        /* 0.4.841: the day behind frosted glass (the quiet sunroom), which gives light; and a whole tread of the hall's boards, worn in the middle. */
        "daylight","stair_worn");
    private static Block like(String name){
        if(name.startsWith("cistern")||name.equals("atrium_step"))return Blocks.STONE_BRICKS;
        if(name.equals("stair_worn"))return Blocks.SPRUCE_PLANKS;
        if(name.endsWith("floor")||name.endsWith("deck")||name.endsWith("ceiling")||name.endsWith("trim")||name.equals("bedroom_dado")||name.equals("stacks_wall"))return name.equals("laundry_floor")||name.equals("atrium_floor")?Blocks.BRICKS:Blocks.SPRUCE_PLANKS;
        if(name.equals("bedroom_runner"))return Blocks.WHITE_WOOL;
        if(name.equals("atrium_skylight"))return Blocks.GLASS;
        return Blocks.BRICKS;
    }
    /** Those whose picture runs one way: the runner, the boards and the beams. */
    private static final Set<String> ONE_WAY=Set.of("bedroom_runner","bedroom_floor","stacks_floor","stacks_ceiling","atrium_deck","laundry_ceiling","stair_worn");
    static{for(String name:MATERIAL_NAMES)MATERIALS.put(name,BLOCKS.registerBlock("hall_"+name,p->ONE_WAY.contains(name)?new LaidBlock(p):new Block(p),name.equals("atrium_skylight")?fixed(like(name)).lightLevel(s->14):name.equals("daylight")?fixed(like(name)).lightLevel(s->15):fixed(like(name))));}
    public static Block material(String name){var block=MATERIALS.get(name);if(block==null)throw new IllegalArgumentException(name);return block.get();}
    public static boolean isMaterial(net.minecraft.world.level.block.state.BlockState state){for(var block:MATERIALS.values())if(state.is(block.get()))return true;return false;}
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<HallFurnitureBlock>> HALL_FURNITURE_TYPE=CODECS.register("hall_furniture",()->HallFurnitureBlock.CODEC);
    /** 0.4.824, House hands: the halls' own pieces (HallFurnitureBlock), drawn by tools/draw_hall_furniture.py. */
    public static final DeferredBlock<HallFurnitureBlock> HALL_FURNITURE=BLOCKS.registerBlock("hall_furniture",HallFurnitureBlock::new,fixed(Blocks.SPRUCE_PLANKS));
    /** 0.4.824, House hands: a linen cupboard's door, cut into a hall wall (CupboardDoorBlock). */
    public static final DeferredBlock<CupboardDoorBlock> CUPBOARD_DOOR=BLOCKS.registerBlock("cupboard_door",CupboardDoorBlock::new,fixed(Blocks.SPRUCE_DOOR).noOcclusion());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<HallSheetBlock>> SHEET_TYPE=CODECS.register("hall_sheet",()->HallSheetBlock.CODEC);
    /** Washing on a line (HallSheetBlock): no collision, light passes, it swings when walked through. */
    public static final DeferredBlock<HallSheetBlock> SHEET=BLOCKS.registerBlock("hall_sheet",HallSheetBlock::new,
        fixed(Blocks.WHITE_WOOL).noCollission().noOcclusion().sound(SoundType.WOOL).pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<OrdinaryHallBlock>> FITTING_TYPE=CODECS.register("hall_fitting",()->OrdinaryHallBlock.CODEC);
    public static final DeferredBlock<OrdinaryHallBlock> FITTING=BLOCKS.registerBlock("hall_fitting",OrdinaryHallBlock::new,fixed(Blocks.SPRUCE_PLANKS).noOcclusion());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<DoorCasingBlock>> CASING_TYPE=CODECS.register("door_casing",()->DoorCasingBlock.CODEC);
    /** 0.4.841: the casing round a door, let into the wall it stands in (DoorCasingBlock). */
    public static final DeferredBlock<DoorCasingBlock> CASING=BLOCKS.registerBlock("door_casing",DoorCasingBlock::new,fixed(Blocks.SPRUCE_PLANKS));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<HallwayFittingBlock>> PASSAGE_TYPE=CODECS.register("hallway_fitting",()->HallwayFittingBlock.CODEC);
    public static final DeferredBlock<HallwayFittingBlock> PASSAGE=BLOCKS.registerBlock("hallway_fitting",HallwayFittingBlock::new,fixed(Blocks.STONE).noOcclusion());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<HallFaceBlock>> FACE_TYPE=CODECS.register("hall_face",()->HallFaceBlock.CODEC);
    /** 0.4.391: painted doors, and 0.4.391 shelves of books, that say what they are when tried (HallFaceBlock). */
    public static final DeferredBlock<HallFaceBlock> FACE=BLOCKS.registerBlock("hall_face",HallFaceBlock::new,fixed(Blocks.SPRUCE_PLANKS));
    /** 0.4.391: the long bedroom hall's two doors that open (HallDoorBlock). */
    public static final DeferredBlock<HallDoorBlock> DOOR=BLOCKS.registerBlock("hall_door",HallDoorBlock::new,fixed(Blocks.SPRUCE_DOOR).noOcclusion());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<HallDripBlock>> DRIP_TYPE=CODECS.register("hall_cistern_drip",()->HallDripBlock.CODEC);
    /** 0.4.391: the cistern's vault where it drips (HallDripBlock). */
    public static final DeferredBlock<HallDripBlock> DRIP=BLOCKS.registerBlock("hall_cistern_drip",HallDripBlock::new,fixed(Blocks.STONE_BRICKS));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<DeliveryCageBlock>> CAGE_TYPE=CODECS.register("delivery_cage",()->DeliveryCageBlock.CODEC);
    /** 0.4.801: the Delivery Passage's roll cages (DeliveryCageBlock), pushed and pulled a block at a time. */
    public static final DeferredBlock<DeliveryCageBlock> CAGE=BLOCKS.registerBlock("delivery_cage",DeliveryCageBlock::new,fixed(Blocks.IRON_BARS).noOcclusion().sound(SoundType.CHAIN));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<DeliveryRugBlock>> RUG_TYPE=CODECS.register("delivery_rug",()->DeliveryRugBlock.CODEC);
    /** The Delivery Passage room's one rug (DeliveryRugBlock), four blocks by four. */
    public static final DeferredBlock<DeliveryRugBlock> RUG=BLOCKS.registerBlock("delivery_rug",DeliveryRugBlock::new,fixed(Blocks.BROWN_CARPET).noOcclusion().sound(SoundType.WOOL));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<SoftCarpetBlock>> CARPET_TYPE=CODECS.register("soft_carpet",()->SoftCarpetBlock.CODEC);
    /** 0.4.802: the Soft Landing's carpet (SoftCarpetBlock), over joists and over nothing. */
    public static final DeferredBlock<SoftCarpetBlock> CARPET=BLOCKS.registerBlock("soft_carpet",SoftCarpetBlock::new,fixed(Blocks.BROWN_CARPET).noOcclusion().sound(SoundType.WOOL));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LathCeilingBlock>> LATH_TYPE=CODECS.register("lath_ceiling",()->LathCeilingBlock.CODEC);
    /** 0.4.803: the Room Above's ceiling of lath and plaster (LathCeilingBlock), knocked on from below and cracked from above. */
    public static final DeferredBlock<LathCeilingBlock> LATH=BLOCKS.registerBlock("lath_ceiling",LathCeilingBlock::new,fixed(Blocks.MUD_BRICKS).sound(SoundType.WOOD));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<FireDoorBlock>> FIRE_DOOR_TYPE=CODECS.register("fire_door",()->FireDoorBlock.CODEC);
    /** 0.4.804: the closing fire doors (FireDoorBlock), heavy double doors on closers. */
    public static final DeferredBlock<FireDoorBlock> FIRE_DOOR=BLOCKS.registerBlock("fire_door",FireDoorBlock::new,fixed(Blocks.IRON_BLOCK).noOcclusion().sound(SoundType.METAL));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<WedgeStoreBlock>> WEDGE_STORE_TYPE=CODECS.register("wedge_store",()->WedgeStoreBlock.CODEC);
    /** 0.4.804: what stands in the fire doors' bays to hold a door with (WedgeStoreBlock). */
    public static final DeferredBlock<WedgeStoreBlock> WEDGE_STORE=BLOCKS.registerBlock("wedge_store",WedgeStoreBlock::new,fixed(Blocks.SPRUCE_PLANKS).noOcclusion());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<RepairBlock>> REPAIR_TYPE=CODECS.register("repair_fitting",()->RepairBlock.CODEC);
    /** 0.4.807: the Repair Visit's row house fittings (RepairBlock): the basin, the wallpaper, the ceiling, the water, the valve and the main. */
    public static final DeferredBlock<RepairBlock> REPAIR=BLOCKS.registerBlock("repair_fitting",RepairBlock::new,fixed(Blocks.SPRUCE_PLANKS).noOcclusion());
    /**
     * 0.4.807: the row house's own materials (repair_&lt;name&gt;, drawn by tools/draw_repair_visit.py, each in several variants): the front
     * room's trellis paper, the bedrooms' sprig paper, the kitchen's paper, the bathroom's tiles, the plaster ceilings, the boards and the
     * kitchen's linoleum (their undersides seen from the crawl space), the bedrooms', bathroom's and landing's floors (each its carpet or
     * linoleum on top and the ceiling below underneath), the brick, the yard's flags, the crawl space's clay, and across the yards the
     * neighbors' walls, their lit windows, their roofs and the night.
     */
    public static final List<String> REPAIR_MATERIAL_NAMES=List.of("paper","bedroom_paper","bedroom_foot","kitchen_paper","bath_tile","plaster","boards","lino",
        "bedroom_floor","bath_floor","landing_floor","brick","flags","crawl_earth","far_wall","far_window","far_roof","night");
    private static final Map<String,DeferredBlock<Block>> REPAIR_MATERIALS=new LinkedHashMap<>();
    private static Block repairLike(String name){
        return switch(name){
            case "boards","lino","bath_floor"->Blocks.SPRUCE_PLANKS;
            case "bedroom_floor","landing_floor"->Blocks.WHITE_WOOL;
            case "brick","far_wall","far_window"->Blocks.BRICKS;
            case "flags","far_roof","night"->Blocks.STONE;
            case "crawl_earth"->Blocks.PACKED_MUD;
            default->Blocks.WHITE_CONCRETE;
        };
    }
    static{for(String name:REPAIR_MATERIAL_NAMES)REPAIR_MATERIALS.put(name,BLOCKS.registerSimpleBlock("repair_"+name,fixed(repairLike(name))));}
    public static Block repairMaterial(String name){var block=REPAIR_MATERIALS.get(name);if(block==null)throw new IllegalArgumentException(name);return block.get();}
    /** The row house's stair, carpeted with brass rods, dry and wet. */
    public static final DeferredBlock<StairBlock> REPAIR_TREADS=BLOCKS.registerBlock("repair_treads",p->new StairBlock(Blocks.SPRUCE_PLANKS.defaultBlockState(),p),fixed(Blocks.SPRUCE_STAIRS));
    public static final DeferredBlock<StairBlock> REPAIR_TREADS_WET=BLOCKS.registerBlock("repair_treads_wet",p->new StairBlock(Blocks.SPRUCE_PLANKS.defaultBlockState(),p),fixed(Blocks.SPRUCE_STAIRS));
    /** The row house's doors: painted four-panel doors inside, the back door, the yard gate and the outside toilet's door. */
    public static final DeferredBlock<DoorBlock> REPAIR_DOOR=BLOCKS.registerBlock("repair_door",p->new DoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType.OAK,p),fixed(Blocks.OAK_DOOR));
    public static final DeferredBlock<DoorBlock> REPAIR_BACK_DOOR=BLOCKS.registerBlock("repair_back_door",p->new DoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType.OAK,p),fixed(Blocks.OAK_DOOR));
    public static final DeferredBlock<DoorBlock> REPAIR_GATE=BLOCKS.registerBlock("repair_gate",p->new DoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType.SPRUCE,p),fixed(Blocks.SPRUCE_DOOR));
    public static final DeferredBlock<DoorBlock> REPAIR_PRIVY_DOOR=BLOCKS.registerBlock("repair_privy_door",p->new DoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType.SPRUCE,p),fixed(Blocks.SPRUCE_DOOR));
    /** The coal hole's round iron plate in the yard, lifted like a hatch. */
    public static final DeferredBlock<TrapDoorBlock> REPAIR_COAL_PLATE=BLOCKS.registerBlock("repair_coal_plate",p->new TrapDoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType.COPPER,p),fixed(Blocks.IRON_TRAPDOOR));
    /** The lights: a pendant shade under a ceiling, a bulkhead on the yard side of the back wall, the front step's grating seen from under the house. */
    public static final DeferredBlock<Block> REPAIR_LAMP=BLOCKS.registerSimpleBlock("repair_lamp",fixed(Blocks.GLASS).noCollission().noOcclusion().lightLevel(s->10));
    public static final DeferredBlock<Block> REPAIR_YARD_LIGHT=BLOCKS.registerSimpleBlock("repair_yard_light",fixed(Blocks.GLASS).noCollission().noOcclusion().lightLevel(s->12));
    public static final DeferredBlock<Block> REPAIR_GRATING=BLOCKS.registerSimpleBlock("repair_grating",fixed(Blocks.IRON_BLOCK).lightLevel(s->6));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<CollectionBlock>> COLLECTION_TYPE=CODECS.register("collection_fitting",()->CollectionBlock.CODEC);
    /** 0.4.809: the Night Collection's street things (CollectionBlock): the bins, what is put out by the porches, the porch lights, the windows, the truck's panels. */
    public static final DeferredBlock<CollectionBlock> COLLECTION=BLOCKS.registerBlock("collection_fitting",CollectionBlock::new,fixed(Blocks.SMOOTH_STONE).noOcclusion().lightLevel(CollectionBlock::light));
    private static final Map<String,DeferredBlock<Block>> COLLECTION_MATERIALS=new LinkedHashMap<>();
    /**
     * The Night Collection's street, each drawn in variants its block state picks by position (tools/draw_night_collection.py): the
     * fronts' red brick, yellow stock brick, painted render and pebble-dash; the sills' and lintels' stone; slate and clay-tile roofs; the
     * road's tarmac, its no-waiting line by the curb and a gully; the pavement's flags and the granite curb; the gardens' tiled paths and porches;
     * the alley's setts; the railway arch's sooty brick, the dark under it and the see-through fade into that dark; the corner shop's
     * roller shutter; the embankment's scrub and the gardens' privet; the bridge's parapet and the ballast and rails on it.
     */
    public static final List<String> COLLECTION_MATERIAL_NAMES=List.of("brick_red","brick_stock","render","pebbledash","stone_band","slate",
        "roof_tile","tarmac","tarmac_line","gully","paving","kerb","path_tiles","porch_tiles","alley_setts","arch_brick","arch_dark","arch_fade","shutter",
        "scrub","privet","parapet","ballast");
    private static BlockBehaviour.Properties collectionLike(String name){
        return switch(name){
            case "brick_red","brick_stock","arch_brick","parapet"->fixed(Blocks.BRICKS);
            case "slate","roof_tile"->fixed(Blocks.DEEPSLATE_TILES);
            case "path_tiles","porch_tiles"->fixed(Blocks.TERRACOTTA);
            case "alley_setts"->fixed(Blocks.COBBLESTONE);
            case "ballast"->fixed(Blocks.GRAVEL);
            case "shutter"->fixed(Blocks.IRON_BLOCK);
            case "arch_fade"->fixed(Blocks.BLACK_STAINED_GLASS).noOcclusion();
            case "scrub","privet"->fixed(Blocks.OAK_LEAVES).noOcclusion();
            default->fixed(Blocks.STONE);
        };
    }
    static{for(String name:COLLECTION_MATERIAL_NAMES)COLLECTION_MATERIALS.put(name,BLOCKS.registerSimpleBlock("collection_"+name,collectionLike(name)));}
    public static Block collectionMaterial(String name){var block=COLLECTION_MATERIALS.get(name);if(block==null)throw new IllegalArgumentException(name);return block.get();}
    /** The houses' roofs pitched to a ridge: slate and clay tile, stairs and slabs. */
    public static final DeferredBlock<StairBlock> SLATE_STAIRS=BLOCKS.registerBlock("collection_slate_stairs",p->new StairBlock(Blocks.DEEPSLATE_TILES.defaultBlockState(),p),fixed(Blocks.DEEPSLATE_TILE_STAIRS));
    public static final DeferredBlock<StairBlock> ROOF_TILE_STAIRS=BLOCKS.registerBlock("collection_roof_tile_stairs",p->new StairBlock(Blocks.DEEPSLATE_TILES.defaultBlockState(),p),fixed(Blocks.DEEPSLATE_TILE_STAIRS));
    public static final DeferredBlock<SlabBlock> SLATE_SLAB=BLOCKS.register("collection_slate_slab",()->new SlabBlock(fixed(Blocks.DEEPSLATE_TILE_SLAB)));
    public static final DeferredBlock<SlabBlock> ROOF_TILE_SLAB=BLOCKS.register("collection_roof_tile_slab",()->new SlabBlock(fixed(Blocks.DEEPSLATE_TILE_SLAB)));
    /** A painted timber garden gate, in place of the oak gate (CollectionSite.gate takes any fence gate). */
    public static final DeferredBlock<FenceGateBlock> GARDEN_GATE=BLOCKS.register("collection_garden_gate",()->new FenceGateBlock(net.minecraft.world.level.block.state.properties.WoodType.OAK,fixed(Blocks.OAK_FENCE_GATE).noOcclusion()));
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    /** 0.4.804: a fire extinguisher and a stacking chair from the bays, each able to hold a fire door open (FireDoors). */
    public static final DeferredItem<net.minecraft.world.item.Item> EXTINGUISHER=ITEMS.registerSimpleItem("fire_extinguisher",new net.minecraft.world.item.Item.Properties().stacksTo(1));
    public static final DeferredItem<net.minecraft.world.item.Item> CHAIR=ITEMS.registerSimpleItem("stacking_chair",new net.minecraft.world.item.Item.Properties().stacksTo(1));
    /** 0.4.809: what the reader is left holding after a pull at a panel (NightCollection.pull): things of their own that do not place, equip or leash. */
    public static final DeferredItem<net.minecraft.world.item.Item> SLIPPER=ITEMS.registerSimpleItem("collection_slipper",new net.minecraft.world.item.Item.Properties().stacksTo(1));
    public static final DeferredItem<net.minecraft.world.item.Item> LEAD=ITEMS.registerSimpleItem("collection_lead",new net.minecraft.world.item.Item.Properties().stacksTo(1));
    public static final DeferredItem<net.minecraft.world.item.Item> MUG=ITEMS.registerSimpleItem("collection_mug",new net.minecraft.world.item.Item.Properties().stacksTo(1));
    public static final DeferredItem<net.minecraft.world.item.Item> MITTEN=ITEMS.registerSimpleItem("collection_mitten",new net.minecraft.world.item.Item.Properties().stacksTo(1));
    public static final DeferredItem<net.minecraft.world.item.Item> COLLAR=ITEMS.registerSimpleItem("collection_collar",new net.minecraft.world.item.Item.Properties().stacksTo(1));
    /** 0.4.807: the Repair Visit's tea towel and broom (RepairVisit.towel, RepairVisit.broom), which stay in the house. */
    public static final DeferredItem<net.minecraft.world.item.Item> TEA_TOWEL=ITEMS.registerSimpleItem("repair_tea_towel",new net.minecraft.world.item.Item.Properties().stacksTo(1));
    public static final DeferredItem<net.minecraft.world.item.Item> BROOM=ITEMS.registerSimpleItem("repair_broom",new net.minecraft.world.item.Item.Properties().stacksTo(1));
    private OrdinaryHallRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);ITEMS.register(bus);}
}
