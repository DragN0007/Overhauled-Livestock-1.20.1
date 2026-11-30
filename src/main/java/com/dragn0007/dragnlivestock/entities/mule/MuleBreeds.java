package com.dragn0007.dragnlivestock.entities.mule;

import com.dragn0007.dragnlivestock.LivestockOverhaul;
import net.minecraft.resources.ResourceLocation;

public enum MuleBreeds {
    STOCK(new ResourceLocation(LivestockOverhaul.MODID, "geo/mule/o_mule.geo.json")),
    MINI(new ResourceLocation(LivestockOverhaul.MODID, "geo/mule/mini.geo.json")),
    DRAFT(new ResourceLocation(LivestockOverhaul.MODID, "geo/mule/draft.geo.json"));
    public final ResourceLocation resourceLocation;
    MuleBreeds(ResourceLocation resourceLocation) {this.resourceLocation = resourceLocation;}
    public static MuleBreeds breedFromOrdinal(int ordinal) {return MuleBreeds.values()[ordinal % MuleBreeds.values().length];}
    public MuleBreeds next() {return MuleBreeds.values()[(this.ordinal() + 1) % MuleBreeds.values().length];}
}

