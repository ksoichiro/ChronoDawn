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
package com.chronodawn.blocks;

import com.chronodawn.core.time.FlowGaugePolicy;
import com.chronodawn.core.time.TimeDistortionPolicy.Band;
import net.minecraft.util.StringRepresentable;

/** What the needle of a Flow Gauge shows. */
public enum FlowGaugeFlow implements StringRepresentable {
    /** Outside the Chrono Dawn dimension there is no flow to measure. */
    STOPPED("stopped", 0),
    SLOW("slow", FlowGaugePolicy.signal(Band.SLOW)),
    NORMAL("normal", FlowGaugePolicy.signal(Band.NORMAL)),
    FAST("fast", FlowGaugePolicy.signal(Band.FAST)),
    VERY_FAST("very_fast", FlowGaugePolicy.signal(Band.VERY_FAST));

    private final String name;
    private final int signal;

    FlowGaugeFlow(String name, int signal) {
        this.name = name;
        this.signal = signal;
    }

    public static FlowGaugeFlow of(Band band) {
        return switch (band) {
            case SLOW -> SLOW;
            case NORMAL -> NORMAL;
            case FAST -> FAST;
            case VERY_FAST -> VERY_FAST;
        };
    }

    /** Comparator output from 0 to 15. */
    public int signal() {
        return signal;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
