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
package com.chronodawn.neoforge;

import com.chronodawn.ChronoDawn;
import com.chronodawn.entities.bosses.*;
import com.chronodawn.entities.mobs.*;
import com.chronodawn.neoforge.client.ChronoDawnClientNeoForge;
import com.chronodawn.neoforge.event.OverlayPackFinder;
import com.chronodawn.neoforge.gametest.ChronoDawnGameTestsNeoForge;
import com.chronodawn.neoforge.registry.ModLootModifiers;
import com.chronodawn.neoforge.registry.ModParticles;
import com.chronodawn.registry.ModComposting;
import com.chronodawn.registry.ModEntities;
import com.chronodawn.registry.ModItems;
import com.chronodawn.worldgen.processors.BossRoomProtectionProcessor;
import com.chronodawn.worldgen.protection.BlockProtectionHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Main mod class for NeoForge (1.21.5 version).
 *
 * This version includes GameTest registration using the new 1.21.5 registry-based system.
 */
@Mod(ChronoDawn.MOD_ID)
public class ChronoDawnNeoForge {
    private int tickCounter = 0;

    public ChronoDawnNeoForge(IEventBus modEventBus) {
        // 26.4: NeoForge removed FluidType, so there is nothing to register before ChronoDawn.init()

        ChronoDawn.init();

        // Single-call S2C registration: registers the payload type always,
        // and the client receiver only when env is CLIENT.
        com.chronodawn.network.ModNetworking.register();

        // Register particle types (NeoForge-specific)
        ModParticles.register(modEventBus);

        // 26.4: client particle providers are registered through a DeferredRegister, which needs the mod bus
        if (FMLEnvironment.getDist().isClient()) {
            ChronoDawnClientNeoForge.registerParticleProviders(modEventBus);
        }

        // Register loot modifiers (NeoForge-specific)
        ModLootModifiers.register(modEventBus);

        // Register GameTests (1.21.5 registry-based system)
        ChronoDawnGameTestsNeoForge.register(modEventBus);

        // Register entity attributes (NeoForge-specific)
        modEventBus.addListener(this::registerEntityAttributes);

        // Register spawn placements (NeoForge-specific)
        modEventBus.addListener(this::registerSpawnPlacements);

        // Common setup - initialize spawn eggs after entities are registered
        modEventBus.addListener(this::commonSetup);

        // Register the runtime config overlay datapack with the server pack repository.
        // OverlayPackBootstrap.writeOverlay() ran during ChronoDawn.init() above; this
        // event fires later (when PackRepository is constructed for a world load).
        modEventBus.addListener((AddPackFindersEvent event) -> OverlayPackFinder.onAddPackFinders(event));

        // Register server tick event for pending boss room protections
        NeoForge.EVENT_BUS.addListener(this::onServerTick);

        // Register block protection events (breaking and placement)
        NeoForge.EVENT_BUS.addListener(this::onBlockBreak);
        NeoForge.EVENT_BUS.addListener(this::onBlockPlace);

        ChronoDawn.LOGGER.info("ChronoDawn Mod (NeoForge 1.21.5) initialized");
    }

    /**
     * Server tick event handler for NeoForge.
     * Processes pending portal teleports and registers pending boss room protections.
     * Check boss room protections every 100 ticks (5 seconds) instead of every tick to reduce load.
     * Process portal teleports every tick to ensure responsiveness.
     */
    private void onServerTick(ServerTickEvent.Post event) {
        // Process pending portal teleports (every tick, version-specific)
        // CRITICAL: This must run after ALL entity ticks to avoid ConcurrentModificationException
        VersionSpecificServerHelper.processPendingTeleports(event.getServer());

        // Process boss room protections (every 100 ticks)
        tickCounter++;
        if (tickCounter >= 100) {
            tickCounter = 0;
            event.getServer().getAllLevels().forEach(level -> {
                BossRoomProtectionProcessor.registerPendingProtections(level);
            });
        }
    }

    /**
     * Block break event handler for NeoForge.
     * Prevents players from breaking blocks in protected boss rooms.
     */
    private void onBlockBreak(BreakBlockEvent event) {
        var player = event.getPlayer();

        // Allow creative mode players to break anything
        if (player.isCreative()) {
            return;
        }

        // Check if this block is protected (need to cast LevelAccessor to Level)
        if (event.getLevel() instanceof net.minecraft.world.level.Level level) {
            if (BlockProtectionHandler.isProtected(level, event.getPos())) {
                // Display warning message
                // 26.1.2: Player#displayClientMessage(Component, boolean) removed;
                // action-bar case is now sendOverlayMessage(Component)
                player.sendOverlayMessage(
                    Component.translatable("message.chronodawn.boss_room_protected")
                );

                // Cancel block break event
                event.setCanceled(true);
            }
        }
    }

    /**
     * Block place event handler for NeoForge.
     * Prevents players from placing blocks in protected boss rooms.
     */
    private void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        // Only handle player placement
        if (!(event.getEntity() instanceof net.minecraft.world.entity.player.Player player)) {
            return;
        }

        // Allow creative mode players to place anything
        if (player.isCreative()) {
            return;
        }

        // Check if the placement position is protected (need to cast LevelAccessor to Level)
        if (event.getLevel() instanceof net.minecraft.world.level.Level level) {
            if (BlockProtectionHandler.isProtected(level, event.getPos())) {
                // Display warning message
                // 26.1.2: Player#displayClientMessage(Component, boolean) removed;
                // action-bar case is now sendOverlayMessage(Component)
                player.sendOverlayMessage(
                    Component.translatable("message.chronodawn.boss_room_no_placement")
                );

                // Cancel block placement event
                event.setCanceled(true);
            }
        }
    }

    /**
     * Register entity attributes for NeoForge.
     * This is required for all custom living entities to have proper attributes.
     */
    private void registerEntityAttributes(EntityAttributeCreationEvent event) {
        // Boss entities
        event.put(
            ModEntities.TIME_GUARDIAN.get(),
            TimeGuardianEntity.createAttributes().build()
        );

        event.put(
            ModEntities.CHRONOS_WARDEN.get(),
            ChronosWardenEntity.createAttributes().build()
        );

        event.put(
            ModEntities.CLOCKWORK_COLOSSUS.get(),
            ClockworkColossusEntity.createAttributes().build()
        );

        event.put(
            ModEntities.TIME_TYRANT.get(),
            TimeTyrantEntity.createAttributes().build()
        );

        event.put(
            ModEntities.TEMPORAL_PHANTOM.get(),
            TemporalPhantomEntity.createAttributes().build()
        );

        event.put(
            ModEntities.ENTROPY_KEEPER.get(),
            EntropyKeeperEntity.createAttributes().build()
        );

        // Custom mobs
        event.put(
            ModEntities.TEMPORAL_WRAITH.get(),
            TemporalWraithEntity.createAttributes().build()
        );

        event.put(
            ModEntities.CLOCKWORK_SENTINEL.get(),
            ClockworkSentinelEntity.createAttributes().build()
        );

        event.put(
            ModEntities.TIME_KEEPER.get(),
            TimeKeeperEntity.createAttributes().build()
        );

        event.put(
            ModEntities.FLOQ.get(),
            FloqEntity.createAttributes().build()
        );

        event.put(
            ModEntities.TEMPORAL_ECHO_DECOY.get(),
            com.chronodawn.entities.misc.TemporalEchoDecoyEntity.createAttributes().build()
        );

        event.put(
            ModEntities.EPOCH_HUSK.get(),
            EpochHuskEntity.createAttributes().build()
        );

        event.put(
            ModEntities.FORGOTTEN_MINUTE.get(),
            ForgottenMinuteEntity.createAttributes().build()
        );

        event.put(
            ModEntities.CHRONAL_LEECH.get(),
            ChronalLeechEntity.createAttributes().build()
        );

        event.put(
            ModEntities.MOMENT_CREEPER.get(),
            MomentCreeperEntity.createAttributes().build()
        );

        event.put(
            ModEntities.GLIDE_FISH.get(),
            GlideFishEntity.createAttributes().build()
        );

        event.put(
            ModEntities.TIMELINE_STRIDER.get(),
            TimelineStriderEntity.createAttributes().build()
        );

        event.put(
            ModEntities.HOURGLASS_GOLEM.get(),
            HourglassGolemEntity.createAttributes().build()
        );

        event.put(
            ModEntities.SECONDHAND_ARCHER.get(),
            SecondhandArcherEntity.createAttributes().build()
        );

        event.put(
            ModEntities.PARADOX_CRAWLER.get(),
            ParadoxCrawlerEntity.createAttributes().build()
        );

        event.put(
            ModEntities.CHRONO_TURTLE.get(),
            ChronoTurtleEntity.createAttributes().build()
        );

        event.put(
            ModEntities.TIMEBOUND_RABBIT.get(),
            TimeboundRabbitEntity.createAttributes().build()
        );

        event.put(
            ModEntities.PULSE_HOG.get(),
            PulseHogEntity.createAttributes().build()
        );

        event.put(
            ModEntities.SECONDWING_FOWL.get(),
            SecondwingFowlEntity.createAttributes().build()
        );

        event.put(
            ModEntities.TICKING_SHEEP.get(),
            TickingSheepEntity.createAttributes().build()
        );

        event.put(
            ModEntities.CHRONO_BOVINE.get(),
            ChronoBovineEntity.createAttributes().build()
        );

        event.put(
            ModEntities.TEMPORAL_CAPRID.get(),
            TemporalCapridEntity.createAttributes().build()
        );

        event.put(
            ModEntities.CHRONO_URSID.get(),
            ChronoUrsidEntity.createAttributes().build()
        );

        ChronoDawn.LOGGER.debug("Registered entity attributes for NeoForge");
    }

    /**
     * Common setup for NeoForge.
     * Initializes spawn eggs after all entities are registered.
     */
    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // Initialize spawn eggs - must be done after entities are registered
            ModItems.initializeSpawnEggs();
            ChronoDawn.LOGGER.debug("Initialized spawn eggs for NeoForge");

            ModComposting.register();
            ChronoDawn.LOGGER.debug("Initialized composting entries for NeoForge");
        });
    }

    /**
     * Register spawn placements for custom mobs.
     * This allows mobs to spawn in ChronoDawn even in daylight (always daytime dimension).
     *
     * NeoForge uses RegisterSpawnPlacementsEvent instead of direct SpawnPlacements.register() calls.
     */
    private void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        // Temporal Wraith - spawns on ground in daylight (Monster with any light)
        event.register(
            ModEntities.TEMPORAL_WRAITH.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            TemporalWraithEntity::checkTemporalWraithSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Clockwork Sentinel - spawns on ground in daylight (Monster with any light)
        event.register(
            ModEntities.CLOCKWORK_SENTINEL.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            ClockworkSentinelEntity::checkClockworkSentinelSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Time Keeper - spawns on ground in bright areas (Creature/Animal spawn rules)
        event.register(
            ModEntities.TIME_KEEPER.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            TimeKeeperEntity::checkTimeKeeperSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Floq - spawns on ground like animals
        event.register(
            ModEntities.FLOQ.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            FloqEntity::checkFloqSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Epoch Husk - spawns on ground in daylight
        event.register(
            ModEntities.EPOCH_HUSK.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            EpochHuskEntity::checkEpochHuskSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Forgotten Minute - flying mob with no spawn restrictions
        event.register(
            ModEntities.FORGOTTEN_MINUTE.get(),
            SpawnPlacementTypes.NO_RESTRICTIONS,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            ForgottenMinuteEntity::checkForgottenMinuteSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Chronal Leech - spawns on ground in daylight
        event.register(
            ModEntities.CHRONAL_LEECH.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            ChronalLeechEntity::checkChronalLeechSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Moment Creeper - spawns on ground in daylight
        event.register(
            ModEntities.MOMENT_CREEPER.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            MomentCreeperEntity::checkMomentCreeperSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // GlideFish - spawns in water
        event.register(
            ModEntities.GLIDE_FISH.get(),
            SpawnPlacementTypes.IN_WATER,
            Heightmap.Types.OCEAN_FLOOR,
            GlideFishEntity::checkGlideFishSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Timeline Strider - spawns on ground in daylight
        event.register(
            ModEntities.TIMELINE_STRIDER.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            TimelineStriderEntity::checkTimelineStriderSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Hourglass Golem - spawns on ground in daylight
        event.register(
            ModEntities.HOURGLASS_GOLEM.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            HourglassGolemEntity::checkHourglassGolemSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Secondhand Archer - spawns on ground in daylight
        event.register(
            ModEntities.SECONDHAND_ARCHER.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            SecondhandArcherEntity::checkSecondhandArcherSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Paradox Crawler - spawns on ground in daylight
        event.register(
            ModEntities.PARADOX_CRAWLER.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            ParadoxCrawlerEntity::checkParadoxCrawlerSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Chrono Turtle - spawns in water
        event.register(
            ModEntities.CHRONO_TURTLE.get(),
            SpawnPlacementTypes.IN_WATER,
            Heightmap.Types.OCEAN_FLOOR,
            ChronoTurtleEntity::checkChronoTurtleSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Timebound Rabbit - spawns on ground like animals
        event.register(
            ModEntities.TIMEBOUND_RABBIT.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            TimeboundRabbitEntity::checkTimeboundRabbitSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Pulse Hog - spawns on ground like animals
        event.register(
            ModEntities.PULSE_HOG.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            PulseHogEntity::checkPulseHogSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Secondwing Fowl - spawns on ground like animals
        event.register(
            ModEntities.SECONDWING_FOWL.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            SecondwingFowlEntity::checkSecondwingFowlSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Ticking Sheep - spawns on ground like animals
        event.register(
            ModEntities.TICKING_SHEEP.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            TickingSheepEntity::checkTickingSheepSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Chrono Bovine - spawns on ground like animals
        event.register(
            ModEntities.CHRONO_BOVINE.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            ChronoBovineEntity::checkChronoBovineSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Temporal Caprid - spawns on ground like goats
        event.register(
            ModEntities.TEMPORAL_CAPRID.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            TemporalCapridEntity::checkTemporalCapridSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        // Chrono Ursid - spawns on ground like animals (snowy biomes)
        event.register(
            ModEntities.CHRONO_URSID.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            ChronoUrsidEntity::checkChronoUrsidSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );

        ChronoDawn.LOGGER.debug("Registered spawn placements for custom mobs");
    }
}
