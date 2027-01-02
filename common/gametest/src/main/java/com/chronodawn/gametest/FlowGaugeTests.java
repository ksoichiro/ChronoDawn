package com.chronodawn.gametest;

import com.chronodawn.blocks.AbstractFlowGaugeBlock;
import com.chronodawn.blocks.FlowGaugeFlow;
import com.chronodawn.compat.CompatGameTestHelper;
import com.chronodawn.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;

import java.util.ArrayList;
import java.util.List;

public final class FlowGaugeTests {

    private static final BlockPos GAUGE_POS = new BlockPos(1, 2, 1);
    private static final BlockPos COMPARATOR_POS = new BlockPos(2, 2, 1);
    /** Long enough for the first refresh of a new gauge, which comes one tick after it is placed. */
    private static final int FIRST_REFRESH_WAIT = 3;
    /** A comparator answers two ticks after its input changed. */
    private static final int COMPARATOR_WAIT = 5;
    /** Longer than the 20 ticks between two refreshes of the gauge. */
    private static final int NEXT_REFRESH_WAIT = 25;

    private FlowGaugeTests() {
        // Utility class
    }

    public static <T> List<T> generateTests(MobBehaviorTests.TestFactory<T> factory) {
        List<T> tests = new ArrayList<>();
        tests.add(factory.create("flow_gauge_drives_comparator_and_refreshes_itself",
            FlowGaugeTests::testComparatorFollowsFlow));
        return tests;
    }

    /**
     * Test: a comparator follows the needle from band to band, and the gauge's own refresh turns the
     * needle back to stopped, because game tests do not run in the Chrono Dawn dimension.
     */
    private static void testComparatorFollowsFlow(GameTestHelper helper) {
        helper.setBlock(COMPARATOR_POS.below(), Blocks.STONE);
        helper.setBlock(COMPARATOR_POS, Blocks.COMPARATOR.defaultBlockState()
            .setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
        helper.setBlock(GAUGE_POS, ModBlocks.FLOW_GAUGE.get());
        helper.runAfterDelay(FIRST_REFRESH_WAIT, () -> {
            if (!expect(helper, FlowGaugeFlow.STOPPED, 0)) {
                return;
            }
            turnNeedle(helper, FlowGaugeFlow.FAST);
            helper.runAfterDelay(COMPARATOR_WAIT, () -> {
                if (!expect(helper, FlowGaugeFlow.FAST, 11)) {
                    return;
                }
                turnNeedle(helper, FlowGaugeFlow.VERY_FAST);
                helper.runAfterDelay(COMPARATOR_WAIT, () -> {
                    if (!expect(helper, FlowGaugeFlow.VERY_FAST, 15)) {
                        return;
                    }
                    helper.runAfterDelay(NEXT_REFRESH_WAIT, () -> {
                        if (expect(helper, FlowGaugeFlow.STOPPED, 0)) {
                            helper.succeed();
                        }
                    });
                });
            });
        });
    }

    private static void turnNeedle(GameTestHelper helper, FlowGaugeFlow flow) {
        AbstractFlowGaugeBlock.applyFlow(
            helper.getLevel(), helper.absolutePos(GAUGE_POS), helper.getBlockState(GAUGE_POS), flow);
    }

    private static boolean expect(GameTestHelper helper, FlowGaugeFlow flow, int signal) {
        FlowGaugeFlow actualFlow = helper.getBlockState(GAUGE_POS).getValue(AbstractFlowGaugeBlock.FLOW);
        if (actualFlow != flow) {
            CompatGameTestHelper.fail(helper, "Expected the needle at " + flow + ", got " + actualFlow);
            return false;
        }
        if (!(helper.getLevel().getBlockEntity(helper.absolutePos(COMPARATOR_POS))
                instanceof ComparatorBlockEntity comparator)) {
            CompatGameTestHelper.fail(helper, "The comparator next to the gauge is gone");
            return false;
        }
        if (comparator.getOutputSignal() != signal) {
            CompatGameTestHelper.fail(helper, "Expected comparator output " + signal + " at " + flow
                + ", got " + comparator.getOutputSignal());
            return false;
        }
        return true;
    }
}
