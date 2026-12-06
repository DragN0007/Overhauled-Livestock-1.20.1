package com.dragn0007.dragnlivestock.items.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MagnifyingGlassItem extends Item {
    public MagnifyingGlassItem() {super(new Item.Properties().stacksTo(1).durability(120));}

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player pPlayer, LivingEntity pInteractionTarget, InteractionHand pUsedHand) {
        if (!pPlayer.isCreative()) {
            stack.setDamageValue(stack.getDamageValue() + 1);
            if (stack.getDamageValue() > stack.getMaxDamage() - 1) stack.shrink(1);
        }
        return InteractionResult.sidedSuccess(pPlayer.level().isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        pTooltipComponents.add(Component.translatable("tooltip.dragnlivestock.mag_glass.tooltip").withStyle(ChatFormatting.GOLD));
    }
}
