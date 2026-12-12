package com.chronodawn.blocks;

import com.chronodawn.ChronoDawn;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Ancient Time Wood Planks block.
 *
 * A variant of Time Wood Planks with a weathered, ancient appearance.
 * Crafted from Ancient Time Wood Logs.
 *
 * Properties:
 * - Hardness: 2.0 (same as Oak Planks)
 * - Blast Resistance: 3.0
 * - Flammable: Yes
 * - Weathered, grayish-brown color
 *
 * Reference: T088t [US1] Design Time Wood color variants
 */
public class AncientTimeWoodPlanks extends Block {
    public AncientTimeWoodPlanks(BlockBehaviour.Properties properties) {
        super(properties);
    }

    /**
     * Create default properties for Ancient Time Wood Planks.
     *
     * @return Block properties with planks-like settings
     */
    public static BlockBehaviour.Properties createProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BROWN) // Weathered brown color
                .strength(2.0f, 3.0f)
                .sound(BlockSoundSets.WOOD)
                .setId(ResourceKey.create(Registries.BLOCK,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, "ancient_time_wood_planks")));
    }
}
