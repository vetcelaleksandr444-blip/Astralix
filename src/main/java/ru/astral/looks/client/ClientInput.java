package ru.astral.looks.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;
import ru.astral.looks.data.PlayerChakraData;
import ru.astral.looks.item.EclipseTetherItem;
import ru.astral.looks.item.ShiftGlassItem;
import ru.astral.looks.network.Net;
import ru.astral.looks.network.UseAbilityPacket;

public class ClientInput {
    public static final KeyMapping ABILITY_Z = new KeyMapping("key.astrallooks.ability_z", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "key.categories.astrallooks");
    public static final KeyMapping ABILITY_X = new KeyMapping("key.astrallooks.ability_x", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.categories.astrallooks");
    public static final KeyMapping ABILITY_C = new KeyMapping("key.astrallooks.ability_c", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, "key.categories.astrallooks");
    public static final KeyMapping ABILITY_F = new KeyMapping("key.astrallooks.ability_f", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F, "key.categories.astrallooks");
    public static final KeyMapping ABILITY_R = new KeyMapping("key.astrallooks.ability_r", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.astrallooks");

    public static void register(IEventBus modBus) {
        modBus.addListener(ClientInput::onRegisterKeys);
        MinecraftForge.EVENT_BUS.register(ClientInput.class);
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(ABILITY_Z);
        event.register(ABILITY_X);
        event.register(ABILITY_C);
        event.register(ABILITY_F);
        event.register(ABILITY_R);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;

        PlayerChakraData.State st = PlayerChakraData.get(mc.player.getUUID());
        if (st.rasenganPhase == 1) {
            st.rasenganTicks--;
            if (st.rasenganTicks <= 0) {
                st.rasenganPhase = 2;
                st.rasenganTicks = 60;
            }
        } else if (st.rasenganPhase == 2) {
            st.rasenganTicks--;
            if (st.rasenganTicks <= 0) {
                st.rasenganPhase = 0;
            }
        }
        if (st.visualEffectTicks > 0) {
            st.visualEffectTicks--;
        }

        while (ABILITY_Z.consumeClick()) {
            var held = mc.player.getMainHandItem().getItem();
            if ((held instanceof EclipseTetherItem || held instanceof ShiftGlassItem)
                    && !mc.player.getCooldowns().isOnCooldown(held)) {
                Net.sendToServer(new UseAbilityPacket(1));
            }
        }
        while (ABILITY_X.consumeClick()) {
            st.cloakActive = !st.cloakActive;
            if (st.tails == 0) st.tails = 1;
            Net.sendToServer(new UseAbilityPacket(2));
        }
        while (ABILITY_C.consumeClick()) {
            Net.sendToServer(new UseAbilityPacket(3));
        }
        while (ABILITY_F.consumeClick()) {
            st.rasenganPhase = 1;
            st.rasenganTicks = 30;
            Net.sendToServer(new UseAbilityPacket(4));
        }
        while (ABILITY_R.consumeClick()) {
            st.sageEyeActive = !st.sageEyeActive;
            Net.sendToServer(new UseAbilityPacket(5));
        }
    }
}
