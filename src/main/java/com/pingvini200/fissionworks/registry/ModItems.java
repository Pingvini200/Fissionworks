package com.pingvini200.fissionworks.registry;

import com.pingvini200.fissionworks.Fissionworks;
import com.pingvini200.fissionworks.item.*;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Fissionworks.MOD_ID);

    private static DeferredItem<Item> simple(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    // === RAW ORES & GEMS ===
    public static final DeferredItem<Item> RAW_URANINITE = simple("raw_uraninite");
    public static final DeferredItem<Item> RAW_THORIUM = simple("raw_thorium");
    public static final DeferredItem<Item> RAW_LEAD = simple("raw_lead");
    public static final DeferredItem<Item> RAW_ZIRCON = simple("raw_zircon");
    public static final DeferredItem<Item> RAW_BORON = simple("raw_boron");
    public static final DeferredItem<Item> FLUORITE_GEM = simple("fluorite_gem");

    // === METALS, ALLOYS & STRUCTURAL PARTS ===
    public static final DeferredItem<Item> LEAD_INGOT = simple("lead_ingot");
    public static final DeferredItem<Item> LEAD_PLATE = simple("lead_plate");
    public static final DeferredItem<Item> ZIRCALOY_INGOT = simple("zircaloy_ingot");
    public static final DeferredItem<Item> ZIRCALOY_PLATE = simple("zircaloy_plate");
    public static final DeferredItem<Item> NUCLEAR_GRAPHITE_INGOT = simple("nuclear_graphite_ingot");
    public static final DeferredItem<Item> BORON_INGOT = simple("boron_ingot");
    public static final DeferredItem<Item> BERYLLIUM_INGOT = simple("beryllium_ingot");
    public static final DeferredItem<Item> EMPTY_FUEL_ROD = simple("empty_fuel_rod");

    // === NUCLEAR ISOTOPES & CHEMICAL INTERMEDIATES ===
    public static final DeferredItem<Item> YELLOWCAKE_DUST = simple("yellowcake_dust");
    public static final DeferredItem<Item> URANIUM_238_DUST = simple("uranium_238_dust");
    public static final DeferredItem<Item> URANIUM_235_DUST = simple("uranium_235_dust");
    public static final DeferredItem<Item> THORIUM_232_DUST = simple("thorium_232_dust");
    public static final DeferredItem<Item> URANIUM_233_DUST = simple("uranium_233_dust");
    public static final DeferredItem<Item> PLUTONIUM_239_DUST = simple("plutonium_239_dust");
    public static final DeferredItem<Item> NEPTUNIUM_237_DUST = simple("neptunium_237_dust");
    public static final DeferredItem<Item> AMERICIUM_241_DUST = simple("americium_241_dust");
    public static final DeferredItem<Item> POLONIUM_210_DUST = simple("polonium_210_dust");
    public static final DeferredItem<Item> NUCLEAR_WASTE = simple("nuclear_waste");
    public static final DeferredItem<Item> RBMK_LID = simple("rbmk_lid");
    public static final DeferredItem<Item> RBMK_GLASS_LID = simple("rbmk_glass_lid");

    // === FUEL PELLETS ===
    public static final DeferredItem<Item> LEU_235_PELLET = simple("leu_235_pellet");
    public static final DeferredItem<Item> MEU_235_PELLET = simple("meu_235_pellet");
    public static final DeferredItem<Item> HEU_235_PELLET = simple("heu_235_pellet");
    public static final DeferredItem<Item> MOX_PELLET = simple("mox_pellet");
    public static final DeferredItem<Item> TH_232_PELLET = simple("th_232_pellet");
    public static final DeferredItem<Item> PU_239_PELLET = simple("pu_239_pellet");

    // === FRESH RBMK FUEL RODS ===
    public static final DeferredItem<FuelRodItem> FUEL_ROD_LEU_235 = ITEMS.register("fuel_rod_leu_235",
            () -> new FuelRodItem(FuelType.LEU_235, new Item.Properties()));
    public static final DeferredItem<FuelRodItem> FUEL_ROD_MEU_235 = ITEMS.register("fuel_rod_meu_235",
            () -> new FuelRodItem(FuelType.MEU_235, new Item.Properties()));
    public static final DeferredItem<FuelRodItem> FUEL_ROD_HEU_235 = ITEMS.register("fuel_rod_heu_235",
            () -> new FuelRodItem(FuelType.HEU_235, new Item.Properties()));
    public static final DeferredItem<FuelRodItem> FUEL_ROD_MOX = ITEMS.register("fuel_rod_mox",
            () -> new FuelRodItem(FuelType.MOX, new Item.Properties()));
    public static final DeferredItem<FuelRodItem> FUEL_ROD_TH_232 = ITEMS.register("fuel_rod_th_232",
            () -> new FuelRodItem(FuelType.TH_232, new Item.Properties()));
    public static final DeferredItem<FuelRodItem> FUEL_ROD_PU_239 = ITEMS.register("fuel_rod_pu_239",
            () -> new FuelRodItem(FuelType.PU_239, new Item.Properties()));
    public static final DeferredItem<FuelRodItem> TARGET_ROD_LITHIUM = ITEMS.register("target_rod_lithium",
            () -> new FuelRodItem(FuelType.LITHIUM_TARGET, new Item.Properties()));

    // === SPENT FUEL RODS (FOR PUREX REPROCESSING) ===
    public static final DeferredItem<Item> SPENT_FUEL_ROD_LEU = ITEMS.register("spent_fuel_rod_leu", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> SPENT_FUEL_ROD_MEU = ITEMS.register("spent_fuel_rod_meu", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> SPENT_FUEL_ROD_HEU = ITEMS.register("spent_fuel_rod_heu", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> SPENT_FUEL_ROD_MOX = ITEMS.register("spent_fuel_rod_mox", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> SPENT_FUEL_ROD_TH = ITEMS.register("spent_fuel_rod_th", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> SPENT_FUEL_ROD_PU = ITEMS.register("spent_fuel_rod_pu", () -> new Item(new Item.Properties().stacksTo(1)));

    // === TOOLS & RADIATION MEDICAL ===
    public static final DeferredItem<ReactorWrenchItem> REACTOR_WRENCH = ITEMS.register("reactor_wrench",
            () -> new ReactorWrenchItem(new Item.Properties()));
    public static final DeferredItem<GeigerCounterItem> GEIGER_COUNTER = ITEMS.register("geiger_counter",
            () -> new GeigerCounterItem(new Item.Properties()));
    public static final DeferredItem<GeigerCounterItem> RADIATION_DOSIMETER = ITEMS.register("radiation_dosimeter",
            () -> new GeigerCounterItem(new Item.Properties()));
    public static final DeferredItem<RadiationMedicineItem> RADAWAY = ITEMS.register("radaway",
            () -> new RadiationMedicineItem(350.0f, false, new Item.Properties().stacksTo(16)));
    public static final DeferredItem<RadiationMedicineItem> IODINE_PILLS = ITEMS.register("iodine_pills",
            () -> new RadiationMedicineItem(120.0f, true, new Item.Properties().stacksTo(32)));

    // === HAZMAT & HEAVY LEAD-LINED ARMOR ===
    public static final DeferredItem<ArmorItem> HAZMAT_HELMET = ITEMS.register("hazmat_helmet",
            () -> new ArmorItem(ModArmorMaterials.HAZMAT, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(16))));
    public static final DeferredItem<ArmorItem> HAZMAT_CHESTPLATE = ITEMS.register("hazmat_chestplate",
            () -> new ArmorItem(ModArmorMaterials.HAZMAT, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(16))));
    public static final DeferredItem<ArmorItem> HAZMAT_LEGGINGS = ITEMS.register("hazmat_leggings",
            () -> new ArmorItem(ModArmorMaterials.HAZMAT, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(16))));
    public static final DeferredItem<ArmorItem> HAZMAT_BOOTS = ITEMS.register("hazmat_boots",
            () -> new ArmorItem(ModArmorMaterials.HAZMAT, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(16))));

    public static final DeferredItem<ArmorItem> LEAD_HAZMAT_HELMET = ITEMS.register("lead_hazmat_helmet",
            () -> new ArmorItem(ModArmorMaterials.LEAD_HAZMAT, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(32))));
    public static final DeferredItem<ArmorItem> LEAD_HAZMAT_CHESTPLATE = ITEMS.register("lead_hazmat_chestplate",
            () -> new ArmorItem(ModArmorMaterials.LEAD_HAZMAT, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(32))));
    public static final DeferredItem<ArmorItem> LEAD_HAZMAT_LEGGINGS = ITEMS.register("lead_hazmat_leggings",
            () -> new ArmorItem(ModArmorMaterials.LEAD_HAZMAT, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(32))));
    public static final DeferredItem<ArmorItem> LEAD_HAZMAT_BOOTS = ITEMS.register("lead_hazmat_boots",
            () -> new ArmorItem(ModArmorMaterials.LEAD_HAZMAT, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(32))));

    // === FLUID BUCKETS ===
    public static final DeferredItem<BucketItem> HYDROFLUORIC_ACID_BUCKET = ITEMS.register("hydrofluoric_acid_bucket",
            () -> new BucketItem(ModFluids.HF_SOURCE.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<BucketItem> UF6_GAS_BUCKET = ITEMS.register("uf6_gas_bucket",
            () -> new BucketItem(ModFluids.UF6_SOURCE.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<BucketItem> HP_STEAM_BUCKET = ITEMS.register("hp_steam_bucket",
            () -> new BucketItem(ModFluids.HP_STEAM_SOURCE.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<BucketItem> SUPERHEATED_STEAM_BUCKET = ITEMS.register("superheated_steam_bucket",
            () -> new BucketItem(ModFluids.SUPERHEATED_STEAM_SOURCE.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<BucketItem> EXHAUST_STEAM_BUCKET = ITEMS.register("exhaust_steam_bucket",
            () -> new BucketItem(ModFluids.EXHAUST_STEAM_SOURCE.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<BucketItem> MOLTEN_CORIUM_BUCKET = ITEMS.register("molten_corium_bucket",
            () -> new BucketItem(ModFluids.CORIUM_SOURCE.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    // === TOKAMAK FUSION & HANDBOOK (v0.2.0) ===
    public static final DeferredItem<Item> LITHIUM_DUST = simple("lithium_dust");
    public static final DeferredItem<Item> SUPERCONDUCTING_COIL = simple("superconducting_coil");
    public static final DeferredItem<Item> DEUTERIUM_CAPSULE = simple("deuterium_capsule");
    public static final DeferredItem<Item> TRITIUM_CAPSULE = simple("tritium_capsule");
    public static final DeferredItem<Item> HELIUM_3_CAPSULE = simple("helium_3_capsule");
    public static final DeferredItem<NuclearManualItem> NUCLEAR_MANUAL = ITEMS.register("nuclear_manual",
            () -> new NuclearManualItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<BucketItem> DEUTERIUM_BUCKET = ITEMS.register("deuterium_bucket",
            () -> new BucketItem(ModFluids.DEUTERIUM_SOURCE.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<BucketItem> TRITIUM_BUCKET = ITEMS.register("tritium_bucket",
            () -> new BucketItem(ModFluids.TRITIUM_SOURCE.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<BucketItem> HELIUM_3_BUCKET = ITEMS.register("helium_3_bucket",
            () -> new BucketItem(ModFluids.HELIUM_3_SOURCE.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<BucketItem> FUSION_PLASMA_BUCKET = ITEMS.register("fusion_plasma_bucket",
            () -> new BucketItem(ModFluids.PLASMA_SOURCE.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    private ModItems() {}
}
