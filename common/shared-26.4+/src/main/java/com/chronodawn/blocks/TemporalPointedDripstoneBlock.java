package com.chronodawn.blocks;

import com.chronodawn.ChronoDawn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TemporalPointedDripstoneBlock extends Block {
    public static final EnumProperty<DripstoneDirection> DIRECTION = EnumProperty.create("direction", DripstoneDirection.class);
    public static final EnumProperty<Thickness> THICKNESS = EnumProperty.create("thickness", Thickness.class);

    private static final VoxelShape TIP_UP = Block.box(5.0, 0.0, 5.0, 11.0, 11.0, 11.0);
    private static final VoxelShape TIP_DOWN = Block.box(5.0, 5.0, 5.0, 11.0, 16.0, 11.0);
    private static final VoxelShape FRUSTUM = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);

    public TemporalPointedDripstoneBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(DIRECTION, DripstoneDirection.DOWN)
            .setValue(THICKNESS, Thickness.TIP));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DIRECTION, THICKNESS);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShapeForState(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShapeForState(state);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (state.getValue(DIRECTION) == DripstoneDirection.UP && state.getValue(THICKNESS) == Thickness.TIP) {
            entity.causeFallDamage(fallDistance + 2.0, 2.0f, level.damageSources().stalagmite());
        } else {
            super.fallOn(level, state, pos, entity, fallDistance);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        cascadeBreak(level, pos, state.getValue(DIRECTION));
    }

    private static void cascadeBreak(Level level, BlockPos pos, DripstoneDirection direction) {
        BlockPos next = direction == DripstoneDirection.UP ? pos.above() : pos.below();
        BlockState nextState = level.getBlockState(next);
        if (nextState.getBlock() instanceof TemporalPointedDripstoneBlock
            && nextState.getValue(DIRECTION) == direction) {
            Block.dropResources(nextState, level, next);
            level.removeBlock(next, false);
            cascadeBreak(level, next, direction);
        }
    }

    private static VoxelShape getShapeForState(BlockState state) {
        if (state.getValue(THICKNESS) == Thickness.TIP) {
            return state.getValue(DIRECTION) == DripstoneDirection.UP ? TIP_UP : TIP_DOWN;
        }
        return FRUSTUM;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        DripstoneDirection direction = context.getClickedFace() == Direction.DOWN
            ? DripstoneDirection.DOWN : DripstoneDirection.UP;
        Thickness thickness = calculateThickness(context.getLevel(), context.getClickedPos(), direction);
        return defaultBlockState().setValue(DIRECTION, direction).setValue(THICKNESS, thickness);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level.isClientSide()) {
            return;
        }
        // Belt-and-suspenders: explicitly update the existing dripstone we're connecting to.
        // On 1.20.1/1.21.1 the updateShape propagation does not promote the previous TIP to
        // FRUSTUM when a same-direction dripstone is placed adjacent in the growth direction,
        // so we force the neighbor update here to match vanilla 1.21.2+ behavior.
        DripstoneDirection direction = state.getValue(DIRECTION);
        BlockPos rootPos = direction == DripstoneDirection.UP ? pos.below() : pos.above();
        BlockState rootState = level.getBlockState(rootPos);
        if (isSameDripstoneWithDirection(rootState, direction)) {
            Thickness rootThickness = calculateThickness(level, rootPos, direction);
            if (rootState.getValue(THICKNESS) != rootThickness) {
                level.setBlock(rootPos, rootState.setValue(THICKNESS, rootThickness), Block.UPDATE_ALL);
            }
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, net.minecraft.util.RandomSource random) {
        DripstoneDirection dripDir = state.getValue(DIRECTION);
        BlockPos growthPos = dripDir == DripstoneDirection.UP ? pos.above() : pos.below();
        if (!neighborPos.equals(growthPos)) {
            return state;
        }

        Thickness newThickness = calculateThickness(level, pos, dripDir);
        if (state.getValue(THICKNESS) == newThickness) {
            return state;
        }
        return state.setValue(THICKNESS, newThickness);
    }

    private static Thickness calculateThickness(LevelReader level, BlockPos pos, DripstoneDirection direction) {
        BlockPos growthPos = direction == DripstoneDirection.UP ? pos.above() : pos.below();
        BlockState growthState = level.getBlockState(growthPos);
        if (isSameDripstoneWithDirection(growthState, direction)) {
            return Thickness.FRUSTUM;
        }
        return Thickness.TIP;
    }

    private static boolean isSameDripstoneWithDirection(BlockState state, DripstoneDirection direction) {
        return state.getBlock() instanceof TemporalPointedDripstoneBlock
            && state.getValue(DIRECTION) == direction;
    }

    public static BlockBehaviour.Properties createProperties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                .strength(1.5f, 6.0f)
                .sound(BlockSoundSets.POINTED_DRIPSTONE)
                .noOcclusion()
                .setId(ResourceKey.create(Registries.BLOCK,
                    Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, "temporal_pointed_dripstone")));
    }

    public enum DripstoneDirection implements StringRepresentable {
        UP("up"),
        DOWN("down");

        private final String serializedName;

        DripstoneDirection(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }
    }

    public enum Thickness implements StringRepresentable {
        TIP("tip"),
        FRUSTUM("frustum"),
        MIDDLE("middle"),
        BASE("base");

        private final String serializedName;

        Thickness(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }
    }
}
