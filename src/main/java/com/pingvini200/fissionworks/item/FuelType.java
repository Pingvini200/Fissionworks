package com.pingvini200.fissionworks.item;

import com.pingvini200.fissionworks.registry.ModItems;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

/**
 * Defines HBM/GTNH-inspired nuclear fuel physics for RBMK Fuel Rods.
 */
public enum FuelType {
    LEU_235("leu_235", 1.0f, 12.0f, 1.0f, 1.0f, 0.25f, 1100.0f, 18000, 0.8f, false, () -> ModItems.SPENT_FUEL_ROD_LEU.get()),
    MEU_235("meu_235", 1.8f, 22.0f, 1.45f, 1.25f, 0.40f, 1250.0f, 22000, 1.6f, false, () -> ModItems.SPENT_FUEL_ROD_MEU.get()),
    HEU_235("heu_235", 3.2f, 38.0f, 2.2f, 1.75f, 0.65f, 1400.0f, 26000, 3.8f, true, () -> ModItems.SPENT_FUEL_ROD_HEU.get()),
    MOX("mox",         2.1f, 28.0f, 1.65f, 1.55f, 0.50f, 1380.0f, 28000, 5.5f, true, () -> ModItems.SPENT_FUEL_ROD_MOX.get()),
    TH_232("th_232",   0.35f, 14.0f, 1.15f, 0.90f, 0.15f, 1350.0f, 32000, 0.6f, false, () -> ModItems.SPENT_FUEL_ROD_TH.get()),
    PU_239("pu_239",   4.0f, 46.0f, 2.55f, 2.15f, 0.75f, 1450.0f, 24000, 8.5f, true, () -> ModItems.SPENT_FUEL_ROD_PU.get()),
    /** Non-fissile Lithium-6 target rod: absorbs RBMK neutrons to breed Tritium Capsules for Tokamak Fusion! */
    LITHIUM_TARGET("lithium_target", 0.0f, 0.0f, 1.30f, 0.15f, 0.0f, 1400.0f, 8000, 0.1f, false, () -> ModItems.TRITIUM_CAPSULE.get());

    public final String id;
    /** Baseline self-igniting neutron flux produced even without external neutrons. */
    public final float selfFlux;
    /** Base neutron flux emitted per tick at nominal reactivity. */
    public final float fluxYield;
    /** Thermal neutron sensitivity multiplier (boosted by Graphite Moderators). */
    public final float thermalSensitivity;
    /** Heat generated per unit effective flux (°C per tick before transfer). */
    public final float heatPerFlux;
    /** Xenon-135 generation rate (poisons reactivity if reactor power drops sharply). */
    public final float xenonRate;
    /** Melting point of this fuel rod's core (°C). */
    public final float meltingPoint;
    /** Total operational lifetime in flux-ticks before full depletion. */
    public final int lifetimeTicks;
    /** Passive item radioactivity in RAD/s when unshielded. */
    public final float itemRadiation;
    /** Whether reactivity climbs sharply with temperature (positive void/temp coefficient). */
    public final boolean highTempBoost;
    private final Supplier<Item> spentSupplier;

    FuelType(String id, float selfFlux, float fluxYield, float thermalSensitivity, float heatPerFlux,
             float xenonRate, float meltingPoint, int lifetimeTicks, float itemRadiation,
             boolean highTempBoost, Supplier<Item> spentSupplier) {
        this.id = id;
        this.selfFlux = selfFlux;
        this.fluxYield = fluxYield;
        this.thermalSensitivity = thermalSensitivity;
        this.heatPerFlux = heatPerFlux;
        this.xenonRate = xenonRate;
        this.meltingPoint = meltingPoint;
        this.lifetimeTicks = lifetimeTicks;
        this.itemRadiation = itemRadiation;
        this.highTempBoost = highTempBoost;
        this.spentSupplier = spentSupplier;
    }

    public Item getSpentItem() {
        return spentSupplier.get();
    }
}
