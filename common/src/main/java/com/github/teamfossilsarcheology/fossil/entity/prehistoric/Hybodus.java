package com.github.teamfossilsarcheology.fossil.entity.prehistoric;

import com.github.teamfossilsarcheology.fossil.entity.ai.DinoHurtByTargetGoal;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimmingBucketable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Hybodus extends PrehistoricSwimmingBucketable {

    public Hybodus(EntityType<Hybodus> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        targetSelector.addGoal(3, new DinoHurtByTargetGoal(this));
    }

    @Override
    public PrehistoricEntityInfo info() {
        return PrehistoricEntityInfo.HYBODUS;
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
