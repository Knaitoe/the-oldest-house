package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.781, the Tether Clip's saves (docs/TETHER_0_4_781.md, from docs/superpowers/specs/2026-12-06-tether-design.md, The Tether Clip):
 * once a House day, a fall that would kill the clip's owner is caught.
 * <p>
 * Where it acts ({@link #acts}): out in the world, and in the House's halls and on its great staircase; never within a story, where a
 * scene already catches or caps its own falls ({@link #catchesFalls}), or in the finale. The last solid block each player stood on where
 * it acts is kept in memory ({@link #STOOD}), not across restarts: after one, the first step on solid ground sets it again.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class TetherClip {
    private TetherClip(){}
    /** A block a player stood on, and the level it is in. */
    public record Stood(ResourceKey<Level> level,BlockPos pos){}
    /** In memory: the last solid block each player stood on where the clip acts. */
    static final Map<UUID,Stood> STOOD=new HashMap<>();

    /**
     * Whether the clip acts for this player where they are: a living player, not in creative or watching, either out of the House or in
     * its halls (the House's interior, in no story, no scene's own place, nothing that catches its own falls, and not in the finale).
     */
    public static boolean acts(ServerPlayer p){
        if(!p.isAlive()||p.isSpectator()||p.isCreative())return false;
        var dimension=p.level().dimension();
        if(!HouseDimensions.isHouseDimension(dimension))return true;
        if(!dimension.equals(HouseDimensions.INTERIOR))return false;
        if(LiteraryVignettes.current(p)!=null||NovelVignettes.current(p)!=null||HotelVignette.current(p)!=null||ClassicsVignettes.current(p)!=null)return false;
        if(LiteraryCopies.placeAt(p.server,p.blockPosition())!=null)return false;
        var origin=HouseSavedData.get(p.server).houseOrigin();var place=origin==null?null:LabyrinthPlaces.placeAt(origin,p.blockPosition());
        if(place!=null&&place.isVignette()||catchesFalls(place))return false;
        return !FinaleProgress.committed(FinaleProgress.phase(p.server,p.getUUID()));
    }
    /** Whether a place catches its own falls (the dark halls' edge, the Sphinx stair) or caps them (the hazard rooms). */
    public static boolean catchesFalls(@Nullable LabyrinthPlace place){
        return place==LabyrinthPlace.DARK_EDGE||place==SphinxStair.PLACE||HazardVariety.added(place);
    }

    /** Notes the block under a player standing on solid ground, where the clip acts: not in water, on a ladder or riding. */
    public static void track(ServerPlayer p){
        if(!p.onGround()||p.isPassenger()||p.onClimbable()||p.isInWater()||p.isInLava()||!p.level().getFluidState(p.blockPosition()).isEmpty())return;
        var l=p.level();var pos=p.getOnPos();
        var was=STOOD.get(p.getUUID());if(was!=null&&was.pos().equals(pos)&&was.level().equals(l.dimension()))return;
        if(!l.getBlockState(pos).isFaceSturdy(l,pos,Direction.UP)||!acts(p))return;
        STOOD.put(p.getUUID(),new Stood(l.dimension(),pos.immutable()));
    }
    /** The last solid block the player stood on where the clip acts; null before the first. */
    public static @Nullable Stood stood(ServerPlayer p){return STOOD.get(p.getUUID());}
    /** A player gone from the game: their last block is forgotten. */
    public static void forget(ServerPlayer p){STOOD.remove(p.getUUID());}

    /** Every player each server tick, as Tether moves its readers: a player's own tick is not run for every player. */
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){for(var p:List.copyOf(e.getServer().getPlayerList().getPlayers()))track(p);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)forget(p);}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){STOOD.clear();}
}
