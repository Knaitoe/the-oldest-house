package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/**
 * 0.4.253, After the People Lights Have Gone Off (docs/PEOPLE_LIGHTS_0_4_253.md): the house Stan built. The foyer's large tiles, the
 * kitchen's smaller ones, the living room's boards, the hall runner, the study carpet, the plaster and the high-gloss trim, the siding
 * and the shingles, the garage's concrete and the driveway; the one fitting block; the things a visitor may carry (Mark's work case,
 * the spare chair); and the sounds of Kelly's chair on each floor. Drawn by tools/draw_people_lights_art.py, the sounds by
 * tools/generate_people_lights_audio.py.
 * <p>0.4.817 (docs/PEOPLE_LIGHTS_0_4_817.md, the reader is Mark): the unfinished house's plywood and sawdust, the prologue's and the
 * nights' sounds (a drop and its splash, the squirrel, the lighter in the bucket, drops and a giggle, the brass tongue, the crash, the
 * deer), the rolled runner as a third carried thing, and the spare wheelchair the reader rides ({@link PeopleLightsChair}).
 */
public final class PeopleLightsRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES=DeferredRegister.create(Registries.ENTITY_TYPE,TheOldestHouse.MOD_ID);
    private static BlockBehaviour.Properties fixed(Block like){return BlockBehaviour.Properties.ofFullCopy(like).strength(-1,3600000).noLootTable();}
    private static final Map<String,DeferredBlock<Block>> MATERIALS=new LinkedHashMap<>();
    /** The review's art pass adds the poured foundation, the corner boards, the fascia and the soffit, the ceilings, the two-faced floors
     *  between storeys (carpet or boards over a ceiling), Mark's hex mosaic and Kelly's octagon-and-dot floors, the wall tile and its
     *  bullnose course, the plaster with its baseboard, the garage's raw drywall and its open joists. Each draws several variants that
     *  the block state picks among by position (tools/draw_people_lights_art.py). */
    public static final List<String> MATERIAL_NAMES=List.of("tile_large","tile_small","boards","carpet","plaster","trim","siding","shingle","concrete","drive","plywood","sawdust",
        "foundation","corner","fascia","soffit","ceiling","floor_carpet","floor_boards","bath_floor","bath_tile_b","wall_tile","wall_tile_cap","plaster_base","drywall_raw","joists");
    static{for(String name:MATERIAL_NAMES)MATERIALS.put(name,BLOCKS.registerSimpleBlock("people_"+name,fixed(name.equals("boards")||name.equals("siding")||name.equals("plywood")||name.equals("floor_boards")||name.equals("corner")||name.equals("fascia")||name.equals("joists")?Blocks.OAK_PLANKS:name.equals("carpet")||name.equals("floor_carpet")?Blocks.WHITE_WOOL:name.equals("sawdust")?Blocks.SAND:Blocks.STONE)));}
    public static Block material(String name){var block=MATERIALS.get(name);if(block==null)throw new IllegalArgumentException(name);return block.get();}
    /** The review's art pass: the shingle roof's stairs and slab, so the roof can be pitched; their pictures are the shingle's variants. */
    public static final DeferredBlock<StairBlock> SHINGLE_STAIRS=BLOCKS.register("people_shingle_stairs",()->new StairBlock(MATERIALS.get("shingle").get().defaultBlockState(),fixed(Blocks.SPRUCE_STAIRS)));
    public static final DeferredBlock<SlabBlock> SHINGLE_SLAB=BLOCKS.registerBlock("people_shingle_slab",SlabBlock::new,fixed(Blocks.SPRUCE_SLAB));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<PeopleLightsBlock>> FITTING_TYPE=CODECS.register("people_fitting",()->PeopleLightsBlock.CODEC);
    public static final DeferredBlock<PeopleLightsBlock> FITTING=BLOCKS.registerBlock("people_fitting",PeopleLightsBlock::new,fixed(Blocks.OAK_PLANKS).noOcclusion().lightLevel(PeopleLightsBlock::light));
    /** What a visitor carries for the household: Mark's work case (custom model data 1), the spare chair (2) or the rolled runner (3). */
    public static final DeferredItem<Item> CARRIED=ITEMS.registerSimpleItem("people_carried",new Item.Properties().stacksTo(1));
    private static DeferredHolder<SoundEvent,SoundEvent> sound(String id){return SOUNDS.register(id,()->SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,id)));}
    /** Kelly's chair: on the foyer's large tiles, the living room's boards, the kitchen's small tiles, the hall runner. */
    public static final DeferredHolder<SoundEvent,SoundEvent> WHEELS_TILE=sound("people.wheels_tile"),WHEELS_WOOD=sound("people.wheels_wood"),
        WHEELS_KITCHEN=sound("people.wheels_kitchen"),WHEELS_RUNNER=sound("people.wheels_runner");
    /** The quieter sound in the night: pulling, and breathing. */
    public static final DeferredHolder<SoundEvent,SoundEvent> PULLING=sound("people.pulling");
    /** 0.4.817: the prologue's and the nights' cues, in the order the story meets them. */
    public static final DeferredHolder<SoundEvent,SoundEvent> STRAW_DROP=sound("people.straw_drop"),SPLASH=sound("people.splash"),SQUIRREL=sound("people.squirrel"),
        BUCKET=sound("people.bucket"),DROPS=sound("people.drops"),GIGGLE=sound("people.giggle"),LATCH=sound("people.latch"),CRASH=sound("people.crash"),DEER=sound("people.deer");
    /** 0.4.817: the spare wheelchair while a reader rides it, steered by walking. */
    public static final DeferredHolder<EntityType<?>,EntityType<PeopleLightsChair>> CHAIR=ENTITIES.register("people_chair",()->EntityType.Builder.<PeopleLightsChair>of(PeopleLightsChair::new,MobCategory.MISC).sized(.9F,1F).clientTrackingRange(10).updateInterval(1).build("people_chair"));
    private PeopleLightsRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);ITEMS.register(bus);SOUNDS.register(bus);ENTITIES.register(bus);}
}
