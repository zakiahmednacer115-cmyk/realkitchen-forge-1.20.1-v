package com.realkitchen;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

public class Extra {
    static final List<RegistryObject<Block>> DEVICES = new ArrayList<>();
    static final List<RegistryObject<Block>> FURNITURE = new ArrayList<>();
    static final List<RegistryObject<Item>> PAINTS = new ArrayList<>();
    static RegistryObject<BlockEntityType<DeviceEntity>> STORAGE;
    static RegistryObject<Item> BRUSH;

    static final java.util.Map<String, RegistryObject<Item>> FOODS = new java.util.HashMap<>();

    private static void snack(String name, int nutrition, net.minecraft.world.effect.MobEffect effect, int ticks) {
        FOODS.put(name, RealKitchen.ITEMS.register(name, () -> {
            var food = new net.minecraft.world.food.FoodProperties.Builder().nutrition(nutrition).saturationMod(0.5f);
            if (effect != null) food.alwaysEat().effect(() -> new net.minecraft.world.effect.MobEffectInstance(effect, ticks), 1f);
            Item.Properties props = new Item.Properties().food(food.build());
            return switch (name) {
                case "coffee", "espresso", "tea", "apple_juice", "melon_juice" ->
                        new DishItem(() -> FOODS.get("cup").get(), true, props);
                case "served_pizza", "served_waffle", "served_cake", "served_egg" ->
                        new DishItem(() -> FOODS.get("plate").get(), false, props);
                case "soup" -> new DishItem(() -> net.minecraft.world.item.Items.BOWL, false, props);
                default -> new Item(props);
            };
        }));
    }

    static void init() {
        FOODS.put("coffee_powder", RealKitchen.ITEMS.register("coffee_powder", () -> new Item(new Item.Properties())));
        device("fridge", "store", 14, 16, 14);
        device("freezer", "store", 14, 14, 14);
        device("mini_fridge", "store", 10, 10, 10);
        device("dishwasher", "store", 14, 14, 14);
        device("washing_machine", "spin", 14, 14, 14);
        device("dryer", "spin", 14, 14, 14);
        device("microwave", "cook", 14, 8, 10);
        device("air_fryer", "cook", 9, 11, 9);
        device("toaster", "cook", 10, 7, 6);
        device("grill", "cook", 14, 5, 12);
        device("deep_fryer", "cook", 10, 9, 10);
        device("rice_cooker", "cook", 10, 9, 10);
        device("pressure_cooker", "cook", 10, 11, 10);
        device("slow_cooker", "cook", 11, 8, 11);
        device("stove", "cook", 16, 14, 16);
        device("hot_plate", "cook", 10, 3, 10);
        device("waffle_maker", "cook", 10, 5, 10);
        device("sandwich_maker", "cook", 10, 4, 10);
        device("pizza_oven", "cook", 14, 9, 14);
        device("bread_machine", "cook", 10, 11, 12);
        device("steamer", "cook", 10, 12, 10);
        device("popcorn_maker", "cook", 8, 12, 8);
        device("kettle", "steam", 7, 9, 7);
        device("coffee_maker", "steam", 8, 12, 9);
        device("espresso_machine", "steam", 12, 11, 10);
        device("steam_iron", "steam", 6, 6, 11);
        device("humidifier", "steam", 7, 10, 7);
        device("blender", "sound", 6, 12, 6);
        device("mixer", "sound", 9, 11, 7);
        device("stand_mixer", "sound", 9, 12, 12);
        device("food_processor", "sound", 9, 11, 9);
        device("juicer", "sound", 8, 11, 8);
        device("meat_grinder", "sound", 7, 10, 11);
        device("coffee_grinder", "sound", 6, 9, 6);
        device("vacuum_cleaner", "sound", 9, 7, 13);
        device("sewing_machine", "sound", 14, 10, 7);
        device("range_hood", "sound", 16, 6, 12);
        device("fan", "air", 10, 16, 6);
        device("ceiling_fan", "air", 16, 3, 16);
        device("air_conditioner", "air", 16, 6, 5);
        device("air_purifier", "air", 8, 13, 8);
        device("hair_dryer", "air", 10, 9, 4);
        device("heater", "heat", 12, 11, 5);
        device("water_heater", "heat", 10, 16, 10);
        device("electric_fireplace", "heat", 16, 12, 6);
        device("ceiling_lamp", "light", 10, 3, 10);
        device("floor_lamp", "light", 6, 16, 6);
        device("desk_lamp", "light", 6, 10, 6);
        device("night_light", "light", 4, 5, 4);
        device("chandelier", "light", 14, 10, 14);
        device("wall_light", "light", 8, 8, 4);
        device("television", "screen", 16, 11, 3);
        device("computer", "screen", 12, 11, 3);
        device("laptop", "screen", 11, 2, 9);
        device("tablet", "screen", 9, 1, 12);
        device("game_console", "screen", 11, 3, 9);
        device("radio", "music", 10, 7, 5);
        device("speaker", "music", 7, 13, 7);
        device("alarm_clock", "music", 7, 6, 4);
        device("printer", "sound", 13, 7, 10);
        device("router", "screen", 11, 3, 7);
        device("phone_charger", "screen", 4, 3, 4);
        device("doorbell", "music", 4, 6, 2);
        furniture("wardrobe", 16, 16, 12, true);
        furniture("cabinet", 16, 14, 14, true);
        furniture("drawer", 14, 12, 10, true);
        furniture("tv_stand", 16, 8, 10, true);
        furniture("nightstand", 10, 10, 10, true);
        furniture("table", 16, 14, 16, false);
        furniture("sofa", 16, 10, 14, false);
        furniture("shelf", 16, 4, 8, false);

        for (String name : new String[]{"beige_gold_panel", "grey_gold_panel", "white_panel", "charcoal_panel"}) {
            RegistryObject<Block> panel = RealKitchen.BLOCKS.register(name, () -> new PanelBlock(
                    BlockBehaviour.Properties.of().strength(1f).sound(SoundType.WOOD).noOcclusion()));
            RealKitchen.ITEMS.register(name, () -> new BlockItem(panel.get(), new Item.Properties()));
        }
        snack("coffee", 2, net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 600);
        snack("espresso", 2, net.minecraft.world.effect.MobEffects.DIG_SPEED, 900);
        snack("tea", 2, net.minecraft.world.effect.MobEffects.REGENERATION, 160);
        snack("apple_juice", 2, net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 200);
        snack("melon_juice", 2, net.minecraft.world.effect.MobEffects.REGENERATION, 100);
        snack("popcorn", 3, null, 0);
        snack("pizza", 9, null, 0);
        snack("waffle", 5, null, 0);
        snack("toast", 4, null, 0);
        FOODS.put("spoon", RealKitchen.ITEMS.register("spoon", () -> new ToolItem(new Item.Properties().stacksTo(1))));
        FOODS.put("fork", RealKitchen.ITEMS.register("fork", () -> new ToolItem(new Item.Properties().stacksTo(1))));
        FOODS.put("knife", RealKitchen.ITEMS.register("knife", () -> new ToolItem(new Item.Properties().stacksTo(1))));
        FOODS.put("rolling_pin", RealKitchen.ITEMS.register("rolling_pin", () -> new ToolItem(new Item.Properties().stacksTo(1))));
        FOODS.put("frying_pan", RealKitchen.ITEMS.register("frying_pan", () -> new ToolItem(new Item.Properties().stacksTo(1))));
        FOODS.put("cooking_pot", RealKitchen.ITEMS.register("cooking_pot", () -> new ToolItem(new Item.Properties().stacksTo(1))));
        FOODS.put("cup", RealKitchen.ITEMS.register("cup", () -> new Item(new Item.Properties())));
        FOODS.put("plate", RealKitchen.ITEMS.register("plate", () -> new Item(new Item.Properties())));
        snack("cake_slice", 3, null, 0);
        snack("fried_egg", 4, null, 0);
        snack("soup", 8, null, 0);
        snack("served_pizza", 13, null, 0);
        snack("served_waffle", 8, null, 0);
        snack("served_cake", 6, null, 0);
        snack("served_egg", 7, null, 0);
        RealKitchen.ITEMS.register("appliance_parts", () -> new Item(new Item.Properties()));
        RealKitchen.ITEMS.register("gloss_powder", () -> new Item(new Item.Properties()));
        BRUSH = RealKitchen.ITEMS.register("paint_brush", () -> new Item(new Item.Properties().stacksTo(1)));
        for (DyeColor c : DyeColor.values()) {
            PAINTS.add(RealKitchen.ITEMS.register(c.getSerializedName() + "_paint",
                    () -> new PaintItem(c, false, new Item.Properties())));
            PAINTS.add(RealKitchen.ITEMS.register("glossy_" + c.getSerializedName() + "_paint",
                    () -> new PaintItem(c, true, new Item.Properties())));
        }
        STORAGE = RealKitchen.ENTITIES.register("storage", () -> {
            List<Block> blocks = new ArrayList<>();
            DEVICES.forEach(b -> blocks.add(b.get()));
            FURNITURE.forEach(b -> blocks.add(b.get()));
            return BlockEntityType.Builder.of(DeviceEntity::new, blocks.toArray(new Block[0])).build(null);
        });
    }

    private static void device(String name, String kind, int w, int h, int d) {
        RegistryObject<Block> block = RealKitchen.BLOCKS.register(name, () -> new DeviceBlock(kind, w, h, d,
                BlockBehaviour.Properties.of().strength(1f).sound(SoundType.METAL).noOcclusion()
                        .lightLevel(s -> s.getValue(DeviceBlock.ON) ? (kind.equals("light") ? 15 : kind.equals("screen") ? 6 : 0) : 0)));
        DEVICES.add(block);
        RealKitchen.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private static void furniture(String name, int w, int h, int d, boolean storage) {
        RegistryObject<Block> block = RealKitchen.BLOCKS.register(name, () -> new FurnitureBlock(w, h, d, storage,
                BlockBehaviour.Properties.of().strength(1f).sound(SoundType.WOOD).noOcclusion()));
        FURNITURE.add(block);
        RealKitchen.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }
}
