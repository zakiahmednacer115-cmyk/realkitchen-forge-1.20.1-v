package com.realkitchen;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(RealKitchen.ID)
public class RealKitchen {
    public static final String ID = "realkitchen";
    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final RegistryObject<Block> GENERATOR = BLOCKS.register("generator", () -> new Block(metal()));
    public static final RegistryObject<Block> OUTLET = BLOCKS.register("outlet", () -> new Block(metal()));
    public static final RegistryObject<Block> WIRE = BLOCKS.register("wire", () -> new WireBlock(BlockBehaviour.Properties.of().strength(0.3f).sound(SoundType.WOOL).noOcclusion()));
    public static final RegistryObject<Block> OVEN = BLOCKS.register("oven", () -> new OvenBlock(metal()));

    public static final RegistryObject<Item> FLOUR = item("flour");
    public static final RegistryObject<Item> CAKE_BATTER = item("cake_batter");
    public static final RegistryObject<Item> BREAD_DOUGH = item("bread_dough");
    public static final RegistryObject<Item> BAKED_CAKE = food("baked_cake", 10, 0.6f);
    public static final RegistryObject<Item> BURNT_FOOD = food("burnt_food", 1, 0.1f);

    public static final RegistryObject<BlockEntityType<OvenBlockEntity>> OVEN_ENTITY = ENTITIES.register("oven",
            () -> BlockEntityType.Builder.of(OvenBlockEntity::new, OVEN.get()).build(null));

    static {
        for (RegistryObject<Block> b : java.util.List.of(GENERATOR, OUTLET, WIRE, OVEN)) {
            ITEMS.register(b.getId().getPath(), () -> new BlockItem(b.get(), new Item.Properties()));
        }
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.realkitchen"))
                .icon(() -> new ItemStack(BAKED_CAKE.get()))
                .displayItems((params, out) -> {
                    ITEMS.getEntries().forEach(i -> out.accept(i.get()));
                    out.accept(cookbook());
                })
                .build());
    }

    private static ItemStack cookbook() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        var pages = new net.minecraft.nbt.ListTag();
        for (int i = 1; i <= 10; i++) {
            pages.add(net.minecraft.nbt.StringTag.valueOf("{\"translate\":\"book.realkitchen." + i + "\"}"));
        }
        book.getOrCreateTag().putString("title", "كتاب الطبخ");
        book.getOrCreateTag().putString("author", "Real Kitchen");
        book.getOrCreateTag().put("pages", pages);
        return book;
    }

    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.METAL);
    }

    private static RegistryObject<Item> item(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> food(String name, int nutrition, float saturation) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().food(
                new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturation).build())));
    }

    public RealKitchen() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        Extra.init();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        TABS.register(bus);
    }
}
