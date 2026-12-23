package com.chronodawn.gametest;

import com.chronodawn.compat.CompatGameTestHelper;
import com.chronodawn.config.TimeKeeperSettings;
import com.chronodawn.entities.mobs.TimeKeeperEntity;
import com.chronodawn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.trading.MerchantOffer;

import java.util.ArrayList;
import java.util.List;

/**
 * GameTests for the Time Keeper restocking sold-out trades.
 */
public class TimeKeeperRestockTests {

    private static final BlockPos SPAWN_POS = new BlockPos(1, 2, 1);
    private static final int INTERVAL = 24000;
    private static final TimeKeeperSettings ENABLED = new TimeKeeperSettings(true, INTERVAL);
    private static final TimeKeeperSettings DISABLED = new TimeKeeperSettings(false, INTERVAL);
    private static final String NEXT_RESTOCK_TAG = "NextRestockTime";

    public static <T> List<T> generateTests(MobBehaviorTests.TestFactory<T> factory) {
        List<T> tests = new ArrayList<>();
        tests.add(factory.create("time_keeper_restocks_after_interval",
            TimeKeeperRestockTests::testRestocksAfterInterval));
        tests.add(factory.create("time_keeper_restock_disabled",
            TimeKeeperRestockTests::testDisabled));
        tests.add(factory.create("time_keeper_restock_survives_reload",
            TimeKeeperRestockTests::testSurvivesReload));
        tests.add(factory.create("time_keeper_restock_starts_for_existing_trader",
            TimeKeeperRestockTests::testStartsForExistingTrader));
        tests.add(factory.create("time_keeper_restock_waits_for_open_screen",
            TimeKeeperRestockTests::testWaitsForOpenScreen));
        tests.add(factory.create("time_keeper_restock_runs_on_tick",
            TimeKeeperRestockTests::testRunsOnTick));
        return tests;
    }

    private static TimeKeeperEntity spawnSoldOut(GameTestHelper helper) {
        TimeKeeperEntity timeKeeper = helper.spawn(ModEntities.TIME_KEEPER.get(), SPAWN_POS);
        timeKeeper.getOffers().forEach(MerchantOffer::setToOutOfStock);
        return timeKeeper;
    }

    private static boolean expectSoldOut(GameTestHelper helper, TimeKeeperEntity timeKeeper, boolean soldOut,
                                         String when) {
        for (MerchantOffer offer : timeKeeper.getOffers()) {
            if (offer.isOutOfStock() != soldOut || (!soldOut && offer.getUses() != 0)) {
                CompatGameTestHelper.fail(helper, "Expected every trade to be "
                    + (soldOut ? "sold out " : "restocked ") + when + ", but one has "
                    + offer.getUses() + "/" + offer.getMaxUses() + " uses");
                return false;
            }
        }
        return true;
    }

    private static void testRestocksAfterInterval(GameTestHelper helper) {
        TimeKeeperEntity timeKeeper = spawnSoldOut(helper);
        long start = helper.getLevel().getGameTime();
        int tradeCount = timeKeeper.getOffers().size();

        timeKeeper.updateRestock(start, ENABLED);
        timeKeeper.updateRestock(start + INTERVAL - 1, ENABLED);
        if (!expectSoldOut(helper, timeKeeper, true, "before the interval")) {
            return;
        }
        timeKeeper.updateRestock(start + INTERVAL, ENABLED);
        if (!expectSoldOut(helper, timeKeeper, false, "after the interval")) {
            return;
        }
        if (timeKeeper.getOffers().size() != tradeCount) {
            CompatGameTestHelper.fail(helper, "Restocking changed the number of trades");
            return;
        }

        // A second sell-out has to wait for a full interval again
        timeKeeper.getOffers().forEach(MerchantOffer::setToOutOfStock);
        timeKeeper.updateRestock(start + INTERVAL + 1, ENABLED);
        timeKeeper.updateRestock(start + 2L * INTERVAL, ENABLED);
        if (!expectSoldOut(helper, timeKeeper, true, "before the second interval")) {
            return;
        }
        timeKeeper.updateRestock(start + 2L * INTERVAL + 1, ENABLED);
        if (expectSoldOut(helper, timeKeeper, false, "after the second interval")) {
            helper.succeed();
        }
    }

    private static void testDisabled(GameTestHelper helper) {
        TimeKeeperEntity timeKeeper = spawnSoldOut(helper);
        long start = helper.getLevel().getGameTime();
        timeKeeper.updateRestock(start, DISABLED);
        timeKeeper.updateRestock(start + 10L * INTERVAL, DISABLED);
        if (expectSoldOut(helper, timeKeeper, true, "while restocking is disabled")) {
            helper.succeed();
        }
    }

    private static void testSurvivesReload(GameTestHelper helper) {
        TimeKeeperEntity saved = spawnSoldOut(helper);
        long start = helper.getLevel().getGameTime();
        saved.updateRestock(start, ENABLED);

        TimeKeeperEntity loaded = helper.spawn(ModEntities.TIME_KEEPER.get(), SPAWN_POS);
        CompoundTag tag = CompatGameTestHelper.saveEntity(helper, saved);
        saved.discard();
        CompatGameTestHelper.loadEntity(helper, loaded, tag);

        loaded.updateRestock(start + INTERVAL - 1, ENABLED);
        if (!expectSoldOut(helper, loaded, true, "after a reload and before the interval")) {
            return;
        }
        loaded.updateRestock(start + INTERVAL, ENABLED);
        if (expectSoldOut(helper, loaded, false, "after a reload and the interval")) {
            helper.succeed();
        }
    }

    /** A Time Keeper that sold out before restocking existed has no saved restock time. */
    private static void testStartsForExistingTrader(GameTestHelper helper) {
        TimeKeeperEntity old = spawnSoldOut(helper);
        long start = helper.getLevel().getGameTime();

        CompoundTag tag = CompatGameTestHelper.saveEntity(helper, old);
        old.discard();
        if (!tag.contains(NEXT_RESTOCK_TAG)) {
            CompatGameTestHelper.fail(helper, NEXT_RESTOCK_TAG + " is not saved");
            return;
        }
        tag.remove(NEXT_RESTOCK_TAG);
        TimeKeeperEntity loaded = helper.spawn(ModEntities.TIME_KEEPER.get(), SPAWN_POS);
        CompatGameTestHelper.loadEntity(helper, loaded, tag);

        loaded.updateRestock(start, ENABLED);
        if (!expectSoldOut(helper, loaded, true, "when the timer starts")) {
            return;
        }
        loaded.updateRestock(start + INTERVAL, ENABLED);
        if (expectSoldOut(helper, loaded, false, "one interval after the first check")) {
            helper.succeed();
        }
    }

    private static void testWaitsForOpenScreen(GameTestHelper helper) {
        TimeKeeperEntity timeKeeper = spawnSoldOut(helper);
        long start = helper.getLevel().getGameTime();
        timeKeeper.updateRestock(start, ENABLED);
        timeKeeper.setTradingPlayer(CompatGameTestHelper.makeMockPlayer(helper));
        timeKeeper.updateRestock(start + INTERVAL, ENABLED);
        if (!expectSoldOut(helper, timeKeeper, true, "while a player is trading")) {
            return;
        }
        timeKeeper.setTradingPlayer(null);
        timeKeeper.updateRestock(start + INTERVAL + 1, ENABLED);
        if (expectSoldOut(helper, timeKeeper, false, "after the player closed the screen")) {
            helper.succeed();
        }
    }

    private static void testRunsOnTick(GameTestHelper helper) {
        TimeKeeperEntity timeKeeper = spawnSoldOut(helper);
        CompoundTag tag = CompatGameTestHelper.saveEntity(helper, timeKeeper);
        tag.putLong(NEXT_RESTOCK_TAG, 1L);
        CompatGameTestHelper.loadEntity(helper, timeKeeper, tag);

        // Ticked by hand on a check tick: mobs in a GameTest world do not always tick by themselves
        timeKeeper.tickCount = 0;
        timeKeeper.tick();
        if (expectSoldOut(helper, timeKeeper, false, "by a tick after the restock time")) {
            helper.succeed();
        }
    }
}
