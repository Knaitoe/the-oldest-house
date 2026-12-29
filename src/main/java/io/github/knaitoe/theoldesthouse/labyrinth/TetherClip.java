package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseCalendar;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import io.github.knaitoe.theoldesthouse.network.TetherClipPayload;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.781, the Tether Clip's saves (docs/TETHER_0_4_781.md, from docs/design/specs/2026-12-06-tether-design.md, The Tether Clip):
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
    /** Whether a place catches its own falls (the dark halls' edge, the Sphinx stair) or caps them (the hazard rooms, and since 0.4.851 the House's first eight halls of the kind). */
    public static boolean catchesFalls(@Nullable LabyrinthPlace place){
        return place==LabyrinthPlace.DARK_EDGE||place==SphinxStair.PLACE||HazardVariety.softens(place);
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
    /** How far back the line takes a reader to their last solid block, in blocks across the ground (however far they fell); farther,
     * they are set down on the ground below. */
    public static final int REACH=64;
    private static CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),Tether.PLACE);}
    /** Whether today's save is spent: one save a House day, inside and outside alike ({@code "ClipDay"} in the reader's Tether record). */
    public static boolean spentToday(ServerPlayer p){var own=own(p);return own.contains("ClipDay")&&own.getLong("ClipDay")==HouseCalendar.today(p.server);}
    /** Whether a lethal fall here would be caught: where the clip acts, carrying their own, with today's save unspent. */
    private static boolean ready(ServerPlayer p){return acts(p)&&Keepsakes.carries(p,Tether.PLACE,"Clip")&&!spentToday(p);}

    /** A fall that would kill, or flying into a wall that would, golden hearts counted: caught, ahead of the Strip (Keepsakes.getUp,
     * lowest), which the hearts come off after. An ender pearl's landing hurts as a fall does, but it is a throw: left alone. 0.4.826: a
     * fall is whatever the game counts as one, and landing on a dripstone spike has a name of its own. */
    @SubscribeEvent(priority=EventPriority.LOW) public static void fall(LivingDamageEvent.Pre e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!e.getSource().is(DamageTypeTags.IS_FALL)&&!e.getSource().is(DamageTypes.FLY_INTO_WALL))return;
        if(e.getSource().is(DamageTypes.FALL)&&Long.valueOf(p.server.getTickCount()).equals(PEARLED.get(p.getUUID())))return;
        if(e.getNewDamage()<p.getHealth()+p.getAbsorptionAmount()||!ready(p))return;
        e.setNewDamage(0);save(p,false);
    }
    /** The server tick on which each player's ender pearl last landed; its landing's hurt comes in that tick. */
    private static final Map<UUID,Long> PEARLED=new HashMap<>();
    @SubscribeEvent public static void pearl(EntityTeleportEvent.EnderPearl e){PEARLED.put(e.getPlayer().getUUID(),(long)e.getPlayer().server.getTickCount());}

    /**
     * What the saved reader's own client does with a save (client.TetherClient.pulled): every sound but their breathing is cut for
     * {@link #CUT} ticks; outside, the dark comes in over {@link #BLINK_IN} ticks, holds {@link #BLINK_HOLD} and goes over
     * {@link #BLINK_OUT}; and a taut line holds for {@link #TAUT} ticks, {@link #TAUT_LENGTH} blocks long, raised {@link #TAUT_RISE}
     * degrees.
     */
    public static final int CUT=20,BLINK_IN=4,BLINK_HOLD=6,BLINK_OUT=10,TAUT=40;
    public static final double TAUT_LENGTH=12,TAUT_RISE=50;
    /** Whether a save outside leaves the reader's line taut for a moment: about one in four. */
    public static boolean taut(RandomSource r){return r.nextInt(4)==0;}
    /** How dark the blink is, from 0 to 1, a number of ticks after the save. */
    public static float blink(float ticks){
        if(ticks<=0)return 0;if(ticks<BLINK_IN)return ticks/BLINK_IN;if(ticks<BLINK_IN+BLINK_HOLD)return 1;
        float out=ticks-BLINK_IN-BLINK_HOLD;return out<BLINK_OUT?1-out/BLINK_OUT:0;
    }
    /** The taut line, from the reader's waist: up and away the way they face (flattened), raised to {@link #TAUT_RISE} degrees. */
    public static Vec3 tautLine(float yaw){
        double r=Math.toRadians(yaw),rise=Math.toRadians(TAUT_RISE);
        return new Vec3(-Math.sin(r)*Math.cos(rise),Math.sin(rise),Math.cos(r)*Math.cos(rise)).scale(TAUT_LENGTH);
    }

    /** Where the line sets a reader down: a level and their feet. */
    private record Spot(ServerLevel level,Vec3 at){}
    /**
     * The save: today's spent, the fall and its speed gone, and the reader standing where the line takes them, facing as they were.
     * Outside the House that is the last solid block within {@link #REACH}, if it still bears them with room over it; else the first
     * ground down from where they are (not below the world's floor); else the last solid block wherever it is, as before; else where
     * they would wake. In the House, the House takes them back to the last door they
     * came through (LabyrinthDoors.sendBack), which may not open where it did; with no way back they stay where they are, unhurt, or,
     * below the floor, go to their last solid block. True when they were moved, or are being.
     */
    public static boolean save(ServerPlayer p,boolean below){
        var own=own(p);own.putLong("ClipDay",HouseCalendar.today(p.server));LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),Tether.PLACE,own);
        boolean outside=!HouseDimensions.isHouseDimension(p.level().dimension());
        HousePackets.send(p,new TetherClipPayload(outside&&taut(p.getRandom()),outside));
        still(p);
        if(HouseDimensions.isHouseDimension(p.level().dimension())){
            // 0.4.826: sendBack takes a reader with no way back to the labyrinth's first hall, which is no place for one who fell in the manor.
            if(LabyrinthData.get(p.server).peekReturn(p.getUUID())!=null&&LabyrinthDoors.sendBack(p,6,4,12,q->{}))return true;
            if(!below)return false;
        }
        var to=where(p,below);p.teleportTo(to.level(),to.at().x,to.at().y,to.at().z,p.getYRot(),p.getXRot());still(p);
        return true;
    }
    private static void still(ServerPlayer p){p.resetFallDistance();p.setDeltaMovement(Vec3.ZERO);if(p.isFallFlying())p.stopFallFlying();p.hurtMarked=true;}
    /** Each step's block must still bear them, with room over it ({@link #standable}); else the next step. */
    private static Spot where(ServerPlayer p,boolean below){
        var l=p.serverLevel();var s=stood(p);
        if(s!=null&&s.level().equals(l.dimension())&&Math.hypot(s.pos().getX()+.5-p.getX(),s.pos().getZ()+.5-p.getZ())<=REACH&&standable(p,l,s.pos()))return on(l,s.pos());
        if(!below){var ground=groundBelow(p,l);if(ground!=null)return on(l,ground);}
        var there=s==null?null:p.server.getLevel(s.level());if(there!=null&&standable(p,there,s.pos()))return on(there,s.pos());
        var wake=p.findRespawnPositionAndUseSpawnBlock(true,DimensionTransition.DO_NOTHING);return new Spot(wake.newLevel(),wake.pos());
    }
    /** Whether a reader can be set down on a block: a top that bears weight, no fluid where they would stand, and room for them. */
    static boolean standable(ServerPlayer p,ServerLevel l,BlockPos block){
        if(!l.isInWorldBounds(block)||!l.getBlockState(block).isFaceSturdy(l,block,Direction.UP))return false;
        var feet=block.above();if(!l.getFluidState(feet).isEmpty()||!l.getFluidState(feet.above()).isEmpty())return false;
        return l.noCollision(p,p.getDimensions(Pose.STANDING).makeBoundingBox(Vec3.atBottomCenterOf(feet)));
    }
    /** The first block down from where the reader is that they can be set down on, never the top of the column (a roof, in the
     * Nether); null over the void. */
    private static @Nullable BlockPos groundBelow(ServerPlayer p,ServerLevel l){
        for(var at=p.blockPosition().mutable();at.getY()>=l.getMinBuildHeight();at.move(Direction.DOWN))if(standable(p,l,at))return at.immutable();
        return null;
    }
    private static Spot on(ServerLevel l,BlockPos block){return new Spot(l,Vec3.atBottomCenterOf(block.above()));}
    /** A player gone from the game: their last block is forgotten. */
    public static void forget(ServerPlayer p){STOOD.remove(p.getUUID());}

    /** Every player each server tick, as Tether moves its readers: a player's own tick is not run for every player. */
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){for(var p:List.copyOf(e.getServer().getPlayerList().getPlayers()))tick(p);}
    /** The last block noted; and a reader passing below the world's floor is saved before the void can hurt them. */
    private static void tick(ServerPlayer p){track(p);if(p.getY()<p.level().getMinBuildHeight()&&ready(p))save(p,true);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p){forget(p);PEARLED.remove(p.getUUID());}}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){STOOD.clear();PEARLED.clear();}
}
