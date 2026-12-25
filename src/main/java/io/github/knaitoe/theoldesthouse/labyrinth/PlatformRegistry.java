package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/**
 * 0.4.808, The Other Platform (docs/OTHER_PLATFORM_0_4_808.md): the station's own materials, the train's, the exit stair's treads and
 * the station's fittings. Drawn by tools/draw_other_platform.py; each material is drawn several times and the game picks one by
 * position, so no wall, floor or ceiling is one tile repeated.
 */
public final class PlatformRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static BlockBehaviour.Properties fixed(Block like){return BlockBehaviour.Properties.ofFullCopy(like).strength(-1,3600000).noLootTable();}
    private static final java.util.Map<String,DeferredBlock<Block>> MATERIALS=new java.util.LinkedHashMap<>();
    /**
     * The station: the glazed wall tile, the band of tile with its trim, the platforms' paving, the safety edge's domes on its coping,
     * the tunnel's sooty lining, the lining with its cable run, the tunnel mouth's portal and the dark beyond it, the painted ceiling,
     * the ceiling with its conduit, the track bed's ballast, the ballast with the sleepers in it, the exit stair's concrete. The train:
     * its fluted body, the body with its stripe, its ribbed rubber floor, what hangs under it and its wheels, its roof (the ceiling panel inside).
     */
    public static final java.util.List<String> MATERIAL_NAMES=java.util.List.of("wall_tile","band_tile","floor","edge","tunnel_wall","tunnel_cables",
        "tunnel_portal","tunnel_mouth","ceiling","ceiling_conduit","ballast","ballast_ties","stair_concrete","car_body","car_stripe","car_floor","car_frame","car_wheels","car_roof");
    static{for(String name:MATERIAL_NAMES)MATERIALS.put(name,BLOCKS.registerSimpleBlock("platform_"+name,fixed(switch(name){case "wall_tile","band_tile"->Blocks.WHITE_GLAZED_TERRACOTTA;case "ballast","ballast_ties"->Blocks.GRAVEL;case "car_body","car_stripe","car_frame","car_wheels","car_roof"->Blocks.IRON_BLOCK;case "car_floor"->Blocks.BLACK_WOOL;default->Blocks.STONE;})));}
    public static Block material(String name){var block=MATERIALS.get(name);if(block==null)throw new IllegalArgumentException(name);return block.get();}
    /** The train's window: scratched glass in a rubber gasket, in a frame of the body. */
    public static final DeferredBlock<TransparentBlock> CAR_WINDOW=BLOCKS.registerBlock("platform_car_window",TransparentBlock::new,fixed(Blocks.GLASS));
    /** The exit stair's treads: concrete with a nosing strip at each step's edge. */
    public static final DeferredBlock<StairBlock> STAIR_TREAD=BLOCKS.registerBlock("platform_stair_tread",p->new StairBlock(Blocks.STONE.defaultBlockState(),p),fixed(Blocks.STONE_STAIRS));
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<PlatformBlock>> FITTING_TYPE=CODECS.register("platform_fitting",()->PlatformBlock.CODEC);
    public static final DeferredBlock<PlatformBlock> FITTING=BLOCKS.registerBlock("platform_fitting",PlatformBlock::new,fixed(Blocks.IRON_BLOCK).noOcclusion().lightLevel(PlatformBlock::light));
    private PlatformRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);}
}
