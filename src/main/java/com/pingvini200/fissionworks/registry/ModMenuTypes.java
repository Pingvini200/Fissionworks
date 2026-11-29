package com.pingvini200.fissionworks.registry;

import com.pingvini200.fissionworks.Fissionworks;
import com.pingvini200.fissionworks.menu.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Fissionworks.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<RBMKFuelRodMenu>> RBMK_FUEL_ROD =
            MENUS.register("rbmk_fuel_rod", () -> IMenuTypeExtension.create(RBMKFuelRodMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<RBMKBoilerMenu>> RBMK_BOILER =
            MENUS.register("rbmk_boiler", () -> IMenuTypeExtension.create(RBMKBoilerMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<RBMKOutgasserMenu>> RBMK_OUTGASSER =
            MENUS.register("rbmk_outgasser", () -> IMenuTypeExtension.create(RBMKOutgasserMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<RBMKConsoleMenu>> RBMK_CONSOLE =
            MENUS.register("rbmk_console", () -> IMenuTypeExtension.create(RBMKConsoleMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ChemicalConverterMenu>> CHEMICAL_CONVERTER =
            MENUS.register("chemical_converter", () -> IMenuTypeExtension.create(ChemicalConverterMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<GasCentrifugeMenu>> GAS_CENTRIFUGE =
            MENUS.register("gas_centrifuge", () -> IMenuTypeExtension.create(GasCentrifugeMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<FuelAssemblerMenu>> FUEL_ASSEMBLER =
            MENUS.register("fuel_assembler", () -> IMenuTypeExtension.create(FuelAssemblerMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<SteamTurbineMenu>> STEAM_TURBINE =
            MENUS.register("steam_turbine", () -> IMenuTypeExtension.create(SteamTurbineMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<TokamakCoreMenu>> TOKAMAK_CORE =
            MENUS.register("tokamak_core", () -> IMenuTypeExtension.create(TokamakCoreMenu::new));

    private ModMenuTypes() {}
}
