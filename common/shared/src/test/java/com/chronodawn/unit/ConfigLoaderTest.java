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
package com.chronodawn.unit;

import com.chronodawn.config.BiomeSettings;
import com.chronodawn.config.BossesConfig;
import com.chronodawn.config.BossSettings;
import com.chronodawn.config.ChronoDawnConfig;
import com.chronodawn.config.ConfigDefaults;
import com.chronodawn.config.ConfigLoader;
import com.chronodawn.config.ManagedBiome;
import com.chronodawn.config.ManagedStructure;
import com.chronodawn.config.PortalSettings;
import com.chronodawn.config.StructureSettings;
import com.chronodawn.config.TimeDistortionSettings;
import com.chronodawn.config.TimeFlowSettings;
import com.chronodawn.config.TimeKeeperSettings;
import com.chronodawn.config.WaysideSettings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link ConfigLoader} covering the per-spec validation rules:
 * missing file, partial file, invalid values, unknown keys, and schema_version
 * handling. Each invalid field falls back to its default independently of the
 * others; the rest of the config keeps loading.
 */
class ConfigLoaderTest {

    @Test
    void missingFile_writesBundledDefaultAndReturnsDefaults(@TempDir Path tmp) throws IOException {
        ChronoDawnConfig config = ConfigLoader.load(tmp);

        // Bundled default file was materialised on disk
        assertTrue(Files.exists(tmp.resolve("chronodawn.toml")),
            "Default config file should be written when missing");

        // Returned config matches built-in defaults
        assertEquals(ConfigDefaults.defaults(), config);
    }

    @Test
    void partialFile_unspecifiedFieldsFallBackToDefaults(@TempDir Path tmp) throws IOException {
        // Only override spacing; everything else (enabled, separation, salt,
        // schema_version) should fall back to defaults.
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.structures.ancient_ruins]\n" +
            "spacing = 32\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);
        StructureSettings ar = config.world().structures().ancientRuins();

        assertEquals(32, ar.spacing());
        assertEquals(ConfigDefaults.ANCIENT_RUINS_DEFAULTS.enabled(), ar.enabled());
        assertEquals(ConfigDefaults.ANCIENT_RUINS_DEFAULTS.separation(), ar.separation());
        assertEquals(ConfigDefaults.ANCIENT_RUINS_DEFAULTS.salt(), ar.salt());
        assertEquals(ChronoDawnConfig.CURRENT_SCHEMA_VERSION, config.schemaVersion());
    }

    @Test
    void timeKeeperVillage_readsPackCustomization(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"), """
            [world.time_keeper_village]
            enabled = false
            preferred_min_distance = 48
            preferred_max_distance = 96
            max_distance = 320
            time_keeper_count = 4
            template_id = "examplepack:trader_hut"
            loot_table_id = "examplepack:chests/trader_hut"
            """);

        var settings = ConfigLoader.load(tmp).world().timeKeeperVillage();
        assertFalse(settings.enabled());
        assertEquals(48, settings.preferredMinDistance());
        assertEquals(96, settings.preferredMaxDistance());
        assertEquals(320, settings.maxDistance());
        assertEquals(4, settings.timeKeeperCount());
        assertEquals("examplepack:trader_hut", settings.templateId());
        assertEquals("examplepack:chests/trader_hut", settings.lootTableId());
    }

    @Test
    void timeKeeperVillage_invalidValuesFallBackToDefaults(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"), """
            [world.time_keeper_village]
            preferred_min_distance = 96
            preferred_max_distance = 64
            max_distance = 32
            time_keeper_count = 17
            template_id = "not a resource id"
            loot_table_id = "also invalid"
            """);

        var settings = ConfigLoader.load(tmp).world().timeKeeperVillage();
        assertEquals(ConfigDefaults.TIME_KEEPER_VILLAGE_DEFAULTS, settings);
    }

    @Test
    void invalidSpacing_zero_revertsToDefault(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.structures.ancient_ruins]\n" +
            "spacing = 0\n" +
            "separation = 5\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);
        // spacing=0 fails validation → default 56; separation=5 is still valid (< 56) → kept
        assertEquals(ConfigDefaults.ANCIENT_RUINS_DEFAULTS.spacing(), config.world().structures().ancientRuins().spacing());
        assertEquals(5, config.world().structures().ancientRuins().separation());
    }

    @Test
    void invalidSpacing_negative_revertsToDefault(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.structures.ancient_ruins]\n" +
            "spacing = -10\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);
        assertEquals(ConfigDefaults.ANCIENT_RUINS_DEFAULTS.spacing(), config.world().structures().ancientRuins().spacing());
    }

    @Test
    void invalidSpacing_overMax_revertsToDefault(@TempDir Path tmp) throws IOException {
        // Vanilla RandomSpreadStructurePlacement caps at 4096
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.structures.ancient_ruins]\n" +
            "spacing = 5000\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);
        assertEquals(ConfigDefaults.ANCIENT_RUINS_DEFAULTS.spacing(), config.world().structures().ancientRuins().spacing());
    }

    @Test
    void invalidSeparation_geSpacing_revertsToDefault(@TempDir Path tmp) throws IOException {
        // separation must be < spacing; here separation > spacing → revert separation only
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.structures.ancient_ruins]\n" +
            "spacing = 30\n" +
            "separation = 40\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);
        StructureSettings ar = config.world().structures().ancientRuins();
        assertEquals(30, ar.spacing(), "Valid spacing should be kept");
        assertEquals(ConfigDefaults.ANCIENT_RUINS_DEFAULTS.separation(), ar.separation(), "Invalid separation should fall back");
    }

    @Test
    void invalidSeparation_negative_revertsToDefault(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.structures.ancient_ruins]\n" +
            "separation = -5\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);
        assertEquals(ConfigDefaults.ANCIENT_RUINS_DEFAULTS.separation(), config.world().structures().ancientRuins().separation());
    }

    @Test
    void unknownTopLevelKey_isIgnored(@TempDir Path tmp) throws IOException {
        // Unknown key should not break parsing; valid fields still load.
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "schema_version = 1\n" +
            "unknown_key = \"foo\"\n" +
            "[world.structures.ancient_ruins]\n" +
            "spacing = 100\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);
        assertEquals(100, config.world().structures().ancientRuins().spacing());
    }

    @Test
    void schemaVersionNewer_partialParseReturned(@TempDir Path tmp) throws IOException {
        // Newer schema version → log warn, but read what we recognize
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "schema_version = 99\n" +
            "[world.structures.ancient_ruins]\n" +
            "spacing = 24\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);
        assertEquals(99, config.schemaVersion());
        assertEquals(24, config.world().structures().ancientRuins().spacing());
    }

    @Test
    void malformedToml_fallsBackToDefaults(@TempDir Path tmp) throws IOException {
        // Garbage TOML → ParsingException → fall back to all defaults
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "this is not [valid TOML\n" +
            "===\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);
        assertEquals(ConfigDefaults.defaults(), config);
    }

    @Test
    void validCustomConfig_isReturnedVerbatim(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "schema_version = 1\n" +
            "[world.structures.ancient_ruins]\n" +
            "enabled = false\n" +
            "spacing = 16\n" +
            "separation = 4\n" +
            "salt = 12345\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);
        StructureSettings ar = config.world().structures().ancientRuins();
        assertEquals(false, ar.enabled());
        assertEquals(16, ar.spacing());
        assertEquals(4, ar.separation());
        assertEquals(12345, ar.salt());
    }

    @Test
    void load_publishesActiveInstance(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.structures.ancient_ruins]\n" +
            "spacing = 99\n");

        ChronoDawnConfig returned = ConfigLoader.load(tmp);
        assertEquals(returned, ChronoDawnConfig.get(),
            "ConfigLoader.load() must publish the result via ChronoDawnConfig.get()");
    }

    @Test
    void oresDefault_allFieldsMatchDefaults(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"), "schema_version = 1\n");
        ChronoDawnConfig config = ConfigLoader.load(tmp);
        com.chronodawn.config.OresConfig ores = config.world().ores();
        assertEquals(ConfigDefaults.TIME_CRYSTAL_DEFAULTS, ores.timeCrystal());
        assertEquals(ConfigDefaults.ENTROPY_CRYSTAL_DEFAULTS, ores.entropyCrystal());
        assertEquals(ConfigDefaults.TEMPORAL_AMBER_DEFAULTS, ores.temporalAmber());
        assertEquals(ConfigDefaults.CLOCKSTONE_DEFAULTS, ores.clockstone());
    }

    @Test
    void validOreCustom_isReturnedVerbatim(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.ores.time_crystal]\n" +
            "enabled = false\n" +
            "count = 7\n" +
            "y_min = -10\n" +
            "y_max = 20\n");
        ChronoDawnConfig config = ConfigLoader.load(tmp);
        com.chronodawn.config.OreSettings tc = config.world().ores().timeCrystal();
        assertEquals(false, tc.enabled());
        assertEquals(7, tc.count());
        assertEquals(-10, tc.yMin());
        assertEquals(20, tc.yMax());
        // Other ores are untouched
        assertEquals(ConfigDefaults.ENTROPY_CRYSTAL_DEFAULTS, config.world().ores().entropyCrystal());
    }

    @Test
    void validClockstoneCustom_isReturnedVerbatim(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.ores.clockstone]\n" +
            "enabled = false\n" +
            "count = 12\n" +
            "y_min = -8\n" +
            "y_max = 64\n");
        ChronoDawnConfig config = ConfigLoader.load(tmp);
        com.chronodawn.config.OreSettings clk = config.world().ores().clockstone();
        assertEquals(false, clk.enabled());
        assertEquals(12, clk.count());
        assertEquals(-8, clk.yMin());
        assertEquals(64, clk.yMax());
        // Other ores untouched
        assertEquals(ConfigDefaults.TIME_CRYSTAL_DEFAULTS, config.world().ores().timeCrystal());
        assertEquals(ConfigDefaults.ENTROPY_CRYSTAL_DEFAULTS, config.world().ores().entropyCrystal());
        assertEquals(ConfigDefaults.TEMPORAL_AMBER_DEFAULTS, config.world().ores().temporalAmber());
    }

    @Test
    void invalidClockstoneCount_overMax_revertsCount(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.ores.clockstone]\n" +
            "count = 999\n");
        ChronoDawnConfig config = ConfigLoader.load(tmp);
        assertEquals(ConfigDefaults.CLOCKSTONE_DEFAULTS.count(),
            config.world().ores().clockstone().count());
    }

    @Test
    void clockstoneInvertedYRange_revertsBothYFieldsOnly(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.ores.clockstone]\n" +
            "count = 11\n" +
            "y_min = 100\n" +
            "y_max = 50\n");
        ChronoDawnConfig config = ConfigLoader.load(tmp);
        com.chronodawn.config.OreSettings clk = config.world().ores().clockstone();
        assertEquals(11, clk.count(), "Valid count survives an inverted-Y revert");
        assertEquals(ConfigDefaults.CLOCKSTONE_DEFAULTS.yMin(), clk.yMin());
        assertEquals(ConfigDefaults.CLOCKSTONE_DEFAULTS.yMax(), clk.yMax());
    }

    @Test
    void invalidOreCount_negative_revertsCountOnly(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.ores.time_crystal]\n" +
            "count = -5\n" +
            "y_min = 5\n" +
            "y_max = 40\n");
        ChronoDawnConfig config = ConfigLoader.load(tmp);
        com.chronodawn.config.OreSettings tc = config.world().ores().timeCrystal();
        assertEquals(ConfigDefaults.TIME_CRYSTAL_DEFAULTS.count(), tc.count(),
            "Invalid count reverts to default");
        assertEquals(5, tc.yMin(), "Valid yMin survives a sibling field's revert");
        assertEquals(40, tc.yMax(), "Valid yMax survives a sibling field's revert");
    }

    @Test
    void invalidOreCount_overMax_revertsCount(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.ores.entropy_crystal]\n" +
            "count = 100\n");
        ChronoDawnConfig config = ConfigLoader.load(tmp);
        assertEquals(ConfigDefaults.ENTROPY_CRYSTAL_DEFAULTS.count(),
            config.world().ores().entropyCrystal().count());
    }

    @Test
    void invertedYRange_revertsBothYFieldsOnly(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.ores.entropy_crystal]\n" +
            "count = 6\n" +
            "y_min = 50\n" +
            "y_max = 40\n");
        ChronoDawnConfig config = ConfigLoader.load(tmp);
        com.chronodawn.config.OreSettings ec = config.world().ores().entropyCrystal();
        assertEquals(6, ec.count(), "Valid count survives an inverted-Y revert");
        assertEquals(ConfigDefaults.ENTROPY_CRYSTAL_DEFAULTS.yMin(), ec.yMin());
        assertEquals(ConfigDefaults.ENTROPY_CRYSTAL_DEFAULTS.yMax(), ec.yMax());
    }

    @Test
    void yOutOfRange_belowMin_revertsBothY(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.ores.temporal_amber]\n" +
            "y_min = -100\n" +
            "y_max = 10\n");
        ChronoDawnConfig config = ConfigLoader.load(tmp);
        com.chronodawn.config.OreSettings ta = config.world().ores().temporalAmber();
        assertEquals(ConfigDefaults.TEMPORAL_AMBER_DEFAULTS.yMin(), ta.yMin());
        assertEquals(ConfigDefaults.TEMPORAL_AMBER_DEFAULTS.yMax(), ta.yMax());
    }

    @Test
    void unknownOreSection_isIgnored(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.ores.nonexistent]\n" +
            "count = 5\n" +
            "[world.ores.time_crystal]\n" +
            "count = 9\n");
        ChronoDawnConfig config = ConfigLoader.load(tmp);
        assertEquals(9, config.world().ores().timeCrystal().count(),
            "Known ore section still loads despite an unknown sibling");
    }

    @Test
    void bosses_missingSection_fallsBackToDefaults(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.structures.ancient_ruins]\n" +
            "spacing = 32\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);

        assertEquals(ConfigDefaults.BOSS_DEFAULTS, config.gameplay().bosses().timeGuardian());
        assertEquals(ConfigDefaults.BOSS_DEFAULTS, config.gameplay().bosses().timeTyrant());
    }

    @Test
    void bosses_allSixParse(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.bosses.time_guardian]\n" +
            "health_multiplier = 2.0\n" +
            "damage_multiplier = 0.5\n" +
            "[gameplay.bosses.chronos_warden]\n" +
            "health_multiplier = 1.5\n" +
            "[gameplay.bosses.clockwork_colossus]\n" +
            "damage_multiplier = 3.0\n" +
            "[gameplay.bosses.entropy_keeper]\n" +
            "health_multiplier = 0.5\n" +
            "[gameplay.bosses.temporal_phantom]\n" +
            "damage_multiplier = 0.0\n" +
            "[gameplay.bosses.time_tyrant]\n" +
            "health_multiplier = 10.0\n" +
            "damage_multiplier = 10.0\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);
        BossesConfig bosses = config.gameplay().bosses();

        assertEquals(new BossSettings(2.0, 0.5), bosses.timeGuardian());
        // Unspecified field within a present table still falls back
        assertEquals(new BossSettings(1.5, 1.0), bosses.chronosWarden());
        assertEquals(new BossSettings(1.0, 3.0), bosses.clockworkColossus());
        assertEquals(new BossSettings(0.5, 1.0), bosses.entropyKeeper());
        assertEquals(new BossSettings(1.0, 0.0), bosses.temporalPhantom());
        assertEquals(new BossSettings(10.0, 10.0), bosses.timeTyrant());
    }

    @Test
    void bosses_healthMultiplierZero_revertsToDefault(@TempDir Path tmp) throws IOException {
        // Zero health would mean a max health of 0 — rejected. damage_multiplier
        // on the same table is valid and must survive independently.
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.bosses.time_guardian]\n" +
            "health_multiplier = 0.0\n" +
            "damage_multiplier = 2.0\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);

        assertEquals(ConfigDefaults.BOSS_DEFAULTS.healthMultiplier(),
            config.gameplay().bosses().timeGuardian().healthMultiplier());
        assertEquals(2.0, config.gameplay().bosses().timeGuardian().damageMultiplier(),
            "A valid field must not be reset by an invalid sibling");
    }

    @Test
    void bosses_damageMultiplierZero_isAccepted(@TempDir Path tmp) throws IOException {
        // Zero damage is deliberately allowed: story-focused packs keep the
        // encounter as spectacle without lethality.
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.bosses.time_tyrant]\n" +
            "damage_multiplier = 0.0\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);

        assertEquals(0.0, config.gameplay().bosses().timeTyrant().damageMultiplier());
    }

    @Test
    void bosses_multiplierOverMax_revertsToDefault(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.bosses.time_tyrant]\n" +
            "health_multiplier = 11.0\n" +
            "damage_multiplier = 50.0\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);

        assertEquals(ConfigDefaults.BOSS_DEFAULTS, config.gameplay().bosses().timeTyrant());
    }

    @Test
    void bosses_multiplierNegative_revertsToDefault(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.bosses.entropy_keeper]\n" +
            "health_multiplier = -1.0\n" +
            "damage_multiplier = -0.5\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);

        assertEquals(ConfigDefaults.BOSS_DEFAULTS, config.gameplay().bosses().entropyKeeper());
    }

    @Test
    void bosses_nonFiniteMultiplier_revertsToDefault(@TempDir Path tmp) throws IOException {
        // TOML spells these nan / inf; night-config parses them as Double.
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.bosses.temporal_phantom]\n" +
            "health_multiplier = nan\n" +
            "damage_multiplier = inf\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);

        assertEquals(ConfigDefaults.BOSS_DEFAULTS, config.gameplay().bosses().temporalPhantom());
    }

    @Test
    void bosses_integerLiteralIsAccepted(@TempDir Path tmp) throws IOException {
        // TOML distinguishes 2 (integer) from 2.0 (float); the loader reads via
        // Number so both must work.
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.bosses.clockwork_colossus]\n" +
            "health_multiplier = 2\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);

        assertEquals(2.0, config.gameplay().bosses().clockworkColossus().healthMultiplier());
    }

    @Test
    void timeDistortion_missingSection_fallsBackToDefaults(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"), "schema_version = 1\n");

        TimeDistortionSettings settings = ConfigLoader.load(tmp).gameplay().timeDistortion();

        assertEquals(ConfigDefaults.TIME_DISTORTION_DEFAULTS, settings);
        assertEquals(new TimeDistortionSettings(
            true, 3, 4, TimeDistortionSettings.Scope.HOSTILE_MOBS,
            true, 1.0f, 3.0f, 4.5f, 1
        ), settings);
    }

    @Test
    void timeDistortion_validCustomValues_areReturnedVerbatim(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.time_distortion]\n" +
            "enabled = false\n" +
            "normal_slowness_level = 2\n" +
            "enhanced_slowness_level = 3\n" +
            "scope = \"all_mobs\"\n" +
            "link_to_time_flow = false\n" +
            "slow_below = 0.8\n" +
            "fast_above = 2.0\n" +
            "very_fast_above = 6.0\n" +
            "very_fast_speed_level = 2\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);

        assertEquals(new TimeDistortionSettings(
            false, 2, 3, TimeDistortionSettings.Scope.ALL_MOBS,
            false, 0.8f, 2.0f, 6.0f, 2
        ), config.gameplay().timeDistortion());
    }

    @Test
    void timeDistortion_invalidFields_fallBackIndependently(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.time_distortion]\n" +
            "normal_slowness_level = 0\n" +
            "enhanced_slowness_level = 2\n" +
            "scope = \"unknown\"\n");

        TimeDistortionSettings settings = ConfigLoader.load(tmp).gameplay().timeDistortion();

        assertEquals(ConfigDefaults.TIME_DISTORTION_DEFAULTS.normalSlownessLevel(), settings.normalSlownessLevel());
        assertEquals(2, settings.enhancedSlownessLevel());
        assertEquals(ConfigDefaults.TIME_DISTORTION_DEFAULTS.scope(), settings.scope());
    }

    @Test
    void timeDistortion_legacyFile_keepsLevelsAndGetsBandDefaults(@TempDir Path tmp) throws IOException {
        // A file written by an older release has the old explicit levels and no band keys.
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.time_distortion]\n" +
            "enabled = true\n" +
            "normal_slowness_level = 4\n" +
            "enhanced_slowness_level = 5\n" +
            "scope = \"hostile_mobs\"\n");

        TimeDistortionSettings settings = ConfigLoader.load(tmp).gameplay().timeDistortion();

        assertEquals(new TimeDistortionSettings(
            true, 4, 5, TimeDistortionSettings.Scope.HOSTILE_MOBS,
            true, 1.0f, 3.0f, 4.5f, 1
        ), settings);
    }

    @Test
    void timeDistortion_nonIncreasingBounds_fallBackTogether(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.time_distortion]\n" +
            "normal_slowness_level = 2\n" +
            "slow_below = 2.0\n" +
            "fast_above = 2.0\n" +
            "very_fast_above = 5.0\n");

        TimeDistortionSettings settings = ConfigLoader.load(tmp).gameplay().timeDistortion();
        TimeDistortionSettings defaults = ConfigDefaults.TIME_DISTORTION_DEFAULTS;

        assertEquals(defaults.slowBelow(), settings.slowBelow());
        assertEquals(defaults.fastAbove(), settings.fastAbove());
        assertEquals(defaults.veryFastAbove(), settings.veryFastAbove());
        assertEquals(2, settings.normalSlownessLevel());
    }

    @Test
    void timeDistortion_outOfRangeBandValues_fallBack(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.time_distortion]\n" +
            "very_fast_above = 25.0\n" +
            "very_fast_speed_level = 3\n");

        TimeDistortionSettings settings = ConfigLoader.load(tmp).gameplay().timeDistortion();
        TimeDistortionSettings defaults = ConfigDefaults.TIME_DISTORTION_DEFAULTS;

        assertEquals(defaults.veryFastAbove(), settings.veryFastAbove());
        assertEquals(defaults.veryFastSpeedLevel(), settings.veryFastSpeedLevel());
    }

    @Test
    void timeFlow_missingSection_fallsBackToDefaults(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"), "schema_version = 1\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);

        assertEquals(ConfigDefaults.TIME_FLOW_DEFAULTS, config.gameplay().timeFlow());
    }

    @Test
    void timeFlow_validCustomValues_areReturnedVerbatim(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.time_flow]\n" +
            "enabled = false\n" +
            "min_speed = 0.8\n" +
            "max_speed = 2.0\n" +
            "min_duration_ticks = 3000\n" +
            "max_duration_ticks = 12000\n");

        ChronoDawnConfig config = ConfigLoader.load(tmp);

        assertEquals(new TimeFlowSettings(false, 0.8f, 2.0f, 3000, 12000), config.gameplay().timeFlow());
    }

    @Test
    void timeFlow_invalidSpeedRange_fallsBackToDefaults(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.time_flow]\n" +
            "min_speed = 3.0\n" +
            "max_speed = 1.0\n");

        TimeFlowSettings settings = ConfigLoader.load(tmp).gameplay().timeFlow();

        assertEquals(ConfigDefaults.TIME_FLOW_DEFAULTS.minSpeed(), settings.minSpeed());
        assertEquals(ConfigDefaults.TIME_FLOW_DEFAULTS.maxSpeed(), settings.maxSpeed());
    }

    @Test
    void timeFlow_invalidDurationRange_fallsBackToDefaults(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.time_flow]\n" +
            "min_duration_ticks = 8000\n" +
            "max_duration_ticks = 100\n");

        TimeFlowSettings settings = ConfigLoader.load(tmp).gameplay().timeFlow();

        assertEquals(ConfigDefaults.TIME_FLOW_DEFAULTS.minDurationTicks(), settings.minDurationTicks());
        assertEquals(ConfigDefaults.TIME_FLOW_DEFAULTS.maxDurationTicks(), settings.maxDurationTicks());
    }

    @Test
    void portals_missingSection_fallsBackToDefaults(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"), "schema_version = 1\n");

        assertEquals(ConfigDefaults.PORTAL_DEFAULTS, ConfigLoader.load(tmp).gameplay().portals());
    }

    @Test
    void portals_validCustomValues_areReturnedVerbatim(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.portals]\n" +
            "one_way_until_stabilized = false\n" +
            "allow_reignition_before_stabilization = true\n");

        assertEquals(new PortalSettings(false, true), ConfigLoader.load(tmp).gameplay().portals());
    }

    @Test
    void timeKeeper_missingSection_fallsBackToDefaults(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"), "schema_version = 1\n");
        assertEquals(new TimeKeeperSettings(true, 24000), ConfigLoader.load(tmp).gameplay().timeKeeper());
    }

    @Test
    void timeKeeper_bundledTemplate_matchesDefaults(@TempDir Path tmp) {
        // No file yet, so the loader writes the bundled template and parses it.
        assertEquals(ConfigDefaults.TIME_KEEPER_DEFAULTS, ConfigLoader.load(tmp).gameplay().timeKeeper());
    }

    @Test
    void timeKeeper_validCustomValues_areReturnedVerbatim(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.time_keeper]\n" +
            "restock_enabled = false\n" +
            "restock_interval_ticks = 1728000\n");
        assertEquals(new TimeKeeperSettings(false, 1728000), ConfigLoader.load(tmp).gameplay().timeKeeper());
    }

    @Test
    void timeKeeper_outOfRangeInterval_fallsBackPerKey(@TempDir Path tmp) throws IOException {
        for (int invalid : new int[] {0, 19, 1728001}) {
            Files.writeString(tmp.resolve("chronodawn.toml"),
                "[gameplay.time_keeper]\n" +
                "restock_enabled = false\n" +
                "restock_interval_ticks = " + invalid + "\n");
            assertEquals(new TimeKeeperSettings(false, 24000), ConfigLoader.load(tmp).gameplay().timeKeeper());
        }
    }

    @Test
    void wayside_missingSection_fallsBackToDefaults(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"), "schema_version = 1\n");
        ChronoDawnConfig config = ConfigLoader.load(tmp);
        assertEquals(ConfigDefaults.WAYSIDE_DEFAULTS, config.gameplay().wayside());
    }

    @Test
    void wayside_validCustomValues_areReturnedVerbatim(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.wayside]\n" +
            "sundial_cooldown_ticks = 6000\n" +
            "sundial_effect_duration_ticks = 1200\n" +
            "memorial_cooldown_ticks = 12000\n" +
            "time_well_cooldown_ticks = 6000\n" +
            "watchmaker_camp_cooldown_ticks = 9000\n" +
            "time_cairn_cooldown_ticks = 7000\n" +
            "time_cairn_echo_chance = 0.5\n");
        ChronoDawnConfig config = ConfigLoader.load(tmp);
        assertEquals(new WaysideSettings(6000, 1200, 12000, 6000, 9000, 7000, 0.5f), config.gameplay().wayside());
    }

    @Test
    void wayside_outOfRangeValues_fallBackPerKey(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.wayside]\n" +
            "sundial_cooldown_ticks = 0\n" +
            "sundial_effect_duration_ticks = 2400\n");
        WaysideSettings settings = ConfigLoader.load(tmp).gameplay().wayside();
        assertEquals(ConfigDefaults.WAYSIDE_DEFAULTS.sundialCooldownTicks(), settings.sundialCooldownTicks());
        assertEquals(2400, settings.sundialEffectDurationTicks());
    }

    @Test
    void wayside_tooLongEffect_fallsBack(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.wayside]\n" +
            "sundial_effect_duration_ticks = 72001\n");
        WaysideSettings settings = ConfigLoader.load(tmp).gameplay().wayside();
        assertEquals(ConfigDefaults.WAYSIDE_DEFAULTS.sundialEffectDurationTicks(),
            settings.sundialEffectDurationTicks());
    }

    @Test
    void wayside_badMemorialCooldown_fallsBackAlone(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.wayside]\n" +
            "sundial_cooldown_ticks = 6000\n" +
            "memorial_cooldown_ticks = 1728001\n");
        WaysideSettings settings = ConfigLoader.load(tmp).gameplay().wayside();
        assertEquals(6000, settings.sundialCooldownTicks());
        assertEquals(ConfigDefaults.WAYSIDE_DEFAULTS.memorialCooldownTicks(), settings.memorialCooldownTicks());
    }

    @Test
    void wayside_badTimeWellCooldown_fallsBackAlone(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.wayside]\n" +
            "sundial_cooldown_ticks = 6000\n" +
            "sundial_effect_duration_ticks = 1200\n" +
            "memorial_cooldown_ticks = 12000\n" +
            "time_well_cooldown_ticks = 1728001\n");
        WaysideSettings settings = ConfigLoader.load(tmp).gameplay().wayside();
        assertEquals(6000, settings.sundialCooldownTicks());
        assertEquals(1200, settings.sundialEffectDurationTicks());
        assertEquals(12000, settings.memorialCooldownTicks());
        assertEquals(ConfigDefaults.WAYSIDE_DEFAULTS.timeWellCooldownTicks(), settings.timeWellCooldownTicks());
    }

    @Test
    void wayside_badWatchmakerCampCooldown_fallsBackAlone(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.wayside]\n" +
            "sundial_cooldown_ticks = 6000\n" +
            "sundial_effect_duration_ticks = 1200\n" +
            "memorial_cooldown_ticks = 12000\n" +
            "time_well_cooldown_ticks = 6000\n" +
            "watchmaker_camp_cooldown_ticks = 1728001\n");
        WaysideSettings settings = ConfigLoader.load(tmp).gameplay().wayside();
        assertEquals(6000, settings.sundialCooldownTicks());
        assertEquals(1200, settings.sundialEffectDurationTicks());
        assertEquals(12000, settings.memorialCooldownTicks());
        assertEquals(6000, settings.timeWellCooldownTicks());
        assertEquals(ConfigDefaults.WAYSIDE_DEFAULTS.watchmakerCampCooldownTicks(),
            settings.watchmakerCampCooldownTicks());
    }

    @Test
    void wayside_badTimeCairnCooldown_fallsBackAlone(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.wayside]\n" +
            "sundial_cooldown_ticks = 6000\n" +
            "sundial_effect_duration_ticks = 1200\n" +
            "memorial_cooldown_ticks = 12000\n" +
            "time_well_cooldown_ticks = 6000\n" +
            "watchmaker_camp_cooldown_ticks = 9000\n" +
            "time_cairn_cooldown_ticks = 1728001\n" +
            "time_cairn_echo_chance = 0.5\n");
        WaysideSettings settings = ConfigLoader.load(tmp).gameplay().wayside();
        assertEquals(6000, settings.sundialCooldownTicks());
        assertEquals(1200, settings.sundialEffectDurationTicks());
        assertEquals(12000, settings.memorialCooldownTicks());
        assertEquals(6000, settings.timeWellCooldownTicks());
        assertEquals(9000, settings.watchmakerCampCooldownTicks());
        assertEquals(ConfigDefaults.WAYSIDE_DEFAULTS.timeCairnCooldownTicks(), settings.timeCairnCooldownTicks());
        assertEquals(0.5f, settings.timeCairnEchoChance());
    }

    @Test
    void wayside_badTimeCairnEchoChance_fallsBackAlone(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[gameplay.wayside]\n" +
            "sundial_cooldown_ticks = 6000\n" +
            "sundial_effect_duration_ticks = 1200\n" +
            "memorial_cooldown_ticks = 12000\n" +
            "time_well_cooldown_ticks = 6000\n" +
            "watchmaker_camp_cooldown_ticks = 9000\n" +
            "time_cairn_cooldown_ticks = 7000\n" +
            "time_cairn_echo_chance = 1.5\n");
        WaysideSettings settings = ConfigLoader.load(tmp).gameplay().wayside();
        assertEquals(6000, settings.sundialCooldownTicks());
        assertEquals(1200, settings.sundialEffectDurationTicks());
        assertEquals(12000, settings.memorialCooldownTicks());
        assertEquals(6000, settings.timeWellCooldownTicks());
        assertEquals(9000, settings.watchmakerCampCooldownTicks());
        assertEquals(7000, settings.timeCairnCooldownTicks());
        assertEquals(ConfigDefaults.WAYSIDE_DEFAULTS.timeCairnEchoChance(), settings.timeCairnEchoChance());
    }

    @Test
    void structures_defaults_carryEveryShippedStructure() {
        ChronoDawnConfig.Structures structures = ConfigDefaults.defaults().world().structures();

        assertEquals(new StructureSettings(true, 56, 20, 20005897L), structures.ancientRuins());
        assertEquals(new StructureSettings(true, 30, 15, 8735421890L), structures.forgottenLibrary());
        assertEquals(new StructureSettings(true, 30, 10, 1663542342L), structures.desertClockTower());
        assertEquals(new StructureSettings(true, 48, 24, 928374651L), structures.guardianVault());
        assertEquals(new StructureSettings(true, 56, 28, 837465129L), structures.clockworkDepths());
        assertEquals(new StructureSettings(true, 20, 8, 745182936L), structures.phantomCatacombs());
        assertEquals(new StructureSettings(true, 50, 25, 738291456L), structures.entropyCrypt());
        assertEquals(new StructureSettings(true, 60, 20, 1234567890L), structures.masterClock());
        assertEquals(new StructureSettings(true, 48, 20, 1405827319L), structures.sentinelOutpost());
    }

    @Test
    void structures_missingSections_fallBackToDefaults(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"), "schema_version = 1\n");

        ChronoDawnConfig.Structures structures = ConfigLoader.load(tmp).world().structures();
        for (ManagedStructure structure : ManagedStructure.values()) {
            assertEquals(structure.defaults(), structure.settingsOf(structures), structure.name());
        }
    }

    @Test
    void structures_customValues_areReturnedVerbatim(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.structures.master_clock]\n" +
            "enabled = false\n" +
            "spacing = 120\n" +
            "separation = 40\n" +
            "salt = 42\n");

        ChronoDawnConfig.Structures structures = ConfigLoader.load(tmp).world().structures();

        assertEquals(new StructureSettings(false, 120, 40, 42L), structures.masterClock());
        assertEquals(ConfigDefaults.ENTROPY_CRYPT_DEFAULTS, structures.entropyCrypt(),
            "One structure's section must not disturb another's");
    }

    @Test
    void structures_invalidSpacing_revertsOnlyThatKey(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.structures.guardian_vault]\n" +
            "spacing = 0\n" +
            "separation = 5\n");

        StructureSettings settings = ConfigLoader.load(tmp).world().structures().guardianVault();

        assertEquals(ConfigDefaults.GUARDIAN_VAULT_DEFAULTS.spacing(), settings.spacing());
        assertEquals(5, settings.separation(), "A valid separation must survive an invalid spacing");
    }

    @Test
    void structures_separationAtOrAboveSpacing_revertsSeparation(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.structures.phantom_catacombs]\n" +
            "spacing = 10\n" +
            "separation = 10\n");

        StructureSettings settings = ConfigLoader.load(tmp).world().structures().phantomCatacombs();

        assertEquals(10, settings.spacing());
        assertEquals(ConfigDefaults.PHANTOM_CATACOMBS_DEFAULTS.separation(), settings.separation());
    }

    @Test
    void structures_defaultSeparationAlsoExceedsSpacing_clampsToSpacingMinusOne(@TempDir Path tmp) throws IOException {
        // phantom_catacombs defaults to separation=8, so a spacing of 5 makes both the
        // configured separation (absent here) AND the default fail the [0, spacing) check,
        // forcing the final fallback: spacing - 1.
        Files.writeString(tmp.resolve("chronodawn.toml"),
            "[world.structures.phantom_catacombs]\n" +
            "spacing = 5\n");

        StructureSettings settings = ConfigLoader.load(tmp).world().structures().phantomCatacombs();

        assertEquals(5, settings.spacing());
        assertEquals(4, settings.separation(), "Falls back to spacing - 1 when even the default separation is invalid");
    }

    /**
     * Guards against the bundled template drifting from {@link ConfigDefaults}: the TOML
     * hardcodes every structure's four values a second time, so re-tuning a default in Java
     * without updating this resource would silently ship a template that overrides fresh
     * installs back to the old value while existing installs pick up the new one.
     *
     * <p>Loads the bundled resource through {@link ConfigLoader#load(Path)} itself (not a
     * hand-rolled TOML reader) so this exercises the exact code path a fresh install hits.
     */
    @Test
    void bundledDefaultTemplate_matchesConfigDefaultsForEveryStructure(@TempDir Path tmp) throws IOException {
        try (InputStream in = ConfigLoader.class.getResourceAsStream("/chronodawn-default-config.toml")) {
            assertTrue(in != null, "Bundled default config resource not found");
            Files.copy(in, tmp.resolve("chronodawn.toml"), StandardCopyOption.REPLACE_EXISTING);
        }

        ChronoDawnConfig.Structures structures = ConfigLoader.load(tmp).world().structures();
        for (ManagedStructure structure : ManagedStructure.values()) {
            assertEquals(structure.defaults(), structure.settingsOf(structures),
                structure.name() + ": bundled chronodawn-default-config.toml must match ConfigDefaults");
        }
    }

    @Test
    void biomes_defaultToEnabledWhenAbsentFromConfig(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"), "schema_version = 1\n");

        ChronoDawnConfig.Biomes biomes = ConfigLoader.load(tmp).world().biomes();

        for (ManagedBiome biome : ManagedBiome.configurable()) {
            assertTrue(biome.settingsOf(biomes).enabled(), biome.name() + " must default to enabled");
        }
    }

    @Test
    void biomes_readExplicitDisable(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("chronodawn.toml"), """
            schema_version = 1

            [world.biomes.snowy]
            enabled = false
            """);

        ChronoDawnConfig.Biomes biomes = ConfigLoader.load(tmp).world().biomes();

        assertFalse(ManagedBiome.SNOWY.settingsOf(biomes).enabled(), "snowy was explicitly disabled");
        assertTrue(ManagedBiome.MOUNTAIN.settingsOf(biomes).enabled(), "siblings are unaffected");
    }

    /**
     * Guards the config-key to record-slot seam in {@link ConfigLoader#parseBiomes}: that
     * method builds a 9-component record positionally, so a swapped pair of arguments would
     * silently attribute one biome's disable to another. Every other biome default is
     * identical ({@code enabled = true}), so only a test that disables each key in isolation
     * and checks every sibling stays enabled can catch a transposition.
     */
    @Test
    void biomes_disablingOneKeyAffectsOnlyThatBiome(@TempDir Path tmp) throws IOException {
        for (ManagedBiome target : ManagedBiome.configurable()) {
            Files.writeString(tmp.resolve("chronodawn.toml"), """
                schema_version = 1

                [world.biomes.%s]
                enabled = false
                """.formatted(target.configKey()));

            ChronoDawnConfig.Biomes biomes = ConfigLoader.load(tmp).world().biomes();

            assertFalse(target.settingsOf(biomes).enabled(),
                target.name() + " was explicitly disabled");
            for (ManagedBiome sibling : ManagedBiome.configurable()) {
                if (sibling == target) {
                    continue;
                }
                assertTrue(sibling.settingsOf(biomes).enabled(),
                    "Disabling " + target.name() + " must not affect " + sibling.name());
            }
        }
    }

    @Test
    void bundledDefaultTemplate_hasATableForEveryConfigurableBiome(@TempDir Path tmp) throws IOException {
        try (InputStream in = ConfigLoader.class.getResourceAsStream("/chronodawn-default-config.toml")) {
            assertTrue(in != null, "Bundled default config resource not found");
            Files.copy(in, tmp.resolve("chronodawn.toml"), StandardCopyOption.REPLACE_EXISTING);
        }
        String toml = Files.readString(tmp.resolve("chronodawn.toml"));

        for (ManagedBiome biome : ManagedBiome.configurable()) {
            assertTrue(toml.contains("[world.biomes." + biome.configKey() + "]"),
                biome.name() + ": bundled chronodawn-default-config.toml must declare its table");
        }
        for (ManagedBiome biome : ManagedBiome.values()) {
            if (!biome.isCore()) continue;
            assertFalse(toml.contains("[world.biomes." + biome.configKey() + "]"),
                biome.name() + " is core and must not appear in the bundled config");
        }

        assertEquals(ConfigDefaults.BIOME_DEFAULTS, ConfigLoader.load(tmp).world().biomes(),
            "bundled template must load to exactly ConfigDefaults.BIOME_DEFAULTS");
    }
}
