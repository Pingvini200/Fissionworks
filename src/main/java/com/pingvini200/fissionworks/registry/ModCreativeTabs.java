package com.pingvini200.fissionworks.registry;

import com.pingvini200.fissionworks.Fissionworks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Fissionworks.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB =
            TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.fissionworks"))
                    .icon(() -> new ItemStack(ModBlocks.RBMK_FUEL_ROD.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.NUCLEAR_MANUAL.get());

                        // RBMK Reactor Columns, Lids & Console (HBM Full Suite!)
                        output.accept(ModBlocks.RBMK_FUEL_ROD.get());
                        output.accept(ModBlocks.RBMK_MODERATOR.get());
                        output.accept(ModBlocks.RBMK_CONTROL_ROD.get());
                        output.accept(ModBlocks.RBMK_CONTROL_ROD_AUTO.get());
                        output.accept(ModBlocks.RBMK_REFLECTOR.get());
                        output.accept(ModBlocks.RBMK_BOILER.get());
                        output.accept(ModBlocks.RBMK_ABSORBER.get());
                        output.accept(ModBlocks.RBMK_OUTGASSER.get());
                        output.accept(ModBlocks.RBMK_COOLER.get());
                        output.accept(ModItems.RBMK_LID.get());
                        output.accept(ModItems.RBMK_GLASS_LID.get());
                        output.accept(ModBlocks.RBMK_CONSOLE.get());

                        // Fuel Cycle, Power & Shielding Machines
                        output.accept(ModBlocks.CHEMICAL_CONVERTER.get());
                        output.accept(ModBlocks.GAS_CENTRIFUGE.get());
                        output.accept(ModBlocks.FUEL_ASSEMBLER.get());
                        output.accept(ModBlocks.STEAM_TURBINE.get());
                        output.accept(ModBlocks.COOLING_TOWER.get());
                        output.accept(ModBlocks.DECONTAMINATOR.get());
                        output.accept(ModBlocks.WASTE_CASK.get());
                        output.accept(ModBlocks.LEAD_CRATE.get());

                        // Tools, Medical & Hazmat Suits
                        output.accept(ModItems.REACTOR_WRENCH.get());
                        output.accept(ModItems.GEIGER_COUNTER.get());
                        output.accept(ModItems.RADIATION_DOSIMETER.get());
                        output.accept(ModItems.RADAWAY.get());
                        output.accept(ModItems.IODINE_PILLS.get());
                        output.accept(ModItems.HAZMAT_HELMET.get());
                        output.accept(ModItems.HAZMAT_CHESTPLATE.get());
                        output.accept(ModItems.HAZMAT_LEGGINGS.get());
                        output.accept(ModItems.HAZMAT_BOOTS.get());
                        output.accept(ModItems.LEAD_HAZMAT_HELMET.get());
                        output.accept(ModItems.LEAD_HAZMAT_CHESTPLATE.get());
                        output.accept(ModItems.LEAD_HAZMAT_LEGGINGS.get());
                        output.accept(ModItems.LEAD_HAZMAT_BOOTS.get());

                        // Fuel Rods & Spent Rods
                        output.accept(ModItems.EMPTY_FUEL_ROD.get());
                        output.accept(ModItems.FUEL_ROD_LEU_235.get());
                        output.accept(ModItems.FUEL_ROD_MEU_235.get());
                        output.accept(ModItems.FUEL_ROD_HEU_235.get());
                        output.accept(ModItems.FUEL_ROD_MOX.get());
                        output.accept(ModItems.FUEL_ROD_TH_232.get());
                        output.accept(ModItems.FUEL_ROD_PU_239.get());
                        output.accept(ModItems.SPENT_FUEL_ROD_LEU.get());
                        output.accept(ModItems.SPENT_FUEL_ROD_MEU.get());
                        output.accept(ModItems.SPENT_FUEL_ROD_HEU.get());
                        output.accept(ModItems.SPENT_FUEL_ROD_MOX.get());
                        output.accept(ModItems.SPENT_FUEL_ROD_TH.get());
                        output.accept(ModItems.SPENT_FUEL_ROD_PU.get());

                        // Pellets & Isotopes
                        output.accept(ModItems.LEU_235_PELLET.get());
                        output.accept(ModItems.MEU_235_PELLET.get());
                        output.accept(ModItems.HEU_235_PELLET.get());
                        output.accept(ModItems.MOX_PELLET.get());
                        output.accept(ModItems.TH_232_PELLET.get());
                        output.accept(ModItems.PU_239_PELLET.get());
                        output.accept(ModItems.YELLOWCAKE_DUST.get());
                        output.accept(ModItems.URANIUM_238_DUST.get());
                        output.accept(ModItems.URANIUM_235_DUST.get());
                        output.accept(ModItems.THORIUM_232_DUST.get());
                        output.accept(ModItems.URANIUM_233_DUST.get());
                        output.accept(ModItems.PLUTONIUM_239_DUST.get());
                        output.accept(ModItems.NEPTUNIUM_237_DUST.get());
                        output.accept(ModItems.AMERICIUM_241_DUST.get());
                        output.accept(ModItems.POLONIUM_210_DUST.get());
                        output.accept(ModItems.NUCLEAR_WASTE.get());

                        // Materials, Ores, Structural & Fluids
                        output.accept(ModItems.RAW_URANINITE.get());
                        output.accept(ModItems.RAW_THORIUM.get());
                        output.accept(ModItems.RAW_LEAD.get());
                        output.accept(ModItems.RAW_ZIRCON.get());
                        output.accept(ModItems.RAW_BORON.get());
                        output.accept(ModItems.FLUORITE_GEM.get());
                        output.accept(ModItems.LEAD_INGOT.get());
                        output.accept(ModItems.LEAD_PLATE.get());
                        output.accept(ModItems.ZIRCALOY_INGOT.get());
                        output.accept(ModItems.ZIRCALOY_PLATE.get());
                        output.accept(ModItems.NUCLEAR_GRAPHITE_INGOT.get());
                        output.accept(ModItems.BORON_INGOT.get());
                        output.accept(ModItems.BERYLLIUM_INGOT.get());

                        output.accept(ModBlocks.URANINITE_ORE.get());
                        output.accept(ModBlocks.DEEPSLATE_URANINITE_ORE.get());
                        output.accept(ModBlocks.THORIUM_ORE.get());
                        output.accept(ModBlocks.DEEPSLATE_THORIUM_ORE.get());
                        output.accept(ModBlocks.FLUORITE_ORE.get());
                        output.accept(ModBlocks.DEEPSLATE_FLUORITE_ORE.get());
                        output.accept(ModBlocks.ZIRCON_ORE.get());
                        output.accept(ModBlocks.DEEPSLATE_ZIRCON_ORE.get());
                        output.accept(ModBlocks.LEAD_ORE.get());
                        output.accept(ModBlocks.DEEPSLATE_LEAD_ORE.get());
                        output.accept(ModBlocks.BORON_ORE.get());
                        output.accept(ModBlocks.DEEPSLATE_BORON_ORE.get());

                        output.accept(ModBlocks.LEAD_BLOCK.get());
                        output.accept(ModBlocks.ZIRCALOY_BLOCK.get());
                        output.accept(ModBlocks.NUCLEAR_GRAPHITE_BLOCK.get());
                        output.accept(ModBlocks.DEPLETED_URANIUM_BLOCK.get());
                        output.accept(ModBlocks.RADIATION_SHIELD_CONCRETE.get());
                        output.accept(ModBlocks.CORIUM_BLOCK.get());

                        output.accept(ModItems.HYDROFLUORIC_ACID_BUCKET.get());
                        output.accept(ModItems.UF6_GAS_BUCKET.get());
                        output.accept(ModItems.HP_STEAM_BUCKET.get());
                        output.accept(ModItems.SUPERHEATED_STEAM_BUCKET.get());
                        output.accept(ModItems.EXHAUST_STEAM_BUCKET.get());
                        output.accept(ModItems.MOLTEN_CORIUM_BUCKET.get());

                        // Tier 2 Endgame: Tokamak Fusion
                        output.accept(ModBlocks.TOKAMAK_CORE.get());
                        output.accept(ModBlocks.FUSION_MAGNET.get());
                        output.accept(ModBlocks.FUSION_CASING.get());
                        output.accept(ModItems.SUPERCONDUCTING_COIL.get());
                        output.accept(ModItems.LITHIUM_DUST.get());
                        output.accept(ModItems.TARGET_ROD_LITHIUM.get());
                        output.accept(ModItems.DEUTERIUM_CAPSULE.get());
                        output.accept(ModItems.TRITIUM_CAPSULE.get());
                        output.accept(ModItems.HELIUM_3_CAPSULE.get());
                        output.accept(ModItems.DEUTERIUM_BUCKET.get());
                        output.accept(ModItems.TRITIUM_BUCKET.get());
                        output.accept(ModItems.HELIUM_3_BUCKET.get());
                        output.accept(ModItems.FUSION_PLASMA_BUCKET.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}
