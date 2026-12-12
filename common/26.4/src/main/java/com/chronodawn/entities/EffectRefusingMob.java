package com.chronodawn.entities;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * A mob that refuses some mob effects (Clockwork Sentinel and Colossus refuse Slowness).
 *
 * 26.4 made LivingEntity#canBeAffected final and tag-driven, so these mobs reject the effect in
 * addEffect/forceAddEffect instead. Code that asks whether a mob would take an effect before
 * moving it (the Unstable Pocket Watch) must use {@link #canTake} rather than canBeAffected,
 * or the effect is removed from its source and then dropped by the mob.
 */
public interface EffectRefusingMob {
    boolean refusesEffect(MobEffectInstance effect);

    static boolean canTake(LivingEntity entity, MobEffectInstance effect) {
        return entity.canBeAffected(effect)
            && !(entity instanceof EffectRefusingMob refusing && refusing.refusesEffect(effect));
    }
}
