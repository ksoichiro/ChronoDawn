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
package com.chronodawn.config;

/**
 * Single source of truth for default config values.
 *
 * <p>Defaults must match the bundled JSON behavior so adding a config option
 * is a no-op for users who never touch the file.
 */
public final class ConfigDefaults {
    private ConfigDefaults() {}

    // Defaults mirror common/shared/src/main/resources/data/chronodawn/worldgen/structure_set/*.json
    // Asserted by RuntimeStructureOverlayTest (tree equality against the bundled JSONs).
    public static final StructureSettings ANCIENT_RUINS_DEFAULTS = new StructureSettings(true, 56, 20, 20005897L);
    public static final StructureSettings FORGOTTEN_LIBRARY_DEFAULTS = new StructureSettings(true, 30, 15, 8735421890L);
    public static final StructureSettings DESERT_CLOCK_TOWER_DEFAULTS = new StructureSettings(true, 30, 10, 1663542342L);
    public static final StructureSettings GUARDIAN_VAULT_DEFAULTS = new StructureSettings(true, 48, 24, 928374651L);
    public static final StructureSettings CLOCKWORK_DEPTHS_DEFAULTS = new StructureSettings(true, 56, 28, 837465129L);
    public static final StructureSettings PHANTOM_CATACOMBS_DEFAULTS = new StructureSettings(true, 20, 8, 745182936L);
    public static final StructureSettings ENTROPY_CRYPT_DEFAULTS = new StructureSettings(true, 50, 25, 738291456L);
    public static final StructureSettings MASTER_CLOCK_DEFAULTS = new StructureSettings(true, 60, 20, 1234567890L);
    public static final StructureSettings SENTINEL_OUTPOST_DEFAULTS = new StructureSettings(true, 48, 20, 1405827319L);

    // Defaults mirror common/shared/src/main/resources/data/chronodawn/worldgen/placed_feature/ore_*.json
    // Asserted by RuntimePlacedFeatureOverlayTest (round-trip parsed-tree equality against the bundled JSONs).
    public static final OreSettings TIME_CRYSTAL_DEFAULTS = new OreSettings(true, 3, 0, 48);
    public static final OreSettings ENTROPY_CRYSTAL_DEFAULTS = new OreSettings(true, 4, 40, 100);
    public static final OreSettings TEMPORAL_AMBER_DEFAULTS = new OreSettings(true, 4, -30, 20);
    public static final OreSettings CLOCKSTONE_DEFAULTS = new OreSettings(true, 8, -16, 80);
    public static final OreSettings CHRONITE_DEFAULTS = new OreSettings(true, 6, -48, 112);

    // All six bosses default to unmodified statistics. A single shared constant
    // keeps "the default is a no-op" impossible to break for one boss only.
    public static final BossSettings BOSS_DEFAULTS = new BossSettings(1.0, 1.0);

    // Normal band Slowness III (IV after the Eye of Chronos). Existing config files keep
    // their written levels because the loader never rewrites them.
    public static final TimeDistortionSettings TIME_DISTORTION_DEFAULTS = new TimeDistortionSettings(
        true,
        3,
        4,
        TimeDistortionSettings.Scope.HOSTILE_MOBS,
        true,
        1.0f,
        3.0f,
        4.5f,
        1
    );

    // Defaults mirror the existing variable day/night cycle speed exactly.
    public static final TimeFlowSettings TIME_FLOW_DEFAULTS = new TimeFlowSettings(
        true,
        0.67f,
        5.0f,
        1200,
        6000
    );

    // Defaults preserve the shipped one-way portal progression and its
    // Portal Stabilizer requirement for re-ignition in Chrono Dawn.
    public static final PortalSettings PORTAL_DEFAULTS = new PortalSettings(true, false);

    // One Minecraft day of cooldown and a three-minute buff, from the wayside design specs.
    public static final WaysideSettings WAYSIDE_DEFAULTS = new WaysideSettings(
        24000, 3600, 24000, 24000, 72000, 24000, 0.2f);

    // One Minecraft day, so players who reach a Time Keeper later can still buy.
    public static final TimeKeeperSettings TIME_KEEPER_DEFAULTS = new TimeKeeperSettings(true, 24000);

    // Defaults preserve the original runtime placement behavior exactly.
    public static final TimeKeeperVillageSettings TIME_KEEPER_VILLAGE_DEFAULTS = new TimeKeeperVillageSettings(
        true, 32, 64, 256, 2, "chronodawn:time_keeper_village", "chronodawn:chests/time_keeper_village"
    );

    /** Every biome generates by default. */
    public static final ChronoDawnConfig.Biomes BIOME_DEFAULTS = new ChronoDawnConfig.Biomes(
        new BiomeSettings(true), new BiomeSettings(true), new BiomeSettings(true),
        new BiomeSettings(true), new BiomeSettings(true), new BiomeSettings(true),
        new BiomeSettings(true), new BiomeSettings(true), new BiomeSettings(true)
    );

    public static ChronoDawnConfig defaults() {
        return new ChronoDawnConfig(
            ChronoDawnConfig.CURRENT_SCHEMA_VERSION,
            new ChronoDawnConfig.World(
                new ChronoDawnConfig.Structures(
                    ANCIENT_RUINS_DEFAULTS,
                    FORGOTTEN_LIBRARY_DEFAULTS,
                    DESERT_CLOCK_TOWER_DEFAULTS,
                    GUARDIAN_VAULT_DEFAULTS,
                    CLOCKWORK_DEPTHS_DEFAULTS,
                    PHANTOM_CATACOMBS_DEFAULTS,
                    ENTROPY_CRYPT_DEFAULTS,
                    MASTER_CLOCK_DEFAULTS,
                    SENTINEL_OUTPOST_DEFAULTS
                ),
                new OresConfig(
                    TIME_CRYSTAL_DEFAULTS,
                    ENTROPY_CRYSTAL_DEFAULTS,
                    TEMPORAL_AMBER_DEFAULTS,
                    CLOCKSTONE_DEFAULTS,
                    CHRONITE_DEFAULTS
                ),
                BIOME_DEFAULTS,
                TIME_KEEPER_VILLAGE_DEFAULTS
            ),
            new ChronoDawnConfig.Gameplay(
                TIME_DISTORTION_DEFAULTS,
                TIME_FLOW_DEFAULTS,
                PORTAL_DEFAULTS,
                WAYSIDE_DEFAULTS,
                TIME_KEEPER_DEFAULTS,
                new BossesConfig(
                    BOSS_DEFAULTS,
                    BOSS_DEFAULTS,
                    BOSS_DEFAULTS,
                    BOSS_DEFAULTS,
                    BOSS_DEFAULTS,
                    BOSS_DEFAULTS
                )
            )
        );
    }
}
