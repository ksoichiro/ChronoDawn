package com.chronodawn.blocks;

import com.chronodawn.ChronoDawn;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * Ancient Time Wood Pressure Plate block.
 *
 * Wooden pressure plate that emits redstone signal.
 * Activated by players, mobs, items, and other entities.
 *
 * Properties:
 * - Hardness: 0.5 (same as Oak Pressure Plate)
 * - Blast Resistance: 0.5 (same as Oak Pressure Plate)
 * - Tool Required: None
 * - Detects: All entities (players, mobs, items, etc.)
 *
 * Crafting:
 * - 2x Ancient Time Wood Planks (horizontal row) → 1x Ancient Time Wood Pressure Plate
 */
public class AncientTimeWoodPressurePlate extends PressurePlateBlock {
    public AncientTimeWoodPressurePlate(BlockBehaviour.Properties properties) {
        super(BlockSetType.DEFAULT_WOOD, properties);
    }

    /**
     * Create default properties for Ancient Time Wood Pressure Plate.
     *
     * @return Block properties similar to vanilla wooden pressure plates
     */
    public static BlockBehaviour.Properties createProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .noCollision()
                .strength(0.5f) // hardness and blast resistance (same as Oak Pressure Plate)
                .sound(BlockSoundSets.WOOD)
                .pushReaction(PushReaction.POPPED)
                .setId(ResourceKey.create(Registries.BLOCK,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, "ancient_time_wood_pressure_plate")));
    }
}
