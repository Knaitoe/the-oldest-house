package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/** 0.4.779, Tether (docs/TETHER_0_4_779.md): the station's hull and fittings, drawn by tools/draw_tether_art.py, and the breathing; (0.4.780) the clip. */
public final class TetherRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static BlockBehaviour.Properties fixed(Block like){return BlockBehaviour.Properties.ofFullCopy(like).strength(-1,3600000).noLootTable();}
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<TetherBlock>> BLOCK_TYPE=CODECS.register("tether_block",()->TetherBlock.CODEC);
    /** The station's solid parts: plates, walls, deck, ceiling, racks, the bulkhead, the hatches shut. */
    public static final DeferredBlock<TetherBlock> STATION=BLOCKS.registerBlock("tether_station",TetherBlock::new,fixed(Blocks.IRON_BLOCK).lightLevel(TetherBlock::light));
    /** Its fittings, seen through or small. */
    public static final DeferredBlock<TetherBlock> FITTING=BLOCKS.registerBlock("tether_fitting",TetherBlock::new,fixed(Blocks.IRON_BLOCK).noOcclusion().lightLevel(TetherBlock::light));
    /** The reader's breathing inside the helmet, heard by them alone (client.TetherClient), drawn by tools/generate_tether_audio.py. */
    public static final DeferredHolder<SoundEvent,SoundEvent> BREATH=SOUNDS.register("tether.breath",()->SoundEvent.createVariableRangeEvent(TetherSound.BREATH));
    /** 0.4.780: the breathing quickened, shallower, from the walk's end until the reel takes the reader. */
    public static final DeferredHolder<SoundEvent,SoundEvent> BREATH_QUICK=SOUNDS.register("tether.breath_quick",()->SoundEvent.createVariableRangeEvent(TetherSound.BREATH_QUICK));
    /** 0.4.780: the clip a reader wakes holding (TetherClipItem, docs/TETHER_0_4_780.md). */
    public static final DeferredItem<TetherClipItem> CLIP=ITEMS.register("tether_clip",TetherClipItem::new);
    private TetherRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);SOUNDS.register(bus);ITEMS.register(bus);}
}
