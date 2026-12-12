package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/**
 * 0.4.816, the finale's three keepsakes (EndingKeepsakes, docs/ENDING_KEEPSAKES_0_4_816.md), drawn by tools/draw_ending_keepsakes.py:
 * the burnt fuse for Severance, which can also be mounted on a wall; the spool of floorboard twine for Surrender; the lead-lined
 * mirror fragment for Seen.
 */
public final class EndingKeepsakeRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE,TheOldestHouse.MOD_ID);
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<BreakerPlugBlock>> PLUG_TYPE=CODECS.register("breaker_plug",()->BreakerPlugBlock.CODEC);
    /** The fuse, mounted on a wall like a small switch. It drops the very fuse that was mounted, and nothing else. */
    public static final DeferredBlock<BreakerPlugBlock> PLUG=BLOCKS.registerBlock("breaker_plug",BreakerPlugBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(.5F).sound(SoundType.STONE).noCollission().noOcclusion().noLootTable().pushReaction(PushReaction.DESTROY));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<BreakerPlugBlockEntity>> PLUG_ENTITY=ENTITIES.register("breaker_plug",
        ()->BlockEntityType.Builder.of(BreakerPlugBlockEntity::new,PLUG.get()).build(null));
    public static final DeferredItem<Item> FUSE=ITEMS.register("breaker_plug",()->new BreakerPlugItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> SPOOL=ITEMS.registerSimpleItem("red_spool",new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> SILVER=ITEMS.register("pocket_silver",()->new PocketSilver.Glass(new Item.Properties().stacksTo(1)));
    private EndingKeepsakeRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);ENTITIES.register(bus);ITEMS.register(bus);}
}
