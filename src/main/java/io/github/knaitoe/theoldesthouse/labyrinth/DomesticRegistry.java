package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/** Ordinary household fabric and handled objects; no loot, quest or Witness source. */
public final class DomesticRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(BuiltInRegistries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<DomesticFittingBlock>> TYPE=CODECS.register("domestic_fitting",()->DomesticFittingBlock.CODEC);
    public static final DeferredBlock<DomesticFittingBlock> FITTING=BLOCKS.registerBlock("domestic_fitting",DomesticFittingBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(.8F).noOcclusion().noLootTable().lightLevel(DomesticFittingBlock::light));
    private static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BES=DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE,TheOldestHouse.MOD_ID);
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<DomesticRecordBlock>> RECORD_TYPE=CODECS.register("domestic_record",()->DomesticRecordBlock.CODEC);
    public static final DeferredBlock<DomesticRecordBlock> RECORD=BLOCKS.registerBlock("domestic_record",DomesticRecordBlock::new,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(.5F).noOcclusion().noLootTable());
    public static final DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<DomesticRecordBlockEntity>> RECORD_ENTITY=BES.register("domestic_record",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(DomesticRecordBlockEntity::new,RECORD.get()).build(null));
    private static final Map<String,DeferredBlock<Block>> MATERIALS=new LinkedHashMap<>();
    static {
        for(String name:new String[]{"family_paper","student_paper","smoked_paper","rose_paper","parquet","linoleum","parquet_worn"})
            MATERIALS.put(name,BLOCKS.registerSimpleBlock("domestic_"+name,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(1).noLootTable()));
    }
    /** 0.4.824: what a reader may carry out of a drawer is its own object, not a renamed household staple. */
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    private static final Map<String,DeferredItem<net.minecraft.world.item.Item>> KEEPSAKES=new LinkedHashMap<>();
    static {
        for(String name:new String[]{"first_tooth","punch_card","bell_clapper","blue_thread","kit_photograph","birthday_card","school_portrait","coat_pattern"})
            KEEPSAKES.put(name,ITEMS.registerSimpleItem("domestic_"+name,new net.minecraft.world.item.Item.Properties().stacksTo(1)));
    }
    public static net.minecraft.world.item.Item keepsake(String name){var i=KEEPSAKES.get(name);if(i==null)throw new IllegalArgumentException(name);return i.get();}
    /** 0.4.824: the things that may be taken from a drawer on the House's plain ground (HouseDrawers), each its own object. */
    private static final Map<String,DeferredItem<net.minecraft.world.item.Item>> FINDS=new LinkedHashMap<>();
    static {
        for(String name:new String[]{"door_number","eyeglass_case","boot_brush","blanket_pin","thimble","shoehorn","lamp_pull","piton","pedometer","lens_cap","knotted_cord"})
            FINDS.put(name,ITEMS.registerSimpleItem("found_"+name,new net.minecraft.world.item.Item.Properties().stacksTo(1)));
    }
    public static net.minecraft.world.item.Item find(String name){var i=FINDS.get(name);if(i==null)throw new IllegalArgumentException(name);return i.get();}
    private DomesticRegistry(){}
    public static Block material(String name){var b=MATERIALS.get(name);if(b==null)throw new IllegalArgumentException(name);return b.get();}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);BES.register(bus);ITEMS.register(bus);}
}
