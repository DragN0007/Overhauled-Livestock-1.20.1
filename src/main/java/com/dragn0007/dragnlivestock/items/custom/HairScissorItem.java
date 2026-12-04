package com.dragn0007.dragnlivestock.items.custom;

import com.dragn0007.dragnlivestock.entities.horse.OHorse;
import com.dragn0007.dragnlivestock.entities.unicorn.Unicorn;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class HairScissorItem extends Item {
   public HairScissorItem() {super(new Item.Properties().stacksTo(1).durability(35));}

   @Override
   public InteractionResult interactLivingEntity(ItemStack stack, Player pPlayer, LivingEntity entity, InteractionHand pUsedHand) {
      if (entity instanceof OHorse || entity instanceof Unicorn) {
         stack.setDamageValue(stack.getDamageValue() + 1);
         if (stack.getDamageValue() > stack.getMaxDamage() - 1) stack.shrink(1);
         return InteractionResult.CONSUME;
      } else {
         return super.interactLivingEntity(stack, pPlayer, entity, pUsedHand);
      }
   }

   @Override
   public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
      pTooltipComponents.add(Component.translatable("tooltip.dragnlivestock.for_horses.tooltip").withStyle(ChatFormatting.GOLD));
   }
}