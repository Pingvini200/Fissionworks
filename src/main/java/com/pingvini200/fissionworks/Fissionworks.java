package com.pingvini200.fissionworks;

import com.pingvini200.fissionworks.config.FissionworksConfig;
import com.pingvini200.fissionworks.network.ModNetworking;
import com.pingvini200.fissionworks.radiation.RadiationHandler;
import com.pingvini200.fissionworks.radiation.RadiationRegistry;
import com.pingvini200.fissionworks.registry.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Fissionworks.MOD_ID)
public class Fissionworks {
    public static final String MOD_ID = "fissionworks";
    public static final Logger LOGGER = LoggerFactory.getLogger("Fissionworks");

    public Fissionworks(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, FissionworksConfig.SPEC);

        ModDataComponents.DATA_COMPONENTS.register(modBus);
        ModAttachments.ATTACHMENTS.register(modBus);
        ModArmorMaterials.ARMOR_MATERIALS.register(modBus);
        ModFluids.FLUID_TYPES.register(modBus);
        ModFluids.FLUIDS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenuTypes.MENUS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);

        modBus.addListener(this::onCommonSetup);
        modBus.addListener(ModNetworking::register);
        modBus.addListener(this::onRegisterCapabilities);

        NeoForge.EVENT_BUS.addListener(RadiationHandler::onLevelTick);
        NeoForge.EVENT_BUS.addListener(RadiationHandler::onPlayerTick);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            RadiationRegistry.registerDefaults();
            LOGGER.info("Fissionworks initialized — RBMK physics, fuel cycle, steam loop & radiation systems online.");
        });
    }

    private void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        // RBMK Fuel Rod: Smart Item capability (inserts fresh rods, extracts ONLY spent rods & bred Tritium!)
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.RBMK_FUEL_ROD.get(),
                (be, side) -> be.getAutomationHandler());
        // RBMK Boiler: Fluid capability (Water in / Steam out)
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.RBMK_BOILER.get(),
                (be, side) -> be.getFluidHandler());
        // RBMK Outgasser: Smart Item capability (Input slot 0 / Output slot 1)
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.RBMK_OUTGASSER.get(),
                (be, side) -> be.getAutomationHandler());
        // RBMK Cryo Cooler: Fluid capability (Water coolant in)
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.RBMK_COOLER.get(),
                (be, side) -> be.getFluidHandler());

        // Chemical Converter: Item + Fluid + Energy
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.CHEMICAL_CONVERTER.get(),
                (be, side) -> be.getItems());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.CHEMICAL_CONVERTER.get(),
                (be, side) -> be.getFluidHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.CHEMICAL_CONVERTER.get(),
                (be, side) -> be.getEnergy());

        // Gas Centrifuge: Item + Fluid + Energy
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.GAS_CENTRIFUGE.get(),
                (be, side) -> be.getItems());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.GAS_CENTRIFUGE.get(),
                (be, side) -> be.getUf6Tank());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.GAS_CENTRIFUGE.get(),
                (be, side) -> be.getEnergy());

        // Fuel Assembler: Item + Energy
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.FUEL_ASSEMBLER.get(),
                (be, side) -> be.getItems());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.FUEL_ASSEMBLER.get(),
                (be, side) -> be.getEnergy());

        // Steam Turbine: Fluid (#c:steam in / exhaust out) + Energy out
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.STEAM_TURBINE.get(),
                (be, side) -> be.getFluidHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.STEAM_TURBINE.get(),
                (be, side) -> be.getEnergy());

        // Cooling Tower: Fluid (exhaust in / water out)
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.COOLING_TOWER.get(),
                (be, side) -> be.getFluidHandler());

        // Decontaminator: Energy
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.DECONTAMINATOR.get(),
                (be, side) -> be.getEnergy());

        // Tokamak Fusion Core: Item + Fluid (#c:deuterium/#c:tritium/#c:helium_3 + Superheated Steam out) + Energy
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.TOKAMAK_CORE.get(),
                (be, side) -> be.getItems());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.TOKAMAK_CORE.get(),
                (be, side) -> be.getFluidHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.TOKAMAK_CORE.get(),
                (be, side) -> be.getEnergy());
    }
}
