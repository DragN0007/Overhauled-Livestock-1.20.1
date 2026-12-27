package com.dragn0007.dragnlivestock.compat.jade;

import com.dragn0007.dragnlivestock.LivestockOverhaul;
import com.dragn0007.dragnlivestock.util.LivestockOverhaulClientConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class HoldShiftTooltip implements IEntityComponentProvider {
    private static KeyMapping detailsKey;

    public HoldShiftTooltip() {}

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor entityAccessor, IPluginConfig iPluginConfig) {
        if (entityAccessor.showDetails()) return;

        KeyMapping key = getDetailsKey();
        if (key != null && key.isUnbound() || !LivestockOverhaulClientConfig.REQUIRE_INFO_KEY.get()) return;

        Component keyName = key != null ? key.getTranslatedKeyMessage() : Component.literal("Shift");
        tooltip.add(Component.translatable("tooltip.dragnlivestock.shift.tooltip", keyName));
    }

    private static KeyMapping getDetailsKey() {
        if (detailsKey == null) {
            for (KeyMapping mapping : Minecraft.getInstance().options.keyMappings) {
                if (mapping.getName().equals("key.jade.show_details")) {
                    detailsKey = mapping;
                    break;
                }
            }
        }
        return detailsKey;
    }

    @Override
    public ResourceLocation getUid() {return new ResourceLocation(LivestockOverhaul.MODID, "o_tooltips");}
}
