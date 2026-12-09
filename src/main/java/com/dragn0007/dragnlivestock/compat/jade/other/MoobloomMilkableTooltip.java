package com.dragn0007.dragnlivestock.compat.jade.other;

import com.dragn0007.dragnlivestock.LivestockOverhaul;
import com.dragn0007.dragnlivestock.entities.cow.moobloom.Moobloom;
import com.dragn0007.dragnlivestock.util.LivestockOverhaulCommonConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class MoobloomMilkableTooltip implements IEntityComponentProvider {
    public MoobloomMilkableTooltip() {}

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor entityAccessor, IPluginConfig iPluginConfig) {
        if (LivestockOverhaulCommonConfig.QUALITY.get()) {
            if (entityAccessor.getEntity() instanceof Moobloom animal && entityAccessor.getEntity().getClass() == Moobloom.class) {
                if (!animal.wasMilked() && !animal.isMale() && !animal.isBaby()) {
                    if (animal.getPlantType() > 12) tooltip.add(Component.translatable("tooltip.dragnlivestock.milk_ready.tooltip").withStyle(ChatFormatting.GREEN));
                }
            }
        }
    }
    @Override
    public ResourceLocation getUid() {return new ResourceLocation(LivestockOverhaul.MODID, "o_tooltips");}
}
