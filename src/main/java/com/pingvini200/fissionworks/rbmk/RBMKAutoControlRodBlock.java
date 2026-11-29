package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class RBMKAutoControlRodBlock extends RBMKColumnBlock {
    public RBMKAutoControlRodBlock(Properties properties) {
        super(properties, RBMKAutoControlRodBlockEntity::new, ModBlockEntities.RBMK_CONTROL_ROD_AUTO, "tooltip.fissionworks.rbmk_control_rod_auto");
        registerDefaultState(stateDefinition.any()
                .setValue(STACKED, false)
                .setValue(LID, 0)
                .setValue(RBMKControlRodBlock.LEVEL, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(RBMKControlRodBlock.LEVEL);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(STACKED)) return InteractionResult.PASS;
        if (state.getValue(LID) > 0 && player.isShiftKeyDown()) {
            popLid(state, level, pos, player);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof RBMKAutoControlRodBlockEntity auto) {
            int nextC = auto.cycleTargetTemp();
            player.displayClientMessage(Component.translatable("message.fissionworks.rbmk.auto_rod_set",
                    nextC, Math.round(auto.getInsertion() * 100.0f)).withStyle(ChatFormatting.GREEN), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
