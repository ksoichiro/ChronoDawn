package com.chronodawn.unit;

import com.chronodawn.items.artifacts.ChronobladeAISkipHandler;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChronobladeAISkipHandlerTest {
    @Test
    void cleanupDropsOnlyExpiredMarks() {
        int before = ChronobladeAISkipHandler.pendingCount();
        ChronobladeAISkipHandler.markForTest(UUID.randomUUID(), 100L);
        ChronobladeAISkipHandler.markForTest(UUID.randomUUID(), 100L);

        // Still inside the window: both kept.
        ChronobladeAISkipHandler.cleanup(100L + ChronobladeAISkipHandler.AI_SKIP_DURATION);
        assertEquals(before + 2, ChronobladeAISkipHandler.pendingCount());

        // One tick past the window: both dropped, so marks cannot pile up.
        ChronobladeAISkipHandler.cleanup(100L + ChronobladeAISkipHandler.AI_SKIP_DURATION + 1);
        assertEquals(before, ChronobladeAISkipHandler.pendingCount());
    }

    @Test
    void meleeMobsNeedTheTargetWithinThreeBlocks() {
        assertTrue(ChronobladeAISkipHandler.isWithinAttackRange(false, 8.9));
        assertFalse(ChronobladeAISkipHandler.isWithinAttackRange(false, 9.0));
        assertFalse(ChronobladeAISkipHandler.isWithinAttackRange(false, 100.0));
    }

    @Test
    void rangedMobsCountTargetsInShootingRange() {
        // 10 blocks away: out of melee reach but inside a bow or crossbow's range.
        assertTrue(ChronobladeAISkipHandler.isWithinAttackRange(true, 100.0));
        assertTrue(ChronobladeAISkipHandler.isWithinAttackRange(true, 399.0));
        assertFalse(ChronobladeAISkipHandler.isWithinAttackRange(true, 400.0));
    }
}
