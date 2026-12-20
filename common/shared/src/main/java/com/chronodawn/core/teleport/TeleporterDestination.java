package com.chronodawn.core.teleport;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

/**
 * Pure destination and landing rules for the Clock Tower Teleporter.
 *
 * Split out of TeleporterChargingHandler so the rules can be unit tested without a
 * ServerLevel, a ServerPlayer or a registry bootstrap. Block solidity is passed in as a
 * predicate, so the caller decides how a position is looked up.
 */
public final class TeleporterDestination {
    /** Vertical distance between the UP and DOWN teleporters of one Clock Tower. */
    static final int FLOOR_HEIGHT = 8;

    private TeleporterDestination() {
    }

    /**
     * Compute the teleporter block the player is sent to.
     *
     * A DOWN teleporter uses the target stored in its block entity. When there is none, it
     * falls back to the block {@link #FLOOR_HEIGHT} below. Any other direction is treated as UP
     * and goes {@link #FLOOR_HEIGHT} above.
     *
     * @param teleporterPos the teleporter the player charged
     * @param direction     "UP" or "DOWN"
     * @param storedTarget  the target stored in the teleporter's block entity, or null when there
     *                      is no block entity or no stored target. Only read for DOWN.
     */
    public static BlockPos targetPos(BlockPos teleporterPos, String direction, BlockPos storedTarget) {
        if (direction.equals("DOWN")) {
            if (storedTarget != null) {
                return storedTarget;
            }
            return teleporterPos.offset(0, -FLOOR_HEIGHT, 0);
        }
        return teleporterPos.offset(0, FLOOR_HEIGHT, 0);
    }

    /**
     * Find where the player lands next to the target teleporter.
     *
     * Candidates are checked in a fixed order at floor level (2 blocks in the cardinal
     * directions, then the diagonals, then the adjacent blocks), and the first one with a solid
     * block below and two non-solid blocks for the body wins. When none fits, the player lands
     * 2 blocks east of the target even though that spot is not safe.
     *
     * @param targetPos      the target teleporter block
     * @param isDownTeleport true for a DOWN teleport (lands 1 block below the UP teleporter, which
     *                       sits 2 blocks above the floor), false for UP (lands 3 blocks below the
     *                       DOWN teleporter)
     * @param isSolid        whether the block at a position is solid
     * @return the player's feet position
     */
    public static Vec3 safeLandingPosition(BlockPos targetPos, boolean isDownTeleport, Predicate<BlockPos> isSolid) {
        int floorOffset = isDownTeleport ? -1 : -3;

        BlockPos[] candidateOffsets = {
            targetPos.offset(2, floorOffset, 0),   // 2 blocks east at floor level
            targetPos.offset(-2, floorOffset, 0),  // 2 blocks west at floor level
            targetPos.offset(0, floorOffset, 2),   // 2 blocks south at floor level
            targetPos.offset(0, floorOffset, -2),  // 2 blocks north at floor level
            targetPos.offset(1, floorOffset, 1),   // 1 block southeast at floor level
            targetPos.offset(-1, floorOffset, -1), // 1 block northwest at floor level
            targetPos.offset(1, floorOffset, -1),  // 1 block northeast at floor level
            targetPos.offset(-1, floorOffset, 1),  // 1 block southwest at floor level
            targetPos.offset(1, floorOffset, 0),   // 1 block east (closer) at floor level
            targetPos.offset(-1, floorOffset, 0),  // 1 block west (closer) at floor level
            targetPos.offset(0, floorOffset, 1),   // 1 block south (closer) at floor level
            targetPos.offset(0, floorOffset, -1),  // 1 block north (closer) at floor level
        };

        for (BlockPos candidate : candidateOffsets) {
            if (isSafeLandingPosition(candidate, isSolid)) {
                // candidate is already at floor level, so its Y is the feet position
                return new Vec3(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5);
            }
        }

        double fallbackY = isDownTeleport ? targetPos.getY() - 1.0 : targetPos.getY() - 3.0;
        return new Vec3(targetPos.getX() + 2.5, fallbackY, targetPos.getZ() + 0.5);
    }

    /**
     * A position is safe when the block below is solid and the two blocks for the player's body
     * are not.
     */
    static boolean isSafeLandingPosition(BlockPos pos, Predicate<BlockPos> isSolid) {
        if (!isSolid.test(pos.below())) {
            return false;
        }
        for (int i = 0; i < 2; i++) {
            if (isSolid.test(pos.above(i))) {
                return false;
            }
        }
        return true;
    }
}
