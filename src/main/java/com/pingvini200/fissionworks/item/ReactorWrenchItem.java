package com.pingvini200.fissionworks.item;

import com.pingvini200.fissionworks.rbmk.RBMKColumnBlockEntity;
import com.pingvini200.fissionworks.rbmk.RBMKConsoleBlockEntity;
import com.pingvini200.fissionworks.rbmk.RBMKControlRodBlockEntity;
import com.pingvini200.fissionworks.rbmk.RBMKFuelRodBlockEntity;
import com.pingvini200.fissionworks.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;

/**
 * Reactor Engineering Wrench:
 * - Shift+Right-Click any RBMK Column to store its coordinates.
 * - Shift+Right-Click an RBMK Control Console to link it to that reactor core.
 * - Right-Click any RBMK Column to print live telemetry (temp, flux, insertion, fuel).
 */
public class ReactorWrenchItem extends Item {
    public ReactorWrenchItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player == null) return InteractionResult.PASS;

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof RBMKColumnBlockEntity column) {
            if (!level.isClientSide) {
                if (player.isShiftKeyDown()) {
                    stack.set(ModDataComponents.LINKED_POS.get(), pos.immutable());
                    player.displayClientMessage(Component.translatable("message.fissionworks.wrench.saved",
                            pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.AQUA), true);
                } else {
                    String extra = "";
                    if (column instanceof RBMKFuelRodBlockEntity fuel) {
                        extra = String.format(" | Flux: %.1f | Xe: %.1f%%", fuel.getLastEmittedFlux(), fuel.getXenonLevel());
                    } else if (column instanceof RBMKControlRodBlockEntity ctrl) {
                        extra = String.format(" | Rod: %d%%", Math.round(ctrl.getInsertion() * 100.0f));
                    }
                    player.displayClientMessage(Component.literal(
                            String.format("[RBMK %s] Temp: %.1f°C%s", column.getColumnTag(), column.getTemperature(), extra)
                    ).withStyle(column.getTemperature() > 1100 ? ChatFormatting.RED : ChatFormatting.YELLOW), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (be instanceof RBMKConsoleBlockEntity console) {
            if (!level.isClientSide) {
                BlockPos target = stack.get(ModDataComponents.LINKED_POS.get());
                if (target != null) {
                    console.setCoreAnchor(target);
                    player.displayClientMessage(Component.translatable("message.fissionworks.wrench.linked",
                            target.getX(), target.getY(), target.getZ()).withStyle(ChatFormatting.GREEN), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.fissionworks.wrench.no_target")
                            .withStyle(ChatFormatting.RED), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.fissionworks.reactor_wrench").withStyle(ChatFormatting.GRAY));
        BlockPos linked = stack.get(ModDataComponents.LINKED_POS.get());
        if (linked != null) {
            tooltip.add(Component.translatable("tooltip.fissionworks.reactor_wrench.linked",
                    linked.getX(), linked.getY(), linked.getZ()).withStyle(ChatFormatting.AQUA));
        }
    }
}
