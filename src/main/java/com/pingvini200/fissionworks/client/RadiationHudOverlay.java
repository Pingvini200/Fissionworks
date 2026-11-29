package com.pingvini200.fissionworks.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.util.Mth;

/**
 * Industrial bottom-left Geiger / Radiation Dose HUD overlay.
 */
public class RadiationHudOverlay implements LayeredDraw.Layer {
    @Override
    public void render(GuiGraphics gg, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !ClientRadiationState.visible) return;

        int screenH = gg.guiHeight();
        int x = 10;
        int y = screenH - 46;
        int w = 148;
        int h = 36;

        // Dark industrial steel panel + amber/red border
        int borderColor = ClientRadiationState.dose >= 400 ? 0xFFDC2626
                : (ClientRadiationState.ambientRate > 1.0f ? 0xFFF59E0B : 0xFF38BDF8);
        gg.fill(x - 1, y - 1, x + w + 1, y + h + 1, borderColor);
        gg.fill(x, y, x + w, y + h, 0xD8111827);

        String header = String.format("RAD: %.1f / 1000  (%.1f/s)", ClientRadiationState.dose, ClientRadiationState.absorbedRate);
        gg.drawString(mc.font, header, x + 5, y + 4, 0xFFF3F4F6, true);

        String shield = String.format("ENV: %.1f/s | SHD: %.0f%%", ClientRadiationState.ambientRate, ClientRadiationState.protection * 100.0f);
        gg.drawString(mc.font, shield, x + 5, y + 15, 0xFF9CA3AF, false);

        // Progress bar
        int barX = x + 5;
        int barY = y + 26;
        int barW = w - 10;
        gg.fill(barX, barY, barX + barW, barY + 6, 0xFF1F2937);
        float frac = Mth.clamp(ClientRadiationState.dose / 1000.0f, 0.0f, 1.0f);
        int fillW = Math.round(barW * frac);
        int barColor = frac > 0.65f ? 0xFFEF4444 : (frac > 0.30f ? 0xFFF59E0B : 0xFF22C55E);
        if (fillW > 0) {
            gg.fill(barX, barY, barX + fillW, barY + 6, barColor);
        }
    }
}
