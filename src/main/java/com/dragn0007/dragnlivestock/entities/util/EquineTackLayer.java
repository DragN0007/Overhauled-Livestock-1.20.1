package com.dragn0007.dragnlivestock.entities.util;


import com.dragn0007.dragnlivestock.LivestockOverhaul;
import com.dragn0007.dragnlivestock.items.LOItems;
import com.dragn0007.dragnlivestock.items.custom.*;
import com.dragn0007.dragnlivestock.util.LOTags;
import com.dragn0007.dragnlivestock.util.LivestockOverhaulClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HorseArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SaddleItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public class EquineTackLayer<T extends AbstractOMount & GeoEntity> extends GeoRenderLayer<T> {
    private static final String HORSE = "textures/entity/horse/";

    public EquineTackLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        Player player = Minecraft.getInstance().player;
        boolean atCullDistance = animatable.distanceToSqr(player) > LivestockOverhaulClientConfig.CULL_LAYERS_DISTANCE.get();
        if ((atCullDistance && !animatable.isVehicle()) || LivestockOverhaulClientConfig.DISABLE_TACK.get()) return;

        ItemStack saddle = animatable.getSaddleItem();
        ItemStack decor = animatable.getDecorItem();
        ItemStack armor = ((List<ItemStack>) animatable.getArmorSlots()).get(2);
        if (saddle.isEmpty() && armor.isEmpty() && decor.isEmpty()) return;

        // saddle
        if (saddle.getItem() instanceof SaddleItem saddleItem && !animatable.isWearingHarness()) {
            draw(lo(HORSE + "tack/" + saddleItem + ".png"), poseStack, animatable, bufferSource, partialTick, packedLight);
        }

        // armor
        if (!armor.isEmpty()) {
            ResourceLocation armorTexture = armorTexture(armor);
            if (armorTexture == null) return;
            draw(armorTexture, poseStack, animatable, bufferSource, partialTick, packedLight);
        }

        // blanket
        if (!decor.isEmpty() && !(decor.getItem() instanceof CaparisonItem)) {
            ResourceLocation blanketTexture = armor.isEmpty()
                    ? blanketTexture(decor)
                    : blanketUnderArmorTexture(decor, armor, animatable);
            if (blanketTexture != null) {
                draw(blanketTexture, poseStack, animatable, bufferSource, partialTick, packedLight);
            }
        }
    }

    // armor slot texture (null if unknown)
    private static ResourceLocation armorTexture(ItemStack armor) {
        Item item = armor.getItem();
        if (item == LOItems.OBSIDIAN_HORSE_ARMOR.get()) {
            return new ResourceLocation("medievalembroidery", HORSE + "armor/obsidian_horse_armor.png");
        } else if (item == LOItems.MINIMAL_OBSIDIAN_HORSE_ARMOR.get()) {
            return new ResourceLocation("medievalembroidery", HORSE + "armor/minimal_obsidian_horse_armor.png");
        } else if (item == LOItems.RIOT_HORSE_ARMOR.get()) {
            return new ResourceLocation("deadlydinos", HORSE + "armor/riot_horse_armor.png");
        } else if (item instanceof HorseArmorItem || item instanceof LightHorseArmorItem) {
            return lo(HORSE + "armor/" + item + ".png");
        } else if (item instanceof RumpStrapItem || item instanceof CaparisonItem) {
            return new ResourceLocation("medievalembroidery", HORSE + "caparison/" + item + ".png");
        } else if (armor.is(LOTags.Items.COSMETICS) || item instanceof HarnessItem) {
            return lo(HORSE + "tack/" + item + ".png");
        }
        return null;
    }

    // blanket (no armor)
    private static ResourceLocation blanketTexture(ItemStack decor) {
        String color = blanketColor(decor);
        if (decor.is(LOTags.Items.CARPET_BLANKETS)) {
            return lo(HORSE + "carpet/classic/" + color + ".png");
        } else if (decor.is(LOTags.Items.MEDIEVAL_BLANKETS)) {
            return lo(HORSE + "carpet/medieval/" + color + ".png");
        } else if (decor.is(LOTags.Items.MODERN_BLANKETS)) {
            return lo(HORSE + "carpet/modern/" + color + ".png");
        } else if (decor.is(LOTags.Items.RACING_BLANKETS)) {
            return lo(HORSE + "carpet/racing/" + color + ".png");
        } else if (decor.is(LOTags.Items.WESTERN_BLANKETS)) {
            return lo(HORSE + "carpet/western/" + color + ".png");
        } else if (decor.is(LOTags.Items.SPECIAL_BLANKETS)) {
            return lo(HORSE + "carpet/special/" + decor.getItem() + ".png");
        }
        return null;
    }

    // blanket (under armor)
    private static ResourceLocation blanketUnderArmorTexture(ItemStack decor, ItemStack armor, AbstractOMount animatable) {
        Item decorItem = decor.getItem();
        Item armorItem = armor.getItem();

        // don't show blanket if caparison, rump strap, cosmetic, riot armor, or harness equipped
        if (decorItem instanceof RumpStrapItem || decorItem instanceof CosmeticsItem) return null;
        if (armorItem instanceof CaparisonItem || armorItem instanceof RumpStrapItem) return null;
        if (armorItem == LOItems.RIOT_HORSE_ARMOR.get() || animatable.isWearingHarness()) return null;

        String color = blanketColor(decor);
        boolean coloredBlanket = decorItem instanceof BlanketItem || decor.is(LOTags.Items.CARPET_BLANKETS);

        if (armorItem == Items.LEATHER_HORSE_ARMOR) {
            return coloredBlanket ? lo(HORSE + "armor/leather/" + color + ".png") : null;
        } else if (armorItem == LOItems.MINIMAL_LEATHER_HORSE_ARMOR.get()) {
            return coloredBlanket ? lo(HORSE + "armor/leather/" + color + "_minimal.png") : null;
        } else if (decor.is(LOTags.Items.CARPET_BLANKETS) || decor.is(LOTags.Items.MEDIEVAL_BLANKETS) || decor.is(LOTags.Items.MODERN_BLANKETS)
                || decor.is(LOTags.Items.RACING_BLANKETS) || decor.is(LOTags.Items.WESTERN_BLANKETS)) {
            return lo(HORSE + "armor/carpet/" + color + ".png");
        } else if (decorItem instanceof BlanketItem) {
            // special blankets: only the first word of the name is used (american_western_blanket -> american)
            String firstWord = decorItem.toString().replaceAll("_.+", "");
            return lo(HORSE + "armor/carpet/special/" + firstWord + "_armor_blanket.png");
        }
        return null;
    }

    // dye color of blanket/carpet ("" if none)
    private static String blanketColor(ItemStack decor) {
        String color = "";
        if (decor.getItem() instanceof BlanketItem blanketItem) {
            color = blanketItem.getColor().toString();
        }
        if (decor.is(LOTags.Items.CARPET_BLANKETS)) {
            color = ((WoolCarpetBlock) Block.byItem(decor.getItem())).getColor().toString();
        }
        return color;
    }

    // redraw again with one more texture on top (basically add a layer)
    private void draw(ResourceLocation texture, PoseStack poseStack, T animatable, MultiBufferSource bufferSource, float partialTick, int packedLight) {
        RenderType cutout = RenderType.entityCutout(texture);
        getRenderer().reRender(getDefaultBakedModel(animatable), poseStack, bufferSource, animatable, cutout,
                bufferSource.getBuffer(cutout), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }

    private static ResourceLocation lo(String path) {
        return new ResourceLocation(LivestockOverhaul.MODID, path);
    }
}
