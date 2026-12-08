package com.chronodawn.gametest;

import com.chronodawn.compat.CompatGameTestHelper;
import com.chronodawn.items.artifacts.ChronobladeAISkipHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import java.util.ArrayList;
import java.util.List;

/**
 * GameTests for the Chronoblade Temporal Strike (AI skip) effect.
 *
 * The 25% roll lives in ChronobladeItem.hurtEnemy, so the tests mark the mob
 * through applyAISkip directly, which keeps the roll out of the test. They check
 * that the server tick listener consumes the mark, which nothing did before.
 */
public final class ChronobladeTemporalStrikeTests {

    private static final BlockPos MOB_POS = new BlockPos(1, 2, 1);
    private static final BlockPos TARGET_POS = new BlockPos(2, 2, 1);
    private static final int WAIT_TICKS = 5;

    private ChronobladeTemporalStrikeTests() {
        // Utility class
    }

    public static <T> List<T> generateTests(MobBehaviorTests.TestFactory<T> factory) {
        List<T> tests = new ArrayList<>();
        tests.add(factory.create("chronoblade_marked_mob_drops_target_in_melee_range",
            ChronobladeTemporalStrikeTests::testMarkedMobDropsTarget));
        tests.add(factory.create("chronoblade_unmarked_mob_keeps_target",
            ChronobladeTemporalStrikeTests::testUnmarkedMobKeepsTarget));
        tests.add(factory.create("chronoblade_marked_ranged_mob_drops_target_outside_melee_range",
            ChronobladeTemporalStrikeTests::testMarkedRangedMobDropsTarget));
        tests.add(factory.create("chronoblade_unmarked_ranged_mob_keeps_target",
            ChronobladeTemporalStrikeTests::testUnmarkedRangedMobKeepsTarget));
        return tests;
    }

    /**
     * Looks a vanilla type up by path because Minecraft 26.x no longer exposes the
     * EntityType constants under the same names as older versions.
     */
    @SuppressWarnings("unchecked")
    private static EntityType<? extends Mob> vanillaType(String path) {
        return (EntityType<? extends Mob>) BuiltInRegistries.ENTITY_TYPE.stream()
            .filter(type -> BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath().equals(path))
            .findFirst()
            .orElseThrow();
    }

    private static Mob spawnMobWithTarget(GameTestHelper helper) {
        // Zombie targets players and villagers only, so a cow stays a target we set by hand.
        Mob mob = helper.spawn(vanillaType("zombie"), MOB_POS);
        Mob target = helper.spawn(vanillaType("cow"), TARGET_POS);
        mob.setTarget(target);
        return mob;
    }

    /** A marked mob with a target within 3 blocks loses its target on the next ticks. */
    private static void testMarkedMobDropsTarget(GameTestHelper helper) {
        Mob mob = spawnMobWithTarget(helper);
        ChronobladeAISkipHandler.applyAISkip(mob);
        helper.runAfterDelay(WAIT_TICKS, () -> {
            if (mob.getTarget() == null) {
                helper.succeed();
            } else {
                CompatGameTestHelper.fail(helper,
                    "Marked mob still has a target after " + WAIT_TICKS + " ticks");
            }
        });
    }

    /** Control: without a mark the same setup keeps the target, so the test above is not vacuous. */
    private static void testUnmarkedMobKeepsTarget(GameTestHelper helper) {
        Mob mob = spawnMobWithTarget(helper);
        helper.runAfterDelay(WAIT_TICKS, () -> {
            if (mob.getTarget() != null) {
                helper.succeed();
            } else {
                CompatGameTestHelper.fail(helper,
                    "Unmarked mob lost its target, the control setup is not stable");
            }
        });
    }

    /** A skeleton 8 blocks from its target is far outside melee range but still in bow range. */
    private static Mob spawnSkeletonWithFarTarget(GameTestHelper helper) {
        Mob mob = helper.spawn(vanillaType("skeleton"), MOB_POS);
        Mob target = helper.spawn(vanillaType("cow"), new BlockPos(9, 2, 1));
        mob.setTarget(target);
        return mob;
    }

    private static void testMarkedRangedMobDropsTarget(GameTestHelper helper) {
        Mob mob = spawnSkeletonWithFarTarget(helper);
        ChronobladeAISkipHandler.applyAISkip(mob);
        helper.runAfterDelay(WAIT_TICKS, () -> {
            if (mob.getTarget() == null) {
                helper.succeed();
            } else {
                CompatGameTestHelper.fail(helper,
                    "Marked ranged mob still has a target after " + WAIT_TICKS + " ticks");
            }
        });
    }

    /** Control for the ranged case: the same far setup keeps the target without a mark. */
    private static void testUnmarkedRangedMobKeepsTarget(GameTestHelper helper) {
        Mob mob = spawnSkeletonWithFarTarget(helper);
        helper.runAfterDelay(WAIT_TICKS, () -> {
            if (mob.getTarget() != null) {
                helper.succeed();
            } else {
                CompatGameTestHelper.fail(helper,
                    "Unmarked ranged mob lost its target, the control setup is not stable");
            }
        });
    }
}
