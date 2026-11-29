package com.pingvini200.fissionworks.item;

import com.pingvini200.fissionworks.client.FissionworksClient;
import com.pingvini200.fissionworks.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Interactive bilingual Nuclear Engineer's Handbook + In-World Multiblock Hologram Projector!
 * - Right-click: Open the 5-chapter engineering handbook with interactive diagrams & 1-click projections.
 * - Shift+Right-click on Tokamak Core / RBMK Console / RBMK Column: Snap 3D hologram onto that block!
 * - Shift+Right-click elsewhere while a hologram is active: Dismiss the projection.
 */
public class NuclearManualItem extends Item {
    public NuclearManualItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);

        if (state.is(ModBlocks.TOKAMAK_CORE.get())) {
            if (level.isClientSide) {
                FissionworksClient.toggleTokamakHologram(pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (state.is(ModBlocks.RBMK_CONSOLE.get())) {
            if (level.isClientSide) {
                // Console is placed at offset (0, 0, +3) in RBMK_5X5, so center core at (0, 0, -3)
                FissionworksClient.toggleRbmkHologram(pos.offset(0, 0, -3));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (isRbmkColumn(state)) {
            if (level.isClientSide) {
                FissionworksClient.toggleRbmkHologram(pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (level.isClientSide && FissionworksClient.clearHologramIfActive()) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            if (player.isShiftKeyDown()) {
                if (!FissionworksClient.clearHologramIfActive()) {
                    FissionworksClient.openManualScreen(2);
                }
            } else {
                FissionworksClient.openManualScreen();
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static boolean isRbmkColumn(BlockState st) {
        return st.is(ModBlocks.RBMK_FUEL_ROD.get())
                || st.is(ModBlocks.RBMK_MODERATOR.get())
                || st.is(ModBlocks.RBMK_CONTROL_ROD.get())
                || st.is(ModBlocks.RBMK_CONTROL_ROD_AUTO.get())
                || st.is(ModBlocks.RBMK_REFLECTOR.get())
                || st.is(ModBlocks.RBMK_BOILER.get())
                || st.is(ModBlocks.RBMK_ABSORBER.get())
                || st.is(ModBlocks.RBMK_OUTGASSER.get())
                || st.is(ModBlocks.RBMK_COOLER.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.fissionworks.nuclear_manual").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.fissionworks.nuclear_manual_hologram").withStyle(ChatFormatting.YELLOW));
    }
}
