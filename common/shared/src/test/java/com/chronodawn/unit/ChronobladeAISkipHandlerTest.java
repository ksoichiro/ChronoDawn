package com.chronodawn.unit;

import com.chronodawn.items.artifacts.ChronobladeAISkipHandler;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
