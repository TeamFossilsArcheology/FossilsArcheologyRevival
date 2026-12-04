package com.github.teamfossilsarcheology.fossil.block.entity;

import com.github.teamfossilsarcheology.fossil.capabilities.ModCapabilities;
import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class EnergyContainerBlockEntity extends MachineContainerBlockEntity {
    public static final int ENERGY_STORAGE = 4;
    private static final String ENERGY_KEY = "Energy";
    protected final CommonEnergyStorage energyStorage = ModCapabilities.createEnergyStorage(this::setChanged);

    protected EnergyContainerBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState, int containerSize) {
        super(blockEntityType, blockPos, blockState, containerSize);
    }

    private static boolean requiresEnergy() {
        return FossilConfig.isEnabled(FossilConfig.MACHINES_REQUIRE_ENERGY);
    }

    private static int energyUsage() {
        return FossilConfig.getInt(FossilConfig.MACHINE_ENERGY_USAGE);
    }

    @Override
    protected boolean hasEnoughPower() {
        return !requiresEnergy() || energyStorage.getEnergy() >= energyUsage();
    }

    @Override
    protected void consumePower() {
        if (requiresEnergy()) {
            energyStorage.extractEnergy(energyUsage());
        }
    }

    @Override
    protected int getDataValue(int index) {
        return index == ENERGY_STORAGE ? energyStorage.getEnergy() : super.getDataValue(index);
    }

    @Override
    protected void setDataValue(int index, int value) {
        if (index == ENERGY_STORAGE) {
            energyStorage.setEnergy(value);
        } else {
            super.setDataValue(index, value);
        }
    }

    @Override
    protected int getDataCount() {
        return 5;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains(ENERGY_KEY)) {
            energyStorage.load(tag.get(ENERGY_KEY));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put(ENERGY_KEY, energyStorage.save());
    }

    public CommonEnergyStorage getEnergyStorage() {
        return energyStorage;
    }
}
