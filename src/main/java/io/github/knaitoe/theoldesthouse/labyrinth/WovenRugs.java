package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 0.4.846: the rugs of the stories ({@link WovenRugBlock}), and the floor that carries one on under a table ({@link WovenRugFloorBlock}). */
public final class WovenRugs {
    private WovenRugs(){}
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    public static final DeferredBlock<WovenRugBlock> RUG=BLOCKS.registerBlock("woven_rug",WovenRugBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.BROWN_CARPET).noLootTable());
    public static final DeferredBlock<WovenRugFloorBlock> FLOOR=BLOCKS.registerBlock("woven_rug_floor",WovenRugFloorBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS).noLootTable());
    public static void register(IEventBus bus){BLOCKS.register(bus);}
}
