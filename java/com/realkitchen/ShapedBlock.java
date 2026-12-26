package com.realkitchen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class ShapedBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private final VoxelShape straight;
    private final VoxelShape turned;

    protected ShapedBlock(int w, int h, int d, Properties properties) {
        super(properties);
        straight = box(8 - w / 2.0, 0, 8 - d / 2.0, 8 + w / 2.0, h, 8 + d / 2.0);
        turned = box(8 - d / 2.0, 0, 8 - w / 2.0, 8 + d / 2.0, h, 8 + w / 2.0);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? straight : turned;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DeviceEntity(pos, state);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof DeviceEntity e) {
            net.minecraft.world.Containers.dropContents(level, pos, e.items);
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
