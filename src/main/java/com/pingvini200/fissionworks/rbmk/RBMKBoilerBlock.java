package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public class RBMKBoilerBlock extends RBMKColumnBlock {
    public RBMKBoilerBlock(Properties properties) {
        super(properties, RBMKBoilerBlockEntity::new, ModBlockEntities.RBMK_BOILER, "tooltip.fissionworks.rbmk_boiler");
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.WATER_BUCKET) && level.getBlockEntity(pos) instanceof RBMKBoilerBlockEntity boiler) {
            if (!level.isClientSide) {
                int filled = boiler.getWaterTank().fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
                if (filled == 1000) {
                    if (!player.getAbilities().instabuild) {
                        player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                    }
                    player.displayClientMessage(Component.literal(
                            String.format("[RBMK BOILER] Water: %d / %d mB", boiler.getWaterTank().getFluidAmount(), boiler.getWaterTank().getCapacity())
                    ).withStyle(ChatFormatting.AQUA), true);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof RBMKBoilerBlockEntity boiler) {
            player.displayClientMessage(Component.literal(
                    String.format("[RBMK BOILER] Temp: %.1f°C | Water: %d mB | Steam: %d mB",
                            boiler.getTemperature(),
                            boiler.getWaterTank().getFluidAmount(),
                            boiler.getSteamTank().getFluidAmount())
            ).withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
