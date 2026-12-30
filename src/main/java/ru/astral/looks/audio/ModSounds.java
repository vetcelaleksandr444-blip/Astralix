package ru.astral.looks.audio;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

public class ModSounds {
    public static void headbandEquip(Player p) {
        play(p, SoundEvents.ANVIL_LAND, 0.45f, 1.8f);
        play(p, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.7f, 1.4f);
        play(p, SoundEvents.ARMOR_EQUIP_NETHERITE, 1.0f, 1.1f);
    }

    public static void gemAbsorb(Player p) {
        play(p, SoundEvents.BEACON_ACTIVATE, 1.0f, 1.4f);
        play(p, SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.9f, 0.75f);
    }

    public static void cloakActivate(Player p) {
        play(p, SoundEvents.ENDER_DRAGON_GROWL, 0.9f, 0.7f);
        play(p, SoundEvents.BLAZE_SHOOT, 1.0f, 0.85f);
        play(p, SoundEvents.BEACON_POWER_SELECT, 1.0f, 0.9f);
    }

    public static void cloneSummon(Player p) {
        play(p, SoundEvents.FIREWORK_ROCKET_BLAST, 0.9f, 1.3f);
        play(p, SoundEvents.ENDERMAN_TELEPORT, 0.8f, 1.25f);
    }

    public static void sageEyeToggle(Player p) {
        play(p, SoundEvents.CONDUIT_ACTIVATE, 1.0f, 1.2f);
        play(p, SoundEvents.AMETHYST_BLOCK_CHIME, 1.0f, 1.05f);
    }

    private static void play(Player p, SoundEvent event, float vol, float pitch) {
        p.level().playSound(null, p.blockPosition(), event, SoundSource.PLAYERS, vol, pitch);
    }
}
