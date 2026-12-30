package ru.astral.looks.server;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.astral.looks.AstralLooks;
import ru.astral.looks.data.PlayerChakraData;
import ru.astral.looks.network.Net;

@Mod.EventBusSubscriber(modid = AstralLooks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ServerSyncEvents {
    @SubscribeEvent
    public static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            Net.syncPlayerToTracking(sp);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            Net.syncPlayerToTracking(sp);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        PlayerChakraData.State oldSt = PlayerChakraData.get(event.getOriginal().getUUID());
        PlayerChakraData.State newSt = PlayerChakraData.get(event.getEntity().getUUID());
        newSt.copyFrom(oldSt);
        if (event.getEntity() instanceof ServerPlayer sp) {
            Net.syncPlayerToTracking(sp);
        }
    }
}
