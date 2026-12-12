package com.chronodawn.entities;

import net.minecraft.world.effect.MobEffectInstance;

/**
 * A mob that refuses some mob effects (Clockwork Sentinel and Colossus refuse Slowness).
 *
 * 26.4 made LivingEntity#canBeAffected final, so these mobs cannot override it as they do on
 * older versions. {@code EffectRefusingMobMixin} injects into canBeAffected and returns false
 * when {@link #refusesEffect} does, so vanilla callers and the Unstable Pocket Watch see the
 * refusal unchanged.
 */
public interface EffectRefusingMob {
    boolean refusesEffect(MobEffectInstance effect);
}
