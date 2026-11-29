package com.pingvini200.fissionworks.registry;

import com.pingvini200.fissionworks.Fissionworks;
import com.pingvini200.fissionworks.block.CoriumBlock;
import com.pingvini200.fissionworks.machine.*;
import com.pingvini200.fissionworks.rbmk.*;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Fissionworks.MOD_ID);

    private static BlockBehaviour.Properties oreProps(float hardness) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(hardness, 6.0f)
                .requiresCorrectToolForDrops()
                .sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties deepslateOreProps(float hardness) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.DEEPSLATE)
                .strength(hardness + 1.5f, 6.0f)
                .requiresCorrectToolForDrops()
                .sound(SoundType.DEEPSLATE);
    }

    private static BlockBehaviour.Properties metalProps(float hardness) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(hardness, 12.0f)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL);
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> supplier) {
        DeferredBlock<T> block = BLOCKS.register(name, supplier);
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    // === ORES (Stone + Deepslate) ===
    public static final DeferredBlock<Block> URANINITE_ORE = registerBlock("uraninite_ore",
            () -> new DropExperienceBlock(UniformInt.of(3, 6), oreProps(4.0f)));
    public static final DeferredBlock<Block> DEEPSLATE_URANINITE_ORE = registerBlock("deepslate_uraninite_ore",
            () -> new DropExperienceBlock(UniformInt.of(3, 6), deepslateOreProps(4.5f)));
    public static final DeferredBlock<Block> THORIUM_ORE = registerBlock("thorium_ore",
            () -> new DropExperienceBlock(UniformInt.of(2, 5), oreProps(3.5f)));
    public static final DeferredBlock<Block> DEEPSLATE_THORIUM_ORE = registerBlock("deepslate_thorium_ore",
            () -> new DropExperienceBlock(UniformInt.of(2, 5), deepslateOreProps(4.0f)));
    public static final DeferredBlock<Block> FLUORITE_ORE = registerBlock("fluorite_ore",
            () -> new DropExperienceBlock(UniformInt.of(2, 4), oreProps(3.0f)));
    public static final DeferredBlock<Block> DEEPSLATE_FLUORITE_ORE = registerBlock("deepslate_fluorite_ore",
            () -> new DropExperienceBlock(UniformInt.of(2, 4), deepslateOreProps(3.5f)));
    public static final DeferredBlock<Block> ZIRCON_ORE = registerBlock("zircon_ore",
            () -> new DropExperienceBlock(UniformInt.of(2, 5), oreProps(3.5f)));
    public static final DeferredBlock<Block> DEEPSLATE_ZIRCON_ORE = registerBlock("deepslate_zircon_ore",
            () -> new DropExperienceBlock(UniformInt.of(2, 5), deepslateOreProps(4.0f)));
    public static final DeferredBlock<Block> LEAD_ORE = registerBlock("lead_ore",
            () -> new Block(oreProps(3.0f)));
    public static final DeferredBlock<Block> DEEPSLATE_LEAD_ORE = registerBlock("deepslate_lead_ore",
            () -> new Block(deepslateOreProps(3.5f)));
    public static final DeferredBlock<Block> BORON_ORE = registerBlock("boron_ore",
            () -> new DropExperienceBlock(UniformInt.of(2, 4), oreProps(3.2f)));
    public static final DeferredBlock<Block> DEEPSLATE_BORON_ORE = registerBlock("deepslate_boron_ore",
            () -> new DropExperienceBlock(UniformInt.of(2, 4), deepslateOreProps(3.8f)));

    // === STORAGE & STRUCTURAL BLOCKS ===
    public static final DeferredBlock<Block> LEAD_BLOCK = registerBlock("lead_block", () -> new Block(metalProps(5.0f)));
    public static final DeferredBlock<Block> ZIRCALOY_BLOCK = registerBlock("zircaloy_block", () -> new Block(metalProps(6.0f)));
    public static final DeferredBlock<Block> NUCLEAR_GRAPHITE_BLOCK = registerBlock("nuclear_graphite_block", () -> new Block(metalProps(4.0f)));
    public static final DeferredBlock<Block> DEPLETED_URANIUM_BLOCK = registerBlock("depleted_uranium_block", () -> new Block(metalProps(9.0f).explosionResistance(45.0f)));
    public static final DeferredBlock<Block> RADIATION_SHIELD_CONCRETE = registerBlock("radiation_shield_concrete",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(8.0f, 60.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final DeferredBlock<Block> CORIUM_BLOCK = registerBlock("corium_block",
            () -> new CoriumBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(12.0f, 30.0f)
                    .requiresCorrectToolForDrops().lightLevel(s -> 13).sound(SoundType.NETHERITE_BLOCK)));

    // === MODULAR RBMK REACTOR COLUMNS ===
    public static final DeferredBlock<RBMKFuelRodBlock> RBMK_FUEL_ROD = registerBlock("rbmk_fuel_rod",
            () -> new RBMKFuelRodBlock(metalProps(6.5f).noOcclusion().lightLevel(s -> s.getValue(RBMKFuelRodBlock.ACTIVE) ? 12 : 0)));
    public static final DeferredBlock<RBMKColumnBlock> RBMK_MODERATOR = registerBlock("rbmk_moderator",
            () -> new RBMKColumnBlock(metalProps(5.5f).noOcclusion(), RBMKModeratorBlockEntity::new, ModBlockEntities.RBMK_MODERATOR, "tooltip.fissionworks.rbmk_moderator"));
    public static final DeferredBlock<RBMKControlRodBlock> RBMK_CONTROL_ROD = registerBlock("rbmk_control_rod",
            () -> new RBMKControlRodBlock(metalProps(6.5f).noOcclusion()));
    public static final DeferredBlock<RBMKColumnBlock> RBMK_REFLECTOR = registerBlock("rbmk_reflector",
            () -> new RBMKColumnBlock(metalProps(7.0f).noOcclusion(), RBMKReflectorBlockEntity::new, ModBlockEntities.RBMK_REFLECTOR, "tooltip.fissionworks.rbmk_reflector"));
    public static final DeferredBlock<RBMKBoilerBlock> RBMK_BOILER = registerBlock("rbmk_boiler",
            () -> new RBMKBoilerBlock(metalProps(6.0f).noOcclusion()));
    public static final DeferredBlock<RBMKColumnBlock> RBMK_ABSORBER = registerBlock("rbmk_absorber",
            () -> new RBMKColumnBlock(metalProps(6.0f).noOcclusion(), RBMKAbsorberBlockEntity::new, ModBlockEntities.RBMK_ABSORBER, "tooltip.fissionworks.rbmk_absorber"));
    public static final DeferredBlock<RBMKOutgasserBlock> RBMK_OUTGASSER = registerBlock("rbmk_outgasser",
            () -> new RBMKOutgasserBlock(metalProps(6.5f).noOcclusion()));
    public static final DeferredBlock<RBMKCoolerBlock> RBMK_COOLER = registerBlock("rbmk_cooler",
            () -> new RBMKCoolerBlock(metalProps(6.0f).noOcclusion()));
    public static final DeferredBlock<RBMKAutoControlRodBlock> RBMK_CONTROL_ROD_AUTO = registerBlock("rbmk_control_rod_auto",
            () -> new RBMKAutoControlRodBlock(metalProps(6.5f).noOcclusion()));
    public static final DeferredBlock<RBMKConsoleBlock> RBMK_CONSOLE = registerBlock("rbmk_console",
            () -> new RBMKConsoleBlock(metalProps(5.0f).noOcclusion().lightLevel(s -> 7)));

    // === FUEL CYCLE & STEAM POWER MACHINES ===
    public static final DeferredBlock<NuclearMachineBlock<ChemicalConverterBlockEntity>> CHEMICAL_CONVERTER =
            registerBlock("chemical_converter", () -> new NuclearMachineBlock<>(
                    metalProps(5.5f).noOcclusion(), ChemicalConverterBlockEntity::new, ModBlockEntities.CHEMICAL_CONVERTER,
                    (sl, be) -> be.tickServer(sl), ChemicalConverterBlockEntity::getItems, "tooltip.fissionworks.chemical_converter"));

    public static final DeferredBlock<NuclearMachineBlock<GasCentrifugeBlockEntity>> GAS_CENTRIFUGE =
            registerBlock("gas_centrifuge", () -> new NuclearMachineBlock<>(
                    metalProps(5.5f).noOcclusion(), GasCentrifugeBlockEntity::new, ModBlockEntities.GAS_CENTRIFUGE,
                    (sl, be) -> be.tickServer(sl), GasCentrifugeBlockEntity::getItems, "tooltip.fissionworks.gas_centrifuge"));

    public static final DeferredBlock<NuclearMachineBlock<FuelAssemblerBlockEntity>> FUEL_ASSEMBLER =
            registerBlock("fuel_assembler", () -> new NuclearMachineBlock<>(
                    metalProps(5.5f).noOcclusion(), FuelAssemblerBlockEntity::new, ModBlockEntities.FUEL_ASSEMBLER,
                    (sl, be) -> be.tickServer(sl), FuelAssemblerBlockEntity::getItems, "tooltip.fissionworks.fuel_assembler"));

    public static final DeferredBlock<NuclearMachineBlock<SteamTurbineBlockEntity>> STEAM_TURBINE =
            registerBlock("steam_turbine", () -> new NuclearMachineBlock<>(
                    metalProps(6.5f).noOcclusion(), SteamTurbineBlockEntity::new, ModBlockEntities.STEAM_TURBINE,
                    (sl, be) -> be.tickServer(sl), null, "tooltip.fissionworks.steam_turbine"));

    public static final DeferredBlock<NuclearMachineBlock<CoolingTowerBlockEntity>> COOLING_TOWER =
            registerBlock("cooling_tower", () -> new NuclearMachineBlock<>(
                    metalProps(5.5f).noOcclusion(), CoolingTowerBlockEntity::new, ModBlockEntities.COOLING_TOWER,
                    (sl, be) -> be.tickServer(sl), null, "tooltip.fissionworks.cooling_tower"));

    public static final DeferredBlock<NuclearMachineBlock<DecontaminatorBlockEntity>> DECONTAMINATOR =
            registerBlock("decontaminator", () -> new NuclearMachineBlock<>(
                    metalProps(5.0f).noOcclusion().lightLevel(s -> 4), DecontaminatorBlockEntity::new, ModBlockEntities.DECONTAMINATOR,
                    (sl, be) -> be.tickServer(sl), null, "tooltip.fissionworks.decontaminator"));

    public static final DeferredBlock<ShieldedStorageBlock> WASTE_CASK = registerBlock("waste_cask",
            () -> new ShieldedStorageBlock(metalProps(7.0f).noOcclusion().explosionResistance(40.0f), "tooltip.fissionworks.waste_cask"));
    public static final DeferredBlock<ShieldedStorageBlock> LEAD_CRATE = registerBlock("lead_crate",
            () -> new ShieldedStorageBlock(metalProps(6.0f).explosionResistance(30.0f), "tooltip.fissionworks.lead_crate"));

    // === TIER 2 ENDGAME: TOKAMAK FUSION REACTOR ===
    public static final DeferredBlock<Block> FUSION_CASING = registerBlock("fusion_casing",
            () -> new Block(metalProps(9.0f).explosionResistance(50.0f)));
    public static final DeferredBlock<Block> FUSION_MAGNET = registerBlock("fusion_magnet",
            () -> new Block(metalProps(9.5f).noOcclusion().explosionResistance(55.0f).lightLevel(s -> 6)));
    public static final DeferredBlock<NuclearMachineBlock<TokamakCoreBlockEntity>> TOKAMAK_CORE =
            registerBlock("tokamak_core", () -> new NuclearMachineBlock<>(
                    metalProps(10.0f).noOcclusion().explosionResistance(60.0f).lightLevel(s -> 12),
                    TokamakCoreBlockEntity::new, ModBlockEntities.TOKAMAK_CORE,
                    (sl, be) -> be.tickServer(sl), TokamakCoreBlockEntity::getItems,
                    "tooltip.fissionworks.tokamak_core"));

    private ModBlocks() {}
}
