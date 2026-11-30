package com.dragn0007.dragnlivestock.entities.rabbit;

import com.dragn0007.dragnlivestock.LivestockOverhaul;
import net.minecraft.resources.ResourceLocation;

public enum RabbitBreeds {
    DEFAULT(new ResourceLocation(LivestockOverhaul.MODID, "geo/rabbit/o_rabbit.geo.json")),
    MEAT(new ResourceLocation(LivestockOverhaul.MODID, "geo/rabbit/meat.geo.json")),
    DWARF(new ResourceLocation(LivestockOverhaul.MODID, "geo/rabbit/dwarf.geo.json")),
    LOP(new ResourceLocation(LivestockOverhaul.MODID, "geo/rabbit/lop.geo.json")),
    ANGORA(new ResourceLocation(LivestockOverhaul.MODID, "geo/rabbit/angora.geo.json")),
    ARCH(new ResourceLocation(LivestockOverhaul.MODID, "geo/rabbit/arch.geo.json")),
    CHECKERED_GIANT(new ResourceLocation(LivestockOverhaul.MODID, "geo/rabbit/checkered_giant.geo.json")),
    LIONHEAD(new ResourceLocation(LivestockOverhaul.MODID, "geo/rabbit/lionhead.geo.json")),
    GIANT(new ResourceLocation(LivestockOverhaul.MODID, "geo/rabbit/giant.geo.json")),
    JACKALOPE(new ResourceLocation(LivestockOverhaul.MODID, "geo/rabbit/jackalope.geo.json"));
    public final ResourceLocation resourceLocation;
    RabbitBreeds(ResourceLocation resourceLocation) {this.resourceLocation = resourceLocation;}
    public static RabbitBreeds breedFromOrdinal(int ordinal) {return RabbitBreeds.values()[ordinal % RabbitBreeds.values().length];}
    public RabbitBreeds next() {return RabbitBreeds.values()[(this.ordinal() + 1) % RabbitBreeds.values().length];}
}
