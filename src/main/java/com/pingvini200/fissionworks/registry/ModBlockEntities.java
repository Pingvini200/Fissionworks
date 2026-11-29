package com.pingvini200.fissionworks.registry;

import com.pingvini200.fissionworks.Fissionworks;
import com.pingvini200.fissionworks.machine.*;
import com.pingvini200.fissionworks.rbmk.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Fissionworks.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKFuelRodBlockEntity>> RBMK_FUEL_ROD =
            BLOCK_ENTITIES.register("rbmk_fuel_rod", () ->
                    BlockEntityType.Builder.of(RBMKFuelRodBlockEntity::new, ModBlocks.RBMK_FUEL_ROD.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKModeratorBlockEntity>> RBMK_MODERATOR =
            BLOCK_ENTITIES.register("rbmk_moderator", () ->
                    BlockEntityType.Builder.of(RBMKModeratorBlockEntity::new, ModBlocks.RBMK_MODERATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKControlRodBlockEntity>> RBMK_CONTROL_ROD =
            BLOCK_ENTITIES.register("rbmk_control_rod", () ->
                    BlockEntityType.Builder.of(RBMKControlRodBlockEntity::new, ModBlocks.RBMK_CONTROL_ROD.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKReflectorBlockEntity>> RBMK_REFLECTOR =
            BLOCK_ENTITIES.register("rbmk_reflector", () ->
                    BlockEntityType.Builder.of(RBMKReflectorBlockEntity::new, ModBlocks.RBMK_REFLECTOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKBoilerBlockEntity>> RBMK_BOILER =
            BLOCK_ENTITIES.register("rbmk_boiler", () ->
                    BlockEntityType.Builder.of(RBMKBoilerBlockEntity::new, ModBlocks.RBMK_BOILER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKAbsorberBlockEntity>> RBMK_ABSORBER =
            BLOCK_ENTITIES.register("rbmk_absorber", () ->
                    BlockEntityType.Builder.of(RBMKAbsorberBlockEntity::new, ModBlocks.RBMK_ABSORBER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKOutgasserBlockEntity>> RBMK_OUTGASSER =
            BLOCK_ENTITIES.register("rbmk_outgasser", () ->
                    BlockEntityType.Builder.of(RBMKOutgasserBlockEntity::new, ModBlocks.RBMK_OUTGASSER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKCoolerBlockEntity>> RBMK_COOLER =
            BLOCK_ENTITIES.register("rbmk_cooler", () ->
                    BlockEntityType.Builder.of(RBMKCoolerBlockEntity::new, ModBlocks.RBMK_COOLER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKAutoControlRodBlockEntity>> RBMK_CONTROL_ROD_AUTO =
            BLOCK_ENTITIES.register("rbmk_control_rod_auto", () ->
                    BlockEntityType.Builder.of(RBMKAutoControlRodBlockEntity::new, ModBlocks.RBMK_CONTROL_ROD_AUTO.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKConsoleBlockEntity>> RBMK_CONSOLE =
            BLOCK_ENTITIES.register("rbmk_console", () ->
                    BlockEntityType.Builder.of(RBMKConsoleBlockEntity::new, ModBlocks.RBMK_CONSOLE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChemicalConverterBlockEntity>> CHEMICAL_CONVERTER =
            BLOCK_ENTITIES.register("chemical_converter", () ->
                    BlockEntityType.Builder.of(ChemicalConverterBlockEntity::new, ModBlocks.CHEMICAL_CONVERTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasCentrifugeBlockEntity>> GAS_CENTRIFUGE =
            BLOCK_ENTITIES.register("gas_centrifuge", () ->
                    BlockEntityType.Builder.of(GasCentrifugeBlockEntity::new, ModBlocks.GAS_CENTRIFUGE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuelAssemblerBlockEntity>> FUEL_ASSEMBLER =
            BLOCK_ENTITIES.register("fuel_assembler", () ->
                    BlockEntityType.Builder.of(FuelAssemblerBlockEntity::new, ModBlocks.FUEL_ASSEMBLER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamTurbineBlockEntity>> STEAM_TURBINE =
            BLOCK_ENTITIES.register("steam_turbine", () ->
                    BlockEntityType.Builder.of(SteamTurbineBlockEntity::new, ModBlocks.STEAM_TURBINE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolingTowerBlockEntity>> COOLING_TOWER =
            BLOCK_ENTITIES.register("cooling_tower", () ->
                    BlockEntityType.Builder.of(CoolingTowerBlockEntity::new, ModBlocks.COOLING_TOWER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DecontaminatorBlockEntity>> DECONTAMINATOR =
            BLOCK_ENTITIES.register("decontaminator", () ->
                    BlockEntityType.Builder.of(DecontaminatorBlockEntity::new, ModBlocks.DECONTAMINATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShieldedStorageBlockEntity>> SHIELDED_STORAGE =
            BLOCK_ENTITIES.register("shielded_storage", () ->
                    BlockEntityType.Builder.of(ShieldedStorageBlockEntity::new,
                            ModBlocks.WASTE_CASK.get(), ModBlocks.LEAD_CRATE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TokamakCoreBlockEntity>> TOKAMAK_CORE =
            BLOCK_ENTITIES.register("tokamak_core", () ->
                    BlockEntityType.Builder.of(TokamakCoreBlockEntity::new, ModBlocks.TOKAMAK_CORE.get()).build(null));

    private ModBlockEntities() {}
}
