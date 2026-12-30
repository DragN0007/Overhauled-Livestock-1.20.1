package com.dragn0007.dragnlivestock.entities.sheep;

import com.dragn0007.dragnlivestock.LivestockOverhaul;
import com.dragn0007.dragnlivestock.util.LivestockOverhaulClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class OSheepRenderLayer extends GeoRenderLayer<OSheep> {
    public OSheepRenderLayer(GeoRenderer entityRendererIn) {
        super(entityRendererIn);
    }

    @Override
    public void render(PoseStack poseStack, OSheep animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        boolean dyed = animatable.isDyed();
        boolean drawWool = animatable.getBreed() != 6 && (dyed || (!animatable.isSheared() && !animatable.isBaby()));
        boolean drawMarking = animatable.getOverlayVariant() != 0 && animatable.getOverlayVariant() != 3 && !animatable.isBaby();

        if (dyed) {
            // marking first, so the dyed wool covers it on the fleece only
            if (drawMarking) drawLayer(animatable.getOverlayLocation(), poseStack, animatable, bufferSource, partialTick, packedLight);
            if (drawWool) drawLayer(animatable.getWoolDyeLocation(), poseStack, animatable, bufferSource, partialTick, packedLight);
        } else {
            if (drawWool) drawLayer(animatable.getWoolLocation(), poseStack, animatable, bufferSource, partialTick, packedLight);
            if (drawMarking) drawLayer(animatable.getOverlayLocation(), poseStack, animatable, bufferSource, partialTick, packedLight);
        }

        if (!LivestockOverhaulClientConfig.RENDER_BRAND_TAGS.get())
            return;
        if (animatable.isTagged()) {
            DyeColor dyeColor = animatable.getBrandTagColor();
            ResourceLocation resourceLocation = null;
            if (dyeColor != null) {
                resourceLocation = new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/tag/" + dyeColor + ".png");
            }
            RenderType renderType1 = RenderType.entityCutout(resourceLocation);
            getRenderer().reRender(getDefaultBakedModel(animatable),
                    poseStack,
                    bufferSource,
                    animatable,
                    renderType1,
                    bufferSource.getBuffer(renderType1), partialTick, packedLight, OverlayTexture.NO_OVERLAY,
                    1, 1, 1, 1);
        }
    }

    private void drawLayer(ResourceLocation texture, PoseStack poseStack, OSheep animatable, MultiBufferSource bufferSource, float partialTick, int packedLight) {
        RenderType type = RenderType.entityCutout(texture);
        getRenderer().reRender(getDefaultBakedModel(animatable), poseStack, bufferSource, animatable, type,
                bufferSource.getBuffer(type), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }



    public enum Marking {
        NONE(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/none.png")),
        BACKSPLASH(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/backsplash.png")),
        BLAZE(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/blaze.png")),
        PURE_WHITE(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/pure_white.png")),
        REVERSE_BACKSPLASH(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/reverse_backsplash.png")),
        REVERSE_SPLOTCHED(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/reverse_splotched.png")),
        REVERSE_STRIPE(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/reverse_stripe.png")),
        RINGNECK(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/ringneck.png")),
        SOCKS(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/socks.png")),
        SPLOTCHED(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/splotched.png")),
        STRIPE(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/stripe.png")),
        FANCY_LIGHT_SPLOTCHED(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/fancy_light_splotched.png")),
        FANCY_MEDIUM_SPLOTCHED(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/fancy_medium_splotched.png")),
        FANCY_SPLOTCHED(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/fancy_splotched.png")),
        FANCY_SOCKS_BACK(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/fancy_socks_back.png")),
        FANCY_SOCKS_FRONT(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/fancy_socks_front.png")),
        ROAN(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/roan.png"));
        public final ResourceLocation resourceLocation;
        Marking(ResourceLocation resourceLocation) {this.resourceLocation = resourceLocation;}
        public static Marking overlayFromOrdinal(int overlay) { return Marking.values()[overlay % Marking.values().length];}
    }

    public static String default_path = "textures/entity/sheep/wool/";
    public enum WoolColor {
        BLACK(new ResourceLocation(LivestockOverhaul.MODID, default_path + "black.png")),
        BROWN(new ResourceLocation(LivestockOverhaul.MODID, default_path + "brown.png")),
        GREY(new ResourceLocation(LivestockOverhaul.MODID, default_path + "grey.png")),
        LIGHT_GREY(new ResourceLocation(LivestockOverhaul.MODID, default_path + "light_grey.png")),
        TAN(new ResourceLocation(LivestockOverhaul.MODID, default_path + "tan.png")),
        WHITE(new ResourceLocation(LivestockOverhaul.MODID, default_path + "white.png")),;
        public final ResourceLocation resourceLocation;
        WoolColor(ResourceLocation resourceLocation) {this.resourceLocation = resourceLocation;}
        public static WoolColor overlayFromOrdinal(int overlay) { return WoolColor.values()[overlay % WoolColor.values().length];}
    }

    public static String dye_default_path = "textures/entity/sheep/wool/";
    public enum DyeOverlay {
        NONE(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/sheep/overlay/none.png")),
        BLACK(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "black.png")),
        BLUE(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "blue.png")),
        BROWN(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "brown.png")),
        CYAN(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "cyan.png")),
        GREEN(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "green.png")),
        GREY(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "grey.png")),
        LIGHT_BLUE(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "light_blue.png")),
        LIGHT_GREY(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "light_grey.png")),
        LIME(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "lime.png")),
        MAGENTA(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "magenta.png")),
        ORANGE(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "orange.png")),
        PINK(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "pink.png")),
        PURPLE(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "purple.png")),
        RED(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "red.png")),
        WHITE(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "white.png")),
        YELLOW(new ResourceLocation(LivestockOverhaul.MODID, dye_default_path + "yellow.png"));
        public final ResourceLocation resourceLocation;
        DyeOverlay(ResourceLocation resourceLocation) {this.resourceLocation = resourceLocation;}
        public static DyeOverlay overlayFromOrdinal(int overlay) { return DyeOverlay.values()[overlay % DyeOverlay.values().length];}
    }
}
