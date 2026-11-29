package com.pingvini200.fissionworks.client.hologram;

import com.pingvini200.fissionworks.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Reusable 3D multiblock blueprint definitions for Fissionworks' in-world holographic projector
 * and Nuclear Engineer's Handbook interactive diagrams.
 */
public final class MultiblockBlueprint {
    public enum Type {
        RBMK_5X5,
        RBMK_7X7_HBM,
        TOKAMAK_5X5,
        STEAM_LOOP
    }

    public record Entry(Supplier<Block> blockSupplier, int colorRgb) {
        public Block block() {
            return blockSupplier.get();
        }
    }

    private final Type type;
    private final String titleKey;
    private final String hintKey;
    private final Map<BlockPos, Entry> blocks;

    private MultiblockBlueprint(Type type, String titleKey, String hintKey, Map<BlockPos, Entry> blocks) {
        this.type = type;
        this.titleKey = titleKey;
        this.hintKey = hintKey;
        this.blocks = Collections.unmodifiableMap(blocks);
    }

    public Type type() {
        return type;
    }

    public String titleKey() {
        return titleKey;
    }

    public String hintKey() {
        return hintKey;
    }

    public Map<BlockPos, Entry> blocks() {
        return blocks;
    }

    public int totalBlocks() {
        return blocks.size();
    }

    public static final MultiblockBlueprint TOKAMAK_5X5 = createTokamak();
    public static final MultiblockBlueprint RBMK_5X5 = createRbmk5x5();
    public static final MultiblockBlueprint RBMK_7X7_HBM = createRbmk7x7Hbm();
    public static final MultiblockBlueprint STEAM_LOOP = createSteamLoop();

    private static MultiblockBlueprint createTokamak() {
        Map<BlockPos, Entry> map = new LinkedHashMap<>();
        // Center Tokamak Fusion Reactor Core
        map.put(BlockPos.ZERO, new Entry(() -> ModBlocks.TOKAMAK_CORE.get(), 0xE879F9));
        // Full 5x5 perimeter of 16 Superconducting Magnet Coils (radius 2, including corners)
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                    map.put(new BlockPos(dx, 0, dz), new Entry(() -> ModBlocks.FUSION_MAGNET.get(), 0x38BDF8));
                }
            }
        }
        return new MultiblockBlueprint(
                Type.TOKAMAK_5X5,
                "hologram.fissionworks.tokamak_5x5.title",
                "hologram.fissionworks.tokamak_5x5.hint",
                map
        );
    }

    private static MultiblockBlueprint createRbmk5x5() {
        Map<BlockPos, Entry> map = new LinkedHashMap<>();
        String[][] layout = {
                {"A", "R", "B", "R", "A"},
                {"R", "M", "F", "M", "R"},
                {"B", "F", "C", "F", "B"},
                {"R", "M", "F", "M", "R"},
                {"A", "R", "B", "R", "A"}
        };
        for (int rz = 0; rz < 5; rz++) {
            for (int rx = 0; rx < 5; rx++) {
                int dx = rx - 2;
                int dz = rz - 2;
                Entry entry = switch (layout[rz][rx]) {
                    case "F" -> new Entry(() -> ModBlocks.RBMK_FUEL_ROD.get(), 0x0EA5E9);
                    case "M" -> new Entry(() -> ModBlocks.RBMK_MODERATOR.get(), 0x64748B);
                    case "C" -> new Entry(() -> ModBlocks.RBMK_CONTROL_ROD.get(), 0xF59E0B);
                    case "B" -> new Entry(() -> ModBlocks.RBMK_BOILER.get(), 0x14B8A6);
                    case "R" -> new Entry(() -> ModBlocks.RBMK_REFLECTOR.get(), 0x818CF8);
                    default -> new Entry(() -> ModBlocks.RBMK_ABSORBER.get(), 0x94A3B8);
                };
                map.put(new BlockPos(dx, 0, dz), entry);
            }
        }
        // Control Console right in front of the 5x5 core
        map.put(new BlockPos(0, 0, 3), new Entry(() -> ModBlocks.RBMK_CONSOLE.get(), 0xFACC15));
        return new MultiblockBlueprint(
                Type.RBMK_5X5,
                "hologram.fissionworks.rbmk_5x5.title",
                "hologram.fissionworks.rbmk_5x5.hint",
                map
        );
    }

    private static MultiblockBlueprint createRbmk7x7Hbm() {
        Map<BlockPos, Entry> map = new LinkedHashMap<>();
        String[][] layout = {
                {"A", "R", "R", "B", "R", "R", "A"},
                {"R", "Q", "M", "F", "M", "Q", "R"},
                {"R", "M", "F", "G", "F", "M", "R"},
                {"B", "F", "G", "C", "G", "F", "B"},
                {"R", "M", "F", "G", "F", "M", "R"},
                {"R", "O", "M", "F", "M", "O", "R"},
                {"A", "R", "R", "B", "R", "R", "A"}
        };
        for (int rz = 0; rz < 7; rz++) {
            for (int rx = 0; rx < 7; rx++) {
                int dx = rx - 3;
                int dz = rz - 3;
                Entry entry = switch (layout[rz][rx]) {
                    case "F" -> new Entry(() -> ModBlocks.RBMK_FUEL_ROD.get(), 0x0EA5E9);
                    case "M" -> new Entry(() -> ModBlocks.RBMK_MODERATOR.get(), 0x64748B);
                    case "C" -> new Entry(() -> ModBlocks.RBMK_CONTROL_ROD.get(), 0xF59E0B);
                    case "G" -> new Entry(() -> ModBlocks.RBMK_CONTROL_ROD_AUTO.get(), 0x22C55E);
                    case "B" -> new Entry(() -> ModBlocks.RBMK_BOILER.get(), 0x14B8A6);
                    case "R" -> new Entry(() -> ModBlocks.RBMK_REFLECTOR.get(), 0x818CF8);
                    case "O" -> new Entry(() -> ModBlocks.RBMK_OUTGASSER.get(), 0xA855F7);
                    case "Q" -> new Entry(() -> ModBlocks.RBMK_COOLER.get(), 0x06B6D4);
                    default -> new Entry(() -> ModBlocks.RBMK_ABSORBER.get(), 0x94A3B8);
                };
                map.put(new BlockPos(dx, 0, dz), entry);
            }
        }
        map.put(new BlockPos(0, 0, 4), new Entry(() -> ModBlocks.RBMK_CONSOLE.get(), 0xFACC15));
        return new MultiblockBlueprint(
                Type.RBMK_7X7_HBM,
                "hologram.fissionworks.rbmk_7x7.title",
                "hologram.fissionworks.rbmk_7x7.hint",
                map
        );
    }

    private static MultiblockBlueprint createSteamLoop() {
        Map<BlockPos, Entry> map = new LinkedHashMap<>();
        map.put(new BlockPos(-1, 0, 0), new Entry(() -> ModBlocks.RBMK_BOILER.get(), 0x14B8A6));
        map.put(new BlockPos(0, 0, 0), new Entry(() -> ModBlocks.STEAM_TURBINE.get(), 0xFB923C));
        map.put(new BlockPos(1, 0, 0), new Entry(() -> ModBlocks.COOLING_TOWER.get(), 0x38BDF8));
        return new MultiblockBlueprint(
                Type.STEAM_LOOP,
                "hologram.fissionworks.steam_loop.title",
                "hologram.fissionworks.steam_loop.hint",
                map
        );
    }
}
