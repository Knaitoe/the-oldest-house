package io.github.knaitoe.theoldesthouse.house;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Authored blocks used where a vanilla stand-in would be conspicuous. */
public final class HouseBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> BLOCK_TYPES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_TYPE, TheOldestHouse.MOD_ID);
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<MailPlaqueBlock>> MAIL_PLAQUE_TYPE=BLOCK_TYPES.register("mail_plaque",()->MailPlaqueBlock.CODEC);
    public static final DeferredBlock<MailPlaqueBlock> MAIL_PLAQUE=BLOCKS.registerBlock("mail_plaque",MailPlaqueBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noCollission().noOcclusion().noLootTable());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<TownSignBlock>> TOWN_SIGN_TYPE=BLOCK_TYPES.register("town_sign",()->TownSignBlock.CODEC);
    public static final DeferredBlock<TownSignBlock> TOWN_SIGN=BLOCKS.registerBlock("town_sign",TownSignBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noCollission().noOcclusion().noLootTable());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<TreeTendrilBlock>> TREE_TENDRIL_TYPE=BLOCK_TYPES.register("tree_tendril",()->TreeTendrilBlock.CODEC);
    public static final DeferredBlock<TreeTendrilBlock> TREE_TENDRIL=BLOCKS.registerBlock("tree_tendril",TreeTendrilBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG).mapColor(net.minecraft.world.level.material.MapColor.WOOD).noCollission().noOcclusion().noLootTable());
    public static final DeferredBlock<Block> STAIRCASE_STONE=BLOCKS.registerBlock("staircase_stone",Block::new,BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_DEEPSLATE).noLootTable());
    public static final DeferredBlock<StairBlock> STAIRCASE_STAIRS=BLOCKS.registerBlock("staircase_stairs",p->new StairBlock(STAIRCASE_STONE.get().defaultBlockState(),p),BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_DEEPSLATE_STAIRS).noLootTable());
    public static final DeferredBlock<SlabBlock> STAIRCASE_SLAB=BLOCKS.registerBlock("staircase_slab",SlabBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_DEEPSLATE_SLAB).noLootTable());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<RugFloorBlock>> RUG_FLOOR_TYPE=BLOCK_TYPES.register("rug_floor",()->RugFloorBlock.CODEC);
    public static final DeferredBlock<RugFloorBlock> RUG_FLOOR=BLOCKS.registerBlock("rug_floor",RugFloorBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS).noLootTable());
    private static final net.minecraft.world.phys.shapes.VoxelShape POST=Block.box(6,0,6,10,16,10);
    /**
     * 0.4.570: the bed post in the clapping room, under the blindfold on the wall. It was a fence. Since 0.4.220 the builder joins
     * every fence it lays to what stands beside it, and a fence joined to the wall behind it has an arm whose collision stands a
     * block and a half high: it reached into the cell above, and the blindfold's frame dropped off the wall a hundred ticks after
     * anybody came near (run 1600). This post looks as the bare fence post did, joins nothing and stands one block high.
     */
    public static final DeferredBlock<Block> BED_POST=BLOCKS.registerBlock("bed_post",p->new Block(p){
        @Override protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState s,net.minecraft.world.level.BlockGetter l,net.minecraft.core.BlockPos at,net.minecraft.world.phys.shapes.CollisionContext c){return POST;}
        @Override protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState s,net.minecraft.world.level.pathfinder.PathComputationType t){return false;}
    },BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_FENCE).noLootTable());

    public static final DeferredHolder<MapCodec<? extends Block>, MapCodec<WardrobeBlock>> WARDROBE_TYPE =
            BLOCK_TYPES.register("wardrobe", () -> WardrobeBlock.CODEC);
    public static final DeferredHolder<MapCodec<? extends Block>, MapCodec<HotelRoomPlaqueBlock>> HOTEL_ROOM_PLAQUE_TYPE =
            BLOCK_TYPES.register("hotel_room_plaque", () -> HotelRoomPlaqueBlock.CODEC);
    public static final DeferredHolder<MapCodec<? extends Block>, MapCodec<HouseholdFurnitureBlock>> FURNITURE_TYPE =
            BLOCK_TYPES.register("household_furniture", () -> HouseholdFurnitureBlock.CODEC);
    public static final DeferredHolder<MapCodec<? extends Block>, MapCodec<NoteSurfaceBlock>> NOTE_SURFACE_TYPE =
            BLOCK_TYPES.register("note_surface", () -> NoteSurfaceBlock.CODEC);
    public static final DeferredHolder<MapCodec<? extends Block>, MapCodec<SceneDetailBlock>> SCENE_DETAIL_TYPE =
            BLOCK_TYPES.register("scene_detail", () -> SceneDetailBlock.CODEC);
    public static final DeferredBlock<SceneDetailBlock> SCENE_DETAIL = BLOCKS.registerBlock(
            "scene_detail", SceneDetailBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noCollission().noOcclusion().noLootTable()
                    .lightLevel(s -> s.getValue(SceneDetailBlock.KIND) == SceneDetailBlock.Kind.TABLE_LAMP && s.getValue(SceneDetailBlock.LIT) ? 9 : 0));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<VignetteDetailBlock>> VIGNETTE_DETAIL_TYPE =
            BLOCK_TYPES.register("vignette_detail",()->VignetteDetailBlock.CODEC);
    public static final DeferredBlock<VignetteDetailBlock> VIGNETTE_DETAIL = BLOCKS.registerBlock(
            "vignette_detail",VignetteDetailBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noCollission().noOcclusion().noLootTable());
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<ForestCoverBlock>> FOREST_COVER_TYPE =
            BLOCK_TYPES.register("forest_cover",()->ForestCoverBlock.CODEC);
    public static final DeferredBlock<ForestCoverBlock> FOREST_COVER = BLOCKS.registerBlock(
            "forest_cover",ForestCoverBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).noOcclusion().noLootTable());
    public static final DeferredBlock<HouseholdFurnitureBlock> HOUSEHOLD_FURNITURE = BLOCKS.registerBlock(
            "household_furniture", HouseholdFurnitureBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion().noLootTable());
    public static final DeferredBlock<NoteSurfaceBlock> NOTE_SURFACE = BLOCKS.registerBlock(
            "note_surface", NoteSurfaceBlock::new,
            BlockBehaviour.Properties.of().noCollission().noOcclusion().instabreak().noLootTable());
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> FURNITURE_ITEM = ITEMS.registerSimpleBlockItem(HOUSEHOLD_FURNITURE);
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> NOTE_ITEM = ITEMS.registerSimpleBlockItem(NOTE_SURFACE);

    public static final DeferredHolder<MapCodec<? extends Block>, MapCodec<HouseRugBlock>> HOUSE_RUG_TYPE =
            BLOCK_TYPES.register("house_rug", () -> HouseRugBlock.CODEC);
    public static final DeferredBlock<HouseRugBlock> GREAT_ROOM_RUG_AUTHORED = bordered("great_room_rug_authored", Blocks.BROWN_CARPET);
    public static final DeferredBlock<HouseRugBlock> GREAT_ROOM_RUG_SHIFTED = bordered("great_room_rug_shifted", Blocks.RED_CARPET);
    public static final DeferredBlock<HouseRugBlock> STUDY_RUG_AUTHORED = bordered("study_rug_authored", Blocks.RED_CARPET);
    public static final DeferredBlock<HouseRugBlock> STUDY_RUG_SHIFTED = bordered("study_rug_shifted", Blocks.LIGHT_BLUE_CARPET);
    public static final DeferredBlock<HouseRugBlock> PRINCIPAL_RUG_AUTHORED = bordered("principal_rug_authored", Blocks.RED_CARPET);
    public static final DeferredBlock<HouseRugBlock> PRINCIPAL_RUG_SHIFTED = bordered("principal_rug_shifted", Blocks.BROWN_CARPET);
    public static final DeferredBlock<HouseRugBlock> LITERARY_RUG_AUTHORED = bordered("literary_rug_authored", Blocks.LIGHT_BLUE_CARPET);
    public static final DeferredBlock<HouseRugBlock> LITERARY_RUG_SHIFTED = bordered("literary_rug_shifted", Blocks.RED_CARPET);

    public static final DeferredBlock<Block> HOTEL_WALLPAPER = BLOCKS.registerBlock(
            "hotel_wallpaper", Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.YELLOW_TERRACOTTA).noLootTable());
    public static final DeferredBlock<Block> HOTEL_WAINSCOT = BLOCKS.registerBlock(
            "hotel_wainscot", Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS).noLootTable());
    public static final DeferredBlock<Block> HOTEL_CEILING = BLOCKS.registerBlock(
            "hotel_ceiling", Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.BIRCH_PLANKS).noLootTable());
    public static final DeferredBlock<CarpetBlock> HOTEL_CARPET = carpet("hotel_carpet", Blocks.RED_CARPET);
    public static final DeferredBlock<HotelRoomPlaqueBlock> HOTEL_ROOM_PLAQUE = BLOCKS.registerBlock(
            "hotel_room_plaque", HotelRoomPlaqueBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_SIGN).noLootTable());

    public static final DeferredBlock<Block> LOOSE_FLOORBOARD = BLOCKS.registerBlock(
            "loose_floorboard", Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS).noLootTable());

    public static final DeferredBlock<WardrobeBlock> HIDE_AND_CLAP_WARDROBE = BLOCKS.registerBlock(
            "hide_and_clap_wardrobe", WardrobeBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS)
                    .noOcclusion()
                    .strength(2.0F, 3.0F)
                    .noLootTable());

    public static final DeferredHolder<MapCodec<? extends Block>, MapCodec<io.github.knaitoe.theoldesthouse.labyrinth.ChalkMarkBlock>> CHALK_MARK_TYPE =
            BLOCK_TYPES.register("chalk_mark", () -> io.github.knaitoe.theoldesthouse.labyrinth.ChalkMarkBlock.CODEC);
    public static final DeferredHolder<MapCodec<? extends Block>, MapCodec<io.github.knaitoe.theoldesthouse.labyrinth.TrailLineBlock>> TRAIL_LINE_TYPE =
            BLOCK_TYPES.register("trail_line", () -> io.github.knaitoe.theoldesthouse.labyrinth.TrailLineBlock.CODEC);
    public static final DeferredBlock<io.github.knaitoe.theoldesthouse.labyrinth.ChalkMarkBlock> CHALK_MARK =
            BLOCKS.registerBlock("chalk_mark", io.github.knaitoe.theoldesthouse.labyrinth.ChalkMarkBlock::new,
                    BlockBehaviour.Properties.of().noCollission().noOcclusion().replaceable().instabreak().noLootTable());
    public static final DeferredBlock<io.github.knaitoe.theoldesthouse.labyrinth.TrailLineBlock> TRAIL_LINE =
            BLOCKS.registerBlock("trail_line", io.github.knaitoe.theoldesthouse.labyrinth.TrailLineBlock::new,
                    BlockBehaviour.Properties.of().noCollission().noOcclusion().replaceable().instabreak().noLootTable());

    private HouseBlocks() {}
    public static final DeferredBlock<Block> MODEL_HOME_WALLPAPER = BLOCKS.registerBlock("model_home_wallpaper", Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_CONCRETE).noLootTable());
    public static final DeferredBlock<Block> MODEL_HOME_KIDS_WALLPAPER = BLOCKS.registerBlock("model_home_kids_wallpaper", Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_CONCRETE).noLootTable());
    public static final DeferredBlock<CarpetBlock> MODEL_HOME_RUG = carpet("model_home_rug", Blocks.LIGHT_GRAY_CARPET);
    public static final DeferredBlock<Block> MODEL_HOME_TELEVISION = BLOCKS.registerBlock("model_home_television", Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.BLACK_CONCRETE).lightLevel(s -> 1).noLootTable());
    // 0.4.121: the model home as a 1980s tract house: its furnishings in one block, and its walls, floors and ceiling.
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<TractHouseBlock>> TRACT_HOUSE_TYPE=BLOCK_TYPES.register("tract_house",()->TractHouseBlock.CODEC);
    public static final DeferredBlock<TractHouseBlock> TRACT_HOUSE=BLOCKS.registerBlock("tract_house",TractHouseBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(.8F).noOcclusion().noLootTable().lightLevel(TractHouseBlock::light));
    public static final DeferredBlock<Block> TRACT_PANELING=BLOCKS.registerBlock("tract_paneling",Block::new,BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS).noLootTable());
    public static final DeferredBlock<Block> TRACT_SHAG=BLOCKS.registerBlock("tract_shag",Block::new,BlockBehaviour.Properties.ofFullCopy(Blocks.ORANGE_WOOL).noLootTable());
    public static final DeferredBlock<Block> TRACT_LINOLEUM=BLOCKS.registerBlock("tract_linoleum",Block::new,BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_TERRACOTTA).noLootTable());
    public static final DeferredBlock<Block> TRACT_POPCORN=BLOCKS.registerBlock("tract_popcorn",Block::new,BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_CONCRETE).noLootTable());
    public static final DeferredBlock<Block> TRACT_KITCHEN_PAPER=BLOCKS.registerBlock("tract_kitchen_paper",Block::new,BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_CONCRETE).noLootTable());
    // 0.4.121: the Wheel's rooms as the stages of a life: their furnishings in one block, and their walls, floors and ceilings.
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LifeStageBlock>> LIFE_STAGE_TYPE=BLOCK_TYPES.register("life_stage",()->LifeStageBlock.CODEC);
    public static final DeferredBlock<LifeStageBlock> LIFE_STAGE=BLOCKS.registerBlock("life_stage",LifeStageBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(.8F).noOcclusion().noLootTable().lightLevel(LifeStageBlock::light));
    public static final DeferredBlock<Block> LIFE_NURSERY_PAPER=life("nursery_paper",Blocks.WHITE_CONCRETE);
    public static final DeferredBlock<Block> LIFE_NURSERY_CARPET=life("nursery_carpet",Blocks.WHITE_WOOL);
    public static final DeferredBlock<Block> LIFE_CHILD_PAPER=life("child_paper",Blocks.WHITE_CONCRETE);
    public static final DeferredBlock<Block> LIFE_TEEN_PAINT=life("teen_paint",Blocks.WHITE_CONCRETE);
    public static final DeferredBlock<Block> LIFE_TEEN_CARPET=life("teen_carpet",Blocks.GRAY_WOOL);
    public static final DeferredBlock<Block> LIFE_APARTMENT_WALL=life("apartment_wall",Blocks.WHITE_CONCRETE);
    public static final DeferredBlock<Block> LIFE_APARTMENT_BOARDS=life("apartment_boards",Blocks.SPRUCE_PLANKS);
    public static final DeferredBlock<Block> LIFE_HOSPITAL_TILE=life("hospital_tile",Blocks.WHITE_TERRACOTTA);
    public static final DeferredBlock<Block> LIFE_HOSPITAL_LINO=life("hospital_lino",Blocks.WHITE_TERRACOTTA);
    public static final DeferredBlock<Block> LIFE_MOTHER_PAPER=life("mother_paper",Blocks.WHITE_CONCRETE);
    public static final DeferredBlock<Block> LIFE_MOTHER_CARPET=life("mother_carpet",Blocks.PINK_WOOL);
    public static final DeferredBlock<Block> LIFE_HALL_PAPER=life("hall_paper",Blocks.WHITE_CONCRETE);
    public static final DeferredBlock<Block> LIFE_HALL_RUNNER=BLOCKS.registerBlock("life_hall_runner",LaidBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.RED_WOOL).noLootTable());
    public static final DeferredBlock<Block> LIFE_STAR_CEILING=life("star_ceiling",Blocks.BLUE_CONCRETE);

    private static DeferredBlock<Block> life(String id, Block like) {
        return BLOCKS.registerBlock("life_" + id, Block::new, BlockBehaviour.Properties.ofFullCopy(like).noLootTable());
    }

    private static DeferredBlock<CarpetBlock> carpet(String id, Block vanilla) {
        return BLOCKS.registerBlock(id, CarpetBlock::new,
                BlockBehaviour.Properties.ofFullCopy(vanilla));
    }

    private static DeferredBlock<HouseRugBlock> bordered(String id, Block vanilla) {
        return BLOCKS.registerBlock(id, HouseRugBlock::new,
                BlockBehaviour.Properties.ofFullCopy(vanilla));
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_TYPES.register(modEventBus);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }
}
