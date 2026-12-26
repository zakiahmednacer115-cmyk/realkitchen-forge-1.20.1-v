package com.realkitchen;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

public class FurnitureBlock extends ShapedBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty GLOSSY = BooleanProperty.create("glossy");
    public static final EnumProperty<DyeColor> PAINT = EnumProperty.create("paint", DyeColor.class);
    private final boolean storage;

    public FurnitureBlock(int w, int h, int d, boolean storage, Properties properties) {
        super(w, h, d, properties);
        this.storage = storage;
        registerDefaultState(stateDefinition.any().setValue(OPEN, false).setValue(GLOSSY, false).setValue(PAINT, DyeColor.BROWN));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, GLOSSY, PAINT);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack paint = player.getOffhandItem();
        if (player.getMainHandItem().is(Extra.BRUSH.get()) && paint.getItem() instanceof PaintItem p) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(PAINT, p.color).setValue(GLOSSY, p.glossy), 3);
                if (!player.getAbilities().instabuild) paint.shrink(1);
                level.playSound(null, pos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 1f, 1.2f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!storage) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!state.getValue(OPEN) || player.isShiftKeyDown()) {
            boolean open = !state.getValue(OPEN);
            level.setBlock(pos, state.setValue(OPEN, open), 3);
            level.playSound(null, pos, open ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.BLOCKS, 1f, 1f);
        } else if (level.getBlockEntity(pos) instanceof DeviceEntity e) {
            player.openMenu(new SimpleMenuProvider((id, inv, pl) -> ChestMenu.threeRows(id, inv, e.items), getName()));
        }
        return InteractionResult.CONSUME;
    }
}
