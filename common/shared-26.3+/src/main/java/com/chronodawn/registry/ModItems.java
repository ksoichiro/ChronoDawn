package com.chronodawn.registry;

import com.chronodawn.ChronoDawn;
import com.chronodawn.mixin.ItemCraftRemainderAccessor;
import net.minecraft.world.item.ItemStackTemplate;
import com.chronodawn.items.ChronicleBookItem;
import com.chronodawn.core.wayside.CairnHour;
import com.chronodawn.items.CairnKeystoneItem;
import com.chronodawn.items.CairnStoneItem;
import com.chronodawn.items.JournalPageItem;
import com.chronodawn.items.LostAdventurerJournalItem;
import com.chronodawn.items.DecorativeWaterBucketItem;
import com.chronodawn.items.PortalStabilizerItem;
import com.chronodawn.items.TimeHourglassItem;
import com.chronodawn.items.base.ClockstoneItem;
import com.chronodawn.items.base.ChroniteShardItem;
import com.chronodawn.items.base.EnhancedClockstoneItem;
import com.chronodawn.items.base.TimeCrystalItem;
import com.chronodawn.items.combat.TimeArrowItem;
import com.chronodawn.items.consumables.FruitOfTimeItem;
import com.chronodawn.items.consumables.TimeFruitPieItem;
import com.chronodawn.items.consumables.TimeJamItem;
import com.chronodawn.items.consumables.TimeWheatSeedsItem;
import com.chronodawn.items.consumables.TimeWheatItem;
import com.chronodawn.items.consumables.TimeBreadItem;
import com.chronodawn.items.consumables.TemporalRootItem;
import com.chronodawn.items.consumables.BakedTemporalRootItem;
import com.chronodawn.items.consumables.ChronoMelonSliceItem;
import com.chronodawn.items.consumables.ChronoMelonSeedsItem;
import com.chronodawn.items.consumables.TimelessMushroomItem;
import com.chronodawn.items.consumables.TemporalRootStewItem;
import com.chronodawn.items.consumables.GlisteningChronoMelonItem;
import com.chronodawn.items.consumables.ChronoMelonJuiceItem;
import com.chronodawn.items.consumables.TimelessMushroomSoupItem;
import com.chronodawn.items.consumables.EnhancedTimeBreadItem;
import com.chronodawn.items.consumables.TimeWheatCookieItem;
import com.chronodawn.items.consumables.ClockworkCookieItem;
import com.chronodawn.items.consumables.GoldenTimeWheatItem;
import com.chronodawn.items.equipment.ClockstoneArmorItem;
import com.chronodawn.items.equipment.ClockstoneAxeItem;
import com.chronodawn.items.equipment.ClockstoneHoeItem;
import com.chronodawn.items.equipment.ClockstonePickaxeItem;
import com.chronodawn.items.equipment.ClockstoneShovelItem;
import com.chronodawn.items.equipment.ClockstoneSwordItem;
import com.chronodawn.items.equipment.EnhancedClockstoneArmorItem;
import com.chronodawn.items.equipment.TemporalAmberArmorItem;
import com.chronodawn.items.equipment.EnhancedClockstoneAxeItem;
import com.chronodawn.items.equipment.EnhancedClockstoneHoeItem;
import com.chronodawn.items.equipment.EnhancedClockstonePickaxeItem;
import com.chronodawn.items.equipment.EnhancedClockstoneShovelItem;
import com.chronodawn.items.equipment.EnhancedClockstoneSwordItem;
import com.chronodawn.items.equipment.EntropyCrystalSwordItem;
import com.chronodawn.items.artifacts.ChronobladeItem;
import com.chronodawn.items.artifacts.TimeTyrantMailItem;
import com.chronodawn.items.artifacts.EchoingTimeBootsItem;
import com.chronodawn.items.artifacts.UnstablePocketWatchItem;
import com.chronodawn.items.shield.ChronoShieldTier;
import com.chronodawn.items.tools.TimeClockItem;
import com.chronodawn.items.KeyToMasterClockItem;
import com.chronodawn.items.UnstableHourglassItem;
import com.chronodawn.items.quest.AncientGearItem;
import com.chronodawn.items.tools.SpatiallyLinkedPickaxeItem;
import com.chronodawn.items.boats.ChronoDawnBoatItem;
import com.chronodawn.items.TimeTorchItem;
import com.chronodawn.entities.boats.ChronoDawnBoatType;
import com.chronodawn.registry.ModFluids;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import com.chronodawn.registry.ModItemId;
import com.chronodawn.registry.ModBlockId;
import java.util.List;
import java.util.Optional;

/**
 * Architectury Registry wrapper for custom items.
 *
 * This class provides a centralized registry for all custom items in the ChronoDawn mod.
 * Using Architectury's DeferredRegister ensures cross-loader compatibility between NeoForge and Fabric.
 */
public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ChronoDawn.MOD_ID, Registries.ITEM);

    // === Block Items ===

    /**
     * Clockstone Ore - BlockItem for placing Clockstone Ore block.
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_ORE = ITEMS.register(
        ModItemId.CLOCKSTONE_ORE.id(),
        () -> new BlockItem(ModBlocks.CLOCKSTONE_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKSTONE_ORE.id()))))
    );

    /**
     * Time Crystal Ore - BlockItem for placing Time Crystal Ore block.
     */
    public static final RegistrySupplier<Item> TIME_CRYSTAL_ORE = ITEMS.register(
        ModItemId.TIME_CRYSTAL_ORE.id(),
        () -> new BlockItem(ModBlocks.TIME_CRYSTAL_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_CRYSTAL_ORE.id()))))
    );

    // Temporal Ore variants
    public static final RegistrySupplier<Item> TEMPORAL_COAL_ORE = ITEMS.register(
        ModItemId.TEMPORAL_COAL_ORE.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_COAL_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_COAL_ORE.id()))))
    );
    public static final RegistrySupplier<Item> TEMPORAL_GOLD_ORE = ITEMS.register(
        ModItemId.TEMPORAL_GOLD_ORE.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_GOLD_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_GOLD_ORE.id()))))
    );
    public static final RegistrySupplier<Item> TEMPORAL_IRON_ORE = ITEMS.register(
        ModItemId.TEMPORAL_IRON_ORE.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_IRON_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_IRON_ORE.id()))))
    );
    public static final RegistrySupplier<Item> TEMPORAL_REDSTONE_ORE = ITEMS.register(
        ModItemId.TEMPORAL_REDSTONE_ORE.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_REDSTONE_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_REDSTONE_ORE.id()))))
    );
    public static final RegistrySupplier<Item> ENTROPY_CRYSTAL_ORE = ITEMS.register(
        ModItemId.ENTROPY_CRYSTAL_ORE.id(),
        () -> new BlockItem(ModBlocks.ENTROPY_CRYSTAL_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ENTROPY_CRYSTAL_ORE.id()))))
    );
    public static final RegistrySupplier<Item> TEMPORAL_AMBER_ORE = ITEMS.register(
        ModItemId.TEMPORAL_AMBER_ORE.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_AMBER_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_AMBER_ORE.id()))))
    );
    public static final RegistrySupplier<Item> DEEPSLATE_TEMPORAL_AMBER_ORE = ITEMS.register(
        ModItemId.DEEPSLATE_TEMPORAL_AMBER_ORE.id(),
        () -> new BlockItem(ModBlocks.DEEPSLATE_TEMPORAL_AMBER_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DEEPSLATE_TEMPORAL_AMBER_ORE.id()))))
    );
    public static final RegistrySupplier<Item> DEEPSLATE_TEMPORAL_GOLD_ORE = ITEMS.register(
        ModItemId.DEEPSLATE_TEMPORAL_GOLD_ORE.id(),
        () -> new BlockItem(ModBlocks.DEEPSLATE_TEMPORAL_GOLD_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DEEPSLATE_TEMPORAL_GOLD_ORE.id()))))
    );
    public static final RegistrySupplier<Item> DEEPSLATE_TEMPORAL_REDSTONE_ORE = ITEMS.register(
        ModItemId.DEEPSLATE_TEMPORAL_REDSTONE_ORE.id(),
        () -> new BlockItem(ModBlocks.DEEPSLATE_TEMPORAL_REDSTONE_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DEEPSLATE_TEMPORAL_REDSTONE_ORE.id()))))
    );
    public static final RegistrySupplier<Item> DEEPSLATE_CLOCKSTONE_ORE = ITEMS.register(
        ModItemId.DEEPSLATE_CLOCKSTONE_ORE.id(),
        () -> new BlockItem(ModBlocks.DEEPSLATE_CLOCKSTONE_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DEEPSLATE_CLOCKSTONE_ORE.id()))))
    );
    public static final RegistrySupplier<Item> CHRONITE_ORE = ITEMS.register(
        ModItemId.CHRONITE_ORE.id(),
        () -> new BlockItem(ModBlocks.CHRONITE_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CHRONITE_ORE.id()))))
    );
    public static final RegistrySupplier<Item> DEEPSLATE_CHRONITE_ORE = ITEMS.register(
        ModItemId.DEEPSLATE_CHRONITE_ORE.id(),
        () -> new BlockItem(ModBlocks.DEEPSLATE_CHRONITE_ORE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DEEPSLATE_CHRONITE_ORE.id()))))
    );

    /**
     * Chronite Block - BlockItem for placing Chronite Block (storage block for Chronite Shards).
     */
    public static final RegistrySupplier<Item> CHRONITE_BLOCK = ITEMS.register(
        ModItemId.CHRONITE_BLOCK.id(),
        () -> new BlockItem(ModBlocks.CHRONITE_BLOCK.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CHRONITE_BLOCK.id()))))
    );

    /**
     * Clockstone Block - BlockItem for placing Clockstone Block (portal frame material).
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_BLOCK = ITEMS.register(
        ModItemId.CLOCKSTONE_BLOCK.id(),
        () -> new BlockItem(ModBlocks.CLOCKSTONE_BLOCK.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKSTONE_BLOCK.id()))))
    );

    /**
     * Clockstone Stairs - BlockItem for decorative stair variant.
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_STAIRS = ITEMS.register(
        ModItemId.CLOCKSTONE_STAIRS.id(),
        () -> new BlockItem(ModBlocks.CLOCKSTONE_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKSTONE_STAIRS.id()))))
    );

    /**
     * Clockstone Slab - BlockItem for decorative slab variant.
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_SLAB = ITEMS.register(
        ModItemId.CLOCKSTONE_SLAB.id(),
        () -> new BlockItem(ModBlocks.CLOCKSTONE_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKSTONE_SLAB.id()))))
    );

    /**
     * Clockstone Wall - BlockItem for decorative wall variant.
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_WALL = ITEMS.register(
        ModItemId.CLOCKSTONE_WALL.id(),
        () -> new BlockItem(ModBlocks.CLOCKSTONE_WALL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKSTONE_WALL.id()))))
    );

    /**
     * Reversing Time Sandstone - BlockItem for special block that auto-restores after 3 seconds.
     */
    public static final RegistrySupplier<Item> REVERSING_TIME_SANDSTONE = ITEMS.register(
        ModItemId.REVERSING_TIME_SANDSTONE.id(),
        () -> new BlockItem(ModBlocks.REVERSING_TIME_SANDSTONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.REVERSING_TIME_SANDSTONE.id()))))
    );

    /**
     * Unstable Fungus - BlockItem for special block that applies random speed effects.
     */
    public static final RegistrySupplier<Item> UNSTABLE_FUNGUS = ITEMS.register(
        ModItemId.UNSTABLE_FUNGUS.id(),
        () -> new BlockItem(ModBlocks.UNSTABLE_FUNGUS.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.UNSTABLE_FUNGUS.id()))))
    );

    /**
     * Time Wood Log - BlockItem for placing Time Wood Log block.
     */
    public static final RegistrySupplier<Item> TIME_WOOD_LOG = ITEMS.register(
        ModItemId.TIME_WOOD_LOG.id(),
        () -> new BlockItem(ModBlocks.TIME_WOOD_LOG.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WOOD_LOG.id()))))
    );

    /**
     * Stripped Time Wood Log - BlockItem for placing Stripped Time Wood Log block.
     */
    public static final RegistrySupplier<Item> STRIPPED_TIME_WOOD_LOG = ITEMS.register(
        ModItemId.STRIPPED_TIME_WOOD_LOG.id(),
        () -> new BlockItem(ModBlocks.STRIPPED_TIME_WOOD_LOG.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.STRIPPED_TIME_WOOD_LOG.id()))))
    );

    /**
     * Time Wood - BlockItem for placing Time Wood block (all-bark variant).
     */
    public static final RegistrySupplier<Item> TIME_WOOD = ITEMS.register(
        ModItemId.TIME_WOOD.id(),
        () -> new BlockItem(ModBlocks.TIME_WOOD.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WOOD.id()))))
    );

    /**
     * Stripped Time Wood - BlockItem for placing Stripped Time Wood block.
     */
    public static final RegistrySupplier<Item> STRIPPED_TIME_WOOD = ITEMS.register(
        ModItemId.STRIPPED_TIME_WOOD.id(),
        () -> new BlockItem(ModBlocks.STRIPPED_TIME_WOOD.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.STRIPPED_TIME_WOOD.id()))))
    );

    /**
     * Time Wood Leaves - BlockItem for placing Time Wood Leaves block.
     */
    public static final RegistrySupplier<Item> TIME_WOOD_LEAVES = ITEMS.register(
        ModItemId.TIME_WOOD_LEAVES.id(),
        () -> new BlockItem(ModBlocks.TIME_WOOD_LEAVES.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WOOD_LEAVES.id()))))
    );

    /**
     * Time Wood Planks - BlockItem for placing Time Wood Planks block.
     */
    public static final RegistrySupplier<Item> TIME_WOOD_PLANKS = ITEMS.register(
        ModItemId.TIME_WOOD_PLANKS.id(),
        () -> new BlockItem(ModBlocks.TIME_WOOD_PLANKS.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WOOD_PLANKS.id()))))
    );

    /**
     * Time Wood Sapling - BlockItem for placing Time Wood Sapling block.
     */
    public static final RegistrySupplier<Item> TIME_WOOD_SAPLING = ITEMS.register(
        ModItemId.TIME_WOOD_SAPLING.id(),
        () -> new BlockItem(ModBlocks.TIME_WOOD_SAPLING.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL).compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WOOD_SAPLING.id()))))
    );

    // === Dark Time Wood Block Items ===

    /**
     * Dark Time Wood Log - BlockItem for placing Dark Time Wood Log block.
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_LOG = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_LOG.id(),
        () -> new BlockItem(ModBlocks.DARK_TIME_WOOD_LOG.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DARK_TIME_WOOD_LOG.id()))))
    );

    /**
     * Stripped Dark Time Wood Log - BlockItem for placing Stripped Dark Time Wood Log block.
     */
    public static final RegistrySupplier<Item> STRIPPED_DARK_TIME_WOOD_LOG = ITEMS.register(
        ModItemId.STRIPPED_DARK_TIME_WOOD_LOG.id(),
        () -> new BlockItem(ModBlocks.STRIPPED_DARK_TIME_WOOD_LOG.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.STRIPPED_DARK_TIME_WOOD_LOG.id()))))
    );

    /**
     * Dark Time Wood - BlockItem for placing Dark Time Wood block (all-bark variant).
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD = ITEMS.register(
        ModItemId.DARK_TIME_WOOD.id(),
        () -> new BlockItem(ModBlocks.DARK_TIME_WOOD.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DARK_TIME_WOOD.id()))))
    );

    /**
     * Stripped Dark Time Wood - BlockItem for placing Stripped Dark Time Wood block.
     */
    public static final RegistrySupplier<Item> STRIPPED_DARK_TIME_WOOD = ITEMS.register(
        ModItemId.STRIPPED_DARK_TIME_WOOD.id(),
        () -> new BlockItem(ModBlocks.STRIPPED_DARK_TIME_WOOD.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.STRIPPED_DARK_TIME_WOOD.id()))))
    );

    /**
     * Dark Time Wood Leaves - BlockItem for placing Dark Time Wood Leaves block.
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_LEAVES = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_LEAVES.id(),
        () -> new BlockItem(ModBlocks.DARK_TIME_WOOD_LEAVES.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DARK_TIME_WOOD_LEAVES.id()))))
    );

    /**
     * Dark Time Wood Planks - BlockItem for placing Dark Time Wood Planks block.
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_PLANKS = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_PLANKS.id(),
        () -> new BlockItem(ModBlocks.DARK_TIME_WOOD_PLANKS.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DARK_TIME_WOOD_PLANKS.id()))))
    );

    /**
     * Dark Time Wood Stairs - BlockItem for placing Dark Time Wood Stairs.
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_STAIRS = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_STAIRS.id(),
        () -> new BlockItem(ModBlocks.DARK_TIME_WOOD_STAIRS.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DARK_TIME_WOOD_STAIRS.id()))))
    );

    /**
     * Dark Time Wood Slab - BlockItem for placing Dark Time Wood Slab.
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_SLAB = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_SLAB.id(),
        () -> new BlockItem(ModBlocks.DARK_TIME_WOOD_SLAB.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DARK_TIME_WOOD_SLAB.id()))))
    );

    /**
     * Dark Time Wood Fence - BlockItem for placing Dark Time Wood Fence.
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_FENCE = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_FENCE.id(),
        () -> new BlockItem(ModBlocks.DARK_TIME_WOOD_FENCE.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DARK_TIME_WOOD_FENCE.id()))))
    );

    /**
     * Dark Time Wood Door - BlockItem for placing Dark Time Wood Door.
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_DOOR = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_DOOR.id(),
        () -> new BlockItem(ModBlocks.DARK_TIME_WOOD_DOOR.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DARK_TIME_WOOD_DOOR.id()))))
    );

    /**
     * Dark Time Wood Trapdoor - BlockItem for placing Dark Time Wood Trapdoor.
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_TRAPDOOR = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_TRAPDOOR.id(),
        () -> new BlockItem(ModBlocks.DARK_TIME_WOOD_TRAPDOOR.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DARK_TIME_WOOD_TRAPDOOR.id()))))
    );

    /**
     * Dark Time Wood Fence Gate - BlockItem for placing Dark Time Wood Fence Gate.
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_FENCE_GATE = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_FENCE_GATE.id(),
        () -> new BlockItem(ModBlocks.DARK_TIME_WOOD_FENCE_GATE.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DARK_TIME_WOOD_FENCE_GATE.id()))))
    );

    /**
     * Dark Time Wood Button - BlockItem for placing Dark Time Wood Button.
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_BUTTON = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_BUTTON.id(),
        () -> new BlockItem(ModBlocks.DARK_TIME_WOOD_BUTTON.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DARK_TIME_WOOD_BUTTON.id()))))
    );

    /**
     * Dark Time Wood Pressure Plate - BlockItem for placing Dark Time Wood Pressure Plate.
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_PRESSURE_PLATE = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_PRESSURE_PLATE.id(),
        () -> new BlockItem(ModBlocks.DARK_TIME_WOOD_PRESSURE_PLATE.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DARK_TIME_WOOD_PRESSURE_PLATE.id()))))
    );

    /**
     * Dark Time Wood Sapling - BlockItem for placing Dark Time Wood Sapling.
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_SAPLING = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_SAPLING.id(),
        () -> new BlockItem(ModBlocks.DARK_TIME_WOOD_SAPLING.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL).compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DARK_TIME_WOOD_SAPLING.id()))))
    );

    // === Ancient Time Wood Block Items ===

    /**
     * Ancient Time Wood Log - BlockItem for placing Ancient Time Wood Log block.
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_LOG = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_LOG.id(),
        () -> new BlockItem(ModBlocks.ANCIENT_TIME_WOOD_LOG.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ANCIENT_TIME_WOOD_LOG.id()))))
    );

    /**
     * Stripped Ancient Time Wood Log - BlockItem for placing Stripped Ancient Time Wood Log block.
     */
    public static final RegistrySupplier<Item> STRIPPED_ANCIENT_TIME_WOOD_LOG = ITEMS.register(
        ModItemId.STRIPPED_ANCIENT_TIME_WOOD_LOG.id(),
        () -> new BlockItem(ModBlocks.STRIPPED_ANCIENT_TIME_WOOD_LOG.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.STRIPPED_ANCIENT_TIME_WOOD_LOG.id()))))
    );

    /**
     * Ancient Time Wood - BlockItem for placing Ancient Time Wood block (all-bark variant).
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD.id(),
        () -> new BlockItem(ModBlocks.ANCIENT_TIME_WOOD.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ANCIENT_TIME_WOOD.id()))))
    );

    /**
     * Stripped Ancient Time Wood - BlockItem for placing Stripped Ancient Time Wood block.
     */
    public static final RegistrySupplier<Item> STRIPPED_ANCIENT_TIME_WOOD = ITEMS.register(
        ModItemId.STRIPPED_ANCIENT_TIME_WOOD.id(),
        () -> new BlockItem(ModBlocks.STRIPPED_ANCIENT_TIME_WOOD.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.STRIPPED_ANCIENT_TIME_WOOD.id()))))
    );

    /**
     * Ancient Time Wood Leaves - BlockItem for placing Ancient Time Wood Leaves block.
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_LEAVES = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_LEAVES.id(),
        () -> new BlockItem(ModBlocks.ANCIENT_TIME_WOOD_LEAVES.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ANCIENT_TIME_WOOD_LEAVES.id()))))
    );

    /**
     * Ancient Time Wood Planks - BlockItem for placing Ancient Time Wood Planks block.
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_PLANKS = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_PLANKS.id(),
        () -> new BlockItem(ModBlocks.ANCIENT_TIME_WOOD_PLANKS.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ANCIENT_TIME_WOOD_PLANKS.id()))))
    );

    /**
     * Ancient Time Wood Stairs - BlockItem for placing Ancient Time Wood Stairs.
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_STAIRS = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_STAIRS.id(),
        () -> new BlockItem(ModBlocks.ANCIENT_TIME_WOOD_STAIRS.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ANCIENT_TIME_WOOD_STAIRS.id()))))
    );

    /**
     * Ancient Time Wood Slab - BlockItem for placing Ancient Time Wood Slab.
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_SLAB = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_SLAB.id(),
        () -> new BlockItem(ModBlocks.ANCIENT_TIME_WOOD_SLAB.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ANCIENT_TIME_WOOD_SLAB.id()))))
    );

    /**
     * Ancient Time Wood Fence - BlockItem for placing Ancient Time Wood Fence.
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_FENCE = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_FENCE.id(),
        () -> new BlockItem(ModBlocks.ANCIENT_TIME_WOOD_FENCE.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ANCIENT_TIME_WOOD_FENCE.id()))))
    );

    /**
     * Ancient Time Wood Door - BlockItem for placing Ancient Time Wood Door.
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_DOOR = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_DOOR.id(),
        () -> new BlockItem(ModBlocks.ANCIENT_TIME_WOOD_DOOR.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ANCIENT_TIME_WOOD_DOOR.id()))))
    );

    /**
     * Ancient Time Wood Trapdoor - BlockItem for placing Ancient Time Wood Trapdoor.
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_TRAPDOOR = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_TRAPDOOR.id(),
        () -> new BlockItem(ModBlocks.ANCIENT_TIME_WOOD_TRAPDOOR.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ANCIENT_TIME_WOOD_TRAPDOOR.id()))))
    );

    /**
     * Ancient Time Wood Fence Gate - BlockItem for placing Ancient Time Wood Fence Gate.
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_FENCE_GATE = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_FENCE_GATE.id(),
        () -> new BlockItem(ModBlocks.ANCIENT_TIME_WOOD_FENCE_GATE.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ANCIENT_TIME_WOOD_FENCE_GATE.id()))))
    );

    /**
     * Ancient Time Wood Button - BlockItem for placing Ancient Time Wood Button.
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_BUTTON = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_BUTTON.id(),
        () -> new BlockItem(ModBlocks.ANCIENT_TIME_WOOD_BUTTON.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ANCIENT_TIME_WOOD_BUTTON.id()))))
    );

    /**
     * Ancient Time Wood Pressure Plate - BlockItem for placing Ancient Time Wood Pressure Plate.
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_PRESSURE_PLATE = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_PRESSURE_PLATE.id(),
        () -> new BlockItem(ModBlocks.ANCIENT_TIME_WOOD_PRESSURE_PLATE.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ANCIENT_TIME_WOOD_PRESSURE_PLATE.id()))))
    );

    /**
     * Ancient Time Wood Sapling - BlockItem for placing Ancient Time Wood Sapling.
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_SAPLING = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_SAPLING.id(),
        () -> new BlockItem(ModBlocks.ANCIENT_TIME_WOOD_SAPLING.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL).compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ANCIENT_TIME_WOOD_SAPLING.id()))))
    );

    /**
     * Time Wheat Bale - BlockItem for placing Time Wheat Bale block.
     */
    public static final RegistrySupplier<Item> TIME_WHEAT_BALE = ITEMS.register(
        ModItemId.TIME_WHEAT_BALE.id(),
        () -> new BlockItem(ModBlocks.TIME_WHEAT_BALE.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WHEAT_BALE.id()))))
    );

    /**
     * Clock Tower Teleporter - BlockItem for Desert Clock Tower teleporter.
     * Requires 3 seconds of charging (holding right-click) before teleporting.
     * UP direction: 4th floor → 5th floor (boss room).
     * DOWN direction: 5th floor → 4th floor (appears after defeating Time Guardian).
     */
    public static final RegistrySupplier<Item> CLOCK_TOWER_TELEPORTER = ITEMS.register(
        ModItemId.CLOCK_TOWER_TELEPORTER.id(),
        () -> new BlockItem(ModBlocks.CLOCK_TOWER_TELEPORTER.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCK_TOWER_TELEPORTER.id()))))
    );

    /**
     * Clockwork Block - Decorative block with animated rotating gears theme.
     */
    public static final RegistrySupplier<Item> CLOCKWORK_BLOCK = ITEMS.register(
        ModItemId.CLOCKWORK_BLOCK.id(),
        () -> new BlockItem(ModBlocks.CLOCKWORK_BLOCK.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKWORK_BLOCK.id()))))
    );

    /**
     * Clockwork Dial - Decorative clock face block for time_cairn structures.
     */
    public static final RegistrySupplier<Item> CLOCKWORK_DIAL = ITEMS.register(
        ModItemId.CLOCKWORK_DIAL.id(),
        () -> new BlockItem(ModBlocks.CLOCKWORK_DIAL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKWORK_DIAL.id()))))
    );

    /**
     * Flow Gauge - Shows the speed of time in the Chrono Dawn dimension.
     */
    public static final RegistrySupplier<Item> FLOW_GAUGE = ITEMS.register(
        ModItemId.FLOW_GAUGE.id(),
        () -> new BlockItem(ModBlocks.FLOW_GAUGE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.FLOW_GAUGE.id()))))
    );

    /**
     * Time Crystal Block - Decorative block that emits light level 10.
     */
    public static final RegistrySupplier<Item> TIME_CRYSTAL_BLOCK = ITEMS.register(
        ModItemId.TIME_CRYSTAL_BLOCK.id(),
        () -> new BlockItem(ModBlocks.TIME_CRYSTAL_BLOCK.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_CRYSTAL_BLOCK.id()))))
    );

    /**
     * Temporal Bricks - Building block crafted from Clockstone.
     */
    public static final RegistrySupplier<Item> TEMPORAL_BRICKS = ITEMS.register(
        ModItemId.TEMPORAL_BRICKS.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_BRICKS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_BRICKS.id()))))
    );

    /**
     * Temporal Bricks Stairs - Stair variant of Temporal Bricks.
     */
    public static final RegistrySupplier<Item> TEMPORAL_BRICKS_STAIRS = ITEMS.register(
        ModItemId.TEMPORAL_BRICKS_STAIRS.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_BRICKS_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_BRICKS_STAIRS.id()))))
    );

    /**
     * Temporal Bricks Slab - Slab variant of Temporal Bricks.
     */
    public static final RegistrySupplier<Item> TEMPORAL_BRICKS_SLAB = ITEMS.register(
        ModItemId.TEMPORAL_BRICKS_SLAB.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_BRICKS_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_BRICKS_SLAB.id()))))
    );

    /**
     * Temporal Bricks Wall - Wall variant of Temporal Bricks.
     */
    public static final RegistrySupplier<Item> TEMPORAL_BRICKS_WALL = ITEMS.register(
        ModItemId.TEMPORAL_BRICKS_WALL.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_BRICKS_WALL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_BRICKS_WALL.id()))))
    );

    /**
     * Time Wood Stairs - Stair variant of Time Wood Planks.
     */
    public static final RegistrySupplier<Item> TIME_WOOD_STAIRS = ITEMS.register(
        ModItemId.TIME_WOOD_STAIRS.id(),
        () -> new BlockItem(ModBlocks.TIME_WOOD_STAIRS.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WOOD_STAIRS.id()))))
    );

    /**
     * Time Wood Slab - Slab variant of Time Wood Planks.
     */
    public static final RegistrySupplier<Item> TIME_WOOD_SLAB = ITEMS.register(
        ModItemId.TIME_WOOD_SLAB.id(),
        () -> new BlockItem(ModBlocks.TIME_WOOD_SLAB.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WOOD_SLAB.id()))))
    );

    /**
     * Time Wood Fence - Fence variant of Time Wood Planks.
     */
    public static final RegistrySupplier<Item> TIME_WOOD_FENCE = ITEMS.register(
        ModItemId.TIME_WOOD_FENCE.id(),
        () -> new BlockItem(ModBlocks.TIME_WOOD_FENCE.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WOOD_FENCE.id()))))
    );

    /**
     * Time Wood Door - Wooden door that can be opened/closed.
     */
    public static final RegistrySupplier<Item> TIME_WOOD_DOOR = ITEMS.register(
        ModItemId.TIME_WOOD_DOOR.id(),
        () -> new BlockItem(ModBlocks.TIME_WOOD_DOOR.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WOOD_DOOR.id()))))
    );

    /**
     * Time Wood Trapdoor - Wooden trapdoor that can be opened/closed.
     */
    public static final RegistrySupplier<Item> TIME_WOOD_TRAPDOOR = ITEMS.register(
        ModItemId.TIME_WOOD_TRAPDOOR.id(),
        () -> new BlockItem(ModBlocks.TIME_WOOD_TRAPDOOR.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WOOD_TRAPDOOR.id()))))
    );

    /**
     * Time Wood Fence Gate - Fence gate that connects to fences.
     */
    public static final RegistrySupplier<Item> TIME_WOOD_FENCE_GATE = ITEMS.register(
        ModItemId.TIME_WOOD_FENCE_GATE.id(),
        () -> new BlockItem(ModBlocks.TIME_WOOD_FENCE_GATE.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WOOD_FENCE_GATE.id()))))
    );

    /**
     * Time Wood Button - Wooden button that emits redstone signal.
     */
    public static final RegistrySupplier<Item> TIME_WOOD_BUTTON = ITEMS.register(
        ModItemId.TIME_WOOD_BUTTON.id(),
        () -> new BlockItem(ModBlocks.TIME_WOOD_BUTTON.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WOOD_BUTTON.id()))))
    );

    /**
     * Time Wood Pressure Plate - Wooden pressure plate that emits redstone signal.
     */
    public static final RegistrySupplier<Item> TIME_WOOD_PRESSURE_PLATE = ITEMS.register(
        ModItemId.TIME_WOOD_PRESSURE_PLATE.id(),
        () -> new BlockItem(ModBlocks.TIME_WOOD_PRESSURE_PLATE.get(), new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_WOOD_PRESSURE_PLATE.id()))))
    );

    /**
     * Temporal Moss - Decorative moss block exclusive to swamp biome.
     */
    public static final RegistrySupplier<Item> TEMPORAL_MOSS = ITEMS.register(
        ModItemId.TEMPORAL_MOSS.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_MOSS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_MOSS.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_DIRT = ITEMS.register(
        ModItemId.TEMPORAL_DIRT.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_DIRT.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_DIRT.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_GRASS_BLOCK = ITEMS.register(
        ModItemId.TEMPORAL_GRASS_BLOCK.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_GRASS_BLOCK.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_GRASS_BLOCK.id()))))
    );

    public static final RegistrySupplier<Item> COARSE_TEMPORAL_DIRT = ITEMS.register(
        ModItemId.COARSE_TEMPORAL_DIRT.id(),
        () -> new BlockItem(ModBlocks.COARSE_TEMPORAL_DIRT.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.COARSE_TEMPORAL_DIRT.id()))))
    );

    // Temporal Stone variants
    public static final RegistrySupplier<Item> TEMPORAL_STONE = ITEMS.register(
        ModItemId.TEMPORAL_STONE.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_STONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_STONE.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_COBBLESTONE = ITEMS.register(
        ModItemId.TEMPORAL_COBBLESTONE.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_COBBLESTONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_COBBLESTONE.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_STONE_STAIRS = ITEMS.register(
        ModItemId.TEMPORAL_STONE_STAIRS.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_STONE_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_STONE_STAIRS.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_STONE_SLAB = ITEMS.register(
        ModItemId.TEMPORAL_STONE_SLAB.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_STONE_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_STONE_SLAB.id()))))
    );

    public static final RegistrySupplier<Item> SMOOTH_TEMPORAL_STONE = ITEMS.register(
        ModItemId.SMOOTH_TEMPORAL_STONE.id(),
        () -> new BlockItem(ModBlocks.SMOOTH_TEMPORAL_STONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.SMOOTH_TEMPORAL_STONE.id()))))
    );

    public static final RegistrySupplier<Item> SMOOTH_TEMPORAL_STONE_SLAB = ITEMS.register(
        ModItemId.SMOOTH_TEMPORAL_STONE_SLAB.id(),
        () -> new BlockItem(ModBlocks.SMOOTH_TEMPORAL_STONE_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.SMOOTH_TEMPORAL_STONE_SLAB.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_STONE_WALL = ITEMS.register(
        ModItemId.TEMPORAL_STONE_WALL.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_STONE_WALL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_STONE_WALL.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_SAND = ITEMS.register(
        ModItemId.TEMPORAL_SAND.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_SAND.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_SAND.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_GRAVEL = ITEMS.register(
        ModItemId.TEMPORAL_GRAVEL.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_GRAVEL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_GRAVEL.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_SANDSTONE = ITEMS.register(
        ModItemId.TEMPORAL_SANDSTONE.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_SANDSTONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_SANDSTONE.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_SANDSTONE_STAIRS = ITEMS.register(
        ModItemId.TEMPORAL_SANDSTONE_STAIRS.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_SANDSTONE_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_SANDSTONE_STAIRS.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_SANDSTONE_SLAB = ITEMS.register(
        ModItemId.TEMPORAL_SANDSTONE_SLAB.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_SANDSTONE_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_SANDSTONE_SLAB.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_SANDSTONE_WALL = ITEMS.register(
        ModItemId.TEMPORAL_SANDSTONE_WALL.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_SANDSTONE_WALL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_SANDSTONE_WALL.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_COBBLESTONE_STAIRS = ITEMS.register(
        ModItemId.TEMPORAL_COBBLESTONE_STAIRS.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_COBBLESTONE_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_COBBLESTONE_STAIRS.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_COBBLESTONE_SLAB = ITEMS.register(
        ModItemId.TEMPORAL_COBBLESTONE_SLAB.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_COBBLESTONE_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_COBBLESTONE_SLAB.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_COBBLESTONE_WALL = ITEMS.register(
        ModItemId.TEMPORAL_COBBLESTONE_WALL.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_COBBLESTONE_WALL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_COBBLESTONE_WALL.id()))))
    );

    public static final RegistrySupplier<Item> MOSSY_TEMPORAL_COBBLESTONE = ITEMS.register(
        ModItemId.MOSSY_TEMPORAL_COBBLESTONE.id(),
        () -> new BlockItem(ModBlocks.MOSSY_TEMPORAL_COBBLESTONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.MOSSY_TEMPORAL_COBBLESTONE.id()))))
    );

    public static final RegistrySupplier<Item> MOSSY_TEMPORAL_COBBLESTONE_STAIRS = ITEMS.register(
        ModItemId.MOSSY_TEMPORAL_COBBLESTONE_STAIRS.id(),
        () -> new BlockItem(ModBlocks.MOSSY_TEMPORAL_COBBLESTONE_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.MOSSY_TEMPORAL_COBBLESTONE_STAIRS.id()))))
    );

    public static final RegistrySupplier<Item> MOSSY_TEMPORAL_COBBLESTONE_SLAB = ITEMS.register(
        ModItemId.MOSSY_TEMPORAL_COBBLESTONE_SLAB.id(),
        () -> new BlockItem(ModBlocks.MOSSY_TEMPORAL_COBBLESTONE_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.MOSSY_TEMPORAL_COBBLESTONE_SLAB.id()))))
    );

    public static final RegistrySupplier<Item> MOSSY_TEMPORAL_COBBLESTONE_WALL = ITEMS.register(
        ModItemId.MOSSY_TEMPORAL_COBBLESTONE_WALL.id(),
        () -> new BlockItem(ModBlocks.MOSSY_TEMPORAL_COBBLESTONE_WALL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.MOSSY_TEMPORAL_COBBLESTONE_WALL.id()))))
    );

    public static final RegistrySupplier<Item> DAWNSTONE = ITEMS.register(
        ModItemId.DAWNSTONE.id(),
        () -> new BlockItem(ModBlocks.DAWNSTONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DAWNSTONE.id()))))
    );

    public static final RegistrySupplier<Item> DAWNSTONE_STAIRS = ITEMS.register(
        ModItemId.DAWNSTONE_STAIRS.id(),
        () -> new BlockItem(ModBlocks.DAWNSTONE_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DAWNSTONE_STAIRS.id()))))
    );

    public static final RegistrySupplier<Item> DAWNSTONE_SLAB = ITEMS.register(
        ModItemId.DAWNSTONE_SLAB.id(),
        () -> new BlockItem(ModBlocks.DAWNSTONE_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DAWNSTONE_SLAB.id()))))
    );

    public static final RegistrySupplier<Item> DAWNSTONE_WALL = ITEMS.register(
        ModItemId.DAWNSTONE_WALL.id(),
        () -> new BlockItem(ModBlocks.DAWNSTONE_WALL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DAWNSTONE_WALL.id()))))
    );

    public static final RegistrySupplier<Item> DUSKSTONE = ITEMS.register(
        ModItemId.DUSKSTONE.id(),
        () -> new BlockItem(ModBlocks.DUSKSTONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DUSKSTONE.id()))))
    );

    public static final RegistrySupplier<Item> DUSKSTONE_STAIRS = ITEMS.register(
        ModItemId.DUSKSTONE_STAIRS.id(),
        () -> new BlockItem(ModBlocks.DUSKSTONE_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DUSKSTONE_STAIRS.id()))))
    );

    public static final RegistrySupplier<Item> DUSKSTONE_SLAB = ITEMS.register(
        ModItemId.DUSKSTONE_SLAB.id(),
        () -> new BlockItem(ModBlocks.DUSKSTONE_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DUSKSTONE_SLAB.id()))))
    );

    public static final RegistrySupplier<Item> DUSKSTONE_WALL = ITEMS.register(
        ModItemId.DUSKSTONE_WALL.id(),
        () -> new BlockItem(ModBlocks.DUSKSTONE_WALL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DUSKSTONE_WALL.id()))))
    );

    public static final RegistrySupplier<Item> POLISHED_DAWNSTONE = ITEMS.register(
        ModItemId.POLISHED_DAWNSTONE.id(),
        () -> new BlockItem(ModBlocks.POLISHED_DAWNSTONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.POLISHED_DAWNSTONE.id()))))
    );

    public static final RegistrySupplier<Item> POLISHED_DAWNSTONE_STAIRS = ITEMS.register(
        ModItemId.POLISHED_DAWNSTONE_STAIRS.id(),
        () -> new BlockItem(ModBlocks.POLISHED_DAWNSTONE_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.POLISHED_DAWNSTONE_STAIRS.id()))))
    );

    public static final RegistrySupplier<Item> POLISHED_DAWNSTONE_SLAB = ITEMS.register(
        ModItemId.POLISHED_DAWNSTONE_SLAB.id(),
        () -> new BlockItem(ModBlocks.POLISHED_DAWNSTONE_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.POLISHED_DAWNSTONE_SLAB.id()))))
    );

    public static final RegistrySupplier<Item> POLISHED_DUSKSTONE = ITEMS.register(
        ModItemId.POLISHED_DUSKSTONE.id(),
        () -> new BlockItem(ModBlocks.POLISHED_DUSKSTONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.POLISHED_DUSKSTONE.id()))))
    );

    public static final RegistrySupplier<Item> POLISHED_DUSKSTONE_STAIRS = ITEMS.register(
        ModItemId.POLISHED_DUSKSTONE_STAIRS.id(),
        () -> new BlockItem(ModBlocks.POLISHED_DUSKSTONE_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.POLISHED_DUSKSTONE_STAIRS.id()))))
    );

    public static final RegistrySupplier<Item> POLISHED_DUSKSTONE_SLAB = ITEMS.register(
        ModItemId.POLISHED_DUSKSTONE_SLAB.id(),
        () -> new BlockItem(ModBlocks.POLISHED_DUSKSTONE_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.POLISHED_DUSKSTONE_SLAB.id()))))
    );
    public static final RegistrySupplier<Item> TEMPORAL_STONE_BRICKS = ITEMS.register(
        ModItemId.TEMPORAL_STONE_BRICKS.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_STONE_BRICKS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_STONE_BRICKS.id()))))
    );
    public static final RegistrySupplier<Item> TEMPORAL_STONE_BRICKS_STAIRS = ITEMS.register(
        ModItemId.TEMPORAL_STONE_BRICKS_STAIRS.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_STONE_BRICKS_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_STONE_BRICKS_STAIRS.id()))))
    );
    public static final RegistrySupplier<Item> TEMPORAL_STONE_BRICKS_SLAB = ITEMS.register(
        ModItemId.TEMPORAL_STONE_BRICKS_SLAB.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_STONE_BRICKS_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_STONE_BRICKS_SLAB.id()))))
    );
    public static final RegistrySupplier<Item> TEMPORAL_STONE_BRICKS_WALL = ITEMS.register(
        ModItemId.TEMPORAL_STONE_BRICKS_WALL.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_STONE_BRICKS_WALL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_STONE_BRICKS_WALL.id()))))
    );
    public static final RegistrySupplier<Item> MOSSY_TEMPORAL_STONE_BRICKS = ITEMS.register(
        ModItemId.MOSSY_TEMPORAL_STONE_BRICKS.id(),
        () -> new BlockItem(ModBlocks.MOSSY_TEMPORAL_STONE_BRICKS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.MOSSY_TEMPORAL_STONE_BRICKS.id()))))
    );
    public static final RegistrySupplier<Item> MOSSY_TEMPORAL_STONE_BRICKS_STAIRS = ITEMS.register(
        ModItemId.MOSSY_TEMPORAL_STONE_BRICKS_STAIRS.id(),
        () -> new BlockItem(ModBlocks.MOSSY_TEMPORAL_STONE_BRICKS_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.MOSSY_TEMPORAL_STONE_BRICKS_STAIRS.id()))))
    );
    public static final RegistrySupplier<Item> MOSSY_TEMPORAL_STONE_BRICKS_SLAB = ITEMS.register(
        ModItemId.MOSSY_TEMPORAL_STONE_BRICKS_SLAB.id(),
        () -> new BlockItem(ModBlocks.MOSSY_TEMPORAL_STONE_BRICKS_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.MOSSY_TEMPORAL_STONE_BRICKS_SLAB.id()))))
    );
    public static final RegistrySupplier<Item> MOSSY_TEMPORAL_STONE_BRICKS_WALL = ITEMS.register(
        ModItemId.MOSSY_TEMPORAL_STONE_BRICKS_WALL.id(),
        () -> new BlockItem(ModBlocks.MOSSY_TEMPORAL_STONE_BRICKS_WALL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.MOSSY_TEMPORAL_STONE_BRICKS_WALL.id()))))
    );
    public static final RegistrySupplier<Item> CRACKED_TEMPORAL_STONE_BRICKS = ITEMS.register(
        ModItemId.CRACKED_TEMPORAL_STONE_BRICKS.id(),
        () -> new BlockItem(ModBlocks.CRACKED_TEMPORAL_STONE_BRICKS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CRACKED_TEMPORAL_STONE_BRICKS.id()))))
    );
    public static final RegistrySupplier<Item> CHISELED_TEMPORAL_STONE_BRICKS = ITEMS.register(
        ModItemId.CHISELED_TEMPORAL_STONE_BRICKS.id(),
        () -> new BlockItem(ModBlocks.CHISELED_TEMPORAL_STONE_BRICKS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CHISELED_TEMPORAL_STONE_BRICKS.id()))))
    );
    public static final RegistrySupplier<Item> TEMPORAL_STONE_BUTTON = ITEMS.register(
        ModItemId.TEMPORAL_STONE_BUTTON.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_STONE_BUTTON.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_STONE_BUTTON.id()))))
    );
    public static final RegistrySupplier<Item> TEMPORAL_STONE_PRESSURE_PLATE = ITEMS.register(
        ModItemId.TEMPORAL_STONE_PRESSURE_PLATE.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_STONE_PRESSURE_PLATE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_STONE_PRESSURE_PLATE.id()))))
    );
    public static final RegistrySupplier<Item> DEEPSLATE_TEMPORAL_STONE = ITEMS.register(
        ModItemId.DEEPSLATE_TEMPORAL_STONE.id(),
        () -> new BlockItem(ModBlocks.DEEPSLATE_TEMPORAL_STONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DEEPSLATE_TEMPORAL_STONE.id()))))
    );
    public static final RegistrySupplier<Item> COBBLED_DEEPSLATE_TEMPORAL_STONE = ITEMS.register(
        ModItemId.COBBLED_DEEPSLATE_TEMPORAL_STONE.id(),
        () -> new BlockItem(ModBlocks.COBBLED_DEEPSLATE_TEMPORAL_STONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.COBBLED_DEEPSLATE_TEMPORAL_STONE.id()))))
    );
    public static final RegistrySupplier<Item> COBBLED_DEEPSLATE_TEMPORAL_STONE_STAIRS = ITEMS.register(
        ModItemId.COBBLED_DEEPSLATE_TEMPORAL_STONE_STAIRS.id(),
        () -> new BlockItem(ModBlocks.COBBLED_DEEPSLATE_TEMPORAL_STONE_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.COBBLED_DEEPSLATE_TEMPORAL_STONE_STAIRS.id()))))
    );
    public static final RegistrySupplier<Item> COBBLED_DEEPSLATE_TEMPORAL_STONE_SLAB = ITEMS.register(
        ModItemId.COBBLED_DEEPSLATE_TEMPORAL_STONE_SLAB.id(),
        () -> new BlockItem(ModBlocks.COBBLED_DEEPSLATE_TEMPORAL_STONE_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.COBBLED_DEEPSLATE_TEMPORAL_STONE_SLAB.id()))))
    );
    public static final RegistrySupplier<Item> COBBLED_DEEPSLATE_TEMPORAL_STONE_WALL = ITEMS.register(
        ModItemId.COBBLED_DEEPSLATE_TEMPORAL_STONE_WALL.id(),
        () -> new BlockItem(ModBlocks.COBBLED_DEEPSLATE_TEMPORAL_STONE_WALL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.COBBLED_DEEPSLATE_TEMPORAL_STONE_WALL.id()))))
    );
    public static final RegistrySupplier<Item> POLISHED_DEEPSLATE_TEMPORAL_STONE = ITEMS.register(
        ModItemId.POLISHED_DEEPSLATE_TEMPORAL_STONE.id(),
        () -> new BlockItem(ModBlocks.POLISHED_DEEPSLATE_TEMPORAL_STONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.POLISHED_DEEPSLATE_TEMPORAL_STONE.id()))))
    );
    public static final RegistrySupplier<Item> POLISHED_DEEPSLATE_TEMPORAL_STONE_STAIRS = ITEMS.register(
        ModItemId.POLISHED_DEEPSLATE_TEMPORAL_STONE_STAIRS.id(),
        () -> new BlockItem(ModBlocks.POLISHED_DEEPSLATE_TEMPORAL_STONE_STAIRS.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.POLISHED_DEEPSLATE_TEMPORAL_STONE_STAIRS.id()))))
    );
    public static final RegistrySupplier<Item> POLISHED_DEEPSLATE_TEMPORAL_STONE_SLAB = ITEMS.register(
        ModItemId.POLISHED_DEEPSLATE_TEMPORAL_STONE_SLAB.id(),
        () -> new BlockItem(ModBlocks.POLISHED_DEEPSLATE_TEMPORAL_STONE_SLAB.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.POLISHED_DEEPSLATE_TEMPORAL_STONE_SLAB.id()))))
    );
    public static final RegistrySupplier<Item> POLISHED_DEEPSLATE_TEMPORAL_STONE_WALL = ITEMS.register(
        ModItemId.POLISHED_DEEPSLATE_TEMPORAL_STONE_WALL.id(),
        () -> new BlockItem(ModBlocks.POLISHED_DEEPSLATE_TEMPORAL_STONE_WALL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.POLISHED_DEEPSLATE_TEMPORAL_STONE_WALL.id()))))
    );

    // Temporal Pointed Dripstone (cave decoration)
    public static final RegistrySupplier<Item> TEMPORAL_POINTED_DRIPSTONE = ITEMS.register(
        ModItemId.TEMPORAL_POINTED_DRIPSTONE.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_POINTED_DRIPSTONE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, "temporal_pointed_dripstone"))))
    );

    /**
     * Frozen Time Ice - Special ice block exclusive to snowy biome.
     */
    public static final RegistrySupplier<Item> FROZEN_TIME_ICE = ITEMS.register(
        ModItemId.FROZEN_TIME_ICE.id(),
        () -> new BlockItem(ModBlocks.FROZEN_TIME_ICE.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.FROZEN_TIME_ICE.id()))))
    );

    /**
     * Boss Room Door - Custom iron door item with BlockEntity for NBT data storage.
     * Identical appearance to vanilla iron door but can differentiate between entrance and boss room doors.
     */
    public static final RegistrySupplier<Item> BOSS_ROOM_DOOR = ITEMS.register(
        ModItemId.BOSS_ROOM_DOOR.id(),
        () -> new BlockItem(ModBlocks.BOSS_ROOM_DOOR.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.BOSS_ROOM_DOOR.id()))))
    );

    /**
     * Entropy Crypt Trapdoor - Triggers Entropy Keeper boss spawn when first opened.
     * Used in Entropy Crypt structure as the entrance to Vault (treasure room).
     * After boss spawns (ACTIVATED=true), functions as normal trapdoor.
     */
    public static final RegistrySupplier<Item> ENTROPY_CRYPT_TRAPDOOR = ITEMS.register(
        ModItemId.ENTROPY_CRYPT_TRAPDOOR.id(),
        () -> new BlockItem(ModBlocks.ENTROPY_CRYPT_TRAPDOOR.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ENTROPY_CRYPT_TRAPDOOR.id()))))
    );

    /**
     * Temporal Particle Emitter - Invisible block that emits time distortion particles.
     * Structure-only block, not added to creative tab.
     * Can be placed with commands for testing: /give @s chronodawn:temporal_particle_emitter
     */
    public static final RegistrySupplier<Item> TEMPORAL_PARTICLE_EMITTER = ITEMS.register(
        ModItemId.TEMPORAL_PARTICLE_EMITTER.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_PARTICLE_EMITTER.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_PARTICLE_EMITTER.id()))))
    );

    /**
     * Boss Room Boundary Marker - Structure editing tool for defining boss room protection areas.
     * Not added to creative tab - used only in structure editing with Structure Block.
     */
    public static final RegistrySupplier<Item> BOSS_ROOM_BOUNDARY_MARKER = ITEMS.register(
        ModItemId.BOSS_ROOM_BOUNDARY_MARKER.id(),
        () -> new BlockItem(ModBlocks.BOSS_ROOM_BOUNDARY_MARKER.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.BOSS_ROOM_BOUNDARY_MARKER.id()))))
    );

    // === Material Items ===

    /**
     * Clockstone - Base material obtained from Clockstone Ore.
     * Used for crafting Time Hourglass and other time-related items.
     */
    public static final RegistrySupplier<Item> CLOCKSTONE = ITEMS.register(
        ModItemId.CLOCKSTONE.id(),
        () -> new ClockstoneItem(ClockstoneItem.createProperties())
    );

    /**
     * Chronite Shard - Overworld reagent used to craft the Time Compass,
     * an alternate Time Arrow recipe, and Chronite Blocks.
     */
    public static final RegistrySupplier<Item> CHRONITE_SHARD = ITEMS.register(
        ModItemId.CHRONITE_SHARD.id(),
        () -> new ChroniteShardItem(ChroniteShardItem.createProperties())
    );

    /**
     * Time Crystal - Advanced material obtained from Time Crystal Ore.
     * Used for crafting Clockstone equipment (swords, tools, armor).
     * Rarer than Clockstone (spawns at Y: 0-48, vein size 3-5).
     */
    public static final RegistrySupplier<Item> TIME_CRYSTAL = ITEMS.register(
        ModItemId.TIME_CRYSTAL.id(),
        () -> new TimeCrystalItem(TimeCrystalItem.createProperties())
    );

    /**
     * Enhanced Clockstone - Advanced material obtained from Desert Clock Tower.
     * Used for crafting time manipulation items (Time Clock, Spatially Linked Pickaxe, Unstable Hourglass).
     */
    public static final RegistrySupplier<Item> ENHANCED_CLOCKSTONE = ITEMS.register(
        ModItemId.ENHANCED_CLOCKSTONE.id(),
        () -> new EnhancedClockstoneItem(EnhancedClockstoneItem.createProperties())
    );
    public static final RegistrySupplier<Item> ENTROPY_CRYSTAL = ITEMS.register(
        ModItemId.ENTROPY_CRYSTAL.id(),
        () -> new Item(new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ENTROPY_CRYSTAL.id()))))
    );
    public static final RegistrySupplier<Item> RAW_TEMPORAL_AMBER = ITEMS.register(
        ModItemId.RAW_TEMPORAL_AMBER.id(),
        () -> new Item(new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.RAW_TEMPORAL_AMBER.id()))))
    );
    public static final RegistrySupplier<Item> TEMPORAL_AMBER_DUST = ITEMS.register(
        ModItemId.TEMPORAL_AMBER_DUST.id(),
        () -> new Item(new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_AMBER_DUST.id()))))
    );

    /**
     * Unstable Hourglass - Material item with crafting risk.
     * WARNING: Crafting triggers Reversed Resonance (Slowness IV on player, Speed II on mobs).
     * Used as crafting material for ultimate artifacts.
     */
    public static final RegistrySupplier<Item> UNSTABLE_HOURGLASS = ITEMS.register(
        ModItemId.UNSTABLE_HOURGLASS.id(),
        () -> new UnstableHourglassItem(UnstableHourglassItem.createProperties())
    );

    /**
     * Fragment of Stasis Core - Boss material item.
     * Dropped by Time Tyrant (4-6 per kill, affected by Looting).
     * Used for crafting ultimate artifacts (Chronoblade, Time Guardian's Mail, etc.).
     */
    public static final RegistrySupplier<Item> FRAGMENT_OF_STASIS_CORE = ITEMS.register(
        ModItemId.FRAGMENT_OF_STASIS_CORE.id(),
        () -> new com.chronodawn.items.base.FragmentOfStasisCoreItem(
            com.chronodawn.items.base.FragmentOfStasisCoreItem.createProperties()
        )
    );

    /**
     * Eye of Chronos - Ultimate artifact item.
     * Dropped by Time Tyrant (1 per kill, guaranteed).
     * Effect: Enhanced Time Distortion (Slowness V on hostile mobs in ChronoDawn when in inventory).
     */
    public static final RegistrySupplier<Item> EYE_OF_CHRONOS = ITEMS.register(
        ModItemId.EYE_OF_CHRONOS.id(),
        () -> new com.chronodawn.items.artifacts.EyeOfChronosItem(
            com.chronodawn.items.artifacts.EyeOfChronosItem.createProperties()
        )
    );

    /**
     * Guardian Stone - Additional Boss material item (T234-T238).
     * Dropped by Chronos Warden (1 per kill, guaranteed).
     * Used for crafting Chrono Aegis (Time Tyrant preparation item).
     */
    public static final RegistrySupplier<Item> GUARDIAN_STONE = ITEMS.register(
        ModItemId.GUARDIAN_STONE.id(),
        () -> new com.chronodawn.items.boss.GuardianStoneItem(
            com.chronodawn.items.boss.GuardianStoneItem.createProperties()
        )
    );

    /**
     * Colossus Gear - Additional Boss material item (T234-T238).
     * Dropped by Clockwork Colossus (1 per kill, guaranteed).
     * Used for crafting Chrono Aegis (Time Tyrant preparation item).
     */
    public static final RegistrySupplier<Item> COLOSSUS_GEAR = ITEMS.register(
        ModItemId.COLOSSUS_GEAR.id(),
        () -> new com.chronodawn.items.boss.ColossusGearItem(
            com.chronodawn.items.boss.ColossusGearItem.createProperties()
        )
    );

    /**
     * Phantom Essence - Boss drop from Temporal Phantom
     *
     * A spectral essence dropped by Temporal Phantom (Phase 2 mini-boss).
     * Dropped by Temporal Phantom (1-2 per kill).
     * Used for crafting Chrono Aegis (Time Tyrant preparation item).
     *
     * Reference: research.md (Boss 3: Temporal Phantom)
     * Task: T236 [Phase 2] Implement Temporal Phantom
     */
    public static final RegistrySupplier<Item> PHANTOM_ESSENCE = ITEMS.register(
        ModItemId.PHANTOM_ESSENCE.id(),
        () -> new com.chronodawn.items.PhantomEssenceItem(
            com.chronodawn.items.PhantomEssenceItem.createProperties()
        )
    );

    /**
     * Entropy Core - Boss drop from Entropy Keeper
     *
     * A corrupted core dropped by Entropy Keeper (Phase 2 mini-boss).
     * Dropped by Entropy Keeper (1-2 per kill).
     * Used for crafting Chrono Aegis (Time Tyrant preparation item).
     *
     * Reference: research.md (Boss 4: Entropy Keeper)
     * Task: T237 [Phase 2] Implement Entropy Keeper
     */
    public static final RegistrySupplier<Item> ENTROPY_CORE = ITEMS.register(
        ModItemId.ENTROPY_CORE.id(),
        () -> new com.chronodawn.items.EntropyCoreItem(
            com.chronodawn.items.EntropyCoreItem.createProperties()
        )
    );

    // === Ultimate Crafted Items ===

    /**
     * Chrono Aegis - Ultimate preparation item for Time Tyrant boss fight
     *
     * Crafted from 4 boss drop materials:
     * - Guardian Stone (Chronos Warden drop)
     * - Phantom Essence (Temporal Phantom drop)
     * - Colossus Gear (Clockwork Colossus drop)
     * - Entropy Core (Entropy Keeper drop)
     *
     * Provides 10-minute buff with Time Tyrant protection effects.
     *
     * Reference: research.md (Chrono Aegis System)
     * Task: T238 [US3] Implement Chrono Aegis system
     */
    public static final RegistrySupplier<Item> CHRONO_AEGIS = ITEMS.register(
        ModItemId.CHRONO_AEGIS.id(),
        () -> new com.chronodawn.items.ChronoAegisItem(
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CHRONO_AEGIS.id())))
        )
    );

    // === Portal Items ===

    /**
     * Time Hourglass - Portal ignition item.
     * Single-use item for activating ChronoDawn portals.
     */
    public static final RegistrySupplier<Item> TIME_HOURGLASS = ITEMS.register(
        ModItemId.TIME_HOURGLASS.id(),
        () -> new TimeHourglassItem(TimeHourglassItem.createProperties())
    );

    /**
     * Portal Stabilizer - Portal utility item.
     * Single-use item for stabilizing deactivated portals.
     */
    public static final RegistrySupplier<Item> PORTAL_STABILIZER = ITEMS.register(
        ModItemId.PORTAL_STABILIZER.id(),
        () -> new PortalStabilizerItem(PortalStabilizerItem.createProperties())
    );

    /**
     * Time Compass - Structure locator compass.
     * Points to nearest key structure (Ancient Ruins, Desert Clock Tower, or Master Clock Tower).
     * Target structure stored in NBT. Obtained through Time Keeper trades.
     */
    public static final RegistrySupplier<Item> TIME_COMPASS = ITEMS.register(
        ModItemId.TIME_COMPASS.id(),
        () -> new com.chronodawn.items.TimeCompassItem(
            com.chronodawn.items.TimeCompassItem.createProperties()
        )
    );

    /**
     * Decorative Water Bucket - Structure building tool.
     * Places chronodawn:decorative_water instead of minecraft:water.
     * Used in NBT structure files to distinguish decorative water from Aquifer water.
     * Creative mode only - not obtainable in survival.
     */
    public static final RegistrySupplier<Item> DECORATIVE_WATER_BUCKET = ITEMS.register(
        ModItemId.DECORATIVE_WATER_BUCKET.id(),
        () -> new DecorativeWaterBucketItem(ModFluids.DECORATIVE_WATER.get(), new Item.Properties().stacksTo(1)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DECORATIVE_WATER_BUCKET.id()))))
    );

    /**
     * Chronicle Book - Custom guidebook item.
     * Opens the Chronicle GUI when used, replacing Patchouli dependency.
     * Granted once by the dimension_entry advancement reward, and craftable from a book and a Time Crystal.
     */
    public static final RegistrySupplier<Item> CHRONICLE_BOOK = ITEMS.register(
        ModItemId.CHRONICLE_BOOK.id(),
        () -> new ChronicleBookItem(ChronicleBookItem.createProperties())
    );

    /**
     * Faded Journal Pages - the Lost Adventurer's story, one item per page.
     * Dropped by the Lost Adventurer Memorial wayside feature.
     */
    public static final RegistrySupplier<Item> FADED_JOURNAL_PAGE_1 = registerJournalPage(ModItemId.FADED_JOURNAL_PAGE_1, 1);
    public static final RegistrySupplier<Item> FADED_JOURNAL_PAGE_2 = registerJournalPage(ModItemId.FADED_JOURNAL_PAGE_2, 2);
    public static final RegistrySupplier<Item> FADED_JOURNAL_PAGE_3 = registerJournalPage(ModItemId.FADED_JOURNAL_PAGE_3, 3);
    public static final RegistrySupplier<Item> FADED_JOURNAL_PAGE_4 = registerJournalPage(ModItemId.FADED_JOURNAL_PAGE_4, 4);
    public static final RegistrySupplier<Item> FADED_JOURNAL_PAGE_5 = registerJournalPage(ModItemId.FADED_JOURNAL_PAGE_5, 5);
    public static final RegistrySupplier<Item> FADED_JOURNAL_PAGE_6 = registerJournalPage(ModItemId.FADED_JOURNAL_PAGE_6, 6);

    /**
     * Lost Adventurer's Journal - all six pages bound together. Holding it at a memorial
     * swaps the page for a small offering.
     */
    public static final RegistrySupplier<Item> LOST_ADVENTURER_JOURNAL = ITEMS.register(
        ModItemId.LOST_ADVENTURER_JOURNAL.id(),
        () -> new LostAdventurerJournalItem(new Item.Properties()
                .stacksTo(1)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.LOST_ADVENTURER_JOURNAL.id()))))
    );

    private static RegistrySupplier<Item> registerJournalPage(ModItemId id, int page) {
        return ITEMS.register(id.id(), () -> new JournalPageItem(new Item.Properties()
                .stacksTo(16)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, id.id()))), page));
    }

    /**
     * Cairn Stones - one per hour of the day, given by a Time Cairn dial. Four of them craft
     * into a Cairn Keystone.
     */
    public static final RegistrySupplier<Item> CAIRN_STONE_DAWN = registerCairnStone(ModItemId.CAIRN_STONE_DAWN, CairnHour.DAWN);
    public static final RegistrySupplier<Item> CAIRN_STONE_NOON = registerCairnStone(ModItemId.CAIRN_STONE_NOON, CairnHour.NOON);
    public static final RegistrySupplier<Item> CAIRN_STONE_DUSK = registerCairnStone(ModItemId.CAIRN_STONE_DUSK, CairnHour.DUSK);
    public static final RegistrySupplier<Item> CAIRN_STONE_MIDNIGHT = registerCairnStone(ModItemId.CAIRN_STONE_MIDNIGHT, CairnHour.MIDNIGHT);

    /**
     * Cairn Keystone - the four hours bound in one stone. Set into a Time Cairn.
     */
    public static final RegistrySupplier<Item> CAIRN_KEYSTONE = ITEMS.register(
        ModItemId.CAIRN_KEYSTONE.id(),
        () -> new CairnKeystoneItem(new Item.Properties()
                .stacksTo(16)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CAIRN_KEYSTONE.id()))))
    );

    private static RegistrySupplier<Item> registerCairnStone(ModItemId id, CairnHour hour) {
        return ITEMS.register(id.id(), () -> new CairnStoneItem(new Item.Properties()
                .stacksTo(64)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, id.id()))), hour));
    }

    /**
     * Returns the cairn stone engraved with the given hour.
     */
    public static Item cairnStone(CairnHour hour) {
        return switch (hour) {
            case DAWN -> CAIRN_STONE_DAWN.get();
            case NOON -> CAIRN_STONE_NOON.get();
            case DUSK -> CAIRN_STONE_DUSK.get();
            case MIDNIGHT -> CAIRN_STONE_MIDNIGHT.get();
        };
    }

    // === Consumables ===

    /**
     * Fruit of Time - Food item found in ChronoDawn dimension.
     * Restores hunger and grants Haste I effect for 30 seconds.
     */
    public static final RegistrySupplier<Item> FRUIT_OF_TIME = ITEMS.register(
        ModItemId.FRUIT_OF_TIME.id(),
        () -> new FruitOfTimeItem(FruitOfTimeItem.createProperties())
    );

    /**
     * Time Fruit Pie - Crafted food item from Time Fruits and wheat.
     * Restores 8 hunger and grants Haste II effect for 30 seconds.
     */
    public static final RegistrySupplier<Item> TIME_FRUIT_PIE = ITEMS.register(
        ModItemId.TIME_FRUIT_PIE.id(),
        () -> new TimeFruitPieItem(TimeFruitPieItem.createProperties())
    );

    /**
     * Time Jam - Crafted food item from Time Fruits and sugar.
     * Restores 4 hunger and grants Speed I effect for 60 seconds.
     */
    public static final RegistrySupplier<Item> TIME_JAM = ITEMS.register(
        ModItemId.TIME_JAM.id(),
        () -> new TimeJamItem(TimeJamItem.createProperties())
    );

    /**
     * Time Wheat Seeds - Seeds for planting Time Wheat crops.
     * Can be planted on farmland to grow Time Wheat.
     */
    public static final RegistrySupplier<Item> TIME_WHEAT_SEEDS = ITEMS.register(
        ModItemId.TIME_WHEAT_SEEDS.id(),
        () -> new TimeWheatSeedsItem(TimeWheatSeedsItem.createProperties().compostable(ContextIntProviders.COMPOSTABLE_LOW))
    );

    /**
     * Time Wheat - Harvested crop item from mature Time Wheat.
     * Used for crafting Time Bread.
     */
    public static final RegistrySupplier<Item> TIME_WHEAT = ITEMS.register(
        ModItemId.TIME_WHEAT.id(),
        () -> new TimeWheatItem(TimeWheatItem.createProperties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))
    );

    /**
     * Time Bread - Basic crafted food item from Time Wheat.
     * Restores 5 hunger points.
     */
    public static final RegistrySupplier<Item> TIME_BREAD = ITEMS.register(
        ModItemId.TIME_BREAD.id(),
        () -> new TimeBreadItem(TimeBreadItem.createProperties())
    );

    /**
     * Temporal Root - Root vegetable that can be planted or eaten.
     * Restores 3 hunger points (raw).
     * Can be planted on farmland like carrots.
     */
    public static final RegistrySupplier<Item> TEMPORAL_ROOT = ITEMS.register(
        ModItemId.TEMPORAL_ROOT.id(),
        () -> new TemporalRootItem(TemporalRootItem.createProperties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))
    );

    /**
     * Baked Temporal Root - Cooked root vegetable with healing properties.
     * Restores 6 hunger points + Regeneration I for 5 seconds.
     * Crafted by smelting Temporal Root.
     */
    public static final RegistrySupplier<Item> BAKED_TEMPORAL_ROOT = ITEMS.register(
        ModItemId.BAKED_TEMPORAL_ROOT.id(),
        () -> new BakedTemporalRootItem(BakedTemporalRootItem.createProperties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH))
    );

    /**
     * Chrono Melon Slice - Basic food item from Chrono Melon.
     * Restores 2 hunger points.
     * Fast eating speed (1.6 seconds).
     */
    public static final RegistrySupplier<Item> CHRONO_MELON_SLICE = ITEMS.register(
        ModItemId.CHRONO_MELON_SLICE.id(),
        () -> new ChronoMelonSliceItem(ChronoMelonSliceItem.createProperties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))
    );

    /**
     * Chrono Melon Seeds - Seeds for planting Chrono Melon Stems.
     * Can be planted on farmland to grow Chrono Melon.
     */
    public static final RegistrySupplier<Item> CHRONO_MELON_SEEDS = ITEMS.register(
        ModItemId.CHRONO_MELON_SEEDS.id(),
        () -> new ChronoMelonSeedsItem(ChronoMelonSeedsItem.createProperties().compostable(ContextIntProviders.COMPOSTABLE_LOW))
    );

    /**
     * Chrono Melon Block Item - Full melon block item.
     * Can be placed as decoration or broken for 9 slices.
     */
    public static final RegistrySupplier<Item> CHRONO_MELON = ITEMS.register(
        ModItemId.CHRONO_MELON.id(),
        () -> new BlockItem(ModBlocks.CHRONO_MELON.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CHRONO_MELON.id()))))
    );

    /**
     * Timeless Mushroom - Edible mushroom that can be planted or eaten.
     * Restores 2 hunger points.
     * Can be planted in dark areas (light level 12 or less).
     */
    public static final RegistrySupplier<Item> TIMELESS_MUSHROOM = ITEMS.register(
        ModItemId.TIMELESS_MUSHROOM.id(),
        () -> new TimelessMushroomItem(TimelessMushroomItem.createProperties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))
    );

    /**
     * Purple Time Blossom - Decorative flower with purple time-themed appearance.
     * Can be placed as a block or in flower pots.
     */
    public static final RegistrySupplier<Item> PURPLE_TIME_BLOSSOM = ITEMS.register(
        ModItemId.PURPLE_TIME_BLOSSOM.id(),
        () -> new BlockItem(ModBlocks.PURPLE_TIME_BLOSSOM.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.PURPLE_TIME_BLOSSOM.id()))))
    );

    /**
     * Orange Time Blossom - Decorative flower with orange time-themed appearance.
     * Can be placed as a block or in flower pots.
     */
    public static final RegistrySupplier<Item> ORANGE_TIME_BLOSSOM = ITEMS.register(
        ModItemId.ORANGE_TIME_BLOSSOM.id(),
        () -> new BlockItem(ModBlocks.ORANGE_TIME_BLOSSOM.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ORANGE_TIME_BLOSSOM.id()))))
    );

    /**
     * Pink Time Blossom - Decorative flower with pink time-themed appearance.
     * Can be placed as a block or in flower pots.
     */
    public static final RegistrySupplier<Item> PINK_TIME_BLOSSOM = ITEMS.register(
        ModItemId.PINK_TIME_BLOSSOM.id(),
        () -> new BlockItem(ModBlocks.PINK_TIME_BLOSSOM.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.PINK_TIME_BLOSSOM.id()))))
    );

    /**
     * Chrono Bloom - Flower that opens and closes with the time of day.
     * Can be placed as a block or in flower pots.
     */
    public static final RegistrySupplier<Item> CHRONO_BLOOM = ITEMS.register(
        ModItemId.CHRONO_BLOOM.id(),
        () -> new BlockItem(ModBlocks.CHRONO_BLOOM.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CHRONO_BLOOM.id()))))
    );

    /**
     * Dawn Bell - Tall blue flower representing dawn/morning in the time cycle.
     * 2 blocks high, cannot be potted.
     */
    public static final RegistrySupplier<Item> DAWN_BELL = ITEMS.register(
        ModItemId.DAWN_BELL.id(),
        () -> new BlockItem(ModBlocks.DAWN_BELL.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DAWN_BELL.id()))))
    );

    /**
     * Dusk Bell - Tall red flower representing dusk/evening in the time cycle.
     * 2 blocks high, cannot be potted.
     */
    public static final RegistrySupplier<Item> DUSK_BELL = ITEMS.register(
        ModItemId.DUSK_BELL.id(),
        () -> new BlockItem(ModBlocks.DUSK_BELL.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DUSK_BELL.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_TALL_GRASS = ITEMS.register(
        ModItemId.TEMPORAL_TALL_GRASS.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_TALL_GRASS.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_TALL_GRASS.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_FERN = ITEMS.register(
        ModItemId.TEMPORAL_FERN.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_FERN.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_FERN.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_GRASS = ITEMS.register(
        ModItemId.TEMPORAL_GRASS.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_GRASS.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_GRASS.id()))))
    );

    public static final RegistrySupplier<Item> PARCHED_TEMPORAL_DIRT = ITEMS.register(
        ModItemId.PARCHED_TEMPORAL_DIRT.id(),
        () -> new BlockItem(ModBlocks.PARCHED_TEMPORAL_DIRT.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.PARCHED_TEMPORAL_DIRT.id()))))
    );

    public static final RegistrySupplier<Item> FADED_TEMPORAL_GRASS = ITEMS.register(
        ModItemId.FADED_TEMPORAL_GRASS.id(),
        () -> new BlockItem(ModBlocks.FADED_TEMPORAL_GRASS.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.FADED_TEMPORAL_GRASS.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_DEAD_BUSH = ITEMS.register(
        ModItemId.TEMPORAL_DEAD_BUSH.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_DEAD_BUSH.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_DEAD_BUSH.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_KELP = ITEMS.register(
        ModItemId.TEMPORAL_KELP.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_KELP.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_KELP.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_SEAGRASS = ITEMS.register(
        ModItemId.TEMPORAL_SEAGRASS.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_SEAGRASS.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_SEAGRASS.id()))))
    );

    public static final RegistrySupplier<Item> TALL_TEMPORAL_SEAGRASS = ITEMS.register(
        ModItemId.TALL_TEMPORAL_SEAGRASS.id(),
        () -> new BlockItem(ModBlocks.TALL_TEMPORAL_SEAGRASS.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TALL_TEMPORAL_SEAGRASS.id()))))
    );

    public static final RegistrySupplier<Item> LUMEN_POLYP = ITEMS.register(
        ModItemId.LUMEN_POLYP.id(),
        () -> new BlockItem(ModBlocks.LUMEN_POLYP.get(), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.LUMEN_POLYP.id()))))
    );

    public static final RegistrySupplier<Item> DAWN_CHRONO_CORAL = ITEMS.register(
        ModItemId.DAWN_CHRONO_CORAL.id(),
        () -> new BlockItem(ModBlocks.DAWN_CHRONO_CORAL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DAWN_CHRONO_CORAL.id()))))
    );

    public static final RegistrySupplier<Item> DUSK_CHRONO_CORAL = ITEMS.register(
        ModItemId.DUSK_CHRONO_CORAL.id(),
        () -> new BlockItem(ModBlocks.DUSK_CHRONO_CORAL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DUSK_CHRONO_CORAL.id()))))
    );

    public static final RegistrySupplier<Item> TWILIGHT_CHRONO_CORAL = ITEMS.register(
        ModItemId.TWILIGHT_CHRONO_CORAL.id(),
        () -> new BlockItem(ModBlocks.TWILIGHT_CHRONO_CORAL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TWILIGHT_CHRONO_CORAL.id()))))
    );

    public static final RegistrySupplier<Item> ETERNAL_CHRONO_CORAL = ITEMS.register(
        ModItemId.ETERNAL_CHRONO_CORAL.id(),
        () -> new BlockItem(ModBlocks.ETERNAL_CHRONO_CORAL.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ETERNAL_CHRONO_CORAL.id()))))
    );

    /**
     * Dried Temporal Kelp - Smoked product of Temporal Kelp.
     * Nutrition: 1, Saturation: 0.6, eat duration 0.865s (full parity with vanilla dried_kelp).
     */
    public static final RegistrySupplier<Item> DRIED_TEMPORAL_KELP = ITEMS.register(
        ModItemId.DRIED_TEMPORAL_KELP.id(),
        () -> new Item(new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
                .food(new FoodProperties.Builder()
                    .nutrition(1)
                    .saturationModifier(0.6f)
                    .build())
                .component(DataComponents.CONSUMABLE,
                    Consumable.builder()
                        .consumeSeconds(0.865f)
                        .build())
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DRIED_TEMPORAL_KELP.id()))))
    );

    // === Lighting Items ===

    public static final RegistrySupplier<Item> PURPLE_TIME_TORCH = ITEMS.register(
        ModItemId.PURPLE_TIME_TORCH.id(),
        () -> new TimeTorchItem(ModBlocks.PURPLE_TIME_TORCH.get(), ModBlocks.WALL_PURPLE_TIME_TORCH,
            new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.PURPLE_TIME_TORCH.id()))))
    );

    public static final RegistrySupplier<Item> ORANGE_TIME_TORCH = ITEMS.register(
        ModItemId.ORANGE_TIME_TORCH.id(),
        () -> new TimeTorchItem(ModBlocks.ORANGE_TIME_TORCH.get(), ModBlocks.WALL_ORANGE_TIME_TORCH,
            new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ORANGE_TIME_TORCH.id()))))
    );

    public static final RegistrySupplier<Item> PINK_TIME_TORCH = ITEMS.register(
        ModItemId.PINK_TIME_TORCH.id(),
        () -> new TimeTorchItem(ModBlocks.PINK_TIME_TORCH.get(), ModBlocks.WALL_PINK_TIME_TORCH,
            new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.PINK_TIME_TORCH.id()))))
    );

    public static final RegistrySupplier<Item> TEMPORAL_LANTERN = ITEMS.register(
        ModItemId.TEMPORAL_LANTERN.id(),
        () -> new BlockItem(ModBlocks.TEMPORAL_LANTERN.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_LANTERN.id()))))
    );

    public static final RegistrySupplier<Item> DAWN_LANTERN = ITEMS.register(
        ModItemId.DAWN_LANTERN.id(),
        () -> new BlockItem(ModBlocks.DAWN_LANTERN.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DAWN_LANTERN.id()))))
    );

    public static final RegistrySupplier<Item> DUSK_LANTERN = ITEMS.register(
        ModItemId.DUSK_LANTERN.id(),
        () -> new BlockItem(ModBlocks.DUSK_LANTERN.get(), new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.DUSK_LANTERN.id()))))
    );

    /**
     * Temporal Root Stew - Hearty stew combining Baked Temporal Root and Timeless Mushroom.
     * Restores 8 hunger points with Regeneration II for 10 seconds.
     * Recipe: 1x Baked Temporal Root + 1x Timeless Mushroom + 1x Bowl
     */
    public static final RegistrySupplier<Item> TEMPORAL_ROOT_STEW = ITEMS.register(
        ModItemId.TEMPORAL_ROOT_STEW.id(),
        () -> new TemporalRootStewItem(TemporalRootStewItem.createProperties())
    );

    /**
     * Glistening Chrono Melon - Premium melon slice infused with gold.
     * Restores 2 hunger points with high saturation and Absorption I for 30 seconds.
     * Recipe: 1x Chrono Melon Slice + 8x Gold Nuggets
     */
    public static final RegistrySupplier<Item> GLISTENING_CHRONO_MELON = ITEMS.register(
        ModItemId.GLISTENING_CHRONO_MELON.id(),
        () -> new GlisteningChronoMelonItem(GlisteningChronoMelonItem.createProperties())
    );

    /**
     * Chrono Melon Juice - Drinkable beverage providing Speed effect.
     * Restores 4 hunger points with Speed I for 60 seconds.
     * Recipe: 4x Chrono Melon Slices + 1x Glass Bottle
     */
    public static final RegistrySupplier<Item> CHRONO_MELON_JUICE = ITEMS.register(
        ModItemId.CHRONO_MELON_JUICE.id(),
        () -> new ChronoMelonJuiceItem(ChronoMelonJuiceItem.createProperties())
    );

    /**
     * Timeless Mushroom Soup - Simple mushroom soup with Night Vision effect.
     * Restores 6 hunger points with Night Vision for 60 seconds.
     * Recipe: 2x Timeless Mushrooms + 1x Bowl
     */
    public static final RegistrySupplier<Item> TIMELESS_MUSHROOM_SOUP = ITEMS.register(
        ModItemId.TIMELESS_MUSHROOM_SOUP.id(),
        () -> new TimelessMushroomSoupItem(TimelessMushroomSoupItem.createProperties())
    );

    /**
     * Enhanced Time Bread - Improved Time Bread fortified with Temporal Root.
     * Restores 7 hunger points with Saturation I for 5 seconds.
     * Recipe: 3x Time Wheat + 1x Temporal Root
     */
    public static final RegistrySupplier<Item> ENHANCED_TIME_BREAD = ITEMS.register(
        ModItemId.ENHANCED_TIME_BREAD.id(),
        () -> new EnhancedTimeBreadItem(EnhancedTimeBreadItem.createProperties())
    );

    /**
     * Time Wheat Cookie - Simple cookie made from Time Wheat and cocoa beans.
     * Restores 2 hunger points. Fast-eating snack.
     * Recipe: 2x Time Wheat + 1x Cocoa Beans
     */
    public static final RegistrySupplier<Item> TIME_WHEAT_COOKIE = ITEMS.register(
        ModItemId.TIME_WHEAT_COOKIE.id(),
        () -> new TimeWheatCookieItem(TimeWheatCookieItem.createProperties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH))
    );

    /**
     * Clockwork Cookie - Time-themed cookie that winds up Resistance I.
     * Restores 2 hunger points; each cookie adds 30s of Resistance I (up to 3 minutes).
     * Recipe: 2x Time Wheat + 1x Time Jam + 1x Clockwork Block (mold, not consumed) → 4x Clockwork Cookie
     */
    public static final RegistrySupplier<Item> CLOCKWORK_COOKIE = ITEMS.register(
        ModItemId.CLOCKWORK_COOKIE.id(),
        () -> new ClockworkCookieItem(ClockworkCookieItem.createProperties())
    );

    /**
     * Golden Time Wheat - Time Wheat infused with gold, providing powerful effects.
     * Restores 4 hunger points with Regeneration II (10s) and Absorption II (2min).
     * Recipe: 1x Time Wheat + 8x Gold Ingots
     */
    public static final RegistrySupplier<Item> GOLDEN_TIME_WHEAT = ITEMS.register(
        ModItemId.GOLDEN_TIME_WHEAT.id(),
        () -> new GoldenTimeWheatItem(GoldenTimeWheatItem.createProperties())
    );

    // === Equipment - Weapons ===

    /**
     * Clockstone Sword - Tier 1 time-themed weapon.
     * Basic tier weapon, slightly better than iron but below diamond.
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_SWORD = ITEMS.register(
        ModItemId.CLOCKSTONE_SWORD.id(),
        () -> new ClockstoneSwordItem(ClockstoneSwordItem.createProperties())
    );

    // === Equipment - Tools ===

    /**
     * Clockstone Pickaxe - Tier 1 time-themed mining tool.
     * Basic tier tool, slightly better than iron but below diamond.
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_PICKAXE = ITEMS.register(
        ModItemId.CLOCKSTONE_PICKAXE.id(),
        () -> new ClockstonePickaxeItem(ClockstonePickaxeItem.createProperties())
    );

    /**
     * Clockstone Axe - Tier 1 time-themed woodcutting tool.
     * Basic tier tool, slightly better than iron but below diamond.
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_AXE = ITEMS.register(
        ModItemId.CLOCKSTONE_AXE.id(),
        () -> new ClockstoneAxeItem(ClockstoneAxeItem.createProperties())
    );

    /**
     * Clockstone Shovel - Tier 1 time-themed digging tool.
     * Basic tier tool, slightly better than iron but below diamond.
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_SHOVEL = ITEMS.register(
        ModItemId.CLOCKSTONE_SHOVEL.id(),
        () -> new ClockstoneShovelItem(ClockstoneShovelItem.createProperties())
    );

    /**
     * Clockstone Hoe - Tier 1 time-themed farming tool.
     * Basic tier tool, slightly better than iron but below diamond.
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_HOE = ITEMS.register(
        ModItemId.CLOCKSTONE_HOE.id(),
        () -> new ClockstoneHoeItem(ClockstoneHoeItem.createProperties())
    );

    // === Equipment - Armor ===

    /**
     * Clockstone Helmet - Tier 1 time-themed helmet.
     * Defense: 2, Durability: 220
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_HELMET = ITEMS.register(
        ModItemId.CLOCKSTONE_HELMET.id(),
        () -> new ClockstoneArmorItem(ClockstoneArmorItem.createProperties(ArmorType.HELMET)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKSTONE_HELMET.id()))))
    );

    /**
     * Clockstone Chestplate - Tier 1 time-themed chestplate.
     * Defense: 6, Durability: 320
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_CHESTPLATE = ITEMS.register(
        ModItemId.CLOCKSTONE_CHESTPLATE.id(),
        () -> new ClockstoneArmorItem(ClockstoneArmorItem.createProperties(ArmorType.CHESTPLATE)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKSTONE_CHESTPLATE.id()))))
    );

    /**
     * Clockstone Leggings - Tier 1 time-themed leggings.
     * Defense: 5, Durability: 300
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_LEGGINGS = ITEMS.register(
        ModItemId.CLOCKSTONE_LEGGINGS.id(),
        () -> new ClockstoneArmorItem(ClockstoneArmorItem.createProperties(ArmorType.LEGGINGS)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKSTONE_LEGGINGS.id()))))
    );

    /**
     * Clockstone Boots - Tier 1 time-themed boots.
     * Defense: 2, Durability: 260
     */
    public static final RegistrySupplier<Item> CLOCKSTONE_BOOTS = ITEMS.register(
        ModItemId.CLOCKSTONE_BOOTS.id(),
        () -> new ClockstoneArmorItem(ClockstoneArmorItem.createProperties(ArmorType.BOOTS)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKSTONE_BOOTS.id()))))
    );

    // === Tier 2 Equipment - Weapons ===

    /**
     * Enhanced Clockstone Sword - Tier 2 time-themed weapon with freeze effect.
     * Advanced tier weapon comparable to diamond, with 25% chance to freeze enemy on hit.
     */
    public static final RegistrySupplier<Item> ENHANCED_CLOCKSTONE_SWORD = ITEMS.register(
        ModItemId.ENHANCED_CLOCKSTONE_SWORD.id(),
        () -> new EnhancedClockstoneSwordItem(EnhancedClockstoneSwordItem.createProperties())
    );

    /**
     * Entropy Crystal Sword - Iron-tier specialized weapon with Entropy DoT effect.
     * Iron-tier damage but applies Entropy (1 dmg/sec for 5s) on every hit.
     */
    public static final RegistrySupplier<Item> ENTROPY_CRYSTAL_SWORD = ITEMS.register(
        ModItemId.ENTROPY_CRYSTAL_SWORD.id(),
        () -> new EntropyCrystalSwordItem(EntropyCrystalSwordItem.createProperties())
    );

    // === Tier 2 Equipment - Tools ===

    /**
     * Enhanced Clockstone Pickaxe - Tier 2 time-themed mining tool.
     * Advanced tier tool comparable to diamond, with faster mining speed.
     */
    public static final RegistrySupplier<Item> ENHANCED_CLOCKSTONE_PICKAXE = ITEMS.register(
        ModItemId.ENHANCED_CLOCKSTONE_PICKAXE.id(),
        () -> new EnhancedClockstonePickaxeItem(EnhancedClockstonePickaxeItem.createProperties())
    );

    /**
     * Enhanced Clockstone Axe - Tier 2 time-themed woodcutting tool.
     * Advanced tier tool comparable to diamond, with faster mining speed.
     */
    public static final RegistrySupplier<Item> ENHANCED_CLOCKSTONE_AXE = ITEMS.register(
        ModItemId.ENHANCED_CLOCKSTONE_AXE.id(),
        () -> new EnhancedClockstoneAxeItem(EnhancedClockstoneAxeItem.createProperties())
    );

    /**
     * Enhanced Clockstone Shovel - Tier 2 time-themed digging tool.
     * Advanced tier tool comparable to diamond, with faster mining speed.
     */
    public static final RegistrySupplier<Item> ENHANCED_CLOCKSTONE_SHOVEL = ITEMS.register(
        ModItemId.ENHANCED_CLOCKSTONE_SHOVEL.id(),
        () -> new EnhancedClockstoneShovelItem(EnhancedClockstoneShovelItem.createProperties())
    );

    /**
     * Enhanced Clockstone Hoe - Tier 2 time-themed farming tool.
     * Advanced tier tool comparable to diamond, with faster tilling speed.
     */
    public static final RegistrySupplier<Item> ENHANCED_CLOCKSTONE_HOE = ITEMS.register(
        ModItemId.ENHANCED_CLOCKSTONE_HOE.id(),
        () -> new EnhancedClockstoneHoeItem(EnhancedClockstoneHoeItem.createProperties())
    );

    // === Ultimate Weapons ===

    /**
     * Chronoblade - Ultimate time-manipulating weapon.
     * Crafted from fragments of defeated Time Tyrant.
     * 25% chance to skip enemy's next attack AI on hit.
     */
    public static final RegistrySupplier<Item> CHRONOBLADE = ITEMS.register(
        ModItemId.CHRONOBLADE.id(),
        () -> new ChronobladeItem(ChronobladeItem.createProperties())
    );

    // === Ultimate Armor ===

    /**
     * Time Tyrant's Mail - Ultimate chestplate with rollback effect.
     * 20% chance to rollback to previous state when receiving lethal damage.
     */
    public static final RegistrySupplier<Item> TIME_TYRANT_MAIL = ITEMS.register(
        ModItemId.TIME_TYRANT_MAIL.id(),
        () -> new TimeTyrantMailItem(TimeTyrantMailItem.createProperties())
    );

    /**
     * Echoing Time Boots - Ultimate boots with decoy summoning.
     * Summons decoy entity when sprinting (15s cooldown).
     */
    public static final RegistrySupplier<Item> ECHOING_TIME_BOOTS = ITEMS.register(
        ModItemId.ECHOING_TIME_BOOTS.id(),
        () -> new EchoingTimeBootsItem(EchoingTimeBootsItem.createProperties())
    );

    // === Ultimate Utilities ===

    /**
     * Unstable Pocket Watch - Speed effect swapping utility.
     * Swaps speed effects between player and nearby mobs (30s cooldown).
     */
    public static final RegistrySupplier<Item> UNSTABLE_POCKET_WATCH = ITEMS.register(
        ModItemId.UNSTABLE_POCKET_WATCH.id(),
        () -> new UnstablePocketWatchItem(UnstablePocketWatchItem.createProperties())
    );

    // === Tier 2 Equipment - Armor ===

    /**
     * Enhanced Clockstone Helmet - Tier 2 time-themed helmet.
     * Defense: 3, Durability: 308
     * Full set shortens Slowness, Weakness, and Mining Fatigue by 50%.
     */
    public static final RegistrySupplier<Item> ENHANCED_CLOCKSTONE_HELMET = ITEMS.register(
        ModItemId.ENHANCED_CLOCKSTONE_HELMET.id(),
        () -> new EnhancedClockstoneArmorItem(EnhancedClockstoneArmorItem.createProperties(ArmorType.HELMET)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ENHANCED_CLOCKSTONE_HELMET.id()))))
    );

    /**
     * Enhanced Clockstone Chestplate - Tier 2 time-themed chestplate.
     * Defense: 7, Durability: 448
     * Full set shortens Slowness, Weakness, and Mining Fatigue by 50%.
     */
    public static final RegistrySupplier<Item> ENHANCED_CLOCKSTONE_CHESTPLATE = ITEMS.register(
        ModItemId.ENHANCED_CLOCKSTONE_CHESTPLATE.id(),
        () -> new EnhancedClockstoneArmorItem(EnhancedClockstoneArmorItem.createProperties(ArmorType.CHESTPLATE)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ENHANCED_CLOCKSTONE_CHESTPLATE.id()))))
    );

    /**
     * Enhanced Clockstone Leggings - Tier 2 time-themed leggings.
     * Defense: 6, Durability: 420
     * Full set shortens Slowness, Weakness, and Mining Fatigue by 50%.
     */
    public static final RegistrySupplier<Item> ENHANCED_CLOCKSTONE_LEGGINGS = ITEMS.register(
        ModItemId.ENHANCED_CLOCKSTONE_LEGGINGS.id(),
        () -> new EnhancedClockstoneArmorItem(EnhancedClockstoneArmorItem.createProperties(ArmorType.LEGGINGS)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ENHANCED_CLOCKSTONE_LEGGINGS.id()))))
    );

    /**
     * Enhanced Clockstone Boots - Tier 2 time-themed boots.
     * Defense: 3, Durability: 364
     * Full set shortens Slowness, Weakness, and Mining Fatigue by 50%.
     */
    public static final RegistrySupplier<Item> ENHANCED_CLOCKSTONE_BOOTS = ITEMS.register(
        ModItemId.ENHANCED_CLOCKSTONE_BOOTS.id(),
        () -> new EnhancedClockstoneArmorItem(EnhancedClockstoneArmorItem.createProperties(ArmorType.BOOTS)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ENHANCED_CLOCKSTONE_BOOTS.id()))))
    );

    /**
     * Temporal Amber Helmet - Diamond-comparable helmet crafted from Raw Temporal Amber.
     * Defense: 3, Durability: 385
     * Crafted from Temporal Amber Dust.
     */
    public static final RegistrySupplier<Item> TEMPORAL_AMBER_HELMET = ITEMS.register(
        ModItemId.TEMPORAL_AMBER_HELMET.id(),
        () -> new TemporalAmberArmorItem(TemporalAmberArmorItem.createProperties(ArmorType.HELMET)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_AMBER_HELMET.id()))))
    );

    /**
     * Temporal Amber Chestplate - Diamond-comparable chestplate crafted from Raw Temporal Amber.
     * Defense: 7, Durability: 560
     * Crafted from Temporal Amber Dust.
     */
    public static final RegistrySupplier<Item> TEMPORAL_AMBER_CHESTPLATE = ITEMS.register(
        ModItemId.TEMPORAL_AMBER_CHESTPLATE.id(),
        () -> new TemporalAmberArmorItem(TemporalAmberArmorItem.createProperties(ArmorType.CHESTPLATE)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_AMBER_CHESTPLATE.id()))))
    );

    /**
     * Temporal Amber Leggings - Diamond-comparable leggings crafted from Raw Temporal Amber.
     * Defense: 6, Durability: 525
     * Crafted from Temporal Amber Dust.
     */
    public static final RegistrySupplier<Item> TEMPORAL_AMBER_LEGGINGS = ITEMS.register(
        ModItemId.TEMPORAL_AMBER_LEGGINGS.id(),
        () -> new TemporalAmberArmorItem(TemporalAmberArmorItem.createProperties(ArmorType.LEGGINGS)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_AMBER_LEGGINGS.id()))))
    );

    /**
     * Temporal Amber Boots - Diamond-comparable boots crafted from Raw Temporal Amber.
     * Defense: 3, Durability: 455
     * Crafted from Temporal Amber Dust.
     */
    public static final RegistrySupplier<Item> TEMPORAL_AMBER_BOOTS = ITEMS.register(
        ModItemId.TEMPORAL_AMBER_BOOTS.id(),
        () -> new TemporalAmberArmorItem(TemporalAmberArmorItem.createProperties(ArmorType.BOOTS)
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_AMBER_BOOTS.id()))))
    );

    // ========== Shields ==========

    /**
     * ChronoDawn shield BLOCKS_ATTACKS configuration.
     *
     * <p>All values mirror the vanilla shield ({@code net.minecraft.world.item.Items#SHIELD}
     * in MC 1.21.11) except for {@code block_delay_seconds}, which is sourced from
     * {@link ChronoShieldTier#blockDelaySeconds}. This implements Effect #1
     * (3-tick raise = 0.15s vs vanilla 5-tick / 0.25s) via the DataComponent itself,
     * so no Mixin is required on 1.21.5+.
     */
    // 26.1.2: BlocksAttacks#bypassedBy is now a HolderSet<DamageType> instead of a
    // TagKey<DamageType>. DamageType is a dynamic (datapack-driven) registry, so it isn't
    // available yet when Items are being registered; we resolve the tag lazily via
    // Item.Properties#delayedComponent(), which supplies a HolderLookup.Provider once
    // registries are actually loaded.
    private static BlocksAttacks chronoShieldBlocksAttacks(ChronoShieldTier tier, HolderLookup.Provider provider) {
        return new BlocksAttacks(
            tier.blockDelaySeconds,
            1.0F,
            List.of(new BlocksAttacks.DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
            new BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
            Optional.of(provider.lookupOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
            Optional.of(SoundEvents.SHIELD_BLOCK),
            Optional.of(SoundEvents.SHIELD_BREAK)
        );
    }

    public static final RegistrySupplier<Item> CLOCKSTONE_SHIELD = ITEMS.register(
        ModItemId.CLOCKSTONE_SHIELD.id(),
        () -> new com.chronodawn.items.ClockstoneShieldItem(
            new Item.Properties()
                .delayedComponent(DataComponents.BLOCKS_ATTACKS, provider -> chronoShieldBlocksAttacks(ChronoShieldTier.T1, provider))
                .component(DataComponents.EQUIPPABLE,
                    Equippable.builder(EquipmentSlot.OFFHAND).setSwappable(false).build())
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKSTONE_SHIELD.id())))
        )
    );

    public static final RegistrySupplier<Item> ENHANCED_CLOCKSTONE_SHIELD = ITEMS.register(
        ModItemId.ENHANCED_CLOCKSTONE_SHIELD.id(),
        () -> new com.chronodawn.items.EnhancedClockstoneShieldItem(
            new Item.Properties()
                .delayedComponent(DataComponents.BLOCKS_ATTACKS, provider -> chronoShieldBlocksAttacks(ChronoShieldTier.T2, provider))
                .component(DataComponents.EQUIPPABLE,
                    Equippable.builder(EquipmentSlot.OFFHAND).setSwappable(false).build())
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ENHANCED_CLOCKSTONE_SHIELD.id())))
        )
    );

    public static final RegistrySupplier<Item> ENTROPY_CRYSTAL_SHIELD = ITEMS.register(
        ModItemId.ENTROPY_CRYSTAL_SHIELD.id(),
        () -> new com.chronodawn.items.EntropyCrystalShieldItem(
            new Item.Properties()
                .delayedComponent(DataComponents.BLOCKS_ATTACKS, provider -> chronoShieldBlocksAttacks(ChronoShieldTier.T3, provider))
                .component(DataComponents.EQUIPPABLE,
                    Equippable.builder(EquipmentSlot.OFFHAND).setSwappable(false).build())
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ENTROPY_CRYSTAL_SHIELD.id())))
        )
    );

    // === Tools ===

    /**
     * Time Clock - Utility item for cancelling mob attack AI.
     * When used, forcibly cancels the next attack AI routine of all mobs within 8 blocks.
     * Cooldown: 10 seconds.
     */
    public static final RegistrySupplier<Item> TIME_CLOCK = ITEMS.register(
        ModItemId.TIME_CLOCK.id(),
        () -> new TimeClockItem(TimeClockItem.createProperties())
    );

    /**
     * Spatially Linked Pickaxe - Time manipulation mining tool.
     * Diamond-equivalent pickaxe with 33% chance to double drops on block break.
     */
    public static final RegistrySupplier<Item> SPATIALLY_LINKED_PICKAXE = ITEMS.register(
        ModItemId.SPATIALLY_LINKED_PICKAXE.id(),
        () -> new SpatiallyLinkedPickaxeItem(SpatiallyLinkedPickaxeItem.createProperties())
    );

    // === Combat Items ===

    /**
     * Time Arrow - Special arrow for fighting Time Tyrant.
     * When hitting Time Tyrant, applies Slowness III, Weakness II, and Glowing effects.
     * Crafted from: Clockstone (top) + Fruit of Time (center) + Arrow (bottom) → 4x Time Arrow
     */
    public static final RegistrySupplier<Item> TIME_ARROW = ITEMS.register(
        ModItemId.TIME_ARROW.id(),
        () -> new TimeArrowItem(TimeArrowItem.createProperties())
    );

    // === Key Items ===

    /**
     * Key to Master Clock - Key item for accessing Master Clock depths.
     * Obtained from defeating Time Guardian (mini-boss).
     * Used to open the door at Master Clock entrance.
     */
    public static final RegistrySupplier<Item> KEY_TO_MASTER_CLOCK = ITEMS.register(
        ModItemId.KEY_TO_MASTER_CLOCK.id(),
        () -> new KeyToMasterClockItem(KeyToMasterClockItem.createProperties())
    );

    /**
     * Ancient Gear - Quest item for progressive unlock in Master Clock dungeon.
     * Obtained from chests in Master Clock dungeon rooms.
     * Players must collect 3 Ancient Gears to unlock the boss room.
     */
    public static final RegistrySupplier<Item> ANCIENT_GEAR = ITEMS.register(
        ModItemId.ANCIENT_GEAR.id(),
        () -> new AncientGearItem(AncientGearItem.createProperties())
    );

    /**
     * Clockwork Mechanism - Crafting material.
     * Crafted from 4 Ancient Gears, 1 Enhanced Clockstone and 4 Time Crystals.
     * Replaces Fragments of Stasis Core in the alternative ultimate artifact recipes.
     */
    public static final RegistrySupplier<Item> CLOCKWORK_MECHANISM = ITEMS.register(
        ModItemId.CLOCKWORK_MECHANISM.id(),
        () -> new Item(new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKWORK_MECHANISM.id()))))
    );

    // === Spawn Eggs ===

    /**
     * Temporal Wraith Spawn Egg - For creative mode and debugging.
     * Primary color: Dark purple (0x4B0082) - Indigo (background)
     * Secondary color: Light cyan (0xADD8E6) - Light blue (spots)
     */
    public static final RegistrySupplier<Item> TEMPORAL_WRAITH_SPAWN_EGG = ITEMS.register(
        ModItemId.TEMPORAL_WRAITH_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.TEMPORAL_WRAITH,
            0x4B0082, // Background: Dark purple (indigo)
            0xADD8E6, // Spots: Light cyan
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_WRAITH_SPAWN_EGG.id())))
        )
    );

    /**
     * Clockwork Sentinel Spawn Egg - For creative mode and debugging.
     * Primary color: Royal blue (0x4169E1) - Background
     * Secondary color: Gold (0xFFD700) - Spots
     */
    public static final RegistrySupplier<Item> CLOCKWORK_SENTINEL_SPAWN_EGG = ITEMS.register(
        ModItemId.CLOCKWORK_SENTINEL_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.CLOCKWORK_SENTINEL,
            0x4169E1, // Background: Royal blue
            0xFFD700, // Spots: Gold
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKWORK_SENTINEL_SPAWN_EGG.id())))
        )
    );

    /**
     * Time Keeper Spawn Egg - For creative mode and debugging.
     * Primary color: Dark slate blue (0x483D8B) - Background
     * Secondary color: White (0xF5F5F5) - Spots
     */
    public static final RegistrySupplier<Item> TIME_KEEPER_SPAWN_EGG = ITEMS.register(
        ModItemId.TIME_KEEPER_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.TIME_KEEPER,
            0x483D8B, // Background: Dark slate blue
            0xF5F5F5, // Spots: Off-white
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_KEEPER_SPAWN_EGG.id())))
        )
    );

    // === Boss Spawn Eggs (Command-only, not in creative tab) ===

    /**
     * Time Guardian Spawn Egg - For debugging and testing only (command-only).
     * Primary color: Gold (0xFFD700) - Background
     * Secondary color: Royal blue (0x4169E1) - Spots
     * NOT displayed in creative tab (following vanilla behavior for Ender Dragon and Wither)
     */
    public static final RegistrySupplier<Item> TIME_GUARDIAN_SPAWN_EGG = ITEMS.register(
        ModItemId.TIME_GUARDIAN_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.TIME_GUARDIAN,
            0xFFD700, // Background: Gold
            0x4169E1, // Spots: Royal blue
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_GUARDIAN_SPAWN_EGG.id())))
        )
    );

    /**
     * Time Tyrant Spawn Egg - For debugging and testing only (command-only).
     * Primary color: Dark red (0x8B0000) - Background
     * Secondary color: Gold (0xFFD700) - Spots
     * NOT displayed in creative tab (following vanilla behavior for Ender Dragon and Wither)
     */
    public static final RegistrySupplier<Item> TIME_TYRANT_SPAWN_EGG = ITEMS.register(
        ModItemId.TIME_TYRANT_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.TIME_TYRANT,
            0x8B0000, // Background: Dark red
            0xFFD700, // Spots: Gold
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIME_TYRANT_SPAWN_EGG.id())))
        )
    );

    /**
     * Chronos Warden Spawn Egg - For debugging and testing only (command-only).
     * Primary color: Dark slate gray (0x2F4F4F) - Background
     * Secondary color: Dark turquoise (0x00CED1) - Spots
     * NOT displayed in creative tab (following vanilla behavior for Ender Dragon and Wither)
     */
    public static final RegistrySupplier<Item> CHRONOS_WARDEN_SPAWN_EGG = ITEMS.register(
        ModItemId.CHRONOS_WARDEN_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.CHRONOS_WARDEN,
            0x2F4F4F, // Background: Dark slate gray
            0x00CED1, // Spots: Dark turquoise
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CHRONOS_WARDEN_SPAWN_EGG.id())))
        )
    );

    /**
     * Clockwork Colossus Spawn Egg - For debugging and testing only (command-only).
     * Primary color: Slate gray (0x708090) - Background
     * Secondary color: Dark orange (0xFF8C00) - Spots
     * NOT displayed in creative tab (following vanilla behavior for Ender Dragon and Wither)
     */
    public static final RegistrySupplier<Item> CLOCKWORK_COLOSSUS_SPAWN_EGG = ITEMS.register(
        ModItemId.CLOCKWORK_COLOSSUS_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.CLOCKWORK_COLOSSUS,
            0x708090, // Background: Slate gray
            0xFF8C00, // Spots: Dark orange
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CLOCKWORK_COLOSSUS_SPAWN_EGG.id())))
        )
    );

    /**
     * Entropy Keeper Spawn Egg - For debugging and testing only (command-only).
     * Primary color: Midnight blue (0x191970) - Background
     * Secondary color: Medium purple (0x9370DB) - Spots
     * NOT displayed in creative tab (following vanilla behavior for Ender Dragon and Wither)
     */
    public static final RegistrySupplier<Item> ENTROPY_KEEPER_SPAWN_EGG = ITEMS.register(
        ModItemId.ENTROPY_KEEPER_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.ENTROPY_KEEPER,
            0x191970, // Background: Midnight blue
            0x9370DB, // Spots: Medium purple
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.ENTROPY_KEEPER_SPAWN_EGG.id())))
        )
    );

    /**
     * Temporal Phantom Spawn Egg - For debugging and testing only (command-only).
     * Primary color: Dark gray (0x2F2F2F) - Background
     * Secondary color: Light gray (0xE0E0E0) - Spots
     * NOT displayed in creative tab (following vanilla behavior for Ender Dragon and Wither)
     */
    public static final RegistrySupplier<Item> TEMPORAL_PHANTOM_SPAWN_EGG = ITEMS.register(
        ModItemId.TEMPORAL_PHANTOM_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.TEMPORAL_PHANTOM,
            0x2F2F2F, // Background: Dark gray
            0xE0E0E0, // Spots: Light gray
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_PHANTOM_SPAWN_EGG.id())))
        )
    );

    /**
     * Floq Spawn Egg - For creative mode and debugging.
     * Primary color: Teal (0x008080) - Background
     * Secondary color: Light green (0x90EE90) - Spots
     */
    public static final RegistrySupplier<Item> FLOQ_SPAWN_EGG = ITEMS.register(
        ModItemId.FLOQ_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.FLOQ,
            0x008080, // Background: Teal
            0x90EE90, // Spots: Light green
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.FLOQ_SPAWN_EGG.id())))
        )
    );

    public static final RegistrySupplier<Item> EPOCH_HUSK_SPAWN_EGG = ITEMS.register(
        ModItemId.EPOCH_HUSK_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.EPOCH_HUSK,
            0xC9B78A, // Background: Sandy tan
            0x8B7355, // Spots: Dark brown
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.EPOCH_HUSK_SPAWN_EGG.id())))
        )
    );

    public static final RegistrySupplier<Item> FORGOTTEN_MINUTE_SPAWN_EGG = ITEMS.register(
        ModItemId.FORGOTTEN_MINUTE_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.FORGOTTEN_MINUTE,
            0xA0A0D0, // Background: Pale purple
            0x6060A0, // Spots: Dark purple
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.FORGOTTEN_MINUTE_SPAWN_EGG.id())))
        )
    );

    public static final RegistrySupplier<Item> CHRONAL_LEECH_SPAWN_EGG = ITEMS.register(
        ModItemId.CHRONAL_LEECH_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.CHRONAL_LEECH,
            0x4A3A3A, // Background: Dark gray-brown
            0x8B0000, // Spots: Dark red
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CHRONAL_LEECH_SPAWN_EGG.id())))
        )
    );

    public static final RegistrySupplier<Item> MOMENT_CREEPER_SPAWN_EGG = ITEMS.register(
        ModItemId.MOMENT_CREEPER_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.MOMENT_CREEPER,
            0x0DA70B, // Background: Creeper green
            0x000000, // Spots: Black
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.MOMENT_CREEPER_SPAWN_EGG.id())))
        )
    );

    // === GlideFish Items ===

    /**
     * Chrono Bovine Meat - Food item dropped by Chrono Bovine.
     * Nutrition: 3, Saturation: 0.3 (equivalent to beef).
     */
    public static final RegistrySupplier<Item> CHRONO_BOVINE_MEAT = ITEMS.register(
        ModItemId.CHRONO_BOVINE_MEAT.id(),
        () -> new Item(new Item.Properties()
                .food(new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(3)
                    .saturationModifier(0.3f)
                    .build())
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CHRONO_BOVINE_MEAT.id()))))
    );

    /**
     * Cooked Chrono Bovine Meat - Cooked version of Chrono Bovine Meat.
     * Nutrition: 8, Saturation: 0.8 (equivalent to steak).
     */
    public static final RegistrySupplier<Item> COOKED_CHRONO_BOVINE_MEAT = ITEMS.register(
        ModItemId.COOKED_CHRONO_BOVINE_MEAT.id(),
        () -> new Item(new Item.Properties()
                .food(new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(8)
                    .saturationModifier(0.8f)
                    .build())
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.COOKED_CHRONO_BOVINE_MEAT.id()))))
    );

    /**
     * Glide Fish - Food item dropped by GlideFish.
     * Restores 2 hunger points (raw fish equivalent).
     */
    public static final RegistrySupplier<Item> GLIDE_FISH = ITEMS.register(
        ModItemId.GLIDE_FISH.id(),
        () -> new Item(new Item.Properties()
                .food(new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(2)
                    .saturationModifier(0.1f)
                    .build())
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.GLIDE_FISH.id()))))
    );

    /**
     * Cooked Glide Fish - Cooked version of Glide Fish.
     * Nutrition: 5, Saturation: 0.6 (equivalent to cooked cod).
     */
    public static final RegistrySupplier<Item> COOKED_GLIDE_FISH = ITEMS.register(
        ModItemId.COOKED_GLIDE_FISH.id(),
        () -> new Item(new Item.Properties()
                .food(new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(5)
                    .saturationModifier(0.6f)
                    .build())
                .setId(ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.COOKED_GLIDE_FISH.id()))))
    );

    public static final RegistrySupplier<Item> GLIDE_FISH_SPAWN_EGG = ITEMS.register(
        ModItemId.GLIDE_FISH_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.GLIDE_FISH,
            0x4682B4, // Background: Steel blue
            0x87CEEB, // Spots: Sky blue
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.GLIDE_FISH_SPAWN_EGG.id())))
        )
    );

    public static final RegistrySupplier<Item> TIMELINE_STRIDER_SPAWN_EGG = ITEMS.register(
        ModItemId.TIMELINE_STRIDER_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.TIMELINE_STRIDER,
            0x1B1B3A, // Background: Dark navy
            0xFFD700, // Spots: Golden yellow
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIMELINE_STRIDER_SPAWN_EGG.id())))
        )
    );

    public static final RegistrySupplier<Item> HOURGLASS_GOLEM_SPAWN_EGG = ITEMS.register(
        ModItemId.HOURGLASS_GOLEM_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.HOURGLASS_GOLEM,
            0x9B8B6E, // Background: Stone/tan (golem body)
            0xDAA520, // Spots: Goldenrod (hourglass sand)
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.HOURGLASS_GOLEM_SPAWN_EGG.id())))
        )
    );

    public static final RegistrySupplier<Item> SECONDHAND_ARCHER_SPAWN_EGG = ITEMS.register(
        ModItemId.SECONDHAND_ARCHER_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.SECONDHAND_ARCHER,
            0x7A6B5A, // Background: Brownish-gray
            0xD4C4A8, // Spots: Light tan/bone
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.SECONDHAND_ARCHER_SPAWN_EGG.id())))
        )
    );

    public static final RegistrySupplier<Item> PARADOX_CRAWLER_SPAWN_EGG = ITEMS.register(
        ModItemId.PARADOX_CRAWLER_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.PARADOX_CRAWLER,
            0x2B2B4A, // Background: Dark indigo
            0x4FC3F7, // Spots: Bright cyan
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.PARADOX_CRAWLER_SPAWN_EGG.id())))
        )
    );

    public static final RegistrySupplier<Item> CHRONO_TURTLE_SPAWN_EGG = ITEMS.register(
        ModItemId.CHRONO_TURTLE_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.CHRONO_TURTLE,
            0x3D7A5A, // Background: Deep teal-green (shell color)
            0x8BC4A4, // Spots: Light sea green (accent)
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CHRONO_TURTLE_SPAWN_EGG.id())))
        )
    );

    public static final RegistrySupplier<Item> TIMEBOUND_RABBIT_SPAWN_EGG = ITEMS.register(
        ModItemId.TIMEBOUND_RABBIT_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.TIMEBOUND_RABBIT,
            0x5BA3D8, // Background: Sky blue
            0x2E6E9C, // Spots: Deep blue
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TIMEBOUND_RABBIT_SPAWN_EGG.id())))
        )
    );

    public static final RegistrySupplier<Item> PULSE_HOG_SPAWN_EGG = ITEMS.register(
        ModItemId.PULSE_HOG_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.PULSE_HOG,
            0x7B68EE, // Background: Medium purple
            0x483D8B, // Spots: Dark slate blue
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.PULSE_HOG_SPAWN_EGG.id())))
        )
    );

    public static final RegistrySupplier<Item> SECONDWING_FOWL_SPAWN_EGG = ITEMS.register(
        ModItemId.SECONDWING_FOWL_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.SECONDWING_FOWL,
            0x9370DB, // Background: Medium purple (body color)
            0xFFD700, // Spots: Gold (beak and feet)
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.SECONDWING_FOWL_SPAWN_EGG.id())))
        )
    );

    /**
     * Ticking Sheep Spawn Egg - For creative mode and debugging.
     * Primary color: Light cyan (0x7ED8D8) - Background (wool color)
     * Secondary color: Dark red (0x8B0000) - Spots (fuse accent)
     */
    public static final RegistrySupplier<Item> TICKING_SHEEP_SPAWN_EGG = ITEMS.register(
        ModItemId.TICKING_SHEEP_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.TICKING_SHEEP,
            0x7ED8D8, // Background: Light cyan (wool color)
            0x8B0000, // Spots: Dark red (fuse accent)
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TICKING_SHEEP_SPAWN_EGG.id())))
        )
    );

    /**
     * Chrono Bovine Spawn Egg
     * Primary color: Dark navy (0x1A2A4A) - Background
     * Secondary color: Gold (0xD4AF37) - Spots
     */
    public static final RegistrySupplier<Item> CHRONO_BOVINE_SPAWN_EGG = ITEMS.register(
        ModItemId.CHRONO_BOVINE_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.CHRONO_BOVINE,
            0x1A2A4A, // Background: Dark navy
            0xD4AF37, // Spots: Gold
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CHRONO_BOVINE_SPAWN_EGG.id())))
        )
    );

    /**
     * Temporal Caprid Spawn Egg
     * Primary color: Purple-blue (0x5B5BD6) - Background
     * Secondary color: Pale gold (0xE6D37A) - Spots
     */
    public static final RegistrySupplier<Item> TEMPORAL_CAPRID_SPAWN_EGG = ITEMS.register(
        ModItemId.TEMPORAL_CAPRID_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.TEMPORAL_CAPRID,
            0x5B5BD6, // Background: Purple-blue
            0xE6D37A, // Spots: Pale gold
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.TEMPORAL_CAPRID_SPAWN_EGG.id())))
        )
    );

    /**
     * Chrono Ursid Spawn Egg
     * Primary color: Off-white (0xE8E8E8) - Polar bear fur
     * Secondary color: Brass (0xB89048) - Clockwork accent
     */
    public static final RegistrySupplier<Item> CHRONO_URSID_SPAWN_EGG = ITEMS.register(
        ModItemId.CHRONO_URSID_SPAWN_EGG.id(),
        () -> new com.chronodawn.items.DeferredSpawnEggItem(
            ModEntities.CHRONO_URSID,
            0xE8E8E8, // Background: Off-white
            0xB89048, // Spots: Brass
            new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModItemId.CHRONO_URSID_SPAWN_EGG.id())))
        )
    );

    // === Boats ===

    /**
     * Time Wood Boat - Boat crafted from Time Wood Planks.
     * Task: T268 [US1] Create Time Wood Boat
     */
    public static final RegistrySupplier<Item> TIME_WOOD_BOAT = ITEMS.register(
        ModItemId.TIME_WOOD_BOAT.id(),
        () -> new ChronoDawnBoatItem(ChronoDawnBoatType.TIME_WOOD, false, ChronoDawnBoatItem.createProperties("time_wood_boat").cookingFuel(ContextIntProviders.COOKING_TIME_BOATS))
    );

    /**
     * Time Wood Chest Boat - Chest boat crafted from Time Wood Boat + Chest.
     * Task: T268 [US1] Create Time Wood Chest Boat
     */
    public static final RegistrySupplier<Item> TIME_WOOD_CHEST_BOAT = ITEMS.register(
        ModItemId.TIME_WOOD_CHEST_BOAT.id(),
        () -> new ChronoDawnBoatItem(ChronoDawnBoatType.TIME_WOOD, true, ChronoDawnBoatItem.createProperties("time_wood_chest_boat").cookingFuel(ContextIntProviders.COOKING_TIME_BOATS))
    );

    /**
     * Dark Time Wood Boat - Boat crafted from Dark Time Wood Planks.
     * Task: T269 [US1] Create Dark Time Wood Boat
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_BOAT = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_BOAT.id(),
        () -> new ChronoDawnBoatItem(ChronoDawnBoatType.DARK_TIME_WOOD, false, ChronoDawnBoatItem.createProperties("dark_time_wood_boat").cookingFuel(ContextIntProviders.COOKING_TIME_BOATS))
    );

    /**
     * Dark Time Wood Chest Boat - Chest boat crafted from Dark Time Wood Boat + Chest.
     * Task: T269 [US1] Create Dark Time Wood Chest Boat
     */
    public static final RegistrySupplier<Item> DARK_TIME_WOOD_CHEST_BOAT = ITEMS.register(
        ModItemId.DARK_TIME_WOOD_CHEST_BOAT.id(),
        () -> new ChronoDawnBoatItem(ChronoDawnBoatType.DARK_TIME_WOOD, true, ChronoDawnBoatItem.createProperties("dark_time_wood_chest_boat").cookingFuel(ContextIntProviders.COOKING_TIME_BOATS))
    );

    /**
     * Ancient Time Wood Boat - Boat crafted from Ancient Time Wood Planks.
     * Task: T270 [US1] Create Ancient Time Wood Boat
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_BOAT = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_BOAT.id(),
        () -> new ChronoDawnBoatItem(ChronoDawnBoatType.ANCIENT_TIME_WOOD, false, ChronoDawnBoatItem.createProperties("ancient_time_wood_boat").cookingFuel(ContextIntProviders.COOKING_TIME_BOATS))
    );

    /**
     * Ancient Time Wood Chest Boat - Chest boat crafted from Ancient Time Wood Boat + Chest.
     * Task: T270 [US1] Create Ancient Time Wood Chest Boat
     */
    public static final RegistrySupplier<Item> ANCIENT_TIME_WOOD_CHEST_BOAT = ITEMS.register(
        ModItemId.ANCIENT_TIME_WOOD_CHEST_BOAT.id(),
        () -> new ChronoDawnBoatItem(ChronoDawnBoatType.ANCIENT_TIME_WOOD, true, ChronoDawnBoatItem.createProperties("ancient_time_wood_chest_boat").cookingFuel(ContextIntProviders.COOKING_TIME_BOATS))
    );

    /**
     * Initialize item registry.
     * This method must be called during mod initialization.
     */
    public static void register() {
        ITEMS.register();
        // The Clockwork Block is the Clockwork Cookie's mold and stays in the crafting grid.
        // Its remainder is the item itself, which only exists once it is registered.
        CLOCKWORK_BLOCK.listen(item ->
            ((ItemCraftRemainderAccessor) item).chronodawn$setCraftingRemainingItem(new ItemStackTemplate(item)));
        ChronoDawn.LOGGER.debug("Registered ModItems");
    }

    /**
     * Initialize spawn eggs after all entities are registered.
     * This method must be called after entity registration is complete.
     */
    public static void initializeSpawnEggs() {
        ChronoDawn.LOGGER.debug("Initializing spawn eggs...");

        if (TEMPORAL_WRAITH_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) TEMPORAL_WRAITH_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (CLOCKWORK_SENTINEL_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) CLOCKWORK_SENTINEL_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (TIME_KEEPER_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) TIME_KEEPER_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        // Boss spawn eggs (command-only, not in creative tab)
        if (TIME_GUARDIAN_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) TIME_GUARDIAN_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (TIME_TYRANT_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) TIME_TYRANT_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (CHRONOS_WARDEN_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) CHRONOS_WARDEN_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (CLOCKWORK_COLOSSUS_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) CLOCKWORK_COLOSSUS_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (ENTROPY_KEEPER_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) ENTROPY_KEEPER_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (TEMPORAL_PHANTOM_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) TEMPORAL_PHANTOM_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (FLOQ_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) FLOQ_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (EPOCH_HUSK_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) EPOCH_HUSK_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (FORGOTTEN_MINUTE_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) FORGOTTEN_MINUTE_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (CHRONAL_LEECH_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) CHRONAL_LEECH_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (MOMENT_CREEPER_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) MOMENT_CREEPER_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (GLIDE_FISH_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) GLIDE_FISH_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (TIMELINE_STRIDER_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) TIMELINE_STRIDER_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (HOURGLASS_GOLEM_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) HOURGLASS_GOLEM_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (SECONDHAND_ARCHER_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) SECONDHAND_ARCHER_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (PARADOX_CRAWLER_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) PARADOX_CRAWLER_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (CHRONO_TURTLE_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) CHRONO_TURTLE_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (TIMEBOUND_RABBIT_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) TIMEBOUND_RABBIT_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (PULSE_HOG_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) PULSE_HOG_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (SECONDWING_FOWL_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) SECONDWING_FOWL_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (TICKING_SHEEP_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) TICKING_SHEEP_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (CHRONO_BOVINE_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) CHRONO_BOVINE_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (TEMPORAL_CAPRID_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) TEMPORAL_CAPRID_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        if (CHRONO_URSID_SPAWN_EGG.get() instanceof com.chronodawn.items.DeferredSpawnEggItem) {
            ((com.chronodawn.items.DeferredSpawnEggItem) CHRONO_URSID_SPAWN_EGG.get()).initializeSpawnEgg();
        }

        ChronoDawn.LOGGER.debug("Spawn eggs initialized");
    }

    /**
     * Populate creative mode tab with all items.
     * Called by ModCreativeTabs to add items to the ChronoDawn creative tab.
     */
    public static void populateCreativeTab(
            net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters params,
            net.minecraft.world.item.CreativeModeTab.Output output) {
        // === Blocks ===
        output.accept(CLOCKSTONE_ORE.get());
        output.accept(CHRONITE_ORE.get());
        output.accept(DEEPSLATE_CHRONITE_ORE.get());
        output.accept(TIME_CRYSTAL_ORE.get());
        output.accept(TEMPORAL_COAL_ORE.get());
        output.accept(TEMPORAL_GOLD_ORE.get());
        output.accept(TEMPORAL_IRON_ORE.get());
        output.accept(TEMPORAL_REDSTONE_ORE.get());
        output.accept(ENTROPY_CRYSTAL_ORE.get());
        output.accept(TEMPORAL_AMBER_ORE.get());
        output.accept(DEEPSLATE_TEMPORAL_AMBER_ORE.get());
        output.accept(DEEPSLATE_TEMPORAL_GOLD_ORE.get());
        output.accept(DEEPSLATE_TEMPORAL_REDSTONE_ORE.get());
        output.accept(DEEPSLATE_CLOCKSTONE_ORE.get());
        output.accept(CHRONITE_BLOCK.get());
        output.accept(CLOCKSTONE_BLOCK.get());
        output.accept(CLOCKSTONE_STAIRS.get());
        output.accept(CLOCKSTONE_SLAB.get());
        output.accept(CLOCKSTONE_WALL.get());
        output.accept(REVERSING_TIME_SANDSTONE.get());
        output.accept(UNSTABLE_FUNGUS.get());
        output.accept(TIME_WOOD_LOG.get());
        output.accept(STRIPPED_TIME_WOOD_LOG.get());
        output.accept(TIME_WOOD.get());
        output.accept(STRIPPED_TIME_WOOD.get());
        output.accept(TIME_WOOD_LEAVES.get());
        output.accept(TIME_WOOD_PLANKS.get());
        output.accept(TIME_WOOD_STAIRS.get());
        output.accept(TIME_WOOD_SLAB.get());
        output.accept(TIME_WOOD_FENCE.get());
        output.accept(TIME_WOOD_DOOR.get());
        output.accept(TIME_WOOD_TRAPDOOR.get());
        output.accept(TIME_WOOD_FENCE_GATE.get());
        output.accept(TIME_WOOD_BUTTON.get());
        output.accept(TIME_WOOD_PRESSURE_PLATE.get());
        output.accept(TIME_WOOD_SAPLING.get());
        // Dark Time Wood
        output.accept(DARK_TIME_WOOD_LOG.get());
        output.accept(STRIPPED_DARK_TIME_WOOD_LOG.get());
        output.accept(DARK_TIME_WOOD.get());
        output.accept(STRIPPED_DARK_TIME_WOOD.get());
        output.accept(DARK_TIME_WOOD_LEAVES.get());
        output.accept(DARK_TIME_WOOD_PLANKS.get());
        output.accept(DARK_TIME_WOOD_STAIRS.get());
        output.accept(DARK_TIME_WOOD_SLAB.get());
        output.accept(DARK_TIME_WOOD_FENCE.get());
        output.accept(DARK_TIME_WOOD_DOOR.get());
        output.accept(DARK_TIME_WOOD_TRAPDOOR.get());
        output.accept(DARK_TIME_WOOD_FENCE_GATE.get());
        output.accept(DARK_TIME_WOOD_BUTTON.get());
        output.accept(DARK_TIME_WOOD_PRESSURE_PLATE.get());
        output.accept(DARK_TIME_WOOD_SAPLING.get());
        // Ancient Time Wood
        output.accept(ANCIENT_TIME_WOOD_LOG.get());
        output.accept(STRIPPED_ANCIENT_TIME_WOOD_LOG.get());
        output.accept(ANCIENT_TIME_WOOD.get());
        output.accept(STRIPPED_ANCIENT_TIME_WOOD.get());
        output.accept(ANCIENT_TIME_WOOD_LEAVES.get());
        output.accept(ANCIENT_TIME_WOOD_PLANKS.get());
        output.accept(ANCIENT_TIME_WOOD_STAIRS.get());
        output.accept(ANCIENT_TIME_WOOD_SLAB.get());
        output.accept(ANCIENT_TIME_WOOD_FENCE.get());
        output.accept(ANCIENT_TIME_WOOD_DOOR.get());
        output.accept(ANCIENT_TIME_WOOD_TRAPDOOR.get());
        output.accept(ANCIENT_TIME_WOOD_FENCE_GATE.get());
        output.accept(ANCIENT_TIME_WOOD_BUTTON.get());
        output.accept(ANCIENT_TIME_WOOD_PRESSURE_PLATE.get());
        output.accept(ANCIENT_TIME_WOOD_SAPLING.get());
        output.accept(TIME_WHEAT_BALE.get());
        output.accept(CLOCK_TOWER_TELEPORTER.get());
        output.accept(CLOCKWORK_BLOCK.get());
        output.accept(CLOCKWORK_DIAL.get());
        output.accept(FLOW_GAUGE.get());
        output.accept(TIME_CRYSTAL_BLOCK.get());
        output.accept(TEMPORAL_BRICKS.get());
        output.accept(TEMPORAL_BRICKS_STAIRS.get());
        output.accept(TEMPORAL_BRICKS_SLAB.get());
        output.accept(TEMPORAL_BRICKS_WALL.get());
        output.accept(TEMPORAL_MOSS.get());
        output.accept(TEMPORAL_DIRT.get());
        output.accept(TEMPORAL_GRASS_BLOCK.get());
        output.accept(COARSE_TEMPORAL_DIRT.get());
        output.accept(PARCHED_TEMPORAL_DIRT.get());
        output.accept(TEMPORAL_STONE.get());
        output.accept(TEMPORAL_STONE_STAIRS.get());
        output.accept(TEMPORAL_STONE_SLAB.get());
        output.accept(TEMPORAL_STONE_WALL.get());
        output.accept(SMOOTH_TEMPORAL_STONE.get());
        output.accept(SMOOTH_TEMPORAL_STONE_SLAB.get());
        output.accept(TEMPORAL_SAND.get());
        output.accept(TEMPORAL_GRAVEL.get());
        output.accept(TEMPORAL_SANDSTONE.get());
        output.accept(TEMPORAL_SANDSTONE_STAIRS.get());
        output.accept(TEMPORAL_SANDSTONE_SLAB.get());
        output.accept(TEMPORAL_SANDSTONE_WALL.get());
        output.accept(TEMPORAL_COBBLESTONE.get());
        output.accept(TEMPORAL_COBBLESTONE_STAIRS.get());
        output.accept(TEMPORAL_COBBLESTONE_SLAB.get());
        output.accept(TEMPORAL_COBBLESTONE_WALL.get());
        output.accept(MOSSY_TEMPORAL_COBBLESTONE.get());
        output.accept(MOSSY_TEMPORAL_COBBLESTONE_STAIRS.get());
        output.accept(MOSSY_TEMPORAL_COBBLESTONE_SLAB.get());
        output.accept(MOSSY_TEMPORAL_COBBLESTONE_WALL.get());
        output.accept(DAWNSTONE.get());
        output.accept(DAWNSTONE_STAIRS.get());
        output.accept(DAWNSTONE_SLAB.get());
        output.accept(DAWNSTONE_WALL.get());
        output.accept(DUSKSTONE.get());
        output.accept(DUSKSTONE_STAIRS.get());
        output.accept(DUSKSTONE_SLAB.get());
        output.accept(DUSKSTONE_WALL.get());
        output.accept(POLISHED_DAWNSTONE.get());
        output.accept(POLISHED_DAWNSTONE_STAIRS.get());
        output.accept(POLISHED_DAWNSTONE_SLAB.get());
        output.accept(POLISHED_DUSKSTONE.get());
        output.accept(POLISHED_DUSKSTONE_STAIRS.get());
        output.accept(POLISHED_DUSKSTONE_SLAB.get());
        output.accept(TEMPORAL_STONE_BRICKS.get());
        output.accept(CRACKED_TEMPORAL_STONE_BRICKS.get());
        output.accept(TEMPORAL_STONE_BRICKS_STAIRS.get());
        output.accept(TEMPORAL_STONE_BRICKS_SLAB.get());
        output.accept(TEMPORAL_STONE_BRICKS_WALL.get());
        output.accept(CHISELED_TEMPORAL_STONE_BRICKS.get());
        output.accept(MOSSY_TEMPORAL_STONE_BRICKS.get());
        output.accept(MOSSY_TEMPORAL_STONE_BRICKS_STAIRS.get());
        output.accept(MOSSY_TEMPORAL_STONE_BRICKS_SLAB.get());
        output.accept(MOSSY_TEMPORAL_STONE_BRICKS_WALL.get());
        output.accept(TEMPORAL_STONE_BUTTON.get());
        output.accept(TEMPORAL_STONE_PRESSURE_PLATE.get());
        output.accept(DEEPSLATE_TEMPORAL_STONE.get());
        output.accept(COBBLED_DEEPSLATE_TEMPORAL_STONE.get());
        output.accept(COBBLED_DEEPSLATE_TEMPORAL_STONE_STAIRS.get());
        output.accept(COBBLED_DEEPSLATE_TEMPORAL_STONE_SLAB.get());
        output.accept(COBBLED_DEEPSLATE_TEMPORAL_STONE_WALL.get());
        output.accept(POLISHED_DEEPSLATE_TEMPORAL_STONE.get());
        output.accept(POLISHED_DEEPSLATE_TEMPORAL_STONE_STAIRS.get());
        output.accept(POLISHED_DEEPSLATE_TEMPORAL_STONE_SLAB.get());
        output.accept(POLISHED_DEEPSLATE_TEMPORAL_STONE_WALL.get());
        output.accept(TEMPORAL_POINTED_DRIPSTONE.get());
        output.accept(FROZEN_TIME_ICE.get());
        // Note: TEMPORAL_PARTICLE_EMITTER is not added to creative tab (structure-only block)

        // === Base Materials ===
        output.accept(CLOCKSTONE.get());
        output.accept(CHRONITE_SHARD.get());
        output.accept(TIME_CRYSTAL.get());
        output.accept(ENHANCED_CLOCKSTONE.get());
        output.accept(ENTROPY_CRYSTAL.get());
        output.accept(RAW_TEMPORAL_AMBER.get());
        output.accept(TEMPORAL_AMBER_DUST.get());
        output.accept(UNSTABLE_HOURGLASS.get());
        output.accept(FRAGMENT_OF_STASIS_CORE.get());
        output.accept(EYE_OF_CHRONOS.get());

        // === Portal Items ===
        output.accept(TIME_HOURGLASS.get());
        output.accept(PORTAL_STABILIZER.get());
        // Decorative Water Bucket is intentionally excluded from creative tab (admin/command only)
        output.accept(CHRONICLE_BOOK.get());
        output.accept(FADED_JOURNAL_PAGE_1.get());
        output.accept(FADED_JOURNAL_PAGE_2.get());
        output.accept(FADED_JOURNAL_PAGE_3.get());
        output.accept(FADED_JOURNAL_PAGE_4.get());
        output.accept(FADED_JOURNAL_PAGE_5.get());
        output.accept(FADED_JOURNAL_PAGE_6.get());
        output.accept(LOST_ADVENTURER_JOURNAL.get());
        output.accept(CAIRN_STONE_DAWN.get());
        output.accept(CAIRN_STONE_NOON.get());
        output.accept(CAIRN_STONE_DUSK.get());
        output.accept(CAIRN_STONE_MIDNIGHT.get());
        output.accept(CAIRN_KEYSTONE.get());
        // Add example Time Compass (targets Desert Clock Tower by default)
        output.accept(com.chronodawn.items.TimeCompassItem.createCompass(
            com.chronodawn.items.TimeCompassItem.STRUCTURE_DESERT_CLOCK_TOWER));

        // === Consumables ===
        output.accept(FRUIT_OF_TIME.get());
        output.accept(TIME_FRUIT_PIE.get());
        output.accept(TIME_JAM.get());
        output.accept(TIME_WHEAT_SEEDS.get());
        output.accept(TIME_WHEAT.get());
        output.accept(TIME_BREAD.get());

        // === Crop System (T211-T215) ===
        output.accept(TEMPORAL_ROOT.get());
        output.accept(BAKED_TEMPORAL_ROOT.get());
        output.accept(CHRONO_MELON_SEEDS.get());
        output.accept(CHRONO_MELON_SLICE.get());
        output.accept(CHRONO_MELON.get());
        output.accept(TIMELESS_MUSHROOM.get());
        output.accept(PURPLE_TIME_BLOSSOM.get());
        output.accept(ORANGE_TIME_BLOSSOM.get());
        output.accept(PINK_TIME_BLOSSOM.get());
        output.accept(CHRONO_BLOOM.get());
        output.accept(DAWN_BELL.get());
        output.accept(DUSK_BELL.get());
        output.accept(TEMPORAL_TALL_GRASS.get());
        output.accept(TEMPORAL_FERN.get());
        output.accept(TEMPORAL_GRASS.get());
        output.accept(FADED_TEMPORAL_GRASS.get());
        output.accept(TEMPORAL_DEAD_BUSH.get());
        output.accept(TEMPORAL_KELP.get());
        output.accept(TEMPORAL_SEAGRASS.get());
        output.accept(TALL_TEMPORAL_SEAGRASS.get());
        output.accept(LUMEN_POLYP.get());
        output.accept(DAWN_CHRONO_CORAL.get());
        output.accept(DUSK_CHRONO_CORAL.get());
        output.accept(TWILIGHT_CHRONO_CORAL.get());
        output.accept(ETERNAL_CHRONO_CORAL.get());

        // === Lighting Items ===
        output.accept(PURPLE_TIME_TORCH.get());
        output.accept(ORANGE_TIME_TORCH.get());
        output.accept(PINK_TIME_TORCH.get());
        output.accept(TEMPORAL_LANTERN.get());
        output.accept(DAWN_LANTERN.get());
        output.accept(DUSK_LANTERN.get());

        // === Crafted Foods (T215) ===
        output.accept(TEMPORAL_ROOT_STEW.get());
        output.accept(TIMELESS_MUSHROOM_SOUP.get());
        output.accept(GLISTENING_CHRONO_MELON.get());
        output.accept(CHRONO_MELON_JUICE.get());
        output.accept(ENHANCED_TIME_BREAD.get());
        output.accept(TIME_WHEAT_COOKIE.get());
        output.accept(CLOCKWORK_COOKIE.get());
        output.accept(GOLDEN_TIME_WHEAT.get());

        // === Fish Foods ===
        output.accept(CHRONO_BOVINE_MEAT.get());
        output.accept(COOKED_CHRONO_BOVINE_MEAT.get());
        output.accept(GLIDE_FISH.get());
        output.accept(COOKED_GLIDE_FISH.get());
        output.accept(DRIED_TEMPORAL_KELP.get());

        // === Equipment - Weapons ===
        output.accept(CLOCKSTONE_SWORD.get());

        // === Equipment - Tools ===
        output.accept(CLOCKSTONE_PICKAXE.get());
        output.accept(CLOCKSTONE_AXE.get());
        output.accept(CLOCKSTONE_SHOVEL.get());
        output.accept(CLOCKSTONE_HOE.get());

        // === Equipment - Armor ===
        output.accept(CLOCKSTONE_HELMET.get());
        output.accept(CLOCKSTONE_CHESTPLATE.get());
        output.accept(CLOCKSTONE_LEGGINGS.get());
        output.accept(CLOCKSTONE_BOOTS.get());

        // === Tier 2 Equipment - Weapons ===
        output.accept(ENHANCED_CLOCKSTONE_SWORD.get());

        // === Tier 2 Equipment - Tools ===
        output.accept(ENHANCED_CLOCKSTONE_PICKAXE.get());
        output.accept(ENHANCED_CLOCKSTONE_AXE.get());
        output.accept(ENHANCED_CLOCKSTONE_SHOVEL.get());
        output.accept(ENHANCED_CLOCKSTONE_HOE.get());

        // === Tier 2 Equipment - Armor ===
        output.accept(ENHANCED_CLOCKSTONE_HELMET.get());
        output.accept(ENHANCED_CLOCKSTONE_CHESTPLATE.get());
        output.accept(ENHANCED_CLOCKSTONE_LEGGINGS.get());
        output.accept(ENHANCED_CLOCKSTONE_BOOTS.get());
        output.accept(TEMPORAL_AMBER_HELMET.get());
        output.accept(TEMPORAL_AMBER_CHESTPLATE.get());
        output.accept(TEMPORAL_AMBER_LEGGINGS.get());
        output.accept(TEMPORAL_AMBER_BOOTS.get());

        // === Special Weapons ===
        output.accept(ENTROPY_CRYSTAL_SWORD.get());

        // Shields
        output.accept(CLOCKSTONE_SHIELD.get());
        output.accept(ENHANCED_CLOCKSTONE_SHIELD.get());
        output.accept(ENTROPY_CRYSTAL_SHIELD.get());

        // === Ultimate Weapons ===
        output.accept(CHRONOBLADE.get());

        // === Ultimate Armor ===
        output.accept(TIME_TYRANT_MAIL.get());
        output.accept(ECHOING_TIME_BOOTS.get());

        // === Ultimate Utilities ===
        output.accept(UNSTABLE_POCKET_WATCH.get());

        // === Tools ===
        output.accept(TIME_CLOCK.get());
        output.accept(SPATIALLY_LINKED_PICKAXE.get());

        // === Combat Items ===
        output.accept(TIME_ARROW.get());

        // === Key Items ===
        output.accept(KEY_TO_MASTER_CLOCK.get());
        output.accept(ANCIENT_GEAR.get());
        output.accept(CLOCKWORK_MECHANISM.get());

        // === Boss Drops ===
        output.accept(GUARDIAN_STONE.get());
        output.accept(COLOSSUS_GEAR.get());
        output.accept(PHANTOM_ESSENCE.get());
        output.accept(ENTROPY_CORE.get());

        // === Ultimate Crafted Items ===
        output.accept(CHRONO_AEGIS.get());

        // === Boats ===
        output.accept(TIME_WOOD_BOAT.get());
        output.accept(TIME_WOOD_CHEST_BOAT.get());
        output.accept(DARK_TIME_WOOD_BOAT.get());
        output.accept(DARK_TIME_WOOD_CHEST_BOAT.get());
        output.accept(ANCIENT_TIME_WOOD_BOAT.get());
        output.accept(ANCIENT_TIME_WOOD_CHEST_BOAT.get());

        // === Spawn Eggs ===
        // Check if spawn eggs are registered before adding (timing issue with DeferredRegister)
        if (TEMPORAL_WRAITH_SPAWN_EGG.isPresent()) {
            output.accept(TEMPORAL_WRAITH_SPAWN_EGG.get());
        }
        if (CLOCKWORK_SENTINEL_SPAWN_EGG.isPresent()) {
            output.accept(CLOCKWORK_SENTINEL_SPAWN_EGG.get());
        }
        if (TIME_KEEPER_SPAWN_EGG.isPresent()) {
            output.accept(TIME_KEEPER_SPAWN_EGG.get());
        }
        if (FLOQ_SPAWN_EGG.isPresent()) {
            output.accept(FLOQ_SPAWN_EGG.get());
        }
        if (EPOCH_HUSK_SPAWN_EGG.isPresent()) {
            output.accept(EPOCH_HUSK_SPAWN_EGG.get());
        }
        if (FORGOTTEN_MINUTE_SPAWN_EGG.isPresent()) {
            output.accept(FORGOTTEN_MINUTE_SPAWN_EGG.get());
        }
        if (CHRONAL_LEECH_SPAWN_EGG.isPresent()) {
            output.accept(CHRONAL_LEECH_SPAWN_EGG.get());
        }
        if (MOMENT_CREEPER_SPAWN_EGG.isPresent()) {
            output.accept(MOMENT_CREEPER_SPAWN_EGG.get());
        }
        if (GLIDE_FISH_SPAWN_EGG.isPresent()) {
            output.accept(GLIDE_FISH_SPAWN_EGG.get());
        }
        if (TIMELINE_STRIDER_SPAWN_EGG.isPresent()) {
            output.accept(TIMELINE_STRIDER_SPAWN_EGG.get());
        }
        if (HOURGLASS_GOLEM_SPAWN_EGG.isPresent()) {
            output.accept(HOURGLASS_GOLEM_SPAWN_EGG.get());
        }
        if (SECONDHAND_ARCHER_SPAWN_EGG.isPresent()) {
            output.accept(SECONDHAND_ARCHER_SPAWN_EGG.get());
        }
        if (PARADOX_CRAWLER_SPAWN_EGG.isPresent()) {
            output.accept(PARADOX_CRAWLER_SPAWN_EGG.get());
        }
        if (CHRONO_TURTLE_SPAWN_EGG.isPresent()) {
            output.accept(CHRONO_TURTLE_SPAWN_EGG.get());
        }
        if (TIMEBOUND_RABBIT_SPAWN_EGG.isPresent()) {
            output.accept(TIMEBOUND_RABBIT_SPAWN_EGG.get());
        }
        if (PULSE_HOG_SPAWN_EGG.isPresent()) {
            output.accept(PULSE_HOG_SPAWN_EGG.get());
        }
        if (SECONDWING_FOWL_SPAWN_EGG.isPresent()) {
            output.accept(SECONDWING_FOWL_SPAWN_EGG.get());
        }
        if (TICKING_SHEEP_SPAWN_EGG.isPresent()) {
            output.accept(TICKING_SHEEP_SPAWN_EGG.get());
        }
        if (CHRONO_BOVINE_SPAWN_EGG.isPresent()) {
            output.accept(CHRONO_BOVINE_SPAWN_EGG.get());
        }
        if (TEMPORAL_CAPRID_SPAWN_EGG.isPresent()) {
            output.accept(TEMPORAL_CAPRID_SPAWN_EGG.get());
        }
        if (CHRONO_URSID_SPAWN_EGG.isPresent()) {
            output.accept(CHRONO_URSID_SPAWN_EGG.get());
        }
    }
}
