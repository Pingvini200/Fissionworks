package com.pingvini200.fissionworks.client.hologram;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Top-center industrial holographic guide HUD overlay:
 * Displays active multiblock progress, completion celebration, and live block-under-crosshair prompt!
 */
public class HologramHudOverlay implements LayeredDraw.Layer {
    @Override
    public void render(GuiGraphics gg, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        if (!HologramManager.isActiveIn(mc.level)) return;

        MultiblockBlueprint bp = HologramManager.getActiveBlueprint();
        if (bp == null) return;

        HologramManager.Progress progress = HologramManager.evaluate(mc.level);
        if (!HologramManager.isActiveIn(mc.level)) return;

        HologramManager.TargetedCell target = HologramManager.findLookedAtCell(mc.level, mc.player);

        int screenW = gg.guiWidth();
        Component title = Component.translatable(bp.titleKey());
        String countStr = progress.correct() + " / " + progress.total();
        Component targetPrompt = null;
        if (target != null && !progress.isComplete()) {
            targetPrompt = Component.translatable(
                    target.isWrongBlock() ? "hud.fissionworks.hologram.wrong" : "hud.fissionworks.hologram.place",
                    target.expectedBlock().getName()
            );
        }
        int neededW = Math.max(232, mc.font.width(title) + mc.font.width(countStr) + 28);
        if (targetPrompt != null) {
            neededW = Math.max(neededW, mc.font.width(targetPrompt) + 34);
        }
        int w = Math.min(screenW - 16, neededW);
        int h = (targetPrompt != null) ? 54 : 38;
        int x = (screenW - w) / 2;
        int y = 8;

        boolean complete = progress.isComplete();
        int borderColor = complete ? 0xFF22C55E : (progress.wrong() > 0 ? 0xFFEF4444 : 0xFF38BDF8);

        gg.fill(x - 1, y - 1, x + w + 1, y + h + 1, borderColor);
        gg.fill(x, y, x + w, y + h, 0xDF0F172A);

        gg.drawString(mc.font, title, x + 6, y + 4, 0xFFF8FAFC, true);

        int countW = mc.font.width(countStr);
        gg.drawString(mc.font, countStr, x + w - countW - 6, y + 4, complete ? 0xFF4ADE80 : 0xFFFACC15, false);

        // Progress bar
        int barX = x + 6;
        int barY = y + 16;
        int barW = w - 12;
        gg.fill(barX, barY, barX + barW, barY + 5, 0xFF1E293B);
        float frac = progress.total() > 0 ? Mth.clamp(progress.correct() / (float) progress.total(), 0.0f, 1.0f) : 0.0f;
        int fillW = Math.round(barW * frac);
        if (fillW > 0) {
            gg.fill(barX, barY, barX + fillW, barY + 5, complete ? 0xFF22C55E : 0xFF38BDF8);
        }

        if (complete) {
            Component doneMsg = Component.translatable("hud.fissionworks.hologram.complete");
            gg.drawCenteredString(mc.font, doneMsg, x + w / 2, y + 25, 0xFF4ADE80);
        } else if (targetPrompt != null) {
            ItemStack icon = new ItemStack(target.expectedBlock());
            gg.renderItem(icon, x + 6, y + 24);
            int pCol = target.isWrongBlock() ? 0xFFF87171 : 0xFF38BDF8;
            gg.drawString(mc.font, targetPrompt, x + 26, y + 28, pCol, false);

            Component hint = Component.translatable("hud.fissionworks.hologram.dismiss");
            gg.drawString(mc.font, hint, x + 6, y + 43, 0xFF94A3B8, false);
        } else if (progress.wrong() > 0) {
            Component wrongMsg = Component.translatable("hud.fissionworks.hologram.wrong_count", progress.wrong());
            gg.drawString(mc.font, wrongMsg, x + 6, y + 25, 0xFFF87171, false);
        } else {
            Component hint = Component.translatable("hud.fissionworks.hologram.dismiss");
            gg.drawString(mc.font, hint, x + 6, y + 25, 0xFF94A3B8, false);
        }
    }
}
