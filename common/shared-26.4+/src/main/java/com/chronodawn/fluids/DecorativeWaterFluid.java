package com.chronodawn.fluids;

import com.chronodawn.ChronoDawn;
import com.chronodawn.registry.ModBlocks;
import com.chronodawn.registry.ModItemId;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.material.FluidState;

/**
 * Decorative Water Fluid
 *
 * A custom fluid that looks and behaves exactly like vanilla water,
 * but has a different fluid ID to distinguish it from Aquifer water
 * during structure generation.
 *
 * Usage:
 * - Use this fluid in NBT structure files for decorative water features
 * - During structure generation, Aquifer water (minecraft:water) is removed
 *   to prevent waterlogging, but this fluid is preserved
 * - A processor converts this fluid to minecraft:water after placement
 *
 * Note for NeoForge: getFluidType() is implemented via anonymous classes in FluidFactoryImpl
 *
 * 26.4: a FlowingFluid is now a single fluid whose source and flowing forms are states (the SOURCE
 * and LEVEL properties), like vanilla water. {@link Source} is the fluid that the block and the bucket
 * use. {@link Flowing} is kept only because the shared ModFluids/FluidFactory still register two fluids;
 * it is never produced by the flow logic.
 */
public abstract class DecorativeWaterFluid extends FlowingFluid {

    // 26.4: bucket, sounds, particles and fog now live in Fluid.Properties (they mirror vanilla water,
    // which this fluid is meant to look and behave like).
    private static Properties waterLikeProperties() {
        return Properties.of()
            .bucketItem(ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DECORATIVE_WATER_BUCKET.id())))
            .soundEvent(SoundEvents.BUCKET_FILL)
            .dripParticle(ParticleTypes.DRIPPING_WATER)
            .explosionResistance(100.0F)
            .drag(0.8F)
            .fogType(FogType.WATER)
            .useCameraPositionForFogDetection()
            .fallDistanceMultiplier(0.0F)
            .dripstoneTransferProbability(0.17578125)
            .pathfindable();
    }

    protected DecorativeWaterFluid() {
        super(waterLikeProperties());
    }

    @Override
    protected boolean canConvertToSource(ServerLevel level) {
        // 1.21.2: canConvertToSource() now takes ServerLevel instead of Level
        // Behave like water - can create infinite sources
        return true;
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        // Same as water - drop block entity contents if any
        BlockEntity blockentity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, blockentity);
    }

    @Override
    protected int getSlopeFindDistance(LevelReader level) {
        // Same as water - spreads 4 blocks horizontally
        return 4;
    }

    @Override
    protected int getDropOff(LevelReader level) {
        // Same as water - decreases by 1 per block
        return 1;
    }

    @Override
    public int getTickDelay(LevelReader level) {
        // Same as water - 5 ticks between updates
        return 5;
    }

    @Override
    protected BlockState createLegacyBlock(FluidState state) {
        return ModBlocks.DECORATIVE_WATER.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }

    @Override
    protected boolean canBeReplacedWith(FluidState fluidState, BlockGetter blockGetter, BlockPos pos,
                                        FluidState newFluidState, Direction direction) {
        // Same as water - can be replaced by any fluid flowing downward
        // 26.4: the incoming fluid is a FluidState and Fluid#isSame was removed
        return direction == Direction.DOWN && !newFluidState.is(this);
    }

    /**
     * The fluid used by the block and the bucket (source and flowing states).
     */
    public static class Source extends DecorativeWaterFluid {
    }

    /**
     * Unused alias kept for the shared registry (see class comment).
     */
    public static class Flowing extends DecorativeWaterFluid {
    }
}
