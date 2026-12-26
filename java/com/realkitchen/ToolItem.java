package com.realkitchen;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** A utensil that stays in your inventory after crafting. */
public class ToolItem extends Item {
    public ToolItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return stack.copy();
    }
}
