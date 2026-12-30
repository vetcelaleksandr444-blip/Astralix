package ru.astral.looks.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.astral.looks.AstralLooks;
import ru.astral.looks.client.render.RasenganRenderer;
import ru.astral.looks.data.PlayerChakraData;

@Mod.EventBusSubscriber(modid = AstralLooks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer player)) return;
        PlayerChakraData.State st = PlayerChakraData.get(player.getUUID());
        PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();

        float time = player.tickCount + event.getPartialTick();
        if (st.rasenganPhase == 1) {
            model.rightArm.xRot = -1.4f;
            model.leftArm.xRot = -1.2f + (float) Math.sin(time * 0.9f) * 0.35f;
            model.leftArm.yRot = (float) Math.cos(time * 0.9f) * 0.35f;
        } else if (st.rasenganPhase == 2) {
            model.rightArm.xRot = -1.55f;
            model.rightArm.yRot = 0.0f;
        }

        if (st.rasenganPhase > 0) {
            PoseStack ps = event.getPoseStack();
            ps.pushPose();
            model.rightArm.translateAndRotate(ps);
            ps.translate(0.0f, 0.60f, -0.15f);
            RasenganRenderer.renderSphere(ps, event.getMultiBufferSource(), time, 0.24f);
            ps.popPose();
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        PlayerChakraData.State st = PlayerChakraData.get(mc.player.getUUID());
        if (st.rasenganPhase <= 0) return;

        PoseStack ps = event.getPoseStack();
        ps.pushPose();
        ps.translate(0.32f, -0.24f, -0.68f);
        float time = mc.player.tickCount + event.getPartialTick();
        RasenganRenderer.renderSphere(ps, event.getMultiBufferSource(), time, 0.16f);
        ps.popPose();
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        PlayerChakraData.State st = PlayerChakraData.get(mc.player.getUUID());
        Vec3 cam = event.getCamera().getPosition();
        float time = mc.player.tickCount + event.getPartialTick();

        RasenganRenderer.renderStrikeEffects(event.getPoseStack(), mc.renderBuffers().bufferSource(),
                st, cam.x, cam.y, cam.z, time);
    }
}
