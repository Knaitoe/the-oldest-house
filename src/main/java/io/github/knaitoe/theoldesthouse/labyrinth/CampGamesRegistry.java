package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): the camp's two games, table tennis and archery: the table and the target, which are ordinary things that can
 * be broken and moved, what each lends its players, and the plans they are built from. Art by tools/draw_camp_games.py, sounds by
 * tools/generate_camp_games_audio.py.
 */
public final class CampGamesRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES=DeferredRegister.create(Registries.ENTITY_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,TheOldestHouse.MOD_ID);
    private static BlockBehaviour.Properties like(Block b){return BlockBehaviour.Properties.ofFullCopy(b).noOcclusion().pushReaction(PushReaction.DESTROY);}

    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<TableTennisBlock>> TABLE_TYPE=CODECS.register("table_tennis_table",()->TableTennisBlock.CODEC);
    public static final DeferredBlock<TableTennisBlock> TABLE=BLOCKS.registerBlock("table_tennis_table",TableTennisBlock::new,like(Blocks.OAK_PLANKS).strength(2F,3F));
    public static final DeferredItem<BedItem> TABLE_ITEM=ITEMS.register("table_tennis_table",()->new BedItem(TABLE.get(),new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<TableTennisBlockEntity>> TABLE_ENTITY=BLOCK_ENTITIES.register("table_tennis_table",
        ()->BlockEntityType.Builder.of(TableTennisBlockEntity::new,TABLE.get()).build(null));
    /** The paddles, red for the near end and black for the far one. */
    public static final DeferredItem<PaddleItem> PADDLE_RED=ITEMS.register("table_tennis_paddle_red",()->new PaddleItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<PaddleItem> PADDLE_BLACK=ITEMS.register("table_tennis_paddle_black",()->new PaddleItem(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<ArcheryTargetBlock>> TARGET_TYPE=CODECS.register("archery_target",()->ArcheryTargetBlock.CODEC);
    public static final DeferredBlock<ArcheryTargetBlock> TARGET=BLOCKS.registerBlock("archery_target",ArcheryTargetBlock::new,like(Blocks.HAY_BLOCK).strength(1F,2F));
    public static final DeferredItem<BedItem> TARGET_ITEM=ITEMS.register("archery_target",()->new BedItem(TARGET.get(),new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<ArcheryTargetBlockEntity>> TARGET_ENTITY=BLOCK_ENTITIES.register("archery_target",
        ()->BlockEntityType.Builder.of(ArcheryTargetBlockEntity::new,TARGET.get()).build(null));
    /** The range's bows, by the color of their feathers. */
    public static final DeferredItem<RangeBowItem> BOW_RED=ITEMS.register("range_bow_red",()->new RangeBowItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<RangeBowItem> BOW_BLUE=ITEMS.register("range_bow_blue",()->new RangeBowItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<EntityType<?>,EntityType<RangeArrow>> ARROW=ENTITIES.register("range_arrow",
        ()->EntityType.Builder.<RangeArrow>of(RangeArrow::new,MobCategory.MISC).sized(.3F,.3F).eyeHeight(.13F).clientTrackingRange(6).updateInterval(1).build("range_arrow"));

    /** The two plans, and the recipes they teach, named for what they make. */
    public static final DeferredItem<CampPlanItem> TABLE_PLAN=ITEMS.register("table_tennis_plan",()->new CampPlanItem(new Item.Properties().stacksTo(1),CampPlanItem.Plan.TABLE_TENNIS));
    public static final DeferredItem<CampPlanItem> TARGET_PLAN=ITEMS.register("archery_plan",()->new CampPlanItem(new Item.Properties().stacksTo(1),CampPlanItem.Plan.ARCHERY));
    public static CampPlanItem plan(CampPlanItem.Plan p){return p==CampPlanItem.Plan.ARCHERY?TARGET_PLAN.get():TABLE_PLAN.get();}
    public static ResourceLocation recipe(CampPlanItem.Plan p){return ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,p.makes);}

    private static DeferredHolder<SoundEvent,SoundEvent> sound(String id){return SOUNDS.register(id,()->SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,id)));}
    /** The ball on a paddle, on the table, in the net and on the floor, and a paddle taken up or put down. */
    public static final DeferredHolder<SoundEvent,SoundEvent> TENNIS_HIT=sound("table_tennis.hit"),TENNIS_TABLE=sound("table_tennis.table"),TENNIS_NET=sound("table_tennis.net"),
        TENNIS_FLOOR=sound("table_tennis.floor"),TENNIS_PADDLE=sound("table_tennis.paddle");
    /** A bow drawn and loosed, an arrow into the straw, one into anything else, and an end's arrows pulled. */
    public static final DeferredHolder<SoundEvent,SoundEvent> BOW_DRAW=sound("archery.draw"),BOW_LOOSE=sound("archery.loose"),ARROW_STRAW=sound("archery.straw"),
        ARROW_WIDE=sound("archery.wide"),ARROWS_PULLED=sound("archery.pull");
    /** A sheet taken off its nail. */
    public static final DeferredHolder<SoundEvent,SoundEvent> PLAN_TAKEN=sound("camp_plan.taken");

    private CampGamesRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);ITEMS.register(bus);BLOCK_ENTITIES.register(bus);ENTITIES.register(bus);SOUNDS.register(bus);}
}
