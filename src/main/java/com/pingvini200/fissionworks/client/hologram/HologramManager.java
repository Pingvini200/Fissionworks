package com.pingvini200.fissionworks.client.hologram;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Client-side controller for the active in-world 3D multiblock holographic projection.
 */
public final class HologramManager {
    private static @Nullable MultiblockBlueprint activeBlueprint;
    private static @Nullable BlockPos anchorPos;
    private static @Nullable ResourceKey<Level> dimension;
    private static long completedAtMs = 0L;

    public record Progress(int correct, int wrong, int total) {
        public boolean isComplete() {
            return total > 0 && correct == total && wrong == 0;
        }
    }

    public record TargetedCell(BlockPos worldPos, Block expectedBlock, boolean isWrongBlock) {}

    private HologramManager() {}

    public static boolean isActive() {
        return activeBlueprint != null && anchorPos != null;
    }

    public static boolean isActiveIn(@Nullable Level level) {
        if (!isActive() || level == null) return false;
        if (dimension != null && !dimension.equals(level.dimension())) return false;
        return true;
    }

    public static @Nullable MultiblockBlueprint getActiveBlueprint() {
        return activeBlueprint;
    }

    public static @Nullable BlockPos getAnchorPos() {
        return anchorPos;
    }

    public static long getCompletedAtMs() {
        return completedAtMs;
    }

    public static void toggle(MultiblockBlueprint blueprint, BlockPos anchor) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        if (activeBlueprint == blueprint && anchor.equals(anchorPos) && mc.level.dimension().equals(dimension)) {
            clear(true);
            return;
        }

        activeBlueprint = blueprint;
        anchorPos = anchor.immutable();
        dimension = mc.level.dimension();
        completedAtMs = 0L;

        mc.player.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.85f, 1.25f);
        mc.player.displayClientMessage(
                Component.translatable("message.fissionworks.hologram.enabled",
                                Component.translatable(blueprint.titleKey()))
                        .withStyle(ChatFormatting.AQUA),
                true
        );
    }

    public static void projectInFrontOfPlayer(MultiblockBlueprint blueprint) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        Direction facing = mc.player.getDirection();
        int dist = blueprint.type() == MultiblockBlueprint.Type.STEAM_LOOP ? 3 : 4;
        BlockPos anchor = mc.player.blockPosition().relative(facing, dist);
        toggle(blueprint, anchor);
    }

    public static void clear(boolean notifyPlayer) {
        activeBlueprint = null;
        anchorPos = null;
        dimension = null;
        completedAtMs = 0L;

        if (notifyPlayer) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                mc.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.6f, 0.9f);
                mc.player.displayClientMessage(
                        Component.translatable("message.fissionworks.hologram.cleared")
                                .withStyle(ChatFormatting.GRAY),
                        true
                );
            }
        }
    }

    public static Progress evaluate(Level level) {
        if (!isActiveIn(level) || activeBlueprint == null || anchorPos == null) {
            return new Progress(0, 0, 0);
        }
        int correct = 0;
        int wrong = 0;
        int total = activeBlueprint.totalBlocks();

        for (Map.Entry<BlockPos, MultiblockBlueprint.Entry> e : activeBlueprint.blocks().entrySet()) {
            BlockPos worldPos = anchorPos.offset(e.getKey());
            BlockState st = level.getBlockState(worldPos);
            Block expected = e.getValue().block();
            if (st.is(expected)) {
                correct++;
            } else if (!st.isAir() && !st.canBeReplaced()) {
                wrong++;
            }
        }

        Progress progress = new Progress(correct, wrong, total);
        if (progress.isComplete()) {
            if (completedAtMs == 0L) {
                completedAtMs = System.currentTimeMillis();
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    mc.player.playSound(SoundEvents.PLAYER_LEVELUP, 0.8f, 1.2f);
                }
            } else if (System.currentTimeMillis() - completedAtMs > 3500L) {
                clear(false);
            }
        } else {
            completedAtMs = 0L;
        }
        return progress;
    }

    /**
     * Raycasts along the player's crosshair to identify which missing/wrong hologram block they are aiming at.
     */
    public static @Nullable TargetedCell findLookedAtCell(Level level, Player player) {
        if (!isActiveIn(level) || activeBlueprint == null || anchorPos == null) return null;

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();

        for (double dist = 0.4; dist <= 7.5; dist += 0.15) {
            Vec3 p = eye.add(look.scale(dist));
            BlockPos bp = BlockPos.containing(p);
            BlockPos rel = bp.subtract(anchorPos);
            MultiblockBlueprint.Entry entry = activeBlueprint.blocks().get(rel);
            if (entry != null) {
                BlockState st = level.getBlockState(bp);
                Block expected = entry.block();
                if (!st.is(expected)) {
                    boolean wrong = !st.isAir() && !st.canBeReplaced();
                    return new TargetedCell(bp, expected, wrong);
                }
            }
        }
        return null;
    }
}
