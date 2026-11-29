# Changelog

All notable changes to **Fissionworks** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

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
