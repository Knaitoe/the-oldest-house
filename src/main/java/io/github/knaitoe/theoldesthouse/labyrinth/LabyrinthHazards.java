package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseInternalTeleport;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseWatchers;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Physical and perceptual gray-space hazards.
 *
 * None is designed as an instant execution. They cost breath, health, food,
 * time, light, orientation or confidence, so surviving several is the actual
 * threat of remaining lost.
 */
public final class LabyrinthHazards {
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final BlockState WALL = Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState();
    private static final BlockState FLOOR = Blocks.SMOOTH_STONE.defaultBlockState();
    private static final BlockState CEILING = Blocks.STONE.defaultBlockState();
    /** 0.4.839: the flooded passage and the broken walkway are of stone, and wear the stone halls' own (StoneFinish), laid from these. */
    private static final BlockState BRICK = Blocks.STONE_BRICKS.defaultBlockState();
    private static final BlockState FLAG = Blocks.POLISHED_ANDESITE.defaultBlockState();

    /** Where the two ladders stand in the trench of the hall that pulls sideways. */
    private static final int[] DRIFT_LADDERS = {-10, -20};
    private static final int COMPRESSION_TRIGGER_Z = -4;
    private static final int COMPRESSION_START_Z = -5;
    private static final int COMPRESSION_END_Z = -24;
    private static final int OUTER_CLOSE_TICKS = 30;
    private static final int INNER_CLOSE_TICKS = 75;

    /** How often the false distance repeats: three of its lamps. */
    static final int FALSE_DISTANCE_REPEATS = 18;
    private static final Map<UUID, Integer> FALSE_DISTANCE_LAPS = new HashMap<>();
    private static final Map<UUID, Long> FALSE_DISTANCE_COOLDOWN = new HashMap<>();
    private static final Map<BlockPos, Long> SINK_LIGHTS = new HashMap<>();
    private static final Map<UUID, Long> NEXT_PRESSURE_HIT = new HashMap<>();
    /** When whoever is in the hall that pulls sideways was last on one of its ladders. */
    private static final Map<UUID, Long> DRIFT_CLIMBED = new HashMap<>();

    private static long compressionStarted = -1L;
    private static int compressionStage;
    private static int movingDoorIndex;
    private static long movingDoorNextTick;

    private static final BlockPos[] MOVING_DOORS = {
            new BlockPos(0, 0, -15),
            new BlockPos(-8, 0, -8),
            new BlockPos(8, 0, -8)
    };
    private static final Direction[] MOVING_FACING = {
            Direction.SOUTH,
            Direction.EAST,
            Direction.WEST
    };

    private LabyrinthHazards() {
    }

    // ---------------------------------------------------------------------
    // Existing physical hazards

    public static void buildFloodedPassage(ServerLevel level, BlockPos base) {
        LabyrinthBuilder.room(level, base, -7, 7, 5, -27, -1, BRICK, FLAG, BRICK);
        // The damp stands as high in the stone as the water, and in places higher.
        for(int x=-7;x<=7;x++)for(int z=-26;z<=-3;z++)for(int y=-2;y<=5;y++)BuildBlocks.set(level,base.offset(x,y,z),y==-2?FLAG:LakeHouseShore.drift(x,z+3*y,4,8392)>.36+.12*y?Blocks.MOSSY_STONE_BRICKS.defaultBlockState():BRICK,FLAGS);
        for(BlockPos feet:floodRoute(base)){
            BuildBlocks.set(level,feet,Blocks.WATER.defaultBlockState(),FLAGS);
            if(feet.getZ()!=base.getZ()-27)BuildBlocks.set(level,feet.above(),Blocks.WATER.defaultBlockState(),FLAGS);
            BuildBlocks.set(level,feet.below(),FLAG,FLAGS);
        }
        // The channels sit below the dry vestibule, so source water cannot wash through a door.
        for(int z:new int[]{-3,-27})for(int x=0;x<=1;x++){
            BuildBlocks.set(level,base.offset(x,-3,z),FLAG,FLAGS);
            for(int y=-2;y<=3;y++)BuildBlocks.set(level,base.offset(x,y,z),y<0?Blocks.WATER.defaultBlockState():Blocks.AIR.defaultBlockState(),FLAGS);
        }
        // Stone round both of the deep ends too: under the floors beside them there is only the filling of the ground.
        for(int end:new int[]{-3,-27})for(int x=-1;x<=2;x++)for(int z=end-1;z<=end+1;z++)for(int y=-3;y<=-2;y++){
            var at=base.offset(x,y,z);if(!BuildBlocks.state(level,at).is(Blocks.WATER))BuildBlocks.set(level,at,BRICK,FLAGS);
        }
        for(BlockPos pocket:floodAir(base)){
            for(int x=0;x<=1;x++)for(int z=0;z<=1;z++)for(int y=-1;y<=5;y++)BuildBlocks.set(level,pocket.offset(x,y,z),y<2?Blocks.WATER.defaultBlockState():Blocks.AIR.defaultBlockState(),FLAGS);
            LabyrinthBuilder.hangLantern(level,pocket.above(5),true);
        }
        LabyrinthBuilder.entrance(level, base, BRICK, FLAG, BRICK);
        LabyrinthBuilder.doors(level, base, LabyrinthPlace.FLOODED_PASSAGE);
        BuildBlocks.set(level, base.offset(0, -1, -28), FLAG, FLAGS);
        ScenePlaytestRepairs.flooded(level,base);
        StoneFinish.finish(level, base, LabyrinthPlace.FLOODED_PASSAGE);
        var d=LabyrinthData.get(level.getServer());var state=d.state("water_trial_0427");state.putBoolean(Long.toString(base.asLong()),true);d.setState("water_trial_0427",state);
    }
    public static List<BlockPos> floodAir(BlockPos base){return List.of(base.offset(-6,0,-24),base.offset(0,0,-14),base.offset(6,0,-17));}
    public static List<BlockPos> floodRoute(BlockPos base){
        int[][] corners={{0,-3},{-6,-3},{-6,-24},{-3,-24},{-3,-6},{0,-6},{0,-22},{3,-22},{3,-9},{6,-9},{6,-26},{0,-26},{0,-27}};
        var route=new java.util.ArrayList<BlockPos>();
        for(int i=0;i<corners.length-1;i++){int x=corners[i][0],z=corners[i][1];while(x!=corners[i+1][0]||z!=corners[i+1][1]){route.add(base.offset(x,-1,z));x+=Integer.signum(corners[i+1][0]-x);z+=Integer.signum(corners[i+1][1]-z);}}
        route.add(base.offset(0,-1,-27));return List.copyOf(route);
    }

    public static void buildFracturedWalkway(ServerLevel level, BlockPos base) {
        LabyrinthBuilder.room(level, base, -3, 3, 10, -27, -1, BRICK, FLAG, BRICK);
        for (int step = 0; step <= 6; step++) {
            int z = -2 - step;
            for (int x = -1; x <= 1; x++) {
                level.setBlock(
                        base.offset(x, step, z),
                        Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH),
                        FLAGS
                );
            }
        }
        for (int z = -9; z >= -11; z--) {
            for (int x = -1; x <= 1; x++) {
                level.setBlock(base.offset(x, 6, z), Blocks.STONE_BRICKS.defaultBlockState(), FLAGS);
            }
        }
        for (int z = -15; z >= -27; z--) {
            for (int x = -1; x <= 1; x++) {
                level.setBlock(base.offset(x, 6, z), Blocks.STONE_BRICKS.defaultBlockState(), FLAGS);
            }
        }
        for (int step = 0; step <= 6; step++) {
            level.setBlock(
                    base.offset(2, step, -19 - step),
                    Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH),
                    FLAGS
            );
        }
        LabyrinthBuilder.hangLantern(level, base.offset(0, 10, -10), true);
        LabyrinthBuilder.hangLantern(level, base.offset(0, 10, -22), true);
        LabyrinthBuilder.entrance(level, base, BRICK, FLAG, BRICK);
        LabyrinthBuilder.doors(level, base, LabyrinthPlace.FRACTURED_WALKWAY);
        // Its ceiling is a block over the top of its box.
        var box = LabyrinthPlace.FRACTURED_WALKWAY.room();
        StoneFinish.finish(level, base, new BoundingBox(box.minX(), box.minY(), box.minZ(), box.maxX(), 11, box.maxZ()));
    }

    public static void buildCompressionPassage(ServerLevel level, BlockPos base) {
        LabyrinthBuilder.room(level, base, -2, 2, 3, -27, -1, WALL, FLOOR, CEILING);
        LabyrinthBuilder.hangLantern(level, base.offset(0, 3, -3), true);
        LabyrinthBuilder.hangLantern(level, base.offset(0, 3, -26), true);
        LabyrinthBuilder.entrance(level, base, WALL, FLOOR, CEILING);
        LabyrinthBuilder.doors(level, base, LabyrinthPlace.COMPRESSION_PASSAGE);
        PaintFinish.finish(level, base, LabyrinthPlace.COMPRESSION_PASSAGE);
    }

    // ---------------------------------------------------------------------
    // Perceptual / eldritch hazards

    public static void buildFalseDistance(ServerLevel level, BlockPos base) {
        LabyrinthBuilder.room(level, base, -1, 1, 3, -33, -1, WALL, FLOOR, CEILING);
        for (int z = -5; z >= -29; z -= 6) {
            LabyrinthBuilder.hangLantern(level, base.offset(0, 3, z), true);
        }
        LabyrinthBuilder.entrance(level, base, WALL, FLOOR, CEILING);
        LabyrinthBuilder.doors(level, base, LabyrinthPlace.FALSE_DISTANCE);
        PaintFinish.finish(level, base, LabyrinthPlace.FALSE_DISTANCE);
    }

    public static void buildLightSink(ServerLevel level, BlockPos base) {
        BlockState sinkWall = Blocks.GRAY_TERRACOTTA.defaultBlockState();
        BlockState sinkFloor = Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState sinkCeiling = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        LabyrinthBuilder.room(level, base, -2, 2, 3, -27, -1, sinkWall, sinkFloor, sinkCeiling);
        // There is deliberately no authored light in this room.
        LabyrinthBuilder.entrance(level, base, sinkWall, sinkFloor, sinkCeiling);
        LabyrinthBuilder.doors(level, base, LabyrinthPlace.LIGHT_SINK);
        PaintFinish.finish(level, base, LabyrinthPlace.LIGHT_SINK);
    }

    public static void buildMovingThreshold(ServerLevel level, BlockPos base) {
        LabyrinthBuilder.room(level, base, -7, 7, 4, -14, -1, WALL, FLOOR, CEILING);
        LabyrinthBuilder.hangLantern(level, base.offset(0, 4, -7), true);
        LabyrinthBuilder.entrance(level, base, WALL, FLOOR, CEILING);
        LabyrinthBuilder.placeDoor(level, base.offset(0, 0, 1), Direction.SOUTH);
        LabyrinthBuilder.placeDoor(level, base.offset(MOVING_DOORS[0]), MOVING_FACING[0]);
        LabyrinthBuilder.sill(level, base.offset(MOVING_DOORS[0]), MOVING_FACING[0]);
        PaintFinish.finish(level, base, LabyrinthPlace.MOVING_THRESHOLD);
    }

    public static void buildDuplicatePassage(ServerLevel level, BlockPos base) {
        LabyrinthBuilder.room(level, base, -7, 7, 4, -14, -1, WALL, FLOOR, CEILING);
        LabyrinthBuilder.hangLantern(level, base.offset(0, 4, -7), true);
        LabyrinthBuilder.entrance(level, base, WALL, FLOOR, CEILING);
        LabyrinthBuilder.doors(level, base, LabyrinthPlace.DUPLICATE_PASSAGE);
        PaintFinish.finish(level, base, LabyrinthPlace.DUPLICATE_PASSAGE);
        // By each of the three doors, on the same side of it, the same bench under the same row of hooks (0.4.839: three stone steps had stood for the benches,
        // out in the middle of the floor).
        for (var door : new Direction[] {Direction.SOUTH, Direction.EAST, Direction.WEST}) for (int along = 2; along <= 3; along++) {
            var at = switch (door) {
                case SOUTH -> new BlockPos(-along, 0, -14);
                case EAST -> new BlockPos(-7, 0, -8 + along);
                default -> new BlockPos(7, 0, -8 - along);
            };
            BuildBlocks.set(level, base.offset(at), HallFurnitureBlock.state(HallFurnitureBlock.Kind.SHOE_BENCH, door, 0), FLAGS);
            BuildBlocks.set(level, base.offset(at.above()), HallFurnitureBlock.state(HallFurnitureBlock.Kind.COAT_HOOKS, door, 0), FLAGS);
        }
    }

    public static void buildGravityDrift(ServerLevel level, BlockPos base) {
        LabyrinthBuilder.room(level, base, -3, 3, 4, -27, -1, WALL, FLOOR, CEILING);

        // West-side recovery trench: a four-block fall, painful but ordinarily survivable. Both ladders hang on the wall the pull presses a
        // body to, and from the head of each a landing leads over to the floor (landings): the pull lets nobody leap that far.
        for (int z = -5; z >= -24; z--) {
            for (int x = -3; x <= -2; x++) {
                for (int y = -4; y <= -1; y++) {
                    level.setBlock(base.offset(x, y, z), Blocks.AIR.defaultBlockState(), FLAGS);
                }
                level.setBlock(base.offset(x, -5, z), FLOOR, FLAGS);
            }
        }
        // Its sides below the floor.
        for (int y = -4; y <= -2; y++) {
            for (int z = -25; z <= -4; z++) for (int x : new int[] {-4, -1}) level.setBlock(base.offset(x, y, z), WALL, FLAGS);
            for (int x = -3; x <= -2; x++) for (int z : new int[] {-25, -4}) level.setBlock(base.offset(x, y, z), WALL, FLAGS);
        }
        for (int z : DRIFT_LADDERS) {
            for (int y = -4; y <= -1; y++) {
                level.setBlock(
                        base.offset(-3, y, z),
                        Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST),
                        FLAGS
                );
            }
        }

        for(int z:new int[]{-7,-21}){
            BuildBlocks.set(level,base.offset(1,4,z),Blocks.CHAIN.defaultBlockState(),FLAGS);
            LabyrinthBuilder.hangLantern(level,base.offset(1,3,z),true);
        }
        LabyrinthBuilder.entrance(level, base, WALL, FLOOR, CEILING);
        LabyrinthBuilder.doors(level, base, LabyrinthPlace.GRAVITY_DRIFT);
        PaintFinish.finish(level, base, LabyrinthPlace.GRAVITY_DRIFT);
        landings(level, base);
    }

    /**
     * 0.4.851: a block of the floor at the head of each ladder in the trench of the hall that pulls sideways. A hall that stood before is given them as somebody comes in, each once nobody is where it goes. A torch hung there drops into the
     * trench, and a mark goes with the side of the floor it was on.
     */
    private static void landings(ServerLevel level, BlockPos base) {
        for (int z : DRIFT_LADDERS) {
            BlockPos at = base.offset(-2, -1, z);
            if (!Chunks.here(level, at) || closed(level, at) || !level.getEntitiesOfClass(LivingEntity.class, new AABB(at)).isEmpty()) {
                continue;
            }
            if (LabyrinthLighting.isPortableLight(level.getBlockState(at))) {
                PlacedLights.drop(level, at, at.below());
            }
            level.setBlock(at, level.getBlockState(at.east()), FLAGS);
        }
    }

    // ---------------------------------------------------------------------
    // Runtime

    public static void onArrive(ServerPlayer player, LabyrinthPlace place) {
        if (place == LabyrinthPlace.FALSE_DISTANCE) {
            FALSE_DISTANCE_LAPS.put(player.getUUID(), 0);
            FALSE_DISTANCE_COOLDOWN.put(player.getUUID(), player.server.getTickCount() + 20L);
        }
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 5 != 0) {
            return;
        }
        ServerLevel level = server.getLevel(HouseDimensions.INTERIOR);
        BlockPos origin = HouseSavedData.get(server).houseOrigin();
        if (level == null || origin == null) {
            clearAll();
            return;
        }

        long now = server.getTickCount();
        tickFlooded(level, origin, now);
        tickCompression(level, origin, now);
        tickFalseDistance(level, origin, now);
        tickLightSink(level, origin, now);
        tickMovingThreshold(level, origin, now);
        tickGravityDrift(level, origin, now);
    }

    private static void tickFlooded(ServerLevel level, BlockPos origin, long now) {
        if (now % 20L != 0L) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (LabyrinthPlaces.placeAt(origin, player.blockPosition()) == LabyrinthPlace.FLOODED_PASSAGE
                    && player.isInWater()) {
                player.causeFoodExhaustion(0.12F);
            }
        }
    }

    private static void tickFalseDistance(ServerLevel level, BlockPos origin, long now) {
        BlockPos base = LabyrinthPlaces.base(origin, LabyrinthPlace.FALSE_DISTANCE);
        if (base == null) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (LabyrinthPlaces.placeAt(origin, player.blockPosition()) != LabyrinthPlace.FALSE_DISTANCE) {
                continue;
            }
            UUID id = player.getUUID();
            int laps = FALSE_DISTANCE_LAPS.getOrDefault(id, 0);
            if (laps >= 3 || now < FALSE_DISTANCE_COOLDOWN.getOrDefault(id, 0L)) {
                continue;
            }
            if (player.getZ() <= base.getZ() - 24.0D) {
                FALSE_DISTANCE_LAPS.put(id, laps + 1);
                FALSE_DISTANCE_COOLDOWN.put(id, now + 30L);
                player.causeFoodExhaustion(0.6F);
                // 0.4.839: by as much as the lamps and the marks on the walls repeat, and at the pace whoever is walking has: only the far door is farther off
                // again. It had set them down in the middle of the hall, standing, with the lamps in other places.
                HouseInternalTeleport.translate(player, 0.0D, 0.0D, FALSE_DISTANCE_REPEATS);
            }
        }
    }

    public static boolean allowsPlacing(Level level, BlockPos pos, BlockState placed) {
        if (!level.dimension().equals(HouseDimensions.INTERIOR) || level.getServer() == null) {
            return false;
        }
        BlockPos origin = HouseSavedData.get(level.getServer()).houseOrigin();
        LabyrinthPlace place = origin == null ? null : LabyrinthPlaces.placeAt(origin, pos);
        return place != null && place.kind() == LabyrinthPlace.Kind.GRAY && isPortableLight(placed);
    }

    public static boolean isPortableLight(BlockState state) {
        return LabyrinthLighting.isPortableLight(state);
    }

    private static void tickLightSink(ServerLevel level, BlockPos origin, long now) {
        BlockPos base = LabyrinthPlaces.base(origin, LabyrinthPlace.LIGHT_SINK);
        if (base == null) {
            return;
        }
        var bounds = LabyrinthPlaces.placeBounds(origin, LabyrinthPlace.LIGHT_SINK);
        if (bounds == null) {
            return;
        }

        if (now % 20L == 0L) {
            for (BlockPos cursor : BlockPos.betweenClosed(
                    bounds.minX(), bounds.minY(), bounds.minZ(),
                    bounds.maxX(), bounds.maxY(), bounds.maxZ())) {
                // Inactive rooms must not synchronously generate distant chunks on the tick thread.
                if (!Chunks.column(level, cursor)) continue;
                BlockState state = level.getBlockState(cursor);
                if (!isPortableLight(state)) {
                    continue;
                }
                BlockPos pos = cursor.immutable();
                long born = SINK_LIGHTS.computeIfAbsent(pos, p -> now);
                // 0.4.819: lamps do not go out on a reader carrying Bed by Eight from He Did It.
                if (now - born >= 240L && !bedByEightNear(level, pos)) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
                    SINK_LIGHTS.remove(pos);
                    level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 0.7F);
                }
            }
            SINK_LIGHTS.keySet().removeIf(pos -> Chunks.column(level, pos) && !isPortableLight(level.getBlockState(pos)));
        }

        for (ServerPlayer player : level.players()) {
            if (LabyrinthPlaces.placeAt(origin, player.blockPosition()) != LabyrinthPlace.LIGHT_SINK) {
                continue;
            }
            boolean nearLight = false;
            for (BlockPos light : SINK_LIGHTS.keySet()) {
                if (light.distToCenterSqr(player.position()) <= 25.0D) {
                    nearLight = true;
                    break;
                }
            }
            if (nearLight) {
                player.removeEffect(MobEffects.DARKNESS);
            } else {
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 35, 0, true, false, false));
            }
        }
    }

    /** A reader carrying their own Bed by Eight within five blocks of a light: it stays lit for them. */
    static boolean bedByEightNear(ServerLevel level, BlockPos light) {
        for (ServerPlayer p : level.players()) if (p.isAlive() && light.distToCenterSqr(p.position()) <= 25.0D && Artifacts.carries(p, Artifacts.Kind.BED_BY_EIGHT)) return true;
        return false;
    }

    private static void tickMovingThreshold(ServerLevel level, BlockPos origin, long now) {
        BlockPos base = LabyrinthPlaces.base(origin, LabyrinthPlace.MOVING_THRESHOLD);
        if (base == null) {
            return;
        }
        boolean occupied = level.players().stream()
                .anyMatch(player -> LabyrinthPlaces.placeAt(origin, player.blockPosition()) == LabyrinthPlace.MOVING_THRESHOLD);
        if (!occupied) {
            if (movingDoorIndex != 0) {
                moveThreshold(level, base, 0);
            }
            movingDoorNextTick = now + 40L;
            return;
        }
        if (now < movingDoorNextTick) {
            return;
        }

        BlockPos current = base.offset(MOVING_DOORS[movingDoorIndex]);
        if (HouseWatchers.isWatched(level, current.above())) {
            movingDoorNextTick = now + 20L;
            return;
        }
        for (int step = 1; step <= MOVING_DOORS.length; step++) {
            int next = (movingDoorIndex + step) % MOVING_DOORS.length;
            BlockPos target = base.offset(MOVING_DOORS[next]);
            if (!HouseWatchers.isWatched(level, target.above())) {
                moveThreshold(level, base, next);
                movingDoorNextTick = now + 70L;
                return;
            }
        }
        movingDoorNextTick = now + 20L;
    }

    private static void moveThreshold(ServerLevel level, BlockPos base, int next) {
        BlockPos old = base.offset(MOVING_DOORS[movingDoorIndex]);
        level.setBlock(old, wall(level, base, old, old.above(2)), FLAGS);
        level.setBlock(old.above(), wall(level, base, old.above(), old.above(2)), FLAGS);

        movingDoorIndex = next;
        LabyrinthBuilder.placeDoor(level, base.offset(MOVING_DOORS[next]), MOVING_FACING[next]);
        LabyrinthBuilder.sill(level, base.offset(MOVING_DOORS[next]), MOVING_FACING[next]);
    }

    /** It draws everybody to the west wall. 0.4.851: but nobody who is on a ladder, or was half a second ago, as on the walkway that leans (0.4.323): it kept them from getting over to the floor. */
    private static void tickGravityDrift(ServerLevel level, BlockPos origin, long now) {
        BlockPos base = LabyrinthPlaces.base(origin, LabyrinthPlace.GRAVITY_DRIFT);
        if (base == null) {
            return;
        }
        DRIFT_CLIMBED.values().removeIf(then -> now - then > 10L);
        boolean somebody = false;
        for (ServerPlayer player : level.players()) {
            if (LabyrinthPlaces.placeAt(origin, player.blockPosition()) == LabyrinthPlace.GRAVITY_DRIFT) {
                if (player.onClimbable()) {
                    DRIFT_CLIMBED.put(player.getUUID(), now);
                }
                if (!DRIFT_CLIMBED.containsKey(player.getUUID())) {
                    double depth = Math.max(0.0D, Math.min(1.0D, (base.getZ() - player.getZ()) / 24.0D));
                    Carry.wind(player, new Vec3(-0.035D - depth * 0.035D, 0.0D, 0.0D), 5);
                }
                player.causeFoodExhaustion(0.01F);
                somebody = true;
            }
        }
        if (somebody) {
            landings(level, base);
        }
        AABB area = new AABB(
                base.getX() - 4.0D, base.getY() - 5.0D, base.getZ() - 27.0D,
                base.getX() + 4.0D, base.getY() + 5.0D, base.getZ()
        );
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, area)) {
            item.push(-0.025D, 0.0D, 0.0D);
        }
    }

    private static void tickCompression(ServerLevel level, BlockPos origin, long now) {
        BlockPos base = LabyrinthPlaces.base(origin, LabyrinthPlace.COMPRESSION_PASSAGE);
        if (base == null) {
            return;
        }

        List<ServerPlayer> inside = level.players().stream()
                .filter(player -> LabyrinthPlaces.placeAt(origin, player.blockPosition()) == LabyrinthPlace.COMPRESSION_PASSAGE)
                .toList();

        if (inside.isEmpty()) {
            if (compressionStarted >= 0L || compressionStage != 0) {
                openCompression(level, base);
            }
            resetCompression();
            return;
        }

        if (compressionStarted < 0L) {
            boolean triggered = inside.stream().anyMatch(player -> player.getZ() <= base.getZ() + COMPRESSION_TRIGGER_Z);
            if (!triggered) {
                return;
            }
            compressionStarted = now;
            level.playSound(null, base.offset(0, 1, -7), SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 1.2F, 0.55F);
            for (ServerPlayer player : inside) {
                player.displayClientMessage(Component.literal("Stone grinds somewhere inside the walls.")
                        .withStyle(ChatFormatting.DARK_GRAY), true);
            }
        }

        long elapsed = now - compressionStarted;
        int wanted = elapsed >= INNER_CLOSE_TICKS ? 2 : elapsed >= OUTER_CLOSE_TICKS ? 1 : 0;
        if (wanted > compressionStage) {
            compressionStage = wanted;
            level.playSound(null, base.offset(0, 1, -14), SoundEvents.STONE_PLACE, SoundSource.BLOCKS,
                    1.4F, wanted == 1 ? 0.48F : 0.38F);
        }

        if (compressionStage >= 1) {
            closeLayer(level, base, inside, now, 2);
        }
        if (compressionStage >= 2) {
            closeLayer(level, base, inside, now, 1);
        }
    }

    /** The wall at a cell as its room has it at another: painted since 0.4.839, plain in a House built before. */
    private static BlockState wall(ServerLevel level, BlockPos base, BlockPos at, BlockPos other) {
        return PaintFinish.is(level.getBlockState(other)) ? PaintFinish.wallAt(base, at) : WALL;
    }

    /** Whether one of the walls has closed at a cell, whatever they were made of then: nothing else that stands there is solid. */
    private static boolean closed(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).isCollisionShapeFullBlock(level, pos);
    }

    /**
     * Two walls come in, {@code side} cells from the middle, and close nothing over or under somebody who is there. 0.4.851: nor the way from there to the middle. Whoever was still over at the side when the second two came had it shut
     * before them. All of it stays open as high as the room, so that they can step over a lantern that stands in it. It is opened again, too, for somebody who is back there, because their game had stopped there while the others went on.
     * A torch or a lantern of a reader's in the way of the walls drops into the middle. One of the House's own stays where it stands, and the wall closes around it.
     */
    private static void closeLayer(ServerLevel level, BlockPos base, List<ServerPlayer> players, long now, int side) {
        for (int z = COMPRESSION_START_Z; z >= COMPRESSION_END_Z; z--) {
            for (int x : new int[] {-side, side}) {
                boolean open = occupied(players, base.offset(x, 0, z)) || side == 1 && occupied(players, base.offset(2 * x, 0, z));
                for (int y = 0; y <= 2; y++) {
                    BlockPos pos = base.offset(x, y, z);
                    if (open) {
                        ServerPlayer caught = occupant(players, pos);
                        if (closed(level, pos)) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
                        }
                        if (caught != null) {
                            pressure(caught, level, base, now);
                        }
                        continue;
                    }
                    BlockState is = level.getBlockState(pos);
                    BlockState wall = wall(level, base, pos, base.offset(3, y, z));
                    if (!is.equals(wall)) {
                        if (LabyrinthLighting.isPortableLight(is)) {
                            if (PlacedLights.setter(level.getServer(), pos) == null) {
                                continue;
                            }
                            PlacedLights.drop(level, pos, base.offset(0, y, z));
                        }
                        level.setBlock(pos, wall, FLAGS);
                    }
                }
            }
        }
    }

    /** Whether somebody is anywhere over this cell of the floor, up to where the walls end. */
    private static boolean occupied(List<ServerPlayer> players, BlockPos floor) {
        for (int y = 0; y <= 2; y++) {
            if (occupant(players, floor.above(y)) != null) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private static ServerPlayer occupant(List<ServerPlayer> players, BlockPos pos) {
        AABB block = new AABB(
                pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1.0D, pos.getY() + 1.0D, pos.getZ() + 1.0D
        );
        for (ServerPlayer player : players) {
            if (!player.isSpectator() && player.getBoundingBox().intersects(block)) {
                return player;
            }
        }
        return null;
    }

    private static void pressure(ServerPlayer player, ServerLevel level, BlockPos base, long now) {
        long next = NEXT_PRESSURE_HIT.getOrDefault(player.getUUID(), 0L);
        if (now >= next) {
            player.hurt(level.damageSources().inWall(), 1.0F);
            player.causeFoodExhaustion(0.4F);
            NEXT_PRESSURE_HIT.put(player.getUUID(), now + 20L);
        }
        double center = base.getX() + 0.5D;
        double dx = center - player.getX();
        player.push(Math.max(-0.22D, Math.min(0.22D, dx)), 0.02D, 0.0D);
    }

    /** The walls go back. 0.4.851: what a reader has hung on them drops into the middle, and what was drawn on them goes; neither stays in the air. */
    private static void openCompression(ServerLevel level, BlockPos base) {
        for (int z = COMPRESSION_START_Z; z >= COMPRESSION_END_Z; z--) {
            for (int x : new int[] {-2, -1, 1, 2}) {
                for (int y = 0; y <= 2; y++) {
                    BlockPos pos = base.offset(x, y, z);
                    if (closed(level, pos)) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
                    }
                }
            }
        }
        for (BlockPos at : BlockPos.betweenClosed(base.offset(-2, 0, COMPRESSION_END_Z - 1), base.offset(2, 3, COMPRESSION_START_Z + 1))) {
            BlockState is = level.getBlockState(at);
            if (LabyrinthLighting.isPortableLight(is) && !is.canSurvive(level, at)) {
                PlacedLights.drop(level, at.immutable(), new BlockPos(base.getX(), at.getY(), at.getZ()));
            } else if (is.is(HouseBlocks.CHALK_MARK.get())
                    && level.getBlockState(at.relative(is.getValue(ChalkMarkBlock.FACE).getOpposite())).isAir()) {
                level.setBlock(at, Blocks.AIR.defaultBlockState(), FLAGS);
            }
        }
    }

    private static void resetCompression() {
        compressionStarted = -1L;
        compressionStage = 0;
        NEXT_PRESSURE_HIT.clear();
    }

    public static void clearAll() {
        FALSE_DISTANCE_LAPS.clear();
        FALSE_DISTANCE_COOLDOWN.clear();
        SINK_LIGHTS.clear();
        DRIFT_CLIMBED.clear();
        movingDoorIndex = 0;
        movingDoorNextTick = 0L;
        resetCompression();
    }

    public static int compressionStage() {
        return compressionStage;
    }
}
