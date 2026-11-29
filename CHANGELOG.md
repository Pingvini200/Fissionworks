# Changelog

All notable changes to **Fissionworks** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.5.0] - 2026-11-29 — The True HBM RBMK Edition

### Added
- **Multi-Block Stackable RBMK Columns (1–5 Blocks Tall):** Stack any identical RBMK column up to 5 blocks high — lower segments seamlessly transform into ribbed reactor shafts while the Master Column Head scales neutron yield, steam output, and thermal inertia up to **3.6×**!
- **Removable HBM Radiation Shield Lids & Lead-Glass Viewing Lids:** Right-click any RBMK column with `RBMK Radiation Shield Lid` (or `Lead Plate`) for 100% upward radiation shielding, or `RBMK Lead-Glass Viewing Lid` (or `Glass`) for 90% shielding with a transparent Cherenkov window (`Shift+RMB` to remove). Active open fuel channels leak gamma/neutron radiation upward!
- **3 Iconic HBM RBMK Specialized Columns:**
  - **RBMK Irradiation Outgasser (`rbmk_outgasser`):** Absorbs neighboring RBMK neutron flux to transmute `Lithium-6 → Tritium`, `U-238 → Pu-239`, `Th-232 → U-233`, `Lead → Polonium-210`, and `Graphite → Diamond` (with smart pipe automation + 5th JEI recipe category!)
  - **RBMK Active Cryo Cooler (`rbmk_cooler`):** Water-fed active heat exchanger stripping extreme heat from itself and adjacent columns for high-flux `HEU / MOX / Pu-239` cores
  - **RBMK Auto-Governor Control Rod (`rbmk_control_rod_auto`):** Automatically drives its boron rod between `0%` and `100%` to hold a chosen target temperature (`450 / 650 / 850 / 1050°C`) while still honoring Console **AZ-5 SCRAM**
- **Chernobyl Graphite-Tip AZ-5 Reactivity Spike:** Slamming AZ-5 on a hot (`>750°C`), Xenon-poisoned (`>30%`) fuel channel triggers a dangerous positive reactivity surge before shutdown
- **HBM Meltdown Crater & Exclusion Zone:** Meltdowns now scatter molten `Corium` slag blocks across the crater, send a towering smoke/lava plume, sound the emergency siren, and irradiate a 3×3 chunk Exclusion Zone
- **7×7 Full HBM RBMK 3D Hologram Blueprint:** One-click `7x7` button right inside the RBMK Console alongside the `5x5` starter blueprint, with full 9-column heatmap support (`236` EN/RU lang keys)

## [0.4.0] - 2026-11-29

### Added
- **Custom Nuclear Sound System (`ModSounds` + `sounds.json`):** Dynamic Geiger counter clicks, AZ-5 SCRAM alarm + rod slam, critical overheat meltdown siren (`>80%` melting point), Tokamak plasma ignition + magnetic hum, and Industrial Steam Turbine hum — all with full EN/RU accessibility subtitles and resourcepack `.ogg` override support
- **Full 32×32 HD Item Icon Overhaul:** Upgraded all **71 items** to crisp outlined 32×32 HD industrial pixel art (finned nuclear Fuel Rods & Spent Rods, analog Geiger Counter with probe wand, digital Dosimeter, forged Reactor Wrench, embossed gold Nuclear Engineer's Handbook, RadAway IV pouch, Potassium Iodide blister pack, Hazmat & Heavy Lead-Lined Hazmat Suits, Superconducting Coils, pressurized Gas Capsules, ceramic Fuel Pellets, Buckets, Ingots, Plates, Dusts, and Crystalline Raw Ores)
- **Live RBMK Steam Boiler GUI (`RBMKBoilerMenu`):** Right-click an RBMK Boiler (empty hand) to inspect live temperature, HP vs Superheated Steam mode, Water tank bar (`16,000 mB`), and Steam tank bar (`32,000 mB`) — while right-clicking with a Water Bucket still fills `+1,000 mB` directly
- **Smart RBMK Automation (`RBMKFuelRodBlockEntity.getAutomationHandler()`):** External hoppers, pipes, AE2 buses, and GregTech conveyors can automatically insert fresh Fuel Rods and extract **only Spent Fuel Rods or bred Tritium Capsules** (never pulling active burning rods out of the core!)
- **10-Node Advancement Progression Tree (`data/fissionworks/advancement/fissionworks/`):** Guided progression from *Nuclear Age* → *Safety First* → *Yellowcake Refining* → *Cascade Enrichment* → *Loaded and Ready* → *Control Room* → *Boiling Point* → *Closed Fuel Cycle (PUREX)* → *Neutron Alchemy (Tritium)* → *Star in a Jar (Tokamak)* — fully localized in EN & RU (`218` lang keys)

## [0.3.0] - 2026-11-29

### Added
- **In-World 3D Multiblock Holographic Projections:** Sodium + Iris compatible translucent glowing 3D ghost cubes with floating 3D block previews, red wrong-block warnings, top-center progress & crosshair-target HUD, and auto-completion chime for **5×5 RBMK Core**, **5×5 Tokamak Fusion Ring**, and **Closed Steam Power Loop**
- **32×32 HD Industrial Visual Overhaul:** Upgraded all 41 block textures to detailed riveted brushed-steel, machined brass/titanium, and crystalline ore 32×32 pixel art
- **5 Smooth Animated `.png.mcmeta` Textures:** Pulsing Cherenkov-blue active Fuel Channels, glowing magenta Tokamak Plasma Core, flowing cryo-blue Superconducting Magnet Coils, seething molten Corium, and a live flickering CRT oscilloscope monitor on the 3D RBMK Console
- **15 Multi-Part 3D Industrial Block Models:** Directional sloped RBMK Control Desk (`FACING`) with guarded red mushroom AZ-5 button, brushed tungsten hydraulic control pistons, twin-vessel Chemical Converter, ribbed Gas Centrifuge, gantry Fuel Assembler, copper-stator Steam Turbine, 4-tier Hyperbolic Cooling Tower, HEPA Decontaminator, finned yellow/black Waste Cask, and armored Fusion Magnets + Tokamak Core
- **Ambient Reactor Particles:** Active RBMK Boilers emit rising steam wisps; active Fuel Rods emit blue Cherenkov glints & sparks
- **Interactive Handbook & Console Upgrades:** Hoverable 5×5 RBMK, Steam Loop, and 5×5 Tokamak diagrams with 1-click **3D Projection** buttons inside the Handbook, Tokamak Core GUI, and RBMK Console GUI, plus live per-cell temperature tooltips on the 7×7 RBMK heatmap

### Fixed
- Fixed X-ray face culling between adjacent RBMK columns and custom 3D machines by enabling `.noOcclusion()` on all non-full-cube 3D blocks
- Fixed 1.21.1 menu blur shader blurring `NuclearManualScreen`
- Fixed RBMK Console 7×7 heatmap auto-centering on reactor bounding box and widened control rod buttons
- Calibrated RBMK neutron coupling, passive cooling, and proximity boron control rod damping so `Rods ±10%` and `AZ-5` smoothly govern reactor flux and temperature (`100°C` idle → `650–1100°C` full power)
- Restored clean UTF-8 Russian localization across all 192 keys in `ru_ru.json`

## [0.2.0] - 2026-11-29

### Added
- **Tokamak Fusion Reactor (Tier 2 Endgame):** 5×5 Superconducting Magnet Ring multiblock (`tokamak_core`, `fusion_magnet`, `fusion_casing`, `superconducting_coil`) with 500k FE plasma ignition, D-T plasma (`100,000 FE/t` + Superheated Steam), and aneutronic D-He3 plasma (`220,000 FE/t`, zero radiation)
- **RBMK Neutron Breeding:** `Lithium-6 Neutron Target Rod` (`target_rod_lithium`) absorbs real RBMK neutron flux to breed `Tritium Capsules`; Chemical Converter Heavy Water extraction yields `Deuterium Capsules`; Gas Centrifuge refines `Tritium` into `Helium-3`
- **4 Fusion Fluids & GTCEu Tags:** `deuterium` (`#c:deuterium`), `tritium` (`#c:tritium`), `helium_3` (`#c:helium_3`), and `fusion_plasma`
- **Native JEI Integration (`FissionworksJeiPlugin`):** 4 custom recipe categories (`Chemical Converter / PUREX`, `Gas Centrifuge`, `Fuel Rod Assembler`, `RBMK Fission & Breeding`), automatically bridged by EMI when JEI+EMI are installed
- **Interactive Nuclear Engineer's Handbook (`nuclear_manual`):** 5 illustrated bilingual (EN + RU) chapters with a built-in 5×5 RBMK core schematic
- **Custom 3D Industrial Block Models & Dynamic Visuals:** Active Cherenkov-blue glowing RBMK fuel channels (`active=true`), physically raising/lowering 3D control rod pistons (`level=0..2`), 3D AZ-5 Console with red mushroom button, cylindrical Gas Centrifuge, tiered Hyperbolic Cooling Tower, armored Waste Cask, and glowing Tokamak Core

## [0.1.0] - 2026-11-29

### Added
- Modular **RBMK Reactor** system (Fuel Rod, Graphite Moderator, Control Rod, Neutron Reflector, Steam Boiler, Boron Absorber, Control Console with 7×7 live heatmap & AZ-5 SCRAM, Xe-135 poisoning, meltdown & Corium)
- Complete **Nuclear Fuel Cycle** (Uraninite/Thorium/Fluorite/Zircon/Lead/Boron ores + Overworld worldgen, Yellowcake, Hydrofluoric Acid, UF6, Chemical Converter, cascading Gas Centrifuges, Fuel Rod Assembler, 6 fuel rod types LEU/MEU/HEU/MOX/Th-232/Pu-239, PUREX Spent Fuel Reprocessing)
- **Steam Power Loop** (High-Pressure & Superheated Steam in `#c:steam`, Industrial Steam Turbine with FE & GregTech CEu Steam compatibility, Hyperbolic Cooling Tower)
- **Chunk & Item Radiation** (per-item RAD/s tooltips, persistent chunk contamination with decay & diffusion, Geiger Counter, Dosimeter, Hazmat & Heavy Lead-Lined Suits, RadAway, Iodine Pills, Decontaminator, Lead-Lined Storage Crate & Waste Cask, bottom-left Radiation HUD)
- Full **English (`en_us`)** and **Russian (`ru_ru`)** localization (142 keys) + bespoke 16×16 industrial textures
