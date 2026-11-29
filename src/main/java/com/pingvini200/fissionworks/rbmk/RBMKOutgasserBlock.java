package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class RBMKOutgasserBlock extends RBMKColumnBlock {
    public RBMKOutgasserBlock(Properties properties) {
        super(properties, RBMKOutgasserBlockEntity::new, ModBlockEntities.RBMK_OUTGASSER, "tooltip.fissionworks.rbmk_outgasser");
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(STACKED)) return InteractionResult.PASS;
        if (state.getValue(LID) > 0 && player.isShiftKeyDown()) {
            popLid(state, level, pos, player);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof RBMKOutgasserBlockEntity be) {
            player.openMenu(be, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof RBMKOutgasserBlockEntity out) {
                for (int i = 0; i < out.getItems().getSlots(); i++) {
                    ItemStack st = out.getItems().getStackInSlot(i);
                    if (!st.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), st);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
