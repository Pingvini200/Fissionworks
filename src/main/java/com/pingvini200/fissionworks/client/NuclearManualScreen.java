package com.pingvini200.fissionworks.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * Sleek 5-chapter industrial Nuclear Engineer's Handbook GUI with live 5x5 RBMK blueprint diagram!
 */
public class NuclearManualScreen extends Screen {
    private static final int TOTAL_PAGES = 5;
    private int page = 0;

    private static final String[][] RBMK_SAMPLE = {
            {"A", "R", "B", "R", "A"},
            {"R", "F", "M", "F", "R"},
            {"B", "M", "C", "M", "B"},
            {"R", "F", "M", "F", "R"},
            {"A", "R", "B", "R", "A"}
    };

    public NuclearManualScreen() {
        super(Component.translatable("item.fissionworks.nuclear_manual"));
    }

    @Override
    protected void init() {
        int panelW = 280;
        int panelH = 204;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            if (page > 0) page--;
        }).bounds(left + 10, top + panelH - 26, 28, 18).build());

        addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            if (page < TOTAL_PAGES - 1) page++;
        }).bounds(left + panelW - 38, top + panelH - 26, 28, 18).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(left + panelW / 2 - 36, top + panelH - 26, 72, 18).build());
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gg, mouseX, mouseY, partialTick);

        int panelW = 280;
        int panelH = 204;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        // Industrial slate panel + amber border
        gg.fill(left - 2, top - 2, left + panelW + 2, top + panelH + 2, 0xFFF59E0B);
        gg.fill(left, top, left + panelW, top + panelH, 0xFF0F172A);
        gg.fill(left, top, left + panelW, top + 22, 0xFF1E293B);
        gg.fill(left, top + 22, left + panelW, top + 24, 0xFF38BDF8);

        Component titleComp = Component.translatable("manual.fissionworks.page" + page + ".title");
        gg.drawString(this.font, titleComp, left + 10, top + 7, 0xFFF8FAFC, true);
        String pageStr = (page + 1) + " / " + TOTAL_PAGES;
        gg.drawString(this.font, pageStr, left + panelW - 36, top + 7, 0xFFFACC15, false);

        Component body = Component.translatable("manual.fissionworks.page" + page + ".body");
        int textMaxW = (page == 2) ? 168 : (panelW - 20);
        List<FormattedCharSequence> lines = this.font.split(body, textMaxW);
        int y = top + 30;
        for (FormattedCharSequence line : lines) {
            if (y > top + panelH - 36) break;
            gg.drawString(this.font, line, left + 10, y, 0xFFE2E8F0, false);
            y += 10;
        }

        // On Chapter 3 (RBMK Engineering), draw an interactive-looking 5x5 blueprint diagram!
        if (page == 2) {
            int gx = left + 186;
            int gy = top + 36;
            gg.drawString(this.font, "5x5 CORE", gx + 18, gy - 10, 0xFF38BDF8, false);
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    String cell = RBMK_SAMPLE[r][c];
                    int col = switch (cell) {
                        case "F" -> 0xFF0284C7;
                        case "M" -> 0xFF334155;
                        case "C" -> 0xFFD97706;
                        case "R" -> 0xFF6366F1;
                        case "B" -> 0xFF0D9488;
                        default -> 0xFF4B5563;
                    };
                    int cx = gx + c * 17;
                    int cy = gy + r * 17;
                    gg.fill(cx, cy, cx + 16, cy + 16, col);
                    gg.drawCenteredString(this.font, cell, cx + 8, cy + 4, 0xFFFFFFFF);
                }
            }
            gg.drawString(this.font, "F=Fuel M=Mod", gx, gy + 90, 0xFF94A3B8, false);
            gg.drawString(this.font, "C=Ctrl B=Boil", gx, gy + 100, 0xFF94A3B8, false);
            gg.drawString(this.font, "R=Refl A=Abs", gx, gy + 110, 0xFF94A3B8, false);
        }

        super.render(gg, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
