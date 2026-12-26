package com.realkitchen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class DeviceBlock extends ShapedBlock {
    public static final BooleanProperty ON = BooleanProperty.create("on");
    private final String kind;

    public DeviceBlock(String kind, int w, int h, int d, Properties properties) {
        super(w, h, d, properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(ON, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ON);
    }

    private static ItemStack cooked(Level level, ItemStack input) {
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SimpleContainer(input), level)
                .map(r -> r.getResultItem(level.registryAccess()).copy())
                .filter(ItemStack::isEdible).orElse(ItemStack.EMPTY);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof DeviceEntity e)) return InteractionResult.PASS;
        boolean powered = Power.isPowered(level, pos);
        String id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(this).getPath();
        if (powered && Functions.use(id, level, pos, player, hand)) return InteractionResult.CONSUME;
        if (kind.equals("store")) {
            MenuProvider menu = new SimpleMenuProvider((id, inv, p) -> ChestMenu.threeRows(id, inv, e.items), getName());
            player.openMenu(menu);
            return InteractionResult.CONSUME;
        }
        if (!powered) {
            player.displayClientMessage(Component.translatable("msg.realkitchen.nopower"), true);
            return InteractionResult.CONSUME;
        }
        if (kind.equals("cook")) {
            ItemStack held = player.getItemInHand(hand);
            if (e.items.getItem(0).isEmpty() && !cooked(level, held).isEmpty()) {
                e.items.setItem(0, held.split(1));
                level.setBlock(pos, state.setValue(ON, true), 3);
                level.scheduleTick(pos, this, 100);
            }
            return InteractionResult.CONSUME;
        }
        boolean on = !state.getValue(ON);
        level.setBlock(pos, state.setValue(ON, on), 3);
        if (on) level.scheduleTick(pos, this, 20);
        return InteractionResult.CONSUME;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ON)) return;
        boolean powered = Power.isPowered(level, pos);
        if (kind.equals("cook")) {
            if (powered && level.getBlockEntity(pos) instanceof DeviceEntity e) {
                ItemStack out = cooked(level, e.items.getItem(0));
                if (!out.isEmpty()) {
                    e.items.setItem(0, ItemStack.EMPTY);
                    Block.popResource(level, pos.above(), out);
                    level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1f, 1f);
                }
                level.setBlock(pos, state.setValue(ON, false), 3);
            } else {
                level.scheduleTick(pos, this, 20);
            }
        } else if (powered) {
            Functions.running(net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(this).getPath(), level, pos);
            if (kind.equals("music")) {
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.RECORDS, 1f, 0.5f + random.nextFloat());
            }
            level.scheduleTick(pos, this, 20);
        } else {
            level.setBlock(pos, state.setValue(ON, false), 3);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ON)) return;
        double x = pos.getX() + 0.3 + random.nextDouble() * 0.4;
        double z = pos.getZ() + 0.3 + random.nextDouble() * 0.4;
        double y = pos.getY() + 0.8;
        switch (kind) {
            case "steam", "cook" -> level.addParticle(ParticleTypes.CLOUD, x, y, z, 0, 0.03, 0);
            case "air" -> level.addParticle(ParticleTypes.POOF, x, pos.getY() + 0.5, z, 0, 0, 0.03);
            case "heat" -> level.addParticle(ParticleTypes.SMALL_FLAME, x, pos.getY() + 0.4, z, 0, 0.01, 0);
            case "spin" -> level.addParticle(ParticleTypes.SPLASH, x, y + 0.2, z, 0, 0, 0);
            case "music" -> level.addParticle(ParticleTypes.NOTE, x, y + 0.3, z, random.nextDouble(), 0, 0);
            default -> { }
        }
        if ((kind.equals("sound") || kind.equals("spin")) && random.nextInt(3) == 0) {
            level.playLocalSound(x, y, z, SoundEvents.MINECART_RIDING, SoundSource.BLOCKS, 0.3f, 1.6f, false);
        }
    }
}
