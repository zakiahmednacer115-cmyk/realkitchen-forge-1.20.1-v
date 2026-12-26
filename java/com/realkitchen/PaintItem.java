package com.realkitchen;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class PaintItem extends Item {
    public final DyeColor color;
    public final boolean glossy;

    public PaintItem(DyeColor color, boolean glossy, Properties properties) {
        super(properties);
        this.color = color;
        this.glossy = glossy;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return glossy;
    }
}
