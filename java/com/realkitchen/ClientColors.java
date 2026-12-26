package com.realkitchen;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RealKitchen.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientColors {
    private static int rgb(DyeColor c) {
        float[] f = c.getTextureDiffuseColors();
        return ((int) (f[0] * 255) << 16) | ((int) (f[1] * 255) << 8) | (int) (f[2] * 255);
    }

    @SubscribeEvent
    public static void blocks(RegisterColorHandlersEvent.Block event) {
        Block[] furniture = Extra.FURNITURE.stream().map(r -> r.get()).toArray(Block[]::new);
        event.register((state, level, pos, index) -> rgb(state.getValue(FurnitureBlock.PAINT)), furniture);
    }

    @SubscribeEvent
    public static void items(RegisterColorHandlersEvent.Item event) {
        Extra.PAINTS.forEach(r -> event.register((stack, layer) ->
                layer == 0 ? rgb(((PaintItem) stack.getItem()).color) : -1, r.get()));
        Extra.FURNITURE.forEach(r -> event.register((stack, layer) -> rgb(DyeColor.BROWN), r.get()));
    }
}
