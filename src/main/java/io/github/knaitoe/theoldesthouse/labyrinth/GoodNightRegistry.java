package io.github.knaitoe.theoldesthouse.labyrinth;

import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 0.4.810, A Good Night Out (GoodNightOut, docs/GOOD_NIGHT_OUT_0_4_810.md): the club's fittings (ClubBlock, drawn by
 * tools/draw_good_night_out.py), Daniel (DanielEntity, drawn by tools/draw_daniel.py), and the evening's sounds (tools/generate_good_night_out_audio.py).
 */
public final class GoodNightRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TheOldestHouse.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Block>> CODECS=DeferredRegister.create(Registries.BLOCK_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,TheOldestHouse.MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,TheOldestHouse.MOD_ID);
    private static BlockBehaviour.Properties fixed(Block like){return BlockBehaviour.Properties.ofFullCopy(like).strength(-1,3600000).noLootTable();}
    public static final DeferredHolder<MapCodec<? extends Block>,MapCodec<ClubBlock>> FITTING_TYPE=CODECS.register("club_fitting",()->ClubBlock.CODEC);
    public static final DeferredBlock<ClubBlock> FITTING=BLOCKS.registerBlock("club_fitting",ClubBlock::new,fixed(Blocks.DARK_OAK_PLANKS).noOcclusion().lightLevel(ClubBlock::light));
    public static final DeferredHolder<EntityType<?>,EntityType<DanielEntity>> DANIEL=TYPES.register("daniel",()->EntityType.Builder.<DanielEntity>of(DanielEntity::new,MobCategory.MISC)
        .sized(.6F,1.85F).clientTrackingRange(10).updateInterval(1).build("daniel"));
    /** The man's face, flung off by the beast, and the blood where he changed (DanielFace). */
    public static final DeferredHolder<EntityType<?>,EntityType<DanielFace>> FACE=TYPES.register("daniel_face",()->EntityType.Builder.<DanielFace>of(DanielFace::new,MobCategory.MISC)
        .sized(.4F,.4F).clientTrackingRange(8).updateInterval(1).build("daniel_face"));
    private static DeferredHolder<SoundEvent,SoundEvent> sound(String id){return SOUNDS.register(id,()->SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,id)));}
    /** The dance hall's music and its heavier turn; Daniel's laugh, his change, his breath, snarl, roar and whimper; furniture and a
     *  speaker smashed; the woods; the bartender counting the till. */
    public static final DeferredHolder<SoundEvent,SoundEvent> HALL=sound("good_night.hall"),PRESSURE=sound("good_night.pressure"),LAUGH=sound("good_night.laugh"),
        CHANGE=sound("good_night.change"),BREATH=sound("good_night.breath"),SNARL=sound("good_night.snarl"),ROAR=sound("good_night.roar"),WHIMPER=sound("good_night.whimper"),
        SMASH=sound("good_night.smash"),SPEAKER=sound("good_night.speaker"),WOODS=sound("good_night.woods"),TILL=sound("good_night.till");
    /** The music again, once for each speaker (the same recordings), so that a smashed speaker can be stopped by itself. */
    private static final List<DeferredHolder<SoundEvent,SoundEvent>> HALL_AT=List.of(sound("good_night.hall_0"),sound("good_night.hall_1"),sound("good_night.hall_2"),sound("good_night.hall_3")),
        PRESSURE_AT=List.of(sound("good_night.pressure_0"),sound("good_night.pressure_1"),sound("good_night.pressure_2"),sound("good_night.pressure_3"));
    public static SoundEvent music(int speaker,boolean hall){return (hall?HALL_AT:PRESSURE_AT).get(speaker).get();}
    private GoodNightRegistry(){}
    public static void register(IEventBus bus){CODECS.register(bus);BLOCKS.register(bus);TYPES.register(bus);SOUNDS.register(bus);bus.addListener(GoodNightRegistry::attributes);}
    private static void attributes(EntityAttributeCreationEvent e){e.put(DANIEL.get(),DanielEntity.attributes().build());}
}
