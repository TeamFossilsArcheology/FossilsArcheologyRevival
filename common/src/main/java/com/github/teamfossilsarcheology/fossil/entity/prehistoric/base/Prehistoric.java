package com.github.teamfossilsarcheology.fossil.entity.prehistoric.base;

import com.github.darkpred.morehitboxes.api.EntityHitboxData;
import com.github.darkpred.morehitboxes.api.EntityHitboxDataFactory;
import com.github.darkpred.morehitboxes.api.GeckoLibMultiPartEntity;
import com.github.darkpred.morehitboxes.api.MultiPart;
import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.advancements.ModTriggers;
import com.github.teamfossilsarcheology.fossil.client.OptionalTextureLoader;
import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.github.teamfossilsarcheology.fossil.entity.LaserPointEntity;
import com.github.teamfossilsarcheology.fossil.entity.ModEntities;
import com.github.teamfossilsarcheology.fossil.entity.ScarabBowArrow;
import com.github.teamfossilsarcheology.fossil.entity.ai.*;
import com.github.teamfossilsarcheology.fossil.entity.ai.control.PrehistoricBodyRotationControl;
import com.github.teamfossilsarcheology.fossil.entity.ai.control.PrehistoricLookControl;
import com.github.teamfossilsarcheology.fossil.entity.ai.control.SmoothTurningMoveControl;
import com.github.teamfossilsarcheology.fossil.entity.ai.navigation.PrehistoricPathNavigation;
import com.github.teamfossilsarcheology.fossil.entity.ai.navigation.PrehistoricWallClimberNavigation;
import com.github.teamfossilsarcheology.fossil.entity.animation.*;
import com.github.teamfossilsarcheology.fossil.entity.data.AI;
import com.github.teamfossilsarcheology.fossil.entity.data.Attribute;
import com.github.teamfossilsarcheology.fossil.entity.data.EntityDataLoader;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.*;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding.AttackSystem;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding.ClientRidingSystem;
import com.github.teamfossilsarcheology.fossil.entity.util.InstructionSystem;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import com.github.teamfossilsarcheology.fossil.entity.variant.*;
import com.github.teamfossilsarcheology.fossil.food.Diet;
import com.github.teamfossilsarcheology.fossil.food.FoodMappings;
import com.github.teamfossilsarcheology.fossil.item.ModItems;
import com.github.teamfossilsarcheology.fossil.network.C2SHitPlayerMessage;
import com.github.teamfossilsarcheology.fossil.network.C2SRideRequestMessage;
import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import com.github.teamfossilsarcheology.fossil.network.SyncedEntityDataHelper;
import com.github.teamfossilsarcheology.fossil.network.debug.C2SDisableAIMessage;
import com.github.teamfossilsarcheology.fossil.network.debug.SyncDebugInfoMessage;
import com.github.teamfossilsarcheology.fossil.sounds.ModSounds;
import com.github.teamfossilsarcheology.fossil.util.Gender;
import com.github.teamfossilsarcheology.fossil.util.Version;
import dev.architectury.extensions.network.EntitySpawnExtension;
import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.function.Consumer;

import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfoAI.*;

public abstract class Prehistoric extends TamableAnimal implements GeckoLibMultiPartEntity<Prehistoric>, PlayerRideableJumping, EntitySpawnExtension, PrehistoricAnimatable<Prehistoric>, PrehistoricDebug {

    private static final EntityDataAccessor<CompoundTag> DEBUG = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Boolean> EATING = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> MOOD = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE_TICK = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HUNGER = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FLEEING = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> SLEEPING = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CLIMBING = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Direction> CLIMBING_DIR = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.DIRECTION);
    private static final EntityDataAccessor<Boolean> AGING_DISABLED = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<CompoundTag> DIMENSION_VER = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Byte> GENDER = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> CURRENT_ORDER = SynchedEntityData.defineId(Prehistoric.class, EntityDataSerializers.BYTE);
    private static final int GROW_UP_INTERVAL = 120;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final List<AISystem> aiSystems = new ArrayList<>();
    public final MoodSystem moodSystem = registerSystem(new MoodSystem(this));
    public final SleepSystem sleepSystem = registerSystem(createSleepSystem());
    public final SitSystem sitSystem = registerSystem(new SitSystem(this));
    public final AttackSystem attackSystem = registerSystem(new AttackSystem(this));
    public final StatusParticleSystem statusParticleSystem = registerSystem(new StatusParticleSystem(this));
    public final ClientRidingSystem ridingSystem;
    public final ProceduralTurnAnimation proceduralTurnAnimation = new ProceduralTurnAnimation(this);
    private final AnimationLogic<Prehistoric> animationLogic = new AnimationLogic<>(this);
    private final InstructionSystem instructionSystem = registerSystem(new InstructionSystem(this));
    public final ResourceLocation animationLocation;
    public ResourceLocation textureLocation;
    public long blinkStart;
    public long blinkEnd;
    public int climbTick;
    public int prevClimbTick;
    public Direction prevClimbDirection = Direction.UP;
    protected DinoMatingGoal matingGoal;
    private boolean riderHoldingMountSneak;
    private int fleeTicks = 0;
    private int matingCooldown = random.nextInt(6000) + 6000;
    private int ticksClimbing = 0;
    private int climbingCooldown = 0;
    private Vec3 eatPos;
    private final EntityHitboxData<Prehistoric> hitboxData = EntityHitboxDataFactory.create(this);
    public double swimSpeed;
    private boolean useLowerFluidJumpThreshold;
    /** Set after loading saved dimensions. The real dimensions will be applied (with collision checks) after the first tick */
    private boolean pendingDimensionRefresh;
    protected final Map<VariantRegistry.RegistryObject<?>, VariantCondition.WithVariant<?>> allVariants = new HashMap<>();
    private long synTime = -1;

    protected Prehistoric(EntityType<? extends Prehistoric> entityType, Level level, ResourceLocation animationLocation) {
        super(entityType, level);
        this.animationLocation = animationLocation;
        this.moveControl = new SmoothTurningMoveControl(this);
        this.lookControl = new PrehistoricLookControl(this);
        refreshDimensions();
        if (this.getMobType() == MobType.WATER) {
            this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
            this.getNavigation().getNodeEvaluator().setCanFloat(true);
        }
        setPersistenceRequired();
        if (level.isClientSide) {
            ridingSystem = new ClientRidingSystem(this);
        } else {
            ridingSystem = null;
        }
    }

    protected Prehistoric(EntityType<? extends Prehistoric> entityType, Level level) {
        this(entityType, level, FossilMod.location("animations/entity/" + EntityType.getKey(entityType).getPath() + ".animation.json"));
    }

    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new PrehistoricBodyRotationControl(this);
    }

    @Override
    public @NotNull EntityHitboxData<Prehistoric> getEntityHitboxData() {
        return hitboxData;
    }

    @Override
    public boolean partHurt(MultiPart<Prehistoric> multiPart, @NotNull DamageSource damageSource, float v) {
        return hurt(damageSource, v);
    }

    @Override
    public void setAnchorPos(String boneName, Vec3 localPos) {
        if ("eat_pos".equals(boneName)) {
            eatPos = position().add(localPos);
        }
    }

    @Override
    public boolean canSetAnchorPos(String boneName) {
        return "eat_pos".equals(boneName);
    }

    @Override
    public boolean attackBoxHit(Player player) {
        MessageHandler.SYNC_CHANNEL.sendToServer(new C2SHitPlayerMessage(this, player));
        return true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20)
                .add(Attributes.ATTACK_DAMAGE, 0)
                .add(Attributes.FLYING_SPEED, 0.4f);
    }

    @Override
    protected void registerGoals() {
        matingGoal = new DinoMatingGoal(this, 1);
        goalSelector.addGoal(Util.IMMOBILE, new DinoStayGoal(this));
        goalSelector.addGoal(Util.IMMOBILE + 1, new DinoPanicGoal(this, attributes().sprintMod()));
        goalSelector.addGoal(Util.IMMOBILE + 2, new FloatGoal(this));
        if (aiAttackType() != Attacking.NONE && aiAttackType() != Attacking.JUMP) {
            goalSelector.addGoal(Util.ATTACK + 1, new DelayedAttackGoal<>(this, attributes().sprintMod(), false));
        }
        goalSelector.addGoal(Util.SLEEP + 2, matingGoal);
        if (data().diet() != Diet.PASSIVE) {
            goalSelector.addGoal(Util.NEEDS, new EatFromFeederGoal(this));
            goalSelector.addGoal(Util.NEEDS + 1, new EatItemEntityGoal(this));
            goalSelector.addGoal(Util.NEEDS + 2, new EatBlockGoal(this));
        } else {
            goalSelector.addGoal(Util.NEEDS, new PassiveFoodGoal(this));
        }
        goalSelector.addGoal(Util.NEEDS + 3, new PlayGoal(this, attributes().sprintMod() - 0.15));
        goalSelector.addGoal(Util.WANDER, new DinoFollowOwnerGoal(this, attributes().sprintMod(), 7, 2, false));
        goalSelector.addGoal(Util.WANDER + 1, new DinoWanderGoal(this, 1));
        goalSelector.addGoal(Util.LOOK, new LookAtPlayerGoal(this, Player.class, 8.0f));
        goalSelector.addGoal(Util.LOOK + 1, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new DinoOwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new DinoOwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new DinoHurtByTargetGoal(this));
        targetSelector.addGoal(5, new HuntingTargetGoal(this));

        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LaserPointEntity.class, true));

    }

    @Override
    protected void updateControlFlags() {
        boolean enabled = !isSleeping() && !isWeak() && getControllingPassenger() == null;
        goalSelector.setControlFlag(Goal.Flag.MOVE, enabled && !sitSystem.isSitting());
        goalSelector.setControlFlag(Goal.Flag.JUMP, enabled && !sitSystem.isSitting());
        goalSelector.setControlFlag(Goal.Flag.LOOK, enabled);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(EATING, false);
        entityData.define(MOOD, 0);
        //Quick fix to ensure adults also update AGE_TICK on spawn (which call refreshDimensions)
        entityData.define(AGE_TICK, data().adultAgeInTicks() - 1);
        entityData.define(HUNGER, 0);
        entityData.define(FLEEING, false);
        entityData.define(SITTING, false);
        entityData.define(SLEEPING, false);
        entityData.define(CLIMBING, false);
        entityData.define(CLIMBING_DIR, Direction.UP);
        entityData.define(AGING_DISABLED, false);
        entityData.define(DIMENSION_VER, new CompoundTag());
        entityData.define(DATA_VARIANT, "");
        //TODO: Is this not synced to client?
        entityData.define(GENDER, random.nextBoolean() ? (byte) 1 : 0);
        entityData.define(CURRENT_ORDER, (byte) OrderType.WANDER.ordinal());

        CompoundTag tag = new CompoundTag();
        tag.putBoolean("disableGoalAI", false);
        tag.putBoolean("disableMoveAI", false);
        tag.putBoolean("disableLookAI", false);
        entityData.define(DEBUG, tag);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (level().isClientSide) {
            if (DATA_VARIANT.equals(key) || AGE_TICK.equals(key) || GENDER.equals(key)) {
                refreshTexturePath();
            } else if (CLIMBING_DIR.equals(key)) {
                if (entityData.get(CLIMBING_DIR) != Direction.UP) {
                    //Store climb direction after climbing stopped to undo rotation
                    prevClimbDirection = entityData.get(CLIMBING_DIR);
                }
            } else if (DIMENSION_VER.equals(key)) {
                //Uses the synced dimensions
                refreshDimensions();
            }
        } else if (DATA_CUSTOM_NAME.equals(key)) {
            for (VariantCondition.WithVariant<NameTagCondition> pair : variantsByCondition(NameTagCondition.class)) {
                if (pair.condition().test(this)) {
                    setVariant(VariantRegistry.NAME_TAG, pair);
                    break;
                } else if (allVariants.containsKey(VariantRegistry.NAME_TAG) && Objects.equals(allVariants.get(VariantRegistry.NAME_TAG).condition(), pair.condition())) {
                    clearVariant(VariantRegistry.NAME_TAG);
                }
            }
        }
        if (AGE_TICK.equals(key)) {
            refreshDimensions();
            updateAbilities();
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public void saveAdditionalSpawnData(FriendlyByteBuf buf) {
        buf.writeBoolean(getGender() == Gender.MALE);
        buf.writeInt(getAge());
        buf.writeFloat(getXRot());
        buf.writeFloat(getYRot());
        buf.writeUtf(getVariantId());
        buf.writeFloat(dimensions.width);
        buf.writeFloat(dimensions.height);
        instructionSystem.saveAdditionalSpawnData(buf);
    }

    @Override
    public void loadAdditionalSpawnData(FriendlyByteBuf buf) {
        if (buf.readBoolean()) {
            setGender(Gender.MALE);
        } else {
            setGender(Gender.FEMALE);
        }
        setAgeInTicks(buf.readInt());
        setXRot(buf.readFloat());
        setYRot(buf.readFloat());
        xRotO = getXRot();
        yRotO = getYRot();
        setVariantId(buf.readUtf());
        setFixedDimensions(buf.readFloat(), buf.readFloat());
        refreshTexturePath();
        instructionSystem.loadAdditionalSpawnData(buf);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        aiSystems.forEach(system -> system.saveAdditional(compound));
        compound.putInt("MatingCooldown", getMatingCooldown());
        compound.putInt("Hunger", getHunger());
        compound.putBoolean("Fleeing", isFleeing());
        compound.putBoolean("Climbing", isClimbing());
        compound.putInt("TicksClimbing", ticksClimbing);
        compound.putInt("ClimbingCooldown", climbingCooldown);
        compound.putByte("CurrentOrder", (byte) getCurrentOrder().ordinal());
        compound.putFloat("YBodyRot", yBodyRot);
        compound.putFloat("YHeadRot", yHeadRot);
        compound.putBoolean("AgingDisabled", isAgingDisabled());
        compound.putByte("Gender", (byte) getGender().ordinal());
        compound.putFloat("Width", dimensions.width);
        compound.putFloat("Height", dimensions.height);
        ListTag saved = new ListTag();
        for (Map.Entry<VariantRegistry.RegistryObject<?>, VariantCondition.WithVariant<?>> entry : allVariants.entrySet()) {
            //Save condition
            if (entry.getValue().condition().shouldSave()) {
                saved.add(entry.getKey().save(new CompoundTag(), entry.getValue()));
            }
        }
        compound.put("Variants", saved);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        aiSystems.forEach(system -> system.load(compound));
        //The exact saved bounding box will be restored in load()
        if (compound.contains("Age", Tag.TAG_ANY_NUMERIC)) {
            setAgeInTicks(compound.getInt("Age"));
        } else {
            setAgeInDays(data().adultAgeDays());
        }
        setMatingCooldown(compound.getInt("MatingCooldown"));
        if (compound.contains("Hunger", Tag.TAG_ANY_NUMERIC)) {
            setHunger(compound.getInt("Hunger"));
        } else {
            setHunger(getMaxHunger());
        }
        setFleeing(compound.getBoolean("Fleeing"));
        setClimbing(compound.getBoolean("Climbing"));
        ticksClimbing = compound.getInt("TicksClimbing");
        climbingCooldown = compound.getInt("ClimbingCooldown");
        if (compound.contains("CurrentOrder", Tag.TAG_BYTE)) {
            setCurrentOrder(OrderType.values()[compound.getByte("CurrentOrder")]);
        }
        yBodyRot = compound.getFloat("YBodyRot");
        yHeadRot = compound.getFloat("YHeadRot");
        setAgingDisabled(compound.getBoolean("AgingDisabled"));
        if (compound.contains("Gender", Tag.TAG_STRING)) {
            //Stored in mobs pre-1.9.4.2
            if ("female".equalsIgnoreCase(compound.getString("Gender"))) {
                setGender(Gender.FEMALE);
            } else {
                setGender(Gender.MALE);
            }
        } else if (compound.contains("Gender", Tag.TAG_ANY_NUMERIC)) {
            setGender(Gender.values()[compound.getByte("Gender")]);
        }
        ListTag saved = compound.getList("Variants", Tag.TAG_COMPOUND);
        allVariants.clear();
        for (Tag savedTag : saved) {
            CompoundTag tag = (CompoundTag) savedTag;
            VariantRegistry.RegistryObject<? extends VariantCondition> type = VariantRegistry.RegistryObject.parse(tag);
            if (type == null) {
                continue;
            }
            String variantId = tag.getString("VariantId");
            if (variants().containsKey(variantId)) {
                allVariants.put(type, VariantCondition.WithVariant.of(type.serializer().load(tag), variants().get(variantId)));
            }
        }
    }

    @Override
    public void load(CompoundTag compound) {
        super.load(compound);
        allVariants.remove(VariantRegistry.CONFIG);
        for (VariantCondition.WithVariant<ConfigCondition> pair : variantsByCondition(ConfigCondition.class)) {
            if (pair.condition().test()) {
                setVariant(VariantRegistry.CONFIG, pair);
                break;
            }
        }
        VariantCondition.WithVariant<?> savedDate = allVariants.get(VariantRegistry.DATE);
        if (savedDate == null || !savedDate.condition().shouldSave()) {
            allVariants.remove(VariantRegistry.DATE);
            for (VariantCondition.WithVariant<DateCondition> pair : variantsByCondition(DateCondition.class)) {
                if (pair.condition().test(random, ZonedDateTime.now(ZoneId.systemDefault()), false)) {
                    setVariant(VariantRegistry.DATE, pair);
                    break;
                }
            }
        }
        refreshVariant();
        if (!level().isClientSide && compound.contains("Width", Tag.TAG_FLOAT) && compound.contains("Height", Tag.TAG_FLOAT)) {
            //Collision checks are not possible while loading. Restore the exact bounding box the mob was saved with
            //and let the normal growth logic in refreshDimensions handle the rest after the first tick
            setFixedDimensions(compound.getFloat("Width"), compound.getFloat("Height"));
            pendingDimensionRefresh = true;
        }
    }

    private void setFixedDimensions(float width, float height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        dimensions = EntityDimensions.fixed(width, height);
        eyeHeight = calculateEyeHeight(getPose(), dimensions);
        reapplyPosition();
        syncDimensions();
    }

    private void syncDimensions() {
        if (!level().isClientSide) {
            CompoundTag tag = new CompoundTag();
            tag.putFloat("Width", dimensions.width);
            tag.putFloat("Height", dimensions.height);
            entityData.set(DIMENSION_VER, tag);
        }
    }

    @Override
    public void refreshDimensions() {
        EntityDimensions oldDimensions = dimensions;
        Pose pose = getPose();
        EntityDimensions newDimensions = getDimensions(pose);
        if (level().isClientSide) {
            //The server decides the dimensions because the client can't do the collision checks
            CompoundTag tag = entityData.get(DIMENSION_VER);
            if (tag.contains("Width", Tag.TAG_FLOAT) && tag.contains("Height", Tag.TAG_FLOAT)) {
                newDimensions = EntityDimensions.fixed(tag.getFloat("Width"), tag.getFloat("Height"));
            }
        }
        dimensions = newDimensions;
        eyeHeight = calculateEyeHeight(pose, newDimensions);
        reapplyPosition();
        if (!level().isClientSide && !firstTick && !noPhysics && (newDimensions.width > oldDimensions.width || newDimensions.height > oldDimensions.height)) {
            double wDiff = Math.max(0.0, newDimensions.width - oldDimensions.width) + 1.0E-6;
            double hDiff = Math.max(0.0, newDimensions.height - oldDimensions.height) + 1.0E-6;
            //A lot more usable for large mobs. Previosuly it checked too many blocks
            Vec3 offset = Util.fastFindFreePosition(this, wDiff, hDiff);
            if (offset != null) {
                if (offset != Vec3.ZERO) {
                    setPos(position().add(offset));
                }
            } else {
                //This should prevent mobs from phasing through blocks while growing up
                dimensions = oldDimensions;
                eyeHeight = calculateEyeHeight(pose, oldDimensions);
                reapplyPosition();
            }
        }
        syncDimensions();
        for (MultiPart<?> part : getEntityHitboxData().getCustomParts()) {
            part.getEntity().refreshDimensions();
        }
    }

    @Override
    public @NotNull EntityDimensions getDimensions(Pose poseIn) {
        return getType().getDimensions().scale(getScale());
    }

    @Override
    public float getEyeHeight(Pose pose) {
        return calculateEyeHeight(pose, getDimensions(pose));
    }

    protected float calculateEyeHeight(Pose pose, EntityDimensions dimensions) {
        return pose == Pose.SLEEPING ? dimensions.height * getSleepEyeHeightFactor() : getStandingEyeHeight(pose, dimensions);
    }

    /**
     * @return the eye height while sleeping as a fraction of the (sleeping) hitbox height
     */
    protected float getSleepEyeHeightFactor() {
        return 0.2f;
    }

    public float getBoundingBoxYOffset(Pose pose) {
        return 0;
    }

    @Override
    protected @NotNull AABB makeBoundingBox() {
        AABB box = super.makeBoundingBox();
        float yOffset = getBoundingBoxYOffset(getPose());
        return yOffset == 0 ? box : box.move(0, yOffset, 0);
    }

    protected Pose getTargetPose() {
        return isSleeping() || sitSystem.isSitting() || isWeak() ? Pose.SLEEPING : Pose.STANDING;
    }

    public void updatePose() {
        setPose(getTargetPose());
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelIn, DifficultyInstance difficultyIn, MobSpawnType reason, @Nullable SpawnGroupData spawnDataIn, @Nullable CompoundTag dataTag) {
        //Skip AgeableMob#finalizeSpawn
        getAttribute(Attributes.FOLLOW_RANGE).addPermanentModifier(new AttributeModifier("Random spawn bonus", this.random.nextGaussian() * 0.05, AttributeModifier.Operation.MULTIPLY_BASE));
        if (spawnDataIn instanceof PrehistoricGroupData prehistoricGroupData) {
            setAgeInDays(prehistoricGroupData.ageInDays());
        } else if (spawnDataIn instanceof AgeableMobGroupData ageableMobGroupData) {
            if (ageableMobGroupData.isShouldSpawnBaby() && random.nextFloat() <= ageableMobGroupData.getBabySpawnChance()) {
                setAgeInDays(0);
            }
        } else if (spawnDataIn == null) {
            setAgeInDays(data().adultAgeDays());
        }
        updateAbilities();
        setHunger(getMaxHunger() / (reason == MobSpawnType.SPAWN_EGG ? 1 : 2));
        refreshDimensions();
        moodSystem.setPlayingCooldown(0);
        setMatingCooldown(24000);
        heal(getMaxHealth());
        setCurrentOrder(OrderType.WANDER);
        setNoAi(false);
        for (VariantCondition.WithVariant<ConfigCondition> pair : variantsByCondition(ConfigCondition.class)) {
            if (pair.condition().test()) {
                setVariant(VariantRegistry.CONFIG, pair);
                break;
            }
        }
        for (VariantCondition.WithVariant<DateCondition> pair : variantsByCondition(DateCondition.class)) {
            if (pair.condition().test(random, ZonedDateTime.now(ZoneId.systemDefault()), true)) {
                setVariant(VariantRegistry.DATE, pair);
                break;
            }
        }
        if (dataTag != null) {
            for (VariantCondition.WithVariant<NbtCondition> pair : variantsByCondition(NbtCondition.class)) {
                if (pair.condition().test(dataTag)) {
                    setVariant(VariantRegistry.NBT, pair);
                    break;
                }
            }
        }
        return spawnDataIn;
    }

    public OrderType getCurrentOrder() {
        return OrderType.values()[entityData.get(CURRENT_ORDER)];
    }

    public void setCurrentOrder(@NotNull OrderType orderType) {
        entityData.set(CURRENT_ORDER, (byte) orderType.ordinal());
    }

    @Override
    public boolean isImmobile() {
        //Sleeping and sitting are really only here for something like WallClimberNav which moves the mob even after it has been stopped
        return super.isImmobile() || isWeak() || isSleeping() || sitSystem.isSitting();
    }

    @Override
    public void push(double x, double y, double z) {
        EntityDimensions dimensions = getDimensions(Pose.STANDING);
        float max = Math.max(dimensions.width, dimensions.height);
        if (max < 3) {
            float mult = Mth.lerp((Math.max(max, 1) - 1) / 2f, 1, 0);
            super.push(x * mult, y, z * mult);
        }
    }

    @Override
    public boolean isPushable() {
        return super.isPushable() && !isVehicle();
    }

    public boolean hasTarget() {
        return getTarget() != null || moodSystem.getToyTarget() != null;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return super.canBeLeashed(player) && isOwnedBy(player);
    }

    public boolean canBeRidden() {
        return data().riding().canBeRidden() && !isWeak();
    }

    /**
     * Called on the server when the owner tries to ride this mob even though {@link #canBeRidden()} returned false
     */
    protected void onRidingDenied(Player player) {
    }

    public boolean shouldIgnoreSneakDismount(Player player) {
        if (riderHoldingMountSneak && getRidingPlayer() == player && player.isShiftKeyDown()) {
            return true;
        }
        riderHoldingMountSneak = false;
        return false;
    }

    @Nullable
    public Player getRidingPlayer() {
        return getControllingPassenger() instanceof Player player ? player : null;
    }

    @Override
    protected float tickHeadTurn(float yRot, float animStep) {
        if (isVehicle()) {
            return animStep;
        }
        if (isSleeping() || sitSystem.isSitting() || isWeak()) {
            return animStep;
        }
        return super.tickHeadTurn(yRot, animStep);
    }

    @Override
    public double getPassengersRidingOffset() {
        return getBbHeight() * 0.85;
    }

    @Override
    public void positionRider(Entity passenger, MoveFunction callback) {
        super.positionRider(passenger, callback);
        if (level().isClientSide) {
            ridingSystem.positionRider(passenger, callback);
        } else {
            getEntityHitboxData().getAnchorData().getAnchorPos("rider_pos").ifPresent(pos -> {
                if (passenger instanceof Player) {
                    callback.accept(passenger, pos.x, pos.y + passenger.getMyRidingOffset() - 0.2, pos.z);
                } else {
                    callback.accept(passenger, pos.x, pos.y + passenger.getMyRidingOffset(), pos.z);
                }
            });
        }
    }

    //Copied from AbstractHorse
    @Nullable
    private Vec3 getDismountLocationInDirection(Vec3 direction, LivingEntity passenger) {
        double d = getX() + direction.x;
        double e = getBoundingBox().minY;
        double f = getZ() + direction.z;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (Pose pose : passenger.getDismountPoses()) {
            mutableBlockPos.set(d, e, f);
            double g = getBoundingBox().maxY + 0.75;

            do {
                double h = level().getBlockFloorHeight(mutableBlockPos);
                if (mutableBlockPos.getY() + h > g) {
                    break;
                }

                if (DismountHelper.isBlockFloorValid(h)) {
                    AABB aABB = passenger.getLocalBoundsForPose(pose);
                    Vec3 vec3 = new Vec3(d, mutableBlockPos.getY() + h, f);
                    if (DismountHelper.canDismountTo(level(), passenger, aABB.move(vec3))) {
                        passenger.setPose(pose);
                        return vec3;
                    }
                }

                mutableBlockPos.move(Direction.UP);
            } while (mutableBlockPos.getY() >= g);
        }

        return null;
    }

    @Override
    public @NotNull Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 vec3 = getCollisionHorizontalEscapeVector(getBbWidth(), passenger.getBbWidth(), getYRot() + (passenger.getMainArm() == HumanoidArm.RIGHT ? 90 : -90));
        Vec3 vec32 = getDismountLocationInDirection(vec3, passenger);
        if (vec32 != null) {
            return vec32;
        } else {
            Vec3 vec33 = getCollisionHorizontalEscapeVector(getBbWidth(), passenger.getBbWidth(), getYRot() + (passenger.getMainArm() == HumanoidArm.LEFT ? 90 : -90));
            Vec3 vec34 = getDismountLocationInDirection(vec33, passenger);
            return vec34 != null ? vec34 : position();
        }
    }

    public double getJumpStrength() {
        return 0.5;
    }

    public double getFullJumpStrength() {
        return getJumpStrength() * getBlockJumpFactor();
    }

    @Override
    public boolean canJump() {
        return isVehicle();
    }

    @Override
    public void handleStartJump(int i) {
        playSound(SoundEvents.HORSE_JUMP, 0.4f, 1);
    }

    @Override
    public void handleStopJump() {
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        ridingSystem.onPlayerJump(jumpPower);
    }

    // @Override
    public boolean canBeControlledByRider() {
        return data().riding().canBeRidden() && isOwnedBy(getControllingPassenger());
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (isImmobile() && !isVehicle()) {
            super.travel(Vec3.ZERO);
            return;
        }
        LivingEntity rider = getControllingPassenger();
        if (rider == null || !canBeControlledByRider()) {
            super.travel(travelVector);
            return;
        }
        if (level().isClientSide) {
            ridingSystem.tick(rider);
        }
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        for (Entity passenger : getPassengers()) {
            if (passenger instanceof Player player && isOwnedBy(player) && getTarget() != passenger) {
                return player;
            }
        }
        return null;
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource source) {
        if (aiClimbType() == Climbing.ARTHROPOD || aiMovingType() == Moving.WALK_AND_GLIDE || aiMovingType() == Moving.FLIGHT) {
            return false;
        } else {
            return super.causeFallDamage(distance, damageMultiplier, source);
        }
    }

    public boolean hasToSwim() {
        if (aiMovingType() == PrehistoricEntityInfoAI.Moving.AQUATIC) {
            //Shouldn't be called by purely aquatic mobs but just to be sure
            return true;
        }
        if (!isInWater()) {
            return false;
        }
        int maxWaterHeightToStand = Math.max(0, Mth.floor(getEyeHeight() - 0.12));
        if (isEyeInFluid(FluidTags.WATER) || maxWaterHeightToStand == 0) {
            return true;
        } else {
            BlockPos groundPos = null;
            //Find ground
            BlockPos.MutableBlockPos below = blockPosition().mutable();
            for (int i = 0; i < maxWaterHeightToStand; i++) {
                below.move(0, -1, 0);
                if (!level().getBlockState(below).getCollisionShape(level(), below).isEmpty()) {
                    groundPos = below;
                    break;
                }
            }
            //If water column above ground too high
            if (groundPos == null || !level().getFluidState(groundPos.above(maxWaterHeightToStand)).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public double getFluidJumpThreshold() {
        if (useLowerFluidJumpThreshold) {
            return super.getFluidJumpThreshold();
        }
        return 0.9 * getEyeHeight();
    }

    private void setUseLowerFluidJumpThreshold(boolean b) {
        this.useLowerFluidJumpThreshold = b;
    }

    @Override
    public void setSprinting(boolean sprinting) {
        super.setSprinting(sprinting);
        AttributeInstance attributeInstance = this.getAttribute(Attributes.MOVEMENT_SPEED);
        //LivingEntity SPEED_MODIFIER_SPRINTING_UUID
        if (attributeInstance.getModifier(UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D")) != null) {
            attributeInstance.removeModifier(UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D"));
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (isInWater() && horizontalCollision) {
            //Needed because the lower threshold prevents jumping out of water
            setUseLowerFluidJumpThreshold(true);
        } else if (!isInWater()) {
            setUseLowerFluidJumpThreshold(false);
        }
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();

        if (getRidingPlayer() != null) {
            setMaxUpStep(1);
        } else {
            setMaxUpStep(0.6f);
        }
        updatePose();

        if (!level().isClientSide) {
            if (synTime > 0 && synTime >= level().getGameTime()) {
                synTime = -1;
                //TLDR: Idk why but on fabric if the entity gets loaded in, the ClientboundSetEntityDataPacket gets handled faster than the Architectury SpawnEntityPacket. To me: see trello for detailed reason
                ((SyncedEntityDataHelper) getEntityData()).fossilsArcheologyRevival$markNonDefaultAsDirty();
            }
            if (!isVehicle()) {
                setSprinting(getDeltaMovement().horizontalDistance() > 0.06 && getMoveControl().getSpeedModifier() >= attributes().sprintMod());
            }
            if (getHunger() > getMaxHunger()) {
                setHunger(getMaxHunger());
            }
            if (getMatingCooldown() > 0) {
                setMatingCooldown(getMatingCooldown() - 1);
            }
            if (FossilConfig.isEnabled(FossilConfig.HEALING_DINOS) && random.nextInt(500) == 0 && deathTime == 0) {
                heal(1);
            }

            if (Version.debugEnabled()) {
                MessageHandler.DEBUG_CHANNEL.sendToPlayers(((ServerLevel) level()).getPlayers(serverPlayer -> serverPlayer.distanceTo(this) < 16),
                        new SyncDebugInfoMessage(getId(), getGender().name(), getAge(), matingCooldown, moodSystem.getPlayingCooldown(), climbingCooldown, getHunger(), moodSystem.getMood()));
            }
            aiSystems.forEach(AISystem::serverTick);
            if (horizontalCollision && data().breaksBlocks() && moodSystem.getMood() < 0) {
                breakBlock((float) FossilConfig.getDouble(FossilConfig.BLOCK_BREAK_HARDNESS));
            }
            if (isFleeing()) {
                fleeTicks++;
                if (fleeTicks > getFleeingCooldown()) {
                    this.setFleeing(false);
                    fleeTicks = 0;
                }
            }

            if (isVehicle() && getHunger() < getMaxHunger() * 0.25) {
                Player rider = getRidingPlayer();
                if (rider != null) {
                    //TODO: Move to the serverside riding system and delay the stopRiding until actionDelay
                    rider.displayClientMessage(Component.translatable("entity.fossil.ride.too_hungry", getName()), true);
                    rider.stopRiding();
                    level().broadcastEntityEvent(this, ANGRY_VILLAGER_PARTICLES);
                    startAttack();
                }
            }
        } else {
            aiSystems.forEach(AISystem::clientTick);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            proceduralTurnAnimation.tick();
            getAnimationLogic().clientTick();
            //Used for smooth rotation
            prevClimbTick = climbTick;
            if (isClimbing()) {
                climbTick = Math.min(5, climbTick + 1);
            } else {
                climbTick = Math.max(0, climbTick - 1);
            }
        } else {
            if (pendingDimensionRefresh && !firstTick) {
                //Grow from the saved dimensions to the current ones. This will run the collision checks
                pendingDimensionRefresh = false;
                refreshDimensions();
            }
            if (!isAgingDisabled() && canAgeUpNaturally()) {
                setAgeInTicks(getAge() + 1);
            }
            if (tickCount % 1200 == 0 && getHunger() > 0 && FossilConfig.isEnabled(FossilConfig.ENABLE_HUNGER)) {
                if (!isNoAi()) {
                    setHunger(getHunger() - 1);
                } else {
                    setHunger(getMaxHunger());
                    setHealth(getMaxHealth());
                }
            }
            if (tickCount % 40 == 0 && getHunger() == 0 && getHealth() > (FossilConfig.isEnabled(FossilConfig.ENABLE_STARVATION) ? 0 : getMaxHealth() / 2)) {
                hurt(level().damageSources().starve(), 1);
            }

            if (aiClimbType() == Climbing.ARTHROPOD) {
                if (isClimbing()) {
                    ticksClimbing++;
                    boolean onCooldown = ticksClimbing >= 100 || level().getBlockState(blockPosition().above()).isSolid();
                    if (!horizontalCollision || onCooldown) {
                        stopClimbing();
                        ticksClimbing = 0;
                        if (onCooldown) {
                            climbingCooldown = 900;
                        }
                    } else {
                        Pair<Direction, Double> dir = Util.getClosestSide(getBoundingBox(), blockPosition());
                        entityData.set(CLIMBING_DIR, dir.key());
                        if (getDeltaMovement().horizontalDistance() < Mth.EPSILON) {
                            //Climbing in corner
                            setYRot(dir.key().toYRot());
                        }
                    }
                } else {
                    climbingCooldown--;
                    if (canClimb()) {
                        ticksClimbing = 0;
                        setClimbing(true);
                    }
                }
            }
        }
    }

    @Override
    protected @NotNull MovementEmission getMovementEmission() {
        return MovementEmission.EVENTS;
    }

    protected boolean canClimb() {
        return climbingCooldown <= 0 && horizontalCollision && !sleepSystem.wantsToSleep() && !isSleeping();
    }

    private float scaleOverride = -1;

    public void setScaleOverride(float scaleOverride) {
        this.scaleOverride = scaleOverride;
    }

    @Override
    public float getScale() {
        if (scaleOverride > 0) {
            return scaleOverride;
        }
        if (isAdult()) {
            return data().maxScale() * getGenderedScale();
        }
        float step = (data().maxScale() - data().minScale()) / ((data().adultAgeInTicks()) + 1);
        return (data().minScale() + step * getAge()) * getGenderedScale();
    }

    public float getGenderedScale() {
        return 1;
    }

    @Override
    public int getExperienceReward() {
        float base = 6 * getBbWidth() * (data().diet() == Diet.HERBIVORE ? 1 : 2)
                * (aiTameType() == Taming.GEM ? 2 : 1)
                * (aiAttackType() == Attacking.BASIC ? 1 : 1.25f);
        return Mth.floor((float) Math.min(data().adultAgeDays(), getAgeInDays()) * base);
    }

    public void updateAbilities() {
        float scale = (data().minScale() + (data().maxScale() - data().minScale()) / (data().adultAgeInTicks()) * getAge());
        scale = Math.min(scale, data().maxScale());
        if (!level().isClientSide) {
            double percent = Math.min((double) getAge() / data().adultAgeInTicks(), 1);
            getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(Mth.lerp(percent, attributes().baseKnockBackResistance(), attributes().maxKnockBackResistance()));

            double speed = Util.calculateSpeed(data(), scale, false);

            double healthDifference = getAttributeValue(Attributes.MAX_HEALTH);
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.round(Mth.lerp(percent, attributes().baseHealth(), attributes().maxHealth())));
            healthDifference = getAttributeValue(Attributes.MAX_HEALTH) - healthDifference;
            if (healthDifference > 0) {
                heal((float) healthDifference);
            }
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(Math.round(Mth.lerp(percent, attributes().baseDamage(), attributes().maxDamage())));
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(speed);
            getAttribute(Attributes.ARMOR).setBaseValue(Mth.lerp(percent, attributes().baseArmor(), attributes().maxArmor()));
        }
        swimSpeed = Util.calculateSpeed(data(), scale, true);
    }

    public void breakBlock(float maxHardness) {
        if (!FossilConfig.isEnabled(FossilConfig.DINOS_BREAK_BLOCKS) || !level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return;
        }
        if (!isAdult() || !isHungry()) {
            return;
        }
        AABB aabb = getBoundingBox().inflate(0.1, 0, 0.1);
        boolean waterMob = this instanceof PrehistoricSwimming;
        int lowest = Mth.floor(aabb.minY) + (waterMob ? 0 : 1);
        for (BlockPos targetPos : BlockPos.betweenClosed(Mth.floor(aabb.minX), lowest, Mth.floor(aabb.minZ), Mth.floor(aabb.maxX), Mth.ceil(aabb.maxY), Mth.floor(aabb.maxZ))) {
            if (Util.canBreak(level(), targetPos, maxHardness)) {
                setDeltaMovement(getDeltaMovement().multiply(0.6, 1, 0.6));
                level().destroyBlock(targetPos, random.nextInt(10) == 0, this);
                if (waterMob && targetPos.getY() == lowest && isInWater()) {
                    level().setBlock(targetPos, Blocks.WATER.defaultBlockState(), 3);
                }
            }
        }
    }

    @Override
    public boolean isSleeping() {
        return entityData.get(SLEEPING);
    }

    @Override
    public void startSleeping(BlockPos pos) {
    }

    @Override
    public void stopSleeping() {
    }

    @Override
    public boolean onClimbable() {
        return aiClimbType() == Climbing.ARTHROPOD && isClimbing();
    }

    public boolean isClimbing() {
        return entityData.get(CLIMBING);
    }

    public void setClimbing(boolean climbing) {
        this.entityData.set(CLIMBING, climbing);
    }

    public void stopClimbing() {
        setClimbing(false);
        entityData.set(CLIMBING_DIR, Direction.UP);
    }

    public Direction getClimbingDirection() {
        return entityData.get(CLIMBING_DIR);
    }

    public boolean isFleeing() {
        return entityData.get(FLEEING);
    }

    public void setFleeing(boolean fleeing) {
        entityData.set(FLEEING, fleeing);
    }

    protected int getFleeingCooldown() {
        if (this.getLastHurtByMob() != null) {
            int i = (int) (Math.max(this.getLastHurtByMob().getBbWidth() / 2F, 1) * 95);
            int j = (int) (Math.min(this.getBbWidth() / 2F, 0.5D) * 50);
            return i - j;
        }
        return 100;
    }

    public boolean isAdult() {
        return getAgeInDays() >= data().adultAgeDays();
    }

    public boolean isTeen() {
        return getAgeInDays() >= data().teenAgeDays() && getAgeInDays() < data().adultAgeDays();
    }

    @Override
    public boolean isBaby() {
        return getAgeInDays() < data().teenAgeDays();
    }

    @Override
    public void setBaby(boolean baby) {
        setAgeInDays(baby ? 0 : data().adultAgeDays());
    }

    public int getAgeInDays() {
        return getAge() / 24000;
    }

    public void setAgeInDays(int days) {
        setAgeInTicks(days * 24000);
    }

    @Override
    public int getAge() {
        return level().isClientSide ? entityData.get(AGE_TICK) : age;
    }

    @Override
    public void setAge(int age) {
    }

    public void setAgeInTicks(int age) {
        if (isAgingDisabled()) {
            return;
        }
        if (tickCount % GROW_UP_INTERVAL == 0 || age > this.age + GROW_UP_INTERVAL || age < this.age - GROW_UP_INTERVAL) {
            this.age = age;
            entityData.set(AGE_TICK, age);
        } else {
            this.age = age;
        }
    }

    public void grow(int ageInDays) {
        if (isAgingDisabled()) {
            return;
        }
        setAgeInDays(getAgeInDays() + ageInDays);
        updateAbilities();
        level().broadcastEntityEvent(this, GROW_UP_PARTICLES);
    }

    public boolean isAgingDisabled() {
        return this.entityData.get(AGING_DISABLED);
    }

    protected boolean canAgeUpNaturally() {
        return true;
    }

    public void setAgingDisabled(boolean isAgingDisabled) {
        this.entityData.set(AGING_DISABLED, isAgingDisabled);
    }

    @Override
    public boolean canMate(Animal otherAnimal) {
        if (otherAnimal == this || otherAnimal.getClass() != getClass() || moodSystem.getMood() <= 50 || !isAdult() || getMatingCooldown() > 0) {
            return false;
        }
        Prehistoric other = ((Prehistoric) otherAnimal);
        return other.getGender() != getGender() && other.isAdult() && other.getMatingCooldown() <= 0 && other.moodSystem.getMood() > 50 && (matingGoal.getPartner() == null || matingGoal.getPartner() == otherAnimal);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob otherParent) {
        if (otherParent instanceof Prehistoric) {
            Entity baby = info().entityType().create(level());
            if (baby instanceof Prehistoric prehistoricBaby) {
                prehistoricBaby.finalizeSpawn((ServerLevelAccessor) level(), level().getCurrentDifficultyAt(blockPosition()),
                        MobSpawnType.BREEDING, new Prehistoric.PrehistoricGroupData(0), null);
                prehistoricBaby.grow(0);
                return prehistoricBaby;
            }
        }
        return null;
    }

    public void procreate(Prehistoric other) {
        if (getGender() == Gender.MALE) {
            setTarget(null);
            return;
        }
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        if (random.nextInt(100) == 0 || Month.APRIL.equals(today.getMonth()) && today.getDayOfMonth() == 1) {
            playSound(ModSounds.MUSIC_MATING.get(), 1, 1);
        }
        if (!level().isClientSide) {
            Entity hatchling;
            if (info().mobType == PrehistoricMobType.MAMMAL) {
                hatchling = getType().create(level());
            } else if (info().birdEggItem != null) {
                hatchling = new ItemEntity(level(), getX(), getY(), getZ(), new ItemStack(info().birdEggItem));
            } else if (FossilConfig.isEnabled(FossilConfig.EGGS_LIKE_CHICKENS) || info().isViviparousAquatic()) {
                hatchling = new ItemEntity(level(), getX(), getY(), getZ(), new ItemStack(info().eggItem));
            } else {
                hatchling = ModEntities.DINOSAUR_EGG.get().create(level());
                ((DinosaurEgg) hatchling).setPrehistoricEntityInfo(info());

                if (getOwner() instanceof ServerPlayer player) {
                    Advancement adv = ((ServerLevel) level()).getServer().getAdvancements().getAdvancement(DinosaurEgg.GOLDEN_EGG_ADV);
                    if (adv != null && player.getAdvancements().getOrStartProgress(adv).isDone()) {
                        ((DinosaurEgg) hatchling).setGoldenEgg(random.nextFloat() < 0.05);
                    }
                }
            }
            setTarget(null);
            hatchling.moveTo(getX(), getY(), getZ(), yBodyRot, 0);
            if (hatchling instanceof Prehistoric prehistoricHatchling) {
                prehistoricHatchling.finalizeSpawn((ServerLevelAccessor) level(), level().getCurrentDifficultyAt(blockPosition()),
                        MobSpawnType.BREEDING, new Prehistoric.PrehistoricGroupData(0), null);
                prehistoricHatchling.grow(0);
                if (prehistoricHatchling.aiTameType() == PrehistoricEntityInfoAI.Taming.IMPRINTING && getOwner() instanceof Player player && distanceTo(player) < 32) {
                    prehistoricHatchling.tame(player);
                }
            }
            level().addFreshEntity(hatchling);
        }
    }

    public BlockPos getBlockPosBelowAffectingMovement() {
        return getBlockPosBelowThatAffectsMyMovement();
    }

    public int getMatingCooldown() {
        return matingCooldown;
    }

    public void setMatingCooldown(int cooldown) {
        this.matingCooldown = cooldown;
    }

    public Gender getGender() {
        return Gender.values()[entityData.get(GENDER)];
    }

    public void setGender(@NotNull Gender gender) {
        entityData.set(GENDER, (byte) gender.ordinal());
    }

    public @NotNull String getVariantId() {
        return entityData.get(DATA_VARIANT);
    }

    private void setVariantId(@NotNull String variant) {
        entityData.set(DATA_VARIANT, variant);
    }

    protected void refreshVariant() {
        setVariantId(VariantRegistry.getHighestPriority(allVariants).map(Variant::getVariantId).orElse(""));
    }

    private void clearVariant(VariantRegistry.RegistryObject<?> type) {
        if (allVariants.containsKey(type)) {
            String removedVariant = allVariants.get(type).variant().getVariantId();
            if (entityData.get(DATA_VARIANT).equals(removedVariant)) {
                setVariantId("");
            }
        }
        allVariants.remove(type);
        VariantRegistry.getHighestPriority(allVariants).ifPresent(variant -> setVariantId(variant.getVariantId()));
    }

    private <T extends VariantCondition> void setVariant(VariantRegistry.RegistryObject<?> type, @NotNull VariantCondition.WithVariant<T> pair) {
        allVariants.put(type, pair);
        VariantRegistry.getHighestPriority(allVariants).ifPresent(variant -> setVariantId(variant.getVariantId()));
    }

    public int getClimbingCooldown() {
        return climbingCooldown;
    }

    public void setClimbingCooldown(int cooldown) {
        this.climbingCooldown = cooldown;
    }

    public boolean isWeak() {
        return (aiTameType() == Taming.AQUATIC_GEM || aiTameType() == Taming.GEM) && getHealth() < 8 && isAdult() && !isTame();
    }

    public int getMaxHunger() {
        return data().maxHunger();
    }

    public boolean isHungry() {
        return getHunger() < getMaxHunger() * 0.75F;
    }

    public boolean isDeadlyHungry() {
        return getHunger() < getMaxHunger() * 0.25F;
    }

    public int getHunger() {
        return this.entityData.get(HUNGER);
    }

    public void setHunger(int hunger) {
        entityData.set(HUNGER, Math.min(hunger, getMaxHunger()));
    }

    public boolean eatItem(ItemStack stack) {
        if (stack != null && (FoodMappings.getFoodAmount(stack.getItem(), data().diet()) != 0)) {
            moodSystem.increaseMood(5);
            feed(FoodMappings.getFoodAmount(stack.getItem(), data().diet()));
            stack.shrink(1);
            animationLogic.triggerAnimation(AnimationLogic.EAT_CTRL, nextEatingAnimation(), AnimationCategory.EAT);
            gameEvent(GameEvent.EAT);
            return true;
        }
        return false;
    }

    public void feed(int foodAmount) {
        setHunger(getHunger() + foodAmount);
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity killedEntity) {
        if (super.killedEntity(level, killedEntity)) {
            if (data().diet() != Diet.HERBIVORE) {
                feed(FoodMappings.getMobFoodPoints(killedEntity, data().diet()));
                heal(FoodMappings.getMobFoodPoints(killedEntity, data().diet()) / 10f);
                moodSystem.increaseMood(25);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source == level().damageSources().inWall()) {
            return false;
        }
        boolean wasWeak = isWeak();
        boolean hurt = super.hurt(source, amount);
        if (hurt) {
            if (getLastHurtByMob() instanceof Player player && getOwner() == player && moodSystem.getMoodFace() == PrehistoricMoodType.SAD) {
                setOwnerUUID(null);
                setTame(false);
                moodSystem.increaseMood(-15);
                player.displayClientMessage(Component.translatable("entity.fossil.situation.betrayed", getName()), true);
            }

            if (amount > 0) {
                sleepSystem.setSleeping(false);
            }
            if (source.getEntity() != null) {
                moodSystem.increaseMood(-5);
            }
            if (aiTameType() == Taming.GEM) {
                if (source.getDirectEntity() instanceof AbstractArrow arrow && arrow.getPierceLevel() >= 2) {
                    //Apex mobs have piercing reduction
                    arrow.setPierceLevel((byte) (arrow.getPierceLevel() - 2));
                }
                if (source.getEntity() instanceof ServerPlayer player && !wasWeak && isWeak() && source.getDirectEntity() instanceof ScarabBowArrow arrow && arrow.fossilsArcheologyRevival$isShotFromScarabBow()) {
                    ModTriggers.APEX_DEFEATED_BY_SCARAB_BOW_TRIGGER.trigger(player);
                }
            }
        }
        return hurt;
    }

    @Override
    public boolean isDamageSourceBlocked(DamageSource source) {
        if (aiTameType() == Taming.GEM && source.is(DamageTypeTags.IS_PROJECTILE)) {
            if (source.getDirectEntity() instanceof ScarabBowArrow arrow && arrow.fossilsArcheologyRevival$isShotFromScarabBow()) {
                return false;
            }
            if (source.getDirectEntity() instanceof AbstractArrow arrow && arrow.getPierceLevel() >= 2) {
                return false;
            }
            return true;
        }
        return super.isDamageSourceBlocked(source);
    }

    @Override
    protected void reassessTameGoals() {
        if (!isTame()) {
            setCurrentOrder(OrderType.WANDER);
        }
    }

    @Override
    public @NotNull InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            //The client decides if this click means "ride" and asks the server, which then runs its own checks in tryRide
            if (!level().isClientSide || hand != InteractionHand.MAIN_HAND || !canOwnerTryRiding(player)) {
                return InteractionResult.PASS;
            }
            if (FossilConfig.isEnabled(FossilConfig.SNEAK_TO_RIDE) && !player.isShiftKeyDown()) {
                showRideHint(player);
                return InteractionResult.PASS;
            }
            MessageHandler.SYNC_CHANNEL.sendToServer(new C2SRideRequestMessage(getId()));
            return InteractionResult.SUCCESS;
        }
        if (isWeak() && (aiTameType() == Taming.GEM && stack.is(ModItems.SCARAB_GEM.get()) || aiTameType() == Taming.AQUATIC_GEM && stack.is(ModItems.AQUATIC_SCARAB_GEM.get()))) {
            //Tame with gem
            if (!level().isClientSide) {
                ModTriggers.SCARAB_TAME_TRIGGER.trigger((ServerPlayer) player);
                heal(200);
                moodSystem.setMood(100);
                feed(500);
                getNavigation().stop();
                setTarget(null);
                setLastHurtByMob(null);
                tame(player);
                level().broadcastEntityEvent(this, TOTEM_PARTICLES);
                stack.shrink(1);
                gameEvent(GameEvent.ENTITY_INTERACT, player);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        } else if (stack.is(ModItems.CHICKEN_ESSENCE.get()) && aiTameType() != Taming.GEM && aiTameType() != Taming.AQUATIC_GEM && !isAgingDisabled()) {
            //Grow up with chicken essence
            if (!level().isClientSide) {
                if (isAdult()) {
                    player.displayClientMessage(Component.translatable("prehistoric.essence_fail_adult"), true);
                    return InteractionResult.PASS;
                }
                if (isDeadlyHungry()) {
                    player.displayClientMessage(Component.translatable("prehistoric.essence_fail_hungry"), true);
                    return InteractionResult.PASS;
                }
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                    player.addItem(new ItemStack(Items.GLASS_BOTTLE, 1));
                }
                grow(1);
                setHunger(1 + random.nextInt(getHunger()));
                gameEvent(GameEvent.ENTITY_INTERACT, player);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        } else if (stack.is(ModItems.STUNTED_ESSENCE.get()) && !isAgingDisabled()) {
            //Stunt growth with stunted essence
            if (!level().isClientSide) {
                setHunger(getHunger() + 20);
                heal(getMaxHealth());
                setAgingDisabled(true);
                stack.shrink(1);
                playSound(SoundEvents.ZOMBIE_VILLAGER_CURE, getSoundVolume(), getVoicePitch());
                gameEvent(GameEvent.ENTITY_INTERACT, player);
            } else {
                AABB aabb = eatPos == null ? getBoundingBoxForCulling() : new AABB(eatPos, eatPos);
                Util.spawnItemParticles(level(), stack.getItem(), 15, aabb);
                Util.spawnItemParticles(level(), stack.getItem(), 15, aabb);
                Util.spawnItemParticles(level(), Items.POISONOUS_POTATO, 15, aabb);
                Util.spawnItemParticles(level(), Items.POISONOUS_POTATO, 15, aabb);
                Util.spawnItemParticles(level(), Items.EGG, 15, aabb);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        } else if (FoodMappings.getFoodAmount(stack.getItem(), data().diet()) > 0) {
            //Feed dino
            if (getHunger() < getMaxHunger() || getHealth() < getMaxHealth() && FossilConfig.isEnabled(FossilConfig.HEALING_DINOS) || !isTame() && aiTameType() == Taming.FEEDING) {
                if (!level().isClientSide && eatItem(stack)) {
                    gameEvent(GameEvent.ENTITY_INTERACT, player);
                    if (FossilConfig.isEnabled(FossilConfig.HEALING_DINOS)) {
                        heal(3);
                    }
                    if (getHunger() >= getMaxHunger() && isTame()) {
                        player.displayClientMessage(Component.translatable("entity.fossil.situation.full", getName()), true);
                    }
                    if (aiTameType() == Taming.FEEDING && !isTame()) {
                        if (random.nextInt(10) == 1) {
                            tame(player);
                            level().broadcastEntityEvent(this, TOTEM_PARTICLES);
                        } else {
                            level().broadcastEntityEvent(this, TAMING_FAILED_PARTICLES);
                        }
                    }
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
        } else if (stack.is(ModItems.WHIP.get()) && aiTameType() != Taming.NONE && isAdult()) {
            if (isOwnedBy(player) && getRidingPlayer() == player) {
                addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 15, 0, false, false));
                moodSystem.increaseMood(-5);
            } else if (canOwnerTryRiding(player)) {
                showRideHint(player);
            } else if (FossilConfig.isEnabled(FossilConfig.WHIP_TO_TAME_DINO) && !isTame() && aiTameType() != Taming.AQUATIC_GEM && aiTameType() != Taming.GEM) {
                if (!level().isClientSide) {
                    moodSystem.increaseMood(-5);
                    if (random.nextInt(5) == 0) {
                        player.displayClientMessage(Component.translatable("entity.fossil.prehistoric.tamed", info().displayName.get()), true);
                        moodSystem.increaseMood(-25);
                        tame(player);
                    } else {
                        level().broadcastEntityEvent(this, TAMING_FAILED_PARTICLES);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        } else if (stack.is(getOrderItem()) && isOwnedBy(player) && !player.isPassenger()) {
            if (!level().isClientSide) {
                jumping = false;
                getNavigation().stop();
                setCurrentOrder(OrderType.values()[(getCurrentOrder().ordinal() + 1) % OrderType.values().length]);
                sendOrderMessage(getCurrentOrder());
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    private boolean canOwnerTryRiding(Player player) {
        return aiTameType() != Taming.NONE && isAdult() && isOwnedBy(player) && data().riding().canBeRidden() && !player.isPassenger();
    }

    private void showRideHint(Player player) {
        if (level().isClientSide) {
            String key = FossilConfig.isEnabled(FossilConfig.SNEAK_TO_RIDE) ? "entity.fossil.ride.hint_sneak" : "entity.fossil.ride.hint";
            player.displayClientMessage(Component.translatable(key, getName()), true);
        }
    }

    /**
     * Called on the server when the client asks to ride this mob ({@link C2SRideRequestMessage}). The client already checked the input, this only runs the checks the server is responsible for
     */
    public void tryRide(ServerPlayer player) {
        if (!isAlive() || !canOwnerTryRiding(player) || !isWithinRideReach(player)) {
            return;
        }
        if (!canBeRidden()) {
            onRidingDenied(player);
        } else if (getHunger() < getMaxHunger() * 0.25) {
            player.displayClientMessage(Component.translatable("entity.fossil.ride.too_hungry", getName()), true);
            level().broadcastEntityEvent(this, ANGRY_VILLAGER_PARTICLES);
        } else if (getRidingPlayer() == null && canAddPassenger(player) && player.startRiding(this, true)) {
            //Forced because a sneaking player cannot ride otherwise (see Entity#canRide)
            //Without this, a player still holding sneak would be dismounted on the next tick (see Player#rideTick)
            riderHoldingMountSneak = player.isShiftKeyDown();
            sitSystem.setSitting(false);
            sleepSystem.setSleeping(false);
            setCurrentOrder(OrderType.WANDER);
            player.swing(InteractionHand.MAIN_HAND, true);
        }
    }

    private boolean isWithinRideReach(Player player) {
        Vec3 eye = player.getEyePosition();
        double maxDistSqr = 64;
        if (distanceToBoxSqr(getBoundingBox(), eye) <= maxDistSqr) {
            return true;
        }
        for (MultiPart<?> part : getEntityHitboxData().getCustomParts()) {
            if (distanceToBoxSqr(part.getEntity().getBoundingBox(), eye) <= maxDistSqr) {
                return true;
            }
        }
        return false;
    }

    private static double distanceToBoxSqr(AABB box, Vec3 pos) {
        double x = Math.max(Math.max(box.minX - pos.x, pos.x - box.maxX), 0);
        double y = Math.max(Math.max(box.minY - pos.y, pos.y - box.maxY), 0);
        double z = Math.max(Math.max(box.minZ - pos.z, pos.z - box.maxZ), 0);
        return x * x + y * y + z * z;
    }

    private void sendOrderMessage(OrderType orderType) {
        if (getOwner() instanceof Player player) {
            player.displayClientMessage(Component.translatable("entity.fossil.order." + orderType.name().toLowerCase(Locale.ROOT), getName()), true);
        }
    }

    protected boolean hasBabyTexture() {
        return OptionalTextureLoader.INSTANCE.hasBabyTexture(info().resourceName);
    }

    protected boolean hasTeenTexture() {
        return OptionalTextureLoader.INSTANCE.hasTeenTexture(info().resourceName);
    }

    public void refreshTexturePath() {
        if (!level().isClientSide) {
            return;
        }
        String name = getType().arch$registryName().getPath();
        StringBuilder builder = new StringBuilder();
        builder.append("textures/entity/");
        builder.append(name);
        builder.append("/");
        builder.append(name);
        String variantId = getVariantId();
        if (!variantId.isBlank() && variants().containsKey(variantId)) {
            variants().get(variantId).appendTextureString(builder, this);
        } else {
            if (hasBabyTexture() && isBaby()) {
                builder.append("_baby");
            } else if (hasTeenTexture() && isTeen()) {
                builder.append("_teen");
            } else {
                if (getGender() == Gender.MALE) {
                    builder.append("_male");
                } else {
                    builder.append("_female");
                }
            }
        }
        builder.append(appendTexturePath());
        builder.append(".png");
        textureLocation = FossilMod.location(builder.toString());
    }

    protected String appendTexturePath() {
        return "";
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (isOwnedBy(target) && moodSystem.getMoodFace() != PrehistoricMoodType.ANGRY) {
            return false;
        }
        if (target instanceof Player && level().getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (isTame() && target instanceof TamableAnimal tamableAnimal && tamableAnimal.getOwner() == getOwner()) {
            return false;
        }
        return target.canBeSeenAsEnemy();
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        if (target instanceof Creeper || target instanceof Ghast) {
            return false;
        } else if (target instanceof Player && owner instanceof Player && !((Player) owner).canHarmPlayer((Player) target)) {
            return false;
        } else if (target instanceof AbstractHorse && ((AbstractHorse) target).isTamed()) {
            return false;
        }
        return true;
    }

    public float getTargetScale() {
        return 1;
    }

    @Override
    protected @NotNull PathNavigation createNavigation(Level levelIn) {
        return aiClimbType() == Climbing.ARTHROPOD ? new PrehistoricWallClimberNavigation(this, levelIn) : new PrehistoricPathNavigation(this, levelIn);
    }

    protected @NotNull SleepSystem createSleepSystem() {
        return new SleepSystem(this);
    }

    protected <T extends AISystem> T registerSystem(T system) {
        aiSystems.add(system);
        return system;
    }

    public List<? extends Prehistoric> getNearbySpeciesMembers(int range) {
        return level().getEntitiesOfClass(getClass(), getBoundingBox().inflate(range, 4.0D, range), prehistoric -> prehistoric != this);
    }

    @Override
    public void playAmbientSound() {
        if (isSleeping() || level().isClientSide) {
            return;
        }
        if (isUnderWater()) {
            //Copy of playAmbientSound, but we filter out players that aren't also underwater
            SoundEvent soundEvent = getAmbientSound();
            if (soundEvent != null) {
                float volume = getSoundVolume();
                double radius = volume > 1 ? (double) (16 * volume) : 16;
                var packet = new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(soundEvent), getSoundSource(), getX(), getY(), getZ(), volume, getVoicePitch(), level().threadSafeRandom.nextLong());
                for (ServerPlayer player : ((ServerLevel) level()).getServer().getPlayerList().getPlayers()) {
                    if (player.isUnderWater() && player.level().dimension() == level().dimension()) {
                        double d = getX() - player.getX();
                        double e = getY() - player.getY();
                        double f = getZ() - player.getZ();
                        if (d * d + e * e + f * f < radius * radius) {
                            player.connection.send(packet);
                        }
                    }
                }
            }
        } else {
            super.playAmbientSound();
        }
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    protected float getSoundVolume() {
        return isBaby() ? super.getSoundVolume() * 0.375f : 0.5f;
    }

    public ServerAnimationInfo startAttack() {
        ServerAnimationInfo attackAnim = (ServerAnimationInfo) nextAttackAnimation();
        getAnimationLogic().triggerAnimation(AnimationLogic.ATTACK_CTRL, attackAnim, AnimationCategory.ATTACK);
        return attackAnim;
    }

    public boolean attackTarget(LivingEntity target) {
        if (getBbWidth() > target.getBbWidth()) {
            double resistance = 1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
            target.setDeltaMovement(target.getDeltaMovement().add(0, 0.4 * resistance + 0.1, 0));
        }
        return doHurtTarget(target);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean wasEffective = super.doHurtTarget(target);
        if (wasEffective && target instanceof Prehistoric other) {
            if (other.getHealth() <= other.getMaxHealth() / 2) {
                other.setFleeing(other.getAttributeValue(Attributes.ATTACK_DAMAGE) < getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.8);
            } else if (other.getAttributeValue(Attributes.ATTACK_DAMAGE) < getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5) {
                other.setFleeing(true);
            }
        }
        return wasEffective;
    }

    public static final byte TOTEM_PARTICLES = 35;
    public static final byte WHEAT_SEEDS_PARTICLES = 62;
    public static final byte BREAD_PARTICLES = 63;
    public static final byte BEEF_PARTICLES = 64;
    public static final byte HAPPY_VILLAGER_PARTICLES = 65;
    public static final byte GROW_UP_PARTICLES = 66;
    public static final byte ANGRY_VILLAGER_PARTICLES = 67;
    public static final byte MATING_PARTICLES = 68;
    public static final byte PLAYING_PARTICLES = 69;
    public static final byte TAMING_FAILED_PARTICLES = 70;

    @Override
    public void handleEntityEvent(byte id) {
        float prev = walkAnimation.speed();
        if (id == WHEAT_SEEDS_PARTICLES) {
            Util.spawnItemParticles(this, Items.WHEAT_SEEDS, 3);
        } else if (id == BREAD_PARTICLES) {
            Util.spawnItemParticles(this, Items.BREAD, 3);
        } else if (id == BEEF_PARTICLES) {
            Util.spawnItemParticles(this, Items.BREAD, 3);
            Util.spawnItemParticles(this, Items.BEEF, 3);
        } else if (id == HAPPY_VILLAGER_PARTICLES) {
            Util.spawnParticles(this, ParticleTypes.HAPPY_VILLAGER, 6);
        } else if (id == GROW_UP_PARTICLES) {
            Util.spawnParticles(this, ParticleTypes.HAPPY_VILLAGER, getAgeInDays());
        } else if (id == ANGRY_VILLAGER_PARTICLES) {
            Util.spawnParticles(this, ParticleTypes.ANGRY_VILLAGER, 6);
        } else if (id == MATING_PARTICLES) {
            statusParticleSystem.spawnMatingParticles();
        } else if (id == PLAYING_PARTICLES) {
            statusParticleSystem.spawnPlayingParticles();
        } else if (id == TAMING_FAILED_PARTICLES) {
            statusParticleSystem.spawnTamingFailedParticles();
        } else {
            super.handleEntityEvent(id);
        }
        if (prev != walkAnimation.speed() && getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 1) {
            walkAnimation.setSpeed(0);
        }
    }

    private void makeEatingSounds() {
        level().playLocalSound(getX(), getY(), getZ(), SoundEvents.GENERIC_EAT, getSoundSource(), getSoundVolume(), getVoicePitch(), false);
    }

    public float getMaxTurnDistancePerTick() {
        if (data().turnSpeedMax() > 0) {
            double percent = Math.min((double) getAge() / data().adultAgeInTicks(), 1);
            return (float) Mth.lerp(percent, data().turnSpeedBase(), data().turnSpeedMax());
        }
        if (getEntityHitboxData().hasCustomParts()) {
            return Util.turnSpeedForSize(getEntityHitboxData().getLength() * getScale(), 3.5f);
        }
        return Util.turnSpeedForSize(Math.max(getBbWidth(), getBbHeight()), 1.665f);
    }

    public float getProximityToNextPathSkip() {
        return this.getBbWidth() > 0.75F ? this.getBbWidth() / 2.0F : 0.75F - this.getBbWidth() / 2.0F;
    }

    @Override
    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        if (Platform.isFabric()) {
            synTime = level().getGameTime() + 20;
        }
        return NetworkManager.createAddEntityPacket(this);
    }

    public abstract PrehistoricEntityInfo info();

    public Item getOrderItem() {
        return data().orderItem();
    }

    public Map<String, Variant> variants() {
        return EntityVariantLoader.INSTANCE.getVariants(info().resourceName);
    }

    public <T extends VariantCondition> List<VariantCondition.WithVariant<T>> variantsByCondition(Class<T> clazz) {
        return EntityVariantLoader.INSTANCE.getVariantsByCondition(clazz, info().resourceName);
    }

    public EntityDataLoader.Data data() {
        return info().data();
    }

    public Attribute attributes() {
        return data().attributes();
    }

    private AI ai() {
        return data().ai();
    }

    public Activity aiActivityType() {
        return ai().activity();
    }

    public Attacking aiAttackType() {
        return ai().attacking();
    }

    public Climbing aiClimbType() {
        return ai().climbing();
    }

    public Response aiResponseType() {
        if (isBaby() || isFleeing()) {
            return Response.SCARED;
        }
        return ai().response();
    }

    public Taming aiTameType() {
        return ai().taming();
    }

    public Moving aiMovingType() {
        return ai().moving();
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

    public boolean hasRotationAnimation() {
        AnimationHolder rotation = getAnimations().get(AnimationCategory.ROTATION);
        return rotation != null && !rotation.isEmpty();
    }

    @Override
    public Map<String, ServerAnimationInfo> getServerAnimationInfos() {
        return ServerAnimationInfoLoader.INSTANCE.getAnimations(animationLocation).animations();
    }

    public @NotNull AnimationInfo nextAttackAnimation() {
        return getAnimation(AnimationCategory.ATTACK);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        var controller = new PausableAnimationController<>(this, AnimationLogic.IDLE_CTRL, 5, animationLogic::landPredicate);
        registerGenericListeners(controller);
        registerControllerWithTriggers(controllerRegistrar, controller);
        registerControllerWithTriggers(controllerRegistrar, new PausableAnimationController<>(
                this, AnimationLogic.ATTACK_CTRL, 0, animationLogic::attackPredicate));
        if (hasRotationAnimation()) {
            registerControllerWithTriggers(controllerRegistrar, new PausableAnimationController<>(this, AnimationLogic.ROTATION_CTRL, 5, getAnimationLogic()::rotationPredicate));
        }
        registerEatController(controllerRegistrar);
    }

    protected void registerControllerWithTriggers(AnimatableManager.ControllerRegistrar controllerRegistrar, AnimationController<? extends Prehistoric> controller) {
        //Lets just add triggers for all animations
        AnimationCategory.CATEGORIES.forEach(category -> getAnimations().get(category).addTriggers(controller));
        controllerRegistrar.add(controller);
    }

    /**
     * Calls an additional particle listener
     */
    protected void registerGenericListeners(AnimationController<? extends Prehistoric> idle, Consumer<String> particle, Consumer<String> sound) {
        idle.setParticleKeyframeHandler(event -> {
            particle.accept(event.getKeyframeData().getEffect());
        });
        idle.setSoundKeyframeHandler(event -> {
            if ("call".equals(event.getKeyframeData().getSound())) {
                playAmbientSound();
            }
            if ("step".equals(event.getKeyframeData().getSound())) {
                BlockPos blockPos = getOnPos();
                BlockState state = level().getBlockState(blockPos);
                if (!state.liquid()) {
                    BlockState blockState = level().getBlockState(blockPos.above());
                    SoundType soundType = blockState.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS) ? blockState.getSoundType() : state.getSoundType();
                    level().playLocalSound(getX(), getY(), getZ(), soundType.getStepSound(), getSoundSource(), soundType.getVolume() * 0.15F, soundType.getPitch(), false);
                }
            }
            sound.accept(event.getKeyframeData().getSound());
        });
    }

    protected void registerGenericListeners(AnimationController<? extends Prehistoric> idle) {
        registerGenericListeners(idle, effect -> {}, sound -> {});
    }

    protected void registerEatController(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        var eat = new PausableAnimationController<>(this, AnimationLogic.EAT_CTRL, 5, getAnimationLogic()::eatPredicate);
        registerEatingListeners(eat);
        registerControllerWithTriggers(controllerRegistrar, eat);
    }

    protected void registerEatingListeners(AnimationController<? extends Prehistoric> eat) {
        eat.setParticleKeyframeHandler(event -> {
            if ("eat".equals(event.getKeyframeData().getEffect())) {
                //TODO: Could use event.script + getScale to increase the aabb size
                AABB aabb = eatPos == null ? getBoundingBoxForCulling() : new AABB(eatPos, eatPos);
                switch (data().diet()) {
                    case HERBIVORE -> Util.spawnItemParticles(level(), Items.WHEAT_SEEDS, 4, aabb);
                    case OMNIVORE -> Util.spawnItemParticles(level(), Items.SWEET_BERRIES, 4, aabb);
                    case PISCIVORE -> Util.spawnItemParticles(level(), Items.COD, 4, aabb);
                    case PASSIVE -> Util.spawnItemParticles(level(), Items.GUNPOWDER, 4, aabb);
                    default -> Util.spawnItemParticles(level(), Items.BEEF, 4, aabb);
                }
            }
        });
        eat.setSoundKeyframeHandler(event -> {
            if ("eat".equals(event.getKeyframeData().getSound())) {
                makeEatingSounds();
            }
        });
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public AnimationLogic<Prehistoric> getAnimationLogic() {
        return animationLogic;
    }

    @Override
    public ProceduralTurnAnimation getProceduralTurnAnimation() {
        return proceduralTurnAnimation;
    }

    @Override
    public boolean canRotateHeadProcedurally() {
        return !isSleeping() && !isWeak();
    }

    public InstructionSystem getInstructionSystem() {
        return instructionSystem;
    }

    @Override
    public CompoundTag getDebugTag() {
        return entityData.get(DEBUG);
    }

    @Override
    public void disableCustomAI(byte type, boolean disableAI) {
        if (!Version.debugEnabled()) return;
        CompoundTag tag = entityData.get(DEBUG).copy();
        switch (type) {
            case 0 -> setNoAi(disableAI);
            case 1 -> tag.putBoolean("disableGoalAI", disableAI);
            case 2 -> tag.putBoolean("disableMoveAI", disableAI);
            case 3 -> tag.putBoolean("disableLookAI", disableAI);
        }
        entityData.set(DEBUG, tag);
        if (level() instanceof ServerLevel serverLevel && tickCount > 5) {
            MessageHandler.DEBUG_CHANNEL.sendToPlayers(serverLevel.getPlayers(serverPlayer -> serverPlayer.distanceTo(this) < 32),
                    new C2SDisableAIMessage(getId(), disableAI, type));
        }
    }

    public record PrehistoricGroupData(int ageInDays) implements SpawnGroupData {
    }
}
