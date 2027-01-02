package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.LaidBlock;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/**
 * 0.4.228, Vacant Possession (docs/VACANT_POSSESSION_0_4_228.md): the flat's wallpaper, boards (and the boards the rug kept new),
 * plaster, the stair's carpet and the landing's lino, the building's brick, the street's pavement, road and kerb, the van's panels,
 * wheels and floor; the one fitting block; and the piece in the reader's arms while it is carried. Drawn by tools/draw_vacant_art.py.
 */
public final class VacantRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static BlockBehaviour.Properties fixed(Block like){return BlockBehaviour.Properties.ofFullCopy(like).strength(-1,3600000).noLootTable();}
    private static final Map<String,DeferredBlock<Block>> MATERIALS=new LinkedHashMap<>();
    public static final List<String> MATERIAL_NAMES=List.of("wallpaper","boards","boards_new","plaster","stair_carpet","lino","brick","pavement","road","kerb","van_panel","van_wheel","van_floor");
    static{for(String name:MATERIAL_NAMES)MATERIALS.put(name,BLOCKS.registerBlock("vacant_"+name,p->name.equals("stair_carpet")?new LaidBlock(p):new Block(p),fixed(name.startsWith("boards")||name.equals("stair_carpet")?Blocks.OAK_PLANKS:name.startsWith("van")?Blocks.IRON_BLOCK:Blocks.STONE)));}
    public static Block material(String name){var block=MATERIALS.get(name);if(block==null)throw new IllegalArgumentException(name);return block.get();}
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<VacantBlock>> FITTING_TYPE=CODECS.register("vacant_fitting",()->VacantBlock.CODEC);
    public static final DeferredBlock<VacantBlock> FITTING=BLOCKS.registerBlock("vacant_fitting",VacantBlock::new,fixed(Blocks.OAK_PLANKS).noOcclusion().lightLevel(VacantBlock::light));
    /** A piece of the tenant's furniture in the reader's arms: drawn as the piece itself (custom model data, one to nine). */
    public static final DeferredItem<Item> PIECE=ITEMS.registerSimpleItem("vacant_piece",new Item.Properties().stacksTo(1));
    private static final DeferredRegister<net.minecraft.world.entity.EntityType<?>> TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,TheOldestHouse.MOD_ID);
    /** 0.4.811: the piece out in the world, full size, while someone has hold of it (VacantPiece). */
    // The carried piece uses a player-width collision core so it can clear an open vanilla door.
    // The renderer still draws the full furniture model; solid walls remain collidable.
    public static final DeferredHolder<net.minecraft.world.entity.EntityType<?>,net.minecraft.world.entity.EntityType<VacantPiece>> PIECE_ENTITY=TYPES.register("vacant_piece",
        ()->net.minecraft.world.entity.EntityType.Builder.<VacantPiece>of(VacantPiece::new,net.minecraft.world.entity.MobCategory.MISC).sized(.6F,.8F).clientTrackingRange(10).updateInterval(1).noSave().build("vacant_piece"));
    private VacantRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);ITEMS.register(bus);TYPES.register(bus);}
}
