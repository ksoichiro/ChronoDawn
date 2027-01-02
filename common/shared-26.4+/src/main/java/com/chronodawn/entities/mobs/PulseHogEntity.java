/*
 * Copyright (C) 2025 ksoichiro
 *
 * This file is part of Chrono Dawn.
 *
 * Chrono Dawn is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * Chrono Dawn is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Chrono Dawn. If not, see <https://www.gnu.org/licenses/>.
 */
package com.chronodawn.entities.mobs;

import com.chronodawn.tags.ModItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.pig.PigSoundVariants;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import org.jetbrains.annotations.Nullable;

/**
 * Pulse Hog - A friendly creature similar to vanilla Pig.
 * Spawns in ChronoDawn dimension biomes, replacing vanilla pigs.
 * Drops porkchop like vanilla pigs.
 */
public class PulseHogEntity extends Animal {

    public PulseHogEntity(EntityType<? extends PulseHogEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.25));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, stack -> this.isFood(stack), false));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 10.0)
            .add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.TEMPT_RANGE, 10.0);
    }

    /**
     * Check if this entity can spawn at the given location.
     */
    public static boolean checkPulseHogSpawnRules(
            EntityType<PulseHogEntity> entityType,
            LevelAccessor level,
            EntitySpawnReason spawnReason,
            BlockPos pos,
            RandomSource random) {
        return Animal.checkAnimalSpawnRules(entityType, level, spawnReason, pos, random);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItemTags.PULSE_HOG_FOOD);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return com.chronodawn.registry.ModEntities.PULSE_HOG.get().create(level, EntitySpawnReason.BREEDING);
    }

    // === Sounds (same as vanilla Pig) ===
    // 26.1.2: PIG_AMBIENT/PIG_HURT/PIG_DEATH were removed in favor of the new
    // PigSoundVariant registry system. We always use the "classic" adult variant,
    // matching the old hardcoded vanilla sounds.

    @Nullable
    private SoundEvent pigSound(java.util.function.Function<
            net.minecraft.world.entity.animal.pig.PigSoundVariant.PigSoundSet,
            java.util.Optional<net.minecraft.core.Holder<SoundEvent>>> selector) {
        return selector.apply(
            this.registryAccess().lookupOrThrow(Registries.PIG_SOUND_VARIANT)
                .getValueOrThrow(PigSoundVariants.CLASSIC)
                .adultSounds()
        ).map(net.minecraft.core.Holder::value).orElse(null); // 26.4: sound getters return Optional
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return pigSound(net.minecraft.world.entity.animal.pig.PigSoundVariant.PigSoundSet::ambientSound);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return pigSound(net.minecraft.world.entity.animal.pig.PigSoundVariant.PigSoundSet::hurtSound);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return pigSound(net.minecraft.world.entity.animal.pig.PigSoundVariant.PigSoundSet::deathSound);
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        this.playSound(SoundEvents.PIG_STEP.value(), 0.15F, 1.0F);
    }
}
