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
package com.chronodawn.core.time;

import com.chronodawn.config.TimeDistortionSettings;
import com.chronodawn.core.time.TimeDistortionPolicy.Band;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Rules for what the Flow Gauge shows, free of Minecraft types so every version module
 * shares one implementation and it can be tested without bootstrap.
 */
public final class FlowGaugePolicy {
    /** Speed shown while time flow is disabled, when Chrono Dawn time runs like vanilla time. */
    private static final float DISABLED_SPEED = 1.0f;

    private FlowGaugePolicy() {
    }

    /**
     * The band for the measured speed. It shares the bounds of the Time Distortion effect but not
     * its {@code link_to_time_flow} and {@code very_fast_speed_level} switches: those turn off what
     * the speed does to mobs, and a measuring block has to keep showing the speed itself.
     */
    public static Band band(boolean timeFlowEnabled, float timeSpeed, TimeDistortionSettings settings) {
        if (!timeFlowEnabled) {
            return Band.NORMAL;
        }
        if (timeSpeed < settings.slowBelow()) {
            return Band.SLOW;
        }
        if (timeSpeed < settings.fastAbove()) {
            return Band.NORMAL;
        }
        return timeSpeed < settings.veryFastAbove() ? Band.FAST : Band.VERY_FAST;
    }

    /** The last measured speed outlives a config change, so it must not be shown once time flow is off. */
    public static float shownSpeed(boolean timeFlowEnabled, float timeSpeed) {
        return timeFlowEnabled ? timeSpeed : DISABLED_SPEED;
    }

    /**
     * The speed as text with two decimals, cut off instead of rounded: 2.996 is still Normal, and
     * rounding would show it as 3.00, where Fast starts. Going through the decimal text of the float
     * keeps a speed such as 4.35, stored slightly below that value, from being shown as 4.34.
     */
    public static String speedText(float speed) {
        return new BigDecimal(Float.toString(speed)).setScale(2, RoundingMode.DOWN).toPlainString();
    }

    /** Comparator output. The steps are 4 apart so a few blocks of redstone dust can tell bands apart. */
    public static int signal(Band band) {
        return switch (band) {
            case SLOW -> 3;
            case NORMAL -> 7;
            case FAST -> 11;
            case VERY_FAST -> 15;
        };
    }
}
