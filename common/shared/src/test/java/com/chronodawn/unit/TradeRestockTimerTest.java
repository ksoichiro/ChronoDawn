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

import com.chronodawn.config.TimeKeeperSettings;
import com.chronodawn.entities.mobs.TradeRestockTimer;
import com.chronodawn.entities.mobs.TradeRestockTimer.Result;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests when a trader's used trades restock.
 */
public class TradeRestockTimerTest {
    private static final long NOW = 100_000L;
    private static final TimeKeeperSettings ENABLED = new TimeKeeperSettings(true, 24000);
    private static final TimeKeeperSettings DISABLED = new TimeKeeperSettings(false, 24000);

    @Test
    void unusedTrades_scheduleNothing() {
        assertEquals(new Result(TradeRestockTimer.NOT_SCHEDULED, false),
            TradeRestockTimer.update(NOW, TradeRestockTimer.NOT_SCHEDULED, false, false, ENABLED));
    }

    @Test
    void firstUse_startsTheInterval_evenWhileTrading() {
        Result expected = new Result(NOW + 24000, false);
        assertEquals(expected,
            TradeRestockTimer.update(NOW, TradeRestockTimer.NOT_SCHEDULED, true, false, ENABLED));
        assertEquals(expected,
            TradeRestockTimer.update(NOW, TradeRestockTimer.NOT_SCHEDULED, true, true, ENABLED));
    }

    @Test
    void laterUse_doesNotExtendTheInterval() {
        assertEquals(new Result(NOW + 1, false), TradeRestockTimer.update(NOW, NOW + 1, true, false, ENABLED));
    }

    @Test
    void restocks_onceTheTimeIsReached() {
        Result restock = new Result(TradeRestockTimer.NOT_SCHEDULED, true);
        assertEquals(restock, TradeRestockTimer.update(NOW, NOW, true, false, ENABLED));
        assertEquals(restock, TradeRestockTimer.update(NOW, NOW - 50_000, true, false, ENABLED));
    }

    @Test
    void openTradingScreen_postponesTheRestock() {
        assertEquals(new Result(NOW, false), TradeRestockTimer.update(NOW, NOW, true, true, ENABLED));
    }

    @Test
    void disabled_neverRestocksAndKeepsTheSchedule() {
        assertEquals(new Result(NOW - 1, false), TradeRestockTimer.update(NOW, NOW - 1, true, false, DISABLED));
        assertEquals(new Result(TradeRestockTimer.NOT_SCHEDULED, false),
            TradeRestockTimer.update(NOW, TradeRestockTimer.NOT_SCHEDULED, true, false, DISABLED));
    }

    @Test
    void loweredInterval_shortensAPendingRestock() {
        TimeKeeperSettings shorter = new TimeKeeperSettings(true, 100);
        assertEquals(new Result(NOW + 100, false), TradeRestockTimer.update(NOW, NOW + 24000, true, false, shorter));
    }
}
