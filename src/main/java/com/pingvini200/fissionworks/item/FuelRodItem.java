package com.pingvini200.fissionworks.item;

import com.pingvini200.fissionworks.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class FuelRodItem extends Item {
    private final FuelType fuelType;

    public FuelRodItem(FuelType fuelType, Properties properties) {
        super(properties.stacksTo(1));
        this.fuelType = fuelType;
    }

    public FuelType getFuelType() {
        return fuelType;
    }

    public static float getDepletion(ItemStack stack) {
        return Mth.clamp(stack.getOrDefault(ModDataComponents.FUEL_DEPLETION.get(), 0.0f), 0.0f, 1.0f);
    }

    public static void setDepletion(ItemStack stack, float depletion) {
        stack.set(ModDataComponents.FUEL_DEPLETION.get(), Mth.clamp(depletion, 0.0f, 1.0f));
    }

    public static float getXenon(ItemStack stack) {
        return Mth.clamp(stack.getOrDefault(ModDataComponents.FUEL_XENON.get(), 0.0f), 0.0f, 100.0f);
    }

    public static void setXenon(ItemStack stack, float xenon) {
        stack.set(ModDataComponents.FUEL_XENON.get(), Mth.clamp(xenon, 0.0f, 100.0f));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getDepletion(stack) > 0.001f;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round((1.0f - getDepletion(stack)) * 13.0f);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float remain = 1.0f - getDepletion(stack);
        return Mth.hsvToRgb(remain * 0.35f, 0.9f, 0.95f);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        float depletion = getDepletion(stack);
        float xenon = getXenon(stack);
        tooltip.add(Component.translatable("tooltip.fissionworks.fuel.enrichment",
                String.format("%.1f%%", (1.0f - depletion) * 100.0f)).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.fissionworks.fuel.flux",
                String.format("%.1f", fuelType.fluxYield)).withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.fissionworks.fuel.melting",
                String.format("%.0f°C", fuelType.meltingPoint)).withStyle(ChatFormatting.RED));
        if (xenon > 0.5f) {
            tooltip.add(Component.translatable("tooltip.fissionworks.fuel.xenon",
                    String.format("%.1f%%", xenon)).withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (fuelType == FuelType.MOX) {
            tooltip.add(Component.translatable("tooltip.fissionworks.fuel.mox_hint").withStyle(ChatFormatting.GOLD));
        } else if (fuelType == FuelType.TH_232) {
            tooltip.add(Component.translatable("tooltip.fissionworks.fuel.thorium_hint").withStyle(ChatFormatting.GREEN));
        }
    }
}
