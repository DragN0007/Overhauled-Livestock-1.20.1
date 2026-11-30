package com.dragn0007.dragnlivestock.entities.farm_goat;

public enum GoatBreeds {
    CLASSIC,
    MEAT,
    NUBIAN,
    WARM,
    FIBROUS,
    DAIRY;
    public static GoatBreeds breedFromOrdinal(int ordinal) {return GoatBreeds.values()[ordinal % GoatBreeds.values().length];}
    public GoatBreeds next() {return GoatBreeds.values()[(this.ordinal() + 1) % GoatBreeds.values().length];}
}
