package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/**
 * He Did It (HeDidIt, docs/HE_DID_IT_0_4_819.md): the family house's fittings, and The Drawing as it hangs on a reader's wall at home
 * (TheDrawing), both drawn by tools/draw_he_did_it.py. The Drawing and Bed by Eight themselves are artifacts (ArtifactRegistry).
 */
public final class HeDidItRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE,TheOldestHouse.MOD_ID);
    private static BlockBehaviour.Properties fixed(Block like){return BlockBehaviour.Properties.ofFullCopy(like).strength(-1,3600000).noLootTable();}
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<HeDidItBlock>> FITTING_TYPE=CODECS.register("he_did_it_fitting",()->HeDidItBlock.CODEC);
    public static final DeferredBlock<HeDidItBlock> FITTING=BLOCKS.registerBlock("he_did_it_fitting",HeDidItBlock::new,fixed(Blocks.SPRUCE_PLANKS).noOcclusion().lightLevel(HeDidItBlock::light));
    private static final java.util.Map<String,DeferredBlock<Block>> MATERIALS=new java.util.LinkedHashMap<>();
    /**
     * The house's own shell (tools/draw_he_did_it.py), each block hdi_&lt;name&gt;, each with two to four faces the game picks among by
     * position. Inside: the hall and landing paper, its picture-rail top course and skirting course; the living room's paper and
     * skirting; Bea's starry paper and skirting; the kitchen's tiles, their top row and the painted wall above; the bathroom's small
     * tiles, their border course and the painted wall above; the swirled plaster ceilings; the hall's boards, the landing's carpet, the
     * living room's patterned carpet, Bea's painted boards, the kitchen's vinyl, the bathroom's vinyl; the cellar's whitewashed brick,
     * concrete floor and joisted ceiling. Outside: the house's brick, its roof tiles and the front step's red tiles.
     */
    public static final java.util.List<String> MATERIAL_NAMES=java.util.List.of("hall_paper","hall_rail","hall_skirting","sitting_paper","sitting_skirting",
        "bedroom_paper","bedroom_skirting","kitchen_tile","kitchen_tile_top","kitchen_paint","bath_tile","bath_border","bath_paint","ceiling",
        "hall_boards","landing_carpet","sitting_carpet","bedroom_boards","kitchen_lino","bathroom_vinyl","cellar_brick","cellar_floor","cellar_joists",
        "house_brick","roof_tiles","front_step");
    static{for(String name:MATERIAL_NAMES)MATERIALS.put(name,BLOCKS.registerSimpleBlock("hdi_"+name,fixed(switch(name){
        case "hall_boards","bedroom_boards","cellar_joists"->Blocks.SPRUCE_PLANKS;case "landing_carpet","sitting_carpet"->Blocks.GREEN_WOOL;
        case "house_brick","roof_tiles","front_step"->Blocks.BRICKS;case "cellar_brick","cellar_floor"->Blocks.STONE;
        case "kitchen_tile","kitchen_tile_top","bath_tile","bath_border"->Blocks.WHITE_GLAZED_TERRACOTTA;default->Blocks.WHITE_CONCRETE;})));}
    public static Block material(String name){var block=MATERIALS.get(name);if(block==null)throw new IllegalArgumentException(name);return block.get();}
    /** The carpeted stairs up; the cellar's painted concrete steps; the roof's tile stairs and slab; the red-tiled front steps. */
    public static final DeferredBlock<StairBlock> STAIRS=BLOCKS.registerBlock("hdi_stairs",p->new StairBlock(Blocks.SPRUCE_PLANKS.defaultBlockState(),p),fixed(Blocks.SPRUCE_STAIRS));
    public static final DeferredBlock<StairBlock> CELLAR_STEPS=BLOCKS.registerBlock("hdi_cellar_steps",p->new StairBlock(Blocks.STONE.defaultBlockState(),p),fixed(Blocks.STONE_BRICK_STAIRS));
    public static final DeferredBlock<StairBlock> ROOF_STAIRS=BLOCKS.registerBlock("hdi_roof_stairs",p->new StairBlock(Blocks.BRICKS.defaultBlockState(),p),fixed(Blocks.BRICK_STAIRS));
    public static final DeferredBlock<SlabBlock> ROOF_SLAB=BLOCKS.registerBlock("hdi_roof_slab",SlabBlock::new,fixed(Blocks.BRICK_SLAB));
    public static final DeferredBlock<StairBlock> FRONT_STEPS=BLOCKS.registerBlock("hdi_front_steps",p->new StairBlock(Blocks.BRICKS.defaultBlockState(),p),fixed(Blocks.BRICK_STAIRS));
    /** The house's doors: four-panel, painted white, a brass bolt high on the side each faces (the hall's). */
    public static final DeferredBlock<DoorBlock> DOOR=BLOCKS.register("hdi_door",()->new DoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType.OAK,fixed(Blocks.SPRUCE_DOOR).noOcclusion()));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<TheDrawing.Hung>> DRAWING_TYPE=CODECS.register("he_did_it_drawing",()->TheDrawing.Hung.CODEC);
    /** The Drawing on a wall: taken down by hand like a painting, never dropped as loot of its own (TheDrawing.Hung keeps the sheet). */
    public static final DeferredBlock<TheDrawing.Hung> DRAWING=BLOCKS.registerBlock("he_did_it_drawing",TheDrawing.Hung::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(.2F).noCollission().noOcclusion().noLootTable());
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<TheDrawing.Sheet>> DRAWING_ENTITY=ENTITIES.register("he_did_it_drawing",
        ()->BlockEntityType.Builder.of(TheDrawing.Sheet::new,DRAWING.get()).build(null));
    private HeDidItRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);ENTITIES.register(bus);}
}
