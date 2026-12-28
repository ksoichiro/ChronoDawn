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

import com.chronodawn.config.ChronoDawnConfig;
import com.chronodawn.core.time.FlowGaugePolicy;
import com.chronodawn.events.TimeDistortionEventHandler;
import com.chronodawn.registry.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import java.util.Locale;

/**
 * Flow Gauge - shows how fast time flows in the Chrono Dawn dimension with its needle and a
 * comparator signal. Version modules add the use and comparator overrides, whose signatures
 * differ between Minecraft versions.
 *
 * <p>The needle is a block state refreshed by scheduled ticks instead of a block entity, so the
 * gauge costs nothing between refreshes and pistons can move it.
 */
public abstract class AbstractFlowGaugeBlock extends Block {
    public static final EnumProperty<FlowGaugeFlow> FLOW = EnumProperty.create("flow", FlowGaugeFlow.class);

    /** The flow changes at most every few hundred ticks, so once a second is quick enough. */
    private static final int REFRESH_INTERVAL_TICKS = 20;

    protected AbstractFlowGaugeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
            .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
            .setValue(FLOW, FlowGaugeFlow.STOPPED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, FLOW);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
            .setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(HorizontalDirectionalBlock.FACING,
            rotation.rotate(state.getValue(HorizontalDirectionalBlock.FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(HorizontalDirectionalBlock.FACING)));
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        // A needle change also lands here and must not start a second chain of ticks.
        if (!oldState.is(this)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        applyFlow(level, pos, state, measure(level));
        level.scheduleTick(pos, this, REFRESH_INTERVAL_TICKS);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Turns the needle. Comparators next to the gauge are updated by the block change itself. */
    public static void applyFlow(ServerLevel level, BlockPos pos, BlockState state, FlowGaugeFlow flow) {
        if (state.getValue(FLOW) != flow) {
            level.setBlock(pos, state.setValue(FLOW, flow), Block.UPDATE_ALL);
        }
    }

    /** Brings the needle up to date and returns the reading, so the text and the needle always agree. */
    protected Component read(ServerLevel level, BlockPos pos, BlockState state) {
        FlowGaugeFlow flow = measure(level);
        applyFlow(level, pos, state, flow);
        // A gauge placed without block updates, for example by an editing tool, has no tick chain yet.
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, REFRESH_INTERVAL_TICKS);
        }
        if (flow == FlowGaugeFlow.STOPPED) {
            return Component.translatable("message.chronodawn.flow_gauge.stopped");
        }
        float speed = FlowGaugePolicy.shownSpeed(isTimeFlowEnabled(), TimeDistortionEventHandler.getCurrentSpeed(level));
        return Component.translatable("message.chronodawn.flow_gauge.reading",
            String.format(Locale.ROOT, "%.2f", speed),
            Component.translatable("message.chronodawn.flow_gauge.band." + flow.getSerializedName()));
    }

    private static FlowGaugeFlow measure(ServerLevel level) {
        if (!level.dimension().equals(ModDimensions.CHRONO_DAWN_DIMENSION)) {
            return FlowGaugeFlow.STOPPED;
        }
        return FlowGaugeFlow.of(FlowGaugePolicy.band(
            isTimeFlowEnabled(),
            TimeDistortionEventHandler.getCurrentSpeed(level),
            ChronoDawnConfig.get().gameplay().timeDistortion()));
    }

    private static boolean isTimeFlowEnabled() {
        return ChronoDawnConfig.get().gameplay().timeFlow().enabled();
    }
}
