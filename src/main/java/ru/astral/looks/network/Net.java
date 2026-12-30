package ru.astral.looks.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.astral.looks.AstralLooks;
import ru.astral.looks.data.PlayerChakraData;

public class Net {
    private static final String PROTOCOL = "1";
    private static int packetId = 0;

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AstralLooks.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    public static void register() {
        CHANNEL.messageBuilder(UseAbilityPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(UseAbilityPacket::encode)
                .decoder(UseAbilityPacket::decode)
                .consumerMainThread(UseAbilityPacket::handle)
                .add();

        CHANNEL.messageBuilder(SyncChakraPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncChakraPacket::encode)
                .decoder(SyncChakraPacket::decode)
                .consumerMainThread(SyncChakraPacket::handle)
                .add();
    }

    public static void sendToServer(UseAbilityPacket msg) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), msg);
    }

    public static void syncPlayerToTracking(ServerPlayer player) {
        PlayerChakraData.State st = PlayerChakraData.get(player.getUUID());
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new SyncChakraPacket(player.getUUID(), st));
    }
}
