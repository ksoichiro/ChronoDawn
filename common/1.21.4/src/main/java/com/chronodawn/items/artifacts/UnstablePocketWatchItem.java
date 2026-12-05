package com.chronodawn.items.artifacts;

import com.chronodawn.ChronoDawn;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Unstable Pocket Watch - Speed Effect Swapping Utility
 *
 * Properties:
 * - Stack Size: 1
 * - Rarity: Epic
 *
 * Special Ability - Status Reversal:
 * - Swaps Speed and Slowness between the player and every mob within 10 blocks
 * - 30 second cooldown, only spent when something was swapped
 *
 * Reference: T167-171
 */
public class UnstablePocketWatchItem extends Item {
    private static final List<Object> SWAPPED_EFFECTS = List.of(MobEffects.MOVEMENT_SPEED, MobEffects.MOVEMENT_SLOWDOWN);

    public UnstablePocketWatchItem(Properties properties) {
        super(properties);
    }

    public static Properties createProperties() {
        return new Properties()
                .stacksTo(1)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .setId(ResourceKey.create(Registries.ITEM,
                    ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "unstable_pocket_watch")));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // 1.21.2: ItemCooldowns now uses ItemStack instead of Item
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide()) {
            // Only the server sees the mobs' effects, so it alone decides whether to spend the cooldown.
            if (!UnstablePocketWatchSwapHandler.swapEffects(player, level, SWAPPED_EFFECTS)) {
                return InteractionResult.PASS;
            }
            player.getCooldowns().addCooldown(stack, UnstablePocketWatchSwapHandler.COOLDOWN_TICKS);
        }

        // In 1.21.2, InteractionResult no longer takes ItemStack parameter
        return InteractionResult.SUCCESS;
    }
}
