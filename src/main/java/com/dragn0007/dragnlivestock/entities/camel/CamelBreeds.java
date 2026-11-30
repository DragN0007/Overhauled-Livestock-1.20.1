package com.dragn0007.dragnlivestock.entities.camel;

import com.dragn0007.dragnlivestock.LivestockOverhaul;
import net.minecraft.resources.ResourceLocation;

public enum CamelBreeds {
    BACTRIAN(new ResourceLocation(LivestockOverhaul.MODID, "geo/camel/o_camel.geo.json")),
    DROMEDARY(new ResourceLocation(LivestockOverhaul.MODID, "geo/camel/dromedary.geo.json"));
    public final ResourceLocation resourceLocation;
    CamelBreeds(ResourceLocation resourceLocation) {this.resourceLocation = resourceLocation;}
    public static CamelBreeds breedFromOrdinal(int ordinal) {return CamelBreeds.values()[ordinal % CamelBreeds.values().length];}
    public CamelBreeds next() {return CamelBreeds.values()[(this.ordinal() + 1) % CamelBreeds.values().length];}
}