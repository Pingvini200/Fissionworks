package com.pingvini200.fissionworks.client.hologram;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * In-world 3D multiblock holographic projection renderer (Sodium + Iris compatible):
 * - Missing blocks: color-coded translucent hologram cube + crisp wireframe + floating 3D block icon inside!
 * - Wrong blocks: pulsing bright red wireframe & shell warning!
 * - Correctly placed blocks: automatically hidden so finished sections stay clean.
 */
public final class HologramRenderer {
    private HologramRenderer() {}

    private record GhostDraw(BlockPos pos, Block block, int rgb, boolean wrong, boolean aimed) {}

    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;

        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null || mc.player == null || !HologramManager.isActiveIn(level)) return;

        MultiblockBlueprint blueprint = HologramManager.getActiveBlueprint();
        BlockPos anchor = HologramManager.getAnchorPos();
        if (blueprint == null || anchor == null) return;

        // Keep completion timer ticking
        HologramManager.Progress progress = HologramManager.evaluate(level);
        if (!HologramManager.isActiveIn(level)) return;

        HologramManager.TargetedCell targeted = HologramManager.findLookedAtCell(level, mc.player);
        BlockPos playerPos = mc.player.blockPosition();

        List<GhostDraw> draws = new ArrayList<>();
        for (Map.Entry<BlockPos, MultiblockBlueprint.Entry> e : blueprint.blocks().entrySet()) {
            BlockPos worldPos = anchor.offset(e.getKey());
            if (worldPos.distSqr(playerPos) > 64 * 64) continue;

            Block expected = e.getValue().block();
            BlockState current = level.getBlockState(worldPos);
            if (current.is(expected)) continue;

            boolean wrong = !current.isAir() && !current.canBeReplaced();
            boolean aimed = targeted != null && worldPos.equals(targeted.worldPos());
            draws.add(new GhostDraw(worldPos, expected, e.getValue().colorRgb(), wrong, aimed));
        }

        if (draws.isEmpty() && !progress.isComplete()) return;

        PoseStack poseStack = event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();

        float timeSec = (System.currentTimeMillis() % 60_000L) / 1000.0f;
        float pulse = 0.5f + 0.5f * (float) Math.sin(timeSec * 6.0f);
        float spinDeg = (timeSec * 45.0f) % 360.0f;
        float bob = 0.03f * (float) Math.sin(timeSec * 3.2f);

        poseStack.pushPose();
        poseStack.translate(-cam.x, -cam.y, -cam.z);

        // Pass 1: Miniature 3D block preview inside each missing slot (instantly recognizable!)
        var itemRenderer = mc.getItemRenderer();
        for (GhostDraw g : draws) {
            if (g.wrong) continue;
            poseStack.pushPose();
            poseStack.translate(g.pos.getX() + 0.5, g.pos.getY() + 0.5 + bob, g.pos.getZ() + 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(spinDeg));
            float scale = g.aimed ? 0.58f : 0.48f;
            poseStack.scale(scale, scale, scale);
            itemRenderer.renderStatic(
                    new ItemStack(g.block),
                    ItemDisplayContext.FIXED,
                    LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    buffer,
                    level,
                    0
            );
            poseStack.popPose();
        }
        buffer.endBatch();

        // Pass 2: Translucent glowing hologram shell cubes
        VertexConsumer filledConsumer = buffer.getBuffer(RenderType.debugFilledBox());
        for (GhostDraw g : draws) {
            float r, gr, b, a;
            double pad;
            if (g.wrong) {
                r = 1.0f;
                gr = 0.12f;
                b = 0.12f;
                a = 0.24f + pulse * 0.16f;
                pad = -0.015;
            } else {
                r = ((g.rgb >> 16) & 0xFF) / 255.0f;
                gr = ((g.rgb >> 8) & 0xFF) / 255.0f;
                b = (g.rgb & 0xFF) / 255.0f;
                a = g.aimed ? 0.30f : 0.15f;
                pad = 0.04;
            }
            double x = g.pos.getX();
            double y = g.pos.getY();
            double z = g.pos.getZ();
            LevelRenderer.addChainedFilledBoxVertices(
                    poseStack, filledConsumer,
                    x + pad, y + pad, z + pad,
                    x + 1.0 - pad, y + 1.0 - pad, z + 1.0 - pad,
                    r, gr, b, a
            );
        }
        buffer.endBatch(RenderType.debugFilledBox());

        // Pass 3: Crisp glowing holographic wireframe outlines
        VertexConsumer lineConsumer = buffer.getBuffer(RenderType.lines());
        for (GhostDraw g : draws) {
            float r, gr, b, a;
            double pad;
            if (g.wrong) {
                r = 1.0f;
                gr = 0.2f;
                b = 0.2f;
                a = 0.95f;
                pad = -0.015;
            } else {
                r = ((g.rgb >> 16) & 0xFF) / 255.0f;
                gr = ((g.rgb >> 8) & 0xFF) / 255.0f;
                b = (g.rgb & 0xFF) / 255.0f;
                if (g.aimed) {
                    r = Math.min(1.0f, r + 0.25f);
                    gr = Math.min(1.0f, gr + 0.25f);
                    b = Math.min(1.0f, b + 0.25f);
                }
                a = g.aimed ? 1.0f : 0.80f;
                pad = 0.03;
            }
            double x = g.pos.getX();
            double y = g.pos.getY();
            double z = g.pos.getZ();
            LevelRenderer.renderLineBox(
                    poseStack, lineConsumer,
                    x + pad, y + pad, z + pad,
                    x + 1.0 - pad, y + 1.0 - pad, z + 1.0 - pad,
                    r, gr, b, a
            );
        }
        buffer.endBatch(RenderType.lines());

        poseStack.popPose();
    }
}
