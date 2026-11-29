package com.pingvini200.fissionworks.client;

import com.pingvini200.fissionworks.client.hologram.HologramManager;
import com.pingvini200.fissionworks.client.hologram.MultiblockBlueprint;
import com.pingvini200.fissionworks.menu.TokamakCoreMenu;
import com.pingvini200.fissionworks.network.ModNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Tokamak Fusion Reactor Control Screen:
 * Shows 5x5 Superconducting Magnet Ring status, Plasma Temperature (MK), Fuel A/B gauges,
 * FE output rate, 3D Hologram Guide toggle, and the Plasma Ignition / Shutdown button!
 */
public class TokamakCoreScreen extends AbstractContainerScreen<TokamakCoreMenu> {
    public TokamakCoreScreen(TokamakCoreMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 174;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.translatable("gui.fissionworks.hologram.button"),
                        b -> {
                            HologramManager.toggle(MultiblockBlueprint.TOKAMAK_5X5, menu.getCorePos());
                            onClose();
                        })
                .bounds(leftPos + 112, topPos + 42, 58, 18).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.fissionworks.tokamak.ignite"),
                        b -> PacketDistributor.sendToServer(new ModNetworking.RBMKConsoleActionPayload(menu.getCorePos(), 10)))
                .bounds(leftPos + 102, topPos + 64, 68, 18).build());
    }

    @Override
    protected void renderBg(GuiGraphics gg, float partialTick, int mouseX, int mouseY) {
        gg.fill(leftPos - 1, topPos - 1, leftPos + imageWidth + 1, topPos + imageHeight + 1, 0xFF6366F1);
        gg.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF0B1120);
        gg.fill(leftPos, topPos, leftPos + imageWidth, topPos + 16, 0xFF1E1B4B);
        gg.fill(leftPos, topPos + 16, leftPos + imageWidth, topPos + 17, 0xFFA855F7);

        for (Slot slot : this.menu.slots) {
            int sx = leftPos + slot.x - 1;
            int sy = topPos + slot.y - 1;
            gg.fill(sx, sy, sx + 18, sy + 18, 0xFF4F46E5);
            gg.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF1E293B);
        }

        var d = menu.getData();
        boolean valid = d.get(0) == 1;
        int coils = d.get(1);
        boolean ignited = d.get(2) == 1;
        int mk = d.get(3);
        int fuelA = d.get(4);
        int fuelB = d.get(5);
        int kfe = d.get(6);
        int outKfe = d.get(7);

        int ringCol = valid ? 0xFF4ADE80 : 0xFFEF4444;
        gg.drawString(font, "RING: " + coils + "/16 " + (valid ? "OK" : "INC"), leftPos + 36, topPos + 22, ringCol, false);
        gg.drawString(font, "PLASMA: " + mk + " MK", leftPos + 36, topPos + 33, ignited ? 0xFFE879F9 : 0xFF94A3B8, false);
        gg.drawString(font, "OUT: " + outKfe + " kFE/t", leftPos + 36, topPos + 44, 0xFF22D3EE, false);
        gg.drawString(font, "BUF: " + kfe + " kFE", leftPos + 36, topPos + 55, 0xFFFACC15, false);

        // Fuel A & B bars
        gg.fill(leftPos + 36, topPos + 68, leftPos + 96, topPos + 74, 0xFF1E293B);
        int wA = Math.round(60 * Mth.clamp(fuelA / 16000.0f, 0.0f, 1.0f));
        if (wA > 0) gg.fill(leftPos + 36, topPos + 68, leftPos + 36 + wA, topPos + 74, 0xFF38BDF8);

        gg.fill(leftPos + 36, topPos + 77, leftPos + 96, topPos + 83, 0xFF1E293B);
        int wB = Math.round(60 * Mth.clamp(fuelB / 16000.0f, 0.0f, 1.0f));
        if (wB > 0) gg.fill(leftPos + 36, topPos + 77, leftPos + 36 + wB, topPos + 83, 0xFF4ADE80);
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
