package com.chronodawn.gametest;

import com.chronodawn.compat.CompatGameTestHelper;
import com.chronodawn.entities.misc.TemporalEchoDecoyEntity;
import com.chronodawn.items.artifacts.TimeTyrantArmorAbilityHandler;
import com.chronodawn.registry.ModEntities;
import com.chronodawn.registry.ModItems;
import dev.architectury.event.EventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * GameTests for the Time Tyrant armor abilities: Temporal Rollback (Time Tyrant's Mail) and
 * Temporal Echo (Echoing Time Boots).
 *
 * The tests call the handler's entry points directly instead of killing the player. GameTest's
 * mock server player is always creative, and the handler only needs the death event and the
 * tick hook. The rollback roll is pinned with forceRollbackChance, and the tick cadence is
 * skipped through recordSnapshot and performTemporalEcho, so no test depends on luck or on the
 * game time of the test world.
 */
public final class TimeTyrantArmorTests {

    private static final BlockPos START_POS = new BlockPos(1, 2, 1);
    private static final BlockPos MOVED_POS = new BlockPos(4, 2, 4);
    private static final float RECORDED_HEALTH = 15.0f;
    private static final double POSITION_EPSILON = 0.01;

    private TimeTyrantArmorTests() {
        // Utility class
    }

    public static <T> List<T> generateTests(MobBehaviorTests.TestFactory<T> factory) {
        List<T> tests = new ArrayList<>();
        tests.add(factory.create("time_tyrant_rollback_cancels_death_and_restores_state",
            helper -> withPlayer(helper, TimeTyrantArmorTests::testRollbackRestoresState)));
        tests.add(factory.create("time_tyrant_rollback_blocked_during_cooldown",
            helper -> withPlayer(helper, TimeTyrantArmorTests::testRollbackBlockedDuringCooldown)));
        tests.add(factory.create("time_tyrant_rollback_ignores_bypassing_damage",
            helper -> withPlayer(helper, TimeTyrantArmorTests::testRollbackIgnoresBypassingDamage)));
        tests.add(factory.create("time_tyrant_rollback_needs_mail_and_successful_roll",
            helper -> withPlayer(helper, TimeTyrantArmorTests::testRollbackNeedsMailAndRoll)));
        tests.add(factory.create("time_tyrant_echo_places_decoy_and_redirects_pursuer",
            helper -> withPlayer(helper, TimeTyrantArmorTests::testEchoRedirectsPursuer)));
        tests.add(factory.create("time_tyrant_echo_needs_pursuer_and_keeps_cooldown",
            helper -> withPlayer(helper, TimeTyrantArmorTests::testEchoWithoutPursuerKeepsCooldown)));
        return tests;
    }

    /**
     * Runs a test with a fresh mock player and always restores the global handler state.
     */
    private static void withPlayer(GameTestHelper helper, Consumer<PlayerContext> test) {
        ServerPlayer player = CompatGameTestHelper.makeMockServerPlayer(helper);
        if (player == null) {
            CompatGameTestHelper.fail(helper, "Could not create a mock ServerPlayer");
            return;
        }
        TimeTyrantArmorAbilityHandler.forgetPlayer(player.getUUID());
        try {
            test.accept(new PlayerContext(helper, player));
        } finally {
            TimeTyrantArmorAbilityHandler.forceRollbackChance(null);
            TimeTyrantArmorAbilityHandler.forgetPlayer(player.getUUID());
            CompatGameTestHelper.removeMockServerPlayer(helper, player);
        }
    }

    private record PlayerContext(GameTestHelper helper, ServerPlayer player) {
        ServerLevel level() {
            return helper.getLevel();
        }

        double x(BlockPos pos) {
            return helper.absolutePos(pos).getX() + 0.5;
        }

        double y(BlockPos pos) {
            return helper.absolutePos(pos).getY();
        }

        double z(BlockPos pos) {
            return helper.absolutePos(pos).getZ() + 0.5;
        }

        void teleport(BlockPos pos) {
            player.teleportTo(x(pos), y(pos), z(pos));
        }

        void wearMail() {
            player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.TIME_TYRANT_MAIL.get()));
        }

        void wearBoots() {
            player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.ECHOING_TIME_BOOTS.get()));
        }

        /**
         * Records the state to rewind to, then moves the player and leaves them on the last hit point.
         */
        void recordThenMoveAndWound() {
            player.setHealth(RECORDED_HEALTH);
            teleport(START_POS);
            TimeTyrantArmorAbilityHandler.recordSnapshot(player, level().getGameTime());
            teleport(MOVED_POS);
            player.setHealth(1.0f);
        }

        EventResult die(DamageSource source) {
            return TimeTyrantArmorAbilityHandler.onLivingDeath(player, source);
        }

        boolean fail(String message) {
            CompatGameTestHelper.fail(helper, message);
            return false;
        }

        boolean isAt(BlockPos pos) {
            return Math.abs(player.getX() - x(pos)) < POSITION_EPSILON
                && Math.abs(player.getY() - y(pos)) < POSITION_EPSILON
                && Math.abs(player.getZ() - z(pos)) < POSITION_EPSILON;
        }

        String where() {
            return String.format("(%.2f, %.2f, %.2f)", player.getX(), player.getY(), player.getZ());
        }
    }

    /**
     * Test: with the Mail worn and a successful roll, the death is cancelled and the player
     * is back at the recorded health and position.
     */
    private static void testRollbackRestoresState(PlayerContext ctx) {
        TimeTyrantArmorAbilityHandler.forceRollbackChance(1.0f);
        ctx.wearMail();
        ctx.recordThenMoveAndWound();

        EventResult result = ctx.die(ctx.level().damageSources().generic());
        if (!result.interruptsFurtherEvaluation() || result.isTrue()) {
            ctx.fail("expected the death to be cancelled (interruptFalse), got " + result);
            return;
        }
        if (ctx.player().getHealth() != RECORDED_HEALTH) {
            ctx.fail("expected health " + RECORDED_HEALTH + " after the rollback, got " + ctx.player().getHealth());
            return;
        }
        if (!ctx.isAt(START_POS)) {
            ctx.fail("expected the player back at the recorded position, got " + ctx.where());
            return;
        }
        ctx.helper().succeed();
    }

    /**
     * Test: a second death inside the 60 second cooldown is not cancelled, even with a successful roll.
     */
    private static void testRollbackBlockedDuringCooldown(PlayerContext ctx) {
        TimeTyrantArmorAbilityHandler.forceRollbackChance(1.0f);
        ctx.wearMail();
        ctx.recordThenMoveAndWound();
        EventResult first = ctx.die(ctx.level().damageSources().generic());
        if (!first.interruptsFurtherEvaluation()) {
            ctx.fail("the first death should have been cancelled, got " + first);
            return;
        }

        // The rollback clears the history, so seed it again: only the cooldown can stop the second one.
        ctx.recordThenMoveAndWound();
        EventResult second = ctx.die(ctx.level().damageSources().generic());
        if (second.interruptsFurtherEvaluation()) {
            ctx.fail("the second death inside the cooldown must not be cancelled, got " + second);
            return;
        }
        if (!ctx.isAt(MOVED_POS) || ctx.player().getHealth() != 1.0f) {
            ctx.fail("the player must be left untouched when the cooldown blocks the rollback, got "
                + ctx.where() + " health " + ctx.player().getHealth());
            return;
        }
        ctx.helper().succeed();
    }

    /**
     * Test: damage that bypasses invulnerability (/kill, the void) is never rolled back.
     */
    private static void testRollbackIgnoresBypassingDamage(PlayerContext ctx) {
        TimeTyrantArmorAbilityHandler.forceRollbackChance(1.0f);
        ctx.wearMail();
        ctx.recordThenMoveAndWound();

        EventResult result = ctx.die(ctx.level().damageSources().genericKill());
        if (result.interruptsFurtherEvaluation()) {
            ctx.fail("generic_kill damage must not be rolled back, got " + result);
            return;
        }
        if (!ctx.isAt(MOVED_POS) || ctx.player().getHealth() != 1.0f) {
            ctx.fail("the player must be left untouched, got " + ctx.where()
                + " health " + ctx.player().getHealth());
            return;
        }
        // The bypass must not have spent the cooldown either: a normal death still rolls back.
        EventResult normal = ctx.die(ctx.level().damageSources().generic());
        if (!normal.interruptsFurtherEvaluation()) {
            ctx.fail("a normal death after the bypassing one should still roll back, got " + normal);
            return;
        }
        ctx.helper().succeed();
    }

    /**
     * Test: no Mail, or a failed roll, means the death goes through.
     */
    private static void testRollbackNeedsMailAndRoll(PlayerContext ctx) {
        // Without the Mail, even a guaranteed roll must not rewind.
        TimeTyrantArmorAbilityHandler.forceRollbackChance(1.0f);
        ctx.recordThenMoveAndWound();
        EventResult noMail = ctx.die(ctx.level().damageSources().generic());
        if (noMail.interruptsFurtherEvaluation()) {
            ctx.fail("a player without the Mail must not be rolled back, got " + noMail);
            return;
        }

        // With the Mail but a failed roll, the death goes through as well.
        TimeTyrantArmorAbilityHandler.forceRollbackChance(0.0f);
        ctx.wearMail();
        ctx.recordThenMoveAndWound();
        EventResult failedRoll = ctx.die(ctx.level().damageSources().generic());
        if (failedRoll.interruptsFurtherEvaluation()) {
            ctx.fail("a failed roll must not roll back, got " + failedRoll);
            return;
        }
        ctx.helper().succeed();
    }

    private static List<TemporalEchoDecoyEntity> decoysNear(PlayerContext ctx) {
        AABB area = ctx.player().getBoundingBox().inflate(4.0);
        return ctx.level().getEntitiesOfClass(TemporalEchoDecoyEntity.class, area, e -> !(e instanceof TestPursuer));
    }

    /**
     * A mob that keeps whatever target it is given. The mock player always reports creative, and
     * since 26.3 Mob#getTarget hides a creative player, so a vanilla mob could never show as a
     * pursuer of the mock. It extends the decoy only because that mob exists in every version;
     * decoysNear skips it.
     */
    private static final class TestPursuer extends TemporalEchoDecoyEntity {
        private LivingEntity rawTarget;

        TestPursuer(Level level) {
            super(ModEntities.TEMPORAL_ECHO_DECOY.get(), level);
        }

        @Override
        public LivingEntity getTarget() {
            return rawTarget;
        }

        @Override
        public void setTarget(LivingEntity target) {
            rawTarget = target;
        }
    }

    private static Mob spawnPursuer(PlayerContext ctx, BlockPos pos, boolean targetPlayer) {
        TestPursuer pursuer = new TestPursuer(ctx.level());
        pursuer.setPos(ctx.x(pos), ctx.y(pos), ctx.z(pos));
        if (!ctx.level().addFreshEntity(pursuer)) {
            ctx.fail("setup: could not add the pursuer");
        }
        if (targetPlayer) {
            pursuer.setTarget(ctx.player());
        }
        return pursuer;
    }

    /**
     * Test: sprinting in the Boots with a mob targeting the wearer leaves a decoy and moves the
     * mob's target to it. The cooldown then stops a second decoy.
     */
    private static void testEchoRedirectsPursuer(PlayerContext ctx) {
        ctx.wearBoots();
        ctx.teleport(START_POS);
        ctx.player().setSprinting(true);
        if (!ctx.player().isSprinting()) {
            ctx.fail("setup: the player is not sprinting");
            return;
        }
        Mob zombie = spawnPursuer(ctx, MOVED_POS, true);

        TimeTyrantArmorAbilityHandler.performTemporalEcho(ctx.player());

        List<TemporalEchoDecoyEntity> decoys = decoysNear(ctx);
        if (decoys.size() != 1) {
            ctx.fail("expected exactly one decoy, found " + decoys.size());
            return;
        }
        if (zombie.getTarget() != decoys.get(0)) {
            ctx.fail("the pursuer should now target the decoy, got " + zombie.getTarget());
            return;
        }

        // Within the cooldown a new pursuer must not get another decoy.
        Mob second = spawnPursuer(ctx, MOVED_POS, true);
        TimeTyrantArmorAbilityHandler.performTemporalEcho(ctx.player());
        if (decoysNear(ctx).size() != 1 || second.getTarget() != ctx.player()) {
            ctx.fail("the cooldown must block a second echo, decoys: " + decoysNear(ctx).size()
                + ", target: " + second.getTarget());
            return;
        }
        ctx.helper().succeed();
    }

    /**
     * Test: with nothing chasing the wearer, or without sprinting, no decoy appears and the
     * cooldown is not spent, so the echo works once a pursuer shows up.
     */
    private static void testEchoWithoutPursuerKeepsCooldown(PlayerContext ctx) {
        ctx.wearBoots();
        ctx.teleport(START_POS);
        ctx.player().setSprinting(true);

        TimeTyrantArmorAbilityHandler.performTemporalEcho(ctx.player());
        if (!decoysNear(ctx).isEmpty()) {
            ctx.fail("a decoy appeared with no pursuer");
            return;
        }

        // A mob that is nearby but does not target the wearer is not a pursuer.
        spawnPursuer(ctx, MOVED_POS, false);
        TimeTyrantArmorAbilityHandler.performTemporalEcho(ctx.player());
        if (!decoysNear(ctx).isEmpty()) {
            ctx.fail("a decoy appeared for a mob that does not target the wearer");
            return;
        }

        // Not sprinting: a pursuer alone is not enough.
        Mob zombie = spawnPursuer(ctx, MOVED_POS, true);
        ctx.player().setSprinting(false);
        TimeTyrantArmorAbilityHandler.performTemporalEcho(ctx.player());
        if (!decoysNear(ctx).isEmpty()) {
            ctx.fail("a decoy appeared while the wearer was not sprinting");
            return;
        }

        // None of the above may have spent the cooldown.
        ctx.player().setSprinting(true);
        TimeTyrantArmorAbilityHandler.performTemporalEcho(ctx.player());
        if (decoysNear(ctx).size() != 1 || !(zombie.getTarget() instanceof TemporalEchoDecoyEntity)) {
            ctx.fail("the echo should work once sprinting with a pursuer, decoys: " + decoysNear(ctx).size()
                + ", target: " + zombie.getTarget());
            return;
        }
        ctx.helper().succeed();
    }
}
