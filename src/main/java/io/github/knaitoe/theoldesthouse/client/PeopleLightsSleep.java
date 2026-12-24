package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces;
import io.github.knaitoe.theoldesthouse.labyrinth.NovelRooms;
import io.github.knaitoe.theoldesthouse.labyrinth.PeopleLights;
import io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsRest;
import io.github.knaitoe.theoldesthouse.labyrinth.SceneInstances;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/**
 * 0.4.830, asleep in the People Lights house (labyrinth.PeopleLights), where nobody lies in a bed the game knows of:
 * <ul>
 * <li>Whoever sees a reader asleep there sees them lie on top of the bed, or the boards, they were laid on, and along it (PeopleLightsRest, PeopleLightsBedMixin).</li>
 * <li>On the reader's own screen their eyes are where their head lies until they wake. They had opened them standing.</li>
 * </ul>
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class PeopleLightsSleep {
    /** The game draws a sleeper this far below where they are, for a bed's sheets; here they are on top of what they lie on. */
    private static final float SUNK=.125F;
    private static LocalPlayer lying;private static int ticks;
    private PeopleLightsSleep(){}

    /** For so many ticks, or until they are told that they are awake. */
    public static void accept(int value){
        var me=Minecraft.getInstance().player;if(me==null)return;
        if(value<=0){rise();return;}
        if(me.getForcedPose()!=null&&me.getForcedPose()!=Pose.SLEEPING)return;
        lying=me;ticks=value;me.setForcedPose(Pose.SLEEPING);me.setPose(Pose.SLEEPING);me.refreshDimensions();
    }
    private static void rise(){
        var me=lying;lying=null;ticks=0;if(me==null||me.getForcedPose()!=Pose.SLEEPING)return;
        me.setForcedPose(null);me.refreshDimensions();
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        if(lying!=null&&(--ticks<=0||Minecraft.getInstance().player!=lying||!lying.isAlive()))rise();
    }
    @SubscribeEvent public static void left(ClientPlayerNetworkEvent.LoggingOut e){lying=null;ticks=0;}
    @SubscribeEvent public static void hand(RenderHandEvent e){if(lying!=null)e.setCanceled(true);}

    /** The way the head of a reader asleep in the house points, by the place they lie in; null for anybody else. */
    @Nullable public static Direction head(LivingEntity who){
        if(!(who instanceof Player)||who.getPose()!=Pose.SLEEPING||who.getSleepingPos().isPresent()||!HouseSightlineState.hasOrigin()||!who.level().dimension().equals(NovelRooms.dimension(PeopleLights.PLACE)))return null;
        var b=LabyrinthPlaces.base(SceneInstances.originAt(HouseSightlineState.origin(),who.blockPosition()),PeopleLights.PLACE);
        return b==null?null:PeopleLightsRest.head(who.position().subtract(b.getX(),b.getY(),b.getZ()));
    }
    @SubscribeEvent public static void before(RenderPlayerEvent.Pre e){if(head(e.getEntity())!=null)e.getPoseStack().translate(0,SUNK*e.getEntity().getScale(),0);}
    @SubscribeEvent public static void after(RenderPlayerEvent.Post e){if(head(e.getEntity())!=null)e.getPoseStack().translate(0,-SUNK*e.getEntity().getScale(),0);}
}
