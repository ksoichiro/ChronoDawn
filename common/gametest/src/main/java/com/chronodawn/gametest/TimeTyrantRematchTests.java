package com.chronodawn.gametest;

import com.chronodawn.compat.CompatGameTestHelper;
import com.chronodawn.data.ChronoDawnGlobalState;
import com.chronodawn.data.DimensionStateData;
import com.chronodawn.entities.bosses.TimeTyrantEntity;
import com.chronodawn.registry.ModBlocks;
import com.chronodawn.registry.ModEntities;
import com.chronodawn.registry.ModItems;
import com.chronodawn.worldgen.protection.BlockBreakGuard;
import com.chronodawn.worldgen.protection.BlockBreakGuard.Verdict;
import com.chronodawn.worldgen.protection.BlockProtectionHandler;
import com.chronodawn.worldgen.spawning.TimeTyrantSpawner;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * GameTests for fighting the Time Tyrant again once a world has defeated it: every Master Clock door
 * spawns its own Time Tyrant, a rematch kill unprotects that boss room, and it drops the smaller
 * rematch loot, while the world's first kill still drops the full loot.
 *
 * <p>The tests mark the world as defeated (directly or by the kill) and clear the mark again before they
 * return. Each test runs within one call, so no other test sees the mark. Leaving it set would make every player who
 * joins later receive the defeat advancement (PlayerEventHandler), which breaks the advancement tests.
 */
public final class TimeTyrantRematchTests {

    /*
     * The spawner skips a door when any Time Tyrant is within 50 blocks of its spawn point. Other tests
     * spawn Time Tyrants on the floor and from 130 blocks up (BossPhaseAbilityTests), so these doors sit
     * at a height that keeps more than 50 blocks from both. The spawn point is 4 blocks above the door.
     */
    private static final BlockPos DOOR_A = new BlockPos(1, 60, 1);
    private static final BlockPos DOOR_B = new BlockPos(3, 60, 1);
    private static final double SEARCH_RADIUS = 20.0;
    private static final float KILLING_DAMAGE = 10000.0F;
    private static final int MIN_REMATCH_FRAGMENTS = 1;
    private static final int MAX_REMATCH_FRAGMENTS = 2;
    private static final int MIN_FIRST_KILL_FRAGMENTS = 4;
    private static final int MAX_FIRST_KILL_FRAGMENTS = 6;

    private TimeTyrantRematchTests() {
        // Utility class
    }

    public static <T> List<T> generateTests(MobBehaviorTests.TestFactory<T> factory) {
        List<T> tests = new ArrayList<>();
        tests.add(factory.create("time_tyrant_rematch_spawns_per_door_after_defeat",
            TimeTyrantRematchTests::testRematchAfterDefeat));
        tests.add(factory.create("time_tyrant_first_kill_drops_full_loot",
            TimeTyrantRematchTests::testFirstKillFullLoot));
        tests.add(factory.create("time_tyrant_rematch_keeps_custom_loot_table",
            TimeTyrantRematchTests::testRematchCustomLootTable));
        return tests;
    }

    private static List<TimeTyrantEntity> tyrantsNear(ServerLevel level, BlockPos pos) {
        return level.getEntitiesOfClass(TimeTyrantEntity.class, new AABB(pos).inflate(SEARCH_RADIUS));
    }

    /** ChronoDawnGlobalState has no way to clear the defeat mark, since a real world never needs one. */
    private static void clearTyrantDefeated(ChronoDawnGlobalState state) {
        try {
            Field field = ChronoDawnGlobalState.class.getDeclaredField("isTyrantDefeated");
            field.setAccessible(true);
            field.setBoolean(state, false);
            state.setDirty();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot clear the Time Tyrant defeat mark", e);
        }
    }

    /**
     * Test: after the world's first defeat, a new door spawns a Time Tyrant, the same door does not
     * spawn twice, and killing the rematch boss unprotects its room and drops the rematch loot.
     */
    private static void testRematchAfterDefeat(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // Join before the world is marked, so the login handler does not grant the defeat advancement.
        ServerPlayer player = CompatGameTestHelper.makeMockServerPlayer(helper);
        ChronoDawnGlobalState state = ChronoDawnGlobalState.get(level.getServer());
        boolean wasDefeated = state.isTyrantDefeated();
        state.markTyrantDefeated();
        try {
            String failure = runRematch(helper, level, player);
            if (failure == null) {
                helper.succeed();
            } else {
                CompatGameTestHelper.fail(helper, failure);
            }
        } finally {
            if (!wasDefeated) {
                clearTyrantDefeated(state);
            }
            CompatGameTestHelper.removeMockServerPlayer(helper, player);
        }
    }

    /**
     * Test: the world's first kill drops the full loot. The defeat mark is set by a death hook that runs
     * at the start of LivingEntity.die, before the loot is rolled, so the loot choice must not read the
     * mark at drop time.
     */
    private static void testFirstKillFullLoot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = CompatGameTestHelper.makeMockServerPlayer(helper);
        ChronoDawnGlobalState state = ChronoDawnGlobalState.get(level.getServer());
        boolean wasDefeated = state.isTyrantDefeated();
        // The first kill also stabilizes the level's dimension state, which later tests must not see.
        DimensionStateData dimensionState = DimensionStateData.get(level);
        boolean wasStabilized = dimensionState.isStabilized();
        DimensionStateData.TimeDistortionLevel distortion = dimensionState.getTimeDistortionLevel();
        TimeTyrantEntity tyrant = null;
        AABB dropArea = new AABB(helper.absolutePos(DOOR_A.above(4))).inflate(5.0);
        try {
            if (wasDefeated) {
                clearTyrantDefeated(state);
            }
            tyrant = helper.spawn(ModEntities.TIME_TYRANT.get(), DOOR_A.above(4));
            tyrant.setNoAi(true);
            tyrant.setNoGravity(true);
            CompatGameTestHelper.hurt(tyrant, level.damageSources().playerAttack(player), KILLING_DAMAGE);
            if (tyrant.isAlive()) {
                CompatGameTestHelper.fail(helper, "Time Tyrant survived the killing blow");
                return;
            }
            int fragments = countDrops(level, dropArea, ModItems.FRAGMENT_OF_STASIS_CORE.get());
            if (fragments < MIN_FIRST_KILL_FRAGMENTS || fragments > MAX_FIRST_KILL_FRAGMENTS) {
                CompatGameTestHelper.fail(helper, "First kill should drop " + MIN_FIRST_KILL_FRAGMENTS + " to "
                    + MAX_FIRST_KILL_FRAGMENTS + " Fragments of Stasis Core, got " + fragments);
                return;
            }
            helper.succeed();
        } finally {
            level.getEntitiesOfClass(ItemEntity.class, dropArea).forEach(ItemEntity::discard);
            if (tyrant != null) {
                tyrant.discard();
            }
            dimensionState.setStabilized(wasStabilized);
            dimensionState.setTimeDistortionLevel(distortion);
            if (wasDefeated) {
                state.markTyrantDefeated();
            } else {
                clearTyrantDefeated(state);
            }
            CompatGameTestHelper.removeMockServerPlayer(helper, player);
        }
    }

    /**
     * Test: a Time Tyrant with its own DeathLootTable (set by a command or a data pack) drops from that table
     * in a rematch too. The igloo chest always holds one golden apple.
     */
    private static void testRematchCustomLootTable(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = CompatGameTestHelper.makeMockServerPlayer(helper);
        ChronoDawnGlobalState state = ChronoDawnGlobalState.get(level.getServer());
        boolean wasDefeated = state.isTyrantDefeated();
        DimensionStateData dimensionState = DimensionStateData.get(level);
        boolean wasStabilized = dimensionState.isStabilized();
        DimensionStateData.TimeDistortionLevel distortion = dimensionState.getTimeDistortionLevel();
        BlockPos at = helper.absolutePos(DOOR_A.above(4));
        AABB area = new AABB(at).inflate(5.0);
        state.markTyrantDefeated();
        try {
            level.getServer().getCommands().performPrefixedCommand(
                level.getServer().createCommandSourceStack().withLevel(level),
                "summon chronodawn:time_tyrant " + at.getX() + " " + at.getY() + " " + at.getZ()
                    + " {NoAI:1b,NoGravity:1b,DeathLootTable:\"minecraft:chests/igloo_chest\"}");
            List<TimeTyrantEntity> summoned = level.getEntitiesOfClass(TimeTyrantEntity.class, area);
            if (summoned.size() != 1) {
                CompatGameTestHelper.fail(helper, "Summon should create one Time Tyrant, got " + summoned.size());
                return;
            }
            CompatGameTestHelper.hurt(summoned.get(0), level.damageSources().playerAttack(player), KILLING_DAMAGE);
            int apples = countDrops(level, area, Items.GOLDEN_APPLE);
            int fragments = countDrops(level, area, ModItems.FRAGMENT_OF_STASIS_CORE.get());
            if (apples != 1 || fragments != 0) {
                CompatGameTestHelper.fail(helper, "Rematch kill should use the custom loot table (1 golden apple, "
                    + "0 Fragments of Stasis Core), got " + apples + " and " + fragments);
                return;
            }
            helper.succeed();
        } finally {
            level.getEntitiesOfClass(ItemEntity.class, area).forEach(ItemEntity::discard);
            level.getEntitiesOfClass(TimeTyrantEntity.class, area).forEach(TimeTyrantEntity::discard);
            dimensionState.setStabilized(wasStabilized);
            dimensionState.setTimeDistortionLevel(distortion);
            if (!wasDefeated) {
                clearTyrantDefeated(state);
            }
            CompatGameTestHelper.removeMockServerPlayer(helper, player);
        }
    }

    private static int countDrops(ServerLevel level, AABB area, net.minecraft.world.item.Item item) {
        int count = 0;
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area)) {
            if (entity.getItem().is(item)) {
                count += entity.getItem().getCount();
            }
        }
        return count;
    }

    /** @return the failure message, or null when every check passed */
    private static String runRematch(GameTestHelper helper, ServerLevel level, ServerPlayer player) {
        // The test world can outlive a run, and door records are saved with it.
        TimeTyrantSpawner.reset(level);

        BlockState door = ModBlocks.BOSS_ROOM_DOOR.get().defaultBlockState();
        BlockPos doorA = helper.absolutePos(DOOR_A);
        TimeTyrantSpawner.spawnOnDoorOpen(level, doorA, door);
        List<TimeTyrantEntity> fromA = tyrantsNear(level, doorA);
        fromA.forEach(TimeTyrantEntity::discard);
        if (fromA.size() != 1) {
            return "Door opened after the first defeat should spawn one Time Tyrant, got " + fromA.size();
        }

        TimeTyrantSpawner.spawnOnDoorOpen(level, doorA, door);
        List<TimeTyrantEntity> againFromA = tyrantsNear(level, doorA);
        againFromA.forEach(TimeTyrantEntity::discard);
        if (!againFromA.isEmpty()) {
            return "The same door spawned a second Time Tyrant";
        }

        BlockPos doorB = helper.absolutePos(DOOR_B);
        TimeTyrantSpawner.spawnOnDoorOpen(level, doorB, door);
        List<TimeTyrantEntity> fromB = tyrantsNear(level, doorB);
        if (fromB.size() != 1) {
            fromB.forEach(TimeTyrantEntity::discard);
            return "A second door should spawn its own Time Tyrant, got " + fromB.size();
        }
        return killAndCheckRematch(level, player, fromB.get(0));
    }

    private static String killAndCheckRematch(ServerLevel level, ServerPlayer player, TimeTyrantEntity tyrant) {
        tyrant.setNoAi(true);
        tyrant.setNoGravity(true);
        BlockPos at = tyrant.blockPosition();
        String areaId = "rematch_room_" + UUID.randomUUID();
        BlockProtectionHandler.registerProtectedArea(level,
            new BoundingBox(at.getX() - 3, at.getY() - 3, at.getZ() - 3, at.getX() + 3, at.getY() + 3, at.getZ() + 3),
            areaId);
        AABB dropArea = new AABB(at).inflate(5.0);
        try {
            if (BlockBreakGuard.check(level, at, false) != Verdict.BOSS_ROOM_PROTECTED) {
                return "Boss room should be protected while its Time Tyrant lives";
            }
            CompatGameTestHelper.hurt(tyrant, level.damageSources().playerAttack(player), KILLING_DAMAGE);
            if (tyrant.isAlive()) {
                return "Time Tyrant survived the killing blow";
            }
            if (BlockBreakGuard.check(level, at, false) != Verdict.ALLOWED) {
                return "Rematch kill should unprotect its boss room";
            }
            int fragments = countDrops(level, dropArea, ModItems.FRAGMENT_OF_STASIS_CORE.get());
            int eyes = countDrops(level, dropArea, ModItems.EYE_OF_CHRONOS.get());
            if (fragments < MIN_REMATCH_FRAGMENTS || fragments > MAX_REMATCH_FRAGMENTS) {
                return "Rematch kill should drop " + MIN_REMATCH_FRAGMENTS + " to " + MAX_REMATCH_FRAGMENTS
                    + " Fragments of Stasis Core, got " + fragments;
            }
            if (eyes != 1) {
                return "Rematch kill should drop one Eye of Chronos, got " + eyes;
            }
            return null;
        } finally {
            level.getEntitiesOfClass(ItemEntity.class, dropArea).forEach(ItemEntity::discard);
            tyrant.discard();
            BlockProtectionHandler.onBossDefeated(level, areaId);
        }
    }
}
