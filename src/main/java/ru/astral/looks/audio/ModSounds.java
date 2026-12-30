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

    public static void rasenganCastTick(Player p, int tick, int maxTicks) {
        float pitch = 1.0f + (tick / (float) Math.max(1, maxTicks));
        if (tick % 6 == 0) {
            play(p, SoundEvents.TRIDENT_RIPTIDE_3, 0.45f, Math.min(2.0f, pitch));
            play(p, SoundEvents.BEACON_AMBIENT, 0.55f, Math.min(2.0f, pitch));
        }
    }

    public static void rasenganDash(Player p) {
        play(p, SoundEvents.ELYTRA_FLYING, 1.0f, 1.35f);
        play(p, SoundEvents.PHANTOM_FLAP, 0.9f, 1.2f);
    }

    public static void rasenganHitBase(Player p) {
        play(p, SoundEvents.GENERIC_EXPLODE, 1.0f, 1.2f);
    }

    public static void rasenganHitFourth(Player p) {
        play(p, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.2f, 1.0f);
        play(p, SoundEvents.BEACON_POWER_SELECT, 1.0f, 1.5f);
    }

    public static void rasenganHitNinth(Player p) {
        play(p, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.2f, 0.8f);
        play(p, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.2f, 0.7f);
        play(p, SoundEvents.FIRE_AMBIENT, 1.1f, 0.9f);
        play(p, SoundEvents.WARDEN_SONIC_BOOM, 1.0f, 0.85f);
    }

    public static void sageEyeToggle(Player p) {
        play(p, SoundEvents.CONDUIT_ACTIVATE, 1.0f, 1.2f);
        play(p, SoundEvents.AMETHYST_BLOCK_CHIME, 1.0f, 1.05f);
    }

    private static void play(Player p, SoundEvent event, float vol, float pitch) {
        p.level().playSound(null, p.blockPosition(), event, SoundSource.PLAYERS, vol, pitch);
    }
}
