package com.dragn0007.dragnlivestock.entities.cow;


public enum CowBreeds {
    ANGUS,
    LONGHORN,
    BRAHMAN,
    MINI,
    WATUSI,
    CORRIENTE,
    HOLSTEIN,
    JERSEY,
    HEREFORD,
    HIGHLAND,
    OX,
    SPANISH_FIGHTING;
    public static CowBreeds breedFromOrdinal(int ordinal) {return CowBreeds.values()[ordinal % CowBreeds.values().length];}
    public CowBreeds next() {return CowBreeds.values()[(this.ordinal() + 1) % CowBreeds.values().length];}
}
