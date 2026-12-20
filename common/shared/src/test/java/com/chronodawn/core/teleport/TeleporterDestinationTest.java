package com.chronodawn.core.teleport;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeleporterDestinationTest {
    private static final BlockPos TELEPORTER = new BlockPos(100, 70, -40);
    private static final BlockPos TARGET = new BlockPos(10, 64, 20);

    /** Candidate offsets (x, z) in the order the landing search must try them. */
    private static final List<int[]> CANDIDATE_ORDER = List.of(
        new int[] {2, 0}, new int[] {-2, 0}, new int[] {0, 2}, new int[] {0, -2},
        new int[] {1, 1}, new int[] {-1, -1}, new int[] {1, -1}, new int[] {-1, 1},
        new int[] {1, 0}, new int[] {-1, 0}, new int[] {0, 1}, new int[] {0, -1}
    );

    @Test
    void upGoesEightBlocksAbove() {
        assertEquals(new BlockPos(100, 78, -40), TeleporterDestination.targetPos(TELEPORTER, "UP", null));
    }

    @Test
    void upIgnoresStoredTarget() {
        BlockPos stored = new BlockPos(0, 0, 0);
        assertEquals(new BlockPos(100, 78, -40), TeleporterDestination.targetPos(TELEPORTER, "UP", stored));
    }

    @Test
    void downUsesStoredTarget() {
        BlockPos stored = new BlockPos(103, 60, -37);
        assertEquals(stored, TeleporterDestination.targetPos(TELEPORTER, "DOWN", stored));
    }

    @Test
    void downWithoutStoredTargetGoesEightBlocksBelow() {
        assertEquals(new BlockPos(100, 62, -40), TeleporterDestination.targetPos(TELEPORTER, "DOWN", null));
    }

    @Test
    void downLandsOneBlockBelowTarget() {
        Set<BlockPos> solid = floorUnder(-1);
        Vec3 landing = TeleporterDestination.safeLandingPosition(TARGET, true, solid::contains);
        assertEquals(new Vec3(12.5, 63, 20.5), landing);
    }

    @Test
    void upLandsThreeBlocksBelowTarget() {
        Set<BlockPos> solid = floorUnder(-3);
        Vec3 landing = TeleporterDestination.safeLandingPosition(TARGET, false, solid::contains);
        assertEquals(new Vec3(12.5, 61, 20.5), landing);
    }

    @Test
    void downCandidatesAreTriedInFixedOrder() {
        assertCandidateOrder(true, -1);
    }

    @Test
    void upCandidatesAreTriedInFixedOrder() {
        assertCandidateOrder(false, -3);
    }

    private static void assertCandidateOrder(boolean isDownTeleport, int floorOffset) {
        // Give a floor only to candidate i and the ones after it, so candidate i must win.
        for (int i = 0; i < CANDIDATE_ORDER.size(); i++) {
            Set<BlockPos> solid = new HashSet<>();
            for (int j = i; j < CANDIDATE_ORDER.size(); j++) {
                int[] o = CANDIDATE_ORDER.get(j);
                solid.add(TARGET.offset(o[0], floorOffset - 1, o[1]));
            }
            int[] expected = CANDIDATE_ORDER.get(i);
            Vec3 landing = TeleporterDestination.safeLandingPosition(TARGET, isDownTeleport, solid::contains);
            assertEquals(new Vec3(TARGET.getX() + expected[0] + 0.5, TARGET.getY() + floorOffset,
                TARGET.getZ() + expected[1] + 0.5), landing, "candidate index " + i);
        }
    }

    @Test
    void candidateWithoutSolidGroundIsSkipped() {
        // East candidate has no floor; west has one.
        Set<BlockPos> solid = new HashSet<>();
        solid.add(TARGET.offset(-2, -2, 0));
        Vec3 landing = TeleporterDestination.safeLandingPosition(TARGET, true, solid::contains);
        assertEquals(new Vec3(8.5, 63, 20.5), landing);
    }

    @Test
    void candidateWithSolidFeetBlockIsSkipped() {
        Set<BlockPos> solid = floorUnder(-1);
        solid.add(TARGET.offset(2, -1, 0));
        Vec3 landing = TeleporterDestination.safeLandingPosition(TARGET, true, solid::contains);
        assertEquals(new Vec3(8.5, 63, 20.5), landing);
    }

    @Test
    void candidateWithSolidHeadBlockIsSkipped() {
        Set<BlockPos> solid = floorUnder(-1);
        solid.add(TARGET.offset(2, 0, 0));
        Vec3 landing = TeleporterDestination.safeLandingPosition(TARGET, true, solid::contains);
        assertEquals(new Vec3(8.5, 63, 20.5), landing);
    }

    @Test
    void blockAboveHeadDoesNotMatter() {
        Set<BlockPos> solid = floorUnder(-1);
        solid.add(TARGET.offset(2, 1, 0));
        Vec3 landing = TeleporterDestination.safeLandingPosition(TARGET, true, solid::contains);
        assertEquals(new Vec3(12.5, 63, 20.5), landing);
    }

    @Test
    void downFallsBackWhenNoCandidateFits() {
        Vec3 landing = TeleporterDestination.safeLandingPosition(TARGET, true, pos -> false);
        assertEquals(new Vec3(12.5, 63, 20.5), landing);
    }

    @Test
    void upFallsBackWhenNoCandidateFits() {
        Vec3 landing = TeleporterDestination.safeLandingPosition(TARGET, false, pos -> true);
        assertEquals(new Vec3(12.5, 61, 20.5), landing);
    }

    @Test
    void safeLandingNeedsSolidBelowAndTwoFreeBlocks() {
        BlockPos pos = new BlockPos(0, 10, 0);
        assertTrue(TeleporterDestination.isSafeLandingPosition(pos, p -> p.equals(pos.below())));
        assertFalse(TeleporterDestination.isSafeLandingPosition(pos, p -> false));
        assertFalse(TeleporterDestination.isSafeLandingPosition(pos,
            p -> p.equals(pos.below()) || p.equals(pos)));
        assertFalse(TeleporterDestination.isSafeLandingPosition(pos,
            p -> p.equals(pos.below()) || p.equals(pos.above())));
    }

    /** A full solid floor layer under the landing height, covering every candidate. */
    private static Set<BlockPos> floorUnder(int floorOffset) {
        Set<BlockPos> solid = new HashSet<>();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                solid.add(TARGET.offset(x, floorOffset - 1, z));
            }
        }
        return solid;
    }
}
