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
package com.chronodawn.entities.mobs;

import com.chronodawn.config.TimeKeeperSettings;

/**
 * Decides when a trader's used trades become available again.
 *
 * <p>The timer starts when a trade is first used and all trades restock together. It holds an
 * absolute game time, so progress survives a reload and time spent in unloaded chunks counts.
 * Version-independent so the timing can be unit tested.
 */
public final class TradeRestockTimer {
    /** No restock is scheduled. Also what a trader saved before this feature existed reads as. */
    public static final long NOT_SCHEDULED = 0L;

    private TradeRestockTimer() {}

    /**
     * @param nextRestockTime game time to store on the trader
     * @param restockNow whether every trade should be made available now
     */
    public record Result(long nextRestockTime, boolean restockNow) {}

    /**
     * @param gameTime current game time
     * @param nextRestockTime the stored game time, or {@link #NOT_SCHEDULED}
     * @param hasUsedTrades whether any trade has been used since the last restock
     * @param trading whether a player has the trading screen open
     */
    public static Result update(long gameTime, long nextRestockTime, boolean hasUsedTrades, boolean trading,
                                TimeKeeperSettings settings) {
        if (!settings.restockEnabled()) {
            return new Result(nextRestockTime, false);
        }
        if (!hasUsedTrades) {
            return new Result(NOT_SCHEDULED, false);
        }
        long latest = gameTime + settings.restockIntervalTicks();
        // Beyond the latest possible time means the interval was lowered or game time was set back.
        if (nextRestockTime == NOT_SCHEDULED || nextRestockTime > latest) {
            return new Result(latest, false);
        }
        // The client keeps its own copy of the offers, so restocking now would leave it out of date.
        if (gameTime < nextRestockTime || trading) {
            return new Result(nextRestockTime, false);
        }
        return new Result(NOT_SCHEDULED, true);
    }
}
