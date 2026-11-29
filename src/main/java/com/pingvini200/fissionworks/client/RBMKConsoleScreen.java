package com.pingvini200.fissionworks.client;

import com.pingvini200.fissionworks.client.hologram.HologramManager;
import com.pingvini200.fissionworks.client.hologram.MultiblockBlueprint;
import com.pingvini200.fissionworks.menu.RBMKConsoleMenu;
import com.pingvini200.fissionworks.network.ModNetworking;
import com.pingvini200.fissionworks.rbmk.RBMKConsoleBlockEntity;
import com.pingvini200.fissionworks.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Interactive HBM-style RBMK Control Room Console:
 * 7x7 live heatmap grid + telemetry + batch control rod buttons + 3D Hologram Guide + red AZ-5 SCRAM button!
 */
public class RBMKConsoleScreen extends AbstractContainerScreen<RBMKConsoleMenu> {
    public RBMKConsoleScreen(RBMKConsoleMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 274;
        this.imageHeight = 192;
    }

    @Override
    protected void init() {
        super.init();
        int rx = leftPos + 154;
        int ry = topPos + 76;
        int rw = 110;

        addRenderableWidget(Button.builder(Component.translatable("gui.fissionworks.console.withdraw"),
                        b -> sendAction(1))
                .bounds(rx, ry, rw, 18).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.fissionworks.console.insert"),
                        b -> sendAction(2))
                .bounds(rx, ry + 22, rw, 18).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.fissionworks.console.full_open"),
                        b -> sendAction(3))
                .bounds(rx, ry + 44, rw, 18).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.fissionworks.console.az5"),
                        b -> sendAction(0))
                .bounds(rx, ry + 72, rw, 24).build());

        // 3D Hologram Guide buttons (5x5 Starter & 7x7 Full HBM Industrial Core!)
        addRenderableWidget(Button.builder(Component.translatable("gui.fissionworks.console.hologram"),
                        b -> {
                            HologramManager.toggle(MultiblockBlueprint.RBMK_5X5, menu.getConsolePos().offset(0, 0, -3));
                            onClose();
                        })
                .bounds(leftPos + 10, topPos + 166, 86, 18).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.fissionworks.console.hologram_7x7"),
                        b -> {
                            HologramManager.toggle(MultiblockBlueprint.RBMK_7X7_HBM, menu.getConsolePos().offset(0, 0, -4));
                            onClose();
                        })
                .bounds(leftPos + 98, topPos + 166, 44, 18).build());
    }

    private void sendAction(int action) {
        PacketDistributor.sendToServer(new ModNetworking.RBMKConsoleActionPayload(menu.getConsolePos(), action));
    }

    @Override
    protected void renderBg(GuiGraphics gg, float partialTick, int mouseX, int mouseY) {
        // Steel control panel frame
        gg.fill(leftPos - 2, topPos - 2, leftPos + imageWidth + 2, topPos + imageHeight + 2, 0xFF334155);
        gg.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF0F172A);
        // Hazard top stripe
        gg.fill(leftPos, topPos, leftPos + imageWidth, topPos + 18, 0xFF1E293B);
        gg.fill(leftPos, topPos + 18, leftPos + imageWidth, topPos + 20, 0xFFF59E0B);

        // 7x7 RBMK Core Heatmap
        int gridX = leftPos + 10;
        int gridY = topPos + 28;
        int cellSize = 18;
        var data = menu.getData();

        for (int i = 0; i < RBMKConsoleBlockEntity.CELLS; i++) {
            int col = i % RBMKConsoleBlockEntity.GRID_SIZE;
            int row = i / RBMKConsoleBlockEntity.GRID_SIZE;
            int cx = gridX + col * (cellSize + 1);
            int cy = gridY + row * (cellSize + 1);

            int type = data.get(i);
            int temp = data.get(RBMKConsoleBlockEntity.CELLS + i);

            int bg = cellColor(type, temp);
            gg.fill(cx, cy, cx + cellSize, cy + cellSize, bg);
            gg.fill(cx, cy, cx + cellSize, cy + 1, 0x55FFFFFF);

            String label = switch (type) {
                case 1 -> "F";
                case 2 -> "M";
                case 3 -> "C";
                case 4 -> "R";
                case 5 -> "B";
                case 6 -> "A";
                case 7 -> "O";
                case 8 -> "Q";
                case 9 -> "G";
                default -> ".";
            };
            int txtColor = type == 0 ? 0xFF475569 : 0xFFFFFFFF;
            gg.drawCenteredString(this.font, label, cx + cellSize / 2, cy + 5, txtColor);
        }

        // Right-hand telemetry box
        int tx = leftPos + 154;
        int ty = topPos + 26;
        gg.fill(tx, ty, leftPos + imageWidth - 10, ty + 46, 0xFF1E293B);
        int maxT = data.get(98);
        float flux = data.get(99) / 10.0f;
        int rods = data.get(100);
        int fuels = data.get(101);

        int tCol = maxT > 1100 ? 0xFFEF4444 : (maxT > 600 ? 0xFFF59E0B : 0xFF38BDF8);
        gg.drawString(this.font, "MAX: " + maxT + "°C", tx + 4, ty + 4, tCol, false);
        gg.drawString(this.font, String.format("FLUX: %.1f", flux), tx + 4, ty + 14, 0xFF22D3EE, false);
        gg.drawString(this.font, "RODS: " + rods + "%", tx + 4, ty + 24, 0xFFFACC15, false);
        gg.drawString(this.font, "FUEL: " + fuels, tx + 4, ty + 34, 0xFF4ADE80, false);

        // Red highlight behind AZ-5 button
        gg.fill(leftPos + 152, topPos + 146, leftPos + 266, topPos + 174, 0xFF991B1B);
    }

    private int cellColor(int type, int temp) {
        if (type == 0) return 0xFF111827;
        float heat = Mth.clamp((temp - 20.0f) / 1400.0f, 0.0f, 1.0f);
        if (heat > 0.72f) return 0xFFDC2626; // Critical red
        if (heat > 0.42f) return 0xFFD97706; // Hot amber
        return switch (type) {
            case 1 -> 0xFF0284C7; // Fuel (Cherenkov blue)
            case 2 -> 0xFF334155; // Graphite Moderator
            case 3 -> 0xFFB45309; // Control Rod
            case 4 -> 0xFF6366F1; // Reflector
            case 5 -> 0xFF0D9488; // Boiler
            case 6 -> 0xFF4B5563; // Absorber
            case 7 -> 0xFF7C3AED; // Outgasser / Irradiator
            case 8 -> 0xFF0891B2; // Cryo Cooler
            case 9 -> 0xFF15803D; // Auto-Governor Control Rod
            default -> 0xFF1F2937;
        };
    }

    @Override
    protected void renderLabels(GuiGraphics gg, int mouseX, int mouseY) {
        gg.drawString(this.font, this.title, 8, 5, 0xFFF8FAFC, true);
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        super.render(gg, mouseX, mouseY, partialTick);
        renderTooltip(gg, mouseX, mouseY);

        // Live cell hover tooltip on the 7x7 RBMK heatmap
        int gridX = leftPos + 10;
        int gridY = topPos + 28;
        int cellSize = 18;
        var data = menu.getData();
        for (int i = 0; i < RBMKConsoleBlockEntity.CELLS; i++) {
            int col = i % RBMKConsoleBlockEntity.GRID_SIZE;
            int row = i / RBMKConsoleBlockEntity.GRID_SIZE;
            int cx = gridX + col * (cellSize + 1);
            int cy = gridY + row * (cellSize + 1);
            if (mouseX >= cx && mouseX < cx + cellSize && mouseY >= cy && mouseY < cy + cellSize) {
                int type = data.get(i);
                if (type > 0) {
                    int temp = data.get(RBMKConsoleBlockEntity.CELLS + i);
                    Component name = switch (type) {
                        case 1 -> ModBlocks.RBMK_FUEL_ROD.get().getName();
                        case 2 -> ModBlocks.RBMK_MODERATOR.get().getName();
                        case 3 -> ModBlocks.RBMK_CONTROL_ROD.get().getName();
                        case 4 -> ModBlocks.RBMK_REFLECTOR.get().getName();
                        case 5 -> ModBlocks.RBMK_BOILER.get().getName();
                        case 6 -> ModBlocks.RBMK_ABSORBER.get().getName();
                        case 7 -> ModBlocks.RBMK_OUTGASSER.get().getName();
                        case 8 -> ModBlocks.RBMK_COOLER.get().getName();
                        case 9 -> ModBlocks.RBMK_CONTROL_ROD_AUTO.get().getName();
                        default -> ModBlocks.RBMK_ABSORBER.get().getName();
                    };
                    ChatFormatting tFmt = temp > 1100 ? ChatFormatting.RED
                            : (temp > 600 ? ChatFormatting.GOLD : ChatFormatting.AQUA);
                    gg.renderComponentTooltip(this.font, List.of(
                            name.copy().withStyle(ChatFormatting.WHITE),
                            Component.literal("TEMP: " + temp + "°C").withStyle(tFmt)
                    ), mouseX, mouseY);
                }
                break;
            }
        }
    }
}
