package com.chronodawn.mixin;

import com.chronodawn.entities.EffectRefusingMob;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.4 made {@link LivingEntity#canBeAffected} final, so mobs can no longer override it to refuse
 * an effect. Overriding addEffect alone is not enough: vanilla callers such as the lingering
 * potion cloud check canBeAffected before applying, and a cloud that sees {@code true} counts the
 * mob as a victim and shrinks although the mob takes nothing. Answering through canBeAffected
 * keeps every caller in line with the older versions' overrides.
 */
@Mixin(LivingEntity.class)
public abstract class EffectRefusingMobMixin {

    @Inject(method = "canBeAffected(Lnet/minecraft/world/effect/MobEffectInstance;)Z",
            at = @At("HEAD"), cancellable = true)
    private void chronodawn$refuseEffect(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof EffectRefusingMob refusing && refusing.refusesEffect(effect)) {
            cir.setReturnValue(false);
        }
    }
}
