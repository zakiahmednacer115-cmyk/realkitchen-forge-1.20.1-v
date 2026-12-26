package com.realkitchen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class OvenBlockEntity extends BlockEntity {
    private static final int READY = 20 * 30;   // 30 seconds
    private static final int BURNT = 20 * 60;   // 60 seconds
    private ItemStack food = ItemStack.EMPTY;
    private int time;

    public OvenBlockEntity(BlockPos pos, BlockState state) {
        super(RealKitchen.OVEN_ENTITY.get(), pos, state);
    }

    public boolean isEmpty() {
        return food.isEmpty();
    }

    public void insert(ItemStack stack) {
        food = stack;
        time = 0;
        setChanged();
    }

    public ItemStack takeOut() {
        ItemStack result = food;
        if (time >= BURNT) result = new ItemStack(RealKitchen.BURNT_FOOD.get());
        else if (time >= READY) {
            result = new ItemStack(food.is(RealKitchen.CAKE_BATTER.get()) ? RealKitchen.BAKED_CAKE.get() : Items.BREAD);
        }
        food = ItemStack.EMPTY;
        time = 0;
        setChanged();
        return result;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, OvenBlockEntity oven) {
        if (level.getGameTime() % 10 != 0) return;
        boolean on = !oven.food.isEmpty() && Power.isPowered(level, pos);
        if (state.getValue(OvenBlock.LIT) != on) level.setBlock(pos, state.setValue(OvenBlock.LIT, on), 3);
        if (!on || oven.time >= BURNT) return;
        oven.time += 10;
        oven.setChanged();
        if (oven.time == READY) {
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1f, 1f);
        }
        if (oven.time > READY + 200 && level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 4, 0.2, 0.1, 0.2, 0.01);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("food", food.save(new CompoundTag()));
        tag.putInt("time", time);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        food = ItemStack.of(tag.getCompound("food"));
        time = tag.getInt("time");
    }
}
