package ru.astral.looks.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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

public class SageEyeLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation WHITE = new ResourceLocation(AstralLooks.MOD_ID, "textures/misc/white.png");

    public SageEyeLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        PlayerChakraData.State st = PlayerChakraData.get(player.getUUID());
        if (!st.sageEyeActive) return;

        poseStack.pushPose();
        getParentModel().head.translateAndRotate(poseStack);
        Matrix4f m = poseStack.last().pose();

        VertexConsumer vc = buffer.getBuffer(RenderType.eyes(WHITE));
        float z = -0.251f;

        quad(vc, m, -0.24f, -0.14f, z, -0.12f, -0.14f, z, -0.12f, -0.22f, z, -0.24f, -0.22f, z, 220, 50, 20, 220);
        quad(vc, m,  0.12f, -0.14f, z,  0.24f, -0.14f, z,  0.24f, -0.22f, z,  0.12f, -0.22f, z, 220, 50, 20, 220);

        quad(vc, m, -0.19f, -0.16f, z - 0.002f, -0.14f, -0.16f, z - 0.002f, -0.14f, -0.20f, z - 0.002f, -0.19f, -0.20f, z - 0.002f, 255, 195, 25, 255);
        quad(vc, m,  0.14f, -0.16f, z - 0.002f,  0.19f, -0.16f, z - 0.002f,  0.19f, -0.20f, z - 0.002f,  0.14f, -0.20f, z - 0.002f, 255, 195, 25, 255);

        float pulse = 0.34f + (float) Math.sin(ageInTicks * 0.18f) * 0.04f;
        VertexConsumer aura = buffer.getBuffer(RenderType.entityTranslucentEmissive(WHITE));
        quad(aura, m, -pulse, pulse, -pulse, pulse, pulse, -pulse, pulse, pulse, pulse, -pulse, pulse, pulse, 255, 190, 40, 85);

        poseStack.popPose();
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float z0,
                             float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3,
                             int r, int g, int b, int a) {
        vc.vertex(m, x0, y0, z0).color(r, g, b, a).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(0, 0, 1).endVertex();
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(0, 0, 1).endVertex();
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(0, 0, 1).endVertex();
        vc.vertex(m, x3, y3, z3).color(r, g, b, a).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(0, 0, 1).endVertex();
    }
}
