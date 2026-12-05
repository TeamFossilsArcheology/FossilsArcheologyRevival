package com.github.teamfossilsarcheology.fossil.entity.prehistoric.flying;

import com.github.teamfossilsarcheology.fossil.entity.ai.DinoHurtByTargetGoal;
import com.github.teamfossilsarcheology.fossil.entity.ai.DinoOwnerHurtByTargetGoal;
import com.github.teamfossilsarcheology.fossil.entity.ai.DinoOwnerHurtTargetGoal;
import com.github.teamfossilsarcheology.fossil.entity.animation.AnimationInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.sounds.ModSounds;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Quetzalcoatlus extends PrehistoricFlying {
    public static final String WALK = "walk";
    /** How fast a descending mob gets lifted on top of a block its legs are stuck in */
    private static final double MAX_LEG_LIFT_PER_TICK = 0.25;

    public Quetzalcoatlus(EntityType<Quetzalcoatlus> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        targetSelector.addGoal(1, new DinoOwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new DinoOwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new DinoHurtByTargetGoal(this));
    }

    @Override
    public @NotNull EntityDimensions getDimensions(Pose poseIn) {
        if (poseIn == Pose.FALL_FLYING) {
            return super.getDimensions(poseIn).scale(1.8f, 0.2f);
        }
        if (poseIn == Pose.SLEEPING) {
            return super.getDimensions(poseIn).scale(1.8f, 0.3f);
        }
        return super.getDimensions(poseIn);
    }

    @Override
    public float getSleepEyeHeightFactor() {
        return 0.5f;
    }

    @Override
    public float getBoundingBoxYOffset(Pose pose) {
        if (pose == Pose.FALL_FLYING) {
            return super.getDimensions(Pose.STANDING).height * 0.725f;
        }
        return 0;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return super.getStandingEyeHeight(pose, dimensions) + getBoundingBoxYOffset(pose);
    }

    @Override
    public PrehistoricEntityInfo info() {
        return PrehistoricEntityInfo.QUETZALCOATLUS;
    }

    @Override
    public void move(MoverType type, Vec3 movement) {
        /*
        TLDR this whole set of changes is to make the quetz land before its body hits the ground. Its flying model is a lot less tall so on landing
        when the animation changes its body will jump upwards. Instead, we somewhat split up position and bounding box to achieve the desired effect.
        Using a taller and lower bounding box would be the simpler solution but would also cause more horizontal collisions, so I went with this complex version
         */
        AABB box = getBoundingBox();
        double legHeight = box.minY - getY();
        if (noPhysics || legHeight < 1.0E-5 || movement.y >= 0) {
            super.move(type, movement);
            return;
        }
        double halfWidth = getDimensions(Pose.STANDING).width / 2;
        AABB legBox = new AABB(getX() - halfWidth, getY(), getZ() - halfWidth, getX() + halfWidth, box.minY, getZ() + halfWidth);
        AABB stuckLegBox = legBox.deflate(1.0E-7);
        if (!level().noCollision(this, stuckLegBox)) {
            //"Legs" are stuck in a block. Descending would sink the mob into it, so instead lift it on top of the block to let it land there
            double top = getY();
            for (VoxelShape shape : level().getBlockCollisions(this, stuckLegBox)) {
                top = Math.max(top, Math.min(shape.max(Direction.Axis.Y), box.minY));
            }
            double needed = top - getY();
            Vec3 lift = new Vec3(0, Math.min(needed, MAX_LEG_LIFT_PER_TICK), 0);
            double allowedLift = collideBoundingBox(this, lift, box, level(), level().getEntityCollisions(this, box.expandTowards(lift))).y;
            super.move(type, new Vec3(movement.x, allowedLift, movement.z));
            setDeltaMovement(getDeltaMovement().multiply(1, 0, 1));
            if (needed > 0 && allowedLift >= needed - 1.0E-7) {
                verticalCollision = true;
                verticalCollisionBelow = true;
                setOnGround(true);
            }
            return;
        }
        Vec3 legMovement = new Vec3(0, movement.y, 0);
        double allowedY = collideBoundingBox(this, legMovement, legBox, level(), level().getEntityCollisions(this, legBox.expandTowards(legMovement))).y;
        if (allowedY == movement.y) {
            super.move(type, movement);
            return;
        }
        super.move(type, new Vec3(movement.x, allowedY, movement.z));
        verticalCollision = true;
        verticalCollisionBelow = true;
        setOnGround(true);
        setDeltaMovement(getDeltaMovement().multiply(1, 0, 1));
    }

    @Override
    public boolean hasTakeOffAnimation() {
        return false;
    }

    @Override
    public @NotNull AnimationInfo nextTakeOffAnimation() {
        return getAllAnimations().get(WALK);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.QUETZALCOATLUS_AMBIENT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.QUETZALCOATLUS_HURT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.QUETZALCOATLUS_DEATH.get();
    }

    @Override
    public void playFlapSound() {
        level().playLocalSound(getX(), getY(), getZ(), SoundEvents.PHANTOM_FLAP, getSoundSource(), 5, 0.8f + random.nextFloat() * 0.3f, false);
    }
}
