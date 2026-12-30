package ru.astral.looks.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import ru.astral.looks.AstralLooks;
import ru.astral.looks.data.PlayerChakraData;

public class TailsLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation WHITE = new ResourceLocation(AstralLooks.MOD_ID, "textures/misc/white.png");

    public TailsLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        PlayerChakraData.State st = PlayerChakraData.get(player.getUUID());
        if (!st.cloakActive || st.tails <= 0) return;

        int count = Math.min(9, st.tails);
        VertexConsumer coreVc = buffer.getBuffer(RenderType.eyes(WHITE));
        VertexConsumer shellVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(WHITE));

        for (int i = 0; i < count; i++) {
            poseStack.pushPose();
            getParentModel().body.translateAndRotate(poseStack);
            float spread = count == 1 ? 0f : (i - (count - 1) / 2.0f) * (95.0f / (count - 1));
            poseStack.translate(0.0f, 0.75f, 0.16f);
            poseStack.mulPose(Axis.YP.rotationDegrees(spread));

            int segments = 7;
            for (int s = 0; s < segments; s++) {
                float t = s / (float) segments;
                float sway = (float) Math.sin(ageInTicks * 0.14f + i * 0.9f + s * 0.55f) * 0.14f;
                poseStack.translate(sway, -0.14f, 0.09f - t * 0.03f);
                float r = 0.13f * (1.0f - t * 0.7f);

                drawCube(poseStack.last().pose(), coreVc, -r, -r, -r, r, r, r,
                        255, 210, 60, 255, LightTexture.FULL_BRIGHT);
                drawCube(poseStack.last().pose(), shellVc, -r * 1.3f, -r * 1.3f, -r * 1.3f,
                        r * 1.3f, r * 1.3f, r * 1.3f, 255, 80, 0, 170, LightTexture.FULL_BRIGHT);
            }
            poseStack.popPose();
        }
    }

    private static void drawCube(Matrix4f m, VertexConsumer vc, float x0, float y0, float z0,
                                 float x1, float y1, float z1, int r, int g, int b, int a, int light) {
        quad(vc, m, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r, g, b, a, light);
        quad(vc, m, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, r, g, b, a, light);
        quad(vc, m, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, r, g, b, a, light);
        quad(vc, m, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r, g, b, a, light);
        quad(vc, m, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, r, g, b, a, light);
        quad(vc, m, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r, g, b, a, light);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float z0,
                             float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3,
                             int r, int g, int b, int a, int light) {
        vc.vertex(m, x0, y0, z0).color(r, g, b, a).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x3, y3, z3).color(r, g, b, a).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light).normal(0, 1, 0).endVertex();
    }
}
