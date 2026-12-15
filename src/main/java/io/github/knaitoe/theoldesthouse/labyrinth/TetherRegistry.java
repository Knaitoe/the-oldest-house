package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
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
    private static final java.util.Map<String,DeferredBlock<Block>> MATERIALS=new java.util.LinkedHashMap<>();
    /** 0.4.813 (tools/draw_tether_art.py): the hull's frame numbers, one plate every ten blocks down the hull, stamped F 10 to F 120. */
    public static final java.util.List<String> MATERIAL_NAMES=java.util.stream.IntStream.rangeClosed(1,12).mapToObj(i->"frame_"+i*10).toList();
    /**
     * 0.4.813, Starward's own surfaces (tools/draw_starward_art.py): the girder; the wreckage, three ways; the solar panel's four pieces;
     * deck grating three ways and the four numbered checkpoint decks; the finish band; the checkpoint beacon; the launch plates; the
     * dock's hull outside, two by two; and the finish bulkhead's panels, two by two. (The dock's inside is TetherBlock's DOCK_ kinds.)
     */
    public static final java.util.List<String> STARWARD_MATERIAL_NAMES=java.util.List.of("girder","wreckage_1","wreckage_2","wreckage_3",
        "solar_upper_left","solar_upper_right","solar_lower_left","solar_lower_right","grate_1","grate_2","grate_3",
        "checkpoint_1","checkpoint_2","checkpoint_3","checkpoint_4","finish_band","beacon","launch_1","launch_2","launch_3",
        "dock_hull_upper_left","dock_hull_upper_right","dock_hull_lower_left","dock_hull_lower_right",
        "bulkhead_upper_left","bulkhead_upper_right","bulkhead_lower_left","bulkhead_lower_right");
    static{
        for(String name:MATERIAL_NAMES)MATERIALS.put(name,BLOCKS.registerSimpleBlock("tether_"+name,fixed(Blocks.IRON_BLOCK)));
        for(String name:STARWARD_MATERIAL_NAMES)MATERIALS.put("starward_"+name,BLOCKS.registerSimpleBlock("starward_"+name,name.equals("beacon")?fixed(Blocks.IRON_BLOCK).lightLevel(s->15):fixed(Blocks.IRON_BLOCK)));
    }
    /** A Tether material by its name in MATERIAL_NAMES. */
    public static Block material(String name){var block=MATERIALS.get(name);if(block==null)throw new IllegalArgumentException(name);return block.get();}
    /** A Starward material by its name in STARWARD_MATERIAL_NAMES. */
    public static Block starward(String name){return material("starward_"+name);}
    /** 0.4.813: the far hatch at the hull's end, a hatch of the station's own in place of the house's service door. */
    public static final DeferredBlock<DoorBlock> FAR_HATCH=BLOCKS.register("tether_far_hatch",()->new DoorBlock(BlockSetType.COPPER,fixed(Blocks.IRON_DOOR).noOcclusion()));
    /** 0.4.813: the way in, a hatch the House's door comes through into the module. */
    public static final DeferredBlock<DoorBlock> ENTRY_HATCH=BLOCKS.register("tether_entry_hatch",()->new DoorBlock(BlockSetType.COPPER,fixed(Blocks.IRON_DOOR).noOcclusion()));
    /** The reader's breathing inside the helmet, heard by them alone (client.TetherClient), drawn by tools/generate_tether_audio.py. */
    public static final DeferredHolder<SoundEvent,SoundEvent> BREATH=SOUNDS.register("tether.breath",()->SoundEvent.createVariableRangeEvent(TetherSound.BREATH));
    /** 0.4.780: the breathing quickened, shallower, from the walk's end until the reel takes the reader. */
    public static final DeferredHolder<SoundEvent,SoundEvent> BREATH_QUICK=SOUNDS.register("tether.breath_quick",()->SoundEvent.createVariableRangeEvent(TetherSound.BREATH_QUICK));
    /** 0.4.780: the clip a reader wakes holding (TetherClipItem, docs/TETHER_0_4_780.md). */
    public static final DeferredItem<TetherClipItem> CLIP=ITEMS.register("tether_clip",TetherClipItem::new);
    private TetherRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);SOUNDS.register(bus);ITEMS.register(bus);}
}
