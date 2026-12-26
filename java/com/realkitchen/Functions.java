package com.realkitchen;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** What each device actually does. */
public final class Functions {
    private static Item mod(String name) {
        return Extra.FOODS.get(name).get();
    }

    private static boolean convert(Level level, BlockPos pos, Player player, ItemStack held, int need, ItemStack out, ItemStack back) {
        if (held.getCount() < need) {
            player.displayClientMessage(Component.translatable("msg.realkitchen.need", need), true);
            return true;
        }
        if (!player.getAbilities().instabuild) {
            if (out.getItem() instanceof DishItem && !out.is(mod("soup"))) {
                int slot = player.getInventory().findSlotMatchingItem(new ItemStack(mod("cup")));
                if (slot < 0) {
                    player.displayClientMessage(Component.translatable("msg.realkitchen.cup"), true);
                    return true;
                }
                player.getInventory().getItem(slot).shrink(1);
            }
            held.shrink(need);
        }
        give(player, out);
        if (!back.isEmpty()) give(player, back);
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1f, 1.2f);
        return true;
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    private static ItemStack of(Item item, int count) {
        return new ItemStack(item, count);
    }

    private static boolean has(Player player, String name) {
        return player.getInventory().findSlotMatchingItem(new ItemStack(mod(name))) >= 0;
    }

    /** Returns true if the held item or the click was used by this device. */
    public static boolean use(String id, Level level, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack h = player.getItemInHand(hand);
        ItemStack none = ItemStack.EMPTY;
        boolean waterBottle = h.is(Items.POTION) && PotionUtils.getPotion(h) == Potions.WATER;
        switch (id) {
            case "stove":
            case "hot_plate":
                if (h.is(Items.EGG) && has(player, "frying_pan")) return convert(level, pos, player, h, 1, of(mod("fried_egg"), 1), none);
                if ((h.is(Items.CARROT) || h.is(Items.POTATO)) && has(player, "cooking_pot")) {
                    int bowl = player.getInventory().findSlotMatchingItem(new ItemStack(Items.BOWL));
                    if (bowl >= 0) {
                        player.getInventory().getItem(bowl).shrink(1);
                        return convert(level, pos, player, h, 1, of(mod("soup"), 1), none);
                    }
                }
                break;
            case "freezer":
                if (h.is(Items.WATER_BUCKET)) return convert(level, pos, player, h, 1, of(Items.ICE, 1), of(Items.BUCKET, 1));
                break;
            case "dishwasher":
                if (h.is(Items.POTION) || h.is(Items.HONEY_BOTTLE)) return convert(level, pos, player, h, 1, of(Items.GLASS_BOTTLE, 1), none);
                break;
            case "washing_machine":
                if (h.is(ItemTags.WOOL) && !h.is(Items.WHITE_WOOL)) return convert(level, pos, player, h, 1, of(Items.WHITE_WOOL, 1), none);
                if (h.getItem() instanceof DyeableLeatherItem leather && leather.hasCustomColor(h)) {
                    leather.clearColor(h);
                    return true;
                }
                break;
            case "dryer":
                if (h.is(Items.WET_SPONGE)) return convert(level, pos, player, h, 1, of(Items.SPONGE, 1), none);
                break;
            case "coffee_grinder":
                if (h.is(Items.COCOA_BEANS)) return convert(level, pos, player, h, 1, of(mod("coffee_powder"), 2), none);
                break;
            case "coffee_maker":
                if (h.is(mod("coffee_powder"))) return convert(level, pos, player, h, 1, of(mod("coffee"), 1), none);
                break;
            case "espresso_machine":
                if (h.is(mod("coffee_powder"))) return convert(level, pos, player, h, 2, of(mod("espresso"), 1), none);
                break;
            case "kettle":
                if (waterBottle) return convert(level, pos, player, h, 1, of(mod("tea"), 1), none);
                break;
            case "blender":
                if (h.is(Items.MELON_SLICE)) return convert(level, pos, player, h, 2, of(mod("melon_juice"), 1), none);
                break;
            case "juicer":
                if (h.is(Items.APPLE)) return convert(level, pos, player, h, 1, of(mod("apple_juice"), 1), none);
                break;
            case "food_processor":
                if (h.is(Items.WHEAT)) return convert(level, pos, player, h, 1, of(RealKitchen.FLOUR.get(), 3), none);
                if (h.is(Items.BONE)) return convert(level, pos, player, h, 1, of(Items.BONE_MEAL, 6), none);
                break;
            case "mixer":
            case "stand_mixer":
                if (h.is(RealKitchen.FLOUR.get())) return convert(level, pos, player, h, 3, of(RealKitchen.BREAD_DOUGH.get(), 1), none);
                break;
            case "meat_grinder":
                if (h.is(Items.ROTTEN_FLESH)) return convert(level, pos, player, h, 4, of(Items.LEATHER, 1), none);
                break;
            case "sewing_machine":
                if (h.is(Items.STRING)) return convert(level, pos, player, h, 4, of(Items.WHITE_WOOL, 2), none);
                break;
            case "printer":
                if (h.is(Items.PAPER)) return convert(level, pos, player, h, 3, of(Items.BOOK, 1), none);
                break;
            case "bread_machine":
                if (h.is(RealKitchen.FLOUR.get())) return convert(level, pos, player, h, 3, of(Items.BREAD, 1), none);
                break;
            case "popcorn_maker":
                if (h.is(Items.WHEAT)) return convert(level, pos, player, h, 1, of(mod("popcorn"), 2), none);
                break;
            case "pizza_oven":
                if (h.is(RealKitchen.BREAD_DOUGH.get())) return convert(level, pos, player, h, 1, of(mod("pizza"), 1), none);
                break;
            case "waffle_maker":
                if (h.is(RealKitchen.CAKE_BATTER.get())) return convert(level, pos, player, h, 1, of(mod("waffle"), 2), none);
                break;
            case "toaster":
            case "sandwich_maker":
                if (h.is(Items.BREAD)) return convert(level, pos, player, h, 1, of(mod("toast"), 2), none);
                break;
            case "steam_iron":
            case "phone_charger":
                if (h.isDamaged() && player.experienceLevel > 0) {
                    h.setDamageValue(Math.max(0, h.getDamageValue() - 50));
                    player.giveExperienceLevels(-1);
                    return true;
                }
                break;
            case "water_heater":
                if (h.is(Items.BUCKET)) return convert(level, pos, player, h, 1, of(Items.WATER_BUCKET, 1), none);
                break;
            case "vacuum_cleaner":
                for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(8))) e.playerTouch(player);
                return true;
            case "television":
            case "computer":
            case "laptop":
            case "tablet": {
                long t = (level.getDayTime() + 6000) % 24000;
                String clock = String.format("%02d:%02d", t / 1000, (t % 1000) * 60 / 1000);
                Component weather = Component.translatable(level.isRaining() ? "msg.realkitchen.rain" : "msg.realkitchen.sun");
                player.displayClientMessage(Component.translatable("msg.realkitchen.news", clock, weather,
                        pos.getX(), pos.getY(), pos.getZ()), false);
                return false;
            }
            case "doorbell":
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 3f, 0.8f);
                return true;
            default:
                break;
        }
        return false;
    }

    /** Runs once a second while a device is switched on and powered. */
    public static void running(String id, ServerLevel level, BlockPos pos) {
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(6))) {
            switch (id) {
                case "air_conditioner", "fan", "ceiling_fan", "hair_dryer" -> p.clearFire();
                case "air_purifier" -> p.removeEffect(MobEffects.POISON);
                case "heater", "electric_fireplace" -> p.setTicksFrozen(0);
                case "alarm_clock" -> {
                    if (level.getDayTime() % 24000 < 1000) {
                        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 2f, 2f);
                    }
                }
                default -> { }
            }
        }
        if (id.equals("humidifier")) {
            for (BlockPos p : BlockPos.betweenClosed(pos.offset(-4, -2, -4), pos.offset(4, 1, 4))) {
                BlockState s = level.getBlockState(p);
                if (s.is(Blocks.FARMLAND)) level.setBlock(p, s.setValue(FarmBlock.MOISTURE, 7), 2);
            }
        }
    }
}
