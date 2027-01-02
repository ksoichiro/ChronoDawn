package com.chronodawn.blocks;

import com.chronodawn.ChronoDawn;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class DeepslateTemporalRedstoneOre extends RedStoneOreBlock {
    public DeepslateTemporalRedstoneOre(BlockBehaviour.Properties properties) {
        super(net.minecraft.util.valueproviders.UniformInt.of(1, 5), properties); // 26.4: xp range is a ctor arg (vanilla 1-5)
    }

    public static BlockBehaviour.Properties createProperties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_REDSTONE_ORE)
                .setId(ResourceKey.create(Registries.BLOCK,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, "deepslate_temporal_redstone_ore")));
    }
}
