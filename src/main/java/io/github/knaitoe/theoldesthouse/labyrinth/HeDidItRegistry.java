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
