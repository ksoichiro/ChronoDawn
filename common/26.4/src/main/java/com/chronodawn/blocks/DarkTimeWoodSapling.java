package com.chronodawn.blocks;

import com.chronodawn.ChronoDawn;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;

import com.chronodawn.worldgen.features.DarkTimeWoodTreeFeature;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.util.random.WeightedList;

/**
 * Dark Time Wood Sapling block.
 *
 * When planted and grown (with bone meal or naturally), grows into a Dark Time Wood tree.
 * Obtained from Dark Time Wood Leaves with a low drop chance.
 *
 * Properties:
 * - Can be planted on grass, dirt, farmland
 * - Grows into Dark Time Wood tree (tall variant)
 * - Can be accelerated with bone meal
 * - Destroyed by water flow and pistons
 *
 * Drop Source:
 * - Dark Time Wood Leaves (5% base chance, affected by Fortune)
 *
 * Visual:
 * - Texture: dark_time_wood_sapling.png (small dark time-themed plant)
 */
public class DarkTimeWoodSapling extends SaplingBlock {
    private static final TreeGrower DARK_TIME_WOOD_TREE_GROWER = new TreeGrower( // 26.4: no leading name argument
        WeightedList.of(DarkTimeWoodTreeFeature.DARK_TIME_WOOD_TREE), // normal tree
        WeightedList.of(), // mega tree feature (none)
        WeightedList.of(), // secondary/bee variant (none)
        DarkTimeWoodTreeFeature.DARK_TIME_WOOD_TREE
    );

    public DarkTimeWoodSapling(BlockBehaviour.Properties properties) {
        super(DARK_TIME_WOOD_TREE_GROWER, properties);
    }

    /**
     * Create default properties for Dark Time Wood Sapling.
     *
     * @return Block properties with sapling-like settings
     */
    public static BlockBehaviour.Properties createProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollision()
                .noOcclusion()
                .randomTicks()
                .instabreak()
                .sound(BlockSoundSets.GRASS)
                .pushReaction(PushReaction.POPPED)
                .setId(ResourceKey.create(Registries.BLOCK,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, "dark_time_wood_sapling")));
    }
}
