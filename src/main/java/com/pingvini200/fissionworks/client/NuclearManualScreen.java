package com.pingvini200.fissionworks.client;

import com.pingvini200.fissionworks.client.hologram.HologramManager;
import com.pingvini200.fissionworks.client.hologram.MultiblockBlueprint;
import com.pingvini200.fissionworks.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Interactive 5-chapter Nuclear Engineer's Handbook with hoverable multiblock blueprints
 * and 1-click 3D in-world holographic projections!
 */
public class NuclearManualScreen extends Screen {
    private static final int TOTAL_PAGES = 5;
    private static final int PANEL_W = 308;
    private static final int PANEL_H = 216;

    private int page;
    private Button prevButton;
    private Button nextButton;
    private Button projectButton;
    private Button clearButton;

    private static final String[][] RBMK_SAMPLE = {
            {"A", "R", "B", "R", "A"},
            {"R", "F", "M", "F", "R"},
            {"B", "M", "C", "M", "B"},
            {"R", "F", "M", "F", "R"},
            {"A", "R", "B", "R", "A"}
    };

    private static final String[][] TOKAMAK_SAMPLE = {
            {"M", "M", "M", "M", "M"},
            {"M", ".", ".", ".", "M"},
            {"M", ".", "T", ".", "M"},
            {"M", ".", ".", ".", "M"},
            {"M", "M", "M", "M", "M"}
    };

    public NuclearManualScreen() {
        this(0);
    }

    public NuclearManualScreen(int startPage) {
        super(Component.translatable("item.fissionworks.nuclear_manual"));
        this.page = Math.max(0, Math.min(TOTAL_PAGES - 1, startPage));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_W) / 2;
        int top = (this.height - PANEL_H) / 2;

        prevButton = addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            if (page > 0) {
                page--;
                updateButtons();
            }
        }).bounds(left + 10, top + PANEL_H - 26, 26, 18).build());

        nextButton = addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            if (page < TOTAL_PAGES - 1) {
                page++;
                updateButtons();
            }
        }).bounds(left + PANEL_W - 36, top + PANEL_H - 26, 26, 18).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(left + PANEL_W / 2 - 34, top + PANEL_H - 26, 68, 18).build());

        projectButton = addRenderableWidget(Button.builder(
                Component.translatable("gui.fissionworks.manual.project"),
                b -> {
                    MultiblockBlueprint bp = blueprintForPage(page);
                    if (bp != null) {
                        HologramManager.projectInFrontOfPlayer(bp);
                        onClose();
                    }
                }
        ).bounds(left + 194, top + PANEL_H - 52, 104, 18).build());

        clearButton = addRenderableWidget(Button.builder(
                Component.translatable("gui.fissionworks.manual.clear_hologram"),
                b -> {
                    HologramManager.clear(true);
                    updateButtons();
                }
        ).bounds(left + 10, top + PANEL_H - 52, 106, 18).build());

        updateButtons();
    }

    private @Nullable MultiblockBlueprint blueprintForPage(int p) {
        return switch (p) {
            case 2 -> MultiblockBlueprint.RBMK_5X5;
            case 3 -> MultiblockBlueprint.STEAM_LOOP;
            case 4 -> MultiblockBlueprint.TOKAMAK_5X5;
            default -> null;
        };
    }

    private void updateButtons() {
        if (prevButton != null) prevButton.active = page > 0;
        if (nextButton != null) nextButton.active = page < TOTAL_PAGES - 1;
        if (projectButton != null) {
            boolean hasBp = blueprintForPage(page) != null;
            projectButton.visible = hasBp;
            projectButton.active = hasBp;
        }
        if (clearButton != null) {
            boolean active = HologramManager.isActive();
            clearButton.visible = active;
            clearButton.active = active;
        }
    }

    @Override
    public void renderBackground(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        // Blur the 3D world ONCE before drawing our crisp industrial frame
        super.renderBackground(gg, mouseX, mouseY, partialTick);

        int left = (this.width - PANEL_W) / 2;
        int top = (this.height - PANEL_H) / 2;

        gg.fill(left - 2, top - 2, left + PANEL_W + 2, top + PANEL_H + 2, 0xFFF59E0B);
        gg.fill(left, top, left + PANEL_W, top + PANEL_H, 0xFF0F172A);
        gg.fill(left, top, left + PANEL_W, top + 22, 0xFF1E293B);
        gg.fill(left, top + 22, left + PANEL_W, top + 24, 0xFF38BDF8);
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        super.render(gg, mouseX, mouseY, partialTick);

        int left = (this.width - PANEL_W) / 2;
        int top = (this.height - PANEL_H) / 2;

        Component titleComp = Component.translatable("manual.fissionworks.page" + page + ".title");
        gg.drawString(this.font, titleComp, left + 10, top + 7, 0xFFF8FAFC, true);
        String pageStr = (page + 1) + " / " + TOTAL_PAGES;
        gg.drawString(this.font, pageStr, left + PANEL_W - 36, top + 7, 0xFFFACC15, false);

        boolean hasDiagram = blueprintForPage(page) != null;
        Component body = Component.translatable("manual.fissionworks.page" + page + ".body");
        int textMaxW = hasDiagram ? 176 : (PANEL_W - 20);
        List<FormattedCharSequence> lines = this.font.split(body, textMaxW);
        int y = top + 30;
        int bottomLimit = top + PANEL_H - (HologramManager.isActive() ? 58 : 34);
        for (FormattedCharSequence line : lines) {
            if (y > bottomLimit) break;
            gg.drawString(this.font, line, left + 10, y, 0xFFE2E8F0, false);
            y += 10;
        }

        List<Component> hoverTooltip = null;
        int gx = left + 202;
        int gy = top + 40;

        if (page == 2) {
            hoverTooltip = renderRbmkDiagram(gg, gx, gy, mouseX, mouseY);
        } else if (page == 3) {
            hoverTooltip = renderSteamLoopDiagram(gg, gx, gy + 14, mouseX, mouseY);
        } else if (page == 4) {
            hoverTooltip = renderTokamakDiagram(gg, gx, gy, mouseX, mouseY);
        }

        if (hoverTooltip != null) {
            gg.renderComponentTooltip(this.font, hoverTooltip, mouseX, mouseY);
        }
    }

    private @Nullable List<Component> renderRbmkDiagram(GuiGraphics gg, int gx, int gy, int mouseX, int mouseY) {
        gg.drawCenteredString(this.font, "5x5 RBMK", gx + 42, gy - 11, 0xFF38BDF8);
        List<Component> hovered = null;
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
                boolean over = mouseX >= cx && mouseX < cx + 16 && mouseY >= cy && mouseY < cy + 16;
                gg.fill(cx, cy, cx + 16, cy + 16, over ? 0xFFFFFFFF : col);
                if (over) gg.fill(cx + 1, cy + 1, cx + 15, cy + 15, col);
                gg.drawCenteredString(this.font, cell, cx + 8, cy + 4, 0xFFFFFFFF);
                if (over) {
                    Block block = switch (cell) {
                        case "F" -> ModBlocks.RBMK_FUEL_ROD.get();
                        case "M" -> ModBlocks.RBMK_MODERATOR.get();
                        case "C" -> ModBlocks.RBMK_CONTROL_ROD.get();
                        case "R" -> ModBlocks.RBMK_REFLECTOR.get();
                        case "B" -> ModBlocks.RBMK_BOILER.get();
                        default -> ModBlocks.RBMK_ABSORBER.get();
                    };
                    hovered = List.of(
                            block.getName().copy().withStyle(ChatFormatting.AQUA),
                            Component.translatable("gui.fissionworks.manual.hover_hint").withStyle(ChatFormatting.GRAY)
                    );
                }
            }
        }
        // Console indicator right below center
        int conX = gx + 2 * 17;
        int conY = gy + 5 * 17 + 2;
        boolean overCon = mouseX >= conX && mouseX < conX + 16 && mouseY >= conY && mouseY < conY + 14;
        gg.fill(conX, conY, conX + 16, conY + 14, overCon ? 0xFFFFFFFF : 0xFFEAB308);
        if (overCon) gg.fill(conX + 1, conY + 1, conX + 15, conY + 13, 0xFFEAB308);
        gg.drawCenteredString(this.font, "P", conX + 8, conY + 3, 0xFF0F172A);
        if (overCon) {
            hovered = List.of(ModBlocks.RBMK_CONSOLE.get().getName().copy().withStyle(ChatFormatting.GOLD));
        }

        gg.drawString(this.font, "F:4 M:4 C:1 B:4", gx - 2, gy + 104, 0xFF94A3B8, false);
        gg.drawString(this.font, "R:8 A:4 P:Console", gx - 2, gy + 114, 0xFF94A3B8, false);
        return hovered;
    }

    private @Nullable List<Component> renderSteamLoopDiagram(GuiGraphics gg, int gx, int gy, int mouseX, int mouseY) {
        gg.drawCenteredString(this.font, "STEAM LOOP", gx + 42, gy - 14, 0xFF38BDF8);
        Block[] blocks = {
                ModBlocks.RBMK_BOILER.get(),
                ModBlocks.STEAM_TURBINE.get(),
                ModBlocks.COOLING_TOWER.get()
        };
        String[] labels = {"B", "T", "C"};
        int[] colors = {0xFF0D9488, 0xFFEA580C, 0xFF0284C7};
        List<Component> hovered = null;

        for (int i = 0; i < 3; i++) {
            int cx = gx + i * 30;
            int cy = gy + 12;
            boolean over = mouseX >= cx && mouseX < cx + 22 && mouseY >= cy && mouseY < cy + 22;
            gg.fill(cx, cy, cx + 22, cy + 22, over ? 0xFFFFFFFF : colors[i]);
            if (over) gg.fill(cx + 1, cy + 1, cx + 21, cy + 21, colors[i]);
            gg.drawCenteredString(this.font, labels[i], cx + 11, cy + 7, 0xFFFFFFFF);
            if (i < 2) {
                gg.drawCenteredString(this.font, ">", cx + 26, cy + 7, 0xFFFACC15);
            }
            if (over) {
                hovered = List.of(blocks[i].getName().copy().withStyle(ChatFormatting.AQUA));
            }
        }
        gg.drawString(this.font, "B = Boiler", gx + 4, gy + 48, 0xFF94A3B8, false);
        gg.drawString(this.font, "T = Turbine (FE)", gx + 4, gy + 59, 0xFF94A3B8, false);
        gg.drawString(this.font, "C = Cooling Tower", gx + 4, gy + 70, 0xFF94A3B8, false);
        return hovered;
    }

    private @Nullable List<Component> renderTokamakDiagram(GuiGraphics gg, int gx, int gy, int mouseX, int mouseY) {
        gg.drawCenteredString(this.font, "5x5 TOKAMAK", gx + 42, gy - 11, 0xFFE879F9);
        List<Component> hovered = null;
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                String cell = TOKAMAK_SAMPLE[r][c];
                int col = switch (cell) {
                    case "M" -> 0xFF0284C7;
                    case "T" -> 0xFFC026D3;
                    default -> 0xFF1E293B;
                };
                int cx = gx + c * 17;
                int cy = gy + r * 17;
                boolean over = mouseX >= cx && mouseX < cx + 16 && mouseY >= cy && mouseY < cy + 16;
                gg.fill(cx, cy, cx + 16, cy + 16, over ? 0xFFFFFFFF : col);
                if (over) gg.fill(cx + 1, cy + 1, cx + 15, cy + 15, col);
                int txtCol = cell.equals(".") ? 0xFF475569 : 0xFFFFFFFF;
                gg.drawCenteredString(this.font, cell, cx + 8, cy + 4, txtCol);
                if (over && !cell.equals(".")) {
                    Block b = cell.equals("T") ? ModBlocks.TOKAMAK_CORE.get() : ModBlocks.FUSION_MAGNET.get();
                    hovered = List.of(
                            b.getName().copy().withStyle(cell.equals("T") ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.AQUA),
                            Component.translatable("gui.fissionworks.manual.hover_hint").withStyle(ChatFormatting.GRAY)
                    );
                }
            }
        }
        gg.drawString(this.font, "T = Core (Center)", gx - 2, gy + 92, 0xFFE879F9, false);
        gg.drawString(this.font, "M = 16x Magnets", gx - 2, gy + 103, 0xFF38BDF8, false);
        gg.drawString(this.font, "(Same Y, incl. corners)", gx - 6, gy + 114, 0xFF94A3B8, false);
        return hovered;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
