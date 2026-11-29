package com.pingvini200.fissionworks.radiation;

import com.pingvini200.fissionworks.item.FuelRodItem;
import com.pingvini200.fissionworks.registry.ModArmorMaterials;
import com.pingvini200.fissionworks.registry.ModBlocks;
import com.pingvini200.fissionworks.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Maps items to their unshielded radioactivity in RAD/s and computes armor radiation resistance.
 */
public final class RadiationRegistry {
    private static final Map<Item, Float> ITEM_RAD = new HashMap<>();

    public static void registerDefaults() {
        ITEM_RAD.clear();

        // Raw ores & dusts
        register(ModItems.RAW_URANINITE.get(), 0.35f);
        register(ModItems.RAW_THORIUM.get(), 0.25f);
        register(ModItems.YELLOWCAKE_DUST.get(), 0.65f);
        register(ModItems.URANIUM_238_DUST.get(), 0.30f);
        register(ModItems.URANIUM_235_DUST.get(), 1.80f);
        register(ModItems.THORIUM_232_DUST.get(), 0.45f);
        register(ModItems.URANIUM_233_DUST.get(), 2.60f);
        register(ModItems.PLUTONIUM_239_DUST.get(), 7.50f);
        register(ModItems.NEPTUNIUM_237_DUST.get(), 4.20f);
        register(ModItems.AMERICIUM_241_DUST.get(), 9.00f);
        register(ModItems.POLONIUM_210_DUST.get(), 24.00f);
        register(ModItems.NUCLEAR_WASTE.get(), 16.00f);

        // Pellets
        register(ModItems.LEU_235_PELLET.get(), 0.90f);
        register(ModItems.MEU_235_PELLET.get(), 1.60f);
        register(ModItems.HEU_235_PELLET.get(), 3.20f);
        register(ModItems.MOX_PELLET.get(), 5.00f);
        register(ModItems.TH_232_PELLET.get(), 0.60f);
        register(ModItems.PU_239_PELLET.get(), 8.00f);

        // Spent Fuel Rods (extremely radioactive — require Hazmat + Lead Cask!)
        register(ModItems.SPENT_FUEL_ROD_LEU.get(), 12.0f);
        register(ModItems.SPENT_FUEL_ROD_MEU.get(), 18.0f);
        register(ModItems.SPENT_FUEL_ROD_HEU.get(), 28.0f);
        register(ModItems.SPENT_FUEL_ROD_MOX.get(), 34.0f);
        register(ModItems.SPENT_FUEL_ROD_TH.get(), 14.0f);
        register(ModItems.SPENT_FUEL_ROD_PU.get(), 42.0f);

        // Fluids & Corium
        register(ModItems.UF6_GAS_BUCKET.get(), 2.5f);
        register(ModItems.TRITIUM_CAPSULE.get(), 1.2f);
        register(ModItems.TRITIUM_BUCKET.get(), 1.5f);
        register(ModItems.MOLTEN_CORIUM_BUCKET.get(), 65.0f);
        register(ModBlocks.CORIUM_BLOCK.get().asItem(), 55.0f);
        register(ModBlocks.DEPLETED_URANIUM_BLOCK.get().asItem(), 1.2f);
    }

    public static void register(Item item, float radPerSecond) {
        ITEM_RAD.put(item, radPerSecond);
    }

    public static float getItemRadiation(ItemStack stack) {
        if (stack.isEmpty()) return 0.0f;
        Item item = stack.getItem();
        if (item instanceof FuelRodItem rod) {
            float base = rod.getFuelType().itemRadiation;
            float depletion = FuelRodItem.getDepletion(stack);
            // Partially depleted rods emit significantly more gamma radiation from fission products!
            return base * (1.0f + depletion * 8.0f);
        }
        return ITEM_RAD.getOrDefault(item, 0.0f);
    }

    /**
     * Returns fractional shielding in [0.0, 0.995].
     * Full Standard Hazmat = 92%, Full Lead-Lined Hazmat = 99.5%.
     */
    public static float getArmorProtection(Player player) {
        float total = 0.0f;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        float[] weights = {0.20f, 0.35f, 0.25f, 0.20f};
        for (int i = 0; i < slots.length; i++) {
            ItemStack piece = player.getItemBySlot(slots[i]);
            if (piece.getItem() instanceof ArmorItem armor) {
                if (armor.getMaterial().is(ModArmorMaterials.LEAD_HAZMAT)) {
                    total += weights[i] * 0.995f;
                } else if (armor.getMaterial().is(ModArmorMaterials.HAZMAT)) {
                    total += weights[i] * 0.92f;
                }
            }
        }
        return Math.min(0.995f, total);
    }

    private RadiationRegistry() {}
}
