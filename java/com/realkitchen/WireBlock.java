package com.realkitchen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

public class WireBlock extends PipeBlock {
    public WireBlock(Properties properties) {
        super(0.125f, properties);
        BlockState state = stateDefinition.any();
        for (Direction d : Direction.values()) state = state.setValue(PROPERTY_BY_DIRECTION.get(d), false);
        registerDefaultState(state);
    }

    private static boolean connects(BlockState s) {
        return s.is(RealKitchen.WIRE.get()) || s.is(RealKitchen.OUTLET.get()) || s.is(RealKitchen.GENERATOR.get());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction d : Direction.values()) {
            BlockState other = context.getLevel().getBlockState(context.getClickedPos().relative(d));
            state = state.setValue(PROPERTY_BY_DIRECTION.get(d), connects(other));
        }
        return state;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction d, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        return state.setValue(PROPERTY_BY_DIRECTION.get(d), connects(other));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }
}
