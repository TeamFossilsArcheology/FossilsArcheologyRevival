package com.github.teamfossilsarcheology.fossil.entity.prehistoric.base;

import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.github.teamfossilsarcheology.fossil.entity.LaserPointEntity;
import com.github.teamfossilsarcheology.fossil.entity.ai.*;
import com.github.teamfossilsarcheology.fossil.entity.ai.control.CustomFlightBodyRotationControl;
import com.github.teamfossilsarcheology.fossil.entity.ai.control.CustomFlightLookControl;
import com.github.teamfossilsarcheology.fossil.entity.ai.control.CustomFlightMoveControl;
import com.github.teamfossilsarcheology.fossil.entity.ai.navigation.FlightPathNavigation;
import com.github.teamfossilsarcheology.fossil.entity.animation.*;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.FlyingSleepSystem;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.SleepSystem;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding.AirTravel;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding.ClientRidingSystem;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding.GlideTravel;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.MoveControl.Operation;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.AnimatableManager;

public abstract class PrehistoricFlying extends Prehistoric implements FlyingAnimal {
    private static final EntityDataAccessor<Boolean> FLYING = SynchedEntityData.defineId(PrehistoricFlying.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> TAKING_OFF = SynchedEntityData.defineId(PrehistoricFlying.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DIVING = SynchedEntityData.defineId(PrehistoricFlying.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BRAKING = SynchedEntityData.defineId(PrehistoricFlying.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> UNLOCKED_CAMERA = SynchedEntityData.defineId(PrehistoricFlying.class, EntityDataSerializers.BOOLEAN);
    public static final Component FLYING_DISABLED = Component.translatable("entity.fossil.flying.disabled");
    /** Whether the server allows flight, synced on join */
    private static boolean clientFlightAllowed = true;

    protected int flyingTicks = 0;
    private int groundTicks = 0;
    private int riddenInWaterTicks;
    private long liftOffTick = 0;
    private boolean usingStuckNavigation;
    private PathNavigation groundNavigation;
    private FlightPathNavigation flightNavigation;
    public float prevPitch;
    public float currentPitch;
    public float prevYaw;
    public float currentYaw;
    private float brakeDegree;

    protected PrehistoricFlying(EntityType<? extends PrehistoricFlying> entityType, Level level) {
        super(entityType, level);
        moveControl = new CustomFlightMoveControl(this);
        lookControl = new CustomFlightLookControl<>(this);
    }

    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new CustomFlightBodyRotationControl<>(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Prehistoric.createAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.1)
                .add(Attributes.FLYING_SPEED, 0.4f);
    }

    @Override
    protected void registerGoals() {
        matingGoal = new DinoMatingGoal(this, 1);
        goalSelector.addGoal(Util.IMMOBILE + 1, new DinoPanicGoal(this, 1.5));
        goalSelector.addGoal(Util.IMMOBILE + 2, new FloatGoal(this));
        goalSelector.addGoal(Util.IMMOBILE + 3, new FlyingLeaveWaterGoal(this));
        if (aiAttackType() != PrehistoricEntityInfoAI.Attacking.NONE && aiAttackType() != PrehistoricEntityInfoAI.Attacking.JUMP) {
            goalSelector.addGoal(Util.ATTACK + 1, new DelayedAttackGoal<>(this, attributes().sprintMod(), false));
        }
        goalSelector.addGoal(Util.SLEEP + 2, matingGoal);
        goalSelector.addGoal(Util.NEEDS, new FlyingLandNearFoodGoal(this));
        goalSelector.addGoal(Util.NEEDS + 1, new FlyingEatFromFeederGoal(this));
        goalSelector.addGoal(Util.NEEDS + 2, new FlyingEatItemEntityGoal(this));
        goalSelector.addGoal(Util.NEEDS + 3, new PlayGoal(this, 1));
        goalSelector.addGoal(Util.NEEDS + 4, new FlyingExhaustedLandGoal(this));
        goalSelector.addGoal(Util.WANDER, new DinoFollowOwnerGoal(this, attributes().sprintMod(), 7, 2, false));
        goalSelector.addGoal(Util.WANDER + 1, new FlyingWanderGoal(this));
        goalSelector.addGoal(Util.WANDER + 1, new DinoWanderGoal(this, 1));
        goalSelector.addGoal(Util.LOOK, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(Util.LOOK + 1, new RandomLookAroundGoal(this));
        targetSelector.addGoal(5, new HuntingTargetGoal(this));

        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LaserPointEntity.class, true));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(FLYING, false);
        entityData.define(TAKING_OFF, false);
        entityData.define(DIVING, false);
        entityData.define(BRAKING, false);
        entityData.define(UNLOCKED_CAMERA, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (FLYING.equals(key)) {
            setXRot(0);
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    protected @NotNull SleepSystem createSleepSystem() {
        return new FlyingSleepSystem(this);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("Flying", isFlying());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        setFlying(compound.getBoolean("Flying"));
    }

    protected Pose getTargetPose() {
        return isFlying() || isFallFlying() ? Pose.FALL_FLYING : super.getTargetPose();
    }

    @Override
    public boolean isFlying() {
        return entityData.get(FLYING);
    }

    public void setFlying(boolean flying) {
        entityData.set(FLYING, flying);
        updatePose();
    }

    private boolean useLocalRidingState() {
        return level().isClientSide && ridingSystem != null && isControlledByLocalInstance();
    }

    public boolean isDiving() {
        return useLocalRidingState() ? ridingSystem.isDiving() : entityData.get(DIVING);
    }

    /**
     * Server only. Client uses {@link ClientRidingSystem#setDiving(boolean)}
     */
    public void setDiving(boolean diving) {
        entityData.set(DIVING, diving);
    }

    public boolean isBraking() {
        return useLocalRidingState() ? ridingSystem.isBraking() : entityData.get(BRAKING);
    }

    /**
     * Server only. Client uses {@link ClientRidingSystem#setBraking(boolean)}
     */
    public void setBraking(boolean braking) {
        entityData.set(BRAKING, braking);
    }

    public boolean isUnlockedCamera() {
        return useLocalRidingState() ? ridingSystem.isUnlockedCamera() : entityData.get(UNLOCKED_CAMERA);
    }

    /**
     * Server only. Client uses {@link ClientRidingSystem#setUnlockedCamera(boolean)}
     */
    public void setUnlockedCamera(boolean unlockedCamera) {
        entityData.set(UNLOCKED_CAMERA, unlockedCamera);
    }

    public float getBrakeDegree() {
        return brakeDegree;
    }

    public void setBrakeDegree(float brakeDegree) {
        this.brakeDegree = brakeDegree;
    }

    public void setFallFlying(boolean fallFlying) {
        setSharedFlag(7, fallFlying);
    }

    private boolean isFlightAllowed() {
        if (level().isClientSide) {
            return clientFlightAllowed;
        }
        return level().getServer() == null || level().getServer().isFlightAllowed();
    }

    public static void setClientFlightAllowed(boolean flightAllowed) {
        clientFlightAllowed = flightAllowed;
    }

    @Override
    public boolean canBeRidden() {
        return super.canBeRidden() && isFlightAllowed();
    }

    @Override
    protected void onRidingDenied(Player player) {
        player.displayClientMessage(FLYING_DISABLED, true);
    }

    public void doStuckNavigation(Vec3 target) {
        switchNavigator(true);
        getNavigation().moveTo(target.x, target.y, target.z, 1);
    }

    public void switchNavigator(boolean fly) {
        usingStuckNavigation = fly;
        if (groundNavigation == null) {
            groundNavigation = navigation;
        }
        PathNavigation newNavigation;
        if (fly) {
            if (flightNavigation == null) {
                //TODO: Maybe use custom class that works better with our larger mobs
                flightNavigation = new FlightPathNavigation(this, level());
                flightNavigation.setCanFloat(true);
            }
            newNavigation = flightNavigation;
        } else {
            newNavigation = groundNavigation;
        }
        if (newNavigation != navigation) {
            navigation.stop();
            navigation = newNavigation;
        }
    }

    public boolean canSwim() {
        var animations = getAnimations();
        return animations.get(AnimationCategory.SWIM) != animations.get(AnimationCategory.WALK);
    }

    private boolean isCenterInWater() {
        double bottom = getBoundingBox().minY;
        BlockPos pos = BlockPos.containing(getX(), bottom, getZ());
        FluidState fluid = level().getFluidState(pos);
        return fluid.is(FluidTags.WATER) && pos.getY() + fluid.getHeight(level(), pos) > bottom;
    }

    public boolean isUsingStuckNavigation() {
        return usingStuckNavigation;
    }

    @Override
    public boolean canJump() {
        return false;
    }

    @Override
    public void travel(Vec3 travelVector) {
        LivingEntity rider = getControllingPassenger();
        if (rider == null || !canBeControlledByRider()) {
            super.travel(travelVector);
            return;
        }

        if (level().isClientSide) {
            ridingSystem.tick(rider);
            if (isFallFlying() && ridingSystem.isSprinting()) {
                ridingSystem.setSprinting(false);
            }
        }
        if (!level().isClientSide && onGround()) {
            setFallFlying(false);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!onGround() && getDeltaMovement().y < 0 && !isFlying() && !isFallFlying()) {
            setDeltaMovement(getDeltaMovement().multiply(1, 0.6, 1));
        }
        if (!level().isClientSide) {
            Player ridingPlayer = getRidingPlayer();
            if (ridingPlayer != null && !canBeRidden()) {
                ridingPlayer.stopRiding();
                onRidingDenied(ridingPlayer);
            }
            if (isTakingOff() && isTakeOffAnimationDone()) {
                //TODO: Consider cancelling takeoff in some situations
                finishTakeOff();
            }
            if (getNavigation() instanceof FlyingPathNavigation flyingPathNavigation) {
                if (flyingPathNavigation.isDone() || (usingStuckNavigation && !isFlying())) {
                    switchNavigator(false);
                }
            }
            if (isFlying()) {
                flyingTicks++;
            } else {
                groundTicks = 0;
                flyingTicks = 0;
            }
            if (ridingPlayer != null && !canSwim() && isCenterInWater() && (isFlying() || hasToSwim())) {
                riddenInWaterTicks++;
                if (riddenInWaterTicks > 40) {
                    ridingPlayer.stopRiding();
                }
            } else {
                riddenInWaterTicks = 0;
            }
            if (flyingTicks > 80 && (onGround() || (isInWater() && canSwim()))) {
                groundTicks++;
                if (groundTicks > 80) {
                    setFlying(false);
                }
            } else {
                groundTicks = 0;
            }
            if (onGround()) {
                if (isDiving()) {
                    setDiving(false);
                }
                if (isFlying() && isVehicle() && flyingTicks > 40) {
                    setFlying(false);
                }
                if (isBraking()) {
                    setBraking(false);
                }
            }
            if (isInWater() && isFlying() && isVehicle() && flyingTicks > 40 && canSwim()) {
                setFlying(false);
            }
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (level().isClientSide) {
            ridingSystem.resetRidingState();
        } else {
            setBraking(false);
            setDiving(false);
            setUnlockedCamera(false);
        }
        setBrakeDegree(0);
    }

    @Override
    public void updateFallFlying() {
        boolean fallFlying = false;
        if (!onGround() && !isFlying() && !hasEffect(MobEffects.LEVITATION)) {
            boolean canFallFly = true;
            if (fallFlyTicks == 0) {
                //Don't start gliding if too close to ground
                double dist = AirTravel.groundDistance(this, 3);
                canFallFly = dist > 3;
            }
            if (canFallFly) {
                fallFlying = true;
                int i = fallFlyTicks + 1;
                if (!level().isClientSide && i % 10 == 0) {
                    gameEvent(GameEvent.ELYTRA_GLIDE);
                }
            }
        }

        if (!level().isClientSide) {
            setFallFlying(fallFlying);
        }
    }

    public boolean preventRiderHeadTurn() {
        if (!isFlying()) {
            return false;
        }
        return !isUnlockedCamera();
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        super.onPassengerTurned(passenger);
        if (isFallFlying()) {
            passenger.setXRot(Math.max(passenger.getXRot(), GlideTravel.MIN_PITCH));
        }
    }

    /**
     * Searches for a position to land on. Mobs that cant swim may return {@code null}
     */
    @Nullable
    public BlockPos findLandPosition(boolean force) {
        //Growing radius to find land if above smth like a lake
        for (int range : new int[]{8, 16, 32}) {
            BlockPos pos = findLandPosition(force, range);
            if (pos != null) {
                return pos;
            }
        }
        return null;
    }

    @Nullable
    private BlockPos findLandPosition(boolean force, int range) {
        Vec3 vec3 = LandRandomPos.getPos(this, range, 15);
        BlockPos.MutableBlockPos pos = null;
        if (vec3 == null) {
            if (!force) {
                return null;
            }
            for (int i = 0; i < 10; i++) {
                int x = blockPosition().getX() - range + random.nextInt(range * 2);
                int z = blockPosition().getZ() - range + random.nextInt(range * 2);
                int y = level().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                BlockPos.MutableBlockPos possible = new BlockPos.MutableBlockPos(x, y - 1, z);
                if (canLandOn(possible)) {
                    pos = possible;
                    break;
                }
            }
            if (pos == null) {
                return null;
            }
        } else {
            pos = BlockPos.containing(vec3).mutable().move(Direction.DOWN);
        }
        if (force || GoalUtils.isSolid(this, pos)) {
            BlockHitResult result = level().clip(new ClipContext(position(), Vec3.atCenterOf(pos), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
            if (result.getType() != HitResult.Type.MISS) {
                pos = result.getBlockPos().relative(result.getDirection()).mutable();
                while (level().isEmptyBlock(pos) && pos.getY() > level().getMinBuildHeight()) {
                    pos.move(0, -1, 0);
                }
            }
            return canLandOn(pos) ? pos.immutable() : null;
        }
        return null;
    }

    public boolean canLandOn(BlockPos pos) {
        return canSwim() || level().getFluidState(pos).isEmpty();
    }

    private int getMaxExhaustion() {
        return 20 * 60 * 5;
    }

    public boolean isExhausted() {
        return flyingTicks > getMaxExhaustion();
    }

    public void moveTo(Vec3 pos, boolean shouldLand, boolean shouldFly) {
        if (!(getMoveControl() instanceof CustomFlightMoveControl control)) {
            return;
        }
        if (isFlying()) {
            control.setFlyingTarget(pos.x, pos.y, pos.z, shouldLand);
            control.setOperation(Operation.MOVE_TO);
        } else if (isTakingOff()) {
            control.setFlyingTarget(pos.x, pos.y, pos.z, shouldLand);
            control.setOperation(Operation.WAIT);
        } else if (distanceToSqr(pos) > 40 || shouldFly) {
            //start fly
            if (hasTakeOffAnimation()) {
                startTakeOff();
                control.setFlyingTarget(pos.x, pos.y, pos.z, shouldLand);
                control.setOperation(Operation.WAIT);
            } else {
                setFlying(true);
                control.setFlyingTarget(pos.x, pos.y, pos.z, shouldLand);
                control.setOperation(Operation.MOVE_TO);
            }
        } else {
            //walk
            getNavigation().moveTo(pos.x, pos.y, pos.z, 1);
        }
    }

    public boolean isTakingOff() {
        return entityData.get(TAKING_OFF);
    }

    public void startTakeOff() {
        entityData.set(TAKING_OFF, true);
        AnimationInfo anim = nextTakeOffAnimation();
        int flyDelay = anim instanceof ServerAnimationInfo info ? info.actionDelay : 0;
        liftOffTick = level().getGameTime() + flyDelay;
        getAnimationLogic().triggerAnimation(AnimationLogic.IDLE_CTRL, anim, AnimationCategory.NONE);
    }

    /**
     * Finish the take-off process and start flying afterward
     */
    public void finishTakeOff() {
        entityData.set(TAKING_OFF, false);
        liftOffTick = -1;
        setFlying(true);
        if (getMoveControl() instanceof CustomFlightMoveControl control) {
            control.setOperation(Operation.MOVE_TO);
        }
    }

    /**
     * Cancel the take-off process and don't start flying afterward
     */
    public void cancelTakeOff() {
        entityData.set(TAKING_OFF, false);
        liftOffTick = -1;
    }

    public boolean isTakeOffAnimationDone() {
        return level().getGameTime() >= liftOffTick;
    }

    public void onReachAirTarget(BlockPos target) {

    }

    public @Nullable BlockPos getBlockInView() {
        float radius = -(random.nextInt(20) + 6.3f);
        float neg = random.nextBoolean() ? 1 : -1;
        float angle = (Mth.DEG_TO_RAD * yBodyRot) + 3.15f + (random.nextFloat() * neg);
        double extraX = radius * Mth.sin((float) (Math.PI + angle));
        double extraZ = radius * Mth.cos(angle);
        BlockPos radialPos = BlockPos.containing(getX() + extraX, 0, getZ() + extraZ);
        BlockPos ground = level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, radialPos);
        int distFromGround = (int) getY() - ground.getY();
        BlockPos newPos = radialPos.above(distFromGround > 16 ? (int) Math.min(FossilConfig.getInt(FossilConfig.FLYING_TARGET_MAX_HEIGHT), getY() + random.nextInt(16) - 8) : (int) getY() + random.nextInt(16) + 1);
        if (!isTargetBlocked(Vec3.atCenterOf(newPos)) && distanceToSqr(Vec3.atCenterOf(newPos)) > 6) {
            return newPos;
        }
        return null;
    }

    public boolean isTargetBlocked(Vec3 target) {
        if (target != null) {
            BlockHitResult hitResult = level().clip(new ClipContext(position(), target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            return hitResult.getType() == HitResult.Type.BLOCK;
        }
        return false;
    }

    public @Nullable Vec3 generateAirTarget() {
        BlockHitResult[] results = new BlockHitResult[10];
        for (int i = 0; i < 10; i++) {
            float heightMod = (float) (getY() + 1) / (float) (level().getHeight(Heightmap.Types.MOTION_BLOCKING, (int) getX(), (int) getZ()) + 10);
            double targetX = getX() + (double) ((random.nextFloat() * 2 - 1) * 16);
            double targetY = getY() + (double) ((random.nextFloat() * 2 - heightMod) * 16);
            double targetZ = getZ() + (double) ((random.nextFloat() * 2 - 1) * 16);
            Vec3 pos = new Vec3(targetX, targetY, targetZ);
            BlockHitResult result = level().clip(new ClipContext(position(), pos, ClipContext.Block.COLLIDER, isInWater() ? ClipContext.Fluid.NONE : ClipContext.Fluid.ANY, this));
            results[i] = result;
            BlockPos.MutableBlockPos mutable = result.getBlockPos().mutable();
            while (!level().getFluidState(mutable).isEmpty()) {
                mutable.move(0, 1, 0);
            }
            results[i] = new BlockHitResult(result.getLocation(), result.getDirection(), mutable.immutable(), result.isInside());
            if (result.getType() == HitResult.Type.MISS) {
                return pos;
            }
        }
        //If there is no direct path to all the targets we instead look for the one farthest away
        BlockHitResult furthest = null;
        double distance = 5;
        for (BlockHitResult result : results) {
            double g = position().distanceTo(result.getLocation());
            if (g > distance) {
                furthest = result;
                distance = g;
            }
        }
        return furthest != null ? Vec3.atCenterOf(furthest.getBlockPos().relative(furthest.getDirection())) : null;
    }

    protected int flyingLoopDuration() {
        return (int) getAnimation(AnimationCategory.FLY).animation.length();
    }

    @Override
    protected boolean isFlapping() {
        if (!level().isClientSide) {
            return flyingTicks % flyingLoopDuration() == 0;
        }
        return false;
    }

    @Override
    public boolean canSpawnSprintParticle() {
        return !isFlying() && !isFallFlying() && super.canSpawnSprintParticle();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        var controller = new PausableAnimationController<>(this, AnimationLogic.IDLE_CTRL, 5, getAnimationLogic()::flyingPredicate);

        controller.setParticleKeyframeHandler(event -> {
        });
        controller.setSoundKeyframeHandler(event -> {
            if (!isSilent()) {
                String sound = event.getKeyframeData().getSound();
                if ("call".equals(sound)) {
                    playAmbientSound();
                } else if ("flap".equals(sound)) {
                    playFlapSound();
                }
            }
        });
        registerControllerWithTriggers(controllerRegistrar, controller);
        registerEatController(controllerRegistrar);
        registerControllerWithTriggers(controllerRegistrar, new PausableAnimationController<>(
                this, AnimationLogic.ATTACK_CTRL, 0, getAnimationLogic()::attackPredicate));
        if (hasRotationAnimation()) {
            registerControllerWithTriggers(controllerRegistrar, new PausableAnimationController<>(this, AnimationLogic.ROTATION_CTRL, 5, getAnimationLogic()::rotationPredicate));
        }
    }

    public boolean hasTakeOffAnimation() {
        return true;
    }

    public abstract @NotNull AnimationInfo nextTakeOffAnimation();

    public abstract void playFlapSound();
}
