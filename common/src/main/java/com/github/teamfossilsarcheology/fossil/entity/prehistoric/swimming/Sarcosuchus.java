package com.github.teamfossilsarcheology.fossil.entity.prehistoric.swimming;

import com.github.teamfossilsarcheology.fossil.entity.ai.DinoHurtByTargetGoal;
import com.github.teamfossilsarcheology.fossil.entity.ai.DinoOwnerHurtByTargetGoal;
import com.github.teamfossilsarcheology.fossil.entity.ai.DinoOwnerHurtTargetGoal;
import com.github.teamfossilsarcheology.fossil.entity.ai.LeaveWaterGoal;
import com.github.teamfossilsarcheology.fossil.entity.animation.SpinePitchSettings;
import com.github.teamfossilsarcheology.fossil.entity.animation.SurfacePitchSettings;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import com.github.teamfossilsarcheology.fossil.sounds.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Sarcosuchus extends PrehistoricSwimming {
    private static final SpinePitchSettings SPINE_PITCH = new SpinePitchSettings(0.3f, 15, 0.6f);
    private static final SurfacePitchSettings SURFACE_PITCH = new SurfacePitchSettings(9.4f, 37, 35, 6);

    public Sarcosuchus(EntityType<Sarcosuchus> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(Util.WANDER + 1, new LeaveWaterGoal<>(this, 1));
        targetSelector.addGoal(1, new DinoOwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new DinoOwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new DinoHurtByTargetGoal(this));
    }

    @Override
    public @NotNull EntityDimensions getDimensions(Pose poseIn) {
        if (poseIn == Pose.SLEEPING) {
            return super.getDimensions(poseIn).scale(0.8f, 0.7f);
        }
        return super.getDimensions(poseIn);
    }

    @Override
    public float getSleepEyeHeightFactor() {
        return 0.5f;
    }

    @Override
    public PrehistoricEntityInfo info() {
        return PrehistoricEntityInfo.SARCOSUCHUS;
    }

    @Override
    public float getTargetScale() {
        return 2;
    }

    @Override
    protected float getSwimDepth() {
        //About half a block for adults, so that they walk on waterlogged slabs
        return 5;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return getBbHeight() * 0.4f;
    }

    @Override
    public SpinePitchSettings getSpinePitchSettings() {
        return SPINE_PITCH;
    }

    @Override
    protected SurfacePitchSettings getSurfacePitchSettings() {
        return SURFACE_PITCH;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return isBaby() ? ModSounds.SARCOSUCHUS_BABY_AMBIENT.get() : ModSounds.SARCOSUCHUS_AMBIENT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return isBaby() ? ModSounds.SARCOSUCHUS_BABY_HURT.get() : ModSounds.SARCOSUCHUS_HURT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return isBaby() ? ModSounds.SARCOSUCHUS_BABY_DEATH.get() : ModSounds.SARCOSUCHUS_DEATH.get();
    }
}