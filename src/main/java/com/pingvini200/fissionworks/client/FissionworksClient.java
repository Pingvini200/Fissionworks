package com.pingvini200.fissionworks.client;

import com.pingvini200.fissionworks.Fissionworks;
import com.pingvini200.fissionworks.client.hologram.HologramHudOverlay;
import com.pingvini200.fissionworks.client.hologram.HologramManager;
import com.pingvini200.fissionworks.client.hologram.HologramRenderer;
import com.pingvini200.fissionworks.client.hologram.MultiblockBlueprint;
import com.pingvini200.fissionworks.menu.*;
import com.pingvini200.fissionworks.radiation.RadiationRegistry;
import com.pingvini200.fissionworks.registry.ModFluids;
import com.pingvini200.fissionworks.registry.ModMenuTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = Fissionworks.MOD_ID, value = Dist.CLIENT)
public final class FissionworksClient {

    static {
        NeoForge.EVENT_BUS.addListener(FissionworksClient::onItemTooltip);
        NeoForge.EVENT_BUS.addListener(HologramRenderer::onRenderLevelStage);
    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.RBMK_CONSOLE.get(), RBMKConsoleScreen::new);
        event.register(ModMenuTypes.RBMK_FUEL_ROD.get(),
                (MenuScreens.ScreenConstructor<RBMKFuelRodMenu, NuclearMachineScreen<RBMKFuelRodMenu>>)
                        (m, inv, t) -> new NuclearMachineScreen<>(m, inv, t, NuclearMachineScreen.Mode.RBMK_FUEL));
        event.register(ModMenuTypes.RBMK_BOILER.get(),
                (MenuScreens.ScreenConstructor<RBMKBoilerMenu, NuclearMachineScreen<RBMKBoilerMenu>>)
                        (m, inv, t) -> new NuclearMachineScreen<>(m, inv, t, NuclearMachineScreen.Mode.RBMK_BOILER));
        event.register(ModMenuTypes.RBMK_OUTGASSER.get(),
                (MenuScreens.ScreenConstructor<RBMKOutgasserMenu, NuclearMachineScreen<RBMKOutgasserMenu>>)
                        (m, inv, t) -> new NuclearMachineScreen<>(m, inv, t, NuclearMachineScreen.Mode.RBMK_OUTGASSER));
        event.register(ModMenuTypes.CHEMICAL_CONVERTER.get(),
                (MenuScreens.ScreenConstructor<ChemicalConverterMenu, NuclearMachineScreen<ChemicalConverterMenu>>)
                        (m, inv, t) -> new NuclearMachineScreen<>(m, inv, t, NuclearMachineScreen.Mode.CHEMICAL_CONVERTER));
        event.register(ModMenuTypes.GAS_CENTRIFUGE.get(),
                (MenuScreens.ScreenConstructor<GasCentrifugeMenu, NuclearMachineScreen<GasCentrifugeMenu>>)
                        (m, inv, t) -> new NuclearMachineScreen<>(m, inv, t, NuclearMachineScreen.Mode.GAS_CENTRIFUGE));
        event.register(ModMenuTypes.FUEL_ASSEMBLER.get(),
                (MenuScreens.ScreenConstructor<FuelAssemblerMenu, NuclearMachineScreen<FuelAssemblerMenu>>)
                        (m, inv, t) -> new NuclearMachineScreen<>(m, inv, t, NuclearMachineScreen.Mode.FUEL_ASSEMBLER));
        event.register(ModMenuTypes.STEAM_TURBINE.get(),
                (MenuScreens.ScreenConstructor<SteamTurbineMenu, NuclearMachineScreen<SteamTurbineMenu>>)
                        (m, inv, t) -> new NuclearMachineScreen<>(m, inv, t, NuclearMachineScreen.Mode.STEAM_TURBINE));
        event.register(ModMenuTypes.TOKAMAK_CORE.get(), TokamakCoreScreen::new);
    }

    public static void openManualScreen() {
        Minecraft.getInstance().setScreen(new NuclearManualScreen());
    }

    public static void openManualScreen(int startPage) {
        Minecraft.getInstance().setScreen(new NuclearManualScreen(startPage));
    }

    public static void toggleTokamakHologram(BlockPos corePos) {
        HologramManager.toggle(MultiblockBlueprint.TOKAMAK_5X5, corePos);
    }

    public static void toggleRbmkHologram(BlockPos coreCenterPos) {
        HologramManager.toggle(MultiblockBlueprint.RBMK_5X5, coreCenterPos);
    }

    public static boolean clearHologramIfActive() {
        if (HologramManager.isActive()) {
            HologramManager.clear(true);
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(Fissionworks.MOD_ID, "radiation_hud"),
                new RadiationHudOverlay()
        );
        event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(Fissionworks.MOD_ID, "hologram_hud"),
                new HologramHudOverlay()
        );
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(tintedFluid(ModFluids.WATER_STILL, ModFluids.WATER_FLOW, 0xCC98FB98), ModFluids.HF_TYPE.get());
        event.registerFluidType(tintedFluid(ModFluids.WATER_STILL, ModFluids.WATER_FLOW, 0xCCD9F99D), ModFluids.UF6_TYPE.get());
        event.registerFluidType(tintedFluid(ModFluids.WATER_STILL, ModFluids.WATER_FLOW, 0xCCF1F5F9), ModFluids.HP_STEAM_TYPE.get());
        event.registerFluidType(tintedFluid(ModFluids.WATER_STILL, ModFluids.WATER_FLOW, 0xCCBAE6FD), ModFluids.SUPERHEATED_STEAM_TYPE.get());
        event.registerFluidType(tintedFluid(ModFluids.WATER_STILL, ModFluids.WATER_FLOW, 0xAA94A3B8), ModFluids.EXHAUST_STEAM_TYPE.get());
        event.registerFluidType(tintedFluid(ModFluids.LAVA_STILL, ModFluids.LAVA_FLOW, 0xFFFF6B00), ModFluids.CORIUM_TYPE.get());
        event.registerFluidType(tintedFluid(ModFluids.WATER_STILL, ModFluids.WATER_FLOW, 0xCC38BDF8), ModFluids.DEUTERIUM_TYPE.get());
        event.registerFluidType(tintedFluid(ModFluids.WATER_STILL, ModFluids.WATER_FLOW, 0xCC4ADE80), ModFluids.TRITIUM_TYPE.get());
        event.registerFluidType(tintedFluid(ModFluids.WATER_STILL, ModFluids.WATER_FLOW, 0xCCC084FC), ModFluids.HELIUM_3_TYPE.get());
        event.registerFluidType(tintedFluid(ModFluids.LAVA_STILL, ModFluids.LAVA_FLOW, 0xFFE879F9), ModFluids.PLASMA_TYPE.get());
    }

    private static IClientFluidTypeExtensions tintedFluid(ResourceLocation still, ResourceLocation flow, int tint) {
        return new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() { return still; }
            @Override public ResourceLocation getFlowingTexture() { return flow; }
            @Override public int getTintColor() { return tint; }
        };
    }

    private static void onItemTooltip(ItemTooltipEvent event) {
        float rad = RadiationRegistry.getItemRadiation(event.getItemStack());
        if (rad > 0.0f) {
            ChatFormatting color = rad >= 10.0f ? ChatFormatting.DARK_RED
                    : (rad >= 2.0f ? ChatFormatting.RED : ChatFormatting.YELLOW);
            event.getToolTip().add(Component.translatable("tooltip.fissionworks.radiation_rate",
                    String.format("%.2f", rad)).withStyle(color));
        }
    }

    private FissionworksClient() {}
}
