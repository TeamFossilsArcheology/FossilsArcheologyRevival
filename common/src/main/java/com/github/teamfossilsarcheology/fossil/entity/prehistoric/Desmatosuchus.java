package com.github.teamfossilsarcheology.fossil.entity.prehistoric;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class Desmatosuchus extends Prehistoric {

    public Desmatosuchus(EntityType<Desmatosuchus> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public @NotNull EntityDimensions getDimensions(Pose poseIn) {
        if (poseIn == Pose.SLEEPING) {
            return super.getDimensions(poseIn).scale(1, 0.65f);
        }
        return super.getDimensions(poseIn);
    }

    @Override
    public float getSleepEyeHeightFactor() {
        return 0.4f;
    }

    @Override
    public PrehistoricEntityInfo info() {
        return PrehistoricEntityInfo.DESMATOSUCHUS;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return getBbHeight() * 0.8f;
    }/*

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
    }*/
}
