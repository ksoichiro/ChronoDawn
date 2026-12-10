package com.chronodawn.gametest;

import com.chronodawn.compat.CompatGameTestHelper;
import com.chronodawn.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * GameTests for the Status Reversal of the Unstable Pocket Watch.
 *
 * The tests run the real item use on a mock server player, so the cooldown handling in each
 * version's UnstablePocketWatchItem is covered too. Effects are given with the /effect command
 * and read back by description id, because this file compiles against every Minecraft version
 * and the MobEffects constants and the MobEffectInstance constructor differ between them.
 *
 * The 10 block radius reaches into the neighbouring test areas, which sit only a few blocks
 * apart. Each test therefore lifts its player and mobs to its own height above the test floor,
 * so neither the other tests here nor any other mob test can give or take an effect.
 */
public final class UnstablePocketWatchTests {

    private static final BlockPos PLAYER_POS = new BlockPos(1, 2, 1);
    private static final BlockPos NEAR_MOB_POS = new BlockPos(4, 2, 1);
    /** 12 blocks from the player, outside the 10 block radius. */
    private static final BlockPos FAR_MOB_POS = new BlockPos(13, 2, 1);
    private static final int NONE = -1;
    /** Heights above the test floor, at least 20 blocks apart and above any other test's mobs. */
    private static final int SWAP_LIFT = 30;
    private static final int COOLDOWN_LIFT = 50;
    private static final int NO_EFFECTS_LIFT = 70;
    private static final int AMBIENT_LIFT = 90;
    private static final int REFUSING_MOB_LIFT = 110;

    private UnstablePocketWatchTests() {
        // Utility class
    }

    public static <T> List<T> generateTests(MobBehaviorTests.TestFactory<T> factory) {
        List<T> tests = new ArrayList<>();
        tests.add(factory.create("unstable_pocket_watch_swaps_speed_effects_in_range",
            helper -> withPlayer(helper, SWAP_LIFT, UnstablePocketWatchTests::testSwapsInRange)));
        tests.add(factory.create("unstable_pocket_watch_does_nothing_on_cooldown",
            helper -> withPlayer(helper, COOLDOWN_LIFT, UnstablePocketWatchTests::testNothingOnCooldown)));
        tests.add(factory.create("unstable_pocket_watch_without_effects_skips_cooldown",
            helper -> withPlayer(helper, NO_EFFECTS_LIFT, UnstablePocketWatchTests::testNoEffectsSkipsCooldown)));
        tests.add(factory.create("unstable_pocket_watch_ignores_ambient_effects",
            helper -> withPlayer(helper, AMBIENT_LIFT, UnstablePocketWatchTests::testIgnoresAmbientEffects)));
        tests.add(factory.create("unstable_pocket_watch_keeps_effect_no_mob_can_take",
            helper -> withPlayer(helper, REFUSING_MOB_LIFT, UnstablePocketWatchTests::testKeepsEffectNoMobCanTake)));
        return tests;
    }

    /**
     * Runs a test synchronously, so the lifted player and mobs never fall, and removes the mobs
     * afterwards because they sit outside the test structure that GameTest clears.
     */
    private static void withPlayer(GameTestHelper helper, int lift, Consumer<Context> test) {
        ServerPlayer player = CompatGameTestHelper.makeMockServerPlayer(helper);
        if (player == null) {
            CompatGameTestHelper.fail(helper, "Could not create a mock ServerPlayer");
            return;
        }
        Context ctx = new Context(helper, player, lift, new ArrayList<>());
        try {
            BlockPos pos = helper.absolutePos(PLAYER_POS.above(lift));
            player.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.UNSTABLE_POCKET_WATCH.get()));
            test.accept(ctx);
        } finally {
            ctx.mobs().forEach(Entity::discard);
            CompatGameTestHelper.removeMockServerPlayer(helper, player);
        }
    }

    private record Context(GameTestHelper helper, ServerPlayer player, int lift, List<Mob> mobs) {
        void use() {
            player.getItemInHand(InteractionHand.MAIN_HAND)
                .use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        }

        Mob spawnZombie(BlockPos pos) {
            return spawn(entityType("minecraft", "zombie"), pos);
        }

        Mob spawn(EntityType<? extends Mob> type, BlockPos pos) {
            Mob mob = helper.spawn(type, pos.above(lift));
            mobs.add(mob);
            return mob;
        }

        void give(Entity entity, String effect, int amplifier) {
            run("effect give " + entity.getStringUUID() + " minecraft:" + effect + " 60 " + amplifier + " true");
        }

        /**
         * Gives an effect without the /effect command. The command finds its target by UUID, and a
         * mob 12 blocks from the player can sit in a chunk that is not entity-ticking at the random
         * test position (getEntity returns null), so the command skips it and the test fails on some
         * runs. The effect is copied from the player's instance, because the MobEffects constants
         * differ between versions. The player's own instance of that effect is put back afterwards.
         */
        void giveWithoutCommand(LivingEntity entity, String effect, int amplifier) {
            MobEffectInstance previous = player.getActiveEffects().stream()
                .filter(instance -> instance.getDescriptionId().equals("effect.minecraft." + effect))
                .findFirst()
                .map(MobEffectInstance::new)
                .orElse(null);
            give(player, effect, amplifier);
            MobEffectInstance template = new MobEffectInstance(find(player, effect));
            run("effect clear " + player.getStringUUID() + " minecraft:" + effect);
            if (previous != null) {
                player.addEffect(previous);
            }
            entity.addEffect(template);
        }

        /**
         * Replaces the entity's effect with an ambient copy, like the one Time Distortion puts on
         * mobs in the Chrono Dawn dimension. /effect cannot make ambient effects, so the copy is
         * built with {@link #ambientCopy}.
         */
        void makeAmbient(LivingEntity entity, String effect) {
            MobEffectInstance ambient = ambientCopy(find(entity, effect));
            run("effect clear " + entity.getStringUUID() + " minecraft:" + effect);
            entity.addEffect(ambient);
        }

        private void run(String command) {
            MinecraftServer server = helper.getLevel().getServer();
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                command);
        }

        /** Fails the test and returns false unless the entity has exactly the expected speed effects. */
        boolean expect(String who, LivingEntity entity, int speed, int slowness) {
            int actualSpeed = amplifier(entity, "speed");
            int actualSlowness = amplifier(entity, "slowness");
            if (actualSpeed == speed && actualSlowness == slowness) {
                return true;
            }
            CompatGameTestHelper.fail(helper, who + ": expected speed " + describe(speed)
                + " and slowness " + describe(slowness) + ", got speed " + describe(actualSpeed)
                + " and slowness " + describe(actualSlowness));
            return false;
        }
    }

    /**
     * Looks a type up by id because Minecraft 26.x no longer exposes the vanilla EntityType
     * constants under the same names as older versions.
     */
    @SuppressWarnings("unchecked")
    private static EntityType<? extends Mob> entityType(String namespace, String path) {
        return (EntityType<? extends Mob>) BuiltInRegistries.ENTITY_TYPE.stream()
            .filter(type -> BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals(namespace)
                && BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath().equals(path))
            .findFirst()
            .orElseThrow();
    }

    /**
     * Returns an ambient copy of the instance. The MobEffectInstance constructor takes a MobEffect
     * on 1.20.1 and a Holder later, so the (effect, duration, amplifier, ambient, visible)
     * constructor is found by its parameter types.
     */
    private static MobEffectInstance ambientCopy(MobEffectInstance source) {
        for (Constructor<?> constructor : MobEffectInstance.class.getConstructors()) {
            Class<?>[] params = constructor.getParameterTypes();
            if (params.length == 5 && params[0].isInstance(source.getEffect())
                && params[1] == int.class && params[2] == int.class
                && params[3] == boolean.class && params[4] == boolean.class) {
                try {
                    return (MobEffectInstance) constructor.newInstance(
                        source.getEffect(), source.getDuration(), source.getAmplifier(), true, false);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException("Could not copy " + source.getDescriptionId(), e);
                }
            }
        }
        throw new IllegalStateException("No MobEffectInstance(effect, int, int, boolean, boolean) constructor");
    }

    private static MobEffectInstance find(LivingEntity entity, String effect) {
        String descriptionId = "effect.minecraft." + effect;
        return entity.getActiveEffects().stream()
            .filter(instance -> instance.getDescriptionId().equals(descriptionId))
            .findFirst()
            .orElseThrow();
    }

    /** Returns the amplifier of the vanilla effect, or {@link #NONE} when the entity does not have it. */
    private static int amplifier(LivingEntity entity, String effect) {
        String descriptionId = "effect.minecraft." + effect;
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            if (instance.getDescriptionId().equals(descriptionId)) {
                return instance.getAmplifier();
            }
        }
        return NONE;
    }

    private static String describe(int amplifier) {
        return amplifier == NONE ? "none" : "amplifier " + amplifier;
    }

    /** The player's Slowness goes to the near mob, its Speed comes back, and the far mob is untouched. */
    private static void testSwapsInRange(Context ctx) {
        Mob near = ctx.spawnZombie(NEAR_MOB_POS);
        Mob far = ctx.spawnZombie(FAR_MOB_POS);
        ctx.give(ctx.player(), "slowness", 1);
        ctx.give(near, "speed", 0);
        ctx.giveWithoutCommand(far, "speed", 2);

        ctx.use();

        if (ctx.expect("player", ctx.player(), 0, NONE)
            && ctx.expect("mob in range", near, NONE, 1)
            && ctx.expect("mob out of range", far, 2, NONE)) {
            ctx.helper().succeed();
        }
    }

    /** A second use right after a swap is blocked by the cooldown, so the effects do not swap back. */
    private static void testNothingOnCooldown(Context ctx) {
        Mob near = ctx.spawnZombie(NEAR_MOB_POS);
        ctx.give(ctx.player(), "slowness", 1);
        ctx.give(near, "speed", 0);

        ctx.use();
        if (!ctx.expect("player after the first use", ctx.player(), 0, NONE)) {
            return;
        }
        ctx.use();

        if (ctx.expect("player after the second use", ctx.player(), 0, NONE)
            && ctx.expect("mob after the second use", near, NONE, 1)) {
            ctx.helper().succeed();
        }
    }

    /** With nothing to swap the use is a no-op, and no cooldown blocks the next use. */
    private static void testNoEffectsSkipsCooldown(Context ctx) {
        Mob near = ctx.spawnZombie(NEAR_MOB_POS);

        ctx.use();
        if (!ctx.expect("player after the empty use", ctx.player(), NONE, NONE)
            || !ctx.expect("mob after the empty use", near, NONE, NONE)) {
            return;
        }

        ctx.give(ctx.player(), "slowness", 1);
        ctx.use();

        if (ctx.expect("player after the second use", ctx.player(), NONE, NONE)
            && ctx.expect("mob after the second use", near, NONE, 1)) {
            ctx.helper().succeed();
        }
    }

    /**
     * The ambient Slowness that Time Distortion keeps on mobs in the Chrono Dawn dimension is
     * not handed to the player, and with nothing else to swap the cooldown is not spent.
     */
    private static void testIgnoresAmbientEffects(Context ctx) {
        Mob near = ctx.spawnZombie(NEAR_MOB_POS);
        ctx.give(near, "slowness", 2);
        ctx.makeAmbient(near, "slowness");

        ctx.use();
        if (!ctx.expect("player after the use", ctx.player(), NONE, NONE)
            || !ctx.expect("mob after the use", near, NONE, 2)) {
            return;
        }

        ctx.give(ctx.player(), "speed", 0);
        ctx.use();

        if (ctx.expect("player after the second use", ctx.player(), NONE, NONE)
            && ctx.expect("mob after the second use", near, 0, 2)) {
            ctx.helper().succeed();
        }
    }

    /**
     * A Clockwork Sentinel refuses Slowness, so the player keeps it instead of losing it, and the
     * cooldown is not spent. The Sentinel still takes Speed.
     */
    private static void testKeepsEffectNoMobCanTake(Context ctx) {
        Mob sentinel = ctx.spawn(entityType("chronodawn", "clockwork_sentinel"), NEAR_MOB_POS);
        ctx.give(ctx.player(), "slowness", 1);

        ctx.use();
        if (!ctx.expect("player after the use", ctx.player(), NONE, 1)
            || !ctx.expect("sentinel after the use", sentinel, NONE, NONE)) {
            return;
        }

        ctx.give(ctx.player(), "speed", 0);
        ctx.use();

        if (ctx.expect("player after the second use", ctx.player(), NONE, 1)
            && ctx.expect("sentinel after the second use", sentinel, 0, NONE)) {
            ctx.helper().succeed();
        }
    }
}
