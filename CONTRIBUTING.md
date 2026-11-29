# Contributing to Fissionworks

Thank you for your interest in contributing to **Fissionworks**!

## Development Setup

- **Java:** JDK 21 (Eclipse Temurin / Microsoft OpenJDK 21 recommended)
- **Minecraft:** 1.21.1
- **Mod Loader:** NeoForge 21.1+

```bash
git clone https://github.com/Pingvini200/Fissionworks.git
cd Fissionworks
./gradlew build
```

## Coding & Design Guidelines

1. **Physics & Balance First:** Fissionworks is inspired by **HBM's Nuclear Tech Mod** and **GregTech: New Horizons**. Reactors should reward smart engineering and carry real risk (neutron flux balance, xenon poisoning, cooling margins, radiation containment).
2. **Hybrid Compatibility:** Keep Fissionworks 100% playable standalone, while always exposing standard NeoForge `#c:*` tags (ores, ingots, dusts, fluids, `#c:steam`) so **GregTech CEu Modern** and other tech mods integrate seamlessly.
3. **Localization:** Whenever you add a block, item, fluid, tooltip, or GUI label, update both `en_us.json` and `ru_ru.json`.
4. **Clean PRs:** Keep pull requests focused on a single feature or bug fix, and ensure `./gradlew build` passes with zero errors.

## License

By contributing to Fissionworks, you agree that your contributions will be licensed under the **GNU Lesser General Public License v2.1** (see `LICENSE`).
