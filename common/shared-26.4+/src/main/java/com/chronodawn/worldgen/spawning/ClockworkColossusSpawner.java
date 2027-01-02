package com.chronodawn.worldgen.spawning;

import com.chronodawn.ChronoDawn;
import com.chronodawn.data.BossSpawnData;
import com.chronodawn.compat.CompatSavedData;
import com.chronodawn.entities.bosses.ClockworkColossusEntity;
import com.chronodawn.registry.ModBlocks;
import com.chronodawn.registry.ModEntities;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.Identifier;
import com.chronodawn.compat.CompatResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.block.entity.SignTextSlot;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clockwork Colossus Spawner
 *
 * Manages spawning of Clockwork Colossus entity in Clockwork Depths structure.
 *
 * Spawn Conditions:
 * - Location: Clockwork Depths Engine Room (ChronoDawn dimension)
 * - Trigger: Player enters within 20 blocks of the spawn marker
 * - Max per structure: 1
 * - Persistence: Uses SavedData to prevent duplicate spawning after server restart
 *
 * Implementation Strategy:
 * - Uses server tick event to check for Clockwork Depths structures
 * - Searches for Structure Void marker block in engine room
 * - Uses SavedData to persist spawn state across server restarts
 * - Spawns Clockwork Colossus when player approaches marker
 * - Spawn position: 3 blocks above marker, 7 blocks away from center
 *
 * NBT Setup Required:
 * - Place multiple Clockwork Blocks (chronodawn:clockwork_block) at desired spawn positions
 * - The boss will spawn on top of the selected Clockwork Block (Y+1)
 * - Recommended: 3-5 Clockwork Blocks around the room
 * - Clockwork Blocks are visible and thematic, fitting the structure's aesthetic
 *
 * Reference: T235 - Clockwork Colossus implementation
 */
public class ClockworkColossusSpawner {
    private static final Identifier CLOCKWORK_DEPTHS_ID = CompatResourceLocation.create(
        ChronoDawn.MOD_ID,
        "clockwork_depths"
    );

    // Track registered engine rooms (bounding boxes from BossRoomProtectionProcessor) (per-server runtime cache)
    // Key: dimension ID, Value: Set of bounding boxes
    private static final Map<Identifier, Set<net.minecraft.world.level.levelgen.structure.BoundingBox>> engineRooms = new ConcurrentHashMap<>();

    // Cache found markers to avoid repeated expensive searches (per-server runtime cache)
    // Key: dimension ID, Value: Map of structure identifier → marker positions (T430: dimension isolation)
    private static final Map<Identifier, Map<BlockPos, List<BlockPos>>> cachedMarkers = new ConcurrentHashMap<>();

    // Track chunks we've already searched (to avoid re-scanning) (per-server runtime cache)
    // Key: dimension ID, Value: Map of chunk position → timestamp (T430: dimension isolation)
    private static final Map<Identifier, Map<ChunkPos, Long>> searchedChunks = new ConcurrentHashMap<>();
    private static final long SEARCH_CACHE_DURATION_MS = 300000; // Cache for 5 minutes

    // Markers of rooms already scanned. Signs never move, so a found result stays valid. Cleared when a level
    // loads because the statics outlive an integrated server and a new world can reuse the same coordinates.
    private static final Map<net.minecraft.world.level.levelgen.structure.BoundingBox, List<BlockPos>> roomMarkerCache =
        new ConcurrentHashMap<>();

    // Check interval (in ticks) - check every 10 seconds to reduce load
    private static final int CHECK_INTERVAL = 200;
    private static int tickCounter = 0;

    // Distance threshold for player proximity spawning
    private static final double SPAWN_DISTANCE = 20.0;

    /**
     * Initialize Clockwork Colossus spawning system.
     * Register event listeners for structure generation and player proximity.
     */
    public static void register() {
        // Use server tick event to check for Clockwork Depths structures
        TickEvent.SERVER_POST.register(server -> {
            for (ServerLevel level : server.getAllLevels()) {
                checkAndSpawnColossus(level);
            }
        });

        LifecycleEvent.SERVER_LEVEL_LOAD.register(level -> {
            if (level instanceof ServerLevel serverLevel) {
                roomMarkerCache.clear();
                restoreEngineRooms(serverLevel);
                ChronoDawn.LOGGER.debug("Clockwork Colossus Spawner initialized for dimension: {}", serverLevel.dimension().identifier());
            }
        });

        ChronoDawn.LOGGER.debug("Registered ClockworkColossusSpawner");
    }

    /**
     * Check for Clockwork Depths structures and spawn Clockwork Colossus if player is nearby.
     * This is called every server tick.
     *
     * @param level The ServerLevel to check
     */
    public static void checkAndSpawnColossus(ServerLevel level) {
        // Only process Chrono Dawn dimension (Clockwork Depths only spawns there)
        if (!level.dimension().equals(com.chronodawn.registry.ModDimensions.CHRONO_DAWN_DIMENSION)) {
            return;
        }

        Identifier dimensionId = level.dimension().identifier();

        // Increment tick counter
        tickCounter++;
        if (tickCounter < CHECK_INTERVAL) {
            return;
        }
        tickCounter = 0;

        // Fetched after the interval check so the saved data lookup does not run every tick
        BossSpawnData data = CompatSavedData.computeIfAbsent(
            level.getDataStorage(),
            BossSpawnData::new,
            BossSpawnData::load,
            BossSpawnData.getDataName()
        );

        // Only process if there are players in the dimension
        if (level.players().isEmpty()) {
            return;
        }

        // Check if any player is inside a registered engine room
        Set<net.minecraft.world.level.levelgen.structure.BoundingBox> rooms = engineRooms.get(dimensionId);
        if (rooms == null || rooms.isEmpty()) {
            restoreLegacyEngineRooms(level);
            rooms = engineRooms.get(dimensionId);
            if (rooms == null || rooms.isEmpty()) {
                return;
            }
        }

        for (var player : level.players()) {
            BlockPos playerPos = player.blockPosition();

            // Check if player is inside any engine room
            for (net.minecraft.world.level.levelgen.structure.BoundingBox room : rooms) {
                if (room.isInside(playerPos)) {

                    // Use room center as structure identifier for caching
                    BlockPos roomCenter = new BlockPos(
                        (room.minX() + room.maxX()) / 2,
                        (room.minY() + room.maxY()) / 2,
                        (room.minZ() + room.maxZ()) / 2
                    );

                    // Check if we've already spawned in this room (check persisted data)
                    if (data.hasClockworkColossusStructureSpawned(roomCenter)) {
                        continue;
                    }

                    // Search for markers in this engine room
                    List<BlockPos> markerPositions = findEngineRoomMarkersInBoundingBox(level, room);

                    if (markerPositions.isEmpty()) {
                        continue;
                    }

                    // Check if player is within spawn distance of any marker
                    boolean playerNearby = false;

                    for (BlockPos marker : markerPositions) {
                        // 26.2: BlockPos#getCenter() removed; use Vec3.atCenterOf(BlockPos)
                        double distance = player.position().distanceTo(Vec3.atCenterOf(marker));
                        if (distance <= SPAWN_DISTANCE) {
                            playerNearby = true;
                            break;
                        }
                    }

                    if (!playerNearby) {
                        continue;
                    }

                    // Mark this room as spawned (persisted to disk)
                    data.markClockworkColossusStructureSpawned(roomCenter);
                    ChronoDawn.LOGGER.debug("Spawning Clockwork Colossus in engine room at {}", roomCenter);

                    // Spawn Clockwork Colossus
                    spawnClockworkColossusAtEngineRoom(level, markerPositions);
                    break; // Only spawn once per player check
                }
            }
        }
    }

    /**
     * Find all markers (Signs with "DANGER!!" text) within a specific engine room bounding box.
     *
     * @param level The ServerLevel
     * @param room The engine room bounding box
     * @return List of marker positions
     */
    private static List<BlockPos> findEngineRoomMarkersInBoundingBox(ServerLevel level, net.minecraft.world.level.levelgen.structure.BoundingBox room) {
        List<BlockPos> cached = roomMarkerCache.get(room);
        if (cached != null) {
            return cached;
        }

        List<BlockPos> markers = scanEngineRoomMarkers(level, room);
        if (markers == null) {
            // Part of the room is not loaded yet, so the result would be incomplete. Do not cache it
            return List.of();
        }
        if (!markers.isEmpty()) {
            roomMarkerCache.put(room, markers);
        }
        return markers;
    }

    /**
     * Collect the block entities inside the room from the loaded chunks' own block entity maps.
     * This replaces a getBlockEntity call for every position of the box.
     *
     * @return the block entities, or null when a chunk overlapping the room is not loaded
     */
    private static Map<BlockPos, net.minecraft.world.level.block.entity.BlockEntity> loadedBlockEntitiesIn(
            ServerLevel level, net.minecraft.world.level.levelgen.structure.BoundingBox room) {
        Map<BlockPos, net.minecraft.world.level.block.entity.BlockEntity> result = new HashMap<>();
        for (int cx = room.minX() >> 4; cx <= room.maxX() >> 4; cx++) {
            for (int cz = room.minZ() >> 4; cz <= room.maxZ() >> 4; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    return null;
                }
                for (var entry : chunk.getBlockEntities().entrySet()) {
                    if (room.isInside(entry.getKey())) {
                        result.put(entry.getKey(), entry.getValue());
                    }
                }
            }
        }
        return result;
    }

    private static List<BlockPos> scanEngineRoomMarkers(ServerLevel level, net.minecraft.world.level.levelgen.structure.BoundingBox room) {
        List<BlockPos> markers = new ArrayList<>();

        var blockEntities = loadedBlockEntitiesIn(level, room);
        if (blockEntities == null) {
            return null;
        }
        for (var scanned : blockEntities.entrySet()) {
            BlockPos pos = scanned.getKey();
            var blockEntity = scanned.getValue();
            if (blockEntity instanceof net.minecraft.world.level.block.entity.SignBlockEntity sign) {
                boolean isDangerSign = false;

                var frontText = sign.getText(SignTextSlot.FRONT);
                for (int i = 0; i < 4; i++) {
                    String lineText = frontText.getMessages(false).get(i).getString();
                    if (lineText.contains("DANGER!!")) {
                        isDangerSign = true;
                        break;
                    }
                }

                if (isDangerSign) {
                    markers.add(pos.immutable());
                }
            }
        }

        return markers;
    }
    /**
     * Check if a chunk contains a Clockwork Depths structure.
     *
     * @param level The ServerLevel to check
     * @param chunkPos The chunk position to check
     * @return true if the chunk contains a Clockwork Depths
     */
    private static boolean hasClockworkDepths(ServerLevel level, ChunkPos chunkPos) {
        var structureManager = level.structureManager();

        for (var entry : structureManager.getAllStructuresAt(chunkPos.getWorldPosition()).entrySet()) {
            Structure structure = entry.getKey();

            var structureLocation = level.registryAccess()
                .lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE)
                .getKey(structure);

            if (structureLocation != null && structureLocation.equals(CLOCKWORK_DEPTHS_ID)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Find all engine room spawn markers (Signs with "DANGER!!" text) in Clockwork Depths.
     *
     * The NBT should contain multiple Crimson Signs with "DANGER!!" text at desired spawn positions.
     * Only searches within registered engine room bounding boxes.
     *
     * @param level The ServerLevel to search in
     * @param chunkPos The chunk position containing the structure
     * @return List of marker positions (empty if none found)
     */
    private static List<BlockPos> findEngineRoomMarkers(ServerLevel level, ChunkPos chunkPos) {
        long startTime = System.nanoTime();

        List<BlockPos> markers = new ArrayList<>();
        Identifier dimensionId = level.dimension().identifier();

        // Get registered engine rooms for this dimension
        Set<net.minecraft.world.level.levelgen.structure.BoundingBox> rooms = engineRooms.get(dimensionId);
        if (rooms == null || rooms.isEmpty()) {
            return markers;
        }

        // Find engine rooms that intersect with this chunk
        int chunkMinX = chunkPos.getMinBlockX();
        int chunkMaxX = chunkPos.getMaxBlockX();
        int chunkMinZ = chunkPos.getMinBlockZ();
        int chunkMaxZ = chunkPos.getMaxBlockZ();

        for (net.minecraft.world.level.levelgen.structure.BoundingBox room : rooms) {
            // Check if this room intersects with the chunk
            if (room.maxX() < chunkMinX || room.minX() > chunkMaxX ||
                room.maxZ() < chunkMinZ || room.minZ() > chunkMaxZ) {
                continue; // Room doesn't intersect this chunk
            }

            // Search for signs with "DANGER!!" text within this bounding box
            for (BlockPos pos : BlockPos.betweenClosed(room.minX(), room.minY(), room.minZ(),
                                                        room.maxX(), room.maxY(), room.maxZ())) {
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof net.minecraft.world.level.block.entity.SignBlockEntity sign) {
                    boolean isDangerSign = false;

                    var frontText = sign.getText(SignTextSlot.FRONT);
                    for (int i = 0; i < 4; i++) {
                        String lineText = frontText.getMessages(false).get(i).getString();
                        if (lineText.contains("DANGER!!")) {
                            isDangerSign = true;
                            break;
                        }
                    }

                    if (isDangerSign) {
                        markers.add(pos.immutable());
                    }
                }
            }
        }

        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;

        if (durationMs > 100) {
            ChronoDawn.LOGGER.warn("Clockwork Depths marker search took {}ms at chunk {} - found {} markers",
                durationMs, chunkPos, markers.size());
        } else {
            ChronoDawn.LOGGER.debug("Clockwork Depths marker search took {}ms at chunk {} - found {} markers",
                durationMs, chunkPos, markers.size());
        }

        return markers;
    }

    /**
     * Check if any player is within the specified distance of the given position.
     *
     * @param level The ServerLevel to check
     * @param pos The position to check around
     * @param distance The distance threshold
     * @return true if a player is nearby
     */
    private static boolean isPlayerNearby(ServerLevel level, BlockPos pos, double distance) {
        for (var player : level.players()) {
            if (player.blockPosition().distSqr(pos) <= distance * distance) {
                return true;
            }
        }
        return false;
    }

    /**
     * Spawn a Clockwork Colossus at the Engine Room.
     * Randomly selects one of the marker positions and spawns on top of it (Y+1).
     *
     * @param level The ServerLevel to spawn in
     * @param markerPositions List of spawn marker positions (Clockwork Block positions)
     */
    private static void spawnClockworkColossusAtEngineRoom(ServerLevel level, List<BlockPos> markerPositions) {
        if (markerPositions.isEmpty()) {
            ChronoDawn.LOGGER.warn("No spawn markers found. Cannot spawn Clockwork Colossus.");
            return;
        }

        // Randomly select one marker position
        BlockPos selectedMarker = markerPositions.get(level.getRandom().nextInt(markerPositions.size()));

        // Check if a Clockwork Colossus already exists near this position
        if (isColossusNearby(level, selectedMarker)) {
            return;
        }

        // Spawn at sign position (signs are placed at ground level)
        // For wall signs, spawn at the block in front of the sign
        var signBlock = level.getBlockState(selectedMarker);
        BlockPos spawnPos = selectedMarker;

        // If it's a wall sign, get the position in front of it
        if (signBlock.getBlock() instanceof net.minecraft.world.level.block.WallSignBlock) {
            var facing = signBlock.getValue(net.minecraft.world.level.block.WallSignBlock.FACING);
            // Wall sign's facing is the direction it faces OUT from the wall
            // So we spawn in that direction (in front of the sign)
            spawnPos = selectedMarker.relative(facing);
        }

        // Find valid spawn position (air with solid ground beneath)
        var blockAtSpawn = level.getBlockState(spawnPos);
        if (!blockAtSpawn.isAir()) {
            spawnPos = findValidSpawnPosition(level, spawnPos);
        }

        // Create and spawn Clockwork Colossus
        ClockworkColossusEntity colossus = ModEntities.CLOCKWORK_COLOSSUS.get().create(level, net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
        if (colossus != null) {
            // In 1.21.5, use setPos + setYRot/setXRot instead of moveTo
            colossus.setPos(
                spawnPos.getX() + 0.5,
                spawnPos.getY(),
                spawnPos.getZ() + 0.5
            );
            colossus.setYRot(level.getRandom().nextFloat() * 360.0f); // Random rotation
            colossus.setXRot(0.0f);

            colossus.finalizeSpawn(
                level,
                level.getCurrentDifficultyAt(spawnPos),
                EntitySpawnReason.STRUCTURE,
                null
            );

            level.addFreshEntity(colossus);

            ChronoDawn.LOGGER.debug(
                "Clockwork Colossus spawned at [{}, {}, {}]",
                spawnPos.getX(), spawnPos.getY(), spawnPos.getZ()
            );
        } else {
            ChronoDawn.LOGGER.error("Failed to create Clockwork Colossus entity");
        }
    }

    /**
     * Check if a Clockwork Colossus already exists near the given position.
     *
     * @param level The ServerLevel to check
     * @param pos The position to check around
     * @return true if a Clockwork Colossus is nearby
     */
    private static boolean isColossusNearby(ServerLevel level, BlockPos pos) {
        double searchRadius = 50.0;
        var nearbyColossuses = level.getEntitiesOfClass(
            ClockworkColossusEntity.class,
            new net.minecraft.world.phys.AABB(pos).inflate(searchRadius)
        );
        return !nearbyColossuses.isEmpty();
    }

    /**
     * Find a valid spawn position near the given position.
     * Looks for an air block with solid ground beneath.
     *
     * @param level The ServerLevel to check
     * @param startPos The starting position to search from
     * @return A valid spawn position
     */
    private static BlockPos findValidSpawnPosition(ServerLevel level, BlockPos startPos) {
        // Search downward up to 10 blocks
        for (int i = 0; i < 10; i++) {
            BlockPos checkPos = startPos.below(i);

            // Check if this is a valid spawn position (air with solid ground)
            if (level.getBlockState(checkPos).isAir() &&
                !level.getBlockState(checkPos.below()).isAir()) {
                return checkPos;
            }
        }

        // If no valid position found, return original position
        return startPos;
    }

    /**
     * Cache found markers for future lookups.
     * T430: Now dimension-aware to prevent cross-dimension cache collisions.
     *
     * @param dimensionId The dimension ID
     * @param markers List of marker positions found in a structure
     */
    private static void cacheMarkers(Identifier dimensionId, List<BlockPos> markers) {
        if (markers.isEmpty()) return;

        // Initialize dimension map if needed
        cachedMarkers.putIfAbsent(dimensionId, new ConcurrentHashMap<>());
        Map<BlockPos, List<BlockPos>> dimensionCache = cachedMarkers.get(dimensionId);

        // Use first marker as key
        BlockPos key = markers.stream()
            .min((a, b) -> {
                int cmp = Integer.compare(a.getX(), b.getX());
                if (cmp != 0) return cmp;
                cmp = Integer.compare(a.getY(), b.getY());
                if (cmp != 0) return cmp;
                return Integer.compare(a.getZ(), b.getZ());
            })
            .orElse(markers.get(0));

        dimensionCache.put(key, new ArrayList<>(markers));
    }

    /**
     * Get cached markers for a chunk (if any).
     * T430: Now dimension-aware to prevent cross-dimension cache collisions.
     *
     * @param dimensionId The dimension ID
     * @param chunkPos Chunk position
     * @return List of marker positions, or null if not cached
     */
    private static List<BlockPos> getCachedMarkersForChunk(Identifier dimensionId, ChunkPos chunkPos) {
        Map<BlockPos, List<BlockPos>> dimensionCache = cachedMarkers.get(dimensionId);
        if (dimensionCache == null) {
            return null;
        }

        // Check if any cached marker set has markers in this chunk
        for (List<BlockPos> markers : dimensionCache.values()) {
            for (BlockPos marker : markers) {
                int markerChunkX = marker.getX() >> 4;
                int markerChunkZ = marker.getZ() >> 4;

                if (markerChunkX == chunkPos.x() && markerChunkZ == chunkPos.z()) {
                    return markers;
                }
            }
        }

        return null;
    }

    /**
     * Register an engine room bounding box from BossRoomProtectionProcessor.
     * Called when a Clockwork Depths engine room is detected during worldgen.
     *
     * @param level The ServerLevel containing the engine room
     * @param boundingBox The bounding box of the engine room
     */
    public static void registerEngineRoom(ServerLevel level, net.minecraft.world.level.levelgen.structure.BoundingBox boundingBox) {
        Identifier dimensionId = level.dimension().identifier();
        engineRooms.putIfAbsent(dimensionId, ConcurrentHashMap.newKeySet());
        Set<net.minecraft.world.level.levelgen.structure.BoundingBox> rooms = engineRooms.get(dimensionId);
        rooms.add(boundingBox);

        BossSpawnData data = CompatSavedData.computeIfAbsent(
            level.getDataStorage(),
            BossSpawnData::new,
            BossSpawnData::load,
            BossSpawnData.getDataName()
        );
        data.registerClockworkColossusEngineRoom(boundingBox);

        ChronoDawn.LOGGER.debug("Registered Clockwork Depths engine room in dimension {}: {}",
            dimensionId, boundingBox);
    }

    private static void restoreEngineRooms(ServerLevel level) {
        BossSpawnData data = CompatSavedData.computeIfAbsent(
            level.getDataStorage(),
            BossSpawnData::new,
            BossSpawnData::load,
            BossSpawnData.getDataName()
        );
        Identifier dimensionId = level.dimension().identifier();
        Set<net.minecraft.world.level.levelgen.structure.BoundingBox> rooms =
            engineRooms.computeIfAbsent(dimensionId, ignored -> ConcurrentHashMap.newKeySet());

        for (BossSpawnData.EngineRoomBounds room : data.getClockworkColossusEngineRooms()) {
            rooms.add(new net.minecraft.world.level.levelgen.structure.BoundingBox(
                room.minX(), room.minY(), room.minZ(), room.maxX(), room.maxY(), room.maxZ()
            ));
        }
    }

    /**
     * Migrates rooms created before their bounds were persisted. Once a player visits a legacy
     * Clockwork Depths structure, its structure bounds become a conservative spawn-search area.
     */
    private static void restoreLegacyEngineRooms(ServerLevel level) {
        for (var player : level.players()) {
            for (var entry : level.structureManager().getAllStructuresAt(player.blockPosition()).entrySet()) {
                Structure structure = entry.getKey();
                Identifier structureId = level.registryAccess()
                    .lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE)
                    .getKey(structure);
                if (CLOCKWORK_DEPTHS_ID.equals(structureId)) {
                    for (long chunkLong : entry.getValue()) {
                        var structureStart = level.structureManager()
                            .getStructureAt(ChunkPos.unpack(chunkLong).getWorldPosition(), structure);
                        if (structureStart != null && !structureStart.getPieces().isEmpty()) {
                            registerEngineRoom(level, structureStart.getBoundingBox());
                            break;
                        }
                    }
                }
            }

            Set<net.minecraft.world.level.levelgen.structure.BoundingBox> rooms =
                engineRooms.get(level.dimension().identifier());
            if (rooms == null || rooms.isEmpty()) {
                registerLegacyEngineRoomFromMarker(level, player.blockPosition());
            }
        }
    }

    /**
     * Structure metadata does not always include the separately placed engine room on Fabric.
     * Its persistent DANGER!! signs provide a reliable migration marker for worlds created
     * before engine-room bounds were saved.
     */
    private static void registerLegacyEngineRoomFromMarker(ServerLevel level, BlockPos playerPos) {
        final int horizontalRadius = 24;
        final int verticalRadius = 12;
        List<BlockPos> markers = new ArrayList<>();

        for (BlockPos pos : BlockPos.betweenClosed(
            playerPos.offset(-horizontalRadius, -verticalRadius, -horizontalRadius),
            playerPos.offset(horizontalRadius, verticalRadius, horizontalRadius)
        )) {
            var blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof net.minecraft.world.level.block.entity.SignBlockEntity sign) {
                for (int line = 0; line < 4; line++) {
                    if (sign.getText(SignTextSlot.FRONT).getMessages(false).get(line).getString().contains("DANGER!!")) {
                        markers.add(pos.immutable());
                        break;
                    }
                }
            }
        }

        if (markers.isEmpty()) {
            return;
        }

        int minX = markers.stream().mapToInt(BlockPos::getX).min().orElse(playerPos.getX()) - 20;
        int minY = markers.stream().mapToInt(BlockPos::getY).min().orElse(playerPos.getY()) - 8;
        int minZ = markers.stream().mapToInt(BlockPos::getZ).min().orElse(playerPos.getZ()) - 20;
        int maxX = markers.stream().mapToInt(BlockPos::getX).max().orElse(playerPos.getX()) + 20;
        int maxY = markers.stream().mapToInt(BlockPos::getY).max().orElse(playerPos.getY()) + 12;
        int maxZ = markers.stream().mapToInt(BlockPos::getZ).max().orElse(playerPos.getZ()) + 20;
        registerEngineRoom(level, new net.minecraft.world.level.levelgen.structure.BoundingBox(
            minX, minY, minZ, maxX, maxY, maxZ
        ));
    }

    /**
     * Reset spawn tracking for a specific world (useful for testing or debugging).
     * T430: Now properly clears dimension-specific caches.
     *
     * @param level The ServerLevel to reset spawn data for
     */
    public static void reset(ServerLevel level) {
        BossSpawnData data = CompatSavedData.computeIfAbsent(
            level.getDataStorage(),
            BossSpawnData::new,
            BossSpawnData::load,
            BossSpawnData.getDataName()
        );
        data.resetClockworkColossus();
        roomMarkerCache.clear();
        tickCounter = 0;

        Identifier dimensionId = level.dimension().identifier();
        engineRooms.remove(dimensionId);
        cachedMarkers.remove(dimensionId);
        searchedChunks.remove(dimensionId);
        ChronoDawn.LOGGER.debug("Clockwork Colossus Spawner reset for dimension: {}", dimensionId);
    }
}
