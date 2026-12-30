package ru.astral.looks.network;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import ru.astral.looks.audio.ModSounds;
import ru.astral.looks.data.PlayerChakraData;
import ru.astral.looks.item.EclipseTetherItem;
import ru.astral.looks.item.ShiftGlassItem;

import java.util.function.Supplier;

public class UseAbilityPacket {
    private final int abilityId;

    public UseAbilityPacket(int abilityId) {
        this.abilityId = abilityId;
    }

    public static void encode(UseAbilityPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.abilityId);
    }

    public static UseAbilityPacket decode(FriendlyByteBuf buf) {
        return new UseAbilityPacket(buf.readInt());
    }

    public static void handle(UseAbilityPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ServerPlayer player = ctx.getSender();
        if (player == null) return;

        ctx.enqueueWork(() -> {
            PlayerChakraData.State st = PlayerChakraData.get(player.getUUID());
            ItemStack held = player.getMainHandItem();
            ServerLevel sl = (ServerLevel) player.level();

            switch (msg.abilityId) {
                case 1 -> {
                    if (held.getItem() instanceof EclipseTetherItem) {
                        EclipseTetherItem.triggerWebField(player);
                        player.getCooldowns().addCooldown(held.getItem(), 200);
                    } else if (held.getItem() instanceof ShiftGlassItem) {
                        ShiftGlassItem.triggerSandVortex(player);
                        player.getCooldowns().addCooldown(held.getItem(), 180);
                    }
                }
                case 2 -> {
                    st.cloakActive = !st.cloakActive;
                    if (st.tails == 0) st.tails = 1;
                    ModSounds.cloakActivate(player);
                    sl.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0, player.getZ(),
                            25, 0.5, 0.7, 0.5, 0.05);
                    player.displayClientMessage(Component.literal(st.cloakActive
                            ? "§6Покров хвостов: §eВКЛ (" + st.tails + " хвостов)"
                            : "§7Покров хвостов: ВЫКЛ"), true);
                    Net.syncPlayerToTracking(player);
                }
                case 3 -> {
                    ArmorStand clone = new ArmorStand(sl, player.getX() + 1.2, player.getY(), player.getZ());
                    clone.setCustomName(Component.literal("§bКлон " + player.getName().getString()));
                    clone.setCustomNameVisible(true);
                    clone.setShowArms(true);
                    clone.setYRot(player.getYRot());
                    sl.addFreshEntity(clone);
                    sl.sendParticles(ParticleTypes.CLOUD, clone.getX(), clone.getY() + 1.0, clone.getZ(),
                            20, 0.4, 0.6, 0.4, 0.05);
                    ModSounds.cloneSummon(player);
                    player.displayClientMessage(Component.literal("§bПризван Теневой Клон!"), true);
                }
                case 4 -> {
                    st.rasenganPhase = 1;
                    st.rasenganTicks = 30;
                    player.displayClientMessage(Component.literal("§bРасенган: закрутка чакры..."), true);
                    Net.syncPlayerToTracking(player);
                }
                case 5 -> {
                    st.sageEyeActive = !st.sageEyeActive;
                    ModSounds.sageEyeToggle(player);
                    sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.6, player.getZ(),
                            16, 0.4, 0.3, 0.4, 0.02);
                    player.displayClientMessage(Component.literal(st.sageEyeActive
                            ? "§6Глаз Отшельника: §eВКЛ"
                            : "§7Глаз Отшельника: ВЫКЛ"), true);
                    Net.syncPlayerToTracking(player);
                }
                default -> { }
            }
        });
        ctx.setPacketHandled(true);
    }
}
