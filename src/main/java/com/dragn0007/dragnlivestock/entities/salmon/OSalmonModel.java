package com.dragn0007.dragnlivestock.entities.salmon;

import com.dragn0007.dragnlivestock.LivestockOverhaul;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class OSalmonModel extends GeoModel<OSalmon> {

    public enum Variant {
        SILVER(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/fish/silver.png")),
        RED(new ResourceLocation(LivestockOverhaul.MODID, "textures/entity/fish/red.png"));
        public final ResourceLocation resourceLocation;
        private static final Variant[] VALUES = values();
        Variant(ResourceLocation resourceLocation) {this.resourceLocation = resourceLocation;}
        public static Variant variantFromOrdinal(int variant) { return VALUES[variant % VALUES.length];}
    }

    public static final ResourceLocation MODEL = new ResourceLocation(LivestockOverhaul.MODID, "geo/o_salmon.geo.json");
    public static final ResourceLocation ANIMATION = new ResourceLocation(LivestockOverhaul.MODID, "animations/o_fish.animation.json");

    @Override
    public ResourceLocation getModelResource(OSalmon object) {return MODEL;}

    @Override
    public ResourceLocation getTextureResource(OSalmon object) {return object.getTextureResource();}

    @Override
    public ResourceLocation getAnimationResource(OSalmon animatable) {return ANIMATION;}
}

