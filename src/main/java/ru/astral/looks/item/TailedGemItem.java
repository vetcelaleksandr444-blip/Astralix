package ru.astral.looks.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.astral.looks.audio.ModSounds;
import ru.astral.looks.data.PlayerChakraData;
import ru.astral.looks.network.Net;

public class TailedGemItem extends Item {
    private final int tailCount;

    public TailedGemItem(int tailCount, Properties props) {
        super(props);
        this.tailCount = Math.max(1, Math.min(9, tailCount));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            PlayerChakraData.State st = PlayerChakraData.get(player.getUUID());
            st.tails = Math.max(st.tails, tailCount);
            ModSounds.gemAbsorb(player);
            player.displayClientMessage(Component.literal("§6Хвостатая чакра: §e" + st.tails + " хвостов"), true);
            if (player instanceof ServerPlayer sp) Net.syncPlayerToTracking(sp);
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
