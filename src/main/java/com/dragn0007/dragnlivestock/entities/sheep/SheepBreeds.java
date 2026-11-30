package com.dragn0007.dragnlivestock.entities.sheep;

public enum SheepBreeds {
    GULF_COAST,
    NORFOLK,
    DORSET,
    JACOB,
    RACKA,
    CALIFORNIA_RED,
    HAIR,
    BUNNY,
    FAT_TAILED,
    MERINO,
    LINCOLN;
    public static SheepBreeds breedFromOrdinal(int ordinal) {return SheepBreeds.values()[ordinal % SheepBreeds.values().length];}
    public SheepBreeds next() {return SheepBreeds.values()[(this.ordinal() + 1) % SheepBreeds.values().length];}
}
