package com.chronodawn.blocks;

import com.chronodawn.ChronoDawn;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;

import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;

/**
 * Time Wood Button block.
 *
 * Standard wooden button that emits redstone signal when pressed.
 * Stays active for 1.5 seconds (30 game ticks).
 * Can be placed on any solid surface.
 *
 * Properties:
 * - Hardness: 0.5 (same as Oak Button)
 * - Blast Resistance: 0.5 (same as Oak Button)
 * - Tool Required: None
 * - Signal duration: 30 ticks (1.5 seconds)
 *
 * Crafting:
 * - 1x Time Wood Planks → 1x Time Wood Button
 *
 * Task: T080z [P] [US1] Create Time Wood Button block
 */
public class TimeWoodButton extends ButtonBlock {
    public TimeWoodButton(BlockBehaviour.Properties properties) {
        super(BlockSetType.DEFAULT_WOOD, 30, properties);
    }

    /**
     * Create default properties for Time Wood Button.
     *
     * @return Block properties similar to vanilla wooden buttons
     */
    public static BlockBehaviour.Properties createProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .noCollision()
                .strength(0.5f) // hardness and blast resistance (same as Oak Button)
                .sound(BlockSoundSets.WOOD)
                .setId(ResourceKey.create(Registries.BLOCK,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, "time_wood_button")));
    }
}
