package ru.astral.looks.network;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;
import ru.astral.looks.data.PlayerChakraData;

import java.util.UUID;
import java.util.function.Supplier;

public class SyncChakraPacket {
    private final UUID playerId;
    private final int tails;
    private final boolean cloakActive;
    private final boolean sageEyeActive;
    private final int rasenganPhase;
    private final int rasenganTicks;
    private final int fxType;
    private final int fxTicks;
    private final double fxX;
    private final double fxY;
    private final double fxZ;

    public SyncChakraPacket(UUID playerId, PlayerChakraData.State st) {
        this.playerId = playerId;
        this.tails = st.tails;
        this.cloakActive = st.cloakActive;
        this.sageEyeActive = st.sageEyeActive;
        this.rasenganPhase = st.rasenganPhase;
        this.rasenganTicks = st.rasenganTicks;
        this.fxType = st.visualEffectType;
        this.fxTicks = st.visualEffectTicks;
        this.fxX = st.fxX;
        this.fxY = st.fxY;
        this.fxZ = st.fxZ;
    }

    private SyncChakraPacket(UUID playerId, int tails, boolean cloakActive, boolean sageEyeActive,
                             int rasenganPhase, int rasenganTicks, int fxType, int fxTicks,
                             double fxX, double fxY, double fxZ) {
        this.playerId = playerId;
        this.tails = tails;
        this.cloakActive = cloakActive;
        this.sageEyeActive = sageEyeActive;
        this.rasenganPhase = rasenganPhase;
        this.rasenganTicks = rasenganTicks;
        this.fxType = fxType;
        this.fxTicks = fxTicks;
        this.fxX = fxX;
        this.fxY = fxY;
        this.fxZ = fxZ;
    }

    public static void encode(SyncChakraPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.playerId);
        buf.writeInt(msg.tails);
        buf.writeBoolean(msg.cloakActive);
        buf.writeBoolean(msg.sageEyeActive);
        buf.writeInt(msg.rasenganPhase);
        buf.writeInt(msg.rasenganTicks);
        buf.writeInt(msg.fxType);
        buf.writeInt(msg.fxTicks);
        buf.writeDouble(msg.fxX);
        buf.writeDouble(msg.fxY);
        buf.writeDouble(msg.fxZ);
    }

    public static SyncChakraPacket decode(FriendlyByteBuf buf) {
        return new SyncChakraPacket(
                buf.readUUID(),
                buf.readInt(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble()
        );
    }

    public static void handle(SyncChakraPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;
            Entity entity = mc.level.getPlayerByUUID(msg.playerId);
            if (!(entity instanceof Player)) return;

            PlayerChakraData.State st = PlayerChakraData.get(msg.playerId);
            st.tails = msg.tails;
            st.cloakActive = msg.cloakActive;
            st.sageEyeActive = msg.sageEyeActive;
            st.rasenganPhase = msg.rasenganPhase;
            st.rasenganTicks = msg.rasenganTicks;
            st.visualEffectType = msg.fxType;
            st.visualEffectTicks = msg.fxTicks;
            st.fxX = msg.fxX;
            st.fxY = msg.fxY;
            st.fxZ = msg.fxZ;
        });
        ctx.setPacketHandled(true);
    }
}
