package com.chronodawn.gametest;

import com.chronodawn.compat.CompatGameTestHelper;
import com.chronodawn.entities.bosses.ChronosWardenEntity;
import com.chronodawn.entities.bosses.ClockworkColossusEntity;
import com.chronodawn.entities.bosses.TemporalPhantomEntity;
import com.chronodawn.entities.bosses.TimeGuardianEntity;
import com.chronodawn.entities.bosses.TimeTyrantEntity;
import com.chronodawn.registry.ModEntities;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * Runtime checks for the phase switches and one special attack of each of the six bosses.
 *
 * <p>The bosses run with {@code noAi} so only the abilities coded in {@code tick()} act. Without
 * AI there is no melee and no ranged goal, so a drop in the player's health can only come from
 * the ability under test. The player and the boss have no gravity and sit high above the test
 * floor, for two reasons: the abilities reach 5 to 6 blocks into neighbouring test areas, and
 * with no ground below the bosses' safe-position checks make every teleport abort, so the
 * outcome does not depend on a random landing spot.
 *
 * <p>Each attack test first checks that nothing happens in phase 1 (the control), then lowers
 * the boss's HP and expects the attack. Temporal Phantom and Entropy Keeper keep no phase
 * field, only a private {@code getCurrentPhase()} derived from HP, so the phase tests for those
 * two call it by reflection instead of adding an accessor to every version's boss class.
 */
public final class BossPhaseAbilityTests {

    /** Height of the boss-only phase tests. They need no player, so they can share a height. */
    private static final int PHASE_LIFT = 130;
    /** Heights of the attack tests, 12 blocks apart so no attack reaches another test. */
    private static final int LIFT_STEP = 12;
    private static final int FIRST_ATTACK_LIFT = 150;
    private static final int CONTROL_TICKS = 25;
    private static final int ATTACK_TICKS = 30;
    private static final int PHASE_SETTLE_TICKS = 2;

    private BossPhaseAbilityTests() {
        // Utility class
    }

    private record PhaseStep(float healthFraction, int expectedPhase) {}

    public static <T> List<T> generateTests(MobBehaviorTests.TestFactory<T> factory) {
        List<T> tests = new ArrayList<>();

        tests.add(factory.create("boss_time_guardian_phase_switches_at_half_hp", helper -> checkPhases(helper,
            ModEntities.TIME_GUARDIAN, TimeGuardianEntity::getPhase,
            new PhaseStep(0.6f, 1), new PhaseStep(0.4f, 2))));
        tests.add(factory.create("boss_time_tyrant_phase_switches_at_66_and_33_percent", helper -> checkPhases(helper,
            ModEntities.TIME_TYRANT, TimeTyrantEntity::getPhase,
            new PhaseStep(0.8f, 1), new PhaseStep(0.5f, 2), new PhaseStep(0.25f, 3))));
        tests.add(factory.create("boss_chronos_warden_phase_switches_at_60_percent", helper -> checkPhases(helper,
            ModEntities.CHRONOS_WARDEN, ChronosWardenEntity::getPhase,
            new PhaseStep(0.7f, 1), new PhaseStep(0.5f, 2))));
        tests.add(factory.create("boss_clockwork_colossus_phase_switches_at_half_hp", helper -> checkPhases(helper,
            ModEntities.CLOCKWORK_COLOSSUS, ClockworkColossusEntity::getPhase,
            // 0.45 stays above the 40% Repair Protocol threshold so the heal does not move the HP back.
            new PhaseStep(0.6f, 1), new PhaseStep(0.45f, 2))));
        tests.add(factory.create("boss_temporal_phantom_phase_switches_at_half_hp", helper -> checkPhases(helper,
            ModEntities.TEMPORAL_PHANTOM, BossPhaseAbilityTests::privatePhase,
            new PhaseStep(0.6f, 1), new PhaseStep(0.4f, 2))));
        tests.add(factory.create("boss_entropy_keeper_phase_switches_at_half_hp", helper -> checkPhases(helper,
            ModEntities.ENTROPY_KEEPER, BossPhaseAbilityTests::privatePhase,
            // 0.4 stays above the 30% Entropy Burst threshold.
            new PhaseStep(0.6f, 1), new PhaseStep(0.4f, 2))));

        tests.add(factory.create("boss_time_guardian_aoe_only_in_phase_2", helper -> checkPlayerHurtOnlyAfter(helper,
            ModEntities.TIME_GUARDIAN, 0, 0.4f, "Time Guardian area attack")));
        tests.add(factory.create("boss_time_tyrant_aoe_only_in_phase_3", helper -> checkPlayerHurtOnlyAfter(helper,
            ModEntities.TIME_TYRANT, 1, 0.25f, "Time Tyrant area attack")));
        tests.add(factory.create("boss_clockwork_colossus_ground_slam_only_in_phase_2",
            helper -> checkPlayerHurtOnlyAfter(helper,
                ModEntities.CLOCKWORK_COLOSSUS, 2, 0.45f, "Clockwork Colossus ground slam")));
        tests.add(factory.create("boss_entropy_keeper_burst_only_below_30_percent",
            helper -> checkPlayerHurtOnlyAfter(helper,
                ModEntities.ENTROPY_KEEPER, 3, 0.25f, "Entropy Keeper entropy burst")));
        tests.add(factory.create("boss_chronos_warden_stone_stance_only_in_phase_2",
            BossPhaseAbilityTests::testWardenStoneStance));
        tests.add(factory.create("boss_temporal_phantom_phase_shift_dodges_attack",
            BossPhaseAbilityTests::testPhantomPhaseShift));
        return tests;
    }

    private static BlockPos liftedPos(int lift) {
        return new BlockPos(1, 2 + lift, 1);
    }

    private static BlockPos attackPos(int index) {
        return liftedPos(FIRST_ATTACK_LIFT + index * LIFT_STEP);
    }

    private static <E extends Mob> E spawnBoss(GameTestHelper helper, RegistrySupplier<EntityType<E>> type,
                                               BlockPos pos) {
        E boss = helper.spawn(type.get(), pos);
        boss.setNoAi(true);
        boss.setNoGravity(true);
        return boss;
    }

    /** Puts a survival mock player 3 blocks from the boss, inside every attack's reach. */
    private static Player spawnPlayerBeside(GameTestHelper helper, BlockPos bossPos) {
        Player player = CompatGameTestHelper.makeMockPlayer(helper);
        BlockPos pos = helper.absolutePos(bossPos.offset(3, 0, 0));
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        player.setNoGravity(true);
        // makeMockPlayer returns a survival player that is not in the level, and the abilities look
        // players up there. The mock ServerPlayer is in the level but takes no damage for its first
        // 60 ticks, which would hide a missing attack.
        helper.getLevel().addFreshEntity(player);
        return player;
    }

    private static void finish(GameTestHelper helper, Mob boss, Player player, String failure) {
        boss.discard();
        if (player != null) {
            player.discard();
        }
        if (failure == null) {
            helper.succeed();
        } else {
            CompatGameTestHelper.fail(helper, failure);
        }
    }

    /** Lowers the boss HP through each step and checks the phase after the next ticks. */
    private static <E extends Mob> void checkPhases(GameTestHelper helper, RegistrySupplier<EntityType<E>> type,
                                                    ToIntFunction<E> phase, PhaseStep... steps) {
        E boss = spawnBoss(helper, type, liftedPos(PHASE_LIFT));
        runPhaseStep(helper, boss, phase, steps, 0);
    }

    private static <E extends Mob> void runPhaseStep(GameTestHelper helper, E boss, ToIntFunction<E> phase,
                                                     PhaseStep[] steps, int index) {
        if (index == steps.length) {
            finish(helper, boss, null, null);
            return;
        }
        PhaseStep step = steps[index];
        boss.setHealth(boss.getMaxHealth() * step.healthFraction());
        helper.runAfterDelay(PHASE_SETTLE_TICKS, () -> {
            int actual = phase.applyAsInt(boss);
            if (actual != step.expectedPhase()) {
                finish(helper, boss, null, "At " + Math.round(step.healthFraction() * 100) + "% HP expected phase "
                    + step.expectedPhase() + " but was " + actual);
                return;
            }
            runPhaseStep(helper, boss, phase, steps, index + 1);
        });
    }

    /**
     * Control then attack: at full HP the player 3 blocks away takes no damage, and after the HP is
     * lowered into the attack's phase it does.
     */
    private static <E extends Mob> void checkPlayerHurtOnlyAfter(GameTestHelper helper,
                                                                 RegistrySupplier<EntityType<E>> type,
                                                                 int attackIndex, float attackHealthFraction,
                                                                 String attackName) {
        BlockPos bossPos = attackPos(attackIndex);
        E boss = spawnBoss(helper, type, bossPos);
        Player player = spawnPlayerBeside(helper, bossPos);
        boss.setTarget(player);
        helper.runAfterDelay(CONTROL_TICKS, () -> {
            if (player.getHealth() < player.getMaxHealth()) {
                finish(helper, boss, player, attackName + " hurt the player at full boss HP");
                return;
            }
            boss.setHealth(boss.getMaxHealth() * attackHealthFraction);
            helper.runAfterDelay(ATTACK_TICKS, () -> {
                if (player.getHealth() < player.getMaxHealth()) {
                    finish(helper, boss, player, null);
                } else {
                    finish(helper, boss, player, attackName + " did not hurt the player " + ATTACK_TICKS
                        + " ticks after the boss dropped to " + Math.round(attackHealthFraction * 100) + "% HP");
                }
            });
        });
    }

    /** Stone Stance is a phase 2 defence, so it stays off at full HP and starts once HP is below 60%. */
    private static void testWardenStoneStance(GameTestHelper helper) {
        BlockPos bossPos = attackPos(4);
        ChronosWardenEntity boss = spawnBoss(helper, ModEntities.CHRONOS_WARDEN, bossPos);
        Player player = spawnPlayerBeside(helper, bossPos);
        boss.setTarget(player);
        helper.runAfterDelay(CONTROL_TICKS, () -> {
            if (boss.isInStoneStance()) {
                finish(helper, boss, player, "Chronos Warden used Stone Stance in phase 1");
                return;
            }
            boss.setHealth(boss.getMaxHealth() * 0.4f);
            helper.runAfterDelay(PHASE_SETTLE_TICKS + 3, () -> {
                if (boss.isInStoneStance()) {
                    finish(helper, boss, player, null);
                } else {
                    finish(helper, boss, player, "Chronos Warden did not enter Stone Stance in phase 2");
                }
            });
        });
    }

    /**
     * Phase Shift dodges 30% of the hits from a living attacker. The roll is random, so the test hits
     * the boss with a negligible amount until one is dodged. 200 tries miss it with a chance of
     * 0.7^200, and the hit that triggers it must return false.
     */
    private static void testPhantomPhaseShift(GameTestHelper helper) {
        BlockPos bossPos = attackPos(5);
        TemporalPhantomEntity boss = spawnBoss(helper, ModEntities.TEMPORAL_PHANTOM, bossPos);
        Player player = spawnPlayerBeside(helper, bossPos);
        if (boss.isPhaseShiftActive()) {
            finish(helper, boss, player, "Temporal Phantom started with Phase Shift active");
            return;
        }
        boolean dodged = false;
        for (int i = 0; i < 200 && !dodged; i++) {
            boss.hurt(player.damageSources().playerAttack(player), 0.001f);
            dodged = boss.isPhaseShiftActive();
        }
        if (!dodged) {
            finish(helper, boss, player, "Temporal Phantom never dodged in 200 hits");
        } else if (!boss.isPhaseShiftActive()) {
            finish(helper, boss, player, "Temporal Phantom dodged a hit but Phase Shift is not active");
        } else {
            finish(helper, boss, player, null);
        }
    }

    private static int privatePhase(Mob boss) {
        try {
            Method method = boss.getClass().getDeclaredMethod("getCurrentPhase");
            method.setAccessible(true);
            return (int) method.invoke(boss);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("No getCurrentPhase() on " + boss.getClass().getName(), e);
        }
    }
}
