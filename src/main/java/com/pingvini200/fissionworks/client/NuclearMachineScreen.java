package com.pingvini200.fissionworks.client;

import com.pingvini200.fissionworks.menu.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * Unified industrial dark-steel GUI screen for Fissionworks machines & RBMK Fuel Channels.
 */
public class NuclearMachineScreen<M extends AbstractNuclearMenu> extends AbstractContainerScreen<M> {
    private final Mode mode;

    public enum Mode {
        RBMK_FUEL, RBMK_BOILER, RBMK_OUTGASSER, CHEMICAL_CONVERTER, GAS_CENTRIFUGE, FUEL_ASSEMBLER, STEAM_TURBINE
    }

    public NuclearMachineScreen(M menu, Inventory inv, Component title, Mode mode) {
        super(menu, inv, title);
        this.mode = mode;
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics gg, float partialTick, int mouseX, int mouseY) {
        // Main dark steel chassis
        gg.fill(leftPos - 1, topPos - 1, leftPos + imageWidth + 1, topPos + imageHeight + 1, 0xFF334155);
        gg.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF0F172A);
        gg.fill(leftPos, topPos, leftPos + imageWidth, topPos + 16, 0xFF1E293B);
        gg.fill(leftPos, topPos + 16, leftPos + imageWidth, topPos + 17, 0xFF38BDF8);

        // Draw crisp recessed slot frames for every slot
        for (Slot slot : this.menu.slots) {
            int sx = leftPos + slot.x - 1;
            int sy = topPos + slot.y - 1;
            gg.fill(sx, sy, sx + 18, sy + 18, 0xFF334155);
            gg.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF1E293B);
        }

        var d = menu.getData();
        switch (mode) {
            case RBMK_FUEL -> {
                float temp = d.get(0) / 10.0f;
                float flux = d.get(1) / 10.0f;
                float xe = d.get(2) / 10.0f;
                float remain = d.get(3) / 10.0f;
                int colH = Math.max(1, d.get(4));
                int lid = d.get(5);
                int tCol = temp > 1000 ? 0xFFEF4444 : (temp > 500 ? 0xFFF59E0B : 0xFF38BDF8);
                gg.drawString(font, String.format("TEMP: %.1f°C", temp), leftPos + 8, topPos + 21, tCol, false);
                gg.drawString(font, String.format("FLUX: %.1f", flux), leftPos + 8, topPos + 32, 0xFF22D3EE, false);
                gg.drawString(font, String.format("Xe-135: %.1f%%", xe), leftPos + 8, topPos + 43, 0xFFC084FC, false);
                gg.drawString(font, String.format("FUEL: %.1f%%", remain), leftPos + 106, topPos + 21, 0xFF4ADE80, false);
                gg.drawString(font, "H:" + colH + "x", leftPos + 106, topPos + 32, 0xFFFACC15, false);
                String lidTxt = lid == 1 ? "SHIELD" : (lid == 2 ? "GLASS" : "OPEN!");
                int lidCol = lid == 1 ? 0xFF4ADE80 : (lid == 2 ? 0xFF38BDF8 : 0xFFEF4444);
                gg.drawString(font, "LID:" + lidTxt, leftPos + 106, topPos + 43, lidCol, false);
                drawBar(gg, leftPos + 8, topPos + 64, 160, 8, temp / 1500.0f, tCol);
            }
            case RBMK_OUTGASSER -> {
                drawProgressArrow(gg, leftPos + 72, topPos + 37, d.get(0), d.get(1));
                float temp = d.get(2) / 10.0f;
                float flux = d.get(3) / 10.0f;
                int colH = Math.max(1, d.get(4));
                gg.drawString(font, String.format("TEMP: %.1f°C", temp), leftPos + 8, topPos + 21, 0xFFF59E0B, false);
                gg.drawString(font, String.format("FLUX: %.1f (H:%dx)", flux, colH), leftPos + 8, topPos + 60, 0xFFA855F7, false);
            }
            case RBMK_BOILER -> {
                float temp = d.get(0) / 10.0f;
                int water = d.get(1);
                int steam = d.get(2);
                boolean superheated = d.get(3) == 1 || temp >= 550.0f;
                int tCol = temp > 900 ? 0xFFEF4444 : (temp >= 550 ? 0xFFF59E0B : (temp >= 100 ? 0xFF22D3EE : 0xFF94A3B8));
                gg.drawString(font, String.format("TEMP: %.1f°C", temp), leftPos + 8, topPos + 22, tCol, false);
                gg.drawString(font, superheated ? "MODE: SUPERHEATED" : (temp >= 100 ? "MODE: HP STEAM" : "MODE: STANDBY"),
                        leftPos + 8, topPos + 33, superheated ? 0xFFFACC15 : 0xFF38BDF8, false);
                gg.drawString(font, "WATER: " + water + " / 16000 mB", leftPos + 8, topPos + 45, 0xFF60A5FA, false);
                drawBar(gg, leftPos + 8, topPos + 55, 160, 6, water / 16000.0f, 0xFF3B82F6);
                gg.drawString(font, "STEAM: " + steam + " / 32000 mB", leftPos + 8, topPos + 64, 0xFFE2E8F0, false);
                drawBar(gg, leftPos + 8, topPos + 74, 160, 6, steam / 32000.0f, superheated ? 0xFFF59E0B : 0xFF38BDF8);
            }
            case CHEMICAL_CONVERTER -> {
                drawProgressArrow(gg, leftPos + 70, topPos + 38, d.get(0), d.get(1));
                drawEnergyBar(gg, leftPos + 10, topPos + 22, 10, 48, d.get(2), d.get(3));
                drawBar(gg, leftPos + 26, topPos + 22, 10, 48, d.get(4) / 8000.0f, 0xFF38BDF8, true);
                drawBar(gg, leftPos + 144, topPos + 22, 10, 48, d.get(5) / 8000.0f, 0xFFA3E635, true);
            }
            case GAS_CENTRIFUGE -> {
                drawProgressArrow(gg, leftPos + 70, topPos + 38, d.get(0), d.get(1));
                drawEnergyBar(gg, leftPos + 10, topPos + 22, 10, 48, d.get(2), d.get(3));
                drawBar(gg, leftPos + 26, topPos + 22, 10, 48, d.get(4) / 8000.0f, 0xFFA3E635, true);
                int cascade = d.get(5);
                gg.drawString(font, "CASCADE: +" + (cascade * 35) + "%", leftPos + 64, topPos + 22, 0xFFFACC15, false);
            }
            case FUEL_ASSEMBLER -> {
                drawProgressArrow(gg, leftPos + 88, topPos + 39, d.get(0), d.get(1));
                drawEnergyBar(gg, leftPos + 10, topPos + 22, 10, 48, d.get(2), d.get(3));
            }
            case STEAM_TURBINE -> {
                int steam = d.get(0);
                int exhaust = d.get(1);
                int fe = d.get(2) * 100;
                int maxFe = Math.max(1, d.get(3) * 100);
                int feTick = d.get(4);
                gg.drawString(font, "STEAM: " + steam + " mB", leftPos + 10, topPos + 22, 0xFFE2E8F0, false);
                gg.drawString(font, "EXHAUST: " + exhaust + " mB", leftPos + 10, topPos + 34, 0xFF94A3B8, false);
                gg.drawString(font, "OUT: " + feTick + " FE/t", leftPos + 10, topPos + 46, 0xFF4ADE80, false);
                gg.drawString(font, "BUF: " + (fe / 1000) + "k / " + (maxFe / 1000) + "k FE", leftPos + 10, topPos + 58, 0xFFFACC15, false);
                drawBar(gg, leftPos + 10, topPos + 70, 156, 8, fe / (float) maxFe, 0xFFF59E0B);
            }
        }
    }

    private void drawProgressArrow(GuiGraphics gg, int x, int y, int prog, int max) {
        gg.fill(x, y, x + 32, y + 10, 0xFF1E293B);
        float frac = max > 0 ? Mth.clamp(prog / (float) max, 0.0f, 1.0f) : 0.0f;
        int w = Math.round(32 * frac);
        if (w > 0) gg.fill(x, y, x + w, y + 10, 0xFF38BDF8);
    }

    private void drawEnergyBar(GuiGraphics gg, int x, int y, int w, int h, int fe, int maxFe) {
        drawBar(gg, x, y, w, h, maxFe > 0 ? fe / (float) maxFe : 0.0f, 0xFFF59E0B, true);
    }

    private void drawBar(GuiGraphics gg, int x, int y, int w, int h, float frac, int color) {
        drawBar(gg, x, y, w, h, frac, color, false);
    }

    private void drawBar(GuiGraphics gg, int x, int y, int w, int h, float frac, int color, boolean vertical) {
        gg.fill(x, y, x + w, y + h, 0xFF1E293B);
        float c = Mth.clamp(frac, 0.0f, 1.0f);
        if (vertical) {
            int fh = Math.round(h * c);
            if (fh > 0) gg.fill(x, y + (h - fh), x + w, y + h, color);
        } else {
            int fw = Math.round(w * c);
            if (fw > 0) gg.fill(x, y, x + fw, y + h, color);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics gg, int mouseX, int mouseY) {
        gg.drawString(this.font, this.title, 8, 4, 0xFFF8FAFC, true);
        gg.drawString(this.font, this.playerInventoryTitle, 8, this.imageHeight - 94, 0xFF94A3B8, false);
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        super.render(gg, mouseX, mouseY, partialTick);
        renderTooltip(gg, mouseX, mouseY);
    }
}
