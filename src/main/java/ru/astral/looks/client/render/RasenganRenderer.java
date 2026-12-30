package ru.astral.looks.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import ru.astral.looks.AstralLooks;
import ru.astral.looks.data.PlayerChakraData;

public class RasenganRenderer {
    private static final ResourceLocation WHITE = new ResourceLocation(AstralLooks.MOD_ID, "textures/misc/white.png");

    public static void renderSphere(PoseStack poseStack, MultiBufferSource buffer, float ageInTicks, float scale) {
        poseStack.pushPose();
        float pulse = scale * (1.0f + 0.14f * (float) Math.sin(ageInTicks * 0.65f));
        Matrix4f m = poseStack.last().pose();

        VertexConsumer core = buffer.getBuffer(RenderType.eyes(WHITE));
        VertexConsumer shell = buffer.getBuffer(RenderType.entityTranslucentEmissive(WHITE));
        VertexConsumer lightning = buffer.getBuffer(RenderType.lightning());

        drawBox(core, m, -pulse * 0.5f, pulse * 0.5f, 220, 248, 255, 255);
        drawBox(shell, m, -pulse, pulse, 0, 190, 255, 160);

        for (int i = 0; i < 3; i++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.XP.rotation(ageInTicks * 0.32f * (i + 1)));
            poseStack.mulPose(Axis.YP.rotation(ageInTicks * 0.27f * (i + 1)));
            poseStack.mulPose(Axis.ZP.rotation(ageInTicks * 0.21f * (i + 1)));
            drawRing(lightning, poseStack.last().pose(), pulse * (1.2f + i * 0.18f), 110, 220, 255, 210);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    public static void renderStrikeEffects(PoseStack poseStack, MultiBufferSource buffer,
                                           PlayerChakraData.State st, double camX, double camY, double camZ, float ageInTicks) {
        if (st.visualEffectTicks <= 0 || st.visualEffectType == 0) return;

        float progress = 1.0f - (st.visualEffectTicks / 24.0f);
        int alpha = Math.max(0, (int) ((1.0f - progress) * 210));

        poseStack.pushPose();
        poseStack.translate(st.fxX - camX, st.fxY - camY, st.fxZ - camZ);

        if (st.visualEffectType == 4) {
            float radius = 0.8f + progress * 2.4f;
            drawCylinderY(buffer.getBuffer(RenderType.eyes(WHITE)), poseStack.last().pose(), radius * 0.45f, 28f, 255, 230, 120, 255);
            drawCylinderY(buffer.getBuffer(RenderType.entityTranslucentEmissive(WHITE)), poseStack.last().pose(), radius, 28f, 0, 200, 255, alpha);
            drawRing(buffer.getBuffer(RenderType.lightning()), poseStack.last().pose(), radius * 2.2f, 120, 240, 255, alpha);
        } else if (st.visualEffectType == 9) {
            VertexConsumer disc = buffer.getBuffer(RenderType.lightning());
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(-90f));
            drawRing(disc, poseStack.last().pose(), 2.5f + progress * 1.5f, 170, 90, 255, 230);
            poseStack.popPose();

            drawBeamZ(buffer.getBuffer(RenderType.eyes(WHITE)), poseStack.last().pose(), 0.7f, 30f, 35, 10, 55, 255);
            drawBeamZ(buffer.getBuffer(RenderType.entityTranslucentEmissive(WHITE)), poseStack.last().pose(), 2.5f, 30f, 120, 50, 255, alpha);
            drawZigZagLightning(buffer.getBuffer(RenderType.lightning()), poseStack.last().pose(), 30f, ageInTicks);
        }

        poseStack.popPose();
    }

    private static void drawBox(VertexConsumer vc, Matrix4f m, float min, float max, int r, int g, int b, int a) {
        vc.vertex(m, min, min, max).color(r, g, b, a).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 0, 1).endVertex();
        vc.vertex(m, max, min, max).color(r, g, b, a).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 0, 1).endVertex();
        vc.vertex(m, max, max, max).color(r, g, b, a).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 0, 1).endVertex();
        vc.vertex(m, min, max, max).color(r, g, b, a).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 0, 1).endVertex();
    }

    private static void drawRing(VertexConsumer vc, Matrix4f m, float radius, int r, int g, int b, int a) {
        int segs = 24;
        for (int i = 0; i < segs; i++) {
            double a0 = (Math.PI * 2 * i) / segs;
            double a1 = (Math.PI * 2 * (i + 1)) / segs;
            vc.vertex(m, (float) (Math.cos(a0) * radius), (float) (Math.sin(a0) * radius), 0).color(r, g, b, a).endVertex();
            vc.vertex(m, (float) (Math.cos(a1) * radius), (float) (Math.sin(a1) * radius), 0).color(r, g, b, a).endVertex();
        }
    }

    private static void drawCylinderY(VertexConsumer vc, Matrix4f m, float radius, float height, int r, int g, int b, int a) {
        drawBox(vc, m, -radius, radius, r, g, b, a);
        vc.vertex(m, 0, 0, 0).color(r, g, b, a).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 1, 0).endVertex();
        vc.vertex(m, 0, height, 0).color(r, g, b, a).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 1, 0).endVertex();
    }

    private static void drawBeamZ(VertexConsumer vc, Matrix4f m, float radius, float length, int r, int g, int b, int a) {
        drawBox(vc, m, -radius, radius, r, g, b, a);
        vc.vertex(m, 0, 0, 0).color(r, g, b, a).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 0, 1).endVertex();
        vc.vertex(m, 0, 0, length).color(r, g, b, a).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 0, 1).endVertex();
    }

    private static void drawZigZagLightning(VertexConsumer vc, Matrix4f m, float length, float age) {
        int steps = 15;
        for (int i = 0; i < steps; i++) {
            float z0 = (length / steps) * i;
            float z1 = (length / steps) * (i + 1);
            float x0 = (float) Math.sin(age * 0.9f + i * 1.7f) * 1.4f;
            float y0 = (float) Math.cos(age * 0.8f + i * 1.3f) * 1.4f;
            float x1 = (float) Math.sin(age * 0.9f + (i + 1) * 1.7f) * 1.4f;
            float y1 = (float) Math.cos(age * 0.8f + (i + 1) * 1.3f) * 1.4f;
            vc.vertex(m, x0, y0, z0).color(180, 140, 255, 255).endVertex();
            vc.vertex(m, x1, y1, z1).color(180, 140, 255, 255).endVertex();
        }
    }
}
