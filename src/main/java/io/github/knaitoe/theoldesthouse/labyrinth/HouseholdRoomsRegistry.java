package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/** 0.4.848 (docs/STAIRCASE_ROOMS_0_4_848.md): what the household's own rooms off the great staircase, its street, its yard and its car are built of. */
public final class HouseholdRoomsRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    /** Whole blocks, one picture or a few looks each (tools/draw_household_house.py). */
    public static final List<String> MATERIAL_NAMES=List.of("household_wainscot","household_ceiling","household_boards","household_dark_boards","household_lino","household_tiles",
            "household_cupboard","household_brick","household_slates","household_paving","household_curb","household_road","household_night","household_dawn","household_dawn_low","household_overcast");
    private static final Map<String,DeferredBlock<Block>> MATERIALS=new LinkedHashMap<>();
    static{for(var name:MATERIAL_NAMES)MATERIALS.put(name,BLOCKS.registerSimpleBlock(name,BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(1.2F).noLootTable()));}
    public static final DeferredBlock<StairBlock> SLATE_STAIRS=BLOCKS.register("household_slate_stairs",()->new StairBlock(mat("slates"),BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.2F).noLootTable()));
    /** The painted door of every room behind the household's doors. */
    public static final DeferredBlock<DoorBlock> DOOR=BLOCKS.register("household_room_door",()->new DoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType.OAK,piece()));
    private static BlockBehaviour.Properties piece(){return BlockBehaviour.Properties.of().noOcclusion().noLootTable().strength(.8F);}
    public static final DeferredBlock<HouseholdWindowBlock> WINDOW=BLOCKS.register("household_window",()->new HouseholdWindowBlock(piece()));
    public static final DeferredBlock<HouseholdTerraceBlock> TERRACE=BLOCKS.register("household_terrace",()->new HouseholdTerraceBlock(piece().lightLevel(s->HouseholdTerraceBlock.lit(s)?14:0)));
    public static final DeferredBlock<HouseholdFittingBlock> FITTING=BLOCKS.register("household_fitting",()->new HouseholdFittingBlock(piece().lightLevel(s->s.getValue(HouseholdFittingBlock.KIND)==HouseholdFittingBlock.Kind.HEARTH_LIT?9:0)));
    public static final DeferredBlock<HouseholdOutsideBlock> OUTSIDE=BLOCKS.register("household_outside",()->new HouseholdOutsideBlock(piece().lightLevel(s->s.getValue(HouseholdOutsideBlock.KIND)==HouseholdOutsideBlock.Kind.LAMP_HEAD?14:0)));
    public static final DeferredBlock<HouseholdCarBlock> CAR=BLOCKS.register("household_car",()->new HouseholdCarBlock(piece()));
    private HouseholdRoomsRegistry(){}
    public static BlockState mat(String name){return MATERIALS.get("household_"+name).get().defaultBlockState();}
    public static void register(IEventBus bus){BLOCKS.register(bus);}
}
