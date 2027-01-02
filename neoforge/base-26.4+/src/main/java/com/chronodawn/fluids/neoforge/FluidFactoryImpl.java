package com.chronodawn.fluids.neoforge;

import com.chronodawn.fluids.DecorativeWaterFluid;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * NeoForge-specific implementation of FluidFactory for Minecraft 26.4.
 *
 * 26.4: NeoForge removed FluidType (fluid behavior now lives in vanilla Fluid.Properties and data),
 * so plain DecorativeWaterFluid instances are enough, the same as on Fabric.
 */
public class FluidFactoryImpl {
    /**
     * Create a Decorative Water Source fluid instance for NeoForge.
     *
     * @return Decorative Water Source fluid instance
     */
    public static FlowingFluid createDecorativeWaterSource() {
        return new DecorativeWaterFluid.Source();
    }

    /**
     * Create a Decorative Water Flowing fluid instance for NeoForge.
     *
     * @return Decorative Water Flowing fluid instance
     */
    public static FlowingFluid createDecorativeWaterFlowing() {
        return new DecorativeWaterFluid.Flowing();
    }
}
