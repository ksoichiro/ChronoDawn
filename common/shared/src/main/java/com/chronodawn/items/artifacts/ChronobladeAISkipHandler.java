package com.chronodawn.items.artifacts;

import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * AI Skip Handler for Chronoblade
 *
 * Manages the AI skip effect applied by Chronoblade. When an entity is marked
 * for AI skip, its next attack action is cancelled.
 *
 * Implementation:
 * - Marked entities are stored in a concurrent map (thread-safe for server environments)
 * - A server level tick listener checks marked entities every tick, consumes the mark
 *   once the mob has a target within melee range (or shooting range for ranged mobs), and drops expired or unloaded entries
 * - The listener is registered on first use, so no per-version or per-loader wiring is needed
 *
 * Reference: T152 - Implement AI skip on hit (25% chance)
 */
public class ChronobladeAISkipHandler {
    /**
     * Map of entities marked for AI skip.
     * Key: Entity UUID
     * Value: Game time when AI skip was applied
     */
    private static final Map<UUID, Long> AI_SKIP_ENTITIES = new ConcurrentHashMap<>();

    /**
     * Dimension of each mark. Game time can differ per dimension (26.x clocks), so a level
     * tick only expires the marks of its own dimension.
     */
    private static final Map<UUID, Object> AI_SKIP_DIMENSIONS = new ConcurrentHashMap<>();

    private static final AtomicBoolean TICK_REGISTERED = new AtomicBoolean(false);

    /**
     * Duration in ticks for AI skip window (1 second = 20 ticks).
     * The entity's attack AI will be skipped once within this window.
     * Public for testing.
     */
    public static final int AI_SKIP_DURATION = 20;

    /** Squared distance within which a target counts as "about to be attacked". */
    private static final double ATTACK_RANGE_SQR = 9.0; // 3 blocks

    /**
     * Squared distance for mobs that shoot from afar (Pillager, Skeleton, Secondhand Archer,
     * Temporal Phantom...). They never close to 3 blocks, so the mark would expire unused.
     * 20 blocks matches the longest attack goal range among them (Temporal Phantom), so the
     * mark is consumed once the target is inside the mob's own shooting range.
     */
    private static final double RANGED_ATTACK_RANGE_SQR = 400.0; // 20 blocks

    /**
     * Whether a target at the given squared distance counts as about to be attacked.
     * Public for testing.
     */
    public static boolean isWithinAttackRange(boolean ranged, double distanceSqr) {
        return distanceSqr < (ranged ? RANGED_ATTACK_RANGE_SQR : ATTACK_RANGE_SQR);
    }

    /**
     * Apply AI skip effect to an entity.
     * The entity's next attack action will be cancelled.
     *
     * @param entity The entity to apply AI skip to
     */
    public static void applyAISkip(LivingEntity entity) {
        if (!(entity instanceof Mob)) {
            return; // Only affects mobs
        }

        registerTickListener();
        AI_SKIP_ENTITIES.put(entity.getUUID(), entity.level().getGameTime());
        AI_SKIP_DIMENSIONS.put(entity.getUUID(), entity.level().dimension());
    }

    /**
     * Register the server tick listener that applies and expires the effect (once).
     * Nothing consumed the marks before this listener existed, so they were never applied.
     */
    private static void registerTickListener() {
        if (TICK_REGISTERED.compareAndSet(false, true)) {
            TickEvent.SERVER_LEVEL_POST.register(ChronobladeAISkipHandler::onLevelTick);
            LifecycleEvent.SERVER_STOPPED.register(server -> {
                AI_SKIP_ENTITIES.clear();
                AI_SKIP_DIMENSIONS.clear();
            });
        }
    }

    private static void onLevelTick(ServerLevel level) {
        if (AI_SKIP_ENTITIES.isEmpty()) {
            return;
        }

        long now = level.getGameTime();
        for (UUID uuid : AI_SKIP_ENTITIES.keySet()) {
            Entity entity = level.getEntity(uuid);
            if (entity instanceof LivingEntity living) {
                shouldSkipAI(living);
            }
        }
        // Drops entries whose mob died, was unloaded or never came into range in time.
        Object dimension = level.dimension();
        AI_SKIP_ENTITIES.entrySet().removeIf(entry -> {
            boolean expired = dimension.equals(AI_SKIP_DIMENSIONS.get(entry.getKey()))
                && now - entry.getValue() > AI_SKIP_DURATION;
            if (expired) {
                AI_SKIP_DIMENSIONS.remove(entry.getKey());
            }
            return expired;
        });
    }

    /**
     * Check if entity should have their AI skipped this tick.
     * Consumes the AI skip effect if active.
     *
     * @param entity The entity to check
     * @return true if AI should be skipped this tick
     */
    public static boolean shouldSkipAI(LivingEntity entity) {
        if (!(entity instanceof Mob mob)) {
            return false;
        }

        UUID uuid = entity.getUUID();
        Long appliedTime = AI_SKIP_ENTITIES.get(uuid);

        if (appliedTime == null) {
            return false;
        }

        long currentTime = entity.level().getGameTime();
        long elapsed = currentTime - appliedTime;

        // Check if within AI skip window
        if (elapsed > AI_SKIP_DURATION) {
            // Window expired, remove from map
            removeMark(uuid);
            return false;
        }

        // Check if mob is attempting to attack (has attack target and is close enough)
        if (mob.getTarget() != null
            && isWithinAttackRange(mob instanceof RangedAttackMob, mob.distanceToSqr(mob.getTarget()))) {
            // Consume AI skip effect (remove from map)
            removeMark(uuid);

            // Cancel the current attack: clearing the target stops the attack goal,
            // and stopping navigation prevents a follow-up step into melee range.
            mob.setTarget(null);
            mob.getNavigation().stop();
            emitSkipFx(mob);
            return true;
        }

        return false;
    }

    /**
     * Shows that the mark was consumed. Without a cue the player cannot tell the ability
     * worked, since the only visible result is a mob quietly dropping its target.
     */
    private static void emitSkipFx(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) {
            return;
        }
        level.sendParticles(ParticleTypes.REVERSE_PORTAL,
            mob.getX(), mob.getY() + mob.getBbHeight() * 0.5, mob.getZ(), 30, 0.3, 0.5, 0.3, 0.1);
        level.sendParticles(ParticleTypes.CRIT,
            mob.getX(), mob.getY() + mob.getBbHeight() * 0.5, mob.getZ(), 12, 0.3, 0.5, 0.3, 0.2);
        level.playSound(null, mob.getX(), mob.getY(), mob.getZ(),
            SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.7f, 1.6f);
    }

    /**
     * Clean up expired AI skip entries.
     *
     * @param currentTime Current game time in ticks
     */
    public static void cleanup(long currentTime) {
        AI_SKIP_ENTITIES.entrySet().removeIf(entry -> {
            boolean expired = currentTime - entry.getValue() > AI_SKIP_DURATION;
            if (expired) {
                AI_SKIP_DIMENSIONS.remove(entry.getKey());
            }
            return expired;
        });
    }

    private static void removeMark(UUID uuid) {
        AI_SKIP_ENTITIES.remove(uuid);
        AI_SKIP_DIMENSIONS.remove(uuid);
    }

    /** Number of pending marks. Public for testing. */
    public static int pendingCount() {
        return AI_SKIP_ENTITIES.size();
    }

    /** Record a mark without an entity. Public for testing. */
    public static void markForTest(UUID uuid, long gameTime) {
        AI_SKIP_ENTITIES.put(uuid, gameTime);
    }
}
