package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.LaidBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/** 0.4.814, Off Season (OffSeason, docs/OFF_SEASON_0_4_814.md): Gull House's fittings and the whistle, drawn by tools/draw_off_season.py. */
public final class OffSeasonRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static BlockBehaviour.Properties fixed(Block like){return BlockBehaviour.Properties.ofFullCopy(like).strength(-1,3600000).noLootTable();}
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<OffSeasonBlock>> FITTING_TYPE=CODECS.register("off_season_fitting",()->OffSeasonBlock.CODEC);
    public static final DeferredBlock<OffSeasonBlock> FITTING=BLOCKS.registerBlock("off_season_fitting",OffSeasonBlock::new,fixed(Blocks.SPRUCE_PLANKS).noOcclusion().lightLevel(OffSeasonBlock::light));
    private static final java.util.Map<String,DeferredBlock<Block>> MATERIALS=new java.util.LinkedHashMap<>();
    /**
     * Gull House's own materials, each drawn in several pictures the game picks among at random. Inside: the bedrooms' and corridor's
     * paper, the hall's paper, the painted dado for the bottom row of the hall's and corridor's walls, the boards, the hall's lino, the
     * ceiling, the corridor's runner (its border runs east and west). Outside: the render, the roof slate, the sea wall, the shingle and
     * the sand; and what the window looks out on: the night sky, the horizon, the far sea and the surf at the water's edge (animated).
     */
    public static final java.util.List<String> MATERIAL_NAMES=java.util.List.of("paper","hall_paper","dado","boards","lino","ceiling","runner",
        "render","slate","sea_wall","shingle","sand","night_sky","horizon","far_sea","surf");
    static{for(String name:MATERIAL_NAMES)MATERIALS.put(name,BLOCKS.registerBlock("off_season_"+name,p->name.equals("runner")?new LaidBlock(p):new Block(p),properties(name)));}
    private static BlockBehaviour.Properties properties(String name){
        var p=fixed(switch(name){case "boards","dado"->Blocks.SPRUCE_PLANKS;case "runner"->Blocks.RED_WOOL;case "render","slate","sea_wall"->Blocks.STONE;case "shingle"->Blocks.GRAVEL;case "sand"->Blocks.SAND;default->Blocks.WHITE_CONCRETE;});
        // The surf and the paler band over the sea line give a little light, so the view from the window is not black.
        return switch(name){case "surf"->p.lightLevel(s->5);case "horizon"->p.lightLevel(s->3);default->p;};
    }
    public static Block material(String name){var block=MATERIALS.get(name);if(block==null)throw new IllegalArgumentException(name);return block.get();}
    /** The hall's stair, carpeted treads with brass rods; the roof's slate as stairs. */
    public static final DeferredBlock<StairBlock> TREADS=BLOCKS.registerBlock("off_season_treads",p->new StairBlock(Blocks.SPRUCE_PLANKS.defaultBlockState(),p),fixed(Blocks.SPRUCE_STAIRS));
    public static final DeferredBlock<StairBlock> SLATE_STAIRS=BLOCKS.registerBlock("off_season_slate_stairs",p->new StairBlock(Blocks.STONE.defaultBlockState(),p),fixed(Blocks.STONE_BRICK_STAIRS));
    /** The guest rooms' four-panel doors, numbered 1 (room A) and 2 (room B); the front door from the hall; the back door out at the corridor's end. */
    public static final DeferredBlock<DoorBlock> DOOR_1=BLOCKS.register("off_season_door_1",()->new DoorBlock(BlockSetType.OAK,fixed(Blocks.OAK_DOOR).noOcclusion())),
        DOOR_2=BLOCKS.register("off_season_door_2",()->new DoorBlock(BlockSetType.OAK,fixed(Blocks.OAK_DOOR).noOcclusion())),
        FRONT_DOOR=BLOCKS.register("off_season_front_door",()->new DoorBlock(BlockSetType.OAK,fixed(Blocks.OAK_DOOR).noOcclusion())),
        BACK_DOOR=BLOCKS.register("off_season_back_door",()->new DoorBlock(BlockSetType.OAK,fixed(Blocks.OAK_DOOR).noOcclusion()));
    /** The whistle from the drawer, a bronze tube with letters cut along it. Blown by using it (OffSeason.blow). */
    public static final DeferredItem<Item> WHISTLE=ITEMS.registerSimpleItem("off_season_whistle",new Item.Properties().stacksTo(1));
    private OffSeasonRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);ITEMS.register(bus);}
}
