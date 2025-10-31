package com.example.boundingboxmod;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashSet;
import java.util.Set;

public class BoundingBoxRenderer {

    public static final Set<BlockPos> activeBoxes = new HashSet<>();

    private static final double RADIUS = 24.0;

    private static final RenderStateShard.TransparencyStateShard TRANSLUCENT_TRANSPARENCY =
            new RenderStateShard.TransparencyStateShard(
                    "translucent",
                    () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.defaultBlendFunc();
                    },
                    RenderSystem::disableBlend
            );

    private static final RenderStateShard.WriteMaskStateShard CUSTOM_COLOR_DEPTH_WRITE =
            new RenderStateShard.WriteMaskStateShard(true, true);

    

    private static final RenderType TRANSLUCENT_FILL = RenderType.create(
            "bounding_box_fill",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            256,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorShader))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(CUSTOM_COLOR_DEPTH_WRITE)
                    .setCullState(new RenderStateShard.CullStateShard(false))
                    .createCompositeState(true)
    );

    @SubscribeEvent
    public static void onRenderWorld(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || activeBoxes.isEmpty() || mc.level == null) return;

        PoseStack poseStack = event.getPoseStack();
        var camera = mc.gameRenderer.getMainCamera();

        double camX = camera.getPosition().x;
        double camY = camera.getPosition().y;
        double camZ = camera.getPosition().z;

        poseStack.pushPose();
        poseStack.translate(-camX, -camY, -camZ);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        var bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer buffer = bufferSource.getBuffer(TRANSLUCENT_FILL);

        for (BlockPos pos : activeBoxes) {
            double x1 = pos.getX() - RADIUS;
            double z1 = pos.getZ() - RADIUS;
            double x2 = pos.getX() + RADIUS + 1; // [min,max)  (exclusive max)
            double z2 = pos.getZ() + RADIUS + 1;
            double minY = mc.level.getMinBuildHeight();
            double maxY = mc.level.getMaxBuildHeight();

            renderWalls(poseStack, buffer, x1, minY, z1, x2, maxY, z2,
                    1.0f, 0.0f, 0.0f, 0.25f);
        }

        bufferSource.endBatch(TRANSLUCENT_FILL);
        RenderSystem.disableBlend();
        poseStack.popPose();
    }


    private static void renderWalls(PoseStack poseStack, VertexConsumer buffer,
                                    double x1, double y1, double z1,
                                    double x2, double y2, double z2,
                                    float r, float g, float b, float a) {
        var matrix = poseStack.last().pose();

        //wall 1 (x1 -> x2 at z1)
        buffer.vertex(matrix, (float) x1, (float) y1, (float) z1).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, (float) x2, (float) y1, (float) z1).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, (float) x2, (float) y2, (float) z1).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, (float) x1, (float) y2, (float) z1).color(r, g, b, a).endVertex();

        // wall 1 (x2 -> x1 at z2)
        buffer.vertex(matrix, (float) x2, (float) y1, (float) z2).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, (float) x1, (float) y1, (float) z2).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, (float) x1, (float) y2, (float) z2).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, (float) x2, (float) y2, (float) z2).color(r, g, b, a).endVertex();

        //wall 3 (z2 -> z1 at x1)
        buffer.vertex(matrix, (float) x1, (float) y1, (float) z2).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, (float) x1, (float) y1, (float) z1).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, (float) x1, (float) y2, (float) z1).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, (float) x1, (float) y2, (float) z2).color(r, g, b, a).endVertex();

        //wall 4 (z1 -> z2 at x2)
        buffer.vertex(matrix, (float) x2, (float) y1, (float) z1).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, (float) x2, (float) y1, (float) z2).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, (float) x2, (float) y2, (float) z2).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, (float) x2, (float) y2, (float) z1).color(r, g, b, a).endVertex();
    }
}
