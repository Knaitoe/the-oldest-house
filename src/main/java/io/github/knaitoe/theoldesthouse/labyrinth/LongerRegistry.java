package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.LaidBlock;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/**
 * 0.4.621, A Little Longer (docs/A_LITTLE_LONGER_PLAN.md): Rowan's shop and the flat above it. The soot brick and the parapet's coping,
 * the roof's felt, the shop's plaster and boards, the flat's paper and boards (0.4.839: and its front wall, brick on the street's side), the bathroom's tiles, the ceilings, the shopfront's
 * painted timber, the pavement, the House's corridor (its paper and runner), and the buildings round the yard that should not be there
 * (their brick, their lit and their dark windows); the one fitting block and the shop's front door. Drawn by tools/draw_longer_art.py.
 */
public final class LongerRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<net.minecraft.sounds.SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,TheOldestHouse.MOD_ID);
    private static BlockBehaviour.Properties fixed(Block like){return BlockBehaviour.Properties.ofFullCopy(like).strength(-1,3600000).noLootTable();}
    private static final Map<String,DeferredBlock<Block>> MATERIALS=new LinkedHashMap<>();
    public static final List<String> MATERIAL_NAMES=List.of("brick","coping","felt","plaster","boards","paper","front","flatboards","tile","ceiling",
        "shopfront","pavement","road","corridor","runner","facade","facade_lit","facade_dark","seam");
    private static final Set<String> WOOD=Set.of("boards","flatboards","shopfront","runner");
    static{for(String name:MATERIAL_NAMES){var props=fixed(WOOD.contains(name)?Blocks.OAK_PLANKS:Blocks.STONE);if(name.equals("facade_lit"))props=props.lightLevel(s->6);
        MATERIALS.put(name,BLOCKS.registerBlock("longer_"+name,p->name.equals("runner")?new LaidBlock(p):new Block(p),props));}}
    public static Block material(String name){var block=MATERIALS.get(name);if(block==null)throw new IllegalArgumentException(name);return block.get();}
    public static boolean material(net.minecraft.world.level.block.state.BlockState s){for(var b:MATERIALS.values())if(s.is(b.get()))return true;return false;}
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<LongerBlock>> FITTING_TYPE=CODECS.register("longer_fitting",()->LongerBlock.CODEC);
    public static final DeferredBlock<LongerBlock> FITTING=BLOCKS.registerBlock("longer_fitting",LongerBlock::new,fixed(Blocks.OAK_PLANKS).noOcclusion().lightLevel(LongerBlock::light));
    /** 0.4.839: the shop's own front door, a pane from the lock rail up with the rain on it; it had been a plain spruce door between the rain windows. */
    public static final DeferredBlock<DoorBlock> SHOP_DOOR=BLOCKS.register("longer_shop_door",()->new DoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType.OAK,fixed(Blocks.OAK_DOOR).noOcclusion()));
    private static DeferredHolder<net.minecraft.sounds.SoundEvent,net.minecraft.sounds.SoundEvent> sound(String id){return SOUNDS.register(id,()->net.minecraft.sounds.SoundEvent.createVariableRangeEvent(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,id)));}
    /** 0.4.622 (tools/generate_longer_audio.py): Rowan's five notes, hummed at the bench; a valve set's dial turned through the band. */
    public static final DeferredHolder<net.minecraft.sounds.SoundEvent,net.minecraft.sounds.SoundEvent> HUM=sound("longer.hum"),TUNING=sound("longer.tuning"),BURST=sound("longer.burst");
    /** 0.4.624 (tools/generate_longer_audio.py): the kettle coming to the boil and clicking off; tea poured; the toaster's spring. */
    public static final DeferredHolder<net.minecraft.sounds.SoundEvent,net.minecraft.sounds.SoundEvent> KETTLE=sound("longer.kettle"),POUR=sound("longer.pour"),TOASTER=sound("longer.toaster");
    /** 0.4.625 (tools/generate_longer_audio.py): the kitchen radio's tune, whole and turned down. */
    public static final DeferredHolder<net.minecraft.sounds.SoundEvent,net.minecraft.sounds.SoundEvent> TUNE=sound("longer.tune"),TUNE_LOW=sound("longer.tune_low");
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    private static net.minecraft.world.food.FoodProperties food(int n,float sat){return new net.minecraft.world.food.FoodProperties.Builder().nutrition(n).saturationModifier(sat).alwaysEdible().build();}
    /** 0.4.624, the kettle chapter: the cup without the crack, drunk (not eaten); the two slices, one of them burnt. Drawn by tools/draw_longer_art.py. */
    public static final DeferredItem<net.minecraft.world.item.Item> TEA=ITEMS.register("longer_tea",()->new net.minecraft.world.item.Item(new net.minecraft.world.item.Item.Properties().stacksTo(1).food(food(1,.2F))){
        @Override public net.minecraft.world.item.UseAnim getUseAnimation(net.minecraft.world.item.ItemStack s){return net.minecraft.world.item.UseAnim.DRINK;}
        @Override public net.minecraft.sounds.SoundEvent getEatingSound(){return net.minecraft.sounds.SoundEvents.GENERIC_DRINK;}});
    public static final DeferredItem<net.minecraft.world.item.Item> TOAST=ITEMS.register("longer_toast",()->new net.minecraft.world.item.Item(new net.minecraft.world.item.Item.Properties().stacksTo(1).food(food(3,.4F))));
    public static final DeferredItem<net.minecraft.world.item.Item> BURNT_TOAST=ITEMS.register("longer_burnt_toast",()->new net.minecraft.world.item.Item(new net.minecraft.world.item.Item.Properties().stacksTo(1).food(food(2,.2F))));
    private LongerRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);SOUNDS.register(bus);ITEMS.register(bus);}
}
