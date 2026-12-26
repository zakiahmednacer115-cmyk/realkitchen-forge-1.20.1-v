package com.realkitchen;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/** Food or drink that gives back its cup, plate or bowl. */
public class DishItem extends Item {
    private final Supplier<Item> dish;
    private final boolean drink;

    public DishItem(Supplier<Item> dish, boolean drink, Properties properties) {
        super(properties);
        this.dish = dish;
        this.drink = drink;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return drink ? UseAnim.DRINK : UseAnim.EAT;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack rest = super.finishUsingItem(stack, level, entity);
        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            ItemStack back = new ItemStack(dish.get());
            if (rest.isEmpty()) return back;
            if (!player.getInventory().add(back)) player.drop(back, false);
        }
        return rest;
    }
}
