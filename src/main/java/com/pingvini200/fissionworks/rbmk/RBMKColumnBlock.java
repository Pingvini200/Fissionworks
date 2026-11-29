package com.pingvini200.fissionworks.rbmk;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

public class RBMKColumnBlock extends Block implements EntityBlock {
    private final BiFunction<BlockPos, BlockState, ? extends RBMKColumnBlockEntity> beFactory;
    private final Supplier<? extends BlockEntityType<? extends RBMKColumnBlockEntity>> beTypeSupplier;
    private final String tooltipKey;

    public RBMKColumnBlock(Properties properties,
                           BiFunction<BlockPos, BlockState, ? extends RBMKColumnBlockEntity> beFactory,
                           Supplier<? extends BlockEntityType<? extends RBMKColumnBlockEntity>> beTypeSupplier,
                           String tooltipKey) {
        super(properties);
        this.beFactory = beFactory;
        this.beTypeSupplier = beTypeSupplier;
        this.tooltipKey = tooltipKey;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return beFactory.apply(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        if (type == beTypeSupplier.get()) {
            return (lvl, pos, st, be) -> {
                if (lvl instanceof ServerLevel sl && be instanceof RBMKColumnBlockEntity col) {
                    col.tickServer(sl);
                }
            };
        }
        return null;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY));
    }
}
