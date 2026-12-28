package com.github.teamfossilsarcheology.fossil.entity.prehistoric.base;

import com.github.teamfossilsarcheology.fossil.entity.LaserPointEntity;
import com.github.teamfossilsarcheology.fossil.entity.ai.*;
import com.github.teamfossilsarcheology.fossil.entity.ai.control.CustomSwimMoveControl;
import com.github.teamfossilsarcheology.fossil.entity.ai.control.PrehistoricLookControl;
import com.github.teamfossilsarcheology.fossil.entity.ai.control.SmoothTurningMoveControl;
import com.github.teamfossilsarcheology.fossil.entity.ai.control.SwimmingLookControl;
import com.github.teamfossilsarcheology.fossil.entity.ai.navigation.AmphibiousPathNavigation;
import com.github.teamfossilsarcheology.fossil.entity.animation.AnimationCategory;
import com.github.teamfossilsarcheology.fossil.entity.animation.AnimationInfo;
import com.github.teamfossilsarcheology.fossil.entity.animation.AnimationLogic;
import com.github.teamfossilsarcheology.fossil.entity.animation.PausableAnimationController;
import com.github.teamfossilsarcheology.fossil.entity.animation.SurfacePitchSettings;
import com.github.teamfossilsarcheology.fossil.entity.damagesource.ModDamageSources;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import com.github.teamfossilsarcheology.fossil.food.Diet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib3.core.manager.AnimationData;

import java.util.List;

public abstract class PrehistoricSwimming extends Prehistoric implements SwimmingAnimal {
    public static final int MAX_TIME_IN_WATER = 1000;
    public static final int MAX_TIME_ON_LAND = 1000;
    private static final EntityDataAccessor<Boolean> GRABBING = SynchedEntityData.defineId(PrehistoricSwimming.class, EntityDataSerializers.BOOLEAN);
    /**
     * Synced because the client selects the animations
     */
    private static final EntityDataAccessor<Boolean> WADING = SynchedEntityData.defineId(PrehistoricSwimming.class, EntityDataSerializers.BOOLEAN);
    /**
     * A wading mob can jump over lower ledges. It has to swim up to higher ones
     */
    private static final double MAX_WADING_JUMP = 1.5;
    /**
     * Prevents a constant switch between wading and swimming at the depth limit
     */
    private static final double WADING_HYSTERESIS = 0.2;
    private int timeInWater = 0;
    private int timeOnLand = 0;
    /**
     * Cache check for current navigator
     */
    protected boolean isLandNavigator;
    private boolean beached;
    /**
     * Whether the mob swims in shallow water because it wants to get onto a high ledge
     */
    private boolean climbingOut;

    protected PrehistoricSwimming(EntityType<? extends Prehistoric> entityType, Level level, ResourceLocation animationLocation) {
        super(entityType, level, animationLocation);
        setPathfindingMalus(BlockPathTypes.WATER, 0);
        switchNavigator(false);
    }

    protected PrehistoricSwimming(EntityType<? extends Prehistoric> entityType, Level level) {
        super(entityType, level);
        setPathfindingMalus(BlockPathTypes.WATER, 0);
        switchNavigator(false);
    }

    @Override
    protected void registerGoals() {
        matingGoal = new DinoMatingGoal(this, 1);
        goalSelector.addGoal(Util.IMMOBILE + 1, new DinoPanicGoal(this, attributes().sprintMod()));
        if (aiAttackType() == PrehistoricEntityInfoAI.Attacking.GRAB) {
            goalSelector.addGoal(Util.ATTACK, new GrabMeleeAttackGoal(this, attributes().sprintMod(), false));
        } else if (aiAttackType() != PrehistoricEntityInfoAI.Attacking.NONE) {
            goalSelector.addGoal(Util.ATTACK, new DelayedAttackGoal<>(this, attributes().sprintMod(), false));
        }
        goalSelector.addGoal(Util.SLEEP + 2, matingGoal);
        if (data().diet() != Diet.PASSIVE) {
            goalSelector.addGoal(Util.NEEDS, new EatFromFeederGoal(this));
            goalSelector.addGoal(Util.NEEDS + 1, new EatItemEntityGoal(this));
            goalSelector.addGoal(Util.NEEDS + 2, new EatBlockGoal(this));
        } else {
            goalSelector.addGoal(Util.NEEDS, new PassiveFoodGoal(this));
        }
        goalSelector.addGoal(Util.NEEDS + 3, new WaterPlayGoal<>(this, 1));
        goalSelector.addGoal(Util.WANDER, new DinoFollowOwnerGoal(this, attributes().sprintMod(), 7, 2, false));
        goalSelector.addGoal(Util.WANDER + 1, new EnterWaterGoal<>(this, 1));
        goalSelector.addGoal(Util.WANDER + 2, new DinoRandomSwimGoal<>(this, 1));
        goalSelector.addGoal(Util.WANDER + 3, new AmphibiousWanderGoal(this, 1));
        goalSelector.addGoal(Util.LOOK, new LookAtPlayerGoal(this, Player.class, 8.0f));
        goalSelector.addGoal(Util.LOOK + 1, new RandomLookAroundGoal(this));
        targetSelector.addGoal(5, new HuntingTargetGoal(this));

        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LaserPointEntity.class, true));
    }

    public static boolean isOverWater(LivingEntity entity) {
        if (entity.level.getFluidState(entity.blockPosition().below()).is(FluidTags.WATER)) {
            return true;
        }
        if (entity.level.getFluidState(entity.blockPosition().below(2)).is(FluidTags.WATER)) {
            return true;
        }
        return entity.level.getFluidState(entity.blockPosition().below(3)).is(FluidTags.WATER);
    }

    @Override
    protected void updateControlFlags() {
        boolean bl = !isBeached() && !isSleeping() && getControllingPassenger() == null && !isWeak();
        goalSelector.setControlFlag(Goal.Flag.MOVE, bl && !sitSystem.isSitting());
        goalSelector.setControlFlag(Goal.Flag.JUMP, bl && !sitSystem.isSitting());
        goalSelector.setControlFlag(Goal.Flag.LOOK, bl);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(GRABBING, false);
        entityData.define(WADING, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (WADING.equals(key) && level.isClientSide) {
            //The idle animations for land and water have the same category and would not replace each other
            getAnimationLogic().getActiveAnimation(AnimationLogic.IDLE_CTRL).filter(info -> info.category() == AnimationCategory.IDLE)
                    .ifPresent(info -> getAnimationLogic().cancelAnimation(AnimationLogic.IDLE_CTRL));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("TimeInWater", timeInWater);
        compound.putInt("TimeOnLand", timeOnLand);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        timeInWater = compound.getInt("TimeInWater");
        timeOnLand = compound.getInt("TimeOnLand");
    }

    @Override
    protected @NotNull PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation<>(this, level);
    }

    protected void switchNavigator(boolean onLand) {
        if (onLand) {
            moveControl = new SmoothTurningMoveControl(this);
            lookControl = new PrehistoricLookControl(this);
            isLandNavigator = true;
        } else {
            moveControl = new CustomSwimMoveControl<>(this);
            lookControl = new SwimmingLookControl(this, 20);
            isLandNavigator = false;
        }
    }

    @Override
    public @NotNull MobType getMobType() {
        return MobType.WATER;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isAmphibious() {
        return aiMovingType() == PrehistoricEntityInfoAI.Moving.SEMI_AQUATIC;
    }

    @Override
    public boolean canSwim() {
        return aiMovingType() == PrehistoricEntityInfoAI.Moving.AQUATIC || aiMovingType() == PrehistoricEntityInfoAI.Moving.SEMI_AQUATIC;
    }

    @Override
    public double swimSpeed() {
        return swimSpeed;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        boolean wasBeached = beached;
        boolean inWater = isInWater();
        beached = !isAmphibious() && !inWater && isOnGround();
        if (!level.isClientSide) {
            updateWading();
            if (isAmphibious()) {
                if (isLandNavigator && inWater && !isWading()) {
                    switchNavigator(false);
                } else if (!isLandNavigator && (isWading() || !inWater && isOnGround())) {
                    switchNavigator(true);
                    //Reset the swimming pitch, otherwise the mob is still pitched up when it enters the water again
                    setXRot(0);
                }
            } else if (isLandNavigator) {
                switchNavigator(false);
            }
            if (inWater) {
                timeInWater++;
                timeOnLand = 0;
                setNoGravity(!isWading());
                if (isSleeping() && level.getFluidState(blockPosition().offset(0, getBbHeight() + 1, 0)).isEmpty()) {
                    setNoGravity(false);
                }
            } else if (onGround) {
                timeInWater = 0;
                timeOnLand++;
            } else {
                setNoGravity(false);
            }
            if (isDoingGrabAttack() && !isVehicle()) {
                //Failsafe
                setDoingGrabAttack(false);
            }
            if (beached && isVehicle() && getRidingPlayer() != null) {
                getRidingPlayer().stopRiding();
            }
        } else {
            if (wasBeached != beached) {
                refreshTexturePath();
            }
            if (beached) {
                setXRot(0);
            }
        }
    }

    /**
     * Large mobs would stick out of shallow water while swimming, so they walk on the ground instead
     */
    private void updateWading() {
        double requiredDepth = getSwimDepth() * getScale() / 16;
        if (requiredDepth <= 0 || !isAmphibious() || !isInWater() || getControllingPassenger() != null) {
            climbingOut = false;
            setWading(false);
            return;
        }
        if (isWading()) {
            //Smaller for small mobs, otherwise they would walk in water that is much too deep for them
            requiredDepth += Math.min(WADING_HYSTERESIS, requiredDepth * 0.2);
        }
        double missingDepth = requiredDepth - getFluidHeight(FluidTags.WATER);
        double groundDistance = missingDepth <= 0 ? 0 : getGroundDistance(missingDepth);
        boolean shallow = missingDepth - groundDistance > Mth.EPSILON;
        climbingOut = shallow && wantsToClimbOut(getY() - groundDistance);
        setWading(shallow && !climbingOut);
    }

    private boolean wantsToClimbOut(double groundY) {
        Path path = getNavigation().getPath();
        if (path == null || path.isDone()) {
            return false;
        }
        Vec3 next = path.getNextEntityPos(this);
        if (next.y - groundY <= MAX_WADING_JUMP) {
            return false;
        }
        return climbingOut || horizontalCollision || next.subtract(position()).horizontalDistanceSqr() < Mth.square(getBbWidth());
    }

    /**
     * @return the distance to the ground below the mob, but not more than the given distance
     */
    private double getGroundDistance(double maxDistance) {
        return -Entity.collideBoundingBox(this, new Vec3(0, -maxDistance, 0), getBoundingBox(), level, List.of()).y;
    }

    /**
     * @return whether the mob walks on the ground because the water is too shallow to swim
     */
    public boolean isWading() {
        return entityData.get(WADING);
    }

    private void setWading(boolean wading) {
        entityData.set(WADING, wading);
    }

    /**
     * @return whether the entity is in water and not just walking through it
     */
    public static boolean isInSwimmableWater(Entity entity) {
        return entity.isInWater() && !(entity instanceof PrehistoricSwimming swimming && swimming.isWading());
    }

    @Override
    public double getFluidJumpThreshold() {
        //A wading mob always jumps from the ground
        return isWading() ? getBbHeight() : super.getFluidJumpThreshold();
    }

    @Override
    protected void jumpInLiquid(TagKey<Fluid> fluidTag) {
        setDeltaMovement(getDeltaMovement().add(0.0, 0.3, 0.0));
    }

    @Override
    public void calculateEntityAnimation(LivingEntity livingEntity, boolean isFlying) {
        super.calculateEntityAnimation(livingEntity, isInSwimmableWater(this));
    }

    @Override
    protected float tickHeadTurn(float yRot, float animStep) {
        if (isBeached()) {
            return animStep;
        }
        return super.tickHeadTurn(yRot, animStep);
    }

    protected void handleAirSupply(int airSupply) {
        if (!canBreatheOnLand() && isAlive() && !isInWaterOrBubble() && !isNoAi()) {
            setAirSupply(airSupply - 1);
            if (getAirSupply() == -40) {
                setAirSupply(0);
                hurt(ModDamageSources.SUFFOCATE, 2);
            }
        } else {
            setAirSupply(500);
        }
    }

    @Override
    public void positionRider(Entity passenger) {
        super.positionRider(passenger);
        if (passenger != getRidingPlayer() && isDoingGrabAttack()) {
            getEntityHitboxData().getAnchorData().getAnchorPos("grab_pos").ifPresentOrElse(pos -> {
                passenger.setPos(pos.x, pos.y + passenger.getMyRidingOffset(), pos.z);
            }, () -> {
                // holy magic numbers. what is going on here?
                // I'm guessing the numbers were tweaked until it looked good?
                // can you add them as labeled constants?
                // also, stuff like '0.35f * 0.7f * -3' is kinda crazy lol
                // could just be -0.735 for instance
                float t = 5 * Mth.sin(Mth.PI + tickCount * 0.275f);
                float radius = 0.35f * 0.7f * getScale() * -3;
                float angle = Mth.DEG_TO_RAD * yBodyRot + Mth.PI + t * 1.75f * 0.05f;
                double extraX = radius * Mth.sin(Mth.PI + angle);
                double extraY = 0.065 * getScale();
                double extraZ = radius * Mth.cos(angle);
                passenger.setPos(getX() + extraX, getY() + extraY, getZ() + extraZ);
            });
        }
    }

    public float grabTargetSize() {
        return getBbWidth() / 2;
    }

    @Override
    public boolean startGrabAttack(Entity target) {
        if (!target.startRiding(this, true)) {
            return false;
        }
        setDoingGrabAttack(true);
        return true;
    }

    public void stopGrabAttack(Entity target) {
        target.stopRiding();
        setDoingGrabAttack(false);
    }

    @Override
    public void baseTick() {
        int i = getAirSupply();
        super.baseTick();
        handleAirSupply(i);
    }

    @Override
    public void disableCustomAI(byte type, boolean disableAI) {
        if (type == 0 || type == 2) {
            super.disableCustomAI(type, disableAI);
            setNoGravity(disableAI);
        } else {
            super.disableCustomAI(type, disableAI);
        }
    }

    @Override
    public boolean isImmobile() {
        return super.isImmobile() || isBeached();
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (isImmobile() && !isVehicle() || (!isAmphibious() && !isInWater())) {
            super.travel(Vec3.ZERO);
            return;
        }
        if (isAmphibious() && !isInWater()) {
            super.travel(travelVector);
            return;
        }
        if (isWading()) {
            ignoreFluids = true;
            super.travel(travelVector);
            ignoreFluids = false;
            return;
        }
        LivingEntity rider = (LivingEntity) getControllingPassenger();
        if (rider == null || !canBeControlledByRider()) {
            if (isEffectiveAi() && isInWater()) {
                double oldY = getY();
                moveRelative(getSpeed(), travelVector);
                move(MoverType.SELF, getDeltaMovement());
                Vec3 movement = getDeltaMovement();
                if (isAmphibious() && horizontalCollision && isFree(movement.x, movement.y + 0.6 - getY() + oldY, movement.z)) {
                    //Copy of vanilla. Allows the mob to climb out of the water if the shore is low enough. Not sure if other stuff is also needed
                    setDeltaMovement(movement.x, 0.3, movement.z);
                }
                setDeltaMovement(getDeltaMovement().scale(0.9));
                if (!isNoGravity() && level.getFluidState(blockPosition().below()).is(FluidTags.WATER)) {
                    setDeltaMovement(getDeltaMovement().add(0.0, -0.005, 0.0));
                }
                calculateEntityAnimation(this, this instanceof FlyingAnimal);
            } else {
                super.travel(travelVector);
            }
            return;
        }
        if (level.isClientSide) {
            ridingSystem.tick(rider);
        }
    }

    @Override
    public void onInsideBubbleColumn(boolean downwards) {
        if (getBbWidth() < 2) {
            super.onInsideBubbleColumn(downwards);
        }
    }

    public float getMaxTurnDistancePerTick() {
        if (data().turnSpeedMax() > 0) {
            return super.getMaxTurnDistancePerTick();
        }
        if (getEntityHitboxData().hasCustomParts()) {
            return Util.turnSpeedForSize(getEntityHitboxData().getLength() * getScale(), 2.5f);
        }
        return Math.min(20, Util.turnSpeedForSize(Math.max(getBbWidth(), getBbHeight()), 1.2f));
    }

    @Override
    public boolean onClimbable() {
        return false;
    }

    public void destroyBoat(Entity targetSailor) {
        if (targetSailor.getVehicle() instanceof Boat boat && !level.isClientSide) {
            boat.kill();
            if (level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                int i;
                for (i = 0; i < 3; i++) {
                    spawnAtLocation(boat.getBoatType().getPlanks());
                }
                for (i = 0; i < 2; i++) {
                    spawnAtLocation(Items.STICK);
                }
            }

        }
    }

    public boolean isBeached() {
        return beached;
    }

    @Override
    public int timeInWater() {
        return timeInWater;
    }

    @Override
    public int timeOnLand() {
        return timeOnLand;
    }

    public boolean isDoingGrabAttack() {
        return entityData.get(GRABBING);
    }

    public void setDoingGrabAttack(boolean grabbing) {
        entityData.set(GRABBING, grabbing);
    }

    public @NotNull AnimationInfo nextGrabbingAnimation() {
        //TODO: Grab category
        return nextAttackAnimation();
    }

    @Override
    public void registerControllers(AnimationData data) {
        var controller = new PausableAnimationController<>(this, AnimationLogic.IDLE_CTRL, 5, getAnimationLogic()::waterPredicate);
        registerGenericListeners(controller, effect -> {}, sound -> {
            if ("flop".equals(sound)) {
                level.playLocalSound(getX(), getY(), getZ(), SoundEvents.COD_FLOP, getSoundSource(), getSoundVolume() * 2, getVoicePitch(), false);
            }
        });
        data.addAnimationController(controller);
        data.addAnimationController(new PausableAnimationController<>(
                this, AnimationLogic.ATTACK_CTRL, 0, getAnimationLogic()::grabAttackPredicate));
        if (hasRotationAnimation()) {
            data.addAnimationController(new PausableAnimationController<>(this, AnimationLogic.ROTATION_CTRL, 5, getAnimationLogic()::rotationPredicate));
        }
        registerEatController(data);
    }

    @Override
    public float getProceduralBodyXRot() {
        if (!isInSwimmableWater(this) || isBeached()) {
            return 0;
        }
        SurfacePitchSettings settings = getSurfacePitchSettings();
        if (settings == null) {
            return getXRot();
        }
        float blocksPerUnit = getScale() / 16;
        return settings.limit(getXRot(), getDepthBelowSurface(settings.maxDepth() * blocksPerUnit) / blocksPerUnit);
    }

    /**
     * Only changes how the mob looks and not in which direction it swims
     *
     * @return {@code null} if the pitch is not limited close to the surface
     */
    @Nullable
    protected SurfacePitchSettings getSurfacePitchSettings() {
        return null;
    }

    /**
     * @return the distance from the feet up to the surface. The search stops at the given distance. {@link #getFluidHeight} ends at the top of the hitbox
     */
    private double getDepthBelowSurface(double maxDepth) {
        BlockPos.MutableBlockPos pos = blockPosition().mutable();
        double depth = 0;
        while (depth < maxDepth) {
            FluidState fluid = level.getFluidState(pos);
            if (!fluid.is(FluidTags.WATER)) {
                break;
            }
            depth = pos.getY() + fluid.getHeight(level, pos) - getY();
            pos.move(Direction.UP);
        }
        return depth;
    }

    /**
     * The feet of a mob at the surface are in the highest water block. The body of a large mob is far above them, so it would hover over the water
     *
     * @return the part of the model, measured from the feet in model units, that has to be under water while swimming. In water that is not deep enough
     * amphibious mobs walk. 0 if the model is never lowered and the mob always swims
     */
    protected float getSwimDepth() {
        return 0;
    }

    @Override
    public float getProceduralSink() {
        float swimDepth = getSwimDepth();
        if (swimDepth <= 0 || !isInWater()) {
            return 0;
        }
        float blocksPerUnit = getScale() / 16;
        double missingDepth = swimDepth * blocksPerUnit - getFluidHeight(FluidTags.WATER);
        if (missingDepth <= 0) {
            return 0;
        }
        //Do not push the model into the ground
        return (float) (getGroundDistance(missingDepth) / blocksPerUnit);
    }

    @Override
    public int getMaxHeadXRot() {
        //I can't really tell if this does anything
        return 1;
    }
}
