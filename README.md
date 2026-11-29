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

[English](#-overview) • [Русский](#-о-моде-ru) • [RBMK Physics](#-rbmk-modular-reactor) • [Fuel Cycle](#-nuclear-fuel-cycle) • [Radiation](#-radiation--safety) • [Build](#-building-from-source)

</div>

---

## ⚡ Overview

**Fissionworks** brings industrial-grade nuclear physics to **Minecraft 1.21.1 (NeoForge)** — combining the tactile, dangerous reactor engineering of **HBM's Nuclear Tech Mod** with the authentic chemical & isotopic fuel-processing depth of **GregTech: New Horizons**.

- **Standalone & Hybrid:** 100% playable on its own (Forge Energy, Steam loop, ores, machines), while natively integrating with **GregTech CEu Modern** via unified `#c:*` material/fluid/steam tags (`#c:steam`, `#c:ingots/*`, `#c:dusts/*`) and power conversion compatibility.
- **No Magic Boxes:** Reactors are open, modular RBMK grids where column layout, graphite moderation, neutron reflection, control rod insertion, xenon poisoning, and cooling margins directly govern output — and meltdown risk.
- **Bilingual Out of the Box:** Full **English (`en_us`)** and **Russian (`ru_ru`)** localization.

---

## 🇷🇺 О моде (RU)

**Fissionworks** — это хардкорный ядерно-инженерный мод для **Minecraft 1.21.1 (NeoForge)** в духе **HBM's Nuclear Tech Mod** и **GregTech: New Horizons**, сосредоточенный исключительно на ядерных технологиях:

- **Модульный РБМК-реактор:** свободная геометрия активной зоны из колонн (топливные каналы, графитовые замедлители, стержни управления, отражатели, паровые бойлеры, борные поглотители), перенос нейтронного потока, ксеноновое отравление, пульт управления с красной кнопкой **АЗ-5 (SCRAM)** и риск расплавления с образованием **кориума**.
- **Полный топливный цикл:** добыча уранинита, тория, флюорита и циркона → жёлтый кек → `UF6` → каскады газовых центрифуг (`LEU-235`, `MEU-235`, `HEU-235`, `DU-238`) → сборка ТВЭЛов (`LEU`, `MEU`, `HEU`, `MOX`, `Th-232/U-233`, `Pu-239`) → **PUREX-переработка ОЯТ** и хранение отходов в свинцовых контейнерах.
- **Замкнутый паровой контур:** пар высокого давления и перегретый пар → промышленная паровая турбина → градирня для конденсации отработанного пара обратно в воду.
- **Радиация чанков и предметов:** индивидуальный фон `RAD/s` у изотопов и ОЯТ, постоянная радиация чанков, счётчик Гейгера, костюмы химзащиты (обычный и тяжёлый свинцовый), Антирад, йодид калия и деконтаминатор.
- **Гибридная совместимость с GregTech CEu Modern:** мод полностью автономен, но использует общие `#c:` теги материалов и пара (`#c:steam`), идеально вписываясь в сборки на базе GTCEu (включая *GregTech: Stellar Horizons*).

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
- [ ] **v0.1.0:** Core ores/isotopes, modular RBMK reactor + AZ-5 Console, UF6/Centrifuge/PUREX fuel cycle, Steam Turbine & Cooling Tower, Chunk/Item Radiation + Geiger/Hazmat, EN + RU localization
- [ ] **v0.2.0:** JEI / EMI custom recipe categories, Patchouli/GuideME engineering manual, advanced RBMK meltdowns & custom 3D models
- [ ] **v0.3.0:** Tokamak Fusion Reactor (D-T / He-3) & dedicated GregTech CEu multiblock hatches

---

## 📄 License

**Fissionworks** is licensed under the **GNU Lesser General Public License v2.1** — see [LICENSE](LICENSE) for details.
