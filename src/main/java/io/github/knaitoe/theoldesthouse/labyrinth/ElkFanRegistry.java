package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/** 0.4.827, the living room of the elk and the fan (ElkFanRoom, docs/FAN_ROOM_0_4_827.md): its surfaces and fittings, drawn by tools/draw_elk_fan_room.py. */
public final class ElkFanRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    /** As solid as what it stands in for and as loud underfoot, and nobody takes it apart. */
    private static BlockBehaviour.Properties fixed(Block like){return BlockBehaviour.Properties.ofFullCopy(like).strength(-1,3600000).noLootTable();}
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<ElkFanBlock>> FITTING_TYPE=CODECS.register("elk_fan_fitting",()->ElkFanBlock.CODEC);
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<ElkFanBlock.Carpet>> CARPET_TYPE=CODECS.register("elk_fan_carpet",()->ElkFanBlock.Carpet.CODEC);
    public static final DeferredBlock<ElkFanBlock> FITTING=BLOCKS.registerBlock("elk_fan_fitting",ElkFanBlock::new,fixed(Blocks.SPRUCE_PLANKS).noOcclusion().lightLevel(ElkFanBlock::light));
    public static final DeferredBlock<ElkFanBlock.Carpet> CARPET=BLOCKS.registerBlock("elk_fan_carpet",ElkFanBlock.Carpet::new,fixed(Blocks.GRAY_WOOL));
    private static final Map<String,DeferredBlock<Block>> MATERIALS=new LinkedHashMap<>();
    /**
     * The trellis paper, the same down to the baseboard, the same up to the picture rail; the plaster over the rail, the cornice, the
     * ceiling; the floorboards; the chimney's brick, the firebox's sooty brick, the hearth's tiles.
     */
    public static final List<String> MATERIAL_NAMES=List.of("paper","baseboard","rail","plaster","cornice","ceiling","boards","brick","soot_brick","tile");
    static{for(var name:MATERIAL_NAMES)MATERIALS.put(name,BLOCKS.registerSimpleBlock("elk_fan_"+name,fixed(switch(name){
        case "boards"->Blocks.OAK_PLANKS;case "brick","soot_brick"->Blocks.BRICKS;case "tile"->Blocks.STONE;default->Blocks.WHITE_CONCRETE;})));}
    private ElkFanRegistry(){}
    public static Block material(String name){var block=MATERIALS.get(name);if(block==null)throw new IllegalArgumentException(name);return block.get();}
    public static BlockState state(String name){return material(name).defaultBlockState();}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);}
}
