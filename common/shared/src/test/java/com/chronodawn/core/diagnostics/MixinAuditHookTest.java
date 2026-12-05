package com.chronodawn.core.diagnostics;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MixinAuditHookTest {
    @Test
    void notRequestedWithoutMarkerOrProperty(@TempDir Path dir) {
        assertFalse(MixinAuditHook.isRequested(dir.resolve(MixinAuditHook.MARKER_FILE)));
    }

    @Test
    void requestedByMarkerFile(@TempDir Path dir) throws IOException {
        Path marker = dir.resolve(MixinAuditHook.MARKER_FILE);
        Files.writeString(marker, "x");
        assertTrue(MixinAuditHook.isRequested(marker));
    }

    @Test
    void requestedBySystemProperty(@TempDir Path dir) {
        System.setProperty(MixinAuditHook.PROPERTY, "true");
        try {
            assertTrue(MixinAuditHook.isRequested(dir.resolve(MixinAuditHook.MARKER_FILE)));
        } finally {
            System.clearProperty(MixinAuditHook.PROPERTY);
        }
    }
}
