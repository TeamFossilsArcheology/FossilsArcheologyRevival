package com.github.teamfossilsarcheology.fossil.entity.prehistoric.base;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.entity.ai.control.FishMoveControl;
import com.github.teamfossilsarcheology.fossil.entity.ai.control.SwimmingLookControl;
import com.github.teamfossilsarcheology.fossil.entity.animation.*;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import com.github.teamfossilsarcheology.fossil.entity.variant.Variant;
import com.github.teamfossilsarcheology.fossil.entity.variant.VariantHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public abstract class PrehistoricFish extends AbstractFish implements PrehistoricAnimatable<PrehistoricFish>, PrehistoricDebug {
    public static final EntityDataAccessor<CompoundTag> DEBUG = SynchedEntityData.defineId(PrehistoricFish.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Boolean> BABY = SynchedEntityData.defineId(PrehistoricFish.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(PrehistoricFish.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(PrehistoricFish.class, EntityDataSerializers.STRING);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ResourceLocation animationLocation;
    private final AnimationLogic<PrehistoricFish> animationLogic = new AnimationLogic<>(this);
    private final ProceduralTurnAnimation proceduralTurnAnimation = new ProceduralTurnAnimation(this);
    private final VariantHolder variantHolder = new VariantHolder(this, info().resourceName, DATA_VARIANT);
    public ResourceLocation textureLocation;

    private int absoluteEggCooldown = random.nextInt(12000) + 12000;
    private int age;

    protected PrehistoricFish(EntityType<? extends PrehistoricFish> entityType, Level level) {
        super(entityType, level);
        this.animationLocation = FossilMod.location("animations/entity/" + EntityType.getKey(entityType).getPath() + ".animation.json");
        this.moveControl = new FishMoveControl(this);
        this.lookControl = new SwimmingLookControl(this, 10);
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    public static boolean canSpawn(EntityType<? extends PrehistoricFish> entityType, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource rand) {
        return pos.getY() < level.getSeaLevel() && level.getFluidState(pos.below()).is(FluidTags.WATER) && level.getBlockState(pos.above()).is(Blocks.WATER);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BABY, false);
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("disableGoalAI", false);
        tag.putBoolean("disableMoveAI", false);
        tag.putBoolean("disableLookAI", false);
        entityData.define(DEBUG, tag);
        entityData.define(SCALE, 1f);
        entityData.define(DATA_VARIANT, "");
    }

    @NotNull
    public abstract PrehistoricEntityInfo info();

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("AbsoluteEggCooldown", absoluteEggCooldown);
        compound.putInt("Age", age);
        compound.putFloat("Scale", entityData.get(SCALE));
        variantHolder.save(compound);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        absoluteEggCooldown = compound.getInt("AbsoluteEggCooldown");
        setAge(compound.getInt("Age"));
        if (compound.contains("Scale", Tag.TAG_FLOAT)) {
            setScale(compound.getFloat("Scale"));
        }
        variantHolder.load(compound);
    }

    @Override
    public @NotNull ItemStack getBucketItemStack() {
        return new ItemStack(info().bucketItem);
    }

    @Override
    public void saveToBucketTag(ItemStack bucket) {
        super.saveToBucketTag(bucket);
        CompoundTag tag = bucket.getOrCreateTag();
        tag.putInt("AbsoluteEggCooldown", absoluteEggCooldown);
        tag.putInt("Age", age);
        tag.putFloat("Scale", entityData.get(SCALE));
        variantHolder.save(tag);
    }

    @Override
    public void loadFromBucketTag(CompoundTag tag) {
        super.loadFromBucketTag(tag);
        if (tag.contains("AbsoluteEggCooldown")) {
            absoluteEggCooldown = tag.getInt("AbsoluteEggCooldown");
        }
        if (tag.contains("Age")) {
            setAge(tag.getInt("Age"));
        }
        if (tag.contains("Scale", Tag.TAG_FLOAT)) {
            setScale(tag.getFloat("Scale"));
        }
        variantHolder.load(tag);
    }

    @Override
    protected @NotNull SoundEvent getFlopSound() {
        return SoundEvents.COD_FLOP;
    }

    @Override
    public boolean isBaby() {
        return entityData.get(BABY);
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
        entityData.set(BABY, age < 0);
    }

    @Override
    public float getScale() {
        return entityData.get(SCALE) * super.getScale();
    }

    public void setScale(float scale) {
        entityData.set(SCALE, scale);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (BABY.equals(key) || SCALE.equals(key)) {
            refreshDimensions();
        }
        if (DATA_VARIANT.equals(key) || BABY.equals(key)) {
            refreshTexturePath();
        }
        if (!level().isClientSide && DATA_CUSTOM_NAME.equals(key)) {
            variantHolder.onNameChanged();
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (isEffectiveAi() && isInWater()) {
            moveRelative(getSpeed(), travelVector);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9));
            if (getTarget() == null) {
                setDeltaMovement(getDeltaMovement().add(0.0, -0.005, 0.0));
            }
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        setSprinting(getMoveControl().getSpeedModifier() >= 1.25);
    }

    public float getMaxTurnDistancePerTick() {
        return Util.turnSpeedForSize(Math.max(getBbWidth(), getBbHeight()), 1.665f);
    }

    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                //Fish always face the direction of yRot. Vanilla would rotate the body towards the head while standing still
                yBodyRot = getYRot();
                yHeadRot = Mth.rotateIfNecessary(yHeadRot, yBodyRot, (float) getMaxHeadYRot());
            }
        };
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            proceduralTurnAnimation.tick();
            getAnimationLogic().clientTick();
        } else {
            if (absoluteEggCooldown > 0) {
                absoluteEggCooldown--;
            }
            if (isInWater() && getAge() >= 0 && absoluteEggCooldown <= 0) {
                PrehistoricFish closestMate = getClosestMate();
                if (closestMate != null) {
                    absoluteEggCooldown = 48000 + random.nextInt(48000);
                    closestMate.absoluteEggCooldown = 48000 + random.nextInt(48000);
                    level().addFreshEntity(new ItemEntity(level(), getX(), getY(), getZ(), new ItemStack(info().eggItem)));
                }
            }
        }
    }

    private @Nullable PrehistoricFish getClosestMate() {
        List<? extends PrehistoricFish> sameTypes = level().getEntitiesOfClass(getClass(), getBoundingBox().inflate(2, 2, 2), fish -> fish != this && fish.getAge() >= 0);
        double shortestDistance = Double.MAX_VALUE;
        PrehistoricFish other = null;
        for (PrehistoricFish sameType : sameTypes) {
            if (distanceToSqr(sameType) > shortestDistance) {
                continue;
            }
            other = sameType;
            shortestDistance = distanceToSqr(other);
        }
        return other;
    }

    @Override
    public CompoundTag getDebugTag() {
        return entityData.get(DEBUG);
    }

    public Optional<Variant> getActiveVariant() {
        return variantHolder.getActiveVariant();
    }

    public void refreshTexturePath() {
        if (!level().isClientSide) {
            return;
        }
        String name = info().resourceName;
        StringBuilder builder = new StringBuilder();
        builder.append("textures/entity/");
        builder.append(name);
        builder.append("/");
        Optional<Variant> variant = getActiveVariant();
        if (variant.isPresent()) {
            builder.append(name);
            builder.append("_");
            builder.append(variant.get().textureName());
            if (variant.get().hasBabyTexture() && isBaby()) {
                builder.append("_baby");
            }
        } else {
            builder.append("texturemap");
        }
        builder.append(".png");
        textureLocation = FossilMod.location(builder.toString());
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        if (spawnData instanceof Prehistoric.PrehistoricGroupData prehistoricGroupData) {
            setAge(prehistoricGroupData.ageInDays() * 24000);
        } else {
            setAge(0);
        }
        setScale(calculateRandomScale());
        variantHolder.onSpawn(dataTag);
        return super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
    }

    protected float calculateRandomScale() {
        return 1;
    }

    @Override
    public Map<AnimationCategory, AnimationHolder> getAnimations() {
        if (level().isClientSide) {
            return AnimationCategoryLoader.CLIENT.getAnimations(animationLocation);
        }
        return AnimationCategoryLoader.SERVER.getAnimations(animationLocation);
    }

    @Override
    public Map<String, ? extends AnimationInfo> getAllAnimations() {
        if (level().isClientSide) {
            return ClientAnimationInfoLoader.INSTANCE.getAnimations(animationLocation).animations();
        }
        return getServerAnimationInfos();
    }

    @Override
    public AnimationInfo getAnimation(AnimationCategory category) {
        return getRandomAnimation(category);
    }

    @Override
    public Map<String, ServerAnimationInfo> getServerAnimationInfos() {
        return ServerAnimationInfoLoader.INSTANCE.getAnimations(animationLocation).animations();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new PausableAnimationController<>(this, AnimationLogic.IDLE_CTRL, 4, animationLogic::fishPredicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public AnimationLogic<PrehistoricFish> getAnimationLogic() {
        return animationLogic;
    }

    @Override
    public ProceduralTurnAnimation getProceduralTurnAnimation() {
        return proceduralTurnAnimation;
    }

    @Override
    public float getProceduralBodyXRot() {
        return isInWater() ? Mth.clamp(getXRot(), -50, 50) : 0;
    }

    public @NotNull AnimationInfo nextBeachedAnimation() {
        return getAnimation(AnimationCategory.BEACHED);
    }

    public void disableCustomAI(byte type, boolean disableAI) {
        setNoAi(disableAI);
    }
}
