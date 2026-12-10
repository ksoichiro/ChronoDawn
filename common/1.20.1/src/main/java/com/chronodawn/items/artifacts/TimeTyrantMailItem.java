package com.chronodawn.items.artifacts;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;

/**
 * Time Tyrant's Mail - Ultimate Chestplate with Rollback Effect
 *
 * Properties:
 * - Defense: 8 (same as netherite chestplate)
 * - Durability: 600
 * - Rarity: Epic
 *
 * Special Ability - Temporal Rollback:
 * - 20% chance to rollback to previous state when receiving lethal damage
 * - Restores HP and position from 3 seconds ago
 * - 60 second cooldown
 * - Implemented in TimeTyrantArmorAbilityHandler
 *
 * Reference: T153-157
 */
public class TimeTyrantMailItem extends ArmorItem {
    public TimeTyrantMailItem(Properties properties) {
        super(TimeTyrantArmorMaterial.MATERIAL.value(), Type.CHESTPLATE, properties);
    }

    public static Properties createProperties() {
        return new Properties()
                .stacksTo(1)
                .durability(600)
                .rarity(net.minecraft.world.item.Rarity.EPIC);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, level, tooltipComponents, tooltipFlag);
        tooltipComponents.add(Component.translatable("item.chronodawn.time_tyrant_mail.tooltip.1"));
        tooltipComponents.add(Component.translatable("item.chronodawn.time_tyrant_mail.tooltip.2"));
    }
}
