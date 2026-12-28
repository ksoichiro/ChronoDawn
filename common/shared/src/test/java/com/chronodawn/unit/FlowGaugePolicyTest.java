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
package com.chronodawn.unit;

import com.chronodawn.config.ConfigDefaults;
import com.chronodawn.config.TimeDistortionSettings;
import com.chronodawn.core.time.FlowGaugePolicy;
import com.chronodawn.core.time.TimeDistortionPolicy.Band;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlowGaugePolicyTest {

    private static final TimeDistortionSettings DEFAULTS = ConfigDefaults.TIME_DISTORTION_DEFAULTS;

    private static TimeDistortionSettings settings(boolean link, int veryFastSpeedLevel) {
        return new TimeDistortionSettings(
            true, 4, 5, TimeDistortionSettings.Scope.HOSTILE_MOBS, link, 1.0f, 3.0f, 4.5f, veryFastSpeedLevel
        );
    }

    @Test
    void band_defaultBounds_mapEachRange() {
        assertEquals(Band.SLOW, FlowGaugePolicy.band(true, 0.67f, DEFAULTS));
        assertEquals(Band.NORMAL, FlowGaugePolicy.band(true, 2.0f, DEFAULTS));
        assertEquals(Band.FAST, FlowGaugePolicy.band(true, 4.0f, DEFAULTS));
        assertEquals(Band.VERY_FAST, FlowGaugePolicy.band(true, 5.0f, DEFAULTS));
    }

    @Test
    void band_onABound_belongsToTheFasterBand() {
        assertEquals(Band.NORMAL, FlowGaugePolicy.band(true, DEFAULTS.slowBelow(), DEFAULTS));
        assertEquals(Band.FAST, FlowGaugePolicy.band(true, DEFAULTS.fastAbove(), DEFAULTS));
        assertEquals(Band.VERY_FAST, FlowGaugePolicy.band(true, DEFAULTS.veryFastAbove(), DEFAULTS));
    }

    @Test
    void band_timeFlowDisabled_isNormalWhateverTheLastSpeedWas() {
        assertEquals(Band.NORMAL, FlowGaugePolicy.band(false, 0.67f, DEFAULTS));
        assertEquals(Band.NORMAL, FlowGaugePolicy.band(false, 5.0f, DEFAULTS));
    }

    @Test
    void band_ignoresTheSwitchesOfTheMobEffect() {
        assertEquals(Band.SLOW, FlowGaugePolicy.band(true, 0.67f, settings(false, 1)));
        assertEquals(Band.VERY_FAST, FlowGaugePolicy.band(true, 5.0f, settings(false, 1)));
        assertEquals(Band.VERY_FAST, FlowGaugePolicy.band(true, 5.0f, settings(true, 0)));
    }

    @Test
    void shownSpeed_timeFlowDisabled_isVanillaSpeed() {
        assertEquals(4.2f, FlowGaugePolicy.shownSpeed(true, 4.2f));
        assertEquals(1.0f, FlowGaugePolicy.shownSpeed(false, 4.2f));
    }

    @Test
    void speedText_belowABound_doesNotShowTheBound() {
        assertEquals("0.99", FlowGaugePolicy.speedText(0.999f));
        assertEquals("2.99", FlowGaugePolicy.speedText(2.996f));
        assertEquals("4.49", FlowGaugePolicy.speedText(4.4999f));
    }

    @Test
    void speedText_hasTwoDecimalsAndKeepsTheDecimalValueOfTheFloat() {
        assertEquals("1.00", FlowGaugePolicy.speedText(1.0f));
        assertEquals("4.35", FlowGaugePolicy.speedText(4.35f));
        assertEquals("0.67", FlowGaugePolicy.speedText(0.67f));
    }

    @Test
    void signal_mapsEachBand() {
        assertEquals(3, FlowGaugePolicy.signal(Band.SLOW));
        assertEquals(7, FlowGaugePolicy.signal(Band.NORMAL));
        assertEquals(11, FlowGaugePolicy.signal(Band.FAST));
        assertEquals(15, FlowGaugePolicy.signal(Band.VERY_FAST));
    }
}
