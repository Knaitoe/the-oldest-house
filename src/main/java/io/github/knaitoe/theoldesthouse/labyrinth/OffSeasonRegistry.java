package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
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
    /** The whistle from the drawer, a bronze tube with letters cut along it. Blown by using it (OffSeason.blow). */
    public static final DeferredItem<Item> WHISTLE=ITEMS.registerSimpleItem("off_season_whistle",new Item.Properties().stacksTo(1));
    private OffSeasonRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);ITEMS.register(bus);}
}
