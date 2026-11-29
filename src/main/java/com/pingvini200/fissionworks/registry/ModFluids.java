package com.pingvini200.fissionworks.registry;

import com.pingvini200.fissionworks.Fissionworks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Fissionworks.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, Fissionworks.MOD_ID);

    public static final ResourceLocation WATER_STILL = ResourceLocation.withDefaultNamespace("block/water_still");
    public static final ResourceLocation WATER_FLOW = ResourceLocation.withDefaultNamespace("block/water_flow");
    public static final ResourceLocation LAVA_STILL = ResourceLocation.withDefaultNamespace("block/lava_still");
    public static final ResourceLocation LAVA_FLOW = ResourceLocation.withDefaultNamespace("block/lava_flow");

    // 1. Hydrofluoric Acid (HF)
    public static final DeferredHolder<FluidType, FluidType> HF_TYPE = FLUID_TYPES.register("hydrofluoric_acid",
            () -> new FluidType(FluidType.Properties.create().density(1150).viscosity(1000).temperature(300)));
    public static final Supplier<FlowingFluid> HF_SOURCE = FLUIDS.register("hydrofluoric_acid",
            () -> new BaseFlowingFluid.Source(hfProps()));
    public static final Supplier<FlowingFluid> HF_FLOWING = FLUIDS.register("flowing_hydrofluoric_acid",
            () -> new BaseFlowingFluid.Flowing(hfProps()));

    private static BaseFlowingFluid.Properties hfProps() {
        return new BaseFlowingFluid.Properties(HF_TYPE, HF_SOURCE, HF_FLOWING)
                .bucket(ModItems.HYDROFLUORIC_ACID_BUCKET);
    }

    // 2. Uranium Hexafluoride Gas (UF6)
    public static final DeferredHolder<FluidType, FluidType> UF6_TYPE = FLUID_TYPES.register("uf6_gas",
            () -> new FluidType(FluidType.Properties.create().density(-200).viscosity(400).temperature(335)));
    public static final Supplier<FlowingFluid> UF6_SOURCE = FLUIDS.register("uf6_gas",
            () -> new BaseFlowingFluid.Source(uf6Props()));
    public static final Supplier<FlowingFluid> UF6_FLOWING = FLUIDS.register("flowing_uf6_gas",
            () -> new BaseFlowingFluid.Flowing(uf6Props()));

    private static BaseFlowingFluid.Properties uf6Props() {
        return new BaseFlowingFluid.Properties(UF6_TYPE, UF6_SOURCE, UF6_FLOWING)
                .bucket(ModItems.UF6_GAS_BUCKET);
    }

    // 3. High-Pressure Steam (HP Steam -> #c:steam)
    public static final DeferredHolder<FluidType, FluidType> HP_STEAM_TYPE = FLUID_TYPES.register("hp_steam",
            () -> new FluidType(FluidType.Properties.create().density(-500).viscosity(200).temperature(580)));
    public static final Supplier<FlowingFluid> HP_STEAM_SOURCE = FLUIDS.register("hp_steam",
            () -> new BaseFlowingFluid.Source(hpSteamProps()));
    public static final Supplier<FlowingFluid> HP_STEAM_FLOWING = FLUIDS.register("flowing_hp_steam",
            () -> new BaseFlowingFluid.Flowing(hpSteamProps()));

    private static BaseFlowingFluid.Properties hpSteamProps() {
        return new BaseFlowingFluid.Properties(HP_STEAM_TYPE, HP_STEAM_SOURCE, HP_STEAM_FLOWING)
                .bucket(ModItems.HP_STEAM_BUCKET);
    }

    // 4. Superheated Steam (#c:steam)
    public static final DeferredHolder<FluidType, FluidType> SUPERHEATED_STEAM_TYPE = FLUID_TYPES.register("superheated_steam",
            () -> new FluidType(FluidType.Properties.create().density(-700).viscosity(150).temperature(920).lightLevel(3)));
    public static final Supplier<FlowingFluid> SUPERHEATED_STEAM_SOURCE = FLUIDS.register("superheated_steam",
            () -> new BaseFlowingFluid.Source(superheatedSteamProps()));
    public static final Supplier<FlowingFluid> SUPERHEATED_STEAM_FLOWING = FLUIDS.register("flowing_superheated_steam",
            () -> new BaseFlowingFluid.Flowing(superheatedSteamProps()));

    private static BaseFlowingFluid.Properties superheatedSteamProps() {
        return new BaseFlowingFluid.Properties(SUPERHEATED_STEAM_TYPE, SUPERHEATED_STEAM_SOURCE, SUPERHEATED_STEAM_FLOWING)
                .bucket(ModItems.SUPERHEATED_STEAM_BUCKET);
    }

    // 5. Exhaust Low-Pressure Steam (Condensed in Cooling Tower back to Water)
    public static final DeferredHolder<FluidType, FluidType> EXHAUST_STEAM_TYPE = FLUID_TYPES.register("exhaust_steam",
            () -> new FluidType(FluidType.Properties.create().density(-300).viscosity(300).temperature(375)));
    public static final Supplier<FlowingFluid> EXHAUST_STEAM_SOURCE = FLUIDS.register("exhaust_steam",
            () -> new BaseFlowingFluid.Source(exhaustSteamProps()));
    public static final Supplier<FlowingFluid> EXHAUST_STEAM_FLOWING = FLUIDS.register("flowing_exhaust_steam",
            () -> new BaseFlowingFluid.Flowing(exhaustSteamProps()));

    private static BaseFlowingFluid.Properties exhaustSteamProps() {
        return new BaseFlowingFluid.Properties(EXHAUST_STEAM_TYPE, EXHAUST_STEAM_SOURCE, EXHAUST_STEAM_FLOWING)
                .bucket(ModItems.EXHAUST_STEAM_BUCKET);
    }

    // 6. Molten Corium (Meltdown byproduct)
    public static final DeferredHolder<FluidType, FluidType> CORIUM_TYPE = FLUID_TYPES.register("molten_corium",
            () -> new FluidType(FluidType.Properties.create().density(7000).viscosity(8000).temperature(2400).lightLevel(12)));
    public static final Supplier<FlowingFluid> CORIUM_SOURCE = FLUIDS.register("molten_corium",
            () -> new BaseFlowingFluid.Source(coriumProps()));
    public static final Supplier<FlowingFluid> CORIUM_FLOWING = FLUIDS.register("flowing_molten_corium",
            () -> new BaseFlowingFluid.Flowing(coriumProps()));

    private static BaseFlowingFluid.Properties coriumProps() {
        return new BaseFlowingFluid.Properties(CORIUM_TYPE, CORIUM_SOURCE, CORIUM_FLOWING)
                .bucket(ModItems.MOLTEN_CORIUM_BUCKET);
    }

    // 7. Deuterium Gas (#c:deuterium — GTCEu Fusion compatible!)
    public static final DeferredHolder<FluidType, FluidType> DEUTERIUM_TYPE = FLUID_TYPES.register("deuterium",
            () -> new FluidType(FluidType.Properties.create().density(-600).viscosity(200).temperature(300)));
    public static final Supplier<FlowingFluid> DEUTERIUM_SOURCE = FLUIDS.register("deuterium",
            () -> new BaseFlowingFluid.Source(deuteriumProps()));
    public static final Supplier<FlowingFluid> DEUTERIUM_FLOWING = FLUIDS.register("flowing_deuterium",
            () -> new BaseFlowingFluid.Flowing(deuteriumProps()));

    private static BaseFlowingFluid.Properties deuteriumProps() {
        return new BaseFlowingFluid.Properties(DEUTERIUM_TYPE, DEUTERIUM_SOURCE, DEUTERIUM_FLOWING)
                .bucket(ModItems.DEUTERIUM_BUCKET);
    }

    // 8. Tritium Gas (#c:tritium — bred from Lithium Target Rods in RBMK!)
    public static final DeferredHolder<FluidType, FluidType> TRITIUM_TYPE = FLUID_TYPES.register("tritium",
            () -> new FluidType(FluidType.Properties.create().density(-580).viscosity(200).temperature(300).lightLevel(4)));
    public static final Supplier<FlowingFluid> TRITIUM_SOURCE = FLUIDS.register("tritium",
            () -> new BaseFlowingFluid.Source(tritiumProps()));
    public static final Supplier<FlowingFluid> TRITIUM_FLOWING = FLUIDS.register("flowing_tritium",
            () -> new BaseFlowingFluid.Flowing(tritiumProps()));

    private static BaseFlowingFluid.Properties tritiumProps() {
        return new BaseFlowingFluid.Properties(TRITIUM_TYPE, TRITIUM_SOURCE, TRITIUM_FLOWING)
                .bucket(ModItems.TRITIUM_BUCKET);
    }

    // 9. Helium-3 Gas (#c:helium_3 — aneutronic endgame Tokamak fuel!)
    public static final DeferredHolder<FluidType, FluidType> HELIUM_3_TYPE = FLUID_TYPES.register("helium_3",
            () -> new FluidType(FluidType.Properties.create().density(-700).viscosity(180).temperature(300).lightLevel(3)));
    public static final Supplier<FlowingFluid> HELIUM_3_SOURCE = FLUIDS.register("helium_3",
            () -> new BaseFlowingFluid.Source(helium3Props()));
    public static final Supplier<FlowingFluid> HELIUM_3_FLOWING = FLUIDS.register("flowing_helium_3",
            () -> new BaseFlowingFluid.Flowing(helium3Props()));

    private static BaseFlowingFluid.Properties helium3Props() {
        return new BaseFlowingFluid.Properties(HELIUM_3_TYPE, HELIUM_3_SOURCE, HELIUM_3_FLOWING)
                .bucket(ModItems.HELIUM_3_BUCKET);
    }

    // 10. Fusion Plasma (150 MK star-core plasma)
    public static final DeferredHolder<FluidType, FluidType> PLASMA_TYPE = FLUID_TYPES.register("fusion_plasma",
            () -> new FluidType(FluidType.Properties.create().density(-1000).viscosity(100).temperature(15000).lightLevel(15)));
    public static final Supplier<FlowingFluid> PLASMA_SOURCE = FLUIDS.register("fusion_plasma",
            () -> new BaseFlowingFluid.Source(plasmaProps()));
    public static final Supplier<FlowingFluid> PLASMA_FLOWING = FLUIDS.register("flowing_fusion_plasma",
            () -> new BaseFlowingFluid.Flowing(plasmaProps()));

    private static BaseFlowingFluid.Properties plasmaProps() {
        return new BaseFlowingFluid.Properties(PLASMA_TYPE, PLASMA_SOURCE, PLASMA_FLOWING)
                .bucket(ModItems.FUSION_PLASMA_BUCKET);
    }

    private ModFluids() {}
}
