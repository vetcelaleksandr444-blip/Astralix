package ru.astral.looks.item;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public class ShiftGlassItem extends Item {
    private static final Map<UUID, Integer> GRIT_STACKS = new WeakHashMap<>();
    private static final Map<UUID, Boolean> ASH_MODE = new WeakHashMap<>();

    public ShiftGlassItem(Properties props) {
        super(props);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && !player.level().isClientSide) {
            ServerLevel serverLevel = (ServerLevel) player.level();
            UUID id = player.getUUID();
            int stacks = Math.min(5, GRIT_STACKS.getOrDefault(id, 0) + 1);
            GRIT_STACKS.put(id, stacks);

            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            BlockParticleOption sandOption = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
            serverLevel.sendParticles(sandOption, target.getX(), target.getY() + 1.0, target.getZ(), 14, 0.35, 0.5, 0.35, 0.02);

            if (stacks >= 3) {
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
            }
            if (stacks == 5) {
                float missingHpRatio = 1.0f - (target.getHealth() / Math.max(1.0f, target.getMaxHealth()));
                target.hurt(player.level().damageSources().magic(), 6.0f + missingHpRatio * 10.0f);
                serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0, target.getZ(), 8, 0.6, 0.4, 0.6, 0.05);
                player.level().playSound(null, target.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 0.8f);
                GRIT_STACKS.put(id, 0);
                player.displayClientMessage(Component.literal("§6Shift Glass: §eРазлом 5/5!"), true);
            } else {
                player.displayClientMessage(Component.literal("§6Shift Glass: §eСтаки " + stacks + "/5"), true);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            ServerLevel serverLevel = (ServerLevel) level;
            boolean nextAsh = !ASH_MODE.getOrDefault(player.getUUID(), false);
            ASH_MODE.put(player.getUUID(), nextAsh);

            if (nextAsh) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0));
                serverLevel.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.5, 0.5, 0.5, 0.03);
                level.playSound(null, player.blockPosition(), SoundEvents.SAND_BREAK, SoundSource.PLAYERS, 0.9f, 0.9f);
                player.displayClientMessage(Component.literal("§8Shift Glass: Режим Золы (Сопротивление)"), true);
            } else {
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 120, 1));
                serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.5, 0.5, 0.5, 0.04);
                level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 1.2f);
                player.displayClientMessage(Component.literal("§eShift Glass: Режим Кварца (Спешка)"), true);
            }
            player.getCooldowns().addCooldown(this, 40);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void triggerSandVortex(Player player) {
        Level level = player.level();
        if (level.isClientSide) return;
        ServerLevel serverLevel = (ServerLevel) level;

        Vec3 p = player.position();
        serverLevel.sendParticles(ParticleTypes.CLOUD, p.x, p.y + 0.8, p.z, 55, 2.5, 1.2, 2.5, 0.06);
        level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.8f, 1.3f);

        List<LivingEntity> mobs = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(7.0),
                e -> e != player && e.isAlive());

        for (LivingEntity mob : mobs) {
            mob.removeAllEffects();
            mob.hurt(level.damageSources().cactus(), 6.0f);
            mob.push(0.0, 0.4, 0.0);
        }
        player.displayClientMessage(Component.literal("§6Shift Glass: §eВихрь (Z) — задето " + mobs.size()), true);
    }
}
