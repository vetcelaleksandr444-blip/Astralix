package ru.astral.looks.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import ru.astral.looks.audio.ModSounds;
import ru.astral.looks.data.PlayerChakraData;
import ru.astral.looks.item.EclipseTetherItem;
import ru.astral.looks.item.ShiftGlassItem;

import java.util.function.Supplier;

public class UseAbilityPacket {
    private final int abilityId; // 1=Z, 2=X(Cloak), 3=C(Clone), 4=F(Rasengan), 5=R(Sage Eye)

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

        PlayerChakraData.State st = PlayerChakraData.get(player.getUUID());
        ItemStack held = player.getMainHandItem();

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
            }
            case 3 -> {
                Zombie clone = EntityType.ZOMBIE.create(player.level());
                if (clone != null) {
                    clone.moveTo(player.getX() + 1.2, player.getY(), player.getZ(), player.getYRot(), 0);
                    clone.setSilent(true);
                    player.level().addFreshEntity(clone);
                }
                ModSounds.cloneSummon(player);
            }
            case 4 -> {
                st.rasenganPhase = 1;
                st.rasenganTicks = 30;
            }
            case 5 -> {
                st.sageEyeActive = !st.sageEyeActive;
                ModSounds.sageEyeToggle(player);
            }
            default -> { }
        }
        ctx.setPacketHandled(true);
    }
}
