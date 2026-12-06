package com.github.teamfossilsarcheology.fossil.entity.prehistoric;

import com.github.darkpred.morehitboxes.api.MultiPart;
import com.github.teamfossilsarcheology.fossil.entity.ScarabBowArrow;
import com.github.teamfossilsarcheology.fossil.entity.ai.FleeBattleGoal;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import com.github.teamfossilsarcheology.fossil.sounds.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Triceratops extends Prehistoric {

    public Triceratops(EntityType<Triceratops> type, Level level) {
        super(type, level);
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
        return 0.5f;
    }

    @Override
    public void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(Util.IMMOBILE + 3, new FleeBattleGoal(this, 1.5));
    }

    @Override
    public PrehistoricEntityInfo info() {
        return PrehistoricEntityInfo.TRICERATOPS;
    }

    @Override
    public boolean partHurt(MultiPart<Prehistoric> multiPart, @NotNull DamageSource source, float amount) {
        if (this.level().isClientSide) {
            return false;
        }
        if (multiPart.getPartName().equals("neck") && source.is(DamageTypeTags.IS_PROJECTILE)) {
            boolean blocked = true;
            if (source.getDirectEntity() instanceof ScarabBowArrow arrow && arrow.fossilsArcheologyRevival$isShotFromScarabBow()) {
                blocked = false;
            } else if (source.getDirectEntity() instanceof AbstractArrow arrow && arrow.getPierceLevel() >= 2) {
                blocked = false;
            } else {
                Vec3 hitPosition = source.getSourcePosition();
                if (hitPosition != null) {
                    Vec3 view = calculateViewVector(0, getViewYRot(1));
                    Vec3 hitAngle = hitPosition.vectorTo(multiPart.getEntity().position()).normalize();
                    hitAngle = new Vec3(hitAngle.x, 0, hitAngle.z);
                    if (hitAngle.dot(view) > 0.2) {
                        blocked = false;
                    }
                }
            }
            if (blocked) {
                return false;
            } else if (source.getDirectEntity() instanceof AbstractArrow arrow && arrow.getPierceLevel() >= 2) {
                arrow.setPierceLevel((byte) (arrow.getPierceLevel() - 2));
            }
        }

        return super.partHurt(multiPart, source, amount);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return getBbHeight() * (wasTouchingWater ? 0.75f : 0.65f);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.TRICERATOPS_AMBIENT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.TRICERATOPS_HURT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TRICERATOPS_DEATH.get();
    }
}