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

    private ModFluids() {}
}
