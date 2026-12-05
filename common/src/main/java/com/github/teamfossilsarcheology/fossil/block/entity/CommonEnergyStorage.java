package com.github.teamfossilsarcheology.fossil.block.entity;

import net.minecraft.nbt.Tag;

public interface CommonEnergyStorage {

    int getEnergy();

    default void setEnergy(int energy) {
        if (energy < getEnergy()) {
            extractEnergy(getEnergy() - energy);
        } else if (energy > getEnergy()) {
            insertEnergy(energy - getEnergy());
        }
    }

    void insertEnergy(int maxInsert);

    void extractEnergy(int maxExtract);

    void load(Tag tag);

    Tag save();
}
