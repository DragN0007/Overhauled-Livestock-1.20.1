package com.dragn0007.dragnlivestock.items.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class UtilityKnifeItem extends Item {
    public UtilityKnifeItem() {super(new Item.Properties().stacksTo(1).durability(64));}

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {return stack.getDamageValue() < stack.getMaxDamage() - 1;}

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        ItemStack copiedStack = stack.copy();
        copiedStack.setDamageValue(stack.getDamageValue() + 1);
        return copiedStack;
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        pTooltipComponents.add(Component.translatable("tooltip.dragnlivestock.utility_knife.tooltip").withStyle(ChatFormatting.GOLD));
    }
}