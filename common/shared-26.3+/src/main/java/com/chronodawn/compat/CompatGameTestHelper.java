package com.chronodawn.compat;

import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueInput;

/**
 * Compatibility helper for GameTestHelper API differences (Minecraft 1.21.2).
 */
public class CompatGameTestHelper {
    /**
     * Create a real ServerPlayer that has joined the test server.
     * makeMockPlayer() returns a plain Player, so code that needs a ServerPlayer (advancements,
     * teleports) must use this. Call {@link #removeMockServerPlayer} when the test is done,
     * otherwise the player stays logged in for every later test.
     */
    // Vanilla marks makeMockServerPlayerInLevel for removal but still ships it, and it is the
    // only GameTestHelper method that returns a player who has joined the server.
    @SuppressWarnings("removal")
    public static ServerPlayer makeMockServerPlayer(GameTestHelper helper) {
        return helper.makeMockServerPlayerInLevel();
    }

    /**
     * Log out a player created by {@link #makeMockServerPlayer}.
     */
    public static void removeMockServerPlayer(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    /**
     * Create a lightweight mock player that never joins the server. Use it when a plain Player
     * is enough, and {@link #makeMockServerPlayer} when the code needs a ServerPlayer.
     */
    public static net.minecraft.world.entity.player.Player makeMockPlayer(GameTestHelper helper) {
        return helper.makeMockPlayer(GameType.SURVIVAL);
    }

    /**
     * Set who threw an item, as a player's drop or toss would.
     * From 1.21.1, ItemEntity#setThrower takes the entity itself.
     */
    public static void setThrower(net.minecraft.world.entity.item.ItemEntity item,
                                  net.minecraft.world.entity.Entity thrower) {
        item.setThrower(thrower);
    }

    /**
     * Fail the running test with a plain message.
     * From 1.21.5, GameTestHelper.fail() takes a Component instead of a String.
     */
    public static void fail(GameTestHelper helper, String message) {
        helper.fail(Component.literal(message));
    }

    /**
     * Save one block entity and load the result into another, as a chunk save and reload would.
     * From 1.21.6, block entities load from a ValueInput, so the saved tag is wrapped in one.
     */
    public static void copyBlockEntityData(GameTestHelper helper, BlockEntity from, BlockEntity to) {
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        to.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries,
            from.saveWithoutMetadata(registries)));
    }

    /**
     * Save an entity's data, as a chunk save would.
     * From 1.21.6, entities are saved through ValueOutput and ValueInput.
     */
    public static net.minecraft.nbt.CompoundTag saveEntity(GameTestHelper helper,
                                                           net.minecraft.world.entity.Entity entity) {
        net.minecraft.world.level.storage.TagValueOutput output =
            net.minecraft.world.level.storage.TagValueOutput.createWithContext(
                ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
        entity.saveWithoutId(output);
        return output.buildResult();
    }

    /**
     * Load data from {@link #saveEntity} into another entity, as a chunk load would.
     */
    public static void loadEntity(GameTestHelper helper, net.minecraft.world.entity.Entity entity,
                                  net.minecraft.nbt.CompoundTag tag) {
        entity.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), tag));
    }

    /**
     * Load one of the mod's structure templates, as worldgen does.
     * ServerLevel#getStructureManager was renamed getStructureTemplateManager in 26.3.
     */
    public static java.util.Optional<net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate>
            loadModStructureTemplate(GameTestHelper helper, String path) {
        return helper.getLevel().getStructureTemplateManager().get(
            CompatResourceLocation.create(com.chronodawn.ChronoDawn.MOD_ID, path));
    }

    /**
     * Roll one of the mod's loot tables with chest parameters and no player. Rolling directly keeps
     * each result as its own stack, whereas filling a container splits and shuffles the stacks.
     * From 1.21, loot tables load from the server's reloadable registries.
     *
     * @param path the table path under data/chronodawn/loot_table(s), such as "chests/watchmaker_camp"
     */
    public static java.util.List<net.minecraft.world.item.ItemStack> rollModLootTable(
            net.minecraft.server.level.ServerLevel level, String path) {
        net.minecraft.world.level.storage.loot.LootTable table = level.getServer().reloadableRegistries().getLootTable(
            net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
                CompatResourceLocation.create(com.chronodawn.ChronoDawn.MOD_ID, path)));
        net.minecraft.world.level.storage.loot.LootParams params =
            new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN,
                    net.minecraft.world.phys.Vec3.ZERO)
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        java.util.List<net.minecraft.world.item.ItemStack> result = new java.util.ArrayList<>();
        for (net.minecraft.world.item.ItemStack stack : table.getRandomItems(params)) {
            if (!stack.isEmpty()) {
                result.add(stack);
            }
        }
        return result;
    }

    /**
     * @return whether the block entity is a container whose loot table has not been rolled yet
     */
    public static boolean hasLootTable(BlockEntity blockEntity) {
        return blockEntity instanceof net.minecraft.world.RandomizableContainer container
            && container.getLootTable() != null;
    }

    /**
     * Remove a container's loot table without rolling it. Other block entities are left alone.
     */
    public static void clearLootTable(BlockEntity blockEntity) {
        if (blockEntity instanceof net.minecraft.world.RandomizableContainer container) {
            container.setLootTable(null);
        }
    }

    /**
     * Click a menu slot with the left mouse button, as a player picking up or placing a stack.
     */
    public static void clickPickup(net.minecraft.world.inventory.AbstractContainerMenu menu, int slot,
                                   net.minecraft.world.entity.player.Player player) {
        menu.clicked(slot, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, player);
    }

    /**
     * Swap a menu slot with a hotbar slot, as a player pressing a number key over it.
     * From 26.1, ClickType is named ContainerInput.
     */
    public static void clickSwap(net.minecraft.world.inventory.AbstractContainerMenu menu, int slot, int hotbarSlot,
                                 net.minecraft.world.entity.player.Player player) {
        menu.clicked(slot, hotbarSlot, net.minecraft.world.inventory.ContainerInput.SWAP, player);
    }

    /**
     * Sends one packet of a drag (QUICK_CRAFT click) to the menu. The button packs the drag stage
     * (0 start, 1 add slot, 2 end) with the drag type (0 split evenly, 1 one each), and start and
     * end go to slot -999, outside the window.
     */
    public static void clickQuickCraft(net.minecraft.world.inventory.AbstractContainerMenu menu, int slot,
                                       int stage, int type, net.minecraft.world.entity.player.Player player) {
        menu.clicked(slot, (stage & 3) | ((type & 3) << 2), net.minecraft.world.inventory.ContainerInput.QUICK_CRAFT, player);
    }

    /**
     * Hurt a player or mob through the real damage entry, which is LivingEntity#hurt before 1.21.2
     * and hurtServer from 1.21.2.
     */
    public static boolean hurt(net.minecraft.world.entity.LivingEntity entity,
                               net.minecraft.world.damagesource.DamageSource source,
                               float amount) {
        return entity.hurtServer((net.minecraft.server.level.ServerLevel) entity.level(), source, amount);
    }

    private CompatGameTestHelper() {
        // Utility class
    }
}
