package com.github.teamfossilsarcheology.fossil.entity.prehistoric.fish;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFish;
import com.github.teamfossilsarcheology.fossil.entity.util.RandomScale;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class WhiteSturgeon extends PrehistoricFish {

    public WhiteSturgeon(EntityType<WhiteSturgeon> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public @NotNull PrehistoricEntityInfo info() {
        return PrehistoricEntityInfo.WHITE_STURGEON;
    }

    @Override
    protected float calculateRandomScale() {
        return (float) RandomScale.WHITE_STURGEON.generateRandomScale(random);
    }
}
