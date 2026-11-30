package com.dragn0007.dragnlivestock.entities.chicken;

import com.dragn0007.dragnlivestock.LivestockOverhaul;
import net.minecraft.resources.ResourceLocation;

public enum ChickenBreeds {
    LEGHORN(new ResourceLocation(LivestockOverhaul.MODID, "geo/chicken/o_chicken.geo.json")),
    AMERAUCANA(new ResourceLocation(LivestockOverhaul.MODID, "geo/chicken/ameraucana.geo.json")),
    CREAM_LEGBAR(new ResourceLocation(LivestockOverhaul.MODID, "geo/chicken/cream_legbar.geo.json")),
    MARANS(new ResourceLocation(LivestockOverhaul.MODID, "geo/chicken/marans.geo.json")),
    OLIVE_EGGER(new ResourceLocation(LivestockOverhaul.MODID, "geo/chicken/olive_egger.geo.json")),
    SUSSEX_SILKIE(new ResourceLocation(LivestockOverhaul.MODID, "geo/chicken/sussex_silkie.geo.json")),
    AYAM_CEMANI(new ResourceLocation(LivestockOverhaul.MODID, "geo/chicken/o_chicken.geo.json")),
    ORPINGTON(new ResourceLocation(LivestockOverhaul.MODID, "geo/chicken/orpington.geo.json")),
    POLISH(new ResourceLocation(LivestockOverhaul.MODID, "geo/chicken/polish.geo.json")),
    WYANDOTTE(new ResourceLocation(LivestockOverhaul.MODID, "geo/chicken/wyandotte.geo.json")),
    BRAHMA(new ResourceLocation(LivestockOverhaul.MODID, "geo/chicken/brahma.geo.json")),;
    public final ResourceLocation resourceLocation;
    ChickenBreeds(ResourceLocation resourceLocation) {this.resourceLocation = resourceLocation;}
    public static ChickenBreeds breedFromOrdinal(int ordinal) {return ChickenBreeds.values()[ordinal % ChickenBreeds.values().length];}
    public ChickenBreeds next() {return ChickenBreeds.values()[(this.ordinal() + 1) % ChickenBreeds.values().length];}
}