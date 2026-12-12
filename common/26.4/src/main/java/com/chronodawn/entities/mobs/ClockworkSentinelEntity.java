package com.chronodawn.entities.mobs;

import com.chronodawn.entities.EffectRefusingMob;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * Clockwork Sentinel (時計仕掛けの番兵) - Hostile Mob
 *
 * A mechanical guardian immune to time distortion effects. Moves at normal speed unlike other ChronoDawn mobs.
 *
 * Attributes:
 * - Health: 30 (15 hearts)
 * - Attack Damage: 6 (3 hearts)
 * - Movement Speed: 0.3 (normal speed, NOT affected by Slowness IV)
 * - Armor: 5 (moderate protection)
 *
 * Special Mechanics:
 * - IMMUNE to time distortion effect (Slowness IV)
 * - Drops Ancient Gear (used for Master Clock progression)
 *
 * Spawn Conditions:
 * - Biomes: chronodawn_plains, chronodawn_forest, chronodawn_desert (all land biomes)
 * - Structures: Desert Clock Tower, Master Clock
 * - Light level: Any (spawns during night in day/night cycle)
 *
 * Drops:
 * - Ancient Gear (1-2, required for Master Clock access)
 * - Enhanced Clockstone (0-1, rare)
 *
 * Reference: spec.md (FR-026, FR-027)
 * Task: T202 [P] [US1] Create Clockwork Sentinel entity
 */
public class ClockworkSentinelEntity extends Monster implements EffectRefusingMob {
    public ClockworkSentinelEntity(EntityType<? extends ClockworkSentinelEntity> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 10; // Higher XP reward due to immunity and difficulty
    }

    /**
     * Define AI goals for Clockwork Sentinel behavior
     */
    @Override
    protected void registerGoals() {
        // Priority 0: Float in water
        this.goalSelector.addGoal(0, new FloatGoal(this));

        // Priority 1: Melee attack (aggressive)
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, false));

        // Priority 2: Move towards target
        this.goalSelector.addGoal(2, new MoveTowardsTargetGoal(this, 0.9, 32.0f));

        // Priority 3: Random movement
        this.goalSelector.addGoal(3, new RandomStrollGoal(this, 0.8));

        // Priority 4: Look at player
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0f));

        // Priority 5: Random look around
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        // Target selection: Aggressive towards players
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /**
     * Create attribute supplier for Clockwork Sentinel
     */
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 30.0) // 15 hearts (tougher than Temporal Wraith)
            .add(Attributes.ATTACK_DAMAGE, 6.0) // 3 hearts (stronger attack)
            .add(Attributes.MOVEMENT_SPEED, 0.23) // Normal zombie speed (appears fast due to immunity to time distortion)
            .add(Attributes.ARMOR, 5.0) // Moderate armor protection
            .add(Attributes.FOLLOW_RANGE, 40.0); // Longer follow range (aggressive)
    }

    /**
     * Rejects Slowness from every source while this type is in
     * {@code chronodawn:time_distortion_immune}, so the Sentinel keeps full speed in a
     * slowed dimension. Removing it from the tag through a datapack restores normal
     * Slowness, ambient or otherwise.
     */
    // 26.4: LivingEntity.canBeAffected is final, so the immunity check moved to the two entry points
    // that call it (addEffect and forceAddEffect). EffectRefusingMob exposes it to callers that
    // check before moving an effect.
    @Override
    public boolean refusesEffect(net.minecraft.world.effect.MobEffectInstance effect) {
        return effect.getEffect() == net.minecraft.world.effect.MobEffects.SLOWNESS
            && this.is(com.chronodawn.tags.ModEntityTypeTags.TIME_DISTORTION_IMMUNE);
    }

    @Override
    public boolean addEffect(net.minecraft.world.effect.MobEffectInstance effect,
                             net.minecraft.world.entity.Entity source) {
        return !refusesEffect(effect) && super.addEffect(effect, source);
    }

    @Override
    public void forceAddEffect(net.minecraft.world.effect.MobEffectInstance effect,
                               net.minecraft.world.entity.Entity source) {
        if (!refusesEffect(effect)) {
            super.forceAddEffect(effect, source);
        }
    }

    /**
     * Override spawn rules to allow spawning in daylight
     * ChronoDawn is always daytime, so we only check difficulty and spawn position validity
     */
    public static boolean checkClockworkSentinelSpawnRules(
        EntityType<ClockworkSentinelEntity> entityType,
        ServerLevelAccessor level,
        EntitySpawnReason spawnType,
        net.minecraft.core.BlockPos pos,
        RandomSource random
    ) {
        // Check difficulty (not Peaceful) and basic spawn position rules
        // Skip light level check entirely for ChronoDawn
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) {
            return false;
        }
        // Ensure 3 blocks of vertical clearance so the 2-block-tall entity doesn't get stuck
        if (!level.getBlockState(pos.above(2)).getCollisionShape(level, pos.above(2)).isEmpty()) {
            return false;
        }
        // Check if spawn position is valid (solid block below, etc.)
        return Mob.checkMobSpawnRules(entityType, level, spawnType, pos, random);
    }
}
