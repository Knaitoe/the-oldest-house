package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import com.google.common.collect.MapMaker;
import java.util.Map;
import java.util.Optional;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Native passengers do not auto-duck for a ceiling. Match the real body, eyes and seated reach. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class CanoeRiderPose {
    /**
     * What pose each body was held in before it ducked. 0.4.830: by the body itself, not by what it equals. In a game of one the reader's body
     * on their screen and their body on the server count as equal; kept in one place for both, the first out from under the roof took it, and
     * the other then kept its own duck as what it had been before, for good.
     */
    private static final Map<Player,Optional<Pose>> PREVIOUS=new MapMaker().weakKeys().makeMap();
    private CanoeRiderPose(){}
    public static void apply(Player player,boolean low){
        if(low&&player.isAlive()&&!player.isSpectator()){
            PREVIOUS.putIfAbsent(player,Optional.ofNullable(player.getForcedPose()));
            player.setSwimming(false);player.setForcedPose(Pose.CROUCHING);player.setPose(Pose.CROUCHING);player.refreshDimensions();
        }else{
            var kept=PREVIOUS.remove(player);if(kept==null)return;
            var old=kept.orElse(null);player.setForcedPose(old);player.setPose(old==null?Pose.STANDING:old);player.refreshDimensions();
        }
    }
    /** 0.4.560: Tess (or Theo) in the back of the canoe ducks under the culvert's roof as a reader does, and sits up after it. */
    public static void duck(LiteraryActor actor,boolean low){
        var want=low&&actor.isAlive()?Pose.CROUCHING:Pose.STANDING;
        if(actor.getPose()!=want){actor.setPose(want);actor.refreshDimensions();}
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        var player=event.getEntity();apply(player,player.getVehicle() instanceof LakeHouseCanoe canoe&&canoe.underLowRoof());
    }
}
