package ru.astral.looks.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.astral.looks.audio.ModSounds;

public class ShinobiHeadbandItem extends ArmorItem {
    public ShinobiHeadbandItem(Properties props) {
        super(ArmorMaterials.NETHERITE, Type.HELMET, props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        InteractionResultHolder<ItemStack> res = super.use(level, player, hand);
        if (!level.isClientSide) ModSounds.headbandEquip(player);
        return res;
    }
}
