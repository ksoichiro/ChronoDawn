package com.chronodawn.core.teleport;

import com.chronodawn.blocks.ClockTowerTeleporterBlock;
import com.chronodawn.registry.ModBlocks;
import com.chronodawn.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles the charging and teleportation logic for Clock Tower Teleporter.
 *
 * Called every tick to check if player is still charging and trigger teleport after 3 seconds.
 * Uses server-side Map to track charging state (no NBT persistence needed for temporary data).
 */
public class TeleporterChargingHandler {
    private static final int CHARGE_DURATION_TICKS = 60; // 3 seconds
    private static final double MAX_DISTANCE = 3.0; // Maximum distance from teleporter while charging

    // Orange color for particles (ChronoDawn theme color #db8813)
    // 1.21.2: DustParticleOptions constructor changed from Vector3f to ARGB int
    // RGB(219, 136, 19) = 0xDB8813, with full alpha (0xFF) = 0xFFDB8813
    private static final DustParticleOptions ORANGE_PARTICLE = new DustParticleOptions(
        0xFFDB8813, // ARGB color (was Vector3f in 1.21.1)
        1.0f // particle size
    );

    // Server-side charging state storage
    private static final Map<UUID, ChargingData> CHARGING_PLAYERS = new ConcurrentHashMap<>();

    /**
     * Data class to hold charging state for a player.
     */
    private static class ChargingData {
        final long startTime;
        final BlockPos teleporterPos;
        final String direction;

        ChargingData(long startTime, BlockPos teleporterPos, String direction) {
            this.startTime = startTime;
            this.teleporterPos = teleporterPos;
            this.direction = direction;
        }
    }

    /**
     * Start charging a teleporter for a player.
     *
     * @param player The player starting the charge
     * @param teleporterPos The position of the teleporter
     * @param direction The teleport direction (UP or DOWN)
     * @param startTime The game time when charging started
     */
    public static void startCharging(ServerPlayer player, BlockPos teleporterPos, String direction, long startTime) {
        CHARGING_PLAYERS.put(player.getUUID(), new ChargingData(startTime, teleporterPos, direction));

        // Immediately show initial charging effects
        ServerLevel level = (ServerLevel) player.level();

        // Initial sound (teleporter charging begins)
        level.playSound(null, teleporterPos, ModSounds.TELEPORTER_CHARGE_START.get(), SoundSource.BLOCKS, 0.8f, 1.5f);

        // Initial particle burst (orange dust particles)
        for (int i = 0; i < 20; i++) {
            double offsetX = (level.getRandom().nextDouble() - 0.5) * 1.5;
            double offsetY = level.getRandom().nextDouble() * 1.5;
            double offsetZ = (level.getRandom().nextDouble() - 0.5) * 1.5;

            level.sendParticles(
                ORANGE_PARTICLE,
                teleporterPos.getX() + 0.5 + offsetX,
                teleporterPos.getY() + 0.5 + offsetY,
                teleporterPos.getZ() + 0.5 + offsetZ,
                1,
                0, 0, 0,
                0.05
            );
        }
    }

    /**
     * Check and update teleporter charging for a player.
     * Called every server tick.
     *
     * @param player The player to check
     */
    public static void tick(ServerPlayer player) {
        ChargingData data = CHARGING_PLAYERS.get(player.getUUID());

        // Check if player is charging
        if (data == null) {
            return;
        }

        ServerLevel level = (ServerLevel) player.level();
        long currentTime = level.getGameTime();
        long elapsedTicks = currentTime - data.startTime;

        // Check if player is still close enough to the teleporter
        double distance = player.position().distanceTo(Vec3.atCenterOf(data.teleporterPos));
        if (distance > MAX_DISTANCE) {
            cancelCharging(player);
            return;
        }

        // Check if player is still holding right-click (using item)
        // This is approximated by checking if they're still using an item or interacting
        // In practice, we'll just check distance and time

        // Spawn particles based on charge progress
        spawnChargingParticles(level, data.teleporterPos, player.position(), elapsedTicks);

        // Play sounds at intervals
        if (elapsedTicks == 20) {
            // 1 second
            level.playSound(null, data.teleporterPos, ModSounds.TELEPORTER_CHARGING.get(), SoundSource.BLOCKS, 0.5f, 1.0f);
        } else if (elapsedTicks == 40) {
            // 2 seconds
            level.playSound(null, data.teleporterPos, ModSounds.TELEPORTER_CHARGING.get(), SoundSource.BLOCKS, 0.7f, 1.2f);
        }

        // Check if charging is complete
        if (elapsedTicks >= CHARGE_DURATION_TICKS) {
            performTeleport(player, level, data.teleporterPos, data.direction);
            cancelCharging(player);
        }
    }

    /**
     * Spawn charging particles based on progress.
     */
    private static void spawnChargingParticles(ServerLevel level, BlockPos teleporterPos, Vec3 playerPos, long elapsedTicks) {
        double progress = Math.min(1.0, elapsedTicks / (double) CHARGE_DURATION_TICKS);

        // Particle count increases with progress (2-3 particles per tick)
        int particleCount = (int) (2 + progress * 3);

        // Orange dust particles spiraling around the teleporter
        for (int i = 0; i < particleCount; i++) {
            double angle = (elapsedTicks + i) * 0.2;
            double radius = 1.0 + progress * 0.5;

            double offsetX = Math.cos(angle) * radius;
            double offsetY = progress * 2.0;
            double offsetZ = Math.sin(angle) * radius;

            level.sendParticles(
                ORANGE_PARTICLE,
                teleporterPos.getX() + 0.5 + offsetX,
                teleporterPos.getY() + 0.5 + offsetY,
                teleporterPos.getZ() + 0.5 + offsetZ,
                1,
                0, 0, 0,
                0.05
            );
        }

        // Add flame particles in final second for more intensity
        if (progress > 0.66) {
            for (int i = 0; i < 2; i++) {
                double offsetX = (level.getRandom().nextDouble() - 0.5) * 0.8;
                double offsetY = level.getRandom().nextDouble() * 1.5;
                double offsetZ = (level.getRandom().nextDouble() - 0.5) * 0.8;

                level.sendParticles(
                    ParticleTypes.FLAME,
                    teleporterPos.getX() + 0.5 + offsetX,
                    teleporterPos.getY() + 0.5 + offsetY,
                    teleporterPos.getZ() + 0.5 + offsetZ,
                    1,
                    0, 0.1, 0,
                    0.02
                );
            }
        }
    }

    /**
     * Perform the actual teleportation.
     */
    private static void performTeleport(ServerPlayer player, ServerLevel level, BlockPos teleporterPos, String direction) {
        BlockState state = level.getBlockState(teleporterPos);

        if (!(state.getBlock() instanceof ClockTowerTeleporterBlock)) {
            return;
        }

        // DOWN teleporters store their target in the BlockEntity; only look it up for DOWN
        BlockPos storedTarget = null;
        if (direction.equals("DOWN")
            && level.getBlockEntity(teleporterPos) instanceof com.chronodawn.blocks.ClockTowerTeleporterBlockEntity be) {
            storedTarget = be.getTargetPos();
        }
        BlockPos targetPos = TeleporterDestination.targetPos(teleporterPos, direction, storedTarget);

        // Find safe landing position near target (offset from teleporter block)
        Vec3 safeLandingPos = TeleporterDestination.safeLandingPosition(
            targetPos, direction.equals("DOWN"), pos -> level.getBlockState(pos).isSolid());

        // Teleport sound and particles at departure
        level.playSound(null, player.blockPosition(), ModSounds.TELEPORTER_WARP.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        level.sendParticles(
            ParticleTypes.PORTAL,
            player.getX(), player.getY() + 1.0, player.getZ(),
            50,
            0.5, 0.5, 0.5,
            0.2
        );

        // Perform teleport to safe landing position
        player.teleportTo(
            safeLandingPos.x,
            safeLandingPos.y,
            safeLandingPos.z
        );

        // Teleport sound and particles at arrival
        level.playSound(null, targetPos, ModSounds.TELEPORTER_WARP.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        level.sendParticles(
            ParticleTypes.PORTAL,
            targetPos.getX() + 0.5, targetPos.getY() + 1.0, targetPos.getZ() + 0.5,
            50,
            0.5, 0.5, 0.5,
            0.2
        );
    }

    /**
     * Cancel charging and clear player data.
     */
    public static void cancelCharging(ServerPlayer player) {
        CHARGING_PLAYERS.remove(player.getUUID());
    }

    /**
     * Check if player is currently charging a teleporter.
     */
    public static boolean isCharging(ServerPlayer player) {
        return CHARGING_PLAYERS.containsKey(player.getUUID());
    }
}
