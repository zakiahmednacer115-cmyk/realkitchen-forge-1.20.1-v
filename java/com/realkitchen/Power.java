package com.realkitchen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.HashSet;

/** A device is powered when it touches an outlet wired to a generator. */
public final class Power {
    public static boolean isPowered(Level level, BlockPos device) {
        var queue = new ArrayDeque<BlockPos>();
        var seen = new HashSet<BlockPos>();
        for (Direction d : Direction.values()) {
            BlockPos p = device.relative(d);
            if (level.getBlockState(p).is(RealKitchen.OUTLET.get())) {
                queue.add(p);
                seen.add(p);
            }
        }
        while (!queue.isEmpty() && seen.size() < 512) {
            BlockPos current = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos next = current.relative(d);
                if (!level.isLoaded(next)) continue;
                BlockState s = level.getBlockState(next);
                if (s.is(RealKitchen.GENERATOR.get())) return true;
                if ((s.is(RealKitchen.WIRE.get()) || s.is(RealKitchen.OUTLET.get())) && seen.add(next)) queue.add(next);
            }
        }
        return false;
    }
}
