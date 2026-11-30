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
package com.chronodawn.core.diagnostics;

import com.chronodawn.ChronoDawn;
import dev.architectury.event.events.common.LifecycleEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.spongepowered.asm.mixin.MixinEnvironment;

/**
 * Forces every Mixin to be applied when the production smoke test asks for it.
 *
 * <p>A Mixin is only applied when its target class is loaded. A dedicated server that just starts
 * and stops never loads some targets, so a wrong target or a remap failure in the production JAR
 * would go unnoticed. {@link MixinEnvironment#audit()} force-loads every target that no class load
 * has reached yet, and reports the ones that fail through the {@code mixin.audit} logger.
 *
 * <p>The audit runs only when the system property {@value #PROPERTY} is {@code true} or the marker
 * file {@value #MARKER_FILE} exists in the working directory. {@code prodSmokeTest} writes the
 * marker into its server directory, because the shared Gradle scripts cannot pass JVM arguments
 * per project. Normal play and development runs never have either.
 */
public final class MixinAuditHook {
    public static final String PROPERTY = "chronodawn.mixinAudit";
    public static final String MARKER_FILE = "chronodawn-mixin-audit";

    private MixinAuditHook() {
    }

    public static void register() {
        if (!isRequested(Paths.get(MARKER_FILE))) {
            return;
        }
        // The audit runs synchronously on the server thread before the first tick, so the smoke
        // test's "stop" command cannot be handled until it has finished and logged its result.
        LifecycleEvent.SERVER_STARTING.register(server -> runAudit());
    }

    static boolean isRequested(Path marker) {
        return Boolean.getBoolean(PROPERTY) || Files.exists(marker);
    }

    private static void runAudit() {
        ChronoDawn.LOGGER.info("Running Mixin audit (force-applying all Mixins)");
        try {
            MixinEnvironment.getCurrentEnvironment().audit();
            ChronoDawn.LOGGER.info("Mixin audit finished");
        } catch (Throwable t) {
            // A failed injection in a required config surfaces here. Log it as an ERROR so the
            // smoke test's log check fails the run.
            ChronoDawn.LOGGER.error("Mixin audit failed", t);
        }
    }
}
