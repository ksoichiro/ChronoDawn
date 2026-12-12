package com.chronodawn.items.artifacts;

import com.chronodawn.entities.EffectRefusingMob;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Status Reversal of the Unstable Pocket Watch: swaps speed effects between the player and
 * every mob within {@link #RADIUS} blocks.
 *
 * The player's speed effects go to every mob in range, and the player takes the strongest
 * instance of each speed effect found on those mobs (higher amplifier first, then longer
 * duration). Effects that are not in the swapped set, and ambient effects, are left alone.
 *
 * The swapped effects are passed in by each version's UnstablePocketWatchItem, because this
 * file compiles against every Minecraft version and the MobEffects constants differ between
 * them (MOVEMENT_SPEED/MOVEMENT_SLOWDOWN before 1.21.5, SPEED/SLOWNESS after, and a raw
 * MobEffect instead of a Holder on 1.20.1).
 */
public final class UnstablePocketWatchSwapHandler {
    public static final double RADIUS = 10.0;
    public static final int COOLDOWN_TICKS = 30 * 20;

    private UnstablePocketWatchSwapHandler() {
    }

    /**
     * Swaps the given effects between the player and the mobs around them.
     *
     * @param swappedEffects the effect objects to swap, as returned by MobEffectInstance#getEffect
     * @return true when the swap ran, false when there was no mob in range or nothing could move
     *     in either direction (the caller then skips the cooldown)
     */
    public static boolean swapEffects(Player player, Level level, Collection<?> swappedEffects) {
        double radiusSqr = RADIUS * RADIUS;
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(RADIUS),
            mob -> mob.isAlive() && mob.distanceToSqr(player) <= radiusSqr);
        if (mobs.isEmpty()) {
            return false;
        }

        // A player effect that no mob in range can take (Clockwork Sentinel and Colossus refuse
        // Slowness) stays on the player, so the watch does not become a free cleanse.
        // 26.4: canBeAffected no longer sees that refusal, see EffectRefusingMob.
        List<MobEffectInstance> fromPlayer = new ArrayList<>();
        for (MobEffectInstance instance : swappedInstances(player, swappedEffects)) {
            if (mobs.stream().anyMatch(mob -> EffectRefusingMob.canTake(mob, instance))) {
                fromPlayer.add(instance);
            }
        }
        Map<Object, MobEffectInstance> strongestFromMobs = new HashMap<>();
        for (Mob mob : mobs) {
            for (MobEffectInstance instance : swappedInstances(mob, swappedEffects)) {
                strongestFromMobs.merge(instance.getEffect(), instance,
                    (a, b) -> isStronger(b, a) ? b : a);
            }
        }
        if (fromPlayer.isEmpty() && strongestFromMobs.isEmpty()) {
            return false;
        }

        for (Mob mob : mobs) {
            removeAll(mob, swappedInstances(mob, swappedEffects));
            for (MobEffectInstance instance : fromPlayer) {
                if (EffectRefusingMob.canTake(mob, instance)) {
                    mob.addEffect(new MobEffectInstance(instance));
                }
            }
        }
        removeAll(player, fromPlayer);
        for (MobEffectInstance instance : strongestFromMobs.values()) {
            player.addEffect(new MobEffectInstance(instance));
        }

        if (level instanceof ServerLevel serverLevel) {
            playSwapFx(serverLevel, player, mobs);
        }
        return true;
    }

    /**
     * Copies the list first, so callers can remove effects while walking it.
     *
     * Ambient effects are left out. Their source (Time Distortion on mobs in the Chrono Dawn
     * dimension, a beacon or conduit on the player) puts them back within seconds, so swapping
     * them would hand the dimension's Slowness to the player while the mob gets it right back.
     */
    private static List<MobEffectInstance> swappedInstances(LivingEntity entity, Collection<?> swappedEffects) {
        List<MobEffectInstance> result = new ArrayList<>();
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            if (!instance.isAmbient() && swappedEffects.contains(instance.getEffect())) {
                result.add(instance);
            }
        }
        return result;
    }

    private static void removeAll(LivingEntity entity, List<MobEffectInstance> instances) {
        for (MobEffectInstance instance : instances) {
            entity.removeEffect(instance.getEffect());
        }
    }

    private static boolean isStronger(MobEffectInstance candidate, MobEffectInstance current) {
        if (candidate.getAmplifier() != current.getAmplifier()) {
            return candidate.getAmplifier() > current.getAmplifier();
        }
        return effectiveDuration(candidate) > effectiveDuration(current);
    }

    /** Infinite effects store -1 as their duration, so rank them above any finite one. */
    private static long effectiveDuration(MobEffectInstance instance) {
        return instance.getDuration() < 0 ? Long.MAX_VALUE : instance.getDuration();
    }

    private static void playSwapFx(ServerLevel level, Player player, List<Mob> mobs) {
        level.sendParticles(ParticleTypes.REVERSE_PORTAL,
            player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.4, 0.8, 0.4, 0.05);
        for (Mob mob : mobs) {
            level.sendParticles(ParticleTypes.PORTAL,
                mob.getX(), mob.getY() + mob.getBbHeight() / 2.0, mob.getZ(), 15, 0.3, 0.5, 0.3, 0.1);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 0.8f, 0.8f);
    }
}
