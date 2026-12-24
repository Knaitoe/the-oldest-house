package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Everything the house at the bottom of the lake registers. Hooked from {@link TheOldestHouse} with one line. */
public final class LakeHouseRegistry {
    private static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(BuiltInRegistries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,TheOldestHouse.MOD_ID);

    /** The lent green canoe: a vanilla boat's size and handling. */
    public static final DeferredHolder<EntityType<?>,EntityType<LakeHouseCanoe>> CANOE=TYPES.register("lake_house_canoe",
            ()->EntityType.Builder.<LakeHouseCanoe>of(LakeHouseCanoe::new,MobCategory.MISC).sized(1.375F,.5625F).clientTrackingRange(10).build("lake_house_canoe"));

    public static final DeferredHolder<EntityType<?>,EntityType<LakeHouseDress>> DRESS=TYPES.register("lake_house_dress",()->EntityType.Builder.<LakeHouseDress>of(LakeHouseDress::new,MobCategory.MISC).sized(.1F,.1F).clientTrackingRange(8).updateInterval(2).build("lake_house_dress"));
    public static final DeferredHolder<EntityType<?>,EntityType<LakeHouseSeat>> SEAT=TYPES.register("lake_house_seat",()->EntityType.Builder.<LakeHouseSeat>of(LakeHouseSeat::new,MobCategory.MISC).sized(.1F,.1F).clientTrackingRange(8).build("lake_house_seat"));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LakeHouseFittingBlock>> FITTING_TYPE=CODECS.register("lake_house_fitting",()->LakeHouseFittingBlock.CODEC);
    public static final DeferredBlock<LakeHouseFittingBlock> FITTING=BLOCKS.registerBlock("lake_house_fitting",LakeHouseFittingBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(-1,3600000).noOcclusion().noLootTable().lightLevel(LakeHouseFittingBlock::light));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LakeWallBlock>> WALL_TYPE=CODECS.register("lake_house_wall",()->LakeWallBlock.CODEC);
    public static final DeferredBlock<LakeWallBlock> WALL=BLOCKS.registerBlock("lake_house_wall",LakeWallBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).noLootTable());
    public static final DeferredBlock<Block> FLOOR=material("lake_house_floor",Blocks.OAK_PLANKS),POOL_STONE=material("lake_house_pool_stone",Blocks.STONE_BRICKS),CEDAR=material("lake_house_cedar",Blocks.SPRUCE_PLANKS);
    /**
     * 0.4.379, the texture pass's third interior release (docs/TEXTURE_PASS_LAKE_HOUSE_0_4_379.md): what was still vanilla round the
     * rooms. The drowned house's brick and silted foundation, the boathouse's siding, the dock's boards and the culvert's concrete,
     * drawn by tools/draw_lake_house_exterior_art.py. Each keeps the collision and sound of what it stands in for and cannot be broken.
     */
    public static final DeferredBlock<Block> DROWNED_BRICK=fixed("lake_house_drowned_brick",Blocks.BRICKS),SILT_STONE=fixed("lake_house_silt_stone",Blocks.STONE_BRICKS),
        SIDING=fixed("lake_house_siding",Blocks.SPRUCE_PLANKS),DOCK=fixed("lake_house_dock",Blocks.SPRUCE_PLANKS);
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<CulvertBlock>> CULVERT_TYPE=CODECS.register("lake_house_culvert",()->CulvertBlock.CODEC);
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<CulvertMarkBlock>> CULVERT_MARK_TYPE=CODECS.register("lake_house_culvert_mark",()->CulvertMarkBlock.CODEC);
    /** The culvert's concrete; since 0.4.560 with its joints ({@link CulvertBlock}), its painted marks and the coping on its headwalls. */
    public static final DeferredBlock<CulvertBlock> CULVERT=culvert("lake_house_culvert"),CULVERT_STAINED=culvert("lake_house_culvert_stained");
    public static final DeferredBlock<CulvertMarkBlock> CULVERT_MARK=BLOCKS.registerBlock("lake_house_culvert_mark",CulvertMarkBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.LIGHT_GRAY_CONCRETE).strength(-1,3600000).noLootTable());
    public static final DeferredBlock<net.minecraft.world.level.block.SlabBlock> CULVERT_COPING=BLOCKS.registerBlock("lake_house_culvert_coping",net.minecraft.world.level.block.SlabBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_STONE_SLAB).strength(-1,3600000).noLootTable());
    /** The stair with the runner down its middle; 0.4.830: the treads beside it are of its own wood, and the flight behind the wardrobe of the foundation's stone. */
    public static final DeferredBlock<net.minecraft.world.level.block.StairBlock> RED_STAIR=stair("lake_house_red_stair",Blocks.DARK_OAK_STAIRS),STAIR=stair("lake_house_stair",Blocks.DARK_OAK_STAIRS),SILT_STAIR=stair("lake_house_silt_stair",Blocks.STONE_BRICK_STAIRS);
    /** 0.4.830 (docs/LAKE_HOUSE_0_4_830.md): the papered side of the outer walls, the rugs, the kitchen's tiles and the edge of the pool. */
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LakeWallBlock.Lined>> LINED_BRICK_TYPE=CODECS.register("lake_house_lined_brick",()->LakeWallBlock.Lined.CODEC);
    public static final DeferredBlock<LakeWallBlock.Lined> LINED_BRICK=BLOCKS.registerBlock("lake_house_lined_brick",LakeWallBlock.Lined::new,BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).strength(-1,3600000).noLootTable());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LakeRugBlock>> RUG_TYPE=CODECS.register("lake_house_rug",()->LakeRugBlock.CODEC);
    public static final DeferredBlock<LakeRugBlock> RUG=BLOCKS.registerBlock("lake_house_rug",LakeRugBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(-1,3600000).noLootTable());
    public static final DeferredBlock<Block> TILE=fixed("lake_house_tile",Blocks.STONE_BRICKS),COPING=fixed("lake_house_coping",Blocks.STONE_BRICKS);
    public static final DeferredItem<LakeHouseArtifactItem> FOUND_FLASHLIGHT=ITEMS.register("lake_found_flashlight",()->new LakeHouseArtifactItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE),LakeHouseArtifactItem.FLASHLIGHT));
    public static final DeferredItem<LakeHouseArtifactItem> HOUSE_LIGHT=ITEMS.register("lake_house_light",()->new LakeHouseArtifactItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE),LakeHouseArtifactItem.LIGHT));
    public static final DeferredItem<LakeHouseArtifactItem> GOLD_HELMET=ITEMS.register("lake_gold_helmet",()->new LakeHouseArtifactItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE),LakeHouseArtifactItem.HELMET));

    /**
     * 0.4.830 (docs/LAKE_HOUSE_0_4_830.md): what the two lakes and what stands at them are made of, drawn by tools/draw_lake_landing.py: the raft's logs, what lies on
     * it and in the boathouse, the cattails, and the roof of the drowned house with the windows in it. None of it can be broken.
     */
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LakeLandingBlock>> LANDING_TYPE=CODECS.register("lake_landing",()->LakeLandingBlock.CODEC);
    public static final DeferredBlock<LakeLandingBlock> LANDING=BLOCKS.registerBlock("lake_landing",LakeLandingBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS).strength(-1,3600000).noOcclusion().noLootTable().lightLevel(LakeLandingBlock::light));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<RaftDeckBlock>> RAFT_DECK_TYPE=CODECS.register("lake_house_raft",()->RaftDeckBlock.CODEC);
    public static final DeferredBlock<RaftDeckBlock> RAFT_DECK=BLOCKS.registerBlock("lake_house_raft",RaftDeckBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS).strength(-1,3600000).noOcclusion().noLootTable());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LakeReedBlock>> REED_TYPE=CODECS.register("lake_reed",()->LakeReedBlock.CODEC);
    public static final DeferredBlock<LakeReedBlock> REED=BLOCKS.registerBlock("lake_reed",LakeReedBlock::new,BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.PLANT).strength(-1,3600000).noCollission().noOcclusion().noLootTable().sound(net.minecraft.world.level.block.SoundType.WET_GRASS).offsetType(BlockBehaviour.OffsetType.XZ));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LakeShingleBlock>> SHINGLE_TYPE=CODECS.register("lake_house_shingle",()->LakeShingleBlock.CODEC);
    public static final DeferredBlock<LakeShingleBlock> SHINGLE=BLOCKS.registerBlock("lake_house_shingle",LakeShingleBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILE_STAIRS).strength(-1,3600000).noLootTable());
    public static final DeferredBlock<net.minecraft.world.level.block.SlabBlock> RIDGE=BLOCKS.registerBlock("lake_house_ridge",net.minecraft.world.level.block.SlabBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILE_SLAB).strength(-1,3600000).noLootTable());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LakeSkylightBlock>> SKYLIGHT_TYPE=CODECS.register("lake_house_skylight",()->LakeSkylightBlock.CODEC);
    public static final DeferredBlock<LakeSkylightBlock> SKYLIGHT=BLOCKS.registerBlock("lake_house_skylight",LakeSkylightBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(-1,3600000).noOcclusion().noLootTable().lightLevel(s->s.getValue(LakeSkylightBlock.LIT)?13:0));

    /** The lent gear (see {@link LakeHouseGear}). The tanks' durability is their air: a full fill lasts a minute under water. */
    public static final DeferredItem<LakeHouseGear.Lent> FLASHLIGHT=ITEMS.register("lake_house_flashlight",()->new LakeHouseGear.Lent(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<LakeHouseGear.Worn> HELMET=ITEMS.register("lake_house_helmet",()->new LakeHouseGear.Worn(EquipmentSlot.HEAD,new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<LakeHouseGear.Worn> TANKS=ITEMS.register("lake_house_tanks",()->new LakeHouseGear.Worn(EquipmentSlot.CHEST,new Item.Properties().durability(LakeHouseDive.TANK_AIR)));

    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LakeHouseCompressorBlock>> COMPRESSOR_TYPE=CODECS.register("lake_house_compressor",()->LakeHouseCompressorBlock.CODEC);
    /** The compressor on the raft. Scenery: no item, no drops, not to be broken. */
    public static final DeferredBlock<LakeHouseCompressorBlock> COMPRESSOR=BLOCKS.registerBlock("lake_house_compressor",LakeHouseCompressorBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(-1,3600000).noOcclusion().noLootTable());

    private static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES=DeferredRegister.create(Registries.PARTICLE_TYPE,TheOldestHouse.MOD_ID);
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LakeHouseLightBlock>> HOME_LIGHT_TYPE=CODECS.register("lake_house_home_light",()->LakeHouseLightBlock.CODEC);
    public static final DeferredBlock<LakeHouseLightBlock> HOME_LIGHT=BLOCKS.registerBlock("lake_house_home_light",LakeHouseLightBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN).noLootTable().lightLevel(s->s.getValue(LakeHouseLightBlock.LIT)?14:0));
    public static final DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<LakeHouseLightBlock.Lamp>> HOME_LIGHT_ENTITY=BES.register("lake_house_home_light",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(LakeHouseLightBlock.Lamp::new,HOME_LIGHT.get()).build(null));
    public static final DeferredHolder<net.minecraft.core.particles.ParticleType<?>,net.minecraft.core.particles.SimpleParticleType> STILL_BUBBLE=PARTICLES.register("lake_house_bubble",()->new net.minecraft.core.particles.SimpleParticleType(false));
    public static final DeferredHolder<net.minecraft.core.particles.ParticleType<?>,net.minecraft.core.particles.SimpleParticleType> WET_FOOTPRINT=PARTICLES.register("lake_wet_footprint",()->new net.minecraft.core.particles.SimpleParticleType(false));
    /** Each subtitled: the compressor's engine, the canoe against the culvert, air into the tanks; since 0.4.560 a palm pushing off the concrete. */
    public static final DeferredHolder<SoundEvent,SoundEvent> COMPRESSOR_SOUND=sound("lake_house.compressor"),SCRAPE=sound("lake_house.scrape"),HISS=sound("lake_house.hiss"),HAND_PUSH=sound("lake_house.hand_push");

    private static DeferredBlock<net.minecraft.world.level.block.StairBlock> stair(String id,Block like){return BLOCKS.registerBlock(id,p->new net.minecraft.world.level.block.StairBlock(like==Blocks.STONE_BRICK_STAIRS?Blocks.STONE_BRICKS.defaultBlockState():Blocks.DARK_OAK_PLANKS.defaultBlockState(),p),BlockBehaviour.Properties.ofFullCopy(like).noLootTable());}
    private static DeferredBlock<Block> fixed(String id,Block base){return BLOCKS.registerBlock(id,Block::new,BlockBehaviour.Properties.ofFullCopy(base).strength(-1,3600000).noLootTable());}
    private static DeferredBlock<CulvertBlock> culvert(String id){return BLOCKS.registerBlock(id,CulvertBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.LIGHT_GRAY_CONCRETE).strength(-1,3600000).noLootTable());}
    private static DeferredBlock<Block> material(String id,Block base){return BLOCKS.registerBlock(id,Block::new,BlockBehaviour.Properties.ofFullCopy(base).noLootTable());}
    private LakeHouseRegistry(){}
    private static DeferredHolder<SoundEvent,SoundEvent> sound(String id){return SOUNDS.register(id,()->SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,id)));}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);ITEMS.register(bus);TYPES.register(bus);SOUNDS.register(bus);BES.register(bus);PARTICLES.register(bus);}
}
