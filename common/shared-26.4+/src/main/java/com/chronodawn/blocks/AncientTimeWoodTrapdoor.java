package com.chronodawn.blocks;

import com.chronodawn.ChronoDawn;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;

import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;

/**
 * Ancient Time Wood Trapdoor block.
 *
 * Standard wooden trapdoor that can be opened/closed by players.
 * Can be placed horizontally or vertically.
 *
 * Properties:
 * - Hardness: 3.0 (same as Oak Trapdoor)
 * - Blast Resistance: 3.0 (same as Oak Trapdoor)
 * - Tool Required: None (axe is faster)
 * - Can be opened manually or with redstone
 *
 * Crafting:
 * - 6x Ancient Time Wood Planks (2 rows of 3) → 2x Ancient Time Wood Trapdoor
 */
public class AncientTimeWoodTrapdoor extends TrapDoorBlock {
    public AncientTimeWoodTrapdoor(BlockBehaviour.Properties properties) {
        super(BlockSetType.DEFAULT_WOOD, properties);
    }

    /**
     * Create default properties for Ancient Time Wood Trapdoor.
     *
     * @return Block properties similar to vanilla wooden trapdoors
     */
    public static BlockBehaviour.Properties createProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(3.0f, 3.0f) // hardness, blast resistance (same as Oak Trapdoor)
                .sound(BlockSoundSets.WOOD)
                .noOcclusion()
                .setId(ResourceKey.create(Registries.BLOCK,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, "ancient_time_wood_trapdoor")));
    }
}
