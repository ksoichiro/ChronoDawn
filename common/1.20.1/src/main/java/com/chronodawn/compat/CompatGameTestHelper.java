package com.chronodawn.compat;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Compatibility helper for GameTestHelper API differences (Minecraft 1.20.1).
 */
public class CompatGameTestHelper {
    /**
     * Create a real ServerPlayer that has joined the test server.
     * makeMockPlayer() returns a plain Player, so code that needs a ServerPlayer (advancements,
     * teleports) must use this. Call {@link #removeMockServerPlayer} when the test is done,
     * otherwise the player stays logged in for every later test.
     */
    public static ServerPlayer makeMockServerPlayer(GameTestHelper helper) {
        // Vanilla's makeMockServerPlayerInLevel() joins with a Connection that has no channel.
        // Forge's login hooks call connection.channel().pipeline() and throw an NPE, so the same
        // player is built here with a Connection attached to an in-memory channel. It behaves
        // the same on Fabric, where nothing reads the channel.
        net.minecraft.server.level.ServerLevel level = helper.getLevel();
        ServerPlayer player = new ServerPlayer(level.getServer(), level,
            new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-mock-player")) {
            @Override
            public boolean isSpectator() {
                return false;
            }

            @Override
            public boolean isCreative() {
                return true;
            }
        };
        net.minecraft.network.Connection connection =
            new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        // Constructing the channel with the Connection as its handler fires channelActive,
        // which is what stores the channel in the Connection.
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player);
        return player;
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
        return helper.makeMockPlayer();
    }

    /**
     * Set who threw an item, as a player's drop or toss would.
     * In 1.20.1, ItemEntity stores only the thrower's UUID and resolves it when asked.
     */
    public static void setThrower(net.minecraft.world.entity.item.ItemEntity item,
                                  net.minecraft.world.entity.Entity thrower) {
        item.setThrower(thrower.getUUID());
    }

    /**
     * Fail the running test with a plain message.
     * Before 1.21.5, GameTestHelper.fail() takes the String directly.
     */
    public static void fail(GameTestHelper helper, String message) {
        helper.fail(message);
    }

    /**
     * Save one block entity and load the result into another, as a chunk save and reload would.
     * In 1.20.1, block entity NBT needs no registry access.
     */
    public static void copyBlockEntityData(GameTestHelper helper, BlockEntity from, BlockEntity to) {
        to.load(from.saveWithoutMetadata());
    }

    /**
     * Save an entity's data, as a chunk save would.
     * From 1.21.6, entities are saved through ValueOutput and ValueInput.
     */
    public static net.minecraft.nbt.CompoundTag saveEntity(GameTestHelper helper,
                                                           net.minecraft.world.entity.Entity entity) {
        return entity.saveWithoutId(new net.minecraft.nbt.CompoundTag());
    }

    /**
     * Load data from {@link #saveEntity} into another entity, as a chunk load would.
     */
    public static void loadEntity(GameTestHelper helper, net.minecraft.world.entity.Entity entity,
                                  net.minecraft.nbt.CompoundTag tag) {
        entity.load(tag);
    }

    /**
     * Load one of the mod's structure templates, as worldgen does.
     * From 26.3, ServerLevel#getStructureManager is named getStructureTemplateManager.
     */
    public static java.util.Optional<net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate>
            loadModStructureTemplate(GameTestHelper helper, String path) {
        return helper.getLevel().getStructureManager().get(
            CompatResourceLocation.create(com.chronodawn.ChronoDawn.MOD_ID, path));
    }

    /**
     * Roll one of the mod's loot tables with chest parameters and no player. Rolling directly keeps
     * each result as its own stack, whereas filling a container splits and shuffles the stacks.
     * Before 1.21, loot tables load from LootDataManager.
     *
     * @param path the table path under data/chronodawn/loot_table(s), such as "chests/watchmaker_camp"
     */
    public static java.util.List<net.minecraft.world.item.ItemStack> rollModLootTable(
            net.minecraft.server.level.ServerLevel level, String path) {
        net.minecraft.world.level.storage.loot.LootTable table = level.getServer().getLootData().getLootTable(
            CompatResourceLocation.create(com.chronodawn.ChronoDawn.MOD_ID, path));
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
     * @return whether the block entity is a container whose loot table has not been rolled yet.
     *         In 1.20.1 the loot table field is protected, so it is read from the saved data.
     */
    public static boolean hasLootTable(BlockEntity blockEntity) {
        return blockEntity instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity
            && blockEntity.saveWithoutMetadata().contains(
                net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity.LOOT_TABLE_TAG);
    }

    /**
     * Remove a container's loot table without rolling it. Other block entities are left alone.
     * 1.20.1 has no RandomizableContainer interface, so this goes through the block entity class.
     */
    public static void clearLootTable(BlockEntity blockEntity) {
        if (blockEntity instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity container) {
            container.setLootTable(null, 0L);
        }
    }

    /**
     * Click a menu slot with the left mouse button, as a player picking up or placing a stack.
     */
    public static void clickPickup(net.minecraft.world.inventory.AbstractContainerMenu menu, int slot,
                                   net.minecraft.world.entity.player.Player player) {
        menu.clicked(slot, 0, net.minecraft.world.inventory.ClickType.PICKUP, player);
    }

    /**
     * Swap a menu slot with a hotbar slot, as a player pressing a number key over it.
     */
    public static void clickSwap(net.minecraft.world.inventory.AbstractContainerMenu menu, int slot, int hotbarSlot,
                                 net.minecraft.world.entity.player.Player player) {
        menu.clicked(slot, hotbarSlot, net.minecraft.world.inventory.ClickType.SWAP, player);
    }

    /**
     * Sends one packet of a drag (QUICK_CRAFT click) to the menu. The button packs the drag stage
     * (0 start, 1 add slot, 2 end) with the drag type (0 split evenly, 1 one each), and start and
     * end go to slot -999, outside the window.
     */
    public static void clickQuickCraft(net.minecraft.world.inventory.AbstractContainerMenu menu, int slot,
                                       int stage, int type, net.minecraft.world.entity.player.Player player) {
        menu.clicked(slot, (stage & 3) | ((type & 3) << 2), net.minecraft.world.inventory.ClickType.QUICK_CRAFT, player);
    }

    /**
     * Hurt a player or mob through the real damage entry, which is LivingEntity#hurt before 1.21.2
     * and hurtServer from 1.21.2.
     */
    public static boolean hurt(net.minecraft.world.entity.LivingEntity entity,
                               net.minecraft.world.damagesource.DamageSource source,
                               float amount) {
        return entity.hurt(source, amount);
    }

    private CompatGameTestHelper() {
        // Utility class
    }
}
