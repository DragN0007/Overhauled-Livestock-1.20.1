package com.dragn0007.dragnlivestock.entities.pig;

public enum PigBreeds {
    YORKSHIRE,
    POT_BELLY,
    GUINEA_HOG,
    KUNEKUNE,
    POLAND_CHINA,
    BERKSHIRE;
    public static PigBreeds breedFromOrdinal(int ordinal) {return PigBreeds.values()[ordinal % PigBreeds.values().length];}
    public PigBreeds next() {return PigBreeds.values()[(this.ordinal() + 1) % PigBreeds.values().length];}
}