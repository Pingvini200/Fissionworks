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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public class RBMKControlRodBlock extends RBMKColumnBlock {
    /** Visual rod position: 0 = raised/withdrawn, 1 = mid, 2 = fully inserted (SCRAM). */
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 2);

    public RBMKControlRodBlock(Properties properties) {
        super(properties, RBMKControlRodBlockEntity::new, ModBlockEntities.RBMK_CONTROL_ROD, "tooltip.fissionworks.rbmk_control_rod");
        registerDefaultState(stateDefinition.any().setValue(STACKED, false).setValue(LID, 0).setValue(LEVEL, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LEVEL);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(STACKED)) return InteractionResult.PASS;
        if (state.getValue(LID) > 0 && player.isShiftKeyDown()) {
            popLid(state, level, pos, player);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof RBMKControlRodBlockEntity ctrl) {
            float delta = player.isShiftKeyDown() ? 0.10f : -0.10f;
            float next = Math.round((ctrl.getTargetInsertion() + delta) * 10.0f) / 10.0f;
            if (next < 0.0f) next = 1.0f;
            if (next > 1.0f) next = 0.0f;
            ctrl.setTargetInsertion(next);
            player.displayClientMessage(Component.translatable("message.fissionworks.rbmk.control_rod_set",
                    Math.round(ctrl.getTargetInsertion() * 100.0f)).withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
