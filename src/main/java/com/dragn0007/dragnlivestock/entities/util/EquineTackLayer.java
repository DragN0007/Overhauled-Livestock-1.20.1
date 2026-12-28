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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Draws saddles, armor and blankets on horses, unicorns, donkeys, mules and caribou.
// They all use the horse tack textures (textures/entity/horse/...).
// Horses and unicorns add their own extras (caparisons in the decor slot, hair flowers, brands) by overriding the hooks below.
//
// Modders adding tack: textures are found from the item's registry name, so name your texture the same as your item.
//  - saddles (SaddleItem):          textures/entity/horse/tack/<item>.png        (also add it to the dragnlivestock:saddle tag)
//  - armor (HorseArmorItem or LightHorseArmorItem): textures/entity/horse/armor/<item>.png
//  - caparisons and rump straps:    medievalembroidery:textures/entity/horse/caparison/<item>.png
//  - special blankets (BlanketItem): textures/entity/horse/carpet/special/<item>.png (also add it to dragnlivestock:special_blankets)
//    Under armor, only the first word of the name is used: american_western_blanket -> armor/carpet/special/american_armor_blanket.png

@OnlyIn(Dist.CLIENT)
public class EquineTackLayer<T extends AbstractOMount & GeoEntity> extends GeoRenderLayer<T> {
    protected static final String HORSE = "textures/entity/horse/";
    private static final Map<Item, ResourceLocation> SADDLES = new HashMap<>();
    private static final Map<Item, ResourceLocation> CAPARISONS = new HashMap<>();
    private static final Map<Item, ResourceLocation> ARMOR = new HashMap<>();
    private static final Map<Item, ResourceLocation> BLANKETS = new HashMap<>();
    private static final Map<Item, Map<Item, ResourceLocation>> UNDER_ARMOR = new HashMap<>();

    private boolean hairFlowers = false;

    public EquineTackLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    // draw hair flowers on top
    public EquineTackLayer<T> withHairFlowers() {
        this.hairFlowers = true;
        return this;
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
        if (saddle.isEmpty() && armor.isEmpty() && decor.isEmpty() && !hasExtras(animatable)) return;

        // saddle
        if (saddle.getItem() instanceof SaddleItem saddleItem && !animatable.isWearingHarness()) {
            draw(SADDLES.computeIfAbsent(saddleItem, i -> lo(HORSE + "tack/" + i + ".png")), poseStack, animatable, bufferSource, partialTick, packedLight);
        }

        // caparisons / rump straps (decor slot)
        if (drawsCaparisonsInDecorSlot() && (decor.getItem() instanceof CaparisonItem || decor.getItem() instanceof RumpStrapItem)) {
            draw(CAPARISONS.computeIfAbsent(decor.getItem(), i -> new ResourceLocation("medievalembroidery", HORSE + "caparison/" + i + ".png")), poseStack, animatable, bufferSource, partialTick, packedLight);
        }

        // armor
        if (!armor.isEmpty()) {
            ResourceLocation armorTexture = ARMOR.computeIfAbsent(armor.getItem(), i -> armorTexture(armor));
            if (armorTexture == null) return;
            draw(armorTexture, poseStack, animatable, bufferSource, partialTick, packedLight);
        }

        // blanket
        if (!decor.isEmpty() && !(decor.getItem() instanceof CaparisonItem)) {
            ResourceLocation blanketTexture = armor.isEmpty()
                    ? BLANKETS.computeIfAbsent(decor.getItem(), i -> blanketTexture(decor))
                    : blanketUnderArmorTexture(decor, armor, animatable);
            if (blanketTexture != null) {
                draw(blanketTexture, poseStack, animatable, bufferSource, partialTick, packedLight);
            }
        }

        drawExtras(poseStack, animatable, bufferSource, partialTick, packedLight);
    }

    // -- horse/unicorn specific hooks --

    // true if this animal can have something drawn even with no saddle, armor or decor
    protected boolean hasExtras(T animatable) {
        return hairFlowers && animatable.getFlowerItem().is(LOTags.Items.HAIR_FLOWERS);
    }

    // true if caparisons and rump straps in the decor slot are drawn
    protected boolean drawsCaparisonsInDecorSlot() {
        return false;
    }

    // anything drawn after the blanket
    protected void drawExtras(PoseStack poseStack, T animatable, MultiBufferSource bufferSource, float partialTick, int packedLight) {
        if (hairFlowers) {
            drawHairFlowers(poseStack, animatable, bufferSource, partialTick, packedLight);
        }
    }

    // hair flowers (0 = mane, 1 = tail, 2 = both)
    protected void drawHairFlowers(PoseStack poseStack, T animatable, MultiBufferSource bufferSource, float partialTick, int packedLight) {
        ItemStack flower = animatable.getFlowerItem();
        if (!flower.is(LOTags.Items.HAIR_FLOWERS)) return;
        String path = HORSE + "decor/" + flower.getItem();
        int type = animatable.getFlowerType();
        if (type == 0) {
            draw(lo(path + "_mane.png"), poseStack, animatable, bufferSource, partialTick, packedLight);
        } else if (type == 1) {
            draw(lo(path + "_tail.png"), poseStack, animatable, bufferSource, partialTick, packedLight);
        } else if (type == 2) {
            draw(lo(path + "_tail.png"), poseStack, animatable, bufferSource, partialTick, packedLight);
            draw(lo(path + "_mane.png"), poseStack, animatable, bufferSource, partialTick, packedLight);
        }
    }

    // ^^ -- end of specific hooks -- ^^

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

        // don't show blanket if caparisons, rump strap, cosmetic, riot armor, or harness equipped
        if (decorItem instanceof RumpStrapItem || decorItem instanceof CosmeticsItem) return null;
        if (armorItem instanceof CaparisonItem || armorItem instanceof RumpStrapItem) return null;
        if (armorItem == LOItems.RIOT_HORSE_ARMOR.get() || animatable.isWearingHarness()) return null;

        return UNDER_ARMOR.computeIfAbsent(armorItem, a -> new HashMap<>())
                .computeIfAbsent(decorItem, d -> buildUnderArmorTexture(decor, decorItem, armorItem));
    }

    private static ResourceLocation buildUnderArmorTexture(ItemStack decor, Item decorItem, Item armorItem) {

        String color = blanketColor(decor);
        // special (themed) blankets have no single color, so they keep their own pattern, even under leather
        boolean special = decor.is(LOTags.Items.SPECIAL_BLANKETS);
        boolean coloredBlanket = (decorItem instanceof BlanketItem || decor.is(LOTags.Items.CARPET_BLANKETS)) && !special;

        if (armorItem == Items.LEATHER_HORSE_ARMOR && !special) {
            // leather armor takes the blanket's color
            return coloredBlanket ? lo(HORSE + "armor/leather/" + color + ".png") : null;
        } else if (armorItem == LOItems.MINIMAL_LEATHER_HORSE_ARMOR.get() && !special) {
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
    protected void draw(ResourceLocation texture, PoseStack poseStack, T animatable, MultiBufferSource bufferSource, float partialTick, int packedLight) {
        RenderType cutout = RenderType.entityCutout(texture);
        getRenderer().reRender(getDefaultBakedModel(animatable), poseStack, bufferSource, animatable, cutout,
                bufferSource.getBuffer(cutout), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }

    protected static ResourceLocation lo(String path) {
        return new ResourceLocation(LivestockOverhaul.MODID, path);
    }
}
