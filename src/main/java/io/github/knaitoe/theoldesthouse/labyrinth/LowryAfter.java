package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseCalendar;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;

/**
 * 0.4.778, Until Evening, part 8 (docs/UNTIL_EVENING_0_4_778.md): afterwards. Once, on a rare night at least three of the House's days
 * after a reader rode out of Lowry Transfer, they wake in a House bed to the loudspeaker's chime, far off and to them alone. Nothing
 * follows it.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class LowryAfter {
    private LowryAfter(){}
    /** The House's days after riding out before the first night it may come. */
    static final int AFTER=3;
    /** Own: the House day the reader rode out (LowryAccount.complete); whether the chime has come. */
    static final String OUT_DAY="OutDay",CHIMED="Chimed";

    /** Whether a House day is a rare night for this reader: one in seven, by the day and who they are. */
    public static boolean rare(UUID id,long day){return Math.floorMod(day*31+id.hashCode(),7)==0;}
    /** The chime, if this is its night: the reader rode out, it has not come, it is three days or more since, and the night is rare.
     * True when it came. */
    public static boolean chime(ServerPlayer p,long day){
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        if(!own.getBoolean("Completed")||own.getBoolean(CHIMED)||!own.contains(OUT_DAY)||day<own.getLong(OUT_DAY)+AFTER||!rare(p.getUUID(),day))return false;
        own.putBoolean(CHIMED,true);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(LowryRegistry.CHIME.get()),SoundSource.AMBIENT,
            p.getX(),p.getY(),p.getZ(),.2F,1F,p.getRandom().nextLong()));
        return true;
    }
    /** A House bed (HomeBed): a home bed in the reader's own world, or one of the manor's; not a bed out in the House past the manor,
     * nor in a world not their own. */
    public static boolean houseBed(ServerPlayer p){
        return (Artifacts.ownWorld(p)||io.github.knaitoe.theoldesthouse.house.HouseDays.isInManor(p))&&io.github.knaitoe.theoldesthouse.opening.HomeBed.asleepAtHomeOrInManor(p);
    }
    /** Waking in a House bed, after a night's sleep. */
    @SubscribeEvent public static void woke(PlayerWakeUpEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||e.wakeImmediately()||e.updateLevel()||!houseBed(p))return;
        chime(p,HouseCalendar.today(p.server));
    }
}
