package com.github.teamfossilsarcheology.fossil.block.entity;

import com.github.teamfossilsarcheology.fossil.capabilities.ModCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class EnergyContainerBlockEntity extends MachineContainerBlockEntity {
    public static final int ENERGY_STORAGE = 4;
    private static final String ENERGY_KEY = "Energy";
    protected final CommonEnergyStorage energyStorage = ModCapabilities.createEnergyStorage(this::setChanged);
    private final ContainerData energyDataAccess = new ContainerData() {

        @Override
        public int get(int index) {
            switch (index) {
                case LIT_TIME -> {
                    return litTime;
                }
                case LIT_DURATION -> {
                    return litDuration;
                }
                case COOKING_PROGRESS -> {
                    return cookingProgress;
                }
                case COOKING_TOTAL_TIME -> {
                    return cookingTotalTime;
                }
                case ENERGY_STORAGE -> {
                    return energyStorage.getEnergy();
                }
            }
            return 0;
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case LIT_TIME -> litTime = value;
                case LIT_DURATION -> litDuration = value;
                case COOKING_PROGRESS -> cookingProgress = value;
                case COOKING_TOTAL_TIME -> cookingTotalTime = value;
                case ENERGY_STORAGE -> energyStorage.setEnergy(value);
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    protected EnergyContainerBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
    }

    @Override
    public ContainerData getDataAccess() {
        return energyDataAccess;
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
