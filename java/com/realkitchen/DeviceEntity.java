package com.realkitchen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class DeviceEntity extends BlockEntity {
    public final SimpleContainer items = new SimpleContainer(27);

    public DeviceEntity(BlockPos pos, BlockState state) {
        super(Extra.STORAGE.get(), pos, state);
        items.addListener(c -> setChanged());
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        NonNullList<ItemStack> list = NonNullList.withSize(27, ItemStack.EMPTY);
        for (int i = 0; i < 27; i++) list.set(i, items.getItem(i));
        ContainerHelper.saveAllItems(tag, list);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        NonNullList<ItemStack> list = NonNullList.withSize(27, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, list);
        for (int i = 0; i < 27; i++) items.setItem(i, list.get(i));
    }
}
