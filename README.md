<div align="center">

![Fissionworks Banner](docs/banner.jpg)

# ☢️ Fissionworks

**Hardcore Modular Nuclear Engineering for Minecraft 1.21.1 (NeoForge)**  
*Inspired by HBM's Nuclear Tech Mod & GregTech: New Horizons*

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-52A535?style=for-the-badge&logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![NeoForge](https://img.shields.io/badge/NeoForge-21.1+-D97706?style=for-the-badge)](https://neoforged.net/)
[![Java](https://img.shields.io/badge/Java-21-007396?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![GregTech Compat](https://img.shields.io/badge/GregTech_CEu-Hybrid_Compat-2563EB?style=for-the-badge)](https://github.com/GregTechCEu/GregTech-Modern)
[![License: LGPL v2.1](https://img.shields.io/badge/License-LGPL_2.1-blue?style=for-the-badge)](LICENSE)
[![Build](https://github.com/Pingvini200/Fissionworks/actions/workflows/build.yml/badge.svg)](https://github.com/Pingvini200/Fissionworks/actions/workflows/build.yml)

[Overview](#-overview) • [RBMK Physics](#-rbmk-modular-reactor) • [Fuel Cycle](#-nuclear-fuel-cycle) • [Radiation](#-radiation--safety) • [Build](#-building-from-source) • [Roadmap](#-roadmap)

</div>

---

## ⚡ Overview

**Fissionworks** brings industrial-grade nuclear physics to **Minecraft 1.21.1 (NeoForge)** — combining the tactile, dangerous reactor engineering of **HBM's Nuclear Tech Mod** with the authentic chemical & isotopic fuel-processing depth of **GregTech: New Horizons**.

- **Modular RBMK Reactors:** Build custom open-grid cores from Fuel Rod channels, Graphite Moderators, Control Rods, Neutron Reflectors, Steam Boilers, and Boron Absorbers — complete with directional neutron flux, Xe-135 xenon poisoning, an interactive Control Console with **AZ-5 (SCRAM)**, and catastrophic meltdowns producing glowing **Corium**.
- **Complete Nuclear Fuel Cycle:** Mine Uraninite, Thorium, Fluorite, and Zircon → convert Yellowcake to `UF6` → enrich through cascading Gas Centrifuges (`LEU-235`, `MEU-235`, `HEU-235`, `DU-238`) → assemble fuel rods (`LEU`, `MEU`, `HEU`, `MOX`, `Th-232/U-233 Breeder`, `Pu-239`) → reprocess spent fuel via **PUREX** and store high-level waste in lead-lined casks.
- **Closed-Loop Steam Power:** High-Pressure & Superheated Steam (`#c:steam`) drives Industrial Steam Turbines for Forge Energy (FE) and exhausts into Hyperbolic Cooling Towers to reclaim distilled water.
- **Chunk & Item Radiation:** Per-item `RAD/s` radioactivity, persistent chunk contamination, Geiger Counter audio/diagnostics, standard & heavy lead-lined Hazmat Suits, RadAway, Iodine Pills, and Decontaminators.
- **Standalone & Hybrid GregTech CEu Compat:** 100% playable standalone, while natively integrating with **GregTech CEu Modern** via unified `#c:*` material/fluid/steam tags (`#c:steam`, `#c:ingots/*`, `#c:dusts/*`) and power conversion compatibility.
- **Full Localization:** Ships with complete **English (`en_us`)** and **Russian (`ru_ru`)** translations.

---

## ⚛️ RBMK Modular Reactor

Design any core layout (3×3, 5×5, 7×7, cross-core, breeder ring) by placing RBMK columns side by side. Columns conduct heat to neighbors and emit fast/thermal neutron flux along all 4 cardinal axes (range up to 4 blocks).

| Column | Block ID | Role in Core |
| :--- | :--- | :--- |
| **Fuel Rod Channel** | `fissionworks:rbmk_fuel_rod` | Houses fuel rods, generates fast neutrons & heat, tracks depletion & Xe-135 poisoning. Melts down above **1500 °C** into glowing **Corium**. |
| **Graphite Moderator** | `fissionworks:rbmk_moderator` | Thermalizes passing fast neutrons, dramatically boosting U-235 / Pu-239 fission reactivity. |
| **Control Rod** | `fissionworks:rbmk_control_rod` | Adjustable **0%–100%** insertion (GUI, Console, or Redstone) to absorb neutron flux and trigger **AZ-5 SCRAM**. |
| **Neutron Reflector** | `fissionworks:rbmk_reflector` | Tungsten-Carbide / Beryllium column that reflects escaping neutrons back into the core. |
| **Steam Boiler Channel** | `fissionworks:rbmk_boiler` | Pulls heat from adjacent columns, boils water into **High-Pressure** & **Superheated Steam** (`#c:steam`). |
| **Boron Absorber** | `fissionworks:rbmk_absorber` | Safely absorbs stray peripheral neutron flux along core edges. |
| **RBMK Control Console** | `fissionworks:rbmk_console` | Links to the reactor grid for a live 2D heatmap, flux monitor, batch rod control, and **AZ-5 Emergency SCRAM**. |

---

## ⚗️ Nuclear Fuel Cycle

```mermaid
flowchart LR
    Ore["Uraninite / Thorium / Fluorite / Zircon"] --> Chem["Chemical Converter<br/>Yellowcake -> UF6"]
    Chem --> Cent["Cascading Gas Centrifuges<br/>LEU / MEU / HEU / DU-238"]
    Cent --> Fab["Fuel Rod Assembler<br/>Zircaloy Cladding + Pellets"]
    Fab --> RBMK["Modular RBMK Core<br/>Neutron Flux & Heat"]
    RBMK -->|Spent Fuel Rods| Purex["PUREX Reprocessing<br/>Pu-239 / U-233 / Np-237 / Am-241"]
    Purex -->|MOX & Breeder Fuel| Fab
    Purex -->|High-Level Waste| Cask["Lead-Lined Waste Cask"]
    RBMK -->|HP / Superheated Steam| Turb["Industrial Steam Turbine<br/>FE / GTCEu #c:steam"]
    Turb -->|Exhaust Steam| Cool["Hyperbolic Cooling Tower"]
    Cool -->|Distilled Water| RBMK
```

---

## ☢️ Radiation & Safety

| Threat / Tool | Mechanic |
| :--- | :--- |
| **Item Radioactivity** | Isotopes, spent rods, waste, and corium display `RAD/s` tooltips and irradiate players unless shielded inside a **Lead-Lined Storage Crate**. |
| **Chunk Radiation** | Persists per chunk, leaks from unshielded waste/meltdowns, spreads gradually to neighboring chunks, and decays slowly over time. |
| **Geiger Counter** | Emits realistic clicking audio scaled to ambient `RAD/s`; right-click for exact chunk, inventory, dose, and shielding diagnostics. |
| **Hazmat Protection** | Standard **Hazmat Suit** (~92% reduction) & **Heavy Lead-Lined Hazmat Suit** (~99.5% reduction). |
| **Medical & Cleanup** | **RadAway** & **Iodine Pills** treat radiation sickness; the **Decontaminator** actively scrubs ambient chunk radiation. |

---

## 🛠️ Building from Source

Requires **Java 21** (JDK 21).

```bash
git clone https://github.com/Pingvini200/Fissionworks.git
cd Fissionworks
./gradlew build
```

Compiled `.jar` output will be generated in `build/libs/`.

---

## 🗺️ Roadmap

- [x] Repository setup, architecture & CI workflow
- [x] **v0.1.0:** Core ores/isotopes, modular RBMK reactor + AZ-5 Console, UF6/Centrifuge/PUREX fuel cycle, Steam Turbine & Cooling Tower, Chunk/Item Radiation + Geiger/Hazmat, EN + RU localization
- [x] **v0.2.0:** Native JEI integration (4 custom categories), interactive 5-chapter EN/RU Nuclear Engineer's Handbook, 3D RBMK/machine models with glowing Cherenkov cores & moving control rod pistons, RBMK Lithium-6 Tritium breeding & 5×5 **Tokamak Fusion Reactor** (D-T & aneutronic D-He3 plasma)
- [ ] **v0.3.0:** Dedicated GregTech CEu multiblock hatches, high-tier particle accelerators & custom sound effects

---

## 📄 License

**Fissionworks** is licensed under the **GNU Lesser General Public License v2.1** — see [LICENSE](LICENSE) for details.
