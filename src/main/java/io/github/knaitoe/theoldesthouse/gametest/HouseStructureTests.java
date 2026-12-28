package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBuilder;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import io.github.knaitoe.theoldesthouse.house.HousePaintings;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Generates The Oldest House on the game-test server and checks the
 * architecture the rest of the mod depends on. Run with
 * {@code gradle runGameTestServer}; CI runs it on every push.
 */
@GameTestHolder(TheOldestHouse.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HouseStructureTests {
    private static final String GROUND = "house_structure";
    private static final NativeTestChunks HELD = new NativeTestChunks();

    private HouseStructureTests() {
    }

    @AfterBatch(batch = GROUND)
    public static void letGo(ServerLevel level) {
        HELD.close();
    }

    @GameTest(template = "empty")
    public static void authoredPaintingVariantsLoad(GameTestHelper helper) {
        var paintings = helper.getLevel().registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT);
        for (var key : HousePaintings.ALL) {
            helper.assertTrue(paintings.get(key).isPresent(), "missing authored painting variant " + key.location());
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = GROUND, timeoutTicks = 2400)
    public static void houseStructure(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // Well clear of the test's own one-block structure, and raised off
        // the superflat test world (ground just above bedrock) so the cellar
        // has room above the world's minimum build height. The foundations
        // carry the house down to the ground.
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(48, 8, 48);
        // A picture hung where the ground has only just come in is there, and is not found yet.
        HouseLayout.Box lot = HouseLayout.SITE;
        BlockPos near = origin.offset(lot.x0(), 0, lot.z0()), far = origin.offset(lot.x1(), 0, lot.z1());
        HELD.hold(level, new AABB(near.getCenter(), far.getCenter()));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(HELD.entityTicking(level, near, far, new BlockPos(far.getX(), near.getY(), near.getZ()), new BlockPos(near.getX(), near.getY(), far.getZ()), origin.offset(14, 0, 12)), "the manor's ground is there"))
                .thenExecute(() -> check(helper, level, origin))
                .thenSucceed();
    }

    private static void check(GameTestHelper helper, ServerLevel level, BlockPos origin) {
        HouseBuilder.build(level, origin);
        HouseBuilder.applyInteriorContents(level, origin);
        HouseStructureDump.print(level, origin);

        HouseStructureChecks checks = new HouseStructureChecks(level, origin);
        List<String> failures = checks.runAll();

        HouseBuilder.revealImpossibleDoor(level, origin);
        failures.addAll(checks.runAfterReveal());

        for (String failure : failures) {
            TheOldestHouse.LOGGER.error("House structure check failed: {}", failure);
        }
        helper.assertTrue(failures.isEmpty(), failures.size() + " house structure check(s) failed; first: " + (failures.isEmpty() ? "" : failures.get(0)));
    }
}
