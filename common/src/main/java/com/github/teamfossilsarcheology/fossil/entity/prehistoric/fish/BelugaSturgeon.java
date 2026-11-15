package com.github.teamfossilsarcheology.fossil.entity.prehistoric.fish;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFish;
import com.github.teamfossilsarcheology.fossil.entity.util.RandomScale;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class BelugaSturgeon extends PrehistoricFish {

    public BelugaSturgeon(EntityType<BelugaSturgeon> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public @NotNull PrehistoricEntityInfo info() {
        return PrehistoricEntityInfo.BELUGA_STURGEON;
    }

    @Override
    protected float calculateRandomScale() {
        return (float) RandomScale.BELUGA_STURGEON.generateRandomScale(random);
    }
}
