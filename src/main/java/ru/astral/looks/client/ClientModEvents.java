package ru.astral.looks.client;

import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.astral.looks.AstralLooks;
import ru.astral.looks.client.render.SageEyeLayer;
import ru.astral.looks.client.render.TailsLayer;

@Mod.EventBusSubscriber(modid = AstralLooks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        attachToSkin(event.getSkin("default"));
        attachToSkin(event.getSkin("slim"));
    }

    private static void attachToSkin(PlayerRenderer renderer) {
        if (renderer != null) {
            renderer.addLayer(new TailsLayer(renderer));
            renderer.addLayer(new SageEyeLayer(renderer));
        }
    }
}
