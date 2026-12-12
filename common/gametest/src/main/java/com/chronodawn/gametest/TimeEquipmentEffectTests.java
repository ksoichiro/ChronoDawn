package com.chronodawn.gametest;

import com.chronodawn.compat.CompatGameTestHelper;
import com.chronodawn.data.PlayerProgressData;
import com.chronodawn.items.shield.ChronoShieldEffectHandler;
import com.chronodawn.items.shield.ChronoShieldMarker;
import com.chronodawn.items.shield.ChronoShieldTier;
import com.chronodawn.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * GameTests for the time-themed equipment effects the player guide promises: the shield debuff
 * shortening, the Clockstone armor set bonuses, the T2 Speed on block, the T3 Time Echo and the
 * Enhanced Clockstone Sword freeze.
 *
 * Debuffs are given with the /effect command, so they go through the real addEffect path and the
 * Mixin that shortens them. The block success is not reachable through the mock player, which is
 * always creative, so the tests call the handler entry points that the block Mixins call. The
 * sword freeze is rolled up to {@link #MAX_FREEZE_ROLLS} times, which makes a miss practically
 * impossible (0.75 to the 200th power) without changing the code under test. MobEffects constants
 * and the MobEffectInstance constructor differ between versions, so effects are matched by id.
 */
public final class TimeEquipmentEffectTests {

    private static final BlockPos PLAYER_POS = new BlockPos(1, 2, 1);
    private static final BlockPos MOB_POS = new BlockPos(3, 2, 1);
    private static final int NONE = -1;
    private static final int SETTLE_TICKS = 70;
    private static final int SHIELD_RAISE_TICKS = 6;
    private static final int GIVEN_SECONDS = 60;
    private static final int GIVEN_TICKS = GIVEN_SECONDS * 20;
    private static final int MAX_FREEZE_ROLLS = 200;
    private static final int FREEZE_TICKS = 40;
    private static final int FREEZE_AMPLIFIER = 9;

    private TimeEquipmentEffectTests() {
        // Utility class
    }

    public static <T> List<T> generateTests(MobBehaviorTests.TestFactory<T> factory) {
        List<T> tests = new ArrayList<>();
        tests.add(factory.create("time_equipment_no_gear_keeps_full_debuff_duration",
            helper -> withPlayer(helper, TimeEquipmentEffectTests::testNoGearKeepsDuration)));
        for (ShieldSpec shield : ShieldSpec.values()) {
            tests.add(factory.create("time_equipment_" + shield.name + "_main_hand_halves_debuffs",
                helper -> withPlayer(helper, ctx -> testShieldHalves(ctx, shield, InteractionHand.MAIN_HAND))));
            tests.add(factory.create("time_equipment_" + shield.name + "_off_hand_halves_debuffs",
                helper -> withPlayer(helper, ctx -> testShieldHalves(ctx, shield, InteractionHand.OFF_HAND))));
        }
        tests.add(factory.create("time_equipment_shield_and_enhanced_set_stack",
            helper -> withPlayer(helper, TimeEquipmentEffectTests::testShieldAndEnhancedSetStack)));
        tests.add(factory.create("time_equipment_enhanced_set_halves_debuffs",
            helper -> withPlayer(helper, TimeEquipmentEffectTests::testEnhancedSetHalves)));
        tests.add(factory.create("time_equipment_clockstone_set_shortens_only_slowness",
            helper -> withPlayer(helper, TimeEquipmentEffectTests::testClockstoneSetSlownessOnly)));
        tests.add(factory.create("time_equipment_partial_sets_do_not_shorten",
            helper -> withPlayer(helper, TimeEquipmentEffectTests::testPartialSetsDoNotShorten)));
        tests.add(factory.create("time_equipment_t2_shield_block_gives_speed_with_cooldown",
            helper -> withPlayer(helper, TimeEquipmentEffectTests::testT2SpeedOnBlock)));
        tests.add(factory.create("time_equipment_t1_shield_block_gives_no_speed",
            helper -> withPlayer(helper, TimeEquipmentEffectTests::testT1NoSpeedOnBlock)));
        tests.add(factory.create("time_equipment_t3_shield_block_starts_echo_that_absorbs_one_hit",
            helper -> withPlayer(helper, TimeEquipmentEffectTests::testT3EchoAbsorbsOneHit)));
        tests.add(factory.create("time_equipment_t3_echo_does_not_restart_during_cooldown",
            helper -> withPlayer(helper, TimeEquipmentEffectTests::testT3EchoCooldown)));
        tests.add(factory.create("time_equipment_t2_shield_block_starts_no_echo",
            helper -> withPlayer(helper, TimeEquipmentEffectTests::testT2NoEcho)));
        tests.add(factory.create("time_equipment_expired_echo_absorbs_nothing",
            helper -> withPlayer(helper, TimeEquipmentEffectTests::testExpiredEchoAbsorbsNothing)));
        tests.add(factory.create("time_equipment_damage_path_echo_absorbs_hit_without_raised_shield",
            helper -> withPlayer(helper, TimeEquipmentEffectTests::testDamagePathEcho)));
        tests.add(factory.create("time_equipment_damage_path_raised_t2_shield_gives_speed",
            helper -> withPlayer(helper, ctx -> testDamagePathBlock(ctx, ShieldSpec.ENHANCED))));
        tests.add(factory.create("time_equipment_damage_path_raised_t3_shield_starts_echo",
            helper -> withPlayer(helper, ctx -> testDamagePathBlock(ctx, ShieldSpec.ENTROPY))));
        tests.add(factory.create("time_equipment_enhanced_sword_freeze_applies_slowness_x",
            TimeEquipmentEffectTests::testSwordFreeze));
        return tests;
    }

    /** The three shields: their registry name suffix, item and the tier the handler should see. */
    private enum ShieldSpec {
        CLOCKSTONE("clockstone_shield", () -> ModItems.CLOCKSTONE_SHIELD.get(), ChronoShieldTier.T1),
        ENHANCED("enhanced_clockstone_shield", () -> ModItems.ENHANCED_CLOCKSTONE_SHIELD.get(), ChronoShieldTier.T2),
        ENTROPY("entropy_crystal_shield", () -> ModItems.ENTROPY_CRYSTAL_SHIELD.get(), ChronoShieldTier.T3);

        final String name;
        final Supplier<Item> item;
        final ChronoShieldTier tier;

        ShieldSpec(String name, Supplier<Item> item, ChronoShieldTier tier) {
            this.name = name;
            this.item = item;
            this.tier = tier;
        }
    }

    private static void withPlayer(GameTestHelper helper, Consumer<Context> test) {
        ServerPlayer player = CompatGameTestHelper.makeMockServerPlayer(helper);
        if (player == null) {
            CompatGameTestHelper.fail(helper, "Could not create a mock ServerPlayer");
            return;
        }
        Context ctx = new Context(helper, player);
        try {
            BlockPos pos = helper.absolutePos(PLAYER_POS);
            player.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            test.accept(ctx);
        } finally {
            ctx.resetShieldState();
            CompatGameTestHelper.removeMockServerPlayer(helper, player);
        }
    }

    private record Context(GameTestHelper helper, ServerPlayer player) {
        ServerLevel level() {
            return helper.getLevel();
        }

        long now() {
            return level().getGameTime();
        }

        PlayerProgressData data() {
            return PlayerProgressData.get(level());
        }

        void resetShieldState() {
            data().setShieldSpeedCooldownEnd(player.getUUID(), 0L);
            data().setShieldEchoActiveUntil(player.getUUID(), 0L);
            data().setShieldEchoCooldownEnd(player.getUUID(), 0L);
        }

        void hold(Item shield, InteractionHand hand) {
            player.setItemInHand(hand, new ItemStack(shield));
        }

        void wear(String prefix) {
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(item(prefix + "_helmet")));
            player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(item(prefix + "_chestplate")));
            player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(item(prefix + "_leggings")));
            player.setItemSlot(EquipmentSlot.FEET, new ItemStack(item(prefix + "_boots")));
        }

        /** Gives the effect for {@link #GIVEN_SECONDS} seconds through the real addEffect path. */
        void give(String effect) {
            MinecraftServer server = level().getServer();
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "effect give " + player.getStringUUID() + " minecraft:" + effect + " " + GIVEN_SECONDS + " 0 true");
        }

        void clear(String effect) {
            MinecraftServer server = level().getServer();
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "effect clear " + player.getStringUUID() + " minecraft:" + effect);
        }

        /** Fails the test and returns false unless each debuff has the expected duration in ticks. */
        boolean expectDebuffs(String what, int slowness, int weakness, int miningFatigue) {
            give("slowness");
            give("weakness");
            give("mining_fatigue");
            int[] actual = {duration(player, "slowness"), duration(player, "weakness"),
                duration(player, "mining_fatigue")};
            int[] expected = {slowness, weakness, miningFatigue};
            if (actual[0] == expected[0] && actual[1] == expected[1] && actual[2] == expected[2]) {
                return true;
            }
            CompatGameTestHelper.fail(helper, what + ": expected durations (slowness, weakness, mining fatigue) "
                + java.util.Arrays.toString(expected) + " ticks, got " + java.util.Arrays.toString(actual));
            return false;
        }

        boolean fail(String message) {
            CompatGameTestHelper.fail(helper, message);
            return false;
        }
    }

    private static Item item(String path) {
        return BuiltInRegistries.ITEM.stream()
            .filter(item -> {
                var id = BuiltInRegistries.ITEM.getKey(item);
                return id.getNamespace().equals("chronodawn") && id.getPath().equals(path);
            })
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No chronodawn:" + path));
    }

    /** Returns the remaining ticks of the vanilla effect, or {@link #NONE} when the entity does not have it. */
    private static int duration(LivingEntity entity, String effect) {
        String descriptionId = "effect.minecraft." + effect;
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            if (instance.getDescriptionId().equals(descriptionId)) {
                return instance.getDuration();
            }
        }
        return NONE;
    }

    private static int amplifier(LivingEntity entity, String effect) {
        String descriptionId = "effect.minecraft." + effect;
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            if (instance.getDescriptionId().equals(descriptionId)) {
                return instance.getAmplifier();
            }
        }
        return NONE;
    }

    /** Control: without a shield or armor the same commands leave the full duration. */
    private static void testNoGearKeepsDuration(Context ctx) {
        if (ctx.expectDebuffs("no gear", GIVEN_TICKS, GIVEN_TICKS, GIVEN_TICKS)) {
            ctx.helper().succeed();
        }
    }

    private static void testShieldHalves(Context ctx, ShieldSpec shield, InteractionHand hand) {
        ctx.hold(shield.item.get(), hand);
        int half = GIVEN_TICKS / 2;
        if (ctx.expectDebuffs(shield.name + " in " + hand, half, half, half)) {
            ctx.helper().succeed();
        }
    }

    private static void testShieldAndEnhancedSetStack(Context ctx) {
        ctx.hold(ModItems.CLOCKSTONE_SHIELD.get(), InteractionHand.OFF_HAND);
        ctx.wear("enhanced_clockstone");
        int quarter = GIVEN_TICKS / 4;
        if (ctx.expectDebuffs("shield and Enhanced Clockstone set", quarter, quarter, quarter)) {
            ctx.helper().succeed();
        }
    }

    private static void testEnhancedSetHalves(Context ctx) {
        ctx.wear("enhanced_clockstone");
        int half = GIVEN_TICKS / 2;
        if (ctx.expectDebuffs("Enhanced Clockstone set", half, half, half)) {
            ctx.helper().succeed();
        }
    }

    private static void testClockstoneSetSlownessOnly(Context ctx) {
        ctx.wear("clockstone");
        if (ctx.expectDebuffs("Clockstone set", GIVEN_TICKS * 3 / 4, GIVEN_TICKS, GIVEN_TICKS)) {
            ctx.helper().succeed();
        }
    }

    /** Three of four pieces, or a mixed set, is not a set. */
    private static void testPartialSetsDoNotShorten(Context ctx) {
        ctx.wear("clockstone");
        ctx.player().setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        if (!ctx.expectDebuffs("three Clockstone pieces", GIVEN_TICKS, GIVEN_TICKS, GIVEN_TICKS)) {
            return;
        }
        ctx.wear("enhanced_clockstone");
        ctx.player().setItemSlot(EquipmentSlot.FEET, new ItemStack(item("clockstone_boots")));
        ctx.clear("slowness");
        ctx.clear("weakness");
        ctx.clear("mining_fatigue");
        // Mixed set: no Enhanced bonus and no Clockstone bonus.
        if (ctx.expectDebuffs("mixed set", GIVEN_TICKS, GIVEN_TICKS, GIVEN_TICKS)) {
            ctx.helper().succeed();
        }
    }

    /** Holds the shield of the spec and reports a successful block, as the block Mixin does. */
    private static void block(Context ctx, ShieldSpec shield) {
        ctx.hold(shield.item.get(), InteractionHand.MAIN_HAND);
        ChronoShieldTier tier = ((ChronoShieldMarker) shield.item.get()).getChronoShieldTier();
        ChronoShieldEffectHandler.onBlockSuccess(ctx.player(), tier);
    }

    private static void testT2SpeedOnBlock(Context ctx) {
        block(ctx, ShieldSpec.ENHANCED);
        if (duration(ctx.player(), "speed") != 20 || amplifier(ctx.player(), "speed") != 0) {
            ctx.fail("expected Speed I for 20 ticks after the T2 block, got duration "
                + duration(ctx.player(), "speed") + " amplifier " + amplifier(ctx.player(), "speed"));
            return;
        }
        // A second block inside the 3 second cooldown must not give Speed again.
        ctx.clear("speed");
        block(ctx, ShieldSpec.ENHANCED);
        if (duration(ctx.player(), "speed") != NONE) {
            ctx.fail("the second block inside the cooldown must not give Speed");
            return;
        }
        long cooldownEnd = ctx.data().getShieldSpeedCooldownEnd(ctx.player().getUUID());
        if (cooldownEnd - ctx.now() != 60) {
            ctx.fail("expected a 60 tick cooldown from the first block, got " + (cooldownEnd - ctx.now()));
            return;
        }
        // Once the cooldown has passed the next block gives Speed again.
        ctx.data().setShieldSpeedCooldownEnd(ctx.player().getUUID(), ctx.now());
        block(ctx, ShieldSpec.ENHANCED);
        if (duration(ctx.player(), "speed") != 20) {
            ctx.fail("a block after the cooldown should give Speed again");
            return;
        }
        ctx.helper().succeed();
    }

    private static void testT1NoSpeedOnBlock(Context ctx) {
        block(ctx, ShieldSpec.CLOCKSTONE);
        if (duration(ctx.player(), "speed") != NONE) {
            ctx.fail("the T1 shield must not give Speed on block");
            return;
        }
        ctx.helper().succeed();
    }

    private static void testT3EchoAbsorbsOneHit(Context ctx) {
        java.util.UUID id = ctx.player().getUUID();
        block(ctx, ShieldSpec.ENTROPY);
        long activeUntil = ctx.data().getShieldEchoActiveUntil(id);
        if (activeUntil - ctx.now() != 100) {
            ctx.fail("expected the echo to be active for 100 ticks, got " + (activeUntil - ctx.now()));
            return;
        }
        // The first incoming hit is absorbed even though the shield is not raised.
        if (!ChronoShieldEffectHandler.tryConsumeEcho(ctx.player())) {
            ctx.fail("the echo should absorb a hit inside its window");
            return;
        }
        if (ctx.data().getShieldEchoActiveUntil(id) != 0L
            || ctx.data().getShieldEchoCooldownEnd(id) - ctx.now() != 600) {
            ctx.fail("consuming the echo should end it and start the 600 tick cooldown");
            return;
        }
        // It is spent: the next hit is not absorbed.
        if (ChronoShieldEffectHandler.tryConsumeEcho(ctx.player())) {
            ctx.fail("a spent echo must not absorb a second hit");
            return;
        }
        ctx.helper().succeed();
    }

    private static void testT3EchoCooldown(Context ctx) {
        java.util.UUID id = ctx.player().getUUID();
        block(ctx, ShieldSpec.ENTROPY);
        ChronoShieldEffectHandler.tryConsumeEcho(ctx.player());
        // A block during the cooldown must not start another echo.
        block(ctx, ShieldSpec.ENTROPY);
        if (ctx.data().getShieldEchoActiveUntil(id) != 0L) {
            ctx.fail("a block during the echo cooldown must not start an echo");
            return;
        }
        if (ChronoShieldEffectHandler.tryConsumeEcho(ctx.player())) {
            ctx.fail("nothing should be absorbed during the echo cooldown");
            return;
        }
        // After the cooldown a block starts an echo again.
        ctx.data().setShieldEchoCooldownEnd(id, ctx.now());
        block(ctx, ShieldSpec.ENTROPY);
        if (ctx.data().getShieldEchoActiveUntil(id) - ctx.now() != 100) {
            ctx.fail("a block after the cooldown should start an echo");
            return;
        }
        ctx.helper().succeed();
    }

    private static void testT2NoEcho(Context ctx) {
        block(ctx, ShieldSpec.ENHANCED);
        if (ctx.data().getShieldEchoActiveUntil(ctx.player().getUUID()) != 0L
            || ChronoShieldEffectHandler.tryConsumeEcho(ctx.player())) {
            ctx.fail("only the T3 shield starts a Time Echo");
            return;
        }
        ctx.helper().succeed();
    }

    private static void testExpiredEchoAbsorbsNothing(Context ctx) {
        ctx.hold(ModItems.ENTROPY_CRYSTAL_SHIELD.get(), InteractionHand.MAIN_HAND);
        // The window ends at this tick, so it is over for any hit from now on.
        ctx.data().setShieldEchoActiveUntil(ctx.player().getUUID(), ctx.now());
        if (ChronoShieldEffectHandler.tryConsumeEcho(ctx.player())) {
            ctx.fail("an echo whose window has passed must not absorb a hit");
            return;
        }
        ctx.helper().succeed();
    }

    /**
     * Ticks the player until the join protection (60 ticks) is over. {@code ServerPlayer#hurt} returns
     * early while it lasts, so the damage Mixins would never run. The mock player being creative does
     * not stop them: the Mixins sit at the head of the damage entry, ahead of the creative checks.
     */
    private static void settle(Context ctx) {
        for (int i = 0; i < SETTLE_TICKS; i++) {
            ctx.player().tick();
        }
    }

    /** Hits the player from the mob position through the real damage entry, so the damage Mixins run. */
    private static boolean hit(Context ctx) {
        Mob attacker = ctx.helper().spawn(zombieType(), MOB_POS);
        attacker.setNoAi(true);
        return CompatGameTestHelper.hurt(ctx.player(), ctx.level().damageSources().mobAttack(attacker), 4.0F);
    }

    /** The Time Echo absorbs a blockable hit even though the shield is not raised (damage Mixin). */
    private static void testDamagePathEcho(Context ctx) {
        java.util.UUID id = ctx.player().getUUID();
        // Without this Player#hurt would drop the hit for the creative mock player anyway, and the test
        // could not tell whether the Mixin cancelled it.
        ctx.player().getAbilities().invulnerable = false;
        settle(ctx);
        ctx.data().setShieldEchoActiveUntil(id, ctx.now() + 100);
        if (ctx.player().isBlocking()) {
            ctx.fail("the player must not be blocking in this test");
            return;
        }
        // A hit that bypasses shields is not blockable, so the echo must be left alone.
        CompatGameTestHelper.hurt(ctx.player(), ctx.level().damageSources().magic(), 1.0F);
        if (ctx.data().getShieldEchoActiveUntil(id) == 0L) {
            ctx.fail("a shield-bypassing hit must not consume the echo");
            return;
        }
        float healthBefore = ctx.player().getHealth();
        boolean applied = hit(ctx);
        if (applied) {
            ctx.fail("the echo should absorb the hit so hurt returns false");
            return;
        }
        if (ctx.player().getHealth() < healthBefore) {
            ctx.fail("the absorbed hit must not hurt the player, health is " + ctx.player().getHealth());
            return;
        }
        if (ctx.data().getShieldEchoActiveUntil(id) != 0L
            || ctx.data().getShieldEchoCooldownEnd(id) - ctx.now() != 600) {
            ctx.fail("the absorbed hit should end the echo and start the 600 tick cooldown");
            return;
        }
        ctx.helper().succeed();
    }

    /** A hit that a raised Chrono shield blocks reaches the block Mixin and starts the tier's effect. */
    private static void testDamagePathBlock(Context ctx, ShieldSpec shield) {
        // Player#hurt drops every hit for a creative player after the Mixin head, which is before the
        // vanilla shield code. The block Mixin sits inside that code, so the player must be harmable.
        ctx.player().getAbilities().invulnerable = false;
        ctx.hold(shield.item.get(), InteractionHand.MAIN_HAND);
        ctx.player().startUsingItem(InteractionHand.MAIN_HAND);
        // The mob is east of the player, so face east (+x is yaw -90). The shield angle check reads the
        // head rotation, not the body rotation.
        ctx.player().setYRot(-90.0F);
        ctx.player().setYHeadRot(-90.0F);
        settle(ctx);
        // tick() only counts down the join protection. doTick() runs the entity tick that advances the
        // item use, and a shield blocks only after it has been raised for 5 ticks.
        for (int i = 0; i < SHIELD_RAISE_TICKS; i++) {
            ctx.player().doTick();
        }
        if (!ctx.player().isBlocking()) {
            ctx.fail("the raised shield should be blocking before the hit");
            return;
        }
        hit(ctx);
        if (shield.tier == ChronoShieldTier.T2 && duration(ctx.player(), "speed") != 20) {
            ctx.fail("the blocked hit should give Speed for 20 ticks, got " + duration(ctx.player(), "speed"));
            return;
        }
        if (shield.tier == ChronoShieldTier.T3
            && ctx.data().getShieldEchoActiveUntil(ctx.player().getUUID()) - ctx.now() != 100) {
            ctx.fail("the blocked hit should start a 100 tick echo");
            return;
        }
        ctx.helper().succeed();
    }

    /** Each hit rolls 25%, so the test hits until the freeze shows and checks what it applied. */
    private static void testSwordFreeze(GameTestHelper helper) {
        ServerPlayer player = CompatGameTestHelper.makeMockServerPlayer(helper);
        if (player == null) {
            CompatGameTestHelper.fail(helper, "Could not create a mock ServerPlayer");
            return;
        }
        Mob target = null;
        try {
            target = helper.spawn(zombieType(), MOB_POS);
            ItemStack sword = new ItemStack(ModItems.ENHANCED_CLOCKSTONE_SWORD.get());
            for (int i = 0; i < MAX_FREEZE_ROLLS && duration(target, "slowness") == NONE; i++) {
                sword.getItem().hurtEnemy(sword, target, player);
            }
            int duration = duration(target, "slowness");
            int amplifier = amplifier(target, "slowness");
            if (duration == NONE) {
                CompatGameTestHelper.fail(helper, "no freeze after " + MAX_FREEZE_ROLLS + " hits");
            } else if (duration != FREEZE_TICKS || amplifier != FREEZE_AMPLIFIER) {
                CompatGameTestHelper.fail(helper, "expected Slowness X (amplifier " + FREEZE_AMPLIFIER + ") for "
                    + FREEZE_TICKS + " ticks, got amplifier " + amplifier + " for " + duration + " ticks");
            } else {
                helper.succeed();
            }
        } finally {
            CompatGameTestHelper.removeMockServerPlayer(helper, player);
        }
    }

    /** Looks the type up by path because Minecraft 26.x renamed the EntityType constants. */
    @SuppressWarnings("unchecked")
    private static EntityType<? extends Mob> zombieType() {
        return (EntityType<? extends Mob>) BuiltInRegistries.ENTITY_TYPE.stream()
            .filter(type -> BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath().equals("zombie"))
            .findFirst()
            .orElseThrow();
    }
}
