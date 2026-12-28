/*
 * Copyright (C) 2025 ksoichiro
 *
 * This file is part of Chrono Dawn.
 *
 * Chrono Dawn is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * Chrono Dawn is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Chrono Dawn. If not, see <https://www.gnu.org/licenses/>.
 */
package com.chronodawn.registry;

import com.chronodawn.version.CurrentVersion;
import com.chronodawn.version.MinecraftVersion;

import java.util.Arrays;
import java.util.List;

/**
 * Master list of all item IDs in the mod.
 * This enum serves as the single source of truth for item IDs.
 * GameTests use this to verify all defined items are properly registered.
 */
public enum ModItemId {
    // === Block Items ===

    // Ores
    CLOCKSTONE_ORE("clockstone_ore"),
    CHRONITE_ORE("chronite_ore"),
    TIME_CRYSTAL_ORE("time_crystal_ore"),

    // Temporal Ore variants
    TEMPORAL_COAL_ORE("temporal_coal_ore"),
    TEMPORAL_GOLD_ORE("temporal_gold_ore"),
    TEMPORAL_IRON_ORE("temporal_iron_ore"),
    TEMPORAL_REDSTONE_ORE("temporal_redstone_ore"),

    // Specialized Tier 2 ores
    ENTROPY_CRYSTAL_ORE("entropy_crystal_ore"),
    TEMPORAL_AMBER_ORE("temporal_amber_ore"),

    // Deepslate ores
    DEEPSLATE_TEMPORAL_AMBER_ORE("deepslate_temporal_amber_ore"),
    DEEPSLATE_TEMPORAL_GOLD_ORE("deepslate_temporal_gold_ore"),
    DEEPSLATE_TEMPORAL_REDSTONE_ORE("deepslate_temporal_redstone_ore"),
    DEEPSLATE_CLOCKSTONE_ORE("deepslate_clockstone_ore"),
    DEEPSLATE_CHRONITE_ORE("deepslate_chronite_ore"),

    // Chronite variants
    CHRONITE_BLOCK("chronite_block"),

    // Clockstone variants
    CLOCKSTONE_BLOCK("clockstone_block"),
    CLOCKSTONE_STAIRS("clockstone_stairs"),
    CLOCKSTONE_SLAB("clockstone_slab"),
    CLOCKSTONE_WALL("clockstone_wall"),

    // Temporal Bricks variants
    TEMPORAL_BRICKS("temporal_bricks"),
    TEMPORAL_BRICKS_STAIRS("temporal_bricks_stairs"),
    TEMPORAL_BRICKS_SLAB("temporal_bricks_slab"),
    TEMPORAL_BRICKS_WALL("temporal_bricks_wall"),

    // Special blocks
    TIME_CRYSTAL_BLOCK("time_crystal_block"),
    REVERSING_TIME_SANDSTONE("reversing_time_sandstone"),
    FROZEN_TIME_ICE("frozen_time_ice"),
    CLOCKWORK_BLOCK("clockwork_block"),
    CLOCKWORK_DIAL("clockwork_dial"),
    FLOW_GAUGE("flow_gauge"),
    TEMPORAL_MOSS("temporal_moss"),
    TEMPORAL_DIRT("temporal_dirt"),
    TEMPORAL_GRASS_BLOCK("temporal_grass_block"),
    COARSE_TEMPORAL_DIRT("coarse_temporal_dirt"),
    TEMPORAL_PARTICLE_EMITTER("temporal_particle_emitter"),
    DECORATIVE_WATER_BUCKET("decorative_water_bucket"),

    // Temporal Stone variants
    TEMPORAL_STONE("temporal_stone"),
    TEMPORAL_COBBLESTONE("temporal_cobblestone"),
    TEMPORAL_STONE_STAIRS("temporal_stone_stairs"),
    TEMPORAL_STONE_SLAB("temporal_stone_slab"),
    TEMPORAL_STONE_WALL("temporal_stone_wall"),
    TEMPORAL_COBBLESTONE_STAIRS("temporal_cobblestone_stairs"),
    TEMPORAL_COBBLESTONE_SLAB("temporal_cobblestone_slab"),
    TEMPORAL_COBBLESTONE_WALL("temporal_cobblestone_wall"),
    MOSSY_TEMPORAL_COBBLESTONE("mossy_temporal_cobblestone"),
    MOSSY_TEMPORAL_COBBLESTONE_STAIRS("mossy_temporal_cobblestone_stairs"),
    MOSSY_TEMPORAL_COBBLESTONE_SLAB("mossy_temporal_cobblestone_slab"),
    MOSSY_TEMPORAL_COBBLESTONE_WALL("mossy_temporal_cobblestone_wall"),
    DAWNSTONE("dawnstone"),
    DAWNSTONE_STAIRS("dawnstone_stairs"),
    DAWNSTONE_SLAB("dawnstone_slab"),
    DAWNSTONE_WALL("dawnstone_wall"),
    DUSKSTONE("duskstone"),
    DUSKSTONE_STAIRS("duskstone_stairs"),
    DUSKSTONE_SLAB("duskstone_slab"),
    DUSKSTONE_WALL("duskstone_wall"),
    POLISHED_DAWNSTONE("polished_dawnstone"),
    POLISHED_DAWNSTONE_STAIRS("polished_dawnstone_stairs"),
    POLISHED_DAWNSTONE_SLAB("polished_dawnstone_slab"),
    POLISHED_DUSKSTONE("polished_duskstone"),
    POLISHED_DUSKSTONE_STAIRS("polished_duskstone_stairs"),
    POLISHED_DUSKSTONE_SLAB("polished_duskstone_slab"),
    TEMPORAL_STONE_BRICKS("temporal_stone_bricks"),
    TEMPORAL_STONE_BRICKS_STAIRS("temporal_stone_bricks_stairs"),
    TEMPORAL_STONE_BRICKS_SLAB("temporal_stone_bricks_slab"),
    TEMPORAL_STONE_BRICKS_WALL("temporal_stone_bricks_wall"),
    MOSSY_TEMPORAL_STONE_BRICKS("mossy_temporal_stone_bricks"),
    MOSSY_TEMPORAL_STONE_BRICKS_STAIRS("mossy_temporal_stone_bricks_stairs"),
    MOSSY_TEMPORAL_STONE_BRICKS_SLAB("mossy_temporal_stone_bricks_slab"),
    MOSSY_TEMPORAL_STONE_BRICKS_WALL("mossy_temporal_stone_bricks_wall"),
    CRACKED_TEMPORAL_STONE_BRICKS("cracked_temporal_stone_bricks"),
    CHISELED_TEMPORAL_STONE_BRICKS("chiseled_temporal_stone_bricks"),
    TEMPORAL_STONE_BUTTON("temporal_stone_button"),
    TEMPORAL_STONE_PRESSURE_PLATE("temporal_stone_pressure_plate"),
    SMOOTH_TEMPORAL_STONE("smooth_temporal_stone"),
    SMOOTH_TEMPORAL_STONE_SLAB("smooth_temporal_stone_slab"),
    TEMPORAL_POINTED_DRIPSTONE("temporal_pointed_dripstone"),

    // Temporal Sand / Gravel / Sandstone variants
    TEMPORAL_SAND("temporal_sand"),
    TEMPORAL_GRAVEL("temporal_gravel"),
    TEMPORAL_SANDSTONE("temporal_sandstone"),
    TEMPORAL_SANDSTONE_STAIRS("temporal_sandstone_stairs"),
    TEMPORAL_SANDSTONE_SLAB("temporal_sandstone_slab"),
    TEMPORAL_SANDSTONE_WALL("temporal_sandstone_wall"),

    // Deepslate Temporal Stone variants
    DEEPSLATE_TEMPORAL_STONE("deepslate_temporal_stone"),
    COBBLED_DEEPSLATE_TEMPORAL_STONE("cobbled_deepslate_temporal_stone"),
    COBBLED_DEEPSLATE_TEMPORAL_STONE_STAIRS("cobbled_deepslate_temporal_stone_stairs"),
    COBBLED_DEEPSLATE_TEMPORAL_STONE_SLAB("cobbled_deepslate_temporal_stone_slab"),
    COBBLED_DEEPSLATE_TEMPORAL_STONE_WALL("cobbled_deepslate_temporal_stone_wall"),
    POLISHED_DEEPSLATE_TEMPORAL_STONE("polished_deepslate_temporal_stone"),
    POLISHED_DEEPSLATE_TEMPORAL_STONE_STAIRS("polished_deepslate_temporal_stone_stairs"),
    POLISHED_DEEPSLATE_TEMPORAL_STONE_SLAB("polished_deepslate_temporal_stone_slab"),
    POLISHED_DEEPSLATE_TEMPORAL_STONE_WALL("polished_deepslate_temporal_stone_wall"),

    // Time Wood (regular)
    TIME_WOOD_LOG("time_wood_log"),
    TIME_WOOD("time_wood"),
    STRIPPED_TIME_WOOD_LOG("stripped_time_wood_log"),
    STRIPPED_TIME_WOOD("stripped_time_wood"),
    TIME_WOOD_PLANKS("time_wood_planks"),
    TIME_WOOD_STAIRS("time_wood_stairs"),
    TIME_WOOD_SLAB("time_wood_slab"),
    TIME_WOOD_FENCE("time_wood_fence"),
    TIME_WOOD_FENCE_GATE("time_wood_fence_gate"),
    TIME_WOOD_DOOR("time_wood_door"),
    TIME_WOOD_TRAPDOOR("time_wood_trapdoor"),
    TIME_WOOD_BUTTON("time_wood_button"),
    TIME_WOOD_PRESSURE_PLATE("time_wood_pressure_plate"),
    TIME_WOOD_LEAVES("time_wood_leaves"),
    TIME_WOOD_SAPLING("time_wood_sapling"),
    TIME_WOOD_BOAT("time_wood_boat"),
    TIME_WOOD_CHEST_BOAT("time_wood_chest_boat"),

    // Dark Time Wood
    DARK_TIME_WOOD_LOG("dark_time_wood_log"),
    DARK_TIME_WOOD("dark_time_wood"),
    STRIPPED_DARK_TIME_WOOD_LOG("stripped_dark_time_wood_log"),
    STRIPPED_DARK_TIME_WOOD("stripped_dark_time_wood"),
    DARK_TIME_WOOD_PLANKS("dark_time_wood_planks"),
    DARK_TIME_WOOD_STAIRS("dark_time_wood_stairs"),
    DARK_TIME_WOOD_SLAB("dark_time_wood_slab"),
    DARK_TIME_WOOD_FENCE("dark_time_wood_fence"),
    DARK_TIME_WOOD_FENCE_GATE("dark_time_wood_fence_gate"),
    DARK_TIME_WOOD_DOOR("dark_time_wood_door"),
    DARK_TIME_WOOD_TRAPDOOR("dark_time_wood_trapdoor"),
    DARK_TIME_WOOD_BUTTON("dark_time_wood_button"),
    DARK_TIME_WOOD_PRESSURE_PLATE("dark_time_wood_pressure_plate"),
    DARK_TIME_WOOD_LEAVES("dark_time_wood_leaves"),
    DARK_TIME_WOOD_SAPLING("dark_time_wood_sapling"),
    DARK_TIME_WOOD_BOAT("dark_time_wood_boat"),
    DARK_TIME_WOOD_CHEST_BOAT("dark_time_wood_chest_boat"),

    // Ancient Time Wood
    ANCIENT_TIME_WOOD_LOG("ancient_time_wood_log"),
    ANCIENT_TIME_WOOD("ancient_time_wood"),
    STRIPPED_ANCIENT_TIME_WOOD_LOG("stripped_ancient_time_wood_log"),
    STRIPPED_ANCIENT_TIME_WOOD("stripped_ancient_time_wood"),
    ANCIENT_TIME_WOOD_PLANKS("ancient_time_wood_planks"),
    ANCIENT_TIME_WOOD_STAIRS("ancient_time_wood_stairs"),
    ANCIENT_TIME_WOOD_SLAB("ancient_time_wood_slab"),
    ANCIENT_TIME_WOOD_FENCE("ancient_time_wood_fence"),
    ANCIENT_TIME_WOOD_FENCE_GATE("ancient_time_wood_fence_gate"),
    ANCIENT_TIME_WOOD_DOOR("ancient_time_wood_door"),
    ANCIENT_TIME_WOOD_TRAPDOOR("ancient_time_wood_trapdoor"),
    ANCIENT_TIME_WOOD_BUTTON("ancient_time_wood_button"),
    ANCIENT_TIME_WOOD_PRESSURE_PLATE("ancient_time_wood_pressure_plate"),
    ANCIENT_TIME_WOOD_LEAVES("ancient_time_wood_leaves"),
    ANCIENT_TIME_WOOD_SAPLING("ancient_time_wood_sapling"),
    ANCIENT_TIME_WOOD_BOAT("ancient_time_wood_boat"),
    ANCIENT_TIME_WOOD_CHEST_BOAT("ancient_time_wood_chest_boat"),

    // Crops and plants (block items)
    TIME_WHEAT_BALE("time_wheat_bale"),
    CHRONO_MELON("chrono_melon"),
    UNSTABLE_FUNGUS("unstable_fungus"),
    FRUIT_OF_TIME("fruit_of_time"),

    // Flowers and plants
    ORANGE_TIME_BLOSSOM("orange_time_blossom"),
    PINK_TIME_BLOSSOM("pink_time_blossom"),
    PURPLE_TIME_BLOSSOM("purple_time_blossom"),
    CHRONO_BLOOM("chrono_bloom"),
    DAWN_BELL("dawn_bell"),
    DUSK_BELL("dusk_bell"),
    TEMPORAL_TALL_GRASS("temporal_tall_grass"),
    TEMPORAL_FERN("temporal_fern"),
    TEMPORAL_GRASS("temporal_grass"),
    FADED_TEMPORAL_GRASS("faded_temporal_grass"),
    PARCHED_TEMPORAL_DIRT("parched_temporal_dirt"),
    TEMPORAL_DEAD_BUSH("temporal_dead_bush"),
    TEMPORAL_KELP("temporal_kelp"),
    TEMPORAL_SEAGRASS("temporal_seagrass"),
    TALL_TEMPORAL_SEAGRASS("tall_temporal_seagrass"),
    LUMEN_POLYP("lumen_polyp"),
    DAWN_CHRONO_CORAL("dawn_chrono_coral"),
    DUSK_CHRONO_CORAL("dusk_chrono_coral"),
    TWILIGHT_CHRONO_CORAL("twilight_chrono_coral"),
    ETERNAL_CHRONO_CORAL("eternal_chrono_coral"),
    DRIED_TEMPORAL_KELP("dried_temporal_kelp"),

    // Lighting items
    PURPLE_TIME_TORCH("purple_time_torch"),
    ORANGE_TIME_TORCH("orange_time_torch"),
    PINK_TIME_TORCH("pink_time_torch"),
    TEMPORAL_LANTERN("temporal_lantern"),
    DAWN_LANTERN("dawn_lantern"),
    DUSK_LANTERN("dusk_lantern"),

    // Structure blocks
    BOSS_ROOM_BOUNDARY_MARKER("boss_room_boundary_marker"),
    BOSS_ROOM_DOOR("boss_room_door"),
    CLOCK_TOWER_TELEPORTER("clock_tower_teleporter"),
    ENTROPY_CRYPT_TRAPDOOR("entropy_crypt_trapdoor"),

    // === Materials ===
    CLOCKSTONE("clockstone"),
    ENHANCED_CLOCKSTONE("enhanced_clockstone"),
    TIME_CRYSTAL("time_crystal"),
    ENTROPY_CRYSTAL("entropy_crystal"),
    RAW_TEMPORAL_AMBER("raw_temporal_amber"),
    TEMPORAL_AMBER_DUST("temporal_amber_dust"),
    CHRONITE_SHARD("chronite_shard"),
    COLOSSUS_GEAR("colossus_gear"),
    PHANTOM_ESSENCE("phantom_essence"),
    ENTROPY_CORE("entropy_core"),
    GUARDIAN_STONE("guardian_stone"),
    FRAGMENT_OF_STASIS_CORE("fragment_of_stasis_core"),
    EYE_OF_CHRONOS("eye_of_chronos"),

    // === Food ===
    TIME_WHEAT_SEEDS("time_wheat_seeds"),
    TIME_WHEAT("time_wheat"),
    TIME_BREAD("time_bread"),
    ENHANCED_TIME_BREAD("enhanced_time_bread"),
    TIME_FRUIT_PIE("time_fruit_pie"),
    TIME_JAM("time_jam"),
    TIME_WHEAT_COOKIE("time_wheat_cookie"),
    CLOCKWORK_COOKIE("clockwork_cookie"),
    GOLDEN_TIME_WHEAT("golden_time_wheat"),
    TEMPORAL_ROOT("temporal_root"),
    BAKED_TEMPORAL_ROOT("baked_temporal_root"),
    TEMPORAL_ROOT_STEW("temporal_root_stew"),
    CHRONO_MELON_SEEDS("chrono_melon_seeds"),
    CHRONO_MELON_SLICE("chrono_melon_slice"),
    GLISTENING_CHRONO_MELON("glistening_chrono_melon"),
    CHRONO_MELON_JUICE("chrono_melon_juice"),
    TIMELESS_MUSHROOM("timeless_mushroom"),
    TIMELESS_MUSHROOM_SOUP("timeless_mushroom_soup"),
    CHRONO_BOVINE_MEAT("chrono_bovine_meat"),
    COOKED_CHRONO_BOVINE_MEAT("cooked_chrono_bovine_meat"),
    GLIDE_FISH("glide_fish"),
    COOKED_GLIDE_FISH("cooked_glide_fish"),

    // === Tools ===
    CLOCKSTONE_SWORD("clockstone_sword"),
    CLOCKSTONE_PICKAXE("clockstone_pickaxe"),
    CLOCKSTONE_AXE("clockstone_axe"),
    CLOCKSTONE_SHOVEL("clockstone_shovel"),
    CLOCKSTONE_HOE("clockstone_hoe"),
    ENHANCED_CLOCKSTONE_SWORD("enhanced_clockstone_sword"),
    ENHANCED_CLOCKSTONE_PICKAXE("enhanced_clockstone_pickaxe"),
    ENHANCED_CLOCKSTONE_AXE("enhanced_clockstone_axe"),
    ENHANCED_CLOCKSTONE_SHOVEL("enhanced_clockstone_shovel"),
    ENHANCED_CLOCKSTONE_HOE("enhanced_clockstone_hoe"),
    ENTROPY_CRYSTAL_SWORD("entropy_crystal_sword"),
    SPATIALLY_LINKED_PICKAXE("spatially_linked_pickaxe"),

    // === Armor ===
    CLOCKSTONE_HELMET("clockstone_helmet"),
    CLOCKSTONE_CHESTPLATE("clockstone_chestplate"),
    CLOCKSTONE_LEGGINGS("clockstone_leggings"),
    CLOCKSTONE_BOOTS("clockstone_boots"),
    ENHANCED_CLOCKSTONE_HELMET("enhanced_clockstone_helmet"),
    ENHANCED_CLOCKSTONE_CHESTPLATE("enhanced_clockstone_chestplate"),
    ENHANCED_CLOCKSTONE_LEGGINGS("enhanced_clockstone_leggings"),
    ENHANCED_CLOCKSTONE_BOOTS("enhanced_clockstone_boots"),
    TEMPORAL_AMBER_HELMET("temporal_amber_helmet"),
    TEMPORAL_AMBER_CHESTPLATE("temporal_amber_chestplate"),
    TEMPORAL_AMBER_LEGGINGS("temporal_amber_leggings"),
    TEMPORAL_AMBER_BOOTS("temporal_amber_boots"),

    // === Shields ===
    CLOCKSTONE_SHIELD("clockstone_shield"),
    ENHANCED_CLOCKSTONE_SHIELD("enhanced_clockstone_shield"),
    ENTROPY_CRYSTAL_SHIELD("entropy_crystal_shield"),

    // === Artifacts ===
    CHRONOBLADE("chronoblade"),
    TIME_TYRANT_MAIL("time_tyrant_mail"),
    ECHOING_TIME_BOOTS("echoing_time_boots"),
    UNSTABLE_POCKET_WATCH("unstable_pocket_watch"),
    CHRONO_AEGIS("chrono_aegis"),

    // === Special Items ===
    TIME_HOURGLASS("time_hourglass"),
    UNSTABLE_HOURGLASS("unstable_hourglass"),
    PORTAL_STABILIZER("portal_stabilizer"),
    CHRONICLE_BOOK("chronicle_book"),
    FADED_JOURNAL_PAGE_1("faded_journal_page_1"),
    FADED_JOURNAL_PAGE_2("faded_journal_page_2"),
    FADED_JOURNAL_PAGE_3("faded_journal_page_3"),
    FADED_JOURNAL_PAGE_4("faded_journal_page_4"),
    FADED_JOURNAL_PAGE_5("faded_journal_page_5"),
    FADED_JOURNAL_PAGE_6("faded_journal_page_6"),
    LOST_ADVENTURER_JOURNAL("lost_adventurer_journal"),
    CAIRN_STONE_DAWN("cairn_stone_dawn"),
    CAIRN_STONE_NOON("cairn_stone_noon"),
    CAIRN_STONE_DUSK("cairn_stone_dusk"),
    CAIRN_STONE_MIDNIGHT("cairn_stone_midnight"),
    CAIRN_KEYSTONE("cairn_keystone"),
    TIME_CLOCK("time_clock"),
    TIME_COMPASS("time_compass"),
    TIME_ARROW("time_arrow"),
    KEY_TO_MASTER_CLOCK("key_to_master_clock"),
    ANCIENT_GEAR("ancient_gear"),
    CLOCKWORK_MECHANISM("clockwork_mechanism"),

    // === Spawn Eggs ===
    TIME_GUARDIAN_SPAWN_EGG("time_guardian_spawn_egg"),
    TIME_KEEPER_SPAWN_EGG("time_keeper_spawn_egg"),
    CLOCKWORK_SENTINEL_SPAWN_EGG("clockwork_sentinel_spawn_egg"),
    FLOQ_SPAWN_EGG("floq_spawn_egg"),
    CHRONO_TURTLE_SPAWN_EGG("chrono_turtle_spawn_egg"),
    TIMEBOUND_RABBIT_SPAWN_EGG("timebound_rabbit_spawn_egg"),
    PULSE_HOG_SPAWN_EGG("pulse_hog_spawn_egg"),
    SECONDWING_FOWL_SPAWN_EGG("secondwing_fowl_spawn_egg"),
    GLIDE_FISH_SPAWN_EGG("glide_fish_spawn_egg"),
    TIMELINE_STRIDER_SPAWN_EGG("timeline_strider_spawn_egg"),
    HOURGLASS_GOLEM_SPAWN_EGG("hourglass_golem_spawn_egg"),
    EPOCH_HUSK_SPAWN_EGG("epoch_husk_spawn_egg"),
    MOMENT_CREEPER_SPAWN_EGG("moment_creeper_spawn_egg"),
    SECONDHAND_ARCHER_SPAWN_EGG("secondhand_archer_spawn_egg"),
    CHRONAL_LEECH_SPAWN_EGG("chronal_leech_spawn_egg"),
    FORGOTTEN_MINUTE_SPAWN_EGG("forgotten_minute_spawn_egg"),
    PARADOX_CRAWLER_SPAWN_EGG("paradox_crawler_spawn_egg"),
    TEMPORAL_WRAITH_SPAWN_EGG("temporal_wraith_spawn_egg"),
    TIME_TYRANT_SPAWN_EGG("time_tyrant_spawn_egg"),
    CHRONOS_WARDEN_SPAWN_EGG("chronos_warden_spawn_egg"),
    CLOCKWORK_COLOSSUS_SPAWN_EGG("clockwork_colossus_spawn_egg"),
    TEMPORAL_PHANTOM_SPAWN_EGG("temporal_phantom_spawn_egg"),
    ENTROPY_KEEPER_SPAWN_EGG("entropy_keeper_spawn_egg"),
    TICKING_SHEEP_SPAWN_EGG("ticking_sheep_spawn_egg"),
    CHRONO_BOVINE_SPAWN_EGG("chrono_bovine_spawn_egg"),
    TEMPORAL_CAPRID_SPAWN_EGG("temporal_caprid_spawn_egg"),
    CHRONO_URSID_SPAWN_EGG("chrono_ursid_spawn_egg"),
    ;

    private final String id;
    private final MinecraftVersion minVersion;

    ModItemId(String id) {
        this(id, MinecraftVersion.MC_1_20_1);
    }

    ModItemId(String id, MinecraftVersion minVersion) {
        this.id = id;
        this.minVersion = minVersion;
    }

    /**
     * Returns the item ID string (e.g., "clockstone").
     */
    public String id() {
        return id;
    }

    /**
     * Returns the minimum Minecraft version required for this item.
     */
    public MinecraftVersion minVersion() {
        return minVersion;
    }

    /**
     * Checks if this item is available for the specified Minecraft version.
     */
    public boolean isAvailableFor(MinecraftVersion version) {
        return version.isAtLeast(minVersion);
    }

    /**
     * Returns all item IDs available for the specified Minecraft version.
     */
    public static List<ModItemId> availableFor(MinecraftVersion version) {
        return Arrays.stream(values())
                .filter(e -> e.isAvailableFor(version))
                .toList();
    }

    /**
     * Returns all item IDs available for the current Minecraft version.
     */
    public static List<ModItemId> availableForCurrent() {
        return availableFor(CurrentVersion.VERSION);
    }
}
